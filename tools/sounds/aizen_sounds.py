#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Aizen (sounds/aizen/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do Stark) + graves sintetizados. As
ferramentas sao as de gilgamesh_sounds.py (src, mix, sala, master...) e jinwoo_sounds.py (grave, reforca, leva, pedras).

Uso: python3 tools/sounds/aizen_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em aizen_fontes.md.

A voz dele e solene e fria: sino de templo e coro grave no kido, pedra e ferro de caixao na Black Box, espelho e porcelana no Kyoka e no
Hogyoku, metal fino na espada. Quanto mais calmo ele esta, mais seco o golpe. Cada estouro tem uma explosao diferente. Nada de chiado
sintetico que sobe. Grave reforcado na caixa quebrando, na eclosao, no corte, no Reiatsu cheio, no Fragor e no Hado 99.
Os tempos sao os do codigo (ticks / 20). Todo som some aos poucos, menos os de EMENDA, seguidos na hora por outro.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from gilgamesh_sounds import boom, coro, mix, ronco, sala, src
from jinwoo_sounds import grave, leva, pedras, reforca

SONS = {}
EMENDA = {'box_sobe', 'raiko_carga', 'hogyoku_casulo', 'reiatsu_desce', 'fragor_forma', 'hado_voo'}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


def templo(d, env, sp=.5):
    """O sino de templo (bonsho) bem grave: abre todo kido dele."""
    return leva(397352, .3, d, sp, env, fi=.003, fo=.4 * d)


# ==================================================================================================== Z, Black Box (Kurohitsugi)

@som('box_sobe', -12.5)
def _():
    # as paredes sobem em .7 s e a caixa cresce ate 3 s; quem solta corta aqui
    d = 3.6
    e = [(0, .7), (.7, .75), (3, 1), (d, .95)]
    return sala(mix(d, (0, 0, templo(3.4, [(0, 1), (3.4, 0)], .55)), (0, 0, leva(844329, 5, d, .7, e, lo=50)), (0, -1, src(457529, 4.6, 1.6, .8, fo=.6)), (0, 1, boom(.8, 110, 40, 9, 4)), (0, -1, ronco(d, [(0, 36), (3, 54), (d, 54)], e, [(0, 4), (d, 11)])),
                    (.65, -1, src(558254, .3, .8, .7)), (0, -5, leva(568574, 2, d, .55, e)), (.2, -6, coro(3.4, (65.4, 98, 130.8), [(0, 0), (2.8, 1), (3.4, .9)]))), 1.8, .22)


@som('box_fecha', -10.5)
def _():
    # .3 s a tampa desce, ai tranca
    return sala(mix(1.8, (0, -2, leva(844329, 6, .34, .9, [(0, .4), (.34, 1)])), (.28, 2, src(522099, 0, 1.3, .7)), (.28, 1, src(739197, .41, 1.6, .7, fo=.8)), (.28, -1, boom(1, 150, 42, 11, 3.6, 3)), (.285, -1, src(244983, 0, 1, .5)), (.3, -5, src(457529, 5.2, 1.4, .7, fo=.7))), 1.8, .24)


def lanca(k):
    # uma lanca por estocada, atravessando a parede e chegando abafada la dentro
    v = [1, .93, 1.07, .97][k]
    p = [lambda: src(474575, .02, .9, .8), lambda: src(395373, .2, .8, .75), lambda: src('faca', .04, .8, .7), lambda: src(536736, .06, .45, .7)][k]()
    return sala(mix(.7, (0, 0, p), (0, 1, src(['bate1', 'bate3', 'soco1', 'bate2'][k], [.05, .25, .26, .1][k], .6, .8 * v, fo=.3)), (0, 0, src(['choque1', 'choque2', 'choque1', 'choque2'][k], .06, .6, .55 * v, lo=200)), (.01, -3, src(321477, 0, .7, .8 * v)), (0, 0, boom(.4, 170, 56, 15, 8))), .9, .17)


for _k in range(4):
    som(f'box_lanca_{_k + 1}', -13)(lambda k=_k: lanca(k))


