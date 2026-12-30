#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons da expansao ABERTA do Sukuna, Shift+V (sounds/sukuna/aberta_*.ogg), em estereo e em camadas: gravacoes (Freesound CC0 e a
pasta de efeitos do Stark) + graves sintetizados. As ferramentas sao as de gilgamesh_sounds.py e jinwoo_sounds.py.

Uso: python3 tools/sounds/sukuna_aberta_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes estao listadas em sukuna_aberta_fontes.md.

E outro ataque, com som proprio (Stark, 2026-12-29): nada daqui vem do V. O fio da cena e o SILENCIO antes de cada pancada: o preto
engole o som, as maos ficam so com o coracao, a agua prende o folego antes do Santuario estourar, a cidade cala antes do primeiro corte.
Os tempos sao os de ShrineOpenTimes, lidos aqui pelo mesmo relogio (tt). Um som por momento, para nunca sair do lugar.
Nada de chiado sintetico que sobe. Todo som some aos poucos; os de SECO param de proposito, so a sala continua.
"""
import os
import subprocess
import sys

import numpy as np
from scipy import signal
from scipy.ndimage import maximum_filter1d, uniform_filter1d

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gilgamesh_sounds as g
from gilgamesh_sounds import SR, boom, coro, curve, db, eq, fade, ronco, src
from jinwoo_sounds import grave, leva

PASTA = os.path.join(g.ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/sukuna')
SONS = {}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


def R(a=0.0, b=1.0):
    return a + (b - a) * g.rng.random()


# ---------- o relogio da cena (ShrineOpenTimes) ----------

INI, PRETO, MAOS, PILAR, POCA, AFUNDA, INCHA, BUM = .5, 1.55, 2.45, 3.45, 4.1, 4.98, 5.75, 6.55
QUEDA, CAVE, DENTRO, ESPERA, CORTE = BUM + .74, 8.7, 10.55, 11.85, 12.6
DESL, CHUVA, COME, PULO, BRANCO, VAZIO = CORTE + .6, CORTE + 2.3, 16.65, 17.15, 22.45, 47.85
RITMO = [(0, 1.2), (.5, 1.4), (1.1, 1.85), (1.9, 1.8), (3.2, 1.65), (3.5, 2.1), (3.66, 3.9), (3.98, 3.9), (4.12, 1.9), (4.25, 1.35), (4.8, 1.4), (5, 1.95),
         (5.7, 1.75), (6.1, 1.8), (BUM - .12, 2.0), (BUM, 1.0), (BUM + .24, 1.05), (BUM + .42, 2.0), (QUEDA, 1.25), (QUEDA + .5, 1.65), (8.9, 1.55), (10, 1.4), (DENTRO, 1)]


def _tela():
    x = (np.arange(4000) + .5) / 4000 * DENTRO
    k = np.clip(np.searchsorted([p[0] for p in RITMO], x) - 1, 0, len(RITMO) - 2)
    a, b = np.array(RITMO)[k], np.array(RITMO)[k + 1]
    u = np.clip((x - a[:, 0]) / (b[:, 0] - a[:, 0]), 0, 1)
    return np.concatenate([[0], np.cumsum((a[:, 1] + (b[:, 1] - a[:, 1]) * u * u * (3 - 2 * u)) * DENTRO / 4000)])


TELA = _tela()


def tela(c):
    return TELA[-1] + c - DENTRO if c >= DENTRO else float(np.interp(c / DENTRO * 4000, np.arange(4001), TELA))


def tt(a, b):
    """Segundos de tela entre dois momentos da cena."""
    return tela(b) - tela(a)


# ---------- estereo ----------

def mix(d, *cam, cauda=None):
    """cam = (t, dB, som[, lado]): lado de -1 (esquerda) a 1 (direita). Depois de d sobra a cauda."""
    n = int((d + (min(2.4, max(.5, .4 * d)) if cauda is None else cauda)) * SR)
    out = np.zeros((2, n))
    for t, v, x, *lado in cam:
        p = lado[0] if lado else 0
        i = max(0, int(t * SR))
        x = x[..., :max(0, n - i)]
        a = (p + 1) * np.pi / 4
        lr = x if x.ndim == 2 else np.stack([x * np.cos(a) * 1.414, x * np.sin(a) * 1.414])
        out[:, i:i + lr.shape[1]] += lr * db(v)
    return out


def abre(x, ms=13, fora=.5):
    """Uma gravacao mono ocupa os dois lados: cada ouvido leva um pouco dela atrasada, com sinal trocado."""
    k = int(ms * SR / 1000)
    y = eq(np.concatenate([np.zeros(k), x[:-k]]), 180)
    return np.stack([x + fora * y, x - fora * y])


def sala(x, seg=2.0, molhado=.25, escuro=4200, pre=.018):
    """A sala e a rua: cada ouvido tem a sua, por isso o som fica em volta."""
    n, p = int(seg * SR), int(pre * SR)
    out = np.array(x)
    for c in (0, 1):
        ir = np.random.default_rng(3 + c).standard_normal(n) * np.exp(-6.9 * np.arange(n) / n)
        ir = eq(ir, 150, escuro)
        ir /= np.sqrt(np.sum(ir ** 2))
        w = signal.fftconvolve(.7 * x[c] + .3 * x[1 - c], ir)[:x.shape[1]]
        out[c, p:] += w[:-p] * molhado
    return out


def corta(x, t, cai=.12):
    """Seco: em t tudo para (a sala entra depois e continua)."""
    e = np.ones(x.shape[1])
    i, k = int(t * SR), int(cai * SR)
    e[i:] = 0
    e[max(0, i - k):i] = np.cos(np.linspace(0, np.pi / 2, k))[-(i - max(0, i - k)):] ** 2
    return x * e


def reforca(x, sobe=5.0, corpo=.5):
    """Grave reforcado: so no meio (os dois lados iguais), com harmonicos para caixinha pequena."""
    x = x / (np.abs(x).max() + 1e-9)
    m = x.mean(0)
    low = signal.sosfiltfilt(signal.butter(2, 115, 'lp', fs=SR, output='sos'), m)
    p = np.abs(low).max() + 1e-9
    return x + (10 ** (.45 * sobe / 20) - 1) * low + corpo * p * eq(np.tanh(4 * low / p + .3), 90, 420)


def desenha(x, *pts):
    """Volume em dB por pontos (t, dB) em cima da mistura pronta: a pancada chega inteira e abre espaco pro que vem."""
    return x * 10 ** (curve(x.shape[1] / SR + .01, pts)[:x.shape[1]] / 20)


def clareia(x, teto):
    """Grave demais some em caixinha: baixa so o que esta sob 90 Hz ate ele ser no maximo `teto` da energia."""
    low = signal.sosfiltfilt(signal.butter(2, 90, 'lp', fs=SR, output='sos'), x)
    for q in np.arange(0, 1, .04):
        y = x - q * low
        X, fr = np.abs(np.fft.rfft(y.mean(0))) ** 2, np.fft.rfftfreq(y.shape[1], 1 / SR)
        if X[fr < 90].sum() < teto * X.sum():
            break
    return y


def nivel(x):
    """Sonoridade do trecho mais alto (400 ms, LUFS, os dois lados somados como o jogo toca)."""
    e = sum((g_ ** 2 for g_ in (kw(x[0]), kw(x[1]))))
    b = int(.4 * SR)
    if len(e) < b:
        e = np.pad(e, (0, b - len(e) + 1))
    c = np.cumsum(np.concatenate([[0], e]))
    return -.691 + 10 * np.log10((c[b:] - c[:-b]).max() / b + 1e-12)


def kw(x):
    import pyloudnorm
    for f in pyloudnorm.Meter(SR, block_size=.4)._filters.values():
        x = f.apply_filter(x)
    return x


def limita(x, teto=db(-1.6)):
    n = int(.018 * SR)
    pk = maximum_filter1d(np.abs(x).max(0), 2 * n + 1)
    return x * uniform_filter1d(np.minimum(1, teto / (pk + 1e-12)), n)


def master(x, alvo, fim=None):
    x = np.stack([eq(c, 27) for c in x])
    a = np.abs(x).max(0)
    u = len(a) - np.argmax(a[::-1] > a.max() * db(-60))
    x = x[:, :min(len(a), u + int(.05 * SR))]
    n = int((fim if fim else min(2.6, .4 * x.shape[1] / SR)) * SR)
    x[:, -n:] *= np.cos(np.linspace(0, np.pi / 2, n)) ** 2
    # o nivel e medido somando os dois lados: um som mono igual nos dois ouvidos le 3 dB a mais que o arquivo mono
    alvo += 3
    if alvo > -8.5:
        x = np.tanh(x * db(alvo + 2 - nivel(x)))
    for _ in range(4):
        x = limita(x * db(alvo - nivel(x)))
    return x


def laco(x, d, cruza=2.0):
    """Fecha em volta de d segundos: o que passa do fim cruza com o comeco."""
    n, k = int(d * SR), int(cruza * SR)
    y = np.array(x[:, k:k + n])
    u = np.linspace(0, np.pi / 2, k)
    y[:, -k:] = y[:, -k:] * np.cos(u) + x[:, :k] * np.sin(u)
    return y


# ---------- materia ----------

LAMINA = [(512785, .1, .6), (370204, 0, .6), (512785, .72, .7), (512785, 1.48, .7), (512785, 2.36, .8), (448009, .2, 1.0), ('espada6', .54, 1.3), ('espadao', .06, 1.4)]
FIO = [(846415, 2.66, 1.3), (592021, 2.4, 1.0), (846415, 4.72, 1.1), (611310, 8.16, 1.1), (846415, 7.4, 1.4)]
PEDRA = [711657, 703247, 703248, 332058, 'casa2', 321477, 522099]


def lamina(k, sp=1.0, fo=.3):
    i, a, d = LAMINA[k % len(LAMINA)]
    return src(i, a, d, sp, fo=fo)


def fio(k, sp=1.0):
    i, a, d = FIO[k % len(FIO)]
    return src(i, a, d, sp, fo=.8)


def coracao(sp=.7, d=.75):
    """O coracao com corpo: os harmonicos dele aparecem em qualquer caixa, e o couro molhado da o toque."""
    x = src(588575, 0, d, sp)
    y = eq(np.tanh(5 * x + .4), 95, 700)
    w = src(207142, 2.65, .3, .8, fo=.2, lo=150)
    z = x + .75 * y / (np.abs(y).max() + 1e-9)
    n = min(len(z), len(w))
    z[:n] += .14 * w[:n]
    return fade(z / np.abs(z).max(), .003, .15)


def pedras(d, n, ganho, t0=0.0, curva=1.0, sp=1.0):
    return [(t0 + d * ((i + R()) / n) ** curva, ganho - 6 * R(), src(PEDRA[int(R() * 7)], .02, .5 + .5 * R(), sp * R(.65, 1.15), fo=.25), R(-.9, .9)) for i in range(n)]


def ossos(d, n, ganho, t0=0.0, sp=.8):
    q = [(202102, .2), (202102, 1.6), (202102, 3.1), (473526, .3), (473526, 1.9), (473526, 3), (249319, .3), (574752, 2)]
    return [(t0 + d * (i + R()) / n, ganho - 5 * R(), src(q[(i * 3) % 8][0], q[(i * 3) % 8][1], .9, sp * R(.7, 1.1), fo=.3), R(-.9, .9)) for i in range(n)]


# ==================================================================================================== a abertura

@som('aberta_gesto', -12)
def _():
    # 0 a 1.8 s: a tecla. O sino de um templo, o ceu fica vermelho e o vento muda de lado
    d = tt(INI, PRETO)
    e = [(0, 0), (.25, .5), (d, 1), (d + .5, 0)]
    m = mix(d, (0, 1, src(397352, 0, 7, .62, fo=3)), (0, -2, src(131348, .02, 4, .6, fo=2.4), -.3), (0, 0, boom(1.3, 120, 36, 8, 2.8, 3)), (.1, 0, abre(leva(361487, 3, d + .5, .6, e))), (.3, -2, abre(leva(410343, .4, d, .45, [(0, 0), (.6, 1), (d, .3)]))),
            (.05, -6, src('manto', 0, .9, .85), .4), (.75, -7, src('manto', 0, .9, .7), -.4), (.2, -5, coro(d + .4, (49, 73.4, 98, 103.8), e)), (.55, 0, coracao(.7)), (1.3, 1, coracao(.66)), cauda=2.4)
    return sala(reforca(m, 2.5), 2.6, .28)


@som('aberta_preto', -10.5)
def _():
    # 1.8 a 3.4 s: o preto sai dele em espinhos e engole tudo; o som do mundo vai junto e some de uma vez
    d = tt(PRETO, MAOS)
    e = [(0, .25), (.5 * d, .6), (d, 1)]
    rasga = [(d * (i / 9) ** .8, -4 + .5 * i, src([719005, 565970, 676626][i % 3], [3.28, .08, .02][i % 3] + (.9 * (i // 3) if i % 3 == 0 else 0), .9, .75 - .03 * i, fo=.3), (-.9, .8, -.4, .5)[i % 4]) for i in range(9)]
    m = mix(d, (0, 1, boom(1.2, 150, 34, 10, 3, 3)), *rasga, (0, 1, abre(leva(763799, 1, d, .7, e), 17)), (0, 0, abre(leva(222521, .6, d, .7, e))), (.1, 0, abre(leva(222523, .3, d - .1, .6, [(0, 0), (d, 1)]))), (.2 * d, -1, abre(leva(643684, 4, .8 * d, .6, [(0, 0), (.8 * d, 1)]))),
            (0, -1, ronco(d, [(0, 34), (d, 58)], e, [(0, 5), (d, 17)])), cauda=2.2)
    return sala(reforca(corta(m, d, .05), 3), 1.9, .22)


@som('aberta_maos', -20)
def _():
    # 3.4 a 5.1 s: escuro. So as maos acesas, o coracao e alguem respirando perto
    d = tt(MAOS, PILAR)
    e = [(0, .2), (.4, 1), (d, .8)]
    m = mix(d, (.06, 3, coracao(.62, .9)), (.72, 3, coracao(.62, .9)), (1.26, 4, coracao(.64, .8)), (.15, -7, abre(leva(338344, 1.6, d, .75, e))), (0, -3, leva(713696, 1, d, .6, e)), (.1, -11, src(616335, 0, 5, .5, fo=2.4), .3), (.5, -13, abre(leva(763799, 6, d - .5, .8, [(0, 0), (.6, 1), (d - .5, .2)]), 21)), cauda=1.2)
    return sala(m, 2.4, .32)


@som('aberta_pilares', -11)
def _():
    # 5.1 a 7.3 s: treze pilares rompem o chao, tombam uns contra os outros e fecham em cima dele
    d = tt(PILAR, POCA)
    nasce = [0, .03, .05, .07, .09, .11, .13, .27, .28, .3, .47, .51]
    c = []
    for i, n in enumerate(nasce):
        t, l = tt(PILAR, PILAR + n), (-.8, .7, -.3, .9, -.6, .4, .1)[i % 7]
        c += [(t, -1 - i % 3, src([522099, 711657, 'parede', 512243, 'casa2'][i % 5], [0, 0, 0, .1, 0][i % 5], 1.3, .62 + .05 * (i % 4), fo=.7), l), (t, -4, boom(.6, 130, 44 + 2 * (i % 4), 12, 6), l * .3)]
    # pedra arrastando em pedra enquanto tombam, cada vez mais junto
    t0 = tt(PILAR, PILAR + .33)
    e = [(0, 0), (.4, .6), (d - t0, 1)]
    c += [(t0, 1, abre(leva(844329, 5, d - t0, .6, e), 15)), (t0, 0, abre(leva(457529, 1, d - t0, .55, e), 11)), (t0, -3, leva(455757, 2, d - t0, .6, e), -.5), (t0, -1, ronco(d - t0, [(0, 36), (d - t0, 52)], e, [(0, 6), (d - t0, 15)]))]
    c += [(t0, -7, coro(d - t0, (98, 103.8, 146.8, 155.6), e))]
    m = mix(d, (0, 0, src('racha', .02, 2.4, .75, fo=1.2)), (0, 2, grave(1.6, 40, 3, 3.3, .06)), *c, *pedras(d - .3, 12, -11, .2), cauda=1.6)
    return sala(reforca(corta(m, d, .06), 3), 1.7, .2)


@som('aberta_fecha', -8)
def _():
    # 7.3 s: a piramide fecha, o preto vira a poca. 1.3 s depois tudo afunda e o som vai para debaixo d'agua
    d, s = tt(POCA, INCHA), tt(POCA, AFUNDA)
    e = [(0, 0), (.5, 1), (d - s - .2, .5), (d - s + .3, 0)]
    m = mix(d, (0, 2, src(721600, .1, 2.2, .7, fo=1.4)), (0, 1, src('parede', 0, 1.8, .6, fo=1.2)), (0, 1, src(577408, 0, 1.3, .7)), (0, 4, grave(2.4, 34, 3.2, 3.6, .05)), (.02, 0, abre(src(442773, 0, 2.1, .7, fo=1.2))), (.1, -4, src(378262, .8, 2.2, .7, fo=1), .5), (0, -5, src(397352, 0, 5, .45, fo=3)),
            *pedras(1.2, 7, -11, .15),
            (s, 0, abre(src(529794, 0, 5, .7, fo=2.4), 19)), (s, 2, src(789889, 2, 2.2, .8, fi=.1, fo=1.2)), (s + .1, 2, abre(leva(184304, 10.5, d - s, .62, e), 23)), (s + .2, -2, abre(leva(577880, 1, d - s, .8, e), 17)), (s, -2, abre(leva(844329, 5, 1.3, .45, [(0, .4), (.5, 1), (1.3, 0)], hi=700))), cauda=1.4)
    return desenha(sala(reforca(m, 4), 2.3, .24), (0, 0), (.35, 0), (1.1, -7), (s, -5), (d, -8))


@som('aberta_incha', -13)
def _():
    # 10 a 11.5 s: a poca vazia. Dois coracoes debaixo d'agua, ela incha... e prende o folego
    d, p = tt(INCHA, BUM), tt(INCHA, BUM - .1)
    b = [tt(INCHA, INCHA + .02), tt(INCHA, INCHA + .32)]
    e = [(0, 0), (p * .45, .15), (p, 1)]
    c = []
    for i, t in enumerate(b):
        c += [(t, 3 + 2 * i, coracao([.5, .46][i], .9)), (t, 2 + 2 * i, boom(.8, 95, 36, 9, 4.6, 3)), (t, -4 + 2 * i, src(207142, [2.65, 7][i], 1.4, .6, fo=.7), (-.3, .3)[i]), (t, -5 + 2 * i, src(511275, 0, 1.6, .5))]
    m = mix(d, *c, (0, 0, abre(leva(577880, 2, p, .7, e), 19)), (0, 1, abre(leva(184304, 11, p, .5, e), 15)), (.35 * p, 2, abre(leva(171945, 10, .65 * p, .5, [(0, 0), (.65 * p, 1)]))), (0, 0, ronco(p, [(0, 32), (p, 54)], e, [(0, 4), (p, 16)])), (.2 * p, 0, abre(leva(456806, 1, .8 * p, .6, [(0, 0), (.8 * p, 1)], lo=120))), (.4 * p, -3, abre(leva(222523, .3, .6 * p, .55, [(0, 0), (.6 * p, 1)], lo=90))), cauda=.6)
    return sala(corta(m, p, .035), .5, .12)


@som('aberta_estoura', -6.5)
def _():
    # 11.5 s: o Santuario e arremessado de dentro da poca, com a boca aberta. Um rugido, a agua inteira subindo
    d = tt(BUM, QUEDA)
    m = mix(d + 1.2, (0, 2, src(147879, 0, 4, .8, fo=2)), (0, 2, src(519008, 0, 2, .75, fo=1)), (0, 5, grave(3, 31, 3.6, 3.9, .05)), (0, 2, abre(src('exp4', 0, 3, .75, fo=1.8))), (.02, 1, abre(src(442773, 0, 2.2, .62, fo=1.2), 17)), (.0, 2, abre(src(665883, 3, 3.4, .62, fi=.02, fo=1.6), 11)), (.03, 2, abre(src(145729, 0, 2.6, .62, fo=1.4), 19)),
            (.05, 0, src(204912, 0, 2, .7, fo=.8)), (.1, -3, abre(src(789889, 1.8, 2.4, .9, fo=1.4), 23)), (0, 0, src('racha', .02, 3, .65, fo=1.6)), *pedras(1, 9, -9, .05), cauda=2.2)
    return desenha(sala(reforca(m, 4.5), 2.4, .22), (0, 0), (.7, 0), (1.02, -10), (2.2, -15), (9, -20))


@som('aberta_queda', -7)
def _():
    # 12.5 s: ele desaba na agua. Depois tudo em preto e branco: a agua escorrendo, os dentes, a boca respirando
    d = tt(QUEDA, CAVE)
    e = [(0, 0), (.9, 1), (d - .4, .8), (d + .8, 0)]
    m = mix(d, (0, 2, src(721600, .1, 4, .6, fo=2.4)), (0, 5, grave(3.2, 29, 3.4, 3.8, .04)), (0, 1, src('predio2', 0, 4, .7, fo=2.2)), (.02, 1, abre(src(442773, 0, 2.2, .75, fo=1.2), 13)), (.15, 0, abre(src(442773, 0, 2.2, .5, fo=1.6), 21)), (0, 0, src(18654, 0, 5, .5, fo=3)),
            (.5, 0, abre(leva(378262, .9, 2, .8, [(0, 0), (.4, 1), (2, 0)]))), (.6, -8, abre(leva(276577, 0, d, .55, e), 17)), (.9, -13, leva(455757, 4, d - .9, .5, [(0, 0), (.6, 1), (d - .9, .2)]), -.5), (.6, -14, coro(d, (49, 73.4, 98, 103.8), e)), *[(1 + .23 * i + .1 * R(), -20 - 4 * R(), src(207142, 2.65 + i % 3, .4, R(1.1, 1.6)), R(-.9, .9)) for i in range(7)],
            *pedras(1.3, 8, -9, .1), cauda=2)
    return desenha(sala(reforca(m, 4.5), 2.7, .25), (0, 0), (.5, 0), (1.3, -7), (2, -10), (9, -12))


@som('aberta_caveiras', -12.5)
def _():
    # 14.7 a 17.3 s: caveiras e chifres sobem em volta da boca. Osso batendo em osso, um chifre de guerra bem longe, o coro
    d = tt(CAVE, DENTRO)
    e = [(0, .1), (.7 * d, .8), (d, 1), (d + .7, 0)]
    m = mix(d, (0, 0, boom(1.2, 110, 36, 8, 3, 3)), (0, 1, src(202102, .3, 2.6, .7, fo=1), -.3), *ossos(d - .3, 17, -2, .05), (.1, -3, abre(leva(482686, 0, d + .7, .52, e), 19)), (0, -1, coro(d + .7, (49, 98, 103.8, 146.8, 155.6), e)), (.2, -3, abre(leva(844329, 5, d - .2, .5, [(0, 0), (.6, 1), (d - .2, .3)]))),
            (0, -1, ronco(d + .5, [(0, 36), (d, 50)], e + [(d + .8, 0)], [(0, 3), (d, 8)])), (.2 * d, 0, coracao(.6)), (.55 * d, 1, coracao(.62)), (.82 * d, 2, coracao(.66)), cauda=1.4)
    return sala(m, 2.6, .28)


@som('aberta_cidade', -11)
def _():
    # 17.3 a 19.4 s: a cor volta e a cidade esta vermelha. Gongo, fogo longe... e meio segundo antes do corte, nada
    d = tt(DENTRO, CORTE)
    p = d - .5
    e = [(0, 1), (.6, .7), (p, .5)]
    m = mix(d, (0, 2, src(18654, 0, 5, .55, fo=2)), (0, 0, src(372008, 3.6, 5, .75, fi=.02, fo=2)), (0, 2, grave(2, 37, 3, 3.3, .08)), (0, -1, src(577408, 0, 1.3, .6)), (0, -2, abre(leva(232185, 8, p, .7, e), 21)), (0, -4, abre(leva(361487, 11, p, .6, e))), (0, -4, coro(p, (49, 73.4, 98, 103.8), e)), (.75, 0, coracao(.62)), (1.3, 0, coracao(.62)), cauda=1.2)
    return sala(reforca(corta(m, p, .35), 2.5), 1.1, .16)


# ==================================================================================================== os cortes

@som('aberta_corte', -9)
def _():
    # 19.4 s: UMA linha atravessa a cidade. Seco, limpo, e o aco cantando sozinho por mais de meio segundo
    d = 1.6
    m = mix(d, (0, 2, lamina(0, .6, .4)), (0, 2, lamina(5, .7)), (.03, 0, lamina(6, .55, .6), -.3), (0, 0, boom(.45, 210, 52, 18, 8, 3)), (0, -2, abre(src(721072, .8, 2.4, .9, fo=1.8, lo=300), 9)), (.02, 0, fio(0, .6), -.5), (.06, -1, fio(4, .52), .5), (.1, -5, src(616335, 0, 4, 1.6, fo=2)), cauda=2)
    return sala(m, 3, .3, 6500)


@som('aberta_desliza', -9)
def _():
    # 20 a 21.7 s: os predios percebem. Primeiro raspam devagar, depois a cidade inteira escorrega e cai
    d = tt(DESL, CHUVA)
    e = [(0, .15), (.6, .5), (d, 1), (d + .8, .5), (d + 2, 0)]
    m = mix(d + .6, (0, 1, abre(leva(844329, 5, d + 1.6, .55, e), 17)), (.1, -2, src(238289, .2, 2.6, .6, fo=1), -.7), (.5, -3, src(457529, 3, 2.6, .6, fo=1), .7), (.35, -4, src(336425, 0, 3, .8, fo=1), .6), (.9, -2, src(336425, .3, 3, .65, fo=1.2), -.7), (1.2, -3, src(244238, 0, 1.5, .7, fo=.6), .3),
            (.5, 0, abre(leva('predio1', .5, d + 1.4, .8, [(0, .1), (1, .8), (d, 1), (d + 1.4, 0)]), 23)), (1.15, 1, src('predio2', .1, 4, .7, fo=2), -.4), (1.4, 1, src(845932, 0, 4, .75, fo=2), .5), (1.15, 2, grave(2, 35, 2.6, 3.4, .06)), (0, 0, ronco(d, [(0, 32), (d, 44)], e, [(0, 5), (d, 12)])), *pedras(1.6, 14, -9, .7), cauda=2)
    return desenha(sala(reforca(m, 3.5), 2.4, .2), (0, 0), (d - .1, 0), (d + .1, -8), (d + 1.5, -14), (9, -20))


@som('aberta_chuva', -7.5)
def _():
    # 21.7 s: comeca a chuva. Sete cortes grandes nas horas deles, cada um de um lado
    h = [(0, 4, .62, -.5), (.14, 0, .7, .6), (.38, 6, .7, 0), (.5, 7, .55, .5), (.67, 2, .6, -.8), (.92, 5, .7, .2), (1.22, 3, .66, .8)]
    c = []
    for i, (t, k, sp, l) in enumerate(h):
        c += [(t, 1 - i % 2, lamina(k, sp, .4), l), (t, -3, fio(i, .65), -l), (t, -1, boom(.5, 180, 50, 16, 7), l * .3), (t + .04, -4, src([711657, 703247, 'casa2', 'parede', 522099, 703248, 512243][i], .02, 1.2, .8, fo=.6), -l * .6)]
    m = mix(2.0, *c, (0, 4, grave(2.2, 36, 3.2, 3.6, .06)), (0, 1, src(840628, .62, 3, .8, fo=1.8)), (.5, 1, grave(1.6, 40, 2.6, 3.2, .06)), (.2, -1, abre(src(845932, .3, 4, .85, fo=2))), *pedras(2, 12, -10, .3), cauda=2)
    return sala(reforca(m, 3), 2.2, .2)


@som('aberta_come', -11)
def _():
    # 23.4 a 29.2 s: os cortes comem a cidade do meio para fora e ela vira po. Comeca pedra e vidro, termina areia
    d = tt(COME, BRANCO)
    e = [(0, .2), (1, .9), (3.6, 1), (d, .45), (d + 1.8, 0)]
    a = [(0, .2), (2, .5), (4.4, 1), (d, .9), (d + 1.8, 0)]
    m = mix(d, (0, 0, abre(leva('predio1', 1, d + 1.8, 1, e), 23)), (0, 0, abre(leva('penhasco', 2, d + 1.8, .85, e), 17)), (.4, -1, src(845932, 0, 7, .8, fo=3), -.6), (2.1, -1, src(721600, 0, 6, .75, fo=3), .6), (3.6, -3, src('predio2', 0, 6, .8, fo=2.6), -.3),
            (1.2, -8, src(336425, 0, 3.4, .8, fo=1.4), .8), (2.8, -8, src(336425, .4, 3, .7, fo=1.4), -.8), (3.4, -10, src(238289, 0, 3, .55, fo=1.2), .4), (0, -8, abre(leva(740051, 12, d + 1.8, .6, a, hi=6000), 27)), (0, 2, ronco(d + 1.6, [(0, 32), (3, 42), (d, 30)], e, [(0, 6), (3, 11), (d, 4)])), (0, -2, abre(leva(222521, .5, d + 1.8, 1, e))),
            *pedras(d, 30, -10, .1, .9), cauda=2.2)
    return sala(reforca(m, 3), 2.2, .18)


@som('aberta_pouso', -9.5)
def _():
    # 23.9 s: ele pula da boca e .72 s depois pisa na rua. O jogo volta com ele no chao
    m = mix(1.8, (0, -4, src('manto', 0, .9, .8), -.2), (0, -6, src('passo', 0, .9, .8)), (.18, -7, src('manto', 0, .9, .65), .3), (.72, 2, src('socao', 0, 1.2, .65)), (.72, 1, src(522099, 0, 1.2, .7)), (.72, 1, src('parede', 0, 2, .75, fo=1)), (.72, 4, grave(1.5, 42, 3, 3.3, .06)), *pedras(.9, 8, -8, .76), cauda=1.4)
    return sala(reforca(m, 3), 1.7, .18)


def gigante(k):
    # cada gigante abre de uma vez, fica parado no ar e fecha
    sp = [.55, .62, .5, .58, .66][k]
    m = mix(1.7, (0, 2, lamina([7, 5, 6, 0, 2][k], sp, .5)), (0, 0, lamina([2, 0, 4, 7, 5][k], sp * 1.15, .4), [-.6, .6, 0, .5, -.5][k]), (0, 3, grave(1.6, [38, 41, 35, 43, 39][k], 3, 3.4, .05)), (0, 0, abre(src([840628, 721072, 574412, 721072, 512243][k], [.62, .8, .3, 4.6, 0][k], 2.6, [.9, 1, .8, .85, .7][k], fo=1.6), 15)),
            (.03, -2, fio(k, .55), [.7, -.7, .4, -.4, .7][k]), (.08, -1, src(['racha', 845932, 'casa2', 222521, 'predio2'][k], .05, 2.6, .8, fo=1.4), [-.4, .4, .2, -.2, 0][k]), *pedras(1.4, 7, -10, .15), cauda=1.8)
    return sala(reforca(m, 4), 2.5, .24)


for _k in range(5):
    som(f'aberta_gigante_{_k + 1}', -10.5)(lambda k=_k: gigante(k))


def ceu(k):
    # o ceu racha la em cima: gelo e vidro bem graves, longe
    m = mix(1.8, (0, 1, abre(src([779044, 377484, 342546][k], [2, .5, 1][k], 3, .5, fo=1.8), 21)), (0, 0, abre(src([221528, 244238, 336425][k], 0, 1.5, [.4, .38, .45][k], fo=1.2, hi=5000), 13)), (0, 0, src(840628, [.62, 3, 5][k], 4, .6, fo=2.4)), (0, 1, boom(1.2, 100, 40, 9, 3.4, 3)), cauda=2)
    return sala(m, 3, .4, 3200)


for _k in range(3):
    som(f'aberta_ceu_{_k + 1}', -15.5)(lambda k=_k: ceu(k))


@som('aberta_laminas', -15.5, laco=(12, 1.5))
def _():
    # laco de 12 s: a chuva de cortes que nao para, em volta de quem ouve. Nenhum corte igual ao vizinho
    d = 13.6
    c, t, k = [], 0.0, 0
    while t < d - .3:
        l, sp = R(-1, 1), R(.8, 1.45)
        c.append((t, -3 - 9 * R() ** .7, src(*[(512785, .1, .5), (370204, 0, .5), (512785, .72, .6), (574821, .05, .5), (512785, 1.48, .6), (474575, 0, .5), ('corta', 0, .5), (512785, 2.36, .6), ('katana', .13, .6), ('espada5', .06, .6)][k % 10], sp, fo=.2), l))
        if k % 4 == 1:
            c.append((t, -9 - 4 * R(), fio(int(R(0, 5)), R(.8, 1.1)), -l))
        if k % 3 == 0:
            c.append((t + .03, -9 - 5 * R(), src(PEDRA[int(R() * 7)], .02, .5, R(.8, 1.2), fo=.2), l))
        t += R(.05, .2)
        k += 1 + int(R(0, 3))
    m = mix(d, *c, cauda=0)
    return sala(m, 1.3, .16)


@som('aberta_fundo', -20.5, base=.45, laco=(20, 3))
def _():
    # laco de 20 s: o vermelho. O Santuario respirando, vento com areia, cochichos e o coracao dele bem lento
    d = 23.2
    um = [(0, 1), (d, 1)]
    onda = [(x, .55 + .45 * np.sin(2 * np.pi * x / 10) ** 2) for x in np.arange(0, d + .5, .5)]
    m = mix(d, (0, 0, ronco(d, 41.2, um, .4)), (0, -2, abre(leva(104320, 10, d, .8, um), 27)), (0, -5, abre(leva(361487, 1, d, .75, onda), 19)), (0, -6, abre(leva(217529, 4, d, .4, onda, hi=900), 31)), (0, -9, coro(d, (49, 73.4, 98, 103.8), onda)), cauda=0)
    m += mix(d, *[(t, 1 if i % 2 else -1, coracao(.55, .9)) for i, t in enumerate([1.8, 2.5, 6.8, 7.5, 11.8, 12.5, 16.8, 17.5, 21.8, 22.5])], *[(t, -14, abre(src(763799, a, 5, .7, fi=1, fo=2), 23)) for t, a in ((3, 1), (12, 7))], *[(t, -8, abre(src(276577, 0, 4, .5, fi=.6, fo=2), 15)) for t in (4.2, 14.2)], cauda=0)
    return sala(m, 2.4, .2)


@som('aberta_fim', -14)
def _():
    # 54.6 s: os cortes param. O Santuario afunda e so sobra vento em cima do po
    d = 5.4
    e = [(0, 0), (.8, 1), (3, .8), (d + 1.6, 0)]
    m = mix(d, (0, 1, src(397352, 0, 9, .5, fo=5)), (0, 1, boom(1.6, 90, 33, 7, 2.4, 3)), (0, 0, coracao(.5, 1)), (.5, 0, abre(leva(844329, 5, 2.4, .42, [(0, 0), (.6, 1), (1.8, .8), (2.4, 0)], hi=1500), 17)), (.6, 0, ronco(2.4, [(0, 40), (2.4, 28)], [(0, 0), (.6, 1), (2.4, 0)], 6)), (.4, -8, abre(leva(740051, 12, d + 1.6, .6, e, hi=5000), 27)), (.6, 2, abre(leva(104320, 16, d + 1.4, .9, e), 23)), cauda=2.2)
    return sala(m, 3, .3)


# ==================================================================================================== em quem esta dentro (mono, no lugar da pessoa)

def pega(k):
    # um corte pequeno em quem ficou la dentro: um a cada .35 s, por isso curto e baixo
    m = mix(.45, (0, 1, src([574821, 512785, 'corta', 474575][k], [.05, .72, 0, 0][k], .4, [1.2, 1.35, 1.1, 1.25][k], fo=.2)), (.01, -1, src([504615, 522168, 607909, 530919][k], [.12, .02, .85, .64][k], .45, [1.1, 1.2, 1, 1.15][k], fo=.25)), (0, -3, boom(.2, 170, 70, 24, 16)), cauda=.25)
    return sala(m, .6, .1)


for _k in range(4):
    som(f'aberta_pega_{_k + 1}', -19, mono=True)(lambda k=_k: pega(k))


def salva(nome):
    f, alvo, kw = SONS[nome]
    g.rng = np.random.default_rng(sum(map(ord, nome)))
    x = clareia(f(), kw.get('base', .55))
    if 'laco' in kw:
        d, k = kw['laco']
        x = laco(np.stack([eq(c, 27) for c in x]), d, k)
        x = np.tanh(x * db(alvo + 3 - nivel(x)) * 1.0)
        x *= db(alvo + 3 - nivel(x))
        pk = np.abs(x).max()
        x *= min(1, db(-1.6) / pk)
    else:
        x = master(x, alvo)
    if kw.get('mono'):
        x = x.mean(0, keepdims=True)
    os.makedirs(PASTA, exist_ok=True)
    arq = os.path.join(PASTA, nome + '.ogg')
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(SR), '-ac', str(len(x)), '-i', '-', '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact',
                    '-c:a', 'libvorbis', '-q:a', '4', arq], input=x.T.astype(np.float32).tobytes(), check=True)
    m = x.mean(0)
    X, fr = np.abs(np.fft.rfft(m)) ** 2, np.fft.rfftfreq(len(m), 1 / SR)
    b = [100 * X[(fr >= a) & (fr < c)].sum() / X.sum() for a, c in ((0, 90), (90, 420), (420, 2500), (2500, 20000))]
    y = np.stack([x[0], x[-1]])
    lado = 100 * np.sum((y[0] - y[1]) ** 2) / (np.sum((y[0] + y[1]) ** 2) + 1e-9)
    env = [20 * np.log10(np.sqrt(np.mean(x[:, i:i + SR // 4] ** 2)) + 1e-6) for i in range(0, x.shape[1], SR // 4)]
    return f'{nome:18} {x.shape[1] / SR:5.2f}s {nivel(y) - 3:6.1f} LUFS (alvo {alvo}) pico {20 * np.log10(np.abs(x).max()):5.1f} | <90 {b[0]:2.0f}% 90-420 {b[1]:2.0f}% medio {b[2]:2.0f}% agudo {b[3]:2.0f}% | lados {lado:2.0f}% | {os.path.getsize(arq) // 1024} KB\n     ' + ' '.join('%d' % v for v in env)


if __name__ == '__main__':
    from multiprocessing import Pool
    with Pool() as p:
        for r in p.imap(salva, sys.argv[1:] or list(SONS)):
            print(r, flush=True)
