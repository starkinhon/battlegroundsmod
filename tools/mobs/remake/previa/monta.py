"""python3 monta.py <pasta dos .bin e hoje-*.jpg> <saída>: junta a página da prévia, com os modelos em .js"""
import sys, os, base64, shutil
M, S = sys.argv[1:3]; os.makedirs(S, exist_ok=True); A = os.path.dirname(os.path.abspath(__file__))
for f in ('index.html', 'tintas.js', 'motor.js', 'anim.js', 'mundo.js', 'jogo.js', 'plano.js', 'pagina.js'): shutil.copy(os.path.join(A, f), S)
for t in ('raptor', 'tiranossauro', 'saibaman', 'soldado'):
    shutil.copy(f'{M}/hoje-{t}.jpg', S)
    for x in ('', '_l'): open(f'{S}/m-{t}{x}.js', 'w').write(f"MODELO['{t}{x}'] = '{base64.b64encode(open(f'{M}/{t}{x}.bin', 'rb').read()).decode()}';\n")
