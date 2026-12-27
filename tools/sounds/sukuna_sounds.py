#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Sukuna (sounds/sukuna/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do Stark) + graves sintetizados. As
ferramentas sao as de gilgamesh_sounds.py (src, mix, sala, master...) e jinwoo_sounds.py (grave, reforca, leva, pedras).

Uso: python3 tools/sounds/sukuna_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em sukuna_fontes.md.

A voz dele e a cozinha de um templo: cutelo, tesoura de osso, faca sendo afiada, pano e carne abrindo, sino e madeira de santuario. O corte
e seco e limpo; quem faz barulho e o que foi cortado. A Fuga e fogo gravado: isqueiro, fogueira, lava, madeira do arco rangendo.
O Santuario (V) e do Stark e nao passa por aqui. Nada de chiado sintetico que sobe. Grave reforcado no Corte que Divide o Mundo, no grid do
Clivar, no estouro da Cravada e no da Fuga. Cada estouro e outro. Os tempos sao os do codigo (ticks / 20). Todo som some aos poucos, menos
os de EMENDA, seguidos na hora por outro.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from gilgamesh_sounds import boom, coro, mix, ronco, sala, src
from jinwoo_sounds import grave, leva, pedras, reforca

SONS = {}
EMENDA = {'mundo_arma', 'alvo_abre', 'cravada_corta'}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


def lamina(k, sp=1, fo=.25):
    """O corte em si: cada um de uma gravacao."""
    return [lambda: src(512785, .1, .6, sp, fo=fo), lambda: src(370204, 0, .6, .95 * sp, fo=fo), lambda: src(512785, .72, .7, sp, fo=fo), lambda: src(512785, 1.48, .7, .95 * sp, fo=fo), lambda: src(512785, 2.36, .8, sp, fo=fo)][k % 5]()


def fio(k, sp=1):
    """O aco que fica cantando."""
    return [lambda: src(846415, 2.66, 1.1, sp, fo=.7), lambda: src(592021, 2.4, .9, sp, fo=.5), lambda: src(846415, 4.72, .9, sp, fo=.6), lambda: src(611310, 8.16, 1.1, sp, fo=.7), lambda: src(846415, 7.4, 1.2, sp, fo=.8)][k % 5]()


def tesoura(k, sp=1):
    return [lambda: src(457038, .46, .35, sp), lambda: src(436768, 1.06, .35, sp), lambda: src(457038, 1.32, .4, sp), lambda: src(436768, 1.52, .4, sp), lambda: src(457038, 3.66, .3, sp)][k % 5]()


def carne(k, sp=1):
    return [lambda: src(504615, .12, .7, sp, fo=.3), lambda: src(522168, .02, .7, sp, fo=.3), lambda: src(757506, 1.4, .9, .85 * sp, fo=.4), lambda: src(530919, .64, .8, sp, fo=.4), lambda: src(607909, .85, 1.1, .85 * sp, fo=.5)][k % 5]()


def coracao(sp=.85, d=.6):
    return src(588575, 0, d, sp)


# ==================================================================================================== Z, Desmantelar

def corte(k):
    # um toque: a mao passa e o corte ja foi
    return sala(mix(.9, (0, 1, lamina(k)), (0, -3, tesoura(k, .9)), (0, -8, fio(k, .95)), (0, -1, boom(.35, 190, 60, 20, 11)), (.01, -4, src(['golpe2', 'golpe3', 'golpe1', 'golpe2'][k], [.12, .17, .08, .12][k], .45, .85))), 1, .16)


for _k in range(4):
    som(f'desm_corte_{_k + 1}', -13.5)(lambda k=_k: corte(k))


@som('desm_rajada', -11.5)
def _():
    # o 3o toque: seis cortes em .15 s
    c = [(t, v, lamina(k, sp)) for t, v, k, sp in ((0, 0, 0, .9), (.05, -1, 1, 1.1), (.06, -2, 3, .85), (.1, -1, 4, 1.05), (.11, -2, 2, .95), (.15, 1, 0, .8))]
    d = [(t, -6, tesoura(i, .85 + .07 * i)) for i, t in enumerate((0, .05, .1, .15))]
    return sala(mix(1.4, *c, *d, (0, 0, boom(.7, 170, 48, 12, 5, 3)), (.15, -6, fio(0, .9)), (.15, -1, src('espadao', .06, 1, .85, fo=.6)), (.06, -4, src(565970, .08, .9, .8, fo=.4))), 1.2, .18)


