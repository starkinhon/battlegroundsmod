"""Ratos da Makima: ratazana de esgoto. Três corpos diferentes lado a lado (x = 0, 1, 2; ossos com o número): o gordo, o magro e o novo. Frente +Z, uma unidade = um bloco num rato de escala 1."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from esc import *
O = Obra(.12); OSSOS = {'raiz': ((0, 0, 0), None)}; PELO, PELE, OLHO, DENTE = 0, 1, 2, 3
def rato(i, L, W, H, cab, ore, rab, fof):
    X = float(i); o = lambda n: n + str(i); p = lambda *a: V(X + a[0], a[1], a[2]); lado = lambda f: (lambda x, y, z: f(np.abs(x - X) + X, y, z)); zc = L * .46; yc = H * .62; k = cab
    OSSOS[o('r')] = ((X, 0, 0), 'raiz'); OSSOS[o('c')] = ((X, H * .5, 0), o('r')); OSSOS[o('h')] = ((X, yc + .01, zc - .02), o('c'))
    # corpo: garupa alta e cheia, ombro mais estreito, barriga perto do chão
    corpo = une([elip(p(0, H * .56, -L * .20), (W * .56, H * .52, L * .34)), elip(p(0, H * .54, L * .12), (W * .47, H * .44, L * .30)), elip(p(0, yc, zc * .86), (W * .36, H * .36, L * .18)), lado(elip(p(W * .34, H * .40, -L * .26), (W * .28, H * .38, L * .19))), lado(elip(p(W * .30, H * .36, L * .24), (W * .20, H * .30, L * .12)))], .035)
    def pelo(x, y, z, a=1.): q = ruido(x * 14, y * 14, z * 6); return a * fof * (.010 * np.abs(ruido(x * 34 + q, y * 34, z * 15 + y * 12)) + .006 * q)
    dorso = lambda x, y, z: ss(.22 * H, .55 * H, y + .012 * ruido(x * 20, y * 20, z * 9))
    O.add(o('corpo'), lambda x, y, z: corpo(x, y, z) - pelo(x, y, z), [X - W * .75, -.01, -L * .62, X + W * .75, H * 1.25, L * .72], .0085, 2600, PELO, o('c'), o('h'), lambda x, y, z: ss(zc - .07, zc + .02, z) * .9, dorso)
    # cabeça comprida, focinho fino e virado de leve pra baixo
    zf = zc + k * 1.12; cb = une([elip(p(0, yc + .012, zc + k * .22), (k * .46, k * .43, k * .52)), membro(p(0, yc + .004, zc + k * .40), p(0, yc - k * .16, zf), (k * .36, k * .125)), lado(elip(p(k * .20, yc - k * .06, zc + k * .52), (k * .20, k * .20, k * .30))), lado(elip(p(k * .075, yc - k * .15, zf - k * .06), (k * .10, k * .095, k * .13)))], .018)
    orb = lado(elip(p(k * .325, yc + k * .15, zc + k * .52), (k * .10, k * .10, k * .11))); boca = lado(fita(np.array([p(0, yc - k * .28, zf - k * .02), p(k * .12, yc - k * .27, zf - k * .25), p(k * .20, yc - k * .22, zf - k * .45)]), k * .022))
    O.add(o('cabeca'), lambda x, y, z: smax(smax(cb(x, y, z), -orb(x, y, z), .006), -boca(x, y, z), .006) - pelo(x, y, z, .55), [X - k * .7, yc - k * .7, zc - k * .5, X + k * .7, yc + k * .7, zf + k * .25], .0065, 2200, PELO, o('h'), o('c'), lambda x, y, z: ss(zc + .02, zc - .05, z) * .6, lambda x, y, z: ss(yc - k * .22, yc + k * .02, y))
    # orelhas: concha fina
    oc = V(k * .33, yc + k * .50, zc + k * .08); R = ry(38) @ rx(-14) @ rz(-16); con = move(tira(elip((0, 0, 0), (ore * .5, ore * .56, .010)), elip((0, -.004, .012), (ore * .40, ore * .45, .012)), .004), V(X, 0, 0) + oc, R)
    O.add(o('orelha'), lado(con), [X - k * 1.05, yc + k * .1, zc - k * .5, X + k * 1.05, yc + k * .55 + ore * .7, zc + k * .6], .0048, 1300, PELE, o('h'))
    O.add(o('olho'), lado(elip(p(k * .315, yc + k * .15, zc + k * .52), (k * .088, k * .088, k * .098))), [X - k * .5, yc, zc + k * .3, X + k * .5, yc + k * .35, zc + k * .75], .006, 260, OLHO, o('h'))
    O.add(o('nariz'), une([elip(p(0, yc - k * .13, zf + k * .10), (k * .070, k * .058, k * .055)), lado(elip(p(k * .035, yc - k * .15, zf + k * .11), (k * .04, k * .035, k * .035)))], .006), [X - k * .2, yc - k * .3, zf - k * .05, X + k * .2, yc + k * .05, zf + k * .25], .005, 240, PELE, o('h'))
    O.add(o('dente'), lado(caixa(p(k * .030, yc - k * .31, zf - k * .015), (k * .026, k * .075, k * .016), .003)), [X - k * .15, yc - k * .5, zf - k * .15, X + k * .15, yc - k * .15, zf + k * .1], .0045, 160, DENTE, o('h'))
    # bigodes: fio de três faces, que a malha de células não alcança
    VV, TT, NN = [], [], []
    for s in (1, -1):
        for j in range(6):
            a = -.45 + .19 * j; q = k * (1.15 + .1 * (j % 3)); B = bez(p(s * k * .10, yc - k * .14 + a * .02, zf - k * .06), p(s * (k * .11 + q * .45), yc - k * .12 + a * q * .45, zf + k * .02), p(s * (k * .11 + q * .72), yc - k * .22 + a * q * .7, zf - k * .30), 6); b0 = len(VV)
            for m, c in enumerate(B):
                for g in range(3): an = g * 2.0944; d = V(0, np.cos(an), np.sin(an)); VV.append(c + d * .0014 * (1 - m / 5.6)); NN.append(d)
            for m in range(5):
                for g in range(3): u, v, w, z = b0 + m * 3 + g, b0 + m * 3 + (g + 1) % 3, b0 + m * 3 + 3 + g, b0 + m * 3 + 3 + (g + 1) % 3; TT += [(u, w, v), (v, w, z)] if s > 0 else [(u, v, w), (v, z, w)]
    O.crua(o('bigode'), VV, TT, NN, DENTE, o('h'), luz=np.ones(len(VV)))
    # patas: mão rosada de quatro dedos na frente, pé comprido atrás
    for s, n in ((1, 'E'), (-1, 'D')):
        for t, x0, y0, z0, r in (('f', W * .36, H * .30, L * .26, .85), ('b', W * .46, H * .34, -L * .24, 1.2)):
            q = f'{t}{n}{i}'; OSSOS[q] = (tuple(p(s * x0, y0, z0)), o('c')); e = .030 * r; cz = z0 + (.012 if t == 'f' else .022)
            pt = [membro(p(s * x0, y0, z0), p(s * x0, .020, cz - .008), (.030 * r, .013 * r)), membro(p(s * x0, .010, cz - (.004 if t == 'f' else .035)), p(s * x0, .009, cz + .020 * r), (.011 * r, .012 * r), sx=1.25)] + [chifre(p(s * x0 + (d - 1.5) * .0075 * r, .009, cz + .018 * r), p(s * x0 + (d - 1.5) * .011 * r, .012, cz + .036 * r), p(s * x0 + (d - 1.5) * .013 * r, .003, cz + .052 * r), .0055, .0015, .8) for d in range(4)]
            O.add('pata' + q, une(pt, .008), [X + s * x0 - .05, -.004, z0 - .07, X + s * x0 + .05, y0 + .045, cz + .09], .0056, 700, PELE, q, linha=lambda x, y, z: ss(.036, .024, y))
    # rabo pelado, em anéis: 6 ossos em corrente
    n = 26; T = np.linspace(0, 1, n); P = np.stack([X + 0 * T, H * .36 - (H * .36 - .014) * ss(0, .30, T), -L * .50 - rab * T], 1); O.add(o('raiz_rabo'), elip(p(0, H * .40, -L * .50), (W * .16, H * .18, .035)), [X - W * .3, H * .1, -L * .5 - .06, X + W * .3, H * .7, -L * .5 + .06], .008, 240, PELO, o('c'))
    for j in range(6): OSSOS[f't{j}{i}'] = (tuple(V(X, np.interp(j / 6, T, P[:, 1]), -L * .50 - rab * j / 6)), f't{j - 1}{i}' if j else o('c'))
    rt = lambda y: 0
    fr = fita(P, .0170 * (W / .19) * (1 - T) ** .62 + .0028); an = lambda x, y, z: fr(x, y, z) + .0011 * np.sin(z * 420)
    for j in range(6):
        z1, z0 = -L * .50 - rab * j / 6 + (.02 if j == 0 else 0), -L * .50 - rab * (j + 1) / 6
        O.add(f'rabo{j}{i}', (lambda z0, z1: lambda x, y, z: np.maximum(an(x, y, z), np.maximum(z - z1 - .003, z0 - .003 - z)))(z0, z1), [X - .035, -.012, z0 - .012, X + .035, H * .5, z1 + .012], .0046, 260, PELE, f't{j}{i}', f't{min(j + 1, 5)}{i}', (lambda j: lambda x, y, z: cl((-L * .50 - rab * j / 6 - z) / (rab / 6)))(j)); O.p[-1].update(liso=an, tampas=(z1 + .003, z0 - .003) if j < 5 else (z1 + .003,))
rato(0, .43, .205, .165, .150, .082, .50, 1.); rato(1, .40, .150, .130, .130, .088, .60, .7); rato(2, .30, .150, .125, .125, .098, .38, 1.25)
if __name__ == '__main__':
    so = sys.argv[2].split(',') if len(sys.argv) > 2 and sys.argv[2] != '-' else None; RED = float(sys.argv[3]) if len(sys.argv) > 3 else 1.
    if so: so = [q['nome'] for q in O.p if any(q['nome'].startswith(k) for k in so)]
    for q in O.p: q['tris'] = int(q['tris'] * RED)
    grava(sys.argv[1], O.faz(so), OSSOS)
