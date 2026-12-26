#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Gojo (sounds/gojo/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do Stark) + graves sintetizados. As ferramentas
sao as de gilgamesh_sounds.py (src, mix, sala, master...) e jinwoo_sounds.py (grave, reforca, leva, pedras).

Uso: python3 tools/sounds/gojo_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em gojo_fontes.md.

A Expansao (V) e a cutscene dela sao do Stark (dominio_*.ogg) e ficam como estao: este script nunca escreve nelas.
A voz de cada um: o Azul puxa, entao e taca de cristal esfregada, agua descendo pelo ralo e peso; o Vermelho empurra, entao e bobina
de Tesla, fogo e estouro seco; o Roxo e os dois ao mesmo tempo, mais uma tigela tibetana la embaixo. O Black Flash usa o som que o
Stark separou para ele. Cada estouro tem uma explosao diferente. Nada de chiado sintetico que sobe.
Grave reforcado no Black Flash, no Vermelho carregado, no Roxo e no Roxo irrestrito.
Os tempos sao os do codigo (ticks / 20). Todo som some aos poucos, menos os de EMENDA, seguidos na hora por outro.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from gilgamesh_sounds import boom, coro, mix, ronco, sala, sino, src
from jinwoo_sounds import grave, leva, pedras, reforca

SONS = {}
EMENDA = {'azul_carga', 'flash_lento', 'vermelho_carga', 'vermelho_prepara', 'roxo_forma', 'roxo_cresce', 'roxo_colide', 'roxo_nasce_gigante', 'vazio_sinal'}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


def cristal(d, env, sp=1.0, a=3.0):
    """A nota do Azul: dedo molhado na borda da taca, uma aguda e uma bem grave."""
    x = leva(511458, a, d, sp, env, fi=.05, fo=.25 * d)
    y = leva(217529, 4 + a, d, sp, env, fi=.05, fo=.25 * d)
    n = min(len(x), len(y))
    return .7 * x[:n] + y[:n]


def ralo(d, env, sp=.7, a=1.0):
    """Agua sendo puxada para dentro: a sucção do Azul."""
    x = leva(395245, a, d, sp, env, lo=90, hi=5200, fi=.05, fo=.25 * d)
    y = leva(184304, 12 + a, d, sp, env, lo=70, fi=.05, fo=.25 * d)
    n = min(len(x), len(y))
    return x[:n] + .9 * y[:n]


def tesla(d, env, sp=.7, a=1.0):
    """A energia do Vermelho: bobina de Tesla mais grave, estalando."""
    x = leva(675760, a, d, sp, env, lo=120, hi=6500, fi=.03, fo=.25 * d)
    y = leva(881275, .02, d, sp, env, fi=.02, fo=.25 * d) if d * sp < 2.4 else x
    n = min(len(x), len(y))
    return .7 * x[:n] + y[:n]


# ==================================================================================================== Z, Azul

@som('azul_junta', -16)
def _():
    # .3 s na mao ate decidir entre jogar e carregar
    return sala(mix(1.0, (0, 0, cristal(.9, [(0, .2), (.12, 1), (.9, 0)], 1.3)), (0, -3, ralo(.8, [(0, 0), (.15, 1), (.8, 0)], .9)), (0, -2, boom(.4, 90, 52, 9, 6)), (.02, -8, src(361704, .54, .9, 1.1))), 1.4, .24)


@som('azul_lanca', -14)
def _():
    return sala(mix(1.0, (0, 0, src('soco_lento3', .5, 1.0, 1.1, fo=.5)), (0, 0, src('chicote', .55, .7, .9, fo=.35)), (0, -1, boom(.5, 150, 48, 13, 6)), (0, -5, cristal(.8, [(0, 1), (.8, 0)], 1.2))), 1.1, .19)


