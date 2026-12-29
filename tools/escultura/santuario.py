"""Santuário Malevolente do Sukuna, esculpido. Referências: cartaz oficial do anime (2020), a cena de Shibuya e o capítulo 119 do mangá.
Medidas do santuário blocado mantidas: frente em +Z, chão em y = 0, boca da frente em z = 6.35 com o topo dos dentes de baixo em y = 4.0, pilares em 6.4, monte de ossos até 12.5.
Cada vértice leva: luz (ao), sorte da peça (fi), quina (qu), li = eixo do veio na madeira (0 x, .5 y, 1 z) ou risco, w = ao longo da peça (raiz 0, ponta 1).
python3 santuario.py saida.esc [raios] [leve]   (leve = a malha do jogo, depois porta.py)"""
import sys, os, time; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from esc import *
TELHA, MAD, ESCURA, OSSO, CHIFRE, GENG, DENTE, MONTE, CASCA, FUNDO, LUZ, BRONZE, PRETO = range(13)
rng = np.random.default_rng(21); PEC = {}   # (nome, mat) -> listas
def poe(nome, mat, v, n, t, fi=None, qu=.5, li=0., w=0.):
    v = np.asarray(v, float); N = len(v); fi = rng.random() if fi is None else fi; g = lambda a: np.broadcast_to(np.asarray(a, float), (N,)).copy()
    PEC.setdefault((nome, mat), []).append((v, np.asarray(n, float), np.asarray(t, int), g(fi), g(qu), g(li), g(w)))
def nrm(a): return a / (np.linalg.norm(a, axis=-1, keepdims=True) + 1e-12)
def base(d, up=(0, 1, 0)):
    """matriz com a coluna y na direção d"""
    y = nz(d); u = V(*up); u = V(1, 0, 0) if abs(y.dot(nz(u))) > .98 else u; x = nz(np.cross(y, u)); return np.stack([x, y, np.cross(x, y)], 1)
# ---------- peças de marcenaria ----------
def caixote(nome, mat, c, h, R=None, b=.05, cel=1.1, fi=None, af=1.):
    """viga com quina gasta; o veio corre no lado mais comprido; af < 1 afina a ponta de baixo (y)"""
    c, h = V(*c), V(*h); R = np.eye(3) if R is None else np.asarray(R, float); b = min(b, h.min() * .45); eixo = int(np.argmax(h)); fi = rng.random() if fi is None else fi; ge = int(np.argmax(np.abs(R[:, eixo])))
    vs, ns, ts, qs = [], [], [], []; k = 0; i_ = h - b
    for a in range(3):
        u, w = (a + 1) % 3, (a + 2) % 3; nu, nw = [max(1, int(np.ceil(2 * i_[q] / cel))) for q in (u, w)]
        for s in (1, -1):
            U, W = np.meshgrid(np.linspace(-i_[u], i_[u], nu + 1), np.linspace(-i_[w], i_[w], nw + 1), indexing='ij'); p = np.zeros((U.size, 3)); p[:, u] = U.ravel(); p[:, w] = W.ravel(); p[:, a] = s * h[a]; m = np.zeros_like(p); m[:, a] = s
            I = np.arange(U.size).reshape(nu + 1, nw + 1); q = np.stack([I[:-1, :-1], I[1:, :-1], I[1:, 1:], I[:-1, 1:]], -1).reshape(-1, 4); q = q if s > 0 else q[:, ::-1]
            vs.append(p); ns.append(m); ts.append(np.vstack([q[:, [0, 1, 2]], q[:, [0, 2, 3]]]) + k); qs.append(np.full(len(p), .5)); k += len(p)
        for su in (1, -1):
            for sw in (1, -1):   # chanfro entre as faces u e w, ao longo de a
                m = V(0, 0, 0); m[u] = su; m[w] = sw; P = []
                n = max(1, int(np.ceil(2 * i_[a] / cel)))
                for x in np.linspace(-i_[a], i_[a], n + 1):
                    p = V(0, 0, 0); p[a] = x; p1 = p.copy(); p1[u] = su * h[u]; p1[w] = sw * i_[w]; p2 = p.copy(); p2[u] = su * i_[u]; p2[w] = sw * h[w]; P += [p1, p2]
                I = np.arange(2 * n + 2).reshape(-1, 2); q = np.stack([I[:-1, 0], I[1:, 0], I[1:, 1], I[:-1, 1]], -1); P = np.array(P); e = np.cross(P[q[0, 1]] - P[q[0, 0]], P[q[0, 2]] - P[q[0, 0]]).dot(m); q = q if e > 0 else q[:, ::-1]
                vs.append(P); ns.append(np.tile(nz(m), (len(P), 1))); ts.append(np.vstack([q[:, [0, 1, 2]], q[:, [0, 2, 3]]]) + k); qs.append(np.full(len(P), .92)); k += len(P)
    v = np.vstack(vs)
    if af != 1: f = 1 - (1 - af) * cl(.5 - v[:, 1] / h[1] * .5) ** 1.6; v[:, 0] *= f; v[:, 2] *= f
    poe(nome, mat, v @ R.T + c, np.vstack(ns) @ R.T, np.vstack(ts), fi, np.concatenate(qs), ge * .5)
def viga(nome, mat, A, B, l, a, **k):
    """viga de A até B, largura l e altura a (meias medidas)"""
    A, B = V(*A), V(*B); d = B - A; L = np.linalg.norm(d); d /= L; up = V(0, 1, 0) if abs(d[1]) < .97 else V(0, 0, 1); x = nz(np.cross(up, d)); caixote(nome, mat, (A + B) / 2, (l, a, L / 2), np.stack([x, np.cross(d, x), d], 1), **k)
def grade(nome, mat, P, fecha=False, qu=.5, li=0., w=None, fi=None, vira=False, duro=False):
    """superfície por uma grade de pontos (nu, nv, 3), normal macia; fecha = dá a volta em v"""
    P = np.asarray(P, float); nu, nv = P.shape[:2]; J = np.arange(nv + (1 if fecha else 0)) % nv; I = np.arange(nu * nv).reshape(nu, nv); Q = np.stack([I[:-1][:, J[:-1]], I[1:][:, J[:-1]], I[1:][:, J[1:]], I[:-1][:, J[1:]]], -1).reshape(-1, 4)
    if vira: Q = Q[:, ::-1]
    T = np.vstack([Q[:, [0, 1, 2]], Q[:, [0, 2, 3]]]); v = P.reshape(-1, 3); fn = np.cross(v[T[:, 1]] - v[T[:, 0]], v[T[:, 2]] - v[T[:, 0]]); ok = np.linalg.norm(fn, axis=1) > 1e-9; T, fn = T[ok], fn[ok]; n = np.zeros_like(v)
    for k in range(3): np.add.at(n, T[:, k], fn)
    e = lambda a: a if a is None or np.ndim(a) == 0 else np.broadcast_to(a, (nu, nv)).reshape(-1)
    poe(nome, mat, v, nrm(n), T, fi, e(qu), e(li), 0. if w is None else e(w))
def tubo(nome, mat, C, R, nv=8, ch=1., torce=0., rug=0., esc_=1., anel=0., na=0, w=None, li=0., up=(0, 1, 0), fi=None, tampa=True):
    """tronco, chifre, corda: C pontos, R raios; rug = casca enrugada; anel, na = anéis de crescimento"""
    C = np.asarray(C, float); n = len(C); R = np.broadcast_to(np.asarray(R, float), (n,)); t = nrm(np.gradient(C, axis=0)); u = V(*up); u = nz(u - t[0] * u.dot(t[0])) if abs(nz(u).dot(t[0])) < .97 else nz(np.cross(t[0], V(.3, .2, 1))); P = np.zeros((n, nv, 3)); a = np.arange(nv) / nv * 2 * np.pi; s = np.linspace(0, 1, n); q = np.full((n, nv), .5)
    for i in range(n):
        u = nz(u - t[i] * u.dot(t[i])); b = np.cross(t[i], u); A = a + torce * s[i]; r = R[i] * (1 + anel * np.cos(s[i] * na * 2 * np.pi) * (1 - s[i]) ** .5); d = np.outer(np.cos(A) * ch, u) + np.outer(np.sin(A), b)
        if rug: z = ruido(*(C[i] * .6 * esc_ + d * R[i] * 2.4 * esc_).T) + .6 * ruido(*(C[i] * .3 + d * 3.7).T); q[i] = .5 + z * .6; r = r * (1 + rug * z)[:, None] if np.ndim(r) == 0 else r
        elif anel: q[i] = .5 + .35 * np.cos(s[i] * na * 2 * np.pi)
        P[i] = C[i] + d * r
    if tampa: P = np.concatenate([np.repeat(C[:1][:, None], nv, 1), P, np.repeat(C[-1:][:, None] + t[-1] * R[-1] * .5, nv, 1)]); q = np.vstack([q[:1], q, q[-1:]]); s = np.concatenate([[0], s, [1]])
    grade(nome, mat, P, True, np.clip(q, 0, 1), li, s[:, None] if w is None else w, fi, vira=True)
