"""Arena candidates of Sung Jinwoo (Stark 2026-12-25: "faz as 3 pra eu ver"): the hundredth floor of the Demon Castle,
Beru's cave on Jeju Island and the temple of the Double Dungeon. One of them goes into the game."""
import math
import numpy as np
from arenas_all import arena
from grid import Grid, bent, box, cap, ell, fbm, blur

SOUL = 'soul_fire'
FIRE = 'fire[age=0,east=false,north=false,south=false,up=false,west=false]'
TAU = 2 * math.pi

def tube(pts, r0, r1, n=14):
    """A smooth tapering tube through control points, as one distance function."""
    q = bent(pts, n); rs = np.linspace(r0, r1, n)
    def f(P):
        d = cap(P, q[0], q[1], rs[0], rs[1])
        for i in range(1, n - 1):
            d = np.minimum(d, cap(P, q[i], q[i + 1], rs[i], rs[i + 1]))
        return d
    return f

def mirror(fn):
    """The same shape on both sides of the figure."""
    return lambda P: fn((np.abs(P[0]), P[1], P[2]))

# ==== the Double Dungeon ================================================================================================
STONE = dict(tons=('stone', 'andesite', 'polished_andesite', 'polished_andesite'))
PALE = dict(tons=('stone', 'andesite', 'polished_diorite', 'calcite'))
GODROCK = dict(tons=('gray_concrete_powder', 'stone', 'clay', 'clay', 'light_gray_wool'))
GODDARK = dict(tons=('deepslate', 'cyan_terracotta', 'stone', 'andesite'))
DEEP = [('deepslate_bricks', 4), ('deepslate_tiles', 3), ('cracked_deepslate_bricks', 1), ('polished_deepslate', 2)]
WALL = [('deepslate_bricks', 5), ('deepslate_tiles', 3), ('cracked_deepslate_bricks', 1.2), ('polished_deepslate', 2)]
TRIM = [('polished_andesite', 4), ('stone_bricks', 2), ('andesite', 1)]
RUNE = 'sea_lantern'
DEMON = dict(tons=('coal_block', 'blackstone', 'polished_blackstone', 'polished_blackstone', 'polished_deepslate'))
DEMON2 = dict(tons=('black_concrete', 'nether_bricks', 'red_nether_bricks', 'polished_blackstone'))

def god():
    """The Statue of God on its throne, 100 units tall: robe, crown, arms on the rests and the smile."""
    fold = lambda P, k, a: np.sin(P[0] * k + np.sin(P[1] * .09) * 1.4) * a
    p = []; add = lambda f, m, k=0: p.append((f, m, k))
    # throne
    add(lambda P: box(P, (0, 3, 2), (36, 3, 30), .5), DEEP)
    add(lambda P: box(P, (0, 8, -2), (31, 3, 24), .5), DEEP)
    add(lambda P: box(P, (0, 21, -7), (25, 11, 17), 1), GODDARK)
    add(lambda P: np.maximum(box(P, (0, 58, -24), (25, 50, 4), .8), np.abs(P[0]) * .9 + P[1] - 118), GODDARK)
    add(lambda P: np.maximum(box(P, (0, 58, -22), (20.5, 46, 4), .8), np.abs(P[0]) * .9 + P[1] - 110), DEEP)
    add(mirror(lambda P: box(P, (26, 50, -23), (3.2, 44, 5.5), 1)), GODROCK)
    add(mirror(lambda P: np.maximum(box(P, (26, 98, -23), (3.6, 8, 5)), np.abs(P[0] - 26) + np.abs(P[2] + 23) * .8 + (P[1] - 102) * .55)), GODROCK)
    add(mirror(lambda P: box(P, (24, 27, -2), (4.6, 17, 19), 1)), GODDARK)
    add(mirror(lambda P: box(P, (24, 43.5, 0), (5.6, 2, 21), .8)), GODROCK)
    add(mirror(lambda P: ell(P, (24, 44, 20.5), (5.8, 5, 4.6))), GODROCK)
    # seated body
    add(lambda P: ell(P, (0, 38, -6), (18, 11, 13)), GODROCK)
    add(lambda P: ell(P, (0, 52, -9), (14.5, 19, 9.5)), GODROCK, 5)
    add(lambda P: ell(P, (0, 64, -9), (18, 9.5, 9.5)), GODROCK, 6)
    add(mirror(lambda P: ell(P, (17, 66.5, -9.5), (7.5, 6.5, 7.5))), GODROCK, 4)
    add(mirror(lambda P: cap(P, (8.5, 36, -4), (11, 36.5, 17), 8.6, 7.8)), GODROCK, 5)
    add(mirror(lambda P: cap(P, (11, 35, 16.5), (12, 11, 20), 7.6, 7)), GODROCK, 3)
    # the robe falls between and over the legs in folds
    add(lambda P: box(P, (0, 21.5, 15.5 + 0), (19, 14, 6.5), 4) + fold(P, 1.25, .9), GODROCK, 2)
    add(lambda P: box(P, (0, 9.5, 16.5), (21, 3.2, 9), 3) + fold(P, 1.1, 1.0), GODROCK, 2)
    add(mirror(lambda P: cap(P, (11.5, 8.4, 22), (12.5, 7.6, 31), 4.0, 3.4)), GODROCK)
    for t in range(4):
        add(mirror(lambda P, t=t: ell(P, (9.8 + t * 1.9, 7.2, 34), (1.0, 1.4, 2.0))), GODROCK)
    # arms resting on the throne
    add(mirror(lambda P: cap(P, (19.5, 65, -9.5), (24.5, 49, -6), 6.6, 5.8)), GODROCK, 3)
    add(mirror(lambda P: cap(P, (24.5, 49.5, -6), (24, 48, 13), 6.2, 4.8) + np.sin(P[2] * 1.3) * .35), GODROCK, 3)
    add(mirror(lambda P: ell(P, (24, 47.5, 18.5), (4.6, 2.8, 5.2))), GODROCK, 1.5)
    for t in range(4):
        x = 20.8 + t * 2.15
        add(mirror(lambda P, x=x: np.minimum(cap(P, (x, 47.6, 21), (x, 46.6, 25.6), 1.15), cap(P, (x, 46.6, 25.6), (x, 42, 26), 1.1))), GODROCK)
    # mantle over the shoulders, sash
    add(lambda P: np.maximum(ell(P, (0, 69, -9), (21, 7.4, 11.5)), -(P[1] - 65.4 - np.abs(P[0]) * -.12)), GODDARK, 1)
    add(lambda P: np.maximum(np.abs(P[0] * .62 + (P[1] - 52)) - 2.6, ell(P, (0, 52, -9), (16, 21, 10.8))), GODDARK)
    # neck, head, hair
    add(lambda P: cap(P, (0, 70, -8.5), (0, 78, -7), 6.4, 5.8), GODROCK, 3)
    add(lambda P: np.maximum(ell(P, (0, 90, -9.6), (12.4, 14.4, 11.2)), P[2] - (1.2 - np.maximum(0, np.abs(P[0]) - 9) * 1.4)), GODDARK)
    add(mirror(tube([(11.2, 92, -8), (13.6, 82, -8), (12.4, 72, -4), (13, 62, 0)], 3.6, 1.5)), GODDARK)
    add(lambda P: ell(P, (0, 88.5, -6.5), (9.8, 12.8, 10.4)), GODROCK)
    add(lambda P: ell(P, (0, 81.5, -4.2), (7.6, 6.6, 8.4)), GODROCK, 3)
    add(lambda P: ell(P, (0, 77.2, .6), (3.8, 2.6, 3.6)), GODROCK, 2)
    add(mirror(lambda P: ell(P, (5.6, 84.6, .2), (3.4, 2.6, 3.4))), GODROCK, 2)       # cheekbones raised by the smile
    add(mirror(lambda P: ell(P, (4.2, 89.2, 4.0), (3.0, 1.65, 3.0))), None)            # sockets
    add(mirror(lambda P: cap(P, (1.5, 91.0, 3.6), (8.0, 93.0, .6), 1.2, .9)), GODROCK, 1)
    add(lambda P: cap(P, (0, 91, 3.6), (0, 85.8, 6.4), 1.15, 1.7), GODROCK, 1)
    add(mirror(lambda P: ell(P, (1.4, 85.4, 5.2), (1.1, .9, 1.2))), GODROCK)
    add(mirror(lambda P: ell(P, (4.2, 89.2, 2.4), (2.7, 1.35, 1.6))), 'redstone_block')
    add(mirror(lambda P: ell(P, (4.0, 89.2, 3.6), (1.0, 1.0, 1.2))), 'shroomlight')
    # the smile: a crescent from cheek to cheek, teeth inside
    lip = lambda P: 79.6 + .062 * P[0] ** 2
    grin = lambda P: np.maximum(np.maximum(np.abs(P[1] - lip(P)) - np.maximum(.35, 1.75 - .16 * np.abs(P[0])), np.abs(P[0]) - 7.4), -P[2] - 1)
    add(lambda P: np.maximum(grin(P), 1 - 0 * P[0] - (P[2] + 3.4)), None)
    add(lambda P: np.maximum(np.maximum(grin(P), P[2] - (3.9 - .055 * P[0] ** 2)), -(P[2] + 2)), 'smooth_quartz')
    add(lambda P: np.maximum(np.maximum(grin(P), P[2] - (4.6 - .055 * P[0] ** 2)), np.where((np.abs(P[1] - lip(P)) < .4) | (np.floor(P[0] + 40) % 3 == 0) & (np.abs(P[0]) > 1), -1, 1)), ('paint', 'black_concrete'))
    # crown: a band and nine blades of stone, the compass behind the head
    ring = lambda P: np.hypot(P[0], P[2] + 8.6)
    add(lambda P: np.maximum(np.abs(ring(P) - 11.4) - 1.6, np.abs(P[1] - 99.2) - 2.3), 'polished_andesite')
    add(lambda P: np.maximum(np.abs(ring(P) - 12.2) - 1.0, np.abs(P[1] - 99.2) - .55), 'gold_block')
    def blades(P):
        a = np.arctan2(P[0], P[2] + 8.6) / TAU * 11; q = np.abs(a - np.round(a)) * TAU / 11 * 11.6
        big = np.where(np.round(a) == 0, 13.0, 8.0)
        return np.maximum(np.abs(ring(P) - 11.6) - 1.1, np.maximum(q - np.maximum(0, 2.7 * (1 - (P[1] - 100) / big)), 100 - P[1]))
    add(blades, 'polished_andesite')
    return p

def halo(P):
    """The compass behind the head: two rings and eight long needles."""
    r = np.hypot(P[0], P[1] - 89); a = np.arctan2(P[0], P[1] - 89)
    f = np.minimum(np.abs(r - 25) - 1.5, np.abs(r - 18) - .8)
    k = a / TAU * 8; q = np.abs(k - np.round(k)) * TAU / 8 * r
    L = np.where(np.round(k) % 2 == 0, 35.0, 30.0)
    f = np.minimum(f, np.maximum(q - np.maximum(0, 2.6 * (L - r) / (L - 18)), 18 - r))
    return np.maximum(f, np.abs(P[2] + 20) - 1.3)

