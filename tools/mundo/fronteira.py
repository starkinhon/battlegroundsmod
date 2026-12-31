"""A piece of the new world at its real size, where three biomes meet: the land of geracao.py, dressed with the rocks and trees of the
approved places. fronteira:tres = Terras do Dragao, Deserto Vermelho, Picos do Dragao."""
import numpy as np
from ruido import Terra, onda, suave, h32
from arena_esferas import ball, boulder
from paozu import copa
from terras import PEDRA
from deserto import FAIXAS
from kame import palma
import geracao
from geracao import ID
FO, FC = 'soulsbattlegrounds:folhas_da_folha_cheia', 'soulsbattlegrounds:folhas_da_folha_clara_cheia'
CX, CZ, MUNDO = 2672, -2960, 1                                        # the middle of the piece in that world

def tres(raio=175):
    geracao.ANCORA = False; L = Terra(raio, 118, 26, 31); g = L.g; X, Z = L.X, L.Z; B, h, W = geracao.mundo_(X + float(CX), Z + float(CZ), MUNDO); h = np.floor(np.clip(h, -16, 108)); n1, n2, n3 = onda(X, Z, 60, 3, 901), onda(X, Z, 22, 3, 902), onda(X, Z, 8, 2, 903)
    q = np.pad(h, 1, mode='edge'); dv = np.maximum.reduce([h - q[:-2, 1:-1], h - q[2:, 1:-1], h - q[1:-1, :-2], h - q[1:-1, 2:]])
    # the skin: at a border the two grounds enter one another in tongues and spots
    ids = [ID[b] for b in ('terras_do_dragao', 'deserto_vermelho', 'picos_do_dragao')]; P = np.stack([W[i] for i in ids]); r = [n1, onda(X, Z, 48, 3, 911), onda(X, Z, 54, 3, 912)]; k = np.where(P > 0, P + .34 * np.stack(r) + .16 * np.stack([n3, -n3, n2]), -9).argmax(0); meio = np.sort(P, 0)[-1] < .80
    verde, vermelho, pico = k == 0, k == 1, k == 2; rocha = dv > 1
    topo = L.ids('grass_block', (verde & meio & (n2 > .28), 'coarse_dirt'), (verde & (dv > 2), 'smooth_sandstone'), (vermelho, 'red_sand'), (vermelho & rocha, 'red_sandstone'), (vermelho & ~rocha & (n1 > .4), 'smooth_red_sandstone'), (vermelho & meio & (n3 > .3), 'coarse_dirt'), (pico & rocha, 'smooth_sandstone'), (pico & ~rocha & (n2 > .34), 'packed_mud'), (h <= 0, 'sand'))
    faixa = onda(X, Z, 5, 1, 507); L.poe(h, topo, L.ids('sandstone', (faixa > .1, 'smooth_sandstone'), (faixa > .45, 'packed_mud'), (faixa < -.5, 'granite'), (vermelho, 'red_sandstone')))
    A = g.a; ys = np.arange(g.lo[1], g.hi[1] + 1)[None, :, None] + np.round(n2 * 2.2)[:, None, :]; tab = np.array([g.id(b) for b in FAIXAS], np.uint16); e = A == g.id('red_sandstone'); A[e] = tab[(np.broadcast_to(ys, A.shape)[e].astype(int)) % len(FAIXAS)]
    fp = np.array([g.id(b) for b in ('sandstone', 'smooth_sandstone', 'smooth_sandstone', 'packed_mud', 'sandstone', 'granite', 'smooth_sandstone')], np.uint16); e = (A == g.id('sandstone')) & np.broadcast_to(pico[:, None, :], A.shape); A[e] = fp[(np.broadcast_to(ys, A.shape)[e].astype(int) // 2) % len(fp)]
    relva = (topo == g.id('grass_block')) & (h > 0); L.planta(relva & (n2 > -.2), .11, 'short_grass', 41); L.planta(relva & (n2 > .25), .05, 'dandelion', 42); L.planta(relva & (n2 < -.25), .05, 'oxeye_daisy', 43); L.planta(relva & (n3 > .3), .03, 'poppy', 44); L.planta((topo == g.id('red_sand')) & (h > 0), .012, 'dead_bush', 61)
    N = raio // 9
    for i in range(-N, N + 1):
        for j in range(-N, N + 1):
            a, b, c = (float(h32(i, j, s)) for s in (71, 72, 73)); x, z = round(i * 9 + a * 7), round(j * 9 + b * 7); u, o = x + raio, z + raio
            if max(abs(x), abs(z)) > raio - 8 or h[u, o] < 1 or dv[u, o] > 2: continue
            y, bosque = int(h[u, o]), n1[u, o] - n2[u, o] * .5
            if k[u, o] == 1:
                if c < .10: boulder(g, x, y, z, 1.5 + 2.6 * b, [('red_sandstone', 2), ('orange_terracotta', 2), ('smooth_red_sandstone', 1)], .8)
                elif c < .19:
                    H = 4 + int(a * 4); gt = 'green_terracotta'; g.box(x, y + 1, z, x, y + H, z, gt); g.box(x - 2, y + 3, z, x, y + 3, z, gt); g.box(x - 2, y + 3, z, x - 2, y + 5, z, gt); g.box(x, y + 2, z, x + 2, y + 2, z, gt); g.box(x + 2, y + 2, z, x + 2, y + 4, z, gt)
            elif not relva[u, o]: continue
            elif c < (.05 + .75 * max(0, bosque)) * (1 if k[u, o] == 0 else .55): copa(L, x, z, 6 + int(a * 5), 3.6 + 2 * b)
            elif c > .90: boulder(g, x, y, z, 1.4 + 2.2 * b, PEDRA, .8)
            elif c > .84: ball(g, (x, y + 1, z), 1.4 + b * 1.4, FO, 1.2); ball(g, (x + 2, y + 1, z + 1), 1.1 + a, FC, 1.2)
    return g.to_vox(), dict(tints=dict(grass=(140, 224, 78), foliage=(88, 178, 58), water=(80, 190, 236)))