def grande(k):
    # solto do canto: 1, 2 ou 3 palavras dentro dele
    m = mix([1.5, 1.9, 2.5][k], (0, 1, lamina([2, 4, 3][k], [.8, .68, .6][k], .4)), (0, 0, src(448009, .2, 1, [.95, .85, .75][k], fo=.6)), (0, 0, boom([.8, 1, 1.3][k], 170, [46, 42, 38][k], 11, [4.6, 3.8, 3][k], 3)),
            (0, -5, fio([1, 3, 4][k], [.85, .75, .65][k])), (.02, -2 + k, src([565970, 719005, 676626][k], [.08, 3.28, .02][k], .9, [.8, .8, .6][k], fo=.4)), *([(0, 2, grave(2, 41, 3, 3.2, .07)), (.05, 0, lamina(0, .62, .4)), (.08, -2, src('racha', .02, 2.6, .9, fo=1.4))] if k == 2 else []))
    return sala(reforca(m, 2.5, bate=[0]) if k == 2 else m, 1.3 + .3 * k, .17 + .02 * k)


for _k in range(3):
    som(f'desm_grande_{_k + 1}', [-12.5, -11.5, -10][_k])(lambda k=_k: grande(k))


def pega(k):
    # a carne abre um instante depois do corte
    return sala(mix(.9, (0, 1, carne(k)), (0, -1, src([504626, 'corta', 574821][k], [.42, 0, .04][k], .6, [.95, .8, .8][k], fo=.3)), (0, -1, boom(.4, 160, 54, 16, 9)), (.05, -6, src(453769, .15, .7, 1, fo=.4))), .8, .14)


for _k in range(3):
    som(f'desm_acerta_{_k + 1}', -14.5)(lambda k=_k: pega(k))


def palavra(k):
    # "Escama do dragao..." cada palavra acende uma estrela na mao: madeira de templo, sino e a lamina raspando
    return sala(mix(1.5, (0, 0, src(717371, [0, 1.1, 2.24][k], .6, [.62, .66, .7][k], fo=.3)), (0, 0, src(616335, 0, 2.6, [.8, .9, 1][k], fo=1.4)), (0, -5, fio([2, 0, 4][k], [.6, .66, .72][k])), (0, 0, boom(.8, 100, [38, 41, 44][k], 9, 4.4)), (0, -4 + k, coro(1.5, [(65.4, 98), (65.4, 98, 103.8), (65.4, 98, 103.8, 130.8)][k], [(0, .7), (.5, 1), (1.5, 0)]))), 1.9, .25)


for _k in range(3):
    som(f'canto_{_k + 1}', -14.5 + _k * .7)(lambda k=_k: palavra(k))


@som('canto_segura', -19)
def _():
    # o canto fica no ar enquanto ele segura (ate 12.5 s); some aos poucos quando solta
    d = 12.6
    e = [(0, 0), (1.5, .8), (3, 1), (d - 1, 1), (d, .4)]
    return sala(mix(d, (0, 0, ronco(d, [(0, 40), (2, 46), (d, 48)], e, [(0, 2), (3, 5), (d, 6)])), (0, -5, leva(763799, .2, d, .85, e)), (0, -4, leva(713696, 1, d, 1, e)), (0, -6, coro(d, (65.4, 98, 103.8), e)), *[(1.2 + 2.6 * i, -9, fio(i, .55)) for i in range(4)]), 2, .25)


