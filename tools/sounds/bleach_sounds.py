#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons das SubAlmas de Bleach (sounds/byakuya e rukia), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do Stark) + graves
sintetizados. As ferramentas sao as de gilgamesh_sounds.py e jinwoo_sounds.py.

Uso: python3 tools/sounds/bleach_sounds.py [byakuya | byakuya/senkei_crava | ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em bleach_fontes.md.

  Byakuya    petalas que sao laminas: centenas de cortes de metal miudo em cima de vento de verdade, e o sino do templo nos grandes.
  Rukia      gelo e neve: lago congelado estalando, taca, vento frio; cada coisa que quebra quebra diferente.
Nada de chiado sintetico que sobe e nada de fala. Os tempos sao os do codigo (ticks / 20). Todo som some aos poucos, menos os de EMENDA,
seguidos na hora por outro. As cargas e o rio de petalas sao tocados com MoveSound.held: acabam antes, sumindo, quando o golpe acaba.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from dragonball_sounds import firme, sobe
from gilgamesh_sounds import boom, mix, ronco, sala, src
from jinwoo_sounds import R, curve, grave, leva, pedras, reforca

SONS = {}
EMENDA = {'byakuya/gokei_fecha', 'byakuya/senkei_cerca', 'byakuya/senkei_voa', 'byakuya/haku_asas', 'byakuya/haku_voa', 'rukia/tsuki_risca',
          'rukia/hak_fura', 'rukia/shira_junta', 'rukia/riku_lanca', 'rukia/soren_canta', 'rukia/bankai_sobe'}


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


def vento(d, env, sp=1.0, a=2, **kw):
    """Vento gravado. Os trechos sao curtos e continuos, sem subida artificial."""
    return leva(675708, a, d, sp, env, **kw)


# ==================================================================================================== BYAKUYA

METAL = [(816734, .05, .16), (816734, .9, .14), (816734, 2.2, .14), (816734, 3.6, .16), (873866, .3, .16), (873866, 1.0, .18), (873866, 3.2, .16), (873866, 5.0, .2),
         (842173, .36, .16), (815763, 2.25, .25), (815763, 4.0, .2), (802591, .5, .2), (802591, 2.4, .2), (802591, 5.3, .2), (802591, 11.0, .2), (676381, .05, .3), (846415, 1.2, .2)]


def petalas(d, env, porseg=34, v=1.0, ganho=-9):
    """As mil laminas: pedacinhos de metal e de vidro, cada um num tom, tao juntos que viram um rio. env desenha o volume e a densidade."""
    c = []
    for i in range(int(d * porseg)):
        t = d * (i + R()) / int(d * porseg)
        e = float(curve(d, env)[min(int(t * g.SR), int(d * g.SR) - 1)])
        if e < .06 or R() > .35 + .65 * e:
            continue
        i_, a, n = METAL[int(R() * len(METAL))]
        c.append((t, ganho - 9 * R() - 12 * (1 - e), src(i_, a, n, v * (.95 + .9 * R()), lo=700, fo=.6 * n)))
    return c


@som('byakuya/senbon_solta', -14)
def _():
    # "Chire": a lamina canta e se desfaz em petalas (0,15 s)
    d = 1.3
    m = mix(d, (0, 1, src(22426, 0, 1.4, .8, fo=1)), (0, 0, src(320521, 0, .9, .9, fo=.6)), (.1, -1, leva(874686, 1.1, 1.1, 1, [(0, .2), (.3, 1), (1.1, 0)])), (.05, 0, vento(1.2, [(0, 0), (.25, 1), (1.2, 0)])),
            *petalas(d, [(0, 0), (.15, .3), (.4, 1), (d, .1)], 30))
    return sala(m, 1.2, .2)


@som('byakuya/senbon_rio', -14.5)
def _():
    # o rio de petalas correndo: ate 7 s de tecla segurada; some quando elas voltam
    d = 7.4
    e = [(0, 0), (.3, .7), (.9, 1), (2.2, .85), (3.1, 1), (4.4, .85), (5.6, 1), (6.7, .8), (d, 0)]
    m = mix(d, (0, 1, vento(d, e, .95, 3)), (0, -4, leva(361487, 2, d, 1.2, e)), (0, -8, leva(874686, .4, 3.6, .8, [(0, 0), (.6, 1), (3, .7), (3.6, 0)])), (3.2, -8, leva(874686, .6, 3.6, .85, [(0, 0), (.6, 1), (3, .7), (3.6, 0)])),
            (0, -1, ronco(d, 58, e, [(0, 5), (3.5, 8), (d, 5)])), *petalas(d, e, 40))
    return sala(m, 1.2, .16)


@serie('byakuya/senbon_corta', -14, 4)
def _(k):
    # a petala passa no corpo: corte pequeno e rapido
    v = [1, 1.14, .92, 1.25][k]
    return sala(mix(.5, (0, 1, src([574821, 'corta', 574821, 'corta'][k], 0, .5, 1.15 * v, fo=.3)), (0, 0, src(846415, [1.2, 2.4, 5.6, 7.4][k], .3, v, fo=.2)), (.03, -1, src(816734, [.05, 2.2, 3.6, .9][k], .2, 1.2 * v, fo=.12)), (0, -5, boom(.22, 190, 75, 18, 12, 2.4))), .7, .15)


@som('byakuya/senbon_volta', -15)
def _():
    # as petalas voltam e viram espada em 0,5 s; o clique e da lamina inteira de novo
    d = 1.4
    m = mix(d, (0, 0, vento(.7, [(0, .8), (.35, .7), (.7, 0)])), (.44, 1, src(22426, 0, 1.2, 1.05, fo=.9)), (.46, -1, src(107590, .1, .45, 1.1, fo=.2)), *petalas(.55, [(0, .9), (.5, .8), (.55, .5)], 42))
    return sala(m, 1.1, .2)


@som('byakuya/gokei_fecha', -13.5)
def _():
    # a esfera de petalas fechando em 2,2 s: gira cada vez mais perto
    d = 2.5
    e = [(0, .1), (.35, .5), (1.3, .75), (2.2, 1), (d, .8)]
    m = mix(d, (0, 0, vento(d, e, 1, 5)), (0, 0, leva(434098, 2, d, 1.1, e)), (0, 1, ronco(d, [(0, 46), (2.2, 78), (d, 78)], e, [(0, 4), (2.2, 15), (d, 15)])), (.1, -5, leva(215571, 2, 2.3, 1.1, [(0, .1), (2.1, 1), (2.3, .8)])), *petalas(d, e, 52))
    return sala(m, 1.1, .17)


@som('byakuya/gokei_esmaga', -9.4)
def _():
    # a esfera fecha de vez: todas as laminas para dentro do mesmo ponto
    d = 2.2
    m = mix(d, (0, 2, src('espadao', 0, 1.6, .85, fo=1)), (0, 1, src(471095, .85, .9, .8, fo=.6)), (0, 5, grave(1.7, 41, 3.3, 3.6, .05)), (0, 1, src('soco3', 0, 1, .7)), (.02, 0, src(815763, 0, .6, .8, fo=.4)), (.06, -2, src(874686, 1.2, 1.8, .9, fo=1.4)), *petalas(1.2, [(0, 1), (.2, .8), (1.2, 0)], 46, .85))
    return sala(reforca(m, 2.2, bate=[0]), 1.4, .19)


@som('byakuya/senka_some', -15)
def _():
    # o passo relampago: o haori estala e ele ja esta atras
    return sala(mix(.6, (0, 1, src('manto', 0, .5, 1.15, fo=.3)), (0, 0, src('dash', 0, .5, 1.1, fo=.3)), (0, -1, boom(.2, 150, 60, 18, 12, 2.4))), .8, .17)


@serie('byakuya/senka_corta', -11.5, 2)
def _(k):
    # a primeira estocada e curta; a segunda atravessa
    d = [.6, 1.4][k]
    m = [mix(d, (0, 1, src(395373, 0, .6, 1.1, fo=.3)), (0, 0, src('corta', 0, .6, 1.15, fo=.35)), (0, 0, boom(.3, 170, 60, 16, 10, 2.6))),
         mix(d, (0, 2, src(474575, 0, .8, .85, fo=.4)), (0, 1, src('espada5', .05, 1.2, .95, fo=.8)), (0, 3, grave(1, 46, 3, 3.4, .06)), (.05, -3, src(22426, 0, 1.2, 1.1, fo=1)))][k]
    return sala(reforca(m, 1.4 * k + .4, bate=[0]), 1, .17)


@som('byakuya/byakurai', -11.5)
def _():
    # o dedo aponta (0,2 s) e o raio branco sai, fino e reto
    d = 1.7
    m = mix(d, (0, -4, leva(871766, 3, .22, 1.4, [(0, .2), (.22, 1)])), (0, -5, leva(501168, .35, .22, 1.3, [(0, .3), (.22, 1)])), (.2, 2, src(721072, 0, 1.2, 1.15, fo=.8)), (.2, 1, src('pistola_raio', 0, 1.2, 1.1, fo=.8)), (.2, 0, src(136542, .02, .6, .9, fo=.4)), (.2, 2, grave(.8, 52, 3, 3.3, .05)))
    return sala(reforca(m, 1.2, bate=[.2]), 1.2, .18)


@som('byakuya/byakurai_bate', -12)
def _():
    return sala(mix(.9, (0, 1, src('choque1', 0, .9, .9, fo=.6)), (0, 0, src(531421, .1, .6, 1.1, fo=.4)), (0, 1, src('soco_l1', 0, .5, .9)), (0, 1, boom(.4, 150, 52, 14, 8, 2.8))), .9, .16)


@som('byakuya/danku_ergue', -13)
def _():
    # a parede sobe em 0,2 s: vidro grosso e um tom so
    d = 1.6
    m = mix(d, (0, 1, src(561119, 0, .5, .8, fo=.3)), (.02, -2, leva(511458, 2, .25, 1.4, [(0, .2), (.25, 1)])), (.18, 1, src(560163, .5, 1.3, .62, fo=1)), (.18, 1, src('reflexo', 0, 1.1, .8, fo=.7)), (.18, 2, grave(1.1, 50, 2.6, 3.2, .06)), (.2, -5, src(202018, 0, 1.4, 1.1, fo=1.2)))
    return sala(m, 1.4, .22)


@serie('byakuya/danku_bate', -12, 2)
def _(k):
    v = [1, .88][k]
    return sala(mix(1.1, (0, 1, src(560163, [1.7, 3.3][k], 1, .7 * v, fo=.8)), (0, 1, src('reflexo', 0, .9, v, fo=.6)), (0, 0, src('soco_l2', 0, .5, .8 * v)), (0, 2, grave(.7, 52 * v, 2.8, 3.2, .06))), 1.1, .19)


@som('byakuya/bankai_ergue', -11)
def _():
    # solta a espada (0,2 s), ela entra no chao como em agua, e as duas fileiras de laminas gigantes sobem de 0,45 a 1,5 s
    d = 3.2
    sobem = [(.45 + .1 * i, -2 - .35 * i, src([417033, 320521, 592023, 844257][i % 4], [.35, .02, 1.75, .04][i % 4], .9, .72 + .035 * i, fo=.6)) for i in range(11)]
    m = mix(d, (0, -2, src(668647, .02, 4.6, .8, fo=3.2)), (.2, 1, src(145364, 0, .6, .75, fo=.3)),
            (.4, 7, grave(2.3, 36, 2.6, 3.7, .08, 5)), (.42, 1, leva(457529, .4, 1.5, .8, [(0, .3), (.8, 1), (1.5, 0)])), (.4, 0, leva('tremor', .2, 1.6, .8, [(0, .2), (.7, 1), (1.6, 0)])), *sobem, *pedras(1.2, 8, -13, .45))
    return sala(reforca(m, 2, bate=[.45]), 2, .23)


@som('byakuya/bankai_petalas', -9.8)
def _():
    # as mil laminas se desfazem de uma vez: a tempestade em volta dele
    d = 4.2
    e = [(0, .5), (.12, 1), (1, .85), (2.6, .5), (d, 0)]
    m = mix(d, (0, -4, src(668647, .02, 5, .62, fo=3.6)), (0, 7, grave(2.6, 38, 3, 3.7, .06)), (0, 1, src('exp3', 0, 2.6, .75, fo=1.8)), (0, 1, src(471095, .85, 1.4, .7, fo=1)), (0, 2, vento(d, e, .9, 7)), (.02, -1, src(874686, .9, 3.4, .8, fo=2.6)), *petalas(d, e, 56))
    return sala(reforca(m, 1.8, bate=[0]), 2, .23)


@som('byakuya/bankai_fim', -15)
def _():
    d = 1.8
    m = mix(d, (0, 0, vento(1.5, [(0, .8), (.6, .5), (1.5, 0)])), (0, -1, src(202018, 0, 2, .8, fo=1.8)), (0, -2, src(874686, 1.6, 1.9, .7, fo=1.6)), *petalas(1.5, [(0, 1), (.5, .5), (1.5, 0)], 30, .8))
    return sala(m, 1.6, .24)


@som('byakuya/senkei_cerca', -12)
def _():
    # tres aneis de espadas se fincam em volta, um depois do outro, ate 0,9 s, e param (vai ate 1,3 s)
    d = 1.36
    aneis = [(.06 + .84 * (i / 17) ** .85, -1 - 3 * R(), src([417035, 107589, 417035, 844257][i % 4], .02, .4, .75 + .5 * (i % 6) / 6, fo=.25)) for i in range(18)]
    m = mix(d, (0, 1, src(668647, .02, 2, .7, fo=1.2)), (0, 2, ronco(d, [(0, 48), (d, 62)], [(0, .3), (.9, 1), (d, .8)], 9)), (0, 2, grave(.8, 42, 2.6, 3.3, .08)), (.9, -3, leva(396293, 1.5, .46, .8, [(0, .2), (.46, 1)])), *aneis)
    return sala(m, 1.2, .2)


@som('byakuya/senkei_voa', -11.5)
def _():
    # todas saem juntas: 0,55 s de aco cortando o vento
    d = .58
    e = [(0, .5), (.12, 1), (d, .9)]
    voam = [(.02 + .42 * R(), -3 - 3 * R(), src(['swing', 60024, 421094, 'golpe2'][i % 4], .02, .35, .8 + .5 * R(), fo=.2)) for i in range(10)]
    return sala(mix(d, (0, 1, vento(d, e, 1.2, 9)), (0, 1, src('espada6', .02, .6, .9, fo=.3)), (0, 1, ronco(d, [(0, 60), (d, 92)], e, 24)), *voam), 1, .15)


@som('byakuya/senkei_crava', -8.4)
def _():
    # as espadas entram todas no mesmo corpo
    d = 3
    entram = [(.012 * i + .01 * R(), -1 - 4 * R(), src([474575, 395373, 434896, 530486][i % 4], 0, .5, .75 + .4 * R(), fo=.3)) for i in range(9)]
    m = mix(d, (0, 2, src('espadao', 0, 1.7, .7, fo=1.1)), (0, 6, grave(2.4, 36, 3.5, 3.8, .05)), (0, 2, src('exp3', 0, 2.6, .85, fo=1.8)), (0, 1, src(471095, .85, 1.4, .7, fo=1)), (.1, -6, src(668647, .02, 3.4, .9, fo=2.6)), *entram, *petalas(1.8, [(0, .3), (.2, 1), (1.8, 0)], 34, .8), *pedras(1.4, 7, -12, .15))
    return sala(reforca(m, 2.5, bate=[0]), 1.7, .2)


@som('byakuya/haku_asas', -12.5)
def _():
    # todas as laminas viram uma so: asas de luz branca abrem em 0,7 s e ele sobe (ate 0,9 s)
    d = .96
    e = [(0, .3), (.7, 1), (d, .9)]
    m = mix(d, (0, 1, src(668647, .02, 1.6, 1, fo=.8)), (0, 1, vento(d, e, 1, 4)), (.05, 1, leva(511458, 2, .9, .8, [(0, .1), (.65, 1), (.9, .9)])), (.12, 1, src(651753, .95, .7, .75, fo=.3)), (.62, 2, src('asa', .02, .7, .7, fo=.35)), (0, 2, ronco(d, [(0, 44), (d, 74)], e, 11)), *petalas(d, [(0, 1), (.7, .4), (d, .1)], 40))
    return sala(m, 1.3, .2)


@som('byakuya/haku_voa', -12)
def _():
    d = .3
    return sala(mix(d, (0, 2, src(362405, 1.28, .5, .95, fo=.2)), (0, 1, vento(d, [(0, .7), (d, 1)], 1.4, 11)), (0, 1, src('launch', .02, .5, 1.1, fo=.2))), .9, .15)


@som('byakuya/haku_corta', -7.8)
def _():
    # um corte so: silencio de meio instante no aco e o golpe inteiro
    d = 3.8
    m = mix(d, (0, 3, src('katana', .02, 1.1, .7, fo=.8)), (0, 2, src('espadao', 0, 1.7, .62, fo=1.1)), (.03, 7, grave(3, 33, 3.6, 3.8, .05)), (.03, 2, src(785927, 0, 3, .8, fo=2)), (.03, 1, src(204912, .05, 2.4, .8, fo=1.5)), (.05, -5, src(668647, .02, 5, .55, fo=3.4)), (.1, -1, vento(3, [(0, .6), (.4, .9), (3, 0)], .9, 6)), *petalas(3, [(0, .2), (.4, .9), (3, 0)], 30))
    return sala(reforca(m, 2.8, bate=[.03]), 2.1, .22)


# ==================================================================================================== RUKIA

def estilhacos(d, n, ganho, t0=0.0, v=1.0):
    """Cacos de gelo caindo, cada vez mais espacados."""
    c = []
    for i in range(n):
        k = [(637612, .4, .4), (637612, 2.2, .4), (637612, 3.6, .4), (368620, 1.5, .4), (368620, 3.4, .5), (114253, 2.9, .4), (785105, 5.3, .4), (802591, 5.3, .3), (422620, .5, .4)][int(R() * 9)]
        c.append((t0 + d * ((i + R()) / n) ** 1.3, ganho - 8 * i / n - 4 * R(), src(k[0], k[1], k[2], v * (.8 + .6 * R()), fo=.2)))
    return c


@serie('rukia/gelo_prende', -13, 3)
def _(k):
    # o gelo sobe pelo corpo: estala, range e fecha
    v = [1, 1.1, .92][k]
    d = 1.1
    m = mix(d, (0, 1, src(['congela', 'gelo2', 'gelo1'][k], 0, 1.4, v, fo=.8)), (0, 0, leva(452645, [4.9, .7, 4.4][k], .8, 1.2 * v, [(0, .5), (.35, 1), (.8, 0)])), (0, 0, src([488509, 624163, 262635][k], 0, .6, .8 * v, fo=.3)), (0, 1, grave(.7, 52, 2.4, 3, .06)))
    return sala(m, 1.1, .19)


@serie('rukia/gelo_quebra', -11.5, 3)
def _(k):
    # a estatua estoura
    v = [1, .9, 1.1][k]
    d = 1.6
    m = mix(d, (0, 2, src([719973, 755506, 422621][k], [0, .28, 1.85][k], .9, .85 * v, fo=.5)), (0, 1, src([377484, 329744, 764657][k], [2.4, 7.2, .6][k], .8, .9 * v, fo=.5)), (0, 3, grave(1, 47, 3.1, 3.4, .06)), (0, 0, src('soco_m', 0, .7, .85 * v)), *estilhacos(1.1, 9, -7, .06, v))
    return sala(reforca(m, 1.2, bate=[0]), 1.2, .18)


@som('rukia/tsuki_risca', -14.5)
def _():
    # a espada risca o circulo branco no chao (0,4 s)
    d = .46
    e = [(0, .3), (.15, 1), (d, .8)]
    return sala(mix(d, (0, 1, src(844257, .06, .5, 1, fo=.2)), (0, 0, leva(511458, 3, d, 1.5, e)), (0, 0, leva(452645, 4.6, d, 1.3, e)), (0, -1, ronco(d, [(0, 52), (d, 70)], e, 12))), 1, .19)


@som('rukia/tsuki_coluna', -9)
def _():
    # a coluna de gelo sobe ate o ceu de uma vez
    d = 2.6
    m = mix(d, (0, 2, src('gelo3', 0, 2.6, .85, fo=1.6)), (0, 2, src(377484, 2.4, .9, .65, fo=.6)), (0, 6, grave(2, 38, 3.1, 3.7, .06)), (0, 2, src(457528, .8, 1.5, .8, fo=.8)), (.02, 1, leva(452645, 4.8, 1.3, .8, [(0, 1), (.6, .7), (1.3, 0)])), (.05, -1, src(716136, .3, 2.4, .9, fo=1.8)), (.05, -3, src(711891, 1, 2, .8, fo=1.6)), *estilhacos(1.5, 9, -11, .2))
    return sala(reforca(m, 2.2, bate=[0]), 1.8, .22)


@som('rukia/tsuki_quebra', -10.5)
def _():
    # a coluna inteira desaba em cacos grandes
    d = 2.6
    m = mix(d, (0, 2, src(329744, 5.6, 1.1, .7, fo=.7)), (0, 2, src(422621, 1.8, 1.1, .7, fo=.7)), (0, 4, grave(1.5, 42, 3, 3.5, .06)), (.03, 0, src(675734, 1, 2, .9, fo=1.4)), *estilhacos(2, 18, -5, .05, .85))
    return sala(reforca(m, 1.5, bate=[0]), 1.5, .2)


@som('rukia/hak_fura', -14)
def _():
    # a espada fura o chao quatro vezes (0,03 / 0,13 / 0,26 / 0,39 s) e sobe ate o rosto (0,52 s)
    d = .68
    fura = []
    for i, t in enumerate((.03, .13, .26, .39)):
        v = 1 + .09 * i
        fura += [(t, 0, src([395373, 434896][i % 2], 0, .3, 1.1 * v, fo=.15)), (t, 1, src([488509, 621138, 621138, 624163][i], 0, .35, v, fo=.2)), (t, 0, boom(.16, 170, 75, 20, 14, 2.4))]
    return sala(mix(d, *fura, (.5, -2, src(22426, 0, .5, 1.2, fo=.35)), (.4, -2, vento(.28, [(0, 0), (.28, 1)], 1, 8))), .9, .17)


@som('rukia/hak_avalanche', -8)
def _():
    # a avalanche sai da ponta da espada: 18 blocos em meio segundo, e a neve assenta
    d = 3.4
    e = [(0, .8), (.12, 1), (.7, .8), (1.6, .35), (d, 0)]
    m = mix(d, (0, 3, leva(675734, .3, d, .85, e)), (0, 2, leva(702903, .5, d, 1, e)), (0, 7, grave(2.5, 35, 3, 3.8, .06, 6)), (0, 1, src('launch', .02, 1.2, .75, fo=.7)), (0, 1, src(457528, 1.4, .9, .8, fo=.5)), (0, 0, vento(d, e, 1.1, 10)), (.3, 0, src(452645, 4.8, 1.4, .8, fo=.8)), *estilhacos(2.2, 14, -9, .3))
    return sala(reforca(m, 2.3, bate=[0]), 1.8, .2)


@som('rukia/hak_quebra', -9.8)
def _():
    # o rastro todo de gelo quebra em cadeia
    d = 2.6
    cadeia = [(.07 * i, -.6 * i, src([377484, 422621, 755506, 329744, 764657][i % 5], [5.0, 1.8, .28, 5.6, .6][i % 5], .8, .75 + .05 * i, fo=.5)) for i in range(6)]
    m = mix(d, *cadeia, (0, 4, grave(1.6, 41, 3, 3.5, .06)), (.05, 0, leva(675734, 3, 2.2, .9, [(0, 1), (.7, .6), (2.2, 0)])), *estilhacos(2, 14, -6, .1, .9))
    return sala(reforca(m, 1.7, bate=[0]), 1.5, .2)


@som('rukia/shira_junta', -15)
def _():
    # a espada branca completa a lamina quebrada com gelo (0,35 s)
    d = .4
    e = [(0, .2), (d, 1)]
    return sala(mix(d, (0, 0, leva(452645, 5.2, d, 1.3, e)), (0, 0, leva(396293, 1.5, d, 1.3, e)), (0, 0, leva(880760, .05, d, 1, e)), (0, -1, ronco(d, [(0, 55), (d, 80)], e, 16))), .8, .17)


@som('rukia/shira_lanca', -10.5)
def _():
    # a lanca de gelo sai da mao e estica 17 blocos num piscar
    d = 1.3
    m = mix(d, (0, 2, src(471095, .87, .7, 1.05, fo=.5)), (0, 1, src('gelo1', 0, 1.3, 1, fo=.9)), (0, 1, src(361704, .45, .9, .9, fo=.7)), (0, 0, src('swing', .02, .5, .8)), (0, 3, grave(1, 48, 3, 3.4, .06)), (.03, 0, src(377484, 1.9, .5, 1.1, fo=.3)))
    return sala(reforca(m, 1.3, bate=[0]), 1.1, .18)


@som('rukia/shira_parte', -14)
def _():
    # a lanca racha e cai
    return sala(mix(1.3, (0, 1, src(665084, .6, .9, 1, fo=.5)), (.02, 1, src(637612, .38, .5, 1, fo=.3)), *estilhacos(1, 8, -4, .08, 1.15)), 1.1, .19)


@som('rukia/shira_estaca', -13)
def _():
    # sobra a estaca cravada no lugar
    return sala(mix(1.2, (0, 1, src('racha', 0, .8, 1.1, fo=.5)), (0, 1, src(177222, 0, 1, .8, fo=.7)), (0, 2, grave(.8, 50, 2.6, 3.2, .06)), (.05, -1, src(452645, .7, .8, 1, fo=.5))), 1.1, .19)


@som('rukia/riku_lanca', -13.5)
def _():
    # seis barras de luz aparecem em volta do alvo, uma por vez, e correm para ele (0,5 s)
    d = .54
    seis = [(.02 + .065 * i, -1 + .4 * i, src([501168, 398496, 560163][i % 3], [.33, .12, .5][i % 3], .4, .8 + .09 * i, fo=.3)) for i in range(6)]
    return sala(mix(d, (0, 0, leva(396293, 1, d, 1, [(0, .1), (d, 1)])), (0, 0, ronco(d, [(0, 58), (d, 88)], [(0, .1), (d, 1)], 18)), *seis), 1, .19)


@som('rukia/riku_prende', -10.5)
def _():
    # as seis batem na cintura ao mesmo tempo e trancam
    d = 1.6
    m = mix(d, (0, 2, src(530486, 0, .9, .85, fo=.6)), (0, 1, src('parede', 0, .8, .85, fo=.5)), (.015, 1, src(871034, 0, .7, .9, fo=.4)), (0, 1, src('soco_l2', 0, .6, .7)), (0, 4, grave(1.2, 45, 3, 3.5, .06)), (.02, -2, src(202018, 0, 1.7, 1.25, fo=1.5)))
    return sala(reforca(m, 1.4, bate=[0]), 1.2, .19)


@som('rukia/soren_canta', -13)
def _():
    # o canto (sem voz): as duas chamas azuis crescem nas maos, 0,75 s
    d = .8
    e = [(0, .15), (.35, .5), (d, 1)]
    return sala(mix(d, (0, 1, leva('fogo3', .3, d, .8, e)), (0, 0, leva('transfogo', .4, d, 1, e)), (0, 0, leva(871766, 4, d, .9, e)), (0, 2, ronco(d, [(0, 46), (d, 78)], e, [(0, 6), (d, 22)]))), .9, .16)


@som('rukia/soren_solta', -10.5)
def _():
    # o fogo azul sai das duas palmas: dois canos quase juntos
    d = 1.4
    m = mix(d, (0, 2, src('fogo1', 0, 1, .8, fo=.6)), (.035, 1, src('canhao1', 0, 1.2, .95, fo=.8)), (0, 1, src('launch', .02, 1, .85, fo=.6)), (0, 4, grave(1.1, 45, 3.1, 3.5, .06)), (.02, 0, src(531421, 0, 1, .9, fo=.7)))
    return sala(reforca(m, 1.5, bate=[0]), 1.1, .17)


@som('rukia/soren_estoura', -8.6)
def _():
    d = 2.9
    m = mix(d, (0, 2, src('exp1', 0, 3, .85, fo=2)), (0, 2, src(554148, 0, 2.6, .95, fo=1.7)), (0, 6, grave(2.2, 37, 3.4, 3.8, .05)), (0, 0, src(721072, 0, 1, .8, fo=.7)), (.08, 0, leva('transfogo', .8, 2.2, .8, [(0, .8), (.5, .6), (2.2, 0)])), *pedras(1.6, 9, -11, .15))
    return sala(reforca(m, 2.4, bate=[0]), 1.6, .19)


@som('rukia/bankai_sobe', -13)
def _():
    # a espada sobe devagar e tudo esfria: taca funda, vento parando e o gelo subindo por ela (0,8 s)
    d = .86
    e = [(0, .3), (d, 1)]
    return sala(mix(d, (0, 2, leva(616335, .02, d, 1, [(0, 1), (d, .9)])), (0, 1, leva(716136, .3, d, .9, e)), (0, 0, leva(452645, 5, d, 1, e)), (0, 0, vento(d, [(0, 1), (d, .3)], .8, 12)), (0, -1, leva(711891, 1, d, .7, e)), (0, 1, ronco(d, [(0, 40), (d, 58)], e, 5))), 1.4, .24)


@som('rukia/bankai_zero', -7.8)
def _():
    # zero absoluto: um estalo so, e a onda branca congela tudo em volta
    d = 4.4
    e = [(0, .7), (.1, 1), (.8, .7), (2, .35), (3.6, 0)]
    m = mix(d, (0, 3, src(377484, 2.4, 1, .55, fo=.8)), (0, 2, src('gelo3', 0, 2.7, .65, fo=1.8)), (.02, 7, grave(3.2, 33, 3.2, 3.8, .05)), (.02, 2, src(785927, 0, 3, .75, fo=2)), (.03, 1, vento(3.6, e, .9, 6)), (.05, 1, leva(702903, 1, 3.4, .9, [(0, .6), (.3, 1), (1.4, .4), (3.4, 0)])), (.04, 1, src(716136, .3, 4, .75, fo=3)), (.1, 1, leva(452645, 4.7, 1.9, .75, [(0, .7), (.6, 1), (1.9, 0)])), (.05, 0, src(616335, 0, 4.2, .9, fo=3.4)), *estilhacos(2.6, 10, -13, .5))
    return sala(reforca(m, 2.6, bate=[.02]), 2.4, .26)


@som('rukia/bankai_frio', -22)
def _():
    # enquanto dura (10 s): o lago congelado estala longe e o vento quase para. Baixo de proposito
    d = 10.6
    e = [(0, 0), (1.5, 1), (9, .9), (d, 0)]
    est = [(1.2 + 1.02 * i + .5 * R(), -7 - 5 * R(), src(316603, [.5, 1.4, 2.2, 4.8, 5.8, 7.8, 9.0][i % 7], .7, .7 + .3 * R(), fo=.4)) for i in range(8)]
    return sala(mix(d, (0, 0, leva(675708, 0, d, .6, e, hi=1800)), (0, 1, leva(716136, .2, d, .98, e)), (0, -2, ronco(d, 42, e, 2)), *est), 2, .26)


@serie('rukia/bankai_flor', -11.5, 2)
def _(k):
    # vira cristal por dentro e a flor abre em volta
    v = [1, .92][k]
    d = 1.6
    m = mix(d, (0, 2, src(['congela', 'gelo2'][k], 0, 1.7, .85 * v, fo=1)), (0, 1, src(665084, .6, .5, .9 * v, fo=.3)), (0, 2, grave(1, 46, 2.7, 3.3, .06)), (.12, 0, src(361704, .45, 1.6, .8 * v, fo=1.2)), (.15, -1, leva(452645, 4.9, 1, v, [(0, .4), (.4, 1), (1, 0)])))
    return sala(m, 1.6, .22)


@som('rukia/bankai_flor_quebra', -9)
def _():
    # a flor inteira vai pro chao em po
    d = 2.6
    m = mix(d, (0, 2, src(336425, 0, 2, .8, fo=1.2)), (0, 2, src(755506, .28, .8, .7, fo=.5)), (0, 5, grave(1.8, 40, 3.2, 3.6, .05)), (0, 1, src('soco3', 0, .9, .75)), (.03, 0, leva(675734, 2, 1.9, .9, [(0, .9), (.5, .5), (1.9, 0)])), *estilhacos(2, 18, -5, .05))
    return sala(reforca(m, 1.9, bate=[0]), 1.6, .2)


@som('rukia/bankai_fim', -14)
def _():
    # o gelo solta do corpo dela devagar e o ar volta
    d = 2.4
    m = mix(d, (0, 1, leva(785105, 1.6, 1.8, .85, [(0, .7), (.6, 1), (1.8, 0)])), (0, 1, src(665084, .6, 1.2, .8, fo=.8)), (.2, 0, vento(2, [(0, 0), (.6, 1), (2, 0)], .8, 3)), (.1, 0, src(616335, .3, 2.2, .8, fo=2)), *estilhacos(1.6, 9, -6, .15, .9))
    return sala(m, 1.6, .23)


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