@som('azul_suga', -14)
def _():
    # ate 6 s parado puxando quem esta perto; quem chama solta quando o Azul some
    d = 6.0
    e = [(0, .5), (.25, 1), (3, .8), (5.6, 1), (d, .6)]
    return sala(mix(d, (0, 0, src('reflexo', .1, .9, .6)), (0, 0, boom(.7, 130, 42, 10, 4)), (0, 0, ralo(d, e, .62)), (0, -3, cristal(d, e, .9)), (0, -3, ronco(d, 46, e, 5)), (0, -7, leva(568574, 2, d, .8, e))), 1.6, .22)


@som('azul_some', -15)
def _():
    return sala(mix(1.2, (0, 0, src(529300, 1.15, 1.2, 1.0, fo=.6)), (0, -3, cristal(1.0, [(0, 1), (.15, .6), (1, 0)], 1.5)), (.05, -3, src('gelo1', .3, .9, 1.2, fo=.5)), (0, -2, boom(.4, 110, 50, 12, 7))), 1.6, .26)


@som('azul_carga', -13)
def _():
    # 2 s crescendo entre as maos, depois segue o azul_gira
    d = 2.1
    e = [(0, .15), (.8, .45), (2, 1), (d, .9)]
    return sala(mix(d, (0, 0, ralo(d, e, .72, 3)), (0, -1, cristal(d, e, 1.0, 5)), (0, -2, ronco(d, [(0, 34), (d, 58)], e, [(0, 4), (d, 12)])), (0, -4, leva('grav2', .1, d, 1.1, e)), (0, -7, leva(378249, .1, d, .8, e))), 1.4, .2)


@som('azul_solta', -12)
def _():
    # sai das maos ja enorme
    return sala(mix(2.0, (0, 1, boom(1.0, 130, 38, 9, 3, 3)), (0, 0, src('grav1', .03, 1.8, .8, fo=.8)), (0, -1, src('inversao', .6, 2.4, 1.2, fo=1.1)), (0, -2, src('soco_lento1', .05, 1.8, .8, fo=.8)), (0, -4, cristal(1.6, [(0, 1), (1.6, 0)], .85, 7))), 1.6, .22)


def gira(k):
    # o Azul la fora: um giro a cada .8 s, tocado de onde ele esta; um entra enquanto o outro sai
    v = [1, .92, 1.07, .97][k]
    d = 1.55
    e = [(0, 0), (.4, 1), (.85, .9), (d, 0)]
    return sala(mix(d, (0, 0, ralo(d, e, .68 * v, 2 + 1.3 * k)), (0, -2, cristal(d, e, .95, 2 + 3 * k)), (0, -1, ronco(d, 50 * v, e, 6)), (0, -5, leva(568574, 1 + 3 * k, d, .75, e))), 1.0, .16)


for _k in range(4):
    som(f'azul_gira_{_k + 1}', -14.5)(lambda k=_k: gira(k))


def esmaga(k):
    # blocos chegando no meio e virando po
    p = [lambda: src(711657, 0, .9, .9), lambda: src(512243, .3, .8, .9), lambda: src('casa2', 0, .8, .85), lambda: src(554148, .02, .8, .8)][k]()
    return sala(mix(.8, (0, 0, p), (0, -1, src('aperta', .4 + .6 * k, .4, .6)), (0, -2, boom(.35, 150, 54, 15, 9))), .8, .15)


for _k in range(4):
    som(f'azul_esmaga_{_k + 1}', -15.5)(lambda k=_k: esmaga(k))


def engole(k):
    # o chao saindo em pedacos para dentro dele
    return sala(mix(1.1, (0, 0, leva([222521, 655368][k], [1.5, 2.1][k], 1.1, .9, [(0, .6), (.3, 1), (1.1, 0)], fo=.4)), (0, -2, leva('terra2', .3 + k, 1.0, 1.1, [(0, .4), (.4, 1), (1, 0)], fo=.4)), (.1, -5, ralo(.9, [(0, .3), (.4, 1), (.9, 0)], .6))), .9, .15)


for _k in range(2):
    som(f'azul_engole_{_k + 1}', -16)(lambda k=_k: engole(k))


