"""The Kame House out in the world, at the size and with the face of the arena Stark loves (arenas/arena_esferas.ilha), but a real house:
door that opens, three floors furnished, the staircase, the secret basement. Origin: middle of the house's ground, y = 0 is the grass."""
import math
import numpy as np
from ruido import Terra, onda, suave, h32
from arena_esferas import ball, boulder, palm, write, core_solid
from furni import stairs, slab, trapdoor, sofa, chair, table, rug, lamp_floor, hang, bed, door, pot, bookshelf_wall, tv, wardrobe, along
S = 'soulsbattlegrounds:'
PK, RD, WH = 'cherry_planks', 'red_concrete', 'smooth_quartz'
W, D, Z1, MURO, PITCH = 19, 34, 10, 14, 1.32
Z0 = Z1 - D; CUME = MURO + int(W * PITCH) + 1
A1, A2, A3 = 1, 11, 21                       # the floors: you walk one above them

def casca(g):
    """Everything seen from outside."""
    g.box(-W, 0, Z0, W, 0, Z1, 'stone'); g.box(-W, 1, Z0, W, 1, Z1, WH)
    dentro = lambda X, Y, Z: (np.abs(X - .5) < W - .9) & (np.abs(X - .5) < (CUME - 2 - Y) / PITCH) & (Z > Z0 + 1) & (Z < Z1)
    g.fill((-W, 2, Z0), (W, CUME, Z1), lambda X, Y, Z: (np.abs(X - .5) < np.minimum(W + .6, (CUME - Y) / PITCH + .4)) & ~dentro(X, Y, Z), PK)
    for x in (-W, W):
        for z in (Z0, Z1): g.box(x, 2, z, x, MURO, z, WH)
    for z in range(Z0 - 2, Z1 + 4):
        for k in range(W + 4):
            y = MURO + int((W - k) * PITCH) + 1; y2 = MURO + int((W - k + 1) * PITCH) + 1
            for s in (-1, 1): g.box(s * k, y, z, s * k, max(y, y2 - 1) + 1, z, RD if z not in (Z0 - 2, Z1 + 3) else 'red_wool')
    # the front: the big window with its shutters, the door under its own roof, the name
    def janela(x0, x1, y0, y1, fz, fora, persiana=True):
        g.box(x0 - 1, y0 - 1, fz, x1 + 1, y1 + 1, fz, WH); g.box(x0, y0, fz, x1, y1, fz, 'light_blue_stained_glass'); m = (x0 + x1) // 2
        if x1 - x0 > 2: g.box(m, y0, fz, m, y1, fz, WH)
        if persiana:
            for u in (x0 - 5, x1 + 2): g.box(u, y0 - 1, fz + fora, u + 3, y1 + 1, fz + fora, WH); [g.box(u + 1, y, fz + fora, u + 2, y, fz + fora, 'light_gray_concrete') for y in range(y0, y1 + 1, 2)]
    janela(-10, -4, 4, 8, Z1, 1); janela(-10, -4, 4, 8, Z0, -1); janela(5, 11, 14, 18, Z0, -1); janela(-11, -7, 14, 18, Z0, -1, False); janela(-2, 2, 24, 28, Z0, -1, False)
    dx = 12; g.box(dx - 4, 2, Z1, dx + 4, 9, Z1, WH); g.box(dx - 3, 2, Z1, dx + 3, 8, Z1, 'green_terracotta'); g.box(dx - 2, 5, Z1, dx + 2, 7, Z1, 'cyan_stained_glass'); g.box(dx - 2, 2, Z1, dx - 2, 4, Z1, 'cyan_stained_glass'); g.box(dx + 2, 2, Z1, dx + 2, 4, Z1, 'cyan_stained_glass'); g.box(dx - 1, 4, Z1, dx + 1, 4, Z1, 'green_terracotta'); g.box(dx + 1, 2, Z1, dx + 1, 3, Z1, 'green_terracotta')
    g.box(dx - 7, 1, Z1 + 1, dx + 7, 1, Z1 + 8, WH); g.box(dx - 3, 1, Z1 + 9, dx + 3, 1, Z1 + 9, 'smooth_quartz_slab[type=bottom,waterlogged=false]')
    for u in (dx - 7, dx + 7): g.box(u, 2, Z1 + 8, u, 12, Z1 + 8, 'quartz_pillar'); g.box(u, 4, Z1 + 1, u, 4, Z1 + 7, WH); [g.box(u, 2, q, u, 3, q, WH) for q in range(Z1 + 2, Z1 + 8, 2)]
    for k in range(5): g.box(dx - 8, 17 - k, Z1 + 1 + k * 2, dx + 8, 17 - k, Z1 + 2 + k * 2, RD)
    g.box(dx - 7, 13, Z1 + 8, dx + 7, 13, Z1 + 8, WH)
    tinta = lambda u, v: g.set(u, v, Z1, RD); write(tinta, 'KAME', -8, 28); write(tinta, 'HOUSE', -9, 21)
    # side windows, two rows
    for x, f in ((-W, -1), (W, 1)):
        for z in ((-20, -13) if f < 0 else (-20, -11, -2)):
            for y in (4,): g.box(x, y - 1, z - 2, x, y + 4, z + 2, WH); g.box(x, y, z - 1, x, y + 3, z + 1, 'light_blue_stained_glass')
    # the dormer (it looks west) and the bay window under it
    mz = Z1 - 16
    for i in range(8, 22):
        for dz in range(-5, 6):
            y1 = 29 - abs(dz); y0 = MURO + int((W - i) * PITCH) + 2
            if i <= 17 and y1 > y0 and (i == 17 or abs(dz) == 5): g.box(-i, y0, mz + dz, -i, y1 - 1, mz + dz, PK)
            if i <= 19 and y1 >= y0 - 1: g.box(-i, y1, mz + dz, -i, y1 + 1, mz + dz, RD); g.set(-i, y1, mz + dz, 'birch_planks') if i < 17 else None
            if i < 17 and abs(dz) == 5: g.box(-i, max(22, math.ceil(CUME - 2 - i * PITCH)), mz + dz, -i, y0, mz + dz, 'birch_planks')
            if i < 17 and abs(dz) < 5: g.box(-i, 22, mz + dz, -i, y1 - 1, mz + dz, None)          # its room opens into the attic
    g.box(-17, 21, mz - 4, -9, 21, mz + 4, 'birch_planks'); g.box(-17, 21, mz - 2, -17, 26, mz + 2, WH); g.box(-17, 22, mz - 1, -17, 25, mz + 1, 'light_blue_stained_glass')
    g.box(-W - 2, 3, mz - 5, -W - 1, 9, mz + 5, WH); g.box(-W - 2, 4, mz - 4, -W - 2, 8, mz + 4, 'light_blue_stained_glass'); [g.box(-W - 2, 4, mz + q, -W - 2, 8, mz + q, WH) for q in (-2, 2)]; g.box(-W - 2, 1, mz - 4, -W - 1, 2, mz + 4, PK)
    g.box(-W, 4, mz - 4, -W, 8, mz + 4, None); g.box(-W - 1, 4, mz - 4, -W - 1, 8, mz + 4, None)
    g.box(0, CUME + 2, Z1 + 2, 0, CUME + 6, Z1 + 2, 'quartz_pillar'); g.box(-2, CUME + 4, Z1 + 2, 2, CUME + 4, Z1 + 2, WH)
    for u, v in ((-2, 9), (-2, 8), (-1, 8), (-1, 7), (0, 7), (1, 7), (1, 8), (2, 8), (2, 9), (0, 8), (3, 9), (-3, 9)): g.set(u, CUME + v, Z1 + 2, WH)

