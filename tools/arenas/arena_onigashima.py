"""Onigashima, second version (Stark 2026-12-30: "deve ser a pior, em todos os sentidos"). The first one put the fight
on a castle roof smaller than the fight circle: half of the circle was a drop of up to 24 blocks onto sloping roofs, on
almost black tiles. This one is made for the fight first: the whole circle is one flat, light, solid terrace on top of
the island, and everything there is to look at stands outside the invisible wall. No skull and no face (Stark's taste,
2026-12-25); the horns stay as two curved spires. Places of the island in the manga: the giant torii, the katana driven
into the ground, the great paper umbrella with lanterns, the sacred tree with its rope, the castle, the flame clouds
that carry the island."""
import math
import numpy as np
from grid import Grid, fbm, cap, bent, smin

R, FLAT, EXT, DEEP, CLOUD = 72, 82, 206, 42, -56
LEAF = 'cherry_leaves[persistent=true]'
WARM = 'ochre_froglight[axis=y]'
ROCK = [('deepslate', 4), ('tuff', 4), ('andesite', 2), ('cobbled_deepslate', 2), ('smooth_basalt', 2)]

def _bump(a, at, w):
    d = np.abs((a - at + math.pi) % (2 * math.pi) - math.pi) / w
    return np.clip(1 - d * d, 0, 1) ** 1.5

def _strata(g, ax):
    """Beds of rock under the terrace, so a crater shows layers instead of one grey hole."""
    wob = fbm(ax[0], np.array([0.]), ax[2], 40, 2, 71) * 3
    k = np.floor((ax[1][None, :, None] + wob) / 3.2).astype(int) % 7
    ids = np.array([g.id(b) for b in ('stone', 'andesite', 'tuff', 'deepslate', 'polished_andesite', 'brown_terracotta', 'smooth_basalt')], np.uint16)
    return ids[k]

def _floor(g, X, Z, xs, zs):
    """The paving: pale stone (dark fighters and coloured techniques both stand out on it), a sun in the middle, broad
    rings and ribs that tell where one stands, burnt scars of the old fight. All of it flat."""
    r = np.hypot(X, Z); a = np.arctan2(Z, X); I = g.id
    n = fbm(xs, np.array([0.]), zs, 11, 3, 5)[:, 0, :]; n2 = fbm(xs, np.array([0.]), zs, 26, 3, 6)[:, 0, :]
    course = np.floor(r / 5).astype(int); per = np.maximum(8, np.round(course * 5 * 2 * math.pi / 8)); slab = np.floor((a / (2 * math.pi) + course * .37) * per)
    tone = np.sin(slab * 12.9898 + course * 78.233) * 43758.5453; tone = tone - np.floor(tone)
    f = np.where(tone < .72, I('smooth_stone'), np.where(tone < .88, I('stone'), I('polished_andesite')))
    f = np.where(n > .46, I('andesite'), f)
    # the sun: a disc and sixteen curved flames, in warm stone
    tw = (a + r * .021) / (2 * math.pi) * 16; q = np.abs(tw - np.round(tw)) * 2
    lon = np.where(np.floor(tw + .5).astype(int) % 2 == 0, 33., 25.)
    ray = (r > 13) & (q < .82 * (1 - (r - 13) / (lon - 13)))
    f = np.where(ray, np.where(q < .40 * (1 - (r - 13) / (lon - 13)), I('smooth_red_sandstone'), I('orange_terracotta')), f)
    f = np.where((r < 13) & (r >= 11.4), I('red_terracotta'), f); f = np.where(r < 11.4, I('smooth_sandstone'), f)
    f = np.where((r < 7.4) & (r > 6.2), I('orange_terracotta'), f)
    for r0, w in ((37, 1.1), (54, 1.1), (69.5, 2.0)):
        f = np.where(np.abs(r - r0) < w, I('polished_deepslate') if r0 < 60 else I('red_terracotta'), f)
    # scars: only the colour of the stone changes
    cr = np.abs(fbm(xs, np.array([0.]), zs, 34, 3, 9)[:, 0, :])
    f = np.where((cr < .012) & (r > 39) & (n2 > .12), I('cobbled_deepslate'), f)
    f = np.where((r > 72), np.where(n > .1, I('andesite'), np.where(n > -.2, I('stone'), I('cobblestone'))), f)
    return f.astype(np.uint16)