# ---------- peças esculpidas (volume) ----------
def esculpe(f, box, c, tris, li=None, w=None):
    v, t = malha(f, box, c, tris); h = c * 1.3; n = normal(f, v, h * .6); m = np.zeros(len(v), F)
    for e in np.vstack([np.eye(3), -np.eye(3)]): m += f(*(v + (e * h * 1.6).astype(F)).T)
    q = np.clip(m / 6 / (h * 1.6) * 2.6, -1, 1) * .5 + .5; return v, n, t, q, (np.zeros(len(v)) if li is None else cl(li(*v.T))), (np.zeros(len(v)) if w is None else cl(w(*v.T)))
def planta(nome, mat, M, c, R=None, s=1., fi=None, sx=1.):
    v, n, t, q, l, w = M; R = np.eye(3) if R is None else R; S = V(sx, 1, 1); v = v * S; n = nrm(n / S); poe(nome, mat, (v * s) @ R.T + V(*c), n @ R.T, t if sx > 0 else t[:, ::-1], fi, q, l, w)
def reduz(M, tris):
    import fast_simplification; v, n, t, q, l, w = M; v2, t2 = fast_simplification.simplify(v.astype(F), t.astype(np.int32), target_reduction=max(0, 1 - tris / len(t)), agg=4); from scipy.spatial import cKDTree; _, i = cKDTree(v).query(v2); return v2, n[i], t2, q[i], l[i], w[i]
def racha(x, y, z, e=1., l=.045): return ss(l, 0, np.abs(ruido(x * 1.3 * e, y * 1.3 * e, z * 1.3 * e))) * ss(-.05, .25, ruido(x * .5 * e + 9, y * .5 * e, z * .5 * e))

# ================= telhado irimoya: frontão virado pra frente, água curva, pontas pra cima =================
H, Y0, ZG = 9.6, 10.3, 6.4; ZB = 7.35   # beiral, altura do beiral, parede do frontão, borda do frontão
def sobe(d): d = np.maximum(d, 0); return .40 * d + .047 * d * d
def agua(k, u, d, off=0.):
    """ponto do telhado: lado k (0 frente, 1 direita, 2 trás, 3 esquerda), u ao longo do beiral, d pra dentro, off pra fora da superfície"""
    u, d = np.broadcast_arrays(np.asarray(u, float), np.asarray(d, float)); a = np.abs(u) / H; e = np.exp(-np.maximum(d, 0) * .42); p = .75 * a ** 6 * e; o = H - d + p; ac = np.sign(u) * (np.abs(u) + p * cl(np.abs(u) / np.maximum(H - d, .01)) ** 4); y = Y0 + sobe(d) + 1.75 * a ** 4 * e
    g = .40 + .094 * np.maximum(d, 0); c = 1 / np.sqrt(1 + g * g); y = y + off * c; o = o + off * g * c
    return np.stack([[ac, o, -ac, -o][k], y, [o, -ac, -o, ac][k]], -1)
def fim(k, u): return H - abs(u) if (abs(u) > ZB or k % 2 == 0 and abs(u) > H - 3.2) else (3.2 if k % 2 == 0 else H - .12)
PASSO_T, COMP = .56, .82
for k in range(4):
    N = int(H / PASSO_T); us = np.arange(-N, N + 1) * PASSO_T
    for u in us:
        D = fim(k, u)
        if D < .25: continue
        m = max(1, int(round(D / COMP))); r0 = .185
        ang = np.linspace(-.15, np.pi + .15, 7); fi = rng.random()
        for j in range(m):   # telha canudo, uma por cima da outra, algumas tortas e quebradas
            if j and rng.random() < .012: continue
            d0, d1 = D * j / m - (.10 if j else .16), D * (j + 1) / m; to = rng.normal(0, .025); al = rng.normal(0, .012); ds = np.array([d0, d0, d0 + .10, d1]); rr = np.array([r0 * .72, r0 * 1.16, r0 * 1.12, r0 * .92]); P = []
            for d, r in zip(ds, rr): uu = u + to * (d - d0) + r * np.cos(ang); P.append(agua(k, uu, d, .10 + al + r * np.sin(ang)))
            grade('telhas', TELHA, np.array(P), vira=k < 9, qu=np.array([.35, .95, .6, .42])[:, None], fi=(fi * .3 + rng.random() * .7), li=0., w=np.array([0, .1, .3, 1.])[:, None])
        # disco da ponta
        c = agua(k, u, -.17, .10); no = nrm(agua(k, u, -.4, .10) - agua(k, u, .1, .10)); B = base(no); a = np.linspace(0, 2 * np.pi, 11)[:-1]; pr = [(.02, .02), (r0 * .5, .055), (r0 * .62, .0), (r0 * .85, .0), (r0 * .95, .06), (r0 * 1.2, .05), (r0 * 1.2, -.12)]
        grade('telhas', TELHA, np.array([[c + B[:, 0] * r * np.cos(x) + B[:, 2] * r * np.sin(x) + no * h for x in a] for r, h in pr]), True, vira=False, qu=np.array([.7, .8, .1, .1, .9, .9, .5])[:, None], w=0.)
    for u in us[:-1] + PASSO_T / 2:   # telha de baixo, em calha
        D = max(fim(k, u), min(fim(k, u - .28), fim(k, u + .28)))
        if D < .2: continue
        m = max(1, int(round(D / COMP))); cu = np.linspace(-.29, .29, 4); P, q = [], []
        for j in range(m):
            for d, o in ((D * j / m - .05, .055), (D * (j + 1) / m - .05, -.005)): P.append(agua(k, u + cu, d, o - .05 + .05 * (cu / .29) ** 2)); q.append(.75 if o > .05 else .2)
        grade('telhas', TELHA, np.array(P), vira=False, qu=np.array(q)[:, None], w=.5)
    # forro de tábuas, testeira e caibros em duas fileiras
    U = np.linspace(-1, 1, 41); grade('forro', ESCURA, np.array([agua(k, U * (H - d), d, -.30) for d in np.linspace(0., 3.3, 7)]), vira=True, li=[0, 1][k % 2], qu=.4)
    for dd, of, l, a in ((.02, -.21, .10, .13), (.28, -.40, .09, .09), (1.35, -.72, .10, .10)):
        U = np.linspace(-1, 1, 45) * (H - dd - .02); sec = [(l, a), (-l, a), (-l, -a), (l, -a)]; T_ = np.array([agua(k, U, dd + x, of + y) for x, y in sec]).transpose(1, 0, 2); grade('testeira', MAD, np.repeat(T_, 2, 1)[:, [1, 2, 3, 4, 5, 6, 7, 0]], True, li=[0, 1][k % 2], qu=.6)
    for u in np.arange(-14, 15) * .62:
        for d0, d1, of, l in ((.10, 2.9, -.42, .105), (1.15, 3.2, -.74, .12)):
            if H - abs(u) < d0 + .5: continue
            d1 = min(d1, H - abs(u)); viga('caibros', MAD, agua(k, u, d0, of), agua(k, u, d1, of), l, l, b=.03, cel=1.6)