@som('azul_implode', -10)
def _():
    # fecha em si mesmo, um respiro, e o estrondo de tudo que estava la dentro
    m = mix(3.4, (0, 0, src('esfera', .3, 1.2, 1.1, fo=.4)), (0, 0, src(332059, .02, .9, .7)), (0, 3, grave(2.6, 38, 3, 3.4, .06)), (.02, 0, src('grande2', 0, 3.6, 1, fo=1.8)), (.03, -2, src('vidro', 0, 1.2, .7)), (.05, -4, cristal(2.4, [(0, 1), (.5, .4), (2.4, 0)], .7, 9)),
            *pedras(1.5, 8, -11, .3))
    return sala(reforca(m, 3.5, bate=[0]), 2.0, .23)


@som('azul_para', -15)
def _():
    return sala(mix(.9, (0, 0, src('reflexo', .1, .8, .75)), (0, 0, boom(.4, 130, 54, 13, 7)), (0, -3, cristal(.8, [(0, 1), (.8, 0)], 1.4))), 1.3, .22)


@som('azul_segue', -16)
def _():
    return sala(mix(.9, (0, 0, src('soco_lento4', .28, .9, 1.2, fo=.4)), (0, -2, ralo(.8, [(0, .4), (.2, 1), (.8, 0)], .9)), (0, -4, cristal(.7, [(0, .3), (.2, 1), (.7, 0)], 1.2))), 1, .18)


@som('azul_move', -18)
def _():
    # um passo da roda do mouse
    return sala(mix(.4, (0, 0, src('golpe2', .1, .4, .8)), (0, -5, cristal(.35, [(0, 1), (.35, 0)], 1.5))), .7, .14)


@som('azul_atira', -12)
def _():
    return sala(mix(1.6, (0, 1, src('joga2', 1.3, 1.4, 1.1, fo=.6)), (0, 1, boom(.8, 160, 42, 11, 4, 3)), (0, -1, src('chicote', .55, .8, .75, fo=.4)), (0, -2, src('bigpush', 4.6, 1.6, 1.2, fo=.8)), (0, -5, cristal(1.2, [(0, 1), (1.2, 0)], 1.1, 6))), 1.4, .19)


@som('azul_explode', -9.5)
def _():
    m = mix(3.6, (0, 1, src('exp4', 0, 3.6, .8, fo=1.8)), (0, 3, grave(2.6, 36, 3, 3.4, .06)), (0, 0, src('final', 0, 1.2, .8, fo=.5)), (0, -1, src(244238, .3, 1.2, .8, hi=8000)), (.03, -2, src('racha', .02, 3.4, .9, fo=1.5)), (.08, -5, ralo(2.4, [(0, 1), (2.4, 0)], .55, 4)), *pedras(1.8, 10, -10, .4))
    return sala(reforca(m, 4, bate=[0]), 2.0, .22)


@som('azul_orbita', -13)
def _():
    return sala(mix(1.8, (0, 0, src('grav2', .42, 2.0, 1, fo=.8)), (0, 0, boom(.7, 120, 40, 10, 4)), (0, -2, src('voo', 16.6, 1.8, .8, fi=.1, fo=.8)), (0, -4, cristal(1.6, [(0, .3), (.4, 1), (1.6, 0)], .9, 8))), 1.5, .2)


# ==================================================================================================== Shift Z, Azul + Black Flash

@som('flash_puxa', -13)
def _():
    # .3 a 1 s arrastado ate ele
    return sala(mix(1.3, (0, 0, src('grav1', .03, 1.4, 1, fo=.6)), (0, 0, ralo(1.2, [(0, .5), (.4, 1), (1.2, 0)], .8)), (0, 0, boom(.6, 140, 46, 12, 5)), (0, -1, leva(361487, 14, 1.3, 1.2, [(0, .3), (.5, 1), (1.3, 0)], fo=.5)), (0, -4, cristal(1.0, [(0, 1), (1, 0)], 1.3, 5))), 1.1, .18)