@som('canto_gesto', -13)
def _():
    # a barra cheia: 1 s juntando as duas maos ate a estrela abrir
    e = [(0, .3), (.95, 1), (1.1, .4), (2.4, 0)]
    return sala(mix(2.4, (0, 0, leva(259554, .3, 2.4, .8, [(0, .5), (.9, 1), (1, 0), (2.4, 0)])), (0, 0, leva(397352, 1.5, 2.4, .5, e)), (0, -5, ronco(2.4, [(0, 40), (1, 64), (2.4, 40)], e, [(0, 4), (1, 14), (2.4, 6)])), (0, -1, coro(2.4, (65.4, 98, 103.8, 138.6), e)),
                    (.5, 1, coracao(.75, .6)), (1, 1, src(717371, 1.1, .6, .55, fo=.3)), (1, 1, src(131348, .02, 3, .8, fo=1.8)), (1, 1, boom(1.1, 130, 38, 9, 3.4, 3)), (1, -4, fio(0, .7))), 2.2, .26)


@som('canto_quebra', -14.5)
def _():
    return sala(mix(1.1, (0, 0, src('vidro', 0, 1, .7, hi=5000, fo=.6)), (0, 0, src(717371, 0, .5, .8)), (0, 0, boom(.6, 120, 46, 12, 6)), (0, -3, src('lento_sai', .3, 1.2, .9, fo=.7))), 1.3, .2)


# ==================================================================================================== Corte que Divide o Mundo

@som('mundo_arma', -14)
def _():
    # .3 s: tudo para
    d = .32
    return sala(mix(d, (0, 0, leva(417033, 1.1, d, .8, [(0, .4), (d, 1)])), (0, -4, coracao(.85, .4)), (0, -5, leva(713696, 1.6, d, .7, [(0, .5), (d, 1)]))), 1.6, .24)


@som('mundo_corta', -8)
def _():
    # o corte atravessa 200 blocos: a lamina, o trovao seco dela e o mundo se abrindo atras
    m = mix(5.2, (0, 2, lamina(0, .55, .5)), (0, 1, src('espadao', .06, 1.5, .55, fo=.9)), (0, 0, src(448009, .2, 1.6, .6, fo=1)), (.02, 1, src(721072, .8, 5, .85, fo=3)), (0, 4, grave(4.2, 33, 3.4, 3.8, .05)), (0, -2, fio(4, .55)), (.08, 1, src('racha', .02, 5, .7, fo=2.4)), (.3, 0, src(222521, .3, 4.6, .8, fi=.2, fo=2.6)),
            (.5, -3, src(844329, 5, 4, .8, fi=.3, fo=2.2)), (0, -6, coro(4, (49, 65.4, 98, 103.8), [(0, 1), (4, 0)])), *pedras(3.4, 16, -10, .5))
    return sala(reforca(m, 4.5, bate=[0]), 2.6, .24)


@som('mundo_grade', -8)
def _():
    # agachado: nove linhas em pe e nove deitadas, uma depois da outra
    c = [(.028 * i, -1 - (i % 3), lamina(i, .6 + .035 * (i % 6), .4)) for i in range(9)]
    m = mix(5.0, *c, (0, 1, src(840628, .62, 4.6, .8, fo=2.8)), (0, 4, grave(4, 35, 3.2, 3.7, .05)), (0, 0, src(866995, .1, 2, .7, fo=1.2)), (.24, 0, src('espada6', .54, 1.4, .6, fo=.8)), (.25, 0, src(721600, .5, 5, .85, fo=2.6)), (.1, -1, src('penhasco', 1, 5, .9, fi=.2, fo=2.6)), *pedras(3, 16, -9, .3))
    return sala(reforca(m, 4.5, bate=[0]), 2.4, .22)


@som('mundo_acerta', -11.5)
def _():
    return sala(mix(1.8, (0, 1, carne(3, .75)), (0, 1, carne(0, .7)), (0, 1, src('final', 0, 1.3, .7)), (0, 1, boom(1, 140, 40, 10, 4, 3)), (.04, -2, src(453769, .15, 1.2, .75, fo=.6)), (0, -5, fio(3, .7))), 1.4, .19)


# ==================================================================================================== Shift Z, cortes que nascem no alvo

