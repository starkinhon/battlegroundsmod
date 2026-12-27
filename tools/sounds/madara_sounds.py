#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Madara (sounds/madara/*.ogg), em camadas: gravacoes (Freesound CC0 e a pasta de efeitos do Stark) + graves sintetizados. As ferramentas
sao as de gilgamesh_sounds.py (src, mix, sala, master...) e jinwoo_sounds.py (grave, reforca, leva, pedras).

Uso: python3 tools/sounds/madara_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em madara_fontes.md.

So as tecnicas que nao tinham som proprio: o Katon (Z) e o Mangekyo (X) sao do Stark e ficam como estao.
A voz dele: o Susanoo e fogo que nao apaga em volta de osso e armadura de samurai; os meteoros sao vulcao, trompa e pedra, e
cada um dos tres impactos tem uma explosao diferente; o Izanami e sino de templo, corvo e relogio, e na volta o mundo inteiro
toca de tras para a frente (pancadas gravadas, ao contrario). Nada de chiado sintetico que sobe: o que cresce e fogo e rocha.
Grave reforcado nos meteoros, no Katon gigante carregado e no Corte do Susanoo.
Os tempos sao os do codigo (ticks / 20). Todo som some aos poucos, menos os de EMENDA, seguidos na hora por outro.
"""
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from gilgamesh_sounds import boom, coro, mix, ronco, sala, sino, src
from jinwoo_sounds import grave, leva, pedras, reforca

SONS = {}
EMENDA = {'susanoo_agarra', 'meteoro_cai', 'meteoro_cai_longo', 'corte_saca', 'agarrao_prepara', 'agarrao_pega', 'izanami_volta'}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


# ---------- materia ----------

def chama(d, env, sp=.8, a=1.0, lo=90):
    """Fogo de verdade queimando: macarico gravado, mais grave, com a fogueira por baixo."""
    x = leva(563138, a, d, sp, env, lo=lo, fi=.03, fo=.2 * d)
    y = leva(386560, 6 + a, d, 1.1, env, lo=110, fi=.03, fo=.2 * d)
    n = min(len(x), len(y))
    return x[:n] + .7 * y[:n]


def armadura(k=0, sp=.75):
    """Placas e ossos do Susanoo se encaixando."""
    return mix(.8, (0, 0, src(530486, .06, .7, sp, lo=120)), (.03, -4, src(244983, 0, .6, sp * 1.1)), (.05, -5, src(574752, [.34, 3.2, 5.5][k % 3], .4, .6)))


# ==================================================================================================== C, Susanoo: Contra-ataque

@som('susanoo_ergue', -14)
def _():
    # o braco com o escudo sobe em volta dele e fica queimando os 2 s da janela
    return sala(mix(2.0, (0, 0, src(260554, .08, 1.6, .75, fo=.6)), (0, 0, boom(.8, 130, 44, 11, 4)), (.04, -3, armadura(0, .6)), (.2, -8, armadura(1, .75)),
                    (0, -3, chama(2.0, [(0, .3), (.3, 1), (1.5, .8), (2, .3)], .62)), (0, -8, ronco(2.0, 46, [(0, .2), (.3, 1), (1.6, .8), (2, 0)], 6)),
                    (.05, -13, coro(1.9, (110, 164.8, 220), [(0, 0), (.4, 1), (1.4, .8), (1.9, 0)]))), 1.6, .24)


@som('susanoo_bloqueia', -12)
def _():
    # o golpe morre no escudo
    return sala(mix(1.3, (0, 0, src(530486, .06, 1.2, .8)), (0, -1, src('robo', 0, 1.1, .85)), (0, 0, boom(.7, 170, 48, 13, 5, 3)), (.003, -7, sino(1.3, 392, 3.4, bat=.004)),
                    (0, -5, src(434896, 0, .6, .8)), (.02, -6, src(739487, .04, .9, 1))), 1.4, .22)


@som('susanoo_agarra', -12.5)
def _():
    # .2 s ate a mao gigante fechar no alvo, e fica segurando ate o primeiro aperto (.7 s)
    return sala(mix(.72, (0, -2, src('asa', .02, .5, .85)), (0, -5, leva(563138, 3, .7, .7, [(0, .4), (.2, 1), (.7, .5)], lo=120)), (.2, 0, src('monstro', 0, .5, .95)),
                    (.2, 0, src('soco3', 0, .5, .75)), (.2, 1, boom(.5, 150, 44, 13, 5)), (.22, -3, armadura(2, .8)), (.25, -5, src('aperta', .2, .45, .75))), 1, .17)


def aperta(k):
    # cada aperto quebra outra coisa la dentro, um a cada .5 s
    v = [1, .92, 1.08, .86, 1][k]
    osso = [lambda: src(578874, .04, .6, .75), lambda: src(574752, .34, .5, .7), lambda: src(652660, .55, .5, .75), lambda: src(422623, 1.0, .5, .75), lambda: src(574752, 5.5, .5, .65)][k]()
    return sala(mix(.62, (0, 1, src(['soco1', 'bate7', 'soco2', 'bate4', 'soco3'][k], 0, .6, .85 * v)), (0, 0, boom(.45, 170, 46, 14, 7, 3)), (.015, -1, osso), (0, -5, src(530486, .06, .5, .7 * v, lo=150)),
                    (0, -6, src('aperta', .3 + .5 * k, .5, .8))), .7, .15)


for _k in range(5):
    som(f'susanoo_esmaga_{_k + 1}', -12.5)(lambda k=_k: aperta(k))


@som('susanoo_arremessa', -11)
def _():
    m = mix(1.7, (0, 0, src('chutao', 0, 1.1, .8)), (0, 0, src(785927, 0, 1.8, 1.05, fo=.8)), (0, 2, grave(1.4, 42, 3, 3, .06)), (0, -2, src('joga2', 1.3, 1.6, 1, fo=.7)), (.02, -2, src('asa', .02, .9, .9, fo=.4)),
            (0, -5, src(260555, .1, 1.5, .9, fo=.7)), (0, -1, src('launch', .22, 2, .9, fo=1)))
    return sala(reforca(m, 3, bate=[0], tau=.5), 1.4, .19)


# ==================================================================================================== V e Shift V, Meteoros

@som('meteoro_chama', -12)
def _():
    # 1 s de braco erguido: a trompa chama, o ceu responde, a terra comeca a tremer. Continua por baixo da queda
    return sala(mix(3.4, (0, 0, src(486140, 0, 1.6, .6)), (0, 0, boom(1.4, 90, 34, 7, 2.6)), (.05, -1, src(482686, .35, 3.0, .72, fi=.05, fo=1.4)),
                    (0, -3, leva('tremor', 2, 3.4, .8, [(0, .2), (1, 1), (2.2, .7), (3.4, 0)], fo=1)), (.95, -2, src('raio4', 0, 2.6, .8, fo=1)),    # o braco chega no ceu entre os ticks 17 e 20
                   
                    (.1, -9, coro(3.2, (73.4, 110, 146.8, 174.6), [(0, 0), (1, 1), (2, .7), (3.2, 0)]))), 2.4, .28)


@som('meteoro_segundo', -11)
def _():
    # "e o segundo, o que voce vai fazer?": o ceu racha de novo, mais fundo
    return sala(mix(3.6, (0, 0, src(577408, 0, 1.2, .6)), (0, 1, grave(2.4, 33, 2.4, 3, .06)), (0, -1, src('racha', .02, 4, .65, fo=2)), (0, -2, src('darktrans', .4, 3, .8, fo=1.5)), (.1, -1, src(482686, .35, 3.2, .56, fi=.05, fo=1.5)), (.3, -5, src(149966, 0, 2.5, .7, fo=1)),
                    (.1, -8, coro(3.4, (65.4, 98, 130.8, 155.6), [(0, 0), (.8, 1), (2.2, .7), (3.4, 0)]))), 2.6, .28)


def cai(d):
    # a rocha descendo e queimando: comeca longe, no fim cobre tudo. O impacto entra exatamente em d
    e = lambda a, m: [(0, a), (.45 * d, m), (.8 * d, .8), (d, 1)]
    return sala(mix(d, (0, 0, leva(698696, 7.2 - .62 * d, d, .8, e(.12, .35), fi=.3, fo=.03)), (0, -2, leva(710561, 11, d, .8, e(.1, .3), lo=45, fi=.3, fo=.03)),
                    (0, -3, leva(490166, 1.5, d, .7, e(.08, .3), lo=70, fi=.3, fo=.03)), (0, -4, leva('tremor', 2.5, d, .9, e(.05, .25), fi=.3, fo=.03)),
                    (0, -8, leva(222521, 1.0, d, .8, e(0, .2), fi=.3, fo=.03)), (0, -9, ronco(d, [(0, 30), (d, 44)], e(.1, .3), [(0, 5), (d, 11)]))), 2, .2)


som('meteoro_cai', -12)(lambda: cai(3.5))
som('meteoro_cai_longo', -12)(lambda: cai(6.0))


@som('meteoro_impacto', -9)
def _():
    # bate, a onda corre 60 blocos em 1.5 s e a terra que subiu volta a cair
    m = mix(5.4, (0, 1, src('grande1', 0, 6, 1, fo=2.6)), (0, 4, grave(3.6, 35, 3.2, 3.7, .07)), (0, 0, src('final', 0, 1.2, .7, fo=.5)), (0, 0, src(711657, 0, 1.6, .6, fo=.8)), (.04, -3, src('racha', .02, 4.4, .8, fo=2)),
            (.15, -3, leva('terra2', .3, 2.2, 1, [(0, .6), (.8, 1), (2.2, 0)], fo=.8)), (.5, -5, src(703247, 0, 4, .7, fo=2)), *pedras(2.6, 18, -9, .7, 1.2, .8), (.02, -6, src(260555, .1, 3, .6, fo=1.2)))
    return sala(reforca(m, 5, bate=[0]), 2.6, .24)


@som('meteoro_duplo_impacto', -9)
def _():
    # o primeiro dos dois: mais seco e mais fundo, porque o outro ja vem
    m = mix(4.6, (0, 1, src('grande2', 0, 4.6, .8, fo=2.2)), (0, 1, src('exp3', 0, 3, .75, fo=1.4)), (0, 4, grave(3.2, 33, 3.6, 3.8, .06)), (0, 0, src('canhao1', 0, 2, .7, fo=1)), (.03, -3, src(845932, .05, 5, .85, fo=2.2)),
            (.3, -4, src('penhasco', 5, 4.4, .9, fi=.15, fo=2)), *pedras(2.2, 14, -9, .5, 1.1, .75))
    return sala(reforca(m, 5, bate=[0]), 2.6, .24)


@som('meteoro_segundo_impacto', -8.5)
def _():
    # o segundo esmaga o primeiro: duas pancadas coladas e o chao inteiro afundando
    m = mix(6.6, (0, 0, src(132929, 0, 4, .7, fo=2)), (.22, 2, src('exp4', 0, 4.4, .62, fo=2.4)), (0, 3, grave(1.2, 42, 3, 3.6, .3)), (.22, 5, grave(5, 29, 3.8, 4, .05)), (0, -1, src(577408, 0, 1.3, .5)),
            (.22, -1, src(785927, 0, 3.6, .7, fo=1.6)), (.3, -2, src('predio1', 5, 6, 1, fi=.05, fo=3)), (.35, -4, src(721600, .1, 6, .8, fo=3)), (.4, -5, leva(710561, 12, 5.6, .7, [(0, 1), (2, .7), (5.6, 0)], lo=40, fo=2)),
            *pedras(4, 24, -9, .9, 1.2, .7))
    return sala(reforca(m, 5.5, bate=[0, .22], tau=1.1), 3, .26)


# ==================================================================================================== Shift Z, Katon: Grande Bola de Fogo

@som('katon_pula', -14)
def _():
    # .4 s subindo, e o folego
    return sala(mix(1.0, (0, 0, src('passo', 0, .8, .9)), (0, 0, boom(.5, 150, 50, 13, 6)), (.02, -2, src('asa', .02, .8, 1)), (.02, -5, src('manto', 0, .7, .9)), (0, -6, src(260554, .08, 1, 1.1, fo=.5))), 1, .17)


@som('katon_carga', -13)
def _():
    # ate 4 s: acende e vai crescendo em cima da cabeca; quem solta antes corta aqui
    d = 4.2
    return sala(mix(d, (0, -1, src(534702, .03, 1.4, .8, fo=.7)), (0, 0, chama(d, [(0, .15), (1, .45), (4, 1), (d, .9)], .62, 1, 70)), (0, -2, leva('sopro_dragao', .4, 2.9, .85, [(0, .2), (1.4, .7), (2.9, 0)], fi=.2)),
                    (0, -5, ronco(d, [(0, 34), (d, 52)], [(0, .1), (1, .4), (4, 1), (d, .8)], [(0, 4), (d, 12)])), (0, -7, leva('tremor', 3, d, .9, [(0, 0), (1.5, .4), (4, 1), (d, .8)]))), 1.4, .18)


@som('katon_lanca', -12)
def _():
    return sala(mix(1.8, (0, 0, src(522705, .95, 2.2, .85, fo=1)), (0, 0, src('fogo3', .05, 2, .85, fo=.9)), (0, 1, boom(.9, 140, 40, 10, 3.4, 3)), (0, -2, src('canhao2', 0, 1.6, .9, fo=.8)), (.02, -3, src(260555, .1, 1.8, 1, fo=.8)), (0, -2, src('transfogo', 0, 2, 1, fo=1))), 1.4, .19)


def voa(k):
    # a bola passando: toca a cada .4 s, sempre de onde ela esta
    v = [1, .9, 1.1][k]
    d = .95
    return sala(mix(d, (0, 0, leva(490166, 2 + 3 * k, d, .75 * v, [(0, 0), (.25, 1), (.6, .7), (d, 0)], lo=70, fi=.08, fo=.3)), (0, -3, leva(563138, 2 + 3 * k, d, .7 * v, [(0, 0), (.25, 1), (.6, .6), (d, 0)], lo=140, fi=.08, fo=.3))), .8, .14)


for _k in range(3):
    som(f'katon_voa_{_k + 1}', -14.5)(lambda k=_k: voa(k))


@som('katon_explode', -9.5)
def _():
    m = mix(4.2, (0, 1, src('exp1', 0, 3.4, .8, fo=1.6)), (0, 3, grave(2.8, 38, 3, 3.5, .07)), (0, 0, src(323496, .2, 3.6, .8, fo=1.8)), (.02, -1, src('fogo3', .05, 3.4, .7, fo=1.6)), (0, -2, src('casa1', 0, 2, .8, fo=1)), (0, -2, src('spellpush', .54, 2.4, .85, fo=1.3)),
            (.1, -4, chama(3.6, [(0, 1), (1, .6), (3.6, 0)], .7, 4)), *pedras(1.6, 9, -10, .4))
    return sala(reforca(m, 4, bate=[0]), 2, .22)


@som('katon_explode_menor', -11.5)
def _():
    return sala(mix(2.2, (0, 0, src('exp2', 0, 2.4, 1, fo=1.1)), (0, 0, src(739487, .04, 1.2, .85)), (0, 1, boom(.9, 150, 44, 11, 3.6, 3)), (.02, -4, src('fogo1', .02, .9, .8)), (.1, -7, chama(1.9, [(0, 1), (.6, .5), (1.9, 0)], .8, 4))), 1.4, .18)


# ==================================================================================================== B, Agarrao no Pescoco

@som('agarrao_prepara', -17)
def _():
    # .2 s: abaixa
    return sala(mix(.24, (0, 0, src('manto', 0, .24, 1.1)), (0, -3, src('soco_ar2', .03, .24, .8)), (.02, -4, boom(.2, 110, 60, 14, 12))), .5, .13)


@som('agarrao_some', -13)
def _():
    # some e so o ar mostra por onde ele vem
    return sala(mix(1.0, (0, 0, src('passo', 0, .8, 1.05)), (0, 0, src('chicote', .55, .7, .95, fo=.35)), (0, 0, boom(.4, 170, 52, 15, 7)), (.02, -3, src('soco_lento3', .5, 1.0, 1.2, fo=.5)), (0, -5, src('manto', 0, .7, .8))), 1, .17)


@som('agarrao_erra', -16)
def _():
    return sala(mix(.7, (0, 0, src('golpe3', .17, .4, .85)), (0, -2, src('manto', 0, .6, 1)), (.05, -3, src('cai', 0, .5, 1.1))), .8, .15)


@som('agarrao_pega', -12)
def _():
    # a mao fecha no pescoco e segura 1.5 s: couro, osso cedendo e o coracao dele
    d = 1.62
    return sala(mix(d, (0, 0, src('socao', 0, .9, .95)), (0, 0, boom(.5, 180, 50, 15, 6, 3)), (0, -3, src('soco_m', 0, .6, .8)), (.01, -4, src(652660, .55, .35, .85)), (.1, -5, leva('aperta', .6, 1.5, .7, [(0, .5), (.9, .8), (1.5, 1)])),
                    (.62, -9, src(574752, 3.2, .3, .7)), (1.12, -7, src(422623, 1.0, .35, .8)), (.35, -2, src(588575, 0, .55, .9)), (1.0, -1, src(588575, 0, .55, .95)),
                    (1.22, -4, src('golpe3', .15, .4, .8)), (1.24, -5, src('manto', 0, .38, 1))), .9, .15)    # puxa para o alto antes de descer


@som('agarrao_esmaga', -10)
def _():
    m = mix(2.8, (0, 1, src('soco3', 0, 1, .7)), (0, 1, src('canhao2', 0, 2.2, .85, fo=1.1)), (0, 3, grave(1.8, 40, 3, 3.3, .06)), (0, 0, src('parede', 0, 3.4, .85, fo=1.6)), (.01, -2, src('racha', .02, 3, 1, fo=1.4)), (0, -1, src('explosao', 1.2, 2.6, 1, fo=1.4)),
            *pedras(1.3, 9, -9, .25))
    return sala(reforca(m, 3.5, bate=[0]), 1.4, .18)


# ==================================================================================================== Shift X, Izanami

def sino_templo(d, sp=1.0, rev=False):
    return src(397352, .31, d, sp, rev=rev, fi=.002, fo=.6 * d)


@som('izanami_abre', -14)
def _():
    # o olho se fecha para sempre: sino, corvo, e o relogio que comeca a contar
    return sala(mix(4.0, (0, 0, sino_templo(3.4, .85)), (0, -2, boom(1, 80, 40, 8, 3.6)), (.12, -7, src(813114, .02, .8, .72)), (.85, -11, src(813114, .02, .8, .62)), (0, -5, src('manto', 0, .8, .7)),
                    (.05, -9, leva(141139, 6, 3.8, 1, [(0, 0), (.6, 1), (2.4, .7), (3.8, 0)], fo=1.2)), *[(.5 * i + .5, -13 - i, src(131348, .07, .2, 2.4, lo=1200, fo=.15)) for i in range(5)]), 2.6, .3)


@som('izanami_para', -12)
def _():
    # o tempo para: tudo racha feito vidro, um sino, e so o silencio pesado dos 2.5 s da cena
    return sala(mix(2.5, (0, 0, src(486140, 0, 1.4, .55)), (0, 0, boom(1.2, 110, 34, 9, 3, 3)), (0, -4, src(244238, .3, 1.2, .6, hi=6500)), (.01, 0, sino_templo(3.0, .62)), (0, -4, src('lento_entra', .1, 2, .8, fo=1)),
                    (.2, -7, leva(141139, 10, 2.3, .8, [(0, 0), (.5, 1), (2.3, .5)], fo=.6))), 2.4, .27)


@som('izanami_olhos', -13)
def _():
    # os olhos na cara de quem ve
    return sala(mix(1.5, (0, 0, src(131348, .07, 1.6, .75, fo=.9)), (0, -1, src(588575, 0, 1, .75)), (.01, -4, src(725222, .19, 1.5, .8, fo=.8)), (.05, -8, src(813114, .02, .8, .5)), (0, 0, boom(.7, 100, 44, 11, 4.4))), 1.8, .25)


@som('izanami_volta', -12)
def _():
    # 3 s com o mundo andando para tras: cada pancada nasce do fim e fecha no comeco; corre mais no meio, como os corpos
    d = 3.0
    # hora em que a fita passa por u (a mesma curva suave do codigo)
    hora = lambda u: d * np.interp(u, [k * k * (3 - 2 * k) for k in np.linspace(0, 1, 60)], np.linspace(0, 1, 60))
    c = []
    q = [('exp2', 1.0), (703247, 1.2), ('soco1', .5), (711657, .8), ('vidro', .5), ('exp3', .9), ('racha', 1.1), ('soco3', .5), (703248, .9), ('espada6', .8), ('canhao2', 1), ('casa1', .8), ('soco1', .5), ('exp1', 1.1)]
    for i, (n, x) in enumerate(q):
        fim = hora((i + 1) / len(q))
        sp = [1, 1.25, 1.55, 1.25][min(3, int(4 * i / len(q)))]
        x = src(n, 0, x * sp, sp, rev=True, fi=.12, fo=.004)
        t = fim - len(x) / g.SR
        if t < 0:
            x, t = x[int(-t * g.SR):], 0
        c.append((t, -3 - 2 * (i % 3), x))
    fita = [(0, .2), (.6, .7), (1.5, 1), (2.4, .7), (d, .3)]
    return sala(mix(d, *c, (0, -5, leva(421900, 0, d, 1.0, fita)), (0, -9, leva(700527, .1, 1.7, 1, [(0, 0), (.8, 1), (1.7, .2)])), (0, -4, sino_templo(d * .85, .85, True)), (0, -5, ronco(d, [(0, 34), (1.5, 58), (d, 36)], fita, [(0, 6), (1.5, 18), (d, 6)]))), 1.6, .2)


@som('izanami_fim', -11.5)
def _():
    # estala de volta no momento em que tudo comecou
    return sala(mix(3.2, (0, 0, src('lento_sai', 1.55, .33, 1, fo=.05)), (.0, 1, boom(1.1, 140, 38, 10, 3, 3)), (0, 0, sino_templo(3.2, 1.0)), (0, -2, src(486140, 0, 1.4, .7)), (.0, -5, src(131348, .07, 2, 1, fo=1.2)), (.25, -8, src(813114, .02, .8, .72))), 2.6, .3)


@som('izanami_morre', -13.5)
def _():
    # ele caiu la dentro: faltam 5 s, e o relogio aperta
    return sala(mix(5.0, (0, 0, sino_templo(3, .55)), (0, -2, src(725222, .19, 2.4, .65, fo=1.2)), (0, -1, boom(.9, 90, 38, 9, 3.6)), *[(.5 + .5 * i, -4, src(588575, 0, .5, .85)) for i in range(9)],
                    *[(.5 + .5 * i, -11, src(131348, .07, .2, 2.4, lo=1200, fo=.15)) for i in range(9)]), 2, .24)


# ==================================================================================================== Shift C, Susanoo: Corte

@som('corte_saca', -13)
def _():
    # .45 s: a espada do gigante sai da bainha e arma o golpe
    return sala(mix(.46, (0, 0, src('saca', .1, .5, .72)), (0, 0, boom(.4, 130, 50, 12, 6)), (0, -3, src(260554, .08, .5, .9)), (.02, -3, armadura(1, .75)), (0, -4, leva(563138, 5, .46, .65, [(0, .3), (.46, 1)], lo=120))), .8, .16)


@som('corte_solta', -9.5)
def _():
    # a meia lua de 40 blocos abre a paisagem
    m = mix(3.4, (0, 1, src('espadao', .28, 1.4, .55, fi=.004, fo=.7)), (0, 0, src('espada5', .06, 1.8, .6, fo=.9)), (0, 0, src(785927, 0, 3, .9, fo=1.4)), (0, 3, grave(2.4, 38, 3.2, 3.4, .07)), (.03, -1, src(222521, 1.6, 3, .9, fo=1.6)), (.0, -2, src('canhao1', 0, 2, .8, fo=1)),
            (.02, -4, src(260555, .1, 2.4, .7, fo=1.2)), (.01, -9, sino(1.8, 220, 2.6, bat=.005)))
    return sala(reforca(m, 4, bate=[0]), 1.9, .21)


def passa(k):
    # a lamina indo embora e cortando tudo no caminho; toca a cada .2 s, de onde ela esta
    v = [1, .9, 1.1, .96][k]
    d = .8
    return sala(mix(d, (0, 0, leva('terra1', 1 + .5 * k, d, 1.1 * v, [(0, .3), (.12, 1), (.4, .5), (d, 0)], fo=.3)), (0, -1, src(['golpe3', 'espadao', 'golpe1', 'katana'][k], [.17, .3, .07, .13][k], .5, .62 * v, fo=.25)),
                    (.04, -2, src([703247, 711657, 703248, 'casa2'][k], .01, .8, .9 * v, fo=.4)), (0, -6, leva(490166, 2 + k, d, .8, [(0, .3), (.12, 1), (d, 0)], lo=90, fo=.3))), .9, .15)


for _k in range(4):
    som(f'corte_passa_{_k + 1}', -14.5)(lambda k=_k: passa(k))


def acerta(k):
    v = [1, .88][k]
    return sala(mix(1.0, (0, 0, src('espada6', .55, .9, .8 * v)), (0, 0, src(504615, .13, .7, .75 * v)), (0, 1, boom(.6, 180, 46, 13, 5, 3)), (0, -2, src('final', 0, .9, .95 * v, fo=.4)), (.004, -11, sino(.8, 523 * v, 5))), 1, .16)


for _k in range(2):
    som(f'corte_acerta_{_k + 1}', -12)(lambda k=_k: acerta(k))


# ====================================================================================================

if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = SONS, EMENDA
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/madara')
    with Pool() as p:
        for r in p.imap(j.salva, sys.argv[1:] or list(SONS)):
            print(r, flush=True)
