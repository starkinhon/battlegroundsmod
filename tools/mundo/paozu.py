"""Mount Paozu: needles of rock with green heads over a valley with its river, and Goku's home in the clearing: the white capsule dome with
the blue window band, the round tower with the gold cap, the wooden wing, and Grandpa Gohan's little house with the blue curved roof."""
import math
import numpy as np
from ruido import Terra, onda, suave, h32, S
from arena_esferas import ball
from furni import stairs, slab, sofa, chair, table, rug, hang, bed, door, pot, tv, bookshelf_wall, wardrobe
WH, AZ, FO, FC = 'white_concrete', 'light_blue_stained_glass', S + 'folhas_da_folha_cheia', S + 'folhas_da_folha_clara_cheia'
CEL = 58

def chao(X, Z):
    """Valley, river and the needles (each cell of CEL has one): all of it a height, so the generator can give the same."""
    n1, n2, n3 = onda(X, Z, 110, 3, 401), onda(X, Z, 34, 3, 402), onda(X, Z, 8, 2, 403); h = 6 + n1 * 5 + n2 * 3; w = np.abs(onda(X + n2 * 10, Z, 170, 2, 404)); rio = 1 - suave(.03, .085, w); h = np.minimum(h, 2 + (h - 2) * suave(.05, .11, w) - 5 * rio); agulha = np.zeros(h.shape)
    i0, k0 = np.floor(X / CEL).astype(int), np.floor(Z / CEL).astype(int)
    for a in (-1, 0, 1):
        for b in (-1, 0, 1):
            i, k = i0 + a, k0 + b; c = h32(i, k, 13); x, z = (i + .5) * CEL + (h32(i, k, 11) - .5) * 34, (k + .5) * CEL + (h32(i, k, 12) - .5) * 34; c = np.where(np.hypot(x, z) < 86, 0, c); s = 10 + 10 * h32(i, k, 14); H = 26 + 62 * c * c + s; d = np.hypot((X - x) * (.85 + .3 * h32(i, k, 15)), Z - z) + n3 * 1.6 + n2 * 2.4
            u = np.clip(1 - (d / s) ** 5, 0, 1) ** .42; saia = np.clip(1 - (d - s) / 11, 0, 1) ** 2 * 9; m = np.where(c > .16, np.where(d < s, H * u, 0) + np.where(d < s, 0, saia), 0); agulha = np.maximum(agulha, m)
    return h, agulha, n1, n2, n3, w

