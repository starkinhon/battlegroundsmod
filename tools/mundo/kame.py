"""The Kame House out in the world, with the face of the arena Stark loves (arenas/arena_esferas.ilha), but a real house:
door that opens, three floors furnished, the staircase, the secret basement. Origin: middle of the house's ground, y = 0 is the grass."""
import math
import numpy as np
from ruido import Terra, onda, suave, h32
from arena_esferas import ball, boulder, COCO, PALM, PALM2
from grid import cap, bent
from furni import stairs, slab, trapdoor, sofa, chair, table, rug, lamp_floor, hang, bed, door, pot, bookshelf_wall, tv, wardrobe, along
S = 'soulsbattlegrounds:'
PK, RD, WH = 'cherry_planks', 'red_concrete', 'smooth_quartz'
W, D, Z1, MURO, PITCH = 12, 23, 7, 9, 1.3             # Stark, 31/12: the arena's size was too big beside a player; this one is two thirds of it
Z0 = Z1 - D; CUME = MURO + int(W * PITCH) + 1
A1, A2, A3 = 1, 7, 13                         # the floors: you walk one above them
DX, MZ = 7, Z1 - 11                           # middle of the door, middle of the dormer

def casca(g):
    """Everything seen from outside."""
    g.box(-W, 0, Z0, W, 0, Z1, 'stone'); g.box(-W, 1, Z0, W, 1, Z1, WH)
    dentro = lambda X, Y, Z: (np.abs(X - .5) < W - .9) & (np.abs(X - .5) < (CUME - 2 - Y) / PITCH) & (Z > Z0 + 1) & (Z < Z1)
    g.fill((-W, 2, Z0), (W, CUME, Z1), lambda X, Y, Z: (np.abs(X - .5) < np.minimum(W + .6, (CUME - Y) / PITCH + .4)) & ~dentro(X, Y, Z), PK)
    for x in (-W, W):
        for z in (Z0, Z1): g.box(x, 2, z, x, MURO, z, WH)
    for z in range(Z0 - 2, Z1 + 3):
        for k in range(W + 3):
            y = MURO + int((W - k) * PITCH) + 1; y2 = MURO + int((W - k + 1) * PITCH) + 1
            for s in (-1, 1): g.box(s * k, y, z, s * k, max(y, y2 - 1) + 1, z, RD if z not in (Z0 - 2, Z1 + 2) else 'red_wool')
    g.box(0, MURO + int(W * PITCH) + 2, Z0 - 2, 0, MURO + int(W * PITCH) + 3, Z1 + 2, RD)
    def janela(x0, x1, y0, y1, fz, fora, persiana=True):
        g.box(x0 - 1, y0 - 1, fz, x1 + 1, y1 + 1, fz, WH); g.box(x0, y0, fz, x1, y1, fz, 'light_blue_stained_glass'); m = (x0 + x1) // 2
        if x1 - x0 > 2: g.box(m, y0, fz, m, y1, fz, WH)
        if persiana:
            for u in (x0 - 3, x1 + 2): g.box(u, y0 - 1, fz + fora, u + 1, y1 + 1, fz + fora, WH); [g.box(u, y, fz + fora, u + 1, y, fz + fora, 'light_gray_concrete') for y in range(y0, y1 + 1, 2)]
    janela(-7, -3, 3, 5, Z1, 1); janela(-7, -3, 3, 5, Z0, -1); janela(2, 4, 9, 11, Z0, -1); janela(-5, -3, 9, 11, Z0, -1); janela(-1, 1, 15, 18, Z0, -1, False)
    d = DX; g.box(d - 2, 2, Z1, d + 2, 6, Z1, WH); g.box(d - 1, 2, Z1, d + 1, 5, Z1, 'cyan_stained_glass'); g.box(d - 1, 4, Z1, d + 1, 4, Z1, 'green_terracotta'); g.box(d, 2, Z1, d, 3, Z1, 'green_terracotta')
    g.box(d - 5, 1, Z1 + 1, d + 5, 1, Z1 + 5, WH); g.box(d - 2, 1, Z1 + 6, d + 2, 1, Z1 + 6, 'smooth_quartz_slab[type=bottom,waterlogged=false]')
    for u in (d - 5, d + 5): g.box(u, 2, Z1 + 5, u, 8, Z1 + 5, 'quartz_pillar'); g.box(u, 3, Z1 + 1, u, 3, Z1 + 4, WH); [g.set(u, 2, q, WH) for q in (Z1 + 2, Z1 + 4)]
    for k in range(4): g.box(d - 6, 11 - k, Z1 + 1 + (k * 7) // 4, d + 6, 11 - k, Z1 + 2 + (k * 7) // 4, RD)
    g.box(d - 5, 8, Z1 + 5, d + 5, 8, Z1 + 5, WH)
    for i in range(28): g.set(i % 7 - 3, 16 - i // 7, Z1, S + 'letreiro_kame[parte=%d]' % i)
    # side windows
    for x, zs in ((-W, (-13,)), (W, (-12, -4, 2))):
        for z in zs: g.box(x, 2, z - 2, x, 6, z + 2, WH); g.box(x, 3, z - 1, x, 5, z + 1, 'light_blue_stained_glass')
    # the dormer (it looks west) and the bay window under it
    for i in range(4, W + 2):
        for dz in range(-4, 5):
            y1 = 20 - abs(dz); y0 = MURO + int((W - i) * PITCH) + 2
            if i <= W - 1 and y1 > y0 and (i == W - 1 or abs(dz) == 4): g.box(-i, y0, MZ + dz, -i, y1 - 1, MZ + dz, PK)
            if i <= W and y1 >= y0 - 1: g.box(-i, y1, MZ + dz, -i, y1 + 1, MZ + dz, RD); g.set(-i, y1, MZ + dz, 'birch_planks') if i < W - 1 else None
            if i < W - 1 and abs(dz) == 4: g.box(-i, max(A3 + 1, math.ceil(CUME - 2 - i * PITCH)), MZ + dz, -i, y0, MZ + dz, 'birch_planks')
            if i < W - 1 and abs(dz) < 4: g.box(-i, A3 + 1, MZ + dz, -i, y1 - 1, MZ + dz, None)
    g.box(-W + 1, A3, MZ - 3, -6, A3, MZ + 3, 'birch_planks'); g.box(-W + 1, A3 + 1, MZ - 2, -W + 1, A3 + 4, MZ + 2, WH); g.box(-W + 1, A3 + 2, MZ - 1, -W + 1, A3 + 3, MZ + 1, 'light_blue_stained_glass')
    g.box(-W - 2, 2, MZ - 3, -W - 1, 6, MZ + 3, WH); g.box(-W - 2, 3, MZ - 2, -W - 2, 5, MZ + 2, 'light_blue_stained_glass'); g.box(-W - 2, 3, MZ, -W - 2, 5, MZ, WH); g.box(-W - 2, 1, MZ - 3, -W - 1, 1, MZ + 3, PK); g.box(-W - 1, 3, MZ - 2, -W, 5, MZ + 2, None)
    # the weathercock
    g.box(0, CUME + 1, Z1 + 1, 0, CUME + 4, Z1 + 1, 'quartz_pillar'); g.box(-1, CUME + 3, Z1 + 1, 1, CUME + 3, Z1 + 1, WH)
    for u, q in ((-2, 7), (-1, 6), (0, 5), (0, 6), (1, 6), (1, 7), (2, 7)): g.set(u, CUME + q - 1, Z1 + 1, WH)
    # the slope seen from the rooms: birch between rafters; and a lining behind the sign
    for x in range(-W + 1, W):
        for y in range(MURO - 1, CUME):
            for z in range(Z0 + 1, Z1):
                if g.get(x, y, z) == PK and not (x == -W + 1 and abs(z - MZ) <= 4) and not (x <= -5 and abs(z - MZ) == 4 and y >= MURO + int((W + x) * PITCH) + 2): g.set(x, y, z, 'stripped_spruce_wood[axis=y]' if (z - Z0) % 6 == 5 else 'birch_planks')

def dentro(v):
    """The rooms. Ground floor: living room, kitchen, bathroom, hall. Middle: Kame, Lunch, the pupils. Attic: the training loft."""
    B = lambda *a: v.box(*a); LG = 'stripped_cherry_log[axis=y]'
    B(-W + 1, A1, Z0 + 1, W - 1, A1, Z1 - 1, 'oak_planks'); B(-W + 1, A2, Z0 + 1, W - 1, A2, Z1 - 1, 'birch_planks'); hw = lambda q: min(W - 1, int((CUME - 2 - q) / PITCH - .01)); B(-hw(A3), A3, Z0 + 1, hw(A3), A3, Z1 - 1, 'birch_planks')
    for y in (A2 - 1, A3 - 1):
        for z in range(Z0 + 5, Z1 - 1, 6): B(-hw(y), y, z, hw(y), y, z, 'stripped_spruce_log[axis=x]')
    def vao(x, z, y, eixo, facing):                                                                              # a doorway with its door
        for q in (-1, 1): a = (x + q, z) if eixo == 'x' else (x, z + q); B(a[0], y, a[1], a[0], y + 2, a[1], LG)
        v.set(x, y + 2, z, 'stripped_cherry_log[axis=%s]' % eixo); door(v, x, y, z, facing, 'cherry_door')
    y = A1 + 1; alto = A2 - 1                                                                                     # ---- ground floor
    door(v, DX, y, Z1, 'south', 'birch_door'); B(3, y, -6, W - 1, alto, -6, 'birch_planks'); vao(6, -6, y, 'x', 'north'); B(3, y, Z0 + 1, 3, alto, -7, 'cherry_planks'); B(3, y, -5, 3, alto, -4, 'birch_planks'); B(3, y, 3, 3, alto, 6, 'birch_planks'); B(3, alto, -3, 3, alto, 2, 'stripped_cherry_log[axis=z]')
    rug(v, -10, -2, -4, 4, y, 'yellow', 'orange'); tv(v, -6, y, -4, 'south', 2); sofa(v, -5, y, 3, 'north', 4, 'crimson_stairs', 'crimson_trapdoor'); table(v, -8, 0, -6, 1, y, 'birch_slab', 'birch_fence'); v.set(-7, y + 1, 0, 'flower_pot'); lamp_floor(v, -10, y, 5); pot(v, 2, y, 5, 'bamboo'); lamp_floor(v, 2, y, -4)
    for z in range(MZ - 1, MZ + 2): v.set(-W, 2, z, stairs('birch_stairs', 'west'))
    bookshelf_wall(v, 2, 3, 2, 4, y, y + 1, facing='west'); v.set(2, y + 2, 3, 'potted_red_tulip'); v.set(2, y + 2, 4, 'turtle_egg[eggs=3,hatch=0]')
    for x, z in ((-7, 1), (-1, 0), (-7, -10), (0, -12)): hang(v, x, alto - 1, z, 1)
    for x in range(-W + 1, 3):                                                                                    # kitchen
        for z in range(Z0 + 1, -6): v.set(x, A1, z, 'calcite' if (x + z) % 2 else 'polished_andesite')
    for x in range(-10, 1): v.set(x, y, Z0 + 1, 'smoker[facing=south,lit=false]' if x in (-1, 0) else 'water_cauldron[level=3]' if x == -5 else ('barrel[facing=south,open=false]', 'smooth_quartz')[x % 2])
    v.set(-9, y + 1, Z0 + 1, 'potted_fern'); v.set(-2, y + 1, Z0 + 1, 'candle[candles=3,lit=false,waterlogged=false]'); [v.set(x, y + 3, Z0 + 1, 'barrel[facing=south,open=false]') for x in (-10, -9, 1)]; B(-1, y + 2, Z0 + 1, 0, y + 2, Z0 + 1, slab('smooth_stone_slab', 'top')); B(-1, y + 3, Z0 + 1, 0, alto, Z0 + 1, 'smooth_stone')
    B(1, y, Z0 + 1, 2, y + 2, Z0 + 1, 'quartz_block'); v.set(1, y + 1, Z0 + 2, 'lever[face=wall,facing=south,powered=false]')
    table(v, -7, -11, -4, -10, y, 'spruce_slab', 'spruce_fence'); [chair(v, x, y, -12, 'south', 'birch_stairs') for x in (-6, -5)]; [chair(v, x, y, -9, 'north', 'birch_stairs') for x in (-6, -5)]; v.set(-5, y + 1, -10, 'cake[bites=2]')
    for x in range(4, W):                                                                                         # bathroom
        for z in range(Z0 + 1, -6): v.set(x, A1, z, 'light_blue_concrete' if (x + z) % 2 else 'white_concrete')
    B(8, y, -15, 11, y, -12, 'smooth_quartz'); B(9, y, -14, 10, y, -13, 'water[level=0]'); B(7, y, -14, 7, y, -13, stairs('smooth_quartz_stairs', 'east')); v.set(4, y, -12, 'smooth_quartz'); v.set(4, y, -11, 'water_cauldron[level=3]'); v.set(4, y + 2, -11, 'light_blue_stained_glass'); v.set(11, y, -8, stairs('quartz_stairs', 'east')); rug(v, 6, -10, 8, -8, y, 'light_blue', 'white'); hang(v, 7, alto - 1, -11)
    rug(v, 6, 3, 8, 6, y, 'red'); v.set(4, y, 6, 'potted_cactus'); [chair(v, 4, y, z, 'east', 'spruce_stairs') for z in (4, 5)]; hang(v, 6, alto - 1, 1); hang(v, 6, alto - 1, -4); v.set(5, A1, -1, trapdoor('spruce_trapdoor', 'west', 'top'))
    for i in range(6):                                                                                            # the staircase
        for x in (10, 11): B(x, A2 - 1, 4 - i, x, A2 + 4, 4 - i, 'air') if i < 5 else None; B(x, y, 4 - i, x, y + i - 1, 4 - i, 'spruce_planks') if i else None; v.set(x, y + i, 4 - i, stairs('spruce_stairs', 'north'))
        if i: B(9, y, 4 - i, 9, y + i - 1, 4 - i, 'birch_planks'); v.set(9, y + i, 4 - i, 'spruce_fence')
    y = A2 + 1; alto = A3 - 1                                                                                     # ---- the middle floor
    [v.set(9, y, z, 'spruce_fence') for z in range(0, 6)]; v.set(10, y, 5, 'spruce_fence')
    for q in range(y, alto + 1): B(-hw(q), q, -5, 5, q, -5, 'cherry_planks'); B(5, q, Z0 + 1, 5, q, Z1 - 1, 'cherry_planks'); B(-1, q, -4, -1, q, Z1 - 1, 'cherry_planks')
    vao(5, -9, y, 'z', 'west'); vao(5, -2, y, 'z', 'west'); vao(-1, -3, y, 'z', 'west')
    B(0, y, Z1 - 1, 4, y, Z1 - 1, slab('spruce_slab', 'top')) if 0 else None
    bed(v, 2, y, 6, 'south', 'red'); bed(v, 3, y, 6, 'south', 'red'); v.set(1, y, 6, 'barrel[facing=up,open=false]'); v.set(1, y + 1, 6, 'lantern[hanging=false,waterlogged=false]'); v.set(4, y, 6, 'chest[facing=north,type=single,waterlogged=false]'); tv(v, 2, y, -4, 'south', 1); rug(v, 0, 0, 4, 3, y, 'orange', 'red'); chair(v, 2, y, -1, 'north', 'crimson_stairs'); bookshelf_wall(v, 0, 3, 0, 5, y, y + 1, facing='east'); hang(v, 2, alto - 1, 1)
    bed(v, -6, y, 6, 'south', 'pink'); v.set(-5, y, 6, 'barrel[facing=up,open=false]'); v.set(-5, y + 1, 6, 'potted_pink_tulip'); v.set(-7, y, 6, 'cherry_planks'); v.set(-7, y + 1, 6, 'lantern[hanging=false,waterlogged=false]'); wardrobe(v, -5, y, -4, 'south', 3, 'cherry'); rug(v, -8, -1, -4, 3, y, 'pink', 'white'); hang(v, -5, alto - 1, 1); pot(v, -9, y, 3, 'azalea_bush')
    for i, x in enumerate((-7, -4, -1, 2)): B(x, y, -13, x, y, -12, 'white_carpet'); v.set(x, y, -14, 'light_blue_carpet'); v.set(x, y, -11, ('orange', 'blue', 'orange', 'green')[i] + '_carpet')
    v.set(4, y, -14, 'green_terracotta'); v.set(4, y + 1, -14, 'green_carpet'); v.set(4, y, -6, 'anvil[facing=north]'); v.set(3, y, -6, 'chest[facing=south,type=single,waterlogged=false]'); table(v, -6, -8, -4, -7, y, 'spruce_slab', 'spruce_fence'); hang(v, -5, alto - 1, -9); hang(v, 2, alto - 1, -10); hang(v, 7, alto - 1, 1); hang(v, 7, alto - 1, -9); rug(v, 6, -11, 7, 4, y, 'light_gray')
    for q in range(y, A3 + 1): v.set(7, q, -14, 'ladder[facing=south,waterlogged=false]'); v.set(7, q, -15, 'spruce_planks')
    y = A3 + 1                                                                                                    # ---- the attic
    for x in range(-4, 5):
        for z in range(-11, 3): v.set(x, A3, z, 'stripped_spruce_log[axis=%s]' % ('z' if x in (-4, 0, 4) else 'x') if x in (-4, 0, 4) or (z + 11) % 4 == 0 else S + 'tatame')
    v.set(-9, y, MZ, 'spruce_fence'); v.set(-10, y + 1, MZ, 'end_rod[facing=west]'); v.set(-9, y + 1, MZ, 'polished_blackstone_wall[up=true,east=none,north=none,south=none,west=none,waterlogged=false]'); chair(v, -7, y, MZ, 'west', 'spruce_stairs'); v.set(-5, y, -13, 'chest[facing=east,type=single,waterlogged=false]'); v.set(-5, y, -12, 'barrel[facing=up,open=false]')
    for x in (-3, 3): v.set(x, y, 5, 'hay_block[axis=y]'); v.set(x, y + 1, 5, 'target[power=0]')
    for z in (-12, -4, 3): hang(v, 0, CUME - 7, z, 2)
    for x, z in ((6, -10), (6, 1), (-6, 2), (-6, -9)): v.set(x, y, z, 'lantern[hanging=false,waterlogged=false]')
    B(-7, -6, -7, 7, -1, 7, 'stone_bricks'); B(-6, -5, -6, 6, -2, 6, 'air'); B(-6, -6, -6, 6, -6, 6, 'polished_andesite')          # ---- the secret basement
    for q in range(-5, 1): v.set(5, q, -1, 'ladder[facing=west,waterlogged=false]'); v.set(6, q, -1, 'stone_bricks')
    bookshelf_wall(v, -6, -5, -6, 5, -5, -3, facing='east'); bookshelf_wall(v, -4, -6, 4, -6, -5, -3, facing='south'); rug(v, -3, -3, 2, 2, -5, 'purple', 'magenta'); sofa(v, 1, -5, 2, 'north', 3); tv(v, -1, -5, -4, 'south', 2); [v.set(x, -5, 6, 'chest[facing=north,type=single,waterlogged=false]') for x in (-4, -1, 2)]; v.set(5, -5, -5, 'anvil[facing=north]')
    for x in (-4, 3):
        for z in (-3, 3): v.set(x, -2, z, 'lantern[hanging=true,waterlogged=false]')

def palma(L, x, z, H, way, lean):
    """arena_esferas.palm for this house: thinner trunk, fronds of 6 to 8 blocks."""
    g = L.g; y0 = L.em(x, z); r = [float(h32(x, z, 70 + i)) for i in range(4)]; dx, dz = math.cos(way), math.sin(way); pts = bent([(x + .5, y0, z + .5), (x + .5 + dx * lean * .15, y0 + H * .45, z + .5 + dz * lean * .15), (x + .5 + dx * lean, y0 + H, z + .5 + dz * lean)], 12)
    for i, (a, b) in enumerate(zip(pts, pts[1:])): q = 1.05 - .035 * i; g.fill(np.minimum(a, b) - 2, np.maximum(a, b) + 2, lambda X, Y, Z: cap((X, Y, Z), a, b, q, q) < 0, lambda X, Y, Z, ax: np.where(np.floor(np.broadcast_to(Y, np.broadcast_shapes(X.shape, Y.shape, Z.shape))) % 3 < 1, g.id('stripped_jungle_log[axis=y]'), g.id(COCO)))
    t = pts[-1]; ball(g, t, 1.4, COCO, where=None)
    for k in range(8):
        a = r[0] * 6 + k * math.pi / 4 + (r[1] - .5) * .2; q = 5.6 + 2.4 * float(h32(k, x, 75)); up = 2.6 if k % 2 else .8; c, s = math.cos(a), math.sin(a); arc = bent([t + np.array([0, .8, 0]), t + np.array([c * q * .5, up + 1.2, s * q * .5]), t + np.array([c * q, -q * .4 + up * .5, s * q])], 14)
        for i, p in enumerate(arc): w = 1.15 * math.sin(math.pi * (.2 + .76 * i / 13)) + .3; g.fill(p - 2, p + 2, lambda X, Y, Z: (np.abs(-(X - p[0]) * s + (Z - p[2]) * c) < w) & (np.abs((X - p[0]) * c + (Z - p[2]) * s) < .75) & (np.abs(Y - p[1] + .4 * np.abs(-(X - p[0]) * s + (Z - p[2]) * c)) < .62), PALM2 if k % 3 == 0 else PALM, 'air')

def ilha(L, cx=0, cz=0, raio=33):
    """The ground of the island: how high above the sea at x, z (0 = first land), or below. The sand goes on under the water."""
    X, Z = L.X - cx, L.Z - cz; r = np.hypot(X * .92, Z); E = raio + onda(X, Z, 34, 3, 11) * 5 + onda(X, Z, 11, 2, 12) * 1.5; return E, r

def mar(raio=170):
    """A piece of the Mar do Sul: the house's island and three palm islets round it."""
    L = Terra(raio, 62, 30, 41); g = L.g; X, Z = L.X, L.Z; n2 = onda(X, Z, 15, 3, 13); n3 = onda(X, Z, 6, 2, 14)
    E, r = ilha(L); d = r - E; ilhas = [(-104, 58, 21, 6), (98, 88, 15, 3), (112, -62, 25, 9), (-88, -96, 17, 4)]; morro = np.zeros(r.shape)
    for x, z, q, m in ilhas: e, s = ilha(L, x, z, q); t = s - e; morro = np.where(t < 0, m * suave(0, 1, -t / q * 1.5), morro); d = np.minimum(d, t)
    # the sea floor: a long pale shelf, then blue; reefs on it
    fundo = -1 - np.minimum(26, np.where(d > 0, 1 + d * .16 + suave(12, 60, d) * 14, 0)) + n2 * suave(3, 20, d) * 2; h = np.where(d <= 0, np.where(d < -4, 0, -0) + np.floor(morro + .3 * n3 * (morro > 1)), np.floor(fundo)); casa = r < E
    grama = (casa & (d < -9 + n2 * 3)) | (~casa & (morro > 1.6)); recife = (d > 14) & (d < 70) & (onda(X, Z, 12, 2, 15) > .42)
    topo = L.ids('sand', (grama, 'grass_block'), ((d > -3) & (d < 1) & (n3 > .1), S + 'areia_molhada'), ((d > 26) & (n2 > .1), 'gravel'), ((d > 40), 'sand'), (recife, 'brain_coral_block'), (recife & (n3 > .15), S + 'coral_laranja'), (recife & (n3 < -.2), 'tube_coral_block'))
    h = np.where(recife, np.minimum(h + 1 + (n3 > 0), -3), h); L.poe(h, topo, [('sand', 3), ('sandstone', 12)])
    L.planta(grama, .10, 'short_grass', 21); L.planta(grama & (n3 > .3), .05, 'poppy', 22); L.planta(grama & (n3 < -.3), .05, 'dandelion', 23); L.planta((d > 6) & (d < 40) & ~recife & (n2 < 0), .16, 'seagrass', 24)
    casca(g)
    for x, z, H, way, lean in ((-21, -8, 21, 2.6, 5), (20, -10, 24, .3, 6), (26, 4, 17, -.2, 5), (-16, -23, 19, 3.8, 4), (8, -26, 22, -1, 4), (-28, 9, 17, 2.6, 5)): palma(L, x, z, H, way, lean)
    for x, z, q, m in ilhas:
        for k in range(3 + q // 8): a = k * 2.3 + x; palma(L, round(x + math.cos(a) * q * .55), round(z + math.sin(a) * q * .55), 13 + (k * 5) % 8, a, 4)
    for x, z, q in ((-16, 8, 2.3), (-19, 3, 2.7), (16, 9, 2.1), (17, -3, 2), (-17, -16, 2.8), (15, -18, 3), (0, -20, 2.4), (20, 14, 1.8)): ball(g, (x, q * .5, z), q, S + 'folhas_da_folha_cheia', 1.15); ball(g, (x + q, q * .4, z + 1), q * .75, S + 'folhas_da_folha_clara_cheia', 1.1)
    for i, t in enumerate(np.linspace(0, 6.28, 12)[:-1]): q = 30 + 6 * float(h32(i, 3, 5)); boulder(g, math.cos(t) * q, -1, math.sin(t) * q, 1.2 + 1.7 * float(h32(i, 9, 5)), [('white_terracotta', 3), ('calcite', 1), ('smooth_sandstone', 1)], .75)
    # parasol, deck chairs, the mailbox, the little boat
    px, pz = -13, 20; g.box(px, 1, pz, px, 7, pz, 'quartz_pillar')
    g.fill((px - 6, 4, pz - 6), (px + 6, 10, pz + 6), lambda X, Y, Z: (np.abs(np.hypot(np.hypot(X - px - .5, Z - pz - .5), (Y - 2.8) * 1.1) - 5.4) < .7) & (Y > 5.6), lambda X, Y, Z, ax: np.array([g.id(b) for b in ('red_wool', 'white_wool')])[np.floor((np.arctan2(Z - pz - .5, X - px - .5) / math.pi + 1) * 5).astype(int) % 2])
    v = g.to_vox(); dentro(v)
    for u in (-16, -11): v.box(u, 1, 19, u, 1, 21, slab('birch_slab')); v.set(u, 1, 18, stairs('birch_stairs', 'north'))
    v.set(12, 1, 16, 'birch_fence'); v.set(12, 2, 16, 'red_terracotta'); v.set(12, 3, 16, 'red_carpet')
    for x in range(0, 14):                                                                                       # the path from the porch to the water
        for z in range(14, 32):
            if abs(x - DX - 1.5 * math.sin(z * .25)) < 1.6 and v.get(x, 0, z) == 'minecraft:grass_block': v.set(x, 0, z, 'smooth_sandstone' if h32(x, z, 8) < .55 else 'sandstone'); v.b.pop((x, 1, z), None)
    return v, dict(tints=dict(grass=(170, 255, 96), foliage=(90, 190, 70), water=(40, 214, 255)))
