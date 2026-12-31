"""The wild land of the seven Naruto biomes as the anime paints it (Stark 2026-12-31: "a parte da aparencia do bioma em si"): each a piece
of 330 blocks at its real size, with nothing built on it but what grows there. The reliefs (r_*) have the signature of geracao.py's and are
made to take their place; plants and rocks stand one to a cell of a grid and reach 16 blocks at most past their own spot (what a chunk may
write). Pictures they follow: Land of Fire, Tenchi Bridge, Valley of the End, Amegakure, Myobokuzan, Land of Water, Sunagakure.

  folha    the Land of Fire: a sea of round crowns cut by turquoise rivers, brown gorges
  morte    the Forest of Death: trunks as wide as houses, arched roots, black water
  vale     the Valley of the End: the river between walls of stacked slabs, falls from the rim
  chuva    the land round Amegakure: the grey lake, islands of concrete and mud, iron towers in the rain
  myoboku  the toads' mountain: needles of green rock, leaves as large as roofs that pour water
  nevoa    the Land of Water: black stacks and islands with crooked pines in a dark sea
  vento    the Land of Wind: sharp dunes, the golden tableland and its cracks"""
import math
import numpy as np
from ruido import Terra, onda, suave, h32, S
from grid import cap, bent
from arena_esferas import ball
import geracao
FC, FO, FE = S + 'folhas_da_folha_clara_cheia', S + 'folhas_da_folha_cheia', S + 'folhas_da_folha_escura_cheia'
MC, MO, ME = S + 'folhas_da_morte_clara_cheia', S + 'folhas_da_morte_cheia', S + 'folhas_da_morte_escura_cheia'
PI, PE = S + 'folhas_de_pinheiro_cheia', S + 'folhas_de_pinheiro_escura_cheia'

# ---- shared ---------------------------------------------------------------------------------------------------------------
def sorte(i, k, *s): return [float(h32(i, k, q)) for q in s]

def grade(L, passo, larg, s, fn, margem=17):
    """fn(x, z, a, b, c, d) once to each cell, at a spot of its own."""
    N = L.R // passo + 1
    for i in range(-N, N + 1):
        for k in range(-N, N + 1):
            a, b, c, d = sorte(i, k, s, s + 1, s + 2, s + 3); x, z = round(i * passo + a * larg), round(k * passo + b * larg)
            if max(abs(x), abs(z)) <= L.R - margem: fn(x, z, a, b, c, d)

def queda(h):
    q = np.pad(h, 1, mode='edge'); return h - np.minimum.reduce([q[:-2, 1:-1], q[2:, 1:-1], q[1:-1, :-2], q[1:-1, 2:]])

