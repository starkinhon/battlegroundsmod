"""Terra Sagrada de Karin: the forest clearing with Bora's tents, the carved pillar, Karin's round house on it, and Kami's palace over
the clouds. Everything at a player's scale: the house is 31 blocks wide, the palace's disc 81 (it was 110)."""
import math
import numpy as np
from ruido import Terra, onda, suave, h32, junta, S
from grid import Grid
from arena_esferas import ball
from paozu import copa, pinheiro
from kame import palma
from furni import stairs, slab, sofa, rug, hang, bed, door, pot, bookshelf_wall, wardrobe
from moveis import chair, table
FO, FC = S + 'folhas_da_folha_cheia', S + 'folhas_da_folha_clara_cheia'
HT, CEU, LONGE = 112, 190, -84                                                    # the pillar's height; the palace's floor (blocks over the ground) and how far north it hangs: right over the tower it would put the house in the dark
CR, BR, OU, WH = 'smooth_sandstone', 'cut_sandstone', 'yellow_concrete', 'white_concrete'
LU, LP = 'lantern[hanging=false,waterlogged=false]', 'lantern[hanging=true,waterlogged=false]'
ang = lambda X, Z: np.arctan2(Z - .5, X - .5) / (2 * math.pi) + .5
raio = lambda X, Z: np.hypot(X - .5, Z - .5)