def torre(g, cx, cz, y, tiers, over=6, rise=6, ridge_x=True):
    """A tower of the castle: plaster and red posts, lit windows, a tiled eave with lifted corners over every storey."""
    def tile(x, z, along):
        return 'cyan_terracotta' if along % 4 == 0 else 'dark_prismarine'
    for i, (w, d, h) in enumerate(tiers):
        last = i == len(tiers) - 1
        for x in range(-w, w + 1):
            for z in range(-d, d + 1):
                if abs(x) < w and abs(z) < d:
                    continue
                along = x if abs(z) == d else z; half = w if abs(z) == d else d
                for dy in range(h + 3):
                    k = (along + half) % 6
                    if k == 0 or abs(along) == half: b = 'mangrove_planks' if dy < h else 'dark_oak_planks'
                    elif dy in (0, h - 1): b = 'mangrove_planks'
                    elif dy == h // 2 + 2 or dy == 1: b = 'dark_oak_planks'
                    elif 1 < dy < h // 2 + 2 and k in (2, 3, 4): b = 'dark_oak_planks' if k == 3 else WARM
                    else: b = 'white_concrete'
                    g.set(cx + x, y + dy, cz + z, b)
        top = y + h; W, D = w + over, d + over
        w2, d2 = (tiers[i + 1][0], tiers[i + 1][1]) if not last else (0, 0)
        up = rise if not last else max(rise, int(min(W, D) * .8))
        for x in range(-W, W + 1):
            for z in range(-D, D + 1):
                ax_, az_ = abs(x), abs(z)
                if last:
                    s, S = (az_, D) if ridge_x else (ax_, W)
                    gab = (W - ax_) if ridge_x else (D - az_)            # the hip under the gable
                    e = max(s / S, 1 - gab / over * .55 if gab < over else 0)
                else:
                    if ax_ < w2 and az_ < d2: continue
                    e = max((ax_ - w2) / (W - w2), (az_ - d2) / (D - d2))
                e = min(1, max(0, e))
                c = min(ax_ / W, az_ / D); lift = 4.2 * max(0, (c - .62) / .38) ** 2 * e
                yy = top + up * (1 - e) ** 1.45 + lift
                yi = math.floor(yy); fr = yy - yi
                along = z if ax_ / W > az_ / D else x
                edge = ax_ == W or az_ == D
                b = 'gold_block' if edge and c > .86 else 'polished_blackstone' if edge else tile(x, z, along)
                for q in range(1, 4 if e < .5 else 3):
                    g.set(cx + x, yi - q, cz + z, 'mangrove_planks' if e > .45 and q > 1 else b if q == 1 else 'dark_prismarine')
                if fr >= .5 or edge: g.set(cx + x, yi, cz + z, b)
                elif b == 'dark_prismarine': g.set(cx + x, yi, cz + z, 'dark_prismarine_slab[type=bottom]')
        if last:                                                       # golden ridge with its two finials
            L = (W if ridge_x else D) - over // 2; yy = top + up
            for t in range(-L, L + 1):
                p = (cx + t, cz) if ridge_x else (cx, cz + t)
                g.set(p[0], yy, p[1], 'gold_block' if t % 5 == 0 else 'polished_blackstone')
                if abs(t) >= L - 2:
                    for q in range(1, 2 + (abs(t) - L + 2) * 2): g.set(p[0], yy + q, p[1], 'gold_block')
        else:
            y = top + up - 1
            for x in range(-w2 - 1, w2 + 2):
                for z in range(-d2 - 1, d2 + 2):
                    g.set(cx + x, y, cz + z, 'dark_oak_planks')

