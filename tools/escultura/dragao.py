"""Os dragões de energia: os cinco do Goryutenmetsu (Hado 99) do Aizen e o Kirin do Sasuke. `python3 dragao.py aizen|kirin saida.esc [peças] [redução]`.
A cabeça fica na origem, olhando pra +Z; o corpo desce reto pra -Z e quem anima dobra a espinha: ossos c0, c1... a cada PASSO, um quadro por osso.
Uma unidade = o tamanho do dragão no jogo. Aizen: cinco jogos de chifres (h0 a h4) e três jubas (j0 a j2), pra nenhum dragão ser cópia do outro."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from esc import *
QUAL = sys.argv[1] if len(sys.argv) > 1 else 'aizen'; K = QUAL == 'kirin'
L, PASSO = (13.0, .65) if K else (10.4, .65); NB = int(L / PASSO) + 1
PELE, CORPO, CHIFRE, DENTE, GOELA, OLHO, JUBA, BARRIGA = range(8)
O = Obra(.8); OSSOS = {'raiz': ((0, 0, 0), None), 'cab': ((0, 0, -.2), 'raiz'), 'jaw': ((0, -.20, -.05), 'cab'), 'bE': ((.42, .02, 1.75), 'cab'), 'bD': ((-.42, .02, 1.75), 'cab')}
for i in range(NB): OSSOS[f'c{i}'] = ((0, 0, -.35 - i * PASSO), 'raiz')
if K:
    for s, x in (('E', 1), ('D', -1)): OSSOS['p' + s] = ((.42 * x, -.25, -2.6), 'c3'); OSSOS['m' + s] = ((1.02 * x, -.95, -2.75), 'p' + s)
# ================= cabeça =================
cran = une([elip((0, .10, -.18), (.60, .52, .72)), elip((0, -.02, .35), (.56, .40, .62)), membro((0, .04, .45), (0, -.03, 1.80), (.45, .235), sz=.80), elip((0, .035, 1.90), (.265, .200, .27))], .22)
nar = esp(une([elip((.165, .165, 1.90), (.125, .105, .19), ry(-20)), chifre((.19, .20, 1.80), (.27, .30, 1.55), (.30, .46, 1.16), .075, .005)], .06)); furo = esp(elip((.185, .155, 2.05), (.058, .045, .09), ry(-25)))
sobr = esp(fita(cat([(.14, .32, 1.02), (.36, .40, .80), (.57, .50, .40), (.70, .68, -.10), (.82, .86, -.62)], 14), np.array([.05, .09, .12, .145, .155, .155, .15, .14, .125, .11, .09, .065, .04, .012]), .7, (0, 1, 0)))
dorso = fita(cat([(0, .24, 1.70), (0, .34, 1.25), (0, .42, .80), (0, .60, .20), (0, .62, -.4)], 14), .10 + .03 * np.sin(np.linspace(0, 1, 14) * 30), .8)
maca = esp(elip((.44, -.06, .30), (.24, .20, .42), ry(-10))); masc = esp(membro((.46, -.12, .05), (.30, -.02, 1.45), (.20, .10)))
rug = une([esp(fita(bez((.16, .28 - .02 * i, 1.55 - .17 * i), (.32, .22 - .02 * i, 1.50 - .17 * i), (.40, .02, 1.42 - .17 * i), 7), .040)) for i in range(5)])
orb = esp(elip((.47, .285, .54), (.17, .095, .24), ry(-22) @ rx(-14))); ceu = elip((0, -.33, 1.05), (.36, .22, 1.35)); olho = esp(elip((.435, .285, .54), (.105, .068, .20), ry(-22) @ rx(-14)))
lab = esp(fita(cat([(.0, -.15, 2.13), (.17, -.16, 2.02), (.285, -.15, 1.50), (.42, -.17, .95), (.50, -.26, .35), (.50, -.38, .05)], 16), .050))
esp_ch = une([esp(chifre((.52, -.02 - .20 * i, -.05 - .10 * i), (.95, .02 - .30 * i, -.35), (1.12 - .10 * i, .10 - .42 * i, -1.05 + .10 * i), .15 - .02 * i, .008, .8, ch=.6, lado=(0, 1, 0))) for i in range(3)], .04)
def risco(x, y, z): return .012 * ruido(x * 5, y * 5, z * 2.2 + 3)
def f_cab(x, y, z):
    d = smin(cran(x, y, z), maca(x, y, z), .14); d = smin(d, masc(x, y, z), .10); d = smin(d, rug(x, y, z), .05); d = smin(d, dorso(x, y, z), .10); d = smin(d, sobr(x, y, z), .06); d = smin(d, nar(x, y, z), .06)
    d = smax(d, -ceu(x, y, z), .05); d = smin(d, lab(x, y, z), .05); d = smax(d, -orb(x, y, z), .04); d = smax(d, -furo(x, y, z), .03); d = smin(d, esp_ch(x, y, z), .06); return d + risco(x, y, z)
O.add('cabeca', f_cab, [-1.35, -1.1, -1.35, 1.35, 1.15, 2.3], .026, 15000 if not K else 24000, PELE, 'cab', 'c0', lambda x, y, z: ss(-.25, -.75, z) * (np.abs(x) < .8))
O.add('olhos', olho, [-.7, .05, .2, .7, .5, .85], .02, 700, OLHO, 'cab')
O.add('goela', elip((0, -.20, .30), (.40, .24, .62)), [-.6, -.6, -.5, .6, .2, 1.1], .04, 500, GOELA, 'cab')
dt = []
for s in (1, -1):
    for i in range(8):
        z = 1.96 - .235 * i; xx = np.interp(z, [.3, .95, 1.5, 1.98], [.45, .365, .265, .155]); l = [.24, .46, .16, .20, .30, .17, .22, .14][i]; dt.append(chifre((s * xx, -.13, z), (s * xx * 1.06, -.16 - l * .6, z + .03), (s * xx, -.16 - l, z - .06), .045 + .05 * l, .004, .9))
O.add('dentesC', une(dt), [-.6, -.8, .1, .6, 0, 2.2], .018, 3800, DENTE, 'cab')
jw = une([membro((0, -.40, -.05), (0, -.50, 1.62), (.36, .20), sz=.50), elip((0, -.50, 1.66), (.22, .13, .20)), esp(membro((.44, -.24, -.10), (.27, -.42, 1.10), (.14, .07))), esp(elip((.40, -.32, .02), (.20, .20, .30)))], .12)
sulco = elip((0, -.31, .90), (.22, .10, .95)); qx = une([chifre((0, -.55, 1.55), (0, -.86, 1.62), (0, -1.12, 1.30), .12, .006), esp(chifre((.14, -.54, 1.25), (.20, -.86, 1.16), (.24, -1.06, .78), .10, .006)), esp(chifre((.28, -.48, .80), (.40, -.80, .60), (.46, -1.02, .16), .11, .006)), esp(chifre((.38, -.42, .30), (.60, -.76, .02), (.72, -.98, -.52), .13, .006))], .03)
O.add('jaw', lambda x, y, z: smin(smax(jw(x, y, z), -sulco(x, y, z), .05), qx(x, y, z), .06) + risco(x, y, z), [-.95, -1.25, -.75, .95, -.02, 2.0], .024, 8000, PELE, 'jaw')
lin = fita(cat([(0, -.36, .1), (0, -.30, .7), (0, -.34, 1.15), (0, -.22, 1.48), (0, -.10, 1.62)], 14), np.array([.13, .14, .14, .14, .135, .13, .12, .11, .10, .085, .07, .055, .035, .01]) * 1.1, .42, (1, 0, 0)); O.add('lingua', lin, [-.3, -.6, -.1, .3, .1, 1.8], .022, 1400, GOELA, 'jaw')
dt = []
for s in (1, -1):
    for i in range(7):
        z = 1.74 - .23 * i; xx = np.interp(z, [.3, 1.1, 1.75], [.38, .27, .15]); l = [.20, .42, .15, .20, .26, .15, .18][i]; dt.append(chifre((s * xx, -.42, z), (s * xx * 1.12, -.36 + l * .55, z + .04), (s * xx * 1.02, -.36 + l, z - .03), .04 + .05 * l, .004, .9))
O.add('dentesB', une(dt), [-.6, -.5, .1, .6, .3, 2.0], .018, 3400, DENTE, 'jaw')
for s, n in ((1, 'E'), (-1, 'D')):   # bigodes compridos
    P = cat([(s * .24, .04, 1.80), (s * .85, .22, 1.95), (s * 1.35, -.10, 1.50), (s * 1.50, -.55, .60), (s * 1.75, -.40, -.45), (s * 1.70, .05, -1.30), (s * 2.0, .12, -2.1)], 40); O.add('bigode' + n, fita(P, .040 * (1 - np.linspace(0, 1, 40)) ** .6 + .005), [min(P[:, 0]) - .1, -.9, -2.3, max(P[:, 0]) + .1, .5, 2.2], .022, 1600, JUBA, 'b' + n)
# ---- chifres ----
def anel(P, r, n=30, k=52, p=.7): t = np.linspace(0, 1, n); return fita(cat(P, n), r * (1 - t) ** p * (1 + .07 * np.sin(t * k)) + .006)
if K:   # Kirin: dois chifres longos que abrem em galhada de raio
    raioz = [anel([(.28, .48, .05), (.55, 1.05, -.35), (.60, 1.45, -1.15), (.95, 2.0, -1.75), (.98, 2.45, -2.75)], .17, 34)]
    for a, b, c, r in [((.57, 1.15, -.55), (.95, 1.50, -.45), (1.20, 2.05, -.30), .10), ((.62, 1.48, -1.20), (.40, 2.0, -1.30), (.52, 2.55, -1.75), .10), ((.86, 1.85, -1.60), (1.30, 2.0, -1.85), (1.75, 2.45, -2.0), .09), ((.96, 2.1, -2.0), (.80, 2.6, -2.2), (.95, 3.0, -2.75), .07)]: raioz.append(chifre(a, b, c, r, .005, .75))
    CH = [(une([esp(q) for q in raioz], .05), [-2, .3, -3, 2, 3.2, .4], 'cab')]
else:
    a = anel([(.28, .46, .0), (.50, .95, -.45), (.62, 1.25, -1.15), (.95, 1.75, -1.85)], .17); a2 = anel([(.45, .36, -.35), (.80, .55, -.80), (1.0, .55, -1.45)], .12)
    b = une([anel([(.26, .48, .05), (.55, 1.05, -.25), (.62, 1.55, -.95), (.90, 2.15, -1.35)], .15), chifre((.56, 1.10, -.35), (.95, 1.35, -.25), (1.15, 1.85, -.25), .095, .006), chifre((.63, 1.52, -.90), (.45, 1.95, -1.30), (.40, 2.15, -1.90), .09, .006)], .05)
    c = anel([(.30, .45, -.05), (.85, .85, -.55), (1.30, .70, -.60), (1.45, .30, -.05), (1.35, .20, .50)], .20); d1 = anel([(.24, .52, .18), (.32, 1.15, .0), (.30, 1.75, -.55)], .13); d2 = anel([(.42, .42, -.25), (.75, .95, -.75), (.85, 1.25, -1.65)], .14)
    e = anel([(.30, .45, -.10), (.75, .62, -.80), (.80, .50, -1.70), (1.15, .80, -2.45)], .19); e2 = chifre((0, .40, .95), (0, .85, .95), (0, 1.25, .45), .12, .006)
    CH = [(esp(une([a, a2])), [-1.2, .2, -2.1, 1.2, 1.95, .3], 'h0'), (esp(b), [-1.4, .2, -2.1, 1.4, 2.35, .3], 'h1'), (esp(c), [-1.7, 0, -1, 1.7, 1.2, .7], 'h2'), (esp(une([d1, d2])), [-1.1, .2, -1.9, 1.1, 1.95, .4], 'h3'), (une([esp(e), e2]), [-1.4, .2, -2.7, 1.4, 1.4, 1.1], 'h4')]
    for i in range(5): OSSOS[f'h{i}'] = ((0, 0, -.2), 'cab')
for i, (f, b, o) in enumerate(CH): O.add(f'chifre{i}', f, b, .026, 5000 if not K else 9000, CHIFRE, o)
# ---- juba: lâminas de energia pra trás, cada uma no seu tamanho e curva ----
for j in range(1 if K else 3):
    rng = np.random.default_rng(40 + j + 7 * K); M = []; ab = [1., 1.25, .8][j]
    for fila, (z0, n, h, r0) in enumerate([(-.30, 7, 1.15, .50), (-.62, 9, 1.55, .54), (-.98, 9, 1.75, .52)]):
        for i in range(n):
            u = (i + .5) / n * 2 - 1 + rng.uniform(-.05, .05); a = u * 2.35; k = h * rng.uniform(.70, 1.25) * (1.15 if K else 1); s, c = np.sin(a), np.cos(a); w = rng.uniform(-.22, .22); m = 13; t = np.linspace(0, 1, m); o = r0 * .85
            P = cat([(s * o, c * o + .04, z0), (s * (o + .30 * ab), c * (o + .30 * ab) + .04, z0 - k * .30), (s * (o + .42 * ab) + w, c * (o + .42 * ab) + .02, z0 - k * .72), (s * (o + .72 * ab) + w * .4, c * (o + .72 * ab) + .10, z0 - k * 1.1)], m)
            M.append(fita(P, rng.uniform(.12, .18) * np.minimum(1, .6 + 3 * t) * (1 - t) ** .8 + .006, .42, (c, -s, 0)))
    fm = une(M, .03); osso = 'cab' if K else f'j{j}'
    if not K: OSSOS[osso] = ((0, 0, -.2), 'cab')
    O.add(f'juba{j}', fm, [-2.1, -2.0, -3.4, 2.1, 2.3, 0], .034, 11000 if not K else 15000, JUBA, osso, 'c2', lambda x, y, z: ss(-.6, -2.6, z) * .7)
# ================= corpo reto, com escamas de verdade =================
def raio(s): s = cl(s); return np.where(s < .42, .46 + .24 * ss(.0, .42, s), .70 * np.maximum(1 - (s - .42) / .58, 0) ** .85 + .03) * (.92 if K else 1.)
def f_corpo(x, y, z):
    s = (-.35 - z) / L; r = raio(s); a = np.arctan2(x, y); q = np.sqrt(x * x + (y / 1.06) ** 2)
    # as escamas são do shader (escama() no glsl): aqui só a barriga em placas
    bar = ss(1.95, 2.25, np.abs(a)); pl = np.abs(((z / .26) % 1) - .5) * 2
    return (q - r * (.98 + .05 * bar * (1 - pl ** 4))) * .85
def crista(x, y, z):   # lâminas do dorso
    o = np.full(x.shape, 9., F)
    for i, (p, h, t) in enumerate(LAM):
        k = np.abs(z - p + .15) < .8
        if k.any(): o[k] = np.minimum(o[k], fita(np.array([(0, float(raio((-.35 - p) / L)) * .85, p), (0, float(raio((-.35 - p) / L)) + h * .55, p - .12), (0, float(raio((-.35 - p) / L)) + h, p - .42 - t)]), np.array([.17, .11, .006]) * (h / .5) ** .5, .32, (0, 0, 1))(x[k], y[k], z[k]))
    return o
_r = np.random.default_rng(5); LAM = [(-.9 - i * .335, float((.62 if K else .50) * _r.uniform(.65, 1.25) * (1 - .75 * i / (L / .335))), float(_r.uniform(0, .22))) for i in range(int((L - .9) / .335))]
def linha(x, y, z): return np.ones_like(x)
fc = lambda x, y, z: smin(f_corpo(x, y, z), crista(x, y, z), .10)
for i in range(NB - 1):
    z1 = -.35 - i * PASSO; z0 = z1 - PASSO; fim = i == NB - 2; R = float(np.max(raio((-.35 - np.array([z0, z1])) / L))) + .15
    # recorte com sobra mínima: as normais vêm da forma inteira, então a emenda não aparece
    O.add(f'corpo{i}', (lambda z0, z1: lambda x, y, z: np.maximum(fc(x, y, z), np.maximum(z - z1 - .012, z0 - .012 - z)))(z0, z1), [-R, -R, z0 - .06, R, R + 1.0, z1 + .06], .026, 2800, CORPO, f'c{i}', f'c{i + 1}', (lambda z0, z1: lambda x, y, z: ss(z1, z0, z) * 0 + cl((z1 - z) / (z1 - z0)))(z0, z1))
    O.p[-1].update(liso=fc, tampas=(z1 + .012, z0 - .012) if not fim else (z1 + .012,))
if K:   # patas da frente do Kirin, com garras de raio
    for s, n in ((1, 'E'), (-1, 'D')):
        W = lambda g, s=s: g if s > 0 else (lambda x, y, z: g(-x, y, z)); bx = lambda b, s=s: b if s > 0 else [-b[3], b[1], b[2], -b[0], b[4], b[5]]
        om = une([elip((.55, -.30, -2.6), (.32, .42, .46)), membro((.60, -.40, -2.62), (1.05, -.95, -2.80), (.27, .17)), chifre((1.02, -.90, -2.85), (1.20, -.75, -3.20), (1.25, -.50, -3.60), .13, .006)], .12)
        ab = une([membro((1.05, -.95, -2.80), (1.12, -1.30, -2.10), (.17, .13)), elip((1.13, -1.36, -1.95), (.20, .13, .22))] + [chifre((1.13 + .11 * k, -1.36, -1.85), (1.13 + .26 * k, -1.26, -1.42), (1.13 + .30 * k, -1.62, -1.12), .085, .004, .8) for k in (-1, 0, 1)] + [chifre((1.0, -1.38, -2.05), (.82, -1.46, -1.95), (.78, -1.70, -1.72), .075, .004, .8)], .07)
        O.add('perna' + n, W(om), bx([.1, -1.2, -3.7, 1.45, .2, -2.05]), .026, 4500, PELE, 'p' + n, 'c3', W(lambda x, y, z: ss(.75, .40, x))); O.add('garra' + n, W(ab), bx([.6, -1.85, -3.05, 1.7, -.7, -1.0]), .024, 5500, PELE, 'm' + n, 'p' + n, W(lambda x, y, z: ss(-2.55, -2.85, z) * .5))
if __name__ == '__main__':
    so = sys.argv[3].split(',') if len(sys.argv) > 3 and sys.argv[3] != '-' else None; RED = float(sys.argv[4]) if len(sys.argv) > 4 else 1.
    if so: so = [q['nome'] for q in O.p if any(q['nome'].startswith(k) for k in so)]
    for q in O.p: q['tris'] = int(q['tris'] * RED)
    grava(sys.argv[2], O.faz(so), OSSOS)
