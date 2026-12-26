# Kaisel novo: malha, esqueleto e pesos. Coordenadas do mod (x lado, y cima, z frente); vira Blender so no fim.
# Medidas tiradas da arte oficial (anime e manhwa); costas e lado de baixo da asa sao deduzidos.
import bpy, bmesh, math, json, struct, sys
import numpy as np
from mathutils import Vector, Matrix
from mathutils.bvhtree import BVHTree
D = 'S:/Souls/kaisel-3d-demo/'
V = lambda *a: np.array(a, float)
toB = lambda p: (p[0], -p[2], p[1])
frB = lambda p: (p[0], p[2], -p[1])
def ss(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)

# ---------------- ossos ----------------
SP = [ # espinha da cabeca ao rabo: nome, y, z, rx, ry
 ('cab', 10.05, 4.55, .25, .25), ('pes6', 10.30, 3.85, .27, .29), ('pes5', 10.05, 3.10, .31, .33), ('pes4', 9.30, 2.62, .36, .38), ('pes3', 8.40, 2.48, .42, .44),
 ('pes2', 7.50, 2.42, .52, .54), ('pes1', 6.70, 2.00, .72, .74), ('peito', 6.00, .95, 1.08, 1.06), ('barr', 5.42, -.35, .84, .86), ('pelve', 5.05, -1.45, .68, .70),
 ('cau1', 4.85, -2.6, .56, .56), ('cau2', 4.72, -3.8, .46, .46), ('cau3', 4.62, -5.1, .38, .38), ('cau4', 4.58, -6.4, .31, .31), ('cau5', 4.60, -7.7, .245, .245), ('cau6', 4.70, -9.0, .185, .185), ('cau7', 4.86, -10.3, .125, .125), ('cau8', 5.06, -11.6, .07, .07), ('fim', 5.3, -12.9, .02, .02)]
OSSO = {}
def osso(n, p, pai=None): OSSO[n] = (V(*p), pai)
osso('pelve', (0, 5.05, -1.45)); osso('barr', (0, 5.42, -.35), 'pelve'); osso('peito', (0, 6.0, .6), 'barr')
for i in range(1, 7):
    s = next(q for q in SP if q[0] == f'pes{i}'); osso(s[0], (0, s[1], s[2]), 'peito' if i == 1 else f'pes{i-1}')
osso('cab', (0, 10.05, 4.55), 'pes6'); osso('boca', (0, 9.90, 4.55), 'cab')
for i in range(1, 9):
    s = next(q for q in SP if q[0] == f'cau{i}'); osso(s[0], (0, s[1], s[2]), 'pelve' if i == 1 else f'cau{i-1}')
OM, CO, PU = V(.85, 6.35, 1.05), V(3.35, 6.62, .35), V(4.75, 6.95, 3.25)
T1, T2, T3, RZ = V(12.0, 6.35, -1.5), V(8.0, 6.1, -3.5), V(4.55, 5.95, -3.7), V(.45, 5.0, -2.7)
HI, JO, TO, PE = V(.74, 4.85, -1.35), V(1.20, 3.05, -.15), V(1.14, 1.55, -1.45), V(1.12, .40, -1.0)
for l, s in (('E', 1), ('D', -1)):
    m = lambda p: (p[0] * s, p[1], p[2])
    osso('ala' + l, m(OM), 'peito'); osso('alb' + l, m(CO), 'ala' + l); osso('alc' + l, m(PU), 'alb' + l)
    osso('da' + l, m(PU), 'alc' + l); osso('db' + l, m(PU), 'alc' + l); osso('dc' + l, m(CO), 'alb' + l)
    osso('cox' + l, m(HI), 'pelve'); osso('can' + l, m(JO), 'cox' + l); osso('tar' + l, m(TO), 'can' + l); osso('pe' + l, m(PE), 'tar' + l)
BN = list(OSSO); BI = {n: i for i, n in enumerate(BN)}

# ---------------- ferramentas de malha ----------------
class M:
    def __init__(s): s.v, s.f = [], []
    def add(s, v, f): o = len(s.v); s.v += [tuple(p) for p in v]; s.f += [tuple(i + o for i in q) for q in f]; return s
def catmull(P, n):
    P = np.array(P, float); Q = np.vstack([2 * P[0] - P[1], P, 2 * P[-1] - P[-2]]); out = []
    for t in np.linspace(0, len(P) - 1, n):
        i = min(int(t), len(P) - 2); f = t - i; a, b, c, d = Q[i:i + 4]
        out.append(.5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f ** 3))
    return np.array(out)
def tubo(C, R, lados=16, up=(0, 1, 0), pot=2.0):
    # C centros, R (rx, ry) por centro
    C = np.array(C, float); T = np.gradient(C, axis=0); T /= np.linalg.norm(T, axis=1)[:, None]; v = []; up = V(*up); n = len(C); prev = None
    for i in range(n):
        x = np.cross(up, T[i]) if prev is None else prev - T[i] * np.dot(prev, T[i]); x /= np.linalg.norm(x) + 1e-9; prev = x; y = np.cross(T[i], x)
        for k in range(lados):
            a = 2 * math.pi * k / lados; ca, sa = math.cos(a), math.sin(a); q = (abs(ca) ** pot + abs(sa) ** pot) ** (-1 / pot); v.append(C[i] + x * ca * q * R[i][0] + y * sa * q * R[i][1])
    f = [(i * lados + k, i * lados + (k + 1) % lados, (i + 1) * lados + (k + 1) % lados, (i + 1) * lados + k) for i in range(n - 1) for k in range(lados)]
    v += [C[0], C[-1]]; a, b = len(v) - 2, len(v) - 1
    f += [(a, (k + 1) % lados, k) for k in range(lados)] + [(b, (n - 1) * lados + k, (n - 1) * lados + (k + 1) % lados) for k in range(lados)]
    return v, f
