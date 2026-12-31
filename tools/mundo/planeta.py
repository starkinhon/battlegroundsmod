"""Namek as the anime paints it: open blue plains cut by green rivers, pink cliffs with folds like a curtain standing in terraces, the round
trees on tall stems, white horned houses, Guru's on its needle of rock, Freeza's ship standing. The sky is ceus/namek.glsl.
The four places keep the coordinates the game already uses (NamekWorld, StructureMissions). y = 0 is the first block above the water."""
import math
import numpy as np
from ruido import Terra, onda, suave, h32, S
from grid import cap, bent
from arena_esferas import ball
from furni import stairs, slab, trapdoor, sofa, rug, hang, bed, door, pot, tv, bookshelf_wall, lamp_floor
from moveis import chair, table
RK, RL, SD, GR = S + 'namek_rock', S + 'namek_rock_layer', S + 'namek_sand', S + 'namek_grass'
BR, CZ, OLHO = 'smooth_quartz', 'quartz_bricks', 'dark_prismarine'
LEAF = S + 'namek_leaves'                                 # a full block: the round crowns cost a tenth of see-through leaves
NAVE, CAPSULA, VILA, GURU = (-80, -60), (65, 85), (85, -50), (-105, 90)

def chao(X, Z):
    """Height of Namek at x, z and what the column is made of; only onda/h32, so the game gives the same land."""
    n1, n2, n3 = onda(X, Z, 150, 3, 301), onda(X, Z, 42, 3, 302), onda(X, Z, 9, 2, 303)
    h = 6 + n1 * 5 + n2 * 3.5; t = onda(X + n2 * 9, Z - n2 * 9, 190, 3, 304) + n3 * .016; prega = onda(X, Z, 5, 1, 305); t = t + prega * .013
    for th, a in ((.13, 13), (.25, 12), (.36, 13)): h = h + np.where(t > th, a, suave(th - .035, th, t) ** 2 * 3.2)
    w = np.abs(onda(X + n2 * 14, Z + n2 * 14, 190, 2, 306)); rio = 1 - suave(.035, .075, w + prega * .004); h = np.where(rio > 0, np.minimum(h, 1.5 + (h - 1.5) * suave(.055, .075, w + prega * .006) - 6.5 * suave(.0, .7, rio)), h)
    return h, n1, n2, n3, prega, w

def ajisa(L, x, z, H, q, y0=None):
    g = L.g; y0 = L.at(x, z) if y0 is None else y0; g.box(x, y0 + 1, z, x, y0 + H, z, 'stripped_birch_log[axis=y]'); ball(g, (x + .5, y0 + H + q * .6, z + .5), q, LEAF, 1.08)

def pedra(g, x, z, y0, s, H, seed, boca=1.12, cintura=.74):
    """A drum of rock with folds: wide foot, thin waist, a flat head that hangs over."""
    ph = h32(np.arange(3), seed, 7) * 6; el = .88 + .26 * float(h32(seed, 1, 7)); nf = max(8, round(s * 2.4)); ids = np.array([g.id(b) for b in (RK, RL, 'white_terracotta')])
    def rad(X, Y, Z):
        t = np.arctan2((Z - z) * el, X - x); u = np.clip((Y - y0) / H, 0, 1); p = np.interp(u, [0, .12, .45, .8, .93, 1], [1.45, 1.05, cintura, cintura * 1.12, boca, boca * .97]); return t, s * p * (1 + .1 * np.sin(t * 2 + ph[0]) + .06 * np.sin(t * 5 + ph[1])) - .9 * (np.sin(t * nf + ph[2]) > .3) * (u < .97)
    def f(X, Y, Z): t, q = rad(X, Y, Z); return np.hypot(X - x, (Z - z) * el) < q
    def m(X, Y, Z, ax): t, q = rad(X, Y, Z); k = np.sin(t * nf + ph[2]); return np.where(np.floor(Y) >= y0 + H - 1, g.id(GR), ids[np.where(k > .8, 2, np.where(k > .15, 1, 0))])
    q = s * 1.8 + 1; g.fill((x - q, y0 - 7, z - q), (x + q, y0 + H - 1, z + q), f, m)

