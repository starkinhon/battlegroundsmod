"""python3 tools/mundo/pagina/monta.py <out>: index.html and pagina.json of the places whose mesh is in <out>/mapas."""
import json, os, sys
A = os.path.dirname(os.path.abspath(__file__)); out = sys.argv[1]; L = json.load(open(A + '/lugares.json')); P = {}
for k, q in L.items():
    p = '%s/mapas/%s.json' % (out, k)
    if os.path.exists(p): P[k] = dict(json.load(open(p)), **q)
C = {f[:-5]: open(A + '/../ceus/' + f).read() for f in os.listdir(A + '/../ceus') if any(f[:-5] == q['ceu'] for q in P.values())}
h = open(A + '/index.html').read().replace('/*BASE*/', open(A + '/base.glsl').read()).replace('/*CEUS*/', json.dumps(C)); open(out + '/index.html', 'w').write(h); json.dump(P, open(out + '/pagina.json', 'w'), ensure_ascii=False)
