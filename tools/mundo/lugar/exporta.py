"""python3 exporta.py <work dir> [place ...]: bakes the places of the 3D previews into the mod, out of the generators' own file (<work dir>/<place>/sb/vox.bin, .alt,
.json, gente.png, placas.*: monta.py leaves them there; morte, chuva and vale are made from missao/Torre, Anjo and Selos, with SO_PASTA). Preview and game are the same blocks. Writes data/soulsbattlegrounds/lugares/<place>.bin (read by world/Lugar.java)
and assets/soulsbattlegrounds/lugares/<place>.json + textures/lugares/<place>_gente.png, _placas.png (client/fx/cidade), and the list of all of them, indice.txt."""
import gzip, json, os, struct, sys, zlib
import numpy as np
from PIL import Image
A = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [A + '/../../arenas', A + '/../../structures', A + '/../blocos']
import mesher, faz_blocos
NS = 'soulsbattlegrounds'; RES = A + '/../../../src/main/resources/'; GENTE = 24
# place: its biome's number (world/SoulsLand) and the world's height of the page's y 0: the open water of each lies on the sea's own level (top block 62)
LUGARES = dict(terras=(0, 64), norte=(1, 66), picos=(2, 67), deserto=(3, 66), sul=(4, 63), karin=(5, 65), paozu=(6, 65), folha=(7, 64), chuva=(8, 65), nevoa=(10, 72), vento=(11, 66), morte=(12, 65), vale=(13, 63),
               templos=(15, 64), kyoto=(16, 63), aldeia=(17, 64), dagon=(18, 63), jogo=(19, 66), hanami=(20, 64), colonia=(21, 64), negra=(22, 64), namek=(-1, 63))
# the nine mission places of Naruto (tools/mundo/missao): three are whole places with the mission's own added, baked from there ...
DE = dict(morte='torre', chuva='anjo', vale='selos')
# ... and the rest stand alone in a biome (Lugar.LOOSE): the same pair. Where the ground's own water meets the rim, its level is the sea's
SOLTOS = dict(treino=(7, 64), covil=(12, 65), oficina=(11, 71), tumulo=(10, 72), fonte=(9, 65), pico=(9, 73))
nome = lambda s: s.split('[')[0]; VIZ = ((0, -1), (1, 0), (0, 1), (-1, 0)); BRILHA = ('sea_lantern', 'froglight', 'lantern', 'letreiro', 'lanterna', 'maquina_', 'luz_de_teto', 'luminaria', 'globo_de_rua', 'pendente', 'fliperama', 'campfire', 'torch', 'glowstone', 'lava', 'shroomlight', 'end_rod', 'tocha', 'candle', 'vidro_aceso')
NOVOS = {NS + ':' + n: b['tipo'] for n, b in faz_blocos.C.items()}
def jogo(s):
    if 'maquina_nova' in s: c, y, d = s.split('_')[-3:]; return '%s:maquina_de_rua_%s[facing=%s,half=%s]' % (NS, c, d, 'lower' if y == '1' else 'upper')
    if s.endswith('agua_caindo'): return 'minecraft:water[level=8]'
    if s.endswith('terra_de_treino'): return 'minecraft:packed_mud'
    if s == 'cave_air': return 'minecraft:air'
    if 'cano_de_metal[' in s: return s.split('[')[0]
    return s if ':' in s else 'minecraft:' + s
