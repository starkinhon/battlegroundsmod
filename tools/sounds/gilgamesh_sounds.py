#!/usr/bin/env python3
# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
"""Sons do Gilgamesh (sounds/gilgamesh/*.ogg), montados em camadas: gravacoes CC0 do Freesound + sintese.

Uso: python3 tools/sounds/gilgamesh_sounds.py [nome ...]      (sem nome = todos)
Precisa de numpy, scipy, pyloudnorm e ffmpeg. As gravacoes (lista em gilgamesh_fontes.md) ficam em FONTES;
se faltar alguma, o script diz de onde baixar.
Os tempos sao os do codigo (ticks / 20): Portao, Enkidu, Chuva, Enuma, Vimana, Espelho, Lanca, Onda e Visao.
"""
import os
import subprocess
import sys

import numpy as np
import pyloudnorm
from scipy import signal

SR = 44100
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
OUT = os.path.join(ROOT, 'src/main/resources/assets/soulsbattlegrounds/sounds/gilgamesh')
FONTES = '/tmp/gg/src'
rng = np.random.default_rng(7)


# ---------- gravacoes ----------

_cache = {}


def src(i, a=0.0, d=None, sp=1.0, rev=False, lo=None, hi=None, fi=.003, fo=.03):
    """Trecho de uma gravacao: a = inicio, d = duracao (na fonte), sp = velocidade (menor = mais grave), pico em 1."""
    if i not in _cache:
        f = os.path.join(FONTES, f'{i}.ogg')
        if not os.path.exists(f):
            sys.exit(f'falta a gravacao {i}: baixe a previa -hq.ogg de https://freesound.org/s/{i}/ em {f}')
        raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', f, '-ac', '1', '-ar', str(SR), '-f', 'f32le', '-'], capture_output=True).stdout
        _cache[i] = np.frombuffer(raw, np.float32).astype(np.float64)
    x = _cache[i][int(a * SR):None if d is None else int((a + d) * SR)]
    if sp != 1:
        x = np.interp(np.arange(0, len(x) - 1, sp), np.arange(len(x)), x)
    if rev:
        x = x[::-1]
    x = eq(x, lo, hi)
    return fade(x / (np.abs(x).max() + 1e-9), fi, fo)


def eq(x, lo=None, hi=None):
    if lo:
        x = signal.sosfilt(signal.butter(3, lo, 'hp', fs=SR, output='sos'), x)
    if hi:
        x = signal.sosfilt(signal.butter(3, hi, 'lp', fs=SR, output='sos'), x)
    return x


def fade(x, fi=.003, fo=.03):
    x = np.array(x, dtype=np.float64)
    a, b = min(len(x), int(fi * SR)), min(len(x), int(fo * SR))
    if a:
        x[:a] *= np.linspace(0, 1, a) ** 1.5
    if b:
        x[-b:] *= np.linspace(1, 0, b) ** 1.5
    return x


# ---------- sintese ----------

def T(d):
    return np.arange(int(d * SR)) / SR


def curve(d, pts):
    """Curva por pontos (t, valor)."""
    return np.interp(T(d), [p[0] for p in pts], [p[1] for p in pts])


def boom(d=1.6, f0=120, f1=34, k=9, decay=2.6, drive=2.2):
    """Grave de impacto: um seno que despenca, saturado para aparecer em caixinha pequena."""
    t = T(d)
    f = f1 + (f0 - f1) * np.exp(-k * t)
    return fade(np.tanh(drive * np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-decay * t)) / np.tanh(drive), .002, .08)


def sopro(d, freq, larg=.5, env=None):
    """Ruido por uma banda que anda: freq = [(t, Hz)], larg em oitavas, env = [(t, ganho)]. Vento, whoosh, carga."""
    n = int(d * SR)
    hop, w = 256, 1024
    f, t, z = signal.stft(rng.standard_normal(n + 2 * w), SR, nperseg=w, noverlap=w - hop)
    c = np.interp(t, [p[0] for p in freq], np.log2([p[1] for p in freq]))
    z *= np.exp(-((np.log2(np.maximum(f, 20))[:, None] - c[None, :]) ** 2) / (2 * larg ** 2))
    x = signal.istft(z, SR, nperseg=w, noverlap=w - hop)[1][:n]
    x /= np.sqrt(np.mean(x ** 2)) * 3.2
    if env:
        x = x * curve(d, env)[:len(x)]
    return fade(np.tanh(x), .004, .03)


def sino(d, f, decay=3.0, par=((1, 1), (2.76, .6), (5.4, .35), (8.93, .2), (13.3, .1)), bat=.0015):
    """Metal que canta: parciais de barra/lamina, cada uma dobrada e um pouco fora para bater."""
    t = T(d)
    x = sum(g * np.exp(-decay * (1 + .35 * i) * t) * (np.sin(2 * np.pi * f * r * t) + .7 * np.sin(2 * np.pi * f * r * (1 + bat * (i + 1)) * t + i))
            for i, (r, g) in enumerate(par) if f * r < 18000)
    return fade(x / np.abs(x).max(), .001, .05)


NOTAS = [587.3, 740, 880, 1174.7, 1480, 1760, 2349.3, 2960, 3520]


