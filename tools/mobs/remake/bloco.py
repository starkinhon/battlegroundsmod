"""Mobs em blocos: só caixas presas nos ossos dos mesmos esqueletos, com textura pixelada pintada caixa por caixa.
Cada face é pintada ponto a ponto: sombra de canto (as outras caixas), grão, borda clara em cima e escura embaixo, tudo preso numa rampa de 6 tons.
Medidas em blocos, frente em +Z, pé no y = 0. grava() escreve o formato MOB2: 1 osso por vértice + duas texturas PNG (normal e alfa)."""
import os, io, struct, gzip, colorsys
import numpy as np
from PIL import Image
from base import ruido, esqueleto
V = lambda *a: np.array(a, float)
def rampa(*c, n=6, forca=1.):
    """c = 1 cor (r, g, b de 0 a 1): sombra puxa pro azul e escurece, luz puxa pro amarelo"""
    r, g, b = c; h, s, v = colorsys.rgb_to_hsv(r, g, b); o = []
    for i in range(n):
        t = (i / (n - 1) - .62) * forca; f = np.array([r, g, b]) * (1 + t * .95); o.append(np.clip(f + (np.array([-.05, -.03, .06]) * -t * 1.1 if t < 0 else np.array([.10, .07, -.03]) * t), 0, 1))
    return np.array(o)
def tom(R, k): return R[np.clip((k * len(R)).astype(int), 0, len(R) - 1)]
def pinta(R0, R1=None, *pads):
    """pads = [(máscara(q), rampa0, rampa1)]"""
    def f(q):
        R = R0 if q.var == 0 or R1 is None else R1; c = tom(R, q.k)
        for m, a, b in pads: c = np.where(m(q)[:, None], tom(a if q.var == 0 or b is None else b, q.k), c)
        return c
    return f
def eixo(a, b, vira=0):   # gira o eixo Y da caixa pra linha b -> a, com a frente da caixa o mais em +Z possível
    y = V(*a) - V(*b); y /= np.linalg.norm(y); z = V(np.sin(np.radians(vira)), 0, np.cos(np.radians(vira))); z -= y * (z @ y); z /= np.linalg.norm(z); return np.stack([np.cross(y, z), y, z], 1)
def gira(r):
    x, y, z = np.radians(r); cx, sx, cy, sy, cz, sz = np.cos(x), np.sin(x), np.cos(y), np.sin(y), np.cos(z), np.sin(z)
    return V([cy, 0, sy], [0, 1, 0], [-sy, 0, cy]) @ V([1, 0, 0], [0, cx, -sx], [0, sx, cx]) @ V([cz, -sz, 0], [sz, cz, 0], [0, 0, 1])
