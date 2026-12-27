"""Escultura em volume: formas (SDF) somadas com solda macia, viradas em malha, com sombra de fresta, quina e linha gravadas por vértice.
Tudo em arrays do numpy: uma forma é uma função f(x, y, z) -> distância. Frente em +Z, Y pra cima."""
import numpy as np, struct, gzip, json
from skimage.measure import marching_cubes
import fast_simplification

F = np.float32
def cl(x, a=0., b=1.): return np.minimum(np.maximum(x, a), b)
def ss(a, b, x):
    t = cl((x - a) / (b - a)); return t * t * (3 - 2 * t)
def V(*a): return np.array(a, float)
def nz(v): v = np.asarray(v, float); return v / (np.linalg.norm(v) + 1e-12)
def smin(a, b, k):
    if k <= 0: return np.minimum(a, b)
    h = np.maximum(k - np.abs(a - b), 0) / k; return np.minimum(a, b) - h * h * k * .25
def smax(a, b, k): return -smin(-a, -b, k)
def une(fs, k=0.):
    def f(x, y, z):
        d = fs[0](x, y, z)
        for g in fs[1:]: d = smin(d, g(x, y, z), k)
        return d
    return f
def tira(f, g, k=0.): return lambda x, y, z: smax(f(x, y, z), -g(x, y, z), k)
def junta(f, g, k=0.): return lambda x, y, z: smin(f(x, y, z), g(x, y, z), k)
def corta(f, g, k=0.): return lambda x, y, z: smax(f(x, y, z), g(x, y, z), k)
def esp(f): return lambda x, y, z: f(np.abs(x), y, z)          # espelho no x
def move(f, c, R=None, s=1.):
    """põe a forma no lugar: R (3x3, colunas = eixos da forma), escala s, centro c"""
    c = V(*c); R = np.eye(3) if R is None else np.asarray(R, float)
    def g(x, y, z):
        X, Y, Z = x - c[0], y - c[1], z - c[2]
        return f((X * R[0, 0] + Y * R[1, 0] + Z * R[2, 0]) / s, (X * R[0, 1] + Y * R[1, 1] + Z * R[2, 1]) / s, (X * R[0, 2] + Y * R[1, 2] + Z * R[2, 2]) / s) * s
    return g
def rx(a): a = np.radians(a); c, s = np.cos(a), np.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def ry(a): a = np.radians(a); c, s = np.cos(a), np.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def rz(a): a = np.radians(a); c, s = np.cos(a), np.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])

# ---------- formas ----------
def elip(c, r, R=None):
    a, b, d = r; m = min(r)
    def f(x, y, z):
        q = np.sqrt((x / a) ** 2 + (y / b) ** 2 + (z / d) ** 2); g = np.sqrt((x / a / a) ** 2 + (y / b / b) ** 2 + (z / d / d) ** 2)
        return np.where(q < 1e-4, -m, q * (q - 1) / np.maximum(g, 1e-6))
    return move(f, c, R)
def caixa(c, h, r=.02, R=None):
    hx, hy, hz = h[0] - r, h[1] - r, h[2] - r
    def f(x, y, z):
        a, b, d = np.abs(x) - hx, np.abs(y) - hy, np.abs(z) - hz
        return np.sqrt(np.maximum(a, 0) ** 2 + np.maximum(b, 0) ** 2 + np.maximum(d, 0) ** 2) + np.minimum(np.maximum(a, np.maximum(b, d)), 0) - r
    return move(f, c, R)
def membro(A, B, r, sz=1., u=(1, 0, 0), sx=1.):
    """trecho com raio r(t) (função ou (r0, r1)), seção oval sx por sz; u = direção do lado"""
    A, B = V(*A), V(*B); L = np.linalg.norm(B - A); d = (B - A) / L; u = V(*u); u = nz(u - d * u.dot(d)); w = np.cross(d, u)
    if not callable(r): r0, r1 = r if isinstance(r, (tuple, list)) else (r, r); r = lambda t: r0 + (r1 - r0) * t
    def f(x, y, z):
        X, Y, Z = x - A[0], y - A[1], z - A[2]; h = X * d[0] + Y * d[1] + Z * d[2]; t = cl(h / L); R = r(t); e = h - t * L
        a = (X * u[0] + Y * u[1] + Z * u[2]) / sx; b = (X * w[0] + Y * w[1] + Z * w[2]) / sz
        return (np.sqrt(a * a + b * b + e * e) - R) * min(1., sx, sz)
    return f