@som('box_quebra', -9)
def _():
    m = mix(3.4, (0, 2, src(703247, 0, 3.6, .8, fo=1.7)), (0, 1, src(721600, 2.0, 3.4, .85, fo=1.6)), (0, 3, grave(2.6, 37, 3.2, 3.5, .06)), (0, 1, src('exp4', .2, 3.2, 1.05, fo=1.6)), (0, -1, src(336425, 0, 2.8, .6, fo=1.4)), (0, -2, src(332059, .6, 1.2, .6)), (.03, -4, templo(2.8, [(0, 1), (2.8, 0)], .45)), *pedras(2, 12, -9, .25))
    return sala(reforca(m, 4.5, bate=[0]), 2.0, .22)


@som('box_some', -16)
def _():
    # interrompido: as paredes se desfazem
    return sala(mix(1.4, (0, 0, leva(844329, 8, 1.2, .8, [(0, 1), (1.2, 0)])), (0, -2, src(713696, .4, 1.6, 1, fo=1)), (.05, -4, src(568574, 3, 1.4, .7, fo=.9))), 1.6, .26)


# ==================================================================================================== X, Kyoka Suigetsu

@som('kyoka_racha', -15)
def _():
    # .2 s antes de a ilusao cair: o espelho trinca (o usar e mudo, para nao entregar)
    return sala(mix(.5, (0, 0, src(621138, 0, .4, 1)), (.05, 0, src(624163, .03, .6, 1.1)), (.1, -2, src(342546, 4.05, .5, 1.1)), (0, -5, src(361704, .54, .6, 1.3))), 1.2, .22)


@som('kyoka_quebra', -11.5)
def _():
    # o mundo inteiro era vidro
    return sala(mix(2.8, (0, 1, src(336425, 0, 3.4, .85, fo=1.8)), (0, 0, src(244238, .28, 1.3, .75)), (0, 0, src('vidro', 0, 1.3, .8)), (0, 1, boom(1.1, 130, 40, 10, 3.6)), (0, -1, src(332059, .6, 1.3, .7)), (.04, -3, src(361704, .54, 3.4, .6, fo=2)), (.1, -8, coro(2.2, (146.8, 220, 311.1), [(0, 1), (2.2, 0)]))), 2.4, .29)


@som('kyoka_surge', -15.5)
def _():
    # e ele estava aqui o tempo todo
    return sala(mix(1.4, (0, 0, src('manto', 0, .9, .85)), (0, 0, src(616335, 0, 2, .9, fo=1.2)), (.02, -4, src(217529, 29, 1.6, 1, fi=.05, fo=.9)), (0, -4, src(396293, 5, 1.2, 1.1, fi=.05, fo=.7))), 2, .28)


# ==================================================================================================== C, Raikoho

@som('raiko_carga', -13.5)
def _():
    # .7 s
    d = .72
    e = [(0, .3), (d, 1)]
    return sala(mix(d, (0, 0, leva(415962, 6.9, d, 1.1, e, lo=120)), (0, 0, leva(871766, 7.9, d, .85, e, hi=8000)), (0, 0, src('raio1', .04, .8, .8)), (0, -1, ronco(d, [(0, 50), (d, 88)], e, 18)), (0, -4, templo(.7, [(0, 1), (.7, .4)], .8))), 1.1, .17)


@som('raiko_dispara', -10)
def _():
    # o raio sai da mao
    m = mix(2.6, (0, 1, src('raio4', 0, 3, 1.1, fo=1.4)), (0, 1, src('raio2', .04, 1.5, .8)), (0, 0, src('canhao2', 0, 2.2, .95, fo=1)), (0, 1, boom(1.1, 180, 40, 12, 3.6, 3)), (0, -1, src('choque1', .03, 1.2, .6)), (.03, -3, src(415962, 7.2, 2.2, .7, fo=1.2)))
    return sala(reforca(m, 2.5, bate=[0]), 1.7, .2)


@som('raiko_impacto', -9.5)
def _():
    m = mix(3.4, (0, 2, src('exp3', 0, 4.2, .85, fo=2)), (0, 2, grave(2.4, 40, 3.2, 3.4, .06)), (0, 0, src(785927, 0, 3.2, 1, fo=1.5)), (0, -2, src('raio1', .04, 1.2, .55)), (.02, -2, src('racha', .02, 3.6, .8, fo=1.6)), *pedras(1.8, 10, -9, .3))
    return sala(reforca(m, 3.5, bate=[0]), 1.9, .22)


# ==================================================================================================== V, Hogyoku

