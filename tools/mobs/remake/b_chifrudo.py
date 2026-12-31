"""Chifrudo em blocos: quatro patas, gola em leque, três chifres, bico e clava no rabo. Var 1 = alfa. Patas da frente = ossos f*"""
import sys
from bloco import *
O = esqueleto({'raiz': ((0, 0, 0), None, None, 1), 'quadril': ((0, 1.15, -.75), 'raiz', None, 1), 'tronco': ((0, 1.18, -.25), 'quadril', None, 1), 'pescoco': ((0, 1.20, .72), 'tronco', None, 1), 'cabeca': ((0, 1.16, .95), 'pescoco', None, 1), 'mandibula': ((0, .92, 1.25), 'cabeca', None, 1),
 'cauda1': ((0, 1.22, -1.15), 'quadril', None, 1), 'cauda2': ((0, 1.10, -1.62), 'cauda1', None, 1), 'cauda3': ((0, .98, -2.05), 'cauda2', None, 1), 'cauda4': ((0, .92, -2.42), 'cauda3', None, 1),
 'coxa*': ((.40, 1.12, -.78), 'quadril', None, 1), 'canela*': ((.47, .62, -.56), 'coxa*', None, 1), 'pe*': ((.47, .17, -.80), 'canela*', None, 1),
 'fcoxa*': ((.42, .98, .42), 'tronco', None, 1), 'fcanela*': ((.49, .56, .24), 'fcoxa*', None, 1), 'fpe*': ((.49, .17, .44), 'fcanela*', None, 1)})
B = Bloco('chifrudo', O, 48); J = {k: V(*p) for k, (p, *_) in O.items()}
p0, p1 = rampa(.27, .53, .52), rampa(.40, .17, .15); e0, e1 = rampa(.13, .31, .35), rampa(.19, .08, .10); c0, c1 = rampa(.88, .82, .60), rampa(.82, .62, .44); g0, g1 = rampa(.87, .38, .20), rampa(.95, .70, .18); g2, g3 = rampa(.97, .78, .34), rampa(.36, .10, .12); osso = rampa(.93, .87, .72); osso2 = rampa(.72, .60, .42); bico = rampa(.36, .30, .26); boca = rampa(.55, .16, .18); unha = rampa(.80, .72, .56)
fr = lambda v: np.abs(v - np.floor(v) - .5)
pinta_ = lambda q: q.g > .88
manchas = lambda q: (fr(1.15 * (q.P[:, 2] + q.r * .22)) < .15) & (q.P[:, 1] > 1.12 + .16 * q.r) & (q.n[1] > -.5)
couro = pinta(p0, p1, (pinta_, e0, e1), (manchas, e0, e1)); liso = pinta(p0, p1, (pinta_, e0, e1)); clara = pinta(c0, c1); esc = pinta(e0, e1); os_ = pinta(osso); os2 = pinta(osso2); bc = pinta(bico); un = pinta(unha)
E = dict(esc=.05)
# corpo
B.cx('quadril', (0, 1.24, -.80), (1.02, .84, .80), couro, **E); B.cx('quadril', (0, 1.30, -1.18), (.76, .60, .20), couro, **E); B.cx('tronco', (0, 1.31, -.08), (1.22, .96, .98), couro, **E); B.cx('tronco', (0, 1.24, .53), (1.06, .84, .42), couro, **E); B.cx('tronco', (0, 1.80, -.08), (.74, .08, .86), couro, **E)
B.cx('quadril', (0, .80, -.76), (.80, .16, .74), clara, borda=1.3); B.cx('tronco', (0, .82, -.22), (.96, .18, .36), clara, borda=1.3); B.cx('tronco', (0, .82, .12), (.92, .18, .32), clara, borda=1.3); B.cx('tronco', (0, .84, .45), (.80, .18, .34), clara, borda=1.3)
for i, (z, y, x, o) in enumerate([(-1.02, 1.62, .26, 'quadril'), (-.70, 1.67, .32, 'quadril'), (-.36, 1.80, .38, 'tronco'), (-.02, 1.84, .40, 'tronco'), (.32, 1.80, .37, 'tronco')]):
    B.par(o, (x, y, z), (.20, .13, .22), esc, (0, 0, -12), borda=1.5); B.par(o, (x + .02, y + .09, z - .01), (.10, .10, .12), os2, (0, 0, -12)); B.par(o, (x + .03, y + .20, z - .03), (.07, .18, .08), os_, (-14, 0, -14), var=20)
    B.par(o, (.52 if o == 'quadril' else .615, y - .40, z), (.06, .16, .18), esc, borda=1.5)
B.cx('pescoco', (0, 1.20, .84), (.74, .70, .34), couro, **E); B.cx('pescoco', (0, .86, .84), (.56, .12, .32), clara)
# rabo e clava
for i, (w, h) in enumerate([(.62, .56), (.46, .42), (.34, .31)]):
    a, b = J['cauda%d' % (i + 1)], J['cauda%d' % (i + 2)]; o = 'cauda%d' % (i + 1); m = (a + b) / 2; B.tubo(o, a, m, w, h, couro, .14, .04, **E); B.tubo(o, m, b, w * .86, h * .86, couro, .02, .08, **E); B.par(o, m + V(w * .30, h * .5, 0), (.10, .10, .13), os2)
