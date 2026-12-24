# Textura do lançador das costas do Pain (Caminho Asura, client/fx/PainLauncher.java): 64x64, uma caixa por peça.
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
box(28, 0, 2, 6, 2, STEEL, bands=(1, 4))
box(36, 0, 3, 3, 3, DARK)
box(0, 12, 2, 9, 2, STEEL, bands=(2, 7))
box(8, 12, 1, 6, 1, IRON)
box(12, 12, 3, 7, 3, STEEL, bands=(1,))
box(0, 24, 6, 6, 10, (98, 103, 115), rivets=True)
# por cima (o que se vê de costas): chapa escura com faixa vermelha, grelha e parafusos
face(10, 24, 6, 10, (84, 89, 101), 1, rivets=True, bands=(6, 8))
for j in range(1, 5):
    for i in (2, 3):
        im.putpixel((10 + i, 24 + j), shade(RED, 1.1 if j % 2 else 0.9))
# listra vermelha dos lados do lançador
for x in (0, 16):
    for i in range(10):
        im.putpixel((x + i, 24 + 10 + 3), shade(RED, 1.1 if i % 3 else 0.85))
fx, fy = box(32, 24, 7, 7, 1, DARK)
for cx in (1, 4):
    for cy in (1, 4):
        for i in range(2):
            for j in range(2):
                im.putpixel((fx + cx + i, fy + cy + j), (14, 14, 18, 255))
box(32, 32, 2, 2, 2, RED)
box(40, 32, 4, 4, 1, DARK)
im.save(OUT)
