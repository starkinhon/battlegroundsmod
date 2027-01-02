"""Deserto Vermelho: banded red mesas over red sand; Babidi's ship standing in its pit, Raditz's crater, the Capsule ship that fell."""
import math
import numpy as np
from ruido import Terra, onda, suave, h32, junta, S
from grid import Grid
from arena_esferas import ball, boulder
from furni import stairs, slab, rug, hang, bed, door, bookshelf_wall
from moveis import chair, table
WH, LG, AZ, CR = 'white_concrete', 'light_gray_concrete', 'blue_stained_glass', 'yellow_terracotta'
POD, QUEDA = (70, 56), (-70, 62)
LP = 'lantern[hanging=true,waterlogged=false]'
raio = lambda X, Z, x=0, z=0: np.hypot(X - x - .5, Z - z - .5)
ang = lambda X, Z, x=0, z=0: np.arctan2(Z - z - .5, X - x - .5) / (2 * math.pi) + .5
N1, N2, N3, N4 = -12, -21, -30, -45                                  # first air of each floor, from the top

def nave():
    """Babidi's ship. y 0 = the desert's first air; the hull shows from the pit's floor (y -12) up."""
    g = Grid((-28, -48, -28), (28, 24, 28), 21); lo, hi = (-28, -14, -28), (28, 24, 28)
    perf = lambda Y: np.interp(Y, [-13, -11, -9, -4, -3, -1.5, 2, 5, 7.5, 8, 10, 14, 17], [18, 17.2, 15.6, 15.2, 16.4, 16.2, 14.2, 10.8, 6, 3.8, 3.3, 2.4, 1])
    def cor(X, Y, Z, ax):
        a = ang(X, Z); p = np.floor(Y); c = np.full(np.broadcast_shapes(X.shape, Y.shape, Z.shape), g.id(WH), np.uint16); f = lambda m, b: c.__setitem__(np.broadcast_to(m, c.shape), g.id(b)); nerv = (np.abs(((a * 12) % 1) - .5) > .41)
        f((p >= -9) & (p <= -5) & ~nerv, 'blue_concrete'); f((p >= -8) & (p <= -6) & ~nerv, AZ); f((p >= -1) & (p <= 6) & ~nerv, CR); f((p == 2) & ~nerv, 'orange_terracotta'); f(p <= -11, LG); f((p == -3) | (p == -4), LG); f((p >= 8) & (p % 3 == 0), 'blue_concrete'); f(p >= 15, 'red_concrete'); return c
    g.fill(lo, hi, lambda X, Y, Z: raio(X, Z) < perf(Y), cor)
    for s in (-1, 1):                                                                                             # the two side towers and the arms that hold them
        x = s * 20; t = lambda X, Z: raio(X, Z, x, 0); g.box(min(x, s * 13), -8, -2, max(x, s * 13), -5, 2, LG); g.box(min(x, s * 13), 0, -1, max(x, s * 13), 1, 1, WH)
        g.fill((x - 6, -13, -6), (x + 6, 7, 6), lambda X, Y, Z: t(X, Z) < np.interp(Y, [-13, -11, -10, 6, 6.5, 8], [5.8, 5.4, 4.5, 4.5, 4.9, 4.9]), lambda X, Y, Z, ax: np.where((np.abs(((ang(X, Z, x, 0) * 8) % 1) - .5) < .30) & (np.floor(Y) % 4 != 0) & (Y > -9) & (Y < 6), g.id('light_blue_stained_glass'), g.id(WH)))
        g.fill((x - 4, -9, -4), (x + 4, 6, 4), lambda X, Y, Z: t(X, Z) < 3.3, 'blue_concrete'); g.fill((x - 6, 8, -6), (x + 6, 15, 6), lambda X, Y, Z: t(X, Z) ** 2 + ((Y - 8) * .85) ** 2 < 22, 'blue_concrete'); g.fill((x - 6, 8, -6), (x + 6, 15, 6), lambda X, Y, Z: (t(X, Z) ** 2 + ((Y - 8) * .85) ** 2 < 22) & (np.abs(((ang(X, Z, x, 0) * 4) % 1) - .5) > .42), WH); g.box(x, 13, 0, x, 15, 0, 'end_rod[facing=up]')
    # the rooms: each a round hall with its own light; hull and floors between
    def sala(y0, alto, r, piso, parede, faixa, teto=WH):
        g.fill((-r - 3, y0 - 1, -r - 3), (r + 3, y0 + alto, r + 3), lambda X, Y, Z: raio(X, Z) < r + 1.8, parede, None); g.fill((-r - 1, y0 + alto, -r - 1), (r + 1, y0 + alto, r + 1), lambda X, Y, Z: raio(X, Z) < r + 1, WH); g.fill((-r, y0, -r), (r, y0 + alto - 1, r), lambda X, Y, Z: raio(X, Z) < r, 'air')
        g.fill((-r - 1, y0 - 1, -r - 1), (r + 1, y0 - 1, r + 1), lambda X, Y, Z: raio(X, Z) < r + .5, lambda X, Y, Z, ax: np.where(np.abs(raio(X, Z) - r * .55) < .6, g.id(faixa), np.where(raio(X, Z) > r - 1.6, g.id(faixa), np.where((np.floor(X + 60) % 4 == 0) | (np.floor(Z + 60) % 4 == 0), g.id('light_gray_concrete' if piso == WH else 'polished_blackstone'), g.id(piso)))))
        g.fill((-r - 1, y0, -r - 1), (r + 1, y0 + alto - 1, r + 1), lambda X, Y, Z: (raio(X, Z) >= r) & (raio(X, Z) < r + 1.6) & (np.abs(((ang(X, Z) * 16) % 1) - .5) > .40), teto); g.fill((-r - 1, y0 + 3, -r - 1), (r + 1, y0 + 3, r + 1), lambda X, Y, Z: (raio(X, Z) >= r) & (raio(X, Z) < r + 1.6), faixa)
    sala(N1, 8, 13, WH, 'light_blue_concrete', 'blue_concrete'); sala(N2, 7, 14, 'blackstone', 'cyan_terracotta', 'cyan_concrete', 'light_gray_concrete'); sala(N3, 7, 14, 'polished_blackstone', 'purple_concrete', 'magenta_concrete', LG); sala(N4, 13, 18, 'deepslate_tiles', 'blue_concrete', 'purple_concrete', LG)
    g.fill((-6, N1, 11), (6, N1 + 6, 20), lambda X, Y, Z: (np.where(Y - N1 > 2.6, np.hypot(X - .5, Y - N1 - 2.6), np.abs(X - .5)) < 3.4) & (Z > 13), 'red_concrete'); g.fill((-6, N1, 10), (6, N1 + 6, 20), lambda X, Y, Z: np.where(Y - N1 > 2.2, np.hypot(X - .5, Y - N1 - 2.2), np.abs(X - .5)) < 2.2, None)
    g.box(-3, N1 + 6, 12, 3, N1 + 11, 17, 'red_concrete'); [g.set(-2 + j, N1 + 10 - i, 17, 'yellow_concrete') for i, q in enumerate(('X...X', 'XX.XX', 'X.X.X', 'X...X')) for j, c in enumerate(q) if c == 'X']      # Majin's M over the door
    v = g.to_vox(); B = v.box
    for x in range(-2, 4):
        for z in range(9, 21):
            for q in range(N1, N1 + 5):
                if v.get(x, q, z) is None: v.set(x, q, z, 'air')
    # the ladders, each on the other side, so every hall is crossed
    for y1, y0, x in ((N1, N2, -12), (N2, N3, 12), (N3, N4, -13)):
        f, d = ('east', -1) if x < 0 else ('west', 1)
        for q in range(y0, y1): v.set(x, q, 0, 'ladder[facing=%s,waterlogged=false]' % f); v.set(x + d, q, 0, 'light_gray_concrete')
        for a, b in ((0, 1), (0, -1), (-d, 1), (-d, -1), (-2 * d, 0)): v.set(x + a, y1, b, 'iron_bars') if (a, b) != (-2 * d, 0) else None
    for y, h, cor_, n in ((N1, 8, 'sea_lantern', 12), (N2, 7, 'verdant_froglight[axis=y]', 8), (N3, 7, 'pearlescent_froglight[axis=y]', 10), (N4, 13, 'pearlescent_froglight[axis=y]', 16)):
        for k in range(n): a = k * 2 * math.pi / n + .3; r = 9 if y != N4 else 14; v.set(round(math.cos(a) * r), y + h, round(math.sin(a) * r), cor_)
    # Pui Pui's hall is bare; Yakon's has the dark stones of his planet; Dabura's the throne; the last one the shell with Buu in it
    for x, z, q in ((-6, -7, 3), (5, -9, 2), (8, 4, 2), (-8, 6, 2)): [v.set(x + a, N2 + b, z + c, 'blackstone' if (a + b + c) % 3 else 'gilded_blackstone') for a in range(-q, q + 1) for b in range(q) for c in range(-q, q + 1) if a * a + 2 * b * b + c * c < q * q]
    B(-3, N3, -12, 3, N3, -9, 'polished_blackstone_bricks'); B(-1, N3 + 1, -12, 1, N3 + 4, -12, 'purple_concrete'); v.set(0, N3 + 1, -11, S + 'cadeira_de_metal[facing=south]'); [v.set(x, N3 + 1, -10, 'soul_lantern[hanging=false,waterlogged=false]') for x in (-3, 3)]; rug(v, -1, -8, 1, 8, N3, 'magenta', 'purple'); bookshelf_wall(v, 8, -9, 9, -9, N3, N3 + 2); v.set(-8, N3, -8, 'chest[facing=south,type=single,waterlogged=false]'); v.set(-7, N3, -8, 'enchanting_table')
    y = N4; [v.set(x, y + (1 if math.hypot(x, z) < 5.4 else 0), z, 'purple_concrete' if 5.4 <= math.hypot(x, z) < 7 else 'polished_blackstone') for x in range(-7, 8) for z in range(-7, 8) if math.hypot(x, z) < 7]; [v.set(x, y, z, 'polished_blackstone') for x in range(-5, 6) for z in range(-5, 6) if math.hypot(x, z) < 5.4]
    for x in range(-5, 6):
        for z in range(-5, 6):
            for q in range(0, 10):
                d = (x * x + z * z) / 13.5 + ((q - 4.4) / 4.9) ** 2
                if d < 1: v.set(x, y + 2 + q, z, 'pink_concrete' if (math.atan2(z, x) * 5 / math.pi + q * .3) % 1 > .22 else 'magenta_concrete')
    for k in range(6): a = k * math.pi / 3; x, z = round(math.cos(a) * 5), round(math.sin(a) * 5); B(x, y + 2, z, x, y + 3, z, 'iron_block'); v.set(x, y + 4, z, 'end_rod[facing=up]')
    for k in range(4): a = k * math.pi / 2 + .785; x, z = round(math.cos(a) * 13), round(math.sin(a) * 13); B(x, y, z, x, y + 12, z, 'polished_blackstone'); v.set(x, y + 4, z, 'pearlescent_froglight[axis=y]'); v.set(x, y + 9, z, 'pearlescent_froglight[axis=y]')
    B(-2, y, -17, 2, y, -15, 'polished_blackstone_bricks'); v.set(0, y + 1, -16, 'light_blue_stained_glass'); [v.set(x, y + 1, -16, 'chest[facing=south,type=single,waterlogged=false]') for x in (-2, 2)]
    return v