def ouro(d, n=26, sobe=True, dens=None, f=1.0):
    """O brilho do Tesouro: grãos de sino numa escala de re maior, subindo (ou caindo) pelo som."""
    x = np.zeros(int((d + 1.2) * SR))
    for k in range(n):
        u = (k + rng.random()) / n
        at = (u if dens is None else u ** dens) * d
        o = (u if sobe else 1 - u) * (len(NOTAS) - 3) + rng.random() * 3
        g = sino(.9, NOTAS[min(len(NOTAS) - 1, int(o))] * f * (1 + rng.normal() * .003), 5 + 4 * rng.random(), ((1, 1), (2.76, .3), (5.4, .12)))
        i = int(at * SR)
        x[i:i + len(g)] += g[:len(x) - i] * (.4 + .6 * rng.random())
    x = x[:int(d * SR + .8 * SR)]
    return fade(x / np.abs(x).max(), .002, .4)


def coro(d, notas=(146.8, 220, 293.7, 370), env=None, vogal=((650, 90), (1080, 120), (2650, 200))):
    """Coro grave sem palavra (vogal 'a'), sintetizado: a realeza dele."""
    t, x = T(d), 0
    for n in notas:
        for v in range(3):
            f = n * (1 + rng.normal() * .004) * (1 + .004 * np.sin(2 * np.pi * (4.6 + rng.random()) * t + rng.random() * 6))
            ph = 2 * np.pi * np.cumsum(f) / SR + rng.random() * 6
            for h in range(1, int(5000 / n)):
                a = sum(np.exp(-((n * h - c) / (w * 1.6)) ** 2) for c, w in vogal) + .25 / h
                if a > .02:
                    x = x + a / h ** .4 * np.sin(h * ph)
    x = x / np.abs(x).max()
    return fade(x * curve(d, env)[:len(x)] if env else x, .05, .1)


def ronco(d, f=42, env=None, mod=7.0):
    """Rugido grave continuo com batida (Ea girando, motor, espaco rasgando)."""
    t = T(d)
    ff = f if np.isscalar(f) else curve(d, f)
    mm = mod if np.isscalar(mod) else curve(d, mod)
    ph = 2 * np.pi * np.cumsum(np.ones(len(t)) * ff) / SR
    am = .62 + .38 * np.sin(2 * np.pi * np.cumsum(np.ones(len(t)) * mm) / SR)
    x = np.tanh(1.8 * (np.sin(ph) + .6 * np.sin(2.01 * ph) + .45 * np.sin(3.02 * ph) + .3 * np.sin(5.03 * ph))) * am
    return fade(x * curve(d, env)[:len(x)] if env else x, .02, .06)


# ---------- mistura ----------

def db(g):
    return 10 ** (g / 20)


def mix(d, *cam):
    """cam = (t, ganho em dB, som)."""
    out = np.zeros(int(d * SR))
    for t, g, x in cam:
        i = int(t * SR)
        x = x[:max(0, len(out) - i)]
        out[i:i + len(x)] += x * db(g)
    return out


def sala(x, seg=1.4, molhado=.22, escuro=4500, pre=.012):
    """Reverb curto de sala grande (o comeco do som continua seco)."""
    n = int(seg * SR)
    ir = np.random.default_rng(3).standard_normal(n) * np.exp(-6.9 * np.arange(n) / n)
    ir = eq(ir, 140, escuro)
    ir /= np.sqrt(np.sum(ir ** 2))
    w = signal.fftconvolve(x, ir)[:len(x)]
    p = int(pre * SR)
    w = np.concatenate([np.zeros(p), w[:-p]])
    return x + w * molhado


def nivel(x):
    """Sonoridade do trecho mais alto (400 ms, LUFS)."""
    m = pyloudnorm.Meter(SR, block_size=.4)
    y = np.concatenate([x, np.zeros(max(0, int(.45 * SR) - len(x)))])
    b, a = int(.4 * SR), int(.1 * SR)
    for f in m._filters.values():
        y = f.apply_filter(y)
    return max(-.691 + 10 * np.log10(np.mean(y[i:i + b] ** 2) + 1e-12) for i in range(0, max(1, len(y) - b), a))


def limita(x, teto=db(-1.6)):
    """Limitador com antecipacao de 3 ms."""
    n = int(.003 * SR)
    pk = signal.resample_poly(np.abs(x), 1, 1)
    from scipy.ndimage import maximum_filter1d, uniform_filter1d
    g = np.minimum(1, teto / (maximum_filter1d(pk, 2 * n + 1) + 1e-12))
    s = np.copy(g)
    k = np.exp(-1 / (.06 * SR))
    e = 1.0
    for i in range(len(g)):
        e = g[i] if g[i] < e else 1 - (1 - e) * k if g[i] >= 1 else min(g[i], 1 - (1 - e) * k)
        s[i] = e
    return x * uniform_filter1d(s, n)


def master(x, alvo, corta=True, fo=.12):
    """Leva o trecho mais alto ao alvo (LUFS, 400 ms) sem passar de -1.6 dB de pico."""
    x = eq(x, 28)
    if corta:
        lim = np.abs(x).max() * db(-52)
        fim = len(x) - np.argmax(np.abs(x[::-1]) > lim)
        x = x[:min(len(x), fim + int(.05 * SR))]
    x = fade(x, .001, min(fo, len(x) / SR / 3))
    if alvo > -11.5:
        # os golpes grandes: segura os picos antes do limitador, que sozinho comeria o ataque
        x = np.tanh(x * db(alvo + 3 - nivel(x)))
    for _ in range(4):
        x = limita(x * db(alvo - nivel(x)))
    return x


SONS = {}


def som(nome, alvo, **kw):
    def deco(f):
        SONS[nome] = (f, alvo, kw)
        return f
    return deco


