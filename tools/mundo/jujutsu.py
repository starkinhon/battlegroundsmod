"""The wild land of the nine Jujutsu biomes (Stark 2026-12-31), in the manner of naruto.py: the reliefs have the signature of geracao.py's, each
plant or rock stands one to a cell and reaches 16 blocks at most. The two cities are the mod's own (cidade.py runs their generators): what is
new round them is the land, the plants and the sky.

  templos    the mountains of the sorcerers' school: walls of granite over the clouds, tall cedars, cherry in the hollows, thin falls
  kyoto      a valley of maples, ginkgos and bamboo round a still lake
  aldeia     the drowned cypresses and the black water
  dagon      Dagon's shore: white bars, turquoise shallows with coral, palms, arches of rock
  jogo       Jogo's volcano: the lake of fire, veins of it down the slope, columns of basalt, burnt trees
  hanami     Hanami's garden: trees like roofs on bowed roots, flowers as tall as houses, meadows of petals
  negra      the black wood: bare crowns, thorns, pools like ink, violet fungus
  shibuya    the city's edge: the river in its walls, the park of zelkovas
  colonia    the waste round the colony: broken ground, dead trees, water in the craters"""
import math
import numpy as np
from ruido import Terra, onda, suave, h32, S
from geracao import crista
import mata
from grid import cap, bent
from naruto import sorte, grade, queda, faixas, veios, copa, viga, pedra, pinheiro_torto, limpa, arvore, cogumelo, cone, agulhas, cachoeira
def F_(*n): return tuple(S + 'folhas_' + q + '_cheia' for q in n)
CEDRO, SAKURA, SAKURB = F_('de_cedro_clara', 'de_cedro', 'de_cedro'), F_('de_sakura_branca', 'de_sakura_clara', 'de_sakura_escura'), F_('de_sakura_clara', 'de_sakura_escura', 'de_sakura_escura')
VERM, LARA, OURO_, CARM, GINKGO = F_('de_bordo_vermelhas', 'de_bordo_vermelhas', 'de_bordo_carmim'), F_('de_bordo_douradas', 'de_bordo_laranjas', 'de_bordo_laranjas'), F_('de_bordo_douradas', 'de_bordo_douradas', 'de_bordo_laranjas'), F_('de_bordo_vermelhas', 'de_bordo_carmim', 'de_bordo_carmim'), F_('de_ginkgo', 'de_ginkgo', 'de_bordo_douradas')
CIPR, HANA, NEGRA = F_('de_cipreste_claras', 'de_cipreste', 'de_cipreste'), F_('de_hanami_claras', 'de_hanami_vivas', 'de_hanami'), F_('negras_musgo', 'negras', 'negras')
RUA = F_('de_rua', 'de_rua', 'de_rua_escuras')
def base(L): X, Z = L.X, L.Z; return X, Z, onda(X, Z, 48, 3, 901), onda(X, Z, 22, 3, 902), onda(X, Z, 8, 2, 903)

def espalhada(L, x, z, H, q, y0, tons, log, n=5, chato=1.6, cai=0, s=2010):
    """A low broad tree (maple, cherry): the trunk leans and forks, the crown lies in flat clouds; cai: how far the skirts hang."""
    g = L.g; a, b = sorte(x, z, s, s + 1); t = a * 6.28; ca, sa = math.cos(t), math.sin(t); P = (x + .5 + ca * H * .16, y0 + H * .55, z + .5 + sa * H * .16); viga(g, [(x + .5, y0 - 2, z + .5), (x + .5 - ca * H * .06, y0 + H * .3, z + .5 - sa * H * .06), P], .75 + H * .035, .6 + H * .02, log); lob = [(P[0], y0 + H, P[2], q * .74)]
    for k in range(n):
        w = t + k * 6.283 / n + .3 * math.sin(k * 3 + b * 6); e = q * (.72 + .30 * ((k * 5 + int(b * 7)) % 4) / 3); r = q * (.42 + .16 * ((k * 3 + int(a * 7)) % 3) / 2); y = y0 + H * (.70 + .22 * ((k * 2) % 3) / 2); p = (P[0] + math.cos(w) * e, y, P[2] + math.sin(w) * e); lob.append((*p, r)); viga(g, [P, (p[0], y - .5, p[2])], .65, .5, log)
        for j in range(cai): u = w + j * .8 - .4; c = (p[0] + math.cos(u) * r * .8, p[2] + math.sin(u) * r * .8); g.fill((c[0] - 1, y - 3 - (k * 3 + j) % 4, c[1] - 1), (c[0] + 1, y, c[1] + 1), lambda X, Y, Z: np.hypot(X - c[0], Z - c[1]) < .9, tons[2], 'air')
    copa(g, lob, tons, chato)

def moita(L, x, y, z, a, b, tons): copa(L.g, [(x, y + 1.2, z, 1.7 + b), (x + 2, y + 1, z + 1, 1.2 + a)], tons)
def lagoa(L, X, Z, x, z, rx, rz, s, amp=.28): return np.hypot((X - x) / rx, (Z - z) / rz) + amp * onda(X, Z, 38, 3, s)

# ---- Templos Antigos --------------------------------------------------------------------------------------------------------
def r_templos(X, Z, D, F):
    n = onda(X, Z, 34, 3, 2101); c = np.clip(crista(X + 14 * n, Z, 210, 3, 51), 0, 1); m = onda(X, Z, 300, 2, 52); alto = 12 + 5 * onda(X, Z, 90, 2, 53) + 3 * n; e = F * (46 * suave(.42, .60, c) + 26 * suave(.62, .72, c) + 18 * suave(.76, .84, c)) * (.45 + .55 * suave(-.35, .25, m)); return alto + e + F * agulhas(X, Z, 104., 9, 16, 40, 74, 2110, .42, 3 * n, 4., 9., .5) * suave(.62, .40, c)