@som('alvo_abre', -15.5)
def _():
    # ele abre a mao: .25 s e o primeiro corte aparece
    d = .3
    return sala(mix(d, (0, 0, src('manto', 0, .6, 1.2)), (0, 0, leva(592021, 2.05, d, .8, [(0, .4), (d, 1)])), (0, 0, coracao(.9, .4)), (0, -3, src(717371, 1.1, .4, .6))), 1.2, .2)


def risco(k):
    # curto: um a cada .06 s, do fino e longo ao curto e grosso
    sp = [1.15, .95, 1.05, .82, 1.25, .9][k]
    return sala(mix(.5, (0, 1, lamina(k, sp, .2)), (0, -2, tesoura(k, sp)), (0, 0, carne(k, 1.1 * sp)), (0, -2, boom(.25, 170 * sp, 64, 22, 14))), .7, .13)


for _k in range(6):
    som(f'alvo_corta_{_k + 1}', -16)(lambda k=_k: risco(k))


@som('alvo_ultimo', -10)
def _():
    # o vigesimo joga longe
    m = mix(2.2, (0, 1, lamina(4, .65, .4)), (0, 1, src(448009, .2, 1.4, .7, fo=.8)), (0, 1, carne(1, .7)), (0, 0, src('chutao', 0, 1.2, .7)), (0, 2, grave(1.8, 42, 3, 3.2, .06)), (.03, 0, src(530919, .64, 1.4, .75, fo=.8)), (0, -5, fio(1, .7)), (.08, -3, src(453769, .15, 1.2, .8, fo=.6)))
    return sala(reforca(m, 3, bate=[0]), 1.5, .19)


# ==================================================================================================== X, Clivar

@som('clivar_corre', -13)
def _():
    # .15 s agachado, depois arranca
    return sala(mix(1.5, (0, -2, src('manto', 0, .5, 1)), (.15, 1, src('passo', 0, .9, .8)), (.15, 1, boom(.6, 140, 46, 12, 6)), (.15, 0, src('soco_lento4', .4, 1.4, 1, fo=.8)), (.17, -1, src(711657, 0, 1, .95, fo=.6)), (.3, -5, leva(361487, 11, 1, 1, [(0, .4), (.4, 1), (1, 0)]))), 1.1, .16)


@som('clivar_agarra', -12)
def _():
    # pelo pescoco, com uma mao
    return sala(mix(1.3, (0, 1, src('bate6', 0, .9, .8)), (0, 1, src('chute_m', 0, .5, .75)), (0, 0, boom(.6, 140, 46, 12, 5.5, 3)), (.04, 0, src('aperta', 2.1, 1.3, .8, fo=.6)), (.1, -1, src(676988, 0, .9, .75, fo=.4)), (.05, -3, src(652660, .1, .7, .8))), 1, .15)


@som('clivar_prensa', -11)
def _():
    # contra a parede
    return sala(mix(1.6, (0, 1, src('parede', 0, 1.8, .85, fo=1)), (0, 1, src('bate1', 0, 1, .7)), (0, 1, boom(.8, 130, 42, 11, 4.4, 3)), (0, 0, src(522099, 0, 1.2, .9)), *pedras(1, 6, -9, .1)), 1.3, .17)


@som('clivar_mede', -14.5)
def _():
    # 2.4 s: linhas finas correm pelo corpo ate a grade fechar; a faca vai sendo afiada, cada vez mais junto
    d = 2.5
    e = [(0, .3), (1.4, .7), (2.35, 1), (d, .8)]
    c, t, k = [], .05, 0
    while t < 2.35:
        u = t / 2.4
        f = fio(k, 1.15 - .3 * u)[:int(.5 * g.SR)]
        c.append((t, -3 + 4 * u, g.fade(f, .003, .35)))
        t += .42 - .3 * u
        k += 1
    return sala(mix(d, *c, (0, 0, leva(259554, .3, d, .75, e)), (0, 0, leva('aperta', .5, d, .7, e)), (0, -7, ronco(d, [(0, 40), (d, 60)], e, [(0, 4), (d, 15)])), (0, -4, coro(d, (98, 103.8, 146.8), e)), *[(x, -5, coracao(.95, .5)) for x in (.1, .75, 1.3, 1.75, 2.1, 2.35)]), 1.4, .2)


