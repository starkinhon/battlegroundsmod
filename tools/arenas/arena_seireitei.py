"""The two souls of Bleach in the very place of their fight (Stark 2026-12-31, by the rule of arena_lugares: the real place, only
larger, one flat level of fight, 41 solid blocks over bedrock, things to break far from each other, the scenery outside the wall).

  colina   Byakuya  Sokyoku Hill after the execution failed: the bare ochre mesa with its overhanging tip, the scaffold with the
                    beam Ichigo broke, the pieces of the halberd, the Senzaikyu and the Seireitei far below (episodes 54 to 59)
  geada    Rukia    the Quincy city that swallowed the Seireitei, frozen by her Bankai: gothic fronts under ice, the white column
                    and its disc (chapters 569 and 570, episode 385)"""
import math
import numpy as np
from grid import fbm, cap
from arena_lugares import Land, spots, end, R, FLAT, EXT

S = 'soulsbattlegrounds:'
STEP = lambda t: np.clip(t, 0, 1) ** 2 * (3 - 2 * np.clip(t, 0, 1))
floor = lambda q, *like: np.floor(np.broadcast_to(q, np.broadcast_shapes(*[t.shape for t in like]))).astype(int)

# ---- Byakuya ----------------------------------------------------------------------------------------------------------
LOW = -62                                                                                    # the streets of the Seireitei

