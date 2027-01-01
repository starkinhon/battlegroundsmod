"""Terras do Dragão: the green rolling plain of the Cell Games, tan rocks with grassy tops, a brook; on it the Capsule Corporation in its
park, Cell's ring and Majin Buu's house."""
import math
import numpy as np
from ruido import Terra, onda, suave, h32, junta, S
from grid import Grid, cap
from arena_esferas import ball, boulder
from capsula import capsula, maquina, FO, FC
from kame import palma
from paozu import copa
from furni import stairs, slab, sofa, rug, hang, bed, door, pot, tv, bookshelf_wall, wardrobe
from moveis import chair, table
CAPS, CELL, BUU = (-62, 42), (66, -62), (74, 74)                     # where each stands in the piece
G0 = 6                                                               # the level of their ground
PEDRA = [('smooth_sandstone', 3), ('packed_mud', 2), ('sandstone', 2)]

def chao(X, Z):
    """Hills, the brook and the tan rocks: a height for every column, whatever the world's size."""
    n1, n2, n3 = onda(X, Z, 190, 2, 501), onda(X, Z, 46, 3, 502), onda(X, Z, 9, 2, 503); h = 7 + n1 * 8 + n2 * 1.3; w = np.abs(onda(X + n2 * 12, Z, 210, 2, 504)); rio = suave(.012, .075, w); h = np.minimum(h, 1 + (h - 1) * rio - 4.5 * (1 - suave(.008, .024, w)))
    # rocks: broad steps with near-upright faces, two or three to a group, their tops green
    m = onda(X, Z, 105, 2, 505) + .05 * n2 + .045 * n3; q = np.zeros(h.shape)
    for a, alt in ((.30, 9), (.37, 12), (.47, 10)): q += alt * suave(a, a + .010, m) * suave(.03, .10, w)
    return h, q, n1, n2, n3, w

def ringue():
    """Cell's ring: white tiles 40 across on a stepped plinth, the four needles as tall as the screen."""
    H = 20; g = Grid((-32, -3, -32), (32, 56, 32), 9); m = lambda X, Z: np.maximum(np.abs(X - .5), np.abs(Z - .5))
    g.fill((-26, -1, -26), (26, -1, 26), lambda X, Y, Z: m(X, Z) < 26.6, 'smooth_stone'); g.fill((-26, 0, -26), (26, 0, 26), lambda X, Y, Z: m(X, Z) < 25.6, 'polished_diorite'); g.fill((-26, 0, -26), (26, 0, 26), lambda X, Y, Z: m(X, Z) < 24.6, 'smooth_quartz')
    g.fill((-24, 1, -24), (24, 1, 24), lambda X, Y, Z: m(X, Z) < H + 1.6, 'smooth_quartz'); g.fill((-24, 1, -24), (24, 1, 24), lambda X, Y, Z: m(X, Z) < H + .6, lambda X, Y, Z, ax: np.where((np.floor(X + 20) % 5 == 0) | (np.floor(Z + 20) % 5 == 0), g.id('polished_diorite'), np.where((np.floor((X + 20) / 5) + np.floor((Z + 20) / 5)) % 2 == 0, g.id('white_concrete'), g.id('smooth_quartz'))))
    for sx in (-1, 1):
        for sz in (-1, 1):
            cx, cz = sx * 24 + .5, sz * 24 + .5; r = lambda X, Z: np.hypot(X - cx, Z - cz)
            perfil = lambda Y: np.interp(Y, [0, 1.2, 2, 3.2, 4.4, 5.6, 6.6, 7.6, 9, 12, 50], [2.9, 2.9, 1.7, 1.5, 2.3, 2.3, 1.4, 1.5, 2.3, 2.5, .35])
            g.fill((cx - 4, 0, cz - 4), (cx + 4, 48, cz + 4), lambda X, Y, Z: r(X, Z) < perfil(Y), lambda X, Y, Z, ax: np.where((Y < 1.2) | ((Y > 6.4) & (Y < 7.8)), g.id('smooth_quartz'), np.where(X - cx > .6, g.id('light_gray_concrete'), g.id('white_concrete')))); g.box(cx - .5, 49, cz - .5, cx - .5, 50, cz - .5, 'end_rod[facing=up]')
    for i in range(3): g.box(-2, i - 1 if i else -1, 26 - i, 3, i - 1 if i else -1, 26 - i, 'smooth_quartz')
    return g.to_vox()

