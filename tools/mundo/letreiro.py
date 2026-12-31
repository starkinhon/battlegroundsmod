"""python3 letreiro.py: the painted CAPSULE CORP. sign, one picture over 12 x 2 blocks (textures, models and blockstate of letreiro_capsula)."""
import json, os
from PIL import Image, ImageDraw, ImageFont
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/soulsbattlegrounds/'); W, H, N = 12, 2, 'letreiro_capsula'
def pinta():
    im = Image.new('RGB', (W * 16, H * 16), (240, 240, 236)); d = ImageDraw.Draw(im); t = 'CAPSULE CORP.'; f = ImageFont.truetype('/usr/share/fonts/opentype/inter/InterDisplay-Bold.otf', 23)
    m = Image.new('L', im.size, 0); a, b, c, e = f.getbbox(t); ImageDraw.Draw(m).text(((W * 16 - (c - a)) // 2 - a, (H * 16 - (e - b)) // 2 - b), t, font=f, fill=255); im.paste((32, 62, 168), mask=m.point(lambda v: 255 if v > 118 else 0))
    d.rectangle((0, 0, W * 16 - 1, 0), fill=(206, 208, 210)); d.rectangle((0, H * 16 - 1, W * 16 - 1, H * 16 - 1), fill=(196, 198, 202)); return im
if __name__ == '__main__':
    im = pinta(); lado = 'minecraft:block/white_concrete'
    for i in range(W * H):
        n = '%s_%d' % (N, i); im.crop((i % W * 16, i // W * 16, i % W * 16 + 16, i // W * 16 + 16)).save(A + 'textures/block/%s.png' % n)
        json.dump({'parent': 'minecraft:block/cube', 'textures': {**{k: lado for k in ('particle', 'up', 'down', 'north', 'east', 'west')}, 'south': 'soulsbattlegrounds:block/' + n}}, open(A + 'models/block/%s.json' % n, 'w'))
    json.dump({'variants': {'parte=%d' % i: {'model': 'soulsbattlegrounds:block/%s_%d' % (N, i)} for i in range(W * H)}}, open(A + 'blockstates/%s.json' % N, 'w')); im.resize((W * 64, H * 64), 0).save('/tmp/w/letreiro.png')
