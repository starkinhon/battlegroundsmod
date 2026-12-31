"""The sand of the new Deserto do Vento in eighths of a block, like camada_de_areia. python3 tools/blocks/gold_layer.py"""
import json, os
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../src/main/resources/assets/soulsbattlegrounds'); S = 'soulsbattlegrounds:block/'; n = 'camada_de_areia_dourada'; T = S + 'deserto_areia'
def put(p, o): json.dump(o, open(os.path.join(A, p), 'w'), indent=2)
for k in range(1, 8): put(f'models/block/{n}_height{k * 2}.json', {'parent': f'minecraft:block/snow_height{k * 2}', 'textures': {'particle': T, 'texture': T}})
put(f'blockstates/{n}.json', {'variants': {f'layers={k}': {'model': f'{S}{n}_height{k * 2}' if k < 8 else T} for k in range(1, 9)}}); put(f'models/item/{n}.json', {'parent': f'{S}{n}_height4'})