@som('clivar_fecha', -8.8)
def _():
    # a grade fecha: silhueta preta por .25 s e centenas de pedacos brancos estouram
    c = [(.012 * i, -2 - i % 3, tesoura(i, .7 + .06 * (i % 5))) for i in range(9)]
    m = mix(3.2, (0, 2, lamina(3, .6, .4)), (0, 1, src('espada6', .54, 1.4, .7, fo=.8)), *c, (0, 3, grave(2.6, 38, 3.2, 3.6, .06)), (0, 1, src('final', 0, 1.3, .6)), (.03, 1, carne(1, .7)), (.25, 1, src(739189, 1.38, 2, .75, fo=1.2)), (.25, 0, src('gelo1', .2, 1.9, .6, hi=5000, fo=1.2)), (.25, 1, boom(1.2, 120, 38, 8, 3, 3)), (.27, 0, src(453769, .15, 1.6, .7, fo=.9)))
    return sala(reforca(m, 4, bate=[0, .25]), 1.7, .2)


@som('clivar_desmonta', -13)
def _():
    # morreu: os cubos da grade se soltam e caem na poca
    p = [(.28 + 1.5 * (i / 13) ** .8, -1 - (i % 4), src([607909, 447930, 757506, 516643, 589613][i % 5], [8.7, .03, 5.34, .68, 0][i % 5], .7, .65 + .05 * (i % 6), fo=.3)) for i in range(13)]
    return sala(mix(2.8, *p, (.2, 0, src(339050, .8, 1.3, .6, fo=.7)), (.3, 0, src(207142, 2.65, 2.4, .7, fo=1.2)), (.3, -9, boom(.8, 120, 48, 9, 5))), 1.4, .18)


@som('clivar_joga', -12)
def _():
    return sala(mix(1.6, (0, 1, src('joga1', .5, .7, .8)), (0, 1, src('bate5', 0, 1, .75)), (0, 0, boom(.7, 140, 44, 11, 5, 3)), (.03, 0, src('soco_lento3', .5, 1.6, .9, fo=1)), (.05, -3, src('manto', 0, .8, .8))), 1.3, .18)


@som('clivar_parede', -10.5)
def _():
    # o meio da parede sai junto
    m = mix(2.6, (0, 1, src('casa1', 0, 2, .8, fo=1.1)), (0, 1, src('terra2', .9, 2.4, .9, fo=1.3)), (0, 1, src(703247, .05, 2.6, .8, fo=1.4)), (0, 1, boom(1, 130, 40, 10, 4, 3)), *pedras(1.8, 10, -8, .2))
    return sala(reforca(m, 2, bate=[0]), 1.5, .18)


@som('clivar_erra', -16.5)
def _():
    # freia
    return sala(mix(1.0, (0, 0, src(398405, .6, 1, .9, fo=.5)), (0, 0, src('passo', 0, .7, .9)), (.05, -4, src(488660, 1.3, .9, 1.1, fo=.5))), 1, .15)


# ==================================================================================================== B, Cravada

@som('cravada_corre', -13)
def _():
    return sala(mix(1.6, (0, 1, src('launch', .2, 1.6, .9, fo=.9)), (0, 1, src('chute_l', .3, .9, .8)), (0, 0, boom(.7, 120, 44, 11, 5)), (.02, 0, src(400858, 4.6, 1.3, .95, fo=.7)), (.2, -5, leva(361487, 14, 1.2, 1, [(0, .4), (.5, 1), (1.2, 0)]))), 1.1, .16)


@som('cravada_soco', -10.5)
def _():
    # o gancho: os dois sobem, .8 s de ar ate ele pegar o pulso
    m = mix(2.0, (0, 1, src('socao', 0, 1.3, .75)), (0, 1, src('soco1', .28, .7, .75)), (0, 0, src(652660, .1, .8, .7)), (0, 2, grave(1.4, 43, 3, 3.2, .06)), (.03, -1, src(711657, 0, 1.6, .8, fo=.9)), (.1, -4, leva(361487, 8, 1.3, .9, [(0, .3), (.6, 1), (1.3, 0)])), (.05, -2, src('joga2', .2, 1.6, .9, fo=.9)))
    return sala(reforca(m, 2.5, bate=[0]), 1.5, .19)


