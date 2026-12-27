#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Luffy (sounds/luffy/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do Stark) + graves sintetizados. As
ferramentas sao as de gilgamesh_sounds.py (src, mix, sala, master...) e jinwoo_sounds.py (grave, reforca, leva, pedras).

Uso: python3 tools/sounds/luffy_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em luffy_fontes.md.

A voz dele e borracha de verdade: balao esfregado, elastico esticando e estalando, chicote, luva de boxe. Cada Gear muda o corpo dela:
  G2  vapor e ar, tudo seco e curto (o braco nem aparece, o que se ouve e o ar estourando)
  G3  balao enchendo, osso gigante, peso
  G4  borracha dura de haki: couro apertado e cano grosso por baixo do soco, muita pressao
  G5  desenho animado com peso: berimbau de boca, mola de porta e timpano, em cima dos tambores da libertacao
Nada de chiado sintetico que sobe: quando a borracha muda de tom, e a gravacao tocada mais rapido ou mais devagar (dobra). Grave reforcado no
G3, G4 e G5, no Mergulho, no King Kong Gun e no Kaminari. Cada estouro e outro. Os tempos sao os do codigo (ticks / 20). Todo som some aos poucos.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np

import gilgamesh_sounds as g
import jinwoo_sounds as j
from gilgamesh_sounds import boom, curve, mix, ronco, sala, src
from jinwoo_sounds import grave, leva, pedras, reforca

SONS = {}
EMENDA = set()


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


# ==================================================================================================== materia

def dobra(i, a, d, vel, env=None, **kw):
    """Gravacao tocada com a velocidade mudando no caminho (vel = pontos t, velocidade): a borracha esticando ou soltando."""
    v = curve(d, vel)
    x = src(i, a, v.sum() / g.SR + .05, 1, fi=.002, fo=.002, **kw)
    x = np.interp(np.cumsum(v), np.arange(len(x)), x, right=0)
    if env:
        x = x * curve(d, env)[:len(x)]
    return g.fade(x, .004, min(.12, .3 * d))


def estica(k, d, v0=.9, v1=1.6):
    """O braco indo: cada um de uma gravacao de borracha."""
    i, a = [(107783, .05), (731645, 2.98), (107782, .6), (869536, 5.04), (731645, 5.9), (107784, .04)][k % 6]
    return dobra(i, a, d, [(0, v0), (d, v1)], [(0, .5), (d * .8, 1), (d, .7)])


def volta(k, d=.45, v0=1.5, v1=.75):
    """O braco voltando: a borracha afrouxa e bate no ombro."""
    i, a = [(731645, 7.46), (107782, .5), (869536, .54), (731645, 4.5)][k % 4]
    return dobra(i, a, d, [(0, v0), (d, v1)], [(0, .9), (d * .5, .5), (d, .3)])


def estalo(k, sp=1.0):
    """A ponta do elastico batendo."""
    return [lambda: src(689246, 0, .8, sp), lambda: src(187354, .58, .18, sp), lambda: src(180149, 2.4, .5, sp), lambda: src(882279, 0, .6, sp), lambda: src(180149, 6.06, .5, sp), lambda: src(835430, 4.3, .7, sp)][k % 6]()


def ponta(k, sp=1.0):
    """O estalo do chicote, para o punho que passa do som."""
    return [lambda: src(675833, .02, .7, sp), lambda: src(351267, .48, .8, sp), lambda: src(615761, .04, .6, sp), lambda: src(817032, 1.94, .7, sp), lambda: src(817032, 6.44, .7, sp)][k % 5]()


def luva(k, sp=1.0):
    """Punho de borracha em corpo: luva de boxe."""
    return [lambda: src(637255, 3.48, .24, sp), lambda: src(637255, 6.56, .4, sp), lambda: src(637255, 9.32, .27, sp), lambda: src(637255, 13.18, .5, sp), lambda: src(637255, 11.48, .5, sp), lambda: src(348243, 0, .6, sp), lambda: src(637255, 9.6, .5, sp)][k % 7]()


def boing(k, sp=1.0, d=1.6):
    """Mola: berimbau de boca e batente de porta."""
    return [lambda: src(757243, 1.98, 1.0, sp, fo=.4), lambda: src(505692, .56, d, sp, fo=.7), lambda: src(882274, 0, 1.3, sp, fo=.6), lambda: src(361374, 1.14, d, sp, fo=.7), lambda: src(757243, .01, .9, sp, fo=.4), lambda: src(702997, 4.72, 2.4, sp, fo=1)][k % 6]()


def vapor(a, d, sp=1.0, env=None):
    return leva(457294, a, d, sp, env or [(0, 1), (d * .3, .6), (d, 0)], lo=300)


def haki(d=1.0, sp=1.0):
    """O braco endurecido: cano grosso e couro apertado, sem brilho."""
    n = mix(d, (0, 0, src(244983, 0, .9, .55 * sp, hi=1800, fo=.6)), (0, -3, src('bate7', 0, 1, .8 * sp)), (0, -6, src(388307, 10, .6, .8 * sp, hi=3000)))
    return n / np.abs(n).max()


def tambor(k, sp=1.0):
    """Tambores da libertacao."""
    n = [mix(.9, (0, 0, src(659911, 0, 1, sp)), (0, -3, src(511275, 0, 1.6, .8 * sp)), (0, -8, src(814327, 7.16, .4, .8 * sp))),
         mix(.7, (0, 0, src(511275, 0, 1.2, 1.15 * sp)), (0, -4, src(659911, 0, .7, 1.3 * sp)), (0, -7, src(814327, 2.78, .4, sp)))][k]
    return n / np.abs(n).max()


