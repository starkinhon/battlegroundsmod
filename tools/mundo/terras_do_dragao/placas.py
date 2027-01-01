"""python3 placas.py <PressStart.ttf> <out dir>: the signs of the Western Capital, 16 pixels a block on one sheet; placas.txt: id, width, height, light, kind, x, y, name."""
import math, sys
from PIL import Image, ImageDraw, ImageFont
F, out = sys.argv[1:3]; f = lambda s: ImageFont.truetype(F, s); S = []
def meio(d, t, cx, cy, s, cor, som=None):
    d.fontmode = '1'; a = d.textbbox((0, 0), t, font=f(s)); x, y = round(cx - (a[0] + a[2]) / 2), round(cy - (a[1] + a[3]) / 2)
    if som: d.text((x + 2, y + 2), t, font=f(s), fill=som)
    d.text((x, y), t, font=f(s), fill=cor)
LOJA = dict(CAFE=((120, 66, 34), (255, 236, 200)), PIZZA=((214, 40, 40), (255, 244, 220)), MARKET=((250, 250, 244), (20, 120, 70)), TOYS=((255, 205, 40), (30, 80, 190)), RAMEN=((255, 246, 226), (214, 40, 40)), BOOKS=((34, 84, 170), (255, 255, 255)), DRUG=((250, 250, 244), (30, 150, 90)), BURGER=((250, 140, 30), (255, 255, 240)), RADIO=((40, 44, 60), (90, 230, 240)), GARAGE=((60, 66, 78), (255, 200, 50)), ICE=((170, 224, 245), (220, 60, 120)), FLOWER=((250, 214, 226), (190, 40, 100)), ZTV=((30, 60, 160), (255, 255, 255)), HOTEL=((150, 30, 60), (255, 226, 130)), TOWER=((240, 240, 240), (200, 34, 40)), ARENA=((250, 200, 40), (40, 36, 60)))
for n, (bg, fg) in LOJA.items():
    w = {3: 5, 4: 5, 5: 6, 6: 7}[len(n)]; im = Image.new('RGB', (w * 16, 32), bg); d = ImageDraw.Draw(im); d.rectangle((1, 1, w * 16 - 2, 30), outline=fg); meio(d, n, w * 8, 16, 16, fg); S.append((im, w, 2, bg if sum(bg) > 250 else fg, 'h', n))
def ceu(d, W, A, a, b): [d.line((0, y, W, y), fill=tuple(int(a[i] + (b[i] - a[i]) * y / A) for i in range(3))) for y in range(A)]
def capsula(d, x, y, l, h, a, b): # a Hoi-Poi capsule lying down
    r = h / 2; d.rounded_rectangle((x, y, x + l, y + h), r, fill=b, outline=(30, 30, 40), width=2); d.rounded_rectangle((x, y, x + l * .55, y + h), r, fill=a, outline=(30, 30, 40), width=2); d.rectangle((x + l * .45, y + 1, x + l * .55, y + h - 1), fill=(235, 235, 240)); d.line((x + r, y + h * .28, x + l - r, y + h * .28), fill=(255, 255, 255), width=3)
def quadro(w, h, k):
    W, A = w * 16, h * 16; im = Image.new('RGB', (W, A)); d = ImageDraw.Draw(im)
    if k == 0: ceu(d, W, A, (250, 196, 40), (250, 150, 30)); capsula(d, W * .1, A * .18, W * .5, A * .34, (40, 90, 200), (250, 250, 250)); meio(d, 'CAPSULE', W * .5, A * .72, 24, (255, 255, 255), (150, 60, 10)); meio(d, 'No.9', W * .8, A * .34, 16, (60, 30, 10))
    if k == 1:
        ceu(d, W, A, (90, 190, 240), (210, 240, 250)); [d.ellipse((x, A * .2, x + 40, A * .2 + 16), fill=(255, 255, 255)) for x in (20, 120)]; d.polygon([(0, A), (W * .2, A * .6), (W * .45, A)], fill=(80, 180, 80)); d.rounded_rectangle((W * .26, A * .48, W * .78, A * .68), 9, fill=(220, 40, 50), outline=(60, 10, 20), width=2); d.pieslice((W * .4, A * .28, W * .66, A * .68), 180, 360, fill=(190, 230, 250), outline=(60, 10, 20), width=2); d.ellipse((W * .3, A * .7, W * .74, A * .76), fill=(120, 230, 255)); meio(d, 'AIR CAR', W * .5, A * .88, 16, (255, 255, 255), (20, 60, 120))
    if k == 2: ceu(d, W, A, (130, 20, 40), (230, 90, 30)); [d.line((W / 2, A / 2, W / 2 + math.cos(i * .39) * W, A / 2 + math.sin(i * .39) * W), fill=(250, 170, 50), width=5) for i in range(16)]; meio(d, 'FIGHT', W * .5, A * .34, 32, (255, 255, 255), (60, 0, 10)); meio(d, 'TODAY', W * .5, A * .7, 32, (255, 230, 80), (60, 0, 10))
    if k == 3: ceu(d, W, A, (255, 255, 250), (230, 244, 250)); d.pieslice((W * .08, A * .2, W * .42, A * .95), 0, 180, fill=(210, 50, 50)); d.ellipse((W * .08, A * .48, W * .42, A * .68), fill=(255, 226, 150)); [d.arc((W * (.1 + i * .06), A * .5, W * (.2 + i * .06), A * .64), 0, 360, fill=(220, 160, 60), width=2) for i in range(4)]; meio(d, 'HOT!', W * .7, A * .38, 24, (210, 40, 40)); meio(d, 'NOODLES', W * .7, A * .7, 8, (40, 40, 60))
    S.append((im, w, h, (235, 220, 180), 'c', 'c%d' % k))
for k in range(4): quadro(11, 6, k)
W = 512; x = y = al = 0; P = []
for s in S:
    if x + s[0].width > W: x = 0; y += al; al = 0
    P.append((x, y)); x += s[0].width; al = max(al, s[0].height)
im = Image.new('RGB', (W, y + al)); [im.paste(s[0], p) for s, p in zip(S, P)]; im.save(out + '/placas.png', optimize=True)
open(out + '/placas.txt', 'w').writelines('%d %d %d %d %d %d %s %d %d %s\n' % (i, s[1], s[2], *s[3], s[4], *P[i], s[5]) for i, s in enumerate(S)); print(len(S), 'placas', im.size)
