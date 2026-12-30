"""The six Dragon Ball souls in the very place of their scene in the anime (Stark 2026-12-30: "recriar fielmente, e deixar
agradável de lutar"), on the bones of arena_lugares: one flat level of fight, 41 solid blocks over bedrock, things to break
standing far from each other and the scenery outside the invisible wall. The skies are the game's (ceus/*.glsl).

  namek     Freeza   Namek in its last minutes: blue grass, lilac mesas, the sea turned to lava, the ship lying tilted
  gizard    Vegeta   Gizard Wasteland, where he fights Goku: stacks of flat orange rock, turquoise patches
  ermo      Piccolo  Break Wasteland, where he trains Gohan: green meadow, red cliffs with green tops, the lake
  ilha      Kame     the little island with the pink house, larger
  torneio   Kuririn  the World Martial Arts Tournament: the ring of tiles, the split gate, the thatched hall, the stands
  kaioh     Goku     King Kai's planet, flat enough on top to fight on, round everywhere else"""
import math
import numpy as np
from grid import Grid, fbm, cap, bent
from arena_lugares import Land, spots, end, house, R, FLAT, DEEP, EXT

S = 'soulsbattlegrounds:'
LEAF = 'oak_leaves[persistent=true]'
PALM, PALM2, COCO = S + 'folha_de_coqueiro[persistent=true]', S + 'folha_de_coqueiro_clara[persistent=true]', S + 'tronco_de_coqueiro'

def core_solid(g, leaf, inner):
    """Leaves nobody sees are a plain block: the game draws every face between two leaves (arena_lugares.planeta)."""
    k = np.isin(g.a, [g.id(b) for b in leaf]); c = k.copy()
    for ax in range(3):
        for way in (1, -1): c &= np.roll(k, way, ax)
    g.a[c] = g.id(inner)

def lake(L, mask, level, fluid, bottom=None):
    """Fills the basins of the mask up to `level` (they never reach the edge of the land)."""
    g = L.g; i, k = np.nonzero(mask & (L.r < 204))
    for y in range(int(L.h.min()), level + 1):
        on = L.h[i, k] < y; g.a[i[on], y - g.lo[1], k[on]] = g.id(fluid + '[level=0]')

def ball(g, c, q, mat, squash=1.0, where='air'):
    q0 = q + 1; g.fill((c[0] - q0, c[1] - q0, c[2] - q0), (c[0] + q0, c[1] + q0, c[2] + q0), lambda X, Y, Z: (X - c[0]) ** 2 + ((Y - c[1]) * squash) ** 2 + (Z - c[2]) ** 2 < q * q, mat, where)

def boulder(g, x, y, z, s, mat, tall=.8):
    rng = g.rng; ph = rng.uniform(0, 6, 3)
    def f(X, Y, Z):
        a = np.arctan2(Z - z, X - x); return ((X - x) / s) ** 2 + ((Y - y) / (s * tall)) ** 2 + ((Z - z) / s) ** 2 < 1 + .22 * np.sin(a * 3 + ph[0]) + .12 * np.sin(a * 5 + ph[1] + Y)
    g.fill((x - s * 1.3, y - 2, z - s * 1.3), (x + s * 1.3, y + s, z + s * 1.3), f, mat)

def palm(L, x, z, H, way, lean, y0=None):
    """A coconut palm: the trunk bends away and up again, nine long fronds arch out of its head."""
    g = L.g; rng = g.rng; y0 = L.at(x, z) if y0 is None else y0; dx, dz = math.cos(way), math.sin(way)
    pts = bent([(x, y0 - 1, z), (x + dx * lean * .15, y0 + H * .45, z + dz * lean * .15), (x + dx * lean, y0 + H, z + dz * lean)], 12)
    for i, (a, b) in enumerate(zip(pts, pts[1:])):
        r0 = 1.55 - .06 * i; g.fill(np.minimum(a, b) - 3, np.maximum(a, b) + 3, lambda X, Y, Z: cap((X, Y, Z), a, b, r0 if i else 2.2, r0) < 0, lambda X, Y, Z, ax: np.where(np.floor(np.broadcast_to(Y, np.broadcast_shapes(X.shape, Y.shape, Z.shape))) % 4 < 1, g.id('stripped_jungle_log'), g.id(COCO)))
    t = pts[-1]; ball(g, t, 1.9, COCO, where=None); n = 9; t0 = rng.uniform(0, 6)
    for k in range(n):
        a = t0 + k / n * 2 * math.pi + rng.uniform(-.15, .15); q = rng.uniform(9, 12.5); up = rng.uniform(2.5, 5) if k % 2 else rng.uniform(0, 2); c, s = math.cos(a), math.sin(a)
        arc = bent([t + np.array([0, .8, 0]), t + np.array([c * q * .5, up + 2, s * q * .5]), t + np.array([c * q, -q * .42 + up * .5, s * q])], 8)
        for i, (u, v) in enumerate(zip(arc, arc[1:])):
            w = 1.5 * math.sin(math.pi * (.22 + .74 * i / 7)) + .25; mid = (u + v) / 2; nx, nz = -s, c
            g.fill(np.minimum(u, v) - 3, np.maximum(u, v) + 3, lambda X, Y, Z: (np.abs((X - mid[0]) * nx + (Z - mid[2]) * nz) < w) & (np.abs((X - mid[0]) * c + (Z - mid[2]) * s) < q / 14 + .5) & (np.abs(Y - (u[1] + (v[1] - u[1]) * np.clip(((X - u[0]) * c + (Z - u[2]) * s) / max(.1, (v[0] - u[0]) * c + (v[2] - u[2]) * s), 0, 1)) + .55 * np.abs((X - mid[0]) * nx + (Z - mid[2]) * nz)) < .8), PALM2 if k % 3 == 0 else PALM, 'air')

# ---- Freeza -----------------------------------------------------------------------------------------------------------
def ajisa(L, x, z, H, q, y0=None):
    g = L.g; y0 = L.at(x, z) if y0 is None else y0; g.box(x, y0, z, x, y0 + H, z, 'stripped_birch_log'); ball(g, (x + .5, y0 + H + q * .6, z + .5), q, LEAF, 1.08)