def bez(a, m, b, n): t = np.linspace(0, 1, n)[:, None]; return (1 - t) ** 2 * V(*a) + 2 * t * (1 - t) * V(*m) + t * t * V(*b)
def chifre(a, m, b, r, n=9, lados=8, fim=.012, anel=0, ch=1.0):
    C = bez(a, m, b, n); t = np.linspace(0, 1, n); R = r * (1 - t) ** .85 + fim
    if anel: R = R * (1 + anel * (np.arange(n) % 2))
    return tubo(C, [(q, q * ch) for q in R], lados, up=(.3, .2, .9))
def elip(c, r, rot=None):
    bm = bmesh.new(); bmesh.ops.create_icosphere(bm, subdivisions=3, radius=1); P = [V(*v.co) * V(*r) for v in bm.verts]
    if rot is not None: P = [rot @ p for p in P]
    F = [tuple(v.index for v in f.verts) for f in bm.faces]; bm.free(); return [p + V(*c) for p in P], F
def esp(vf, lado=True):  # espelha em x
    v, f = vf; return [(-p[0], p[1], p[2]) for p in v], [tuple(reversed(q)) for q in f]
def rx(a): c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def objeto(m, nome):
    me = bpy.data.meshes.new(nome); me.from_pydata([toB(p) for p in m.v], [], m.f); me.update(); o = bpy.data.objects.new(nome, me); bpy.context.scene.collection.objects.link(o); return o
def aplica(o):
    bpy.context.view_layer.update(); dg = bpy.context.evaluated_depsgraph_get(); me = bpy.data.meshes.new_from_object(o.evaluated_get(dg)); o.modifiers.clear(); o.data = me; return o
def funde(m, nome, voxel, suave, tris, corta=None):
    o = objeto(m, nome); bm = bmesh.new(); bm.from_mesh(o.data); bmesh.ops.recalc_face_normals(bm, faces=bm.faces); bm.to_mesh(o.data); bm.free()
    r = o.modifiers.new('r', 'REMESH'); r.mode = 'VOXEL'; r.voxel_size = voxel; r.use_smooth_shade = True; aplica(o)
    if corta:
        c = objeto(corta, 'corte'); b = o.modifiers.new('b', 'BOOLEAN'); b.operation = 'DIFFERENCE'; b.object = c; b.solver = 'EXACT'; aplica(o); bpy.data.objects.remove(c)
    s = o.modifiers.new('s', 'CORRECTIVE_SMOOTH') if False else o.modifiers.new('s', 'SMOOTH'); s.factor = .5; s.iterations = suave; aplica(o)
    n = sum(len(p.vertices) - 2 for p in o.data.polygons)
    if tris and n > tris: d = o.modifiers.new('d', 'DECIMATE'); d.ratio = tris / n; d.use_symmetry = True; d.symmetry_axis = 'X'; aplica(o)
    return o

# ---------------- corpo ----------------
esY = [(s[1], s[2]) for s in SP]; NS = 150
C0 = catmull([(0, y, z) for y, z in esY], NS); R0 = catmull([(s[3], s[4], 0) for s in SP], NS)[:, :2]; R0 = np.maximum(R0, .015)
ARC = np.concatenate([[0], np.cumsum(np.linalg.norm(np.diff(C0, axis=0), axis=1))]); US = np.linspace(0, len(SP) - 1, NS)
corpo = M().add(*tubo(C0, R0, 28, up=(0, 1, 0) if False else (0, .3, 1)))
def braco(a, b, prof, n=14, dobra=(0, 0, 0)):
    a, b = V(*a), V(*b); t = np.linspace(0, 1, n); C = a + (b - a) * t[:, None] + V(*dobra) * np.sin(np.pi * t)[:, None]; return tubo(C, [(prof(q), prof(q)) for q in t], 14, up=(.1, .2, 1))
g = lambda x, c, w: math.exp(-((x - c) / w) ** 2)
P2 = [braco(OM + V(-.35, -.1, 0), CO, lambda t: .50 - .20 * t + .10 * g(t, .32, .2)), braco(CO, PU, lambda t: .30 - .10 * t + .09 * g(t, .28, .2)),
      braco(HI, JO, lambda t: .74 - .36 * t + .10 * g(t, .3, .25)), braco(JO, TO, lambda t: .37 - .17 * t + .10 * g(t, .3, .2), dobra=(0, 0, -.08)), braco(TO, PE, lambda t: .21 + .03 * t),
      elip(OM + V(.05, .1, -.05), (.66, .60, .66)), elip((.52, 5.72, 1.35), (.62, .62, .86), rx(-.45)), elip((.60, 6.35, .15), (.60, .55, .95), rx(-.35)), elip(HI + V(.05, -.1, .05), (.62, .86, .78), rx(.35)), elip((.42, 5.25, -.55), (.52, .55, .85), rx(-.3)),
      elip(CO, (.34, .32, .34)), elip(JO + V(0, .05, .08), (.36, .36, .36)), elip(PU, (.29, .27, .29)), elip(PE + V(0, -.05, .05), (.27, .24, .34))]
