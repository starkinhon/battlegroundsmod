# gelo.py: draws the six blocks of the frozen city (all our own pixels) and writes texture, model and blockstate
import json, os, numpy as np
from PIL import Image
A = os.path.join(os.path.dirname(__file__), '../../src/main/resources/assets/soulsbattlegrounds/')

def soft(rng, k):
    """Noise that wraps at the edge of the block."""
    q = rng.random((k, k)); t = np.arange(16) * k / 16; i = t.astype(int); f = t - i; f = f * f * (3 - 2 * f); j = (i + 1) % k; F, G = f[:, None], f[None]
    return q[i][:, i] * (1 - F) * (1 - G) + q[j][:, i] * F * (1 - G) + q[i][:, j] * (1 - F) * G + q[j][:, j] * F * G

def draw(name, seed, dark, light, lines, line, frost=0, white=(226, 240, 250)):
    rng = np.random.default_rng(seed); n = soft(rng, 4) * .65 + soft(rng, 8) * .35; n = np.round((n - n.min()) / np.ptp(n) * 4) / 4
    a = np.array(dark) + (np.array(light) - dark) * n[..., None]; y, x = np.mgrid[:16, :16]
    for c, s, w in lines:                                                                       # cracks and facets, slanting, whole across the edge
        m = np.mod(x + s * y - c, 16) < 1; m &= soft(rng, 4) > w; a[m] = a[m] * .45 + np.array(line) * .55
    if frost:
        e = np.minimum(np.minimum(x, 15 - x), np.minimum(y, 15 - y)); m = soft(rng, 8) * 3.2 + e * .5 < frost; a[m] = a[m] * .4 + np.array(white) * .6
    Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)).save(A + f'textures/block/{name}.png'); r = 'soulsbattlegrounds:block/' + name
    for p, o in ((f'models/block/{name}.json', dict(parent='minecraft:block/cube_all', textures=dict(all=r))), (f'models/item/{name}.json', dict(parent=r)), (f'blockstates/{name}.json', dict(variants={'': dict(model=r)}))): open(A + p, 'w').write(json.dumps(o) + '\n')

draw('gelo_de_hakka', 3, (184, 212, 232), (216, 235, 247), [(3, 1, .35), (12, -1, .5)], (246, 252, 255))
draw('gelo_de_hakka_fundo', 5, (112, 152, 192), (150, 187, 219), [(6, 1, .4), (13, 1, .55), (4, -1, .5)], (206, 230, 246))
draw('laje_congelada', 8, (62, 78, 99), (78, 96, 119), [(9, 2, .62)], (118, 144, 170))
draw('laje_com_geada', 9, (92, 114, 139), (124, 149, 175), [(5, -1, .6)], (178, 204, 224), 1.35)
# these two shine by themselves and light nothing around: the game's block light is yellow, it would dirty the snow
draw('gelo_aceso', 11, (112, 186, 236), (160, 216, 248), [(3, 1, .4), (11, -1, .5)], (246, 254, 255))
draw('neve_acesa', 12, (190, 211, 227), (212, 228, 240), [], (255, 255, 255))
