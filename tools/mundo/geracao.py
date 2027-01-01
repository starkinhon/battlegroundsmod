"""The new making of the Souls world: which biome stands where and how high its land is, for any column, from hashes of its position.

Each universe is a COUNTRY about 3400 blocks across, laid on a grid of hexagons coloured with three colours: a country only touches the
other two universes, and every corner is where the three meet. A country holds each biome of its universe once: one in the middle, the
others around it in a fixed order (so the neighbours make sense), turned a little, mirrored or not, the cold ones to one side and the
hot ones to the other; the rows of countries alternate, so cold meets cold and hot meets hot. A column belongs to the nearest of these
points, looked for from a place bent by noise so the borders wind. Every biome has its own relief, and near a border the reliefs melt
into each other.

python3 tools/mundo/geracao.py <out.png> [world number] [half side] [step]   the map from above"""
import math, sys
import numpy as np
from ruido import onda, suave, h32
import terras, paozu
PAIS, BORDA, DOBRA = 3400., 200., 420.                                # a country's width; how far the reliefs mix; how far the borders bend
DB, NA, JJ = 0, 1, 2
# the middle, then the ring: (biome, angle: 90 = the cold side, 270 = the hot side, distance from the middle, size)
PAISES = [
    [('terras_do_dragao', 0, 0, 1.12), ('norte_gelado', 90, .36, 1.06), ('picos_do_dragao', 148, .35, .92), ('deserto_vermelho', 206, .36, 1.0), ('mar_do_sul', 268, .37, 1.1), ('terra_sagrada_de_karin', 330, .35, .94), ('montanhas_paozu', 32, .35, 1.0)],
    [('floresta_da_folha', 0, 0, 1.1), ('vila_da_chuva', 90, .35, .96), ('monte_myoboku', 146, .35, .94), ('mar_da_nevoa', 204, .37, 1.08), ('deserto_do_vento', 268, .36, 1.06), ('floresta_da_morte', 326, .34, .9), ('vale_do_fim', 32, .35, .96)],
    [('shibuya', 0, 0, 1.06), ('templos_antigos', 90, .36, 1.0), ('outono_de_kyoto', 138, .36, 1.0), ('aldeia_amaldicoada', 182, .35, .92), ('mar_de_dagon', 226, .38, 1.08), ('terras_do_jogo', 270, .36, 1.0), ('floresta_de_hanami', 314, .36, 1.0), ('colonia_do_jogo_do_abate', 0, .35, .94), ('floresta_negra', 44, .35, .94)]]
BIOMAS = [b[0] for p in PAISES for b in p]; ID = {b: i for i, b in enumerate(BIOMAS)}; UNI = np.array([u for u, p in enumerate(PAISES) for _ in p])
MARES = {ID[b] for b in ('mar_do_sul', 'mar_da_nevoa', 'mar_de_dagon')}
ANCORA = True                                                          # False: the maps of the page Stark approved, whose worlds started anywhere (fronteira.py, miniatura.py)

