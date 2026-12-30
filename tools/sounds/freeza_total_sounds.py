#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Freeza Poder Total, o chefe final (sounds/freeza_total/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do
Stark) + graves sintetizados. As ferramentas sao as de gilgamesh_sounds.py, jinwoo_sounds.py e luffy_sounds.py.

Uso: python3 tools/sounds/freeza_total_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em freeza_total_fontes.md.

Outro nivel, outra voz: o Freeza SubAlma e fino, de vidro e taca. Este e o corpo a 100%: campo de forca, prato de bronze tocado com arco,
canhao de energia, e o planeta inteiro reclamando embaixo. Nenhuma explosao daqui toca na SubAlma nem se repete entre dois golpes dele.
O fio dos golpes grandes e o respiro antes da pancada: a carga corta um instante antes, e so a sala continua (corta).
Os tempos sao os do codigo (ticks / 20): FreezaTotal e FzEpic. Nada de chiado sintetico que sobe e nada de voz. Tudo some aos poucos.
"""
import os
import sys

import numpy as np
from scipy import signal

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from gilgamesh_sounds import SR, boom, coro, curve, db, mix, ronco, sala, src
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


# ---------- materia ----------

def campo(d, env, sp=1.0, a=2.0):
    """A voz dele a 100%: campo de forca pulsando e um prato de bronze tocado com arco, com os harmonicos que aparecem em caixinha."""
    x = leva(422245, a, d, sp, env)
    y = leva(215571, 2.6, d, .8 * sp, env, fi=.02) if d * .8 * sp < 8 else leva(402439, 6, d, sp, env)
    n = min(len(x), len(y))
    f = g.eq(np.tanh(3.2 * x[:n] + .3), 110, 1400)
    return .8 * x[:n] + .7 * y[:n] + .75 * f / (np.abs(f).max() + 1e-9)


def faisca(d, env, sp=1.0, a=0.0):
    """Ki estalando na casca: arco eletrico de verdade, abafado em cima para nao arranhar."""
    return leva(871766, a, d, sp, env, hi=7500)


def terra(d, env, sp=.8, a=6.0):
    """O chao se mexendo: rocha descendo a encosta e a terra rachando."""
    x, y = leva(702903, a, d, sp, env), leva(222521, .4 + .3 * R(), min(d, 11.5 / sp), sp, env)
    n = min(len(x), len(y))
    return x[:n] + .7 * y[:n]


def disco(d, env, vel, i=516593, a=6.0):
    """Lamina circular de verdade em rotacao livre, afinada para virar energia, com o zumbido do ki por dentro."""
    x = dobra(i, a, d, vel, env)
    z = ronco(d, [(t, 128 * v) for t, v in vel], env, 34)
    n = min(len(x), len(z))
    return x[:n] + .55 * z[:n]


# ==================================================================================================== Z: Kienzan Duplo

@som('z_forma', -14)
def _():
    # 0 a .75 s: os dois discos ganham giro em cima das maos, um um pouco atras do outro
    d = 1.5
    e = [(0, .15), (.7, 1), (d, .1)]
    m = mix(d, (0, 0, disco(d, e, [(0, .35), (.7, 1.0), (d, 1.0)])), (.07, -2, disco(d - .07, e, [(0, .3), (.7, 1.26), (d, 1.26)], 411222, 3.0)), (0, -1, campo(d, e, 1.3)), (0, -3, src('esfera', 0, 1.2, .9, fo=.8)), (.05, -6, faisca(1.2, [(0, .2), (.6, 1), (1.2, 0)], 1.1)))
    return sala(m, 1.2, .18)


@som('z_lanca', -11.5)
def _():
    # .75 s: os dois bracos descem e as serras saem, uma para cada lado
    m = mix(1.1, (0, 1, src('joga1', 0, .7, .9, fo=.4)), (0, 1, src('dash', 0, .9, .85, fo=.5)), (0, 0, disco(1.0, cai(1.0), [(0, 1.5), (1, .9)])), (.03, 0, disco(.9, cai(.9), [(0, 1.15), (.9, .7)], 411222, 4.0)), (0, 1, boom(.5, 170, 52, 13, 7, 3)), (0, -3, src(150950, 0, 1, .8, fo=.7)))
    return sala(m, 1.1, .17)


@som('z_voo', -16.5)
def _():
    # ate 4,5 s: as duas serras no ar, chegando e se afastando; some quando elas acabam
    d = 5.2
    e = [(0, .3), (.3, 1), (d - .9, .9), (d, 0)]
    t = g.T(d)
    a, b = disco(d, e, [(0, .9), (1.2, 1.12), (2.6, .95), (d, 1.1)], a=5.5), disco(d, e, [(0, 1.2), (1.5, .98), (3, 1.25), (d, 1.05)], 411222, 4.2)
    a, b = a * (.7 + .3 * np.sin(2 * np.pi * 7.3 * t[:len(a)])), b * (.7 + .3 * np.sin(2 * np.pi * 9.1 * t[:len(b)] + 1))
    return sala(mix(d, (0, 0, a), (0, -1, b), (0, -3, campo(d, e, 1.4)), (0, -8, faisca(d, e, 1.2, 2))), 1, .15)


@serie('z_corta', -9.8, 2)
def _(k):
    # a serra pega: o corte limpo, o metal cantando e o corpo
    m = mix(1.2, (0, 2, src([370204, 'katana'][k], [0, .13][k], .7, [.7, .8][k], fo=.4)), (0, 1, src([522168, 504615][k], [0, .13][k], .8, [.8, .75][k], fo=.5)), (0, 0, disco(.5, cai(.5), [(0, 1.7 - .3 * k), (.5, .6)], [516593, 411222][k], 5)), (0, 3, grave(.9, 50, 3, 3.4, .07)), (.01, -2, src(846415, [2.66, 7.4][k], 1.3, .8, fo=.9)))
    return sala(reforca(m, 1.4, bate=[0]), 1.1, .18)


@som('z_pedra', -12.2)
def _():
    m = mix(1.1, (0, 1, src(522098, .03, 1, .85)), (0, 1, disco(.45, cai(.45), [(0, 1.4), (.45, .4)])), (0, 1, boom(.6, 160, 48, 13, 6, 3)), (0, -1, src(193429, 0, 1.2, .9, fo=.7)), *pedras(.7, 5, -8, .05))
    return sala(m, 1.1, .17)


@som('z_proprio', -8.4)
def _():
    # o disco volta e corta ele mesmo: a energia dele falha e o corpo cede
    m = mix(2.2, (0, 2, src('espadao', .06, 1.4, .65, fo=1)), (0, 2, src(607909, .85, .9, .7, fo=.6)), (0, 4, grave(1.7, 40, 3.2, 3.6, .06)), (0, 0, disco(.8, cai(.8), [(0, 1.8), (.8, .3)])), (.02, 0, dobra(422245, 6, 1.6, [(0, 1.6), (1.6, .3)], cai(1.6))), (.05, -1, src(403252, .78, 1.4, .7, fo=.8)), (0, -2, src(18654, 0, 3, .7, fo=2)))
    return sala(reforca(m, 2.4, bate=[0]), 1.6, .2)


# ==================================================================================================== X: Ilha Colossal

@som('x_racha', -12)
def _():
    # 0 a .6 s: a mao fecha no ar e o chao racha em volta do pedaco que ele escolheu
    d = .62
    e = [(0, .4), (d, 1)]
    m = mix(d, (0, 1, src('racha', .02, 1.6, .8, fo=.8)), (0, 1, terra(d, e, .7, 1)), (0, 0, campo(d, e, 1.1)), (0, 1, boom(.7, 120, 40, 10, 4, 3)), *[(.12 + .1 * i, -2 + .6 * i, src(157804, [.1, 1.2, 2.3, 3.1][i], .8, .75, fo=.4)) for i in range(4)])
    return sala(m, 1.3, .2)


@som('x_arranca', -10)
def _():
    # .6 a 2.4 s: a colina inteira sai pela raiz e sobe 36 blocos, pingando terra e pedra
    d = 2.5
    e = [(0, 1), (.9, .8), (d, .35)]
    m = mix(d, (0, 2, src('terra1', 0, 3, .75, fo=1.6)), (0, 2, src(431859, .45, 3.4, .8, fo=1.8, lo=45)), (0, 4, grave(2.2, 35, 3, 3.5, .1)), (.0, 1, terra(d, e, .72, 9)), (.03, 0, src(645349, .25, 1, .55, fo=.7)), (.15, -1, src(869103, 3.5, 2.6, .7, fo=1.4)),
            (.1, 0, campo(d - .1, [(0, .3), (1.2, .9), (d - .1, .5)], .9)), (.1, 0, leva(389303, .3, d - .1, .9, [(0, 1), (d - .1, .7)])), (0, 0, ronco(d, [(0, 34), (d, 50)], e, [(0, 9), (d, 4)])), *pedras(2.1, 16, -9, .25))
    return desenha(sala(reforca(m, 2.8), 2.2, .22), (0, 0), (.22, 0), (.7, -7), (1.8, -10), (9, -12))


@som('x_lanca', -11.5)
def _():
    # 2.45 a 3.3 s: a montanha cai. O ar embaixo dela range, e um instante antes de bater nao se ouve nada
    d = .85
    e = [(0, .35), (.3, .6), (d, 1)]
    m = mix(d, (0, 1, src('soco_lento3', .3, 1.2, .55, fo=.5)), (0, 1, boom(.6, 110, 36, 9, 5, 3)), (0, 2, dobra(162408, 6.5, d, [(0, .9), (d, .5)], e)), (0, 1, terra(d, e, .6, 14)), (0, 1, ronco(d, [(0, 70), (d, 34)], e, [(0, 7), (d, 19)])), (0, -1, leva(675708, 5, d, .7, e)))
    return sala(corta(m, d - .07, .05), 1.3, .16)


@som('x_esmaga', -8)
def _():
    # 3.3 s: a ilha esmaga o chao, se parte e escorre por tres segundos
    m = mix(5.4, (0, 3, src(366086, .02, 9, .85, fo=5)), (0, 2, src(741173, 0, 5, .72, fo=3)), (0, 6, grave(3.6, 31, 3.5, 3.9, .05)), (0, 2, src('predio2', 0, 5, .7, fo=3)), (.02, 2, src(512243, 2.2, 2.6, .7, fo=1.4)), (.18, 1, leva(438683, 6, 5, .8, [(0, .2), (.5, 1), (2.4, .7), (5, 0)])),
            (.35, 0, leva(675737, 28, 4.8, .85, [(0, .3), (.6, 1), (4.8, 0)])), *pedras(3.4, 26, -8, .2, 1.2, .9))
    return desenha(sala(reforca(m, 3.6), 2.6, .22), (0, 0), (.5, 0), (1.4, -6), (4, -11), (9, -16))


@som('x_quebra', -8.4)
def _():
    # alguem acerta a ilha no ar: ela estoura e chove pedra
    m = mix(3.2, (0, 2, src(530163, 0, 5, .85, fo=3)), (0, 2, src(332059, 0, 1.8, .6, fo=1)), (0, 4, grave(2, 40, 3.2, 3.6, .06)), (0, 1, src(554148, .05, 3, .8, fo=1.6)), (0, 0, dobra(422245, 6, 1.0, [(0, 1.8), (1, .4)], cai(1.0))), *pedras(2.6, 18, -7, .2))
    return desenha(sala(reforca(m, 2.4), 2, .21), (0, 0), (.4, 0), (1.3, -5), (9, -9))


# ==================================================================================================== C: Rajada Mortal

@som('c_mira', -14.5)
def _():
    # 0 a .7 s: o dedo aponta, seis linhas no chao. Fino e parado, e corta antes do primeiro tiro
    d = .74
    e = sobe(d, .2)
    m = mix(d, (0, 0, src(265210, 1, 1.4, 1.9, fi=.05, fo=.05)), (0, 0, campo(d, e, 1.7)), (0, 0, dobra(393066, 1, d, [(0, .5), (d, 1.1)], e, hi=6500)), (0, 0, boom(.4, 150, 60, 12, 8)), (.6, -3, src('aperta', 0, .3, .7, fo=.1)))
    return sala(corta(m, d - .05, .03), 1, .18)


@som('c_rajada', -8.8)
def _():
    # .75 s: seis raios em .3 s, cada um abre um buraco la na frente. O ultimo pesa
    c = []
    for i in range(6):
        t = .05 * i
        k = [(160880, 0, 1.25), (331240, 1.6, .7), (567308, 0, .9), (331240, 6.4, .62), (160880, 0, 1.05), (331240, 9.62, .6)][i]
        c += [(t, 1 if i in (0, 5) else -2, src(k[0], k[1], 1, k[2], fo=.6)), (t, -2, boom(.22, 420, 90, 26, 14, 3)), (t, -4, src(['choque2', 'choque1'][i % 2], .03, .5, 1 + .08 * i, fo=.3)),
              (t + .02, -3 + (4 if i == 5 else 0), src([193429, 251759, 193429, 522098, 193429, 251759][i], [0, .06, 0, .03, 0, .06][i], 1.4, [1, 1.1, .85, 1, .95, .8][i], fo=.9))]
    m = mix(2.0, *c, (.25, 3, grave(1.6, 42, 3, 3.5, .06)), (.05, 0, src('ki_tiro', 0, 1.4, .8, fo=.9)), *pedras(1.3, 12, -9, .12))
    return desenha(sala(reforca(m, 1.8), 1.5, .19), (0, 0), (.45, 0), (1.2, -6), (9, -9))


@serie('c_pega', -14, 2)
def _(k):
    m = mix(.7, (0, 1, src(['bate4', 'bate7'][k], 0, .8, [.95, 1.05][k])), (0, 0, src('choque1', .03, .5, [.9, 1.05][k], fo=.3)), (0, 1, boom(.4, 180, 56, 16, 8, 3)), (0, -2, src(504615, .13, .5, 1, fo=.3)))
    return sala(m, .8, .15)


# ==================================================================================================== B: Blitz da Cauda

@som('b_some', -14)
def _():
    # .2 a .55 s: ele some e o circulo fecha nas costas do alvo; o ar prende
    d = .5
    m = mix(d, (0, 1, src('tp2', 0, .9, .85, fo=.4)), (0, -1, src('golpe1', .08, .35, 1.1)), (.06, 0, campo(.42, [(0, .2), (.42, 1)], 1.8)), (.06, 0, ronco(.4, [(0, 52), (.4, 88)], [(0, .2), (.4, 1)], 13)))
    return sala(m, .9, .2)


@som('b_rabo', -11.5)
def _():
    # .55 s: o rabo corta o ar. Couro de verdade, grave, estala aos .15 s, na hora do golpe
    m = mix(.8, (0, 1, src('soco_ar2', .02, .6, .6, fo=.3)), (0, 0, src(421094, .1, .8, .7, fo=.4)), (.05, 0, src('golpe3', .1, .4, .7)), (.09, 2, src(529925, .15, .35, .7, fo=.2)), (.14, -1, src(794514, 0, 1.2, .8, fo=.8)))
    return sala(m, .9, .16)


@som('b_acerta', -9.8)
def _():
    # .7 s: a rabada pega e joga para cima
    m = mix(1.3, (0, 2, src('chutao', 0, 1.2, .72)), (0, 2, src(399183, .09, .4, .7, fo=.2)), (0, 1, src('chicotada5', .06, .7, .75, fo=.4)), (0, 4, grave(1.2, 46, 3.2, 3.5, .07)), (0, -1, src(554597, 14, .7, .8, fo=.4)), (.08, 0, dobra(361487, 15, .9, [(0, 1.2), (.9, .8)], cai(.9, .06))))
    return desenha(sala(reforca(m, 2, bate=[0]), 1.1, .17), (0, 0), (.12, 0), (.45, -9), (9, -12))


@som('b_volta', -13)
def _():
    # .85 a 1.3 s: some de novo e aparece la em cima
    d = .5
    m = mix(d, (0, 1, src('tpbills', 0, .8, 1.1, fo=.4)), (0, 0, boom(.4, 130, 54, 13, 8)), (.06, 0, campo(.4, [(0, .3), (.4, 1)], 2.1)), (.3, 0, src('tp2', 0, .5, 1.25, fo=.3)))
    return sala(m, .9, .2)


@som('b_calcanhar', -8.4)
def _():
    # 1.3 s: o calcanhar enterra o alvo
    m = mix(2.6, (0, 2, src('soco_l2', .0, 1.4, .65, fo=.8)), (0, 2, src(348243, 0, .4, .6)), (0, 2, src(741174, 0, 3, 1.1, fo=2)), (0, 5, grave(2.1, 37, 3.5, 3.7, .05)), (.01, 1, src(522099, 0, 1.2, .7)), (.03, 1, src(336023, .78, 2.6, .85, fo=1.4)), *pedras(1.9, 13, -8, .12))
    return desenha(sala(reforca(m, 2.8, bate=[0]), 1.8, .2), (0, 0), (9, 0))


# ==================================================================================================== Shift+Z: Onda Imperial

@som('sz_junta', -12)
def _():
    # 0 a .6 s: ele abre os bracos, flutua, e tudo em volta e puxado para o peito dele
    d = .62
    e = sobe(d, .25, .6)
    m = mix(d, (0, 0, boom(.7, 100, 38, 9, 4, 3)), (0, 1, campo(d, e, 1.15)), (0, 0, src('bigpush', 0, .9, .8, fi=.05, fo=.1)), (0, 1, ronco(d, [(0, 40), (d, 84)], e, [(0, 7), (d, 24)])), (0, -1, terra(d, e, .9, 3)), (.05, -4, faisca(d - .05, e, .9, 4)))
    return sala(corta(m, d - .07, .04), 1.2, .2)


@som('sz_onda', -8.2)
def _():
    # .6 s: a bolha estoura para fora. Um estrondo sonico duplo, seco, e o chao indo embora com ela.
    # 437881: de .3 a 1.2 s o locutor fala o nome do efeito; o estrondo so comeca em 2.15
    m = mix(3.2, (0, 3, src(668561, 1.88, 3.6, .9, fo=2.2)), (0, 2, src(437881, 2.15, 2.8, .8, fo=2)), (.01, -1, faisca(1.1, cai(1.1, .02), .7, 6)), (0, 5, grave(2.6, 38, 3.4, 3.7, .05)), (0, 1, src(468904, 0, 5, .95, fo=3)), (.02, 1, src('launch', 0, 1.8, .7, fo=1)), (.04, 1, leva(702903, 8, 2.4, .9, cai(2.4, .08))), (0, 0, dobra(422245, 6, 1.4, [(0, 2), (1.4, .4)], cai(1.4))), *pedras(2, 14, -8, .1))
    return desenha(sala(reforca(m, 2.8), 2.1, .23), (0, 0), (.45, 0), (1.4, -6), (9, -10))


# ==================================================================================================== V: Chuva de Ki

@som('v_sobe', -13.5)
def _():
    # 0 a .6 s: ele sobe oito blocos e as duas maos acendem
    d = 1.0
    e = [(0, .5), (.55, 1), (d, .2)]
    m = mix(d, (0, 0, src('voo', 0, 1.2, .85, fo=.6)), (0, 0, campo(d, e, 1.4)), (0, 1, boom(.6, 130, 46, 11, 6, 3)), (.3, -1, src('esfera', 0, 1, 1.2, fo=.6)), (.35, -4, faisca(.6, [(0, .3), (.2, 1), (.6, 0)], 1.2, 6)))
    return sala(m, 1.2, .2)


@serie('v_bola', -20.5, 5)
def _(k):
    # uma bola a cada .1 s, trinta: curta, redonda, sem agudo para nao cansar
    v = [1, 1.12, .92, 1.06, .97][k]
    return sala(mix(.32, (0, 0, src([144887, 331240, 144887, 331240, 450768][k], [0, 1.6, 0, 11.22, 0][k], .5, .85 * v, fo=.25, hi=6000)), (0, 0, boom(.2, 330 * v, 95, 22, 14, 2.4)), (0, -4, src('ki_tiro', .02, .4, 1.3 * v, fo=.25))), .6, .13)


@serie('v_bate', -17.5, 6)
def _(k):
    # a bola estoura no chao .6 s depois: cada uma de um estouro diferente
    i, a, v = [(193429, 0, 1), (251759, .07, 1.35), (522098, .03, 1.1), ('exp1', 0, 1.3), (371121, .1, 1.2), (193429, 0, .8)][k]
    return sala(mix(.42, (0, 1, src(i, a, 1, v, fo=.6)), (0, 0, boom(.35, 210, 58, 18, 9, 3)), (.01, -3, src('choque2', .03, .4, 1.1 + .05 * k, fo=.25)), *pedras(.4, 3, -8, .04, sp=1.2)), .5, .1)


# ==================================================================================================== Shift+X: Death Ball

@som('sx_sobe', -13)
def _():
    # 0 a .8 s: ele sobe vinte blocos, sem pressa. O ar desce
    d = 1.1
    e = [(0, .6), (.6, 1), (d, .3)]
    m = mix(d, (0, 1, boom(1, 110, 34, 8, 3.4, 3)), (0, 0, src('voo', 0, 1.5, .7, fo=.7)), (0, 0, campo(d, e, .9)), (0, 0, leva(361487, 3, d, .7, e, hi=3200)), (0, -2, src(18654, 0, 2.4, .5, fo=1.4)))
    return sala(m, 1.7, .25)


@som('sx_junta', -12.5)
def _():
    # .85 a 3.2 s: a bola cresce ate dezoito blocos em cima do dedo. O ceu fecha: um coro escuro desafinado, o bronze e o raio na casca
    d = 2.42
    e = [(0, .12), (.6, .45), (1.6, .8), (d, 1)]
    m = mix(d, (0, 1, campo(d, e, .75)), (0, 1, leva(268577, 2, d, 1.1, e)), (0, 0, coro(d, (55, 82.4, 110, 116.5), e)), (0, 1, ronco(d, [(0, 31), (d, 56)], e, [(0, 3), (d, 17)])), (0, 0, leva(675708, 2, d, .65, e)), (.2, -2, faisca(d - .2, e, .7, 1)), (.3, -1, terra(d - .3, e, .65, 12)),
            *[(t, -4 + 2 * i, src(574412, [1.6, 5, 9][i], 1.4, .7, fo=.9)) for i, t in enumerate((.7, 1.35, 1.9))])
    return sala(corta(m, d - .05, .04), 1.8, .24)


@som('sx_solta', -9.8)
def _():
    # 3.25 s: o dedo desce. So isso, e aquele peso todo vem junto
    m = mix(1.8, (0, 2, src(814049, .15, 2.6, .75, fo=1.6)), (0, 4, grave(1.7, 34, 3.2, 3.5, .08)), (0, 1, src('soco_lento1', .1, 1.6, .55, fo=.9)), (0, -1, src(18654, 0, 3.4, .42, fo=2.4)), (0, 0, src('grav2', 0, 1.6, .8, fo=1)))
    return sala(reforca(m, 2, bate=[0]), 1.8, .23)


@som('sx_voo', -14)
def _():
    # a queda, de 1 a 3 s: cada vez mais perto; o jogo corta quando encosta
    d = 3.4
    e = [(0, .3), (1.2, .8), (2.8, 1), (d, 0)]
    return sala(mix(d, (0, 1, leva(268577, 6, d, .9, e)), (0, 1, dobra(162408, 5, d, [(0, .75), (d, .42)], e)), (0, 0, campo(d, e, .8)), (0, 1, ronco(d, [(0, 60), (d, 36)], e, [(0, 8), (d, 15)])), (0, -2, faisca(d, e, .75, 3)), (0, -1, coro(d, (55, 58.3, 82.4, 110), e))), 1.6, .2)


@som('sx_encosta', -9.6)
def _():
    # encosta e afunda por .9 s: o chao amassa, acende, incha. E cala
    d = .9
    e = [(0, .6), (.3, .7), (d, 1)]
    m = mix(d, (0, 3, src('penhasco', .6, 1.6, .7, fo=.4)), (0, 3, grave(1.3, 36, 3, 3.6, .2)), (0, 2, src(522099, 0, 1.2, .55)), (.02, 2, terra(d - .02, e, .62, 18)), (0, 1, leva(474852, 3, d, .8, [(0, .2), (d, 1)])), (.05, 1, ronco(d - .05, [(0, 34), (d, 78)], [(0, .3), (d, 1)], [(0, 8), (d, 27)])), (.1, 0, campo(d - .1, [(0, .2), (d - .1, 1)], 1.2)),
            *[(.12 + .13 * i, -1 + .4 * i, src(222521, 1 + 1.7 * i, .6, .7, fo=.3)) for i in range(5)])
    return sala(corta(m, d - .09, .05), 1.2, .17)


@som('sx_explode', -7.6)
def _():
    # a bola abre por dentro: o planeta leva. Primeiro o estalo, o corpo, e os tremores aos .4 e .8 s; a fumaca rola ate o fim
    m = mix(9.0, (0, 4, src(741175, 0, 12, .8, fo=7)), (0, 3, src(259300, 0, 9, .7, fo=6)), (0, 7, grave(5.4, 28, 3.7, 4, .04)), (0, 2, src(840628, .62, 3, .7, fo=1.8)), (0, 1, src('exp4', 0, 3, .6, fo=2)), (.4, 3, src(320782, .2, 9, .75, fo=6)), (.4, 3, grave(3, 33, 2.6, 3.7, .06)),
            (.8, 2, src(476225, 0, 9, .8, fo=6)), (.1, 1, leva(702903, 0, 7.5, .7, [(0, .2), (.8, 1), (3, .6), (7.5, 0)])), (.5, 0, leva(494827, .2, 5, .55, [(0, 0), (.7, 1), (5, 0)])), (1.6, -1, leva(474850, 2, 6.5, .7, [(0, 0), (1.5, 1), (6.5, 0)])), *pedras(5, 26, -10, .6, 1.3, .85))
    return desenha(sala(reforca(m, 4.4), 3.2, .25), (0, 0), (.35, -.5), (.4, 0), (1.2, -2), (2.6, -7), (5, -12), (12, -18))


# ==================================================================================================== Shift+C: Corte do Planeta

@som('sc_sobe', -13.5)
def _():
    # 0 a .45 s: ele sobe com o dedo apontado
    d = .47
    e = sobe(d, .3)
    m = mix(d, (0, 0, src('voo', .05, .8, 1, fo=.3)), (0, 1, campo(d, e, 1.5)), (0, 0, boom(.5, 140, 50, 12, 7, 3)), (0, 0, dobra(440147, 3.9, d, [(0, .7), (d, 1.15)], e)))
    return sala(corta(m, d - .04, .03), 1, .18)


@som('sc_varre', -8.6)
def _():
    # .45 a 1.35 s: o raio vira lamina e abre a vala, de uma ponta a outra. Termina em pedra quente estalando, baixinho
    d = 1.0
    e = [(0, .8), (.1, 1), (.88, 1), (d, 0)]
    m = mix(d, (0, 2, src(152322, 0, 1.6, 1.6, fo=.5, lo=60)), (0, 2, src(160880, 0, 1.2, .8, fo=.8)), (0, 1, leva(575804, .4, d, .62, e)), (0, 2, leva(501172, 6, d, .45, e, hi=6500)), (.02, 2, terra(d - .02, e, .9, 10)), (0, 1, ronco(d, [(0, 90), (d, 58)], e, 29)), (0, 2, grave(1, 48, 3, 3.5, .15)), *pedras(.9, 9, -5, .06))
    q = mix(1.0, (.9, -12, leva(883450, 2, .5, 1.2, [(0, 0), (.1, 1), (.5, 0)])), (.95, -14, src(222521, 3, .4, 1.4, fo=.2)))
    m[:len(q)] += q[:len(m)]
    return sala(m, 1.1, .16)


@som('sc_corrente', -8.8)
def _():
    # 1.8 s: dez explosoes em .68 s, uma empurrando a outra. Cada uma de um estouro diferente, e sobem ate a ultima
    f = [(560510, .02, 1), (530163, .03, 1.05), (741173, 0, 1.25), (165808, 2.13, .9), (560510, 3.0, .85), (251759, .07, .8), (132929, .1, .9), ('exp2', 0, .85), (560510, 8.0, .75), (741174, 0, 1.0)]
    c = []
    for i, (k, a, v) in enumerate(f):
        t = .075 * i
        c += [(t, -4 + .4 * i, src(k, a, 1.6, v, fo=1.2)), (t, -4 + .35 * i, boom(.34, 200, 50, 17, 9, 3.2)), (t + .02, -9, src([711657, 703247, 522098, 703248, 332058][i % 5], .02, .8, .8, fo=.4))]
    m = mix(1.7, *c, (0, 2, grave(1.4, 40, 2.6, 3.5, .1)), (0, 0, leva(494827, .2, 1.4, .8, [(0, .2), (.7, 1), (1.4, 0)])))
    return desenha(sala(reforca(m, 2.2), 1.6, .18), (0, -3), (.68, 0), (.85, -3), (1.6, -10), (9, -14))


@som('sc_ultima', -7.8)
def _():
    # 2.55 s: a maior, na ponta. O canion desaba para dentro
    m = mix(5.6, (0, 3, src(177556, 7.54, 9, .85, fo=5)), (0, 2, src('exp3', 0, 4, .65, fo=2.6)), (0, 6, grave(4, 30, 3.6, 3.9, .05)), (0, 1, src(273718, 41, 4.4, .6, fo=3)), (.1, 1, src(721600, .1, 6, .75, fo=3.4)), (.3, 1, leva(438683, 20, 5, .85, [(0, .2), (.6, 1), (5, 0)])), *pedras(3.8, 22, -9, .3, 1.2, .9))
    return desenha(sala(reforca(m, 3.6), 2.6, .23), (0, 0), (.5, 0), (1.5, -6), (4, -12), (9, -16))


# ==================================================================================================== Shift+B: Dois Dedos

@som('sb_gesto', -13.5)
def _():
    # 0 a .3 s: so dois dedos. Pano, um estalo seco e a pressao caindo
    m = mix(1.1, (0, -3, src('manto', 0, .6, 1)), (.08, 0, src('aperta', 0, .4, .6, fo=.2)), (.08, 1, boom(.9, 90, 32, 8, 3.4, 3)), (.08, 0, campo(.9, cai(.9, .05), 1.0)), (.08, -2, src(18654, 0, 2.4, .6, fo=1.5)))
    return sala(m, 1.6, .25)


@som('sb_racha', -10)
def _():
    # .3 a 1.8 s: o chao racha em brasa e treme cada vez mais, as pedras boiam, jatos escapam. No fim, um respiro
    d = 1.5
    e = [(0, .35), (.5, .5), (d, 1)]
    m = mix(d, (0, 2, src(222521, .6, 2, .75, fo=.8)), (0, 1, terra(d, e, .75, 10)), (0, 2, leva(531699, 5, d, .9, e)), (0, 1, ronco(d, [(0, 33), (d, 72)], e, [(0, 5), (d, 25)])), (0, 0, leva(203281, 4, d, 1.4, e, lo=45)), (.2, 1, dobra(222642, .2, d - .2, [(0, .7), (d - .2, 1.3)], sobe(d - .2, .1))),
            *[(.25 + 1.1 * (i / 7) ** .8, -7 + .7 * i, src(90143, 0, .8, .6 + .06 * (i % 4), fo=.4, hi=7000)) for i in range(7)], *[(.1 + .17 * i, -4 + .5 * i, src(157804, [.1, 1.2, 2.3, 3.1][i % 4], .7, .7, fo=.3)) for i in range(8)])
    return sala(corta(m, d - .1, .05), 1.3, .17)


@som('sb_sobe', -8)
def _():
    # 1.8 s: a coluna de fogo sai inteira do chao, sessenta blocos. Um vulcao: o estouro, o rugido que sobe e as pedras voltando
    d = 6.6
    m = mix(d, (0, 3, src(675740, 7.44, 8, .82, fo=5)), (0, 6, grave(4.4, 32, 3.6, 3.9, .05)), (0, 2, src('explosao', 1.18, 3, .65, fo=2)), (0, 2, src('foguete', 0, 5, .6, fo=3)), (.03, 2, leva(490166, 1.2, 4.6, .6, [(0, .3), (.3, 1), (2, .7), (4.6, 0)])), (.05, 1, leva(710561, 8, 6, .8, [(0, .3), (.4, 1), (6, 0)])),
            (.1, 0, leva(323496, .4, 3.2, .6, [(0, .3), (.4, 1), (3.2, 0)])), *pedras(3.2, 22, -9, 1.4, 1.0, .85))
    return desenha(sala(reforca(m, 3.8), 2.8, .23), (0, 0), (.9, -.5), (2.2, -5), (4.5, -10), (10, -16))


# ==================================================================================================== Shift+V: Poder Total

@som('sv_incha', -9.8)
def _():
    # 0 a 2.3 s: o corpo incha ate 100%. Couro e corda no limite, o coracao, a aura crescendo, o chao afundando embaixo dele
    d = 2.3
    e = [(0, .2), (1.0, .55), (d, 1)]
    bate = [.1, .62, 1.08, 1.46, 1.78, 2.04]
    m = mix(d, (0, 1, campo(d, e, .95)), (0, 1, dobra(536187, 1, d, [(0, .55), (d, .85)], e)), (0, -1, leva(676001, 8, d, .6, e)), (0, 1, ronco(d, [(0, 32), (d, 74)], e, [(0, 4), (d, 22)])), (0, 1, terra(d, e, .7, 17)), (.1, 0, leva(386560, 8, d - .1, .7, sobe(d - .1, .1))), (.3, -2, faisca(d - .3, sobe(d - .3), .8, 2)),
            *[(t, 1 + .5 * i, src(588575, 0, .8, .62 + .03 * i)) for i, t in enumerate(bate)], *[(t, -2 + .5 * i, boom(.5, 100, 40, 11, 7, 4)) for i, t in enumerate(bate)])
    return sala(corta(m, d - .07, .04), 1.5, .2)


@som('sv_pulso', -8.6)
def _():
    # 2.3 s: 100%. Um pulso so, e a aura fica acesa
    m = mix(3.0, (0, 3, src(785927, 0, 3.4, .65, fo=2.4)), (0, 2, src(814049, .15, 4, .9, fo=2.6)), (0, 5, grave(2.6, 35, 3.5, 3.8, .06)), (0, 1, src('transoco', 0, 2, .7, fo=1.2)), (.02, 1, leva(490166, 3, 2.6, .7, [(0, .2), (.15, 1), (2.6, 0)])), (.05, 0, campo(2.6, cai(2.6, .15), 1.1)), *pedras(1.6, 9, -8, .1))
    return desenha(sala(reforca(m, 2.6), 2.2, .24), (0, 0), (.18, 0), (.5, -11), (1.2, -15), (9, -18))


@som('sv_bolinha', -14.5)
def _():
    # 2.6 a 3.5 s: a bolinha vermelha nasce na palma (.55 s) e cai para dentro do planeta (.35 s). Pequena de proposito
    d = .92
    e = [(0, .3), (.5, 1), (.57, .8), (d, .3)]
    m = mix(d, (0, 0, dobra(396293, 9, d, [(0, .9), (.55, 1.3), (d, .5)], e)), (0, 1, src('esfera', 0, 1.2, .75, fo=.7)), (0, 0, ronco(d, [(0, 60), (.55, 110), (d, 44)], e, 19)), (0, -5, faisca(.6, [(0, .2), (.5, 1), (.6, 0)], 1.3, 8)), (.55, 0, dobra(506313, .6, .37, [(0, 1.1), (.37, .8)], [(0, .5), (.37, 1)])))
    return sala(m, 1.4, .24)


@som('sv_entra', -10.5)
def _():
    # 3.5 s: ela some no chao. Um buraco fundo, e .25 s de nada
    m = mix(.9, (0, 2, src(659911, 0, .9, .6, fo=.5)), (0, 2, boom(.8, 130, 30, 9, 4, 3.4)), (0, 0, src(105287, .02, 1, .6, fo=.6)), (.02, 0, src(529300, .3, .9, .5, fo=.5)))
    return sala(desenha(m, (0, 0), (.12, 0), (.24, -9), (2, -12)), 1.8, .26)


@som('sv_abre', -8.2)
def _():
    # 3.75 s: Namek comeca a morrer. Estoura no fundo, a lava sobe e as rachaduras correm por 2.2 s
    m = mix(6.2, (0, 3, src(320782, 0, 8, .62, fo=5)), (0, 2, src('grande2', 0, 5, .75, fo=3)), (0, 6, grave(4.2, 30, 3.4, 3.9, .06)), (.04, 2, leva(222521, .3, 4.4, .62, [(0, .5), (.3, 1), (2.2, .8), (4.4, 0)])), (.1, 1, leva(431859, 1.2, 4.2, .9, [(0, .2), (.5, 1), (2.2, .6), (4.2, 0)], lo=45)), (.2, 1, leva(474852, 8, 5.4, .8, [(0, 0), (.8, 1), (5.4, 0)])),
            *[(.15 + 2.1 * (i / 10) ** 1.2, -3 - .4 * i, src(157804, [.1, 1.2, 2.3, 3.1, 4][i % 5], .9, .62 + .04 * (i % 3), fo=.5)) for i in range(11)], (.9, -4, coro(4.4, (49, 51.9, 73.4, 98), [(0, 0), (1.2, 1), (4.4, 0)])), *pedras(3, 14, -10, .4))
    return desenha(sala(reforca(m, 3.4), 2.8, .24), (0, 0), (.5, 0), (1.4, -4), (3.2, -9), (9, -15))


@som('sv_aviso', -21)
def _():
    # .8 s antes de cada jorro: a lava fervendo embaixo do pe. Baixo, porque toca a luta inteira
    d = .85
    e = sobe(d, .15)
    return sala(corta(mix(d, (0, 0, leva(882271, .6, d, .75, e)), (0, 0, leva(531699, 6.5, d, 1, e)), (0, -1, ronco(d, [(0, 40), (d, 66)], e, 12)), (.1, -6, leva(883450, 6, d - .1, 1.5, e, lo=200))), d - .05, .04), .8, .14)


@serie('sv_jorro', -13.5, 4)
def _(k):
    # o jorro: agua do mar entrando em pedra, grave, com fogo por dentro. Quatro, para nao cansar em cinco minutos
    a, i, v = [(1.0, 'fogo1', 1), (10.5, 186932, .9), (12.0, 273718, 1.1), (4.3, 'fogo3', .8)][k]
    b = [0, .3, 41, 0][k]
    m = mix(1.5, (0, 1, leva(222642, a, 1.5, [.85, .95, .78, .9][k], [(0, .5), (.08, 1), (.6, .7), (1.5, 0)])), (0, 1, src(i, b, 1.8, v, fo=1.1)), (0, 1, boom(.6, 140, 44, 12, 6, 3)), (.01, -3, src(90143, 0, 1, .6, fo=.7, hi=6000)), (.1, -1, leva(474850, 3 + 4 * k, 1.2, 1.3, cai(1.2, .1))), *pedras(.9, 4, -9, .15))
    return sala(m, 1.2, .17)


# ====================================================================================================

if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = {n: (lambda f=f: clareia(f()), a, k) for n, (f, a, k) in SONS.items()}, set()
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/freeza_total')
    pede = sys.argv[1:]
    nomes = [n for n in SONS if not pede or n in pede or n.split('_')[0] in pede]
    with Pool() as p:
        for r in p.imap(j.salva, nomes):
            print(r, flush=True)
