# Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
# Os sons do clash de poderes, feitos do zero aqui (nenhum arquivo de fora): os mesmos da prévia aprovada
# (forja/clash-v2/site/pagina.js), que juntam ruído filtrado e um grave que desce. Uso: python3 tools/sounds/clash_sounds.py
import json, math, os, subprocess, wave
from concurrent.futures import ProcessPoolExecutor
import numpy as np

SR = 44100
AQUI = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(AQUI, '../../src/main/resources/assets/soulsbattlegrounds')


def env(n, pontos):
    t = np.arange(n) / SR
    return np.interp(t, [0] + [p[0] for p in pontos], [1e-4] + [max(p[1], 1e-4) for p in pontos])


def filtra(x, f, tipo, q):
    # o biquad do navegador, com a frequência mudando a cada amostra
    y = np.empty(len(x))
    x1 = x2 = y1 = y2 = 0.0
    w = 2 * math.pi * np.broadcast_to(f, (len(x),)) / SR
    s, c = np.sin(w), np.cos(w)
    al = s / (2 * (q if tipo == 'bandpass' else 10 ** (q / 20)))
    if tipo == 'lowpass':
        b0, b1, b2 = (1 - c) / 2, 1 - c, (1 - c) / 2
    elif tipo == 'highpass':
        b0, b1, b2 = (1 + c) / 2, -(1 + c), (1 + c) / 2
    else:
        b0, b1, b2 = al, 0 * al, -al
    a0 = 1 + al
    b0, b1, b2, a1, a2 = [(v / a0).tolist() for v in (b0, b1, b2, -2 * c, 1 - al)]
    for i, v in enumerate(x.tolist()):
        o = b0[i] * v + b1[i] * x1 + b2[i] * x2 - a1[i] * y1 - a2[i] * y2
        x2, x1, y2, y1 = x1, v, y1, o
        y[i] = o
    return y


class Mesa:
    def __init__(self, semente):
        self.r, self.b = np.random.default_rng(semente), np.zeros(1)

    def poe(self, x, em):
        i = int(em * SR)
        if len(self.b) < i + len(x):
            self.b = np.concatenate([self.b, np.zeros(i + len(x) - len(self.b))])
        self.b[i:i + len(x)] += x

    def ruido(self, dur, f0, f1, vol, tipo='lowpass', q=.7, sobe=.01, em=0):
        n = int(dur * SR)
        self.poe(filtra(self.r.uniform(-1, 1, n), f0 * (f1 / f0) ** (np.arange(n) / n), tipo, q) * env(n, [(sobe, vol), (dur, 0)]), em)

    def grave(self, dur, f0, f1, vol, em=0):
        n = int(dur * SR)
        f = f0 * (f1 / f0) ** (np.arange(n) / n)
        self.poe(np.sin(2 * math.pi * np.cumsum(f) / SR) * env(n, [(.008, vol), (dur, 0)]), em)


def choque(m): m.grave(.9, 120, 28, .9); m.ruido(.35, 6000, 300, .7); m.ruido(.12, 9000, 5000, .5, 'highpass')
def abre(m): m.grave(1.4, 80, 24, 1); m.ruido(1.3, 2600, 90, .7); m.ruido(.5, 700, 5000, .25, 'bandpass', 1.2, .1)
def nivel1(m): m.ruido(.7, 300, 4200, .4, 'bandpass', 1.4, .3); m.grave(1, 90, 26, .85); m.ruido(.9, 1800, 80, .5)
def nivel2(m): m.ruido(.9, 300, 6200, .5, 'bandpass', 1.4, .4); m.grave(1.3, 100, 22, 1); m.ruido(1.2, 2600, 70, .65)
def puxa(m): m.ruido(.34, 400, 5200, .45, 'bandpass', 2.4, .32)
def empurra(m): m.grave(.8, 130, 30, .9); m.ruido(.7, 5200, 160, .65)
def suga(m): m.ruido(.5, 5200, 180, .5, 'bandpass', 2, .06); m.grave(.5, 220, 40, .3)
def cala(m): m.grave(.5, 60, 40, .8); m.grave(.5, 62, 38, .9, .56); m.ruido(1.2, 200, 3200, .22, 'bandpass', 1.5, 1.05)
def some(m): m.ruido(2.6, 500, 8200, .75, 'bandpass', .8, 2.2); m.grave(2.5, 40, 130, .55); m.ruido(2.4, 6000, 9000, .18, 'highpass', .7, 1.4)
def pega(m): m.grave(.7, 160, 34, 1); m.ruido(1.3, 900, 2600, .55, 'bandpass', .8, .1)
def pedra(m): m.grave(1, 110, 22, 1); m.ruido(.5, 3800, 200, .9); m.ruido(1.5, 700, 90, .6)
def rasga(m): m.ruido(.6, 500, 7600, .75, 'bandpass', 1, .35); m.grave(.6, 45, 120, .6)
def estouro(m): m.grave(2.4, 95, 18, 1); m.ruido(2.6, 3200, 50, .85)


def ronco(m, corte=260):
    # um laço de 4 s sem emenda: as duas serras fecham voltas inteiras e o ruído passa de um fim pro outro começo
    n, sobra = 4 * SR, SR // 2
    t = np.arange(n) / SR
    x = m.r.uniform(-1, 1, n + sobra)
    k = np.linspace(0, 1, sobra)
    x[:sobra] = x[:sobra] * np.sqrt(k) + x[n:] * np.sqrt(1 - k)
    x = x[:n] + .13 * sum(2 * ((t * f) % 1) - 1 for f in (46, 46.75))
    m.poe(filtra(np.concatenate([x, x]), corte, 'lowpass', .7)[n:], 0)


def ronco_alto(m): ronco(m, 1500)


SONS = [choque, abre, nivel1, nivel2, puxa, empurra, suga, cala, some, pega, pedra, rasga, estouro, ronco, ronco_alto]


def faz(i):
    f = SONS[i]
    m = Mesa(100 + i)
    f(m)
    x = m.b
    if f in (ronco, ronco_alto):
        x = x * (.7 / np.abs(x).max())
    else:
        # o compressor da página, sem estalar
        x = np.tanh(x * 1.1) * .9
    pasta = os.path.join(RES, 'sounds/clash')
    os.makedirs(pasta, exist_ok=True)
    wav, ogg = os.path.join(pasta, f.__name__ + '.wav'), os.path.join(pasta, f.__name__ + '.ogg')
    with wave.open(wav, 'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes((np.clip(x, -1, 1) * 32767).astype('<i2').tobytes())
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', wav, '-map_metadata', '-1', '-c:a', 'libvorbis', '-q:a', '4', ogg], check=True)
    os.remove(wav)
    return f.__name__, round(len(x) / SR, 2), round(float(np.abs(x).max()), 2)


if __name__ == '__main__':
    with ProcessPoolExecutor() as p:
        for r in p.map(faz, range(len(SONS))):
            print(*r)
    j = os.path.join(RES, 'sounds.json')
    d = json.load(open(j, encoding='utf-8'))
    for f in SONS:
        d['clash_' + f.__name__] = {'sounds': ['soulsbattlegrounds:clash/' + f.__name__]}
    with open(j, 'w', encoding='utf-8') as a:
        json.dump(d, a, indent=2, ensure_ascii=False)
        a.write('\n')