for q in P2: corpo.add(*q); corpo.add(*esp(q))
corpo.add(*elip((0, 5.62, 1.35), (.42, .55, .85), rx(-.6)))
# dedos do pe
DP = [(-.44, .72), (0, .95), (.44, .72), (.04, -.72)]
for x, z in DP:
    q = tubo(catmull([PE + V(0, -.02, 0), PE + V(x * .5, .08, z * .5), PE + V(x * .85, -.10, z * .85), PE + V(x, -.24, z)], 9), [(r, r) for r in np.linspace(.19, .125, 9)], 10, up=(.1, 1, .1)); corpo.add(*q); corpo.add(*esp(q))
# mao no punho, garras pra frente e pra cima
DM = [(-.42, .20, .62), (-.10, .42, .80), (.26, .40, .76), (.52, .10, .52)]
for d in DM:
    d = V(*d); q = tubo(catmull([PU, PU + d * .55 + V(0, .14, 0), PU + d], 8), [(r, r) for r in np.linspace(.16, .10, 8)], 10, up=(.1, 1, .1)); corpo.add(*q); corpo.add(*esp(q))
oc = funde(corpo, 'corpo', .055, 4, 26000)

# ---------------- cabeca ----------------
H0 = V(0, 10.12, 4.62); HR = rx(math.radians(16)); h = lambda x, y, z: H0 + HR @ (V(x, y, z) * 1.18)
def loft(L, n, **k): A = catmull([q for q in L], n); C = [h(0, a[1], a[0]) for a in A]; return tubo(C, [(max(a[2], .012) * 1.18, max(a[3], .012) * 1.18) for a in A], 22, up=(0, 1, .01), **k)
cr = M().add(*loft([(-.62, .02, .22, .24), (-.35, .06, .33, .33), (.0, .09, .37, .32), (.35, .06, .30, .26), (.75, -.01, .205, .185), (1.15, -.05, .15, .145), (1.5, -.09, .105, .125), (1.72, -.17, .05, .085), (1.84, -.31, .012, .02)], 34, pot=2.5))
def hc(a, m, b, r, **k): return chifre(h(*a), h(*m), h(*b), r * 1.18, **k)
lados = [hc((.09, .05, 1.05), (.30, .40, .52), (.46, .46, -.45), .095), hc((.24, .12, .42), (.40, .32, .10), (.54, .50, -.55), .10), hc((.28, -.02, .05), (.48, -.06, -.25), (.62, .02, -.75), .12), hc((.26, -.10, .25), (.46, -.22, .0), (.56, -.30, -.42), .09),
         hc((.10, .24, .30), (.14, .50, .0), (.12, .62, -.45), .09), hc((.07, .13, .85), (.10, .30, .65), (.09, .36, .40), .06), hc((.05, .02, 1.40), (.09, .16, 1.32), (.08, .20, 1.12), .05), elip(h(.215, -.01, .30), (.21, .18, .38)), elip(h(.075, .02, 1.45), (.07, .05, .10))]
for q in lados: cr.add(*q); cr.add(*esp(q))
OLHO = h(.268, .125, .47)
bur = M()
for s in (1, -1): bur.add(*elip((OLHO[0] * s + .035 * s, OLHO[1], OLHO[2]), (.10, .068, .19), HR @ rx(.18)))
for s in (1, -1): bur.add(*elip(h(.085 * s, .015, 1.56), (.035, .025, .05)))
bur.add([h(x, y, z) for z in (-.15, 1.9) for y in (-.9, -.115) for x in (-.6, .6)], [(0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)]) if False else None
ocr = funde(cr, 'cranio', .026, 3, 9000, bur)
ma = M().add(*loft([(-.35, -.16, .22, .12), (.0, -.20, .27, .13), (.4, -.235, .20, .10), (.85, -.255, .145, .08), (1.25, -.265, .10, .07), (1.52, -.24, .03, .035)], 22, pot=2.6))
for q in [hc((.20, -.22, .12), (.34, -.36, -.05), (.40, -.52, -.38), .08), hc((.12, -.28, .60), (.17, -.42, .48), (.17, -.54, .26), .055)]: ma.add(*q); ma.add(*esp(q))
ma.add(*hc((0, -.26, 1.38), (0, -.46, 1.44), (0, -.60, 1.24), .075))
oma = funde(ma, 'queixo', .024, 3, 3200)

# ---------------- pecas limpas: (malha, osso(s), brilho) ----------------
pecas = []  # nome, v, f, func peso, Q
def peca(v, f, w, q, lado=0, esc=1):
    pecas.append((v, f, w, q)) 
    if lado: vv, ff = esp((v, f)); pecas.append((vv, ff, (lambda p, w=w: tuple(k[:-1] + 'D' if k[-1] == 'E' else k for k in w(p)[:2]) + (w(p)[2],)), q))