# ==================================================================================================== H, os Gears

@som('gear_2', -12)
def _():
    # .25 o punho no chao; .45, .65, .85 e 1.05 o sangue e bombeado, cada pulso mais forte e a borracha esticando junto; 1.55 ele levanta e
    # o vapor estoura da pele; some ate 2.9
    bomba = []
    for i, t in enumerate((.45, .65, .85, 1.05)):
        bomba += [(t, -1 + i, src(588575, 0, .5, 1.1 + .06 * i, fo=.15)), (t, -6 + i, boom(.35, 120, 48 + 2 * i, 14, 8)), (t, 0 + i, vapor(.1 * i, .3, 1.05)), (t, -7 + i, estica(1, .16, .3, 1.2 + .08 * i))]
    m = mix(3.0, (.1, -5, estica(1, .16, .4, 1.1)), (.25, 1, src(512243, .36, .9, .95, fo=.6)), (.25, 1, boom(.5, 140, 46, 13, 6, 3)), *bomba,
            (.4, 1, leva(398077, 1.1, 1.2, .85, [(0, .15), (1.1, 1), (1.2, .7)], lo=400)),
            (1.55, 8, vapor(0, 1.4, .85)), (1.55, 0, boom(.8, 130, 42, 10, 4, 3)), (1.55, 5, src(457294, 0, 1.3, .8, fo=.9)), (1.55, 7, leva(398077, 1.1, 1.4, .9, [(0, 1), (.4, .7), (1.4, 0)], lo=500)), (1.57, -1, leva(832100, 15.2, 1.4, .8, [(0, 1), (.5, .6), (1.4, 0)])))
    return sala(reforca(m, 1, bate=[.25, 1.55]), 1.1, .15)


@som('gear_3', -12.5)
def _():
    # morde o dedao e sopra: o ar corre pelo osso e o braco incha
    e = [(0, .2), (.5, 1), (.75, .3), (1.1, 0)]
    m = mix(1.9, (0, 0, src(760346, .3, .9, .75, fo=.3)), (.02, 1, dobra(869536, 16.4, .75, [(0, .5), (.7, .85)], [(0, .3), (.6, 1), (.75, .4)])), (0, -2, leva(717913, 35, 1.1, .7, e)), (0, 0, ronco(1.0, [(0, 44), (.65, 74), (1, 50)], e, [(0, 9), (1, 16)])),
            (.62, 1, src(833467, 19.66, .8, .55, fo=.4)), (.62, 1, boom(1, 110, 40, 9, 3.6, 3)), (.64, -3, src(612957, .84, .25, .4)))
    return sala(reforca(m, 2, bate=[.62]), 1.3, .17)


@som('gear_4', -11.5)
def _():
    # haki no braco, a mordida, os musculos inflam de uma vez e ele quica
    e = [(0, .3), (.3, 1), (.55, .3), (.9, 0)]
    m = mix(2.4, (0, 0, haki(.9, 1.1)), (0, -2, leva(536187, 2.0, .6, .75, e)), (.08, 0, dobra(731645, 9.12, .45, [(0, .55), (.45, .9)])), (.05, 0, ronco(.8, [(0, 40), (.4, 66), (.8, 44)], e, [(0, 6), (.8, 18)])),
            (.42, 2, src(833467, 21.36, .8, .5, fo=.4)), (.42, 2, boom(1.2, 120, 36, 9, 3.2, 3)), (.42, 0, haki(1, .75)), (.44, 0, vapor(.02, 1.7, .7)), (.85, -2, boing(5, .5)), (.85, -1, boom(.4, 90, 46, 12, 7)), (1.25, -7, boing(5, .55)))
    return sala(reforca(m, 2.5, bate=[.42]), 1.4, .17)


@som('gear_desce', -16.5)
def _():
    return sala(mix(1.0, (0, 0, leva(326756, .24, .8, 1, [(0, .8), (.8, 0)])), (0, -1, vapor(10, .9, 1)), (.05, -3, volta(1, .4)), (.4, -4, estalo(0, 1.1))), .9, .14)


@som('gear_acaba', -14.5)
def _():
    # o corpo murcha
    e = [(0, .8), (.4, 1), (1.6, 0)]
    return sala(mix(1.9, (0, 0, leva(326756, .24, 1.8, .85, e)), (0, -1, leva(765811, .05, 1.5, .8, e)), (0, -1, vapor(9.2, 1.8, .8)), (.3, -3, dobra(869536, .5, 1, [(0, 1), (1, .5)], [(0, .6), (1, .2)])), (1.3, -2, src('cai', 0, .9, 1)), (1.3, -3, boom(.5, 100, 48, 12, 6))), 1.1, .16)


@som('gear_5', -9.5)
def _():
    # dum, do-dum, do: o coracao vira tambor, o corpo todo solta e a nuvem de vapor branco abre
    m = mix(3.6, (0, 2, tambor(0, .9)), (.4, 1, tambor(1, .9)), (1, 2, tambor(0, .85)), (1.4, 2, tambor(1, .85)), (0, 1, grave(1, 44, 3, 3, .04)), (1, 1, grave(2.4, 40, 3, 3.2, .05)), (0, -4, src(573282, 0, 3, .8)), (1, -3, src(573282, 0, 3, .7)),
            (.05, -2, boing(5, .6)), (.42, -5, boing(4, .8)), (1.05, 0, boing(1, .55, 2)), (1.0, 0, vapor(0, 2.6, .75, [(0, .3), (.4, 1), (2.6, 0)])), (1.0, -3, leva(832100, 127, 2.6, .8, [(0, 0), (.4, 1), (2.6, 0)])), (1.45, -4, dobra(869536, 5.04, .5, [(0, .8), (.25, 1.3), (.5, .7)])))
    return sala(reforca(m, 2.5, bate=[0, .4, 1, 1.4]), 1.9, .2)