def chifre(g, a, b, c, r):
    p = bent([a, b, c], 12)
    for i in range(11): u = i / 11; k = [np.array(p[i]), np.array(p[i + 1])]; r0, r1 = r * (1 - u) + .35, r * (1 - u - .09) + .35; lo, hi = np.minimum(*k) - r0 - 1, np.maximum(*k) + r0 + 1; g.fill(lo, hi, lambda X, Y, Z: cap((X, Y, Z), k[0], k[1], r0, r1) < 0, BR)

def casa(g, cx, y, cz, q, frente, chifres=((-.5, .3), (.5, .3)), olhos=6, alto=1.0, s=1):
    """A Namekian house: a bulb a little fat at the foot, plates with faint seams, horns, round dark windows, a round door (frente = angle)."""
    c = (cx + .5, y + q * .32, cz + .5); b = q * alto; fx, fz = math.cos(frente), math.sin(frente)
    def d(X, Y, Z): e = Y - c[1]; return np.sqrt((X - c[0]) ** 2 + (Z - c[2]) ** 2 + np.where(e > 0, e * q / b, e * .75) ** 2)
    def pele(X, Y, Z, ax):
        t = np.arctan2(Z - c[2], X - c[0]); e = (Y - c[1]) / b; j = (np.abs(((t * 6 / math.pi + (e > .42) * .5) % 1) - .5) < .035) | (np.abs(e - .42) < .5 / b); return np.where(j & (e > -.2), g.id(CZ), g.id(BR))
    lo, hi = (cx - q - 1, y - 1, cz - q - 1), (cx + q + 2, y + q * .32 + b + 1, cz + q + 2)
    g.fill(lo, hi, lambda X, Y, Z: d(X, Y, Z) < q, pele, None)
    g.fill((lo[0], y, lo[2]), hi, lambda X, Y, Z: d(X, Y, Z) < q - 1.35, None, None); g.fill((lo[0], y - 1, lo[2]), (hi[0], y - 1, hi[2]), lambda X, Y, Z: d(X, Y + 1, Z) < q - 1.2, 'birch_planks', None)
    for i in range(olhos):                                                                                        # the windows: a ring of eyes, two sizes
        t = frente + math.pi * 2 * (i + .5) / olhos; r = (2.5 if i % 2 else 1.8) * (q / 11) ** .6; e = .34 if i % 2 else .12; k = math.sqrt(1 - e * e); p = (c[0] + math.cos(t) * q * k, c[1] + b * e, c[2] + math.sin(t) * q * k)
        for w, m in ((r + .9, 'light_gray_concrete'), (r, OLHO)): g.fill([a - w - 1 for a in p], [a + w + 1 for a in p], lambda X, Y, Z: ((X - p[0]) ** 2 + (Y - p[1]) ** 2 + (Z - p[2]) ** 2 < w * w) & (d(X, Y, Z) >= q - 1.35), m, 'solid')
    p = (c[0] + fx * q, y + 1.7, c[2] + fz * q)                                                                   # the door, with its lip
    for w, m in ((3.4, 'light_gray_concrete'), (2.35, None)): g.fill((p[0] - 6, y, p[2] - 6), (p[0] + 6, y + 6, p[2] + 6), lambda X, Y, Z: (np.abs(-(X - c[0]) * fz + (Z - c[2]) * fx) ** 2 + (Y - p[1]) ** 2 < w * w) & ((X - c[0]) * fx + (Z - c[2]) * fz > 0) & (d(X, Y, Z) > q - 1.7) & (d(X, Y, Z) < q + (.9 if m else 1.5)), m, None)
    for u, e in chifres:                                                                                          # horns lean out and curl up
        a = frente + math.pi / 2; k = u * q; o = (c[0] + math.cos(a) * k - fx * q * .1, c[1] + b * math.sqrt(max(0, 1 - u * u)) - 1, c[2] + math.sin(a) * k - fz * q * .1); L = q * e * 2
        chifre(g, o, (o[0] + math.cos(a) * L * .7 * np.sign(u or .01), o[1] + L * .5, o[2] + math.sin(a) * L * .7 * np.sign(u or .01)), (o[0] + math.cos(a) * L * .75 * np.sign(u or .01), o[1] + L * 1.25, o[2] + math.sin(a) * L * .75 * np.sign(u or .01)), 1.5 * (q / 9) ** .7)
    return c

