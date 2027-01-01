"""Photos of a building from inside, with the game's own models and textures (MC_ASSETS = extracted client jar): what a player sees at a
place, before the mod is built. python3 tools/structures/foto.py <what> x y z  tx ty tz  out.png   (the eye, what it looks at)"""
import math, os, sys
import numpy as np
import numba as nb
A = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [A, A + '/../mundo', A + '/../arenas']
import mesher
from PIL import Image
LADO = ('west', 'east', 'down', 'up', 'north', 'south')
try: import previa                                        # the models of beds and chests, which the game draws by code
except Exception: pass

_T = {}; _IM = []
def textura(t):
    """Index of a 16x16 picture in the stack."""
    if t not in _T:
        try:
            n, _, p = t.partition('@'); ns, q = mesher._ns(n); im = Image.open(os.path.join(mesher._root(ns), 'textures', q + '.png')).convert('RGBA')
            if p: x, y, w, h = map(int, p.split(',')[:4]); im = im.crop((x, y, x + w, y + h)); im = im.transpose(Image.FLIP_TOP_BOTTOM) if p.endswith('v') else im
            else: im = im.crop((0, 0, im.width, im.width))
            a = np.asarray(im.resize((16, 16), 0), np.float32)
        except Exception: a = np.full((16, 16, 4), 255, np.float32); a[..., 1] = 0
        _T[t] = len(_IM); _IM.append(a)
    return _T[t]

