"""MC_ASSETS=<client assets> python3 monta.py <place> <work dir> <out dir> [half]: signs, pieces and clothes of the place, its generator (<Place>.java over Mundo.java), the mesher (Shibuya's) and the page with <place>.js inside."""
import gzip, json, os, re, shutil, struct, subprocess, sys
A = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [A + '/..', A + '/../../arenas', A + '/../../structures']
import numpy as np, mesher, previa
from PIL import Image
lugar, sb, out = sys.argv[1:4]; raio = sys.argv[4] if len(sys.argv) > 4 else '180'; env = {k: v for k, v in os.environ.items() if k not in ('JAVA_TOOL_OPTIONS', '_JAVA_OPTIONS')}; os.makedirs(out, exist_ok=True); os.makedirs(sb, exist_ok=True); cls = sb + '/cls'; J_ = lugar[0].upper() + lugar[1:]; AQ = os.environ.get('SO_PASTA', A) # where <Place>.java and <place>.js are; away from here, all the places come along to be borrowed from
if not os.environ.get('SO_BLOCOS'): [subprocess.run([sys.executable, '-W', 'ignore', A + '/' + k, lugar, sb], check=True) for k in ('placas.py', 'pecas.py', 'roupas.py')]
subprocess.run(['javac', '-nowarn', '-d', cls, A + '/Mundo.java', *(A + '/' + k for k in ('Casas.java',) if os.path.exists(A + '/' + k)), *([A + '/Bosque.java'] + [A + '/../../../src/main/java/com/starkinhon/battlegroundsmod/world/%sGen.java' % k for k in ('LeafTree', 'DeathTree', 'Crown', 'Desert', 'Bones', 'Vale', 'Templo', 'Jjk', 'FlorestaNegra', 'Hanami', 'Dagon', 'Kyoto', 'Aldeia')] + ([A + '/../../../src/main/java/com/starkinhon/battlegroundsmod/world/%s.java' % k for k in ('NamekTerrain', 'LandNoise')] if lugar == 'namek' else []) + [A + '/%s.java' % k for k in ('Vila', 'Santo', 'Antigo', 'Dragao', 'Salas')] if AQ != A or re.search('extends (Bosque|Vila|Santo|Antigo|Dragao|Salas)', open(A + '/' + J_ + '.java').read()) else []), *([A + '/%s.java' % k for k in ('Morte', 'Folha', 'Chuva', 'Vale', 'Nevoa')] + [A + '/../../../src/main/java/com/starkinhon/battlegroundsmod/world/MyobokuGen.java', AQ + '/Missao.java'] if AQ != A else []), AQ + '/' + J_ + '.java', A + '/../shibuya/Malha.java'], check=True, env=env); subprocess.run(['java', '-Xmx4g', '-cp', cls, 'com.starkinhon.battlegroundsmod.world.' + J_, sb + '/placas.txt', sb + '/pecas.txt', sb + '/vox.bin', raio], check=True, env=env)
f = open(sb + '/vox.bin', 'rb'); f.read(12); n = struct.unpack('>i', f.read(4))[0]; pal = [f.read(struct.unpack('>H', f.read(2))[0]).decode() for _ in range(n)]
DIR = {'down': 0, 'up': 1, 'north': 2, 'south': 3, 'west': 4, 'east': 5}; tex = {}; cores = {(255, 255, 255): 0, 'grass': 1, 'foliage': 2}
BRILHA = ('polen_dourado', 'veio_amaldicoado', 'fungo_amaldicoado', 'olho_amaldicoado', 'rachado_de_magma', 'brasa', 'sea_lantern', 'froglight', 'letreiro_', 'luz_', 'lanterna_vermelha', 'maquina_de_bebida', 'coroa_de_led', 'placa_do_metro', 'end_rod', 'letreiro_capsula', 'redstone_lamp[lit=true]')
def camada(t): return tex.setdefault(t, len(tex))
def lanterna(): # new block of the mod: a red paper lantern
    els = [([4, 1, 4], [12, 13, 12], 'pele'), ([5, 0, 5], [11, 1, 11], 'aro'), ([5, 13, 5], [11, 14, 11], 'aro'), ([7, 14, 7], [9, 16, 9], 'aro')]; r = []
    for a, b, t in els:
        for fc, d in DIR.items(): c = mesher.face_corners(a, b, fc); u0, v0, u1, v1 = mesher.default_uv(a, b, fc); r.append((-1, d, camada('lanterna:' + t), 8 if t == 'pele' else 0, c, [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]))
    return r
