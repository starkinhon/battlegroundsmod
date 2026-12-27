#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons da Makima (sounds/makima/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do Stark) + graves sintetizados. As
ferramentas sao as de gilgamesh_sounds.py (src, mix, sala, master...) e jinwoo_sounds.py (grave, reforca, leva, pedras).

Uso: python3 tools/sounds/makima_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em makima_fontes.md.

A voz dela e calma e errada: corrente de ferro de verdade, coracao dos outros, cochicho e silencio; o que quebra e osso e carne. Ela nunca
faz barulho, quem faz e quem obedece. O Bang e um tiro de revolver de verdade saindo de um dedo. Cada esmagada tem uma batida diferente.
Nada de chiado sintetico que sobe. Grave reforcado no tiro que estoura, no Morram, nas almas chegando e na terceira esmagada do Ritual.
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
EMENDA = {'corrente_lanca', 'morram_puxa', 'almas_morram', 'chao_ergue'}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


def coracao(sp=.85, d=.6):
    return src(588575, 0, d, sp)


def elos(a, d, sp=1, **kw):
    """Corrente pesada de ferro arrastando e batendo (11 a 42 s da gravacao tem batidas fortes)."""
    return src(611673, a, d, sp, **kw)


def carne(k, sp=1):
    """O molhado: cada um de uma gravacao."""
    return [lambda: src(757506, 1.4, .9, .8 * sp, fo=.4), lambda: src(607909, .85, 1.1, .8 * sp, fo=.5), lambda: src(860907, 115.6, 1.0, .75 * sp, fo=.4), lambda: src(513316, 16.9, 1.1, .8 * sp, fo=.5), lambda: src(607909, 8.7, 1, .7 * sp, fo=.4)][k]()


def osso(k, sp=1):
    return [lambda: src(574752, 4.6, 1, .8 * sp, fo=.4), lambda: src(578874, .02, .65, .75 * sp), lambda: src(554597, 28.3, .7, .75 * sp, fo=.3), lambda: src(124971, 2.36, .9, .8 * sp, fo=.4)][k]()


# ==================================================================================================== Z, Bang

@som('bang_mira', -17)
def _():
    # ela ergue o dedo: um cochicho, um coracao que nao e o dela
    return sala(mix(1.1, (0, 0, coracao(.9)), (0, -2, src(405417, .15, .9, .85, fo=.4)), (0, -3, src(763799, 4, 1.1, .8, fi=.1, fo=.6)), (0, -3, ronco(1, 48, [(0, .3), (.55, 1), (1, 0)], 4))), 1.6, .24)


@som('bang_trava', -16.5)
def _():
    # um elo fecha em volta de mais um
    return sala(mix(.6, (0, 0, src(871034, .3, .3, 1.1)), (0, -1, src(167916, .08, .4, 1.2, fo=.2)), (.01, 0, coracao(1.15, .4))), 1, .18)


def tiro(k):
    a = [lambda: src(835200, .18, 1.6, .85, fo=.9), lambda: src(675641, 4.1, 2.2, .9, fo=1.2), lambda: src(835200, 6.78, 1.6, .8, fo=.9)][k]()
    b = [lambda: src(876002, .08, 3, .95, fo=1.6), lambda: src('shotgun', 0, 1.4, .9, fo=.8), lambda: src(876006, .06, 3, .95, fo=1.6)][k]()
    return sala(mix(2.0, (0, 1, a), (0, 0, b), (0, 2, boom(.9, 190, 44, 14, 4, 3)), (0, 0, src('bate3', .27, .6, .85)), (0, -4, src(881368, 0, .9, .8))), 1.6, .2)


for _k in range(3):
    som(f'bang_tiro_{_k + 1}', -11)(lambda k=_k: tiro(k))


def acerta(k):
    return sala(mix(1.0, (0, 1, src(511194, .04, .9, .9)), (0, 0, carne([1, 2][k])), (0, -1, osso([1, 2][k])), (0, 0, boom(.5, 150, 50, 14, 7))), .9, .15)


for _k in range(2):
    som(f'bang_acerta_{_k + 1}', -13.5)(lambda k=_k: acerta(k))