@som('hogyoku_desperta', -13)
def _():
    # a pedra acende no peito; .7 s depois vem o casulo
    return sala(mix(2.0, (0, 0, src(421829, 0, 3, .75, fo=1.8)), (0, 1, boom(.9, 90, 38, 8, 3.6)), (.05, 1, src(595050, 0, .9, .9)), (0, -3, src(361704, .54, 2.4, .7, fo=1.4)), (.1, -5, coro(1.8, (110, 164.8, 220, 277.2), [(0, 0), (.6, 1), (1.8, 0)]))), 2.4, .3)


@som('hogyoku_casulo', -12.5)
def _():
    # 2 s: a casca branca o cobre, o coracao acelera, a casca trinca
    d = 2.1
    e = [(0, .4), (1.2, .7), (d, 1)]
    return sala(mix(d, (0, 0, leva('aperta', .3, d, .75, e)), (.05, -1, src(452645, 5.2, 1.0, .9, fo=.5)), (0, -1, ronco(d, [(0, 40), (d, 64)], e, [(0, 4), (d, 13)])), (0, 2, src(588575, 0, .55, .85)), (.6, 2, src(588575, 0, .5, .9)), (1.1, 2, src(588575, 0, .42, .98)), (1.5, 2, src(588575, 0, .32, 1.06)), (1.8, 2, src(588575, 0, .28, 1.12)),
                    (1.05, -2, src(342546, 3.9, .6, .9)), (1.45, -1, src(624163, .02, .6, .8)), (1.75, 0, src(329744, 6.4, .4, .9)), (0, -5, leva(217529, 27, d, 1, e)), (0, -8, coro(d, (110, 164.8, 233.1), [(0, .2), (d, 1)]))), 1.8, .22)


@som('hogyoku_eclode', -9)
def _():
    # a casca explode e as asas abrem
    m = mix(4.4, (0, 1, src(377484, 3.2, 3.4, .75, fo=1.6)), (0, 1, src(336425, 0, 3, .7, fo=1.6)), (0, 3, grave(3, 36, 3.2, 3.6, .06)), (0, 1, src('exp1', 0, 3.4, .75, fo=1.7)), (0, 0, src('launch', .3, 3, .8, fo=1.5)), (.12, 1, src('asa', .3, 1, .6)), (.55, -1, src('asa', .3, 1, .7)), (0, -1, src(18654, 0, 5, .5, fo=2.6)),
            (.05, -4, coro(4, (110, 164.8, 220, 277.2, 329.6), [(0, .8), (.4, 1), (4, 0)])))
    return sala(reforca(m, 4.5, bate=[0], cai=8, tau=1), 2.8, .27)


@som('hogyoku_fim', -14)
def _():
    return sala(mix(2.4, (0, 0, src(421829, 0, 3.2, .6, fo=2)), (0, -1, src('lento_sai', .3, 1.6, .8, fo=.6)), (0, -2, src(624163, .03, .6, .7)), (.1, 0, src(595050, 0, 1, .8)), (0, -6, coro(2, (110, 164.8, 220), [(0, 1), (2, 0)]))), 2.4, .3)


# ==================================================================================================== B, Um Dedo e Danku

@som('dedo_ergue', -16)
def _():
    return sala(mix(1.0, (0, 0, src('manto', 0, .8, 1.05)), (0, 0, src(616335, 0, 1.6, 1.3, fo=.9)), (0, -5, src(396293, 5, .9, 1.3, fi=.03, fo=.5))), 1.8, .27)


@som('dedo_para', -9.5)
def _():
    # o golpe inteiro morre na ponta do dedo: um estrondo e, na hora, silencio de templo
    m = mix(2.4, (0, 2, src('robo_c', .2, .9, .8)), (0, 1, src('socao', 0, 1.2, .7)), (0, 2, grave(1.6, 42, 3, 3.2, .06)), (0, 1, src(332058, .62, .3, .7)), (0, 0, src('final', 0, 1.2, .8)), (0, -1, src(131348, .02, 3.2, .7, fo=2)), (.02, -2, src(222521, .75, 1.8, .9, fo=1)), (.02, -2, src(512243, .38, 1.4, .8, fo=.8)))
    return sala(reforca(m, 3.5, bate=[0]), 2.0, .24)


@som('dedo_embainha', -14)
def _():
    # .1 s antes do corte aparecer: a espada voltando para a bainha
    return sala(mix(.7, (0, 0, src('embainha', .3, .7, 1.2)), (.09, 1, src(439540, .12, .35, 1.1)), (.09, -4, src(18654, 0, .8, 1.5, fo=.6))), 1.8, .26)


