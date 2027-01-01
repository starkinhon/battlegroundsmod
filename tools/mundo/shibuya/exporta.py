"""python3 exporta.py <signs dir>: bakes the city of Shibuya.java into the mod (the blocks by chunk, the signs' picture, what the client draws) and
writes the files of its new blocks. The preview and the game come out of the same generator, so they are the same city. MC_ASSETS as monta.py."""
import json, os, shutil, struct, subprocess, sys, zlib
import numpy as np
A = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [A + '/../../arenas', A + '/../../structures', A + '/../blocos', A]
import mesher
sb = sys.argv[1]; RAIO = 328; RES = A + '/../../../src/main/resources/'; NS = 'soulsbattlegrounds'; tmp = sb + '/jogo'; os.makedirs(tmp, exist_ok=True)
env = {k: v for k, v in os.environ.items() if k not in ('JAVA_TOOL_OPTIONS', '_JAVA_OPTIONS')}
subprocess.run(['javac', '-nowarn', '-d', tmp, A + '/Shibuya.java'], check=True, env=env)
subprocess.run(['java', '-Xmx3g', '-cp', tmp, 'com.starkinhon.battlegroundsmod.world.Shibuya', sb + '/placas.txt', tmp + '/vox.bin', str(RAIO)], check=True, env=env)
f = open(tmp + '/vox.bin', 'rb'); R, Y0, Y1, n = struct.unpack('>4i', f.read(16)); pal = [f.read(struct.unpack('>H', f.read(2))[0]).decode() for _ in range(n)]
N, H = 2 * R + 1, Y1 - Y0 + 1; v = np.frombuffer(f.read(N * N * H * 2), '>u2').astype(np.uint16).reshape(N, N, H).copy()
luzes = np.frombuffer(f.read(4 + 0)[0:0] or f.read(), '>i4').reshape(-1, 6)
nome = lambda s: s.split('[')[0]; KEEP = 0xFFFF
# ---- fences and bars know their neighbours here (nothing is updated while a world is made)
cheio = np.array([False] + [mesher.is_full(s if ':' in s else 'minecraft:' + s) if NS not in s else not any(k in s for k in ('lanterna', 'poste', 'cano', 'grade', 'catraca', 'trilho', 'shoji', 'televisao', 'luz_de', 'folhas', 'letra')) for s in pal[1:]])
vidro = np.array(['glass' in s for s in pal]); folha = np.array(['leaves' in s or 'folhas' in s for s in pal]); id_ = {s: i for i, s in enumerate(pal)}
def novo(s):
    if s not in id_: id_[s] = len(pal); pal.append(s)
    return id_[s]
import faz_blocos
NOVOS = {NS + ':' + n: b['tipo'] for n, b in faz_blocos.C.items()}; cheio &= np.array([nome(s) not in NOVOS for s in pal]); liga = (cheio | vidro) & ~folha
for s in [p for p in pal if nome(p) in ('iron_bars', 'spruce_fence') or NOVOS.get(nome(p)) == 'junta']:
    k = id_[s]; x, z, y = np.nonzero(v == k); m = np.zeros(len(x), int)
    for b, (dx, dz) in enumerate(((0, -1), (1, 0), (0, 1), (-1, 0))):
        X, Z = x + dx, z + dz; ok = (X >= 0) & (X < N) & (Z >= 0) & (Z < N); q = v[X.clip(0, N - 1), Z.clip(0, N - 1), y]; m |= (ok & (liga[q] | (q == k))).astype(int) << b
    est = np.array([novo('%s[east=%s,north=%s,south=%s,west=%s]' % (s, *(str(bool(j >> b & 1)).lower() for b in (1, 0, 2, 3)))) for j in range(16)]); v[x, z, y] = est[m]
# ---- what the world keeps: the rock far from anything dug, and the open air
import gente
pessoas = gente.faz(v, pal, json.load(open(tmp + '/vox.bin.json'))['ruas'], R, Y0)
solo = id_['stone']; ar = v == 0; perto = v != solo
for e in (0, 1, 2):
    for _ in range(2):
        a = np.moveaxis(perto, e, 0); q = a.copy(); q[1:] |= a[:-1]; q[:-1] |= a[1:]; perto = np.moveaxis(q, 0, e)
