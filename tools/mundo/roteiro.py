"""python3 tools/mundo/roteiro.py <place> [x y z] > tools/roteiros/<name>.txt: a game script that takes the preview's own shots of a place
(pagina/lugares.json) in the game, x y z = where the page's 0 0 0 is. Compare them with the page's: JOGO = PRÉVIA."""
import json, math, os, sys
L = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'pagina/lugares.json')))
k = sys.argv[1]; o = [int(a) for a in sys.argv[2:5]] or [0, 63, 0]
for i, c in enumerate(L[k]['cams']):
    a, b = c[1], c[2]; x, y, z = (a[j] + o[j] for j in range(3)); dx, dy, dz = (b[j] - a[j] for j in range(3))
    print('devc camera fixa %.2f %.2f %.2f %.2f %.2f' % (x, y, z, math.degrees(math.atan2(-dx, dz)), -math.degrees(math.atan2(dy, math.hypot(dx, dz))))); print('espera 60'); print('devc print mundo/%s_%d' % (k, i))