@som('dedo_corte', -8.8)
def _():
    # e so agora o corte: o chao abre 35 blocos
    m = mix(4.0, (0, 1, src('espadao', .7, 1, .65)), (0, 1, src('espada5', .6, 2, .6, fo=1)), (0, 1, src(574821, .04, 1, .6)), (0, 6, grave(2.8, 38, 3.3, 3.8, .06)), (0, 1, src('racha', 0, 5, .75, fo=2.2)), (0, 0, src(845932, .1, 5, .9, fo=2.4)), (0, 0, src('canhao1', 0, 2.6, .75, fo=1.2)), (0, -3, src(18654, 0, 3, .8, fo=2)), *pedras(2.6, 14, -9, .3))
    return sala(reforca(m, 4.5, bate=[0]), 2.2, .23)


@som('danku_ergue', -11.5)
def _():
    # a parede de vidro sobe e o ataque bate nela no mesmo instante
    return sala(mix(2.0, (0, 1, src(739197, .41, 1.4, .9, fo=.7)), (0, 1, src(422623, .95, 1.6, .7, fo=.8)), (0, 1, boom(.9, 150, 44, 11, 4, 3)), (0, 0, src('reflexo', .1, .9, .6)), (0, 0, src(131348, .02, 2.6, .9, fo=1.7)), (.02, -2, src(361704, .54, 2.2, .7, fo=1.4)), (0, -1, src('bate7', 0, .9, .8))), 2, .26)


@som('danku_quebra', -12)
def _():
    return sala(mix(2.0, (0, 1, src(221528, .32, 1.4, .7)), (0, 0, src('vidro', 0, 1.3, .65)), (0, 0, src(244238, .2, 1.3, .65)), (0, 0, boom(.7, 130, 46, 12, 5)), (.04, -2, src(329744, 6.5, 1.8, .8, fo=1))), 1.9, .25)


# ==================================================================================================== Shift X, Sokatsui

@som('sokatsui_lanca', -11.5)
def _():
    # .55 s de fogo azul saindo da palma
    e = [(0, 1), (.55, .9), (1.6, 0)]
    return sala(mix(1.6, (0, 1, src(739487, .03, 1.2, .8)), (0, 1, leva(490166, 1, 1.6, .8, e, lo=70)), (0, 0, src(323496, .2, 2.2, .95, fo=1.1)), (0, 1, boom(.8, 160, 44, 12, 4.5, 3)), (0, -1, src('fogo1', .02, .95, .75)), (0, -3, leva(563138, .1, 1.4, .8, e)), (0, -4, templo(1.4, [(0, 1), (1.4, 0)], .7))), 1.4, .19)


def soka(k):
    return sala(mix(1.8, (0, 1, src(['exp2', 'grande2'][k], [0, 2.55][k], 2.2, [.9, 1.15][k], fo=1.1)), (0, 0, src('fogo3', .5, 2, .9, fo=1.1)), (0, 1, boom(.8, 160, 42, 12, 4, 3)), (.02, -2, src([554148, 711657][k], 0, 1.6, .85, fo=.8))), 1.4, .19)


for _k in range(2):
    som(f'sokatsui_estoura_{_k + 1}', -11)(lambda k=_k: soka(k))


# ==================================================================================================== Shift B, Reiatsu

@som('reiatsu_desce', -12)
def _():
    # ate 3 s: o ar pesa cada vez mais; o ar inteiro empurra para baixo
    d = 3.1
    e = [(0, .45), (.15, .6), (1.4, .75), (2.5, 1), (d, .95)]
    return sala(mix(d, (0, 1, boom(1, 110, 36, 9, 3.4)), (0, 0, src('grav1', .03, 1.7, .8)), (0, 0, leva(141139, 18, d, .9, e)), (0, 0, ronco(d, [(0, 34), (2.5, 50), (d, 50)], e, [(0, 5), (d, 15)])), (0, -2, leva('tremor', 5, d, .9, e)), (0, -3, leva(238289, .3, 2.6, .7, [(0, 0), (.8, .7), (2.6, 1)])),
                    (0, -6, coro(d, (55, 82.4, 110, 116.5), [(0, .3), (2.5, 1), (d, .9)])), (0, 1, src(588575, 0, .55, .7)), (.95, 1, src(588575, 0, .55, .7)), (1.75, 2, src(588575, 0, .5, .75)), (2.45, 2, src(588575, 0, .5, .8))), 1.8, .2)


