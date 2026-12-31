"""python3 monta.py <pasta dos .bin e hoje-*.jpg> <saída>: junta a página da prévia, com os modelos em .js"""
import sys, os, base64, shutil
M, S = sys.argv[1:3]; os.makedirs(S, exist_ok=True); A = os.path.dirname(os.path.abspath(__file__))
for f in ('index.html', 'motor.js', 'anim.js', 'mundo.js', 'jogo.js', 'plano.js', 'pagina.js'): shutil.copy(os.path.join(A, f), S)
for t in ('bandido', 'chifrudo', 'raptor', 'tiranossauro', 'saibaman', 'soldado'):
    shutil.copy(f'{M}/hoje-{t}.jpg', S)
    open(f'{S}/m-{t}.js', 'w').write(f"MODELO['{t}'] = '{base64.b64encode(open(f'{M}/{t}.bin', 'rb').read()).decode()}';\n")
