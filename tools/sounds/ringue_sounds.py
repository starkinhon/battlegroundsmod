#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do ringue de boxe da Expansao do Itadori (sounds/itadori/ring_*.ogg): gravacoes do SoundLab e do Freesound CC0 em camadas.

Uso: python3 tools/sounds/ringue_sounds.py [ring_sino | ...]      (sem nome = todos)
As ferramentas sao as de jujutsu_sounds.py e as gravacoes estao em ringue_fontes.md. Todo som comeca no quadro do acontecimento.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
import jinwoo_sounds as j
from gilgamesh_sounds import mix, sala, src
from jinwoo_sounds import grave, leva, reforca

SONS = {}


def som(nome, alvo, **kw):
    def deco(f):
        SONS['itadori/' + nome] = (f, alvo, kw)
        return f
    return deco


@som('ring_sino', -13.5)
def _():
    # o sino do round: duas batidas de um sino de boxe de verdade, com o brilho segurado
    b = src(520998, .078, 3.4, .84, hi=2700, fo=2)
    c = src(520998, .078, 3.2, .845, hi=2700, fo=2)
    return sala(mix(2.8, (0, 0, b), (.24, -.5, c)), 1.8, .2)


@som('ring_conta', -15)
def _():
    # a contagem: uma batida so, mais curta
    return sala(mix(.9, (0, 0, src(520998, .078, 1.3, .84, hi=2700, fo=1))), 1.4, .18)


@som('ring_refletor', -14)
def _():
    # a chave grande vira e o refletor acende: estalo de ferro e o corpo dele
    m = mix(.8, (0, 1, src(131599, .312, .7, .85, hi=5000, fo=.5)), (0, 0, src(486536, .088, .9, .8, fo=.6)), (0, 1, grave(.4, 52, 2.4, 2.8, .05)))
    return sala(m, 1.6, .24)


@som('ring_poste', -11.5)
def _():
    # o poste sobe e trava na lona
    m = mix(1, (0, 1, src(340598, 1.9, .75, .72, hi=4200, fo=.5)), (0, 1, src('parede', 0, .9, .8, fo=.5)), (0, -3, src(879268, 0, .8, .8, fo=.5)), (0, 3, grave(.8, 44, 3, 3.3, .05)))
    return sala(reforca(m, 1.8, bate=[0]), 1.2, .18)


@som('ring_cordas', -14.5)
def _():
    # as cordas correm entre os postes e esticam
    m = mix(1, (0, 0, src('manto', 0, .5, 1.1, hi=5000, fo=.2)), (0, 0, src(802697, .44, .4, .85, hi=4500, fo=.2)), (.3, 2, src(802697, 2.49, .5, .62, hi=3500, fo=.3)), (.3, 1, grave(.5, 62, 1.6, 2.6, .05)), (.34, -3, src(664929, 2.83, .7, .8, hi=3500, fo=.4)))
    return sala(m, .9, .16)


@som('ring_corda', -11)
def _():
    # o corpo afunda na corda, ela range esticada e devolve (volta em 0,45 s)
    m = mix(1.2, (0, 2, src('bate3', 0, .7, .75, hi=2600, fo=.4)), (0, 0, src(802697, .44, .5, .6, hi=3500, fo=.3)), (0, 2, grave(.7, 50, 2.6, 3, .06)), (.05, 1, leva(664929, 3.45, .5, 1.1, [(0, .3), (.3, 1), (.5, 0)], hi=3500)),
            (.35, 1, src(540276, .02, .7, .7, hi=3800, fo=.4)), (.36, 1, src('swing', 1.86, .6, .8, hi=3000, fo=.3)))
    return sala(reforca(m, 1.5), .9, .15)


@som('ring_luva', -12)
def _():
    # a luva chega e fecha na mao: couro cheio batendo e o velcro
    m = mix(.8, (0, 2, src(654187, 1.312, .6, .85, hi=4000, fo=.35)), (0, 1, src('soco_m', 0, .5, .75, hi=2400, fo=.3)), (0, 1, grave(.4, 58, 2.4, 3, .05)), (.12, -4, src(267713, 1.88, .24, 1, hi=5000, fi=.02, fo=.08)), (.2, -5, src(704770, .8, .6, .8, hi=4000, fo=.3)))
    return sala(reforca(m, 1.2, bate=[0]), .8, .14)


@som('ring_apaga', -14.5)
def _():
    # a tecnica do oponente apaga: a energia estala e desliga
    return sala(mix(1, (0, 0, src('choque2', 0, .35, .8, hi=4500, fo=.25)), (0, 2, src(886834, 0, 1.4, .95, fo=.9)), (.04, -2, src('lento_entra', 0, .9, .9, hi=3000, fo=.5))), 1, .18)


@som('ring_queda', -10)
def _():
    # o corpo cai na lona, o tablado responde e ele quica uma vez
    m = mix(1.3, (0, 2, src(417994, .385, .9, .8, hi=4000, fo=.5)), (0, 1, src('cai', 0, .9, .8, hi=4000, fo=.5)), (0, 0, src('casa1', .69, .5, .6, hi=1800, fo=.3)), (0, 4, grave(1, 42, 3, 3.4, .05)), (.36, -5, src(504626, .42, .6, .85, hi=2500, fo=.35)))
    return sala(reforca(m, 2, bate=[0]), 1.1, .17)


@som('ring_plateia', -16.5)
def _():
    # as luzes abrem e a arena inteira levanta
    d = 3.8
    e = [(0, .15), (.5, .8), (1.3, 1), (2.4, .6), (d, 0)]
    return sala(mix(d, (0, 1, leva(130568, .1, d, 1, e, hi=3400)), (0, -2, leva(449915, 3, d, .94, e, hi=2800))), 2.2, .2)


@som('ring_delirio', -14)
def _():
    # o Black Flash acerta: a plateia explode
    d = 5
    e = [(0, .3), (.18, 1), (1.6, .9), (3.2, .5), (d, 0)]
    return sala(mix(d, (0, 1, leva(130568, .9, d, 1.04, e, hi=3800)), (0, 0, leva(449915, 3.6, d, 1, e, hi=3400)), (.05, 0, leva(397434, 2.2, d, .92, e, hi=2600))), 2.4, .2)


@som('ring_susto', -16)
def _():
    # a queda: a arena solta um "ooh" curto
    return sala(mix(1.6, (0, 1, src(324898, .8, 1.3, .84, hi=3000, fi=.05, fo=.8)), (0, -4, leva(130568, 11, 1.6, .85, [(0, .2), (.3, 1), (1.6, 0)], hi=2200))), 2.2, .28)


if __name__ == '__main__':
    from multiprocessing import Pool
    j.SONS, j.EMENDA = SONS, set()
    j.PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds')
    pede = sys.argv[1:]
    with Pool() as p:
        for r in p.imap(j.salva, [n for n in SONS if not pede or n.split('/')[1] in pede]):
            print(r, flush=True)
