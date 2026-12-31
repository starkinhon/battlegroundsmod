"""Saibaman em blocos: cabeção com veias, colete liso, braço e perna de anéis (cada anel é uma caixa), garras claras"""
import sys
from bloco import *
from saibaman import M
B = Bloco('saibaman', M.ossos, 64); J = {k: V(*p) for k, (p, *_) in M.ossos.items()}
verde = rampa(.62, .76, .25); veia = rampa(.26, .42, .12); esc = rampa(.17, .33, .15); esc2 = rampa(.24, .43, .19); den = rampa(.90, .95, .93); bo = rampa(.28, .05, .07); sulco = rampa(.38, .52, .15)
def veias(q): x, y, z = (q.P * 7.5).T; return (np.abs(ruido(x + 3, y, z)) < .055 + .05 * np.clip(q.P[:, 1] - 1.2, 0, 1)) & (q.P[:, 1] > 1.19 - q.P[:, 2] * .25)
meio = lambda q: (np.abs(q.P[:, 0] + .008 * np.sin(q.P[:, 1] * 40)) < .009) & (q.P[:, 1] > 1.2)
pele = pinta(verde); cab = pinta(verde, None, (veias, veia, None), (meio, veia, None)); mancha = pinta(verde, None, (lambda q: q.g > .9, sulco, None)); col = pinta(esc); col2 = pinta(esc2); anel = pinta(verde, None, (lambda q: q.V >= q.h - 1, sulco, None)); dente = pinta(den)
# cabeça
B.cx('cabeca', (0, 1.300, -.02), (.56, .34, .50), cab); B.cx('cabeca', (0, 1.49, -.025), (.45, .07, .40), cab); B.cx('cabeca', (0, 1.30, -.285), (.40, .26, .05), cab); B.cx('cabeca', (0, 1.115, .015), (.44, .10, .40), mancha)
B.cx('cabeca', (0, 1.045, .055), (.36, .10, .36), mancha); B.cx('cabeca', (0, .985, .075), (.24, .05, .28), mancha); B.par('cabeca', (.175, 1.075, .13), (.09, .09, .16), mancha)
B.par('cabeca', (.105, 1.172, .222), (.20, .055, .075), cab, (0, 0, 20), borda=1.5); B.cx('cabeca', (0, 1.095, .235), (.05, .05, .05), pele)
B.par('cabeca', (.105, 1.115, .205), (.125, .062, .05), col, im={'f': (['xxxxxxxx', 'xvvvvvvx', 'xvlvpvvx', '.xvvvvx.'], {'x': (.10, .12, .05), 'v': (.90, .12, .08), 'l': (1., .55, .35), 'p': (.25, .0, .03)})}, ao=.2)
B.cx('cabeca', (0, 1.035, .228), (.25, .045, .03), pinta(bo), im={'f': (['d.d.d.d.d.d.d', 'd.d.d.d.d.d.d', '.............'], {'d': (.93, .96, .92)})}, ao=.2)
for i, (x, y, z, w, h) in enumerate([(.31, 1.17, -.03, .12, .15), (.385, 1.225, -.06, .10, .12), (.45, 1.29, -.09, .08, .09), (.50, 1.345, -.11, .06, .055)]): B.par('cabeca', (x, y, z), (w, h, .055), pinta(verde, None, (lambda q: (np.abs(q.L[:, 0]) < .7) & (np.abs(q.L[:, 1]) < .45) & (q.n[2] > .5), sulco, None)), (0, 25, 24))
B.cx('tronco', (0, .94, .0), (.19, .12, .19), pele)
# colete e calção
B.cx('tronco', (0, .815, -.005), (.42, .20, .27), col); B.cx('tronco', (0, .685, .0), (.34, .12, .24), col, k=-.06); B.par('tronco', (.095, .815, .125), (.175, .13, .06), col2, borda=1.5); B.cx('tronco', (0, .915, -.005), (.30, .05, .23), col2)
B.par('tronco', (.052, .70, .115), (.09, .055, .03), col2); B.par('tronco', (.052, .635, .115), (.09, .055, .03), col2)
B.par('braco*', (.235, .885, 0), (.17, .11, .21), col2, (0, 0, -34), borda=1.5); B.par('braco*', (.272, .82, 0), (.17, .08, .19), col, (0, 0, -34))
B.cx('quadril', (0, .535, .0), (.36, .15, .25), col); B.cx('quadril', (0, .610, .0), (.37, .035, .26), col2, borda=1.5)
B.tubo('coxa*', (.115, .53, .0), (.146, .345, .03), .205, .225, col, par=True); B.tubo('coxa*', (.144, .355, .028), (.148, .325, .032), .22, .24, col2, par=True, borda=1.5)
# anéis
def an(o, a, b, n, w0, w1):
    a, b = V(*a), V(*b)
    for i in range(n): w = w0 + (w1 - w0) * i / max(n - 1, 1) - .022 * (i % 2); B.tubo(o, a + (b - a) * i / n, a + (b - a) * (i + 1) / n, w, w, anel, .004, .004, par=True, borda=1.6)
an('braco*', (.285, .80, 0), J['anteE'], 4, .125, .115); an('ante*', J['anteE'] + V(-.008, .02, -.004), J['maoE'], 6, .115, .125); an('coxa*', (.144, .34, .03), J['canelaE'], 2, .155, .15); an('canela*', J['canelaE'] + V(0, .02, .0), (.155, .075, -.01), 6, .15, .125)
# mão e pé
B.par('mao*', (.443, .415, .10), (.10, .10, .10), mancha)
for dx, dz in ((-.036, .0), (.0, .008), (.036, .0)): B.par('mao*', (.447 + dx, .345, .125 + dz), (.03, .07, .035), pele); B.par('mao*', (.447 + dx, .28, .135 + dz), (.02, .07, .022), dente)
B.par('mao*', (.392, .39, .145), (.032, .06, .035), pele); B.par('mao*', (.389, .34, .16), (.02, .05, .022), dente)
B.par('pe*', (.158, .05, .02), (.13, .085, .20), mancha)
for d in (-.045, .0, .045): B.par('pe*', (.160 + d, .032, .15), (.038, .055, .09), pele); B.par('pe*', (.160 + d, .020, .215), (.024, .03, .05), dente)
if __name__ == '__main__': B.grava(sys.argv[1])