def torre():
    """The pillar and the house. y 0 = the ground's first air."""
    g = Grid((-19, -4, -19), (19, HT + 38, 19), 7); T = HT
    def fuste(X, Y, Z):
        k = np.floor(Y) % 10; return raio(X, Z) < np.where(k == 0, 3.35, np.where((k == 1) | (k == 9), 3.0, 2.72))
    g.fill((-4, 0, -4), (4, T + 2, 4), fuste, lambda X, Y, Z, ax: np.where(np.floor(Y) % 10 == 0, g.id('chiseled_sandstone'), np.where((np.floor(Y) % 10 == 1) | (np.floor(Y) % 10 == 9), g.id(CR), np.where(((ang(X, Z) * 6 + np.floor(Y) * .09) % 1) < .3, g.id('white_terracotta'), g.id(BR)))))
    g.fill((-9, -3, -9), (9, 7, 9), lambda X, Y, Z: raio(X, Z) < np.interp(Y, [-3, 0, 1, 2, 3, 5, 7], [8.4, 8.4, 7.4, 6.2, 4.6, 3.8, 3]), [(CR, 4), (BR, 2)])
    F = T + 10; f = lambda Y: 4.4 + 11 * np.sqrt(np.clip(1 - ((F + .5 - Y) / 10.2) ** 2, 0, 1))                      # the bowl under the balcony
    g.fill((-17, T, -17), (17, F, 17), lambda X, Y, Z: raio(X, Z) < f(Y), lambda X, Y, Z, ax: np.where(np.floor(Y) == F - 1, g.id('white_terracotta'), np.where(np.floor(Y) == T + 5, g.id('white_terracotta'), g.id(CR))))
    g.fill((-17, T + 3, -17), (17, F - 1, 17), lambda X, Y, Z: raio(X, Z) < f(Y) - 1.6, 'air')
    for y0, y1, n, w in ((F - 4, F - 3, 10, .52), (T + 3, T + 3, 6, .45)): g.fill((-17, y0, -17), (17, y1, 17), lambda X, Y, Z: (raio(X, Z) > f(Y) - 1.7) & (raio(X, Z) < f(Y)) & (np.abs((ang(X, Z) * n) % 1 - .5) < w / 2), 'brown_stained_glass', 'solid')
    g.fill((-17, F, -17), (17, F, 17), lambda X, Y, Z: raio(X, Z) < 15.3, CR); g.fill((-17, F, -17), (17, F, 17), lambda X, Y, Z: raio(X, Z) < 13.6, 'birch_planks'); g.fill((-17, F, -17), (17, F, 17), lambda X, Y, Z: raio(X, Z) < 3.4, 'chiseled_sandstone')
    g.fill((-17, F + 1, -17), (17, F + 1, 17), lambda X, Y, Z: (raio(X, Z) < 15.3) & (raio(X, Z) > 14.2), 'birch_fence')
    for k in range(10):
        a = k * math.pi / 5 + .16; x, z = round(math.cos(a) * 12.6), round(math.sin(a) * 12.6); g.box(x, F + 1, z, x, F + 6, z, 'quartz_pillar'); g.set(x, F + 1, z, 'smooth_quartz'); g.set(x, F + 6, z, 'smooth_quartz')
    q = lambda X, Y, Z: (raio(X, Z) / 16.4) ** 2 + ((Y - F - 7) / 9.6) ** 2                                           # the dome: brim, zigzag band, ribs
    zig = lambda X, Y, Z: np.abs(((ang(X, Z) * 28) % 1) - .5) * 2 < (np.floor(Y) - F - 8) / 3.
    g.fill((-17, F + 7, -17), (17, F + 17, 17), lambda X, Y, Z: q(X, Y, Z) < 1, lambda X, Y, Z, ax: np.where(np.floor(Y) == F + 7, g.id('white_terracotta'), np.where(np.floor(Y) == F + 12, g.id('chiseled_sandstone'), np.where(np.floor(Y) < F + 12, np.where(zig(X, Y, Z), g.id('pink_terracotta'), g.id(CR)), np.where((ang(X, Z) * 12) % 1 < .16, g.id('white_terracotta'), g.id(CR))))))
    g.fill((-17, F + 7, -17), (17, F + 17, 17), lambda X, Y, Z: (raio(X, Z) / 14.4) ** 2 + ((Y - F - 7) / 7.8) ** 2 < 1, 'air')
    g.fill((-4, F + 15, -4), (4, F + 18, 4), lambda X, Y, Z: raio(X, Z) < np.interp(Y, [F + 15, F + 17, F + 19], [4, 3, 1.6]), CR)
    g.fill((-4, F + 18, -4), (4, F + 24, 4), lambda X, Y, Z: raio(X, Z) ** 2 + ((Y - F - 20.6) * 1.15) ** 2 < 8, OU); g.fill((-4, F + 20, -4), (4, F + 20, 4), lambda X, Y, Z: raio(X, Z) < 3.5, 'gold_block'); g.box(0, F + 23, 0, 0, F + 24, 0, OU); g.box(0, F + 25, 0, 0, F + 26, 0, 'end_rod[facing=up]')
    g.box(0, 1, 0, 0, F, 0, 'air'); v = g.to_vox(); B = v.box
    for y in range(0, F + 1): v.set(0, y, 0, 'ladder[facing=south,waterlogged=false]'); v.set(0, y, -1, BR) if y < T + 3 else v.set(0, y, -1, 'stripped_birch_log[axis=y]')
    B(0, 0, 1, 0, 1, 8, 'air'); [v.set(0, y, 1, 'air') for y in range(T + 3, T + 5)]; [v.set(0, -1, z, CR) for z in range(1, 9)]
    for q in range(8, T - 2, 8): [v.set(a, q, b, 'light[level=13,waterlogged=false]') for a, b in ((5, 0), (-5, 0), (0, 5), (0, -5))]                     # the pillar shows its carving under the house's shadow
    # the room in the bowl: senzu jars, Karin's bed, the kitchen; the ladder goes on up
    y = T + 3; r = 7
    for x in range(-14, 15):
        for z in range(-14, 15):
            d = math.hypot(x, z)
            if v.get(x, y, z) == 'minecraft:air' and v.get(x, y - 1, z) and (x or z): v.set(x, y - 1, z, 'birch_planks')
    y = T + 3
    for k in range(7):
        a = 2.3 + k * .3; x, z = round(math.cos(a) * r), round(math.sin(a) * r)
        if v.get(x, y, z) == 'minecraft:air': v.set(x, y, z, 'barrel[facing=up,open=false]' if k % 2 else S + 'mesa_de_carvalho[east=false,north=false,south=false,west=false]'); v.set(x, y + 1, z, 'potted_fern' if k % 2 else LU)
    bed(v, 6, y, 2, 'east', 'white'); v.set(6, y, 3, 'barrel[facing=up,open=false]'); v.set(6, y + 1, 3, LU); v.set(6, y, -2, 'chest[facing=west,type=single,waterlogged=false]'); rug(v, 2, 1, 4, 4, y, 'orange', 'brown')
    bookshelf_wall(v, 1, -7, 3, -7, y, y + 1); [v.set(x, y, 6, m) for x, m in ((-2, 'water_cauldron[level=3]'), (-3, 'smoker[facing=north,lit=false]'))]
    hang(v, 4, F - 3, 0, 1); hang(v, -4, F - 3, 2, 1)
    # the hall: the sacred water on its stand, cushions, the staff in the middle of the dome
    y = F + 1
    for x in range(-1, 2):
        for z in range(-8, -5): v.set(x, y, z, 'chiseled_sandstone')
    v.set(0, y + 1, -7, 'water_cauldron[level=3]'); [v.set(x, y + 1, -7, 'candle[candles=3,lit=true,waterlogged=false]') for x in (-1, 1)]; rug(v, -2, -4, 2, -2, y, 'red', 'orange')
    table(v, 5, 2, 6, 3, y); [chair(v, x, y, z, w) for x, z, w in ((5, 4, 'north'), (6, 1, 'south'))]; v.set(5, y + 1, 2, 'potted_bamboo'); [pot(v, x, y, z, 'azalea_bush') for x, z in ((-9, 5), (9, -5), (-9, -5))]
    for x, z in ((-7, 4), (-6, 6), (-4, 7)): v.set(x, y, z, 'red_carpet')
    B(-1, y, 1, 1, y, 1, 'birch_fence'); [v.set(x, y, 0, 'birch_fence') for x in (-1, 1)]; v.b.pop((0, y, 1), None)
    for x, z in ((6, 0), (-6, 0), (0, 7), (0, -9)): hang(v, x, F + 10, z, 1)
    return v