fixo = lambda n: (lambda p: (n, n, 0.))
CLARO = lambda p: (2., -1., 1.7); PRETO = lambda p: (.5, 1., 0.); AZUL = lambda p: (0., -1., 1.9)
# tres pares de chifres claros (poster do anime)
for a, m, b, r in [((.17, .30, -.12), (.42, .78, -.75), (.60, 1.22, -1.85), .115), ((.30, .16, -.22), (.72, .42, -.70), (1.10, .56, -1.55), .095), ((.31, -.03, -.18), (.62, -.02, -.55), (.92, -.04, -1.10), .075), ((.27, .26, -.02), (.42, .52, -.30), (.62, .74, -.80), .06)]: peca(*hc(a, m, b, r, n=14, lados=10, anel=.045), fixo('cab'), CLARO, 1)
for i in range(9): # dentes
    z = .28 + i * .145; x = .205 - i * .0165; peca(*hc((x, -.09, z), (x + .015, -.17, z + .01), (x, -.225 - .05 * (i % 3 == 1) - .05 * (i == 7), z - .01), .036, n=5, lados=6), fixo('cab'), CLARO, 1)
for i in range(8):
    z = .34 + i * .14; x = .168 - i * .014; peca(*hc((x, -.19, z), (x + .015, -.12, z + .01), (x, -.075 + .035 * (i % 3 == 0), z), .030, n=5, lados=6), fixo('boca'), CLARO, 1)
for x, z in DP: # garras do pe e da mao
    d = V(x, 0, z) / math.hypot(x, z); a = PE + V(x * .93, -.21, z * .93); peca(*chifre(a, a + d * .26 + V(0, .13, 0), a + d * .52 + V(0, -.19, 0), .125, n=8), fixo('peE'), CLARO, 1)
for d in DM:
    d = V(*d); u = d / np.linalg.norm(d); a = PU + d * .93; peca(*chifre(a, a + u * .22 + V(0, .06, 0), a + u * .40 + V(0, -.20, .02), .10, n=8), fixo('alcE'), CLARO, 1)

# ---------------- pela espinha: placa acesa, crista ----------------
def noS(s):  # ponto, tangente, raio e param no comprimento s
    i = int(np.clip(np.searchsorted(ARC, s) - 1, 0, NS - 2)); f = (s - ARC[i]) / (ARC[i + 1] - ARC[i]); T = C0[i + 1] - C0[i]; T = T / np.linalg.norm(T); return C0[i] + (C0[i + 1] - C0[i]) * f, T, R0[i] + (R0[i + 1] - R0[i]) * f, US[i] + (US[i + 1] - US[i]) * f
UN = [('cab' if s[0] == 'cab' else s[0]) for s in SP]; ORD = ['cab', 'pes6', 'pes5', 'pes4', 'pes3', 'pes2', 'pes1', 'peito', 'barr', 'pelve', 'cau1', 'cau2', 'cau3', 'cau4', 'cau5', 'cau6', 'cau7', 'cau8']
# param do osso: o osso manda da sua junta ate a junta do filho (cabeca pra tras: filhos vem antes)
JNT = {n: next(i for i, s in enumerate(SP) if s[0] == n) for n in ORD}
def pesoU(u):
    # segmento k entre SP[k] e SP[k+1]: do pescoco a pelve o dono e o de tras (k+1); no rabo, o da frente (k)
    k = min(int(u), len(SP) - 2); f = u - k; ip = JNT['pelve']; own = k + 1 if k < ip else k
    if k < ip: viz = k if f < .5 else k + 2
    else: viz = (k - 1 if k > ip else ip) if f < .5 else k + 1
    if k == ip - 1 and f >= .5: viz = ip
    w = .5 * (1 - float(ss(0, .5, min(f, 1 - f)))); nm = lambda i: SP[min(max(i, 0), len(SP) - 2)][0]
    return nm(own), nm(viz), w
bvh = None
def constroi_bvh():
    # so o tronco: a placa da barriga nao pode escorrer pras pernas
    global bvh; t = M().add(*tubo(C0, R0, 28, up=(0, .3, 1)))
    for q in P2[6:7]: t.add(*q); t.add(*esp(q))
    t.add(*elip((0, 5.62, 1.35), (.42, .55, .85), rx(-.6))); o = funde(t, 'tronco', .055, 4, 0); me = o.data; bvh = BVHTree.FromPolygons([frB(v.co) for v in me.vertices], [tuple(p.vertices) for p in me.polygons]); bpy.data.objects.remove(o)
constroi_bvh()
def pele(p, T, ang, out):  # raio de fora pra dentro no plano da secao: ang 0 = barriga
    # base da secao: X lado, V = lado da barriga
    X = V(1, 0, 0); B = np.cross(X, T); B = B if B[1] < 0 or (abs(B[1]) < .5 and B[2] > 0) else -B
    d = X * math.sin(ang) + B * math.cos(ang); r = bvh.ray_cast(Vector(p + d * out), Vector(-d), out)
    return (V(*r[0]) if r[0] is not None else p + d * .3), d
Sfim = ARC[int(np.argmin(np.abs(US - (JNT['pelve'] + .15))))]; S0 = .42
s = S0; nA = 12; nL = 6
def largura(s):  # meia largura da placa em angulo (poster: estreita na garganta, larga no peito, ponta na virilha)
    q = (s - S0) / (Sfim - S0); return .62 + .30 * math.exp(-((q - .66) / .2) ** 2) - .55 * float(ss(.86, 1.0, q))