@som('gear_5_bate', -17.5)
def _():
    # a batida que fica, de 2 em 2 segundos
    return sala(mix(1.3, (0, 0, tambor(0, .9)), (.4, -2, tambor(1, .9)), (0, -12, boing(5, .6))), 1.2, .17)


@som('gear_5_acaba', -14)
def _():
    # o tambor para no meio, o corpo murcha inteiro e a barriga ronca
    e = [(0, .8), (.6, 1), (2, 0)]
    return sala(mix(3.6, (0, 0, tambor(0, .8)), (.3, 0, leva(326756, .24, 2.1, .7, e)), (.3, 0, leva(760344, 15.5, 2, .8, e)), (.3, -2, dobra(869536, 16.4, 1.6, [(0, 1), (1.6, .35)], e)), (1.8, 0, src('cai', 0, 1, .8)), (1.8, 0, boom(.7, 100, 42, 11, 5)), (2.1, 1, src(851730, .4, 1.6, .85, fo=.5))), 1.2, .17)


# ==================================================================================================== Z, Pistol

@som('pistol_solta', -14)
def _():
    # .1 s ate o alvo; o braco fica .1 e volta chicoteando em .45
    return sala(mix(1.2, (0, 1, estica(0, .13, 1, 1.9)), (0, 0, src('soco_ar1', .05, .5, 1.1)), (0, -3, ponta(2, 1)), (.2, 0, volta(0)), (.62, -6, estalo(0, 1.1)), (.62, -1, estalo(3, .9)), (.62, -8, luva(1, 1.2))), .9, .14)


@som('pistol_acerta', -12.5)
def _():
    return sala(mix(1.0, (0, 1, luva(0, .95)), (0, 1, src('bate5', 0, .9, .9)), (0, 0, estalo(1, .7)), (0, 0, boom(.45, 160, 52, 14, 7)), (.01, -3, src(766865, .34, .27, .9)), (.02, -5, estalo(3, .75))), .9, .15)


@som('jet_solta', -13)
def _():
    # some o braco: so o ar
    return sala(mix(1.1, (0, 2, ponta(0, .85)), (0, 1, src('soco_ar2', .1, .6, 1.2)), (0, 0, src(785927, 0, 1.0, 1.3, fo=.5)), (.02, 0, vapor(0, 1, 1.1)), (.14, -4, volta(3, .16, 2, 1.2)), (.28, -3, estalo(0, 1.25))), .9, .14)


@som('jet_acerta', -11)
def _():
    m = mix(1.7, (0, 1, luva(1, .85)), (0, 1, src('chutao', 0, 1.1, .95)), (0, 1, ponta(3, .7)), (0, 1, boom(.8, 170, 46, 13, 5, 3)), (.01, -1, src(785927, 0, 2, .9, fo=1)), (.03, -3, vapor(9.2, 1.1, .9)))
    return sala(reforca(m, 1.5, bate=[0]), 1.2, .17)


@som('gigant_solta', -13)
def _():
    # .4 s: o punho do tamanho de uma casa passa por cima da cabeca dele. Depois do soco fica .5 no chao e murcha
    e = [(0, .2), (.36, 1), (.5, .3), (.8, 0)]
    return sala(mix(2.3, (0, 1, dobra(717913, 35.2, .5, [(0, .45), (.42, .9)], [(0, .4), (.4, 1), (.5, 0)])), (0, 1, leva(361487, 18, .8, .55, e)), (0, 0, dobra('swing', 1.3, .7, [(0, .7), (.7, 1)], [(0, .2), (.4, 1), (.7, 0)])), (0, -1, ronco(.7, [(0, 38), (.4, 56), (.7, 40)], e, [(0, 6), (.7, 12)])),
                    (.92, -2, leva(326756, .24, 1, .7, [(0, .6), (.4, 1), (1, 0)])), (.92, -4, vapor(9.2, 1, .8)), (1.35, -4, estalo(0, .8))), 1.2, .16)


@som('gigant_acerta', -9.3)
def _():
    m = mix(3.2, (0, 1, luva(3, .5)), (0, 1, src(512243, .36, 2.4, .7, fo=1.4)), (0, 1, src('soco3', 0, 1, .55)), (0, 4, grave(2.6, 38, 3.2, 3.6, .05)), (.02, 0, src('casa1', 0, 2, .7, fo=1.1)), (.03, 0, src('terra1', 1.7, 2.2, .8, fo=1.2)), (.02, -3, src(833467, 19.66, .8, .4, fo=.5)), *pedras(2.2, 12, -9, .15))
    return sala(reforca(m, 3.5, bate=[0]), 1.7, .19)


@som('kong_solta', -12)
def _():
    # o braco que estava enfiado no ombro sai de uma vez
    return sala(mix(1.6, (0, 2, estalo(0, .7)), (0, 1, ponta(1, .7)), (0, 1, src('canhao1', 0, 1, .9, hi=3500, fo=.6)), (0, 0, haki(.8, 1)), (.02, 0, vapor(.02, 1.2, .75)), (.28, -2, volta(1, .5, 1, .5)), (.72, 0, estalo(0, .75)), (.72, -4, haki(.5, 1.2))), 1.1, .16)


