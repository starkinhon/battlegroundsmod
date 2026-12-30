#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Livro dos Desafios (sounds/desafios/*.ogg). As ferramentas (src, mix, sala, master...) sao as de gilgamesh_sounds.py.

Uso: python3 tools/sounds/desafios_sounds.py [nome ...]      (sem nome = todos)
As gravacoes estao em desafios_fontes.md. A assinatura de cada chefe sai dos sons que o personagem ja tem no mod.
Em 30/12/2026 o Stark achou o som abafado no jogo ("fundo do quintal"): quase nada passava de 2 kHz. Estes saem mais claros, com menos sala
e menos grave. Rodar de novo sorteia outro ruido, entao so refaca o que for mudar.

A voz do menu: pedra, bloco e vento, porque a tela e uma ilha de blocos voando. O brilho fica nas batidas; som continuo agudo cansa o ouvido.
Os tempos sao os da tela: aberturas (MOV), segurar Lutar (0,8 s), o VS (LUTA) e o chefe destrancando (QB = 1,55 s).
"""
import os
import subprocess
import sys

import numpy as np
from scipy import signal

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
from gilgamesh_sounds import SR, T, boom, coro, curve, eq, fade, mix, ronco, sino, src

MOD = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds')
OUT = os.environ.get('DESAFIOS_OUT', os.path.join(MOD, 'desafios'))
SONS = {}
RACHA = .5


def som(nome, alvo=-16, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


def rnd():
    return g.rng.random()


def do_mod(nome, a=0.0, d=None, sp=1.0, hi=14000, fi=.003, fo=None):
    """Trecho de um som que ja esta no mod."""
    k = 'mod/' + nome
    if k not in g._cache:
        raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', f'{MOD}/{nome}.ogg', '-ac', '1', '-ar', str(SR), '-f', 'f32le', '-'], capture_output=True).stdout
        g._cache[k] = np.frombuffer(raw, np.float32).astype(np.float64)
    return src(k, a, d, sp, hi=hi, fi=fi, fo=fo)


def sala(x, seg, molhado):
    """A sala do Gilgamesh, menor e mais clara: aqui o som e de menu, perto do ouvido, nao no fundo do quintal."""
    return g.sala(x, seg * .55, molhado * .45, 9000, .006)


def perto(x, brilho=6.0, grave=-7.0):
    """Tira peso de baixo de 160 Hz e da presenca acima de 1,8 kHz (dB). O grave sozinho tomava o volume todo e o resto sumia."""
    F = np.fft.rfftfreq(len(x), 1 / SR)
    ganho = grave / (1 + (F / 160) ** 3) + brilho / (1 + (1800 / np.maximum(F, 1)) ** 3)
    return np.fft.irfft(np.fft.rfft(x) * g.db(ganho), len(x))


# ---------- pecas ----------

def bloco(k=0, sp=1.0):
    """Um bloco encaixando: o estalo da pedra e um toco grave."""
    return mix(.16, (0, 0, src(434130, 0, .2, sp * [.9, 1.04, .8, 1.15][k % 4], hi=13000, fo=.1)), (0, -10, boom(.11, 260 * sp, 120 * sp, 30, 26)))


def blocos(d, quando, forte=0.0, sp=1.0):
    """Blocos chegando: quando(u) leva 0..1 ao segundo em que cada um bate."""
    c = []
    n = 34
    for k in range(n):
        u = (k + rnd()) / n
        c.append((max(0, quando(u)), forte - 7 - 8 * rnd(), bloco(k, sp * (.8 + .45 * rnd()))))
    return mix(d, *c)


def ar(d, pts, sp=1.0, hi=1800, a=6.0):
    """Vento gravado com o volume desenhado."""
    x = src(361487, a, d * sp + .1, sp, lo=60, hi=hi, fi=.01, fo=.02)[:int(d * SR)]
    return x * curve(len(x) / SR + .001, pts)[:len(x)]


def queda(f=1.0):
    """Os pes do boneco na ilha."""
    return mix(.55, (0, -4, boom(.45, 160 * f, 50 * f, 16, 9)), (0, -1, src('passo', 0, .5, .9 * f, lo=90, hi=10800)), (.01, -4, src(711657, 0, .5, f, lo=120, hi=10800)))


def corrente(d, forte=0.0, sp=1.0, hi=6000):
    c = []
    t = 0
    while t < d:
        c.append((t, forte - 5 * rnd(), src(871034, .02 + rnd() * .2, .22, sp * (.6 + .35 * rnd()), lo=200, hi=hi, fo=.1)))
        t += .045 + .05 * rnd()
    return mix(d + .2, *c)


# ---------- mexer na tela ----------

@som('passa')
def _():
    return mix(.07, (0, 0, src(434130, 0, .08, 1.45, hi=13000, fo=.05)), (0, -9, boom(.05, 520, 330, 40, 40)))


@som('ilha')
def _():
    # a camera escorrega ate a outra ilha e ela encosta
    return sala(mix(.62, (0, -3, ar(.5, [(0, 0), (.14, 1), (.5, 0)], 1.5, 4900)), (0, -8, src('soco_ar1', 0, .5, .72, lo=120, hi=7200)),
                    (.27, -4, bloco(2, .8)), (.33, -9, bloco(0, 1)), (.28, -13, boom(.3, 115, 62, 14, 12))), .8, .12)


@som('universo')
def _():
    # sobe ou desce um andar inteiro: mais ar e mais peso
    return sala(mix(.95, (0, 0, ar(.85, [(0, 0), (.2, 1), (.5, .5), (.85, 0)], 1.1, 4100, 9)), (0, -7, src('joga1', 0, 1, .8, lo=110, hi=6200)),
                    (.36, -9, boom(.55, 115, 46, 10, 7)), (.36, -5, src('casa1', 0, .7, .95, lo=120, hi=9600)), (.42, -9, bloco(2, .7))), 1.1, .16)


@som('torre')
def _():
    # Modo Dungeons: pedra pesada arrastando e um coro la no fundo
    return sala(mix(2.0, (0, 0, src(558254, 0, 1.1, 1.05, hi=3100)), (0, -8, src(844329, 5.7, 1.2, 1, hi=3900, fi=.05)),
                    (.5, -2, boom(1.1, 100, 34, 8, 3.4)), (.3, -9, coro(1.6, (73.4, 110, 146.8), [(0, 0), (.4, 1), (1.6, 0)]))), 1.8, .26)


@som('duro')
def _():
    # Dificil ligado: ferro batendo e um rosnado curto
    return sala(mix(1.0, (0, 3, src(530486, 0, .9, .85, lo=150, hi=13000)), (0, -8, boom(.7, 130, 44, 12, 5)), (.04, -7, src(222523, .1, .9, .9, hi=1800, fi=.03))), 1.0, .16)


@som('normal')
def _():
    return mix(.4, (0, -2, bloco(0, .9)), (0, -8, sino(.4, 392, 9, ((1, 1), (2, .4)))), (.05, -9, bloco(3, 1.2)))


@som('lista')
def _():
    return mix(.3, (0, 0, src('manto', 0, .35, 1.5, hi=6200)), (.03, -5, bloco(1, 1.1)))


def notas(*f):
    return sala(mix(.5 + .1 * len(f), *[(k * .1, -k, sino(.6, n, 6, ((1, 1), (2, .55), (3, .3), (5.4, .14)))) for k, n in enumerate(f)], (0, -8, bloco(3, 1.1))), .9, .16)


som('chama')(lambda: notas(440))
som('entrou')(lambda: notas(440, 587.3))
som('saiu')(lambda: notas(440, 329.6))


@som('nega', brilho=0)
def _():
    # corrente trancada: mexe e nao abre
    return sala(mix(.6, (0, 0, corrente(.32, 0, .9)), (.02, -4, src(530486, 0, .3, 1.5, hi=6200)), (0, -8, boom(.2, 150, 80, 20, 14))), .6, .1)


# ---------- aberturas ----------

@som('abre_queda', corta=False)
def _():
    # o vento cresce na queda, a ilha freia em 0,71
    return sala(mix(1.9, (0, 0, ar(.9, [(0, .15), (.55, 1), (.7, .8), (.9, 0)], 1.6, 4900)), (0, -9, src('joga2', .9, .9, 1.1, hi=1800, fi=.3, fo=.2)),
                    (.71, 1, queda(.8)), (.71, -2, src('exp2', 0, 1.2, .9, hi=7200)), (.74, -5, src('casa1', 0, 1, .9, hi=9600)),
                    (1.06, -13, src(844329, 5.7, .45, 1.1, hi=3900, fi=.05, fo=.2))), 1.4, .18)


@som('fecha')
def _():
    return sala(mix(.8, (0, -3, blocos(.5, lambda u: .42 * u ** 1.3, sp=.85)), (0, -4, ar(.6, [(0, .4), (.15, 1), (.6, 0)], 1.3, 3600)), (.4, -10, boom(.35, 110, 52, 14, 10))), .8, .12)


# ---------- lutar ----------

@som('segura', corta=False)
def _():
    # 0,8 s puxando a ilha toda pra dentro: grave que sobe, pedra tremendo
    d = .82
    return mix(d, (0, 0, ronco(d, [(0, 55), (d, 124)], [(0, .1), (.7, 1), (d, 1)], [(0, 8), (d, 22)])),
               (0, -3, src('tremor', 1, d, 1, hi=600, fi=.4, fo=.02)), (0, 1, ar(d, [(0, 0), (d, 1)], 1.6, 4100, 12)),
               (0, -6, src('aura', 1, d, 1, hi=5500, fi=.5, fo=.02)))[:int(d * SR)]


@som('solta')
def _():
    return mix(.4, (0, 0, src('soco_ar2', 0, .4, .8, lo=100, hi=6200)), (0, -10, boom(.25, 90, 50, 12, 12)))


@som('pisa')
def _():
    return queda()


@som('luta', corta=False)
def _():
    # 0 arranca, 0,56 os nomes entram dos lados, 0,96 o VS crava, 1,85 a camera mergulha e 2,34 fica tudo branco
    return sala(mix(3.1, (0, -1, boom(.8, 170, 40, 10, 4)), (0, -5, src('launch', .25, .9, .8, hi=5300, fi=.01)),
                    (.56, -5, src('soco_ar1', 0, .5, .85, lo=120, hi=12000)), (.62, -3, src('golpe3', 0, .5, .8, lo=120, hi=12000)),
                    (.95, -1, boom(1.1, 190, 40, 12, 4)), (.95, 1, src(530486, 0, 1.4, .9, lo=120, hi=13000)), (.95, 1, src('final', 0, 1.2, .9, hi=13000)), (.95, -3, src('exp2', 0, 1.6, .9, hi=7200)),
                    (1.75, -1, ar(.65, [(0, 0), (.55, 1), (.65, 0)], 1.7, 5200)), (1.8, -5, src('grav2', 0, .8, 1.5, hi=700, fi=.4, fo=.08)),
                    (2.34, 1, boom(1.3, 120, 32, 7, 2.6)), (2.34, -4, src(785927, 0, 1.4, 1, hi=1800))), 1.8, .2)


def parte(x):
    """No jogo o relogio do VS para em 1,84 s ate a arena carregar: luta.ogg e o som ate ali, sumindo em 0,35 s, e
    luta_fim.ogg o resto. Um atras do outro, somam o som inteiro."""
    n, e = int(1.84 * SR), int(.35 * SR)
    c = np.concatenate([np.zeros(n), np.linspace(0, 1, e), np.ones(len(x) - n - e)])
    return (x * (1 - c))[:n + e], (x * c)[n:]


# ---------- chefe ----------

@som('chefe', -14)
def _():
    # todo chefe chega com isto por baixo: pancada, onda e pedra solta
    return sala(mix(1.9, (0, 0, boom(1.4, 160, 36, 9, 3, 2.8)), (0, -5, src(785927, 0, 1.6, .9, hi=3900)), (0, 0, src(711657, 0, 1.4, .8, lo=110, hi=10800)),
                    (0, -3, src('exp2', 0, 1.5, .85, hi=7200)), (.12, -6, src('casa1', 0, 1.2, .85, hi=9600))), 1.8, .2)


@som('trancado')
def _():
    # quem esta ali nao aparece: so o coracao, e a corrente mexendo
    b = lambda: mix(.4, (0, 0, boom(.28, 78, 46, 14, 11)), (.17, -4, boom(.26, 66, 40, 14, 12)))
    return sala(mix(2.1, (0, 0, b()), (.95, -2, b()), (0, -9, src(877805, .1, 1.6, .9, hi=400)), (.1, -13, corrente(.45, 0, .7, 5000))), 1.6, .25)


@som('aura', loop=True)
def _():
    # a presenca do chefe, em volta de 4 s sem emenda
    n = 4 * SR
    x = mix(6, (0, 0, ronco(6, 41, mod=1.5)), (0, -2, src('aura', 1, 6, 1, hi=2400, fi=.001, fo=.001)), (0, -4, src('voo', 5, 6, 1, hi=400, fi=.001, fo=.001)))[:6 * SR]
    f = SR
    y = x[f:f + n].copy()
    y[-f:] = y[-f:] * np.cos(np.linspace(0, np.pi / 2, f)) + x[:f] * np.sin(np.linspace(0, np.pi / 2, f))
    return y


def chefe(nome, alvo=-16, **kw):
    return som('chefe_' + nome, alvo, **kw)


@chefe('madara', brilho=1)
def _():
    return sala(mix(2.2, (0, -2, do_mod('sharingan', .3, 1.9, hi=7700)), (0, -1, do_mod('madara/izanami_olhos', 0, 2, hi=12000)), (.1, -9, do_mod('madara/katon_carga', 0, 1.6, hi=4700))), 1.2, .12)


@chefe('bills')
def _():
    # o deus gato dormindo: puxa o ar, ronrona e solta
    s = src(567723, 1.2, 2.3, .8, hi=2900, fi=.5, fo=.8)
    r = eq(np.tanh(3 * src(86756, 1, 2.6, .9, fi=.6, fo=.9)), 70, 700)
    return sala(mix(4.2, (0, 0, s), (.5, -1, r / np.abs(r).max()), (2.5, -5, src(121584, 1.2, 1.6, .7, hi=1800, fi=.3, fo=.8))), .9, .12)


@chefe('gojo', brilho=2)
def _():
    return sala(mix(2.3, (0, -1, do_mod('gojo/vazio_sinal', 0, .86)), (.3, -2, do_mod('gojo/vazio_estala', 0, 1.9, hi=12000)), (.34, -7, do_mod('gojo/dominio_tunel', .6, 1.8, hi=4700, fi=.2, fo=.9))), 1.4, .14)


@chefe('sukuna')
def _():
    # o Santuario sobe do chao em 0,3 s
    return sala(mix(2.4, (0, -1, src(558254, .2, .6, 1.3, hi=3400)), (.3, 0, do_mod('sukuna/alvo_abre', 0, .8)), (.3, -4, src(131348, 0, 2, .8, hi=3900, fo=1)),
                    (.05, -5, do_mod('sukuna/canto_gesto', 0.4, 2, hi=9600)), (.62, -9, do_mod('sukuna/desm_corte_1', 0, .8, hi=12000))), 1.5, .16)


@chefe('aizen')
def _():
    return sala(mix(2.3, (.1, -5, do_mod('aizen/dedo_embainha', 0, .8, .9, hi=12000)), (.48, 0, do_mod('aizen/reiatsu_solta', 0, 1.9)), (.5, -9, do_mod('aizen/kyoka_racha', 0, .8, .8, hi=9100))), 1.3, .14)


@chefe('kokushibo', brilho=2)
def _():
    return sala(mix(2.3, (0, -4, do_mod('aizen/dedo_ergue', 0, .5, .9, hi=8400)), (.05, 0, do_mod('kokushibo/forma1', .25, 1.7, .9, hi=10800)), (0, -5, do_mod('kokushibo/alongar', .5, 1.6, .8, hi=3100))), 1.4, .15)


@chefe('shigaraki')
def _():
    return sala(mix(2.3, (0, -1, do_mod('shigaraki/c_plantar', .75, 1.4, hi=4800)), (.1, -3, do_mod('shigaraki/decay_bloco', .7, 2, .8, hi=7200, fi=.05, fo=.9)), (.1, -8, src(400858, 4.2, 1.6, .8, hi=4700))), 1, .1)


@chefe('barbanegra')
def _():
    return sala(mix(2.6, (0, 0, do_mod('barbanegra/terremoto_trevas')), (.05, -2, do_mod('barbanegra/buraco_abre', 0, 2.4, hi=4200)), (.2, -4, do_mod('barbanegra/terremoto_luz', 0, .9, hi=6200)), (.4, -7, src('racha', 0, 1.6, .8, hi=4700))), 1.4, .14)


@chefe('joy_boy')
def _():
    # os tambores da liberdade
    return sala(mix(2.4, (0, 0, do_mod('luffy/gear_5_bate', 0, 1.7)), (.35, -3, do_mod('luffy/gear_5', .9, 2, hi=12000, fi=.05))), 1.1, .12)


@chefe('makima')
def _():
    return sala(mix(2.4, (0, -3, do_mod('makima/corrente_lanca', 0, .9, hi=12000)), (.17, 0, do_mod('makima/corrente_aperta', 0, 2)), (0, -4, do_mod('makima/ordem_voz', 0, 2))), 1.5, .16)


@chefe('pain')
def _():
    return sala(mix(2.5, (0, -1, do_mod('pain/shinra_mao', 0, 1)), (.24, 0, do_mod('pain/shinra_solta', 0, 2.2, hi=12000))), 1.5, .15)


@chefe('saitama')
def _():
    # sem show: ele so fecha a mao, e o ar inteiro sente
    return sala(mix(1.8, (0, -2, do_mod('saitama/normal_arma', 0, .5)), (.26, 0, boom(1.2, 105, 34, 8, 3)), (.26, -5, do_mod('saitama/normal_acerta', 0, 1.2, .8, hi=4200)), (.3, -8, ar(1.1, [(0, 0), (.15, 1), (1.1, 0)], .9, 1700))), 1.2, .14)


@chefe('gilgamesh')
def _():
    return sala(mix(2.4, *[(k * .09, -2 - k, do_mod(f'gilgamesh/portal_{k % 3 + 1}', 0, 1.4, 1 + .06 * k, hi=12000)) for k in range(5)], (.2, -5, do_mod('gilgamesh/porta_portais', 0, 2.1, hi=6700))), 1.5, .16)


@chefe('jinwoo')
def _():
    # os soldados saindo dos portais no chao
    return sala(mix(2.9, (0, 0, do_mod('jinwoo/dominio_olhos', 0, 1.6)), (.12, -1, do_mod('jinwoo/igris_surge', 0, 2.5, hi=10800, fo=.9)), (.3, -5, do_mod('jinwoo/beru_surge', 0, 2.2, hi=8400, fo=.9)), (.2, -11, src(232189, 11, 2.2, .85, hi=5300, fi=.4, fo=.9))), 1.5, .15)


# ---------- chefe destrancado ----------

@som('destranca', brilho=3, corta=False)
def _():
    # 0,29 a ultima SubAlma conta; 0,55 a 1,42 as correntes tremem e a luz racha o cadeado; 1,31 o arco solta; 1,42 a 1,55 tudo para
    d = 1.55
    f = int(1.42 * SR)
    c = [(0, 0, ronco(1.42, [(0, 38), (1.42, 88)], [(0, 0), (.5, .1), (1.4, 1), (1.42, 1)], [(0, 6), (1.42, 24)]))]
    t = .55
    while t < 1.4:
        u = (t - .55) / .85
        c.append((t, -15 + 14 * u - 3 * rnd(), src(871034, .02 + rnd() * .2, .2, .6 + .4 * u + .2 * rnd(), lo=200, hi=10100, fo=.09)))
        if rnd() < .45:
            c.append((t, -14 + 9 * u, src(262635, rnd() * RACHA, .15, .8, lo=300, hi=9100, fo=.1)))
        t += .075 - .045 * u
    c.append((.5, -4, ar(.92, [(0, 0), (.9, 1), (.92, 1)], 1.3, 2800, 12)))
    x = mix(d, *c)[:f]
    x[-int(.012 * SR):] *= np.linspace(1, 0, int(.012 * SR))
    return mix(d, (0, 0, x), (.29, -3, sino(.7, 587.3, 6, ((1, 1), (2, .4), (3, .15)))), (.29, -5, bloco(1, .9)), (1.31, -1, src(530486, 0, .1, 1.9, hi=10100, fo=.05)))[:int(d * SR)]


@som('estoura', -13.5, brilho=3)
def _():
    # o cadeado estoura, os elos caem, a sombra desaba em blocos (0,6 s) e o nome chega em 0,26
    elos = [(.12 + 1.1 * rnd() ** 1.4, -7 - 8 * rnd(), src(871034, .02 + rnd() * .2, .25, .65 + .5 * rnd(), lo=250, hi=13000, fo=.12)) for _ in range(22)]
    return sala(mix(2.6, (0, 0, boom(1.6, 190, 34, 10, 2.6, 2.8)), (0, -1, src('exp2', 0, 2, .85, hi=9600)), (0, 0, src(530486, 0, 1.2, 1, lo=120, hi=13000)), (0, 0, src(871034, 0, .6, .7, lo=200, hi=13000)), (.02, -5, src(624163, 0, 1, .9, lo=250, hi=13000)),
                    (.03, 0, blocos(.75, lambda u: .62 * u, sp=.8)), (.27, -4, src(616335, 0, 2.2, 1.5, hi=4800, fi=.01, fo=1.2)), (.27, -6, sino(1.8, 440, 2.6, ((1, 1), (1.5, .6), (2, .4), (3, .15)))), *elos), 1.8, .2)


def escreve(nome, x):
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(SR), '-ac', '1', '-i', '-', '-c:a', 'libvorbis', '-q:a', '5', '-map_metadata', '-1', f'{OUT}/{nome}.ogg'],
                   input=x.astype(np.float32).tobytes(), check=True)


def grava(nome):
    f, alvo, kw = SONS[nome]
    g.rng = np.random.default_rng(sum(map(ord, nome)))
    x = f()
    if kw.get('loop'):
        x = perto(x, 3)
        x = x * g.db(alvo - g.nivel(x))
    else:
        x = g.master(perto(x, kw.get('brilho', 6)), alvo, corta=kw.get('corta', True))
    os.makedirs(OUT, exist_ok=True)
    if nome == 'luta':
        a, b = parte(x)
        escreve(nome, a)
        escreve('luta_fim', b)
    else:
        escreve(nome, x)
    P, F = np.abs(np.fft.rfft(x)) ** 2, np.fft.rfftfreq(len(x), 1 / SR)
    print(f'{nome:18s}{len(x) / SR:5.2f} s  {g.nivel(x):6.1f} LUFS  pico {20 * np.log10(np.abs(x).max()):5.1f}  >2,5 kHz {P[F > 2500].sum() / P.sum():4.0%}  centro {(P * F).sum() / P.sum():5.0f}')


if __name__ == '__main__':
    for n in sys.argv[1:] or SONS:
        grava(n)
