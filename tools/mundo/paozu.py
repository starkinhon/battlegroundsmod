"""Mount Paozu: needles of rock with green heads over a valley with its river, and Goku's home in the clearing: the white capsule dome with
the blue window band, the round tower with the gold cap, the wooden wing, and Grandpa Gohan's little house with the blue curved roof."""
import math
import numpy as np
from ruido import Terra, onda, suave, h32, S
from arena_esferas import ball
from furni import stairs, slab, sofa, rug, hang, bed, door, pot, tv, bookshelf_wall, wardrobe, fridge
from moveis import chair, table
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

R, HD, U0 = 15, 13, 6                          # Stark, 31/12: "a do goku vale dar uma diminuidazinha, mas n mt": dome of 31 blocks, it was 39
TX, TZ, GX, GZ = -12, 8, -30, -17              # the tower; Grandpa Gohan's house

def casa(g, y):
    """Outside. y = first air over the ground; the dome is round 0, 0, its door to the south."""
    d = lambda X, Y, Z: np.sqrt((X - .5) ** 2 + (Z - .5) ** 2 + ((Y - y) * R / HD) ** 2); lo, hi = (-R - 3, y, -R - 3), (R + 4, y + HD + 2, R + 4); rr = lambda X, Z: np.hypot(X - .5, Z - .5)
    g.fill((-R - 1, y - 1, -R - 1), (R + 2, y - 1, R + 2), lambda X, Y, Z: rr(X, Z) < R + .4, 'birch_planks', None)
    g.fill(lo, hi, lambda X, Y, Z: d(X, Y, Z) < R, lambda X, Y, Z, ax: np.where(Y - y < 1, g.id('light_gray_concrete'), g.id(WH)), None); g.fill(lo, hi, lambda X, Y, Z: d(X, Y, Z) < R - 1.5, None, None)
    g.fill(lo, hi, lambda X, Y, Z: (np.abs(d(X, Y, Z) - R - .3) < 1.0) & (np.abs(Y - y - 6.5) < .7), WH, None)                              # the lip over the windows
    g.fill(lo, hi, lambda X, Y, Z: (d(X, Y, Z) > R - 1.6) & (d(X, Y, Z) < R) & (Y > y + 2) & (Y < y + 6) & (np.abs(((np.arctan2(Z - .5, X - .5) * 9 / math.pi) % 1) - .5) < .40) & ~((np.abs(X - .5) < 5) & (Z > 0)), AZ, 'solid')
    g.fill(lo, hi, lambda X, Y, Z: (d(X, Y, Z) > R - 1.6) & (d(X, Y, Z) < R) & (np.hypot(X - .5, (Y - y - 9.5) * 1.3) < 2.6) & (Z > 0), AZ, 'solid')       # the round window of the upper floor
    for w, m, f in ((4.6, 'orange_concrete', 1.4), (3.6, WH, 1.6), (2.6, None, 2.5)): g.fill((-7, y, 9), (7, y + 7, 20), lambda X, Y, Z: (np.where(Y - y > 3, np.hypot(X - .5, Y - y - 3), np.abs(X - .5)) < w) & (Z > 11) & (rr(X, Z) > R - 2.5) & (rr(X, Z) < R + f), m, None)
    g.box(-2, y, 14, 2, y + 5, 14, 'spruce_planks', 'air'); g.box(0, y, 14, 1, y + 1, 14, None); g.box(-1, y + 2, 14, 1, y + 3, 14, 'orange_stained_glass')
    t = lambda X, Z: np.hypot(X - TX - .5, Z - TZ - .5); a0, a1 = (TX - 7, y, TZ - 7), (TX + 7, y + 30, TZ + 7)                               # the tower
    g.fill(a0, (TX + 7, y + 19, TZ + 7), lambda X, Y, Z: t(X, Z) < 3.9, WH, None); g.fill(a0, (TX + 7, y + 18, TZ + 7), lambda X, Y, Z: t(X, Z) < 2.8, None, None)
    for a, b in ((14, 18), (8, 12)): g.fill((TX - 5, y + a, TZ - 5), (TX + 5, y + b - 1, TZ + 5), lambda X, Y, Z: (t(X, Z) < 3.9) & (t(X, Z) >= 2.8) & (np.abs(((np.arctan2(Z - TZ - .5, X - TX - .5) * 4 / math.pi) % 1) - .5) < .36) & ((X < TX) | (Y > y + 12)), AZ, 'solid')
    g.fill((TX - 7, y + 18, TZ - 7), (TX + 7, y + 19, TZ + 7), lambda X, Y, Z: t(X, Z) < 4.9, WH, None); g.fill((TX - 7, y + 20, TZ - 7), a1, lambda X, Y, Z: t(X, Z) ** 2 + ((Y - y - 20) * 1.05) ** 2 < 18.5, 'yellow_concrete', None); g.box(TX, y + 24, TZ, TX, y + 25, TZ, 'orange_concrete'); g.box(TX, y + 26, TZ, TX, y + 29, TZ, 'lightning_rod[facing=up,powered=false,waterlogged=false]')
    # from the tower into both floors: first the walls of the passage, where the round tower and the round dome don't touch, then the way through
    g.fill((-12, y, 3), (-5, y + U0 + 5, 8), lambda X, Y, Z: (d(X, Y, Z) > R - 1.5) & (t(X, Z) > 2.8), WH, None); g.box(-11, y, 5, -8, y + 2, 7, None); g.box(-10, y + U0 + 1, 5, -7, y + U0 + 3, 6, None)
    g.box(12, y - 1, -7, 29, y - 1, 6, 'spruce_planks'); g.box(12, y, -7, 29, y + 6, 6, 'oak_planks', 'air'); g.fill((14, y, -6), (28, y + 6, 5), lambda X, Y, Z: d(X, Y, Z) > R - .3, None, None)       # the wooden wing, east
    for x in (17, 23, 29):
        for z in (-7, 6): g.box(x, y, z, x, y + 6, z, 'stripped_spruce_log[axis=y]')
    for z in (-7, 6): g.box(14, y + 5, z, 29, y + 5, z, 'stripped_spruce_log[axis=x]', 'solid')
    for x in (18, 24):
        for z in (-7, 6): g.box(x, y + 1, z, x + 3, y + 4, z, 'birch_planks'); g.box(x + 1, y + 1, z, x + 2, y + 3, z, AZ)
    g.box(29, y + 1, -2, 29, y + 3, 1, AZ); g.box(29, y + 5, -6, 29, y + 5, 5, 'stripped_spruce_log[axis=z]')
    g.fill((11, y + 7, -10), (31, y + 12, 9), lambda X, Y, Z: (np.abs(Z) < 9) & (Y - y - 7 < 4 * np.sqrt(np.clip(1 - (Z / 9) ** 2, 0, 1))) & (d(X, Y, Z) > R), lambda X, Y, Z, ax: np.where((X > 30) | (np.floor(X) % 5 == 0), g.id('gray_concrete'), g.id('light_gray_concrete')), 'air')
    g.fill((14, y + 7, -6), (28, y + 11, 5), lambda X, Y, Z: (Y - y - 7 < 2.9 * np.sqrt(np.clip(1 - (Z / 7.5) ** 2, 0, 1))) & (d(X, Y, Z) > R - .3), None, None); g.box(12, y, -1, 16, y + 3, 1, None)
    gx, gz = GX, GZ; H = 6                                                                                                                  # Grandpa Gohan's house
    g.box(gx - 8, y - 1, gz - 8, gx + 8, y - 1, gz + 8, 'smooth_stone'); g.box(gx - H, y, gz - H, gx + H, y + 6, gz + H, WH); g.box(gx - H, y, gz - H, gx + H, y + 1, gz + H, 'bricks'); g.box(gx - H + 1, y, gz - H + 1, gx + H - 1, y + 6, gz + H - 1, None); g.box(gx - H + 1, y - 1, gz - H + 1, gx + H - 1, y - 1, gz + H - 1, 'bamboo_mosaic')
    for a in (-H, -2, 2, H):
        for b in (-H, H): g.box(gx + a, y, gz + b, gx + a, y + 6, gz + b, 'red_concrete'); g.box(gx + b, y, gz + a, gx + b, y + 6, gz + a, 'red_concrete')
    for f in (1, -1):
        for u in (-1, 1): g.box(gx + u * 4 - 1, y + 2, gz + H * f, gx + u * 4 + 1, y + 4, gz + H * f, 'cyan_stained_glass'); g.box(gx + H * f, y + 2, gz + u * 4 - 1, gx + H * f, y + 4, gz + u * 4 + 1, 'cyan_stained_glass')
    g.box(gx - 1, y, gz + H, gx + 1, y + 4, gz + H, 'warped_planks'); g.box(gx - 1, y, gz + H, gx, y + 1, gz + H, None); g.box(gx - H, y + 5, gz + H, gx + H, y + 5, gz + H, 'red_concrete'); g.box(gx - 1, y + 4, gz + H + 1, gx + 1, y + 5, gz + H + 1, 'orange_concrete')
    def telhado(X, Y, Z):
        a, b = np.abs(X - gx - .5), np.abs(Z - gz - .5); m = np.maximum(a, b); q = np.minimum(a, b) / np.maximum(m, .1); h = y + 7 + ((10 - np.minimum(m, 10)) / 10) ** 1.9 * 11 + np.clip(m - 6, 0, 5) ** 1.4 * .45 * q ** 5; return (m < 10) & (np.abs(Y - h) < 1.0 + .5 * (m < 4))
    g.fill((gx - 11, y + 5, gz - 11), (gx + 12, y + 22, gz + 12), telhado, lambda X, Y, Z, ax: np.where(np.maximum(np.abs(X - gx - .5), np.abs(Z - gz - .5)) > 9, g.id('light_blue_terracotta'), np.where((np.floor(np.where(np.abs(X - gx) > np.abs(Z - gz), Z, X)) % 3 == 0), g.id('blue_concrete'), g.id('blue_terracotta'))), None)
    g.box(gx, y + 18, gz, gx, y + 20, gz, 'yellow_concrete'); ball(g, (gx + .5, y + 21.3, gz + .5), 1.5, 'yellow_concrete')

