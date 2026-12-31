"""Whole (opaque) twins of the mod's leaves: the game draws no face between two whole blocks, so a crown weighs a fifth. Their
holes are painted with the leaf's own dark tone. python3 tools/blocks/full_leaves.py"""
import json, os
import numpy as np
from PIL import Image
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/soulsbattlegrounds'); S = 'soulsbattlegrounds:'
NOMES = ['folhas_da_folha_escura', 'folhas_da_morte', 'folhas_da_morte_clara', 'folhas_da_morte_escura', 'folhas_de_pinheiro', 'folhas_de_pinheiro_escura']
def put(p, o): json.dump(o, open(os.path.join(A, p), 'w'), indent=2)
for n in NOMES:
    im = np.array(Image.open(f'{A}/textures/block/{n}.png').convert('RGBA')).astype(float); on = im[..., 3] > 127; dark = np.percentile(im[on][:, :3], 12, axis=0) * .82; im[~on, :3] = dark; im[..., 3] = 255
    Image.fromarray(im.astype(np.uint8)).save(f'{A}/textures/block/{n}_cheia.png'); put(f'blockstates/{n}_cheia.json', {'variants': {'': {'model': f'{S}block/{n}_cheia'}}}); put(f'models/block/{n}_cheia.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{S}block/{n}_cheia'}}); put(f'models/item/{n}_cheia.json', {'parent': f'{S}block/{n}_cheia'})