def guard(kind, m=STONE, dark=GODDARK, eyes='black_concrete'):
    """A stone guardian, 32 units tall, armoured, one weapon or instrument each."""
    p = []; add = lambda f, mt=m, k=0: p.append((f, mt, k))
    add(lambda P: box(P, (0, 1, 0), (6.6, 1.4, 5.4), .3), DEEP)
    robe = kind in ('livro', 'harpa', 'flauta')
    for s in (-1, 1):
        add(lambda P, s=s: cap(P, (s * 2.6, 3.4, .2), (s * 2.2, 14.5, 0), 2.0, 2.5))
        add(lambda P, s=s: ell(P, (s * 2.8, 3.2, 1.5), (1.8, 1.3, 3.2)))
        add(lambda P, s=s: ell(P, (s * 2.6, 9.4, 1.4), (1.9, 1.7, 1.6)), dark)
    if robe:
        add(lambda P: np.maximum(np.hypot(P[0], P[2] * 1.25) - (6.0 - P[1] * .13) + np.sin(np.arctan2(P[0], P[2]) * 11) * .4, np.maximum(2.4 - P[1], P[1] - 18)))
    else:
        add(lambda P: np.maximum(np.maximum(np.hypot(P[0], P[2] * 1.3) - (6.2 - (P[1] - 10) * .33) + np.sin(np.arctan2(P[0], P[2]) * 9) * .3, np.maximum(9.5 - P[1], P[1] - 17)), -(np.abs(P[0]) - np.maximum(0, (14 - P[1]) * .3)) * (P[2] > 0) - (P[2] <= 0) * 9), dark)
        add(lambda P: ell(P, (0, 16.6, 0), (4.1, 1.2, 3.2)), dark)
    add(lambda P: ell(P, (0, 20.5, 0), (4.7, 5.2, 3.3)))
    add(lambda P: ell(P, (0, 22.6, .6), (4.6, 2.9, 3.3)), m, 1)
    for s in (-1, 1):
        add(lambda P, s=s: np.maximum(ell(P, (s * 6.0, 24.0, 0), (2.9, 2.5, 2.9)), 22.6 - P[1]), dark)
    add(lambda P: cap(P, (0, 25, 0), (0, 27.4, .2), 1.5))
    add(lambda P: ell(P, (0, 29.4, .3), (2.3, 2.9, 2.6)))
    if kind == 'livro' or kind == 'flauta':
        add(lambda P: np.maximum(np.maximum(ell(P, (0, 29.4, -.2), (3.5, 4.0, 3.7)), -ell(P, (0, 28.8, 3.2), (2.3, 2.9, 2.6))), 25.6 - P[1]), dark)
    else:                                                           # helmet with a crest, dark slit for the eyes
        add(lambda P: np.maximum(ell(P, (0, 30.0, 0), (2.9, 3.4, 3.2)), 28.4 - P[1]), dark)
        add(lambda P: np.maximum(np.abs(P[0]) - .6, np.maximum(np.abs(np.hypot(P[1] - 29.6, P[2]) - 3.8) - 1.1, 30 - P[1])), m)
        add(lambda P: box(P, (0, 28.9, 2.0), (1.6, .5, 1.0)), eyes)
    def arm(s, el, hd):
        add(lambda P: cap(P, (s * 5.8, 23, 0), el, 1.6, 1.4)); add(lambda P: cap(P, el, hd, 1.5, 1.2)); add(lambda P: ell(P, hd, (1.5, 1.5, 1.5)))
    blade = lambda x, z, y0, y1, w, t=.7: (lambda P: np.maximum(np.maximum(np.abs(P[0] - x) - np.minimum(w, np.abs(P[1] - y0) * .5 + .3), np.abs(P[2] - z) - t), np.maximum(min(y0, y1) - P[1], P[1] - max(y0, y1))))
    iron = 'iron_block' if m is not DEMON else 'netherite_block'
    if kind == 'espada':                                            # both hands on a greatsword planted in front
        arm(1, (6.0, 18.4, 2.2), (.8, 17.4, 5.4)); arm(-1, (-6.0, 18.4, 2.2), (-.8, 16.2, 5.4))
        add(blade(0, 5.4, 2.4, 14.4, 1.7), iron); add(lambda P: box(P, (0, 14.8, 5.4), (4, .7, .9)), dark); add(lambda P: cap(P, (0, 15, 5.4), (0, 19.8, 5.4), .75), dark)
    elif kind == 'escudo':
        arm(-1, (-7.2, 18.6, 1.6), (-4.4, 17.6, 4.6)); arm(1, (7.6, 18.4, .4), (8.0, 16.2, 4.6))
        add(lambda P: np.maximum(np.abs(P[2] - 6.0 + (P[0] + 4.5) ** 2 * .05) - .8, np.maximum(np.abs(P[0] + 4.5) - np.minimum(4.3, (P[1] - 5) * .9), P[1] - 23.4)), iron)
        add(lambda P: np.maximum(np.abs(P[2] - 6.9) - .5, np.minimum(np.abs(P[0] + 4.5), np.abs(P[1] - 18)) - .6 + 9 * (np.hypot(P[0] + 4.5, (P[1] - 16) * .6) > 3.6)), dark)
        add(blade(8.0, 4.6, 30, 17.5, 1.1), iron); add(lambda P: box(P, (8, 17.4, 4.6), (2.4, .6, .9)), dark)
    elif kind == 'lanca':
        arm(1, (7.6, 18.6, .6), (7.4, 19.2, 4.4)); arm(-1, (-6.6, 17.6, .8), (-6.6, 12.6, 2.2))
        add(lambda P: cap(P, (7.4, 1.8, 4.6), (7.4, 34, 4.6), .62), dark)
        add(lambda P: np.maximum(np.maximum(np.abs(P[0] - 7.4) - np.minimum((40 - P[1]) * .42, (P[1] - 32.4) * 1.1), np.abs(P[2] - 4.6) - .7), 32.4 - P[1]), iron)
    elif kind == 'machado':
        arm(1, (7.0, 18.6, 1.8), (3.6, 18.0, 5.0)); arm(-1, (-7.0, 18.0, 1.8), (-2.4, 14.0, 5.0))
        add(lambda P: cap(P, (-4.4, 11.6, 5.2), (8.4, 25.4, 5.2), .7), dark)
        add(lambda P: np.maximum(np.abs(P[2] - 5.2) - .8, np.maximum(np.hypot(P[0] - 7.6, P[1] - 24.6) - 5.4, np.abs((P[0] - 7.6) * .73 + (P[1] - 24.6) * .69) - np.maximum(1.2, np.hypot(P[0] - 7.6, P[1] - 24.6) * .62))), iron)
    elif kind == 'arco':
        arm(-1, (-7.6, 19.6, 1.8), (-7.4, 19.4, 5.8)); arm(1, (7.2, 20.8, -.6), (3.6, 21.6, 3.4))
        add(lambda P: np.maximum(np.abs(np.hypot(P[1] - 19, P[2] + 5) - 12) - .8, np.maximum(np.abs(P[0] + 7.4) - .7, 1.6 - P[2])), iron)
    elif kind == 'livro':                                           # the tablet of the commandments
        arm(1, (6.4, 18.2, 2.4), (3.8, 15.6, 5.4)); arm(-1, (-6.4, 18.2, 2.4), (-3.8, 15.6, 5.4))
        add(lambda P: np.maximum(box(P, (0, 17.5, 6.6), (5.2, 6.4, .8), .3), np.hypot(P[0], (P[1] - 18)) - 7.4), iron)
        add(lambda P: np.maximum(box(P, (0, 17.4, 7.5), (3.6, 4.6, .6)), np.where((np.abs(P[1] % 2.3 - 1.15) < .42) & (np.sin(P[0] * 4.1 + np.floor(P[1] / 2.3) * 2.7) > -.45), -1, 1)), RUNE)
    elif kind == 'harpa':
        arm(1, (6.6, 18.4, 1.8), (4.4, 18.6, 5.2)); arm(-1, (-6.6, 17.4, 1.8), (-2.6, 14.6, 5.6))
        add(lambda P: np.maximum(np.abs(P[2] - 5.8) - .7, np.minimum(np.abs(np.hypot((P[0] - 1) * 1.1, P[1] - 18) - 6.2) - .8 + 9 * ((P[1] > 21) & (np.abs(P[0] - 1) < 3)), np.where((np.floor(P[0] * 1.0) % 2 == 0) & (np.hypot((P[0] - 1) * 1.1, P[1] - 18) < 6), -.1, 1))), iron)
    elif kind == 'flauta':
        arm(1, (7.0, 20.4, 2.8), (3.4, 26.4, 5.0)); arm(-1, (-7.0, 19.8, 2.8), (.4, 26.8, 5.0))
        add(lambda P: cap(P, (-.6, 27.2, 4.4), (8.4, 26.4, 5.6), .7), iron)
    return p

def angel():
    """The winged statue holding the stone tablet of the commandments."""
    p = guard('livro', PALE, STONE)
    for s in (-1, 1):
        for i, (tx, ty, w) in enumerate(((17, 38, 4.4), (20, 26, 4.2), (15, 13, 3.6))):
            def wing(P, s=s, tx=tx, ty=ty, w=w, i=i):
                x = P[0] * s; t = np.clip((x - 2.5) / (tx - 2.5), 0, 1)
                mid = 22 + (ty - 22) * t ** 1.15 + 3.2 * np.sin(t * math.pi) * (1 if i < 2 else .4)
                feather = np.abs((x * .8 + P[1] * .12) % 2 - 1) * 1.5
                return np.maximum(np.maximum(np.abs(P[2] + 3.6 + t * 2.4) - .95, np.maximum(1.5 - x, x - tx)), np.maximum(P[1] - mid - 1.0, mid - (w + 3.2) * (1 - t ** 3 * .8) - feather - P[1]))
            p.insert(0, (wing, PALE if i % 2 == 0 else STONE, 0))
    return p

def brazier_soul(g, x, y, z, h=9, r=1.6):
    """A post with a bowl of blue fire."""
    g.fill((x - 4, y, z - 4), (x + 4, y + h + 4, z + 4), lambda X, Y, Z: (np.hypot(X - x - .5, Z - z - .5) < np.where(Y < y + 1, 2.4, np.where(Y > y + h - 2, 1.1 + (Y - y - h + 2) * .75, .8))) & (Y < y + h), 'polished_blackstone')
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            if dx * dx + dz * dz <= 4:
                g.set(x + dx, y + h - 1, z + dz, 'soul_soil'); g.set(x + dx, y + h, z + dz, SOUL)

