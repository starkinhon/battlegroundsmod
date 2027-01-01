"""python3 pecas.py <out.txt>: the pieces already approved by Stark (Capsule Corporation, Cell's ring, Buu's house, Goku's house), written block by block for Terras.java.
y 0 is the first air over the ground, as in the builders."""
import os, sys
A = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [A + '/..', A + '/../../arenas', A + '/../../structures']
import previa, terras, capsula, paozu
from furni import finish
from grid import Grid
def goku():
    g = Grid((-24, -3, -24), (24, 24, 24), 15); paozu.casa(g, 0); v = g.to_vox(); paozu.dentro(v, 0); return v
with open(sys.argv[1], 'w') as o:
    for n, f in (('capsula', capsula.capsula), ('ringue', terras.ringue), ('boo', terras.boo), ('goku', goku)):
        v = f()
        if n == 'capsula': capsula.maquina(v, 26, 0, 27)
        finish(v); b = {k: s.replace('minecraft:', '') for k, s in v.b.items() if s}; o.write('P %s\n' % n); [o.write('%d %d %d %s\n' % (*k, s)) for k, s in b.items()]
        q = list(b); print(n, len(b), [min(k[i] for k in q) for i in range(3)], [max(k[i] for k in q) for i in range(3)])
