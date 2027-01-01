"""Finds what is wrong in a building before anybody walks into it (Stark 2027-01-01: wool playing a bed, trapdoors playing a wardrobe,
pieces missing where two rooms meet, stairs with gaps). Needs numpy, scipy, numba (and MC_ASSETS = extracted client jar for --fotos).

  python3 tools/structures/confere_casa.py <what> ... [--fotos DIR] [--tudo]
  what: a name of CASAS below, a structure .nbt, or a text file with one "x y z block[state]" per line

BURACO   the sky is seen from inside through a place that is no door and no window: where, how many blocks, from where it is seen
PASSAGEM the same, but you can walk through it (an open doorway, a porch): look at the photo and decide
ESCADA   a step with nothing under it, or a gap between two steps
FALSO    blocks playing a thing that exists as a block: bed, wardrobe, sofa, chair, table, fridge
CAMA     a bed with a half missing, or with no room over it
Exit code 1 when there is a BURACO, ESCADA, FALSO or CAMA. Accepted on purpose: ACEITOS, with the reason."""
import importlib, math, os, sys
import numpy as np
A = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [A, A + '/../mundo', A + '/../arenas']

def _grade(mod, lo, hi, seed, *fs):
    """A piece made straight on a grid: fs = (function, args...), the ones named *dentro take the Vox."""
    from grid import Grid
    m = importlib.import_module(mod); g = Grid(lo, hi, seed); v = None
    for f, *a in fs:
        if 'dentro' in f: v = v or g.to_vox(); getattr(m, f)(v, *a)
        else: getattr(m, f)(g, *a)
    return v
_mod = lambda m, f: lambda: getattr(importlib.import_module(m), f)()
CASAS = dict(
    goku=lambda: _grade('paozu', (-44, -3, -34), (34, 40, 34), 15, ('casa', 0), ('dentro', 0)),
    kame=lambda: _grade('kame', (-20, -12, -30), (22, 44, 20), 15, ('casca',), ('dentro',)),
    nave_freeza=lambda: _grade('planeta', (-44, -2, -44), (44, 42, 50), 77, ('nave', 0, 0, 0), ('nave_dentro', 0, 0, 0)),
    capsula_goku=lambda: _grade('planeta', (-20, -2, -20), (20, 32, 22), 77, ('capsula', 0, 0, 0), ('capsula_dentro', 0, 0, 0)),
    corporacao=_mod('capsula', 'capsula'), boo=_mod('terras', 'boo'), babidi=_mod('deserto', 'nave'), nave_caida=_mod('deserto', 'caida'), karin=_mod('karin', 'torre'), kami=_mod('karin', 'palacio'))
ACEITOS = {       # (building, kind, x, y, z): 'why'; any cell of the finding. Only openings somebody looked at and that are there on purpose
    ('boo', 'BURACO', -11, 11, 0): 'a boca redonda do capacete, aberta de proposito',
    ('boo', 'BURACO', 7, 8, -2): 'do lado de fora, entre o corpo e o capacete',
    ('babidi', 'BURACO', -1, -11, 20): 'a escotilha da entrada',
    ('capsula_goku', 'BURACO', 0, 9, 12): 'a escotilha da rampa',
    ('nave_freeza', 'BURACO', -1, 11, 38): 'a escotilha da rampa',
    ('corporacao', 'BURACO', 13, 11, 13): 'a varanda do segundo andar',
    ('kame', 'BURACO', -13, 7, -17): 'do lado de fora, embaixo do beiral',
    ('kame', 'BURACO', -14, 7, 7): 'do lado de fora, embaixo do beiral',
    ('kami', 'BURACO', -11, 5, -15): 'do lado de fora, entre os predios redondos',
    ('kami', 'BURACO', -11, 5, -26): 'do lado de fora, entre os predios redondos',
    ('kami', 'BURACO', 0, 5, -9): 'a porta da frente',
    ('karin', 'BURACO', -9, 128, 13): 'o pavilhao e aberto dos lados',
}