def templo():
    R, RW, RO = 96, 118, 126                                        # fight, inner wall, outer wall
    HW, HD = 84, 40                                                 # where the dome starts, its rise
    g = Grid((-RO, -34, -RO), (RO, HW + HD + 6, RO), 21)
    pol = lambda X, Z: (np.hypot(X, Z), np.arctan2(X, Z))
    # floor, wall and dome in one go
    g.fill(g.lo, (RO, -1, RO), lambda X, Y, Z: X * X + Z * Z < RO * RO, [('deepslate', 5), ('tuff', 2), ('cobbled_deepslate', 1)])
    def shell(X, Y, Z):
        r = np.hypot(X, Z); t = np.clip((Y - HW) / HD, 0, 1.2)
        inner = np.where(Y < HW, RW, RW * np.sqrt(np.maximum(0, 1 - t * t)))
        out = np.where(Y < HW, RO, np.sqrt(np.maximum(0, 1 - np.clip((Y - HW) / (HD + 6), 0, 1.2) ** 2)) * RO)
        return (r >= inner) & (r < out)
    g.fill((-RO, 0, -RO), g.hi, shell, WALL)
    # dome: ribs, rings and sunken panels
    def dome(X, Y, Z, lo, hi):
        r = np.sqrt(X * X + Z * Z + ((Y - HW) * RW / HD) ** 2)
        return (r >= RW + lo) & (r < RW + hi) & (Y >= HW - 1)
    el = lambda X, Y, Z: np.arctan2((Y - HW) * RW / HD, np.hypot(X, Z)) / (math.pi / 2)
    rib = lambda X, Z, n: np.abs((np.arctan2(X, Z) / TAU * n) % 1 - .5) * TAU / n * np.hypot(X, Z)     # distance from the middle between ribs
    g.fill((-RO, HW - 1, -RO), g.hi, lambda X, Y, Z: dome(X, Y, Z, 0, 2.5) & (np.hypot(X, Z) > 17), DEEP)
    g.fill((-RO, HW - 1, -RO), g.hi, lambda X, Y, Z: dome(X, Y, Z, -3.4, 2) & (np.hypot(X, Z) * TAU / 48 - rib(X, Z, 24) < 1.7) & (np.hypot(X, Z) > 15), [('polished_andesite', 3), ('stone_bricks', 2)])
    for e0 in (.17, .36, .55, .74):
        g.fill((-RO, HW - 1, -RO), g.hi, lambda X, Y, Z: dome(X, Y, Z, -2.4, 2) & (np.abs(el(X, Y, Z) - e0) < .016), [('polished_andesite', 3), ('stone_bricks', 2)])
    # a constellation of runes in the panels, the eye of light at the top
    g.fill((-RO, HW, -RO), g.hi, lambda X, Y, Z: dome(X, Y, Z, -.2, 1.2) & (np.abs(rib(X, Z, 24) - 0) < 1.0) & (np.abs((el(X, Y, Z) - .17) / .19 % 1 - .5) < .1) & (el(X, Y, Z) < .74), RUNE)
    g.fill((-22, HW + 20, -22), (22, HW + HD + 8, 22), lambda X, Y, Z: dome(X, Y, Z, -4, 3) & (np.abs(np.hypot(X, Z) - 16.5) < 2.2), 'polished_andesite')
    g.fill((-22, HW + 20, -22), (22, HW + HD + 8, 22), lambda X, Y, Z: dome(X, Y, Z, -1, 1.5) & (np.hypot(X, Z) < 14.5), lambda X, Y, Z, ax: np.where((np.abs(np.hypot(X, Z) - 9) < 1) | (np.abs(np.sin(np.arctan2(X, Z) * 4)) * np.hypot(X, Z) < 1.1), g.id('light_blue_concrete'), g.id(RUNE)))
    # pilasters, cornice, frieze of carved runes
    N = 24
    g.fill((-RW, 0, -RW), (RW, HW, RW), lambda X, Y, Z: (np.hypot(X, Z) > RW - np.where((Y < 5) | (Y > HW - 6), 5.5, 4)) & (np.hypot(X, Z) < RW + 1) & (np.hypot(X, Z) * TAU / 48 - rib(X, Z, N) < np.where((Y < 5) | (Y > HW - 6), 4.0, 3.0)), TRIM)
    g.fill((-RW, 0, -RW), (RW, HW, RW), lambda X, Y, Z: (np.hypot(X, Z) > RW - 3) & (np.hypot(X, Z) < RW + 1) & ((Y < 3) | (np.abs(Y - HW + 1.5) < 1.6)), DEEP)
    def frieze(X, Y, Z, ax):
        a = np.arctan2(X, Z) * RW; n = fbm(ax[0], ax[1], ax[2], 1.8, 1, 5)
        glyph = (np.floor(a / 1.0) % 4 != 0) & (n > .02)
        return np.where((np.abs(Y - 40.5) < 2.1) & glyph, g.id('light_blue_terracotta'), np.where(np.abs(np.abs(Y - 40.5) - 3) < .6, g.id('polished_deepslate'), g.id('deepslate_tiles')))
    g.fill((-RW - 1, 36, -RW - 1), (RW + 1, 45, RW + 1), lambda X, Y, Z: (np.abs(np.hypot(X, Z) - RW) < 1.1) & (np.abs(Y - 40.5) < 4), frieze)
    # recessed arches between the pilasters (the wall behind the statues reads dark)
    g.fill((-RW - 5, 3, -RW - 5), (RW + 5, 36, RW + 5), lambda X, Y, Z: (np.hypot(X, Z) >= RW - .5) & (np.hypot(X, Z) < RW + 4) & (rib(X, Z, N) < np.minimum(9.5, np.sqrt(np.maximum(0, (34 - Y) * 14)))), None)
    # second tier: tall blind windows with a blade of light, over the frieze
    g.fill((-RW - 5, 48, -RW - 5), (RW + 5, 80, RW + 5), lambda X, Y, Z: (np.hypot(X, Z) >= RW - .5) & (np.hypot(X, Z) < RW + 3) & (rib(X, Z, N) < np.minimum(6.5, np.sqrt(np.maximum(0, (78 - Y) * 5)))), None)
    g.fill((-RW - 5, 50, -RW - 5), (RW + 5, 74, RW + 5), lambda X, Y, Z: (np.hypot(X, Z) >= RW + 2.6) & (np.hypot(X, Z) < RW + 4.4) & (rib(X, Z, N) < 1.1 + 1.6 * (np.abs(Y - 66) < 1)), 'light_blue_concrete')
    # floor: slabs in rings, the great circle of the altar
    def floor(X, Y, Z, ax):
        r, a = pol(X, Z); X0, Z0 = np.floor(X), np.floor(Z)
        out = g.pick([('deepslate_tiles', 4), ('polished_deepslate', 3), ('cracked_deepslate_tiles', 1), ('deepslate_bricks', 2)], ax, np.broadcast_shapes(X.shape, Z.shape))
        n = fbm(ax[0], ax[1], ax[2], 14, 3, 3)
        ringi = np.floor(r / 7); joint = (r % 7 < .95) | (np.abs(((a / TAU * (6 + ringi * 6) + ringi * .37) % 1) - .5) * TAU * r / (6 + ringi * 6) > np.pi * r / (6 + ringi * 6) - .55)
        out = np.where(joint, g.id('polished_blackstone'), out)
        out = np.where((n > .38) & (r > 40), g.id('stone_bricks'), out); out = np.where((n > .52) & (r > 60), g.id('mossy_stone_bricks'), out)
        lit = g.id(RUNE); pale = g.id('polished_diorite'); blue = g.id('light_blue_terracotta')
        k = a / TAU * 12; q = np.abs(k - np.round(k)) * TAU / 12 * r
        out = np.where((r > 24) & (r < 42), g.id('polished_blackstone_bricks'), out)
        out = np.where((np.abs(r - 41) < .7) | (np.abs(r - 25) < .6), lit, out)
        out = np.where((np.abs(r - 38.6) < .6), pale, out)
        star = np.zeros_like(out, bool)
        for off in (0, TAU / 12, TAU / 24, TAU / 8):                # interlaced triangles
            b = (a + off) % (TAU / 3) - TAU / 6
            star |= np.abs(r * np.cos(b) - 19.3 * 1.0) < .55
        out = np.where(star & (r > 25) & (r < 38.4), blue, out)
        g1 = fbm(ax[0], ax[1], ax[2], 1.7, 1, 9)
        out = np.where((np.abs(r - 33) < 2.6) & (g1 > .22) & ~star, pale, out)
        out = np.where((r >= 42) & (r < RW) & (q < np.maximum(0, 2.2 - (r - 42) * .05)), pale, out)
        return out
    g.fill((-RW, 0, -RW), (RW, 0, RW), lambda X, Y, Z: X * X + Z * Z < (RW + 1) ** 2, floor)
    # altar: two low steps, the stone in the middle, a ring of blue fire round it
    for r, y in ((13, 1), (9.5, 2)):
        g.fill((-14, y, -14), (14, y, 14), lambda X, Y, Z: np.hypot(X, Z) < r, lambda X, Y, Z, ax: np.where(np.hypot(X, Z) > r - 1.1, g.id('polished_diorite'), np.where(np.abs(np.hypot(X, Z) - 5) < .7, g.id(RUNE), g.id('polished_andesite'))))
    for k in range(24):
        a = k / 24 * TAU; x, z = round(math.sin(a) * 20), round(math.cos(a) * 20)
        if k % 6 == 0:
            continue                                                # four ways in
        g.box(x - 1, 1, z - 1, x + 1, 1, z + 1, 'polished_blackstone_bricks'); g.set(x, 1, z, 'soul_soil'); g.set(x, 2, z, SOUL)
    # the way to the throne
    g.box(-9, 0, -84, 9, 0, -43, lambda X, Y, Z, ax: np.where(np.abs(X) > 8, g.id('polished_diorite'), np.where(np.abs(X) > 6.9, g.id('light_blue_terracotta'), np.where((np.floor(Z) % 6 == 0), g.id('polished_blackstone'), g.id('polished_deepslate')))))
    # the God on his throne
    s = .95; at = (0, 5, -82)
    for i, (hw, zf) in enumerate(((52, -44), (47, -48), (42, -52), (40, -55), (39, -57))):
        g.fill((-hw, i + 1, -RW), (hw, i + 1, zf), lambda X, Y, Z: np.hypot(X, Z) < RW, lambda X, Y, Z, ax: np.where((np.abs(X) > hw - 1.2) | (Z > zf - .6), g.id('polished_andesite'), g.pick(DEEP, ax, np.broadcast_shapes(X.shape, Z.shape))))
    g.figure(at, 0, s, [(halo, [('polished_andesite', 3), ('smooth_stone', 2)], 0)], 46, 140)
    g.figure(at, 0, s, [(lambda P: np.maximum(np.abs(np.hypot(P[0], P[1] - 89) - 21.5) - .7, np.abs(P[2] + 19) - 1), RUNE, 0)], 46, 140)
    g.figure(at, 0, s, god(), 46, 128)
    # the guardians against the wall
    kinds = ('espada', 'lanca', 'escudo', 'harpa', 'machado', 'arco', 'espada', 'flauta', 'lanca', 'escudo', 'machado')
    j = 0
    for k in range(N):
        a = k / N * TAU                                             # 0 = the door side (+z)
        if k == 0 or 9 <= k <= 15:
            continue
        x, z = math.sin(a) * 107, math.cos(a) * 107
        yaw = a + math.pi; h = 7
        g.fill((x - 9, 1, z - 9), (x + 9, h, z + 9), lambda X, Y, Z: np.maximum(np.abs((X - x) * math.cos(a) - (Z - z) * math.sin(a)), np.abs((X - x) * math.sin(a) + (Z - z) * math.cos(a))) < np.where((Y < 3) | (Y > h - 1), 8.4, 7.2), [('stone_bricks', 3), ('polished_andesite', 2), ('mossy_stone_bricks', .6)])
        g.figure((x, h, z), yaw, 1.04, guard(kinds[j % len(kinds)]), 13, 41, shade=1); j += 1
        for q in (-1, 1):                                           # torches of blue fire on the pilasters
            b = a + q * TAU / 48
            if q > 0 or k in (1, 16):
                tx, tz = math.sin(b) * (RW - 7), math.cos(b) * (RW - 7)
                g.fill((tx - 3, 15, tz - 3), (tx + 3, 21, tz + 3), lambda X, Y, Z: np.hypot(X - tx, Z - tz) < .7 + (Y - 15) * .42, 'polished_blackstone')
                g.fill((math.sin(b) * (RW - 5) - 6, 16, math.cos(b) * (RW - 5) - 6), (math.sin(b) * (RW - 5) + 6, 18, math.cos(b) * (RW - 5) + 6), lambda X, Y, Z: (np.abs(X * math.cos(b) - Z * math.sin(b)) < 1.1) & (np.hypot(X, Z) > RW - 8) & (np.hypot(X, Z) < RW), 'polished_blackstone')
                for dx in range(-2, 3):
                    for dz in range(-2, 3):
                        if dx * dx + dz * dz <= 5 and g.get(math.floor(tx) + dx, 21, math.floor(tz) + dz):
                            g.set(math.floor(tx) + dx, 21, math.floor(tz) + dz, 'soul_soil'); g.set(math.floor(tx) + dx, 22, math.floor(tz) + dz, SOUL)
    # two winged statues in front, one holding the commandments each side, and fighters' cover: pillars
    for sx in (-1, 1):
        x, z = sx * 62, -46
        g.fill((x - 14, 1, z - 14), (x + 14, 5, z + 14), lambda X, Y, Z: np.hypot(X - x, Z - z) < 12.5 - np.floor(Y / 2) * 1.2, [('polished_andesite', 3), ('stone_bricks', 3)])
        g.figure((x, 5, z), -sx * .95, 1.35, angel(), 23, 46, shade=1)
    def pillar(x, z, h, broken=False):
        n = (hash((x, z)) % 7) * .4
        g.fill((x - 6, 1, z - 6), (x + 6, HW + 60, z + 6), lambda X, Y, Z: (np.hypot(X - x - .5, Z - z - .5) < np.where(Y < 4, 4.6, np.where((Y > h - 6) & (not broken), 2.8 + (Y - h + 6) * .6, 2.8 + .35 * np.sin(np.arctan2(X - x - .5, Z - z - .5) * 10)))) & (Y < h + (((X - x) * .9 + (Z - z) * .5 + n) if broken else 0)), lambda X, Y, Z, ax: np.where((np.abs(Y % 14 - 8) < .9), g.id('polished_blackstone_bricks'), g.pick([('stone_bricks', 3), ('polished_andesite', 3), ('cracked_stone_bricks', 1)], ax, np.broadcast_shapes(X.shape, Y.shape, Z.shape))))
    for sx in (-1, 1):
        for i, (x, z) in enumerate(((50, 46), (74, 4))):
            broken = (i + (sx > 0)) % 2 == 0
            r = math.hypot(x, z); top = HW + HD * math.sqrt(1 - (r / RW) ** 2)
            pillar(sx * x, z, 17 if broken else top + 1, broken)
            if broken:                                              # the fallen drum beside it
                fx, fz = sx * (x - 13), z + 7
                g.fill((fx - 9, 1, fz - 5), (fx + 9, 8, fz + 5), lambda X, Y, Z: (np.hypot(Y - 4, Z - fz) < 3.4) & (np.abs(X - fx) < 7 + np.sin(Y * 2 + Z) * .8), TRIM)
    for sx in (-1, 1):
        for x, z in ((14, -46), (14, -66), (24, 74), (56, -8), (30, 28), (30, -28)):
            brazier_soul(g, sx * x, 1 if z != -66 else g.top(sx * x, z, 8) + 1, z)
    # the door they came in through, shut
    def door(X, Y, Z, ax):
        x = np.abs(X); arch = Y < 33 - 13 + np.sqrt(np.maximum(0, 169 - x * x))
        n = fbm(ax[0], ax[1], ax[2], 2.2, 1, 13)
        c = np.where((x < .8), g.id('black_concrete'), np.where((np.floor(Y) % 8 == 0) | (np.abs(x - 12) < .8), g.id('polished_blackstone'), np.where((np.floor(Y) % 8 == 4) & (np.abs(x - 6.5) < 1), g.id('gold_block'), np.where(n > .3, g.id('cut_copper'), g.id('exposed_cut_copper')))))
        return np.where(arch, c, g.id('polished_andesite'))
    g.fill((-18, 1, RW - 12), (18, 40, RW + 3), lambda X, Y, Z: (np.abs(X) < 17) & (Y < 40 - np.abs(X) * .35) & (Z > RW - 8 + (np.abs(X) < 13) * (Y < 20 + np.sqrt(np.maximum(0, 169 - X * X))) * 3), door)
    # rubble where the ceiling gave in
    rng = g.rng
    for i in range(34):
        a = rng.uniform(0, TAU); r = rng.uniform(48, 92); x, z = math.sin(a) * r, math.cos(a) * r; q = rng.uniform(1.4, 3.6)
        if abs(x) < 14 or z < -42 and abs(x) < 80:
            continue
        g.fill((x - 5, 1, z - 5), (x + 5, 6, z + 5), lambda X, Y, Z: ((X - x) / q) ** 2 + ((Y - .6) / (q * .8)) ** 2 + ((Z - z) / q) ** 2 < 1 + .3 * np.sin(X * 2 + Z), WALL, 'air')
    v = g.to_vox()
    inside = lambda x, y, z: (y > -.5) & np.where(y < HW, np.hypot(x, z) < RW + 4.2, np.sqrt(x * x + z * z + ((y - HW) * RW / HD) ** 2) < RW + .5)
    meta = dict(universo='solo', personagem='Sung Jinwoo', lugar='Templo Duplo', nome='O Templo Duplo', raioFixo=True, aberto=True,
                R=R, altura=108, ceu=['#0a1420', '#16283a'], neblina=[150, 420], skyLight=0, clara=True, luzAlvo=(10, 13), luzFora=24,
                jogador=[0, 1, 30], desafiante=[0, 1, -30], tints=dict(water=(60, 130, 200)))
    return v, meta, inside

