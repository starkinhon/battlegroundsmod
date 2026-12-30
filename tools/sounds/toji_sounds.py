#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Toji, o chefe final (sounds/toji/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do Stark) + graves
sintetizados. As ferramentas sao as de gilgamesh_sounds.py, jinwoo_sounds.py, luffy_sounds.py e freeza_total_sounds.py.

Uso: python3 tools/sounds/toji_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em toji_fontes.md.

Ele nao tem energia nenhuma, entao nada aqui zumbe, brilha ou canta: e corpo, aco, corrente, ar rasgado e predio. O que e dele e seco e
curto (o vento de um bastao, a corrente esticando); o que e enorme e o que ele quebra. Antes das pancadas grandes o ar para (corta).
Nenhuma pancada repete explosao do Freeza Poder Total. Os tempos sao os do codigo (ticks / 20): Toji e TjChain.
Nada de chiado sintetico que sobe e nada de voz. Tudo some aos poucos.
"""
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from freeza_total_sounds import cai, clareia, corta, desenha, firme, sobe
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
    def deco(f):
        for k in range(n):
            SONS[f'{nome}_{k + 1}'] = (lambda k=k: f(k), alvo, {})
        return f
    return deco


# ---------- materia ----------

def ar(d, env, sp=1.0, a=3.0):
    """O vento que ele faz: rajada de verdade, com o corpo grave de uma tempestade em volta."""
    x, y = leva(361487, a, d, sp, env), leva(788737, 6.5, d, sp, env)
    n = min(len(x), len(y))
    return x[:n] + .7 * y[:n]


def bastao(k, sp=1.0):
    """Uma passada do bastao no ar: cada uma de uma gravacao de vara ou cano."""
    i, a, d = [(421094, .74, .5), (728718, 4.25, .5), (855844, .04, .4), (367182, .06, .5), (728719, 5.05, .5), (60024, .02, .5), (403000, .3, .6)][k % 7]
    return src(i, a, d, sp, fo=.18)


def elos(d, env, sp=1.0, a=26.0):
    """A corrente correndo elo por elo."""
    return leva(663920, a, d, sp, env, lo=150)


def concreto(d, env, sp=1.0, a=.2):
    """Parede e laje cedendo."""
    x, y = leva(844273, a + 23, d, sp, env), leva(845932, a, min(d, 7 / sp), sp, env)
    n = min(len(x), len(y))
    return .8 * x[:n] + y[:n]


# ==================================================================================================== Z: Sumico

@som('z_agacha', -16)
def _():
    # 0 a .25 s: ele agacha. O pano, o couro e o chao cedendo embaixo do pe
    d = .26
    m = mix(d, (0, 0, src('manto', 0, .5, .8, fo=.15)), (0, 1, src(536187, 1.2, .4, .8, fi=.02, fo=.1)), (.06, 1, src(558254, .1, .6, .9, fo=.2)), (.1, -2, src(222521, 2.1, .3, 1.1, fo=.1)))
    return sala(corta(m, d - .02, .03), .7, .14)


@som('z_some', -10.8)
def _():
    # .25 s: nao se ve sair. O ar fecha no lugar dele, seco, e o asfalto estala
    m = mix(1.0, (0, 2, src(817032, 12.84, .6, .8, fo=.35)), (0, 1, src('passo', .04, .9, .9, fo=.5)), (0, 2, boom(.5, 170, 48, 14, 7, 3)), (0, 0, bastao(0, .8)), (.03, -1, dobra(361487, 8, .8, [(0, 1.7), (.8, .9)], cai(.8, .04))), *pedras(.6, 6, -9, .05))
    return desenha(sala(reforca(m, 1.4), 1.1, .17), (0, 0), (.14, 0), (.4, -7), (9, -9))


@serie('z_pisa', -12.5, 6)
def _(k):
    # .45 a 1.45 s: seis telhados, um a cada .2 s. Baque curto e telha indo embora, cada um num lugar; o ultimo e o mais perto
    i, a, v = [(669714, .1, 1.05), (721601, .68, 1), ('monstro', .02, 1.25), (669714, .1, .85), (504626, .38, .85), (721601, .84, .85)][k]
    q = [(148036, .08), (844273, .1), (148036, .3), (844273, 12.7), (703247, .02), (844273, 24.3)][k]
    m = mix(.55, (0, 2, src(i, a, .7, v, fo=.35)), (0, 1, boom(.34, 185 + 8 * k, 54, 17, 9, 3)), (0, -1, src(q[0], q[1], .8, .95 + .04 * k, fo=.45)), (0, -2, bastao(k + 1, 1.1)), *pedras(.4, 3, -9, .05))
    return desenha(sala(m, .8, .14), (0, 0), (.1, 0), (.2, -6), (9, -9)) if k < 5 else desenha(sala(m, .8, .1), (0, 0), (.04, 0), (.07, -15), (.4, -20), (9, -24))    # o ultimo cala antes do chute


@som('z_atras', -17)
def _():
    # 1.5 s: nas costas. Quase nada: um pano que para e o couro do pe girando
    m = mix(.14, (0, 0, src('manto', .05, .3, 1.35, fo=.1)), (.02, 0, src(536187, 2.2, .2, 1.3, fi=.01, fo=.05)))
    return sala(m, .6, .2)


@som('z_chute', -8)
def _():
    # 1.6 s: o chute. Osso primeiro; depois o vento dele atravessa cento e vinte blocos de rua em .57 s e os predios racham em fila
    m = mix(4.2, (0, 3, src('chutao', .04, 1.1, .68, fo=.6)), (0, 2, src(399183, .1, .4, .6, fo=.2)), (0, 2, src(817032, 26.0, .8, .6, fo=.5)), (0, 5, grave(2.6, 38, 3.4, 3.7, .05)), (0, 1, src('parede', .02, 3, .75, fo=1.8)),
            (.02, 2, dobra(361487, 17, 1.3, [(0, 2.1), (.6, 1.2), (1.3, .7)], cai(1.3, .1))), *[(.12 + .14 * i, -1 - .8 * i, src([712918, 703247, 'casa1', 703248][i], .1, 1.6, .85 - .04 * i, fo=.9)) for i in range(4)],
            (.35, 0, leva(845932, .3, 3.6, .85, [(0, .3), (.4, 1), (3.6, 0)])), *pedras(2.8, 18, -9, .3, 1.2, .9))
    return desenha(sala(reforca(m, 3), 2, .2), (0, 0), (.16, 0), (.3, -3), (.9, -4), (2.2, -9), (9, -15))


# ==================================================================================================== X: Nuvem Brincalhona

@som('x_arma', -13.5)
def _():
    # 0 a .35 s: o bastao abre em tres e os elos esticam
    d = .4
    m = mix(d, (0, 1, src(405417, .1, .5, .85, fo=.2)), (.03, 0, src('robo_a', 0, .4, .9, fo=.2)), (.14, 1, src(871034, .02, .4, .8, fo=.2)), (.2, 0, src(550378, .28, .3, .9, fo=.1)), (.1, 0, bastao(5, .8)))
    return sala(corta(m, d - .05, .04), .8, .15)


@som('x_giro', -8.8)
def _():
    # .35 a .85 s: uma volta em meio segundo, e o quarteirao perde o topo. O bastao corta o ar, o corte passa por dentro do concreto
    d = 1.7
    m = mix(d, (0, 3, src(421094, .72, .8, .5, fo=.4)), (0, 2, src('soco_lento1', .02, 1.2, .75, fo=.6)), (.0, 2, dobra(420387, 12.2, .8, [(0, 1.5), (.35, 2.4), (.8, 1.3)], [(0, .6), (.3, 1), (.8, 0)])), (.04, 1, dobra(788737, 16.3, 1.2, [(0, 1.8), (1.2, .8)], cai(1.2, .2))),
            (0, 4, grave(1.4, 44, 3, 3.5, .06)), (.02, 0, elos(.6, cai(.6), 1.3)), *[(.05 + .085 * i, -2 + .3 * i, src([522099, 'racha', 321477, 703248, 222521][i], [.02, .05, 0, .02, 3.1][i], .8, .8 + .04 * i, fo=.4)) for i in range(5)], (.1, 1, src('espadao', .3, 1, .7, fo=.6)))
    return desenha(sala(reforca(m, 2), 1.4, .18), (0, 0), (.5, 0), (.9, -7), (9, -11))


@som('x_desaba', -10.5)
def _():
    # os topos chegam na rua: dez predios em meio segundo, um por cima do outro, com vidro no meio
    m = mix(4.6, (0, 2, src(712918, .1, 2.8, .8, fo=1.2)), (.14, 1, src('predio1', 5.4, 5, .85, fo=2.6)), (0, 4, grave(2.6, 34, 3, 3.6, .07)), (.22, 1, src(653294, 0, 3, .85, fo=1.6)), (.3, -1, src(844273, 23.3, 5, .8, fo=2.6)), (.1, -5, src(536763, .1, 2.6, .85, fo=1.2, hi=7500)), (.42, -5, src(244238, .3, 1.3, .8, fo=.7, hi=7500)),
            (.5, 0, leva(845932, .2, 4, .75, [(0, .4), (.4, 1), (4, 0)])), *pedras(3.2, 22, -9, .1, 1.3, .9))
    return desenha(sala(reforca(m, 2.6), 2.2, .22), (0, -3), (.12, -2), (.24, -7), (.5, -4), (.9, -2), (1.6, -6), (3, -11), (9, -16))


@som('x_pulo', -13.5)
def _():
    # 1.45 a 2.05 s: ele sobe doze blocos com o bastao atras. Sobe, para, e o bastao desce assobiando
    d = .64
    m = mix(d, (0, 1, src('passo', .05, .6, 1.1, fo=.3)), (.0, 0, src('soco_ar2', 0, .5, .75, fo=.2)), (.06, -1, elos(.5, [(0, .8), (.25, .3), (.5, .7)], 1.2, 30)), (.1, -1, ar(.5, [(0, .4), (.3, .5), (.5, 1)], 1.3)), (.4, 2, bastao(1, .6)), (.42, 1, src(719638, 1.5, .3, .9, fo=.05)))
    return sala(corta(m, d - .05, .03), .9, .16)


@som('x_pancada', -8)
def _():
    # 2.1 s: o bastao inteiro no asfalto. Ferro, laje, e a rua racha em linha por cem blocos (.4 s)
    m = mix(4.0, (0, 3, src(222517, .26, 4, .85, fo=2)), (0, 2, src('canhao2', 0, 2.4, .7, fo=1.4)), (0, 1, src(244983, 0, .9, .7, fo=.5)), (0, 6, grave(2.8, 35, 3.6, 3.8, .05)), (0, 2, src('parede', .5, 2.6, .8, fo=1.4)), (.01, 1, src(871034, .25, .3, .7, fo=.15)),
            *[(.05 + .06 * i, -.7 * i, src(222521, [.5, 2.1, 3.3, 4.6, 5.9, 7.2][i], .7, .85 - .03 * i, fo=.35)) for i in range(6)], (.12, 1, leva(431859, .8, 2.6, .9, cai(2.6, .15), lo=45)), *pedras(2.6, 18, -7, .15, 1.2))
    return desenha(sala(reforca(m, 3.2), 2, .2), (0, 0), (.3, 0), (.9, -6), (2.4, -11), (9, -16))


def _voltas(d, f0, f1, sub=.3):
    """Os instantes em que o bastao passa na frente, de f0 a f1 voltas por segundo."""
    t, x, out = 0.0, 0.0, []
    while t < d:
        x += (f0 + (f1 - f0) * min(1, t / sub)) * .005
        t += .005
        if x >= len(out) + 1:
            out.append(t)
    return out


@som('x_tufao', -11)
def _():
    # 2.8 a 4.6 s: 14 radianos por segundo, duas voltas e pouco. Cada passada e uma vara diferente; em volta o vento puxa a rua inteira. No fim, nada
    d = 1.82
    e = [(0, .15), (.5, .6), (1.4, .95), (d, 1)]
    v = _voltas(d - .1, .3, 4.46)    # as duas pontas passam: o dobro das voltas
    m = mix(d, (0, 2, ar(d, e, 1.25, 9)), (0, 2, dobra(420387, 9.5, d, [(0, .9), (.5, 1.7), (d, 2.3)], e)), (0, 0, leva(675708, 8, d, .9, e)), (0, 1, ronco(d, [(0, 34), (d, 58)], e, [(0, 3), (.4, 4.46), (d, 8.92)])), (0, -1, elos(d, e, 1.35, 33)),
            (.2, 0, leva(389303, 1.2, d - .2, 1.1, sobe(d - .2, .1))), (.3, 1, leva(702903, 5, d - .3, .9, sobe(d - .3, .1))), *[(t, -1.5 + 1.5 * t / d, bastao(i, .72 + .12 * t)) for i, t in enumerate(v)], *[(.25 + .22 * i, -7 + i * .5, src([703247, 711657, 148036][i % 3], .05, .5, 1.1, fo=.3)) for i in range(7)])
    return sala(corta(m, d - .1, .06), 1.3, .17)


@som('x_solta', -7.6)
def _():
    # 4.6 s: solta tudo de uma vez. Um baque que esvazia o ar, a tigela abre e os predios que ele segurou caem em volta
    m = mix(6.6, (0, 3, src('canhao1', 0, 3.4, .6, fo=2)), (0, 3, src(826217, .34, 4, 1.25, fo=2.4)), (0, 7, grave(4.4, 30, 3.7, 3.9, .04)), (0, 2, src(870746, .24, 5, .8, fo=3)), (0, 1, src(817032, 9.0, .8, .55, fo=.5)), (.02, 2, dobra(788737, 16.4, 2.6, [(0, 1.7), (2.6, .6)], cai(2.6, .12))),
            (.1, 2, src('terra2', .1, 5, .8, fo=3)), (.35, 1, leva(845932, 0, 5, .7, [(0, .2), (.5, 1), (5, 0)])), (.7, 0, src(396813, 21.4, 5, .8, fo=3)), (1.1, -1, src(712918, .1, 2.8, .7, fo=1.6)), *pedras(4.4, 26, -8, .4, 1.3, .9))
    return desenha(sala(reforca(m, 3.8), 2.8, .23), (0, 0), (.4, -.5), (1.2, -4), (3, -9), (5.5, -14), (12, -18))


# ==================================================================================================== C: Corrente de Mil Milhas

def giro(d):
    """O giro do codigo (TjChain): angulo a partir da direcao do alvo, em radianos, e o raio da corrente."""
    t = np.arange(int(d * SR)) / SR
    a = t * 20
    s = lambda x: np.clip(x, 0, 1) ** 2 * (3 - 2 * np.clip(x, 0, 1))
    om = np.where(a < 22, 6.5 * s(a / 12), np.where(a < 70, 6.5 - 2.4 * s((a - 22) / 48), np.where(a < 134, 4.1, 4.1 * (1 - s((a - 134) / 26)) + 1)))
    r = np.where(a < 22, 3 + 4 * s(a / 20), np.where(a < 70, 7 + 53 * s((a - 22) / 48), np.where(a < 134, 60, 60 * (1 - s((a - 134) / 26)) + 2)))
    om = np.where(a > 160, 0, om)
    return 2.4 + np.cumsum(om) / SR, om, r


def passadas(d=8.05):
    """Quando a lanca passa no rumo do alvo: .9, 1.9, 3.1, 4.7, 6.2 s..."""
    th = giro(d)[0]
    n = np.floor(th / (2 * np.pi))
    return [i / SR for i in np.nonzero(np.diff(n) > 0)[0]]


@som('c_giro', -11.5)
def _():
    # 0 a 8 s, uma gravacao so: gira perto (1.1 s), solta a corrente (2.4 s), alcance total (3.2 s), recolhe (1.3 s). O vento abre e fecha
    # com a volta de verdade, e a lanca rasga na hora em que passa por quem ele mira
    d = 8.05
    th, om, r = giro(d)
    perto = np.exp(1.9 * (np.cos(th) - 1))
    longe = np.clip((r - 7) / 53, 0, 1)
    vol = np.interp(np.arange(len(th)) / SR, [0, .5, 1.1, 3.5, 6.7, 7.7, d], [.1, .7, .75, 1, 1, .45, .1])
    vel = [(t, .75 + .13 * om[min(len(om) - 1, int(t * SR))] - .22 * longe[min(len(om) - 1, int(t * SR))]) for t in np.arange(0, d, .1)]
    um = [(0, 1), (d, 1)]
    a = np.concatenate([dobra(420387, 9.0, 4.05, [(t, v * 1.35) for t, v in vel if t < 4.05], [(0, 1), (3.9, 1), (4.05, 0)]), dobra(420387, 14.2, d - 3.95, [(t - 3.95, v * 1.35) for t, v in vel if t >= 3.95], [(0, 0), (.15, 1), (d - 3.95, 1)])])
    n = min(len(th), len(a))
    a = a[:n] * (.16 + .84 * perto[:n]) * vol[:n]
    b = ar(d, um, 1.1, 1)[:n]
    b = b * (.3 + .7 * perto[:len(b)]) * vol[:len(b)]
    c = np.zeros(n)
    for i, (t0, t1, s0) in enumerate([(0, 2.6, 26.2), (2.5, 5.2, 16), (5.1, d, 33)]):
        x = elos(t1 - t0, [(0, 0), (.1, 1), (t1 - t0 - .1, 1), (t1 - t0, 0)], 1.1, s0)
        k = int(t0 * SR)
        x = x[:n - k]
        c[k:k + len(x)] += x
    c = c * (.45 + .55 * perto[:n]) * vol[:n] * (1 - .35 * longe[:n])
    z = ronco(d, 46, um, 0)[:n] * (.2 + .8 * perto[:n]) * vol[:n] * longe[:n]
    ps = passadas(d)
    cam = []
    for i, t in enumerate(ps):
        l = longe[int(t * SR)]
        w = [bastao(0, .55), src('soco_lento3', .45, .9, .8, fo=.4), src(728718, 4.2, .5, .5, fo=.25), src('espadao', .3, .9, .75, fo=.5), src('soco_lento4', .4, .9, .75, fo=.4), bastao(3, .6)][i % 6]
        cam += [(max(0, t - .12), 1 + 2 * l, w), (max(0, t - .03), -4 + 3 * l, src(791469, [.72, 2.72, 5.45, 6.2][i % 4], .5, .75, fo=.3)), (max(0, t - .02), -13, src(846415, [2.66, 7.4][i % 2], .9, .9, fo=.6))]
    m = mix(d, (0, 0, a), (0, 1, b), (0, 0, c), (0, 0, z), (0, 0, src(405417, .1, .8, .8, fo=.4)), (.02, -2, src('saca', 0, .9, .9, fo=.4)),
            (1.1, 1, src(167912, .3, 1.3, .8, fo=.6)), (1.25, -4, leva(167916, .2, 1.4, .95, [(0, .4), (.4, 1), (1.4, .1)])), *cam,
            (6.75, -2, leva(167916, .1, 1.2, 1.25, [(0, .2), (1.0, 1), (1.2, .3)])), (7.93, 3, src(439540, 0, .7, .85, fo=.5)), (7.93, 2, src(871034, .02, .5, .75, fo=.3)), (7.95, 1, boom(.4, 170, 60, 14, 8, 3)))
    return sala(m, 1.5, .18)


@serie('c_corta', -13.5, 4)
def _(k):
    # a corrente passa por dentro de um predio: ferro no concreto e o andar de cima indo embora
    i, a = [('parede', .02), (712918, .2), ('casa1', .1), (396813, 6.6)][k]
    m = mix(1.5, (0, 1, src(i, a, 1.8, [.95, 1.05, .85, 1][k], fo=1)), (0, 0, src([791469, 611672, 791469, 663920][k], [2.72, 4.9, 6.2, 16.7][k], .5, .8, fo=.25)), (0, 1, boom(.4, 180, 52, 15, 8, 3)), (0, -2, src(530486, .05, 1, [.8, .95, .7, .87][k], fo=.7)), *pedras(1.2, 8, -7, .06))
    return desenha(sala(m, 1.2, .17), (0, 0), (.2, 0), (.8, -6), (9, -10))


# ==================================================================================================== B: Lanca Invertida

@som('b_quebra', -8.6)
def _():
    # 0 s: a expansao em volta dele vira caco. Primeiro um estalo so; .08 s depois a casca inteira cede e chove vidro
    m = mix(3.8, (0, 2, src(846415, 7.4, .6, 1.1, fo=.3)), (0, 2, src(221528, .32, .6, .7, fo=.4)), (0, 1, src(817032, 19.0, .5, 1, fo=.3)), (.08, 3, src(244238, .28, 1.4, .62, fo=.9)), (.08, 2, src(336425, 0, 3.4, .7, fo=2)), (.08, 5, grave(2.2, 37, 3.4, 3.7, .06)), (.08, 1, src(653294, 0, 3, .95, fo=1.8)),
            (.12, 0, src('vidro', 0, 1.3, .7, fo=.8)), (.3, -1, src(536763, 0, 3, .8, fo=1.8)), (.55, -3, src(336425, 1.6, 2, 1.1, fo=1.2)), (.2, 0, dobra(361487, 14, 1.4, [(0, 1.6), (1.4, .8)], cai(1.4, .1))))
    return desenha(sala(reforca(m, 2.2), 2.2, .24), (0, -4), (.07, -5), (.08, 0), (.22, -1), (.29, -8), (.7, -5), (1.5, -8), (9, -14))


@som('b_avanca', -13.5)
def _():
    # 0 a .28 s: um passo de doze blocos e a ponta da lanca
    d = .3
    m = mix(d, (0, 2, src('passo', .05, .6, 1.15, fo=.2)), (0, 0, dobra(361487, 10, d, [(0, 1.3), (d, 2.1)], sobe(d, .3))), (.05, 0, src(320521, .05, .5, 1.05, fo=.2)), (.1, 0, src('soco_ar1', 0, .3, .9, fo=.1)))
    return sala(corta(m, d - .03, .02), .7, .14)


@som('b_estoca', -8)
def _():
    # .3 s: a estocada. Aco seco, e a linha de cento e quarenta blocos abre em .47 s
    m = mix(3.6, (0, 3, src('faca', .05, .6, .7, fo=.35)), (0, 2, src(395373, .18, .5, .7, fo=.3)), (0, 3, src(817032, 26.0, .8, .75, fo=.5)), (0, 1, src(434896, .08, .6, .7, fo=.4)), (0, 5, grave(2.4, 41, 3.4, 3.7, .05)), (0, 1, src('sniper', .0, 2, .8, fo=1.2)), (.01, 2, dobra(788737, 16.5, 1.4, [(0, 2.2), (1.4, .8)], cai(1.4, .08))),
            *[(.06 + .075 * i, -1 - .7 * i, src([222521, 'casa2', 703248, 222521, 711657, 703247][i], [6.4, 0, .02, 8.4, .02, .02][i], .9, .9 - .04 * i, fo=.45)) for i in range(6)], (.3, -1, leva(845932, 1, 3, 1, [(0, .2), (.3, .8), (3, 0)])), *pedras(2.4, 16, -8, .2, 1.2))
    return desenha(sala(reforca(m, 2.6), 1.8, .19), (0, 0), (.2, 0), (.6, -4), (1.6, -9), (9, -15))


# ==================================================================================================== V: Cacador de Feiticeiros

@som('v_mira', -11)
def _():
    # 0 a .8 s: some, aparece no fim da rua e agacha. O asfalto treme cada vez mais, o coracao dele nao muda de passo; no fim, um respiro
    d = .8
    e = [(0, .25), (.4, .55), (d, 1)]
    m = mix(d, (0, 1, src('soco_ar1', 0, .35, .8)), (0, 1, src(817032, 12.84, .5, 1.1, fo=.3)), (.05, 2, leva('tremor', 2, d - .05, 1.15, e)), (.05, 1, ronco(d - .05, [(0, 34), (d, 62)], e, [(0, 6), (d, 21)])), (.1, 1, leva(558254, 0, .6, .9, [(0, .3), (.6, 1)])), *[(t, 3, src(588575, 0, .5, .8)) for t in (.12, .5)], *[(.15 + .1 * i, -5 + .8 * i, src(222521, 1 + 1.3 * i, .3, 1.05, fo=.15)) for i in range(6)], (.3, -1, src(536187, 1.5, .5, .75, fi=.05, fo=.1)))
    return sala(corta(m, d - .07, .04), 1, .15)


@som('v_corre', -9)
def _():
    # .8 a 1.5 s: quarenta blocos em .7 s. O arranque, passos que quebram a rua, cada vez mais perto, e o asfalto rasgando atras
    d = .78
    e = [(0, .8), (.1, .7), (d, 1)]
    ps = [0, .17, .31, .43, .53, .62, .7]
    m = mix(d, (0, 2, src('canhao2', 0, 1, 1.05, fo=.7)), (0, 3, grave(.8, 46, 3, 3.5, .2)), (0, 2, dobra(361487, 16, d, [(0, 1.2), (d, 2.2)], e)), (0, 1, leva(431859, 1.4, d, 1.1, e, lo=45)), (0, 1, leva(389303, 9, d, 1.2, e)), *[(t, .3 * i, src(['monstro', 721601][i % 2], [.02, .68][i % 2], .5, 1.15 + .04 * i, fo=.25)) for i, t in enumerate(ps)], *[(t + .02, -3 + .4 * i, src(522099 if i % 2 else 321477, .01, .5, 1.05, fo=.25)) for i, t in enumerate(ps)])
    return sala(reforca(m, 1.6), 1, .15)


@som('v_salta', -9.2)
def _():
    # 1.55 s: o pe afunda e ele sobe setenta blocos em .8 s: o vento fica fino, longe, e quase para la em cima
    m = mix(1.15, (0, 2, src(669714, .1, 1.2, .7, fo=.7)), (0, 2, src('soco_l2', 0, 1.2, .7, fo=.7)), (0, 4, grave(1.0, 42, 3.4, 3.6, .06)), (0, 1, src(817032, 9.0, .6, .8, fo=.4)), (.02, 2, dobra(361487, 18, 1.1, [(0, 1.9), (1.1, 1)], [(0, 1), (.4, .5), (1.1, 0)])), (0, 0, src(703247, .02, 1, .9, fo=.6)), *pedras(.8, 8, -7, .08))
    return desenha(sala(reforca(m, 1.8), 1.3, .19), (0, 0), (.15, 0), (.5, -8), (1.05, -16), (9, -20))


@som('v_cai', -10.5)
def _():
    # 2.6 a 2.95 s: lanca na frente, setenta blocos em .35 s. O ar grita e some um instante antes de cravar
    d = .37
    e = [(0, .25), (.2, .6), (d, 1)]
    m = mix(d, (0, 2, dobra(361487, 15, d, [(0, 1.1), (d, 2.4)], e)), (0, 2, dobra(420387, 12.3, d, [(0, 1.4), (d, 3)], e)), (0, 0, dobra(846415, 7.45, d, [(0, .7), (d, 1)], e)), (0, 1, ronco(d, [(0, 90), (d, 48)], e, 26)))
    return sala(corta(m, d - .05, .03), .9, .17)


@som('v_crava', -7.3)
def _():
    # 2.95 s: a lanca crava. Ponta de aco, um instante depois a rua inteira afunda: cratera de 32, e o tremor volta aos .4 e .8 s
    m = mix(8.4, (0, 3, src('robo2', 0, .7, .7, fo=.4)), (0, 2, src('faca', .05, .5, .55, fo=.3)), (.03, 4, src(826217, .34, 4, .9, fo=2.6)), (.03, 4, src(870746, .24, 6.5, .62, fo=4)), (.03, 7, grave(5.2, 27, 3.8, 4, .04)), (.03, 3, src('grande1', 0, 5, .62, fo=3)), (.03, 2, src(147879, .0, 3, .7, fo=1.8)),
            (.08, 2, src('predio2', 1.4, 5, .72, fo=3)), (.4, 3, src('terra2', 0, 5, .62, fo=3)), (.4, 3, grave(2.8, 32, 2.8, 3.7, .06)), (.8, 1, src(653294, 0, 5, .7, fo=3)), (.05, 1, dobra(788737, 16.4, 3.4, [(0, 1.8), (3.4, .6)], cai(3.4, .15))), (.2, 1, leva(222521, .4, 4.6, .7, [(0, .5), (.4, 1), (4.6, 0)])), *pedras(5, 28, -9, .5, 1.3, .85))
    return desenha(sala(reforca(m, 4.2), 3, .24), (0, 0), (.35, -.5), (.4, 0), (1.2, -3), (2.8, -8), (5.5, -14), (12, -19))


@serie('v_tomba', -12.5, 3)
def _(k):
    # o predio racha na base e vai: 1.3 s de ferro torcendo e laje estalando, cada vez mais rapido
    d = 1.3
    e = [(0, .8), (.25, .55), (d, 1)]
    m = mix(d, (0, 2, src(['racha', 522099, 512243][k], [.02, 0, 2.2][k], 1.2, .7, fo=.7)), (.0, 1, dobra(238289, [0, .6, 1.3][k], d, [(0, .55), (d, .85)], e)), (0, 1, concreto(d, e, .8, .5 + .8 * k)), (0, 1, ronco(d, [(0, 36), (d, 58)], e, [(0, 5), (d, 13)])), (0, 1, ar(d, sobe(d, .05), .9, 5 + 3 * k)), *[(.12 + 1.0 * (i / 6) ** .7, -3 + .4 * i, src(222521, 1 + 1.2 * i + .4 * k, .5, .75, fo=.2)) for i in range(7)])
    return sala(m, 1.3, .18)


@serie('v_chao', -11.4, 3)
def _(k):
    # e deita na rua: o baque comprido, o vidro das janelas todas, a rua inteira de entulho
    a = [(712918, .1, .72), ('predio1', 7.6, .85), (396813, 21.3, .75)][k]
    m = mix(4.4, (0, 3, src(a[0], a[1], 3.6, a[2], fo=2)), (0, 2, src([222517, 653294, 826217][k], [.26, 0, .34][k], 3, [.7, .8, 1.1][k], fo=1.8)), (0, 5, grave(2.8, [33, 36, 31][k], 3.3, 3.7, .06)), (0, 1, src('casa1', 0, 2, .65, fo=1.2)), (.04, -4, src([536763, 244238, 336425][k], [.05, .3, 0][k], 2.4, .75, fo=1.4, hi=7500)),
            (.15, 0, leva(845932, .3, 4, .8, [(0, .4), (.3, 1), (4, 0)])), *pedras(3.2, 18, -8, .1, 1.3, .85))
    return desenha(sala(reforca(m, 2.8), 2.2, .22), (0, 0), (.3, 0), (1.1, -5), (2.8, -11), (9, -16))


# ==================================================================================================== o golpe pega

@serie('pega', -13, 3)
def _(k):
    # no corpo: osso e aco, sem brilho
    m = mix(.8, (0, 2, src(['soco1', 'socao', 'soco3'][k], [.08, .0, 0][k], .8, [.85, .95, .8][k], fo=.4)), (0, 1, src([530486, 244983, 434896][k], [.05, 0, .08][k], .7, [.95, 1, .8][k], fo=.4)), (0, 1, boom(.4, 180, 54, 16, 8, 3)), (.005, -3, src(554597, [14, 14.6, 15.2][k], .4, .9, fo=.2)))
    return sala(m, .8, .14)


# ====================================================================================================

if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = {n: (lambda f=f: clareia(f()), a, k) for n, (f, a, k) in SONS.items()}, set()
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/toji')
    pede = sys.argv[1:]
    nomes = [n for n in SONS if not pede or n in pede or n.split('_')[0] in pede]
    with Pool() as p:
        for r in p.imap(j.salva, nomes):
            print(r, flush=True)
