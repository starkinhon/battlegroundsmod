"""The six Naruto souls in the very place of their scene in the anime (Stark 2026-12-31: "na mesma regra e estilo das de Dragon
Ball"), on the bones of arena_lugares: one flat level of fight, 41 solid blocks over bedrock, things to break standing far
from each other and the scenery outside the invisible wall. No faces, statues or bodies. The skies are the game's (ceus/*.glsl).

  estadio   Naruto     the stadium of the Chunin finals, where he beats Neji
  ruina     Sasuke     the top of the Uchiha hideout after Kirin: torn walls under the storm, the woods in black flames
  campo     Kakashi    the Third Training Ground at sunset: the three posts, the memorial stone, the river
  mata      Shikamaru  the Nara clan's forest, where he buries Hidan: huge mossy trunks, the paper bombs on their wires
  jardim    Ino        the Yamanaka flower shop and its garden, in the middle of Konoha
  areia     Gaara      inside Sunagakure on the night of Deidara: round clay houses, the Kazekage's residence, the cliffs"""
import math
import numpy as np
from grid import fbm, cap, bent
from arena_lugares import Land, spots, end, R, EXT
from arena_esferas import ball, boulder, lake, core_solid

S = 'soulsbattlegrounds:'
P = '[persistent=true]'
FOLHA = tuple(S + b + P for b in ('folhas_da_folha_clara', 'folhas_da_folha', 'folhas_da_folha_escura'))
PINHO = tuple(S + b + P for b in ('folhas_da_folha_escura', 'folhas_de_pinheiro', 'folhas_de_pinheiro_escura'))
# far off, whole blocks: leaves show every face between them and cost the game five times more
LONGE = (S + 'caule_gigante', 'moss_block', 'green_terracotta')
PINHO_LONGE = ('moss_block', S + 'agulhas_de_pinheiro_japones', S + 'agulhas_de_pinheiro_japones')
SAKURA = tuple(S + b + P for b in ('folhas_de_sakura_branca', 'folhas_de_sakura_clara', 'folhas_de_sakura_escura'))
# the pixels of GNU Unifont
KAZE = (0x0, 0x3ff8, 0x2008, 0x20e8, 0x2f08, 0x2108, 0x2fe8, 0x2928, 0x2928, 0x2fe8, 0x2108, 0x2124, 0x41f5, 0x5e15, 0x2, 0x0)
HANA = (0x410, 0x410, 0x7fff, 0x410, 0x410, 0x440, 0x840, 0x846, 0x1878, 0x2840, 0x4840, 0x840, 0x841, 0x841, 0x83f, 0x0)

def whole(Y, *q): return np.floor(np.broadcast_to(Y, np.broadcast_shapes(*(t.shape for t in q)))).astype(int)

def glyph(put, rows, u, v, big):
    """put(u, v) paints one block; (u, v) the top left corner."""
    for j, row in enumerate(rows):
        for i in range(16):
            if row >> (15 - i) & 1:
                for p in range(big):
                    for q in range(big): put(u + i * big + p, v - j * big - q)

def crown(g, lobes, tones):
    """Balls of leaves painted together: light on the heads, dark underneath."""
    c = np.array([p for p, _ in lobes], float); q = np.array([r for _, r in lobes]); rng = g.rng; ph = rng.uniform(0, 6, 3); ids = [g.id(t) for t in tones]
    def f(X, Y, Z):
        e = .10 * np.sin(X * 1.1 + ph[0]) * np.sin(Z * 1.2 + ph[1]) + .08 * np.sin(Y * 1.4 + X * .5 + ph[2]); return np.any([((X - p[0]) ** 2 + ((Y - p[1]) * 1.12) ** 2 + (Z - p[2]) ** 2) < (r * (1 + e)) ** 2 for p, r in zip(c, q)], axis=0)
    def m(X, Y, Z, ax):
        b = np.full(np.broadcast_shapes(X.shape, Y.shape, Z.shape), -9.)
        for p, r in zip(c, q): b = np.where((X - p[0]) ** 2 + ((Y - p[1]) * 1.12) ** 2 + (Z - p[2]) ** 2 < (r * 1.2) ** 2, np.maximum(b, (Y - p[1]) / r + .25 * (X - p[0]) / r), b)
        return np.where(b > .42, ids[0], np.where(b > -.20, ids[1], ids[2]))
    g.fill((c - q[:, None] * 1.25).min(0), (c + q[:, None] * 1.25).max(0), f, m, 'air')

def tree(L, x, z, s, k, tones=FOLHA, log='oak_wood', y0=None, lobes=5):
    """A round tree: trunk k tall, a crown of lobes about s wide."""
    g = L.g; rng = g.rng; y0 = L.at(x, z) if y0 is None else y0; w = max(.75, s * .17); top = np.array([x + .5 + rng.uniform(-1, 1), y0 + k, z + .5 + rng.uniform(-1, 1)]); b = np.array([x + .5, y0 - 1., z + .5])
    g.fill(np.minimum(b, top) - w - 2, np.maximum(b, top) + w + 2, lambda X, Y, Z: cap((X, Y, Z), b, top, w * 1.35, w * .8) < 0, log)
    t0 = rng.uniform(0, 6); n = [(top + (0, s * .45, 0), s)]
    for t in t0 + np.arange(lobes) * 2 * math.pi / max(1, lobes): n.append((top + (math.cos(t) * s * .82, s * rng.uniform(-.05, .42), math.sin(t) * s * .82), s * rng.uniform(.56, .74)))
    crown(g, n, tones)

def bush(g, x, y, z, q, tones=FOLHA): crown(g, [((x, y + q * .5, z), q), ((x + q * .8, y + q * .35, z + .7), q * .72)], tones)

def wood(L, n, r0, r1, s0, s1, k0, k1, ok=lambda x, z: True, gap=1.25, tones=FOLHA, log='oak_wood', tries=4000, far=160, solid=LONGE):
    """n trees between two radii, none standing in another."""
    rng = L.g.rng; put = []
    for _ in range(tries):
        if len(put) >= n: break
        t = rng.uniform(0, 2 * math.pi); q = math.sqrt(rng.uniform(r0 * r0, r1 * r1)); x, z = round(math.cos(t) * q), round(math.sin(t) * q); s = rng.uniform(s0, s1)
        if q - s * 1.6 < 112 or q + s * 1.5 > 207 or not ok(x, z) or any((x - u) ** 2 + (z - w) ** 2 < ((s + v) * gap) ** 2 for u, w, v in put): continue
        put.append((x, z, s)); tree(L, x, z, s, int(rng.integers(k0, k1)), tones if q < far else solid, log)
    return put

def rubble(L, x, z, s, mat, n=5):
    rng = L.g.rng
    for _ in range(n): boulder(L.g, x + rng.uniform(-s, s), L.at(x, z), z + rng.uniform(-s, s), rng.uniform(.35, .75) * s, mat, rng.uniform(.7, 1.2))