# ==== the hundredth floor of the Demon Castle ===========================================================================
KEEP = [('polished_blackstone_bricks', 5), ('blackstone', 2), ('deepslate_tiles', 3), ('cracked_polished_blackstone_bricks', 1.4), ('nether_bricks', 1.6)]
KEEP2 = [('nether_bricks', 4), ('red_nether_bricks', 2), ('polished_blackstone_bricks', 2)]
EMBER = 'shroomlight'

def demon():
    """A demon knight: the guardian's body in black stone with horns, bat wings and burning eyes."""
    p = guard('espada', DEMON, DEMON2, EMBER)
    p.append((mirror(tube([(2.2, 31.6, 0), (6.2, 32.6, -.6), (7.6, 37, 0), (5.2, 41.5, 2.4)], 1.35, .4)), DEMON, 0))
    def wing(P):
        x = np.abs(P[0]); t = np.clip((x - 2) / 20, 0, 1)
        top = 24 + 15 * np.sin(t * 2.2) - 4 * t ** 3
        k = (t * 4) % 1; low = 24 - 17 * t ** .5 + 7.5 * np.sin(k * math.pi) + 12 * t ** 4
        return np.maximum(np.maximum(np.abs(P[2] + 3.4 + t * 5) - .8, np.maximum(1.5 - x, x - 22)), np.maximum(P[1] - top, low - P[1]))
    p.insert(0, (wing, DEMON2, 0))
    for tx, ty in ((22, 32.5), (17, 14), (12, 8), (7, 10)):
        p.insert(1, (mirror(lambda P, tx=tx, ty=ty: cap(P, (3, 24, -3.4), (tx, ty, -3.4 - tx * .25), 1.2, .6)), DEMON, 0))
    p.insert(1, (mirror(tube([(3, 24, -3.4), (9, 35, -5), (15, 39, -7), (22, 33, -8.4)], 1.4, .7)), DEMON, 0))
    return p

def skull():
    """The horned skull over the throne, 24 wide without the horns."""
    p = []; add = lambda f, m, k=0: p.append((f, m, k))
    bone = dict(tons=('gray_concrete', 'gray_concrete_powder', 'light_gray_terracotta', 'bone_block[axis=y]'))
    add(lambda P: ell(P, (0, 15, 0), (10.5, 9.5, 9)), bone); add(lambda P: ell(P, (0, 6.5, 3), (6.6, 6, 7)), bone, 3)
    add(mirror(lambda P: ell(P, (7.6, 9.6, 3), (3.6, 2.6, 4.6))), bone, 2)
    add(mirror(lambda P: cap(P, (2, 15.2, 8.4), (9, 18.6, 4.6), 1.9, 1.5)), bone, 1)
    add(mirror(lambda P: ell(P, (4.5, 12.4, 8.2), (3.3, 2.7, 4.6))), None)
    add(lambda P: np.maximum(np.abs(P[0]) - np.maximum(0, (10.6 - P[1]) * .55), np.maximum(np.maximum(6.6 - P[1], P[1] - 10.6), 6 - P[2])), None)
    add(mirror(lambda P: ell(P, (4.5, 12.4, 5.0), (2.5, 2, 1.8))), EMBER)
    add(lambda P: np.maximum(np.maximum(np.abs(P[1] - 3.4) - .7, np.abs(P[0]) - 5.6), 4 - P[2]), None)
    for i in range(5):
        add(mirror(lambda P, i=i: cap(P, (.7 + i * 1.25, 4.6, 9.2 - i * i * .22), (.7 + i * 1.25, 2.0 - (i == 2) * 2.2, 9.4 - i * i * .22), .75, .35)), 'bone_block[axis=y]')
    add(mirror(tube([(8.5, 19, 0), (18, 19, -1), (23, 26, 1), (17, 37, 7)], 3.4, .6, 18)), DEMON)
    add(mirror(tube([(7, 21.5, -2), (11, 27, -4), (10, 33, -2)], 1.9, .5)), DEMON)
    return p