@som('bang_estoura', -9)
def _():
    # quem ja estava no fim estoura inteiro
    m = mix(2.8, (0, 1, src(513316, 16.9, 2, .7, fo=1)), (0, 1, src(453769, .15, 1.2, .65, fo=.5)), (0, 1, osso(0)), (.02, 0, osso(3, .9)), (0, 3, grave(2, 42, 3.2, 3.4, .06)), (0, 0, src('grande2', 2.5, 2, 1, fo=1.1)), (.05, 0, src(607909, 8.7, 2.4, .7, fo=1.3)), (.12, -3, src(207142, 2.7, 1.6, .8, fo=.8)))
    return sala(reforca(m, 3.5, bate=[0]), 1.5, .18)


# ==================================================================================================== X, Corrente

@som('corrente_lanca', -12.5)
def _():
    # .75 s da mao ate o peito
    d = .8
    return sala(mix(d, (0, 1, src('chicotada5', 0, 1.2, .8, fo=.4)), (0, 1, elos(9.35, d, 1.1, fo=.1)), (0, 0, src(167912, .5, .8, 1)), (.1, 0, leva(663920, 11.4, .7, 1.15, [(0, .5), (.7, 1)])), (0, -1, boom(.5, 140, 50, 12, 6))), 1.1, .17)


@som('corrente_prende', -11.5)
def _():
    # enrola no peito e trava
    return sala(mix(1.6, (0, 2, elos(35.85, 1.6, .85, fo=.8)), (0, 1, src(871034, .3, .3, .7)), (0, 1, src('bate7', 0, .9, .75)), (0, 1, boom(.8, 130, 42, 11, 4.4, 3)), (.08, 0, src(663920, 16.7, 1.4, .95, fo=.7)), (.02, -2, src(530486, .04, 1.2, .7, fo=.7))), 1.5, .21)


@som('corrente_aperta', -12)
def _():
    # os joelhos no chao, os elos rangendo
    return sala(mix(1.6, (0, 1, elos(41.35, 1.5, .8, fo=.7)), (0, 0, src(676988, 0, 1.1, .6)), (0, 1, src('chute_l', .3, .9, .9)), (0, 0, src('aperta', 2.2, 1.6, .75, fo=.8)), (0, 0, boom(.7, 110, 40, 10, 5))), 1.4, .19)


@som('corrente_suga', -14)
def _():
    # 4.3 s: os pulsos vermelhos sobem pela corrente ate a mao dela
    d = 4.4
    e = [(0, .5), (.4, 1), (3.6, .9), (d, .35)]
    b = [(.05 + .55 * i, 1 - .7 * (i % 2), coracao(.82 - .012 * i, .5)) for i in range(8)]
    return sala(mix(d, *b, (0, -1, leva(663920, 24, d, .8, e)), (0, -2, ronco(d, [(0, 46), (d, 36)], e, 3.6)), (0, -4, leva(763799, 3.4, d, .75, e)), *[(.12 + .55 * i, -5, src(167916, .5, .5, .9 + .03 * i)) for i in range(8)]), 1.8, .23)


@som('corrente_volta', -14.5)
def _():
    # recolhe: solta o alvo, erra ou bate na guarda
    return sala(mix(1.4, (0, 0, src(235960, .8, 1.6, 1.1, fo=.7)), (0, 0, src(167914, .02, 1.4, 1, fo=.6)), (0, -1, src(871034, 0, .6, .85))), 1.4, .2)


@som('corrente_rebate', -12.5)
def _():
    # a guarda segura: ferro no ferro
    return sala(mix(1.3, (0, 1, src('choque2', .08, .9, .75)), (0, 0, src(389680, 1.36, 1.6, .8, fo=.7)), (0, 0, src(871034, .3, .3, .8)), (0, 0, boom(.5, 170, 56, 14, 7))), 1.3, .19)


# ==================================================================================================== V sem almas: correntes do chao, Morram

@som('chao_ergue', -13)
def _():
    # .75 s: o chao treme e range antes de abrir
    d = .85
    e = [(0, .3), (d, 1)]
    return sala(mix(d, (0, 0, leva('tremor', 4, d, .9, e)), (0, 0, leva(222521, .3, d, .9, e)), (0, 0, leva(611673, 7.6, d, .7, e)), (0, 1, coracao(.75, .8)), (0, -2, leva(763799, 4, d, .8, e))), 1.3, .19)


