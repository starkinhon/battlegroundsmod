"""MC_ASSETS=<client jar> python3 tools/mundo/previa.py <out> <module:builder>=<name> ...   meshes of places for the page (pagina/)."""
import importlib, json, os, sys, time
from multiprocessing import Process
import ruido, mesher, mapas
from furni import finish

def malha(out, ref, nome):
    t = time.time(); mod, fn = ref.split(':'); v, m = getattr(importlib.import_module(mod), fn)(); t1 = time.time(); finish(v); b = v.b; n = sum(1 for s in b.values() if s not in ('minecraft:air', 'miolo', 'minecraft:miolo'))
    b = v.b = {k: 'miolo' if s.endswith('miolo') else s for k, s in b.items() if s != 'minecraft:air'}; full = {k for k, s in b.items() if mapas._full(s)}
    for x, y, z in full:
        if (x+1,y,z) in full and (x-1,y,z) in full and (x,y+1,z) in full and (x,y-1,z) in full and (x,y,z+1) in full and (x,y,z-1) in full: b[x, y, z] = 'miolo'
    at = mesher.Atlas(os.path.join(out, 'none.json')); o, tr = mesher.build(v, at, m.get('tints'), m.get('luz', 15)); p = os.path.join(out, 'mapas', nome); at.save(p + '.png', '/tmp/%s.json' % nome); aj = json.load(open('/tmp/%s.json' % nome)); mesher.write(p + '.wasm', o, tr, aj['w'], aj['h'])
    m.update(blocos=n, quads=(len(o.pos) + len(tr.pos)) // 4); json.dump(m, open(p + '.json', 'w')); print(nome, n, 'blocos', m['quads'], 'faces', os.path.getsize(p + '.wasm') >> 10, 'KB  monta %.0fs malha %.0fs' % (t1 - t, time.time() - t1), flush=True)

if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(os.path.join(out, 'mapas'), exist_ok=True); ps = [Process(target=malha, args=(out, *a.split('='))) for a in sys.argv[2:]]; [p.start() for p in ps]; [p.join() for p in ps]