def nave(g, cx, y, cz):
    """Freeza's ship from the approved arena, standing on its claws, the front to the south. The floor of the hall is y + 9."""
    f = y + 9; lo, hi = (cx - 42, y - 1, cz - 42), (cx + 42, f + 30, cz + 42)
    def part(fn, mat, w='air'): g.fill(lo, hi, lambda X, Y, Z: fn(X - cx - .5, Y - f, Z - cz - .5), mat, w)
    ang = lambda x, z: np.arctan2(z, x)
    casco = lambda x, y_, z: (y_ < 0) & (np.hypot(x, z) < 37 - (y_ / 8) ** 2 * 16) & (y_ > -7); part(casco, lambda X, Y, Z, ax: np.where(np.abs(((ang(X - cx, Z - cz) * 8 / math.pi) % 1) - .5) < .08, g.id('cyan_terracotta'), g.id('light_blue_terracotta')), None)
    part(lambda x, y_, z: (y_ >= 0) & (y_ < 7) & (np.hypot(x, z) < 38), 'black_concrete', None); part(lambda x, y_, z: (np.abs(y_ - 7) < .9) & (np.hypot(x, z) < 39), BR, None)
    def ribs(X, Y, Z, ax): x, z = X - cx - .5, Z - cz - .5; return np.where(np.hypot(x, z) < 13, g.id(BR), np.where(((ang(x, z) * 26 / math.pi) % 1) < .3, g.id('orange_terracotta'), g.id('acacia_planks')))
    teto = lambda r: 7 + 9 * np.sqrt(np.clip(1 - (r / 38) ** 2, 0, 1)); part(lambda x, y_, z: (y_ >= 7) & (y_ < teto(np.hypot(x, z))), ribs, None)
    part(lambda x, y_, z: (x ** 2 + ((y_ - 13) * 1.15) ** 2 + z ** 2 < 100) & (y_ > 8), 'purple_stained_glass', None)
    part(lambda x, y_, z: (y_ >= 0) & (y_ < teto(np.hypot(x, z)) - 1.6) & (np.hypot(x, z) < 34.5), None, None); part(lambda x, y_, z: (x ** 2 + ((y_ - 13) * 1.15) ** 2 + z ** 2 < 72) & (y_ > 8), None, None)
    part(lambda x, y_, z: (np.abs(np.hypot(x, z) - 9.6) < .9) & (np.abs(y_ - teto(9.6)) < 1.2), 'gray_concrete', None)
    for k in range(16):
        a = k / 16 * 2 * math.pi + math.pi / 16; px, pz = math.cos(a) * 37, math.sin(a) * 37
        if k == 4 or k == 3: pass
        if k % 2: part(lambda x, y_, z: ((x - px) ** 2 + (z - pz) ** 2) / 12 + ((y_ - 1.5) / 6) ** 2 < 1, lambda X, Y, Z, ax: np.where(np.abs(Y - f - 1.5) < 2.6, g.id('end_stone'), g.id(BR)), 'air')
        else: part(lambda x, y_, z: (x - px) ** 2 + (z - pz) ** 2 + (y_ - 3.5) ** 2 < 7, 'light_blue_stained_glass', None)
    for k in range(8):                                                                                            # the claws down to the ground
        a = k / 8 * 2 * math.pi + math.pi / 8 + math.pi / 16; ca, sa = math.cos(a), math.sin(a); o = (cx + .5 + ca * 31, f - 4, cz + .5 + sa * 31); chifre(g, o, (o[0] + ca * 10, f - 4, o[2] + sa * 10), (o[0] + ca * 7, y - 1.2, o[2] + sa * 7), 2.3)
    # the hall: checked floor, inner ring with four mouths, the ramp to the south
    part(lambda x, y_, z: (np.floor(y_) == -1) & (np.hypot(x, z) < 34.5), lambda X, Y, Z, ax: np.where(np.abs(np.hypot(X - cx - .5, Z - cz - .5) % 6 - 3) < .5, g.id('polished_deepslate'), np.where(np.hypot(X - cx - .5, Z - cz - .5) < 7, g.id('purple_concrete'), g.id('light_gray_concrete'))), None)
    part(lambda x, y_, z: (np.abs(np.hypot(x, z) - 20) < .8) & (y_ >= 0) & (y_ < teto(np.hypot(x, z)) - 1) & ~((np.minimum(np.abs(x), np.abs(z)) < 3) & (y_ < 6)), lambda X, Y, Z, ax: np.where(np.floor(Y - f) == 4, g.id('purple_terracotta'), g.id('white_concrete')), None)
    g.box(cx - 2, f, cz + 33, cx + 2, f + 4, cz + 39, None); g.box(cx - 3, f, cz + 38, cx + 3, f + 5, cz + 38, 'gray_concrete'); g.box(cx - 2, f, cz + 38, cx + 2, f + 4, cz + 38, None)
    for i in range(10): g.box(cx - 2, f - 1 - i, cz + 37 + i, cx + 2, f - 1 - i, cz + 38 + i, 'light_gray_concrete'); g.box(cx - 2, f - i, cz + 37 + i, cx + 2, f + 4, cz + 38 + i, None) if i else None

