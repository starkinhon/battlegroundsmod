"""The seven Jujutsu souls in the very place of their scene (Stark 2026-12-30: "do msm jeito q eu ja falei" = arena_esferas), on the
bones of arena_lugares: one flat level of fight of radius 110, 41 solid blocks over bedrock, things to break far from each other,
the scenery outside the invisible wall.

  sugisawa    Itadori  the school of Sendai, the night he swallows the finger
  esgoto      Nanami   the sewers where Mahito lives: vaults on brick columns, the canal, the mouths of the tunnels
  estacao     Choso    Shibuya station under the ground: columns, gates, the stopped trains
  intercambio Todo     the woods of the exchange event at dusk, Hanami's roots
  yasohachi   Nobara   the ravine under the Yasohachi bridge, at night
  kyoto       Miwa     the school of Kyoto: the great stair and the hall with its doors open, in autumn
  toquio      Inumaki  the school of Tokyo: dark wooden halls climbing the wooded hill"""
import math
import numpy as np
from grid import fbm, cap, bent
from arena_lugares import Land, spots, end, R, FLAT, DEEP, EXT
from arena_esferas import ball, boulder, core_solid, lake

S = 'soulsbattlegrounds:'; P = '[persistent=true]'
CED, CED2 = S + 'folhas_de_cedro' + P, S + 'folhas_de_cedro_clara' + P
GRN, GRN2, GRN3 = S + 'folhas_da_folha' + P, S + 'folhas_da_folha_clara' + P, S + 'folhas_da_folha_escura' + P
NIG, NIG2 = 'dark_oak_leaves' + P, 'oak_leaves' + P
MAP = [S + 'folhas_de_bordo_' + c + P for c in ('vermelhas', 'laranjas', 'carmim', 'douradas')]
flo = lambda a: np.floor(a).astype(int)

# ---- shared pieces ----------------------------------------------------------------------------------------------------
def cedar(L, x, z, H, s, leaf=(CED, CED2), log='spruce_log', bare=.36, y0=None, trunk=1.3):
    """A Japanese cedar: a straight trunk, the crown in ragged tiers that begins well over the heads."""
    g = L.g; rng = g.rng; y0 = L.at(x, z) if y0 is None else y0; ph = rng.uniform(0, 6, 3); a, b = g.id(leaf[0]), g.id(leaf[1]); y1 = y0 + H * bare
    g.fill((x - 4, y0 - 2, z - 4), (x + 4, y0 + H * .80, z + 4), lambda X, Y, Z: np.hypot(X - x, Z - z) < trunk * (1.05 - .85 * (Y - y0) / H) + .9 * np.clip(1 - (Y - y0) / 4, 0, 1), log)
    def f(X, Y, Z):
        u = (Y - y1) / (y0 + H - y1); t = np.arctan2(Z - z, X - x); tier = 1 - ((Y - y1) / 4.3 + .16 * np.sin(t * 2 + ph[0])) % 1
        return (np.hypot(X - x, Z - z) < s * np.clip(1.04 - u, 0, 1) ** .8 * (.52 + .55 * tier) * (1 + .16 * np.sin(t * 3 + ph[1] + Y * .5) + .10 * np.sin(t * 7 + ph[2] - Y * .8)) * np.clip(u * 7 + .45, 0, 1)) & (u < 1)
    g.fill((x - s * 1.4, y1 - 2, z - s * 1.4), (x + s * 1.4, y0 + H, z + s * 1.4), f, lambda X, Y, Z, ax: np.where(fbm(*ax, 5, 2, 9401) > .1, b, a), 'air')

def broad(L, x, z, s, leaf, log='oak_log', y0=None, up=1.0):
    """A round-headed tree: forked trunk, five or six heads of leaves."""
    g = L.g; rng = g.rng; y0 = L.at(x, z) if y0 is None else y0; k = s * 1.25 * up + 2; t0 = rng.uniform(0, 6)
    g.fill((x - 3, y0 - 2, z - 3), (x + 3, y0 + k + 1, z + 3), lambda X, Y, Z: np.hypot(X - x, Z - z) < s * .15 + .45 + .7 * np.clip(1 - (Y - y0) / 3, 0, 1), log)
    heads = [((x, y0 + k + s * .75, z), s * .82)]
    for j in range(5): a = t0 + j * 1.257 + rng.uniform(-.3, .3); heads.append(((x + math.cos(a) * s * .8, y0 + k + s * rng.uniform(.15, .6), z + math.sin(a) * s * .8), s * rng.uniform(.5, .68)))
    for i, (c, q) in enumerate(heads):
        p = (x, y0 + k * .6, z); g.fill(np.minimum(p, c) - 1, np.maximum(p, c) + 1, lambda X, Y, Z: cap((X, Y, Z), p, c, .75, .55) < 0, log, 'air')
        ball(g, c, q, leaf[1] if i % 3 == 2 else leaf[0], 1.25, 'air')

def slab_mat(g, ids, sx, sz, joint):
    """Paving of slabs sx by sz, every other row shifted by half."""
    def m(X, Z):
        x, z = flo(X), flo(Z); row = z // sz; q = x + (row % 2) * (sx // 2); return ((z % sz == 0) | (q % sx == 0)), (np.abs(np.sin((q // sx) * 12.99 + row * 78.23)) * 43758.5) % 1
    return m

def hall(L, x, z, w, d, h, y=None, base=2, tiers=1, tile=('deepslate_tiles', 'polished_deepslate'), wood='dark_oak', wall='smooth_quartz', open_front=0, over=5, turn=False, front=1, steps=True, posts_only=False, walk=3, lamp=True):
    """A Japanese hall. w, d: half length along the ridge and half depth. turn: the ridge runs along z. front: which long side has the
    stair. open_front: how many bays stand with their doors open. Hip-and-gable roof, tiled, its corners turned up."""
    g = L.g; I = g.id; low = min(L.at(x + a, z + b) for a in (-w, 0, w) for b in (-d, 0, d)) if not turn else min(L.at(x + a, z + b) for a in (-d, 0, d) for b in (-w, 0, w))
    y = L.at(x, z) if y is None else y; plank, log, slog = wood + '_planks', wood + '_log[axis=y]', 'stripped_' + wood + '_wood[axis=y]'
    uv = (lambda X, Z: (Z - z - .5, (X - x - .5) * front)) if turn else (lambda X, Z: (X - x - .5, (Z - z - .5) * front))
    def part(a, b, y0, y1, fn, mat, where=None):
        p, q = (b, a) if turn else (a, b)
        def m(X, Y, Z, ax): u, v = uv(X, Z); return mat(u, v, Y)
        g.fill((x - p - 1, y0, z - q - 1), (x + p + 1, y1, z + q + 1), lambda X, Y, Z: fn(*uv(X, Z), Y), m if callable(mat) else mat, where)
    B = base; W, D = w + walk, d + walk
    part(W + 1, D + 1, min(low, y) - 2, y + B - 1, lambda u, v, Y: (np.abs(u) < W + 1) & (np.abs(v) < D + 1), 'stone_bricks')
    part(W, D, y + B, y + B, lambda u, v, Y: (np.abs(u) < W + .6) & (np.abs(v) < D + .6), plank)
    if steps:
        sw = min(w - 2, 9 if w < 30 else 16)
        part(sw, D + B * 1 + 2, y, y + B, lambda u, v, Y: (np.abs(u) < sw) & (v > D) & (v < D + 1 + (y + B - np.floor(Y)) * 1.0), 'stone_bricks')
    fy = y + B + 1; cw, cd, ch = w, d, h
    for t in range(tiers):
        y1 = fy + ch - 1; bay = 5; k = max(1, open_front)
        def walls(u, v, Y): return ((np.abs(u) > cw - 1) | (np.abs(v) > cd - 1)) & (np.abs(u) < cw + .1) & (np.abs(v) < cd + .1)
        def skin(u, v, Y):
            along = np.where(np.abs(v) > cd - 1, u + cw, v + cd); a = flo(along); post = (a % bay == 0) | ((np.abs(u) > cw - 1) & (np.abs(v) > cd - 1)); yy = flo(Y) - fy; lat = (a % bay == 0) | (yy % 3 == 0)
            r = np.where(yy < 2, I(plank), np.where(yy >= ch - 2, I(slog), np.where(yy == ch - 3, I(wall), np.where((np.abs(v) > cd - 1) & (yy < ch - 3), np.where(yy % 3 == 1, I(slog), I(wall)), I(wall)))))
            return np.where(post, I(log), r)
        if posts_only: part(cw, cd, fy, y1, lambda u, v, Y: walls(u, v, Y) & ((np.abs(u) > cw - 1.1) & ((np.abs(v) > cd - 1.1) | (np.abs(v) < 1)) | (np.abs(v) > cd - 1.1) & (np.abs(u) < 1) & (cw > 7) | (Y > y1 - 1.1)), log)
        else: part(cw, cd, fy, y1, walls, skin)
        if open_front and t == 0:
            for j in range(open_front):
                c = (j - (open_front - 1) / 2) * 15; part(cw, cd, fy, y1 - 3, lambda u, v, Y: (v > cd - 1.2) & (np.abs(u - c) < 4.6), None)
                part(cw, cd + 4, fy, y1 - 4, lambda u, v, Y: (np.abs(np.abs(u - c) - 5) < .55) & (v > cd - .5) & (v < cd + 3.2), plank)
            part(cw, cd, fy, y1 - 3, lambda u, v, Y: (np.abs(u) < cw - 1) & (np.abs(v + cd - 1.5) < .6), 'black_concrete'); part(cw, cd, fy, fy + 1, lambda u, v, Y: (np.abs(u) < 3) & (np.abs(v + cd - 5) < 1.2), 'red_wool')
        # the roof
        o = over; eW, eD = cw + o, cd + o; ry = y1 + 1; last = t == tiers - 1; cut = cd + o if last else o + 2
        tt = lambda e: .42 * e + .021 * e * e
        def top(u, v):
            eu, ev = eW - np.abs(u), eD - np.abs(v); a = np.where((np.abs(u) < cw - 1.5) & last, ev, np.minimum(eu, ev)); lift = 2.4 * np.clip(1 - eu / 8, 0, 1) * np.clip(1 - ev / 8, 0, 1) + .8 * np.clip(1 - np.minimum(eu, ev) / 3, 0, 1) * np.clip((np.abs(u) / eW) ** 4 + (np.abs(v) / eD) ** 4 - .5, 0, 1)
            return ry - 1.2 + tt(np.clip(a, 0, cut)) + lift
        rh = int(tt(cut)) + 4; I1, I2 = I(tile[0]), I(tile[1])
        def tiles(u, v, Y): return np.where((np.where(eD - np.abs(v) <= eW - np.abs(u), flo(u), flo(v)) % 3 == 0), I2, I1)
        ins = lambda u, v: (np.abs(u) < eW) & (np.abs(v) < eD)
        part(eW, eD, ry - 2, ry + rh, lambda u, v, Y: ins(u, v) & (Y < top(u, v) + .9) & (Y > top(u, v) - 1.1), tiles)
        part(cw, cd, ry - 1, ry + rh, lambda u, v, Y: (np.abs(u) < cw - (.4 if last else 0)) & (np.abs(v) < cd) & (Y <= top(u, v) - 1.1), wall if last else plank)
        part(eW - 1, eD - 1, ry - 3, ry - 1, lambda u, v, Y: ins(u, v) & (Y > top(u, v) - 2.1) & (Y <= top(u, v) - 1.1) & (((flo(u) % 2 == 0) & (np.abs(v) > cd)) | ((flo(v) % 2 == 0) & (np.abs(u) > cw))), plank, 'air')
        if last:
            yy = ry - 1 + int(tt(eD)); part(cw, 1, yy, yy + 1, lambda u, v, Y: (np.abs(u) < cw) & (np.abs(v) < 1.1), 'polished_blackstone'); part(cw + 1, 1, yy + 2, yy + 3, lambda u, v, Y: (np.abs(np.abs(u) - cw + 1) < 1.1) & (np.abs(v) < .6), 'polished_blackstone')
        else:
            fy = ry + int(tt(cut)) ; cw, cd, ch = cw - 3, cd - 3, max(5, ch - 3)
        if lamp and t == 0:
            for a in (-1, 1):
                for u0 in (min(cw - 3, 8),): part(cw, cd + 2, y1 - 2, y1 - 1, lambda u, v, Y: (np.abs(u - a * u0) < .6) & (np.abs(v - (cd if last else cd + 3) - 1.5) < .6), 'ochre_froglight[axis=y]')
    return ry

