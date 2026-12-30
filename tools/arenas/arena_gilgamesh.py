"""Arena of Gilgamesh (Stark 2026-12-24): Uruk, the city of the King of Heroes. The ziggurat with his throne, the
Ishtar Gate, the open Gates of Babylon in the sky and, under the square, the treasury that only shows once the ground
is torn open."""
import math
import numpy as np
from arenas_all import arena
from lib import Vox, Noise, Pick, terrain

FIRE = 'fire[age=0,east=false,north=false,south=false,up=false,west=false]'
GLOW = 'ochre_froglight[axis=y]'
DOWN = np.array([0.0, -1.0, 0.0])

# ---- stamping shapes turned any way -----------------------------------------------------------------------------------
def stamp(v, o, d, side, fn, pal, lo, hi, over=True):
    """Voxelizes fn(U, S, T) -> palette index (0 = nothing) with U along d, S along `side`, T across both. lo/hi bound
    the shape in (U, S, T)."""
    u = np.array(d, float); u /= np.linalg.norm(u)
    s = np.array(side, float); s -= u * (s @ u); s /= np.linalg.norm(s)
    t = np.cross(u, s); o = np.array(o, float)
    cs = np.array([o + u * a + s * b + t * c for a in (lo[0], hi[0]) for b in (lo[1], hi[1]) for c in (lo[2], hi[2])])
    a = np.floor(cs.min(0)).astype(int) - 1; b = np.ceil(cs.max(0)).astype(int) + 1
    X, Y, Z = np.meshgrid(*[np.arange(a[i], b[i] + 1) for i in range(3)], indexing='ij')
    P = [X + .5 - o[0], Y + .5 - o[1], Z + .5 - o[2]]
    dot = lambda q: P[0] * q[0] + P[1] * q[1] + P[2] * q[2]
    I = fn(dot(u), dot(s), dot(t))
    for i, j, k in zip(*np.nonzero(I)):
        p = (int(X[i, j, k]), int(Y[i, j, k]), int(Z[i, j, k]))
        if over or v.get(*p) is None:
            v.set(*p, pal[I[i, j, k]])

# palette slots of every weapon: 1 blade, 2 edge, 3 gold fittings, 4 grip, 5 the glowing jewel / rune
def weapon(kind, L, k):
    """A weapon of length L (U = 0 pommel, U = L tip), k = how wide it is."""
    def base(U):
        return np.zeros(U.shape, np.int8)
    def grip(I, U, S, T, end, r=.8):
        I[(U >= 0) & (U < end) & (S * S + T * T < (r * k) ** 2 + .3)] = 4
        band = (np.floor(U / (1.6 * k)) % 3 == 0)
        I[(U >= 0) & (U < end) & band & (S * S + T * T < (r * k) ** 2 + .3)] = 3
        I[(U ** 2 + S * S + T * T) < (1.45 * k) ** 2] = 3
    def blade(I, U, S, T, a, b, w, tip, c=0.0, rune=True, thick=.75):
        S = S - c * ((U - a) / (b - a)) ** 2
        q = np.clip((b - U) / tip, 0, 1) ** .75 * w * k
        m = (U >= a) & (U <= b) & (np.abs(S) <= np.maximum(q, .45)) & (np.abs(T) <= np.maximum(thick * k * (1.25 - np.abs(S) / (w * k + .01)), .52))
        I[m] = 1
        I[m & (np.abs(S) > q - max(.9, .5 * k))] = 2
        if rune:
            I[m & (np.abs(S) < max(.5, .32 * k)) & (U < b - tip * .8)] = 5
    def sword(U, S, T):
        I = base(U); g = L * .22
        blade(I, U, S, T, g, L, 1.9, L * .2); grip(I, U, S, T, g)
        I[(np.abs(U - g - .012 * S * S / k) < .8 * k) & (np.abs(S) < 5.0 * k) & (np.abs(T) < .9 * k)] = 3
        I[((U - g) ** 2 + S * S + T * T) < (1.35 * k) ** 2] = 5
        return I
    def great(U, S, T):
        I = base(U); g = L * .24
        blade(I, U, S, T, g, L, 3.1, L * .13); grip(I, U, S, T, g, .9)
        I[(np.abs(U - g) < 1.2 * k) & (np.abs(S) < 4.6 * k) & (np.abs(T) < 1.3 * k)] = 3
        I[(np.abs(U - g - 2.4 * k) < 1.6 * k) & (np.abs(np.abs(S) - 3.6 * k) < 1.0 * k) & (np.abs(T) < .8 * k)] = 3
        I[((U - g) ** 2 + S * S + T * T) < (1.6 * k) ** 2] = 5
        return I
    def curved(U, S, T):
        I = base(U); g = L * .2
        c = 5.5 * k; blade(I, U, S, T, g, L, 2.3, L * .3, c=c); grip(I, U, S, T, g)
        I[(np.abs(U - g) < .9 * k) & (np.abs(S) < 3.2 * k) & (np.abs(T) < 1.5 * k)] = 3
        return I
    def spear(U, S, T):
        I = base(U); g = L * .7
        grip(I, U, S, T, g, .7)
        w = 2.5 * k * np.sin(np.clip((U - g) / (L - g), 0, 1) ** .62 * math.pi)
        m = (U >= g) & (U <= L) & (np.abs(S) <= np.maximum(w, .5)) & (np.abs(T) <= .9 * k)
        I[m] = 1; I[m & (np.abs(S) > w - .9 * k)] = 2; I[m & (np.abs(S) < .5 * k)] = 5
        I[(np.abs(U - g + np.abs(S) * .7) < .8 * k) & (np.abs(S) < 3.4 * k) & (np.abs(T) < .8 * k)] = 3
        return I
    def trident(U, S, T):
        I = base(U); g = L * .68
        grip(I, U, S, T, g, .7)
        for c, tip in ((0, L), (3.2, L * .94), (-3.2, L * .94)):
            q = np.clip((tip - U) / (L * .1), 0, 1) * k
            m = (U >= g) & (U <= tip) & (np.abs(S - c * k) <= np.maximum(q, .5)) & (np.abs(T) <= .8 * k)
            I[m] = 2 if c else 5
        I[(np.abs(U - g) < 1.0 * k) & (np.abs(S) < 4.4 * k) & (np.abs(T) < 1.0 * k)] = 3
        return I
    def axe(U, S, T):
        I = base(U)
        grip(I, U, S, T, L * .97, .75)
        c = L * .78
        for sg in (1, -1):
            r = np.hypot(U - c, S * sg - 1.2 * k)
            m = (r < 6.2 * k) & (S * sg > .6 * k) & (np.abs(np.arctan2(U - c, S * sg - .2 * k)) < 1.05) & (np.abs(T) < np.maximum(.9 * k * (1.3 - r / (6.4 * k)), .52))
            I[m] = 1; I[m & (r > 4.9 * k)] = 2; I[m & (np.abs(r - 3.0 * k) < .55 * k)] = 5
        I[(np.abs(U - c) < 2.0 * k) & (np.hypot(S, T) < 1.7 * k)] = 3
        return I
    return dict(sword=sword, great=great, curved=curved, spear=spear, trident=trident, axe=axe)[kind]