def pais(i, j): return int((i - (j - (j & 1)) // 2 - j) % 3)

def pontos(i, j, mundo):
    """The points of the country i, j: x, z, biome, size."""
    u = pais(i, j); r = [float(h32(i, j, mundo * 7 + s)) for s in (1, 2, 3, 4)]; cx, cz = (i + .5 * (j & 1)) * PAIS + (r[0] - .5) * 200, j * PAIS * .866 + (r[1] - .5) * 200
    gira = (r[2] - .5) * 36; esp = -1 if r[3] < .5 else 1; ladof = -1 if j & 1 else 1; out = []
    for k, (b, a, d, t) in enumerate(PAISES[u]):
        a = math.radians(a + gira); q, w = (float(h32(i * 16 + k, j, mundo * 7 + s)) - .5 for s in (5, 6)); out.append((cx + math.cos(a) * d * PAIS * esp + q * 150, cz - math.sin(a) * d * PAIS * ladof + w * 150, ID[b], t))
    return out

def dobra(X, Z, m):
    """Where a column looks for its biome: the whole map turned by the world's own angle, then bent, wide and then fine."""
    a = float(h32(m, 5, 6)) * 2 * math.pi; ox, oz = (float(h32(m, k, 7)) * 60000 // 1 for k in (1, 2)); A, B = X * math.cos(a) - Z * math.sin(a) + ox, X * math.sin(a) + Z * math.cos(a) + oz
    A, B = A + DOBRA * onda(X, Z, 1250, 3, m + 11) + 190 * onda(X, Z, 470, 4, m + 15) + 44 * onda(X, Z, 130, 4, m + 13), B + DOBRA * onda(X, Z, 1250, 3, m + 12) + 190 * onda(X, Z, 470, 4, m + 16) + 44 * onda(X, Z, 130, 4, m + 14)
    return A, B

def comeco(mundo):
    """Where the world's middle falls: in the Terras do Dragao of some country, off its middle towards a corner where the three universes meet."""
    i, j = (int(float(h32(mundo, k, 7)) * 64) - 32 for k in (1, 2))
    while pais(i, j) != DB: i += 1
    x, z = pontos(i, j, mundo)[0][:2]; a = math.radians(30 + 60 * int(float(h32(mundo, 3, 7)) * 6)); o = np.zeros((1, 1)); A, B = dobra(o, o, mundo * 1000); return x + math.cos(a) * 380 - float(A[0, 0]), z + math.sin(a) * 380 - float(B[0, 0])

ANG = [None]                                                          # which way each column of the last lugares() lies from the nearest volcano
def lugares(X, Z, mundo):
    """For every column: how much of each biome is in it (n biomes first), and how far it is from its own biome's middle."""
    m = mundo * 1000; A, B = dobra(X, Z, m); s = comeco(mundo) if ANCORA else (0, 0); A, B = A + s[0], B + s[1]; i0, i1 = math.floor(A.min() / PAIS) - 1, math.ceil(A.max() / PAIS) + 1; j0, j1 = math.floor(B.min() / (PAIS * .866)) - 1, math.ceil(B.max() / (PAIS * .866)) + 1; D = np.full((len(BIOMAS),) + X.shape, 1e9); ANG[0] = np.zeros(X.shape); J = ID['terras_do_jogo']
    for i in range(i0, i1 + 1):
        for j in range(j0, j1 + 1):
            for x, z, b, t in pontos(i, j, mundo):
                d = np.hypot(A - x, B - z) - (t - 1) * 1100
                if b == J: ANG[0] = np.where(d < D[b], np.arctan2(B - z, A - x), ANG[0])
                D[b] = np.minimum(D[b], d)
    p = D.min(0); W = np.clip(1 - (D - p) / BORDA, 0, 1) ** 2; W /= W.sum(0); return D, W

def crista(X, Z, tam, oit, s): return 1 - np.abs(onda(X, Z, tam, oit, s)) * 2

# ------ the relief of each biome: blocks over the sea's surface. D: distance from the biome's middle; F: 0 at the border, 1 inside.
def r_terras(X, Z, D, F): h, q, *_ = terras.chao(X, Z); return h + 3 + 5 * onda(X, Z, 520, 2, 21) + q * F
def r_paozu(X, Z, D, F):
    h, ag, *_ = paozu.chao(X + 5000, Z + 5000); b = 26 * suave(-.1, .6, onda(X, Z, 420, 3, 22)); return np.maximum(h + b, (h + b) * .6 + ag * F * (1 + .35 * suave(-.2, .5, onda(X, Z, 380, 2, 23))))
def r_karin(X, Z, D, F): return 7 + 9 * onda(X, Z, 230, 3, 24) + 2 * onda(X, Z, 40, 2, 25)
def r_deserto(X, Z, D, F):
    n2 = onda(X, Z, 42, 3, 702); m = onda(X, Z, 150, 3, 705) + .05 * n2; q = 0.
    for a, alt in ((.16, 14), (.24, 18), (.34, 16), (.45, 14)): q = q + alt * suave(a, a + .02, m)
    v = np.abs(onda(X + n2 * 20, Z, 330, 3, 26)); return 9 + 5 * onda(X, Z, 170, 2, 701) + q * F * suave(.03, .10, v) - 4 * (1 - suave(.015, .05, v)) * F
# The biomes made anew (naruto.py, jujutsu.py, dragao.py) with what their pages dug by hand made to repeat over the land. Java: world/Reliefs.java
def cel(X, tam): return np.floor(X / tam)
def viz(X, Z, tam):
    i0, k0 = cel(X, tam), cel(Z, tam)
    for a in (-1, 0, 1):
        for b in (-1, 0, 1): yield i0 + a, k0 + b
def lagos(X, Z, tam, chance, s, rx, rz):
    """A lake to a cell, when it has one: under 1 is water; how far (in lake radii) the nearest is."""
    m = np.full(X.shape, 9.)
    for i, k in viz(X, Z, tam): g = .8 + .4 * h32(i, k, s + 3); e = np.sqrt(((X - (i + .5 + (h32(i, k, s + 1) - .5) * .5) * tam) / (rx * g)) ** 2 + ((Z - (k + .5 + (h32(i, k, s + 2) - .5) * .5) * tam) / (rz * g)) ** 2); m = np.where(h32(i, k, s) < chance, np.minimum(m, e), m)
    return np.where(m > 2.2, 9, m + .28 * onda(X, Z, 38, 3, s + 9))
def r_folha(*a): return naruto.r_folha(*a)
def r_morte(*a): return naruto.r_morte(*a)
def r_vale(*a): return naruto.r_vale(*a)
def r_chuva(*a): return naruto.r_chuva(*a)
def r_myoboku(*a): return np.minimum(naruto.r_myoboku(*a), 128)
def r_nevoa(*a): return np.clip(naruto.r_nevoa(*a), -26, 100)
def oasis(X, Z):
    i, k = cel(X, 420), cel(Z, 420); cx, cz = (i + .3 + .4 * h32(i, k, 1751)) * 420, (k + .3 + .4 * h32(i, k, 1752)) * 420; r = np.hypot(X - cx, (Z - cz) * 1.2)
    return np.where((h32(i, k, 1750) > .62) | (r > 60) | (naruto.mesas(cx, cz) > .11), 999, r + 4 * onda(X, Z, 22, 2, 1710))
def r_vento(X, Z, D, F): h = naruto.r_vento(X, Z, D, F); r = np.where(F > .9, oasis(X, Z), 999); return np.where(r < 12, -3 + np.clip(r - 8, 0, 4) * .8, np.where(r < 34, np.minimum(h, 1.5 + (h - 1.5) * suave(17, 34, r)), h))
def r_templos(X, Z, D, F): h = np.clip(jujutsu.r_templos(X, Z, D, F), 2, 126); g = np.where(F > .5, lagos(X, Z, 300., .6, 2120, 30, 22), 9); return np.where(g < 1, h + (-1 - 4 * (1 - g) - h) * F, np.where(g < 1.25, h + (np.minimum(h, 3 + (g - 1) * 60) - h) * F, h))
def r_kyoto(X, Z, D, F): h = jujutsu.r_kyoto(X, Z, D, F); g = np.where(F > .5, lagos(X, Z, 260., .7, 2220, 48, 36), 9); return np.where(g < 1, h + (-1 - 4.5 * (1 - g) - h) * F, np.where(g < 1.6, h + (np.minimum(h, 1.6 + np.maximum(g - 1.02, 0) * 26) - h) * F, h))
def r_aldeia(*a): return jujutsu.r_aldeia(*a)
def r_dagon(*a): return jujutsu.r_dagon(*a)
def r_hanami(*a): return jujutsu.r_hanami(*a)
def r_negra(*a): return jujutsu.r_negra(*a)
def r_jogo(X, Z, D, F, A=0.):
    """A: which way the column lies from the volcano's middle: its three tongues of fire, rim to foot."""
    h = jujutsu.r_jogo(X, Z, D, F); a = D + 34 * onda(X, Z, 110, 4, 62) + 5 * onda(X, Z, 22, 2, 2501); l = np.full(X.shape, 99.)
    for q, f in enumerate((.30, 1.35, 2.75)): l = np.minimum(l, np.abs((A - f - np.sin(D * .06 + q * 2.1) * .15 - .16 * onda(D, D * 0 + q * 50, 24, 2, 2503) + 3 * np.pi) % (2 * np.pi) - np.pi) * D - D / 46)
    h = np.where((a > 60) & (a < 215), h - np.where(l < 1.6, 2, np.where(l < 3.4, 1, 0)), h); return np.where(h < 1, h + (1 - h) * F, h)
def r_norte(X, Z, D, F):
    h = np.clip(dragao.r_norte(X, Z, D, F), -9, 160); w, _ = dragao.geleira(X, Z); n2 = onda(X, Z, 22, 3, 902); g = (w < .062) & (h > 3) & (F > .5)
    h = np.where(g & (np.abs(onda(X + 6 * n2, Z * .55, 30, 2, 3105)) < .035), np.maximum(h - 9, 1), h); return np.where(g & (np.abs(onda(X, Z + 5 * n2, 44, 2, 3106)) < .02), np.maximum(h - 5, 1), h)
def r_picos(X, Z, D, F):
    h = dragao.r_picos(X, Z, D, F); um = np.ones(X.shape); dentro = F > .5
    for i, k in viz(X, Z, 66):                                         # the craters of the fight
        cx, cz, r = i * 66 + h32(i, k, 3220) * 40, k * 66 + h32(i, k, 3221) * 40, 9 + 11 * h32(i, k, 3223); q = np.hypot(X - cx, Z - cz) / r; e = dentro & (h32(i, k, 3222) < .42) & (q <= 1.75)
        if not e.any(): continue
        q = q * (1 + .10 * np.sin(np.arctan2(Z - cz, X - cx) * 7 + cx)); y = dragao.r_picos(cx, cz, D, um); e &= (y > 7) & (y < 60) & (np.abs(h - y) < 9); h = np.where(e & (q < 1), y + 2.6 - (r * .42 + 2.6) * (1 - q * q), np.where(e & (q >= 1) & (q < 1.55), h + (2.6 + y - h) * (1 - suave(1, 1.55, q)), h))
    i, k = cel(X, 460), cel(Z, 460); t = h32(i, k, 3231) * 6.28; u, v, a, b = np.cos(t), np.sin(t), X - (i + .5) * 460, Z - (k + .5) * 460; al, la = a * u + b * v, -a * v + b * u    # the furrow a blast ploughed
    e = dentro & (h32(i, k, 3230) < .7) & (al > -96) & (al < 78) & (np.abs(la) < 20); q = np.abs(la + 2.5 * onda(X, Z, 8, 2, 903)) / (5.5 + 3.5 * suave(-90, 70, al)); h = np.where(e & (q < 1.6) & (h > 5), np.where(q < 1, h - 6.5 * (1 - q * q), h + 1.8 * (1 - suave(1, 1.6, q))), h); return np.clip(h, -5, 110)
def r_sul(*a): return dragao.r_sul(*a)
def r_colonia(X, Z, D, F): return 7 + 3 * onda(X, Z, 260, 2, 59) + 1.2 * onda(X, Z, 40, 2, 60)
def r_shibuya(X, Z, D, F): return 5 + .8 * onda(X, Z, 200, 2, 61)
def relevo(b, X, Z, D, F, A=0.):
    """The biome's relief; the modules that hold the new ones need this one, so they come in on the first call."""
    global naruto, jujutsu, dragao
    if 'naruto' not in globals(): import naruto, jujutsu, dragao
    return r_jogo(X, Z, D, F, A) if RELEVO[b] is r_jogo else RELEVO[b](X, Z, D, F)
RELEVO = [r_terras, r_norte, r_picos, r_deserto, r_sul, r_karin, r_paozu, r_folha, r_chuva, r_myoboku, r_nevoa, r_vento, r_morte, r_vale, r_shibuya, r_templos, r_kyoto, r_aldeia, r_dagon, r_jogo, r_hanami, r_colonia, r_negra]
SECO = [ID[b] for b in ('deserto_vermelho', 'deserto_do_vento', 'shibuya', 'colonia_do_jogo_do_abate', 'terras_do_jogo', 'vale_do_fim', 'norte_gelado', 'picos_do_dragao')]   # no wandering river crosses these

def rios(X, Z, tam=1900.):
    """The rivers run between the cells of a wide net, so they join and never close in small rings: how far (in blocks) the nearest is."""
    A = (X + 230 * onda(X, Z, 640, 3, 82) + 34 * onda(X, Z, 120, 2, 84)) / tam; B = (Z + 230 * onda(X, Z, 640, 3, 83) + 34 * onda(X, Z, 120, 2, 85)) / tam; i, k = np.floor(A).astype(int), np.floor(B).astype(int); d1 = np.full(X.shape, 9.); d2 = d1.copy()
    for a in range(-2, 3):
        for b in range(-2, 3): d = np.hypot(i + a + .1 + .8 * h32(i + a, k + b, 86) - A, k + b + .1 + .8 * h32(i + a, k + b, 87) - B); d2 = np.minimum(d2, np.maximum(d, d1)); d1 = np.minimum(d1, d)
    return (d2 - d1) * tam / 2

def mundo_(X, Z, mundo=1):
    """Biome and height (blocks over the sea's surface; 0 or less is under water) of every column."""
    D, W = lugares(X, Z, mundo); m = mundo * 1000; h = np.zeros(X.shape); ox, oz = (float(h32(mundo, k, 9)) * 40000 // 1 for k in (1, 2)); C, E = X + ox, Z + oz
    SM = sum(W[b] for b in MARES)
    for b in range(len(BIOMAS)):
        k = W[b] > 0
        if not k.any(): continue
        P = SM if b in MARES else W[b]                                 # between two seas there is no shore
        if k.all(): h += W[b] * relevo(b, C, E, D[b], suave(.5, 1, P), ANG[0])
        else:
            i, j = np.nonzero(k); x0, x1, z0, z1 = i.min(), i.max() + 1, j.min(), j.max() + 1; q = np.s_[x0:x1, z0:z1]; h[q] += W[b][q] * relevo(b, C[q], E[q], D[b][q], suave(.5, 1, P[q]), ANG[0][q])
    rio = rios(C, E) / 1500; seco = sum(W[b] for b in SECO) + sum(W[b] for b in MARES); f = suave(.6, .15, seco); vale = suave(.012, .10, rio)
    h = np.where(h > 0, h * (1 - f * (1 - vale)) + f * (1 - vale) * 1.5, h) - 6 * f * (1 - suave(.005, .015, rio)) * (h > -2)
    return W.argmax(0), h, W

CORES = dict(terras_do_dragao=0x7cc94a, norte_gelado=0xe8f2fb, picos_do_dragao=0xc79a5b, deserto_vermelho=0xd9703a, mar_do_sul=0x2cc4ec, terra_sagrada_de_karin=0x4fa83c, montanhas_paozu=0x9adf66, floresta_da_folha=0x3f8f35, vila_da_chuva=0x6d7f86, monte_myoboku=0x8db13a, mar_da_nevoa=0x5d8792, deserto_do_vento=0xecd692, floresta_da_morte=0x2f4527, vale_do_fim=0x6f9a4a, shibuya=0x9aa0ac, templos_antigos=0xf0a3bd, outono_de_kyoto=0xe0762c, aldeia_amaldicoada=0x5c6232, mar_de_dagon=0x1fae9e, terras_do_jogo=0x4a3530, floresta_de_hanami=0x37b06a, colonia_do_jogo_do_abate=0xa58f74, floresta_negra=0x2a2733)

def pinta(nomes, B, H, passo):
    """The map: colour of the biome, shade of the slope, blue where there is water."""
    c = np.array([[CORES.get(n, 0) >> 16, CORES.get(n, 0) >> 8 & 255, CORES.get(n, 0) & 255] for n in nomes], float); im = c[B]; gx, gz = np.gradient(H.astype(float), passo); l = np.clip(1 + (gx + gz) * -.55, .55, 1.35)[..., None]; agua = np.clip(-H / 30., 0, 1)[..., None]; mar = im * .25 + np.array([40, 120, 175]) * .75; im = np.where((H <= 0)[..., None], mar * (1 - .45 * agua), im * l * (1 + np.clip(H / 400., 0, .3))[..., None]); return np.clip(im, 0, 255).astype(np.uint8).transpose(1, 0, 2)

if __name__ == '__main__':
    from PIL import Image
    n, lado, passo = (int(a) for a in (sys.argv[2:] + ['1', '4096', '16'][len(sys.argv) - 2:])); x = np.arange(-lado, lado, passo).astype(float); X, Z = np.meshgrid(x, x, indexing='ij'); B, H, W = mundo_(X, Z, n); H = np.floor(H)
    Image.fromarray(pinta(BIOMAS, B, H, passo)).save(sys.argv[1]); print({BIOMAS[b]: round(100 * float((B == b).mean()), 1) for b in np.argsort(-np.bincount(B.ravel(), minlength=len(BIOMAS)))}, 'alto', H.max(), 'mar %.0f%%' % (100 * (H <= 0).mean()))