FACES = {'f': (2, 1, V(1, 0, 0), V(0, -1, 0)), 't': (2, -1, V(-1, 0, 0), V(0, -1, 0)), 'e': (0, 1, V(0, 0, -1), V(0, -1, 0)), 'd': (0, -1, V(0, 0, 1), V(0, -1, 0)), 'c': (1, 1, V(1, 0, 0), V(0, 0, 1)), 'b': (1, -1, V(1, 0, 0), V(0, 0, -1))}   # frente, trás, esquerda (+x), direita, cima, baixo: eixo, lado, u, v
class Q: pass
class Bloco:
    def __init__(s, nome, ossos, dens, e=1.): s.nome, s.ossos, s.dens, s.e, s.c = nome, ossos, dens, e, []
    def cx(s, osso, c, t, mat, r=None, var=0, im=None, borda=1., ao=1., k=0., esc=0.):
        """c = centro, t = tamanho (vira número inteiro de pontos), im = {face: (linhas, {letra: cor})}; var 20 = só alfa, 40 = só normal"""
        t = np.maximum(np.round(V(*t) * s.e * s.dens), 1); R = np.eye(3) if r is None else r if isinstance(r, np.ndarray) else gira(r)
        s.c.append(dict(o=osso, c=V(*c) * s.e, t=t, h=t / s.dens / 2, R=R, m=mat, var=var, im=im or {}, borda=borda, ao=ao, k=k, esc=esc)); return s.c[-1]
    def par(s, osso, c, t, mat, r=None, im=None, **k):   # os dois lados; E = +x
        fixo = not osso.endswith('*'); a = s.cx(osso if fixo else osso[:-1] + 'E', c, t, mat, r, im=im, **k); E = np.diag([-1., 1, 1]); tr = {'e': 'd', 'd': 'e'}
        b = s.cx(osso if fixo else osso[:-1] + 'D', c, t, mat, None, im={tr.get(f, f): ([l[::-1] for l in L], p) for f, (L, p) in (im or {}).items()}, **k); b['c'] = E @ a['c']; b['R'] = E @ a['R'] @ E
    def tubo(s, osso, a, b, w, d, mat, antes=0., depois=0., par=False, vira=0, **k):
        a, b = V(*a), V(*b); u = (b - a) / np.linalg.norm(b - a); a = a - u * antes; b = b + u * depois; (s.par if par else s.cx)(osso, (a + b) / 2, (w, np.linalg.norm(b - a), d), mat, eixo(a, b, vira), **k)
    def sdf(s, P, fora, var):
        D = np.full(len(P), 9.)
        for i, b in enumerate(s.c):
            if i == fora or (b['var'] == 20 and var == 0) or (b['var'] == 40 and var == 1): continue
            q = np.abs((P - b['c']) @ b['R']) - b['h']; D = np.minimum(D, np.linalg.norm(np.maximum(q, 0), axis=1) + np.minimum(q.max(1), 0))
        return D
    def grava(s, pasta):
        N = list(s.ossos); F = []; rg = np.random.default_rng(3); px = 1 / s.dens
        for i, b in enumerate(s.c):
            for f, (ex, sg, u, v) in FACES.items():
                w, h = int(np.abs(b['t'] @ u)), int(np.abs(b['t'] @ v)); n = np.zeros(3); n[ex] = sg; g = b['h'] + .0004 * s.e * (i % 9)   # engorda um nada: nunca duas faces no mesmo plano
                U, Vv = np.meshgrid(np.arange(w), np.arange(h)); U, Vv = U.ravel(), Vv.ravel(); L = n * b['h'][ex] + ((U + .5) / w * 2 - 1)[:, None] * u * b['h'] + ((Vv + .5) / h * 2 - 1)[:, None] * v * b['h']; P = L @ b['R'].T + b['c']; nw = b['R'] @ n
                if s.sdf(P, i, 0).max() < -px * .6 and s.sdf(P, i, 1).max() < -px * .6: continue   # escondida
                F.append(dict(b=b, i=i, f=f, w=w, h=h, P=P, n=nw, U=U, V=Vv, q=[(n * b['h'][ex] + a * u * b['h'] + c * v * b['h']) * (g / b['h']) @ b['R'].T + b['c'] for a, c in ((-1, -1), (1, -1), (1, 1), (-1, 1))]))
        # guarda as faces na folha
        S = 64
        while True:
            x = y = lin = 0; ok = True
            for f in sorted(F, key=lambda f: -f['h']):
                W4, H4 = -(-f['w'] // 4) * 4, -(-f['h'] // 4) * 4   # de 4 em 4: a textura de longe não mistura com a vizinha
                if x + W4 > S: x, y, lin = 0, y + lin, 0
                if y + H4 > S or W4 > S: ok = False; break
                f['x'], f['y'] = x, y; x += W4; lin = max(lin, H4)
            if ok: break
            S *= 2
        T = []
        for var in (0, 1):
            A = np.zeros((S, S, 3))
            for f in F:
                b = f['b']; q = Q(); q.var, q.P, q.n, q.f, q.w, q.h, q.U, q.V = var, f['P'] / s.e, f['n'], f['f'], f['w'], f['h'], f['U'], f['V']; oc = np.zeros(len(q.U))
                for d in (1.6, 3.5, 7.): oc += np.clip(1 - s.sdf(f['P'] + f['n'] * d * px, f['i'], var) / (d * px), 0, 1) / 3
                q.oc = oc; q.R = b['R']; q.L = ((f['P'] - b['c']) @ b['R']) / b['h']; sd = np.random.default_rng(f['i'] * 7 + ord(f['f'])); q.g = sd.uniform(-1, 1, len(q.U)); p = f['P'] * s.dens; q.r = ruido(p[:, 0] * .21, p[:, 1] * .21, p[:, 2] * .21)
                bd = 0.
                if f['f'] in 'ftde': bd = .10 * (q.V == 0) - .10 * (q.V == q.h - 1) * (q.h > 2)
                bd = bd + .05 * ((q.U == 0) | (q.U == q.w - 1)) * (q.w > 3)
                if b['esc']: z = q.V // 3; bd = bd - b['esc'] * ((q.V % 3 == 2) | ((q.U + 2 * (z % 2)) % 5 == 4)) + b['esc'] * .5 * (q.V % 3 == 0)   # escama em fiada
                q.k = np.clip(.62 + b['k'] + .065 * q.g + .15 * q.r + bd * b['borda'] - .55 * oc * b['ao'], 0, .999); c = np.array(b['m'](q), float)
                if f['f'] in b['im']:
                    L, pal = b['im'][f['f']]; hh, ww = len(L), len(L[0]); cv = np.minimum(q.V * hh // q.h, hh - 1); cu = np.minimum(q.U * ww // q.w, ww - 1)
                    for j in range(len(c)):
                        k = L[cv[j]][cu[j]]
                        if k in pal: z = pal[k]; z = z[var] if isinstance(z, list) else z; c[j] = z
                W4, H4 = -(-q.w // 4) * 4, -(-q.h // 4) * 4; A[f['y']:f['y'] + H4, f['x']:f['x'] + W4] = np.pad(c.reshape(q.h, q.w, 3), ((0, H4 - q.h), (0, W4 - q.w), (0, 0)), 'edge')
            e = io.BytesIO(); Image.fromarray((np.clip(A, 0, 1) * 255).round().astype('u1')).save(e, 'PNG', optimize=True); T.append(e.getvalue())
        a = np.zeros(len(F) * 4, np.dtype([('p', '<f4', 3), ('n', 'i1', 4), ('uv', '<u2', 2), ('o', 'u1', 4), ('w', 'u1', 4)])); I = []
        for j, f in enumerate(F):
            z = slice(j * 4, j * 4 + 4); a['p'][z] = f['q']; a['n'][z, :3] = np.round(f['n'] * 127); a['n'][z, 3] = f['b']['var']; a['uv'][z] = np.array([(f['x'], f['y']), (f['x'] + f['w'], f['y']), (f['x'] + f['w'], f['y'] + f['h']), (f['x'], f['y'] + f['h'])]) / S * 65535; a['o'][z, 0] = N.index(f['b']['o']); a['w'][z, 0] = 255; I += [j * 4 + t for t in (0, 3, 2, 0, 2, 1)]
        h = bytearray(b'MOB2') + struct.pack('<iiiii', len(N), len(a), len(I), len(T[0]), len(T[1]))
        for k in N: p, pai, _, _ = s.ossos[k]; e = k.encode(); h += struct.pack('<ii3f', len(e), N.index(pai) if pai else -1, *p) + e.ljust(12, b' ')
        open(os.path.join(pasta, s.nome + '.bin'), 'wb').write(gzip.compress(bytes(h) + a.tobytes() + np.array(I, '<u4').tobytes() + T[0] + T[1], 9, mtime=0)); [open(os.path.join(pasta, '%s-textura%d.png' % (s.nome, v)), 'wb').write(T[v]) for v in (0, 1)]
        print(s.nome, len(s.c), 'caixas', len(I) // 3, 'tris', 'textura', S, sum(map(len, T)) // 1024, 'KB', flush=True)