@som('chao_rompe', -10.5)
def _():
    # 1.1 s: as correntes saltam do chao e sobem ate os corpos
    m = mix(2.0, (0, 1, src(703248, 0, 2, .8, fo=1)), (0, 1, src('terra1', 1.7, 1.8, .85, fo=.9)), (0, 2, elos(9.3, 1.9, .8, fo=.6)), (0, 1, grave(1.3, 42, 3, 3, .08)), (.2, 1, leva(663920, 32, 1.6, .85, [(0, .4), (.9, 1), (1.6, 0)])), (.45, 0, src('chicotada5', 0, 1.4, .7, fo=.7)), (.75, 0, src('chicote', .5, 1, .75)), *pedras(1.4, 9, -9, .2))
    return sala(reforca(m, 2.5, bate=[0]), 1.6, .19)


def prende(k):
    return sala(mix(1.3, (0, 1, elos([22.2, 25.35, 42.35][k], 1.3, [.85, .95, .8][k], fo=.6)), (0, 1, src(871034, .3, .3, .75 + .06 * k)), (0, 0, src(['bate1', 'bate2', 'bate4'][k], [.05, .1, .2][k], .8, .8)), (0, 0, boom(.5, 140, 46, 12, 6)), (.03, -2, src('aperta', 1.8 + k * .4, 1.1, .85, fo=.5))), 1.2, .18)


for _k in range(3):
    som(f'chao_prende_{_k + 1}', -13)(lambda k=_k: prende(k))


@som('morram_puxa', -13.5)
def _():
    # "Morram." e .45 s de corrente esticando
    d = .5
    e = [(0, .4), (d, 1)]
    return sala(mix(d, (0, 0, leva(676988, 0, d, .55, e)), (0, 1, leva(663920, 11, d, .8, e)), (0, 1, coracao(.7, .7)), (0, -1, ronco(d, [(0, 40), (d, 62)], e, 14)), (0, -4, coro(d, (87.3, 92.5, 130.8), e))), 1.3, .19)


@som('morram_esmaga', -9)
def _():
    # os corpos nao aguentam
    m = mix(3.0, (0, 1, src(860907, 115.6, 1.4, .65, fo=.8)), (0, 1, src(757506, .85, 1.8, .7, fo=.9)), (.03, 1, osso(0, .85)), (.07, 0, osso(2, .8)), (0, 1, elos(35.85, 2, .7, fo=1)), (0, 4, grave(2.4, 38, 3.2, 3.6, .06)), (0, 1, src('final', 0, 1.2, .6)), (.1, -1, src(513316, 29.5, 2.4, .75, fo=1.4)), (0, -5, coro(2.6, (87.3, 92.5, 130.8), [(0, 1), (2.6, 0)])))
    return sala(reforca(m, 4, bate=[0]), 1.9, .22)


@som('chao_volta', -15)
def _():
    return sala(mix(1.8, (0, 0, src(611673, 34.2, 2, .9, fo=1.1)), (0, -1, src(222521, 2, 1.8, .9, fi=.05, fo=1)), (.1, -1, src(167914, .02, 1.6, .85, fo=.8))), 1.5, .2)


# ==================================================================================================== C, Fantoche

@som('fantoche_sobe', -12)
def _():
    # .85 s: a poca abre e o morto sobe aos trancos, puxado pela nuca; ai pisa
    e = [(0, .6), (.8, 1), (1.6, 0)]
    return sala(mix(2.0, (0, 1, leva(456806, 6.4, 1.6, .8, e)), (0, 1, leva(207142, 2.6, 1.4, .7, e)), (0, 1, boom(.9, 100, 36, 9, 3.8)), (.12, 1, elos(9.35, .5, .9, fo=.2)), (.38, 1, elos(11.1, .5, .85, fo=.2)), (.62, 1, src(871034, .3, .3, .75)), (0, -2, leva(643684, 7, 1.5, .7, e)), (.3, -1, osso(1, .9)), (.55, -2, osso(2)), (.85, 2, src('chute_l', .3, .9, .85)), (.85, 0, src('cai', 0, .9, .8)), (.85, -2, src(488660, 1.3, 1, .9, fo=.6))), 1.6, .21)


