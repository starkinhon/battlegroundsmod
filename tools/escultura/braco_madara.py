"""Braço do Susanoo do Madara (C e Shift+C): ombreira de saias, manopla de talas, mão de garras, escudo de placas com as três magatamas de Yasaka e
a lâmina ondulada das espadas do Susanoo dele. Repouso: braço reto pra baixo, ombro na origem, cotovelo em y -2.1, punho em -4.1, palma pra -Z,
polegar em +X; o escudo mora em x = 12, com a frente em +Z. As medidas são as do braço que o jogo já posa (client/fx/SusanooArm)."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from esc import *
O = Obra(.8); NX = [-.29 + .193 * k for k in range(4)]; EX = 12.
OSSOS = {'om': ((0, 0, 0), None), 'co': ((0, -2.1, 0), 'om'), 'pu': ((0, -4.1, 0), 'co')}
for k in range(4): OSSOS[f'n{k}'] = ((NX[k], -4.98, 0), 'pu'); OSSOS[f'j{k}'] = ((NX[k], -5.43, 0), f'n{k}')
OSSOS |= {'po': ((.45, -4.4, -.1), 'pu'), 'la': ((0, -4.95, 0), 'pu'), 'es': ((EX, 0, 0), None)}
PLACA, CARNE, FRISO, GEMA, LAMINA, AURA, PONTA = 0, 3, 9, 5, 10, 11, 8   # PONTA = os espinhos do cotovelo, que o escudo esconde
def casca(f, e, reg, r=.02, de=0.):
    def g(x, y, z): d = f(x, y, z) - de; return smax(np.abs(d - e * .5) - e * .5, reg(x, y, z), r)
    return g
def petalas(N, off, y0, h, r0, r1, bico, e=.045, pot=.8, sobe=.06, folga=.03):
    """anel de N placas curvas, cada uma montada por cima da vizinha; volta (placa, friso da beira)"""
    def base(x, y, z):
        a = np.arctan2(x, z) / (2 * np.pi) * N + off; u = a - np.floor(a) - .5; t = cl((y0 - y) / abs(h)) if h > 0 else cl((y - y0) / abs(h)); s = r0 + (r1 - r0) * t ** pot; L = 2 * np.pi * s / N
        q = np.sqrt(x * x + z * z) - s - sobe * u; fim = abs(h) - bico * (2 * u) ** 2; v = (y0 - y) if h > 0 else (y - y0); return q * .85, np.maximum(np.maximum(np.abs(u) * L - L * .5 + folga, -v), v - fim), v, L
    def placa_(x, y, z): q, reg, v, L = base(x, y, z); return smax(np.abs(q) - e, reg, .025) + .03 * np.exp(-(((v % .21) - .105) / .022) ** 2)
    def beira(x, y, z): q, reg, v, L = base(x, y, z); return smax(np.abs(q - .012) - e - .022, np.maximum(np.abs(reg + .045) - .045, .05 - v), .022)
    return placa_, beira

# ================= ombro e braço =================
fibra = lambda x, y, z: .022 * np.abs(np.sin(np.arctan2(x, z) * 9 + 2.2 * ruido(x * 1.4, y * .8, z * 1.4))) ** 1.5
nu = une([elip((0, -.02, 0), (.60, .62, .60)), membro((0, 0, 0), (0, -2.1, 0), (.40, .33)), elip((.02, -1.08, .17), (.33, .66, .29)), elip((-.04, -.95, -.19), (.34, .70, .28)), elip((0, -2.08, 0), (.35, .36, .36))], .16)
O.add('braco', lambda x, y, z: nu(x, y, z) + fibra(x, y, z), [-.8, -2.6, -.8, .8, .7, .8], .035, 7000, CARNE, 'om', 'co', lambda x, y, z: ss(-1.85, -2.3, y))
domo = elip((0, .18, 0), (.80, .62, .80)); gomos = lambda x, y, z: .040 * np.abs(np.cos(np.arctan2(x, z) * 6)) ** .6
cupula = lambda x, y, z: smax(domo(x, y, z) + gomos(x, y, z) * ss(.80, .55, y), .10 - y, .04)
topo = une([smax(elip((0, .74, 0), (.26, .16, .26)), lambda x, y, z: .66 - y, .02) if False else elip((0, .76, 0), (.25, .13, .25)), elip((0, .90, 0), (.12, .12, .12))], .05)
hor = une([chifre((s * .52, .48, -.10), (s * 1.12, .72, -.22), (s * 1.30, 1.52, -.42), .19, .012, .8) for s in (1, -1)] + [chifre((s * .38, .52, -.42), (s * .66, .86, -.82), (s * .60, 1.38, -1.18), .14, .01, .8) for s in (1, -1)], .02)
aneis = une([fita([(s * .66, .56, -.13), (s * .74, .62, -.15)], .20) for s in (1, -1)], 0.)
O.add('cupula', cupula, [-1, 0, -1, 1, .95, 1], .028, 5000, PLACA, 'om'); O.add('chifres', junta(hor, topo, .03), [-1.5, .3, -1.4, 1.5, 1.7, .4], .024, 5500, FRISO, 'om')
SAIAS = [petalas(8, .0, .34, .62, .66, 1.00, .10), petalas(8, .5, .02, .66, .74, 1.16, .12), petalas(8, .0, -.36, .74, .80, 1.30, .16)]
for i, (p, b) in enumerate(SAIAS):
    y = [.4, .1, -.3][i]; B = [-1.45, y - .95, -1.45, 1.45, y + .05, 1.45]; O.add(f'saia{i}', p, B, .032, 7000, PLACA, 'om'); O.add(f'saiaf{i}', b, B, .032, 6500, FRISO, 'om')
def corda(y0, r, n, e=.055, sz=1.): # corda torcida em volta do braço
    def f(x, y, z): a = np.arctan2(x, z); q = np.sqrt(x * x + (z / sz) ** 2) - r; t = np.arctan2(y - y0, q); return (np.sqrt(q * q + (y - y0) ** 2) - e - .016 * np.cos(a * n + t * 2)) * .8
    return f
O.add('tiras', une([corda(-1.42, .50, 14), corda(-1.54, .48, 14), corda(-1.66, .46, 13)], .01), [-.7, -1.8, -.7, .7, -1.3, .7], .02, 6000, FRISO, 'om')
# cotoveleira: concha em gomos com o espinho
cop0 = elip((0, -2.10, -.05), (.52, .50, .54)); cop = casca(cop0, .075, lambda x, y, z: np.maximum(z - .12 + .5 * np.abs(x), np.abs(y + 2.1) - .42), .03)
O.add('cotovelo', lambda x, y, z: cop(x, y, z) - .02 * np.abs(np.cos((y + 2.1) * 9)), [-.7, -2.7, -.8, .7, -1.5, .4], .024, 4500, PLACA, 'co')
esp_ = une([chifre((0, -2.12, -.45), (0, -2.12, -1.05), (0, -1.38, -1.62), .21, .01, .75), chifre((.22, -2.30, -.42), (.36, -2.42, -.72), (.42, -2.22, -1.02), .10, .01, .8), chifre((-.22, -2.30, -.42), (-.36, -2.42, -.72), (-.42, -2.22, -1.02), .10, .01, .8), elip((0, -2.12, -.52), (.27, .27, .12))], .04)
O.add('espinho', esp_, [-.7, -2.7, -1.8, .7, -1.2, -.2], .022, 4500, PONTA, 'co')

# ================= antebraço e mão =================
ab = lambda t: .37 + .075 * np.sin(cl(t * 1.45) * np.pi) - .12 * t
ante = membro((0, -2.1, 0), (0, -4.15, 0), ab, sz=.95)
O.add('ante', lambda x, y, z: ante(x, y, z) + fibra(x, y, z), [-.65, -4.45, -.65, .65, -1.7, .65], .034, 6000, CARNE, 'co', 'pu', lambda x, y, z: ss(-3.9, -4.2, y))
def talas(x, y, z, d=0.):
    N = 9; a = np.arctan2(x, z) / (2 * np.pi) * N; u = a - np.floor(a) - .5; s = .52 - .10 * cl((-2.75 - y) / 1.35); L = 2 * np.pi * s / N; w = L * .5 - .035; v = np.abs(y + 3.38) - .60 + .10 * (2 * u) ** 2
    q = ante(x, y, z) - .075 - d + .10 * u * u; return smax(np.abs(q) - .038, np.maximum(np.abs(u) * L - w, v), .022) - .012 * np.exp(-(u * L / .025) ** 2)
O.add('talas', talas, [-.75, -4.1, -.75, .75, -2.65, .75], .024, 11000, PLACA, 'co')
bandas = casca(ante, .155, lambda x, y, z: np.minimum(np.abs(y + 2.96) - .065, np.minimum(np.abs(y + 3.42) - .06, np.abs(y + 3.90) - .075)), .025)
reb = une([elip((np.sin(a) * r, y, np.cos(a) * r * .95), (.045, .045, .045)) for y, r in ((-2.96, .595), (-3.42, .575), (-3.90, .47)) for a in np.arange(9) * 2 * np.pi / 9 + .35], 0.)
O.add('bandas', junta(bandas, reb, .015), [-.75, -4.1, -.75, .75, -2.8, .75], .022, 9000, FRISO, 'co')
pc, bc = petalas(7, .3, -2.86, -.50, .50, .74, .12, .038); O.add('punhal', pc, [-.95, -3.0, -.95, .95, -2.2, .95], .026, 6000, PLACA, 'co'); O.add('punhalf', bc, [-.95, -3.0, -.95, .95, -2.2, .95], .026, 5500, FRISO, 'co')
# palma, base do polegar, tendões; costas da mão em placa
palma = une([caixa((0, -4.60, 0), (.40, .40, .19), .16), membro((0, -4.0, 0), (0, -4.35, 0), (.27, .30), sz=.8), elip((.27, -4.50, -.12), (.20, .30, .17), rz(18)), elip((-.24, -4.62, -.10), (.16, .28, .13))] + [elip((x, -4.95, .01), (.125, .13, .15)) for x in NX], .09)
O.add('palma', palma, [-.65, -5.2, -.5, .65, -3.9, .45], .024, 5500, CARNE, 'pu')
cz = lambda x, y: .20 - .30 * x * x + .10 * np.exp(-((y + 4.55) / .3) ** 2) - .25 * np.maximum(-4.75 - y, 0)
C1 = [(-.30, -4.06), (.30, -4.06), (.43, -4.55), (.40, -4.90), (.19, -4.84), (0, -4.98), (-.19, -4.84), (-.40, -4.90), (-.43, -4.55)]; pol = poli(C1)
O.add('costas', placa(C1, cz, .05, .02), [-.55, -5.1, 0, .55, -3.95, .45], .02, 2500, PLACA, 'pu')
nos = une([chifre((x, -4.93, .16), (x * 1.05, -4.97, .33), (x * 1.1, -5.10, .48), .085, .008, .7) for x in NX], 0.)
O.add('costasf', junta(lambda x, y, z: smax(np.abs(z - cz(x, y) - .015) - .065, np.abs(pol(x, y) + .035) - .035, .02), nos, .02), [-.6, -5.25, 0, .6, -3.95, .6], .018, 5500, FRISO, 'pu')
def dedo(x0, y0, l1, l2, r, z0=0.):
    P = cat([(x0, y0 + .10, z0), (x0, y0 - l1 * .5, z0 + .015), (x0, y0 - l1, z0 + .01), (x0, y0 - l1 - l2 * .55, z0 - .005), (x0, y0 - l1 - l2, z0 - .03), (x0, y0 - l1 - l2 * 1.42, z0 - .12)], 22); t = np.linspace(0, 1, 22)
    R = r * (1.02 - .20 * t) * (1 + .14 * np.exp(-((t - .52) / .06) ** 2)) * np.where(t > .72, (1 - cl((t - .72) / .28)) ** .75, 1.) + .006; carne = fita(P, R, .92, (1, 0, 0))
    lam = casca(carne, .045, lambda x, y, z: np.maximum(.01 - (z - z0) - .02, np.minimum(np.abs(y - y0 + l1 * .55) - l1 * .34, np.abs(y - y0 + l1 + l2 * .42) - l2 * .30)), .02)
    return carne, lam
for k in range(4):
    c, l = dedo(NX[k], -4.98, .45, (.38, .43, .45, .41)[k], .100 if k else .092); w = lambda x, y, z: ss(-5.36, -5.50, y); B = [NX[k] - .2, -6.25, -.4, NX[k] + .2, -4.8, .3]
    O.add(f'dedo{k}', c, B, .018, 1500, CARNE, f'n{k}', f'j{k}', w); O.add(f'dedop{k}', l, B, .016, 1500, PLACA, f'n{k}', f'j{k}', lambda x, y, z: (y < -5.43) * 1.)
c, l = dedo(.45, -4.38, .34, .34, .115, -.1); c = junta(c, elip((.42, -4.38, -.1), (.15, .20, .15)), .06); B = [.2, -5.5, -.5, .75, -4.1, .25]; O.add('polegar', c, B, .018, 1700, CARNE, 'po'); O.add('polegarp', l, B, .016, 1200, PLACA, 'po')

# ================= lâmina ondulada =================
def fio(x, y, z):
    t = cl((-5.05 - y) / 9.45); on = ss(.02, .16, t); c = .23 * np.sin(t * 21.) * on * (1 - .72 * t); w = (.36 + .06 * np.sin(t * 21. + 1.2) * on) * (1 - t) ** .52 + .10 * ss(.10, 0., t) + .004; th = .115 * (1 - t) ** .45 + .004
    a = np.abs(x - c) / w; d = (np.abs(z) / th + a ** 1.15 - 1) * th * .9 + .022 * np.exp(-((a - .16) / .10) ** 2) * ss(.03, .10, t) * ss(.86, .60, t); return smax(d, np.maximum(y + 5.0, -14.55 - y), .01)
O.add('lamina', fio, [-.75, -14.7, -.3, .75, -4.95, .3], .03, 9000, LAMINA, 'la')
gu = une([elip((0, -5.04, 0), (.60, .12, .33)), caixa((0, -5.16, 0), (.44, .14, .15), .06)] + [chifre((s * .40, -5.05, 0), (s * .98, -5.10, 0), (s * .86, -5.95, 0), .15, .008, .7, ch=.7, lado=(1, 0, 0)) for s in (1, -1)] + [chifre((s * .30, -5.10, 0), (s * .56, -5.50, 0), (s * .47, -6.15, 0), .10, .006, .8, ch=.8, lado=(1, 0, 0)) for s in (1, -1)] + [chifre((0, -5.08, e * .22), (0, -5.25, e * .42), (0, -5.80, e * .24), .10, .006, .7) for e in (1, -1)], .04)
O.add('guarda', gu, [-1.2, -6.4, -.6, 1.2, -4.8, .6], .024, 5500, FRISO, 'la')

# ================= escudo =================
bow = lambda x: -.13 * x * x
CT = [(-1.30, 1.28), (-.78, 1.62), (0, 2.02), (.78, 1.62), (1.30, 1.28), (1.42, 0), (1.30, -1.28), (.78, -1.62), (0, -2.02), (-.78, -1.62), (-1.30, -1.28), (-1.42, 0)]; pe = poli(CT); SP = .62; rg = np.random.default_rng(7); JG = rg.uniform(-1, 1, (9, 9, 3))
def esc_l(f): return lambda x, y, z: f(x - EX, y, z)
def quadros(x, y, z):   # cada placa com a altura e o tombo dela
    i = np.clip(np.floor(x / SP + 2) + 2, 0, 8).astype(int); j = np.clip(np.round(y / SP) + 4, 0, 8).astype(int); u = x - (i - 2 - 1.5) * SP; v = y - (j - 4) * SP; g = JG[i, j]; h = .035 * g[..., 0] + .07 * g[..., 1] * u + .07 * g[..., 2] * v
    b = np.maximum(np.maximum(np.abs(u), np.abs(v)) - .275, pe(x, y) + .10); q = z - bow(x) - h; ch = .05 * ss(.13, .20, np.maximum(np.abs(u), np.abs(v))); return smax(np.abs(q) - .075 + ch * (q > 0), b, .03) * .9
fundo = lambda x, y, z: smax(np.abs(z - bow(x) + .06) - .04, pe(x, y) + .05, .02)
O.add('escudo', esc_l(junta(quadros, fundo, .0)), [EX - 1.6, -2.2, -.6, EX + 1.6, 2.2, .35], .032, 13000, PLACA, 'es')
aro = lambda x, y, z: smax(np.abs(z - bow(x) - .02) - .115, np.abs(pe(x, y) + .055) - .075, .035)
pon = une([chifre((sx * 1.30, sy * 1.30, bow(1.3)), (sx * 1.62, sy * 1.55, bow(1.3) + .05), (sx * 1.60, sy * 2.10, bow(1.3) + .22), .16, .01, .8) for sx in (1, -1) for sy in (1, -1)] + [chifre((0, s * 1.95, 0), (0, s * 2.35, .05), (0, s * 2.75, .28), .17, .01, .85, ch=.7, lado=(1, 0, 0)) for s in (1, -1)], .02)
disco = lambda r, e, z0, w=None: (lambda x, y, z: smax(np.abs(z - z0) - e, (np.sqrt(x * x + y * y) - r) if w is None else np.abs(np.sqrt(x * x + y * y) - r) - w, .03))
O.add('escudof', esc_l(une([aro, pon, disco(.80, .10, .05, .07), disco(.27, .10, .13, .045)], .03)), [EX - 2., -2.95, -.65, EX + 2., 2.95, .5], .032, 12000, FRISO, 'es')
O.add('medalha', esc_l(lambda x, y, z: smax(np.abs(z - .04) - .07, np.sqrt(x * x + y * y) - .76, .03)), [EX - .9, -.9, -.1, EX + .9, .9, .25], .03, 900, CARNE, 'es')
def tomoe(a0):
    t = np.linspace(0, 1, 15); a = a0 + t * 1.75; r = .50 + .10 * t ** 1.5; return fita(np.stack([np.sin(a) * r, np.cos(a) * r, .135 + 0 * t], 1), .135 * (1 - t) ** .62 + .010, .62, (0, 0, 1)) if False else fita(np.stack([np.sin(a) * r, np.cos(a) * r, .135 + 0 * t], 1), .135 * (1 - t) ** .62 + .010)
O.add('magatamas', esc_l(une([tomoe(i * 2 * np.pi / 3) for i in range(3)], 0.)), [EX - .85, -.85, 0, EX + .85, .85, .35], .018, 4500, GEMA, 'es')
O.add('cristal', esc_l(elip((0, 0, .16), (.23, .23, .17))), [EX - .3, -.3, 0, EX + .3, .3, .4], .02, 900, GEMA, 'es')

# ================= chama em volta =================
def estufa(fs, e, k=.25): g = une(fs, k); return lambda x, y, z: g(x, y, z) - e
saia_l = lambda x, y, z: smax((np.sqrt(x * x + z * z) - .72 - .50 * cl((.4 - y) / 1.4)) * .8, np.abs(y + .35) - .75, .2)
O.add('auraom', estufa([saia_l, domo, hor, nu], .14), [-1.8, -2.4, -1.8, 1.8, 2.0, 1.8], .07, 4500, AURA, 'om', 'co', lambda x, y, z: ss(-1.85, -2.3, y), sombra=False)
O.add('auraco', estufa([ante, lambda x, y, z: ante(x, y, z) - .12, palma], .13), [-1.0, -5.3, -2.0, 1.0, -1.2, 1.0], .07, 4000, AURA, 'co', 'pu', lambda x, y, z: ss(-3.9, -4.2, y), sombra=False)
O.add('auraes', esc_l(estufa([lambda x, y, z: smax(np.abs(z - bow(x)) - .1, pe(x, y), .1), pon], .15)), [EX - 2.2, -3.2, -.9, EX + 2.2, 3.2, .8], .08, 4500, AURA, 'es', sombra=False)
O.add('aurala', lambda x, y, z: fio(x, y, z) * 1. - .02 if False else smax(np.sqrt((x - .23 * np.sin(cl((-5.05 - y) / 9.45) * 21.) * (1 - .72 * cl((-5.05 - y) / 9.45))) ** 2 + (z * 1.7) ** 2) * .7 - .36 * (1 - cl((-5.05 - y) / 9.9)) ** .5 - .02, np.maximum(y + 5.0, -14.8 - y), .1), [-1, -15, -.6, 1, -4.8, .6], .07, 4500, AURA, 'la', sombra=False)

if __name__ == '__main__':
    so = sys.argv[2].split(',') if len(sys.argv) > 2 and sys.argv[2] != '-' else None; RED = float(sys.argv[3]) if len(sys.argv) > 3 else 1.
    for q in O.p: q['tris'] = int(q['tris'] * RED)
    grava(sys.argv[1], O.faz(so), OSSOS)
