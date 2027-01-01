"""python3 placas.py <fonts dir> <out dir>: every sign of the new Shibuya, drawn at 16 pixels a block on one sheet (placas.png), and placas.txt
for the generator: id, width, height (blocks), its light (r g b), kind. Kinds: v = blade down a wall, h = over a shop, q = square, c = billboard.
The fonts are DotGothic16 and Press Start 2P (OFL)."""
import random, sys
from PIL import Image, ImageDraw, ImageFont
F, out = sys.argv[1], sys.argv[2]; jp = lambda s: ImageFont.truetype(F + '/DotGothic16.ttf', s); en = lambda s: ImageFont.truetype(F + '/PressStart.ttf', s)
R = random.Random(11)
COR = [((214, 32, 44), (255, 250, 240)), ((255, 214, 40), (180, 20, 30)), ((18, 84, 190), (255, 255, 255)), ((250, 248, 240), (210, 30, 40)), ((20, 20, 26), (255, 90, 190)), ((20, 20, 26), (80, 235, 255)), ((12, 140, 84), (255, 255, 245)), ((240, 110, 24), (255, 252, 236)), ((250, 248, 240), (20, 60, 150)), ((112, 40, 170), (255, 236, 120)), ((20, 20, 26), (255, 200, 60)), ((235, 60, 140), (255, 255, 255)), ((250, 248, 240), (20, 20, 26)), ((26, 170, 196), (255, 255, 255)), ((120, 20, 24), (255, 214, 130))]
V = {4: ['質屋', '酒場', '歯科', '薬局', '古着', '寿司', '焼鳥', '麻雀', '整体', '書店', '占い', '鍼灸', '画廊', '珈琲'], 6: ['居酒屋', '焼肉屋', '美容室', 'カレー', '漫画館', '水族館', '写真館', '牛丼屋', '映画館', '鉄板焼', 'ケーキ', '和食処', '占い館'], 8: ['カラオケ', 'ラーメン', '英会話塾', 'たこ焼き', '餃子酒場', '立ち飲み', '中古楽器', '純喫茶店', '格闘道場', 'とんかつ'], 10: ['ゲームの城', '二十四時間', '渋谷音楽堂', 'しゃぶ葉亭', '回転すし丸', '地獄ラーメン'[:5]], 12: ['カラオケ天国', 'インターネット'[:6], '個室ビデオ館', '激安の大王様']}
H = {5: ['コンビニ', 'くすり', 'カフェ', 'BAR', 'めがね', 'くつ', 'PIZZA', 'CD本'], 7: ['ラーメン一番', 'カラオケ館', 'ドーナツ', 'クレープ', 'GAMES', 'スニーカー', 'タピオカ', 'BURGER'], 9: ['ドラッグ渋谷', '回転寿司まる', 'レコード市場', 'マンガ喫茶', 'STREETWEAR', '居酒屋えびす', 'CURRY LAB', '100円ショップ'], 12: ['家電とカメラ', '渋谷ブックセンター', 'ファッション館', 'GAME CENTER', 'ホビーとフィギュア', 'KARAOKE STAR', 'スーパーマート'], 16: ['ギガドラッグストア', 'NEON DEPARTMENT', '大渋谷ショッピングモール', 'ビッグカメラマン'], 22: ['渋谷ステーションデパート', 'SCRAMBLE CITY TOWER', 'のんべい横丁とおいしい店']}
S = []
def tela(w, h, c): im = Image.new('RGB', (w * 16, h * 16), c); return im, ImageDraw.Draw(im)
def escuro(c, k): return tuple(int(v * k) for v in c)
def luz(bg, fg): return fg if sum(bg) < 200 else bg
def poe(im, w, h, bg, fg, k): S.append((im, w, h, luz(bg, fg), k))
def escreve(d, t, cx, cy, f, cor, sombra=None):
    a = d.textbbox((0, 0), t, font=f); x, y = round(cx - (a[0] + a[2]) / 2), round(cy - (a[1] + a[3]) / 2); d.fontmode = '1'
    if sombra: d.text((x + 2, y + 2), t, font=f, fill=sombra)
    d.text((x, y), t, font=f, fill=cor)