def castelo():
    R, RT, EXT, Y0 = 86, 100, 188, -72                              # fight, roof of the tower, map, streets of the city
    g = Grid((-EXT, Y0 - 6, -EXT), (EXT, 104, EXT), 33); rng = g.rng
    S = lambda *q: np.broadcast_shapes(*[t.shape for t in q])
    ang = lambda X, Z: np.arctan2(X, Z) / TAU
    # ---- the burning city ----
    def ground(X, Y, Z, ax):
        n = fbm(ax[0], ax[1] * 0, ax[2], 9, 3, 4); q = np.abs(fbm(ax[0], ax[1] * 0, ax[2], 34, 3, 8))
        road = (np.floor(X + 400) % 26 < 6) | (np.floor(Z + 400) % 26 < 6)
        out = np.where(road, g.id('black_concrete'), g.pick([('gray_concrete_powder', 3), ('blackstone', 3), ('coarse_dirt', 1.4), ('basalt[axis=y]', 1)], ax, S(X, Y, Z)))
        out = np.where(road & ((np.floor(X + 400) % 26 == 2) & (np.floor(Z) % 5 < 3) | (np.floor(Z + 400) % 26 == 2) & (np.floor(X) % 5 < 3)), g.id('light_gray_concrete'), out)
        out = np.where(n > .5, g.id('netherrack'), out)
        return np.where(q < .035, g.id('magma_block'), np.where(q < .013, g.id('lava'), out))
    g.fill((-EXT, Y0 - 5, -EXT), (EXT, Y0, EXT), lambda X, Y, Z: np.hypot(X, Z) < EXT - 3 + 3 * np.sin(np.arctan2(X, Z) * 17), ground)
    FACE = (('gray_concrete', 'light_gray_concrete'), ('light_gray_concrete', 'white_terracotta'), ('stone', 'gray_concrete'), ('cyan_terracotta', 'gray_concrete'), ('brown_terracotta', 'gray_terracotta'), ('stone_bricks', 'gray_concrete'))
    def tower(x, z, w, d, h, kind=0, lean=(0, 0), brk=9, seed=0):
        a, b = FACE[kind % len(FACE)]
        def body(X, Y, Z):
            y = Y - Y0; U, V = np.abs(X - x - lean[0] * y), np.abs(Z - z - lean[1] * y)
            cut = h - brk + brk * np.sin(X * .31 + seed) * np.cos(Z * .27 + seed * 2) + brk * .5 * np.sin(X * .9 + Z * 1.3)
            shell = np.minimum(w - U, d - V) < 1.0
            return (U < w) & (V < d) & (y < cut) & (y > 0) & (shell | (np.floor(y) % 5 == 0) | (y < 3))
        def skin(X, Y, Z, ax):
            y = np.floor(Y - Y0); U, V = np.floor(X - x - lean[0] * y), np.floor(Z - z - lean[1] * y)
            face_z = np.abs(Z - z - lean[1] * y) > d - 1.0
            along = np.where(face_z, U, V)
            win = (y % 5 >= 2) & (along % 4 != 0)
            cell = (np.floor(along / 4) * 13.7 + np.floor(y / 5) * 7.3 + np.where(face_z, 3.1, 0) + seed) % 1000
            lit = np.abs(np.sin(cell * 12.9898) * 43758.5453) % 1
            heat = fbm(ax[0], ax[1], ax[2], 16, 2, 77)
            o = np.where(y % 5 == 0, g.id(b), g.id(a))
            glow = np.where(lit < .5, g.id('orange_stained_glass'), g.id('magma_block')); glow = np.where(lit < .2, g.id(EMBER), g.id('magma_block'))
            o = np.where(win, np.where((heat > .16) & (lit < .62), glow, g.id('black_concrete')), o)
            return np.where((heat > .3) & ~win, g.id('blackstone'), o)
        L = [abs(q) * h + 1 for q in lean]
        g.fill((x - w - L[0], Y0 + 1, z - d - L[1]), (x + w + L[0], Y0 + h + brk + 2, z + d + L[1]), body, skin)
    n_b = 0
    for gx in range(-8, 8):
        for gz in range(-8, 8):
            x, z = gx * 26 - 400 % 26 + 16 + 26, gz * 26 - 400 % 26 + 16 + 26; r = math.hypot(x, z)
            if r < 124 or r > EXT - 13:
                continue
            n_b += 1; q = rng.random()
            if q < .12:                                             # only a heap of rubble left
                g.fill((x - 9, Y0 + 1, z - 9), (x + 9, Y0 + 9, z + 9), lambda X, Y, Z: (Y - Y0) < 7 * (1 - (np.hypot(X - x, Z - z) / 9.5) ** 2) + np.sin(X * 1.7 + Z) * 1.2, [('gray_concrete', 3), ('stone', 2), ('blackstone', 3), ('magma_block', .5)])
                continue
            h = 14 + 44 * rng.random() ** 1.5 + (18 if rng.random() < .2 else 0)
            if z > 60 and abs(x) < 90:
                h = min(h, 48)
            tower(x, z, rng.integers(6, 10), rng.integers(6, 10), h, int(rng.integers(6)), (rng.normal(0, .06), rng.normal(0, .06)) if rng.random() < .35 else (0, 0), rng.uniform(4, 12), rng.uniform(0, 50))
    # the two landmarks of Seoul: the glass needle, broken at the top, and the tower on the hill
    def needle(X, Y, Z):
        y = Y - Y0; w = 13.5 * np.sqrt(np.maximum(0, 1 - (y / 142) ** 2)) + .5; U, V = np.abs(X - 128), np.abs(Z + 92)
        m = np.maximum(np.maximum(U, V), (U + V) * .74)
        return (m < w) & (y > 0) & (y < 118 + (X - 128) * 1.1 + np.sin(Z * 1.1) * 3) & ((m > w - 1.6) | (np.floor(y) % 5 == 0))
    def glass(X, Y, Z, ax):
        heat = fbm(ax[0], ax[1], ax[2], 18, 2, 12); y = np.floor(Y)
        return np.where(np.floor(X + Z) % 6 == 0, g.id('light_gray_concrete'), np.where(y % 5 == 0, g.id('gray_concrete'), np.where(heat > .3, g.id(EMBER), np.where(heat > .2, g.id('magma_block'), g.id('cyan_terracotta')))))
    g.fill((112, Y0 + 1, -108), (144, 64, -76), needle, glass)
    hx, hz = -136, 78
    g.fill((hx - 40, Y0 + 1, hz - 40), (hx + 40, Y0 + 34, hz + 40), lambda X, Y, Z: (Y - Y0 < 30 * np.exp(-((X - hx) ** 2 + (Z - hz) ** 2) / 380) - 2 + np.sin(X * .5) * np.cos(Z * .4) * 1.5) & (np.hypot(X, Z) < EXT - 3), [('blackstone', 3), ('coarse_dirt', 3), ('basalt[axis=y]', 2), ('magma_block', .5)])
    prof = [(0, 4.2), (38, 3.2), (39, 7), (43, 10.5), (46, 10.5), (47, 8.5), (51, 8.5), (54, 5), (55, 2.4), (72, 1.7), (73, .8), (96, .5)]
    g.fill((hx - 12, Y0 + 24, hz - 12), (hx + 12, 52, hz + 12), lambda X, Y, Z: np.hypot(X - hx - .5, Z - hz - .5) < np.interp(Y - Y0 - 26, *zip(*prof)), lambda X, Y, Z, ax: np.where((np.abs(Y - Y0 - 26 - 49) < 1.6) | (np.abs(Y - Y0 - 26 - 44) < .8), g.id(EMBER), np.where((Y - Y0 - 26 > 55) & (np.floor(Y) % 8 < 4), g.id('red_concrete'), g.id('light_gray_concrete'))))
    # ---- the tower itself, floor under floor ----
    rad = lambda Y: RT - 2 + (-Y) * .13
    def keep(X, Y, Z):
        r = np.hypot(X, Z); a = ang(X, Z) * 40; k = np.abs(a % 1 - .5) * 2                      # 1 = on a rib
        fl = (np.floor(-Y) % 14)
        out = rad(Y) + np.where(k > .78, 3.4, 0) + np.where((fl < 2) & (Y < -1), 2.2, 0)
        return (r < out) & ((Y > -38) | (r > rad(Y) - 7))
    def keepm(X, Y, Z, ax):
        r = np.hypot(X, Z); a = ang(X, Z) * 40; k = np.abs(a % 1 - .5) * 2; fl = np.floor(-Y) % 14
        o = g.pick(KEEP, ax, S(X, Y, Z))
        o = np.where(k > .78, g.pick(DEEP, ax, S(X, Y, Z)), np.where(fl < 2, g.id('red_nether_bricks'), o))
        arch = (k < .30 - np.maximum(0, 6 - fl) * .06) & (fl >= 4) & (fl <= 11)
        lit = np.abs(np.sin(np.floor(a) * 12.9 + np.floor(-Y / 14) * 78.2) * 43758.5) % 1
        return np.where(arch & (Y < -2), np.where(lit < .72, g.id(EMBER), g.id('black_concrete')), o)
    g.fill((-RT - 18, Y0 + 1, -RT - 18), (RT + 18, -1, RT + 18), keep, keepm)
    # ---- the roof ----
    def floor(X, Y, Z, ax):
        r = np.hypot(X, Z); a = np.arctan2(X, Z); n = fbm(ax[0], ax[1], ax[2], 15, 3, 3)
        o = np.where((np.floor(X / 6) + np.floor(Z / 6)) % 2 == 0, g.pick([('polished_blackstone_bricks', 4), ('cracked_polished_blackstone_bricks', 1.5), ('blackstone', 1)], ax, S(X, Y, Z)), g.pick([('deepslate_tiles', 4), ('cracked_deepslate_tiles', 1), ('polished_deepslate', 1.5)], ax, S(X, Y, Z)))
        o = np.where((np.floor(X) % 6 == 0) | (np.floor(Z) % 6 == 0), g.id('polished_blackstone'), o)
        red, em, blood = g.id('red_nether_bricks'), g.id(EMBER), g.id('red_terracotta')
        o = np.where(r < 47, g.pick([('polished_blackstone', 4), ('black_concrete', 1)], ax, S(X, Y, Z)), o)
        o = np.where((np.abs(r - 46) < 1.3) | (np.abs(r - 36.5) < .9), blood, o)
        o = np.where((np.abs(r - 46) < .55), em, o)
        star = np.zeros(S(X, Y, Z), bool)
        for i in range(7):                                          # a seven pointed star drawn in one stroke
            p, q = i * TAU / 7 + math.pi, (i + 3) * TAU / 7 + math.pi
            x0, z0, x1, z1 = [36 * t for t in (math.sin(p), math.cos(p), math.sin(q), math.cos(q))]
            L = math.hypot(x1 - x0, z1 - z0); star |= (np.abs((X - x0) * (z1 - z0) - (Z - z0) * (x1 - x0)) / L < .75) & (r < 36.5)
        o = np.where(star, blood, o); o = np.where(star & (fbm(ax[0], ax[1], ax[2], 5, 2, 6) > .12), em, o)
        rune = (np.abs(r - 41.3) < 2.6) & (np.floor(a / TAU * 220) % 4 != 0) & (fbm(ax[0], ax[1], ax[2], 1.7, 1, 9) > .16)
        o = np.where(rune, red, o)
        o = np.where((r < 9), np.where(np.abs(r - 7.5) < .8, blood, np.where(r < 4.5, g.id('crying_obsidian'), g.id('obsidian'))), o)
        crack = np.abs(fbm(ax[0], ax[1], ax[2], 40, 4, 19)); 
        o = np.where((r > 48) & (crack < .012) & (n > -.2), g.id('magma_block'), np.where((r > 48) & (crack < .026) & (n > -.2), g.id('blackstone'), o))
        run = (np.abs(X) < 8.5) & (Z < -46) & (Z > -62)             # the carpet to the throne
        return np.where(run, np.where(np.abs(X) > 7, g.id('gold_block'), np.where(np.abs(X) > 5.6, g.id('black_wool'), g.id('red_wool'))), o)
    g.fill((-RT, 0, -RT), (RT, 0, RT), lambda X, Y, Z: np.hypot(X, Z) < RT, floor)
    def parapet(X, Y, Z):
        r = np.hypot(X, Z); a = ang(X, Z) * 120; k = np.abs(a % 1 - .5) * 2
        gone = np.sin(ang(X, Z) * TAU * 5 + 1.2) + np.sin(ang(X, Z) * TAU * 11) * .7
        top = np.where(k > .5, 6.5, 3.2) - np.maximum(0, gone - .7) * 6
        return (r > RT - 4) & (r < RT + 1.5) & (Y < top)
    g.fill((-RT - 3, 1, -RT - 3), (RT + 3, 8, RT + 3), parapet, KEEP)
    # ---- spires round the roof ----
    def spire(x, z, h, r, cone, broken=False, y0=Y0 + 1):
        def f(X, Y, Z):
            q = np.hypot(X - x, Z - z); a = np.arctan2(X - x, Z - z); w = r + np.where(np.cos(a * 8) > .55, 1.1, 0)
            w = np.where((Y > h - 7) & (Y < h), r + 2.6, w)
            w = np.where(Y >= h, (r + 2.2) * np.maximum(0, 1 - (Y - h) / cone) ** 1.15 + .35, w)
            if broken:
                w = np.where(Y > h - 10 + (X - x) * 1.3 + np.sin(Z * 1.4) * 2, 0, w)
            hollow = (q < w - 2.2) & (Y < h - 1) & (Y > 2)
            return (q < w) & ~hollow & (Y < h + cone + 8)
        def m(X, Y, Z, ax):
            a = np.arctan2(X - x, Z - z) / TAU * 8; k = np.abs(a % 1 - .5) * 2; fl = np.floor(Y + 140) % 14; q = np.hypot(X - x, Z - z)
            o = np.where(Y >= h, np.where(np.floor(Y) % 6 == 0, g.id('red_nether_bricks'), g.pick([('blackstone', 2), ('deepslate_tiles', 4), ('nether_bricks', 1)], ax, S(X, Y, Z))), g.pick(KEEP, ax, S(X, Y, Z)))
            win = (k < .34 - np.maximum(0, fl - 9) * .1) & (fl > 3) & (fl < 12) & (Y < h - 7) & (q > r - 1.7)
            return np.where(win, g.id(EMBER), np.where((fl < 1) & (Y < h), g.id('red_nether_bricks'), o))
        g.fill((x - r - 4, y0, z - r - 4), (x + r + 4, h + cone + 8, z + r + 4), f, m)
        if not broken:                                              # claws round the foot of the roof
            for i in range(4):
                a = i * TAU / 4 + TAU / 8; X0, Z0 = x + math.sin(a) * (r + 1), z + math.cos(a) * (r + 1)
                g.figure((X0, h - 3, Z0), a, 1, [(tube([(0, 0, 0), (0, 3, 4.5), (0, 9, 5.5), (0, 14, 2.5)], 1.6, .4), 'polished_blackstone', 0)], 10, 18)
    for k, (h, r, c, b) in enumerate(((30, 8, 32, 0), (44, 9, 38, 0), (22, 8, 0, 1), (34, 8, 34, 0), (34, 8, 34, 0), (36, 8, 0, 1), (44, 9, 38, 0), (30, 8, 32, 0))):
        a = (k + .5) / 8 * TAU; x, z = math.sin(a) * (RT + 3), math.cos(a) * (RT + 3)
        spire(x, z, h, r, max(c, 1), bool(b))
    # ---- the throne ----
    for i in range(12):
        hw, zf = 34 - i * .7, -54 - i * 1.6
        g.box(-hw, i + 1, -96, hw, i + 1, zf, lambda X, Y, Z, ax: np.where((np.abs(X) < 7) & (Z > -72), np.where(np.abs(X) > 5.6, g.id('black_wool'), g.id('red_wool')), np.where((np.abs(X) > hw - 1.1) | (Z > zf - .8), g.id('polished_blackstone'), g.pick(KEEP, ax, S(X, Y, Z)))))
    BZ = -90                                                        # the great wall behind it
    def back(X, Y, Z):
        x = np.abs(X); t = np.maximum(0, 74 - x * 1.5) ; side = np.where(x > 25, 50 - (x - 25) * .62 + np.where(np.floor(x) % 9 < 3, 7, 0), 0)
        top = np.maximum(np.where(x < 25, np.maximum(t, 40), 0), side)
        dep = np.where(x < 25, 4.5, np.where(np.floor(x) % 9 < 3, 4.5, 2.5))
        return (np.abs(Z - BZ) < dep) & (Y < top) & (x < 62) & (np.hypot(X, Z) < RT + 12)
    def backm(X, Y, Z, ax):
        x = np.abs(X); r = np.hypot(X, Y - 47); a = np.arctan2(X, Y - 47)
        o = np.where(np.floor(Y) % 12 == 0, g.id('red_nether_bricks'), g.pick(KEEP, ax, S(X, Y, Z)))
        petal = np.abs((a / TAU * 12) % 1 - .5) * 2
        blue, deep, vio, lead = g.id('light_blue_stained_glass'), g.id('blue_stained_glass'), g.id('purple_stained_glass'), g.id('polished_blackstone')
        rose = np.where((np.abs(r - 13.6) < 1.1) | (np.abs(r - 5) < .7) | (petal > .86) & (r > 5), lead, np.where(r < 5, blue, np.where(r < 9.4, np.where(petal < .5, blue, vio), np.where(petal < .5, vio, deep))))
        o = np.where(r < 14.7, rose, o)
        ax_ = np.floor(x) % 9; lan = (x > 27) & (ax_ > 3) & (ax_ < 8) & (Y > 14) & (Y < 34 - (x - 27) * .4 - np.abs(ax_ - 5.6) * 1.6)
        return np.where(lan, np.where(np.floor(Y) % 6 == 0, lead, vio), o)
    g.fill((-62, 1, BZ - 5), (62, 78, BZ + 5), back, backm)
    g.fill((-14, 33, BZ - 3), (14, 61, BZ + 3), lambda X, Y, Z: (np.hypot(X, Y - 47) < 12.6) & (np.abs(Z - BZ) < 1), RUNE)      # the light in the glass
    g.fill((-14, 33, BZ), (14, 61, BZ + 6), lambda X, Y, Z: (np.hypot(X, Y - 47) < 12.6) & (Z > BZ + 1) & (Z < BZ + 3), lambda X, Y, Z, ax: backm(X, Y, Z, ax))
    g.fill((-15, 32, BZ + 2), (15, 62, BZ + 6), lambda X, Y, Z: (np.hypot(X, Y - 47) < 12.6) & (Z > BZ + 3), None)
    for sx in (-1, 1):
        spire(sx * 27, BZ, 66, 4.6, 26, y0=1); spire(sx * 60, BZ + 8, 36, 4, 20, y0=1)
        for bx in (16, 38, 47):                                     # banners
            bot = 14 if bx == 16 else 17
            top = 40 if bx == 16 else 34
            zf = BZ + (5 if bx == 16 else 5)
            g.fill((sx * bx - 4, bot - 4, zf - 1), (sx * bx + 4, top, zf), lambda X, Y, Z: (np.abs(X - sx * bx) < 3) & (np.floor(Z) == zf) & (Y > bot - 3 + np.abs(X - sx * bx) * 1.2), lambda X, Y, Z, ax: np.where(np.abs(X - sx * bx) > 2, g.id('black_wool'), np.where((np.abs(np.abs(X - sx * bx) + np.abs(Y - (top + bot) / 2) * .5 - 1.8) < .6), g.id('purple_wool'), g.id('red_wool'))))
            g.box(sx * bx - 4, top, zf - 1, sx * bx + 4, top, zf, 'polished_blackstone')
    g.figure((0, 62, BZ + 3), 0, .82, skull(), 27, 42)
    th = []; add = lambda f, m, k=0: th.append((f, m, k))
    add(lambda P: box(P, (0, 3, 0), (7, 3, 6), .6), DEMON); add(lambda P: box(P, (0, 6.2, .6), (4.4, .8, 4.6)), 'purple_wool')
    add(mirror(lambda P: box(P, (6, 8.4, .6), (1.5, 2.8, 5.6), .5)), DEMON); add(mirror(lambda P: ell(P, (6, 11.4, 5.8), (1.9, 1.7, 1.9))), 'gold_block')
    add(lambda P: np.maximum(box(P, (0, 15, -5), (6, 13, 1.4), .4), np.abs(P[0]) * 1.1 + P[1] - 29), DEMON); add(lambda P: np.maximum(box(P, (0, 14, -3.9), (4.6, 9.4, .7)), np.abs(P[0]) * 1.1 + P[1] - 25), 'gold_block'); add(lambda P: np.maximum(box(P, (0, 14, -3.6), (3.2, 8.2, .9)), np.abs(P[0]) * 1.1 + P[1] - 23), [('purple_wool', 3), ('purple_concrete', 2)])
    for i in range(6):                                              # blades fanning out of the back
        a = .2 + i * .27; L = 27 - i * 2.6
        add(mirror(lambda P, a=a, L=L: (lambda u, w: np.maximum(np.maximum(np.abs(w) - np.maximum(0, 1.7 * np.minimum(1, (L - u) / 7)), np.abs(P[2] + 6) - .8), 4 - u))(P[0] * math.sin(a) + (P[1] - 9) * math.cos(a), P[0] * math.cos(a) - (P[1] - 9) * math.sin(a))), 'polished_blackstone' if i % 2 else DEMON2)
    g.figure((.5, 13, -79), 0, 1.0, th, 26, 40, shade=1)
    for sx in (-1, 1):
        brazier_soul(g, sx * 14, 13, -76, 9, 2); brazier_soul(g, sx * 22, 13, -84, 13, 2)
        x, z = sx * 50, -56                                         # the two demon knights
        g.fill((x - 13, 1, z - 13), (x + 13, 6, z + 13), lambda X, Y, Z: np.maximum(np.abs(X - x), np.abs(Z - z)) < 11.5 - np.floor(Y / 2), KEEP2)
        g.figure((x, 6, z), -sx * .5, 1.25, demon(), 25, 46, shade=1)
    # ---- the colonnade, half of it down ----
    def bowl(x, y, z):
        g.fill((x - 4, y, z - 4), (x + 4, y + 3, z + 4), lambda X, Y, Z: np.hypot(X - x - .5, Z - z - .5) < 1.8 + (Y - y) * .6, 'polished_blackstone')
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                if dx * dx + dz * dz <= 5:
                    g.set(x + dx, y + 3, z + dz, 'netherrack'); g.set(x + dx, y + 4, z + dz, FIRE)
    def column(x, z, h, broken):
        g.fill((x - 6, 1, z - 6), (x + 6, h + 8, z + 6), lambda X, Y, Z: (np.where(Y < 4, np.maximum(np.abs(X - x - .5), np.abs(Z - z - .5)) - 1.4, np.hypot(X - x - .5, Z - z - .5)) < np.where(Y > h - 4, 2.6 + (Y - h + 4) * .6, 2.5 + .7 * (np.cos(np.arctan2(X - x - .5, Z - z - .5) * 4) > .3))) & (Y < h + (np.sin(X * 1.3 + Z) * 2 + (X - x) if broken else 0)), lambda X, Y, Z, ax: np.where((np.floor(Y) % 10 == 5) | (Y < 2), g.id('red_nether_bricks'), g.pick(KEEP, ax, S(X, Y, Z))))
        if not broken:
            bowl(x, h, z)
    for sx in (-1, 1):
        for i, (x, z, h, br) in enumerate(((58, -18, 27, 0), (66, 6, 27, sx > 0), (62, 30, 27, 0), (48, 52, 27, sx < 0), (28, 66, 27, 0))):
            column(sx * x, z, 9 + i if br else h, bool(br))
            if br:
                fx, fz = sx * (x - 12), z + 5
                g.fill((fx - 11, 1, fz - 6), (fx + 11, 7, fz + 6), lambda X, Y, Z: (np.hypot(Y - 3.6, Z - fz - (X - fx) * .3) < 3.0) & (np.abs(X - fx) < 9 + np.sin(Y * 2 + Z) * .9) & (np.abs(X - fx - 2) > .8), KEEP)
        # gothic arches between the ones still standing
    def arch(x0, z0, x1, z1, y):
        L = math.hypot(x1 - x0, z1 - z0); ux, uz = (x1 - x0) / L, (z1 - z0) / L
        def f(X, Y, Z):
            u = (X - x0) * ux + (Z - z0) * uz; w = np.abs(-(X - x0) * uz + (Z - z0) * ux); t = np.abs(u / L * 2 - 1)
            low = y + 9 * np.sqrt(np.maximum(0, 1 - t ** 1.4)) - 3
            return (u > 0) & (u < L) & (w < 1.5) & (Y > low) & (Y < low + 3.2 + 2.4 * t ** 4)
        g.fill((min(x0, x1) - 3, y - 4, min(z0, z1) - 3), (max(x0, x1) + 3, y + 14, max(z0, z1) + 3), f, KEEP2, 'air')
    arch(-58.5, -18, -66.5, 6, 22); arch(-66.5, 6, -62.5, 30, 22); arch(48.5, 52, 28.5, 66, 22); arch(62.5, 30, 48.5, 52, 22)
    # ---- the gate from the floor below ----
    gz = 84
    g.fill((-15, 1, gz - 4), (15, 40, gz + 5), lambda X, Y, Z: (lambda x: (np.abs(Z - gz) < np.where(x > 8, 3.4, 1.8)) & (x < 12.5) & (Y < np.where(x > 8, 33 + (np.floor(x) % 3 == 1) * 4, 36 - x * .6)) & ~((x < 8) & (Y < 18 + 10 * np.sqrt(np.maximum(0, 1 - (x / 8) ** 1.5)))))(np.abs(X)), lambda X, Y, Z, ax: np.where(np.floor(Y) % 9 == 4, g.id('crying_obsidian'), g.pick(KEEP, ax, S(X, Y, Z))))
    g.fill((-9, 1, gz - 1), (9, 30, gz + 1), lambda X, Y, Z: (np.abs(X) < 8) & (Y < 18 + 10 * np.sqrt(np.maximum(0, 1 - (np.abs(X) / 8) ** 1.5))) & (np.floor(Z) == gz), lambda X, Y, Z, ax: np.where(fbm(ax[0], ax[1], ax[2], 6, 2, 3) + .25 * np.sin(np.hypot(X, Y - 13) * 1.1 + np.arctan2(X, Y - 13) * 2) > .1, g.id('magenta_stained_glass'), g.id('purple_stained_glass')))
    g.figure((0, 34, gz), math.pi, .4, skull(), 27, 42, shade=1)
    # stone thrown about, some still hot
    for i in range(30):
        a = rng.uniform(0, TAU); r = rng.uniform(50, 88); x, z = math.sin(a) * r, math.cos(a) * r; q = rng.uniform(1.3, 3.4)
        if abs(x) < 38 and z < -44 or abs(x) < 15 and z > 60:
            continue
        g.fill((x - 5, 1, z - 5), (x + 5, 5, z + 5), lambda X, Y, Z: ((X - x) / q) ** 2 + ((Y - .6) / (q * .8)) ** 2 + ((Z - z) / q) ** 2 < 1 + .3 * np.sin(X * 2 + Z), KEEP if i % 5 else [('magma_block', 1), ('blackstone', 2)], 'air')
    # fires: on the broken tops of the city and here and there on the roof
    P = g.a; H, W = P.shape[1], P.shape[0]
    for x in range(-EXT + 6, EXT - 6):
        zs = np.nonzero(rng.random(2 * EXT) < .035)[0] - EXT
        for z in zs.tolist():
            r = math.hypot(x, z)
            if r < 117 or r > EXT - 8:
                continue
            col = P[x + EXT, :, z + EXT]; y = int(np.nonzero(col)[0][-1]) + g.lo[1]
            if y < Y0 + 3 and rng.random() < .75 or y > 20 or 'glass' in g.get(x, y, z) or g.get(x, y, z) in ('lava', 'minecraft:lava'):
                continue
            g.set(x, y, z, 'netherrack'); g.set(x, y + 1, z, FIRE)
    v = g.to_vox()
    meta = dict(universo='solo', personagem='Sung Jinwoo', lugar='Castelo dos Demônios', nome='Castelo dos Demônios, andar 100', raioFixo=True, aberto=True,
                R=R, altura=100, ceu=['#2b0b12', '#8a2f1a'], neblina=[150, 430], skyLight=15, clara=True, luzFora=24,
                jogador=[0, 1, 30], desafiante=[0, 1, -30], tints={})
    return v, meta, None