def espigao(nome, P, n, r, larg, alt, sobe_=0.):
    """cumeeira: fiadas de telha chata, telha canudo em cima, pontas dobrando pra cima"""
    P = cat(P, n); s = np.linspace(-1, 1, n); t = nrm(np.gradient(P, axis=0)); la = nrm(np.cross(t, V(0, 1, 0))); up = np.cross(la, t); pr = []
    f = 3
    for i in range(f): y0, y1 = alt * i / f, alt * (i + 1) / f; x = larg * (1 - .10 * i); pr += [(x, y0), (x, y1 - .07), (x * .86, y1 - .06), (x * .86, y1)]
    pr = [(x, y) for x, y in pr] + [(r * np.cos(a), alt + r * np.sin(a) * 1.1) for a in np.linspace(.0, np.pi, 7)] + [(-x, y) for x, y in pr[::-1]]; qu = np.array([.5, .85, .2, .3] * f + [.4, .6, .7, .8, .7, .6, .4] + [.3, .2, .85, .5] * f)
    grade(nome, TELHA, np.array([[P[i] + la[i] * x + up[i] * y for x, y in pr] for i in range(n)]), qu=qu[None], vira=False, w=.5, fi=.5)
    for i in (0, n - 1): c = P[i]; A = [P[i] + la[i] * x + up[i] * y for x, y in pr]; m = len(A); g = np.array([np.tile(c + up[i] * alt * .5, (m, 1)), A]); grade(nome, TELHA, g, vira=i == 0, w=.5, fi=.5)
    return P, t, up
yR = Y0 + sobe(H); espigao('cumeeira', [(0, yR + .55, -ZB - .5), (0, yR + .1, -5), (0, yR - .05, 0), (0, yR + .1, 5), (0, yR + .55, ZB + .5)], 26, .30, .46, .95)
for sx in (1, -1):
    for sz in (1, -1):
        k = 1 if sx > 0 else 3; u = lambda z: (-z if sx > 0 else z)
        espigao('cumeeira', [agua(k, u(sz * (ZB - .55)), d, .02) for d in np.linspace(9.2, 2.6, 7)], 16, .20, .30, .42)
        Q = [agua(0 if sz > 0 else 2, (sx if sz > 0 else -sx) * (H - d), d, .02) for d in np.linspace(3.0, -.05, 7)]; dd = nz(Q[-1] - Q[-3]); Q += [Q[-1] + dd * .55 + V(0, .22, 0), Q[-1] + dd * 1.0 + V(0, .62, 0)]; P, t, up = espigao('cumeeira', Q, 20, .21, .32, .46)
        viga('testeira', MAD, Q[0] - V(0, 1.0, 0), Q[6] - V(0, .55, 0) + dd * .15, .17, .24)   # espigão de madeira embaixo da quina
        # chifre de telha na ponta
        c = P[-1] + V(0, .25, 0); tubo('chifres_telha', TELHA, cat([c - dd * .3, c + dd * .55 + V(0, .25, 0), c + dd * 1.0 + V(0, .95, 0), c + dd * .95 + V(0, 1.75, 0)], 12), .30 * (1 - np.linspace(0, 1, 12)) ** .8 + .02, 8, qu if False else 1.)
# frontões: parede de tábuas, tábua curva da borda, telhas de lado e ferragens
def perfil(x): return Y0 + sobe(H - np.abs(x))
for sz in (1, -1):
    X = np.linspace(-6.3, 6.3, 43)
    for a, b in zip(X[:-1:2], X[2::2]):
        m = (a + b) / 2; y1 = perfil(max(abs(a), abs(b)) if abs(m) > .01 else .3) - .25; caixote('frontao', ESCURA, (m, (11.6 + y1) / 2, sz * (ZG + rng.uniform(0, .06))), ((b - a) / 2 - .015, (y1 - 11.6) / 2, .14), b=.04)
    for zz, esp_, a0, a1, mt in ((ZB + .02, .15, -.95, -.10, MAD), (ZB + .20, .06, -.42, -.06, ESCURA), (ZB - .35, .10, -.55, .0, ESCURA)):
        X = np.concatenate([np.linspace(-7.5, 0, 24), np.linspace(0, 7.5, 24)]); P = []
        for x in X: y = perfil(x); f = 1 + .35 * (abs(x) / 7.5) ** 3; P.append([(x, y + a1, sz * (zz + esp_)), (x, y + a1, sz * (zz - esp_)), (x, y + a0 * f, sz * (zz - esp_)), (x, y + a0 * f, sz * (zz + esp_))])
        P = np.array(P); P = np.repeat(P, 2, 1)[:, [1, 2, 3, 4, 5, 6, 7, 0]]; grade('frontao', mt, P, True, li=0., qu=.62, vira=sz < 0)
    for x in np.arange(-13, 14) * .56:   # telhas viradas pro lado do frontão
        y = perfil(x) + .12; tubo('telhas', TELHA, [(x, y, sz * (ZB - .5)), (x, y, sz * (ZB + .3)), (x, y, sz * (ZB + .34))], [.17, .19, .15], 8)
    for x, y in ((0, yR - .75), (3.4, perfil(3.4) - .55), (-3.4, perfil(3.4) - .55), (6.4, perfil(6.4) - .6), (-6.4, perfil(6.4) - .6)):
        a = np.linspace(0, 2 * np.pi, 13)[:-1]; grade('ferragem', BRONZE, np.array([[(x + r * np.cos(q), y + r * np.sin(q), sz * (ZB + .17 + h)) for q in a] for r, h in ((.01, .16), (.10, .14), (.12, .06), (.24 * 1., .06), (.27, .0))]), True, vira=sz > 0, qu=np.array([.9, .8, .2, .7, .5])[:, None])
    caixote('frontao', MAD, (0, 12.05, sz * (ZG + .28)), (6.5, .24, .22)); caixote('frontao', MAD, (0, 11.65, sz * (ZG + .22)), (6.6, .14, .30))
    for x in (-4.6, 4.6): caixote('frontao', MAD, (x, 12.75, sz * (ZG + .25)), (.20, .55, .16))

# ================= corpo: estrado, pilares redondos, vigas e mísulas =================
caixote('estrado', ESCURA, (0, .35, 0), (7.6, .35, 7.6), cel=2.); caixote('estrado', MAD, (0, .95, 0), (7.9, .16, 7.9), cel=2.)
for sx in (1, -1):
    for sz in (1, -1):
        y = np.linspace(1.0, 9.3, 30); r = .80 - .07 * ((y - 1) / 8.3) ** 2; C = np.stack([np.full(30, sx * 6.4), y, np.full(30, sz * 6.4)], 1); tubo('pilares', MAD, C, r, 22, rug=.035, esc_=.6, li=.5)
        for yy, rr, hh, mt in ((1.25, 1.10, .28, ESCURA), (8.05, .90, .13, BRONZE), (7.72, .87, .05, BRONZE), (3.35, .90, .10, BRONZE), (9.25, 1.02, .12, ESCURA)):
            tubo('pilares', mt, [(sx * 6.4, yy - hh, sz * 6.4), (sx * 6.4, yy - hh * .6, sz * 6.4), (sx * 6.4, yy + hh * .6, sz * 6.4), (sx * 6.4, yy + hh, sz * 6.4)], [rr * .95, rr, rr, rr * .95], 22)
ROT = [ry(90 * k) for k in range(4)]
def lado(k, c): return ROT[k] @ V(*c)
for k in range(4):
    R = ROT[k]; q = lambda n, m, c, h, **a: caixote(n, m, lado(k, c), h, R, **a)
    q('vigas', MAD, (0, 8.72, 6.4), (7.55, .36, .34)); q('vigas', ESCURA, (0, 9.22, 6.4), (7.35, .13, .52)); q('vigas', MAD, (0, 11.0, 6.55), (6.9, .22, .22)); q('vigas', ESCURA, (0, 10.1, 6.2), (6.5, .85, .1)); q('vigas', MAD, (0, 10.28, 8.0), (8.35, .17, .18))
    # mísula: bloco, braços e bloquinhos, em dois andares
    for x in (-4.3, -2.15, 0, 2.15, 4.3) if k else (-4.3, -2.15, 0, 2.15, 4.3):
        q('misulas', MAD, (x, 9.55, 6.5), (.36, .20, .36), af=.72); q('misulas', MAD, (x, 9.80, 6.5), (.92, .13, .13)); viga('misulas', MAD, lado(k, (x, 9.80, 6.3)), lado(k, (x, 9.80, 7.45)), .13, .13)
        for dx, z in ((-.78, 6.5), (0, 6.5), (.78, 6.5), (0, 7.28)): q('misulas', MAD, (x + dx, 10.02, z), (.20, .11, .20), af=.72)
        q('misulas', MAD, (x, 10.06 + .15, 7.28), (.80, .10, .12)); viga('misulas', MAD, lado(k, (x, 10.22, 6.3)), lado(k, (x, 10.22, 8.2)), .12, .12)
    for s in (1, -1):
        a = lado(k, (s * 6.4, 9.75, 6.4)); b = lado(k, (s * 8.05, 10.15, 8.05)); viga('misulas', MAD, a, b, .20, .20); viga('misulas', MAD, lado(k, (s * 5.2, 9.78, 6.4)), lado(k, (s * 7.6, 9.78, 6.4)), .16, .16)
        for dx in (5.4, 7.4): q('misulas', MAD, (s * dx, 10.02, 6.4), (.22, .12, .22), af=.72)
        # mão-francesa curva no canto da boca
        tubo('vigas', MAD, cat([lado(k, (s * 5.7, 6.6, 6.35)), lado(k, (s * 5.35, 7.7, 6.35)), lado(k, (s * 4.3, 8.4, 6.35))], 8), [.10, .20, .24, .26, .26, .26, .24, .2], 7, li=.5)