def cabe(d, t, w, h, fam):
    for s in (64, 48, 32, 16) if fam is jp else (40, 32, 24, 16, 8):
        a = d.textbbox((0, 0), t, font=fam(s))
        if a[2] - a[0] <= w and s <= h + 4: return fam(s)
    return fam(16 if fam is jp else 8)
def latim(t): return all(ord(c) < 128 for c in t)
def icone(d, x, y, s, k, a, b):
    if k == 0: d.ellipse((x, y, x + s, y + s), fill=a); d.ellipse((x + s * .25, y + s * .25, x + s * .75, y + s * .75), fill=b)
    elif k == 1: d.rectangle((x, y + s * .55, x + s, y + s * .75), fill=a); d.pieslice((x, y + s * .1, x + s, y + s * 1.3), 0, 180, fill=a); [d.line((x + s * q, y, x + s * q, y + s * .4), fill=b, width=2) for q in (.3, .5, .7)]
    elif k == 2: d.polygon([(x + s * .5, y), (x + s, y + s * .5), (x + s * .5, y + s), (x, y + s * .5)], fill=a)
    elif k == 3: [d.polygon([(x + s * i / 3, y), (x + s * (i + 1) / 3, y + s * .5), (x + s * i / 3, y + s)], fill=a) for i in range(3)]
    elif k == 4: d.rectangle((x + s * .35, y, x + s * .65, y + s), fill=a); d.rectangle((x, y + s * .35, x + s, y + s * .65), fill=a)
    else: d.ellipse((x + s * .1, y + s * .5, x + s * .5, y + s * .9), fill=a); d.rectangle((x + s * .42, y + s * .05, x + s * .52, y + s * .7), fill=a); d.polygon([(x + s * .5, y), (x + s, y + s * .25), (x + s * .5, y + s * .35)], fill=a)
n = 0
for h, ts in V.items():
    for t in ts:
        bg, fg = COR[n * 7 % 15]; n += 1; im, d = tela(2, h, bg); d.rectangle((0, 0, 31, h * 16 - 1), outline=escuro(bg, .6) if sum(bg) > 200 else fg)
        if len(t) * 2 < h or n % 3 == 0 and len(t) * 2 <= h: 
            f = jp(32)
        else: f = jp(32)
        top = (h * 16 - len(t) * 32) / 2
        for i, c in enumerate(t): escreve(d, c, 16, top + i * 32 + 16, f, fg)
        poe(im, 2, h, bg, fg, 'v')
        if n % 3 == 0 and h <= 8:                                                  # a second colour of the same shop
            bg, fg = COR[(n * 5 + 3) % 15]; im, d = tela(2, h, bg); d.rectangle((2, 2, 29, h * 16 - 3), outline=fg); [escreve(d, c, 16, top + i * 32 + 16, f, fg) for i, c in enumerate(t)]; poe(im, 2, h, bg, fg, 'v')
for w, ts in H.items():
    for alt in (2, 3) if w >= 12 else (2,):
        for t in ts:
            bg, fg = COR[(n * 4 + alt) % 15]; n += 1; im, d = tela(w, alt, bg); H_ = alt * 16
            if n % 3 == 0: d.rectangle((0, H_ - 5, w * 16, H_), fill=fg)
            elif n % 3 == 1: d.rectangle((1, 1, w * 16 - 2, H_ - 2), outline=fg)
            fam = en if latim(t) else jp; ic = w * 16 > 90; f = cabe(d, t, w * 16 - (44 if ic else 8), H_ - 2, fam); a = d.textlength(t, font=f); x0 = (w * 16 - a - (30 if ic else 0)) / 2
            if ic: icone(d, x0 - 2, H_ / 2 - 11, 22, n % 6, fg, bg)
            escreve(d, t, x0 + (30 if ic else 0) + a / 2, H_ / 2 - (1 if n % 3 == 0 else 0), f, fg); poe(im, w, alt, bg, fg, 'h')