def nave_dentro(v, cx, y, cz):
    f = y + 9
    for z in range(cz + 8, cz + 37): [v.set(cx + a, f, z, ('red_carpet', 'yellow_carpet')[abs(a) == 1]) for a in (-1, 0, 1)]
    v.box(cx - 3, f, cz - 3, cx + 3, f, cz + 3, 'polished_blackstone'); v.set(cx, f + 1, cz, 'magenta_concrete'); v.box(cx - 1, f + 2, cz, cx + 1, f + 2, cz, 'magenta_concrete'); v.set(cx, f + 2, cz, stairs('purpur_stairs', 'north')); v.box(cx - 1, f + 3, cz - 1, cx + 1, f + 4, cz - 1, 'purple_concrete'); v.set(cx, f + 5, cz - 1, 'magenta_concrete')
    for k in range(12):
        a = k * math.pi / 6 + .26; x, z = round(cx + math.cos(a) * 17), round(cz + math.sin(a) * 17); v.box(x, f, z, x, f + 9, z, 'quartz_pillar'); v.set(x, f + 5, z, 'sea_lantern')
        a += .26; x, z = round(cx + math.cos(a) * 27), round(cz + math.sin(a) * 27); v.set(x, f - 1, z, 'sea_lantern'); y1 = f + 7; [v.set(x, q, z, 'sea_lantern') for q in range(f + 9, f + 14) if v.get(x, q, z) not in (None, 'minecraft:air') and v.get(x, q - 1, z) in (None, 'minecraft:air')]
    for i in range(5):                                                                                            # healing tanks, west
        x, z = cx - 30, cz - 12 + i * 6; v.box(x - 1, f, z - 1, x + 1, f, z + 1, 'polished_andesite'); v.box(x - 1, f + 1, z - 1, x + 1, f + 4, z + 1, 'lime_stained_glass'); v.box(x, f + 1, z, x, f + 4, z, 'water[level=0]'); v.box(x - 1, f + 5, z - 1, x + 1, f + 5, z + 1, 'polished_andesite'); v.set(x + 2, f, z, 'polished_blackstone'); v.set(x + 2, f + 1, z, 'lime_carpet')
    for i in range(-3, 4):                                                                                        # the soldiers' bunks, east; the bridge, north
        z = cz + i * 4; bed(v, cx + 30, f, z, 'east', 'purple'); v.set(cx + 31, f, z + 1, 'barrel[facing=up,open=false]')
        x = cx + i * 3; v.set(x, f, cz - 30, 'black_concrete'); v.set(x + 1, f, cz - 30, 'gray_concrete'); v.set(x, f + 1, cz - 31, 'light_blue_stained_glass'); v.set(x + 1, f + 1, cz - 31, 'magenta_stained_glass'); chair(v, x, f, cz - 28, 'north', 'cadeira_de_metal')
    for x, z in ((-14, -26), (14, -26), (26, 16)): v.set(cx + x, f, cz + z, 'chest[facing=south,type=single,waterlogged=false]')