@som('flash_lento', -12.5)
def _():
    # 1.4 s de tempo parado: coracao, o punho arma, e o som do Stark crescendo ate o soco
    d = 1.4
    return sala(mix(d, (0, -3, src('lento_entra', .1, 1.4, 1, fo=.3)), (0, 0, leva('bfgojo', 2.75, d, 1.0, [(0, .5), (d, 1)], fi=.05, fo=.02)), (.1, 0, src(588575, 0, .55, .8)), (.62, 1, src(588575, 0, .55, .85)), (1.05, 1, src(588575, 0, .35, .95)),
                    (.35, -6, leva(805189, 1, 1.0, .6, [(0, .1), (1, 1)], hi=7000)), (.3, -4, src('aperta', .5, 1.1, .7))), 1.3, .19)


@som('flash_soco', -8.5)
def _():
    # o Black Flash encaixa: o soco, o raio negro e o som do Stark no auge; segura 1.7 s com o alvo no punho
    m = mix(4.0, (0, 2, src('soco3', 0, 1, .7)), (0, 1, src('chutao', 0, 1.2, .75)), (0, 0, src('raio4', 0, 3, .85, fo=1.4)), (0, 5, src('bfgojo', 4.15, 4.4, 1, fo=2)), (0, 4, grave(3, 36, 3.4, 3.8, .06)), (0, -1, src('choque1', .04, 1.2, .7)), (0, -1, src('exp1', 0, 2.8, .9, fo=1.2)), (.006, -2, src(332059, .02, .9, .8)))
    return sala(reforca(m, 5, bate=[0], cai=8, tau=.9), 1.9, .2)


def onda(k):
    # as cinco ondas de raio negro, cada uma com um raio e um estouro, a ultima maior
    v = [1.05, .96, 1.0, .9, .82][k]
    r = [lambda: src('raio1', .04, 1.2, .7), lambda: src('choque2', .05, 1, .65), lambda: src('raio2', .04, 1.4, .7), lambda: src('choque1', .04, 1.2, .6), lambda: src('raio4', 0, 2, 1)][k]()
    e = ['exp2', 'canhao1', 'exp3', 'canhao2', 'exp4'][k]
    return sala(mix(1.3, (0, 0, r), (0, 0, src(e, 0, 1.4, v, fo=.6)), (0, 1, boom(.7, 170, 44, 13, 5, 3)), (.02, -3, src([711657, 703247, 'parede', 703248, 'racha'][k], .01, 1.2, .9, fo=.5)), (0, -6, src('chicotada5', .01, 1, .6))), 1.1, .18)


for _k in range(5):
    som(f'flash_onda_{_k + 1}' if _k < 4 else 'flash_onda_final', -11.5)(lambda k=_k: onda(k))


@som('flash_arremessa', -9)
def _():
    m = mix(3.4, (0, 2, src(785927, 0, 3.4, .95, fo=1.6)), (0, 1, src('launch', .22, 3, .85, fo=1.4)), (0, 0, src('grande1', 0, 3, 1.1, fo=1.4)), (0, 3, grave(2.4, 40, 3.2, 3.6, .06)), (0, -1, src('raio2', .04, 1.4, .8)), (0, -1, src('soco1', .1, .9, .7)), *pedras(1.6, 9, -9, .3))
    return sala(reforca(m, 4.5, bate=[0]), 1.8, .2)


@som('flash_impacto', -11)
def _():
    return sala(mix(2.0, (0, 0, src('parede', 0, 2.4, .9, fo=1)), (0, 0, src('bate8', 0, 1, .7)), (0, 1, boom(1, 140, 40, 11, 3.6, 3)), (0, -2, src(461697, .15, 2, 1, fo=.9)), (.02, -3, src(845932, .05, 2.4, 1.1, fo=1.1))), 1.3, .18)


# ==================================================================================================== X, Vermelho

@som('vermelho_acende', -15.5)
def _():
    return sala(mix(.9, (0, 0, tesla(.8, [(0, .3), (.1, 1), (.8, 0)], .8)), (0, -1, src('fogo1', .02, .8, 1.1, fo=.4)), (0, -1, boom(.4, 130, 60, 13, 7)), (0, -9, src(805189, .4, .6, .7))), 1.1, .19)