GRANITO = ['stone', 'andesite', 'stone', 'andesite', S + 'pedra_do_pico', 'polished_andesite', 'stone', 'tuff', 'andesite']
def templos(raio=165, cheia=True):
    L = Terra(raio, 142, 14, 81); g = L.g; X, Z, n1, n2, n3 = base(L); C, E = X + 2200., Z - 1100.; h = np.floor(np.clip(r_templos(C, E, 150., 1.), 2, 126)); lg = lagoa(L, X, Z, 26, 34, 30, 22, 2120); h = np.where(lg < 1.25, np.minimum(h, np.floor(3 + np.maximum(lg - 1, 0) * 60)), h); h = np.where(lg < 1, np.floor(-1 - 4 * (1 - lg)), h); dv = queda(h); roch = dv > 3; ros = suave(.02, .20, onda(X, Z, 66, 2, 2130)) * (h < 34)
    topo = L.ids('grass_block', (n2 > .08, 'moss_block'), ((n2 < -.2), 'podzol'), ((ros > .5) & (n3 > -.05) & (h > 0), 'pink_concrete_powder'), (roch, 'stone'), (roch & (n3 > .18), 'moss_block'), ((h < 1), 'gravel')); topo = np.where(topo == g.id('pink_concrete_powder'), g.id('moss_block'), topo)
    L.poe(h, topo, L.ids('stone', (dv < 2, 'dirt'))); veios(L, 'stone', GRANITO, 9, .03)
    s = (h > 0) & ~roch; L.planta(s & (ros > .4), .55, 'pink_petals[facing=north,flower_amount=4]', 40); L.planta(s & (ros > .1), .2, 'pink_petals[facing=east,flower_amount=2]', 47); L.planta(s, .14, 'fern', 41); L.planta(s & (n2 > 0), .10, 'short_grass', 42); L.planta(s & (n3 > .3), .03, 'azure_bluet', 43)
    bom = (h > 2) & (h < 60) & (lg > 1.3); cx, cz = mata.plano(L, 22, bom & (h > 9) & (h < 40)); mata.jujutsu(L, 'Templo', 41, bom & (dv < 5), cheia, (5, cx, cz), dict(SAKURA0=S + 'folhas_de_sakura_rosa_cheia') if cheia else None); longe = np.hypot(X - cx, Z - cz) > 40
    def planta(x, z, a, b, c, d):                                                    # what holds to the walls: bent pines, rocks at their foot
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 1 or not longe[i, k]: return
        if dv[i, k] > 4: (c < .5) and limpa(L, x, z, 1, True) and pinheiro_torto(L, x, z, 6 + int(d * 5), y, 61, CEDRO)
        elif y > 60: c < .5 and pinheiro_torto(L, x, z, 7 + int(d * 6), y, 61, CEDRO)
        elif c > .93 and limpa(L, x, z, 3, True): pedra(g, x, y, z, 1.8 + 2.8 * b, [('stone', 2), ('mossy_cobblestone', 2), ('andesite', 1)])
    if cheia: grade(L, 9, 8, 2140, planta)
    d = -h; feitas = []
    for a, b in np.argwhere((dv > 13) & (h > 34)).tolist():                          # threads of water down the walls
        x, z = a - raio, b - raio
        if max(abs(x), abs(z)) > raio - 24 or h32(x, z, 2150) > .3 or any((x - u) ** 2 + (z - w) ** 2 < 60 ** 2 for u, w in feitas): continue
        feitas.append((x, z)); queda_fina(L, x, z, 1 + 1.6 * float(h32(x, z, 2151)))
    return g.to_vox(), dict(tints=dict(grass=(108, 148, 70), foliage=(84, 124, 58), water=(92, 170, 186)))

def queda_fina(L, x, z, larg):
    """A narrow fall straight down one face, into a basin of stones at its foot."""
    g, h, R = L.g, L.h, L.R; i, k = x + R, z + R; viz = [(h[i + a, k + b], a, b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))]; f, a, b = min(viz); y = int(h[i, k]); w = int(round(larg)); ag = 'water[level=0]'
    for s in range(-w, w + 1):
        u, v = x + (s if b else 0), z + (s if a else 0)
        for t in range(-5, 7):
            p, q = u + a * t, v + b * t; e = int(h[p + R, q + R])
            if t <= 0:
                if e >= y - 2: g.box(p, y, q, p, y + 3, q, None); g.set(p, min(e, y), q, ag)
            elif t == 1: g.box(p, e + 1, q, p, y, q, ag)
            elif e < y - 5: g.set(p, e, q, ag)
    r = w + 4; cx, cz = x + a * 4, z + b * 4; yb = int(h[cx + R, cz + R])
    for q in range(9): t = q * .7; p = (round(cx + math.cos(t) * r), round(cz + math.sin(t) * r)); pedra(g, p[0], L.em(*p), p[1], 1.3 + .8 * float(h32(q, x, 2160)), [('mossy_cobblestone', 1), ('stone', 1)]) if L.em(*p) < y - 6 else None