# ---- reading --------------------------------------------------------------------------------------------------------
def nbt(path):
    import gzip, struct
    d = gzip.open(path).read(); p = [0]
    def le(f): n = struct.calcsize(f); r = struct.unpack_from(f, d, p[0])[0]; p[0] += n; return r
    def txt(): n = le('>H'); s = d[p[0]:p[0] + n].decode(); p[0] += n; return s
    def val(t):
        if t in (1, 2, 3, 4, 5, 6): return le('>' + 'bhiqfd'[t - 1])
        if t == 7: n = le('>i'); p[0] += n; return None
        if t == 8: return txt()
        if t == 9: k = le('>b'); return [val(k) for _ in range(le('>i'))]
        if t == 10:
            o = {}
            while (k := le('>b')): n = txt(); o[n] = val(k)
            return o
        return [le('>i' if t == 11 else '>q') for _ in range(le('>i'))]
    le('>b'); txt(); r = val(10); o = r.get('soulsbattlegrounds', {}).get('origin', [0, 0, 0])
    nome = lambda e: e['Name'] + ('[' + ','.join('%s=%s' % k for k in e['Properties'].items()) + ']' if e.get('Properties') else ''); pal = [nome(e) for e in r['palette']]
    return {tuple(a + 0 - b for a, b in zip(e['pos'], o)): pal[e['state']] for e in r['blocks']}

def carrega(q):
    if q in CASAS:
        from furni import finish
        return finish(CASAS[q]()).b
    if q.endswith('.nbt'): return nbt(q)
    b = {}
    for l in open(q):
        p = l.split(None, 3)
        if len(p) == 4 and p[0].lstrip('-').isdigit(): b[tuple(map(int, p[:3]))] = p[3].strip()
    return b

# ---- what a block is ------------------------------------------------------------------------------------------------
nome = lambda s: (s or 'air').split('[')[0].split(':')[-1]
VAZIO = {None, 'air', 'cave_air', 'light', 'structure_void'}
VE = ('carpet', 'lantern', 'chain', 'candle', 'potted', 'torch', 'rod', 'lever', 'button', 'plate', 'rail', 'ladder', 'vine', 'flower', 'tulip', 'daisy', 'fern', 'grass', 'dandelion', 'poppy', 'allium', 'bush', 'sapling', 'fence', 'guarda_corpo',
      'campfire', 'cake', 'sign', 'banner', 'head', 'skull', 'egg', 'pickle', 'wheat', 'carrots', 'potatoes', 'cadeira', 'mesa', 'chabudai', 'banqueta', 'zabuton', 'televisao', 'computador', 'pendente', 'luz_de_teto', 'cocoa', 'anvil', 'cobweb', 'folhas', 'leaves', 'varal', 'cabideiro', 'water', 'chest', '_bed', 'sofa', 'armadura', 'esfera', 'globo', 'noren', 'cipo', 'corda', 'pointed')
def ve(s):
    """You see past it (or it is furniture): a hole behind it is still a hole."""
    n = nome(s); return n in VAZIO or n != 'grass_block' and not n.endswith(('_planks', '_wool', '_cheia', '_wood', 'sea_lantern', 'jack_o_lantern', '_concrete')) and any(k in n for k in VE)
def livre(s): n = nome(s); return n in VAZIO or n.endswith(('carpet', '_door', 'ladder', 'plate', 'torch')) or n in ('short_grass', 'fern', 'lantern', 'water', 'chain') or any(k in n for k in ('tulip', 'daisy', 'dandelion', 'poppy'))
meia = lambda s: nome(s).endswith('_slab') and 'type=double' not in s
degrau = lambda s: meia(s) or nome(s).endswith('_stairs') or nome(s).startswith('degrau')