PER = ([0, 3, 8, 14, 20, 26, 31, 35, 38], [40.6, 40.2, 38, 33.6, 27, 19, 11.4, 4.4, 1.6])

def disco(g):
    """The bowl of the palace, band by band as in the anime."""
    d = lambda Y: -Y; rr = lambda Y: np.interp(d(Y), *PER); R = 40.6
    def cor(X, Y, Z, ax):
        p = np.floor(-Y); a = ang(X, Z); c = np.full(np.broadcast_shapes(X.shape, Y.shape, Z.shape), g.id(CR), np.uint16)
        def f(m, b): c[np.broadcast_to(m, c.shape)] = g.id(b)
        tri = np.abs(((a * 40) % 1) - .5) * 2; f(p <= 0, WH); f((p >= 1) & (p <= 6), 'white_terracotta'); f((p >= 1) & (p <= 6) & (tri < (p - .2) / 6.2), 'red_concrete'); f((p >= 4) & (p <= 5) & (tri < (p - 3.2) / 6.2), 'orange_concrete'); f(p == 7, 'red_terracotta')
        f((p >= 10) & (p <= 11) & (np.abs(((a * 22) % 1) - .5) < .27), 'black_concrete'); f((p == 9) & (np.abs(((a * 22) % 1) - .5) < .34), 'white_terracotta'); f((p >= 14) & (p <= 16), 'red_concrete'); f((p == 18) & (((a * 60) % 1) < .3), 'gold_block'); f((p >= 20) & (p <= 25), 'green_concrete'); f((p >= 20) & (p <= 25) & (((a * 48) % 1) < .22), 'green_terracotta'); f((p == 28) | (p == 29), 'red_concrete'); f(p >= 31, 'green_concrete'); f(p >= 35, OU); return c
    g.fill((-42, -39, -42), (42, -1, 42), lambda X, Y, Z: (raio(X, Z) < rr(Y)) & ((raio(X, Z) > rr(Y - 1.2) - 2.6) | (Y > -2)), cor)
    lj = lambda X, Z: (np.floor(X + 200) % 6 == 0) | (np.floor(Z + 200) % 6 == 0); g.fill((-41, -1, -41), (41, -1, 41), lambda X, Y, Z: raio(X, Z) < R - 1.2, lambda X, Y, Z, ax: np.where(lj(X, Z), g.id('polished_diorite'), np.where((np.floor((X + 200) / 6) + np.floor((Z + 200) / 6)) % 2 == 0, g.id('smooth_quartz'), g.id(WH))))
    g.fill((-41, 0, -41), (41, 0, 41), lambda X, Y, Z: (raio(X, Z) < R) & (raio(X, Z) > R - 1.2) & ~((np.abs(X - .5) < 2) & (Z > 0)), 'smooth_quartz_slab[type=bottom,waterlogged=false]')