# ---- Outono de Kyoto --------------------------------------------------------------------------------------------------------
def r_kyoto(X, Z, D, F): n = onda(X, Z, 60, 3, 50); return 7 + F * (30 * suave(-.02, .42, onda(X, Z, 250, 3, 49)) + 5 * suave(.0, .5, n)) + 4 * n
def kyoto(raio=165, cheia=True):
    L = Terra(raio, 92, 14, 82); g = L.g; X, Z, n1, n2, n3 = base(L); C, E = X + 5100., Z + 300.; h = r_kyoto(C, E, 150., 1.); lg = lagoa(L, X, Z, 8, 6, 52, 38, 2220); rio = np.abs(Z - 6 - 34 * np.sin(X * .022) - 10 * onda(X, Z, 50, 2, 2221)); nivel = np.minimum(np.where(X > 40, 1 + np.floor((X - 40) / 17) * 2, 1), 13); riov = (X > 30)
    h = np.where(lg < 1.6, np.minimum(h, 1.6 + np.maximum(lg - 1.02, 0) * 26), h); h = np.where(lg < 1, -1 - 4.5 * (1 - lg), h); marg = suave(4, 26, rio); h = np.where(riov & (lg >= 1), np.minimum(h, (nivel + 1) * (1 - marg) + np.maximum(h, nivel + 1) * marg), h); h = np.where(riov & (rio < 4) & (lg >= 1), nivel, h); h = np.floor(h); dv = queda(h); roch = dv > 3; agr = riov & (rio < 4) & (lg >= 1)
    zona = onda(X, Z, 74, 3, 2230); bam = (onda(X, Z, 88, 2, 2231) > .20) & (h > 2)
    topo = L.ids('grass_block', (n2 > 0, 'moss_block'), ((zona > .12) & (n3 > -.1), S + 'chao_de_folhas_vermelhas'), ((zona < -.12) & (n3 > -.1), S + 'chao_de_folhas_douradas'), ((np.abs(zona) < .10) & (n3 > .1), S + 'chao_de_folhas_laranjas'), (bam, 'podzol'), (bam & (n3 > .1), 'moss_block'), (roch, 'stone'), (h < 1, 'gravel'), ((h < 1) & (n2 > 0), 'clay')); L.poe(h, topo, L.ids('stone', (dv < 2, 'dirt'))); veios(L, 'stone', ['stone', 'andesite', 'mossy_cobblestone', 'stone', 'tuff'], 8, .05)
    i, k = np.nonzero(agr); g.a[i, h[i, k].astype(int) - g.lo[1], k] = g.id('water[level=0]')
    for a, b in zip(i.tolist(), k.tolist()):                                         # each step of the stream falls to the next
        for p, q in ((-1, 0), (0, 1), (0, -1)):
            if 0 <= a + p < 2 * raio and 0 <= b + q < 2 * raio and h[a + p, b + q] < h[a, b] and (agr[a + p, b + q] or lg[a + p, b + q] < 1.1): g.box(a + p - raio, int(max(h[a + p, b + q], 0)) + 1, b + q - raio, a + p - raio, int(h[a, b]), b + q - raio, 'water[level=0]')
    s = (h > 0) & ~roch & ~agr; L.planta(s & ~bam, .10, 'short_grass', 41); L.planta(s, .07, 'fern', 42); L.planta(s & (n3 > .28), .05, 'azure_bluet', 43); L.planta(s & (np.abs(zona) < .2), .05, S + 'folhas_caidas', 44); q = (h == -1) | (h == -2); i, k = np.nonzero(q & (h32(X, Z, 2240) < .035)); g.a[i, -g.lo[1], k] = g.id('lily_pad') if False else g.a[i, -g.lo[1], k]
    seco = (h > 1) & ~agr; seco[2:-2, 2:-2] &= ~(agr[4:, 2:-2] | agr[:-4, 2:-2] | agr[2:-2, 4:] | agr[2:-2, :-4]); cx, cz = mata.plano(L, 46, seco & (h > 3) & (h < 30), 6, .01); mata.jujutsu(L, 'Kyoto', 23, seco & (dv < 5), cheia, (9, cx, cz))
    def planta(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 1 or not seco[i, k] or math.hypot(x - cx, (z - cz) * 1.25) < 66 or not limpa(L, x, z, 3, True): return
        if c > .86: pedra(g, x, y, z, 1.6 + 2.2 * b, [('mossy_cobblestone', 2), ('stone', 2), ('moss_block', 1)])
        elif c > .66: moita(L, x, y, z, a, b, (VERM, LARA, CEDRO)[int(d * 2.99)])
    if cheia: grade(L, 9, 8, 2250, planta)
    for x, z, r in ((-6, 0, 9), (30, 16, 5)):                                        # islets of the lake
        g.fill((x - r - 2, -6, z - r - 2), (x + r + 2, 4, z + r + 2), lambda X, Y, Z: (np.hypot(X - x, (Z - z) * 1.25) / r) ** 2 + ((Y + 1) / 3.6) ** 2 < 1 + .15 * np.sin(np.arctan2(Z - z, X - x) * 3), [('moss_block', 4), ('mossy_cobblestone', 1)]); r > 6 and espalhada(L, x, z, 8, 5.6, 2, CARM, S + 'tronco_de_bordo'); pinheiro_torto(L, x + r // 2, z + 2, 7, 1, 61, CEDRO)
    return g.to_vox(), dict(tints=dict(grass=(138, 158, 66), foliage=(150, 120, 50), water=(70, 142, 140)))

# ---- Aldeia Amaldiçoada -----------------------------------------------------------------------------------------------------
def r_aldeia(X, Z, D, F): m = onda(X, Z, 82, 3, 57); return (1 - F) * (1.2 + 2.6 * m) + F * (-3.6 + 6.4 * suave(-.10, .16, m) + 3.5 * suave(.30, .52, m) + .9 * onda(X, Z, 14, 2, 2301))
def aldeia(raio=165, cheia=True):
    L = Terra(raio, 60, 12, 83); g = L.g; X, Z, n1, n2, n3 = base(L); C, E = X + 700., Z + 4400.; h = np.floor(r_aldeia(C, E, 150., 1.)); dv = queda(h)
    topo = L.ids(S + 'capim_encharcado', (n2 > .15, 'moss_block'), (n2 < -.12, S + 'capim_morto'), (n3 > .30, 'mud'), ((h == 1) & (n3 > -.1), 'mud'), (h < 1, 'mud'), ((h < -2) & (n2 > 0), 'clay')); topo = np.where(topo == g.id('clay'), g.id('mud'), topo); L.poe(h, topo, L.ids('mud', (n3 > .1, 'packed_mud')))
    s = h > 0; L.planta(s, .16, S + 'junco', 41); L.planta(s & (n2 < 0), .12, 'dead_bush', 42); L.planta(s & (n2 > 0), .16, 'fern', 43); L.planta(s & (n3 < -.2), .10, S + 'folhas_podres', 44); L.planta(s & (n1 > .15), .05, 'red_mushroom', 45)
    i, k = np.nonzero((h < 0) & (n2 > .02) & (h32(X, Z, 2320) < .10)); g.a[i, 1 - g.lo[1], k] = g.id('lily_pad')
    i, k = np.nonzero((h == -1) & (h32(X, Z, 2321) < .20)); g.a[i, -g.lo[1], k] = g.id(S + 'capim_encharcado'); g.a[i, 1 - g.lo[1], k] = g.id(S + 'junco'); i2 = h32(i, k, 2322) < .5; g.a[i[i2], 2 - g.lo[1], k[i2]] = g.id(S + 'junco')
    cx, cz = mata.plano(L, 60, h > -2, 6, .05); mata.jujutsu(L, 'Aldeia', 17, h > -6, cheia, (12, cx, cz))
    def resto(x, z, a, b, c, d):                                                     # drowned logs, moss on stones
        y = int(h[x + raio, z + raio])
        if math.hypot(x - cx, z - cz) < 84 or not limpa(L, x, z, 4, True): return
        if c < .16: t = a * 6.28; e = 5 + 4 * b; viga(g, [(x - math.cos(t) * e, max(y, 0) + .6, z - math.sin(t) * e), (x + math.cos(t) * e, max(y, 0) + 1.2, z + math.sin(t) * e)], 1.5, 1, S + 'casca_de_cipreste')
        elif c < .30 and y > 0: moita(L, x, y, z, a, b, CIPR)
        elif c < .40 and y > 0: pedra(g, x, y, z, 1.6 + 2 * b, [('mossy_cobblestone', 2), ('moss_block', 1), ('tuff', 1)])
    if cheia: grade(L, 11, 9, 2340, resto)
    return g.to_vox(), dict(tints=dict(grass=(96, 112, 62), foliage=(78, 92, 60), water=(44, 58, 40)))

# ---- Mar de Dagon -----------------------------------------------------------------------------------------------------------
def r_dagon(X, Z, D, F): m = onda(X, Z, 170, 4, 71); n = onda(X, Z, 40, 2, 2401); return -(9 + 20 * F) + F * (26 * suave(-.32, -.02, m) + 4.4 * suave(.02, .16, m) + 9 * suave(.24, .44, m)) + 1.4 * n
def dagon(raio=165, cheia=True):
    from kame import palma
    L = Terra(raio, 56, 34, 84); g = L.g; X, Z, n1, n2, n3 = base(L); C, E = X + 900., Z + 6100.; h = np.floor(r_dagon(C, E, 150., 1.)); dv = queda(h); verde = h > 4; AR = S + 'areia_de_dagon'
    topo = L.ids(AR, (verde, 'grass_block'), (verde & (n2 > .1), 'moss_block'), (verde & (n3 > .3), AR), ((h == 0) | (h == 1), S + 'areia_molhada'), (h < -8, 'sand'), ((h < -14) & (n2 > 0), 'gravel'), (dv > 3, 'sandstone')); L.poe(h, topo, L.ids('sandstone', (dv < 2, AR)))
    praia = (h > 1) & ~verde; L.planta(verde, .22, 'short_grass', 41); L.planta(verde & (n2 > 0), .16, 'fern', 42); L.planta(verde & (n3 < -.2), .08, 'orange_tulip', 43); L.planta(praia, .012, S + 'concha[facing=north]' if False else S + 'concha', 44); L.planta(praia, .006, S + 'estrela_do_mar', 45); raso = (h < -2) & (h > -14); L.planta(raso & (n2 > 0), .22, 'seagrass', 46)
    CAL = [('smooth_sandstone', 2), ('sandstone', 2), ('calcite', 2), ('diorite', 1)]
    def rocha(x, z, a, b, c, d):                                                      # stacks of white rock with green heads, and arches
        y = L.em(x, z)
        if not -22 < y < 2: return
        if c < .42:
            r = 5.5 + 3.5 * b; H = 15 + 13 * d; g.fill((x - r * 1.7, y - 3, z - r * 1.7), (x + r * 1.7, H, z + r * 1.7), lambda X, Y, Z: np.hypot(X - x, Z - z) < r * (1 + .16 * np.sin(np.arctan2(Z - z, X - x) * 3 + a * 6 + Y * .1) + .06 * np.sin(np.arctan2(Z - z, X - x) * 8 + Y * .5) - .34 * np.exp(-((Y - 2) / 3.2) ** 2) - .30 * np.clip((Y - H * .55) / (H * .45), 0, 1) ** 2), CAL)
            g.fill((x - r, H - 2, z - r), (x + r, H + 2, z + r), lambda X, Y, Z: (np.hypot(X - x, Z - z) / (r * .95)) ** 2 + ((Y - H + 1) / 2.6) ** 2 < 1, 'moss_block'); palma(_em(L, H + 1), x, z, 9 + int(d * 4), a * 6.28, 4); copa(g, [(x - 2, H + 2.5, z + 2, 2.4), (x + 1, H + 2, z - 3, 1.8)], (S + 'folha_de_coqueiro_clara', S + 'folha_de_coqueiro', S + 'folha_de_coqueiro'))
        elif c < .66: t = a * 6.28; e = 11 + 3 * b; H = 13 + 8 * d; u, w = math.cos(t), math.sin(t); viga(g, [(x - u * e, y - 4, z - w * e), (x - u * e * .9, H * 1.5, z - w * e * .9), (x + u * e * .7, H * 1.6, z + w * e * .7), (x + u * e, y - 4, z + w * e)], 4.6, 3.4, CAL, None, 14)
    cx, cz = mata.plano(L, 40, (h < -3) & (h > -16), 6, .05); longe = np.hypot(X - cx, Z - cz) > 62
    if cheia: grade(L, 60, 44, 2430, lambda x, z, *q: longe[x + raio, z + raio] and rocha(x, z, *q), 20)
    mata.jujutsu(L, 'Dagon', 29, h > -30, cheia, (7, cx, cz))
    return g.to_vox(), dict(tints=dict(grass=(126, 196, 84), foliage=(84, 168, 66), water=(64, 224, 226)))
class _em:
    """The land seen as flat at height y (for planting on a rock's head)."""
    def __init__(s, L, y): s.g = L.g; s.y = int(y)
    def em(s, x, z): return s.y

# ---- Terras do Jogo ---------------------------------------------------------------------------------------------------------
def r_jogo(X, Z, D, F):
    n = onda(X, Z, 110, 4, 62); a = D + 34 * n + 5 * onda(X, Z, 22, 2, 2501); cone_ = 142 * np.clip(1 - a / 300, 0, 1) ** 2; boca = np.clip(1 - a / 66, 0, 1); veia = np.abs(onda(X + 9 * onda(X, Z, 24, 2, 2502), Z, 150, 3, 63)); alto = np.where(a < 66, 142 * (1 - 66 / 300) ** 2 + 5 - 52 * suave(0, .55, boca), cone_ + 5 * np.exp(-((a - 70) / 9) ** 2)); return 8 + 6 * onda(X, Z, 120, 3, 64) * F * suave(60, 120, a) + alto - F * 4.4 * (1 - suave(.014, .040, veia)) * suave(80, 110, a)
def jogo(raio=165, cheia=True):
    L = Terra(raio, 128, 14, 85); g = L.g; X, Z, n1, n2, n3 = base(L); C, E = X + 1300., Z + 7700.; D = np.hypot(X + 78, Z + 70); h = np.floor(r_jogo(C, E, D, 1.)); aa = D + 34 * onda(C, E, 110, 4, 62) + 5 * onda(C, E, 22, 2, 2501); dv = queda(h); veia = np.abs(onda(C + 9 * onda(C, E, 24, 2, 2502), E, 150, 3, 63)); rio = (veia < .017) & (aa > 92); poco = (aa < 34)
    A = np.arctan2(Z + 70, X + 78); lingua = np.full(X.shape, 99.)                     # the mountain's three tongues of fire, rim to foot, winding (as the game's volcano)
    for q, f in enumerate((.30, 1.35, 2.75)): lingua = np.minimum(lingua, np.abs((A - f - np.sin(D * .06 + q * 2.1) * .15 - .16 * onda(D, D * 0 + q * 50, 24, 2, 2503) + 3 * np.pi) % (2 * np.pi) - np.pi) * D - D / 46)
    fogo = (lingua < 1.6) & (aa > 60) & (aa < 215); h = np.where((lingua < 3.4) & (aa > 60) & (aa < 215), h - 1, h); h = np.where(fogo, h - 1, h); dv = queda(h); lava = rio | poco | fogo; BJ, BE, BM = S + 'basalto_do_jogo', S + 'basalto_escuro_do_jogo', S + 'basalto_rachado_de_magma'
    topo = L.ids(BJ, (n2 > .12, BE), ((n2 < -.18), S + 'cinza_vulcanica'), ((n1 > .2) & (n3 > 0), S + 'escoria'), ((np.abs(n1) < .025) & (aa > 60), BM), ((veia < .034) & (aa > 80), BM), ((veia < .028) & (aa > 80) & (n3 > 0), S + 'rocha_derretida'), ((aa < 42), S + 'rocha_derretida'), ((aa > 100) & (onda(X, Z, 30, 2, 2510) > .56), S + 'enxofre'), ((aa > 62) & (aa < 190) & (np.floor(h / 3) % 5 == 0) & (h32(X, Z, 2511) < .62), S + 'faixa_de_ferro'), ((lingua < 3.4) & (aa > 60) & (aa < 215), 'obsidian'), ((lingua < 3.0) & (aa > 60) & (aa < 215) & (n3 > .1), BM), (h < 1, BE)); h = np.maximum(h, 1); L.poe(h, topo, L.ids(BJ, (n3 > .2, BE))); faixas(L, BJ, [BJ, BJ, BE, BJ, S + 'escoria', BJ, BE, BE, BJ, S + 'cinza_vulcanica', BJ], 1, None, 4)
    i, k = np.nonzero(lava); g.a[i, h[i, k].astype(int) - g.lo[1], k] = g.id('lava[level=0]')
    for a, b in zip(i.tolist(), k.tolist()):                                         # fire runs down each step
        for p, q in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if 0 <= a + p <= 2 * raio and 0 <= b + q <= 2 * raio and lava[a + p, b + q] and h[a + p, b + q] < h[a, b]: g.box(a + p - raio, int(h[a + p, b + q]) + 1, b + q - raio, a + p - raio, int(h[a, b]), b + q - raio, 'lava[level=0]')
    perto = lava.copy()
    for q in range(4): perto[1:] |= perto[:-1].copy(); perto[:-1] |= perto[1:].copy(); perto[:, 1:] |= perto[:, :-1].copy(); perto[:, :-1] |= perto[:, 1:].copy()
    cx, cz = mata.plano(L, 24, (aa > 110) & ~perto, 6, 0); mata.jujutsu(L, 'Jogo', 19, (aa > 76) & ~perto, cheia, (3, cx, cz))
    def resto(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if aa[i, k] < 74 or perto[i, k] or math.hypot(x - cx, z - cz) < 28 or not limpa(L, x, z, 3, True): return
        if c < .20: pedra(g, x, y, z, 1.6 + 3 * b, [(BE, 2), (BJ, 2), (BM, 1)])
        elif c < .27: H = 7 + d * 12; t = a * 6.28; g.fill((x - 7, y - 2, z - 7), (x + 7, y + H, z + 7), lambda X, Y, Z: np.hypot(X - x - math.cos(t) * (Y - y) * .25, Z - z - math.sin(t) * (Y - y) * .25) < (2.6 + b) * (1.02 - (Y - y) / H), BE)
    if cheia: grade(L, 12, 10, 2540, resto)
    return g.to_vox(), dict(tints=dict(grass=(110, 96, 60), foliage=(90, 76, 50), water=(90, 140, 140)))
def queimada(L, x, z, H, y0, log=None):
    g = L.g; M = log or S + 'madeira_queimada'; a = sorte(x, z, 2550)[0] * 6.28; viga(g, [(x + .5, y0 - 2, z + .5), (x + .5 + math.cos(a), y0 + H * .5, z + .5 + math.sin(a)), (x + .5 + math.cos(a) * 1.4, y0 + H, z + .5 + math.sin(a) * 1.4)], .5 + H * .07, .5, M)
    for q in range(5): t = a + q * 2.1; f = .42 + q * .12; e = H * (.36 - q * .03); viga(g, [(x + .5 + math.cos(a) * f, y0 + H * f, z + .5 + math.sin(a) * f), (x + .5 + math.cos(t) * e * .6, y0 + H * f + e * .3, z + .5 + math.sin(t) * e * .6), (x + .5 + math.cos(t) * e, y0 + H * f + e * .9, z + .5 + math.sin(t) * e)], .62, .45, M, None, 5)

# ---- Floresta de Hanami -----------------------------------------------------------------------------------------------------
def r_hanami(X, Z, D, F): p = onda(X, Z, 90, 3, 2601); return 7 + F * 22 * suave(.1, .5, onda(X, Z, 260, 3, 65)) + 5 * onda(X, Z, 90, 3, 66) - F * 13 * suave(.26, .42, p)
def hanami(raio=165, cheia=True):
    L = Terra(raio, 100, 14, 86); g = L.g; X, Z, n1, n2, n3 = base(L); C, E = X + 2700., Z + 8200.; h = np.floor(r_hanami(C, E, 150., 1.)); dv = queda(h); clar = onda(X, Z, 78, 2, 2620); prado = (clar > .06)
    topo = L.ids('grass_block', (n2 > .12, 'moss_block'), ((~prado) & (n2 < -.24), 'podzol'), (dv > 3, 'moss_block'), ((dv > 3) & (n3 > 0), 'mossy_cobblestone'), (h < 1, 'clay'), ((h < 1) & (n2 > 0), 'sand')); L.poe(h, topo, [('dirt', 4), ('mossy_cobblestone', 20)])
    s = h > 0; q = onda(X, Z, 17, 2, 2621)
    for k, (f, lo, hi) in enumerate((('pink_tulip', -.9, -.22), ('oxeye_daisy', -.22, -.06), ('orange_tulip', -.06, .06), ('azure_bluet', .06, .2), ('allium', .2, .9))): L.planta(s & prado & (q > lo) & (q <= hi), .34, f, 41 + k)
    L.planta(s & prado, .5, 'pink_petals[facing=north,flower_amount=4]', 50); L.planta(s, .22, 'short_grass', 47); L.planta(s & ~prado, .24, 'fern', 48)
    i, k = np.nonzero((h < 0) & (h32(X, Z, 2622) < .07)); g.a[i, 1 - g.lo[1], k] = g.id('lily_pad')
    cx, cz = mata.plano(L, 34, h > 1, 6, .08); mata.jujutsu(L, 'Hanami', 37, (h > 0) & (~prado | (h32(X, Z, 2650) < .22)), cheia, (4, cx, cz))
    def resto(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 1 or math.hypot(x - cx, z - cz) < 40 or not limpa(L, x, z, 3, True): return
        if prado[i, k] and c < .26: viva(x, y, z, a)
        elif c < .36: moita(L, x, y, z, a, b, HANA)
        elif c < .44: pedra(g, x, y, z, 1.6 + 2 * b, [('mossy_cobblestone', 2), ('moss_block', 2)])
    flores = []; viva = lambda x, y, z, a: flores.append((x, y, z))
    if cheia: grade(L, 11, 9, 2640, resto); mata.flores(L, flores, 37)
    return g.to_vox(), dict(tints=dict(grass=(106, 190, 70), foliage=(76, 160, 58), water=(86, 200, 206)))

# ---- Floresta Negra ---------------------------------------------------------------------------------------------------------
def r_negra(X, Z, D, F): p = onda(X, Z, 70, 3, 2701); return 7 + 8 * onda(X, Z, 120, 3, 54) + F * (18 * suave(.2, .5, onda(X, Z, 300, 3, 55)) - 11 * suave(.24, .38, p)) + 1.5 * onda(X, Z, 26, 2, 56)
def negra(raio=165, cheia=True):
    L = Terra(raio, 78, 12, 87); g = L.g; X, Z, n1, n2, n3 = base(L); C, E = X + 3900., Z + 9100.; h = np.floor(r_negra(C, E, 150., 1.)); dv = queda(h); veio = np.abs(onda(X, Z, 58, 3, 2720)) < .013; TN = S + 'terra_negra'
    topo = L.ids(TN, (n2 > .16, 'podzol'), (n2 < -.22, S + 'capim_morto'), ((n1 > .16) & (n3 > 0), S + 'raiz_negra'), (veio & (n3 > -.12), S + 'veio_amaldicoado'), (dv > 3, 'blackstone'), (h < 1, TN)); L.poe(h, topo, L.ids(TN, (dv > 2, 'blackstone'))); veios(L, 'blackstone', ['blackstone', 'deepslate', 'blackstone', 'cobbled_deepslate', 'basalt[axis=y]'], 7, .05)
    s = h > 0; L.planta(s, .10, 'dead_bush', 41); L.planta(s & (n2 > 0), .12, 'fern', 42); L.planta(s & (n3 < -.15) & (n1 > 0), .16, S + 'fungo_amaldicoado', 43); L.planta(s & (n2 < 0), .12, S + 'folhas_podres', 44)
    cx, cz = mata.plano(L, 34, h > 1, 6, .08); mata.jujutsu(L, 'Negra', 43, h > 0, cheia, (6, cx, cz))
    def resto(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if y < 1 or math.hypot(x - cx, z - cz) < 46 or not limpa(L, x, z, 3, True): return
        if c < .22:                                                                  # brambles: hoops of black thorn
            for q in range(3): t = a * 6 + q * 2.1; e = 3 + 3 * float(h32(x, q, 2741)); u, w = math.cos(t) * e, math.sin(t) * e; viga(g, [(x - u, L.em(round(x - u), round(z - w)) - 1, z - w), (x, y + e * 1.9, z), (x + u, L.em(round(x + u), round(z + w)) - 1, z + w)], .8, .6, S + 'raiz_negra', None, 9)
        elif c < .34: fungo(L, x, z, 3 + int(d * 6), 2.2 + 2 * b, y)
        elif c < .44: pedra(g, x, y, z, 1.6 + 2.4 * b, [('blackstone', 2), ('deepslate', 2), (S + 'veio_amaldicoado', 1)], 1.3)
    if cheia: grade(L, 11, 9, 2740, resto)
    return g.to_vox(), dict(tints=dict(grass=(74, 74, 58), foliage=(50, 58, 46), water=(20, 20, 32)))
def fungo(L, x, z, H, q, y0):
    g = L.g; viga(g, [(x + .5, y0 - 1, z + .5), (x + 1, y0 + H, z + .5)], .95, .7, S + 'madeira_negra'); g.fill((x - q - 1, y0 + H - 1, z - q - 1), (x + q + 2, y0 + H + q, z + q + 2), lambda X, Y, Z: ((np.hypot(X - x - .8, Z - z - .5) / q) ** 2 + ((Y - y0 - H) / (q * .7)) ** 2 < 1) & (Y >= y0 + H), lambda X, Y, Z, ax: np.where(h32(X, np.floor(Z) * 57 + Y, 2750) > .72, g.id(S + 'veio_amaldicoado'), g.id(S + 'folhas_violeta_cheia')))

for _k in ('templos', 'kyoto', 'aldeia', 'dagon', 'jogo', 'hanami', 'negra'): globals()[_k + '_antes'] = (lambda f: lambda: f(cheia=False))(globals()[_k])

# ---- the cities -------------------------------------------------------------------------------------------------------------
def poe_cidade(L, qual, seed, half, dy, corta=None):
    import cidade
    g = L.g; p, nome, t = cidade.pecas(qual, seed, half); i, j, k = p[:, 0] - g.lo[0], p[:, 1] + dy - g.lo[1], p[:, 2] - g.lo[2]; ok = (j >= 0) & (j < g.a.shape[1]); ids = {v: (0 if n is None else g.id(n)) for v, n in nome.items()}; q = np.array([ids[int(v)] for v in t], np.uint16); ok &= True if corta is None else corta(p); g.a[i[ok], j[ok], k[ok]] = q[ok]
def shibuya(raio=165, half=112):
    L = Terra(raio, 104, 30, 88); g = L.g; X, Z, n1, n2, n3 = base(L); borda = np.maximum(np.maximum(-half - X, X - half + 1), np.maximum(-half - Z, Z - half + 1)); fora = np.maximum(borda, 0); h = 2 + suave(3, 30, fora) * (5 + 7 * n1 + 9 * suave(.0, .4, onda(X, Z, 90, 2, 2801))); rio = np.abs(X - half - 24 - 5 * onda(X * 0, Z, 80, 2, 2802)); calha = (rio < 9) & (borda > 6); h = np.where((rio < 26) & (borda > 6), 2 + (h - 2) * suave(11, 26, rio), h); h = np.where(calha, -3, h); h = np.floor(h); dv = queda(h); cam = (np.abs(onda(X, Z, 70, 2, 2803)) < .035) & (borda > 3) & ~calha
    topo = L.ids('grass_block', (n2 > .2, 'moss_block'), (cam, 'gravel'), ((rio >= 9) & (rio < 13) & (borda > 6), S + 'calcada_escura_de_shibuya'), (calha, 'gray_concrete'), (calha & (rio < 5), 'gravel'), ((borda > -1) & (borda < 4) & ~calha, S + 'calcada_de_shibuya')); L.poe(h, topo, L.ids('stone', (True | (h > 0), 'dirt'), ((rio < 12) & (borda > 6), 'light_gray_concrete')))
    m = (rio >= 9) & (rio < 10) & (borda > 6); i, k = np.nonzero(m); g.a[i, 3 - g.lo[1], k] = g.id(S + 'grade_de_protecao')
    s = (borda > 4) & (h > 1) & ~cam & (rio > 13); L.planta(s, .16, 'short_grass', 41); L.planta(s & (n3 > .2), .10, 'azure_bluet', 42); L.planta(s & (n2 < -.15), .08, 'cornflower', 43); L.planta(s & (n3 < -.25), .08, 'pink_petals[facing=north,flower_amount=4]', 44)
    def planta(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if borda[i, k] < 9 or cam[i, k] or rio[i, k] < 14 or dv[i, k] > 3: return
        if c < .52: arvore(L, x, z, 9 + int(d * 8), 4.4 + 2.2 * b, y, RUA, S + 'tronco_de_rua')
        elif c < .62: espalhada(L, x, z, 7 + int(d * 3), 4.8 + 1.5 * b, y, SAKURB, 'cherry_log')
        elif c < .72: moita(L, x, y, z, a, b, RUA)
        elif c < .75: pedra(g, x, y, z, 1.5 + 1.5 * b, [('stone', 2), ('mossy_cobblestone', 1)])
    grade(L, 9, 8, 2810, planta); poe_cidade(L, 'shibuya', 7, half, 2)
    return g.to_vox(), dict(tints=dict(grass=(116, 160, 78), foliage=(92, 142, 66), water=(78, 128, 140)))
def colonia(raio=165, half=112):
    L = Terra(raio, 90, 14, 89); g = L.g; X, Z, n1, n2, n3 = base(L); borda = np.maximum(np.maximum(-half - X, X - half + 1), np.maximum(-half - Z, Z - half + 1)); f = suave(2, 26, borda); h = 2 + f * (4 + 8 * n1 + 1.5 * n3 + 9 * suave(.05, .4, onda(X, Z, 80, 2, 2901)))
    for a in range(9):                                                                # craters of the fights, with rain in them
        t = a * .698 + .3; e = 138 + 9 * math.sin(a * 5); x, z = (e if abs(math.cos(t)) > .7 else e * math.cos(t) * 1.3), (e * math.sin(t) * 1.35 if abs(math.cos(t)) > .7 else math.copysign(e, math.sin(t))); x = math.copysign(x, math.cos(t)); r = 9 + 5 * math.sin(a * 3 + 1) ** 2; q = np.hypot(X - x, Z - z) / r + .12 * n3; h = np.where((q < 1.5) & (borda > 3), np.where(q < 1, 4 - 8 * (1 - q * q), np.maximum(h, 4) * suave(1, 1.5, q) + (5.4) * (1 - suave(1, 1.5, q))), h)
    h = np.floor(h); dv = queda(h); racha = (np.abs(onda(X, Z, 34, 2, 2902)) < .03) & (borda > 3); h = np.where(racha & (h > 2), h - 2 - (n3 > 0), h)
    topo = L.ids('coarse_dirt', (n2 > .1, 'gravel'), (n3 > .25, S + 'entulho'), ((n2 < -.16), 'grass_block'), ((n2 < -.1) & (n3 < -.1), S + 'capim_morto'), (racha, S + 'terra_negra'), (dv > 3, 'stone'), (h < 1, 'gravel')); L.poe(h, topo, L.ids('stone', (dv < 2, 'dirt'))); faixas(L, 'stone', ['stone', S + 'entulho', 'tuff', 'stone', 'andesite'])
    s = (borda > 2) & (h > 0) & ~racha; L.planta(s, .09, 'dead_bush', 41); L.planta(s & (topo == g.id('grass_block')), .4, S + 'mato_de_rua', 42); L.planta(s & (n2 < 0), .07, 'short_grass', 43)
    def planta(x, z, a, b, c, d):
        i, k = x + raio, z + raio; y = int(h[i, k])
        if borda[i, k] < 9 or y < 1: return
        if c < .30: queimada(L, x, z, 8 + int(d * 8), y, 'dark_oak_wood' if a < .6 else None)
        elif c < .40: arvore(L, x, z, 8 + int(d * 6), 4 + 2 * b, y, F_('de_cipreste_claras', 'de_cipreste', 'de_cipreste'), S + 'tronco_de_rua')
        elif c < .54: pedra(g, x, y, z, 1.6 + 2.4 * b, [(S + 'entulho', 3), (S + 'concreto_da_colonia', 2), ('stone', 1)])
        elif c < .66:                                                                 # slabs of the city thrown here
            t = a * 6.28; H = 5 + 7 * d; u, w = math.cos(t), math.sin(t); g.fill((x - 7, y - 3, z - 7), (x + 7, y + H, z + 7), lambda X, Y, Z: (np.abs((X - x) * u + (Z - z) * w - (Y - y) * .45) < .9) & (np.abs(-(X - x) * w + (Z - z) * u) < 3.2 + b * 2 - .2 * (Y - y)), lambda X, Y, Z, ax: np.where((np.floor(Y) % 4 < 2) & (np.floor(X + Z) % 3 != 0), g.id(S + 'janela_da_colonia'), g.id(S + 'concreto_escuro_da_colonia')))
    grade(L, 11, 9, 2910, planta); poe_cidade(L, 'colonia', 7, half, 2 - 10)
    return g.to_vox(), dict(tints=dict(grass=(112, 116, 68), foliage=(92, 102, 60), water=(74, 92, 110)))