# parede de trás: porta dupla trancada, com treliça
for x in np.arange(-10, 11) * .53: caixote('parede', ESCURA, (x, 4.8, -6.25), (.25, 3.75, .10), b=.03, cel=1.5)
for x in (-5.2, -2.75, 0, 2.75, 5.2): caixote('parede', MAD, (x, 4.8, -6.45), (.22, 3.7, .20))
for y in (1.45, 3.6, 5.9, 8.15): caixote('parede', MAD, (0, y, -6.5), (5.6, .20, .16))
for x0 in (-1.38, 1.38):
    for i in range(-3, 4): caixote('parede', MAD, (x0 + i * .33, 7.0, -6.42), (.05, .95, .05), b=.015, cel=2); 
    for j in range(-2, 3): caixote('parede', MAD, (x0, 7.0 + j * .38, -6.44), (1.15, .05, .05), b=.015, cel=2)
    tubo('ferragem', BRONZE, [(x0 * .28 + .22 * np.cos(a), 4.75 + .22 * np.sin(a), -6.78) for a in np.linspace(0, 2 * np.pi, 14)], .05, 6, tampa=False)
caixote('fundo', PRETO, (0, 5.2, -5.7), (5.7, 4.0, .2), cel=3)
for sx in (1, -1):
    for sz in (1, -1):   # quina fechada de tábuas, atrás do pilar
        for j in range(4): caixote('parede', ESCURA, (sx * (5.05 + j * .22), 5.0, sz * (5.75 - j * .22)), (.17, 3.7, .10), ry(45 * sx * sz), b=.03, cel=1.6)

# ================= bocas =================
def arco(sup, n=400):
    s = np.linspace(-1, 1, n); a = np.abs(s); X = 4.55 * np.sin(s * 1.42) / np.sin(1.42)
    return np.stack([X, (4.55 + 3.25 * np.cos(s * 1.5)) if sup else 2.72 + .95 * a ** 3.5, (6.45 if sup else 6.30) - (2.15 if sup else 1.95) * a ** 2.3], 1)
def boca(tend=True):
    g = []; dt = {1: [], 0: []}; meta = {1: [], 0: []}
    for sup in (1, 0):
        C = arco(sup); L = np.concatenate([[0], np.cumsum(np.linalg.norm(np.diff(C, axis=0), axis=1))]); m = L[-1] / 2; W = ([1.32, 1.04, 1.0, .96, .94, .96, .96, .94] if sup else [1.00, .98, .95, .90, .92, .98, .95]); x = 0; T_ = nrm(np.gradient(C, axis=0)); k = m / (sum(W) + .1); at = lambda s: np.array([np.interp(m + s, L, C[:, i]) for i in range(3)])
        g.append(fita(at_n := C[::12], .66 if sup else .62, 1.0)); g.append(fita(C[::12] + V(0, .55 if sup else -.55, -.35), .80 if sup else .85))
        for i, w in enumerate(W):
            w *= k; c = x + w / 2; x += w
            for s in (1, -1):
                r2 = np.random.default_rng(i * 7 + (s > 0) + 50 * sup); p = at(s * c); tg = nz(at(s * c + .1) - at(s * c - .1)); inw = nz(V(0, 5.2, 4) - p); a = V(0, -1, 0) if sup else V(0, 1, 0); a = nz(a + (V(-p[0], 0, 0) * (.05 + .034 * abs(p[0])) if sup else V(0, 0, .04)) + r2.normal(0, .035, 3)); lado_ = nz(tg - a * tg.dot(a)); fr = np.cross(lado_, a); fr = fr if fr[2] > -.2 and (fr.dot(V(p[0] * .4, 0, 1)) > 0) else -fr
                can = i == 2; mol = i >= 4; Lg = (1.62, 1.44, 1.74, 1.34, 1.26, 1.18, 1.05, .9)[i] if sup else (1.28, 1.26, 1.42, 1.12, 1.0, .9, .8)[i]
                if not sup and i < 2: Lg = 4.0 - p[1]
                Lg *= 1 + (r2.normal(0, .03) if i > 1 else 0); R = np.stack([lado_, a, fr], 1); hw0 = w * .485
                def dente(X, Y, Z, hw0=hw0, Lg=Lg, can=can, mol=mol, sup=sup, sd=r2.uniform(0, 50)):
                    t = cl(Y / Lg, -.4, 1.); hw = hw0 * (.80 + .20 * ss(0, .5, t)) * (1 - .12 * ss(.7, 1, t)); hd = .40 - .24 * ss(.2, 1, t)
                    if mol: hd = .44 - .05 * t
                    if can: hw = hw * (1 - .72 * ss(.35, 1.05, t)); hd = .42 - .30 * ss(.3, 1, t)
                    if not sup and not can: hd = .42 - .10 * ss(.2, 1, t)
                    z = Z - .14 * np.cos(X / hw0 * 1.3) * (1 - .3 * t) + .05; r = .13; yc = Lg / 2 - .3; hy = Lg / 2 + .3
                    top = 0 if (can or not mol) else .06 * np.cos(X / hw0 * 4.2) * ss(.6, 1, t); d = np.stack([np.abs(X) - hw + r, np.abs(Y - yc) - hy + r + top, np.abs(z) - hd + r])
                    e = np.sqrt((np.maximum(d, 0) ** 2).sum(0)) + np.minimum(d.max(0), 0) - r
                    e = e + .022 * ss(.14, 0, np.abs(np.abs(X) - hw0 * .36)) * (Z > 0) * ss(.1, .6, t) * (0 if can or mol else 1)   # sulcos do esmalte
                    return e * .8 - .012 * ruido(X * 2 + sd, Y * 1.1, Z * 2)
                o = p + a * .22; dt[sup].append(move(dente, o, R)); ra = np.linalg.norm([w, Lg, .6]); b0 = np.minimum(o, o + a * Lg) - .8; b1 = np.maximum(o, o + a * Lg) + .8; meta[sup].append((b0, b1, o, a, Lg, r2.random()))
                g.append(fita([p - a * .75 + fr * .30, p - a * .1 + fr * .40, p + a * .10 + fr * .32], np.array([.22, .36, .30]) * w))   # raiz saltada na gengiva
                e_ = at(s * (c + w / 2)) ; g.append(fita([e_ - a * .2 + fr * .20, e_ + a * .42 + fr * .10], np.array([.30, .07])))   # bico de gengiva entre os dentes
    for s in (1, -1) if tend else ():   # canto da boca e tendões que prendem a carne na madeira
        g.append(fita(cat([(s * 4.75, 5.0, 4.2), (s * 5.15, 4.3, 3.9), (s * 4.8, 3.6, 4.1)], 9), .52))
        for a, b, c, r in (((4.0, 7.4, 6.2), (4.8, 7.9, 6.3), (5.8, 8.2, 6.3), .34), ((4.3, 6.4, 5.5), (5.1, 6.7, 6.0), (5.9, 6.5, 6.3), .28), ((4.7, 5.4, 4.9), (5.2, 5.4, 5.4), (5.9, 5.2, 6.2), .24), ((4.6, 3.4, 5.0), (5.1, 3.5, 5.7), (5.8, 3.9, 6.2), .28), ((4.0, 2.6, 5.8), (4.9, 2.4, 6.1), (5.9, 2.5, 6.4), .36)):
            q = cat([(s * a[0], *a[1:]), (s * b[0], *b[1:]), (s * c[0], *c[1:])], 10); g.append(fita(q, r * (1 - .72 * np.sin(np.linspace(0, np.pi, 10))) + .03))
    gf = une(g, .34); rug = lambda x, y, z: .055 * np.abs(ruido(x * 1.9, y * .75, z * 1.9)) + .025 * np.abs(ruido(x * 4.6, y * 1.7, z * 4.6))
    return lambda x, y, z: gf(x, y, z) + rug(x, y, z), dt, meta