def caixas(s):
    """Boxes of a block: x0 y0 z0 x1 y1 z1, a picture for each side (-1 = none) and its piece; turned as the blockstate says. Tilted parts stay straight."""
    o = []; nome = mesher.split_state(s)[0]
    if nome in ('air', 'light', 'barrier', 'structure_void', 'cave_air'): return o
    if nome == 'water': t = textura('minecraft:block/blue_stained_glass'); return [([0, 0, 0, 1, .88, 1], [t] * 6, [[0, 0, 16, 16]] * 6, 1)]
    for ref, rx, ry, _ in mesher.variants(s):
        tex, els, _ = mesher.model(ref)
        for e in els or []:
            f, t = np.array(e['from'], float) / 16 - .5, np.array(e['to'], float) / 16 - .5; F = [-1] * 6; U = [[0, 0, 16, 16]] * 6
            for i, l in enumerate(LADO):
                q = e['faces'].get(l)
                if not q: continue
                r = mesher.resolve_tex(tex, q['texture'])
                if r: F[i] = textura(r); U[i] = q.get('uv') or ([e['from'][0], e['from'][2], e['to'][0], e['to'][2]] if i in (2, 3) else [e['from'][2 if i < 2 else 0], 16 - e['to'][1], e['to'][2 if i < 2 else 0], 16 - e['from'][1]])
            for _ in range(rx // 90): f, t = np.array([f[0], f[2], -f[1]]), np.array([t[0], t[2], -t[1]]); F = [F[0], F[1], F[5], F[4], F[2], F[3]]; U = [U[0], U[1], U[5], U[4], U[2], U[3]]
            for _ in range(ry // 90): f, t = np.array([-f[2], f[1], f[0]]), np.array([-t[2], t[1], t[0]]); F = [F[5], F[4], F[2], F[3], F[0], F[1]]; U = [U[5], U[4], U[2], U[3], U[0], U[1]]
            o.append(([*(np.minimum(f, t) + .5), *(np.maximum(f, t) + .5)], F, U, int('folhas' in s or 'leaves' in s or nome in ('grass_block', 'short_grass', 'fern')) * 2))
    return o or [([0, 0, 0, 1, 1, 1], [textura('?')] * 6, [[0, 0, 16, 16]] * 6, 0)]

@nb.njit(parallel=True, cache=True)
def traca(W, H, O, R, G, IX, N, B, F, U, M, T, S2):
    im = np.zeros((H, W, 3), np.float32); dep = np.zeros((H, W), np.float32)
    def dummy(): return 0
    for v in nb.prange(H):
        for u in range(W):
            d = R[v, u]; x, y, z = O; cor = np.zeros(3); a = 1.; ceu = np.array([70., 150., 232.]) if d[1] > -.02 else np.array([104., 150., 80.])
            i, j, k = int(math.floor(x)), int(math.floor(y)), int(math.floor(z)); q = np.empty(3); dt = np.empty(3); st = np.empty(3, np.int64); p = np.array([i, j, k])
            for c in range(3): st[c] = 1 if d[c] > 0 else -1; dt[c] = abs(1 / d[c]); q[c] = ((p[c] + (d[c] > 0)) - O[c]) / d[c]
            for _ in range(260):
                dentro = True
                for c in range(3): dentro &= 0 <= p[c] < G.shape[c]
                if not dentro: break
                g = G[p[0], p[1], p[2]]
                if g:
                    usado = -1.
                    for camada in range(8):                                   # the boxes of the cell, nearest first
                        bt = 1e9; bb = -1; bf = 0
                        for n in range(IX[g], IX[g] + N[g]):
                            t0, t1, f0 = -1e9, 1e9, 0
                            for c in range(3):
                                ta, tb = (p[c] + B[n, c] - O[c]) / d[c], (p[c] + B[n, c + 3] - O[c]) / d[c]; fa = c * 2
                                if ta > tb: ta, tb = tb, ta; fa += 1
                                if ta > t0: t0 = ta; f0 = fa
                                t1 = min(t1, tb)
                            if t0 <= t1 + 1e-9 and t0 > max(usado, .05) and t0 < bt and F[n, f0] >= 0: bt = t0; bb = n; bf = f0
                        if bb < 0: break
                        usado = bt; h = O + d * bt - p; c = bf // 2; lo, hi = B[bb, :3], B[bb, 3:]; e = (h - lo) / np.maximum(hi - lo, 1e-6)
                        s, t = (e[2], 1 - e[1]) if c == 0 else (e[0], e[2]) if c == 1 else (e[0], 1 - e[1]); w = U[bb, bf]; px = T[F[bb, bf], min(15, max(0, int(w[1] + (w[3] - w[1]) * t - 1e-4))), min(15, max(0, int(w[0] + (w[2] - w[0]) * s - 1e-4)))]
                        if px[3] < 20: continue
                        som = (.68, .68, .5, 1., .84, .84)[bf]; al = px[3] / 255; lc = 1.
                        oc = 0; qx = p + np.array([0, 0, 0]); qx[c] += 1 if bf % 2 else -1                 # corners darker, so shapes read
                        for du in (-1, 0, 1):
                            for dv in (-1, 0, 1):
                                r = qx.copy(); c1, c2 = (c + 1) % 3, (c + 2) % 3; r[c1] += du; r[c2] += dv; m = True
                                for c3 in range(3): m &= 0 <= r[c3] < G.shape[c3]
                                if m and (du or dv) and S2[r[0], r[1], r[2]]: pd = max((h[c1] if du > 0 else 1 - h[c1]) if du else 1., (h[c1] * 0 + 1) * 0); pe = ((h[c2] if dv > 0 else 1 - h[c2]) if dv else 1.); oc += (pd * pe) ** 2 * (.16 if du and dv else .26)
                        lc = max(.35, 1 - oc)
                        for c3 in range(3):
                            tin = (.48, .74, .36)[c3] if M[bb] == 2 and abs(px[0] - px[1]) < 14 else 1.
                            cor[c3] += a * al * px[c3] * som * lc * tin
                        a *= 1 - al
                        if dep[v, u] == 0: dep[v, u] = bt
                        if a < .03: break
                if a < .03: break
                c = 0 if q[0] < q[1] and q[0] < q[2] else 1 if q[1] < q[2] else 2; p[c] += st[c]; q[c] += dt[c]
            im[v, u] = cor + a * ceu
    return im

def foto(b, olho, alvo, path, w=640, h=400, fov=80, raio=70):
    """b: blocks; olho, alvo: points. Only what is within raio is drawn."""
    o = np.array(olho, float); al = np.array(alvo, float); ks = [k for k in b if max(abs(k[i] - o[i]) for i in range(3)) < raio]; lo = np.minimum(np.array(ks).min(0), np.floor(o).astype(int)) - 1; hi = np.maximum(np.array(ks).max(0), np.floor(o).astype(int)) + 2
    G = np.zeros(hi - lo, np.int32); S2 = np.zeros(hi - lo, np.bool_); pal = {}; ix, n, B, F, U, M = [0], [0], [], [], [], []
    for k in ks:
        s = b[k]
        if s not in pal:
            c = caixas(s) if s and 'miolo' not in s else []
            if not c: pal[s] = (0, False)
            else: ix.append(len(B)); n.append(len(c)); pal[s] = (len(ix) - 1, mesher.is_full(s)); [(B.append(q[0]), F.append(q[1]), U.append(q[2]), M.append(q[3])) for q in c]
        g = pal[s]; i = tuple(np.array(k) - lo); G[i] = g[0]; S2[i] = g[1]
    f = al - o; f /= np.linalg.norm(f); r = np.cross(f, [0, 1, 0]); r = r / np.linalg.norm(r) if np.linalg.norm(r) > 1e-4 else np.array([1., 0, 0]); u = np.cross(r, f); t = math.tan(math.radians(fov / 2)); y, x = np.mgrid[:h, :w]
    R = f + ((x + .5) / w * 2 - 1)[..., None] * t * w / h * r + (1 - (y + .5) / h * 2)[..., None] * t * u; R = R / np.linalg.norm(R, axis=-1, keepdims=True) + 1.37e-6
    im = traca(w, h, o - lo, R, G, np.array(ix), np.array(n), np.array(B, float), np.array(F), np.array(U, float), np.array(M), np.array(_IM), S2); Image.fromarray(np.clip(im * 1.12, 0, 255).astype(np.uint8)).save(path)

def achado(b, q, path):
    """The photo of a finding of confere_casa.py."""
    import confere_casa as C
    p = np.array(q[1]) + .5
    if q[3]: o = np.array(q[3]) + [.5, .62, .5]
    else:                                                 # a free spot 2 to 4 blocks away that sees it
        ok = [(abs(math.dist((x, y, z), q[1]) - 3.6), x, y, z) for x in range(q[1][0] - 5, q[1][0] + 6) for z in range(q[1][2] - 5, q[1][2] + 6) for y in range(q[1][1], q[1][1] + 4) if all(C.ve(b.get(tuple(np.floor(p + (np.array([x, y, z]) + .5 - p) * t).astype(int)))) or i == 0 for i, t in enumerate(np.linspace(0, 1, 9))) and math.dist((x, y, z), q[1]) > 2]
        o = np.array(min(ok)[1:]) + .5 if ok else p + [2.6, 2.2, 2.6]
    foto(b, o, p + 1e-3, path)

if __name__ == '__main__':
    import confere_casa as C
    n = [float(x) for x in sys.argv[2:8]]; foto(C.carrega(sys.argv[1]), n[:3], n[3:], sys.argv[8], 960, 600)
