#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Hashirama, o chefe final (sounds/hashirama/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do Stark) +
graves sintetizados. As ferramentas sao as de gilgamesh_sounds.py, jinwoo_sounds.py e luffy_sounds.py.

Uso: python3 tools/sounds/hashirama_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em hashirama_fontes.md.

A voz dele e a MADEIRA VIVA: fibra torcendo, casco de navio rangendo, tronco rachando, raiz saindo da terra. O estouro nunca e bomba, e
arvore quebrando e chao abrindo. Dragao, golem e Buda sao a mesma madeira em tres tamanhos: o dragao range e ruge com leao de verdade por
dentro, o golem e tora batendo em tora, o Buda e sino de templo e tambor.
SEM VOZ e sem coro (Stark, 30/12: "tem uma voz no shift z dele"): nem gravacao de gente, nem `coro`, nem rugido feito por ator.
Nos golpes grandes a carga corta um instante antes da pancada (corta). Os tempos sao os do codigo (ticks / 20).
"""
import os
import sys

import numpy as np
from scipy import signal

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from gilgamesh_sounds import SR, boom, curve, mix, ronco, sala, src
from jinwoo_sounds import R, grave, leva, pedras, reforca
from luffy_sounds import dobra

SONS = {}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


def serie(nome, alvo, n):
    """n variacoes do mesmo som: nome_1, nome_2..."""
    def deco(f):
        for k in range(n):
            SONS[f'{nome}_{k + 1}'] = (lambda k=k: f(k), alvo, {})
        return f
    return deco


def sobe(d, de=.15, meio=.5):
    return [(0, de), (.45 * d, meio), (d, 1)]


def firme(d, entra=.1, sai=.6):
    return [(0, 0), (entra, 1), (max(entra, d - sai), .9), (d, 0)]


def cai(d, pico=.03):
    return [(0, .3), (pico, 1), (.4 * d, .45), (d, 0)]


def corta(x, t, some=.04):
    """Em t tudo para; a sala vem depois e continua."""
    e = np.ones(len(x))
    i, k = int(t * SR), int(some * SR)
    e[i:] = 0
    e[i - k:i] = np.cos(np.linspace(0, np.pi / 2, k)) ** 2
    return x * e


def desenha(x, *pts):
    """Volume em dB por pontos (t, dB): a pancada chega inteira e o resto abre espaco."""
    return x * 10 ** (curve(len(x) / SR + .01, pts)[:len(x)] / 20)


def clareia(x, teto=.5):
    """Grave demais some em caixinha e come o volume do resto: baixa so o que esta sob 90 Hz ate ele ser no maximo `teto` da energia."""
    low = signal.sosfiltfilt(signal.butter(2, 90, 'lp', fs=SR, output='sos'), x)
    fr = np.fft.rfftfreq(len(x), 1 / SR)
    for q in np.arange(0, 1, .05):
        y = x - q * low
        X = np.abs(np.fft.rfft(y)) ** 2
        if X[fr < 90].sum() < teto * X.sum():
            break
    return y


def soma(*xs):
    n = min(len(x) for x in xs)
    return sum(x[:n] for x in xs)


# ---------- materia ----------

def range_(d, env, vel=((0, .8),), i=452106, a=2.2):
    """Madeira grossa torcendo devagar: casco de navio. A velocidade desenha o esforco."""
    v = [(t, q) for t, q in vel]
    if len(v) == 1:
        v = [(0, v[0][1]), (d, v[0][1])]
    return dobra(i, a, d, v, env, lo=55)


def fibra(d, env, sp=.8, a=30.6):
    """Fibra fina se torcendo: o que se ouve em caixinha."""
    return leva(629942, a, d, sp, env, lo=120)


ESTALOS = [(183453, .08, .55), (183452, .17, .7), (183450, .12, .6), (452109, .42, .6), (183452, 1.42, .6), (183453, .98, .5), (164472, .12, .4), (183450, 1.42, .6), (630400, 1.4, .6)]


def estalo(k, sp=.75, fo=.3):
    """Um tronco rachando, um de cada vez, nunca o mesmo seguido."""
    i, a, d = ESTALOS[k % len(ESTALOS)]
    return src(i, a, d, sp, fo=fo)


def estalos(d, n, ganho, t0=0.0, curva=1.0, sp=.7, cresce=0.0, k0=0):
    c = []
    for i in range(n):
        u = (i + .8 * R()) / n
        c.append((t0 + d * u ** curva, ganho - 4 * R() + cresce * u, estalo(k0 + i * 2 + int(2 * R()), sp * (.8 + .4 * R()))))
    return c


def casca(d, env, sp=.75, a=9.0):
    """Casca se abrindo e raiz se arrancando: o crescimento."""
    return soma(leva(558380, a + 34.8, d, sp, env, lo=90, hi=7000), .8 * leva(530270, 4.8, min(d, 5.5 / sp), sp, env, hi=6500) if d * sp < 5.5 else leva(530270, 8.8, d, sp, env, hi=6500))


def terra(d, env, sp=.8, a=6.0):
    return soma(leva(702903, a, d, sp, env), .7 * leva(222521, .4 + .3 * R(), min(d, 11.5 / sp), sp, env)) if d * sp < 11 else leva(702903, a, d, sp, env)


def folhas(d, env, sp=.9, a=15.4):
    return leva(631406, a, d, sp, env, lo=180, hi=9000)


def brota(d, env, a=9.0, sp=.8):
    """Uma arvore inteira nascendo em segundos: casca, fibra torcendo e o rangido subindo de tom."""
    p = [(0, .55 * sp / .8), (d, 1.25 * sp / .8)]
    return soma(casca(d, env, sp, a), .9 * range_(d, env, p, a=2.2 + a % 5), .7 * fibra(d, env, sp, 29.2 + (a % 3)))


def tora(k=0, sp=.8, fo=.6):
    """Tora batendo: ariete em portao."""
    i, a, d = [(675969, 2.2, 1.2), (675969, 3.75, 1.2), (452609, .02, 1), (675970, 1.22, 1.6), (795633, .42, 1.6), (675969, 6.85, 1.2), (550918, .72, 1.6)][k % 7]
    return src(i, a, d, sp, fo=fo)


def voa(k=0, sp=.9):
    """Lasca voltando pro chao."""
    i, a, d = [(554128, 2.85, 1.2), (554128, 6.0, 1.4), (521675, 3.18, .7), (575904, 1.75, .9), (554128, 12.2, 1.4), (669456, 0, 1)][k % 5]
    return src(i, a, d, sp, fo=.4)


def lascas(d, n, ganho, t0=0.0, curva=1.0, sp=.95):
    return [(t0 + d * ((i + R()) / n) ** curva, ganho - 6 * R(), voa(int(5 * R()), sp * (.8 + .5 * R()))) for i in range(n)]


def leao(d, env, vel=((0, .6), (1, .5)), a=11.45):
    """Bicho de verdade, grave: o peito do dragao e do golem."""
    v = [(t * d, q) for t, q in vel]
    return dobra(559600, a, d, v, env, lo=110, hi=6500)


def ruge(d, env, vel, madeira=0.0, a=11.45, b=4.6):
    """A madeira que ruge: o leao manda, inteiro e um pouco mais cheio, e o rangido do casco abre e fecha com o mesmo folego por baixo."""
    x = leao(d, env, vel, a)
    x = x / np.abs(x).max()
    x = .6 * x + .5 * np.tanh(3 * x)
    y = dobra(452106, b, d, [(q * d, 1.1 * v) for q, v in vel], env, lo=90, hi=2500)
    n = min(len(x), len(y))
    return x[:n] / np.abs(x).max() + g.db(madeira - 12) * y[:n] / (np.abs(y).max() + 1e-9)


def sino(d, sp=.7, a=0.0):
    """Bonsho, o sino grande de templo."""
    return src(397352, a, d * sp + .2, sp, fo=.6 * d)


def tambor(k=0, sp=.7):
    i, a, d = [(486140, 0, .58), (486141, 0, .44), (486141, .45, .44)][k % 3]
    return src(i, a, d, sp, fo=.3)


# ==================================================================================================== Z: Floresta Profunda

@som('z_selo', -13.5)
def _():
    # 0 a .65 s: as maos fecham, a raiz corre embaixo do pe e a madeira range presa
    d = .68
    e = sobe(d, .3)
    m = mix(d, (0, 1, tora(4, 1.1, .4)), (0, 0, boom(.6, 120, 44, 11, 5, 3)), (0, 1, terra(d, e, .75, 3)), (0, 1, range_(d, e, ((0, .5), (d, 1.0)), a=4.4)), (.05, 0, src(594401, .3, .6, .7, fo=.1)), *estalos(.5, 4, -6, .1, cresce=4))
    return sala(corta(m, d - .06, .04), 1.2, .19)


@som('z_floresta', -8)
def _():
    # .65 s: a palma desce e trinta e quatro arvores rasgam o chao, de perto pra longe, em 1.6 s. Depois a mata se assenta
    d = 6.4
    e = [(0, .5), (.15, 1), (1.5, .85), (2.3, .3), (3.6, 0)]
    q = [(494071, 4.7, 2.6), (139952, .8, 2.6), (670300, 5.95, 1.6), (811116, .6, 2.4), (867720, 4.35, 1.6), (150203, 25.0, 2.4), (885067, 7.03, 2.4)]
    m = mix(d, (0, 3, tora(0, .6, 1)), (0, 3, src(645349, .25, 1, .5, fo=.8)), (0, 6, grave(3.2, 34, 3.4, 3.8, .05)), (0, 2, src(675967, 15.75, 3, .7, fo=2)), (0, 2, brota(3.6, e, 9, .75)), (.03, 2, terra(2.6, cai(2.6, .2), .75, 9)),
            *[(.08 + 1.45 * (i / 7) ** .9, 1 - .55 * i, src(k, a, c, .68 + .03 * (i % 3), fo=1.2)) for i, (k, a, c) in enumerate(q)], *[(.08 + .17 * i, -3 - .5 * i, boom(.6, 130 - 5 * i, 40, 12, 6, 3)) for i in range(8)],
            *estalos(1.7, 17, -3, .05, .9), (.5, 0, folhas(5.6, [(0, 0), (.8, .8), (1.8, 1), (5.6, 0)], .8, 15)), (1.8, -4, range_(4, [(0, 0), (.6, 1), (4, 0)], ((0, .6), (4, .42)), a=8)), *lascas(3.2, 14, -9, .8, 1.2))
    return desenha(sala(reforca(m, 3.2), 2.4, .22), (0, 0), (.6, 0), (1.7, -2.5), (2.6, -8), (5, -13), (10, -18))


@serie('z_arvore', -13, 4)
def _(k):
    # um tronco que sobe do seu lado
    i, a, c = [(139952, .8, 2), (550918, .72, 1.6), (494071, 4.7, 2), (885067, 7.03, 2)][k]
    d = 1.7
    m = mix(d, (0, 2, src(i, a, c, .72, fo=1)), (0, 1, estalo(k, .6, .4)), (0, 0, brota(1.3, cai(1.3, .1), 9 + 1.3 * k, .85)), (0, 1, boom(.6, 130, 44, 12, 6, 3)), (.3, -4, folhas(1.4, cai(1.4, .3), .9, 15 + k)))
    return sala(m, 1.5, .19)


@serie('z_pega', -11, 2)
def _(k):
    # o tronco pega alguem e joga pro alto
    m = mix(1.1, (0, 2, tora([1, 5][k], .85, .5)), (0, 1, src(['chutao', 'soco_l2'][k], 0, .9, .75, fo=.5)), (0, 3, grave(.9, 48, 3, 3.4, .07)), (.01, 1, estalo(3 + 3 * k, .8)), *lascas(.7, 5, -6, .06))
    return sala(reforca(m, 1.4, bate=[0]), 1.1, .17)


# ==================================================================================================== X: Mar de Estacas

@som('x_selo', -14)
def _():
    # 0 a .35 s
    d = .38
    e = sobe(d, .4)
    m = mix(d, (0, 1, tora(4, 1.25, .3)), (0, 1, range_(d, e, ((0, .7), (d, 1.3)), a=6.6)), (0, 0, terra(d, e, .9, 4)), (.02, -1, src(387083, .1, .3, .7, fo=.05)))
    return sala(corta(m, d - .05, .03), 1, .18)


@som('x_corre', -10.8)
def _():
    # .35 a 2.1 s: a palma, e a onda corre quarenta e seis blocos por baixo do chao
    d = 2.6
    e = [(0, .8), (.3, 1), (1.6, .8), (d, 0)]
    m = mix(d, (0, 3, tora(3, .7, .9)), (0, 3, grave(1.6, 42, 3.2, 3.6, .07)), (0, 1, estalo(0, .6, .5)), (0, 2, terra(d, e, .95, 12)), (.05, 1, leva(707535, .9, min(d - .05, 2.4), 1.0, e[:3] + [(2.5, 0)], lo=50)), (.1, 1, casca(d - .1, e, .95, 12)), (0, 0, ronco(d, [(0, 44), (1.8, 66), (d, 50)], e, 17)), *pedras(1.7, 12, -8, .1))
    return desenha(sala(reforca(m, 1.8), 1.4, .18), (0, 0), (.3, -1), (1.7, -4), (4, -10))


@serie('x_fila', -14.5, 5)
def _(k):
    # uma fileira de estacas fura o chao: quinze em 1.4 s, cada uma curta e seca
    i, a, c = [(183453, .08, .5), (183452, .17, .7), (630400, 1.4, .6), (183450, 1.42, .6), (183453, .98, .5)][k]
    m = mix(.55, (0, 1, src(i, a, c, .62 + .04 * k, fo=.3)), (0, 0, tora(k, 1.0 + .05 * k, .35)), (0, 0, boom(.35, 170 - 8 * k, 54, 16, 9, 3)), (0, -1, casca(.4, cai(.4, .05), 1.1, 9 + 4 * k)), (.02, -5, src(['swing', 'soco_ar1'][k % 2], .02, .4, .8, fo=.2)))
    return sala(m, .7, .14)


@serie('x_pega', -11.2, 2)
def _(k):
    # a estaca acerta
    m = mix(.9, (0, 2, src([534956, 205938][k], 0, .6, .7, fo=.4)), (0, 1, tora([5, 0][k], 1, .4)), (0, 1, src(['bate4', 'soco2'][k], 0, .7, .8, fo=.4)), (0, 3, grave(.8, 50, 3, 3.4, .07)), (.01, 0, estalo(4 + k, .9)), *lascas(.5, 3, -7, .06))
    return sala(reforca(m, 1.4, bate=[0]), .9, .16)


@som('x_flor', -8.4)
def _():
    # 2.3 s: onze estacas gigantes fecham num ponto. Chegam quase juntas, a ultima e a do meio
    m = mix(3.6, *[(.012 * i, -1 - .4 * i, estalo(i, .55 + .03 * i, .5)) for i in range(5)], (0, 3, src(494071, 4.72, 2.4, .62, fo=1.4)), (0, 5, grave(2.4, 38, 3.4, 3.8, .05)), (.03, 3, tora(3, .6, 1.2)), (.03, 2, src(675967, 17.2, 2.4, .7, fo=1.6)), (.06, 2, tora(0, .55, 1)), (.05, 1, brota(1.3, cai(1.3, .06), 11, 1)),
            (.05, 0, terra(2.2, cai(2.2, .1), .7, 14)), (.9, -4, range_(2.4, [(0, 0), (.3, 1), (2.4, 0)], ((0, .7), (2.4, .4)), a=12.4)), *lascas(2.2, 13, -7, .15, 1.2), *pedras(1.6, 7, -10, .2))
    return desenha(sala(reforca(m, 2.8), 1.9, .2), (0, 0), (.4, 0), (1.3, -7), (5, -13))


@som('x_ponta', -11.5)
def _():
    # a versao pequena do fim
    m = mix(1.5, (0, 2, estalo(1, .65, .5)), (0, 2, tora(1, .8, .6)), (0, 3, grave(1.1, 46, 3.2, 3.5, .06)), (.02, 1, estalo(5, .7)), (0, 0, brota(.8, cai(.8, .05), 14, 1)), *lascas(.9, 7, -7, .08))
    return sala(reforca(m, 1.6), 1.2, .17)


# ==================================================================================================== C: Prisao Gigante

@som('c_racha', -12.5)
def _():
    # 0 a .9 s: um quadrado racha no chao em volta do alvo, dos cantos pro meio
    d = .92
    e = sobe(d, .35)
    m = mix(d, (0, 1, src('racha', .02, 1.4, .85, fo=.7)), (0, 1, terra(d, e, .8, 5)), (.05, 0, range_(d - .05, sobe(d - .05), ((0, .45), (d, .95)), a=12.4)), *[(.05 + .2 * i, -2 + i, src(157804, [.1, 1.2, 2.3, 3.1][i], .7, .8, fo=.3)) for i in range(4)], *estalos(.7, 5, -6, .15, cresce=4))
    return sala(corta(m, d - .06, .04), 1.3, .19)


@som('c_torre', -8.6)
def _():
    # .9 s: a torre sobe trinta e tres blocos em .6 s, viga por viga, e o telhado fecha em cima
    d = 3.0
    e = [(0, 1), (.55, .8), (.9, .2), (1.6, 0)]
    m = mix(d, (0, 3, src(675967, 15.75, 2.4, .8, fo=1.4)), (0, 2, brota(1.6, e, 10, 1.1)), (0, 4, grave(1.8, 40, 3.2, 3.6, .07)), *[(.045 * i, -4 + .25 * i, tora(i, .75 + .035 * i, .3)) for i in range(13)], *estalos(.6, 8, -4), (.6, 4, tora(3, .55, 1.4)), (.6, 5, grave(1.8, 35, 3, 3.8, .06)), (.6, 2, src(452609, .02, 1, .55, fo=.7)), (.61, 1, src('parede', 0, 1.6, .6, fo=1)), *lascas(1.3, 7, -10, .7))
    return desenha(sala(reforca(m, 2.4), 2.4, .24), (0, -2), (.58, -3.5), (.6, 0), (1.1, -3), (3, -11), (7, -16))


@som('c_range', -17)
def _():
    # os tres segundos la dentro: a madeira apertando, cada vez mais, e um respiro
    d = 2.35
    e = [(0, 0), (.4, .3), (1.4, .6), (d, 1)]
    m = mix(d, (0, 1, range_(d, e, ((0, .5), (d, .95)), a=2.3)), (0, 0, fibra(d, e, .7, 37.7)), (0, -1, range_(d, e, ((0, .4), (d, .7)), 218163, 14.6)), (0, 0, ronco(d, [(0, 36), (d, 62)], e, [(0, 4), (d, 15)])), *estalos(d - .3, 7, -8, .2, .8, cresce=6))
    return sala(corta(m, d - .08, .05), 1.8, .26)


@serie('c_murro', -12.6, 3)
def _(k):
    # alguem soca a grade: cada murro abre mais
    m = mix(.9, (0, 2, tora([2, 0, 5][k], [1.05, .95, .85][k], .45)), (0, 0, src(['soco1', 'soco2', 'soco3'][k], 0, .5, .8, fo=.3)), (.01, -3 + 2 * k, estalo(2 * k, .9 - .08 * k)), (0, 1, boom(.4, 160, 56, 15, 8, 3)), *lascas(.4, 1 + 2 * k, -8, .06))
    return sala(m, 1.1, .2)


@som('c_arromba', -9.6)
def _():
    # o terceiro: a grade cede
    m = mix(2.0, (0, 3, src(794523, 0, .9, .7, fo=.5)), (0, 2, tora(3, .75, .8)), (0, 2, src(487142, 3.62, 1.6, .85, fo=1)), (0, 4, grave(1.4, 42, 3.2, 3.6, .06)), (.02, 1, estalo(0, .6, .5)), *lascas(1.4, 11, -5, .08))
    return sala(reforca(m, 2), 1.4, .18)


@som('c_estacas', -8.6)
def _():
    # 3.9 s: as estacas fecham por dentro, abafadas pela torre
    m = mix(2.4, *[(.03 * i, -1, estalo(i + 1, .6, .4)) for i in range(4)], (0, 3, tora(1, .65, .9)), (.02, 2, src(139952, 1.32, 1.6, .75, fo=1)), (0, 5, grave(1.8, 40, 3.4, 3.7, .06)), (.04, 1, brota(.8, cai(.8, .04), 13, 1.1)), (.04, 1, src('soco_l2', 0, 1.1, .6, fo=.7)), *lascas(1.2, 7, -8, .15))
    return desenha(sala(reforca(m, 2.4, bate=[0]), 1.9, .24), (0, 0), (9, 0))


@som('c_cai', -8.8)
def _():
    # 5.2 s: a torre inteira desaba, do telhado pra baixo
    d = 4.6
    m = mix(d, (0, 0, range_(.9, [(0, .6), (.6, 1), (.9, 0)], ((0, .9), (.9, .5)), a=17.3 - 12.7)), (.05, 1, estalo(1, .55, .5)), (.25, 3, src(487142, .3, 5.4, .82, fo=2.4)), (.35, 2, src(811116, .6, 7, .75, fo=4)), (.3, 5, grave(2.6, 35, 3, 3.7, .06)), (.5, 1, src('casa1', 0, 3, .8, fo=2)), (.9, 1, tora(3, .55, 1.2)), (1.5, 0, tora(0, .6, 1)), *lascas(3, 20, -5, .5, 1.2))
    return desenha(sala(reforca(m, 2.4), 1.9, .2), (0, -3), (.3, 0), (1.6, -3), (3.4, -9), (8, -14))


@som('c_fecha', -11)
def _():
    # a prisao pequena fecha
    m = mix(1.5, (0, 2, tora(0, .8, .6)), (.05, 2, tora(2, .75, .5)), (0, 3, grave(1.1, 46, 3, 3.5, .07)), (0, 0, brota(.7, cai(.7, .05), 12, 1.1)), *estalos(.3, 4, -4), (.3, -4, range_(1.1, [(0, 0), (.2, 1), (1.1, 0)], ((0, .8), (1.1, .5)), a=8)))
    return sala(reforca(m, 1.4), 1.3, .19)


# ==================================================================================================== B: Lanca Ramificada

@som('b_braco', -13.5)
def _():
    # 0 a .55 s: o braco vira madeira. Fibra fina enrolando, bem perto
    d = .57
    e = sobe(d, .35, .7)
    m = mix(d, (0, 1, dobra(629942, 31.6, d, [(0, .9), (d, 1.8)], e, lo=150)), (0, 1, range_(d, e, ((0, .9), (d, 1.7)), a=12.4)), (0, 0, casca(d, e, 1.2, 11)), (0, -2, src(594401, .85, .5, .9, fo=.1)), *estalos(.42, 5, -6, .06, sp=1.1, cresce=4))
    return sala(corta(m, d - .06, .03), .9, .15)


@som('b_lanca', -10.8)
def _():
    # .55 s: o tronco sai da mao, abre em seis e fecha .4 s depois. Uma chicotada de madeira
    d = .5
    e = [(0, 1), (.2, .8), (d, .6)]
    m = mix(d, (0, 2, estalo(3, .7, .35)), (0, 1, src('chicotada5', .06, .6, .65, fo=.3)), (0, 2, brota(d, e, 14, 1.35)), (0, 1, boom(.5, 150, 50, 13, 6, 3)), (0, 0, src('joga1', 0, .6, .75, fo=.3)), *[(.16 + .03 * i, -4 + .6 * i, estalo(i, 1.05 + .05 * i, .2)) for i in range(6)])
    return sala(m, 1, .16)


@som('b_crava', -9.2)
def _():
    # .95 s: os seis galhos fecham no corpo
    m = mix(1.6, *[(.014 * i, 1 - .7 * i, src([534956, 205938][i % 2], 0, .5, .62 + .05 * i, fo=.3)) for i in range(5)], (0, 2, src('espadao', .06, .9, .6, fo=.6)), (0, 2, tora(5, .8, .6)), (0, 4, grave(1.2, 44, 3.2, 3.6, .07)), (.03, 1, estalo(1, .8)), (.12, -2, range_(1.2, [(0, .4), (.15, 1), (1.2, 0)], ((0, 1), (1.2, .5)), a=6.6)), *lascas(.8, 4, -9, .12))
    return desenha(sala(reforca(m, 2, bate=[0]), 1.2, .17), (0, 0), (9, 0))


@som('b_erra', -12.2)
def _():
    # os galhos fecham no chao
    m = mix(1.4, (0, 2, tora(6, .85, .8)), (0, 1, estalo(5, .7)), (0, 1, boom(.7, 140, 44, 12, 5, 3)), (0, 0, src(353907, 4.98, 1, .8, fo=.6)), *lascas(.9, 6, -5, .06), *pedras(.8, 4, -9, .1))
    return sala(m, 1.1, .16)


# ==================================================================================================== Shift+Z: Mundo das Arvores Floridas

@som('sz_selo', -16)
def _():
    # 0 a .4 s
    d = .5
    m = mix(d, (0, 0, tora(4, 1.35, .3)), (.05, 0, folhas(.45, sobe(.45), 1, 3.6)), (0, 0, src(412416, 30.85, .8, .9, fo=.3)), (.05, -2, range_(.45, sobe(.45), ((0, .8), (.45, 1.3)), a=8)))
    return sala(m, 1.5, .24)


@som('sz_brota', -11)
def _():
    # .4 a 1.7 s: nove botoes gigantes sobem em raiz verde. Molhado, elastico, sem estouro
    d = 1.5
    e = [(0, .9), (.4, 1), (1.1, .6), (d, 0)]
    m = mix(d, (0, 2, src(353907, 6.9, 1.4, .7, fo=.8)), (0, 2, brota(d, e, 12, 1)), (0, 3, grave(1.2, 44, 2.6, 3.2, .08)), (0, 1, dobra(536187, 1, d, [(0, .6), (d, 1.5)], e)), *[(.05 + .09 * i, -3 - .3 * i, src(594401, [.9, .3, 1.8][i % 3], .5, .65 + .05 * i, fo=.3)) for i in range(9)], (0, 0, terra(1.1, cai(1.1, .1), .85, 8)), *estalos(1, 5, -10, .1))
    return desenha(sala(reforca(m, 1.4), 1.5, .2), (0, 0), (.5, -1), (1.3, -5), (4, -9))


@som('sz_abre', -13.5)
def _():
    # 1.7 s: petala por petala. Pano grosso se desdobrando, e uma taca de metal que canta la no fundo
    d = 3.2
    m = mix(d, *[(.05 + .085 * i, -2 - .25 * i, src(['manto', 538152, 538152][i % 3], 0, .8, [.75, .6, .75][i % 3] + .02 * i, fo=.4)) for i in range(13)], (0, -1, dobra(536187, 3, 1.3, [(0, .8), (1.3, .5)], cai(1.3, .3))), (.15, 1, src(616335, 0, 5, .75, fo=2.4)), (.4, -3, src(616335, 0, 5, 1.125, fo=2.2)), (.2, -3, src(378431, 8.42, 3.2, .75, fo=2)), (0, 1, boom(1.4, 90, 46, 7, 2.6, 2)))
    return sala(m, 2.6, .3)


@som('sz_polen', -21)
def _():
    # 2.7 a 9.2 s: o polen boia. Tacas longas que balancam devagar e areia finissima caindo. Da sono
    d = 7.2
    e = [(0, 0), (1.2, 1), (5.4, .9), (d, 0)]
    t = g.T(d)
    a, b = leva(616335, 1.5, d, .75, e), leva(616335, 2.2, d, .5, e)
    o = .7 + .3 * np.sin(2 * np.pi * .42 * t)
    m = mix(d, (0, 1, a * o[:len(a)]), (0, 0, b * o[::-1][:len(b)]), (0, -5, leva(542693, 11.3, d, .55, [(q, v * (.5 if i % 2 else 1)) for i, (q, v) in enumerate(e)], lo=1500, hi=7500)), (0, -4, folhas(d, e, .6, 14)), *[(.7 + 1.1 * i, -7, src(378431, [21.4, 25.05, 29.6, 33.55, 41.85][i], 3, .5, fo=1.6)) for i in range(5)])
    return sala(m, 3, .36)


@som('sz_dorme', -13)
def _():
    # quem respirou apaga: tudo escorrega pra baixo
    d = 1.5
    m = mix(d, (0, 1, dobra(616335, .0, d, [(0, 1.1), (d, .38)], cai(d, .04))), (0, 0, boom(1.3, 110, 30, 5, 2.4, 2.4)), (.1, -3, dobra(378431, 25.05, 1.2, [(0, .9), (1.2, .4)], cai(1.2, .05))), (.5, -1, src('cai', 0, .8, .7, fo=.5)))
    return sala(m, 2.4, .32)


@som('sz_estaca', -9)
def _():
    # .9 s depois: a estaca acorda ele
    m = mix(1.7, (0, 3, estalo(0, .6, .5)), (0, 2, tora(1, .75, .7)), (0, 2, src(534956, 0, .7, .6, fo=.4)), (0, 4, grave(1.3, 42, 3.4, 3.7, .06)), (0, 1, src('soco_l1', 0, .9, .7, fo=.5)), (.02, 1, brota(.7, cai(.7, .04), 10, 1.2)), *lascas(1, 7, -6, .1), *pedras(.8, 3, -10, .1))
    return desenha(sala(reforca(m, 2.2, bate=[0]), 1.4, .18), (0, 0), (9, 0))


@som('sz_murcha', -17)
def _():
    # 9.2 s: murcham e voltam pra terra
    d = 2.2
    e = [(0, .2), (.5, 1), (d, 0)]
    m = mix(d, (0, 0, folhas(d, e, .7, 9.6)), (0, 0, casca(d, e, .6, 14)), (0, 0, range_(d, e, ((0, .8), (d, .35)), a=8)), (0, -3, terra(d, e, .8, 16)), (.2, -5, dobra(616335, .6, 1.8, [(0, .7), (1.8, .4)], cai(1.8, .3))))
    return sala(m, 1.9, .24)


# ==================================================================================================== Shift+X: Cupula de Madeira

@som('sx_fecha', -10.6)
def _():
    # 0 a .28 s: costelas dos dois lados fecham por cima dele, uma de cada vez, e o casco tranca
    m = mix(1.4, *[(.024 * i, -4 + .3 * i, tora(i, .95 + .05 * i, .2)) for i in range(9)], (0, 2, brota(.45, [(0, 1), (.3, .9), (.45, 0)], 11, 1.4)), *estalos(.24, 5, -5, sp=.9), (.25, 4, tora(2, .7, .7)), (.25, 4, grave(1.0, 44, 3, 3.5, .07)), (.25, 1, src('parede', 0, 1, .75, fo=.7)), (.4, -5, range_(.9, cai(.9, .1), ((0, .8), (.9, .5)), a=6.6)))
    return sala(reforca(m, 1.4), 1.1, .17)


@som('sx_bate', -10.2)
def _():
    # o golpe morre no casco, e a madeira range por .4 s: e o aviso. Cala um nada antes
    d = .42
    e = [(0, .3), (.1, .8), (d, 1)]
    m = mix(d, (0, 4, tora(3, .8, .4)), (0, 2, src(452609, .02, .6, .7, fo=.3)), (0, 3, boom(.4, 150, 48, 14, 7, 3)), (.04, 1, range_(d - .04, e, ((0, .7), (d, 1.6)), a=2.3)), (.04, 1, fibra(d - .04, e, 1.2, 37.8)), *estalos(.28, 4, -4, .08, sp=.9, cresce=4))
    return sala(corta(m, d - .05, .03), 1, .17)


@som('sx_estacas', -8.8)
def _():
    # o casco devolve: nove estacas saem de uma vez
    m = mix(2.0, *[(.011 * i, 1 - .6 * i, estalo(i, .62 + .05 * i, .35)) for i in range(5)], (0, 2, src('launch', 0, 1, .8, fo=.6)), (0, 3, tora(0, .75, .7)), (0, 4, grave(1.4, 43, 3.4, 3.7, .06)), (0, 2, brota(.5, cai(.5, .04), 13, 1.4)), (.01, 1, src(794523, 0, .8, .85, fo=.5)), *lascas(1.2, 9, -6, .08))
    return desenha(sala(reforca(m, 2.2, bate=[0]), 1.3, .17), (0, 0), (9, 0))


@som('sx_abre', -14.5)
def _():
    # a janela: as costelas soltam e voltam pra terra
    d = 1.5
    e = [(0, .5), (.25, 1), (d, 0)]
    m = mix(d, (0, 1, estalo(4, .7, .4)), (0, 1, range_(d, e, ((0, 1.2), (d, .45)), a=12.4)), (0, 0, casca(d, e, .8, 9)), (.2, 0, terra(1.2, cai(1.2, .2), .85, 10)), (.25, 0, tora(4, .8, .5)), *lascas(.9, 4, -9, .2))
    return sala(m, 1.2, .18)


# ==================================================================================================== Shift+C: Golem de Madeira

@som('sc_selo', -13.5)
def _():
    # 0 a .4 s
    d = .42
    e = sobe(d, .4)
    m = mix(d, (0, 1, tora(4, 1.0, .35)), (0, 1, tambor(0, .6)), (0, 1, terra(d, e, .65, 6)), (0, 0, range_(d, e, ((0, .5), (d, .9)), a=4.4)))
    return sala(corta(m, d - .05, .03), 1.4, .22)


@som('sc_sobe', -11)
def _():
    # .4 a 2.6 s: ele sai da terra inteiro. O chao abre, e cada junta range de um jeito enquanto ele se levanta
    d = 5.0
    e = [(0, 1), (.6, .8), (1.7, .7), (2.3, .4), (3.4, 0)]
    m = mix(d, (0, 3, src(494071, 4.7, 2.8, .55, fo=2)), (0, 3, src('terra2', 0, 3, .7, fo=1.6)), (0, 6, grave(3.4, 32, 3.4, 3.8, .06)), (0, 2, brota(3.4, e, 9, .6)), (0, 2, terra(3, [(0, 1), (1.8, .7), (3, 0)], .65, 8)), (.0, 1, ronco(2.4, [(0, 32), (2.4, 50)], [(0, .6), (1.8, 1), (2.4, 0)], [(0, 6), (2.4, 11)])),
            *[(.45 + .36 * i, -1, range_(.5, cai(.5, .12), ((0, .55 + .06 * i), (.5, .4)), a=[2.35, 4.6, 6.65, 8.0, 12.5][i])) for i in range(5)], *[(.6 + .4 * i, -2 + .5 * i, tora(i, .55, .8)) for i in range(4)], *estalos(2.0, 11, -5, .1), *pedras(2.6, 14, -9, .2), *lascas(2.6, 8, -9, .5))
    return desenha(sala(reforca(m, 3), 2.2, .21), (0, 0), (.4, 0), (.9, -4), (2.0, -5), (3.2, -10), (8, -16))


@som('sc_ruge', -9)
def _():
    # 2.15 s: o rugido. Leao dentro de um tronco oco, e o peito tremendo
    d = 2.4
    e = [(0, .3), (.1, 1), (1.3, .9), (d, 0)]
    m = mix(d, (0, 4, ruge(d, e, ((0, .54), (.2, .64), (1, .48)), 1)), (.04, 1, leao(d - .04, e, ((0, .7), (1, .56)), 5.05)), (0, -11, ronco(d, [(0, 40), (.3, 58), (d, 36)], e, 23)))
    return desenha(sala(m, 2.2, .12), (0, 0), (1.4, -2), (6, -10))


@som('sc_arma', -13.5)
def _():
    # 1 s antes do soco: o braco sobe rangendo, para la em cima, e desce
    d = 1.0
    e = [(0, .3), (.55, 1), (.72, .35), (d, 1)]
    m = mix(d, (0, 1, tora(2, .6, .6)), (0, 2, range_(d, e, ((0, .45), (.6, .95), (.72, .6), (d, .4)), a=2.3)), (0, 0, fibra(d, e, .6, 31.2)), *estalos(.6, 5, -7, .1, cresce=3), (.74, 2, src('soco_lento3', .3, .8, .7, fo=.2)), (.74, 1, ronco(.26, [(0, 60), (.26, 40)], [(0, .2), (.26, 1)], 18)))
    return sala(corta(m, d - .05, .03), 1.3, .18)


@som('sc_soco', -8)
def _():
    # o punho: vinte toneladas de tora no chao
    m = mix(4.0, (0, 5, tora(3, .5, 1.6)), (0, 3, src(550918, .72, 2, .55, fo=1.4)), (0, 6, grave(2.8, 33, 3.6, 3.9, .05)), (0, 3, src(741173, 0, 4, .75, fo=2.4)), (.01, 2, estalo(1, .5, .6)), (.02, 2, src(675967, 17.2, 2, .6, fo=1.4)), (.05, 1, src(222521, .5, 2.6, .7, fo=1.4)), (.1, 0, terra(2.6, cai(2.6, .1), .7, 12)), *pedras(2.6, 16, -7, .15, 1.2, .9), *lascas(1.8, 8, -8, .1))
    return desenha(sala(reforca(m, 3.2, bate=[0]), 2.2, .21), (0, 0), (.4, 0), (4, -6), (8, -10))


@som('sc_varre', -11.5)
def _():
    # 0 a 1 s: a mao aberta varre o chao, arando a terra
    d = 1.15
    e = [(0, .3), (.45, 1), (.85, .9), (d, 0)]
    m = mix(d, (0, 2, terra(d, e, 1.0, 14)), (0, 2, leva(707535, .95, d, .8, e, lo=50)), (0, 1, src('soco_lento4', .1, 1.4, .55, fo=.6)), (0, 1, casca(d, e, .9, 10)), (0, 0, range_(d, e, ((0, .5), (d, .8)), a=8)), (0, 0, ronco(d, [(0, 42), (.6, 62), (d, 44)], e, 21)), *pedras(.9, 9, -7, .15), *estalos(.7, 4, -8, .2))
    return sala(m, 1.2, .17)


@som('sc_agarra', -10)
def _():
    # os dedos fecham e ele e erguido por 1.7 s; la em cima para, e a madeira aperta
    d = 1.7
    e = [(0, .5), (.5, .8), (1.15, 1), (1.25, .5), (d, .9)]
    m = mix(d, (0, 3, tora(5, .7, .6)), *[(.04 * i, 0, tora(i, 1.0, .25)) for i in range(4)], (0, 3, grave(1.2, 44, 3, 3.5, .07)), (0, 1, src('aperta', 0, .6, .6, fo=.3)), (.08, 2, range_(d - .08, e, ((0, .5), (1.1, 1.0), (d, .7)), a=2.3)), (.08, 0, fibra(d - .08, e, .7, 37.6)), *estalos(1.4, 6, -8, .2, cresce=4), (1.38, 1, src('soco_lento3', .3, .7, .6, fo=.2)))
    return sala(corta(desenha(m, (0, 0), (.25, -4), (1.2, -3), (d, -1)), d - .06, .04), 1.3, .18)


@som('sc_bloqueia', -10.8)
def _():
    m = mix(1.2, (0, 3, tora(0, .8, .7)), (0, 2, src('parede', 0, 1, .9, fo=.7)), (0, 2, boom(.6, 150, 48, 13, 6, 3)), (.01, 0, estalo(3, .8)), *lascas(.7, 5, -7, .08))
    return sala(m, 1.2, .18)


@som('sc_crava', -8.6)
def _():
    # a mao desce com ele dentro
    m = mix(3.0, (0, 4, tora(6, .5, 1.2)), (0, 3, src(522099, 0, 1.2, .6)), (0, 2, src('soco_l2', 0, 1.3, .55, fo=.8)), (0, 6, grave(2.2, 36, 3.6, 3.8, .05)), (.01, 1, estalo(5, .5, .5)), (.03, 2, src(512243, 2.2, 2, .7, fo=1.1)), (.05, 0, terra(1.8, cai(1.8, .08), .75, 15)), *pedras(1.9, 11, -8, .12), *lascas(1.3, 6, -8, .1))
    return desenha(sala(reforca(m, 2.8, bate=[0]), 1.8, .19), (0, 0), (9, -3))


@som('sc_volta', -12.6)
def _():
    # o golem volta pra terra: range pra baixo, e a terra cobre
    d = 3.0
    e = [(0, .4), (.6, 1), (1.8, .7), (d, 0)]
    m = mix(d, (0, 1, range_(d, e, ((0, .8), (d, .3)), a=2.3)), (0, 1, terra(d, e, .7, 10)), (0, 0, casca(d, e, .6, 12)), (0, 2, boom(1.6, 90, 30, 6, 2.2, 3)), (.4, 0, tora(3, .5, 1.2)), (0, 0, ronco(d, [(0, 50), (d, 30)], e, 9)), *estalos(1.8, 7, -7, .1), *pedras(2, 8, -10, .4))
    return sala(m, 1.9, .21)


# ==================================================================================================== Shift+B: Substituicao de Madeira

@som('sb_madeira', -13)
def _():
    # 0 a .35 s: a pele vira casca
    d = .36
    e = sobe(d, .5, .8)
    m = mix(d, (0, 1, casca(d, e, 1.5, 10)), (0, 1, range_(d, e, ((0, 1.1), (d, 2.0)), a=6.6)), (0, 0, fibra(d, e, 1.6, 31.6)), *estalos(.26, 4, -5, .03, sp=1.2, cresce=3))
    return sala(corta(m, d - .03, .02), .8, .14)


@som('sb_estoura', -10)
def _():
    # .35 s: o soco acerta so o boneco. Oco, seco, e ele ja nao esta ali
    m = mix(1.3, (0, 3, src(794523, 0, .8, .95, fo=.5)), (0, 2, tora(4, .9, .5)), (0, 1, src(183453, .08, .5, .8, fo=.3)), (0, 2, grave(.8, 52, 3, 3.4, .08)), (0, -1, src('tp2', 0, .6, .8, fo=.4)), (.02, -2, src(538152, 0, .7, .7, fo=.4)), *lascas(1, 11, -4, .06))
    return sala(m, 1, .16)


@som('sb_estaca', -9.8)
def _():
    # .8 s: a estaca sai debaixo do alvo
    m = mix(1.5, (0, 3, estalo(1, .65, .4)), (0, 2, tora(1, .85, .6)), (0, 1, src(205938, 0, .6, .7, fo=.4)), (0, 3, grave(1.1, 46, 3.2, 3.6, .06)), (0, 1, brota(.5, cai(.5, .04), 15, 1.3)), (0, 0, src(353907, .28, .9, .8, fo=.5)), *lascas(.8, 5, -8, .1))
    return desenha(sala(reforca(m, 1.8, bate=[0]), 1.1, .16), (0, 0), (9, 0))


# ==================================================================================================== V: Tres Dragoes de Madeira

@som('v_selo', -13)
def _():
    # 0 a .45 s: as maos em cruz, e tres coisas acordam la embaixo
    d = .5
    e = sobe(d, .3)
    m = mix(d, (0, 1, tora(4, .9, .4)), (0, 1, boom(.5, 110, 38, 11, 5, 3)), (0, 1, terra(d, e, .65, 3)), (.05, 1, ronco(d - .05, [(0, 34), (d, 58)], sobe(d - .05), 9)), (0, 1, range_(d, e, ((0, .45), (d, .8)), a=8)))
    return sala(corta(m, d - .05, .04), 1.5, .22)


@serie('v_cava', -13, 3)
def _(k):
    # as costas rasgam o chao: 1 a 1.6 s, para quando ele sai
    d = 2.0
    e = [(0, .4), (.3, 1), (1.6, 1), (d, 0)]
    m = mix(d, (0, 2, terra(d, e, .85 + .08 * k, 6 + 4 * k)), (0, 1, leva(707535, [.9, 1.6, 2.2][k], d, .8, e, lo=50)), (0, 1, range_(d, e, ((0, .5), (d, .7 + .1 * k)), a=[2.3, 6.6, 12.4][k])), (0, 1, casca(d, e, .8, 9 + k)), (0, 1, ronco(d, [(0, 38 + 4 * k), (d, 54 + 4 * k)], e, 13 + 3 * k)), *pedras(1.7, 9, -7, .1), *estalos(1.5, 5, -7, .1))
    return sala(m, 1.2, .17)


@serie('v_rompe', -9, 3)
def _(k):
    # ele estoura pra fora do chao
    i, a, c = [(494071, 4.7, 2.6), (150203, 25.0, 2.4), (867720, 4.35, 1.8)][k]
    m = mix(2.8, (0, 3, src(i, a, c, .6, fo=1.6)), (0, 3, src([530163, 554148, 560510][k], [.03, .05, 3.0][k], 2.2, .8, fo=1.4)), (0, 5, grave(2, 38 - k, 3.4, 3.7, .06)), (0, 1, estalo(k, .55, .5)), (.0, 1, brota(1.4, cai(1.4, .1), 10 + k, .9)), (.06, 0, range_(1.6, cai(1.6, .2), ((0, .6), (1.6, 1.2)), a=[4.5, 8.0, 12.5][k])), *pedras(2, 11, -8, .15), *lascas(1.5, 5, -9, .2))
    return desenha(sala(reforca(m, 2.4), 1.8, .19), (0, 0), (.35, 0), (1.2, -6), (6, -12))


@serie('v_ruge', -9.6, 3)
def _(k):
    # o urro, um de cada: 1.25 s depois de sair
    d = [1.9, 1.7, 2.3][k]
    v = [((0, .56), (.18, .72), (1, .52)), ((0, .74), (.2, .92), (1, .62)), ((0, .58), (.25, .7), (1, .52))][k]
    e = [(0, .3), (.08, 1), (.6 * d, .9), (d, 0)]
    m = mix(d, (0, 4, ruge(d, e, v, 0, [11.45, 11.45, 5.05][k], [4.6, 12.4, 8.0][k])), (.03, 1, leao(d - .03, e, [(q, w * 1.25) for q, w in v], [5.05, 8.42, 11.45][k])), (0, -12, ronco(d, [(0, 50), (.25, 76 - 8 * k), (d, 42)], e, 27)))
    return desenha(sala(m, 2.4, .13), (0, 0), (1.2, -1), (6, -9))


@som('v_corpo', -18)
def _():
    # o corpo no ar: 26 vertebras de tora correndo uma na outra. Toca por baixo de tudo e para quando ele crava
    d = 6.5
    e = [(0, 0), (.5, .8), (5.6, 1), (d, 0)]
    t = g.T(d)
    a = range_(d, e, ((0, .7), (2, .5), (3.4, .9), (d, .75)), a=2.0)
    a = a * (.65 + .35 * np.sin(2 * np.pi * 3.1 * t[:len(a)]))
    m = mix(d, (0, 1, a), (0, 0, casca(d, e, .9, 9)), (0, 0, fibra(d, e, .8, 35.5)), (0, -2, leva(162408, 3, d, .5, e)), *[(.35 + .27 * i, -8 - 3 * R(), tora(i, 1.05 + .2 * R(), .2)) for i in range(21)])
    return sala(m, 1.2, .17)


@som('v_mergulha', -13)
def _():
    # la de cima, 52 blocos por segundo, de cabeca: o ar e a madeira tensionando
    d = 1.6
    e = [(0, .15), (.8, .6), (d, 1)]
    m = mix(d, (0, 2, dobra(162408, 6.0, d, [(0, .7), (d, 1.0)], e)), (0, 1, range_(d, e, ((0, .5), (d, 1.4)), a=2.3)), (0, 0, leao(d, e, ((0, .5), (1, .72)), 5.05)), (0, 1, ronco(d, [(0, 44), (d, 82)], e, [(0, 9), (d, 26)])), *estalos(1.2, 4, -9, .3, cresce=4))
    return sala(m, 1, .15)


@serie('v_crava', -8.2, 3)
def _(k):
    # a cabeca entra no chao, sete blocos, e o corpo vem atras empilhando
    i, a, c = [(741174, 0, 3), (741173, 0, 3.6), (332059, 0, 1.8)][k]
    m = mix(3.6, (0, 4, tora([3, 6, 0][k], .5, 1.4)), (0, 3, src(i, a, c, [.9, .7, .65][k], fo=1.8)), (0, 6, grave(2.6, 34 + k, 3.6, 3.9, .05)), (0, 2, estalo(k + 1, .5, .6)), (.02, 2, src([139952, 811116, 867720][k], [1.32, .62, 4.35][k], [2, 2.4, 1.6][k], .6, fo=1.3)), *[(.1 + .1 * n, -3 - .8 * n, tora(n + k, .75 - .03 * n, .4)) for n in range(7)], (.1, 0, terra(2.2, cai(2.2, .1), .7, 9 + 3 * k)), *pedras(2.4, 13, -8, .15, 1.2), *lascas(1.8, 7, -8, .15))
    return desenha(sala(reforca(m, 3), 2.1, .2), (0, 0), (.4, 0), (1.4, -6), (7, -14))


@som('v_some', -15)
def _():
    # some na terra
    d = 2.0
    e = [(0, .4), (.4, 1), (d, 0)]
    return sala(mix(d, (0, 1, casca(d, e, .7, 12)), (0, 1, range_(d, e, ((0, .7), (d, .32)), a=8)), (0, 0, terra(d, e, .8, 5)), (0, -2, folhas(d, e, .8, 9.6)), *estalos(1.2, 4, -8, .1)), 1.6, .2)


# ==================================================================================================== Shift+V: Buda de Mil Maos

@som('sv_sabio', -12.5)
def _():
    # 0 a 1 s: Modo Sabio. Um tambor, o ar parado, e a palma
    d = 1.05
    e = sobe(d, .2)
    m = mix(d, (0, 2, tambor(0, .5)), (0, 1, boom(1, 100, 36, 8, 3.4, 3)), (0, 0, leva(616335, .3, d, .5, e)), (0, 1, terra(d, e, .6, 5)), (0, 1, ronco(d, [(0, 32), (d, 58)], e, [(0, 4), (d, 14)])), (.42, 2, tambor(1, .5)), (.72, 4, tambor(0, .45)), (.2, 0, range_(d - .2, sobe(d - .2), ((0, .4), (d, .8)), a=4.4)), (0, -4, folhas(d, e, .9, 3.6)))
    return sala(corta(m, d - .07, .04), 1.8, .24)


@som('sv_sobe', -10)
def _():
    # 1 a 4.2 s: a montanha de madeira sai do chao atras dele
    d = 7.2
    e = [(0, 1), (.8, .8), (2.6, .75), (3.4, .4), (5, 0)]
    m = mix(d, (0, 4, src(366086, .02, 8, .75, fo=5)), (0, 3, src(494071, 4.7, 3, .5, fo=2)), (0, 7, grave(4.6, 29, 3.6, 3.9, .06)), (0, 2, src('predio2', 0, 5, .65, fo=3)), (.02, 2, brota(5, e, 9, .5)), (0, 2, leva(438683, 6, 5.4, .7, e + [(5.4, 0)])), (0, 1, ronco(3.6, [(0, 28), (3.2, 46)], [(0, .6), (2.8, 1), (3.6, 0)], [(0, 5), (3.4, 12)])),
            *[(.4 + .46 * i, 0, range_(.7, cai(.7, .15), ((0, .42 + .04 * i), (.7, .3)), a=[2.35, 4.6, 6.65, 8.0, 12.5, 2.35][i])) for i in range(6)], *[(.35 + .45 * i, -1 + .5 * i, tora(i, .45, 1)) for i in range(7)], *estalos(2.8, 15, -5, .1, sp=.6), *pedras(4, 22, -9, .3), *lascas(3.4, 10, -9, .6))
    return desenha(sala(reforca(m, 3.4), 2.8, .23), (0, 0), (.5, 0), (1.1, -3.5), (3.0, -4.5), (4.2, -10), (7, -15), (12, -20))


@som('sv_salta', -14.5)
def _():
    # 3.2 s: ele pula na cabeca
    m = mix(1.3, (0, 1, src('dash', 0, .9, .8, fo=.5)), (0, 0, src('manto', 0, .7, .8, fo=.3)), (0, 1, boom(.4, 160, 60, 14, 8, 3)), (.98, 1, tora(2, 1.0, .4)))
    return sala(m, 1.5, .22)


@som('sv_sino', -11)
def _():
    # 4.4 s: em pe. O leque de bracos abre, e o sino do templo bate uma vez
    d = 7.0
    m = mix(d, (0, 4, sino(7, .55)), (0, 1, sino(7, .82)), (0, 3, grave(3.4, 36, 1.6, 2.6, .08)), (0, 2, tambor(0, .42)), *[(.05 + .05 * i, -7 + .2 * i, tora(i, 1.1 + .03 * i, .18)) for i in range(16)], (0, -3, range_(1.6, cai(1.6, .2), ((0, .5), (1.6, .9)), a=6.6)))
    return desenha(sala(m, 3.6, .3), (0, 0), (1, -2), (4, -9), (9, -16))


@serie('sv_cai', -18.5, 3)
def _(k):
    # .75 s de sombra e .15 s de queda: o braco vem de la de cima
    d = .9
    e = [(0, .15), (.55, .5), (d, 1)]
    m = mix(d, (0, 1, range_(d, e, ((0, .5), (.6, .8), (d, .6)), a=[2.3, 6.6, 12.4][k])), (.35, 1, src(['soco_lento1', 'soco_lento3', 'soco_lento4'][k], [.1, .3, .1][k], .9, .6, fo=.2)), (0, 1, ronco(d, [(0, 40), (d, 70)], e, [(0, 8), (d, 22)])), *estalos(.5, 3, -8, .2))
    return sala(corta(m, d - .05, .03), 1.1, .17)


@serie('sv_mao', -13, 6)
def _(k):
    # doze palmadas em 4.5 s: tora, palma aberta e o chao cedendo. Seis diferentes
    i, a, c, v = [(522099, 0, 1.2, .6), (193429, 0, 1.4, .7), (522098, .03, 1, .7), (371121, .1, 1.2, .75), (251759, .07, 1, .75), (512243, 2.2, 1.4, .75)][k]
    m = mix(1.5, (0, 4, tora(k, .62 + .03 * (k % 3), .7)), (0, 2, src(i, a, c, v, fo=.8)), (0, 1, tambor(k, .5)), (0, 4, grave(1.2, 42 + k % 3, 3.4, 3.7, .06)), (.01, 0, estalo(k, .6)), *pedras(1, 6, -8, .1), *lascas(.7, 2, -9, .1))
    return desenha(sala(reforca(m, 2, bate=[0]), 1.4, .17), (0, 0), (9, -4))


@som('sv_arma', -11.5)
def _():
    # 1.6 s de sombra e .25 de queda: a palma gigante sobe, para, o mundo escurece, e ela vem
    d = 1.85
    e = [(0, .15), (.9, .6), (1.5, .7), (d, 1)]
    m = mix(d, (0, 2, range_(d, e, ((0, .35), (1.2, .7), (1.55, .5), (d, .35)), a=2.3)), (0, 1, fibra(d, e, .45, 37.6)), (0, 2, ronco(d, [(0, 28), (1.5, 48), (d, 34)], e, [(0, 4), (d, 19)])), (0, 1, terra(d, e, .55, 7)), *[(.15 + .3 * i * (1 - .06 * i), -1 + .8 * i, tambor(i, .42)) for i in range(6)], *estalos(1.4, 6, -8, .2, sp=.55, cresce=4), (1.5, 3, dobra(162408, 7, .35, [(0, .9), (.35, .5)], [(0, .2), (.35, 1)])), (1.4, 2, src('soco_lento3', .3, .9, .45, fo=.2)))
    return sala(corta(m, d - .1, .05), 1.6, .19)


@som('sv_topo', -7.4)
def _():
    # a palma: vinte e quatro blocos de mao. Sino, tora e montanha de uma vez, e o chao racha por setenta blocos
    m = mix(8.4, (0, 5, tora(3, .4, 2)), (0, 4, src(741175, 0, 9, .85, fo=6)), (0, 4, src(259300, 0, 7, .75, fo=5)), (0, 7, grave(5, 28, 3.7, 4, .05)), (0, 3, sino(7.5, .42)), (0, 2, src('parede', 0, 2, .5, fo=1.4)), (.01, 2, src(494071, 4.72, 3, .48, fo=2)), (.0, 2, tambor(0, .36)), (.22, 3, src(222521, .5, 6, .6, fo=4)), (.25, 2, leva(438683, 6, 6, .75, [(0, .2), (.5, 1), (2.4, .7), (6, 0)])),
            *[(.3 + 1.6 * (i / 9) ** 1.2, -3 - .4 * i, src(157804, [.1, 1.2, 2.3, 3.1, 4][i % 5], .9, .6, fo=.5)) for i in range(9)], *pedras(4.6, 28, -9, .4, 1.3, .85), *lascas(3, 9, -10, .3))
    return desenha(sala(reforca(m, 4), 3, .24), (0, 0), (.6, 0), (1.6, -5), (3.4, -10), (7, -16), (13, -22))


@som('sv_some', -12)
def _():
    # o Buda se desfaz em folha e poeira
    d = 4.2
    e = [(0, .3), (.7, 1), (2.4, .7), (d, 0)]
    m = mix(d, (0, 1, range_(d, e, ((0, .6), (d, .25)), a=2.3)), (0, 1, casca(d, e, .5, 9)), (.2, 1, folhas(d - .2, e, .6, 9)), (0, 1, terra(d, e, .6, 12)), (0, 1, src(811116, .6, 6, .55, fo=4)), (0, 0, sino(4, .62, .4)), (0, 0, ronco(d, [(0, 44), (d, 26)], e, 7)), *lascas(3, 12, -9, .3), *estalos(2.4, 7, -9, .2, sp=.55))
    return sala(m, 2.6, .26)


@som('sv_derruba', -9.4)
def _():
    # derrubaram ele la de cima: a cabeca racha e o resto desaba
    m = mix(4.4, (0, 4, estalo(1, .45, .8)), (0, 3, tora(3, .55, 1.4)), (0, 5, grave(2.6, 36, 3.2, 3.7, .06)), (.1, 3, src(487142, 1.95, 5.4, .7, fo=3)), (.3, 2, src(675967, 18.9, 4, .6, fo=2.4)), (.2, 0, sino(4, .5)), *lascas(3.2, 16, -6, .3, 1.2), *pedras(2.6, 7, -11, .5))
    return desenha(sala(reforca(m, 2.6), 2.2, .22), (0, 0), (.4, 0), (1.8, -4), (8, -13))


# ====================================================================================================

if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = {n: (lambda f=f: clareia(f()), a, k) for n, (f, a, k) in SONS.items()}, set()
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/hashirama')
    pede = sys.argv[1:]
    nomes = [n for n in SONS if not pede or n in pede or n.split('_')[0] in pede]
    with Pool() as p:
        for r in p.imap(j.salva, nomes):
            print(r, flush=True)