def afunda(k):
    # o chao cede debaixo da pressao
    return sala(mix(1.6, (0, 1, src([522099, 'terra1'][k], [0, 1.7][k], 1.6, .75, fo=.7)), (0, -3, boom(1, [130, 115][k], [46, 40][k], 9, 3.4, 3)), (0, 0, src([157804, 222521][k], [.1, .7][k], 2, .9, lo=60, fo=1)), (0, -1, src([711657, 554148][k], 0, 1.4, .7)), (.03, 0, src(488660, [1.3, 3][k], 1.6, .8, fo=.8))), 1.3, .18)


for _k in range(2):
    som(f'reiatsu_afunda_{_k + 1}', [-12.5, -11][_k])(lambda k=_k: afunda(k))


@som('reiatsu_solta', -11)
def _():
    # o toque: uma onda curta
    return sala(mix(2.0, (0, 1, src('spellpush', .54, 2.2, .85, fo=1.2)), (0, 2, boom(1.2, 140, 38, 10, 3.2, 3)), (0, 0, src('canhao2', .3, 2, 1.1, fo=1)), (0, -1, src(461697, .2, 1.8, .9, fo=.9)), (0, -4, templo(1.8, [(0, 1), (1.8, 0)], .6))), 1.7, .22)


@som('reiatsu_solta_forte', -8.8)
def _():
    m = mix(4.4, (0, 1, src(132929, 0, 5, .7, fo=2.4)), (0, 4, grave(3.4, 33, 3.3, 3.8, .06)), (0, 1, src('explosao', 1.21, 3.6, .8, fo=1.8)), (0, 1, src('transfogo', 0, 3.4, .75, fo=1.7)), (0, -1, src('final', 0, 1.2, .6)), (.05, -2, src('penhasco', 1.2, 4.6, .85, fi=.05, fo=2.2)), (0, -3, templo(3.6, [(0, 1), (3.6, 0)], .42)), *pedras(2.8, 14, -9, .3))
    return sala(reforca(m, 5, bate=[0], cai=8, tau=1), 2.3, .23)


# ==================================================================================================== V na forma, Fragor

@som('fragor_forma', -13)
def _():
    # .95 s: a estrela dourada se junta na mao
    d = .97
    e = [(0, .3), (d, 1)]
    return sala(mix(d, (0, 0, src('esfera', .3, 1.1, 1.1, fo=.1)), (0, 0, leva('feixe3', .15, d, 1.05, e)), (0, -1, ronco(d, [(0, 48), (d, 92)], e, 15)), (0, -2, leva(449950, 48.5, d, 1, e)), (0, -2, src(361704, .54, 1.2, .9)), (0, -3, leva('fogo3', .3, d, 1, e))), 1.4, .2)


@som('fragor_voa', -13)
def _():
    # .8 s no ar
    return sala(mix(1.3, (0, 1, src('foguete', 0, 2, 1.1, fo=1)), (0, 0, src(522705, 1.2, 1.6, .95, fi=.02, fo=.9)), (0, 1, boom(.6, 160, 50, 13, 5)), (0, -2, src(361704, .54, 1.4, 1, fo=.9))), 1.3, .19)


@som('fragor_explode', -8.7)
def _():
    m = mix(5.6, (0, 1, src('grande2', 2.4, 2.6, .7, fo=1.6)), (0, 1, src(814054, 0, 6, .8, fo=2.8)), (0, 4, grave(4, 32, 3.4, 3.9, .06)), (0, 0, src('exp4', 0, 4, .7, fo=2)), (0, 0, src(369516, .4, 5, .7, fo=2.4)), (0, -1, src('final', 0, 1.2, .6)), (.1, -3, src('sopro_dragao', .8, 2.7, .6, fo=1.5)), (.2, -3, src('predio2', 1.2, 5, .8, fi=.1, fo=2.4)),
            (0, -5, src(18654, 0, 5, .55, fo=2.8)), *pedras(3.2, 16, -9, .5, 1.2, .8))
    return sala(reforca(m, 5.5, bate=[0], cai=9, tau=1.4), 2.7, .25)


# ==================================================================================================== Shift V na forma, Hado 99

