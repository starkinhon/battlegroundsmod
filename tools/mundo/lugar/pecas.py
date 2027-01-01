"""python3 pecas.py <place> <out dir>: the pieces already approved by Stark that the place keeps, written block by block for its generator. y 0 is the first air over the ground."""
import os, sys
A = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [A + '/..', A + '/../../arenas', A + '/../../structures']
lugar, out = sys.argv[1:3]; P = {}
if lugar == 'deserto': import deserto; P = dict(nave=deserto.nave, pod=deserto.pod, caida=deserto.caida)
if lugar == 'picos': import deserto, terras; P = dict(pod=deserto.pod, boo=terras.boo)
if lugar == 'karin': import karin; P = dict(torre=karin.torre, palacio=karin.palacio)
if lugar in ('paozu', 'sul'):
    import paozu, kame; from grid import Grid
    def goku(): g = Grid((-34, -3, -34), (34, 40, 34), 15); paozu.casa(g, 0); v = g.to_vox(); paozu.dentro(v, 0); return v
    def casa_kame(): g = Grid((-20, -12, -30), (22, 44, 20), 15); kame.casca(g); v = g.to_vox(); kame.dentro(v); return v
    P = dict(goku=goku) if lugar == 'paozu' else dict(kame=casa_kame)
if lugar == 'namek':
    import planeta, deserto; from grid import Grid
    def nave(): g = Grid((-44, -2, -44), (44, 42, 50), 77); planeta.nave(g, 0, 0, 0); v = g.to_vox(); planeta.nave_dentro(v, 0, 0, 0); return v
    def capsula(): g = Grid((-20, -2, -20), (20, 32, 22), 77); planeta.capsula(g, 0, 0, 0); v = g.to_vox(); planeta.capsula_dentro(v, 0, 0, 0); return v
    P = dict(nave=nave, capsula=capsula, pod=deserto.pod)
with open(out + '/pecas.txt', 'w') as o:
    for n, f in P.items():
        from furni import finish
        v = f(); finish(v); b = {k: s.replace('minecraft:', '') for k, s in v.b.items() if s}; o.write('P %s\n' % n); [o.write('%d %d %d %s\n' % (*k, s)) for k, s in b.items()]
        print(n, len(b), [min(k[i] for k in b) for i in range(3)], [max(k[i] for k in b) for i in range(3)])
