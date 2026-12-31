"""What the mod's own generators grow (trees, rocks, bones, marks of the fight, towers), for the preview: compiles them with cidade/Mata.java,
runs them over a piece of the new land and names their blocks as the features do. So the page shows what the game builds.
mata.cresce(L, 'Leaf', (C0, E0), seed, ok, {'GIANT': (reach, slope, lowest, highest)}, troca={...})"""
import math, os, re, struct, subprocess, tempfile, atexit, shutil
from functools import lru_cache
import numpy as np
A = os.path.dirname(os.path.abspath(__file__)); J = os.path.join(A, '../../src/main/java/com/starkinhon/battlegroundsmod/'); S = 'soulsbattlegrounds:'
GENS = dict(Leaf='LeafForest', Death='DeathForest', Vale='EndValley', Rain='RainVillage', Sea='MistSea', Desert='WindDesert', Bones='WindDesert')
CLASSE = dict(Bones='Desert', Leaf='LeafTree', Death='DeathTree')
MOLE = ('leaves', 'folhas_', 'vine', 'cipo', 'trepadeira', 'dead_bush', 'capim')
env = {k: v for k, v in os.environ.items() if k != 'JAVA_TOOL_OPTIONS'}

@lru_cache(None)
def _classes():
    t = tempfile.mkdtemp(); atexit.register(shutil.rmtree, t, True)
    subprocess.run(['javac', '-nowarn', '-d', t, A + '/cidade/Mata.java', *[J + 'world/%sGen.java' % n for n in ('LeafTree', 'DeathTree', 'Vale', 'Rain', 'Sea', 'Desert', 'Crown', 'Bones')]], check=True, env=env); return t

@lru_cache(None)
def nomes(gen):
    """type -> block, from the feature's own switch; and the kinds, in order."""
    g = open(J + 'world/%sGen.java' % CLASSE.get(gen, gen)).read(); f = open(J + 'world/%sFeature.java' % GENS[gen]).read(); b = open(J + 'ModBlocks.java').read(); num, out = {}, {}
    for d in re.findall(r'static final (?:int|byte) ([^;]*);', g):
        for n, v in re.findall(r'(\w+) = (-?\d+)', d): num[n] = int(v)
    ids = {n: S + v for n, v in re.findall(r'(\w+) =\s*(?:\w+\()?[^;]*?"(\w+)"', b)}
    for ks, v in re.findall(r'case ([^:;]*?) -> ([^;]*);', f):
        m = re.search(r'(?<!\w)(Blocks|ModBlocks)\.(\w+)', v)
        if m and 'Gen.' in ks:
            for k in ks.split(','): out[num[k.strip().split('.')[-1]]] = 'minecraft:' + m[2].lower() if m[1] == 'Blocks' else ids[m[2]]
    if gen == 'Leaf': out[num['LEAF']] = S + 'folhas_da_folha'
    return out, num, re.findall(r'(\w+)\(-?\d', re.search(r'enum Kind \{(.*?);', g, re.S)[1])

def roda(gen, L, off, seed, ok, regras, cheia=True):
    t = tempfile.mkdtemp()
    with open(t + '/i', 'wb') as f: f.write(struct.pack('>4i', L.R, off[0], off[1], seed)); f.write(L.h.astype('>i4').tobytes()); f.write(np.asarray(ok, np.uint8).tobytes())
    subprocess.run(['java', '-Xmx3g', '-cp', _classes(), 'com.starkinhon.battlegroundsmod.world.Mata', gen, str(int(cheia)), t + '/i', t + '/o'] + ['%s:%d:%d:%d:%d' % (k, *v) for k, v in regras.items()], check=True, env=env); p = np.fromfile(t + '/o', '>i4').reshape(-1, 5).astype(int); shutil.rmtree(t); return p

