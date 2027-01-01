"""Os dois dinossauros de pé, no traço de Dragon Ball: corpo em pé, cabeção, barriga em gomos, dente pra fora.
raptor = o bando pequeno (o chefe do bando tem crista maior); tiranossauro = o grandão"""
from base import *
def faz(nome, e, g):
    """e = tamanho; g = dict de proporções. Tudo desenhado pro tiranossauro de 5,5 blocos e encolhido por e"""
    H, CB, BR = g['H'], g['CB'], g['BR']   # altura extra do tronco, tamanho da cabeça, tamanho do braço
    y = lambda v: v + H * ss(1.8, 3.8, v); hp = V(0, y(4.75), .15)   # pivô da cabeça
    c = lambda x, Y, z: tuple(hp + V(x, Y, z) * CB)          # ponto da cabeça
    ce = lambda q, r, R=None: elip(c(*q), tuple(V(*r) * CB), R)
    ct = lambda P, R, **k: cam([c(*p) for p in P], [r * CB for r in R], **k)
    sh = V(.78, y(3.62), .55); el = sh + V(.24, -.55, .22) * BR; pu = el + V(-.10, -.05, .62) * BR; tz = g.get('cauda', 1.)
    OSS = {'raiz': ((0, 0, 0), None, None, 1), 'quadril': ((0, 2.15, -.1), 'raiz', (0, 2.5, -.05), .95), 'tronco': ((0, y(2.85), 0), 'quadril', (0, y(3.7), .15), .9), 'pescoco': ((0, y(4.0), .1), 'tronco', (0, y(4.45), .12), .62), 'cabeca': (tuple(hp), 'pescoco', c(0, .3, .5), .7 * CB), 'mandibula': (c(0, -.12, .22), 'cabeca', None, 1),
     'braco*': (tuple(sh), 'tronco', tuple(el), .24 * BR), 'ante*': (tuple(el), 'braco*', tuple(pu), .2 * BR), 'mao*': (tuple(pu), 'ante*', tuple(pu + V(0, -.05, .2) * BR), .2 * BR),
     'coxa*': ((.72, 2.15, -.05), 'quadril', (.95, 1.3, .35), .52), 'canela*': ((.95, 1.3, .35), 'coxa*', (.92, .5, -.05), .42), 'pe*': ((.92, .42, -.02), 'canela*', (.98, .18, .75), .4)}
    tp = [(0, 1.95, -.75), (0, 1.35, -.75 - 1. * tz), (0, .85, -.75 - 2.05 * tz), (0, .62, -.75 - 3.1 * tz), (0, .75, -.75 - 4.1 * tz)]; tr = [.80, .60, .42, .25, .06]
    for i in range(4): OSS['cauda%d' % (i + 1)] = (tp[i], 'quadril' if i == 0 else 'cauda%d' % i, tp[i + 1], (tr[i] + tr[i + 1]) / 2)
    OSS = {k: (tuple(V(*p) * e), pai, None if q is None else tuple(V(*q) * e), r * e) for k, (p, pai, q, r) in OSS.items()}
    M = Mob(nome, esqueleto({k: v for k, v in OSS.items()}), .8 * e)
    es = lambda f: (lambda a, b, d: f(a / e, b / e, d / e) * e)
    bx = lambda *b: [v * e for v in b]
    T0 = g['tris']
    # corpo inteiro numa pele só
    tronco = une([elip((0, 2.2, -.1), (1.0, .95, 1.02)), elip((0, y(2.75), .10), (1.02 * g['PA'], 1.05, 1.0 * g['PA'])), elip((0, y(3.5), .12), (.88, .85, .78)), cam([(0, y(3.7), .08), (0, y(4.3), .10), (0, y(4.8), .15)], [.72, .60, .58 * min(CB, 1.15)])], .35)
    cauda = cam(tp, tr, 40); tri = (.42, .78)
    perna = une([elip((.80, 1.85, .05), (.55, .80, .66), rx(-18)), cam([(.72, 2.0, .0), (.95, 1.3, .33), (.93, .85, .10), (.92, .42, -.05)], [.55, .42, .36, .30])], .2)
    pe_ = une([elip((.94, .26, .15), (.42, .28, .52))] + [cam([(.94 + d * .6, .24, .4), (.94 + d, .17, .95)], [.24, .19]) for d in (-.27, .02, .30)], .10)
    A, B, C = tuple(sh), tuple(el), tuple(pu); brac = une([cam([tuple(sh - V(.12, -.05, .1)), tuple(sh * .5 + el * .5), B], [.27 * BR, .22 * BR, .17 * BR]), cam([B, tuple(el * .4 + pu * .6), C], [.18 * BR, .17 * BR, .13 * BR]), elip(tuple(pu + V(0, -.02, .08) * BR), (.15 * BR, .13 * BR, .17 * BR))], .06)
    ded = [pu + V(dx, -.05, .2) * BR for dx in (-.09, .09)]; dedo = une([cam([tuple(pu + V(dx * .5, 0, .1) * BR), tuple(pu + V(dx, -.05, .24) * BR), tuple(pu + V(dx * 1.1, -.16, .33) * BR)], [.075 * BR, .068 * BR, .055 * BR]) for dx in (-.10, .10)], .02)
    lomb = une([elip((0, *p), (.13 * q, .26 * q, .26 * q), rx(a)) for p, q, a in g['LOMBO']], .02)
    esq = lambda f: esp(f)
    def dobras(X, Y, Z): return .022 * np.sin(Y * 9 + np.abs(X) * 2.5) * ss(.25, .0, np.abs(Y - .95)) * (Z < .2)
    def corpo(X, Y, Z):
        d = smin(tronco(X, Y, Z), cauda(X, Y, Z), .45); a = np.abs(X); d = smin(d, perna(a, Y, Z), .16); d = smin(d, pe_(a, Y, Z), .12); d = smin(d, brac(a, Y, Z), .10); d = smin(d, dedo(a, Y, Z), .03); d = smin(d, lomb(X, Y, Z), .08)
        return d + dobras(X, Y, Z) + .018 * ruido(X * 2.2, Y * 2.2, Z * 2.2)
    M.add('corpo', es(corpo), bx(-1.75, -.05, -5.2 * max(tz, .9), 1.75, y(5.0), 2.2), .062 * e, T0, 0)
    # barriga em gomos: placa por cima da frente do corpo
    yt = y(4.35); yb = 1.55
    def barr(X, Y, Z):
        d = tronco(X, Y, Z) - .05; larg = .62 * g['PA'] * (1 - .32 * ss(3.2, 4.6, Y - H * ss(1.8, 3.8, Y))); lado = np.abs(X) - larg; frente = .05 - Z; gm = ((Y - yb) / g['GOMO']); s = np.abs(gm % 1 - .5) * 2
        d = d + .055 * ss(.72, 1., s); return smax(smax(smax(smax(d, lado, .09), frente, .05), Y - yt, .08), yb - Y, .1)
    M.add('barriga', es(barr), bx(-1.2, 1.3, -.1, 1.2, y(4.6), 1.6), .045 * e, T0 // 4, 1, ('quadril', 'tronco', 'pescoco'))
    # cabeça
    F_ = g['FOC']; cr = une([ce((0, .42, .20), (.74, .60, .74)), ce((0, .12, .10), (.60, .50, .55))], .2); foc = move(une([caixa((0, .0, 0), (.50, .27, .74 * F_), .24), elip((0, .10, .50 * F_), (.46, .28, .34))], .1), c(0, .34, 1.05 + (F_ - 1) * .6), rx(4), CB)
    nar = esp(ce((.21, .60, 1.55 + (F_ - 1) * 1.2), (.17, .13, .20))); furo = esp(ce((.25, .63, 1.72 + (F_ - 1) * 1.2), (.055, .045, .09), ry(25)))
    sob = esp(ct([(.20, .72, .92), (.47, .93, .62), (.60, .90, .22)], [.10, .16, .11])); boch = esp(ce((.52, .10, .42), (.22, .26, .32)))
    ez = g['OLHO']; oc = V(.46, .66, .70) ; orb = esp(ce(tuple(oc + V(.06, .0, .06)), (.20 * ez, .19 * ez, .22 * ez)))
    lin = V(0, .08, 0)
    def topo(X, Y, Z):
        d = smin(cr(X, Y, Z), foc(X, Y, Z), .22 * CB); d = smin(d, nar(X, Y, Z), .10 * CB); d = smin(d, boch(X, Y, Z), .12 * CB); d = smax(d, -orb(X, Y, Z), .05 * CB); d = smin(d, sob(X, Y, Z), .06 * CB); d = smax(d, -furo(X, Y, Z), .03 * CB)
        lz = (Z - hp[2]) / CB; ly = (Y - hp[1]) / CB; corte = (.07 + .05 * np.sin(lz * 4.2 - .6) - ly) * CB; return smax(d, np.where(lz > .30, corte, corte - (.30 - lz) * 3 * CB), .05 * CB) + .012 * ruido(X * 3, Y * 3, Z * 3)
    M.add('cabeca', es(topo), bx(-1.05 * CB, hp[1] - .6 * CB, -.75 * CB, 1.05 * CB, hp[1] + 1.35 * CB, hp[2] + (2.2 + (F_ - 1) * 1.5) * CB), .042 * e * CB, T0 // 2, 2, 'cabeca')
    man = une([move(caixa((0, 0, 0), (.44, .15, .68 * F_), .14), c(0, -.10, .98 + (F_ - 1) * .6), None, CB), ce((0, -.14, 1.45 + (F_ - 1) * 1.1), (.38, .17, .26)), esp(ce((.44, .02, .36), (.15, .24, .32)))], .10 * CB)
    def mandi(X, Y, Z):
        d = man(X, Y, Z); lz = (Z - hp[2]) / CB; ly = (Y - hp[1]) / CB; return smax(d, (ly - (.045 + .05 * np.sin(lz * 4.2 - .6)) - .3 * ss(.42, .2, lz)) * CB, .04 * CB)
    M.add('mandibula', es(mandi), bx(-.8 * CB, hp[1] - .5 * CB, -.2, .8 * CB, hp[1] + .5 * CB, hp[2] + (2.0 + (F_ - 1) * 1.4) * CB), .038 * e * CB, T0 // 5, 5, 'mandibula')
    M.add('boca', es(une([ce((0, .13, .85), (.42, .10, .72 * F_))])), bx(-.6 * CB, hp[1] - .1, -.2, .6 * CB, hp[1] + .4 * CB, hp[2] + 2. * CB), .05 * e * CB, 500, 6, 'cabeca')
    M.add('lingua', es(une([ce((0, .02, .80), (.33, .09, .66 * F_)), ce((0, .07, 1.0), (.20, .08, .42 * F_))], .06)), bx(-.5 * CB, hp[1] - .25 * CB, -.1, .5 * CB, hp[1] + .3 * CB, hp[2] + 1.9 * CB), .04 * e * CB, 600, 7, 'mandibula')
    # dentes: tamanhos diferentes, tortos
    rg = np.random.default_rng(g['SEED']); up, dn = [], []; n = g['DENTES']; fim = 1.02 + .74 * F_ + (F_ - 1) * .6
    for i in range(n):
        t = i / (n - 1); a = min(t / .72, 1); zz = .52 + (fim - .16 - .52) * a; xx = .465 if a < 1 else .465 * (1 - (t - .72) / .28) + .05; zz = zz if a < 1 else fim - .16 + .10 * np.sin((t - .72) / .28 * 1.57)
        l = rg.uniform(.15, .22) * (1.45 if i in g['PRESA'] else 1) * (.75 + .25 * a); yy = .09 + .05 * np.sin(zz * 4.2 - .6)
        for s in (1, -1): up.append(chifre(c(s * xx, yy + .05, zz), c(s * (xx + .035), yy - l * .5, zz + .02), c(s * (xx + .0), yy - l, zz - .03), .064 * CB, .008, .9))
        if i % 2 == 0:
            l *= .72
            for s in (1, -1): dn.append(chifre(c(s * (xx * .86), yy - .08, zz + .06), c(s * (xx * .88), yy + l * .5 - .05, zz + .08), c(s * xx * .86, yy + l - .05, zz + .03), .052 * CB, .008, .9))
    M.add('dentec', es(une(up)), bx(-.65 * CB, hp[1] - .5 * CB, 0, .65 * CB, hp[1] + .35 * CB, hp[2] + 2.3 * CB), .027 * e * CB, 1500, 4, 'cabeca', sombra=False)
    M.add('denteb', es(une(dn)), bx(-.65 * CB, hp[1] - .35 * CB, 0, .65 * CB, hp[1] + .45 * CB, hp[2] + 2.3 * CB), .025 * e * CB, 800, 4, 'mandibula', sombra=False)
    M.add('olho', es(esp(ce(tuple(oc), (.17 * ez, .175 * ez, .17 * ez)))), bx(-.9 * CB, hp[1] + .3 * CB, .3, .9 * CB, hp[1] + 1.1 * CB, hp[2] + 1.2 * CB), .025 * e * CB, 700, 3, 'cabeca')
    M.par('garrap', es(une([garra((.94 + d, .20, 1.02), (.94 + d * 1.08, .26, 1.28), (.94 + d * 1.12, .03, 1.42), .155) for d in (-.27, .02, .30)])), bx(.4, -.03, .8, 1.6, .5, 1.6), .035 * e, 700, 8, 'pe')
    M.par('garram', es(une([garra(tuple(pu + V(dx * 1.1, -.17, .33) * BR), tuple(pu + V(dx * 1.1, -.24, .46) * BR), tuple(pu + V(dx * 1.05, -.40, .46) * BR), .055 * BR) for dx in (-.10, .10)])), bx(*(pu - V(.3, .6, .0) * BR), *(pu + V(.3, .1, .65) * BR)), .02 * e * BR, 400, 8, 'mao')
    for nm, mat, f, b in g.get('EXTRA', lambda *a: [])(ce, ct, c, CB, hp): M.add(nm, es(f), bx(*b), .032 * e * CB, 1200, mat, 'cabeca')
    return M, dict(olho=[float(v) * e for v in c(*oc)], r=.17 * ez * CB * e, topo=float(y(4.35) * e))
def crista(ce, ct, c, CB, hp):
    P = lambda k: une([ct([(0, .92, .55 - i * .30), (0, 1.02 + k * (1 - .18 * i), .42 - i * .30), (0, 1.0 + k * (1.45 - .2 * i), .16 - i * .32)], [.13, .11, .02], ch=.6, lado=(0, .3, 1)) for i in range(3)], .05)
    b = [-.4 * CB, hp[1] + .7 * CB, -1.4 * CB, .4 * CB, hp[1] + 2.0 * CB, 1.1 * CB]; return [('crista', 40 + 9, P(.12), b), ('cristal', 20 + 9, P(.36), b)]
TREX, IT = faz('tiranossauro', 1., dict(H=.15, CB=1.18, BR=1.05, PA=1.0, FOC=1.12, OLHO=.82, GOMO=.34, DENTES=11, PRESA=(2, 5, 8), SEED=4, tris=13000, LOMBO=[((3.9 + .15, -.62), .8, 10), ((3.35 + .1, -.78), .95, 5), ((2.75, -1.0), 1.0, 15), ((2.2, -1.28), .9, 40), ((1.80, -1.75), .8, 50), ((1.38, -2.25), .65, 55), ((1.03, -2.8), .5, 60)]))
RAPT, IR = faz('raptor', .30, dict(H=-.45, CB=1.52, BR=1.35, PA=1.02, FOC=.92, OLHO=1.18, GOMO=.42, DENTES=8, PRESA=(2, 6), SEED=7, cauda=.80, tris=9000, EXTRA=crista, LOMBO=[((3.15, -.72), .8, 5), ((2.6, -.98), .9, 15), ((2.1, -1.18), .8, 40), ((1.6, -1.65), .65, 50)]))
if __name__ == '__main__':
    for m in (TREX, RAPT): m.grava(*( [sys.argv[1]] + [float(v) for v in sys.argv[2:4]] + sys.argv[4:5] ))