METALS = [('iron_block', 'smooth_quartz', 'gold_block', 'red_terracotta', GLOW),
          ('gold_block', 'yellow_concrete', 'gold_block', 'blue_concrete', GLOW),
          ('netherite_block', 'polished_blackstone', 'gold_block', 'crimson_planks', 'redstone_block'),
          ('light_blue_concrete', 'diamond_block', 'gold_block', 'lapis_block', 'sea_lantern'),
          ('oxidized_copper', 'warped_planks', 'gold_block', 'dark_oak_planks', 'emerald_block'),
          ('quartz_block', 'white_concrete', 'gold_block', 'purple_concrete', 'amethyst_block'),
          ('red_concrete', 'red_nether_bricks', 'gold_block', 'black_concrete', GLOW),
          ('gold_block', 'gold_block', 'yellow_concrete', 'polished_blackstone', 'redstone_block')]
KINDS = ('sword', 'great', 'curved', 'spear', 'trident', 'axe')
WIDE = dict(sword=5.5, great=5.5, curved=9, spear=4.5, trident=5.5, axe=8)

def put_weapon(v, tip, d, L, k, kind, metal, roll=0.0, start=0.0):
    """tip = where the point ends up, d = the way it points; start > 0 leaves the pommel side out (still in the gate)."""
    d = np.array(d, float); d /= np.linalg.norm(d)
    a = np.cross(d, [0, 1, 0]) if abs(d[1]) < .95 else np.cross(d, [1, 0, 0])
    a /= np.linalg.norm(a); b = np.cross(d, a)
    side = a * math.cos(roll) + b * math.sin(roll)
    o = np.array(tip, float) - d * L
    f = weapon(kind, L, k); w = WIDE[kind] * k + 1
    def g(U, S, T):
        I = f(U, S, T)
        I[U < start] = 0
        return I
    stamp(v, o, d, side, g, (None,) + METALS[metal], (start - 2 * k if not start else start, -w, -2.2 * k - 1), (L + 1, w, 2.2 * k + 1))

# ---- pieces ------------------------------------------------------------------------------------------------------------
def palm(v, x, y, z, rng, h=None):
    h = h or int(rng.integers(8, 14)); a = rng.uniform(0, 6.283); bend = rng.uniform(.5, 3.2)
    px, pz = x, z
    for i in range(-1, h):
        t = max(0, i) / h
        cx, cz = int(round(x + math.cos(a) * bend * t * t)), int(round(z + math.sin(a) * bend * t * t))
        v.set(cx, y + i, cz, 'jungle_log[axis=y]')
        if (cx, cz) != (px, pz):
            v.set(px, y + i, pz, 'jungle_log[axis=y]')
        px, pz = cx, cz
    top = y + h
    v.set(px, top, pz, 'jungle_log[axis=y]')
    leaf = 'jungle_leaves[persistent=true]'
    m = int(rng.integers(8, 11)); a0 = rng.uniform(0, 6.283)
    for f in range(m):
        q = a0 + f / m * 6.283 + rng.normal(0, .12); L = rng.uniform(4.2, 6.4); up = rng.uniform(.8, 2.0)
        for s in np.arange(.5, L, .5):
            t = s / L
            fx, fz = px + .5 + math.cos(q) * s, pz + .5 + math.sin(q) * s
            fy = top + up * math.sin(t * math.pi * .75) * 1.5 - 3.6 * t ** 3
            for w in ((0,) if t > .7 or t < .2 else (-.6, .6)):
                p = (math.floor(fx - math.sin(q) * w), int(round(fy)), math.floor(fz + math.cos(q) * w))
                if v.get(*p) is None:
                    v.set(*p, leaf)
    for dx, dz in ((1, 0), (-1, 0), (0, 1)):
        if v.get(px + dx, top - 1, pz + dz) is None and rng.random() < .7:
            v.set(px + dx, top - 1, pz + dz, 'orange_terracotta')          # dates

LION = ('..............##....', '............######..', '...........########.', '..#........####.##..', '.#.#..#############.',
        '.#..##############..', '.#..#############...', '..###############...', '....#############...', '....###.....####....',
        '....##.##....##.##..', '...##...##..##...##.', '...###..###.###..###')
BULL = ('..............#...#.', '..............#####.', '....##########.####.', '..################..', '.#.##############...', 
        '.#.##############...', '.#.#############....', '...######..#####....', '...##.##....##.##...', '...##..##...##..##..',
        '...##..##...##..##..', '...###.###..###.###.')
DRAGON = ('...............##...', '..............####..', '..............##.##.', '.#............##....', '#.#..........##.....',
          '#....##########.....', '#..############.....', '.##############.....', '....##.....###......', '....##.##...##.##...',
          '...##...##..#...##..', '...###..###.##..###.')

def relief(art, u, w):
    """Whether cell (u to the right, w up) of a wall is part of the animal."""
    r = len(art) - 1 - w
    return 0 <= r < len(art) and 0 <= u < len(art[r]) and art[r][u] == '#'

def lamassu(v, at, k, south=True):
    """The winged bull with a king's head that guards Mesopotamian gates. at = ground between its feet."""
    cx, y0, cz = at; f = 1 if south else -1
    x1 = int(9 * k); y1 = int(23 * k); zs = sorted((cz + f * int(-15 * k), cz + f * int(10 * k)))
    X, Y, Z = np.meshgrid(np.arange(cx - x1, cx + x1 + 1), np.arange(y0, y0 + y1), np.arange(zs[0], zs[1] + 1), indexing='ij')
    x, y, z = (X - cx) / k * f, (Y + .5 - y0) / k, (Z - cz) / k * f
    I = np.zeros(X.shape, np.int8); ax = np.abs(x)
    def cap(a, b, ra, rb):
        a, b = np.array(a, float), np.array(b, float); d = b - a
        h = np.clip(((ax - a[0]) * d[0] + (y - a[1]) * d[1] + (z - a[2]) * d[2]) / (d @ d), 0, 1)
        return np.sqrt((ax - a[0] - h * d[0]) ** 2 + (y - a[1] - h * d[1]) ** 2 + (z - a[2] - h * d[2]) ** 2) < ra + (rb - ra) * h
    def ell(c, r):
        return ((ax - c[0]) / r[0]) ** 2 + ((y - c[1]) / r[1]) ** 2 + ((z - c[2]) / r[2]) ** 2 < 1
    I[(ax < 5.2) & (y < 1.6) & (z > -12.5) & (z < 7.5)] = 4                                     # plinth
    I[(ax < 5.2) & (y > .9) & (y < 1.6) & (z > -12.5) & (z < 7.5) & ((ax > 4.3) | (z < -11.6) | (z > 6.6))] = 2
    I[cap((0, 9, -8.5), (0, 9.6, 1), 3.6, 3.9)] = 1; I[ell((0, 10, 2.6), (4.0, 4.8, 3.4))] = 1
    for zz, fw in ((4.0, .6), (-9.5, -.5)):
        I[cap((2.3, 2, zz + fw), (2.2, 8, zz - fw), 1.15, 1.9)] = 1
        I[(np.hypot(ax - 2.3, z - zz - fw) < 1.6) & (y > 1.5) & (y < 2.9)] = 2
    I[cap((0, 10, -12), (0, 3.5, -13), .7, .9)] = 1
    I[(ax < 3.0) & (y > 6.4) & (y < 7.4) & (z > -7) & (z < 2)] = 2
    # wings: two plates swept back and up, a gold line between the feathers
    t = (2.6 - z) / 15.5; lowq = 9.4 + 7.5 * np.clip(t, 0, 1) ** 1.3; upq = 11.6 + 10.5 * np.clip(t, 0, 1) ** .6
    w = (t > 0) & (t < 1) & (y > lowq) & (y < upq) & (ax > 3.3 + .9 * t) & (ax < 4.6 + 1.5 * t)
    I[w] = 5
    fe = (upq - y) / np.maximum(upq - lowq, .1)                      # 0 at the top edge, 1 at the lower one
    I[w & (fe > .28) & (np.floor((z + y * .55) / 1.25) % 2 == 0)] = 3
    I[w & (fe <= .28) & (fe > .14) | w & (fe <= .14) & (t < .97)] = 2
    I[w & (fe > .28) & (fe < .4)] = 5
    # head: neck, hair, face, square beard, the tall horned crown
    I[cap((0, 12.5, 3), (0, 15, 4), 2.6, 2.3)] = 1
    I[(ax < 3.0) & (y > 13) & (y < 18.4) & (z > 1.2) & (z < 4.0)] = 3
    I[ell((0, 16.3, 4.5), (2.35, 2.7, 2.3))] = 1
    I[(ax < 1.95) & (y > 10.6) & (y < 15.4) & (z > 5.0) & (z < 7.0 - (15.4 - y) * .08)] = 3
    I[(ax < 1.95) & (y > 10.6) & (y < 15.4) & (z > 5.0) & (z < 7.1) & (np.floor(y * 1.0) % 2 == 0) & (z > 6.1)] = 2
    I[(ax < .55) & (y > 15.8) & (y < 17.0) & (z > 6.0) & (z < 7.4)] = 1
    eye = (ax > .6) & (ax < 2.0) & (y > 16.2) & (y < 17.2) & (z > 5.2) & (I == 1)
    I[eye] = 5; I[eye & (ax > .9) & (ax < 1.7 if k > 1.1 else ax < 1.5)] = 6
    I[(ax > .5) & (ax < 2.1) & (y > 17.2) & (y < 18.0) & (z > 5.0) & (I == 1)] = 3      # brows
    c = np.hypot(ax, z - 3.8) < 2.75 - np.clip(y - 20.5, 0, 9) * .3
    I[c & (y > 18.0) & (y < 22.6)] = 2; I[c & (y > 19.0) & (y < 19.9)] = 3; I[c & (y > 20.9) & (y < 21.6)] = 3
    I[cap((2.6, 18.4, 5), (3.7, 20.6, 5.2), .75, .4)] = 2
    pal = [None, None, 'gold_block', 'lapis_block', 'polished_blackstone', 'smooth_quartz', 'black_concrete']
    n = Noise(77); st = Pick(n, [('smooth_sandstone', 6), ('sandstone', 2), ('end_stone_bricks', 1)], 4)
    for i, j, l in zip(*np.nonzero(I)):
        p = (int(X[i, j, l]), int(Y[i, j, l]), int(Z[i, j, l]))
        v.set(*p, pal[I[i, j, l]] or st.at(*p))

