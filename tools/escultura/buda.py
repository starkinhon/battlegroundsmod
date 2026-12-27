"""Buda de Mil Mãos do Hashirama (Shinsu Senju): estátua sentada de mãos postas, mandorla em volta e o leque de braços que sai de trás, em três degraus, com os lados fechando pra frente.
Medidas do buda antigo mantidas: topo onde o Hashirama pisa em y = 17.2, z = .5; chão em y = 0. Frente em +Z. Ossos do leque: k<fileira>_<nó>; os braços de ataque ficam em peças próprias (vaga<i>) e o caminho deles vai nos ossos v<i>_<ponto>."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from esc import *
O = Obra(4.)
OSSOS = {'raiz': ((0, 0, 0), None), 'cab': ((0, 11.6, -.2), 'raiz'), 'anE': ((4.55, 5.7, 1.9), 'raiz'), 'anD': ((-4.55, 5.7, 1.9), 'raiz'), 'leq': ((0, 2, -3.5), 'raiz')}
MAD, MANTO, CAB, ARO, BRA, CORDA, ATA = 0, 1, 2, 3, 4, 5, 6   # 7 e 8 = mãos de ataque D e E; 10 em diante = braços que saem do leque pra atacar
def goiva(x, y, z, f=1., p=.045): return p * np.abs(ruido(x * 1.5 * f, y * .34 * f, z * 1.5 * f + 7)) + p * .5 * np.abs(ruido(x * 3.4 * f, y * .8 * f, z * 3.4 * f))
def cris(t, a=.75): c = np.abs(np.sin(t)); return c ** a          # dobra de pano: crista redonda, vinco fino
# ================= corpo e manto =================
peito = une([elip((0, 8.5, -.1), (3.35, 2.5, 2.05)), elip((0, 5.2, .1), (3.0, 3.0, 2.15)), esp(elip((3.2, 9.35, -.15), (1.75, 1.45, 1.6), rz(-18))), membro((0, 9.9, -.3), (0, 12.2, -.2), (1.45, 1.0))], 1.1)
manga = esp(une([membro((3.95, 9.2, -.1), (4.55, 5.7, 1.9), (1.45, 1.50)), elip((4.5, 5.6, 1.75), (1.45, 1.35, 1.55))], .6))
colo = junta(esp(une([membro((1.6, 1.7, .2), (5.3, 1.2, 2.3), (2.0, 1.55), sz=.9), elip((5.35, 1.15, 2.2), (2.15, 1.75, 2.0)), membro((5.1, 1.0, 2.7), (-1.2, .75, 4.6), (1.35, 1.05), sz=.85)], .5)), elip((0, 1.2, 2.2), (3.6, 1.7, 2.9)), .7)
def f_corpo(x, y, z):
    ax = np.abs(x); d = smin(peito(x, y, z), manga(x, y, z), .45)
    r = np.sqrt((ax - .2) ** 2 + (y - 12.9) ** 2 + (z * .9 - .3) ** 2) + .22 * ruido(x * .5, y * .4, z * .5); k = ss(2.2, 3.0, r) * ss(4.6, 6.2, y)   # as listras do ombro: arcos em volta do pescoço
    d = d - .20 * cris(r * 3.05) * k
    u = y * .55 + ax * .35 - z * .35 + .5 * ruido(x * .35, y * .3, z * .35 + 3); k2 = ss(6.6, 5.2, y); d = d - .17 * cris(u * 3.0) * k2
    v = lambda: smax(ax * 1.05 - (y - 8.2) * .52, 8.2 - y, .2)                      # decote em V fundo no peito
    dec = np.maximum(v(), 1.0 - z); return smax(d, -np.maximum(dec, -(d + .22)), .06) + goiva(x, y, z, 1., .035)
O.add('corpo', f_corpo, [-6.8, 1.2, -2.8, 6.8, 11.6, 4.0], .092, 30000, MANTO, 'raiz')
def f_colo(x, y, z):
    ax = np.abs(x); d = colo(x, y, z); a = np.arctan2(x, z + 1.4); r = np.sqrt(x * x * .8 + (z + 1.4) ** 2); t = (y - .050 * x * x) * 2.9 - .55 * ax - .35 * z + 1.5 * ruido(x * .33, y * .3, z * .33); return d - .27 * cris(t) - .07 * cris(t * 2.3 + 1. + .6 * ruido(x, y, z)) + goiva(x, y, z, 1., .035)
O.add('colo', f_colo, [-8.1, -.8, -2.8, 8.1, 4.2, 6.6], .098, 24000, MANTO, 'raiz')
# pano que escorre no meio do colo até o chão, em pregas
def f_pano(x, y, z): t = cl((2.4 - y) / 3.2); w = 1.15 + 1.5 * t; zz = 4.35 + 1.1 * t ** .7 - .10 * x * x / (1 + t) + .16 * np.sin(x * 5.2 + .8 * np.sin(y * 1.3)) * (.4 + t); return smax(np.abs(z - zz) - .17, np.maximum(np.abs(x) - w, np.maximum(y - 2.4, -.8 - y)), .1) * .72
O.add('pano', f_pano, [-3.1, -.8, 2.6, 3.1, 2.6, 6.2], .075, 6500, MANTO, 'raiz')
# pescoço com as três dobras de buda
O.add('pescoco', lambda x, y, z: membro((0, 8.4, .25), (0, 12.5, -.05), lambda t: 1.55 - .75 * ss(0, .62, t))(x, y, z) - .055 * cris((y - .12 * z) * 5.6) * ss(9.7, 10.2, y), [-2.2, 8, -1.8, 2.2, 12.5, 2.2], .07, 6000, MAD, 'raiz')
# antebraços e mãos postas
def lado(nome, f, b, c, tris, mat, o, o2=None, w=None):
    for n, s in (('E', 1), ('D', -1)):
        l = lambda g, s=s: None if g is None else (g if s > 0 else (lambda x, y, z: g(-x, y, z))); O.add(nome + n, l(f), b if s > 0 else [-b[3], b[1], b[2], -b[0], b[4], b[5]], c, tris, mat, o + n if o in ('an',) else o, o2, l(w))
ant = une([membro((4.5, 5.7, 1.9), (.62, 6.75, 5.05), (1.02, .58)), elip((3.3, 6.05, 2.95), (1.25, .85, .85), rz(-15) @ ry(38))], .3)
gola = lambda x, y, z: smax(membro((4.6, 5.65, 1.8), (2.6, 6.2, 3.45), (1.45, 1.38))(x, y, z), -membro((4.6, 5.65, 1.8), (2.2, 6.3, 3.75), (1.2, 1.12))(x, y, z), .05)
def f_man(x, y, z): return smin(gola(x, y, z), elip((3.7, 4.6, 2.4), (.85, 1.7, .75), rz(12))(x, y, z), .4) - .11 * cris((x * .6 + y * .75 + .3 * ruido(x, y, z)) * 4.2)
lado('manga', f_man, [1.4, 2.4, .2, 6.6, 7.9, 5.2], .075, 9000, MANTO, 'an')
M = [elip((.34, 7.30, 5.15), (.27, .82, .55)), membro((.45, 6.6, 5.0), (.36, 7.2, 5.12), (.50, .45), sz=.95)]
for i in range(4):
    zz = 5.50 - .27 * i; L = [1.42, 1.72, 1.62, 1.22][i]; M += [membro((.27, 7.75, zz), (.17, 7.75 + L * .55, zz + .03), (.165, .155), sz=.95), membro((.17, 7.75 + L * .55, zz + .03), (.115, 7.75 + L, zz + .02), (.155, .105))]
M += [membro((.36, 6.95, 5.6), (.22, 7.75, 5.82), (.19, .16)), membro((.22, 7.75, 5.82), (.15, 8.3, 5.78), (.16, .11))]
mao = une(M, .055)
lado('antebraco', lambda x, y, z: np.maximum(smin(ant(x, y, z), mao(x, y, z), .22), .012 - x) + goiva(x, y, z, 1.6, .02), [0, 4.4, 1.0, 5.8, 9.9, 6.5], .056, 14000, MAD, 'an')
# corda trançada dos dois lados
def tranca(P, r, n):
    C = cat(P, 90); T = np.gradient(C, axis=0); T /= np.linalg.norm(T, axis=1)[:, None]; u = np.cross(T, V(0, .3, 1)); u /= np.linalg.norm(u, axis=1)[:, None]; w = np.cross(T, u); s = np.linspace(0, 1, 90) * n * 2 * np.pi; fs = []
    for q in range(3): a = s + q * 2.094; fs.append(fita(C + u * (np.sin(a) * r * 1.0)[:, None] + w * (np.sin(2 * a) * r * .45)[:, None], r * .66))
    return une(fs, .03)
O.add('corda', esp(tranca([(4.75, 9.2, -1.3), (5.75, 7.2, -.6), (6.25, 4.6, .3), (6.9, 2.4, 1.0), (7.25, .3, 2.2)], .36, 5.5)), [-8.3, -.4, -2.4, 8.3, 10, 3.4], .075, 13000, CORDA, 'raiz')

# ================= cabeça =================
E = 13.85
cran = junta(junta(elip((0, 14.25, -.25), (1.52, 1.95, 1.72)), elip((0, 13.0, .20), (1.24, 1.35, 1.28)), .5), elip((0, 12.15, .62), (.74, .62, .70)), .35)
maca = esp(elip((.84, 13.22, .82), (.50, .46, .46), rz(-20))); test = elip((0, 14.75, .72), (1.16, .62, .72))
orb = esp(elip((.62, E + .02, 1.52), (.50, .20, .34), rz(9) @ ry(18)))
palp = esp(elip((.60, E + .03, 1.12), (.44, .22, .30), rz(9) @ ry(18)))
fenda = esp(fita(cat([(.24, E - .05, 1.62), (.50, E - .075, 1.52), (.80, E - .02, 1.36), (1.04, E + .12, 1.12)], 9), .045))
sobr = esp(fita(cat([(.155, E - .05, 1.60), (.20, E + .26, 1.58), (.52, E + .47, 1.50), (.95, E + .45, 1.22), (1.28, E + .22, .82)], 14), np.array([.07, .09, .11, .115, .12, .12, .12, .12, .115, .11, .10, .085, .06, .04]), .8, (0, 0, 1)))
nar = une([membro((0, E + .22, 1.42), (0, E - .82, 1.86), (.145, .20)), elip((0, E - .86, 1.86), (.22, .17, .20)), esp(elip((.20, E - .88, 1.66), (.15, .13, .17)))], .09)
furo = esp(elip((.11, E - .99, 1.80), (.055, .045, .09)))
sulco = esp(fita(cat([(.33, E - .80, 1.55), (.62, E - 1.10, 1.38), (.74, E - 1.52, 1.08)], 8), .045))
# boca com a moldura: bigode fino que desce reto e cavanhaque em placa
lab = une([esp(fita(cat([(0, 12.62, 1.66), (.18, 12.67, 1.63), (.42, 12.56, 1.46)], 7), np.linspace(.085, .05, 7))), esp(fita(cat([(0, 12.42, 1.60), (.20, 12.40, 1.57), (.40, 12.50, 1.45)], 7), np.linspace(.10, .05, 7)))], .03)
big = esp(fita(cat([(.06, 12.80, 1.74), (.34, 12.84, 1.62), (.60, 12.68, 1.38), (.66, 12.32, 1.26), (.60, 11.86, 1.22)], 14), np.array([.05, .065, .075, .08, .08, .08, .08, .075, .07, .065, .06, .055, .045, .03])))
cav = placa([(-.34, 12.22), (.34, 12.22), (.30, 11.80), (.14, 11.52), (-.14, 11.52), (-.30, 11.80)], lambda x, y: 1.32 - .5 * x * x, .11, .05); cavr = lambda x, y, z: cav(x, y, z) - .025 * cris(x * 17.) 
urna = elip((0, E + .62, 1.42), (.115, .115, .09))
orel = esp(tira(une([elip((1.60, 13.75, -.15), (.17, .62, .40), rx(-8) @ rz(-8)), elip((1.58, 12.95, -.02), (.15, .62, .22), rz(-3))], .12), une([elip((1.76, 13.82, -.08), (.12, .40, .23), rx(-8)), elip((1.66, 12.80, .0), (.3, .24, .085))], .02), .05))
def f_cab(x, y, z):
    d = smin(cran(x, y, z), maca(x, y, z), .35); d = smin(d, test(x, y, z), .3); d = smax(d, -orb(x, y, z), .12); d = smin(d, palp(x, y, z), .05); d = smax(d, -fenda(x, y, z), .035); d = smin(d, sobr(x, y, z), .07); d = smin(d, nar(x, y, z), .12); d = smax(d, -furo(x, y, z), .03); d = smax(d, -sulco(x, y, z), .05); d = smin(d, lab(x, y, z), .04); d = smin(d, big(x, y, z), .025); d = smin(d, cavr(x, y, z), .035); d = smin(d, urna(x, y, z), .02); d = smin(d, orel(x, y, z), .06); return d + goiva(x, y, z, 2.2, .012)
O.add('cabeca', f_cab, [-2.1, 11.3, -2.1, 2.1, 15.6, 2.3], .036, 34000, MAD, 'cab', 'raiz', lambda x, y, z: ss(12.2, 11.4, y))
# coroa: cinco rostinhos na testa, faixa e línguas de cabelo atrás
def rosto(x, y, z):
    ax = np.abs(x); d = smin(elip((0, .06, 0), (.40, .50, .34))(x, y, z), elip((0, -.26, .08), (.27, .26, .24))(x, y, z), .15); d = smax(d, -elip((.17, .05, .36), (.13, .055, .12))(ax, y, z), .04); d = smin(d, elip((.165, .05, .27), (.10, .045, .06))(ax, y, z), .015)
    d = smin(d, membro((0, .12, .31), (0, -.12, .41), (.04, .062))(x, y, z), .04); d = smin(d, fita(cat([(.05, .10, .34), (.18, .19, .33), (.33, .12, .22)], 6), .028)(ax, y, z), .03); return smin(d, elip((0, -.25, .33), (.10, .032, .05))(x, y, z), .02)
C5 = [(a, move(rosto, (1.50 * np.sin(np.radians(a)), 15.32 - .10 * abs(a) / 40, -.22 + 1.62 * np.cos(np.radians(a))), ry(a), 1. if a == 0 else .92)) for a in (0, 37, -37, 74, -74)]
O.add('rostinhos', une([f for _, f in C5], .02), [-2.2, 14.6, -.3, 2.2, 16.1, 2.1], .032, 20000, MAD, 'cab')
faixa = une([fita([(1.60 * np.sin(a), 14.78 - .02 * np.cos(a), -.25 + 1.72 * np.cos(a)) for a in np.linspace(-2.2, 2.2, 40)], .105), fita([(1.52 * np.sin(a), 15.92, -.25 + 1.52 * np.cos(a)) for a in np.linspace(-2.2, 2.2, 40)], .10)], .02)
O.add('faixa', faixa, [-2, 14.5, -1.6, 2, 16.2, 1.9], .05, 4500, ARO, 'cab')
rng = np.random.default_rng(5); H = [elip((0, 15.1, -.45), (1.60, 1.45, 1.55)), membro((0, 16.0, -.15), (0, 16.95, .42), (.78, .52))]
for i, a in enumerate(np.linspace(-150, 150, 13)):      # línguas em pé atrás de cada rostinho, viradas pra fora
    r = np.radians(a); h = (1.05 if i % 2 == 0 else .72) * rng.uniform(.85, 1.15); X, Z = np.sin(r), np.cos(r); tw = rng.uniform(-.16, .16); H.append(fita(cat([(1.38 * X, 15.4, -.3 + 1.36 * Z), (1.60 * X, 15.95, -.3 + 1.58 * Z), (1.72 * X + tw, 16.1 + h * .55, -.3 + 1.66 * Z), (1.58 * X - tw, 16.1 + h, -.3 + 1.50 * Z)], 11), .27 * np.minimum(1, .75 + np.linspace(0, 1.5, 11)) * (1 - np.linspace(0, 1, 11)) ** .7 + .018, .5, (np.cos(r), 0, -np.sin(r))))
mech = une(H, .07)
O.add('cabelo', lambda x, y, z: mech(x, y, z) - .05 * cris(np.arctan2(x, z + .3) * 9 + y * 2.2) * ss(15.8, 16.2, y) + goiva(x, y, z, 2., .012), [-2.3, 13.6, -2.4, 2.3, 17.6, 1.9], .05, 14000, CAB, 'cab')
# adorno do topo: folhas abertas em volta de onde ele pisa
A = [elip((0, 17.02, .45), (.62, .17, .62)), fita([(.56 * np.sin(a), 16.72, .40 + .56 * np.cos(a)) for a in np.linspace(0, 6.2832, 24)], .11)]
for i in range(9):
    a = i * 2 * np.pi / 9 + .2; X, Z = np.sin(a), np.cos(a); h = [1.0, .78, 1.12, .7, .95, 1.05, .72, 1.1, .82][i]; A.append(fita(cat([(.42 * X, 16.75, .42 + .42 * Z), (.85 * X, 17.0, .42 + .85 * Z), (1.10 * X, 17.1 + h * .5, .42 + 1.10 * Z), (1.02 * X, 17.1 + h, .42 + 1.02 * Z)], 9), .25 * np.array([.7, .95, 1, .95, .85, .7, .5, .3, .08]), .32, (Z, 0, -X)))
O.add('adorno', une(A, .03), [-1.6, 16.4, -1.2, 1.6, 18.6, 2.0], .036, 11000, ARO, 'cab')

# ================= mandorla =================
def aro(a, r=0.): c = np.cos(a); return V((5.95 + r) * np.sign(np.sin(a)) * abs(np.sin(a)) ** .86 * (1 - .06 * c), 9.6 + (10.6 + r) * c + .9 * max(0, c) ** 30, -2.1 - .035 * (9.6 + 10 * c))
NA = 150; AA = np.linspace(-2.75, 2.75, NA); CA = np.array([aro(a) for a in AA]); KA = None
from scipy.spatial import cKDTree
_AF = np.array([aro(a) for a in np.linspace(-2.75, 2.75, 3000)]); _AS = np.concatenate([[0], np.cumsum(np.linalg.norm(np.diff(_AF, axis=0), axis=1))]); _AT = np.gradient(_AF, axis=0); _AT /= np.linalg.norm(_AT, axis=1)[:, None]; KA = cKDTree(_AF[:, :2])
def f_aro(x, y, z):
    q, i = KA.query(np.stack([x, y], 1), distance_upper_bound=3.); lon = ~np.isfinite(q); i = np.where(lon, 0, i); dx, dy = x - _AF[i, 0], y - _AF[i, 1]; n = dx * _AT[i, 1] - dy * _AT[i, 0]; e = np.sqrt(np.maximum(q * q - n * n, 0)); dz = z - _AF[i, 2]; s = _AS[i]
    n = np.where(lon, 3., n); seg = np.abs((s / 1.28 + .10 * n + .07 * ruido(x, y, z)) % 1 - .5) * 1.28; g = ss(.0, .09, .64 - seg)          # gomos do aro
    a = np.abs(n) - .74; b = np.abs(dz) - (.50 - .16 * (n / .8) ** 2) * (.86 + .14 * g); d = np.sqrt(np.maximum(a, 0) ** 2 + np.maximum(b, 0) ** 2) + np.minimum(np.maximum(a, b), 0) - .06 * g
    bor = np.minimum(np.sqrt((n - .86) ** 2 + dz ** 2), np.sqrt((n + .86) ** 2 + dz ** 2)) - .19; d = smin(d, bor, .05); d = np.sqrt(np.maximum(d, 0) ** 2 + e * e) + np.minimum(d, 0); return np.where(lon, 2.2, d * .8).astype(F) + goiva(x, y, z, 1., .03)
O.add('aro', f_aro, [-7.4, -1, -4.6, 7.4, 23.2, -.8], .098, 26000, ARO, 'raiz')
# chama com volutas na ponta, como no anime
vol = lambda s: fita(cat([(s * .2, 21.7, -2.55), (s * 1.15, 21.9, -2.5), (s * 1.45, 22.9, -2.45), (s * .85, 23.5, -2.42), (s * .38, 23.05, -2.42), (s * .72, 22.65, -2.40), (s * .95, 22.95, -2.38)], 26), np.linspace(.36, .15, 26))
cham = une([vol(1), vol(-1), fita(cat([(0, 21.6, -2.6), (0, 22.8, -2.7), (0, 24.2, -2.7), (0, 25.9, -2.5)], 14), .62 * np.array([.8, .9, .95, 1, 1, .98, .92, .84, .74, .6, .46, .32, .18, .05]), .5, (1, 0, 0)), esp(fita(cat([(.5, 21.3, -2.6), (1.7, 21.9, -2.6), (2.0, 23.0, -2.55), (1.35, 24.3, -2.5)], 12), .38 * np.array([.7, .9, 1, 1, .98, .92, .84, .72, .58, .42, .24, .06]), .5, (1, 0, 0)))], .08)
O.add('chama', cham, [-2.9, 20.6, -3.5, 2.9, 26.2, -1.7], .07, 9000, ARO, 'raiz')
# feixe de raízes atrás: de onde os braços saem
R_ = [elip((0, 9.4, -6.0), (3.3, 4.2, 2.1))]
for i in range(30):
    a = (i + .5) / 15 * 2 - 1 if i < 15 else (i - 14.5) / 15 * 2 - 1; t = rng.uniform(-.7, .7)
    if i < 15: P = [(a * 7.4 + t, -1., -6.4 - rng.uniform(0, 2.2)), (a * 4.6 - t, 2.2, -7.2 - rng.uniform(0, .8)), (a * 3.0 + t * .6, 6.4, -7.7), (a * 2.2, 10.0, -7.4), (a * 1.4, 12.5, -6.4)]
    else: P = [(a * 2.0, 6.0, -7.3), (a * 2.9 + t * .5, 9.6, -7.9), (a * 4.4 - t, 12.8 - 1.2 * a * a, -7.6), (a * 7.2, 16.2 - 5. * a * a + t, -6.7)]
    R_.append(fita(cat(P, 16), rng.uniform(.55, .85) * np.linspace(1.15, .45, 16)))
feix = une(R_, .25); O.add('feixe', lambda x, y, z: feix(x, y, z) - .05 * cris(np.arctan2(x, -z - 4) * 13 + y * .5) + goiva(x, y, z, 1., .05), [-9.2, -1, -9.9, 9.2, 17.6, -3.6], .13, 17000, BRA, 'leq')

# ================= braço de ataque: 16 nós (c0 = pulso, z = 0; c15 = raiz, z = -9.75), mão virada pra +Z com a palma pra baixo =================
HS, NC = 2.65, 16; OB = {'b': Obra(1.), 'E': Obra(1.), 'D': Obra(1.)}   # cada um na sua obra: a sombra de fresta não enxerga o resto
for i in range(NC): OSSOS[f'c{i}'] = ((0, 0, -.65 * i), None)
def raiob3(u): return .59 * (1 - .34 * u) * (1 + .20 * np.exp(-((u - .52) / .16) ** 2) - .10 * np.exp(-((u - .40) / .05) ** 2) + .16 * np.exp(-((u - .16) / .13) ** 2)) * (1 - .18 * ss(.86, 1., u))
_tor = [(q, .24 + .05 * q, 1.1 + .35 * q) for q in range(5)]
def f_bra(x, y, z):
    u = cl(1 + z / 9.75); r = raiob3(u); a = np.arctan2(y, x); q = np.sqrt(x * x + (y / (1 - .22 * ss(.55, 1, u))) ** 2); e = np.maximum(np.maximum(z - .25, -9.95 - z), 0)
    rel = .060 * np.cos(a * 3 + 1.2 * u + 1) * (1 - u * .6) + .05 * cris(a * 2.5 + z * .16 + .5 * ruido(x, y, z * .3), .6) - .04; ten = .05 * np.exp(-((np.abs(np.sin(a * 1. + .4))) / .16) ** 2) * ss(.6, .95, u)
    fen = np.abs(ruido(x * 1.6, y * 1.6, z * .30 + 4)); return (np.sqrt(np.maximum(q - r - rel - ten, -9) ** 2 * (q > r) + e * e) * (q > r) + (q - r - rel - ten) * (q <= r)) * .8 + .07 * np.exp(-(fen / .035) ** 2) + goiva(x, z, y, 1.6, .02)
for i in range(NC - 1):
    z1, z0 = -.65 * i, -.65 * (i + 1); OB['b'].add(f'brac{i}', None, [-1.05, -1.05, z0, 1.05, 1.05, z1], .05, 1500, ATA, f'c{i}', f'c{i + 1}', (lambda x, y, z, z1=z1: cl((z1 - z) / .65)), sombra=i == 0)
    q = OB['b'].p[-1]; q['f'] = (lambda x, y, z, z0=z0, z1=z1: np.maximum(f_bra(x, y, z), np.maximum(z - z1, z0 - z)) if z1 < 0 else np.maximum(f_bra(x, y, z), z0 - z)); q['liso'] = f_bra; q['tampas'] = [z0, z1] if i else [z0]
    if i == 0: q['box'][5] = .4
def gira(f): return lambda x, y, z: f(x / HS, z / HS, -y / HS) * HS
def maoata(n, s):
    X = lambda f: f if s > 0 else (lambda x, y, z: f(-x, y, z)); bx = lambda b: b if s > 0 else [-b[3], b[1], b[2], -b[0], b[4], b[5]]; H = lambda b: [b[0] * HS, -b[5] * HS, b[1] * HS, b[3] * HS, -b[2] * HS, b[4] * HS]
    def p(nome, f, b, c, t, o, o2=None, w=None): OB[n].add(f'mao{n}_{nome}', X(gira(f)), bx(H(b)), c, t, ATA + (2 if s > 0 else 1), o, o2, None if w is None else X(gira(lambda x, y, z: w(x, y, z) / HS)), sombra=True)
    lin = une([fita(cat([(.19, .40, .10), (.06, .33, .118), (-.02, .20, .12), (.0, .06, .11)], 12), .011), fita(cat([(-.22, .34, .10), (-.05, .385, .115), (.13, .435, .10)], 12), .010), fita(cat([(-.20, .27, .10), (.0, .305, .115), (.17, .38, .10)], 12), .010)], 0)
    pal = une([caixa((0, .26, 0), (.205, .225, .085), .08), elip((.105, .17, .050), (.125, .18, .090), rz(-14)), elip((-.125, .20, .045), (.09, .21, .075)), membro((0, -.14, 0), (0, .10, 0), (.166, .168), sz=.74)] + [elip((.150 - .100 * i, [.455, .475, .465, .43][i] - .035, .045), (.055, .05, .05)) for i in range(4)], .09)
    ten = une([membro((.03 - .02 * i, .02, -.075), (.150 - .100 * i, [.455, .475, .465, .43][i], -.062), (.012, .020)) for i in range(4)] + [elip((.150 - .100 * i, [.455, .475, .465, .43][i], -.050), (.050, .055, .048)) for i in range(4)], .02)
    fp = lambda x, y, z: smax(smin(pal(x, y, z), ten(x, y, z), .03), -lin(x, y, z), .018) + .010 * np.abs(ruido(x * 9, y * 3, z * 9))
    p('palma', fp, [-.30, -.16, -.17, .30, .56, .17], .040, 7000, 'mao')
    for i in range(4):
        x = .150 - .100 * i; L = [.40, .46, .43, .33][i]; y = [.455, .475, .465, .43][i]; r = [.053, .055, .053, .047][i]; a, b, c = V(x, y, 0), V(x * 1.04, y + L * .42, .004), V(x * 1.05, y + L * .97, .026); m = b + (c - b) * .52; OSSOS[f'd{n}{i}a'] = ((s * a[0] * HS, -a[2] * HS, a[1] * HS), 'mao'); OSSOS[f'd{n}{i}b'] = ((s * b[0] * HS, -b[2] * HS, b[1] * HS), f'd{n}{i}a')
        f1 = une([membro(a - V(0, .05, 0), b, (r * 1.06, r), sz=.95), elip(b - V(0, 0, .006), (r * 1.10, r * 1.15, r * 1.10)), elip((a + b) / 2 + V(0, 0, .014), (r * .92, L * .15, r * .95))], .02); f2 = une([membro(b, m, (r * 1.02, r * .94), sz=.95), membro(m, c, (r * .95, r * .72), sz=.9), elip(m - V(0, 0, .008), (r * 1.02, r * 1.0, r * .98)), elip((b + m) / 2 + V(0, 0, .012), (r * .86, L * .09, r * .88))], .018)
        vin = lambda x_, y_, z_, b=b, m=m, a=a: .007 * (np.exp(-((y_ - m[1]) / .010) ** 2) + np.exp(-((y_ - b[1]) / .010) ** 2)) * (z_ > 0); un = move(caixa((0, 0, 0), (r * .56, L * .075, .012), .010), c - V(0, .028, r * .70), rx(-10))
        p(f'd{i}a', lambda x_, y_, z_, f1=f1, v=vin: f1(x_, y_, z_) + v(x_, y_, z_) + .006 * np.abs(ruido(x_ * 14, y_ * 4, z_ * 14)), [x - .09, y - .13, -.1, x + .11, b[1] + .08, .1], .030, 1500, f'd{n}{i}a', 'mao', lambda x_, y_, z_, y=y: ss(y + .06, y - .05, y_))
        p(f'd{i}b', lambda x_, y_, z_, f2=f2, v=vin, un=un: smin(f2(x_, y_, z_), un(x_, y_, z_), .004) + v(x_, y_, z_) + .006 * np.abs(ruido(x_ * 14, y_ * 4, z_ * 14)), [x - .09, b[1] - .08, -.1, x + .11, c[1] + .08, .12], .028, 1900, f'd{n}{i}b', f'd{n}{i}a', lambda x_, y_, z_, yb=b[1]: ss(yb + .04, yb - .04, y_))
    OSSOS[f'p{n}'] = ((s * .14 * HS, -.03 * HS, .12 * HS), 'mao'); pol = une([membro((.12, .09, .03), (.285, .33, .055), (.088, .066)), membro((.285, .33, .055), (.340, .53, .045), (.064, .046)), elip((.285, .33, .05), (.070,) * 3), move(caixa((0, 0, 0), (.028, .035, .010), .009), (.338, .50, -.002), rz(-14))], .022)
    p('polegar', lambda x, y, z: pol(x, y, z) + .006 * np.abs(ruido(x * 14, y * 4, z * 14)), [.0, -.03, -.09, .44, .62, .17], .032, 2200, f'p{n}', 'mao', lambda x, y, z: ss(.20, .08, y))
OSSOS['mao'] = ((0, 0, 0), None); maoata('E', 1); maoata('D', -1)

# ================= o leque =================
NR, NO = 7, 9; FI = np.radians(np.linspace(-148, 148, NO)); CEN = V(0, 9.4, 0)
RT = [9.6, 11.0, 14.4, 15.9, 19.6, 21.2, 22.7]; NB_ = [19, 22, 29, 32, 40, 44, 48]     # três degraus, como no mangá
for k in range(NR):
    for j in range(NO): OSSOS[f'k{k}_{j}'] = ((0, 9.4, -4.2 - .35 * k), 'leq')
def malhamao(tris, celula):
    """mão aberta, 1 unidade = comprimento dela: dedos em +Y, palma pra +Z, polegar em +X. Pulso na origem"""
    P = [caixa((0, .26, 0), (.205, .225, .085), .08), elip((.10, .16, .045), (.12, .17, .085), rz(-14)), elip((-.12, .20, .04), (.09, .20, .07)), membro((0, -.10, 0), (0, .10, 0), (.150, .165), sz=.72)]; D = []
    for i in range(4):
        x = .150 - .100 * i; L = [.40, .46, .43, .33][i]; y = [.455, .475, .465, .43][i]; r = [.053, .055, .053, .047][i]; D += [membro((x, y - .06, 0), (x * 1.04, y + L * .42, .004), (r * 1.04, r), sz=.95), membro((x * 1.04, y + L * .42, .004), (x * 1.05, y + L * .74, .014), (r * 1.03, r * .94), sz=.95), membro((x * 1.05, y + L * .74, .014), (x * 1.05, y + L * .96, .030), (r * .96, r * .70), sz=.9), elip((x, y - .02, -.018), (r * 1.1, r * 1.2, r * 1.05)), elip((x * 1.04, y + L * .42, -.006), (r * 1.08,) * 3)]
    T = [membro((.15, .12, .03), (.285, .33, .055), (.078, .066)), membro((.285, .33, .055), (.335, .52, .045), (.064, .044)), elip((.285, .33, .05), (.070,) * 3)]
    lin = une([fita(cat([(.17, .39, .10), (.05, .33, .115), (-.02, .20, .12), (.0, .08, .11)], 8), .010), fita(cat([(-.19, .33, .10), (-.05, .37, .11), (.12, .42, .10)], 8), .010), fita(cat([(-.18, .27, .10), (.0, .30, .11), (.15, .37, .10)], 8), .010)])
    base = junta(junta(une(P, .10), une(D, .018), .045), une(T, .03), .06); return lambda x, y, z: smax(base(x, y, z), -lin(x, y, z), .015)
def pronta(f, box, c, tris, k=.18):
    o = Obra(k); o.add('m', f, box, c, tris); return o.faz(log=False)[0]
MF = malhamao(0, 0); BX = [-.30, -.14, -.16, .42, 1.0, .17]
def caminho(k, th, g):
    """linha do braço: sai de trás da mandorla, abre em raio e fecha pra frente; quem está nos lados fecha mais e desce até o chão"""
    ct = np.cos(th); lad = ss(.35, -.35, ct); EX = 1.0 + .10 * max(0, -ct); EY = 1.18 if ct > 0 else .74; R = RT[k] + g.uniform(-.45, .45); r0 = 1.4 + .25 * k; P = []
    s = 1 if g.random() < .5 else -1; a1, a2 = g.uniform(.25, .75), g.uniform(-.45, .1)
    for u in np.linspace(0, 1, 7):
        r = r0 + (R - r0) * u; q = r / 23.; z = -4.3 - .42 * k + (7.0 + 5.5 * lad) * q ** 2.5 * (1 + .15 * ct) - 1.1 * np.sin(u * np.pi) * (1 - .4 * lad); w = s * (a1 * np.sin(u * np.pi) + a2 * np.sin(u * 2 * np.pi)); P.append(V(np.sin(th) * EX * r + np.cos(th) * w, CEN[1] + ct * EY * r - np.sin(th) * w, z))
    return np.array(P), R
def raiob(k, u, g): return (.53 + .034 * k) * g * (1 - .34 * u) * (1 + .20 * np.exp(-((u - .52) / .16) ** 2) - .10 * np.exp(-((u - .40) / .05) ** 2) + .16 * np.exp(-((u - .16) / .13) ** 2)) * (1 - .18 * ss(.86, 1., u))
def baseMao(C):
    d = nz(C[-1] - C[-3]); n = nz(V(0, 0, 1) - d * d[2]); return np.stack([np.cross(d, n), d, n], 1)
def leque(tm, seg, an, RED=1.):
    """malha de todas as fileiras, em gomos entre dois nós"""
    maos = [pronta(MF, BX, .030, tm)]; g = np.random.default_rng(2718); out = {}; vagas = []; hm = maos[0]
    for k in range(NR):
        n = NB_[k]; lim = np.radians([142, 140, 138, 136, 135, 134, 133][k])
        for i in range(n):
            th = (-1 + 2 * (i + .5 + g.uniform(-.13, .13)) / n) * lim; Q, R = caminho(k, th, g); gr = g.uniform(.92, 1.12); hs = (2.55 + .11 * k) * g.uniform(.93, 1.08); esq = th < 0; C = cat(Q, an + 1); L = np.linspace(0, 1, an + 1)
            if C[-1][1] < -1.6: continue
            T = np.gradient(C, axis=0); T /= np.linalg.norm(T, axis=1)[:, None]; U = np.cross(T, V(0, 0, 1)); U /= np.linalg.norm(U, axis=1)[:, None]; W = np.cross(U, T); ph = np.linspace(0, 2 * np.pi, seg, endpoint=False); rr = raiob(k, L, gr); v = []; nn = []
            for j in range(an + 1):
                e = 1 + .10 * np.sin(ph * 3 + g.uniform(0, 6)) * (1 - L[j]) + g.uniform(-.04, .04, seg); fl = 1 - .22 * ss(.55, 1, L[j]); v.append(C[j] + rr[j] * (np.outer(np.cos(ph) * e, U[j]) + np.outer(np.sin(ph) * e * fl, W[j]))); nn.append(np.outer(np.cos(ph) * fl, U[j]) + np.outer(np.sin(ph), W[j]))
            v = np.vstack(v); nn = np.vstack(nn); nn /= np.linalg.norm(nn, axis=1)[:, None]; t = []
            for j in range(an):
                for q in range(seg): a, b = j * seg + q, j * seg + (q + 1) % seg; t += [(a, a + seg, b), (b, a + seg, b + seg)]
            t = np.array(t); m = np.repeat(L, seg); luz = .30 + .62 * ss(.05, .85, m) - .10 * (np.tile(np.sin(ph), an + 1) < -.3)
            # sentido
            a, b, c = v[t[:, 0]], v[t[:, 1]], v[t[:, 2]]
            if np.einsum('ij,ij->i', np.cross(b - a, c - a), nn[t[:, 0]]).sum() < 0: t = t[:, ::-1]
            B = baseMao(C); gi = ry(g.uniform(-16, 16)); mv = hm['v'].copy().astype(float); mn = hm['n'].copy().astype(float); mt_ = hm['t']; y = mv[:, 1]; cu = g.uniform(-.10, .42); ab = g.uniform(-.05, .16); k2 = np.maximum(y - .42, 0) * (mv[:, 0] < .26); mv[:, 2] += cu * k2 ** 1.5; mv[:, 0] += ab * k2 * mv[:, 0] * 4; mv[:, 0] *= g.uniform(.94, 1.08)
            if not esq: mv[:, 0] *= -1; mn[:, 0] *= -1; mt_ = mt_[:, ::-1]
            mv = (mv * hs) @ (B @ gi).T + C[-1] - B[:, 1] * .05 * hs; mn = mn @ (B @ gi).T
            z0 = len(v); v = np.vstack([v, mv]); nn = np.vstack([nn, mn]); t = np.vstack([t, mt_ + z0]); luz = np.concatenate([luz, .42 + .56 * hm['ao']]); fi = np.concatenate([.80 + 0 * m, hm['fi']]); qu = np.concatenate([.5 + 0 * m, hm['qu']]); li = np.concatenate([m * .5, .5 + .5 * np.clip(hm['v'][:, 1], 0, 1)])
            j = int(np.clip(np.searchsorted(FI, th) - 1, 0, NO - 2)); w = float((th - FI[j]) / (FI[j + 1] - FI[j])); it = dict(v=v, n=nn, t=t, ao=luz, fi=fi, qu=qu, li=li, w=np.full(len(v), w))
            vaga = k in (1, 3, 4) and abs(th) < 1.75 and i % 6 == (k * 2) % 6 + 1 if k != 4 else abs(th) < 1.5 and i % 9 == 4
            if vaga and len(vagas) < 14:
                nv = len(vagas); vagas.append((k, th, hs, gr)); out[f'vaga{nv}'] = [(k, j, it)]; C8 = cat(Q, 8)
                for q in range(8): OSSOS[f'v{nv}_{q}'] = (tuple(C8[q]), None)
                OSSOS[f'v{nv}_m'] = ((k, w, j), None); OSSOS[f'v{nv}_r'] = ((hs, gr, 1. if esq else -1.), None)
            else: out.setdefault(f'leque{k}_{j}', []).append((k, j, it))
    P = []
    for nome, L_ in out.items():
        z0 = 0; A_ = {q: [] for q in ('v', 'n', 't', 'ao', 'fi', 'qu', 'li', 'w')}
        for k, j, it in L_:
            for q in A_: A_[q].append(it[q] + (z0 if q == 't' else 0))
            z0 += len(it['v'])
        P.append(dict(nome=nome, mat=10 + int(nome[4:]) if nome.startswith('vaga') else BRA, o=f'k{k}_{j}', o2=f'k{k}_{j + 1}', **{q: np.vstack(A_[q]) if q in ('v', 'n', 't') else np.concatenate(A_[q]) for q in A_}))
    print('leque', sum(len(p['t']) for p in P), 'tris', len(P), 'pecas', len(vagas), 'vagas'); return P
if __name__ == '__main__':
    so = sys.argv[2].split(',') if len(sys.argv) > 2 and sys.argv[2] != '-' else None; RED = float(sys.argv[3]) if len(sys.argv) > 3 else 1.
    if so: so = [q['nome'] for q in O.p if any(q['nome'].startswith(k) for k in so)]
    for q in O.p: q['tris'] = int(q['tris'] * RED)
    T = leque(int(620 * RED), 9 if RED > .9 else 7, 12 if RED > .9 else 9); P = O.faz(so)
    for o in OB.values():
        for q in o.p: q['tris'] = int(q['tris'] * RED)
        P += o.faz([q['nome'] for q in o.p if any(q['nome'].startswith(k) for k in sys.argv[2].split(','))] or ['-'] if so else None, log=False)
    for q in P: q['v'] = q['v'].astype(F)
    grava(sys.argv[1], P + ([] if so else T), OSSOS)