@som('fantoche_guarda', -14)
def _():
    # o morto e arrastado por uma corrente e afunda na sombra dela (.6 s)
    return sala(mix(1.7, (0, 1, src(543625, .18, .8, .85, fo=.3)), (0, 0, src(663920, 9.1, .8, 1.05, fo=.3)), (.55, 1, src(456806, 6.6, 1.3, .8, fo=.8)), (.55, 0, src('veneno', 0, 1, .7, fo=.5)), (.6, 0, boom(.7, 90, 38, 8, 5))), 1.4, .2)


@som('fantoche_afunda', -14.5)
def _():
    return sala(mix(1.8, (0, 0, src(456806, 6.3, 1.7, .7, fo=1)), (0, 0, src(207142, 5.5, 1.4, .75, fo=.8)), (.1, -1, src(235960, .8, 1.4, .8, fo=.8)), (0, -4, src(338344, 1.5, 1.8, .75, fi=.1, fo=1))), 1.5, .2)


@som('fantoche_ordem', -16)
def _():
    # um puxao na corrente
    return sala(mix(.7, (0, 0, src(405417, .3, .7, 1, fo=.3)), (0, 0, src(871034, .3, .3, .95)), (0, -1, coracao(1, .4))), 1.1, .18)


# ==================================================================================================== V, Almas

@som('almas_ergue', -12)
def _():
    # "Levantem." 2.4 s: a invocacao inteira, do chao escurecendo ate a segunda alma de pe
    e = [(0, .4), (.55, .75), (1.9, 1), (2.6, .5), (3.6, 0)]
    return sala(mix(3.8, (0, 1, boom(1.4, 90, 32, 7, 2.8)), (0, 0, leva(713696, .6, 3.8, .8, e)), (0, 0, ronco(3.8, [(0, 34), (2.2, 50), (3.8, 34)], e, [(0, 3), (3, 8)])), (.1, 0, leva(222521, .3, 3, .75, [(0, .6), (1.8, 1), (3, 0)])), (0, -3, leva(643684, 13, 3.6, .65, e)), (0, -4, leva(763799, 3.2, 3.8, .7, e)),
                    (0, -3, coro(3.8, (43.65, 65.4, 87.3, 92.5), e)), (0, 1, coracao(.7, .8)), (.75, 1, coracao(.7, .8)), (1.5, 1, coracao(.7, .8)), (2.2, 2, coracao(.72, .8))), 2.2, .26)


def alma(k):
    # 1.3 s: correntes puxando a alma para fora da terra
    e = [(0, .7), (1.1, 1), (1.8, 0)]
    return sala(mix(2.0, (0, 1, src([703248, 'terra2'][k], [0, .5][k], 1.8, .8, fo=.9)), (0, 1, leva(611673, [34.1, 9.2][k], 1.8, .75, e)), *[(t, 0, elos(o, .45, .85, fo=.2)) for t, o in zip((.3, .62, .95), ((11.1, 25.35, 41.35), (22.2, 42.35, 37.3))[k])], (.1, -1, leva(643684, [21, 27][k], 1.7, .7, e)), (.45, -1, osso([1, 3][k], .85)), (0, 0, boom(.8, 110, 38, 9, 4.4)), *pedras(1.4, 7, -11, .2)), 1.7, .22)


for _k in range(2):
    som(f'almas_puxa_{_k + 1}', -12)(lambda k=_k: alma(k))


@som('almas_chega', -11)
def _():
    # de pe: a corrente trava no peito
    m = mix(1.8, (0, 1, src('bate2', .1, 1, .65)), (0, 2, elos(41.35, 1.4, .7, fo=.7)), (0, 1, src(871034, .3, .3, .65)), (0, 2, grave(1.4, 41, 3, 3.2, .06)), (0, 0, src(522099, 0, 1.3, .8)), (.02, -4, src(131348, .02, 2, .6, fo=1.3)))
    return sala(reforca(m, 2.5, bate=[0]), 1.7, .21)


