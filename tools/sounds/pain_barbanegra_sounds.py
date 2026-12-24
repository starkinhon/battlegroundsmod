#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Pain (sounds/pain/*.ogg) e do Barba Negra (sounds/barbanegra/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta
de efeitos do Stark) + graves sintetizados. As ferramentas (src, mix, sala, master...) sao as de gilgamesh_sounds.py.

Uso: python3 tools/sounds/pain_barbanegra_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em pain_barbanegra_fontes.md.

A voz de cada um:
  Pain         a gravidade fria: a tigela de metal que soa quando o Rinnegan age, o ar que some e a pressao que volta.
  Barba Negra  as trevas sao grossas e molhadas (lama, bolha, bicho respirando fundo); o tremor e gelo de lago e vidro
               rachando com o chao inteiro por baixo.
Nada de chiado sintetico que sobe (Stark 2026-12-24): o que se mexe no ar e gravacao de vento, chicote, manto ou espada.
Os tempos sao os do codigo (ticks / 20). Todo som acaba sumindo aos poucos, menos os de EMENDA, seguidos na hora por outro.
"""
import os
import subprocess
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
from gilgamesh_sounds import SR, T, boom, coro, curve, eq, fade, mix, ronco, sala, sino, src

SONS = {}
EMENDA = {'pain_shinra_carga', 'pain_bansho_puxa', 'pain_haste_tira', 'pain_vila_sobe', 'pain_vila_silencio', 'pain_lua_forma', 'pain_lua_cai',
          'pain_redoma_forma', 'pain_redoma_fecha', 'pain_humano_aviso', 'pain_humano_arranca', 'pain_asura_bracos', 'pain_tempestade_gira',
          'barbanegra_kurouzu_braco', 'barbanegra_kurouzu_puxa', 'barbanegra_chao_pula', 'barbanegra_buraco_toca', 'barbanegra_buraco_abre',
          'barbanegra_kaikyo_agarra', 'barbanegra_liberacao_incha', 'barbanegra_terremoto_buraco', 'barbanegra_terremoto_trevas', 'barbanegra_terremoto_luz'}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


def R():
    return g.rng.random()


def vento(d, a, v0, v1, env, sp=1.0, lo=60, prof=.4):
    """Vento gravado girando: v0 a v1 voltas por segundo."""
    ar = src(361487, a, d * sp + .2, sp, lo=lo, fo=.03)[:int(d * SR)]
    n = len(ar)
    gira = 1 + prof * np.sin(2 * np.pi * np.cumsum(np.interp(np.arange(n) / SR, [0, d], [v0, v1])) / SR)
    return ar * gira * curve(d, env)[:n]


def pedras(d, n, ganho, t0=0.0, curva=1.0, sp=1.0):
    """Pedras e blocos soltos batendo, espalhados por d segundos (curva < 1: cada vez mais juntas)."""
    c = []
    for i in range(n):
        t = t0 + d * ((i + R()) / n) ** curva
        k = [711657, 703247, 703248, 332058, 385938, 'casa2'][int(R() * 6)]
        c.append((t, ganho - 6 * R(), src(k, .02 if k != 385938 else .15, .5 + .4 * R(), sp * (.75 + .5 * R()), fo=.25)))
    return c


# ==================================================================================================== Pain

def tigela(d, sp=1.0):
    """A nota do Rinnegan: tigela tibetana grave, com o corpo dela dobrado uma oitava abaixo."""
    x = src(421829, 0, d * sp, .8 * sp, fo=.5 * d)
    y = src(616335, 0, d * sp, .5 * sp, fo=.5 * d)
    n = min(len(x), len(y), int(d * SR))
    return fade(x[:n] + .8 * y[:n], .001, .4 * d)


def puxao(d, sp=1.0):
    """Atracao: a magia de gravidade gravada, ao contrario, com o pano do alvo batendo."""
    x = src('grav1', .05, d * sp, sp, rev=True, fi=.35 * d, fo=.02)
    return x[:int(d * SR)]


def pressao(k=1.0, d=3.0):
    """O Shinra Tensei: uma parede de pressao. Estalo do som quebrado, o grave e o ar indo embora."""
    return mix(d, (0, 0, src(785927, 0, d, .95 * k, fo=d * .5)), (0, 0, boom(min(d, 1.6), 150 * k, 32 * k, 9, 2.4, 3)), (0, -3, src('launch', .2, d, .9 * k, fo=d * .5)),
               (.02, -6, src(814053, 0, d, 1.1 * k, fo=d * .5)))


@som('pain_shinra_carga', -15)
def _():
    # 0 a .5 s: o anel fecha no chao, a tigela soa e o ar some
    return sala(mix(.52, (0, -2, tigela(.52)), (0, -5, puxao(.5, 1.2)), (0, -7, src('tremor', 2, .5, 1.1, fi=.2, fo=.03)), (.3, -14, src(711657, .3, .2, 1.4))), .5, .12)


@som('pain_shinra_solta', -9)
def _():
    return sala(mix(3, (0, 1, pressao(1, 3)), (0, -2, src('exp2', 0, 2.5, .85, fo=1)), (.03, -4, src('racha', .02, 3, .95, fo=1.3)), (.08, -8, src(361487, 14.5, 1.6, 1.3, lo=80, fi=.02, fo=1.3)),
                    (.25, -9, src(703247, .1, 2.6, .85)), (0, -9, tigela(2.4, .75))), 1.8, .22)


@som('pain_shinra_mao', -9.5)
def _():
    # com alguem na mao: menor, seco, e o corpo some pela rua
    return sala(mix(1.9, (0, 0, pressao(1.25, 1.8)), (0, -2, src('socao', 0, 1.1, .85)), (0, -4, src(504626, .38, .8, .85)), (.04, -5, src('espadao', .35, 1, .8, hi=4000, fo=.5)),
                    (.05, -8, src(711657, 0, 1.6, .9))), 1.4, .2)


@som('pain_bansho_puxa', -13.5)
def _():
    # 0 a .4 s ele mira (a tigela); de .4 a .8 o alvo vem voando, a pancada na mao e o pain_bansho_pega
    return sala(mix(.82, (0, -3, tigela(.8, 1.15)), (0, -9, src('tremor', 1, .8, 1.1, fi=.3, fo=.03)), (.38, -1, puxao(.43, 1.35)), (.4, -4, src('chicote', .35, .42, .8, fi=.04, fo=.03)),
                    (.4, -3, boom(.3, 130, 60, 14, 9)), (.45, -8, src(703248, .05, .4, 1.1, fo=.05))), .7, .14)


@som('pain_bansho_pega', -13)
def _():
    # .8 s: o corpo para na mao dele e fica preso ate 2.1 s
    return sala(mix(1.35, (0, 0, src('soco3', 0, .8, .85)), (0, -2, boom(.5, 170, 52, 15, 7)), (0, -5, src('manto', 0, .7, .9, fo=.25)), (.05, -12, src('aperta', .4, 1.2, .8, fi=.1, fo=.5)),
                    (.02, -9, tigela(1.3, .9)), (.05, -12, ronco(1.2, 48, [(0, .3), (.3, 1), (1.2, 0)], 9))), 1, .16)


@som('pain_bansho_repele', -11)
def _():
    return sala(mix(1.5, (0, 0, pressao(1.4, 1.4)), (0, -4, src('soco1', .05, .7, .9)), (.02, -5, src('golpe3', .18, .4, .8)), (0, -11, tigela(1.2, 1.25))), 1.2, .18)


@som('pain_haste_tira', -17)
def _():
    # as tres hastes correm para fora da manga; a primeira sai em .4 s
    return sala(mix(.42, (0, -3, src(592023, 2.85, .4, .9, lo=250)), (.02, -6, src('manto', 0, .4, 1.1, fo=.1)), (.12, -7, src(340615, .55, .28, .8, lo=300)), (.02, -10, tigela(.4, 1.5))), .5, .12)


def haste_lanca(k):
    sp = [1, 1.09, .92][k]
    return sala(mix(.7, (0, -1, src(['golpe1', 'golpe2', 'soco_ar1'][k], [.08, .12, .05][k], .45, 1.05 * sp)), (0, -6, src(524215, .03, .5, .72 * sp, lo=600)),
                    (0, -4, src(421094, .84, .4, 1.1 * sp)), (0, -5, boom(.2, 230, 80, 26, 17))), .7, .15)


def haste_corpo(k):
    sp = [1, .9, 1.1][k]
    return sala(mix(1.1, (0, 0, src('faca', .06, .7, .8 * sp)), (0, -1, src(504626, .4, .5, .95 * sp)), (0, -2, boom(.4, 190, 55, 18, 8)), (.004, -7, sino(1, 185 * sp, 3.6, ((1, 1), (2.76, .5), (5.4, .2)), .005)),
                    (.01, -10, src('aperta', 1 + k * .6, .8, .7, fo=.4))), .9, .16)


def haste_chao(k):
    sp = [1, .88, 1.12][k]
    return sala(mix(1.2, (0, -1, boom(.4, 170, 52, 18, 8)), (0, -2, src(711657, 0, 1, 1.05 * sp)), (0, -4, src(389680, 1.41, .8, .55 * sp, lo=200)), (.004, -7, sino(1.1, 196 * sp, 3.2, ((1, 1), (2.76, .5), (5.4, .25)), .005))), 1, .18)


for _k in range(3):
    som(f'pain_haste_lanca_{_k + 1}', -14.5)(lambda k=_k: haste_lanca(k))
    som(f'pain_haste_corpo_{_k + 1}', -12.5)(lambda k=_k: haste_corpo(k))
    som(f'pain_haste_chao_{_k + 1}', -14)(lambda k=_k: haste_chao(k))


@som('pain_defende', -13)
def _():
    # a guarda segura a haste, a esfera ou a mao dele
    return sala(mix(1.1, (0, 0, src('robo', 0, .9, 1.15)), (0, -3, src(439540, .1, .4, .8, lo=200)), (0, -2, boom(.35, 200, 65, 18, 9)), (.004, -9, sino(.9, 262, 4))), .9, .18)


@som('pain_vila_sobe', -13)
def _():
    # 0 a 2 s: ele sobe 40 blocos sem esforco. So o manto, a tigela e o vento de cima
    return sala(mix(2.03, (0, -2, tigela(2, .7)), (0, -3, boom(1, 90, 36, 7, 3)), (.05, -6, src('voo', 9, 2, .9, fi=.4, fo=.1)), (.1, -4, src('manto', 0, .9, .75, fo=.3)), (.9, -6, src('manto', 0, .9, .9, fo=.3)),
                    (.2, -10, vento(1.8, 3, .7, 1.2, [(0, 0), (1.2, 1), (1.8, .7)], 1.1)), (.2, -9, coro(1.8, (73.4, 110, 146.8), [(0, 0), (1.4, 1), (1.8, .8)]))), 1.6, .24)


@som('pain_vila_silencio', -20)
def _():
    # 2 a 2.9 s: o mundo para. Um coracao, a tigela longe e nada mais; e o vazio que faz o golpe ser grande
    return sala(mix(.92, (0, 0, src(588575, 0, .8, .8)), (.02, -8, tigela(.9, 1.5)), (.45, -2, src(588575, 0, .45, .75, fo=.1)), (0, -13, src(713696, 0, .9, .8, fi=.1, fo=.05))), 1.4, .3)


@som('pain_vila_solta', -8)
def _():
    # 2.9 s: a casca vai a 92 blocos em 2.7 s, chega no chao em ~.55 s e leva a vila inteira
    return sala(mix(8, (0, 2, src('grande1', 0, 8, .75, fo=3.5)), (0, 1, pressao(.7, 4.5)), (0, 0, boom(3.6, 130, 24, 5, .95, 3.6)), (0, -2, src('final', 0, 1.3, .6, fo=.4)),
                    (.5, 0, src('racha', 0, 5.4, .7, fo=1.6)), (.55, -1, src('predio2', .1, 6.2, .85, fi=.05, fo=2)), (.8, -4, src(845932, .3, 6, .85, fi=.3, fo=2)), (.3, -5, src(361487, 13.5, 5, 1.15, lo=60, fi=.2, fo=3)),
                    (1.6, -5, src('penhasco', 1, 7, 1.05, fi=.6, fo=3)), (0, -9, tigela(6, .5))), 3, .27)


@som('pain_lua_forma', -13)
def _():
    # 0 a .9 s o nucleo preto cresce na mao; ate 2.1 s sobe 60 blocos
    return sala(mix(2.12, (0, -2, tigela(2.1, .6)), (0, -5, src(568574, 0, 2.1, .7, fi=.3, fo=.05)), (0, -6, puxao(.88, .9)), (.88, -1, boom(.8, 110, 38, 9, 4)), (.88, -3, src('asa', .05, 1.1, .75, fo=.4)),
                    (.9, -7, src('voo', 12, 1.3, 1, fi=.1, fo=.2)), (1.2, -9, src('tremor', 3, .95, .8, fi=.6, fo=.04))), 1.5, .22)


@som('pain_lua_nasce', -10)
def _():
    # 2.1 s: la em cima ela abre e o chao inteiro obedece
    return sala(mix(5, (0, 1, boom(2.6, 100, 26, 5, 1.3, 3.2)), (0, -1, src('canhao2', 0, 2.7, .6, fo=1)), (0, 0, src('terra2', .1, 4.8, .85, fo=1.5)), (.1, -3, src(222521, .2, 4.6, .9, fi=.1, fo=2)),
                    (0, -4, tigela(4.6, .5)), (.3, -6, coro(4.2, (55, 73.4, 110, 146.8), [(0, 0), (1, 1), (2.4, .8), (4.2, 0)])), (.5, -9, src(655368, 2, 4, .8, fi=.3, fo=1.5))), 2.6, .3)


def lua_puxa(k):
    # o chao sendo arrancado devagar: toca a cada 2 s enquanto a lua cresce, um por cima do fim do outro
    a = [.5, 3.5, 6.5][k]
    return sala(mix(2.9, (0, -1, src(222521, a, 2.9, .9, fi=.5, fo=1.2)), (.1, -4, src(400858, a * .8, 2.7, .75, fi=.5, fo=1.2)), (.3, -7, src(457529, a * .7, 2.2, .7, fi=.4, fo=1)),
                    (.2, -8, src('casa1', 0, 2, .7 + .1 * k, fi=.2, fo=.8)), *pedras(2.3, 6, -11, .2, sp=.8)), 1.6, .2)


for _k in range(3):
    som(f'pain_lua_puxa_{_k + 1}', -17)(lambda k=_k: lua_puxa(k))


@som('pain_lua_cai', -10.5)
def _():
    # 1.5 s de queda: comeca parada e chega enorme
    d = 1.5
    e = [(0, .15), (.6, .35), (1.2, .8), (d, 1)]
    q = src(698696, 5.6, 1.7, 1.05, lo=30, fo=.02)[:int(d * SR)]
    f = src('missil', .2, 1.7, .55, fo=.02)[:int(d * SR)]
    return sala(mix(d + .02, (0, -3, boom(.9, 80, 34, 6, 3)), (0, -3, src(844329, 5.6, 1.5, .9, fi=.1, fo=.1)), (0, 1, q * curve(d, e)[:len(q)]), (0, -4, f * curve(d, e)[:len(f)]),
                    (0, -2, ronco(d, [(0, 30), (d, 52)], e, [(0, 5), (d, 15)])), (.2, -5, vento(1.28, 14, 2, 6, [(0, .1), (1.28, 1)], 1.1))), 1.2, .16)


@som('pain_lua_impacto', -8)
def _():
    return sala(mix(7, (0, 1, src('explosao', 1.18, 4, .65, fo=2)), (0, 1, src('exp4', 0, 4, .6, fo=2)), (0, 1, boom(3.2, 120, 24, 5, 1.0, 3.6)), (0, 0, src(522099, 0, 1.2, .6)), (.05, -1, src('parede', 0, 4.8, .7, fo=2)),
                    (.3, -3, src('penhasco', 1, 7, .95, fi=.3, fo=3)), (.4, -6, src(488660, 3.4, 3, .6, fi=.2, fo=1.5)), *pedras(3.6, 16, -9, .6, 1.3, .7)), 2.8, .26)


@som('pain_redoma_forma', -16)
def _():
    return sala(mix(.52, (0, -2, tigela(.5, 1.3)), (0, -3, puxao(.5, 1.5)), (0, -8, src(568574, 0, .5, 1.0, fi=.1, fo=.05))), .5, .14)


@som('pain_redoma_lanca', -13)
def _():
    return sala(mix(1.4, (0, -1, boom(.5, 180, 55, 15, 7)), (0, -2, src('grav1', .35, 1.2, 1.2, fo=.5)), (0, -3, src('soco_ar2', .02, .5, .8)), (.02, -5, src('voo', 14, 1.3, 1.3, fi=.03, fo=.7))), 1, .18)


@som('pain_redoma_bate', -10.5)
def _():
    return sala(mix(1.5, (0, 0, src('socao', 0, 1.1, .75)), (0, -1, src('chute', .15, 1, .8)), (0, 0, boom(.8, 170, 42, 12, 4.5)), (.01, -4, src(711657, 0, 1.3, .8)), (0, -10, tigela(1.2, 1.1))), 1.1, .17)


@som('pain_redoma_arrasta', -12)
def _():
    # 2.25 s levando o alvo e arrancando o chao, cada vez mais devagar; as pedras fecham em volta
    d = 2.25
    e = [(0, 1), (.8, .85), (1.8, .5), (d, .25)]
    a = src(844329, 5.2, 2.6, 1.05, fi=.03, fo=.3)[:int(d * SR)]
    b = src(400858, 4.2, 2.6, .9, fi=.03, fo=.3)[:int(d * SR)]
    return sala(mix(d + .1, (0, 0, a * curve(d, e)[:len(a)]), (0, -1, b * curve(d, e)[:len(b)]), (0, -5, src('casa1', 0, 2, .85, fo=.6)), (0, -4, src('tremor', 4, 2.2, 1, fo=.6)),
                    *pedras(2.1, 17, -4, .1, 1.0, .9)), 1, .15)


@som('pain_redoma_fecha', -12)
def _():
    # a redoma fecha num baque de pedra; .7 s de aperto ate estourar
    return sala(mix(.72, (0, 0, src(512243, 6.66, .7, .75, fo=.1)), (0, -1, boom(.5, 130, 45, 14, 6)), (.05, -5, src('aperta', 2.4, .7, .6, fi=.05, fo=.03)), (.08, -5, src(457529, 5.9, .65, .75, fi=.1, fo=.03)),
                    (.1, -7, ronco(.6, [(0, 45), (.6, 75)], [(0, .2), (.6, 1)], 16)))  , .5, .1)


@som('pain_redoma_explode', -9)
def _():
    return sala(mix(3.6, (0, 1, src('exp1', 0, 3.3, .85, fo=1.4)), (0, 0, src('parede', 0, 3.6, .85, fo=1.5)), (0, 0, boom(1.6, 150, 34, 9, 2.4, 3)), (0, -3, src(785927, 0, 2, 1.1, fo=1)), *pedras(2.2, 14, -7, .25, 1.4, .85)), 1.8, .22)


@som('pain_redoma_vazia', -13)
def _():
    return sala(mix(1.4, (0, -1, src('exp3', 0, 1.4, 1.25, fo=.7)), (0, -2, boom(.6, 160, 50, 13, 6)), (0, -5, src('grav1', .5, .9, 1.1, fo=.4)), (.05, -8, src(703248, .05, 1.2, 1.1))), 1.1, .18)


@som('pain_preta_abre', -14)
def _():
    # a barreira veste o corpo: tigela mais aguda, o sopro para dentro
    return sala(mix(1.6, (0, -3, tigela(1.6, 1.35)), (0, -5, src(338344, 3.0, 1.4, .8, fi=.15, fo=.6)), (0, -4, boom(.5, 120, 55, 12, 7)), (.02, -5, src('grav2', .9, 1.3, 1.1, fi=.05, fo=.7)),
                    (.05, -12, src(362134, 0, 1.4, .7, fo=.7))), 1.5, .26)


def preta_bebe(k):
    sp = [1, 1.12][k]
    return sala(mix(.95, (0, -1, src('warp', .1, .8, .85 * sp)), (0, -2, puxao(.35, 1.6 * sp)), (.33, -2, boom(.4, 110, 48, 13, 8)), (.33, -7, tigela(.6, 1.6 * sp))), 1, .22)


for _k in range(2):
    som(f'pain_preta_bebe_{_k + 1}', -13)(lambda k=_k: preta_bebe(k))


@som('pain_preta_suga', -15)
def _():
    # 1.5 s tirando a estamina de quem encosta: puxadas curtas, como respirar pelo outro
    c = [(0, -5, src(338344, 2.6, 1.6, .7, fi=.1, fo=.4)), (0, -8, src(713696, 0, 1.5, 1, fi=.1, fo=.5))]
    for i in range(4):
        c.append((.05 + i * .37, -3 - i, puxao(.32, 1.3 + .08 * i)))
    return sala(mix(1.5, *c), 1.3, .24)


@som('pain_preta_fecha', -18)
def _():
    return sala(mix(1, (0, -3, tigela(1, 1.7)), (0, -6, src('grav1', .6, 1, 1.2, fo=.5)), (0, -8, src(338344, 4, .9, 1, fo=.5))), 1.3, .26)


@som('pain_preta_estoura', -10.5)
def _():
    # energia demais: a barreira racha, e o corpo vira pedra por fora em .6 s
    c = [(0, 0, src(244238, .18, 1.2, .6)), (0, 0, src('exp2', 0, 2, 1, fo=1)), (0, -1, boom(1, 160, 40, 10, 3.6, 2.8)), (.25, -2, src('congela', 0, 2, .55, hi=5000, fo=1)),
         (.3, -3, src(457529, 5.8, 1.6, .7, fi=.15, fo=.5)), (.95, -1, src(558254, .3, .7, .8)), (.95, -3, src(522099, 0, 1, .9))]
    return sala(mix(2.6, *c), 1.4, .2)


@som('pain_humano_aviso', -14.5)
def _():
    # .7 s de aviso (o alvo precisa ouvir), a corrida e a mao chegando em ~1 s
    return sala(mix(1.02, (0, -3, tigela(1, 1.0)), (0, -2, src(239965, 6.9, 1.0, .75, fi=.25, fo=.1)), (0, -5, src(595050, .02, .95, 1.1, fo=.05)), (.68, -1, src('passo', 0, .4, .9, fo=.1)), (.7, -4, src('manto', 0, .4, 1, fo=.1))), 1, .2)


@som('pain_humano_arranca', -11.5)
def _():
    # a mao fecha na cabeca e a alma vem saindo durante 1.05 s: o corpo segura, ela estica
    d = 1.07
    return sala(mix(d, (0, 0, src('soco3', 0, .7, .8)), (0, -2, boom(.5, 160, 48, 14, 7)), (.04, -3, src('aperta', .9, 1.0, .75, fi=.05, fo=.05)), (.05, -2, src(121584, 2.4, 1.0, .75, fi=.15, fo=.05)),
                    (.05, -4, src(239965, 7.4, 1.0, .6, fi=.2, fo=.05)), (.1, -6, puxao(.95, .7)), (.1, -7, ronco(.95, [(0, 40), (.95, 62)], [(0, .2), (.95, 1)], 13))), 1, .2)


@som('pain_humano_alma', -12)
def _():
    # sai de uma vez: um estalo sem peso e o lamento dela solto no ar
    return sala(mix(3, (0, -1, src(561544, 0, .7, .6)), (0, 0, boom(.8, 110, 38, 9, 4.5)), (0, -2, src('chicote', .55, 1, .75, fo=.5)), (.05, -2, src(152721, .4, 2.4, .7, fi=.03, fo=1.4)),
                    (.05, -5, src(121584, 2.6, 2.8, .9, fi=.05, fo=1.6)), (.05, -8, coro(2.8, (220, 261.6, 329.6), [(0, 0), (.3, 1), (2.8, 0)])), (0, -10, tigela(2.4, .8))), 2.4, .34)


@som('pain_humano_volta', -16)
def _():
    return sala(mix(1.4, (0, -4, src(152721, .3, .9, 1.0, rev=True, fi=.3, fo=.05)), (.75, -1, boom(.45, 110, 50, 13, 8)), (.75, -4, src(561544, 0, .6, .8)), (.75, -8, tigela(.8, 1.5))), 1.5, .28)


@som('pain_asura_bracos', -13)
def _():
    # 0 a .7 s: os bracos rasgam o manto, desdobram junta por junta e os antebracos abrem
    return sala(mix(.74, (0, -2, src('manto', 0, .5, .8, fo=.2)), (0, 0, src(739197, .42, .55, .9, fo=.2)), (.05, -2, src(687150, .05, .6, .8, fo=.1)), (.12, -2, src(530486, .04, .4, 1.1, fo=.2)),
                    (.3, -3, src(740246, .35, .4, .7, fo=.1)), (.33, -1, src(123253, 2.75, .4, 1.1, fo=.1)), (.52, 0, src(123253, 2.78, .3, .95, fo=.1)), (.54, -4, src(581083, .02, .25, .9, fo=.1)), (0, -3, boom(.4, 130, 50, 14, 8))), .7, .13)


def asura_missil(k):
    # sai do braco e faz a curva: .85 s ate o chao
    sp = [1, 1.1, .92][k]
    return sala(mix(1.1, (0, 0, src([521377, 398213, 'foguete'][k], 0, .9, 1.05 * sp, fo=.5)), (0, -4, boom(.3, 190, 60, 18, 10)), (.03, -5, src(151858, 1.5, 1, 1.15 * sp, fi=.05, fo=.5)), (0, -8, src(581083, .02, .5, 1.1 * sp))), .9, .15)


def asura_explode(k):
    e = ['exp1', 'exp2', 'exp3', 'canhao1'][k]
    return sala(mix(1.9, (0, 0, src(e, 0, 1.9, [1.15, 1.05, 1.0, 1.0][k], fo=1)), (0, -2, boom(.8, 160, 42, 12, 4.5)), (0, -6, src(132929, 0, 1.6, 1 + .08 * k, fo=.8)), (.12, -7, src([703247, 703248, 711657, 'casa2'][k], .05, 1.5, .95))), 1.3, .18)


for _k in range(3):
    som(f'pain_asura_missil_{_k + 1}', -14.5)(lambda k=_k: asura_missil(k))
for _k in range(4):
    som(f'pain_asura_explode_{_k + 1}', -12)(lambda k=_k: asura_explode(k))


@som('pain_asura_fecha', -17)
def _():
    return sala(mix(.95, (0, -2, src(687150, 3.6, .7, .85, fo=.2)), (.1, -3, src(739197, 4.6, .8, 1.0, fi=.05, fo=.3)), (.5, 0, src(123253, 2.78, .5, .9)), (.55, -5, src('manto', 0, .4, 1, fo=.2))), .8, .15)


@som('pain_tempestade_gira', -11.5)
def _():
    # 0 a 2.6 s: tudo em volta entra em orbita, cada vez mais rapido e mais cheio
    d = 2.6
    e = [(0, .25), (1.75, .9), (2.5, 1), (d, .7)]
    return sala(mix(d + .02, (0, -4, tigela(2.6, .75)), (0, 1, vento(d, 13, 1.1, 4.2, e, 1.1, prof=.5)), (0, -3, src('terra2', 1.2, 2.6, .95, fi=.8, fo=.05)), (0, -3, src('chicote', .1, 1.8, .6, fi=.4, fo=.4)),
                    (0, -6, ronco(d, [(0, 34), (d, 58)], e, [(0, 2.2), (d, 8.4)])), (.2, -5, src(400858, 3.6, 2.4, .85, fi=.6, fo=.05)), *pedras(2.35, 24, -6, .1, .7, .9)), 1.2, .15)


@som('pain_tempestade_solta', -8.8)
def _():
    # 2.6 s: para tudo num instante e sai como estilhaco
    return sala(mix(3.6, (0, 1, pressao(.9, 3.2)), (0, 0, src('exp3', 0, 3.5, .8, fo=1.4)), (0, -1, src('grande2', 0, 3.6, .95, fo=1.6)), (.1, -4, src('predio2', 1.6, 3.2, 1, fi=.1, fo=1.4)), *pedras(1.8, 22, -5, .12, 1.3, 1.0)), 1.8, .22)


# ==================================================================================================== Barba Negra

def fera(d, sp=1.0, fi=.1):
    """O fundo das trevas: bicho grande soltando o ar, bem grave."""
    x = src(276577, 1.6, d * sp * .6 + .1, .6 * sp, fi=fi, fo=.4 * d)
    y = src(563690, 1.0, d * sp * .45 + .1, .45 * sp, hi=1500, fi=fi, fo=.4 * d)
    n = min(len(x), len(y), int(d * SR))
    return x[:n] + .7 * y[:n]


def lodo(d, a=0.0, sp=1.0, fi=.05):
    """Trevas grossas se mexendo: lama fervendo e bolha pesada."""
    n = int(d * SR)
    x = src(577880, 1 + a, d * sp + .1, sp, fi=fi, fo=.3 * d)[:n]
    y = src(207142, 2.4 + a, d * sp * .6 + .1, .6 * sp, lo=80, hi=3500, fi=fi, fo=.3 * d)[:n]
    m = min(len(x), len(y))
    return x[:m] + .7 * y[:m]


def trinca(k=0, sp=1.0, d=1.6):
    """O ar rachando: gelo de lago partindo, com o vidro por cima."""
    a = [(329744, 6.5), (342546, 4.05), (377484, 3.2), (422623, .95)][k % 4]
    return mix(d, (0, 0, src(a[0], a[1], d * sp, .8 * sp, fo=.5 * d)), (0, -3, src('vidro', 0, 1.2, .55 * sp, fo=.6)), (0, -3, src(624163, .04, .6, .55 * sp)))


def lago(d, sp=1.0):
    """O lago congelado inteiro respondendo: o 'piu' grave que corre por baixo do gelo."""
    return mix(d, (0, 0, src(497048, 3.0, d * sp, .7 * sp, fo=.6 * d)), (.02, -4, src(779044, 17.3, min(1.1, d) , .7 * sp, fo=.4)))


def sismo(d, a=0.0, sp=1.0, fi=.02):
    """O chao tremendo de verdade."""
    n = int(d * SR)
    x = src('terra2', a, d * sp + .1, sp, fi=fi, fo=.45 * d)[:n]
    y = src('tremor', 5.8 + a, d * sp + .1, sp, fi=fi, fo=.45 * d)[:n]
    m = min(len(x), len(y))
    return x[:m] + .8 * y[:m]


@som('barbanegra_engole', -13)
def _():
    # a passiva: a escuridao abre no peito e come metade do golpe
    return sala(mix(1.5, (0, -1, fera(1.4, 1.2, .02)), (0, -2, src(560953, 2.8, .9, .6, fo=.4)), (.05, -2, src('grav2', .9, 1.2, .9, fi=.05, fo=.5)), (.3, 0, boom(.7, 90, 36, 9, 5))), 1.2, .2)


@som('barbanegra_kurouzu_braco', -15)
def _():
    # 0 a .45 s: as trevas sobem pelo braco
    return sala(mix(.47, (0, 0, lodo(.45, 0, 1.2)), (0, -2, fera(.45, 1.1, .1)), (0, -4, boom(.4, 80, 45, 9, 5)), (.1, -7, src('fogo3', .1, .36, .8, fi=.1, fo=.05))), .6, .14)


@som('barbanegra_kurouzu_ralo', -12.5)
def _():
    # .45 a 1.35 s: a mao vira um ralo e puxa tudo na frente
    d = 1.0
    return sala(mix(d, (0, -1, vento(d, 14, 3, 7, [(0, .5), (.3, 1), (d, .5)], .9, prof=.5)), (0, 0, src('grav2', .8, 1.0, .85, fi=.03, fo=.3)), (0, -2, lodo(d, 1, 1.0)), (0, -2, fera(d, 1.0, .05)),
                    (0, -3, ronco(d, [(0, 38), (d, 50)], [(0, .6), (.4, 1), (d, .3)], 12)), *pedras(.8, 6, -10, .05)), 1, .16)


def bn_come(k):
    return sala(mix(.8, (0, 0, src([589613, 447930][k], .04, .45, .55, fo=.2)), (0, -2, src('veneno', .5, .5, .7, fo=.2)), (.05, -1, boom(.45, 100, 42, 12, 7)), (0, -5, fera(.6, 1.5, .02))), .9, .16)


for _k in range(2):
    som(f'barbanegra_come_{_k + 1}', -14.5)(lambda k=_k: bn_come(k))


@som('barbanegra_kurouzu_puxa', -12)
def _():
    # .75 s: alguem veio no ralo, arrastado pelo chao ate a mao dele
    d = .77
    return sala(mix(d, (0, 0, src('chicote', .3, .75, .7, fi=.03, fo=.04)), (0, -1, vento(d, 15, 4, 10, [(0, .4), (d, 1)], 1.1, prof=.5)), (0, -2, src(400858, 4.5, .75, 1.0, fo=.05)), (0, -3, lodo(d, 2, 1.2)),
                    (0, -3, ronco(d, [(0, 40), (d, 70)], [(0, .3), (d, 1)], 15)), *pedras(.65, 7, -8, .03)), .8, .13)


@som('barbanegra_kurouzu_segura', -12)
def _():
    # o pescoco na mao; as trevas cobrem o corpo e ficam ate 2.05 s depois
    return sala(mix(2.1, (0, 0, src('soco1', .05, .8, .75)), (0, 0, boom(.7, 140, 42, 12, 5)), (.03, -4, src('aperta', .5, 1.6, .7, fi=.05, fo=.7)), (.1, -2, lodo(1.9, 3, .9, .2)), (.1, -3, fera(1.9, .9, .3))), 1.1, .16)


@som('barbanegra_kurouzu_solta', -17)
def _():
    return sala(mix(1, (0, -1, lodo(.9, 5, 1.2, .01)), (0, -3, src('manto', 0, .6, .8, fo=.3)), (.2, -3, src('soco1', .05, .5, 1, hi=2500))), .9, .15)


@som('barbanegra_kurouzu_soco', -9)
def _():
    # a queima-roupa: o soco, o ar trinca no corpo e ele atravessa as casas
    return sala(mix(3, (0, 1, src('socao', 0, 1.1, .7)), (0, 0, trinca(0, .95, 1.8)), (0, 1, boom(1.4, 170, 34, 10, 2.8, 3)), (0, -1, src('exp1', 0, 2.8, .95, fo=1.2)), (.03, -4, lago(2.2, .9)), (.05, -4, sismo(2.2, .3)),
                    (.3, -5, src('casa1', 0, 2, .9, fo=.8)), (0, -5, src('sniper', 1.5, 1.6, .8, fi=.01, fo=.7))), 1.6, .2)


# ---------- X, Kaishin ----------

@som('barbanegra_kaishin_fecha', -16)
def _():
    # o punho fecha e a bolha do tremor nasce nele
    return sala(mix(.75, (0, -1, src(877805, 0, .5, .8)), (0, -4, src('aperta', 1.6, .6, .6, fi=.03, fo=.3)), (.05, -4, sismo(.65, 1, 1.1, .2)), (.1, -8, src(452645, 5.3, .5, .6, fi=.1, fo=.3))), .8, .15)


def bn_pulso(k):
    # um a cada .5 s enquanto segura: o coracao do tremor, mais forte e mais trincado em cada nivel
    c = [(0, 0, src(877805, 0, .55, [.9, .85, .75][k])), (0, -3 + k, boom(.45, 95 + 10 * k, 40, 11, 7 - k)), (0, -9 + 2.5 * k, sismo(.6, .5 + k, 1.1 + .1 * k, .05)),
         (.02, -5 + 1.5 * k, src(711657, .02, .5, .9 - .1 * k, lo=250, fo=.3))]
    for i in range(k * 3 + 1):
        c.append((.06 + .4 * R(), -9 + k - 4 * R(), src([624163, 621138, 262635][int(R() * 3)], .04 if R() < 2 else 0, .35, .6 + .4 * R(), fo=.2)))
    return sala(mix(.75, *c), .8, .16)


for _k in range(3):
    som(f'barbanegra_kaishin_pulso{_k + 1}', [-17, -15, -13][_k])(lambda k=_k: bn_pulso(k))


def bn_kaishin(k):
    # o soco no ar: estala, trinca e a onda corre [38, 52, 70] blocos
    d = [2.8, 3.8, 5.2][k]
    sp = [1.08, .95, .8][k]
    c = [(0, 0, src('final', 0, 1.2, .8 * sp, fo=.4)), (0, 1, trinca([1, 2, 0][k], sp, d * .7)), (0, 1, boom(1 + .6 * k, 170, [40, 34, 26][k], 9, 3.2 - .8 * k, 3)),
         (0, -1, src(['exp2', 'grande2', 'grande1'][k], 0, d, [.95, .85, .8][k], fo=d * .5)), (.02, -2, lago(d * .8, sp)), (.08, -2, src('racha', .05, d, sp, fo=d * .5)), (.15, -3, sismo(d * .8, .2, 1)),
         (.3, -4 - 1 * (k == 0), src(['casa1', 'predio2', 'predio2'][k], [0, 1.2, .2][k], d * .8, .9, fi=.1, fo=d * .4))]
    if k == 2:
        # no maximo o ar em volta dele inteiro racha
        c += [(.05 * i + .05, -5 - i * .5, trinca(i, .9 + .08 * i, 1.2)) for i in range(5)]
    return sala(mix(d, *c), [1.5, 1.9, 2.5][k], [.18, .21, .25][k])


for _k in range(3):
    som(f'barbanegra_kaishin_soco{_k + 1}', [-9.8, -9, -8.2][_k])(lambda k=_k: bn_kaishin(k))


@som('barbanegra_chao_pula', -15)
def _():
    # Shift+X: 0 a .6 s, o salto e a descida com o punho pra baixo
    return sala(mix(.62, (0, -1, src('passo', 0, .5, .8, fo=.2)), (0, -3, boom(.35, 130, 52, 14, 9)), (.05, -4, src('manto', 0, .5, .75, fo=.2)), (.1, -5, src(877805, 0, .45, .9)), (.38, -1, src('espadao', .4, .22, .7, hi=3500, fi=.05, fo=.03))), .6, .12)


@som('barbanegra_chao_soco', -8.5)
def _():
    # .6 s: a terra inteira recebe o soco; as replicas vem em .45, .95, 1.5 e 2.1 s
    return sala(mix(4, (0, 1, src('monstro', 0, 1.3, .6)), (0, 1, src('racha', 0, 4.6, .8, fo=2)), (0, 0, trinca(2, .75, 2.4)), (0, 1, boom(2.2, 140, 27, 7, 1.7, 3.4)), (0, 0, src('exp4', 0, 3.8, .85, fo=1.8)), (.05, -2, lago(3, .75)),
                    (.1, -4, src(157804, .1, 4, .8, fi=.05, fo=1.8))), 2, .22)


def bn_replica(k):
    sp = [.95, .82, 1.08][k]
    return sala(mix(1.7, (0, 1, boom(1.1, 95, 30, 8, 3.2, 3)), (0, 0, src('monstro', 0, 1.3, .7 * sp)), (.02, -2, sismo(1.6, .8 * k, sp)), (.04, -7, src([624163, 262635, 591152][k], .02, .7, .5 * sp)), *pedras(.9, 5, -9, .1, sp=.9)), 1.3, .18)


for _k in range(3):
    som(f'barbanegra_replica_{_k + 1}', -11.5)(lambda k=_k: bn_replica(k))


# ---------- C, Black Hole ----------

@som('barbanegra_buraco_toca', -15)
def _():
    return sala(mix(.42, (0, 0, src('passo', 0, .4, .75, fo=.1)), (0, -2, lodo(.4, 4, 1)), (.05, -4, fera(.36, 1, .1))), .6, .14)


@som('barbanegra_buraco_abre', -10.5)
def _():
    # .4 a 3.6 s: a poca abre ate 28 blocos em 1.8 s e as casas afundam nela, gemendo
    c = [(0, 0, boom(2, 90, 25, 5, 1.5, 3.2)), (0, 0, fera(3.2, .75, .05)), (0, -1, lodo(3.2, 0, .8, .1)), (0, -3, src(171945, 12.2, 1.7, .5, hi=900, fi=.2, fo=.8)), (.1, -3, src('penhasco', 1.5, 3.1, .8, fi=.6, fo=.5)),
         (.5, -3, src('predio2', 1.4, 2.7, .75, fi=.4, fo=.4)), (.4, -5, src(455757, 6.6, 1.9, .65, lo=60, fi=.2, fo=.6)), (1.6, -5, src(456814, .2, 1.4, .7, fi=.2, fo=.4)),
         (0, -4, ronco(3.2, [(0, 44), (3.2, 30)], [(0, 1), (1.8, .8), (3.2, .5)], 5))]
    for i in range(7):
        c.append((.5 + i * .37, -10 - 3 * R(), src('casa2', 0, 1, .6 + .2 * R(), hi=2500, fo=.4)))
    return sala(mix(3.22, *c), 1.8, .2)


def bn_afunda(k):
    return sala(mix(1.3, (0, 0, src([516643, 207142][k], [1.3, 5.6][k], .9, .7, lo=60, fo=.4)), (0, -2, src('veneno', .1, .9, .55, fo=.4)), (0, -3, boom(.5, 95, 42, 10, 7)), (.2, -5, src(577880, 6, 1, .9, fi=.1, fo=.5))), 1, .16)


for _k in range(2):
    som(f'barbanegra_afunda_{_k + 1}', -14)(lambda k=_k: bn_afunda(k))


@som('barbanegra_buraco_engole', -10)
def _():
    # 3.6 a 4.4 s: a poca corre de volta para o corpo dele e fecha num baque
    d = .82
    return sala(mix(2.6, (0, 0, vento(d, 14, 4, 11, [(0, .5), (.7, 1), (d, .1)], 1.0, prof=.5)), (0, 0, src(560953, 1.6, .9, .8, fi=.05, fo=.1)), (0, -1, lodo(d, 6, 1.4)), (0, -2, src(317444, 1.2, .8, .7, hi=2500, fi=.05, fo=.1)),
                    (0, -2, ronco(d, [(0, 34), (d, 80)], [(0, .5), (d, 1)], [(0, 5), (d, 18)])), (.8, 2, boom(1.4, 110, 30, 8, 2.6, 3.2)), (.8, 0, src('canhao2', 0, 1.8, .65, fo=.9)), (.85, -4, fera(1.6, .8, .02))), 1.7, .2)


# ---------- Shift+C, Kaikyo ----------

@som('barbanegra_kaikyo_agarra', -11.5)
def _():
    # os punhos juntam o tremor, em .6 s agarram o ar (ele racha) e ate 1.05 s forcam
    c = [(0, -5, src(877805, 0, .5, .8)), (.1, -5, sismo(.95, 1, 1.1, .3)), (.6, 0, trinca(1, 1, .45)), (.6, -1, boom(.45, 150, 50, 13, 7)), (.62, -2, src(238289, .5, .45, .55, fi=.03, fo=.05)), (.1, -8, src('aperta', 2.4, .9, .6, fi=.3, fo=.05))]
    for i in range(5):
        c.append((.66 + .07 * i, -6 - 3 * R(), src([624163, 621138, 262635][i % 3], .04, .3, .7 + .3 * R(), fo=.15)))
    return sala(mix(1.07, *c), .9, .15)


@som('barbanegra_kaikyo_vira', -8.8)
def _():
    # 1.05 s: ele puxa o ar pro lado e o chao de 46 blocos vira ate 2.1 s; de 1.7 em diante tudo escorrega
    return sala(mix(5, (0, 1, trinca(0, .75, 2)), (0, 1, boom(2.4, 140, 26, 7, 1.5, 3.4)), (0, 0, src('grande2', 0, 4.6, .75, fo=2)), (0, 0, src(844329, 5.2, 4, .75, fi=.05, fo=1.8)), (.02, -2, lago(2.6, .7)), (.1, -1, src('terra1', .2, 3.7, .75, fi=.1, fo=1.5)),
                    (.3, -4, src(455757, 6.6, 3, .55, lo=60, fi=.2, fo=1)), (.65, -1, src('penhasco', 1, 4.4, 1, fi=.4, fo=2)), (.7, -4, src('predio2', 1.2, 4, .95, fi=.3, fo=1.6)), *pedras(3, 16, -9, .7, 1.1, .8)), 2.1, .22)


@som('barbanegra_kaikyo_volta', -11.5)
def _():
    # 5.2 a 6.4 s: o chao volta para o lugar tremendo e assenta
    return sala(mix(3, (0, 0, src(844329, 4.6, 1.3, .85, fi=.2, fo=.2)), (0, -1, sismo(2.6, .4, .95, .2)), (.1, -5, src(400858, 3.8, 1.4, .8, fi=.2, fo=.4)), (1.2, 1, boom(1.3, 110, 30, 8, 2.8, 3)), (1.2, 0, src(522099, 0, 1.2, .65)), *pedras(1.3, 8, -9, 1.2, 1.2, .85)), 1.6, .2)


# ---------- B, Liberacao ----------

@som('barbanegra_liberacao_incha', -13)
def _():
    # 0 a .75 s: tudo que ele engoliu revira na barriga
    return sala(mix(.77, (0, 0, lodo(.75, 2, .9, .1)), (0, -1, fera(.75, .85, .2)), (0, -3, src(456806, 6.6, .75, .8, fi=.1, fo=.04)), (.05, -4, src('predio2', 3.3, .68, .7, hi=1800, fi=.2, fo=.04)), (0, -5, ronco(.75, [(0, 32), (.75, 58)], [(0, .2), (.75, 1)], 14))), .7, .13)


@som('barbanegra_liberacao_cospe', -9)
def _():
    # .75 a 2.4 s: sai tudo de uma vez, o rugido e a enxurrada de casa quebrada
    return sala(mix(3.8, (0, 0, src(145729, .65, 1.9, .65, fo=.9)), (0, 1, boom(1.6, 140, 32, 8, 2.2, 3.2)), (0, 0, src('canhao1', 0, 2.8, .7, fo=1.2)), (0, -1, src(703247, 0, 3.6, .85, fo=1.4)), (.05, -1, src(845932, .4, 3.4, 1, fi=.05, fo=1.5)), (0, -3, fera(2, .9, .02)),
                    *pedras(1.7, 26, -4, .03, 1.1, .95)), 1.6, .18)


def bn_bate(k):
    return sala(mix(1.1, (0, 0, src(['parede', 'casa1', 'casa2', 711657][k], 0, 1.1, [1.15, 1.1, .85, .95][k], fo=.5)), (0, -2, boom(.4, 160, 55, 15, 8)), (.05, -5, src([554148, 461697, 703248, 332059][k], .02, .9, 1, fo=.5))), .9, .15)


for _k in range(4):
    som(f'barbanegra_liberacao_bate_{_k + 1}', -14.5)(lambda k=_k: bn_bate(k))


# ---------- V, Terremoto das Trevas ----------

@som('barbanegra_terremoto_buraco', -11)
def _():
    # 0 a 2.2 s: o buraco negro abre la em cima e arranca chao e telhado; em 1.9 ele desce com o punho
    d = 2.2
    e = [(0, .2), (.9, .8), (1.9, 1), (d, .8)]
    return sala(mix(d + .02, (0, 0, boom(1.4, 90, 28, 6, 2.2, 3)), (0, -1, fera(d, .7, .1)), (.1, 0, vento(d - .1, 13, 1.5, 5, e, .85, prof=.5)), (.1, -1, lodo(d - .1, 0, .75, .3)), (.1, -2, src(568574, 0, 2.1, .55, fi=.3, fo=.05)),
                    (.2, -3, src('predio2', 1.2, 2, .8, fi=.6, fo=.05)), (0, -2, ronco(d, [(0, 30), (1.9, 46), (d, 66)], e, [(0, 3), (d, 11)])), (1.9, 0, src('espadao', .35, .3, .55, hi=3000, fi=.06, fo=.03)), *pedras(1.8, 14, -8, .3, .75, .8)), 1.3, .16)


@som('barbanegra_terremoto_trevas', -8.8)
def _():
    # 2.2 s: o soco das trevas. Surdo, pesado; em .35 s vem o da luz
    return sala(mix(.38, (0, 2, boom(.38, 120, 30, 9, 2, 3.4)), (0, 0, src('monstro', 0, .4, .55, fo=.05)), (0, 0, src('exp4', 0, .4, .7, fo=.05)), (0, -3, lodo(.38, 5, 1, .01)), (0, -2, fera(.38, .9, .01))), 1.2, .2)


@som('barbanegra_terremoto_luz', -9.5)
def _():
    # 2.55 a 3 s: a cupula de tremor cresce rachando, cada vez mais trinca
    c = [(0, 0, src('final', 0, .5, .9, fo=.05)), (0, 0, boom(.45, 180, 45, 13, 5)), (0, -2, lago(.46, 1.1)), (0, -4, sismo(.46, 1, 1.2))]
    for i in range(12):
        t = .4 * (i / 12) ** .75
        c.append((t, -5 + 3 * i / 12 - 3 * R(), src([624163, 621138, 262635, 591152][i % 4], .04, .3, .55 + .5 * i / 12, fo=.12)))
    return sala(mix(.47, *c), .8, .14)


@som('barbanegra_terremoto_estoura', -7.8)
def _():
    # 3 s: a cupula estoura em vidro e o chao vai junto. O golpe mais pesado dele
    return sala(mix(7, (0, 2, src('grande1', 0, 7, .7, fo=3.5)), (0, 1, trinca(0, .6, 3)), (0, 0, src(336425, 0, 2.6, .5)), (0, 1, boom(3.8, 130, 23, 5, .85, 3.7)), (0, 0, src('explosao', 1.18, 3.6, .6, fo=1.8)), (.03, -1, lago(4, .6)), (.08, 0, src('racha', .05, 5.4, .65, fo=2.4)),
                    (.3, -4, trinca(2, .7, 2.4)), (.5, -5, src(157804, 2.6, 3, .7, fi=.3, fo=1.4))), 3, .27)


@som('barbanegra_terremoto_onda', -10.5)
def _():
    # 3 a 7.4 s: a onda de terra rola 120 blocos levando as casas; cresce perto e vai embora
    d = 5
    e = [(0, .3), (.7, 1), (2.6, .85), (d, .15)]
    k = curve(d, e)
    def r(i, a, sp, **kw):
        x = src(i, a, d * sp + .1, sp, **kw)[:int(d * SR)]
        return x * k[:len(x)]
    return sala(mix(d + .6, (0, 1, r(222521, 1, .85)), (0, 0, r('penhasco', 1, 1.0)), (.2, -1, r('predio1', 5.4, 1.0, fo=1.5)), (.2, -2, r(845932, .3, 1.0, fo=1.5)), (0, -2, r('tremor', 3, .9)), *pedras(4, 26, -9, .3, 1.0, .8)), 2.4, .24)


# ====================================================================================================

def salva(nome):
    f, alvo, kw = SONS[nome]
    g._seco = nome in EMENDA
    g.rng = np.random.default_rng(sum(map(ord, nome)))    # o mesmo som toda vez, sozinho ou com os outros
    x = g.master(f(), alvo, **kw)
    quem, arq = nome.split('_', 1)
    pasta = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds', quem)
    os.makedirs(pasta, exist_ok=True)
    arq = os.path.join(pasta, arq + '.ogg')
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(SR), '-ac', '1', '-i', '-', '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact',
                    '-c:a', 'libvorbis', '-q:a', '4', arq], input=x.astype(np.float32).tobytes(), check=True)
    return f'{nome:32} {len(x) / SR:5.2f}s  {g.nivel(x):6.1f} LUFS(400ms)  alvo {alvo:5.1f}  pico {20 * np.log10(np.abs(x).max()):5.1f}  {os.path.getsize(arq) // 1024} KB'


if __name__ == '__main__':
    from multiprocessing import Pool
    nomes = sys.argv[1:] or list(SONS)
    with Pool() as p:
        for r in p.imap(salva, nomes):
            print(r, flush=True)