def noB(s):  # tangente alisada
    a, _, _, _ = noS(max(0, s - .35)); b, _, _, _ = noS(s + .35); T = b - a; return T / np.linalg.norm(T)
while s < Sfim - .1:
    r = noS(s)[2][0]; L = .26 + .36 * r; v, f, qv = [], [], {}
    for i in range(nL + 1):
        for j in range(nA + 1):
            a = j / nA * 2 - 1; t = i / nL; sv = s + L * (t * 1.16 + .62 * (1 - abs(a)) ** 1.0 - .30); sv = float(np.clip(sv, .12, Sfim + .5)); p, _, R, u = noS(sv); T = noB(sv)
            q, d = pele(p, T, a * largura(sv), R[0] * 2.6 + .3); alto = .012 + .075 * t ** 1.3 * (1 - abs(a) ** 6) + .02 * (1 - a * a); v.append(q + d * (alto if i < nL or True else 0)); qv[len(v) - 1] = (t, a, u)
    f = [(i * (nA + 1) + j, i * (nA + 1) + j + 1, (i + 1) * (nA + 1) + j + 1, (i + 1) * (nA + 1) + j) for i in range(nL) for j in range(nA)]
    # aba de tras, desce pra dentro
    o = len(v)
    for j in range(nA + 1): p = v[nL * (nA + 1) + j]; t, a, u = qv[nL * (nA + 1) + j]; c = noS(float(np.clip(s + L, 0, Sfim)))[0]; dd = c - p; v.append(p + dd / np.linalg.norm(dd) * .10); qv[len(v) - 1] = (1.2, a, u)
    f += [(nL * (nA + 1) + j, nL * (nA + 1) + j + 1, o + j + 1, o + j) for j in range(nA)]
    qq = {tuple(np.round(p, 5)): c for p, c in zip(v, [qv[k] for k in range(len(v))])}
    def Qp(p, qq=qq): t, a, u = qq[tuple(np.round(p, 5))]; b = min(1 - abs(a), 1.0); k = float(ss(0, .16, b)) * float(1 - ss(.80, 1.0, t)) * float(ss(-.02, .18, t)); return (0., -1., .10 + 2.3 * k)
    def Wp(p, qq=qq): return pesoU(qq[tuple(np.round(p, 5))][2])
    pecas.append((v, f, Wp, Qp)); s += L
# crista: espinhos deitados pra tras, tamanhos irregulares como na arte
rng = np.random.default_rng(7); s = 1.0
while s < ARC[-1] - .7:
    p, _, R, u = noS(s); T = noB(s); q, d = pele(p, T, math.pi, R[0] * 2.6 + .3); big = 1.5 if rng.random() < .24 else 1; Lh = (.20 + .42 * R[0]) * big * rng.uniform(.8, 1.2); a = q - d * .08
    peca(*chifre(a, a + d * Lh * .9 + T * Lh * .25, a + d * Lh * 1.05 + T * Lh * 1.25, .05 + .10 * R[0], n=7, lados=7, ch=1.6), (lambda p, u=u: pesoU(u)), PRETO); s += .30 + .30 * R[0]
# espinho grande no ombro (poster) e no cotovelo, farpas no braco
peca(*chifre(OM + V(.30, .25, -.1), OM + V(.45, 1.15, -.35), OM + V(.35, 2.05, -1.05), .20, n=11), (lambda p: ('alaE', 'peito', .5)), PRETO, 1)
peca(*chifre(CO + V(0, .1, 0), CO + V(.05, .75, -.35), CO + V(-.15, 1.25, -1.05), .15, n=9), fixo('albE'), PRETO, 1)
for i in range(6):
    t = .15 + i * .14; a = CO + (PU - CO) * t + V(-.05, .16, .0); k = rng.uniform(.7, 1.3); peca(*chifre(a, a + V(-.10, .28, .1) * k, a + V(-.12, .34, -.45) * k, .07, n=6, lados=6), fixo('albE'), PRETO, 1)
for i in range(4):
    t = .35 + i * .17; a = HI + (JO - HI) * t + V(.40 - .2 * t, .05, -.25); k = rng.uniform(.8, 1.2); peca(*chifre(a, a + V(.12, .12, -.32) * k, a + V(.10, .40, -.62) * k, .10, n=6, lados=6), fixo('coxE'), PRETO, 1)
# ponta do rabo em lamina
pt = noS(ARC[-1] - .75)[0]
for q in [((0, 0, 0), (.45, .02, -.35), (.95, .12, .15 - .35)), ((0, 0, -.35), (.30, .05, -.85), (.42, .16, -1.35))]: peca(*chifre(pt + V(*q[0]), pt + V(*q[1]), pt + V(*q[2]), .10, n=8, ch=.6), fixo('cau8'), PRETO, 1)

