"""Dragão de Madeira do Hashirama (Mokuryū). Referências: as estátuas oficiais que o Stark mandou (FiguartsZERO e Tsume): tromba de elefante em anéis
que sobe e enrola na ponta, olho amarelo sem pupila, juba de folhas de madeira, presas no queixo, corpo de lascas soltas sobre um miolo liso, braços com garras.
Cabeça na origem olhando +Z, corpo reto pra -Z em ossos c0, c1... a cada PASSO (o mesmo de dragao.py). Uma unidade = 1,49 da página antiga."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from esc import *
L, PASSO = 16.9, .65; NB = int(L / PASSO) + 1
MAD, LASCA, DENTE, GOELA, OLHO, TROMBA = range(6)
O = Obra(1.6); OSSOS = {'raiz': ((0, 0, 0), None), 'cab': ((0, 0, -.2), 'raiz'), 'jaw': ((0, -.30, -.15), 'cab'), 'tr1': ((0, .75, 1.9), 'cab'), 'tr2': ((0, 1.75, 3.0), 'tr1'), 'tr3': ((0, 2.55, 3.75), 'tr2')}
for i in range(NB): OSSOS[f'c{i}'] = ((0, 0, -.35 - i * PASSO), 'raiz')
for s, x in (('E', 1), ('D', -1)): OSSOS['p' + s] = ((.85 * x, -.25, -4.2), 'c6'); OSSOS['m' + s] = ((2.15 * x, -1.15, -4.55), 'p' + s); OSSOS['g' + s] = ((2.35 * x, -1.75, -3.35), 'm' + s)
def veio(x, y, z, p=.035, f=1.): return p * 1.5 * np.abs(ruido(x * 5.2 * f, y * 5.2 * f, z * .55 * f + 7)) + p * .7 * np.abs(ruido(x * 11 * f, y * 11 * f, z * 1.1 * f))
def folha(A, B, C, w, ch=.34, lado=(0, 1, 0), n=15):
    """lâmina de madeira: estreita na raiz, larga no meio, ponta fina, com quilha e veios que correm até a ponta"""
    P = bez(A, B, C, n); D = P[1:] - P[:-1]; Ls = np.linalg.norm(D, axis=1); dn = D / Ls[:, None]; ac = np.concatenate([[0], np.cumsum(Ls)]) / Ls.sum(); u = np.broadcast_to(np.asarray(lado, float), D.shape); u = u - dn * (u * dn).sum(1)[:, None]; u = u / np.linalg.norm(u, axis=1)[:, None]; W = np.cross(dn, u); fase = float(np.sum(np.abs(A)) * 7)
    lo, hi = P.min(0) - w * 1.5, P.max(0) + w * 1.5
    def f(x, y, z):
        bx = np.maximum(np.maximum(lo[0] - x, x - hi[0]), 0); by = np.maximum(np.maximum(lo[1] - y, y - hi[1]), 0); bz = np.maximum(np.maximum(lo[2] - z, z - hi[2]), 0); o = np.sqrt(bx * bx + by * by + bz * bz) + w; k = o < w + .3
        if not k.any(): return o
        X, Y, Z = x[k], y[k], z[k]; b = np.full(X.shape, 9., F)
        for i in range(n - 1):
            a0, a1, a2 = X - P[i, 0], Y - P[i, 1], Z - P[i, 2]; h = (a0 * dn[i, 0] + a1 * dn[i, 1] + a2 * dn[i, 2]); q = cl(h / Ls[i]); e = h - q * Ls[i]; t = ac[i] + (ac[i + 1] - ac[i]) * q; p = a0 * u[i, 0] + a1 * u[i, 1] + a2 * u[i, 2]; v = a0 * W[i, 0] + a1 * W[i, 1] + a2 * W[i, 2]
            r = w * (.55 + 1.05 * t) * np.clip((1 - t) * 1.75, 0, 1) ** .9 + .014; pp = p / r; g = r * ch * np.maximum(1 - np.abs(pp) ** 1.6, 0) + .024 - .016 * np.abs(np.sin(pp * 7.5 + fase + t * 2)) * (1 - t)
            d = np.where(np.abs(pp) < 1, (np.abs(v) - g) * .75, np.sqrt((np.abs(p) - r) ** 2 + np.maximum(np.abs(v) - .022, 0) ** 2)); b = np.minimum(b, np.maximum(d, np.abs(e) * .9 - .02 * (np.abs(e) > 0)) if i in (0,) else np.where(np.abs(e) > 1e-6, np.sqrt(np.maximum(d, 0) ** 2 + e * e) + np.minimum(d, 0) * 0, d))
        o = o.copy(); o[k] = b; return o
    return f
# ================= cabeça =================
cran = une([elip((0, .28, -.35), (1.08, .92, 1.10)), membro((0, .30, .2), (0, .36, 1.95), (.92, .64), sz=.86), esp(elip((.62, .10, .75), (.52, .42, .85), ry(-10)))], .35)
sobr = esp(fita(cat([(.34, .98, 1.62), (.66, 1.02, 1.20), (.98, 1.05, .70), (1.10, 1.12, .10), (1.06, 1.22, -.5)], 16), np.array([.12, .17, .21, .24, .25, .26, .26, .26, .25, .25, .24, .23, .22, .21, .20, .18]), .8, (0, 1, 0)))
palp = esp(une([fita(np.array([(.80 + .16 * np.cos(q) * .3 + .10, .66 + r * .72 * np.sin(q), .92 + r * 1.05 * np.cos(q)) for q in np.linspace(0, 2 * np.pi, 22)]) - np.array([k, 0, 0]), .075) for r, k in ((.53, .02), (.70, .06))], .02))
orb = esp(elip((.98, .66, .92), (.34, .25, .36), ry(14))); olho = esp(elip((.80, .66, .90), (.29, .245, .34), ry(14)))
orb2 = esp(une([elip((1.02, .66, .98), (.42, .30, .46), ry(24)), elip((.86, .66, 1.30), (.22, .22, .40), ry(20))], .1))
masc = une([esp(fita(cat([(.98, .30, .35), (1.10, -.05, .20), (1.02, -.32, .25)], 9), .20, .6, (0, 0, 1))), esp(fita(cat([(.62, .20, 1.95), (.86, .10, 1.30), (1.04, .18, .60), (1.12, .42, -.10)], 14), .13, .7, (0, 1, 0)))], .08)
rug = une([esp(fita(bez((.10, 1.0, 1.15 - .24 * i), (.40, 1.03, 1.10 - .24 * i), (.62, .98, 1.02 - .24 * i), 8), .075)) for i in range(4)], .02)
ceu = elip((0, -.36, 1.05), (.62, .36, 1.45)); narina = esp(elip((.52, .34, 2.10), (.10, .13, .16)))
nuca = une([esp(fita(cat([(.25 + .28 * i, 1.12 - .16 * i, .2), (.34 + .32 * i, 1.12 - .20 * i, -.6), (.30 + .28 * i, .98 - .16 * i, -1.5)], 9), .17, .7, (1, 0, 0))) for i in range(3)], .04)
def f_cab(x, y, z):
    d = smin(cran(x, y, z), masc(x, y, z), .12); d = smin(d, nuca(x, y, z), .06); d = smin(d, rug(x, y, z), .05); d = smax(d, -orb(x, y, z), .05); d = smin(d, palp(x, y, z), .04); d = smax(d, -orb2(x, y, z), .04); d = smin(d, sobr(x, y, z), .10)
    d = smax(d, -ceu(x, y, z), .08); d = smax(d, -narina(x, y, z), .05); return d + veio(x, y, z, .055)
O.add('cabeca', f_cab, [-1.5, -1.0, -1.7, 1.5, 1.7, 2.8], .040, 24000, MAD, 'cab', 'c0', lambda x, y, z: ss(-.5, -1.3, z))
O.add('olhos', olho, [-1.3, .3, .4, 1.3, 1.0, 1.4], .03, 1400, OLHO, 'cab')
# tromba: anéis grossos, sobe e enrola pra baixo na ponta; três ossos pra ela ondular
TP = cat([(0, .34, 1.35), (0, .62, 2.05), (0, 1.15, 2.72), (0, 1.85, 3.12), (0, 2.45, 3.55), (0, 2.72, 4.15), (0, 2.48, 4.70), (0, 1.98, 4.80), (0, 1.66, 4.52)], 900); TA = np.concatenate([[0], np.cumsum(np.linalg.norm(np.diff(TP, axis=0), axis=1))]); TT = TA / TA[-1]
_q = np.abs(((TA / (.27 - .10 * TT) + .42 * np.sin(TA * 2.3) + .20 * np.sin(TA * 5.9)) % 1) - .5) * 2; TR = (.74 - .36 * ss(0, .75, TT) - .06 * TT) * (1.04 - (.075 + .045 * np.sin(TA * 5.1 + 1) + .03 * np.sin(TA * 9.7)) * (1 - _q) ** 1.6) * np.where(TT > .97, np.sqrt(np.maximum(1 - ((TT - .97) / .03) ** 2, .02)), 1)
sulcoT = fita((TP - np.stack([0 * TT, np.gradient(TP[:, 2]), -np.gradient(TP[:, 1])], 1) / np.linalg.norm(np.gradient(TP, axis=0), axis=1)[:, None] * (TR * .95)[:, None])[::12], .14)
from scipy.spatial import cKDTree
KT = cKDTree(TP)
def tromba(x, y, z):   # pela linha do meio, ponto a ponto: os anéis ficam fundos de verdade
    q, i = KT.query(np.stack([x, y, z], 1)); return ((np.sqrt(np.maximum(q * q - x * x, 0) + (x / .94) ** 2) - TR[i]) * .7).astype(F)
f_tr = lambda x, y, z: smax(tromba(x, y, z), -sulcoT(x, y, z), .10) + .014 * np.abs(ruido(x * 9, y * 5, z * 5)) + .035 * np.abs(ruido(x * 2.6, y * 6, z * 6))
def tt(x, y, z): return TT[KT.query(np.stack([x, y, z], 1))[1]]
CT = [0., .30, .58, 1.01]
for i, (o1, o2) in enumerate((('cab', 'tr1'), ('tr1', 'tr2'), ('tr2', 'tr3'))):   # corta por onde passa a linha, não por plano
    a, b = CT[i], CT[i + 1]; Pq = TP[(TT >= a - .03) & (TT <= b + .03)]; lo, hi = Pq.min(0) - .95, Pq.max(0) + .95
    O.add(f'tromba{i}', f_tr, [*lo, *hi], .036, 9000, TROMBA, o1, o2, linha=lambda x, y, z: np.interp(tt(x, y, z), TT, cl(1 - (1 - _q) ** 3 * 1.1)), peso=(lambda a, b: lambda x, y, z: ss(a + (b - a) * .15, b, tt(x, y, z)))(a, b)); O.p[-1]['faixa'] = (a, b)
# dentes de cima: cones curtos e grossos, um de cada jeito
r_ = np.random.default_rng(3); dt = []
for s in (1, -1):
    for i in range(7):
        z = 2.02 - .27 * i; xx = np.interp(z, [.3, 1.2, 2.05], [.78, .66, .40]); l = r_.uniform(.26, .46); w = r_.uniform(.10, .145); dt.append(chifre((s * xx, -.02, z), (s * xx * 1.08, -.06 - l * .6, z + .05), (s * xx * 1.02, -.06 - l, z + .02), w, .02, .75))
O.add('dentesC', une(dt), [-1.1, -.8, .1, 1.1, .2, 2.4], .026, 4200, DENTE, 'cab')
gol = lambda x, y, z: elip((0, -.22, .55), (.74, .52, .95))(x, y, z) + .035 * np.cos(np.sqrt(x * x + (y + .25) ** 2) * 26)
O.add('goela', gol, [-.9, -.9, -.6, .9, .5, 1.6], .035, 5000, GOELA, 'cab', 'jaw', lambda x, y, z: ss(-.1, -.6, y) * .5)
# ---- queixo: duas tiras grossas que descem da bochecha e se juntam na ponta, presas grandes ----
tiras = une([esp(fita(cat([(1.02, .02, -.10), (1.06, -.42, .45), (.90, -.74, 1.10), (.62, -.86, 1.80), (.22, -.84, 2.22)], 18), np.linspace(.27, .20, 18) * (1 - .12 * np.abs(np.sin(np.linspace(0, 16, 18)))), .75, (0, 1, 0))), esp(fita(cat([(.70, -.42, -.2), (.74, -.82, .45), (.60, -1.06, 1.10), (.40, -1.10, 1.75), (.12, -1.02, 2.20)], 18), .20, .8, (0, 1, 0)))], .05)
jw = une([membro((0, -.72, -.1), (0, -.86, 1.95), (.78, .46), sz=.46), elip((0, -.82, 2.0), (.50, .26, .34))], .2); sulco = elip((0, -.44, .95), (.52, .20, 1.20))
qx = une([chifre((0, -1.0, 2.05), (0, -1.45, 2.42), (0, -1.75, 2.35), .19, .012), esp(chifre((.34, -1.02, 1.75), (.52, -1.42, 1.72), (.60, -1.72, 1.35), .16, .012)), esp(chifre((.55, -1.0, 1.05), (.82, -1.45, .85), (.95, -1.72, .30), .17, .012))], .04)
O.add('jaw', lambda x, y, z: smin(smin(smax(jw(x, y, z), -sulco(x, y, z), .08), tiras(x, y, z), .08), qx(x, y, z), .08) + veio(x, y, z, .04), [-1.5, -2.0, -.9, 1.5, .35, 2.8], .038, 15000, MAD, 'jaw', 'cab', lambda x, y, z: ss(.30, -.45, z) * .55 + ss(-.35, .05, y) * .4)
O.add('lingua', fita(cat([(0, -.62, .0), (0, -.55, .8), (0, -.58, 1.35), (0, -.40, 1.75)], 12), np.linspace(.26, .10, 12), .4, (1, 0, 0)), [-.5, -.9, -.4, .5, -.1, 2.1], .035, 1400, GOELA, 'jaw')
pr = [esp(chifre((.36, -.80, 2.02), (.52, -.10, 2.42), (.46, .62, 2.30), .245, .015, .7))]
for s in (1, -1):
    for i in range(6): z = 1.72 - .27 * i; xx = np.interp(z, [.3, 1.1, 1.75], [.74, .62, .44]); l = r_.uniform(.20, .40); pr.append(chifre((s * xx, -.70, z), (s * xx * 1.05, -.62 + l * .5, z + .04), (s * xx, -.62 + l, z + .01), r_.uniform(.09, .13), .02, .75))
for x in (-.16, .02, .18): pr.append(chifre((x, -.72, 2.18), (x * 1.1, -.48, 2.26), (x * 1.1, -.36 + abs(x), 2.24), .09, .015, .8))
O.add('dentesB', une(pr), [-1.1, -1.1, 0, 1.1, .8, 2.8], .028, 5200, DENTE, 'jaw')
# ---- juba de folhas de madeira ----
rng = np.random.default_rng(21); FO = []; FO2 = []
for s in (1, -1):   # os dois "chifres" da sobrancelha e as folhas do lado
    for (A, B, C, w) in [((.92, 1.10, .15), (1.25, 1.75, -.90), (1.55, 2.55, -2.35), .27), ((1.05, .80, -.25), (1.75, 1.15, -1.0), (2.35, 1.35, -2.45), .30), ((1.10, .38, -.30), (1.95, .45, -.85), (2.60, .30, -2.20), .31), ((1.08, -.05, -.30), (1.80, -.25, -.90), (2.30, -.65, -2.05), .28), ((.95, -.45, -.35), (1.45, -.85, -.95), (1.75, -1.45, -1.95), .25), ((.45, 1.18, -.35), (.62, 2.0, -1.25), (.75, 2.75, -2.75), .27), ((.75, .95, -.95), (1.35, 1.55, -1.8), (1.75, 1.85, -3.2), .25), ((.98, .30, -1.05), (1.65, .55, -1.9), (2.05, .45, -3.2), .26), ((.80, -.35, -1.1), (1.35, -.75, -1.9), (1.60, -1.15, -2.95), .23)]:
        j = rng.normal(0, .07, 3); k = V(s, 1, 1); d = nz(np.cross(V(*C) - V(*A), (0, 0, 1))); FO.append(folha(V(*A) * k, (V(*B) + j) * k, (V(*C) + j * 2.4) * k, w * rng.uniform(.92, 1.12), .30, d * k))
FO.append(folha((0, 1.15, -.15), (0, 2.05, -.85), (.08, 2.95, -2.15), .27, .36, (1, 0, 0))); FO.append(folha((-.05, 1.05, -1.1), (-.05, 1.9, -2.0), (-.12, 2.35, -3.5), .25, .36, (1, 0, 0)))
juba = une(FO, .03)
O.add('juba', lambda x, y, z: juba(x, y, z) + veio(x, y, z, .008, 1.6), [-3, -1.8, -3.9, 3, 3.3, .7], .040, 26000, LASCA, 'cab', 'c2', lambda x, y, z: ss(-1.0, -3.6, z) * .7)
# ================= corpo: miolo liso, casca de lascas em camadas, pontas soltas =================
def raio(s): s = cl(s); return np.where(s < .5, .80 + .16 * ss(0, .22, s), .96 * np.maximum(1 - (s - .5) / .5, 0) ** .8 + .03)
NF = 11; _r = np.random.default_rng(8); FA = _r.uniform(0, 1, (4, NF)); FC = _r.uniform(1.25, 2.3, (4, NF)); FH = _r.uniform(.6, 1.3, (4, 64, NF))
def casca(x, y, z, cam, n0):
    d = -.35 - z; r = raio(d / L); a = np.arctan2(x, y) + (.10 * d if cam else -.07 * d) + .5 * cam; u = (a / (2 * np.pi) * NF) % NF; i = np.floor(u).astype(int) % NF; fu = u - np.floor(u)
    q = d / FC[cam, i] + FA[cam, i] * 3 + 2; j = np.floor(q).astype(int) & 63; fq = q - np.floor(q); h = FH[cam, j, i]
    rag = .82 + .15 * np.sin(fu * 9 + j * 2.1) * (.5 + .5 * np.sin(i * 1.7 + j)); viva = ss(rag + .035, rag, fq)   # a ponta de trás acaba rasgada
    lado = ss(0, .13, fu) * ss(1, .87, fu); return (n0 + .20 * fq ** 1.6 * h) * viva * lado * np.where(h > .72, 1, .15)
def f_corpo(x, y, z):
    d = -.35 - z; r = raio(d / L); q = np.sqrt(x * x + y * y); k = cl(r / .8); m = np.maximum(casca(x, y, z, 0, .07), casca(x, y, z, 1, .13)); return (q - r * .90 - m * k) * .55
LA = []; dz = 1.7
while dz < L - 1.2:   # lascas que se soltam do corpo, mais no dorso
    n = 1 + (_r.random() < .55)
    for _ in range(n):
        a = _r.normal(0, 1.15); r = float(raio(dz / L)); k = r / .96; l = _r.uniform(.75, 1.7) * k; o = V(np.sin(a), np.cos(a), 0); z = -.35 - dz; LA.append((z, l, folha(o * r * .82 + V(0, 0, z), o * (r + .20 * k) + V(0, 0, z - l * .5), o * (r + _r.uniform(.45, .95) * k) + V(_r.uniform(-.15, .15), 0, z - l), .20 * k * _r.uniform(.8, 1.3), .36, (np.cos(a), -np.sin(a), 0))))
    dz += _r.uniform(.28, .52)
def lascas(x, y, z):
    o = np.full(x.shape, 3., F)
    for z0, l, f in LA:
        k = (z < z0 + .5) & (z > z0 - l - .4)
        if k.any(): o[k] = np.minimum(o[k], f(x[k], y[k], z[k]))
    return o
fc = lambda x, y, z: smin(f_corpo(x, y, z), lascas(x, y, z), .06) + veio(x, y, z, .028)
for i in range(NB - 1):
    z1 = -.35 - i * PASSO; z0 = z1 - PASSO; fim = i == NB - 2; R = float(np.max(raio((-.35 - np.array([z0, z1])) / L))) + .35
    O.add(f'corpo{i}', (lambda z0, z1: lambda x, y, z: np.maximum(fc(x, y, z), np.maximum(z - z1 - .012, z0 - .012 - z)))(z0, z1), [-R - .8, -R - .7, z0 - .06, R + .8, R + .9, z1 + .06], .036, 4600, LASCA, f'c{i}', f'c{i + 1}', (lambda z0, z1: lambda x, y, z: cl((z1 - z) / (z1 - z0)))(z0, z1))
    O.p[-1].update(liso=fc, tampas=(z1 + .012, z0 - .012) if not fim else (z1 + .012,))
# ================= braços com garras, nodosos como raiz =================
for s, n in ((1, 'E'), (-1, 'D')):
    W = lambda g, s=s: g if s > 0 else (lambda x, y, z: g(-x, y, z)); bx = lambda b, s=s: b if s > 0 else [-b[3], b[1], b[2], -b[0], b[4], b[5]]
    om = une([elip((.95, -.25, -4.2), (.52, .62, .72)), membro((.95, -.35, -4.25), (2.15, -1.15, -4.55), (.44, .31)), elip((1.50, -.62, -4.5), (.45, .40, .40)), folha((1.7, -.75, -4.7), (2.2, -.7, -5.2), (2.5, -.35, -6.0), .20), folha((1.1, -.0, -4.5), (1.5, .35, -5.0), (1.8, .6, -5.8), .18)], .16)
    an = une([membro((2.15, -1.15, -4.55), (2.35, -1.75, -3.35), (.33, .24)), elip((2.18, -1.18, -4.52), (.38, .36, .38)), elip((2.24, -1.35, -4.1), (.34, .30, .45)), folha((2.2, -1.2, -4.7), (2.5, -1.2, -5.2), (2.7, -1.0, -5.75), .16)], .14)
    G = V(2.35, -1.75, -3.25); de = [elip(G + V(0, -.05, .1), (.40, .26, .38))]
    for k, (dx, l) in enumerate([(-.42, .85), (-.14, 1.05), (.16, 1.05), (.44, .88)]): a = G + V(dx * .6, .02, .3); b = G + V(dx * 1.25, .22, .3 + l * .48); c = G + V(dx * 1.45, -.12, .3 + l * .85); e = G + V(dx * 1.4, -.62, .3 + l * .98); de += [membro(a, b, (.15, .135)), elip(b, (.17,) * 3), membro(b, c, (.13, .12)), elip(c, (.145,) * 3), chifre(c, (c + e) / 2 + V(0, .05, .14), e, .135, .012, .7)]
    a = G + V(-.34, -.10, .0); b = G + V(-.62, -.30, .30); e = G + V(-.60, -.80, .52); de += [membro(a, b, (.15, .13)), elip(b, (.15,) * 3), chifre(b, (b + e) / 2 + V(0, 0, .12), e, .13, .012, .7)]
    O.add('ombro' + n, W(lambda x, y, z, f=om: f(x, y, z) + veio(z, y, x, .035)), bx([.2, -1.7, -6.2, 2.8, .9, -3.3]), .038, 7000, LASCA, 'p' + n, 'c6', W(lambda x, y, z: ss(1.15, .75, x)))
    O.add('ante' + n, W(lambda x, y, z, f=an: f(x, y, z) + veio(x, y, z, .03)), bx([1.6, -2.3, -6.0, 3.0, -.7, -3.0]), .036, 5000, MAD, 'm' + n, 'p' + n, W(lambda x, y, z: ss(-4.35, -4.75, z) * .5))
    dd = une(de, .05); O.add('garra' + n, W(lambda x, y, z, f=dd: f(x, y, z) + veio(x, y, z, .02, 1.6)), bx([1.4, -2.9, -3.8, 3.3, -1.2, -1.7]), .030, 8000, MAD, 'g' + n, 'm' + n, W(lambda x, y, z: ss(-3.2, -3.5, z) * .6))
if __name__ == '__main__':
    so = sys.argv[2].split(',') if len(sys.argv) > 2 and sys.argv[2] != '-' else None; RED = float(sys.argv[3]) if len(sys.argv) > 3 else 1.
    if so: so = [q['nome'] for q in O.p if any(q['nome'].startswith(k) for k in so)]
    for q in O.p: q['tris'] = int(q['tris'] * RED)
    P = O.faz(so)
    for q in P:   # cada pedaço da tromba fica só com a sua faixa
        f = next(p.get('faixa') for p in O.p if p['nome'] == q['nome'])
        if f:
            t = tt(*q['v'].T); k = (t[q['t']].mean(1) >= f[0]) & (t[q['t']].mean(1) < f[1]); T = q['t'][k]; us, iv = np.unique(T, return_inverse=True); q['t'] = iv.reshape(-1, 3)
            for c in ('v', 'n', 'ao', 'fi', 'qu', 'li', 'w'): q[c] = q[c][us]
    grava(sys.argv[1], P, OSSOS)
