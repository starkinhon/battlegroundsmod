"""The wild land of three Dragon Ball biomes, in the manner of naruto.py and jujutsu.py. What the mod grows there today (SnowPine, IceCrystal, DragonPillar,
TropicalIsland, PalmTree and PirateShip features) gives the shapes: here each has more kinds, closed heads of leaves and a size of its own.

  norte   the Norte Gelado: pointed white mountains, a glacier with blue cracks, a frozen lake, pines bowed with snow, crystals of ice
  picos   the Picos do Dragão: the waste where the Saiyans fought: striped pillars and tables with grass and round trees on top, craters, a furrow
  sul     the Mar do Sul: palm islands, atolls, reefs of every colour, green stacks of rock and the pirates' ship"""
import math
import numpy as np
from ruido import Terra, onda, suave, h32, S
from geracao import crista
from grid import cap
from naruto import sorte, grade, queda, faixas, veios, copa, viga, pedra, limpa, agulhas, FC, FO, FE, PI, PE
from jujutsu import base, moita, _em
import mata

def antiga(L, chance, s, fn, margem=17):
    """fn(x, z, rng) as today's features are sown: chance times to each chunk."""
    for i in range(-L.R // 16, L.R // 16 + 1):
        for k in range(-L.R // 16, L.R // 16 + 1):
            q = np.random.default_rng([i + 999, k + 999, s]); n = chance(q)
            for _ in range(n):
                x, z = i * 16 + int(q.integers(16)), k * 16 + int(q.integers(16))
                if max(abs(x), abs(z)) <= L.R - margem: fn(x, z, q)

# ---- Norte Gelado -----------------------------------------------------------------------------------------------------------
def geleira(X, Z): n = onda(X, Z, 60, 2, 3101); return np.abs(onda(X + 22 * n, Z + 14 * n, 330, 2, 3102)), n
def r_norte(X, Z, D, F):
    w, n = geleira(X, Z); f = onda(X, Z, 15, 2, 3103); lago = onda(X, Z, 130, 2, 3104); c = np.clip(crista(X + 20 * n, Z, 250, 3, 27), 0, 1); fora = suave(.05, .16, w) * suave(.30, .16, lago)
    h = 10 + 5 * onda(X, Z, 90, 2, 29) + F * ((44 * suave(.40, .95, c) ** 1.4 + agulhas(X, Z, 118., 36, 60, 44, 88, 3110, .20, 6 * n + 3 * f, 2.2, 14., 1.)) * fora + 9 * suave(.12, .02, w) - 17 * suave(.26, .42, lago))
    d = 15.; q = .9 * n + .10 * f + .5 * onda(X, Z, 24, 2, 3111); e = h / d + q; k = np.floor(e); return np.where(h > 20, h + ((k + .25 * (e - k) + .75 * suave(.50, .95, e - k) - q) * d - h) * suave(20, 34, h) * .85, h)      # ledges that hold the snow, walls of bare rock between
GELO = [('packed_ice', 3), ('blue_ice', 1)]
ROCHA_N = ['stone', 'andesite', 'stone', 'tuff', 'stone', 'andesite', 'deepslate', 'stone', 'stone', 'cobbled_deepslate']

def pinheiro_nevado(L, x, z, H, q, y0, quebrado=False, lado=0.):
    """SnowPineFeature's spruce: tiers of drooping boughs, each with its load of snow. lado: how far the top leans."""
    g = L.g; p, t = sorte(x, z, 3120, 3121); p *= 6.28; t *= 6.28; ux, uz = math.cos(t) * lado, math.sin(t) * lado; topo = H * (.72 if quebrado else 1)
    viga(g, [(x + .5, y0 - 2, z + .5), (x + .5 + ux * topo / H, y0 + topo - 1, z + .5 + uz * topo / H)], .55 + H * .022, .5, 'spruce_log[axis=y]'); passo = 2.9 + H * .035; y1 = y0 + 2 + H * .10
    r = g.region((x - q * 1.2 - abs(ux), y1 - 2, z - q * 1.2 - abs(uz)), (x + q * 1.2 + abs(ux) + 1, y0 + H + 1, z + q * 1.2 + abs(uz) + 1))
    if r is None: return
    sl, ax = r; X, Y, Z = np.meshgrid(*ax, indexing='ij'); sub = g.a[sl]; m = np.zeros(X.shape, bool); u0 = (Y - y0) / H; dx, dz = X - x - .5 - ux * u0, Z - z - .5 - uz * u0; d = np.hypot(dx, dz); an = np.arctan2(dz, dx)
    y = y1; k = 0
    while y < y0 + H - 1:
        u = (y - y1) / (y0 + H - y1); e = (q * (1 - u) ** .85 + .7) * (1 + .13 * np.sin(an * 5 + p + k * 2.1) + .07 * np.sin(an * 9 - k)); cai = .32 * d * d / max(1, e.max()) ; v = Y - (y - cai); m |= (d < e) & (v > -.9) & (v < 1.5 + 1.3 * np.clip(1 - d / e, 0, 1)); y += passo * (1 - .35 * u); k += 1
    if quebrado: m &= Y < y0 + topo
    else: m |= (d < .8) & (Y > y0 + H - 3) & (Y < y0 + H + 1)
    livre = m & (sub == 0); acima = np.zeros(m.shape, bool); acima[:, :-1] = m[:, 1:]; neve = livre & ~acima & (h32(np.floor(X), np.floor(Z) * 31 + np.floor(Y), 3122) > .05); sub[livre] = np.where(d < q * .3, g.id(PE), g.id(PI))[livre]; sub[neve] = g.id('snow_block')

def lasca(g, b, d, comp, r, giro, gelo=('blue_ice', 'packed_ice', 'ice'), lim=16):
    """IceCrystalFeature's shard: six sides, blue heart, clear point."""
    d = np.array(d, float); u = np.array((-d[2], 0, d[0])); n = np.linalg.norm(u); u = u / n if n > 1e-4 else np.array((1., 0, 0)); v = np.cross(d, u); b = np.array(b, float); e = b + d * comp
    q = g.region(np.minimum(b, e) - r - 1, np.maximum(b, e) + r + 1)
    if q is None: return
    sl, ax = q; X, Y, Z = np.meshgrid(*ax, indexing='ij'); P = [X - b[0], Y - b[1], Z - b[2]]; al = sum(P[i] * d[i] for i in range(3)); C = [P[i] - d[i] * al for i in range(3)]; A, B = sum(C[i] * u[i] for i in range(3)), sum(C[i] * v[i] for i in range(3)); t = al / comp; th = np.arctan2(B, A) + giro
    R = r * np.where(t < .65, 1 - .25 * t, (1 - t) / .35 * .84) * math.cos(math.pi / 6) / np.cos(th % (math.pi / 3) - math.pi / 6); D = np.hypot(A, B); m = (al >= 0) & (al <= comp) & (D < R); sub = g.a[sl]; m &= (sub == 0) | (sub == g.id('snow_block')) | (Y < b[1] + 2.5); sub[m] = np.where(t > .84, g.id(gelo[2]), np.where(D < R * .55, g.id(gelo[0]), g.id(gelo[1])))[m]

def cristal(L, x, z, y, n, alto, grosso, a, inc=.3, seed=3130):
    g = L.g
    for i in range(n):
        p, q, r, s = sorte(x + i * 7, z, seed, seed + 1, seed + 2, seed + 3)
        if i == 0: t, an, c, R = p * .2, a, alto, grosso
        else: t, an, c, R = inc + p * .55, a + i * 6.283 / (n - 1) + (q - .5) * .8, alto * (.40 + .32 * r), grosso * (.42 + .28 * s)
        o = 0 if i == 0 else grosso * (.35 + .5 * r); d = (math.cos(an) * math.sin(t), math.cos(t), math.sin(an) * math.sin(t)); lasca(g, (x + .5 + math.cos(an) * o, y - 2, z + .5 + math.sin(an) * o), d, c + 2, R, s * 3.14)

def norte(raio=165, cheia=True):
    L = Terra(raio, 176, 16, 91); g = L.g; X, Z, n1, n2, n3 = base(L); C, E = X + 5400., Z + 700.; h = np.floor(np.clip(r_norte(C, E, 150., 1.), -9, 160)); w, _ = geleira(C, E); gel = (w < .062) & (h > 3)
    if cheia: fenda = gel & (np.abs(onda(X + 6 * n2, Z * .55, 30, 2, 3105)) < .035); h = np.where(fenda, np.maximum(h - 9, 1), h); fenda2 = gel & (np.abs(onda(X, Z + 5 * n2, 44, 2, 3106)) < .02); h = np.where(fenda2, np.maximum(h - 5, 1), h)
    dv = queda(h); roch = (dv > 2) & (h > 14) & ~((dv < 6) & (n1 + .5 * n2 > .02)); cascata = roch & (onda(X, Z, 26, 2, 3107) > .34) & (h < 80); lg = h < 0
    topo = L.ids('snow_block', (roch, 'stone'), (lg, 'gravel'))
    if cheia: topo = np.where(gel & (n2 > -.05), g.id('packed_ice'), topo); topo = np.where(gel & (np.abs(n3) < .05), g.id('blue_ice'), topo); topo = np.where(cascata, g.id('packed_ice'), topo)
    meio = L.ids('stone', (~roch, 'snow_block'))
    if cheia: meio = np.where(gel | cascata, np.where(n3 > .12, g.id('blue_ice'), g.id('packed_ice')), meio)
    L.poe(h, topo, meio); cheia and veios(L, 'stone', ROCHA_N, 9, .04)
    i, k = np.nonzero(lg); j = -1 - g.lo[1]                                              # the lake is shut by ice, the wind has swept part of it
    g.a[i, j, k] = (np.where(np.abs(onda(X, Z, 28, 3, 3108)) < .028, g.id('blue_ice'), np.where(n2 > .16, g.id('snow_block'), g.id('packed_ice'))) if cheia else np.full(X.shape, g.id('ice')))[i, k]
    if not cheia:
        def pinho(x, z, q):
            y = L.em(x, z)
            if y < 1 or not limpa(L, x, z, 1, True): return
            H = 9 + int(q.integers(9)); velho_pinho(L, x, y + 1, z, H, q)
        def gelo(x, z, q):
            y = L.em(x, z)
            if y < 1: return
            gr = q.integers(4) == 0; velho_cristal(L, x, y, z, bool(gr), q)
        antiga(L, lambda q: 1 if q.integers(3) == 0 else 0, 5, gelo); antiga(L, lambda q: int(q.choice([0, 0, 0, 1, 1, 3, 3, 6])), 6, pinho); return g.to_vox(), TN
    bosque = onda(X, Z, 84, 3, 3109)
    def grande(x, z, a, b, c, d):                                                       # the great crystals, one to a wide cell
        y = L.em(x, z)
        if y < -2 or y > 70 or not limpa(L, x, z, 3, True): return
        cristal(L, x, z, max(y, 0), 6 + int(b * 3), 17 + 9 * d, 2.7 + 1.1 * c, a * 6.28)
    grade(L, 46, 32, 3140, grande, 22)
    def planta(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if g.get(x, y + 1, z) is not None: return
        if lg[i, k]:
            if c < .05: cristal(L, x, z, 0, 4, 6 + 4 * d, 1.5, a * 6.28)
            return
        if gel[i, k]:
            if c < .14: cristal(L, x, z, y, 4 + int(b * 2), 7 + 6 * d, 1.5 + .7 * a, a * 6.28)
            elif c < .20: pedra(g, x, y, z, 1.6 + 2 * b, [('packed_ice', 3), ('snow_block', 2)], .9)
            return
        if dv[i, k] > 3 or y > 74: return
        m = .30 + .9 * bosque[i, k]
        if c < m: 
            H = (15 + int(d * 9)) if d < .82 else 27 + int(b * 8); H = H - 5 if y > 40 else H; pinheiro_nevado(L, x, z, H, 2.7 + H * .125, y, a > .92, 2.5 * max(0, b - .6) * 2)
        elif c < m + .10: H = 5 + int(d * 4); pinheiro_nevado(L, x, z, H, 2.4, y)
        elif c > .93: cristal(L, x, z, y, 3 + int(b * 3), 7 + 6 * d, 1.5 + .7 * a, a * 6.28)
        elif c > .89: s = 1.8 + 2.4 * b; pedra(g, x, y, z, s, [('stone', 2), ('andesite', 1), ('tuff', 1)], .9); capuz(L, x, y, z, s)
        elif c > .87 and limpa(L, x, z, 5): t = a * 6.28; e = 5 + 3 * b; viga(g, [(x - math.cos(t) * e, L.em(round(x - math.cos(t) * e), round(z - math.sin(t) * e)) + 1.4, z - math.sin(t) * e), (x + math.cos(t) * e, L.em(round(x + math.cos(t) * e), round(z + math.sin(t) * e)) + 1.4, z + math.sin(t) * e)], 1.2, .9, 'spruce_log[axis=%s]' % ('x' if abs(math.cos(t)) > .7 else 'z')); capuz(L, x, y, z, e, 1)
    grade(L, 8, 7, 3150, planta)
    def arco(x, z, a, b, c, d):                                                          # a bow of ice left standing on the glacier or the lake
        y = L.em(x, z); i, k = x + raio, z + raio
        if not (gel[i, k] or lg[i, k]) or c > .6: return
        t = a * 6.28; e = 9 + 4 * b; H = 13 + 7 * d; u, v = math.cos(t), math.sin(t); viga(g, [(x - u * e, y - 6, z - v * e), (x - u * e * .9, y + H * 1.35, z - v * e * .9), (x + u * e * .7, y + H * 1.5, z + v * e * .7), (x + u * e, y - 6, z + v * e)], 3.8, 2.8, GELO, None, 14)
    grade(L, 54, 36, 3160, arco, 20)
    return g.to_vox(), TN
TN = dict(tints=dict(grass=(128, 180, 151), foliage=(96, 161, 124), water=(61, 120, 214)))
def capuz(L, x, y, z, s, minimo=0):
    """Snow over what stands at x, z: the top faces of anything hard within s."""
    g = L.g; r = g.region((x - s * 1.3, y + 1 + minimo, z - s * 1.3), (x + s * 1.3 + 1, y + s + 4, z + s * 1.3 + 1))
    if r is None: return
    sub = g.a[r[0]]; so = np.isin(sub, [g.id(b) for b in ('stone', 'andesite', 'tuff', 'spruce_log[axis=x]', 'spruce_log[axis=z]')]); so[:, :-1] &= sub[:, 1:] == 0; sub[so & (np.random.default_rng(abs(x * 31 + z)).random(so.shape) > .12)] = g.id('snow_block')
def velho_pinho(L, x, y0, z, H, q):
    """SnowPineFeature, block for block in its manner."""
    g = L.g; larg = 2.4 + q.random() * 1.8 + H * .06; quebrado = q.integers(9) == 0; topo = H - 3 - int(q.integers(3)) if quebrado else H; g.box(x, y0, z, x, y0 + topo - 1, z, 'spruce_log[axis=y]'); ini = 2 + int(q.integers(2)); y = ini; F_ = 'spruce_leaves'
    def poe(a, b, c, n):
        if g.get(a, b, c) is None: g.set(a, b, c, n)
    while y <= H:
        r = larg * (1 - (y - ini) / max(1, H - ini)) ** .85 + .6; dr = .25 + q.random() * .35; n = math.ceil(r)
        for a in range(-n, n + 1):
            for c in range(-n, n + 1):
                d = math.hypot(a, c)
                if d > r * (.82 + .18 * float(h32(x + a, z + c + y * 37, 7))) or y > topo + 1: continue
                s = int(d * dr * d / max(1, r)); poe(x + a, y0 + y - s, z + c, F_)
                if s > 0: poe(x + a, y0 + y - s + 1, z + c, F_)
                if q.integers(5): poe(x + a, y0 + y - s + (2 if s > 0 else 1), z + c, 'snow[layers=%d]' % (1 + int(q.integers(2))))
        y += 2 + (q.integers(3) == 0)
def velho_cristal(L, x, y, z, gr, q):
    n = 3 + int(q.integers(7 if gr else 4)); gi = q.random() * 6.28
    for i in range(n):
        if i == 0: t, a, c, r, ox, oz = q.random() * .2, gi, (14 if gr else 7) + q.random() * (9 if gr else 6), (2.2 if gr else 1.4) + q.random() * .9, 0, 0
        else: t, a, c, r = .3 + q.random() * .6, gi + i * 6.283 / (n - 1) + (q.random() - .5) * .8, (6 if gr else 3.5) + q.random() * (9 if gr else 5), .8 + q.random() * (1.4 if gr else .8); ox, oz = math.cos(a) * (.5 + q.random() * 1.5), math.sin(a) * (.5 + q.random() * 1.5)
        lasca(L.g, (x + ox, y - 1, z + oz), (math.cos(a) * math.sin(t), math.cos(t), math.sin(a) * math.sin(t)), c + 2, r, q.random() * 3.14)

# ---- Picos do Dragão --------------------------------------------------------------------------------------------------------
def r_picos(X, Z, D, F):
    n = onda(X, Z, 30, 2, 3201); m = onda(X, Z, 230, 3, 31) + .03 * n; r = np.abs(onda(X + 16 * n, Z, 300, 2, 3202)); ch = 11 + 5 * onda(X, Z, 120, 2, 32) + 2 * n; alto = ch + F * (22 * suave(.10, .13, m) + 18 * suave(.23, .26, m) + 20 * suave(.36, .39, m)) * suave(.03, .10, r)
    return np.minimum(alto, 1.5 + (np.maximum(alto, 2) - 1.5) * suave(.026, .085, r) ** .8 - F * 4 * suave(.026, .012, r))
FAIXA = ['smooth_sandstone', 'smooth_sandstone', 'terracotta', 'sandstone', 'smooth_sandstone', 'orange_terracotta', 'yellow_terracotta', 'smooth_sandstone', 'packed_mud', 'terracotta', 'white_terracotta', 'smooth_sandstone', 'light_gray_terracotta', 'brown_terracotta', 'sandstone', 'orange_terracotta']
def redonda(L, x, z, H, q, y0, s=3210):
    """The round tree on the rocks of the anime: a trunk with a bend, heads like a cloud."""
    g = L.g; t = sorte(x, z, s)[0] * 6.28; P = (x + .5 + math.cos(t) * H * .14, y0 + H, z + .5 + math.sin(t) * H * .14); viga(g, [(x + .5, y0 - 1, z + .5), (x + .5 - math.cos(t) * H * .05, y0 + H * .5, z + .5 - math.sin(t) * H * .05), P], .6 + H * .035, .6, 'oak_log[axis=y]'); lob = [(P[0], P[1] + q * .42, P[2], q * .82)]
    for k in range(5): a = t + k * 1.257; e = q * (.66 + .16 * ((k * 2) % 3) / 2); lob.append((P[0] + math.cos(a) * e, P[1] + (.18 if k % 2 else -.10) * q, P[2] + math.sin(a) * e, q * (.52 + .10 * (k % 3))))
    copa(g, lob, (FC, FO, FE), 1.2)
def pilar(L, x, z, y0, H, r, a, b, tipo, arv=True):
    """DragonPillarFeature's rock: outline of three waves, bands across. tipo: 0 spire, 1 table, 2 mushroom, 3 broken."""
    g = L.g; f = [1 + int(a * 3), 3 + int(b * 3), 6 + int(a * 17) % 4]; am = [.10 + .06 * b, .06 + .04 * a, .035]; ph = [a * 6.28, b * 6.28, a * 40]; af = {0: .46, 1: .16, 2: .42, 3: .30}[tipo]; lx, lz = ((a - .5) * .10, (b - .5) * .10) if tipo in (0, 3) else (0, 0); ch = {0: 0 if a < .6 else .35, 1: .16, 2: .95, 3: 0}[tipo]; q = r * 1.9 + abs(lx * H) + 2; tab = np.array([g.id(n) for n in FAIXA], np.uint16)
    def corpo(X, Y, Z):
        u = np.clip((Y - y0) / H, 0, 1); dx, dz = X - x - .5 - lx * (Y - y0), Z - z - .5 - lz * (Y - y0); an = np.arctan2(dz, dx); R = r * (1 - af * np.sin(u * 1.57) + .30 * np.clip(1 - (Y - y0) / 5, 0, 1) ** 2 + ch * suave(.74, .92, u)) * (1 + sum(m * np.sin(an * k + p + Y * .03 * k) for m, k, p in zip(am, f, ph)) + .025 * np.sin(Y * 1.4)); m = np.hypot(dx, dz) < R
        if tipo == 3: m = m & (Y < y0 + H * (.80 + .20 * np.sin(an * 2 + a * 6)) + 2 * np.sin(X * .9 + Z * 1.3))
        return m
    def cor(X, Y, Z, ax): v = np.floor(Y) + np.round(onda(X, Z, 26, 2, 951) * 2.2) + int(a * 5) * 3; return tab[(np.broadcast_to(v, np.broadcast_shapes(X.shape, Y.shape, Z.shape)).astype(int) // 2) % len(tab)]
    g.fill((x - q, y0 - 6, z - q), (x + q + 1, y0 + H, z + q + 1), corpo, cor)
    if tipo == 3:                                                                        # its head lies beside it, in pieces
        t = a * 6.28; e = r * 1.5 + 5
        for i in range(3): c = (x + math.cos(t) * (e + i * r * .9), z + math.sin(t) * (e + i * r * .9)); pedra(g, c[0], L.em(round(c[0]), round(c[1])), c[1], r * (.62 - .14 * i), [('smooth_sandstone', 3), ('terracotta', 1), ('orange_terracotta', 1)], .9, 0)
        return
    X = int(x + lx * H); W = int(z + lz * H); t = y0 + H; rr = g.region((x - q, t - 1, z - q), (x + q + 1, t, z + q + 1))
    if rr is not None:                                                                   # grass on the head
        s = g.a[rr[0]]; m = s[:, 0] != 0; s[:, -1][m] = g.id('grass_block'); s[:, 0][m] = g.id('dirt') if s.shape[1] > 1 else s[:, 0][m]
    if arv: topo = t if g.get(X, t, W) is not None else t - 1; redonda(L, X, W, 4 + int(b * 5), 2.4 + min(r * (1 - af + ch), 7) * .34, topo)
    k = r * (1 - af + ch) * .62
    if arv and k > 3.6: redonda(L, round(X + math.cos(a * 9) * k), round(W + math.sin(a * 9) * k), 4, 2.4, t); moita(L, X - k * math.cos(a * 9), t, W - k * math.sin(a * 9), a, b, (FC, FO, FE))
def velho_pilar(L, x, z, q):
    """DragonPillarFeature as it is."""
    g = L.g; y0 = L.em(x, z)
    if y0 < 1: return
    mesa = q.integers(4) == 0; ba = 5.5 + q.random() * 2 if mesa else 2.6 + q.random() * 3; H = 14 + int(q.integers(14)) if mesa else 22 + int(q.integers(34)); af = .1 + q.random() * .15 if mesa else .35 + q.random() * .35; lx, lz = ((q.random() - .5) * (0 if mesa else .12) for _ in range(2)); cp = 1 + q.random() * .9 if mesa or q.integers(3) == 0 else 0; fr = (1 + int(q.integers(3)), 3 + int(q.integers(3)), 6 + int(q.integers(4))); am = (.35 + q.random() * .4, .18 + q.random() * .25, .08 + q.random() * .12); ph, ri = q.random(3) * 6.3, q.random(3) * (.3, .5, .8)
    B = [g.id(n) for n in ('terracotta', 'orange_terracotta', 'yellow_terracotta', 'white_terracotta', 'brown_terracotta', 'red_terracotta', 'light_gray_terracotta', 'smooth_sandstone')]; tab = np.array([B[i] for i in q.integers(8, size=5 + int(q.integers(4)))], np.uint16); of, sk = int(q.integers(64)), q.random() * .6
    def f(X, Y, Z): t = np.clip((Y - y0) / H, 0, 1); R = ba * (1 - af * t) + np.where((cp > 0) & (t > .82), cp * np.sin((t - .82) / .18 * 1.57), 0); dx, dz = X - x - .5 - lx * (Y - y0), Z - z - .5 - lz * (Y - y0); an = np.arctan2(dz, dx); return (np.hypot(dx, dz) < R + sum(am[i] * np.sin(an * fr[i] + ph[i] + Y * ri[i] * .15) for i in range(3))) & (np.abs(X - x) < 10) & (np.abs(Z - z) < 10)
    g.fill((x - 10, y0 - 3, z - 10), (x + 10, y0 + H, z + 10), f, lambda X, Y, Z, ax: tab[np.floor((Y + of + (X - x) * sk) / 3).astype(int) % len(tab)] * np.ones(np.broadcast_shapes(X.shape, Y.shape, Z.shape), np.uint16)); r = g.region((x - 10, y0 + H, z - 10), (x + 10, y0 + H, z + 10)); s = g.a[r[0]]; s[s != 0] = g.id('grass_block')
    if q.integers(2 if mesa else 4) == 0: a, c = round(x + lx * H), round(z + lz * H); T = 2 + int(q.integers(3)); g.box(a, y0 + H + 1, c, a, y0 + H + T, c, 'oak_log[axis=y]'); e = 1.6 + q.random(); g.fill((a - 3, y0 + H + T, c - 3), (a + 4, y0 + H + T + 4, c + 4), lambda X, Y, Z: (X - a - .5) ** 2 + (Y - y0 - H - T - 1.5) ** 2 * 1.6 + (Z - c - .5) ** 2 < (e + .4) ** 2, 'oak_leaves', 'air')

def picos(raio=165, cheia=True):
    from paozu import copa as copa_velha
    L = Terra(raio, 160, 14, 92); g = L.g; X, Z, n1, n2, n3 = base(L); C, E = X + 1300., Z + 5200.; h = r_picos(C, E, 150., 1.); marca = np.full(X.shape, 9.)
    if cheia:
        crat = []                                                                           # the fight: craters, and the furrow a blast ploughed
        for i in range(-3, 4):
            for k in range(-3, 4):
                a, b, c, d = sorte(i, k, 3220, 3221, 3222, 3223); x, z = i * 66 + a * 40, k * 66 + b * 40; r = 9 + 11 * d
                if c < .42 and max(abs(x), abs(z)) < raio - 24 and 7 < h[int(x) + raio, int(z) + raio] < 60: crat.append((x, z, r))
        for x, z, r in crat: q = np.hypot(X - x, Z - z) / r * (1 + .10 * np.sin(np.arctan2(Z - z, X - x) * 7 + x)); y = h[int(x) + raio, int(z) + raio]; perto = np.abs(h - y) < 9; h = np.where((q < 1.55) & perto, np.where(q < 1, y + 2.6 - (r * .42 + 2.6) * (1 - q * q), h + (2.6 + y - h) * (1 - suave(1, 1.55, q))), h); marca = np.minimum(marca, np.where(perto, q, 9))
        t = .62; u, v = math.cos(t), math.sin(t); al, la = X * u + Z * v, -X * v + Z * u + 22 + 2.5 * n3; W = 5.5 + 3.5 * suave(-90, 70, al); q = np.abs(la) / W; q = np.where((al > -96) & (al < 78), q, 9.); h = np.where((q < 1.6) & (h > 5), np.where(q < 1, h - 6.5 * (1 - q * q), h + 1.8 * (1 - suave(1, 1.6, q))), h); marca = np.minimum(marca, q)
    h = np.floor(np.clip(h, -5, 110)); dv = queda(h); roch = dv > 1; trigo = onda(X, Z, 58, 2, 3203)
    topo = L.ids('grass_block', (n2 > .34, 'packed_mud'), (cheia & (np.abs(trigo) < .05), 'smooth_sandstone'), (cheia & (trigo > .30) & (n3 > 0), 'coarse_dirt'), (marca < 1.7 + .5 * n3, 'coarse_dirt'), (marca < 1.25, 'packed_mud'), (marca < .8, 'brown_terracotta'), (roch, 'smooth_sandstone'), (h < 1, 'sand')); L.poe(h, topo, L.ids('smooth_sandstone', (dv < 1, 'dirt')))
    faixas(L, 'smooth_sandstone', FAIXA if cheia else ['sandstone', 'smooth_sandstone', 'smooth_sandstone', 'packed_mud', 'sandstone', 'granite', 'smooth_sandstone'], 2); s = (topo == g.id('grass_block')) & (h > 0); L.planta(s, .13, 'short_grass', 41); L.planta(s & (n3 > .3), .06, 'poppy', 42); L.planta(s & (n2 > .22), .05, 'dandelion', 43); L.planta(s & (n2 < -.22), .05, 'oxeye_daisy', 44)
    if not cheia:
        antiga(L, lambda q: int(q.integers(2) == 0), 7, lambda x, z, q: velho_pilar(L, x, z, q))
        def velha(x, z, a, b, c, d):
            i, k = x + raio, z + raio; y = int(h[i, k])
            if y < 1 or dv[i, k] > 2 or g.get(x, y + 1, z) not in (None, 'short_grass') or topo[i, k] != g.id('grass_block'): return
            m = float(onda(np.array([[x]]), np.array([[z]]), 60, 3, 901)[0, 0])
            if c < (.05 + .75 * max(0, m)) * .55: copa_velha(L, x, z, 6 + int(a * 5), 3.6 + 2 * b)
            elif c > .9: pedra(g, x, y, z, 1.4 + 2.2 * b, [('smooth_sandstone', 3), ('packed_mud', 2), ('sandstone', 2)])
            elif c > .84: moita(L, x, y, z, a, b, (FO, FO, FO))
        grade(L, 9, 7, 71, velha); return g.to_vox(), TP
    livre = lambda x, z, r: marca[x + raio - r:x + raio + r + 1, z + raio - r:z + raio + r + 1].min() > 1.5
    feitos = []
    def torre(x, z, a, b, c, d):
        y = min(L.em(x + i, z + k) for i in (-4, 0, 4) for k in (-4, 0, 4))
        if y < 2 or L.em(x, z) - y > 9 or c > .80 or not livre(x, z, 6): return
        tipo = 0 if c < .42 else 1 if c < .54 else 2 if c < .68 else 3; H, r = [(34 + 42 * d, 4.2 + 2.8 * b), (17 + 16 * d, 7 + 2.4 * b), (22 + 20 * d, 4.6 + 1.8 * b), (13 + 12 * d, 5 + 2.4 * b)][tipo]; pilar(L, x, z, y, round(H), r, a, b, tipo); feitos.append((x, z, y, H, r, tipo))
    grade(L, 27, 21, 3230, torre, 18)
    for n, p in enumerate(feitos):                                                       # two close spires sometimes hold a bridge of rock
        for q in feitos[n + 1:]:
            e = math.hypot(p[0] - q[0], p[1] - q[1])
            if e < 30 and p[5] != 3 != q[5] and abs(p[2] - q[2]) < 10:
                y = min(p[2] + p[3], q[2] + q[3]) * .72; viga(g, [(p[0], y, p[1]), ((p[0] + q[0]) / 2, y + 5, (p[1] + q[1]) / 2), (q[0], y, q[1])], 2.9, 2.9, [('smooth_sandstone', 3), ('terracotta', 1), ('orange_terracotta', 1)])
    def planta(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 1 or dv[i, k] > 2 or g.get(x, y + 1, z) not in (None, 'short_grass'): return
        if marca[i, k] < 1.5:
            if c < .22: pedra(g, x, y, z, 1.2 + 1.8 * b, [('smooth_sandstone', 2), ('packed_mud', 1), ('terracotta', 1)])
            return
        m = .10 + .85 * max(0, float(n1[i, k]) - .4 * float(n2[i, k]))
        if c < m: redonda(L, x, z, 6 + int(d * 6), 3.6 + 2 * b, y)
        elif c > .92: pedra(g, x, y, z, 1.6 + 2.8 * b, [('smooth_sandstone', 3), ('terracotta', 1), ('sandstone', 2)], 1.1)
        elif c > .85: moita(L, x, y, z, a, b, (FC, FO, FE))
    grade(L, 9, 8, 3240, planta)
    return g.to_vox(), TP
TP = dict(tints=dict(grass=(140, 214, 78), foliage=(88, 178, 58), water=(80, 214, 226)))

# ---- Mar do Sul -------------------------------------------------------------------------------------------------------------
def ilhotas(X, Z, F=1.):
    """One island to a cell of 108: bars, palm islands with a green heart, atolls with a lagoon."""
    n = onda(X, Z, 34, 3, 3301); i0, k0 = np.floor(X / 108.), np.floor(Z / 108.); out = np.full(X.shape, -99.)
    for a in (-1, 0, 1):
        for b in (-1, 0, 1):
            i, k = i0 + a, k0 + b; c, p, q, w, v = (h32(i, k, 3310 + j) for j in range(5)); u, y = X - (i + .5 + (p - .5) * .5) * 108, Z - (k + .5 + (q - .5) * .5) * 108; an = np.arctan2(y, u); r = np.where(c < .34, 30 + 12 * v, 17 + 21 * v); e = np.hypot(u, y * (1 + .3 * (w - .5))) / r * (1 + .10 * np.sin(an * 3 + w * 6) + .05 * np.sin(an * 5 + v * 9)) + .16 * n; e = np.maximum(e, 0)
            barra = 3.4 - 5.2 * e ** 1.7; morro = barra + np.where(v > .4, (7 + 9 * w) * suave(.58, .12, e), 1.6 * suave(.7, .3, e)); fecha = np.cos(an - w * 6.28) > .93; anel = 3.6 - 15 * np.abs(e - .80) ** 1.35 * np.where(e < .8, 1.3, 1.) - 6 * fecha * suave(.35, .1, np.abs(e - .8)); anel = np.where(e < .8, np.maximum(anel, -3.4 - 1.5 * n), anel); out = np.maximum(out, np.where(c < .34, anel, np.where(c < .88, morro, -99)) - np.where(e > 1, 3.5 * (e - 1) ** 1.2 * 2, 0))
    return out
def ilhinhas(X, Z):
    """The islet of one or two palms, one to a cell of 46."""
    i, k = np.floor(X / 46.), np.floor(Z / 46.); c, p, q, w = (h32(i, k, 3350 + j) for j in range(4)); r = 6 + 5.5 * w; u, y = X - (i + .5 + (p - .5) * .4) * 46, Z - (k + .5 + (q - .5) * .4) * 46; an = np.arctan2(y, u); e = np.hypot(u, y) / (r * (1 + .15 * np.sin(an * 3 + w * 9) + .08 * np.sin(an * 5 + c * 9))); return np.where(c < .62, 2.9 - 3.4 * e ** 1.6 + 1.8 * suave(.5, .1, e) * (w > .5), -99)
def r_sul(X, Z, D, F): fundo = -(9 + 15 * F) + 5 * onda(X, Z, 90, 3, 67) + 1.5 * onda(X, Z, 20, 2, 3302); return np.maximum(fundo + F * 13 * suave(.12, .42, onda(X, Z, 120, 2, 3303)), np.maximum(ilhotas(X, Z), ilhinhas(X, Z)) * F - (1 - F) * 20)
CORAL = [('tube_coral_block', 'blue'), ('brain_coral_block', 'pink'), ('bubble_coral_block', 'purple'), ('fire_coral_block', 'red'), ('horn_coral_block', 'yellow')]
def recife(L, x, z, a, b, y):
    """A head of coral: a mound, branches, a table; never out of the water."""
    g = L.g; c1, c2 = CORAL[int(a * 5) % 5][0], CORAL[int(b * 5 + a * 11) % 5][0]; ag = g.id('water[level=0]')
    def molhado(lo, hi, f, m):
        r = g.region(lo, np.minimum(hi, (999, -2, 999)))
        if r is None: return
        sub = g.a[r[0]]; X, Y, Z = np.meshgrid(*r[1], indexing='ij'); q = f(X, Y, Z) & (sub == ag); sub[q] = g.id(m)
    s = 1.8 + 2.2 * b; molhado((x - s - 1, y, z - s - 1), (x + s + 1, y + s + 1, z + s + 1), lambda X, Y, Z: (X - x) ** 2 + ((Y - y) * 1.3) ** 2 + (Z - z) ** 2 < s * s * (1 + .3 * np.sin(X * 1.9 + Z * 1.3)), c1)
    for k in range(4): t = a * 6 + k * 1.6; u, w = x + math.cos(t) * (s + 1.4), z + math.sin(t) * (s + 1.4); H = 2 + (k * 3 + int(b * 9)) % 4; molhado((u - 1, y - 1, w - 1), (u + 1, y + H, w + 1), lambda X, Y, Z: (np.hypot(X - u, Z - w) < .8) & (Y < y + H), c2); molhado((u - 2, y + H - 1, w - 2), (u + 2, y + H, w + 2), lambda X, Y, Z: (np.hypot(X - u, Z - w) < 1.6) & (Y > y + H - 1.5), c2)
def palmeira(L, x, z, y, H, a, incl):
    from kame import palma; palma(_em(L, y), x, z, H, a, incl)
def velha_palma(L, x, z, y, q):
    """PalmTree as it is: a thin bent trunk and arched fronds."""
    g = L.g; H = 6 + int(q.integers(5)); le, be = q.random() * 6.28, 1.2 + q.random() * 2.6; lx = lz = 0; T = 'jungle_log[axis=y]'; V = 'jungle_leaves'
    for j in range(H): t = j / H; a, b = round(math.cos(le) * be * t * t), round(math.sin(le) * be * t * t); (a != lx or b != lz) and g.set(x + a, y + j - 1, z + (lz if a != lx and b != lz else b), T); g.set(x + a, y + j, z + b, T); lx, lz = a, b
    f, gi = 6 + int(q.integers(3)), q.random() * 6.28; topo = y + H - 1; g.set(x + lx, topo + 1, z + lz, V)
    for i in range(f):
        a = gi + i * 6.283 / f + (q.random() - .5) * .5; c, su, de = 3.2 + q.random() * 2.3, .55 + q.random() * .35, .16 + q.random() * .1
        for s in np.arange(.6, c, .35):
            p = (x + lx + round(math.cos(a) * s), topo + 1 + round(su * s - de * s * s), z + lz + round(math.sin(a) * s))
            if g.get(*p) is None: g.set(*p, V)
        if g.get(p[0], p[1] - 1, p[2]) is None: g.set(p[0], p[1] - 1, p[2], V)
def navio(L, cx, cz, giro, half, beam, mastros, q):
    """PirateShipFeature's ship; half, beam and the masts give the size."""
    g = L.g; bx, bz = [(1, 0), (0, 1), (-1, 0), (0, -1)][giro]; sx, sz = -bz, bx; deck, keel = (1, -4) if half < 11 else (2, -5); ei = 'x' if bx else 'z'; HU, TR, FL = 'dark_oak_planks', 'stripped_dark_oak_log[axis=%s]' % ei, 'spruce_planks'; ce = 'dark_oak_fence[%s]' % ('east=true,west=true' if bx else 'north=true,south=true'); ve = 'spruce_fence[%s]' % ('north=true,south=true' if bx else 'east=true,west=true')
    def put(u, y, v, b): g.set(cx + bx * u + sx * v, y, cz + bz * u + sz * v, b)
    def ar(u, y, v): p = np.array((cx + bx * u + sx * v, y, cz + bz * u + sz * v)) - g.lo; g.a[tuple(p)] = 0
    def larg(u, y): k = u / (half + 1); pl = 1 - k ** 1.7 if k > 0 else 1 - (-k) ** 4; return beam * max(0, pl) * (.45 + .55 * min(1, (y - keel) / (deck - keel)))
    R = lambda v: int(math.floor(v + .5)); popa = -half; cast = -half + (4 if half < 11 else 5)
    for u in range(-half, half + 2):
        for y in range(keel, deck + 1):
            w = larg(u, y); wi = R(w)
            if w < .4 and not (y == deck and u <= half): continue
            for v in range(-wi, wi + 1):
                if y == deck: put(u, y, v, TR if abs(v) == wi else FL)
                elif abs(v) == wi or y == keel or u in (popa, half + 1) or (abs(v) >= R(larg(u, y - 1)) and y > keel): put(u, y, v, HU)
                else: ar(u, y, v)
        wi = R(larg(u, deck))
        if u > cast and wi > 0: put(u, deck + 1, wi, ce); put(u, deck + 1, -wi, ce)
    for u in range(popa, cast + 1):
        wi = R(larg(u, deck))
        for v in range(-wi, wi + 1):
            pa = abs(v) == wi or u in (popa, cast)
            for y in range(deck + 1, deck + 4):
                if pa and not (u == cast and v == 0 and y < deck + 3): put(u, y, v, 'glass' if y == deck + 2 and (abs(v) == wi and u % 2 == 0 or u == popa and v % 2 == 0) else HU)
            put(u, deck + 4, v, TR if abs(v) == wi else FL)
            if abs(v) == wi or u == popa: put(u, deck + 5, v, ce)
    put(cast + 2, deck + 1, int(beam) - 1, 'barrel[facing=up,open=false]'); put(cast + 2, deck + 2, int(beam) - 1, 'barrel[facing=up,open=false]'); put(popa + 1, deck + 3, 1, 'lantern[hanging=true]')
    for u in range(half - 1, half + 5): put(u, deck + 1, 0, TR)
    for u, H in mastros:
        T = 'dark_oak_log[axis=y]'; [put(u, y, 0, T) for y in range(deck - 2, deck + H + 1)]; sw = 1.2 + q.random() * .8 if half < 11 else 2.2; velas = [(deck + 3, deck + 6, R(beam) + 1), (deck + 8, deck + H - 2, R(beam))] if half < 11 else [(deck + 3, deck + 8, R(beam) + 3), (deck + 10, deck + H - 6, R(beam) + 2), (deck + H - 4, deck + H - 2, R(beam))]
        for a, b, w in velas:
            if b < a: continue
            put(u, b + 1, 0, T)
            for v in range(-w, w + 1):
                v and put(u, b + 1, v, ve)
                for y in range(a, b + 1):
                    e = R(sw * (1 - (v / (w + .5)) ** 2) * math.sin(math.pi * (y - a + .5) / (b - a + 1)))
                    if e > 0 or v: put(u + e, y, v, 'white_wool')
        for y in (deck + H - 1, deck + H): put(u - 1, y, 0, 'black_wool'); put(u - 2, y, 0, 'black_wool')
        put(u - 1, deck + H - 1, 0, 'bone_block[axis=y]')
def fundeio(L, r=13):
    """The deep place nearest the middle where a ship fits."""
    R = L.R; return min(((abs(math.hypot(x, z) - 70), x, z) for x in range(-R + 24, R - 23, 5) for z in range(-R + 24, R - 23, 5) if L.h[x + R - r:x + R + r + 1, z + R - r:z + R + r + 1].max() < -6))[1:]
def sul(raio=165, cheia=True):
    L = Terra(raio, 62, 32, 93); g = L.g; X, Z, n1, n2, n3 = base(L); C, E = X + 3000., Z + 8300.; h = np.floor(r_sul(C, E, 150., 1.)); dv = queda(h); verde = h > 3
    if not cheia: verde = h > 90
    topo = L.ids('sand', (verde, 'grass_block'), (verde & (n2 > .22), 'moss_block'), (cheia & (h < -10) & (n2 > .15), 'gravel'), (cheia & (h < -4) & (n3 > .42), 'smooth_sandstone')); L.poe(h, topo, L.ids('sandstone', (dv < 3, 'sand')))
    if not cheia:
        def ilhinha(x, z, q):
            y = L.em(x, z)
            if not 2 <= -y <= 34: return
            r = 5 + q.random() * 6; p = q.random(2) * 6.3; pico = 2 + q.random() * 4 if r > 8 else q.random() * 1.6; an = np.arctan2(Z - z, X - x); t = 1 - np.hypot(X - x, Z - z) / (r * (1 + .14 * np.sin(3 * an + p[0]) + .08 * np.sin(5 * an + p[1]))); alt = np.where(t >= 0, np.floor(pico * np.minimum(1, np.maximum(t, 0) * 1.4) ** 1.3), -1 - np.round((-1 - L.h) * (np.maximum(-t, 0) / .7) ** .75)); m = (t > -.7) & (alt > L.h)
            for i, k in zip(*np.nonzero(m)): a = int(alt[i, k]); g.a[i, int(L.h[i, k]) - g.lo[1]:a - g.lo[1] + 1, k] = g.id('sand'); a >= 2 and t[i, k] > .3 and g.a.__setitem__((i, a - g.lo[1], k), g.id('grass_block')); L.h[i, k] = a
            n = 1 + int(q.integers(2)) + int(r / 3.5)
            for _ in range(40):
                a, b = x + int(q.integers(17)) - 8, z + int(q.integers(17)) - 8
                if n and L.em(a, b) >= 0: velha_palma(L, a, b, L.em(a, b) + 1, q); n -= 1
        antiga(L, lambda q: int(q.integers(5) == 0), 9, ilhinha); antiga(L, lambda q: int(q.choice([0, 0, 0, 0, 1, 1, 1, 2])), 10, lambda x, z, q: 0 <= L.em(x, z) and g.get(x, L.em(x, z) + 1, z) is None and velha_palma(L, x, z, L.em(x, z) + 1, q)); x, z = fundeio(L); navio(L, x, z, 1, 9, 3.6, [(4, 12), (-3, 10)], np.random.default_rng(3)); return g.to_vox(), TS
    CO = (S + 'folha_de_coqueiro_clara', S + 'folha_de_coqueiro', S + 'folha_de_coqueiro'); L.planta(verde, .26, 'short_grass', 41); L.planta(verde & (n2 > 0), .16, 'fern', 42); L.planta(verde & (n3 < -.2), .09, 'orange_tulip', 43); L.planta(verde & (n3 > .3), .09, 'pink_tulip', 44); L.planta((h < -2) & (h > -12) & (n2 > 0), .25, 'seagrass', 45); sx, sz = fundeio(L, 17); longe = np.hypot(X - sx, Z - sz) > 34
    PED = [('stone', 3), ('andesite', 2), ('mossy_cobblestone', 1), ('calcite', 1)]
    def rocha(x, z, a, b, c, d):                                                         # green heads of rock standing in the shallows, as round Kame's island
        y = L.em(x, z)
        if not -20 < y < 3 or not longe[x + raio, z + raio] or c > .34: return
        r = 5 + 4 * b; H = round(15 + 18 * d); g.fill((x - r * 1.7, y - 3, z - r * 1.7), (x + r * 1.7, H, z + r * 1.7), lambda X, Y, Z: np.hypot(X - x, Z - z) < r * (1 + .15 * np.sin(np.arctan2(Z - z, X - x) * 3 + a * 6 + Y * .09) + .06 * np.sin(np.arctan2(Z - z, X - x) * 7 + Y * .4) - .26 * np.exp(-((Y - 2) / 3.) ** 2) + .12 * np.sin(Y * .33 + b * 6)) * np.sqrt(np.clip(1 - np.clip((Y - H * .72) / (H * .34), 0, 1) ** 2, 0, 1)), lambda X, Y, Z, ax: np.where((np.floor(np.arctan2(Z - z, X - x) * 7) + np.floor(Y / 6)) % 4 < 1, g.id('andesite'), np.where(np.sin(Y * .8 + X * .5) > .82, g.id('mossy_cobblestone'), g.id('stone'))))
        s = g.a[g.region((x - r * 1.7, 5, z - r * 1.7), (x + r * 1.7, H + 1, z + r * 1.7))[0]]; m = s != 0; ac = np.zeros(m.shape, bool); ac[:, :-1] = m[:, 1:]; s[m & ~ac] = g.id('moss_block')
        t = max((j for j in range(H + 1) if g.get(x, j, z)), default=0); palmeira(L, x, z, t, 8 + int(d * 4), a * 6.28, 3.5); copa(g, [(x - 2, t + 1.4, z + 2, 2.3), (x + 2, t + 1, z - 2, 1.8), (x + 3, t, z + 2, 1.7)], (FC, FO, FE))
    grade(L, 50, 34, 3320, rocha, 20)
    def arco(x, z, a, b, c, d):
        if not -18 < L.em(x, z) < -3 or not longe[x + raio, z + raio] or c > .5: return
        t = a * 6.28; e = 11 + 3 * b; H = 13 + 7 * d; u, w = math.cos(t), math.sin(t); viga(g, [(x - u * e, -20, z - w * e), (x - u * e * .9, H * 1.5, z - w * e * .9), (x + u * e * .7, H * 1.6, z + w * e * .7), (x + u * e, -20, z + w * e)], 4.6, 3.2, PED, None, 14); s = g.a[g.region((x - 16, 4, z - 16), (x + 16, H * 2, z + 16))[0]]; m = np.isin(s, [g.id(p[0]) for p in PED]); ac = np.zeros(m.shape, bool); ac[:, :-1] = s[:, 1:] != 0; s[m & ~ac] = g.id('moss_block')
    grade(L, 84, 56, 3330, arco, 20)
    def planta(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 0:
            if -14 < y < -3 and c < .20 + .8 * max(0, float(n1[i, k])) and longe[i, k]: recife(L, x, z, a, b, y)
            return
        if dv[i, k] > 3 or g.get(x, y + 1, z) not in (None, 'short_grass', 'fern', 'orange_tulip', 'pink_tulip'): return
        if verde[i, k]:
            if c < .40: palmeira(L, x, z, y, 10 + int(d * 6), a * 6.28, 2 + 4 * b)
            elif c < .62: moita(L, x, y, z, a, b, CO if d < .5 else (FC, FO, FE))
            elif c < .70: pedra(g, x, y, z, 1.6 + 2 * b, PED)
        elif y > 0:
            if c < .62: palmeira(L, x, z, y, 8 + int(d * 5), a * 6.28, 4 + 3 * b)
            elif c < .67: pedra(g, x, y, z, 1.2 + 1.5 * b, [('sandstone', 2), ('smooth_sandstone', 1)])
    grade(L, 9, 8, 3340, planta); navio(L, sx, sz, 1, 14, 5.2, [(8, 18), (0, 21), (-7, 16)], np.random.default_rng(3))
    return g.to_vox(), TS
TS = dict(tints=dict(grass=(150, 216, 92), foliage=(90, 190, 70), water=(40, 214, 240)))
for _k in ('norte', 'picos', 'sul'): globals()[_k + '_antes'] = (lambda f: lambda: f(cheia=False))(globals()[_k])
