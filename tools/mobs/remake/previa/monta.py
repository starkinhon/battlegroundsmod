"""python3 monta.py <pasta dos .bin e hoje-*.jpg> <saída>: junta a página da prévia, com os modelos em .js"""
import sys, os, re, glob, json, base64, shutil
M, S = sys.argv[1:3]; os.makedirs(S, exist_ok=True); A = os.path.dirname(os.path.abspath(__file__)); W = os.path.join(A, '../../../mundo')
for f in glob.glob(A + '/*.js') + [A + '/index.html']:
    if os.path.basename(f) not in ('ver.js', 'poses.js', 'prova.js', 'foto.js'): shutil.copy(f, S)
ceu = {os.path.basename(f)[:-5]: open(f).read() for f in glob.glob(W + '/ceus/*.glsl')}; ceu['base'] = open(W + '/pagina/base.glsl').read()
open(f'{S}/ceus.js', 'w').write('const CEUS = ' + json.dumps({k: re.sub(r'\n\s+', '\n', re.sub(r'//.*', '', v)) for k, v in ceu.items()}) + ';')
tipos = ['bandido', 'chifrudo', 'raptor', 'tiranossauro', 'saibaman', 'soldado'] + [t for f in sorted(glob.glob(A + '/ia_*.js')) for t in re.findall(r"^mob\('(\w+)'", open(f).read(), re.M)]
tipos += [m for f in glob.glob(A + '/ia_*.js') for L in re.findall(r'^  modelos: (.*)$', open(f).read(), re.M) for m in re.findall(r"\[+'(\w+)'", L) if m not in tipos]
for t in tipos:
    if os.path.exists(f'{M}/hoje-{t}.jpg'): shutil.copy(f'{M}/hoje-{t}.jpg', S)
    open(f'{S}/m-{t}.js', 'w').write(f"MODELO['{t}'] = '{base64.b64encode(open(f'{M}/{t}.bin', 'rb').read()).decode()}';\n")
print(len(tipos), 'mobs')