GF, DT, META = boca()
def dentes(sup, c, tris):   # cada dente vira uma malha dele
    out = []
    for f, (b0, b1, o, a, Lg, r) in zip(DT[sup], META[sup]):
        M = list(esculpe(f, [*b0, *b1], c, tris, w=lambda x, y, z: ((x - o[0]) * a[0] + (y - o[1]) * a[1] + (z - o[2]) * a[2]) / Lg, li=lambda x, y, z: racha(x * 1.3, y * .5, z, 1.1, .03))); out.append((M, r))
    return out
t0 = time.time(); GM = esculpe(GF, [-6.6, 1, 1.6, 6.6, 9.6, 8.2], .085, 36000); DS, DI = dentes(1, .055, 620), dentes(0, .055, 560); print('boca', time.time() - t0, flush=True)
def goela(nome, k):
    n, m = 14, 36; z = np.linspace(4.9, .9, n); P = []
    for i, zz in enumerate(z):
        t = i / (n - 1); hw = 4.3 * (1 - t) ** .9 + .55 * t; hw = min(hw, zz * .92); a = np.linspace(0, 2 * np.pi, m + 1)[:-1]; cy = 5.0 - .6 * t; hy = 2.75 * (1 - t) + .6 * t; ond = 1 + .035 * np.cos(t * 42); P.append(np.stack([hw * ond * np.sign(np.cos(a)) * np.abs(np.cos(a)) ** .8, cy + hy * ond * np.sign(np.sin(a)) * np.abs(np.sin(a)) ** .8, np.full(m, zz)], 1) @ ROT[k].T)
    P.append(np.tile(V(0, 4.4, .8) @ ROT[k].T, (m, 1))); grade(nome, FUNDO, np.array(P), True, w=np.append(np.linspace(0, 1, n), 1)[:, None], vira=True, fi=.5)
for k in (0, 1, 3):
    n = 'boca' if k == 0 else 'lado'; G = GM if k == 0 else reduz(GM, 13000); planta(n + '_geng', GENG, G, (0, 0, 0), ROT[k], fi=.5); goela(n + '_goela', k)
    for L, nn in ((DS, '_sup'), (DI, '_inf')):
        for M, r in L: planta(n + nn, DENTE, M if k == 0 else reduz(M, 260), (0, 0, 0), ROT[k], fi=r)
# boca pequena do frontão, com a mesma escultura
Gp = reduz(esculpe(boca(False)[0], [-6.6, 1, 1.6, 6.6, 9.6, 8.2], .11, 14000), 7000)
for sz, k in ((1, 0),):
    S = .46; o = V(0, 13.65 - 5.2 * S, ZG + .55 - 6.4 * S)
    planta('frontao_boca', GENG, Gp, o, fi=.5, s=S); 
    for L in (DS, DI):
        for M, r in L: planta('frontao_boca', DENTE, reduz(M, 160), o, s=S, fi=r)
    a = np.linspace(0, 2 * np.pi, 25)[:-1]; grade('frontao_boca', FUNDO, np.array([np.tile(V(0, 13.6, ZG + .25), (24, 1)), np.stack([2.0 * np.cos(a), 13.6 + 1.15 * np.sin(a), np.full(24, ZG + .25)], 1)]), True, w=1., vira=True)

# ================= caveiras =================
def cav_boi(sd=0):
    r = np.random.default_rng(sd); q = [elip((0, .16, -.18), (.50, .34, .44)), membro((0, .16, .05), (0, .02, 1.0), (.42, .25), sz=.74), membro((0, .00, .9), (0, -.08, 1.62), (.25, .17), sz=.62), esp(membro((.40, .20, -.18), (.60, .26, -.24), (.20, .19)))]
    q += [esp(membro((.40, .02, .42), (.27, -.12, 1.05), (.13, .10))), esp(membro((.44, -.05, .15), (.47, -.02, .50), (.11, .13))), esp(membro((.12, -.10, 1.5), (.09, -.12, 1.86), (.11, .06), sz=.6)), membro((0, .37, -.2), (0, .30, .55), (.16, .10), sz=.6)]
    f = une(q, .12); orb = esp(elip((.43, .15, .27), (.20, .19, .21))); aro = esp(lambda x, y, z: np.sqrt((np.sqrt(((z - .26) / 1.1) ** 2 + (y - .13) ** 2) - .20) ** 2 + ((x - .43 + .10 * (z - .26)) * .9) ** 2) - .062); nar = une([esp(elip((.075, .10, 1.42), (.075, .16, .30), rx(12)))], .02); tem = esp(elip((.52, .02, -.12), (.14, .20, .18))); bx = elip((0, -.30, .5), (.24, .16, .9))
    de = une([esp(caixa((.215 - .012 * i, -.20 - .02 * i * .3, .52 + .115 * i), (.055, .085, .05), .025)) for i in range(6)], .01)
    def g(x, y, z):
        d = smin(f(x, y, z), aro(x, y, z), .06); d = smax(d, -orb(x, y, z), .04); d = smax(d, -nar(x, y, z), .03); d = smax(d, -tem(x, y, z), .08); d = smax(d, -bx(x, y, z), .06); d = smin(d, de(x, y, z), .015); return d + .012 * ruido(x * 5 + sd, y * 5, z * 5) + .02 * racha(x, y, z + sd, 2.2, .05)
    return g
BOX = [-.95, -.55, -.75, .95, .70, 2.0]; BOI = [esculpe(cav_boi(s), BOX, .032, 4200, li=lambda x, y, z, s=s: racha(x, y, z + s, 2.2, .06)) for s in (0, 5)]
def cav_gente():
    f = une([elip((0, .18, -.10), (.40, .42, .50)), elip((0, -.02, .20), (.31, .30, .24)), membro((0, -.22, .18), (0, -.34, .30), (.20, .19)), esp(membro((.31, -.04, .18), (.36, -.02, -.10), (.075, .05))), esp(membro((.06, .13, .40), (.30, .11, .30), (.075, .065)))], .10); orb = esp(elip((.155, .00, .40), (.105, .095, .16), rz(-8))); nar = elip((0, -.16, .42), (.06, .09, .12)); de = une([caixa((-.15 + .05 * i, -.43, .37 - 1.6 * (.05 * i - .15) ** 2), (.021, .055, .03), .012) for i in range(7)], .004); tem = esp(elip((.42, .02, .12), (.08, .16, .16)))
    def g(x, y, z): d = smax(smax(smax(f(x, y, z), -orb(x, y, z), .04), -nar(x, y, z), .02), -tem(x, y, z), .06); return smin(d, de(x, y, z), .012) + .008 * ruido(x * 6, y * 6, z * 6) + .015 * racha(x, y, z, 2.6, .05)
    return g
GEN = esculpe(cav_gente(), [-.6, -.65, -.75, .6, .75, .75], .026, 3000, li=lambda x, y, z: racha(x, y, z, 2.6, .06))
def chifres_boi(nome, c, R, s, tipo, fi, nv=9, n=13):
    c = V(*c)
    for sx in (1, -1):
        if tipo == 3 and sx > 0: K, corte = [(.55, .26, -.24), (1.05, .32, -.26), (1.35, .42, -.18)], .55
        else: K = [[(.55, .26, -.24), (1.15, .30, -.30), (1.62, .72, -.05), (1.60, 1.35, .28)], [(.55, .26, -.24), (1.10, .10, -.35), (1.65, .30, .20), (1.55, .85, .85)], [(.55, .26, -.24), (1.0, .62, -.45), (1.15, 1.25, -.70), (.92, 1.85, -.72)], [(.55, .26, -.24), (1.15, .30, -.30), (1.62, .72, -.05), (1.60, 1.35, .28)]][tipo]; corte = 0
        P = cat([(sx * a, b, d) for a, b, d in K], n); t = np.linspace(0, 1, n); r = .185 * (1 - t * (1 - corte)) ** .85 + .012; tubo(nome, CHIFRE, (P * s) @ R.T + c, r * s, nv, anel=.07, na=6, fi=fi)
