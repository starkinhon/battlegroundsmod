# Gilgamesh's soul texture (item/soul_gilgamesh.png): the crystal every soul has, in gold, with his portal and a sword.
# His body (entity/gilgamesh.png) is Stark's own skin, slim arms: it isn't generated here.
# python3 tools/gilgamesh/gerar_texturas.py
import glob, math, os, random
import numpy as np
from PIL import Image, ImageDraw

T = os.path.join(os.path.dirname(__file__), '../../src/main/resources/assets/soulsbattlegrounds/textures/')


def soul():
    ls, a = [], None
    for f in sorted(glob.glob(T + 'item/soul_*.png')):
        i = Image.open(f).convert('RGBA')
        if i.size != (128, 128) or f.endswith('soul_gilgamesh.png'):
            continue
        v = np.asarray(i).astype(float)
        l = v[..., :3] @ [.3, .59, .11]
        m = v[..., 3] > 128
        l = (l - np.percentile(l[m], 2)) / (np.percentile(l[m], 98) - np.percentile(l[m], 2))
        ls.append(np.clip(l, 0, 1))
        a = m if a is None else a & m
    l = np.median(ls, 0)
    ramp = np.array([[58, 26, 4], [122, 66, 8], [196, 122, 20], [245, 176, 30], [255, 226, 122], [255, 250, 214]], float)
    k = np.clip(l, 0, 1) * (len(ramp) - 1)
    k = np.round(k * 2) / 2
    lo = np.floor(k).astype(int).clip(0, len(ramp) - 2)
    rgb = ramp[lo] + (ramp[lo + 1] - ramp[lo]) * (k - lo)[..., None]
    out = Image.fromarray(np.dstack([rgb, a * 255.]).astype('uint8'), 'RGBA')
    d = ImageDraw.Draw(out)
    cx, cy = 64, 63
    for r, c in ((20, '#5a2c04'), (18, '#fff0a8'), (15, '#8a4a08'), (13, '#ffd257'), (10, '#5a2c04'), (8, '#c88a18')):
        d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=c)
    # the sword coming out of it
    def sword(o, c1, c2, c3):
        d.polygon([(cx, cy + 27 + o), (cx - 4 - o, cy + 18), (cx - 4 - o, cy - 6 - o), (cx + 4 + o, cy - 6 - o), (cx + 4 + o, cy + 18)], fill=c1)
        if not o:
            d.polygon([(cx, cy + 27), (cx, cy - 6), (cx + 4, cy - 6), (cx + 4, cy + 18)], fill=c2)
        d.rectangle((cx - 10 - o, cy - 9 - o, cx + 10 + o, cy - 6 + o), fill=c3)
        d.rectangle((cx - 2 - o, cy - 20 - o, cx + 2 + o, cy - 9), fill=c3)
    sword(2, '#3a1a04', None, '#3a1a04')
    sword(0, '#fffbe0', '#ffd76a', '#a8142a')
    out.save(T + 'item/soul_gilgamesh.png')


soul()