# ---------- de todas as tecnicas ----------

def portal(k, d=1.3):
    # o ouro ondula: ar puxado para dentro, uma nota grave cheia e o brilho do Tesouro
    f = [1, 1.122, .891][k]
    return sala(mix(d, (0, -7, sopro(.55, [(0, 260), (.3, 1500), (.55, 500)], .55, [(0, 0), (.16, 1), (.55, 0)])),
                    (0, -8, src(735062, .1, .75, .8 * f, lo=90, hi=6000, fo=.2)),
                    (.05, -7, sino(1.2, 293.7 * f, 3.2, ((1, 1), (2, .5), (3, .3), (4.02, .14)), .004)),
                    (.04, -12, ouro(.45, 12, f=f)),
                    (.02, -7, boom(.7, 100, 48, 10, 6))), 1.5, .3)


for _k in range(3):
    som(f'portal_{_k + 1}', -16)(lambda k=_k: portal(k))


@som('portal_fecha', -17)
def _():
    return sala(mix(1.6, (0, -9, ouro(.7, 22, False)), (0, -8, sopro(.9, [(0, 1800), (.9, 260)], .6, [(0, .2), (.35, 1), (.9, 0)])),
                    (.55, -10, boom(.5, 90, 46, 10, 7))), 1.4, .3)


def tiro(k):
    # a arma sai do portal: estalo, lamina que canta e o ar rasgado indo embora
    sp = [1, 1.13, .9, 1.05][k]
    canto = [lambda: src(524215, .02, .7, sp, lo=900), lambda: src(107589, .1, .5, .92 * sp, lo=900), lambda: src(320521, .05, .8, 1.06 * sp, lo=900),
             lambda: src(434896, .0, .6, .9 * sp, lo=900)][k]()
    return sala(mix(.95, (0, -5, boom(.22, 260, 70, 26, 16)), (0, -6, canto),
                    (0, -3, sopro(.5, [(0, 3800 * sp), (.12, 2100), (.5, 420)], .5, [(0, .5), (.05, 1), (.18, .45), (.5, 0)])),
                    (.0, -8, src(507466, .24, .3, sp)), (0, -9, src(60024, .05, .45, 1.1 * sp))), .9, .2)


for _k in range(4):
    som(f'tiro_{_k + 1}', -14)(lambda k=_k: tiro(k))


def crava(k):
    # a ponta entra no chao: pancada, pedra que solta e a lamina vibrando
    f = [310, 262, 349, 287][k]
    pedra = [lambda: src(711657, 0, 1), lambda: src(703247, .02, 1.1, 1.1), lambda: src(711657, 0, 1, .86), lambda: src(703248, .03, 1.1)][k]()
    return sala(mix(1.25, (0, -2, boom(.5, 170, 48, 18, 7)), (0, -4, pedra), (0, -5, src(244983, 0, .5, [1.2, 1.05, 1.32, .95][k], lo=160)),
                    (.008, -9, sino(1.1, f, 3.6, bat=.004)), (0, -10, src(474575, .0, .5, 1.1, lo=1200))), 1.0, .18)


for _k in range(4):
    som(f'crava_{_k + 1}', -13.5)(lambda k=_k: crava(k))


def acerta(k):
    corte = [lambda: src(574821, .02, .6), lambda: src(504615, .1, .5, .95), lambda: src(395373, .18, .6, .9)][k]()
    return sala(mix(.8, (0, -3, src(504626, .4, .4, [1.1, 1, 1.2][k])), (0, -3, corte), (0, -4, boom(.3, 190, 60, 20, 11)),
                    (.004, -11, sino(.6, [880, 784, 988][k], 7))), .7, .14)


for _k in range(3):
    som(f'acerta_{_k + 1}', -13)(lambda k=_k: acerta(k))


# ---------- Z, Portao da Babilonia ----------

@som('z_toque', -16)
def _():
    # tres portais em .05, .12 e .19 s; as armas saem em .55, .68 e .81 (tiro)
    return sala(mix(1.35, (0, -4, portal(0)), (.07, -7, portal(1)), (.14, -8, portal(2)),
                    (.15, -8, sopro(.4, [(0, 500), (.4, 2600)], .4, [(0, 0), (.36, 1), (.4, 0)]))), 1.2, .15)


@som('z_muralha', -16)
def _():
    # 38 portais de .25 a 1.6 s, do meio para fora; tudo aponta e em 2.9 s dispara (z_rajada)
    c = [(0, -5, portal(0)), (0, -9, coro(3.0, env=[(0, 0), (1.2, .5), (2.8, 1), (3, 0)])),
         (0, -9, ronco(2.95, [(0, 40), (2.9, 62)], [(0, 0), (1, .5), (2.85, 1), (2.95, 0)], [(0, 5), (2.9, 15)])),
         (.9, -8, sopro(2.02, [(0, 240), (2, 3400)], .6, [(0, 0), (1.2, .3), (1.96, 1), (2.02, 0)])),
         (.9, -9, src(545798, 1.75, 1.99, lo=120, fo=.02)), (.2, -9, ouro(2.2, 60))]
    for i in range(19):
        c.append((.25 + i * .072, -11 - rng.random() * 4, portal(i % 3)[:int(.8 * SR)] * np.linspace(1, 0, int(.8 * SR))))
        if i % 2:
            c.append((.8 + i * .072, -17, src(417033, 1.1, .5, 1 + .3 * rng.random(), lo=1500)))
    return sala(mix(2.98, *c), 1.4, .16)


