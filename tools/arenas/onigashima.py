"""Preview meshes of the new Onigashima next to the one in the game.

  MC_ASSETS=<extracted client jar> python3 tools/arenas/onigashima.py <out dir> [dia noite quebrada hoje]   (RAPIDO=1: no passes)
  hoje: the first version, ANTIGA=<its joy_boy.bin>
"""
import gzip, json, math, os, struct, sys, time
from multiprocessing import Process
sys.path.insert(0, os.path.dirname(__file__))
import build, mesher
from lib import Vox, Noise, settle
from arena_onigashima import onigashima, FLAT

def read_bin(p):
    b = gzip.open(p).read(); o = 4; n, = struct.unpack_from('>i', b, o); o += 4; pal = []; v = Vox()
    for _ in range(n):
        l, = struct.unpack_from('>H', b, o); o += 2; pal.append(b[o:o + l].decode()); o += l
    c, = struct.unpack_from('>i', b, o); o += 4
    for _ in range(c):
        x, z, r = struct.unpack_from('>hhh', b, o); o += 6
        for _ in range(r):
            y, k, q = struct.unpack_from('>hhh', b, o); o += 6
            for i in range(k): v.b[x, y + i, z] = pal[q]
    return v

def broken(v):
    """Three craters as deep as the souls' biggest attacks leave."""
    n = Noise(3); out = Vox(); D = {}
    for (x, y, z), b in v.b.items():
        if (x, z) not in D:
            d = 0
            for cx, cz, r, p in ((-22, 14, 30, 25), (34, -26, 19, 15), (8, 50, 12, 9)):
                t = math.hypot(x - cx, z - cz) / (r + n.f2(x, z, 9, 2) * 4)
                if t < 1: d = max(d, p * (1 - t ** 2.4))
            D[x, z] = d
        if D[x, z] <= 0 or y <= -D[x, z] or math.hypot(x, z) > FLAT: out.b[x, y, z] = b
    return out

def one(out, k, v, m):
    t = time.time()
    if k == 'quebrada': v = broken(v)
    atlas = mesher.Atlas(os.path.join(out, 'atlas.json'))
    o, tr = mesher.build(v, atlas, m.get('tints'), 4 if k == 'noite' else 15)
    aj = json.load(open(os.path.join(out, 'atlas.json')))
    mesher.write(os.path.join(out, 'arenas', 'oni-' + k + '.wasm'), o, tr, aj['w'], aj['h'])
    print(k, (len(o.idx) + len(tr.idx)) // 6, 'quads %.0fs' % (time.time() - t), flush=True)

def main():
    out = sys.argv[1]; kinds = sys.argv[2:] or ['dia', 'noite', 'quebrada', 'hoje']; os.makedirs(os.path.join(out, 'arenas'), exist_ok=True)
    t = time.time(); build.ARENAS['oni'] = onigashima
    if os.environ.get('RAPIDO'):
        v, m = onigashima()
        from furni import finish
        finish(v)
    else:
        v, m, log = build.make('oni'); print('luzes, pretos, soltos, apoios', log)
    m['blocks'] = len(v.b); print(len(v.b), 'blocks %.0fs' % (time.time() - t), flush=True)
    res = os.path.join(os.path.dirname(__file__), '..', '..', 'src/main/resources/data/soulsbattlegrounds/souls_arenas/')
    old = read_bin(os.environ['ANTIGA']) if 'hoje' in kinds else None
    atlas = mesher.Atlas(os.path.join(out, 'none.json'))
    for st in sorted(set(v.b.values()) | set(old.b.values() if old else ())):
        for ref, *_ in mesher.variants(st):
            tex = mesher.model(ref)[0]
            for q in tex:
                s = mesher.resolve_tex(tex, q)
                if s: atlas.slot(s)
    for f in ('water_still',): atlas.slot('minecraft:block/' + f)
    atlas.save(os.path.join(out, 'atlas.png'), os.path.join(out, 'atlas.json'))
    json.dump({'nova': m, 'hoje': dict(m, jogador=[0, 1, 22], desafiante=[0, 1, -20], R=68, altura=60)}, open(os.path.join(out, 'arenas.json'), 'w'), ensure_ascii=False, indent=1)
    ps = [Process(target=one, args=(out, k, old if k == 'hoje' else v, m)) for k in kinds]
    [p.start() for p in ps]; [p.join() for p in ps]

if __name__ == '__main__':
    main()