def capsula(g, cx, y, cz):
    """Goku's ship: the white ball of Capsule Corp. on its feet, the round windows, the mark, the hatch with its steps to the south."""
    q = 13; c = (cx + .5, y + 14.5, cz + .5); d = lambda X, Y, Z: np.sqrt((X - c[0]) ** 2 + (Y - c[1]) ** 2 + (Z - c[2]) ** 2); lo, hi = [a - q - 1 for a in c], [a + q + 1 for a in c]
    g.fill(lo, hi, lambda X, Y, Z: d(X, Y, Z) < q, lambda X, Y, Z, ax: np.where(np.abs(Y - c[1] + 6) < 1, g.id('light_gray_concrete'), np.where((np.abs(Y - c[1] - 7.5) < .6), g.id('light_gray_concrete'), g.id('white_concrete'))), None); g.fill(lo, hi, lambda X, Y, Z: d(X, Y, Z) < q - 1.4, None, None)
    for yy, b in ((y + 6, 'light_gray_concrete'), (y + 14, 'birch_planks')): g.fill((lo[0], yy, lo[2]), (hi[0], yy, hi[2]), lambda X, Y, Z: d(X, Y, Z) < q - 1.4, b, None)
    for k in range(6):
        t = k * math.pi / 3 + math.pi / 6; p = (c[0] + math.cos(t) * q, c[1] + 2.5, c[2] + math.sin(t) * q)
        for w, m in ((3.2, 'light_gray_concrete'), (2.3, 'light_blue_stained_glass')): g.fill([a - 4 for a in p], [a + 4 for a in p], lambda X, Y, Z: ((X - p[0]) ** 2 + (Y - p[1]) ** 2 + (Z - p[2]) ** 2 < w * w) & (d(X, Y, Z) > q - 1.4), m, 'solid')
    p = (c[0], c[1] + 5, c[2] + q * .92)                                                                          # the mark: a ring with its gap
    for t in np.linspace(0, 6.28, 40): x, yy = p[0] + math.cos(t) * 2.6, p[1] + 1 + math.sin(t) * 2.6; g.fill((x - 1, yy - 1, c[2]), (x + 1, yy + 1, hi[2]), lambda X, Y, Z: (np.abs(X - x) < .6) & (np.abs(Y - yy) < .6) & (d(X, Y, Z) > q - 1.4), 'blue_concrete' if abs(t - .5) > .35 else 'white_concrete', 'solid')
    for k in range(4): a = k * math.pi / 2 + math.pi / 4; ca, sa = math.cos(a), math.sin(a); o = (c[0] + ca * 8, y + 5, c[2] + sa * 8); g.fill([min(o[0], o[0] + ca * 6) - 3, y - 1, min(o[2], o[2] + sa * 6) - 3], [max(o[0], o[0] + ca * 6) + 3, y + 8, max(o[2], o[2] + sa * 6) + 3], lambda X, Y, Z: (cap((X, Y, Z), o, (o[0] + ca * 5, y + 1, o[2] + sa * 5), 1.2, .9) < 0) | ((np.hypot(X - o[0] - ca * 5, Z - o[2] - sa * 5) < 2.4) & (Y < y + 1)), 'gray_concrete', 'air')
    g.box(cx - 2, y + 7, cz + 7, cx + 2, y + 11, cz + 14, None); g.box(cx - 1, y + 6, cz + 9, cx + 1, y + 6, cz + 12, 'light_gray_concrete')
    for i in range(7): g.box(cx - 1, y + 6 - i, cz + 12 + i, cx + 1, y + 6 - i, cz + 12 + i, 'light_gray_concrete')