def pod():
    """The Saiyan pod: a white ball with its red window."""
    g = Grid((-5, -3, -5), (5, 8, 8), 3); e = lambda X, Y, Z: np.sqrt((X - .5) ** 2 + (Y - 2) ** 2 + (Z - .5) ** 2)
    g.fill((-5, -3, -5), (5, 7, 5), lambda X, Y, Z: e(X, Y, Z) < 3.6, lambda X, Y, Z, ax: np.where((np.abs(X - .5) > 2.4) & (np.abs(Y - 2) < 1.2), g.id(LG), g.id(WH))); g.fill((-5, -3, -5), (5, 7, 5), lambda X, Y, Z: e(X, Y, Z) < 2.4, 'air')
    g.fill((-5, 0, 1), (5, 5, 5), lambda X, Y, Z: (np.hypot(X - .5, Y - 2.4) < 1.8) & (e(X, Y, Z) < 3.6), 'air'); g.fill((-5, 4, 0), (5, 7, 7), lambda X, Y, Z: (np.abs(X - .5) < 2) & (np.abs(Y - 5.5) < .6) & (Z > 2), WH); g.box(0, 5, 3, 0, 5, 5, 'red_stained_glass'); v = g.to_vox(); v.set(0, 0, 0, S + 'cadeira_de_metal[facing=south]'); v.set(-1, 0, -1, 'chest[facing=south,type=single,waterlogged=false]'); v.set(0, 3, -1, 'sea_lantern'); return v