@som('almas_morram', -12.5)
def _():
    # "Morram." .95 s de silencio cheio
    d = 1.0
    e = [(0, .3), (d, 1)]
    return sala(mix(d, (0, 1, coracao(.7, .7)), (.5, 2, coracao(.75, .5)), (0, 0, leva(713696, 1, d, .75, e)), (0, 0, leva(663920, 11, d, .7, e)), (0, -1, ronco(d, [(0, 36), (d, 64)], e, [(0, 5), (d, 16)])), (0, -2, coro(d, (87.3, 92.5, 130.8, 138.6), e))), 1.6, .22)


@som('almas_executa', -8.8)
def _():
    # as duas matam no mesmo instante
    m = mix(3.6, (0, 1, src('grande2', 2.4, 2.6, .8, fo=1.5)), (0, 1, src('espadao', .7, 1, .7)), (.02, 1, src(504615, .14, .8, .65)), (0, 1, carne(3, .8)), (.04, 1, osso(0, .8)), (0, 4, grave(2.8, 36, 3.3, 3.7, .06)), (0, 1, src('final', 0, 1.2, .55)), (.05, 0, elos(35.85, 2.2, .7, fo=1.2)), (0, -4, coro(3.2, (43.65, 87.3, 92.5), [(0, 1), (3.2, 0)])), *pedras(2, 9, -10, .3))
    return sala(reforca(m, 4.5, bate=[0]), 2.1, .23)


# ==================================================================================================== B, Ritual dos Nomes

@som('ritual_escreve', -16)
def _():
    # a folha e o lapis
    return sala(mix(3.2, (0, 0, src('manto', 0, .8, 1.5)), (.25, 1, src(371026, .45, 2.9, .9, fo=.8)), (0, -4, src(763799, 3.6, 3.2, .8, fi=.4, fo=1.4)), (0, 0, coracao(.8))), 1.4, .19)


@som('ritual_sangue', -14)
def _():
    # sem fantoche: assina com o proprio sangue
    return sala(mix(1.5, (0, 1, src(504615, .14, .8, .95)), (.08, 0, src(453769, .15, 1, .8, fo=.4)), (.3, 0, src(516643, .65, 1, .9, fo=.5)), (0, 1, coracao(.75, .8)), (.7, 0, coracao(.75, .8))), 1.3, .2)


@som('ritual_diz', -13)
def _():
    # ela diz o nome e o mundo perde a cor
    e = [(0, 1), (1, .6), (2.6, 0)]
    return sala(mix(2.8, (0, 1, boom(1.4, 80, 32, 7, 2.6)), (0, 0, src(397352, .3, 2.8, .45, fo=1.8)), (0, -1, leva(763799, 4, 2.8, .7, e)), (0, -1, leva(232189, 12, 2.8, .75, e)), (0, -2, coro(2.8, (65.4, 87.3, 92.5), e)), (.4, 1, coracao(.7, .8))), 2.4, .29)


def repete(k):
    # um fantoche repete o nome: cochicho de morto e a corrente puxando
    return sala(mix(1.1, (0, 1, src(643684, [1.8, 15.7, 23][k], 1.1, [.85, .75, .95][k], lo=120, fo=.5)), (0, -1, src(232189, [2, 6, 10][k], 1.1, .9, fi=.03, fo=.5)), (0, 0, src(405417, .12, .8, .9, fo=.4)), (0, 0, coracao(.9, .5))), 1.4, .23)


for _k in range(3):
    som(f'ritual_repete_{_k + 1}', -14.5)(lambda k=_k: repete(k))


def boneco(k):
    # o fantoche e espremido no chao
    return sala(mix(1.3, (0, 1, carne([0, 2, 4][k], .9)), (0, 0, osso([3, 1, 2][k], .85)), (0, 1, src(['chute_l', 'bate8', 'cai'][k], [.3, 0, 0][k], .9, .75)), (0, 1, boom(.7, 130, 42, 12, 5, 3)), (.04, -2, src(871034, 0, .6, .8))), 1.1, .16)


for _k in range(3):
    som(f'ritual_boneco_{_k + 1}', -12.5)(lambda k=_k: boneco(k))


@som('ritual_ajoelha', -11.5)
def _():
    # a primeira: os joelhos batem
    return sala(mix(1.7, (0, 1, src('grav1', .5, 1.1, .85, fo=.6)), (0, 1, src('bate1', .05, .9, .65)), (0, -5, boom(.9, 135, 46, 11, 5, 3)), (0, 1, src(614064, 0, 1.2, .9, lo=60)), (0, 2, src(558254, .4, .8, .75)), (.02, -1, src(512243, .38, 1.4, .85, fo=.8))), 1.5, .19)