@som('vermelho_carga', -13)
def _():
    # 2.5 s na ponta do dedo; na metade (1.25 s) os rabos abrem por cima
    d = 2.6
    e = [(0, .15), (1.25, .55), (2.5, 1), (d, .95)]
    return sala(mix(d, (0, 0, tesla(d, e, .62, 3)), (0, 0, leva(490166, 2, d, .75, e, lo=80)), (0, -1, ronco(d, [(0, 44), (d, 74)], e, [(0, 7), (d, 19)])), (0, -4, leva('feixe3', .15, d, .9, e)), (0, -7, leva('ki_disputa', 3, d, .5, e, hi=5000))), 1.2, .17)


def segura(k):
    # carregado e segurado: um pulso a cada .8 s
    v = [1, .94, 1.06][k]
    d = 1.55
    e = [(0, 0), (.4, 1), (.85, .9), (d, 0)]
    return sala(mix(d, (0, 0, tesla(d, e, .62 * v, 5 + 2 * k)), (0, 0, leva(490166, 4 + 2 * k, d, .75 * v, e, lo=80)), (0, -1, ronco(d, 72 * v, e, 19))), 1.0, .15)


for _k in range(3):
    som(f'vermelho_segura_{_k + 1}', -14.5)(lambda k=_k: segura(k))


@som('vermelho_rabos', -13)
def _():
    return sala(mix(1.2, (0, 0, src('raio1', .04, 1.2, .75, fo=.5)), (0, 0, src('chicotada5', .01, 1.2, .7, fo=.5)), (0, 0, boom(.5, 150, 50, 12, 6)), (0, -2, src(739487, .04, 1.1, .9))), 1.1, .18)


@som('vermelho_dispara', -11)
def _():
    # o toque rapido: um estouro seco que empurra tudo
    return sala(mix(1.9, (0, 1, src('canhao1', 0, 1.8, .95, fo=.8)), (0, 0, src('spellpush', .54, 1.8, 1.1, fo=.9)), (0, 1, boom(.9, 190, 44, 13, 4, 3)), (0, -1, src('shotgun', 0, 1.2, .8, fo=.5)), (0, -3, tesla(.9, [(0, 1), (.9, 0)], .8))), 1.4, .19)


@som('vermelho_dispara_forte', -8.5)
def _():
    m = mix(4.2, (0, 2, src('grande1', 0, 4.6, 1.05, fo=2.2)), (0, 1, src(785927, 0, 3.4, .85, fo=1.6)), (0, 4, grave(3, 37, 3.4, 3.8, .06)), (0, 0, src('foguete', 0, 2.4, .8, fo=1.1)), (0, 0, src('final', 0, 1.2, .8, fo=.5)), (0, -1, src('raio2', .04, 1.5, .65)), (.02, -2, src(323496, .2, 3.2, .9, fo=1.6)), (0, -3, tesla(2, [(0, 1), (2, 0)], .55, 6)), *pedras(2, 10, -10, .4))
    return sala(reforca(m, 5, bate=[0]), 2.0, .21)


@som('vermelho_queima_roupa', -8.5)
def _():
    # de cabeca para baixo, com o dedo encostado nele
    m = mix(3.4, (0, 2, src('exp3', 0, 3.6, .95, fo=1.8)), (0, 1, src('sniper', 2.42, 1.2, .8, fo=.6)), (0, 1, src('socao', 0, 1.2, .75)), (0, 4, grave(2.6, 41, 3.4, 3.7, .06)), (0, 0, src('transoco', 2.9, 2.6, 1, fo=1.3)), (0, -2, src('choque1', .04, 1.2, .6)), (.02, -3, src('fogo3', .05, 2.6, .8, fo=1.3)))
    return sala(reforca(m, 4.5, bate=[0]), 1.8, .2)


