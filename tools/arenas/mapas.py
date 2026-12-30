"""One 3D page with several arenas exactly as they are in the mod (blocks read back from souls_arenas/<id>.bin).

  MC_ASSETS=<extracted client jar> python3 tools/arenas/mapas.py <out dir> [arena ids...]    (default: the divine souls)

Writes <out>/mapas/<id>.wasm + <id>.png (mesh and its atlas) and <out>/mapas.json: name, sky, fog and how much of the
fight circle is free ground at the level where the fight starts.
"""
import json, math, os, sys, time
from multiprocessing import Pool
import numpy as np
sys.path.insert(0, os.path.dirname(__file__))
import mesher
from onigashima import read_bin
from lib import Vox

RES = os.path.join(os.path.dirname(__file__), '..', '..', 'src/main/resources/data/soulsbattlegrounds/')
DIVINAS = ['gojo', 'sukuna', 'madara', 'bills', 'aizen', 'saitama', 'gilgamesh', 'jinwoo', 'kokushibo', 'joy_boy', 'pain',
           'barbanegra', 'makima', 'shigaraki']
SOFT = ('light[', 'short_grass', 'tall_grass', 'fern', 'flower', 'torch', 'vine', 'carpet', 'water', 'lava', 'snow[', 'dead_bush',
        'rail', 'fire', 'petals', 'air', 'poppy', 'dandelion', 'lily_pad', 'button', 'pressure_plate')
_full, _var = mesher.is_full, mesher.variants
mesher.is_full = lambda s: s == 'miolo' or _full(s)
mesher.variants = lambda s: [] if s == 'miolo' else _var(s)

def ground(v, m):
    """Shares of the circle: free floor at the fight's level, something in the way, lower ground; and the deepest drop."""
    R = m['R']; fy = m['jogador'][1] - 1; cols = {}
    for (x, y, z), b in v.b.items():
        if x * x + z * z <= R * R and y <= fy + 4 and not any(s in b for s in SOFT): cols.setdefault((x, z), set()).add(y)
    n = free = wall = low = 0; deep = 0
    for x in range(-R, R + 1):
        for z in range(-R, R + 1):
            if x * x + z * z > R * R: continue
            n += 1; c = cols.get((x, z), set())
            if fy + 3 in c and fy + 2 in c or fy + 4 in c and fy + 2 in c: wall += 1; continue
            h = max((y for y in c if y <= fy + 2), default=None)
            if h is None: low += 1; deep = max(deep, fy - m['minY']); continue
            if fy - h > 2: low += 1; deep = max(deep, fy - h)
            else: free += 1
    return dict(livre=round(100 * free / n), obstaculo=round(100 * wall / n), baixo=round(100 * low / n), queda=int(deep))

def look_in(meshes, v, m):
    """A closed cave: only the faces that touch the air of the fight stay, so the page can look in from above."""
    lo = np.min(list(v.b), 0) - 1; S = np.max(list(v.b), 0) - lo + 2; solid = np.zeros(S, bool)
    ks = np.array([k for k, b in v.b.items() if b == 'miolo' or _full(b)]) - lo; solid[tuple(ks.T)] = True
    air = np.zeros(S, bool); s = np.array(m['jogador']) - lo; air[tuple(s)] = True; free = ~solid
    free[[0, -1]] = False; free[:, [0, -1]] = False; free[:, :, [0, -1]] = False
    n = -1
    while n != (n := int(air.sum())):
        for ax in range(3):
            for d in (1, -1):
                for _ in range(6): air |= np.roll(air, d, ax) & free
    print('ar de dentro %.0f%% da caixa' % (100 * n / air.size))
    for q in meshes:
        if not q.pos: continue
        p = np.array(q.pos, np.float32).reshape(-1, 4, 3) / 16
        k = np.cross(p[:, 1] - p[:, 0], p[:, 3] - p[:, 0]); k /= np.maximum(1e-6, np.linalg.norm(k, axis=1))[:, None]
        c = np.floor(p.mean(1) - k * .5).astype(int) - lo; ok = np.repeat(air[tuple(np.clip(c, 0, S - 1).T)], 4)
        q.pos = np.array(q.pos)[ok]; q.uv = np.array(q.uv)[ok]; q.col = np.array(q.col)[ok]

def mesh(out, name, v, m, tints, sky, top=None):
    """Writes the mesh and atlas of one arena; returns its meta with the ground measured. top: blocks over it are left out."""
    t = time.time(); m = dict(m, **ground(v, m)); b = v.b
    if top:
        for k in [k for k in b if k[1] > top]: del b[k]
    full = {k for k, s in b.items() if _full(s)}
    for x, y, z in full:                                    # buried blocks draw nothing: much faster
        if (x+1,y,z) in full and (x-1,y,z) in full and (x,y+1,z) in full and (x,y-1,z) in full and (x,y,z+1) in full and (x,y,z-1) in full:
            b[x, y, z] = 'miolo'
    atlas = mesher.Atlas(os.path.join(out, 'none.json')); o, tr = mesher.build(v, atlas, tints, sky)
    if m.get('fechada'): look_in((o, tr), v, m)
    p = os.path.join(out, 'mapas', name); atlas.save(p + '.png', '/tmp/mapa_%s.json' % name); aj = json.load(open('/tmp/mapa_%s.json' % name))
    mesher.write(p + '.wasm', o, tr, aj['w'], aj['h'])
    print(name, {k: m[k] for k in ('livre', 'obstaculo', 'baixo', 'queda')}, len(o.pos) // 4, 'quads', os.path.getsize(p + '.wasm') >> 20, 'MB %.0fs' % (time.time() - t), flush=True)
    return m

def one(a):
    out, aid = a; m = json.load(open(RES + 'souls_arenas/arenas.json'))[aid]; v = read_bin(RES + 'souls_arenas/%s.bin' % aid)
    e = json.load(open(RES + 'worldgen/biome/arena_%s.json' % aid))['effects']; rgb = lambda n: (n >> 16, n >> 8 & 255, n & 255)
    old = aid == 'kokushibo' and not m.get('fechada')       # the first castle: its ceiling would hide it all from above
    m = mesh(out, aid, v, m, dict(grass=rgb(e['grass_color']), foliage=rgb(e['foliage_color']), water=rgb(e['water_color'])),
             0 if m.get('fechada') else 11 if old else 7 if m['noite'] else 15, 84 if old else None)
    m['ceu'] = ['#%06x' % e['sky_color'], '#%06x' % e['fog_color']]
    return aid, m

if __name__ == '__main__':
    out = sys.argv[1]; ids = sys.argv[2:] or DIVINAS; os.makedirs(os.path.join(out, 'mapas'), exist_ok=True)
    p = os.path.join(out, 'mapas.json'); M = json.load(open(p)) if os.path.exists(p) else {}
    with Pool(4) as pool:
        for aid, m in pool.imap_unordered(one, [(out, i) for i in ids]): M[aid] = m
    json.dump(M, open(p, 'w'), ensure_ascii=False, indent=1)
