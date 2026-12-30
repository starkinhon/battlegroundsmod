"""The preview page of a new arena beside the one in the mod (preview/mapas.html with two or three entries).

  MC_ASSETS=<extracted client jar> python3 tools/arenas/previa.py <out dir> <module:builder> <arena id in the mod>   (RAPIDO=1: no passes)
"""
import importlib, json, os, sys, time
from multiprocessing import Process
sys.path.insert(0, os.path.dirname(__file__))
import build, mapas
from onigashima import broken

def main():
    out, ref, aid = sys.argv[1:4]; os.makedirs(os.path.join(out, 'mapas'), exist_ok=True); t = time.time()
    mod, fn = ref.split(':'); f = getattr(importlib.import_module(mod), fn); build.ARENAS['nova'] = f
    if os.environ.get('RAPIDO'):
        v, m = f(); from furni import finish; finish(v)
    elif os.environ.get('LUZ'):
        v, m = f(); from furni import finish; print(build.light(v, m), 'luzes'); finish(v)
    else:
        v, m, log = build.make('nova'); print('luzes, pretos, soltos, apoios', log)
    print(len(v.b), 'blocos %.0fs' % (time.time() - t), flush=True)
    m['minY'] = min(k[1] for k in v.b); m['maxY'] = max(k[1] for k in v.b); m['noite'] = m.get('skyLight', 15) <= 4
    m['fechada'] = m['noite'] and m.get('skyLight') == 0
    jobs = [('nova', lambda: mapas.mesh(out, 'nova', v, m, m.get('tints'), m.get('skyLight', 15)))]
    if not os.environ.get('RAPIDO') and not os.environ.get('LUZ'):
        jobs += [('quebrada', lambda: mapas.mesh(out, 'quebrada', broken(v), dict(m), m.get('tints'), m.get('skyLight', 15))), ('hoje', lambda: mapas.one((out, aid)))]
    def run(k, j):
        r = j(); r = r[1] if isinstance(r, tuple) else r; json.dump(r, open(os.path.join(out, k + '.parte'), 'w'), ensure_ascii=False)
    ps = [Process(target=run, args=q) for q in jobs]; [p.start() for p in ps]; [p.join() for p in ps]
    M = {}
    for k, _ in jobs: p = os.path.join(out, k + '.parte'); M[k] = json.load(open(p)); os.remove(p)
    if 'hoje' in M:
        for e in ('png', 'wasm'): os.replace(os.path.join(out, 'mapas', aid + '.' + e), os.path.join(out, 'mapas', 'hoje.' + e))
    for k in M: M[k]['nome'] = m['nome']
    json.dump(M, open(os.path.join(out, 'mapas.json'), 'w'), ensure_ascii=False, indent=1)

if __name__ == '__main__':
    main()