def cresce(L, gen, off, seed, ok, regras, troca=None, cheia=True, so_ar=()):
    """so_ar: the kinds that only go into the air. Puts it all in L.g: what is hard takes the place of anything, leaves and vines only of air and plants. Returns the raw rows."""
    g = L.g; p = roda(gen, L, off, seed, ok, regras, cheia); out, num, _ = nomes(gen); troca = troca or {}; lo, hi = np.array(g.lo), np.array(g.hi); q = p[((p[:, :3] >= lo) & (p[:, :3] <= hi)).all(1)]; dentro = q
    tam = int(p[:, 3].max()) + 1 if len(p) else 1; ids = np.zeros(tam, np.uint16); mole = np.zeros(tam, bool); folha = 'cheia' if cheia else ''
    for t in np.unique(q[:, 3]).tolist():
        n = troca.get(t) or out.get(t)
        if gen in ('Desert', 'Bones') and 20 < t < 28: n = S + ('camada_de_areia_dourada' if cheia else 'camada_de_areia') + '[layers=%d]' % (t - 20)
        if t == num.get('CARVE'): continue
        if gen == 'Sea' and t == 11: continue
        if n is None: raise KeyError('%s: type %d has no block' % (gen, t))
        if cheia and 'folhas_d' in n and not n.endswith('_cheia'): n += '_cheia'
        mole[t] = any(m in n for m in MOLE); ids[t] = g.id(n if '[' in n or not n.endswith(('_log', '_wood', 'bone_block')) else n + '[axis=y]')
    pl = np.zeros(65536, bool); pl[0] = True
    for i, n in enumerate(g.pal):
        if n and re.search(r'short_grass|fern|dandelion|bluet|caidas|podres|expostas|brilhante|brown_mushroom|daisy|cornflower|capim|dead_bush|camada_de', n): pl[i] = True
    for e in (False, True):
        r = q[(mole[q[:, 3]] == e) & ((gen != 'Sea') | (q[:, 3] != 11))]; i, j, k = (r[:, :3] - lo).T; v = ids[r[:, 3]]
        if not e:
            m = np.isin(r[:, 4], so_ar) | ((gen == 'Desert') & ((r[:, 3] == 1) | (r[:, 3] > 20))); m = ~m | pl[g.a[i, j, k]]; i, j, k, v = i[m], j[m], k[m], v[m]
        if e: m = pl[g.a[i, j, k]]; i, j, k, v = i[m], j[m], k[m], v[m]
        g.a[i, j, k] = v
    for x, y, z in q[q[:, 3] == 11][:, :3].tolist() if gen == 'Sea' else []:                       # vines, on the side of the rock they hang from
        if g.get(x, y, z) is None:
            f = [n for n, a, b in (('east', 1, 0), ('west', -1, 0), ('south', 0, 1), ('north', 0, -1)) if (g.get(x + a, y, z + b) or 'vine') not in ('vine',) and 'vine' not in g.get(x + a, y, z + b)]
            if f: g.set(x, y, z, 'vine[%s=true]' % f[0])
    # plants left hanging where the ground went away or a trunk came
    j = np.nonzero(pl[g.a[:, 1:]] & (g.a[:, 1:] != 0) & (g.a[:, :-1] == 0)); g.a[j[0], j[1] + 1, j[2]] = 0
    return dentro

def sombra(L, alto=4):
    """Where something hangs over the ground, alto blocks up or more."""
    g = L.g; y = np.arange(g.lo[1], g.hi[1] + 1)[None, :, None]; return ((g.a != 0) & (y > L.h[:, None, :] + alto)).any(1)

def longe(L, off, q, kind, dist):
    """Mask: farther than dist from the feet of the pieces of a kind (q: what roda returns; the foot is the middle of its lowest blocks)."""
    m = np.ones(L.X.shape, bool); p = q[q[:, 4] == kind]
    if not len(p): return m
    from collections import defaultdict
    base = p[(p[:, 3] == 2) | (p[:, 3] == 1)]; k = np.zeros(L.X.shape, bool); b = base[(base[:, 1] >= L.h[base[:, 0] + L.R, base[:, 2] + L.R] + 3) & (base[:, 1] <= L.h[base[:, 0] + L.R, base[:, 2] + L.R] + 7)]; k[b[:, 0] + L.R, b[:, 2] + L.R] = True
    for _ in range(dist): k[1:] |= k[:-1].copy(); k[:-1] |= k[1:].copy(); k[:, 1:] |= k[:, :-1].copy(); k[:, :-1] |= k[:, 1:].copy()
    return ~k