def pagoda(L, x, z, n, w, wood='red_terracotta', wall='smooth_quartz', y=None):
    g = L.g; I = g.id; y = L.at(x, z) if y is None else y; g.box(x - w - 3, y - 6, z - w - 3, x + w + 3, y + 2, z + w + 3, 'stone_bricks'); y += 3
    for t in range(n):
        q = w - t * 1.1; H = 8 - (t > 1)
        def skin(X, Y, Z, ax): a = np.where(np.abs(Z - z - .5) > q - 1, flo(X - x + 40), flo(Z - z + 40)); yy = flo(Y) - y; return np.where((a % 4 == 0) | (yy >= H - 2) | (yy == 0), I(wood), I(wall))
        g.fill((x - w, y, z - w), (x + w, y + H - 1, z + w), lambda X, Y, Z: np.maximum(np.abs(X - x - .5), np.abs(Z - z - .5)) < q, skin); e = q + 5.5
        def top(X, Z): u, v = np.abs(X - x - .5), np.abs(Z - z - .5); m = e - np.maximum(u, v); return y + H - 1 + .36 * m + .03 * m * m + 1.8 * np.clip(1 - (e - np.minimum(u, v)) / 6, 0, 1)
        g.fill((x - e, y + H - 2, z - e), (x + e, y + H + 7, z + e), lambda X, Y, Z: (np.maximum(np.abs(X - x - .5), np.abs(Z - z - .5)) < e) & (Y < top(X, Z) + .9) & ((Y > top(X, Z) - 1.1) | (np.maximum(np.abs(X - x - .5), np.abs(Z - z - .5)) < q)) & (Y < y + H + (99 if t == n - 1 else 3)),
               lambda X, Y, Z, ax: np.where(np.where(np.abs(X - x - .5) > np.abs(Z - z - .5), flo(Z), flo(X)) % 3 == 0, I('polished_deepslate'), I('deepslate_tiles')))
        y += H + 2
    y = g.top(x, z, y + 12) or y; g.box(x, y, z, x, y + 13, z, 'gold_block')
    for k in range(3, 11, 2): g.box(x - 1, y + k, z - 1, x + 1, y + k, z + 1, 'gold_block')

def lantern(g, x, y, z, big=0):
    """A stone lantern with its light."""
    b = 'smooth_stone'; g.box(x - 1 - big, y, z - 1 - big, x + 1 + big, y, z + 1 + big, b); g.box(x, y + 1, z, x, y + 2 + big, z, 'andesite'); y += 3 + big; g.box(x - 1, y, z - 1, x + 1, y, z + 1, b); g.box(x, y + 1, z, x, y + 1, z, 'ochre_froglight[axis=y]')
    if big: [g.box(x + a, y + 1, z + c, x + a, y + 1, z + c, b) for a in (-1, 1) for c in (-1, 1)]
    g.box(x - 1 - big, y + 2, z - 1 - big, x + 1 + big, y + 2, z + 1 + big, b); g.box(x, y + 3, z, x, y + 3, z, 'andesite')

def root(L, x, z, way, reach, high, q, knot=True):
    """One of Hanami's roots: it breaks out of the ground, arches and dives in again; some end in a ball of woven wood."""
    g = L.g; c, s = math.cos(way), math.sin(way); y = L.at(x, z); e = (x + c * reach, (y + high * .95) if knot else L.at(x + c * reach, z + s * reach) - 2, z + s * reach); side = g.rng.uniform(-.25, .25) * reach
    pts = bent([(x, y - 3, z), (x + c * reach * .1 - s * side, y + high * 1.5, z + s * reach * .1 + c * side), (x + c * reach * .75, y + high * 1.5, z + s * reach * .75), e], 13); ph = g.rng.uniform(0, 6)
    ids = np.array([g.id(b) for b in ('stripped_dark_oak_wood[axis=y]', 'dark_oak_wood[axis=y]', 'spruce_wood[axis=y]')])
    for i, (a, b) in enumerate(zip(pts, pts[1:])):
        r0 = q * (1.15 - .045 * i); g.fill(np.minimum(a, b) - q * 1.4, np.maximum(a, b) + q * 1.4, lambda X, Y, Z: cap((X, Y, Z), a, b, r0, r0 * .96) < 0, lambda X, Y, Z, ax: ids[np.clip(flo((np.sin((X + Z) * .9 + Y * .55 + ph) + 1.1) * 1.4), 0, 2)])
    if knot: ball(g, e, q * 1.75, lambda X, Y, Z, ax: np.where((np.sin(X * 1.3 + Y) * np.sin(Z * 1.3 - Y) > .15), g.id('stripped_spruce_wood[axis=y]'), g.id('dark_oak_wood[axis=y]')))

def ringed(rng, n, q0, q1, gap, tries=4000, ok=None):
    """Scattered places between two radii, at least gap apart."""
    out = []
    for _ in range(tries):
        t = rng.uniform(0, 2 * math.pi); q = math.sqrt(rng.uniform(q0 * q0, q1 * q1)); x, z = round(math.cos(t) * q), round(math.sin(t) * q)
        if (ok is None or ok(x, z)) and all((x - a) ** 2 + (z - b) ** 2 > gap * gap for a, b in out): out.append((x, z))
        if len(out) >= n: break
    return out

STONE = [('dirt', 1), ('coarse_dirt', 2), ('stone', 6), ('andesite', 5), ('stone', 8), ('tuff', 8), ('deepslate', 12)]

# ---- Itadori ----------------------------------------------------------------------------------------------------------
def school(g, rng, x0, x1, z0, z1, floors, face, lit=.08, y=1, fh=7):
    """A block of classrooms: long bands of windows between concrete floors. face: '+z', '+x' or '-x', the side of the corridor."""
    I = g.id; W, C, B, G, N = (I(b) for b in ('white_concrete', 'light_gray_concrete', 'black_concrete', 'cyan_terracotta', 'ochre_froglight[axis=y]')); H = floors * fh; seed = rng.random((400, 12))
    def m(X, Y, Z, ax):
        ex = (X < x0 + 1) | (X > x1); ez = (Z < z0 + 1) | (Z > z1); a = np.where(ez, flo(X - x0), flo(Z - z0)); v = flo(Y) - y; f = v % fh; bay = a // 9; u = a % 9; on = seed[np.clip(bay, 0, 399), np.clip(v // fh, 0, 11)] < lit
        w = (f >= 2) & (f <= 5) & (u >= 1); r = np.where(f == 6, C, np.where(u == 0, C, W)); r = np.where(w, np.where((u == 3) | (u == 6), C, np.where(on & (u % 2 == 0), N, G)), r); return np.where(v >= H - 1, C, r)
    g.fill((x0, y, z0), (x1, y + H - 1, z1), lambda X, Y, Z: (X < x0 + 1) | (X > x1) | (Z < z0 + 1) | (Z > z1) | (flo(Y - y) % fh == fh - 1), m)
    t = y + H                                                                                   # the roof: rail, water tank, stair hut
    for a, b, c, d in ((x0, z0, x1, z0), (x0, z1, x1, z1), (x0, z0, x0, z1), (x1, z0, x1, z1)): g.box(a, t, b, c, t, d, 'light_gray_concrete'); g.box(a, t + 1, b, c, t + 3, d, 'iron_bars')
    return t

def suburb(L, rng, n, q0, q1, ok, roofs=('cyan_terracotta', 'deepslate_tiles', 'brown_terracotta', 'gray_concrete')):
    """The houses of the town: two floors, a hipped roof, here and there a window lit."""
    g = L.g; put = []
    for x, z in ringed(rng, n, q0, q1, 19, 6000, ok):
        w, d, y = int(rng.integers(5, 8)), int(rng.integers(5, 8)), L.at(x, z); lo = min(L.at(x + a, z + b) for a in (-w, w) for b in (-d, d)); c = ('smooth_quartz', 'white_terracotta', 'light_gray_terracotta', 'smooth_sandstone')[rng.integers(4)]
        g.box(x - w, lo - 1, z - d, x + w, y + 9, z + d, c)
        for s in (-1, 1):
            for yy in (3, 7):
                for k in range(-w + 2, w - 1, 4): g.box(x + k, y + yy, z + s * d, x + k + 1, y + yy + 1, z + s * d, 'ochre_froglight[axis=y]' if rng.random() < .16 else 'cyan_terracotta')
                for k in range(-d + 2, d - 1, 4): g.box(x + s * w, y + yy, z + k, x + s * w, y + yy + 1, z + k + 1, 'ochre_froglight[axis=y]' if rng.random() < .16 else 'cyan_terracotta')
        r = roofs[rng.integers(len(roofs))]; e = min(w, d) + 1
        g.fill((x - w - 1, y + 10, z - d - 1), (x + w + 1, y + 10 + e, z + d + 1), lambda X, Y, Z: np.minimum(w + 1.6 - np.abs(X - x - .5), d + 1.6 - np.abs(Z - z - .5)) > (Y - y - 10) * 1.25, r); put.append((x, z))
    return put

