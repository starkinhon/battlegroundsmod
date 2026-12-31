"""Five fights in the very place where the story has them (Stark 2026-12-30: "toda arena você vai fazer inspirado na região
de verdade do anime ou do mangá, bem parecido mesmo", only larger, with things to break in the middle, spaced so there is
room to move, and floor to destroy below). All share the same bones: a flat circle of radius 110, 41 solid blocks over
bedrock, obstacles some 34 blocks apart and the scenery standing outside the invisible wall.

  praca     Gojo     the middle of Shinjuku, under the metropolitan towers: plaza, avenues, neon signs (manga, chapter 225 on)
  apagada   Sukuna   Shibuya after his domain: the wiped ground, the street cut clean, the sliced buildings round it
  planeta   Bills    his own planet: teal meadow, violet woods, the lake and the giant bare tree
  guerra    Madara   the desert of stone pillars where he meets the Alliance, the fallen meteorite behind
  io        Saitama  Io, Jupiter's moon, where he fights Garou: sulphur plains under the Great Red Spot"""
import math
import numpy as np
from grid import Grid, fbm, cap, bent

R, FLAT, DEEP, EXT = 110, 118, 42, 212
O = np.array([0.])

class Land:
    """The ground of an arena: heights h(x, z), one top block per column, beds of rock below and bedrock under the fight."""
    def __init__(self, seed, high=150, deep=DEEP):
        """deep: how far down the grid goes, for land that falls away outside the fight (the fight's bedrock stays at DEEP)."""
        self.g = Grid((-EXT, -deep - 1, -EXT), (EXT, high, EXT), seed); self.seed = seed
        self.xs = np.arange(-EXT, EXT + 1) + .5; self.X, self.Z = np.meshgrid(self.xs, self.xs, indexing='ij')
        self.r = np.hypot(self.X, self.Z); self.a = np.arctan2(self.Z, self.X)
    def n(self, scale, octaves, k):
        return fbm(self.xs, O, self.xs, scale, octaves, self.seed + k)[:, 0, :]
    def slope(self, to, start=FLAT):
        t = np.clip((self.r - start) / (to - start), 0, 1); return t * t * (3 - 2 * t)
    def ids(self, *pairs, base):
        """Block of every column: base, then (mask, block) one over the other."""
        out = np.full(self.r.shape, self.g.id(base), np.uint16)
        for m, b in pairs: out = np.where(m, self.g.id(b), out)
        return out
    def lay(self, h, top, beds, reach=206, base=0):
        """beds: [(block, thickness)...] from the top down; the last one goes on to the bottom. Outside the fight the ground is a
        crust 8 thick; base: solid down to there instead, for what digs that far out."""
        g = self.g; self.h = h = h.astype(int); y = np.arange(g.lo[1], max(1, int(h.max()) + 1))[None, :, None]; H = h[:, None, :]; rr = self.r[:, None, :]
        col = [b for b, n in beds for _ in range(n)]; lay = np.array([g.id(b) for b in col])
        m = (y <= H) & (y >= np.where(rr <= FLAT + 3, -DEEP, np.minimum(H - 7, base) if base else H - 7)) & (rr < reach)
        w = (fbm(self.xs, O, self.xs, 30, 2, self.seed + 50)[:, 0, :][:, None, :] * 3).astype(int)
        k = np.clip(H - y - 1 + np.where(H - y > 3, w, 0), 0, len(col) - 1); v = lay[k]
        v = np.where(y == H, top[:, None, :], v); v = np.where((y == -DEEP) & (rr <= FLAT + 3), g.id('bedrock'), v)
        g.a[:, :y.size, :] = np.where(m, v, 0).astype(np.uint16)
    def at(self, x, z):
        return int(self.h[int(np.clip(x + EXT, 0, 2 * EXT)), int(np.clip(z + EXT, 0, 2 * EXT))])
    def strew(self, mask, chance, block):
        """A small plant on top of the columns of the mask."""
        i, k = np.nonzero(mask & (self.r < 200) & (self.g.rng.random(self.r.shape) < chance)); y = self.h[i, k] + 1 - self.g.lo[1]
        ok = self.g.a[i, y, k] == 0; self.g.a[i[ok], y[ok], k[ok]] = self.g.id(block)

def spots(rng, step, jitter, clear=22, edge=12, lane=(9, 40)):
    """Places for the obstacles: a loose hexagonal net, nothing near the middle nor against the wall."""
    out = []
    for k in range(-5, 6):
        for i in range(-5, 6):
            x = (i + .5 * (k % 2)) * step + rng.uniform(-jitter, jitter); z = k * step * .87 + rng.uniform(-jitter, jitter)
            if clear < math.hypot(x, z) < R - edge and not (abs(x) < lane[0] and abs(z) < lane[1]): out.append((x, z))
    return out

def house(g, x, z, w, d, y0, h, wall, win, pat=(4, 2, 5, 3), cut=None, shell=2, roof='smooth_stone', dark='gray_concrete'):
    """A block of flats or a tower: walls with a net of windows (every pat[0] blocks pat[1] wide, every pat[2] pat[3] tall).
    cut(x, y, z): what is left of it. shell None: full inside, floors showing where it was sliced."""
    pu, wu, py, wy = pat; W, D, F, K, B = (g.id(b) for b in (wall, win, roof, dark, wall)); inside = lambda X, Z, s: (np.abs(X - x) < w / 2 - s) & (np.abs(Z - z) < d / 2 - s)
    def f(X, Y, Z):
        m = np.True_
        if shell: m = ~(inside(X, Z, shell) & (Y < y0 + h - 2))
        return (m & cut(X, Y, Z)) if cut else m
    def mat(X, Y, Z, ax):
        ex = np.abs(np.abs(X - x) - w / 2) < 1; ez = np.abs(np.abs(Z - z) - d / 2) < 1
        u = np.where(ez, np.floor(X - x + w / 2), np.floor(Z - z + d / 2)).astype(int); span = np.where(ez, w, d); v = np.floor(Y - y0).astype(int)
        o = (u % pu >= 1) & (u % pu < 1 + wu) & (u > 0) & (u < span - 1) & (v % py >= 1) & (v % py < 1 + wy) & (v < h - 3) & ~(ex & ez)
        r = np.where(ex | ez, np.where(o, D, W), np.where(v % py == 0, F, K)); return np.where(v >= h - 1, F, r)
    g.fill((x - w / 2, y0, z - d / 2), (x + w / 2 - 1, y0 + h - 1, z + d / 2 - 1), f, mat)

