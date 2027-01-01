"""python3 roupas.py <place> <out dir>: 64 passers-by of the place on one sheet (8 x 8 skins of 64 px): the mod's own passers-by (gente.png), dressed for the place, and the mod's mobs that live there."""
import os, sys, random, glob
import numpy as np
from PIL import Image
A = os.path.dirname(os.path.abspath(__file__)); T = A + '/../../../src/main/resources/assets/soulsbattlegrounds/textures/entity/'; lugar, out = sys.argv[1:3]
base = Image.open(A + '/gente.png').convert('RGBA'); B = [np.array(base.crop((i % 8 * 64, i // 8 * 64, i % 8 * 64 + 64, i // 8 * 64 + 64))) for i in range(64)]; rnd = random.Random(lugar)
LADOS = dict(corpo=[(16, 20, 4), (20, 20, 8), (28, 20, 4), (32, 20, 8)], bd=[(40, 20, 4), (44, 20, 4), (48, 20, 4), (52, 20, 4)], be=[(32, 52, 4), (36, 52, 4), (40, 52, 4), (44, 52, 4)], pd=[(0, 20, 4), (4, 20, 4), (8, 20, 4), (12, 20, 4)], pe=[(16, 52, 4), (20, 52, 4), (24, 52, 4), (28, 52, 4)])
TOPO = dict(corpo=[(20, 16, 8, 4), (28, 16, 8, 4)], bd=[(44, 16, 4, 4), (48, 16, 4, 4)], be=[(36, 48, 4, 4), (40, 48, 4, 4)], pd=[(4, 16, 4, 4), (8, 16, 4, 4)], pe=[(20, 48, 4, 4), (24, 48, 4, 4)])
def cor(c, k=1.): return tuple(max(0, min(255, int(v * k))) for v in c)
def faixa(a, parte, y0, y1, c, grao=.06):  # rows y0..y1 of a part, all the way round, with a little weave
    for x, y, w in LADOS[parte]:
        for j in range(y0, y1 + 1):
            for i in range(w): a[y + j, x + i] = (*cor(c, 1 + (rnd.random() - .5) * 2 * grao - (.06 if i in (0, w - 1) else 0) - j * .006), 255)
def tampa(a, parte, c, baixo=None):
    for k, (x, y, w, h) in enumerate(TOPO[parte]): a[y:y + h, x:x + w] = (*cor(baixo if k and baixo else c, 1 if k == 0 else .8), 255)
def pele(a): q = a[14, 10:14, :3].astype(float); return tuple(int(v) for v in np.median(q, 0))
def frente(a, x, y, c): a[20 + y, 20 + x] = (*c, 255)
def capuz(a, c, rosto=False, alto=7):                                 # the head's outer layer: cloth over the hair
    for x, w in ((32, 8), (40, 8), (48, 8), (56, 8)):
        for j in range(8):
            for i in range(w):
                if x == 40 and 2 <= j <= (4 if rosto else 7) and 1 <= i <= 6 or j > alto: continue
                a[8 + j, x + i] = (*cor(c, 1 + (rnd.random() - .5) * .1 - j * .012), 255)
    a[0:8, 40:48] = (*cor(c, 1.05), 255)
def testeira(a, c=(44, 62, 110)):                                     # the forehead guard: a cloth band with its metal plate
    for x in (32, 40, 48, 56): a[10, x:x + 8] = (*c, 255); a[9, x:x + 8] = (*cor(c, 1.15), 255)
    a[9:11, 42:46] = (196, 204, 214, 255); a[9, 43] = (150, 158, 170, 255)
def veste(a, topo, baixo, sap, manga='longa', perna='longa'):
    s = pele(a); a[32:48, 0:64] = 0; a[48:64, 0:16] = 0; a[48:64, 48:64] = 0; a[0:16, 32:64] = 0; faixa(a, 'corpo', 0, 11, topo); tampa(a, 'corpo', topo, baixo)
    for p in ('bd', 'be'): n = dict(longa=10, meia=4, sem=-1)[manga]; faixa(a, p, 0, 11, s, .03); faixa(a, p, 0, n, topo) if n >= 0 else None; tampa(a, p, topo if n >= 0 else s, s)
    for p in ('pd', 'pe'): n = dict(longa=9, meia=5)[perna]; faixa(a, p, 0, 11, s, .03); faixa(a, p, 0, n, baixo); faixa(a, p, 10, 11, sap); tampa(a, p, baixo, sap)
    return s
def kimono(a, c, obi, saia=None):
    s = veste(a, c, saia or c, (120, 84, 50)); g = (238, 232, 218); [(frente(a, 3 + i, i, g), frente(a, 4 - i + (1 if i else 0) - 1, i, g)) for i in range(3)]; frente(a, 3, 0, s); frente(a, 4, 0, s); faixa(a, 'corpo', 7, 9, obi, .03)
    if not saia: [faixa(a, p, 0, 10, c) for p in ('pd', 'pe')]; [faixa(a, p, 11, 11, (236, 232, 224)) for p in ('pd', 'pe')]
def trabalho(a, c, calca, avental=None):
    s = veste(a, c, calca, (70, 52, 38), rnd.choice(('longa', 'meia')), rnd.choice(('longa', 'longa', 'meia'))); frente(a, 3, 0, s); frente(a, 4, 0, s); faixa(a, 'corpo', 10, 10, cor(calca, .7))
    if avental:
        for y in range(3, 12): a[20 + y, 21:27] = (*cor(avental, 1 - y * .008), 255)
        for p, x in (('pd', 4), ('pe', 20)): y = 20 if p == 'pd' else 52; a[y:y + 5, x:x + 4] = (*cor(avental, .93), 255)
def ninja(a, colete, roupa=(38, 46, 74), faixa_=(44, 62, 110)):
    veste(a, roupa, roupa, (40, 48, 76)); faixa(a, 'corpo', 1, 9, colete); [frente(a, 3 + k, y, cor(colete, .7)) for k in (0,) for y in range(1, 10)]; [(frente(a, x, y, cor(colete, .82)), frente(a, x, y + 1, cor(colete, 1.12))) for x in (1, 2, 5, 6) for y in (3,)]
    [faixa(a, p, 8, 9, (226, 222, 210)) for p in ('pd', 'pe')]; testeira(a, faixa_)
def manto(a, c, dentro):
    veste(a, c, dentro, (58, 46, 40)); [faixa(a, p, 0, 7, cor(c, .96)) for p in ('pd', 'pe')]; [frente(a, x, y, cor(dentro, 1)) for x in (3, 4) for y in range(2, 12)]; faixa(a, 'corpo', 0, 1, cor(c, 1.12))
def uniforme(a, c, b): veste(a, c, cor(c, .9), (30, 28, 32)); [frente(a, x, 0, cor(c, 1.3)) for x in (2, 3, 4, 5)]; [frente(a, 4, y, b) for y in (2, 5, 8)]
def hakama(a, c, h): kimono(a, c, cor(h, .85), h)
def do_mod(*ps):
    r = []
    for p in ps:
        for f in sorted(glob.glob(T + p)):
            if '_low' in f: continue
            q = Image.open(f).convert('RGBA')
            if q.width == q.height and q.width % 64 == 0: r.append(np.array(q.resize((64, 64), Image.NEAREST)))
    return r
TERRA = [(150, 62, 48), (62, 92, 128), (88, 118, 74), (196, 150, 74), (112, 74, 110), (70, 72, 92), (176, 108, 64), (60, 112, 116), (206, 190, 158), (128, 46, 66)]
def povo(n, f): r = []; [(lambda a: (f(a), r.append(a)))(B[(i * 7 + 3) % 48].copy()) for i in range(n)]; return r
def sorte(*fs): return lambda a: rnd.choice(fs)(a)
t = lambda: rnd.choice(TERRA)
aldeia = sorte(lambda a: kimono(a, t(), t()), lambda a: kimono(a, t(), t()), lambda a: trabalho(a, t(), rnd.choice(((58, 62, 84), (92, 76, 60), (60, 60, 64)))), lambda a: trabalho(a, t(), (70, 70, 82), (232, 226, 210)), lambda a: hakama(a, (226, 220, 206), t()))
def areia(a): manto(a, rnd.choice(((226, 210, 178), (196, 172, 132), (150, 92, 62), (214, 196, 170), (110, 92, 84))), t()); capuz(a, rnd.choice(((236, 226, 204), (198, 84, 52), (206, 180, 130), (90, 110, 140))), rnd.random() < .5)
def chuva_(a): manto(a, rnd.choice(((58, 62, 84), (74, 82, 92), (88, 76, 70), (48, 66, 76))), (50, 52, 60)); capuz(a, rnd.choice(((58, 62, 84), (74, 82, 92), (96, 88, 74), (44, 58, 70)))) if rnd.random() < .8 else None
def frio_(a): manto(a, rnd.choice(((150, 62, 48), (62, 92, 128), (110, 84, 62), (88, 118, 74), (196, 150, 74), (70, 72, 92))), (236, 230, 220)); capuz(a, rnd.choice(((236, 232, 224), (150, 62, 48), (110, 84, 62), (62, 92, 128))))
L = dict(
    deserto=lambda: do_mod('db/bandido_deserto_*.png')[:8] + povo(36, areia) + povo(20, lambda a: trabalho(a, t(), (92, 76, 60))),
    chuva=lambda: do_mod('naruto/ninja_chuva_*.png')[:8] + povo(40, chuva_) + povo(16, lambda a: ninja(a, (96, 104, 112), (52, 56, 74), (40, 48, 70))),
    jogo=lambda: povo(56, sorte(lambda a: kimono(a, rnd.choice(((70, 92, 140), (226, 226, 220), (120, 150, 178), (150, 62, 48))), t()), aldeia)),
    nevoa=lambda: povo(46, aldeia) + povo(18, lambda a: ninja(a, (120, 132, 140), (64, 74, 92), (52, 74, 120))),
    folha=lambda: povo(44, aldeia) + povo(20, lambda a: ninja(a, (84, 112, 70))),
    morte=lambda: do_mod('naruto/ninja_som_*.png')[:3] + povo(40, lambda a: ninja(a, (84, 112, 70))) + povo(21, lambda a: ninja(a, rnd.choice(((150, 130, 92), (110, 120, 130), (128, 96, 82))))),
    vento=lambda: povo(40, areia) + povo(24, lambda a: ninja(a, (176, 150, 104), (88, 70, 58), (70, 54, 48))),
    templos=lambda: povo(40, lambda a: uniforme(a, (32, 34, 52), (214, 180, 90))) + povo(24, lambda a: hakama(a, (238, 234, 226), rnd.choice(((196, 44, 44), (52, 60, 96), (70, 70, 78))))),
    aldeia=lambda: povo(64, aldeia),
    dagon=lambda: povo(64, lambda a: uniforme(a, (32, 34, 52), (214, 180, 90))),
    hanami=lambda: povo(64, lambda a: uniforme(a, (32, 34, 52), (214, 180, 90))),
    negra=lambda: povo(64, lambda a: uniforme(a, (32, 34, 52), (214, 180, 90))),
    kyoto=lambda: povo(56, aldeia) + povo(8, lambda a: hakama(a, (240, 236, 228), (196, 44, 44))),
    **{k: lambda: povo(64, sorte(lambda a: trabalho(a, t(), (92, 76, 60)), lambda a: trabalho(a, t(), (58, 62, 84)), lambda a: kimono(a, t(), t()))) for k in ('picos', 'karin', 'sul', 'paozu')},
    norte=lambda: povo(64, frio_),
    namek=lambda: do_mod('entity/namekiano_*.png', 'namekiano_*.png')[:64] or povo(64, aldeia),
    colonia=lambda: [b.copy() for b in B[:36]] + povo(28, sorte(lambda a: uniforme(a, (32, 34, 52), (214, 180, 90)), lambda a: trabalho(a, t(), (44, 46, 56)))),
    atual=lambda: [b.copy() for b in B])
S = L.get(dict(torre='morte', anjo='chuva', oficina='deserto', tumulo='nevoa').get(lugar, lugar), L['folha'])(); S = (S * 64)[:64]; o = Image.new('RGBA', (512, 512)); [o.paste(Image.fromarray(a), (i % 8 * 64, i // 8 * 64)) for i, a in enumerate(S)]; o.save(out + '/gente.png', optimize=True)
