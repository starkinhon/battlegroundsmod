"""Mão de Areia do Gaara. Medidas da mão antiga mantidas (palma 1.05 x 1.2, dedos e dobras nos mesmos lugares), punho na origem do osso 'ma', dedos pra +Y, palma pra +Z.
O braço é uma coluna de areia reta pra -Y (ossos b0...), que quem anima deita na curva até o chão; 'mo' é o monte de onde ela brota."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from esc import *
O = Obra(1.1); AREIA, BRACO = 0, 1
DED = [(-.72, .9, .82), (-.25, 1.12, 1.0), (.24, 1.08, .94), (.70, .86, .74)]; SEG = (.44, .33, .26)   # x do jogo antigo (frente -Z); aqui x troca de sinal
OSSOS = {'raiz': ((0, 0, 0), None), 'ma': ((0, 0, 0), 'raiz'), 'mo': ((0, 0, 0), 'raiz')}
PASSO, NB = .62, 9
for i in range(NB): OSSOS[f'b{i}'] = ((0, -.55 - i * PASSO, 0), 'raiz')
for i, (x, y, l) in enumerate(DED):
    OSSOS[f'd{i}0'] = ((-x, y, 0), 'ma'); OSSOS[f'd{i}1'] = ((-x, y + l * SEG[0], 0), f'd{i}0'); OSSOS[f'd{i}2'] = ((-x, y + l * (SEG[0] + SEG[1]), 0), f'd{i}1')
def veio(x, y, z, a=.05):   # camadas de areia escorrendo: ondas compridas que se cruzam, mais grão
    q = ruido(x * .8 + 3, y * .55, z * .8); r = ruido(x * 2.2 + q * 2.2, y * .75 + 5, z * 2.2 + q * 1.5); return a * (1 - np.abs(r) * 1.7) + a * .35 * ruido(x * 7, y * 6, z * 7)
# ---- palma: osso de mão por baixo da areia ----
palma = une([caixa((0, .05, -.04), (.90, .92, .30), .28), elip((0, -.72, -.02), (.72, .62, .42)), elip((.62, -.28, .20), (.44, .66, .34), rz(-22)), elip((-.66, -.18, .16), (.34, .74, .30), rz(8)), elip((0, .72, .14), (.92, .30, .28))], .24)
ten = une([membro((-x * .55, -.55, -.30), (-x, y, -.20), (.12, .15)) for x, y, l in DED]); nos = une([elip((-x, y - .02, -.10), (.27, .25, .29)) for x, y, l in DED], .06)
vinco = une([fita(cat([(.86, .10, .42), (.35, .22, .42), (-.35, .52, .40), (-.80, .60, .36)], 14), .045), fita(cat([(.72, .02, .44), (.20, -.02, .40), (-.25, -.25, .38), (-.62, -.30, .40)], 14), .042), fita(cat([(.45, .16, .42), (.16, -.10, .42), (.06, -.50, .44), (.14, -.85, .40)], 14), .045)])
f_pal = lambda x, y, z: smax(smin(smin(palma(x, y, z), ten(x, y, z), .16), nos(x, y, z), .12), -vinco(x, y, z), .10) - veio(x, y, z)
O.add('palma', f_pal, [-1.35, -1.5, -.75, 1.35, 1.6, .85], .036, 15000, AREIA, 'ma', 'b0', lambda x, y, z: ss(-.45, -1.2, y) * .85)
# ---- dedos: três blocos cada, junta marcada, ponta em garra ----
for i, (x0, y0, l) in enumerate(DED):
    x0 = -x0; ys = [y0, y0 + l * SEG[0], y0 + l * (SEG[0] + SEG[1]), y0 + l * sum(SEG)]; k = 1 + (.08 if i == 1 else 0)
    r = [.255 * k, .235 * k, .205 * k]
    for j in range(3):
        a, b = ys[j], ys[j + 1]; fs = [membro((x0, a, 0), (x0, b, 0), (r[j], r[j] * .92), sz=.94), elip((x0, a, -.05), (r[j] * 1.10, r[j] * .92, r[j] * 1.10)), elip((x0, (a + b) / 2, r[j] * .42), (r[j] * .85, (b - a) * .46, r[j] * .75))]
        if j == 2: fs.append(chifre((x0, b - .10, -.02), (x0, b + .20, -.03), (x0, b + .38, .16), r[j] * .92, .012, .75))
        f = une(fs, .07); O.add(f'dedo{i}{j}', (lambda f: lambda x, y, z: f(x, y, z) - veio(x * 1.3 + i, y * 1.3, z * 1.3, .032))(f), [x0 - .42, a - .34, -.45, x0 + .42, b + (.55 if j == 2 else .30), .50], .026, 3600, AREIA, f'd{i}{j}', f'd{i}{j - 1}' if j else 'ma', (lambda a: lambda x, y, z: ss(a + .10, a - .20, y) * .5)(a))
# polegar: nasce no lado, aberto
PO = [V(-1.0, -.15, .06)]; an = np.radians(43)
for q in (.42, .34, .28): PO.append(PO[-1] + V(-np.sin(an), np.cos(an), 0) * q); an *= .82
for j in range(3): OSSOS[f'p{j}'] = (tuple(PO[j]), f'p{j - 1}' if j else 'ma')
for j in range(3):
    a, b = PO[j], PO[j + 1]; r = (.29, .25, .215)[j]; d = nz(b - a); fs = [membro(a, b, (r, r * .92)), elip(a, (r * 1.06,) * 3), elip((a + b) / 2 + V(0, 0, r * .4), (r * .85, .2, r * .7))]
    if j == 0: fs.append(elip(a + V(.34, -.14, .04), (.46, .40, .32)))
    if j == 2: fs.append(chifre(b - d * .08, b + d * .20, b + d * .36 + V(.06, 0, .14), r * .92, .012, .75))
    f = une(fs, .09); m = np.minimum(a, b) - .62; M = np.maximum(a, b) + .62; O.add(f'polegar{j}', (lambda f: lambda x, y, z: f(x, y, z) - veio(x * 1.3 + 9, y * 1.3, z * 1.3, .032))(f), [*m, *M], .028, 3600, AREIA, f'p{j}', f'p{j - 1}' if j else 'ma', (lambda a, d: lambda x, y, z: ss(.10, -.25, (x - a[0]) * d[0] + (y - a[1]) * d[1]) * .5)(a, d))
# ---- braço: coluna de areia torcida, mais grossa embaixo, com cordões que sobem em espiral ----
LB = PASSO * (NB - 1)
def raio(s): return .43 + .20 * ss(0, .12, s) + .25 * ss(.08, .5, s) + .75 * cl(s) ** 2.6
def f_br(x, y, z):
    s = (-.55 - y) / LB; r = raio(s); a = np.arctan2(x, z); q = np.sqrt(x * x + z * z); t = a * 3 - y * 1.35; c = 1 - np.abs(np.sin(t * .5 + .5 * ruido(x, y * .7, z))) ** .8; t2 = a * 5 + y * 2.1; return (q - r * (.90 + .20 * c + .07 * np.sin(t2))) * .70 - veio(x, y, z, .055)
for i in range(NB - 1):
    y1 = -.55 - i * PASSO + (.45 if i == 0 else 0); y0 = -.55 - (i + 1) * PASSO; R = float(raio((-.55 - y0) / LB)) * 1.25 + .15
    O.add(f'braco{i}', (lambda y0, y1: lambda x, y, z: np.maximum(f_br(x, y, z), np.maximum(y - y1 - .012, y0 - .012 - y)))(y0, y1), [-R, y0 - .07, -R, R, y1 + .07, R], .045, 3000, BRACO, f'b{i}', f'b{i + 1}', (lambda i: lambda x, y, z: cl((-.55 - i * PASSO - y) / PASSO))(i))
    O.p[-1].update(liso=f_br, tampas=(y1 + .012, y0 - .012), eixo=1)
# ---- monte: a areia do chão puxada pra cima em cristas ----
rng = np.random.default_rng(3); CR = []
for i in range(13):
    a = i / 13 * 2 * np.pi + rng.uniform(-.2, .2); R0 = rng.uniform(1.7, 2.5); h = rng.uniform(.35, .85); g = rng.uniform(-.5, .5); CR.append(fita(cat([(R0 * np.sin(a), -.05, R0 * np.cos(a)), (R0 * .68 * np.sin(a + g * .4), h * .45, R0 * .68 * np.cos(a + g * .4)), (.85 * np.sin(a + g), h * 1.3, .85 * np.cos(a + g))], 9), np.linspace(.16, .34, 9)))
f_mo = lambda x, y, z: smin(une(CR, .12)(x, y, z), elip((0, -.25, 0), (1.75, .75, 1.75))(x, y, z), .35) - veio(x, y * 1.5, z, .05)
O.add('monte', f_mo, [-2.9, -.12, -2.9, 2.9, 1.8, 2.9], .06, 9000, AREIA, 'mo')
if __name__ == '__main__':
    so = sys.argv[2].split(',') if len(sys.argv) > 2 and sys.argv[2] != '-' else None; RED = float(sys.argv[3]) if len(sys.argv) > 3 else 1.
    if so: so = [q['nome'] for q in O.p if any(q['nome'].startswith(k) for k in so)]
    for q in O.p: q['tris'] = int(q['tris'] * RED)
    grava(sys.argv[1], O.faz(so), OSSOS)
