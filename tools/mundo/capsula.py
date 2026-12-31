"""Capsule Corporation as the anime draws it from above: the cream dome with a great bite taken out of the front, two storeys of
windows and a terrace in the bite, two round towers with dark green caps, blue bands down the sides, palms and pink paths round it.
Origin: middle of the dome, y 0 = first air over the ground, the front to the south. Player's scale: 48 blocks wide, 3 floors and a cellar."""
import math
import numpy as np
from ruido import S, h32
from grid import Grid
from arena_esferas import ball
from furni import stairs, slab, sofa, rug, hang, bed, door, pot, tv, bookshelf_wall, wardrobe, lamp_floor
from moveis import chair, table
CR, AZ, WH, VD = 'smooth_sandstone', 'light_blue_stained_glass', 'white_concrete', 'green_terracotta'
FO, FC = S + 'folhas_da_folha_cheia', S + 'folhas_da_folha_clara_cheia'
R, H, F2, F3, SUB = 24, 22, 8, 14, -10                             # floors: the block you stand on (the ground's is -1)
TA, TB = (-10, -4), (9, -9)                                        # the towers
LU, LP = 'lantern[hanging=false,waterlogged=false]', 'lantern[hanging=true,waterlogged=false]'

def casca(g):
    d = lambda X, Y, Z: np.sqrt((X - .5) ** 2 + (Z - .5) ** 2 + ((Y - .5) * R / H) ** 2); lo, hi = (-R - 2, 0, -R - 2), (R + 3, H + 2, R + 3); an = lambda X, Z: np.arctan2(X - .5, Z - .5)
    g.fill((-R, -1, -R), (R, -1, R), lambda X, Y, Z: np.hypot(X - .5, Z - .5) < R, 'birch_planks')
    g.fill(lo, hi, lambda X, Y, Z: d(X, Y, Z) < R, CR); g.fill(lo, hi, lambda X, Y, Z: d(X, Y, Z) < R - 1.5, 'air')
    g.fill(lo, hi, lambda X, Y, Z: (d(X, Y, Z) >= R - .2) & (d(X, Y, Z) < R + .75) & (np.abs(Y - .5) < 1), 'light_gray_concrete')                        # the foot
    # the bands of windows: three rows down the sides and the back, leaning with the wall
    g.fill(lo, hi, lambda X, Y, Z: (d(X, Y, Z) > R - 1.6) & (d(X, Y, Z) < R) & (((Y > 2) & (Y < 5)) | ((Y > 10) & (Y < 13)) | ((Y > 16) & (Y < 18))) & (np.abs(an(X, Z)) > .82) & (np.abs(((np.abs(an(X, Z)) * 16 / math.pi) % 1) - .5) < .36), AZ, 'solid')
    # the bite: from the terrace up, an oval as wide as the dome's face; two storeys of rooms look out of it, the upper one set back less
    boca = lambda X, Y: ((X - .5) / 16.5) ** 2 + ((Y - 8.6) / 8.6) ** 2 < 1
    fundo = lambda X, Y: np.where(Y < F3, 9, 10.5) - np.abs(X - .5) * .12
    g.fill((-18, F2 + 1, 5), (18, 20, R + 2), lambda X, Y, Z: boca(X, Y) & (Z > fundo(X, Y)) & (d(X, Y, Z) < R + 1), None)
    g.fill((-18, F2, 3), (18, 20, 14), lambda X, Y, Z: boca(X, Y) & (Z <= fundo(X, Y)) & (Z > fundo(X, Y) - 1.1) & (d(X, Y, Z) < R - .5), CR)
    g.fill((-18, F2, 5), (18, F2, R), lambda X, Y, Z: (d(X, Y, Z) < R) & (Z > 5), WH)
    g.fill((-18, F2 + 1, 3), (18, F2 + 4, 14), lambda X, Y, Z: boca(X, Y) & (Z <= fundo(X, Y)) & (Z > fundo(X, Y) - 1.1) & (np.abs(X - .5) < 14) & (np.abs(((X + 1.5) % 6) - 2) < 2), AZ, 'solid')                 # ground of the terrace: tall panes
    g.fill((-18, F3 + 1, 3), (18, F3 + 2, 14), lambda X, Y, Z: boca(X, Y) & (Z <= fundo(X, Y)) & (Z > fundo(X, Y) - 1.1) & (np.abs(X - .5) < 9.5) & (np.abs(((X + 1.5) % 6) - 2) < 2), AZ, 'solid')
    for x in (-15, -9, -3, 4, 10, 16): g.fill((x, F2 + 1, 5), (x, F3 + 1, 16), lambda X, Y, Z: boca(X, Y) & (Z > fundo(X, Y)) & (Z - fundo(X, Y) < .6 + (F3 + 1 - Y) * .34), CR)                          # the fins between them
    g.fill((-19, F3, 5), (19, F3, 14), lambda X, Y, Z: boca(X, Y) & (Z > 8 - np.abs(X) * .12) & (Z < 11.2 - np.abs(X) * .12), CR)
    par = lambda X, Y, Z: (Z > 8) & boca(X, Y) & (d(X, F2 + .5, Z) < R - .1) & (d(X, F2 + .5, Z) > R - 1.3)
    g.fill((-18, F2 + 1, 6), (18, F2 + 1, R), par, WH); g.fill((-18, F2 + 1, 6), (18, F2 + 1, R), lambda X, Y, Z: par(X, Y, Z) & (np.floor(X) % 4 != 0), 'iron_bars[east=true,north=false,south=false,waterlogged=false,west=true]')
    # under the terrace: the lettering and the glass entrance, set back
    g.fill((-9, 3, 16), (9, 7, R + 1), lambda X, Y, Z: (d(X, 3, Z) < R + 1.5) & (np.abs(X - .5) < 8) & (Z < 23), WH, 'air'); g.box(-7, 3, 23, 8, 6, 23, WH)
    for i in range(24): g.set(i % 12 - 5, 5 - i // 12, 23, S + 'letreiro_capsula[parte=%d]' % i)
    g.fill((-6, 0, 17), (6, 2, R + 2), lambda X, Y, Z: np.abs(X - .5) < 5.6, None); g.fill((-7, 0, 17), (7, 3, R + 2), lambda X, Y, Z: (np.abs(np.abs(X - .5) - 6) < .6) & (d(X, 0, Z) < R + 1), WH); g.box(-6, 0, 17, 6, 2, 17, AZ); g.box(-6, 3, 17, 6, 3, 23, WH)
    for x in (-3, 3): g.box(x, 0, 17, x, 2, 17, WH)
    g.box(-1, 0, 17, 1, 2, 17, WH); g.box(0, 0, 17, 1, 1, 17, None); g.box(-1, 0, 17, -1, 2, 17, WH); g.box(2, 0, 17, 2, 2, 17, WH); g.box(-5, -1, 18, 5, -1, R + 2, 'smooth_stone')
    # the towers
    for (tx, tz), alto in ((TA, 31), (TB, 29)):
        t = lambda X, Z: np.hypot(X - tx - .5, Z - tz - .5); a, b = (tx - 6, F3 + 1, tz - 6), (tx + 7, alto + 6, tz + 7)
        g.fill(a, (tx + 7, alto, tz + 7), lambda X, Y, Z: (t(X, Z) < 4.6) & (d(X, Y, Z) > R - 1.6), CR); g.fill(a, (tx + 7, alto - 1, tz + 7), lambda X, Y, Z: t(X, Z) < 3.5, 'air')
        g.fill(a, (tx + 7, alto - 2, tz + 7), lambda X, Y, Z: (t(X, Z) < 4.6) & (t(X, Z) >= 3.5) & (d(X, Y, Z) > R + 1) & (np.floor(Y - alto) % 3 != 2) & (np.abs(((np.arctan2(Z - tz - .5, X - tx - .5) * 3 / math.pi) % 1) - .5) < .37), AZ, 'solid')
        g.fill(a, b, lambda X, Y, Z: (Y > alto) & (t(X, Z) ** 2 + ((Y - alto - .6) * 1.02) ** 2 < 5.05 ** 2), VD); g.fill(a, b, lambda X, Y, Z: (Y > alto) & (t(X, Z) ** 2 + ((Y - alto - .6) * 1.02) ** 2 < 3.8 ** 2), 'air')
    g.fill((TB[0] - 5, 26, TB[1] - 5), (TB[0] + 5, 26, TB[1] + 5), lambda X, Y, Z: np.hypot(X - TB[0] - .5, Z - TB[1] - .5) < 3.5, 'birch_planks')

def dentro(v):
    B = v.box; ins = lambda y, f=1.6: math.sqrt(max(0, R * R - ((y + .5) * R / H) ** 2)) - f
    def piso(y, mat, r, fora=lambda x, z: False):
        for x in range(-R, R + 1):
            for z in range(-R, R + 1):
                if math.hypot(x, z) < r and not fora(x, z): v.set(x, y, z, mat)
    boca2 = lambda x, z: z > 8 - abs(x) * .12 and abs(x) < 16
    poco = lambda x, z: math.hypot(x, z) < 6.3
    piso(F2, 'birch_planks', ins(F2), lambda x, z: poco(x, z) or z > 4 and v.get(x, F2, z) == 'minecraft:' + WH); piso(F3, 'birch_planks', ins(F3), lambda x, z: boca2(x, z))
    for x in range(-R, R + 1):                                                                                      # floors: pale tiles below, a rib of light wood round the atrium
        for z in range(-R, 17):
            if math.hypot(x, z) < R - 1.6 and v.get(x, -1, z): v.set(x, -1, z, 'grass_block' if math.hypot(x, z) < 5.6 else 'smooth_quartz' if math.hypot(x, z) < 6.6 else 'calcite' if (x // 2 + z // 2) % 2 else 'white_concrete')
    par = lambda y, x0, z0, x1, z1, mat='white_concrete', topo=None: [v.set(x, q, z, mat) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1) for q in range(y, topo or y + 5) if math.hypot(x, z) < ins(q) + .3]
    # ---- ground floor: hall and desk to the south, atrium in the middle, living room west, kitchen east, the workshop north
    door(v, 0, 0, 17, 'south', 'birch_door'); door(v, 1, 0, 17, 'south', 'birch_door', 'right')
    par(0, -21, -11, 21, -11, topo=F2); [B(x, 0, -11, x + 1, 2, -11, 'air') for x in (-9, 8)]; [v.set(x + i, 3, -11, 'light_blue_concrete') for x in (-9, 8) for i in (0, 1)]
    B(-6, 0, 11, -6, 0, 14, 'smooth_quartz'); B(-6, 0, 11, -3, 0, 11, 'smooth_quartz'); v.set(-6, 1, 14, LU); v.set(-3, 1, 11, 'potted_pink_tulip'); chair(v, -5, 0, 13, 'west', 'cadeira_de_metal'); rug(v, -1, 8, 2, 15, 0, 'light_blue', 'white')
    for x, f in ((6, 'west'),): sofa(v, x, 0, 13, f, 3, 'quartz_stairs', 'birch_trapdoor')
    pot(v, 5, 0, 10, 'azalea_bush'); pot(v, 6, 0, 15, 'fern')
    for x, y, z in ((0, 0, 0),): B(x, 0, z, x, 5, z, 'oak_log[axis=y]')
    for a in range(5): q = a * 1.257; [v.set(round(math.cos(q) * 2.4) + i, 7 + j + a % 2, round(math.sin(q) * 2.4) + k, FO) for i in range(-2, 3) for j in range(-1, 2) for k in range(-2, 3) if i * i + 2 * j * j + k * k < 6 and v.get(round(math.cos(q) * 2.4) + i, 7 + j + a % 2, round(math.sin(q) * 2.4) + k) in (None, 'minecraft:air')]
    [v.set(i, 9 + j, k, FC) for i in range(-2, 3) for j in range(0, 3) for k in range(-2, 3) if i * i + j * j * 2 + k * k < 6]; B(0, 6, 0, 0, 8, 0, 'oak_log[axis=y]')
    for x in range(2, 5):
        for z in range(-3, 1):
            if math.hypot(x, z) < 5: v.set(x, -1, z, 'water[level=0]')
    for i in range(-5, 6):
        for k in range(-5, 6):
            if math.hypot(i, k) < 5.4 and v.get(i, -1, k) == 'minecraft:grass_block' and (i or k) and h32(i, k, 9) < .42: v.set(i, 0, k, ('short_grass', 'pink_tulip', 'oxeye_daisy', 'fern', 'dandelion')[int(h32(i, k, 10) * 5)])
    rug(v, -18, -3, -11, 5, 0, 'orange', 'white'); tv(v, -16, 0, -5, 'south', 4); sofa(v, -16, 0, 4, 'north', 4, 'quartz_stairs', 'birch_trapdoor'); table(v, -16, 0, -14, 1, 0); v.set(-15, 1, 0, 'potted_allium'); sofa(v, -11, 0, 0, 'west', 2, 'quartz_stairs', 'birch_trapdoor'); lamp_floor(v, -10, 0, 5); lamp_floor(v, -19, 0, -6); bookshelf_wall(v, -18, -10, -13, -10, 0, 2)
    pot(v, -20, 0, 3, 'bamboo')
    for z in range(-10, 5): v.set(20 if abs(z) < 6 else 19, 0, z, ('barrel[facing=west,open=false]', 'smooth_quartz')[z % 2])
    v.set(20, 0, -1, 'smoker[facing=west,lit=false]'); v.set(20, 0, 0, 'smoker[facing=west,lit=false]'); v.set(20, 0, 3, 'water_cauldron[level=3]'); v.set(20, 1, 2, 'potted_fern'); v.set(20, 1, -3, 'cake[bites=0]'); B(16, 0, -10, 17, 2, -10, 'quartz_block'); v.set(16, 1, -9, 'lever[face=wall,facing=south,powered=false]')
    table(v, 12, -3, 14, 1, 0); [chair(v, 11, 0, z, 'east') for z in (-3, -1, 1)]; [chair(v, 15, 0, z, 'west') for z in (-3, -1, 1)]; v.set(13, 1, -1, 'potted_red_tulip'); v.set(13, 1, 1, 'candle[candles=3,lit=false,waterlogged=false]')
    for x, z in ((-14, 0), (13, -1), (0, 11), (-14, -8), (13, -8), (-10, 11), (10, 11)): hang(v, x, F2 - 3, z, 1)
    # the workshop: benches, the shelves of capsules, a machine on the lift
    for x in range(-12, 13): v.set(x, 0, -20 if abs(x) < 8 else -18, ('smithing_table', 'barrel[facing=south,open=false]', 'crafting_table', 'smooth_quartz')[x % 4]) if abs(x) not in (8,) else None
    for x in (-10, -6, 6, 10): v.set(x, 1, -20 if abs(x) < 8 else -18, 'potted_cactus' if x == -6 else 'brewing_stand[has_bottle_0=true,has_bottle_1=true,has_bottle_2=false]' if x == 6 else LU)
    for x in range(-4, 5): v.set(x, 1, -20, 'chiseled_bookshelf[facing=south,' + ','.join('slot_%d_occupied=%s' % (i, 'true' if (x + i) % 2 else 'false') for i in range(6)) + ']'); v.set(x, 2, -20, 'light_blue_stained_glass')
    B(9, 0, -16, 12, 0, -14, 'yellow_concrete'); B(10, 0, -15, 11, 1, -15, 'iron_block'); v.set(10, 1, -15, 'redstone_lamp[lit=true]'); v.set(9, 1, -15, 'end_rod[facing=west]')
    for x in (-10, 0, 10): hang(v, x, F2 - 2, -15, 1)
    # ---- stairs: up along the north side of the atrium, then back west to the bedrooms; down from the workshop
    for i in range(9):
        for z in (-9, -8):
            [v.set(-4 + i, q, z, 'air') for q in range(i + 1, F2 + 5) if not (q == F2 and i < 2)]; v.set(-4 + i, i, z, stairs('birch_stairs', 'east')); [v.set(-4 + i, q, z, 'birch_planks') for q in range(i)]
    for i in range(6):
        for z in (-13, -12): [v.set(4 - i, q, z, 'air') for q in range(F2 + 2 + i, F3 + 4) if not (q == F3 and i < 1)]; v.set(4 - i, F2 + 1 + i, z, stairs('birch_stairs', 'west')); [v.set(4 - i, q, z, 'birch_planks') for q in range(F2 + 1, F2 + 1 + i)]
    cerca = lambda x, y, z: v.set(x, y, z, 'birch_fence')
    for x in range(-R, R):
        for z in range(-R, R):
            if 6.3 <= math.hypot(x, z) < 7.3 and v.get(x, F2, z) == 'minecraft:birch_planks': cerca(x, F2 + 1, z)
    for x in range(-2, 5): cerca(x, F2 + 1, -10); cerca(x, F2 + 1, -7)
    for x in range(-1, 5): cerca(x, F3 + 1, -11); cerca(x, F3 + 1, -14)
    [cerca(5, F3 + 1, z) for z in (-14, -13, -12, -11)]; [cerca(-3, F2 + 1, z) for z in (-10, -9, -8, -7)]
    # ---- second floor: Bulma's studio west, the guests' room and the bath east
    y = F2 + 1
    par(y, -10, -14, -10, 7, topo=F3); par(y, 10, -14, 10, 7, topo=F3); [(B(x, y, 1, x, y + 1, 1, 'air'), v.set(x, y + 2, 1, 'light_blue_concrete'), door(v, x, y, 1, f, 'birch_door')) for x, f in ((-10, 'west'), (10, 'east'))]
    table(v, -15, -4, -13, -3, y); chair(v, -14, y, -2, 'north', 'cadeira_de_metal'); v.set(-14, y + 1, -4, S + 'televisao[facing=south]'); v.set(-13, y + 1, -4, 'potted_fern'); bookshelf_wall(v, -16, -8, -12, -8, y, y + 2); rug(v, -16, 0, -12, 4, y, 'light_blue', 'blue'); sofa(v, -15, y, 5, 'north', 3, 'quartz_stairs', 'birch_trapdoor'); v.set(-11, y, -5, 'crafting_table'); v.set(-11, y, -6, 'chest[facing=east,type=single,waterlogged=false]'); hang(v, -14, F3 - 2, 0)
    par(y, 11, -3, 20, -3, topo=F3); bed(v, 17, y, 1, 'east', 'light_blue'); bed(v, 17, y, 3, 'east', 'light_blue'); v.box(18, y, 1, 18, y, 3, 'birch_planks'); v.set(17, y, 2, 'barrel[facing=up,open=false]'); v.set(17, y + 1, 2, LU); wardrobe(v, 13, y, -2, 'south', 2, 'birch'); rug(v, 12, 0, 15, 4, y, 'white', 'light_blue'); pot(v, 12, y, 6, 'azalea_bush'); hang(v, 14, F3 - 2, 2)
    B(10, y, -6, 10, y + 1, -6, 'air'); door(v, 10, y, -6, 'east', 'birch_door'); rug(v, 11, -11, 13, -5, y, 'light_blue', 'white')
    B(14, y, -9, 16, y, -7, 'smooth_quartz'); B(15, y, -8, 15, y, -8, 'water[level=0]'); v.set(12, y, -10, 'water_cauldron[level=3]'); v.set(12, y, -4, 'smooth_quartz'); v.set(12, y + 1, -4, 'potted_pink_tulip'); hang(v, 13, F3 - 2, -7)
    door(v, 0, y, 8, 'south', 'birch_door'); v.set(0, y + 2, 8, AZ)
    for x, z in ((-7, 5), (7, 5), (-7, -5), (7, -5)): v.set(x, F3 - 1, z, LP)
    for x, z in ((-8, 14), (8, 14)): table(v, x, z, x + 1, z + 1, y, 'mesa_de_cerejeira'); chair(v, x, y, z + 2, 'north', 'cadeira_de_cerejeira'); chair(v, x + 1, y, z - 1, 'south', 'cadeira_de_cerejeira')
    v.set(-8, y + 1, 14, 'potted_dandelion'); [pot(v, x, y, 12, 'azalea_bush') for x in (-12, 12)]
    # ---- third floor: Vegeta and Bulma west, Trunks east
    y = F3 + 1
    par(y, -4, -9, -4, 7, topo=H); par(y, 5, -9, 5, 7, topo=H); [(door(v, x, y, 2, f, 'birch_door')) for x, f in ((-4, 'west'), (5, 'east'))]
    bed(v, -9, y, 3, 'west', 'blue'); bed(v, -9, y, 4, 'west', 'blue'); v.box(-10, y, 2, -10, y, 5, 'birch_planks'); [v.set(-9, y, z, 'barrel[facing=up,open=false]') for z in (2, 5)]; v.set(-9, y + 1, 2, LU); rug(v, -7, 1, -5, 5, y, 'purple', 'light_blue'); v.set(-6, y, 6, 'chest[facing=north,type=single,waterlogged=false]')
    bed(v, 10, y, 2, 'east', 'purple'); v.set(11, y, 2, 'birch_planks'); v.set(10, y, 3, 'barrel[facing=up,open=false]'); v.set(10, y + 1, 3, LU); rug(v, 7, 0, 9, 4, y, 'yellow', 'orange'); table(v, 7, -3, 8, -3, y); chair(v, 7, y, -2, 'north'); v.set(8, y + 1, -3, 'potted_blue_orchid'); bookshelf_wall(v, 6, -5, 6, -4, y, y + 1, facing='east')
    rug(v, -2, -7, 3, 5, y, 'white', 'light_blue'); hang(v, 0, H - 4, 0, 1); hang(v, -7, H - 5, 3); hang(v, 8, H - 5, 2)
    for (tx, tz), alto in ((TA, 31), (TB, 29)):                                                                      # the towers: a ladder inside each, a lookout on top
        zz = tz - 3
        for q in range(F3 + 1, alto - 4): v.set(tx, q, zz, 'ladder[facing=south,waterlogged=false]'); v.set(tx, q, zz - 1, CR)
        for x in range(-4, 5):
            for z in range(-4, 5):
                if math.hypot(x, z) < 3.5 and not (x == 0 and z == -3): v.set(tx + x, alto - 5, tz + z, 'birch_planks')
        v.set(tx, alto - 2, tz, LP); [v.set(tx, q, tz, 'chain[axis=y,waterlogged=false]') for q in range(alto - 1, alto + 4)]
    x, z = TA; v.set(x + 2, 27, z + 1, 'chest[facing=west,type=single,waterlogged=false]'); v.set(x - 2, 27, z + 1, 'enchanting_table'); chair(v, x - 1, 27, z + 1, 'west')
    # ---- the cellar: Vegeta's gravity room
    for i in range(9):
        for z in (-14, -13): [v.set(4 - i, q, z, 'air') for q in range(-1 - i, 2 if i else 1) if q < 0 or i == 0]; v.set(4 - i, -1 - i, z, stairs('polished_andesite_stairs', 'east')); v.set(4 - i, -2 - i, z, 'polished_andesite'); [v.set(4 - i, q, w, 'polished_andesite') for q in range(-2 - i, -1) for w in (-15, -12)]
    B(-5, SUB + 5, -15, -5, -2, -12, 'polished_andesite'); B(-9, SUB, -15, -5, SUB + 5, -9, 'polished_andesite'); B(-8, SUB + 1, -14, -5, SUB + 4, -10, 'air'); B(-8, SUB + 1, -9, -5, SUB + 3, -9, 'air')
    for x in range(-13, 14):
        for z in range(-13, 14):
            r = math.hypot(x, z)
            if r < 12.4:
                for q in range(SUB, -1):
                    casc = r >= 11.3 or q in (SUB, -2)
                    if casc and v.get(x, q, z) == 'minecraft:air' and q > SUB: continue
                    m = 'air' if not casc else 'red_stained_glass' if r >= 11.3 and q in (SUB + 3, SUB + 4) and (math.atan2(z, x) * 12 / math.pi) % 1 < .7 else 'white_concrete' if q > SUB else 'red_concrete' if abs(r - 7) < .5 or r < 2 else 'light_gray_concrete' if (x % 3 == 0 or z % 3 == 0) else 'smooth_stone'
                    v.set(x, q, z, m)
            elif r < 13.4: [v.set(x, q, z, 'redstone_lamp[lit=true]') for q in (SUB + 3, SUB + 4) if v.get(x, q, z) in (None, 'minecraft:' + 'polished_andesite')]
    B(-8, SUB + 1, -10, -5, SUB + 3, -8, 'air'); B(-1, SUB + 1, -1, 1, SUB + 1, 1, 'light_gray_concrete'); B(0, SUB + 2, 0, 0, -3, 0, 'iron_block'); [v.set(a, SUB + 3, b, 'redstone_lamp[lit=true]') for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))]
    [v.set(a, -3, b, LP) for a, b in ((6, 6), (-6, 6), (6, -6), (-6, -6))]; v.set(8, SUB + 1, 5, 'anvil[facing=north]'); v.set(-8, SUB + 1, 5, 'barrel[facing=up,open=false]'); v.set(-9, SUB + 1, 3, 'chest[facing=east,type=single,waterlogged=false]'); [(v.set(x, SUB + 1, 9, 'hay_block[axis=y]'), v.set(x, SUB + 2, 9, 'target[power=0]')) for x in (-3, 3)]

def maquina(v, x, y, z):
    """Trunks's time machine on the lawn: an egg on four legs under a glass bell."""
    for a in range(-3, 4):
        for b in range(-3, 4):
            for q in range(0, 7):
                d = (a / 2.7) ** 2 + (b / 2.7) ** 2 + ((q - 2.4) / 3.4) ** 2
                if d < 1: v.set(x + a, y + 1 + q, z + b, 'light_blue_stained_glass' if q > 2 and d > .5 else 'air' if q > 2 else 'yellow_concrete' if q != 1 else 'gray_concrete')
    v.set(x, y + 4, z, S + 'cadeira_de_metal[facing=south]')
    for a, b in ((-3, -3), (3, -3), (-3, 3), (3, 3)): v.set(x + a, y, z + b, 'gray_concrete'); v.set(x + a, y + 1, z + b, 'light_gray_concrete'); v.set(x + a - (a > 0) + (a < 0), y + 2, z + b - (b > 0) + (b < 0), 'light_gray_concrete')

def capsula():
    g = Grid((-28, -12, -28), (28, 40, 28), 5); casca(g); v = g.to_vox(); dentro(v); return v