@som('vermelho_prepara', -14)
def _():
    # .6 s flutuando de ponta cabeca atras dele; relaxado, e so o dedo acende
    d = .6
    e = [(0, .2), (d, 1)]
    return sala(mix(d, (0, -2, src('manto', 0, .6, .9)), (0, 0, tesla(d, e, .75, 2)), (0, -1, ronco(d, [(0, 50), (d, 82)], e, 16)), (.05, 0, src(588575, 0, .5, .9)), (0, -3, leva(490166, 3, d, .8, e, lo=90))), .9, .16)


def bate_verm(k):
    v = [1, .9][k]
    return sala(mix(1.2, (0, 0, src(['bate2', 'soco2'][k], 0, .9, .8)), (0, 0, src(['exp2', 'casa1'][k], 0, 1.3, 1.1 * v, fo=.5)), (0, 0, boom(.6, 180, 50, 14, 6)), (0, -4, tesla(.6, [(0, 1), (.6, 0)], .9 * v))), 1, .16)


for _k in range(2):
    som(f'vermelho_acerta_{_k + 1}', -12.5)(lambda k=_k: bate_verm(k))


@som('vermelho_impacto', -10.5)
def _():
    # o fim do tunel, la longe
    m = mix(3.4, (0, 1, src(132929, 0, 3.6, .85, fo=1.7)), (0, 0, src('casa1', 0, 2, .8, fo=.9)), (0, 2, grave(2.2, 38, 3, 3.2, .06)), (.04, -2, src('predio1', 6.5, 3.2, 1, fi=.05, fo=1.5)), *pedras(2, 12, -9, .4))
    return sala(reforca(m, 3, bate=[0]), 1.8, .22)


# ==================================================================================================== C, Roxo

@som('roxo_forma', -12.5)
def _():
    # 5 s: as duas esferas surgem atras (0 a .5), vem para a frente (ate 2), se encostam em 3.2 e viram uma so em 5
    d = 5.0
    a = [(0, .25), (.5, .32), (2, .4), (3.2, .7), (5, 1)]
    b = [(0, 0), (2, .2), (3.2, .6), (5, 1)]
    return sala(mix(d, (0, 0, src('reflexo', .1, .9, .6)), (.05, -1, src('raio1', .04, 1, .6)), (0, 0, boom(.8, 110, 42, 9, 4)), (0, -2, ralo(d, a, .6)), (0, -3, cristal(d, a, .9)), (0, -3, tesla(d, a, .6, 4)),
                    (0, 0, leva(568574, .5, d, .7, b)), (0, -1, ronco(d, [(0, 34), (3.2, 46), (5, 66)], b, [(0, 4), (5, 15)])), (.5, -8, coro(4.5, (73.4, 110, 146.8), [(0, 0), (3, .6), (4.4, 1), (4.5, .8)]))), 1.8, .22)


@som('roxo_toca', -13)
def _():
    # azul encosta em vermelho
    return sala(mix(1.6, (0, 0, src(616335, 0, 2, .8, fo=1)), (0, 0, src('choque2', .05, 1, .6)), (0, 1, boom(.9, 120, 38, 9, 3.6)), (0, -2, src('gelo2', .01, 1.4, .7, fo=.7)), (0, -4, src(881275, 1.6, 1.4, .8, fo=.6))), 1.8, .25)


@som('roxo_nasce', -11)
def _():
    # virou um: todo o resto cala
    return sala(mix(2.4, (0, 2, src(421829, 0, 3, .55, fo=1.6)), (0, 2, grave(1.8, 40, 2.6, 3.2, .08)), (0, 0, src('inversao', .6, 3, 1, fo=1.5)), (0, -2, src(332059, .02, 1, .6)), (0, -7, coro(2.2, (110, 164.8, 220), [(0, 1), (2.2, 0)]))), 2.4, .28)


@som('roxo_cresce', -12)
def _():
    # 3 s ficando 4x maior; quem solta antes corta aqui
    d = 3.1
    e = [(0, .3), (1.5, .65), (3, 1), (d, .95)]
    return sala(mix(d, (0, 0, leva(568574, 4, d, .62, e)), (0, 0, ronco(d, [(0, 40), (d, 60)], e, [(0, 5), (d, 13)])), (0, -3, tesla(d, e, .5, 5)), (0, -3, ralo(d, e, .5, 2)), (0, -4, leva('tremor', 3, d, .9, e)), (0, -7, coro(d, (73.4, 110, 155.6), [(0, .3), (3, 1), (d, .9)]))), 1.8, .2)