@som('z_rajada', -15.5)
def _():
    # 2.9 a 6.5 s: a salva. O estouro abre, e embaixo dos tiros soltos fica a tempestade de laminas
    c = [(0, 0, boom(1.2, 150, 36, 9, 3)), (0, -3, src(649445, 2.4, 1.8)), (0, -5, src(220062, .05, 2.2, 1.1)),
         (0, -11, ronco(3.9, 44, [(0, 1), (2.9, .8), (3.9, 0)], 13)),
         (0, -9, sopro(3.9, [(0, 1500), (1.5, 900), (3.9, 700)], .8, [(0, .9), (3, .65), (3.9, 0)]))]
    t = .05
    while t < 3.5:
        k = int(rng.integers(4))
        c.append((t, -10 - rng.random() * 6, tiro(k)))
        t += .075 + rng.random() * .07
    return sala(mix(4.3, *c), 1.5, .16)


# ---------- X, Enkidu ----------

def elos(d, passo, g0, g1, sp=1.0):
    """Corrente correndo elo por elo, acelerando."""
    c, t = [], 0
    while t < d - .05:
        u = t / d
        a = [.06, .3, .95][int(rng.integers(3))]
        c.append((t, g0 + (g1 - g0) * u - rng.random() * 3, src(871034, .02 + rng.random() * .2, .22, sp * (.7 + .5 * rng.random()), lo=250, fo=.1)))
        if rng.random() < .5:
            c.append((t, g0 + (g1 - g0) * u - 5, src(167916, a, .2, sp * (.8 + .3 * rng.random()), fo=.1)))
        t += passo[0] + (passo[1] - passo[0]) * u
    return mix(d + .3, *c)


@som('x_correntes', -13)
def _():
    # 0 a 1 s: sete portais, as correntes saem frouxas e vao enrolando ate esticar (x_estica)
    return sala(mix(1.08, (0, -5, portal(0)), (.1, -9, portal(2)), (.15, -3, elos(.85, (.075, .028), -8, 0)),
                    (.2, -7, src(235960, .6, .9, .92, fo=.05)), (.3, -9, sopro(.72, [(0, 400), (.7, 2400)], .5, [(0, 0), (.68, 1), (.72, 0)]))), .8, .12)


@som('x_estica', -11)
def _():
    # em 1 s estica: o tranco de aco; o corpo fica preso ate 2.6 s com os elos rangendo, e ai puxam
    range_ = src(398405, .6, 1.6, .62, lo=80, hi=3000, fo=.3)
    return sala(mix(1.95, (0, 0, boom(.6, 180, 50, 16, 6)), (0, -2, src(530486, .04, 1.2, .8)), (0, -3, src(439540, .1, .4, .62, lo=300)),
                    (0, -4, src(167912, .4, .9, .8, lo=300)), (.005, -8, sino(1.4, 208, 2.4, bat=.006)),
                    (.15, -11, range_[:int(1.6 * SR)]), (.35, -13, src(405417, .1, .9, .7)),
                    (1.55, -7, sopro(.32, [(0, 700), (.32, 2600)], .5, [(0, 0), (.3, 1), (.32, 0)])), (1.55, -6, elos(.3, (.05, .02), -3, 0))), 1.2, .18)


@som('x_chao', -10)
def _():
    return sala(mix(2.6, (0, 1, boom(1.3, 140, 34, 11, 3)), (0, -2, src(430977, 0, 2.3, 1.05)), (0, -4, src(703247, .02, 2, .88)), (0, -5, src(530486, .04, 1.2, .66)),
                    (.02, -7, src(167914, 0, 1.3, .8, lo=250)), (.25, -13, src(105287, 0, 1.2, .8))), 1.6, .2)


@som('x_volta', -16)
def _():
    # as correntes voltam para os portais
    return sala(mix(1.3, (0, -3, elos(.75, (.03, .07), 0, -9, 1.1)), (0, -9, src(167918, .5, .9, 1)), (.45, -8, portal(1)[:int(.8 * SR)])), 1, .16)


# ---------- C, Chuva do Rei ----------

@som('c_ceu', -13)
def _():
    # 0 a 3.3 s: 90 portais no ceu (.5 a 1.6), o portal gigante em 2.3; para no silencio de quando ele baixa a mao
    c = [(0, -6, portal(2)), (0, -7, coro(3.32, (110, 146.8, 220, 293.7, 440), [(0, 0), (.8, .35), (2.4, .8), (3.25, 1), (3.32, 0)])),
         (0, -9, src(372008, 2.6, 4.2, 1.3, hi=5000, fo=.4)), (.2, -9, ouro(2.6, 90, True, .8)),
         (2.3, -3, boom(1, 80, 34, 5, 2.4)), (2.3, -6, src(558827, .45, 1.0, 1, fo=.1)),
         (0, -10, ronco(3.3, [(0, 34), (3.3, 48)], [(0, 0), (1, .6), (3.2, 1), (3.3, 0)], 4)),
         (1.4, -9, sopro(1.92, [(0, 300), (1.9, 2600)], .7, [(0, 0), (1.8, 1), (1.92, 0)]))]
    for i in range(22):
        c.append((.5 + 1.15 * (i + rng.random()) / 22, -14 - rng.random() * 5, portal(i % 3)[:int(.9 * SR)] * np.linspace(1, 0, int(.9 * SR))))
    return sala(mix(3.36, *c), 1.8, .2)