def cordas(L, q):
    """The ropes of the bridges, which the game draws as one curve between the posts (RopeRenderer): here in pieces of rope."""
    p = q[q[:, 3] == 20][:, :3]; g = L.g
    for n in range(0, len(p) - 3, 4):
        a = p[n:n + 4].astype(float); d = lambda i, j: np.linalg.norm(a[i] - a[j]); o = min((1, 2, 3), key=lambda j: d(0, j)); r = [j for j in (1, 2, 3) if j != o]
        if d(0, r[0]) + d(o, r[1]) > d(0, r[1]) + d(o, r[0]): r = r[::-1]
        for i, j in ((0, r[0]), (o, r[1])):
            c = d(i, j); m = int(c * 3); eixo = 'x' if abs(a[i][0] - a[j][0]) > abs(a[i][2] - a[j][2]) else 'z'
            for t in np.linspace(0, 1, m + 1)[1:-1]:
                x, y, z = np.round(a[i] + (a[j] - a[i]) * t - (0, (1 + c * .08) * 4 * t * (1 - t), 0)).astype(int)
                if g.get(x, y, z) is None: g.set(x, y, z, S + 'corda[axis=%s]' % eixo)

# ---- the wild Jujutsu biomes -------------------------------------------------------------------------------------------------
JJ = dict(Templo='Templo', Kyoto='Kyoto', Aldeia='Aldeia', Dagon='Dagon', Jogo='Jogo', Hanami='Hanami', Negra='FlorestaNegra')
MOLE_J = ('_leaves', 'folha', 'copa_florida', 'agulhas', 'cipo', 'barba_de_velho', 'fern', 'grass[', 'short_grass', 'azalea', 'fungo', 'concha', 'estrela_do_mar', 'seagrass', 'oxeye', 'dandelion', 'tulip', 'poppy', 'cornflower', 'junco', 'arroz')

@lru_cache(None)
def _classes_j():
    t = tempfile.mkdtemp(); atexit.register(shutil.rmtree, t, True)
    subprocess.run(['javac', '-nowarn', '-d', t, A + '/cidade/Jjk.java', *[J + 'world/%sGen.java' % n for n in ('LeafTree', 'DeathTree', 'Desert', 'Crown', 'Jjk', 'Templo', 'Kyoto', 'Aldeia', 'Dagon', 'Jogo', 'Hanami', 'FlorestaNegra')]], check=True, env=env, stderr=subprocess.DEVNULL); return t

@lru_cache(None)
def nomes_j(gen):
    G = JJ[gen]; g = open(J + 'world/%sGen.java' % G).read(); f = open(J + 'world/%sFeature.java' % G).read(); f = f[f.index('BlockState block('):]; num = {n: int(v) for d in re.findall(r'static final byte ([^;]*);', g) for n, v in re.findall(r'(\w+) = (-?\d+)', d)}
    ids = {c + '.' + n: S + v for c in ('ModBlocks', 'JujutsuBlocks') for n, v in re.findall(r'> (\w+) =\s*(?:\w+\()?[^;]*?"(\w+)"', open(J + c + '.java').read())}; out = {}
    for ks, v in re.findall(r'case ([^:;]*?)\s*->\s*([^;]*);', f):
        m = re.search(r'(?<!\w)(Blocks|ModBlocks|JujutsuBlocks)\.(\w+)', v)
        for k in ks.split(','): out[num[k.strip().split('.')[-1]]] = 'minecraft:' + m[2].lower() if m[1] == 'Blocks' else ids[m[1] + '.' + m[2]]
    return out, num

