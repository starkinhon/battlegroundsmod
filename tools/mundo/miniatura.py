"""The world as a model on a table: one block of the model = 24 of the world across and 8 up. miniatura:novo, miniatura:hoje (from
the game: runServer -Pgera=mapa, files named in MAPA_HOJE)."""
import json, os
import numpy as np
from ruido import h32, onda, suave, S
from grid import Grid
from scipy import ndimage as nd
import geracao
from geracao import BIOMAS, ID
NOMES = {k.split('.')[-1]: v for k, v in json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/soulsbattlegrounds/lang/pt_br.json'))).items() if k.startswith('biome.')}
PASSO, ALTO, N = 24, 8., 340
F = S + 'folhas_'
# ground (list = scattered), what the steep parts show, then what stands on it: (chance, tallest, block, trunk or not)
PELE = dict(
    terras_do_dragao=(['grass_block'], 'smooth_sandstone', [(.025, 2, F + 'da_folha_clara_cheia')]), montanhas_paozu=(['grass_block'], 'stone', [(.13, 2, F + 'da_folha_cheia')]),
    terra_sagrada_de_karin=(['moss_block'], 'stone', [(.42, 2, F + 'da_folha_cheia'), (.08, 3, F + 'da_folha_clara_cheia')]), deserto_vermelho=(['red_sand'], 'orange_terracotta', [(.012, 2, 'green_terracotta')]),
    norte_gelado=(['snow_block'], 'packed_ice', [(.05, 2, 'spruce_leaves')]), picos_do_dragao=(['smooth_sandstone', 'grass_block'], 'sandstone', [(.03, 1, F + 'da_folha_clara_cheia')]), mar_do_sul=(['sand'], 'sand', [(.12, 2, F + 'da_folha_clara_cheia')]),
    floresta_da_folha=(['grass_block'], 'stone', [(.36, 2, F + 'da_folha_cheia'), (.05, 4, F + 'da_folha_cheia')]), vila_da_chuva=(['mud', 'gravel', 'light_gray_concrete_powder'], 'stone', [(.05, 7, 'gray_concrete'), (.03, 4, 'cyan_terracotta')]),
    monte_myoboku=(['moss_block', 'grass_block'], 'mossy_cobblestone', [(.10, 3, 'lime_concrete'), (.05, 5, 'andesite'), (.015, 1, 'orange_concrete')]), mar_da_nevoa=(['gravel', 'grass_block'], 'stone', [(.12, 2, 'spruce_leaves')]),
    deserto_do_vento=(['sand'], 'sandstone', [(.008, 2, 'cut_sandstone')]), floresta_da_morte=(['podzol', 'mud'], 'mud', [(.52, 4, F + 'da_morte')]), vale_do_fim=(['grass_block'], 'stone', [(.08, 2, F + 'da_folha_cheia'), (.02, 1, 'cobblestone')]),
    shibuya=(['gray_concrete'], 'gray_concrete', []), templos_antigos=(['grass_block'], 'mossy_stone_bricks', [(.26, 2, F + 'de_cedro'), (.10, 2, F + 'de_sakura_clara'), (.008, 3, 'red_concrete')]),
    outono_de_kyoto=(['podzol', 'grass_block'], 'stone', [(.20, 2, F + 'de_bordo_laranjas'), (.13, 2, F + 'de_bordo_vermelhas'), (.09, 2, F + 'de_ginkgo')]), aldeia_amaldicoada=(['mud', 'packed_mud'], 'mud', [(.22, 3, F + 'de_cipreste')]), mar_de_dagon=(['sand'], 'sand', [(.12, 2, F + 'de_hanami_vivas')]),
    terras_do_jogo=(['blackstone', 'basalt'], 'blackstone', [(.02, 2, 'smooth_basalt')]), floresta_de_hanami=(['grass_block', 'moss_block'], 'stone', [(.26, 3, F + 'de_hanami'), (.12, 5, F + 'de_hanami_vivas')]),
    colonia_do_jogo_do_abate=(['coarse_dirt', 'gravel'], 'gravel', [(.10, 4, 'light_gray_concrete'), (.05, 6, 'gray_concrete'), (.05, 1, F + 'de_rua')]), floresta_negra=([S + 'terra_negra'], 'blackstone', [(.42, 3, F + 'negras')]))

def modelo(nomes, B, H, lava=None):
    """B: index in nomes and H: height in blocks for each of the N x N columns."""
    y = np.floor(np.where(H > 0, H / ALTO + 1, np.maximum(H / ALTO, -5))).astype(int); y = np.where((H > 0) & (y < 1), 1, y); topo_ = int(y.max()) + 12; g = Grid((0, -7, 0), (N - 1, topo_, N - 1), 1); X, Z = np.meshgrid(np.arange(N), np.arange(N), indexing='ij')
    q = np.pad(y, 1, mode='edge'); low = np.minimum.reduce([q[:-2, 1:-1], q[2:, 1:-1], q[1:-1, :-2], q[1:-1, 2:]]); dv = y - low; cor = np.zeros((N, N), np.uint16); lado = cor.copy(); a, b = h32(X, Z, 3), h32(X, Z, 4); planta = []
    for k, n in enumerate(nomes):
        m = B == k
        if not m.any(): continue
        chao, pedra, gente = PELE[n]; sc = np.floor((onda(X, Z, 9, 2, 8 + k) * .5 + .5) * len(chao) * .999).astype(int).clip(0, len(chao) - 1); cor[m] = np.array([g.id(c) for c in chao])[sc[m]]; lado[m] = g.id(pedra)
        if n in ('terras_do_jogo',) and lava is not None: cor[m & lava] = g.id('orange_concrete')
        if n in ('terras_do_dragao', 'montanhas_paozu', 'terra_sagrada_de_karin', 'floresta_da_folha', 'vale_do_fim', 'picos_do_dragao'): pass
        t = a.copy()
        for c, alt, bl in gente:
            e = m & (t >= 0) & (t < c) & (y > 0) & (dv < 3); planta.append((e, alt, bl, n)); t = np.where(e, -1, t - c)
        if n == 'shibuya':                                             # streets every six blocks, towers between them, taller to the middle
            f = nd.distance_transform_edt(m); rua = (X % 6 == 0) | (Z % 6 == 0); lote = h32(X // 6, Z // 6, 5) * .7 + h32(X // 3, Z // 3, 6) * .3; alt = np.floor(1 + 9 * lote ** 2 * np.clip(f / 16, .2, 1.2)).astype(int); e = m & ~rua & (y > 0) & (f > 2)
            for bl, i in (('white_concrete', 0), ('light_gray_concrete', 1), ('cyan_terracotta', 2), ('light_blue_concrete', 3)): planta.append((e & (np.floor(h32(X // 3, Z // 3, 7) * 4) == i), alt, bl, 'fixo'))
    praia = (H > 0) & (H < 3) & ~np.isin(B, [k for k, n in enumerate(nomes) if n in ('aldeia_amaldicoada', 'floresta_da_morte', 'vila_da_chuva', 'shibuya')]); praia &= nd.binary_dilation(H <= -5, iterations=2); cor = np.where(praia, g.id('sand'), np.where((dv > 2), lado, np.where(H <= 0, np.where(H < -12, g.id('gravel'), g.id('sand')), cor)))
    ys = np.arange(-7, topo_ + 1)[None, :, None]; Y, L = y[:, None, :], low[:, None, :]; borda = np.zeros((N, N), bool); borda[[0, -1]] = True; borda[:, [0, -1]] = True; fundo = np.where(borda[:, None, :], -7, np.minimum(L, Y - 1))
    g.a[:] = np.where((ys <= Y) & (ys >= fundo), np.where(ys == Y, cor[:, None, :], np.where((ys >= Y - 1) & (Y > 0) & (dv[:, None, :] < 3), cor[:, None, :] * 0 + g.id('dirt'), lado[:, None, :])), 0)
    a_ = (g.a == 0) & (ys > Y) & (ys <= 0); g.a[a_] = g.id('water[level=0]')
    for e, alt, bl, n in planta:
        i, k = np.nonzero(e & ~praia); t = (alt[i, k] if n == 'fixo' else 1 + np.floor(b[i, k] * alt).astype(int)); bid = g.id(bl)
        for q in range(1, int(t.max(initial=0)) + 1): o = t >= q; g.a[i[o], np.minimum(y[i[o], k[o]] + q + 7, g.a.shape[1] - 1), k[o]] = bid
    v = g.to_vox(); R = N // 2; v.b = {(x - R, h, z - R): s for (x, h, z), s in v.b.items()}
    # a name over each patch, at the point deepest inside it
    nm = []
    for k, n in enumerate(nomes):
        lab, c = nd.label(B == k)
        for w in range(1, c + 1):
            o = lab == w
            if o.sum() < 300: continue
            d = nd.distance_transform_edt(np.pad(o, 1))[1:-1, 1:-1]; i, j = np.unravel_index(d.argmax(), d.shape); nm.append([NOMES[n], int(i) - R, int(max(y[max(0, i - 6):i + 7, max(0, j - 6):j + 7].max(), 0)) + 11, int(j) - R])
    return v, dict(tints=dict(grass=(128, 206, 84), foliage=(84, 168, 62), water=(64, 160, 226)), nomes=nm)

def novo(mundo=None):
    n = int(os.environ.get('MUNDO', '1')) if mundo is None else mundo; x = (np.arange(N) - N // 2) * float(PASSO); X, Z = np.meshgrid(x, x, indexing='ij'); B, H, W = geracao.mundo_(X, Z, n); D, _ = geracao.lugares(X, Z, n); return modelo(BIOMAS, B, H, (D[ID['terras_do_jogo']] < 95) | (onda(X, Z, 400, 3, 9) > .5))

def mapa_hoje():
    """The dump: names, biome and height per point, step. A cave that opens at that height takes the biome beside it."""
    p = os.environ['MAPA_HOJE']; t = open(p + '.txt').read().split('\n'); n, passo = map(int, t[0].split()); nomes = t[1].split(); a = np.fromfile(p + '.bin', np.uint8).reshape(n, n, 3); B = a[..., 0].astype(int); cav = np.isin(B, [k for k, b in enumerate(nomes) if b not in geracao.CORES])
    if cav.any(): B = B[tuple(nd.distance_transform_edt(cav, return_distances=False, return_indices=True))]
    return nomes, B, a[..., 1].astype(np.int8).astype(float) * 256 + a[..., 2] - 63, passo

def hoje():
    nomes, B, H, passo = mapa_hoje(); n = len(B); i = np.ix_(*[(n // 2 + np.floor((np.arange(N) - N // 2) * PASSO / passo)).astype(int)] * 2); return modelo(nomes, B[i], H[i])