def faz(k, sb):
    b, base = {**LUGARES, **SOLTOS}.get(k, (-1, 200)); f = open(sb + '/vox.bin', 'rb'); R, Y0, Y1, n = struct.unpack('>4i', f.read(16)); pal = [f.read(struct.unpack('>H', f.read(2))[0]).decode() for _ in range(n)]; N, H = 2 * R + 1, Y1 - Y0 + 1
    v = np.frombuffer(f.read(N * N * H * 2), '>u2').astype(np.uint16).reshape(N, N, H).copy(); nl, = struct.unpack('>i', f.read(4)); luzes = np.frombuffer(f.read(nl * 24), '>i4').reshape(-1, 6); alt = np.frombuffer(open(sb + '/vox.bin.alt', 'rb').read(), '>f4').reshape(N, N)
    id_ = {s: i for i, s in enumerate(pal)}
    def novo(s):
        if s not in id_: id_[s] = len(pal); pal.append(s)
        return id_[s]
    # fences, panes and railings know their neighbours here: nothing is updated while a world is made
    cheio = np.array([False] + [nome(s) not in NOVOS and (mesher.is_full(s if ':' in s else 'minecraft:' + s)) for s in pal[1:]]); vidro = np.array(['glass' in s for s in pal]); folha = np.array(['leaves' in s or 'folhas' in s for s in pal]); liga = (cheio | vidro) & ~folha
    for s in [p for p in pal if p.endswith(('iron_bars', '_fence', '_pane')) or NOVOS.get(p) == 'junta']:
        q0 = id_[s]; x, z, y = np.nonzero(v == q0); m = np.zeros(len(x), int)
        for i, (dx, dz) in enumerate(VIZ):
            X, Z = x + dx, z + dz; ok = (X >= 0) & (X < N) & (Z >= 0) & (Z < N); q = v[X.clip(0, N - 1), Z.clip(0, N - 1), y]; m |= (ok & (liga[np.minimum(q, len(liga) - 1)] | (q == q0))).astype(int) << i
        v[x, z, y] = np.array([novo('%s[east=%s,north=%s,south=%s,west=%s]' % (s, *(str(bool(j >> i & 1)).lower() for i in (1, 0, 2, 3)))) for j in range(16)])[m]
    # 0xFFFF: left as the world made it. The world itself makes the place's ground (Lugar.alt) and the water up to the sea's level
    KEEP = 0xFFFF; topo = np.floor(alt).astype(int)[..., None]; y = (np.arange(H) + Y0)[None, None]; mar = 62 - base; ar = v == 0; agua = np.array(['water[level=0' in s for s in pal])[v]; cheio = np.concatenate([cheio, np.zeros(len(pal) - len(cheio), bool)]); dentro = cheio[v]
    for e in range(3):
        for _ in range(2):
            a = np.moveaxis(dentro, e, 0); q = a.copy(); q[1:] &= a[:-1]; q[:-1] &= a[1:]; dentro = np.moveaxis(q, 0, e)
    guarda = (dentro & (y < topo - 1)) | (ar & (y > np.maximum(topo, mar))) | (agua & (y > topo) & (y <= mar)); q = v.copy(); q[guarda] = KEEP
    if k == 'namek': # a planet of its own, whose land the game makes already (NamekTerrain): only the village with its fields and the elder's house; the ships stay the game's (NamekWorld)
        x, z = np.mgrid[-R:R + 1, -R:R + 1]; q[(np.hypot(x - 85, z + 50) > 96) & (np.hypot(x + 105, z - 90) > 20)] = KEEP
    # the lights of the preview: the game's own unseen light, few and apart, where nothing already shines
    brilho = lambda a: any(any(t in pal[i] for t in BRILHA) for i in np.unique(a)); cel = {}; feitas = 0; luz = 6 if nl < 1500 else 12
    for x, yy, z, r, g, bl in luzes:
        X, Y, Z = x + R, yy - Y0, z + R; t = max(r, g, bl)
        if 0 <= X < N and 0 <= Z < N and 0 <= Y < H and v[X, Z, Y] == 0 and t >= 7:
            c = (x // luz, yy // 5, z // luz)
            if c not in cel or cel[c][0] < t: cel[c] = (t, X, Y, Z)
    for t, X, Y, Z in cel.values():
        if not brilho(v[max(0, X - 2):X + 3, max(0, Z - 2):Z + 3, max(0, Y - 1):Y + 3]): q[X, Z, Y] = novo('light[level=%d]' % min(15, t)); feitas += 1
    # the commonest first, so that the high bytes are nearly all 0; 0 is KEEP
    u, c = np.unique(q[q != KEEP], return_counts=True); o = u[np.argsort(-c, kind='stable')]; m = np.zeros(65536, np.uint16); m[o] = np.arange(1, len(o) + 1); q = m[q]; nomes = [jogo(pal[i]) for i in o]
    # the blocks as an arena's file (pacote/ArenaCod packs it ten times tighter in the jar): columns from the middle outwards, each a pile of runs; no run: left as it is
    col = sorted(((x, z) for x in range(-R, R + 1) for z in range(-R, R + 1)), key=lambda c: (c[0] * c[0] + c[1] * c[1], c)); out = [struct.pack('>2i', 0x41524E31, len(nomes))] + [struct.pack('>H', len(t.encode())) + t.encode() for t in nomes] + [struct.pack('>i', len(col))]
    dif = np.ones((N, N, H + 1), bool); dif[:, :, 1:H] = q[:, :, 1:] != q[:, :, :-1]
    for x, z in col:
        b = np.nonzero(dif[x + R, z + R])[0]; t = q[x + R, z + R, b[:-1]]; u = t != 0; r = np.empty((int(u.sum()), 3), '>i2'); r[:, 0] = (b[:-1] + Y0)[u]; r[:, 1] = np.diff(b)[u]; r[:, 2] = (t.astype(int) - 1)[u]; out.append(struct.pack('>3h', x, z, len(r)) + r.tobytes())
    h = np.floor(alt * 16).clip(-2047, 4095).astype(np.int32); dh = h.copy(); dh[:, 1:] -= h[:, :-1]; dh = (dh & 0xFFFF).astype(np.uint16); za = zlib.compress((dh >> 8).astype(np.uint8).tobytes() + (dh & 255).astype(np.uint8).tobytes(), 9)
    os.makedirs(RES + 'data/%s/lugares' % NS, exist_ok=True)
    D = RES + 'data/%s/lugares/%s' % (NS, k); z = gzip.compress(b''.join(out), 9, mtime=0); open(D + '.bin', 'wb').write(z)
    if k == 'estampas': # the loose trees, rocks and little buildings (Estampas.java, world/Stamps.java): blocks and which is where
        open(D + '.txt', 'w').write(open(sb + '/vox.bin.estampas').read()); print(k, len(nomes), 'estados', len(z) >> 10, 'KB'); return
    open(D + '.chao', 'wb').write(za); json.dump([R, base, Y0, H], open(sb + '/medida.json', 'w'))
    J = json.load(open(sb + '/vox.bin.json')); m = {n[2:]: l for n, l in J.items() if n.startswith('m_')}
    if m: open(D + '.marcas', 'w').write(''.join('%s %s\n' % (n, ' '.join(str(int(c)) for v in l for c in v)) for n, l in m.items()))
    if k != 'namek' and k not in SOLTOS: vida(k, sb, R, base)
    print(k, 'R', R, 'base', base, len(nomes), 'estados', feitas, 'luzes', 'alt', len(za) >> 10, 'KB, blocos', len(z) >> 10, 'KB', flush=True)
def vida(k, sb, R, base):
    J = json.load(open(sb + '/vox.bin.json')); J = {n: l for n, l in J.items() if not n.startswith('m_')}; J['raio'] = R; J['voltas'] = [v if len(v) % 3 == 1 and k != 'terras' else [v[0], *(w for i in range(1, len(v), 2) for w in (v[i], 1, v[i + 1]))] for v in J['voltas']]; J['placas'] = [list(map(int, l.split()[1:3] + l.split()[7:9])) for l in open(sb + '/placas.txt')] if os.path.exists(sb + '/placas.txt') else []
    D = RES + 'assets/%s/' % NS; os.makedirs(D + 'lugares', exist_ok=True); os.makedirs(D + 'textures/lugares', exist_ok=True); json.dump(J, open(D + 'lugares/%s.json' % k, 'w'), separators=(',', ':'))
    if J['paineis']: Image.open(sb + '/placas.png').save(D + 'textures/lugares/%s_placas.png' % k, optimize=True)
    g = Image.open(sb + '/gente.png').convert('RGBA'); o = Image.new('RGBA', (512, 64 * (GENTE // 8)))
    for i in range(GENTE): j = i * 64 // GENTE; o.paste(g.crop((j % 8 * 64, j // 8 * 64, j % 8 * 64 + 64, j // 8 * 64 + 64)), (i % 8 * 64, i // 8 * 64))
    o.save(D + 'textures/lugares/%s_gente.png' % k, optimize=True)
def indice(w):
    f = RES + 'data/%s/lugares/indice.txt' % NS; l = {q.split()[1]: q for q in open(f).read().splitlines()} if os.path.exists(f) else {}
    for k, (b, _) in {**LUGARES, **SOLTOS}.items():
        m = '%s/%s/sb/medida.json' % (w, DE.get(k, k))
        if os.path.exists(m): l[k] = '%d %s %d %d %d %d' % (b, k, *json.load(open(m))) + ' solto' * (k in SOLTOS)
    open(f, 'w').write('\n'.join(l[k] for k in {**LUGARES, **SOLTOS} if k in l) + '\n')
if __name__ == '__main__':
    for k in sys.argv[2:]: faz(k, '%s/%s/sb' % (sys.argv[1], DE.get(k, k)))
    indice(sys.argv[1])