def namek():
    L = Land(9310, 120); g = L.g; rng = g.rng; X, Z, r = L.X, L.Z, L.r
    n1, n2, n3 = L.n(58, 3, 1), L.n(19, 3, 2), L.n(6, 2, 3)
    shore = 134 + n1 * 26 + n2 * 5; sea = np.clip((r - shore) / 5, 0, 1) * np.clip((202 - r) / 4, 0, 1)
    h = np.floor(np.clip((r - FLAT) / 12, 0, 1) * 1.6 * (1 - sea) - sea * 5); lava = h < -2
    seam = (np.abs(L.n(46, 3, 4)) < .017) & (r > 16) & (n2 > -.45)                          # the ground splitting: glowing seams, level with it
    top = L.ids((n2 > .34, S + 'namek_sand'), (n2 + n3 * .3 > .62, S + 'namek_rock'), ((h < 0) | (r > shore - 3), S + 'namek_rock'), (lava, 'magma_block'), (seam & ~lava, 'shroomlight'), base='grass_block')
    L.lay(h, top, [(S + 'namek_rock', 2), (S + 'namek_rock_layer', 2), (S + 'namek_rock', 4), ('pink_terracotta', 2), (S + 'namek_rock_layer', 4), ('magenta_terracotta', 5), ('purple_terracotta', 5), ('blackstone', 4), ('shroomlight', 1), ('blackstone', 12)], base=-8)
    lake(L, lava, -2, 'lava')
    ids = np.array([g.id(S + 'namek_rock'), g.id(S + 'namek_rock_layer'), g.id('magenta_terracotta')])
    def mesa(x, z, s, H, trees=0):
        """Namek's rock: a fluted drum on a wide skirt, blue grass on its flat head."""
        y0 = L.at(x, z); ph = rng.uniform(0, 6, 3); low = min(y0, -6) if y0 < 0 else y0 - 2; el = rng.uniform(.85, 1.2)
        def rad(X, Y, Z):
            t = np.arctan2((Z - z) * el, X - x); u = np.clip((Y - y0) / H, 0, 1)
            return t, s * (1.06 + .95 * np.clip(.3 - u, 0, 1) ** 1.6 * 3.4 - .12 * u) * (1 + .12 * np.sin(t * 2 + ph[0]) + .07 * np.sin(t * 5 + ph[1])) - .75 * (np.sin(t * max(7, round(s * 2.2)) + ph[2]) > .35)
        def f(X, Y, Z): t, q = rad(X, Y, Z); return np.hypot(X - x, (Z - z) * el) < q
        def m(X, Y, Z, ax):
            t, q = rad(X, Y, Z); k = np.sin(t * max(7, round(s * 2.2)) + ph[2]); w = fbm(ax[0], ax[1] * .35, ax[2], 5, 2, 9311); v = np.where(k > .82, 2, np.where(k + w * 1.2 > .1, 1, 0))
            return np.where(np.floor(Y) >= y0 + H - 1, g.id('grass_block'), ids[v])
        g.fill((x - s * 2.6, low, z - s * 2.6), (x + s * 2.6, y0 + H - 1, z + s * 2.6), f, m)
        for i in range(trees):
            a = rng.uniform(0, 6.3); q = rng.uniform(.1, .6) * s; ajisa(L, round(x + math.cos(a) * q), round(z + math.sin(a) * q), int(rng.integers(7, 12)), rng.uniform(2.4, 3.4), y0 + H - 1)
    for i, (x, z) in enumerate(spots(rng, 37, 5, 26, 14)):
        x, z = round(x), round(z); k = i % 4
        if z < 0 and abs(x - (30 - z) * -.143) < 15: continue                                   # the ship stays in sight
        if k in (0, 2): mesa(x, z, rng.uniform(5, 7.5), int(rng.integers(12, 23)), int(k == 0))
        elif k == 1:
            for j in range(3): ajisa(L, x + int(rng.integers(-5, 6)), z + (j - 1) * 6, int(rng.integers(13, 21)), rng.uniform(3.4, 4.8))
        else:
            for j in range(5): boulder(g, x + rng.uniform(-4, 4), 0, z + rng.uniform(-4, 4), rng.uniform(1.8, 3.4), [(S + 'namek_rock', 3), (S + 'namek_rock_layer', 2)])
    # the ship on its side, half sunk in the shore behind the challenger
    c = np.array((-26., 17., -152.)); ta, tb = math.radians(15), math.radians(27)
    def loc(X, Y, Z):
        x, y, z = X - c[0], Y - c[1], Z - c[2]; x, y = x * math.cos(ta) + y * math.sin(ta), -x * math.sin(ta) + y * math.cos(ta); return x, y * math.cos(tb) + z * math.sin(tb), -y * math.sin(tb) + z * math.cos(tb)
    lo, hi = c - (44, 26, 40), c + (44, 34, 40); q = {}
    def part(fn, mat): g.fill(lo, hi, lambda X, Y, Z: fn(*loc(X, Y, Z)), mat)
    part(lambda x, y, z: (y < 0) & (np.hypot(x, z) < 37 - (y / 13) ** 2 * 22) & (y > -13), 'light_blue_terracotta')
    part(lambda x, y, z: (y < 0) & (np.hypot(x, z) < 37 - (y / 13) ** 2 * 22) & (y > -13) & (np.abs(((np.arctan2(z, x) * 8 / math.pi) % 1) - .5) < .08), 'cyan_terracotta')
    part(lambda x, y, z: (y >= 0) & (y < 7) & (np.hypot(x, z) < 38), 'black_concrete'); part(lambda x, y, z: (np.abs(y - 7) < .9) & (np.hypot(x, z) < 39), 'smooth_quartz')
    def ribs(X, Y, Z, ax): x, y, z = loc(X, Y, Z); return np.where(((np.arctan2(z, x) * 26 / math.pi) % 1) < .3, g.id('orange_terracotta'), np.where(np.hypot(x, z) < 13, g.id('smooth_quartz'), g.id('acacia_planks')))
    part(lambda x, y, z: (y >= 7) & (y < 7 + 9 * np.sqrt(np.clip(1 - (np.hypot(x, z) / 38) ** 2, 0, 1))), ribs)
    part(lambda x, y, z: (x ** 2 + ((y - 13) * 1.15) ** 2 + z ** 2 < 100) & (y > 8), [('purpur_block', 3), ('amethyst_block', 2)])
    for k in range(16):
        a = k / 16 * 2 * math.pi + .1; px, pz = math.cos(a) * 37, math.sin(a) * 37
        if k % 2: part(lambda x, y, z: ((x - px) ** 2 + (z - pz) ** 2) / 14 + ((y - 1.5) / 6.5) ** 2 < 1, [('end_stone', 1), ('smooth_quartz', 3)])
        else: part(lambda x, y, z: (x - px) ** 2 + (z - pz) ** 2 + (y - 3.5) ** 2 < 7, 'light_blue_concrete')
    # mesas standing all round, some already in the lava
    put = []
    for _ in range(1500):
        t = rng.uniform(0, 2 * math.pi); q = rng.uniform(126, 193); x, z = math.cos(t) * q, math.sin(t) * q; s = rng.uniform(7, 15)
        if q + s * 1.9 > 203 or q - s * 1.9 < 113: continue
        if all(math.hypot(x - u, z - w) > s + v + 9 for u, w, v in put) and math.hypot(x - c[0], z - c[2]) > 47 + s: put.append((x, z, s)); mesa(round(x), round(z), s, int(s * rng.uniform(2.2, 4.0)) + 6, int(rng.integers(0, 4)))
    for _ in range(70):
        t = rng.uniform(0, 2 * math.pi); q = rng.uniform(118, 150); x, z = round(math.cos(t) * q), round(math.sin(t) * q)
        if L.at(x, z) >= 0 and g.get(x, L.at(x, z) + 1, z) is None: ajisa(L, x, z, int(rng.integers(12, 24)), rng.uniform(3.2, 5))
    return end(L, universo='dragonball', personagem='Freeza', lugar='Namek explodindo', nome='Namek explodindo',
               canon='Os últimos cinco minutos de Namek: o gramado azul da luta com o Goku, as mesas de pedra lilás, as árvores redondas, a nave do Freeza tombada e o mar que virou lava debaixo do céu vermelho.',
               ceu=['#1c0406', '#e8451a'], luz=[1.0, .80, .82], neblina=[150, 420], tints=dict(grass=(84, 164, 255), foliage=(76, 140, 255), water=(63, 191, 122)))

