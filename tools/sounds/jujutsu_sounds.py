#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons das SubAlmas de Jujutsu (sounds/itadori, nanami, choso, todo, nobara, miwa e inumaki), em camadas: gravacoes (Freesound CC0 e a
pasta de efeitos do Stark) + graves sintetizados. As ferramentas sao as de gilgamesh_sounds.py e jinwoo_sounds.py.

Uso: python3 tools/sounds/jujutsu_sounds.py [itadori | itadori/anel | ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em jujutsu_fontes.md.

Cada um tem a sua voz, para dar para saber quem atacou de olho fechado:
  Itadori    punho e tesoura: o soco bate duas vezes; coracao, sangue e o trem da estacao dele.
  Nanami     escritorio e pedreira: trena, sino de parede, pano enrolado e ferro sem fio.
  Choso      sangue sob pressao: jato, bolha e gota pesada; nada de fogo nem de raio.
  Todo       palma e pedra: a palma e o som dele, seca e enorme, e tudo mais e rocha.
  Nobara     martelo e prego: metal pequeno e agudo, madeira, e o eco de prego dentro do corpo.
  Miwa       silencio e aco: a bainha, o clique, uma gota de agua; so o corte e alto.
  Inumaki    a garganta: didgeridoo, tubo e peso, nunca uma palavra; o megafone tem microfonia de verdade.
Nada de chiado sintetico que sobe e nada de fala. Os tempos sao os do codigo (ticks / 20). Todo som some aos poucos, menos os de EMENDA,
seguidos na hora por outro. As cargas e os lacos sao tocados com MoveSound.held: acabam antes, sumindo, quando o golpe acaba.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from dragonball_sounds import firme, sobe
from gilgamesh_sounds import boom, mix, ronco, sala, sino, src
from jinwoo_sounds import R, grave, leva, pedras, reforca
from luffy_sounds import dobra

SONS = {}
EMENDA = {'itadori/anel', 'itadori/teia_palma', 'itadori/cliv_carga', 'itadori/san_aperta', 'nanami/col_ergue', 'choso/san_carga', 'choso/max_carga', 'todo/bfg_carga', 'inumaki/inspira', 'inumaki/incha'}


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


# ==================================================================================================== ITADORI

def tesouradas(tempos, ganho, v=1.0):
    """A tesoura abrindo e fechando, uma por tempo, nunca duas iguais seguidas."""
    c = [(457038, 1.7, .28), (795697, 1.95, .3), (426826, .4, .3), (436768, .85, .22), (795697, 5.05, .3), (457038, 2.3, .28)]
    return [(t, ganho + .5 * R(), src(*c[i % 6][:2], c[i % 6][2], v * (.94 + .12 * R()), fo=.1)) for i, t in enumerate(tempos)]


def raio_negro(d, v=1.0):
    """O estalo do Black Flash: eletricidade rasgada e seca, sem brilho de fada."""
    return mix(d, (0, 0, src(721072, 0, min(d, 2) * v, v, fo=.6 * d)), (0, -2, src('raio4', 0, min(2.6, d * 1.1), .8 * v, fo=.5 * d)), (.01, -3, src(531421, 0, min(d, 3) * v, v, fo=.6 * d)))


@som('itadori/punho_liga', -13.5)
def _():
    # o punho fecha e a energia amaldicoada acende nele: couro, coracao e chama baixa
    d = 1.3
    m = mix(d, (0, 0, src(388307, 2.1, .4, 1.1, fo=.2)), (0, 0, leva(386560, 4, d, .7, [(0, 0), (.15, 1), (d, 0)], hi=3000)), (.08, 2, src(588575, 0, 1.2, .8, fo=.7)), (.08, 1, grave(1, 46, 2.6, 3.2, .06)), (0, -4, leva(675760, 3, .9, .8, [(0, .2), (.15, 1), (.9, 0)])))
    return sala(reforca(m, 1.2), 1, .17)


@serie('itadori/eco', -11.5, 3)
def _(k):
    # o segundo impacto, que chega depois do punho: mais fundo e abafado que o soco, como se viesse de dentro
    v = [1, .93, 1.07][k]
    m = mix(.9, (0, 1, src(['soco3', 'soco_m', 'socao'][k], 0, .8, .72 * v, hi=3200)), (0, 2, grave(.8, 48 * v, 3.2, 3.4, .05)), (.01, -4, src(531421, .1 + .3 * k, .5, 1.2 * v, fo=.35)), (0, -3, src(561544, 0, .6, .8 * v, fo=.3)))
    return sala(reforca(m, 1.7, bate=[0]), .9, .15)


@som('itadori/anel', -14)
def _():
    # o anel fecha em 0,8 s: o coracao acelera e a corrente aperta ate o ponto
    d = 1.0
    e = [(0, .2), (.78, 1), (d, .7)]
    bate = [(t, -1 + 3 * t, src(588575, 0, .3, 1 + .25 * t, fo=.15)) for t in (0, .27, .5, .68, .8)]
    return sala(mix(d, (0, -3, leva(675760, 5, d, 1.1, e)), (0, -1, ronco(d, [(0, 50), (d, 88)], e, [(0, 6), (d, 28)])), (0, -3, leva(215571, 2, d, 1.2, e)), *bate), .9, .15)


@som('itadori/bf_bate', -9.8)
def _():
    # o punho encosta e o tempo para: baque seco e o raio negro preso, meio segundo ate soltar
    d = .75
    m = mix(d, (0, 2, src('soco3', 0, .9, .8)), (0, 1, src('bate6', 0, .8, .85)), (0, 3, grave(.7, 45, 3.2, 3.6, .15)), (0, 0, src('raio1', .05, .8, .9)), (.05, -2, leva(675760, 8, .7, 1.2, [(0, .4), (.5, 1), (.7, 0)])))
    return sala(reforca(m, 2, bate=[0]), .9, .14)


@som('itadori/bf_solta', -8)
def _():
    # o Black Flash: o espaco estala, um trovao preto e o grave que joga longe
    d = 3
    m = mix(d, (0, 2, raio_negro(2.6, .9)), (0, 2, src(785927, 0, 2.6, .85, fo=1.6)), (0, 6, grave(2.4, 36, 3.6, 3.8, .05)), (0, 1, src('exp2', 0, 2.5, .8, fo=1.6)), (0, 1, src('chutao', 0, 1.2, .7)), *pedras(1.6, 7, -13, .3))
    return sala(reforca(m, 3, bate=[0]), 1.6, .18)


@som('itadori/teia_palma', -11)
def _():
    # a palma no chao, e as tesouras correm pelos fios ate cortar (0,95 s)
    d = .98
    corre = tesouradas([.12, .24, .34, .43, .51, .58, .645, .705, .76, .81, .855, .9], -4, 1.05)
    m = mix(d, (0, 2, src(561119, 0, .6, .7)), (0, 1, src('soco_m', 0, .7, .75)), (0, 2, grave(.7, 47, 3, 3.3, .08)), (.1, -2, leva(844329, 2, .85, 1.3, [(0, .2), (.85, 1)])), (.1, -1, ronco(.88, [(0, 52), (.88, 82)], [(0, .1), (.88, 1)], 22)), *corre)
    return sala(m, .9, .14)


@som('itadori/teia_estoura', -8.6)
def _():
    # todos os fios cortam juntos e o chao pula
    d = 2.8
    m = mix(d, (0, 2, src('espadao', 0, 1.4, .75, fo=.8)), (0, 0, src(426826, .35, .5, .7, fo=.3)), (0, 0, src(846415, 0, 1.3, .8, fo=.8)), (0, 5, grave(2, 38, 3.3, 3.7, .05)), (0, 1, src(522099, 0, 1.3, .75, fo=.8)), (.02, 1, src(554148, 0, 2.6, .85, fo=1.6)), *pedras(1.9, 13, -10, .12))
    return sala(reforca(m, 2.6, bate=[0]), 1.5, .18)


@som('itadori/corte_arma', -15.5)
def _():
    # dois dedos cortam o ar: pano e a lamina do dedo saindo
    return sala(mix(.6, (0, 0, src('manto', 0, .45, 1.3, fo=.25)), (.02, 0, src('golpe1', .05, .4, 1.1)), (.1, -3, src(842189, .5, .6, 1.4, fo=.3))), .7, .15)


@serie('itadori/corte', -11.8, 2)
def _(k):
    v = [1, 1.12][k]
    m = mix(.8, (0, 1, src(['corta', 574821][k], 0, .8, .95 * v)), (0, 1, src([426826, 457038][k], [.4, 2.3][k], .3, .85 * v)), (0, -1, src(504615, .1, .5, v)), (0, 1, boom(.4, 170, 55, 15, 8, 2.8)))
    return sala(reforca(m, 1, bate=[0]), .8, .15)


@som('itadori/corte_x', -10)
def _():
    m = mix(1.2, (0, 2, src('espada5', .05, 1.2, .85, fo=.7)), (.02, 1, src('corta', 0, .9, .8)), (0, 1, src(436768, .85, .25, .75)), (0, 2, grave(.9, 47, 3.2, 3.4, .06)), (.01, -1, src(406582, 0, .8, .9, fo=.4)))
    return sala(reforca(m, 1.7, bate=[0]), 1, .16)


@som('itadori/cliv_carga', -15)
def _():
    # a tesoura grande abre e fecha na mao: 0,7 s, cada vez mais rapida
    d = .75
    return sala(mix(d, (0, -1, leva(846415, 3, d, .9, [(0, .1), (d, 1)])), (0, 0, ronco(d, [(0, 48), (d, 74)], [(0, .1), (d, 1)], 12)), *tesouradas([.02, .22, .4, .54, .65], 0, .8)), .8, .15)


@som('itadori/cliv_corre', -14)
def _():
    d = .7
    return sala(mix(d, (0, 1, src('dash', 0, .9, .95, fo=.4)), (0, 0, src('soco_ar2', 0, .7, .8)), (0, 0, boom(.4, 130, 50, 12, 6, 2.6))), .8, .15)


@som('itadori/cliv_prende', -12.5)
def _():
    # a palma encosta (0), o papel "corte aqui" da a volta e a tesoura fecha devagar em 0,3 s
    d = .9
    return sala(mix(d, (0, 1, src(463686, 0, .5, .75, fo=.3)), (0, 0, boom(.35, 140, 55, 14, 7, 2.6)), (.05, 0, src(334201, 0, .5, 1.1, fo=.2)), (.3, 2, src(457038, .55, .35, .6, fo=.15)), (.3, 0, leva(846415, 6, .3, .7, [(0, .2), (.22, 1), (.3, .3)]))), .7, .14)


@som('itadori/cliv_corta', -8.8)
def _():
    # a tesoura fecha: um corte so, enorme, e o chao abre atras
    d = 2.4
    m = mix(d, (0, 3, src('espadao', 0, 1.6, .7, fo=.9)), (0, 1, src(352504, 0, .3, .55)), (0, 1, src(504615, 0, .9, .75)), (0, 5, grave(1.8, 40, 3.3, 3.6, .05)), (.01, 0, src(513316, 2, 1.2, .9, fo=.7)), (.04, 0, src(844329, 6, 1.6, 1.1, fo=1)), *pedras(1.4, 8, -12, .1))
    return sala(reforca(m, 2.4, bate=[0]), 1.4, .18)


def sangue(d, e, v=1.0, fino=0):
    """Sangue correndo sob pressao: agua grossa, bolha e jato, sem brilho de agua limpa."""
    return mix(d, (0, 0, leva(456806, .3, d, 1.1 * v, e, hi=5000)), (0, 0, leva(577880, 2, d, 1.2 * v, e, hi=5000)), (0, fino, leva(852533, 9.5, min(d, 6.5 / v), .8 * v, [(p * min(1, 6.5 / v / d), q) for p, q in e], hi=6500)))


@som('itadori/san_aperta', -14.5)
def _():
    # a bola de sangue espremida entre as palmas (0,45 s) e a Convergencia puxando mais, ate 1,55 s, com o coracao
    d = 1.7
    e = sobe(d, .2)
    bate = [(t, -1, src(588575, 0, .5, 1.05 + .1 * t, fo=.25)) for t in (.05, .5, .9, 1.25, 1.52)]
    return sala(mix(d, (0, 0, sangue(d, e, .8, -8)), (0, 0, leva(536187, 2, d, .8, e)), (0, 0, ronco(d, [(0, 46), (d, 80)], e, [(0, 5), (d, 24)])), *bate), .9, .14)


@som('itadori/san_tiro', -11)
def _():
    # Sangue Perfurante: um estampido de pressao e o fio de sangue por 0,3 s
    d = 1.1
    m = mix(d, (0, 1, src(876002, 0, .5, 1.1, fo=.35, hi=6000)), (0, 1, src(800865, .05, .9, 1.1, fo=.5)), (0, 2, grave(.8, 52, 3, 3.3, .06)), (0, 1, sangue(.8, [(0, 1), (.3, .8), (.8, 0)], 1.5, 3)))
    return sala(reforca(m, 1.4, bate=[0]), .9, .15)


@som('itadori/san_jato', -9.4)
def _():
    # Convergence: 0,9 s de jato grosso que raspa o chao
    d = 1.9
    e = [(0, 1), (.9, .85), (1.2, .3), (d, 0)]
    m = mix(d, (0, 1, src('exp4', 0, 1.6, 1.1, fo=1)), (0, 3, sangue(d, e, 1.1, 5)), (0, 1, leva(532823, .3, d, .7, e, hi=5000)), (0, 4, grave(1.5, 42, 2.6, 3.6, .1)), (.15, -1, leva(844329, 3, 1.5, 1, [(0, 0), (.2, 1), (.8, .8), (1.5, 0)])), (0, 1, ronco(d, 52, e, 21)))
    return sala(reforca(m, 2, bate=[0]), 1.2, .16)


@serie('itadori/san_respinga', -15.5, 3)
def _(k):
    return sala(mix(.6, (0, 0, src([406582, 55234, 195954][k], 0, .8, [.9, .8, 1][k], fo=.35)), (0, -3, src(453769, .1 + .2 * k, .4, .9, fo=.2))), .6, .13)


@som('itadori/san_fura', -10.6)
def _():
    m = mix(1, (0, 1, src(504615, .05, .8, .85)), (0, 1, src(344904, .1, .9, 1, fo=.5)), (0, 2, grave(.8, 48, 3.2, 3.4, .06)), (0, 0, src('bate4', 0, .8, .85)))
    return sala(reforca(m, 1.5, bate=[0]), .8, .14)


@som('itadori/alma_olho', -16)
def _():
    # os olhos veem a alma: o coracao bate uma vez e o ar some
    return sala(mix(1.2, (0, 1, src(588575, 0, 1.4, .8, fo=.8)), (0, -2, leva(568574, 3, 1.2, 1.1, [(0, 0), (.2, 1), (1.2, 0)])), (.05, -5, src(616335, 0, 1.4, .9, fo=1))), 1.5, .26)


@som('itadori/alma_marca', -14)
def _():
    # a alma aparece por cima do corpo: sopro de fantasma e um pulso
    return sala(mix(1.6, (0, 1, src(239965, 1, 1.8, 1.1, fi=.05, fo=1.1)), (0, 0, src(561544, 0, .7, .75, fo=.4)), (0, 0, boom(.7, 90, 40, 9, 4, 2.6)), (0, -3, src(121584, 1, 1.5, .9, fi=.05, fo=.9))), 1.7, .28)


@som('itadori/alma_arranca', -9.2)
def _():
    # o soco pega na alma: ela sai do corpo com um rasgo e o coracao falha
    d = 2.5
    m = mix(d, (0, 2, src('soco3', 0, 1, .75)), (0, 1, src(561544, 0, .7, .65)), (0, 4, grave(1.8, 40, 3.3, 3.6, .05)), (.02, 1, src(676626, 0, .8, .65, fo=.5)), (.05, 1, dobra(239965, 2, 1.8, [(0, 1.6), (1.8, .6)], [(0, .3), (.15, 1), (1.8, 0)])), (.55, 0, src(588575, 0, 1.4, .7, fo=.8)))
    return sala(reforca(m, 2.2, bate=[0]), 1.8, .24)


@som('itadori/escama', -10.8)
def _():
    # Escama Vermelha: uma batida forte (0), outra (0,35 s) e o sangue dispara pelo corpo
    d = 2.2
    m = mix(d, (0, 1, src(595050, 0, 1, .95, fo=.4)), (0, 0, src(588575, 0, .4, .85, fo=.2)), (.35, 3, src(588575, 0, 1.4, .72, fo=.8)), (.35, 4, grave(1.6, 42, 3, 3.5, .06)), (.35, 0, leva(577880, 4, 1.7, 1.5, [(0, .3), (.1, 1), (1.7, 0)], hi=4500)), (.35, -1, leva(398077, .2, 1.6, .7, [(0, .4), (.1, 1), (1.6, 0)])))
    return sala(reforca(m, 2, bate=[0, .35]), 1.3, .18)


@som('itadori/dom_sinal', -13)
def _():
    # o sinal com as maos: o chao comeca a tremer como plataforma com trem chegando, 2,9 s de cupula fechando
    d = 5
    e = [(0, .1), (.9, .4), (2.9, 1), (4.2, .8), (d, 0)]
    bate = [(t, 0, src(595050, 0, .9, .9, fo=.4)) for t in (0, .9, 1.7, 2.4)]
    return sala(mix(d, (0, 1, leva(368650, 7, d, .8, e)), (0, 0, leva(141139, 6, d, .9, e)), (0, 1, ronco(d, [(0, 34), (2.9, 52), (d, 46)], e, 5)), (0, -5, leva(238289, .1, 3, 1, [(0, 0), (1.5, 1), (3, 0)])), *bate), 2, .26)


@som('itadori/dom_abre', -9)
def _():
    # a estacao aparece: a buzina longe, as luzes estalam e o ar do tunel chega
    d = 4
    m = mix(d, (0, 2, src(785927, 0, 3, .75, fo=2)), (0, 5, grave(2.8, 35, 3, 3.6, .05)), (.1, 1, src(136462, .02, 1.6, .7, fo=.8)), (.25, 1, src(783760, .5, 3.4, .72, fi=.1, fo=2)), (.1, -1, leva(368650, 9.5, 3.8, 1, [(0, 0), (.4, 1), (3.8, 0)])), (.35, -6, src(805189, .2, .8, 1, fo=.4)), (.75, -8, src(805189, 2, .8, 1.1, fo=.4)))
    return sala(reforca(m, 2.2, bate=[0]), 2.6, .3)


@som('itadori/dom_trem_passa', -13)
def _():
    # um trem inteiro passando na plataforma: chega em 2,1 s, 6 vagoes, some no tunel
    d = 9.6
    e = [(0, .02), (1.3, .2), (2.1, 1), (6.8, .95), (7.7, .35), (d, 0)]
    vaos = [(2.15 + .39 * i, -3 + 2 * R(), src(219058, .45, .6, .85 + .1 * R(), fo=.3)) for i in range(12)]
    return sala(mix(d, (0, 2, leva(678348, .2, 7.6, 1, [(0, .02), (1.3, .2), (2.1, 1), (6.4, .95), (7.6, 0)])), (0, 0, leva(749340, 1.4, d, 1, [(0, .1), (2.1, 1), (7, .8), (d, 0)])), (0, 1, ronco(d, [(0, 40), (2.1, 50), (6.8, 48), (d, 38)], e, 9)), (.7, -4, src(591857, 0, 1.3, .8, fi=.1, fo=.6)), *vaos), 2.4, .24)


@som('itadori/dom_trem_bate', -8.4)
def _():
    # atropelado pelo trem
    d = 2.6
    m = mix(d, (0, 2, src(219058, .45, 1.6, .7, fo=.9)), (0, 2, src(244983, 0, 1, .6, fo=.5)), (0, 6, grave(2, 38, 3.4, 3.8, .05)), (0, 1, src('chutao', 0, 1.2, .65)), (.01, 0, src(40158, .02, 2.4, .8, fo=1.4)), (.02, 0, src(591857, .2, 1.2, .65, fo=.8)))
    return sala(reforca(m, 2.6, bate=[0]), 1.8, .22)


@som('itadori/dom_corte', -11)
def _():
    # o acerto garantido corta direto na alma: a lamina e longe, o pulso e dentro
    m = mix(1.6, (0, 1, src('espada5', .05, 1.2, .8, fo=.7)), (0, 0, src('corta', 0, .9, .75)), (0, 1, src(561544, 0, .7, .7)), (0, 3, grave(1.1, 44, 3.2, 3.4, .06)), (.02, -2, src(239965, 1.2, 1.4, 1.2, fo=.9)))
    return sala(reforca(m, 1.6, bate=[0]), 2, .26)


@serie('itadori/dom_alma', -12, 3)
def _(k):
    # cada golpe dentro do dominio tambem pega na alma
    v = [1, 1.1, .92][k]
    return sala(mix(1, (0, 1, src(561544, 0, .7, .8 * v)), (0, 0, src('soco3', 0, .8, .7 * v, hi=2600)), (0, 1, boom(.5, 120, 45, 11, 5, 2.8)), (.01, -3, src(239965, 1 + k, .9, 1.3 * v, fo=.6))), 1.7, .25)


@som('itadori/dom_racha', -12)
def _():
    return sala(mix(1.2, (0, 1, src(262635, 0, 1.1, .8, fo=.5)), (0, 0, src(221528, .1, .8, 1.1, fo=.5)), (0, 0, boom(.4, 110, 45, 12, 6, 2.6)), (.05, -4, src(377484, .5, 1.1, .9, fo=.6))), 2, .24)


@som('itadori/dom_quebra', -8.8)
def _():
    # a cupula de vidro cai inteira
    d = 3.8
    m = mix(d, (0, 2, src(244238, 0, 1.6, .65, fo=.8)), (0, 1, src(336425, 0, 3.6, .75, fo=2)), (0, 4, grave(2.2, 38, 3.2, 3.5, .05)), (.04, 1, src('vidro', 0, 1.3, .7)), (.1, -1, src(336425, .4, 3, 1.05, fo=2)))
    return sala(reforca(m, 1.8, bate=[0]), 2.6, .28)


@som('itadori/dom_fecha', -12.5)
def _():
    # a estacao apaga: as luzes caem uma a uma e o tunel engole o ar
    d = 2.4
    return sala(mix(d, (0, 0, src(805189, .2, .8, .9, fo=.4)), (.2, -1, src(805189, 2, .8, .8, fo=.4)), (0, 1, dobra(368650, 9.5, 2.3, [(0, 1), (2.3, .45)], [(0, 1), (.6, .7), (2.3, 0)])), (0, 2, grave(1.6, 42, 2, 3.2, .06)), (.1, -3, src(136462, .02, 1.4, .6, fo=.8))), 2.4, .28)


# ==================================================================================================== NANAMI

@som('nanami/mede', -15.5)
def _():
    # a trena corre: sete partes, tres partes
    return sala(mix(1, (0, 1, src(515358, .25, .5, 1, fo=.25)), (.02, 0, src(248042, .05, .4, 1, fo=.2)), (.2, 0, src(565501, 1.75, .5, 1.05, fo=.25)), (0, -3, src('manto', 0, .4, 1.2, fo=.2))), .7, .16)


@serie('nanami/marca', -14.5, 3)
def _(k):
    # o ponto 7:3 aparece no corpo: um tique de metal e a trena travando
    v = [1, 1.06, 1.12][k]
    return sala(mix(.9, (0, 0, src(362622, .02, .5, 1.3 * v, fo=.2)), (0, 0, sino(.8, 620 * v, 6, ((1, 1), (2.76, .4), (5.4, .15)))), (0, -2, src(344596, 2.0, .4, 1.1 * v, fo=.2)), (0, -2, boom(.3, 120, 60, 14, 9, 2.4))), 1.1, .2)


@serie('nanami/critico', -9.8, 3)
def _(k):
    # o golpe cai exatamente no ponto: ferro sem fio, osso e o grave seco
    v = [1, 1.05, .95][k]
    m = mix(1.3, (0, 2, src(['bate6', 'bate3', 'bate7'][k], 0, 1, .82 * v)), (0, 1, src(536736, .02, .5, .6 * v)), (0, 0, src(530486, 0, 1.2, .8 * v, fo=.7)), (0, 3, grave(1, 46 * v, 3.3, 3.5, .06)), (.005, -2, src(578874, .02, .6, .8, fo=.3)), (0, -7, sino(1.2, 310 * v, 4)))
    return sala(reforca(m, 1.9, bate=[0]), 1, .16)


@som('nanami/avanca', -15)
def _():
    # dois passos de sapato e o paleto no vento
    return sala(mix(.7, (0, 0, src('passo', 0, .5, 1.2, fo=.2)), (0, 1, src('manto', 0, .6, .95)), (.03, 0, src('soco_ar2', 0, .6, .85))), .7, .14)


@som('nanami/col_ergue', -15)
def _():
    # a trena mede o chao e o braco sobe: 0,35 s
    d = .42
    return sala(mix(d, (0, 0, src(515358, .25, .4, 1.1, fo=.15)), (0, 0, src('manto', 0, .4, .9)), (.05, -1, ronco(.36, [(0, 44), (.36, 60)], [(0, .1), (.36, 1)], 9))), .7, .14)


@som('nanami/col_soco', -10)
def _():
    # o punho no ponto do chao: a laje trinca (0,4 s antes de comecar a desabar)
    m = mix(1.3, (0, 2, src(321477, .02, .9, .7)), (0, 1, src('soco3', 0, 1, .75)), (0, 3, grave(1.1, 44, 3.3, 3.5, .06)), (.03, 1, src(385938, 0, .7, .75, fo=.3)), (.12, -1, src(222521, 3.5, 1, 1.1, fo=.6)))
    return sala(reforca(m, 1.9, bate=[0]), 1.1, .16)


@som('nanami/col_racha', -9.4)
def _():
    # a rachadura corre 20 blocos em 1 s e o chao afunda atras dela
    d = 2.6
    e = [(0, .5), (.2, 1), (1.0, 1), (1.4, .4), (d, 0)]
    quebra = [(.05 + .15 * i, -1, src([522099, 'racha', 711657, 512243, 321477, 'terra1', 385938][i], .02, .7, .75 + .04 * i, fo=.35)) for i in range(7)]
    m = mix(d, (0, 1, leva(222521, 1, d, .9, e)), (0, 1, leva(655368, 1, d, .8, e)), (0, 3, ronco(d, [(0, 46), (1, 38), (d, 34)], e, 13)), (0, 2, grave(1.6, 38, 2.4, 3.5, .1)), *quebra, *pedras(1.8, 12, -11, .3))
    return sala(reforca(m, 1.8), 1.5, .18)


@serie('nanami/col_sobe', -13, 2)
def _(k):
    # alguem pego pelo chao que abre
    return sala(mix(.9, (0, 1, src([332058, 385938][k], 0, .7, .8)), (0, 0, src('soco_m', 0, .7, .85)), (0, 1, boom(.4, 130, 48, 13, 7, 2.8)), (.05, -4, src(703248, .1, .8, 1.1, fo=.4))), .8, .15)


@som('nanami/col_abre', -8.2)
def _():
    # o punho embaixo dele: a bacia inteira cede, anel por anel, em 0,45 s
    d = 3.8
    aneis = [(.1 * i, 0 - .6 * i, src(['racha', 512243, 'terra2', 711657, 522099][i], .02, .9, .7 + .05 * i, fo=.45)) for i in range(5)]
    m = mix(d, (0, 2, src('grande2', 0, 3.6, .8, fo=2.2)), (0, 6, grave(2.9, 34, 3.4, 3.8, .05)), (0, 1, src(321477, .02, .9, .6)), (.05, 1, src(845932, 1, 3.2, .85, fi=.05, fo=2)), *aneis, *pedras(2.6, 16, -10, .4))
    return sala(reforca(m, 3, bate=[0]), 1.9, .2)


@serie('nanami/lamina', -10.6, 3)
def _(k):
    # a lamina enrolada: cada corte no ponto, e o pano rasga um pouco mais
    v = [1.08, 1, .86][k]
    m = mix([.8, .8, 1.5][k], (0, 1 + k * .5, src(['bate2', 'bate5', 'bate6'][k], 0, 1, .9 * v)), (0, 1, src(536736, .02, .5, .7 * v)), (0, 0, src(448009, .08, .6, .9 * v, fo=.3)), (0, 1 + k, grave(.8, 48 * v, 3.2, 3.4, .06)), (.02, [-2, -2, 1][k], src(565970, .08, .6, [1.4, 1.2, .85][k], fo=.3)), (0, -7, sino(1, 330 * v, 5)))
    return sala(reforca(m, 1.4 + .3 * k, bate=[0]), .9, .15)


@som('nanami/guarda', -15)
def _():
    # a lamina de lado, o pano esticado: espera 1,2 s
    d = 1.5
    return sala(mix(d, (0, 1, src(718668, .15, .5, .9, fo=.25)), (.02, 0, src(389680, .02, .7, 1.1, fo=.4)), (.05, -2, leva(536187, 3, d, .7, [(0, .3), (.2, 1), (1.1, .5), (d, 0)])), (0, -3, ronco(d, 52, [(0, 0), (.2, 1), (1.1, .6), (d, 0)], 4))), .9, .17)


@som('nanami/bloqueia', -11.5)
def _():
    m = mix(1, (0, 1, src('bate8', 0, .9, .8)), (0, 1, src(434896, 0, .7, .75, fo=.3)), (0, 0, src(718668, 1.95, .4, 1)), (0, 2, boom(.5, 140, 48, 13, 6, 3)), (0, -6, sino(1, 420, 5)))
    return sala(reforca(m, 1.2, bate=[0]), .9, .16)


@som('nanami/hora_liga', -13)
def _():
    # hora extra: o relogio da parede bate as seis, a gravata desata e enrola no punho (1,6 s)
    d = 2.6
    tique = [(.0 + .25 * i, -7, src(212181, .28 if i % 2 else 1.18, .2, 1, fo=.1)) for i in range(7)]
    return sala(mix(d, (0, 2, src(219047, .05, 3, .8, fo=1.8)), (0, 1, grave(1.8, 45, 2, 3, .06)), (.2, 1, src(718668, .15, 1, .95, fo=.4)), (.75, 1, src(718668, 1.1, .8, 1, fo=.3)), (1.3, 1, src(388307, 4, .4, 1, fo=.2)), (.9, -2, ronco(1.5, [(0, 46), (.7, 66), (1.5, 40)], [(0, .1), (.7, 1), (1.5, 0)], 10)), *tique), 1.9, .24)


@som('nanami/hora_salto', -15)
def _():
    d = .9
    return sala(mix(d, (0, 1, src('soco_ar2', 0, .8, .7)), (0, 0, src('manto', 0, .8, .8)), (0, -1, leva(361487, 13, d, 1.1, [(0, .3), (.3, 1), (d, 0)])), (0, 0, boom(.35, 120, 50, 12, 7, 2.4))), .9, .16)


@som('nanami/hora_cai', -8)
def _():
    # o ultimo 7:3 e no chao: tudo afunda, e o sino de fim de expediente fica
    d = 4.2
    m = mix(d, (0, 2, src('exp3', 0, 4, .75, fo=2.6)), (0, 2, src(321477, .02, .9, .55)), (0, 6, grave(3.2, 33, 3.4, 3.8, .05)), (.03, 1, src('predio2', .1, 4, .85, fo=2.6)), (0, -2, src(219047, .05, 3.6, .55, fo=2.4)), *pedras(3, 16, -10, .3))
    return sala(reforca(m, 3.2, bate=[0]), 2, .21)


# ==================================================================================================== CHOSO

@som('choso/san_carga', -14.5)
def _():
    # o sangue junta entre as palmas e a pressao sobe por 2 s
    d = 2.3
    e = sobe(d, .15)
    return sala(mix(d, (0, 1, src(453769, .05, .7, .8, fo=.3)), (0, 1, sangue(d, e, .75, -6)), (0, -1, leva(581083, .1, 1.4, .9, [(0, 0), (1.4, .8)], hi=5000)), (0, 1, ronco(d, [(0, 42), (d, 86)], e, [(0, 4), (d, 26)])), (.3, -2, leva(536187, 1, d - .3, .7, [(0, .1), (d - .3, 1)]))), 1, .15)


@som('choso/san_jato', -10.8)
def _():
    # Sangue Perfurante: estampido e o jato continuo (0,75 a 2 s; some quando ele solta)
    d = 2.9
    e = [(0, 1), (2.1, .85), (2.5, .3), (d, 0)]
    m = mix(d, (0, 2, src(876006, 0, .7, .95, fo=.5, hi=6000)), (0, 1, src(800865, .05, .8, .9, fo=.4)), (0, 3, grave(1, 48, 3.2, 3.5, .06)), (0, 3, sangue(d, e, 1.35, 5)), (0, 0, leva(532823, .2, min(d, 2.9), .85, e, hi=6000)), (0, 0, ronco(d, 58, e, 25)))
    return sala(reforca(m, 1.4), 1, .15)


@serie('choso/respinga', -15.5, 3)
def _(k):
    return sala(mix(.7, (0, 0, src([195954, 406582, 55234][k], 0, .8, [.8, .75, .7][k], fo=.35)), (0, -2, src(207142, [.4, 2.2, 5][k], .5, .9, fo=.25))), .7, .14)


@som('choso/fura', -10.4)
def _():
    m = mix(1.1, (0, 1, src(504615, .05, .8, .8)), (0, 1, src(563315, 0, .7, .8)), (0, 3, grave(.9, 46, 3.2, 3.4, .06)), (0, 0, src('bate7', 0, .9, .8)), (.02, -1, src(739188, 1.3, .8, .9, fo=.4)))
    return sala(reforca(m, 1.6, bate=[0]), .8, .14)


@som('choso/nova_nasce', -14)
def _():
    # cinco bolas de sangue sobem e comecam a girar em volta dele
    d = 1.6
    gotas = [(.07 * i, -1, src(['veneno', 207142, 516643, 577880, 456806][i], [.02, .5, .6, 3, 2.1][i], .4, .9 + .06 * i, fo=.2)) for i in range(5)]
    return sala(mix(d, (0, 0, leva(577880, 5, d, 1, [(0, .2), (.4, 1), (d, 0)], hi=4500)), (.1, -1, leva(434101, 4, d - .1, .8, [(0, 0), (.4, 1), (d - .1, 0)], hi=2500)), (0, 0, boom(.8, 90, 42, 8, 4, 2.6)), *gotas), 1, .18)


@som('choso/nova_estoura', -8.8)
def _():
    # Supernova: as bolas estouram juntas em chumbo de sangue
    d = 2.2
    m = mix(d, (0, 2, src('shotgun', .02, 1.6, .8, fo=1, hi=7000)), (0, 1, src(344904, 0, 2, .85, fo=1)), (0, 5, grave(1.7, 41, 3.4, 3.7, .05)), (0, 1, src(55234, 0, 1.2, .7, fo=.6)), (.06, 0, src(739188, 1.2, 1.4, .8, fo=.8)), (0, 0, src('exp2', 0, 2, 1.15, fo=1.2)))
    return sala(reforca(m, 2.3, bate=[0]), 1.2, .17)


@serie('choso/nova_orbe', -12.5, 2)
def _(k):
    # uma bola entra na frente do golpe e estoura
    return sala(mix(.9, (0, 1, src([406582, 195954][k], 0, .9, .85, fo=.4)), (0, 1, src('soquinho', 0, .4, .7)), (0, 1, boom(.4, 140, 50, 13, 7, 2.8)), (.02, -2, src(568594, 0, .6, .8, fo=.3))), .8, .15)


@serie('choso/poca', -11, 2)
def _(k):
    # a poca vira agulha: espeto subindo e pingo caindo
    v = [1, .92][k]
    m = mix(1.4, (0, 1, src(474575, 0, .9, .8 * v)), (0, 1, src(395373, .05, .9, .8 * v, fo=.4)), (0, 1, src(739188, 1.2, .9, 1.1 * v, fo=.5)), (0, 2, grave(.9, 47 * v, 3, 3.4, .06)), (.25, -5, src(55234, .2, 1, .9, fo=.6)))
    return sala(reforca(m, 1.4, bate=[0]), .9, .16)


@som('choso/laco_voa', -14)
def _():
    # a corda de sangue sai da mao: chicote molhado, ate 0,4 s
    d = .8
    return sala(mix(d, (0, 1, src(800865, .1, .6, 1, fo=.3)), (0, 1, src('chicote', .05, .7, .8, fo=.35)), (0, 0, leva(207142, 3, d, 1.3, [(0, .6), (.3, 1), (d, 0)]))), .8, .15)


@som('choso/laco_prende', -11.8)
def _():
    # enrola, aperta e endurece
    m = mix(1.2, (0, 2, src('chicotada4', .02, .8, .8, fo=.4)), (0, 1, src(516643, .5, .5, .9, fo=.2)), (.06, 1, src(536187, 5, .7, .8, fo=.3)), (0, 2, boom(.5, 130, 46, 12, 6, 2.8)), (.25, -1, src(452645, 1.2, .7, .7, fo=.4)))
    return sala(reforca(m, 1.1, bate=[0]), .9, .16)


@som('choso/laco_puxa', -13.5)
def _():
    # puxa pelo ar em 0,3 s
    d = .75
    return sala(mix(d, (0, 1, dobra(717913, 3, .5, [(0, .9), (.4, 1.9), (.5, 1.9)], [(0, .4), (.3, 1), (.5, 0)])), (0, 1, src('soco_ar2', 0, .7, .75)), (0, 0, leva(207142, 5, .6, 1.5, [(0, .5), (.25, 1), (.6, 0)]))), .8, .15)


@som('choso/laco_bate', -10)
def _():
    m = mix(1.4, (0, 2, src(504626, .02, 1.2, .85, fo=.6)), (0, 1, src('soco3', 0, .9, .8)), (0, 3, grave(1.1, 44, 3.2, 3.5, .06)), (.01, 0, src(406582, 0, .9, .75, fo=.5)))
    return sala(reforca(m, 1.8, bate=[0]), 1, .16)


@som('choso/max_carga', -12.8)
def _():
    # tudo que ele tem: 2 s de sangue saindo do corpo, coracao cada vez mais rapido
    d = 2.1
    e = sobe(d, .15)
    bate = [(t, 1, src(588575, 0, .55, .9 + .12 * t, fo=.25)) for t in (0, .5, .92, 1.27, 1.56, 1.8)]
    return sala(mix(d, (0, 2, sangue(d, e, .7, -3)), (0, 0, leva(844329, 8, d, .6, e)), (0, 2, ronco(d, [(0, 38), (d, 72)], e, [(0, 4), (d, 25)])), (0, -2, leva(536187, 0, d, .6, e)), *bate), 1.1, .16)


@som('choso/max_jato', -8.8)
def _():
    # o jato gigante varre de um lado ao outro em 1,6 s, cortando pedra
    d = 3
    e = [(0, 1), (1.5, .9), (1.9, .3), (d, 0)]
    m = mix(d, (0, 2, src('canhao1', 0, 2.6, .8, fo=1.6)), (0, 4, sangue(d, e, 1, 5)), (0, 2, leva(532823, .2, 2.9, .6, e, hi=5000)), (0, 5, grave(2.2, 38, 2.8, 3.7, .08)), (.1, 1, leva(844329, 3, 2.4, .9, [(0, 0), (.2, 1), (1.4, .9), (2.4, 0)])), (0, 2, ronco(d, 46, e, 19)), *pedras(1.7, 9, -12, .2))
    return sala(reforca(m, 2.2), 1.4, .17)


@som('choso/max_espinhos', -9)
def _():
    # o rastro inteiro explode em espinhos de sangue
    d = 2.2
    esp = [(.035 * i, -2 - .5 * i, src([474575, 395373, 'katana', 504615][i % 4], .03, .6, .75 + .05 * i, fo=.3)) for i in range(8)]
    m = mix(d, (0, 2, src(344904, 0, 2, .8, fo=1)), (0, 4, grave(1.6, 40, 3.3, 3.6, .05)), (0, 1, src(522099, 0, 1.2, .8, fo=.6)), (.05, 0, src(55234, 0, 1.2, .65, fo=.7)), *esp)
    return sala(reforca(m, 2.2, bate=[0]), 1.3, .18)


@som('choso/met_molda', -14.5)
def _():
    # a bola grande endurece na mao: 0,35 s
    d = .7
    return sala(mix(d, (0, 1, src(516643, .5, .6, .75, fo=.3)), (0, 0, leva(577880, 2, d, 1.2, [(0, .3), (.33, 1), (d, 0)], hi=4500)), (.12, 0, src(452645, 1.2, .5, .7, fo=.25)), (0, 0, boom(.5, 100, 44, 10, 5, 2.6))), .8, .15)


@som('choso/met_voo', -14)
def _():
    # sobe, para e cai: ate 1,6 s
    d = 2.2
    e = [(0, .8), (.6, .5), (1.6, 1), (d, 0)]
    return sala(mix(d, (0, 2, src('joga2', .02, 1, .75, fo=.6)), (0, 1, leva(434101, 3, d, .75, e, hi=2800)), (0, 0, leva(675708, 4, d, .8, e)), (0, 0, ronco(d, [(0, 54), (.7, 46), (d, 66)], e, 12))), 1, .16)


@som('choso/met_cai', -8.7)
def _():
    d = 2.7
    m = mix(d, (0, 2, src('exp1', 0, 2.8, .78, fo=1.8)), (0, 5, grave(2.1, 38, 3.4, 3.7, .05)), (0, 2, src(344904, 0, 2.1, .75, fo=1.1)), (.02, 1, src(55234, 0, 1.2, .6, fo=.7)), (.02, 0, src(711657, 0, 2, .8, fo=1.2)), *pedras(1.6, 8, -12, .2))
    return sala(reforca(m, 2.6, bate=[0]), 1.5, .18)


# ==================================================================================================== TODO

def palma(v=1.0, funda=0.0):
    """A palma do Boogie Woogie: duas maos de verdade batendo, secas na frente, e o peito dele atras."""
    return mix(1.2, (0, 2, src(561119, 0, .8, .82 * v)), (0, 1, src(561092, 0, .8, .74 * v, fo=.5)), (0, 0, src(463686, 0, .9, .68 * v, fo=.5)), (0, 1 + funda, boom(.5, 165 * v, 58, 15, 7, 3)))


@serie('todo/palma', -11, 3)
def _(k):
    # palma da troca simples: seca, e o lugar trocado e so um ar que muda de lado
    v = [1, 1.05, .95][k]
    return sala(mix(1.2, (0, 0, palma(v)), (.02, -5, src('warp', .1, .8, 1.1 * v, fo=.4))), 1.5, .26)


@som('todo/palma_grande', -9.4)
def _():
    # a palma que troca tudo: o ar estoura em volta
    m = mix(2, (0, 1, palma(.86, 3)), (0, 1, src(785927, .02, 1.8, 1.1, fo=1.1)), (0, 3, grave(1.3, 44, 3.2, 3.5, .05)), (.02, -2, src('warp', .08, 1.2, .8, fo=.6)))
    return sala(reforca(m, 1.8, bate=[0]), 2, .28)


@som('todo/palma_falsa', -12)
def _():
    # a palma falsa: so a palma, sem ar nenhum mudando de lugar, e o susto
    return sala(mix(1.1, (0, 1, palma(1.12)), (.12, -5, src(588575, 0, .8, 1.1, fo=.4))), 1.5, .24)


@som('todo/segura', -19)
def _():
    # as maos a um dedo de bater: 3 s de tensao no ar
    d = 3.2
    e = [(0, 0), (.3, .7), (2.6, 1), (d, 0)]
    return sala(mix(d, (0, 0, leva(141139, 8, d, 1.1, e, hi=2000)), (0, 0, ronco(d, [(0, 48), (d, 60)], e, 6)), (0, -3, leva(536187, 1, d, .7, e))), 1.2, .2)


@som('todo/aberto', -10.4)
def _():
    # o golpe em quem perdeu a direcao: critico
    m = mix(1.1, (0, 2, src('bate3', 0, 1, .85)), (0, 1, src('socao', 0, 1, .85)), (0, 3, grave(.9, 47, 3.3, 3.5, .06)), (0, -2, src(124971, .02, .6, .9, fo=.3)))
    return sala(reforca(m, 1.8, bate=[0]), .9, .15)


@som('todo/qc_salta', -15.5)
def _():
    d = .7
    return sala(mix(d, (0, 0, src('passo', 0, .5, .9, fo=.2)), (0, 1, src('soco_ar2', 0, .7, .75)), (0, 0, src('manto', 0, .5, .9))), .8, .15)


@som('todo/qc_soco', -8.7)
def _():
    # o punho dele no chao: a terra arranca em blocos
    d = 3
    m = mix(d, (0, 2, src('terra2', .02, 3, .8, fo=1.8)), (0, 1, src('soco3', 0, 1, .65)), (0, 5, grave(2.2, 38, 3.4, 3.7, .05)), (0, 1, src(512243, .02, 1.4, .75, fo=.7)), (.05, 1, src(488660, .3, 2.6, .9, fo=1.6)), *pedras(2, 14, -9, .5))
    return sala(reforca(m, 2.7, bate=[0]), 1.4, .17)


@som('todo/salto_voa', -14)
def _():
    # empurra o chao e voa baixo: ate 0,9 s de vento
    d = 1.3
    return sala(mix(d, (0, 1, src('soco_m', 0, .7, .7)), (0, 1, src(332058, 0, .7, .75)), (0, 1, boom(.5, 130, 46, 12, 6, 2.6)), (.03, 0, leva(361487, 15, d, 1, [(0, .4), (.4, 1), (.9, .8), (d, 0)])), (0, 0, src('dash', 0, 1.2, .8, fo=.6))), 1, .16)


@som('todo/salto_cai', -8)
def _():
    # desce no soco e a onda abre o chao em roda (0,35 s)
    d = 3.8
    anel = [(.07 * i, -1 - .6 * i, src([711657, 'racha', 522099, 'terra1', 321477][i], .02, .8, .7 + .05 * i, fo=.4)) for i in range(5)]
    m = mix(d, (0, 2, src('penhasco', .1, 3.6, .85, fo=2.2)), (0, 2, src('chutao', 0, 1.2, .6)), (0, 6, grave(2.9, 34, 3.4, 3.8, .05)), (0, 1, src('exp4', 0, 3, .75, fo=2)), *anel, *pedras(2.6, 16, -9, .5))
    return sala(reforca(m, 3.1, bate=[0]), 1.8, .19)


@som('todo/ped_corre', -15)
def _():
    # corre ate a pedra: tres passos pesados em 0,35 s
    d = .7
    return sala(mix(d, (0, 0, src('passo', 0, .4, .85, fo=.15)), (.13, 1, src('passo', 0, .4, .8, fo=.15)), (.26, 1, src('passo', 0, .4, .9, fo=.15)), (0, 0, src('soco_ar2', 0, .6, .8)), (0, -2, leva(361487, 9, d, 1.1, [(0, .3), (.3, 1), (d, 0)]))), .7, .13)


@serie('todo/soco', -9.4, 2)
def _(k):
    # o soco inteiro dele, de corpo parado no punho
    v = [1, .9][k]
    m = mix(1.6, (0, 2, src(['socao', 'soco3'][k], 0, 1.2, .75 * v)), (0, 2, src(['bate7', 'bate6'][k], 0, 1, .8 * v)), (0, 4, grave(1.3, 43 * v, 3.4, 3.6, .05)), (0, 0, src(['soco_lento1', 'soco_lento3'][k], 0, 1.4, 1, fo=.7)), (.005, -1, src(785927, .03, 1, 1.3, fo=.6)))
    return sala(reforca(m, 2.2, bate=[0]), 1.1, .16)


@som('todo/bf_arranca', -12.5)
def _():
    # enfia a mao, arranca a pedra (0) e joga reto para cima (0,3 s)
    d = 1.6
    m = mix(d, (0, 1, src(844329, 1, .4, 1, fo=.15)), (0, 1, src(332058, 0, .7, .65)), (.3, 2, src('joga2', .02, 1.4, .65, fo=.8)), (.3, 1, src('terra1', .05, 1.2, .9, fo=.7)), (.3, 2, grave(1, 45, 2.8, 3.3, .06)), (.33, -1, leva(675708, 6, 1.2, .8, [(0, 1), (1.2, 0)])))
    return sala(reforca(m, 1.4, bate=[0, .3]), 1.1, .17)


@som('todo/bf_pula', -13)
def _():
    d = .9
    return sala(mix(d, (0, 1, src('soco_m', 0, .7, .75)), (0, 1, src('dash', 0, 1, .85, fo=.5)), (0, 0, src('soco_ar1', 0, .7, .75)), (0, 1, boom(.5, 120, 46, 12, 6, 2.6))), .9, .16)


@som('todo/bf_toca', -11)
def _():
    # encostou: tudo fica lento por 0,6 s, o coracao e a faisca preta presa no punho
    d = .85
    m = mix(d, (0, 2, src('soco_lento4', 0, .9, .8, fo=.4)), (0, 2, src('soco3', 0, .8, .6)), (0, 3, grave(.8, 40, 3, 3.6, .2)), (.05, -1, leva(871766, 2, .8, .8, [(0, .1), (.55, 1), (.8, 0)])), (.05, 0, ronco(.8, [(0, 40), (.6, 82)], [(0, .1), (.55, 1), (.8, 0)], 20)), (.28, 1, src(588575, 0, .5, .75, fo=.2)))
    return sala(m, 1.2, .18)


@som('todo/bf_solta', -7.6)
def _():
    # o Black Flash do Todo: mais pedra e mais peito que o do Itadori
    d = 4
    m = mix(d, (0, 2, raio_negro(3, .72)), (0, 2, src('exp3', 0, 3.8, .8, fo=2.4)), (0, 7, grave(3.2, 33, 3.6, 3.9, .05)), (0, 1, src(840628, .1, 3, .85, fo=2)), (0, 1, src('socao', 0, 1.2, .55)), (.05, 0, src(512243, .1, 3, .8, fo=1.8)), *pedras(2.6, 12, -11, .4))
    return sala(reforca(m, 3.4, bate=[0]), 2, .21)


@som('todo/bb_chuta', -10.4)
def _():
    # 0,15 s: o pe pega na pedra e ela vira bala
    m = mix(1.3, (0, 2, src('chutao', 0, 1.2, .75)), (0, 1, src(385938, 0, .7, .75)), (0, 3, grave(1, 45, 3.2, 3.5, .06)), (.01, 1, src(332059, .02, 1.2, .8, fo=.6)), (.03, 0, src('joga1', 0, 1, .7, fo=.5)))
    return sala(reforca(m, 1.8, bate=[0]), 1, .16)


@som('todo/bb_voo', -14.5)
def _():
    # a pedra voando: ate 2,3 s
    d = 2.8
    e = firme(d, .08, .5)
    return sala(mix(d, (0, 1, leva(675708, 9, d, .85, e)), (0, 0, leva(434101, 4, d, .7, e, hi=2500)), (0, 1, ronco(d, 50, e, 15)), (0, -3, leva(488660, .5, d, .8, e))), .9, .15)


@som('todo/bfg_carga', -13.5)
def _():
    # 0,4 s: o corpo todo aperta
    d = .48
    return sala(mix(d, (0, 0, leva(536187, 6, d, .8, [(0, .3), (d, 1)])), (0, 1, src(588575, 0, .45, .85, fo=.15)), (0, -1, leva(871766, 5, d, .9, [(0, .1), (d, 1)])), (0, 1, ronco(d, [(0, 44), (d, 80)], [(0, .2), (d, 1)], 18))), .8, .14)


@som('todo/bfg_corre', -11.5)
def _():
    # arranca de uma vez e corta 50 blocos: ate 1,15 s (some quando encosta)
    d = 1.9
    e = [(0, 1), (1.15, .85), (d, 0)]
    m = mix(d, (0, 2, src('launch', .02, 1.8, 1, fo=1)), (0, 1, src('soco_m', 0, .8, .65)), (0, 2, grave(1.1, 45, 2.8, 3.4, .07)), (0, 1, leva(675708, 11, d, 1.1, e)), (0, -1, leva(871766, 3, d, 1, e)), (0, 0, ronco(d, 60, e, 23)))
    return sala(m, 1.1, .16)


@som('todo/bfg_bate', -10)
def _():
    # o punho para no corpo: 0,7 s de raio negro estalando, com dois trancos (0,25 e 0,5 s)
    d = .95
    m = mix(d, (0, 2, src('soco3', 0, 1, .65)), (0, 1, src('bate7', 0, .9, .75)), (0, 3, grave(.8, 42, 3.4, 3.6, .1)), (.25, 1, src('raio1', .05, .7, .85, fo=.3)), (.25, 1, boom(.3, 130, 45, 13, 7, 3)), (.5, 2, src('raio2', .02, .8, .8, fo=.3)), (.5, 1, boom(.4, 130, 42, 13, 6, 3)), (0, -2, leva(675760, 11, d, .9, [(0, .4), (.7, 1), (d, 0)])))
    return sala(m, .9, .15)


@som('todo/bfg_solta', -7.8)
def _():
    d = 3.8
    m = mix(d, (0, 2, raio_negro(2.8, .8)), (0, 2, src('grande2', 0, 3.6, .75, fo=2.3)), (0, 7, grave(3, 34, 3.6, 3.9, .05)), (0, 1, src('choque1', .04, 1.2, .65)), (0, 1, src(814053, .02, 3, .9, fo=2)), *pedras(2.4, 12, -11, .3))
    return sala(reforca(m, 3.3, bate=[0]), 1.9, .2)


@serie('todo/pedra_cai', -14, 3)
def _(k):
    # um bloco dele aterrissa
    v = [1, .88, 1.12][k]
    return sala(mix(.8, (0, 1, src([332058, 385938, 'casa2'][k], 0, .8, .8 * v, fo=.3)), (0, 0, src('terra1', .05, .7, 1.1 * v, fo=.35)), (0, 1, boom(.35, 110, 46, 12, 7, 2.6))), .7, .13)


@serie('todo/pedra_quebra', -12, 2)
def _(k):
    return sala(mix(1.2, (0, 1, src([711657, 522099][k], .02, 1.2, .95, fo=.6)), (0, 0, src('racha', .1 + .4 * k, .9, 1, fo=.4)), (0, 1, boom(.4, 130, 48, 13, 7, 2.8)), *pedras(.8, 5, -9, .08, 1, 1.1)), .8, .15)


# ==================================================================================================== NOBARA

def prego(v=1.0):
    """Prego pequeno que canta."""
    return sino(.7, 2350 * v, 8, ((1, 1), (1.52, .5), (2.76, .4), (5.4, .15)))


@som('nobara/prego_bate', -11.8)
def _():
    # o martelo pega nos tres pregos no ar: tac-tac-tac e eles saem
    m = mix(.9, (0, 2, src(554012, .02, .8, 1.15, fo=.4)), (0, 1, src(233634, .15, .6, .9, fo=.3)), (.02, 0, src(233634, .15, .6, 1.05, fo=.3)), (.04, -1, src(233634, .15, .6, 1.2, fo=.3)), (0, 1, boom(.3, 180, 65, 18, 10, 2.8)), (.03, -2, src(384917, .3, .7, 1.1, fo=.3)), (0, -10, prego()))
    return sala(m, .8, .16)


@som('nobara/prego_joga', -15)
def _():
    return sala(mix(.6, (0, 1, src(384917, .3, .6, 1.25, fo=.25)), (0, 0, src('golpe1', .06, .3, 1.5, fo=.12)), (0, -8, prego(1.1))), .7, .15)


@serie('nobara/prego_crava', -12.5, 3)
def _(k):
    # entra no corpo
    v = [1, 1.08, .94][k]
    return sala(mix(.7, (0, 1, src(474575, 0, .6, 1.2 * v, fo=.3)), (0, 0, src(395373, .05, .4, 1.3 * v, fo=.2)), (0, 0, src('soquinho', 0, .4, .9 * v)), (0, 0, boom(.25, 170, 70, 17, 11, 2.6)), (0, -11, prego(.9 * v))), .7, .14)


@serie('nobara/prego_chao', -16, 3)
def _(k):
    # entra no chao ou na parede
    v = [1, 1.1, .92][k]
    return sala(mix(.5, (0, 0, src(379013, [.48, 1.58, 2.78][k], .4, 1.1 * v, fo=.18)), (0, -2, src(233634, .15, .3, 1.3 * v, fo=.15)), (0, -9, prego(1.2 * v))), .6, .14)


@som('nobara/grampo', -14)
def _():
    # estala os dedos e os pregos respondem: um canto de metal que aperta
    d = .8
    return sala(mix(d, (0, 1, src(561092, 0, .4, 1.5, fo=.15)), (.02, -2, sino(.75, 1480, 5, ((1, 1), (1.52, .6), (2.76, .5)))), (.02, -5, sino(.75, 1567, 5)), (0, -1, leva(215571, 3, .7, 1.8, [(0, .1), (.2, 1), (.7, 0)]))), 1, .2)


@serie('nobara/grampo_estoura', -10.8, 3)
def _(k):
    # Grampo: a energia estoura de dentro do prego, curta e seca
    v = [1, 1.1, .9][k]
    m = mix(1.1, (0, 1, src(['exp2', 'exp1', 'exp4'][k], 0, 1.3, 1.35 * v, fo=.8)), (0, 1, src(554012, .02, .7, .8 * v, fo=.4)), (0, 2, grave(.8, 50 * v, 3.2, 3.4, .06)), (0, -8, prego(.7 * v)), (.01, -2, src(406582, 0, .7, 1.1, fo=.3)))
    return sala(reforca(m, 1.4, bate=[0]), .9, .15)


@som('nobara/res_prepara', -13.5)
def _():
    # a boneca de palha na mao, o prego em cima dela, e o martelo desce em 0,65 s
    d = 1.3
    return sala(mix(d, (0, 0, src(339050, .05, .5, .8, fo=.2)), (.2, 0, src(339050, .8, .5, .75, fo=.2)), (.12, -3, src(259554, .3, .6, 1.4, fo=.3)), (0, 0, leva(141139, 10, .75, 1.2, [(0, .1), (.6, 1), (.75, 0)], hi=2500)), (.48, 0, src('golpe3', .1, .4, .9, fo=.12)), (.65, 3, src(554012, .02, .9, .9, fo=.5)), (.65, 1, src(342542, 0, .5, .85, fo=.25)), (.65, 2, boom(.5, 150, 50, 13, 6, 3))), 1.1, .19)


@som('nobara/res_espinhos', -9.4)
def _():
    # Ressonancia: os espinhos abrem de dentro para fora, e o prego canta no corpo todo
    d = 2.2
    esp = [(.03 * i, -2, src([474575, 395373, 'katana', 504615, 'corta'][i], .03, .6, .8 + .07 * i, fo=.3)) for i in range(5)]
    m = mix(d, (0, 2, src(607909, 1.2, .9, .8, fo=.4)), (0, 4, grave(1.6, 41, 3.4, 3.6, .05)), (0, 1, src('bate6', 0, 1, .75)), (0, -5, sino(2, 392, 2.6, ((1, 1), (1.5, .5), (2.76, .5), (5.4, .3)))), (.01, 0, src(344904, .1, 1.4, .9, fo=.8)), *esp)
    return sala(reforca(m, 2, bate=[0]), 1.5, .21)


@som('nobara/martelada', -9.8)
def _():
    # o martelo no prego, o prego no corpo
    m = mix(1.3, (0, 2, src(554012, .02, 1, .75, fo=.6)), (0, 2, src('bate6', 0, 1, .85)), (0, 3, grave(1, 46, 3.4, 3.5, .06)), (.005, 1, src(474575, 0, .7, .9, fo=.3)), (0, -9, prego(.6)))
    return sala(reforca(m, 1.8, bate=[0]), 1, .16)


@som('nobara/tri_joga', -13)
def _():
    # o martelo espalha um punhado de pregos
    solta = [(.03 + .035 * i, -7 + 3 * R(), src(233634, .15, .3, 1.2 + .5 * R(), fo=.12)) for i in range(9)]
    return sala(mix(.8, (0, 2, src(554012, .02, .6, 1.25, fo=.3)), (0, 0, boom(.25, 170, 70, 18, 11, 2.6)), (0, 0, src('swish', .05, .5, 1.1, fo=.2)), *solta), .8, .16)


@som('nobara/rec_chama', -13)
def _():
    # os pregos do chao se soltam, ficam em pe no ar (0,2 s) e voam
    d = 1.1
    tine = [(.02 * i, -8 + 3 * R(), sino(.5, 1900 + 900 * R(), 9, ((1, 1), (1.52, .5), (2.76, .3)))) for i in range(10)]
    return sala(mix(d, (0, 0, src(561092, 0, .4, 1.4, fo=.15)), (0, 0, leva(871034, .02, .5, .8, [(0, 1), (.5, 0)])), (.2, 1, src('joga1', 0, .9, 1.2, fo=.4)), (.2, 0, src('dash', 0, .9, 1.25, fo=.4)), *tine), .9, .18)


@som('nobara/com_crava', -11)
def _():
    # crava o prego na propria mao: 8 s de dor dividida comecam
    d = 1.8
    m = mix(d, (0, 2, src(554012, .02, .9, .95, fo=.5)), (0, 1, src(504615, .05, .6, 1)), (0, 2, grave(1.2, 44, 3, 3.4, .06)), (.02, -3, sino(1.7, 415, 2.8, ((1, 1), (1.5, .5), (2.76, .4)))), (.3, 0, src(588575, 0, 1.2, .8, fo=.6)), (.05, -2, src(568594, 0, .7, .8, fo=.3)))
    return sala(reforca(m, 1.3, bate=[0]), 1.5, .22)


@serie('nobara/com_volta', -12.5, 2)
def _(k):
    # o que ela levou volta pelo fio
    v = [1, 1.09][k]
    return sala(mix(1, (0, 1, src('soquinho', 0, .4, .75 * v)), (0, 0, src(474575, 0, .6, .9 * v, fo=.3)), (0, 1, boom(.4, 130, 48, 13, 7, 2.8)), (0, -4, sino(.9, 466 * v, 5, ((1, 1), (1.5, .5), (2.76, .4))))), 1.3, .21)


@som('nobara/com_final', -8.4)
def _():
    # a ultima martelada: tudo que ficou no fio estoura em quem estiver preso
    d = 3.2
    esp = [(.03 * i, -1, src(['espadao', 474575, 395373, 504615, 'corta', 'katana'][i], .03, .7, .7 + .06 * i, fo=.35)) for i in range(6)]
    m = mix(d, (0, 2, src(554012, .02, 1.1, .6, fo=.6)), (0, 2, src('exp3', 0, 3, .95, fo=2)), (0, 6, grave(2.4, 37, 3.5, 3.8, .05)), (0, -3, sino(3, 311, 1.7, ((1, 1), (1.5, .5), (2.76, .5), (5.4, .3)))), (.01, 1, src(344904, 0, 2, .75, fo=1.1)), *esp)
    return sala(reforca(m, 2.7, bate=[0]), 2, .23)


# ==================================================================================================== MIWA

def aco_fino(d, v=1.0, k=5):
    """A katana dela cantando: longe, fina e limpa."""
    return sino(d, 1870 * v, k, ((1, 1), (1.51, .5), (2.76, .5), (4.1, .2)))


@som('miwa/postura', -18)
def _():
    # a mao no cabo: o mundo cala, 1,15 s de respiro e a lamina quase saindo
    d = 1.6
    e = [(0, .1), (.7, 1), (1.2, .9), (d, 0)]
    return sala(mix(d, (0, 0, src(417033, .1, .5, .8, fo=.25)), (0, -2, src(388307, 6, .4, 1, fo=.2)), (0, 0, leva(215571, 1, d, 1.1, e)), (0, -1, leva(141139, 14, d, 1.2, e, hi=1500))), 1.4, .24)


@som('miwa/sino', -15)
def _():
    # agora: uma gota de agua e um sino de vidro (so ela ouve)
    return sala(mix(1.4, (0, 1, src(395259, .02, .7, 1.15, fo=.4)), (0, -2, src(501168, .42, 1.6, 1.1, fo=1.1))), 1.6, .26)


@serie('miwa/clique', -16.5, 3)
def _(k):
    # a guarda encosta na bainha: tchic
    v = [1, 1.06, .95][k]
    return sala(mix(.6, (0, 1, src(107590, .28, .3, 1.05 * v, fo=.12)), (.0, 0, src(56264, .28, .3, 1.1 * v, fo=.12)), (0, -11, aco_fino(.5, 1.2 * v, 9))), 1.1, .22)


@serie('miwa/saque', -12.8, 2)
def _(k):
    # o saque: a lamina sai da bainha e ja passou
    v = [1, 1.08][k]
    return sala(mix(.9, (0, 1, src(417035, .05, .6, 1.2 * v, fo=.25)), (0, 1, src(['katana', 370204][k], .05, .8, 1.05 * v, fo=.35)), (.01, 0, src('golpe2', .08, .45, 1.2 * v, fo=.2)), (0, -10, aco_fino(.9, v))), 1, .19)


@som('miwa/saque_p', -10.4)
def _():
    # Batto Perfeito: o ar abre junto, 7 blocos
    m = mix(1.6, (0, 2, src('espadao', .02, 1.2, 1.05, fo=.6)), (0, 1, src(417035, .05, .6, 1.05, fo=.25)), (0, 1, src(512785, .02, 1, 1, fo=.5)), (0, 2, grave(1, 50, 3, 3.3, .06)), (.02, -1, src(785927, .03, 1.3, 1.4, fo=.8)), (0, -7, aco_fino(1.6, .9, 3)))
    return sala(reforca(m, 1.2, bate=[0]), 1.6, .23)


@serie('miwa/corta', -11.3, 3)
def _(k):
    # o corte abre no corpo
    v = [1, 1.07, .94][k]
    m = mix(.9, (0, 1, src(['corta', 574821, 'espada5'][k], [0, 0, .06][k], .8, 1.05 * v, fo=.4)), (0, 0, src(504615, .1, .5, 1.05 * v)), (0, 1, boom(.4, 160, 55, 15, 8, 2.8)), (0, -9, aco_fino(.9, 1.1 * v)))
    return sala(reforca(m, .8, bate=[0]), .9, .17)


@som('miwa/corta_p', -9.2)
def _():
    m = mix(1.8, (0, 2, src('espadao', 0, 1.4, .82, fo=.8)), (0, 1, src('corta', 0, .9, .8)), (0, 1, src(522168, .1, 1, 1, fo=.5)), (0, 4, grave(1.4, 43, 3.3, 3.5, .05)), (0, -7, aco_fino(1.8, .8, 3)))
    return sala(reforca(m, 1.9, bate=[0]), 1.4, .2)


@som('miwa/dom_abre', -12.5)
def _():
    # Dominio Simples: a ponta do pe risca o circulo e a agua parada se espalha
    d = 2
    return sala(mix(d, (0, 1, src(395258, .28, 1.6, .8, fo=1)), (0, 0, src(259554, .2, .7, 1.2, fo=.35)), (0, 1, grave(1.2, 52, 2, 3, .06)), (.02, -1, src(616335, 0, 2.4, 1.1, fo=1.6)), (0, -3, leva(361487, 12, 1.5, .9, [(0, .2), (.2, 1), (1.5, 0)]))), 1.9, .28)


@som('miwa/dom_fecha', -16)
def _():
    d = 1.2
    return sala(mix(d, (0, 0, dobra(616335, .2, 1.1, [(0, 1.1), (1.1, .7)], [(0, 1), (1.1, 0)])), (0, 0, src(395258, .28, .8, .65, fo=.5))), 1.5, .26)


@serie('miwa/tiro_corta', -12.5, 2)
def _(k):
    # um tiro partido no ar
    v = [1, 1.1][k]
    return sala(mix(.9, (0, 1, src(['katana', 370204][k], .05, .7, 1.25 * v, fo=.3)), (0, 0, src(434896, 0, .6, 1.3 * v, fo=.25)), (0, 0, boom(.25, 170, 70, 17, 10, 2.6)), (0, -7, aco_fino(.9, 1.3 * v))), 1, .19)


@som('miwa/feixe_abre', -11.5)
def _():
    # o feixe parte em dois na lamina
    d = 1.3
    return sala(mix(d, (0, 1, src(471095, .88, .9, .85, fo=.5)), (0, 1, src(846415, 1, 1, 1, fo=.6)), (0, 1, boom(.5, 140, 50, 12, 6, 2.8)), (.02, 0, src('swish', .05, 1, .8, fo=.6)), (0, -6, aco_fino(1.3, .95, 4))), 1.2, .2)


@som('miwa/linha', -12)
def _():
    # Corte em Linha: 8 blocos em 0,15 s, e so depois o corte aparece
    d = 1.1
    return sala(mix(d, (0, 1, src(512785, .02, .9, 1.15, fo=.45)), (0, 1, src('dash', 0, 1, 1.15, fo=.4)), (0, 0, src(417035, .05, .5, 1.3, fo=.2)), (0, 0, boom(.35, 140, 55, 13, 7, 2.6)), (0, -10, aco_fino(1, 1.05))), 1.1, .2)


@som('miwa/contra_pose', -16)
def _():
    d = 1.5
    return sala(mix(d, (0, 1, src(417033, .2, .6, 1, fo=.3)), (.05, 0, leva(215571, 4, d, 1.3, [(0, 0), (.3, 1), (1.1, .6), (d, 0)])), (0, -8, aco_fino(1.2, .7, 3))), 1.4, .24)


@som('miwa/contra_apara', -11.5)
def _():
    return sala(mix(1, (0, 1, src(439540, 0, .6, 1, fo=.25)), (0, 1, src(434896, 0, .7, 1, fo=.3)), (0, 1, boom(.35, 150, 55, 14, 8, 2.8)), (.02, 0, src('warp', .1, .8, 1.3, fo=.3)), (0, -5, aco_fino(1, .9, 4))), 1.2, .21)


@som('miwa/lua_abre', -14)
def _():
    # Lua Partida: o circulo de 12 blocos abre e fica (ate 5 s), agua parada na noite
    d = 5.6
    e = [(0, .5), (.4, 1), (4.8, .8), (d, 0)]
    gotas = [(t, -6, src([395258, 395259][i % 2], [.28, .02][i % 2], 1, .8 + .08 * i, fo=.6)) for i, t in enumerate((1.3, 2.5, 3.6, 4.5))]
    return sala(mix(d, (0, 2, src(395258, .28, 1.8, .65, fo=1.2)), (0, 2, grave(1.8, 42, 2, 3, .06)), (0, 1, src(616335, 0, 4.5, .8, fo=3)), (0, 0, leva(449950, 8, d, .6, e, hi=1800)), (0, -1, leva(141139, 5, d, 1, e, hi=1200)), *gotas), 2.4, .3)


@serie('miwa/lua_marca', -16, 3)
def _(k):
    v = [1, 1.12, 1.26][k]
    return sala(mix(1.1, (0, 0, src(501168, .42, 1.2, 1.1 * v, fo=.8)), (0, 0, src(395259, .02, .5, v, fo=.3)), (0, -10, aco_fino(1, v))), 1.5, .26)


@som('miwa/lua_saque', -9.6)
def _():
    # um saque so, em volta inteira: a lamina passa por tudo antes do som
    d = 2.6
    m = mix(d, (0, 2, src('espadao', .02, 1.5, .9, fo=.8)), (0, 1, src(417035, .05, .6, .9, fo=.25)), (0, 1, dobra(846415, 1, 2, [(0, 1.3), (2, .7)], [(0, 1), (.4, .7), (2, 0)])), (0, 2, grave(1.6, 46, 2.8, 3.4, .06)), (.03, 0, src(785927, .03, 2.2, 1.1, fo=1.4)), (0, -6, aco_fino(2.6, .75, 2)))
    return sala(reforca(m, 1.2, bate=[0]), 2, .26)


@som('miwa/lua_corta', -8.6)
def _():
    # 0,2 s depois, tudo dentro do circulo se abre na mesma linha
    d = 3
    m = mix(d, (0, 2, src('espada6', .5, 1.6, .75, fo=1)), (0, 2, src(522168, .1, 1.4, .8, fo=.8)), (0, 5, grave(2.1, 38, 3.3, 3.7, .05)), (0, 1, src(711657, 0, 2.2, .85, fo=1.3)), (.05, 1, src(554148, 2, 2.6, .9, fo=1.6)), (0, -5, aco_fino(3, .6, 1.8)), *pedras(1.8, 9, -12, .15))
    return sala(reforca(m, 2.3, bate=[0]), 1.9, .23)


# ==================================================================================================== INUMAKI

def garganta(d, e, v=1.0, i=177292, a=.5):
    """A voz dele sem palavra nenhuma: tubo de didgeridoo, e o peito que treme."""
    return mix(d, (0, 1, leva(i, a, d, v, e, hi=2600)), (0, 0, leva(726861, .2, d, .9 * v, e, hi=1800)), (0, 1, ronco(d, 62 * v, e, 27)))


@serie('inumaki/para', -11.5, 2)
def _(k):
    # "pare": curto, corta o ar e volta como parede
    v = [1.15, 1.05][k]
    d = .9
    m = mix(d, (0, 2, garganta(d, [(0, .3), (.05, 1), (.22, .8), (.4, .1), (d, 0)], v)), (0, 1, src(785927, .05, .9, 1.5, fo=.5)), (0, 2, boom(.5, 150, 52, 13, 6, 3)))
    return sala(m, 1.5, .26)


@som('inumaki/prende', -11.5)
def _():
    # a ordem pega: o corpo trava
    m = mix(1.1, (0, 2, src('bate8', 0, .9, .7)), (0, 1, src(123253, .1, .7, .8, fo=.3)), (0, 2, grave(.9, 46, 3, 3.4, .06)), (.02, 0, leva(177292, 1, .9, 1.4, [(0, 1), (.9, 0)], hi=2200)))
    return sala(reforca(m, 1.2, bate=[0]), 1, .18)


@som('inumaki/esmaga_diz', -12)
def _():
    # "esmague": grave e longo, 0,2 s ate o peso cair
    d = 1
    return sala(mix(d, (0, 2, garganta(d, [(0, .4), (.08, 1), (.35, .7), (d, 0)], .75)), (0, 2, boom(.7, 100, 38, 9, 4, 3)), (0, -2, leva(568574, 1, d, .8, [(0, .3), (.2, 1), (d, 0)]))), 1.5, .25)


@som('inumaki/esmaga_cai', -8.7)
def _():
    # o peso inteiro em cima: o chao cede no formato do corpo
    d = 2.6
    m = mix(d, (0, 2, src('grav2', .5, 2.4, .85, fo=1.4)), (0, 2, src(504626, .02, 1.4, .65, fo=.8)), (0, 6, grave(2.1, 36, 3.4, 3.8, .05)), (0, 1, src(522099, 0, 1.3, .65, fo=.7)), (.02, 0, src(785927, .02, 2, .75, fo=1.2)), *pedras(1.4, 7, -13, .2))
    return sala(reforca(m, 2.7, bate=[0]), 1.4, .17)


@som('inumaki/esmaga_sangue', -10)
def _():
    m = mix(1.6, (0, 2, src(607909, 1.2, 1, .75, fo=.5)), (0, 1, src(344904, 0, 1.6, .8, fo=.8)), (0, 1, src(554597, 1, .8, .9, fo=.4)), (0, 2, grave(1, 44, 3, 3.4, .06)))
    return sala(reforca(m, 1.2, bate=[0]), .9, .15)


@som('inumaki/dorme_diz', -14)
def _():
    # "durma": baixo, comprido e macio
    d = 1.8
    return sala(mix(d, (0, 2, garganta(d, [(0, 0), (.3, 1), (.9, .7), (d, 0)], .62, 726861, .4)), (0, 0, src(616335, 0, 2.2, .6, fi=.05, fo=1.5)), (.1, -2, leva(121584, 2, d - .1, .8, [(0, 0), (.5, 1), (d - .1, 0)]))), 2, .3)


@som('inumaki/dorme_pega', -15)
def _():
    # a cabeca pesa: o som do mundo desce
    d = 2
    return sala(mix(d, (0, 1, dobra(449950, 10, 1.9, [(0, .9), (1.9, .45)], [(0, .3), (.3, 1), (1.9, 0)], hi=2200)), (0, 0, src(588575, 0, 1.4, .65, fo=.7)), (.7, -2, src(588575, 0, 1.4, .58, fo=.7)), (0, 0, leva(338344, 1.5, 1.8, .65, [(0, 0), (.5, 1), (1.8, 0)]))), 1.8, .28)


@som('inumaki/acorda', -11)
def _():
    m = mix(1, (0, 2, src('bate4', 0, 1, .85)), (0, 1, src('soco3', 0, .9, .85)), (0, 2, grave(.8, 48, 3.2, 3.4, .06)), (.03, -3, src(616335, 0, 1.2, 1.5, fo=.8)))
    return sala(reforca(m, 1.4, bate=[0]), 1, .16)


@som('inumaki/mega_liga', -14)
def _():
    # o megafone sobe e liga: clique e um fio de microfonia
    return sala(mix(1.3, (0, 1, src(556362, .15, .5, 1, fo=.2)), (0, 0, src(389680, .02, .4, 1.4, fo=.2)), (.12, -3, src(489566, .05, 1.1, .8, fo=.6))), .9, .17)


@som('inumaki/mega_voz', -9.6)
def _():
    # a palavra pelo megafone: a mesma garganta espremida na corneta, enorme
    d = 2
    e = [(0, .4), (.06, 1), (.6, .8), (1.1, .3), (d, 0)]
    m = mix(d, (0, 2, leva(177292, .5, d, .95, e, lo=350, hi=3400)), (0, 2, garganta(d, e, .85)), (0, -6, src(411441, .1, 1.4, .75, fo=.9)), (0, 4, grave(1.4, 44, 2.8, 3.6, .06)), (0, 1, src(785927, .03, 1.9, .9, fo=1.2)))
    return sala(reforca(m, 1.4, bate=[0]), 1.9, .27)


@som('inumaki/inspira', -14.5)
def _():
    # puxa o ar todo em 0,6 s
    d = .64
    return sala(mix(d, (0, 2, leva(394732, .3, d, 1.1, [(0, .2), (.5, 1), (d, .4)])), (0, 1, dobra(338344, 1.6, d, [(0, .8), (d, 1.5)], [(0, .1), (d, 1)])), (0, 0, leva(675708, 2, d, .9, [(0, .05), (d, 1)])), (0, 1, ronco(d, [(0, 36), (d, 58)], [(0, .1), (d, 1)], 8))), .8, .15)


@som('inumaki/grita', -7.8)
def _():
    # "suma": a frente da voz arranca o chao por 30 blocos, 1 s
    d = 3.6
    e = [(0, .6), (.05, 1), (.95, .8), (1.5, .3), (d, 0)]
    m = mix(d, (0, 2, garganta(d, e, .8)), (0, 2, src(785927, 0, 3.4, .7, fo=2.2)), (0, 7, grave(2.8, 34, 3.2, 3.8, .06)), (0, 2, src(814053, .02, 3.4, .8, fo=2.2)), (.1, 1, leva(655368, 2, 3, .85, [(0, .2), (.3, 1), (1, .8), (3, 0)])), (.05, 1, leva(675708, 14, 2.6, 1, [(0, .4), (.3, 1), (1.1, .7), (2.6, 0)])), *pedras(2.2, 14, -10, .15))
    return sala(reforca(m, 2.8), 2, .22)


@som('inumaki/explode_diz', -9.8)
def _():
    # "exploda": a palavra mais pesada
    d = 1.6
    m = mix(d, (0, 3, garganta(d, [(0, .5), (.06, 1), (.5, .8), (d, 0)], .66)), (0, 1, src(204912, .1, 1.3, .8, fo=.7, hi=2600)), (0, 4, grave(1.3, 40, 3, 3.6, .06)), (0, 1, src(785927, .03, 1.5, 1, fo=.9)))
    return sala(reforca(m, 1.6, bate=[0]), 1.8, .26)


@som('inumaki/incha', -13)
def _():
    # o corpo incha por dentro em 0,55 s
    d = .58
    e = [(0, .2), (d, 1)]
    return sala(mix(d, (0, 2, leva(676001, 1, d, .9, e)), (0, 1, leva(577880, 6, d, 1.2, e, hi=4000)), (0, 1, leva(536187, 7, d, .8, e)), (0, 1, ronco(d, [(0, 40), (d, 95)], e, [(0, 8), (d, 30)]))), .7, .13)


@som('inumaki/explode', -8.4)
def _():
    d = 2.6
    m = mix(d, (0, 2, src('exp4', 0, 3, .9, fo=1.8)), (0, 2, src(344904, 0, 2.1, .7, fo=1.1)), (0, 6, grave(2, 38, 3.5, 3.8, .05)), (0, 1, src(511194, .02, .9, .8, fo=.4)), (.02, 1, src(607909, 3, 1.2, .8, fo=.6)), (.15, -2, src(55234, 0, 1.2, .7, fo=.7)))
    return sala(reforca(m, 2.5, bate=[0]), 1.3, .17)


@som('inumaki/tosse', -14.5)
def _():
    # a garganta estoura: tosse rouca, abafada, e pinga sangue
    return sala(mix(1.4, (0, 1, src(489468, .85, .6, .85, fo=.25, hi=4000)), (.05, 0, src(568594, 0, .7, .8, fo=.3)), (.35, -3, src(145364, .15, .6, .8, fo=.25, hi=3500)), (.7, -5, src(55234, .3, .8, .9, fo=.5))), .8, .16)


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