@som('cravada_pega', -11.5)
def _():
    # a mao fecha no pulso e da o tranco (0); ele gira com o cara esticado, uma volta que acelera (.1 a .45); por cima do ombro (.45 a .55)
    # e solta em .65. O ar e do corpo inteiro passando, cada passada mais perto da outra.
    volta = [(.1, -5, src('joga2', .2, .5, .7, fi=.04, fo=.25)), (.26, -3, src('soco_ar2', 0, .5, .62, fo=.2)), (.38, -1, src('joga1', .45, .5, .75, fo=.2)), (.47, 1, src('launch', .2, .7, .85, fo=.35))]
    return sala(mix(1.2, (0, 2, src('soco_m', 0, .7, .75)), (0, 1, src('aperta', 2.3, .6, .95, fo=.3)), (0, 0, boom(.4, 150, 52, 14, 8)), (.02, -4, src(574752, 4.6, .4, .95, fo=.2)), (.08, -2, src('manto', 0, .8, .9)), (.36, -2, src('manto', 0, .8, 1.15)), *volta), 1, .16)


@som('cravada_desce', -12)
def _():
    # solta com o corpo todo: .3 s ate o chao
    return sala(mix(.45, (0, 2, src('joga1', .45, .6, .85)), (0, 1, src('soco_ar2', 0, .6, .7)), (0, -1, boom(.3, 130, 55, 16, 7)), (0, 0, leva(506313, .6, .38, 1.15, [(0, .5), (.29, 1), (.38, .2)], hi=3000))), 1, .16)


@som('cravada_crava', -9.5)
def _():
    m = mix(2.6, (0, 1, src(512243, .36, 2.6, .8, fo=1.4)), (0, 1, src('soco3', 0, 1, .6)), (0, 1, src('cai', 0, 1, .7)), (0, 3, grave(2, 40, 3.2, 3.5, .06)), (.02, 0, src('terra1', 1.7, 2.2, .85, fo=1.2)), (0, 0, src(574752, 4.6, .9, .7, fo=.4)), *pedras(1.7, 9, -9, .15))
    return sala(reforca(m, 3.5, bate=[0]), 1.6, .19)


@som('cravada_pisa', -9.5)
def _():
    # o pe na cara: sola seca, osso, a nuca racha a pedra, e a primeira teia risca o chao
    m = mix(2.3, (0, 2, src('chute', .44, .8, .7)), (0, 2, src('soco3', 0, .8, .8, fo=.4)), (0, 2, src(124971, 2.36, .9, .75, fo=.4)), (.03, -2, src(574752, 4.6, .7, .8, fo=.3)), (0, 2, grave(1.6, 42, 3, 3.2, .06)), (.03, 1, src('terra1', 1.7, 1.4, 1, fo=.9)), (.05, 0, lamina(2, .75)), (.05, 0, src('racha', .02, 2.2, .95, fo=1.2)), (.05, -5, fio(1, .8)))
    return sala(reforca(m, 2.5, bate=[0]), 1.5, .18)


def teia(k):
    # cada volta mais larga, e ele esfrega o pe na cara: sola arrastando na pedra e osso rangendo
    esfrega = [(0, [0, 1][k], src(398405, [.6, .3][k], .7, [.7, .62][k], fi=.02, fo=.4)), (.05, [-3, -1][k], src('aperta', 2.3, .8, [.75, .65][k], fo=.4)), (0, -2, src(124971, 2.36, .6, [1, .85][k], fo=.3))]
    c = [(.035 * i, -1 - i % 2, lamina(i + k, [.85, .7][k] + .05 * i, .3)) for i in range(4 + k)]
    return sala(mix(1.5, *c, *esfrega, (0, 0, src(645349, [.5, .14][k], .8, [.85, .75][k], fo=.4)), (0, 0, src(222521, [.3, 2.4][k], 1.5, .9, fo=.8)), (0, 0, boom(.7, 130, [46, 42][k], 11, 5)), (.02, -5, fio([2, 0][k], .8))), 1.3, .17)