@som('hado_canto', -11.5)
def _():
    # 2 s de encantamento: tres batidas de sino, o chao rachando em ouro, algo enorme acordando embaixo
    e = [(0, .3), (1.9, 1), (3, 0)]
    return sala(mix(3.0, (0, 1, templo(2.8, [(0, 1), (2.8, 0)], .5)), (.7, 0, templo(2.2, [(0, 1), (2.2, 0)], .56)), (1.4, 1, templo(1.6, [(0, 1), (1.6, 0)], .63)), (0, 1, boom(1.2, 100, 34, 8, 3)), (0, 0, leva(222521, .2, 3, .8, e)), (.1, 0, leva(204912, .1, 2.6, .7, [(0, 0), (1, .7), (1.9, 1), (2.6, 0)])),
                    (0, -1, ronco(3, [(0, 32), (2, 56), (3, 40)], e, [(0, 4), (3, 14)])), (0, -3, coro(3, (55, 82.4, 110, 146.8), e)), (0, -8, leva(763799, 4, 3, .75, e))), 2.2, .26)


def dragao(k):
    # cinco dragoes de terra, um atras do outro, cada um com uma garganta
    a = [lambda: src(145729, .8, 3, .8, fo=1.6), lambda: src(410343, .9, 3, .75, fo=1.6), lambda: src('grito_dragao', .3, 2.6, .7, fo=1.4), lambda: src(354182, .1, 2.6, .75, fo=1.4), lambda: src(347410, .6, 3.4, .65, fo=1.8)][k]()
    b = [522099, 'casa1', 'parede', 703248, 'terra2'][k]
    return sala(mix(2.0, (0, 1, a), (0, 0, src(b, [0, 0, 0, 0, .5][k], 2, .85, fo=1)), (0, 1, boom(.9, 140, 40 - k, 10, 3.6, 3)), (.02, -3, src(323496, .4, 2, .8, fo=1.1))), 1.7, .22)


for _k in range(5):
    som(f'hado_dragao_{_k + 1}', -11.5)(lambda k=_k: dragao(k))


@som('hado_voo', -12)
def _():
    # 2.4 s: os cinco sobem, dao a volta e caem juntos; corta no impacto
    d = 2.45
    e = [(0, .35), (1.3, .6), (2.3, 1), (d, 1)]
    return sala(mix(d, (0, 0, leva('tremor', 4, d, .9, e)), (0, 0, leva(710561, 15.5, d, .9, e)), (0, 0, ronco(d, [(0, 40), (d, 66)], e, [(0, 6), (d, 17)])), (0, -1, leva(698696, 1.2, d, .9, e)), (1.0, 0, src(466830, 1.0, 1.6, .7, fo=.3)), (0, -4, coro(d, (55, 82.4, 116.5), e)), (.4, 0, src('asa', .2, 1.1, .6)), (1.2, 0, src('asa', .2, 1.1, .65)), (1.8, 0, src('asa', .2, .9, .75))), 1.6, .18)


@som('hado_impacto', -8.5)
def _():
    # o maior dele: os cinco batem juntos e o buraco de 32 blocos abre
    m = mix(7.0, (0, 1, src('grande1', 0, 7, .75, fo=3)), (0, 5, grave(4.6, 29, 3.6, 4.1, .04)), (0, 1, src(785927, 0, 3.6, .6, fo=1.8)), (0, 1, src('raio4', 0, 3, .6, fo=1.5)), (.08, 0, src(149966, 0, 5, .8, fo=2.6)), (.15, 0, src(276577, 2.8, 3, .6, fo=1.6)), (.3, 0, grave(3.4, 35, 2.8, 3.4, .06)), (.3, -1, src('exp3', 0, 4.6, .6, fo=2.4)),
            (.5, -3, src('predio1', 6, 5, .8, fi=.1, fo=2.6)), (1, -5, src('penhasco', 4, 6, .8, fi=.2, fo=3)), (0, -4, templo(5, [(0, 1), (5, 0)], .36)), (.05, -6, coro(4.4, (55, 82.4, 110, 130.8), [(0, 1), (4.4, 0)])), *pedras(4.4, 22, -9, .8, 1.3, .7))
    return sala(reforca(m, 6, bate=[0, .3], cai=14, tau=2), 3.0, .26)


# ====================================================================================================

if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = SONS, EMENDA
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/aizen')
    os.makedirs(j.PASTA, exist_ok=True)
    with Pool() as p:
        for r in p.imap(j.salva, sys.argv[1:] or list(SONS)):
            print(r, flush=True)