@som('c_chuva', -12.5)
def _():
    # de 3.3 (ele baixa a mao) a 5.55 s: caem da borda para o meio, cada vez mais; a espada do rei vem por cima
    c = [(0, 0, boom(1.1, 130, 36, 9, 3)), (0, -4, src(648534, 1.6, 1.3)), (0, -9, sopro(2.9, [(0, 2600), (2.3, 800), (2.9, 500)], .7, [(0, .5), (1.8, 1), (2.9, 0)]))]
    t = .02
    while t < 2.35:
        c.append((t, -12 + 4 * t / 2.3 - rng.random() * 5, tiro(int(rng.integers(4)))))
        c.append((t + .28, -13 + 5 * t / 2.3 - rng.random() * 5, crava(int(rng.integers(4)))))
        t += .11 - .035 * t / 2.3 + rng.random() * .04
    return sala(mix(3.5, *c), 1.6, .18)


@som('c_espada', -12, corta=False, fo=.02)
def _():
    # a espada do tamanho de uma torre despenca (.33 s ate o chao)
    return sala(mix(.5, (0, -2, sopro(.46, [(0, 900), (.34, 260), (.46, 160)], .7, [(0, .3), (.3, 1), (.46, 0)])), (0, -5, src(524215, .05, .5, .45)),
                    (0, -5, src(506313, .1, .5, .5, hi=2500)), (0, -4, ronco(.46, [(0, 90), (.46, 40)], [(0, .4), (.34, 1), (.46, 0)], 20))), .6, .15)


@som('c_queda', -8.8)
def _():
    return sala(mix(5, (0, 2, boom(2.6, 130, 28, 7, 1.5, 3)), (0, -1, src(408141, 0, 4)), (0, -2, src(232398, 0, 2.6, .75)), (0, -5, src(721600, 1.2, 4, .9)),
                    (0, -3, src(530486, .04, 1.4, .42)), (.01, -6, sino(4, 98, 1.0, bat=.003)), (.012, -9, sino(3, 246.9, 1.5, bat=.004)),
                    (.35, -10, src(703247, .1, 3, .7)), (.05, -9, src(220062, .1, 4, .7))), 2.6, .26)


# ---------- V, Enuma Elish ----------

@som('v_chamada', -13)
def _():
    # 0 a 3 s: o portal, Ea sai pelo cabo em 1.25 e os tres cilindros comecam a girar; para num fio em 2.95
    c = [(0, -5, portal(2)), (0, -10, coro(3, (73.4, 110, 146.8, 174.6), [(0, 0), (1.5, .4), (2.9, 1), (3, 0)])),
         (1.2, -4, src(592023, 2.7, 1.2, .55, lo=200)), (1.25, -4, boom(.8, 90, 38, 8, 4)), (1.25, -6, src(543625, .1, 1.1, .5, lo=60, hi=2500)),
         (1.3, -4, ronco(1.68, [(0, 30), (1.6, 58)], [(0, 0), (.3, .5), (1.6, 1), (1.68, 0)], [(0, 3), (1.6, 13)])),
         (1.6, -6, src(859482, 1.0, 1.36, 1, fo=.02)), (1.4, -9, sopro(1.58, [(0, 200), (1.5, 1500)], .6, [(0, 0), (1.5, 1), (1.58, 0)]))]
    t = 1.4
    while t < 2.9:
        c.append((t, -17 + 5 * (t - 1.4) / 1.5, src(94715 if rng.random() < .3 else 530486, .06, .12, .5 + .3 * rng.random(), fo=.08)))
        t += .24 - .12 * (t - 1.4) / 1.5
    return sala(mix(3.03, *c), 1.6, .2)


@som('v_redemoinho', -10.5)
def _():
    # de 3 a 6.4 s: o braco sobe num estouro e o vendaval vermelho nasce; em 6.1 volta para a lamina e o som some junto
    e = [(0, .9), (.4, .7), (2.4, .95), (3.1, 1), (3.36, .0)]
    gira = 1 + .35 * np.sin(2 * np.pi * np.cumsum(np.interp(T(3.4), [0, 3.1, 3.4], [2.2, 6, 11])) / SR)
    vento = sopro(3.4, [(0, 420), (1.6, 700), (3.1, 1100), (3.38, 4200)], .75, e) * gira
    return sala(mix(3.46, (0, 1, boom(1.4, 150, 32, 8, 2.4, 3)), (0, -2, src(770200, 2.5, 2.4)), (0, -4, src(536903, 3.25, 2.2)), (0, -2, vento),
                    (.1, -7, src(361487, 11, 3.25, 1.05, lo=70, fo=.15)), (0, -4, ronco(3.4, [(0, 38), (3.1, 66), (3.4, 160)], e, [(0, 6), (3.1, 21)])),
                    (2.9, -4, src(9523, 2.55, .5, 1, fo=.02)), (3.05, -5, sopro(.34, [(0, 600), (.34, 5200)], .4, [(0, 0), (.32, 1), (.34, 0)]))), 1.2, .14)


@som('v_corte', -8.2)
def _():
    # 6.4 s: ele corta. Um estalo seco, o grave que derruba tudo e o feixe correndo 104 blocos ate 7.25
    return sala(mix(4.2, (0, -1, src(474575, 0, .5, .6)), (0, 2, boom(2.4, 190, 28, 8, 1.6, 3.4)), (0, 0, src(814049, .0, 3.6, .8)), (0, -2, src(408141, 0, 3)),
                    (0, -2, sopro(2.6, [(0, 3600), (.5, 900), (2.6, 200)], .9, [(0, 1), (.9, .8), (2.6, 0)])), (0, -3, ronco(2.4, [(0, 84), (2.4, 30)], [(0, 1), (.9, .9), (2.4, 0)], 26)),
                    (0, -6, src(440145, .5, 1.6, .5)), (.12, -6, src(721600, 1.4, 3, .8))), 2.2, .22)