def caida():
    """A round Capsule ship on its side in the sand, its shell torn open."""
    g = Grid((-14, -8, -14), (14, 18, 14), 4); n = np.array((.42, .82, -.38)); n = n / np.linalg.norm(n); R = 9.4; c = (.5, 3.5, .5)
    e = lambda X, Y, Z: np.sqrt((X - c[0]) ** 2 + (Y - c[1]) ** 2 + (Z - c[2]) ** 2); h = lambda X, Y, Z: (X - c[0]) * n[0] + (Y - c[1]) * n[1] + (Z - c[2]) * n[2]; lo, hi = (-12, -7, -12), (12, 14, 12)
    g.fill(lo, hi, lambda X, Y, Z: e(X, Y, Z) < R, lambda X, Y, Z, ax: np.where(np.abs(h(X, Y, Z)) < .9, g.id('gray_concrete'), np.where(np.abs(h(X, Y, Z) - 5.2) < .7, g.id('blue_concrete'), g.id(WH)))); g.fill(lo, hi, lambda X, Y, Z: e(X, Y, Z) < R - 1.5, 'air'); g.fill(lo, hi, lambda X, Y, Z: (e(X, Y, Z) < R - 1.4) & (Y < 1), 'light_gray_concrete')
    bur = lambda X, Y, Z: (X - 5.4) ** 2 + ((Y - 4) * .85) ** 2 + (Z - 7) ** 2 < 17 + 7 * np.sin(X * 1.7 + Y * 2.1); g.fill(lo, hi, lambda X, Y, Z: bur(X, Y, Z) & (Y > 1), 'air', 'solid')
    for x, y, z in ((-4, 8, 6), (4, 9, -5), (-7, 5, -4)): g.fill((x - 2, y - 2, z - 2), (x + 3, y + 3, z + 3), lambda X, Y, Z: (np.sqrt((X - x - .5) ** 2 + (Y - y - .5) ** 2 + (Z - z - .5) ** 2) < 2.3) & (e(X, Y, Z) > R - 1.6), 'cyan_stained_glass', 'solid')
    v = g.to_vox(); v.set(-3, 1, -4, S + 'cadeira_de_metal[facing=west]'); v.box(-5, 1, -5, -5, 1, -3, 'iron_block'); v.set(-5, 2, -4, S + 'televisao[facing=east]'); v.set(-5, 2, -5, 'lever[face=floor,facing=east,powered=false]'); v.set(0, 1, -6, 'chest[facing=south,type=single,waterlogged=false]'); v.set(-1, 1, -6, 'barrel[facing=up,open=false]'); bed(v, -5, 1, 1, 'west', 'light_blue'); v.set(2, 1, -5, 'redstone_lamp[lit=true]'); v.set(-2, 1, 3, 'orange_wool'); return v