def roxo_pulso(k):
    v = [1, .93, 1.06][k]
    d = 1.55
    e = [(0, 0), (.4, 1), (.85, .9), (d, 0)]
    return sala(mix(d, (0, 0, leva(568574, 5 + 2.5 * k, d, .62 * v, e)), (0, 0, ronco(d, 58 * v, e, 12)), (0, -3, tesla(d, e, .5 * v, 4 + 2 * k)), (0, -3, ralo(d, e, .5 * v, 1 + 2 * k))), 1.1, .16)


for _k in range(3):
    som(f'roxo_segura_{_k + 1}', -13.5)(lambda k=_k: roxo_pulso(k))


@som('roxo_lanca', -8.5)
def _():
    m = mix(5.0, (0, 1, src('exp1', 0, 3.4, .7, fo=1.6)), (0, 2, src(369516, .04, 5, .65, fo=2.4)), (0, 5, grave(4, 32, 3.4, 4, .07)), (0, 0, src(814054, 0, 5, .8, fo=2.4)), (0, 0, src('canhao2', 0, 2.2, .7, fo=1)), (0, -2, src(421829, 0, 4, .5, fo=2)), (.02, -3, src('sopro_dragao', .4, 2.9, .7, fo=1.4)))
    return sala(reforca(m, 5.5, bate=[0], cai=8, tau=1.1), 2.6, .24)


def voa(k):
    # apagando tudo por onde passa, a cada .4 s
    v = [1, .9, 1.1][k]
    d = 1.0
    e = [(0, 0), (.22, 1), (.6, .7), (d, 0)]
    return sala(mix(d, (0, 0, leva(568574, 3 + 3 * k, d, .8 * v, e)), (0, 0, leva([710561, 'terra2', 'tremor'][k], [12, .8, 5][k], d, .9 * v, e)), (0, -1, ronco(d, 52 * v, e, 14)), (0, -4, tesla(d, e, .6 * v, 5 + k))), 1.1, .16)


for _k in range(3):
    som(f'roxo_voa_{_k + 1}', -13)(lambda k=_k: voa(k))


@som('roxo_apaga', -12)
def _():
    # quem esta no caminho some
    return sala(mix(1.6, (0, 0, src('chutao', 0, 1.1, .7)), (0, 1, boom(.8, 160, 40, 12, 4, 3)), (0, -1, src(529300, 1.15, 1.2, .8, fo=.6)), (0, -1, src('choque2', .05, 1, .55)), (0, -4, src(421829, 0, 1.6, .75, fo=.9))), 1.6, .23)


@som('roxo_some', -13)
def _():
    return sala(mix(3.0, (0, 0, src(713696, 0, 3.4, 1, fo=1.8)), (0, 0, boom(1.4, 90, 32, 7, 2.6)), (0, -2, src('predio2', 3.8, 2.4, .8, fi=.05, fo=1.3)), (0, -5, src(421829, 0, 3, .6, fo=1.8))), 2.6, .3)


@som('roxo_colide', -10)
def _():
    # .9 s: os dois se engolem
    return sala(mix(.95, (0, 1, src('choque1', .04, 1, .5)), (0, 1, src(332059, .02, .9, .5)), (0, 2, boom(.9, 130, 34, 9, 3, 3)), (0, 0, leva('esfera', .3, .95, .9, [(0, 1), (.95, .8)])), (0, -1, ralo(.95, [(0, .4), (.8, 1), (.95, .7)], .5)), (0, -2, tesla(.95, [(0, 1), (.95, .6)], .5))), 1.6, .22)