def boo():
    """Majin Buu's house: the segmented grub lying down, the long capsule over its head with the round mouth looking out."""
    g = Grid((-16, -2, -16), (44, 26, 16), 12); lo, hi = (-16, 0, -14), (43, 24, 14); W, CI = 'white_concrete', 'light_gray_concrete'
    def jan(x, y, w): x, y = round(x), round(y); g.fill((x - 2, y - 2, -w), (x + 1, y + 1, w), lambda X, Y, Z: np.abs(X - x) + np.abs(Y - y) < 2.6, CI, 'solid'); g.box(x - 1, y - 1, -w, x, y, w, 'cyan_stained_glass', 'solid')
    seg = [(0, 8.6, 8.8, 9.4), (13, 7.2, 6.8, 7.6), (22, 6.6, 6.2, 6.9), (30, 5.8, 5.4, 6.0), (36.6, 4.6, 4.4, 4.8)]         # x, half length, height, half width
    def corpo(X, Y, Z, k=0.): return np.minimum.reduce([(((X - x) / (a - k)) ** 2 + (Y / (h - k)) ** 2 + ((Z - .5) / (b - k)) ** 2) for x, a, h, b in seg])
    def liso(X, Y, Z, ax):
        q = np.sort(np.stack([np.broadcast_to(np.sqrt(((X - x) / a) ** 2 + (Y / h) ** 2 + ((Z - .5) / b) ** 2), np.broadcast_shapes(X.shape, Y.shape, Z.shape)) for x, a, h, b in seg]), 0); return np.where(q[1] - q[0] < .13, g.id(CI), g.id(W))
    g.fill(lo, hi, lambda X, Y, Z: corpo(X, Y, Z) < 1, liso)
    for x, y in ((13, 3.6), (22, 3.3), (30, 3)): jan(x, y, 9)
    g.fill(lo, hi, lambda X, Y, Z: corpo(X, Y, Z, 1.5) < 1, 'air'); g.fill((-16, -1, -14), (43, -1, 14), lambda X, Y, Z: corpo(X, Y + 1, Z) < 1, 'pink_terracotta')
    for x in (6.6, 18, 26.6, 33.6): g.fill((x - 2, 0, -5), (x + 2, 6, 5), lambda X, Y, Z: (np.abs(Z - .5) < 1.6) & (Y < 3) , 'air', 'solid')
    for z in (-3.2, 3.2): g.fill((-15, 0, z - 3), (-6, 4, z + 4), lambda X, Y, Z: ((X + 9.6) / 4.2) ** 2 + (Y / 2.1) ** 2 + ((Z - .5 - z) / 1.7) ** 2 < 1, W, 'air')                                  # the little feet
    # the capsule over the head: it rises to the back, its mouth to the front-left
    a, b = (-9.5, 11.8, .5), (17, 17.6, .5); L = math.dist(a, b); ux, uy = (b[0] - a[0]) / L, (b[1] - a[1]) / L
    s = lambda X, Y: (X - a[0]) * ux + (Y - a[1]) * uy; n = lambda X, Y: (Y - a[1]) * ux - (X - a[0]) * uy
    raio = lambda t: np.interp(t, [-1, 0, 8, 18, 24, 27.5, 30], [4.7, 5.1, 6, 6.1, 5, 3.4, 0]); rr = lambda X, Y, Z: np.hypot(n(X, Y), Z - .5)
    g.fill((-14, 7, -8), (26, 26, 8), lambda X, Y, Z: (s(X, Y) > -1) & (rr(X, Y, Z) < raio(s(X, Y))), lambda X, Y, Z, ax: np.where((s(X, Y) < .6), g.id(CI), g.id(W)))
    for t in (5, 9.5, 14, 18.5): x, y = a[0] + ux * t, a[1] + uy * t + .5; jan(x, y, 8)
    g.fill((-14, 7, -8), (26, 26, 8), lambda X, Y, Z: (s(X, Y) > -2) & (rr(X, Y, Z) < raio(s(X, Y) + 1.4) - 1.5), 'air')
    g.fill((-14, 7, -8), (26, 26, 8), lambda X, Y, Z: (np.abs(rr(X, Y, Z) - 4.9) < .9) & (np.abs(s(X, Y) + .7) < .8), CI)
    # portholes of the body; the round door on the head's side, facing south
    disco = lambda X, Y: np.hypot(X - .5, Y - 2.4); g.fill((-5, 0, 5), (6, 7, 11), lambda X, Y, Z: (disco(X, Y) < 4.1) & (Z < 10.6), CI); g.fill((-5, 0, 4), (6, 7, 11), lambda X, Y, Z: (disco(X, Y) < 2.9), 'air'); g.fill((-5, 0, 9), (6, 7, 9), lambda X, Y, Z: disco(X, Y) < 2.9, 'pink_concrete'); g.box(0, 0, 9, 1, 1, 9, None)
    v = g.to_vox(); door(v, 0, 0, 9, 'south', 'cherry_door'); door(v, 1, 0, 9, 'south', 'cherry_door', 'right'); v.box(-2, -1, 10, 3, -1, 12, 'smooth_stone')
    # inside: Buu's table of sweets, the kitchen, Mr. Satan's room, the bath, Bee's kennel at the tail; the ladder up to Buu's own room
    rug(v, -4, -4, 4, 4, 0, 'pink', 'magenta'); table(v, -2, -1, 1, 1, 0, 'mesa_de_cerejeira'); [v.set(x, 1, z, c) for x, z, c in ((-2, -1, 'cake[bites=0]'), (0, 0, 'cake[bites=2]'), (1, 1, 'pink_candle_cake[lit=false]'), (-1, 1, 'potted_pink_tulip'))]; chair(v, -3, 0, 0, 'east', 'cadeira_de_cerejeira'); chair(v, 2, 0, 0, 'west', 'cadeira_de_cerejeira'); chair(v, 0, 0, -2, 'south', 'cadeira_de_cerejeira')
    for x in range(-3, 4): v.set(x, 0, -7, 'smoker[facing=south,lit=false]' if x == 0 else 'water_cauldron[level=3]' if x == 2 else ('barrel[facing=south,open=false]', 'smooth_quartz')[x % 2])
    v.set(-2, 1, -7, 'cake[bites=0]'); v.set(3, 1, -7, 'candle[candles=3,lit=false,waterlogged=false]'); v.set(-6, 0, 3, 'chest[facing=east,type=single,waterlogged=false]')
    sofa(v, 10, 0, -4, 'south', 3, 'vermelho'); tv(v, 14, 0, 5, 'north', 3); rug(v, 11, -2, 15, 3, 0, 'yellow', 'orange')
    bed(v, 22, 0, -3, 'north', 'brown'); v.set(22, 0, -4, 'cherry_planks'); v.set(23, 0, -3, 'barrel[facing=up,open=false]'); v.set(23, 1, -3, 'lantern[hanging=false,waterlogged=false]'); rug(v, 21, -1, 24, 2, 0, 'white', 'light_blue'); v.set(20, 0, 5, 'chest[facing=north,type=single,waterlogged=false]'); v.set(23, 0, 5, 'smooth_quartz'); v.set(23, 1, 5, 'potted_red_tulip')
    v.set(30, 0, -3, 'water_cauldron[level=3]'); v.set(30, 0, 4, 'smooth_quartz'); v.set(31, 0, 4, 'smooth_quartz'); rug(v, 29, -1, 31, 1, 0, 'light_blue', 'white')
    v.set(37, 0, 0, 'hay_block[axis=y]'); v.set(38, 0, 0, 'white_carpet'); v.set(36, 0, 2, 'cauldron')
    for x, y in ((0, 5), (13, 4), (22, 4), (30, 3)): v.set(x, y, 0, 'lantern[hanging=true,waterlogged=false]')
    ch = lambda x: next((q for q in range(18, 6, -1) if v.get(x, q, 0) == 'minecraft:air' and v.get(x, q - 1, 0) not in (None, 'minecraft:air')), None)
    for x in range(-9, 22):                                                                                          # a level floor in steps along the rising capsule
        for z in range(-5, 7):
            q0 = 11 if x < -1 else 12 if x < 5 else 13 if x < 11 else 14
            for q in range(q0 - 4, q0):
                if v.get(x, q, z) == 'minecraft:air' and q > 7: v.set(x, q, z, 'pink_terracotta')
    for q in range(5, 12): [v.set(x, q, z, 'white_concrete') for x in range(1, 5) for z in range(-4, -1) if not v.get(x, q, z)]      # between the body's roof and the capsule the shaft needs its own walls
    for q in range(0, 12): v.set(3, q, -3, 'ladder[facing=west,waterlogged=false]'); v.set(4, q, -3, 'pink_concrete'); q > 7 or v.set(2, q, -3, 'air')
    [v.set(3, q, -3, 'air') for q in (12, 13)]
    bed(v, 13, 14, 0, 'east', 'pink'); bed(v, 13, 14, 1, 'east', 'pink'); v.box(14, 14, -1, 14, 14, 2, 'cherry_planks'); v.set(13, 14, -2, 'chest[facing=south,type=single,waterlogged=false]'); rug(v, 6, -1, 9, 2, 13, 'magenta', 'pink'); v.set(8, 13, 3, 'cherry_planks'); v.set(8, 14, 3, 'cake[bites=1]'); v.set(3, 12, 3, 'jukebox[has_record=false]')
    for x in (0, 12): y = next(q for q in range(14, 26) if v.get(x, q, 0) not in (None, 'minecraft:air')); v.set(x, y - 1, 0, 'lantern[hanging=true,waterlogged=false]')
    return v