def bez(a, b, c, n):
    t = np.linspace(0, 1, n)[:, None]; return (1 - t) ** 2 * V(*a) + 2 * t * (1 - t) * V(*b) + t * t * V(*c)
def cat(P, n):
    P = np.array(P, float); Q = np.vstack([2 * P[0] - P[1], P, 2 * P[-1] - P[-2]]); o = []
    for t in np.linspace(0, len(P) - 1, n):
        i = min(int(t), len(P) - 2); f = t - i; a, b, c, d = Q[i:i + 4]; o.append(.5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f ** 3))
    return np.array(o)
def fita(P, R, ch=1., lado=None, n=0):
    """tubo por uma linha de pontos: R raio por ponto; ch < 1 achata; lado = pra onde fica a largura"""
    P = np.asarray(P, float); m = len(P); R = np.asarray(R, float) if np.ndim(R) else np.full(m, R)
    if callable(R): pass
    D = P[1:] - P[:-1]; L2 = (D * D).sum(1) + 1e-12; dn = D / np.sqrt(L2)[:, None]
    if lado is not None:
        u = np.asarray(lado, float); u = np.broadcast_to(u, D.shape); u = u - dn * (u * dn).sum(1)[:, None]; u = u / (np.linalg.norm(u, axis=1)[:, None] + 1e-9); w = np.cross(dn, u)
    lo, hi = P.min(0) - R.max() * 1.6, P.max(0) + R.max() * 1.6
    def f(x, y, z):
        # longe da caixa, a distância até ela já serve
        bx = np.maximum(np.maximum(lo[0] - x, x - hi[0]), 0); by = np.maximum(np.maximum(lo[1] - y, y - hi[1]), 0); bz = np.maximum(np.maximum(lo[2] - z, z - hi[2]), 0)
        far = np.sqrt(bx * bx + by * by + bz * bz); o = far + R.max() * .6; k = far < .3
        if not k.any(): return o
        X, Y, Z = x[k], y[k], z[k]; b = np.full(X.shape, 9., F)
        for i in range(m - 1):
            a0, a1, a2 = X - P[i, 0], Y - P[i, 1], Z - P[i, 2]; t = cl((a0 * D[i, 0] + a1 * D[i, 1] + a2 * D[i, 2]) / L2[i]); q0, q1, q2 = a0 - D[i, 0] * t, a1 - D[i, 1] * t, a2 - D[i, 2] * t; r = R[i] + (R[i + 1] - R[i]) * t
            if lado is None: d = np.sqrt(q0 * q0 + q1 * q1 + q2 * q2) - r
            else:
                e = q0 * dn[i, 0] + q1 * dn[i, 1] + q2 * dn[i, 2]; p = q0 * u[i, 0] + q1 * u[i, 1] + q2 * u[i, 2]; s = (q0 * w[i, 0] + q1 * w[i, 1] + q2 * w[i, 2]) / ch
                d = (np.sqrt(e * e + p * p + s * s) - r) * min(1., ch)
            b = np.minimum(b, d)
        o = o.copy(); o[k] = b; return o
    return f
def chifre(a, b, c, r, r1=.012, pot=1., **k):
    n = 9; t = np.linspace(0, 1, n); return fita(bez(a, b, c, n), r * (1 - t) ** pot + r1, **k)