def boi(nome, c, R, s, tipo=0, var=0, tris=None, nv=9):
    fi = rng.random(); planta(nome, OSSO, BOI[var] if tris is None else BOIR[(var, tris)], c, R, s, fi); chifres_boi(nome, c, R, s, tipo, fi, nv)
BOIR = {(v, t): reduz(BOI[v], t) for v in (0, 1) for t in (1700, 850)}; GR = {t: reduz(GEN, t) for t in (650, 360)}
def olha(yaw, pit=0, rol=0): return ry(yaw) @ rx(pit) @ rz(rol)

# ================= monte de ossos =================
def monte(x, z):
    sq = np.maximum(np.abs(x), np.abs(z)) * .82 + np.sqrt(x * x + z * z) * .18 * 1.12; d = np.maximum(sq - 7.2, 0); fac = np.where(z > 2, 1., np.where(z < -4, .5, .5 + .5 * (z + 4) / 6)); h = 2.35 * np.maximum(1 - d / 5.9, 0) ** 1.15 * fac * (1 - .30 * np.exp(-(x / 2.6) ** 2) * (z > 6)); return h * (1 + .30 * ruido(x * .5, 0 * x, z * .5)) + .16 * np.abs(ruido(x * 1.7, 0 * x + 3, z * 1.7)) * (h > .02)
a = np.linspace(0, 2 * np.pi, 121)[:-1]; rr = np.linspace(0, 1, 15); P = []
for r in rr: q = 6.8 + (13.6 - 6.8) * r; m = np.maximum(np.abs(np.cos(a)), np.abs(np.sin(a))); k = (1 / m) ** (.78 - .35 * r); x, z = np.cos(a) * q * k, np.sin(a) * q * k; P.append(np.stack([x, monte(x, z) - .12 * (r > .9) - .02, z], 1))
grade('monte', MONTE, np.array(P), True, vira=True, w=0.)
# as grandes, na frente: a do meio é onde ele pisa ao descer
HERO = [((-5.6, 1.75, 10.6), (-22, 14, 6), 2.35, 0, 0), ((5.9, 1.65, 10.4), (26, 16, -8), 2.2, 1, 1), ((.35, .72, 11.6), (4, 10, 2), 2.0, 0, 0), ((-10.2, 1.0, 7.4), (-58, 10, 4), 1.9, 2, 1), ((10.4, 1.05, 6.8), (62, 12, -6), 1.9, 0, 0), ((-9.9, 1.0, -1.2), (-92, 10, 0), 1.7, 1, 1), ((9.9, 1.1, -1.5), (88, 8, 5), 1.75, 2, 0), ((0, .7, -9.8), (180, 10, 0), 1.6, 0, 1)]
usados = []
for c, r, s, tp, v in HERO: boi('ossos', c, olha(*r), s, tp, v, nv=12); usados.append((c[0], c[2], s * .85))
r9 = np.random.default_rng(99); n = 0; tent = 0
while n < 74 and tent < 6000:
    tent += 1; a = r9.uniform(0, 2 * np.pi)
    if np.sin(a) < -.3 and r9.random() < .6: a = -a
    sq = max(abs(np.cos(a)), abs(np.sin(a))); q = r9.uniform(7.7, 12.4); x, z = np.cos(a) / sq ** .75 * q, np.sin(a) / sq ** .75 * q; s = r9.uniform(.85, 1.45)
    if any((x - u) ** 2 + (z - w) ** 2 < ((s * .55 + t) * .80) ** 2 for u, w, t in usados): continue
    if abs(x) < 3 and z > 0 and z < 9: s = min(s, .95)
    usados.append((x, z, s * .5)); y = float(monte(np.array([x]), np.array([z]))[0]) + .20 * s; boi('ossos', (x, y, z), olha(np.degrees(np.arctan2(x, z)) + r9.normal(0, 34), r9.uniform(-4, 30), r9.normal(0, 16)), s, int(r9.integers(0, 4)), n % 2, 850 if s < 1.2 else 1700, nv=7); n += 1
for i in range(95):
    a = r9.uniform(0, 2 * np.pi); sq = max(abs(np.cos(a)), abs(np.sin(a))); q = r9.uniform(7.5, 13.0); x, z = np.cos(a) / sq ** .75 * q, np.sin(a) / sq ** .75 * q; s = r9.uniform(.62, .95); y = float(monte(np.array([x]), np.array([z]))[0]) + .18 * s
    planta('ossos', OSSO, GR[650 if z > 4 else 360], (x, y, z), olha(np.degrees(np.arctan2(x, z)) + r9.normal(0, 60), r9.uniform(-35, 25), r9.normal(0, 40)), s, r9.random())
for i in range(120):   # ossos compridos e costelas espetadas
    a = r9.uniform(0, 2 * np.pi); sq = max(abs(np.cos(a)), abs(np.sin(a))); q = r9.uniform(7.4, 13.0); x, z = np.cos(a) / sq ** .75 * q, np.sin(a) / sq ** .75 * q; y = float(monte(np.array([x]), np.array([z]))[0]); fi = r9.random()
    if i % 3: 
        d = nz(V(*r9.normal(0, 1, 3)) * V(1, .35, 1)); L = r9.uniform(.8, 1.7); t = np.linspace(-1, 1, 11); tubo('ossos', OSSO, V(x, y + .1, z) + np.outer(t * L / 2, d) + np.outer(t * t * .08, V(0, 1, 0)), .075 + .085 * np.abs(t) ** 7 + .02 * np.abs(t), 7, w=0., fi=fi)
    else:
        o = nz(V(x, 0, z)); la = np.cross(o, V(0, 1, 0)); f0 = r9.uniform(-.5, .5)
        for j in range(int(r9.integers(3, 6))):
            b = V(x, y - .1, z) + la * (j * .30 - .5) + o * f0 * j * .1; h = r9.uniform(1.2, 1.75); tubo('ossos', OSSO, cat([b, b + V(0, h * .55, 0) + o * .28, b + V(0, h * .95, 0) + o * .02, b + V(0, h * 1.12, 0) - o * .38], 9), .085 * (1 - .6 * np.linspace(0, 1, 9)), 6, .6, w=0., fi=fi)
# coroa do frontão: caveira de boi com os dois chifres em meia-lua
cr = V(0, yR + .55, ZB + .35); planta('coroa', OSSO, BOI[0], cr + V(0, .05, .1), rx(34), 1.55, .4)
for sx in (1, -1):
    P = cat([cr + V(sx * .62, .5, -.2), cr + V(sx * 2.0, .5, -.1), cr + V(sx * 3.05, 1.6, .15), cr + V(sx * 2.8, 3.1, .35), cr + V(sx * 1.95, 4.05, .45)], 30); t = np.linspace(0, 1, 30); tubo('coroa', CHIFRE, P, .50 * (1 - t) ** .75 + .02, 14, anel=.05, na=15, rug=0, fi=.35)
planta('frontao_osso', OSSO, GEN, (0, yR - 1.75, ZB + .12), rx(12), 1.35, .5)
# caveiras penduradas
for sx in (1, -1):
    for sz in (1, -1):
        for u, L in ((8.6, 1.5), (7.3, 2.3)):
            c = agua(0 if sz > 0 else 2, sx * sz * u if sz > 0 else -sx * u, .25, -.5); c = V(sx * abs(c[0]), c[1], sz * abs(c[2])); L *= rng.uniform(.85, 1.15); tubo('cordas', ESCURA, [c, c - V(0, L, 0)], .035, 5); planta('ossos_corda', OSSO, GR[650], c - V(0, L + .42, 0), olha(np.degrees(np.arctan2(sx, sz)) + rng.normal(0, 25), 8), .92, rng.random())