_K = None
def _kernels():
    global _K
    if _K: return _K
    import numba as nb
    @nb.njit(cache=True)
    def raio(S, x, y, z, a, b, c, n):
        """First solid cell on the ray, or -1 when it leaves the box. Returns how many cells it crossed."""
        i, j, k = int(x), int(y), int(z); si, sj, sk = (1 if a > 0 else -1), (1 if b > 0 else -1), (1 if c > 0 else -1); I = 1e30
        da, db, dc = (abs(1 / a) if a else I), (abs(1 / b) if b else I), (abs(1 / c) if c else I); ta = ((i + (a > 0)) - x) / a if a else I; tb = ((j + (b > 0)) - y) / b if b else I; tc = ((k + (c > 0)) - z) / c if c else I
        for _ in range(n):
            if ta < tb and ta < tc: i += si; ta += da
            elif tb < tc: j += sj; tb += db
            else: k += sk; tc += dc
            if i < 0 or j < 0 or k < 0 or i >= S.shape[0] or j >= S.shape[1] or k >= S.shape[2]: return False
            if S[i, j, k]: return True
        return False
    @nb.njit(cache=True, parallel=True)
    def cerca(S, D):
        """Share of the directions in which each open cell meets the building."""
        E = np.ones(S.shape, np.float32)
        for i in nb.prange(S.shape[0]):
            for j in range(S.shape[1]):
                for k in range(S.shape[2]):
                    if S[i, j, k]: continue
                    h = 0
                    for d in range(len(D)): h += raio(S, i + .5, j + .5, k + .5, D[d, 0], D[d, 1], D[d, 2], 250)
                    E[i, j, k] = h / len(D)
        return E
    @nb.njit(cache=True)
    def foge(S, E, P, D, corte):
        """Rays from the eyes P that get out: counted on the first cell where the building is no longer round them."""
        C = np.zeros(S.shape, np.int32); V = np.full(S.shape, -1, np.int32); B = np.full(S.shape, 1e9, np.float32)
        for p in range(len(P)):
            for d in range(len(D)):
                x, y, z = P[p, 0], P[p, 1], P[p, 2]; a, b, c = D[d, 0], D[d, 1], D[d, 2]
                if raio(S, x, y, z, a, b, c, 250): continue
                for q in range(1, 400):
                    t = q * .25; i, j, k = int(x + a * t), int(y + b * t), int(z + c * t)
                    if i < 0 or j < 0 or k < 0 or i >= S.shape[0] or j >= S.shape[1] or k >= S.shape[2]: break
                    if E[i, j, k] < corte and not S[i, j, k]:
                        C[i, j, k] += 1
                        if abs(t - 4) < B[i, j, k]: B[i, j, k] = abs(t - 4); V[i, j, k] = p
                        break
        return C, V
    _K = cerca, foge; return _K

def esfera(n, baixo):
    i = np.arange(n) + .5; y = 1 - 2 * i / n; r = np.sqrt(1 - y * y); t = math.pi * (1 + 5 ** .5) * i; d = np.stack([np.cos(t) * r, y, np.sin(t) * r], 1) + 1e-7; return d[d[:, 1] > baixo]

SEM_CHAO = ('babidi', 'kami', 'karin')                # pieces that go under y 0 in the open air, or whose empty cells there are rooms
def campo(b, casa=''):
    """The box of cells: what stops the eye, and how closed in every open cell is. Under y 0 what the building leaves out is ground."""
    ks = np.array([k for k, s in b.items() if nome(s) not in VAZIO]); lo = ks.min(0) - 2; hi = ks.max(0) + 3; S = np.zeros(hi - lo, bool)
    for k, s in b.items():
        if nome(s) not in VAZIO and not ve(s): S[tuple(np.array(k) - lo)] = True
    if casa not in SEM_CHAO and lo[1] < 0:
        T = np.ones((S.shape[0], -lo[1], S.shape[2]), bool)
        for k in b:
            if k[1] < 0: T[tuple(np.array(k) - lo)] = S[tuple(np.array(k) - lo)]
        S[:, :-lo[1]] = T
    return lo, S, _kernels()[0](S, esfera(110, -.3))

def buracos(b, lo, S, E, dentro=.86, corte=.62):
    from scipy import ndimage as nd
    chao = np.zeros(S.shape, bool)
    for k, s in b.items():
        if nome(s) not in VAZIO and not ve(s): chao[tuple(np.array(k) - lo)] = True
    olho = np.zeros(S.shape, bool); olho[:, 2:] = chao[:, :-2] & ~S[:, 1:-1] & ~S[:, 2:]; olho &= E >= dentro; P = np.argwhere(olho)
    if not len(P): return []
    if len(P) > 1500: P = P[np.random.default_rng(1).choice(len(P), 1500, False)]
    C, V = _kernels()[1](S, E, (P + [.5, .62, .5]).astype(np.float64), esfera(2600, -.25), corte)
    L, n = nd.label(C > 0, np.ones((3, 3, 3))); o = []
    pe = np.zeros(S.shape, bool); pe[:, 1:-1] = ~S[:, 1:-1] & ~S[:, 2:] & chao[:, :-2]; piso = np.argwhere(pe & (E < corte)); rua = set()       # where you walk in from the street: spots at the door's level that reach the edge of the building
    if len(piso):
        baixo = -int(lo[1]); M = np.zeros(S.shape, bool); M[:, max(0, baixo - 1):baixo + 2] = ~S[:, max(0, baixo - 1):baixo + 2]; M[:, baixo:baixo + 2] &= ~S[:, baixo + 1:baixo + 3]; l, _ = nd.label(M); borda = set(np.unique(np.concatenate([l[0].ravel(), l[-1].ravel(), l[:, :, 0].ravel(), l[:, :, -1].ravel()]))) - {0}; rua = set(map(tuple, np.argwhere(np.isin(l, list(borda)))))
    for i in range(1, n + 1):
        q = np.argwhere(L == i); r = int(C[L == i].sum())
        if r < 4: continue
        p = q[np.argmax([C[tuple(a)] for a in q])]; anda = any(tuple(c) in rua for c in q)
        o.append(('PASSAGEM' if anda else 'BURACO', tuple(int(a) for a in p + lo), '%d blocos abertos, %d raios, de %s ate %s' % (len(q), r, tuple(map(int, q.min(0) + lo)), tuple(map(int, q.max(0) + lo))), tuple(map(int, P[V[tuple(p)]] + lo)), {tuple(map(int, c + lo)) for c in q}))
    return sorted(o, key=lambda a: (a[0], -len(a[4])))