def cupula(g, x, z, y, r, h, porta=None):
    """A round white hall with arched windows, a gold band and a yellow dome: x, z its middle, r its radius, h its wall."""
    q = lambda X, Z: np.hypot(X - x - .5, Z - z - .5); a = lambda X, Z: np.arctan2(Z - z - .5, X - x - .5) / (2 * math.pi) + .5; n = max(6, int(r * 1.2)) // 2 * 2; lo, hi = (x - r - 2, y, z - r - 2), (x + r + 2, y + h + r * 2, z + r + 2)
    g.fill((lo[0], y, lo[2]), (hi[0], y + h, hi[2]), lambda X, Y, Z: q(X, Z) < r, WH); g.fill((lo[0], y, lo[2]), (hi[0], y + h, hi[2]), lambda X, Y, Z: q(X, Z) < r - 1.3, 'air'); g.fill((lo[0], y, lo[2]), (hi[0], y, hi[2]), lambda X, Y, Z: (q(X, Z) < r + .4) & (q(X, Z) > r - 1.3), 'pink_concrete')
    g.fill((lo[0], y + 2, lo[2]), (hi[0], y + 4, hi[2]), lambda X, Y, Z: (q(X, Z) < r) & (q(X, Z) > r - 1.4) & (np.abs(((a(X, Z) * n) % 1) - .5) < np.where(Y > y + 4, .13, .24)), 'light_blue_stained_glass', 'solid')
    g.fill((lo[0], y + h - 1, lo[2]), (hi[0], y + h - 1, hi[2]), lambda X, Y, Z: (q(X, Z) < r + .8) & (q(X, Z) > r - 1.3), OU); g.fill((lo[0], y + h, lo[2]), (hi[0], y + h, hi[2]), lambda X, Y, Z: (q(X, Z) < r + 1.2) & (q(X, Z) > r - 2), WH)
    c = lambda X, Y, Z, k=0.: np.sqrt(q(X, Z) ** 2 + ((Y - y - h - .5) * 1.0) ** 2) < r - .6 - k
    g.fill((lo[0], y + h + 1, lo[2]), hi, c, lambda X, Y, Z, ax: np.where((a(X, Z) * n) % 1 < .2, g.id('yellow_terracotta'), g.id(OU))); g.fill((lo[0], y + h, lo[2]), hi, lambda X, Y, Z: c(X, Y, Z, 1.3), 'air')
    t = y + h + int(r) + 1; g.box(x, t - 1, z, x, t, z, 'gold_block'); g.box(x, t + 1, z, x, t + 1, z, WH); g.set(x, t + 2, z, 'end_rod[facing=up]')

