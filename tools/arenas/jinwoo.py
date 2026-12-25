"""Preview meshes of the three Jinwoo arenas (Stark picks one).

  MC_ASSETS=<extracted client jar> python3 tools/arenas/jinwoo.py <out dir> [castelo caverna templo]

The builders return (Vox, meta, inside): inside(x, y, z) says which side of a closed place is the inside, so its outer
faces are left out and the page can look in from above. The game's own build uses only the first two.
"""
import json, os, sys, time
from multiprocessing import Process
import numpy as np
sys.path.insert(0, os.path.dirname(__file__))
import build, mesher, lib
import arena_jinwoo as J

def keep_inside(m, inside):
    if not m.pos or inside is None:
        return
    p = np.array(m.pos, np.float32).reshape(-1, 4, 3) / 16
    n = np.cross(p[:, 1] - p[:, 0], p[:, 3] - p[:, 0]); n /= np.maximum(1e-6, np.linalg.norm(n, axis=1))[:, None]
    c = p.mean(1) - n * .5                                          # the corners run clockwise seen from outside
    ok = np.repeat(inside(c[:, 0], c[:, 1], c[:, 2]), 4)
    m.pos = np.array(m.pos)[ok]; m.uv = np.array(m.uv)[ok]; m.col = np.array(m.col)[ok]

def inside_only(i):
    return i is not None

def one(out, k):
    t = time.time(); got = {}
    def builder():
        v, m, inside = getattr(J, k)(); got['i'] = inside
        return v, m
    aid = 'jinwoo_' + k
    build.ARENAS[aid] = builder
    lo, lv = 11, 14
    old = lib.illuminate
    lib.illuminate = lambda v, R, h, open_sky=False: old(v, R + 24, h + 24, *got.get('l', (lo, lv)), open_sky=open_sky)
    v, m = builder(); got['l'] = m.get('luzAlvo', (lo, lv)); build.ARENAS[aid] = lambda: (v, m)
    if os.environ.get('RAPIDO'):                                    # a look at the shapes only: no underground, no passes
        for q in [q for q in v.b if q[1] < -3 and inside_only(got['i'])]:
            del v.b[q]
        lib.illuminate(v, m['R'], m['altura'], open_sky=m.get('skyLight', 15) == 0); log = 'rapido'
    else:
        v, m, log = build.make(aid)
    m['blocks'] = len(v.b)
    print(k, log, m['blocks'], 'blocks %.0fs' % (time.time() - t), flush=True)
    atlas = mesher.Atlas(os.path.join(out, 'none.json'))
    o, tr = mesher.build(v, atlas, m.get('tints'), m.get('skyLight', 15))
    for q in (o, tr):
        keep_inside(q, got['i'])
    atlas.save(os.path.join(out, k + '.png'), os.path.join(out, k + '.json'))
    aj = json.load(open(os.path.join(out, k + '.json')))
    mesher.write(os.path.join(out, k + '.wasm'), o, tr, aj['w'], aj['h'])
    json.dump(m, open(os.path.join(out, k + '-meta.json'), 'w'), ensure_ascii=False)
    print(k, len(o.pos) // 4, len(tr.pos) // 4, 'quads %.0fs' % (time.time() - t), os.path.getsize(os.path.join(out, k + '.wasm')) >> 10, 'KB', flush=True)

if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    ps = [Process(target=one, args=(out, k)) for k in (sys.argv[2:] or ['castelo', 'caverna', 'templo'])]
    [p.start() for p in ps]; [p.join() for p in ps]
