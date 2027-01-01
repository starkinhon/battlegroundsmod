"""Soldado da fita vermelha em blocos. Var 0 = recruta de capacete e óculos, var 1 = sargento de boina, barba e cinto de granadas"""
import sys
from bloco import *
from soldado import M
B = Bloco('soldado', M.ossos, 64); J = {k: V(*p) for k, (p, *_) in M.ossos.items()}
fa, fb = rampa(.43, .50, .26), rampa(.35, .36, .29); fa2, fb2 = rampa(.31, .39, .20), rampa(.25, .27, .22); couro = rampa(.36, .22, .13); couro2 = rampa(.24, .15, .10); verm = rampa(.82, .13, .12); pa, pb = rampa(.92, .70, .53, forca=.7), rampa(.76, .51, .35, forca=.7); luva = rampa(.56, .40, .24); ouro = rampa(.93, .74, .28); aco = rampa(.25, .27, .32); mad = rampa(.48, .29, .15); cabelo = rampa(.20, .13, .10); lona = rampa(.55, .50, .32); gran = rampa(.24, .35, .18); vidro = rampa(.25, .60, .78)
def camu(q): x, y, z = (q.P * 8.5).T; return ruido(x, y + 5, z) > .16
farda = pinta(fa, fb, (camu, fa2, fb2)); lisa = pinta(fa2, fb2); bota = pinta(couro2); cinto = pinta(couro); pele = pinta(pa, pb); fita = pinta(verm); costura = lambda R: pinta(R, None, (lambda q: ((q.U == 1) | (q.V == 1)) & ((q.U + q.V) % 3 == 0), rampa(.70, .55, .34), None))
# tronco
B.cx('tronco', (0, 1.215, 0), (.47, .34, .27), farda); B.cx('tronco', (0, 1.0, 0), (.42, .16, .25), farda); B.cx('tronco', (0, 1.375, -.005), (.34, .05, .23), farda)
B.cx('tronco', (0, 1.15, .137), (.035, .42, .02), lisa); [B.cx('tronco', (0, y, .149), (.018, .018, .01), pinta(ouro)) for y in (1.02, 1.12, 1.22)]
B.par('tronco', (.125, 1.205, .140), (.13, .11, .035), farda, borda=1.6); B.par('tronco', (.125, 1.255, .146), (.142, .035, .035), lisa, borda=1.6); B.par('tronco', (.19, 1.385, 0), (.13, .02, .11), lisa, (0, 0, -8))
B.cx('tronco', (0, 1.17, -.195), (.30, .29, .13), costura(lona), borda=1.5); B.cx('tronco', (0, 1.345, -.19), (.36, .09, .10), farda, borda=1.5); B.par('tronco', (.10, 1.09, -.268), (.10, .10, .04), costura(lona), borda=1.5); B.par('tronco', (.155, 1.22, .0), (.045, .36, .29), cinto)
B.cx('quadril', (0, .845, 0), (.41, .14, .25), farda); B.cx('quadril', (0, .90, 0), (.445, .06, .28), cinto, borda=1.5); B.cx('quadril', (0, .90, .143), (.08, .065, .025), pinta(ouro), im={'f': (['.....', '.xxx.', '.x.x.', '.....'], {'x': (.35, .20, .08)})})
B.par('quadril', (.135, .87, .150), (.095, .10, .06), costura(couro), borda=1.5); B.par('quadril', (.232, .86, .0), (.05, .11, .11), costura(couro), borda=1.5)
# braços
B.tubo('braco*', (.262, 1.335, -.01), (.37, 1.05, -.02), .17, .185, farda, .0, .03, par=True); B.tubo('braco*', (.308, 1.215, -.013), (.334, 1.145, -.016), .188, .203, fita, par=True, borda=1.5)
B.tubo('ante*', J['anteE'], J['maoE'], .15, .155, farda, .05, -.04, par=True); B.tubo('ante*', (.402, .895, .04), (.408, .845, .055), .165, .17, lisa, par=True, borda=1.5)
B.par('mao*', (.411, .79, .072), (.115, .10, .115), pinta(luva)); B.par('mao*', (.414, .72, .095), (.10, .07, .12), pinta(luva, None, (lambda q: (q.U % 2 == 0) & (q.f == 'f'), couro, None))); B.par('mao*', (.375, .765, .135), (.035, .07, .05), pinta(luva))
# pernas
B.tubo('coxa*', (.115, .84, .0), (.155, .47, .035), .20, .235, farda, 0, .03, par=True); B.par('coxa*', (.235, .66, .02), (.04, .13, .13), farda, (0, 0, 5), borda=1.6)
B.tubo('canela*', (.155, .49, .035), (.16, .27, .0), .185, .205, farda, .0, .0, par=True); B.par('canela*', (.155, .465, .138), (.15, .13, .06), costura(couro), (-6, 0, 0), borda=1.5)
B.tubo('canela*', (.16, .31, .008), (.162, .10, -.012), .19, .20, bota, par=True); B.tubo('canela*', (.16, .325, .010), (.16, .285, .006), .21, .22, cinto, par=True, borda=1.5); B.par('pe*', (.166, .075, .015), (.185, .10, .20), bota); B.par('pe*', (.166, .06, .145), (.18, .085, .13), pinta(couro2, None, (lambda q: (q.n[1] > .5) & (np.abs(q.L[:, 0]) < .4) & (q.V % 3 == 0), lona, None))); B.par('pe*', (.166, .014, .055), (.20, .028, .33), pinta(rampa(.13, .10, .10)))
# lenço
B.cx('tronco', (0, 1.41, .01), (.31, .085, .29), fita, borda=1.4); B.cx('tronco', (0, 1.375, .125), (.22, .06, .09), fita); B.cx('tronco', (0, 1.335, .165), (.075, .065, .05), fita); B.cx('tronco', (.045, 1.23, .177), (.075, .17, .022), fita, (0, 0, 10)); B.cx('tronco', (-.045, 1.255, .182), (.065, .13, .022), fita, (0, 0, -14))
# rosto: 22 x 22 pontos
RO = ['......................'] * 5 + ['..ssssss......ssssss..', '...sssss......sssss...', '......................', '..kkkkkk......kkkkkk..', '..bbiipb......bpiibb..', '..bbiipb......bpiibb..', '..bbiiib......biiibb..', '......................'] + ['......................'] * 3 + ['......................', '.......mmmmmmmm.......', '........oooooo........', '......................', '......................', '......................']
CO = {'s': [(.24, .15, .10), (.14, .09, .07)], 'k': (.12, .07, .06), 'b': (.96, .95, .92), 'i': [(.30, .42, .22), (.34, .22, .12)], 'p': (.05, .04, .05), 'm': [(.45, .20, .16), (.36, .16, .12)], 'o': [(.74, .50, .38), (.60, .36, .26)]}
B.cx('cabeca', (0, 1.44, .0), (.17, .12, .17), pele); B.cx('cabeca', (0, 1.625, .015), (.345, .345, .335), pinta(pa, pb, (lambda q: (q.f in 'ted') & ((q.P[:, 2] < .02) | (q.P[:, 1] > 1.70)), cabelo, cabelo)), im={'f': (RO, CO)}, ao=.6); B.cx('cabeca', (0, 1.585, .195), (.055, .075, .04), pele); B.par('cabeca', (.182, 1.60, .0), (.03, .075, .06), pele); B.cx('cabeca', (0, 1.46, .035), (.27, .03, .26), pele)
# capacete (recruta)
N = dict(var=40); B.cx('cabeca', (0, 1.785, .0), (.43, .15, .43), lisa, **N); B.cx('cabeca', (0, 1.875, -.005), (.35, .045, .35), lisa, **N); B.cx('cabeca', (0, 1.665, -.115), (.43, .10, .20), lisa, **N); B.par('cabeca', (.20, 1.655, -.02), (.035, .11, .17), lisa, **N); B.cx('cabeca', (0, 1.715, .215), (.45, .025, .10), lisa, (8, 0, 0), borda=1.5, **N); B.cx('cabeca', (0, 1.625, -.225), (.44, .025, .07), lisa, (-12, 0, 0), **N)
B.cx('cabeca', (0, 1.79, .0), (.445, .045, .445), cinto, **N); B.par('cabeca', (.093, 1.795, .222), (.15, .105, .05), pinta(aco), borda=1.5, im={'f': (['.......', '.vvwwv.', '.vwwvv.', '.wwvvv.', '.......'], {'v': (.16, .42, .60), 'w': (.58, .86, .95)})}, **N); B.cx('cabeca', (0, 1.79, .235), (.04, .03, .03), pinta(aco), **N)
B.par('cabeca', (.176, 1.54, .06), (.012, .19, .03), cinto, **N)
# boina, barba, cicatriz, banda e granadas (sargento)
A = dict(var=20); B.cx('cabeca', (0, 1.775, .0), (.375, .04, .37), cinto, **A); B.cx('cabeca', (.02, 1.83, -.01), (.44, .085, .43), fita, (-4, 0, -7), borda=1.4, **A); B.cx('cabeca', (.215, 1.785, -.01), (.09, .12, .30), fita, (0, 0, -16), **A); B.cx('cabeca', (-.09, 1.825, .205), (.07, .075, .03), pinta(ouro), **A)
barba = pinta(cabelo, None, (lambda q: q.g > .7, rampa(.32, .22, .17), None)); B.cx('cabeca', (0, 1.475, .05), (.355, .07, .30), barba, **A); B.par('cabeca', (.165, 1.545, .05), (.035, .12, .24), barba, **A); B.par('cabeca', (.055, 1.535, .19), (.10, .03, .035), barba, (0, 0, -12), **A); B.cx('cabeca', (0, 1.44, .12), (.16, .05, .12), barba, **A); B.cx('cabeca', (.085, 1.62, .184), (.014, .13, .006), pinta(rampa(.60, .28, .24)), (0, 0, 14), **A)
B.cx('tronco', (0, 1.14, .145), (.075, .56, .035), cinto, (0, 0, 43), **A); B.cx('tronco', (0, 1.14, -.27), (.075, .56, .03), cinto, (0, 0, 43), **A)
for x, y in ((-.15, 1.29), (-.075, 1.215), (0, 1.14), (.075, 1.065), (.15, .99)): B.cx('tronco', (x, y, .185), (.065, .085, .065), pinta(gran, None, (lambda q: (q.U % 2 == 1) & (q.V % 3 == 1), rampa(.14, .22, .11), None)), borda=1.5, **A); B.cx('tronco', (x, y + .053, .185), (.032, .025, .032), pinta(aco), **A); B.cx('tronco', (x + .025, y + .045, .2), (.012, .05, .012), pinta(ouro), **A)
# fuzil
a = J['arma']; R = lambda c, t, m, r=None: B.cx('arma', a + V(*c), t, pinta(m), r, borda=1.4)
R((0, .02, .08), (.05, .075, .32), aco); R((0, .03, .35), (.058, .055, .24), mad); R((0, .045, .57), (.028, .028, .24), aco); R((0, .045, .69), (.042, .042, .06), aco); R((0, .002, -.18), (.042, .09, .24), mad, (9, 0, 0)); R((0, -.02, -.30), (.046, .11, .03), aco, (9, 0, 0)); R((0, -.055, .0), (.036, .11, .045), mad, (14, 0, 0)); R((0, -.085, .15), (.034, .15, .06), aco, (-12, 0, 0)); R((0, .072, .12), (.016, .03, .15), aco); R((0, .08, .62), (.012, .045, .02), aco)
if __name__ == '__main__': B.grava(sys.argv[1])
