"""python3 tools/mundo/pagina/monta.py <out> [list, lugares or biomas]: index.html and pagina.json of the places of the list whose mesh is in <out>/mapas."""
import json, os, sys
A = os.path.dirname(os.path.abspath(__file__)); out = sys.argv[1]; qual = sys.argv[2] if len(sys.argv) > 2 else 'lugares'; L = json.load(open(A + '/%s.json' % qual)); P = {}
for k, q in L.items():
    p = '%s/mapas/%s.json' % (out, k)
    if os.path.exists(p): P[k] = dict(json.load(open(p)), **q)
    v = '%s/mapas/%s_antes.json' % (out, k)                                          # the same ground with the old pieces, to compare
    if k in P and os.path.exists(v): P[k]['par'] = k + '_antes'; P[k + '_antes'] = dict(json.load(open(v)), **dict(q, par=k, velho=1, texto=q.get('antes', 'O mesmo chão, com as árvores e formações como estão no mod hoje.')))
C = {f[:-5]: open(A + '/../ceus/' + f).read() for f in os.listdir(A + '/../ceus') if any(f[:-5] == q['ceu'] for q in P.values())}
h = open(A + '/index.html').read()
if qual == 'biomas': h = h.replace('<title>Mundo Souls novo</title>', '<title>Biomas do Mundo Souls</title>').replace(h.split('name="claude:search" content="')[1].split('"')[0], 'Prévia 3D em blocos da aparência nova dos biomas do Mundo Souls. A pessoa escolhe o bioma e a câmera, gira e anda pela cena.')
h = h.replace('/*BASE*/', open(A + '/base.glsl').read()).replace('/*CEUS*/', json.dumps(C)); open(out + '/index.html', 'w').write(h); json.dump(P, open(out + '/pagina.json', 'w'), ensure_ascii=False)