# ================= chifres do telhado =================
def chifre_t(c, out, L, r, up=1., fecha=.22, n=30, fi=None):
    c, o = V(*c), nz(V(*out) * V(1, 0, 1)); y = V(0, 1, 0); l = np.cross(o, y) * rng.normal(0, .10) * L
    P = cat([c - o * r * .9 - y * r * .4, c + o * .34 * L + y * .05 * L * up, c + o * .72 * L + y * .28 * L * up + l * .5, c + o * .88 * L + y * .66 * L * up + l, c + o * (.88 - fecha) * L + y * 1.02 * L * up + l * 1.2], n); t = np.linspace(0, 1, n); tubo('chifres', CHIFRE, P, r * (1 - t) ** .72 * (1 + .15 * np.exp(-t * 14)) + .015, 13, .86, anel=.045, na=int(L * 2.6), fi=fi)
    # crosta onde ele rompe as telhas
    na = 26; a = np.arange(na) / na * 2 * np.pi; b = nrm(P[4] - P[1]); B = base(b); f1, f2, f3 = rng.uniform(0, 6.28, 3); lob = .13 * np.sin(a * 3 + f1) + .09 * np.sin(a * 5 + f2) + .05 * np.sin(a * 8 + f3); g = []; qs = []
    for rr_, h, m, q_ in ((.98, .80, .2, .10), (1.10, .74, .5, .34), (1.22, .52, .8, .30), (1.32, .24, 1., .22), (1.42, -.06, 1.2, .14), (1.46, -.50, 1.2, .06)):
        g.append(P[3] + (np.outer(np.cos(a), B[:, 0]) + np.outer(np.sin(a), B[:, 2])) * (r * (rr_ + lob * m))[:, None] + b * (r * (h + lob * 1.5 * (1 if h > 0 else 0)))[:, None]); qs.append(np.clip(q_ + lob * .7, 0, 1))
    grade('crosta', GENG, np.array(g), True, vira=False, fi=.2, qu=np.array(qs))
for sx in (1, -1):
    k = 1 if sx > 0 else 3; u = lambda z: (-z if sx > 0 else z)
    for z, d, L, r in ((3.9, 5.0, 7.0, .82), (.6, 4.6, 8.2, .95), (-2.9, 4.9, 7.2, .84), (-5.9, 4.4, 5.4, .62), (5.5, 7.6, 4.2, .50), (2.2, 7.9, 4.8, .52), (-1.4, 7.8, 5.0, .54), (-4.6, 7.9, 4.0, .46), (6.1, 1.9, 3.6, .46), (-1.2, 1.7, 3.4, .42)):
        L *= rng.uniform(.94, 1.06); chifre_t(agua(k, u(z), d, .1), (sx, 0, z * .045 + rng.normal(0, .05)), L, r, up=1.0 if d < 7 else 1.15)
    for x, L, r in ((6.7, 3.7, .46),): chifre_t(agua(0, sx * x, 1.5, .1), (sx * (.25 + x * .05), 0, 1), L, r); chifre_t(agua(2, sx * x, 1.5, .1), (sx * (.25 + x * .05), 0, -1), L * .9, r)

# ================= cabeças entalhadas na ponta das vigas =================
def besta():
    q = [elip((0, 0, .1), (.62, .60, .70)), elip((0, -.10, .85), (.46, .34, .50)), elip((0, .04, 1.22), (.26, .20, .18)), esp(elip((.20, .00, 1.20), (.16, .14, .15))), esp(elip((.46, -.12, .55), (.26, .26, .32))), esp(fita(cat([(.10, .30, .92), (.34, .46, .80), (.60, .52, .48), (.72, .70, .15)], 12), np.linspace(.17, .05, 12))), elip((0, -.52, .62), (.34, .16, .48))]
    f = une(q, .10); bo = lambda x, y, z: elip((0, -.33, .95), (.50, .11, .62))(x, y - .10 * x * x * 2, z); ol = esp(elip((.30, .22, .78), (.13, .12, .13))); fe = une([esp(chifre((.30, -.24, 1.14), (.32, -.45, 1.24), (.28, -.62, 1.22), .085, .01)), esp(chifre((.38, -.46, .95), (.42, -.24, 1.06), (.40, -.06, 1.05), .08, .01))], 0); cx = []
    for i in range(7):   # juba em caracol
        an = -1.9 + i * .63; c = V(.78 * np.sin(an), .72 * np.cos(an) - .02, -.12 - .10 * (i % 2)); t = np.linspace(0, 1, 20); r = .27 * (1 - .82 * t); cx.append(fita(np.stack([c[0] + r * np.cos(t * 9 + an), c[1] + r * np.sin(t * 9 + an), c[2] + .10 * t], 1), .075))
    ju = une(cx, .03); nu = elip((0, 0, -.45), (.78, .74, .55))
    return lambda x, y, z: smin(smin(smin(smax(smin(f(x, y, z), nu(x, y, z), .15), -bo(x, y, z), .05), ju(x, y, z), .06), ol(x, y, z), .02), fe(x, y, z), .02) + .012 * ruido(x * 5, y * 5, z * 5)
BE = esculpe(besta(), [-1.3, -1.1, -1.1, 1.3, 1.2, 1.7], .042, 3800)
for sx in (1, -1):
    for sz in (1, -1):
        M = BE if sz > 0 else reduz(BE, 1500); planta('bestas', MAD, M, (sx * 6.4, 8.75, sz * 7.35), ry(0 if sz > 0 else 180), .86, fi=.3); planta('bestas', MAD, reduz(BE, 2000), (sx * 7.35, 8.75, sz * 6.4), ry(90 * sx), .86, fi=.6)

# ================= árvores secas e lanternas =================
def galho(p, d, L, r, niv, sd):
    q = np.random.default_rng(sd); n = max(5, int(L * 3.2)); P = [p]; dd = d.copy()
    for i in range(n): dd = nz(dd + q.normal(0, .23, 3) + V(0, .05, 0)); P.append(P[-1] + dd * L / n)
    P = np.array(P); t = np.linspace(0, 1, n + 1); R = r * (1 - .55 * t) * (1 + .18 * np.sin(t * 17 + sd)); R = R * (1 + (.9 * np.exp(-t * 9) if niv == 3 else 0)); tubo('arvores', CASCA, P, R, (11, 8, 6, 4)[3 - niv], rug=.16, torce=2.5, li=.5, w=t[:, None] * 0 if False else 0.)
    if not niv: return
    for i in range((4, 4, 3)[3 - niv]):
        f = q.uniform(.45, 1) if i else 1.; j = int(f * n); nd = nz(nz(P[j] - P[max(j - 2, 0)]) * .8 + q.normal(0, .75, 3) * V(1, .55, 1) + V(0, .22, 0)); galho(P[j], nd, L * q.uniform(.48, .72), R[j] * .72, niv - 1, sd * 7 + i + 1)
for x, z, h, sd in ((-10.9, 5.6, 4.2, 3), (11.1, 5.4, 4.0, 8), (-11.9, -4.2, 3.4, 5), (11.9, -3.4, 3.6, 12)):
    y = float(monte(np.array([x]), np.array([z]))[0]); galho(V(x, y - .3, z), nz(V(np.sign(x) * .22, 1, .1)), h, .52, 3, sd)
    for i in range(6): a = i * 1.05 + sd; d = V(np.cos(a), 0, np.sin(a)); tubo('arvores', CASCA, cat([V(x, y + .55, z), V(x, y + .22, z) + d * .75, V(x, y - .15, z) + d * 1.6], 8), .24 * (1 - np.linspace(0, 1, 8) * .8), 6, rug=.14, li=.5)
for x, z in ((-8.3, 9.4), (8.5, 9.2), (-12.7, 1.6), (12.7, 1.4)):
    y = float(monte(np.array([x]), np.array([z]))[0]); R = ry(np.degrees(np.arctan2(x, z))); tl = rz(rng.normal(0, 4)); Q = R @ tl; q = lambda m, c, h, **a: caixote('lanternas', m, V(x, y, z) + Q @ V(*c), h, Q, **a)
    q(ESCURA, (0, 1.2, 0), (.12, 1.5, .12)); q(ESCURA, (0, 2.68, 0), (.46, .08, .46)); q(LUZ, (0, 3.2, 0), (.31, .44, .31)); q(ESCURA, (0, 3.72, 0), (.44, .07, .44))
    for a in (1, -1):
        for b in (1, -1): q(ESCURA, (a * .34, 3.2, b * .34), (.05, .48, .05))
        q(ESCURA, (a * .345, 3.2, 0), (.02, .02, .33), b=.01); q(ESCURA, (0, 3.2, a * .345), (.33, .02, .02), b=.01)
    a = np.arange(4) * np.pi / 2 + np.pi / 4; g = [[V(x, y, z) + Q @ V(r * np.cos(p), h + (.16 if r > .8 else 0), r * np.sin(p)) for p in a for _ in (0, 1)] for r, h in ((.92, 3.76), (.86, 3.84), (.45, 4.10), (.12, 4.42), (.01, 4.62))]; grade('lanternas', TELHA, np.array(g)[:, [1, 2, 3, 4, 5, 6, 7, 0]], True, vira=True)

