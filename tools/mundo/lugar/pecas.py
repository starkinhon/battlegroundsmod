"""python3 pecas.py <place> <out dir>: the pieces already approved by Stark that the place keeps, written block by block for its generator. y 0 is the first air over the ground."""
import os, sys
A = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [A + '/..', A + '/../../arenas', A + '/../../structures']
lugar, out = sys.argv[1:3]; P = {}
if lugar == 'deserto': import deserto; P = dict(nave=deserto.nave, pod=deserto.pod, caida=deserto.caida)
with open(out + '/pecas.txt', 'w') as o:
    for n, f in P.items():
        from furni import finish
        v = f(); finish(v); b = {k: s.replace('minecraft:', '') for k, s in v.b.items() if s}; o.write('P %s\n' % n); [o.write('%d %d %d %s\n' % (*k, s)) for k, s in b.items()]
        print(n, len(b), [min(k[i] for k in b) for i in range(3)], [max(k[i] for k in b) for i in range(3)])