EST = A + '/../../src/main/resources/assets/soulsbattlegrounds/blockstates/'
def jujutsu(L, gen, seed, ok, cheia=True, centro=None, troca=None):
    """The biome's own things over L: its woods, its rocks, and (centro = (seed, x, z)) its great place. Hard blocks take the place of anything, soft ones of air and plants."""
    t = tempfile.mkdtemp()
    with open(t + '/i', 'wb') as f: f.write(struct.pack('>2i', L.R, seed)); f.write(L.h.astype('>i4').tobytes()); f.write(np.asarray(ok, np.uint8).tobytes())
    r = subprocess.run(['java', '-Xmx4g', '-cp', _classes_j(), 'com.starkinhon.battlegroundsmod.world.Jjk', gen, str(int(cheia)), t + '/i', t + '/o'] + ([str(q) for q in centro] if centro else []), check=True, env=env, stdout=subprocess.PIPE, text=True); p = np.fromfile(t + '/o', '>i4').reshape(-1, 4).astype(int); shutil.rmtree(t)
    if os.environ.get('MATA_LISTA') and r.stdout: print(r.stdout)
    g = L.g; lo, hi = np.array(g.lo), np.array(g.hi); q = p[((p[:, :3] >= lo) & (p[:, :3] <= hi)).all(1)]; out, num = nomes_j(gen); troca = {num[k]: v for k, v in (troca or {}).items()}; ids = np.zeros(256, np.uint16); mole = np.zeros(256, bool); pula = np.zeros(256, bool)
    for ty in np.unique(q[:, 3]).tolist():
        if ty in (0, 100): continue
        n = troca.get(ty) or out.get(ty)
        if n is None: print('sem bloco', gen, ty); pula[ty] = True; continue
        if n == 'minecraft:sakura': n = 'cherry_leaves'
        if cheia and n.startswith(S) and os.path.exists(EST + n[len(S):] + '_cheia.json'): n += '_cheia'
        n = n.replace('minecraft:', ''); n = dict(water='water[level=0]', lava='lava[level=0]', lantern='lantern[hanging=true]', bone_block='bone_block[axis=y]', mangrove_log='mangrove_log[axis=y]', cherry_wood='cherry_wood[axis=y]', bamboo_block='bamboo_block[axis=y]', hay_block='hay_block[axis=y]', deepslate='deepslate[axis=y]', stripped_spruce_wood='stripped_spruce_wood[axis=y]').get(n, n)
        mole[ty] = any(m in n for m in MOLE_J) and 'chao_de' not in n; ids[ty] = g.id(n)
    pl = np.zeros(65536, bool); pl[0] = True
    for i, n in enumerate(g.pal):
        if n and re.search(r'short_grass|fern|dandelion|bluet|caidas|podres|expostas|mushroom$|daisy|tulip|allium|cornflower|petals|capim_alto|dead_bush|junco|lily_pad|seagrass|fungo', n): pl[i] = True
    q = q[~pula[q[:, 3]]]
    for e in (False, True):
        r = q[mole[q[:, 3]] == e]; i, j, k = (r[:, :3] - lo).T; v = ids[r[:, 3]]
        if e:
            ag = g.id('water[level=0]'); m = pl[g.a[i, j, k]] | ((v == g.id('seagrass')) & (g.a[i, j, k] == ag)); i, j, k, v = i[m], j[m], k[m], v[m]
        g.a[i, j, k] = v
    j = np.nonzero(pl[g.a[:, 1:]] & (g.a[:, 1:] != 0) & (g.a[:, :-1] == 0)); g.a[j[0], j[1] + 1, j[2]] = 0
    return p

def plano(L, r, bom, passo=6, perto=.02):
    """The flattest place of radius r, among the columns where bom: what the game looks for before it builds."""
    m = None; R = L.R
    for x in range(-R + r + 4, R - r - 3, passo):
        for z in range(-R + r + 4, R - r - 3, passo):
            a = L.h[x - r + R:x + r + R + 1:4, z - r + R:z + r + R + 1:4]; b = bom[x - r + R:x + r + R + 1:4, z - r + R:z + r + R + 1:4]; n = a.std() + 14 * (1 - b.mean()) + perto * math.hypot(x, z)
            if bom[x + R, z + R] and (m is None or n < m[0]): m = (n, x, z)
    return m[1], m[2]

def flores(L, onde, seed):
    """Hanami's giant flowers, one at each (x, y, z), over whatever is there."""
    ok = np.zeros(L.X.shape, np.uint8)
    for x, y, z in onde: ok[x + L.R, z + L.R] = 1
    jujutsu(L, 'Flores', seed, ok)
JJ['Flores'] = 'Hanami'