# ---------------- dedos da asa e membrana ----------------
FD = {'da': (PU, PU + V(3.9, .75, .55), T1, .165), 'db': (PU, PU + V(2.3, .55, -2.0), T2, .13), 'dc': (CO, CO + V(.85, .40, -1.7), T3, .115)}
def dedo(n, t): a, m, b, _ = FD[n]; return (1 - t) ** 2 * a + 2 * t * (1 - t) * m + t * t * b
for n, (a, m, b, r) in FD.items():
    N_ = 26; C = [dedo(n, t) for t in np.linspace(0, 1, N_)]; R = [r * (1 - t) ** .7 + .022 + .035 * (g(t, .36, .03) + g(t, .68, .03)) for t in np.linspace(0, 1, N_)]; peca(*tubo(C, [(q, q) for q in R], 8, up=(0, 1, 0)), fixo(n + 'E'), PRETO, 1)
    for i in range(7 if n == 'da' else 3): # farpas de sombra na borda de fora
        t = .12 + i * (.115 if n == 'da' else .22); p = dedo(n, t); T = dedo(n, t + .02) - p; T /= np.linalg.norm(T); o = V(0, .5, 0) + (np.cross(T, V(0, 1, 0)) * -1 if n == 'da' else 0); k = rng.uniform(.6, 1.3) * (1 - .5 * t); peca(*chifre(p, p + o * .22 * k + T * .1, p + o * .26 * k + T * .5 * k, .06, n=5, lados=5), fixo(n + 'E'), PRETO, 1)
asaV, asaB, asaU, asaF = [], [], [], []
def pano(nu, nv, fn):
    for s in (1, -1):
        o = len(asaV); l = 'E' if s > 0 else 'D'; nm = lambda k: BI[k] if k in BI else BI[k + l]
        for i in range(nu + 1):
            for j in range(nv + 1):
                p, w, u = fn(i / nu, j / nv); asaV.append((p[0] * s, p[1], p[2])); asaB.append((nm(w[0]), nm(w[1]), float(w[2]))); asaU.append(u)
                if i < nu and j < nv: k = o + i * (nv + 1) + j; asaF.append((k, k + nv + 1, k + nv + 2, k + 1) if s > 0 else (k, k + 1, k + nv + 2, k + nv + 1))
si = math.sin; pi = math.pi
def p1(u, v): # entre os dois dedos do punho; borda recortada em arco
    r = v * (1 - .23 * si(pi * u)); p = dedo('da', r) * (1 - u) + dedo('db', r) * u; p = p + V(0, .28 * si(pi * u) * v, 0); return p, ('da', 'db', u), (u, v, 0.)
def coons(top, esq, dir, arco, folga):
    # pano de quatro lados; v = 0 preso no osso do braco, o resto so entre os dois dedos: dois ossos por vertice e a asa fecha sem aba dura
    c0, c1, d0, d1 = esq(0), dir(0), esq(1), dir(1)
    def f(u, v):
        r = v * (1 - arco * si(pi * u)); p = top(u) * (1 - r) + (d0 * (1 - u) + d1 * u) * r + esq(r) * (1 - u) + dir(r) * u - ((c0 * (1 - u) + c1 * u) * (1 - r) + (d0 * (1 - u) + d1 * u) * r); return p + V(0, folga * si(pi * u) * v, 0)
    return f
OM_ = OM + V(-.2, -.15, -.1)
f2 = coons(lambda u: PU + (CO - PU) * u, lambda t: dedo('db', t), lambda t: dedo('dc', t), .24, .24); f3 = coons(lambda u: CO + (OM_ - CO) * u, lambda t: dedo('dc', t), lambda t: OM_ + (RZ - OM_) * t, .26, .16)
def p2(u, v): return f2(u, v), (('alb', 'alb', 0.) if v == 0 else ('db', 'dc', u)), (u, v, 1.)
def p3(u, v): return f3(u, v), (('ala', 'ala', 0.) if v == 0 else ('dc', 'peito' if v < .5 else 'barr', u)), (u, v, 2.)
pano(16, 18, p1); pano(16, 18, p2); pano(14, 14, p3)

# ---------------- pesos e desenho do corpo fundido ----------------
LIM = [('ala', OM, CO, .42), ('alb', CO, PU, .30), ('cox', HI, JO, .55), ('can', JO, TO, .30), ('tar', TO, PE, .22), ('alcF', PU, PU + V(0, .3, .8), .2), ('peF', PE, PE + V(0, -.2, .9), .2), ('peT', PE, PE + V(0, -.2, -.7), .2)]
CAD = {'ala': (None, 'alb'), 'alb': ('ala', 'alc'), 'cox': (None, 'can'), 'can': ('cox', 'tar'), 'tar': ('can', 'pe')}
def analisa(p):
    x = abs(p[0]); q = V(x, p[1], p[2]); l = 'E' if p[0] >= 0 else 'D'
    dd = np.linalg.norm(C0 - V(0, q[1], q[2]), axis=1); i = int(np.argmin(np.hypot(dd, x) - R0[:, 0])); i = min(max(i, 1), NS - 2); T = noB(ARC[i]); pr = float(np.dot(V(0, q[1], q[2]) - C0[i], T)); sa = ARC[i] + pr; u = float(np.interp(sa, ARC, US)); dt = float(math.hypot(dd[i], x) - R0[i, 0])
    X = V(1, 0, 0); B = np.cross(X, T); B = B if B[1] < 0 or (abs(B[1]) < .5 and B[2] > 0) else -B; off = V(0, q[1], q[2]) - C0[i]; an = math.atan2(x, float(np.dot(off, B)))  # 0 barriga, pi costas
    best = None
    for n, a, b, r in LIM:
        e = b - a; t = float(np.dot(q - a, e) / np.dot(e, e)); tc = min(max(t, 0), 1); d = float(np.linalg.norm(q - a - e * tc)) - r
        if best is None or d < best[0]: best = (d, n, tc, np.linalg.norm(e), t)
    return l, u, sa, dt, an, best