def brazier(v, x, y, z, r=2):
    """A gold bowl on a black foot with a fire in it."""
    v.set(x, y, z, 'polished_blackstone'); v.set(x, y + 1, z, 'gold_block')
    for dx in range(-r, r + 1):
        for dz in range(-r, r + 1):
            d = math.hypot(dx, dz)
            if d <= r + .3:
                v.set(x + dx, y + 2, z + dz, 'gold_block' if d > r - .8 else 'netherrack')
                if d > r - .8:
                    v.set(x + dx, y + 3, z + dz, 'gold_block' if (dx + dz) % 2 == 0 or r < 2 else None)
                else:
                    v.set(x + dx, y + 3, z + dz, FIRE)

@arena('gilgamesh')
def uruk():
    v = Vox(); n = Noise(9101); rng = np.random.default_rng(9101)
    R, EXT, WALL = 66, 170, 143
    # the ziggurat: half width, front z, back z, base y, height
    TIERS = [(56, -72, -156, 0, 18), (44, -88, -151, 18, 16), (32, -102, -146, 34, 14), (21, -114, -141, 48, 12)]
    def on_zig(x, z, m=0):
        return abs(x) <= 56 + m and -156 - m <= z <= -72 + m
    def river(x, z):                                                # the Euphrates past the western wall
        a = math.degrees(math.atan2(z, x)) % 360
        return 100 < a < 236
    def pool(x, z):
        return 15 <= abs(x) <= 23 and 34 <= z <= 88
    def hmap(x, z):
        r = math.hypot(x, z)
        if r > EXT:
            return None
        if pool(x, z):
            return -4
        if r > WALL + 6 and not on_zig(x, z, 3):
            t = min(1, (r - WALL - 6) / 8)
            if river(x, z) and r > WALL + 9 + n.f2(x, z, 9, 2) * 1.5:
                return -5
            return int(round(t * (3.5 + n.f2(x, z, 22, 3) * 7)))
        return 0
    bed = Pick(n, [('smooth_sandstone', 5), ('sandstone', 3), ('cut_sandstone', 2)], 9)
    earth = Pick(n, [('packed_mud', 5), ('mud_bricks', 1), ('coarse_dirt', 2), ('sandstone', 3)], 8)
    blue = Pick(n, [('lapis_block', 7), ('blue_concrete', 4)], 4)
    brick = Pick(n, [('smooth_sandstone', 5), ('sandstone', 3), ('mud_bricks', 1.4), ('packed_mud', .8), ('cut_sandstone', 2)], 9)
    brick2 = Pick(n, [('white_terracotta', 4), ('smooth_sandstone', 5), ('end_stone_bricks', 2), ('sandstone', 1)], 9)
    treasure = Pick(n, [('gold_block', 9), ('raw_gold_block', 4), ('yellow_concrete', 1.5)], 3)
    def star(x, z):
        """The eight pointed star of Ishtar inlaid in the middle of the square."""
        r = math.hypot(x, z); a = math.atan2(z, x)
        if r > 44.5:
            return None
        if r > 42.5 or 36.5 < r < 37.6:
            return GLOW if r > 42.5 and (a / (2 * math.pi) * 24) % 1 < .12 else 'gold_block'
        if r >= 37.6:
            k = (a / (2 * math.pi) * 48) % 1
            return 'smooth_quartz' if abs(k - .5) < .26 and 38.6 < r < 41.6 else blue.at(x, 0, z)
        def pt(off, reach, half):
            q = (a - off) % (math.pi / 2); q = min(q, math.pi / 2 - q)
            along, across = r * math.cos(q), r * math.sin(q)
            return half * (1 - along / reach) - across
        if r < 5.5:
            return 'gold_block' if r > 4.3 else GLOW if r < 1.6 else 'lapis_block'
        p, q = pt(0, 35, 8.6), pt(math.pi / 4, 29, 8.0)
        if p > 0:
            return 'gold_block' if p < 1.1 else GLOW if p > 7.4 and r > 7 else 'smooth_quartz' if p > 3.4 else 'yellow_terracotta' if p > 2.2 else 'cut_sandstone'
        if q > 0:
            return 'gold_block' if q < 1.0 else 'lapis_block' if q > 3.2 else 'light_blue_terracotta' if q > 2.2 else 'blue_concrete'
        k = (a / (2 * math.pi) * 8 + .25) % .5
        if abs(math.hypot(x - 0, z) - 24) < .6:
            return 'red_terracotta'
        return 'smooth_red_sandstone' if n.f2(x, z, 4) > .42 else 'smooth_sandstone' if (x // 3 + z // 3) % 2 else 'cut_sandstone'
    def top(x, y, z, h):
        r = math.hypot(x, z)
        if h < 0:
            return 'blue_concrete' if pool(x, z) else 'sand'
        if r > WALL + 6:
            return 'sand' if n.f2(x, z, 12) > -.45 else 'red_sand'
        s = star(x, z)
        if s:
            return s
        if abs(x) <= 10 and z > 0 or abs(x) <= 12 and z < 0:        # the processional way
            if abs(x) in (9, 10):
                return blue.at(x, y, z) if abs(x) == 9 else 'gold_block' if z % 7 == 0 else 'red_terracotta'
            return 'smooth_red_sandstone' if (z // 4) % 3 == 0 and abs(x) > 5 else 'smooth_quartz' if abs(x) < 2 and z % 6 < 4 else 'cut_sandstone'
        if 13 <= abs(x) <= 25 and 32 <= z <= 90:
            return 'smooth_quartz' if abs(x) in (13, 25) or z in (32, 90) else 'smooth_sandstone'
        if r < 66 + n.f2(x, z, 12) * 3:
            if x % 11 == 0 or z % 11 == 0:
                return 'mud_bricks'
            return 'packed_mud' if n.f2(x, z, 7, 3) > .38 else bed.at(x, y, z)
        g = n.f2(x, z, 11, 3)
        return 'dirt_path' if g > .3 else 'packed_mud' if g > .05 else 'coarse_dirt' if g < -.5 else 'sandstone' if g < -.25 else 'smooth_sandstone'
    def deep(x, y, z, h):
        if math.hypot(x, z) > WALL + 6:
            return 'sandstone'
        k = (y + n.f2(x, z, 18, 2) * 2) % 7
        return 'terracotta' if k < 1.3 else 'mud_bricks' if k < 2.4 else earth.at(x, y, z)
    H = terrain(v, hmap, -EXT, EXT, -EXT, EXT, top, deep, deep, min_depth=5)
    for (x, z), h in H.items():
        if h is not None and h < 0:
            for y in range(h + 1, 1 if pool(x, z) else 0):
                if v.get(x, y, z) is None:
                    v.set(x, y, z, 'water')
    for sx in (-1, 1):
        for z in range(33, 90):
            for x in (14, 24):
                v.set(sx * x, 1, z, 'gold_block' if z % 8 == 1 else 'smooth_quartz')
        for x in range(14, 25):
            for z in (33, 89):
                v.set(sx * x, 1, z, 'smooth_quartz')
        for i in range(9):
            v.set(sx * int(rng.integers(16, 23)), 1, int(rng.integers(36, 87)), 'lily_pad')
        for z in range(38, 88, 8):                                  # lit from the bottom
            v.set(sx * 19, -4, z, 'sea_lantern')

    # ---- the treasury under the square ----
    VR, VT, VB = 54, -8, -21
    def heap(x, z):
        return max(0.0, n.f2(x + 300, z, 15, 3) * 13 + 2.2 + max(0, 9 - math.hypot(x, z) * .5))
    for x in range(-VR - 4, VR + 5):
        for z in range(-VR - 4, VR + 5):
            r = math.hypot(x, z)
            if r > VR + 3.5:
                continue
            for y in range(VT + 1, 0):
                if v.get(x, y, z) is None or y > -6:
                    if not pool(x, z) or y < -4:
                        v.set(x, y, z, deep(x, y, z, 0) if y > VT + 2 else 'polished_blackstone_bricks')
            for y in range(-34, VB + 1):
                v.set(x, y, z, 'bedrock' if y == -34 else deep(x, y, z, 0) if y < VB else 'gold_block' if (x % 9 == 0 or z % 9 == 0) else 'polished_blackstone')
            if r > VR:
                for y in range(VB, VT + 1):
                    a = math.atan2(z, x) / (2 * math.pi) * 40
                    v.set(x, y, z, 'gold_block' if a % 1 < .2 or y in (VB + 1, VT) else blue.at(x, y, z) if VB + 5 < y < VT - 3 else 'polished_blackstone_bricks')
                continue
            gx, gz = (x + 9) % 18 - 9, (z + 9) % 18 - 9
            if max(abs(gx), abs(gz)) <= 1:                         # pillars
                for y in range(VB + 1, VT + 1):
                    v.set(x, y, z, 'gold_block' if y in (VB + 1, VB + 2, VT - 1, VT) else 'chiseled_polished_blackstone' if y == -14 else GLOW if y in (-13, -15) else 'polished_blackstone_bricks')
                continue
            if max(abs(gx), abs(gz)) <= 3:
                v.set(x, VT, z, 'gold_block' if max(abs(gx), abs(gz)) == 2 else 'polished_blackstone_bricks')
            hh = int(min(9, heap(x, z)))
            for y in range(1, hh + 1):
                b = treasure.at(x, y, z)
                if y == hh and rng.random() < .07:
                    b = ('emerald_block', 'redstone_block', 'diamond_block', 'amethyst_block', 'lapis_block', GLOW, GLOW)[int(rng.integers(7))]
                v.set(x, VB + y, z, b)
    for i in range(46):
        a = rng.uniform(0, 6.283); r = VR * math.sqrt(rng.random()) * .93; x, z = math.cos(a) * r, math.sin(a) * r
        g = VB + int(min(9, heap(int(x), int(z)))); L = rng.uniform(6, 9)
        put_weapon(v, (x, g - 1.5, z), (rng.normal(0, .3), -1, rng.normal(0, .3)), min(L, VT - g + 1), .55, KINDS[i % 6], int(rng.integers(8)), rng.uniform(0, 3))

    # ---- the ziggurat ----
    def merlon(k):                                                  # stepped crenellation, 6 wide
        return (0, 1, 2, 2, 1, 0)[k % 6]
    STAIR = 8
    def stair_y(z):
        return -54 - z
    for i, (hw, zf, zb, y0, h) in enumerate(TIERS):
        pal = (brick, brick2, brick, blue)[i]
        nx = TIERS[i + 1] if i < 3 else None
        for x in range(-hw, hw + 1):
            for z in range(zb, zf + 1):
                m = min(hw - abs(x), zf - z, z - zb)
                along = z if hw - abs(x) == m else x
                for y in range(1, h + 1):
                    bat = y // 7                                    # the wall leans back
                    niche = along % 8 in (0, 1, 2) and 3 < y < h - 3 and i < 3
                    d = m - bat - (1 if niche else 0)
                    if d < 0:
                        continue
                    if d > 5 and y < h:
                        v.set(x, y0 + y, z, earth.at(x, y, z)); continue
                    if y == h:
                        b = 'smooth_sandstone' if (x + z) % 5 else 'cut_sandstone'
                        if d < 2:
                            b = 'gold_block'
                    elif y >= h - 3:
                        b = 'gold_block' if y == h - 3 or (y == h - 1 and along % 4 == 1) else blue.at(x, y0 + y, z)
                    elif y <= 2:
                        b = 'polished_blackstone_bricks' if i == 0 else 'red_terracotta'
                    elif niche:
                        b = blue.at(x, y0 + y, z) if i == 2 else 'terracotta' if along % 8 == 1 and i == 0 else 'smooth_red_sandstone' if i == 0 else 'orange_terracotta' if along % 8 == 1 else 'terracotta'
                    else:
                        b = 'gold_block' if i == 3 and (along % 8 == 4 or y == 5) else pal.at(x, y0 + y, z)
                    v.set(x, y0 + y, z, b)
                bat = h // 7
                if m == bat and not (abs(x) <= STAIR + 1 and z > zf - 8):
                    for q in range(1, 2 + merlon(along + 600)):
                        v.set(x, y0 + h + q, z, blue.at(x, q, z) if q > 1 else brick2.at(x, q, z))
    # gardens on the terraces, spilling over the edge
    leafs = ['azalea_leaves[persistent=true]', 'jungle_leaves[persistent=true]', 'flowering_azalea_leaves[persistent=true]', 'oak_leaves[persistent=true]', 'mangrove_leaves[persistent=true]']
    for i, (hw, zf, zb, y0, h) in enumerate(TIERS[:3]):
        yy = y0 + h; b = h // 7; nx = TIERS[i + 1]
        edge = [(x, zf - b, 0, 1) for x in range(-hw + b, hw - b + 1)] + [(s * (hw - b), z, s, 0) for s in (-1, 1) for z in range(zb + b, zf - b)]
        for (x, z, ox, oz) in edge:
            if abs(x) <= STAIR + 3:
                continue
            g = n.f2(x * 1.3 + i * 50, z * 1.3, 8, 2)
            if g < -.02:
                continue
            for q in range(1, 5):                                   # the bed behind the parapet
                p = (x - ox * q, z - oz * q)
                v.set(p[0], yy + 1, p[1], 'mud_bricks' if q == 4 else 'moss_block')
                if q < 4 and rng.random() < .75:
                    for t in range(int(rng.integers(1, 3))):
                        v.set(p[0], yy + 2 + t, p[1], leafs[int((n.f2(x, z, 5) + 1) * 2.49)])
            drop = int((g + .1) * 17 * (.5 + rng.random() * .7))
            for q in range(-3, drop):
                y = yy - q
                if y <= y0 + 2:
                    break
                out = b - max(0, (y - y0) // 7) + 1
                v.set(x + ox * out, y, z + oz * out, leafs[int((n.f3(x, y, z, 4) + 1) * 2.49)])
        for q in range(26 - i * 7):
            s = 1 if q % 2 else -1
            if q % 3:
                x = s * int(rng.integers(STAIR + 5, hw - b - 2)); z = zf - b - 3
            else:
                x = s * (hw - b - 3); z = int(rng.integers(zb + 8, zf - 8))
            if (zf - nx[1]) >= 8 or q % 3 == 0:
                v.set(x, yy + 1, z, 'moss_block'); palm(v, x, yy + 2, z, rng, int(rng.integers(6, 11)))
    # the king's stair: one flight from the square to the throne
    for z in range(-114, -54):
        y = stair_y(z)
        for x in range(-STAIR - 2, STAIR + 3):
            for yy in range(0 if z > -73 else y - 3, y + 14):
                if yy < y:
                    v.set(x, max(yy, 0), z, brick.at(x, yy, z) if abs(x) < STAIR + 2 else (blue.at(x, yy, z) if yy > y - 4 else brick2.at(x, yy, z)))
                elif yy > y + 2 or abs(x) <= STAIR:
                    if v.get(x, yy, z) is not None:
                        v.set(x, yy, z, None)
            if abs(x) <= STAIR:
                if y > 0:
                    v.set(x, y, z, 'gold_block' if abs(x) == STAIR else ('quartz_stairs' if abs(x) <= 2 else 'smooth_sandstone_stairs') + '[facing=north,half=bottom,shape=straight]')
            else:
                v.set(x, y, z, blue.at(x, y, z)); v.set(x, y + 1, z, 'gold_block')
    # two side flights along the front of the first tier
    for sx in (-1, 1):
        for k in range(19):
            x = sx * (30 - k)
            for z in range(-71, -65):
                for y in range(1, k + 1):
                    v.set(x, y, z, brick.at(x, y, z) if z < -66 else brick2.at(x, y, z))
                if z == -66:
                    v.set(x, k + 1, z, 'gold_block' if k % 3 == 0 else blue.at(x, k, z))
                elif k:
                    v.set(x, k, z, 'smooth_sandstone_stairs[facing=%s,half=bottom,shape=straight]' % ('west' if sx > 0 else 'east'))
        for x in range(8, 13):
            for z in range(-73, -65):
                for y in range(1, 19):
                    v.set(sx * x, y, z, brick.at(x, y, z) if y < 18 else 'cut_sandstone')
    # gatehouses where the flights meet, fires on both sides of every terrace
    for (y, z) in ((18, -70), (34, -87), (48, -101), (60, -113)):
        for sx in (-1, 1):
            for dx in range(11, 17 if y < 60 else 15):
                for dz in range(-3, 2):
                    for q in range(1, 9):
                        e = dx in (11, 16 if y < 60 else 14) or dz in (-3, 1)
                        v.set(sx * dx, y + q, z + dz, 'gold_block' if q == 8 else blue.at(dx, q, dz) if q > 4 or e else brick.at(dx, q, dz))
            brazier(v, sx * 13, y + 9, z - 1)
    # the temple and the throne
    ty, tz = 60, -128
    for x in range(-17, 18):
        for z in range(tz - 10, tz + 11):
            ex, ez = abs(x), abs(z - tz)
            v.set(x, ty, z, 'smooth_quartz' if (x + z) % 2 else 'cut_sandstone')
            if abs(x) <= 2:
                v.set(x, ty, z, 'lapis_block' if abs(x) < 2 else 'gold_block')
            if ex <= 13 and ez <= 8:
                wall = ex >= 12 or z <= tz - 7
                front = z == tz + 8 or z == tz + 7
                for y in range(1, 17):
                    if wall or front and (ex >= 9 or y > 12):
                        b = 'gold_block' if y in (1, 12, 16) or (ex + ez) % 7 == 0 and y % 4 == 2 else blue.at(x, ty + y, z)
                        v.set(x, ty + y, z, b)
                    elif front and ex in (4, 5):
                        v.set(x, ty + y, z, 'gold_block' if y in (1, 2, 11, 12) else 'smooth_quartz')
                for y in range(17, 20):
                    if y - 17 <= min(13 - ex, 8 - ez):
                        v.set(x, ty + y, z, 'gold_block' if y == 17 else 'lapis_block')
                if (ex == 13 or ez == 8) and (ex + ez) % 3 != 1:
                    v.set(x, ty + 18, z, blue.at(x, 18, z)); v.set(x, ty + 19, z, 'gold_block')
    for x in range(-6, 7):                                          # dais, throne, the glow behind it
        for z in range(tz - 6, tz + 2):
            for y in range(1, 4):
                if abs(x) <= 7 - y and z <= tz + 2 - y:
                    v.set(x, ty + y, z, 'gold_block' if abs(x) == 7 - y or z == tz + 2 - y else 'lapis_block')
    for x in range(-3, 4):
        for y in range(4, 15):
            if y < 13 - abs(x) + (2 if x == 0 else 0):
                v.set(x, ty + y, tz - 5, 'gold_block' if abs(x) > 1 or y > 10 or y < 6 else 'red_wool' if y > 5 else 'gold_block')
        for z in range(tz - 4, tz - 1):
            for y in range(4, 8):
                if y <= (7 if abs(x) >= 2 else 5):
                    v.set(x, ty + y, z, 'gold_block' if abs(x) >= 2 or y == 4 else 'red_wool')
    for r_, b in ((6.6, GLOW), (5.4, 'gold_block')):
        for a in np.arange(0, 6.283, .05):
            v.set(int(round(math.cos(a) * r_)), int(round(ty + 9 + math.sin(a) * r_)) if math.sin(a) * r_ > -6 else ty + 4, tz - 6, b)
    for sx in (-1, 1):                                              # the great horns on the roof
        for t in np.linspace(0, 1, 60):
            c = (sx * (8 + 7.5 * math.sin(t * 2.0)), ty + 19 + 17 * t, tz)
            rr = 2.0 * (1 - t) + .55; q = int(rr + 1)
            for dx in range(-q, q + 1):
                for dy in range(-q, q + 1):
                    for dz in range(-q, q + 1):
                        if dx * dx + dy * dy + dz * dz <= rr * rr:
                            v.set(int(round(c[0])) + dx, int(round(c[1])) + dy, int(round(c[2])) + dz, 'gold_block')
    brazier(v, 0, ty + 19, tz, 3)

    # ---- the Ishtar Gate and its blue walls ----
    def glazed(x, y, z, u, y0=2, hgt=40, seed=0):
        """Blue glazed face: rows of animals between bands of rosettes. u = position along the wall."""
        if y <= 1:
            return 'polished_blackstone_bricks'
        k = (y - y0) % 17
        if k in (0, 16):
            return 'gold_block' if k == 0 else 'smooth_quartz' if u % 3 else 'yellow_concrete'
        row = (y - y0) // 17
        art = (LION, DRAGON, BULL)[(row + seed) % 3]
        w = k - 2; m = u % 24
        if relief(art, m - 2, w):
            return ('gold_block', 'smooth_quartz', 'gold_block')[(row + seed) % 3]
        return blue.at(x, y, z)
    GZ = 112
    for (x0, x1, z0, z1, hh) in ((9, 26, GZ - 4, GZ + 8, 38), (9, 33, GZ + 8, GZ + 24, 50)):
        for sx in (-1, 1):
            for x in range(x0, x1 + 1):
                for z in range(z0, z1 + 1):
                    e = x in (x0, x1) or z in (z0, z1)
                    for y in range(1, hh + 1):
                        if not e and y != hh and y % 9:
                            continue
                        u = (x - x0 if sx > 0 else x1 - x) + (0 if x1 - x0 > 20 else 3) if z in (z0, z1) else z - z0 + 2
                        b = 'smooth_sandstone' if not e else 'gold_block' if y > hh - 2 else glazed(x, y, z, u, seed=x1 // 30)
                        v.set(sx * x, y, z, b)
                    if e:
                        k = (x + z) + 600
                        for q in range(1, 2 + merlon(k)):
                            v.set(sx * x, hh + q, z, blue.at(x, q, z) if q < 3 else 'gold_block')
    for z in range(GZ - 2, GZ + 23):                                # the arch between the towers
        big = z > GZ + 8; hh = 44 if big else 33; ar = 24 if big else 20
        for x in range(-8, 9):
            for y in range(1, hh + 1):
                if y > ar - 9 + math.sqrt(max(0, 81 - x * x)):
                    rim = y < ar - 9 + math.sqrt(max(0, 81 - x * x)) + 2.2
                    v.set(x, y, z, 'gold_block' if rim or y > hh - 2 else 'smooth_quartz' if (y == hh - 5 and x % 3 == 0) else blue.at(x, y, z))
            for q in range(1, 2 + merlon(x + 600)):
                if z in (GZ - 2, GZ + 22):
                    v.set(x, hh + q, z, blue.at(x, q, z))
    for sx in (-1, 1):
        brazier(v, sx * 17, 39, GZ + 2, 3)
    for x in range(-EXT, EXT + 1):                                  # the low blue wall curving away from the gate
        for z in range(40, 125):
            r = math.hypot(x, z)
            if 110 <= r < 114 and abs(x) > 24 and math.atan2(abs(x), z) < .82:
                u = int(math.atan2(x, z) * 112 + 960); f = r < 111
                for y in range(1, 20):
                    v.set(x, y, z, glazed(x, y, z, u) if f and y < 19 else 'gold_block' if y == 19 else brick2.at(x, y, z))
                for q in range(1, 2 + merlon(u)):
                    if r < 111 or r >= 113:
                        v.set(x, 19 + q, z, blue.at(x, q, z))

    # ---- the city wall ----
    for x in range(-EXT, EXT + 1):
        for z in range(-EXT, EXT + 1):
            r = math.hypot(x, z)
            if not (WALL <= r < WALL + 9) or on_zig(x, z, 1) or abs(x) < 8 and z > 0:
                continue
            a = math.atan2(z, x) / (2 * math.pi) * 30; tow = abs(a % 1 - .5) < .14
            hh = 27 if tow else 19
            if not tow and r >= WALL + 5:
                continue
            g = max(0, H[(x, z)] or 0); an = int(a * 30 + 900)
            edge = r < WALL + 1.2 or r >= (WALL + 8 if tow else WALL + 4) or tow and abs(a % 1 - .5) > .115
            for y in range(g + 1, hh + 1):
                if not edge and y < hh - 1:
                    continue
                v.set(x, y, z, 'gold_block' if y == hh - 4 else blue.at(x, y, z) if y > hh - 4 else 'terracotta' if an % 6 == 0 and y > 3 else brick.at(x, y, z))
            if edge:
                for q in range(1, 2 + merlon(an)):
                    v.set(x, hh + q, z, brick2.at(x, q, z))

    # ---- what stands on the square, to be broken ----
    keep = [(0, 0, 8)]                                              # taken spots (x, z, radius)
    def pillar(x, z, h, r=2.1):
        for dx in range(-5, 6):
            for dz in range(-5, 6):
                d = math.hypot(dx, dz)
                if max(abs(dx), abs(dz)) <= 3:
                    v.set(x + dx, 1, z + dz, 'polished_blackstone_bricks')
                    if max(abs(dx), abs(dz)) <= 3 and d < 3.6:
                        v.set(x + dx, 2, z + dz, 'gold_block')
                if d <= r + .2:
                    flute = int((math.atan2(dz, dx) + math.pi) / (2 * math.pi) * 12) % 2
                    for y in range(3, h):
                        band = y % 8
                        v.set(x + dx, y, z + dz, 'gold_block' if band == 3 else blue.at(x + dx, y, z + dz) if band in (4, 5) else 'smooth_quartz' if flute else 'smooth_sandstone')
                for q in range(4):                                  # the capital opens like a palm
                    if r + q * .75 - .9 < d <= r + q * .75 + .3 or q == 3 and d <= r + 2.4:
                        v.set(x + dx, h + q, z + dz, 'gold_block' if q in (0, 3) or (dx + dz) % 2 else 'lapis_block')
        brazier(v, x, h + 4, z)
        keep.append((x, z, 6))
    for sx in (-1, 1):
        for z in (92, 72, 52, 32):
            pillar(sx * 30, z, 22)
        for x, z in ((25, -20), (40, -46)):
            pillar(sx * x, z, 26)
    for sx in (-1, 1):
        lamassu(v, (sx * 21, 1, -57), 1.0); keep.append((sx * 21, -57, 14))
        lamassu(v, (sx * 48, 1, 14), 1.3); keep.append((sx * 48, 12, 17))
    for sx in (-1, 1):                                              # black obelisks with the king's deeds
        for sz in (-1, 1):
            x, z = sx * (56 if sz > 0 else 52), 52 if sz > 0 else -34; H_ = 38
            for y in range(1, H_ + 5):
                w = 3.6 - y / H_ * 1.7 if y <= H_ else max(0, 1.9 - (y - H_) * .5)
                if y < 4:
                    w = 5 - (y == 3)
                q = int(math.floor(w))
                for dx in range(-q, q + 1):
                    for dz in range(-q, q + 1):
                        face = max(abs(dx), abs(dz)) == q
                        if not face and y % 5:
                            continue
                        rune = y > 5 and y <= H_ and min(abs(dx), abs(dz)) < q and n.f3(x + dx * 7, y * 5, z + dz * 7, 2, 1) > .1 and y % 3
                        v.set(x + dx, y, z + dz, 'gold_block' if y > H_ or y == 3 else 'shroomlight' if rune else 'polished_blackstone' if y > 3 else 'polished_blackstone_bricks')
            keep.append((x, z, 9))
    # houses of the city: flat roofs, beams, awnings, lit windows
    houses = []
    AWN = ['red_wool', 'blue_wool', 'orange_wool', 'yellow_wool', 'cyan_wool', 'white_wool']
    def free(x, z, w, d):
        for (a, b, c) in keep:
            if abs(x - a) < w + c and abs(z - b) < d + c:
                return False
        for (a, b, w2, d2) in houses:
            if abs(x - a) <= w + w2 + 2 and abs(z - b) <= d + d2 + 2:
                return False
        for cx in (-w, w):
            for cz in (-d, d):
                p, q = x + cx, z + cz; r = math.hypot(p, q)
                if r < 67 or r > WALL - 3 or on_zig(p, q, 7) or abs(p) < 37 and q > 0 or abs(p) < 34 and q < 0:
                    return False
                if q > 0 and 106 < r < 118 and math.atan2(abs(p), q) < .87:
                    return False
        return True
    def house(x, z, w, d, fl):
        pal = [Pick(n, p, 7) for p in ([('smooth_sandstone', 5), ('sandstone', 3)], [('white_terracotta', 5), ('smooth_sandstone', 2)],
               [('mud_bricks', 4), ('packed_mud', 3)], [('sandstone', 3), ('cut_sandstone', 3), ('packed_mud', 1)], [('smooth_red_sandstone', 3), ('terracotta', 1), ('red_sandstone', 2)])][int(rng.choice(5, p=[.32, .24, .16, .2, .08]))]
        trim = ['blue_concrete', 'lapis_block', 'red_terracotta', 'cut_sandstone', 'gold_block'][int(rng.choice(5, p=[.3, .2, .2, .22, .08]))]
        y0 = 0; ww, dd, cx, cz = w, d, x, z
        for f in range(fl):
            h = 5
            for dx in range(-ww, ww + 1):
                for dz in range(-dd, dd + 1):
                    e = abs(dx) == ww or abs(dz) == dd
                    px, pz = cx + dx, cz + dz
                    v.set(px, y0 + h, pz, 'smooth_sandstone' if not e else pal.at(px, y0 + h, pz))
                    if e:
                        k = dx if abs(dz) == dd else dz
                        for y in range(1, h):
                            v.set(px, y0 + y, pz, pal.at(px, y0 + y, pz))
                        if abs(k) < (ww if abs(dz) == dd else dd) - 1 and k % 4 == 1:
                            lit = rng.random() < .5
                            ix, iz = (0, -int(np.sign(dz))) if abs(dz) == dd else (-int(np.sign(dx)), 0)
                            for y in (2, 3):
                                v.set(px, y0 + y, pz, 'orange_stained_glass' if lit else 'black_concrete')
                                if lit:
                                    v.set(px + ix, y0 + y, pz + iz, 'shroomlight')
                        if k % 3 == 0 and abs(k) < (ww if abs(dz) == dd else dd):      # beam ends
                            ox, oz = (0, int(np.sign(dz))) if abs(dz) == dd else (int(np.sign(dx)), 0)
                            v.set(px + ox, y0 + h - 1, pz + oz, 'stripped_spruce_log[axis=%s]' % ('z' if oz else 'x'))
                        v.set(px, y0 + h + 1, pz, trim if f == fl - 1 or trim == 'cut_sandstone' else pal.at(px, y0 + h + 1, pz))
                        if (abs(dx) == ww and abs(dz) == dd):
                            v.set(px, y0 + h + 2, pz, trim)
            if f == 0:                                              # the door looks at the square
                fx = abs(cx) > abs(cz); s = -int(np.sign(cx if fx else cz))
                for o in (0, 1):
                    for y in range(1, 4):
                        p = (cx + s * ww, y, cz + o) if fx else (cx + o, y, cz + s * dd)
                        v.set(*p, 'blue_terracotta' if y < 3 else 'gold_block' if trim == 'gold_block' else 'stripped_spruce_log[axis=y]')
                if rng.random() < .5:
                    c = AWN[int(rng.integers(6))]; L = 3
                    for q in range(1, L + 1):
                        for o in range(-3, 4):
                            if abs(o) < (dd if fx else ww):
                                p = (cx + s * (ww + q), 5 - (q > 1), cz + o) if fx else (cx + o, 5 - (q > 1), cz + s * (dd + q))
                                v.set(*p, c if o % 2 else 'white_wool')
                                if q == L and abs(o) == min(3, (dd if fx else ww) - 1):
                                    for y in range(1, 4):
                                        v.set(p[0], y, p[2], 'spruce_fence')
            y0 += h
            if f < fl - 1:
                nw, nd = max(3, ww - int(rng.integers(0, 3))), max(3, dd - int(rng.integers(0, 3)))
                cx += int(rng.integers(-(ww - nw), ww - nw + 1)); cz += int(rng.integers(-(dd - nd), dd - nd + 1)); ww, dd = nw, nd
        q = rng.random()
        if q < .3 and min(ww, dd) >= 3:
            c = AWN[int(rng.integers(6))]
            for dx in range(-2, 3):
                for dz in range(-2, 3):
                    v.set(cx + dx, y0 + 4, cz + dz, c if dx % 2 else 'white_wool')
                    if abs(dx) == 2 and abs(dz) == 2:
                        for y in range(1, 4):
                            v.set(cx + dx, y0 + y, cz + dz, 'spruce_fence')
        elif q < .55:
            for dx in range(-ww + 1, ww):
                for dz in range(-dd + 1, dd):
                    if n.f2(cx + dx, cz + dz, 3) > -.05:
                        v.set(cx + dx, y0 + 1, cz + dz, leafs[int(rng.integers(5))])
        elif q < .65:
            for dx in range(-2, 3):
                for dz in range(-2, 3):
                    for y in range(1, 5):
                        if dx * dx + dz * dz + (y - 1) ** 2 <= 7:
                            v.set(cx + dx, y0 + y, cz + dz, blue.at(dx, y, dz) if y < 3 else 'gold_block')
    # the round tower with the stair winding up it
    TX, TZ, TH = 112, -52, 64
    keep.append((TX, TZ, 19))
    for x in range(TX - 20, TX + 21):
        for z in range(TZ - 20, TZ + 21):
            r = math.hypot(x - TX, z - TZ); a = (math.atan2(z - TZ, x - TX) + math.pi) / (2 * math.pi)
            for y in range(1, TH + 1):
                # the ramp climbs 13 blocks each turn; past it the wall steps in
                turn = (y / 13.0) - a; rad = 17 - 1.9 * math.ceil(turn)
                if r <= rad and (r > rad - 3 or y % 13 == 0):
                    k = (y - a * 13) % 13
                    v.set(x, y, z, 'gold_block' if k > 12 or k < .6 and r > rad - 1.2 else blue.at(x, y, z) if 10 < k <= 12 else 'black_concrete' if r > rad - 1.2 and 4 < k < 8 and int(a * 40) % 4 == 0 else brick.at(x, y, z))
            if r < 5:
                for y in range(TH + 1, TH + 8):
                    if r <= 4.6 and (r > 3.3 and int(a * 8 + .2) % 2 == 0 or y > TH + 6):
                        v.set(x, y, z, 'gold_block' if y > TH + 6 else 'smooth_quartz')
                for y in range(TH + 8, TH + 13):
                    if r * r + (y - TH - 7) ** 2 < 24:
                        v.set(x, y, z, 'lapis_block' if y < TH + 11 else 'gold_block')
    for y in range(TH + 1, TH + 3):
        v.set(TX, y, TZ, 'shroomlight')
    tries = 0
    while tries < 9000 and len(houses) < 190:
        tries += 1
        a = rng.uniform(0, 6.283); r = rng.uniform(70, WALL - 5); x, z = int(math.cos(a) * r), int(math.sin(a) * r)
        big = tries < 2600
        w, d = (int(rng.integers(5, 9)), int(rng.integers(5, 9))) if big else (int(rng.integers(3, 5)), int(rng.integers(3, 5)))
        if not free(x, z, w, d):
            continue
        far = (r - 70) / 70
        fl = 1 + int(rng.random() * 1.6 + far * 2.6) if big else 1 + int(rng.random() * 1.7)
        house(x, z, w, d, fl); houses.append((x, z, w, d))
    # palms: along the pools, round the star, in the streets and on the river bank
    spots = [(sx * x, z) for sx in (-1, 1) for x in (27,) for z in range(40, 92, 10)]
    for k in range(20):
        a = (k + .5) / 20 * 6.283; spots.append((int(math.cos(a) * 50), int(math.sin(a) * 50)))
    for (x, z) in spots:
        if v.get(x, 1, z) is None and not pool(x, z) and abs(x) > 14 and z > -36 and all(abs(x - a) > c * .8 or abs(z - b) > c * .8 for a, b, c in keep[1:]):
            for dx in range(-1, 2):
                for dz in range(-1, 2):
                    v.set(x + dx, 1, z + dz, 'moss_block' if not (dx or dz) else 'cut_sandstone')
            palm(v, x, 2, z, rng, int(rng.integers(9, 14)))
    done = 0
    for i in range(4000):
        a = rng.uniform(0, 6.283); r = rng.uniform(68, EXT - 3); x, z = int(math.cos(a) * r), int(math.sin(a) * r); g = H.get((x, z))
        if g is None or g < 0 or abs(x) < 14 or on_zig(x, z, 5) or any(v.get(x + dx, g + 1, z + dz) for dx in range(-2, 3) for dz in range(-2, 3)):
            continue
        if WALL - 2 < r < WALL + 10:
            continue
        palm(v, x, g + 1, z, rng); done += 1
        if done > 95:
            break
    # weapons from the last volley, still driven into the square
    cnt = 0
    for i in range(1500):
        if cnt >= 22:
            break
        a = rng.uniform(0, 6.283); r = rng.uniform(17, 94); x, z = math.floor(math.cos(a) * r) + .5, math.floor(math.sin(a) * r) + .5
        big = cnt < 9; L = rng.uniform(25, 34) if big else rng.uniform(13, 18); c = 6 if big else 4
        if abs(x) < 17 and -20 < z < 50 or r < 33 or 13 < abs(x) < 26 and 31 < z < 91 or abs(x) < (17 if z < 0 else 8) or on_zig(x, z, 9) or not all(abs(x - p) > q + c or abs(z - w) > q + c for p, w, q in keep):
            continue
        if any(v.get(int(x) + dx, y, int(z) + dz) for dx in range(-c, c + 1) for dz in range(-c, c + 1) for y in (1, 3)):
            continue
        cnt += 1; keep.append((x, z, c))
        lean = rng.uniform(.10, .42) * (1 if rng.random() < .5 else -1); south = rng.random() < .75
        for dx in range(-c, c + 1):                                 # the ground it broke
            for dz in range(-c, c + 1):
                d = math.hypot(dx, dz) + n.f2(x + dx, z + dz, 2) * 1.2
                p = (int(math.floor(x)) + dx, int(math.floor(z)) + dz)
                if d < c * .5:
                    v.set(p[0], 0, p[1], 'packed_mud')
                elif d < c * .75 and rng.random() < .7:
                    v.set(p[0], 1, p[1], ('sandstone', 'smooth_sandstone_slab', 'mud_bricks', 'sandstone_slab')[int(rng.integers(4))])
        # the blade leans inside its own plane, so every weapon reads as what it is from the square
        put_weapon(v, (x - (lean * L * .1 if south else 0), -L * .1, z), (lean if south else 0, -1, 0 if south else lean), L, L / 21, KINDS[cnt % 6], (cnt * 3 + cnt // 8) % 8, math.pi / 2)

    # ---- the Gates of Babylon open over the ziggurat ----
    gates = []
    def gate(c, r, kind, metal, L, k):
        c = np.array(c, float); d = np.array([c[0] * .4, 0, -35.0]) - c; d /= np.linalg.norm(d)
        def ring(U, S, T):
            # a sheet of light seen through golden glass, rippling round the weapon, gold on the crests
            q = np.hypot(S, T); I = np.zeros(U.shape, np.int8); w = np.sin((r - q) * 2 * math.pi / 4.2)
            back, front = (U > -1.4) & (U <= -.3), (U > -.3) & (U < .8)
            I[back & (q < r)] = 3
            I[front & (q < r)] = 1
            I[front & (q < r) & (w > .8)] = 2
            I[front & (q < r) & (w < -.25)] = 4
            return I
        stamp(v, c, d, np.cross(d, [0, 1, 0]), ring, [None, 'yellow_stained_glass', 'gold_block', GLOW, 'orange_stained_glass'], (-3, -r - 1, -r - 1), (2, r + 1, r + 1))
        put_weapon(v, c + d * L * .72, d, L, k, kind, metal, start=L * .28 - .5)
        gates.append((c, r + L))
    gate((0, 126, -126), 19, 'great', 1, 56, 2.3)
    for sx, l in ((-1, ('spear', 'sword', 'axe', 'curved', 'trident')), (1, ('sword', 'trident', 'great', 'spear', 'axe'))):
        for i, (x, y, z, r) in enumerate(((37, 106, -124, 11), (66, 122, -112, 14), (72, 86, -114, 10), (100, 102, -90, 13), (116, 124, -58, 11))):
            gate((sx * x, y, z), r, l[i], (i * 2 + (sx > 0) * 3) % 8, r * 2.7, r / 7.5)
    lo = [int(min(c[i] - q for c, q in gates)) for i in range(3)]; hi = [int(max(c[i] + q for c, q in gates)) for i in range(3)]
    # a real fire next to a palm would spread through the leaves in the game
    for (x, y, z) in [k for k, b in v.b.items() if b and b.startswith('minecraft:fire')]:
        if any('leaves' in (v.b.get((x + a, y + h, z + c)) or '') for a in (-1, 0, 1) for c in (-1, 0, 1) for h in range(-1, 5)):
            del v.b[(x, y, z)]
    meta = dict(universo='fate', personagem='Gilgamesh', lugar='Uruk', nome='Uruk, a Cidade do Rei',
                canon='A cidade do Rei dos Heróis: o zigurate com o trono no topo, o Portão de Ishtar, os Portões da Babilônia abertos no céu, armas da última chuva cravadas na praça e o cofre do tesouro escondido embaixo do chão.',
                R=R, altura=100, ceu=['#8a4a86', '#eda552'], luz=[1.05, 0.92, 0.84], neblina=[240, 580], skyLight=4, clara=True,
                jogador=[0, 1, 28], desafiante=[0, 1, -26], camLado=[118, 78, 150], alvoY=22, aberto=True,
                tints=dict(grass=(150, 170, 70), foliage=(104, 158, 58), water=(46, 150, 190), spruce=(97, 153, 97)),
                flutua=[(lo[0], 45, lo[2], hi[0], hi[1], hi[2])])
    return v, meta