def pinheiro(L, x, z, H, s, y0=None):
    """A crooked mountain pine: flat pads of needles on a bent trunk."""
    g = L.g; y0 = L.em(x, z) if y0 is None else y0; a = float(h32(x, z, s)) * 6.28; px, pz = x + .5, z + .5
    for y in range(1, H + 1):
        t = y / H; qx, qz = px + math.cos(a) * math.sin(t * 2.6) * H * .16, pz + math.sin(a) * math.sin(t * 2.6) * H * .16; r = .9 if H > 14 and t < .5 else .6; g.fill((qx - 1, y0 + y, qz - 1), (qx + 1, y0 + y, qz + 1), lambda X, Y, Z: (np.abs(X - qx) < r) & (np.abs(Z - qz) < r), 'spruce_log[axis=y]')
        if t > .45 and y % max(2, H // 6) == 0:
            b = a + y * 2.1; e = (1.25 - t) * H * .34 + 1.4; ball(g, (qx + math.cos(b) * e * .5, y0 + y + .5, qz + math.sin(b) * e * .5), e, FO, 2.4)
    ball(g, (qx, y0 + H + 1, qz), H * .13 + 1.3, FC, 1.7)

def copa(L, x, z, H, q):
    g = L.g; y0 = L.em(x, z); g.box(x, y0 + 1, z, x + (H > 9), y0 + H, z + (H > 9), 'oak_log[axis=y]')
    for k in range(5): a = k * 1.257 + x; ball(g, (x + math.cos(a) * q * .55, y0 + H + (k % 2) * q * .35, z + math.sin(a) * q * .55), q * .72, FO, 1.15)
    ball(g, (x + .5, y0 + H + q * .55, z + .5), q * .75, FC, 1.2)

def casa(g, y):
    """Outside. y = first air over the ground; the dome is round 0, 0, its door to the south."""
    R, Hh = 19, 15.5; d = lambda X, Y, Z: np.sqrt((X - .5) ** 2 + (Z - .5) ** 2 + ((Y - y) * R / Hh) ** 2); lo, hi = (-R - 3, y, -R - 3), (R + 4, y + 17, R + 4)
    g.fill((-R - 1, y - 1, -R - 1), (R + 2, y - 1, R + 2), lambda X, Y, Z: np.hypot(X - .5, Z - .5) < R + .4, 'birch_planks', None)
    g.fill(lo, hi, lambda X, Y, Z: d(X, Y, Z) < R, lambda X, Y, Z, ax: np.where(Y - y < 1, g.id('light_gray_concrete'), g.id(WH)), None); g.fill(lo, hi, lambda X, Y, Z: d(X, Y, Z) < R - 1.5, None, None)
    g.fill(lo, hi, lambda X, Y, Z: (np.abs(d(X, Y, Z) - R - .3) < 1.0) & (np.abs(Y - y - 7.5) < .7), WH, None)                              # the lip over the windows
    g.fill(lo, hi, lambda X, Y, Z: (d(X, Y, Z) > R - 1.6) & (d(X, Y, Z) < R) & (Y > y + 3) & (Y < y + 7) & (np.abs(((np.arctan2(Z - .5, X - .5) * 11 / math.pi) % 1) - .5) < .40) & ~((np.abs(X - .5) < 5) & (Z > 0)), AZ, 'solid')
    g.fill(lo, hi, lambda X, Y, Z: (d(X, Y, Z) > R - 1.6) & (d(X, Y, Z) < R) & (np.hypot(X - .5, (Y - y - 11) * 1.3) < 3) & (Z > 0), AZ, 'solid')         # the round window of the upper floor
    for w, m, f in ((5.2, 'orange_concrete', 1.4), (4.1, WH, 1.6), (3.0, None, 2.5)): g.fill((-8, y, 12), (8, y + 8, 24), lambda X, Y, Z: (np.where(Y - y > 3.5, np.hypot(X - .5, Y - y - 3.5), np.abs(X - .5)) < w) & (Z > 14) & (np.hypot(X - .5, Z - .5) > R - 2.5) & (np.hypot(X - .5, Z - .5) < R + f), m, None)
    g.box(-3, y, 18, 3, y + 6, 18, 'spruce_planks', 'air'); g.box(-1, y, 18, 1, y + 2, 18, None); g.box(-1, y + 3, 18, 1, y + 4, 18, 'orange_stained_glass'); g.box(-1, y, 18, -1, y + 2, 18, 'spruce_planks')
    # the tower
    tx, tz = -15, 10
    g.fill((tx - 6, y, tz - 6), (tx + 6, y + 25, tz + 6), lambda X, Y, Z: np.hypot(X - tx - .5, Z - tz - .5) < 4.6, WH, None); g.fill((tx - 6, y, tz - 6), (tx + 6, y + 24, tz + 6), lambda X, Y, Z: np.hypot(X - tx - .5, Z - tz - .5) < 3.4, None, None)
    for a, b in ((18, 22), (3, 6)): g.fill((tx - 6, y + a, tz - 6), (tx + 6, y + b - 1, tz + 6), lambda X, Y, Z: (np.hypot(X - tx - .5, Z - tz - .5) < 4.6) & (np.hypot(X - tx - .5, Z - tz - .5) >= 3.4) & (np.abs(((np.arctan2(Z - tz - .5, X - tx - .5) * 4 / math.pi) % 1) - .5) < .36) & ((X < tx) | (Y > y + 10)), AZ, 'solid')
    g.fill((tx - 8, y + 23, tz - 8), (tx + 8, y + 24, tz + 8), lambda X, Y, Z: np.hypot(X - tx - .5, Z - tz - .5) < 5.7, WH, None); g.fill((tx - 8, y + 25, tz - 8), (tx + 8, y + 31, tz + 8), lambda X, Y, Z: (X - tx - .5) ** 2 + (Z - tz - .5) ** 2 + ((Y - y - 25) * 1.05) ** 2 < 26, S + 'none' if 0 else 'yellow_concrete', None); g.box(tx, y + 30, tz, tx, y + 31, tz, 'orange_concrete'); g.box(tx, y + 32, tz, tx, y + 36, tz, 'lightning_rod[facing=up,powered=false,waterlogged=false]')
    g.fill((tx - 4, y + 9, tz - 4), (tx + 4, y + 9, tz + 4), lambda X, Y, Z: np.hypot(X - tx - .5, Z - tz - .5) < 3.4, None, None)
    g.box(-13, y, 7, -10, y + 3, 9, None); g.box(-13, y + 9, 6, -9, y + 12, 9, None)                                                         # from the tower into both floors
    # the wooden wing, east
    g.box(16, y - 1, -8, 36, y - 1, 7, 'spruce_planks'); g.box(16, y, -8, 36, y + 8, 7, 'oak_planks', 'air'); g.fill((19, y, -7), (35, y + 8, 6), lambda X, Y, Z: d(X, Y, Z) > R - .3, None, None)
    for x in (22, 29, 36):
        for z in (-8, 7): g.box(x, y, z, x, y + 8, z, 'stripped_spruce_log[axis=y]')
    for z in (-8, 7): g.box(17, y + 4, z, 36, y + 4, z, 'stripped_spruce_log[axis=x]', 'solid')
    for x in (24, 31):
        for z in (-8, 7): g.box(x, y + 2, z, x + 3, y + 5, z, 'birch_planks'); g.box(x + 1, y + 2, z, x + 2, y + 5, z, AZ)
    g.box(36, y + 2, -3, 36, y + 5, 2, AZ); g.box(36, y + 4, -4, 36, y + 4, 3, 'stripped_spruce_log[axis=z]')
    g.fill((15, y + 9, -11), (39, y + 14, 10), lambda X, Y, Z: (np.abs(Z) < 10) & (Y - y - 9 < 4.6 * np.sqrt(np.clip(1 - (Z / 10) ** 2, 0, 1))) & (d(X, Y, Z) > R), lambda X, Y, Z, ax: np.where((X > 38) | (np.floor(X) % 5 == 0), g.id('gray_concrete'), g.id('light_gray_concrete')), 'air')
    g.fill((19, y + 9, -7), (35, y + 13, 6), lambda X, Y, Z: (Y - y - 9 < 3.4 * np.sqrt(np.clip(1 - (Z / 8.5) ** 2, 0, 1))), None, None); g.box(15, y, -2, 21, y + 4, 2, None)
    # Grandpa Gohan's house
    gx, gz = -36, -20
    g.box(gx - 9, y - 1, gz - 9, gx + 9, y - 1, gz + 9, 'smooth_stone'); g.box(gx - 7, y, gz - 7, gx + 7, y + 8, gz + 7, WH); g.box(gx - 7, y, gz - 7, gx + 7, y + 2, gz + 7, 'bricks'); g.box(gx - 6, y, gz - 6, gx + 6, y + 8, gz + 6, None); g.box(gx - 6, y - 1, gz - 6, gx + 6, y - 1, gz + 6, 'bamboo_mosaic')
    for a in (-7, -3, 3, 7):
        for b in (-7, 7): g.box(gx + a, y, gz + b, gx + a, y + 8, gz + b, 'red_concrete'); g.box(gx + b, y, gz + a, gx + b, y + 8, gz + a, 'red_concrete')
    for f in (1, -1):
        for u in (-1, 1): g.box(gx + u * 5 - 1, y + 3, gz + 7 * f, gx + u * 5 + 1, y + 6, gz + 7 * f, 'cyan_stained_glass'); g.box(gx + 7 * f, y + 3, gz + u * 5 - 1, gx + 7 * f, y + 6, gz + u * 5 + 1, 'cyan_stained_glass')
    g.box(gx - 2, y, gz + 7, gx + 2, y + 6, gz + 7, 'warped_planks'); g.box(gx - 1, y, gz + 7, gx, y + 1, gz + 7, None); g.box(gx - 7, y + 7, gz + 7, gx + 7, y + 7, gz + 7, 'red_concrete'); g.box(gx - 1, y + 5, gz + 8, gx + 1, y + 6, gz + 8, 'orange_concrete')
    def telhado(X, Y, Z):
        a, b = np.abs(X - gx - .5), np.abs(Z - gz - .5); m = np.maximum(a, b); q = np.minimum(a, b) / np.maximum(m, .1); h = y + 9 + ((12 - np.minimum(m, 12)) / 12) ** 1.9 * 13 + np.clip(m - 7, 0, 6) ** 1.4 * .42 * q ** 5; return (m < 12) & (np.abs(Y - h) < 1.0 + .5 * (m < 5))
    g.fill((gx - 13, y + 7, gz - 13), (gx + 14, y + 26, gz + 14), telhado, lambda X, Y, Z, ax: np.where(np.maximum(np.abs(X - gx - .5), np.abs(Z - gz - .5)) > 11, g.id('light_blue_terracotta'), np.where((np.floor(np.where(np.abs(X - gx) > np.abs(Z - gz), Z, X)) % 3 == 0), g.id('blue_concrete'), g.id('blue_terracotta'))), None)
    g.box(gx, y + 22, gz, gx, y + 24, gz, 'yellow_concrete'); ball(g, (gx + .5, y + 25.5, gz + .5), 1.6, 'yellow_concrete')

def dentro(v, y):
    R, Hh = 19, 15.5; raio = lambda q: math.sqrt(max(0, R * R - ((q - y + .5) * R / Hh) ** 2)) - 1.6
    # the upper floor and the lining: cream walls, a dark foot
    U = y + 8
    for x in range(-18, 19):
        for z in range(-18, 19):
            r = math.hypot(x, z)
            if r < raio(U) + 1 and not (-18 < x + .1 and math.hypot(x + 15, z - 10) < 4.6): v.set(x, U, z, 'birch_planks')
    for k in range(11): a = k * math.pi / 5.5; [v.set(round(math.cos(a) * r), U - 1, round(math.sin(a) * r), 'stripped_spruce_wood[axis=y]') for r in np.arange(3, 15.2, .5)]
    # tower stair
    for i in range(9):
        for r in (1, 2, 2.6): a = 1.2 + i * .72; x, z = round(-15 + math.cos(a) * r), round(10 + math.sin(a) * r); v.set(x, y + i, z, slab('birch_slab', 'top')); [v.b.pop((x, y + i + q, z), None) for q in (1, 2, 3)]
        v.set(-15, y + i, 10, 'stripped_spruce_log[axis=y]')
    for x, z in ((-13, 8), (-13, 9), (-12, 8), (-12, 7), (-13, 7), (-14, 8)): v.set(x, U, z, 'birch_planks')
    v.set(-15, y + 9, 10, 'lantern[hanging=false,waterlogged=false]')
    door(v, 0, y, 18, 'south', 'spruce_door'); door(v, 1, y, 18, 'south', 'spruce_door', 'right')
    for x in range(-9, 10):                                                                                       # ground floor: the round table on its rug, kitchen north, sofa west, the wing east
        for z in range(-7, 9):
            r = math.hypot(x, z - .5)
            if r < 7.5: v.set(x, y, z, 'orange_carpet' if r > 6.3 else 'yellow_carpet')
    for x in range(-2, 3):
        for z in range(-1, 4): 
            if math.hypot(x, z - 1) < 2.6: v.set(x, y, z, slab('spruce_slab', 'top'))
    for x, z, f in ((0, 5, 'north'), (0, -3, 'south'), (4, 1, 'west'), (-4, 1, 'east')): chair(v, x, y, z, f, 'spruce_stairs')
    v.set(0, y + 1, 1, 'potted_red_tulip'); v.set(1, y + 1, 2, 'cake[bites=1]'); v.set(-1, y + 1, 0, 'decorated_pot[cracked=false,facing=south,waterlogged=false]')
    for x in range(-9, 10):
        z = -next(q for q in range(18, 0, -1) if math.hypot(x, q) < 16.6); m = 'smoker[facing=south,lit=false]' if x in (-1, 0) else 'water_cauldron[level=3]' if x == -4 else 'barrel[facing=south,open=false]' if x % 3 == 0 else 'smooth_quartz'; v.set(x, y, z, m)
        if x in (-7, 3, 6): v.set(x, y + 1, z, ('potted_fern', 'candle[candles=3,lit=false,waterlogged=false]', 'decorated_pot[cracked=false,facing=south,waterlogged=false]')[x % 3])
    v.box(11, y, -11, 12, y + 3, -10, 'quartz_block'); v.set(11, y + 1, -9, 'lever[face=wall,facing=south,powered=false]')
    sofa(v, -13, y, -4, 'east', 4, 'dark_oak_stairs', 'dark_oak_trapdoor'); tv(v, 9, y, 11, 'west', 1) if 0 else None; bookshelf_wall(v, 8, 13, 11, 13, y, y + 2, facing='north'); pot(v, -8, y, 13, 'bamboo')
    for x, z in ((0, 1), (-9, -6), (9, -6), (-7, 9), (7, 9), (0, -10)): hang(v, x, U - 2, z, 1)
    P = U + 1                                                                                                    # upstairs: Goku and Chi-Chi, Gohan's desk, Goten's corner
    bed(v, -1, P, -10, 'north', 'orange'); bed(v, 0, P, -10, 'north', 'orange'); [v.set(x, P, -11, 'barrel[facing=up,open=false]') for x in (-2, 1)]; v.set(-2, P + 1, -11, 'lantern[hanging=false,waterlogged=false]'); rug(v, -3, -7, 2, -4, P, 'orange', 'blue')
    bed(v, 10, P, 1, 'east', 'blue'); bed(v, 10, P, 4, 'east', 'green'); v.box(6, P, 9, 9, P, 9, slab('spruce_slab', 'top')); v.set(7, P + 1, 9, 'lantern[hanging=false,waterlogged=false]'); v.set(9, P + 1, 9, 'decorated_pot[cracked=false,facing=south,waterlogged=false]'); chair(v, 7, P, 8, 'south', 'spruce_stairs'); bookshelf_wall(v, 3, 11, 5, 11, P, P + 1, facing='north'); wardrobe(v, -9, P, -6, 'south', 3, 'spruce'); rug(v, 2, 0, 7, 5, P, 'light_blue', 'white'); v.set(-6, P, -9, 'chest[facing=south,type=single,waterlogged=false]')
    for x, b in ((-8, 'white_wool'), (-7, 'white_wool'), (-6, 'orange_wool')): v.set(x, P, 4, b); v.set(x, P, 5, b)                          # Goten's mattress, his toys, plants, the chest of drawers
    rug(v, -10, 0, -5, 3, P, 'yellow', 'red'); v.set(-9, P, 2, 'red_concrete'); v.set(-9, P + 1, 2, 'yellow_carpet'); v.set(-7, P, 1, 'light_blue_carpet'); pot(v, 11, P, -4, 'fern'); pot(v, -11, P, 0, 'bamboo')
    for x in (5, 6, 7): v.set(x, P, -10, 'barrel[facing=south,open=false]'); v.set(x, P + 1, -10, ('candle[candles=3,lit=false,waterlogged=false]', 'potted_red_tulip', 'decorated_pot[cracked=false,facing=south,waterlogged=false]')[x - 5])
    for x, z in ((0, -3), (4, 4), (-5, 3), (-6, -4), (7, -4), (1, 9)): t = [q for q in range(P + 2, P + 12) if v.get(x, q, z)]; hang(v, x, t[0] - 1, z, 2) if t else None
    # the wing: the bath and Chi-Chi's store
    rug(v, 24, -4, 31, 3, y, 'brown', 'orange'); table(v, 26, -2, 29, 1, y, 'oak_slab', 'oak_fence'); [chair(v, x, y, 2, 'north', 'oak_stairs') for x in (26, 28)]; [chair(v, x, y, -3, 'south', 'oak_stairs') for x in (27, 29)]
    for z in range(-7, -2): v.set(35, y, z, 'barrel[facing=west,open=false]'); v.set(35, y + 1, z, 'hay_block[axis=y]' if z % 2 else 'barrel[facing=west,open=false]')
    for x in range(24, 34, 2): v.set(x, y, 6, 'decorated_pot[cracked=false,facing=north,waterlogged=false]' if x % 4 else 'pumpkin'); 
    v.set(33, y, -7, 'chest[facing=south,type=single,waterlogged=false]'); [hang(v, x, y + 9, 0, 2) for x in (23, 28, 33)]; [v.set(x, y + 11, 0, 'spruce_log[axis=x]') for x in range(20, 36)]
    # Grandpa's room: the four-star ball in its shrine
    gx, gz = -36, -20; v.box(gx - 3, y, gz - 6, gx + 3, y, gz - 5, 'dark_oak_planks'); v.box(gx - 1, y + 1, gz - 6, gx + 1, y + 1, gz - 6, 'dark_oak_planks'); v.set(gx, y + 2, gz - 6, S + 'esfera_quatro_estrelas'); [v.set(gx + a, y + 1, gz - 6, 'candle[candles=3,lit=true,waterlogged=false]') for a in (-3, 3)]; [v.set(gx + a, y + 2, gz - 6, 'red_candle[candles=1,lit=true,waterlogged=false]') for a in (-1, 1)]
    for z in (-1, 0): v.set(gx - 5, y, gz + z, 'white_carpet'); v.set(gx - 4, y, gz + z, 'white_carpet')
    v.set(gx - 5, y, gz - 2, 'light_blue_carpet'); v.set(gx - 4, y, gz - 2, 'light_blue_carpet'); rug(v, gx - 1, gz - 1, gx + 3, gz + 3, y, 'red', 'yellow'); table(v, gx, gz, gx + 2, gz + 2, y, 'dark_oak_slab', 'dark_oak_fence', False); v.set(gx + 5, y, gz - 4, 'chest[facing=west,type=single,waterlogged=false]'); wardrobe(v, gx + 6, y, gz + 1, 'west', 2, 'dark_oak'); door(v, gx - 1, y, gz + 7, 'south', 'warped_door'); door(v, gx, y, gz + 7, 'south', 'warped_door', 'right')
    v.box(gx - 6, y + 8, gz, gx + 6, y + 8, gz, 'dark_oak_log[axis=x]'); [hang(v, gx + a, y + 7, gz, 1) for a in (-3, 3)]

def monte(raio=170):
    L = Terra(raio, 128, 14, 78); g = L.g; X, Z = L.X, L.Z; h, ag, n1, n2, n3, w = chao(X, Z); H0 = 7; r = np.hypot(X, Z * 1.05) + n2 * 5; per = suave(50, 66, r); h = H0 + (h - H0) * per; alto = ag > 9; h = np.maximum(h, h * .5 + ag); h = np.floor(np.minimum(h, 112))
    q = np.pad(h, 1, mode='edge'); dv = np.maximum.reduce([np.abs(q[:-2, 1:-1] - h), np.abs(q[2:, 1:-1] - h), np.abs(q[1:-1, :-2] - h), np.abs(q[1:-1, 2:] - h)]); rocha = dv > 3; trilha = (np.abs(X - 1 - 7 * np.sin(np.maximum(0, Z - 22) * .06)) < 2.3 + n3 * .6) & (Z > 20) & (Z < 90)
    prega = onda(X, Z, 5, 1, 405); topo = L.ids('grass_block', (rocha, 'stone'), (rocha & (n3 > .25), 'grass_block'), (h < 0, 'gravel'), ((h < 0) & (n2 > 0), 'sand'), (trilha & ~rocha & (h >= 0), 'dirt_path'), ((h >= 0) & (h < 1), 'sand'))
    L.poe(h, topo, L.ids('stone', (prega > .15, 'andesite'), (prega > .5, 'calcite'), (prega < -.55, 'mossy_cobblestone')))
    ervas = topo == g.id('grass_block'); L.planta(ervas & (r > 26), .12, 'short_grass', 31); L.planta(ervas & (r > 26) & (n2 > .2), .05, 'oxeye_daisy', 32); L.planta(ervas & (r > 26) & (n2 < -.2), .04, 'dandelion', 33); L.planta(ervas & (r > 26) & (n3 > .3), .03, 'poppy', 34)
    N = raio // 8
    for i in range(-N, N + 1):
        for k in range(-N, N + 1):
            a, b, c = (float(h32(i, k, s)) for s in (51, 52, 53)); x, z = round(i * 8 + a * 6), round(k * 8 + b * 6)
            if max(abs(x), abs(z)) > raio - 8: continue
            u, o = x + raio, z + raio
            if h[u, o] < 1 or r[u, o] < 60 - 8 * a or (abs(x - 14) < 13 and 0 < z < 85) or trilha[u, o] or not ervas[u, o]: continue
            cimo = h[u, o] > 24
            if cimo and c < .62 and dv[u, o] < 3: pinheiro(L, x, z, 8 + int(a * 7), 61)
            elif not cimo and c < .20 + .45 * max(0, n1[u, o] + n2[u, o]): copa(L, x, z, 7 + int(a * 6), 3.6 + 2 * b)
            elif not cimo and c > .93: pinheiro(L, x, z, 14 + int(a * 8), 61)
            elif c > .6 and dv[u, o] < 6: ball(g, (x, h[u, o] + 1, z), 1.3 + b * 1.3, FO, 1.2)
    for x, z, t in ((-34, 30, 0), (-48, 4, 1), (22, -30, 0), (-14, -32, 1), (42, -14, 0)): copa(L, x, z, 12, 5.6) if not t else pinheiro(L, x, z, 17, 62)
    y = H0 + 1; casa(g, y)
    for x, z, s in ((-9, 21, 2.2), (10, 20, 2.4), (15, 16, 2), (20, 11, 1.8), (-24, 3, 2.4), (38, 9, 2)): ball(g, (x, y + s * .3, z), s, FO, 1.15); ball(g, (x + s, y, z + 1), s * .7, FC, 1.1)
    v = g.to_vox(); dentro(v, y)
    # the yard: the drum bath over the fire, the line with the washing, the vegetables, the wood
    bx, bz = 30, 16; v.set(bx, y, bz, 'campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]')
    for a, b in ((-1, -1), (1, -1), (-1, 1), (1, 1)): v.set(bx + a, y, bz + b, 'cobblestone')
    v.box(bx - 1, y + 1, bz - 1, bx + 1, y + 1, bz + 1, 'gray_concrete'); v.box(bx - 1, y + 2, bz - 1, bx + 1, y + 3, bz + 1, 'gray_concrete'); v.set(bx, y + 2, bz, 'water[level=0]'); v.set(bx, y + 3, bz, 'water[level=0]'); [v.set(bx + 2, y + i, bz + 1 - i, stairs('spruce_stairs', 'north')) or (v.set(bx + 2, y, bz + 1 - i, 'spruce_planks') if i else None) for i in range(2)]
    for x in (18, 28): v.box(x, y, 26, x, y + 4, 26, 'birch_fence')
    v.box(18, y + 5, 26, 28, y + 5, 26, 'birch_fence'); [v.box(x, y + 3, 26, x + 1, y + 4, 26, c) for x, c in ((20, 'orange_wool'), (23, 'blue_wool'), (26, 'white_wool'))]
    for i in range(9):
        for k in range(7): v.set(-34 + i, y - 1, 8 + k, 'water[level=0]' if i == 4 else 'farmland[moisture=7]'); v.b.pop((-34 + i, y, 8 + k), None); v.set(-34 + i, y, 8 + k, ('carrots[age=7]', 'potatoes[age=7]', 'wheat[age=7]')[k % 3]) if i != 4 else None
    for i in range(6): v.box(14 + i, y, -22, 14 + i, y + 2 - abs(i - 2) // 2, -20, 'spruce_log[axis=z]')
    v.set(22, y, -20, 'stripped_oak_log[axis=y]')
    return v, dict(tints=dict(grass=(150, 226, 88), foliage=(98, 176, 62), water=(74, 180, 232)))