def capsula_dentro(v, cx, y, cz):
    B = y + 7; v.box(cx, B, cz, cx, B + 6, cz, 'light_gray_concrete')                                              # the gravity machine
    for a, b in ((-1, 0), (1, 0), (0, -1), (0, 1)): v.set(cx + a, B, cz + b, 'gray_concrete'); v.set(cx + a, B + 1, cz + b, 'light_blue_stained_glass'); v.set(cx + a, B + 2, cz + b, 'red_concrete')
    [v.set(cx - 7, q, cz, 'ladder[facing=east,waterlogged=false]') or v.set(cx - 8, q, cz, 'light_gray_concrete') for q in range(B, B + 8)]; v.set(cx + 5, B, cz - 3, 'anvil[facing=north]'); v.set(cx + 5, B, cz - 1, 'anvil[facing=north]')
    U = y + 15; bed(v, cx + 6, U, cz - 5, 'north', 'orange'); v.set(cx + 7, U, cz - 5, 'barrel[facing=up,open=false]'); v.set(cx + 7, U + 1, cz - 5, 'lantern[hanging=false,waterlogged=false]'); rug(v, cx - 3, cz - 3, cx + 3, cz + 3, U, 'light_blue', 'white'); table(v, cx - 1, cz - 1, cx + 1, cz + 1, U); [chair(v, cx, U, cz + 2, 'north'), chair(v, cx, U, cz - 2, 'south')]
    v.set(cx - 5, U, cz + 7, 'chest[facing=north,type=single,waterlogged=false]'); v.box(cx - 2, U, cz - 9, cx + 2, U, cz - 9, 'smooth_quartz'); v.set(cx - 1, U + 1, cz - 9, 'potted_fern')
    for a, b in ((4, 4), (-4, 4), (4, -4), (-4, -4)): v.set(cx + a, y + 14, cz + b, 'sea_lantern'); v.set(cx + a, y + 6, cz + b, 'sea_lantern')

CASAS = ((-23, -17, 14, .5, ((-.55, .4), (.55, .4), (0, .28))), (14, -27, 11, 1.5, ((-.5, .42), (.5, .42))), (29, 2, 10, 2.9, ((-.5, .4), (.5, .4))), (5, 28, 11, -1.6, ((-.5, .4), (.5, .4))), (-26, 18, 9, -.6, ((-.5, .4), (.5, .4))))