@som('kong_acerta', -8.9)
def _():
    m = mix(3.4, (0, 2, src('socao', 0, 1.3, .6)), (0, 1, haki(1.2, .7)), (0, 1, luva(4, .55)), (0, 4, grave(2.8, 36, 3.3, 3.7, .05)), (.01, 1, src(785927, 0, 3, .7, fo=1.8)), (.02, 1, src(554148, .02, 2.4, .8, fo=1.4)), (.05, -1, src(222521, .3, 2.8, .85, fo=1.6)), (.02, -2, ponta(4, .5)), *pedras(2, 10, -10, .2))
    return sala(reforca(m, 4, bate=[0]), 1.8, .2)


@som('bajrang_solta', -13)
def _():
    # .3 s de elastico do tamanho de uma ilha, depois ele mole voltando
    e = [(0, .3), (.28, 1), (.5, 0)]
    return sala(mix(2.2, (0, 1, dobra(869536, 16.4, .4, [(0, .35), (.12, .7), (.2, .5), (.32, 1), (.4, .8)], [(0, .5), (.3, 1), (.4, 0)])), (0, 0, dobra(757243, 3, .5, [(0, .45), (.3, .9), (.5, .7)], [(0, .4), (.28, 1), (.5, 0)])), (0, 1, leva(361487, 18, .5, .5, e)), (0, -1, ronco(.5, [(0, 40), (.3, 64), (.5, 50)], e, 12)),
                    (.86, -3, dobra(869536, 5.04, .7, [(0, .9), (.2, .5), (.4, .8), (.7, .4)], [(0, .8), (.7, .2)])), (1.35, -2, estalo(2, .7))), 1.3, .17)


@som('bajrang_acerta', -8.6)
def _():
    # o chao vira cama elastica; o alvo fica panqueca .9 s e pula de volta
    m = mix(4.0, (0, 2, src('soco2', 0, 1, .5)), (0, 1, src(833467, 19.66, .8, .35, fo=.6)), (0, 3, grave(2, 36, 3.4, 3.6, .04)), (.01, 5, boing(1, .5, 2)), (.02, 3, boing(5, .4)), (0, -1, src(573282, 0, 3.4, .55)), (0, -4, src('exp4', 0, 2.4, .85, fo=1.8)), (.3, 3, boing(1, .62, 1.6)), (.55, 1, boing(1, .72, 1.4)),
            (.9, 7, boing(0, .8)), (.9, 4, boing(2, .7)), (.9, 3, src(833467, 21.36, .8, .7, fo=.4)), (.9, 0, boom(.7, 130, 50, 11, 5)), (.95, -4, dobra(869536, 16.4, .5, [(0, .7), (.5, 1.5)])))
    return sala(reforca(m, 3.5, bate=[0]), 1.9, .2)


# ==================================================================================================== X, Gatling