BEDS = [('packed_mud', 2), ('tuff', 5), ('deepslate', 6), ('brown_terracotta', 2), ('cobbled_deepslate', 4), ('smooth_basalt', 3),
        ('black_terracotta', 2), ('blackstone', 5), ('tuff', 3), ('deepslate', 5)]

def strata(g, ax):
    """Beds of rock that bend and thin out, with veins of amber that light a crater from inside."""
    Y = ax[1].astype(np.float32)[None, :, None]; tab = np.array([g.id(b) for b, w in BEDS for _ in range(w)], np.uint16)
    out = tab[np.floor(Y + fbm(*ax, 46, 3, 61) * 16).astype(int) % len(tab)]
    vein = (np.abs(fbm(*ax, 19, 2, 67)) < .02) & (np.abs(fbm(*ax, 15, 2, 71)) < .09)
    return np.where(vein, g.id(EGG), out).astype(np.uint16)

# ==== Beru's cave =======================================================================================================
ROCK = [('deepslate', 5), ('tuff', 2.4), ('cobbled_deepslate', 2), ('blackstone', 1.6)]
RESIN = dict(tons=('black_terracotta', 'brown_terracotta', 'packed_mud', 'packed_mud'))
CHITIN = dict(tons=('coal_block', 'black_concrete_powder', 'gray_concrete', 'gray_concrete', 'cyan_terracotta'))
CHITIN2 = dict(tons=('black_terracotta', 'purple_terracotta', 'cyan_terracotta'))
FLESH = dict(tons=('purple_terracotta', 'magenta_terracotta', 'white_terracotta', 'white_terracotta', 'bone_block[axis=y]'))
EGG = 'ochre_froglight[axis=y]'
ACID = 'verdant_froglight[axis=y]'