def sugisawa():
    L = Land(9410, 130); g = L.g; rng = g.rng; X, Z, r, AX, AZ = L.X, L.Z, L.r, np.abs(L.X), np.abs(L.Z); n1, n2, n3 = L.n(60, 3, 1), L.n(18, 3, 2), L.n(5, 2, 3)
    hill = np.clip((r - 178) / 26, 0, 1); h = np.floor(hill * hill * (5 + n1 * 9))
    ov = np.hypot(X / 66, Z / 92) * 79; lane = (np.abs(ov - 79) < .6) | (np.abs(ov - 84.5) < .55) | (np.abs(ov - 90) < .55) | (np.abs(ov - 95.5) < .6); track = (ov > 79) & (ov < 95.5)
    pitch = ((np.abs(AX - 34) < .6) & (AZ < 58) | (np.abs(AZ - 58) < .6) & (AX < 34) | (AZ < .6) & (AX < 34) | (np.abs(r - 11) < .6) | (np.abs(AX - 17) < .6) & (AZ > 42) & (AZ < 58) | (np.abs(AZ - 42) < .6) & (AX < 17))
    yard = (Z < -101) | (AX > 104) | (Z > 104); street = np.abs(Z - 137) < 6; walk = (np.abs(X) < 8) & (Z > 100) & (Z < 130) | (np.abs(Z + 122) < 7) & (AX < 118)
    top = L.ids((n2 > .2, 'light_gray_terracotta'), (n3 + n2 * .5 > .7, 'mud_bricks'), (track, 'terracotta'), (track & (n2 + n3 * .4 > .4), 'granite'), (lane | pitch, 'white_concrete'), (yard, 'grass_block'), (yard & (n3 > .35), 'coarse_dirt'), (walk, 'polished_andesite'), (walk & ((flo(X) % 6 == 0) | (flo(Z) % 6 == 0)), 'stone'),
                (r > 178, 'grass_block'), (street, 'gray_concrete'), (street & (np.abs(Z - 137) < .8) & (flo(X) % 11 < 6), 'white_concrete'), base='packed_mud')
    L.lay(h, top, STONE); L.strew((top == g.id('grass_block')), .12, 'short_grass')
    # the main building closes the north, the old wing the west, the gymnasium the east
    T = school(g, rng, -94, 94, -164, -138, 4, '+z'); school(g, rng, -160, -136, -128, 58, 3, '+x')
    g.box(-15, 1, -139, 15, 40, -134, 'white_concrete'); g.box(-13, 1, -133, 13, 8, -126, None); g.box(-14, 8, -134, 14, 9, -124, 'light_gray_concrete')          # entrance and clock
    for a in (-13, 12): g.box(a, 1, -126, a + 1, 7, -125, 'light_gray_concrete')
    g.box(-10, 1, -134, 9, 6, -134, 'cyan_terracotta'); [g.box(k, 1, -134, k, 6, -134, 'light_gray_concrete') for k in range(-10, 11, 4)]
    for k in (-9, 6): g.box(k, 12, -134, k + 2, 26, -134, 'cyan_terracotta')
    g.fill((-7, 26, -134), (7, 40, -133), lambda X, Y, Z: np.hypot(X - .5, Y - 33.5) < 5.6, 'light_gray_concrete'); g.fill((-7, 26, -133), (7, 40, -133), lambda X, Y, Z: np.hypot(X - .5, Y - 33.5) < 4.7, 'sea_lantern'); g.box(0, 33, -132, 0, 36, -132, 'black_concrete'); g.box(0, 33, -132, 3, 33, -132, 'black_concrete')
    g.box(38, T, -158, 56, T + 7, -146, 'white_concrete'); g.box(44, T, -146, 47, T + 4, -146, 'gray_concrete'); g.fill((-52, T, -160), (-38, T + 10, -144), lambda X, Y, Z: np.hypot(X + 45, Z + 152) < 6, 'light_blue_terracotta')
    # where the curse went through: the corner of the third floor torn open, the rubble on the grass under it
    bite = lambda X, Y, Z: ((X - 66) / 13) ** 2 + ((Y - 25) / 9) ** 2 + ((Z + 136) / 11) ** 2 + .5 * fbm(X.ravel(), Y.ravel(), Z.ravel(), 6, 2, 9413) < 1
    g.fill((48, 12, -150), (84, 38, -136), bite, None)
    for _ in range(26): boulder(g, 66 + rng.uniform(-17, 17), 0, -131 + rng.uniform(-4, 6), rng.uniform(1, 2.6), [('light_gray_concrete', 2), ('white_concrete', 2)])
    x0, x1, z0, z1 = 126, 166, -74, 30; g.box(x0, 1, z0, x1, 17, z1, 'light_gray_concrete'); g.box(x0 + 2, 1, z0 + 2, x1 - 2, 17, z1 - 2, None)
    g.fill((x0 - 2, 17, z0 - 2), (x1 + 2, 34, z1 + 2), lambda X, Y, Z: np.abs(np.hypot((X - 146.5) * .62, Y - 17) - 14) < 1.1, 'cyan_terracotta'); [g.fill((x0, 18, q), (x1, 32, q), lambda X, Y, Z: np.hypot((X - 146.5) * .62, Y - 17) < 13.5, 'white_concrete') for q in (z0, z1)]
    for q in range(z0 + 5, z1 - 6, 11): g.box(x0, 9, q, x0, 14, q + 6, 'ochre_froglight[axis=y]' if (q // 11) % 4 == 0 else 'cyan_terracotta'); g.box(x0, 1, q + 2, x0, 5, q + 5, 'gray_concrete') if (q // 11) % 3 == 0 else None
    # the wall and the gate on the street
    for a, b in ((-112, -10), (10, 112)): g.box(a, 1, 127, b, 4, 128, 'light_gray_concrete')
    for a in (-11, 9): g.box(a, 1, 126, a + 2, 8, 129, 'bricks')
    lights = [(sx * 76, sz * 58) for sx in (-1, 1) for sz in (-1, 1)]
    for x, z in lights:                                                                          # the masts of the sports ground
        g.box(x, 1, z, x, 27, z, 'iron_block'); s = 1 if x > 0 else -1; g.box(x - 3, 26, z, x + 3, 30, z, 'gray_concrete'); g.box(x - 3, 27, z - (1 if z > 0 else -1), x + 3, 29, z - (1 if z > 0 else -1), 'sea_lantern')
    for s in (-1, 1):                                                                            # the goals
        z = s * 58; [g.box(a, 1, z, a, 6, z, 'white_concrete') for a in (-9, 9)]; g.box(-9, 6, z, 9, 6, z, 'white_concrete'); g.box(-8, 1, z + s * 4, 8, 4, z + s * 4, 'iron_bars'); [g.box(a, 1, z + s, a, 5, z + s * 4, 'iron_bars') for a in (-9, 9)]
    for i, (x, z) in enumerate(spots(rng, 37, 4, 26, 13)):
        x, z = round(x), round(z); k = i % 5
        if any(math.hypot(x - a, z - b) < 14 for a, b in lights) or (abs(x) < 15 and abs(abs(z) - 60) < 12): continue
        if k in (0, 3): broad(L, x, z, rng.uniform(4.6, 6), (NIG, NIG2), 'dark_oak_log')
        elif k == 1 and math.hypot(x / 66, z / 92) > 1.03:                                                                             # the store of the sports club
            g.box(x - 6, 1, z - 4, x + 6, 7, z + 4, 'light_gray_concrete'); g.box(x - 7, 8, z - 5, x + 7, 8, z + 5, 'cyan_terracotta'); g.box(x - 3, 1, z + 4, x + 2, 5, z + 4, 'gray_concrete'); g.box(x - 5, 1, z - 3, x + 5, 7, z + 3, None)
        elif k in (1, 2):                                                                             # the stand: four concrete steps
            for q in range(5): g.box(x - 8, 1, z - 4 + q * 2, x + 8, 1 + q * 2, z - 3 + q * 2, 'light_gray_concrete' if q % 2 else 'smooth_stone')
        else:                                                                                    # the drinking fountains under their roof
            g.box(x - 6, 1, z - 1, x + 6, 3, z + 1, 'smooth_stone'); g.box(x - 5, 3, z, x + 5, 3, z, 'light_blue_terracotta'); [g.box(x + a, 1, z - 3, x + a, 7, z - 3, 'iron_block') for a in (-7, 7)]; g.box(x - 8, 8, z - 4, x + 8, 8, z + 3, 'cyan_terracotta')
    for x, z in ringed(rng, 60, 118, 178, 13, 4000, lambda x, z: -121 < z < 124 and not (x < -124 and z < 66) and not (x > 118 and -82 < z < 38) or z < -172): broad(L, x, z, rng.uniform(4.5, 7), (NIG, NIG2), 'dark_oak_log')
    suburb(L, rng, 60, 128, 198, lambda x, z: z > 152 or z > 66 and abs(x) > 122 and z < 122 or z > 146 or z < -176)
    core_solid(g, (NIG, NIG2), 'green_concrete')
    return end(L, universo='jujutsu', personagem='Itadori', lugar='Colégio Sugisawa', nome='Colégio Sugisawa à noite',
               canon='O colégio do Itadori em Sendai na noite em que ele engole o dedo do Sukuna: o campo de terra com a pista, o prédio com o relógio, o buraco que a maldição abriu no terceiro andar e o ginásio.',
               ceu=['#06161c', '#12333a'], luz=[.60, .74, .82], neblina=[150, 420], tints=dict(grass=(96, 150, 96), foliage=(70, 130, 80), water=(50, 110, 150)))

# ---- closed places ----------------------------------------------------------------------------------------------------
def lamps(g, ok, layers, level=14, near=113):
    """Invisible lights: (step, y) layers, away from the invisible wall and only where there is air."""
    lamp = g.id('light[level=%d]' % level); lo = g.lo
    for step, y in layers:
        for i, x in enumerate(range(-200, 201, step)):
            for z in range(-200 + (i % 2) * step // 2, 201, step):
                q = math.hypot(x, z)
                if abs(q - R - .5) > 3 and ok(x, z) and g.a[x - lo[0], y - lo[1], z - lo[2]] == 0: g.a[x - lo[0], y - lo[1], z - lo[2]] = lamp

def closed(L, **m):
    base = dict(skyLight=0, clara=True, luzMinima=8, luzAlvo=(0, 14), flutua=[(-300, -300, -300, 300, 300, 300)]); base.update(m); return end(L, **base)

def esgoto():
    L = Land(9420, 66); g = L.g; rng = g.rng; I = g.id; X, Z, r, a = L.X, L.Z, L.r, L.a; n1, n2, n3 = L.n(40, 3, 1), L.n(13, 3, 2), L.n(5, 2, 3)
    WALL, TUN, NT = 144, 13, 8; k = np.round(a / (2 * math.pi) * NT) * 2 * math.pi / NT; off = np.abs(-X * np.sin(k) + Z * np.cos(k)); fwd = X * np.cos(k) + Z * np.sin(k)
    tun = (off < TUN) & (r > WALL - 3) & (fwd < 200); canal = (r > 121) & (r < 133) | (off < 5) & (fwd > 121) & (fwd < 200); room = (r < WALL) | tun
    h = np.where(canal, -5, 0); jx, jz = flo(X) % 6 == 0, flo(Z) % 6 == 0; wet = n1 + n2 * .5 > .22
    top = L.ids((jx | jz, 'stone_bricks'), (wet, 'cyan_terracotta'), (n2 + n3 * .4 > .5, 'mossy_stone_bricks'), (n2 < -.5, 'cracked_stone_bricks'), ((r > 118) & (r < 136) & ~canal, 'polished_deepslate'), (canal, 'mud'), base='polished_andesite')
    L.lay(h, top, [('stone_bricks', 3), ('stone', 5), ('bricks', 1), ('andesite', 5), ('stone', 8), ('tuff', 8), ('deepslate', 12)])
    g.a[:, :, :][np.broadcast_to(~room[:, None, :] & (r[:, None, :] > WALL + 4) & ~((off < TUN + 4) & (fwd < 204))[:, None, :], g.a.shape)] = 0
    lake(L, canal, -3, 'water')
    # groined vaults on a net of columns: the void is the union of two rows of barrels, the ribs stay in red brick
    PT = 38; sx, sz = ((X / PT) % 1 - .5) * 2, ((Z / PT) % 1 - .5) * 2; half = 1 / PT * 5; s = lambda q: np.sqrt(np.clip(1 - np.abs(q) ** 2.2, 0, 1)); bx, bz = 36 + 17 * s(sx), 36 + 17 * s(sz)
    # columns stand where both sx and sz are +-1, that is on whole multiples of PT; the middle one is left out
    ceil = np.maximum(bx, bz); mid = np.hypot(X, Z) < 40; ceil = np.where(mid, np.maximum(ceil, 53), ceil); rib = (np.abs(np.abs(sx) - np.abs(sz)) < .10) | (np.abs(sx) > .90) | (np.abs(sz) > .90) | mid & (np.abs(np.hypot(X, Z) - 38) < 1.6)
    for i in range(-4, 5):                                                                       # where no column stands no point of the vault hangs either
        for j in range(-4, 5):
            q = math.hypot(i * PT, j * PT)
            if 20 < q < 175 and (q > WALL - 12 or abs(q - 127) < 11 or abs(q - R) < 6): e = np.hypot(X - i * PT, Z - j * PT); ceil = np.maximum(ceil, 51 - np.clip(e - 16, 0, 6) * 3); rib = rib & (e > 19)
    y = np.arange(0, 64); C = np.floor(ceil)[:, None, :]; Yb = y[None, :, None]; sl = slice(-g.lo[1], -g.lo[1] + 64); A = g.a[:, sl, :]; inn = (r < WALL + 3)[:, None, :]; w3 = fbm(L.xs, y + .5, L.xs, 9, 2, 9421)
    brick = np.where(w3 > .42, I('mossy_stone_bricks'), np.where(w3 < -.62, I('cracked_stone_bricks'), I('stone_bricks')))
    up_ = np.floor(ceil); Cm = up_.copy(); [np.maximum(Cm, np.roll(up_, w_, ax_), out=Cm) for ax_ in (0, 1) for w_ in (1, -1)]; shell = inn & (Yb >= C) & (Yb < Cm[:, None, :] + 4); A[shell] = np.where(rib[:, None, :] & (Yb < C + 1), I('bricks'), brick)[shell]
    tr = np.hypot(off[:, None, :], Yb - 6); wallm = ((r >= WALL) & (r < WALL + 4))[:, None, :] & (Yb > 0) & (Yb < Cm[:, None, :] + 4); mouth = (off[:, None, :] < TUN + 9) & (tr < TUN); wallm &= ~mouth
    arch = (tr < TUN + 2.2); band = (Yb % 12 == 3); A[wallm] = np.where(arch | band, I('bricks'), brick)[wallm]
    pipe = (r > WALL)[:, None, :] & (tr >= TUN) & (tr < TUN + 3.2) & (fwd[:, None, :] < 200) & (Yb > 0) & (off[:, None, :] < TUN + 4); A[pipe] = np.where(flo(np.broadcast_to(fwd[:, None, :], pipe.shape)) % 9 < 2, I('bricks'), brick)[pipe]
    end_ = tun[:, None, :] & (fwd[:, None, :] > 196) & (tr < TUN + 1) & (Yb > 0); A[end_] = I('black_concrete')
    # columns: square brick feet, eight-sided shafts, capitals that open into the ribs
    for i in range(-3, 4):
        for j in range(-3, 4):
            x, z = i * PT, j * PT; q = math.hypot(x, z)
            if q < 20 or q > WALL - 12 or abs(q - 127) < 11 or abs(q - R) < 6: continue
            def f(X, Y, Z): u, v = np.abs(X - x - .5), np.abs(Z - z - .5); m = np.maximum(np.maximum(u, v), (u + v) * .72); w = 3.1 + 1.2 * (Y < 4) + .7 * (Y < 6) + np.clip((Y - 29) / 9, 0, 1) ** 2 * 5; return m < w
            g.fill((x - 9, 1, z - 9), (x + 9, 40, z + 9), f, lambda X, Y, Z, ax: np.where((flo(Y) == 5) | (flo(Y) == 28) | (flo(Y) % 9 == 0), I('bricks'), np.where(fbm(*ax, 7, 2, 9422) > .28, I('mossy_stone_bricks'), I('stone_bricks'))), 'air')
            for u, v in ((4, 0), (-4, 0), (0, 4), (0, -4)): g.box(x + u, 9, z + v, x + u, 9, z + v, 'ochre_froglight[axis=y]') if (i + j) % 2 else None
    # round shafts up to the street let the day in: over the middle and over eight bays
    for x, z in [(0, 0)] + [(sx_ * 57, sz_ * 57) for sx_ in (-1, 1) for sz_ in (-1, 1)] + [(76 + 19, 19), (-95, -19), (19, -95), (-19, 95)]:
        q = 7 if x == z == 0 else 4; g.fill((x - q - 1, 48, z - q - 1), (x + q + 1, 62, z + q + 1), lambda X, Y, Z: np.hypot(X - x, Z - z) < q + 1, 'bricks'); g.fill((x - q, 40, z - q), (x + q, 59, z + q), lambda X, Y, Z: np.hypot(X - x, Z - z) < q, None); g.fill((x - q, 60, z - q), (x + q, 60, z + q), lambda X, Y, Z: np.hypot(X - x, Z - z) < q, 'sea_lantern'); g.fill((x - q, 57, z - q), (x + q, 57, z + q), lambda X, Y, Z: (np.hypot(X - x, Z - z) < q) & (flo(X) % 2 == 0), 'iron_bars')
    # pipes along the wall, with their collars and drips; bridges over the canal at the tunnels
    for yy, q, mt in ((24, 141, 'cut_copper'), (28, 141, 'weathered_cut_copper'), (31, 142, 'exposed_cut_copper')):
        g.fill((-146, yy - 2, -146), (146, yy + 2, 146), lambda X, Y, Z: np.hypot(np.hypot(X, Z) - q, Y - yy - .5) < 1.35, lambda X, Y, Z, ax: np.where(np.broadcast_to((np.arctan2(Z, X) * 23 / math.pi) % 1 < .12, np.broadcast_shapes(X.shape, Y.shape, Z.shape)), I('oxidized_copper'), I(mt)))
    for t in range(16):
        b = (t + .5) / 16 * 2 * math.pi; c_, s_ = math.cos(b), math.sin(b)
        if t % 2: g.fill((c_ * 127 - 12, 0, s_ * 127 - 12), (c_ * 127 + 12, 0, s_ * 127 + 12), lambda X, Y, Z: (np.abs(-X * s_ + Z * c_) < 3) & (np.hypot(X, Z) > 119) & (np.hypot(X, Z) < 135), 'oak_planks')
        x, z = c_ * 142.5, s_ * 142.5; g.box(x - 1, 11, z - 1, x + 1, 12, z + 1, 'ochre_froglight[axis=y]')
    # things on the floor of the fight, between the columns
    for i, (x, z) in enumerate(((-57, 20), (57, -20), (20, 58), (-20, -60), (-22, 57), (60, 57), (-58, -56), (90, 20), (-92, -20))):
        if i % 3 == 0:                                                                           # a length of great pipe, broken
            g.fill((x - 9, 0, z - 6), (x + 9, 10, z + 6), lambda X, Y, Z: (np.abs(np.hypot(Y - 5, Z - z) - 4.2) < .9) & (np.abs(X - x) < 8 + np.sin(Z * 2 + Y)) & (Y > 1), [('light_gray_concrete', 3), ('andesite', 2)])
        elif i % 3 == 1: [g.box(x + k_ * 3, 1, z + (k_ % 2) * 2, x + k_ * 3 + 1, 2 + (k_ % 2), z + (k_ % 2) * 2 + 1, 'spruce_planks') for k_ in range(-2, 3)]; g.box(x - 1, 3, z, x + 1, 4, z + 1, 'barrel[facing=up,open=false]')
        else: [boulder(g, x + rng.uniform(-5, 5), 0, z + rng.uniform(-5, 5), rng.uniform(1.5, 3.3), [('stone_bricks', 3), ('bricks', 2)]) for _ in range(5)]
    # Mahito's corner on the north bank: the hammock, the books, the armchair, a lamp
    z = -138; g.box(-15, 1, z - 4, 15, 1, z + 3, 'spruce_planks')
    for x in (-10, 4): g.box(x, 2, z, x, 9, z, 'spruce_log'); 
    for u in range(-9, 4): yy = 6 - round(2.6 * math.sin((u + 9) / 12 * math.pi)); g.box(u, yy, z - 1, u, yy, z + 1, 'white_wool'); g.box(u, yy + 1, z - 1, u, yy + 1, z - 1, 'white_wool')
    for i in range(9): x = int(rng.integers(-14, 14)); g.box(x, 2, z + 2, x + 1, 2 + int(rng.integers(0, 3)), z + 2, ('red_terracotta', 'blue_terracotta', 'yellow_terracotta', 'green_terracotta')[i % 4])
    g.box(8, 2, z - 3, 14, 7, z - 2, 'bookshelf'); g.box(9, 2, z, 12, 3, z + 1, 'red_wool'); g.box(9, 4, z - 1, 12, 5, z - 1, 'red_wool'); g.box(-14, 2, z - 1, -14, 6, z - 1, 'iron_block'); g.box(-15, 7, z - 2, -13, 8, z, 'ochre_froglight[axis=y]')
    inside = lambda x, z: bool(room[x + EXT, z + EXT])
    lamps(g, lambda x, z: math.hypot(x, z) < 118, [(7, 2), (9, 11), (9, 21), (9, 31), (9, 40), (9, 48)], 14); lamps(g, lambda x, z: math.hypot(x, z) >= 118 and inside(x, z), [(8, 4), (9, 15), (9, 26), (9, 34), (9, 45)], 13)
    return closed(L, universo='jujutsu', personagem='Nanami', lugar='Esgoto', nome='Esgoto do Mahito',
                  canon='O esgoto onde o Mahito se esconde e o Nanami vai atrás dele: as abóbadas de tijolo sobre as colunas, o canal, as bocas dos túneis e o canto com a rede e os livros.',
                  altura=50, ceu=['#0b1210', '#16221f'], neblina=[70, 260], luz=[.86, .97, .90], camLado=[60, 24, 66], camCima=[.5, 118, 80])

def estacao():
    L = Land(9430, 48); g = L.g; rng = g.rng; I = g.id; X, Z, r, AX, AZ = L.X, L.Z, L.r, np.abs(L.X), np.abs(L.Z); n2 = L.n(15, 3, 2); WX, WZ, H = 140, 158, 34
    room = (AX < WX) & (AZ < WZ); pit = (AX > 121) & (AX < 136) & room; h = np.where(pit, -5, 0); jx, jz = flo(X) % 4 == 0, flo(Z) % 4 == 0
    tact = (np.abs(AX - 116.5) < 1.1) | (np.abs(Z - 72) < 1.1) & (AX < 116) | (np.abs(Z + 72) < 1.1) & (AX < 116) | (np.abs(X) < 1.1) & (AZ > 72)
    dark = (AX % 36 < 2.1) | (AZ % 36 < 2.1)
    top = L.ids(((flo(X) // 8 + flo(Z) // 8) % 2 == 0, 'white_concrete'), ((flo(X) % 8 == 0) | (flo(Z) % 8 == 0), 'polished_diorite'), (dark, 'polished_andesite'), (n2 > .56, 'polished_diorite'), (tact, 'yellow_concrete'), ((AX > 118) & (AX < 121), 'white_concrete'), (pit, 'gray_concrete'), (pit & (flo(Z) % 4 < 2), 'stone'), base='smooth_quartz')
    L.lay(h, top, [('light_gray_concrete', 3), ('smooth_stone', 4), ('stone', 6), ('andesite', 5), ('gray_concrete', 1), ('stone', 8), ('tuff', 8), ('deepslate', 10)])
    keep = (AX < WX + 4) & (AZ < WZ + 4); g.a[np.broadcast_to(~keep[:, None, :], g.a.shape)] = 0
    # walls: white tile, a brown band for the line, lit advertisements; ceiling: panels, beams and long rows of light
    o = -g.lo[1]; ring = keep & ~room; y = np.arange(-6, H + 3)[None, :, None]; A = g.a[:, o - 6:o + H + 3, :]; al = np.where(AX > WX, flo(Z), flo(X))[:, None, :]; ad = (al % 26 > 4) & (al % 26 < 21) & (y > 6) & (y < 17); fr = (al % 26 > 3) & (al % 26 < 22) & (y > 5) & (y < 18); num = (al // 26) % 5
    cols = np.array([I(b) for b in ('light_blue_concrete', 'orange_concrete', 'white_concrete', 'magenta_concrete', 'lime_concrete')]); pat = np.where((y - 7 + (al % 26)) % 9 < 2, I('white_concrete'), cols[num])
    wall = np.where((y == 20) | (y == 21), I('brown_concrete'), np.where((y % 4 == 0) | (al % 4 == 0), I('white_concrete'), I('smooth_quartz'))); wall = np.where(fr, np.where(ad, np.where((al % 26 == 5) | (al % 26 == 20) | (y == 7) | (y == 16), I('sea_lantern'), pat), I('black_concrete')), wall)
    m = np.broadcast_to(ring[:, None, :], A.shape); A[m] = np.broadcast_to(wall, A.shape)[m]
    c = g.a[:, o + H, :]; fx = flo(X); lit = (fx % 12 == 6) & (flo(Z) % 14 < 10); c[room] = np.where(lit, I('sea_lantern'), np.where((fx % 12 == 0) | (flo(Z) % 14 == 12), I('gray_concrete'), I('white_concrete')))[room]; c2 = g.a[:, o + H + 1, :]; c2[keep] = I('gray_concrete')
    beam = room & ((AX % 36 < 2.1) | (AZ % 36 < 2.1)); [g.a[:, o + H - q, :].__setitem__(beam, I('light_gray_concrete')) for q in (1, 2)]
    # round tiled columns with a lit poster on two sides
    n = 0
    for i in range(-3, 4):
        for j in range(-4, 5):
            x, z = i * 36, j * 36; q = math.hypot(x, z)
            if q < 20 or abs(q - R) < 6 or abs(z) > 125 and abs(x) < 50: continue
            g.fill((x - 5, 1, z - 5), (x + 5, H - 1, z + 5), lambda X, Y, Z: np.hypot(X - x, Z - z) < 3.3 + .9 * (Y < 2) + .9 * (Y > H - 4), lambda X, Y, Z, ax: np.where((flo(Y) == 1) | (flo(Y) == 20), I('brown_concrete'), np.where(flo(Y) % 4 == 0, I('white_concrete'), I('quartz_bricks')))); n += 1
            for s in (-1, 1): b = z + (3 if s > 0 else -4); g.box(x - 2, 4, b, x + 1, 13, b, 'black_concrete'); g.box(x - 1, 5, b + (s if 0 else 0), x, 12, b, ('sea_lantern', 'pearlescent_froglight[axis=y]', 'ochre_froglight[axis=y]')[(i + j + s) % 3])
    FONT = dict(S='777 700 777 007 777'.replace('7', '1'), H='101 101 111 101 101', I='1 1 1 1 1', B='110 101 110 101 110', U='101 101 101 101 111', Y='101 101 010 010 010', A='010 101 111 101 101', E='111 100 110 100 111', X='101 101 010 101 101', T='111 010 010 010 010')
    def sign(x, z, w, c1='blue_concrete'):                                                       # hung from the ceiling, the name lit and readable from both sides
        [g.box(x + a, 28, z, x + a, H - 1, z, 'iron_block') for a in (-w + 2, w - 2)]; g.box(x - w, 21, z, x + w, 27, z, 'black_concrete'); g.box(x - w, 21, z, x + w, 21, z, 'yellow_concrete')
        word = 'SHIBUYA' if w > 14 else 'EXIT'; rows = ['0'.join(FONT[c].split()[r] for c in word) for r in range(5)]; n = len(rows[0])
        for s in (-1, 1):
            u = lambda a: x + s * a; q = sorted((u(-w + 1), u(-w + 3))); g.box(q[0], 23, z + s, q[1], 25, z + s, c1); a0 = -w + 5 + (2 * w - 5 - n) // 2
            for r, row in enumerate(rows):
                for i, c in enumerate(row):
                    if c == '1': g.box(u(a0 + i), 26 - r, z + s, u(a0 + i), 26 - r, z + s, 'sea_lantern')
    for x, z, w, k in ((-18, -54, 13, 'brown_concrete'), (18, 54, 13, 'yellow_concrete'), (-54, 18, 12, 'brown_concrete'), (54, -18, 12, 'lime_concrete'), (0, -126, 16, 'yellow_concrete'), (0, 126, 16, 'brown_concrete')): sign(x, z, w, k)
    # what stands on the floor: gates, machines, kiosks, benches
    def gates(x, z, n):
        for k in range(n): u = x + (k - (n - 1) / 2) * 5; g.box(u, 1, z - 4, u + 1, 3, z + 4, 'light_gray_concrete'); g.box(u, 4, z - 4, u + 1, 4, z + 4, 'iron_block'); g.box(u, 4, z - 3, u + 1, 4, z - 2, 'light_blue_concrete'); g.box(u, 4, z + 3, u + 1, 4, z + 3, 'lime_concrete')
    def machines(x, z, n):
        for k in range(n): u = x + k * 3 - n; g.box(u, 1, z, u + 2, 6, z + 2, ('red_concrete', 'white_concrete', 'blue_concrete')[k % 3]); [g.box(u, 4, q, u + 2, 5, q, 'sea_lantern') for q in (z, z + 2)]; [g.box(u + 1, 2, q, u + 1, 2, q, 'black_concrete') for q in (z, z + 2)]
    def kiosk(x, z):
        g.box(x - 6, 1, z - 4, x + 6, 8, z + 4, 'white_concrete'); g.box(x - 5, 1, z - 3, x + 5, 7, z + 3, None); g.box(x - 5, 4, z + 4, x + 5, 6, z + 4, None); g.box(x - 5, 4, z - 4, x + 5, 6, z - 4, None); g.box(x - 7, 8, z - 5, x + 7, 9, z + 5, 'green_concrete'); g.box(x - 5, 7, z - 3, x + 5, 7, z + 3, 'ochre_froglight[axis=y]')
        for k in range(-5, 6): g.box(x + k, 3, z + 4, x + k, 3, z + 4, ('yellow_concrete', 'red_concrete', 'light_blue_concrete')[k % 3])
    gates(-54, -50, 5); gates(54, 50, 5); machines(54, -56, 4); machines(-54, 54, 4); kiosk(-54, -18 + 2); kiosk(54, 16); machines(18, -90, 3); machines(-18, 88, 3); kiosk(18, 90 - 72 + 72); machines(90, 18, 2); machines(-90, -18, 2)
    for x, z in ((18, 18 + 36), (-18, -54 + 72), (-90, 20), (90, -20)): g.box(x - 5, 2, z, x + 5, 2, z + 1, 'spruce_planks'); [g.box(x + a, 1, z, x + a, 1, z + 1, 'iron_block') for a in (-4, 4)]
    # the trains, stopped with their doors open and the lights on
    for s in (-1, 1):
        g.box(s * 125, -4, -157, s * 125, -4, 157, 'iron_block'); g.box(s * 132, -4, -157, s * 132, -4, 157, 'iron_block')
        for c_ in range(-3, 4):
            z = c_ * 42; a, b = sorted((s * 123, s * 134)); g.box(a, -3, z - 19, b, -1, z + 19, 'gray_concrete'); g.box(a, 0, z - 20, b, 12, z + 20, 'iron_block'); g.box(a, 13, z - 19, b, 13, z + 19, 'light_gray_concrete'); g.box(a + 1, 1, z - 19, b - 1, 11, z + 19, None)
            g.box(a + 1, 12, z - 19, b - 1, 12, z + 19, 'sea_lantern'); q = s * 123; g.box(q, 3, z - 20, q, 3, z + 20, 'brown_concrete'); g.box(q, 10, z - 20, q, 10, z + 20, 'brown_concrete'); g.box(a + 1, 1, z - 19, b - 1, 1, z + 19, 'blue_terracotta')
            g.box(s * 133, 1, z - 18, s * 132, 3, z + 18, 'red_wool')
            for k in (-15, -5, 5, 15): g.box(q, 1, z + k - 2, q, 8, z + k + 1, None if (k + c_) % 3 else 'light_gray_concrete')
            for k in (-10, 0, 10): g.box(q, 5, z + k - 3, q, 8, z + k + 2, 'light_blue_stained_glass')
    # the two ends: broad stairs up to the street between the escalators
    for s in (-1, 1):
        for k in range(22): a, b = sorted((s * (130 + k), s * 157)); g.box(-30, 1 + k, a, 30, 1 + k, b, 'polished_andesite' if k % 2 else 'smooth_stone')
        for x in (-31, -11, 10, 30): [g.box(x, 2 + k, s * (130 + k), x + 1, 5 + k, s * (130 + k), 'gray_concrete' if abs(x) > 20 else 'iron_block') for k in range(22)]
        for x0 in (-112, 40): a, b = sorted((s * 146, s * 157)); g.box(x0, 1, a, x0 + 70, 18, b, 'light_gray_concrete'); [(g.box(x0 + 3 + k * 17, 2, s * 146, x0 + 15 + k * 17, 12, s * 146, 'ochre_froglight[axis=y]' if (k + x0) % 3 else 'gray_concrete'), g.box(x0 + 3 + k * 17, 13, s * 145, x0 + 15 + k * 17, 15, s * 145, ('red_concrete', 'cyan_concrete', 'orange_concrete', 'green_concrete')[k % 4])) for k in range(4)]
    inside = lambda x, z: abs(x) < WX and abs(z) < WZ
    lamps(g, lambda x, z: inside(x, z), [(7, 2), (12, 14), (12, 27)], 14); lamps(g, lambda x, z: inside(x, z) and abs(z) > 122 and abs(x) < 34, [(6, y_) for y_ in (6, 11, 17, 22, 27)], 14)
    return closed(L, universo='jujutsu', personagem='Choso', lugar='Estação de Shibuya', nome='Estação de Shibuya, subsolo',
                  canon='O subsolo da estação de Shibuya, onde o Choso espera o Itadori: as colunas com cartaz aceso, as catracas, as máquinas, as placas no teto e os trens parados dos dois lados.',
                  altura=31, ceu=['#0c0d12', '#23262c'], neblina=[110, 340], luz=[.95, 1, 1], camLado=[66, 22, 60], camCima=[.5, 112, 84])

# ---- Todo -------------------------------------------------------------------------------------------------------------
def intercambio():
    L = Land(9440, 120); g = L.g; rng = g.rng; X, Z, r = L.X, L.Z, L.r; n1, n2, n3 = L.n(56, 3, 1), L.n(17, 3, 2), L.n(5, 2, 3)
    side = np.clip((X * .8 - Z * .3 + n1 * 30 - 66) / 8, 0, 1); lk = np.clip((r - 121) / 4, 0, 1) * np.clip((140 + n2 * 8 - r) / 4, 0, 1) * side; h = np.floor((1 - lk) * L.slope(178, 122) * (9 + n1 * 14 + n2 * 4) - lk * 5); water = h < -1
    top = L.ids((n2 > .16, 'podzol'), (n2 + n3 * .5 > .56, 'coarse_dirt'), (n2 < -.42, 'moss_block'), (water | (lk > .05), 'gravel'), (water & (n3 > 0), 'stone'), base='grass_block')
    L.lay(h, top, STONE); lake(L, water, -2, 'water'); gr = (top == g.id('grass_block')) | (top == g.id('moss_block')); L.strew(gr & (r < R), .10, 'short_grass'); L.strew(gr & (r >= R), .16, 'fern'); L.strew((top == g.id('podzol')) & (r > 60), .05, 'fern')
    for i, (x, z) in enumerate(spots(rng, 35, 6, 25, 13)):
        x, z = round(x), round(z); k = i % 6
        if k in (0, 2, 3): cedar(L, x, z, int(rng.integers(36, 50)), rng.uniform(6, 7.6), log='mangrove_log', bare=.46, trunk=1.9)
        elif k == 1: root(L, x, z, math.atan2(z, x) + rng.uniform(-1.4, 1.4), rng.uniform(12, 17), rng.uniform(8, 12), 1.7, bool(i % 4))
        elif k == 4: [boulder(g, x + rng.uniform(-4, 4), 0, z + rng.uniform(-4, 4), rng.uniform(2, 4.4), [('andesite', 3), ('mossy_cobblestone', 2), ('stone', 2)]) for _ in range(3)]
        else:                                                                                    # a cedar thrown down by a punch, its stump beside it
            t = math.atan2(z, x) + rng.uniform(.5, 1.4) * (1 if i % 2 else -1); a = (x, 2.2, z); b = (x + math.cos(t) * 20, 1.9, z + math.sin(t) * 20); g.fill(np.minimum(a, b) - 3, np.maximum(a, b) + 3, lambda X, Y, Z: cap((X, Y, Z), a, b, 2, 1.4) < 0, 'mangrove_wood[axis=y]'); p = (x - math.cos(t) * 5, z - math.sin(t) * 5); g.fill((p[0] - 3, 0, p[1] - 3), (p[0] + 3, 5, p[1] + 3), lambda X, Y, Z: (np.hypot(X - p[0], Z - p[1]) < 2.1) & (Y < 3.2 + np.sin(X * 2 + Z * 3) * 1.3), 'mangrove_log')
    # Hanami's own roots rise round the clearing
    for i in range(15): t = i / 15 * 6.283 + rng.uniform(-.15, .15); q = rng.uniform(119, 138); x, z = round(math.cos(t) * q), round(math.sin(t) * q); root(L, x, z, t + rng.uniform(1.2, 1.9) * (1 if i % 2 else -1), rng.uniform(20, 32), rng.uniform(16, 27), rng.uniform(2.4, 3.6), i % 3 == 0)
    dry = lambda x, z: not water[x + EXT, z + EXT] and lk[x + EXT, z + EXT] < .1
    for x, z in ringed(rng, 235, 119, 199, 10, 9000, dry): cedar(L, x, z, int(rng.integers(38, 62)), rng.uniform(5.6, 8), log='mangrove_log', bare=rng.uniform(.3, .42), trunk=1.7)
    for x, z in ringed(rng, 60, 119, 170, 14, 3000, dry): broad(L, x, z, rng.uniform(2.4, 3.6), (GRN2, GRN), 'oak_log', up=.4)
    for x, z in ringed(rng, 40, 121, 150, 7, 3000, lambda x, z: water[x + EXT, z + EXT]): boulder(g, x, -3, z, rng.uniform(2, 4), [('stone', 2), ('andesite', 2)])
    core_solid(g, (CED, CED2, GRN, GRN2), 'green_concrete')
    return end(L, universo='jujutsu', personagem='Todo', lugar='Floresta do intercâmbio', nome='Floresta do intercâmbio',
               canon='A mata do evento de intercâmbio no fim da tarde, onde o Todo testa o Itadori e os dois enfrentam o Hanami: os cedros de tronco vermelho, o rio e as raízes que saíram do chão.',
               ceu=['#4d4a52', '#a98c5c'], luz=[1.0, .86, .72], neblina=[130, 400], tints=dict(grass=(126, 164, 78), foliage=(96, 142, 62), water=(96, 130, 128)))

# ---- Nobara -----------------------------------------------------------------------------------------------------------
def yasohachi():
    L = Land(9450, 124); g = L.g; rng = g.rng; I = g.id; X, Z, r = L.X, L.Z, L.r; n1, n2, n3 = L.n(50, 3, 1), L.n(16, 3, 2), L.n(5, 2, 3); jag = np.abs(L.n(24, 3, 5))
    DY, BZ = 66, -139                                                                            # the deck of the bridge and its line
    cl = np.clip((np.abs(X) - 104 - n2 * 7) / 30, 0, 1) * np.clip((r - 120) / 10, 0, 1); st = np.floor(cl * 4.99) / 4.99 * .75 + cl * .25; h = st * (62 + n1 * 16) + L.slope(200, 160) * (6 + n1 * 8); near = np.clip(1 - np.abs(Z - BZ) / 12, 0, 1) * (np.abs(X) > 128); h = np.where(near > 0, h * (1 - near) + (DY - 1) * near, h)
    bend = -127 * np.ones_like(X); riv = (np.abs(r - 126 - n2 * 1.5) < 5.5) & (X < 30) & (Z > -122) & (X < 10 + Z * .1) | (np.abs(X + 8 + n1 * 14) < 7) & (Z > 118) & (r > 121) | (np.abs(X + 22 - n1 * 14) < 9) & (Z < -112) & (r > 121); h = np.floor(np.where(riv, -5, h)); rock = (cl > .02) & (np.abs(np.gradient(h)[0]) + np.abs(np.gradient(h)[1]) > 1.4)
    top = L.ids((n2 > .22, 'moss_block'), (n2 + n3 * .5 > .6, 'coarse_dirt'), ((np.abs(n1 + .1) < .07) & (r < 118), 'andesite'), (rock, 'stone'), (rock & (n3 > .1), 'tuff'), (riv, 'gravel'), base='grass_block')
    L.lay(h, top, [('stone', 5), ('tuff', 3), ('andesite', 4), ('stone', 6), ('tuff', 6), ('deepslate', 16)], base=-6)
    # cliffs show their beds
    lake(L, riv, -2, 'water'); gr = (top == I('grass_block')) | (top == I('moss_block')); L.strew(gr, .14, 'short_grass'); L.strew(gr & (n3 > .2), .06, 'fern'); L.strew(gr & (n1 > .3), .02, 'cornflower')
    LV = (NIG, NIG2)
    # the viaduct: tapering piers, arches between them, a deck with the high fence of the haunted place
    con = [('light_gray_concrete', 4), ('andesite', 2), ('stone', 1)]; PR = [-108, -64, -20, 24, 68, 112]
    for x in PR:
        g.fill((x - 9, -8, BZ - 10), (x + 9, DY - 1, BZ + 10), lambda X, Y, Z: (np.abs(X - x) < 3.4 + (DY - Y) * .035) & (np.abs(Z - BZ) < 4.6 + (DY - Y) * .045), con); g.box(x - 7, -8, BZ - 9, x + 7, 3, BZ + 9, 'smooth_stone')
        for yy in range(16, DY - 8, 16): g.fill((x - 8, yy, BZ - 10), (x + 8, yy + 1, BZ + 10), lambda X, Y, Z: (np.abs(X - x) < 4.4 + (DY - Y) * .035) & (np.abs(Z - BZ) < 5.6 + (DY - Y) * .045), 'smooth_stone')
    def arch(X, Y, Z): u = ((X - 24) / 44 % 1 - .5) * 44; return (np.abs(Z - BZ) < 4.6) & (np.hypot(u, (Y - (DY - 24)) * 1.05) > 18.6) & (Y > DY - 24) & (np.abs(X) < 150)
    g.fill((-150, DY - 24, BZ - 5), (150, DY - 1, BZ + 5), arch, con, 'air'); g.box(-200, DY, BZ - 7, 199, DY, BZ + 6, 'smooth_stone'); g.box(-200, DY + 1, BZ - 5, 199, DY + 1, BZ + 4, 'gray_concrete')
    for zz in (BZ - 7, BZ + 6):
        g.box(-200, DY + 1, zz, 199, DY + 3, zz, 'light_gray_concrete')
        for x in range(-200, 200): 
            if x % 4 == 0: g.box(x, DY + 4, zz, x, DY + 9, zz, 'polished_deepslate')
            else: g.box(x, DY + 4, zz, x, DY + 8, zz, 'iron_bars')
        g.box(-200, DY + 6, zz, 199, DY + 6, zz, 'polished_deepslate')
    for x in range(-176, 190, 44): g.box(x, DY + 2, BZ + 4, x, DY + 14, BZ + 4, 'gray_concrete'); g.box(x, DY + 14, BZ, x, DY + 14, BZ + 4, 'gray_concrete'); g.box(x, DY + 13, BZ, x, DY + 13, BZ + 1, 'sea_lantern')
    for i, (x, z) in enumerate(spots(rng, 36, 6, 25, 13)):
        x, z = round(x), round(z); k = i % 5
        if k in (0, 3): broad(L, x, z, rng.uniform(5, 6.8), LV, 'dark_oak_log')
        elif k == 1: [boulder(g, x + rng.uniform(-5, 5), 0, z + rng.uniform(-5, 5), q, [('stone', 3), ('tuff', 2), ('mossy_cobblestone', 1)], .95) for q in (6, 4, 2.6)]
        elif k == 2: cedar(L, x, z, int(rng.integers(30, 42)), rng.uniform(5.5, 7), bare=.3, trunk=1.6)
        else:                                                                                    # a piece of the old bridge that fell long ago
            t = rng.uniform(0, 3.1); c_, s_ = math.cos(t), math.sin(t); g.fill((x - 11, 0, z - 11), (x + 11, 13, z + 11), lambda X, Y, Z: (np.abs((X - x) * c_ + (Z - z) * s_) < 8 + np.sin(Y * 1.7) * .8) & (np.abs(-(X - x) * s_ + (Z - z) * c_) < 2.6) & (Y < 8 + ((X - x) * c_ + (Z - z) * s_) * .5 + np.sin(X + Z) * .7), con)
    clear = lambda x, z: not riv[x + EXT, z + EXT] and abs(z - BZ) > 13
    for x, z in ringed(rng, 215, 119, 200, 10.5, 8000, clear):
        if rng.random() < .62: broad(L, x, z, rng.uniform(5, 7.6), LV, 'dark_oak_log')
        else: cedar(L, x, z, int(rng.integers(26, 44)), rng.uniform(5.5, 7.5), bare=.22)
    core_solid(g, (NIG, NIG2, CED, CED2), 'green_concrete')
    return end(L, universo='jujutsu', personagem='Nobara', lugar='Ponte Yasohachi', nome='Vale da ponte Yasohachi',
               canon='O fundo do vale embaixo da ponte Yasohachi, de noite, onde a Nobara e o Itadori enfrentam o Eso e o Kechizu: o viaduto velho com a cerca alta, os paredões, a mata e o rio.',
               ceu=['#0c0a1e', '#1d1a38'], luz=[.62, .60, .90], neblina=[140, 420], tints=dict(grass=(92, 140, 108), foliage=(70, 112, 104), water=(70, 80, 160)))

# ---- Miwa -------------------------------------------------------------------------------------------------------------
def kyoto():
    L = Land(9460, 132); g = L.g; rng = g.rng; I = g.id; X, Z, r, AX, AZ = L.X, L.Z, L.r, np.abs(L.X), np.abs(L.Z); n1, n2, n3 = L.n(58, 3, 1), L.n(17, 3, 2), L.n(5, 2, 3); HY = 18
    terr = (Z < -152) & (AX < 104); h = np.floor(L.slope(204, 156) * (16 + n1 * 22)); h = np.where(terr, HY, np.where((AX < 118) & (Z < 0), 0, h)); h = np.where((AX < 160) & (AZ < 128), np.minimum(h, 0), h); h = np.where((AX < 40) & (Z > 0), 0, h)
    joint, tone = slab_mat(g, None, 9, 6, 0)(X, Z); path = (AX < 13) & (AZ < 124); gar = (AX > 113) | (Z > 113) | (Z < -113) & (AX > 62)
    top = L.ids((tone > .62, 'smooth_stone'), (tone < .12, 'polished_diorite'), (joint, 'stone_bricks'), (path, 'smooth_stone'), (path & ((flo(Z) % 8 == 0) | (AX > 12)), 'polished_andesite'), (path & (np.abs(X) < .6), 'polished_andesite'), (gar & ~path, 'grass_block'), (gar & ~path & (n2 > .15), S + 'chao_de_folhas_vermelhas'), (gar & ~path & (n2 < -.35), 'moss_block'), (terr, 'smooth_stone'), (terr & joint, 'stone_bricks'), base='andesite')
    L.lay(h, top, STONE); L.strew(top == I('grass_block'), .10, 'short_grass')
    # the great stair of the manga's panel and the hall over it, its three doors open
    SW = 66
    for k in range(HY): g.box(-SW, 1, -119 - k * 2, SW, 1 + k, -153, 'smooth_stone' if k % 2 else 'polished_andesite') if 0 else g.box(-SW, 1 + k, -153, SW, 1 + k, -118 - k * 2, 'smooth_stone' if k % 3 else 'polished_andesite')
    for s in (-1, 1):
        for k in range(HY + 1): g.box(s * (SW + 1), 1, -118 - k * 2, s * (SW + 4), 3 + k, -119 - k * 2, 'stone_bricks')
        g.box(s * (SW + 1), 1, -153, s * 104, HY, -151, 'stone_bricks'); g.box(s * (SW + 4), HY + 1, -152, s * 104, HY + 2, -152, 'smooth_stone'); lantern(g, s * (SW + 2), 1, -114, 1)
    hall(L, 0, -178, 58, 14, 15, y=HY, base=2, tiers=2, wood='mangrove', open_front=3, over=7, walk=4)
    # galleries on both sides, the pagoda, the bell tower, the two-storey gate behind the player
    for s in (-1, 1):
        hall(L, s * 141, -20, 88, 7, 9, turn=True, front=-s, wood='mangrove', open_front=0, over=5)
    pagoda(L, -122, -140, 5, 11); hall(L, 124, -140, 10, 10, 11, base=5, wood='mangrove', over=6, posts_only=True); g.fill((118, 8, -146), (130, 17, -134), lambda X, Y, Z: np.hypot(X - 124.5, Z + 139.5) < 3.3 + (Y < 10) * .6, 'oxidized_copper'); g.box(124, 16, -140, 124, 18, -140, 'dark_oak_log')
    hall(L, 0, 146, 24, 9, 15, base=1, tiers=2, wood='mangrove', open_front=1, over=6, front=-1)
    mp = lambda: tuple(MAP[k] for k in rng.permutation(3)[:2]) if rng.random() < .8 else (MAP[3], MAP[1])
    for i, (x, z) in enumerate(spots(rng, 38, 4, 27, 13)):
        x, z = round(x), round(z); k = i % 5
        if k in (0, 2):                                                                          # a maple in its bed of stone
            g.fill((x - 5, 1, z - 5), (x + 5, 1, z + 5), lambda X, Y, Z: np.hypot(X - x, Z - z) < 5, 'moss_block'); g.fill((x - 5, 1, z - 5), (x + 5, 1, z + 5), lambda X, Y, Z: np.abs(np.hypot(X - x, Z - z) - 4.6) < .8, 'smooth_stone'); broad(L, x, z, rng.uniform(5, 6.4), mp(), 'dark_oak_log', 1)
        elif k == 1: [lantern(g, x + a, 1, z + b, 1) for a, b in ((-6, 0), (6, 0))]; g.box(x - 4, 1, z, x + 4, 3, z, 'smooth_quartz'); g.box(x - 5, 4, z - 1, x + 5, 4, z + 1, 'deepslate_tiles')
        elif k == 3: hall(L, x, z, 6, 6, 8, y=0, base=1, wood='mangrove', posts_only=True, over=3, steps=False, walk=1, lamp=False)
        else: [boulder(g, x + a, 0, z + b, q, [('andesite', 2), ('stone', 2), ('mossy_cobblestone', 1)], 1.2) for a, b, q in ((0, 0, 4.4), (5, 2, 2.8), (-3, 5, 2))]
    free = lambda x, z: not (abs(x) < 112 and z < -108) and not (abs(abs(x) - 141) < 17 and -118 < z < 78) and not (abs(x) < 38 and 124 < z < 168) and math.hypot(x + 122, z + 140) > 23 and math.hypot(x - 124, z + 140) > 22 and abs(x) > (18 if z > 0 else 0)
    for x, z in ringed(rng, 220, 118, 199, 10.5, 9000, free):
        if rng.random() < .74: broad(L, x, z, rng.uniform(5, 7.6), mp(), 'dark_oak_log')
        else: cedar(L, x, z, int(rng.integers(26, 44)), rng.uniform(5, 7), bare=.2)
    core_solid(g, MAP, 'red_terracotta'); core_solid(g, (CED, CED2), 'green_concrete')
    return end(L, universo='jujutsu', personagem='Miwa', lugar='Escola de Kyoto', nome='Escola Jujutsu de Kyoto',
               canon='A escola da Miwa em Kyoto no outono: a escadaria de pedra larga, o salão com as portas abertas lá em cima, as galerias, o pagode e os bordos vermelhos.',
               ceu=['#5f9ed0', '#ecdcc6'], luz=[1, .97, .93], neblina=[215, 480], tints=dict(grass=(150, 170, 84), foliage=(150, 150, 60), water=(70, 140, 180)))

# ---- Inumaki ----------------------------------------------------------------------------------------------------------
def toquio():
    L = Land(9470, 138); g = L.g; rng = g.rng; I = g.id; X, Z, r, a, AX, AZ = L.X, L.Z, L.r, L.a, np.abs(L.X), np.abs(L.Z); n1, n2, n3 = L.n(58, 3, 1), L.n(17, 3, 2), L.n(5, 2, 3)
    north = np.clip((-Z - 40) / 90, 0, 1); q = np.clip((r - 122) / 80, 0, 1); raw = q * (22 + 34 * north + n1 * 10); h = np.floor(raw / 8) * 8; edge = (raw / 8 % 1); h = np.where(r < 122, 0, h)
    path = (AX < 7) & (AZ < 122) | (AZ < 5) & (AX < 122) | (np.abs(r - 62) < 4); jx = (flo(X) % 5 == 0) | (flo(Z) % 5 == 0); rake = (np.abs((r % 5) - 2.5) < .8) & ~path
    top = L.ids((n2 > .30, 'polished_diorite'), (rake, 'polished_diorite'), (n2 + n3 * .4 < -.55, 'moss_block'), (path, 'stone_bricks'), (path & jx, 'polished_andesite'), (path & (n3 > .45), 'mossy_stone_bricks'), ((r > 114), 'grass_block'), ((r > 114) & (n2 > .2), 'moss_block'), ((r > 114) & (n2 < -.4), 'podzol'), base='diorite')
    L.lay(h, top, STONE); 
    # the terraces are held by walls of stone
    gh = np.zeros_like(h); [np.maximum(gh, h - np.roll(h, w, ax), out=gh) for ax in (0, 1) for w in (1, -1)]; i, k = np.nonzero((gh > 3) & (r > 121) & (r < 203))
    for x, z in zip(i, k): y1 = int(h[x, z]) - g.lo[1]; y0 = y1 - int(gh[x, z]) - 1; c = g.a[x, y0:y1, z]; g.a[x, y0:y1, z] = np.where(np.arange(y0, y1) % 5 == 0, I('mossy_stone_bricks'), I('stone_bricks')); g.a[x, y1, z] = I('smooth_stone')
    gr = (top == I('grass_block')) | (top == I('moss_block')); gr &= gh < 1; L.strew(gr & (r > 114), .14, 'short_grass'); L.strew(gr & (n3 > .2) & (r > 114), .10, 'fern')
    # halls of dark wood, terrace over terrace; the great one in the middle, at the head of its stair
    used = [(0, -166, 62, 30)]; TY = L.at(0, -166); HY = max(TY, 24)
    for k in range(HY): z1 = -118 - round(k * 1.25); g.box(-13, 1 + k, -168, 13, 1 + k, z1, 'smooth_stone' if k % 3 else 'polished_andesite')
    for s in (-1, 1): [g.box(s * 14, 1, -118 - round(k * 1.25), s * 15, 3 + k, -119 - round(k * 1.25), 'stone_bricks') for k in range(HY + 1)]
    g.box(-48, 1, -192, 48, HY, -149, 'stone_bricks'); g.box(-48, HY, -192, 48, HY, -149, 'smooth_stone'); hall(L, 0, -171, 36, 13, 13, y=HY, base=2, tiers=2, open_front=3, over=7, wall='smooth_quartz', steps=False)
    for s in (-1, 1): [lantern(g, s * 19, HY + 1, zz, 1) for zz in (-151,)]; lantern(g, s * 11, 1, -114 + 3, 1)
    for t, q_, w, d, hh, n in ((-148, 146, 22, 9, 10, 1), (-32, 146, 22, 9, 10, 1), (-166, 158, 18, 9, 9, 2), (-14, 158, 18, 9, 9, 2), (168, 142, 24, 9, 10, 1), (12, 142, 24, 9, 10, 1), (146, 156, 15, 8, 9, 1), (34, 156, 15, 8, 9, 1), (-126, 182, 17, 8, 9, 2), (-54, 182, 17, 8, 9, 2), (122, 160, 17, 8, 9, 1), (58, 160, 17, 8, 9, 1), (-150, 190, 14, 8, 8, 1), (-30, 190, 14, 8, 8, 1)):
        x, z = round(math.cos(math.radians(t)) * q_), round(math.sin(math.radians(t)) * q_); turn = abs(x) > abs(z) * .9; e = (d, w) if turn else (w, d)
        if any(abs(x - u) < e[0] + 9 + p / 2 * 1.0 and abs(z - v) < e[1] + 9 + o / 2 for u, v, p, o in used): continue
        used.append((x, z, e[0] * 2, e[1] * 2)); y = max(L.at(x + a_ * e[0], z + b_ * e[1]) for a_ in (-1, 0, 1) for b_ in (-1, 0, 1)); hall(L, x, z, w, d, hh, y=y, base=2, tiers=n, turn=turn, front=(-1 if (x if turn else z) > 0 else 1), open_front=0)
    pagoda(L, -84, -160, 5, 10, 'dark_oak_planks', y=L.at(-84, -160)); used.append((-84, -160, 24, 24)); pagoda(L, 92, -168, 3, 10, 'dark_oak_planks', y=L.at(92, -168)); used.append((92, -168, 24, 24))
    # the wooden gate at the end of the path, behind the player
    for s in (-1, 1): g.box(s * 13 - 1, 1, 119, s * 13 + 1, 20, 121, 'dark_oak_log')
    g.box(-19, 20, 118, 19, 22, 122, 'dark_oak_planks'); g.box(-21, 23, 117, 21, 23, 123, 'deepslate_tiles'); g.box(-15, 15, 119, 15, 16, 121, 'dark_oak_planks'); g.box(-2, 17, 120, 2, 19, 120, 'dark_oak_planks')
    for i, (x, z) in enumerate(spots(rng, 37, 4, 26, 13)):
        x, z = round(x), round(z); k = i % 6
        if abs(x) < 16: continue                                                                 # the path to the great hall stays open
        if k in (0, 3): hall(L, x, z, 7, 6, 8, y=0, base=1, posts_only=(k == 0), over=4, steps=False, walk=1, lamp=False)
        elif k in (1, 4): cedar(L, x, z, int(rng.integers(32, 44)), rng.uniform(5.6, 7), bare=.38, trunk=1.8)
        elif k == 2: root(L, x, z, math.atan2(z, x) + rng.uniform(-1.4, 1.4), rng.uniform(13, 18), rng.uniform(8, 12), 1.8, bool(i % 4))
        else: [lantern(g, x + a_, 1, z + b_, 1) for a_, b_ in ((-5, -3), (5, 3))]; boulder(g, x, 0, z, 3.4, [('andesite', 2), ('stone', 2)], 1.1)
    for i in range(9): t = 2.2 + i * .42; q_ = 124; x, z = round(math.cos(t) * q_), round(math.sin(t) * q_); root(L, x, z, t + (1.5 if i % 2 else -1.5), rng.uniform(20, 28), rng.uniform(14, 22), 2.6, i % 2 == 0) if z > -90 and abs(x) > 24 else None
    ok = lambda x, z: all(abs(x - u) > p / 2 + 10 or abs(z - v) > o / 2 + 10 for u, v, p, o in used[1:]) and not (abs(x) < 58 and z < -112) and not (abs(x) < 26 and z > 0)
    for x, z in ringed(rng, 270, 119, 200, 9, 9000, ok):
        if rng.random() < .68: cedar(L, x, z, int(rng.integers(32, 54)), rng.uniform(5.4, 7.6), bare=.24)
        else: broad(L, x, z, rng.uniform(5, 7), (GRN, GRN2), 'oak_log')
    core_solid(g, (GRN, GRN2, CED, CED2), 'green_concrete')
    return end(L, universo='jujutsu', personagem='Inumaki', lugar='Escola de Tóquio', nome='Escola Jujutsu de Tóquio',
               canon='A escola do Inumaki no morro de Tóquio: o pátio de cascalho claro, os salões de madeira escura subindo o morro no meio dos cedros e as raízes do Hanami atravessando tudo.',
               ceu=['#4f97cf', '#d6e6e4'], neblina=[205, 480], tints=dict(grass=(118, 176, 86), foliage=(84, 150, 66), water=(70, 150, 170)))

FEITICEIROS = dict(itadori=sugisawa, nanami=esgoto, choso=estacao, todo=intercambio, nobara=yasohachi, miwa=kyoto, inumaki=toquio)