def dentro(v):
    """The rooms. Ground floor: living room, kitchen, bathroom, hall. Middle: Kame, Lunch, the pupils. Attic: the training loft."""
    B = lambda *a: v.box(*a)
    B(-W + 1, A1, Z0 + 1, W - 1, A1, Z1 - 1, 'oak_planks'); B(-W + 1, A2, Z0 + 1, W - 1, A2, Z1 - 1, 'birch_planks')
    m = int((CUME - 2 - A3) / PITCH); B(-m, A3, Z0 + 1, m, A3, Z1 - 1, 'birch_planks')
    for y, q in ((A2 - 1, W - 1), (A3 - 1, int((CUME - 2 - A3) / PITCH) + 1)):                                 # beams under each ceiling
        for z in range(Z0 + 5, Z1 - 2, 7): B(-q, y, z, q, y, z, 'stripped_spruce_log[axis=x]')
    def parede(x0, z0, x1, z1, y0, y1, b='birch_planks'):
        B(x0, y0, z0, x1, y1, z1, b)
        for y, c in ((y0, 'stripped_cherry_log[axis=y]'),): B(x0, y, z0, x1, y, z1, c)
    def vao(x, z, y, eixo, facing):                                                                              # a doorway with its door
        for q in (-1, 1): a = (x + q, z) if eixo == 'x' else (x, z + q); B(a[0], y, a[1], a[0], y + 2, a[1], 'stripped_cherry_log[axis=y]')
        v.set(x, y + 2, z, 'stripped_cherry_log[axis=%s]' % eixo); door(v, x, y, z, facing, 'cherry_door')
    # ---- ground floor
    y = A1 + 1; alto = A2 - 1
    door(v, 11, y, Z1, 'south', 'birch_door'); door(v, 12, y, Z1, 'south', 'birch_door', 'right')
    parede(4, -9, 4, 1, y, alto); B(4, y, -3, 4, y + 5, 0, 'air'); parede(5, -9, W - 1, -9, y, alto); vao(9, -9, y, 'x', 'north')
    # living room: the sofa and the armchair round the television, the low table, the bay window's bench
    rug(v, -15, -3, -4, 7, y, 'yellow', 'orange'); tv(v, -8, y, -5, 'south', 3); v.set(-7, y, -5, v.get(-7, y, -5)); lamp_floor(v, -3, y, -5); pot(v, -11, y, -5, 'bamboo')
    sofa(v, -6, y, 4, 'north', 5, 'crimson_stairs', 'crimson_trapdoor'); sofa(v, -14, y, 0, 'east', 2, 'crimson_stairs', 'crimson_trapdoor'); table(v, -10, 0, -7, 1, y, 'birch_slab', 'birch_fence')
    for z in range(-10, -1): v.set(-W - 1, 4 - 1, z, slab('birch_slab', 'top')) if v.get(-W - 1, 4, z) in (None, 'minecraft:air') else None
    for z in range(-9, -2): v.set(-W + 1, y, z, stairs('birch_stairs', 'west'))
    bookshelf_wall(v, 3, 2, 3, 8, y, y + 2, facing='west'); v.set(3, y + 3, 4, 'potted_red_tulip'); v.set(3, y + 3, 7, 'turtle_egg[eggs=3,hatch=0]')
    for x in (-10, -5): hang(v, x, alto - 2, 2, 1)
    # kitchen: the counter under the back window, stove, fridge, the round of chairs
    for x in range(-W + 1, 4):
        for z in range(Z0 + 1, -11): v.set(x, A1, z, 'calcite' if (x + z) % 2 else 'polished_andesite')
    for i, x in enumerate(range(-15, 1)):
        v.set(x, y, Z0 + 1, ('barrel[facing=south,open=false]', 'stripped_spruce_wood[axis=y]', 'smoker[facing=south,lit=false]', 'water_cauldron[level=3]')[2 if x in (-3, -2) else 3 if x == -7 else i % 2])
        if x < -11 or x > -3 or x % 4 == 0:
            if x not in (-3, -2): v.set(x, y + 1, Z0 + 1, {0: 'potted_fern', 1: 'candle[candles=3,lit=false,waterlogged=false]', 2: 'decorated_pot[cracked=false,facing=south,waterlogged=false]'}.get(i % 5, 'air'))
    for x in (-15, -14, -13, -12, -2, -1, 0): v.set(x, y + 4, Z0 + 1, 'barrel[facing=south,open=false]')
    B(-3, y + 3, Z0 + 1, -2, alto, Z0 + 1, 'smooth_stone'); B(-3, y + 2, Z0 + 1, -2, y + 2, Z0 + 1, slab('smooth_stone_slab', 'top'))
    B(2, y, Z0 + 1, 3, y + 3, Z0 + 1, 'quartz_block'); v.set(2, y + 1, Z0 + 2, 'lever[face=wall,facing=south,powered=false]'); v.set(2, y + 3, Z0 + 2, 'lever[face=wall,facing=south,powered=false]')
    table(v, -10, -17, -5, -15, y, 'spruce_slab', 'spruce_fence')
    for x in (-9, -7, -6): chair(v, x, y, -18, 'south', 'birch_stairs'); chair(v, x, y, -14, 'north', 'birch_stairs')
    v.set(-8, y + 1, -16, 'cake[bites=2]'); v.set(-6, y + 1, -16, 'candle[candles=2,lit=false,waterlogged=false]'); hang(v, -7, alto - 3, -16, 2); hang(v, 0, alto - 1, -16)
    B(-W + 1, y, -13, 3, y, -13, 'air'); [B(x, y, -11, x, y, -11, 'stripped_cherry_log[axis=y]') for x in range(-18, -12)]; [v.set(x, y + 1, -11, slab('birch_slab')) for x in range(-18, -12)]
    # bathroom: the sunken tub, basin and mirror, the toilet
    for x in range(5, W):
        for z in range(Z0 + 1, -9): v.set(x, A1, z, 'light_blue_concrete' if (x // 2 + z // 2) % 2 else 'white_concrete')
    parede(4, Z0 + 1, 4, -10, y, alto, 'cherry_planks'); B(4, y + 2, Z0 + 1, 4, y + 3, -10, 'white_concrete')
    B(12, y, -22, 17, y, -17, 'smooth_quartz'); B(13, y, -21, 16, y, -18, 'water[level=0]'); B(11, y, -21, 11, y, -18, stairs('smooth_quartz_stairs', 'east'))
    for x, h in ((6, 1), (7, 1), (8, 1)): v.set(x, y, Z0 + 1, 'water_cauldron[level=3]' if x == 7 else 'smooth_quartz'); v.set(x, y + 2, Z0 + 1, 'light_blue_stained_glass')
    v.set(16, y, -11, stairs('quartz_stairs', 'east')); v.set(17, y, -11, 'smooth_quartz'); rug(v, 7, -18, 9, -15, y, 'light_blue', 'white'); hang(v, 11, alto - 1, -15); v.set(6, y, -10, 'barrel[facing=up,open=false]'); v.set(6, y + 1, -10, 'potted_azalea_bush')
    # hall: bench, coat stand, the trapdoor to the basement, the great staircase along the east wall
    rug(v, 10, 5, 13, 8, y, 'red', 'red'); v.set(6, y, 8, 'potted_cactus'); v.set(5, y, 8, 'spruce_planks'); [chair(v, 5, y, z, 'east', 'spruce_stairs') for z in (4, 5, 6)]
    for i in range(10):
        for x in (15, 16, 17):
            v.set(x, y + i, 4 - i, stairs('spruce_stairs', 'north')); B(x, y, 4 - i, x, y + i - 1, 4 - i, 'spruce_planks') if i else None
        if i > 0: v.set(14, y + i, 4 - i, 'spruce_fence'); v.set(14, y + i + 1, 4 - i, 'spruce_fence') if i < 9 else None; B(14, y, 4 - i, 14, y + i - 1, 4 - i, 'birch_planks')
        B(15, max(A2, y + i + 1), 4 - i, 17, max(A2, y + i + 4), 4 - i, 'air')
        B(15, A2 - 1, 4 - i, 17, A2, 4 - i, 'air') if i < 9 else None
    for i in range(10): [v.set(x, y + i, 4 - i, stairs('spruce_stairs', 'north')) for x in (15, 16, 17)]
    v.set(8, A1, 1, trapdoor('spruce_trapdoor', 'west', 'top')); hang(v, 9, alto - 2, 3, 1); hang(v, 9, alto - 1, -5)
    # ---- the middle floor
    y = A2 + 1; alto = A3 - 1; hw = lambda q: int((CUME - 2 - q) / PITCH)
    [v.set(14, y, z, 'spruce_fence') for z in range(-4, 5)]; [v.set(x, y, 5, 'spruce_fence') for x in range(14, 18)]
    for z0, z1 in ((-7, -7),):
        for q in range(y, alto + 1): B(-hw(q), q, -7, 7, q, -7, 'cherry_planks')
    for q in range(y, alto + 1): B(7, q, Z0 + 1, 7, q, Z1 - 1, 'cherry_planks'); B(-3, q, -6, -3, q, Z1 - 1, 'cherry_planks')
    vao(7, -12, y, 'z', 'west'); vao(7, -2, y, 'z', 'west'); vao(-3, -4, y, 'z', 'west')
    # Kame's room, in the front: bed, television, the magazines
    bed(v, 1, y, 8, 'south', 'red'); bed(v, 2, y, 8, 'south', 'red'); v.set(0, y, 8, 'barrel[facing=up,open=false]'); v.set(0, y + 1, 8, 'lantern[hanging=false,waterlogged=false]'); v.set(3, y, 8, 'chest[facing=north,type=single,waterlogged=false]')
    tv(v, 2, y, -6, 'south', 2); rug(v, -1, 0, 5, 5, y, 'orange', 'red'); bookshelf_wall(v, 6, 2, 6, 8, y, y + 1, facing='west'); sofa(v, 2, y, -2, 'north', 2); hang(v, 2, alto - 2, 2, 1); hang(v, 2, alto - 1, 7); hang(v, 4, alto - 1, -4)
    # Lunch's room: pink, the wardrobe where the guns hide
    bed(v, -10, y, 8, 'south', 'pink'); v.set(-9, y, 8, 'barrel[facing=up,open=false]'); v.set(-9, y + 1, 8, 'potted_pink_tulip'); wardrobe(v, -6, y, -6, 'south', 3, 'cherry'); rug(v, -12, 0, -6, 5, y, 'pink', 'white'); v.set(-5, y, 8, 'cherry_planks'); v.set(-5, y + 1, 8, 'flower_pot'); v.set(-5, y + 2, 9, 'light_blue_stained_glass'); chair(v, -5, y, 7, 'south', 'cherry_stairs'); hang(v, -9, alto - 2, 2, 1); hang(v, -7, alto - 1, 7); hang(v, -7, alto - 1, -3)
    # the pupils' room: futons, shells, the weights
    for i, x in enumerate((-12, -9, -6, -3)): B(x, y, -21, x, y, -20, 'white_carpet'); v.set(x, y, -22, 'light_blue_carpet'); v.set(x, y, -19, ('orange', 'blue', 'orange', 'green')[i] + '_carpet')
    for x, b in ((2, 'green_terracotta'), (4, 'green_terracotta')): v.set(x, y, -22, b); v.set(x, y + 1, -22, 'green_carpet')
    v.set(5, y, -10, 'anvil[facing=north]'); v.set(5, y, -12, 'anvil[facing=north]'); v.set(4, y, -9, 'chest[facing=south,type=single,waterlogged=false]'); table(v, -8, -13, -5, -11, y, 'spruce_slab', 'spruce_fence'); hang(v, -6, alto - 2, -12, 1); hang(v, 3, alto - 2, -17, 1); hang(v, 11, alto - 2, 1, 1); hang(v, 11, alto - 2, -14, 1)
    rug(v, 8, -15, 12, 6, y, 'light_gray'); pot(v, 8, y, 8, 'fern'); chair(v, 10, y, 8, 'north', 'crimson_stairs')
    # the ladder of the attic, in the corridor
    for q in range(y, A3 + 1): v.set(8, q, -21, 'ladder[facing=south,waterlogged=false]'); v.set(8, q, -22, 'spruce_planks')
    # ---- the attic: straw mats to train on, the telescope at the dormer, trunks
    y = A3 + 1
    for x in range(-7, 7):
        for z in range(-14, 4): v.set(x, A3, z, S + 'tatame') if (x + 7) % 7 and (z + 14) % 6 else v.set(x, A3, z, 'stripped_spruce_log[axis=%s]' % ('z' if (x + 7) % 7 == 0 else 'x'))
    for z in (-19, -18): v.set(-8, y, z, 'chest[facing=east,type=single,waterlogged=false]') if z == -19 else v.set(-8, y, z, 'barrel[facing=up,open=false]')
    v.set(-13, y, -6, 'spruce_fence'); v.set(-14, y + 1, -6, 'end_rod[facing=west]'); v.set(-13, y + 1, -6, 'polished_blackstone_wall[up=true,east=none,north=none,south=none,west=none,waterlogged=false]'); chair(v, -11, y, -6, 'west', 'spruce_stairs')
    for x, z in ((4, 6), (-4, 6)): v.set(x, y, z, 'hay_block[axis=y]'); v.set(x, y + 1, z, 'target[power=0]')
    for z in (-19, -13, -4, 5): hang(v, 0, CUME - 9, z, 4)
    for x, z in ((-8, -12), (8, -12), (8, 0), (-7, 4), (8, 7), (-8, -20)): v.set(x, y, z, 'lantern[hanging=false,waterlogged=false]')
    for i, x in enumerate((8, 9)): v.box(x, y, -4 + i, x, y, 0, 'barrel[facing=up,open=false]') if i else v.set(x, y, -6, 'armor_stand' if 0 else 'spruce_planks')
    for z in (-9, -3, 3): v.set(-6, y, z, 'white_carpet'); v.set(6, y, z, 'orange_carpet')
    # ---- the secret basement
    B(-9, -7, -9, 9, -1, 9, 'stone_bricks'); B(-8, -6, -8, 8, -2, 8, 'air'); B(-8, -7, -8, 8, -7, 8, 'polished_andesite')
    for q in range(-6, 1): v.set(8, q, 1, 'ladder[facing=west,waterlogged=false]')
    bookshelf_wall(v, -8, -7, -8, 7, -6, -3, facing='east'); bookshelf_wall(v, -6, -8, 6, -8, -6, -4, facing='south'); rug(v, -5, -4, 3, 4, -6, 'purple', 'magenta'); sofa(v, 1, -6, 3, 'north', 3); tv(v, -2, -6, -5, 'south', 2)
    [v.set(x, -6, 8, 'chest[facing=north,type=single,waterlogged=false]') for x in (-4, -1, 2)]; v.set(7, -6, -6, 'anvil[facing=north]'); v.set(7, -6, -4, 'anvil[facing=north]'); v.set(7, -6, -2, 'green_terracotta'); v.set(7, -5, -2, 'green_carpet')
    for x in (-5, 0, 5):
        for z in (-4, 4): v.set(x, -2, z, 'lantern[hanging=true,waterlogged=false]')
    v.set(8, A1 - 1, 1, 'ladder[facing=west,waterlogged=false]')

def ilha(L, cx=0, cz=0, raio=50):
    """The ground of the island: how high above the sea at x, z (0 = first land), or below. The sand goes on under the water."""
    X, Z = L.X - cx, L.Z - cz; r = np.hypot(X * .92, Z); E = raio + onda(X, Z, 34, 3, 11) * 7 + onda(X, Z, 11, 2, 12) * 2; return E, r

def mar(raio=170):
    """A piece of the Mar do Sul: the house's island and three palm islets round it."""
    L = Terra(raio, 62, 30, 41); g = L.g; X, Z = L.X, L.Z; n2 = onda(X, Z, 15, 3, 13); n3 = onda(X, Z, 6, 2, 14)
    E, r = ilha(L); d = r - E; ilhas = [(-104, 58, 21, 6), (98, 88, 15, 3), (112, -62, 25, 9), (-88, -96, 17, 4)]; morro = np.zeros(r.shape)
    for x, z, q, m in ilhas: e, s = ilha(L, x, z, q); t = s - e; morro = np.where(t < 0, m * suave(0, 1, -t / q * 1.5), morro); d = np.minimum(d, t)
    # the sea floor: a long pale shelf, then blue; reefs on it
    fundo = -1 - np.minimum(26, np.where(d > 0, 1 + d * .16 + suave(12, 60, d) * 14, 0)) + n2 * suave(3, 20, d) * 2; h = np.where(d <= 0, np.where(d < -4, 0, -0) + np.floor(morro + .3 * n3 * (morro > 1)), np.floor(fundo)); casa = r < E
    grama = (casa & (d < -13 + n2 * 5)) | (~casa & (morro > 1.6)); recife = (d > 14) & (d < 70) & (onda(X, Z, 12, 2, 15) > .42)
    topo = L.ids('sand', (grama, 'grass_block'), ((d > -3) & (d < 1) & (n3 > .1), S + 'areia_molhada'), ((d > 26) & (n2 > .1), 'gravel'), ((d > 40), 'sand'), (recife, 'brain_coral_block'), (recife & (n3 > .15), S + 'coral_laranja'), (recife & (n3 < -.2), 'tube_coral_block'))
    h = np.where(recife, np.minimum(h + 1 + (n3 > 0), -3), h); L.poe(h, topo, [('sand', 3), ('sandstone', 12)])
    L.planta(grama, .10, 'short_grass', 21); L.planta(grama & (n3 > .3), .05, 'poppy', 22); L.planta(grama & (n3 < -.3), .05, 'dandelion', 23); L.planta((d > 6) & (d < 40) & ~recife & (n2 < 0), .16, 'seagrass', 24)
    casca(g)
    for x, z, H, way, lean in ((-32, -12, 34, 2.6, 7), (31, -14, 38, .3, 9), (38, 6, 26, -.2, 7), (-24, -34, 30, 3.8, 5), (12, -40, 35, -1, 6), (-41, 16, 27, 2.6, 7)): palm(L, x, z, H, way, lean)
    for x, z, q, m in ilhas:
        for k in range(3 + q // 8): a = k * 2.3 + x; palm(L, round(x + math.cos(a) * q * .55), round(z + math.sin(a) * q * .55), 18 + (k * 7) % 12, a, 6)
    for x, z, q in ((-24, 12, 3.4), (-28, 6, 4), (24, 13, 3.2), (26, -4, 3), (-26, -24, 4.2), (23, -26, 4.4), (0, -30, 3.6), (29, 22, 2.6)):
        ball(g, (x, q * .5, z), q, S + 'folhas_da_folha_cheia', 1.15); ball(g, (x + q, q * .4, z + 1), q * .75, S + 'folhas_da_folha_clara_cheia', 1.1)
    for i, t in enumerate(np.linspace(0, 6.28, 15)[:-1]): q = 45 + 9 * float(h32(i, 3, 5)); boulder(g, math.cos(t) * q, -1, math.sin(t) * q, 1.7 + 2.4 * float(h32(i, 9, 5)), [('white_terracotta', 3), ('calcite', 1), ('smooth_sandstone', 1)], .75)
    # parasol, deck chairs, the mailbox, the little boat
    px, pz = -20, 30; g.box(px, 1, pz, px, 11, pz, 'quartz_pillar')
    g.fill((px - 8, 7, pz - 8), (px + 8, 13, pz + 8), lambda X, Y, Z: (np.abs(np.hypot(np.hypot(X - px - .5, Z - pz - .5), (Y - 4.6) * 1.1) - 7.6) < .75) & (Y > 7.8), lambda X, Y, Z, ax: np.array([g.id(b) for b in ('red_wool', 'white_wool')])[np.floor((np.arctan2(Z - pz - .5, X - px - .5) / math.pi + 1) * 6).astype(int) % 2])
    for i in range(1, W):                                                                                        # the slope seen from the rooms: birch between rafters
        for y in range(MURO - 2, CUME):
            for x in (-i, i):
                for z in range(Z0 + 1, Z1):
                    if g.get(x, y, z) == PK and (z < Z1 - 22 or z > Z1 - 10 or x > -9 or y < 21): g.set(x, y, z, 'stripped_spruce_wood[axis=y]' if (z - Z0) % 7 == 5 else 'birch_planks')
    g.fill((-W, A2 + 1, Z1 - 1), (W, CUME, Z1 - 1), lambda X, Y, Z: np.abs(X - .5) < (CUME - 2 - Y) / PITCH, 'birch_planks', 'air')      # the letters stay outside
    v = g.to_vox(); dentro(v)
    for u in (-26, -16): v.box(u, 1, 28, u + 1, 1, 32, slab('birch_slab', 'top')); v.box(u, 2, 28, u + 1, 2, 28, 'white_wool'); [v.set(u + a, 2, z, 'white_carpet') for a in (0, 1) for z in range(29, 33)]
    v.set(-21, 1, 27, 'spruce_fence'); v.set(-21, 2, 27, 'oak_pressure_plate[powered=false]'); v.set(20, 1, 24, 'birch_fence'); v.set(20, 2, 24, 'red_terracotta'); v.set(20, 3, 24, 'red_carpet')
    for x in range(3, 22):                                                                                       # the path from the porch to the water
        for z in range(20, 46):
            if abs(x - 12 - 2.5 * math.sin(z * .22)) < 2.2 and v.get(x, 0, z) == 'minecraft:grass_block': v.set(x, 0, z, S + 'namek_sand' if h32(x, z, 8) < .0 else 'smooth_sandstone' if h32(x, z, 8) < .55 else 'sandstone'); v.b.pop((x, 1, z), None)
    return v, dict(tints=dict(grass=(170, 255, 96), foliage=(90, 190, 70), water=(40, 214, 255)))
