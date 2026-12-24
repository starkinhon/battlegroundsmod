"""Extra preview meshes of one arena: the same blocks at night and after the soul's biggest attack.

  MC_ASSETS=<extracted client jar> python3 tools/arenas/variantes.py <out dir> gilgamesh [dia noite enuma]

Writes <out>/arenas/<id>-<variant>.wasm plus atlas and arenas.json. Preview only: the game breaks the arena itself.
"""
import json, math, os, sys
from multiprocessing import Process
sys.path.insert(0, os.path.dirname(__file__))
import build, mesher
from lib import Noise, Vox

def enuma(v):
    """What the Enuma Elish leaves (numbers of the game's kit): a canyon 44 wide and 18 deep running from the king to
    the target, ending in a crater of radius 40 and 20 deep."""
    n = Noise(5)
    out = Vox(); cut = {}
    CZ = -12
    def depth(x, z):
        d = 0.0
        if CZ <= z <= 96:
            w = 22 + n.f2(x, z, 14, 2) * 4
            t = abs(x + n.f2(z, 4, 30, 2) * 5) / w
            if t < 1:
                d = 18 * (1 - t ** 3) * min(1, (96 - z) / 14)
        t = math.hypot(x, z - CZ) / (40 + n.f2(x, z, 12, 3) * 6)
        if t < 1:
            d = max(d, 21.5 * (1 - t ** 2.6))
        return d + n.f2(x, z, 4, 2) * 1.2 if d > 0 else 0
    cols = {}
    for (x, y, z), b in v.b.items():
        k = (x, z)
        if k not in cols:
            cols[k] = depth(x, z)
        d = cols[k]
        if d <= 0 or y < -d:
            out.b[(x, y, z)] = b
    burnt = ('minecraft:blackstone', 'minecraft:magma_block', 'minecraft:red_nether_bricks', 'minecraft:deepslate')
    for (x, z), d in cols.items():
        if d <= 1:
            continue
        for y in range(-int(d) - 1, -int(d) - 3, -1):
            b = out.b.get((x, y, z))
            if b and 'gold' not in b and n.f3(x, y, z, 5, 2) > -.12:
                r = n.f3(x + 90, y, z, 3, 2)
                out.b[(x, y, z)] = burnt[1] if r > .42 else burnt[0] if r > -.1 else burnt[3]
    return out

def one(out, aid, kind, v, m):
    if kind == 'enuma':
        v = enuma(v)
        from lib import settle
        settle(v, m.get('flutua') or ())
    atlas = mesher.Atlas(os.path.join(out, 'atlas.json'))
    o, tr = mesher.build(v, atlas, m.get('tints'), 4 if kind == 'noite' else 15)
    aj = json.load(open(os.path.join(out, 'atlas.json')))
    mesher.write(os.path.join(out, 'arenas', aid + '-' + kind + '.wasm'), o, tr, aj['w'], aj['h'])
    print(kind, (len(o.idx) + len(tr.idx)) // 6, 'quads', aj['w'], aj['h'], flush=True)

def main():
    out, aid = sys.argv[1:3]; kinds = sys.argv[3:] or ['dia', 'noite', 'enuma']
    os.makedirs(os.path.join(out, 'arenas'), exist_ok=True)
    v, m, log = build.make(aid)
    m['blocks'] = sum(1 for b in v.b.values() if b != 'minecraft:air')
    print(log, m['blocks'], 'blocks', flush=True)
    # every texture gets its atlas slot first, so the variants (built side by side) share one atlas
    atlas = mesher.Atlas(os.path.join(out, 'atlas.json'))
    extra = ['minecraft:blackstone', 'minecraft:magma_block', 'minecraft:deepslate', 'minecraft:red_nether_bricks']
    for st in sorted(set(v.b.values())) + extra:
        name = mesher.split_state(st)[0]
        if name in ('water', 'lava'):
            atlas.slot('minecraft:block/%s_still' % name)
        for ref, *_ in mesher.variants(st):
            tex = mesher.model(ref)[0]
            for k in tex:
                t = mesher.resolve_tex(tex, k)
                if t:
                    atlas.slot(t)
    atlas.save(os.path.join(out, 'atlas.png'), os.path.join(out, 'atlas.json'))
    json.dump({aid: m}, open(os.path.join(out, 'arenas.json'), 'w'), ensure_ascii=False, indent=1)
    ps = [Process(target=one, args=(out, aid, k, v, m)) for k in kinds]
    [p.start() for p in ps]; [p.join() for p in ps]

if __name__ == '__main__':
    main()