B.cx('cauda4', (0, .92, -2.48), (.24, .22, .24), couro); B.cx('cauda4', (0, .93, -2.68), (.56, .34, .40), os2, borda=1.5); B.cx('cauda4', (0, .93, -2.68), (.40, .44, .30), os2, borda=1.5); B.cx('cauda4', (0, .93, -2.90), (.32, .24, .12), os2)
for x, y, z, s, r in [(.33, .95, -2.60, (.14, .12, .12), 0), (.33, .95, -2.80, (.12, .11, .11), 0), (.13, 1.19, -2.68, (.12, .16, .12), 0)]: B.par('cauda4', (x, y, z), s, os_, borda=1.5)
B.cx('cauda4', (0, .95, -3.00), (.12, .12, .12), os_)
# pernas
def perna(f, w0, d0, w1):
    a, b, c = J[f + 'coxaE'], J[f + 'canelaE'], J[f + 'peE']; B.tubo(f + 'coxa*', a + V(0, .10, 0), b, w0, d0, couro if not f else liso, .06, .06, par=True, **E); B.tubo(f + 'canela*', b, c, w1, w1 * 1.08, liso, .08, .02, par=True, **E); B.par(f + 'pe*', c + V(0, -.045, .03), (.38, .25, .40), liso, borda=1.3)
    for d in (-.115, 0, .115): B.par(f + 'pe*', c + V(d, -.11, .235), (.095, .12, .09), un, borda=1.5)
perna('', .44, .62, .31); perna('f', .38, .46, .29); B.par('fcanela*', J['fcanelaE'] + V(.13, .02, -.02), (.08, .16, .18), esc, borda=1.5)
# cabeça
B.cx('cabeca', (0, 1.17, 1.20), (.76, .62, .56), liso, **E); B.cx('cabeca', (0, 1.03, 1.60), (.54, .44, .40), liso, **E); B.cx('cabeca', (0, 1.27, 1.56), (.38, .10, .40), couro, **E); B.par('cabeca', (.33, .95, 1.36), (.18, .26, .34), liso, **E); B.par('cabeca', (.44, .93, 1.24), (.14, .11, .12), os_)
B.cx('cabeca', (0, .99, 1.86), (.42, .36, .20), bc, borda=1.4); B.cx('cabeca', (0, .93, 1.99), (.28, .30, .12), bc, borda=1.4); B.cx('cabeca', (0, .80, 2.03), (.16, .14, .09), bc); B.par('cabeca', (.215, 1.10, 1.83), (.02, .07, .08), pinta(rampa(.12, .07, .08)))
B.cx('mandibula', (0, .77, 1.50), (.44, .14, .52), pinta(c0, c1, (lambda q: np.full(len(q.U), q.n[1] > .5), boca, None))); B.cx('mandibula', (0, .77, 1.82), (.32, .13, .18), bc)
IR = {'i': [(1., .80, .20), (1., .92, .35)], 'p': (.05, .03, .04), 'e': [(.09, .22, .25), (.14, .05, .07)]}
B.par('cabeca', (.365, 1.265, 1.375), (.10, .17, .19), liso, im={'e': (['eeeeee', 'eippie', '.ippi.', '.iiii.', '......'], IR), 'f': (['eee', 'ipi', 'ipi', 'iii', '...'], IR)}, ao=.3); B.par('cabeca', (.35, 1.385, 1.36), (.17, .09, .30), esc, (10, 0, 12), borda=1.5)
def chifre(P, w, var=0, par=True):
    for i in range(len(P) - 1): k = w[i]; B.tubo('cabeca', P[i], P[i + 1], k, k, os_ if i else os2, .0, .02, par=par, borda=1.6, var=var)
chifre([(.21, 1.40, 1.26), (.27, 1.56, 1.42), (.32, 1.68, 1.62), (.34, 1.75, 1.84), (.34, 1.80, 2.02)], [.17, .135, .10, .06]); chifre([(0, 1.28, 1.70), (0, 1.42, 1.79), (0, 1.56, 1.83)], [.14, .085], par=False); chifre([(.34, 1.78, 2.00), (.34, 1.86, 2.22), (.33, 1.96, 2.36)], [.06, .04], var=20)
# gola: cinco folhas em leque, cada uma com miolo claro e ponta de osso
olho = lambda q: np.hypot(q.L[:, 0] * .9, (q.L[:, 1] - .18) * 1.1); face = lambda q: abs(q.n[2]) > .5
folha = pinta(p0, p1, (lambda q: face(q) & (q.L[:, 1] > -.75), g0, g1), (lambda q: face(q) & (olho(q) < .55), g2, g3), (lambda q: face(q) & (olho(q) < .26), e0, e1), (lambda q: (np.abs(q.L[:, 0]) > .86) | (q.L[:, 1] > .9), p0, p1))
T = gira((-24, 0, 0)); C = V(0, 1.24, 1.02)
for i, a in enumerate((-84, -44, 0, 44, 84)):
    R = T @ gira((0, 0, -a)); h = .72 if i == 2 else .68; z = V(0, 0, -.025 * (i % 2)); B.cx('cabeca', C + R @ (V(0, .16 + h / 2, 0) + z), (.50 if i == 2 else .47, h, .10), folha, R, borda=1.4)
    for x in ((-.14, .14) if i != 2 else (-.16, .0, .16)): B.cx('cabeca', C + R @ (V(x, .20 + h, 0) + z), (.11, .13, .10), os_, R @ gira((0, 0, 45)) if 0 else R, borda=1.6); B.cx('cabeca', C + R @ (V(x, .31 + h, 0) + z), (.06, .12, .07), os_, R, var=20)
if __name__ == '__main__': B.grava(sys.argv[1])