# ================= luz que entra, por raios =================
def acerta():   # vira pra fora as superfícies de grade que nasceram do avesso (a face certa é a que enxerga mais longe)
    from embreex import rtcore_scene as rs; from embreex.mesh_construction import TriangleMesh
    L = [(c, i) for c, l in PEC.items() for i in range(len(l))]; k = 0; T_ = []; v = []; n = []; dono = []
    for j, (c, i) in enumerate(L): q = PEC[c][i]; T_.append(q[2] + k); k += len(q[0]); v.append(q[0]); n.append(q[1]); dono.append(np.full(len(q[0]), j))
    v, n, dono, T_ = np.vstack(v), np.vstack(n), np.concatenate(dono), np.vstack(T_); sc = rs.EmbreeScene(); TriangleMesh(sc, v[T_].astype(np.float32)); r = np.random.default_rng(4); ab = []
    for s in (1, -1):
        a = np.zeros(len(v))
        for _ in range(6): d = nrm(n * s + nrm(r.normal(size=v.shape)) * .7); a += np.clip(sc.run((v + d * .015).astype(np.float32), d.astype(np.float32), dists=np.full(len(v), 3., np.float32), query='DISTANCE'), 0, 3)
        ab.append(np.bincount(dono, a, len(L)) / np.bincount(dono, minlength=len(L)))
    vir = 0
    for j, (c, i) in enumerate(L):
        my = PEC[c][i][1][:, 1].mean() if c[0] == 'telhas' else 0
        if abs(my) > .25:
            if my > 0: continue
            q = PEC[c][i]; PEC[c][i] = (q[0], -q[1], q[2][:, ::-1], *q[3:]); vir += 1; continue
        if ab[1][j] > ab[0][j] * 1.25 and c[1] not in (OSSO, GENG, DENTE) or c[1] == GENG and c[0] == 'crosta' and ab[1][j] > ab[0][j]: q = PEC[c][i]; PEC[c][i] = (q[0], -q[1], q[2][:, ::-1], *q[3:]); vir += 1
    print('viradas', vir, 'de', len(L))
def junta_tudo():
    out = []
    for (nome, mat), L in PEC.items():
        k = 0; ts = []
        for q in L: ts.append(q[2] + k); k += len(q[0])
        out.append([nome, mat, *[np.concatenate([q[i] for q in L]) for i in (0, 1)], np.vstack(ts), *[np.concatenate([q[i] for q in L]) for i in (3, 4, 5, 6)]])
    return out
def luz(pecas, raios=64, dist=7.):
    from embreex import rtcore_scene as rs; from embreex.mesh_construction import TriangleMesh
    V_ = np.vstack([p[2] for p in pecas]); k = 0; T_ = []
    for p in pecas: T_.append(p[4] + k); k += len(p[2])
    ch = np.array([[-60, 0, -60], [60, 0, -60], [60, 0, 60], [-60, 0, 60]], float); T_ = np.vstack(T_ + [np.array([[0, 2, 1], [0, 3, 2]]) + k]); VV = np.vstack([V_, ch]); sc = rs.EmbreeScene(); TriangleMesh(sc, VV[T_].astype(np.float32)); N = np.vstack([p[3] for p in pecas]); n = len(V_); ac = np.zeros(n); r = np.random.default_rng(1)
    up = np.where(np.abs(N[:, 1:2]) > .9, V(1, 0, 0), V(0, 1, 0)); tx = nrm(np.cross(up, N)); tz = np.cross(N, tx)
    for i in range(raios):
        u = (i + r.random(n)) / raios; f = 2 * np.pi * ((i * .618034) % 1 + r.random(n) * .15); s = np.sqrt(u); d = tx * (s * np.cos(f))[:, None] + tz * (s * np.sin(f))[:, None] + N * np.sqrt(1 - u)[:, None]; h = sc.run((V_ + N * .02 + d * .01).astype(np.float32), d.astype(np.float32), dists=np.full(n, dist, np.float32), query='DISTANCE'); ac += np.clip(h / dist, 0, 1) ** .6
    ac /= raios; k = 0
    for p in pecas: p.append(ac[k:k + len(p[2])]); k += len(p[2])
LEVE = dict(ossos=.42, telhas=.55, pilares=.7, boca_geng=.30, lado_geng=.20, arvores=.26, chifres=.55, bestas=.40, boca_sup=.55, lado_sup=.45, boca_inf=.55, lado_inf=.45, frontao_boca=.45, ossos_corda=.55, crosta=.5, coroa=.8, monte=.7, frontao_osso=.6)
def emagrece():   # versão do jogo: menos triângulos em cada peça redonda (as retas já são o mínimo)
    import fast_simplification; from scipy.spatial import cKDTree
    for (nome, mat), L in PEC.items():
        if nome not in LEVE or mat in (FUNDO, PRETO): continue
        for i, (v, n, t, *m) in enumerate(L):
            if len(t) < 60: continue
            v2, t2 = fast_simplification.simplify(v.astype(F), t.astype(np.int32), target_reduction=1 - LEVE[nome], agg=5 if nome in ('ossos', 'lado_geng', 'arvores') else 3); _, j = cKDTree(v).query(v2); L[i] = (v2.astype(float), n[j], t2, *[np.asarray(q)[j] if np.ndim(q) else q for q in m])
def poda(pecas, n=160, livre=5.):   # tira o que nunca aparece: triângulo de onde não sai nenhuma reta livre, por nenhum dos lados
    from embreex import rtcore_scene as rs; from embreex.mesh_construction import TriangleMesh
    k = 0; T_ = []
    for p in pecas: T_.append(p[4] + k); k += len(p[2])
    v = np.vstack([p[2] for p in pecas]); T_ = np.vstack(T_); sc = rs.EmbreeScene(); TriangleMesh(sc, v[T_].astype(np.float32)); A, B, C = v[T_[:, 0]], v[T_[:, 1]], v[T_[:, 2]]; fn = nrm(np.cross(B - A, C - A)); vis = np.zeros(len(T_), bool); r = np.random.default_rng(2)
    for i in range(n):
        j = np.flatnonzero(~vis); w = r.dirichlet((1, 1, 1), len(j)); p = A[j] * w[:, :1] + B[j] * w[:, 1:2] + C[j] * w[:, 2:]; d = nrm(r.normal(size=(len(j), 3))); d[:, 1] = np.where(p[:, 1] < 1.5, np.abs(d[:, 1]), d[:, 1]); s = np.sign(np.einsum('ij,ij->i', d, fn[j]))[:, None]
        h = sc.run((p + fn[j] * s * .004 + d * .002).astype(np.float32), d.astype(np.float32), dists=np.full(len(j), livre, np.float32), query='DISTANCE'); vis[j[h >= livre * .999]] = True
    k = 0; antes = len(T_)
    for p in pecas:
        q = vis[k:k + len(p[4])]; k += len(p[4]); p[4] = p[4][q]; u, inv = np.unique(p[4], return_inverse=True); p[4] = inv.reshape(-1, 3)
        for i in (2, 3, 5, 6, 7, 8): p[i] = p[i][u]
    print('podou', antes - int(vis.sum()), 'de', antes)
if __name__ == '__main__':
    jogo = 'leve' in sys.argv
    if jogo: emagrece()
    acerta(); P = junta_tudo()
    if jogo: poda(P); P = [p for p in P if len(p[4])]
    print('juntou', sum(len(p[4]) for p in P), 'tris', sum(len(p[2]) for p in P), 'vertices', round(time.time() - t0), 's', flush=True); luz(P, int(sys.argv[2]) if len(sys.argv) > 2 else 64)
    for p in sorted(P, key=lambda p: -len(p[4])): print(f'{p[0]:14s} {p[1]:3d} {len(p[4]):7d}')
    grava(sys.argv[1], [dict(nome=p[0], mat=p[1], o='raiz', o2='raiz', v=p[2].astype(F), n=nrm(p[3]), t=p[4], ao=p[9], fi=p[5], qu=p[6], li=p[7], w=p[8]) for p in P], {'raiz': ((0, 0, 0), None)})