@som('ritual_quatro', -10.5)
def _():
    # a segunda: de quatro, o chao cede
    m = mix(2.0, (0, 1, src('grav2', 1.1, 1.8, .85, fo=1)), (0, 1, src('soco2', .25, 1, .6)), (0, 0, carne(1, .8)), (0, 0, osso(2, .8)), (0, 2, grave(1.6, 41, 3, 3.2, .06)), (0, 1, src('parede', 0, 2, .75, fo=1.1)), *pedras(1.4, 7, -10, .25))
    return sala(reforca(m, 3, bate=[0]), 1.6, .19)


@som('ritual_esmaga', -8.8)
def _():
    # a terceira: nao sobra altura
    m = mix(3.4, (0, 1, src(369516, .4, 3, .6, fo=1.6)), (0, 1, src(860907, 116.3, 1.6, .6, fo=.9)), (.02, 1, osso(0, .75)), (.06, 1, osso(3, .75)), (0, 4, grave(2.8, 36, 3.3, 3.8, .06)), (0, 1, src('racha', .02, 3.4, .7, fo=1.6)), (0, 0, src('robo_c', .2, .9, .6)), (.12, -1, src(513316, 52.8, 2.2, .75, fo=1.2)), *pedras(2.4, 12, -9, .3))
    return sala(reforca(m, 4.5, bate=[0]), 1.9, .21)


# ==================================================================================================== Shift X, Ordem

@som('ordem_voz', -13)
def _():
    # a palavra sai (.2 s) e entra na cabeca do outro
    return sala(mix(1.6, (0, 1, boom(1.1, 95, 36, 8, 3.2)), (0, 0, src('lento_entra', .3, 1.6, 1, fo=.9)), (0, -1, src(232189, 13.2, 1.5, .8, fo=.9)), (0, -2, src(353147, .5, 1.2, .9, fo=.6)), (.2, 1, coracao(.8, .8)), (0, -5, src(18654, 0, 2.4, .5, fo=1.6))), 2, .27)


@som('ordem_anda', -15.5)
def _():
    # 3 s: vem andando duro, puxado, um tranco a cada passo
    p = [(.05 + .375 * i, 0, src(['passo', 'monstro'][i % 2], 0, .5, [.8, 1.1][i % 2], fo=.2)) for i in range(8)]
    q = [(.02 + .375 * i, -2, src(611673, [9.35, 11.1, 22.2, 25.35, 34.3, 37.3, 41.35, 42.4][i], .35, 1.05, fo=.15)) for i in range(8)]
    return sala(mix(3.4, *p, *q, (0, -4, leva(676988, 0, 1.6, .5, [(0, 1), (1.6, 0)])), (1.5, -4, leva(455757, 6.6, 1.8, .8, [(0, .7), (1.8, 0)]))), 1.3, .19)


@som('ordem_ajoelha', -11.5)
def _():
    return sala(mix(1.6, (0, 1, src('chute_l', .3, 1, .75)), (0, 1, src('grav1', .55, 1, .95, fo=.5)), (0, -5, boom(.9, 140, 46, 11, 5, 3)), (0, 2, src(711657, 0, 1.3, .75, fo=.7)), (.01, 2, src(614064, 0, 1.2, .9, lo=60))), 1.4, .18)


@som('ordem_late', -14.5)
def _():
    # "Au!": quem late e o alvo
    return sala(mix(1.0, (0, 1, src(630648, .74, .6, .85)), (0, -1, src(535457, 0, .45, .75)), (.02, -3, src(405417, .2, .8, 1, fo=.4))), 1.1, .17)


@som('ordem_apaga', -14)
def _():
    # "Morra.": 1.1 s, o coracao vai parando
    return sala(mix(1.4, (0, 1, coracao(.85, .6)), (.42, 0, coracao(.75, .7)), (.92, -3, coracao(.6, .6)), (0, -1, src('lento_sai', .3, 1.6, .85, fo=.9)), (0, -2, ronco(1.4, [(0, 58), (1.4, 32)], [(0, 1), (1.4, 0)], 4)), (0, -3, src(338344, 3.6, 1.4, .8, fo=.9))), 2, .27)