def planeta(raio=170, casas=True):
    """casas=False: only the land, what the game's generator makes (NamekTerrain.java)."""
    L = Terra(raio, 118, 16, 77); g = L.g; X, Z = L.X, L.Z; h, n1, n2, n3, prega, w = chao(X, Z)
    def nivel(p, q, pc): a = np.hypot(X - p[0], Z - p[1]); return max(6, round(float(np.percentile(h[(a > q) & (a < q + 14)], pc))))    # each place at the height of the land round it
    lugar = [(*p, q, nivel(p, q, pc)) for p, q, pc in ((NAVE, 44, 70), (VILA, 47, 55), (CAPSULA, 20, 50), ((0, 0), 16, 50), (GURU, 30, 35))]; print(lugar); perto = np.full(h.shape, 99.)
    for x, z, q, y in lugar: d = np.hypot(X - x, Z - z) + n2 * 4 + prega * .8; h = y + (h - y) * suave(q, q + 9, d); perto = np.minimum(perto, d - q)
    h = np.floor(h); borda = np.zeros(h.shape, bool)
    for a in (0, 1):
        for s in (1, -1): borda |= h - np.roll(h, s, a) > 3
    areia = (n2 > .40) & (n3 > -.3); pe = np.zeros(h.shape, bool)
    for a in (0, 1):
        for s in (1, -1, 2, -2): pe |= np.roll(h, s, a) - h > 4
    topo = L.ids(GR, (areia, SD), (areia & (n3 > .45), RK), (pe & (n3 > -.2), SD), (h < 1, SD), (h < -2, S + 'namek_rock'), (borda & (prega > .2), RL))
    meio = L.ids(RK, (prega > .12, RL), (prega > .55, 'white_terracotta'), (prega < -.7, SD)); L.poe(h, topo, meio)
    ervas = (topo == g.id(GR)); L.planta(ervas & (perto > -8), .10, 'short_grass', 31)
    # the drums of rock, one each cell of 62 when the land is plain
    for i in range(-3, 4):
        for k in range(-3, 4):
            a, b, c = (float(h32(i, k, s)) for s in (41, 42, 43)); x, z = round(i * 56 + (a - .5) * 34), round(k * 56 + (b - .5) * 34)
            if max(abs(x), abs(z)) > raio - 22 or c < .22: continue
            s = 5 + 8 * a * c + 2 * b; y = L.em(x, z)
            if min(math.hypot(x - u, z - o) - q for u, o, q, _ in lugar) < s * 1.6 + 5: continue
            pedra(g, x, z, y, s, round(18 + 30 * c + s), i * 31 + k)
            if s > 6.5: ajisa(L, x, z, 9 + int(a * 7), 3.4, y + round(18 + 30 * c + s) - 1)
    # the trees: groves, and one alone here and there
    for i in range(-raio // 9, raio // 9 + 1):
        for k in range(-raio // 9, raio // 9 + 1):
            a, b, c = (float(h32(i, k, s)) for s in (51, 52, 53)); x, z = round(i * 9 + a * 7), round(k * 9 + b * 7)
            if max(abs(x), abs(z)) > raio - 7: continue
            u, o = x + raio, z + raio; bosque = onda(np.array([x]), np.array([z]), 60, 2, 54)[0]
            if c > .10 + .5 * max(0, bosque) or not ervas[u, o] or borda[u, o] or perto[u, o] < -3 or g.get(x, L.em(x, z) + 9, z): continue
            ajisa(L, x, z, 9 + int(a * 12), 2.6 + 2.2 * b)
    # Guru: the needle, his house on top, a ledge winding up
    gx, gz = GURU; gy = L.em(gx, gz); H = 50; pedra(g, gx, gz, gy, 21, H, 5, 1.0, .7)
    for j, (a, s) in enumerate(((.8, 9), (2.6, 7), (4.4, 8), (5.5, 5))): pedra(g, round(gx + math.cos(a) * 27), round(gz + math.sin(a) * 27), gy, s, 20 + 7 * j, 60 + j)
    for i in range(H * 5):
        t = i / 5 / H; a = t * 4.6 * math.pi + 1.2; q = 21 * float(np.interp(t, [0, .12, .45, .8, .93, 1], [1.5, 1.1, .74, .8, 1.02, .98])) + 1.2; x, z = gx + math.cos(a) * q, gz + math.sin(a) * q; yy = gy + int(i / 5); g.fill((x - 3, yy - 2, z - 3), (x + 3, yy, z + 3), lambda X, Y, Z: np.hypot(X - x, Z - z) < 1.9 + (Y - yy) * .4, RL, 'air'); g.fill((x - 2, yy + 1, z - 2), (x + 2, yy + 4, z + 2), lambda X, Y, Z: np.hypot(X - x, Z - z) < 1.9, None, None)
    if not casas: return g.to_vox(), {}
    ty = gy + H; casa(g, gx, ty, gz, 14, .6, ((-.55, .5), (.55, .5)), 8, .95)
    vx, vz = VILA; vy = L.em(vx, vz) + 1
    for x, z, q, a, ch in CASAS: casa(g, vx + x, vy, vz + z, q, a, ch)
    casa(g, vx - 38, vy, vz - 26, 8, .5, ((-.5, .4), (.5, .4)), 4)
    cx, cz = CAPSULA; nx, nz = NAVE; cy, ny = L.em(cx, cz) + 1, L.em(nx, nz) + 1; capsula(g, cx, cy, cz); nave(g, nx, ny, nz)
    v = g.to_vox(); nave_dentro(v, nx, ny, nz); capsula_dentro(v, cx, cy, cz)
    for i, (x, z, q, a, ch) in enumerate(CASAS + ((-190, 140, 14, .6, 0),)):                                       # each house lived in
        x, z = vx + x, vz + z; y = vy if ch else ty; fx, fz = math.cos(a), math.sin(a); e = q - 3; px = lambda u, w: (round(x - fx * u - fz * w), round(z - fz * u + fx * w))
        rug(v, x - 2, z - 2, x + 2, z + 2, y, 'light_blue' if i % 2 else 'cyan', 'white'); a_, b_ = px(e - 1, 0); v.set(a_, y, b_, 'smooth_quartz'); v.set(a_, y + 1, b_, 'potted_blue_orchid')
        for w, s in ((-(e - 1), 'chest[facing=south,type=single,waterlogged=false]' if i % 2 == 0 else 'barrel[facing=up,open=false]'), (e - 1, 'potted_warped_fungus')): a_, b_ = px(1, w); v.set(a_, y, b_, s)
        if ch: table(v, x - 1, z - 1, x + 1, z + 1, y); chair(v, x, y, z + 2, 'north'); chair(v, x, y, z - 2, 'south')
        else: v.box(x - 2, y, z - 1, x + 2, y, z + 1, 'smooth_quartz'); v.box(x - 1, y + 1, z, x + 1, y + 1, z, 'white_wool'); v.box(x - 2, y + 1, z - 1, x - 2, y + 5, z + 1, 'smooth_quartz')   # Guru's seat
        for u, w in ((-.6, .5), (-.6, -.5), (.6, .5), (.6, -.5)):
            a_, b_ = px(e * u, e * w); v.set(a_, y - 1, b_, 'sea_lantern'); t_ = [k for k in range(y + 3, y + 30) if v.get(a_, k, b_) not in (None, 'minecraft:air')]
            if t_: v.set(a_, t_[0] - 1, b_, 'lantern[hanging=true,waterlogged=false]')
        t_ = [k for k in range(y + 3, y + 30) if v.get(x, k, z) not in (None, 'minecraft:air')]; v.set(x, t_[0] - 1, z, 'lantern[hanging=true,waterlogged=false]') if t_ else None
    # the village's square: the stone table, the garden where they plant the ajisas, the pool
    for x in range(-7, 8):
        for z in range(-7, 8):
            r = math.hypot(x, z)
            if r < 7.2 and v.get(vx + x, vy - 1, vz + z): v.set(vx + x, vy - 1, vz + z, SD if r > 5.5 or (x * z) % 3 else RK); v.b.pop((vx + x, vy, vz + z), None)
    for k in range(6): a = k * math.pi / 3; x, z = vx + round(5 * math.cos(a)), vz + round(5 * math.sin(a)); v.set(x, vy, z, RL)
    v.box(vx - 1, vy, vz - 1, vx + 1, vy, vz + 1, RL); v.box(vx - 1, vy + 1, vz - 1, vx + 1, vy + 1, vz + 1, slab('smooth_quartz_slab'))
    for i in range(5):
        for k in range(4):
            x, z = vx + 20 + i * 3, vz + 18 + k * 3; y = L.em(x, z) + 1
            if v.get(x, y - 1, z) is None or v.get(x, y, z) not in (None, 'minecraft:short_grass'): continue
            v.set(x, y - 1, z, 'coarse_dirt'); v.box(x, y, z, x, y + 1, z, 'birch_fence'); v.set(x, y + 2, z, LEAF)
    return v, dict(tints=dict(grass=(136, 226, 255), foliage=(70, 132, 246), water=(176, 255, 74)))