def palacio():
    g = Grid((-43, -40, -43), (43, 34, 43), 11); disco(g)
    # the palace, on two steps: the great dome over the hall, a smaller one stacked on it, two round halls at its sides, pink galleries between
    for i, w in ((0, 24), (1, 23)): g.fill((-26, i, -34), (26, i, -8), lambda X, Y, Z: ((np.abs(X - .5) / w) ** 4 + (np.abs(Z + 21) / (11.4 - i)) ** 4) < 1, 'smooth_quartz' if i == 0 else WH)
    y = 2
    for s in (-1, 1): g.box(s * 8, y, -23, s * 14, y + 5, -18, WH) ; g.box(s * 8, y, -22, s * 14, y + 3, -19, 'air'); g.box(s * 8, y + 5, -24, s * 14, y + 5, -17, 'pink_concrete'); g.box(s * 8, y + 6, -23, s * 14, y + 6, -18, 'pink_terracotta')
    cupula(g, 0, -21, y, 9.4, 9); cupula(g, -17, -21, y, 5.8, 6); cupula(g, 17, -21, y, 5.8, 6)
    g.fill((-4, 21, -25), (4, 25, -17), lambda X, Y, Z: (np.hypot(X - .5, Z + 20.5) < 3.8), WH); g.fill((-4, 22, -25), (4, 23, -17), lambda X, Y, Z: (np.hypot(X - .5, Z + 20.5) < 3.8) & (np.floor(X + Z) % 2 == 0), 'light_blue_stained_glass'); g.fill((-5, 26, -26), (5, 31, -16), lambda X, Y, Z: np.hypot(X - .5, Z + 20.5) ** 2 + (Y - 25.6) ** 2 < 17, OU); g.box(0, 30, -21, 0, 31, -21, 'gold_block'); g.set(0, 32, -21, 'end_rod[facing=up]')
    for w, m in ((3.6, OU), (2.6, 'pink_concrete')): g.fill((-5, y, -13), (5, y + 6, -10), lambda X, Y, Z: np.where(Y - y > 3, np.hypot(X - .5, Y - y - 3), np.abs(X - .5)) < w, m)
    g.fill((-3, y, -16), (3, y + 5, -10), lambda X, Y, Z: np.where(Y - y > 2.6, np.hypot(X - .5, Y - y - 2.6), np.abs(X - .5)) < 1.7, 'air')
    for s in (-1, 1): g.box(s * 7, y, -22, s * 12, y + 2, -19, 'air'); g.box(s * 11, y, -22, s * 14, y + 2, -19, 'air')
    for i in range(2): g.box(-3, 1 - i, -10 + i, 4, 1 - i, -10 + i, 'smooth_quartz_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]'); g.box(-3, 0, -10, 4, 0, -10, 'smooth_quartz')
    def canteiro(x, z, a, n):
        c, s = math.cos(a), math.sin(a); L = n * 1.7 + 1.2; g.fill((x - L - 2, 0, z - L - 2), (x + L + 2, 0, z + L + 2), lambda X, Y, Z: (np.abs((X - x) * c + (Z - z) * s) < L) & (np.abs(-(X - x) * s + (Z - z) * c) < 1.9), 'smooth_quartz'); g.fill((x - L - 2, 0, z - L - 2), (x + L + 2, 0, z + L + 2), lambda X, Y, Z: (np.abs((X - x) * c + (Z - z) * s) < L - .9) & (np.abs(-(X - x) * s + (Z - z) * c) < 1.1), 'grass_block')
        for i in range(n):
            t = (i - (n - 1) / 2) * 3.4; px, pz = math.floor(x + c * t), math.floor(z + s * t); g.box(px, 1, pz, px, 2, pz, 'spruce_log[axis=y]'); H = 9 + (i % 2); g.fill((px - 2, 2, pz - 2), (px + 2, H + 3, pz + 2), lambda X, Y, Z: np.hypot(X - px - .5, Z - pz - .5) < 1.75 * np.sin(np.clip((Y - 1.5) / (H + 1), 0, 1) * math.pi) ** .7, lambda X, Y, Z, ax: np.where(X > px + .9, g.id(FC), g.id(FO)), 'air')
    for a in (.35, .95, 2.2, 2.8, 3.75, 5.67): x, z = math.cos(a) * 35.5, math.sin(a) * 35.5; canteiro(x, z, a + math.pi / 2, 4)
    for s in (-1, 1):                                                                                             # the palms down the middle and the saucer lamps
        x = s * 9; g.box(x - 1, 0, 0, x + 1, 0, 20, 'smooth_quartz'); g.box(x, 0, 1, x, 0, 19, 'grass_block')
        for z in (3, 10, 17): g.box(x, 1, z, x, 6, z, S + 'tronco_de_coqueiro'); [g.set(x + i, 7 - (max(abs(i), abs(k)) > 2) + (i == 0 and k == 0), z + k, S + 'folha_de_coqueiro[persistent=true]') for i in range(-3, 4) for k in range(-3, 4) if i == 0 or k == 0 or abs(i) == abs(k) and abs(i) < 3]
    for x, z in ((-20, -4), (20, -4), (-20, 14), (20, 14), (-8, 27), (8, 27)): g.box(x, 0, z, x, 5, z, 'quartz_pillar'); g.fill((x - 2, 6, z - 2), (x + 2, 7, z + 2), lambda X, Y, Z: np.hypot(X - x - .5, Z - z - .5) < np.where(Y < 7, 2.3, 1.5), lambda X, Y, Z, ax: np.where(Y < 7, g.id(WH), g.id('pearlescent_froglight[axis=y]')))
    v = g.to_vox(); B = v.box
    # inside: Kami's hall and the door of the time chamber, Popo's kitchen west, Dende's room east
    rug(v, -1, -28, 2, -14, y, 'red', 'orange'); B(-2, y, -29, 3, y, -27, 'smooth_quartz'); B(-1, y + 1, -29, 2, y + 4, -29, 'gold_block'); B(0, y + 1, -29, 1, y + 3, -29, 'black_concrete'); door(v, 0, y + 1, -28, 'south', 'warped_door'); door(v, 1, y + 1, -28, 'south', 'warped_door', 'right')
    for s in (-1, 1): pot(v, s * 5, y, -27, 'azalea_bush'); pot(v, s * 5, y, -15, 'azalea_bush'); v.set(s * 4, y, -25, 'quartz_pillar[axis=y]'); v.set(s * 4, y + 1, -25, LU); v.set(s * 4, y, -17, 'quartz_pillar[axis=y]'); v.set(s * 4, y + 1, -17, LU)
    hang(v, 0, y + 11, -21, 1)
    for z, m in ((-23, 'barrel[facing=east,open=false]'), (-22, 'smoker[facing=east,lit=false]'), (-21, 'smooth_quartz'), (-20, 'water_cauldron[level=3]'), (-19, 'barrel[facing=east,open=false]')): v.set(-21, y, z, m)
    v.set(-21, y + 1, -21, 'cake[bites=0]'); table(v, -18, -21, -17, -20, y); chair(v, -18, y, -22, 'south'); chair(v, -17, y, -19, 'north'); v.set(-17, y + 1, -21, 'potted_red_tulip'); hang(v, -17, y + 7, -21, 1)
    bed(v, 20, y, -21, 'east', 'white'); v.set(20, y, -20, 'barrel[facing=up,open=false]'); v.set(20, y + 1, -20, LU); v.set(18, y, -24, 'chest[facing=south,type=single,waterlogged=false]'); bookshelf_wall(v, 15, -25, 16, -25, y, y + 1); rug(v, 15, -22, 18, -19, y, 'light_blue', 'white'); hang(v, 17, y + 7, -21, 1)
    return v

