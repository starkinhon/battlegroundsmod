"""Peças comuns dos mobs em blocos: gente (Hum), bicho de quatro patas (Quad), bicho de asa (Asa) e coisa sem perna (Coisa).
Todo mundo usa os mesmos nomes de osso, então as animações de previa/anim2.js servem em qualquer corpo."""
import sys
from bloco import *
import bloco
def C(r, g, b, forca=1.): return rampa(r / 255, g / 255, b / 255, forca=forca)
def mat(a, b=None, *pads): return pinta(C(*a), C(*b) if b else None, *[(m, C(*x), C(*y) if y else None) for m, x, y in pads])
# padrões de pintura
dobra = lambda k=4.2, b=.35: (lambda q: (np.floor(q.V + q.U * b + q.r * 1.6) % k) < 1)
lista = lambda ax, k, w=.3, t=1.2: (lambda q: np.abs(np.sin(q.P[:, ax] * k + q.r * t)) < w)
pinta_ = lambda x=.84: (lambda q: q.g > x)
acima = lambda ax, v: (lambda q: q.P[:, ax] > v)
abaixo = lambda ax, v: (lambda q: q.P[:, ax] < v)
barra = lambda a, b: (lambda q: (q.V >= a) & (q.V < b))
pe_ = lambda n: (lambda q: q.V >= q.h - n)
placa = lambda q: (q.U == 0) | (q.V == 0) | (q.U == q.w - 1) | (q.V == q.h - 1)
pelo = lambda c, d, e=None, f=None: mat(c, e, (lambda q: (q.g + q.r > .72), d, f or d))
OH = {'raiz': ((0, 0, 0), None), 'quadril': ((0, .84, 0), 'raiz'), 'tronco': ((0, 1.0, 0), 'quadril'), 'cabeca': ((0, 1.40, .01), 'tronco'), 'mandibula': ((0, 1.50, .05), 'cabeca'), 'braco*': ((.265, 1.30, -.01), 'tronco'), 'ante*': ((.37, 1.05, -.02), 'braco*'), 'mao*': ((.41, .82, .065), 'ante*'), 'ferro': ((-.412, .735, .10), 'maoD'), 'coxa*': ((.125, .82, 0), 'quadril'), 'canela*': ((.155, .47, .035), 'coxa*'), 'pe*': ((.16, .11, -.015), 'canela*')}
osso = lambda d: esqueleto({k: (p, pai, None, 1) for k, (p, pai) in d.items()})
def rosto(iris, sobr=(40, 28, 24), boca=None, branco=(244, 240, 228), brilho=None, dentes=False, brava=True, n=22):
    """rosto de 22 x 22 pontos: sobrancelha, olho de 5 x 3 e boca"""
    g = [['.'] * 22 for _ in range(22)]
    def p(x, y, c): g[y][x] = c; g[y][21 - x] = c
    for x in range(2, 8): y = 6 + ((x - 2) // 2 if brava else 1); p(x, y, 's'); p(x, y + 1, 's')
    for y in range(9, 12):
        for x in range(3, 8):
            if y - 9 >= (x - 3) // 3 or not brava: p(x, y, 'i' if x in (5, 6) else 'b')
    for x in range(3, 8): p(x, 8 if not brava else 9 if x > 4 else 8, 'k')
    p(6, 10, 'p'); p(6, 11, 'p'); p(5, 9 if not brava else 10, 'i')
    if boca:
        for x in range(7, 15): g[16][x] = 'm'
        if dentes:
            for x in range(6, 16): g[15][x] = g[17][x] = 'm'; g[16][x] = 'd' if x % 2 else 'e'
    f = lambda c: tuple(v / 255 for v in c); I = lambda c: [f(c[0]), f(c[1])] if isinstance(c[0], tuple) else f(c)
    return [''.join(l) for l in g], {'s': I(sobr), 'k': (.07, .05, .06), 'b': I(branco), 'i': I(iris), 'p': f(brilho) if brilho else (.04, .03, .05), 'm': f(boca or (80, 30, 30)), 'd': (.95, .92, .82), 'e': (.80, .76, .66)}
class Hum(Bloco):
    def __init__(s, nome, dens=64, extra=None): super().__init__(nome, osso({**OH, **(extra or {})}), dens); s.J = {k: V(*p) for k, (p, *_) in s.ossos.items()}
    def peito(s, m, cint=None, l=1., d=1., im=None, peitoral=True):
        s.cx('tronco', (0, 1.225, 0), (.42 * l, .34, .24 * d), m, im=im); s.cx('tronco', (0, 1.02, 0), (.37 * l, .18, .22 * d), cint or m)
        if peitoral: s.par('tronco', (.09 * l, 1.27, .125 * d), (.15 * l, .11, .03), m, borda=1.3)
    def calca(s, m, m2=None, l=1., barra_=None):
        s.cx('quadril', (0, .84, 0), (.40 * l, .16, .25), m); s.tubo('coxa*', (.115, .84, .0), (.155, .47, .035), .18 * l, .20 * l, m, 0, .02, par=True); s.tubo('canela*', (.155, .49, .035), (.16, .20, -.005), .165 * l, .185 * l, m2 or m, 0, 0, par=True)
        if barra_: s.tubo('canela*', (.16, .215, -.003), (.16, .17, -.008), .18 * l, .20 * l, barra_, par=True, borda=1.5)
    def bota(s, m, sola=None, l=1., cano=.24):
        s.tubo('canela*', (.16, cano, .0), (.162, .11, -.012), .165 * l, .175 * l, m, par=True); s.par('pe*', (.166, .065, .03), (.17 * l, .10, .24), m); s.par('pe*', (.166, .050, .165), (.16 * l, .075, .09), m); s.par('pe*', (.166, .014, .05), (.18 * l, .028, .33), sola or m)
    def braco(s, sup, ante, mao, l=1., dedos=True):
        s.tubo('braco*', (.268, 1.335, -.01), (.37, 1.05, -.02), .155 * l, .165 * l, sup, .0, .03, par=True, borda=1.3); s.tubo('ante*', s.J['anteE'], s.J['maoE'], .145 * l, .15 * l, ante, .04, -.03, par=True); s.par('mao*', (.412, .79, .072), (.105 * l, .09 * l, .11 * l), mao)
        if dedos:
            for dz in (-.04, .0, .04): s.par('mao*', (.425, .725, .075 + dz * l), (.075 * l, .06, .032 * l), mao); s.par('mao*', (.410, .675, .080 + dz * l), (.05 * l, .06, .028 * l), mao, (0, 0, -22))
            s.par('mao*', (.375, .755, .13), (.032, .075, .04), mao, (-14, 0, 0))
    def cab(s, pele, face, nariz=True, orelha=True, t=(.345, .345, .335)):
        s.cx('cabeca', (0, 1.44, .0), (.16, .12, .16), pele); s.cx('cabeca', (0, 1.625, .015), t, pele, im={'f': face} if face else None, ao=.6)
        if nariz: s.cx('cabeca', (0, 1.590, .195), (.05, .07, .04), pele)
        if orelha: s.par('cabeca', (.182, 1.60, .0), (.03, .075, .06), pele)
    def cabelo(s, m, tras=.14, franja=True, topo=.07, **k):
        s.cx('cabeca', (0, 1.80, -.01), (.385, topo + .02, .385), m, borda=1.5, **k); s.par('cabeca', (.182, 1.68, -.05), (.03, .22, .26), m, **k); s.cx('cabeca', (0, 1.62 + .17 - (.17 + tras) / 2, -.170), (.375, .17 + tras, .05), m, **k)
        if franja: [s.cx('cabeca', (x, 1.755, .190), (.085, .10 + h, .035), m, (0, 0, r), borda=1.5, **k) for x, h, r in ((-.13, .03, 8), (-.045, .0, -6), (.05, .025, 10), (.135, .01, -8))]
    def faixa(s, m, y=.90, h=.09, l=1., fivela=None, **k):
        s.cx('quadril', (0, y, 0), (.43 * l, h, .27), m, borda=1.5, **k)
        if fivela: s.cx('quadril', (0, y, .15), (.11, h * .9, .03), fivela, borda=1.5, **k)
    def saia(s, m, y0=.88, h=.34, l=1., n=(-.13, 0, .13), **k):
        for x in n: s.cx('quadril', (x * l, y0 - h / 2, .145), (.14 * l, h, .03), m, (-4, 0, x * 30), borda=1.3, **k); s.cx('quadril', (x * l, y0 - h / 2, -.145), (.14 * l, h, .03), m, (4, 0, x * 30), borda=1.3, **k)
        s.par('quadril', (.215 * l, y0 - h / 2, 0), (.03, h, .24), m, (0, 0, 7), borda=1.3, **k)
    def bandana(s, pano, metal=None, y=1.735, **k):
        s.cx('cabeca', (0, y, .0), (.375, .07, .375), pano, borda=1.4, **k)
        if metal: s.cx('cabeca', (0, y, .195), (.19, .075, .02), metal, borda=1.6, **k)
        s.cx('cabeca', (.04, y - .10, -.205), (.05, .24, .02), pano, (8, 0, 8), **k); s.cx('cabeca', (-.03, y - .08, -.205), (.05, .20, .02), pano, (8, 0, -10), **k)
    def lamina(s, comp, larg, aco, cabo, guarda=None, esp=.03, **k):   # na mão direita, apontando pra frente
        x, y, z = -.412, .735, .10; s.cx('ferro', (x, y, z), (.045, .05, .26), cabo, **k); s.cx('ferro', (x, y, z + .15), (.06, larg * 1.5, .03), guarda or cabo, borda=1.6, **k); s.cx('ferro', (x, y, z + .16 + comp / 2), (esp, larg, comp), aco, borda=1.4, **k); s.cx('ferro', (x, y - larg * .2, z + .16 + comp + .035), (esp * .9, larg * .55, .07), aco, **k)
class Quad(Bloco):
    """a = altura do quadril, c = metade do comprimento, l = largura, t = grossura do corpo"""
    def __init__(s, nome, a=1., c=.62, l=.5, t=.5, pata=.2, rabo=.35, dens=48, cab=(.46, .42, .42), pesc=.12):
        s.a, s.c_, s.l, s.t, s.pata, s.rabo, s.tc = a, c, l, t, pata, rabo, cab; x = l * .36; h = .12 * a; s.cy = a * 1.02 + t * .18 + pesc; s.cz = c + .24
        O = {'raiz': ((0, 0, 0), None), 'quadril': ((0, a, -c * .8), 'raiz'), 'tronco': ((0, a * 1.02, -c * .2), 'quadril'), 'pescoco': ((0, a * 1.03, c * .75), 'tronco'), 'cabeca': ((0, s.cy, s.cz), 'pescoco'), 'mandibula': ((0, s.cy - cab[1] * .28, s.cz + .1), 'cabeca'), 'coxa*': ((x, a * .95, -c * .8), 'quadril'), 'canela*': ((x * 1.1, a * .52, -c * .8 + a * .20), 'coxa*'), 'pe*': ((x * 1.1, h, -c * .8 - a * .08), 'canela*'), 'fcoxa*': ((x, a * .92, c * .55), 'tronco'), 'fcanela*': ((x * 1.1, a * .52, c * .55 - a * .12), 'fcoxa*'), 'fpe*': ((x * 1.1, h, c * .55 + a * .04), 'fcanela*')}
        for i in range(4): O['cauda%d' % (i + 1)] = ((0, a * 1.06 + .0 * i, -c - .05 - rabo * i), 'cauda%d' % i if i else 'quadril')
        super().__init__(nome, osso(O), dens); s.J = {k: V(*p) for k, (p, *_) in s.ossos.items()}
    def corpo(s, m, bar=None, juba=None):
        a, c, l, t = s.a, s.c_, s.l, s.t; s.cx('quadril', (0, a * 1.02, -c * .78), (l * .94, t * .92, c * .62), m); s.cx('tronco', (0, a * 1.0, -c * .1), (l * .9, t * .9, c * .95), m); s.cx('tronco', (0, a * 1.03, c * .52), (l, t * 1.06, c * .62), m)
        if bar: s.cx('tronco', (0, a * 1.0 - t * .46, c * .05), (l * .7, t * .12, c * 1.3), bar)
        s.tubo('pescoco', (0, s.cy, s.cz + .02), (0, a * 1.03, c * .7), l * .66, t * .72, juba or m, 0, .04)
    def pernas(s, m, pata=None, garra=None, w=1.):
        J, p = s.J, s.pata * w
        for f, k in (('', 1.15), ('f', 1.)):
            a, b, c = J[f + 'coxaE'], J[f + 'canelaE'], J[f + 'peE']; s.tubo(f + 'coxa*', a + V(0, .05 * s.a, 0), b, p * 1.35 * k, p * 1.8 * k, m, .02, .03, par=True); s.tubo(f + 'canela*', b, c, p, p * 1.05, m, .03, .02, par=True); s.par(f + 'pe*', (c[0], c[1] * .5 + .005, c[2] + p * .25), (p * 1.2, c[1] + .01, p * 1.6), pata or m, borda=1.3)
            if garra: [s.par(f + 'pe*', (c[0] + d * p, .035, c[2] + p * 1.08), (p * .24, .05, p * .22), garra) for d in (-.36, 0, .36)]
    def cauda(s, m, w=.1, f=1., ponta=None):
        for i in range(4):
            o = s.J['cauda%d' % (i + 1)]; k = w * f ** i; s.cx('cauda%d' % (i + 1), o + V(0, 0, -s.rabo / 2), (k, k, s.rabo + .03), ponta if ponta and i == 3 else m)
    def cab(s, m, face, foc=None, fd=.2, fw=.55, nariz=None, orelha=None, dente=None, im_f=None):
        w, h, d = s.tc; y, z = s.cy, s.cz + d * .3; s.cx('cabeca', (0, y, z), (w, h, d), m, im={'f': face} if face else None, ao=.6); zf = z + d / 2 + fd / 2; s.zf = zf; s.cx('cabeca', (0, y - h * .18, zf - .01), (w * fw, h * .36, fd), foc or m, borda=1.3)
        if nariz: s.cx('cabeca', (0, y - h * .03, zf + fd / 2), (w * fw * .45, h * .12, .05), nariz)
        s.cx('mandibula', (0, y - h * .42, zf - fd * .15), (w * fw * .88, h * .16, fd * 1.1), foc or m)
        if orelha: s.par('cabeca', (w * .36, y + h * .58, z - d * .15), (w * .26, h * .34, .07), orelha, (0, 0, -14), borda=1.4)
        if dente: s.par('cabeca', (w * fw * .36, y - h * .36 - dente * .3, zf + fd * .36), (.05, dente, .05), mat((240, 234, 214)))
# cara de bicho: 12 x 10
def cara(iris, risco=None, linhas=None):
    L = linhas or ['............', '............', '.kk......kk.', '..kkk..kkk..', '.kiik..kiik.', '..ipk..kpi..', '............', '............', '............', '............']
    return L, {'k': tuple(v / 255 for v in (risco or (30, 22, 20))), 'i': tuple(v / 255 for v in iris), 'p': (.03, .03, .04), 'b': (.95, .93, .86), 'r': (.75, .12, .10)}
class Asa(Bloco):
    """voador: asa = braco (perto) e ante (ponta); pés presos no quadril, sem IK. y = altura do corpo no chão"""
    def __init__(s, nome, y=.5, c=.3, env=.7, dens=48, pesc=.18, rabo=.16):
        s.y, s.c_, s.env = y, c, env; O = {'raiz': ((0, 0, 0), None), 'quadril': ((0, y, 0), 'raiz'), 'tronco': ((0, y, .02), 'quadril'), 'pescoco': ((0, y + .05, c), 'tronco'), 'cabeca': ((0, y + .05 + pesc * .5, c + pesc), 'pescoco'), 'mandibula': ((0, y + pesc * .5, c + pesc + .05), 'cabeca'), 'braco*': ((.10, y + .08, .05), 'tronco'), 'ante*': ((.10 + env, y + .08, .05), 'braco*'), 'perna*': ((.09, y - .08, -c * .5), 'quadril')}
        for i in range(2): O['cauda%d' % (i + 1)] = ((0, y, -c - rabo * i), 'cauda%d' % i if i else 'quadril')
        for i in (3, 4): O['cauda%d' % i] = ((0, y, -c - rabo * (i - 1)), 'cauda%d' % (i - 1))
        super().__init__(nome, osso(O), dens); s.J = {k: V(*p) for k, (p, *_) in s.ossos.items()}
class Coisa(Bloco):
    """corpo que pula, rola ou flutua: só quadril, tronco, cabeça e braços se quiser"""
    def __init__(s, nome, y=.5, t=.3, h=.9, dens=48, extra=None):
        O = {'raiz': ((0, 0, 0), None), 'quadril': ((0, y, 0), 'raiz'), 'tronco': ((0, y + t, 0), 'quadril'), 'cabeca': ((0, y + h, 0), 'tronco'), 'mandibula': ((0, y + h, .1), 'cabeca')}; O.update(extra or {}); super().__init__(nome, osso(O), dens); s.J = {k: V(*p) for k, (p, *_) in s.ossos.items()}
def patas(n, x, y, z0, dz, sai=.45, alto=.25):
    """patas de inseto: osso pata<i>* (balança sozinho) no quadril"""
    return {'pata%d*' % i: ((x, y, z0 + dz * i), 'quadril') for i in range(n)}
