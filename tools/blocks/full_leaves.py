"""Whole (opaque) twins of the mod's leaves: the game draws no face between two whole blocks, so a crown weighs a fifth. Their
holes are painted with the leaf's own dark tone. python3 tools/blocks/full_leaves.py"""
import json, os
import numpy as np
from PIL import Image
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/soulsbattlegrounds'); S = 'soulsbattlegrounds:'
NOMES = ['folhas_da_folha_escura', 'folhas_da_morte', 'folhas_da_morte_clara', 'folhas_da_morte_escura', 'folhas_de_pinheiro', 'folhas_de_pinheiro_escura',
    'folhas_de_cedro', 'folhas_de_cedro_clara', 'folhas_de_sakura_branca', 'folhas_de_sakura_clara', 'folhas_de_sakura_escura', 'folhas_de_bordo_carmim', 'folhas_de_bordo_vermelhas', 'folhas_de_bordo_laranjas',
    'folhas_de_bordo_douradas', 'folhas_de_ginkgo', 'agulhas_de_pinheiro_japones', 'copa_florida', 'folhas_de_bambu', 'folhas_de_cipreste', 'folhas_de_cipreste_claras', 'folhas_de_hanami', 'folhas_de_hanami_claras', 'folhas_de_hanami_vivas', 'folhas_negras',
    'folhas_negras_musgo', 'folhas_violeta', 'folhas_de_rua', 'folhas_de_rua_escuras']
def put(p, o): json.dump(o, open(os.path.join(A, p), 'w'), indent=2)
for n in NOMES:
    im = np.array(Image.open(f'{A}/textures/block/{n}.png').convert('RGBA')).astype(float); on = im[..., 3] > 127; dark = np.percentile(im[on][:, :3], 12, axis=0) * .82; im[~on, :3] = dark; im[..., 3] = 255
    Image.fromarray(im.astype(np.uint8)).save(f'{A}/textures/block/{n}_cheia.png'); put(f'blockstates/{n}_cheia.json', {'variants': {'': {'model': f'{S}block/{n}_cheia'}}}); put(f'models/block/{n}_cheia.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{S}block/{n}_cheia'}}); put(f'models/item/{n}_cheia.json', {'parent': f'{S}block/{n}_cheia'})
# the pink between the light cherry and the dark one, for the closed crowns (the game's own cherry leaves have no whole twin)
a, b = (np.array(Image.open(f'{A}/textures/block/folhas_de_sakura_{q}_cheia.png').convert('RGBA')).astype(float) for q in ('clara', 'escura')); n = 'folhas_de_sakura_rosa_cheia'; Image.fromarray((a * .42 + b * .58).astype(np.uint8)).save(f'{A}/textures/block/{n}.png')
for d, o in (('blockstates', {'variants': {'': {'model': f'{S}block/{n}'}}}), ('models/block', dict(json.load(open(f'{A}/models/block/folhas_de_sakura_clara_cheia.json')))), ('models/item', None)):
    if d == 'models/block': o = json.loads(json.dumps(o).replace('folhas_de_sakura_clara_cheia', n))
    if o and os.path.isdir(f'{A}/{d}'): put(f'{d}/{n}.json', o)