@som('roxo_nasce_gigante', -9.5)
def _():
    # .5 s crescendo ate o tamanho de um meteoro, .3 s parado
    return sala(mix(.85, (0, 2, src(421829, 0, 1, .4)), (0, 3, ronco(.85, [(0, 34), (.5, 60), (.85, 40)], [(0, .5), (.5, 1), (.85, .5)], 17)), (0, 1, src('inversao', .6, .9, .8)), (0, 0, leva(568574, 8, .85, .6, [(0, .4), (.5, 1), (.85, .4)])), (0, -2, leva('tremor', 5, .85, .9, [(0, .4), (.5, 1), (.85, .6)])), (0, -1, src('raio4', 0, .9, .7))), 2, .25)


@som('roxo_explode', -8.8)
def _():
    # 100 blocos em todas as direcoes em 1.7 s, e o mundo caindo de volta
    m = mix(8.0, (0, 1, src('grande1', 0, 7, .7, fo=3)), (0, 2, src(814054, 0, 7, .6, fo=3)), (0, 5, grave(5, 28, 3.8, 4.2, .03)), (.12, 0, src('exp4', 0, 5, .55, fo=2.6)), (0, 0, src(785927, 0, 4.5, .55, fo=2)), (0, 0, src('final', 0, 1.6, .55, fo=.7)), (.4, 1, grave(4, 34, 2.6, 3.4, .06)),
            (.4, -2, src('grande2', 0, 6, .55, fo=3)), (.7, -4, src('predio1', 4, 7, .8, fi=.1, fo=3.4)), (1.2, -6, src('penhasco', 5, 6, .8, fi=.2, fo=3)), (.1, -7, coro(5, (65.4, 98, 130.8, 155.6), [(0, .6), (1, 1), (5, 0)])), *pedras(5, 26, -10, 1.0, 1.3, .7))
    return sala(reforca(m, 6, bate=[0, .4], cai=20, tau=2.4), 3.2, .27)


# ==================================================================================================== Shift V, Expansao de .2 s

@som('vazio_sinal', -15)
def _():
    # .35 s: os dedos fazem o sinal
    return sala(mix(.36, (0, 0, src('manto', 0, .36, 1.2)), (.12, 0, src('soquinho', 0, .2, 1.1)), (0, -1, src(616335, 0, .36, 1.1)), (0, -4, cristal(.36, [(0, .3), (.36, 1)], 1.2))), 1.4, .22)


@som('vazio_estala', -9.5)
def _():
    # o Vazio Infinito abre de uma vez e fica 1.15 s: um golpe, depois um lugar enorme e vazio
    m = mix(3.0, (0, 1, src(577408, 0, 1.2, .6)), (0, 3, grave(2.4, 36, 3, 3.4, .07)), (0, 1, src('esfera', .3, 3, .9, fo=1.6)), (0, 0, src(421829, 0, 3, .6, fo=1.8)), (0, -1, src('vidro', 0, 1.2, .55)), (0, -2, src('lento_entra', .1, 2, .8, fo=1)), (.05, -3, leva(568574, 2, 2.6, .8, [(0, 1), (1.2, .8), (2.6, 0)], fo=1.2)), (.05, -8, coro(2.6, (146.8, 220, 329.6), [(0, .6), (.4, 1), (2.6, 0)])))
    return sala(reforca(m, 3.5, bate=[0], cai=7, tau=.9), 3.0, .32)


@som('vazio_fecha', -11.5)
def _():
    # o X fecha na tela inteira
    return sala(mix(1.8, (0, 0, src('espada5', .06, 1.4, .7, fo=.7)), (.06, 0, src('espadao', .28, 1.3, .8, fi=.004, fo=.6)), (0, 0, src('gelo3', .1, 1.8, .8, fo=.9)), (.06, 1, boom(.9, 140, 40, 11, 3.6, 3)), (0, -2, src(244238, .3, 1.2, .8, hi=7500))), 2.2, .27)


# ====================================================================================================

if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = SONS, EMENDA
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/gojo')
    with Pool() as p:
        for r in p.imap(j.salva, sys.argv[1:] or list(SONS)):
            print(r, flush=True)
