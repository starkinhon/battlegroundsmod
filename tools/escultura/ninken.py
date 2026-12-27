"""Os oito ninken do Kakashi, cada um da raça e com as coisas dele (naruto.fandom.com/wiki/Ūhei e as fichas de cada cão): Pakkun (pug pequeno, protetor
no alto da cabeça), Bull (buldogue preto enorme, coleira de pregos, protetor na pata), Urushi (branco e castanho, tufos espetados, olho apertado), Shiba
(cinza, moicano preto), Bisuke (orelhão castanho, olho de anel, SHINOBI na testa), Akino (óculos escuros, risca branca), Ūhei (galgo ruivo enfaixado) e
Guruko (orelhas compridas, bigodes). Em blocos, frente +Z, patas em y 0; o cão i mora em x = 3 * i."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from esc import *
O = Obra(.22); OSSOS = {}
PELO, COLETE, METAL, FAIXA, PRETO, OLHO, ATADURA, BOCA, DENTE, BRANCO, LENTE, PELO3 = range(12)
# L = comprimento, H = altura do lombo, R = raio do peito, cin = cintura, hr = cabeça, fl/fr = focinho (comprimento, raio), pe = pescoço (pra frente, pra cima), pg = grossura das patas
FICHA = [dict(n='Pakkun', L=.46, H=.265, R=.094, cin=.90, hr=.128, fl=.050, fr=.075, pe=(.05, .115), pg=.036, ore='dob', rabo='caracol', pelo=.003),
 dict(n='Bull', L=1.12, H=.80, R=.262, cin=.74, hr=.245, fl=.15, fr=.150, pe=(.16, .13), pg=.098, ore='rosa', rabo='curto', pelo=.004),
 dict(n='Urushi', L=.86, H=.50, R=.122, cin=.82, hr=.138, fl=.145, fr=.066, pe=(.09, .20), pg=.045, ore='tufo', rabo='pluma', pelo=.012),
 dict(n='Shiba', L=.80, H=.47, R=.118, cin=.84, hr=.140, fl=.125, fr=.062, pe=(.08, .20), pg=.044, ore='pe', rabo='enrolado', pelo=.010),
 dict(n='Bisuke', L=.80, H=.45, R=.104, cin=.80, hr=.132, fl=.130, fr=.066, pe=(.09, .19), pg=.040, ore='caida', rabo='fino', pelo=.005),
 dict(n='Akino', L=.92, H=.53, R=.122, cin=.78, hr=.140, fl=.165, fr=.064, pe=(.10, .22), pg=.046, ore='pe', rabo='pluma', pelo=.009),
 dict(n='Uhei', L=1.00, H=.62, R=.128, cin=.52, hr=.112, fl=.215, fr=.050, pe=(.14, .28), pg=.036, ore='tras', rabo='chicote', pelo=.003),
 dict(n='Guruko', L=.90, H=.50, R=.122, cin=.84, hr=.145, fl=.140, fr=.074, pe=(.09, .20), pg=.046, ore='caida', rabo='pluma', pelo=.007)]
def tracos(L, e):   # riscos no plano: lista de linhas; distância até o risco mais perto menos e
    S = [(V(*a), V(*b)) for l in L for a, b in zip(l[:-1], l[1:])]
    def f(u, v):
        d = np.full(np.shape(u), 9., F)
        for a, b in S: q = b - a; t = cl(((u - a[0]) * q[0] + (v - a[1]) * q[1]) / (q.dot(q) + 1e-9)); d = np.minimum(d, (u - a[0] - q[0] * t) ** 2 + (v - a[1] - q[1] * t) ** 2)
        return np.sqrt(d) - e
    return f
arc = lambda cx, cy, rx_, ry_, a, b, n=9: [(cx + rx_ * np.cos(np.radians(t)), cy + ry_ * np.sin(np.radians(t))) for t in np.linspace(a, b, n)]
# o rosto do "he-no-he-no-mo-he-ji", letra por letra
HENO = [[(-.72, .52), (-.46, .72), (-.12, .44)], [(.12, .44), (.40, .72), (.70, .50)], arc(-.40, .20, .17, .17, 80, -230) + [(-.36, .36)], arc(.40, .20, .17, .17, 80, -230) + [(.44, .36)],
        [(0, .34), (-.02, -.12)] + arc(.10, -.12, .12, .12, 180, 350), [(-.14, .16), (.14, .16)], [(-.14, .04), (.14, .04)], [(-.32, -.44), (-.04, -.30), (.34, -.48)],
        [(.92, .78), (.98, .1), (.86, -.5)] + arc(.30, -.52, .56, .46, 0, -120), [(1.08, .84), (1.14, .70)], [(1.18, .90), (1.24, .76)]]
FOLHA = [arc(.02, 0, .13, .13, 0, 300) + arc(.0, 0, .30, .28, -60, 150, 14) + [(-.52, -.10), (-.30, -.30)], [(-.24, -.24), (-.02, -.30)], [(.26, .14), (.50, .30)]]
SHI = [[(-.50, .80), (.42, .80), (.36, .26), (.16, .34)], [(-.04, .80), (-.16, .44), (-.52, .22)], [(-.62, .58), (-.36, .44)], [(-.56, -.10), (-.70, -.52)], [(-.30, -.02), (-.24, -.55), (.02, -.68), (.40, -.58), (.44, -.34)], [(-.02, .02), (.08, -.20)], [(.42, .02), (.62, -.24)]]
def cao(I, C):
    global OSSOS
    X0 = 3. * I; L, H, R, hr = C['L'], C['H'], C['R'], C['hr']; rg = np.random.default_rng(100 + I); g = C['pg']; nm = lambda s: f'{s}{I}'; k = hr / .14; c = .0115 * max(k, .8) * (1.25 if I == 1 else 1.)
    ch, tr = L * .30, -L * .36; yc = H - R * .95; hc = V(0, H + C['pe'][1], L * .46 + C['pe'][0] + hr * .35); nk = V(0, H - R * .45, L * .36); bz = .62 * R + g * .45
    OSSOS |= {nm('r'): ((X0, 0, 0), None), nm('c'): ((X0, H - R * .7, 0), nm('r')), nm('h'): ((X0, H + C['pe'][1] * .35, L * .42), nm('c')), nm('q'): ((X0, hc[1] - hr * .42, hc[2] + hr * .35), nm('h')), nm('t'): ((X0, H - R * .35, -L * .5), nm('c'))}
    PT = {}
    for s, S in ((1, 'E'), (-1, 'D')):
        PT['f' + S] = [(s * bz, H - R * .75, L * .34), (s * bz * 1.03, H * .53, L * .30), (s * bz * .96, H * .20, L * .33), (s * bz * .98, .035, L * .345)]; PT['b' + S] = [(s * bz * .92, H - R * .75, -L * .36), (s * bz * 1.05, H * .50, -L * .28), (s * bz * .94, H * .27, -L * .47), (s * bz * .98, .035, -L * .435)]
    for a, P in PT.items(): OSSOS[nm(a)] = ((X0 + P[0][0], P[0][1], P[0][2]), nm('c')); j = P[1 if a[0] == 'f' else 2]; OSSOS[nm(a + '2')] = ((X0 + j[0], j[1], j[2]), nm(a))
    mv = lambda f: (lambda x, y, z: f(x - X0, y, z)); caixa_ = lambda a, b: [X0 + a[0], a[1], a[2], X0 + b[0], b[1], b[2]]
    def add(n, f, a, b, tris, mat, osso, o2=None, peso=None, linha=None, cel=1., som=True): O.add(nm(n), mv(f), caixa_(a, b), c * cel, tris, mat, nm(osso), None if o2 is None else nm(o2), None if peso is None else mv(peso), None if linha is None else mv(linha), sombra=som)
    pel = C['pelo']; fio = lambda x, y, z: pel * (ruido(x * 26 / k, y * 13 / k, z * 8 / k) + .6 * ruido(x * 55 / k + 7, y * 30 / k, z * 17 / k))
    # ---- corpo
    tuck = C['cin']; T = [elip((0, yc + R * .02, ch), (R * .96, R * 1.08, L * .27)), membro((0, yc, ch), (0, H - R * tuck * .86, tr), lambda t: R * (.95 - (.95 - tuck) * np.sin(cl(t * 1.25) * 1.57)), sz=1.), elip((0, H - R * .86, tr), (R * .84, R * .92, L * .17)), membro(nk, hc - V(0, hr * .1, hr * .35), (R * .82, hr * .80), sz=1.)]
    T += [elip((s * R * .62, H - R * .92, L * .30), (R * .44, R * .80, L * .14)) for s in (1, -1)] + [elip((s * bz * .84, H - R * 1.12, -L * .33), (R * .46, R * .86, L * .15), rx(-14)) for s in (1, -1)]
    tor = une(T, R * .55); lh = lambda y: ss(nk[1] + (hc[1] - nk[1]) * .25, nk[1] + (hc[1] - nk[1]) * .8, y)
    # máscara da segunda cor (li): 1 = cor de cima, 0 = segunda
    barriga = lambda x, y, z: ss(-.02, .10, (y - (H - R * (1.30 if I not in (3, 6) else 1.02))) / R * .5 + .06 * ruido(x * 20, y * 20, z * 12))
    MASC = {0: lambda x, y, z: 1. + 0 * x, 1: lambda x, y, z: 1 - .9 * ss(.0, .06, z - L * .42) * ss(.12, .05, np.abs(x)) * ss(H - R * .4, H - R * .8, y), 2: lambda x, y, z: np.maximum(ss(-.05, .12, ruido(x * 5, y * 5, z * 4 + 3)), ss(H - R * .2, H, y)) * barriga(x, y, z), 4: lambda x, y, z: 1. + 0 * x}
    mc = MASC.get(I, barriga)
    tufo = []
    if I in (2, 3, 5, 7):   # peito e bochecha felpudos
        for i in range(16): a = rg.uniform(-1, 1); y = nk[1] - R * rg.uniform(.1, 1.1); z0 = L * .42 + R * .35 * np.cos(a); tufo.append(chifre((a * R * .62, y + .05, z0 - .05), (a * R * .78, y + .01, z0 + .012), (a * R * .80, y - .07, z0 + .006), .036, .003, .8))
    corpo = lambda x, y, z: smin(tor(x, y, z), une(tufo, .0)(x, y, z), .02) + fio(x, y, z) if tufo else tor(x, y, z) + fio(x, y, z)
    add('corpo', corpo, (-R * 1.5, H - R * 2.6, -L * .62), (R * 1.5, hc[1] + hr, hc[2] + hr * .3), 3600, PELO, 'c', 'h', lambda x, y, z: lh(y) * ss(L * .3, L * .45, z), mc, 1.35)
    # ---- patas
    for a, P in PT.items():
        fr_ = a[0] == 'f'; P = [V(*p) for p in P]; raio = [g * 1.75, g * 1.08, g * .82, g * .80] if fr_ else [g * 2.3, g * 1.55, g * .80, g * .78]; pw = P[3]
        Q = [membro(P[i], P[i + 1], (raio[i], raio[i + 1]), sz=1.1 if i else .9) for i in range(3)] + [elip(pw + V(0, .004, g * .55), (g * 1.10, g * .86, g * 1.45))] + [elip(pw + V(d * g * .52, -.002 - .006 * abs(d), g * (1.55 - .22 * abs(d))), (g * .40, g * .56, g * .66)) for d in (-1.35, -.45, .45, 1.35)] + [elip(P[1] - V(0, 0, g * .5) if fr_ else P[2] - V(0, -g * .1, g * .5), (g * .7, g * .8, g * .7))]
        pata = une(Q, g * .55); fch = lambda x, y, z, f=pata: np.maximum(f(x, y, z) + fio(x, y, z) * .6, -y); j = P[1 if fr_ else 2][1]
        lm = {4: lambda x, y, z: ss(H * .30, H * .62, y), 3: barriga, 6: lambda x, y, z: ss(H * .12, H * .34, y), 7: lambda x, y, z: ss(H * .10, H * .3, y), 5: lambda x, y, z: ss(H * .12, H * .3, y), 2: lambda x, y, z: ss(H * .20, H * .55, y)}.get(I)
        lo, hi = np.min(P, 0) - g * 2.6, np.max(P, 0) + g * 2.6; w = lambda x, y, z, j=j: ss(j + g * .9, j - g * .9, y)
        add('pata' + a, fch, (lo[0], -.01, lo[2]), (hi[0], hi[1], hi[2]), 1500, PELO, a, a + '2', w, lm, 1.1)
        un = une([chifre(pw + V(d * g * .52, g * .12, g * 2.0 - g * .22 * abs(d)), pw + V(d * g * .54, g * .08, g * 2.35 - g * .22 * abs(d)), pw + V(d * g * .55, -g * .55, g * 2.50 - g * .22 * abs(d)), g * .17, .002) for d in (-1.35, -.45, .45, 1.35)]); add('unha' + a, un, (pw[0] - g * 1.6, -.01, pw[2] + g * .9), (pw[0] + g * 1.6, g * 1.2, pw[2] + g * 3), 250, PRETO, a + '2', cel=.6)
        faixa = {0: ['fD'], 3: ['fE', 'fD'], 6: ['fE']}.get(I, [])
        if a in faixa:
            env = lambda x, y, z, f=pata, P=P: smax(np.abs(f(x, y, z) - .006 * k - .004 * k * np.sin((y + .35 * (x - P[2][0])) * 220 / k)) - .006 * k, np.abs(y - H * .27) - H * .16, .004); add('atad' + a, env, (lo[0], .0, lo[2]), (hi[0], H * .6, hi[2]), 1000, ATADURA, a + '2', cel=.75)
        if I == 1 and a == 'fE':
            pb = lambda x, y, z, f=pata: smax(np.abs(f(x, y, z) - .012) - .012, np.abs(y - H * .36) - .055, .006); add('fita', pb, (lo[0], .1, lo[2]), (hi[0], H * .6, hi[2]), 700, FAIXA, a + '2'); pz = P[1][2] * .5 + P[2][2] * .5 + g * 1.28; pc_ = V(P[2][0], H * .36, pz)
            folha = tracos(FOLHA, .055); add('placa', move(lambda x, y, z: smax(caixa((0, 0, 0), (.105, .045, .012), .01)(x, y, z), -np.maximum(folha(x / .055, y / .055) * .055, .004 - z), .003), pc_), pc_ - V(.13, .07, .04), pc_ + V(.13, .07, .04), 1100, METAL, a + '2', cel=.45)
    # ---- colete e o rosto henohenomoheji nas costas
    z0, z1 = -L * .16, L * .30; buraco = lambda x, y, z: np.sqrt((z - L * .335) ** 2 + ((y - (H - R * 1.45)) * .8) ** 2) - g * 2.1
    ves = lambda x, y, z: smax(np.abs(tor(x, y, z) - .016 * k) - .008 * k, np.maximum(np.maximum(z0 - z, z - z1 - .30 * R * ss(H - R * 1.2, H, y)), .0 - buraco(x, y, z)), .006); BB = ((-R * 1.6, H - R * 2.6, z0 - .05), (R * 1.6, H + R * .5, z1 + R * .5))
    add('colete', ves, *BB, 2600, COLETE, 'c', cel=1.1)
    bar = lambda x, y, z: smax(np.abs(tor(x, y, z) - .018 * k) - .013 * k, np.minimum(np.abs(z - z0 - .010 * k) - .011 * k, np.maximum(np.abs(buraco(x, y, z) - .010 * k) - .010 * k, np.maximum(z0 - z, z - z1 - .2 * R))), .005); add('barra', bar, *BB, 1800, FAIXA, 'c', cel=.95)
    he = tracos(HENO, .075); q = R * .62; zc = (z0 + z1) * .5 + .02; selo = lambda x, y, z: smax(np.abs(tor(x, y, z) - .026 * k) - .005 * k, np.maximum(he(-x / q, (z - zc) / q) * q, H - R * .75 - y), .003); add('selo', selo, (-R * 1.2, H - R * .9, z0 - .03), (R * 1.2, H + R * .4, z1 + .08), 2200, BRANCO, 'c', cel=.62)
    # ---- cabeça
    fl, fr_ = C['fl'], C['fr']; lar = {0: 1.12, 1: 1.16}.get(I, .96); sn = hc + V(0, -hr * .26, hr * .62); sp = sn + V(0, -hr * (.10 if I != 6 else .16), fl + hr * .22)
    G = [elip(hc, (hr * lar, hr * .92, hr * 1.02)), membro(sn - V(0, 0, hr * .3), sp, (fr_ * (1.18 if I != 1 else 1.02), fr_ * .84), sx=1.05, sz=.88)] + [elip(hc + V(s * hr * .52, -hr * .22, hr * .36), (hr * .42, hr * .44, hr * .46)) for s in (1, -1)] + [elip(hc + V(s * hr * .42, hr * .30, hr * .66), (hr * .26, hr * .14, hr * .20), rz(-s * 14)) for s in (1, -1)]
    if I in (0, 1): G += [elip(sp + V(s * fr_ * .52, -fr_ * (.45 if I == 0 else .62), -fr_ * .22), (fr_ * .62, fr_ * (.74 if I == 0 else 1.0), fr_ * .66)) for s in (1, -1)]   # beiço caído
    if I in (2, 3, 5, 7): G += [chifre(hc + V(s * hr * .70, -hr * (.05 + .2 * j), hr * .1), hc + V(s * hr * (1.12 - .06 * j), -hr * (.25 + .26 * j), 0), hc + V(s * hr * (1.15 - .15 * j), -hr * (.55 + .24 * j), -hr * .16), hr * .23, .003, .8) for s in (1, -1) for j in range(3)]
    if I == 2: G += [chifre(hc + V(u * hr * .55, hr * .62, hr * (.30 - .3 * abs(u))), hc + V(u * hr * 1.0, hr * 1.35, hr * .05), hc + V(u * hr * (1.5 + .2 * ((i * 3) % 2)), hr * (1.75 + .35 * ((i * 5) % 3) - .5 * abs(u)), -hr * .35), hr * .26, .003, .85) for i, u in enumerate((-1., -.62, -.22, .22, .62, 1.))]
    cran = une(G, hr * .26); ol = [hc + V(s * hr * (.40 if I != 1 else .44), hr * (.10 if I != 0 else .06), hr * (.86 if I not in (0, 1) else .90)) for s in (1, -1)]; ro = hr * {0: .23, 1: .135, 2: .125, 4: .215}.get(I, .165)
    rug = lambda x, y, z: 0 * x
    if I in (0, 1): rug = lambda x, y, z: hr * .035 * np.sin((y - hc[1]) / hr * 26 + 5 * np.abs(x) / hr) * ss(.75, .2, np.abs(x) / hr) * ss(.15, .45, (y - hc[1]) / hr) * ss(0, .4, (z - hc[2]) / hr) + hr * .05 * np.exp(-((np.sqrt((x / fr_ / 1.25) ** 2 + ((y - sp[1] - fr_ * .35) / fr_ / 1.0) ** 2) - 1) / .13) ** 2) * ss(hc[2] + hr * .4, hc[2] + hr * .8, z)
    racha = lambda x, y, z: np.maximum(np.abs(x) - .0035 * k, np.maximum(np.maximum(y - sp[1] - fr_ * .15, sp[1] - fr_ * 1.1 - y), sp[2] - fr_ * .3 - z))   # risco debaixo do nariz
    boca = lambda x, y, z: np.maximum(np.maximum(sn[2] + fl * .0 - z, np.abs(x) - fr_ * .9), y - (sp[1] - fr_ * (.50 if I not in (0, 1) else .62)) - .25 * fr_ * np.abs(x / fr_) ** 2 * 0 - .10 * (sp[2] - z))
    f_cab = lambda x, y, z: smax(smax(smax(cran(x, y, z) + fio(x, y, z) * .6 - rug(x, y, z), -une([elip(p, (ro * 1.12, ro * (1.0 if I != 2 else .60), ro * 1.2), rz(s * (14 if I in (2, 5, 3) else 4))) for p, s in zip(ol, (1, -1))])(x, y, z), .006 * k), -racha(x, y, z), .004), -boca(x, y, z), .008 * k)
    MH = {0: lambda x, y, z: ss(.55, .85, np.sqrt(((x) / hr) ** 2 + ((y - hc[1] + hr * .32) / hr) ** 2) + .8 * ss(hc[2] + hr * .75, hc[2] + hr * .5, z)), 1: lambda x, y, z: 1. + 0 * x, 2: lambda x, y, z: ss(-.25, .1, (y - hc[1]) / hr + .5 * ruido(x * 12, y * 12, z * 12)), 3: lambda x, y, z: ss(-.30, -.05, (y - hc[1]) / hr - .25 * ss(.6, 1.2, (z - hc[2]) / hr)), 4: lambda x, y, z: np.minimum(ss(1.28, 1.5, np.min([np.sqrt((x - p[0]) ** 2 + (y - p[1]) ** 2) for p in ol], 0) / ro), 1.), 5: lambda x, y, z: ss(.10, .16, np.abs(x) / hr) * ss(-.45, -.25, (y - hc[1]) / hr), 6: lambda x, y, z: np.minimum(ss(.95, .55, (z - hc[2]) / hr), ss(-.4, -.1, (y - hc[1]) / hr)), 7: lambda x, y, z: ss(1.05, .75, (z - hc[2]) / hr)}
    hi = hr * (2.5 if I == 2 else 1.4); add('cab', f_cab, (-hr * 1.7, hc[1] - hr * 1.5, hc[2] - hr * 1.3), (hr * 1.7, hc[1] + hi, sp[2] + fr_ * 1.4), 5200, PELO, 'h', linha=MH[I], cel=.78)
    add('nariz', junta(elip(sp + V(0, fr_ * .28, fr_ * .62), (fr_ * .46, fr_ * .34, fr_ * .30)), elip(sp + V(0, fr_ * .05, fr_ * .66), (fr_ * .18, fr_ * .30, fr_ * .20)), .01), sp - V(fr_, fr_, fr_ * .3), sp + V(fr_, fr_, fr_ * 1.3), 500, PRETO, 'h', cel=.55)
    add('olhos', une([elip(p - V(0, 0, ro * .38), (ro, ro, ro)) for p in ol]), (-hr, hc[1] - hr * .4, hc[2] + hr * .3), (hr, hc[1] + hr * .5, hc[2] + hr * 1.4), 700, OLHO, 'h', linha=lambda x, y, z: ss(.66, .80, np.min([np.sqrt((x - p[0] * .985) ** 2 + (y - p[1]) ** 2) for p in ol], 0) / ro), cel=.5)
    # queixo, dentes e língua
    jb, jt = hc + V(0, -hr * .50, hr * .30), sp + V(0, -fr_ * (.80 if I not in (0, 1) else 1.05), -fr_ * (.10 if I != 1 else -.12)); add('queixo', junta(membro(jb, jt, (fr_ * .62, fr_ * .46), sx=1.15, sz=.62), elip(jt, (fr_ * .52, fr_ * .30, fr_ * .42)), .02), jb - V(fr_ * 1.3, fr_ * 1.3, fr_), jt + V(fr_ * 1.3, fr_ * .9, fr_), 900, PELO, 'q', linha=(lambda x, y, z: 0 * x + (1. if I == 1 else 0.)), cel=.7)
    dn = une([chifre(sp + V(s * fr_ * .48, -fr_ * .48, fr_ * .25), sp + V(s * fr_ * .50, -fr_ * .80, fr_ * .30), sp + V(s * fr_ * .48, -fr_ * 1.12, fr_ * .22), fr_ * .13, .001) for s in (1, -1)] + [chifre(sp + V(s * fr_ * u, -fr_ * .50, fr_ * (.42 - .9 * i * .3)), sp + V(s * fr_ * u, -fr_ * .62, fr_ * (.42 - .27 * i)), sp + V(s * fr_ * u, -fr_ * .78, fr_ * (.40 - .27 * i)), fr_ * .075, .001) for s in (1, -1) for i, u in enumerate((.18, .60, .66))]); add('dentes', dn, sp - V(fr_, fr_ * 1.4, fr_), sp + V(fr_, 0, fr_), 700, DENTE, 'h', cel=.42)
    dj = une([chifre(jt + V(s * fr_ * .36, fr_ * .10, fr_ * .22), jt + V(s * fr_ * .40, fr_ * .35, fr_ * .26), jt + V(s * fr_ * .38, fr_ * .66, fr_ * .18), fr_ * .11, .001) for s in (1, -1)]); add('presas', dj, jt - V(fr_, fr_ * .2, fr_), jt + V(fr_, fr_, fr_), 260, DENTE, 'q', cel=.42)
    add('lingua', fita(cat([jb * .5 + jt * .5 + V(0, fr_ * .30, 0), jt + V(0, fr_ * .34, 0), jt + V(0, fr_ * .22, fr_ * .42)], 8), np.linspace(fr_ * .36, fr_ * .26, 8), .35, (1, 0, 0)), jb * .5 + jt * .5 - V(fr_, fr_, fr_), jt + V(fr_, fr_, fr_ * 1.2), 350, BOCA, 'q', cel=.6)
    # ---- orelhas
    E = []; o3 = C['ore']
    for s in (1, -1):
        b = hc + V(s * hr * .62, hr * .55, -hr * .05)
        if o3 == 'pe': E.append(tira(fita(cat([b - V(s * hr * .10, hr * .25, 0), b + V(s * hr * .12, hr * .30, 0), b + V(s * hr * .16, hr * .78, hr * .02)], 9), np.array([.38, .38, .36, .33, .28, .22, .15, .08, .02]) * hr, .42, (1, 0, .25 * s)), fita(cat([b + V(-s * hr * .02, 0, hr * .16), b + V(s * hr * .10, hr * .30, hr * .15), b + V(s * hr * .15, hr * .62, hr * .12)], 7), np.array([.20, .22, .20, .17, .13, .08, .02]) * hr, .5, (1, 0, .25 * s)), .01))
        elif o3 == 'tras': E.append(fita(cat([b, b + V(s * hr * .30, hr * .18, -hr * .40), b + V(s * hr * .42, hr * .02, -hr * .95)], 9), np.array([.24, .28, .28, .26, .23, .19, .14, .08, .02]) * hr, .35, (0, 1, 0)))
        elif o3 == 'caida': ln = 1.75 if I == 4 else 1.45; E.append(fita(cat([hc + V(s * hr * .70, hr * .55, -hr * .05), hc + V(s * hr * 1.10, hr * .35, 0), hc + V(s * hr * 1.22, -hr * ln * .45, hr * .06), hc + V(s * hr * 1.08, -hr * ln, hr * .16)], 14), np.array([.22, .26, .29, .32, .35, .38, .40, .42, .43, .42, .39, .33, .24, .10]) * hr, .28, (0, 0, 1)))
        elif o3 == 'dob': E.append(fita(cat([hc + V(s * hr * .70, hr * .66, 0), hc + V(s * hr * 1.02, hr * .74, hr * .12), hc + V(s * hr * 1.10, hr * .34, hr * .38), hc + V(s * hr * 1.0, hr * .02, hr * .44)], 11), np.array([.26, .30, .32, .33, .33, .31, .28, .23, .17, .10, .02]) * hr, .32, (0, 0, 1)))
        elif o3 == 'rosa': E.append(fita(cat([hc + V(s * hr * .66, hr * .62, -hr * .1), hc + V(s * hr * .98, hr * .90, -hr * .08), hc + V(s * hr * 1.18, hr * .66, hr * .16)], 9), np.array([.22, .25, .26, .25, .22, .18, .13, .07, .01]) * hr, .40, (0, 0, 1)))
        else: E.append(fita(cat([b, b + V(s * hr * .36, hr * .32, -hr * .1), b + V(s * hr * .70, hr * .30, -hr * .15)], 9), np.array([.26, .28, .27, .25, .21, .16, .11, .06, .01]) * hr, .42, (0, 0, 1)))
    add('orelhas', lambda x, y, z: une(E)(x, y, z) + fio(x, y, z) * .5, (-hr * 2.1, hc[1] - hr * 2.2, hc[2] - hr * 1.5), (hr * 2.1, hc[1] + hr * 2.0, hc[2] + hr * 1.0), 1800, PELO3 if I in (0, 4, 7) else PELO, 'h', linha=(lambda x, y, z: 0 * x + 1), cel=.72)
    if I == 3: add('moicano', une([chifre(hc + V(0, hr * (.72 - .12 * abs(j - 2)), hr * (.72 - .40 * j)), hc + V(hr * .05 * (-1) ** j, hr * (1.22 - .10 * abs(j - 1.5)), hr * (.62 - .44 * j)), hc + V(hr * .10 * (-1) ** j, hr * (1.62 - .16 * abs(j - 1.6)), hr * (.18 - .50 * j)), hr * .27, .003, .75, ch=.55, lado=(0, 0, 1)) for j in range(6)], .02), (-hr * .6, hc[1] - hr * .4, hc[2] - hr * 2.9), (hr * .6, hc[1] + hr * 1.9, hc[2] + hr * 1.1), 1500, PELO3, 'h', cel=.75)
    if I == 5:
        lz = [placa([(s * hr * .10, hr * .22), (s * hr * .74, hr * .28), (s * hr * .72, -hr * .06), (s * hr * .46, -hr * .20), (s * hr * .16, -hr * .10)], lambda x, y: hr * (1.10 - .42 * (np.abs(x) / hr) ** 2), .008, .004) for s in (1, -1)]; ce = V(0, hc[1] + hr * .08, hc[2]); add('lentes', move(une(lz), ce), hc - V(hr, hr * .4, 0), hc + V(hr, hr * .6, hr * 1.4), 700, LENTE, 'h', cel=.5)
        add('hastes', une([fita(cat([ce + V(s * hr * .72, hr * .22, hr * .88), ce + V(s * hr * 1.02, hr * .24, hr * .4), ce + V(s * hr * 1.0, hr * .26, -hr * .1)], 7), .006) for s in (1, -1)] + [fita([ce + V(-hr * .14, hr * .18, hr * 1.11), ce + V(hr * .14, hr * .18, hr * 1.11)], .007)]), hc - V(hr * 1.2, hr * .2, hr * .3), hc + V(hr * 1.2, hr * .6, hr * 1.3), 500, PRETO, 'h', cel=.5)
    if I == 4: kj = tracos(SHI, .085); qk = hr * .30; add('shinobi', lambda x, y, z: smax(np.abs(cran(x, y, z) - .002) - .004, np.maximum(kj(x / qk, (y - hc[1] - hr * .56) / qk) * qk, hc[2] + hr * .2 - z), .002), hc + V(-hr * .4, hr * .2, hr * .2), hc + V(hr * .4, hr * 1.0, hr * 1.2), 1400, PRETO, 'h', cel=.42)
    if I == 7: add('bigodes', une([fita(cat([sp + V(s * fr_ * .7, -fr_ * (.1 + .25 * j), -fr_ * .2), sp + V(s * fr_ * 1.7, -fr_ * (.05 + .42 * j), -fr_ * .1), sp + V(s * fr_ * 2.7, -fr_ * (.25 + .6 * j), -fr_ * .6)], 7), np.linspace(.005, .002, 7)) for s in (1, -1) for j in range(3)]), sp - V(fr_ * 3, fr_ * 2.2, fr_), sp + V(fr_ * 3, fr_ * .6, fr_ * .4), 900, PRETO, 'h', cel=.40, som=False)
    # ---- protetor da testa: no pescoço (Pakkun usa no alto da cabeça)
    folha = tracos(FOLHA, .055); pw_ = .055 * k
    if I == 0:
        fx = lambda x, y, z: smax(np.abs(cran(x, y, z) - .004) - .005, np.abs((z - hc[2]) * .5 + (y - hc[1]) * .30 - hr * .30) - hr * .17, .004); add('fita', lambda x, y, z: smax(fx(x, y, z), hc[1] - hr * .1 - y, .004), hc - V(hr * 1.4, hr * .3, hr * 1.2), hc + V(hr * 1.4, hr * 1.4, hr * 1.2), 900, FAIXA, 'h', cel=.6); PC, PR = hc + V(0, hr * .97, hr * .16), rx(-68)
    elif I != 1:
        nd = nz(hc - nk); cn = nk + (hc - nk) * .40; pl = lambda x, y, z: (x - cn[0]) * nd[0] + (y - cn[1]) * nd[1] + (z - cn[2]) * nd[2]; add('fita', lambda x, y, z: smax(np.abs(tor(x, y, z) - .014 * k) - .010 * k, np.abs(pl(x, y, z)) - .034 * k, .005), cn - V(R * 1.6, R * 1.6, R * 1.6), cn + V(R * 1.6, R * 1.6, R * 1.6), 1100, FAIXA, 'c', 'h', lambda x, y, z: 0 * x + .35)
        fw = nz(V(0, -nd[2], nd[1])); t_ = np.linspace(0, R * 2, 300); PC = cn + fw * t_[np.argmax(tor(np.zeros(300), cn[1] + fw[1] * t_, cn[2] + fw[2] * t_) > .024 * k)]; PR = np.stack([V(1, 0, 0), nd, fw], 1)
    if I != 1: add('placa', move(lambda x, y, z: smax(smax(caixa((0, 0, 0), (.092 * k, .040 * k, .010 * k), .008)(x, y, z + 1.6 * x * x / k), -np.maximum(folha(x / pw_ * 1.05, y / pw_ * 1.05) * pw_, .003 - z - 1.6 * x * x / k), .002), une([elip((s * .075 * k, 0, .006), (.007 * k,) * 3) for s in (1, -1)])(x, y, z) * -1 if False else -9 + 0 * x, .001), PC, PR), PC - V(.13 * k, .1 * k, .1 * k), PC + V(.13 * k, .1 * k, .1 * k), 1300, METAL, 'h' if I == 0 else 'c', None if I == 0 else 'h', None if I == 0 else (lambda x, y, z: 0 * x + .35), cel=.42)
    else:
        nd = nz(hc - nk); cn = nk + (hc - nk) * .42; pl = lambda x, y, z: (x - cn[0]) * nd[0] + (y - cn[1]) * nd[1] + (z - cn[2]) * nd[2]; col = lambda x, y, z: smax(np.abs(tor(x, y, z) - .022) - .020, np.abs(pl(x, y, z)) - .055, .010); add('coleira', col, cn - V(.5, .5, .5), cn + V(.5, .5, .5), 1500, PRETO, 'c', 'h', lambda x, y, z: 0 * x + .35)
        u_, v_ = V(1, 0, 0), np.cross(nd, V(1, 0, 0)); PG = []
        for a in np.arange(14) * 2 * np.pi / 14: d = u_ * np.cos(a) + v_ * np.sin(a); t_ = np.linspace(0, .7, 300); P0 = cn + d * t_[np.argmax(tor(d[0] * t_, cn[1] + d[1] * t_, cn[2] + d[2] * t_) > .035)]; PG.append(chifre(P0, P0 + d * .045, P0 + d * .105, .034, .002, 1.))
        add('pregos', une(PG), cn - V(.6, .6, .6), cn + V(.6, .6, .6), 1800, METAL, 'c', 'h', lambda x, y, z: 0 * x + .35, cel=.8)
    if I == 6:   # ataduras na cabeça e no pescoço
        add('atadcab', lambda x, y, z: smax(np.abs(cran(x, y, z) - .005 - .003 * np.sin((z - .5 * y + .3 * x) * 190)) - .005, np.maximum(np.abs(z - hc[2] + hr * .18) - hr * .42, -1 + 0 * x), .003), hc - V(hr * 1.3, hr * 1.3, hr), hc + V(hr * 1.3, hr * 1.2, hr * .6), 1100, ATADURA, 'h', cel=.7)
        add('atadpes', lambda x, y, z: smax(np.abs(tor(x, y, z) - .005 - .003 * np.sin((pl(x, y, z) + .2 * x) * 170)) - .005, np.abs(pl(x, y, z) - .085) - .045, .003), cn - V(.3, .3, .3), cn + V(.3, .35, .3), 900, ATADURA, 'c', 'h', lambda x, y, z: 0 * x + .6)
    # ---- rabo
    b = V(0, H - R * .38, -L * .50); rb = C['rabo']; n = 14; t = np.linspace(0, 1, n)
    if rb == 'caracol': a = t * 7.5; Q = np.stack([.004 + .045 * t * np.sin(a) * 1.0, b[1] + .035 + .045 * np.sin(a * .95 + .2), b[2] - .012 + .040 * np.cos(a * .95)], 1); rb_ = fita(Q, .024 * (1 - .55 * t))
    elif rb == 'curto': rb_ = chifre(b, b + V(0, .02, -.12), b + V(0, -.08, -.20), .060, .006, .8)
    elif rb == 'fino': rb_ = fita(cat([b, b + V(0, .10, -.14), b + V(0, .30, -.17)], n), .026 * (1 - .7 * t))
    elif rb == 'chicote': rb_ = fita(cat([b, b + V(0, -.16, -.14), b + V(0, -.32, -.20), b + V(0, -.34, -.34)], n), .024 * (1 - .75 * t))
    elif rb == 'enrolado': a = -.3 + t * 5.0; rb_ = une([fita(np.stack([.03 * t, b[1] + .085 + .095 * np.sin(a - 1.2), b[2] + .02 - .095 * np.cos(a - 1.2)], 1), .058 * np.sin(cl(t * 1.15 + .18) * 2.6) + .008)])
    else: C_ = cat([b, b + V(0, .03, -.16), b + V(0, .14, -.32), b + V(0, .30, -.40)], n); rb_ = une([fita(C_, .075 * np.sin(cl(t * .95 + .22) * 2.75) + .004)] + [chifre(C_[i], C_[i] + V(s * .05, -.02, -.05), C_[i] + V(s * .07, -.05 + .06 * i / n, -.11), .034, .002) for i in range(3, 13, 2) for s in (1, -1, .1)], .02)
    add('rabo', lambda x, y, z: rb_(x, y, z) + fio(x, y, z) * .7, (-.2, b[1] - .45, b[2] - .5), (.2, b[1] + .45, b[2] + .12), 1300, PELO, 't', 'c', lambda x, y, z: ss(b[2] - .03, b[2] + .04, z), {3: lambda x, y, z: 0 * x + .8, 6: lambda x, y, z: ss(b[1] - .3, b[1] - .1, y), 2: lambda x, y, z: ss(b[1] + .28, b[1] + .1, y)}.get(I), 1.)

for I, C in enumerate(FICHA): cao(I, C)

if __name__ == '__main__':
    so = sys.argv[2].split(',') if len(sys.argv) > 2 and sys.argv[2] != '-' else None; RED = float(sys.argv[3]) if len(sys.argv) > 3 else 1.
    if so and so[0].startswith('#'): so = [q['nome'] for q in O.p if q['nome'][-1] in so[0][1:]]
    for q in O.p: q['tris'] = int(q['tris'] * RED)
    grava(sys.argv[1], O.faz(so), OSSOS)