def colina():
    L = Land(9410, 96, 74); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a
    n1, n2, n3 = L.n(46, 3, 1), L.n(17, 3, 2), L.n(5, 2, 3)
    SS, SM, RC, SD = 'sandstone', 'smooth_sandstone', S + 'deserto_rocha_clara', S + 'pedra_do_pico_clara'
    wood = (r > 124) & (r < 172) & (X > -40 + n1 * 30) & (Z > 10 + n1 * 40)
    ring = np.minimum.reduce([np.abs(r - q) for q in (150, 178, 203)]) < 1.6
    top = L.ids((n2 > .1, 'polished_andesite'), ((n2 + n3 * .5) > .55, 'grass_block'), (wood | (r < 140), 'grass_block'), base='smooth_stone')
    L.lay(np.where(r < 121, 0, LOW), top, [(SM, 1), (SS, 4), (RC, 3), (SS, 4), ('packed_mud', 3), (SS, 5), (SD, 6), ('dripstone_block', 6), ('stone', 9)], 209)
    # the mesa, slice by slice: furrowed walls, a wide foot, and to the north the tip that hangs over nothing
    north = np.exp(-((np.mod(a + math.pi / 2 + math.pi, 2 * math.pi) - math.pi) / .40) ** 2); south = np.exp(-((np.mod(a - math.pi / 2 + math.pi, 2 * math.pi) - math.pi) / .62) ** 2)
    arc = lambda k, seed: fbm(np.linspace(0, 2 * math.pi * k, 4096), np.array([0.]), np.arange(-70, 2) * .030, 1., 2, seed)[:, 0, :]
    A1, A2 = arc(18, 9411), arc(52, 9412); ia = ((a + math.pi) / (2 * math.pi) * 4095).astype(int)
    pal = [g.id(b) for b in (SM, SS, RC, SD, 'dripstone_block', S + 'pedra_do_pico_escura')]
    for y in range(LOW - 6, 1):
        u = min(1, -y / -LOW); k = y + 69; f, q = A1[:, k][ia], A2[:, k][ia]
        E = 126 + n1 * 5 + north * 47 * max(0, 1 - u * 1.25) ** 1.7 + south * 40 + u ** 3 * 9 - np.abs(f) * 7 * min(1, .35 + u * 2) + q * 2.2
        m = (r < E) & (r >= FLAT + 1); dark = np.abs(f) * 1.0 + q * .35 + n3 * .10; v = np.select([dark > .80, dark > .62, dark > .48, dark > .32, dark > .10], [pal[5], pal[4], pal[3], pal[2], pal[1]], pal[0])
        v = np.where((v == pal[2]) & (n3 + .3 * math.sin(y * .7) > .05), g.id('stripped_birch_wood' if y % 2 else SS), v)
        g.a[:, y - g.lo[1], :][m] = v[m]
    # the bare top: pale earth, worn, with the darker veins of the anime's ground
    crack = (np.abs(L.n(23, 3, 4)) < .016) & (r > 12); up = g.a[:, 0 - g.lo[1], :]; on = up > 0
    face = L.ids((n2 + n3 * .4 > .06, SM), (n2 * .6 + n3 > .72, 'stripped_birch_wood'), (n1 * .5 + n3 < -.80, RC), (crack & (n2 > -.1), SD), (crack & (n2 > -.1) & (n3 > .5), RC), base='sandstone')
    up[on] = face[on]; L.h = np.where(on, 0, LOW)
    clear = lambda x, z, q: math.hypot(x, z) + q < R - 6
    def slab(x, z, w, t, H, way, tilt, y0=0):
        """A wedge of the hill's crust pushed up by the fight: a thick plate standing askew, the broken edge up."""
        c, s = math.cos(way), math.sin(way); ph = rng.uniform(0, 6)
        def f(X, Y, Z):
            p, d = (X - x) * c + (Z - z) * s, -(X - x) * s + (Z - z) * c; d = d - (Y - y0) * tilt; lim = H * (1 - .34 * (p / w + .5) - .10 * np.sin(p * .9 + ph) - .05 * np.sin(p * 2.3)); return (np.abs(p) < w / 2 * (1 - .22 * np.clip((Y - y0) / H, 0, 1))) & (np.abs(d) < t / 2) & (Y - y0 < lim)
        def m(X, Y, Z, ax):
            p = (X - x) * c + (Z - z) * s; w2 = fbm(ax[0], ax[1] * .3, ax[2], 5, 2, 9414); return np.where(w2 + .2 * np.sin(p * 1.7) > .50, g.id(SD), np.where(w2 > .18, g.id(RC), np.where(w2 > -.28, g.id(SS), g.id(SM))))
        q = w / 2 + H * abs(tilt) + t; g.fill((x - q, y0 - 3, z - q), (x + q, y0 + H + 1, z + q), f, m)
    def rock(x, z, s, tall=.8, y0=0):
        ph = rng.uniform(0, 6, 3)
        def f(X, Y, Z):
            t = np.arctan2(Z - z, X - x); return ((X - x) / s) ** 2 + ((Y - y0) / (s * tall)) ** 2 + ((Z - z) / s) ** 2 < 1 + .26 * np.sin(t * 3 + ph[0]) + .14 * np.sin(t * 5 + ph[1] + Y * .6) - .20 * (np.sin(t * 9 + ph[2]) > .55)
        def m(X, Y, Z, ax): w2 = fbm(ax[0], ax[1] * .4, ax[2], 4, 2, 9415); return np.where(w2 > .52, g.id(SD), np.where(w2 > .20, g.id(RC), np.where(w2 > -.25, g.id(SS), g.id(SM))))
        g.fill((x - s * 1.4, y0 - 2, z - s * 1.4), (x + s * 1.4, y0 + s * 1.4, z + s * 1.4), f, m)
    def bare(x, z, H, y0=0):
        """A dead tree of the pale wood at the back of the hill: trunk and forked branches, no leaves."""
        W = 'stripped_birch_wood' if rng.random() < .45 else 'bone_block'
        def limb(p, d, n, q, k):
            e = p + d * n; g.fill(np.minimum(p, e) - q - 1, np.maximum(p, e) + q + 1, lambda X, Y, Z: cap((X, Y, Z), p, e, q, q * .72) < .12, W, 'air')
            if k:
                for j in range(2 if k < 4 else 4):
                    t = rng.uniform(0, 6.28); v = d * .75 + np.array([math.cos(t), rng.uniform(.0, .5), math.sin(t)]) * .75; limb(p + d * n * rng.uniform(.72, 1), v / np.linalg.norm(v), n * rng.uniform(.58, .75), max(.60, q * .70), k - 1)
        limb(np.array([x + .5, y0 - 1., z + .5]), np.array([rng.uniform(-.12, .12), 1, rng.uniform(-.12, .12)]), H * .46, H * .040 + .35, 4)
    # what is left of the halberd: the blade came down on the west side, the shaft broke in two on the east
    keep = [(-58, -34, 30), (60, -22, 26)]
    def blade(x, z, way, H, lean):
        """The head of the halberd, two hundred times a man's: planted point down, the edge to the south."""
        c, s = math.cos(way), math.sin(way)
        def f(X, Y, Z):
            p, d = (X - x) * c + (Z - z) * s - (Y * lean), -(X - x) * s + (Z - z) * c; u = np.clip((Y + 4) / (H + 4), 0, 1); mid = 8 * np.sin(u * 2.5) - 1; half = 1.2 + 8.2 * np.sin(np.clip(u * 1.12, 0, 1) * math.pi) ** .75 * (1 - .25 * u); return (np.abs(p - mid) < half) & (np.abs(d) < np.where(p - mid > half - 2.6, .8, 2.1))
        def m(X, Y, Z, ax):
            p = (X - x) * c + (Z - z) * s - (Y * lean); u = np.clip((Y + 4) / (H + 4), 0, 1); mid = 8 * np.sin(u * 2.5) - 1; half = 1.2 + 8.2 * np.sin(np.clip(u * 1.12, 0, 1) * math.pi) ** .75 * (1 - .25 * u); q = p - mid - half; return np.where(q > -2.4, g.id('smooth_quartz'), np.where(q > -3.6, g.id('light_gray_concrete'), np.where(p - mid < -half + 1.3, g.id('gray_concrete'), g.id('iron_block'))))
        g.fill((x - 26, -4, z - 26), (x + 26, H, z + 26), f, m)
        p0 = np.array([x + c * (8 * math.sin(2.5) - 1 + H * lean), H - 1., z + s * (8 * math.sin(2.5) - 1 + H * lean)]); e = p0 + np.array([c * lean * 9, 9, s * lean * 9])
        g.fill(np.minimum(p0, e) - 4, np.maximum(p0, e) + 4, lambda X, Y, Z: cap((X, Y, Z), p0, e, 2.0) < 0, 'polished_deepslate')
    blade(-56, -34, -.35, 38, .14)
    for k in range(8): t = k / 8 * 6.28 + rng.uniform(-.2, .2); q = rng.uniform(9, 12); slab(-56 + math.cos(t) * q, -34 + math.sin(t) * q, rng.uniform(4, 7), 2.2, rng.uniform(1.8, 3.6), t + math.pi / 2, -.45)
    def shaft(p, e, q=2.1):
        p, e = np.array(p, float), np.array(e, float); d = (e - p) / np.linalg.norm(e - p)
        def m(X, Y, Z, ax): u = (X - p[0]) * d[0] + (Y - p[1]) * d[1] + (Z - p[2]) * d[2]; return np.where(np.mod(u, 19) < 1.3, g.id('gold_block'), np.where(np.mod(u, 4) < 1, g.id('deepslate_tiles'), g.id('polished_deepslate')))
        g.fill(np.minimum(p, e) - 4, np.maximum(p, e) + 4, lambda X, Y, Z: cap((X, Y, Z), p, e, q) < 0, m)
    shaft((40, 1.4, -38), (80, 2.4, -6)); shaft((62, -3, -34), (74, 25, -44)); rock(56, -23, 4.2, .7); rock(68, -14, 3.4, .7)
    # the obstacles: slabs in fans, outcrops, a few dead trees towards the back
    for i, (x, z) in enumerate(spots(rng, 38, 5, 26, 15, (17, 54))):
        if any(math.hypot(x - u, z - w) < q for u, w, q in keep): continue
        if i % 3 == 0:
            w = rng.uniform(0, 6.28)
            for j in range(3): t = w + (j - 1) * .85; slab(x + math.cos(t) * 6.5, z + math.sin(t) * 6.5, rng.uniform(10, 14), rng.uniform(3.2, 4.6), rng.uniform(10, 19), t + math.pi / 2 + rng.uniform(-.2, .2), rng.uniform(-.55, -.35))
        elif i % 3 == 1: rock(x, z, rng.uniform(5.5, 7.5), rng.uniform(1.0, 1.9)); rock(x + rng.uniform(5, 8), z + rng.uniform(-5, 5), rng.uniform(2.4, 3.6))
        elif z > 0: bare(round(x), round(z), int(rng.integers(20, 27))); rock(x + 4, z + 2, 2.3, .6)
        else: slab(x, z, 15, 5, 18, rng.uniform(0, 3.1), .3); rock(x + 6, z + 5, 3.2)
    # the wood at the back, behind the wall
    put = []
    for _ in range(900):
        t = rng.normal(math.pi / 2, .55); q = rng.uniform(114, 162); x, z = round(math.cos(t) * q), round(math.sin(t) * q)
        if g.get(x, 0, z) and g.get(x + 4, 0, z + 4) and g.get(x - 4, 0, z + 4) and all(math.hypot(x - u, z - w) > 7.5 for u, w in put): put.append((x, z)); bare(x, z, int(rng.integers(17, 31)))
    for _ in range(46):
        t = rng.uniform(0, 6.28); q = rng.uniform(114, 122)
        rock(math.cos(t) * q, math.sin(t) * q, rng.uniform(1.8, 4.2), .7)
    # the scaffold on the tip: two square posts taller than a tower and the beam, gone in the middle
    PX, PZ, PH, OAK = 17, -143, 78, 'stripped_oak_wood'
    def grain(X, Y, Z, ax): w2 = fbm(ax[0], ax[1] * .08, ax[2], 2.2, 2, 9416); return np.where(w2 > .22, g.id('stripped_birch_wood'), np.where(w2 < -.42, g.id('oak_planks'), g.id(OAK)))
    for s in (-1, 1):
        g.fill((s * PX - 4, -5, PZ - 4), (s * PX + 4, PH + 4, PZ + 4), lambda X, Y, Z: (np.abs(X - s * PX - .5) < 3) & (np.abs(Z - PZ - .5) < 3) & (Y < PH + 1 + (X - s * PX) * s * .9), grain)
        x0, x1 = sorted((s * 6, s * (PX - 3))); g.fill((x0 - 3, PH - 14, PZ - 2), (x1 + 3, PH - 9, PZ + 2), lambda X, Y, Z: np.abs(X) > 6.5 + 2.2 * np.sin(Y * 2.1 + Z * 1.7 + s), grain, 'air')
        g.box(s * PX - 5, 0, PZ - 5, s * PX + 5, 1, PZ + 5, 'polished_andesite', 'air')
        slab(s * 9, PZ + 16 + s * 4, 8, 3.4, 4, .3 * s, .7)
    g.fill((-14, 0, -132), (14, 9, -114), lambda X, Y, Z: cap((X, Y, Z), (-9, 2, -120), (8, 3.2, -127), 2.3) < 0, grain)                          # the piece that fell
    # the Senzaikyu: the white prison tower west of the hill, joined to it by a hanging bridge
    tx, tz = -168, -46; oct8 = lambda X, Z: np.maximum(np.maximum(np.abs(X - tx), np.abs(Z - tz)), (np.abs(X - tx) + np.abs(Z - tz)) * .7071)
    def tier(y0, y1, q0, q1, mat): g.fill((tx - 34, y0, tz - 34), (tx + 34, y1 - 1, tz + 34), lambda X, Y, Z: oct8(X, Z) < q0 + (q1 - q0) * (Y - y0) / (y1 - y0), mat)
    WA, RF, WH = 'white_terracotta', 'red_terracotta', 'white_concrete'
    tier(LOW - 3, LOW + 8, 34, 30, [(SS, 2), (RC, 2), (SD, 1)]); tier(LOW + 8, LOW + 22, 27, 24, WA); tier(LOW + 21, LOW + 26, 30, 22, RF); tier(LOW + 26, LOW + 38, 22.5, 20.5, WA); tier(LOW + 37, LOW + 42, 26, 18, RF)
    g.fill((tx + 14, LOW + 6, tz - 3), (tx + 30, LOW + 22, tz + 2), lambda X, Y, Z: np.abs(Z - tz) < 2.4, 'black_concrete', 'solid')
    def win(X, Y, Z, ax): x, y, z = floor(X, X, Y, Z), floor(Y, X, Y, Z), floor(Z, X, Y, Z); return np.where(((x + z) % 7 == 0) & (y % 13 > 7), g.id('gray_concrete'), np.where((x * 7 + z * 13) % 29 == 0, g.id('light_gray_concrete'), g.id(WH)))
    for k in range(17):
        t = k * 2.4; q = 15.5 * math.sqrt(1 - k / 18); w = rng.uniform(2.4, 4.6); h = 66 - q * 2.7 + rng.uniform(-9, 9); x, z = tx + math.cos(t) * q, tz + math.sin(t) * q; g.box(x - w, LOW + 40, z - w, x + w, LOW + 40 + h, z + w, win)
    g.box(tx - 5, LOW + 40, tz - 5, tx + 5, 48, tz + 5, win); g.fill((tx - 4, 48, tz - 4), (tx + 4, 84, tz + 4), lambda X, Y, Z: np.maximum(np.abs(X - tx - .5), np.abs(Z - tz - .5)) < np.minimum(3.6 - (Y - 48) * .035, (84 - Y) * .55), WH)
    for k in range(-2, 3): g.box(tx + 17, LOW + 40, tz + k * 4, tx + 20, 6 - abs(k) * 7, tz + k * 4 + 2, WH)
    bx0 = tx + 17; bx1 = next(x for x in range(tx + 36, 0) if all(L.at(x + i, tz + w) == 0 for i in (0, 1, 2) for w in (-2, 0, 2))) + 1      # up to the first ledge that is level
    for x in range(bx0, bx1):
        u = (x - bx0) / (bx1 - bx0); y = round(1 - 5 * 4 * u * (1 - u) * .9 + (1 - u) * 3)
        g.box(x, y, tz - 2, x, y, tz + 2, 'spruce_planks')
        for z in (tz - 2, tz + 2): g.box(x, y + 1, z, x, y + 1 + (x % 4 == 0), z, 'stripped_spruce_wood', 'air')
    # the Seireitei: white walls in circles, the houses between them, the wood at the foot of the hill
    houses = [('stone', 6), ('andesite', 4), (S + 'metal_da_chuva', 4), ('smooth_stone', 3), (S + 'telhado_de_casca', 2), (S + 'palha_de_telhado', 1)]; tot = sum(w for _, w in houses)
    def home(x, z, w, d, h, roof, wall):
        y = LOW + 1; g.box(x - w, y, z - d, x + w, y + h - 1, z + d, wall); g.box(x - w, y + h - 2, z - d, x + w, y + h - 2, z + d, 'spruce_planks', 'solid')
        for u in range(-w + 1, w, 3): g.box(x + u, y + 1, z - d, x + u, y + 2, z - d, 'black_concrete'); g.box(x + u, y + 1, z + d, x + u, y + 2, z + d, 'black_concrete')
        for k in range(min(w, d) + 2):
            if w >= d: g.box(x - w - 1, y + h + k // 2 * 1 + (k + 1) // 2, z - d - 1 + k, x + w + 1, y + h + k // 2 + (k + 1) // 2, z + d + 1 - k, roof)
            else: g.box(x - w - 1 + k, y + h + k // 2 + (k + 1) // 2, z - d - 1, x + w + 1 - k, y + h + k // 2 + (k + 1) // 2, z + d + 1, roof)
    for q in (141, 158, 170, 187, 196):
        n = int(2 * math.pi * q / 14)
        for k in range(n):
            t = k / n * 2 * math.pi + q; x, z = round(math.cos(t) * q + rng.uniform(-1.5, 1.5)), round(math.sin(t) * q + rng.uniform(-1.5, 1.5))
            if wood[x + EXT, z + EXT] or math.hypot(x - tx, z - tz) < 45 or any(g.get(x + u, LOW + 6, z + w) for u in (-7, 0, 7) for w in (-7, 0, 7)) or rng.random() < .07: continue
            c = rng.random() * tot; roof = next(b for i, (b, _) in enumerate(houses) if c < sum(w for _, w in houses[:i + 1])); home(x, z, int(rng.integers(3, 6)), int(rng.integers(3, 6)), int(rng.integers(5, 10)), roof, rng.choice(['white_concrete', 'white_terracotta', 'smooth_quartz', S + 'reboco']))
    for q in (150, 178, 203):
        g.fill((-EXT, LOW + 1, -EXT), (EXT, LOW + 12, EXT), lambda X, Y, Z: (np.abs(np.hypot(X, Z) - q) < np.where(Y > LOW + 10, 2.4, 1.6)), lambda X, Y, Z, ax: np.where(np.broadcast_to(Y, np.broadcast_shapes(X.shape, Y.shape, Z.shape)) > LOW + 10, g.id('stone'), g.id('smooth_quartz')), 'air')
    for _ in range(900):
        t = rng.uniform(0, 6.28); q = rng.uniform(128, 172); x, z = round(math.cos(t) * q), round(math.sin(t) * q)
        if not (wood[x + EXT, z + EXT] or q < 138) or g.get(x, LOW + 2, z) or g.get(x, LOW + 12, z): continue
        s = rng.uniform(3.2, 5.6); y = LOW + 1; g.box(x, y, z, x, y + 5, z, 'oak_log')
        for j in range(3): c = np.array([x + rng.uniform(-2, 2) * (j > 0), y + 5 + s * .6 - j, z + rng.uniform(-2, 2) * (j > 0)]); g.fill(c - s, c + s, lambda X, Y, Z: (X - c[0]) ** 2 + ((Y - c[1]) * 1.15) ** 2 + (Z - c[2]) ** 2 < s * s * (1 - .3 * (j > 0)), 'oak_leaves[persistent=true]', 'air')
    from arena_esferas import core_solid
    core_solid(g, ('oak_leaves[persistent=true]',), 'green_concrete')
    return end(L, universo='bleach', personagem='Byakuya', lugar='Colina Sokyoku', nome='Colina Sokyoku',
               canon='O alto da Colina Sokyoku, onde o Ichigo enfrenta o Byakuya: a rocha ocre nua, a armação da execução com a viga partida, os pedaços da alabarda, a torre Senzaikyu e a Seireitei lá embaixo.',
               ceu=['#0d4fa8', '#cfe0ea'], neblina=[150, 360], tomDaPagina=True, tints=dict(grass=(112, 168, 72), foliage=(74, 138, 58), water=(63, 118, 228)))

# ---- Rukia ------------------------------------------------------------------------------------------------------------
SNOW, PACK, BLUE, SLAB, RIME, LIT, GLOW = 'snow_block', S + 'gelo_de_hakka', S + 'gelo_de_hakka_fundo', S + 'laje_congelada', S + 'laje_com_geada', S + 'gelo_aceso', S + 'neve_acesa'

def crystal(g, p, d, q, n, mats=(SNOW, PACK, BLUE, BLUE)):
    """A six sided crystal of ice: from p along d, n long, radius q, its end cut to a point; every face its own tone."""
    p, d = np.array(p, float), np.array(d, float); d /= np.linalg.norm(d); u = np.cross(d, (.31, .17, .93)); u /= np.linalg.norm(u); w = np.cross(d, u); e = p + d * n
    ns = [u * math.cos(k * math.pi / 3) + w * math.sin(k * math.pi / 3) for k in range(6)]; ton = [g.id(mats[k]) for k in (0, 1, 2, 3, 2, 1)]
    def prof(X, Y, Z):
        A, B, C = X - p[0], Y - p[1], Z - p[2]; h = A * d[0] + B * d[1] + C * d[2]; f = np.stack([A * m[0] + B * m[1] + C * m[2] for m in np.broadcast_to(ns, (6, 3))]); return h, f
    def fn(X, Y, Z): h, f = prof(X, Y, Z); return (h > -2) & (f.max(0) < q * np.minimum(1, np.maximum(0, (n - h) / (n * .55))) * (.88 + .12 * h / n))
    def mat(X, Y, Z, ax): h, f = prof(X, Y, Z); return np.where(h > n * .88, g.id(SNOW), np.array(ton)[f.argmax(0)])
    g.fill(np.minimum(p, e) - q * 1.3, np.maximum(p, e) + q * 1.3, fn, mat)

def gothic(g, x, z, w, d, h, style, roof='flat', shell=None, cut=None, y0=1):
    """A front of the Quincy city: plinth, rows of pointed windows between buttresses, string courses, battlements or a steep roof."""
    WL, TR, DK = (g.id(b) for b in (style, 'polished_andesite', 'black_concrete' if shell is None else 'gray_concrete')); FL = 11
    x0, x1, z0, z1 = x - w // 2, x + w // 2, z - d // 2, z + d // 2
    def mat(X, Y, Z, ax):
        i, j, k = floor(X, X, Y, Z), floor(Y, X, Y, Z) - y0, floor(Z, X, Y, Z); ex = (i <= x0) | (i >= x1); ez = (k <= z0) | (k >= z1); u = np.where(ez, i - x0, k - z0); span = np.where(ez, x1 - x0, z1 - z0); c = np.abs(np.mod(u - (span // 2) + 3, 6) - 3); v = j % FL
        o = ((c <= 1) & (v >= 3) & (v <= 7) | (c == 0) & (v == 8)) & (u > 2) & (u < span - 2) & (j < h - 3) & ~(ex & ez)
        return np.where((ex | ez) & o, DK, np.where((v == 0) | (j >= h - 1) | (j < 2), TR, WL))
    def f(X, Y, Z):
        m = np.True_
        if shell: m = ~((X > x0 + shell) & (X < x1 + 1 - shell) & (Z > z0 + shell) & (Z < z1 + 1 - shell) & (np.mod(np.floor(Y) - y0, FL) > 0))
        return m & cut(X, Y, Z) if cut else m
    g.fill((x0, y0, z0), (x1, y0 + h - 1, z1), f, mat)
    def but(a, b):                                                                          # buttresses, stepping back as they climb
        for q, t in ((0, .92), (1, .5)): g.fill((a - 1 - q, y0, b - 1 - q), (a + 1 + q, y0 + int(h * t), b + 1 + q), (lambda X, Y, Z: cut(X, Y, Z)) if cut else (lambda X, Y, Z: np.True_), style, 'air')
    for a in np.linspace(x0, x1, max(2, round(w / 12) + 1)).round().astype(int): but(int(a), z0 - 1); but(int(a), z1 + 1)
    for b in np.linspace(z0, z1, max(2, round(d / 12) + 1)).round().astype(int): but(x0 - 1, int(b)); but(x1 + 1, int(b))
    if cut: return
    t = y0 + h
    g.fill((x0 - 1, t - 1, z0 - 1), (x1 + 1, t - 1, z1 + 1), lambda X, Y, Z: np.True_, 'polished_andesite')
    if roof == 'flat':
        g.fill((x0 - 1, t, z0 - 1), (x1 + 1, t + 2, z1 + 1), lambda X, Y, Z: ((X < x0) | (X > x1 + 1) | (Z < z0) | (Z > z1 + 1)) & ((Y < t + 1) | (np.mod(np.floor(X) + np.floor(Z), 4) < 2)), style)
    elif roof == 'gable':
        long = w >= d; half = (d if long else w) / 2 + 2; H = int(half * 1.45)
        g.fill((x0 - 1, t, z0 - 1), (x1 + 1, t + H, z1 + 1), lambda X, Y, Z: np.abs((Z - z - .5) if long else (X - x - .5)) < half - (Y - t) / 1.45, lambda X, Y, Z, ax: np.where(((X < x0) | (X > x1 + 1)) if long else ((Z < z0) | (Z > z1 + 1)), WL, g.id('deepslate_tiles')))
    elif roof == 'spire': spire(g, x, t, z, min(w, d) / 2 + 1, int(min(w, d) * 1.9))
    if roof != 'spire':
        for a in (x0, x1):
            for b in (z0, z1): g.box(a - 1, t, b - 1, a + 1, t + 4, b + 1, style); spire(g, a, t + 5, b, 2.3, 9)

def spire(g, x, y, z, q, H, mat='deepslate_tiles'):
    g.fill((x - q, y, z - q), (x + q, y + H, z + q), lambda X, Y, Z: np.maximum(np.maximum(np.abs(X - x - .5), np.abs(Z - z - .5)), (np.abs(X - x - .5) + np.abs(Z - z - .5)) * .72) < np.maximum(.6, (q + .4) * (1 - (Y - y) / H)), mat)

def frost(g, built, seed, y1):
    """Everything built freezes: white climbing the walls from the ground in tongues, sheets of ice running down, snow where it can
    lie, icicles under every edge."""
    a = g.a; o = -g.lo[1]; top = y1 + o; sub = a[:, :top + 2, :]; B = np.isin(sub, [g.id(b) for b in built]); xs, ys, zs = (np.arange(g.lo[i], g.lo[i] + sub.shape[i]) + .5 for i in range(3)); air = sub == 0
    up = np.zeros_like(B); up[:, :-1] = B[:, :-1] & air[:, 1:]
    side = np.zeros_like(B); side[1:] |= air[:-1]; side[:-1] |= air[1:]; side[:, :, 1:] |= air[:, :, :-1]; side[:, :, :-1] |= air[:, :, 1:]; side &= B
    run = fbm(xs, ys * .10, zs, 6.5, 1, seed); big = fbm(xs, ys * .5, zs, 21, 2, seed + 1); foot = fbm(xs, np.array([0.]), zs, 3.2, 2, seed + 2); Y = ys[None, :, None]
    lvl = 9 + foot * 15 + fbm(xs, np.array([0.]), zs, 26, 2, seed + 3) * 9; lvl = np.where(np.hypot(xs[:, None], zs[None])[:, None] < R, lvl * .45, lvl); s, p, b, l = (g.id(q) for q in (SNOW, PACK, BLUE, 'packed_ice')); dark = np.isin(sub, [g.id('black_concrete'), g.id('gray_concrete')])
    new = sub.copy(); c = side & ~dark & (run + big * .75 > .18); new[c] = p; c = side & ~dark & (run + big * .75 > .52); new[c] = b
    c = side & (Y < lvl + 4.5) & (Y > 0); new[c] = p; c = side & (Y < lvl) & (Y > 0); new[c] = s
    tile = np.isin(sub, [g.id('deepslate_tiles')]); new[side & tile & (big + foot[:, :1] * .5 > -.25)] = s; new[up & (big + run * .8 > -.5)] = s; sub[:] = new
    # icicles: from the lowest block of whatever sticks out
    lo = np.zeros_like(B); lo[:, 1:] = B[:, 1:] & air[:, :-1]; i, j, k = np.nonzero(lo & (Y > 7)); n = np.maximum(0, (foot[i, 0, k] * 9 + g.rng.uniform(-1.5, 3.2, i.size))).astype(int)
    for t in range(1, 9):
        m = (n >= t) & (j - t > o); m[m] = sub[i[m], j[m] - t, k[m]] == 0; n = np.where(m, n, 0); sub[i[m], j[m] - t, k[m]] = np.where(n[m] == t, s, p)

def geada():
    L = Land(9420, 176); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a
    n1, n2, n3 = L.n(40, 3, 1), L.n(15, 3, 2), L.n(4.5, 2, 3); ix, iz = np.floor(X).astype(int), np.floor(Z).astype(int)
    # the square: dark flagstones under rime, drifts of snow, and the great flower of frost her dance drew on it
    slab = ((ix % 9 == 0) | ((iz + (ix // 9 % 2) * 4) % 9 == 0)); rim = n2 + n3 * .55
    t = np.mod(a + math.pi / 2, math.pi / 3); t = np.minimum(t, math.pi / 3 - t); al, ac = r * np.cos(t), r * np.sin(t)      # along and across the nearest of six arms
    arm = (ac < 1.7 - al * .008) & (al < 92)
    for q, n in ((18, 11), (32, 17), (47, 21), (62, 18), (76, 11)):                                       # the twigs leave the arm at 60 degrees
        s = (al - q) * .5 + ac * .866; e = np.abs(-(al - q) * .866 + ac * .5); arm |= (e < 1.15) & (s > 0) & (s < n)
    hexa = al * 1.0; arm |= (np.abs(hexa - 10.5) < 1.0) | (np.abs(hexa - 39) < .9) | (r < 4.4); circ = np.abs(r - 97) < 1.1; arm |= circ; near = arm.copy()
    for ax in (0, 1):
        for w in (1, -1): near |= np.roll(arm, w, ax)
    top = L.ids((slab, S + 'metal_da_chuva_escuro'), (rim > .04, RIME), (rim > .34, PACK), (rim > .46, SNOW), ((r > 101) & (rim + (r - 101) * .03 > .1), SNOW), (near, BLUE), (arm, SNOW), base=SLAB)
    h = np.floor(np.clip((r - FLAT) / 9, 0, 1) * np.clip(n2 * 3 + 1.2, 0, 3))
    L.lay(h, top, [(RIME, 1), (BLUE, 3), (SLAB, 3), (SNOW, 1), ('stone_bricks', 5), (BLUE, 4), ('stone', 6), (RIME, 3), ('deepslate', 17)], 209)
    WALL = ('stone_bricks', S + 'concreto_da_colonia', S + 'fachada_cinza', S + 'fachada_azulada'); built = WALL + ('polished_andesite', 'deepslate_tiles', 'black_concrete', 'gray_concrete')
    st = lambda: WALL[int(rng.integers(4))]
    # what stands in the square, far apart: torn towers, broken arches, a round pillar, the crystals come after the frost
    ice = []
    for i, (x, z) in enumerate(spots(rng, 39, 4, 27, 17, (17, 50))):
        x, z = round(x), round(z); k = i % 5
        if k == 0:
            H = int(rng.integers(20, 31)); p, q = rng.uniform(0, 6.28), rng.uniform(.7, 1.1); no = rng.uniform(0, 6)
            gothic(g, x, z, 13, 13, H, st(), shell=2, cut=lambda X, Y, Z: Y < H * .62 + ((X - x) * math.cos(p) + (Z - z) * math.sin(p)) * q + 1.8 * np.sin(X * 1.1 + no) + 1.4 * np.sin(Z * 1.7 + no))
        elif k == 2:
            al, s, H = rng.random() < .5, st(), int(rng.integers(17, 23)); sg = 1 if rng.random() < .5 else -1                 # an arch of the arcade, one shoulder gone
            def f(X, Y, Z):
                u, v = ((X - x), (Z - z)) if al else ((Z - z), (X - x)); hole = (np.abs(u) < 5) & (Y < 9) | (np.hypot(np.abs(u) + 3.2, Y - 9) < 8.2) & (Y >= 9); return (np.abs(u) < 11) & (np.abs(v) < 2.6) & ~hole & (Y < H - np.clip(u * sg, 0, 20) * .7 + 1.3 * np.sin(u * 1.9))
            g.fill((x - 12, 1, z - 12), (x + 12, H + 2, z + 12), f, lambda X, Y, Z, ax: np.where(np.mod(floor(Y, X, Y, Z), 6) == 0, g.id('polished_andesite'), g.id(s)))
        else: ice.append((x, z, k))
    # the city round the square: two rows, no two fronts alike, the avenue open to the north
    put = []
    for ring, (q0, q1, n) in enumerate(((133, 139, 1500), (163, 186, 2500))):
        for _ in range(n):
            t = rng.uniform(0, 6.2832); q = rng.uniform(q0, q1); x, z = round(math.cos(t) * q), round(math.sin(t) * q); w, d = (int(v) * 2 for v in rng.integers(7, 13, 2)); far = math.hypot(w / 2, d / 2) + 2
            cx, cz = max(0, abs(x) - w / 2 - 3), max(0, abs(z) - d / 2 - 3)
            if math.hypot(cx, cz) < 114 or q + far > 208 or (abs(x) < w / 2 + 13 and z < 0): continue
            if any(abs(x - u) < (w + e) / 2 + 3 and abs(z - v) < (d + f) / 2 + 3 for u, v, e, f in put): continue
            put.append((x, z, w, d)); m = rng.random(); H = int(rng.integers(3, 5) if ring == 0 else rng.integers(4, 7)) * 11 + 3
            gothic(g, x, z, w, d, H, st(), 'gable' if m < .45 else 'flat' if m < .8 else 'spire')
    for x, z, w, H in ((-34, -150, 14, 88), (62, -146, 12, 74), (-118, -96, 12, 80), (128, 84, 12, 72), (-96, 122, 12, 84)):                                    # the bell towers
        g.fill((x - w, 1, z - w), (x + w, 175, z + w), lambda X, Y, Z: np.True_, None); g.box(x - w, 0, z - w, x + w, 0, z + w, SNOW)
        gothic(g, x, z, w, w, H, st(), 'spire')
        for u in (-1, 1):
            for v in (-1, 1): spire(g, x + u * w // 2, 1 + H, z + v * w // 2, 2.6, 13)
    frost(g, built, 9421, 140)
    # the crystals: the ones her blade raised in the square, more at the foot of the houses
    def burst(x, z, n, s, y=0):
        for j in range(n):
            t = j / n * 6.28 + rng.uniform(-.4, .4); k = rng.uniform(.25, .85) if j else .08; f = rng.uniform(.5, .85) if j else 1; crystal(g, (x + math.cos(t) * s * .16 * (j > 0), y - 1, z + math.sin(t) * s * .16 * (j > 0)), (math.cos(t) * k, 1, math.sin(t) * k), max(1.5, s * .135 * f), s * f)
        g.fill((x - s * .5, y + 1, z - s * .5), (x + s * .5, y + 2, z + s * .5), lambda X, Y, Z: np.hypot(X - x, Z - z) < s * (.40 - .13 * (Y - y)) + np.sin(np.arctan2(Z - z, X - x) * 7), SNOW, 'air')
    for x, z, k in ice:
        if k == 3: burst(x, z, 1, rng.uniform(26, 32)); burst(x + 5, z + 3, 3, 9)
        else: burst(x, z, int(rng.integers(5, 8)), rng.uniform(15, 24))
    for _ in range(60):
        t = rng.uniform(0, 6.28); q = rng.uniform(116, 128); x, z = math.cos(t) * q, math.sin(t) * q
        if g.get(x, L.at(x, z) + 2, z) is None and not (abs(x) < 15 and z < 0): burst(x, z, int(rng.integers(3, 6)), rng.uniform(7, 17), L.at(x, z))
    # Hakka no Togame: the white column at the end of the avenue and its disc, hung with needles
    px, pz, dy = 0, -166, 112
    g.fill((px - 34, 0, pz - 34), (px + 34, 40, pz + 34), lambda X, Y, Z: np.hypot(X - px - .5, Z - pz - .5) < 4.6 + 26 * np.exp(-Y / 7.5) + 1.6 * np.sin(np.arctan2(Z - pz, X - px) * 11 + Y * .1) * np.exp(-Y / 16), lambda X, Y, Z, ax: np.where(np.sin(np.arctan2(Z - pz, X - px) * 11 + Y * .1) < -.45, g.id(LIT), g.id(GLOW)))
    g.fill((px - 9, 1, pz - 9), (px + 9, 174, pz + 9), lambda X, Y, Z: np.hypot(X - px - .5, Z - pz - .5) < 4.8 + 1.0 * np.sin(np.arctan2(Z - pz, X - px) * 6) - np.clip(Y - 128, 0, 60) * .075, lambda X, Y, Z, ax: np.where(np.sin(np.arctan2(Z - pz, X - px) * 6) < -.35, g.id(LIT), g.id(GLOW)))
    dn = fbm(L.xs, np.array([0.]), L.xs, 2.6, 2, 9425)[:, 0, :]; X2, Z2 = X, Z; q = np.hypot(X - px - .5, Z - pz - .5); D = 44
    for y in range(dy - 16, dy + 3):
        m = q < D - (y - dy) * 1.5 if y >= dy else (q < D) & (dy - y < 2.2 + np.clip((q - 14) / 28, 0, 1) * (6 + 17 * np.clip(dn + .12, 0, 1))) & (dy - y < 3 + (D - q) * 4)
        pl = g.a[:, y - g.lo[1], :]; m = m & (pl == 0) & (r < 211); ray = np.sin(np.arctan2(Z2 - pz, X2 - px) * 12) > .80; pl[m] = np.where((y < dy) & ray & (q < D - 3), g.id(LIT), np.where(y >= dy, g.id(SNOW), g.id(GLOW)))[m]
    return end(L, universo='bleach', personagem='Rukia', lugar='Seireitei congelada', nome='Seireitei congelada',
               canon='A cidade dos Quincy que tomou o lugar da Seireitei, congelada pelo Hakka no Togame contra o Äs Nödt: fachadas góticas debaixo do gelo, a coluna branca com o disco e a flor de gelo no chão da praça.',
               ceu=['#0d0208', '#4f94c4'], luz=[.84, .93, 1.0], neblina=[120, 330], tomDaPagina=True, tints=dict(grass=(150, 190, 210), foliage=(150, 190, 210), water=(90, 160, 220)))

BLEACH = dict(byakuya=colina, rukia=geada)