def faixas(L, no, tab, alt=1, onde=None, amp=2.2):
    """Beds of rock: every block `no` takes the colour of its height, the lines bent a little."""
    g = L.g; ys = np.arange(g.lo[1], g.hi[1] + 1)[None, :, None] + np.round(onda(L.X, L.Z, 26, 2, 951) * amp)[:, None, :]; t = np.array([g.id(b) for b in tab], np.uint16); e = g.a == g.id(no)
    if onde is not None: e &= onde[:, None, :]
    g.a[e] = t[(np.broadcast_to(ys, g.a.shape)[e].astype(int) // alt) % len(t)]

def veios(L, no, tab, fino=7, incl=.05, s=955):
    """Rock in upright columns, like basalt: the colour goes by the column and drifts slowly with the height."""
    g = L.g; ys = np.arange(g.lo[1], g.hi[1] + 1)[None, :, None]; t = np.array([g.id(b) for b in tab], np.uint16); e = g.a == g.id(no); q = (onda(L.X, L.Z, fino, 2, s) * 1.6 + .25 * h32(L.X, L.Z, s + 1))[:, None, :] + ys * incl + .35 * np.sin(ys * .21 + onda(L.X, L.Z, 20, 2, s + 2)[:, None, :] * 5); g.a[e] = t[np.floor(np.broadcast_to(q, g.a.shape)[e] * 4).astype(int) % len(t)]

def copa(g, lobos, tons, esp=1.15):
    """Heads of leaves as one body: light on top, dark underneath. lobos: (x, y, z, r)."""
    c = np.array(lobos, float); r = c[:, 3:]; lo, hi = (c[:, :3] - r - 1).min(0), (c[:, :3] + r + 1).max(0); q = g.region(lo, hi)
    if q is None: return
    sl, ax = q; X, Y, Z = np.meshgrid(*ax, indexing='ij'); sub = g.a[sl]; e = (np.sin(X * 1.3 + Z * .7) * np.sin(Z * 1.1 - Y * .9)) * .05 + 1; luz = np.full(X.shape, -9.)
    for x, y, z, r in lobos: v = (Y - y) * esp; d = (X - x) ** 2 + v * v + (Z - z) ** 2; luz = np.where(d < (r * e) ** 2, np.maximum(luz, v / r + .18 * (X - x) / r), luz)
    ids = [g.id(t) for t in tons]; m = (luz > -8) & (sub == 0); sub[m] = np.where(luz > .45, ids[0], np.where(luz > -.30, ids[1], ids[2]))[m]

def viga(g, pts, r0, r1, mat, onde=None, n=12):
    """A round limb through control points."""
    p = bent(pts, n) if len(pts) > 2 else [np.array(q, float) for q in pts]; m = len(p) - 1
    for i, (a, b) in enumerate(zip(p, p[1:])): ra, rb = r0 + (r1 - r0) * i / m, r0 + (r1 - r0) * (i + 1) / m; g.fill(np.minimum(a, b) - r0 - 1, np.maximum(a, b) + r0 + 1, lambda X, Y, Z: cap((X, Y, Z), a, b, ra, rb) < 0, mat, onde)

def pedra(g, x, y, z, s, mat, alto=.8, sem=0):
    p, q = sorte(x, z, 95, 96); p *= 6; q *= 6
    g.fill((x - s * 1.3, y - 2, z - s * 1.3), (x + s * 1.3, y + s * max(1, alto) + 1, z + s * 1.3), lambda X, Y, Z: ((X - x) / s) ** 2 + ((Y - y) / (s * alto)) ** 2 + ((Z - z) / s) ** 2 < 1 + .22 * np.sin(np.arctan2(Z - z, X - x) * 3 + p) + .12 * np.sin(np.arctan2(Z - z, X - x) * 5 + q + Y), mat)

def pinheiro_torto(L, x, z, H, y0, s=61, tons=(PI, PI, PE), log='spruce_log', lado=None):
    """A sea pine bent by the wind: flat pads on one side."""
    g = L.g; a = sorte(x, z, s)[0] * 6.28 if lado is None else lado; ca, sa = math.cos(a), math.sin(a); p = bent([(x + .5, y0 - 1, z + .5), (x + .5 - ca * H * .12, y0 + H * .5, z + .5 - sa * H * .12), (x + .5 + ca * H * .42, y0 + H, z + .5 + sa * H * .42)], 9)
    for u, v in zip(p, p[1:]): g.fill(np.minimum(u, v) - 2, np.maximum(u, v) + 2, lambda X, Y, Z: cap((X, Y, Z), u, v, .8 if H > 9 else .62) < 0, log)
    for k, i in enumerate((4, 6, 8)): b = a + (-1.1, .9, 0)[k]; e = H * (.24, .25, .22)[k] + 1; q = p[i]; copa(g, [(q[0] + math.cos(b) * e * .7, q[1] + 1, q[2] + math.sin(b) * e * .7, e), (q[0] + math.cos(b + .9) * e * 1.3, q[1] + .6, q[2] + math.sin(b + .9) * e * 1.3, e * .66)], tons, 2.3)

def limpa(L, x, z, n, alto=False):
    """True where the ground round x, z is near level."""
    i, k = x + L.R, z + L.R; q = L.h[max(0, i - n):i + n + 1, max(0, k - n):k + n + 1]; return q.max() - q.min() <= (4 if alto else 2)

# ---- Floresta da Folha ------------------------------------------------------------------------------------------------------
def leito(X, Z): n = onda(X, Z, 46, 2, 1101); return np.abs(onda(X + n * 16, Z + n * 12, 360, 3, 1102)), n
def r_folha(X, Z, D, F):
    w, n = leito(X, Z); m = onda(X, Z, 210, 3, 1103) + .03 * n; alto = 9 + 9 * onda(X, Z, 230, 3, 33) + 3 * onda(X, Z, 60, 2, 34)
    alto = alto + F * (13 * suave(.235, .255, m) + 11 * suave(.34, .36, m)) * suave(.05, .14, w); return np.minimum(alto, 1.4 + (np.maximum(alto, 2) - 1.4) * suave(.045, .13, w) - 5.5 * (1 - suave(.022, .048, w)))

def arvore(L, x, z, H, q, y0, tons=(FC, FO, FE), log='oak_wood', grossa=None, galhos=True):
    """The great round tree of Konoha: a straight trunk with a foot of roots, boughs wide enough to run on, a crown of heads."""
    g = L.g; t = sorte(x, z, 1110)[0] * 6.28; r = grossa or .5 + H * .055
    g.fill((x - r * 2.6 - 1, y0 - 4, z - r * 2.6 - 1), (x + r * 2.6 + 1, y0 + H, z + r * 2.6 + 1), lambda X, Y, Z: np.hypot(X - x - .5, Z - z - .5) < r * (1 - .35 * np.clip((Y - y0) / H, 0, 1)) + r * 1.1 * np.clip(1 - (Y - y0) / (r * 2.4), 0, 1) ** 2 * (.55 + .45 * np.sin(np.arctan2(Z - z - .5, X - x - .5) * 5 + t)), log)
    lob = [(x + .5, y0 + H + q * .30, z + .5, q * .92)]
    for k in range(6):
        a = t + k * 1.047 + .25 * math.sin(k * 5 + t); e = q * (.80 + .22 * ((k * 7 + int(t * 3)) % 3) / 2); s = q * (.52 + .14 * ((k * 5 + int(t * 7)) % 3) / 2); y = y0 + H + q * (.12 if k % 2 else -.22); lob.append((x + .5 + math.cos(a) * e, y, z + .5 + math.sin(a) * e, s))
        if galhos and k % 2 == 0: viga(g, [(x + .5, y0 + H * .62, z + .5), (x + .5 + math.cos(a) * e, y - s * .4, z + .5 + math.sin(a) * e)], max(.7, r * .45), .7, log)
    copa(g, lob, tons)

ROCHA_FOGO = ['dripstone_block', 'dripstone_block', 'granite', 'packed_mud', 'dripstone_block', 'terracotta', 'granite', 'dripstone_block', 'brown_terracotta']
def folha(raio=165):
    L = Terra(raio, 92, 14, 71); g = L.g; X, Z = L.X, L.Z; C, E = X + 1180., Z - 640.; h = np.floor(r_folha(C, E, 150., 1.)); w, _ = leito(C, E); n2, n3 = onda(X, Z, 22, 3, 902), onda(X, Z, 8, 2, 903); dv = queda(h); mata = onda(X, Z, 74, 3, 1104)
    trilha = (np.abs(onda(X, Z, 190, 2, 1105)) < .016) & (h > 1) & (dv < 3); rocha = dv > 3
    topo = L.ids('grass_block', ((n2 > .22), 'moss_block'), ((mata > .28) & (n3 > .1), 'podzol'), (trilha, 'dirt_path'), (rocha, 'dripstone_block'), (rocha & (n3 > .15), 'grass_block'), (h < 1, 'sand'), ((h < -2), 'gravel'), ((h < -2) & (n2 > .05), 'clay'))
    L.poe(h, topo, L.ids('dripstone_block', (~(dv > 2), 'dirt'))); faixas(L, 'dripstone_block', ROCHA_FOGO)
    v = np.isin(topo, [g.id('grass_block'), g.id('moss_block')]) & (h > 0); L.planta(v, .13, 'short_grass', 41); L.planta(v & (mata > .05), .11, 'fern', 42); L.planta(v & (n2 < -.24), .06, 'dandelion', 43); L.planta(v & (n3 > .32), .05, 'azure_bluet', 44); L.planta((topo == g.id('podzol')), .16, S + 'folhas_caidas', 45)
    L.planta((h == -1) | (h == -2), .05, 'air', 46)
    def planta(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k]); m = mata[i, k]
        if y < 1 or trilha[i, k] or dv[i, k] > 3: return
        if c < .20 + .65 * suave(-.35, .15, m): grande = d > .80 and m > -.05; H = 21 + int(a * 9) if grande else 9 + int(d * 8); arvore(L, x, z, H, 8.6 + 1.6 * b if grande else 4.4 + 2.2 * b, y, ((FC, FO, FE), (FO, FO, FE), (FC, FC, FO))[int(a * 5.9) % 3])
        elif c > .93: pedra(g, x, y, z, 1.6 + 2.4 * b, [('mossy_cobblestone', 2), ('andesite', 2), ('moss_block', 1)])
        elif c > .84: copa(g, [(x, y + 1.2, z, 1.7 + b), (x + 2, y + 1, z + 1, 1.2 + a)], (FC, FO, FE))
    grade(L, 9, 8, 71, planta)
    def tronco(x, z, a, b, c, d):                                                  # a fallen trunk with moss
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 1 or c > .5 or not limpa(L, x, z, 5): return
        t = a * 6.28; e = 6 + b * 5; p, q = (x - math.cos(t) * e, y + 1.6, z - math.sin(t) * e), (x + math.cos(t) * e, y + 1.6, z + math.sin(t) * e); viga(g, [p, q], 1.7, 1.4, 'oak_wood'); viga(g, [(p[0], y + 3, p[2]), (q[0], y + 3, q[2])], .6, .5, 'moss_block', 'air')
    grade(L, 46, 36, 1120, tronco)
    return g.to_vox(), dict(tints=dict(grass=(118, 196, 72), foliage=(88, 170, 58), water=(84, 226, 244)))

# ---- Floresta da Morte ------------------------------------------------------------------------------------------------------
def r_morte(X, Z, D, F): p = onda(X, Z, 64, 3, 1201); return 5 + 4 * onda(X, Z, 120, 3, 36) + 9 * F * suave(.05, .5, onda(X, Z, 300, 2, 37)) - F * 7.5 * suave(.20, .36, p)

def gigante(L, x, z, H, r, y0):
    """A trunk as wide as a house on arched roots, its crown in shelves far overhead."""
    g = L.g; t = sorte(x, z, 1210)[0] * 6.28; CA, CM = S + 'casca_ancestral', S + 'casca_ancestral_musgo'
    def corpo(X, Y, Z): a = np.arctan2(Z - z - .5, X - x - .5); u = np.clip((Y - y0) / H, 0, 1); return np.hypot(X - x - .5, Z - z - .5) < r * (1 - .42 * u) * (1 + .09 * np.sin(a * 7 + t + Y * .05)) + r * .9 * np.clip(1 - (Y - y0) / 11, 0, 1) ** 2.2 * (.5 + .5 * np.sin(a * 5 + t))
    def casca(X, Y, Z, ax): a = np.arctan2(Z - z - .5, X - x - .5); return np.where(np.sin(a * 2 + t) + .5 * np.sin(Y * .35 + a * 3) > .55 + (Y - y0) * .02, g.id(CM), g.id(CA))
    g.fill((x - r * 2.2, y0 - 5, z - r * 2.2), (x + r * 2.2, y0 + H, z + r * 2.2), corpo, casca)
    for k in range(5):
        a = t + k * 1.257 + .3 * math.sin(k * 3 + t); e = r + 7 + 3 * ((k * 3 + int(t * 5)) % 3) / 2; c, s = math.cos(a), math.sin(a); q = (x + c * e, z + s * e); yq = L.em(round(q[0]), round(q[1])); viga(g, [(x + c * r * .5, y0 + 9 + (k % 3) * 2, z + s * r * .5), (x + c * (r + 4), y0 + 10 + (k % 2) * 4, z + s * (r + 4)), (q[0], yq - 2, q[1])], 1.9, 1.1, CM if k % 2 else CA, None, 9)
    lob = [(x + .5, y0 + H + 2, z + .5, 7.5)]
    for k in range(7):
        a = t + k * .898 + .2; e = 7.6 + (k * 5 % 3) * 1.1; y = y0 + H * (.70 + .30 * ((k * 3) % 7) / 6); s = 5.2 + (k * 2 % 3) * .7; p = (x + .5 + math.cos(a) * e, y, z + .5 + math.sin(a) * e); lob.append((*p, s)); viga(g, [(x + .5, y - 6, z + .5), p], 1.5, .8, CA)
    copa(g, lob, (MC, MO, ME), 1.75)
    for k, (a, b, c, s) in enumerate(lob[1:]):                                      # lianas from the shelves
        for j in range(3):
            q, w = a + math.cos(j * 2.3 + k) * s * .7, c + math.sin(j * 2.3 + k) * s * .7; n = 6 + (k * 7 + j * 5) % 13; xi, zi = math.floor(q), math.floor(w); y = math.floor(b)
            while y > y0 + 8 and g.get(xi, y, zi): y -= 1
            for m in range(n):
                if y - m > L.em(xi, zi) + 3 and not g.get(xi, y - m, zi): g.set(xi, y - m, zi, S + 'cipo')

def cogumelo(L, x, z, H, q, y0):
    g = L.g; viga(g, [(x + .5, y0 - 1, z + .5), (x + .8, y0 + H, z + .5)], 1.1, .8, 'mushroom_stem')
    g.fill((x - q - 1, y0 + H - 1, z - q - 1), (x + q + 2, y0 + H + q, z + q + 2), lambda X, Y, Z: (np.hypot(X - x - .5, Z - z - .5) / q) ** 2 + ((Y - y0 - H) / (q * .62)) ** 2 < 1, lambda X, Y, Z, ax: np.where(h32(np.floor(X / 2), np.floor(Z / 2) * 57 + np.floor(Y / 2), 1230) > .84, g.id('white_terracotta'), g.id(S + 'chapeu_cogumelo')))
    g.fill((x - q, y0 + H - 1, z - q), (x + q + 1, y0 + H - 1, z + q + 1), lambda X, Y, Z: np.hypot(X - x - .5, Z - z - .5) < q - .6, 'mushroom_stem', 'solid')

def morte(raio=150):
    L = Terra(raio, 100, 12, 72); g = L.g; X, Z = L.X, L.Z; C, E = X - 310., Z + 905.; h = np.floor(r_morte(C, E, 150., 1.)); n1, n2, n3 = onda(X, Z, 40, 2, 901), onda(X, Z, 22, 3, 902), onda(X, Z, 8, 2, 903); dv = queda(h)
    topo = L.ids('podzol', (n2 > .12, 'moss_block'), (n2 < -.22, 'rooted_dirt'), (n1 + n3 * .3 > .42, 'mud'), (h < 2, 'mud'), (h < 0, 'mud')); L.poe(h, topo, L.ids('mud', (n3 > .2, 'packed_mud')))
    s = h > 0; L.planta(s & (n2 > -.1), .16, 'fern', 42); L.planta(s & (n3 > .2), .10, S + 'raizes_expostas', 43); L.planta(s & (n2 < 0), .16, S + 'folhas_podres', 44); L.planta(s & (n1 < -.2) & (n3 > 0), .05, S + 'cogumelo_brilhante', 45); L.planta(s & (n3 < -.3), .05, 'brown_mushroom', 46)
    ocup = []
    def grandes(x, z, a, b, c, d):
        y = int(h[x + raio, z + raio])
        if c > .86 or y < 1 or not limpa(L, x, z, 4, True): return
        ocup.append((x, z)); gigante(L, x, z, 44 + int(d * 20), 3.6 + 2.2 * b, y)
    grade(L, 27, 18, 1240, grandes, 19)
    longe = lambda x, z, q: all((x - u) ** 2 + (z - w) ** 2 > q * q for u, w in ocup)
    def medio(x, z, a, b, c, d):
        y = int(h[x + raio, z + raio])
        if y < 1 or not longe(x, z, 9): return
        if c < .42: arvore(L, x, z, 15 + int(d * 12), 4.8 + 2 * b, y, (MC, MO, ME), S + 'casca_ancestral')
        elif c < .54: cogumelo(L, x, z, 3 + int(d * 6), 2.6 + 2.6 * b, y)
        elif c < .66: pedra(g, x, y, z, 1.6 + 2.6 * b, [('mossy_cobblestone', 2), ('moss_block', 2), ('tuff', 1)])
        elif c < .84: copa(g, [(x, y + 1.3, z, 1.9 + b), (x + 2, y + 1, z + 1, 1.4 + a)], (MC, MO, ME))
    grade(L, 13, 11, 1250, medio)
    def ponte(x, z, a, b, c, d):                                                    # fallen giants, hollow, crossing the pools
        if c > .55: return
        t = a * 6.28; e = 15; p, q = (x - math.cos(t) * e, z - math.sin(t) * e), (x + math.cos(t) * e, z + math.sin(t) * e)
        if not (longe(*p, 9) and longe(*q, 9) and longe(x, z, 8)): return
        y = [max(1, L.em(round(u), round(w))) + 2.2 for u, w in (p, q)]; viga(g, [(p[0], y[0], p[1]), (q[0], y[1], q[1])], 3.2, 2.7, S + 'casca_ancestral_musgo'); g.fill((x - 17, min(y) - 3, z - 17), (x + 17, max(y) + 3, z + 17), lambda X, Y, Z: cap((X, Y, Z), (p[0] * 1.02 - x * .02, y[0], p[1] * 1.02 - z * .02), (q[0], y[1], q[1]), 1.9, 1.6) < 0, None)
    grade(L, 62, 44, 1260, ponte, 20)
    return g.to_vox(), dict(tints=dict(grass=(84, 104, 52), foliage=(70, 92, 46), water=(58, 78, 52)))

# ---- Vale do Fim ------------------------------------------------------------------------------------------------------------
def garganta(X, Z):
    """How far (in blocks) from the river's middle, and the same with each pillar of the wall standing at its own depth."""
    g = geracao.rios(X + 900, Z, 1000.); P = 8.; A, B = X + 3 * onda(X, Z, 18, 2, 1301), Z + 3 * onda(X, Z, 18, 2, 1302); i, k = np.floor(A / P), np.floor(B / P); melhor = np.full(X.shape, 9e9); q = np.zeros(X.shape); alt = q.copy()
    for a in (-1, 0, 1):
        for b in (-1, 0, 1): u, w = i + a, k + b; d = np.hypot((u + .15 + .7 * h32(u, w, 1303)) * P - A, (w + .15 + .7 * h32(u, w, 1304)) * P - B); m = d < melhor; melhor = np.where(m, d, melhor); q = np.where(m, h32(u, w, 1305), q); alt = np.where(m, h32(u, w, 1306), alt)
    return g, q, alt
def r_vale(X, Z, D, F):
    g, q, a = garganta(X, Z); alto = 38 + 15 * F * suave(-.3, .5, onda(X, Z, 420, 3, 42)) + 3 * onda(X, Z, 60, 2, 43); e = g + (q - .5) * 13; muro = suave(29, 31.5, e) * (.60 + .05 * np.floor(a * 3)) + suave(38, 40.5, e + a * 5) * .24; muro = np.where(e > 48, 1, np.minimum(muro, .97))
    fundo = 1.6 + 2.5 * suave(20, 28, g) - 8 * (1 - suave(13, 21, g)); return (24 * (1 - F) + alto * F) * (1 - F) + F * np.where(e < 29, fundo, fundo + (alto - fundo) * muro)

LAJES = ['stone', 'andesite', 'andesite', S + 'pedra_da_estatua', S + 'pedra_da_estatua', 'tuff', 'stone', S + 'pedra_da_estatua_escura', S + 'pedra_da_estatua', 'deepslate', 'andesite', S + 'pedra_da_estatua', 'cobbled_deepslate']
def vale(raio=165):
    L = Terra(raio, 104, 14, 73); g = L.g; X, Z = L.X, L.Z; CX, CZ = VALE; C, E = X + CX, Z + CZ; h = np.floor(r_vale(C, E, 150., 1.)); d, _, _ = garganta(C, E); n1, n2, n3 = onda(X, Z, 50, 3, 901), onda(X, Z, 22, 3, 902), onda(X, Z, 8, 2, 903); dv = queda(h); parede = (dv > 3)
    alto = h > 12; regos = (np.abs(onda(X, Z, 150, 2, 1310)) < .02) & (h > 30)
    topo = L.ids('grass_block', (n2 > .3, 'moss_block'), (alto & (d < 70) & (n3 > .1), 'stone'), (parede, S + 'pedra_da_estatua'), (parede & (n3 > .28), 'moss_block'), (~alto & (n2 > 0), 'gravel'), (~alto & (n2 <= 0) & (h > 1), 'grass_block'), (h < 1, 'gravel'), (h < -3, 'stone'))
    L.poe(h, topo, L.ids(S + 'pedra_da_estatua', (dv < 2, 'dirt'))); faixas(L, S + 'pedra_da_estatua', LAJES, 1, None, 3.2)
    v = (topo == g.id('grass_block')) & (h > 0); L.planta(v, .16, 'short_grass', 41); L.planta(v & (n2 < -.2), .05, 'oxeye_daisy', 42); L.planta(v & (n3 > .3), .04, 'cornflower', 43)
    # moss hangs from the lips of the slabs
    i, k = np.nonzero(parede & (h32(X, Z, 1311) < .20))
    for a, b in zip(i.tolist(), k.tolist()):
        for (p, q, face) in ((1, 0, 'west'), (-1, 0, 'east'), (0, 1, 'north'), (0, -1, 'south')):
            if 0 <= a + p <= 2 * raio and 0 <= b + q <= 2 * raio and h[a, b] - h[a + p, b + q] > 5:
                for m in range(2 + (a * 7 + b * 3) % 6): y = int(h[a, b]) - m; g.get(a + p - raio, y, b + q - raio) or g.set(a + p - raio, y, b + q - raio, 'vine[%s=true]' % face)
    def planta(x, z, a, b, c, e):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 1 or parede[i, k] or regos[i, k]: return
        if y > 30 and limpa(L, x, z, 2):
            if c < .16 + .62 * suave(-.1, .25, n1[i, k]): arvore(L, x, z, 9 + int(e * 8), 4.4 + 2.2 * b, y)
            elif c > .9: pedra(g, x, y, z, 2 + 2.6 * b, [(S + 'pedra_da_estatua', 2), ('andesite', 2), ('moss_block', 1)])
        elif y > 12 and c < .5: pinheiro_torto(L, x, z, 6 + int(e * 5), y)
        elif y <= 6 and c > .72: pedra(g, x, y, z, 2 + 3 * b, [(S + 'pedra_da_estatua', 2), ('andesite', 2), ('moss_block', 1)])
        elif y <= 6 and c < .16 and limpa(L, x, z, 2): arvore(L, x, z, 8 + int(e * 4), 3.8 + b, y)
    grade(L, 9, 8, 1320, planta)
    def rolada(x, z, a, b, c, e):                                                   # fallen blocks of the wall, in the river
        if d[x + raio, z + raio] < 17 and c < .5: pedra(g, x, -4, z, 3 + 3.4 * b, [(S + 'pedra_da_estatua', 2), ('andesite', 1), ('moss_block', 1)], 1.6)
    grade(L, 17, 12, 1330, rolada)
    # the falls: where a stream of the high land meets the rim, and wider ones on their own
    feitas = []
    beira = np.argwhere((dv > 14) & (h > 30))
    for a, b in beira.tolist():
        x, z = a - raio, b - raio
        if max(abs(x), abs(z)) > raio - 20 or h32(x, z, 1340) > .3 or any((x - u) ** 2 + (z - w) ** 2 < 62 ** 2 for u, w in feitas): continue
        feitas.append((x, z)); cachoeira(L, x, z, d, 3.6 + 2.5 * float(h32(x, z, 1341)))
    return g.to_vox(), dict(tints=dict(grass=(120, 186, 84), foliage=(88, 164, 66), water=(110, 196, 232)))

def cachoeira(L, x, z, d, larg):
    """Water over the rim at x, z: the lip cut one deep, the sheet down the face, step by step, to the river."""
    g, h, R = L.g, L.h, L.R; gx, gz = np.gradient(d); w = 6; i, k = x + R, z + R; dx, dz = -gx[i - w:i + w, k - w:k + w].mean(), -gz[i - w:i + w, k - w:k + w].mean(); n = math.hypot(dx, dz) or 1; dx, dz = dx / n, dz / n; ag = 'water[level=0]'
    for t in np.arange(-26, 44, .5):
        for s in np.arange(-larg, larg + .1, .5):
            s2 = s + (1.6 * math.sin(t * .23) if t < 0 else 0); a, b = round(i + dx * t - dz * s2), round(k + dz * t + dx * s2)
            if not (1 <= a < 2 * R and 1 <= b < 2 * R): continue
            y = int(h[a, b]); X, Z = a - R, b - R
            if t <= 0: 
                if y < 30: continue
                g.box(X, y, Z, X, y + 5, Z, None); g.set(X, y, Z, ag); g.set(X, y - 1, Z, 'gravel')
            else:
                if y < 0: continue
                a0, b0 = round(i + dx * (t - 1.6) - dz * s), round(k + dz * (t - 1.6) + dx * s); cima = int(h[a0, b0]); g.box(X, y + 1, Z, X, max(cima, y + 1), Z, None)
                for q in range(y + (1 if y > 0 else 0), max(cima, y + 1) + 1): g.set(X, q, Z, ag)

# ---- Vila da Chuva ----------------------------------------------------------------------------------------------------------
def r_chuva(X, Z, D, F): m = onda(X, Z, 120, 3, 1401); return (1 - F) * (2.5 + 10 * onda(X, Z, 210, 3, 44)) + F * (-5 + 8.2 * suave(-.02, .12, m) + 5 * suave(.30, .33, m) + 1.2 * onda(X, Z, 30, 2, 1402))

def torre(L, x, z, H, r, y0, s=1410):
    """An iron tower of Amegakure: stages one on the other, each narrower, ribs of pipe all the way up, collars, a crown of spikes."""
    g = L.g; a, b, c = sorte(x, z, s, s + 1, s + 2); M, MD, CANO, AN = S + 'metal_da_chuva', S + 'metal_da_chuva_escuro', S + 'cano_de_metal', S + 'anel_de_metal'; y = y0 - 6; topo = y0 + H; n = 3 + int(a * 3); ry = r
    for e in range(n):
        y1 = y0 + round(H * (1 - (1 - (e + 1) / n) ** 1.25)); larg = ry
        def corpo(X, Y, Z): u, w = np.abs(X - x - .5), np.abs(Z - z - .5); return (np.maximum(u, w) < larg) & (u + w < larg * 1.55)
        def pele(X, Y, Z, ax):
            u, w = np.abs(X - x - .5), np.abs(Z - z - .5); q = np.floor(np.minimum(u, w)); Y = np.floor(Y); jan = (q % 3 == 1) & (Y % 7 < 2) & (h32(np.floor(X) * 3 + np.floor(Z), Y // 7, 1420) > .84); return np.where(jan, g.id('shroomlight'), np.where(Y % 7 == 6, g.id(AN), np.where((q % 4 == 3), g.id(MD), np.where(h32(np.floor(X / 3) * 5 + np.floor(Z / 3), Y // 5, 1421) > .86, g.id(S + 'ferrugem'), g.id(M)))))
        g.fill((x - larg, y, z - larg), (x + larg + 1, y1, z + larg + 1), corpo, pele)
        g.fill((x - larg - 2, y1 - 1, z - larg - 2), (x + larg + 3, y1, z + larg + 3), lambda X, Y, Z: (np.maximum(np.abs(X - x - .5), np.abs(Z - z - .5)) < larg + 1.6) & (np.abs(X - x - .5) + np.abs(Z - z - .5) < larg * 1.55 + 2), MD)
        for q in range(4):
            t = q * math.pi / 2 + math.pi / 4; u, w = x + .5 + math.cos(t) * larg * 1.12, z + .5 + math.sin(t) * larg * 1.12; viga(g, [(u, y, w), (u, y1 + 3 + (q * 5 + e) % 6, w)], 1.05, 1.05, CANO + '[axis=y]')
        if e and larg > 2.4:                                                         # a pipe that leaves the wall and comes back
            t = (e * 2.4 + b * 6) ; u, w = math.cos(t), math.sin(t); viga(g, [(x + u * larg, y + 4, z + w * larg), (x + u * (larg + 5), y + 5, z + w * (larg + 5)), (x + u * (larg + 4), y1 - 3, z + w * (larg + 4)), (x + u * (larg - 1), y1 - 2, z + w * (larg - 1))], .9, .9, CANO + '[axis=y]', None, 9)
        y = y1; ry = max(1.6, ry * .72)
    viga(g, [(x + .5, topo, z + .5), (x + .5, topo + H * .30, z + .5)], max(1.1, ry * .8), .55, MD)
    for q in range(3): t = q * 2.1 + c * 6; g.box(round(x + math.cos(t) * ry), topo, round(z + math.sin(t) * ry), round(x + math.cos(t) * ry), topo + 5 + q * 3, round(z + math.sin(t) * ry), 'iron_bars[east=false,north=false,south=false,west=false,waterlogged=false]')

def chuva(raio=165):
    L = Terra(raio, 132, 14, 74); g = L.g; X, Z = L.X, L.Z; C, E = X + 420., Z + 2210.; h = np.floor(r_chuva(C, E, 150., 1.)); n1, n2, n3 = onda(X, Z, 40, 2, 901), onda(X, Z, 22, 3, 902), onda(X, Z, 8, 2, 903); dv = queda(h); laje = onda(X, Z, 46, 2, 1430) > .06; junta = ((X % 9 == 0) | (Z % 9 == 0))
    topo = L.ids('mud', (n2 > .15, 'gravel'), (n2 < -.2, 'moss_block'), (laje, 'gray_concrete'), (laje & (n3 > .2), 'light_gray_concrete'), (laje & (n3 < -.32), 'polished_andesite'), (laje & junta, 'polished_deepslate'), (h < 0, 'mud'), ((h < -2) & (n2 > 0), 'gravel'))
    poca = (h > 0) & (dv == 0) & (n3 + n2 * .5 > .34); q = np.pad(h, 1, mode='edge'); poca &= (np.minimum.reduce([q[:-2, 1:-1], q[2:, 1:-1], q[1:-1, :-2], q[1:-1, 2:]]) >= h); topo = np.where(poca, g.id('water[level=0]'), topo)
    L.poe(h, topo, L.ids('mud', (laje | (dv > 2), S + 'metal_da_chuva_escuro'), (n3 > .3, 'stone')))
    s = (h > 0) & ~laje & ~poca; L.planta(s, .08, 'dead_bush', 41); L.planta(s & (n2 < 0), .14, 'short_grass', 42); L.planta(s & (n3 > .1), .06, 'fern', 43)
    fim = []
    def torres(x, z, a, b, c, d):
        if c > .62 or max(abs(x), abs(z)) > raio - 12: return
        y = max(-3, L.em(x, z)); H = 32 + int(66 * d ** 1.5); fim.append((x, z, H)); torre(L, x, z, H, 3.2 + H * .046 + 1.4 * b, y)
    grade(L, 44, 30, 1440, torres, 12)
    for i, (x, z, H) in enumerate(fim):                                               # pipes from tower to tower
        for u, w, K in fim[i + 1:]:
            if 24 < math.hypot(u - x, w - z) < 52 and h32(x + u, z + w, 1450) < .5: y = min(H, K) * (.35 + .3 * float(h32(x, w, 1451))); viga(g, [(x, y, z), (u, y + 2, w)], 1.25, 1.25, S + 'cano_de_metal[axis=x]', 'air')
    longe = lambda x, z, q: all((x - u) ** 2 + (z - w) ** 2 > q * q for u, w, _ in fim)
    def resto(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if not longe(x, z, 13): return
        if c < .16: t = a * 6.28; e = 5 + b * 6; viga(g, [(x - math.cos(t) * e, y + 1, z - math.sin(t) * e), (x + math.cos(t) * e, y + 1.5 + d * 4, z + math.sin(t) * e)], 1.9, 1.9, S + 'cano_de_metal[axis=x]')
        elif c < .30 and y > 0:                                                      # a drowned tree, bare
            H = 7 + int(d * 6); viga(g, [(x + .5, y - 1, z + .5), (x + 1.2, y + H, z + .5)], .9, .5, 'dark_oak_log')
            for m in range(4): t = m * 1.7 + a * 6; f = .45 + m * .15; viga(g, [(x + .7, y + H * f, z + .5), (x + .7 + math.cos(t) * 3.6, y + H * f + 2.6, z + .5 + math.sin(t) * 3.6)], .55, .5, 'dark_oak_log')
        elif c < .40: pedra(g, x, y, z, 2 + 2 * b, [('gray_concrete', 2), ('cobbled_deepslate', 2), (S + 'metal_da_chuva_escuro', 1)])
        elif c < .47: H = 6 + int(d * 9); g.box(x, y, z, x + 2, y + H, z + 2, S + 'metal_da_chuva_escuro'); g.box(x + 1, y + H, z + 1, x + 1, y + H + 4, z + 1, 'iron_bars[east=false,north=false,south=false,west=false,waterlogged=false]')
    grade(L, 15, 13, 1460, resto, 14)
    return g.to_vox(), dict(tints=dict(grass=(96, 110, 92), foliage=(78, 96, 80), water=(74, 92, 112)))

# ---- Monte Myoboku ----------------------------------------------------------------------------------------------------------
def agulhas(X, Z, cel, s0, s1, H0, H1, sem, falta=.2, n=0., pot=4., saia=12., bico=0.):
    """Needles of rock, one to a cell: height of the tallest over each column."""
    i0, k0 = np.floor(X / cel), np.floor(Z / cel); out = np.zeros(X.shape)
    for a in (-1, 0, 1):
        for b in (-1, 0, 1):
            i, k = i0 + a, k0 + b; c = h32(i, k, sem); x, z = (i + .5 + (h32(i, k, sem + 1) - .5) * .56) * cel, (k + .5 + (h32(i, k, sem + 2) - .5) * .56) * cel; s = s0 + (s1 - s0) * h32(i, k, sem + 3); H = H0 + (H1 - H0) * (np.maximum(c - falta, 0) / (1 - falta)) ** 1.5; an = h32(i, k, sem + 4) * 3.14; u, w = X - x, Z - z; d = np.hypot((u * np.cos(an) + w * np.sin(an)) * .8, -u * np.sin(an) + w * np.cos(an)) + n; t = np.arctan2(w, u); d = d * (1 + .10 * np.sin(t * 3 + an * 5) + .07 * np.sin(t * 7 + an * 9)); e = np.clip(d / s, 0, 1)
            out = np.maximum(out, np.where(c > falta, np.where(d < s, H * ((1 - e ** pot) ** .55 * (1 - bico) + (1 - e) ** .85 * bico) + 3, np.clip(1 - (d - s) / saia, 0, 1) ** 2 * 7), 0))
    return out
def r_myoboku(X, Z, D, F):
    n = onda(X, Z, 40, 2, 1501); p = onda(X, Z, 110, 3, 1502); ch = 9 + 7 * onda(X, Z, 230, 2, 47) + 2.5 * n - F * 12 * suave(.18, .34, p); return ch * F + 14 * (1 - F) + F * agulhas(X, Z, 92., 13, 24, 34, 96, 1510, .22, 3.5 * n + 2.5 * onda(X, Z, 11, 2, 1503), 5., 12., .62) * suave(.30, .16, p)

def folhona(L, x, z, H, alc, larg, t, y0, agua=False, cor=0):
    """A leaf as large as a roof on its own stalk: it rises, bends over and hangs; some pour water from the tip."""
    g = L.g; c, s = math.cos(t), math.sin(t); ids = (S + 'folha_gigante', S + 'folha_gigante_escura') if cor < 2 else (S + 'folha_gigante_amarela', S + 'folha_gigante'); P = bent([(x + .5, y0 + H * .62, z + .5), (x + .5 + c * alc * .25, y0 + H * 1.22, z + .5 + s * alc * .25), (x + .5 + c * alc * .8, y0 + H * 1.12, z + .5 + s * alc * .8), (x + .5 + c * alc, y0 + H * .62, z + .5 + s * alc)], 26)
    viga(g, [(x + .5 - c * 2, y0 - 2, z + .5 - s * 2), (x + .5 - c * 1.5, y0 + H * .4, z + .5 - s * 1.5), P[3]], 1.6, 1.1, S + 'caule_gigante')
    for i, (a, b) in enumerate(zip(P, P[1:])):
        u = i / 25; w = larg * math.sin(math.pi * min(1, .10 + u * .93)) ** .7
        for q in np.arange(-w, w + .1, .5):
            for f in (0, .5):
                p = a + (b - a) * f; X, Z, Y = p[0] - s * q, p[2] + c * q, p[1] + (abs(q) * .34 if not agua else abs(q) ** 1.6 * .22); X, Y, Z = map(math.floor, (X, Y, Z)); o = g.get(X, Y, Z)
                if o is None or 'folha_g' in o or 'folhas' in o: g.set(X, Y, Z, S + 'caule_gigante' if abs(q) < .8 else ids[1] if (int(abs(q) * 1.0 + i * .9) % 4 == 0) else ids[0]); g.get(X, Y - 1, Z) or abs(q) > w - 1 or g.set(X, Y - 1, Z, ids[1])
    if agua:
        X, Z = P[-1][0] + c * 1.5, P[-1][2] + s * 1.5; y1 = P[-1][1]
        for a in range(-2, 3):
            for b in range(-2, 3):
                if a * a + b * b < 5.5:
                    xi, zi = math.floor(X) + a, math.floor(Z) + b; yb = L.em(xi, zi) + 1
                    for y in range(max(0, yb), int(y1) + 2): g.set(xi, y, zi, 'water[level=0]')

def bolota(L, x, z, q, y0, k):
    """The round spotted growths of the toads' land."""
    g = L.g; cor = ((S + 'folha_gigante_escura', 'pink_terracotta'), (S + 'caule_gigante', 'white_terracotta'), ('green_terracotta', S + 'petala_gigante_rosa'))[k % 3]
    def m(X, Y, Z, ax): u, w, v = X - x, Y - y0, Z - z; a = np.arctan2(v, u) * q / 2.1; b = np.arctan2(w, np.hypot(u, v)) * q / 2.1; i, j = np.floor(b), np.floor(a + (np.floor(b) % 2) * .5); d = np.hypot(b - i - .5, a + (i % 2) * .5 - j - .5); return np.where(d < .15 + .28 * h32(i, j, 1530 + k), g.id(cor[1]), g.id(cor[0]))
    g.fill((x - q - 1, y0 - 3, z - q - 1), (x + q + 1, y0 + q, z + q + 1), lambda X, Y, Z: (X - x) ** 2 + ((Y - y0) * 1.18) ** 2 + (Z - z) ** 2 < q * q, m)

PICO = ['andesite', 'mossy_cobblestone', S + 'pedra_do_pico', S + 'pedra_do_pico', 'moss_block', S + 'pedra_do_pico_clara', 'andesite', 'tuff', 'moss_block', S + 'pedra_do_pico']
def myoboku(raio=165):
    L = Terra(raio, 138, 14, 75); g = L.g; X, Z = L.X, L.Z; C, E = X + 3300., Z + 480.; h = np.floor(np.minimum(r_myoboku(C, E, 150., 1.), 128)); n1, n2, n3 = onda(X, Z, 40, 2, 901), onda(X, Z, 22, 3, 902), onda(X, Z, 8, 2, 903); dv = queda(h); roch = dv > 3
    topo = L.ids('grass_block', (n2 > .05, 'moss_block'), (roch, S + 'pedra_do_pico'), (roch & (n3 > -.05), 'moss_block'), (h < 1, 'clay'), ((h < 1) & (n2 > 0), 'mud')); L.poe(h, topo, L.ids(S + 'pedra_do_pico', (dv < 2, 'dirt'))); faixas(L, S + 'pedra_do_pico', PICO, 2, None, 4)
    # moss runs down the needles in stripes
    i, j, k = np.nonzero(np.isin(g.a, [g.id(b) for b in PICO])); e = (onda(X, Z, 7, 2, 1540)[i, k] + .22 * np.sin(j * .19 + i * .3)) > .16; g.a[i[e], j[e], k[e]] = g.id('moss_block')
    s = (h > 0) & ~roch; L.planta(s, .15, 'short_grass', 41); L.planta(s & (n2 > 0), .10, 'fern', 42); L.planta(s & (n3 > .3), .06, 'dandelion', 43); L.planta(s & (n3 < -.35), .05, 'orange_tulip', 44)
    raso = (h < -1); i, k = np.nonzero(raso & (h32(X, Z, 1541) < .05)); g.a[i, 0 - g.lo[1], k] = np.where(g.a[i, 0 - g.lo[1], k] == 0, g.id('lily_pad'), g.a[i, 0 - g.lo[1], k])
    pos = []
    def grandes(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 1 or y > 28 or dv[i, k] > 3 or c > .80: return
        # water pours into a pond when one is in reach
        alvo = None; alc = 11 + 4 * b
        for q in range(16):
            t = q * math.pi / 8; u, w = round(x + math.cos(t) * alc), round(z + math.sin(t) * alc)
            if abs(u) < raio - 4 and abs(w) < raio - 4 and h[u + raio, w + raio] < -1: alvo = t; break
        pos.append((x, z)); folhona(L, x, z, 18 + int(d * 13), alc, 6.2 + 2.4 * a, a * 6.28 if alvo is None else alvo, y, alvo is not None, 2 if c > .70 else 0)
    grade(L, 26, 20, 1550, grandes, 20)
    longe = lambda x, z, q: all((x - u) ** 2 + (z - w) ** 2 > q * q for u, w in pos)
    def resto(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 1: return
        if y > 32:
            if dv[i, k] < 4 and c < .75: pinheiro_torto(L, x, z, 7 + int(d * 6), y, 61, (FC, FO, FE))
            return
        if dv[i, k] > 3 or not longe(x, z, 7): return
        if c < .13: bolota(L, x, z, 3.6 + 4.4 * b, y, int(d * 3))
        elif c < .40: arvore(L, x, z, 8 + int(d * 7), 4 + 2.4 * b, y)
        elif c < .52: [folhona(L, x, z, 5 + 3 * b, 5 + a, 1.9, a * 6.28 + q * 2.09, y, False, 2 if d > .85 else 0) for q in range(3)]
        elif c < .60: cogumelo(L, x, z, 4 + int(d * 7), 3 + 2.6 * b, y)
        elif c < .72: copa(g, [(x, y + 1.3, z, 2 + b), (x + 2, y + 1, z + 1, 1.4 + a)], (FC, FO, FE))
    grade(L, 12, 10, 1560, resto)
    return g.to_vox(), dict(tints=dict(grass=(150, 204, 58), foliage=(122, 186, 52), water=(150, 216, 200)))

# ---- Mar da Névoa -----------------------------------------------------------------------------------------------------------
def r_nevoa(X, Z, D, F):
    m = onda(X, Z, 230, 4, 69); n = onda(X, Z, 30, 2, 1601); baixo = -(9 + 13 * F) + 3 * onda(X, Z, 90, 2, 70) + 34 * suave(.10, .30, m) * F; baixo = np.where(baixo > 2, 2 + (baixo - 2) * .62, baixo); return baixo + F * agulhas(X, Z, 78., 7, 17, 30, 78, 1610, .30, 3 * n + 2.6 * onda(X, Z, 9, 2, 1602), 4., 9., .42) * suave(-.42, -.18, m)

BREU = ['deepslate', 'cobbled_deepslate', 'deepslate', 'tuff', 'cobbled_deepslate', 'deepslate', 'tuff', 'andesite', 'tuff']
def nevoa(raio=165):
    L = Terra(raio, 112, 20, 76); g = L.g; X, Z = L.X, L.Z; C, E = X + 1500., Z + 2600.; h = np.floor(np.clip(r_nevoa(C, E, 150., 1.), -17, 100)); n1, n2, n3 = onda(X, Z, 40, 2, 901), onda(X, Z, 22, 3, 902), onda(X, Z, 8, 2, 903); dv = queda(h); roch = dv > 3
    topo = L.ids('grass_block', (n2 > .05, 'moss_block'), ((n2 < -.3) & (h < 14), 'podzol'), (roch, 'deepslate'), (roch & (n3 > .3), 'moss_block'), (h < 3, 'gravel'), ((h < 3) & (n2 > .1), 'stone'), (h < -5, 'stone'), ((h < -5) & (n2 > 0), 'gravel')); L.poe(h, topo, L.ids('deepslate', (dv < 2, 'dirt'), (h < 1, 'stone'))); veios(L, 'deepslate', BREU)
    s = np.isin(topo, [g.id('grass_block'), g.id('podzol'), g.id('moss_block')]) & (h > 2) & ~roch; L.planta(s, .20, 'short_grass', 41); L.planta(s & (n2 > 0), .12, 'fern', 42)
    def planta(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 3:
            if -9 < y and c < .22: pedra(g, x, y, z, 2.2 + 3 * b, [('deepslate', 2), ('tuff', 1), ('stone', 1)], 1.9)
            return
        if dv[i, k] > 4: return
        if y > 24: c < .85 and pinheiro_torto(L, x, z, 7 + int(d * 6), y, lado=.7 + a * .8)
        elif c < .50: pinheiro_torto(L, x, z, 9 + int(d * 8), y, lado=.5 + a * 1.2)
        elif c < .64: H = 14 + int(d * 9); cone(L, x, z, H, 3.4 + b, y)
        elif c < .74: pedra(g, x, y, z, 2 + 2.6 * b, [('deepslate', 2), ('tuff', 2), ('moss_block', 1)])
        elif c < .84: copa(g, [(x, y + 1.2, z, 1.8 + b), (x + 2, y + 1, z + 1, 1.3 + a)], (PI, PI, PE))
    grade(L, 9, 8, 1620, planta)
    def arco(x, z, a, b, c, d):                                                       # a bow of rock standing in the sea
        if c > .5 or not -40 < L.em(x, z) < -3: return
        t = a * 6.28; e = 10 + 4 * b; H = 20 + 12 * d; viga(g, [(x - math.cos(t) * e, -14, z - math.sin(t) * e), (x - math.cos(t) * e * .9, H * 1.35, z - math.sin(t) * e * .9), (x + math.cos(t) * e * .7, H * 1.5, z + math.sin(t) * e * .7), (x + math.cos(t) * e, -14, z + math.sin(t) * e)], 5.2, 4, [('deepslate', 3), ('tuff', 2), ('stone', 2), ('cobbled_deepslate', 1)], None, 14)
    grade(L, 88, 60, 1630, arco, 20)
    return g.to_vox(), dict(tints=dict(grass=(92, 128, 92), foliage=(74, 112, 84), water=(52, 100, 108)))

def cone(L, x, z, H, q, y0, tons=(PI, PI, PE), log='spruce_log'):
    """A dark fir in ragged tiers."""
    g = L.g; g.box(x, y0, z, x, y0 + H - 2, z, log + '[axis=y]'); p = sorte(x, z, 1640)[0] * 6; y1 = y0 + H * .22
    def f(X, Y, Z): u = np.clip((Y - y1) / (y0 + H - y1), 0, 1.01); t = np.arctan2(Z - z - .5, X - x - .5); return (np.hypot(X - x - .5, Z - z - .5) < q * (1.04 - u) * (.55 + .6 * (1 - ((Y - y1) / 3.2) % 1)) * (1 + .14 * np.sin(t * 3 + p + Y)) + .4) & (Y > y1) & (u < 1)
    g.fill((x - q * 1.4, y1, z - q * 1.4), (x + q * 1.4 + 1, y0 + H, z + q * 1.4 + 1), f, lambda X, Y, Z, ax: np.where(((Y - y1) / 3.2) % 1 > .5, g.id(tons[0]), g.id(tons[2])), 'air')

# ---- Deserto do Vento -------------------------------------------------------------------------------------------------------
def r_vento(X, Z, D, F):
    n = onda(X, Z, 90, 2, 38); m = onda(X, Z, 260, 3, 39) + .035 * onda(X, Z, 34, 3, 1701); u = (X * .8 + Z * .6 + 26 * n + 9 * onda(X, Z, 40, 2, 1702)) / 62; f = u - np.floor(u); du = np.where(f < .74, (f / .74) ** 1.5, (1 - f) / .26); amp = .35 + .65 * suave(-.4, .3, onda(X, Z, 150, 2, 40))
    fenda = np.abs(onda(X + 10 * n, Z, 96, 3, 1703)); fd = suave(.018, .050, fenda); alt = (30 * suave(.150, .170, m) + 12 * suave(.225, .235, m) + 10 * suave(.31, .32, m)) * (.10 + .90 * fd); return 8 + F * (15 * du * amp * suave(.19, .08, m) + alt)

OURO = [S + 'deserto_areia', S + 'deserto_rocha_clara', S + 'deserto_areia', S + 'deserto_areia', S + 'deserto_rocha_clara', 'smooth_sandstone', S + 'deserto_areia', S + 'deserto_rocha_clara', S + 'deserto_rocha', S + 'deserto_rocha_clara', S + 'deserto_areia', S + 'deserto_areia']
def vento(raio=165):
    from kame import palma
    L = Terra(raio, 86, 12, 77); g = L.g; X, Z = L.X, L.Z; C, E = X + SUNA[0], Z + SUNA[1]; h = np.floor(r_vento(C, E, 150., 1.)); R0 = np.hypot(X - OASIS[0], (Z - OASIS[1]) * 1.2) + 4 * onda(X, Z, 22, 2, 1710); h = np.where(R0 < 34, np.minimum(h, np.floor(1.5 + (h - 1.5) * suave(17, 34, R0))), h); h = np.where(R0 < 12, -3 + np.floor(np.clip(R0 - 8, 0, 4) * .8), h)
    n1, n2, n3 = onda(X, Z, 50, 3, 901), onda(X, Z, 22, 3, 902), onda(X, Z, 8, 2, 903); dv = queda(h); roch = dv > 2; mesa = h > 28; vela = onda((X * .8 + Z * .6) * 1., (Z * .8 - X * .6) * .22, 9, 3, 1711); verde = R0 < 19 + n3 * 4
    topo = L.ids(S + 'deserto_areia', (mesa & (vela > .02), 'smooth_sandstone'), (mesa & (vela > .24), 'sand'), (mesa & (vela < -.30), S + 'deserto_rocha_clara'), (roch & (h > 12), S + 'deserto_rocha'), (verde, 'grass_block'), (verde & (n3 > .3), 'moss_block'), (h < 1, S + 'areia_molhada'))
    L.poe(h, topo, L.ids(S + 'deserto_areia', ((h > 24) | (dv > 3), S + 'deserto_rocha'))); faixas(L, S + 'deserto_rocha', OURO, 2, None, 3)
    L.planta((topo == g.id(S + 'deserto_areia')) & (h > 0), .006, S + 'capim_seco', 41); L.planta((topo == g.id(S + 'deserto_areia')) & (n2 > .2), .012, 'dead_bush', 42); L.planta((topo == g.id('grass_block')) & (h > 0), .4, 'short_grass', 43); L.planta(verde & (h > 0), .14, 'fern', 44)
    def planta(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if R0[i, k] < 26 or dv[i, k] > 3: return
        if y > 28 and c > .965: H = 9 + int(d * 14); g.fill((x - 6, y - 2, z - 6), (x + 7, y + H, z + 7), lambda X, Y, Z: np.hypot(X - x, Z - z) < (2.6 + 2 * b) * (1.25 - .55 * (Y - y) / H + .22 * np.sin((Y - y) * .8 + a * 6)), S + 'deserto_rocha'); return
        if c < .07: pedra(g, x, y, z, 2 + 4 * b, [(S + 'deserto_rocha', 3), (S + 'deserto_rocha_clara', 2), ('smooth_sandstone', 1)], 1 + d)
    grade(L, 11, 9, 1720, planta)
    for q in range(8):                                                                 # the palms of the oasis, in clumps
        a, b, c = sorte(q, 5, 1740, 1741, 1742); t = q * .785 + a * .5; r = 14.5 + 7 * b; x, z = round(OASIS[0] + math.cos(t) * r), round(OASIS[1] + math.sin(t) * r / 1.2)
        if L.em(x, z) > 0: palma(L, x, z, 8 + int(c * 8), a * 6.28, 3 + 2 * b)
    def agulha(x, z, a, b, c, d):                                                     # wind-cut pillars and bows
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y > 24 or R0[i, k] < 40: return
        if c < .36:
            H = 16 + int(d * 22); r = 3.4 + 2.4 * b
            g.fill((x - r * 2, y - 3, z - r * 2), (x + r * 2, y + H, z + r * 2), lambda X, Y, Z: np.hypot(X - x - (Y - y) * .06, Z - z) < r * (.72 + .20 * np.sin((Y - y) * .42 + a * 6) * .6 + .42 * np.clip(1 - (Y - y) / 6, 0, 1) + .36 * np.clip((Y - y) / H - .76, 0, 1) * 1.5) + .5 * np.sin(np.arctan2(Z - z, X - x) * 4 + a * 6), S + 'deserto_rocha')
        elif c < .60: t = a * 6.28; e = 9 + 4 * b; H = 15 + 9 * d; ya, yb = (L.em(round(x + q * math.cos(t) * e), round(z + q * math.sin(t) * e)) for q in (-1, 1)); viga(g, [(x - math.cos(t) * e, ya - 3, z - math.sin(t) * e), (x - math.cos(t) * e, y + H * 1.5, z - math.sin(t) * e), (x + math.cos(t) * e * .8, y + H * 1.35, z + math.sin(t) * e * .8), (x + math.cos(t) * e, yb - 3, z + math.sin(t) * e)], 4.6, 3.2, S + 'deserto_rocha', None, 14)
    grade(L, 58, 44, 1730, agulha, 20); faixas(L, S + 'deserto_rocha', OURO, 2, None, 3)
    return g.to_vox(), dict(tints=dict(grass=(150, 186, 80), foliage=(110, 160, 60), water=(70, 190, 200)))
VALE = (-840, -1290); SUNA = (-3304, 1704); OASIS = (40, 60)