def tenda(v, x, y, z, c):
    """One of Bora's tents."""
    for q in range(0, 7):
        r = 3.5 - q * .52
        for a in range(-4, 5):
            for b in range(-4, 5):
                d = math.hypot(a, b)
                if d < r + .3: v.set(x + a, y + q, z + b, 'air' if d < r - .75 and q < 5 else c if q % 3 == 1 else 'white_wool')
    v.set(x, y, z + 3, 'air'); v.set(x, y + 1, z + 3, 'air'); v.set(x, y + 1, z + 2, 'air'); v.set(x, y, z + 2, 'air'); v.set(x, y + 7, z, 'oak_fence'); v.set(x - 1, y + 7, z, 'oak_fence'); v.set(x + 1, y + 7, z, 'oak_fence'); v.set(x, y, z - 1, 'white_carpet'); v.set(x, y, z, 'red_carpet')

def terra(raio_=150):
    L = Terra(raio_, 60, 22, 66); g = L.g; X, Z = L.X, L.Z; n1, n2, n3 = onda(X, Z, 150, 2, 601), onda(X, Z, 38, 3, 602), onda(X, Z, 9, 2, 603); r = np.hypot(X, Z) + n2 * 6; w = np.abs(onda(X + n2 * 12, Z, 190, 2, 604) - .12)
    h = 6 + n1 * 9 + n2 * 2.2; h = np.minimum(h, 1 + (h - 1) * suave(.02, .09, w) - 5 * (1 - suave(.01, .03, w))); h = np.floor(6 + (h - 6) * suave(30, 58, r)); trilha = (np.abs(X - 5 * np.sin(Z * .05)) < 1.8 + n3) & (Z > 7) & (Z < 120); clar = r < 9 + n3 * 3
    topo = L.ids('grass_block', (clar | trilha, 'dirt_path'), (clar & (n3 > .2), 'coarse_dirt'), (h < 0, 'sand')); L.poe(h, topo, [('dirt', 3), ('stone', 20)]); e = (topo == g.id('grass_block')) & (h > 0); L.planta(e & (r > 9), .16, 'short_grass', 51); L.planta(e & (n2 > .1) & (r > 9), .05, 'fern', 52); L.planta(e & (r < 40) & (r > 9), .06, 'oxeye_daisy', 53); L.planta(e & (n3 > .2) & (r > 9), .04, 'poppy', 54)
    N = raio_ // 7
    for i in range(-N, N + 1):
        for k in range(-N, N + 1):
            a, b, c = (float(h32(i, k, s)) for s in (81, 82, 83)); x, z = round(i * 7 + a * 5), round(k * 7 + b * 5); u, o = x + raio_, z + raio_
            if max(abs(x), abs(z)) > raio_ - 7 or not e[u, o] or r[u, o] < 38 + 8 * a: continue
            if c < .62: copa(L, x, z, 7 + int(a * 7), 3.4 + 1.8 * b)
            elif c < .74: pinheiro(L, x, z, 14 + int(a * 9), 63)
            elif c < .84: ball(g, (x, h[u, o] + 1, z), 1.3 + b * 1.2, FC, 1.2)
    v = g.to_vox(); y = 7
    for x in range(-40, 41, 10):                                                                                   # unseen lights: the ground under the disc is no cave
        for z in range(-40, 41, 10): px, pz = x, LONGE + z; v.b.setdefault((px, L.em(px, pz) + 20, pz), 'minecraft:light[level=15,waterlogged=false]') if math.hypot(x, z) < 42 and abs(pz) <= raio_ else None
    junta(v, torre(), 0, y, 0); junta(v, palacio(), 0, y + CEU, LONGE)
    for x, z, c in ((-20, 12, 'orange_wool'), (-14, 21, 'red_wool'), (19, 15, 'brown_wool')): tenda(v, x, y, z, c)
    v.set(-13, y, 13, 'campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]'); [v.set(-13 + a, y, 13 + b, 'oak_log[axis=%s]' % s) for a, b, s in ((-2, 0, 'z'), (2, 0, 'z'), (0, 2, 'x'))]
    for q in range(6): v.set(14, y + q, 24, ('stripped_spruce_log[axis=y]', 'red_terracotta', 'stripped_spruce_log[axis=y]', 'yellow_terracotta', 'stripped_spruce_log[axis=y]', 'cyan_terracotta')[q])
    [v.set(14 + i, y + 5, 24, 'spruce_planks') for i in (-2, -1, 1, 2)]
    return v, dict(tints=dict(grass=(132, 208, 84), foliage=(78, 164, 62), water=(74, 184, 226)))