# ---- Naruto -----------------------------------------------------------------------------------------------------------
def estadio():
    L = Land(9410, 90); g = L.g; rng = g.rng; X, Z, r = L.X, L.Z, L.r; WL, W2, W3 = S + 'fachada_creme', S + 'pedra_da_estatua', S + 'pedra_da_estatua_musgo'; RF, RD = S + 'toldo_vermelho', 'red_concrete'
    n1, n2, n3 = L.n(44, 3, 1), L.n(15, 3, 2), L.n(5, 2, 3); t = (np.degrees(np.arctan2(X, -Z)) + 360) % 360
    path = (np.abs(((t + 22.5) % 90) - 45) * r * .01745 < 11) & (r > 150); plaza = (r > 140) & (r < 178)
    joint = (np.floor(r) % 7 == 0)
    top = L.ids((n2 + n3 * .5 > .42, S + 'fachada_caramelo'), ((n1 + n2 * .6 < -.02), 'grass_block'), ((n1 + n2 * .6 < -.38), 'moss_block'), (r > 140, S + 'kaioh_grama'), (plaza | path, S + 'areia_molhada'), ((plaza | path) & joint, 'smooth_sandstone'), base='packed_mud')
    L.lay(np.zeros(r.shape), top, [('packed_mud', 2), ('dirt', 3), ('coarse_dirt', 3), ('stone', 6), ('andesite', 5), ('stone', 8), ('tuff', 7), ('deepslate', 10)])
    L.strew((top == g.id('grass_block')) & (r < R), .10, 'short_grass')
    # the bowl: inner wall, steps of seats, outer wall, the red roofs in three tiers
    SEG = ((17, 60), (78, 166), (194, 264), (282, 343))
    def pol(X, Z): return np.hypot(X, Z), (np.degrees(np.arctan2(X, -Z)) + 360) % 360
    def seg(a, e=0): return np.any([(a > p - e) & (a < q + e) for p, q in SEG], axis=0)
    def bowl(X, Y, Z):
        q, a = pol(X, Z); seats = 19 + np.floor((q - 117) / 2.6)
        return ((q >= 113) & (q < 117) & (Y < 20)) | ((q >= 117) & (q < 143) & (Y < seats)) | ((q >= 143) & (q < 147.5 + np.clip(9 - Y, 0, 9) * .35) & (Y < np.where(seg(a, .6), 42, 33)))
    def bm(X, Y, Z, ax):
        q, a = pol(X, Z); w = fbm(ax[0], ax[1] * .22, ax[2], 6, 3, 9411); y = np.floor(Y); v = np.where(w > .20, g.id(W2), g.id(WL)); v = np.where((w < -.10) & (y < 5 + w * 8), g.id(W3), v); v = np.where((q < 117) & (y >= 18), g.id(S + 'meio_fio'), v)
        return np.where((q >= 117) & (q < 143), np.where(np.floor((q - 117) / 2.6) % 2 < 1, g.id('cyan_terracotta'), g.id(S + 'fachada_cinza')), v)
    g.fill((-151, 1, -151), (151, 43, 151), bowl, bm)
    def tier(q): return np.clip(np.floor((q - 117) / 10), 0, 2)
    def roof(X, Y, Z): q, a = pol(X, Z); h = 32 + tier(q) * 2 + (q - 117) * .22; return seg(a) & (q > 117) & (q < 149) & (Y >= h) & (Y < h + 2)
    g.fill((-150, 30, -150), (150, 48, 150), roof, lambda X, Y, Z, ax: np.where((pol(X, Z)[0] - 117) % 10 < 1.6, g.id(RD), g.id(RF)))
    for p, q in SEG:
        for a in np.arange(p + 1, q, max(9, (q - p - 2) / round((q - p) / 13))) if q - p > 14 else (p, q): x, z = math.sin(math.radians(a)) * 119, -math.cos(math.radians(a)) * 119; g.box(round(x), 19, round(z), round(x) + 1, 33, round(z) + 1, 'dark_oak_planks')
        for a in (p + .4, q - .4):
            for w in np.arange(118, 147, .7): x, z = math.sin(math.radians(a)) * w, -math.cos(math.radians(a)) * w; g.box(math.floor(x), 19, math.floor(z), math.floor(x), int(32 + tier(w) * 2 + (w - 117) * .22), math.floor(z), S + 'pedra_da_estatua_escura')
    # the spectators' screens in the gaps
    for a, on in ((69, 1), (273, 0)):
        c, s = math.sin(math.radians(a)), -math.cos(math.radians(a)); 
        def scr(X, Y, Z): u = X * c + Z * s; w = -X * s + Z * c; return (np.abs(u - 139) < 1.2) & (np.abs(w) < 15) & (Y > 26) & (Y < 48)
        def sm(X, Y, Z, ax, c=c, s=s, on=on):
            w = -X * s + Z * c; fr = (np.abs(w) > 13.4) | (Y < 28) | (Y > 46); k = np.where((Y - 36) + w * .5 > 2, g.id('white_concrete'), np.where((Y - 36) + w * .5 > -4, g.id('red_concrete'), g.id('light_blue_concrete'))) if on else g.id('gray_concrete'); return np.where(fr, g.id('black_concrete'), k)
        g.fill((-150, 20, -150), (150, 50, 150), scr, sm)
        for w in (-12, 12): x, z = 141 * c - w * s, 141 * s + w * c; g.box(round(x), 20, round(z), round(x) + 1, 46, round(z) + 1, 'gray_concrete')
    # the Hokage's box on the north side, its stair tower against the inner wall
    zf = -121; g.box(-22, 1, -150, 21, 54, zf, WL); g.box(-23, 40, -151, 22, 41, zf + 1, W2)
    g.box(-17, 43, zf - 9, 16, 51, zf, None); g.box(-17, 42, zf - 9, 16, 42, zf, 'spruce_planks'); [g.box(x, 43, zf, x + 1, 51, zf, 'stripped_spruce_log[axis=y]') for x in (-17, -6, 5, 15)]; g.box(-17, 45, zf, 16, 45, zf, 'spruce_planks'); g.box(-17, 43, zf - 9, 16, 51, zf - 9, 'dark_oak_planks')
    for x in (-5, 3): g.box(x, 43, zf - 6, x + 2, 44, zf - 4, 'red_wool'); g.box(x, 45, zf - 6, x + 2, 47, zf - 6, 'red_wool')
    for k in range(3): g.fill((-27, 54, -156), (26, 72, zf + 8), lambda X, Y, Z: (Z > -155 + k * 0) & (Z < zf + 7 - k * 9) & (np.floor(Y) >= 54 + k * 3 + np.floor((zf + 7 - Z) * .22)) & (np.floor(Y) < 57 + k * 3 + np.floor((zf + 7 - Z) * .22)) & (np.abs(X) < 26 - k * .8), lambda X, Y, Z, ax: np.where(Z > zf + 4.6 - k * 9, g.id(RD), g.id(RF)))
    g.fill((-6, 30, zf), (6, 40, zf + 2), lambda X, Y, Z: (X ** 2 + (Y - 35) ** 2 < 18), 'white_concrete'); g.fill((-6, 30, zf), (6, 40, zf + 2), lambda X, Y, Z: (X ** 2 + (Y - 35) ** 2 < 18) & (X ** 2 + (Y - 35) ** 2 > 11), 'brown_terracotta', 'solid'); g.box(0, 35, zf + 2, 0, 37, zf + 2, 'black_concrete'); g.box(0, 35, zf + 2, 1, 35, zf + 2, 'black_concrete')
    g.fill((-8, 1, -124), (8, 28, -110), lambda X, Y, Z: (np.hypot(X, Z + 117) < 6) & (Y < 27), S + 'pedra_da_estatua_escura'); g.fill((-3, 1, -113), (3, 12, -109), lambda X, Y, Z: (np.abs(X) < 2.6) & ((Y < 8) | (np.hypot(X, Y - 8) < 2.6)) & (np.hypot(X, Z + 117) < 6), 'black_concrete', 'solid')
    # the fighters' gates and the main entrance
    for a in (90, 180, 270):
        c, s = math.sin(math.radians(a)), -math.cos(math.radians(a))
        def gate(X, Y, Z, e=0): u = X * c + Z * s; w = np.abs(-X * s + Z * c); return (u > 111) & (u < 115) & (w < 7 + e) & ((Y < 10) | (np.hypot(w, Y - 10) < 7 + e))
        g.fill((-116, 1, -116), (116, 20, 116), lambda X, Y, Z: gate(X, Y, Z, 1.6), RD, 'solid'); g.fill((-116, 1, -116), (116, 20, 116), lambda X, Y, Z: gate(X, Y, Z), 'gray_concrete', 'solid')
    g.fill((-14, 14, 146), (14, 28, 166), lambda X, Y, Z: (np.hypot(X, (Y - 12) * 1.3) < 13) & (np.hypot(X, (Y - 12) * 1.3) > 10.5) & (Y > 14), RF); [g.box(x, 1, 162, x + 1, 17, 163, 'white_concrete') for x in (-12, 11)]
    for a in np.arange(0, 360, 10): x, z = math.sin(math.radians(a)) * 149, -math.cos(math.radians(a)) * 149; g.box(round(x), 1, round(z), round(x) + 1, 9, round(z) + 1, W2)
    # hedges round the plaza, cypresses along the roads, the forest
    for a in np.arange(3, 360, 5.):
        x, z = round(math.sin(math.radians(a)) * 181), round(-math.cos(math.radians(a)) * 181)
        if not path[x + EXT, z + EXT]: bush(g, x, 0, z, 2.4)
    wood(L, 130, 186, 200, 5.5, 8, 9, 15, lambda x, z: not path[x + EXT - 6:x + EXT + 7, z + EXT - 6:z + EXT + 7].any(), .8)
    # what is left of earlier fights, and the trees along the wall
    RK = [(S + 'pedra_do_pico', 3), (S + 'pedra_do_pico_clara', 2), ('packed_mud', 1)]
    for i, (x, z) in enumerate(spots(rng, 38, 5, 28, 14)):
        x, z = round(x), round(z)
        if math.hypot(x, z) > 74 and i % 3 != 1: tree(L, x, z, rng.uniform(5, 6.6), int(rng.integers(9, 14))); boulder(g, x + 6, 0, z + 2, 2, RK) if i % 2 else None
        elif i % 3 == 0: rubble(L, x, z, 5, RK)
        else:                                                                                   # slabs of ground thrown up on edge
            for k in range(3):
                b = rng.uniform(0, 3.1); cx, cz = x + rng.uniform(-5, 5), z + (k - 1) * 5; c, s = math.cos(b), math.sin(b); H = rng.uniform(5, 9); g.fill((cx - 7, -1, cz - 7), (cx + 7, H, cz + 7), lambda X, Y, Z: (np.abs((X - cx) * c + (Z - cz) * s - Y * .35) < 1.5) & (np.abs(-(X - cx) * s + (Z - cz) * c) < 4.6 - Y * .28), RK)
    core_solid(g, FOLHA, 'green_concrete')
    return end(L, tomDaPagina=True, universo='naruto', personagem='Naruto', lugar='Estádio do Exame Chunin', nome='Estádio do Exame Chunin',
               canon='O estádio das finais do Exame Chunin, onde o Naruto vence o Neji: o chão de terra com musgo, o paredão redondo, as arquibancadas de telhado vermelho e o camarote do Hokage.',
               ceu=['#2f7fd0', '#cfe6f2'], neblina=[170, 460], camLado=[92, 74, 128], tints=dict(grass=(142, 178, 84), foliage=(96, 160, 62), water=(63, 140, 210)))