FAIXAS = ['red_sandstone', 'red_sandstone', 'terracotta', 'orange_terracotta', 'orange_terracotta', 'smooth_red_sandstone', 'red_terracotta', 'orange_terracotta', 'white_terracotta', 'orange_terracotta', 'terracotta', 'red_terracotta', 'orange_terracotta', 'orange_terracotta', 'yellow_terracotta', 'smooth_red_sandstone']

def deserto(raio_=170):
    L = Terra(raio_, 84, 26, 91); g = L.g; X, Z = L.X, L.Z; n1, n2, n3 = onda(X, Z, 170, 2, 701), onda(X, Z, 42, 3, 702), onda(X, Z, 9, 2, 703)
    r = np.hypot(X, Z) + n2 * 4; rp, rq = np.hypot(X - POD[0], Z - POD[1]), np.hypot(X - QUEDA[0], Z - QUEDA[1]); per = suave(42, 66, r) * suave(20, 40, rp) * suave(20, 42, rq); duna = np.abs(onda(X + n2 * 14, Z * .55, 40, 2, 704)); h = 6 + (n1 * 5 + (1 - duna) * 5 - 2.5) * per
    m = onda(X, Z, 92, 2, 705) + .05 * n2 + .05 * n3; q = np.zeros(h.shape)
    for a, alt in ((.24, 12), (.31, 16), (.40, 14), (.5, 12)): q += alt * suave(a, a + .012, m)
    h = h + q * per ** 2; h = np.where(rp < 16, np.maximum(h - 5 * suave(9, 4, rp) - 0, 0) + 2.4 * np.exp(-((rp - 10.5) / 2.2) ** 2), h)
    sulco = (np.abs(X - QUEDA[0] - (Z - QUEDA[1]) * .5) < 4) & (Z > QUEDA[1]) & (Z < QUEDA[1] + 34); h = np.where(sulco, h - 2 * suave(34, 6, Z - QUEDA[1]), h)
    # the pit: two ledges, a ramp winding down on the south side
    poco = np.where(r < 27.5, -13, np.where(r < 32, -7, np.where(r < 37, -1, 99))); a = np.arctan2(X, Z); fr = np.hypot(X, Z); poco = np.where(np.abs(X - .5) < 3.2 + .3 * n3, np.where((Z > 17), np.clip(-13 + (Z - 24) * .85, -13, 6), poco), poco); h = np.minimum(h, 7 + poco)
    h = np.floor(h); p = np.pad(h, 1, mode='edge'); dv = np.maximum.reduce([h - p[:-2, 1:-1], h - p[2:, 1:-1], h - p[1:-1, :-2], h - p[1:-1, 2:]]); rocha = (dv > 1) & ((q > 3) | (r < 42)) | (dv > 2)
    topo = L.ids('red_sand', (rocha | (q > 4), 'red_sandstone'), ((q > 4) & (n3 > .15), 'red_sand'), ((r < 30), 'packed_mud'), ((r < 30) & (n3 > .1), 'red_sand'), ((rp < 9), 'coarse_dirt'), ((rp < 6) & (n3 > 0), 'blackstone'), (~rocha & (onda(X, Z, 30, 2, 706) > .45) & (q < 1) & (r > 45), 'smooth_red_sandstone')); L.poe(h, topo, L.ids('red_sandstone'), nivel=-99)
    A = g.a; ys = np.arange(g.lo[1], g.hi[1] + 1)[None, :, None] + np.round(n2 * 2.2)[:, None, :]; tab = np.array([g.id(b) for b in FAIXAS], np.uint16); k = (A == g.id('red_sandstone')); A[k] = tab[(np.broadcast_to(ys, A.shape)[k].astype(int)) % len(FAIXAS)]
    areia = topo == g.id('red_sand'); L.planta(areia & (r > 40), .012, 'dead_bush', 61); N = raio_ // 11
    for i in range(-N, N + 1):
        for j in range(-N, N + 1):
            a, b, c = (float(h32(i, j, s)) for s in (91, 92, 93)); x, z = round(i * 11 + a * 8), round(j * 11 + b * 8); u, o = x + raio_, z + raio_
            if max(abs(x), abs(z)) > raio_ - 6 or r[u, o] < 44 or rp[u, o] < 20 or rq[u, o] < 18 or dv[u, o] > 2: continue
            y = int(h[u, o])
            if c < .10: boulder(g, x, y, z, 1.5 + 2.6 * b, [('red_sandstone', 2), ('orange_terracotta', 2), ('smooth_red_sandstone', 1)], .8)
            elif c < .17 and q[u, o] < 1:
                H = 4 + int(a * 4); g.box(x, y + 1, z, x, y + H, z, 'green_terracotta'); g.box(x - 2, y + 3, z, x, y + 3, z, 'green_terracotta'); g.box(x - 2, y + 3, z, x - 2, y + 5, z, 'green_terracotta'); g.box(x, y + 2, z, x + 2, y + 2, z, 'green_terracotta'); g.box(x + 2, y + 2, z, x + 2, y + 4, z, 'green_terracotta')
    v = g.to_vox(); junta(v, nave(), 0, 7, 0); junta(v, pod(), POD[0], 3, POD[1]); junta(v, caida(), QUEDA[0], 7, QUEDA[1])
    return v, dict(tints=dict(grass=(190, 200, 90), foliage=(160, 180, 80), water=(80, 180, 220)))
