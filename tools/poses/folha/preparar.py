# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
# Prepara a pasta de um golpe novo, com a textura do personagem e o exemplo pra editar:
#   python3 tools/poses/folha/preparar.py <pasta> [textura.png de textures/entity]
import base64, json, os, shutil, struct, sys

AQUI = os.path.dirname(os.path.abspath(__file__))
A = os.path.join(AQUI, '../../../src/main/resources/assets/soulsbattlegrounds/')
pasta, skin = sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else 'nanami.png'
site = os.path.join(pasta, 'site')
if os.path.exists(os.path.join(site, 'combo.js')):
    sys.exit('ja existe um golpe em ' + site)
os.makedirs(site, exist_ok=True)
for f in ('index.html', 'rig.js', 'cena.js', 'pagina.js'):
    shutil.copy(os.path.join(AQUI, f), site)
for f in ('rig.js', 'conferir.js', 'exporta.js', 'folha_blender.py', 'monta.py'):
    shutil.copy(os.path.join(AQUI, f), pasta)
shutil.copy(os.path.join(AQUI, 'exemplo_nanami.js'), os.path.join(site, 'combo.js'))
open(os.path.join(pasta, 'combo.js'), 'w').write("module.exports = require('./site/combo.js');\n")
tex = os.path.join(A, 'textures/entity', skin)
lam_tex = os.path.join(A, 'textures/models/nanami_blade.png')
shutil.copy(tex, os.path.join(pasta, 'skin.png'))
shutil.copy(lam_tex, os.path.join(pasta, 'lamTex.png'))
b = open(os.path.join(A, 'models/mesh/nanami_blade.bin'), 'rb').read()
n = struct.unpack('>i', b[:4])[0]
lam = [round(x, 4) for x in struct.unpack('>%df' % (n * 8), b[4:4 + n * 32])]
json.dump(lam, open(os.path.join(pasta, 'lam.json'), 'w'))
url = lambda p: 'data:image/png;base64,' + base64.b64encode(open(p, 'rb').read()).decode()
open(os.path.join(site, 'dados.js'), 'w').write('const DADOS=' + json.dumps({'skin': url(tex), 'lamTex': url(lam_tex), 'lam': lam}, separators=(',', ':')) + ';\n')
print('pronto:', pasta)