def ant(dead=False):
    """A soldier ant, 28 long, head to +z. Dead ones lie on their back with the legs curled."""
    p = []; add = lambda f, m, k=0: p.append((f, m, k))
    seg = lambda P: np.sin((P[2] + 9) * 1.35) * .35
    add(lambda P: ell(P, (0, 6.2, -9), (4.6, 4.3, 7.6)) + seg(P), CHITIN)
    add(lambda P: ell(P, (0, 5.4, -1.6), (1.4, 1.5, 1.8)), CHITIN)
    add(lambda P: ell(P, (0, 5.8, 3), (2.5, 2.6, 4)), CHITIN); add(lambda P: ell(P, (0, 7.6, 2.6), (1.4, 1.6, 2.6)), CHITIN2)
    add(lambda P: ell(P, (0, 6.2, 9.4), (3.3, 2.7, 3.4)), CHITIN, 1)
    add(mirror(lambda P: ell(P, (2.6, 7.0, 10.6), (1.0, 1.2, 1.3))), 'redstone_block')
    add(mirror(tube([(1.6, 5, 11.6), (4.4, 4.6, 14.4), (2.8, 4.2, 17.6), (.5, 4.2, 17.2)], 1.0, .45, 10)), 'polished_blackstone')
    add(mirror(tube([(1, 8.4, 11), (2.6, 13, 13.4), (5, 11.6, 17.4)], .5, .4, 9)), CHITIN)
    for z0, z1, w in ((4.8, 10, 8.6), (3, 2.4, 10.4), (1, -6.4, 9.6)):
        pts = [(1.6, 5.4, z0), (w * .62, 13 if not dead else 1.5, (z0 + z1) / 2), (w, 7.5 if not dead else -4, z1), (w * 1.12 if not dead else w * .5, 0 if not dead else -6.5, z1 * 1.12)]
        add(mirror(tube(pts, .95, .5, 11)), CHITIN)
    if dead:
        return [((lambda f: (lambda P: f((P[0], 9.4 - P[1], P[2]))))(f), m, k) for f, m, k in p]
    return p

def queen():
    """The dead queen on her nest, 76 long: swollen pale belly full of eggs, armoured chest, crowned head fallen forward."""
    p = []; add = lambda f, m, k=0: p.append((f, m, k))
    ringz = lambda P: np.sin(P[2] * .82) * .9
    add(lambda P: ell(P, (0, 16, -22), (19, 17, 25)) + ringz(P), FLESH)
    for i in range(8):                                              # armour plates left on the back
        z = -42 + i * 5.6; w = 17.5 * math.sqrt(max(.05, 1 - ((z + 22) / 25) ** 2)) + 2.2
        add(lambda P, z=z, w=w: np.maximum(np.maximum(np.hypot(P[0], P[1] - 16) - w, np.abs(P[2] - z) - 1.9), 21 + np.abs(P[0]) * .12 - P[1]), CHITIN)
    q = np.random.default_rng(5)
    for i in range(26):                                             # eggs glowing through the skin
        a, z = q.uniform(-1.9, 1.9), q.uniform(-40, -6); w = math.sqrt(max(0, 1 - ((z + 22) / 25) ** 2)) * .98; r = q.uniform(1.3, 2.4)
        c = (math.sin(a) * 19 * w, 16 + math.cos(a + math.pi * (abs(a) < .9)) * 17 * w * (1 if abs(a) > .9 else .2), z)
        if c[1] < 22:
            add(lambda P, c=c, r=r: ell(P, c, (r, r, r)), EGG)
    add(lambda P: ell(P, (0, 13, 6), (5, 5, 6)), CHITIN, 2); add(lambda P: ell(P, (0, 13.5, 16), (8, 8.6, 9)), CHITIN, 2)
    add(lambda P: ell(P, (0, 20, 14), (5, 4.4, 7)), CHITIN2, 1)
    add(lambda P: cap(P, (0, 12, 22), (0, 8.4, 29), 4, 3.2), CHITIN, 2)
    add(lambda P: ell(P, (0, 8.4, 34), (7, 5.8, 7.4)), CHITIN, 2); add(lambda P: ell(P, (0, 5.4, 39), (4.6, 3.4, 4.4)), CHITIN2, 1)
    add(mirror(lambda P: ell(P, (5.4, 10, 36.4), (2.1, 2.0, 2.6))), 'gray_glazed_terracotta' if False else 'crying_obsidian')
    add(mirror(tube([(3.4, 5, 41), (9, 4, 46), (7, 3, 52), (1.6, 3, 52)], 1.9, .6, 14)), 'polished_blackstone')
    for x, h, z in ((0, 13, 32), (3.4, 11, 31), (6.4, 8, 29.6)):    # her crown
        add(mirror(tube([(x, 11, z), (x * 1.35, 11 + h * .6, z - 2), (x * 1.7, 11 + h, z - 6)], 1.5, .45, 9)), CHITIN)
    add(mirror(tube([(2.6, 13, 36), (7, 22, 40), (16, 17, 46), (22, 5, 47)], .9, .5, 16)), CHITIN)
    for z0, z1, w, h in ((21, 34, 25, 25), (16, 17, 30, 30), (11, -2, 31, 27)):
        add(mirror(tube([(5, 14, z0), (w * .55, h, (z0 + z1) / 2), (w * .92, h * .5, z1), (w, 0, z1 + 2)], 2.3, .8, 16)), CHITIN)
    add(lambda P: ell(P, (4, 21, -8), (5.5, 5, 6)), None)           # the wound that killed her
    add(lambda P: np.maximum(ell(P, (4, 20, -8), (7, 7, 7.6)), -ell(P, (4, 21, -8), (5.4, 4.9, 5.9))), ('paint', 'magenta_concrete'))
    return p

