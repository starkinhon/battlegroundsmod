"""junta a página da prévia numa pasta: python3 monta.py destino modelo[,modelo] pasta_esc"""
import sys, os, shutil
A = os.path.dirname(os.path.abspath(__file__)); d, ms, pe = sys.argv[1:4]; os.makedirs(d, exist_ok=True); L = ms.split(',')
for f in ['nucleo.js', 'palco.js', 'comum.glsl'] + [m + e for m in L for e in ('.js', '.glsl')]: shutil.copyfile(f'{A}/{f}', f'{d}/{f}'.replace('.glsl', '.txt'))
for m in L: shutil.copyfile(f'{pe}/{m}.esc', f'{d}/{m}.bin')
open(d + '/index.html', 'w').write(open(A + '/pagina.html').read().replace('<!--MODELOS-->', ''.join(f'<script src="{m}.js"></script>' for m in L)))