@som('v_chegada', -8.2)
def _():
    # 7.25 s: a ponta do corte abre a cratera de 40, com o eco indo embora
    return sala(mix(6.5, (0, 3, boom(3.2, 110, 25, 5, 1.1, 3.4)), (0, 0, src(482993, 0, 3.4, .72)), (.02, -1, src(232398, 0, 3, .6)), (.05, -4, src(220062, .05, 6, .75)),
                    (.3, -6, src(721600, 1.0, 5, .75)), (.5, -8, src(703247, .1, 4, .6)), (.6, -5, src(149966, 0, 4, .7)), (0, -8, src(38247, 6.2, 5, .8))), 3, .3)


@som('v_fenda', -10)
def _():
    # 9 a 12.95 s: o espaco racha como vidro, a fenda puxa tudo e o som e sugado para dentro dela no fim
    c = [(0, -1, src(336425, 0, 2.4, .55)), (0, -3, src(244238, .3, 1.2, .4)), (0, 1, boom(2, 120, 27, 6, 1.7, 3)), (0, -5, src(657653, .1, 2.9, .9, fo=.4)),
         (.02, -7, src(545798, 1.0, 2.76, .72, rev=True)),
         (.1, -4, ronco(3.85, [(0, 33), (3.2, 44), (3.85, 120)], [(0, .9), (2, .7), (3.6, 1), (3.85, 0)], [(0, 4), (3.8, 17)])),
         (.4, -5, sopro(3.55, [(0, 260), (2.4, 800), (3.55, 5200)], .7, [(0, 0), (.6, .5), (3.4, 1), (3.55, 0)])),
         (.3, -9, src(215571, 2.6, 5, 1.4, fo=.4)), (2.3, -6, src(9523, 1.5, 1.6, 1, fo=.02))]
    for i in range(16):
        c.append((.5 + 3.1 * rng.random(), -16 - 5 * rng.random(), src(221528, .32, .4, .5 + .5 * rng.random(), rev=rng.random() < .5)))
    return sala(mix(4.0, *c), 1.6, .18)


@som('v_fecha', -8.8)
def _():
    # 12.95 s: a fenda fecha num trovao
    return sala(mix(6.5, (0, 2, boom(3, 140, 26, 7, 1.2, 3.2)), (0, 0, src(536903, 3.2, 5, .9)), (0, -2, src(770200, 2.7, 4, .85)), (0, -6, src(336425, 0, 1.6, .7)),
                    (.05, -5, src(361592, .1, 3, .8)), (.4, -7, src(38247, 6.2, 5.5, .75)), (.2, -11, src(18654, 0, 5, .5))), 3.2, .32)


# ---------- B, Vimana ----------

@som('b_chamada', -12)
def _():
    # 0 a 1.2 s: o portal grande atras dele, a nave sai em .6 e passa por cima
    return sala(mix(2.7, (0, -4, portal(2)), (0, -7, coro(1.8, (146.8, 220, 293.7, 370, 440), [(0, 0), (.5, .7), (1.1, 1), (1.8, 0)])), (.05, -8, ouro(.9, 34)),
                    (.55, -1, boom(1.2, 110, 40, 7, 3)), (.5, -3, src(558827, .45, 1.8, .9)), (.55, -4, src(361250, .05, 2, .85, lo=60, fo=.8)),
                    (.6, -7, sopro(1.3, [(0, 400), (.4, 1500), (1.3, 350)], .6, [(0, 0), (.4, 1), (1.3, 0)]))), 1.8, .24)


@som('b_motor', -19, corta=False)
def _():
    return None    # laco, ver motor()


def motor():
    """Laco de 4 s sem emenda: tudo gira num numero inteiro de voltas, e o vento emenda por cima do proprio fim."""
    d, n = 4.0, 4 * SR
    t = T(d)
    x = sum(g * np.sin(2 * np.pi * f * t + p) for f, g, p in ((55, .9, 0), (55.25, .8, 1), (110, .6, 2), (110.5, .5, .5), (165, .35, 1), (220, .22, 2), (330.25, .12, 0), (440, .1, 1),
                                                              (587.25, .05, 0), (880.5, .035, 2)))
    x = np.tanh(x * (.8 + .2 * np.sin(2 * np.pi * 6 * t)))
    w = sopro(d + 1, [(0, 620), (5, 620)], .8)
    k = np.linspace(0, 1, SR)
    v = w[:n].copy()
    v[:SR] = w[:SR] * np.sqrt(k) + w[n:n + SR] * np.sqrt(1 - k)
    x = x / np.abs(x).max() + v * .55 * (.85 + .15 * np.sin(2 * np.pi * .5 * t))
    return x * db(-19 - nivel(x))


def batida(k):
    sp = [1, .88, 1.1][k]
    return sala(mix(1.9, (0, 0, boom(.8, 150, 42, 12, 5)), (0, -2, src(530486, .04, 1.2, .8 * sp)), (0, -3, [src(711657, 0, 1.2, sp), src(703247, .02, 1.6, sp), src(332059, 0, 1.4, sp)][k]),
                    (0, -8, src(40158, 1.5, 1.2, sp, lo=150)), (.01, -11, sino(1.2, 175 * sp, 2.8, bat=.005))), 1.1, .18)


