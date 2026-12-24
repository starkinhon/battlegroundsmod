# Textura dos braços e da cauda das costas do Pain (Caminho Asura, client/fx/PainLauncher.java): 64x64, uma caixa por peça.
# python3 tools/pain/lancador.py
import os
import random
from PIL import Image

random.seed(7)
OUT = os.path.join(os.path.dirname(__file__), '../../src/main/resources/assets/soulsbattlegrounds/textures/entity/pain_lancador.png')
im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
STEEL, DARK, IRON, RED = (122, 128, 140), (62, 65, 75), (158, 164, 176), (150, 38, 32)


def shade(c, k):
    return tuple(max(0, min(255, round(v * k))) for v in c) + (255,)


def face(x, y, w, h, c, k, rivets=False, bands=()):
    for i in range(w):
        for j in range(h):
            s = k * random.choice((0.95, 1, 1, 1.05))
            if w > 2 and h > 2:
                if i == 0 or j == 0:
                    s *= 1.2
                elif i == w - 1 or j == h - 1:
                    s *= 0.72
            if j in bands:
                s *= 0.6
            im.putpixel((x + i, y + j), shade(c, s))
    if rivets and w > 4 and h > 4:
        for i, j in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
            im.putpixel((x + i, y + j), shade(IRON, 1.25))


# u, v: canto da caixa aberta; w, h, d: tamanho em pixels. Devolve onde fica a face da frente.
def box(u, v, w, h, d, c, **kw):
    face(u + d, v, w, d, c, 1.15)
    face(u + d + w, v, w, d, c, 0.6)
    face(u, v + d, d, h, c, 0.85, **kw)
    face(u + d, v + d, w, h, c, 1, **kw)
    face(u + d + w, v + d, d, h, c, 0.85, **kw)
    face(u + 2 * d + w, v + d, w, h, c, 0.95, **kw)
    return u + d, v + d


box(0, 0, 8, 10, 2, DARK, rivets=True, bands=(5,))
box(20, 0, 3, 9, 1, IRON, bands=(2, 4, 6))
box(28, 0, 3, 3, 3, DARK)
box(40, 0, 3, 7, 3, STEEL, bands=(1, 5))
# antebraço: as duas metades que abrem, o corpo do míssil, a mão, o dedo e o punho
box(0, 12, 3, 8, 4, (104, 110, 122), bands=(1, 6))
box(14, 12, 2, 5, 2, (196, 200, 208), bands=(3,))
# o míssil: cinta e ponta vermelhas, bocal, e as aletas (dois planos cruzados que abrem no voo)
box(24, 26, 2, 1, 2, RED)
box(34, 26, 1, 2, 1, (186, 48, 40))
box(24, 30, 2, 1, 2, DARK)
for side in (0, 6):
    for x, y in ((1, 0), (4, 0), (0, 1), (1, 1), (4, 1), (5, 1), (0, 2), (1, 2), (4, 2), (5, 2)):
        im.putpixel((34 + side + x, 30 + y), shade(RED, 1.1 if y < 2 else 0.8))
box(22, 12, 3, 3, 3, STEEL)
box(34, 12, 1, 2, 1, DARK)
box(38, 12, 5, 2, 4, DARK)
# cauda: gomo, dente e lâmina da ponta
box(0, 26, 2, 4, 2, DARK, bands=(3,))
box(8, 26, 1, 2, 2, IRON)
box(14, 26, 1, 7, 3, (176, 182, 194))
im.save(OUT)
