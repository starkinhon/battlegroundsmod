#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Saitama que nao sao do Stark (sounds/saitama/*.ogg): Soco Normal (Shift Z) e Pulo + Soco (Shift C). Em camadas: gravacoes
(Freesound CC0 e a pasta de efeitos do Stark) + graves sintetizados. As ferramentas sao as de gilgamesh_sounds.py e jinwoo_sounds.py.

Uso: python3 tools/sounds/saitama_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em saitama_fontes.md.

A graca dele e a preguica: o gesto quase nao tem som (pano da roupa, um soco seco) e o mundo e que faz o barulho. Os outros sons dele sao do
Stark e nao passam por aqui. Os tempos sao os do codigo (ticks / 20). Todo som some aos poucos, menos os de EMENDA, seguidos na hora por outro.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from gilgamesh_sounds import boom, mix, ronco, sala, src
from jinwoo_sounds import grave, leva, pedras, reforca

SONS = {}
EMENDA = {'normal_arma', 'pulo_arma'}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


# ==================================================================================================== Shift Z, Soco Normal

@som('normal_arma', -19)
def _():
    # .25 s: so a manga
    d = .28
    return sala(mix(d, (0, 0, src('manto', 0, .5, 1.1)), (.05, -3, leva(388307, 10, .22, .9, [(0, .3), (.2, 1)]))), .8, .13)


@som('normal_solta', -9)
def _():
    # o soco e seco; o ar que ele empurra e um punho de 25 blocos que passa em .65 s arrancando o chao
    e = [(0, .4), (.08, 1), (.6, .8), (1.6, 0)]
    m = mix(3.4, (0, 2, src('soco2', 0, 1, .7)), (0, 1, src('golpe3', .17, .4, .7)), (0, 3, grave(2.2, 40, 3.2, 3.5, .05)), (.01, 1, src(785927, 0, 3, .8, fo=1.8)), (.02, 1, leva(361487, 18, 1.7, .5, e)), (.02, 1, leva(522705, 1.5, 1.7, .8, e)), (.05, 0, leva(554148, .05, 1.7, .75, e)), (.06, -1, leva(222521, .3, 1.7, .9, e)),
            (.65, 0, src(558254, 0, 1, .8, fo=.6)), (.65, 0, src('soco_lento1', .4, 1.4, .8, fo=.9)), *pedras(1.8, 12, -9, .1))
    return sala(reforca(m, 3, bate=[0]), 1.7, .19)


@som('normal_acerta', -11)
def _():
    m = mix(1.7, (0, 1, src('bate8', 0, 1.1, .7)), (0, 1, src('chutao', 0, 1.1, .8)), (0, 1, boom(.9, 150, 42, 11, 4.4, 3)), (.01, 0, src(711657, 0, 1.2, .9, fo=.8)), (.02, -2, src(361487, 18.2, .8, .7, fo=.6)))
    return sala(reforca(m, 1.5, bate=[0]), 1.2, .17)


# ==================================================================================================== Shift C, Pulo + Soco no Chao

@som('pulo_arma', -16)
def _():
    # .25 s: dobra o joelho e o chao range debaixo dele
    d = .28
    return sala(mix(d, (0, -2, src('manto', 0, .4, .9)), (0, 0, leva(844329, 5.6, d, .9, [(0, .3), (d, 1)])), (0, -2, leva(377484, 3.1, d, .6, [(0, .2), (d, 1)], hi=3500))), 1, .16)


@som('pulo_salta', -11)
def _():
    # o chao cede e ele some no ar: ate 1 s de vento
    e = [(0, .6), (.1, 1), (.5, .55), (1.3, 0)]
    m = mix(2.0, (0, 1, src('soco3', 0, 1, .7)), (0, 1, src(321477, 0, .9, .75)), (0, 1, boom(.9, 130, 42, 11, 4.2, 3)), (.01, 0, src('joga2', .2, 1.8, .85, fo=1)), (.02, 0, leva(361487, 14, 1.4, .8, e)), (.02, -1, src(488660, 1.3, 1.2, .9, fo=.7)), *pedras(1.1, 6, -10, .1))
    return sala(reforca(m, 1.8, bate=[0]), 1.3, .17)


@som('pulo_cai', -9.3)
def _():
    # o punho entra, tudo para .15 s, e a onda corre rachando 18 blocos em .4 s; o estouro vem em .55
    e = [(0, 0), (.1, .5), (.42, 1), (.62, .5), (1.3, 0)]
    m = mix(1.9, (0, 2, src('socao', 0, 1.3, .55)), (0, 1, src(512243, .36, 1.6, .8, fo=1)), (0, 1, src('bate1', 0, 1, .6)), (0, 3, grave(1.3, 40, 3.2, 3.5, .1)), (.08, 1, leva('racha', .06, 1.4, 1.1, e)), (.08, 1, leva(222521, 2.4, 1.4, 1, e)), (.12, 0, leva(329744, 6.4, 1.2, .55, e, hi=3500)),
            *[(.12 + .075 * i, -4 + i, src([321477, 385938, 105287, 321477, 385938][i], [0, .14, 0, 0, .14][i], .5, .9 - .08 * i)) for i in range(5)])
    return sala(reforca(m, 2.5, bate=[0]), 1.5, .18)


@som('pulo_estoura', -7.9)
def _():
    # o anel inteiro levanta e afunda
    m = mix(6.0, (0, 2, src('exp4', 0, 4, .65, fo=3)), (0, 2, src(132929, .02, 5, .75, fo=3.4)), (0, 5, grave(4.4, 32, 3.5, 3.9, .04)), (.01, 1, src(251759, .06, 2.8, .75, fo=1.8)), (.05, 1, src(721600, .4, 5.5, .8, fo=3.8)), (.12, 0, src('terra2', .3, 4.4, .75, fo=2.6)), (.6, -2, src(655368, 2, 5, .8, fi=.2, fo=3)), *pedras(4, 22, -9, .5))
    return sala(reforca(m, 4.5, bate=[0]), 2.5, .23)


# ====================================================================================================

if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = SONS, EMENDA
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/saitama')
    os.makedirs(j.PASTA, exist_ok=True)
    with Pool() as p:
        for r in p.imap(j.salva, sys.argv[1:] or list(SONS)):
            print(r, flush=True)