def poli(pts):
    """distância até um polígono no plano (com sinal)"""
    P = np.array(pts, float); Q = np.roll(P, -1, 0)
    def f(x, y):
        d = np.full(np.shape(x), 1e9, F); s = np.ones(np.shape(x), F)
        for (ax, ay), (bx, by) in zip(P, Q):
            ex, ey = bx - ax, by - ay; wx, wy = x - ax, y - ay; t = cl((wx * ex + wy * ey) / (ex * ex + ey * ey + 1e-12)); d = np.minimum(d, (wx - ex * t) ** 2 + (wy - ey * t) ** 2)
            c1, c2, c3 = y >= ay, y < by, ex * wy > ey * wx; s = np.where((c1 & c2 & c3) | (~c1 & ~c2 & ~c3), -s, s)
        return s * np.sqrt(d)
    return f
def placa(pts, fz, e, r=.02):
    """chapa: contorno pts no plano xy, assentada na superfície z = fz(x, y), meia espessura e, quina r"""
    p = poli(pts)
    def f(x, y, z):
        a = p(x, y) + r; b = (np.abs(z - fz(x, y)) - e + r) * .8
        return np.sqrt(np.maximum(a, 0) ** 2 + np.maximum(b, 0) ** 2) + np.minimum(np.maximum(a, b), 0) - r
    return f

# ---------- ruído (dobras, casca) ----------
_rng = np.random.default_rng(11); _PG = _rng.normal(size=(512, 3)).astype(F); _PG /= np.linalg.norm(_PG, axis=1)[:, None]; _PP = np.concatenate([_rng.permutation(512)] * 2)
def ruido(x, y, z):
    xi, yi, zi = np.floor(x).astype(np.int64), np.floor(y).astype(np.int64), np.floor(z).astype(np.int64); fx, fy, fz = x - xi, y - yi, z - zi; u, v, w = [t * t * t * (t * (t * 6 - 15) + 10) for t in (fx, fy, fz)]
    def g(i, j, k): h = _PG[_PP[(_PP[(_PP[(xi + i) & 511] + yi + j) & 511] + zi + k) & 511]]; return h[..., 0] * (fx - i) + h[..., 1] * (fy - j) + h[..., 2] * (fz - k)
    m = lambda a, b, t: a + (b - a) * t
    return m(m(m(g(0, 0, 0), g(1, 0, 0), u), m(g(0, 1, 0), g(1, 1, 0), u), v), m(m(g(0, 0, 1), g(1, 0, 1), u), m(g(0, 1, 1), g(1, 1, 1), u), v), w) * 1.6

# ---------- malha ----------
def malha(f, box, c, tris=None):
    """superfície f = 0 dentro da caixa, célula c; só calcula perto da superfície"""
    lo = V(*box[:3]); n = np.maximum(np.ceil((V(*box[3:]) - lo) / c).astype(int), 2); B = 8; nb = n // B + 1; N = nb * B
    ax = [(lo[i] + (np.arange(nb[i]) + .5) * B * c).astype(F) for i in range(3)]; X, Y, Z = np.meshgrid(*ax, indexing='ij'); d0 = f(X.ravel(), Y.ravel(), Z.ravel()).reshape(nb)
    G = np.repeat(np.repeat(np.repeat(np.where(d0 > 0, 1., -1.).astype(F) * c * 2, B, 0), B, 1), B, 2)
    perto = np.argwhere(np.abs(d0) < B * c * 1.15); o = np.arange(B)
    for q in range(0, len(perto), 1500):
        b = perto[q:q + 1500]; I = (b[:, None, :] * B + np.stack(np.meshgrid(o, o, o, indexing='ij'), -1).reshape(1, -1, 3)).reshape(-1, 3); P = (lo + I * c).astype(F); G[I[:, 0], I[:, 1], I[:, 2]] = f(P[:, 0], P[:, 1], P[:, 2])
    if G.min() >= 0 or G.max() <= 0: raise ValueError('forma fora da caixa')
    G = np.pad(G, 1, constant_values=c * 2); v, t, _, _ = marching_cubes(G, 0.); v = lo + (v - 1) * c; t = t[:, ::-1]
    if tris and len(t) > tris: v, t = fast_simplification.simplify(v.astype(F), t.astype(np.int32), target_reduction=1 - tris / len(t), agg=4)
    a, b, d = v[t[:, 0]], v[t[:, 1]], v[t[:, 2]]; ar = np.linalg.norm(np.cross(b - a, d - a), axis=1); t = t[ar > 1e-9]
    # encosta de novo na superfície
    v = v.astype(F)
    for _ in range(2):
        nn, dd = normal(f, v, c * .5, True); st = np.clip(dd, -c, c); v = (v - nn * st[:, None]).astype(F)
    # sentido dos triângulos
    nn = normal(f, v, c * .5); a, b, d = v[t[:, 0]], v[t[:, 1]], v[t[:, 2]]
    if (np.einsum('ij,ij->i', np.cross(b - a, d - a), nn[t[:, 0]])).sum() < 0: t = t[:, ::-1]
    return v, t
