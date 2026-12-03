"""Checagem do mod id (troca do id antigo pro soulsbattlegrounds, 2026-12-03). Roda no CI; sai com 1 se achar erro.

1) Nenhum arquivo do repo (texto, e todo arquivo gzip descompactado: .nbt, .gz, arenas .bin) pode ter o id antigo. Exceções de propósito:
   o pacote Java com.starkinhon.<antigo> (nome interno do código, o jogador nunca vê), o endereço do repositório no
   GitHub e o nome do arquivo .jar.
2) O id novo tem que bater em todo lugar: gradle.properties, BattlegroundsMod.MODID, pasta assets/<id>, data/<id>
   e o arquivo <id>.mixins.json.
3) Todo caminho de asset nosso escrito no código Java ("textures/...png", "sounds/...ogg", "ui/...json" etc.) tem que
   existir em assets/<id>/. Os caminhos montados em pedaços ("textures/entity/" + nome) ficam de fora.
4) sounds.json: todo .ogg citado existe, todo som registrado no ModSounds está no sounds.json e toda legenda
   (subtitle) tem texto em en_us e pt_br.
5) particles/*.json: toda textura de partícula existe.

python3 tools/modid/check.py
"""
import gzip, json, os, re, subprocess, sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
os.chdir(ROOT)
OLD = 'battlegrounds' + 'mod'  # montado em pedaços pra este arquivo não se acusar
ALLOWED = [
    re.compile(r'com[./\\]starkinhon[./\\]' + OLD),           # pacote Java
    re.compile(r'starkinhon/' + OLD + r'(?![A-Za-z0-9_])'),  # repositório no GitHub
    re.compile(OLD + r'-[0-9]'),                              # nome do .jar (battlegroundsmod-0.1.0.jar)
    re.compile(r"archivesName = '" + OLD + "'"),            # nome do .jar no build.gradle
]
bad = []

props = dict(l.split('=', 1) for l in open('gradle.properties', encoding='utf-8').read().splitlines()
             if '=' in l and not l.lstrip().startswith('#'))
MODID = props['mod_id'].strip()

# 1) id antigo sobrando
files = subprocess.run(['git', 'ls-files', '-z'], capture_output=True, check=True).stdout.decode().split('\0')
for f in filter(None, files):
    if not os.path.isfile(f):
        continue
    if OLD in f and not any(p.search(f) for p in ALLOWED):
        bad.append('id antigo no NOME do arquivo: ' + f)
    raw = open(f, 'rb').read()
    if raw[:2] == b'\x1f\x8b':  # qualquer arquivo gzip (.nbt, .gz, arenas .bin)
        try:
            raw = gzip.decompress(raw)
        except OSError:
            pass
        if OLD.encode() in raw:
            bad.append('id antigo dentro do arquivo compactado: ' + f)
        continue
    if OLD.encode() not in raw:
        continue
    try:
        text = raw.decode('utf-8')
    except UnicodeDecodeError:
        bad.append('id antigo em arquivo binário: ' + f)
        continue
    for n, line in enumerate(text.splitlines(), 1):
        rest = line
        for p in ALLOWED:
            rest = p.sub('', rest)
        if OLD in rest:
            bad.append('id antigo: %s:%d: %s' % (f, n, line.strip()[:140]))

# 2) id novo consistente
A = os.path.join('src', 'main', 'resources', 'assets')
D = os.path.join('src', 'main', 'resources', 'data')
main = open('src/main/java/com/starkinhon/%s/BattlegroundsMod.java' % OLD, encoding='utf-8').read()
m = re.search(r'MODID\s*=\s*"([^"]+)"', main)
if not m or m.group(1) != MODID:
    bad.append('BattlegroundsMod.MODID (%s) diferente do mod_id do gradle.properties (%s)' % (m and m.group(1), MODID))
for p in (os.path.join(A, MODID), os.path.join(D, MODID), os.path.join('src', 'main', 'resources', MODID + '.mixins.json')):
    if not os.path.exists(p):
        bad.append('faltando: ' + p)
OURS = set(os.listdir(A))

# 3) caminhos de asset escritos no Java
LIT = re.compile(r'"(?:([a-z0-9_.-]+):)?((?:textures|sounds|models|geo|animations|shaders|particles|font|fx|ui|blocky|'
                 r'hashirama|shenlong|lang)/[A-Za-z0-9_./-]+\.(?:png|ogg|json|obj|mtl|fsh|vsh|glsl))"')
for base in ('src/main/java', 'src/dev/java'):
    for dp, _, fs in os.walk(base):
        for fn in fs:
            if not fn.endswith('.java'):
                continue
            path = os.path.join(dp, fn)
            for n, line in enumerate(open(path, encoding='utf-8'), 1):
                # textura do próprio Minecraft (withDefaultNamespace, "minecraft", VANILLA): não é nossa
                if re.search(r'withDefaultNamespace|"minecraft"|VANILLA', line):
                    continue
                for ns, p in LIT.findall(line):
                    if ns and ns not in OURS:
                        continue
                    where = [ns] if ns else sorted(OURS)
                    if not any(os.path.exists(os.path.join(A, w, p)) for w in where):
                        bad.append('asset faltando: %s:%d -> %s' % (path, n, (ns + ':' if ns else '') + p))

# 4) sons
def lang(code):
    try:
        return json.load(open(os.path.join(A, MODID, 'lang', code + '.json'), encoding='utf-8'))
    except FileNotFoundError:
        return {}
en, pt = lang('en_us'), lang('pt_br')
for ns in OURS:
    sj = os.path.join(A, ns, 'sounds.json')
    if not os.path.exists(sj):
        continue
    sounds = json.load(open(sj, encoding='utf-8'))
    for ev, d in sounds.items():
        for s in d.get('sounds', []):
            name, typ = (s, 'file') if isinstance(s, str) else (s.get('name'), s.get('type', 'file'))
            if typ == 'event':
                continue
            sns, sp = name.split(':', 1) if ':' in name else ('minecraft', name)
            if sns in OURS and not os.path.exists(os.path.join(A, sns, 'sounds', sp + '.ogg')):
                bad.append('som faltando: %s -> %s' % (ev, name))
        sub = d.get('subtitle')
        if sub and (sub not in en or sub not in pt):
            bad.append('legenda sem texto (en_us/pt_br): %s -> %s' % (ev, sub))
    if ns == MODID:
        reg = re.findall(r'\bregister\("([a-z0-9_./]+)"\)', open(
            'src/main/java/com/starkinhon/%s/ModSounds.java' % OLD, encoding='utf-8').read())
        for r in reg:
            if r not in sounds:
                bad.append('som registrado no ModSounds sem entrada no sounds.json: ' + r)

# 5) partículas
for ns in OURS:
    pd = os.path.join(A, ns, 'particles')
    if not os.path.isdir(pd):
        continue
    for fn in os.listdir(pd):
        if not fn.endswith('.json'):
            continue
        for t in json.load(open(os.path.join(pd, fn), encoding='utf-8')).get('textures', []):
            tns, tp = t.split(':', 1) if ':' in t else ('minecraft', t)
            if tns in OURS and not os.path.exists(os.path.join(A, tns, 'textures', 'particle', tp + '.png')):
                bad.append('textura de partícula faltando: %s -> %s' % (fn, t))

for b in bad:
    print(b)
print('checagem do mod id (%s): %d problema(s)' % (MODID, len(bad)))
sys.exit(1 if bad else 0)