def lampada(v, x, y, z): v.set(x, y, z, 'light_gray_concrete'); v.box(x, y + 1, z, x, y + 4, z, 'birch_fence'); v.set(x, y + 5, z, 'pearlescent_froglight[axis=y]')

def terras(raio=170):
    L = Terra(raio, 78, 26, 55); g = L.g; X, Z = L.X, L.Z; h, q, n1, n2, n3, w = chao(X, Z); y = G0 + 1
    dc, dr, db = np.hypot(X - CAPS[0], Z - CAPS[1]) + n2 * 3, np.maximum(np.abs(X - CELL[0]), np.abs(Z - CELL[1])) + n2 * 3, np.hypot((X - BUU[0] - 13) * .75, Z - BUU[1]) + n2 * 3; per = suave(46, 66, dc) * suave(34, 56, dr) * suave(32, 54, db)
    h = G0 + (h - G0) * per + q * per ** 2; h = np.floor(h + (q > 1) * n3 * .8); p = np.pad(h, 1, mode='edge'); dv = np.maximum.reduce([h - p[:-2, 1:-1], h - p[2:, 1:-1], h - p[1:-1, :-2], h - p[1:-1, 2:]]); rocha = (dv > 2) | ((dv > 1) & (q > 3))
    terra = ((dr < 31 + n3 * 3) & (dr > 24)) | ((db < 17 + n3 * 4) & (n2 > -.15)) | (onda(X, Z, 26, 2, 506) > .60)
    rc = np.hypot(X - CAPS[0], Z - CAPS[1]); rua = (np.abs(rc - 36) < 2.2) | ((rc < 62) & (rc > 23) & (np.abs(X - CAPS[0] - .5) < 3.2) & (Z > CAPS[1])) | ((rc < 62) & (rc > 34) & ((np.abs(Z - CAPS[1]) < 2.2) | (np.abs(X - CAPS[0]) < 2.2)))
    faixa = onda(X, Z, 5, 1, 507); topo = L.ids('grass_block', (terra, 'coarse_dirt'), (terra & (n3 > .1), 'packed_mud'), (rocha, 'smooth_sandstone'), (h < 0, 'sand'), ((h < 0) & (n2 > 0), 'gravel'), (rua, 'polished_granite'))
    L.poe(h, topo, L.ids('sandstone', (faixa > .1, 'smooth_sandstone'), (faixa > .45, 'packed_mud'), (faixa < -.5, 'granite')))
    lim = (dc > 27) & ~rua & (dr > 32) & (db > 25); ervas = (topo == g.id('grass_block')) & lim; L.planta(ervas & (n2 > -.2), .10, 'short_grass', 41); L.planta(ervas & (n2 > .25), .05, 'dandelion', 42); L.planta(ervas & (n2 < -.25), .05, 'oxeye_daisy', 43); L.planta(ervas & (n3 > .3), .03, 'poppy', 44)
    N = raio // 9
    for i in range(-N, N + 1):
        for k in range(-N, N + 1):
            a, b, c = (float(h32(i, k, s)) for s in (71, 72, 73)); x, z = round(i * 9 + a * 7), round(k * 9 + b * 7); u, o = x + raio, z + raio
            if max(abs(x), abs(z)) > raio - 8 or not ervas[u, o] or h[u, o] < 1: continue
            perto = dc[u, o] < 60; bosque = n1[u, o] - n2[u, o] * .5
            if perto and rc[u, o] > 41 and c < .30: copa(L, x, z, 4 + int(a * 3), 2.7 + 1.2 * b) if c < .08 else palma(L, x, z, 12 + int(a * 6), b * 6.28, 3)
            elif not perto and dr[u, o] > 40 and db[u, o] > 36 and c < .015 + .55 * max(0, bosque - .22) and dv[u, o] < 3: copa(L, x, z, 6 + int(a * 5), 3.6 + 2 * b)
            elif c > .90 and dv[u, o] < 3: boulder(g, x, h[u, o], z, 1.4 + 2.2 * b, PEDRA, .8)
            elif perto and c > .70: ball(g, (x, h[u, o] + 1, z), 1.4 + b * 1.4, FO, 1.2); ball(g, (x + 2, h[u, o] + 1, z + 1), 1.1 + a, FC, 1.2)
    cx, cz = CAPS
    for x, z, H, way in ((-22, 24, 15, 2.4), (-27, 17, 12, 2.8), (24, 23, 14, .6), (28, 14, 17, .2), (-14, 29, 11, 1.8)): palma(L, cx + x, cz + z, H, way, 4)
    for k in range(18):
        a = k * .349 + .17; x, z = math.cos(a) * 28, math.sin(a) * 28
        if abs(x) > 6 or z < 0: s = 1.3 + float(h32(k, 1, 3)) * 1.1; ball(g, (cx + x, y + .4, cz + z), s, FO if k % 3 else FC, 1.15)
    v = g.to_vox(); junta(v, capsula(), cx, y, cz); junta(v, ringue(), CELL[0], y, CELL[1]); junta(v, boo(), BUU[0], y, BUU[1]); maquina(v, cx + 26, y, cz + 27)
    for x, z in ((-5, 31), (6, 31), (-5, 44), (6, 44), (34, 4), (-34, 4), (4, -33), (-4, -39)): lampada(v, cx + x, y, cz + z)
    return v, dict(tints=dict(grass=(140, 224, 78), foliage=(88, 178, 58), water=(80, 190, 236)))