def normal(f, v, h, comd=False):
    x, y, z = v[:, 0], v[:, 1], v[:, 2]; k = np.array([[1, -1, -1], [-1, -1, 1], [-1, 1, -1], [1, 1, 1]], F); g = np.zeros_like(v, dtype=float)
    for e in k: g += e * f(x + e[0] * h, y + e[1] * h, z + e[2] * h)[:, None]
    n = g / (np.linalg.norm(g, axis=1)[:, None] + 1e-12); n = n.astype(F)
    return (n, f(x, y, z)) if comd else n

class Obra:
    """as peças de um modelo. Cada uma: forma, caixa, célula, material, ossos (a, b, peso(x,y,z)), linha(x,y,z) = distância até o risco"""
    def __init__(s, k=1.): s.p = []; s.cr = []; s.k = k   # k = tamanho do modelo: até onde a sombra de fresta enxerga
    def add(s, nome, f, box, c, tris, mat=0, osso='raiz', osso2=None, peso=None, linha=None, sombra=True, h=None):
        s.p.append(dict(nome=nome, f=f, box=box, c=c, tris=tris, mat=mat, o=osso, o2=osso2 or osso, w=peso, li=linha, som=sombra, h=h))
    def crua(s, nome, v, t, n, mat, osso='raiz', osso2=None, w=None, uv=None, li=None, luz=None):
        """malha já pronta (penas)"""
        s.cr.append(dict(nome=nome, v=np.asarray(v, F), t=np.asarray(t), n=np.asarray(n, F), mat=mat, o=osso, o2=osso2 or osso, w=w, uv=uv, li=li, ao=luz))
    def cena(s, v, d0=9.):
        d0 = max(d0, s.k * 2); d = np.full(len(v), d0, F)
        for q in s.p:
            if not q['som']: continue
            b = q['box']; m = .9 * s.k; k = np.all((v > V(*b[:3]) - m) & (v < V(*b[3:]) + m), axis=1)
            if k.any(): u = v[k]; d[k] = np.minimum(d[k], q['f'](u[:, 0], u[:, 1], u[:, 2]))
        return d
    def faz(s, so=None, esc=1., log=True):
        out = []
        import time
        for q in s.p:
            if so and q['nome'] not in so: continue
            t0 = time.time(); f = q['f']
            try: v, t = malha(f, q['box'], q['c'] * esc, q['tris'])
            except ValueError as e: print('!!', q['nome'], e); continue
            
            if 'tampas' in q:   # pedaço de uma forma maior: tira as tampas do corte, que virariam riscos de contorno
                tp = np.zeros(len(t), bool)
                for zz in q['tampas']: tp |= (np.abs(v[t][:, :, q.get('eixo', 2)] - zz) < q['c'] * .25).all(1)
                t = t[~tp]; us, iv = np.unique(t, return_inverse=True); v = v[us]; t = iv.reshape(-1, 3)
            h = q['h'] or q['c'] * 1.2; f = q.get('liso') or f; n = normal(f, v, h * .6)   # liso = a forma inteira, quando a peça é um pedaço cortado dela
            # luz que entra: aberta (1) ou fresta (0), em duas escalas
            ab = np.zeros(len(v), F); wt = 0
            for hh in np.array((.10, .22, .45, .8)) * s.k: ab += np.minimum(s.cena((v + n * hh).astype(F)), hh) / hh; wt += 1
            fi = np.zeros(len(v), F)
            for hh in (h, h * 2.2): fi += np.clip(f(*(v + n * hh).T) / hh, 0, 1) / 2
            # quina: a média em volta é maior que no meio
            m = np.zeros(len(v), F)
            for e in np.vstack([np.eye(3), -np.eye(3)]): m += f(*(v + (e * h * 1.6).astype(F)).T)
            q1 = np.clip(m / 6 / (h * 1.6) * 2.6, -1, 1)
            li = np.ones(len(v), F) if q['li'] is None else np.clip(q['li'](*v.T), 0, 1)
            w = np.zeros(len(v), F) if q['w'] is None else np.clip(q['w'](*v.T), 0, 1).astype(F)
            out.append(dict(nome=q['nome'], mat=q['mat'], o=q['o'], o2=q['o2'], v=v, n=n, t=t, ao=np.clip(ab / wt, 0, 1), fi=np.clip(fi, 0, 1), qu=q1 * .5 + .5, li=li, w=w))
            if log: print(f"{q['nome']:14s} {len(t):6d} tris {time.time() - t0:5.1f}s", flush=True)
        for q in s.cr:
            if so and q['nome'] not in so: continue
            N = len(q['v']); z = np.zeros(N, F); uv = q['uv'] if q['uv'] is not None else np.zeros((N, 2), F)
            ao = q['ao']
            if ao is None:
                ao = np.zeros(N, F)
                for hh in np.array((.15, .4, .8)) * s.k: ao += np.minimum(s.cena((q['v'] + q['n'] * hh).astype(F)), hh) / hh / 3
            out.append(dict(nome=q['nome'], mat=q['mat'], o=q['o'], o2=q['o2'], v=q['v'], n=q['n'], t=q['t'], ao=np.clip(ao, 0, 1), fi=uv[:, 0], qu=uv[:, 1], li=z + 1 if q['li'] is None else q['li'], w=z if q['w'] is None else q['w']))
            if log: print(f"{q['nome']:14s} {len(q['t']):6d} tris")
        return out