def bracos(d, passo, k0, sp, forte=0.0, extra=()):
    """A rajada do lado dele: bracos saindo e voltando, cada um de uma gravacao, um pouco fora de compasso."""
    c, t, k = [], 0, k0
    while t < d:
        s = sp * (.88 + .24 * g.rng.random())
        c.append((t, -3 - 4 * g.rng.random() + forte, estica(k, min(.16, passo * 1.8), s, 1.7 * s)))
        c.append((t + .02, -4 - 4 * g.rng.random(), src(['soco_ar1', 'soco_ar2', 'golpe1', 'golpe2'][k % 4], [.05, .02, .06, .1][k % 4], .35, 1.1 * s)))
        if k % 3 == 0:
            c.append((t + .03, -6, estalo([1, 3, 4][k // 3 % 3], 1.1 * s)))
        t += passo * (.85 + .3 * g.rng.random())
        k += 1
    return sala(mix(d + .35, *c, *extra), 1, .15)


@som('gatling', -13.5)
def _():
    return bracos(.95, .085, 0, 1)


@som('gatling_jet', -13)
def _():
    d = .9
    return bracos(d, .05, 1, 1.2, extra=((0, 0, vapor(0, 1.2, 1, [(0, .7), (d, 1), (1.2, 0)])), *[(.11 * i, -3, ponta(i, 1.05 + .05 * (i % 3))) for i in range(8)]))


@som('gatling_elefante', -12)
def _():
    # punhos gigantes, um a cada .1 s
    d = 1.3
    e = [(0, .5), (d, 1), (d + .3, 0)]
    return bracos(d - .05, .11, 2, .55, 2, extra=((0, 1, leva(361487, 17, d + .3, .55, e)), (0, -1, ronco(d + .3, [(0, 44), (d, 58)], e, 9.5)), (0, -2, leva(717913, 35, d + .3, .55, e))))


@som('gatling_kong', -12)
def _():
    d = 1.1
    return bracos(d - .05, .06, 3, .75, 1, extra=((0, -2, vapor(.02, 1.5, .8, [(0, 1), (d, .6), (1.5, 0)])), *[(.14 * i, -4, haki(.4, 1.1 + .08 * (i % 3))) for i in range(8)], (0, -3, ronco(d + .2, 52, [(0, .5), (d, 1), (d + .2, 0)], 15))))


@som('gatling_nika', -12)
def _():
    # rajada de desenho: cada braco com sua mola
    d = 1.2
    return bracos(d - .05, .07, 4, .85, 0, extra=[(.1 * i, -3 - i % 3, boing([4, 0, 2, 1][i % 4], [.9, 1.15, .75, 1.05, .85, 1.3][i % 6], .5)[:int(.3 * g.SR)]) for i in range(12)])


def bate(k):
    return sala(mix(.45, (0, 1, luva([0, 2, 4, 6][k], 1.05)), (.05, 0, luva([1, 0, 2, 3][k], 1.15)), (.1, 0, luva([5, 4, 1, 2][k], 1.1)), (0, -2, boom(.25, 170, 66, 20, 13)), (.1, -4, estalo(1, .8))), .7, .12)


for _k in range(4):
    som(f'bate_{_k + 1}', -15.5)(lambda k=_k: bate(k))


def bate_forte(k):
    return sala(mix(.7, (0, 1, luva([3, 4, 1][k], .6)), (0, 0, src(['bate1', 'bate3', 'bate2'][k], 0, .7, .75)), (.09, 0, luva([2, 6, 0][k], .7)), (0, 1, boom(.45, 130, 46, 14, 7, 3)), (0, -5, haki(.4, .9 + .1 * k))), .9, .14)


for _k in range(3):
    som(f'bate_forte_{_k + 1}', -13.5)(lambda k=_k: bate_forte(k))


def bate_mola(k):
    return sala(mix(.8, (0, 1, luva([5, 1, 4][k], .75)), (0, 0, src(833467, [19.66, 21.36, 20.92][k], .4, .8, fo=.2)), (0, 0, boing([1, 4, 5][k], [.8, .7, .62][k], .8)), (0, 0, boom(.4, 120, 50, 14, 8)), (.1, -4, boing([2, 0, 2][k], [.8, 1.1, 1][k]))), .9, .14)


for _k in range(3):
    som(f'bate_mola_{_k + 1}', -13.5)(lambda k=_k: bate_mola(k))


@som('gatling_fim', -12)
def _():
    return sala(mix(1.2, (0, 1, luva(6, .8)), (0, 1, src('soco1', .28, .7, .85)), (0, 0, estalo(4, .7)), (0, 1, boom(.6, 150, 48, 12, 5.5)), (.02, -3, src(766865, .34, .27, .75))), 1, .16)


@som('gatling_jet_fim', -10.8)
def _():
    m = mix(1.8, (0, 1, src('chute', .44, .8, .8)), (0, 1, ponta(4, .65)), (0, 1, luva(0, .75)), (0, 1, boom(.9, 160, 44, 12, 4.6, 3)), (.01, 0, src('final', 0, 1.3, .75)), (.03, -2, vapor(0, 1.4, .85)))
    return sala(reforca(m, 1.8, bate=[0]), 1.2, .17)


@som('gatling_elefante_fim', -9.3)
def _():
    m = mix(3.0, (0, 2, src('bate4', 0, 1.1, .5)), (0, 1, luva(1, .45)), (0, 4, grave(2.4, 40, 3.2, 3.5, .05)), (.02, 1, src(703247, .05, 2.6, .75, fo=1.4)), (.02, 0, src('parede', 0, 2.4, .7, fo=1.4)), (.05, 0, src('terra2', .9, 2.2, .85, fo=1.2)), *pedras(2, 11, -9, .15))
    return sala(reforca(m, 3.3, bate=[0]), 1.6, .19)


@som('gatling_kong_fim', -9)
def _():
    m = mix(3.0, (0, 2, src('soco_m', 0, .8, .5)), (0, 1, haki(1.2, .62)), (0, 1, src('exp2', 0, 2, .8, fo=1.3)), (0, 4, grave(2.4, 37, 3.3, 3.6, .05)), (.01, 1, src('bate8', 0, 1.1, .6)), (.02, 0, src(785927, 0, 2.4, .8, fo=1.4)), (.04, -2, src('penhasco', 1, 2.6, .9, fo=1.5)))
    return sala(reforca(m, 3.6, bate=[0]), 1.7, .19)


@som('gatling_nika_fim', -9)
def _():
    m = mix(3.0, (0, 2, src('bate2', .08, .9, .5)), (0, 1, src(833467, 21.36, .8, .4, fo=.5)), (0, 4, grave(2.4, 38, 3.3, 3.5, .05)), (.01, 4, boing(5, .48)), (.02, 3, boing(3, .6, 1.6)), (0, -3, src(688793, 0, 3, .6)), (.12, 3, boing(0, .65)), (.35, 1, boing(1, .75, 1.2)), (0, -4, src('exp3', 0, 2.4, .8, fo=1.6)))
    return sala(reforca(m, 3, bate=[0]), 1.7, .19)


# ==================================================================================================== C, Bazooka

@som('bazooka_solta', -14)
def _():
    # .22 puxando pra tras, .1 voltando; acerta em .3
    return sala(mix(1.3, (0, 1, dobra(731645, .02, .24, [(0, .8), (.22, 1.5)], [(0, .6), (.2, 1), (.24, .3)])), (.02, 0, dobra(107782, .5, .22, [(0, .7), (.22, 1.3)])), (.2, 1, src('soco_ar1', .05, .5, .85)), (.21, 0, estalo(4, .9)), (.48, -1, volta(3, .4)), (.86, 0, estalo(0, .95)), (.9, -2, estalo(0, 1.05))), 1, .15)


@som('bazooka_acerta', -11.8)
def _():
    m = mix(1.5, (0, 1, luva(3, .75)), (.015, 1, luva(0, .8)), (0, 1, src('soco_l2', .08, 1, .8)), (0, 1, boom(.8, 150, 44, 11, 4.6, 3)), (0, 0, estalo(5, .7)), (.02, -2, src('joga2', .2, 1.3, 1, fo=.8)))
    return sala(reforca(m, 1.5, bate=[0]), 1.1, .17)


@som('bazooka_jet_solta', -13.5)
def _():
    # .06 puxa, .1 a onda de ar sai
    return sala(mix(1.2, (0, 0, estica(5, .08, 1.2, 2)), (0, 0, vapor(0, 1.1, 1)), (.09, 2, src('soco_ar2', .1, .7, 1)), (.1, 1, ponta(2, .8)), (.11, 1, ponta(0, .75)), (.12, 0, leva(361487, 18.6, .7, 1.2, [(0, 1), (.7, 0)])), (.5, -3, estalo(0, 1.1))), 1, .15)


@som('bazooka_jet_acerta', -10.5)
def _():
    m = mix(2.0, (0, 1, src('chute3', .06, .9, .8)), (.01, 1, luva(6, .7)), (0, 1, src(814053, 0, 3, 1.2, lo=40, fo=1.6)), (0, 2, grave(1.6, 44, 3, 3.2, .06)), (0, 0, ponta(1, .6)), (.02, 0, src('spellpush', .5, 1.6, .9, fo=1)), (.03, -2, vapor(9.2, 1.5, .8)))
    return sala(reforca(m, 2, bate=[0]), 1.3, .18)


@som('grizzly_solta', -12.5)
def _():
    # .45 as duas maos incham la atras, .22 voltam; acerta em .65. Depois murcham
    e = [(0, .2), (.42, .6), (.62, 1), (.9, 0)]
    return sala(mix(2.4, (0, 0, src(760346, 1.28, .5, .8, fo=.2)), (0, 1, dobra(717913, 35.2, .5, [(0, .8), (.46, .45)], [(0, .3), (.42, 1), (.5, .2)])), (.05, 0, dobra(869536, 16.4, .45, [(0, .45), (.45, .7)])), (.44, 1, leva('swing', 1.6, .6, .8, [(0, .4), (.2, 1), (.6, 0)])), (.44, 1, leva(361487, 18, .5, .55, [(0, .3), (.2, 1), (.5, 0)])),
                    (0, 0, ronco(.9, [(0, 38), (.64, 62), (.9, 44)], e, [(0, 5), (.9, 13)])), (1.0, -2, leva(326756, .24, 1.1, .7, [(0, .6), (.4, 1), (1.1, 0)])), (1.5, -3, estalo(0, .8)), (1.56, -4, estalo(0, .9))), 1.2, .16)


@som('grizzly_acerta', -9.2)
def _():
    m = mix(3.4, (0, 1, luva(4, .42)), (.015, 1, src('soco_l1', .03, 1, .5)), (0, 1, src('grav1', .5, 1.3, .8)), (0, 4, grave(2.6, 37, 3.2, 3.6, .05)), (.02, 1, src(145729, .8, 2.2, .7, fo=1.4, hi=1200)), (.03, 1, src('racha', .02, 3, .8, fo=1.6)), (.1, 0, src(655368, 2, 2.6, .85, fo=1.4)), *pedras(2.4, 14, -9, .2))
    return sala(reforca(m, 3.4, bate=[0]), 1.7, .19)


@som('leo_solta', -12.3)
def _():
    # .16 quica, .34 os bracos dobram no ar em tres juntas (uma pancada por dobra) e mergulham; acerta em .5
    j3 = [(.2 + .085 * i, 0, estalo([0, 4, 2][i], .8 + .1 * i)) for i in range(3)] + [(.2 + .085 * i, -3, haki(.4, 1.1 + .12 * i)) for i in range(3)]
    e = [(0, .3), (.45, 1), (.7, 0)]
    return sala(mix(2.1, (0, 0, boing(5, .6)), (0, 0, boom(.4, 100, 48, 13, 7)), (.14, 1, dobra(731645, 9.12, .4, [(0, .7), (.2, 1), (.36, 1.4)])), *j3, (.1, 1, leva(361487, 18, .7, .65, e)), (0, -2, vapor(.02, 1.3, .8)), (.72, -2, volta(1, .45, 1, .5)), (1.12, -1, estalo(0, .8))), 1.2, .16)


@som('leo_acerta', -8.9)
def _():
    m = mix(3.4, (0, 2, src('chute_l', .3, 1, .55)), (.012, 1, src('bate6', 0, 1, .55)), (0, 1, haki(1.2, .66)), (0, 4, grave(2.8, 35, 3.3, 3.7, .05)), (.01, 1, src('monstro', 0, 1.4, .7, fo=.7)), (.02, 1, src(132929, .02, 3.2, .8, fo=2)), (.02, 0, src('launch', .2, 2.6, .7, fo=1.6)), *pedras(2, 10, -10, .2))
    return sala(reforca(m, 4, bate=[0]), 1.8, .2)


@som('palma_solta', -13)
def _():
    # .34 os bracos abrem dos lados do alvo, .12 fecham; a palma bate em .45. Depois eles voltam moles
    return sala(mix(2.2, (0, 1, dobra(869536, 5.04, .4, [(0, .4), (.34, .85), (.4, .7)], [(0, .4), (.3, 1), (.4, .3)])), (0, 0, dobra(757243, 5, .36, [(0, .5), (.34, .9)], [(0, .4), (.3, 1), (.36, 0)])), (0, 0, dobra(717913, 35.2, .4, [(0, .5), (.4, .9)])), (.32, 1, src('swing', 1.7, .4, 1.1)), (.33, 1, leva(361487, 18, .3, .7, [(0, .4), (.12, 1), (.3, 0)])),
                    (.96, -2, dobra(869536, 16.4, .6, [(0, .8), (.3, .5), (.6, .4)], [(0, .8), (.6, .2)])), (1.4, -2, estalo(2, .75))), 1.2, .16)


@som('palma_acerta', -8.4)
def _():
    # a palma: o tapa mais alto do mundo, e o chao quica
    m = mix(4.2, (0, 3, src(211094, .62, 3, .62, fo=1.6)), (0, 2, src(244568, 0, 1.4, .6)), (.008, 1, src(561092, 0, .8, .5)), (0, 3, grave(2.2, 35, 3.4, 3.7, .04)), (0, 1, src('canhao2', 0, 1.6, .75, fo=1.2)), (.04, 3, boing(5, .38)), (.1, 4, boing(1, .5, 2)), (.02, -3, src(688793, 0, 3.4, .5)), (.35, 2, boing(1, .6, 1.6)), (.5, 7, boing(0, .75)), (.5, 3, boing(2, .65)), (.5, 3, src(833467, 21.36, .8, .65, fo=.4)), (.75, 0, boing(1, .72, 1.4)))
    return sala(reforca(m, 3.6, bate=[0]), 2.1, .22)


# ==================================================================================================== V, um por Gear

@som('rifle_solta', -13.5)
def _():
    # o braco torcido desenrola como broca: acerta em .15 e continua girando ate .35
    return sala(mix(1.3, (0, 1, dobra(676001, .84, .4, [(0, .9), (.4, 1.6)], [(0, 1), (.15, .9), (.4, 0)])), (0, 1, leva(195063, 3.0, .5, .5, [(0, .5), (.12, 1), (.35, .6), (.5, 0)], hi=2600)), (0, 0, estica(3, .15, .9, 1.8)), (0, 0, src('soco_ar1', .05, .5, .95)), *[(.03 * i, -5, estalo(1, .9 + .06 * i)) for i in range(8)], (.38, 0, volta(0)), (.8, -6, estalo(0, 1)), (.8, -1, estalo(3, .8)), (.8, -8, luva(1, 1.1))), 1, .15)


@som('rifle_acerta', -10.8)
def _():
    # entra girando
    m = mix(1.8, (0, 1, luva(3, .7)), (0, 1, src('chute_m', 0, .5, .65)), (0, 2, grave(1.4, 46, 3, 3.2, .06)), (0, 0, leva(195063, 3.1, .5, .38, [(0, 1), (.22, .7), (.5, 0)], hi=2200)), (0, 0, dobra(676001, 5.44, .4, [(0, 1), (.4, .5)], [(0, 1), (.4, 0)])), (.02, -1, src('joga1', .5, .7, .8)), (.03, -2, src(554148, .02, 1.2, 1, fo=.8)))
    return sala(reforca(m, 1.8, bate=[0]), 1.2, .17)


@som('mergulho_some', -13)
def _():
    # sumiu num estouro de ar; .24 cai de cabeca pra baixo, .3 no chao
    return sala(mix(1.0, (0, 2, ponta(3, .8)), (0, 1, src('soco_ar2', .1, .6, 1)), (0, 1, src('passo', 0, .7, .8)), (0, 0, vapor(0, 1, 1)), (.02, 0, src(398213, 0, .7, 1.2, fo=.4)), (.22, 1, dobra(361487, 18.5, .22, [(0, 1.2), (.22, .7)], [(0, .3), (.1, 1), (.22, 0)]))), 1, .15)


@som('mergulho_acerta', -9.2)
def _():
    m = mix(3.0, (0, 1, src('chute', .44, .8, .55)), (0, 1, luva(0, .55)), (0, 1, src(522099, 0, 1.2, .65)), (0, 4, grave(2.4, 39, 3.2, 3.5, .05)), (.01, 0, ponta(1, .5)), (.02, 1, src('predio1', 10.0, 1.2, .7, fo=.8)), (.03, 1, src('casa2', 0, 1.6, .6, fo=1)), (.05, -1, vapor(9.2, 2, .75)), *pedras(2.2, 13, -9, .15))
    return sala(reforca(m, 3.4, bate=[0]), 1.6, .19)


@som('mergulho_volta', -15)
def _():
    # a cambalhota, .5 s, e cai em pe
    return sala(mix(1.2, (0, 0, src('manto', 0, .8, 1.1)), (0, 0, src('soco_ar1', .05, .5, .8)), (.22, -4, src('manto', 0, .5, 1.3)), (.48, 1, src('passo', 0, .7, .95)), (.48, 0, boom(.35, 120, 54, 15, 9)), (.5, -2, vapor(10, .7, 1))), .9, .14)


@som('fusen_enche', -12.5)
def _():
    # .24 vira balao, segura rangendo ate 1.25 e esvazia em .25
    m = mix(2.2, (0, 1, src(760346, 1.28, .5, .9, fo=.2)), (0, 1, dobra(869536, 16.4, .32, [(0, .45), (.24, 1), (.32, .8)])), (.2, 1, src(833467, 19.66, .8, .5, fo=.4)), (.2, 1, boom(.8, 110, 42, 10, 4.4, 3)), (.24, -4, dobra(869536, .5, 1.0, [(0, .6), (.3, .75), (.6, .55), (1, .7)], [(0, .6), (.5, .8), (1, .5)])),
            (1.24, 1, src(878065, 3.8, .9, 1, fo=.4)), (1.24, 0, leva(765811, .05, .6, .9, [(0, 1), (.6, 0)])), (1.65, -2, estalo(0, 1)))
    return sala(m, 1.1, .16)


def devolve(k):
    # afunda na barriga e volta pro dono, com juros
    m = mix(1.8, (0, 1, src(833467, [21.36, 20.92][k], .8, [.55, .5][k], fo=.4)), (0, 1, boing([1, 5][k], [.6, .5][k], 1.6)), (0, 1, boom(.7, 120, 44, 10, 4.6, 3)), (.12, 1, estalo([4, 2][k], .7)), (.12, 0, src('soco_ar2', .1, .7, 1)), (.13, 0, ponta(2, .8)))
    return sala(reforca(m, 1.5, bate=[0]), 1.2, .17)


for _k in range(2):
    som(f'fusen_devolve_{_k + 1}', -11.5)(lambda k=_k: devolve(k))


@som('king_solta', -11)
def _():
    m = mix(2.0, (0, 2, estalo(0, .5)), (0, 1, src('shotgun', 0, 1.2, .6, hi=3000, fo=.8)), (0, 1, haki(1, .8)), (0, 1, ponta(1, .55)), (0, 1, boom(1, 140, 38, 10, 3.6, 3)), (.02, 0, vapor(.02, 1.6, .65)), (.3, -2, volta(1, .6, .8, .4)), (.85, 0, estalo(0, .65)), (.85, -3, haki(.6, 1)))
    return sala(reforca(m, 2, bate=[0]), 1.3, .17)


@som('king_acerta', -7.9)
def _():
    # o maior soco dele: o ar abre ate o horizonte
    m = mix(6.0, (0, 2, src('socao', 0, 1.3, .45)), (0, 1, haki(1.6, .5)), (0, 1, src('soco3', 0, 1, .42)), (0, 5, grave(4.6, 31, 3.5, 3.9, .04)), (.01, 2, src(814054, .1, 6, .8, lo=25, fo=3.4)), (.02, 1, src('grande2', .1, 4.8, .8, fo=4)), (.04, 0, src(845932, .1, 5, .75, fo=4.4)), (.1, -3, src('predio2', .1, 5, .8, fo=4)), (.5, -5, src(222521, 2.4, 4.6, .8, fi=.3, fo=2.6)), *pedras(3.6, 18, -10, .4))
    return sala(reforca(m, 4.6, bate=[0]), 2.6, .23)


@som('raio_pega', -11.5)
def _():
    # 0 o raio cai na mao, .16 a .62 o braco volta e ele vira borracha, .62 a 1 mole na mao, 1 arremessa, 1.15 acerta
    e = [(0, 1), (.5, .5), (1.15, .8), (1.5, 0)]
    m = mix(1.7, (0, 2, src(721072, .8, 1.8, .95, fo=1.2)), (0, 1, src('raio1', .02, 1.2, .8, fo=.6)), (0, 1, boom(.9, 140, 40, 10, 4, 3)), (0, -2, leva(871766, 7.6, 1.5, .85, e)), (0, -4, leva(675760, 8.4, 1.5, .7, e, hi=5000)), (.16, 1, dobra(869536, 16.4, .48, [(0, 1.3), (.46, .5)], [(0, .6), (.4, 1), (.48, .4)])), (.16, 0, dobra(757243, 5, .5, [(0, 1.3), (.5, .55)], [(0, .5), (.5, 1)])),
            (.62, 0, boing(1, .75, .5)), (.74, 0, boing(1, .85, .45)), (.86, 0, boing(1, .95, .4)), (.62, -5, src('choque2', 0, .5, .8)), (.86, -5, src('choque1', .03, .5, .9)), (1.0, 1, src('swing', 1.7, .4, 1)), (1.0, 1, ponta(0, .7)), (1.0, 0, estica(3, .16, .9, 1.8)))
    return sala(reforca(m, 1.5, bate=[0]), 1.6, .2)


@som('raio_acerta', -7.9)
def _():
    # o trovao inteiro de uma vez; os galhos correm pelo chao .55 s e o alvo pula em .8
    m = mix(6.0, (0, 2, src(840628, .62, 5, .85, fo=3)), (0, 2, src(574412, 2.4, 6, .8, fo=3.6)), (0, 5, grave(4.2, 32, 3.5, 3.9, .04)), (0, 1, src('raio4', .1, 2.9, .75, fo=1.6)), (0, 0, src('exp1', 0, 3.4, .7, fo=2)), (.03, 4, boing(5, .4)), (.06, 4, boing(1, .5, 2)), (.02, 0, leva(871766, 7.9, 1.2, .8, [(0, 1), (.55, .5), (1.2, 0)])), *[(.08 + .1 * i, -3 - i % 2, src(['choque1', 'choque2', 'raio2'][i % 3], .03, .5, .8 + .07 * i)) for i in range(6)],
            (.8, 7, boing(0, .75)), (.8, 4, boing(2, .65)), (.8, 3, src(833467, 21.36, .8, .65, fo=.4)))
    return sala(reforca(m, 4.4, bate=[0]), 2.6, .24)


# ====================================================================================================

if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = SONS, EMENDA
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/luffy')
    os.makedirs(j.PASTA, exist_ok=True)
    with Pool() as p:
        for r in p.imap(j.salva, sys.argv[1:] or list(SONS)):
            print(r, flush=True)