def escadas(b, lo, E):
    """Steps of an inside staircase: each has a body under it, down to the floor or at least one whole block, and no gap to the next one."""
    def dentro(k): i = tuple(np.array(k) - lo); return E[i] >= .8
    passo = {}
    for k, s in b.items():
        if degrau(s) and livre(b.get((k[0], k[1] + 1, k[2]))) and livre(b.get((k[0], k[1] + 2, k[2]))) and dentro((k[0], k[1] + 1, k[2])): passo[k] = k[1] + (.5 if meia(s) and 'type=bottom' in s else 1.)
    viz = lambda k: [(k[0] + a, k[1] + d, k[2] + c) for a in (-1, 0, 1) for c in (-1, 0, 1) for d in (-1, 0, 1) if a or c]; visto = set(); o = []
    for k in passo:
        if k in visto: continue
        g, f = {k}, [k]; visto.add(k)
        while f:
            for n in viz(f.pop()):
                if n in passo and n not in g and abs(passo[n] - passo.get(n, 0)) <= 1: g.add(n); visto.add(n); f.append(n)
        if max(passo[q] for q in g) - min(passo[q] for q in g) < 2: continue                       # a flat row: a roof, a shelf
        solto = {q for q in g if nome(b.get((q[0], q[1] - 1, q[2]))) in VAZIO or ve(b.get((q[0], q[1] - 1, q[2])))}
        if solto: p = min(solto, key=lambda q: q[1]); o.append(('ESCADA', p, '%d de %d degraus sem nada embaixo' % (len(solto), len(g)), None, solto))
    return o

