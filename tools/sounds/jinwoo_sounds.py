#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Sung Jinwoo (sounds/jinwoo/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do Stark) + graves
sintetizados. As ferramentas (src, mix, sala, master...) sao as de gilgamesh_sounds.py.

Uso: python3 tools/sounds/jinwoo_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em jinwoo_fontes.md.

A voz dele: a sombra respira e cochicha (o exercito inteiro la embaixo), as adagas sao aco curto e seco, e o poder do Monarca e
grave estourado. Nas tecnicas mais fortes (V, Shift V, Erga-se, a capa, os esmagamentos do X, o final do Z, o cone do Shift C)
o grave e reforcado de proposito (pedido do Stark, 2026-12-25): reforca() sobe a base e cria harmonicos dela, para o peso
aparecer ate em caixinha pequena, e grave() e a nota longa que fica tremendo depois da pancada.
Nada de chiado sintetico que sobe: o que se mexe no ar e gravacao de espada, pano, asa, vento ou bicho.
Os tempos sao os do codigo e das cenas gravadas. Todo som some aos poucos, menos os de EMENDA, seguidos na hora por outro.
"""
import os
import subprocess
import sys

import numpy as np
from scipy import signal

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
from gilgamesh_sounds import SR, T, boom, coro, curve, eq, fade, mix, ronco, sala, sino, src

SONS = {}
EMENDA = {'danca_estoura', 'rush_carga', 'rush_derrapa', 'mao_invoca', 'mao_desce', 'mao_fecha', 'mao_arma', 'maos_chama', 'queima_cara',
          'dominio_acorda', 'roxo_ordem', 'extrai_ordem', 'mago_carrega'}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


def R():
    return g.rng.random()


# ---------- grave ----------

def grave(d=2.5, nota=36, cai=2.4, drive=3.4, fim=.12, treme=0.0):
    """A nota longa e estourada: comeca alta, cai em 80 ms e fica. fim = quanto sobra dela em d."""
    t = T(d)
    f = 1.22 * nota * (1 + cai * np.exp(-26 * t)) * (1 - .08 * t / d)
    env = np.exp(np.log(fim) * t / d)
    x = env * np.sin(2 * np.pi * np.cumsum(f) / SR)
    if treme:
        x = x * (1 - .45 * (.5 + .5 * np.sin(2 * np.pi * treme * t)))
    x = np.tanh(drive * x + .28) - np.tanh(.28)    # torto de um lado: harmonicos pares e impares
    # a nota pura some em caixinha: os harmonicos dela (o "estourado") sobem mais que a base
    x = .9 * signal.sosfiltfilt(signal.butter(2, 85, 'lp', fs=SR, output='sos'), x) + .85 * eq(x, 85, 1500)
    x = x * env ** .45    # a distorcao segura a nota no teto; isto devolve a queda
    return fade(x / np.abs(x).max(), .002, .35 * d)


def pancadas(x, bate, cai=10, tau=.75):
    """Cada pancada chega inteira e o resto recua: cai dB em ~tau s, com um respiro de 90 ms logo antes da seguinte.
    Um tempo negativo no comeco so diz que existe algo antes da primeira (para ela tambem ter o respiro)."""
    t = np.arange(len(x)) / SR
    e = np.zeros(len(x))
    for i, h in enumerate(bate):
        e = np.where(t >= h, 0 if h < 0 else -cai * (1 - np.exp(-(t - h) / tau)), e)
        if i:
            e -= 9 * np.clip(1 - np.abs(t - h + .05) / .05, 0, 1) * (t < h)
    n = int(.003 * SR)
    return x * 10 ** (np.convolve(e, np.ones(n) / n, 'same') / 20)


def reforca(x, sobe=6.0, corpo=.6, bate=None, cai=10, tau=.75):
    """Bass boosted de verdade: a base da mistura sobe e a distorcao dela vira corpo, de 90 a 420 Hz."""
    x = x / (np.abs(x).max() + 1e-9)
    low = signal.sosfiltfilt(signal.butter(2, 115, 'lp', fs=SR, output='sos'), x)
    p = np.abs(low).max() + 1e-9
    harm = eq(np.tanh(4 * low / p + .3), 90, 420)
    x = x + (10 ** (.45 * sobe / 20) - 1) * low + corpo * p * harm
    return x if bate is None else pancadas(np.tanh(1.3 * x / np.abs(x).max()), bate, cai, tau)


# ---------- materia ----------

def leva(i, a, d, sp, env, **kw):
    """Gravacao com o volume desenhado por cima."""
    kw.setdefault('fi', .02)
    kw.setdefault('fo', .04)
    x = src(i, a, d * sp + .1, sp, **kw)[:int(d * SR)]
    return x * curve(d, env)[:len(x)]


def legiao(d, env, sp=.72, a=2.2):
    """O exercito cochichando la embaixo, abafado pela terra."""
    x = leva(763799, a, d, sp, env, hi=2600, fi=.1)
    y = leva(232189, 2 + R(), d, .6, env, hi=1500, fi=.1)
    n = min(len(x), len(y))
    return x[:n] + .6 * y[:n]


def bafo(d, env=None, sp=.8, i=338344, a=1.7):
    """A sombra respira."""
    return leva(i, a, d, sp, env or [(0, .2), (.35 * d, 1), (d, .3)], fi=.05, fo=.25 * d)


def aco(f=1500, d=.7, k=7):
    """Lamina curta que ainda vibra."""
    return sino(d, f, k, ((1, 1), (2.76, .55), (5.4, .3)), .003)


def pedras(d, n, ganho, t0=0.0, curva=1.0, sp=1.0):
    c = []
    for i in range(n):
        t = t0 + d * ((i + R()) / n) ** curva
        k = [711657, 703247, 703248, 332058, 'casa2', 321477][int(R() * 6)]
        c.append((t, ganho - 6 * R(), src(k, .02, .5 + .4 * R(), sp * (.7 + .5 * R()), fo=.25)))
    return c


def golpes(tempos, ganho, sp=1.0, forte=0.0):
    """Lamina passando e pegando, em cada tempo: nunca duas iguais seguidas."""
    ar = [('golpe1', .08), ('golpe2', .12), ('golpe3', .18), ('soco_ar1', .02)]
    pega = [('corta', 0), (504615, .13), (574821, .05), ('katana', .13), ('espada5', .06), (474575, 0)]
    c = []
    for i, t in enumerate(tempos):
        v = sp * (.92 + .2 * R())
        a, b = ar[i % 4], pega[(i * 5 + 1) % 6]
        c.append((max(0, t - .05), ganho - 3 - 2 * R(), src(a[0], a[1], .35, 1.1 * v, fo=.15)))
        c.append((t, ganho - 2 * R(), src(b[0], b[1], .5, v, fo=.25)))
        if forte:
            c.append((t, ganho + forte, boom(.28, 190, 58, 20, 12)))
    return c


# ==================================================================================================== adagas (slot 1)

def adaga_ar(k):
    # as duas laminas curtas, uma logo atras da outra
    a, b = [('golpe1', 'golpe2'), ('golpe2', 'golpe3'), ('golpe3', 'golpe1'), ('soco_ar1', 'golpe2')][k]
    c = {'golpe1': .08, 'golpe2': .12, 'golpe3': .18, 'soco_ar1': .02}
    return sala(mix(.42, (0, 0, src(a, c[a], .3, 1.35 + .08 * k)), (.045, -3, src(b, c[b], .3, 1.6 - .07 * k)), (0, -10, src(60024, .07, .35, 1.25 + .1 * k, lo=300)),
                    (.02, -17, aco(2300 + 240 * k, .4, 11))), .5, .12)


def corte(k):
    # pegou no corpo: estalo do aco, carne e um baque curto
    q = [('corta', 0), (504615, .13), (574821, .05), ('katana', .13), (474575, 0)][k]
    v = [1.05, .95, 1, 1.15, .95][k]
    return sala(mix(.55, (0, 0, src(q[0], q[1], .5, v, fo=.25)), (0, -4, src('faca', .06, .4, 1.1 * v)), (0, -2, boom(.25, 210, 70, 22, 14)), (.002, -13, aco(1750 + 170 * k, .5, 9))), .6, .13)


def corte_fundo(k):
    # o ultimo da sequencia: as duas entram juntas
    v = [1, .9, 1.1][k]
    return sala(mix(1.0, (0, 0, src('espadao', .28, .8, 1.05 * v, fi=.01)), (0, -1, src(['espada5', 'katana', 'espada6'][k], [.06, .13, .55][k], .7, .9 * v)), (.03, -3, src(395373, .2, .4, .95 * v)),
                    (0, 0, boom(.5, 190, 48, 15, 6, 3)), (.004, -13, aco(1100 * v, .9, 5))), .9, .17)


for _k in range(4):
    som(f'adaga_ar_{_k + 1}', -18)(lambda k=_k: adaga_ar(k))
for _k in range(5):
    som(f'corte_{_k + 1}', -15)(lambda k=_k: corte(k))
for _k in range(3):
    som(f'corte_fundo_{_k + 1}', -12.5)(lambda k=_k: corte_fundo(k))


@som('adaga_rasga', -11)
def _():
    # o quinto do combo: crava as duas e rasga para os lados
    return sala(mix(1.3, (0, 0, src('faca', .06, .6, .8)), (0, -1, src(395373, .2, .4, .8)), (.05, 0, src('espada6', .5, 1.2, .85, fo=.5)), (.05, -1, src('chicote', .55, .8, .9, fo=.4)),
                    (0, 1, boom(.8, 180, 42, 12, 4, 3.2)), (.06, -5, src(504615, .13, .5, .7))), 1.1, .18)


@som('adaga_dash', -14.5)
def _():
    return sala(mix(.8, (0, 0, src('passo', 0, .7, 1.05)), (0, -2, src('manto', 0, .5, 1.2)), (.04, -2, src('golpe3', .18, .35, .9)), (0, -3, boom(.4, 150, 55, 14, 8)), (.05, -10, bafo(.7, [(0, 1), (.7, 0)], 1.2))), .9, .16)


@som('adaga_onda', -11.5)
def _():
    # o golpe carregado: duas meias luas de sombra saem rasgando a rua
    return sala(mix(1.7, (0, 0, src('espadao', .1, 1.4, .85, fo=.6)), (0, 1, boom(1, 170, 40, 11, 3.4, 3.2)), (.02, -2, src('launch', .22, 1.5, 1.1, fo=.7)), (.04, -4, src('racha', .02, 1.6, 1.2, fo=.7)),
                    (.05, -5, src('golpe1', .08, .4, .6)), (0, -8, bafo(1.5, [(0, 1), (1.5, 0)], .9))), 1.3, .2)


@som('adaga_onda_bate', -12)
def _():
    return sala(mix(1.2, (0, 0, src('final', 0, .9, 1.05, fo=.4)), (0, -1, src('espada5', .06, .8, .85)), (0, 0, boom(.7, 170, 44, 13, 4.5, 3)), (.02, -5, src(711657, 0, 1, 1))), 1, .17)


# ==================================================================================================== Z, Danca das Adagas

@som('danca_saca', -13)
def _():
    # .06 a .34 s as adagas acendem na mao; em .44 ele atravessa
    return sala(mix(1.0, (.02, -4, src(107589, .03, .5, .95)), (.15, -5, src(592023, 2.68, .35, 1.15, lo=250)), (0, -8, leva('aura', 6.9, .5, 1.2, [(0, .1), (.4, 1), (.5, .3)])),
                    (.44, 0, src('passo', 0, .7, 1)), (.44, 0, boom(.5, 170, 48, 14, 6)), (.45, -1, src('chicote', .55, .5, 1.1, fo=.2)), (.46, -4, src('golpe3', .18, .35, .75)), (.44, -9, src('manto', 0, .5, 1.1))), 1, .17)


@som('danca_sobe', -11.5)
def _():
    # 1.32 s: arranca o alvo do chao; ele fica no ar para a chuva de cortes
    return sala(mix(1.4, (0, 0, src('soco1', .05, .8, .8)), (0, 1, boom(.9, 60, 120, 5, 4, 2.8)), (0, -1, src('espadao', .28, 1, 1.15)), (.02, -3, src('asa', 0, .8, 1.15, fo=.4)), (0, -5, src(711657, 0, 1.2, 1.1))), 1.2, .2)


def some(k):
    # some e reaparece do outro lado: o ar fecha onde ele estava. Curtissimo, toca a cada .1 s
    v = [1, 1.12, .9, 1.22][k]
    return sala(mix(.3, (0, 0, src(['golpe2', 'golpe1', 'golpe3', 'soco_ar2'][k], [.1, .07, .17, .03][k], .25, 1.5 * v)), (0, -4, src('manto', 0, .25, 1.7 * v)), (.01, -8, bafo(.28, [(0, 1), (.28, 0)], 1.7 * v))), .5, .14)


for _k in range(4):
    som(f'some_{_k + 1}', -19)(lambda k=_k: some(k))


@som('danca_desce', -13)
def _():
    # cai e derrapa .62 s com fumaca saindo dos pes
    d = .62
    return sala(mix(d + .12, (0, 0, src('passo', 0, .7, .75, fo=.3)), (0, 0, boom(.5, 140, 46, 13, 6)), (0, -2, leva(844329, 5.1, d, 1.25, [(0, 1), (.3, .7), (d, .1)], fo=.15)), (0, -4, leva(400858, 4.2, d, 1.2, [(0, 1), (d, .1)], fo=.15)),
                    (0, -8, src(703248, .02, .6, 1.2))), .8, .14)


@som('danca_estoura', -11)
def _():
    # todos os cortes que ficaram abertos nele estouram; em .42 s vem o X
    c = golpes([.0, .03, .07, .1, .15, .19, .24, .28], -3, 1.05)
    return sala(mix(.42, (0, 0, src('vidro', 0, .4, .55, hi=6000)), (0, 1, boom(.4, 200, 60, 16, 7)), (.02, -3, src('espada6', .5, .5, 1.1)), *c), .9, .2)


@som('danca_x', -9.5)
def _():
    # o X parte a rua: .08 s pega o alvo, ate 1 s ele vai rasgando
    m = mix(3.4, (0, 0, src('espadao', .28, 1.3, .62, fi=.005, fo=.6)), (0, 1, src('final', 0, 1.3, .8, fo=.5)), (0, 4, grave(3, 38, 3, 3.6, .07)), (.03, 0, src('racha', .02, 4, .85, fo=2)), (.07, 0, src('exp4', 0, 3, .8, fo=1.5)),
            (.02, -2, src('chicote', .55, 1.1, .55, fo=.5)), (.08, -4, leva(222521, .6, 1.4, 1.2, [(0, 1), (.9, .8), (1.4, 0)], fo=.4)), *pedras(1.5, 12, -7, .15, 1.1, .9))
    return sala(reforca(m, 5, bate=[0]), 2, .22)


# ---------- segurar: a corrida ----------

@som('rush_carga', -15)
def _():
    # .5 s: abaixa, as adagas acendem, o chao treme
    return sala(mix(.52, (0, -2, src(592023, 2.65, .5, 1, lo=200)), (0, 0, leva('tremor', 2, .5, 1.1, [(0, .2), (.5, 1)])), (0, -3, src(877805, 0, .5, 1)), (.05, -5, leva('aura', 6.6, .45, .9, [(0, .1), (.45, 1)]))), .6, .14)


@som('rush_vai', -11)
def _():
    m = mix(1.7, (0, 0, src(785927, 0, 1.8, 1.15, fo=.8)), (0, 2, grave(1.3, 42, 3, 3.2, .06)), (0, -1, src('passo', 0, 1, .85)), (.01, -2, src('chicote', .55, .8, .8, fo=.4)), (0, -4, src('exp2', 0, 1.6, 1.2, fo=.8)))
    return sala(reforca(m, 3, bate=[0], tau=.5), 1.4, .19)


def rush_corre(k):
    # ele invisivel, so as laminas abrindo tudo: toca a cada .4 s, um por cima do outro
    v = [1, 1.12, .9][k]
    return sala(mix(.62, (0, 0, leva('terra1', 1 + .6 * k, .6, 1.3 * v, [(0, .4), (.2, 1), (.6, .2)], fo=.2)), (0, -3, leva(222521, .8 + k, .6, 1.4, [(0, .4), (.2, 1), (.6, .1)], fo=.2)),
                    (.03, -4, src('chicote', .35, .5, 1.3 * v, fo=.2)), *golpes([.05, .17, .31, .42], -6, 1.15 * v)), .6, .13)


for _k in range(3):
    som(f'rush_corre_{_k + 1}', -15)(lambda k=_k: rush_corre(k))


@som('rush_derrapa', -14)
def _():
    # reaparece derrapando .5 s; depois o silencio, so um coracao, ate o caminho estourar em 1.05
    d = .55
    return sala(mix(1.04, (0, 0, src('passo', 0, .7, .8, fo=.3)), (0, -1, leva(844329, 5.1, d, 1.15, [(0, 1), (.3, .6), (d, .05)], fo=.15)), (0, -4, leva(400858, 4.2, d, 1.1, [(0, 1), (d, .05)], fo=.15)),
                    (.6, 0, src(588575, 0, .43, .75, fo=.05)), (.5, -14, bafo(.5, [(0, 0), (.5, 1)], .9))), 1.2, .24)


@som('rush_estoura', -10)
def _():
    # o caminho inteiro estoura, de onde ele saiu ate onde parou, em ~.85 s
    ex = [(.0, 'exp1', .95), (.2, 'exp3', 1.1), (.38, 'canhao1', .95), (.54, 'exp2', .9), (.7, 'canhao2', 1)]
    m = mix(1.7, (0, 3, grave(1.6, 40, 2.6, 3.4, .25, 8)), (0, -2, src('final', 0, 1, .9)), (0, -3, leva(222521, .6, 1.2, 1.3, [(0, .7), (.8, 1), (1.2, 0)], fo=.3)),
            *[(t, -2 + 2 * t, src(i, 0, 1.4, v, fo=.7)) for t, i, v in ex], *golpes([0, .1, .21, .33, .44, .55, .66, .76], -7, .9), *pedras(1.2, 10, -8, .1))
    return sala(reforca(m, 4, bate=[0, .2, .38, .54, .7], cai=6, tau=.25), 1.6, .18)


@som('rush_fim', -9)
def _():
    # quem ele carregou vai pelos ares: a pancada final
    m = mix(4.2, (0, 1, src('grande2', 0, 4.4, .85, fo=2)), (0, 4, grave(3.4, 34, 3.4, 3.8, .07)), (0, 0, src('espadao', .28, 1.3, .55, fi=.005, fo=.6)), (0, 0, src('explosao', 1.18, 3.6, .8, fo=1.8)),
            (.05, -3, src('racha', .02, 4, .75, fo=2)), *pedras(2, 14, -8, .3, 1.2, .8))
    return sala(reforca(m, 5, bate=[0]), 2.4, .24)


# ==================================================================================================== X, Mao do Governante

def garra(d, a=0.0, sp=.75):
    """Dedos do tamanho de uma casa: madeira de navio e pedra rangendo."""
    return mix(d, (0, 0, src(455757, a, d, sp, fo=.3 * d)), (0, -4, src('aperta', a * .3, d, .6, fo=.3 * d)))


@som('mao_invoca', -16)
def _():
    # 0 a .5 s: ele estende a mao, a sombra se junta atras do alvo
    return sala(mix(.52, (0, -2, src('manto', 0, .5, .9)), (0, 0, leva('tremor', 2, .5, .95, [(0, .1), (.5, 1)])), (0, -6, bafo(.5, [(0, .2), (.5, 1)], .8)), (.1, -5, leva(657653, .1, .42, .8, [(0, .2), (.4, 1)]))), .7, .16)


@som('mao_sai', -11)
def _():
    # os dedos furam a rua em .24 s
    m = mix(1.9, (0, 0, src('terra2', .3, 2, 1.1, fi=.004, fo=.9)), (0, 0, src('racha', .02, 2.4, .85, fo=1.1)), (0, 2, grave(1.7, 40, 2.4, 3.2, .06)), (.02, -2, src(703247, 0, 2, .9, fo=.9)), (.05, -4, garra(.9, 1)),
            *pedras(1.0, 9, -7, .12))
    return sala(reforca(m, 3, bate=[0], cai=7), 1.4, .17)


@som('mao_pega', -11)
def _():
    m = mix(1.4, (0, 0, src('monstro', 0, 1, .85, fo=.4)), (0, 0, src('soco3', 0, .8, .7)), (0, 1, boom(.9, 130, 40, 11, 3.4, 3.2)), (.02, -4, garra(1.1, 2, .85)), (0, -5, src('manto', 0, .7, .65)))
    return sala(reforca(m, 3), 1.2, .18)


@som('mao_aperta', -11.5)
def _():
    # espreme: osso e pedra
    return sala(mix(1.2, (0, 0, src(422623, 1.0, .5, .7)), (0, 0, src('socao', 0, .9, .8)), (0, 0, boom(.8, 150, 40, 11, 4, 3.2)), (0, -3, garra(1, .5, .9)), (.02, -4, src(589613, 0, .5, .8))), 1, .16)


@som('mao_desce', -15)
def _():
    # .25 s: o braco inteiro cai para a frente
    return sala(mix(.26, (0, 0, src('asa', .02, .3, .75, fo=.03)), (0, -2, src('espadao', .12, .25, .6, hi=2500, fi=.05, fo=.02)), (0, -4, garra(.25, 3, 1))), .4, .1)


@som('mao_esmaga', -9)
def _():
    # a palma desce em cima da casa: a pancada mais pesada do X
    m = mix(4.8, (0, 1, src('grande1', 0, 5, .8, fo=2.6)), (0, 5, grave(3.8, 32, 3.6, 4, .06)), (0, 1, src('monstro', 0, 1.4, .55, fo=.5)), (0, 0, src('parede', 0, 4.4, .75, fo=2)), (.06, -1, src('predio2', 1.1, 4.4, .95, fo=2)),
            (.1, -3, src(721600, .2, 4, .9, fi=.05, fo=2)), *pedras(2.2, 14, -8, .3, 1.2, .8))
    return sala(reforca(m, 6, bate=[0]), 2.4, .22)


@som('mao_arrasta', -11.5)
def _():
    # .72 s: quatro sulcos na rua, do tamanho de garras
    d = .86
    e = [(0, .4), (.3, .8), (.7, 1), (d, .2)]
    return sala(mix(d + .1, (0, 0, leva(844329, 5.2, d, 1.0, e, fo=.2)), (0, 0, leva(222521, .7, d, 1.1, e, fo=.2)), (0, -1, leva('tremor', 3, d, 1, e, fo=.2)), (0, -3, garra(d, 2.5, .8)), *pedras(.7, 10, -6, .05)), .9, .15)


@som('mao_fecha', -14)
def _():
    # .56 s: o punho sobe e fecha devagar na frente dele
    e = [(0, .3), (.5, 1), (.56, .9)]
    return sala(mix(.56, (0, 0, garra(.56, 0, .8)), (0, -1, leva('tremor', 5, .56, .8, e)), (0, -4, leva(152721, .9, .56, .8, e)), (0, -3, ronco(.56, [(0, 38), (.56, 58)], e, [(0, 5), (.56, 14)]))), .5, .12)


@som('mao_punho', -9)
def _():
    m = mix(4, (0, 0, src('canhao2', 0, 2.7, .7, fo=1.2)), (0, 5, grave(3.4, 35, 3.2, 3.8, .06)), (0, 1, src('socao', 0, 1.2, .65)), (0, 0, src(422623, 1.0, .5, .55)), (.01, 0, src('exp4', 0, 3.6, .75, fo=1.8)),
            (.02, -3, src(814053, 0, 3.6, 1, fo=1.6)), (.05, -6, bafo(2.6, [(0, 1), (2.6, 0)], .6)))
    return sala(reforca(m, 6, bate=[0]), 2.2, .24)


@som('mao_parede', -11)
def _():
    # controlando: bateu o preso numa parede
    return sala(mix(1.8, (0, 0, src('parede', 0, 1.8, .95, fo=.8)), (0, -1, src('monstro', 0, 1, .8)), (0, 1, boom(.8, 150, 42, 12, 4, 3)), (.03, -4, src('casa1', 0, 1.8, 1, fo=.8))), 1.1, .16)


@som('mao_arma', -14.5)
def _():
    # puxa o braco para tras antes de arremessar
    return sala(mix(.4, (0, 0, garra(.4, 1.5, 1.1)), (0, -1, src('asa', .02, .4, .9, fo=.06)), (0, -4, leva('tremor', 4, .4, 1.1, [(0, .2), (.4, 1)]))), .5, .12)


@som('mao_lanca', -11.5)
def _():
    m = mix(1.7, (0, 0, src('launch', .22, 1.8, .9, fo=.9)), (0, 1, grave(1.3, 44, 2.6, 3, .06)), (0, 0, src('espadao', .28, .9, .75, hi=5000)), (.02, -2, src('asa', .3, .9, .8, fo=.4)))
    return sala(reforca(m, 3, bate=[0], tau=.5), 1.2, .17)


@som('mao_chao', -10.5)
def _():
    m = mix(2.8, (0, 0, src('exp3', 0, 3, .95, fo=1.4)), (0, 3, grave(2.2, 38, 3, 3.4, .06)), (0, 0, src(504626, .38, .8, .8)), (.02, -2, src(703247, 0, 3, .9, fo=1.4)), *pedras(1.4, 8, -8, .2))
    return sala(reforca(m, 4, bate=[0]), 1.8, .2)


# ==================================================================================================== C, Maos do Exercito

@som('maos_chama', -15)
def _():
    # a sombra dele corre pelo chao ate o alvo em .73 s
    d = .74
    e = [(0, .3), (.5, 1), (d, .9)]
    return sala(mix(d, (0, -2, src('manto', 0, .6, .8)), (0, 0, leva('tremor', 4, d, 1.2, e)), (0, -2, legiao(d, e, .95)), (.05, -5, leva(456806, .5, d - .05, .7, e))), .8, .16)


@som('maos_saem', -11.5)
def _():
    # a poca se abre cheia de olhos; em .42 s a primeira mao pega o pe dele no ar, em .78 puxa de volta, de .67 a 1.05 saem as outras
    c = []
    for i, t in enumerate([.42, .67, .73, .79, .85, .91, .97, 1.05]):
        c.append((t, -3 - 3 * R(), src([589613, 711657, 'faca', 703248, 'soco3', 'casa2'][i % 6], [0, 0, .06, .02, 0, 0][i % 6], .4, .8 + .3 * R(), fo=.2)))
        c.append((t + .02, -6 - 2 * R(), src(['aperta', 589613][i % 2], [.4 + .3 * i, 0][i % 2], .35, .75 + .2 * R(), fo=.12)))
    m = mix(1.66, (0, 0, src('terra2', .3, 1.7, 1, fo=.6)), (0, -1, legiao(1.6, [(0, .4), (.4, 1), (1.2, .8), (1.6, .3)], .9)), (0, -3, leva(456806, .5, 1.4, .65, [(0, .6), (.6, 1), (1.4, .2)])),
            (.78, 1, src('monstro', 0, .9, .9, fo=.4)), (.78, 3, grave(.9, 44, 2.4, 3, .1)), *c)
    return sala(reforca(m, 3), 1.1, .16)


@som('maos_prende', -11.5)
def _():
    # afunda ate a cintura e trava
    m = mix(1.5, (0, 0, src('monstro', 0, 1.1, .75, fo=.5)), (0, 0, src('aperta', .2, 1.4, .7, fo=.6)), (0, 1, boom(1, 120, 38, 10, 3, 3.2)), (.01, -3, src(560953, 0, .8, .7)), (.05, -6, legiao(1.3, [(0, 1), (1.3, 0)], .8)))
    return sala(reforca(m, 3), 1.2, .18)


# ==================================================================================================== Shift C, A Queima-Roupa

@som('queima_some', -15)
def _():
    # cai dentro da propria sombra
    return sala(mix(.7, (0, 0, src('manto', 0, .6, .75)), (0, -1, src(657653, 1.9, .7, 1.1, fi=.01, fo=.4)), (.02, -2, boom(.5, 150, 40, 9, 6)), (0, -6, bafo(.6, [(0, 1), (.6, 0)], 1))), 1, .2)


def queima_sai(k):
    # pula para fora da sombra do alvo ja cortando (.07 s)
    v = [.95, 1.08, 1.0][k]
    return sala(mix(.75, (0, -3, src('asa', .02, .4, 1.3 * v)), (0, -4, bafo(.4, [(0, 1), (.4, 0)], 1.4)), (.07, 0, src(['espada5', 'katana', 'espada6'][k], [.06, .13, .55][k], .7, v)), (.07, -1, src(504615, .13, .5, .9 * v)),
                    (.07, 0, boom(.35, 200, 55, 17, 9)), (0, -5, src('golpe3', .18, .3, 1.1 * v))), .8, .15)


for _k in range(3):
    som(f'queima_sai_{_k + 1}', -13)(lambda k=_k: queima_sai(k))


@som('queima_cara', -17)
def _():
    # cara a cara: .62 s em que tudo para. Um coracao e a sombra respirando na nuca dele
    return sala(mix(.62, (0, 0, src(588575, 0, .6, .7)), (.05, -3, bafo(.57, [(0, .2), (.57, 1)], .7)), (.42, -4, src('saca', .1, .2, 1.1, fo=.03)), (0, -9, legiao(.62, [(0, .3), (.62, 1)], .8))), .9, .2)


@som('queima_cone', -9)
def _():
    # crava e solta a sombra por dentro: ela sai pelas costas e abre a rua inteira
    m = mix(4, (0, 0, src('faca', .06, .5, .6)), (0, 1, src(785927, 0, 3.6, .8, fo=1.6)), (0, 5, grave(3.2, 34, 3.6, 3.9, .07)), (.01, 0, src('exp1', 0, 3.4, .75, fo=1.6)), (.02, -1, src('launch', .22, 3.2, .75, fo=1.6)),
            (.04, -5, src(354182, 0, 2.6, .55, fo=1.2)), (.08, -2, src('parede', 0, 3.6, .85, fo=1.8)), (.06, -4, leva(222521, .6, 1.2, 1.1, [(0, 1), (1.2, 0)], fo=.4)))
    return sala(reforca(m, 6, bate=[0]), 2.2, .22)


# ==================================================================================================== V, Dominio do Monarca

@som('dominio_acorda', -14)
def _():
    # 0 a 1.35 s: ele parado, dois coracoes, a sombra gira nos pes dele
    d = 1.36
    e = [(0, .1), (.9, .6), (d, 1)]
    return sala(mix(d, (0, 1, src(588575, 0, .6, .62)), (.68, 2, src(588575, 0, .6, .56)), (0, -4, leva('tremor', 1, d, .8, e)), (.1, -6, legiao(d - .1, e, .7)), (.2, -8, bafo(1.1, [(0, .1), (1.1, 1)], .6, 152721, .6))), 1.4, .25)


@som('dominio_abre', -9.3)
def _():
    # 1.35 s: a sombra se espalha 2.7 s ate fechar o circulo; as cabecas sobem cochichando ate os olhos (3.65 s daqui)
    m = mix(5.2, (0, 5, grave(4.4, 30, 3.4, 4, .1, 0)), (0, 1, src(814053, 0, 5, .8, fo=2.4)), (0, 0, src('grande2', 0, 4.8, .7, fo=2.4)), (0, 0, leva(222521, .4, 3.4, .85, [(0, .6), (.6, 1), (2.6, .7), (3.4, 0)], fo=.8)),
            (0, -8, src(171945, 9.2, 5, .8, fi=.05, fo=2)), (.1, -3, leva('tremor', 2, 4.6, .8, [(0, .4), (1.4, 1), (4.6, .2)], fo=1)), (1.5, -3, legiao(3.7, [(0, 0), (1.6, 1), (3.0, 1), (3.7, .3)], .7)),
            (0, -10, coro(4.6, (41.2, 55, 82.4, 110), [(0, .1), (1.5, 1), (3.4, .8), (4.6, 0)])), *pedras(2.6, 14, -10, .2, 1, .8))
    return sala(reforca(m, 6, bate=[0], cai=7, tau=1.1), 2.8, .26)


@som('dominio_olhos', -10)
def _():
    # 5 s: todos os olhos acendem numa onda so. O baixo bate e some para o exercito levantar
    m = mix(1.6, (0, 4, grave(1.5, 42, 2.4, 3.8, .1)), (0, 0, src(512389, 0, 1.6, .8, fo=.8)), (0, -2, src('fogo1', 0, .9, .7)), (0, -3, src(657653, 1.9, 1.2, .8, fi=.01, fo=.6)), (.02, -4, legiao(1.4, [(0, 1), (1.4, 0)], .8, 5)),
            (0, -9, src(372008, 2.9, 1.5, .7, fi=.01, fo=.8)))
    return sala(reforca(m, 5, bate=[0], tau=.6), 2, .26)


@som('dominio_levanta', -9.2)
def _():
    # 5.75 s: o exercito inteiro fica de pe. O rugido de todos eles e o passo unico
    m = mix(6, (0, 5, grave(4.6, 32, 3, 4, .08)), (0, 1, src('monstro', 0, 1.4, .5, fo=.6)), (0, 1, src(145729, .65, 2.4, .5, fo=2)), (.05, 0, src(222523, 1.9, 3, .75, fo=1.5)), (.1, -2, src(347410, .3, 4.3, .55, hi=2200, fo=2)),
            (.15, -3, src('grito_dragao', 0, 3.2, .6, fo=1.6)), (0, -1, src('terra2', .3, 4.6, .8, fo=2)), (.3, -4, src(482686, .35, 5, .62, fi=.1, hi=1800, fo=2.4)), (0, -5, coro(5, (55, 82.4, 110, 164.8), [(0, .3), (.6, 1), (3, .8), (5, 0)])),
            (.7, 0, src('monstro', 0, 1.3, .6, fo=.5)), (1.4, 1, src('monstro', 0, 1.3, .55, fo=.5)), (1.4, 2, grave(2.6, 34, 2.4, 3.4, .08)))
    return sala(reforca(m, 6, bate=[0, .7, 1.4], cai=9, tau=.7), 3, .27)


@som('dominio_fim', -14)
def _():
    # tudo volta para baixo da terra
    return sala(mix(3, (0, 0, bafo(2.8, [(0, .6), (.8, 1), (2.8, 0)], .55)), (0, 0, boom(1.6, 60, 30, 3, 1.8, 2.4)), (0, -3, legiao(2.6, [(0, 1), (2.6, 0)], .6)), (.1, -5, leva('tremor', 5, 2.6, .7, [(0, 1), (2.6, 0)], fo=1))), 2.4, .3)


def legiao_corte(k):
    # quem pisa no exercito leva de varios ao mesmo tempo
    return sala(mix(.8, (0, -1, boom(.35, 170, 55, 17, 9)), *golpes([0, .07, .16, .24], -1, [1, .9, 1.1][k]), (0, -9, legiao(.7, [(0, 1), (.7, 0)], .9, 3 + k))), .8, .16)


for _k in range(3):
    som(f'legiao_corte_{_k + 1}', -15)(lambda k=_k: legiao_corte(k))


# ---------- Shift V, o exercito fortalecido ----------

@som('roxo_ordem', -14)
def _():
    d = 1.37
    e = [(0, .1), (.8, .5), (d, 1)]
    return sala(mix(d, (0, 1, src(877805, 0, .75, .85)), (.6, 2, src(877805, 0, .75, .78, fo=.2)), (.1, -3, ronco(d - .1, [(0, 28), (1.27, 52)], [(0, .1), (1.27, 1)], [(0, 3), (1.27, 13)])), (.3, -5, legiao(1.07, [(0, .1), (1.07, 1)], .85, 6)),
                    (0, -6, leva('tremor', 6, d, .85, e))), 1.2, .2)


@som('roxo_onda', -9)
def _():
    # 1.36 s: a onda sai dos pes dele; em 1.75 s o circulo fecha com outra pancada e o fogo roxo sobe em todo mundo
    m = mix(6, (0, 5, grave(2.4, 38, 3.6, 4.2, .2, 6)), (0, 1, src(785927, 0, 3.7, .7, fo=2)), (0, 0, src('canhao1', 0, 2.8, .6, fo=1.4)), (0, -1, src('fogo3', .05, 3.4, .75, fo=1.6)), (.05, -2, leva('sopro_dragao', .1, 2.8, .8, [(0, .5), (1.2, 1), (2.8, 0)], fo=1)),
            (.3, -2, src(222523, 1.9, 3, .65, fo=1.5)), (.35, -3, src(435149, 1.4, 1.4, .6, fo=.8)), (1.75, 5, grave(3.8, 31, 3.4, 4, .08)), (1.75, 1, src('exp4', 0, 4, .65, fo=2)), (1.75, -1, src('monstro', 0, 1.4, .5, fo=.6)),
            (1.8, -5, coro(3.8, (46.2, 69.3, 92.5, 138.6), [(0, .2), (.6, 1), (2.4, .7), (3.8, 0)])))
    return sala(reforca(m, 6, bate=[0, 1.75]), 2.8, .25)


# ==================================================================================================== Shift B, Erga-se

@som('extrai_ordem', -14)
def _():
    # 1.25 s: a mao se estende, a sombra do morto ferve
    d = 1.26
    e = [(0, .1), (.9, .7), (d, 1)]
    return sala(mix(d, (0, 0, src('manto', 0, .8, .75)), (.1, 1, src(588575, 0, .6, .6)), (.72, 2, src(588575, 0, .53, .54, fo=.05)), (0, -4, leva(456806, .4, d, .55, e)), (.1, -4, legiao(d - .1, [(0, .1), (1.16, 1)], .75)),
                    (.2, -6, leva('grav2', .4, 1.05, .9, [(0, .1), (1.05, 1)]))), 1.4, .24)


@som('ergase', -8.8)
def _():
    # a ordem. O baixo mais estourado do kit: o mundo inteiro obedece, e a sombra comeca a sair do corpo
    m = mix(5, (0, 6, grave(4.4, 33, 4, 4.6, .07)), (0, 1, src('grande2', 0, 4.8, .75, fo=2.4)), (0, 1, src(512389, 0, 3.6, .7, fo=1.6)), (0, 0, src('monstro', 0, 1.4, .5, fo=.6)), (.02, -1, src(222523, 1.9, 3, .6, fo=1.6)),
            (.05, -3, src(563690, 2.1, 3.2, .7, fo=1.6)), (.1, -4, legiao(4, [(0, 1), (1.5, .8), (4, 0)], .65, 5)), (0, -5, coro(4.4, (49, 73.4, 98, 146.8), [(0, .4), (.5, 1), (2.4, .7), (4.4, 0)])), (.05, -2, src('racha', .02, 4, .65, fo=2)))
    return sala(reforca(m, 7, .8, bate=[0], cai=9, tau=.9), 3, .28)


def emerge(olhos, fica):
    m = mix(fica + 1.6, (0, 1, treva(fica + .5)), (0, 0, src('terra2', .3, 2.6, 1, fo=1.2)), (0, 1, grave(1.8, 40, 1.6, 3, .08)), (0, -1, bafo(fica, [(0, .3), (.5 * fica, 1), (fica, 0)], .6)), (olhos, 0, src('fogo1', 0, .9, .62)), (olhos, 0, grave(1, 46, 2, 3.4, .1)),
            (olhos + .1, 1, leva(643684, 13.1, fica - olhos, .55, [(0, 0), (.4 * (fica - olhos), 1), (fica - olhos, .3)], hi=2400, fo=.3)), *pedras(fica - olhos, 5, -8, olhos), (fica, 4, grave(1.6, 35, 2.8, 3.6, .08)), (fica, 1, src('monstro', 0, 1.2, .6, fo=.6)),
            (fica, -2, src(344903, .4, 1.8, .7, fo=.9)))
    return sala(reforca(m, 4, bate=[0, olhos, fica], cai=4.5), 2, .25)


@som('extrai_levanta', -11.5)
def _():
    # cada alma: afunda e emerge, puxada para cima ate ficar de pe (2.3 a 3.1 s)
    return emerge(.9, 2.7)


@som('extrai_resiste', -12)
def _():
    # a alma resiste: a sombra estoura de volta para dentro do corpo
    return sala(mix(1.5, (0, 0, src('soco3', 0, 1, .7)), (0, 1, boom(.9, 120, 45, 9, 4, 3)), (0, -2, src(354182, 1.0, 1.2, .9, fo=.7)), (.02, -4, src('vidro', 0, .9, .5, hi=4000)), (.05, -6, bafo(1.2, [(0, 1), (1.2, 0)], 1.1))), 1.4, .2)


@som('extrai_perde', -13)
def _():
    # perdeu de vez: a alma vai embora
    return sala(mix(2.6, (0, 0, bafo(2.4, [(0, 1), (.8, .7), (2.4, 0)], .6, 152721, .5)), (0, 0, boom(1.4, 90, 28, 4, 2.2, 2.6)), (0, -4, src(171945, 9.2, 2.4, .95, fi=.05, fo=1.2)), (.05, -4, src(239965, 8, 2.4, .7, fi=.1, fo=1.4))), 2.2, .28)


# ==================================================================================================== B, as sombras

@som('capa', -9.5)
def _():
    # mais de 30: a sombra dele se estica atras como uma capa; de 2.2 a 5.9 s o exercito vai saindo de dentro, e em 8 s estao todos de pe
    m = mix(9.6, (0, 3, grave(2.6, 36, 2.6, 3.6, .15)), (0, 0, src('manto', 0, .9, .5, fo=.5)), (0, 0, src('grande2', 0, 3, .9, fo=1.5)), (0, -2, leva(222521, .4, 2.6, .9, [(0, .5), (.8, 1), (2.6, .2)], fo=.6)), (0, 3, treva(8.6)),
            (2.2, 5, grave(3.8, 32, 3.2, 4, .08)), (2.2, 1, src('monstro', 0, 1.4, .52, fo=.6)), (2.2, 0, src('terra2', .3, 4.6, .8, fo=2)), (2.25, -2, src(222523, 1.9, 3, .7, fo=1.6)),
            (4.0, 1, leva(643684, 13.1, 3, .5, [(0, 0), (1, 1), (3, 0)], hi=2200, fo=.8)), (4.4, 1, grave(2.6, 34, 2.4, 3.6, .1)), (4.4, 0, src('monstro', 0, 1.3, .55, fo=.5)), (5.2, 0, leva(643684, 17.1, 2.4, .5, [(0, 0), (.8, 1), (2.4, 0)], hi=2200, fo=.8)),
            *pedras(5.4, 16, -8, 2.4, 1, .75), (2.2, -4, coro(6.6, (55, 82.4, 110, 164.8), [(0, .2), (.7, .7), (5.7, 1), (6.6, .3)])),
            (8, 5, grave(2.8, 31, 3, 4, .08)), (8, 1, src('monstro', 0, 1.4, .48, fo=.6)), (8, 0, src(145729, .65, 2.4, .5, fo=1.8)))
    return sala(reforca(m, 6, bate=[0, 2.2, 4.4, 8], cai=6, tau=1.1), 2.8, .26)


def treva(d, sobe=1.0):
    """O que rola por baixo da saida inteira: a terra roncando, o coro escuro, o exercito cochichando e almas ao longe, tudo crescendo ate d."""
    c = [(0, .35), (.3 * d, .6), (.85 * d, 1), (d, .55)]
    k = R()
    return mix(d, (0, 0, leva(457046, .3 + 2 * k, d, .8, c, fi=.3)), (0, -3, leva(141139, 3 + 9 * k, d, .75, c, fi=.4)), (0, 1, leva(725222, .3 + 2 * k, d, .62, [(0, .15), (.35 * d, .5), (.88 * d, 1), (d, .4)], fi=.4)),
               (.15, 1, legiao(d - .15, [(0, .5), (.5 * d, 1), (.9 * d, .9), (d, .2)], .7, 2.2 + 2 * k)), (.2 * d, -7 * sobe, leva(239965, 4 + 2 * k, .75 * d, .5, [(0, 0), (.5 * d, .8), (.75 * d, 0)], hi=1700, fi=.4)))


def sai(voz, olhos, maos, levanta, fica, nota=36, chao='terra2', cauda=2.4):
    """Uma sombra com nome saindo da poca, do comeco ao fim (Stark, 2026-12-25: o som rola no processo inteiro, bem sombrio).
    0 a poca abre; coracoes ate os olhos acenderem; as maos (ou a arma) cravam no chao; ela se puxa para cima gemendo; fica de pe,
    o baixo bate e vem a voz. voz tem os tempos contados de um pouco antes de fica."""
    h = maos or .5 * (olhos + levanta)
    m = mix(fica + cauda, (0, 1, treva(fica + .5)), (0, -1, src(chao, .3 if chao == 'terra2' else 0, 2.8, .8, fo=1.4)), (0, 3, grave(2, nota, 2.6, 3.4, .06)), (0, -1, bafo(olhos + .2, [(0, .2), (.7 * olhos, 1), (olhos + .2, 0)], .55)),
            *[(olhos * q, 1 + 2 * q, src(588575, 0, .55, .56)) for q in (.28, .66)],
            # os olhos
            (olhos, 1, grave(1.1, nota * 1.25, 2, 3.6, .1)), (olhos, 0, src('fogo1', 0, .9, .6)), (olhos, -2, src(657653, 1.9, 1.2, .7, fi=.01, fo=.6)), (olhos + .05, -3, src(512389, 0, 1.4, .6, fo=.8)),
            # as maos
            (h, 1 if maos else -3, src('monstro', 0, 1, .7, fo=.5)), (h, -2, src('racha', .02, 1.4, .8, fo=.7)), *pedras(max(.5, levanta - h + .5), 5, -7, h),
            # puxa o corpo
            (levanta, 0, src(chao, .6 if chao == 'terra2' else 0, 2, .7, fo=1)), (levanta - .3, 0, leva(643684, 13.1, 1.7, .55, [(0, 0), (.5, 1), (1.7, .2)], hi=2400, fo=.4)),
            (levanta - .2, -5, ronco(fica - levanta + .3, [(0, 30), (fica - levanta + .3, 48)], [(0, .1), (fica - levanta + .2, 1), (fica - levanta + .3, .4)], 9)),
            # de pe
            (fica, 5, grave(cauda, nota * .9, 3, 3.8, .08)), (fica, 0, src('grande2', 0, 2.4, .8, fo=1.4)), (fica, -4, coro(cauda - .2, (55, 82.4, 110), [(0, .3), (.4, 1), (cauda - .2, 0)])),
            *[(max(0, fica - 1.1 + t), g_ + 2, x) for t, g_, x in voz])
    return sala(reforca(m, 4, bate=[0, olhos, h, levanta, fica], cai=4.5, tau=1.2), 2.4, .27)


def surge(k, fica=2.1):
    # soldado ou mago: sai da poca em 2.3 s, cochichando e gemendo ate ficar de pe
    v = [1, .88, 1.12][k]
    m = mix(fica + 1.1, (0, 0, treva(fica + .4)), (0, -1, src('terra2', .3, 1.8, 1.1 * v, fo=.9)), (0, 0, boom(1.1, 110, 40, 7, 3, 3)), (.1, -1, bafo(fica, [(0, .3), (.6 * fica, 1), (fica, 0)], .7 * v)), (.05, -5, src(711657, 0, 1.2, .9 * v)),
            (.45 * fica, 0, src('fogo1', 0, .8, .7 * v)), (.4 * fica, -1, leva(643684, [13.1, 17.2, 3.1][k], .55 * fica, .6 * v, [(0, 0), (.25 * fica, 1), (.55 * fica, .1)], hi=2400, fo=.3)), *pedras(.8, 3, -9, .5 * fica), (fica, 1, src('monstro', 0, 1, .8 * v, fo=.5)), (fica, 1, grave(1, 40 * v, 2, 3.2, .1)))
    return sala(reforca(m, 3, bate=[0, .45 * fica, fica], cai=4), 1.6, .24)


for _k in range(3):
    som(f'surge_{_k + 1}', -15)(lambda k=_k: surge(k))


# Igris: a espada rompe o chao e canta. Beru: inseto e grito. Tank: urso de gelo. Iron: armadura e grito de guerra. Tusk: brasa e canto fundo.
# Kaisel: asas e grito de dragao. Greed: osso e punho. Bellion: a corrente-centopeia.
# nome: olhos, maos, levanta, fica de pe (segundos desde que ela nasce, os mesmos de Sombras.UP e da cena gravada)
SAI = {
    'igris': (1.62, 2.23, 3.72, 4.3),
    'beru': (1.52, 2.58, 3.12, 4.3),
    'tank': (1.82, 2.92, 3.72, 4.7),
    'iron': (1.72, None, 3.52, 4.3),
    'tusk': (1.92, None, 3.52, 4.8),
    'kaisel': (2.02, None, 3.72, 4.9),
    'greed': (1.82, 2.93, 3.62, 4.4),
    'bellion': (2.32, None, 3.32, 4.9),
}
som('igris_surge', -10.5)(lambda: sai([(1.0, 0, src('saca', .1, 1.7, .7)), (1.0, -3, src(320521, 0, 2.4, .6, fo=1.4)), (1.05, -8, aco(520, 2, 2.2)), (1.0, -2, src(530486, .02, 1.4, .7))], *SAI['igris'], 38))
som('beru_surge', -10.5)(lambda: sai([(.4, -5, src(266014, .1, 2.4, .8, fo=1)), (1.1, 0, src(466830, 1.8, 1.4, .95)), (1.1, -3, src(807383, 0, 1.9, .8, hi=5000)), (1.7, -5, src(390733, 0, 1, .7))], *SAI['beru'], 40))
som('tank_surge', -10.5)(lambda: sai([(.9, 0, src('monstro', 0, 1.2, .7)), (1.1, 1, src(410343, 1.4, 2.2, .75, fo=1)), (1.1, -4, src('congela', .1, 1.8, .8))], *SAI['tank'], 34))
som('iron_surge', -10.5)(lambda: sai([(.9, -1, src(530486, .02, 1.6, .55)), (1.1, 0, src(354182, 0, 2.6, .85, fo=1.2)), (1.5, 0, src('monstro', 0, 1.2, .75)), (1.5, -4, src(434896, 0, .6, .5))], *SAI['iron'], 35))
som('tusk_surge', -10.5)(lambda: sai([(.8, -1, src('fogo3', .05, 2.4, .85, fo=1.2)), (1.0, 0, src(204912, .2, 2.4, .6, fo=1.2)), (1.1, -3, src(222523, 1.9, 2, .7, fo=1))], *SAI['tusk'], 33))
som('kaisel_surge', -10.5)(lambda: sai([(.7, 0, src('asa', 0, 1.2, .75)), (1.45, 0, src('asa', 0, 1.2, .85)), (1.1, 1, src('grito_dragao', 0, 2.6, .95, fo=1.2))], *SAI['kaisel'], 40))
som('greed_surge', -10.5)(lambda: sai([(.9, 0, src(422623, 1.0, .5, .6)), (1.2, 0, src(422623, 1.6, .6, .65)), (1.4, 1, src('socao', 0, 1.2, .7)), (1.1, -1, src(342204, 0, 2.2, .75, fo=1))], *SAI['greed'], 36))
som('bellion_surge', -9.5)(lambda: sai([(.5, -1, src(167916, 0, 2.4, .65, fo=1.2)), (1.1, 0, src(145729, .65, 1.4, .55, fo=1.2)), (1.1, -2, src('espada6', .5, 1.4, .65)), (1.1, 1, grave(2.2, 31, 3, 3.6, .08))], *SAI['bellion'], 38))


@som('guarda', -15)
def _():
    # voltam para a sombra dele
    return sala(mix(1.5, (0, 0, bafo(1.3, [(0, .5), (.4, 1), (1.3, 0)], .8)), (0, -2, src('manto', 0, .8, .8)), (.05, 0, boom(1, 100, 36, 5, 3.2, 2.6)), (0, -7, legiao(1.2, [(0, 1), (1.2, 0)], .9))), 1.5, .24)


@som('sombra_cai', -13)
def _():
    # uma com nome foi derrotada: desmancha
    return sala(mix(1.9, (0, 0, src(504626, .38, .9, .8)), (0, 0, boom(1, 110, 36, 7, 3.2, 3)), (0, -1, src(435149, 1.4, 1.4, .75, fo=.8)), (.15, -3, bafo(1.6, [(0, .4), (.4, 1), (1.6, 0)], .7))), 1.7, .24)


def sombra_dor(k):
    # apanhou: fumaca se abrindo, curto
    v = [1, 1.15, .88][k]
    return sala(mix(.5, (0, 0, bafo(.45, [(0, 1), (.45, 0)], 1.3 * v, 353147, .75)), (0, -2, boom(.3, 160, 60, 18, 11)), (0, -5, src('manto', 0, .4, 1.3 * v))), .6, .15)


for _k in range(3):
    som(f'sombra_dor_{_k + 1}', -18)(lambda k=_k: sombra_dor(k))


# ---------- tropa ----------

def tropa_corte(k):
    # espada de netherite pegando
    v = [1, 1.13, .9][k]
    return sala(mix(.6, (0, 0, src(['choque1', 'choque2', 434896][k], [.03, .02, 0][k], .6, .8 * v)), (0, -2, src([574821, 'corta', 504615][k], [.05, 0, .13][k], .5, v)), (0, -2, boom(.25, 190, 65, 22, 14))), .6, .13)


for _k in range(3):
    som(f'tropa_corte_{_k + 1}', -16.5)(lambda k=_k: tropa_corte(k))


@som('mago_carrega', -18)
def _():
    # .55 s juntando a bola preta
    e = [(0, .1), (.55, 1)]
    return sala(mix(.56, (0, 0, leva(657653, .3, .55, 1.2, e)), (0, -4, leva('grav1', .1, .55, 1.3, e)), (0, -8, legiao(.55, e, 1))), .5, .14)


def mago_estoura(k):
    v = [1, .88][k]
    return sala(mix(1.2, (0, 0, src('fogo1', 0, .9, .9 * v)), (0, 0, boom(.6, 160, 45, 13, 5, 3)), (0, -2, src('exp2', 0, 1.2, 1.3 * v, fo=.6)), (0, -6, bafo(1, [(0, 1), (1, 0)], 1.1))), 1.1, .17)


for _k in range(2):
    som(f'mago_estoura_{_k + 1}', -14)(lambda k=_k: mago_estoura(k))


# ==================================================================================================== Shift Z e Shift X

@som('troca', -11.5)
def _():
    # troca de lugar com a sombra: um some, outro aparece, o mesmo instante
    m = mix(1.3, (0, 0, src('warp', .1, .9, .75)), (0, 1, grave(1, 46, 3, 3, .06)), (0, -2, src('manto', 0, .6, 1)), (.02, -4, bafo(1.1, [(0, 1), (1.1, 0)], 1)), (.03, -3, src(785927, 0, 1.2, 1.5, fo=.6)))
    return sala(reforca(m, 3), 1.3, .2)


@som('soltas_vai', -12.5)
def _():
    # as duas saem da mao e crescem
    return sala(mix(1.4, (0, -1, src(524215, .03, .9, .7)), (.08, -2, src(524215, .03, .9, .85)), (0, 0, src('chicote', .35, .9, .85, fo=.4)), (0, 0, boom(.6, 150, 50, 12, 5)), (.05, -10, aco(780, 1.2, 3.4)), (0, -5, src('espadao', .28, .8, 1.1))), 1.2, .19)


@som('soltas_volta', -14)
def _():
    # batem de volta na palma, uma e outra
    return sala(mix(1.0, (0, -3, src('golpe3', .1, .4, 1.1)), (.07, 0, src(439540, .1, .4, .9)), (.07, -1, boom(.3, 180, 60, 18, 10)), (.16, -1, src(439540, .1, .4, 1.05)), (.16, -10, aco(1300, .8, 5)), (.16, -3, src('soco3', 0, .4, 1.3))), .9, .17)


# ==================================================================================================== o golpe grande de cada sombra (tempos da cena gravada)

@som('igris_a1', -11.0)
def _():
    # cortes de alcance enorme .85 a 1.37, o ultimo em 2.15
    m = mix(3.6, (.1, -5, src('saca', .1, 1, .85)), (.0, -8, leva('aura', 6.6, .8, .8, [(0, .1), (.8, 1)])), (.76, 0, src('passo', 0, .7, .9)), *golpes([.85, .98, 1.1, 1.23, 1.37], 0, .72, 0),
            (2.02, -2, src('espadao', .1, .3, .7, fi=.05, fo=.05)), (2.15, 2, src('espadao', .28, 1.3, .6, fi=.004, fo=.6)), (2.15, 3, grave(1.6, 38, 3, 3.4, .06)), (2.15, 0, src('racha', .02, 2.4, 1, fo=1.2)), (2.15, -8, aco(430, 1.8, 2.4)))
    return sala(reforca(m, 3, bate=[-9, 2.15], cai=8), 1.6, .19)


@som('igris_a2', -10.5)
def _():
    # parado, corta quem chega; em 3.52 crava a espada no chao
    m = mix(5.2, (.1, -5, src(320521, 0, 1.6, .7, fo=.8)), (0, -9, leva('aura', 6.0, 1.2, .8, [(0, .1), (1.2, 1)])), *golpes([1.2, 1.45, 1.72, 1.98, 2.25, 2.5, 2.76, 3.0], -4, .8, 0),
            (3.2, -3, src('asa', .02, .35, .8, fo=.04)), (3.52, 0, src('exp3', 0, 2.6, .9, fo=1.2)), (3.52, 4, grave(2, 36, 3.2, 3.6, .06)), (3.52, 0, src('racha', .02, 2.6, .85, fo=1.3)), (3.52, 0, src(530486, .02, 1.6, .6)), (3.55, -9, aco(390, 2, 2)))
    return sala(reforca(m, 4, bate=[-9, 3.52], cai=8), 1.7, .2)


@som('beru_a1', -11.0)
def _():
    # dashs voando, um corte em cada um ate 2.07; sobe em 2.35 e desce esmagando em 2.9
    h = [.85, 1.02, 1.17, 1.3, 1.45, 1.58, 1.72, 1.83, 1.95, 2.07]
    m = mix(4.4, (0, -1, src(466830, 1.8, .8, 1.15)), (0, -4, src(807383, 0, .8, 1, hi=5000)), (.3, -4, leva(266014, .1, 2, 1.2, [(0, .4), (.6, 1), (2, .6)], fo=.3)), (.75, -7, leva(390733, 0, .8, 1, [(0, 1), (.8, .4)])), *golpes(h, -2, 1.15, -2),
            (2.35, 0, src('espada6', .55, .7, 1.1, fo=.25)), (2.35, -1, src('asa', 0, .6, 1.2)), (2.9, 1, src('exp1', 0, 2.4, .95, fo=1.2)), (2.9, 4, grave(1.8, 38, 3.2, 3.6, .06)), (2.9, 0, src('socao', 0, 1, .7)), (2.92, -4, src(703247, 0, 2, .9, fo=1)))
    return sala(reforca(m, 4, bate=[-9, 2.9], cai=8), 1.4, .18)


@som('beru_a2', -11.0)
def _():
    # mergulha na terra e fura por baixo de cada um: 1.22, 1.8, 2.37, 2.95, 3.53
    c = []
    for i, t in enumerate([1.22, 1.8, 2.37, 2.95, 3.53]):
        c += [(t - .4, -5, leva(400858, 4 + .3 * i, .4, 1.3, [(0, .3), (.4, 1)])), (t, 0, src(['casa1', 'casa2', 711657, 703248, 'parede'][i], 0, .9, .95, fo=.4)), (t, 1, boom(.5, 170, 46, 14, 6, 3)), (t, -2, src(['corta', 504615, 'katana', 574821, 'espada5'][i], [0, .13, .13, .05, .06][i], .5, .95)),
              (t, -7, src(466830, 1.8, .5, 1.2 + .05 * i))]
    m = mix(4.9, (0, -1, src(466830, 1.8, .8, 1)), (.3, -5, src(266014, .1, 1, 1)), (.6, -1, src('terra2', .3, .8, 1.3, fo=.4)), *c, (3.53, 3, grave(1.2, 40, 3, 3.4, .06)))
    return sala(reforca(m, 3, bate=[-9, 3.53], cai=8), 1.2, .16)


@som('tank_a1', -10.5)
def _():
    # atropela a rua de .83 a 2.53 e arremessa no chao em 3.18
    e = [(0, .3), (.4, 1), (1.6, 1), (1.9, .2)]
    pat = [(.75 + .2 * i, -1 - .8 * (i % 2), src('monstro', 0, .45, .95 + .08 * (i % 3), fo=.2)) for i in range(9)]
    m = mix(4.8, (0, 1, src(410343, 1.4, 1.2, .9, fo=.5)), (.7, -1, leva(222521, .6, 1.9, 1.1, e, fo=.4)), (.7, -3, leva('casa1', 0, 1.9, .9, e, fo=.4)), *pat, *pedras(1.7, 12, -7, .85), *[(t, -1, src('soco3', 0, .6, .8)) for t in (1.22, 1.43, 1.62, 2.02, 2.32)],
            (2.75, -3, src(410343, 1.4, .5, 1.1)), (3.18, 1, src('exp3', 0, 2.8, .8, fo=1.3)), (3.18, 5, grave(1.8, 33, 3.2, 3.8, .06)), (3.18, 0, src('racha', .02, 2.4, .8, fo=1.2)))
    return sala(reforca(m, 4, bate=[-9, 3.18], cai=8), 1.4, .17)


@som('tank_a2', -11.0)
def _():
    # urra em 1.17 e as presas de gelo crescem ate prender; em 2.73 estouram
    c = [(t, -4 + (t - 1.3), src([262635, 624163, 591152, 329744][i % 4], [.12, .04, .02, 8.1][i % 4], .5, .7 + .06 * (i % 5), fo=.2)) for i, t in enumerate([1.33, 1.43, 1.58, 1.7, 1.75, 2.05, 2.17, 2.3, 2.47, 2.6])]
    m = mix(4.2, (.3, -3, src('monstro', 0, .8, .9)), (.75, 2, src(410343, 1.4, 2, .8, fo=.8)), (1.17, 1, boom(.9, 120, 38, 9, 3.4, 3)), (1.17, -2, src('congela', .1, 1.7, .85, fo=.3)), *c,
            (2.73, 0, src('gelo3', .7, 1.6, .7)), (2.73, 0, src(336425, 0, 1.4, .6)), (2.73, 3, grave(1.4, 38, 3, 3.4, .06)), (2.74, -1, src('exp2', 0, 1.8, 1)))
    return sala(reforca(m, 3, bate=[-9, 2.73], cai=8), 1.4, .18)


@som('iron_a1', -10.3)
def _():
    # provoca todo mundo (grito, bate no escudo) e em 3.57 o machado parte a rua
    m = mix(5.4, (.3, 0, src(530486, .02, .9, .7)), (.75, 0, src(530486, .02, .9, .65)), (1.1, 2, src(354182, 0, 2.6, .9, fo=1)), (1.1, -2, src(342204, 0, 2, .7, fo=.8)), (1.1, -1, boom(1.2, 90, 40, 6, 2.6, 2.8)),
            (3.25, -2, src('espadao', .1, .32, .55, hi=4000, fi=.06, fo=.03)), (3.57, 1, src('exp4', 0, 3, .8, fo=1.5)), (3.57, 5, grave(1.8, 34, 3.4, 3.8, .06)), (3.57, 0, src(536736, .05, .4, .5)), (3.57, 1, src('racha', .02, 2.8, .8, fo=1.4)), (3.6, -3, leva(222521, .6, .8, 1.2, [(0, 1), (.8, 0)], fo=.3)))
    return sala(reforca(m, 4, bate=[-9, 3.57], cai=8), 1.6, .19)


@som('iron_a2', -11.5)
def _():
    # o machado vai (1.0, 1.13, 1.3) e volta (2.15 a 2.47), girando pesado no ar
    gira = [(.92 + .155 * i, -6 - .5 * abs(5 - i), src('espadao', .16, .22, .8 + .02 * (i % 3), hi=4500, fi=.04, fo=.08)) for i in range(10)]
    m = mix(3.8, (.3, -1, src(354182, 0, .9, 1.05, fo=.3)), (.85, 0, src('soco_ar2', .02, .5, .7)), (.85, 0, boom(.4, 160, 50, 14, 8)), *gira, *golpes([1.0, 1.13, 1.3, 2.15, 2.18, 2.33, 2.38], 0, .75, 0),
            (2.47, 1, src(530486, .02, 1.4, .75)), (2.47, 2, grave(1.1, 42, 2.8, 3.2, .06)), (2.47, 0, src('socao', 0, 1, .8)))
    return sala(reforca(m, 3, bate=[-9, 2.47], cai=8), 1.2, .16)


@som('tusk_a1', -10.5)
def _():
    # canto fundo, e a chuva de fogo cai de 2.67 a 3.4; tudo queima junto em 4.93
    q = [2.67, 2.77, 2.88, 2.98, 3.08, 3.2, 3.3, 3.4]
    c = [(t, 1 - (i % 3), src(['exp2', 'canhao1', 'exp1', 'exp3'][i % 4], 0, 1.3, 1 + .07 * (i % 5), fo=.7)) for i, t in enumerate(q)]
    m = mix(6.4, (0, 0, src(204912, .2, 2.6, .55, fi=.1, fo=1)), (.2, -3, coro(2.4, (61.7, 92.5, 123.5), [(0, .1), (1.8, 1), (2.4, .4)])), (.6, -4, leva('fogo3', .05, 2.2, .7, [(0, .1), (1.8, 1), (2.2, .4)], fo=.3)), *c, (2.67, 3, grave(2, 38, 2.8, 3.4, .1, 7)),
            (3.3, -3, leva('sopro_dragao', .1, 1.6, .8, [(0, .5), (1.6, 1)])), (4.93, 1, src('grande2', 0, 1.8, .9, fo=1)), (4.93, 4, grave(1.5, 34, 3, 3.6, .08)), (4.93, 0, src('fogo3', .05, 1.6, .8, fo=.8)))
    return sala(reforca(m, 4, bate=[2.67, 4.93], cai=8), 1.8, .19)


@som('tusk_a2', -10.5)
def _():
    # fica gigante e sopra fogo de 2.37 a 3.97
    e = [(0, .4), (.2, 1), (1.3, 1), (1.7, .2)]
    m = mix(5, (.3, 0, src(222523, 1.9, 1.8, .7, fo=.8)), (.3, 0, leva('tremor', 3, 1.9, .8, [(0, .1), (1.5, 1), (1.9, .5)], fo=.2)), (1.2, 1, src('monstro', 0, 1.2, .55)), (2.0, -2, bafo(.4, [(0, .2), (.4, 1)], .7)),
            (2.37, 1, src('canhao2', 0, 2.2, .8, fo=1)), (2.37, 4, grave(2, 36, 2.6, 3.6, .15, 9)), (2.37, 1, leva('sopro_dragao', .2, 1.7, .85, e, fo=.4)), (2.37, 0, leva(323496, .2, 1.7, .75, e, fo=.4)), (2.4, 0, src('fogo3', .05, 2.6, .8, fo=1.2)))
    return sala(reforca(m, 4, bate=[-9, 2.37], cai=8), 1.6, .18)


@som('kaisel_a1', -11.0)
def _():
    # rasante de chama .98 a 1.92, leva um na boca (3.2 a 4.4) e larga em 4.85
    bat = [(t, -2, src('asa', 0, .7, 1.1 + .05 * i, fo=.3)) for i, t in enumerate([.05, .45, 2.1, 2.5, 2.9])]
    m = mix(6, (0, 1, src('grito_dragao', 0, 1.6, 1.1, fo=.7)), *bat, (.9, 0, leva('sopro_dragao', .2, 1.2, 1, [(0, .5), (.2, 1), (1.0, 1), (1.2, .1)], fo=.3)), (.95, 1, src('exp2', 0, 1.6, 1, fo=.8)), (.95, 2, grave(1.3, 42, 2.4, 3.2, .1, 10)),
            (3.2, 0, src('faca', .06, .5, .8)), *[(t, -5, src([504615, 'aperta'][i % 2], [.13, .5][i % 2], .35, .85)) for i, t in enumerate([3.27, 3.55, 3.88, 4.1, 4.37])], (3.5, -3, src(342204, 0, 1.2, 1.1, fo=.5)),
            (4.85, 1, src('exp4', 0, 1.6, .95, fo=.9)), (4.85, 3, grave(1.1, 38, 3, 3.4, .08)), (4.85, 0, src(504626, .38, .8, .7)))
    return sala(reforca(m, 3, bate=[-9, 4.85], cai=8), 1.4, .17)


@som('kaisel_a2', -11.0)
def _():
    # bate as asas: 1.23, 1.88 e o vendaval em 2.43 joga tudo
    e = [(0, .2), (.9, .7), (1.4, 1), (2.3, 0)]
    m = mix(4.6, (.1, 0, src('grito_dragao', 0, 1.2, 1, fo=.5)), (1.1, 1, src('asa', 0, 1, .7)), (1.75, 2, src('asa', 0, 1, .65)), (2.38, 3, src('asa', 0, 1.2, .55, fo=.5)), (1.1, -1, leva(361487, 14, 2.3, 1.2, e, lo=50, fo=.6)), (1.1, -4, leva(94715, 5, 2.3, 1.2, e, fo=.6)),
            (2.43, 1, src(785927, 0, 2, .95, fo=1)), (2.43, 3, grave(1.6, 38, 2.8, 3.4, .06)), (2.5, -3, src(703247, 0, 2.2, 1, fo=1)), *pedras(1, 7, -8, 1.6))
    return sala(reforca(m, 3, bate=[-9, 2.43], cai=8), 1.5, .18)


@som('greed_a1', -10.5)
def _():
    # soco em cima de soco, cada vez mais rapido (.9 a 3.57), arrasta e larga em 3.98
    h = [.9, 1.07, 1.22, 1.37, 1.5, 1.63, 1.75, 1.88, 1.98, 2.1, 2.2, 2.3, 2.4, 2.5, 2.58, 2.68, 2.76, 2.85]
    c = []
    for i, t in enumerate(h):
        c += [(t, -3 + 3 * i / len(h), src(['soco3', 'socao', 'soco1', 'chute'][i % 4], [0, 0, .05, .06][i % 4], .4, .95 + .15 * R(), fo=.2)), (t, -4 + 3 * i / len(h), boom(.2, 190, 60, 22, 16))]
    m = mix(5.4, (0, 0, src(342204, 0, 1.4, .8, fo=.5)), (.5, -1, src('passo', 0, .7, .85)), *c, (2.88, 0, leva(844329, 5.2, .75, 1.1, [(0, 1), (.7, .8), (.75, .3)])), (2.88, 0, leva(222521, .7, .75, 1.2, [(0, 1), (.75, .6)])), *pedras(.6, 9, -5, 2.9),
            (3.98, 1, src('final', 0, 1.2, .8, fo=.5)), (3.98, 4, grave(1.4, 37, 3.2, 3.8, .06)), (3.98, 1, src('exp1', 0, 1.8, .9, fo=1)))
    return sala(reforca(m, 4, bate=[-9, 3.98], cai=8), 1.2, .15)


@som('greed_a2', -10.3)
def _():
    # crava as maos na rua (.67), arranca o pedaco e desce com ele em 2.67
    m = mix(4.8, (.2, -2, src(342204, 0, .8, .9, fo=.3)), (.67, 1, src('parede', 0, 1.6, .85, fo=.8)), (.67, 2, boom(.9, 140, 38, 10, 3.4, 3.2)), (1.0, 0, leva('penhasco', 1, 1.3, 1.1, [(0, .3), (.8, 1), (1.3, .3)], fo=.3)), (1.05, -2, leva(222521, .5, 1.2, .9, [(0, .4), (.9, 1), (1.2, .2)], fo=.3)),
            (2.35, -2, src('asa', .02, .32, .65, fo=.03)), (2.67, 1, src('grande2', 0, 3, .85, fo=1.6)), (2.67, 5, grave(2.2, 32, 3.4, 4, .06)), (2.67, 0, src('predio2', 1.1, 2.8, 1, fo=1.4)), (2.7, 0, src('racha', .02, 2.6, .8, fo=1.3)), *pedras(1.4, 9, -7, 2.9))
    return sala(reforca(m, 5, bate=[0.67, 2.67], cai=8), 1.7, .19)


@som('bellion_a1', -10.5)
def _():
    # a corrente enrola (1.0) e ele usa o alvo de martelo: 1.52, 1.98, 2.57, 3.22
    c = []
    for i, t in enumerate([1.52, 1.98, 2.57, 3.22]):
        c += [(t - .26, -3, src('chicote', .35, .3, .75, fo=.04)), (t, 0, src(['exp1', 'canhao1', 'exp3', 'exp4'][i], 0, 1.2 if i < 3 else 2.2, .95, fo=.7)), (t, 1, boom(.6, 150, 42, 12, 5, 3)), (t, -1, src(504626, .38, .5, .8))]
    m = mix(4.9, (.1, -2, src(167916, 0, 1, .8, fo=.4)), (.6, 0, src('chicote', .3, .9, .8, fo=.3)), (1.0, 0, src(235960, .65, .9, .75, fo=.4)), (1.0, -1, src('aperta', .2, .6, .8)), *c, (3.22, 4, grave(1.7, 35, 3.2, 3.8, .06)), (3.22, -2, src(530486, .02, 1.4, .6)))
    return sala(reforca(m, 4, bate=[1.52, 1.98, 2.57, 3.22], cai=8), 1.4, .17)


@som('bellion_a2', -10.0)
def _():
    # a jaula: laminas furam o chao de 1.42 a 3.2 em volta de todos e fecham em 3.47
    c = [(1.42 + 1.75 * i / 16, -5 + 3 * i / 16, src([395373, 320521, 'faca', 524215][i % 4], [.2, 0, .06, .03][i % 4], .4, .65 + .025 * i, fo=.2)) for i in range(16)]
    c += [(1.42 + 1.75 * i / 9, -4, src([711657, 'casa2', 703248][i % 3], 0, .4, 1 + .05 * i, fo=.2)) for i in range(9)]
    m = mix(5.4, (.1, -1, src(167916, 0, 1.4, .7, fo=.6)), (.7, 0, src(145729, .65, 1.2, .7, fo=.6)), (1.3, 0, leva('tremor', 3, 2.1, .9, [(0, .4), (2.1, 1)], fo=.05)), *c, *golpes([2.12, 2.35, 2.6, 2.83, 3.07, 3.3], -4, .85),
            (3.47, 1, src('espadao', .28, 1.3, .55, fi=.004, fo=.6)), (3.47, 5, grave(2, 33, 3.4, 4, .06)), (3.47, 1, src('grande2', 0, 2.8, .9, fo=1.5)), (3.47, 0, src(530486, .02, 1.6, .5)))
    return sala(reforca(m, 5, bate=[-9, 3.47], cai=8), 1.7, .19)


# ---------- o golpe comum de cada sombra, quando pega ----------

BATE = {
    'igris': (-13, lambda k, v: [(0, 0, src(['espada5', 'espadao'][k], [.06, .28][k], .9, .85 * v)), (0, -2, src(504615, .13, .5, .85)), (0, 0, boom(.4, 180, 52, 16, 8)), (0, -13, aco(640 * v, .9, 5))]),
    'beru': (-14, lambda k, v: [(0, 0, src([574821, 'corta'][k], [.05, 0][k], .5, 1.1 * v)), (.03, -2, src('katana', .13, .4, 1.3 * v)), (0, -2, boom(.25, 200, 65, 22, 13)), (0, -8, src(466830, 1.8, .35, 1.5 * v))]),
    'tank': (-12.5, lambda k, v: [(0, 0, src(['monstro', 'soco3'][k], 0, .9, .9 * v)), (0, -2, src('socao', 0, .8, .8)), (0, 1, boom(.5, 150, 42, 14, 6)), (0, -7, src(410343, 1.45, .6, 1.1 * v))]),
    'iron': (-12.5, lambda k, v: [(0, 0, src(536736, .05, .4, .65 * v)), (0, -1, src(530486, .02, .9, .85 * v)), (0, 1, boom(.5, 160, 44, 14, 6)), (0, -1, src(['soco3', 'socao'][k], 0, .8, .85))]),
    'tusk': (-13, lambda k, v: [(0, 0, src('fogo1', 0, .9, .9 * v)), (0, 0, src(['exp2', 'canhao1'][k], 0, 1, 1.25 * v, fo=.5)), (0, 0, boom(.45, 150, 48, 14, 7))]),
    'kaisel': (-13.5, lambda k, v: [(0, 0, src('faca', .06, .5, .8 * v)), (0, -1, src([422623, 504615][k], [1.0, .13][k], .4, .8)), (0, 0, boom(.35, 170, 52, 17, 9)), (0, -5, src('grito_dragao', .3, .45, 1.4 * v))]),
    'greed': (-12.5, lambda k, v: [(0, 0, src(['socao', 'soco1'][k], [0, .05][k], .9, .85 * v)), (0, 1, boom(.4, 170, 48, 16, 8)), (0, -5, src(422623, 1.0, .35, .8 * v))]),
    'bellion': (-12.5, lambda k, v: [(0, 0, src('chicote', .55, .7, .9 * v)), (0, -1, src(['espada6', 'espada5'][k], [.55, .06][k], .8, .85 * v)), (0, 0, boom(.45, 170, 46, 15, 7)), (0, -5, src(167914, .08, .7, .8 * v))]),
}
for _n, (_alvo, _f) in BATE.items():
    for _k in range(2):
        som(f'{_n}_bate_{_k + 1}', _alvo)(lambda k=_k, f=_f: sala(mix(.95, *f(k, [1, .9][k])), .8, .15))


# ====================================================================================================

if os.environ.get('JINWOO_PREVIA'):
    # na previa web as entradas sao mais longas que no jogo (ela ruge depois): os mesmos sons, com os tempos de la, noutra pasta
    PASTA = os.environ['JINWOO_PREVIA']
    for _n, _t in {'igris': 4.6, 'beru': 5.93, 'tank': 6.23, 'iron': 6.85, 'tusk': 6.27, 'kaisel': 8.3, 'greed': 6.03, 'bellion': 5.37}.items():
        SAI[_n] = SAI[_n][:3] + (_t,)
    SONS = {k: v for k, v in SONS.items() if k in {_n + '_surge' for _n in SAI}}
    som('emerge_longa', -11.5)(lambda: emerge(1.85, 4.9))
    som('surge_longa', -12.5)(lambda: surge(0, 5.2))
else:
    PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/jinwoo')


def salva(nome):
    f, alvo, kw = SONS[nome]
    g._seco = nome in EMENDA
    g.rng = np.random.default_rng(sum(map(ord, nome)))    # o mesmo som toda vez, sozinho ou com os outros
    x = g.master(f(), alvo, **kw)
    pasta = PASTA
    os.makedirs(pasta, exist_ok=True)
    arq = os.path.join(pasta, nome + '.ogg')
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(SR), '-ac', '1', '-i', '-', '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact',
                    '-c:a', 'libvorbis', '-q:a', '4', arq], input=x.astype(np.float32).tobytes(), check=True)
    X = np.abs(np.fft.rfft(x)) ** 2
    fr = np.fft.rfftfreq(len(x), 1 / SR)
    base, corpo = X[fr < 90].sum() / X.sum(), X[(fr >= 90) & (fr < 420)].sum() / X.sum()
    return f'{nome:18} {len(x) / SR:5.2f}s  {g.nivel(x):6.1f} LUFS(400ms)  alvo {alvo:5.1f}  pico {20 * np.log10(np.abs(x).max()):5.1f}  <90 Hz {100 * base:3.0f}%  90-420 {100 * corpo:3.0f}%  {os.path.getsize(arq) // 1024} KB'


if __name__ == '__main__':
    from multiprocessing import Pool
    nomes = sys.argv[1:] or list(SONS)
    with Pool() as p:
        for r in p.imap(salva, nomes):
            print(r, flush=True)