def dentro(v, y):
    raio = lambda q: math.sqrt(max(0, R * R - ((q - y + .5) * R / HD) ** 2)) - 1.6; U = y + U0; LU = 'lantern[hanging=false,waterlogged=false]'
    for x in range(-R, R + 1):
        for z in range(-R, R + 1):
            if math.hypot(x, z) < raio(U) + 1 and math.hypot(x - TX, z - TZ) >= 3.9: v.set(x, U, z, 'birch_planks')
    for k in range(9): a = k * math.pi / 4.5; [v.set(round(math.cos(a) * r), U - 1, round(math.sin(a) * r), 'stripped_spruce_wood[axis=y]') for r in np.arange(3, 12.2, .5)]
    N = 2 * (U0 + 1)                                                                                              # the tower's stair: one turn of half steps round the post, from the hall's doorway to the one above it
    for x in range(-3, 6):
        for z in range(-4, 4):
            r = math.hypot(x, z); a = (math.degrees(math.atan2(z, x)) + 15) % 360; k = int(a / 300 * N) + 1; X, Z = TX + x, TZ + z
            if r < 3: v.set(X, y - 1, Z, 'birch_planks')
            if .9 < r < 3 and k <= N: [v.b.pop((X, q, Z), None) for q in range(y, U + 4)]; v.box(X, y, Z, X, y + (k - 1) // 2, Z, 'birch_planks'); k % 2 and v.set(X, y + (k - 1) // 2, Z, slab('birch_slab'))      # the step has a body down to the floor
            elif .9 < r < 3 or (r >= 3 and 1 <= x and -3 <= z <= -2): v.set(X, U, Z, 'birch_planks')
    for q in range(y, U + 1): v.set(TX, q, TZ, 'stripped_spruce_log[axis=y]')
    v.set(TX, U + 1, TZ, LU); door(v, 0, y, 14, 'south', 'spruce_door'); door(v, 1, y, 14, 'south', 'spruce_door', 'right')
    for x in range(-7, 8):                                                                                        # ground floor: the round table on its rug, kitchen north, sofa west, the wing east
        for z in range(-5, 8):
            r = math.hypot(x, z - .5)
            if r < 6: v.set(x, y, z, 'orange_carpet' if r > 4.9 else 'yellow_carpet')
    table(v, -1, 0, 1, 2, y)
    for x, z, f in ((0, 3, 'north'), (0, -1, 'south'), (2, 1, 'west'), (-2, 1, 'east')): chair(v, x, y, z, f)
    v.set(0, y + 1, 1, 'potted_red_tulip'); v.set(1, y + 1, 2, 'cake[bites=1]')
    for x in range(-7, 8):
        z = -next(q for q in range(15, 0, -1) if math.hypot(x, q) < 12.8); m = 'smoker[facing=south,lit=false]' if x in (-1, 0) else 'water_cauldron[level=3]' if x == -4 else 'barrel[facing=south,open=false]' if x % 3 == 0 else 'smooth_quartz'; v.set(x, y, z, m)
        if x in (-6, 3, 5): v.set(x, y + 1, z, {-6: 'potted_fern', 3: 'candle[candles=3,lit=false,waterlogged=false]', 5: 'potted_azalea_bush'}[x])
    fridge(v, 9, y, -9, 'south', 2)
    sofa(v, -10, y, -3, 'east', 3, 'verde'); bookshelf_wall(v, 6, 10, 8, 10, y, y + 1, facing='north'); pot(v, -5, y, 11, 'bamboo')
    for x, z in ((0, 1), (-7, -5), (7, -5), (-5, 7), (5, 7), (0, -9)): hang(v, x, U - 2, z, 1)
    casco = {k: t for k, t in v.b.items() if k[1] > U and math.hypot(k[0], k[2]) < R + 1 and math.hypot(k[0] - TX, k[2] - TZ) > 4}
    P = U + 1                                                                                                    # upstairs: Goku and Chi-Chi, Gohan's bed and desk, Goten's corner
    bed(v, -1, P, -5, 'north', 'orange'); bed(v, 0, P, -5, 'north', 'orange'); v.box(-2, P, -6, 1, P, -6, 'spruce_planks'); [v.set(x, P, -5, 'barrel[facing=up,open=false]') for x in (-2, 1)]; v.set(-2, P + 1, -5, LU); rug(v, -3, -3, 2, -1, P, 'orange', 'blue')
    bed(v, 5, P, -1, 'east', 'blue'); v.box(6, P, -2, 6, P, 0, 'spruce_planks'); table(v, 3, 7, 5, 7, P); v.set(3, P + 1, 7, LU); v.set(5, P + 1, 7, 'potted_fern'); chair(v, 4, P, 6, 'south'); bookshelf_wall(v, 0, 8, 2, 8, P, P + 1, facing='north'); wardrobe(v, -6, P, -5, 'south', 2, 'spruce'); rug(v, 2, 1, 6, 4, P, 'light_blue', 'white'); v.set(-4, P, -7, 'chest[facing=south,type=single,waterlogged=false]')
    bed(v, -7, P, 1, 'north', 'white')
    rug(v, -8, -3, -4, 0, P, 'yellow', 'red'); v.set(-6, P - 1, -1, 'yellow_wool'); v.set(-6, P, -1, S + 'chabudai'); pot(v, 7, P, -4, 'fern'); pot(v, -8, P, -4, 'bamboo')
    for x in (3, 4, 5): v.set(x, P, -7, 'barrel[facing=south,open=false]'); v.set(x, P + 1, -7, ('candle[candles=3,lit=false,waterlogged=false]', 'potted_red_tulip', 'potted_oxeye_daisy')[x - 3])
    for x, z in ((0, 0), (4, 3), (-4, 3)): t = [q for q in range(P + 2, P + 10) if v.get(x, q, z)]; hang(v, x, t[0] - 1, z) if t else None
    v.b.update(casco)                                                                                            # nothing of the rooms pokes through the dome
    rug(v, 19, -3, 25, 2, y, 'brown', 'orange'); table(v, 21, -1, 23, 0, y); [chair(v, x, y, 1, 'north') for x in (21, 23)]; [chair(v, x, y, -2, 'south') for x in (21, 23)]                 # the wing: Chi-Chi's store
    for z in range(-6, -2): v.set(28, y, z, 'barrel[facing=west,open=false]'); v.set(28, y + 1, z, 'hay_block[axis=y]' if z % 2 else 'barrel[facing=west,open=false]')
    for x in range(18, 28, 2): v.set(x, y, 5, 'hay_block[axis=y]' if x % 4 else 'pumpkin')
    v.set(27, y, -6, 'chest[facing=south,type=single,waterlogged=false]')
    for x in range(16, 29): v.set(x, y + 7, 0, 'spruce_log[axis=x]')
    for x in (18, 22, 26): hang(v, x, y + 5, 0, 1)
    gx, gz = GX, GZ; v.box(gx - 3, y, gz - 5, gx + 3, y, gz - 4, 'dark_oak_planks'); v.box(gx - 1, y + 1, gz - 5, gx + 1, y + 1, gz - 5, 'dark_oak_planks'); v.set(gx, y + 2, gz - 5, S + 'esfera_quatro_estrelas'); [v.set(gx + a, y + 1, gz - 5, 'candle[candles=3,lit=true,waterlogged=false]') for a in (-3, 3)]; [v.set(gx + a, y + 2, gz - 5, 'red_candle[candles=1,lit=true,waterlogged=false]') for a in (-1, 1)]       # Grandpa's room: the four-star ball in its shrine
    bed(v, gx - 5, y, gz - 1, 'north', 'light_blue'); rug(v, gx - 1, gz - 1, gx + 3, gz + 2, y, 'red', 'yellow'); table(v, gx, gz, gx + 2, gz + 1, y); chair(v, gx + 1, y, gz + 2, 'north'); chair(v, gx + 1, y, gz - 1, 'south'); v.set(gx + 1, y + 1, gz, 'potted_dandelion'); v.set(gx + 5, y, gz - 3, 'chest[facing=west,type=single,waterlogged=false]'); wardrobe(v, gx + 5, y, gz + 1, 'west', 2, 'dark_oak'); door(v, gx - 1, y, gz + 6, 'south', 'warped_door'); door(v, gx, y, gz + 6, 'south', 'warped_door', 'right')
    v.box(gx - 5, y + 6, gz, gx + 5, y + 6, gz, 'dark_oak_log[axis=x]'); [hang(v, gx + a, y + 5, gz) for a in (-3, 3)]

def inteira():
    """Both houses, outside and inside, round 0, 0: what the places of the world take. The grid must hold all of it: until 2027-01-02 each place had
    its own, too narrow, and Grandpa Gohan's house came out cut in half, with the wing open and the tower without its top (Stark's print)."""
    from grid import Grid
    lo, hi = (-44, -3, -34), (36, 40, 34); g = Grid(lo, hi, 15); casa(g, 0); v = g.to_vox(); dentro(v, 0)
    fora = [k for k, s in v.b.items() if s and s != 'minecraft:air' and any(not lo[i] < k[i] < hi[i] for i in (0, 1, 2))]; assert not fora, fora[:5]
    return v

def monte(raio=170):
    L = Terra(raio, 128, 14, 78); g = L.g; X, Z = L.X, L.Z; h, ag, n1, n2, n3, w = chao(X, Z); H0 = 7; r = np.hypot(X, Z * 1.05) + n2 * 5; per = suave(50, 66, r); h = H0 + (h - H0) * per; alto = ag > 9; h = np.maximum(h, h * .5 + ag); h = np.floor(np.minimum(h, 112))
    q = np.pad(h, 1, mode='edge'); dv = np.maximum.reduce([np.abs(q[:-2, 1:-1] - h), np.abs(q[2:, 1:-1] - h), np.abs(q[1:-1, :-2] - h), np.abs(q[1:-1, 2:] - h)]); rocha = dv > 3; trilha = (np.abs(X - 1 - 7 * np.sin(np.maximum(0, Z - 18) * .06)) < 2.3 + n3 * .6) & (Z > 16) & (Z < 90)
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
    for x, z, s in ((-7, 17, 1.9), (9, 16, 2), (13, 12, 1.7), (16, 9, 1.6), (-19, 3, 2), (31, 8, 1.8)): ball(g, (x, y + s * .3, z), s, FO, 1.15); ball(g, (x + s, y, z + 1), s * .7, FC, 1.1)
    v = g.to_vox(); dentro(v, y)
    # the yard: the drum bath over the fire, the line with the washing, the vegetables, the wood
    bx, bz = 25, 13; v.set(bx, y, bz, 'campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]')
    for a, b in ((-1, -1), (1, -1), (-1, 1), (1, 1)): v.set(bx + a, y, bz + b, 'cobblestone')
    v.box(bx - 1, y + 1, bz - 1, bx + 1, y + 1, bz + 1, 'gray_concrete'); v.box(bx - 1, y + 2, bz - 1, bx + 1, y + 3, bz + 1, 'gray_concrete'); v.set(bx, y + 2, bz, 'water[level=0]'); v.set(bx, y + 3, bz, 'water[level=0]'); [v.set(bx + 2, y + i, bz + 1 - i, stairs('spruce_stairs', 'north')) or (v.set(bx + 2, y, bz + 1 - i, 'spruce_planks') if i else None) for i in range(2)]
    for x in (14, 23): v.box(x, y, 21, x, y + 3, 21, 'birch_fence')
    v.box(14, y + 4, 21, 23, y + 4, 21, 'birch_fence'); [v.box(x, y + 2, 21, x + 1, y + 3, 21, c) for x, c in ((15, 'orange_wool'), (18, 'blue_wool'), (21, 'white_wool'))]
    for i in range(9):
        for k in range(7): v.set(-29 + i, y - 1, 8 + k, 'water[level=0]' if i == 4 else 'farmland[moisture=7]'); v.b.pop((-29 + i, y, 8 + k), None); v.set(-29 + i, y, 8 + k, ('carrots[age=7]', 'potatoes[age=7]', 'wheat[age=7]')[k % 3]) if i != 4 else None
    for i in range(6): v.box(12 + i, y, -18, 12 + i, y + 2 - abs(i - 2) // 2, -16, 'spruce_log[axis=z]')
    v.set(20, y, -16, 'stripped_oak_log[axis=y]')
    return v, dict(tints=dict(grass=(150, 226, 88), foliage=(98, 176, 62), water=(74, 180, 232)))