def end(L, **m):
    base = dict(R=R, raioFixo=True, altura=90, fundo=True, aberto=True, queda=-48, jogador=[0, 1, 28], desafiante=[0, 1, -28], camLado=[84, 44, 92], camCima=[.5, 130, 96])
    base.update(m); return L.g.to_vox(), base

# ---- Gojo -------------------------------------------------------------------------------------------------------------
def _face(g, x, z, w, d):
    """Draws on the side of a building that looks at the middle: put(u0, u1, y0, y1, out0, out1, block)."""
    alongz = abs(x) > abs(z)
    def put(u0, u1, y0, y1, o0, o1, b):
        if alongz:
            p = lambda o: x - w // 2 - o if x > 0 else x + w // 2 - 1 + o
            a, c = sorted((p(o0), p(o1))); g.box(a, y0, z + u0, c, y1, z + u1, b)
        else:
            p = lambda o: z - d // 2 - o if z > 0 else z + d // 2 - 1 + o
            a, c = sorted((p(o0), p(o1))); g.box(x + u0, y0, a, x + u1, y1, c, b)
    return put, (d if alongz else w)

NEON = (('red_concrete', 'white_concrete'), ('yellow_concrete', 'red_concrete'), ('blue_concrete', 'white_concrete'), ('magenta_concrete', 'white_concrete'),
        ('white_concrete', 'red_concrete'), ('lime_concrete', 'white_concrete'), ('orange_concrete', 'white_concrete'), ('light_blue_concrete', 'white_concrete'), ('white_concrete', 'blue_concrete'))

def _sign(put, rng, u, y0, h, wide=4):
    """An upright shop sign standing out of the front, with rows of strokes for the letters."""
    b, t = NEON[rng.integers(len(NEON))]; put(u, u + 1, y0, y0 + h - 1, 1, wide, b)
    for y in range(y0 + 1, y0 + h - 3, 4):
        for k in range(3):
            for o in range(2, wide):
                if rng.random() < .62: put(u, u + 1, y + k, y + k, o, o, t)