def pesoCorpo(p):
    l, u, sa, dt, an, (d, n, t, L, _) = analisa(p); a, b, w = pesoU(u); kl = float(ss(-.05, .55, dt)) if d < dt + .15 else 0.
    if kl <= 0.: return a, b, w
    if n[-1] in 'FT': return n[:2] + l if n[:2] == 'pe' else 'alc' + l, n[:2] + l if n[:2] == 'pe' else 'alc' + l, 0.
    if kl < 1 and n in ('ala', 'cox'): tor = 'pelve' if n == 'cox' else 'peito'; return n + l, tor, 1 - kl
    an_, pr = CAD[n]; z = .32 / L
    if t < z and an_: return n + l, an_ + l, .5 * (1 - float(ss(0, z, t)))
    if t > 1 - z: return n + l, pr + l, .5 * float(ss(1 - z, 1, t))
    return n + l, n + l, 0.
def Qcorpo(p):
    l, u, sa, dt, an, (d, n, t, L, _) = analisa(p)
    if d < dt and dt > .1:  # membros: riscos curtos em V
        if n[-1] in 'FT': return (.5, 1., 0.)
        z = float(ss(.15, .45, dt)) * float(ss(.0, .15, t)) * float(1 - ss(.85, 1., t)); st = .52; return (t * L / st + .43, 1 / st, z * .85)
    st = .46 + .25 * float(ss(6, 9, u)); z = float(ss(1.05, 1.30, an)) * (1 - float(ss(-.05, .25, dt - .02))) * float(ss(.6, 1.2, u)); return ((sa - .42 * abs(math.pi - an)) / st, 1 / st, z)
def junta():
    P, N, B, O, Q, F = [], [], [], [], [], []
    def poe(vs, ns, fs, w, q):
        o = len(P); 
        for p, n in zip(vs, ns):
            a, b, k = w(p); P.append(tuple(p)); N.append(tuple(n)); B.append((BI[a], BI[b], float(k))); Q.append(q(p))
        F.extend(tuple(i + o for i in f) for f in fs)
    for o, w, q in ((oc, pesoCorpo, Qcorpo), (ocr, fixo('cab'), lambda p: PRETO(p)), (oma, fixo('boca'), PRETO)):
        me = o.data; me.shade_smooth(); me.calc_loop_triangles(); vs = [frB(v.co) for v in me.vertices]; ns = [frB(v.normal) for v in me.vertices]; poe(vs, ns, [tuple(t.vertices) for t in me.loop_triangles], w, q)
    ncorpo = len(F)
    for v, f, w, q in pecas:
        me = bpy.data.meshes.new('t'); me.from_pydata([tuple(p) for p in v], [], f); bm = bmesh.new(); bm.from_mesh(me); 
        fechado = all(len(e.link_faces) == 2 for e in bm.edges)
        if fechado: bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
        bm.to_mesh(me); bm.free(); me.calc_loop_triangles(); ns = [tuple(x.normal) for x in me.vertices]; poe(v, ns, [tuple(t.vertices) for t in me.loop_triangles], w, q); bpy.data.meshes.remove(me)
    return P, N, B, Q, F
P, N, B, Q, F = junta()
# orientacao das placas da barriga: normal pra fora
# oclusao e quinas medidas por raio
arv = BVHTree.FromPolygons(P, F); rng = np.random.default_rng(3); DR = rng.normal(size=(20, 3)); DR /= np.linalg.norm(DR, axis=1)[:, None]
viz = [[] for _ in P]
for a, b, c in F: viz[a] += [b, c]; viz[b] += [a, c]; viz[c] += [a, b]
O = []
for i, (p, n) in enumerate(zip(P, N)):
    n_ = np.array(n); hit = 0; tot = 0
    for d in DR:
        c = float(np.dot(d, n_)); d = d if c > 0 else -d; c = abs(c); r = arv.ray_cast(Vector(np.array(p) + n_ * .02 + d * .01), Vector(d), .9); tot += c
        if r[0] is not None: hit += c * (1 - r[3] / .9)
    k = 0.
    if viz[i]:
        q = np.array([P[j] for j in viz[i]]) - np.array(p); k = float(np.mean(-(q @ n_) / (np.linalg.norm(q, axis=1) + 1e-6)))
    O.append((1 - .85 * hit / max(tot, 1e-6), float(np.clip(k * 2.2, 0, 1))))