for _k in range(2):
    som(f'cravada_teia_{_k + 1}', [-13, -12][_k])(lambda k=_k: teia(k))


@som('cravada_corta', -10)
def _():
    # pisa de novo e quatro cortes enormes saem junto; .35 s e o chao estoura
    d = .4
    c = [(.03 * i, 0, lamina(i, .6 + .05 * i, .2)) for i in range(4)]
    return sala(mix(d, (0, 3, src('chute', .44, .4, .62, fo=.15)), (0, 2, src('soco3', 0, .4, .7, fo=.15)), (0, 0, src(124971, 2.36, .4, .65, fo=.15)), *c, (0, 1, src('espadao', .06, .8, .7)), (0, 2, boom(.4, 150, 46, 13, 6, 3)), (.05, 0, leva(222521, .6, d, .8, [(0, .5), (.35, 1)]))), 1.3, .19)


@som('cravada_explode', -8.5)
def _():
    # o chao sobe pela teia inteira
    m = mix(4.0, (0, 2, src('exp2', 0, 2.6, .7, fo=1.6)), (0, 1, src(845932, .1, 4, .85, fo=2.2)), (0, 4, grave(3.2, 36, 3.3, 3.7, .05)), (.04, 1, src('casa2', 0, 1.6, .65, fo=.9)), (.1, 0, src('predio2', .1, 4, .9, fo=2)), (.02, 0, lamina(4, .6, .4)), *pedras(2.8, 16, -8, .25))
    return sala(reforca(m, 4.5, bate=[0]), 1.9, .2)


# ==================================================================================================== C, Fuga

@som('fuga_abre', -13.5)
def _():
    # "Abra." a chama pega na palma
    return sala(mix(2.2, (0, 1, src(534702, 0, 2, .85, fo=1.2)), (0, 0, src(717371, 1.1, .6, .6, fo=.3)), (0, 0, boom(1, 110, 38, 9, 3.6)), (.05, -2, src(131348, .02, 2.4, .7, fo=1.5)), (.02, 0, src(539972, 0, .7, .8))), 1.7, .22)


@som('fuga_carga', -13)
def _():
    # 0 a 15.4 s: 1.2 as fitas saem dele, 3.4 juntam, 4.4 a bola engole tudo, 5.4 a 8.4 vira flecha e o arco e puxado, 8.4 em diante
    # espera a segunda tecla. Some aos poucos quando ele solta.
    d = 15.6
    e = [(0, .12), (1.2, .3), (3.4, .6), (4.4, 1), (5.2, .55), (8.4, .75), (11.4, .9), (d, 1)]
    c = [(0, -1, leva(386560, 2, d, 1, e)), (0, -3, leva(679405, 4, d, 1, [(0, .5), (4, 1), (d, .8)])), (0, -4, ronco(d, [(0, 36), (4.4, 52), (6, 42), (11.4, 50), (d, 58)], e, [(0, 4), (4.4, 12), (6, 6), (11.4, 11), (d, 16)])),
         (1.2, 1, src(260554, .06, 2.4, .85, fo=1.4)), (1.2, -2, src('fogo1', 0, 1, .7)), (2.3, -3, src(260555, .1, 2.2, 1.05, fo=1.2)), (3.4, 0, src(260555, .1, 2.6, .8, fo=1.4)),
         (3.5, 0, leva('sopro_dragao', .2, 1.2, .8, [(0, .2), (.9, 1), (1.2, 0)])), (4.4, 2, src('fogo3', .7, 2.6, .8, fo=1.5)), (4.4, 1, boom(1.4, 120, 38, 8, 2.8, 3)), (4.45, 0, src(490166, .95, 2.2, .75, fo=1.2)),
         (7.9, 0, src('transfogo', 0, 1.6, .9, fo=.9)), (8.4, 0, src(717371, 2.24, .6, .55, fo=.3)), (8.4, -1, src(421829, 0, 4, .7, fo=2)),
         (8.4, -4, leva(494827, 0, 5.9, 1, [(0, 0), (1.5, .6), (5, 1), (5.9, 0)], hi=2500)), (8.4, -6, coro(7.2, (65.4, 98, 103.8), [(0, 0), (3, .8), (7.2, 1)])),
         *[(8.6 + t, 0, coracao(.72, .7)) for t in (0, 1.1, 2.1, 3, 3.8, 4.5, 5.1, 5.6, 6.1, 6.5)]]
    # a madeira e a corda sendo puxadas, .5 em .5 s, cada vez mais apertado
    c += [(5.5 + i * .48, -2 + .4 * i, src(676001, [.84, 1.78, 5.44, 6.54, 8.64, 11.04][i], .8, .7 - .02 * i, fo=.4)) for i in range(6)]
    c += [(9.6, -5, src(676001, 13.64, .9, .6, fo=.5)), (11.8, -5, src(676001, 18.36, .9, .55, fo=.5)), (13.6, -4, src(676001, 18.62, .9, .5, fo=.5))]
    return sala(mix(d, *c), 1.5, .16)