for _k in range(3):
    som(f'b_batida_{_k + 1}', -12.5)(lambda k=_k: batida(k))


def raspa(k):
    return mix(.42, (0, -3, src(398405, .75 + k * .25, .4, 1.1 + .1 * k, lo=250, fi=.05, fo=.15)), (0, -7, src(543625, .2 + k * .3, .42, .9, lo=200, fi=.05, fo=.15)),
               (0, -8, sopro(.4, [(0, 3000), (.4, 2200)], .6, [(0, 0), (.1, 1), (.4, 0)])))


for _k in range(3):
    som(f'b_raspa_{_k + 1}', -18)(lambda k=_k: raspa(k))


@som('b_desaba', -13)
def _():
    return sala(mix(4.2, (0, -1, src(721600, .1, 4.2, .95, fo=1)), (.1, -4, src(845932, .4, 4, 1, fo=1)), (.2, -4, boom(1.6, 80, 32, 5, 2)), (.7, -7, src(703247, 0, 3, .75))), 1.6, .16)


@som('b_atropela', -12)
def _():
    return sala(mix(1.1, (0, 0, src(504626, .38, .8, .85)), (0, -1, boom(.5, 170, 50, 15, 7)), (0, -5, src(244983, 0, .5, .8)), (0, -7, sopro(.6, [(0, 1600), (.6, 300)], .6, [(0, 1), (.6, 0)]))), .9, .16)


@som('b_arremessa', -11)
def _():
    # a nave vira projetil e acelera
    return sala(mix(2.2, (0, -1, boom(.7, 160, 45, 12, 5)), (0, -3, src(523978, .3, 1.5, .9)), (0, -4, src(883855, 2.65, 1.1, .8)), (0, -5, src(524215, .05, .9, .55)),
                    (.05, -5, ronco(1.8, [(0, 60), (1.6, 130)], [(0, .4), (.3, 1), (1.8, 0)], 18)), (.05, -5, sopro(1.9, [(0, 500), (1.2, 1900), (1.9, 900)], .6, [(0, .3), (.4, 1), (1.9, 0)]))), 1.2, .18)


@som('b_cai', -12.5)
def _():
    # sem vida: o motor engasga e ela cai girando
    gag = ronco(2.0, [(0, 120), (.5, 70), (2, 34)], [(0, 1), (1.2, .7), (2, 0)], [(0, 24), (2, 7)])
    return sala(mix(2.3, (0, -2, src(530486, .04, 1.2, .7)), (0, -4, src(244238, .3, 1, .8)), (0, 0, boom(.6, 140, 45, 12, 6)), (.05, -3, gag),
                    (.1, -7, sopro(2, [(0, 2200), (2, 300)], .5, [(0, .5), (.6, 1), (2, 0)])), (.1, -11, src(506313, .1, 2, .7, hi=3000))), 1.2, .18)


@som('b_explode', -9)
def _():
    return sala(mix(5, (0, 2, boom(2.2, 130, 30, 7, 1.7, 3)), (0, 0, src(482993, 0, 3.5, .85)), (0, -2, src(220062, .05, 5, .9)), (0, -4, src(530486, .04, 1.4, .55)),
                    (0, -6, src(336425, 0, 2, .75)), (.15, -7, src(40158, 1.5, 2.5, .8)), (.4, -7, src(703247, .1, 3.5, .75)), (.1, -13, ouro(1.4, 40, False))), 2.4, .26)


@som('pouso', -15)
def _():
    return sala(mix(.9, (0, 0, boom(.4, 140, 52, 16, 9)), (0, -3, src(711657, 0, .7, 1.1)), (0, -8, sopro(.5, [(0, 900), (.5, 250)], .7, [(0, 1), (.5, 0)]))), .7, .14)


# ---------- Shift ----------

@som('sz_espelho', -11)
def _():
    # o espelho sai do portal em .15 s
    return sala(mix(1.6, (0, -6, portal(1)), (.1, -5, sino(1.4, 1174.7, 3.2, ((1, 1), (2.32, .6), (4.25, .35), (6.63, .2)), .002)), (.12, -8, src(361704, .5, 1.3)),
                    (.1, -7, boom(.35, 200, 80, 18, 10)), (.1, -10, src(434896, 0, .5, .8))), 1.4, .3)


@som('sz_reflete', -10)
def _():
    # o golpe bate no vidro e volta mais rapido do que veio
    return sala(mix(1.8, (0, -1, boom(.6, 210, 56, 16, 6)), (0, -2, sino(1.6, 880, 2.6, ((1, 1), (2.32, .7), (4.25, .5), (6.63, .3)), .003)), (0, -4, src(439540, .1, .4, .85)),
                    (0, -7, src(221528, .32, .5, .9)), (.06, -3, sopro(.7, [(0, 900), (.2, 3600), (.7, 1400)], .5, [(0, 0), (.1, 1), (.7, 0)])), (.05, -6, src(362134, 0, .8, 1.2, fo=.4))), 1.3, .24)


@som('sz_volta', -9.8)
def _():
    return sala(mix(3, (0, 1, boom(1.4, 150, 35, 9, 2.6, 2.8)), (0, -2, src(232398, 0, 2, .95)), (0, -3, src(814049, .1, 2.4, 1.05)), (0, -7, src(336425, 0, 1.4, .85)),
                    (0, -9, sino(1.8, 587.3, 2.4, ((1, 1), (2.32, .7), (4.25, .4)), .004)), (.2, -9, src(703247, .1, 2.4, .9))), 1.7, .22)


