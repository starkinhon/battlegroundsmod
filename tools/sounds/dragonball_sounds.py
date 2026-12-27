#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons das SubAlmas de Dragon Ball (sounds/goku, vegeta, freeza, piccolo, kuririn e kame), em camadas: gravacoes (Freesound CC0 e a
pasta de efeitos do Stark) + graves sintetizados. As ferramentas sao as de gilgamesh_sounds.py e jinwoo_sounds.py.

Uso: python3 tools/sounds/dragonball_sounds.py [goku | goku/kame_fim | ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em dragonball_fontes.md.

Cada um tem a sua voz, para dar para saber quem atacou de olho fechado:
  Goku     ki azul e limpo: tigela que canta, vento, agua funda; o Kaioken e fogo e coracao.
  Vegeta   eletricidade e canhao: tudo estala, tudo e seco e bruto.
  Freeza   frio e fino: vidro, taca que canta, serra; o peso so aparece quando ele quer.
  Piccolo  terra: pano pesado, borracha, broca, pedra.
  Kuririn  aco girando, sino claro e estalos rapidos.
  Kame     o velho: couro, madeira, choque, e o sino do templo na Mafuba.
Nada de chiado sintetico que sobe e nada de fala. Os tempos sao os do codigo (ticks / 20). Todo som some aos poucos, menos os de EMENDA,
seguidos na hora por outro. As cargas e os feixes sao tocados com MoveSound.held: acabam antes, sumindo, quando o jogador solta.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from gilgamesh_sounds import boom, coro, mix, ronco, sala, sino, src
from jinwoo_sounds import R, grave, leva, pedras, reforca
from luffy_sounds import dobra

SONS = {}
EMENDA = {'vegeta/bb_carga', 'vegeta/ff_carga', 'vegeta/ef_carga', 'freeza/bomba_fecha', 'freeza/nova_carga', 'piccolo/mas_carga', 'kame/max_carga',
          'kuririn/sol_junta', 'goku/mini_suga'}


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


def sobe(d, de=.15, pico=1.0, solta=None):
    """Volume que cresce o caminho todo."""
    return [(0, de), (.35 * d, .5), (d, pico)] if solta is None else [(0, de), (.35 * d, .5), (d - solta, pico), (d, 0)]


def firme(d, entra=.08, sai=.5):
    return [(0, 0), (entra, 1), (max(entra, d - sai), .85), (d, 0)]


# ==================================================================================================== GOKU

@som('goku/kame_carga', -15)
def _():
    # a bola nasce entre as maos: a tigela canta, o ar corre para dentro e o grave enche ate os 2,5 s
    d = 3.3
    e = sobe(d)
    return sala(mix(d, (0, 0, leva(421829, .3, d, .75, e)), (0, -3, leva(396293, 2, d, .5, e)), (0, -2, leva(361487, 4, d, .8, e, hi=2600)), (0, -4, leva('aura', .2, d, .9, e)),
                    (0, -1, ronco(d, [(0, 48), (d, 66)], e, [(0, 5), (d, 13)])), (.2, -5, leva(577880, 1, d - .2, .8, sobe(d - .2), hi=900)), (0, -6, src('manto', 0, .6, .9))), 1.6, .24)


@som('goku/kame_solta', -9.5)
def _():
    # as palmas abrem: o ar bate primeiro, a luz vem junto
    m = mix(1.9, (0, 1, src(785927, 0, 3, .95, fo=1.6)), (0, 1, src('canhao1', 0, 2.4, .85, fo=1.4)), (0, 2, grave(1.6, 42, 3, 3.4, .06)), (0, -1, src('feixe3', .1, 1.8, .9, fo=1)), (.01, -3, src(421829, 0, 1.6, 1.0, fo=1)),
            (.02, -1, leva(361487, 15, 1.4, .9, [(0, .3), (.12, 1), (1.4, 0)])), (0, -3, src(561092, 0, .6, .8)))
    return sala(reforca(m, 2.2, bate=[0]), 1.6, .2)


@som('goku/kame_feixe', -13)
def _():
    # o feixe correndo: agua funda sob pressao e vento, ate 3,2 s (o jogo solta antes)
    d = 3.7
    e = firme(d)
    return sala(mix(d, (0, 1, leva(494827, .1, d, .9, e)), (0, -1, leva(575804, 2.6, d, .85, e)), (0, -1, leva(577880, 2, d, 1.1, e)), (0, -3, leva(396293, 6, d, .75, e)), (0, -2, leva(361487, 8, d, 1.1, e)), (0, 0, ronco(d, 52, e, 11))), 1.2, .18)


@som('goku/kame_fim', -8.6)
def _():
    m = mix(3.4, (0, 2, src('exp3', 0, 4, .85, fo=2.4)), (0, 1, src(251759, .06, 2.8, .85, fo=1.8)), (0, 7, grave(2.8, 36, 3.2, 3.6, .05)), (.02, -7, src(616335, 0, 3, .6, fo=2)), (.05, 0, src(703247, 0, 3, .85, fo=2)),
            (.03, -1, leva(361487, 16, 2, .7, [(0, .3), (.15, 1), (2, 0)])), *pedras(2.2, 12, -10, .25))
    return sala(reforca(m, 3, bate=[0]), 2.1, .22)


@som('goku/tele_some', -15)
def _():
    # some sem esforco: um estalo de ar e um fiapo de luz
    return sala(mix(.6, (0, 0, src('warp', .1, 1.1, 1.35, fo=.5)), (0, -2, src('golpe1', .08, .35, 1.3)), (.01, -8, src(882274, 0, .5, 1.9, fo=.4)), (0, -6, sino(.6, 880, 7, ((1, 1), (2, .3)), .003))), .8, .2)


@som('goku/tele_soco', -9.2)
def _():
    # o soco mais pesado dele; o corpo sai .2 s depois
    m = mix(1.7, (0, 2, src('socao', 0, 1.2, .72)), (0, 1, src('bate3', 0, 1, .75)), (0, 1, src(348243, 0, .3, .8)), (0, 3, grave(1.4, 44, 3.2, 3.5, .06)), (.01, 0, src(785927, .05, 2, 1.1, fo=1.2)), (.2, 0, leva(361487, 18, 1.0, 1.2, [(0, .2), (.08, 1), (1, 0)])), (.2, -4, src('soco_lento4', .1, 1.4, 1, fo=.8)))
    return sala(reforca(m, 2.2, bate=[0]), 1.3, .18)


def chama_kaio(d, k, forca=0):
    """O corpo pega fogo: a labareda abre, o ronco fica e o coracao bate."""
    m = mix(d, (0, 1, src('fogo3', 0, 2.6, .95 - .1 * k, fo=1.4)), (0, 0, leva(323496, .5, d, 1 - .08 * k, [(0, .5), (.15, 1), (d, 0)])), (0, 1, src(539972, 0, .7, .75)), (0, 2, grave(min(d, 1.8), 46 - 4 * k, 3, 3.3, .07)),
            (.02, -1, leva(386560, 5 + 6 * k, d, 1.1 - .1 * k, [(0, .2), (.2, 1), (d, 0)])), (.3, -1, src(588575, 0, .8, .85 - .05 * k)), (.62 - .05 * k, -3, src(588575, 0, .8, .85 - .05 * k)))
    return m


@som('goku/kaio_acende', -11.5)
def _():
    return sala(reforca(chama_kaio(1.5, 0), 1.6, bate=[0]), 1.2, .17)


@serie('goku/kaio_pisca', -16, 4)
def _(k):
    # aparece noutro lado deixando um risco de fogo
    a = [('golpe1', .08), ('golpe2', .12), ('golpe3', .18), ('soco_ar1', .02)][k]
    v = [1.2, 1.05, 1.1, 1.15][k]
    return sala(mix(.45, (0, 0, src(a[0], a[1], .35, v)), (0, -3, src(260554 if k % 2 else 260555, .1, .7, 1.7 + .1 * k, fo=.3)), (0, -7, src('warp', .12, .5, 1.6 + .1 * k, fo=.3))), .6, .14)


@serie('goku/kaio_soco', -11.5, 4)
def _(k):
    a, b = [('soco1', 'bate2'), ('soco3', 'bate6'), ('soco_m', 'bate4'), ('soco2', 'bate7')][k]
    v = [1, .94, 1.06, .88][k]
    m = mix(.7, (0, 1, src(a, .03 if k == 0 else 0, .9, v)), (0, 0, src(b, 0, .9, 1.05 * v)), (0, 0, boom(.4, 180, 58, 17, 8, 3)), (.01, -5, src(539972, 0, .5, 1.2 * v)), (0, -4, src(561544, 0, .4, .9 * v)))
    return sala(reforca(m, 1), .7, .14)


@som('goku/kaio_chute', -9.4)
def _():
    m = mix(1.5, (0, 2, src('chutao', 0, 1.2, .78)), (0, 1, src('chute', .1, 1.1, .8)), (0, 3, grave(1.2, 46, 3, 3.4, .07)), (0, 0, src('fogo1', 0, 1, .8)), (.15, 0, leva(361487, 13, 1, 1.2, [(0, .2), (.08, 1), (1, 0)])), (.02, -2, src('transfogo', 0, 1.6, 1.1, fo=1)))
    return sala(reforca(m, 2, bate=[0]), 1.2, .17)


@som('goku/genki_junta', -13.5)
def _():
    # os bracos sobem e o mundo empresta a vida dele: vento de longe, folhas, coro sem palavra; cresce 7 s
    d = 7.4
    e = [(0, .1), (1.2, .4), (d - .9, 1), (d, .35)]
    return sala(mix(d, (0, 0, leva(361487, 1, d, .7, e, hi=3000)), (0, -1, coro(d, (110, 164.8, 220, 277.2), [(0, 0), (1.5, .3), (d - .9, 1), (d, .3)])), (0, 0, leva(449950, 3, d, .75, e)), (0, 0, ronco(d, [(0, 36), (d, 50)], e, [(0, 2), (d, 6)])),
                    (0, -5, leva(396293, 4, d, 1, e)), (0, -3, leva(568574, 1, d, .8, e)), (0, -6, src(616335, 0, 6, 1.2, fo=3))), 2.4, .3)


@som('goku/genki_ronda', -14)
def _():
    # o sol parado la em cima, girando devagar: entra e sai aos poucos, um por cima do outro
    d = 7.0
    e = [(0, 0), (1.6, 1), (d - 2, 1), (d, 0)]
    return sala(mix(d, (0, 0, leva(361487, 10, d, .6, e, hi=2600)), (0, -2, coro(d, (110, 164.8, 220, 277.2), e)), (0, 1, leva(449950, 12, d, .7, e)), (0, 1, ronco(d, 48, e, 4)), (0, -1, leva(568574, 4, d, .7, e)), (0, -6, leva(396293, 8, d, 1.05, e))), 2.4, .28)


@som('goku/genki_cheia', -11)
def _():
    m = mix(3.4, (0, 0, src(616335, 0, 6, 1.6, fo=3)), (0, 0, src(18654, 0, 4, .8, fo=2.4)), (0, 0, coro(3.2, (220, 277.2, 329.6, 440), [(0, .2), (.3, 1), (3.2, 0)])), (0, 2, grave(2.4, 40, 2, 3, .1)), (0, -3, leva(361487, 20, 2.6, .8, [(0, .2), (.3, 1), (2.6, 0)])))
    return sala(m, 2.4, .28)


@som('goku/genki_perde', -14)
def _():
    # a luz se desfaz e volta para o mundo
    d = 1.9
    e = [(0, 1), (.4, .7), (d, 0)]
    return sala(mix(d, (0, 0, dobra(449950, 6, d, [(0, .9), (d, .4)], e)), (0, -2, dobra(396293, 6, d, [(0, .9), (d, .35)], e)), (0, 0, leva(361487, 12, d, .7, e)), (0, -1, boom(.9, 90, 34, 7, 3.5))), 1.8, .28)


@som('goku/genki_lanca', -10)
def _():
    m = mix(2.6, (0, 1, src('joga2', 0, 2.6, .7, fo=1.6)), (0, 1, src('bigpush', 3.3, 3.4, .95, fo=2)), (0, 3, grave(2.2, 34, 2.4, 3.3, .08)), (0, 0, leva(361487, 15, 2.4, .6, [(0, .3), (.3, 1), (2.4, 0)])), (0, -3, coro(2.4, (110, 164.8, 220, 329.6), [(0, .4), (.3, 1), (2.4, 0)])))
    return sala(reforca(m, 2.2, bate=[0]), 2, .24)


@som('goku/genki_voo', -13)
def _():
    # o planeta de luz andando: ate 12 s (some quando bate)
    d = 12
    e = [(0, .2), (1.6, 1), (d - 1.5, 1), (d, 0)]
    return sala(mix(d, (0, 1, leva('voo', 1, d, .8, e)), (0, 0, leva(141139, 5, d, 1.1, e)), (0, -1, leva(449950, 20, d, .8, e)), (0, -1, leva(361487, 1, d, .8, e, hi=3000)), (0, 1, ronco(d, 44, e, 5)), (0, -5, leva(568574, 0, d, .9, e))), 1.8, .22)


@som('goku/genki_estoura_p', -8.8)
def _():
    m = mix(3.6, (0, 2, src('exp1', 0, 3.3, .75, fo=2)), (0, 1, src(186932, .9, 3, .8, fo=1.8)), (0, 7, grave(3, 35, 3.2, 3.6, .05)), (.02, -7, src(616335, 0, 3.4, .75, fo=2)), (.05, 0, leva(361487, 16, 2.4, .6, [(0, .3), (.15, 1), (2.4, 0)])), *pedras(2.6, 12, -9, .2))
    return sala(reforca(m, 3, bate=[0]), 2.2, .23)


@som('goku/genki_estoura_m', -8.2)
def _():
    m = mix(5.6, (0, 2, src('grande1', 0, 7, .85, fo=4)), (0, 1, src(814054, 0, 6, .8, fo=3)), (0, 7, grave(4.4, 33, 3.4, 3.8, .05)), (.02, -4, src(840628, .3, 5, .8, fo=3)), (.3, 0, src(721600, .4, 5, .8, fo=3)), (.05, 0, leva(361487, 5, 4, .5, [(0, .3), (.2, 1), (4, 0)])), (.03, -8, src(616335, 0, 5, .6, fo=3)), *pedras(4, 20, -9, .4))
    return sala(reforca(m, 4, bate=[0]), 2.6, .25)


@som('goku/genki_estoura_g', -7.6)
def _():
    # o minuto inteiro guardado: o clarao, um respiro, e o chao de 100 blocos indo embora
    m = mix(9.5, (0, 2, src(574412, 1.6, 8, .7, fo=5)), (0, 3, src(476225, 0, 12, .9, fo=7)), (0, 6, grave(6, 30, 3.6, 4, .05)), (.05, 1, src('grande2', 0, 5, .55, fo=4)), (.55, 3, src('predio2', 0, 6.3, .7, fo=4)), (.55, 4, grave(5, 28, 2.6, 3.8, .06)), (1.5, 1, src('predio1', 1, 9, .9, fi=.4, fo=5)),
            (.1, 1, leva(361487, 3, 7, .4, [(0, .3), (.5, 1), (7, 0)])), (.05, -3, coro(6, (55, 82.4, 110, 164.8), [(0, .3), (.8, 1), (6, 0)])), (2, 0, src('penhasco', 0, 10, 1, fi=.3, fo=6)), *pedras(7, 34, -8, .7))
    return sala(reforca(m, 5, bate=[0, .55]), 3, .27)


@serie('goku/kaiox', -10.2, 3)
def _(k):
    # x3, x10, x20: a mesma chama, cada vez mais funda; no x20 o corpo racha o chao
    m = chama_kaio(1.8 + .5 * k, k)
    cam = [(0, 0, m)]
    if k:
        cam += [(0, 0, src('exp2' if k == 1 else 'exp4', 0, 3.6, .8, fo=2)), (.05, 0, src(323496, 1, 3, .75, fo=2))]
    if k == 2:
        cam += [(0, 3, grave(2.6, 34, 3.4, 3.8, .07)), (.05, 0, src(222521, 2, 3, 1, fo=2)), (.08, 0, src('racha', 0, 3, 1, fo=2)), (.1, -2, src(354182, 0, 2.6, .6, fo=1.5))]
    return sala(reforca(mix(1.9 + .6 * k, *cam), 1.8 + 1.2 * k, bate=[0]), 1.4, .18)


@som('goku/kaiox_ronda', -18.5)
def _():
    # o fogo em volta e o coracao alto demais; o jogo repete a cada 2 s
    d = 2.6
    e = [(0, 0), (.4, 1), (d - .7, .9), (d, 0)]
    return sala(mix(d, (0, 0, leva(679405, 6, d, 1.15, e)), (0, -1, leva(563138, 2, d, .8, e, hi=2400)), (.3, 2, src(588575, 0, 1, .85)), (1.25, 1, src(588575, 0, 1, .85))), .9, .14)


@som('goku/kaiox_apaga', -14)
def _():
    d = 1.4
    return sala(mix(d, (0, 0, src('transfogo', 0, 2, .9, fo=1.2)), (0, -2, leva(398077, 1.2, d, .7, [(0, .3), (.3, 1), (d, 0)], hi=5000)), (0, 0, boom(.7, 100, 36, 8, 4))), 1.2, .2)


@som('goku/kaiox_cobra', -11)
def _():
    # o preco do x20: os musculos travam e o corpo cai
    return sala(reforca(mix(1.8, (0, 0, src(574752, .05, .7, .8)), (.05, 0, src(536187, 1.2, 1.2, .8, fo=.7)), (0, 1, src('cai', 0, 1, .75)), (.12, 0, src(504626, .15, 1.2, .8)), (0, 2, grave(1.4, 40, 2.4, 3.2, .08)), (.4, 0, src(588575, 0, 1.6, .65)), (0, -2, src('transfogo', 0, 2, .7, fo=1.2))), 1.6), 1.2, .18)


@som('goku/mini_carga', -15.5)
def _():
    # uma so na palma: a mesma luz, menor e mais aguda; cheia em 2,2 s, segura ate 5,2
    d = 5.4
    e = [(0, .15), (.8, .5), (2.2, 1), (d - .6, .9), (d, 0)]
    return sala(mix(d, (0, 0, leva(449950, 3, d, 1.25, e)), (0, -2, leva(396293, 2, d, 1.2, e)), (0, -1, leva(361487, 2, d, 1, e, hi=3500)), (0, -1, ronco(d, [(0, 58), (2.2, 78), (d, 78)], e, 8)), (0, -5, coro(d, (220, 329.6, 440), e))), 1.6, .24)


@som('goku/mini_cheia', -14)
def _():
    return sala(mix(1.2, (0, 0, src(616335, 0, 2.4, 2.4, fo=1.6)), (0, -3, sino(1.2, 880, 4, ((1, 1), (2, .4), (3, .2)), .003)), (0, -1, boom(.4, 160, 70, 14, 8))), 1.4, .24)


@som('goku/mini_lanca', -11.5)
def _():
    m = mix(1.3, (0, 1, src('joga1', 0, 1.2, .85)), (0, 1, src('missil', 0, 1.6, 1.1, fo=1)), (0, 1, grave(.9, 54, 2.8, 3.2, .08)), (0, -1, leva(361487, 14, 1.1, 1.3, [(0, .3), (.08, 1), (1.1, 0)])), (0, -4, src(616335, 0, 1.6, 1.8, fo=1)))
    return sala(reforca(m, 1.4, bate=[0]), 1.2, .18)


@som('goku/mini_voo', -15)
def _():
    d = 5.2
    e = firme(d, .15, .8)
    return sala(mix(d, (0, 0, leva('voo', 8, d, 1.3, e)), (0, -1, leva(449950, 30, d, 1.3, e)), (0, -1, leva(361487, 9, d, 1.3, e)), (0, -1, ronco(d, 70, e, 9))), 1.2, .18)


@som('goku/mini_suga', -14)
def _():
    # .2 s afundando: o po e puxado para dentro dela
    d = .22
    return sala(mix(d, (0, 0, src('lento_sai', 1.3, .55, 2.2, fi=.02, fo=.01)), (0, 0, src(616335, 0, .6, 1.4, rev=True, fo=.01)), (0, 0, leva(222521, 3, d, 1, [(0, .3), (d, 1)]))), 1, .2)


@som('goku/mini_estoura', -8.4)
def _():
    # a coluna de luz sobe 14 blocos
    m = mix(3.2, (0, 2, src('exp2', 0, 2.5, .8, fo=1.6)), (0, 2, src(721072, .1, 4, .85, fo=2.4)), (0, 7, grave(2.6, 38, 3.2, 3.6, .05)), (.02, 0, leva(361487, 15, 2.2, .9, [(0, .3), (.12, 1), (2.2, 0)])), (.02, -6, src(616335, 0, 4, 1, fo=2.4)), (.03, -8, coro(2.4, (220, 329.6, 440), [(0, .3), (.1, 1), (2.4, 0)])), *pedras(1.8, 9, -10, .2))
    return sala(reforca(m, 2.8, bate=[0]), 2.1, .23)


# ==================================================================================================== VEGETA

def estala(d, env, sp=1.0, a=0):
    """A eletricidade dele: tesla de verdade, dois arcos por cima um do outro."""
    x, y = leva(675760, 2 + a, d, sp, env), leva(871766, .5 + .6 * a, d, .8 * sp, env)
    n = min(len(x), len(y))
    return x[:n] + .5 * y[:n]


@som('vegeta/zenkai', -10.5)
def _():
    # quase morto, o sangue ferve: um raio por dentro e o coracao dispara
    m = mix(2.4, (0, 1, src('raio2', 0, 1.5, .8)), (0, 1, src('fogo3', 0, 3, .8, fo=1.6)), (0, 3, grave(2, 40, 3, 3.6, .07)), (.02, -4, estala(1.8, [(0, 1), (.4, .6), (1.8, 0)], .9)), (.35, 1, src(588575, 0, .8, 1)), (.75, 1, src(588575, 0, .8, 1.1)), (1.1, 0, src(588575, 0, .8, 1.2)), (0, -1, src(410343, .8, 2.4, .55, fo=1.4)))
    return sala(reforca(m, 2.2, bate=[0]), 1.4, .18)


@serie('vegeta/raj_tiro', -16.5, 5)
def _(k):
    # dez por segundo: curto, seco e nunca igual ao anterior
    v = [1, 1.12, .92, 1.06, .97][k]
    a = [('canhao1', 0), ('shotgun', 0), ('pistola_raio', .0), (881368, 0), ('canhao2', 0)][k]
    return sala(mix(.26, (0, 0, src(a[0], a[1], .4, 1.7 * v, fo=.25)), (0, -2, src(805189, .8 + .7 * k, .3, .8 * v, fo=.2)), (0, -1, boom(.22, 240, 85, 24, 15, 3)), (0, -4, src(539972, 0, .3, 1.5 * v))), .5, .12)


@serie('vegeta/raj_bate', -14.5, 5)
def _(k):
    # cada bola estoura onde bate
    v = [1, .9, 1.1, .95, 1.05][k]
    a = [('exp2', 0), (251759, .06), ('exp3', 0), (876006, 0), ('fogo1', 0)][k]
    return sala(mix(.65, (0, 0, src(a[0], a[1], 1.1, 1.35 * v, fo=.7)), (0, 0, boom(.4, 170, 52, 15, 8, 3)), (.01, -3, src([703248, 711657, 321477, 105287, 385938][k], .02, .6, 1.1 * v, fo=.4)), (0, -6, src(805189, 1 + .6 * k, .35, .7, fo=.25))), .9, .16)


@som('vegeta/bb_carga', -13)
def _():
    # a palma aberta: .8 s de carga bruta, a eletricidade fechando num ponto so
    d = .82
    e = [(0, .3), (d, 1)]
    return sala(mix(d, (0, 0, estala(d, e, 1)), (0, 1, leva(415962, 3, d, .9, e)), (0, 1, ronco(d, [(0, 50), (d, 95)], e, [(0, 14), (d, 34)])), (0, 0, src('manto', 0, .4, 1)), (0, 0, leva('carga', .4, d, 1.1, e))), .8, .14)


@som('vegeta/bb_solta', -10.8)
def _():
    m = mix(1.2, (0, 2, src('canhao2', 0, 1.8, .95, fo=1)), (0, 1, src(876002, 0, 1.6, .9, fo=1)), (0, 2, grave(1, 50, 3.2, 3.5, .07)), (0, -1, src('raio1', .05, 1, 1)), (.02, -1, src('missil', 0, 1.2, 1.4, fo=.8)))
    return sala(reforca(m, 1.8, bate=[0]), 1.2, .17)


@som('vegeta/bb_estoura', -8)
def _():
    m = mix(4.6, (0, 3, src(132929, .02, 5, .8, fo=3)), (0, 2, src('exp4', 0, 4, .75, fo=2.4)), (0, 5, grave(3.6, 34, 3.4, 3.8, .05)), (.01, 0, src(415962, 9, 2, .7, fo=1.4)), (.05, 1, src(273718, 41, 4, .8, fo=2.4)), (.2, 0, src(845932, .2, 5, .9, fo=3)), *pedras(3.2, 16, -9, .3))
    return sala(reforca(m, 3.8, bate=[0]), 2.3, .22)


@som('vegeta/gg_carga', -14.5)
def _():
    # punhos do lado do corpo: um motor roxo que so sobe
    d = 3.3
    e = [(0, .2), (.6, .55), (2, 1), (d, .9)]
    return sala(mix(d, (0, -2, estala(d, e, .8, 3)), (0, 0, leva(361250, .1, d, .8, e)), (0, 1, ronco(d, [(0, 44), (2, 74), (d, 78)], e, [(0, 10), (2, 24), (d, 26)])), (0, 0, leva('ki_disputa', 3, d, .8, e, hi=4500)), (0, -2, leva(415962, 5, d, .7, e))), 1.1, .17)


@som('vegeta/gg_solta_p', -11.5)
def _():
    m = mix(1.0, (0, 1, src('canhao1', 0, 1.4, 1.1, fo=.9)), (0, 0, src('raio1', .05, .9, 1.15)), (0, 1, grave(.8, 58, 3, 3.3, .08)), (0, -2, src(369516, .3, 1.2, 1.2, fo=.8)))
    return sala(reforca(m, 1.2, bate=[0]), 1, .16)


@som('vegeta/gg_solta', -9.4)
def _():
    m = mix(1.8, (0, 2, src('canhao2', 0, 2.6, .8, fo=1.5)), (0, 1, src('raio2', 0, 1.4, .8)), (0, 3, grave(1.5, 42, 3.2, 3.6, .06)), (0, 0, src(369516, .2, 2, .8, fo=1.2)), (.02, 0, src('explosao', 1.18, 2.4, 1, fo=1.6)), (0, -3, estala(1.2, [(0, 1), (1.2, 0)], .8, 5)))
    return sala(reforca(m, 2.2, bate=[0]), 1.5, .18)


@som('vegeta/gg_feixe', -13)
def _():
    d = 2.0
    e = firme(d, .05, .4)
    return sala(mix(d, (0, 0, leva(490166, 2, d, .9, e)), (0, -2, estala(d, e, .75, 6)), (0, 1, leva('ki_disputa', 12, d, .75, e)), (0, 1, ronco(d, 58, e, 23)), (0, -2, leva(415962, 7, d, .8, e))), 1, .15)


@som('vegeta/gg_fim', -8.6)
def _():
    m = mix(3.0, (0, 3, src('explosao', 1.18, 4, .85, fo=2.4)), (0, 1, src(876002, 0, 3, .75, fo=1.8)), (0, 4, grave(2.6, 38, 3.3, 3.7, .05)), (.01, -1, src('raio4', 0, 2.6, .85, fo=1.4)), (.06, 0, src(711657, 0, 1.8, .8, fo=1)), *pedras(2, 11, -10, .2))
    return sala(reforca(m, 2.8, bate=[0]), 1.9, .2)


@som('vegeta/ip_avanca', -14.5)
def _():
    return sala(mix(.55, (0, 1, src('soco_ar1', .02, .7, .9)), (0, 0, src('joga1', 0, .7, 1.2, fo=.4)), (0, -5, estala(.35, [(0, 1), (.35, 0)], 1.1, 1)), (0, -1, src('passo', 0, .5, .9))), .7, .14)


@som('vegeta/ip_barriga', -10.5)
def _():
    m = mix(1.0, (0, 2, src('bate1', 0, .9, .8)), (0, 1, src('chute3', .07, .8, .8)), (0, 1, src(766865, 0, .4, .7)), (0, 2, grave(.8, 50, 3, 3.4, .08)), (.02, -4, estala(.4, [(0, 1), (.4, 0)], 1, 4)))
    return sala(reforca(m, 1.6, bate=[0]), .9, .15)


@serie('vegeta/ip_soco', -12, 4)
def _(k):
    # a rajada de socos: cada um de um punho
    a, b = [('robo_a', 'soco2'), ('robo_b', 'bate5'), ('robo_c', 'soco3'), ('robo2', 'bate8')][k]
    v = [1, 1.08, .94, .86][k]
    return sala(reforca(mix(.5, (0, 1, src(a, 0, .7, v)), (0, 0, src(b, 0, .7, 1.1 * v)), (0, 0, boom(.3, 200, 64, 19, 11, 3)), (0, -7, src(805189, .5 + k, .25, .9, fo=.2))), .8), .6, .13)


@som('vegeta/ip_sobe', -10)
def _():
    # o gancho: levanta do chao e o corpo sai voando
    m = mix(1.3, (0, 2, src('socao', 0, 1.2, .85)), (0, 1, src('bate6', 0, 1, .8)), (0, 2, grave(1, 48, 3, 3.5, .07)), (.1, 0, src('joga2', .1, 1.4, 1.2, fo=.9)), (.1, 0, leva(361487, 17, .9, 1.4, [(0, .2), (.08, 1), (.9, 0)])))
    return sala(reforca(m, 1.8, bate=[0]), 1, .16)


@som('vegeta/ip_some', -15.5)
def _():
    return sala(mix(.4, (0, 0, src('golpe3', .17, .35, 1.15)), (0, -2, src('choque2', 0, .5, 1.3, fo=.3)), (0, -3, src('warp', .12, .5, 1.1, fo=.3))), .6, .15)


@som('vegeta/ip_martelo', -9.4)
def _():
    # os dois punhos juntos de cima para baixo
    m = mix(1.3, (0, 2, src('bate7', 0, 1.1, .7)), (0, 2, src('chute_m', .02, .5, .7)), (0, 3, grave(1.1, 42, 3.4, 3.6, .07)), (0, 0, src(785927, .05, 1.6, 1.2, fo=1)), (.1, 0, src('soco_lento1', .1, 1.3, 1, fo=.8)))
    return sala(reforca(m, 2.2, bate=[0]), 1.1, .17)


@som('vegeta/ip_cai', -15)
def _():
    # o mergulho (some quando os dois chegam no chao)
    d = 2.0
    e = [(0, .4), (.5, 1), (d - .3, 1), (d, 0)]
    return sala(mix(d, (0, 1, leva(361487, 14, d, 1.4, e)), (0, 0, leva('voo', 14, d, 1.4, e)), (0, -1, leva(222521, 2, d, 1.3, e))), .8, .14)


@som('vegeta/ip_chao', -8.8)
def _():
    m = mix(2.2, (0, 2, src(512243, .36, 1.8, .8, fo=1.2)), (0, 2, src('robo', 0, 1.7, .6)), (0, 4, grave(1.8, 38, 3.4, 3.7, .06)), (.01, 1, src(522099, 0, 1.2, .8)), (.06, 0, src('casa1', 0, 2, .85, fo=1.2)), *pedras(1.6, 10, -9, .15))
    return sala(reforca(m, 2.6, bate=[0]), 1.6, .19)


@som('vegeta/ip_bola', -14)
def _():
    # .3 s com a palma na cara dele
    d = .75
    e = [(0, .3), (.3, 1), (d, 0)]
    return sala(mix(d, (0, 0, estala(d, e, 1.1, 7)), (0, 1, leva(415962, 6, d, 1.2, e)), (0, 0, ronco(d, [(0, 60), (.3, 110), (d, 110)], e, 30))), .7, .14)


@som('vegeta/ip_estoura', -8.4)
def _():
    m = mix(3.0, (0, 3, src('exp1', 0, 3.3, .85, fo=2)), (0, 2, src('shotgun', 0, 2, .6, fo=1.2)), (0, 4, grave(2.5, 40, 3.3, 3.7, .05)), (.01, -1, src('raio4', 0, 2.4, 1, fo=1.4)), (.05, 1, src(721600, .4, 3.4, 1, fo=2)), *pedras(2, 12, -9, .2))
    return sala(reforca(m, 2.8, bate=[0]), 1.8, .2)


@som('vegeta/ff_carga', -12.5)
def _():
    # os bracos abertos: a tempestade se arma em 4 s; aos 80 ticks as maos se juntam e tudo fecha; dispara em 4,5
    d = 4.55
    e = [(0, .12), (1.5, .4), (4, 1), (4.15, .75), (d, 1)]
    return sala(mix(d, (0, -1, estala(d, e, .85, 1)), (0, 1, leva(361250, 0, 3.6, .75, [(0, .3), (3.6, 1)])), (0, 1, ronco(d, [(0, 36), (4, 62), (d, 88)], e, [(0, 6), (4, 20), (d, 34)])), (0, 0, leva(415962, 1, d, .8, e)), (0, -1, leva(222521, 1, d, .9, e)), (0, -2, leva('ki_disputa', 1, d, .7, e)),
                    (.9, -4, src('raio1', .05, 1, .8)), (2.1, -2, src('choque1', 0, 1.2, .8)), (3.1, 0, src('raio2', 0, 1.4, .9)), (4, 2, src(561092, 0, .8, .7)), (4, 2, boom(.5, 140, 46, 12, 6, 3)), (4.02, -2, src('raio4', 0, .7, 1.1))), 1.3, .18)


@som('vegeta/ff_solta', -8)
def _():
    m = mix(2.8, (0, 3, src(840628, .3, 4, .75, fo=2.4)), (0, 2, src(814053, 0, 4, 1, fo=2.4)), (0, 5, grave(2.4, 34, 3.4, 3.9, .06)), (0, 1, src('canhao2', 0, 2.7, .6, fo=2)), (.02, 0, src(369516, .1, 3, .6, fo=2)), (.02, -2, estala(2, [(0, 1), (2, 0)], .7, 8)))
    return sala(reforca(m, 3.6, bate=[0]), 2, .2)


@som('vegeta/ff_feixe', -11.5)
def _():
    # tres segundos de feixe largo: um incendio com raio dentro
    d = 3.5
    e = firme(d, .1, .5)
    return sala(mix(d, (0, 1, leva(490166, 4, d, .65, e)), (0, 1, leva(494827, .2, d, .7, e)), (0, -2, estala(d, e, .65, 2)), (0, 1, leva('ki_disputa', 18, d, .6, e)), (0, 2, ronco(d, [(0, 50), (d, 44)], e, 17)), (0, 0, leva('tremor', 1, d, .9, e))), 1.3, .17)


@som('vegeta/ff_fim', -7.8)
def _():
    m = mix(5.8, (0, 3, src('grande2', 0, 5, .7, fo=3.4)), (0, 2, src(476225, 0, 8, 1.1, fo=5)), (0, 5, grave(4.6, 32, 3.5, 3.9, .05)), (.02, 0, src(721072, .1, 5, .7, fo=3)), (.35, 1, src('predio2', 0, 6, .9, fo=3.5)), (.3, 0, src(845932, .1, 6, .8, fo=3.5)), *pedras(4, 20, -9, .4))
    return sala(reforca(m, 4.4, bate=[0]), 2.6, .23)


@som('vegeta/ef_carga', -11.5)
def _():
    # a ultima carta: o corpo inteiro vira carga, 2,6 s; as batidas fecham de .8 s ate .15 s (codigo: primeira no tick 4)
    d = 2.62
    e = [(0, .2), (1.4, .55), (d, 1)]
    cam, t, passo = [], .2, 16
    while t < d - .05:
        q = t / d
        cam += [(t, -1 + 3 * q, src(588575, 0, .5, .8 + .5 * q)), (t, -1 + 2 * q, boom(.35, 110 + 60 * q, 44, 13, 8, 3))]
        t += max(3, passo) / 20
        passo -= 2.2
    return sala(mix(d, (0, -1, estala(d, e, .8, 4)), (0, 1, leva(386560, 20, d, .9, e)), (0, 1, ronco(d, [(0, 34), (d, 76)], e, [(0, 7), (d, 30)])), (0, 0, leva(222521, 2, d, .9, e)), (0, -1, leva(354182, 0, d, .55, e)), *cam), 1.3, .17)


@som('vegeta/ef_estoura', -7.4)
def _():
    # o clarao, o segundo estouro em .3 s, e a cupula queimando 3 s com uma onda a cada .9 s
    ondas = [(.95, 'exp3', .75), (1.85, 814054, .8), (2.75, 'exp4', .7)]
    m = mix(9.0, (0, 3, src(574412, 1.6, 8, .65, fo=5)), (0, 3, src(149966, 0, 4, .8, fo=3)), (0, 6, grave(5.5, 30, 3.6, 4, .05)), (.3, 3, src('grande1', 0, 8, .7, fo=5)), (.3, 4, grave(4, 34, 3, 3.8, .06)), *[(t, 1, src(i, 0, 4, v, fo=2.6)) for t, i, v in ondas], *[(t, 2, grave(2.4, 36, 2.6, 3.4, .06)) for t, _i, _v in ondas],
            (.1, 1, leva(386560, 30, 6, .7, [(0, .2), (.6, 1), (3.4, .8), (6, 0)])), (.2, 0, src('predio1', 1, 9, .9, fi=.4, fo=5)), (3.2, 0, src('penhasco', 1, 8, 1, fi=.4, fo=5)), *pedras(6, 30, -8, .6))
    return sala(reforca(m, 5, bate=[0, .3, .95, 1.85, 2.75], cai=7), 3, .26)


@som('vegeta/ef_pedra', -12)
def _():
    # o que sobra dele vira pedra
    d = 2.2
    return sala(mix(d, (0, 0, leva(844329, 5.4, d, .7, [(0, .3), (1, 1), (d, 0)])), (0, 0, leva(377484, 2, d, .55, [(0, .2), (1, 1), (d, 0)], hi=4500)), (.2, 0, src(222521, 3, 2, 1.1, fo=1.2)), (1.1, 1, boom(.8, 100, 38, 9, 4))), 1.4, .2)


@som('vegeta/ef_quebra', -11)
def _():
    m = mix(2.4, (0, 2, src(711657, 0, 2.2, .8, fo=1.4)), (0, 1, src('casa2', 0, 1.6, .8)), (0, 1, src(703248, 0, 3, .85, fo=1.8)), (0, 2, boom(.9, 130, 42, 10, 4, 3)), *pedras(1.7, 12, -7, .1))
    return sala(m, 1.4, .19)


# ==================================================================================================== FREEZA

def taca(d, env, sp=1.0, a=2):
    """O vidro cantando: a voz dele."""
    x, y = leva(396293, a, d, sp, env), leva(511458, 3 + a, d, sp, env)
    n = min(len(x), len(y))
    return x[:n] + .6 * y[:n]


@serie('freeza/raio', -13.5, 5)
def _(k):
    # um dedo, um fio de luz: estalo fino e curto, sem peso
    v = [1, 1.1, .93, 1.05, .97][k]
    return sala(mix(.42, (0, 0, src(577423, 0, .6, 1.45 * v, fo=.35)), (0, 0, src('pistola_raio', 0, .7, 1.5 * v, fo=.4)), (0, -1, src('choque1', .05, .6, 1.5 * v, fo=.4)), (0, 0, boom(.16, 420, 120, 34, 20, 2)), (0, -9, sino(.4, 1900 * v, 11, ((1, 1), (2.76, .3)), .004)), (.02, -4, src(881368, 0, .5, 1.5 * v, fo=.35))), .8, .17)


@som('freeza/raio_fim', -10.8)
def _():
    # o ultimo da rajada empurra
    m = mix(1.0, (0, 1, src(577423, 0, .9, .95, fo=.6)), (0, 1, src('pistola_raio', 0, 1.2, 1, fo=.7)), (0, 1, src('sniper', 1.4, 1.6, 1.1, fo=1)), (0, 2, grave(.8, 56, 3.2, 3.3, .08)), (0, -8, sino(.9, 1500, 5, ((1, 1), (2.76, .3)), .004)))
    return sala(reforca(m, 1.4, bate=[0]), 1.1, .18)


@som('freeza/tele_pega', -13)
def _():
    # a vontade dele fecha em volta do corpo
    m = mix(1.3, (0, 0, taca(1.2, [(0, .4), (.1, 1), (1.2, 0)], .5, 6)), (0, 0, src(378249, .2, 1.4, .8, fo=1)), (0, 2, boom(.9, 120, 38, 9, 3.4, 3)), (0, -1, src('soco_lento3', .4, 1.4, .8, fo=.9)), (0, -3, src(456814, .2, .9, .7, fo=.6)))
    return sala(m, 1.5, .25)


@som('freeza/tele_ronda', -16.5)
def _():
    # ate 3 s: o corpo preso range e o ar em volta canta fora do tom
    d = 3.6
    e = firme(d, .3, .6)
    return sala(mix(d, (0, 0, taca(d, e, .55, 4)), (0, 0, leva(378249, 1, d, .75, e)), (0, 0, ronco(d, 46, e, 3.1)), (0, -2, leva(657653, 0, d, .8, e)), (0, -6, leva(456814, .1, 2, .8, [(0, .3), (1, 1), (2, 0)]))), 1.5, .24)


@som('freeza/tele_parede', -10.6)
def _():
    m = mix(1.1, (0, 2, src('bate5', 0, 1, .75)), (0, 1, src(321477, 0, .9, .8)), (0, 2, grave(.9, 46, 3, 3.5, .08)), (0, 0, src('chute_l', .15, .9, .8)), (.02, -3, src(554597, 14, .7, .9, fo=.4)))
    return sala(reforca(m, 1.8, bate=[0]), 1.1, .17)


@serie('freeza/tele_fura', -12.5, 3)
def _(k):
    # atravessa a parede: os blocos cedem um a um
    i, a, v = [(711657, 0, 1), (703247, .02, 1.15), (554148, .05, 1.05)][k]
    return sala(mix(.9, (0, 1, src(i, a, 1.3, v, fo=.8)), (0, 0, src(385938, .14, .6, .9 * v)), (0, 0, boom(.5, 150, 48, 14, 7, 3)), *pedras(.6, 4, -8, .05)), .9, .16)


@serie('freeza/tele_arrasta', -16.5, 3)
def _(k):
    return sala(mix(.42, (0, 0, src(844329, 5.2 + .7 * k, .5, 1.1, fi=.04, fo=.25)), (0, 0, src(400858, 4.2 + 1.1 * k, .5, 1.1, fi=.04, fo=.25)), (0, -2, src(222521, 2 + k, .45, 1.3, fi=.03, fo=.25))), .7, .14)


@som('freeza/tele_esmaga', -8.9)
def _():
    m = mix(2.3, (0, 2, src(512243, 2.2, 1.6, .75, fo=1.1)), (0, 2, src('bate1', 0, 1, .55)), (0, 4, grave(1.9, 36, 3.4, 3.7, .06)), (.01, 1, src('casa2', 0, 1.6, .8, fo=1)), (.02, 0, src(558254, 0, 1, .75)), *pedras(1.7, 11, -9, .12))
    return sala(reforca(m, 2.6, bate=[0]), 1.7, .2)


@som('freeza/tele_solta', -16)
def _():
    d = .9
    return sala(mix(d, (0, 0, dobra(396293, 6, d, [(0, .6), (d, .25)], [(0, 1), (d, 0)])), (0, -1, src('golpe2', .12, .4, .75)), (0, -2, boom(.5, 90, 40, 9, 6))), 1.2, .22)


@som('freeza/bomba_prende', -12.5)
def _():
    m = mix(1.4, (0, 1, src('choque2', 0, 1, .7)), (0, 0, taca(1.3, [(0, .5), (.08, 1), (1.3, 0)], .65, 9)), (0, 2, boom(.9, 140, 42, 10, 3.6, 3)), (0, 0, src('soco_lento4', .2, 1.5, .8, fo=1)))
    return sala(m, 1.5, .24)


@som('freeza/bomba_sobe', -14.5)
def _():
    # ele sobe se debatendo; ate 2 s
    d = 2.5
    e = sobe(d, .3, solta=.4)
    return sala(mix(d, (0, 0, taca(d, e, .7, 5)), (0, 1, ronco(d, [(0, 42), (d, 66)], e, [(0, 4), (d, 12)])), (0, 0, leva(378249, 3, d, .9, e)), (0, -2, leva(361487, 6, d, .8, e, hi=3000)), (0, -3, leva(588575, 0, 1.9, .9, [(0, 1), (1.9, 1)]))), 1.6, .24)


@som('freeza/bomba_fecha', -12.5)
def _():
    # .45 s: a mao fecha e a luz enche o corpo por dentro
    d = .47
    e = [(0, .3), (d, 1)]
    return sala(mix(d, (0, 1, taca(d, e, 1.3, 8)), (0, 1, ronco(d, [(0, 60), (d, 130)], e, 28)), (0, 0, src('inversao', .3, .9, 1.9, fi=.05, fo=.01)), (0, -2, src(388307, 10, .5, .9))), .9, .18)


@som('freeza/bomba_estoura', -8.7)
def _():
    m = mix(3.2, (0, 2, src('exp3', 0, 4, .95, fo=2.4)), (0, 1, src('fogo3', 0, 3.3, .7, fo=2)), (0, 5, grave(2.6, 38, 3.3, 3.7, .05)), (0, -2, src(336425, 0, 2.6, .8, fo=1.6)), (.02, 0, leva(361487, 15, 2.2, .7, [(0, .3), (.1, 1), (2.2, 0)])), (0, -4, src(616335, 0, 3, .9, fo=2)))
    return sala(reforca(m, 2.8, bate=[0]), 2.2, .24)


@som('freeza/bomba_estoura_g', -7.8)
def _():
    # o fim do Kuririn: dois estouros, o segundo .25 s depois
    m = mix(5.4, (0, 3, src(814054, 0, 6, .7, fo=3.6)), (0, 2, src(574412, 1.6, 6, .8, fo=3.6)), (0, 5, grave(4, 34, 3.4, 3.8, .05)), (0, -3, src(336425, 0, 3, .6, fo=2)), (.25, 3, src(273718, 41, 4.4, .75, fo=3)), (.25, 3, grave(3, 40, 2.8, 3.7, .06)), (.05, 0, leva(361487, 3, 4, .5, [(0, .3), (.4, 1), (4, 0)])))
    return sala(reforca(m, 4, bate=[0, .25]), 2.8, .26)


def serra(d, env, sp=1.0, i=94165, a=.5):
    """Um disco de energia girando: moeda no marmore, afinada para baixo, com um zumbido por dentro."""
    x = leva(i, a, d, sp, env)
    return x + .5 * ronco(d, 92 * sp, env, 31)[:len(x)]


@som('freeza/disco_forma', -15)
def _():
    d = 1.6
    e = [(0, .2), (1.1, 1), (d, .3)]
    return sala(mix(d, (0, 0, dobra(94165, .3, d, [(0, .5), (1.1, 1.3), (d, 1.3)], e)), (0, 0, taca(d, e, 1.1, 3)), (0, -3, leva(195063, 3, d, .7, e)), (0, -2, ronco(d, [(0, 70), (1.1, 120), (d, 120)], e, 28))), 1.2, .18)


@som('freeza/disco_lanca', -12.5)
def _():
    return sala(mix(.9, (0, 1, src('golpe2', .12, .4, .9)), (0, 0, src(592023, 2.1, .9, 1.2, fo=.6)), (0, 0, src('reflexo', .1, .8, .9, fo=.5)), (0, 0, boom(.4, 170, 60, 14, 8))), 1, .17)


@som('freeza/disco_voo', -16)
def _():
    # vai, faz a curva e volta: ate 12 s, some quando ele some
    d = 12
    e = [(0, .3), (.4, 1), (d - 1, 1), (d, 0)]
    n = int(g.SR * d)
    gira = 1 - .35 * (.5 + .5 * g.np.sin(2 * g.np.pi * 5.5 * g.T(d)))
    x = mix(d, (0, 0, leva(675760, 0, d, .9, e)), (0, 1, leva(485743, .9, 3.6, 1.1, [(0, 0), (.4, 1), (3, 1), (3.6, 0)])), (3, 1, leva(485743, .9, 3.6, 1.12, [(0, 0), (.6, 1), (3, 1), (3.6, 0)])), (6, 1, leva(485743, .9, 3.6, 1.08, [(0, 0), (.6, 1), (3, 1), (3.6, 0)])), (9, 1, leva(485743, .9, 3, 1.1, [(0, 0), (.6, 1), (3, 0)])), (0, 0, taca(d, e, 1.2, 1)), (0, 0, ronco(d, 98, e, 29)))
    x[:n] *= gira[:len(x)]
    return sala(x, 1, .15)


@som('freeza/disco_volta', -13.5)
def _():
    return sala(mix(.9, (0, 1, src(846415, 5.1, .9, .9, fo=.6)), (0, 0, src('golpe3', .17, .4, .8)), (0, -2, src('reflexo', .1, .9, .7, fo=.6))), 1.1, .19)


@serie('freeza/disco_corta', -11, 3)
def _(k):
    i, a = [('corta', 0), (504615, .13), (522168, 0)][k]
    v = [1, .92, 1.08][k]
    return sala(reforca(mix(.9, (0, 1, src(i, a, .8, v, fo=.5)), (0, 0, src('espada5', .06, .8, 1.1 * v, fo=.5)), (0, 1, boom(.5, 190, 54, 15, 7, 3)), (0, -3, src(195063, 5 + k, .4, 1.1 * v, fi=.01, fo=.25))), 1), .9, .16)


@serie('freeza/disco_pedra', -15, 3)
def _(k):
    # serra o bloco no caminho
    return sala(mix(.5, (0, 0, src(195063, 6 + 1.3 * k, .5, .8, fi=.01, fo=.3)), (0, 0, src([703248, 332059, 554148][k], .02, .6, 1.2, fo=.35)), (0, -2, src(385938, .14, .4, 1))), .7, .14)


@som('freeza/disco_pop', -10.6)
def _():
    m = mix(1.4, (0, 1, src('exp2', 0, 2.2, 1.1, fo=1.2)), (0, 0, src('vidro', 0, 1.2, .8)), (0, 2, grave(1.1, 50, 3, 3.4, .07)), (0, -2, src(485743, 2, .8, .7, fo=.6)))
    return sala(reforca(m, 1.6, bate=[0]), 1.2, .18)


@som('freeza/nova_carga', -11.5)
def _():
    # o sol na ponta do dedo: 5,5 s, do zumbido de um inseto ate o ronco de uma estrela
    d = 5.55
    e = [(0, .08), (1.2, .3), (d - .2, 1), (d, .9)]
    return sala(mix(d, (0, 1, leva(386560, 10, d, .8, e)), (0, 1, leva(474849, 2, d, .7, e)), (0, 2, ronco(d, [(0, 60), (1.5, 38), (d, 48)], e, [(0, 12), (d, 6)])), (0, -2, taca(d, [(0, .5), (1.5, .6), (d, .8)], .6, 2)), (0, 0, leva(710561, 8, d, .9, e)), (0, -2, leva(141139, 3, d, .8, e))), 2, .22)


@som('freeza/nova_lanca', -10)
def _():
    # um dedo para a frente, sem pressa
    m = mix(2.6, (0, 2, src('bigpush', 3, 3.8, .85, fo=2.2)), (0, 1, src('fogo3', 0, 3.3, .65, fo=2)), (0, 3, grave(2.2, 32, 2.2, 3.4, .09)), (0, -3, src(616335, 0, 3, .5, fo=2)))
    return sala(reforca(m, 2.4, bate=[0]), 2, .23)


@som('freeza/nova_voo', -12)
def _():
    d = 9.2
    e = [(0, .3), (1.2, 1), (d - 1.2, 1), (d, 0)]
    return sala(mix(d, (0, 1, leva(386560, 25, d, .7, e)), (0, 1, leva(474849, 5, d, .65, e)), (0, 2, ronco(d, 38, e, 5)), (0, 0, leva('voo', 3, d, .7, e)), (0, -5, taca(d, e, .5, 1))), 1.8, .2)


@som('freeza/nova_estoura', -7.4)
def _():
    # a cupula de 36 blocos: o choque, dois estouros em .25 e .45, e os tremores do chao em .9 e 1,7 s com o fogo por cima
    m = mix(9.4, (0, 3, src(273718, 41, 6, .6, fo=4)), (0, 3, src(476225, 0, 12, .8, fo=7)), (0, 6, grave(5, 29, 3.6, 4, .05)), (.25, 3, src('grande2', 0, 5, .6, fo=4)), (.45, 2, src('predio2', 0, 6.3, .75, fo=4)), (.9, 3, src('terra2', .2, 4.7, .6, fo=3.4)), (.9, 4, grave(3, 34, 2.6, 3.6, .06)), (1.7, 2, src('penhasco', 0, 9, .9, fo=5)), (1.7, 3, grave(3, 31, 2.6, 3.6, .06)),
            (.1, 2, leva(386560, 40, 8, .6, [(0, .2), (.8, 1), (5, .8), (8, 0)])), (.3, 1, leva(474849, 1, 7.5, .6, [(0, 0), (1, 1), (5, .8), (7.5, 0)])), *pedras(6, 30, -8, .5))
    return sala(reforca(m, 5, bate=[0, .25, .45, .9, 1.7], cai=7), 3, .26)


# ==================================================================================================== PICCOLO

@som('piccolo/mas_carga', -14)
def _():
    # as duas maos na testa: 1,05 s de fogo se juntando
    d = 1.07
    e = [(0, .2), (.9, 1), (d, 1)]
    return sala(mix(d, (0, 1, leva(490166, 1, d, 1.1, e, lo=90)), (0, 0, ronco(d, [(0, 60), (d, 100)], e, [(0, 9), (d, 20)])), (0, 0, leva(563138, 1, d, 1.1, e)), (0, -1, src('manto', 0, .5, .9)), (0, -3, leva(531421, 1, d, .6, e))), .9, .16)


@som('piccolo/mas_solta', -9.8)
def _():
    m = mix(1.5, (0, 2, src('sopro_dragao', .25, 2.4, 1.1, fo=1.4)), (0, 1, src(398213, 0, 1.4, .8)), (0, 3, grave(1.3, 48, 3, 3.5, .07)), (0, 0, src(561092, 0, .8, .7)), (.01, 0, src(186932, 1, 2, 1.1, fo=1.2)))
    return sala(reforca(m, 2, bate=[0]), 1.3, .18)


@som('piccolo/mas_feixe', -13)
def _():
    d = 1.8
    e = firme(d, .06, .4)
    return sala(mix(d, (0, 1, leva(490166, 6, d, 1, e)), (0, 0, leva(563138, 4, d, .85, e)), (0, 1, ronco(d, 60, e, 15)), (0, -1, leva(577880, 4, d, 1.2, e))), 1, .16)


@som('piccolo/mas_fim', -8.6)
def _():
    m = mix(3.2, (0, 3, src(186932, .9, 3.3, .75, fo=2)), (0, 1, src('exp4', 0, 4, .85, fo=2.4)), (0, 4, grave(2.7, 38, 3.3, 3.7, .05)), (.04, 1, src('casa1', 0, 2, .7, fo=1.4)), (.05, 0, src('terra1', .3, 3, .8, fo=1.8)), *pedras(2.2, 13, -9, .2))
    return sala(reforca(m, 2.8, bate=[0]), 1.9, .21)


@som('piccolo/braco_estica', -14)
def _():
    # .55 s: o braco sai do ombro e cresce 17 blocos
    d = .66
    return sala(mix(d, (0, 1, dobra(107783, .05, d, [(0, .7), (d, 1.2)], [(0, .5), (.45, 1), (d, .3)])), (0, 0, dobra(731645, 2.98, d, [(0, .6), (d, 1.1)], [(0, .4), (.45, 1), (d, .2)])), (0, 0, src('soco_ar1', .02, .7, .8)), (0, -2, src(536187, 1.2, .7, .9, fo=.4)), (0, 0, boom(.3, 130, 50, 12, 9))), .8, .15)


@som('piccolo/braco_pega', -12.5)
def _():
    return sala(reforca(mix(.6, (0, 1, src('soco2', 0, .6, .95)), (0, 0, src('manto', 0, .5, .8)), (0, 1, boom(.35, 170, 60, 16, 9, 3)), (.02, -1, src(388307, 6, .5, .9, fo=.3))), 1), .8, .15)


@som('piccolo/braco_puxa', -14)
def _():
    # .5 s voltando com ele na mao
    d = .56
    return sala(mix(d, (0, 1, dobra(107782, .6, d, [(0, .8), (d, 1.9)], [(0, .4), (.4, 1), (d, .4)])), (0, 0, leva(361487, 14, d, 1.4, [(0, .3), (.45, 1), (d, 0)])), (0, -2, src(676001, 6, .6, .9, fo=.2))), .7, .14)


@som('piccolo/braco_volta', -16)
def _():
    d = .5
    return sala(mix(d, (0, 0, dobra(731645, 5.9, d, [(0, .9), (d, 1.8)], [(0, .5), (.35, 1), (d, .1)])), (.38, 0, src(689246, 0, .3, 1.1))), .7, .14)


@som('piccolo/joelho', -9.5)
def _():
    m = mix(1.2, (0, 2, src('chutao', 0, 1.1, .7)), (0, 2, src('bate4', 0, 1.1, .7)), (0, 3, grave(1, 44, 3.2, 3.6, .07)), (.01, 0, src(504626, .15, 1, .85, fo=.6)), (.02, -3, src(574752, .05, .5, .8)))
    return sala(reforca(m, 2, bate=[0]), 1, .16)


@serie('piccolo/cerca_pisca', -15, 3)
def _(k):
    # corre rapido demais para ver: a capa estala
    v = [1, .9, 1.1][k]
    return sala(mix(.5, (0, 1, src('asa', .02, .6, 1.3 * v, fo=.3)), (0, 0, src('manto', 0, .5, 1.2 * v)), (0, -2, src(['golpe2', 'golpe1', 'golpe3'][k], [.12, .08, .17][k], .4, .9 * v))), .7, .15)


@serie('piccolo/cerca_bola', -14.5, 5)
def _(k):
    # vinte bolas, uma por mao
    v = [1, 1.1, .92, 1.05, .96][k]
    a = [('fogo1', 0), (539972, 0), ('joga1', .02), (260554, .12), (739487, 0)][k]
    return sala(mix(.42, (0, 1, src(a[0], a[1], .6, 1.35 * v, fo=.35)), (0, 0, boom(.26, 200, 76, 20, 12, 3)), (0, -2, src('soco_ar1', .02, .35, 1.2 * v)), (0, -5, src(531421, .5 + .7 * k, .3, .7, fo=.2))), .6, .14)


@som('piccolo/cerca_ronda', -17)
def _():
    # as bolas paradas em volta dele esperando a ordem: ate 7 s
    d = 7.4
    e = [(0, 0), (1.5, 1), (d - 1, 1), (d, 0)]
    return sala(mix(d, (0, 1, leva(563138, .5, d, .9, e, hi=2500)), (0, 1, ronco(d, 55, e, 4.4)), (0, 0, ronco(d, 73, e, 6.1)), (0, 0, leva(577880, 0, d, .9, e)), (0, -4, leva(396293, 5, d, .6, e))), 1.3, .19)


@som('piccolo/cerca_fecha', -12)
def _():
    # os bracos abrem e as vinte partem para dentro: .4 s
    d = .6
    e = [(0, .3), (.4, 1), (d, .3)]
    return sala(mix(d, (0, 1, leva('joga2', .1, d, 1.8, e)), (0, 1, leva(361487, 13, d, 1.5, e)), (0, 0, leva(490166, 3, d, 1.3, e)), (0, 0, src('manto', 0, .5, .75)), (0, 1, boom(.4, 110, 50, 10, 6))), .8, .15)


@som('piccolo/cerca_estoura', -8)
def _():
    # vinte estouros quase juntos viram um so
    cam = [(.05 * k + .02 * R(), 1 - .7 * k, src([251759, 'exp2', 876006, 'exp3', 'fogo1', 'canhao1'][k], .0 if k else .06, 1.6, .85 + .25 * R(), fo=1)) for k in range(6)]
    m = mix(4.4, (0, 3, src('exp1', 0, 3.3, .65, fo=2.4)), (0, 5, grave(3.6, 34, 3.4, 3.8, .05)), *cam, (.1, 1, src(721600, .4, 5, .8, fo=3)), (.1, 0, src('racha', 0, 4, .75, fo=2.4)), *pedras(3.2, 17, -9, .3))
    return sala(reforca(m, 3.6, bate=[0]), 2.2, .22)


@som('piccolo/capa', -15)
def _():
    # a capa e o turbante saem
    return sala(mix(.7, (0, 1, src('manto', 0, .8, .75)), (.03, 0, src('asa', .02, .7, .85, fo=.4)), (0, 0, src(719005, 5.2, .5, .8, fi=.02, fo=.3))), .8, .15)


@serie('piccolo/peso', -10.4, 2)
def _(k):
    # e caem com o peso de um cofre
    v = [.8, 1][k]
    m = mix(1.3, (0, 2, src(['robo', 244983][k], 0, 1.3, .75 * v, fo=.8)), (0, 2, src(['cai', 558254][k], [0, .02][k], .9, .8 * v)), (0, 2, grave(1, 42 + 6 * k, 3.2, 3.5, .07)), (.01, 0, src(522099, 0, .9, .9 * v)), *pedras(.8, 5, -9, .08))
    return sala(reforca(m, 1.8, bate=[0]), 1.1, .17)


@som('piccolo/mak_carga', -14)
def _():
    # dois dedos na testa: a broca comeca parada e acelera ate 2,7 s
    d = 3.4
    e = [(0, .2), (1, .55), (2.7, 1), (d, .8)]
    return sala(mix(d, (0, 0, dobra(195063, 1.2, d, [(0, .35), (2.7, 1), (d, 1)], e)), (0, 0, leva(531421, 0, d, .8, e, hi=6000)), (0, 1, ronco(d, [(0, 40), (2.7, 82), (d, 84)], e, [(0, 6), (2.7, 26), (d, 27)])), (0, 1, leva(222521, 1, d, 1, e)), (0, -1, leva(361487, 7, d, .8, e))), 1.1, .17)


@som('piccolo/mak_solta', -9)
def _():
    # a espiral: o tiro e a broca rasgando o ar em linha reta
    m = mix(1.8, (0, 2, src('sniper', 1.5, 2, .85, fo=1.4)), (0, 1, src(785927, 0, 2.6, 1.1, fo=1.6)), (0, 3, grave(1.4, 46, 3.2, 3.6, .06)), (.01, 0, leva(195063, 7, 1.2, 1.3, [(0, 1), (.4, .7), (1.2, 0)])), (.01, -1, leva(866995, 1, 1.4, 1.2, [(0, 1), (1.4, 0)])), (0, 0, src('raio1', .05, 1, .9)))
    return sala(reforca(m, 2.2, bate=[0]), 1.6, .19)


@som('piccolo/mak_fura', -10)
def _():
    m = mix(1.0, (0, 1, src(395373, .18, .7, .75, fo=.4)), (0, 1, src(522168, 0, .9, .8, fo=.5)), (0, 2, src('bate2', 0, .9, .75)), (0, 2, grave(.8, 50, 3, 3.5, .08)), (0, -2, leva(195063, 9, .5, 1, [(0, 1), (.5, 0)])))
    return sala(reforca(m, 1.6, bate=[0]), 1, .16)


@som('piccolo/mak_fim', -9)
def _():
    m = mix(2.8, (0, 2, src(876002, 0, 3, .8, fo=1.8)), (0, 2, src(554148, .05, 2.2, .75, fo=1.4)), (0, 4, grave(2.3, 38, 3.3, 3.7, .05)), (.05, 1, src(157804, .1, 2, .9, fo=1.4)), *pedras(2, 13, -8, .15))
    return sala(reforca(m, 2.6, bate=[0]), 1.9, .21)


# ==================================================================================================== KURIRIN

@som('kuririn/disco_forma', -15)
def _():
    # o Kienzan nasce na palma: aco fino pegando giro em .8 s
    d = 1.5
    e = [(0, .2), (.8, 1), (d, .2)]
    return sala(mix(d, (0, 1, dobra(402934, 3.6, d, [(0, .45), (.8, 1.35), (d, 1.4)], e)), (0, 0, src(846415, .05, 1.2, .8, fi=.1, fo=.7)), (0, 0, ronco(d, [(0, 80), (.8, 150), (d, 150)], e, 37))), 1.1, .17)


@som('kuririn/disco_lanca', -12)
def _():
    return sala(mix(.8, (0, 1, src('golpe1', .08, .4, .95)), (0, 1, src('saca', .1, 1, 1.1, fo=.6)), (0, 0, src('joga1', 0, .8, 1.2, fo=.5)), (0, 0, boom(.35, 190, 70, 16, 9))), .9, .16)


def voa_disco(d, v):
    e = [(0, .3), (.3, 1), (d - .5, 1), (d, 0)]
    cam, t = [], 0
    while t < d - .6:
        cam.append((t, 1, leva(402934, 3.6, min(2.1, d - t), 1.35 * v, [(0, 0 if t else 1), (.35, 1), (min(2.1, d - t) - .4, 1), (min(2.1, d - t), 0)])))
        t += 1.7
    x = mix(d, *cam, (0, 0, ronco(d, 140 * v, e, 41)), (0, -1, leva(361487, 9, d, 1.5, e)))
    gira = 1 - .4 * (.5 + .5 * g.np.sin(2 * g.np.pi * 9 * v * g.np.arange(len(x)) / g.SR))
    return sala(x * gira, .9, .15)


@som('kuririn/disco_voo', -16)
def _():
    return voa_disco(3.0, 1.0)


@som('kuririn/disco_guia', -15.5)
def _():
    # o grande, guiado pela mao dele: 4,5 s
    return voa_disco(4.9, .8)


@serie('kuririn/disco_corta', -11.2, 4)
def _(k):
    i, a = [('katana', .13), (504615, .13), ('corta', 0), (512785, .05)][k]
    v = [1.05, 1, .95, 1.1][k]
    return sala(reforca(mix(.8, (0, 1, src(i, a, .8, v, fo=.5)), (0, 1, src(524215, .1, .9, .9 * v, fo=.6)), (0, 1, boom(.45, 200, 60, 16, 8, 3)), (0, -2, src('faca', .06, .5, .95 * v))), .9), .9, .16)


@som('kuririn/disco_grande', -14)
def _():
    d = 2.0
    e = [(0, .2), (1.1, 1), (d, .2)]
    return sala(mix(d, (0, 1, dobra(485743, .9, d, [(0, .5), (1.1, 1.1), (d, 1.15)], e)), (0, 0, dobra(402934, 3.6, d, [(0, .35), (1.1, 1), (d, 1)], e)), (0, 1, ronco(d, [(0, 60), (1.1, 112), (d, 112)], e, 33)), (0, -1, leva(361487, 5, d, .9, e))), 1.2, .18)


@som('kuririn/sol_junta', -16)
def _():
    # maos no rosto: .45 s
    d = .47
    e = [(0, .2), (d, 1)]
    return sala(mix(d, (0, 0, src('manto', 0, .4, 1.2)), (0, 0, leva(396293, 3, d, 1.4, e)), (0, 0, ronco(d, [(0, 90), (d, 180)], e, 22))), .8, .16)


@som('kuririn/sol_clarao', -10)
def _():
    # o sol estoura na cara de todo mundo; depois so sobra o apito no ouvido
    m = mix(2.8, (0, 2, src(530486, .04, 1.7, 1.5, fo=1.2)), (0, 1, src('shotgun', 0, 1, 1.2, fo=.7)), (0, 1, src(421829, 0, 3, 2.2, fo=2)), (0, 0, coro(1.6, (440, 554.4, 659.3), [(0, 1), (1.6, 0)])), (0, 1, grave(1.2, 56, 3, 3.2, .07)), (0, 0, src('reflexo', .1, 1, .8, fo=.7)),
            (.1, -13, sino(2.7, 3100, .8, ((1, 1), (1.003, .7)), .001)))
    return sala(m, 2, .24)


@som('kuririn/sol_tonto', -19)
def _():
    # quem olhou: apito e coracao, uma vez
    d = 2.6
    return sala(mix(d, (0, -7, sino(d, 2900, .9, ((1, 1), (1.004, .8)), .001)), (0, 1, src(588575, 0, 1, .8)), (.95, 0, src(588575, 0, 1, .8)), (0, -2, leva(353147, .4, d - .3, 1, [(0, 0), (.5, 1), (d - .3, 0)]))), 1.2, .2)


@som('kuririn/chuva_sobe', -12)
def _():
    # a bola sai das maos e sobe 8 blocos em .25 s
    m = mix(1.0, (0, 1, src('missil', 0, 1.6, 1.25, fo=1)), (0, 1, src('fogo1', 0, .8, 1.1)), (0, 1, grave(.7, 60, 2.8, 3.2, .08)), (0, 0, leva(361487, 14, .8, 1.6, [(0, .4), (.1, 1), (.8, 0)])))
    return sala(reforca(m, 1.2, bate=[0]), 1, .17)


@som('kuririn/chuva_abre', -11)
def _():
    # la em cima ela se parte em catorze
    m = mix(1.5, (0, 1, src(876006, 0, 2.2, 1.3, fo=1.3)), (0, 0, src('raio1', .05, 1.1, 1.3)), (0, 1, grave(.9, 58, 3, 3.3, .07)), *[(.02 + .025 * i + .01 * R(), -5 + 3 * R(), src(['pistola_raio', 'ki_tiro'][i % 2], [0, .15][i % 2], .5, 1.5 + .6 * R(), fo=.35)) for i in range(9)])
    return sala(m, 1.5, .21)


@serie('kuririn/chuva_cai', -13.5, 5)
def _(k):
    v = [1, 1.12, .9, 1.06, .95][k]
    a = [('exp2', 0), (739487, 0), (876002, 0), ('exp1', 0), (251759, .06)][k]
    return sala(mix(.8, (0, 1, src(a[0], a[1], 1.2, 1.3 * v, fo=.8)), (0, 1, boom(.45, 170, 54, 15, 7, 3)), (.01, -1, src([711657, 703247, 321477, 554148, 105287][k], .02, .7, 1.15 * v, fo=.45))), 1, .17)


# ==================================================================================================== MESTRE KAME

@som('kame/bebe', -15.5)
def _():
    # um gole da cabaca e o corpo amolece
    return sala(mix(1.2, (0, 1, src(342233, .05, .55, 1)), (.5, 0, src(342233, 1.75, .5, 1.05)), (0, -2, src('passo', 0, .5, .8)), (.75, -1, src(536187, 6.2, .6, .9, fo=.4)), (.1, -4, src(184304, 9, .8, .8, fi=.05, fo=.4))), .7, .14)


@som('kame/soluco', -17)
def _():
    # o soluco e do couro da sandalia e da cabaca, nao da boca
    return sala(mix(.45, (0, 0, src(882264, 0, .4, .8)), (.02, -2, src(184304, 12, .35, 1.3, fo=.2)), (.1, -3, src(536187, 1.4, .3, 1.2, fo=.15))), .6, .15)


@serie('kame/tapa', -13, 4)
def _(k):
    # tapas de mao mole, cada um vindo de um lado
    v = [1, 1.1, .92, 1.04][k]
    a = [('slaps', 2.8), (561092, 0), ('soquinho', 0), (244568, 0)][k]
    return sala(mix(.5, (0, 1, src(a[0], a[1], .6, v, fo=.35)), (0, 0, src(['soco1', 'soco3', 'bate2', 'soco_m'][k], .03 if k == 0 else 0, .6, 1.15 * v)), (0, 0, boom(.26, 190, 70, 18, 12, 3)), (0, -3, src('manto', 0, .35, 1.3 * v))), .6, .14)


@som('kame/empurrao', -10)
def _():
    # o ultimo do bebado: as duas palmas
    m = mix(1.1, (0, 2, src('bate8', 0, 1, .8)), (0, 1, src(244568, 0, .9, .75)), (0, 2, grave(.9, 48, 3, 3.5, .07)), (.05, 0, src('joga1', .05, 1, 1, fo=.6)))
    return sala(reforca(m, 1.8, bate=[0]), 1, .16)


@som('kame/palma', -11.5)
def _():
    m = mix(.8, (0, 1, src('soco2', 0, .8, .85)), (0, 1, src(561092, 0, .6, .85)), (0, 1, grave(.6, 56, 3, 3.3, .08)), (0, -2, src('manto', 0, .4, 1)))
    return sala(reforca(m, 1.2), .8, .15)


@serie('kame/esquiva', -16, 3)
def _(k):
    # escorrega para o lado e o soco passa
    v = [1, 1.12, .9][k]
    return sala(mix(.45, (0, 1, src(['golpe2', 'golpe3', 'golpe1'][k], [.12, .17, .08][k], .4, .85 * v)), (.04, 1, src('manto', 0, .45, 1.1 * v)), (.1, -1, src('passo', .0, .35, 1.2 * v))), .6, .14)


@som('kame/infla', -10)
def _():
    # o velho vira um muro de musculo: tres trancos em .05, .4 e .75 s (codigo: ticks 1, 8 e 15)
    cam = []
    for i, t in enumerate((.05, .4, .75)):
        cam += [(t, 1 + .7 * i, src(['bate2', 'bate3', 'bate1'][i], 0, .9, .8 - .08 * i)), (t, 1 + i, grave(.9, 46 - 4 * i, 3, 3.5, .08)), (t, 0, src(536187, [1.2, 6, 8.1][i], .55, .75, fo=.3)), (t + .02, -2, src(565970, .08, .45, .7, fo=.25))]
    m = mix(2.2, *cam, (0, 0, leva(388307, 9, 1.4, .7, [(0, .3), (.8, 1), (1.4, 0)])), (0, 0, leva(204912, .5, 1.7, .8, [(0, .2), (.8, 1), (1.7, 0)])), (.75, 0, src('tremor', 1, 1.6, .9, fo=1)))
    return sala(reforca(m, 2, bate=[.05, .4, .75]), 1.1, .16)


@som('kame/pulsa', -16.5)
def _():
    return sala(mix(.8, (0, 1, src(588575, 0, .8, .8)), (0, 0, boom(.5, 90, 40, 10, 6, 3)), (.02, -1, src(388307, 12, .5, .8, fi=.03, fo=.3))), .7, .14)


@som('kame/max_carga', -12.8)
def _():
    # 1,3 s: a mesma agua do Goku, mas dentro de um corpo que range
    d = 1.32
    e = [(0, .3), (1.1, 1), (d, 1)]
    return sala(mix(d, (0, 0, leva(421829, .5, d, .55, e)), (0, 1, ronco(d, [(0, 40), (d, 66)], e, [(0, 7), (d, 18)])), (0, 1, leva(577880, 3, d, .8, e)), (0, -1, leva(361487, 2, d, .7, e)), (0, 0, leva(388307, 8, d, .6, e)), (0, 0, leva(222521, 2, d, .9, e))), 1.2, .18)


@som('kame/max_solta', -8.6)
def _():
    m = mix(2.2, (0, 2, src(814053, 0, 3.4, 1.1, fo=2)), (0, 2, src('canhao1', 0, 2.8, .7, fo=1.8)), (0, 4, grave(1.9, 36, 3.3, 3.7, .06)), (0, 0, src(573282, 0, 2.4, .7, fo=1.6)), (0, 0, src('sopro_dragao', .3, 2.4, .8, fo=1.6)))
    return sala(reforca(m, 2.8, bate=[0]), 1.7, .19)


@som('kame/max_feixe', -12)
def _():
    d = 2.7
    e = firme(d, .06, .5)
    return sala(mix(d, (0, 1, leva(494827, .3, d, .7, e)), (0, 0, leva(575804, 2.8, d, .7, e)), (0, 2, leva('tremor', 3, d, 1, e)), (0, 1, ronco(d, 44, e, 9)), (0, 0, leva(577880, 5, d, .9, e))), 1.2, .17)


@som('kame/max_fim', -8.3)
def _():
    m = mix(3.6, (0, 3, src('grande1', 0, 6, 1, fo=3)), (0, 1, src('explosao', 1.18, 3, .75, fo=2)), (0, 5, grave(3, 34, 3.4, 3.8, .05)), (.05, 1, src('terra2', .2, 4, .8, fo=2.4)), (.06, 0, src('casa1', 0, 2, .75, fo=1.4)), *pedras(2.6, 14, -9, .25))
    return sala(reforca(m, 3.2, bate=[0]), 2, .21)


@som('kame/choque_pega', -11.5)
def _():
    m = mix(1.0, (0, 2, src('raio1', .03, 1.1, 1.05)), (0, 1, src('choque1', 0, 1.1, .9)), (0, 1, grave(.7, 60, 3, 3.4, .08)), (0, -1, src(398274, .2, .9, .8, fo=.5)))
    return sala(reforca(m, 1.2, bate=[0]), .9, .15)


@som('kame/choque_ronda', -14.5)
def _():
    # 2 s de corrente passando pelo corpo dele
    d = 2.4
    e = firme(d, .05, .35)
    return sala(mix(d, (0, 0, leva(398274, .1, d, .8, e, hi=7000)), (0, 1, leva(415962, 4, d, .9, e)), (0, 1, ronco(d, 60, e, 30)), (0, -2, leva(531421, 1, d, .65, e)), *[(.1 + .3 * i + .1 * R(), -2, src(['choque1', 'choque2', 'raio1'][i % 3], .03, .4, .9 + .3 * R(), fo=.25)) for i in range(7)]), .8, .14)


@som('kame/choque_estoura', -9.4)
def _():
    m = mix(2.0, (0, 2, src(840628, .3, 3, 1.1, fo=1.8)), (0, 1, src('raio2', 0, 1.5, .75)), (0, 3, grave(1.6, 44, 3.2, 3.6, .06)), (0, 1, src('bate6', 0, 1, .7)), (.03, -3, leva(398274, 1, 1, .7, [(0, 1), (1, 0)])))
    return sala(reforca(m, 2, bate=[0]), 1.5, .18)


@som('kame/mafuba_pote', -14.5)
def _():
    # o pote de barro pousa no chao
    return sala(mix(.9, (0, 1, src(756421, .3, .4, .7, fo=.2)), (.03, 1, src(105287, .02, .8, .7, fo=.5)), (.03, 0, boom(.4, 150, 60, 14, 8)), (.03, -2, src(645349, .3, .4, .8, fo=.25))), .9, .17)


@som('kame/mafuba_vento', -11.5)
def _():
    # 3 s: a onda sai das maos (0), ergue o corpo (1,35), gira com ele e engole tudo para dentro do pote (de 2,15 a 2,95)
    d = 3.0
    e = [(0, .25), (.6, .7), (1.35, 1), (2.15, .9), (2.8, 1), (d, .1)]
    suga = [(0, 0), (2.1, 0), (2.8, 1), (d, .1)]
    return sala(mix(d, (0, 2, leva(675708, 3, d, .75, e)), (0, 1, dobra(361487, 3, d, [(0, .7), (1.35, 1), (2.15, 1.1), (d, 1.9)], e)), (0, 1, leva(567241, .2, d, 1.1, e)), (0, 0, coro(d, (98, 146.8, 196), [(0, .1), (1.35, .8), (2.8, 1), (d, .1)])), (0, 1, ronco(d, [(0, 40), (2.1, 52), (d, 120)], e, [(0, 5), (d, 16)])),
                    (0, 1, dobra(184304, 6, d, [(0, .5), (2.1, .6), (d, 1.5)], suga)), (0, 0, src('sopro_dragao', .2, 2, .9, fo=1.2))), 1.4, .2)


@som('kame/mafuba_tampa', -10.5)
def _():
    # a tampa bate e o sino do templo fecha a porta; o talisma cola em .4 s
    m = mix(3.2, (0, 2, src(717371, .02, .5, .75, fo=.3)), (0, 1, src(105287, .02, .8, .8, fo=.5)), (0, 2, grave(1.3, 48, 2.8, 3.3, .08)), (.03, 0, src(131348, 0, 6, .55, fo=3)), (.4, 1, src(561092, 0, .4, 1.2)), (.4, -1, src(397352, 0, 4, .9, fo=2.6)), (.42, -4, src(676626, .1, .3, 1.4, fo=.2)))
    return sala(m, 2, .24)


@som('kame/mafuba_quebra', -9)
def _():
    m = mix(2.4, (0, 2, src(221528, .33, 1.3, .7, fo=.9)), (0, 2, src(717371, 1.02, .6, .6, fo=.4)), (0, 2, src('exp2', 0, 2.4, .95, fo=1.6)), (0, 3, grave(1.8, 42, 3.2, 3.6, .06)), (.02, 0, src(711657, 0, 1.8, 1, fo=1.1)), (.02, 0, leva(675708, 9, 1.6, .8, [(0, 1), (1.6, 0)])), *pedras(1.5, 9, -8, .1, sp=1.3))
    return sala(reforca(m, 2.2, bate=[0]), 1.6, .2)


@som('kame/mafuba_apaga', -11)
def _():
    # a alma se apaga la dentro
    m = mix(3.4, (0, 1, src(397352, 0, 6, .6, fo=3.4)), (0, 1, grave(2.4, 36, 2.2, 3.2, .08)), (0, 0, leva(567241, 1, 2.4, .7, [(0, 1), (2.4, 0)])), (.1, -2, src(338344, 1.7, 2.6, .7, fi=.1, fo=1.6)))
    return sala(m, 2.4, .28)


# ====================================================================================================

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