def falsos(b, lo, E):
    o = []; g = b.get; lado = ((1, 0), (-1, 0), (0, 1), (0, -1)); n = lambda x, y, z: nome(g((x, y, z))); visto = set()
    def dentro(k): i = tuple(np.array(k) - lo); return all(0 <= a < c for a, c in zip(i, E.shape)) and E[i] >= .8
    def diz(k, t, cs): o.append(('FALSO', k, t, None, set(cs)))
    for (x, y, z), s in b.items():
        k = (x, y, z); m = nome(s)
        if k in visto or not dentro((x, y + 1, z)) and not dentro((x, y, z)): continue
        if m.endswith('_wool') and nome(g((x, y + 1, z))) in VAZIO | {n_ for n_ in ('white_carpet',)} and n(x, y - 1, z) not in VAZIO and not n(x, y - 1, z).endswith('_wool'):
            c, f = {k}, [k]
            while f:
                q = f.pop()
                for a, d in lado:
                    w = (q[0] + a, y, q[2] + d)
                    if w not in c and nome(g(w)).endswith('_wool'): c.add(w); f.append(w)
            visto |= c
            if any(nome(g((q[0] + a, y + e, q[2] + d))).endswith('_wool') for q in c for e in (-1, 1) for a in (-1, 0, 1) for d in (-1, 0, 1)): continue          # the slope of a roof, a tent
            aberto = sum(nome(g((q[0] + a, y, q[2] + d))) in VAZIO for q in c for a, d in lado)
            if 2 <= len(c) <= 9 and aberto >= 2: diz(k, 'la fingindo de cama (%d blocos): furni.bed' % len(c), c)
        if m.endswith('_trapdoor') and 'open=true' in s and nome(g((x, y + 1, z))) == m:
            f = s.split('facing=')[1].split(',')[0].rstrip(']'); a, d = {'north': (0, 1), 'south': (0, -1), 'west': (1, 0), 'east': (-1, 0)}[f]
            if n(x + a, y, z + d).endswith(('_planks', '_log', '_wood')): visto.add((x, y + 1, z)); diz(k, 'alcapao fingindo de armario: furni.wardrobe', {k, (x, y + 1, z)})
        if m.endswith('_stairs') and 'half=bottom' in s and any(n(x + a, y, z + d).endswith('_trapdoor') and 'open=true' in g((x + a, y, z + d)) for a, d in lado): diz(k, 'escada com alcapao fingindo de sofa: furni.sofa', {k})
        elif m.endswith('_stairs') and 'half=bottom' in s and nome(g((x, y + 1, z))) in VAZIO and not any(degrau(g((x + a, y + e, z + d))) or not ve(g((x + a, y + 1, z + d))) for a, d in lado for e in (-1, 0, 1)) and n(x, y - 1, z) not in VAZIO: diz(k, 'escada sozinha fingindo de cadeira: moveis.chair', {k})
        if m.endswith('_pressure_plate') and n(x, y - 1, z).endswith(('_fence', '_wall')): diz(k, 'cerca com placa fingindo de mesa: moveis.table', {k})
        if m == 'lever' and 'face=wall' in s and any(n(x + a, y, z + d) in ('quartz_block', 'iron_block', 'smooth_quartz', 'white_concrete') for a, d in lado): diz(k, 'bloco com alavanca fingindo de geladeira: furni.fridge', {k})
        if m.endswith('_carpet') and n(x, y - 1, z).endswith(('_concrete', '_terracotta', '_planks', '_wool')) and dentro((x, y, z)) and all(nome(g((x + a, y - 1, z + d))) in VAZIO or n(x + a, y - 1, z + d).endswith('_carpet') for a, d in lado): diz((x, y - 1, z), 'bloco com tapete em cima fingindo de mesa ou banco', {k, (x, y - 1, z)})
    return o

def camas(b):
    o = []; D = {'north': (0, 1), 'south': (0, -1), 'west': (1, 0), 'east': (-1, 0)}
    for (x, y, z), s in b.items():
        if not nome(s).endswith('_bed'): continue
        f = s.split('facing=')[1].split(',')[0].rstrip(']'); a, d = D[f]; q = (x + a, y, z + d) if 'part=head' in s else (x - a, y, z - d)
        if nome(b.get(q)) != nome(s): o.append(('CAMA', (x, y, z), 'falta a outra metade', None, {(x, y, z)}))
        alto = next((i for i in range(1, 4) if nome(b.get((x, y + i, z))) not in VAZIO), 9)
        if alto < 3: o.append(('CAMA', (x, y, z), 'so %d livres em cima' % (alto - 1), None, {(x, y, z)}))
    return o

def confere(casa, b):
    lo, S, E = campo(b, casa); r = buracos(b, lo, S, E) + escadas(b, lo, E) + falsos(b, lo, E) + camas(b); ok = {k[2:]: v for k, v in ACEITOS.items() if k[0] == casa}
    return [(q, next((ACEITOS[casa, q[0], *c] for c in q[4] if (casa, q[0], *c) in ACEITOS), None)) for q in r]

if __name__ == '__main__':
    a = sys.argv[1:]; fotos = a.pop(a.index('--fotos') + 1) if '--fotos' in a else None; tudo = '--tudo' in a; mau = 0
    for c in [q for q in a if not q.startswith('--')] or list(CASAS):
        b = carrega(c); r = confere(c, b); n = os.path.basename(c).split('.')[0]; print('\n%s: %d blocos' % (n, len(b)))
        for i, (q, pq) in enumerate(r):
            if pq and not tudo: continue
            mau += not pq and q[0] != 'PASSAGEM'; print('  %2d %-8s %-16s %s%s' % (i, q[0], q[1], q[2], ' [aceito: %s]' % pq if pq else '')); sys.stdout.flush()
            if fotos:
                import foto; os.makedirs(fotos, exist_ok=True); foto.achado(b, q, '%s/%s_%02d_%s.png' % (fotos, n, i, q[0].lower()))
        if not any(not p for _, p in r): print('   nada errado')
    sys.exit(mau > 0)