def _screen(put, u0, u1, y0, y1, kind):
    """A giant screen: dark frame and a plain moving-colours picture."""
    put(u0 - 1, u1 + 1, y0 - 1, y1 + 1, 1, 1, 'black_concrete'); W, H = u1 - u0 + 1, y1 - y0 + 1
    for i in range(W):
        for j in range(H):
            s, t = i / W, j / H
            if kind == 0: c = 'yellow_concrete' if math.hypot((s - .5) * W, (t - .42) * H) < H * .27 else ('purple_concrete', 'magenta_concrete', 'pink_concrete', 'orange_concrete')[min(3, int((1 - t) * 4))] if t > .3 else ('blue_concrete', 'light_blue_concrete')[(i // 3 + j) % 2]
            elif kind == 1: c = ('light_blue_concrete', 'cyan_concrete', 'blue_concrete', 'purple_concrete', 'magenta_concrete')[int((s * 1.6 + t + .12 * math.sin(s * 9)) * 4) % 5]
            else: c = 'white_concrete' if abs(t - .5) < .13 and .15 < s < .85 and i % 4 else 'red_concrete'
            put(u0 + i, u0 + i, y0 + j, y0 + j, 2, 2, c)

STYLES = (('smooth_quartz', 'cyan_terracotta', (4, 2, 5, 3)), ('light_gray_concrete', 'light_blue_terracotta', (3, 2, 5, 4)), ('white_concrete', 'gray_concrete', (5, 4, 5, 2)), ('bricks', 'cyan_terracotta', (4, 2, 5, 3)),
          ('gray_concrete', 'packed_ice', (3, 2, 5, 4)), ('smooth_sandstone', 'gray_concrete', (4, 2, 5, 3)), ('clay', 'packed_ice', (4, 3, 6, 5)), ('polished_diorite', 'black_concrete', (5, 3, 6, 3)), ('brown_terracotta', 'light_gray_concrete', (4, 2, 5, 3)))

def _block(g, rng, x, z, w, d, h, style, signs=2, screen=None, floors=False):
    """A building of the big city: shop windows at the foot, net of windows, machines on the roof, signs on the front."""
    wall, win, pat = STYLES[style % len(STYLES)]; py = pat[2]; h = h // py * py + 1
    if floors:
        x0, z0 = x - w // 2, z - d // 2; house(g, x, z, w, d, 1, h, wall, win, pat, shell=1)
        for y in range(1 + py, h - 1, py): g.box(x0 + 1, y, z0 + 1, x0 + w - 2, y, z0 + d - 2, 'smooth_stone')
    else: house(g, x, z, w, d, 1, h, wall, win, pat, shell=None)
    put, W = _face(g, x, z, w, d); a = -(W // 2); b = a + W - 1
    aw = NEON[rng.integers(len(NEON))][0]; put(a + 1, b - 1, 1, 3, 0, 0, 'packed_ice'); put(a, b, 5, 6, 1, 1, aw)
    for u in range(a + 1, b, 5): put(u, u, 1, 4, 0, 0, wall)
    x0, z0 = x - w // 2, z - d // 2                                                             # the roof
    for (p, q, s, t) in ((x0, z0, x0 + w - 1, z0), (x0, z0 + d - 1, x0 + w - 1, z0 + d - 1), (x0, z0, x0, z0 + d - 1), (x0 + w - 1, z0, x0 + w - 1, z0 + d - 1)): g.box(p, h + 1, q, s, h + 1, t, wall)
    g.box(x - 3, h + 1, z - 3, x + 1, h + 4, z + 1, 'light_gray_concrete'); g.box(x + 3, h + 1, z + 2, x + 4, h + 2, z + 4, 'iron_block')
    top = min(h - 3, 46)
    if screen is not None:
        k = min(W - 6, 22) // 2; _screen(put, -k, k - 1, max(9, min(h - 20, 20)), max(9, min(h - 20, 20)) + min(13, k + 3), screen)
    for i in range(signs):
        u = a + 1 if i % 2 == 0 else b - 2; k = int(rng.integers(9, 18)); y = 8 + (i // 2) * 20
        if y + k < top + 4: _sign(put, rng, u, y, k)
    if signs > 1 and rng.random() < .5:                                                         # the board on the roof
        c, t = NEON[rng.integers(len(NEON))]; put(a + 2, b - 2, h + 2, h + 8, -1, -1, c); put(a + 4, b - 4, h + 4, h + 6, -1, 0, t)
        for u in (a + 3, b - 3): put(u, u, h + 1, h + 1, -1, -1, 'iron_block')

def praca():
    L = Land(9210, 150); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a
    AX, AZ = np.abs(X), np.abs(Z)
    # the round plaza of slabs, the road that goes round it, four avenues with their crossings
    ring = np.abs((r % 12) - 6) > 5.3; per = np.maximum(12, np.round(r / 12) * 8); ray = np.abs(((a / (2 * math.pi) * per) % 1) - .5) * r * 2 * math.pi / per > np.maximum(r * math.pi / per - .7, 0)
    plaza = r < 34; loop = (r >= 36) & (r < 54); av = (np.minimum(AX, AZ) < 11) & (r >= 36); outer = (np.maximum(AX, AZ) > 116) & ~av; road = loop | av
    lane = lambda c, l: (np.abs(c) < .8) & (l % 12 < 7)
    zebra = av & (r > 57) & (np.maximum(AX, AZ) < 66) & (np.minimum(AX, AZ) % 4 < 2)
    paint = (av & (r > 70) & (lane(X, AZ) & (AX < AZ) | lane(Z, AX) & (AZ < AX))) | (np.abs(r - 45) < .7) & (((a / (2 * math.pi) * 36) % 1) < .55) | zebra
    walk = ((X.astype(int) % 6 == 0) | (Z.astype(int) % 6 == 0))
    yellow = ~road & ~plaza & (np.abs(np.minimum(AX, AZ) - 13) < .8) & (r > 54)
    top = L.ids((walk, 'stone'), (yellow, 'yellow_terracotta'), ((r >= 34) & (r < 56) & ~loop & ~av, 'polished_andesite'), (plaza, 'smooth_stone'), (plaza & (ring | ray & (r > 7)), 'polished_andesite'),
                (road, 'gray_concrete'), (road & (L.n(16, 3, 1) > .57), 'cyan_terracotta'), (paint, 'white_concrete'), base='smooth_stone')
    L.lay(np.zeros(r.shape), top, [('smooth_stone', 2), ('stone', 6), ('andesite', 5), ('gravel', 1), ('stone', 8), ('tuff', 8), ('deepslate', 12)], 211)
    # the plaza keeps its square pillars and cone trees
    for deg in (45, 135, 225, 315):
        x, z = round(28 * math.cos(math.radians(deg))), round(28 * math.sin(math.radians(deg)))
        g.box(x - 3, 1, z - 3, x + 3, 1, z + 3, 'smooth_stone'); g.box(x - 2, 1, z - 2, x + 2, 1, z + 2, 'grass_block')
        g.fill((x - 4, 2, z - 4), (x + 4, 14, z + 4), lambda X, Y, Z: np.hypot(X - x - .5, Z - z - .5) < (14.5 - Y) * .27 + .3, 'spruce_leaves[persistent=true]'); g.box(x, 2, z, x, 11, z, 'spruce_log')
    # the buildings to bring down, three in every corner of the city, at least 18 blocks from each other
    n = 0
    for sx in (-1, 1):
        for sz in (-1, 1):
            for (x, z, w, h) in ((32, 68, 14, 31), (68, 32, 14, 36), (70, 68, 16, 46)):
                x, z = sx * (x + int(rng.integers(-1, 2))), sz * (z + int(rng.integers(-1, 2)))
                _block(g, rng, x, z, w, w, h + int(rng.integers(-1, 3)) * 5, n * 2 + (sx > 0), signs=2, screen=(n // 3) % 3 if n % 3 == 2 else None, floors=True); n += 1
    # lamps and traffic lights at the corners of the avenues
    for s in (-1, 1):
        for t in (-1, 1):
            for d in (58, 88):
                for x, z, ux, uz in ((s * 13, t * d, -s, 0), (t * d, s * 13, 0, -s)):
                    g.box(x, 1, z, x, 11, z, 'gray_concrete'); a0, a1 = sorted((x, x + ux * 4)); b0, b1 = sorted((z, z + uz * 4)); g.box(a0, 11, b0, a1, 11, b1, 'gray_concrete')
                    x, z = x + ux * 4, z + uz * 4
                    if d == 58:
                        for y, c in ((10, 'red_concrete'), (9, 'yellow_concrete'), (8, 'lime_concrete')): g.box(x, y, z, x, y, z, c)
                    else: g.box(x, 10, z, x, 10, z, 'sea_lantern')
    # the red gate of Kabukicho over the south avenue
    for s in (-1, 1): g.box(s * 13 - 1, 1, 96, s * 13 + 1, 17, 98, 'red_concrete')
    g.box(-14, 18, 96, 14, 19, 98, 'red_concrete'); g.box(-11, 13, 97, 11, 17, 97, 'red_concrete'); g.box(-9, 14, 96, 9, 16, 98, 'white_concrete')
    for k in range(-8, 9, 4):
        g.box(k, 14, 95, k + 1, 16, 95, 'red_concrete'); g.box(k, 14, 99, k + 1, 16, 99, 'red_concrete')
    # the metropolitan government building closes the north avenue: base and two towers with their notched crowns
    p = 'clay'; fins = (3, 1, 6, 5)
    house(g, 0, -176, 108, 34, 1, 62, p, 'cyan_terracotta', fins)
    for s in (-1, 1):
        house(g, s * 36, -176, 34, 34, 62, 50, p, 'cyan_terracotta', fins); house(g, s * 36 - 9, -176, 12, 26, 111, 20, p, 'cyan_terracotta', fins); house(g, s * 36 + 9, -176, 12, 26, 111, 20, p, 'cyan_terracotta', fins)
        g.box(s * 36 - 13, 20, -160, s * 36 + 12, 58, -159, 'cyan_terracotta', 'solid')
        for k in range(-12, 13, 5): g.box(s * 36 + k, 18, -159, s * 36 + k + 1, 60, -158, p)
    # the cocoon tower: a dark glass bud wrapped in white ribbons
    cx, cz, ch = 134, -96, 122
    def bud(Y): return 19 * np.sqrt(np.clip(1 - ((Y - 46) / 82) ** 2, 0, 1))
    def ribbon(X, Y, Z, ax):
        t = np.arctan2(Z - cz, X - cx) / (2 * math.pi) * 9; u = np.abs(((t + Y / 34) % 1) - .5) > .37; w = np.abs(((t - Y / 34) % 1) - .5) > .37
        return np.where(u | w, g.id('white_concrete'), np.where(np.floor(Y) % 4 == 0, g.id('light_gray_concrete'), g.id('cyan_terracotta')))
    g.fill((cx - 20, 1, cz - 20), (cx + 20, ch, cz + 20), lambda X, Y, Z: np.hypot(X - cx, Z - cz) < bud(Y), ribbon)
    # the raised railway on the west, with the green-striped train
    g.box(-129, 11, -150, -118, 12, 150, 'light_gray_concrete')
    for x in (-129, -118): g.box(x, 13, -150, x, 14, 150, 'smooth_stone')
    for z in range(-144, 150, 16):
        if abs(z) > 12: g.box(-127, 1, z - 1, -120, 10, z + 1, 'light_gray_concrete')
    for c in range(-3, 3):
        z = c * 21 + 8; g.box(-126, 14, z, -121, 19, z + 19, 'white_concrete'); g.box(-126, 15, z, -121, 15, z + 19, 'lime_concrete'); g.box(-125, 13, z + 2, -122, 13, z + 17, 'gray_concrete')
        for k in range(z + 1, z + 18, 5): g.box(-126, 16, k, -121, 18, k + 2, 'black_concrete')
    # the city all round, street by street, higher behind
    m = 0
    for i in range(-6, 7):
        for k in range(-6, 7):
            if not i or not k: continue
            x, z = (int(math.copysign(abs(t) * 32 - 4, t)) for t in (i, k)); w, d = (int(rng.integers(12, 14)) * 2 for _ in 'xz')
            near = math.hypot(max(0, abs(x) - w / 2), max(0, abs(z) - d / 2)); q = math.hypot(x, z)
            if near < 115 or q > 192: continue
            if z < -140 and abs(x) < 72 or math.hypot(x - cx, z - cz) < 34 or x < 0 and -146 < x < -100: continue
            h = int(34 + (near - 112) * .62 + rng.integers(0, 32)); front = near < 135
            _block(g, rng, x, z, w, d, min(h, 112), m * 5 + i, signs=int(rng.integers(3, 6)) if front else 0, screen=m % 3 if front and m % 4 == 1 else None); m += 1
    return end(L, universo='jujutsu', personagem='Gojo', lugar='Shinjuku', nome='Praça de Shinjuku',
               canon='O centro de Shinjuku, debaixo das torres do governo, com letreiros, telões e a linha do trem: onde o Gojo e o Sukuna começam a luta dos mais fortes.',
               ceu=['#6fa6e0', '#9cc4e8'], neblina=[170, 460], camLado=[84, 62, 60], tints=dict(grass=(120, 160, 90), foliage=(84, 130, 62), water=(63, 118, 228)))

# ---- Sukuna -----------------------------------------------------------------------------------------------------------
def apagada():
    L = Land(9220, 130); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a
    n1, n2, n3 = L.n(26, 3, 1), L.n(9, 3, 2), L.n(44, 3, 3)
    # the wiped ground; the street that comes from the south ends in one clean stroke
    edge = 34 + X * .35; road = (np.abs(X) < 17) & (Z > edge); walk = (np.abs(X) < 23) & (Z > edge) & ~road
    out = r > FLAT + 4; zebra = road & (Z > edge + 9) & (Z < edge + 21) & (np.floor(X / 3) % 2 == 0)
    ember = np.abs(L.n(30, 2, 4)) < .012
    top = L.ids((n2 > .25, 'tuff'), (n2 < -.3, 'smooth_basalt'), (n1 > .42, 'gray_concrete'), (ember & (r > 40), 'magma_block'), (out, 'polished_andesite'), (road, 'gray_concrete'), (walk, 'smooth_stone'),
                (road & (np.abs(X) < .8) & (Z % 11 < 6), 'white_concrete'), (road & (np.abs(np.abs(X) - 14.5) < .8), 'white_concrete'), (zebra, 'white_concrete'), base='andesite')
    L.lay(np.zeros(r.shape), top, [('tuff', 2), ('stone', 5), ('smooth_basalt', 4), ('stone', 8), ('tuff', 8), ('deepslate', 14)], 211)
    kinds = (('light_gray_concrete', 'black_concrete'), ('clay', 'gray_concrete'), ('stone_bricks', 'black_concrete'), ('cyan_terracotta', 'gray_concrete'), ('polished_diorite', 'black_concrete'))
    def slash(x, z, y, kx, kz, y2=None, k2=0):
        def f(X, Y, Z):
            m = Y < y + (X - x) * kx + (Z - z) * kz
            if y2: m = m & (np.abs(Y - y2 - (X - x) * k2) > .8)         # a second stroke, thin, that went through
            return m
        return f
    # in the middle: what is left of the buildings, sliced slanted, wide apart
    for i, (x, z) in enumerate(spots(rng, 38, 4, 26, 15)):
        if abs(x) < 30 and z > 30: continue
        w, d, h = (int(rng.integers(9, 13)) for _ in range(3)); h += 4; wall, win = kinds[i % 5]; x, z = round(x), round(z)
        house(g, x, z, w, d, 1, h + 9, wall, win, cut=slash(x, z, h, rng.choice([-1, 1]) * rng.uniform(.5, .9), rng.uniform(-.3, .3)), shell=None)
    # the rim: the first buildings cut low, the city behind them still standing, dark
    k = 0
    for ring, w, lo, hi in ((132, 24, 16, 34), (160, 28, 34, 60), (190, 30, 54, 96)):
        m = int(2 * math.pi * ring / (w + 7))
        for j in range(m):
            t = 2 * math.pi * (j + .5 * (k % 2)) / m + .1; x, z = round(math.cos(t) * ring), round(math.sin(t) * ring); k += 1
            if abs(x) < 34 and z > 0 or math.hypot(x, z) > 194 or abs(x) < 22 and z < 0 and ring < 180: continue
            h = int(rng.integers(lo, hi)); wall, win = kinds[int(rng.integers(5))]; s = slash(x, z, h, rng.uniform(-.9, .9), rng.uniform(-.6, .6), h * .55, rng.uniform(-.5, .5)) if ring < 180 else None
            house(g, x, z, w - int(rng.integers(0, 5)), w - int(rng.integers(0, 5)), 1, h + (16 if s else 0), wall, win, cut=s, shell=None if ring < 180 else 2)
    # the round tower on the corner of the crossing, sliced in half
    def tower(X, Y, Z): return (np.hypot(X, Z + 146) < 21) & (Y < 66 + X * .8)
    g.fill((-22, 1, -168), (22, 86, -124), tower, lambda X, Y, Z, ax: np.where(np.hypot(X, Z + 146) < 19, np.where(np.floor(Y) % 6 == 0, g.id('smooth_stone'), g.id('gray_concrete')), np.where(np.floor(Y) % 6 < 2, g.id('clay'), np.where(np.floor(np.arctan2(Z + 146, X) * 14) % 3 == 0, g.id('light_gray_concrete'), g.id('black_concrete')))))
    # fires that still burn along the rim, the lamps of the street
    for _ in range(46):
        t = rng.uniform(0, 2 * math.pi); q = rng.uniform(113, 119); x, z = int(math.cos(t) * q), int(math.sin(t) * q)
        if abs(x) > 26 and g.get(x, 1, z) is None: g.set(x, 0, z, 'netherrack'); g.set(x, 1, z, 'fire[age=0,east=false,north=false,south=false,up=false,west=false]')
    for z in range(64, 200, 26):
        for s in (-20, 20): g.box(s, 1, z, s, 10, z, 'polished_deepslate'); g.box(s - np.sign(s) * 3, 11, z, s, 11, z, 'polished_deepslate') if s > 0 else g.box(s, 11, z, s + 3, 11, z, 'polished_deepslate'); g.set(s - int(np.sign(s)) * 3, 10, z, 'sea_lantern')
    return end(L, universo='jujutsu', personagem='Sukuna', lugar='Shibuya', nome='Shibuya apagada',
               canon='Shibuya depois do Santuário do Sukuna: o chão liso onde era a cidade, a rua cortada num risco só, pedaços de prédio fatiados e o resto de Tóquio escuro em volta.',
               ceu=['#0b0a14', '#150c1a'], neblina=[150, 420], skyLight=4, clara=True, tints=dict(grass=(90, 110, 80), foliage=(70, 90, 60), water=(63, 118, 228)))

# ---- Bills ------------------------------------------------------------------------------------------------------------
def planeta():
    L = Land(9230, 150); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a; LEAF = 'oak_leaves[persistent=true]'
    n1, n2, n3 = L.n(60, 3, 1), L.n(15, 3, 2), L.n(6, 2, 3)
    lake = np.clip((r - 119) / 10, 0, 1) * np.clip((172 + n2 * 10 - r) / 10, 0, 1) * np.clip((Z + 40 + n1 * 30) / 18, 0, 1)
    h = np.floor(L.slope(178) * (9 + n1 * 9) * (1 - lake) - lake * 7 + np.where(Z < -90, L.slope(170) * 8, 0)); water = (h < -1) & (r > FLAT)
    top = L.ids((n2 > .42, 'warped_nylium'), (n2 + n3 * .4 < -.52, 'dirt_path'), (water, 'prismarine'), base='grass_block')
    top = np.where((top == g.id('dirt_path')), g.id('coarse_dirt'), top)
    L.lay(h, top, [('dirt', 3), ('purple_terracotta', 3), ('purpur_block', 2), ('purple_terracotta', 6), ('amethyst_block', 2), ('purple_terracotta', 6), ('blue_terracotta', 6), ('obsidian', 3), ('blue_terracotta', 10)])
    i, k = np.nonzero(water & (r < 205))
    for y in range(-8, -1): on = L.h[i, k] < y; g.a[i[on], y - g.lo[1], k[on]] = g.id('water[level=0]')
    grass = top == g.id('grass_block'); L.strew(grass & (r < R), .05, 'short_grass'); L.strew(grass & (r >= R), .14, 'short_grass'); L.strew(grass & (n3 > .3), .03, 'allium'); L.strew(grass & (n3 < -.35), .03, 'pink_tulip')
    # in the middle: the twisted stumps and the veined boulders of the lake shore, far from each other
    grain = np.array([g.id(b) for b in ('light_gray_terracotta', 'terracotta', 'light_gray_terracotta', 'brown_terracotta')])
    def twist(x, z, turn, n):                                      # the wood in strips that wind up the trunk
        def m(X, Y, Z, ax): return grain[np.floor((np.arctan2(Z - z, X - x) + Y * turn) / (2 * math.pi) * n).astype(int) % 4]
        return m
    bark = [('light_gray_terracotta', 3), ('terracotta', 2)]
    def stump(x, z, s, H):
        def f(X, Y, Z):
            t = np.arctan2(Z - z, X - x) + Y * .16; q = np.hypot(X - x, Z - z); u = Y / H
            return (q < s * (1 + .8 * np.clip(.32 - u, 0, 1) ** 1.2 * 2.4 + .1 * u) + np.sin(t * 5) * .55) & (Y < H)
        y0 = L.at(x, z); g.fill((x - s * 2.4, y0 - 1, z - s * 2.4), (x + s * 2.4, H, z + s * 2.4), f, twist(x, z, .16, 10))
        for _ in range(2):
            t = rng.uniform(0, 6.3); p = [x + math.cos(t) * s * .8, H * .6, z + math.sin(t) * s * .8]; e = [x + math.cos(t) * (s + 4), H + rng.uniform(1, 4), z + math.sin(t) * (s + 4)]
            g.fill(np.minimum(p, e) - 2, np.maximum(p, e) + 2, lambda X, Y, Z: cap((X, Y, Z), p, e, 1.3, .6) < 0, bark)
    def boulder(x, z, s, H):
        def f(X, Y, Z): return np.hypot(X - x, (Z - z) * 1.15) < s * (.82 + .3 * Y / H) + np.sin(np.arctan2(Z - z, X - x) * 3 + x) * .8
        def m(X, Y, Z, ax):
            w = fbm(ax[0], ax[1] * .4, ax[2], 5, 3, 9233); return np.where(np.floor(Y) >= H - 1, g.id('light_gray_terracotta'), np.where(np.abs(w) < .07, g.id('calcite'), np.where(w > .25, g.id('purple_terracotta'), g.id('tuff'))))
        g.fill((x - s * 2, 0, z - s * 2), (x + s * 2, H, z + s * 2), f, m)
    for i, (x, z) in enumerate(spots(rng, 36, 4)):
        stump(x, z, rng.uniform(3.2, 4.4), int(rng.integers(9, 15))) if i % 5 not in (1, 4) else boulder(x, z, rng.uniform(4, 5.2), int(rng.integers(6, 10)))
    # the violet woods: round bushy crowns, one against the other
    def bush(x, z, s):
        y = L.at(x, z); g.box(x, y - 1, z, x + 1, y + s, z + 1, 'dark_oak_log')
        for _ in range(4):
            c = (x + rng.uniform(-.6, .6) * s, y + s * rng.uniform(.7, 1.3), z + rng.uniform(-.6, .6) * s); q = s * rng.uniform(.65, .9)
            g.fill(np.array(c) - q, np.array(c) + q, lambda X, Y, Z: (X - c[0]) ** 2 + (Y - c[1]) ** 2 * 1.3 + (Z - c[2]) ** 2 < q * q, LEAF, 'air')
    for _ in range(620):
        t = rng.uniform(0, 2 * math.pi); q = rng.uniform(124, 197); x, z = int(math.cos(t) * q), int(math.sin(t) * q)
        if not water[x + EXT, z + EXT] and lake[x + EXT, z + EXT] < .25 and math.hypot(x, z + 168) > 27: bush(x, z, rng.uniform(5, 8) + (3 if q > 170 else 0))
    # What no eye reaches inside the crowns is solid: with Fancy leaves the game draws every face between two leaves, and these
    # woods alone were 3.4 million of them, 3 ms a frame on an RTX 5060 (2026-12-30). One layer of leaves stays all round.
    full = np.isin(g.a, [g.id(b) for b in (LEAF, 'dark_oak_log')]); core = full.copy()
    for ax in range(3):
        for way in (1, -1): core &= np.roll(full, way, ax)
    g.a[core & (g.a == g.id(LEAF))] = g.id('blue_terracotta')
    # the giant bare tree of the planet, behind the challenger
    T = (0., -168.); y0 = L.at(0, -168); wood = [('light_gray_terracotta', 3), ('terracotta', 2), ('brown_terracotta', 1)]
    def trunk(X, Y, Z):
        u = np.clip((Y - y0) / 70, 0, 1); q = np.hypot(X - T[0] - np.sin(u * 3) * 4, Z - T[1]); t = np.arctan2(Z - T[1], X - T[0]) + Y * .06
        return q < 11 - 3.5 * u + 13 * np.clip(.22 - u, 0, 1) ** 1.3 * 7 * .55 + np.sin(t * 6) * 1.5
    g.fill((-32, y0 - 6, -200), (32, y0 + 70, -136), trunk, twist(T[0], T[1], .06, 24))
    def branch(p, d, l, w, k):
        e = p + d * l; mid = (p + e) / 2 + np.array([rng.uniform(-1, 1), rng.uniform(-.2, 1), rng.uniform(-1, 1)]) * l * .16; pts = bent([p, mid, e], 6)
        for i, (s, t) in enumerate(zip(pts, pts[1:])):
            r0, r1 = w * (1 - .1 * i), w * (1 - .1 * (i + 1)); g.fill(np.minimum(s, t) - w - 1, np.maximum(s, t) + w + 1, lambda X, Y, Z: cap((X, Y, Z), s, t, r0, r1) < 0, wood)
        if k:
            for _ in range(3 if k > 1 else 2):
                q = d + np.array([rng.uniform(-1, 1), rng.uniform(-.25, .75), rng.uniform(-.7, .7)]) * .85; branch(e, q / np.linalg.norm(q), l * rng.uniform(.6, .8), max(.75, w * .6), k - 1)
    for i in range(7):
        t = i / 7 * 2 * math.pi + .3; q = np.array([math.cos(t) * .85, rng.uniform(.45, .95), math.sin(t) * .5]); branch(np.array([4 * math.sin(3) + T[0], y0 + rng.uniform(56, 69), T[1]]), q / np.linalg.norm(q), 26, 4.6, 3)
    # (the pale worlds of that sky are the game's: client/fx/ArenaSky)
    return end(L, universo='dragonball', personagem='Bills', lugar='Planeta do Bills', nome='Planeta do Bills',
               canon='O planeta do Bills: o gramado azul-esverdeado, o bosque violeta, o lago onde ele pesca e a árvore gigante sem folhas debaixo de um céu rosa.',
               astro='bills', ceu=['#e58fb8', '#f8c9ca'], neblina=[170, 460], tints=dict(grass=(74, 178, 160), foliage=(116, 104, 206), water=(60, 190, 205)))

# ---- Madara -----------------------------------------------------------------------------------------------------------
def guerra():
    L = Land(9240, 120); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a
    n1, n2, n3 = L.n(64, 3, 1), L.n(17, 3, 2), L.n(6, 2, 3)
    ridge = np.clip((r - 150) / 45, 0, 1); h = np.floor(L.slope(170) * (4 + n1 * 9) + ridge * ridge * (17 + n1 * 26 + n2 * 5) - np.clip(r - 200, 0, None))
    top = L.ids((n2 > .3, 'sandstone'), (n2 + n3 * .3 < -.55, 'yellow_terracotta'), (n3 + n2 * .5 > .62, 'packed_mud'), base='smooth_sandstone')
    L.lay(h, top, [('sandstone', 4), ('smooth_sandstone', 3), ('yellow_terracotta', 2), ('sandstone', 5), ('orange_terracotta', 2), ('terracotta', 5), ('brown_terracotta', 4), ('stone', 8), ('deepslate', 12)])
    L.strew(r > 20, .0035, 'dead_bush')
    # the stone pillars: a broad foot, a thin waist, a heavy layered head
    beds = ['packed_mud', 'dripstone_block', 'packed_mud', 'brown_terracotta', 'dripstone_block', 'packed_mud', 'yellow_terracotta']
    ids = np.array([g.id(b) for b in beds])
    def pillar(x, z, s, H):
        y0 = L.at(x, z); j = rng.uniform(-.1, .1, 80); ph = rng.uniform(0, 6)
        def f(X, Y, Z):
            v = np.floor(Y - y0).astype(int); u = np.clip((Y - y0) / H, 0, 1); q = np.hypot(X - x, Z - z); t = np.arctan2(Z - z, X - x)
            prof = np.interp(u, [0, .1, .3, .55, .66, .8, .93, 1], [1.25, 1.0, .72, .62, .95, 1.2, 1.15, .85])
            return q < s * (prof + j[np.clip(v // 2, 0, 79)]) + np.sin(t * 3 + ph + v // 3) * s * .1 + np.sin(t * 7 + ph) * .3
        g.fill((x - s * 1.7, y0 - 3, z - s * 1.7), (x + s * 1.7, y0 + H, z + s * 1.7), f, lambda X, Y, Z, ax: np.broadcast_to(ids[(np.floor(Y - y0).astype(int) // 2) % 7], np.broadcast_shapes(X.shape, Y.shape, Z.shape)))
    for x, z in spots(rng, 38, 5, 24, 14): pillar(x, z, rng.uniform(3.6, 5.2), int(rng.integers(15, 25)))
    put = []
    for _ in range(900):
        t = rng.uniform(0, 2 * math.pi); q = rng.uniform(124, 192); x, z = math.cos(t) * q, math.sin(t) * q; s = rng.uniform(4, 7.5)
        if all(math.hypot(x - u, z - w) > 17 for u, w in put) and math.hypot(x - 60, z + 150) > 54: put.append((x, z)); pillar(x, z, s, int(s * rng.uniform(3.6, 5.2)))
    # the meteorite he brought down, half sunk behind the pillars
    c = (60, 22, -150); s = 36
    def met(X, Y, Z):
        d = np.sqrt((X - c[0]) ** 2 + (Y - c[1]) ** 2 + (Z - c[2]) ** 2); return (d < s + rock(X, Y, Z) * 6) & (np.hypot(X, Z) > R + 6)
    rock = lambda X, Y, Z: fbm(X.ravel(), Y.ravel(), Z.ravel(), 17, 3, 9245)
    g.fill((c[0] - 44, -4, c[2] - 44), (c[0] + 44, 66, c[2] + 44), met, [('blackstone', 4), ('basalt', 3), ('deepslate', 3), ('smooth_basalt', 2), ('tuff', 1)])
    return end(L, universo='naruto', personagem='Madara', lugar='Campo da Quarta Guerra', nome='Deserto da Quarta Guerra',
               canon='O deserto de pilares de pedra onde o Madara encara a Aliança Shinobi sozinho, com o meteoro que ele derrubou enterrado lá atrás.',
               ceu=['#150b10', '#2a090b'], luz=[0.8, 0.55, 0.53], neblina=[170, 460], tints=dict(grass=(170, 160, 90), foliage=(150, 140, 80), water=(63, 118, 228)))

# ---- Saitama ----------------------------------------------------------------------------------------------------------
def io():
    # Jupiter is not made of blocks: the game draws it in the sky (client/fx/ArenaSky)
    L = Land(9250, 96); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a
    n1, n2, n3 = L.n(60, 3, 1), L.n(18, 3, 2), L.n(6, 2, 3); ph = L.n(34, 2, 6)
    m = L.slope(180, FLAT + 4); peak = np.exp(-((X / 46) ** 2 + ((Z + 170) / 34) ** 2)); jag = np.abs(L.n(28, 4, 5)) * 2 + np.abs(L.n(10, 3, 7))
    h = np.floor(m * (6 + 20 * jag + n1 * 10) + np.where(r > FLAT + 4, peak * 34 * m, 0) - np.clip(r - 196, 0, None) * 2)
    dark = h + n2 * 5 > 5
    # sulphur in every tone, old rings of craters drawn only in colour: the fight stays flat
    rings = np.zeros(r.shape, bool); pit = np.zeros(r.shape, bool)
    for x, z, s in ((-52, 40, 17), (58, 22, 22), (-34, -58, 20), (40, -70, 13), (6, 78, 12), (-84, -14, 11), (82, -34, 9)):
        d = np.hypot(X - x, Z - z) + n3 * 2; rings |= np.abs(d - s) < 1.3; pit |= d < s
    top = L.ids((n2 > .1, 'smooth_sandstone'), (n2 + ph * .5 > .5, 'orange_terracotta'), (n2 < -.4, 'end_stone'), (pit & (n3 > -.2), 'yellow_terracotta'), (n3 + ph > .72, 'white_terracotta'), (rings, 'brown_terracotta'), (dark, 'blackstone'), (dark & (n3 > .1), 'basalt'), (dark & (n3 < -.3), 'brown_terracotta'), base='yellow_terracotta')
    L.lay(h, top, [('yellow_terracotta', 2), ('orange_terracotta', 3), ('terracotta', 3), ('brown_terracotta', 5), ('blackstone', 6), ('basalt', 6), ('blackstone', 5), ('magma_block', 2), ('blackstone', 14)], base=-20)   # the Serious Sneeze digs 17 deep out there
    # in the middle: slabs of the moon turned up on end, all leaning one way as if the ground had been flipped
    beds = np.array([g.id(b) for b in ('blackstone', 'blackstone', 'basalt', 'blackstone', 'brown_terracotta', 'blackstone', 'basalt', 'orange_terracotta')])
    def slab(x, z, s, H, y0=0, lean=.45):
        t = rng.uniform(0, 6.3); lx, lz = rng.uniform(-.2, .2), -lean + rng.uniform(-.12, .12); c, q = math.cos(t), math.sin(t); e = rng.uniform(-.5, .5)
        def f(X, Y, Z):
            v = Y - y0; dx, dz = X - x - lx * v, Z - z - lz * v; u, w = dx * c + dz * q, -dx * q + dz * c
            tip = H * (1 - .42 * np.abs(u / s - e) - .22 * np.abs(w) / s)                       # a broken slab: broad, thin, the edge running up to one corner
            return (np.abs(u) < s * (1.05 - .3 * v / H)) & (np.abs(w) < s * (.5 - .22 * v / H) + .5) & (v < tip)
        def m(X, Y, Z, ax): return beds[np.floor(((Y - y0) + (X - x) * c * .7 + (Z - z) * q * .7) / 2.4).astype(int) % 8]
        g.fill((x - s * 1.6 - 4, y0 - 2, z - s * 1.6 - H * .6), (x + s * 1.6 + 4, y0 + H, z + s * 1.6 + 4), f, m)
    for x, z in spots(rng, 36, 5, 24, 13): slab(x, z, rng.uniform(4.2, 6.2), int(rng.integers(12, 23)))
    for _ in range(150):
        t = rng.uniform(0, 2 * math.pi); q = rng.uniform(124, 188); x, z = math.cos(t) * q, math.sin(t) * q; slab(x, z, rng.uniform(5, 10), int(rng.integers(14, 30)), L.at(x, z), .3)
    return end(L, universo='opm', personagem='Saitama', lugar='Io', nome='Io, a lua de Júpiter',
               canon='Io, a lua de Júpiter onde o Saitama luta com o Garou no mangá: a planície de enxofre, as lascas de pedra viradas pra cima e a Grande Mancha Vermelha enchendo o céu.',
               astro='jupiter', ceu=['#05060d', '#1a1210'], neblina=[190, 480], camLado=[60, 40, 104], tints=dict(grass=(170, 160, 90), foliage=(150, 140, 80), water=(63, 118, 228)))

LUGARES = dict(gojo=praca, sukuna=apagada, bills=planeta, madara=guerra, saitama=io)