@som('sx_portao', -13)
def _():
    # o chao embaixo do alvo abre: .6 s de aviso ate a lanca
    return sala(mix(.66, (0, -3, portal(2)[:int(.64 * SR)]), (0, -5, ronco(.62, [(0, 45), (.6, 85)], [(0, .2), (.56, 1), (.62, 0)], 16)),
                    (.05, -5, sopro(.56, [(0, 260), (.55, 2800)], .5, [(0, 0), (.53, 1), (.56, 0)])), (.25, -10, src(105287, 0, .4, .8))), .5, .1)


@som('sx_lanca', -10.5)
def _():
    return sala(mix(1.8, (0, 0, boom(.8, 180, 42, 13, 4.5)), (0, -2, src(711657, 0, 1.6, .85)), (0, -3, src(320521, .05, 1, .7, lo=500)), (0, -4, src(507466, .24, .4, .7)),
                    (0, -3, sopro(.8, [(0, 700), (.15, 2800), (.8, 900)], .5, [(0, .6), (.1, 1), (.8, 0)])), (.1, -8, src(703248, .05, 1.8, .9)), (.01, -11, sino(1.2, 233, 3, bat=.005))), 1.2, .18)


@som('sx_quatro', -10.5)
def _():
    # la em cima, as quatro entram juntas
    return sala(mix(1.3, (0, -1, acerta(0)), (.015, -2, acerta(1)), (.03, -3, acerta(2)), (.045, -3, acerta(0)), (0, -1, boom(.6, 200, 48, 14, 6)), (0, -5, src(439540, .1, .4, .75)),
                    (.01, -9, sino(1.1, 392, 3.5, bat=.004))), 1.2, .2)


@som('sx_queda', -10.5)
def _():
    return sala(mix(2, (0, 1, boom(1, 150, 38, 12, 3.6)), (0, -2, src(504626, .38, 1, .75)), (0, -3, src(711657, 0, 2, .75)), (0, -5, src(220062, .08, 1.6, 1.1)), (.05, -8, src(703247, .1, 1.8, .9))), 1.3, .18)


@som('sc_onda', -9.5)
def _():
    # do aperto: o portal sob os pes suga por .2 s e o ouro estoura
    return sala(mix(2.6, (0, -4, sopro(.21, [(0, 500), (.2, 3400)], .5, [(0, .2), (.19, 1), (.21, 0)])), (0, -7, portal(0)[:int(.2 * SR)]),
                    (.2, 1, boom(1.3, 170, 38, 10, 3, 3)), (.2, -2, src(512389, .05, 1.2, 1.1)), (.2, -3, src(369516, .1, 2, 1.25, lo=80)),
                    (.2, -2, sopro(1.1, [(0, 3800), (.3, 1300), (1.1, 260)], .8, [(0, 1), (.35, .7), (1.1, 0)])), (.21, -7, sino(2, 293.7, 1.9, ((1, 1), (2, .5), (3, .4), (4.1, .25), (5.4, .15)), .004)),
                    (.22, -10, ouro(1, 36))), 1.6, .22)


@som('sv_visao', -11)
def _():
    # o olho que tudo ve: um baque surdo, tudo recua e so fica o brilho
    return sala(mix(2.4, (0, -1, boom(.6, 90, 44, 9, 6)), (.24, -4, boom(.5, 80, 42, 9, 7)), (0, -6, src(9523, 2.3, .8, 1, fo=.15)), (.05, -5, sino(2, 440, 1.7, ((1, 1), (1.5, .7), (2, .5), (3, .3), (4.5, .15)), .003)),
                    (.05, -8, coro(1.8, (220, 330, 440), [(0, 0), (.2, 1), (1.8, 0)])), (.1, -10, ouro(.9, 24))), 2, .32)


def desvia(k):
    return sala(mix(.7, (0, -1, src(367182, .12, .4, [1.15, 1.35][k])), (0, -3, sopro(.4, [(0, 700), (.12, 2700), (.4, 900)], .5, [(0, .2), (.1, 1), (.4, 0)])),
                    (.03, -10, ouro(.2, 7, f=[1, 1.122][k]))), .8, .2)


for _k in range(2):
    som(f'sv_desvia_{_k + 1}', -12.5)(lambda k=_k: desvia(k))


def salva(nome):
    f, alvo, kw = SONS[nome]
    global rng
    rng = np.random.default_rng(sum(map(ord, nome)))    # o mesmo som toda vez, sozinho ou com os outros
    x = motor() if nome == 'b_motor' else master(f(), alvo, **kw)
    os.makedirs(OUT, exist_ok=True)
    arq = os.path.join(OUT, nome + '.ogg')
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(SR), '-ac', '1', '-i', '-', '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact',
                    '-c:a', 'libvorbis', '-q:a', '4', arq], input=x.astype(np.float32).tobytes(), check=True)
    return f'{nome:14} {len(x) / SR:5.2f}s  {nivel(x):6.1f} LUFS(400ms)  pico {20 * np.log10(np.abs(x).max()):5.1f}  {os.path.getsize(arq) // 1024} KB'


if __name__ == '__main__':
    from multiprocessing import Pool
    nomes = sys.argv[1:] or list(SONS)
    with Pool() as p:
        for r in p.imap(salva, nomes):
            print(r, flush=True)
