"""Raptor e tiranossauro em blocos, em cima dos esqueletos de dino.py. Medidas do tiranossauro; o raptor encolhe por e"""
import sys
from bloco import *
from dino import TREX, RAPT, ss
fr = lambda v: np.abs(v - np.floor(v) - .5)
def faz(M, e, dens, g):
    H, CB, BR, FO = g['H'], g['CB'], g['BR'], g['FOC']; y = lambda v: float(v + H * ss(1.8, 3.8, v)); hp = V(0, y(4.75), .15); c = lambda x, Y, z: tuple(hp + V(x, Y, z) * CB); t = lambda *a: tuple(v * CB for v in a)
    B = Bloco(M.nome, M.ossos, dens, e); J = {k: V(*p) / e for k, (p, *_) in M.ossos.items()}
    pele, esc, cre = [[rampa(*k) for k in g[n]] for n in ('pele', 'esc', 'cre')]; unha = rampa(*g['unha']); den = rampa(.97, .93, .80); boca = rampa(.48, .09, .12); lin = rampa(.88, .36, .42); lab = [rampa(*(V(*k) * .72)) for k in g['pele']]
    lista = lambda q: (fr(g['LF'] * (q.P[:, 1] * 1.0 + q.P[:, 2] * .9 - np.abs(q.P[:, 0]) * .45 + q.r * .22)) < .17) & (np.where(q.P[:, 1] > 1.9, -q.P[:, 2] - .05 + (q.P[:, 1] > 4) * .3, 1) > .12 + .3 * q.r) & (q.n[1] > -.5)
    baixo = lambda q: q.L[:, 2] * -np.sign(q.R[1, 2]) > .55
    pinta_ = lambda q: (q.g > .86)
    couro = pinta(*pele, (pinta_, *lab), (lista, *esc)); coxa = pinta(*pele, (pinta_, *lab), (lambda q: (fr(g['LF'] * (q.P[:, 1] * 1.2 + q.P[:, 2] * .5 + q.r * .2)) < .15) & (np.abs(q.P[:, 0]) > .9) & (q.P[:, 2] < .35 + .3 * q.r) & (q.P[:, 1] > 1.3), *esc)); rabo = pinta(*pele, (pinta_, *lab), (lambda q: fr(g['LF'] * .8 * (q.P[:, 2] + q.r * .12)) < .17, *esc), (baixo, *cre)); liso = pinta(*pele, (pinta_, *lab)); clara = pinta(*cre); escura = pinta(*esc); garra = pinta(unha)
    cab = pinta(*pele, (pinta_, *lab), (lambda q: (fr(1.35 * (q.P[:, 2] / CB + q.r * .1)) < .15) & (q.P[:, 1] > hp[1] + .35 * CB + .12 * q.r) & (q.P[:, 2] < hp[2] + .9 * CB), *esc)); labio = pinta(*pele, (pinta_, *lab), (lambda q: q.V >= q.h - max(1, q.h // 7), *lab))
    cru = B.cx; couros = (couro, coxa, rabo, liso, cab, labio)
    B.cx = lambda o, c_, t_, m, *a, **k: cru(o, c_, t_, m, *a, **{**dict(esc=.055 if any(m is x for x in couros) else 0.), **k})
    # tronco
    B.cx('quadril', (0, 2.18, -.15), (1.62, 1.22, 1.55), couro); B.cx('quadril', (0, 1.56, -.10), (1.0, .5, 1.15), clara); B.cx('quadril', (0, 2.12, -.86), (1.3, 1.0, .5), couro)
    B.cx('tronco', (0, y(3.0), .06), (1.86, 1.12, 1.68), couro); B.cx('tronco', (0, y(3.68), .10), (1.62, .72, 1.42), couro); B.cx('tronco', (0, y(3.35), -.72), (1.2, 1.3, .36), couro)
    B.cx('pescoco', (0, y(4.28), .10), (1.24, .84, 1.14), couro)
    for i, (Y, w, z, o) in enumerate([(1.80, .96, .66, 'quadril'), (2.12, 1.10, .74, 'quadril'), (2.46, 1.20, .84, 'tronco'), (2.80, 1.26, .97, 'tronco'), (3.14, 1.22, .99, 'tronco'), (3.48, 1.12, .92, 'tronco'), (3.80, 1.00, .86, 'tronco'), (4.10, .88, .74, 'pescoco'), (4.40, .78, .72, 'pescoco')]): B.cx(o, (0, y(Y), z - .13), (w, .30, .36), clara, ao=.8, borda=1.4)
    for Y, z, k, a, o in [(4.35, -.52, .8, 0, 'pescoco'), (3.86, -.72, .95, 0, 'tronco'), (3.40, -.94, 1.1, 0, 'tronco'), (2.92, -.92, 1.05, 0, 'tronco'), (2.42, -1.12, .95, 0, 'quadril')]: B.cx(o, (0, y(Y), z), (.20 * k, .34 * k, .34 * k), escura, (45, 0, 0))
    # cauda: cada osso com duas caixas que afinam
    tp = [J['cauda%d' % i] for i in (1, 2, 3, 4)] + [V(0, .75, -.75 - 4.1 * g['tz'])]; tr = [.74, .57, .43, .29, .13]
    for i in range(4):
        a, b = tp[i], tp[i + 1]; m = (a + b) / 2; r0, r1 = tr[i], tr[i + 1]; o = 'cauda%d' % (i + 1); B.tubo(o, a, m, r0 * 2, r0 * 1.9, rabo, .18, .06); rm = (r0 + r1) / 2 * .97; B.tubo(o, m, b, rm * 2, rm * 1.9, rabo, .02, .10)
        if i < 3: q = eixo(a, b); B.cx(o, m - q[:, 2] * (rm * 1.02), (.17 - .03 * i, .30 - .05 * i, .30 - .05 * i), escura, q @ gira((45, 0, 0)))
    # pernas
    B.tubo('coxa*', (.74, 2.42, -.10), (.93, 1.34, .26), .80, 1.12, coxa, 0, 0, par=True); B.tubo('coxa*', (.90, 1.62, .16), (.95, 1.18, .33), .66, .82, coxa, par=True)
    B.tubo('canela*', (.95, 1.36, .30), (.92, .42, -.05), .56, .62, liso, .05, .05, par=True); B.par('pe*', (.93, .30, .06), (.64, .44, .70), liso)
    for d in (-.26, .0, .26): B.par('pe*', (.94 + d * 1.05, .18, .58), (.235, .30, .56), liso); B.par('pe*', (.94 + d * 1.08, .10, .92), (.15, .19, .24), garra)
    # braços
    sh, el, pu = J['bracoE'], J['anteE'], J['maoE']; B.tubo('braco*', sh, el, .40 * BR, .42 * BR, liso, .14, .08, par=True); B.tubo('ante*', el, pu, .31 * BR, .31 * BR, liso, .10, .04, par=True); B.par('mao*', pu + V(0, -.02, .09) * BR, (.33 * BR, .25 * BR, .26 * BR), liso)
    for dx in (-.10, .10): B.par('mao*', pu + V(dx, -.10, .25) * BR, (.12 * BR, .15 * BR, .17 * BR), liso); B.par('mao*', pu + V(dx, -.24, .32) * BR, (.09 * BR, .20 * BR, .09 * BR), garra)
    # cabeça
    zc = 1.05 + (FO - 1) * .6; zf = zc + .72 * FO
    B.cx('cabeca', c(0, .44, .10), t(1.30, .92, 1.12), cab); B.cx('cabeca', c(0, .92, .02), t(.98, .16, .84), cab); B.cx('cabeca', c(0, .40, -.50), t(1.04, .72, .22), cab)
    B.cx('cabeca', c(0, .33, zc), t(1.00, .46, 1.44 * FO), labio); B.cx('cabeca', c(0, .58, zc - .10), t(.74, .16, 1.10 * FO), cab); B.par('cabeca', c(.21, .64, zf - .22), t(.21, .15, .26), liso, im={'f': (['....', '.xx.'], {'x': (.10, .05, .06)})})
    B.par('cabeca', c(.62, .36, .02), t(.14, .50, .60), cab); B.par('cabeca', c(.655, .44, -.18), t(.10, .16, .14), escura); B.cx('cabeca', c(0, .20, -.44), t(1.16, .42, .30), cab)
    B.par('cabeca', c(.55, .14, .42), t(.22, .34, .48), liso)
    B.par('cabeca', c(.42, .895, .50), t(.44, .15, .50), escura, (10, 0, 13), borda=1.2)
    P = {'p': (.05, .03, .04), 'i': [g['iris'][0], g['iris'][1]], 'l': [tuple(V(*k) * .5 + .5) for k in g['iris']], 'e': [tuple(V(*k) * .55) for k in g['esc']], 'b': (1, 1, 1)}
    olho = g['olho']; B.par('cabeca', c(.50, .67, .60), t(*g['ot']), liso, im={'f': (olho[0], P), 'e': (olho[1], P)}, ao=.3)
    # boca
    B.cx('cabeca', c(0, .11, zc - .02), t(.84, .06, 1.3 * FO), pinta(boca)); B.cx('mandibula', c(0, -.10, zc - .06), t(.88, .24, 1.36 * FO), pinta(*cre, (lambda q: (np.abs(q.n[1]) < .5) & (q.V < max(1, q.h // 2)), *pele), (lambda q: np.full(len(q.U), q.n[1] > .5), boca, None))); B.cx('mandibula', c(0, -.20, zc + .16), t(.66, .16, .9 * FO), clara); B.par('mandibula', c(.47, -.03, .36), t(.20, .42, .46), liso)
    B.cx('mandibula', c(0, .05, zc - .06), t(.46, .08, 1.0 * FO), pinta(lin), ao=.4)
    n = g['DENTES']
    for i in range(n):
        z = .62 + (zf - .08 - .62) * i / (n - 1); l = .15 + .09 * (i in g['PRESA']) + .015 * (i % 2); B.par('cabeca', c(.465, .11 - l / 2, z), t(.09, l, .10), pinta(den), ao=.3, k=.15)
        if i % 2 == 1 and i < n - 1: B.par('mandibula', c(.395, .03 + l * .35, z + .05), t(.08, l * .8, .08), pinta(den), ao=.3, k=.15)
    for x, l in ((.12, .13), (.30, .20)): B.par('cabeca', c(x, .11 - l / 2, zf - .045), t(.10, l, .09), pinta(den), ao=.3, k=.15)
    if g.get('crista'):
        cr = pinta(rampa(.93, .30, .16), rampa(.98, .72, .16), (lambda q: q.V >= q.h * .7, rampa(.66, .16, .14), rampa(.90, .38, .12)))
        for i in range(3): B.cx('cabeca', c(0, 1.05 - .05 * i, .38 - .34 * i), t(.16, .24, .24), cr, (-28, 0, 0), var=40); B.cx('cabeca', c(0, 1.18 - .07 * i, .36 - .36 * i), t(.16, .52 - .07 * i, .28), cr, (-30, 0, 0), var=20)
    return B
TR = faz(TREX, 1., 32, dict(H=.15, CB=1.18, BR=1.05, FOC=1.12, tz=1., LF=.95, DENTES=8, PRESA=(1, 4, 6), pele=[(.74, .42, .22), (.36, .34, .54)], esc=[(.40, .18, .11), (.17, .14, .31)], cre=[(.92, .80, .54), (.86, .74, .68)], unha=(.27, .23, .23), iris=[(.98, .74, .12), (.96, .22, .12)], ot=(.38, .30, .34),
    olho=(['eeeeeee', 'eeiipie', '.eiipie', '..iiii.', '.......'], ['eeeeeee', 'eiipiie', 'eiipie.', '.iiii..', '.......'])))
RA = faz(RAPT, .30, 64, dict(H=-.45, CB=1.52, BR=1.35, FOC=.92, tz=.80, LF=1.15, DENTES=6, PRESA=(1, 4), crista=1, pele=[(.30, .58, .26), (.76, .33, .17)], esc=[(.12, .34, .20), (.38, .11, .12)], cre=[(.93, .86, .60), (.95, .84, .60)], unha=(.30, .26, .25), iris=[(.98, .72, .12), (.98, .84, .20)], ot=(.42, .34, .38),
    olho=(['eeeeeee', 'eiiippe', '.ilippe', '.iiippi', '..iiii.', '.......'], ['eeeeeee', 'eppiiie', 'eppiii.', 'ippiii.', '.iiii..', '.......'])))
if __name__ == '__main__': TR.grava(sys.argv[1]); RA.grava(sys.argv[1])