def cubo_liso(t, fl): return [(d, d, camada(t), fl, mesher.face_corners([0] * 3, [16] * 3, fc), [(0, 0), (16, 0), (16, 16), (0, 16)]) for fc, d in DIR.items()]
def faces(s):
    if 'kubikiribocho_fincada' in s: return [] if 'half=upper' in s else espada(dict(north=0, east=90, south=180, west=270)[re.search('facing=(\\w+)', s).group(1)])
    if s.startswith('minecraft:water['): return cubo_liso('novo:agua', 64)
    if s.startswith('minecraft:lava['): return cubo_liso('block/lava_still', 104)
    if s.endswith('agua_caindo'): return cubo_liso('novo:cascata', 80)
    if s.endswith(':shoji') or s.endswith('vitrine_acesa'): return cubo_liso('soulsbattlegrounds:block/' + s.split(':')[-1], 112)
    if 'vidro_aceso' in s: return cubo_liso('novo:' + s.split(':')[-1], 48)
    if s.endswith('lanterna_vermelha'): return lanterna()
    if 'maquina_nova' in s:
        c, y, d = s.split('_')[-3:]; return [(k, k, camada('novo:maq_%s_%s' % (c, y if fc == d else 'lado')), 8 if fc == d and y == '2' else 0, mesher.face_corners([0] * 3, [16] * 3, fc), [(0, 0), (16, 0), (16, 16), (0, 16)]) for fc, k in DIR.items()]
    name, _ = mesher.split_state(s); r = []; glow = any(k in s for k in BRILHA); fol = mesher.leafy(name) or 'leaves' in name or 'folhas_' in name
    for ref, xr, yr, _l in mesher.variants(s):
        t, els, ao = mesher.model(ref)
        for e in els or []:
            a, b = e['from'], e['to']
            for face, fd in e['faces'].items():
                tx = mesher.resolve_tex(t, fd.get('texture', '#missing'))
                if not tx: continue
                uv = fd.get('uv') or mesher.default_uv(a, b, face); u0, v0, u1, v1 = uv; c = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]; k = (fd.get('rotation', 0) // 90) % 4; c = c[k:] + c[:k]; ps = [mesher.rot_block(mesher.rot_el(p, e.get('rotation')), xr, yr) for p in mesher.face_corners(a, b, face)]
                
                if 'petals' in name and face == 'down': continue
                cull = fd.get('cullface'); tint = (2 if fol else 1) if 'tintindex' in fd else 0; nd = DIR[mesher.rot_dir(face, xr, yr)] if e.get('shade', True) else 1; r.append((DIR[mesher.rot_dir(cull, xr, yr)] if cull else -1, nd, camada(tx), (8 if glow or 'neoforge_data' in e else 0) | tint << 4, ps, c))
    return r
def espada(giro): # the stuck sword is a mesh of its own (.obj): each triangle takes the colour of its middle, from a palette
    import mesher as M; B = os.path.join(M._root('soulsbattlegrounds'), 'models/block/kubikiribocho_fincada.obj'); im = np.array(Image.open(os.path.join(M._root('soulsbattlegrounds'), 'textures/block/kubikiribocho_fincada.png')).convert('RGB')).astype(int); v, t, r = [], [], []; L = camada('novo:paleta_espada')
    for l in open(B):
        q = l.split()
        if l.startswith('v '): v.append([float(a) * 16 for a in q[1:4]])
        elif l.startswith('vt '): t.append([float(a) for a in q[1:3]])
        elif l.startswith('f '):
            i = [[int(a) - 1 for a in k.split('/')[:2]] for k in q[1:]]; uv = np.mean([t[k[1]] for k in i], 0); c = im[int(uv[1] % 1 * im.shape[0]) % im.shape[0], int(uv[0] % 1 * im.shape[1]) % im.shape[1]]; k = ESP.setdefault(tuple(int(a) >> 4 for a in c), len(ESP)) % 256; ps = [M.rot_block(tuple(v[a[0]]), 0, giro) for a in i]; ps += [ps[-1]] * (4 - len(ps)); n = np.cross(np.subtract(ps[1], ps[0]), np.subtract(ps[2], ps[0])); e = int(np.argmax(np.abs(n))); d = {0: (4, 5), 1: (0, 1), 2: (2, 3)}[e][int(n[e] > 0)]; u, w = k % 16 + .5, k // 16 + .5; r.append((-1, d, L, 0, ps, [(u, w)] * 4))
    return r
ESP = {}
def escreve(o, q): o.write(struct.pack('>i', len(q))); [o.write(struct.pack('>4i', *f[:4]) + b''.join(struct.pack('>5i', *(int(round(v * 8)) for v in p), int(round(u[0] * 8)), int(round(u[1] * 8))) for p, u in zip(f[4], f[5]))) for f in q]
with open(sb + '/estados.bin', 'wb') as o:
    o.write(struct.pack('>i', n))
    for s in pal:
        if s == 'air': o.write(bytes(3)); escreve(o, []); continue
        nm = mesher.split_state(s)[0]; s = s if ':' in s else 'minecraft:' + s; agua = nm in ('water',) or 'agua_caindo' in s; full = not agua and not s.endswith('lanterna_vermelha') and ('vidro_aceso' in s or 'maquina_nova' in s or nm in ('packed_ice', 'blue_ice') or mesher.is_full(s)); j = 1 if nm.endswith('_pane') or nm == 'iron_bars' else 2 if nm.endswith('_fence') else 3 if nm.startswith('guarda_corpo') else 4 if nm == 'alambrado' else 0; tr = 'vidro_aceso' not in s and (mesher.is_translucent(s) or 'glass' in nm); cubo = len(faces(s)) == 6 and not j
        if nm == 'glass' or agua: tr = True; cubo = True
        o.write(bytes([full, (2 if cubo else 1) if tr else 0, j]))
        if j:
            for k in range(16): escreve(o, faces('%s[east=%s,north=%s,south=%s,west=%s,waterlogged=false]' % (s, *('true' if k >> i & 1 else 'false' for i in (1, 0, 2, 3)))))
        else: escreve(o, faces(s))
def textura_de_entidade(t): # a piece of a texture of bed or chest, as previa.py names it
    n, c = t.split('@'); ns, p = n.split(':'); x, y, w, h, k = c.split(','); q = Image.open(os.path.join(mesher._root(ns), 'textures', p + '.png')).convert('RGBA').crop((int(x), int(y), int(x) + int(w), int(y) + int(h)))
    if k == 'v': q = q.transpose(Image.FLIP_TOP_BOTTOM)
    if k in 'lr': q = q.transpose(Image.ROTATE_90 if k == 'l' else Image.ROTATE_270)
    o = Image.new('RGBA', (16, 16)); o.paste(q, (0, 0)); return o
def imagem(t):
    if t == 'novo:paleta_espada':
        a = np.zeros((16, 16, 4), np.uint8); a[..., 3] = 255
        for c, k in ESP.items():
            if k < 256: a[k // 16, k % 16, :3] = [v * 16 + 8 for v in c]
        return a
    if t.startswith('novo:maq_'): # a drinks machine: two shelves of cans behind lit glass, buttons, then the panel and the slot
        _, c, y = t.split('_'); b = dict(azul=(38, 92, 190), branca=(228, 230, 234), vermelha=(196, 34, 40), preta=(40, 42, 50))[c]; a = np.zeros((16, 16, 4), np.uint8); a[...] = (*b, 255); a[:, 0] = a[:, 15] = (*(int(v * .7) for v in b), 255)
        if y == '2':
            a[1:15, 1:15] = (232, 242, 250, 255); L = [(214, 40, 44), (40, 120, 214), (250, 190, 40), (60, 160, 90), (240, 240, 240), (120, 60, 160)]
            for k, r0 in enumerate((2, 7)):
                for i in range(6): a[r0:r0 + 3, 2 + i * 2] = (*L[(i * 5 + k * 2) % 6], 255)
                a[r0 + 3, 1:15] = (150, 158, 168, 255); a[r0 + 4, 2:14:2] = (60, 200, 120, 255)
            a[12:15, 1:15] = (*b, 255); a[13, 3:13] = (255, 255, 255, 255)
        elif y == '1': a[2:6, 10:14] = (30, 32, 38, 255); a[3, 11:13] = (90, 230, 160, 255); a[9:13, 3:13] = (24, 26, 30, 255); a[10, 4:12] = (60, 64, 70, 255); a[15] = (20, 20, 24, 255)
        return a
    if t in ('novo:agua', 'novo:cascata'):
        g = np.random.default_rng(3); a = np.zeros((16, 16, 4)); k = g.random((16, 16)); k = (k + np.roll(k, 1, 1) + np.roll(k, 2, 1) + np.roll(k, -1, 1)) / 4; c = t.endswith('cascata'); branca = c and lugar in ('vale', 'hanami', 'picos', 'paozu', 'treino', 'selos', 'pico'); k = k.T if c else k; a[..., :3] = np.array((206, 224, 232) if branca else (70, 176, 226)) + (k[..., None] - .5) * (190 if branca else 150 if c else 70) + (40 if c else 0); a[..., 3] = 225 if c else 190; return a.clip(0, 255).astype(np.uint8)
    if t.startswith('novo:vidro_aceso'): # a lit room behind a blind
        c = np.array(dict(quente=(255, 208, 128), frio=(214, 232, 255), rosa=(255, 130, 200))[t.split('_')[-1]]); a = np.zeros((16, 16, 4)); a[..., 3] = 255; k = np.linspace(1, .80, 16)[:, None] * np.ones(16); k[::3] *= .93; k[:, 0] *= .72; k[0] *= .72; a[..., :3] = c * k[..., None]; return a.astype(np.uint8)
    if t == 'lanterna:pele': a = np.zeros((16, 16, 4), np.uint8); a[...] = (226, 40, 30, 255); a[::3] = (170, 22, 20, 255); a[5:9, 6:10] = (255, 214, 120, 255); return a
    if t == 'lanterna:aro': return np.full((16, 16, 4), (24, 18, 18, 255), np.uint8)
    q = None
    if '@' in t: q = textura_de_entidade(t)
    if q is None: ns, p = t.split(':') if ':' in t else ('minecraft', t); q = Image.open(os.path.join(mesher._root(ns), 'textures', p + '.png'))
    q = q.convert('RGBA'); q = q.crop((0, 0, q.width, q.width)); return np.array(q if q.width == 16 else q.resize((16, 16), Image.BOX))
Image.fromarray(np.concatenate([imagem(t) for t in tex])).save(out + '/blocos.png', optimize=True); print(len(tex), 'texturas')
subprocess.run(['java', '-Xmx6g', '-cp', cls, 'Malha', sb + '/vox.bin', sb + '/estados.bin', sb + '/geo', sb + '/luz'], check=True, env=env)
for n_ in ('geo', 'luz'):
    b = open(sb + '/' + n_, 'rb').read()
    if n_ == 'geo': c = np.frombuffer(b[16:], '<i2').reshape(-1, 8)[:, :7]; b = b[:16] + c.T.tobytes()              # one column after the other packs far better
    with gzip.GzipFile(out + '/' + n_ + '.wasm', 'wb', 6, mtime=0) as z: z.write(b)
J = json.load(open(sb + '/vox.bin.json')); J['texturas'] = len(tex); J['placas'] = [list(map(int, l.split()[1:3] + l.split()[7:9])) for l in open(sb + '/placas.txt')]; json.dump(J, open(out + '/cidade.json', 'w')); shutil.copy(sb + '/placas.png', out)
open(out + '/index.html', 'w').write(open(A + '/pagina.html').read().replace('/*BASE*/', open(A + '/../pagina/base.glsl').read()).replace('+.018;}', '+.034;}' if AQ != A else '+.018;}').replace('/*LUGAR*/', open(AQ + '/' + lugar + '.js').read()).replace('@TITULO@', re.search(r"titulo:'([^']+)'", open(AQ + '/' + lugar + '.js').read()).group(1)).replace('@BUSCA@', re.search(r"busca:'([^']+)'", open(AQ + '/' + lugar + '.js').read()).group(1))); shutil.copy(sb + '/gente.png', out)

print({k: os.path.getsize(out + '/' + k) >> 10 for k in os.listdir(out)})