@som('ordem_cai', -12)
def _():
    # o corpo cai
    return sala(mix(1.6, (0, 1, src(734629, .44, 1.6, .85, fo=.8)), (0, 1, src('cai', 0, 1, .75)), (0, 0, boom(.8, 110, 40, 10, 5)), (.02, -1, src(614064, 0, 1.2, .75))), 1.4, .18)


# ==================================================================================================== Shift C, Ratos

@som('ratos_chama', -14)
def _():
    # os olhos dela acendem nos ratos, do mais perto ao mais longe
    r = [(.02, 0, 841571, .68, .6, .85), (.32, -2, 536753, .08, .5, .8), (.6, -1, 841571, 1.48, .8, .8), (.95, -4, 557703, 1.05, .9, .85), (1.35, -6, 536753, .48, .6, .75), (1.7, -8, 557703, 11.55, 1, .9)]
    return sala(mix(3.0, *[(t, v, src(i, a, d, sp, lo=300, fo=.2)) for t, v, i, a, d, sp in r], (0, 1, boom(1.3, 80, 32, 7, 2.8)), (0, -1, src(713696, .6, 3, .85, fi=.05, fo=1.6)), (.1, -3, leva(488660, 1.2, 2, 1.3, [(0, .6), (2, 0)], lo=600)), (0, -4, src(763799, 3.6, 3, .8, fi=.1, fo=1.6)), (.5, 1, coracao(.75, .8))), 1.9, .24)


@som('ratos_afunda', -13)
def _():
    # .4 s: ela afunda na sombra e os ratos fogem dela
    return sala(mix(1.5, (0, 1, src(456806, 6.5, 1.3, .9, fo=.7)), (0, 0, src('veneno', 0, 1.2, .75, fo=.6)), (0, 1, boom(.8, 110, 36, 9, 4.4)), (.08, 0, src(841571, 1.85, 1, .95, lo=300, fo=.5)), (.2, -2, src(841571, .68, .7, 1.05, lo=300, fo=.3)), (.1, -3, src(488660, 2.8, 1.2, 1.5, lo=700, fo=.7))), 1.4, .19)


@som('ratos_surge', -13)
def _():
    # e sai perto de outro
    return sala(mix(1.5, (0, 1, src(207142, 2.65, 1.2, .75, fo=.6)), (0, 0, src(456806, 2, 1.3, .9, fo=.7)), (0, 0, boom(.7, 90, 40, 9, 5)), (.12, -1, osso(1)), (.3, -1, osso(2, 1.1)), (.42, 0, src('manto', 0, .8, .9)), (0, -3, src(536753, .08, .5, .85, lo=300))), 1.4, .2)


# ==================================================================================================== Passiva, Primeiro-Ministro

def paga(k):
    # o golpe desce pela corrente e outro paga
    return sala(mix(.8, (0, 0, src(611673, [25.35, 37.3][k], .7, [1, .9][k], fo=.35)), (0, 0, coracao(1.05, .4)), (.03, -1, src(516643, [.66, 1.7][k], .6, .9, fo=.3))), 1, .17)


for _k in range(2):
    som(f'contrato_paga_{_k + 1}', -17.5)(lambda k=_k: paga(k))


@som('contrato_estoura', -12)
def _():
    # pagou com a vida inteira
    return sala(mix(1.6, (0, 1, src(453769, .15, 1.1, .75, fo=.4)), (0, 1, carne(2, .9)), (0, 0, osso(3)), (0, 1, boom(.7, 130, 44, 12, 5)), (.05, 0, src(871034, 0, .6, .75)), (.1, -2, src(607909, 14.1, 1.3, .8, fo=.7))), 1.2, .17)


@som('contrato_volta', -17)
def _():
    return sala(mix(.9, (0, 0, src(405417, .12, 1, .9, fo=.4)), (.1, 0, src(871034, .3, .3, .9)), (0, 0, coracao(.9, .6))), 1.3, .2)


# ====================================================================================================

if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = SONS, EMENDA
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/makima')
    os.makedirs(j.PASTA, exist_ok=True)
    with Pool() as p:
        for r in p.imap(j.salva, sys.argv[1:] or list(SONS)):
            print(r, flush=True)