def caverna():
    R, RW, HC, EXT, DEEP = 92, 120, 90, 158, 66
    g = Grid((-EXT, -DEEP, -EXT), (EXT, 112, EXT), 57); rng = g.rng
    S = lambda *q: np.broadcast_shapes(*[t.shape for t in q])
    # tunnels: from a mouth in the wall outwards, with where they end
    T = []
    for i, (deg, y, r, up) in enumerate(((22, 5, 10, 3), (58, 22, 8, 7), (84, 5, 9, -1), (112, 34, 7, 6), (134, 7, 9, 4), (208, 10, 9, 3), (232, 38, 7, 5), (262, 5, 10, 2), (290, 26, 8, 7), (318, 6, 9, 2), (342, 44, 7, 5), (6, 52, 6, 4), (160, 56, 7, 4), (98, 60, 6, 3))):
        a = math.radians(deg); u = (math.sin(a), math.cos(a)); s = 104 if y < 30 else 96 if y < 54 else 84
        T.append((bent([(u[0] * s, y, u[1] * s), (u[0] * 126, y + up, u[1] * 126), (u[0] * 146 - u[1] * 12, y + up * 2, u[1] * 146 + u[0] * 12)], 9), r, a))
    lo, hi = (-EXT, -25, -EXT), (EXT, 111, EXT)
    sl, ax = g.region(lo, hi); X, Y, Z = np.ix_(*[q.astype(np.float32) for q in ax]); r = np.hypot(X, Z)
    n = fbm(*ax, 34, 4, 3); ridge = np.abs(fbm(*ax, 30, 2, 8))
    q = (r / RW) ** 2.6 + (np.maximum(Y, 0) / HC) ** 2.4
    rib = np.maximum(0, 1 - ridge / .055)                           # ribs of hardened resin all over the walls
    f = q + n * .30 + rib * .09
    # floor: flat in the middle, humps and hollows towards the wall
    fx = fbm(ax[0], np.array([0.]), ax[2], 24, 3, 11); fl = np.clip((r[:, :1, :] - 44) / 50, 0, 1) ** 1.3 * (4.5 + fx * 11) + np.maximum(0, fx - .1) * 2 * (r[:, :1, :] > 30)
    fl = np.floor(np.clip(fl, 0, 14))
    cave = (f < 1) & (Y > fl + .5)
    solid = (q + n * .30 < 1.8) | (Y < 1) & (r < RW + 14)
    P = (X, Y, Z)
    for pts, rr, a in T:                                            # rock round the tunnels, then the tunnels
        c = np.array(pts); b = [np.floor(c.min(0) - rr - 7).astype(int), np.ceil(c.max(0) + rr + 7).astype(int)]
        ss = tuple(slice(max(0, int(b[0][i] - lo[i])), max(0, int(b[1][i] - lo[i]))) for i in range(3))
        Q = (X[ss[0]], Y[:, ss[1]], Z[:, :, ss[2]])
        d = np.min([cap(Q, pts[i], pts[i + 1], rr) for i in range(8)], 0) + n[ss] * 3
        solid[ss] |= d < 5.5; cave[ss] |= (d < 0) & (Q[1] > pts[0][1] - rr + 2.5)
    # 20 blocks of rock behind every wall and nothing past them, the arena is built faster
    solid &= (blur(cave, 20) > 1e-6) | (Y < 1) & (r < RW)
    m = solid & ~cave
    ids = g.pick(ROCK, ax, m.shape)
    # skin of the walls: resin on the ribs, sculk creeping in, glowing veins
    damp = fbm(*ax, 22, 2, 31)
    resin = np.where(rib > .72, g.id('packed_mud'), np.where(rib > .45, g.id('brown_terracotta'), g.id('black_terracotta')))
    ids = np.where(rib > .05, resin, ids)
    ids = np.where((damp > .33) & (rib < .05), g.id('sculk'), ids)
    ids = np.where((damp < -.42) & (rib < .05), g.id('mud'), ids)
    # floor skin
    fn = fbm(ax[0], np.array([0.]), ax[2], 13, 3, 41); cr = np.abs(fbm(ax[0], np.array([0.]), ax[2], 26, 3, 43))
    fs = np.where(fn > .3, g.id('sculk'), np.where(fn > .08, g.id('deepslate'), np.where(fn > -.2, g.id('tuff'), np.where(fn > -.4, g.id('packed_mud'), g.id('mud')))))
    fs = np.where(cr < .035, g.id('brown_terracotta'), np.where(cr < .06, g.id('packed_mud'), fs))
    top = (Y <= fl + .5) & (Y > fl - 1.5) & (r < RW)
    ids = np.where(top, np.broadcast_to(fs, ids.shape), ids)
    # Stark 2026-12-25: "bota espaço pra quebrar, embaixo, dos lados, camadas": three blocks in, the rock is laid in beds
    ids = np.where(blur(cave, 2) > 1e-6, ids, strata(g, ax))
    g.a[sl] = np.where(m, ids, 0).astype(np.uint16)
    under, ux = g.region((-EXT, -DEEP, -EXT), (EXT, -26, EXT)); UY = ux[1].astype(np.float32)[None, :, None]
    # a bowl of rock: the whole depth under the middle, less towards the walls; bedrock all along its bottom
    bottom = np.floor(-DEEP + np.clip((r[:, :1, :] - 50) / 46, 0, 1) ** 1.3 * 22 + np.clip((r[:, :1, :] - R - 4) / 30, 0, 1) * 16) + .5
    in_ = r[:, :1, :] < RW + 14
    g.a[under] = np.where((UY > bottom + .5) & in_, strata(g, ux), np.where((np.abs(UY - bottom) < .5) & in_, g.id('bedrock'), 0))
    inside_mask = cave.copy(); del n, ridge, damp, q, f
    H = lambda x, z: int(fl[int(x) + EXT, 0, int(z) + EXT]) if abs(x) < EXT and abs(z) < EXT else 0
    def ceil(x, z, y=8):
        for yy in range(int(y), 111):
            if g.get(x, yy, z):
                return yy
        return None
    # rims of resin round the mouths, light from the depth
    for pts, rr, a in T:
        c, d = pts[1], np.array(pts[1]) - np.array(pts[0]); d = d / np.linalg.norm(d)
        c = np.array(pts[0]) + d * 6
        def rim(X, Y, Z):
            u = (X - c[0]) * d[0] + (Y - c[1]) * d[1] + (Z - c[2]) * d[2]
            w = np.sqrt(np.maximum(0, (X - c[0]) ** 2 + (Y - c[1]) ** 2 + (Z - c[2]) ** 2 - u * u)); t = np.arctan2(Y - c[1], (X - c[0]) * d[2] - (Z - c[2]) * d[0])
            return np.hypot(np.maximum(0, np.abs(u + 1) - 6), w - rr - 1.2 - np.sin(t * 5) * .8) < 2.6 + np.sin(t * 7 + u * .4) * .7
        g.fill(c - rr - 10, c + rr + 10, rim, [('packed_mud', 3), ('brown_terracotta', 3), ('black_terracotta', 1.5)])
        e = pts[6]
        for k in range(7):
            t = pts[4 + k % 3]; x, z = t[0] + rng.normal(0, rr * .45), t[2] + rng.normal(0, rr * .45); y = t[1] - rr + 3
            q_ = rng.uniform(1.6, 2.6)
            g.fill((x - 4, y - 3, z - 4), (x + 4, y + 5, z + 4), lambda X, Y, Z: ((X - x) / q_) ** 2 + ((Y - y) / (q_ * 1.5)) ** 2 + ((Z - z) / q_) ** 2 < 1, EGG if k % 3 else ACID, 'air')
    # pillars of resin where floor and ceiling grew together
    for i, (deg, rr, w) in enumerate(((38, 70, 3.4), (74, 62, 2.8), (142, 78, 4), (218, 76, 3.8), (285, 64, 3), (322, 72, 3.6), (250, 88, 3), (105, 90, 3))):
        a = math.radians(deg); x, z = math.sin(a) * rr, math.cos(a) * rr; top_ = ceil(x, z, 30) or 80; mid = top_ * .48; ph = rng.uniform(0, 6)
        def col(X, Y, Z):
            t = (Y - mid) / mid; cx = x + np.sin(Y * .07 + ph) * 3; cz = z + np.cos(Y * .06 + ph) * 3
            b = np.arctan2(X - cx, Z - cz)
            return np.hypot(X - cx, Z - cz) < w * (1 + 1.9 * np.abs(t) ** 3.2) + np.sin(b * 5 + Y * .16) * .9
        def colm(X, Y, Z, ax):
            cx = x + np.sin(Y * .07 + ph) * 3; cz = z + np.cos(Y * .06 + ph) * 3; s_ = np.sin(np.arctan2(X - cx, Z - cz) * 5 + Y * .16)
            return np.where(s_ > .3, g.id('packed_mud'), np.where(s_ > -.5, g.id('brown_terracotta'), g.id('black_terracotta')))
        g.fill((x - 16, 0, z - 16), (x + 16, top_ + 3, z + 16), col, colm, 'air')
    # teeth of rock, hanging sacs
    for i in range(150):
        a = rng.uniform(0, TAU); rr = 108 * math.sqrt(rng.random()); x, z = math.sin(a) * rr, math.cos(a) * rr; y = ceil(x, z, 20)
        if not y or y < 26:
            continue
        L = rng.uniform(6, 24) * (1 if rng.random() < .8 else 1.6); w = 1.2 + L * .11
        g.fill((x - w - 1, y - L, z - w - 1), (x + w + 1, y + 4, z + w + 1), lambda X, Y, Z: np.hypot(X - x, Z - z) < w * np.clip((Y - y + L) / L, 0, 1.2) ** 1.4 + .25, ROCK if i % 3 else [('packed_mud', 2), ('brown_terracotta', 3)], 'air')
    def sac(x, y, z, r_, mat=EGG):
        """An egg in its skin: glowing heart, film of glass, held by strands."""
        g.fill((x - r_ - 2, y - r_ * 1.4 - 2, z - r_ - 2), (x + r_ + 2, y + r_ * 1.4 + 2, z + r_ + 2), lambda X, Y, Z: ((X - x) ** 2 + ((Y - y) / 1.35) ** 2 + (Z - z) ** 2) < r_ * r_, lambda X, Y, Z, ax: np.where(((X - x) ** 2 + ((Y - y) / 1.35) ** 2 + (Z - z) ** 2) < (r_ - 1.15) ** 2, g.id(mat), g.id('orange_stained_glass' if mat == EGG else 'lime_stained_glass')), 'air')
    for i in range(30):
        a = rng.uniform(0, TAU); rr = rng.uniform(34, 104); x, z = round(math.sin(a) * rr), round(math.cos(a) * rr); y = ceil(x, z, 20)
        if not y or y < 50:
            continue
        L = rng.integers(4, max(5, min(24, y - 44)))
        for k in range(rng.integers(2, 5)):
            X0, Z0 = x + rng.normal(0, 2.4), z + rng.normal(0, 2.4); r_ = rng.uniform(1.9, 3.3); yy = y - L - k * 2.2
            g.fill((X0 - 1, yy, Z0 - 1), (X0 + 1, (ceil(X0, Z0, yy + 3) or y) + 1, Z0 + 1), lambda X, Y, Z: (np.floor(X) == math.floor(X0)) & (np.floor(Z) == math.floor(Z0)), 'black_terracotta', 'air')
            sac(X0, yy, Z0, r_, EGG if i % 4 else ACID)
    for i in range(90):                                             # eggs glued to the walls
        a, e = rng.uniform(0, TAU), rng.uniform(.1, 1.0); d = (math.sin(a) * math.cos(e), math.sin(e), math.cos(a) * math.cos(e))
        for t in range(40, 150):
            p_ = (d[0] * t, 8 + d[1] * t, d[2] * t)
            if g.get(*[math.floor(c) for c in p_]):
                break
        for k in range(rng.integers(1, 5)):
            sac(p_[0] - d[0] + rng.normal(0, 1.7), p_[1] + rng.normal(0, 1.7), p_[2] - d[2] + rng.normal(0, 1.7), rng.uniform(1.3, 2.7), EGG if i % 5 else ACID)
    # fields of eggs on the ground
    def eggs(cx, cz, n_, spread, big=1.0, mat=EGG):
        for k in range(n_):
            x, z = cx + rng.normal(0, spread), cz + rng.normal(0, spread); r_ = rng.uniform(1.6, 3.2) * big; h = H(x, z)
            if math.hypot(x, z) > 108:
                continue
            g.fill((x - r_ - 3, h - 1, z - r_ - 3), (x + r_ + 3, h + 3, z + r_ + 3), lambda X, Y, Z: np.hypot(X - x, Z - z) < r_ + 2.2 - (Y - h) * .9, [('packed_mud', 2), ('brown_terracotta', 2), ('sculk', 1)], 'air')
            sac(x, h + r_ * 1.2 + .5, z, r_, mat)
    for deg, rr, n_, sp in ((48, 90, 9, 6), (100, 80, 8, 5), (128, 96, 8, 6), (228, 92, 9, 6), (300, 90, 10, 6), (336, 92, 7, 5), (14, 96, 6, 5)):
        a = math.radians(deg); eggs(math.sin(a) * rr, math.cos(a) * rr, n_, sp)
    # the nest and the queen
    NX, NZ = 0, -80
    g.fill((-54, 0, -120), (54, 16, -36), lambda X, Y, Z: Y < 9.5 * np.clip(1.45 - np.hypot((X - NX) / 50, (Z - NZ) / 38) * 1.45, 0, 1) ** .7 + np.sin(np.arctan2(X, Z - NZ) * 16) * .7, lambda X, Y, Z, ax: np.where(np.sin(np.arctan2(X, Z - NZ) * 22 + np.hypot(X, Z - NZ) * .25) > .25, g.id('packed_mud'), g.pick([('brown_terracotta', 3), ('black_terracotta', 1.4), ('mud', 1)], ax, S(X, Y, Z))))
    g.figure((2, 7, -76), 1.05, 1.05, queen(), 56, 42, below=4, shade=2)
    for sx in (-1, 1):
        for k in range(12):
            t = k / 11; x, z = sx * (30 + 14 * math.sin(t * 3)), -108 + t * 60; r_ = 2 + 1.5 * rng.random()
            y = g.top(x, z, 18, 0) or 0
            sac(x, y + r_ * 1.2, z, r_, EGG if k % 4 else ACID)
    # the egg Beru came out of: the biggest one, torn open and empty
    ex, ez = -70, 4; eh = H(ex, ez)
    g.fill((ex - 16, eh - 1, ez - 16), (ex + 16, eh + 5, ez + 16), lambda X, Y, Z: np.hypot(X - ex, Z - ez) < 14.5 - (Y - eh) * 2.2 + np.sin(np.arctan2(X - ex, Z - ez) * 9) * 1.2, [('packed_mud', 3), ('brown_terracotta', 2), ('black_terracotta', 1)])
    def shell(X, Y, Z):
        q = np.sqrt(((X - ex) / 9) ** 2 + ((Y - eh - 13) / 14) ** 2 + ((Z - ez) / 9) ** 2); a = np.arctan2(Z - ez, X - ex)
        return (q < 1) & (q > .84) & (Y < eh + 19 + np.sin(a * 5) * 3.4 - 9 * np.maximum(0, np.cos(a - .5)) ** 2 * 1.3)
    g.fill((ex - 11, eh, ez - 11), (ex + 11, eh + 30, ez + 11), shell, lambda X, Y, Z, ax: np.where(np.abs(np.sin(np.arctan2(Z - ez, X - ex) * 6 + Y * .12)) < .3, g.id('purple_terracotta'), g.pick([('bone_block[axis=y]', 3), ('white_terracotta', 3), ('pink_terracotta', .8)], ax, S(X, Y, Z))))
    g.fill((ex - 8, eh, ez - 8), (ex + 8, eh + 9, ez + 8), lambda X, Y, Z: (((X - ex) / 7.4) ** 2 + ((Y - eh - 13) / 12) ** 2 + ((Z - ez) / 7.4) ** 2 < 1) & (Y < eh + 7), ACID, 'air')
    # ants: guards still standing in the mouths, dead ones where the hunters passed
    for x, z, yaw, s_, dead in ((58, -30, -2.0, 1.15, 0), (-52, -40, 2.2, 1.15, 0), (74, 22, -1.7, 1.3, 0), (-60, 52, 2.4, 1.0, 1), (44, 58, .7, 1.05, 1), (62, -58, 1.0, .9, 1), (-34, 78, -.6, 1.1, 1), (-88, -26, 1.4, 1.2, 0), (14, 86, 2.8, 1.0, 1)):
        g.figure((x, H(x, z) + (.6 if not dead else 1), z), yaw, s_, ant(bool(dead)), 19, 18, below=2, shade=1)
    # spikes of chitin and pools of acid for cover and light
    for deg, rr, r_ in ((66, 76, 7), (180 + 58, 56, 6), (310, 84, 8), (150, 58, 6), (30, 62, 5)):
        a = math.radians(deg); x, z = math.sin(a) * rr, math.cos(a) * rr; h = H(x, z)
        g.fill((x - r_ - 4, h - 2, z - r_ - 4), (x + r_ + 4, h + 2, z + r_ + 4), lambda X, Y, Z: np.abs(np.hypot(X - x, Z - z) - r_ - 1.2 - np.sin(np.arctan2(X - x, Z - z) * 3) * 1.3) < 1.7, [('packed_mud', 2), ('brown_terracotta', 2)])
        g.fill((x - r_ - 4, h - 1, z - r_ - 4), (x + r_ + 4, h + 8, z + r_ + 4), lambda X, Y, Z: np.hypot(X - x, Z - z) < r_ - .3 + np.sin(np.arctan2(X - x, Z - z) * 3) * 1.3, lambda X, Y, Z, ax: np.where(Y < h, g.id(ACID), np.where(Y < h + 1, g.id('lime_stained_glass'), 0)))
    for i in range(46):
        a = rng.uniform(0, TAU); rr = rng.uniform(46, 104); x, z = math.sin(a) * rr, math.cos(a) * rr
        if abs(x) < 50 and z < -40:
            continue
        L = rng.uniform(5, 17); h = H(x, z); t = (rng.normal(0, .25), rng.normal(0, .25))
        g.fill((x - 9, h - 1, z - 9), (x + 9, h + L, z + 9), lambda X, Y, Z: np.hypot(X - x - (Y - h) * t[0], Z - z - (Y - h) * t[1]) < (1.1 + L * .13) * np.clip(1 - (Y - h) / L, 0, 1) ** .8 + .2, ROCK if i % 3 else [('packed_mud', 2), ('brown_terracotta', 3)], 'air')
    v = g.to_vox()
    def inside(x, y, z):
        i = [np.clip(np.floor(q_).astype(int) - o, 0, s_ - 1) for q_, o, s_ in zip((x, y, z), lo, inside_mask.shape)]
        return inside_mask[tuple(i)]
    meta = dict(universo='solo', personagem='Sung Jinwoo', lugar='Ilha Jeju', nome='A Caverna do Beru', raioFixo=True, aberto=True,
                R=R, altura=84, ceu=['#0a1218', '#152a33'], neblina=[34, 250], skyLight=0, clara=True, luzAlvo=(6, 9), luzFora=24, luz=[.88, .96, 1], fundo=True,
                jogador=[0, 1, 30], desafiante=[0, 1, -22], tints={})
    return v, meta, inside
