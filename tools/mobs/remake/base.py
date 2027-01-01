"""Base dos mobs refeitos: esculpe com tools/escultura/esc.py, prende cada vértice em até 4 ossos e grava leve pra prévia.
Medidas em blocos, frente em +Z, pé no y = 0. Esqueleto igual pra todos os que andam em dois pés."""
import sys, os, struct, gzip
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../escultura'))
from esc import *
import numpy as np

def cam(P, R, n=None, ch=1., lado=None):   # tubo por uma curva suave; R = raio em cada ponto dado
    n = n or 4 * len(P); C = cat(P, n); r = np.interp(np.linspace(0, 1, n), np.linspace(0, 1, len(P)), R); return fita(C, r, ch, lado)
def risco(d, l): return 1 - ss(0, l, np.abs(d))   # 1 em cima da linha

class Mob:
    """ossos {nome: (lugar, pai, ponta, raio)}; peças com mat (número lido no glsl), osso fixo ou None = pele presa no esqueleto"""
    def __init__(s, nome, ossos, k): s.nome, s.ossos, s.O, s.fx = nome, ossos, Obra(k), {}
    def add(s, nome, f, box, c, tris, mat, osso=None, **k): s.O.add(nome, f, box, c, tris, mat, **k); s.fx[nome] = osso
    def par(s, nome, f, box, c, tris, mat, osso=None, **k):   # os dois lados
        s.add(nome + 'E', f, box, c, tris, mat, osso and osso + 'E', **k); b = [-box[3], box[1], box[2], -box[0], box[4], box[5]]
        s.add(nome + 'D', lambda x, y, z: f(-x, y, z), b, c, tris, mat, osso and osso + 'D', **k)
    def pesos(s, v, so=None):
        N = list(s.ossos); D = np.full((len(v), len(N)), 99.)
        for i, n in enumerate(N):
            p, pai, q, r = s.ossos[n]
            if q is None or (so and n not in so): continue
            a, b = V(*p), V(*q); d = b - a; t = np.clip(((v - a) @ d) / (d @ d), 0, 1); D[:, i] = np.linalg.norm(v - a - t[:, None] * d, axis=1) / r
            if n.endswith('E'): D[:, i] += np.maximum(-v[:, 0], 0) * 6 / r
            if n.endswith('D'): D[:, i] += np.maximum(v[:, 0], 0) * 6 / r
        m = D.min(1)[:, None]; W = np.exp(-((D - m) / .17) ** 1.0 * 1.0); W[W < .02] = 0; o = np.argsort(-W, 1)[:, :4]; w = np.take_along_axis(W, o, 1); w /= w.sum(1)[:, None]; return o, w
    def grava(s, pasta, esc=1., red=1., suf=''):
        so = None
        for q in s.O.p: q['tris'] = max(int(q['tris'] * red), 60)
        P = s.O.faz(so, esc); N = list(s.ossos); A = []; T = []; b = 0
        for q in P:
            n = len(q['v']); a = np.zeros(n, np.dtype([('p', '<f4', 3), ('n', 'i1', 4), ('c', 'u1', 4), ('o', 'u1', 4), ('w', 'u1', 4)])); a['p'] = q['v']; a['n'][:, :3] = np.round(q['n'] * 127); a['n'][:, 3] = q['mat']
            for i, k in enumerate(('ao', 'fi', 'qu', 'li')): a['c'][:, i] = np.round(np.clip(q[k], 0, 1) * 255)
            fx = s.fx[q['nome']]
            if isinstance(fx, str): a['o'][:, 0] = N.index(fx); a['w'][:, 0] = 255
            else: o, w = s.pesos(q['v'], fx); a['o'] = o; w = np.round(w * 255).astype(int); w[:, 0] += 255 - w.sum(1); a['w'] = w
            A.append(a); T.append(q['t'] + b); b += n
        A = np.concatenate(A); T = np.concatenate(T).astype('<u4'); h = bytearray(b'MOB1') + struct.pack('<iii', len(N), len(A), T.size)
        for k in N: p, pai, _, _ = s.ossos[k]; e = k.encode(); h += struct.pack('<ii3f', len(e), N.index(pai) if pai else -1, *p) + e.ljust(12, b' ')
        open(os.path.join(pasta, s.nome + suf + '.bin'), 'wb').write(gzip.compress(bytes(h) + A.tobytes() + T.tobytes(), 9, mtime=0)); print(s.nome, T.size // 3, 'tris', b, 'vert', flush=True)

def esqueleto(d):
    """d: pontos de um lado só (E = +x); espelha os pares"""
    o = {}
    for k, (p, pai, q, r) in d.items():
        if k.endswith('*'):
            for s, L in ((1, 'E'), (-1, 'D')): m = V(s, 1, 1); o[k[:-1] + L] = (tuple(V(*p) * m), pai[:-1] + L if pai.endswith('*') else pai, None if q is None else tuple(V(*q) * m), r)
        else: o[k] = (p, pai, q, r)
    return o
def garra(a, b, c, r): return chifre(a, b, c, r, .006, .8)