# ---- Vegeta -----------------------------------------------------------------------------------------------------------
def gizard():
    L = Land(9320, 120); g = L.g; rng = g.rng; X, Z, r = L.X, L.Z, L.r; RK, RL, AR = S + 'deserto_rocha', S + 'deserto_rocha_clara', S + 'deserto_areia'
    n1, n2, n3 = L.n(60, 3, 1), L.n(22, 3, 2), L.n(6, 2, 3)
    edge = np.clip((r - 176) / 26, 0, 1); step = np.floor((edge * edge * (26 + n1 * 16)) / 5) * 5; h = np.floor(L.slope(160) * (2 + n1 * 5)) + step
    moss = (n2 < -.36) & (step < 1)
    top = L.ids((n2 > .22, RL), (n3 + n2 > .8, RK), (moss, 'grass_block'), base=AR)
    L.lay(h, top, [(RL, 3), (RK, 2), (RL, 3), ('orange_terracotta', 1), (RK, 4), ('terracotta', 4), (RK, 4), ('orange_terracotta', 5), ('red_terracotta', 5), ('stone', 11)])
    L.strew(moss, .12, 'short_grass')
    def bush(x, z, q):
        y = L.at(x, z); ball(g, (x, y + q * .5, z), q, LEAF, 1.15); ball(g, (x + q * .9, y + q * .3, z + .5), q * .7, LEAF); g.set(x, y + 1, z, 'oak_log')
    def stack(x, z, s, H, tiers=None):
        """Slabs of rock piled one on the other: broad foot, thin waist, heavy head, every slab a little off its place."""
        y0 = L.at(x, z); y = y0 - 3; ph = rng.uniform(0, 6, 2); ox = oz = 0.
        while y < y0 + H:
            u = max(0, y - y0) / H; t = int(rng.integers(2, 5)) if not tiers else 5; q = s * (np.interp(u, [0, .14, .34, .58, .7, .86, 1], [1.55, 1.2, .86, .66, .92, 1.1, .9]) if not tiers else 1.5 - .42 * int(u * 3)) * rng.uniform(.93, 1.09)
            ox += rng.uniform(-.09, .09) * s; oz += rng.uniform(-.09, .09) * s; cx, cz = x + ox, z + oz; p = ph[0] + rng.uniform(-.5, .5); y1 = min(y + t, y0 + H); a0 = y
            def f(X, Y, Z):
                a = np.arctan2(Z - cz, X - cx); k = np.floor(Y) - a0; rim = np.where(k == 0, -.9, np.where(k == t - 1, -.25, .15))   # each slab: cut back under, full in the belly
                return np.hypot(X - cx, Z - cz) < q * (1 + .10 * np.sin(a * 3 + p) + .05 * np.sin(a * 7 + ph[1])) + rim
            def m(X, Y, Z, ax):
                k = np.floor(np.broadcast_to(Y, np.broadcast_shapes(X.shape, Y.shape, Z.shape))) - a0; w = fbm(ax[0], ax[1], ax[2], 6, 2, 9321); return np.where(k == 0, g.id('terracotta'), np.where((k == t - 1) | (w > .12), g.id(RL), g.id(RK)))
            g.fill((cx - q * 1.3 - 1, y, cz - q * 1.3 - 1), (cx + q * 1.3 + 1, y1 - 1, cz + q * 1.3 + 1), f, m); y += t
    for i, (x, z) in enumerate(spots(rng, 38, 5, 26, 15)):
        x, z = round(x), round(z)
        if i % 5 == 2: stack(x, z, 7.5, 15, True)
        else: stack(x, z, rng.uniform(4.6, 6.6), int(rng.integers(15, 28)))
        for _ in range(int(rng.integers(0, 3))): a = rng.uniform(0, 6.3); bush(round(x + math.cos(a) * 13), round(z + math.sin(a) * 13), rng.uniform(1.6, 2.6))
    put = []
    for _ in range(2500):
        t = rng.uniform(0, 2 * math.pi); q = rng.uniform(126, 190); x, z = math.cos(t) * q, math.sin(t) * q; s = rng.uniform(6, 12)
        if q - s * 1.8 > 113 and q + s < 200 and all(math.hypot(x - u, z - w) > (s + v) * 1.5 + 5 for u, w, v in put): put.append((x, z, s)); stack(round(x), round(z), s, int(s * rng.uniform(3.2, 5.2)))
    for _ in range(90):
        t = rng.uniform(0, 6.3); q = rng.uniform(116, 175); bush(round(math.cos(t) * q), round(math.sin(t) * q), rng.uniform(2, 3.6))
    return end(L, universo='dragonball', personagem='Vegeta', lugar='Deserto Gizard', nome='Deserto Gizard',
               canon='O Deserto Gizard, onde o Goku enfrenta o Vegeta pela primeira vez: as pilhas de pedra laranja em fatias, a areia clara e as manchas de mato turquesa.',
               ceu=['#0f8296', '#f0d2d6'], neblina=[150, 420], tints=dict(grass=(84, 178, 158), foliage=(60, 140, 104), water=(70, 170, 190)))

# ---- Piccolo ----------------------------------------------------------------------------------------------------------
def ermo():
    L = Land(9330, 130); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a; RK, RL = S + 'deserto_rocha', S + 'deserto_rocha_clara'
    n1, n2, n3 = L.n(60, 3, 1), L.n(20, 3, 2), L.n(6, 2, 3)
    side = np.clip((X * .62 + Z * .28 + n1 * 34 - 62) / 7, 0, 1); lk = np.clip((r - 121 - n2 * 5) / 5, 0, 1) * np.clip((199 - r) / 5, 0, 1) * side
    h = np.floor((1 - lk) * L.slope(172) * (7 + n1 * 12) - lk * 6); water = h < -1
    bare = (n2 > .40) & (r > 14)
    top = L.ids((bare, RL), (bare & (n3 > .1), RK), (water, 'prismarine'), base='grass_block')
    L.lay(h, top, [('dirt', 1), (RK, 3), (RL, 2), (RK, 4), ('terracotta', 3), (RK, 4), ('granite', 6), ('stone', 8), ('deepslate', 10)])
    lake(L, water, -2, 'water')
    gr = top == g.id('grass_block'); L.strew(gr & (r < R), .06, 'short_grass'); L.strew(gr & (r >= R), .16, 'short_grass'); L.strew(gr & (n3 > .4), .03, 'oxeye_daisy')
    pal = np.array([g.id(b) for b in (RL, RK, 'orange_terracotta')])
    def cliff(x, z, s, H, wood=0, el=1.0):
        """A red cliff: steep, furrowed from top to bottom, its head round and green."""
        y0 = L.at(x, z); ph = rng.uniform(0, 6, 4); rot = rng.uniform(0, 3.1); c, sn = math.cos(rot), math.sin(rot); n = max(4, round(s * .62))
        def polar(X, Z): u, w = (X - x) * c + (Z - z) * sn, (-(X - x) * sn + (Z - z) * c) * el; return np.hypot(u, w), np.arctan2(w, u)
        def topy(q, t): return y0 + H * (1 - .16 * np.clip(q / s, 0, 1) ** 3) + 1.4 * np.sin(t * 2 + ph[2])
        def edge(t, u): return s * (1.22 - .34 * u) * (1 + .13 * np.sin(t * 2 + ph[0]) + .08 * np.sin(t * 5 + ph[1])) + (.6 + s * .055) * np.abs(np.sin(t * n * .5 + ph[3]))
        def f(X, Y, Z): q, t = polar(X, Z); return (q < edge(t, np.clip((Y - y0) / H, 0, 1))) & (Y < topy(q, t))
        def m(X, Y, Z, ax):
            q, t = polar(X, Z); w = fbm(ax[0], ax[1] * .4, ax[2], 7, 3, 9331); k = np.abs(np.sin(t * n * .5 + ph[3])); v = np.where(k < .22, 2, np.where(k * .5 + w > .34, 0, 1)); drop = 1.4 + 5 * np.clip(fbm(ax[0], ax[1] * 0, ax[2], 5, 2, 9332) + .15, 0, 1); deep = topy(q, t) - Y
            return np.where((deep <= 1.01) & (Y > y0 + 2), g.id(S + 'kaioh_grama'), np.where((deep < drop) & (Y > y0 + 3), g.id(LEAF), pal[v]))
        g.fill((x - s * 1.6, y0 - 3, z - s * 1.6), (x + s * 1.6, y0 + H + 2, z + s * 1.6), f, m)
        for _ in range(wood):
            b = rng.uniform(0, 6.3); q = rng.uniform(0, .55) * s; px, pz = round(x + math.cos(b) * q), round(z + math.sin(b) * q); ty = g.top(px, pz, y0 + H + 2)
            if ty: tree(px, pz, rng.uniform(2.4, 3.4), ty)
    def tree(x, z, s, y=None):
        y = L.at(x, z) if y is None else y; k = max(3, round(s * .9)); g.box(x, y, z, x + (s > 3.5), y + k + 1, z + (s > 3.5), 'oak_log')
        ball(g, (x, y + k + s * .8, z), s, LEAF, 1.12)
        for j in range(3): b = j * 2.1 + rng.uniform(0, 1); ball(g, (x + math.cos(b) * s * .85, y + k + s * rng.uniform(.4, .75), z + math.sin(b) * s * .85), s * rng.uniform(.62, .78), LEAF)
    for i, (x, z) in enumerate(spots(rng, 38, 5, 26, 15)):
        x, z = round(x), round(z)
        if i % 5 in (0, 3): cliff(x, z, rng.uniform(6, 8), int(rng.integers(14, 24)), 1)
        elif i % 5 == 1: boulder(g, x, 0, z, rng.uniform(4, 5.5), [(RL, 2), (RK, 3)], .9); boulder(g, x + 6, 0, z + 3, 2.6, [(RL, 2), (RK, 3)])
        else: tree(x, z, rng.uniform(4.2, 5.6))
    put = []
    for _ in range(2500):
        t = rng.uniform(0, 2 * math.pi); q = rng.uniform(134, 188); x, z = math.cos(t) * q, math.sin(t) * q; s = rng.uniform(11, 22)
        if q - s * 1.45 > 112 and q + s * .8 < 204 and lk[int(x + EXT), int(z + EXT)] < .1 and all(math.hypot(x - u, z - w) > (s + v) * .86 for u, w, v in put): put.append((x, z, s)); cliff(round(x), round(z), s, int(s * rng.uniform(1.5, 2.6)) + 6, int(rng.integers(1, 6)), rng.uniform(.8, 1.3))
    for _ in range(170):
        t = rng.uniform(0, 6.3); q = rng.uniform(116, 196); x, z = round(math.cos(t) * q), round(math.sin(t) * q)
        if L.at(x, z) >= 0 and g.get(x, L.at(x, z) + 1, z) in (None, 'short_grass'): tree(x, z, rng.uniform(3.6, 6))
    core_solid(g, (LEAF,), 'green_concrete')
    return end(L, universo='dragonball', personagem='Piccolo', lugar='Ermo do treino', nome='Ermo do treino do Gohan',
               canon='O ermo onde o Piccolo larga o Gohan pra treinar: o gramado aberto, os paredões vermelhos com mato em cima, as árvores redondas e o lago.',
               ceu=['#1797ad', '#c0ede6'], neblina=[170, 460], tints=dict(grass=(132, 236, 124), foliage=(74, 186, 116), water=(66, 210, 196)))

