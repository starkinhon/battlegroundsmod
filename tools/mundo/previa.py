"""MC_ASSETS=<client jar> python3 tools/mundo/previa.py <out> <module:builder>=<name> ...   meshes of places for the page (pagina/)."""
import importlib, json, os, sys, time
from functools import lru_cache
from multiprocessing import Process
import ruido, mesher, mapas
from furni import finish

# Beds and chests are drawn by code in the game and have no block model: here are the game's boxes, with the pieces of
# its own textures ("name@x,y,w,h,turn" is a piece of a texture, see mesher.Atlas.save).
def _el(a, b, **f): return {'from': a, 'to': b, 'faces': {d: {'texture': '#' + t, 'uv': [0, 0, *map(int, uv)]} for d, (t, *uv) in f.items()}}

@lru_cache(None)
def _cama(cor, pe):
    o = 22 if pe else 0; T = 'minecraft:entity/bed/%s@' % cor; p = lambda *a: T + ','.join(map(str, a)); L = p(53, 3, 3, 3, 'n'); z = 13 if pe else 0
    tex = dict(cima=p(6, o + 6, 16, 16, 'n'), baixo=p(28, o + 6, 16, 16, 'n'), oeste=p(0, o + 6, 6, 16, 'l'), leste=p(22, o + 6, 6, 16, 'r'), ponta=p(22, 22, 16, 6, 'v') if pe else p(6, 0, 16, 6, 'v'), perna=L, particle=L)
    c = _el([0, 3, 0], [16, 9, 16], up=('cima', 16, 16), down=('baixo', 16, 16), west=('oeste', 16, 6), east=('leste', 16, 6), **{'south' if pe else 'north': ('ponta', 16, 6)})
    return tex, [c] + [_el([x, 0, z], [x + 3, 3, z + 3], **{d: ('perna', 3, 3) for d in ('north', 'south', 'east', 'west')}) for x in (0, 13)], True

@lru_cache(None)
def _bau():
    p = lambda *a: 'minecraft:entity/chest/normal@' + ','.join(map(str, a)); tex = dict(cima=p(28, 0, 14, 14, 'v'), fecho=p(1, 1, 2, 4, 'v'), particle=p(28, 0, 14, 14, 'v'))
    for i, d in enumerate(('west', 'north', 'east', 'south')): tex['c' + d] = p(i * 14, 33, 14, 10, 'v'); tex['t' + d] = p(i * 14, 15, 14, 4, 'v')
    lados = ('west', 'north', 'east', 'south')
    return tex, [_el([1, 0, 1], [15, 10, 15], **{d: ('c' + d, 14, 10) for d in lados}), _el([1, 10, 1], [15, 14, 15], up=('cima', 14, 14), **{d: ('t' + d, 14, 4) for d in lados}), _el([7, 7, 15], [9, 11, 16], **{d: ('fecho', 2, 4) for d in ('south', 'up', 'east', 'west')})], True

@lru_cache(None)
def _sino():
    p = lambda *a: 'minecraft:entity/bell/bell_body@' + ','.join(map(str, a)); tex = dict(topo=p(6, 0, 6, 6, 'v'), lado=p(6, 6, 6, 7, 'n'), baixo=p(8, 13, 8, 8, 'v'), aba=p(8, 21, 8, 2, 'n'), haste='minecraft:block/dark_oak_planks', particle=p(6, 0, 6, 6, 'v')); L = ('west', 'north', 'east', 'south')
    return tex, [_el([5, 6, 5], [11, 13, 11], up=('topo', 6, 6), **{d: ('lado', 6, 7) for d in L}), _el([4, 4, 4], [12, 6, 12], up=('baixo', 8, 8), down=('baixo', 8, 8), **{d: ('aba', 8, 2) for d in L}), _el([7, 13, 3], [9, 15, 16], **{d: ('haste', 2, 2) for d in (*L, 'up', 'down')})], True

def _liga():
    vs, mo = mesher.variants, mesher.model; giro = dict(north=0, east=90, south=180, west=270)
    def variants(s):
        n, p = mesher.split_state(s)
        if n.endswith('_bed'): return [('cama:%s:%s' % (n[:-4], p['part']), 0, giro[p['facing']], False)]
        if n == 'chest': return [('bau:', 0, (giro[p['facing']] + 180) % 360, False)]
        if n == 'bell': return [('sino:', 0, (giro[p['facing']] + 180) % 360, False)]
        return vs(s)
    def model(r): return _sino() if r == 'sino:' else _cama(r.split(':')[1], r.endswith('foot')) if r.startswith('cama:') else _bau() if r == 'bau:' else mo(r)
    mesher.variants, mesher.model = variants, model
_liga()

def malha(out, ref, nome):
    t = time.time(); mod, fn = ref.split(':'); v, m = getattr(importlib.import_module(mod), fn)(); t1 = time.time(); finish(v); b = v.b; n = sum(1 for s in b.values() if s not in ('minecraft:air', 'miolo', 'minecraft:miolo'))
    b = v.b = {k: 'miolo' if s.endswith('miolo') else s for k, s in b.items() if s != 'minecraft:air'}; full = {k for k, s in b.items() if mapas._full(s)}
    for x, y, z in full:
        if (x+1,y,z) in full and (x-1,y,z) in full and (x,y+1,z) in full and (x,y-1,z) in full and (x,y,z+1) in full and (x,y,z-1) in full: b[x, y, z] = 'miolo'
    at = mesher.Atlas(os.path.join(out, 'none.json')); o, tr = mesher.build(v, at, m.get('tints'), m.get('luz', 15)); p = os.path.join(out, 'mapas', nome); at.save(p + '.png', '/tmp/%s.json' % nome); aj = json.load(open('/tmp/%s.json' % nome)); mesher.write(p + '.wasm', o, tr, aj['w'], aj['h'])
    m.update(blocos=n, quads=(len(o.pos) + len(tr.pos)) // 4); json.dump(m, open(p + '.json', 'w')); print(nome, n, 'blocos', m['quads'], 'faces', os.path.getsize(p + '.wasm') >> 10, 'KB  monta %.0fs malha %.0fs' % (t1 - t, time.time() - t1), flush=True)

if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(os.path.join(out, 'mapas'), exist_ok=True); ps = [Process(target=malha, args=(out, *a.split('='))) for a in sys.argv[2:]]; [p.start() for p in ps]; [p.join() for p in ps]
