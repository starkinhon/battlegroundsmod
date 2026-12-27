"""Susanoo completo do Kakashi. Referências do Stark (forja/kakashi-kit/ref): mangá cap. 688, anime, jogo e estátua.
Medidas do modelo antigo mantidas: ombro (1.62, 10.35), cotovelo (1.78, 8.45), mão 1.58 abaixo do cotovelo; frente em +Z."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from esc import *
O = Obra()
OSSOS = {'raiz': ((0, 0, 0), None), 'peito': ((0, 7.2, 0), 'raiz'), 'cab': ((0, 11.0, 0), 'peito'),
 'braE': ((1.62, 10.35, 0), 'peito'), 'antE': ((1.78, 8.45, 0), 'braE'), 'maoE': ((1.78, 7.05, 0), 'antE'), 'braD': ((-1.62, 10.35, 0), 'peito'), 'antD': ((-1.78, 8.45, 0), 'braD'), 'maoD': ((-1.78, 7.05, 0), 'antD'),
 'asaE': ((.55, 10.1, -.8), 'peito'), 'asaD': ((-.55, 10.1, -.8), 'peito')}
PLACA, PANO, PENA, PELE, CABELO, GEMA, VAZIO, OLHO, FIG, FRISO, LAMINA = 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10
S = [('E', 1), ('D', -1)]
def lado(f, s): return f if s > 0 else (lambda x, y, z: f(-x, y, z))
def cx(b, s): return b if s > 0 else [-b[3], b[1], b[2], -b[0], b[4], b[5]]
def dois(nome, f, b, c, tris, mat, osso, osso2=None, peso=None, linha=None, **k):
    for n, s in S:
        q = lambda o: None if o is None else o + n if o + n in OSSOS else o
        O.add(nome + n, lado(f, s), cx(b, s), c, tris, mat, q(osso), q(osso2), None if peso is None else lado(peso, s), None if linha is None else lado(linha, s), **k)
def casca(f, e, reg, r=.02, de=0.):
    """lâmina de espessura e assentada em cima de f, recortada pela região reg(x, y, z) < 0"""
    def g(x, y, z):
        d = f(x, y, z) - de; return smax(np.abs(d - e * .5) - e * .5, reg(x, y, z), r)
    return g

# ================= cabeça =================
ZF = lambda x, y: .90 - .62 * x * x - .10 * np.maximum(y - 12.3, 0) - .02 * np.maximum(12.0 - y, 0)
MB = lambda P: poli(P + [(-a, b) for a, b in P[::-1]])
# máscara de cima: testa, maçãs e a ponte até a boca
sup = placa([(.0, 12.70), (.50, 12.70), (.66, 12.42), (.62, 12.10), (.52, 12.03), (.30, 12.00), (.21, 11.90), (.15, 11.72), (.10, 11.56), (-.10, 11.56), (-.15, 11.72), (-.21, 11.90), (-.30, 12.00), (-.52, 12.03), (-.62, 12.10), (-.66, 12.42), (-.50, 12.70)], ZF, .085, .03)
bochecha = esp(fita([(.60, 12.22, .66), (.47, 12.07, .79), (.30, 12.02, .89), (.20, 11.86, .95), (.11, 11.62, .99)], [.05, .062, .06, .055, .045]))
nariz_c = cat([(0, 12.26, .90), (0, 12.12, 1.10), (0, 11.99, 1.45), (0, 11.88, 1.85), (0, 11.78, 2.25)], 14); nariz = fita(nariz_c, np.array([.17, .165, .155, .145, .13, .12, .11, .098, .086, .074, .062, .05, .036, .02]), ch=.80, lado=(1, 0, 0))
crista = placa([(0, 12.22), (.10, 12.02), (.05, 11.60), (-.05, 11.60), (-.10, 12.02)], lambda x, y: 1.02 - 1.6 * np.abs(x) - .25 * np.maximum(11.9 - y, 0), .10, .02)
fenda = lambda k: esp(placa([(.115, 12.12 - k), (.30, 12.10 - k), (.50, 12.24), (.545, 12.40 + k), (.30, 12.27 + k), (.13, 12.17 + k)], lambda x, y: .9 + 0 * x, .5, .015))
def cicatriz(x, y, z): return np.sqrt((x - .345 - .02 * np.sin(y * 9)) ** 2 + (np.maximum(np.maximum(y - 12.80, 11.90 - y), 0)) ** 2)
def f_mask(x, y, z):
    d = junta(sup, bochecha, .10)(x, y, z); d = smin(d, crista(x, y, z), .07); d = smin(d, nariz(x, y, z), .06); d = smax(d, -fenda(0)(x, y, z), .03)
    return np.where(z > .2, smax(d, .028 - cicatriz(x, y, z) + np.maximum(.72 - z, 0), .02), d)
O.add('mascara', f_mask, [-.8, 11.45, .3, .8, 12.85, 2.15], .017, 9000, PELE, 'cab')
# mandíbula em U: sobe pelos lados até a têmpora, queixo em bloco com o furo e o recorte embaixo
JZ = lambda x, y: .93 - .72 * x * x - .05 * np.maximum(11.7 - y, 0)
jaw = placa([(.215, 11.56), (.40, 11.72), (.535, 11.93), (.625, 12.22), (.72, 12.24), (.68, 11.86), (.55, 11.54), (.38, 11.26), (.255, 11.08), (.075, 11.08), (.062, 11.30), (-.062, 11.30), (-.075, 11.08), (-.255, 11.08), (-.38, 11.26), (-.55, 11.54), (-.68, 11.86), (-.72, 12.24), (-.625, 12.22), (-.535, 11.93), (-.40, 11.72), (-.215, 11.56)], JZ, .10, .03)
bloco = placa([(.20, 11.62), (.235, 11.54), (.215, 11.09), (.078, 11.09), (.064, 11.31), (-.064, 11.31), (-.078, 11.09), (-.215, 11.09), (-.235, 11.54), (-.20, 11.62)], lambda x, y: 1.02 - .4 * x * x - .12 * np.maximum(11.5 - y, 0), .11, .035)
furo = lambda x, y, z: np.sqrt(x * x + (y - 11.46) ** 2) - .088
def f_jaw(x, y, z): return smax(junta(jaw, bloco, .045)(x, y, z), -np.where(z > .6, furo(x, y, z), 1.), .025)
O.add('queixo', f_jaw, [-.8, 10.98, .3, .8, 12.35, 1.25], .017, 5000, PELE, 'cab', linha=lambda x, y, z: np.clip((np.abs(cicatriz(x, y - .35, z)) - .012) / .03, 0, 1) if False else 1 + 0 * x)
O.add('fundo', junta(elip((0, 11.95, .30), (.60, .80, .50)), elip((0, 11.45, .45), (.30, .38, .42)), .1), [-.7, 11.0, -.3, .7, 12.9, 1.0], .05, 700, VAZIO, 'cab')
O.add('olhos', esp(elip((.315, 12.20, .755), (.165, .052, .05), rz(20))), [-.6, 12.0, .6, .6, 12.4, .9], .014, 700, OLHO, 'cab')
# visor em meia-lua: desce em V na testa, abre e sobe em duas pontas
VZ = lambda x, y: 1.05 - .47 * x * x - .22 * np.maximum(y - 12.45, 0)
VP = [(0, 12.23), (.26, 12.31), (.50, 12.43), (.74, 12.62), (.97, 12.88), (1.18, 13.18), (1.36, 13.62), (1.10, 13.30), (.84, 13.05), (.58, 12.88), (.34, 12.76), (0, 12.68)]
vp = VP + [(-a, b) for a, b in VP[-2:0:-1]]; vpol = poli(vp)
visor = placa(vp, VZ, .095, .04); lombo = lambda x, y, z: smax(visor(x, y, z - .035), vpol(x, y) + .085, .03)
def f_visor(x, y, z): return smax(junta(visor, lombo, .015)(x, y, z), .024 - np.abs(x - .345 - .02 * np.sin(y * 9)) + np.maximum(.55 - z, 0), .02)
O.add('visor', f_visor, [-1.5, 12.1, -.2, 1.5, 13.8, 1.25], .019, 8000, PLACA, 'cab')
# gema pentagonal, ponta pra cima, com moldura; os dois lá dentro
GP = lambda e: [(0, 12.88 + e * 1.15), (.225 + e, 12.70 + e * .3), (.155 + e * .75, 12.40 - e), (-.155 - e * .75, 12.40 - e), (-.225 - e, 12.70 + e * .3)]
gz = lambda x, y: 1.05 - .15 * (y - 12.6) + 0 * x
O.add('moldura', tira(placa(GP(.055), lambda x, y: gz(x, y) + .05, .10, .025), placa(GP(0.), lambda x, y: gz(x, y) + .1, .12, .01), .012), [-.35, 12.25, .8, .35, 13.05, 1.3], .014, 1500, FRISO, 'cab')
O.add('gema', placa(GP(-.004), lambda x, y: gz(x, y) + .075 - .10 * np.maximum(np.abs(x) - .10, 0), .06, .02), [-.3, 12.35, .85, .3, 12.95, 1.25], .02, 700, GEMA, 'cab')
def pessoa(cx_, cy, e):
    q = [elip((cx_, cy + .150 * e, 0), (.021 * e, .026 * e, .012)), membro((cx_, cy + .11 * e, 0), (cx_, cy + .01 * e, 0), (.030 * e, .020 * e), sz=.4)]
    for s in (1, -1): q += [membro((cx_ + s * .012 * e, cy, 0), (cx_ + s * .034 * e, cy - .15 * e, 0), (.017 * e, .010 * e), sz=.6), membro((cx_ + s * .03 * e, cy + .10 * e, 0), (cx_ + s * .048 * e, cy - .01 * e, 0), (.011 * e, .008 * e), sz=.8)]
    return une(q, .01)
O.add('dupla', move(junta(pessoa(-.062, 0, 1.), pessoa(.07, -.015, .88)), (0, 12.62, 1.212)), [-.2, 12.4, 1.16, .2, 12.82, 1.27], .0075, 1200, FIG, 'cab', sombra=False)
# cabelo: mechas largas em chama. Base no crânio, cada uma com altura, abertura e volta próprias
rng = np.random.default_rng(688); M = []
def mecha(P, w, ch=.5, pot=.8, lado=None, n=14):
    P = cat(P, n); t = np.linspace(0, 1, n); R = w * np.minimum(1, .62 + t * 2.2) * (1 - t) ** pot + .008; M.append(fita(P, R, ch, lado))
cr = elip((0, 12.58, -.02), (.62, .62, .72))
for fila, (z0, n, h0, abre, tras) in enumerate([(.66, 10, 1.25, .50, .30), (.38, 10, 1.85, .62, .45), (.04, 9, 2.25, .70, .75), (-.34, 9, 1.85, .85, 1.15), (-.62, 7, 1.25, 1.05, 1.45)]):
    for i in range(n):
        u = (i + .5) / n * 2 - 1 + rng.uniform(-.06, .06); h = h0 * (1 - .42 * u * u) * rng.uniform(.82, 1.18); a = u * 1.25; x0, y0 = .62 * np.sin(a), 12.62 + .56 * np.cos(a) - .12 * abs(z0); s = np.sign(u) or 1
        vx = abre * u * rng.uniform(.8, 1.25); vz = -tras * rng.uniform(.75, 1.2); cur = rng.uniform(-.16, .16)
        mecha([(x0, y0 - .12, z0), (x0 + vx * .30 + cur, y0 + h * .34, z0 + vz * .10 + .05), (x0 + vx * .72 - cur * .9, y0 + h * .70, z0 + vz * .45), (x0 + vx * 1.05 + cur * 1.3, y0 + h, z0 + vz)], rng.uniform(.19, .27) * (1.05 - .20 * abs(u)), .62, .72, (1, 0, .25 * s))
for s in (1, -1): # juba pros lados, atrás do visor: poucas mechas largas, viradas pra cima
    for y0, z0, dx, dy, dz, w in [(12.95, .05, .62, .95, -.35, .26), (12.62, -.15, .82, .62, -.60, .27), (12.28, -.30, .72, .15, -.85, .25), (11.95, -.42, .50, -.38, -.80, .23)]:
        k = rng.uniform(.88, 1.16); mecha([(s * .52, y0, z0), (s * (.62 + dx * .32), y0 - .02 + dy * .18, z0 + dz * .25), (s * (.62 + dx * .78), y0 + dy * .52 * k, z0 + dz * .6), (s * (.62 + dx * k), y0 + dy * 1.05 * k, z0 + dz * k)], w, .5, .75, (0, 1, 0))
for i in range(13): # nuca: duas camadas soltas, comprimentos bem diferentes
    u = (i + .5) / 13 * 2 - 1 + rng.uniform(-.05, .05); c = i % 2; k = rng.uniform(.55, 1.25); e = 1 - u * u
    mecha([(u * .50, 12.4 - .3 * c, -.60 + .22 * u * u), (u * .66 + rng.uniform(-.05, .05), 11.75 - .2 * c, -.88 - .1 * c + .25 * u * u), (u * .74 + rng.uniform(-.1, .1), 11.15 - .35 * k * c, -1.0 - .1 * c + .25 * u * u), (u * (.86 + .2 * k), 10.75 - (.30 + .75 * e) * k, -1.12 - .22 * k * (1 - c) + .2 * u * u)], .25, .5, .7, (1, 0, 0))
O.add('cabelo', lambda x, y, z: smin(une(M, .018)(x, y, z), cr(x, y, z), .03), [-1.75, 9.7, -2.7, 1.75, 15.6, 1.0], .034, 34000, CABELO, 'cab', 'peito', lambda x, y, z: ss(11.6, 10.4, y))
# as duas presas de cada lado do rosto: saem de baixo do visor e caem até o peito
pres = [fita(cat([(.66, 12.66, .66), (.86, 12.25, .72), (.84, 11.55, .82), (.64, 10.95, .98), (.60, 10.45, 1.10)], 16), np.concatenate([np.linspace(.09, .125, 5), .125 * (1 - np.linspace(.05, 1, 11)) ** .8 + .006]), .55, (1, 0, .4)),
        fita(cat([(.74, 12.80, .40), (1.02, 12.35, .42), (1.06, 11.55, .46), (.94, 10.75, .60), (1.02, 10.15, .72)], 16), np.concatenate([np.linspace(.10, .15, 5), .15 * (1 - np.linspace(.05, 1, 11)) ** .8 + .006]), .55, (1, 0, .6))]
dois('presa', une(pres, .03), [.4, 9.9, .1, 1.35, 13.0, 1.4], .021, 3000, PLACA, 'cab')

# ================= tronco =================
tor0 = lambda x, y, z: smin(smin(elip((0, 9.45, .02), (1.40, 1.35, .92))(x, y, z), membro((0, 8.6, 0), (0, 6.6, 0), (1.12, 1.10), sz=.76)(x, y, z), .5), esp(elip((1.05, 10.15, -.02), (.80, .55, .62), rz(-14)))(x, y, z), .35)
pesc = junta(membro((0, 9.9, -.05), (0, 11.7, .12), (.62, .40), sz=.95), esp(membro((.95, 10.35, -.15), (.30, 11.2, -.10), (.42, .34))), .3)
base = junta(tor0, pesc, .22)
# pano do peito: dobras que descem dos ombros e juntam na faixa
def dobras(x, y, z):
    a = np.arctan2(x, z + .4); q = a * 17 + .35 * ruido(x * .8, y * .5, z * .8 + 3) * 4; k = ss(10.6, 8.6, y) * .5 + .5; return (np.abs(np.sin(q * .5)) ** .8) * .075 * k * ss(10.9, 10.2, y) + .03 * ruido(x * 1.5, y * .8, z * 1.5)
kim = lambda x, y, z: base(x, y, z) - .03 - dobras(x, y, z)
liso = lambda x, y, z: base(x, y, z) - .045
def reta(a, b):  # distância com sinal até a linha a -> b no plano da frente; e quanto andou
    a, b = V(*a), V(*b); L = np.linalg.norm(b - a); d = (b - a) / L; return (lambda x, y: (x - a[0]) * d[1] - (y - a[1]) * d[0]), (lambda x, y: (x - a[0]) * d[0] + (y - a[1]) * d[1]), L
l1, t1, L1 = reta((.62, 10.95), (-.50, 6.7)); l2, t2, L2 = reta((-.62, 10.95), (.50, 6.7))
frente = lambda z: -z - .02
gola1 = casca(liso, .10, lambda x, y, z: np.maximum(np.maximum(np.abs(l1(x, y)) - .20, frente(z)), np.maximum(y - 11.05, 6.6 - y)), .03)
gola2 = casca(liso, .06, lambda x, y, z: np.maximum(np.maximum(np.maximum(np.abs(l2(x, y)) - .20, .12 - l1(x, y)), frente(z)), np.maximum(y - 11.05, 6.6 - y)), .03)
atras = casca(liso, .10, lambda x, y, z: np.maximum(np.maximum(np.abs(np.abs(x) - .52) - .22, np.maximum(z - .15, y - 11.0)), 10.55 - y), .04)
decote = lambda x, y, z: np.maximum(np.maximum(.10 - l1(x, y), l2(x, y) + .10), frente(z)) # o V aberto
O.add('kimono', lambda x, y, z: smin(smin(smin(smax(kim(x, y, z), .05 - np.maximum(decote(x, y, z), base(x, y, z) - .5) - .0, .03), gola1(x, y, z), .02), gola2(x, y, z), .02), atras(x, y, z), .02), [-2.0, 6.3, -1.2, 2.0, 11.3, 1.3], .028, 20000, PANO, 'peito', 'raiz', lambda x, y, z: ss(7.6, 6.6, y))
dentro = lambda x, y, z: base(x, y, z) + .10
gi = lambda x, y, z: casca(dentro, .09, lambda X, Y, Z: np.maximum(np.maximum(np.minimum(np.abs(l1(X, Y) - .24) - .13, np.maximum(np.abs(l2(X, Y) + .24) - .13, .3 - l1(X, Y))), frente(Z)), np.maximum(Y - 11.0, 8.2 - Y)), .02)(x, y, z)
O.add('gola2', junta(dentro, gi, .015), [-.9, 8.0, -.3, .9, 11.2, 1.3], .03, 4000, PELE, 'peito')
# lenço em volta do pescoço: dobras grossas em pé (mangá)
lenco = []
for i in range(13):
    a = (i / 12 * 2 - 1) * 2.0; r = .56 + .03 * (i % 2); x, z = r * np.sin(a), r * np.cos(a) * .95; k = .9 + .25 * ((i * 7) % 5) / 5
    lenco.append(fita(cat([(x * 1.25, 10.35 - .3 * np.cos(a), z * 1.1 + .02), (x * 1.18, 10.85, z * 1.12), (x * .95, 11.22 * 1.0 - .16 * np.cos(a), z * .92), (x * .72, 11.36 - .20 * np.cos(a), z * .66)], 8), np.array([.08, .13, .15, .15, .14, .12, .09, .05]) * k, .75, (np.cos(a), 0, -np.sin(a))))
O.add('lenco', junta(une(lenco, .02), pesc, .03), [-1.0, 9.9, -.8, 1.0, 11.6, 1.0], .034, 6000, PANO, 'peito', 'cab', lambda x, y, z: ss(10.8, 11.4, y) * .6)
# faixa da cintura em duas voltas e o cordão
cint = lambda x, y, z: membro((0, 7.4, 0), (0, 5.9, 0), (1.12, 1.16), sz=.78)(x, y, z)
obi = junta(casca(cint, .19, lambda x, y, z: np.abs(y - 6.80 - .05 * x) - .22 - .02 * np.sin(x * 5), .06), casca(cint, .15, lambda x, y, z: np.abs(y - 6.42 + .04 * x) - .20, .06), .02)
no = une([elip((-.12, 6.62, 1.13), (.20, .17, .13)), fita(cat([(-.10, 6.6, 1.12), (.10, 6.2, 1.30), (.05, 5.6, 1.40), (.16, 5.0, 1.52)], 10), .11, .4, (1, 0, 0)), fita(cat([(-.16, 6.6, 1.12), (-.36, 6.2, 1.28), (-.34, 5.7, 1.37), (-.44, 5.25, 1.44)], 10), .11, .4, (1, 0, 0))], .04)
O.add('obi', junta(obi, no, .03), [-1.55, 4.8, -1.3, 1.55, 7.2, 1.75], .034, 7000, PLACA, 'raiz', linha=lambda x, y, z: np.clip(np.abs(((y - .05 * x) * 9) % 1 - .5) * 6 - .3, 0, 1) * 0 + 1)
# saia do kimono: pregas de faca, frente sobreposta, barra
def saia(x, y, z, pr=1.):
    t = cl((6.6 - y) / 2.5); rx_, rz_ = 1.12 + .50 * t ** .8, .84 + .44 * t ** .8; a = np.arctan2(x / rx_, z / rz_); q = np.sqrt((x / rx_) ** 2 + (z / rz_) ** 2); n = (a / np.pi * 15 + .25 * np.sin(y * 1.3)) % 1; p = (n ** 1.5 - .5) * .10 * pr * (.35 + .65 * t); r = .5 * (rx_ + rz_)
    return ((q - 1) * r * .92 - p - .02 * ruido(x * 2, y * .7, z * 2))
f_saia = lambda x, y, z: smax(saia(x, y, z), np.maximum(4.08 + .05 * np.sin(x * 3) - y, y - 6.55), .03)
sobre = lambda x, y, z: smax(saia(x, y, z, .3) - .11, np.maximum(np.maximum(4.0 - y, y - 6.55), np.maximum(-z, np.abs(x - .30 + .16 * (y - 6.5)) - .52)), .03)
O.add('saia', junta(f_saia, sobre, .02), [-1.9, 3.95, -1.6, 1.9, 6.7, 1.7], .03, 15000, PANO, 'raiz')
# placas da saia (kusazuri) com friso: duas na frente, duas nos lados, uma atrás
kz = lambda x, y, z: saia(x, y, z, 0.) - .16
def kus(a0, hw, hb, dy=0.):
    def reg(x, y, z):
        a = (np.arctan2(x / 1.3, z) - a0 + np.pi) % (2 * np.pi) - np.pi; t = cl((6.5 - y) / hb); w = hw * (.80 + .30 * t); return np.maximum(np.abs(a) * 1.35 - w - 0 * y, np.maximum(6.62 - hb + .22 * np.abs(a) ** 2 * 3 + dy - y, y - 6.62))
    return reg
def sulco(u, L, w=.035, p=.045): u = np.minimum(u, L - u); return p * np.exp(-(u / w) ** 2)
PLK = [(.80, .46, 1.75), (1.68, .50, 1.55), (2.55, .50, 1.6)]
for nm, s in S:
    R = [kus(s * a, w, h) for a, w, h in PLK]
    def f_k(x, y, z, R=R): return une([casca(kz, .085, r, .025) for r in R])(x, y, z) + sulco((y - 4.86) % .42, .42)
    def f_t(x, y, z, R=R): return une([casca(kz, .15, lambda X, Y, Z, r=r: np.maximum(r(X, Y, Z), -r(X, Y, Z) - .105), .03) for r in R])(x, y, z)
    def l_k(x, y, z): return np.clip((np.abs(((y - 4.9) / .42) % 1 - .5) * .42 - .012) / .035, 0, 1) if False else np.clip((np.minimum((y - 4.86) % .42, .42 - (y - 4.86) % .42) - .012) / .03, 0, 1)
    b = [-.1, 4.6, -1.9, 2.3, 6.75, 1.9]; O.add('kusa' + nm, f_k, cx(b, s), .03, 4500, PLACA, 'raiz'); O.add('kusafriso' + nm, f_t, cx(b, s), .034, 5000, FRISO, 'raiz')
# frisos do colete: arco da axila até a faixa, um de cada lado, e as costas
def arco(x, y, z): return np.sqrt((np.abs(x) - 1.62) ** 2 + ((y - 8.55) * .80) ** 2) - 1.02
colete = lambda x, y, z: np.maximum(np.maximum(arco(x, y, z), np.abs(y - 7.75) - 1.05), 0 * x - 1)
O.add('colete', lambda x, y, z: casca(liso, .13, lambda x, y, z: np.maximum(colete(x, y, z), 0 * x - 1), .03, .03)(x, y, z) + sulco((y - 6.9) % .46, .46), [-1.75, 6.6, -1.2, 1.75, 9.4, 1.2], .036, 6000, PLACA, 'peito', 'raiz', lambda x, y, z: ss(7.6, 6.6, y))
O.add('coletefriso', casca(liso, .20, lambda x, y, z: np.maximum(np.abs(arco(x, y, z)) - .065, np.abs(y - 7.75) - 1.03), .03, .03), [-1.75, 6.6, -1.25, 1.75, 9.4, 1.25], .032, 5000, FRISO, 'peito', 'raiz', lambda x, y, z: ss(7.6, 6.6, y))

# ================= pernas =================
def perna(x, y, z):
    c = .86 + .04 * (5 - y); X, Z = x - c, z + .02; t = y
    r = .40 + .44 * ss(1.55, 2.25, t) + .05 * np.sin((t - 2.2) * 1.4); r = np.where(t < 1.62, .40 + (1.62 - t) * .36, r); a = np.arctan2(X, Z); q = np.sqrt(X * X + (Z * 1.02) ** 2)
    pre = np.abs(np.sin(a * 5 + .8 * np.sin(t * 1.1) + 1.2 * ruido(X, t * .5, Z))) ** 1.4 * (.045 + .05 * np.exp(-((t - 1.75) / .45) ** 2) + .05 * ss(1.55, 1.0, t)); cai = .05 * np.sin(t * 7 + 3 * ruido(X * 1.2, t * .4, Z * 1.2) + 1.5 * np.cos(a)) * np.exp(-((t - 2.35) / .55) ** 2)
    d = (q - r - pre - cai) * .75; return smax(d, np.maximum(.93 + .06 * np.sin(a * 5) - y, y - 5.4), .05)
oco = lambda x, y, z: np.where(y < 1.6, np.sqrt((x - 1.02) ** 2 + z * z) - .36 - (1.6 - y) * .28, 1.)
dois('perna', lambda x, y, z: smax(perna(x, y, z), -oco(x, y, z), .03), [-.05, .8, -1.1, 2.0, 5.5, 1.1], .038, 9000, PANO, 'raiz')
def tornoz(x, y, z): return junta(membro((1.02, 1.6, 0), (1.03, .35, .0), (.34, .30)), une([casca(membro((1.02, 1.6, 0), (1.03, .35, 0), (.34, .30)), .05, lambda X, Y, Z, k=k: np.abs(Y - .98 + k * .17 + .12 * X * (-1) ** k) - .07, .02) for k in range(3)]), .01)(x, y, z)
sola = cat([(1.03, .20, -.42), (1.05, .17, .0), (1.08, .17, .48), (1.11, .20, .88), (1.13, .34, 1.12), (1.13, .56, 1.20)], 16)
sap = junta(fita(sola, np.array([.27, .31, .33, .34, .35, .355, .355, .35, .33, .30, .26, .22, .17, .13, .09, .05]), .72, (1, 0, 0)), elip((1.04, .40, -.10), (.34, .34, .42)), .12)
f_sap = lambda x, y, z: smax(sap(x, y, z), .0 - y, .03)
sapf = casca(f_sap, .05, lambda x, y, z: np.minimum(np.abs(y - .10) - .085, np.maximum(np.abs(y - .55 + .35 * np.abs(z - .1)) - .06, .30 - y)), .02)
dois('sapato', junta(junta(f_sap, tornoz, .04), sapf, .01), [.5, -.05, -.9, 1.6, 1.7, 1.4], .031, 4500, PLACA, 'raiz')

# ================= braços =================
def manga(x, y, z):
    t = (10.45 - y) / 2.0; c = 1.55 + .22 * t; X = x - c; a = np.arctan2(X, z); q = np.sqrt(X * X + (z * 1.0) ** 2); r = .50 + .30 * ss(.05, .62, t) - .02 * t - .30 * ss(.74, .96, t)
    pre = np.abs(np.sin(a * 5.5 + 1.4 * ruido(X, t * 1.2, z) + .7)) ** 1.3 * (.03 + .09 * ss(.45, .85, t)); cai = .06 * np.sin(t * 13 + 2.5 * ruido(X * 1.4, t, z * 1.4) + 1.8 * np.sin(a)) * ss(.3, .7, t); d = (q - r - pre - cai) * .72
    return smin(smax(d, np.maximum(8.50 - y, y - 10.75), .10), elip((1.50, 10.25, 0), (.58, .50, .58))(x, y, z), .15)
punho0 = membro((1.76, 8.75, 0), (1.78, 8.36, 0), (.47, .46)); punho = casca(punho0, .10, lambda x, y, z: np.abs(y - 8.52) - .11, .03)
pbr = lambda x, y, z: ss(.75, 1.45, x) * ss(10.95, 10.55, y + .25 * (1.4 - x))
dois('manga', junta(manga, junta(punho, punho0, .02), .03), [.75, 8.2, -1.15, 2.75, 11.4, 1.15], .036, 10000, PANO, 'peito', 'bra', pbr)
# antebraço: pele, braçadeira comprida com friso nas duas pontas e o protetor das costas da mão em argola
ante = membro((1.78, 8.60, 0), (1.78, 6.95, .0), lambda t: .36 + .07 * np.sin(cl(t * 1.5) * 3.14) - .13 * t, sz=.88)
bra0 = lambda x, y, z: ante(x, y, z) - .035
bracad = casca(bra0, .07, lambda x, y, z: np.maximum(np.maximum(7.22 - y - .10 * np.abs(z), y - 8.22), -1 + 0 * x), .02)
frisos = casca(bra0, .13, lambda x, y, z: np.minimum(np.abs(y - 7.27 + .10 * np.abs(z)) - .062, np.minimum(np.abs(y - 8.16) - .055, np.maximum(np.abs(np.abs(z) - .02 - .16 * ss(8.2, 7.3, y)) - .035, np.maximum(np.maximum(y - 8.16, 7.2 - y), 1.78 - x)))), .02)
dois('ante', ante, [1.25, 6.8, -.6, 2.3, 9.05, .6], .036, 1500, PELE, 'ant', 'bra', lambda x, y, z: ss(8.35, 8.75, y) * .7)
dois('bracadeira', bracad, [1.2, 7.0, -.65, 2.4, 8.4, .65], .026, 3000, PLACA, 'ant')
dois('bracadfriso', frisos, [1.2, 6.95, -.7, 2.45, 8.4, .7], .024, 4000, FRISO, 'ant')
# mão: palma, tendões, dedos longos em 3 falanges com unha
def mao():
    W = V(1.78, 7.02, 0); P = []; P.append(membro(W + V(0, .10, 0), W + V(.0, -.16, 0), (.225, .235), sz=.85)); P.append(caixa(W + V(-.005, -.33, .0), (.105, .27, .255), .09)); P.append(elip(W + V(-.06, -.24, .17), (.12, .23, .13), rx(-14))); q = [W + V(0, -.02, 0)]
    D = []
    for i, (dz, L, ab, cu) in enumerate([(.185, .60, .10, 10), (.065, .68, .02, 13), (-.055, .64, -.06, 18), (-.170, .50, -.16, 25)]):
        a = W + V(.012, -.50 + .04 * abs(i - 1.3), dz); r = .066 - .007 * (i == 3); pt = [a]
        for k, l in enumerate((.42, .33, .25)):
            an = np.radians(cu * (.45 + .75 * k)); dd = nz(V(-np.sin(an), -np.cos(an), ab)); pt.append(pt[-1] + dd * L * l)
        C = cat(pt, 13); t = np.linspace(0, 1, 13); rr = r * (1.08 - .42 * t ** 1.6) * (1 + .10 * np.exp(-((t - .42) / .07) ** 2) + .08 * np.exp(-((t - .74) / .06) ** 2)); rr[-1] *= .72; D.append(fita(C, rr)); P.append(elip(a + V(.03, .0, 0), (.070, .085, .062))); P.append(membro(W + V(.085, -.10, dz * .55), a + V(.05, .04, 0), (.020, .026)))
    a = W + V(-.05, -.12, .19); C = cat([a, a + V(-.04, -.17, .13), a + V(-.08, -.36, .19), a + V(-.12, -.53, .185)], 12); t = np.linspace(0, 1, 12); D.append(fita(C, .092 * (1.05 - .45 * t ** 1.5) * (1 + .10 * np.exp(-((t - .62) / .09) ** 2))))
    return junta(une(P, .06), une(D, .012), .045)
dois('mao', mao(), [1.2, 5.65, -.5, 2.15, 7.3, .65], .018, 7500, PELE, 'mao', 'ant', lambda x, y, z: ss(6.85, 7.15, y))
# argola do protetor nas costas da mão (anime): contorno oval preso na braçadeira
arg = lambda x, y, z: np.sqrt(((z) / .235) ** 2 + ((y - 6.93) / .36) ** 2) - 1
tek0 = lambda x, y, z: x - (1.78 + .185 - .9 * z * z - .10 * np.maximum(6.9 - y, 0))
tekk = lambda x, y, z: smax(np.abs(tek0(x, y, z)) - .032, np.maximum(arg(x, y, z) * .24, y - 7.25), .02)
tekf = lambda x, y, z: smax(np.abs(tek0(x, y, z) - .02) - .055, np.maximum(np.abs(arg(x, y, z) * .24) - .035, y - 7.25), .02)
dois('tekko', tekk, [1.6, 6.5, -.35, 2.2, 7.3, .35], .02, 900, PLACA, 'mao', 'ant', lambda x, y, z: ss(6.85, 7.15, y)); dois('tekkofriso', tekf, [1.6, 6.48, -.36, 2.25, 7.32, .36], .018, 1600, FRISO, 'mao', 'ant', lambda x, y, z: ss(6.85, 7.15, y))
# ombreira (sode): telhado inclinado do pescoço pra fora, placas em fileira e moldura larga
SR = np.stack([V(0, 0, -1), nz(V(-.66, .75, 0)), nz(V(.75, .66, 0))], 1); SC = V(2.02, 10.72, 0)   # eixos: largura (z), subida, pra fora
def s_z(x, y): return -.26 * x * x - .05 * (y + .2) ** 2
SW, SA, SB = 1.02, 1.02, -1.18
cont = [(-SW * .86, SA), (SW * .86, SA), (SW, SB), (.0, SB - .10), (-SW, SB)]
def lam(x, y, z):   # três fileiras: cada uma sai um pouco por cima da de baixo
    k = ((y - SB) / .72) % 1; return placa([(a * .93, b * .93) for a, b in cont], lambda X, Y: s_z(X, Y) + .055 * (1 - k), .055, .02)(x, y, z) + sulco((y - SB) % .72, .72) + sulco(np.abs(np.abs(x) - .33), 9.)
def l_s(x, y, z):
    a = (x) / (.62 + .05 * y); u = np.minimum((y - SB) % .72, .72 - (y - SB) % .72); v = np.where(np.abs(a) < 1.45, np.abs(np.abs(a) - .5) * .62, 1.); return np.clip((np.minimum(u, v) - .014) / .035, 0, 1)
pc = poli(cont); moldu = lambda x, y, z: smax(np.abs(z - s_z(x, y) - .02) - .085, np.maximum(pc(x, y), -pc(x, y) - .13), .04)
rebite = une([elip((sx * SW * .80, yy, s_z(sx * SW * .8, yy) + .14), (.05, .05, .04)) for sx in (1, -1) for yy in (.75, .1, -.5)])
wS = lambda x, y, z: .35 + .35 * ss(1.2, 2.3, x)
dois('sode', move(lam, SC, SR), [.7, 9.2, -1.15, 3.0, 11.75, 1.15], .03, 5000, PLACA, 'peito', 'bra', wS); dois('sodefriso', move(junta(moldu, rebite, .02), SC, SR), [.7, 9.2, -1.2, 3.05, 11.85, 1.2], .032, 5000, FRISO, 'peito', 'bra', wS)
# cordas que prendem a ombreira
dois('corda', une([fita(cat([(1.12, 11.25, z), (.85, 11.10, z * .8), (.62, 10.72, z * .75)], 8), .05) for z in (.45, -.45)]), [.4, 10.5, -.7, 1.3, 11.45, .7], .028, 700, FRISO, 'peito')

# aura de chakra: a mesma forma, estufada e lisa
def estufa(fs, e, k=.25):
    g = une(fs, k); return lambda x, y, z: g(x, y, z) - e
AURA = 11
O.add('auracab', estufa([une(M, .12), cr], .13), [-2.2, 9.4, -3.0, 2.2, 16.0, 1.2], .07, 9000, AURA, 'cab', 'peito', lambda x, y, z: ss(11.6, 10.4, y), sombra=False)
dois('aurabra', estufa([manga], .13), [.9, 8.0, -1.5, 3.3, 11.8, 1.5], .08, 2500, AURA, 'peito', 'bra', pbr, sombra=False)
O.add('auracorpo', estufa([lambda x, y, z: smax(saia(x, y, z, .4) - .1, np.maximum(4.0 - y, y - 6.6), .2), lado(lambda x, y, z: perna(np.abs(x), y, z), 1), esp(sap), base], .15), [-2.3, -.3, -1.9, 2.3, 11.0, 1.9], .09, 7000, AURA, 'raiz', 'peito', lambda x, y, z: ss(6.8, 7.8, y), sombra=False)
# ================= asas =================
AR = cat([(.35, 9.9, -.70), (1.25, 10.35, -1.35), (2.45, 11.15, -1.85), (3.75, 12.45, -1.98), (4.75, 13.80, -1.80)], 24); at = np.linspace(0, 1, 24)
ARr = .50 - .20 * at + .10 * np.exp(-((at - .30) / .14) ** 2) + .07 * np.exp(-((at - .62) / .12) ** 2)
FO = cat([(4.75, 13.80, -1.80), (5.85, 11.6, -1.90), (6.75, 8.6, -1.80), (7.35, 5.2, -1.45), (7.62, 1.5, -.85)], 28); FOr = np.linspace(.27, .07, 28)
IN = lambda t: V(.42, 9.95, -.95) * (1 - t) + V(.38, 6.6, -1.22) * t
BO = cat([(.38, 6.6, -1.22), (2.3, 6.75, -1.75), (4.6, 5.75, -1.75), (6.5, 3.6, -1.25), (7.62, 1.5, -.85)], 40)
def pt(C, t): t = np.clip(t, 0, 1) * (len(C) - 1); i = min(int(t), len(C) - 2); return C[i] + (C[i + 1] - C[i]) * (t - i)
def pano(u, v):
    P = pt(AR, u) * (1 - v) + pt(BO, u) * v + IN(v) * (1 - u) + pt(FO, v) * u - (IN(0) * (1 - u) * (1 - v) + AR[-1] * u * (1 - v) + IN(1) * (1 - u) * v + FO[-1] * u * v); return P + V(0, 0, -.55 * np.sin(np.pi * v) * np.sin(np.pi * min(u * 1.1, 1)))
def asa_arm(x, y, z):
    d = smin(fita(AR, ARr)(x, y, z), fita(FO, FOr, .75, (0, 0, 1))(x, y, z), .25); el = pt(AR, .60); d = smin(d, chifre(el + V(-.15, .15, -.05), el + V(-.45, .55, -.35), el + V(-.55, 1.0, -.75), .20)(x, y, z), .10)
    for i in range(5): p = pt(AR, .2 + .16 * i); d = smin(d, elip(p + V(-.1, .1, .12), (.30, .16, .20), rz(42))(x, y, z), .12)
    return d
dois('asabraco', asa_arm, [.0, 1.2, -2.7, 8.0, 14.6, -.2], .06, 9000, PELE, 'asa')
# mão de cima fechada no cabo da espada
HD = AR[-1] + V(.10, .28, .02); EX = nz(V(.34, .93, .10)); HX = nz(np.cross(EX, V(0, 0, 1))); HZ = np.cross(HX, EX); HR = np.stack([HX, EX, HZ], 1)   # x lado de fora, y ao longo do cabo, z frente
def punho_f():
    P = [elip((-.17, -.02, .0), (.16, .29, .20)), membro((-.12, -.62, -.02), (-.16, -.12, .0), (.20, .19))]
    for i in range(4):
        y = .235 - .155 * i; r = .082 - .004 * i; c = [(-.12, y, .20), (.05, y + .01, .245), (.195, y, .13), (.20, y - .01, -.06), (.07, y - .01, -.17)]; P.append(fita(cat(c, 11), np.linspace(r, r * .78, 11))); P += [elip((-.10, y, .20), (.09, .078, .085)), elip((.175, y, .16), (.078, .072, .078))]
    P.append(fita(cat([(-.22, .20, .10), (-.12, .34, .20), (.06, .33, .27), (.18, .27, .24)], 9), np.linspace(.105, .062, 9))); return une(P, .05)
dois('asamao', move(punho_f(), HD, HR), [4.2, 13.3, -2.4, 5.5, 14.8, -1.2], .024, 5000, PELE, 'asa')
def cabo(x, y, z): # tsuka com trançado
    a = np.arctan2(x, z); u = np.maximum(np.cos(a * 2 + y * 9), np.cos(a * 2 - y * 9)); d = (np.sqrt(x * x + (z * 1.18) ** 2) - .115 - .045 * ss(.25, .75, u)) * .8; d = smax(d, np.abs(y - .55) - 1.02, .03)
    d = smin(d, smax(np.sqrt(x * x + z * z) - .165, np.abs(y - 1.60) - .09, .05), .02); return np.minimum(d, smax(np.sqrt(x * x + z * z) - .36 - .03 * np.cos(a * 4), np.abs(y + .50) - .055, .03))
dois('cabo', move(cabo, HD, HR), [4.0, 13.0, -2.5, 6.2, 16.2, -1.1], .017, 6500, LAMINA, 'asa')
# penas: chapas retas, cada uma com tamanho, giro e queda próprios, em telha dos dois lados
def penas(s, frente):
    r = np.random.default_rng(31 + frente * 7 + (s < 0) * 3); vs, ts, ns, uv, li, wd = [], [], [], [], [], []; NF = 17
    for j in range(NF):
        v = (j + .35) / NF; larg = np.linalg.norm(pano(1, v) - pano(0, v)); n = max(5, int(larg / (.40 + .13 * v))); 
        for i in range(n + 1):
            u = (i + (.5 if j % 2 else 0.)) / n
            if u > 1.0: continue
            vv = v + r.uniform(-.012, .012); p = pano(u, vv); du = pano(min(u + .02, 1), vv) - pano(max(u - .02, 0), vv); dv = pano(u, min(vv + .03, 1)) - pano(u, max(vv - .03, 0)); Lv = np.linalg.norm(pano(u, 1) - pano(u, 0)) / NF; dv = nz(dv); du = nz(du - dv * du.dot(dv)); N = np.cross(du, dv); N = N * np.sign(N[2] or 1) * (1 if frente else -1)
            g = r.uniform(-.30, .16) + .22; ca, sa = np.cos(g), np.sin(g); A, Bv = du * ca + dv * sa, dv * ca - du * sa; w = larg / n * .60 * r.uniform(.86, 1.16); L = (Lv * 1.75 + .12) * r.uniform(.85, 1.18); e = .022 + .012 * v; tilt = .16 + r.uniform(-.03, .06); sobe = .050 + .02 * r.uniform()
            q0 = [(-1, 0), (1, 0), (1.0, .80), (.86, 1.), (-.80, 1.), (-1, .86)]; o = len(vs) and sum(len(k) for k in vs); fr, tr, bk = [], [], []
            for a, b in q0: c = p + A * a * w + Bv * b * L + N * (sobe + tilt * b * L * .5); m = p + A * (a * w - np.sign(a) * .035) + Bv * (b * L - (.035 if b > .5 else 0)) + N * (sobe + tilt * b * L * .5 + e); fr.append(m); tr.append(c); bk.append(c - N * e)
            V_, N_, U_, T_ = [], [], [], []
            def poe(P, nn, U): o = len(V_); V_.extend(P); N_.extend([nn] * len(P)); U_.extend(U); return o
            fn = nz(np.cross(fr[1] - fr[0], fr[3] - fr[0])); fn = fn * np.sign(fn.dot(N)); o1 = poe(fr, fn, [((a + 1) / 2, b) for a, b in q0]); T_ += [(o1, o1 + k, o1 + k + 1) for k in range(1, 5)]
            for k in range(6):
                k2 = (k + 1) % 6; en = nz(np.cross(tr[k2] - tr[k], fn)); c0 = (tr[k] + tr[k2]) / 2 - (p + Bv * L * .5); en = en * np.sign(en.dot(c0) or 1); bn = nz(en + fn); o1 = poe([fr[k], fr[k2], tr[k2], tr[k]], bn, [(0, 0)] * 4); T_ += [(o1, o1 + 1, o1 + 2), (o1, o1 + 2, o1 + 3)]; o1 = poe([tr[k], tr[k2], bk[k2], bk[k]], en, [(0, 0)] * 4); T_ += [(o1, o1 + 1, o1 + 2), (o1, o1 + 2, o1 + 3)]
            V_, N_ = np.array(V_), np.array(N_); T_ = np.array(T_); fcn = np.cross(V_[T_[:, 1]] - V_[T_[:, 0]], V_[T_[:, 2]] - V_[T_[:, 0]]); ruim = (fcn * N_[T_[:, 0]]).sum(1) < 0; T_[ruim] = T_[ruim][:, ::-1]
            tom = r.uniform(); vs.append(V_); ns.append(N_); ts.append(T_ + (o or 0)); uv.append(np.array(U_)); lum = np.array([.30 + .70 * ss(0., .75, b) if k < 6 else .85 for k, (a, b) in enumerate(U_)]); li.append(lum); wd.append(np.full(len(V_), tom))
    v = np.vstack(vs); n = np.vstack(ns); t = np.vstack(ts)
    if s < 0: v = v * V(-1, 1, 1); n = n * V(-1, 1, 1); t = t[:, ::-1]
    return v, t, n, np.vstack(uv), np.concatenate(li), np.concatenate(wd)
for nm, s in S:
    for fr in (1, 0):
        v, t, n, uv, lum, tom = penas(s, fr); O.crua(f'penas{fr}{nm}', v, t, n, PENA, 'asa' + nm, uv=uv.astype(F), luz=lum.astype(F), li=tom.astype(F))
# shuriken do Kamui: o desenho do Mangekyo do Kakashi, três foices que saem do miolo e correm pela borda (raio 1, no chão do seu osso)
def shuri(x, y, z):
    q = np.sqrt(x * x + z * z) + 1e-6; a = np.arctan2(z, x); d = q - .34
    for i in range(3):
        u = (a - i * 2 * np.pi / 3 + 2.2 * (q - .2) + 4 * np.pi) % (2 * np.pi); t = cl((q - .25) / .75); w = .95 - .28 * np.sin(np.pi * cl(t * 1.25)) + .72 * ss(.50, .95, t); m = np.minimum(np.abs(u - w * .5), 2 * np.pi - np.abs(u - w * .5)) - w * .5; d = np.minimum(d, np.maximum(m * q * .55, q - 1.))
    e = .11 * np.sqrt(cl(-d / .16, 0., 1.)) + .012; f = np.maximum(d, (np.abs(y) - e) * .8); return smax(f, .06 - q, .02)
OSSOS['shurE'] = ((0, 0, 0), None); OSSOS['shurD'] = ((0, 0, 0), None)
for n, _ in S:
    O.add('shuriken' + n, shuri, [-1.05, -.16, -1.05, 1.05, .16, 1.05], .018, 6000, 12, 'shur' + n, sombra=False); O.add('nucleo' + n, elip((0, 0, 0), (.11, .13, .11)), [-.13, -.15, -.13, .13, .15, .13], .015, 300, 13, 'shur' + n, sombra=False)
if __name__ == '__main__':
    so = sys.argv[2].split(',') if len(sys.argv) > 2 and sys.argv[2] != '-' else None; esc = 1.; RED = float(sys.argv[3]) if len(sys.argv) > 3 else 1.
    if so: so = [q['nome'] for q in O.p + O.cr if any(q['nome'].startswith(k) for k in so)]
    for q in O.p: q['tris'] = int(q['tris'] * (RED if q['tris'] > 2500 else min(1., RED * 1.5)))
    grava(sys.argv[1], O.faz(so, esc), OSSOS)