# ---- Mestre Kame ------------------------------------------------------------------------------------------------------
FONT = dict(K='101 110 100 110 101', A='010 101 111 101 101', M='10001 11011 10101 10001 10001', E='111 100 110 100 111', H='101 101 111 101 101', O='111 101 101 101 111', U='101 101 101 101 111', S='111 100 111 001 111')

def write(put, text, u, v, big=1):
    """Letters of FONT from (u, v), the top left corner; put(u, v) paints one block."""
    for ch in text:
        rows = FONT[ch].split()
        for j, row in enumerate(rows):
            for i, b in enumerate(row):
                if b == '1':
                    for p in range(big):
                        for q in range(big): put(u + i * big + p, v - j * big - q)
        u += (len(rows[0]) + 1) * big

def ilha():
    rk = 88; L = Land(9340, 90); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a
    n1, n2, n3 = L.n(40, 3, 1), L.n(14, 3, 2), L.n(6, 2, 3)
    E = 99 + n1 * 14 + n2 * 4; out = np.clip(r - E, 0, None); h = -np.floor(np.minimum(5, out * .34 + (out > 0))) - (r > 150); h = np.where(r > 203, 0, h)
    lawn = r < E - 22 + n2 * 7 + n3 * 2
    top = L.ids((n3 + n2 * .6 > .55, 'smooth_sandstone'), ((r > E - 3) & (n3 > -.2), 'smooth_sandstone'), (lawn, 'grass_block'), (lawn & (n2 > .46), S + 'namek_sand'), (h < -1, 'light_blue_concrete'), (r > 203, 'light_blue_concrete'), base='sandstone')
    L.lay(h, top, [('sandstone', 4), ('smooth_sandstone', 3), ('sandstone', 5), ('stone', 8), ('andesite', 6), ('stone', 8), ('deepslate', 10)], base=-9)
    lake(L, (h < 0), -1, 'water'); L.strew(lawn, .025, 'short_grass')
    # the house: gable to the front with its name, dormer on the west slope, porch on the east corner
    W, D, hx, z1, wall, pitch = 19, 34, -3, -42, 14, 1.32; z0 = z1 - D; PK, RD, WH = 'cherry_planks', 'red_concrete', 'smooth_quartz'
    ridge = wall + int(W * pitch) + 1
    g.box(hx - W, 1, z0, hx + W, 1, z1, WH); g.box(hx - W, 0, z0, hx + W, 0, z1, 'stone')
    def body(X, Y, Z): return np.abs(X - hx - .5) < np.minimum(W + .6, (ridge - Y) / pitch + .4)
    g.fill((hx - W, 2, z0), (hx + W, ridge, z1), lambda X, Y, Z: body(X, Y, Z) & ~((np.abs(X - hx - .5) < W - .9) & (np.abs(X - hx - .5) < (ridge - 2 - Y) / pitch) & (Z > z0 + 1) & (Z < z1)), PK)
    for y in (2, 15, 27): w = min(W - 1, int((ridge - 2 - y) / pitch)); g.box(hx - w, y, z0 + 1, hx + w, y, z1 - 1, 'birch_planks')
    # the roof reaches out over the front, the back and the sides
    for z in range(z0 - 2, z1 + 4):
        for k in range(W + 4):
            y = wall + int((W - k) * pitch) + 1; y2 = wall + int((W - k + 1) * pitch) + 1
            for s in (-1, 1): g.box(hx + s * k, y, z, hx + s * k, max(y, y2 - 1) + 1, z, RD if z < z1 + 2 else 'red_wool')
    fz = z1
    def win(x0, x1, y0, y1, shut=True):
        g.box(x0 - 1, y0 - 1, fz, x1 + 1, y1 + 1, fz, WH); g.box(x0, y0, fz, x1, y1, fz, 'blue_stained_glass'); g.box((x0 + x1) // 2, y0, fz, (x0 + x1) // 2, y1, fz, WH); g.box(x0, (y0 + y1) // 2, fz, x1, (y0 + y1) // 2, fz, WH)
        if shut:
            for u in (x0 - 5, x1 + 2): g.box(u, y0 - 1, fz + 1, u + 3, y1 + 1, fz + 1, WH); [g.box(u + 1, y, fz + 1, u + 2, y, fz + 1, 'light_gray_concrete') for y in range(y0, y1 + 1, 2)]
    win(hx - 9, hx - 3, 6, 11)
    dx = hx + 12; g.box(dx - 3, 2, fz, dx + 3, 12, fz, WH); g.box(dx - 2, 2, fz, dx + 2, 11, fz, 'green_terracotta'); g.box(dx - 1, 7, fz, dx + 1, 10, fz, 'cyan_stained_glass'); g.box(dx - 1, 3, fz, dx + 1, 5, fz, 'green_concrete')
    g.box(dx - 7, 1, fz + 1, dx + 7, 1, fz + 8, WH); g.box(dx - 3, 1, fz + 9, dx + 3, 1, fz + 9, 'smooth_quartz_slab[type=bottom,waterlogged=false]')
    for u in (dx - 7, dx + 7): g.box(u, 2, fz + 8, u, 13, fz + 8, 'quartz_pillar'); g.box(u, 4, fz + 1, u, 4, fz + 7, WH); [g.box(u, 2, q, u, 3, q, WH) for q in range(fz + 2, fz + 8, 2)]
    for k in range(6): g.box(dx - 8, 17 - k, fz + 1 + k * 2, dx + 8, 17 - k, fz + 2 + k * 2, RD) if k < 5 else None
    g.box(dx - 7, 13, fz + 8, dx + 7, 13, fz + 8, WH)
    paint = lambda u, v: g.set(u, v, fz, RD)
    write(paint, 'KAME', hx - 8, 28); write(paint, 'HOUSE', hx - 9, 21)
    # the dormer, its gable looking west, and the bay window under it
    mz = z1 - 16
    for i in range(8, 22):
        x = hx - i
        for dz in range(-5, 6):
            y1 = 28 - abs(dz)
            y0 = wall + int((W - i) * pitch) + 2
            if i <= 17 and y1 > y0:
                if i == 17 or abs(dz) == 5: g.box(x, y0, mz + dz, x, y1 - 1, mz + dz, PK)
            if i <= 19 and y1 >= y0 - 1: g.box(x, y1, mz + dz, x, y1 + 1, mz + dz, RD)
    g.box(hx - 17, 18, mz - 2, hx - 17, 24, mz + 2, WH); g.box(hx - 17, 19, mz - 1, hx - 17, 23, mz + 1, 'blue_stained_glass')
    g.box(hx - W - 2, 5, mz - 6, hx - W - 1, 12, mz + 6, WH); g.box(hx - W - 2, 6, mz - 5, hx - W - 2, 11, mz + 5, 'blue_stained_glass'); [g.box(hx - W - 2, 6, mz + q, hx - W - 2, 11, mz + q, WH) for q in (-2, 2)]
    g.box(hx - W - 2, 1, mz - 5, hx - W - 1, 4, mz + 5, PK)
    # inside: the sofa, the table, the television
    g.box(hx - 9, 3, z1 - 16, hx - 3, 3, z1 - 14, 'red_wool'); g.box(hx - 9, 4, z1 - 14, hx - 3, 4, z1 - 14, 'red_wool'); g.box(hx - 8, 3, z1 - 21, hx - 4, 3, z1 - 20, 'oak_planks'); g.box(hx - 7, 3, z1 - 27, hx - 4, 5, z1 - 26, 'gray_concrete'); g.box(hx - 7, 4, z1 - 25, hx - 4, 5, z1 - 25, 'light_blue_concrete')
    # the weathercock
    g.box(hx, ridge + 2, z1 + 2, hx, ridge + 6, z1 + 2, 'quartz_pillar'); g.box(hx - 2, ridge + 4, z1 + 2, hx + 2, ridge + 4, z1 + 2, WH)
    for u, v in ((-2, 9), (-2, 8), (-1, 8), (-1, 7), (0, 7), (1, 7), (1, 8), (2, 8), (2, 9), (0, 8), (3, 9), (-3, 9)): g.set(hx + u, ridge + v, z1 + 2, WH)
    # palms, bushes, stones, the parasol and the deck chairs
    for x, z, H, way, lean in ((-38, -46, 34, 2.6, 7), (34, -52, 38, .4, 9), (44, -34, 27, -.2, 8), (-46, -66, 28, 3.6, 6), (22, -84, 36, -1, 6), (-64, 8, 30, 2.8, 10), (66, 16, 32, .3, 10), (-50, 54, 27, 2.2, 9), (48, 60, 29, .9, 9), (76, -30, 24, .2, 7), (-80, -22, 25, 3.3, 7), (6, 84, 25, 1.6, 8)): palm(L, x, z, H, way, lean)
    for x, z, q in ((-28, -40, 3.4), (-33, -44, 4), (28, -46, 3.6), (32, -40, 2.8), (-31, -72, 4.4), (26, -72, 4.6), (-60, 13, 3), (62, 20, 3.2), (52, 55, 3), (-46, 58, 2.8)):
        ball(g, (x, q * .55, z), q, S + 'folhas_da_folha[persistent=true]', 1.1); ball(g, (x + q, q * .4, z + 1), q * .75, S + 'folhas_da_folha_clara[persistent=true]')
    for t in np.linspace(0, 6.28, 22)[:-1]: q = rng.uniform(70, 100); boulder(g, math.cos(t) * q, 0, math.sin(t) * q, rng.uniform(1.8, 4.2), [('white_terracotta', 3), ('calcite', 1)], .7)
    px, pz = -30, 30; g.box(px, 1, pz, px, 13, pz, 'quartz_pillar')
    g.fill((px - 9, 9, pz - 9), (px + 9, 15, pz + 9), lambda X, Y, Z: (np.abs(np.hypot(np.hypot(X - px - .5, Z - pz - .5), (Y - 6) * 1.1) - 8.6) < .75) & (Y > 9.5), lambda X, Y, Z, ax: np.array([g.id(b) for b in ('red_wool', 'yellow_wool', 'light_blue_wool', 'white_wool')])[(np.floor((np.arctan2(Z - pz - .5, X - px - .5) / math.pi + 1) * 8).astype(int) % 8) % 4])
    for u in (-38, -22): g.box(u, 1, 27, u + 2, 1, 34, 'white_wool'); g.box(u, 2, 27, u + 2, 3, 27, 'white_wool')
    v, m = end(L, universo='dragonball', personagem='Mestre Kame', lugar='Ilha da Kame House', nome='Ilha da Kame House',
               canon='A ilhota do Mestre Kame: a casa rosa de telhado vermelho com o nome na frente, os coqueiros, o gramado, a faixa de areia e o mar em volta até sumir.',
               ceu=['#1187c4', '#62c2dc'], neblina=[150, 330], camLado=[34, 34, 74], tints=dict(grass=(150, 232, 104), foliage=(90, 180, 74), water=(56, 176, 236)))
    m['R'] = rk; m['jogador'] = [0, 1, 30]; m['desafiante'] = [0, 1, -20]; m['altura'] = 80
    return v, m

KANJI = ((0x0, 0x3ffe, 0x80, 0x80, 0x80, 0x80, 0x1ffc, 0x80, 0x80, 0x140, 0x140, 0x220, 0x410, 0x808, 0x3006, 0x0),
         (0x0, 0x7ffe, 0x100, 0x100, 0x100, 0x100, 0x1c0, 0x130, 0x100, 0x100, 0x100, 0x100, 0x100, 0x100, 0x100, 0x0),
         (0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x7ffe, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0),
         (0x28, 0x1e24, 0x22, 0x20, 0x7fff, 0x20, 0x220, 0x1220, 0x13d0, 0x1210, 0x1210, 0x1208, 0x13c9, 0x1e05, 0x6002, 0x0),
         (0x204, 0x4108, 0x27fe, 0x1040, 0x1fc, 0x104, 0x71fc, 0x1104, 0x1104, 0x11fc, 0x1104, 0x1104, 0x11fc, 0x2800, 0x47ff, 0x0),
         (0x80, 0x80, 0x140, 0x220, 0x410, 0x808, 0x13e4, 0x6003, 0x0, 0xff8, 0x100, 0x120, 0x210, 0x2e8, 0x1f04, 0x0))

# ---- Kuririn ----------------------------------------------------------------------------------------------------------
def torneio():
    rt = 104; L = Land(9350, 120); g = L.g; rng = g.rng; X, Z, r = L.X, L.Z, L.r; AX, AZ = np.abs(X), np.abs(Z); mx = np.maximum(AX, AZ)
    n1, n2 = L.n(30, 3, 1), L.n(9, 3, 2); Q = 54                                             # half side of the ring
    ring, lip = mx < Q + 1, (mx >= Q + 1) & (mx < Q + 2)
    hill = np.clip((r - 176) / 26, 0, 1); h = np.where(ring, 0, np.where(lip, -1, -2)) + np.floor(hill * hill * (12 + n1 * 16)) * (Z < 40)
    ix, iz = np.floor(X).astype(int), np.floor(Z).astype(int); joint = ((ix + 54) % 9 == 0) | ((iz + 54) % 9 == 0)
    path = (AX < 7) & (Z < -Q - 2) & (Z > -150)
    top = L.ids((path, 'polished_diorite'), (path & (iz % 5 == 0), 'polished_andesite'), (lip, 'blue_concrete'), (ring, 'smooth_quartz'), (ring & (n1 + n2 * .4 > .28), 'white_concrete'), (ring & joint, 'clay'), (ring & (mx > Q - 1), 'red_concrete'), base=S + 'kaioh_grama')
    L.lay(h, top, [('dirt', 3), ('coarse_dirt', 2), ('stone', 6), ('andesite', 5), ('stone', 8), ('tuff', 8), ('deepslate', 12)])
    y, o = np.arange(-1, 0), -g.lo[1]; g.a[:, -1 + o, :][ring] = g.id('smooth_stone'); g.a[:, -2 + o, :][ring | lip] = g.id('blue_concrete')
    bush = lambda x, z, q, y=-2: (ball(g, (x, y + q * .55, z), q, S + 'folhas_da_folha[persistent=true]', 1.1), ball(g, (x + q * .8, y + q * .4, z + .6), q * .75, S + 'folhas_da_folha_clara[persistent=true]'))
    # the blue parasols of the judges on the four corners of the lawn
    for sx in (-1, 1):
        for sz in (-1, 1):
            x, z = sx * 63, sz * 63; g.box(x, -1, z, x, 13, z, 'quartz_pillar'); g.fill((x - 7, 7, z - 7), (x + 7, 15, z + 7), lambda X, Y, Z: (np.hypot(np.hypot(X - x - .5, Z - z - .5), (Y - 8) * 1.2) < 7) & (Y > 8), 'light_blue_wool'); g.box(x - 6, 8, z - 6, x + 6, 8, z + 6, 'white_wool', 'solid'); g.box(x - 3, -1, z + 2, x + 3, 0, z + 3, 'spruce_planks')
    # the stands: wall with red panels, steps full of people, three sides
    skin = ['white_terracotta', 'terracotta', 'birch_planks', 'brown_terracotta', 'black_wool', 'terracotta', 'white_terracotta', 'birch_planks']; cloth = [c + '_wool' for c in ('red', 'blue', 'white', 'yellow', 'light_blue', 'pink', 'orange', 'purple', 'lime', 'cyan', 'light_blue', 'white', 'white', 'magenta')]
    def stand(put, half):
        """put(along, out, y0, y1, block): out from the lawn."""
        for u in range(-half, half + 1):
            post = (u + half) % 14 == 0
            put(u, 0, -1, 3, 'white_terracotta' if post else 'red_terracotta'); put(u, 0, 4, 4, 'orange_wool' if not post else 'white_terracotta')
            aisle = (u + half) % 28 in (13, 14)
            for k in range(15):
                yk = 3 + k; put(u, 1 + 2 * k, -1, yk, 'smooth_sandstone'); put(u, 2 + 2 * k, -1, yk, 'smooth_sandstone' if not aisle else 'smooth_quartz')
                if not aisle and rng.random() < .8: put(u, 2 + 2 * k, yk + 1, yk + 1, cloth[rng.integers(len(cloth))]); put(u, 2 + 2 * k, yk + 2, yk + 2, skin[rng.integers(len(skin))])
            put(u, 31, -1, 23, 'white_terracotta' if u % 7 else 'red_terracotta'); put(u, 31, 24, 24, 'orange_wool')
    for s in (-1, 1): stand(lambda u, o, y0, y1, b: g.box(s * (110 + o), y0, u, s * (110 + o), y1, u, b), 92)
    stand(lambda u, o, y0, y1, b: g.box(u, y0, 110 + o, u, y1, 110 + o, b), 84)
    # the pink wall and the split gate, carved in steps, with the red panels beside it
    for s in (-1, 1):
        a, b = sorted((s * 12, s * 108)); g.box(a, -1, -112, b, 9, -110, 'white_terracotta'); g.box(a, 10, -113, b, 10, -109, 'pink_terracotta'); a, b = sorted((s * 24, s * 44)); g.box(a, 0, -109, b, 7, -109, 'red_concrete'); g.box(a + 2, 2, -109, b - 2, 5, -109, 'red_terracotta')
        prof = [12, 12, 11, 12, 10, 10, 11, 8, 8, 9, 6, 6, 7, 4, 4, 2]
        for i, w in enumerate(prof):
            a, b = sorted((s * 8, s * (8 + w))); d = 3 if i < 14 else 2; g.box(a, -1 + i * 2, -111 - d, b, i * 2, -111 + d, 'white_terracotta' if i % 3 else 'pink_terracotta')
        g.box(s * 8, -1, -115, s * 8, 28, -107, 'red_concrete', 'solid')
        for yy in (4, 12, 20): a, b = sorted((s * 11, s * 14)); g.box(a, yy, -107, b, yy + 4, -107, 'red_terracotta', 'solid')
        g.box(s * 8 + s, 31, -111, s * 8 + s, 34, -111, 'white_terracotta')
    # the hall: white walls, red frames, thatch, the tower with the name of the tournament
    TH = S + 'palha_de_telhado'; TP = S + 'palha_podre'
    def thatch(x, z, w, d, y0, H, over=6):
        for i in range(H + 1):
            k = int(round((1 - i / H) ** .85 * 100)) / 100; a, b = w + over - int((1 - k) * (d + over) * .92), max(1, round((d + over) * k)); g.box(x - a, y0 + i, z - b, x + a, y0 + i, z + b, TH if i % 4 else TP)
    hz = -148; g.box(-66, -1, hz - 12, 66, 15, hz + 12, 'white_concrete'); g.box(-67, -1, hz - 13, 67, 1, hz + 13, 'stone_bricks')
    for x in range(-62, 63, 12):
        if abs(x) > 14: g.box(x - 3, 5, hz + 12, x + 3, 11, hz + 12, 'red_concrete'); g.box(x - 2, 6, hz + 12, x + 2, 10, hz + 12, 'light_blue_terracotta'); [g.box(x + q, 6, hz + 12, x + q, 10, hz + 12, 'red_concrete') for q in (-1, 1)]
    thatch(0, hz, 66, 12, 16, 17); g.box(-14, -1, hz + 9, 14, 30, hz + 17, 'white_concrete'); g.box(-15, 30, hz - 2, 15, 50, hz + 16, 'white_concrete'); thatch(0, hz + 8, 17, 10, 50, 15)
    g.fill((-5, 0, hz + 15), (5, 15, hz + 17), lambda X, Y, Z: (np.abs(X - .5) < 5) & ((Y < 10) | (np.hypot(X - .5, Y - 10) < 5)), 'black_concrete'); [g.box(q, 0, hz + 18, q, 12, hz + 18, 'red_concrete') for q in (-7, 7)]
    for i in range(3): g.box(-1 + i % 2, 66 + i * 3, hz + 7, 1 - i % 2, 68 + i * 3, hz + 9, 'white_terracotta')
    g.box(-54, 29, hz + 18, 54, 47, hz + 19, 'red_concrete'); g.box(-52, 31, hz + 20, 52, 45, hz + 20, 'white_concrete'); [g.box(q, 16, hz + 17, q + 1, 29, hz + 18, 'red_concrete') for q in (-50, -20, 19, 49)]
    for c, kan in enumerate(KANJI):                                                               # 天 下 一 武 道 会, the pixels of GNU Unifont
        for j, row in enumerate(kan):
            for i in range(16):
                if row >> (15 - i) & 1: g.set(-51 + c * 17 + i, 45 - j, hz + 21, 'black_concrete')
    # the curved banners, taller than the hall
    for s in (-1, 1):
        for k, (x, col) in enumerate(((58, 'pink_wool'), (66, 'yellow_wool'), (76, 'red_wool'), (86, 'yellow_wool'), (97, 'light_blue_wool'))):
            pts = bent([(s * x, -2, -122), (s * (x + 1), 50, -122), (s * (x + 4), 68, -122), (s * (x + 20), 62 - k * 2, -121)], 40)
            for i, p in enumerate(pts):
                e = pts[min(i + 1, len(pts) - 1)]; g.fill(np.minimum(p, e) - 2, np.maximum(p, e) + 2, lambda X, Y, Z: (cap((X - .5, Y - .5, Z - .5), p, e, .85) < 0) & (np.abs(Z + 121.5) < .6), 'spruce_planks')
                if i > 8: w = 3 + int(3 * math.sin(i / 40 * 3.1)); a, b = sorted((round(p[0]) + s, round(p[0]) + s * w)); g.box(a, round(p[1]) - 2, -122, b, round(p[1]) + 1, -122, col)
    for x in list(range(-100, -20, 9)) + list(range(22, 102, 9)): bush(x + int(rng.integers(-2, 3)), -119, rng.uniform(4.5, 7))
    for x, z in ((-94, -128), (-74, -166), (92, -130), (76, -168), (-52, -170), (50, -171), (-106, -150), (108, -152), (-150, -110), (152, -108), (0, -176), (-24, -172), (28, -174)): palm(L, x, z, int(rng.integers(34, 46)), rng.uniform(0, 6), rng.uniform(4, 9))
    # the island's town and its rocks behind the stands
    for _ in range(420):
        t = rng.uniform(0, 6.283); q = rng.uniform(166, 196); x, z = round(math.cos(t) * q), round(math.sin(t) * q)
        if z < -100 and abs(x) < 112 or abs(x) < 150 and abs(z) < 118 or z > 0 and z < 150 and abs(x) < 100: continue
        if g.get(x, L.at(x, z) + 1, z) or g.get(x + 6, L.at(x, z) + 3, z + 6) or g.get(x - 6, L.at(x, z) + 3, z - 6): continue
        k = rng.random(); y0 = L.at(x, z)
        if k < .4: house(g, x, z, 16, 16, y0, int(rng.integers(28, 72)), rng.choice(['white_concrete', 'smooth_quartz', 'light_gray_concrete']), 'cyan_terracotta', (4, 2, 5, 3), shell=None)
        elif k < .55: g.box(x - 3, y0, z - 3, x + 3, y0 + 30, z + 3, 'white_concrete'); g.fill((x - 13, y0 + 24, z - 13), (x + 13, y0 + 50, z + 13), lambda X, Y, Z: (X - x) ** 2 + ((Y - y0 - 37) * 1.25) ** 2 + (Z - z) ** 2 < 150, lambda X, Y, Z, ax: np.where(np.floor(np.broadcast_to(Y, np.broadcast_shapes(X.shape, Y.shape, Z.shape))) % 7 < 3, g.id('light_blue_terracotta'), g.id('smooth_quartz')))
        elif k < .8: palm(L, x, z, int(rng.integers(24, 38)), rng.uniform(0, 6), rng.uniform(3, 8))
        else: bush(x, z, rng.uniform(6, 9), y0)
    core_solid(g, (S + 'folhas_da_folha[persistent=true]', S + 'folhas_da_folha_clara[persistent=true]'), 'green_concrete')
    v, m = end(L, universo='dragonball', personagem='Kuririn', lugar='Torneio de Artes Marciais', nome='Torneio de Artes Marciais',
               canon='O Torneio de Artes Marciais na Ilha Papaya: o ringue de lajes com a borda azul, o portão partido, o salão de telhado de palha com a placa, as bandeiras curvas e as arquibancadas cheias.',
               ceu=['#075f86', '#9fe0de'], neblina=[170, 460], camLado=[58, 46, 92], tints=dict(grass=(118, 204, 74), foliage=(70, 160, 60), water=(63, 150, 220)))
    m['R'] = rt; return v, m

# ---- Goku -------------------------------------------------------------------------------------------------------------
def kaioh():
    rp, r0, B = 92, 66, 84; W = r0 + B                                                        # a ball with its top pressed flat: flat out to r0, then the curve of radius B
    g = Grid((-W - 26, -2 * B - 26, -W - 26), (W + 26, 66, W + 26), 9360); rng = g.rng; GR, RD, HO, HL = (S + b for b in ('kaioh_grama', 'kaioh_lajota', 'kaioh_casa', 'kaioh_casa_clara'))
    LOW = 1.35                                                                                # the under side is shorter: whole, the ball pushed the fight's ceiling out of the world (256)
    def d(X, Y, Z): y = Y - .5 + B; return np.hypot(np.maximum(np.hypot(X, Z) - r0, 0), np.where(y < 0, y * LOW, y)) - B - .5
    def surf(x, z): q = max(0, math.hypot(x, z) - r0); return int(math.floor(-B + math.sqrt(max(0, B * B - q * q)) + .5)) if q < B else -B
    def way(X, Y, Z): return X * .20 + Z * .93 + (Y + B) * .06 - 8.
    beds = [('dirt', 3), ('stone', 5), ('andesite', 4), ('stone', 8), ('tuff', 6), ('deepslate', 60)]; col = np.array([g.id(b) for b, n in beds for _ in range(n)])
    def mat(X, Y, Z, ax):
        q = d(X, Y, Z); w = way(X, Y, Z); v = col[np.clip((-q - 1.4).astype(int), 0, len(col) - 1)]
        row = np.floor((w + 8.2) / 4.1); along = np.arctan2(np.hypot(X, Z) * np.sign(X * .93 - Z * .2), Y + B) * B + row * 3.4; along = np.where(np.hypot(X, Z) < r0, X * .93 - Z * .2 + row * 3.4, along + r0 * np.sign(along) * .3)
        slab = ((w + 8.2) % 4.1 < .95) | (along % 7 < .95); s = np.where(np.abs(w) < 8.2, np.where(slab, g.id('light_blue_terracotta'), g.id('white_concrete')), np.where(np.abs(w) < 9.4, g.id('purpur_block'), g.id(GR))); return np.where(q > -1.45, s, v)
    top = np.vectorize(surf)
    def f(X, Y, Z):
        q = d(X, Y, Z); r = np.hypot(X, Z); near = (r < rp + 7) & (Y > -B); return (q < 0) & ((q > -5) | near & (Y > -52))
    g.fill((-W - 1, -2 * B - 1, -W - 1), (W + 1, 1, W + 1), f, mat)
    xs = np.arange(-rp - 7, rp + 8); XX, ZZ = np.meshgrid(xs, xs, indexing='ij'); H = top(XX + .5, ZZ + .5); H = np.where(np.hypot(XX + .5, ZZ + .5) < rp + 7, H, 99); lo = g.lo
    for x, z, y in zip(XX[H < 99], ZZ[H < 99], H[H < 99]):
        i, k = x - lo[0], z - lo[2]; g.a[i, y - 45 - lo[1]:y - 41 - lo[1], k] = g.id('bedrock'); s = g.a[i, :y - 45 - lo[1], k]; keep = s != 0; s[:] = np.where(keep & (np.arange(s.size) + lo[1] < -B), s, 0)
    # the round house: orange courses, pale spiral cap, arched door, the antenna
    hx, hz = -36, -62; y0 = 1; q0 = 23
    def dome(X, Y, Z): return (np.hypot(X - hx, Z - hz) / q0) ** 2 + (np.maximum(Y - y0, 0) / 25) ** 2
    def dm(X, Y, Z, ax): y = np.floor(np.broadcast_to(Y, np.broadcast_shapes(X.shape, Y.shape, Z.shape))); return np.where(y - y0 > 18, np.where((y % 2 == 0) & (y < 25), g.id('white_terracotta'), g.id(HL)), np.where(y - y0 == 18, g.id('orange_terracotta'), g.id(HO)))
    g.fill((hx - 24, -7, hz - 24), (hx + 24, 28, hz + 24), lambda X, Y, Z: (dome(X, Y, Z) < 1) & ((dome(X, Y, Z) > .84) | (Y < y0 + 1)), dm)
    g.fill((hx - 26, -9, hz - 26), (hx + 26, 2, hz + 26), lambda X, Y, Z: (np.hypot(X - hx, Z - hz) < 24.6) & (np.hypot(X - hx, Z - hz) > 22.2), HL, 'air')
    for ang, wd, y1, y2, doorway in ((math.radians(75), 4.6, 1, 11, True), (math.radians(20), 3.1, 8, 12, False), (math.radians(135), 3.1, 8, 12, False), (math.radians(195), 3.1, 8, 12, False), (math.radians(-60), 3.1, 8, 12, False)):
        ca, sa = math.cos(ang), math.sin(ang)
        def side(X, Z): return -(X - hx) * sa + (Z - hz) * ca, (X - hx) * ca + (Z - hz) * sa
        def arch(X, Y, Z, e): u, w = side(X, Z); return (w > 13) & (w < 27) & (np.abs(u) < wd + e) & ((Y < y2) & (Y > y1 + 1 - e) | (np.hypot(u, Y - y2) < wd + e))
        g.fill((hx - 26, 0, hz - 26), (hx + 26, 20, hz + 26), lambda X, Y, Z: arch(X, Y, Z, 1.2), 'purpur_block', 'solid'); g.fill((hx - 26, 1, hz - 26), (hx + 26, 20, hz + 26), lambda X, Y, Z: arch(X, Y, Z, 0), None if doorway else 'blue_terracotta', 'solid')
    for u, k in ((-5, 11), (4, 7)): g.box(hx + u, 24, hz, hx + u, 25 + k, hz, 'smooth_quartz')
    g.box(hx - 8, 2, hz - 8, hx - 3, 3, hz - 5, 'red_wool'); g.box(hx + 3, 2, hz - 9, hx + 6, 4, hz - 8, 'oak_planks')
    # the garage: half a barrel with its pale double door
    ux, uz, ul, ur = 14, -70, 15, 14
    g.fill((ux - ul, -7, uz - ur), (ux + ul, ur + 1, uz + ur), lambda X, Y, Z: (np.hypot(Z - uz, np.maximum(Y - 1, 0)) < ur) & ((np.hypot(Z - uz, np.maximum(Y - 1, 0)) > ur - 1.7) | (Y < 2) | (np.abs(X - ux - .5) > ul - .9)), lambda X, Y, Z, ax: np.where(np.hypot(Z - uz, np.maximum(Y - 1, 0)) < ur - 1.8, g.id(HL), np.where(np.floor(np.broadcast_to(X, np.broadcast_shapes(X.shape, Y.shape, Z.shape))) % 7 == 0, g.id('orange_terracotta'), g.id(HO))))
    g.box(ux + ul, 1, uz - 7, ux + ul, 9, uz + 6, 'purpur_block'); g.box(ux + ul, 1, uz - 6, ux + ul, 8, uz + 5, 'white_concrete'); g.box(ux + ul, 1, uz - 1, ux + ul, 8, uz, 'light_gray_concrete')
    # the well and the red car that goes round the planet
    wx, wz = 20, -36; g.fill((wx - 5, 1, wz - 5), (wx + 5, 3, wz + 5), lambda X, Y, Z: (np.hypot(X - wx, Z - wz) < 4) & (np.hypot(X - wx, Z - wz) > 2.4), 'light_gray_concrete')
    kx, kz = 52, -4; kz = round((8 - kx * .2 - B * .06) / .93); g.box(kx - 5, 2, kz - 2, kx + 5, 3, kz + 2, 'red_concrete'); g.box(kx - 2, 4, kz - 2, kx + 3, 4, kz + 2, 'red_concrete'); g.box(kx - 1, 4, kz - 1, kx + 2, 4, kz + 1, 'spruce_planks'); g.box(kx - 3, 4, kz - 2, kx - 3, 5, kz + 2, 'light_blue_stained_glass')
    for u in (-4, 3):
        for w in (-3, 3): g.box(kx + u, 1, kz + w, kx + u + 1, 2, kz + w, 'black_concrete')
    # round trees: some on the lawn, others sticking out of the planet's sides
    LV = [S + b + '[persistent=true]' for b in ('folhas_da_folha_clara', 'folhas_da_folha', 'folhas_da_folha_escura')]
    def tree(p, n, s, k):
        p, n = np.array(p, float), np.array(n, float); n /= np.linalg.norm(n); e = p + n * k; g.fill(np.minimum(p - n * 2, e) - 3, np.maximum(p, e) + 3, lambda X, Y, Z: cap((X, Y, Z), p - n * 2, e, 1.9, 1.2) < 0, 'dark_oak_wood')
        u = np.cross(n, (.3, .2, .9)); u /= np.linalg.norm(u); w = np.cross(n, u); t0 = rng.uniform(0, 6); lobes = [(e + n * s * .75, s)] + [(e + (u * math.cos(t) + w * math.sin(t)) * s * .85 + n * s * rng.uniform(.2, .7), s * rng.uniform(.6, .78)) for t in t0 + np.arange(5) * 1.256]
        def lf(X, Y, Z, ax):
            b = np.full(np.broadcast_shapes(X.shape, Y.shape, Z.shape), -9.); 
            for c, q in lobes: i = ((X - c[0]) ** 2 + (Y - c[1]) ** 2 + (Z - c[2]) ** 2) < q * q; b = np.where(i, np.maximum(b, ((X - c[0]) * n[0] + (Y - c[1]) * n[1] + (Z - c[2]) * n[2]) / q), b)
            return np.where(b > .42, g.id(LV[0]), np.where(b > -.25, g.id(LV[1]), g.id(LV[2])))
        g.fill(e - s * 2.2, e + s * 2.4, lambda X, Y, Z: np.any([((X - c[0]) ** 2 + (Y - c[1]) ** 2 + (Z - c[2]) ** 2) < q * q for c, q in lobes], axis=0), lf, 'air')
    for x, z, s, k in ((-74, -46, 9, 10), (48, -72, 9, 10), (-6, -94, 7, 8), (70, -40, 8, 9), (-68, 12, 7.5, 8), (54, 44, 7.5, 9), (-42, 56, 7, 8), (18, 70, 6.5, 8), (40, -24, 5.5, 7), (-16, 46, 5, 6)): tree((x, surf(x, z) + 1, z), (0, 1, 0), s, k)
    for az, el in ((.4, 20), (1.5, -5), (2.6, 24), (3.7, -20), (4.6, 12), (5.6, -30), (.9, -50), (3.1, -62), (5.1, -58)):
        e = math.radians(el); c, s = math.cos(az), math.sin(az); tree(((r0 + B * math.cos(e)) * c, -B + B * math.sin(e) / (LOW if e < 0 else 1), (r0 + B * math.cos(e)) * s), (math.cos(e) * c, math.sin(e), math.cos(e) * s), 9, 9)
    core_solid(g, LV, 'green_concrete')
    # flowers here and there on the lawn
    for _ in range(260):
        x, z = (int(t) for t in rng.integers(-104, 105, 2)); y = surf(x + .5, z + .5)
        if math.hypot(x, z) < 104 and g.get(x, y, z) == GR and g.get(x, y + 1, z) is None: g.set(x, y + 1, z, rng.choice(['white_tulip', 'pink_tulip', 'oxeye_daisy']))
    m = dict(universo='dragonball', personagem='Goku', lugar='Planeta do Senhor Kaioh', nome='Planeta do Senhor Kaioh', canon='O planetinha do Senhor Kaioh, onde o Goku treina: a bola verde com a estrada de lajotas dando a volta, a casa redonda e a garagem laranja, o carro vermelho e as árvores de copa redonda, boiando no céu rosa em cima das nuvens amarelas.',
             R=rp, raioFixo=True, altura=80, fundo=True, aberto=True, queda=-56, jogador=[0, 1, 30], desafiante=[0, 1, -26], camLado=[96, 70, 150], camCima=[.5, 190, 150], ceu=['#e58ad0', '#fbbfd2'], neblina=[190, 480], tints=dict(grass=(138, 206, 72), foliage=(90, 180, 70), water=(63, 118, 228)))
    return g.to_vox(), m

ESFERAS = dict(freeza=namek, vegeta=gizard, piccolo=ermo, kame=ilha, kuririn=torneio, goku=kaioh)