def grava(caminho, pecas, ossos, gira=False):
    """ESC1 (big-endian, gzip): int n ossos {utf nome, int pai, 3f}; int n peças {utf nome, int mat, a, b, 3f centro, int nv, nv * (3f pos, 3 bytes normal, 6 bytes ao fina quina linha peso 0), int ni, ni ints}"""
    b = bytearray(); I = lambda x: b.extend(struct.pack('>i', x)); S = lambda s: b.extend(struct.pack('>H', len(s.encode())) + s.encode()); N = list(ossos); b += b'ESC1'; I(len(N))
    g = np.array([-1, 1, -1], F) if gira else np.ones(3, F)
    for k in N: p, pai = ossos[k]; S(k); I(N.index(pai) if pai else -1); b.extend(struct.pack('>3f', *(V(*p) * g)))
    I(len(pecas)); T = 0
    for q in pecas:
        v = q['v'] * g; n = q['n'] * g; S(q['nome']); I(q['mat']); I(N.index(q['o'])); I(N.index(q['o2'])); b.extend(struct.pack('>3f', *v.mean(0))); I(len(v))
        a = np.zeros(len(v), dtype=np.dtype([('p', '>f4', 3), ('n', 'i1', 3), ('c', 'u1', 6)])); a['p'] = v; a['n'] = np.round(n * 127)
        for i, k in enumerate(('ao', 'fi', 'qu', 'li', 'w')): a['c'][:, i] = np.round(np.clip(q[k], 0, 1) * 255)
        b.extend(a.tobytes()); I(q['t'].size); b.extend(q['t'].astype('>i4').tobytes()); T += len(q['t'])
    open(caminho, 'wb').write(gzip.compress(bytes(b), 9)); print('total', T, 'tris', len(pecas), 'pecas'); return T