base = np.arange(H) + Y0
v[(v == solo) & ~perto & (base < -3)] = KEEP; v[ar & (base > 0)] = KEEP
# ---- the light of the signs and shops over the streets: the game's own unseen light, few and far apart
brilho = np.array([any(k in s for k in ('sea_lantern', 'froglight', 'lantern', 'letreiro', 'lanterna', 'maquina_nova', 'luz_de_teto', 'luminaria', 'globo_de_rua', 'pendente', 'fliperama')) for s in pal]); cel = {}
for x, y, z, r, g, b in luzes:
    X, Y, Z = x + R, y - Y0, z + R
    if not (0 <= X < N and 0 <= Z < N and 0 <= Y < H) or v[X, Z, Y] not in (0, KEEP) or base[Y] <= 0 and v[X, Z, Y] == KEEP: continue
    q = max(r, g, b)
    if q < 8: continue
    k = (x // 6, y // 5, z // 6)
    if k not in cel or cel[k][0] < q: cel[k] = (q, X, Y, Z)
nl = 0
for q, X, Y, Z in cel.values():
    a = v[max(0, X - 2):X + 3, max(0, Z - 2):Z + 3, max(0, Y - 1):Y + 3]; a = a[a != KEEP]
    if brilho[a].any(): continue
    v[X, Z, Y] = novo('light[level=%d]' % min(15, q)) if novo('light[level=%d]' % min(15, q)) < len(brilho) else id_['light[level=%d]' % min(15, q)]; nl += 1
    if len(brilho) < len(pal): brilho = np.concatenate([brilho, np.zeros(len(pal) - len(brilho), bool)])
# ---- the names in the game
def jogo(s):
    if 'maquina_nova' in s: c, y, d = s.split('_')[-3:]; return '%s:maquina_de_rua_%s[facing=%s,half=%s]' % (NS, c, d, 'lower' if y == '1' else 'upper')
    if 'folhas_de_rua' in s: return s + '[persistent=true]'
    return s if ':' in s else 'minecraft:' + s
pal = [jogo(s) for s in pal]; O = 336; chunks = []; dados = b''
for cx in range(-21, 21):
    for cz in range(-21, 21):
        q = np.full((16, 16, H), KEEP, np.uint16); x0, z0 = cx * 16 + R, cz * 16 + R; a, b = max(0, x0), max(0, z0); c, d = min(N, x0 + 16), min(N, z0 + 16)
        if a >= c or b >= d: continue
        q[a - x0:c - x0, b - z0:d - z0] = v[a:c, b:d]
        # by layers, each block told apart from the one under it: long runs of the same thing
        t = zlib.compress((q >> 8).astype(np.uint8).tobytes() + (q & 255).astype(np.uint8).tobytes(), 9); chunks.append((cx, cz, len(dados), len(t))); dados += t
os.makedirs(RES + 'data/%s/cidade' % NS, exist_ok=True)
with open(RES + 'data/%s/cidade/shibuya.bin' % NS, 'wb') as o:
    o.write(struct.pack('>4i', R, Y0, Y1, len(pal)))
    for s in pal: o.write(struct.pack('>H', len(s)) + s.encode())
    o.write(struct.pack('>i', len(chunks))); [o.write(struct.pack('>4i', *c)) for c in chunks]; o.write(dados)
# ---- the client's part
J = json.load(open(tmp + '/vox.bin.json')); J['placas'] = [list(map(int, l.split()[1:3] + l.split()[7:9])) for l in open(sb + '/placas.txt')]
J['gente'] = pessoas
def atras(p):
    x, y, z, d, w, h = p[:6]; ux, uz, nx, nz = (-1, 0, 1, 0)[d], (0, -1, 0, 1)[d], (0, 1, 0, -1)[d], (-1, 0, 1, 0)[d]; n = t = 0
    for i in range(int(w)):
        for j in range(int(h)):
            a, b, c = int(np.floor(x + ux * (i + .5) - nx * .5)) + R, int(np.floor(y + j + .5)) - Y0, int(np.floor(z + uz * (i + .5) - nz * .5)) + R; t += 1
            n += 0 <= a < N and 0 <= c < N and 0 <= b < H and v[a, c, b] not in (0, KEEP)
    return n / max(1, t)
q = np.array([atras(p) for p in J['paineis']]); print('placas sem parede atras:', int((q < .7).sum()), 'de', len(q), [J['paineis'][i] for i in np.nonzero(q < .7)[0][:6]])
os.makedirs(RES + 'assets/%s/cidade' % NS, exist_ok=True); json.dump(J, open(RES + 'assets/%s/cidade/shibuya.json' % NS, 'w'), separators=(',', ':'))
os.makedirs(RES + 'assets/%s/textures/cidade' % NS, exist_ok=True); shutil.copy(sb + '/placas.png', RES + 'assets/%s/textures/cidade/placas.png' % NS)
# the posters a screen may show, for its shader
cz = [p for p in J['placas'] if p[0] >= 12 and p[1] >= 7]; W, Ht = __import__('PIL.Image', fromlist=['Image']).open(sb + '/placas.png').size
os.makedirs(RES + 'assets/%s/shaders/include' % NS, exist_ok=True)
open(RES + 'assets/%s/shaders/include/cidade_cartazes.glsl' % NS, 'w').write('// made by tools/mundo/shibuya/exporta.py: the posters of textures/cidade/placas.png (width and height in blocks, corner in pixels)\nconst vec2 PLACAS = vec2(%d., %d.);\nconst int CARTAZES = %d;\nconst vec4 CZ[%d] = vec4[](%s);\n' % (W, Ht, len(cz), len(cz), ', '.join('vec4(%s)' % ', '.join('%.1f' % q for q in p) for p in cz)))
print(len(pal), 'estados,', nl, 'luzes,', len(chunks), 'chunks,', len(dados) >> 10, 'KB')
json.dump(sorted({nome(s) for s in pal}), open(tmp + '/blocos.json', 'w'))