# casca da fumaca: a mesma forma, bem mais leve
mm = M(); mm.v, mm.f = list(P), list(F); og = funde(mm, 'fumaca', .13, 2, 9000); me = og.data; me.shade_smooth(); me.calc_loop_triangles()
gP = [frB(v.co) for v in me.vertices]; gN = [frB(v.normal) for v in me.vertices]; gF = [tuple(t.vertices) for t in me.loop_triangles]
from mathutils.kdtree import KDTree
kd = KDTree(len(P)); [kd.insert(p, i) for i, p in enumerate(P)]; kd.balance(); gB = [B[kd.find(p)[1]] for p in gP]
nA_ = [(0, 1, 0)] * len(asaV)
asT = [t for a, b, c, d in asaF for t in ((a, b, c), (a, c, d))]
def grava(nome, partes):
    with open(D + 'saida/' + nome, 'wb') as fo:
        cab = {}; off = 0; blobs = []
        for k, (arr, tp) in partes.items(): b = np.asarray(arr, dtype=tp).tobytes(); b += b'\0' * (-len(b) % 4); cab[k] = [off, int(np.asarray(arr).size), tp]; off += len(b); blobs.append(b)
        j = json.dumps(cab).encode(); j += b' ' * (-len(j) % 4); fo.write(struct.pack('<I', len(j)) + j + b''.join(blobs))
grava('novo_malha.bin', {'P': (P, '<f4'), 'N': (N, '<f4'), 'B': (B, '<f4'), 'O': (O, '<f4'), 'Q': (Q, '<f4'), 'I': (F, '<u4'), 'gP': (gP, '<f4'), 'gN': (gN, '<f4'), 'gB': (gB, '<f4'), 'gI': (gF, '<u4'), 'aP': (asaV, '<f4'), 'aN': (nA_, '<f4'), 'aB': (asaB, '<f4'), 'aU': (asaU, '<f4'), 'aI': (asT, '<u4')})
json.dump({'BN': BN, 'pos': {n: list(p) for n, (p, _) in OSSO.items()}, 'pai': {n: q for n, (_, q) in OSSO.items()}, 'olho': list(OLHO), 'pontas': {**{n + l: [float(p[0]) * s, float(p[1]), float(p[2])] for n, p in (('da', T1), ('db', T2), ('dc', T3)) for l, s in (('E', 1), ('D', -1))}, 'cab': [float(q) for q in h(0, -.1, 1.7)], 'boca': [float(q) for q in h(0, -.26, 1.45)], 'cau8': [0, 5.3, -12.9]}, 'tris': len(F), 'verts': len(P), 'fumo': len(gF), 'asa': len(asT)}, open(D + 'saida/novo.json', 'w'))

# ---------------- .blend: malha + armature + pesos ----------------
for o in list(bpy.data.objects): bpy.data.objects.remove(o)
arm = bpy.data.armatures.new('Kaisel'); oa = bpy.data.objects.new('Kaisel', arm); bpy.context.scene.collection.objects.link(oa); bpy.context.view_layer.objects.active = oa; bpy.ops.object.mode_set(mode='EDIT')
fil = {}
for n, (p, q) in OSSO.items(): fil.setdefault(q, []).append(n)
TIP = {'da': T1, 'db': T2, 'dc': T3}
for n, (p, q) in OSSO.items():
    e = arm.edit_bones.new(n); e.head = toB(p); ch = [c for c in fil.get(n, []) if np.linalg.norm(OSSO[c][0] - p) > .05]
    if n[:2] in TIP and n[:2] != 'bo': t = TIP[n[:2]] * V(1 if n[-1] == 'E' else -1, 1, 1)
    elif n == 'cab': t = h(0, 0, 1.6)
    elif n == 'boca': t = h(0, -.25, 1.4)
    elif n[:3] == 'alc': t = p + V(0, .3, .8)
    elif n[:2] == 'pe' and n in ('peE', 'peD'): t = p + V(0, -.2, .9)
    elif n == 'cau8': t = V(0, 5.3, -12.9)
    else: t = OSSO[{'pelve': 'barr', 'peito': 'pes1'}.get(n, ch[0] if ch else n)][0]
    e.tail = toB(t)
    if q: e.parent = arm.edit_bones[q]
bpy.ops.object.mode_set(mode='OBJECT')
def malhaB(nome, P, F, B, sm=True):
    me = bpy.data.meshes.new(nome); me.from_pydata([toB(p) for p in P], [], F); me.update(); me.shade_smooth(); o = bpy.data.objects.new(nome, me); bpy.context.scene.collection.objects.link(o)
    gr = [o.vertex_groups.new(name=n) for n in BN]
    for i, (a, b, w) in enumerate(B):
        gr[int(a)].add([i], 1 - w, 'REPLACE')
        if w > 0 and a != b: gr[int(b)].add([i], w, 'REPLACE')
    m = o.modifiers.new('Armature', 'ARMATURE'); m.object = oa; o.parent = oa; return o
def cor(o, nome, rgb):
    m = bpy.data.materials.new(nome); m.diffuse_color = (*rgb, 1); o.data.materials.append(m); return m
b1 = malhaB('Kaisel_corpo', P, F, B); cor(b1, 'couro', (.03, .04, .07)); cor(b1, 'aceso', (.15, .55, 1.)); cor(b1, 'chifre', (.75, .88, 1.))
for f, pl in zip(F, b1.data.polygons): q = Q[f[0]]; pl.material_index = 2 if q[0] > 1.4 and q[1] < 0 else 1 if q[1] < 0 else 0
b2 = malhaB('Kaisel_asas', asaV, asaF, asaB); cor(b2, 'membrana', (.10, .45, .95))
bpy.ops.wm.save_as_mainfile(filepath=D + 'saida/kaisel_novo.blend')
print('PRONTO tris', len(F), 'verts', len(P), 'fumo', len(gF), 'asa', len(asT), 'ossos', len(BN))