def _frame(P, a, b, side):
    """Coordinates along a stick from a to b: (t from a, across towards `side`, thickness)."""
    a = np.array(a, float); d = np.array(b, float) - a; L = np.linalg.norm(d); d /= L
    s = np.array(side, float); s -= d * (s @ d); s /= np.linalg.norm(s); w = np.cross(d, s)
    D = [P[i] - a[i] for i in range(3)]
    dot = lambda u: D[0] * u[0] + D[1] * u[1] + D[2] * u[2]
    return dot(d), dot(s), dot(w), L

def stick(g, a, b, side, pad, fn, mat):
    lo = np.minimum(a, b) - pad; hi = np.maximum(a, b) + pad
    g.fill(lo, hi, lambda X, Y, Z: fn(*_frame((X, Y, Z), a, b, side)), mat)

def rope(g, pts, r, paper=None):
    """A straw rope through the points, twisted, with zigzag paper strips every `paper` blocks."""
    pts = [np.array(p, float) for p in pts]; run = 0
    for a, b in zip(pts, pts[1:]):
        L = np.linalg.norm(b - a)
        for t in np.linspace(0, 1, max(2, int(L * 1.6))):
            c = a + (b - a) * t; s = run + L * t
            for dx in range(-math.ceil(r), math.ceil(r) + 1):
                for dy in range(-math.ceil(r), math.ceil(r) + 1):
                    for dz in range(-math.ceil(r), math.ceil(r) + 1):
                        if dx * dx + dy * dy + dz * dz <= r * r:
                            g.set(*np.floor(c + (dx, dy, dz)), 'hay_block[axis=y]' if (s + dy * 2) % 5 < 3.4 else 'stripped_oak_wood[axis=y]')
        if paper and int((run + L) / paper) > int(run / paper):
            x, y, z = np.floor((a + b) / 2)
            for k in range(1, 5): g.set(x + (k // 2) % 2, y - math.floor(r) - k, z, 'white_concrete')
        run += L

def lantern(g, x, y, z, big=False):
    """A paper lantern hanging from (x, y, z)."""
    r = 2 if big else 1; h = 5 if big else 3
    g.set(x, y, z, 'dark_oak_planks'); g.box(x - r, y - 1, z - r, x + r, y - 1, z + r, 'polished_blackstone')
    for dx in range(-r, r + 1):
        for dz in range(-r, r + 1):
            if big and abs(dx) == 2 and abs(dz) == 2: continue
            for k in range(h):
                g.set(x + dx, y - 2 - k, z + dz, 'red_concrete' if k in (0, h - 1) or abs(dx) == r and abs(dz) == r else 'shroomlight')
    g.box(x - r + 1, y - 2 - h, z - r + 1, x + r - 1, y - 2 - h, z + r - 1, 'polished_blackstone')

def onigashima():
    g = Grid((-EXT, CLOUD - 14, -EXT), (EXT, 128, EXT), 77); rng = g.rng; I = g.id
    xs = zs = np.arange(-EXT, EXT + 1) + .5
    X, Z = np.meshgrid(xs, zs, indexing='ij'); r = np.hypot(X, Z); a = np.arctan2(Z, X)
    N2 = lambda s, o, k: fbm(xs, np.array([0.]), zs, s, o, k)[:, 0, :]
    n1, n2, n3 = N2(30, 4, 1), N2(12, 3, 2), N2(60, 2, 3)
    north, south = _bump(a, -math.pi / 2, .62), _bump(a, math.pi / 2, .30)
    sides = _bump(a, 0, .5) + _bump(a, math.pi, .5)
    edge = 112 + 74 * north + 14 * south + 34 * sides + n1 * 12
    # ---- the island: terrace, broken rim, cliffs down into the clouds
    rim = np.clip((r - FLAT) / 9, 0, 1) * (3.2 + n2 * 6 + 3 * (1 - north) * (1 - south))
    h = np.where(r < FLAT, 0, np.maximum(0, rim))
    keep = np.clip(np.minimum(np.minimum((66 - np.abs(X)) / 6, (-Z - 100) / 8), (Z + 186) / 6), 0, 1)
    h = h * (1 - keep) + 7 * keep
    drop = np.maximum(0, r - edge); ledge = np.floor((drop * 1.9 + n2 * 5) / 9) * 9
    h = np.where(drop > 0, np.minimum(h, h - drop * .9 - np.maximum(0, ledge) * .55 - n2 * 2), h)
    stair = (np.abs(X) < 13) & (Z > FLAT - 1) & (Z < 160); sh = -np.clip(Z - 88, 0, None) * .62
    h = np.where(stair, sh, h); h = np.floor(h)
    land = h > CLOUD - 8
    # ---- flame clouds: billows all round, fire glowing in their folds
    bil = 1 - np.abs(N2(38, 3, 21)) * 2.2; bil2 = 1 - np.abs(N2(15, 2, 22)) * 2
    ch = np.floor(CLOUD + bil * 13 + bil2 * 4 - np.clip((r - 170) / 36, 0, 1) ** 2 * 10)
    cloud = r < EXT - 2 + n2 * 4 - 4
    Y = (np.arange(g.lo[1], 20) + .5)[None, :, None]; ay = Y.ravel(); s_ = slice(0, len(ay))
    H = h[:, None, :]; C = ch[:, None, :]; rr = r[:, None, :]
    fl = Y - .5
    thick = np.where(rr < FLAT + 3, DEEP, np.where(rr < 114, 24, 9))
    thick = np.where(((np.abs(X) < 34) & (Z > 84) & (Z < 172))[:, None, :], np.maximum(thick, 44), thick)   # the stairs cut deep
    m = (fl <= H) & (fl >= np.maximum(H - thick, np.where(rr < FLAT + 3, -DEEP, -200))) & land[:, None, :]
    ids = g.pick(ROCK, (xs, ay, zs), m.shape)
    snow = (fl == H) & (rr > FLAT + 2) & (n1[:, None, :] + n2[:, None, :] * .6 > -.05) & (H > -34)
    ids = np.where(snow, I('snow_block'), ids)
    ids = np.where((rr < FLAT + 3) & (fl < H), _strata(g, (xs, ay, zs)), ids)
    ids = np.where((rr < FLAT) & (fl == 0), _floor(g, X, Z, xs, zs)[:, None, :], ids)
    ids = np.where((rr < FLAT + 3) & (fl == -DEEP), I('bedrock'), ids)
    ids = np.where(stair[:, None, :] & (fl == H), I('stone_bricks'), ids)
    keepm = (keep > .98)[:, None, :] & (fl == H)
    ids = np.where(keepm, np.where(((np.floor(X) + np.floor(Z)) % 2 == 0)[:, None, :], I('stone_bricks'), I('polished_andesite')), ids)
    g.a[:, s_, :] = np.where(m, ids, 0).astype(np.uint16)
    cm = (fl <= C) & (fl > C - 3) & cloud[:, None, :] & (g.a[:, s_, :] == 0)
    fold = (bil * .7 + bil2 * .5 + n2 * .25)[:, None, :]; near = np.clip((165 - rr) / 60, 0, 1)
    q = fold - near * .30
    cid = np.where(q > .82, I('snow_block'), np.where(q > .60, I('white_terracotta'), np.where(q > .42, I('orange_terracotta'), np.where(q > .22, I('orange_concrete'), I('shroomlight')))))
    g.a[:, s_, :] = np.where(cm, cid, g.a[:, s_, :]).astype(np.uint16)
    top = lambda x, z: int(h[int(x) + EXT, int(z) + EXT])
    # ---- the two horns
    BONE = [('bone_block[axis=y]', 4), ('calcite', 5), ('white_terracotta', 1.5), ('smooth_sandstone', 1)]
    for sg in (-1, 1):
        pts = np.array(bent([(sg * 112, -16, -4), (sg * 176, 14, -10), (sg * 172, 78, -22), (sg * 106, 122, -14)], 22))
        def horn(X, Y, Z):
            d = np.full(np.broadcast_shapes(X.shape, Y.shape, Z.shape), 1e6, np.float32)
            for i in range(21):
                t = i / 21
                ring = 1.0 * abs(math.sin(i * 1.5))                       # growth rings
                d = np.minimum(d, cap((X, Y, Z), pts[i], pts[i + 1], 19 * (1 - t) ** .8 + 1 + ring, 19 * (1 - t - 1 / 21) ** .8 + 1 + ring * .4 if i < 20 else .8))
            return (d <= 0) & (d > -4)
        def hm(X, Y, Z, ax):
            base = g.pick(BONE, ax, np.broadcast_shapes(X.shape, Y.shape, Z.shape))
            gr = np.abs(fbm(ax[0], ax[1] * .22, ax[2], 9, 2, 33))
            base = np.where(gr < .05, I('smooth_basalt'), base)
            return np.where(np.broadcast_to(Y, base.shape) < 8 + fbm(*ax, 12, 2, 34) * 9, I('tuff'), base)
        lo, hi = pts.min(0) - 22, pts.max(0) + 22
        g.fill(lo, hi, horn, hm)
    # ---- broken teeth of rock round the terrace, low enough to see over, leaning out
    for k in range(120):
        an = rng.uniform(0, 2 * math.pi)
        if abs((an - math.pi / 2 + math.pi) % (2 * math.pi) - math.pi) < .22 or abs((an + math.pi / 2 + math.pi) % (2 * math.pi) - math.pi) < .52: continue
        dist = rng.uniform(97, 113); x, z = math.cos(an) * dist, math.sin(an) * dist
        hh = rng.uniform(5, 13) + (dist - 97) * rng.uniform(.3, 1.1); w = rng.uniform(2.2, 4.6); y = top(x, z)
        tip = (x + math.cos(an) * hh * .28 + rng.normal(0, 1.5), y + hh, z + math.sin(an) * hh * .28 + rng.normal(0, 1.5))
        nz = rng.uniform(0, 99)
        g.fill((x - 9, y - 6, z - 9), (x + 12 * math.copysign(1, 1) + 6, y + hh + 3, z + 18),
               lambda X, Y, Z: cap((X, Y, Z), (x, y - 4, z), tip, w, 1.3) + np.sin(X * .9 + nz) * np.cos(Z * .8 + Y * .5) * .7 <= 0, ROCK)
    # ---- the sacred rope that closes the fight circle
    posts = []
    for k in range(28):
        an = (k + .5) / 28 * 2 * math.pi; x, z = math.cos(an) * 79, math.sin(an) * 79
        x, z = math.floor(x), math.floor(z); posts.append((x, z))
        g.box(x - 1, 1, z - 1, x + 1, 1, z + 1, 'polished_blackstone'); g.box(x, 2, z, x, 8, z, 'red_concrete')
        g.set(x, 9, z, 'gold_block')
    for k in range(28):
        (x0, z0), (x1, z1) = posts[k], posts[(k + 1) % 28]
        if k == 6: continue                                             # open towards the stairs
        rope(g, [(x0 + (x1 - x0) * t + .5, 7.5 - 2.6 * 4 * t * (1 - t), z0 + (z1 - z0) * t + .5) for t in np.linspace(0, 1, 7)], 1.0, 6)
    # ---- stairs, stone lanterns and the torii
    for z in range(FLAT, 158):
        y = int(h[EXT, z + EXT]); lit = z % 12 == 4
        for sx in (-1, 1):
            x = sx * 13 if sx > 0 else -14
            for yy in range(y - 3, y + 2): g.set(x, yy, z, 'stone_bricks')
            if lit:
                g.box(x, y + 2, z, x, y + 4, z, 'polished_andesite'); g.box(x - 1, y + 5, z - 1, x + 1, y + 5, z + 1, 'polished_andesite')
                g.box(x, y + 6, z, x, y + 7, z, 'shroomlight'); g.box(x - 1, y + 8, z - 1, x + 1, y + 8, z + 1, 'dark_prismarine'); g.set(x, y + 9, z, 'dark_prismarine')
    TZ, TY = 122, -20
    for sx in (-1, 1):
        g.fill((sx * 27 - 8, TY - 34, TZ - 8), (sx * 27 + 8, 46, TZ + 8), lambda X, Y, Z: np.hypot(X - sx * (27 - (Y - TY) * .045), Z - TZ - .5) < 3.9,
               lambda X, Y, Z, ax: np.where(np.broadcast_to(Y, (len(ax[0]), len(ax[1]), len(ax[2]))) < TY + 14, I('polished_blackstone'), I('red_concrete')))
    g.box(-31, 24, TZ - 2, 31, 28, TZ + 2, 'red_concrete'); g.box(-3, 29, TZ - 1, 3, 37, TZ + 1, 'dark_oak_planks'); g.box(-2, 30, TZ - 2, 2, 36, TZ + 2, 'gold_block')
    g.fill((-46, 36, TZ - 6), (46, 58, TZ + 6), lambda X, Y, Z: (np.abs(Y - 41.5 - (np.abs(X) / 42) ** 2.4 * 7) < 3.6) & (np.abs(X) < 42) & (np.abs(Z - TZ - .5) < 3.6), 'red_concrete')
    g.fill((-48, 36, TZ - 7), (48, 62, TZ + 7), lambda X, Y, Z: (np.abs(Y - 46.5 - (np.abs(X) / 42) ** 2.4 * 7) < 1.6) & (np.abs(X) < 45) & (np.abs(Z - TZ - .5) < 5), 'polished_blackstone')
    rope(g, [(-23 + 46 * t, 23 - 9 * 4 * t * (1 - t), TZ + .5) for t in np.linspace(0, 1, 9)], 2.2, 7)
    for x in (-17, 17): lantern(g, x, 23, TZ, True)
    # ---- the castle
    torre(g, 0, -146, 8, [(34, 25, 12), (26, 19, 10), (19, 14, 9), (13, 10, 8), (8, 7, 7)], 7, 6)
    for sx in (-1, 1):
        torre(g, sx * 52, -124, 8, [(11, 11, 10), (8, 8, 8), (5, 5, 7)], 5, 5, sx > 0)
        for x in range(12, 42): g.box(sx * x, 8, -113, sx * x, 12, -112, 'white_concrete' if x % 6 else 'mangrove_planks'); g.box(sx * x, 13, -114, sx * x, 13, -111, 'dark_prismarine')
        for x in (16, 24, 32): lantern(g, sx * x, 12, -110)
    g.box(-9, 8, -114, -7, 20, -111, 'mangrove_planks'); g.box(7, 8, -114, 9, 20, -111, 'mangrove_planks'); g.box(-12, 21, -115, 12, 22, -110, 'dark_prismarine'); g.box(-10, 18, -113, 10, 19, -112, 'mangrove_planks'); g.box(-13, 23, -114, 13, 23, -111, 'polished_blackstone')
    for z in range(-113, -82):                                          # way down from the gate to the terrace
        t = min(1, max(0, (-86 - z) / 24))
        g.box(-7, 0, z, 7, int(t * 7), z, 'stone_bricks'); g.box(-7, int(t * 7) + 1, z, 7, 20, z, None)
    # ---- the katana driven into the island
    kx, kz = -76, 76; A = (kx, top(kx, kz) - 10, kz); B = (kx - 22, 66, kz + 9)
    stick(g, A, B, (.6, 0, 1), 9, lambda t, s, w, L: (t > 0) & (t < L * .74) & (np.abs(s) < 3.4) & (np.abs(w) < 1.25 - np.maximum(0, s) * .16), lambda X, Y, Z, ax: (lambda f: np.where(f[1] > 1.6, I('white_concrete'), np.where(f[1] > .7, I('light_blue_terracotta'), np.where(f[1] > -2.2, I('iron_block'), I('light_gray_concrete')))))(_frame((X, Y, Z), A, B, (.6, 0, 1))))
    stick(g, A, B, (.6, 0, 1), 9, lambda t, s, w, L: (np.abs(t - L * .75) < 1.1) & (np.hypot(s, w) < 6.6), 'gold_block')
    stick(g, A, B, (.6, 0, 1), 9, lambda t, s, w, L: (t > L * .76) & (t < L + 1) & ((s / 2.9) ** 2 + (w / 2.2) ** 2 < 1), lambda X, Y, Z, ax: (lambda f: np.where(f[0] > f[3] - 1.5, I('gold_block'), np.where((np.abs((f[0] + f[1] * 1.3) % 6 - 3) < 1.1) | (np.abs((f[0] - f[1] * 1.3) % 6 - 3) < 1.1), I('red_concrete'), I('smooth_quartz'))))(_frame((X, Y, Z), A, B, (.6, 0, 1))))
    # ---- the iron club left standing on the other side
    A = (84, top(80, -66) - 8, -62); B = (98, 58, -70)
    rad = lambda t, L: np.where(t > L * .36, 3.0 + 3.2 * np.clip((t / L - .36) / .5, 0, 1), 1.9)
    stick(g, A, B, (0, 0, 1), 11, lambda t, s, w, L: (t > 0) & (t < L) & (np.hypot(s, w) < rad(t, L)), lambda X, Y, Z, ax: (lambda f: np.where(np.abs(f[0] - f[3] * .36) < 1.2, I('gold_block'), np.where(f[0] < f[3] * .36, np.where((f[0] + f[1]) % 4 < 2, I('purple_terracotta'), I('black_concrete')), I('polished_blackstone'))))(_frame((X, Y, Z), A, B, (0, 0, 1))))
    def studs(t, s, w, L):
        an = np.arctan2(w, s) / (2 * math.pi) * 8; row = np.floor((t - L * .42) / 5)
        an = an + (row % 2) * .5; k = np.abs(an - np.round(an))
        return (t > L * .42) & (t < L * .97) & (np.abs((t - L * .42) % 5 - 2.5) < 1.1) & (k < .16) & (np.hypot(s, w) < rad(t, L) + 1.5) & (np.hypot(s, w) > rad(t, L) - .6)
    stick(g, A, B, (0, 0, 1), 12, studs, 'iron_block')
    # ---- the great umbrella and its lanterns
    ux, uz = 78, 80; uy = top(ux, uz); ua = 47; UR = 23
    g.fill((ux - 3, uy - 4, uz - 3), (ux + 3, ua + 4, uz + 3), lambda X, Y, Z: np.hypot(X - ux - .5, Z - uz - .5) < 1.7, 'dark_oak_planks')
    g.box(ux - 4, uy - 5, uz - 4, ux + 4, uy + 2, uz + 4, 'stone_bricks')
    def can(X, Y, Z):
        q = np.hypot(X - ux - .5, Z - uz - .5); an = np.arctan2(Z - uz - .5, X - ux - .5) / (2 * math.pi) * 16; k = np.abs(an - np.round(an)) * 2
        return (q < UR - 1.6 * k ** 2 * 0 - 1.2 * (1 - k)) & (np.abs(Y - (ua - q * .30 - (q / UR) ** 3 * 3 + (1 - k) * .0)) < .95)
    def cm_(X, Y, Z, ax):
        q = np.hypot(X - ux - .5, Z - uz - .5); an = np.arctan2(Z - uz - .5, X - ux - .5) / (2 * math.pi) * 16; k = np.abs(an - np.round(an)) * q * .39 + .2 * (q > 12)
        v = np.where((q > 12) & (q < 16.5), I('white_concrete'), np.where(q > UR - 2.4, I('gold_block'), I('red_concrete')))
        return np.where((k < .55) & (q < UR - 2.4), I('red_terracotta'), np.where(q < 3, I('polished_blackstone'), v))
    g.fill((ux - 25, ua - 14, uz - 25), (ux + 25, ua + 3, uz + 25), can, cm_)
    for k in range(12):
        an = (k + .5) / 12 * 2 * math.pi; x, z = int(ux + math.cos(an) * 19.5), int(uz + math.sin(an) * 19.5)
        y = g.top(x, z, ua + 2, 20)
        if y:
            t0 = y
            while g.get(x, t0 - 1, z): t0 -= 1
            for q in range(1, 2 + k % 3): g.set(x, t0 - q, z, 'dark_oak_planks')
            lantern(g, x, t0 - 2 - k % 3, z)
    # ---- the sacred tree
    tx, tz = -86, -68; ty = top(tx, tz)
    limbs = [([(tx, ty - 5, tz), (tx - 3, ty + 12, tz + 3), (tx - 1, ty + 26, tz - 2)], 6.2, 3.6)]
    for an, L, y0, y1 in ((.4, 19, 18, 34), (1.9, 17, 15, 30), (3.1, 21, 20, 33), (4.4, 18, 17, 36), (5.4, 15, 24, 42), (2.5, 9, 25, 45)):
        limbs.append(([(tx - 2, ty + y0, tz), (tx + math.cos(an) * L * .5, ty + y0 + 5, tz + math.sin(an) * L * .5), (tx + math.cos(an) * L, ty + y1, tz + math.sin(an) * L)], 2.6, 1.0))
    for pts, r0, r1 in limbs[1:]:                                       # leaves first, wood shows through them
        e = pts[-1]
        for q in range(4):
            c = np.array(e) + rng.normal(0, 1, 3) * (5, 2, 5); s = rng.uniform(6.5, 10)
            g.fill(c - s - 2, c + s + 2, lambda X, Y, Z: (((X - c[0]) / s) ** 2 + ((Y - c[1]) / (s * .55)) ** 2 + ((Z - c[2]) / s) ** 2 + np.sin(X * 1.3) * np.sin(Y * 1.7) * np.sin(Z * 1.1) * .35) < 1, LEAF, 'air')
    for pts, r0, r1 in limbs:
        b = bent(pts, 12); lo = np.min(b, 0) - 8; hi = np.max(b, 0) + 8
        g.fill(lo, hi, lambda X, Y, Z: np.min([cap((X, Y, Z), b[i], b[i + 1], r0 + (r1 - r0) * i / 11, r0 + (r1 - r0) * (i + 1) / 11) for i in range(11)], 0) < 0, [('dark_oak_wood[axis=y]', 3), ('spruce_wood[axis=y]', 2)])
    rope(g, [(tx - 1.5 + math.cos(q) * 6.6, ty + 9, tz + 1.5 + math.sin(q) * 6.6) for q in np.linspace(0, 2 * math.pi, 17)], 1.6, 5)
    # ---- fire bowls between the rocks
    for k in range(10):
        an = math.pi / 10 + k * math.pi / 5
        if k in (2, 7): continue                                        # the stairs and the castle's way stay open
        x, z = int(math.cos(an) * 95), int(math.sin(an) * 95); y = top(x, z)
        g.box(x - 1, y - 2, z - 1, x + 1, y + 3, z + 1, 'polished_blackstone'); g.box(x - 2, y + 4, z - 2, x + 2, y + 4, z + 2, 'polished_blackstone')
        g.box(x - 1, y + 5, z - 1, x + 1, y + 5, z + 1, 'shroomlight'); g.set(x, y + 6, z, 'shroomlight')
    v = g.to_vox()
    meta = dict(universo='onepiece', personagem='Joy Boy', lugar='Onigashima', nome='Topo de Onigashima',
                canon='O topo de Onigashima, a ilha que o Kaido carregou pelo céu em cima das nuvens de fogo, onde o Luffy de Gear 5 derrubou ele.',
                R=R, altura=90, raioFixo=True, fundo=True, aberto=True, ceu=['#5b78b8', '#f7b98a'], neblina=[190, 520],
                queda=-DEEP - 6, jogador=[0, 1, 24], desafiante=[0, 1, -24], camLado=[92, 62, 128], alvoY=8)
    return v, meta