@som('fuga_solta', -9.5)
def _():
    # a corda estala e a flecha vai, 2.6 s de fogo rasgando ate 96 blocos
    m = mix(3.4, (0, 2, src(384917, .3, 1.2, .8, fo=.7)), (0, 1, src('chicotada5', 0, 1, .7, fo=.5)), (0, 1, src(521377, 0, 1.4, .8, fo=.8)), (0, 3, grave(1.8, 42, 3, 3.3, .06)), (.02, 1, src(522705, 1.2, 4, 1, fo=2.4)), (.02, 0, src(698696, 3.3, 3.4, 1, fo=2.4)), (0, 0, src(539972, 0, .7, .65)))
    return sala(reforca(m, 3, bate=[0]), 1.7, .2)


@som('fuga_explode', -7.8)
def _():
    # o domo de 26 blocos abre; o ar volta e o fogo sobe
    m = mix(7.0, (0, 2, src('grande1', 0, 7, .75, fo=4)), (0, 1, src(251759, .06, 2.8, .65, fo=1.8)), (0, 5, grave(5, 32, 3.5, 3.9, .04)), (.02, 1, src(186932, 1.28, 2.9, .7, fo=1.8)), (.15, 0, src('exp4', 0, 4, .7, fo=2.4)), (.35, 1, src(476225, .06, 7, .9, fo=4)), (.5, 0, src(273718, 14.1, 5, .85, fi=.2, fo=3)),
            (.6, -2, src(710561, 7.6, 6, .9, fi=.3, fo=3.4)), *pedras(4, 18, -10, .5), (0, -7, coro(5, (49, 65.4, 98, 103.8), [(0, 1), (5, 0)])))
    return sala(reforca(m, 5, bate=[0, .15]), 2.6, .24)


@som('fuga_tornado', -13)
def _():
    # 3.4 a 15 s: o tornado de fogo gira na cratera e morre
    d = 11.8
    e = [(0, 0), (1.6, 1), (7.5, .85), (d, 0)]
    gira = g.curve(d, [(x * .425, .55 if x % 2 else 1) for x in range(29)])
    a = leva(232185, 8.2, d, .8, e)
    a = a * gira[:len(a)]
    b = leva(273718, 20, d, .9, e)
    return sala(mix(d, (0, 0, a), (0, 0, b), (0, 0, leva(361487, 2, d, .75, e)), (0, -2, leva(474849, 1, d, .9, e)), (0, 0, ronco(d, [(0, 34), (2, 44), (d, 32)], e, 2.35)), (0, -5, leva(679405, 20, d, 1.1, e))), 2, .2)


# ====================================================================================================

if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = SONS, EMENDA
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/sukuna')
    os.makedirs(j.PASTA, exist_ok=True)
    with Pool() as p:
        for r in p.imap(j.salva, sys.argv[1:] or list(SONS)):
            print(r, flush=True)
