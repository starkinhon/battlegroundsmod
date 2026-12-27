"""Golem de Madeira do Hashirama (Mokujin). O desenho vem do Ryutoki do templo Kofuku-ji, um oni de torso nu com um dragão enrolado no corpo.
Medidas do golem antigo mantidas: ombro (5.4, 10.6), cotovelo (6.0, 4.1), punho até 8.4 abaixo dele; cabeça presa em y = 13; o chão fica em y = 3. Frente em +Z."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from esc import *
O = Obra(5.)
OSSOS = {'raiz': ((0, 0, 0), None), 'cab': ((0, 12.6, 0), 'raiz'), 'braE': ((5.4, 10.6, 0), 'raiz'), 'antE': ((6.0, 4.1, 0), 'braE'), 'braD': ((-5.4, 10.6, 0), 'raiz'), 'antD': ((-6.0, 4.1, 0), 'braD'), 'drag': ((3.6, 12.0, 1.0), 'raiz')}
MAD, ESC, DRA, OLHO, FUNDO, DENTE = 0, 1, 2, 3, 4, 5
S = [('E', 1), ('D', -1)]
def dois(nome, f, b, c, tris, mat, osso, osso2=None, peso=None, **k):
    for n, s in S:
        l = lambda g, s=s: None if g is None else (g if s > 0 else (lambda x, y, z: g(-x, y, z))); q = lambda o: None if o is None else o + n if o + n in OSSOS else o
        O.add(nome + n, l(f), b if s > 0 else [-b[3], b[1], b[2], -b[0], b[4], b[5]], c, tris, mat, q(osso), q(osso2), l(peso), **k)
def entalhe(x, y, z, f=1., p=.06):   # marcas de goiva, compridas no sentido do veio
    return p * np.abs(ruido(x * 1.5 * f, y * .32 * f, z * 1.5 * f + 7)) + p * .5 * np.abs(ruido(x * 3.4 * f, y * .7 * f, z * 3.4 * f))
# ================= tronco: músculo de estátua de guardião =================
tronco = une([elip((0, 9.4, .1), (4.3, 3.0, 2.9)), membro((0, 7.6, 0), (0, 1.0, 0), (3.45, 3.3), sz=.80), esp(elip((3.5, 10.9, -.35), (2.3, 1.35, 1.7), rz(-22))), membro((0, 11.4, -.3), (0, 14.0, .25), (1.9, 1.55))], 1.1)
peit = esp(elip((1.95, 9.75, 1.75), (2.05, 1.45, 1.25), rz(10) @ rx(-14)))
abd = une([esp(elip((.82, 7.05 - 1.42 * i, 2.38 - .02 * i), (.86, .78, .62))) for i in range(4)], .12)
obl = une([esp(elip((2.55 - .06 * i, 7.35 - 1.05 * i, 1.55 - .02 * i), (.95, .50, .80), rz(-28) @ ry(38))) for i in range(5)], .10)
trap = esp(membro((.9, 13.4, -.5), (3.9, 11.5, -.5), (.95, .75))); ste = esp(membro((.25, 11.0, 2.05), (1.15, 13.6, .75), (.34, .40))); clav = esp(membro((.45, 11.15, 2.15), (3.9, 11.75, .85), (.34, .30)))
costas = une([esp(elip((1.9, 9.8, -2.0), (1.9, 2.1, 1.0), rz(14))), esp(elip((2.6, 7.2, -1.5), (1.3, 2.6, 1.0), rz(-12))), esp(membro((.55, 11, -2.3), (.6, 2, -2.35), (.55, .6)))], .25)
corpo = une([tronco, peit, abd, obl], .22); corpo = junta(junta(junta(corpo, trap, .5), junta(ste, clav, .2), .22), costas, .3)
umb = elip((0, 4.15, 2.75), (.22, .32, .5))
def f_tr(x, y, z): d = smax(corpo(x, y, z), -umb(x, y, z), .15); d = d + .16 * np.exp(-(x / .13) ** 2) * ss(11.4, 10.4, y) * (z > 0); return d + entalhe(x, y, z)
O.add('tronco', f_tr, [-6, .2, -3.6, 6, 14.6, 3.6], .10, 26000, MAD, 'raiz', 'cab', lambda x, y, z: ss(12.6, 13.8, y) * .8)
# corda e pano da cintura (o chão corta em y = 3)
cin = lambda x, y, z: np.sqrt(x * x + (z / .80) ** 2) - 3.42
def corda(x, y, z): a = np.arctan2(x, z / .8); t = a * 9; c = cin(x, y, z) * .9 - .12; v = y - 2.95 - .16 * np.cos(a); return np.minimum(np.sqrt((c - .20 * np.cos(t + v * 0)) ** 2 + (v - .22 * np.sin(t)) ** 2) - .40, np.sqrt((c + .20 * np.cos(t)) ** 2 + (v + .22 * np.sin(t)) ** 2) - .40) * .7
def pano(x, y, z): a = np.arctan2(x, z / .8); t = cl((2.9 - y) / 3); return smax(np.abs(cin(x, y, z) - .1 - .55 * t - .16 * np.sin(a * 13 + 1.2 * np.sin(y * .8)) * (.3 + t)) - .16, np.maximum(y - 3.0, .1 - y), .05) * .8
O.add('cinto', junta(corda, pano, .06), [-4.8, 0, -4, 4.8, 3.9, 4], .10, 12000, ESC, 'raiz')

# ================= cabeça de oni =================
Y = 15.1
cran = junta(elip((0, Y + .35, -.15), (1.95, 2.05, 2.05)), elip((0, Y - 1.15, .45), (1.55, 1.25, 1.45)), .5)
maca = esp(elip((1.12, Y - .35, 1.35), (.72, .52, .60), rz(-14)))
sobr = esp(fita(cat([(.16, Y + .30, 2.05), (.62, Y + .48, 2.12), (1.18, Y + .92, 1.86), (1.62, Y + 1.55, 1.30), (1.74, Y + 2.15, .85)], 14), np.array([.24, .30, .35, .38, .40, .40, .38, .36, .33, .29, .24, .18, .11, .04]), .75, (0, 0, 1)))
nar = une([membro((0, Y + .35, 1.90), (0, Y - .42, 2.42), (.24, .36)), elip((0, Y - .50, 2.42), (.42, .32, .36)), esp(elip((.42, Y - .54, 2.12), (.30, .26, .32)))], .12); furos = esp(elip((.24, Y - .74, 2.42), (.12, .10, .16)))
rug = une([esp(fita(bez((.52, Y - .45, 2.05), (1.08, Y - .75, 1.98), (1.22, Y - 1.45, 1.52), 8), .16)), esp(fita(cat([(.20, Y + 1.08, 1.72), (.70, Y + 1.32, 1.60), (1.08, Y + 1.72, 1.22)], 9), np.array([.05, .11, .14, .16, .16, .16, .14, .10, .05])))], .05)
orb = esp(elip((.74, Y + .08, 1.86), (.50, .34, .42), rz(16))); boca = elip((0, Y - 1.32, 1.95), (1.02, .46, .80))
bq = lambda x, y, z: boca(x, y - .16 * np.abs(x) ** 1.5 * 0 - .12 * x * x, z)
labS = fita(cat([(-1.12, Y - 1.02, 1.42), (-.62, Y - .92, 1.95), (0, Y - .98, 2.18), (.62, Y - .92, 1.95), (1.12, Y - 1.02, 1.42)], 15), .17); labI = fita(cat([(-1.10, Y - 1.36, 1.40), (-.6, Y - 1.80, 1.88), (0, Y - 1.90, 2.02), (.6, Y - 1.80, 1.88), (1.10, Y - 1.36, 1.40)], 15), .19)
queixo = elip((0, Y - 2.25, 1.35), (.78, .48, .66)); orel = esp(tira(elip((2.02, Y + .05, -.10), (.28, .80, .52), rx(-14) @ rz(-12)), elip((2.25, Y + .10, .10), (.20, .50, .30), rx(-14)), .12)); opont = esp(chifre((1.98, Y + .5, -.2), (2.45, Y + 1.0, -.35), (2.55, Y + 1.75, -.75), .28))
def f_cab(x, y, z):
    d = junta(cran, maca, .4)(x, y, z); d = smax(d, -orb(x, y, z), .10); d = smin(d, nar(x, y, z), .18); d = smin(d, sobr(x, y, z), .14); d = smin(d, rug(x, y, z), .14); d = smin(d, queixo(x, y, z), .3); d = smax(d, -bq(x, y, z), .08); d = smin(d, labS(x, y, z), .08); d = smin(d, labI(x, y, z), .10); d = smax(d, -furos(x, y, z), .06); d = smin(d, orel(x, y, z), .15); d = smin(d, opont(x, y, z), .15); return d + entalhe(x, y, z, 1.6, .03)
O.add('cabeca', f_cab, [-3, 11.6, -2.6, 3, 18.4, 3.2], .062, 26000, MAD, 'cab', 'raiz', lambda x, y, z: ss(13.4, 12.4, y) * .7)
O.add('olhos', esp(elip((.74, Y + .07, 1.74), (.36, .30, .30))), [-1.3, Y - .5, 1.2, 1.3, Y + .6, 2.3], .05, 1200, OLHO, 'cab')
O.add('goela', elip((0, Y - 1.32, 1.25), (.98, .50, .55)), [-1.2, Y - 2, .5, 1.2, Y - .7, 2], .08, 500, FUNDO, 'cab')
de = []
for i in range(-3, 4):
    x = i * .235; zz = 2.02 - .42 * x * x; de += [caixa((x, Y - 1.13, zz), (.105, .15, .09), .05), caixa((x + .02, Y - 1.60 + .10 * x * x, zz - .10), (.10, .14, .09), .05)]
de += [esp(chifre((.80, Y - 1.02, 1.80), (.86, Y - 1.45, 1.98), (.80, Y - 1.86, 1.95), .17, .015)), esp(chifre((.98, Y - 1.62, 1.62), (1.10, Y - 1.10, 1.86), (1.06, Y - .55, 1.90), .19, .015))]
O.add('dentes', une(de, .02), [-1.4, Y - 2.1, 1.2, 1.4, Y - .3, 2.4], .034, 5000, DENTE, 'cab')
# chifres com anéis e cabelo em línguas pra trás
ch = cat([(1.02, Y + 1.75, .72), (1.62, Y + 2.75, 1.02), (2.25, Y + 3.75, .82), (2.45, Y + 4.95, .20)], 26); tt = np.linspace(0, 1, 26); chr_ = .56 * (1 - tt) ** .8 * (1 + .09 * np.sin(tt * 46)) + .03
O.add('chifres', esp(fita(ch, chr_)), [-3.2, Y + 1, -.6, 3.2, Y + 5.3, 2], .06, 6000, ESC, 'cab')
rng = np.random.default_rng(16); M = []
for fila, (z0, n, h, tr) in enumerate([(.95, 6, 1.35, .5), (.25, 8, 1.95, 1.1), (-.55, 8, 2.0, 1.9), (-1.2, 7, 1.5, 2.5)]):
    for i in range(n):
        u = (i + .5) / n * 2 - 1 + rng.uniform(-.06, .06); a = u * 1.35; k = rng.uniform(.8, 1.2) * h; x0, y0 = 1.72 * np.sin(a), Y + .55 + 1.62 * np.cos(a) - .15 * abs(z0); c = rng.uniform(-.3, .3)
        M.append(fita(cat([(x0, y0 - .25, z0), (x0 * 1.12 + c, y0 + k * .42, z0 - tr * .12), (x0 * 1.35 - c, y0 + k * .75, z0 - tr * .55), (x0 * 1.5 + c * 1.6, y0 + k, z0 - tr * 1.05)], 12), rng.uniform(.42, .58) * np.minimum(1, .7 + np.linspace(0, 2, 12)) * (1 - np.linspace(0, 1, 12)) ** .75 + .025, .6, (1, 0, 0)))
O.add('cabelo', lambda x, y, z: smin(une(M, .06)(x, y, z), elip((0, Y + .55, -.35), (1.92, 1.80, 1.85))(x, y, z), .1) + entalhe(x, y, z, 1.5, .03), [-4.2, Y - 1.6, -5, 4.2, Y + 5.2, 2.2], .085, 16000, ESC, 'cab')

# ================= braços =================
W = lambda y: 5.4 + .6 * cl((10.6 - y) / 6.5)
delt = une([elip((5.55, 10.6, .0), (1.95, 1.95, 1.85)), elip((5.9, 9.4, .55), (1.35, 1.75, 1.05), rz(8)), elip((6.0, 9.3, -.65), (1.25, 1.75, 1.0), rz(8))], .25)
upa = une([membro((5.45, 10.4, 0), (6.0, 4.1, 0), (1.35, 1.12)), elip((5.75, 7.2, .72), (1.12, 1.85, 1.02), rz(5)), elip((5.85, 7.3, -.75), (1.15, 1.95, .95), rz(5))], .3)
fora = une([membro((6.0, 4.4, 0), (6.0, -1.9, .25), (1.10, .95)), elip((6.45, 2.4, .15), (1.05, 1.95, 1.15), rz(-4)), elip((5.55, 2.2, .1), (.95, 1.9, 1.05), rz(4)), elip((6.0, 4.0, -.55), (.80, .75, .75))], .35)
raizes = []   # raízes que descem torcendo pelo braço e viram o punho
for i in range(5):
    a0 = i * 1.257 + .4; P = [(6.0 + (1.28 - .16 * t) * np.cos(a0 + 1.5 * t), 3.6 - 5.3 * t, .15 + (1.28 - .16 * t) * np.sin(a0 + 1.5 * t)) for t in np.linspace(0, 1, 9)]; raizes.append(fita(P, .30 * np.linspace(.35, 1., 9)))
def pbr(x, y, z): return ss(3.7, 5.2, x)
dois('braco', lambda x, y, z: smin(delt(x, y, z), upa(x, y, z), .35) + entalhe(x, y, z), [3.2, 3.2, -2.6, 8.2, 13, 2.8], .10, 13000, MAD, 'raiz', 'bra', pbr)
def f_mao(x, y, z): return punho(x, y, z)
K = V(6.0, -3.05, .35); P = [caixa(K + V(0, .15, -.05), (1.02, 1.05, .78), .42), elip(K + V(0, .95, -.05), (1.0, .7, .9))]; D = []
for i in range(4):   # dedos fechados: nós pra frente e pra baixo
    x = -.84 + .56 * i; r = .36 - .02 * abs(i - 1.3); D += [membro(K + V(x, -.10, .72), K + V(x * .98, -1.02, .80), (r * 1.02, r)), membro(K + V(x * .98, -1.02, .80), K + V(x * .94, -1.18, -.10), (r, r * .92)), membro(K + V(x * .94, -1.18, -.10), K + V(x * .9, -.62, -.42), (r * .9, r * .8)), elip(K + V(x, -.10, .76), (r * 1.12, r * 1.05, r * 1.0)), elip(K + V(x * .98, -1.06, .82), (r * 1.08,) * 3)]
D += [membro(K + V(-1.02, .35, .35), K + V(-1.10, -.45, .92), (.42, .38)), membro(K + V(-1.10, -.45, .92), K + V(-.35, -.80, 1.28), (.37, .30)), elip(K + V(-1.12, -.42, .92), (.40, .40, .40))]
punho = junta(une(P, .3), une(D, .05), .12)
dois('antebraco', lambda x, y, z: smin(smin(fora(x, y, z), une(raizes, .05)(x, y, z), .22), punho(x, y, z), .28) + entalhe(x, y, z), [4.2, -4.9, -2.2, 7.9, 5.4, 2.6], .085, 17000, MAD, 'ant', 'bra', lambda x, y, z: ss(3.7, 4.9, y) * .75)

# ================= dragão enrolado no tronco, cabeça por cima do ombro =================
def vol(a, y, k=0.): r = 1. + k; return V(np.sin(a) * (4.05 + r - .02 * (y - 7) ** 2), y, np.cos(a) * (3.05 + r))
C = [vol(np.radians(200) + t * np.radians(505), 3.4 + 6.4 * t, -.25) for t in np.linspace(0, 1, 26)]
C = C[:-1] + [V(.3, 10.3, 4.35), V(1.9, 11.0, 4.35), V(3.2, 12.0, 3.9), V(3.8, 13.1, 3.1), V(3.75, 14.0, 2.9)]
C = cat(C, 96); T = np.linspace(0, 1, 96); CR = (.50 + .55 * ss(0, .35, T)) * (1 - .12 * ss(.8, 1, T)); AC = np.concatenate([[0], np.cumsum(np.linalg.norm(np.diff(C, axis=0), axis=1))])
from scipy.spatial import cKDTree
_f = cat(C, 1200); _a = np.interp(np.linspace(0, 95, 1200), np.arange(96), AC); _r = np.interp(np.linspace(0, 95, 1200), np.arange(96), CR); _t = np.gradient(_f, axis=0); _t /= np.linalg.norm(_t, axis=1)[:, None]; _o = np.zeros_like(_f); _o[0] = nz(_f[0] * V(1, 0, 1))
for _i in range(len(_f)): _q = _o[max(_i - 1, 0)]; _o[_i] = nz(_q - _t[_i] * _q.dot(_t[_i]))
_u = np.cross(_t, _o); KD = cKDTree(_f)
def f_drag(x, y, z):
    p = np.stack([x, y, z], 1); q, i = KD.query(p, distance_upper_bound=4.); far = ~np.isfinite(q); i = np.where(far, 0, i); d = p - _f[i]; o, u = (d * _o[i]).sum(1), (d * _u[i]).sum(1); a = np.arctan2(u, o); s = _a[i]; r = _r[i]
    # feixes trançados de madeira, com placas no dorso
    b = np.abs(np.sin(a * 3.5 + s * .95)); esc_ = np.abs(((s * 1.15 + .35 * np.cos(a * 2)) % 1) - .5); rr = r * (.84 + .24 * b ** .7) + .04 * ss(.1, .5, esc_); dor = 0
    e = (np.sqrt(o * o + u * u + np.maximum(q * q - o * o - u * u, 0)) - rr - dor) * .72; return np.where(far, 3.2, e).astype(F)
O.add('dragao', lambda x, y, z: f_drag(x, y, z) + entalhe(x, y, z, 1.4, .03), [-6.8, 1.6, -6.4, 6.8, 14.6, 6.2], .10, 34000, DRA, 'raiz')
# cabeça do dragão de madeira: focinho comprido em gancho, chifres de galho, dentes
HC = V(3.75, 14.0, 3.25); HR = ry(-10) @ rx(8); H = []
H = [elip((0, .25, -.1), (1.0, .92, 1.25)), membro((0, .22, .6), (0, .05, 2.7), (.78, .50), sz=.8), elip((0, .10, 2.75), (.58, .46, .55)), fita(cat([(0, .35, 2.5), (0, .85, 3.25), (0, 1.35, 3.35), (0, 1.62, 3.0)], 12), .36 * (1 - np.linspace(0, 1, 12)) ** .7 + .05), esp(elip((.62, .72, .55), (.36, .28, .62), rx(-8)))]
hs = une(H, .25); hb = elip((0, -.40, 1.75), (.95, .20, 1.75))
mand = une([membro((0, -.75, -.1), (0, -1.08, 2.45), (.60, .34), sz=.62), esp(membro((.55, -.45, -.3), (.45, -.92, 1.4), (.34, .22)))], .2)
bar = une([esp(chifre((.5, -.8, .1), (.95, -1.7, -.2), (.85, -2.5, -.9), .24)), chifre((0, -1.1, 1.8), (0, -1.9, 2.2), (0, -2.5, 1.7), .22)], .05)
dch = une([esp(fita(cat([(.52, .85, -.3), (.95, 1.75, -1.0), (1.05, 2.45, -2.1), (1.35, 3.2, -2.9)], 12), .30 * (1 - np.linspace(0, 1, 12)) ** .75 + .03)), esp(chifre((.98, 1.9, -1.2), (1.45, 2.3, -1.2), (1.75, 2.95, -.95), .17)), esp(chifre((.9, .2, -.5), (1.6, .35, -1.2), (2.0, .2, -2.2), .30)), esp(chifre((.8, -.3, -.6), (1.4, -.55, -1.3), (1.6, -.9, -2.2), .26))], .06)
hol = esp(elip((.70, .42, .85), (.30, .20, .34), rz(12)))
fh = lambda x, y, z: smax(smax(junta(junta(hs, mand, .1), junta(bar, dch, .05), .12)(x, y, z), -hb(x, y, z), .06), -hol(x, y, z), .06) + entalhe(x, y, z, 1.8, .025)
O.add('dragcab', move(fh, HC, HR), [HC[0] - 3, HC[1] - 3.4, HC[2] - 4, HC[0] + 3, HC[1] + 4.2, HC[2] + 4.2], .062, 22000, DRA, 'drag')
O.add('dragolho', move(esp(elip((.66, .42, .80), (.20, .16, .22))), HC, HR), [HC[0] - 1.2, HC[1] - .3, HC[2] - .2, HC[0] + 1.2, HC[1] + 1.1, HC[2] + 1.7], .04, 500, OLHO, 'drag')
dd = []
for s in (1, -1):
    for i in range(5): z = .9 + .42 * i; l = [.30, .24, .34, .26, .42][i]; dd += [chifre((s * (.50 - .03 * i), -.12, z), (s * (.52 - .03 * i), -.12 - l * .6, z + .02), (s * (.48 - .03 * i), -.12 - l, z - .05), .10, .01), chifre((s * (.40 - .02 * i), -.90 - .02 * i, z - .1), (s * .42, -.90 + l * .5, z - .08), (s * .42, -.88 + l * .8, z - .14), .085, .01)]
O.add('dragdente', move(une(dd), HC, HR), [HC[0] - 1.2, HC[1] - 1.6, HC[2] - .2, HC[0] + 1.6, HC[1] + .6, HC[2] + 3.4], .035, 3500, DENTE, 'drag')
if __name__ == '__main__':
    so = sys.argv[2].split(',') if len(sys.argv) > 2 and sys.argv[2] != '-' else None; RED = float(sys.argv[3]) if len(sys.argv) > 3 else 1.
    if so: so = [q['nome'] for q in O.p if any(q['nome'].startswith(k) for k in so)]
    for q in O.p: q['tris'] = int(q['tris'] * RED)
    grava(sys.argv[1], O.faz(so), OSSOS)