# ---- Sasuke -----------------------------------------------------------------------------------------------------------
def ruina():
    L = Land(9420, 110); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a; C1, C2, C3, C4 = S + 'pedra_do_pico', S + 'pedra_do_pico_clara', S + 'pedra_do_pico_escura', S + 'pedra_da_estatua_sombra'
    n1, n2, n3 = L.n(50, 3, 1), L.n(17, 3, 2), L.n(5, 2, 3); q = r + n1 * 7 + n2 * 3 - 128; k = np.clip(np.floor(q / 13) + 1, 0, 6) * (r > 119)
    h = -k * 5.5; edge = (q % 13 < 1.6) & (k > 0); ix, iz = np.floor(X).astype(int), np.floor(Z).astype(int); jx = (ix + 5 * ((iz // 9) % 2)) % 13 == 0; joint = jx | (iz % 9 == 0); hurt = n2 + n3 * .35
    ph = np.hypot(X - 8, Z + 6); crack = (np.abs(L.n(34, 3, 5)) < .020) & (r < 119)
    top = L.ids((n3 + n1 * .5 > .28, C2), (joint, C4), (hurt > .30, 'dripstone_block'), (hurt > .48, S + 'cinza_vulcanica'), (crack, 'blackstone'), ((r > 119) & (k == 0), C3), (k > 0, 'grass_block'), (edge, C1), (r > 201, 'grass_block'), base=C1)
    L.lay(h, top, [(C3, 2), (C1, 4), (C2, 2), (C1, 4), (C3, 5), ('tuff', 6), ('andesite', 6), ('deepslate', 12)], base=-42)
    WAL = [(S + 'pedra_da_estatua', 3), (S + 'pedra_da_estatua_escura', 3), (S + 'parapeito', 1)]
    def slab(x, z, w, H, t=2, alongx=True, lean=0.0, y0=0):
        """What Kirin left of the walls: a tall plate, its head cut askew, pocked."""
        s = rng.choice([-1, 1]) * rng.uniform(.18, .40); p = rng.uniform(0, 6)
        def f(X, Y, Z):
            u, o = (X - x, Z - z) if alongx else (Z - z, X - x); return (np.abs(o - Y * lean) < t) & (np.abs(u) < w / 2) & (Y - y0 < H + s * u + .9 * np.sin(u * 1.9 + p)) & (fbm_at(X, Y, Z) < .46)
        def fbm_at(X, Y, Z): return .5 * np.sin(X * .55 + p) * np.sin(Y * .47 + p * 2) * np.sin(Z * .55 + p) + .06 * np.sin(Y * 2 + X)
        e = w / 2 + 2; g.fill((x - (e if alongx else t + 8), y0 - 1, z - (t + 8 if alongx else e)), (x + (e if alongx else t + 8), y0 + H * 1.5 + 4, z + (t + 8 if alongx else e)), f, WAL)
    for i, (x, z) in enumerate(spots(rng, 40, 5, 28, 15)):
        x, z = round(x), round(z); m = i % 5
        if m in (0, 3): slab(x, z, rng.uniform(13, 18), rng.uniform(17, 30), 2, bool(rng.integers(2)), rng.uniform(-.06, .06)); rubble(L, x, z + 5, 4, WAL, 3)
        elif m == 1: rubble(L, x, z, 6, WAL, 6)
        elif m == 2:                                                                            # a snapped pillar and the piece that fell
            H = int(rng.integers(9, 18)); g.fill((x - 4, 0, z - 4), (x + 4, H + 3, z + 4), lambda X, Y, Z: (np.hypot(X - x, Z - z) < 3.2) & (Y < H + 1.4 * np.sin(X * 1.7) + (Z - z) * .5), WAL); g.fill((x - 6, 0, z - 6), (x + 6, 1, z + 6), lambda X, Y, Z: np.hypot(X - x, Z - z) < 4.6, C4)
            b = rng.uniform(0, 6.3); p, e = np.array([x + math.cos(b) * 7, 2.4, z + math.sin(b) * 7]), np.array([x + math.cos(b) * 19, 2.4, z + math.sin(b) * 19]); g.fill(np.minimum(p, e) - 4, np.maximum(p, e) + 4, lambda X, Y, Z: (cap((X, Y, Z), p, e, 2.9) < 0) & (Y > .5), WAL)
        else:
            for j in range(3): b = rng.uniform(0, 6.3); w = rng.uniform(3, 5); cx, cz = x + math.cos(b) * 5, z + math.sin(b) * 5; g.fill((cx - 8, 0, cz - 8), (cx + 8, 9, cz + 8), lambda X, Y, Z: (np.abs(X - cx) < w) & (np.abs(Z - cz) < w * .8) & (np.abs(Y - 1.5 - (X - cx) * .5) < 1.7) & (Y > .5), WAL)
    # the back wall with the clan's crest, the seat before it
    p0 = 31.; g.fill((-46, 0, -122), (46, 66, -114), lambda X, Y, Z: (np.abs(X) < 45) & (Z > -121) & (Z < -115) & (Y < 50 - np.abs(X + 6) * .34 + 2.4 * np.sin(X * .31) + 1.1 * np.sin(X * .9)), WAL)
    g.fill((-22, 6, -116), (22, 48, -114), lambda X, Y, Z: (np.hypot(X, Y - p0) < 14.5), 'white_concrete', 'solid'); g.fill((-22, 6, -116), (22, 48, -114), lambda X, Y, Z: (np.hypot(X, Y - p0) < 14.5) & (Y > p0 - 1.5 - 2.2 * np.cos(X * .22)), 'red_concrete', 'solid'); g.box(-3, 7, -116, 2, 17, -116, 'white_concrete', 'solid')
    for x, w, H, on in ((-66, 26, 38, True), (64, 30, 30, True), (-96, 24, 44, False), (100, 22, 34, False)): z = -round(math.sqrt(120 ** 2 - x * x)) - 1; slab(x, z, w, H, 3, on)
    for t in (20, 48, 130, 155, 205, 235): b = math.radians(t); slab(round(math.cos(b) * 120), round(math.sin(b) * 120), rng.uniform(14, 24), rng.uniform(14, 34), 3, abs(math.sin(b)) > .7)
    g.box(-12, 1, -114, 11, 2, -112, C4); g.box(-5, 3, -114, 4, 4, -112, C3); g.box(-5, 5, -114, 4, 11, -114, C3); [g.box(x, 5, -114, x + 1, 7, -112, C4) for x in (-6, 4)]
    # the two pylons with their bridges
    for s in (-1, 1):
        y0 = -36; tall = 34 if s < 0 else 20
        g.fill((s * 168 - 12, y0, -9), (s * 168 + 12, 60, 9), lambda X, Y, Z: (np.abs(X - s * 168) < 8) & (np.abs(Z) < 7) & (Y < tall + (s * X - 168) * 1.5 + (0 if s < 0 else 3 * np.sin(Z * 1.3 + X))), WAL)
        x0, x1 = sorted((s * 118, s * 162)); g.fill((x0, -9, -6), (x1, 2, 6), lambda X, Y, Z: (np.abs(Z) < 5) & (Y < 1), WAL) if s < 0 else g.fill((x0, -9, -6), (x1, 2, 6), lambda X, Y, Z: (np.abs(Z) < 5) & (Y < 1) & (np.abs(X - 140) > 6 + 2 * np.sin(Z + Y)), WAL)
        g.box(s * 168 - 4, -34, 6, s * 168 + 3, -20, 7, 'black_concrete')
    # the woods on the terraces, and Amaterasu eating them
    clear = lambda x, z: not (abs(z) < 16 and abs(x) > 112) and k[x + EXT, z + EXT] > 0 and not edge[x + EXT - 2:x + EXT + 3, z + EXT - 2:z + EXT + 3].any()
    put = wood(L, 330, 126, 201, 3.6, 6, 5, 9, clear, .92, PINHO, 'spruce_wood', 9000, 158, PINHO_LONGE)
    BL, B2 = g.id('black_concrete'), g.id('obsidian')
    def flame(x, z, y0, w, H):
        """Tongues of the black fire: fat at the foot, bent, torn at the tip."""
        for j in range(4):
            b = rng.uniform(0, 6.3); cx, cz = x + math.cos(b) * w * .7 * (j > 0), z + math.sin(b) * w * .7 * (j > 0); T = H * (1 if j == 0 else rng.uniform(.5, .8)); p = rng.uniform(0, 6)
            def f(X, Y, Z): u = np.clip((Y - y0) / T, 0, 1); ox = np.sin(u * 4 + p) * w * .45 * u; oz = np.cos(u * 3.3 + p) * w * .45 * u; return np.hypot(X - cx - ox, Z - cz - oz) < w * .72 * np.sqrt(u + .25) * (1 - u) ** .8 * 1.5 + .25
            g.fill((cx - w * 2, y0, cz - w * 2), (cx + w * 2, y0 + T, cz + w * 2), f, lambda X, Y, Z, ax: np.where(fbm(ax[0], ax[1] * .5, ax[2], 4, 2, 9422) > .16, B2, BL))
    for x, z, s in put[::4]: flame(x, z, L.at(x, z), rng.uniform(3.4, 5.6), rng.uniform(15, 27))
    for t in np.arange(0, 6.283, .30):                                                            # the nearest ones climb over the edge of the summit
        t += rng.uniform(-.07, .07); q = rng.uniform(136, 150); x, z = round(math.cos(t) * q), round(math.sin(t) * q)
        if not (abs(z) < 18) and not (z < 0 and abs(x) < 34): flame(x, z, L.at(x, z), rng.uniform(6, 9), rng.uniform(40, 62))
    core_solid(g, PINHO, 'green_concrete')
    return end(L, tomDaPagina=True, universo='naruto', personagem='Sasuke', lugar='Esconderijo Uchiha', nome='Esconderijo Uchiha depois do Kirin',
               canon='O alto do esconderijo Uchiha, onde o Sasuke luta com o Itachi, depois que o Kirin arranca o teto: as placas de parede em pé, o leque do clã, a tempestade em cima e a mata em volta pegando fogo preto.',
               ceu=['#1b2440', '#5f7f9c'], luz=[.76, .84, 1.0], neblina=[140, 420], camLado=[104, 62, 132], tints=dict(grass=(92, 128, 84), foliage=(64, 112, 74), water=(60, 100, 150)))

# ---- Kakashi ----------------------------------------------------------------------------------------------------------
def campo():
    L = Land(9430, 110); g = L.g; rng = g.rng; X, Z, r = L.X, L.Z, L.r
    n1, n2, n3 = L.n(56, 3, 1), L.n(18, 3, 2), L.n(5, 2, 3); mid = -146 + 11 * np.sin(X / 33) + n1 * 6; d = np.abs(Z - mid) - 13 - n2 * 4; wet = np.clip(-d / 3, 0, 1) * np.clip((203 - r) / 3, 0, 1)
    hill = L.slope(190, 130) * (5 + n1 * 8) * np.clip((d - 6) / 14, 0, 1); h = np.floor(hill - wet * 6); water = h < -1; bank = (d < 5 + n3 * 2) & (r > 114)
    plaz = np.hypot(X - 50, Z - 26); pa = np.arctan2(Z - 26, X - 50); ring = np.floor(plaz) % 4 == 0; ray = np.abs(((pa * 8 / math.pi) % 1) - .5) < .07
    bare = (n2 + n3 * .22 > .34) & (r > 8) & ~bank
    top = L.ids((n1 + n3 * .5 > .42, 'moss_block'), (bare, 'coarse_dirt'), (bare & (n2 + n3 * .22 > .42), 'packed_mud'), (bank, S + 'namek_sand'), (bank & (n3 > .1), 'packed_mud'), (water, 'gravel'), (plaz < 15, 'bricks'), ((plaz < 15) & (ring | ray), S + 'calcada_de_shibuya'), ((plaz >= 14) & (plaz < 15.4), 'polished_deepslate'), base='grass_block')
    top[top == g.id('gravel')] = g.id('orange_terracotta')
    L.lay(h, top, [('dirt', 3), ('coarse_dirt', 2), ('stone', 6), ('andesite', 5), ('stone', 8), ('tuff', 7), ('deepslate', 10)], base=-9)
    lake(L, water, -2, 'water'); gr = top == g.id('grass_block'); L.strew(gr & (n3 > -.1), .13, 'short_grass'); L.strew(gr & (n2 < -.3), .02, 'dandelion')
    # the three posts
    for x in (-25, -9, 7):                                                                      # the sun sets between two of them
        g.fill((x - 3, 0, -42), (x + 3, 15, -36), lambda X, Y, Z: (np.hypot(X - x - .5, Z + 38.5) < 2.3) & (Y < 14), lambda X, Y, Z, ax: np.where((np.hypot(X - x - .5, Z + 38.5) < 1.6) & (Y > 13), g.id('stripped_oak_log[axis=y]'), np.where((whole(Y, X, Y, Z) == 7) | (whole(Y, X, Y, Z) == 9), g.id('white_terracotta'), np.where(whole(Y, X, Y, Z) > 11, g.id('stripped_spruce_log[axis=y]'), g.id(S + 'estaca_de_madeira')))))
    # the memorial stone: a dark six-sided blade on its base
    def stone(X, Y, Z): y = Y - 3; w = np.where(y < 9, 4.6 + y * .30, 7.3 - (y - 9) * .95); return (np.abs(X - 50.5) < w) & (np.abs(Z - 26.5) < 1.6) & (y > 0) & (y < 14)
    g.fill((38, 1, 18), (62, 4, 35), lambda X, Y, Z: (np.abs(X - 50.5) < 10.5 - Y * 1.4) & (np.abs(Z - 26.5) < 6.5 - Y * 1.2), 'polished_deepslate'); g.fill((38, 2, 20), (62, 20, 33), stone, 'polished_blackstone')
    for x in range(46, 56, 2): [g.set(x, y, 28, S + 'pedra_da_estatua_sombra') for y in range(6 + x % 3, 14 - abs(x - 50) // 4)]      # the names, in columns
    for x in (46, 48, 53): g.set(x, 1, 34, rng.choice(['white_tulip', 'oxeye_daisy', 'allium']))
    RK = [('andesite', 3), (S + 'pedra_da_estatua', 2), ('mossy_cobblestone', 1)]
    for i, (x, z) in enumerate(spots(rng, 38, 6, 27, 13)):
        x, z = round(x), round(z)
        if math.hypot(x - 50, z - 26) < 21 or z < -20 and abs(x) < 34: continue
        if i % 4 == 3: rubble(L, x, z, 4.5, RK, 4)
        elif i % 4 == 1:                                                                        # a felled trunk beside its stump
            b = rng.uniform(0, 6.3); p, e = np.array([x, 1.9, z]), np.array([x + math.cos(b) * 13, 1.9, z + math.sin(b) * 13]); g.fill(np.minimum(p, e) - 3, np.maximum(p, e) + 3, lambda X, Y, Z: (cap((X, Y, Z), p, e, 1.9) < 0) & (Y > .5), 'oak_wood'); g.fill((x - 9, 0, z - 9), (x + 2, 4, z + 2), lambda X, Y, Z: np.hypot(X - x + 5, Z - z + 5) < 2.6, 'oak_log[axis=y]'); bush(g, x + 6, 0, z - 5, 2.6)
        else: tree(L, x, z, rng.uniform(5.4, 7.4), int(rng.integers(8, 14))); bush(g, x + 7, 0, z + 3, 2.2)
    for x in range(-60, 70, 12):                                                                # low posts along the bank
        z = round(float(mid[x + EXT, EXT])) + 20
        if math.hypot(x, z) > 114: g.fill((x - 1, L.at(x, z), z - 1), (x + 2, 6, z + 2), lambda X, Y, Z: np.hypot(X - x - .5, Z - z - .5) < 1.5, S + 'estaca_de_madeira')
    dry = lambda x, z: d[x + EXT, z + EXT] > 6 and not (abs(x) < 40 and z < 0)
    wood(L, 215, 122, 200, 6.4, 10, 9, 17, dry, .86, tries=9000)
    for _ in range(90):
        b = rng.uniform(0, 6.3); q = rng.uniform(116, 130); x, z = round(math.cos(b) * q), round(math.sin(b) * q)
        if d[x + EXT, z + EXT] > 3 and not (abs(x) < 46 and z < 0): bush(g, x, L.at(x, z), z, rng.uniform(2.4, 4))
    core_solid(g, FOLHA, 'green_concrete')
    return end(L, tomDaPagina=True, universo='naruto', personagem='Kakashi', lugar='Terceiro Campo de Treino', nome='Terceiro Campo de Treino',
               canon='O campo do teste dos sinos no fim da tarde: os três postes de madeira, a pedra memorial na pracinha de tijolo, a mata fechada em volta e o sol se pondo em cima do rio.',
               ceu=['#e8531c', '#ffb24d'], luz=[1.0, .86, .68], neblina=[170, 460], camLado=[88, 58, 112], tints=dict(grass=(132, 184, 74), foliage=(98, 156, 58), water=(255, 106, 62)))

# ---- Shikamaru --------------------------------------------------------------------------------------------------------
def mata():
    L = Land(9440, 100); g = L.g; rng = g.rng; X, Z, r = L.X, L.Z, L.r; BK, BM = S + 'casca_ancestral', S + 'casca_ancestral_musgo'
    n1, n2, n3 = L.n(48, 3, 1), L.n(15, 3, 2), L.n(5, 2, 3); h = np.floor(L.slope(190, 122) * (4 + n1 * 9)); pit = np.hypot(X + 34, Z - 40)
    top = L.ids((n2 + n3 * .4 > .16, 'podzol[snowy=false]'), (n2 + n3 * .4 > .44, S + 'capim_morto'), (n1 + n3 * .4 < -.22, 'moss_block'), (pit < 13 + n3 * 3, 'coarse_dirt'), (pit < 9 + n3 * 2, 'rooted_dirt'), base='grass_block')
    L.lay(h, top, [('dirt', 3), ('coarse_dirt', 3), ('stone', 6), ('tuff', 5), ('stone', 7), ('andesite', 7), ('deepslate', 10)])
    gr = (top != g.id('coarse_dirt')) & (top != g.id('rooted_dirt')); L.strew(gr & (n3 > 0), .10, 'fern'); L.strew(gr, .06, 'short_grass')
    ids = [g.id(BK), g.id(BM), g.id('dark_oak_wood')]
    def giant(x, z, w, H, c, low=.62, tones=PINHO):
        """One of the clan's old trees: fluted mossy trunk, roots that run out over the ground, the crown far up."""
        y0 = L.at(x, z); ph = rng.uniform(0, 6, 3); lean = rng.uniform(-.05, .05, 2); n = int(rng.integers(5, 8))
        def f(X, Y, Z):
            y = Y - y0; dx, dz = X - x - lean[0] * y, Z - z - lean[1] * y; t = np.arctan2(dz, dx); q = w * (1 - .30 * np.clip(y / H, 0, 1)) + (w * .62) * np.clip(1 - y / 7, 0, 1) ** 2 * (1 + 1.1 * np.sin(t * n + ph[0])); return np.hypot(dx, dz) < q * (1 + .07 * np.sin(t * 9 + ph[1]))
        def m(X, Y, Z, ax): v = fbm(ax[0], ax[1] * .3, ax[2], 5, 3, 9441); s = v + .22 * np.sin(np.arctan2(Z - z, X - x) + ph[2]) - np.clip((Y - y0) / 60, 0, 1) * .3; return np.where(s > .10, ids[1], np.where(s < -.30, ids[2], ids[0]))
        g.fill((x - w * 3, y0 - 2, z - w * 3), (x + w * 3, y0 + H, z + w * 3), f, m); lobes = []; tp = np.array([x + lean[0] * H, y0 + H, z + lean[1] * H]); t0 = rng.uniform(0, 6)
        for i in range(5):
            a = t0 + i * 1.256 + rng.uniform(-.3, .3); y = H * (low + .30 * i / 4) + rng.uniform(-2, 2); b = np.array([x + lean[0] * y, y0 + y, z + lean[1] * y]); e = b + (math.cos(a) * c * .95, c * .35, math.sin(a) * c * .95); g.fill(np.minimum(b, e) - 2, np.maximum(b, e) + 2, lambda X, Y, Z: cap((X, Y, Z), b, e, w * .34, .8) < 0, BK, 'air'); lobes.append((e + (0, 1, 0), c * rng.uniform(.62, .8)))
        lobes.append((tp + (0, c * .15, 0), c * .85)); crown(g, lobes, tones)
    row = {}; k = 0
    for zz in range(-90, 91, 36):                                                                # straight rows, so that the wires run from trunk to trunk
        for i in range(-3, 4):
            x = round((i + .5 * (k % 2)) * 40 + rng.uniform(-5, 5)); z = zz
            if 28 < math.hypot(x, z) < 97 and not (abs(x) < 12 and abs(z) < 44) and math.hypot(x + 34, z - 40) > 17: giant(x, z, rng.uniform(2.9, 3.9), int(rng.integers(50, 64)), rng.uniform(9, 12)); row.setdefault(z, []).append(x)
        k += 1
    # the wires with the paper bombs
    for z, xs in row.items():
        xs = sorted(xs)
        for a, b in zip(xs, xs[1:]):
            if b - a > 64: continue
            for y in (9, 14, 20) if (a + z) % 2 else (11, 17):
                g.box(a, y, z, b, y, z, 'chain[axis=x,waterlogged=false]', 'air')
                for x in range(a + 5, b - 4, 2):
                    if rng.random() < .8: g.set(x, y - 1, z, S + 'selo_de_papel[facing=%s]' % ('north' if rng.random() < .5 else 'south'))
    # the grave: the hole he closed over Hidan
    for i in range(16): b = rng.uniform(0, 6.3); q = rng.uniform(0, 7); boulder(g, -34 + math.cos(b) * q, 0, 40 + math.sin(b) * q, rng.uniform(1.8, 3.6), [(S + 'pedra_do_pico', 3), ('andesite', 2), ('coarse_dirt', 1)])
    for i, (x, z) in enumerate(spots(rng, 40, 6, 24, 12)):
        x, z = round(x), round(z)
        if any(math.hypot(x - u, z - w) < 13 for w, xs in row.items() for u in xs) or math.hypot(x + 34, z - 40) < 18: continue
        if i % 2: b = rng.uniform(0, 6.3); p, e = np.array([x, 2.1, z]), np.array([x + math.cos(b) * 14, 2.1, z + math.sin(b) * 14]); g.fill(np.minimum(p, e) - 3, np.maximum(p, e) + 3, lambda X, Y, Z: (cap((X, Y, Z), p, e, 2.2) < 0) & (Y > .5), [(BM, 2), (BK, 1)])
        else: rubble(L, x, z, 4, [('mossy_cobblestone', 2), ('andesite', 2), ('moss_block', 1)], 4)
    put = []
    for _ in range(9000):
        t = rng.uniform(0, 6.2832); q = math.sqrt(rng.uniform(121 ** 2, 198 ** 2)); x, z = round(math.cos(t) * q), round(math.sin(t) * q); gap = 13 if q < 146 else 19 if q < 170 else 23
        if all((x - u) ** 2 + (z - v) ** 2 > gap * gap for u, v in put): put.append((x, z)); giant(x, z, rng.uniform(2.2, 3.8), int(rng.integers(46, 68)), rng.uniform(6.5, 8.4) if q > 128 else 6, .5, PINHO if q < 142 else PINHO_LONGE)
    core_solid(g, PINHO, 'green_concrete')
    return end(L, tomDaPagina=True, universo='naruto', personagem='Shikamaru', lugar='Floresta do clã Nara', nome='Floresta do clã Nara',
               canon='A mata do clã Nara onde o Shikamaru enterra o Hidan: as árvores velhas cobertas de musgo, os papéis-bomba pendurados nos fios e a cova fechada com pedra.',
               ceu=['#16323a', '#3d6a66'], luz=[.70, .86, .88], neblina=[90, 300], camLado=[60, 30, 84], tints=dict(grass=(86, 138, 72), foliage=(62, 124, 68), water=(60, 110, 120)))

# ---- Ino --------------------------------------------------------------------------------------------------------------
FLOR = ('red_tulip', 'pink_tulip', 'white_tulip', 'allium', 'orange_tulip', 'cornflower', 'oxeye_daisy', 'dandelion')

def konoha(L, x, z, w, d, H, y0, wall, roof, kind):
    """A house of the Leaf: plaster, bands of round-headed windows, a bowed roof, a tank or a hut on top."""
    g = L.g; rng = g.rng; g.box(x - w, y0, z - d, x + w, y0 + H, z + d, wall); W2 = S + 'madeira_de_ponte'
    for y in range(y0 + 7, y0 + H, 8): g.box(x - w - 1, y, z - d - 1, x + w + 1, y, z + d + 1, W2)
    for s in (-1, 1):
        for y in range(y0 + 2, y0 + H - 4, 8):
            for u in range(-w + 2, w - 2, 5): g.box(x + u, y, z + s * d, x + u + 2, y + 3, z + s * d, S + 'janela_escura')
            for u in range(-d + 2, d - 2, 5): g.box(x + s * w, y, z + u, x + s * w, y + 3, z + u + 2, S + 'janela_escura')
    t = y0 + H
    if kind == 0: g.fill((x - w - 2, t, z - d - 2), (x + w + 2, t + 12, z + d + 2), lambda X, Y, Z: (Y - t < 9 * np.sqrt(np.clip(1 - ((Z - z - .5) / (d + 2.6)) ** 2, 0, 1))) & (np.abs(X - x - .5) < w + 2), lambda X, Y, Z, ax: np.where(whole(X, X, Y, Z) % 5 == 0, g.id('brown_terracotta'), g.id(roof)))
    elif kind == 1: g.fill((x - w - 3, t, z - d - 3), (x + w + 3, t + 14, z + d + 3), lambda X, Y, Z: np.maximum(np.abs(X - x - .5) / (w + 3), np.abs(Z - z - .5) / (d + 3)) < 1 - (Y - t) / 13, roof)
    else: g.box(x - w - 1, t, z - d - 1, x + w + 1, t + 1, z + d + 1, roof); g.fill((x - 5, t + 2, z - 5), (x + 5, t + 13, z + 5), lambda X, Y, Z: (np.hypot(X - x - .5, Z - z - .5) < 4.4) & (Y < t + 9 + np.clip(4.4 - np.hypot(X - x - .5, Z - z - .5), 0, 4)), S + 'caixa_dagua' if rng.random() < .5 else roof)

def jardim():
    L = Land(9450, 90); g = L.g; rng = g.rng; X, Z, r = L.X, L.Z, L.r; WY, RT, RD = S + 'kaioh_casa_clara', 'orange_terracotta', 'red_concrete'
    n1, n2, n3 = L.n(40, 3, 1), L.n(12, 3, 2), L.n(5, 2, 3); t = (np.degrees(np.arctan2(X, -Z)) + 360 + 22.5) % 360; way = np.abs(((t - 22.5 + 22.5) % 45) - 22.5)
    spoke = (22.5 - way) * .01745 * r < 4.2; q = r + n1 * 1.5; band = np.select([(q > 17) & (q < 43), (q > 52) & (q < 76), (q > 85) & (q < 107)], [1, 2, 3], 0); bed = (band > 0) & ~spoke
    s = (np.floor(t / 45).astype(int) * (1 + 2 * (band == 2)) + band * 3) % 8; rim = bed & ~(np.roll(bed, 1, 0) & np.roll(bed, -1, 0) & np.roll(bed, 1, 1) & np.roll(bed, -1, 1))
    ix, iz = np.floor(X).astype(int), np.floor(Z).astype(int); st = ((ix + 4 * ((iz // 5) % 2)) % 9 == 0) | (iz % 5 == 0)
    top = L.ids((n3 > .25, S + 'areia_de_dagon'), (st & (r < 119), S + 'piso_do_metro'), (bed, 'grass_block'), (rim, S + 'pedra_do_pico_clara'), ((r > 176) & (n1 > 0), S + 'kaioh_grama'), base=S + 'areia_molhada')
    L.lay(np.zeros(r.shape), top, [('dirt', 3), ('coarse_dirt', 2), ('stone', 6), ('andesite', 5), ('stone', 8), ('tuff', 7), ('deepslate', 10)])
    for i, f in enumerate(FLOR): L.strew(bed & ~rim & (s == i), .80, f)
    # the shop
    z1 = -121; w = 46; g.box(-w, 1, z1 - 26, w, 27, z1, WY); g.box(-w, 1, z1, w, 2, z1, 'white_terracotta')
    for x0, x1, H in ((-w, w, 27),):
        for k in range(16): g.box(x0 - 3, H + k // 2, z1 + 6 - k, x1 + 3, H + 1 + k // 2, z1 + 6 - k, RT if k % 4 else 'brown_terracotta')
        g.box(x0 - 3, H + 7, z1 - 29, x1 + 3, H + 8, z1 - 9, RT); g.box(x0, H, z1 - 26, x1, H + 7, z1 - 10, WY)
    for x in range(-w, w + 1, 23): g.box(x - 1, 1, z1 + 1, x, 27, z1 + 1, RD) if x else None
    g.fill((-9, 1, z1 - 1), (9, 20, z1 + 1), lambda X, Y, Z: (np.abs(X - .5) < 8) & ((Y < 11) | (np.hypot(X - .5, Y - 11) < 8)), 'red_terracotta'); g.fill((-9, 1, z1 - 8), (9, 20, z1 + 1), lambda X, Y, Z: (np.abs(X - .5) < 6) & ((Y < 11) | (np.hypot(X - .5, Y - 11) < 6)), None); g.box(-9, 1, z1 - 9, 9, 18, z1 - 9, 'gray_terracotta'); g.box(-3, 8, z1 - 8, 3, 9, z1 - 8, 'shroomlight')
    for c in (-34, -17, 18, 35):
        g.box(c - 6, 7, z1 + 1, c + 6, 20, z1 + 1, RD); g.box(c - 5, 8, z1 + 1, c + 5, 19, z1 + 1, S + 'vidro_de_predio_petroleo'); g.box(c - 5, 16, z1 + 1, c + 5, 19, z1 + 1, 'cyan_terracotta'); [g.box(c + u, 16, z1 + 1, c + u, 19, z1 + 1, 'lime_terracotta') for u in (-3, 0, 3)]; g.box(c, 8, z1 + 1, c, 15, z1 + 1, RD)
        g.box(c - 7, 1, z1 + 3, c + 7, 3, z1 + 5, S + 'madeira_de_ponte')
        for u in (-5, 0, 5): crown(g, [((c + u, 5, z1 + 4), 2.6)], FOLHA); [g.set(c + u + e, 8, z1 + 4, FLOR[rng.integers(8)]) if g.get(c + u + e, 7, z1 + 4) else None for e in (-1, 0, 1)]
    # its sign
    sx, sy, sz = -2, 33, z1 + 7; g.box(sx, sy, sz, sx + 39, sy + 21, sz, 'pink_concrete'); [g.box(p, q, sz, u, v, sz, 'magenta_concrete') for p, q, u, v in ((sx, sy, sx + 39, sy), (sx, sy + 21, sx + 39, sy + 21), (sx, sy, sx, sy + 21), (sx + 39, sy, sx + 39, sy + 21))]
    [g.box(x, 24, z1 + 1, x + 1, sy + 16, sz - 1, 'spruce_planks') for x in (sx + 6, sx + 32)]
    glyph(lambda u, v: g.set(u, v, sz + 1, RD), HANA, sx + 3, sy + 18, 1)
    for u, v, c in ((26, 15, 'yellow_concrete'), (33, 10, 'light_blue_concrete'), (25, 6, 'white_concrete')):   # its little painted flowers
        for p, q in ((0, 0), (2, 0), (-2, 0), (0, 2), (0, -2), (1, 1), (-1, 1), (1, -1), (-1, -1), (1, 0), (-1, 0), (0, 1), (0, -1)): g.set(sx + u + p, sy + v + q, sz + 1, 'orange_concrete' if p == q == 0 else c)
    # cherry trees, arbours, clay pots
    for i, (x, z) in enumerate(spots(rng, 38, 3, 27, 14)):
        x, z = round(x), round(z); k = i % 4
        if k in (0, 2): tree(L, x, z, rng.uniform(5.6, 7.4), int(rng.integers(8, 12)), SAKURA if k == 0 or i % 8 == 2 else FOLHA, 'cherry_wood')
        elif k == 1:                                                                            # an arbour with flowers on its beams
            for u in (-6, 6):
                for v in (-5, 5): g.box(x + u, 1, z + v, x + u + 1, 9, z + v + 1, 'stripped_spruce_log[axis=y]')
            for v in (-5, 6): g.box(x - 8, 10, z + v, x + 9, 10, z + v, 'spruce_planks')
            for u in range(-8, 10, 3): g.box(x + u, 11, z - 7, x + u, 11, z + 8, 'spruce_planks')
            crown(g, [((x + u, 12, z + v), rng.uniform(2.2, 3.2)) for u, v in ((-6, -4), (0, 3), (6, -3), (5, 5), (-5, 5))], (SAKURA[1], FOLHA[0], FOLHA[1]))
        else:
            for j in range(3):
                b = j * 2.1 + rng.uniform(0, 1); cx, cz = x + math.cos(b) * 6, z + math.sin(b) * 6; g.fill((cx - 5, 1, cz - 5), (cx + 5, 6, cz + 5), lambda X, Y, Z: np.hypot(X - cx, Z - cz) < 2.3 + Y * .28 + (Y > 5) * .5, 'terracotta'); bush(g, cx, 5, cz, 3.2, (FOLHA, SAKURA, FOLHA)[j])
    # Konoha all round
    WALLS = (WY, S + 'reboco', S + 'fachada_creme', 'white_terracotta', S + 'fachada_areia', 'smooth_sandstone', S + 'fachada_caramelo', S + 'fachada_branca'); ROOFS = ('red_terracotta', RT, S + 'toldo_vermelho', S + 'toldo_azul', S + 'toldo_verde', 'orange_terracotta', 'yellow_terracotta', 'cyan_terracotta'); put = [(x, z1 - 13, 17) for x in range(-40, 41, 16)]
    for _ in range(6000):
        a = rng.uniform(0, 6.2832); q = rng.uniform(126, 192); w, d = int(rng.integers(7, 13)), int(rng.integers(7, 12)); e = math.hypot(w, d); x, z = round(math.cos(a) * q), round(math.sin(a) * q)
        if q - e < 114 or q + e > 204 or any(math.hypot(x - u, z - v) < (e + o) * .98 for u, v, o in put): continue
        put.append((x, z, e)); far = (q - 126) / 66; konoha(L, x, z, w, d, 8 * int(rng.integers(2, 4 + round(far * 3))) + 2, 1, WALLS[rng.integers(8)], ROOFS[rng.integers(8)], int(rng.integers(3)))
    wood(L, 90, 122, 200, 4, 6.5, 8, 14, lambda x, z: all(math.hypot(x - u, z - v) > o + 5 for u, v, o in put), .9)
    core_solid(g, tuple(dict.fromkeys(FOLHA)), 'green_concrete'); core_solid(g, SAKURA, 'pink_wool')
    return end(L, tomDaPagina=True, universo='naruto', personagem='Ino', lugar='Floricultura Yamanaka', nome='Jardim da Floricultura Yamanaka',
               canon='A floricultura da família da Ino em Konoha, com o jardim bem maior: a loja amarela de telhado laranja e placa rosa, os canteiros, as cerejeiras e as casas da vila em volta.',
               ceu=['#2f8fe0', '#d6ecf6'], neblina=[170, 460], camLado=[90, 62, 112], tints=dict(grass=(124, 200, 88), foliage=(88, 176, 70), water=(63, 150, 220)))

# ---- Gaara ------------------------------------------------------------------------------------------------------------
def areia():
    L = Land(9460, 120); g = L.g; rng = g.rng; X, Z, r, a = L.X, L.Z, L.r, L.a; AR, RK, RL = S + 'deserto_areia', S + 'deserto_rocha', S + 'deserto_rocha_clara'
    n1, n2, n3 = L.n(46, 3, 1), L.n(16, 3, 2), L.n(5, 2, 3); q = r + n1 * 14 + n2 * 5; cut = (np.abs(X + 4 * np.sin(Z / 9)) < 6 + n3 * 1.5) & (Z > 0)
    c = np.clip((q - 180) / 3, 0, 1) * 26 + np.clip((q - 188) / 3, 0, 1) * 20 + np.clip((q - 195) / 3, 0, 1) * (12 + n1 * 10); h = np.floor(np.where(cut, 0, c + (c > 4) * n3 * 3)); hi = h > 5
    rip = np.abs(((X * .35 + Z * .94 + n2 * 9) % 9) - 4.5) < .7
    top = L.ids((n2 + n3 * .3 > .22, RL), (rip & (n1 > -.2), RL), ((n1 + n3 * .3 < -.36), S + 'namek_sand'), (hi, RL), (hi & (n3 > 0), RK), base=AR)
    L.lay(h, top, [(AR, 1), (RL, 2), (RK, 4), (RL, 2), (RK, 5), ('terracotta', 3), (RK, 4), (RL, 2), (RK, 5), ('orange_terracotta', 4), ('terracotta', 4), ('stone', 9)], base=-6)
    ids = np.array([g.id(b) for b in (RK, RL, 'terracotta', S + 'janela_escura', 'shroomlight', 'smooth_sandstone')])
    def drum(x, z, w, H, y0=0, shape=0, lit=.35, step=11, ax_=None):
        """A house of the Sand: a fat turned pot of clay, belts of little windows between two rims, a round head."""
        ph = rng.uniform(0, 6, 3); n = max(12, round(w * 2.2)); tail = min(H * .45, w * .95)
        def rad(Y):
            y = Y - y0; u = np.clip(y / H, 0, 1); b = {0: 1.02 - .20 * u, 1: .84 + .30 * np.sin(np.clip(u * 1.25, 0, 1) * math.pi), 2: 1.05 - .16 * np.floor(u * 3)}[shape]; hd = np.clip((y - (H - tail)) / tail, 0, 1); return w * b * np.sqrt(np.clip(1 - hd ** 2.3, 0, 1))
        def belt(Y): return (whole(Y, Y) - y0 - 5) % step, (whole(Y, Y) - y0 > 3) & (whole(Y, Y) - y0 < H - tail * .45)
        def f(X, Y, Z): k, on = belt(Y); d = np.hypot(X - x, Z - z); return d < rad(Y) + np.where(on & ((k == 0) | (k == 4)), 1.1, np.where(on & (k < 4), .35, 0)) + .5
        def m(X, Y, Z, ax):
            k, on = belt(Y); t = np.arctan2(Z - z, X - x); s = t * n / (2 * math.pi) + ph[0]; hole = (s % 1 < .5) & on & (k > 0) & (k < 4); lamp = (np.sin(np.floor(s) * 12.9898 + np.floor((Y - y0) / step) * 78.2 + ph[1]) * 43758.5 % 1) < lit; v = fbm(ax[0], ax[1], ax[2], 7, 3, 9461); d = np.hypot(X - x, Z - z); skin = d > rad(Y) - .9
            return np.where(hole & skin, np.where(lamp, ids[4], ids[3]), np.where(on & ((k == 0) | (k == 4)), ids[2], np.where(v > .10, ids[1], ids[0])))
        g.fill((x - w * 1.3 - 2, y0 - 1, z - w * 1.3 - 2), (x + w * 1.3 + 2, y0 + H, z + w * 1.3 + 2), f, m)
    for i, (x, z) in enumerate(spots(rng, 38, 5, 28, 15)):
        x, z = round(x), round(z); k = i % 5
        if k in (0, 2): drum(x, z, rng.uniform(5.5, 7), int(rng.integers(15, 25)), 0, int(rng.integers(3)), .4)
        elif k == 3: drum(x - 5, z, 4.6, 12, 0, 0, .4); drum(x + 5, z + 4, 4, 9, 0, 0, .4)
        elif k == 1: rubble(L, x, z, 5.5, [(RK, 3), (RL, 2)], 5)
        else:                                                                                   # a broken wall half under the sand
            b = rng.uniform(0, 3.1); c_, s_ = math.cos(b), math.sin(b); p = rng.uniform(0, 6); g.fill((x - 12, 0, z - 12), (x + 12, 11, z + 12), lambda X, Y, Z: (np.abs(np.hypot((X - x) + c_ * 14, (Z - z) + s_ * 14) - 14) < 1.7) & (np.hypot(X - x, Z - z) < 11) & (Y < 7 + 3 * np.sin(X * .8 + p) - np.hypot(X - x, Z - z) * .35), [(RL, 2), (RK, 3)])
    # the Kazekage's residence: the great ball with the wind on it, standing in its bowl
    cx, cy, cz, B = 0, 26, -145, 27
    def bowl(X, Y, Z): d = np.hypot(X - cx, Z - cz); return (d > 29) & (d < 36 - Y * .12) & (Y < 9 + 1.3 * np.sin(np.arctan2(Z - cz, X - cx) * 5))
    g.fill((-38, 0, cz - 38), (38, 12, cz + 38), bowl, [(RL, 2), (RK, 3)])
    BELT = ((9, 12), (41, 45))
    def big(X, Y, Z): y = (Y - cy) * 1.04; return np.sqrt(X ** 2 + (Z - cz) ** 2 + np.where(y < 0, y * .86, y) ** 2)
    def bf(X, Y, Z): e = np.where((np.abs(Y - 40.5) < .6) | (np.abs(Y - 46.5) < .6), 1.6, np.where((Y > 40) & (Y < 47), .8, 0)); return (big(X, Y, Z) < B + e) & (Y < 51)
    def bm(X, Y, Z, ax):
        v = fbm(ax[0], ax[1], ax[2], 8, 3, 9462); d = big(X, Y, Z); t = np.degrees(np.arctan2(X, Z - cz)); w = np.where(v > .12, ids[1], ids[0]); y = whole(Y, X, Y, Z); full = (y > 41) & (y < 46); w = np.where((y == 40) | (y == 46), ids[2], w); w = np.where(full & ((t + 360) % 9 < 4.4) & (d > B - 1), np.where((np.floor(t / 9) * 7 % 5) < 2, ids[4], ids[3]), w)
        for y0, t0 in ((18, 58), (28, 62), (34, 50), (18, -58), (28, -62), (34, -50), (6, 0)):
            o = np.abs(t - t0) < (13 if y0 != 6 else 34); w = np.where(o & ((y == y0) | (y == y0 + 4)) & (d > B - 1.2), ids[2], w); w = np.where(o & (y > y0) & (y < y0 + 4) & ((t + 360) % 6 < 3) & (d > B - 1.2), np.where((np.floor(t / 6) * 3 % 4) < 2, ids[4], ids[3]), w)
        return w
    g.fill((-31, 0, cz - 31), (31, 56, cz + 31), bf, bm)
    f0 = cz + 27; g.fill((-14, 12, cz + 18), (14, 38, f0 + 1), lambda X, Y, Z: np.hypot(X, Y - 24.5) < 12.6, 'terracotta'); g.fill((-14, 12, cz + 18), (14, 38, f0 + 1), lambda X, Y, Z: np.hypot(X, Y - 24.5) < 10.6, S + 'fachada_branca', 'solid')
    glyph(lambda u, v: g.set(u, v, f0 + 1, 'brown_terracotta'), KAZE, -8, 32, 1)
    for x, w in ((-9, 4), (9, 3)): g.fill((x - 5, 50, cz - 5), (x + 5, 60, cz + 5), lambda X, Y, Z: (np.hypot(X - x, Z - cz) < w) & (Y < 57 + np.sqrt(np.clip(w * w - (X - x) ** 2 - (Z - cz) ** 2, 0, 99)) * .6), [(RL, 1), (RK, 2)])
    put = [(0, cz, 37)]
    for _ in range(9000):
        t = rng.uniform(0, 6.2832); d = rng.uniform(121, 176); x, z = round(math.cos(t) * d), round(math.sin(t) * d); w = rng.uniform(6.5, 12.5)
        if d - w * 1.2 < 112 or abs(x) < w + 9 and z > 0 or q[x + EXT, z + EXT] > 180 - w * .6 or any(math.hypot(x - u, z - v) < (w + o) * 1.08 for u, v, o in put): continue
        put.append((x, z, w)); drum(x, z, w, int(rng.uniform(1.5, 3.4) * w + (d - 121) * .28 + 6), 0, int(rng.integers(3)), .28) if z > -60 or abs(x) > 84 else drum(x, z, w, int(rng.integers(16, 27)), 0, int(rng.integers(3)), .3)
    return end(L, tomDaPagina=True, universo='naruto', personagem='Gaara', lugar='Sunagakure', nome='Vila da Areia de noite',
               canon='Dentro de Sunagakure, na noite em que o Gaara enfrenta o Deidara: as casas redondas de barro, a residência do Kazekage com o kanji do vento, o paredão de pedra em volta e a lua cheia.',
               ceu=['#0b1f4a', '#4f7fae'], luz=[.30, .47, .95], neblina=[170, 460], camLado=[94, 66, 116], tints=dict(grass=(150, 160, 90), foliage=(110, 130, 70), water=(63, 118, 228)))

SHINOBI = dict(naruto=estadio, sasuke=ruina, kakashi=campo, shikamaru=mata, ino=jardim, gaara=areia)
