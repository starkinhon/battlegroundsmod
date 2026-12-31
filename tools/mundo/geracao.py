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

def lugares(X, Z, mundo):
    """For every column: how much of each biome is in it (n biomes first), and how far it is from its own biome's middle."""
    m = mundo * 1000; A, B = dobra(X, Z, m); s = comeco(mundo) if ANCORA else (0, 0); A, B = A + s[0], B + s[1]; i0, i1 = math.floor(A.min() / PAIS) - 1, math.ceil(A.max() / PAIS) + 1; j0, j1 = math.floor(B.min() / (PAIS * .866)) - 1, math.ceil(B.max() / (PAIS * .866)) + 1; D = np.full((len(BIOMAS),) + X.shape, 1e9)
    for i in range(i0, i1 + 1):
        for j in range(j0, j1 + 1):
            for x, z, b, t in pontos(i, j, mundo): D[b] = np.minimum(D[b], np.hypot(A - x, B - z) - (t - 1) * 1100)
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
def r_norte(X, Z, D, F): c = np.clip(crista(X, Z, 560, 5, 27), 0, 1); return 12 + 30 * F * suave(-.3, .4, onda(X, Z, 700, 2, 28)) + 118 * F * c ** 3 * suave(1000, 250, D) + 4 * onda(X, Z, 60, 2, 29)
def r_picos(X, Z, D, F):
    c = np.clip(crista(X, Z, 380, 5, 31), 0, 1); h = 16 + 120 * F * c ** 2.4 * (.35 + .65 * suave(-.4, .3, onda(X, Z, 520, 2, 32))); d = 11.; e = h / d; k = np.floor(e); return np.where(h > 26, (k + suave(.25, .75, e - k)) * d, h)     # broad steps, as the rocks of the anime
def r_folha(X, Z, D, F): return 12 + 13 * onda(X, Z, 300, 3, 33) + 4 * onda(X, Z, 70, 2, 34) + 22 * F * suave(.34, .40, onda(X, Z, 420, 3, 35))
def r_morte(X, Z, D, F): return 3.5 + 5 * onda(X, Z, 120, 3, 36) + 8 * F * suave(.1, .6, onda(X, Z, 420, 2, 37))
def r_vento(X, Z, D, F):
    n = onda(X, Z, 90, 2, 38); m = onda(X, Z, 260, 3, 39); du = 1 - np.abs(onda(X + n * 30, Z * .5, 150, 2, 40)) * 1.6; return 8 + 15 * F * np.clip(du, 0, 1) ** 1.6 + 40 * F * suave(.30, .33, m + .03 * n) + 16 * F * suave(.42, .45, m + .03 * n)
def r_vale(X, Z, D, F): g = rios(X + 900, Z, 1000.) / 1100; alto = 24 + 26 * F * suave(-.3, .5, onda(X, Z, 480, 3, 42)) + 4 * onda(X, Z, 60, 2, 43); return alto * (1 - F) + F * (2 + (alto - 2) * suave(.035, .075, g) - 6 * (1 - suave(.012, .034, g)))
def r_chuva(X, Z, D, F): return 2.5 + 10 * onda(X, Z, 210, 3, 44) - 5 * F * suave(.0, .4, onda(X, Z, 260, 2, 45)) + 20 * F * suave(.36, .5, onda(X, Z, 380, 3, 46))
def r_myoboku(X, Z, D, F): n = onda(X, Z, 330, 3, 47) * 34 + 24; d = 9.; e = n / d; k = np.floor(e); return np.maximum((k + suave(.45, .8, e - k)) * d, 3) * F + 14 * (1 - F) + 1.5 * onda(X, Z, 40, 2, 48)
def r_kyoto(X, Z, D, F): return 7 + 48 * F * suave(.0, .62, onda(X, Z, 460, 4, 49)) + 3 * onda(X, Z, 70, 2, 50)
def r_templos(X, Z, D, F): c = np.clip(crista(X, Z, 420, 4, 51), 0, 1); return 14 + 72 * F * c ** 1.7 * (.45 + .55 * suave(-.4, .4, onda(X, Z, 600, 2, 52))) + 4 * onda(X, Z, 50, 2, 53)
def r_negra(X, Z, D, F): return 9 + 9 * onda(X, Z, 180, 3, 54) + 24 * F * suave(.25, .6, onda(X, Z, 420, 3, 55)) + 1.5 * onda(X, Z, 26, 2, 56)
def r_aldeia(X, Z, D, F): return 1.2 + 2.6 * onda(X, Z, 90, 3, 57) + 4 * F * suave(.3, .6, onda(X, Z, 300, 2, 58))
def r_colonia(X, Z, D, F): return 7 + 3 * onda(X, Z, 260, 2, 59) + 1.2 * onda(X, Z, 40, 2, 60)
def r_shibuya(X, Z, D, F): return 5 + .8 * onda(X, Z, 200, 2, 61)
def r_jogo(X, Z, D, F):
    n = onda(X, Z, 110, 4, 62); a = D + 46 * n; cone = 112 * np.clip(1 - a / 430, 0, 1) ** 1.55; boca = np.clip(1 - a / 74, 0, 1); veia = np.abs(onda(X, Z, 240, 3, 63)); return 8 + 9 * onda(X, Z, 200, 3, 64) * F + np.where(a < 74, 112 * (1 - 74 / 430) ** 1.55 - 44 * suave(0, .7, boca), cone) - 5 * F * (1 - suave(.02, .05, veia)) * suave(120, 260, a)
def r_hanami(X, Z, D, F): return 7 + 26 * F * suave(.1, .55, onda(X, Z, 340, 3, 65)) + 5 * onda(X, Z, 90, 3, 66)
def ilhas(X, Z, F, tam, a, alt, s): m = onda(X, Z, tam, 4, s); return -(9 + 24 * F) + 4 * onda(X, Z, 90, 2, s + 1) + (33 + alt) * suave(a - .16, a + .2, m) * F
def r_sul(X, Z, D, F): return ilhas(X, Z, F, 300, .40, 7, 67)
def r_nevoa(X, Z, D, F): return ilhas(X, Z, F, 260, .36, 22, 69)
def r_dagon(X, Z, D, F): return ilhas(X, Z, F, 280, .42, 6, 71)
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
        if k.all(): h += W[b] * RELEVO[b](C, E, D[b], suave(.5, 1, P))
        else:
            i, j = np.nonzero(k); x0, x1, z0, z1 = i.min(), i.max() + 1, j.min(), j.max() + 1; q = np.s_[x0:x1, z0:z1]; h[q] += W[b][q] * RELEVO[b](C[q], E[q], D[b][q], suave(.5, 1, P[q]))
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