for i in range(12):                                                               # squares: a lamp by a door, a stand on the walk
    bg, fg = COR[(i * 4 + 1) % 15]; im, d = tela(2, 2, bg); d.ellipse((1, 1, 30, 30), fill=fg); escreve(d, '酒寿薬本茶肉湯麺牛占質花'[i], 16, 16, jp(16), bg); poe(im, 2, 2, bg, fg, 'q')
def ceu(d, w, h, a, b): [d.line((0, y, w, y), fill=tuple(int(a[k] + (b[k] - a[k]) * y / h) for k in range(3))) for y in range(h)]
def cartaz(k, w, h):
    W, A = w * 16, h * 16; p = [((255, 120, 60), (255, 210, 90)), ((40, 60, 160), (230, 90, 170)), ((10, 160, 190), (190, 245, 230)), ((250, 200, 40), (250, 120, 40)), ((30, 20, 60), (90, 40, 150)), ((245, 245, 240), (220, 226, 236)), ((200, 24, 50), (120, 8, 40)), ((90, 190, 90), (230, 245, 150))][k % 8]; im, d = tela(w, h, p[0]); ceu(d, W, A, *p); m = min(W, A); cx, cy = W * .3, A * .5; pal = [(255, 255, 255), (20, 24, 40), (255, 230, 80), (230, 40, 60)]
    if k % 8 == 0: d.ellipse((cx - m * .32, cy - m * .32, cx + m * .32, cy + m * .32), fill=(255, 246, 220)); d.polygon([(0, A), (W * .22, A * .55), (W * .44, A)], fill=(120, 40, 60)); d.polygon([(W * .15, A), (W * .4, A * .4), (W * .66, A)], fill=(80, 26, 60)); t = '旅に出よう'
    elif k % 8 == 1:
        for i in range(9): d.rectangle((i * W / 9, A * (1 - (.25 + .5 * ((i * 5) % 7) / 7)), (i + .8) * W / 9, A), fill=(20, 16, 60))
        for i in range(60): x, y = R.randrange(W), R.randrange(int(A * .4), A); d.rectangle((x, y, x + 2, y + 3), fill=(255, 220, 120))
        t = '夜の街へ'
    elif k % 8 == 2: [d.arc((-W * .1 + i * W * .16, A * .55, W * .1 + i * W * .16, A * .95), 180, 360, fill=(255, 255, 255), width=5) for i in range(8)]; d.rectangle((W * .22, A * .12, W * .36, A * .85), fill=(240, 250, 255), outline=(20, 90, 140), width=3); d.rectangle((W * .25, A * .05, W * .33, A * .13), fill=(20, 90, 140)); d.rectangle((W * .22, A * .4, W * .36, A * .62), fill=(20, 120, 220)); t = 'つめたい水'
    elif k % 8 == 3: d.pieslice((cx - m * .4, cy - m * .3, cx + m * .4, cy + m * .5), 0, 180, fill=(200, 30, 40)); d.ellipse((cx - m * .4, cy - m * .06, cx + m * .4, cy + m * .22), fill=(255, 226, 160)); [d.arc((cx - m * .3 + i * m * .12, cy, cx - m * .16 + i * m * .12, cy + m * .14), 0, 360, fill=(200, 130, 40), width=2) for i in range(5)]; d.ellipse((cx + m * .02, cy + .0 * m, cx + m * .2, cy + m * .14), fill=(255, 255, 255)); d.ellipse((cx + m * .07, cy + .03 * m, cx + m * .15, cy + m * .1), fill=(255, 170, 30)); t = '激うま麺'
    elif k % 8 == 4: [d.line((W * .3, A * .5, W * .3 + math.cos(i * .5) * W, A * .5 + math.sin(i * .5) * W), fill=(255, 80, 200) if i % 2 else (80, 230, 255), width=3) for i in range(13)]; d.ellipse((cx - m * .25, cy - m * .25, cx + m * .25, cy + m * .25), fill=(16, 10, 40), outline=(255, 255, 255), width=4); d.ellipse((cx - m * .07, cy - m * .07, cx + m * .07, cy + m * .07), fill=(255, 230, 80)); t = '新曲発売中'
    elif k % 8 == 5: d.rounded_rectangle((W * .08, A * .5, W * .52, A * .72), 8, fill=(220, 40, 60)); d.polygon([(W * .08, A * .5), (W * .2, A * .5), (W * .24, A * .3), (W * .08, A * .26)], fill=(220, 40, 60)); d.rectangle((W * .07, A * .72, W * .53, A * .8), fill=(255, 255, 255), outline=(30, 30, 40)); [d.line((W * (.24 + i * .05), A * .5, W * (.28 + i * .05), A * .58), fill=(255, 255, 255), width=3) for i in range(4)]; t = '走れ、東京'
    elif k % 8 == 6: [d.ellipse((R.randrange(W), R.randrange(A), 0, 0), fill=0) if 0 else d.regular_polygon((R.randrange(int(W * .6)), R.randrange(A), 7 + R.randrange(8)), 5, fill=(255, 190, 200)) for _ in range(26)]; t = '春の大セール'
    else: d.ellipse((cx - m * .34, cy - m * .3, cx + m * .34, cy + m * .38), fill=(250, 250, 240)); d.ellipse((cx - m * .2, cy - m * .08, cx - m * .08, cy + m * .08), fill=(20, 24, 40)); d.ellipse((cx + m * .08, cy - m * .08, cx + m * .2, cy + m * .08), fill=(20, 24, 40)); d.arc((cx - m * .1, cy + .02 * m, cx + m * .1, cy + m * .2), 0, 180, fill=(20, 24, 40), width=3); [d.polygon([(cx + q * m * .3, cy - m * .12), (cx + q * m * .26, cy - m * .42), (cx + q * m * .08, cy - m * .27)], fill=(250, 250, 240)) for q in (-1, 1)]; t = 'ねこカフェ'
    if W > A * 1.2: L = [t[:(len(t) + 1) // 2], t[(len(t) + 1) // 2:]] if W < A * 1.9 else [t]; f = cabe(d, max(L, key=len), W * .5, A * .4, jp); [escreve(d, q, W * .73, A * (.5 + (i - (len(L) - 1) / 2) * .36), f, (255, 255, 255) if k % 8 not in (5, 2) else (20, 40, 90), (20, 16, 40) if k % 8 not in (5, 2) else None) for i, q in enumerate(L)]
    else: f = cabe(d, t, W * .94, A * .2, jp); d.rectangle((0, A * .8, W, A), fill=(20, 16, 40)); escreve(d, t, W / 2, A * .9, f, (255, 240, 200))
    d.rectangle((0, 0, W - 1, A - 1), outline=(30, 30, 36)); med = tuple(int((p[0][i] + p[1][i]) / 2) for i in range(3)); S.append((im, w, h, med, 'c'))
import math
for k in range(8):
    for w, h in ((8, 5), (12, 7), (16, 9), (6, 9)): cartaz(k, w, h)
S.sort(key=lambda s: -s[2]); W = 2048; x = y = lin = 0; pos = []
for im, *_ in S:
    if x + im.width > W: x = 0; y += lin; lin = 0
    pos.append((x, y)); x += im.width; lin = max(lin, im.height)
A = Image.new('RGB', (W, y + lin)); [A.paste(s[0], p) for s, p in zip(S, pos)]; A.quantize(255).save(out + '/placas.png', optimize=True)
open(out + '/placas.txt', 'w').write('\n'.join('%d %d %d %d %d %d %s %d %d' % (i, s[1], s[2], *s[3], s[4], *p) for i, (s, p) in enumerate(zip(S, pos))) + '\n'); print(len(S), 'placas', A.size)
