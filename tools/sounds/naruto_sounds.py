#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons das SubAlmas de Naruto (sounds/naruto, sasuke, kakashi, shikamaru, ino e gaara), em camadas: gravacoes (Freesound CC0 e a
pasta de efeitos do Stark) + graves sintetizados. As ferramentas sao as de gilgamesh_sounds.py e jinwoo_sounds.py.

Uso: python3 tools/sounds/naruto_sounds.py [naruto | naruto/ras_solta | ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em naruto_fontes.md.

Cada um tem a sua voz, para dar para saber quem atacou de olho fechado:
  Naruto     vento que gira: turbina, serra no ar, fumaca; o Modo Sabio e tambor, folha e sapo.
  Sasuke     mil passaros: pardais de verdade no meio do raio; o Katon e fogo com peito, o Kirin e trovao.
  Kakashi    raio mais grosso e cachorro; o Kamui e um ralo que engole o som.
  Shikamaru  sombra e papel: corda que estica, papel, pavio, o grave que nao tem nota.
  Ino        vidro, sino de vento e folha; a mente dos outros e corda de marionete.
  Gaara      areia de verdade, do punhado ao deserto; nada brilha.
Nada de chiado sintetico que sobe e nada de fala. Os tempos sao os do codigo (ticks / 20). Todo som some aos poucos, menos os de EMENDA,
seguidos na hora por outro. As cargas e os lacos sao tocados com MoveSound.held: acabam antes, sumindo, quando o golpe acaba.
"""
import os
import subprocess
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from dragonball_sounds import firme, sobe
from gilgamesh_sounds import boom, coro, mix, ronco, sala, sino, src
from jinwoo_sounds import R, grave, leva, pedras, reforca
from luffy_sounds import dobra

SONS = {}
EMENDA = {'naruto/ras_molda', 'naruto/rs_carga', 'sasuke/kat_carga', 'sasuke/sen_junta', 'kakashi/kam_suga', 'gaara/tai_onda'}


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


# ==================================================================================================== NARUTO

@serie('naruto/fumaca', -14.5, 4)
def _(k):
    # o clone aparece ou estoura: um puf seco e a fumaca abrindo
    i, a, v = [(729536, 0, 1.1), (332602, .02, .95), (643876, .4, 1.05), (208111, .18, 1)][k]
    return sala(mix(.9, (0, 1, src(i, a, 1.4, v, fo=.6)), (0, -3, src([532234, 817695][k % 2], .1, .7, .95 + .08 * k, fo=.35)), (0, -2, boom(.35, 130, 55, 16, 8, 2.4))), .8, .16)


def gira(d, e, v=1.0, agudo=0):
    """O chakra girando: turbina, o assobio dela, vento e agua, sem nota de sintetizador."""
    return mix(d, (0, 1, leva(434098, 2.5, d, 1.5 * v, e)), (0, -3 + agudo, leva(434101, 5, d, 1.25 * v, e)), (0, -1, leva(361487, 10, d, 1.25 * v, e, lo=300)), (0, -4, leva(675708, 2, d, 1.3 * v, e)),
               (0, -4, leva(577880, 2, d, 1.7 * v, e)))


@som('naruto/ras_molda', -14)
def _():
    # a outra mao gira o chakra: raspa, raspa, e a bola pega velocidade ate os 2 s
    d = 2.5
    e = sobe(d, .06)
    raspa = [(.3 + .1 * i, -9 + .25 * i, src('golpe1' if i % 2 else 'golpe2', .08, .22, 1.5 + .03 * i, fo=.12)) for i in range(16)]
    return sala(mix(d, (0, 0, gira(d, e, 1)), (.3, -4, leva(94165, .05, 1.4, 1.2, [(0, 0), (.5, 1), (1.4, 0)])), (0, -1, ronco(d, [(0, 60), (d, 95)], e, [(0, 6), (d, 19)])), *raspa), 1.1, .16)


@som('naruto/ras_corre', -13.5)
def _():
    # corre com a bola pronta: 0,7 s, e mais um resto para quem demora a achar alguem
    d = 1.5
    e = [(0, .5), (.1, 1), (.9, .9), (d, 0)]
    return sala(mix(d, (0, 1, gira(d, e, 1.12, 2)), (0, 0, src('soco_ar2', 0, .7, .8)), (0, 0, ronco(d, 92, e, 19))), .9, .15)


@som('naruto/ras_bate', -10.5)
def _():
    m = mix(1.0, (0, 1, src('soco3', 0, .9, .85)), (0, 1, src('bate6', 0, .9, .9)), (0, 2, grave(.8, 50, 3, 3.3, .06)), (.01, -2, src(785927, .05, 1, 1.5, fo=.7)))
    return sala(reforca(m, 1.6, bate=[0]), .8, .14)


@som('naruto/ras_moi', -11.5)
def _():
    # a bola moi no peito por meio segundo: o vento serra
    d = 1.0
    e = [(0, .6), (.08, 1), (.5, 1), (d, 0)]
    bate = [(.1 * i, -3, src(['soco_l1', 'soco_l2'][i % 2], 0, .3, 1 + .06 * i, fo=.15)) for i in range(5)]
    return sala(mix(d, (0, 2, gira(d, e, 1.3, 3)), (0, -2, leva(830780, 3, d, 1.3, e)), (0, -5, leva(866995, .2, d, .8, e)), (0, 1, ronco(d, 66, e, 24)), *bate), .8, .13)


@som('naruto/ras_solta', -9.2)
def _():
    # solta tudo e o corpo sai girando, com a espiral atras dele
    d = 2.6
    m = mix(d, (0, 2, src('exp2', 0, 3, .95, fo=1.6)), (0, 1, src(785927, 0, 2.4, 1, fo=1.6)), (0, 4, grave(1.7, 42, 3.1, 3.5, .06)), (.03, 1, dobra(434098, 3, 1.8, [(0, 2), (1.8, .8)], [(0, .2), (.1, 1), (1.8, 0)])),
            (.03, 0, leva(361487, 15, 1.9, 1.2, [(0, .2), (.12, 1), (1.9, 0)])), (.1, -3, leva(675708, 4, 1.7, 1.3, [(0, 0), (.2, 1), (1.7, 0)])))
    return sala(reforca(m, 2.6, bate=[0]), 1.5, .18)


@som('naruto/selo', -17)
def _():
    # os dedos cruzam: pano, estalo de mao e um grave curto; o jutsu so sai no tick 18
    d = 1.2
    return sala(mix(d, (0, -2, src('manto', 0, .5, 1.1)), (.28, 1, src(561092, 0, .5, 1.15, fo=.3)), (.3, 0, boom(.6, 95, 42, 9, 4, 2.6)), (.3, -3, leva(361487, 3, .9, .8, [(0, 0), (.6, 1), (.9, 0)]))), .9, .2)


@som('naruto/clones', -11.5)
def _():
    # um, dois, tres: tres pufs a cada dois ticks, com um tambor embaixo
    m = mix(1.7, (0, 1, src(332602, .02, 1.4, .8, fo=.8)), (.1, 0, src(729536, 0, 1.6, .95, fo=.9)), (.2, 0, src(643876, .4, .8, .9, fo=.5)), (0, 1, src(486141, 0, 1.6, .85, fo=1)), (0, 2, grave(1, 48, 3, 3, .07)),
            (.05, -4, src(616623, 2, 1.6, 1.2, fo=1)))
    return sala(reforca(m, 1.4, bate=[0]), 1.2, .18)


@som('naruto/troca_soco', -10.2)
def _():
    m = mix(1.2, (0, 1, src('soco_m', 0, 1, .85)), (0, 1, src('bate4', 0, 1, .9)), (0, 2, grave(1, 47, 3, 3.3, .06)), (.02, -2, src('soco_ar1', 0, .5, .9)))
    return sala(reforca(m, 1.8, bate=[0]), 1, .16)


for _i, (_a, _b, _v) in enumerate([('chute_l', 'bate2', 1), ('chute_m', 'bate7', 1), ('chute_m', 'bate5', 1.1), ('chute', 'bate6', 1.0)]):
    # U, ZU, MA, KI: quatro chutes subindo, cada um mais forte que o outro
    @som(f'naruto/uzumaki_{_i + 1}', -12.5 + .7 * _i)
    def _(a=_a, b=_b, v=_v, i=_i):
        m = mix(.8, (0, 1, src(a, 0, .9, v)), (0, 0, src(b, 0, .8, v)), (0, 0, boom(.4, 170 + 14 * i, 60, 17, 8, 2.8)), (0, -5, src('chute3', 0, .4, 1.1)))
        return sala(reforca(m, 1 + .3 * i, bate=[0]), .8, .15)


@som('naruto/rendan_pula', -16.5)
def _():
    # pula por cima e vira no ar: pano e vento, o calcanhar desce no fim
    d = 1.1
    return sala(mix(d, (0, 0, src('manto', 0, .7, 1)), (.02, 0, src('soco_ar2', 0, .7, .75)), (.42, 1, src('chute3', 0, .5, .72)), (.1, -3, leva(361487, 13, .95, 1.1, [(0, 0), (.5, 1), (.95, 0)]))), .8, .16)


@som('naruto/rendan_cai', -9)
def _():
    m = mix(2.6, (0, 2, src('chutao', 0, 1.2, .75)), (0, 1, src(522099, 0, 2, .85, fo=1.2)), (0, 4, grave(1.9, 38, 3.2, 3.6, .06)), (.02, 0, src('exp1', 0, 2.6, .9, fo=1.6)), (.04, -2, src(703248, 0, 2.2, .9, fo=1.4)), *pedras(1.7, 9, -11, .2))
    return sala(reforca(m, 2.8, bate=[0]), 1.6, .19)


@som('naruto/sabio_medita', -17)
def _():
    # sentado 3 s: folha, vento, o coracao da mata num tambor devagar, dois sapos longe
    d = 3.5
    e = [(0, 0), (.5, .4), (2.7, 1), (d, 0)]
    return sala(mix(d, (0, 0, leva(437356, .5, d, .9, e)), (0, 0, leva(361487, 2, d, .65, e, hi=2400)), (0, -1, coro(d, (98, 146.8, 196), e)), (.5, 0, src(486140, 0, 1.6, .7, fo=1)), (1.5, 1, src(486140, 0, 1.6, .7, fo=1)),
                    (2.4, 2, src(486140, 0, 1.6, .72, fo=.7)), (1.0, -9, src(716959, 0, 1.3, .8)), (2.1, -8, src(377109, 0, 1.2, .75, fo=.4)), (0, 0, ronco(d, [(0, 40), (d, 52)], e, 3))), 2, .28)


@som('naruto/sabio_olho', -15)
def _():
    return sala(mix(1.1, (0, 1, src(398496, 0, 2, .7, fo=.7)), (0, 0, src(486141, 0, 1.2, 1.1, fo=.7)), (0, -4, src(716959, .1, .7, .65, fo=.3))), 1.2, .22)


@som('naruto/sabio_abre', -9.8)
def _():
    # a natureza entra: dois tambores juntos, o vento abre em roda e o sapo velho responde
    m = mix(3, (0, 2, src(486141, 0, 1.9, .6, fo=1.2)), (0, 1, src(573282, 0, 3, .7, fo=2)), (0, 4, grave(2.2, 40, 3, 3.4, .06)), (.02, 1, leva(361487, 15, 2.2, .85, [(0, .2), (.15, 1), (2.2, 0)])), (.05, 0, src(443065, 1, 2.4, .9, fo=1.4)),
            (.25, -2, src(377109, 0, 2.1, .6, fo=1)), (.02, -4, coro(2.4, (98, 146.8, 196, 246.9), [(0, .3), (.3, 1), (2.4, 0)])))
    return sala(reforca(m, 2.4, bate=[0]), 1.9, .22)


@som('naruto/sabio_quebra', -15)
def _():
    return sala(mix(1.2, (0, 0, dobra(361487, 6, 1.0, [(0, 1.1), (1, .4)], [(0, 1), (1, 0)])), (0, 0, src(489940, 0, .6, .8)), (0, 0, boom(.6, 90, 36, 9, 4, 2.6))), 1, .2)


@som('naruto/rs_carga', -12.5)
def _():
    # quatro laminas de vento em volta da bola: a serra fina entra depois e canta ate os 3 s
    d = 3.5
    e = sobe(d, .05)
    f = [(0, 0), (.9, .05), (2.6, 1), (d, .8)]
    return sala(mix(d, (0, 0, gira(d, e, 1.05)), (0, -3, leva(390712, .5, d, .7, f, lo=500)), (0, -2, leva(866995, .1, d, .55, f)), (0, -6, leva(716907, .5, d, 1.5, f)), (0, 1, ronco(d, [(0, 44), (d, 74)], e, [(0, 5), (d, 26)])),
                    (0, -5, leva(675708, 2, d, 1.4, f))), 1.6, .2)


@som('naruto/rs_lanca', -10.5)
def _():
    m = mix(1.8, (0, 1, src('joga2', 0, 1.8, .85, fo=1)), (0, 1, src('swing', 0, 1, .7)), (0, 2, grave(1.2, 46, 2.6, 3.2, .07)), (0, 0, dobra(390712, 1, 1.4, [(0, 1.1), (1.4, .6)], [(0, 1), (1.4, 0)], lo=500)), (0, -3, src(846415, 0, 1.4, .8, fo=.8)))
    return sala(reforca(m, 1.6, bate=[0]), 1.4, .2)


@som('naruto/rs_estoura', -8)
def _():
    # abre: um estalo seco, o ar some, e a cratera
    m = mix(4.4, (0, 2, src(814053, 0, 4, .85, fo=2.4)), (0, 2, src('grande1', 0, 4.5, 1, fo=2.6)), (0, 6, grave(3.4, 34, 3.4, 3.8, .05)), (0, -1, src(846415, 0, 1.6, .6, fo=1)), (.02, 1, src(785927, 0, 3, .8, fo=2)),
            (.2, 0, src(845932, 1, 3.6, .9, fo=2.4)), *pedras(3.2, 18, -10, .3))
    return sala(reforca(m, 3.6, bate=[0]), 2.2, .22)


@som('naruto/rs_agulhas', -11.5)
def _():
    # a esfera de agulhas de vento: 2,9 s de milhares de cortes, e fecha com um baque (tick 58)
    d = 3.7
    e = [(0, .3), (.35, 1), (2.8, 1), (3.1, .4), (d, 0)]
    corta = [(.12 + .085 * i + .03 * R(), -9 + 5 * R(), src(['katana', 'corta', 'espada5', 'golpe1'][i % 4], .05, .3, 1.5 + .7 * R(), fo=.14)) for i in range(32)]
    return sala(mix(d, (0, 1, leva(675708, 1, d, 1.25, e)), (0, 0, leva(390712, .3, d, .85, e, lo=700)), (0, 0, leva(361487, 5, d, 1.5, e)), (0, -3, leva(866995, 0, d, .7, e)), (0, 1, ronco(d, 54, e, 23)), (2.88, 3, grave(.8, 44, 3, 3.4, .06)), *corta), 1.6, .19)


@som('naruto/fuuma_lanca', -13)
def _():
    m = mix(1.1, (0, 1, src('joga1', 0, 1, .85)), (0, 0, src('swing', 0, .9, .85)), (0, -1, src('embainha', 0, .8, .8, fo=.4)), (0, -1, boom(.4, 120, 50, 13, 7, 2.6)))
    return sala(m, .9, .16)


@som('naruto/fuuma_voo', -15.5)
def _():
    # quatro laminas grandes girando: um corte de ar por volta, ate 1,7 s
    d = 2.1
    e = firme(d, .08, .5)
    corta = [(.115 * i, -1 - .1 * i, src(['swing', 'golpe3'][i % 2], .05, .24, 1.05 + .05 * (i % 3), fi=.03, fo=.12)) for i in range(17)]
    return sala(mix(d, (0, -5, leva(361487, 9, d, 1.3, e)), (0, -8, leva(485743, .9, d, .9, e)), *corta), .9, .15)


@som('naruto/fuuma_corta', -10.8)
def _():
    m = mix(1.2, (0, 2, src('espadao', 0, 1.2, .95, fo=.6)), (0, 1, src(504615, .05, .8, .95)), (0, 1, grave(.8, 52, 3, 3.2, .06)), (.01, -3, src(530486, 0, .9, 1.2, fo=.5)))
    return sala(reforca(m, 1.4, bate=[0]), .9, .16)


@som('naruto/embosca', -13)
def _():
    # sai da fumaca com o Rasengan ja nascendo: 0,3 s
    d = 1.0
    e = [(0, 0), (.26, 1), (.45, .8), (d, 0)]
    return sala(mix(d, (0, 1, src(729536, 0, 1.4, 1, fo=.6)), (0, 1, gira(d, e, 1.2, 2)), (0, 0, boom(.4, 130, 52, 14, 7, 2.6))), .8, .15)


# ==================================================================================================== SASUKE

def passaros(d, e, v=1.0):
    """Mil passaros: pardais de verdade, dois bandos em alturas diferentes, por dentro do raio."""
    return mix(d, (0, 0, leva(200332, 2, d, 1.35 * v, e, lo=1500)), (0, -1, leva(670176, .3, d, 1.6 * v, e, lo=1500)), (0, -3, leva(628951, .2, d, 1.9 * v, e, lo=1800)))


def raio(d, e, v=1.0):
    return mix(d, (0, 0, leva(531421, 0, min(d, 4.6 / v), v, [(p * min(1, 4.6 / v / d), q) for p, q in e])), (0, 0, leva(871766, .5, d, 1.1 * v, e)), (0, -2, leva(675760, 2, d, 1.05 * v, e)), (0, -3, leva(396240, .1, min(d, 4 / v), v, [(p * min(1, 4 / v / d), q) for p, q in e])))


@som('sasuke/kat_carga', -16.5)
def _():
    # o selo estala e o peito enche: 0,6 s ate soprar
    d = .85
    return sala(mix(d, (0, 0, src(561092, 0, .4, 1.25, fo=.2)), (.08, 1, leva(394732, .35, .75, .85, [(0, .1), (.5, 1), (.75, .2)])), (.1, 0, leva(386560, 2, .7, 1, [(0, 0), (.5, 1), (.7, .4)])), (.1, 1, ronco(.75, [(0, 45), (.75, 70)], [(0, 0), (.5, 1), (.75, .3)], 8))), .9, .18)


@som('sasuke/kat_sopra', -10.8)
def _():
    # sopra e a bola incha na boca
    d = 1.6
    e = [(0, .5), (.12, 1), (.7, .8), (d, 0)]
    m = mix(d, (0, 2, src(260554, 0, 1.6, .75, fo=1)), (0, 1, leva(490166, .4, d, .85, e)), (0, 1, leva(323496, .3, d, 1.1, e)), (0, 2, grave(1.2, 44, 2.6, 3.2, .09)), (0, 0, src(273718, 0, 1.6, .9, fo=1)))
    return sala(reforca(m, 1.8, bate=[0]), 1.2, .17)


@som('sasuke/kat_voo', -12.5)
def _():
    # a bola de fogo rolando: ate 2,2 s (some quando bate)
    d = 2.8
    e = firme(d, .1, .7)
    return sala(mix(d, (0, 1, leva(563138, .3, d, .75, e)), (0, 0, leva(386560, 6, d, .8, e)), (0, 0, leva(323496, 1, d, .7, e)), (0, 1, ronco(d, 50, e, 10))), 1.2, .17)


@som('sasuke/kat_estoura', -8.6)
def _():
    m = mix(3.6, (0, 2, src(739487, 0, 3, .75, fo=2)), (0, 1, src('exp4', 0, 3.4, .85, fo=2.2)), (0, 6, grave(2.8, 36, 3.2, 3.6, .05)), (0, 0, src(273718, 0, 3, .65, fo=2)), (.1, 0, leva(679405, .5, 3.3, .85, [(0, .4), (.3, 1), (3.3, 0)])),
            (.05, -2, leva(323496, 1, 2.8, .7, [(0, 1), (2.8, 0)])), *pedras(2.4, 8, -13, .3))
    return sala(reforca(m, 3, bate=[0]), 1.9, .2)


@som('sasuke/chi_carga', -13.5)
def _():
    # acende na palma e a mao vira um bando de passaros: enche ate os 2,5 s
    d = 3.2
    e = [(0, .15), (.3, .55), (2.5, 1), (d - .3, .9), (d, 0)]
    return sala(mix(d, (0, 1, src('raio1', .05, .8, 1.1)), (0, 2, passaros(d, e)), (0, 0, raio(d, e)), (0, -1, ronco(d, [(0, 58), (d, 88)], e, 27))), 1, .15)


@som('sasuke/chi_corre', -11.5)
def _():
    # dispara com a mao riscando o chao: pedra, faisca e o bando atras (ate 0,7 s)
    d = 1.5
    e = [(0, 1), (.7, .85), (d, 0)]
    return sala(mix(d, (0, 2, src('raio2', 0, 1, 1)), (0, 2, passaros(d, e, 1.1)), (0, 1, raio(d, e, 1.15)), (0, 0, leva(844329, .4, d, 1.4, e)), (0, 0, src('soco_ar1', 0, .7, .75)), (0, 0, grave(.8, 54, 2.6, 3, .07))), 1, .15)


@som('sasuke/chi_fura', -8.8)
def _():
    # a mao atravessa: carne, trovao seco, e os passaros calam aos poucos
    d = 2.1
    m = mix(d, (0, 2, src(721072, 0, 2, .95, fo=1.3)), (0, 1, src(504615, 0, .9, .8)), (0, 1, src('raio4', 0, 1.6, .85, fo=1)), (0, 4, grave(1.6, 40, 3.2, 3.6, .05)), (0, 0, src('soco3', 0, .9, .8)), (.04, -1, passaros(1.5, [(0, 1), (.3, .6), (1.5, 0)], .9)),
            (.04, -2, raio(1.6, [(0, 1), (1.6, 0)])))
    return sala(reforca(m, 2.6, bate=[0]), 1.4, .17)


@som('sasuke/sha_abre', -14)
def _():
    # pedido do Stark: e o mesmo Sharingan do Madara (sounds/sharingan.ogg, dele), sem o silencio das pontas e em mono, para sair do corpo de
    # quem abriu os olhos. A Copia do Kakashi (kakashi_cop_abre) toca este mesmo arquivo.
    f = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/sharingan.ogg')
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', f, '-ac', '1', '-ar', str(g.SR), '-f', 'f32le', '-'], capture_output=True, check=True).stdout
    return g.fade(np.frombuffer(raw, np.float32).astype(np.float64)[int(.18 * g.SR):int(2.65 * g.SR)], .005, .5)


@serie('sasuke/sha_desvia', -15, 3)
def _(k):
    # o golpe passa e ele ja nao esta la
    v = [1, 1.1, .92][k]
    return sala(mix(.7, (0, 1, src(['golpe1', 'golpe3', 'golpe2'][k], .05, .5, .95 * v)), (0, 0, src('manto', 0, .5, 1.3 * v, fo=.25)), (.03, -2, src('warp', .1, .9, 1.2 * v, fo=.4)), (0, -3, boom(.3, 120, 60, 15, 9, 2.4))), .7, .16)


@som('sasuke/sha_some', -14.5)
def _():
    return sala(mix(.9, (0, 1, src('warp', .08, 1.1, 1.05, fo=.5)), (.02, 0, src('dash', 0, .8, 1, fo=.4)), (.18, -2, src('manto', 0, .5, 1.1, fo=.3))), .9, .18)


@som('sasuke/sha_chute', -9.8)
def _():
    m = mix(1.3, (0, 2, src('chutao', 0, 1.1, .88)), (0, 1, src('bate3', 0, 1, .95)), (0, 3, grave(1.1, 47, 3, 3.4, .06)), (0, -2, src('soco_ar2', 0, .5, 1)))
    return sala(reforca(m, 1.9, bate=[0]), 1, .16)


@som('sasuke/sen_junta', -16)
def _():
    d = .8
    e = [(0, .1), (.5, 1), (d, .3)]
    return sala(mix(d, (0, 1, passaros(d, e, 1.15)), (0, 0, raio(d, e, 1.2)), (0, -5, leva(846415, .1, d, 1.2, e))), .7, .14)


@som('sasuke/sen_lanca', -11.2)
def _():
    # nove agulhas em leque: quase juntas, cada uma com a sua altura
    ag = [(.012 * i, -3 - .3 * abs(i - 4), src(['choque1', 'embainha', 'katana'][i % 3], .02, .5, 1.5 + .09 * i, fo=.3)) for i in range(9)]
    m = mix(1.3, (0, 1, src('raio1', .05, 1.2, 1.2, fo=.7)), (0, 0, src(881275, 0, 1.2, 1.3, fo=.7)), (0, 1, grave(.7, 56, 2.6, 3, .06)), (.03, -2, passaros(.9, [(0, 1), (.9, 0)], 1.2)), *ag)
    return sala(reforca(m, 1.2, bate=[0]), 1, .17)


@som('sasuke/kir_chama', -13.5)
def _():
    # a mao sobe e o ceu responde: um trovao longe
    m = mix(3.4, (0, 1, src('raio2', 0, 1.2, .8, fo=.8)), (.1, 1, src(534023, 0, 4, .75, fo=2.6)), (0, 2, grave(2, 36, 2, 3, .15)), (0, -4, leva(361487, 1, 3.2, .7, [(0, 0), (1, 1), (3.2, 0)])))
    return sala(m, 2.4, .28)


@som('sasuke/kir_nuvem', -14)
def _():
    # a tempestade junta em cima do alvo por 4 s: vento, trovao rolando, estalos cada vez mais perto
    d = 4.9
    e = [(0, 0), (1, .5), (3.9, 1), (d, 0)]
    est = [(1.0, -8, src('raio1', .05, 1, .8, fo=.6)), (1.9, -6, src(805189, 0, 1.4, .9, fo=.8)), (2.6, -5, src('raio4', 0, 1.2, .9, fo=.8)), (3.2, -3, src(881275, 0, 1.5, .85, fo=.9)), (3.6, -2, src('raio2', 0, 1, .85, fo=.7))]
    return sala(mix(d, (0, 0, leva(675708, 1, d, .75, e)), (0, 2, leva(534023, 1.5, d, .6, e)), (0, 1, leva(536903, 3, d, .75, e)), (0, 2, ronco(d, [(0, 30), (d, 46)], e, [(0, 3), (d, 15)])), *est), 2.2, .26)


@som('sasuke/kir_desce', -11)
def _():
    # o dragao de raio desce em 0,3 s: um rugido por dentro do estalo
    d = 1.0
    e = [(0, .2), (.28, 1), (.5, .6), (d, 0)]
    return sala(mix(d, (0, 1, leva('grito_dragao', .2, d, 1, e)), (0, 1, raio(d, e, 1.2)), (0, 1, passaros(d, e, .8)), (0, 0, leva(410343, .2, d, .9, e)), (0, 1, ronco(d, [(0, 70), (.3, 40), (d, 36)], e, 18))), 1.3, .2)


@som('sasuke/kir_cai', -7.8)
def _():
    m = mix(6, (0, 3, src(574412, 1.6, 6, .8, fo=4)), (0, 2, src(840628, .3, 5.5, .8, fo=4)), (0, 6, grave(4.6, 31, 3.5, 3.9, .05)), (0, 1, src('grande2', 0, 5, .75, fo=3.4)), (.05, 0, src(721072, 0, 3, .8, fo=2)), (.25, 0, src(845932, .5, 4.6, .85, fo=3.2)),
            (.1, -1, raio(3, [(0, 1), (.8, .7), (3, 0)], .85)), *pedras(4, 20, -9, .4))
    return sala(reforca(m, 4.4, bate=[0]), 2.8, .24)


# ==================================================================================================== KAKASHI

@som('kakashi/rai_carga', -13)
def _():
    # o Raikiri cresce em degraus: tres estalos, cada um maior, 0,75 s; e fica ate ele correr
    d = 1.7
    e = [(0, .2), (.2, .5), (.21, .7), (.45, .75), (.46, 1), (1.2, .9), (d, 0)]
    return sala(mix(d, (0, 0, src(805189, 0, 1, .95, fo=.6)), (.22, 1, src('raio1', .05, .9, .85, fo=.6)), (.47, 2, src('raio4', 0, 1.1, .85, fo=.7)), (0, 2, raio(d, e, .85)), (0, -3, passaros(d, e, .8)), (0, 1, ronco(d, [(0, 44), (d, 60)], e, 21))), 1, .16)


@som('kakashi/rai_corre', -11.5)
def _():
    d = 1.5
    e = [(0, 1), (.7, .85), (d, 0)]
    return sala(mix(d, (0, 2, src('raio2', 0, 1.1, .82)), (0, 2, raio(d, e, .9)), (0, -4, passaros(d, e, .85)), (0, 1, leva(844329, 1.2, d, 1.2, e)), (0, 0, src('soco_ar2', 0, .8, .8)), (0, 2, grave(.9, 48, 2.6, 3.2, .07))), 1, .16)


@som('kakashi/rai_fura', -8.6)
def _():
    d = 2.4
    m = mix(d, (0, 2, src(840628, .3, 2.6, 1, fo=1.6)), (0, 1, src(504615, .02, .9, .72)), (0, 1, src('raio4', 0, 1.8, .7, fo=1.1)), (0, 4, grave(1.9, 38, 3.2, 3.7, .05)), (0, 1, src('socao', 0, 1, .8)), (.05, -1, raio(1.8, [(0, 1), (1.8, 0)], .8)))
    return sala(reforca(m, 2.8, bate=[0]), 1.5, .18)


@som('kakashi/cao_nasce', -10.5)
def _():
    # a mao bate no chao e o raio levanta como um cao
    m = mix(1.8, (0, 1, src('racha', 0, 1.6, 1.1, fo=1)), (0, 2, src('raio2', 0, 1.2, .85, fo=.8)), (0, 2, grave(1.2, 45, 3, 3.3, .06)), (.12, 2, src(625501, .42, 1.1, .72, fo=.6)), (.1, -1, raio(1.5, [(0, .2), (.2, 1), (1.5, 0)], .9)))
    return sala(reforca(m, 1.6, bate=[0]), 1.2, .17)


@som('kakashi/cao_corre', -13)
def _():
    # corre pelo chao rosnando: ate 2,5 s
    d = 3
    e = firme(d, .1, .7)
    pata = [(.17 * i, -4, src(['terra1', 'passo'][i % 2], 0, .25, 1.3 + .1 * (i % 3), fo=.15)) for i in range(16)]
    return sala(mix(d, (0, 1, raio(d, e, .95)), (0, 1, leva(461518, 1, d, .85, e)), (0, -2, leva(844329, .5, d, 1.5, e)), (0, 0, ronco(d, 52, e, 22)), *pata), 1, .15)


@som('kakashi/cao_morde', -9.8)
def _():
    m = mix(1.9, (0, 2, src(270590, 1.05, .7, .7, fo=.4)), (0, 1, src('aperta', 0, .6, .8, fo=.3)), (0, 2, src('raio4', 0, 1.6, .9, fo=1)), (0, 2, grave(1.2, 46, 3, 3.3, .06)), (0, 0, src(554597, 0, .8, .9, fo=.4)), (.05, 0, raio(1.7, [(0, 1), (1.7, 0)])))
    return sala(reforca(m, 1.6, bate=[0]), 1.1, .16)


@som('kakashi/paralisa', -15)
def _():
    d = 1.6
    e = [(0, 1), (.5, .6), (d, 0)]
    return sala(mix(d, (0, 1, raio(d, e, 1.1)), (0, 0, src(393821, .4, 1.4, 1, fo=.8)), (0, -1, ronco(d, 60, e, 28))), .8, .14)


@som('kakashi/kam_abre', -14.5)
def _():
    # ergue a bandana e o olho gira: 0,4 s
    return sala(mix(1.3, (0, -2, src('manto', 0, .4, 1.2, fo=.2)), (.1, 1, src(94165, .05, .8, 1.1, fo=.4)), (.38, 2, boom(.8, 85, 34, 7, 3.4, 2.8)), (.36, 0, src('inversao', 0, 1.2, .8, fo=.6)), (.1, -2, leva(568574, 1, 1.2, .9, [(0, 0), (.3, 1), (1.2, 0)]))), 1.4, .24)


def ralo(d, e, v=1.0):
    """O espaco entortando: ralo, portal e madeira que geme, girando cada vez mais apertado."""
    return mix(d, (0, 1, dobra(567241, .3, d, [(0, .7 * v), (d, 1.15 * v)], e)), (0, 0, leva(657653, .4, d, .8 * v, e)), (0, 0, dobra(184304, .5, d, [(0, .55 * v), (d, 1 * v)], e)), (0, -3, leva(378249, 1, d, .7 * v, e)), (0, 1, ronco(d, [(0, 34), (d, 62)], e, [(0, 4), (d, 14)])))


@som('kakashi/kam_suga', -12)
def _():
    # a espiral puxa todo mundo por 1,5 s
    d = 1.95
    e = [(0, .15), (.2, .6), (1.5, 1), (d, .1)]
    return sala(ralo(d, e), 1.2, .2)


@som('kakashi/kam_fecha', -11)
def _():
    # fecha e some tudo: o som e engolido
    m = mix(1.5, (0, 1, src('tp2', 0, 1, .7, fo=.6)), (0, 2, boom(1.2, 150, 28, 6, 3, 3)), (0, 0, src(882264, 0, .4, .5, fo=.2)), (0, -1, src('inversao', .2, 1, .65, fo=.6)))
    return sala(reforca(m, 1.4, bate=[0]), 1.6, .24)


@som('kakashi/kam_cospe', -11.5)
def _():
    m = mix(1.4, (0, 1, dobra(567241, 1, .9, [(0, 1.6), (.9, .7)], [(0, .4), (.08, 1), (.9, 0)])), (0, 1, src('bate6', 0, .9, .85)), (.03, 0, src('cai', 0, 1.2, .95, fo=.5)), (0, 2, grave(.9, 48, 2.8, 3.2, .06)))
    return sala(reforca(m, 1.3, bate=[0]), 1.2, .2)


@som('kakashi/cop_nega', -17)
def _():
    return sala(mix(.8, (0, 0, src(94165, .05, .6, .9, fo=.3)), (.12, 1, boom(.5, 75, 40, 10, 5, 2.6)), (.12, -2, src(717371, 0, .4, .8, fo=.2))), .8, .2)


@som('kakashi/nin_morde', -17.5)
def _():
    return sala(mix(.7, (0, 0, src('manto', 0, .4, 1.1, fo=.2)), (.3, 1, src('aperta', 0, .3, 1.3, fo=.15)), (.32, -4, src(445118, 0, .4, 1.4, fo=.2))), .6, .16)


@som('kakashi/nin_selo', -12)
def _():
    # a palma no chao e a tinta do selo corre
    m = mix(1.8, (0, 1, src('slaps', 0, .5, .8, fo=.3)), (0, 1, src('terra2', 0, 1, .9, fo=.6)), (0, 2, grave(1.1, 46, 2.8, 3.1, .07)), (.05, 0, src(522185, .4, 1.6, 1.3, fo=1)), (.05, -2, dobra(445968, .2, 1.3, [(0, .6), (1.3, 1)], [(0, 1), (1.3, 0)])))
    return sala(reforca(m, 1.2, bate=[0]), 1.2, .18)


@som('kakashi/nin_pega', -9.8)
def _():
    # oito caes saem do chao de uma vez
    cao = [(.02, 1, src(844877, 0, 2, .95, fo=1)), (.06, 1, src(625501, .42, 1.2, .8, fo=.6)), (.14, 0, src(446593, .35, 1.3, .9, fo=.6)), (.22, 0, src(270590, 1.05, .7, .75, fo=.3)), (.3, -1, src(277058, 0, .39, .8, fo=.2))]
    m = mix(2.2, (0, 2, src('terra1', 0, 1.6, .8, fo=1)), (0, 1, src('racha', 0, 1.6, .9, fo=1)), (0, 3, grave(1.4, 43, 3, 3.4, .06)), (.03, 0, src(703248, 0, 1.8, 1, fo=1.2)), *cao)
    return sala(reforca(m, 1.8, bate=[0]), 1.3, .17)


@serie('kakashi/nin_rosna', -15, 3)
def _(k):
    i, a, v = [(461518, 1.0, .8), (532967, .8, .95), (829986, .02, .8)][k]
    return sala(mix(1.1, (0, 1, leva(i, a, .95 if k < 2 else .95, v, [(0, 0), (.1, 1), (.65, .9), (.95, 0)])), (.1, -3, src('aperta', 0, .4, 1 + .1 * k, fo=.2))), .8, .15)


@som('kakashi/puf', -14.5)
def _():
    return sala(mix(.9, (0, 1, src(332602, .02, 1.2, 1, fo=.6)), (0, -2, src(817695, .08, .6, .9, fo=.3)), (0, -2, boom(.3, 130, 58, 16, 8, 2.4))), .8, .16)


@som('kakashi/sus_olho', -15)
def _():
    return sala(mix(1.6, (0, -2, src('manto', 0, .4, 1.1, fo=.2)), (.1, 1, src(94165, .05, 1, .85, fo=.5)), (.5, 2, src(588575, 0, 1, .65, fo=.5)), (.3, -1, leva(568574, 1, 1.3, .8, [(0, 0), (.3, 1), (1.3, 0)])), (.5, 2, boom(1, 80, 32, 6, 3, 2.8))), 1.6, .26)


@som('kakashi/sus_ergue', -9)
def _():
    # o Susanoo se levanta do chao por 1,8 s: terra que racha, metal enorme, coro grave
    d = 3.6
    e = [(0, .3), (.3, .8), (1.7, 1), (2.2, .6), (d, 0)]
    m = mix(d, (0, 2, src(222521, 2, 3.4, .8, fo=2)), (0, 1, leva('predio1', 0, d, .8, e)), (0, 4, grave(2.8, 32, 2.8, 3.6, .1)), (.05, 1, coro(d - .1, (55, 82.4, 110, 164.8), [(0, 0), (1.7, 1), (2.3, .5), (d - .1, 0)])), (0, 0, leva(386560, 3, d, .6, e)),
            (1.7, 2, src(244983, 0, 1.8, .6, fo=1.3)), (1.72, 2, grave(1.6, 36, 3, 3.5, .06)), *pedras(2.6, 14, -10, .1))
    return sala(reforca(m, 2.6, bate=[0, 1.7]), 2.2, .24)


@som('kakashi/sus_lanca', -10)
def _():
    # os bracos gigantes jogam as duas shurikens
    m = mix(2.2, (0, 1, src('joga2', 0, 2.2, .65, fo=1.3)), (.08, 1, src('swing', 0, 1, .5)), (0, 3, grave(1.6, 38, 2.6, 3.4, .08)), (.05, 0, src('espadao', 0, 1.2, .55, fo=.8)), (0, -1, dobra(567241, 1, 1.8, [(0, 1.3), (1.8, .8)], [(0, .3), (.2, 1), (1.8, 0)])))
    return sala(reforca(m, 1.8, bate=[0]), 1.6, .22)


@som('kakashi/sus_voo', -14)
def _():
    d = 2.5
    e = firme(d, .1, .6)
    corta = [(.16 * i, -2, src('swing', .05, .4, .62 + .04 * (i % 2), fi=.04, fo=.2)) for i in range(15)]
    return sala(mix(d, (0, 0, leva(657653, .5, d, 1, e)), (0, -3, leva(94165, .05, 1.8, .8, [(0, 0), (.2, 1), (1.8, 0)])), (0, 0, ronco(d, 46, e, 12)), *corta), 1.3, .2)


@som('kakashi/sus_kamui', -9.5)
def _():
    # o espaco abre onde elas batem: puxa por 2 s e fecha engolindo tudo (tick 40)
    d = 3.6
    e = [(0, .4), (.45, .8), (1.95, 1), (2.15, .15), (d, 0)]
    m = mix(d, (0, 2, src('tp2', 0, 1.2, .55, fo=.8)), (0, 3, grave(1.6, 36, 3, 3.5, .06)), (0, 3, ralo(d, e, .8)), (.2, -1, leva(400858, .5, 1.8, .8, [(0, 0), (1.5, 1), (1.8, 0)])), (2.0, 3, boom(1.4, 160, 26, 6, 2.8, 3.2)), (2.0, 1, src('inversao', .1, 1.2, .55, fo=.8)))
    return sala(reforca(m, 2, bate=[0, 2.0]), 2.1, .24)


@som('kakashi/rk_some', -13)
def _():
    d = 1.0
    return sala(mix(d, (0, 1, ralo(d, [(0, .3), (.45, 1), (.6, .2), (d, 0)], 1.3)), (.45, 1, boom(.5, 140, 40, 10, 5, 2.8))), 1.1, .2)


@som('kakashi/rk_fura', -8.2)
def _():
    # o ultimo Raikiri, saindo do Kamui
    d = 3
    m = mix(d, (0, 2, src(840628, .3, 3.2, .85, fo=2)), (0, 2, src(721072, 0, 2.4, .8, fo=1.6)), (0, 1, src(504615, .02, .9, .65)), (0, 5, grave(2.4, 35, 3.3, 3.8, .05)), (0, 1, src('brutais', 0, 1.2, .8, fo=.7)), (.05, 0, raio(2.2, [(0, 1), (2.2, 0)], .75)), (.06, -2, src(785927, 0, 2.4, .8, fo=1.6)))
    return sala(reforca(m, 3.2, bate=[0]), 1.8, .2)


@som('kakashi/sennen', -10.5)
def _():
    # o golpe secreto: seco, bobo e doido
    m = mix(1.6, (0, 2, src(882264, 0, .5, .8, fo=.2)), (0, 1, src('soquinho', 0, .7, .9, fo=.3)), (0, 2, src('bate1', 0, .8, 1.1)), (0, 1, boom(.4, 200, 60, 16, 8, 2.8)), (.05, 1, src(882274, 0, 1.4, .9, fo=.8)))
    return sala(reforca(m, 1, bate=[0]), .9, .16)


@som('kakashi/sennen_voa', -14)
def _():
    # sobe girando com assobio de rojao, 1,9 s
    d = 2.3
    return sala(mix(d, (0, 1, dobra(555998, .3, d, [(0, .75), (d, 1.25)], [(0, 1), (1.6, .5), (d, 0)])), (0, 0, dobra(361487, 14, d, [(0, .9), (d, 1.5)], [(0, 1), (d, 0)]))), 1.5, .25)


@som('kakashi/estrela', -18)
def _():
    return sala(mix(1.4, (0, 1, sino(1.4, 2350, 3.4, ((1, 1), (2.01, .4), (3.02, .15)))), (0, -5, src(398496, 0, 1.4, 1.7, fo=1))), 2, .35)


# ==================================================================================================== SHIKAMARU

def sombra(d, e, v=1.0):
    """A sombra andando: nao tem nota nem brilho. Couro que estica, corda, pano arrastado e um fundo escuro."""
    return mix(d, (0, 1, leva(568574, 2, d, .7 * v, e)), (0, 0, leva(664929, .4, d, .55 * v, e, hi=2200)), (0, 0, leva(844329, .3, d, .5 * v, e, hi=900)), (0, 1, leva('darktrans', .1, d, .8 * v, e)), (0, 2, ronco(d, [(0, 38), (d, 48)], e, [(0, 3), (d, 8)])))


@som('shikamaru/selo', -17.5)
def _():
    return sala(mix(1, (0, -2, src('manto', 0, .4, 1.1, fo=.2)), (.22, 1, src(561092, 0, .4, .95, fo=.25)), (.23, 1, boom(.6, 85, 38, 9, 4, 2.6))), .9, .2)


@som('shikamaru/som_corre', -14.5)
def _():
    # a sombra corre pelo chao ate o alvo: ate 1,5 s
    d = 2
    return sala(sombra(d, [(0, .1), (.3, .7), (1.4, 1), (d, 0)], 1.1), 1.1, .18)


@som('shikamaru/som_pega', -11.5)
def _():
    # sucesso: a corda estica de uma vez e o corpo trava
    m = mix(1.5, (0, 2, src(540266, 0, .7, .55, fo=.4)), (0, 2, src('aperta', 0, .7, .7, fo=.3)), (0, 3, grave(1.1, 40, 3, 3.4, .07)), (0, 0, src(664929, 1.7, 1.2, .7, fo=.6)), (.01, 0, src('bate8', 0, .8, .7)))
    return sala(reforca(m, 1.4, bate=[0]), 1.2, .2)


@som('shikamaru/som_segura', -18)
def _():
    # enquanto segura: um laco baixo de corda e fundo, entra e sai para emendar
    d = 5
    e = [(0, 0), (1, 1), (4, 1), (d, 0)]
    return sala(mix(d, (0, 1, leva(568574, 5, d, .6, e)), (0, -2, leva('darktrans', .2, d, .6, e)), (0, 2, ronco(d, 40, e, 4)), (1.1, -7, src(664929, .4, 1.2, .5, fo=.6)), (2.9, -8, src(664929, 1.8, 1.4, .45, fo=.6))), 1.4, .2)


@som('shikamaru/som_sobe', -12.5)
def _():
    # Kubishibari: a mao de sombra sobe pelo corpo, 0,8 s, e fecha no pescoco
    d = 1.9
    return sala(mix(d, (0, 1, sombra(d, [(0, .2), (.75, 1), (1, .4), (d, 0)], 1.25)), (.8, 2, src(388307, .2, 1, .7, fo=.5)), (.8, 2, src('aperta', 0, .7, .75, fo=.3)), (.8, 2, grave(.9, 44, 3, 3.3, .06))), 1.1, .18)


@serie('shikamaru/som_aperta', -14, 3)
def _(k):
    i, a, v = [(388307, .1, .8), (664929, 2.0, .75), (536187, .3, .7)][k]
    return sala(mix(.8, (0, 1, src(i, a, .55, v, fo=.3)), (0, 1, src('aperta', 0, .4, .8 + .07 * k, fo=.2)), (0, 1, boom(.45, 90, 44, 12, 6, 2.8))), .7, .15)


@som('shikamaru/som_solta', -16.5)
def _():
    d = .9
    return sala(mix(d, (0, 1, dobra(664929, .4, d, [(0, 1), (d, .4)], [(0, 1), (d, 0)])), (0, 1, dobra('darktrans', .2, d, [(0, 1), (d, .5)], [(0, 1), (d, 0)])), (0, 0, boom(.6, 80, 34, 8, 4, 2.4))), 1, .2)


@som('shikamaru/nui_corre', -13.8)
def _():
    d = 1.15
    return sala(sombra(d, [(0, .2), (.65, 1), (.8, .4), (d, 0)], 1.35), .9, .16)


@som('shikamaru/nui_espeta', -10.5)
def _():
    # a sombra vira agulha e fura: linha grossa puxada e carne
    m = mix(1.4, (0, 2, src(395373, 0, .8, .8, fo=.4)), (0, 1, src('espada6', 0, .7, .6, fo=.3)), (0, 1, src(676001, .3, 1, 1.4, fo=.5)), (0, 3, grave(1, 45, 3, 3.3, .06)), (.02, 0, src(504615, .1, .7, .7, fo=.3)))
    return sala(reforca(m, 1.3, bate=[0]), 1, .17)


@serie('shikamaru/kunai', -16, 4)
def _(k):
    v = [1, 1.1, .94, 1.05][k]
    return sala(mix(.55, (0, 1, src(['joga1', 'golpe3', 'golpe1', 'swish'][k], .02, .4, 1.15 * v, fo=.2)), (0, -3, src(['embainha', 'katana'][k % 2], .05, .4, 1.5 * v, fo=.25)), (0, -2, src(405320, .3 + .4 * k, .4, 1.4, fo=.2))), .5, .12)


@serie('shikamaru/crava', -14.5, 3)
def _(k):
    v = [1, .92, 1.1][k]
    return sala(mix(.6, (0, 2, src('faca', 0, .5, .9 * v, fo=.25)), (0, 0, src('terra2', 0, .4, 1.2 * v, fo=.2)), (0, 0, boom(.25, 150, 70, 18, 11, 2.4)), (.06, -4, src(615337, .1, .5, 1.2 * v, fo=.3))), .5, .12)


@serie('shikamaru/pavio', -16.5, 2)
def _(k):
    # o papel acende: chiado de pavio de verdade, curto
    return sala(mix(.6, (0, 1, leva([651329, 675769][k], 1 + k, .55, 1.1, [(0, .4), (.1, 1), (.55, 0)])), (0, -3, src('fogo1', 0, .4, 1.7, fo=.2))), .5, .1)


@serie('shikamaru/bomba', -9.6, 5)
def _(k):
    # cada papel-bomba com a sua explosao, porque saem em fila
    i, v = [('exp1', 1), ('exp2', 1.05), ('exp4', 1.1), ('exp3', 1.15), (251759, 1.1)][k]
    m = mix(1.9, (0, 2, src(i, 0, 2.2, v, fo=1.2)), (0, 3, grave(1.3, 44 + 2 * k, 3, 3.5, .05)), (0, -1, src(['fogo1', 'fogo3', 739487, 273718, 'fogo1'][k], 0, 1.4, .9, fo=.8)), (.05, -4, src(405320, .4 * k, .8, 1, fo=.5)), *pedras(1.2, 4, -13, .15))
    return sala(reforca(m, 1.8, bate=[0]), 1.2, .17)


@som('shikamaru/poco', -8.8)
def _():
    # o chao cede debaixo dele e enterra: queda e terra caindo em cima
    m = mix(3.3, (0, 2, src(222521, 2.2, 3, .75, fo=1.8)), (0, 1, src('grande2', 0, 3.4, 1, fo=2)), (0, 5, grave(2.4, 36, 3.2, 3.6, .05)), (.15, 1, src(426174, 5.5, 3, .9, fo=1.8)), (.25, 0, src(400858, .3, 2.6, .8, fo=1.6)), *pedras(2.4, 14, -10, .2))
    return sala(reforca(m, 2.8, bate=[0]), 1.7, .2)


@som('shikamaru/xeq_junta', -15)
def _():
    # ajoelha 1 s e a sombra ferve embaixo
    d = 1.6
    return sala(mix(d, (0, 1, sombra(d, [(0, .1), (1, 1), (d, 0)], .9)), (.18, 0, src(561092, 0, .4, .9, fo=.25)), (.1, 0, src('passo', 0, .4, .8, fo=.2))), 1.2, .2)


@som('shikamaru/xeq_abre', -9.5)
def _():
    # o mar de sombra inunda 16 blocos e prende todo mundo
    d = 3
    m = mix(d, (0, 4, grave(2.4, 33, 2.8, 3.6, .08)), (0, 2, sombra(d, [(0, .6), (.3, 1), (1.4, .6), (d, 0)], .75)), (0, 1, src('grav1', 0, 2.4, .7, fo=1.4)), (.05, 1, src('aperta', 0, .9, .55, fo=.4)), (.3, -1, src(664929, 1.7, 1.8, .5, fo=1)), (0, -2, coro(d, (49, 73.4, 98), [(0, .2), (.4, 1), (d, 0)])))
    return sala(reforca(m, 2.4, bate=[0]), 1.9, .22)


@som('shikamaru/fla_sobe', -13)
def _():
    # o sinalizador sobe em 0,4 s
    d = 1.2
    return sala(mix(d, (0, 2, src('pistola_raio', 0, .6, .7, fo=.3)), (0, 0, src(876002, 0, .9, .8, fo=.6)), (.02, 0, dobra(555998, .2, .8, [(0, .8), (.8, 1.3)], [(0, 1), (.4, .7), (.8, 0)])), (0, 0, boom(.4, 130, 50, 13, 7, 2.6))), 1.2, .2)


@som('shikamaru/fla_abre', -11.5)
def _():
    # estoura la em cima e fica queimando
    d = 4
    m = mix(d, (0, 1, src(552699, 0, 5, .95, fo=3)), (0, 1, grave(1.4, 46, 2.6, 3.2, .06)), (.1, -3, leva(651329, 1, 3.6, .8, [(0, 1), (1.5, .5), (3.6, 0)])), (0, -4, src(616335, 0, 3, 1.1, fo=2)))
    return sala(m, 2.4, .3)


# ==================================================================================================== INO

def mente(d, e, v=1.0):
    """A mente dela: vidro que canta, sino de vento e respiro. Nada grave."""
    return mix(d, (0, 0, leva(716907, .3, d, 1.1 * v, e)), (0, -2, leva(750862, .4, d, 1.5 * v, e)), (0, -5, leva(511458, .5, d, 1.2 * v, e)), (0, -6, leva(338344, .3, d, .9, e, lo=300)))


@som('ino/selo', -17.5)
def _():
    # os dedos fazem o losango e a mira acende
    d = 1.3
    return sala(mix(d, (0, -2, src('manto', 0, .4, 1.25, fo=.2)), (.2, 0, src(561092, 0, .3, 1.35, fo=.2)), (.2, 1, mente(1.1, [(0, 0), (.4, 1), (1.1, 0)], 1.1)), (.2, -2, boom(.5, 110, 60, 10, 5, 2.2))), 1.2, .24)


@som('ino/esp_sai', -13)
def _():
    # o espirito sai pela frente; o corpo cai mole .25 s depois
    d = 1.8
    return sala(mix(d, (0, 1, dobra(716907, 1, 1.6, [(0, .9), (1.6, 1.6)], [(0, .3), (.12, 1), (1.6, 0)])), (0, 1, src('warp', .05, 1.2, 1.25, fo=.6)), (0, -1, src(394732, .35, 1.2, 1.1, fo=.6)), (.26, 1, src('cai', 0, 1.2, 1.1, fo=.5)), (.26, 0, boom(.4, 110, 50, 13, 7, 2.4))), 1.4, .24)


@som('ino/esp_voo', -16)
def _():
    # voa rente ao chao, ate 2 s (some quando pega)
    d = 2.5
    e = firme(d, .1, .6)
    return sala(mix(d, (0, 1, mente(d, e, 1.3)), (0, 1, leva(361487, 10, d, 1.1, e, lo=250)), (0, -4, leva(879798, .3, d, 1.2, e))), 1.4, .24)


@som('ino/esp_entra', -11.8)
def _():
    # entra na cabeca do outro: o vidro quebra por dentro e o coracao dele aparece
    m = mix(2, (0, 1, src(221528, 0, 1.2, .75, fo=.7)), (0, 1, src('inversao', 0, 1.2, 1.1, fo=.6)), (0, 2, boom(1.1, 140, 42, 7, 3.4, 2.8)), (.05, 0, mente(1.8, [(0, 1), (1.8, 0)], .8)), (.45, 1, src(588575, 0, .9, .8, fo=.4)))
    return sala(reforca(m, .8, bate=[0]), 1.6, .25)


@som('ino/esp_volta', -14.5)
def _():
    # volta para o corpo e acorda puxando o ar
    d = 1.4
    return sala(mix(d, (0, 1, dobra(716907, 1.5, 1, [(0, 1.6), (1, .8)], [(0, .2), (.3, 1), (1, 0)])), (.12, 1, src(508391, .35, 1.2, 1, fo=.5)), (.1, 0, boom(.4, 120, 58, 12, 7, 2.2))), 1.2, .22)


@serie('ino/corpo_soco', -12, 3)
def _(k):
    # o corpo pilotado bate: soco sem jeito
    a, b, v = [('soco2', 'bate2', 1), ('soco_m', 'bate7', .95), ('soco3', 'bate5', 1.06)][k]
    return sala(reforca(mix(.8, (0, 1, src(a, 0, .8, v)), (0, 0, src(b, 0, .8, v)), (0, 0, boom(.35, 160, 60, 17, 9, 2.8))), .9, bate=[0]), .7, .14)


@som('ino/corpo_corta', -11)
def _():
    # com lamina na mao, o corpo se corta
    m = mix(1, (0, 1, src('corta', 0, .7, .95)), (0, 1, src(504615, .05, .8, 1)), (0, 0, src('katana', .05, .6, .95)), (0, 1, grave(.7, 54, 3, 3.1, .06)))
    return sala(reforca(m, .9, bate=[0]), .8, .15)


@som('ino/shi_onda', -11.5)
def _():
    # o cone roxo abre da testa: vidro vibrando fora de tom, tres ondas
    d = 1.7
    onda = [(.13 * i, -1 - 2 * i, src(396293, 2 + i, .6, .9 - .13 * i, fo=.45)) for i in range(3)]
    m = mix(d, (0, 2, src('grav2', 0, 1.2, 1.2, fo=.7)), (0, 2, grave(1, 56, 2.6, 3, .07)), (0, 1, dobra(711891, 1, 1.5, [(0, 1.5), (1.5, .8)], [(0, 1), (1.5, 0)])), (0, -2, src(280222, 1, 1.4, 1.2, fo=.7)), *onda)
    return sala(m, 1.4, .23)


@som('ino/shi_pega', -14.5)
def _():
    # a cabeca vira do avesso
    d = 1.3
    return sala(mix(d, (0, 1, dobra(567241, 1, d, [(0, 1.5), (.5, .9), (d, 1.4)], [(0, 1), (d, 0)])), (0, 1, dobra(716907, 1, d, [(0, 1.3), (.6, .8), (d, 1.2)], [(0, 1), (d, 0)])), (0, 0, boom(.4, 130, 60, 13, 7, 2.4))), 1.2, .22)


@som('ino/lig_puxa', -14)
def _():
    # puxa os fios da mente e amarra (tick 9)
    d = 1.6
    corda = [(.06 + .1 * i, -3, src(24552, 0, .9, [1.5, 1.68, 1.9, 2.25][i], fo=.6)) for i in range(4)]
    return sala(mix(d, *corda, (.45, 1, src(540266, 0, .5, 1.1, fo=.25)), (.45, 1, boom(.4, 120, 60, 12, 7, 2.4)), (0, -2, mente(d, [(0, .1), (.45, 1), (d, 0)], 1.2))), 1.4, .25)


@serie('ino/lig_eco', -16, 3)
def _(k):
    # a dor corre pelo fio para o outro
    return sala(mix(.8, (0, 1, src(24552, 0, .8, [1.26, 1.5, 1.12][k], fo=.5)), (0, 0, dobra(716907, 1, .6, [(0, 1.6), (.6, 1.1)], [(0, 1), (.6, 0)])), (0, 0, boom(.25, 150, 70, 16, 10, 2.4))), .9, .2)


@som('ino/lig_solta', -17)
def _():
    return sala(mix(.9, (0, 1, src(24552, .02, .7, 2.4, fo=.4)), (.05, -1, src(24552, .02, .7, 1.9, fo=.4)), (0, -3, src(540266, 0, .4, 1.6, fo=.2))), 1, .24)


@som('ino/flo_joga', -16)
def _():
    # sementes espalhadas da mao
    return sala(mix(.9, (0, 0, src('soco_ar1', 0, .4, 1.1, fo=.2)), (.04, 1, src(257483, .3, .7, 1.1, fo=.4)), (.1, 0, src(100006, 0, .7, 1.2, fo=.4))), .7, .15)


@som('ino/flo_nasce', -12.5)
def _():
    # o canteiro brota: folha, terra e sinos bem pequenos
    d = 2.4
    broto = [(.1 + .09 * i + .04 * R(), -8 + 4 * R(), src([489940, 538152, 106130][i % 3], 0, .5, .9 + .5 * R(), fo=.25)) for i in range(12)]
    return sala(mix(d, (0, 1, src('terra2', 0, 1, .9, fo=.6)), (0, 1, leva(443065, .5, 2, 1.1, [(0, .3), (.25, 1), (2, 0)])), (.1, -3, src(419594, 0, 2.6, 1.2, fo=1.6)), (0, 1, boom(.6, 90, 44, 9, 4.5, 2.4)), *broto), 1.4, .22)


@serie('ino/flo_polen', -14.5, 2)
def _(k):
    return sala(mix(1.2, (0, 1, src([538152, 411044][k], 0, .9, 1, fo=.4)), (0, 0, src([532234, 817695][k], .05, .7, 1.1, fo=.35)), (.05, -4, src(398496, 0, 1.1, 1.35 + .15 * k, fo=.8)), (0, 0, boom(.3, 120, 60, 14, 8, 2.2))), 1.1, .2)


@som('ino/tea_junta', -15)
def _():
    # de joelhos, o selo: a mente enche por 0,8 s
    d = 1.3
    return sala(mix(d, (0, 1, mente(d, [(0, .05), (.8, 1), (d, 0)], .8)), (0, 0, src('manto', 0, .5, 1, fo=.2)), (0, 0, ronco(d, [(0, 50), (.8, 80), (d, 80)], [(0, 0), (.8, 1), (d, 0)], 6)), (.35, 1, src(588575, 0, .8, .8, fo=.3))), 1.2, .22)


@som('ino/tea_abre', -9.8)
def _():
    # a mente se abre e cobre o ceu: a cupula de vidro cresce por 1 s
    d = 3.6
    m = mix(d, (0, 3, grave(2, 40, 2.8, 3.4, .08)), (0, 1, src('inversao', 0, 2, .75, fo=1.2)), (0, 1, mente(d, [(0, .4), (.9, 1), (d, 0)], .7)), (0, 0, coro(d, (146.8, 220, 277.2, 370), [(0, .1), (.9, 1), (d, 0)])), (.9, 0, src(616335, 0, 2.8, .9, fo=2)), (0, 0, dobra(361487, 12, 1.8, [(0, .7), (1.8, 1.2)], [(0, .5), (.9, 1), (1.8, 0)])))
    return sala(reforca(m, 1.4, bate=[0]), 2.3, .28)


@som('ino/tea_fios', -13.5)
def _():
    # os fios descem do ceu e amarram os bonecos: madeira, corda
    d = 1.7
    corda = [(.05 + .12 * i, -3, src(24552, 0, .8, [.75, .84, .94, 1.12, .75, 1.0][i], fo=.5)) for i in range(6)]
    mad = [(.1 + .17 * i, -3, src(717371, 0, .35, .9 + .12 * (i % 3), fo=.15)) for i in range(6)]
    return sala(mix(d, *corda, *mad, (.1, -1, src(456814, .2, 1.4, .9, fo=.6))), 1.6, .24)


@som('ino/tea_luta', -13)
def _():
    # os bonecos se batem por 1,5 s: pancada de madeira e carne, corda rangendo
    d = 2.2
    pan = [(.08 + .23 * i, 0 if i % 2 else 1, src(['soco1', 'soco_m', 'bate5', 'soco2'][i % 4], 0, .6, 1 + .05 * (i % 3), fo=.25)) for i in range(7)]
    mad = [(.08 + .23 * i, -2, src(717371, 0, .3, .7 + .1 * (i % 3), fo=.15)) for i in range(7)]
    return sala(mix(d, *pan, *mad, (0, -3, leva(664929, .4, 2, .9, [(0, 0), (.2, 1), (1.6, 1), (2, 0)]))), 1.3, .2)


@som('ino/tea_puxa', -12.5)
def _():
    # os fios puxam todos para cima, 0,9 s, cada vez mais esticados
    d = 1.4
    e = [(0, .3), (.88, 1), (d, 0)]
    return sala(mix(d, (0, 1, dobra(664929, .4, d, [(0, .8), (.9, 1.5), (d, 1.6)], e)), (0, 1, dobra(24552, .1, d, [(0, .5), (.9, 1.1), (d, 1.1)], e)), (0, 0, mente(d, e, 1)), (0, 1, ronco(d, [(0, 50), (.9, 95), (d, 95)], e, 16))), 1.2, .2)


@som('ino/tea_estoura', -8.6)
def _():
    # cada mente estoura: vidro por todo lado e o silencio depois
    m = mix(4, (0, 2, src(336425, 0, 3, .8, fo=2)), (0, 1, src(221528, 0, 1.6, .7, fo=1)), (0, 1, src('vidro', 0, 2, .8, fo=1.2)), (0, 2, src(785927, 0, 3, .85, fo=2)), (0, 5, grave(2.4, 38, 3.2, 3.6, .05)), (0, 0, src('exp2', 0, 3, 1, fo=1.8)), (.2, 0, mente(3.6, [(0, .6), (3.6, 0)], .7)))
    return sala(reforca(m, 2.6, bate=[0]), 2.4, .26)


# ==================================================================================================== GAARA

def areia(d, e, v=1.0, peso=0):
    """Areia de verdade: caindo, escorregando e arrastada; peso liga a terra e o fundo."""
    c = [(0, 0, leva(199363, 1, d, .8 * v, e, hi=9000)), (0, 0, leva(467301, .1, min(d, 3.8 / v), v, [(p * min(1, 3.8 / v / d), q) for p, q in e])), (0, 1, leva(859912, .1, min(d, 3.9 / (.8 * v)), .8 * v, [(p * min(1, 3.9 / (.8 * v) / d), q) for p, q in e])),
         (0, -1, leva(537180, .2, min(d, 5.6 / v), v, [(p * min(1, 5.6 / v / d), q) for p, q in e]))]
    if peso:
        c += [(0, peso, leva(426174, 5.2, min(d, 5.8 / (.8 * v)), .8 * v, [(p * min(1, 5.8 / (.8 * v) / d), q) for p, q in e])), (0, peso - 1, leva(400858, .2, d, .7 * v, e)), (0, peso, ronco(d, [(0, 34), (d, 46)], e, [(0, 5), (d, 12)]))]
    return mix(d, *c)


@som('gaara/mao_nasce', -11.2)
def _():
    # a areia brota do chao e vira mao: 0,5 s subindo
    m = mix(1.6, (0, 1, src('terra1', 0, 1.4, .8, fo=.8)), (0, 2, areia(1.6, [(0, .5), (.45, 1), (.7, .5), (1.6, 0)], 1.1, 1)), (0, 3, grave(1.1, 42, 2.8, 3.3, .07)), (.02, 0, src(787857, .6, 1.4, .8, fo=.7)))
    return sala(reforca(m, 1.4, bate=[0]), 1, .15)


@som('gaara/mao_corre', -12.5)
def _():
    # corre baixa rasgando o chao, 0,6 s
    d = 1.3
    return sala(mix(d, (0, 2, areia(d, [(0, .5), (.5, 1), (.7, .6), (d, 0)], 1.3, 2)), (0, 0, leva(844329, .3, d, .8, [(0, .3), (.5, 1), (d, 0)]))), .9, .14)


@som('gaara/mao_tapa', -9)
def _():
    # o tapa: uma tonelada de areia de uma vez
    m = mix(2.2, (0, 2, src(340307, .4, .9, .75, fo=.4)), (0, 1, src('socao', 0, 1.1, .75)), (0, 1, src(504626, 0, 1.4, .8, fo=.7)), (0, 4, grave(1.7, 39, 3.2, 3.6, .05)), (.02, 2, areia(2, [(0, 1), (.3, .6), (2, 0)], .9, 1)), *pedras(1.4, 7, -12, .15))
    return sala(reforca(m, 2.4, bate=[0]), 1.3, .17)


@som('gaara/mao_fecha', -11)
def _():
    m = mix(1.3, (0, 2, areia(1.3, [(0, .4), (.28, 1), (.5, .4), (1.3, 0)], .9, 2)), (.26, 2, src('aperta', 0, .7, .6, fo=.3)), (.26, 3, grave(.9, 43, 3, 3.4, .06)), (.27, 0, src(667284, 0, 1, .8, fo=.5)))
    return sala(reforca(m, 1.3, bate=[.26]), 1, .15)


@som('gaara/cai_corre', -14)
def _():
    # a areia corre pelo chao ate ele, 0,5 s
    d = 1.1
    return sala(areia(d, [(0, .3), (.45, 1), (d, 0)], 1.45, -4), .8, .13)


@som('gaara/cai_sobe', -11.5)
def _():
    # sobe pelas pernas e fecha o caixao em 0,7 s
    d = 1.7
    return sala(mix(d, (0, 2, areia(d, [(0, .4), (.68, 1), (.9, .4), (d, 0)], 1.05, 1)), (.68, 2, src(530987, 0, 1, .7, fo=.5)), (.68, 2, grave(.8, 45, 3, 3.3, .06))), 1, .15)


@som('gaara/cai_segura', -18)
def _():
    # a areia escorrendo por fora dele, para o tempo que durar
    d = 3
    e = [(0, 0), (.5, 1), (2.3, 1), (d, 0)]
    return sala(areia(d, e, .75, -3), .9, .14)


@som('gaara/cai_aperta', -10.5)
def _():
    # o punho fecha: 0,15 s de areia espremida
    d = .6
    return sala(mix(d, (0, 2, areia(d, [(0, .5), (.15, 1), (d, 0)], 1.2, 2)), (0, 2, src('aperta', 0, .5, .6, fo=.2)), (0, 1, src(554597, 0, .6, .85, fo=.3))), .7, .12)


@som('gaara/cai_estoura', -8.6)
def _():
    # Sabaku Soso: o osso, o baque surdo, e a areia chovendo
    d = 2.9
    m = mix(d, (0, 2, src(574752, 0, 1, .85, fo=.5)), (0, 1, src('brutais', 0, 1.2, .85, fo=.7)), (0, 5, grave(1.9, 37, 3.3, 3.7, .05)), (0, 1, src('exp1', 0, 2.2, .75, hi=1800, fo=1.4)), (.02, 2, areia(d - .05, [(0, 1), (.3, .55), (d - .05, 0)], .95, 1)), (.35, -2, leva(326304, .5, 2.4, .8, [(0, 0), (.3, 1), (2.4, 0)])))
    return sala(reforca(m, 2.6, bate=[0]), 1.3, .17)


@som('gaara/solta', -15)
def _():
    # a areia desmancha e cai
    d = 1.5
    return sala(areia(d, [(0, 1), (.4, .6), (d, 0)], .95, -2), .9, .14)


@som('gaara/pla_sobe', -12.5)
def _():
    m = mix(1.6, (0, 2, areia(1.6, [(0, .7), (.45, 1), (1.6, 0)], 1.05, 0)), (0, 1, src('soco_ar2', 0, .8, .7)), (0, 2, grave(.9, 48, 2.6, 3.1, .07)))
    return sala(m, .9, .14)


@som('gaara/pla_voo', -18)
def _():
    # o disco no ar: areia girando e vento baixo; entra e sai para emendar
    # (curto: cada pedaco toca onde a plataforma esta, e ela anda rapido)
    d = 2.4
    e = [(0, 0), (.6, 1), (1.8, 1), (d, 0)]
    return sala(mix(d, (0, 1, areia(d, e, .8)), (0, 1, leva(361487, 4, d, .75, e, hi=2500)), (0, 0, ronco(d, 44, e, 6))), 1.1, .15)


@som('gaara/toca', -13)
def _():
    # a palma no chao e a areia entra por baixo
    d = 1.4
    return sala(mix(d, (0, 1, src('slaps', 0, .4, .75, fo=.2)), (0, 1, src('terra2', 0, .9, .85, fo=.5)), (0, 1, grave(.8, 48, 2.8, 3.1, .07)), (.03, 1, areia(1.3, [(0, .4), (.5, 1), (1.3, 0)], 1.3, 0))), .9, .14)


@som('gaara/arma', -15)
def _():
    d = 1.6
    return sala(areia(d, [(0, .2), (.5, 1), (d, 0)], .7, 1), 1, .15)


@som('gaara/engole', -10.8)
def _():
    # pisou: a areia abre e chupa ate a cintura em 0,7 s
    d = 2.1
    m = mix(d, (0, 2, areia(d, [(0, .8), (.6, 1), (1, .5), (d, 0)], .7, 2)), (0, 3, grave(1.4, 38, 2.6, 3.4, .1)), (.05, 1, dobra(445968, .1, 1.3, [(0, .8), (1.3, .4)], [(0, 1), (1.3, 0)])), (.1, 0, dobra(184304, .5, 1.4, [(0, .7), (1.4, .4)], [(0, 1), (1.4, 0)])))
    return sala(reforca(m, 1.4, bate=[0]), 1.1, .16)


@som('gaara/afunda', -15.5)
def _():
    # enquanto afunda, ate 3 s
    d = 3.4
    e = [(0, 0), (.5, 1), (2.6, 1), (d, 0)]
    return sala(mix(d, (0, 1, areia(d, e, .65, 1)), (0, -2, leva(184304, .5, d, .4, e))), 1, .15)


@som('gaara/tai_acorda', -12)
def _():
    # o deserto acorda: o chao treme e comeca a girar, 1,5 s
    d = 2.4
    e = [(0, .3), (1.5, 1), (1.9, .7), (d, 0)]
    return sala(mix(d, (0, 2, areia(d, e, .75, 3)), (0, 2, leva(222521, 1, d, .7, e)), (0, 2, grave(1.6, 34, 2, 3.4, .15))), 1.5, .18)


@som('gaara/tai_onda', -9)
def _():
    # a onda se levanta da altura de um predio (1 s) e fecha em cupula (mais 1,1 s): so cresce
    d = 2.7
    e = [(0, .35), (.9, .75), (2.1, 1), (2.3, .5), (d, 0)]
    m = mix(d, (0, 2, areia(d, e, .65, 4)), (0, 2, leva('predio1', 0, d, .7, e)), (0, 1, leva(675708, 1, d, .65, e)), (0, 3, grave(1.8, 32, 2.4, 3.6, .1)), (0, 1, leva(710561, 1, d, .7, e)))
    return sala(reforca(m, 2, bate=[0]), 1.6, .18)


@som('gaara/tai_cai', -7.6)
def _():
    # tudo cai em cima: um baque sem brilho nenhum, e o deserto assentando
    d = 6
    m = mix(d, (0, 3, src('grande1', 0, 6, .75, fo=4, hi=3500)), (0, 2, src('predio2', 0, 5.5, .75, fo=3.6)), (0, 7, grave(4.4, 31, 3.5, 3.9, .05)), (.02, 2, areia(d - .1, [(0, 1), (.8, .7), (2.5, .35), (d - .1, 0)], .6, 3)), (.2, 1, src('penhasco', 0, 6, .9, fi=.1, fo=4)), (1, -1, leva(326304, .3, 4.1, .7, [(0, 0), (.6, 1), (4.1, 0)])), *pedras(4, 20, -10, .4))
    return sala(reforca(m, 4.4, bate=[0]), 2, .2)


@serie('gaara/escudo', -11.8, 3)
def _(k):
    # a areia sobe sozinha e engole o golpe
    v = [1, 1.1, .92][k]
    m = mix(1, (0, 1, src(340307, .4, .7, 1.05 * v, fo=.3)), (0, 2, areia(1, [(0, 1), (.15, .8), (1, 0)], 1.3 * v, 0)), (0, 1, src('bate8', 0, .7, .75 * v, fo=.3)), (0, 1, boom(.4, 120, 50, 13, 7, 2.8)))
    return sala(reforca(m, .9, bate=[0]), .8, .13)


@som('gaara/escudo_quebra', -9.8)
def _():
    m = mix(1.9, (0, 2, src(522099, 0, 1.6, .8, fo=.9)), (0, 2, areia(1.9, [(0, 1), (.4, .6), (1.9, 0)], .9, 2)), (0, 3, grave(1.3, 43, 3, 3.4, .06)), (.02, 0, src(787857, .6, 1.7, .9, fo=.9)))
    return sala(reforca(m, 1.8, bate=[0]), 1.1, .16)


if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = SONS, EMENDA
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds')
    pede = sys.argv[1:]
    nomes = [n for n in SONS if not pede or n in pede or n.split('/')[0] in pede]
    for n in nomes:
        os.makedirs(os.path.join(j.PASTA, n.split('/')[0]), exist_ok=True)
    with Pool() as p:
        for r in p.imap(j.salva, nomes):
            print(r, flush=True)
