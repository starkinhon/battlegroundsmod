"""python3 faz_blocos.py: the real things of the new places (Stark 2026-12-31: no more fences, bars and slabs playing tables, antennas and lamp posts).
Writes the models, blockstates, item models, names, loot tables and tags, the few pictures no block had yet, and CenaBlocks.java, which registers them.
A block: (kind, parts, pt, en, material, options). Kinds: livre (one way), lado (facing; the model looks north), eixo (axis; the model stands), junta (joins its
neighbours like a fence: parts = the middle, options['braco'] = the arm to the north), alto (two blocks tall, facing: parts = the lower half, options['cima'] = the
upper one; hinge=right is the same thing seen in a mirror, so two side by side are a pair of doors). A part: (from, to, texture, options)."""
import json, os, sys
import numpy as np
from PIL import Image
RAIZ = os.path.dirname(os.path.abspath(__file__)) + '/../../../'; NS = 'soulsbattlegrounds'; A = RAIZ + 'src/main/resources/assets/%s/' % NS; D = RAIZ + 'src/main/resources/data/'
sys.path.insert(0, RAIZ + 'tools/blocks')
from jjk_blocks import merge_lang, merge_tag, loot, write
C = {}


def c(a, b, t, **o): return (a, b, t, o)


def r(x, z, raio, y0, y1, t, **o):
    """something round: three boxes, one across the other"""
    return [c((x - a * raio, y0, z - p * raio), (x + a * raio, y1, z + p * raio), t, **o) for a, p in ((1, .45), (.45, 1), (.8, .8))]


def bloco(nome, tipo, partes, pt, en, mat='metal', **o):
    C[nome] = dict(tipo=tipo, partes=[q for p in partes for q in (p if isinstance(p, list) else [p])], pt=pt, en=en, mat=mat, **o)


P, PE, PC, CZ = '+poste_de_rua', '+metal_escuro', '+metal_claro', 'gray_concrete'
ABETO, CARV, CARVE, VERM = 'stripped_spruce_log', 'stripped_oak_log', 'stripped_dark_oak_log', '+madeira_vermelha'
# ---- metal of roofs and streets
bloco('mastro_de_metal', 'eixo', [c((6.5, 0, 6.5), (9.5, 16, 9.5), P)], 'Mastro de Metal', 'Metal Mast')
bloco('haste_de_metal', 'eixo', [c((7.25, 0, 7.25), (8.75, 16, 8.75), PC)], 'Haste de Metal', 'Metal Rod')
bloco('antena_de_tv', 'lado', [c((7.4, 0, 7.4), (8.6, 30, 8.6), PC), c((6, 0, 6), (10, 1.5, 10), PE), c((7.6, 27, -3), (8.4, 27.8, 19), PC), *[c((8 - w, 27.1, z), (8 + w, 27.7, z + .6), PC) for z, w in ((-2.6, 4), (1, 4.6), (4.6, 5.2), (11, 6), (15, 7), (18, 7.6))], c((1.5, 21, 7.6), (14.5, 21.8, 8.4), PC), *[c((x, 18.6, 7.7), (x + .6, 24.2, 8.3), PC) for x in (1.6, 4.6, 10.8, 13.8)]], 'Antena de TV', 'TV Antenna')
bloco('parabolica', 'lado', [*r(8, 9, 4, 0, 1.2, PE), c((7.2, 1, 8.2), (8.8, 8, 9.8), P), *[(a, b, t, dict(rot=('x', -22.5, (8, 8, 7)))) for a, b, t, _ in (c((3, 3.5, 6.5), (13, 13.5, 7.2), 'quartz_block_bottom'), c((1.5, 5.5, 5.8), (3, 11.5, 6.8), 'quartz_block_bottom'), c((13, 5.5, 5.8), (14.5, 11.5, 6.8), 'quartz_block_bottom'), c((5, 13.5, 5.8), (11, 15, 6.8), 'quartz_block_bottom'), c((5, 2, 5.8), (11, 3.5, 6.8), 'quartz_block_bottom'), c((7.7, 8.2, 1.4), (8.3, 8.8, 6.5), PC), c((7.1, 7.6, .4), (8.9, 9.4, 1.6), PE))]], 'Antena Parabólica', 'Satellite Dish')
bloco('ar_condicionado', 'lado', [c((1, 2, 5), (15, 14, 13), 'white_concrete', f=dict(north='ventilador')), c((2, 0, 5.5), (4, 2, 12.5), PE), c((12, 0, 5.5), (14, 2, 12.5), PE), c((15, 4, 10), (15.6, 6, 12), PE)], 'Ar Condicionado', 'Air Conditioner Unit')
for n, t, pt, en, mat in (('guarda_corpo_de_metal', P, 'Guarda-corpo de Metal', 'Metal Railing', 'metal'), ('guarda_corpo_branco', 'quartz_block_bottom', 'Guarda-corpo Branco', 'White Railing', 'pedra'), ('guarda_corpo_de_madeira', ABETO, 'Guarda-corpo de Madeira', 'Wooden Railing', 'madeira'), ('guarda_corpo_escuro', CARVE, 'Guarda-corpo de Madeira Escura', 'Dark Wooden Railing', 'madeira'), ('guarda_corpo_vermelho', VERM, 'Guarda-corpo Vermelho', 'Red Railing', 'madeira')):
    g = 1 if mat == 'metal' else 1.5; finial = [] if mat == 'metal' else [c((6, 16, 6), (10, 17.5, 10), t)]
    bloco(n, 'junta', [c((8 - g, 0, 8 - g), (8 + g, 16, 8 + g), t), *finial], pt, en, mat, braco=[c((8 - g, 13.5, 0), (8 + g, 15.2, 8 - g), t), c((7.4, 3, 0), (8.6, 4.2, 8 - g), t), *([c((7.5, 4.2, z), (8.5, 13.5, z + 1), t) for z in (1, 4)] if mat == 'metal' else [c((7.4, 8.2, 0), (8.6, 9.4, 8 - g), t)])])
bloco('alambrado', 'junta', [c((7.2, 0, 7.2), (8.8, 16, 8.8), P)], 'Alambrado', 'Chain-link Mesh', braco=[c((8, 0, 0), (8, 16, 7.2), 'alambrado', so=('east', 'west')), c((7.6, 15, 0), (8.4, 15.8, 7.2), P)])
for n, pt, en in (('azul', 'Azul', 'Blue'), ('laranja', 'Laranja', 'Orange'), ('verde', 'Verde', 'Green'), ('vermelho', 'Vermelho', 'Red')):
    bloco('toldo_de_loja_' + n, 'lado', [c((0, 15, -1), (16, 15.8, 16), '+toldo_' + n, rot=('x', -22.5, (8, 16, 16)), uvt=(0, 0, 16, 16)), c((0, 4.6, .2), (16, 9, .9), '+toldo_' + n), c((0, 8.6, .9), (.8, 9.4, 15), P), c((15.2, 8.6, .9), (16, 9.4, 15), P)], 'Toldo de Loja ' + pt, en + ' Shop Awning', 'pano', vazio=1)
for n, pt, en in (('azul', 'Azul', 'Blue'), ('laranja', 'Laranja', 'Orange'), ('verde', 'Verde', 'Green'), ('vermelho', 'Vermelha', 'Red')):
    bloco('lona_' + n, 'livre', [c((0, 0, 0), (16, .8, 16), '+toldo_' + n)], 'Lona ' + pt, en + ' Canvas', 'pano')
# ---- posts and lights of the street
for n, t, pt, en in (('poste_de_madeira', ABETO, 'Poste de Madeira', 'Wooden Post'), ('poste_de_madeira_escura', CARVE, 'Poste de Madeira Escura', 'Dark Wooden Post'), ('poste_vermelho', VERM, 'Poste Vermelho', 'Red Wooden Post')):
    bloco(n, 'eixo', [c((6, 0, 6), (10, 16, 10), t)], pt, en, 'madeira')
bloco('poste_com_braco', 'lado', [c((6, 0, 6), (10, 16, 10), P), c((6.5, 6.5, 0), (9.5, 9.5, 6), P), c((5.6, 5.4, 5.6), (10.4, 10.6, 10.4), PE)], 'Poste com Braço', 'Pole with Arm')
ISO = lambda x, y: [c((x - .9, y, 7.1), (x + .9, y + 1, 8.9), 'brown_terracotta'), c((x - .6, y + 1, 7.4), (x + .6, y + 2.6, 8.6), 'white_concrete')]
bloco('travessa_de_poste', 'lado', [c((6, 0, 6), (10, 16, 10), P), c((-7, 9, 7), (23, 11, 9), PE), c((-1, 3, 7.3), (17, 4.4, 8.7), PE), *[q for x in (-5.5, 1.5, 14.5, 21.5) for q in ISO(x, 11)]], 'Travessa de Poste', 'Utility Pole Crossarm')
bloco('transformador', 'lado', [c((6, 0, 6), (10, 16, 10), P), c((6.8, 12, 2), (9.2, 13.4, 6), PE), c((6.8, 4, 2), (9.2, 5.4, 6), PE), *r(8, -2, 4.6, 2, 14, PC), *r(8, -2, 5, 13.2, 14.4, PE), c((6, 14.4, -3), (7, 17, -2), 'brown_terracotta'), c((9, 14.4, -3), (10, 17, -2), 'brown_terracotta')], 'Transformador de Poste', 'Pole Transformer')
LENTE = 'letreiro_branco'; LADO4 = ('north', 'south', 'east', 'west')
bloco('luminaria_de_poste', 'lado', [c((6, 0, 6), (10, 9, 10), P), c((6.6, 9, 6.6), (9.4, 12, 9.4), PE), c((7.2, 11, -7), (8.8, 12.4, 9), P), c((5.4, 10.6, -15), (10.6, 13, -3), PE), c((6, 10, -14.4), (10, 10.6, -3.6), '+' + LENTE, luz=1)], 'Luminária de Poste', 'Street Light Arm', luz=15)
bloco('globo_de_rua', 'livre', [c((6, 0, 6), (10, 3, 10), P), c((5, 3, 5), (11, 4.2, 11), PE), c((4, 4.2, 4), (12, 12.6, 12), '+letreiro_branco', luz=1), c((4.6, 12.6, 4.6), (11.4, 14, 11.4), PE), c((7, 14, 7), (9, 15.6, 9), PE)], 'Globo de Rua', 'Street Globe Lamp', luz=15)
bloco('luz_de_teto', 'livre', [c((3, 14.5, 3), (13, 16, 13), PE), c((3.8, 13.3, 3.8), (12.2, 14.5, 12.2), '+letreiro_branco', luz=1)], 'Luz de Teto', 'Ceiling Light', luz=15)
bloco('pendente', 'livre', [c((7.7, 8, 7.7), (8.3, 16, 8.3), PE, so=LADO4), c((6, 7, 6), (10, 8.4, 10), PE), c((4.4, 5, 4.4), (11.6, 7, 11.6), PE), c((6.4, 4, 6.4), (9.6, 5.4, 9.6), 'ochre_froglight_side', luz=1)], 'Pendente', 'Hanging Lamp', luz=14)
# ---- furniture
bloco('mesa_de_bar', 'livre', [c((4, 0, 4), (12, 1, 12), PE), c((7.2, 1, 7.2), (8.8, 14.5, 8.8), PC), *r(8, 8, 7.4, 14.5, 16, 'dark_oak_planks')], 'Mesa de Bar', 'Bar Table', 'madeira')
bloco('mesa_redonda', 'livre', [c((4, 0, 4), (12, 1.4, 12), ABETO), c((6.6, 1.4, 6.6), (9.4, 14, 9.4), ABETO), *r(8, 8, 8, 14, 16, 'spruce_planks')], 'Mesa Redonda', 'Round Table', 'madeira')
for n, t, pt, en in (('banqueta', 'red_wool', 'Banqueta Vermelha', 'Red Stool'), ('banqueta_de_madeira', 'spruce_planks', 'Banqueta de Madeira', 'Wooden Stool')):
    leg = PC if 'wool' in t else ABETO; bloco(n, 'livre', [*[c((x, 0, z), (x + 1.4, 9, z + 1.4), leg) for x in (4, 10.6) for z in (4, 10.6)], c((4.4, 4, 4.4), (11.6, 4.9, 11.6), leg), *r(8, 8, 5, 9, 11, t)], pt, en, 'madeira')
bloco('banco_de_praca', 'lado', [*[c((0, 7, z), (16, 8.2, z + 2.4), 'spruce_planks') for z in (2.4, 5.4, 8.4)], *[c((0, y, 12), (16, y + 2.4, 13), 'spruce_planks') for y in (10, 13.4)], *[c((x, 0, 3), (x + 1.4, 7, 4.4), PE) for x in (2, 12.6)], *[c((x, 0, 11), (x + 1.4, 16, 12), PE) for x in (2, 12.6)], *[c((x, 5.8, 3), (x + 1.4, 7, 12), PE) for x in (2, 12.6)]], 'Banco de Praça', 'Park Bench', 'madeira', col=[((0, 0, 2), (16, 8.2, 13)), ((0, 8.2, 11.5), (16, 16, 13))])
for cor, pt, en in (('red', 'Vermelho', 'Red'), ('green', 'Verde', 'Green'), ('blue', 'Azul', 'Blue'), ('gray', 'Cinza', 'Gray')):
    w = cor + '_wool'; nm = {'red': 'vermelho', 'green': 'verde', 'blue': 'azul', 'gray': 'cinza'}[cor]
    bloco('sofa_' + nm, 'lado', [c((0, 1.5, 2), (16, 5, 15), cor + '_concrete'), c((.3, 5, 1.5), (15.7, 8.4, 12), w), c((0, 5, 12), (16, 16, 15.5), w), c((.5, 0, 3), (2.5, 1.5, 5), PE), c((13.5, 0, 3), (15.5, 1.5, 5), PE)], 'Sofá ' + pt, en + ' Sofa', 'pano', col=[((0, 0, 1.5), (16, 8.4, 16)), ((0, 8.4, 12), (16, 16, 16))])
bloco('mesa_de_escritorio', 'lado', [c((0, 14, 0), (16, 15.6, 16), 'quartz_block_bottom'), c((.4, 0, 1), (1.6, 14, 15), PC), c((14.4, 0, 1), (15.6, 14, 15), PC), c((1.6, 5, 1.4), (14.4, 14, 2), 'light_gray_concrete')], 'Mesa de Escritório', 'Office Desk')
bloco('computador', 'lado', [c((2, 3.5, 9), (14, 12, 10), 'black_concrete', f=dict(north='tela_de_computador')), c((7, .6, 9.4), (9, 3.5, 10.4), PE), c((5, 0, 8), (11, .6, 12), PE), c((3.5, 0, 2.5), (11, .7, 5.5), 'light_gray_concrete'), c((12, 0, 3), (13.4, .7, 5), PE)], 'Computador', 'Computer', luz=5, tela=1)
bloco('cadeira_de_escritorio', 'lado', [c((3, .6, 7.2), (13, 1.6, 8.8), PE), c((7.2, .6, 3), (8.8, 1.6, 13), PE), c((7.3, 1.6, 7.3), (8.7, 7, 8.7), PC), c((3.4, 7, 3.4), (12.6, 9, 12.6), 'gray_wool'), c((7, 8, 12.6), (9, 13, 13.4), PE), c((3.8, 11, 12), (12.2, 20, 13.2), 'gray_wool')], 'Cadeira de Escritório', 'Office Chair', col=[((3, 0, 3), (13, 9, 13)), ((3.8, 9, 12), (12.2, 16, 13.4))])
LADO4 = ('north', 'south', 'east', 'west')
ROUPA = ('red_wool', 'white_wool', 'light_blue_wool', 'yellow_wool', 'black_wool', 'pink_wool')
bloco('cabideiro', 'lado', [*[c((x, 0, 3), (x + 1, 1, 13), PE) for x in (.5, 14.5)], *[c((x, 1, 7.5), (x + 1, 22, 8.5), PC) for x in (.5, 14.5)], c((.5, 21.4, 7.5), (15.5, 22.4, 8.5), PC), *[c((2 + i * 2.1, 9 + (i * 5 % 3), 3.4), (3.3 + i * 2.1, 21.4, 12.6), t, so=LADO4) for i, t in enumerate(ROUPA)]], 'Arara de Roupas', 'Clothes Rack', 'pano')
bloco('varal', 'lado', [c((0, 14.4, 7.6), (16, 15.2, 8.4), 'bamboo_planks'), c((1, 5, 7.7), (6, 14.6, 8.3), 'white_wool'), c((7, 7, 7.7), (10.5, 14.6, 8.3), 'light_blue_wool'), c((11.4, 4, 7.7), (15, 14.6, 8.3), 'orange_wool')], 'Varal', 'Clothesline', 'pano', vazio=1)
for n, k, pt, en in (('prateleira_de_loja', 'mercadorias', 'Prateleira de Loja', 'Shop Shelf'), ('prateleira_de_loja_2', 'mercadorias_2', 'Prateleira de Loja Sortida', 'Mixed Shop Shelf')):
    bloco(n, 'lado', [c((0, 0, 5.5), (16, 16, 10.4), 'white_concrete', f=dict(north=k)), *[c((0, y, 3.2), (16, y + 1, 5.5), PC, so=('north', 'up', 'down', 'east', 'west')) for y in (0, 8)]], pt, en)
bloco('fliperama', 'lado', [c((1, 0, 3), (15, 10, 15), 'black_concrete'), c((1, 10, 5.5), (15, 30, 15), 'black_concrete'), c((1, 10, 0), (15, 12, 5.5), 'purple_concrete'), c((1, 0, 1.6), (15, 9, 3), 'blue_concrete'), c((2, 13.4, 5), (14, 24, 5.5), '+letreiro_ciano', f=dict(north='tela_de_fliperama'), luz=1), c((1, 26, 2.6), (15, 30, 5.5), '+letreiro_rosa', luz=1), c((.4, 0, 2), (1, 30, 15), 'magenta_concrete'), c((15, 0, 2), (15.6, 30, 15), 'magenta_concrete'), c((4, 12, 2), (4.8, 14, 2.8), PE), c((3.6, 14, 1.6), (5.2, 15.4, 3.2), 'red_concrete'), *[c((8 + i * 2, 12, 2 + i % 2), (9.2 + i * 2, 12.6, 3.2 + i % 2), t) for i, t in enumerate(('yellow_concrete', 'lime_concrete', 'red_concrete'))]], 'Fliperama', 'Arcade Cabinet', luz=10)
bloco('pia_de_cozinha', 'lado', [c((0, 0, 2), (16, 13, 16), 'light_gray_concrete'), c((0, 13, 1), (16, 14.4, 16), PC), c((7.3, 14.4, 13), (8.7, 18, 14.4), PC), c((7.3, 17, 8), (8.7, 18, 13), PC), c((3, 14.4, 5), (13, 14.6, 12), PE), c((1, 4, 1.6), (7.6, 12, 2), 'white_concrete'), c((8.4, 4, 1.6), (15, 12, 2), 'white_concrete')], 'Pia de Cozinha', 'Kitchen Sink')
bloco('alca_de_trem', 'lado', [c((0, 13, 7.5), (16, 14, 8.5), PC), *[q for x in (2.5, 8, 13.5) for q in (c((x - .3, 8, 7.7), (x + .3, 13, 8.3), 'white_wool'), c((x - 1.6, 4.4, 7.6), (x + 1.6, 5.2, 8.4), 'white_concrete'), c((x - 1.6, 5.2, 7.6), (x - .9, 8, 8.4), 'white_concrete'), c((x + .9, 5.2, 7.6), (x + 1.6, 8, 8.4), 'white_concrete'), c((x - 1.6, 7.4, 7.6), (x + 1.6, 8, 8.4), 'white_concrete'))]], 'Alças de Trem', 'Train Hand Straps', vazio=1)
# ---- wardrobes and the fridge (Stark 2027-01-01: no more trapdoors on planks playing a wardrobe)
for n, m, pt, en in (('carvalho', 'oak', 'Carvalho', 'Oak'), ('abeto', 'spruce', 'Abeto', 'Spruce'), ('betula', 'birch', 'Bétula', 'Birch'), ('carvalho_escuro', 'dark_oak', 'Carvalho Escuro', 'Dark Oak'), ('cerejeira', 'cherry', 'Cerejeira', 'Cherry')):
    T, Q = m + '_planks', 'stripped_%s_log' % m; lado = lambda y0, y1: [c((0, y0, 2.4), (1.4, y1, 16), Q), c((14.6, y0, 2.4), (16, y1, 16), Q)]; almofada = lambda y0, y1: [c((3.6, y0, 1.1), (12.4, y1, 1.5), T)]
    bloco('armario_de_' + n, 'alto', [c((0, 0, 3), (16, 1.6, 16), Q), *lado(1.6, 16), c((1.4, 1.6, 3), (14.6, 16, 16), T), c((.6, 2, 1.5), (15.4, 16, 3), Q), *almofada(4, 14), c((13.4, 13, .7), (14.4, 16, 1.5), 'gold_block')], 'Armário de ' + pt, en + ' Wardrobe', 'madeira',
          cima=[*lado(0, 14), c((1.4, 0, 3), (14.6, 14, 16), T), c((.6, 0, 1.5), (15.4, 13.6, 3), Q), *almofada(2, 11.6), c((13.4, 0, .7), (14.4, 3, 1.5), 'gold_block'), c((0, 14, 1), (16, 16, 16), Q)])
bloco('geladeira', 'alto', [c((1, 0, 3), (15, 1.4, 15), PE), c((.6, 1.4, 2.6), (15.4, 16, 16), 'white_concrete'), c((.6, 1.8, 1.2), (15.4, 16, 2.4), 'quartz_block_bottom'), c((12.8, 9, .4), (13.8, 16, 1.2), PC)], 'Geladeira', 'Fridge', 'metal',
      cima=[c((.6, 0, 2.6), (15.4, 15.6, 16), 'white_concrete'), c((.6, 0, 1.2), (15.4, 4, 2.4), 'quartz_block_bottom'), c((.6, 4.8, 1.2), (15.4, 15.4, 2.4), 'quartz_block_bottom'), c((12.8, 0, .4), (13.8, 3, 1.2), PC), c((12.8, 5.8, .4), (13.8, 11, 1.2), PC), c((3, 11, 1), (5, 13, 1.2), 'red_concrete'), c((5.6, 8.6, 1), (7.4, 10.4, 1.2), 'yellow_concrete')])
# ---- the old villages
bloco('chabudai', 'livre', [*[c((x, 0, z), (x + 1.6, 5, z + 1.6), CARVE) for x in (2, 12.4) for z in (2, 12.4)], c((.5, 5, .5), (15.5, 6.6, 15.5), 'dark_oak_planks'), c((9, 6.6, 4), (11, 8.6, 6), 'white_terracotta'), *r(5.6, 9, 2, 6.6, 9, 'light_blue_terracotta')], 'Chabudai', 'Chabudai Low Table', 'madeira')
for n, t, pt, en in (('zabuton_vermelho', 'red_wool', 'Zabuton Vermelho', 'Red Zabuton'), ('zabuton_azul', 'blue_wool', 'Zabuton Azul', 'Blue Zabuton'), ('zabuton_verde', 'green_wool', 'Zabuton Verde', 'Green Zabuton')):
    bloco(n, 'livre', [c((2, 0, 2), (14, 1.6, 14), t), c((3.4, 1.6, 3.4), (12.6, 2.2, 12.6), t), c((7.5, 2.2, 7.5), (8.5, 2.6, 8.5), 'yellow_wool')], pt, en, 'pano')
bloco('futon', 'lado', [c((.5, 0, 0), (15.5, 2, 31), 'white_wool'), c((.3, 2, 9), (15.7, 4, 31.2), 'light_blue_wool'), c((.3, 2.2, 7), (15.7, 4.2, 10.5), 'white_wool'), c((3, 2, 1), (13, 4.4, 6), 'white_wool')], 'Futon', 'Futon', 'pano')
for n, pt, en in (('noren_azul', 'Noren Azul', 'Blue Noren'), ('noren_vermelho', 'Noren Vermelho', 'Red Noren')):
    bloco(n, 'lado', [c((0, 14.6, 7.4), (16, 15.6, 8.6), CARVE), c((.2, 4, 7.8), (7.8, 14.8, 8.2), n, uv=(8, 0, 16, 11), uvs=(0, 0, 8, 11)), c((8.2, 4, 7.8), (15.8, 14.8, 8.2), n, uv=(0, 0, 8, 11), uvs=(8, 0, 16, 11))], pt, en, 'pano', vazio=1)
S1, S2 = 'stone', 'andesite'
bloco('toro_de_pedra', 'livre', [c((3, 0, 3), (13, 2.4, 13), S2), c((4.4, 2.4, 4.4), (11.6, 4, 11.6), S1), c((6, 4, 6), (10, 13, 10), S1), c((4, 13, 4), (12, 15, 12), S2), c((5.6, 15, 5.6), (10.4, 20, 10.4), 'ochre_froglight_side', luz=1), *[c((x, 15, z), (x + 1.2, 20, z + 1.2), S1) for x in (4.8, 10) for z in (4.8, 10)], c((1.6, 20, 1.6), (14.4, 21.6, 14.4), S2), c((3.4, 21.6, 3.4), (12.6, 23.4, 12.6), S1), c((5.4, 23.4, 5.4), (10.6, 25, 10.6), S2), c((7, 25, 7), (9, 28, 9), S1)], 'Tōrō de Pedra', 'Stone Lantern', 'pedra', luz=13)
FOGO = dict(luz=1, so=('north', 'south'), uv=(0, 0, 16, 16))
bloco('braseiro', 'livre', [*[c((x, 0, z), (x + 1.4, 9, z + 1.4), PE) for x in (3, 11.6) for z in (3, 11.6)], c((4, 3, 4), (12, 4, 12), PE), *r(8, 8, 6, 8, 9.4, PE), *r(8, 8, 7, 9.4, 12, PE), *r(8, 8, 5.6, 12, 12.8, 'magma', luz=1), c((1, 12, 8), (15, 27, 8), 'campfire_fire', rot=('y', 45, (8, 8, 8)), **FOGO), c((1, 12, 8), (15, 27, 8), 'campfire_fire', rot=('y', -45, (8, 8, 8)), **FOGO)], 'Braseiro', 'Brazier', luz=15)
bloco('tocheiro', 'livre', [c((7, 0, 7), (9, 13, 9), ABETO), c((6.4, 11, 6.4), (9.6, 16, 9.6), PE), c((3, 14, 8), (13, 26, 8), 'campfire_fire', rot=('y', 45, (8, 8, 8)), **FOGO), c((3, 14, 8), (13, 26, 8), 'campfire_fire', rot=('y', -45, (8, 8, 8)), **FOGO)], 'Tocheiro', 'Standing Torch', 'madeira', luz=14)
# ---- market and load
TAB = 'spruce_planks'
for n, t, pt, en in (('caixa_de_laranjas', 'orange_terracotta', 'Caixa de Laranjas', 'Crate of Oranges'), ('caixa_de_macas', 'red_concrete', 'Caixa de Maçãs', 'Crate of Apples'), ('caixa_de_verduras', 'lime_terracotta', 'Caixa de Verduras', 'Crate of Greens'), ('caixa_de_peixes', 'light_blue_terracotta', 'Caixa de Peixes', 'Crate of Fish')):
    fr = [c((2 + i * 3.1, 8, 2.2 + k * 3), (4.5 + i * 3.1, 9.6 + (i * 3 + k * 2) % 3 * .5, 4.6 + k * 3), t) for i in range(4) for k in range(4)]
    bloco(n, 'livre', [c((1, 0, 1), (15, 1, 15), TAB), c((1, 1, 1), (15, 9, 2), TAB), c((1, 1, 14), (15, 9, 15), TAB), c((1, 1, 2), (2, 9, 14), TAB), c((14, 1, 2), (15, 9, 14), TAB), c((2, 6, 2), (14, 8, 14), t), *fr], pt, en, 'madeira')
bloco('caixote', 'livre', [c((.8, .8, .8), (15.2, 15.2, 15.2), TAB), *[c((x, 0, z), (x + 2, 16, z + 2), ABETO) for x in (0, 14) for z in (0, 14)], *[c((2, y, z), (14, y + 2, z + 1.4), ABETO) for y in (0, 14) for z in (0, 14.6)], *[c((x, y, 2), (x + 1.4, y + 2, 14), ABETO) for y in (0, 14) for x in (0, 14.6)]], 'Caixote', 'Wooden Crate', 'madeira')
bloco('sacos_de_arroz', 'livre', [c((1, 0, 1), (8, 6, 15), 'hay_block_side'), c((8.4, 0, 1), (15.4, 6, 15), 'hay_block_side'), c((3, 6, 2), (13, 11.5, 9), 'hay_block_side'), c((2.6, 2.4, .8), (3.4, 3.4, 15.2), 'brown_wool')], 'Sacos de Arroz', 'Rice Bales', 'pano')
bloco('lixeira', 'livre', [*r(8, 8, 5, 0, 13, '+veneziana'), *r(8, 8, 5.6, 13, 14.4, PC), c((6, 14.4, 6), (10, 14.8, 10), 'black_concrete')], 'Lixeira', 'Street Bin')
bloco('caixa_de_correio', 'lado', [c((7, 0, 7), (9, 7, 9), PE), c((5, 0, 5), (11, 1, 11), PE), c((3, 7, 4), (13, 21, 12), 'red_concrete'), c((2.6, 21, 3.6), (13.4, 22.2, 12.4), 'red_concrete'), c((4.4, 17, 3.7), (11.6, 18.6, 4), 'black_concrete'), c((5, 10, 3.8), (11, 14, 4), 'white_concrete')], 'Caixa de Correio', 'Japanese Mailbox')

# ---- the mission places of Naruto
TRO, FIO, PAPEL = 'spruce_log', 'hay_block_side', '+papel_dobrado'
bloco('poste_de_treino', 'eixo', [*r(8, 8, 6.4, 0, 16, 'stripped_oak_log')], 'Poste de Treino', 'Training Post', 'madeira')
bloco('poste_de_treino_com_corda', 'eixo', [*r(8, 8, 6.4, 0, 16, 'stripped_oak_log'), *[q for y in (1.5, 5, 8.5, 12) for q in r(8, 8, 7.1, y, y + 2.4, FIO)]], 'Poste de Treino com Corda', 'Roped Training Post', 'madeira')
bloco('tronco_fino', 'eixo', [*r(8, 8, 4.4, 0, 16, TRO)], 'Tronco Fino', 'Thin Log', 'madeira')
bloco('cruz_de_tronco', 'lado', [*r(8, 8, 4.4, 0, 16, TRO), c((0, 5, 4.6), (16, 11, 11.4), TRO), c((0, 4.2, 5.6), (16, 11.8, 10.4), TRO), c((2.9, 3.4, 2.9), (13.1, 5, 13.1), FIO), c((2.9, 11.2, 2.9), (13.1, 12.8, 13.1), FIO), c((5, 2.4, 2.4), (7.6, 13.4, 13.6), FIO), c((8.8, 2.4, 2.4), (11.4, 13.4, 13.6), FIO)], 'Cruz de Tronco', 'Log Cross Joint', 'madeira')
for n, pano, cab, pt, en in (('marionete_pendurada', 'brown_wool', 'black_wool', 'Marionete Pendurada', 'Hanging Puppet'), ('marionete_pendurada_clara', 'white_terracotta', 'red_terracotta', 'Marionete Clara Pendurada', 'Pale Hanging Puppet'), ('marionete_pendurada_escura', 'black_wool', 'brown_wool', 'Marionete Escura Pendurada', 'Dark Hanging Puppet')):
    M1 = 'stripped_birch_log'; bloco(n, 'lado', [*[c((x, 9, 7.8), (x + .4, 16, 8.2), 'white_wool', so=('north', 'south', 'east', 'west')) for x in (1.6, 7.8, 14)], c((5, 3, 5), (11, 9, 11), M1), c((4.5, 6.4, 5.6), (11.5, 9.7, 11.6), cab), c((4.5, 1, 8.4), (11.5, 6.4, 11.6), cab), c((6.8, 1.6, 6.8), (9.2, 3, 9.2), PE), c((3.4, -8, 5), (12.6, 1.6, 11), pano), c((2.6, -14.6, 4.2), (13.4, -8, 11.8), pano), c((.4, -2, 6.4), (3.2, 1.4, 9.6), M1), c((.8, -7.4, 6.8), (2.8, -2.6, 9.2), M1), c((.4, -9.4, 6.2), (3.2, -7.4, 9.8), PE), c((12.8, -2, 6.4), (15.6, 1.4, 9.6), M1), c((13.2, .8, 6.8), (15.2, 9, 9.2), M1), c((5, -16, 6.4), (7, -14.6, 9.2), M1), c((9, -16, 6.4), (11, -14.6, 9.2), M1)], pt, en, 'madeira', vazio=1)
bloco('pecas_de_marionete', 'lado', [c((1, 0, 2), (4, 3, 9), 'stripped_birch_log'), c((1.4, .4, 9.4), (3.6, 2.6, 15), 'stripped_birch_log'), c((6, 0, 9), (12, 6, 15), 'stripped_birch_log'), c((5.6, 4, 9.6), (12.4, 6.6, 15.4), 'brown_wool'), c((7, 0, 2), (9, 1, 7), PC), c((10, 0, 1.4), (11, 1, 7.4), PC), c((12.6, 0, 3), (15, 2.4, 7), 'red_terracotta')], 'Peças de Marionete', 'Puppet Parts', 'madeira', vazio=1)
RL = ('white_terracotta', 'red_terracotta', 'white_wool', 'green_terracotta', 'yellow_terracotta', 'blue_terracotta')
bloco('estante_de_pergaminhos', 'lado', [c((0, 0, 14), (16, 16, 16), 'dark_oak_planks'), *[c((x, 0, 4), (x + 1, 16, 14), 'dark_oak_planks') for x in (0, 15)], *[c((1, y, 4), (15, y + 1, 14), 'dark_oak_planks') for y in (0, 5, 10.2, 15)], *[q for j, y in enumerate((1, 6, 11.2)) for i in range(4) if (i * 3 + j * 2) % 7 != 5 for q in (c((1.6 + i * 3.3, y, 5), (4.2 + i * 3.3, y + 2.6, 14), RL[(i * 5 + j * 2) % 6]), c((2.4 + i * 3.3, y + .8, 4.2), (3.4 + i * 3.3, y + 1.8, 5), 'stripped_dark_oak_log'))]], 'Estante de Pergaminhos', 'Scroll Shelf', 'madeira')
bloco('pergaminho_aberto', 'lado', [c((3, .1, 2.6), (13, .4, 13.4), 'white_terracotta'), c((1.6, 0, 1), (14.4, 2, 3), 'red_terracotta'), c((1.6, 0, 13), (14.4, 2, 15), 'red_terracotta'), c((5, .4, 4), (6, .6, 12), 'black_wool', so=('up',)), c((7.5, .4, 4), (8.5, .6, 10), 'black_wool', so=('up',)), c((10, .4, 4), (11, .6, 11), 'black_wool', so=('up',))], 'Pergaminho Aberto', 'Open Scroll', 'pano', vazio=1)
OVO = lambda x, z, k: [*r(x, z, 2.9 * k, 0, 1.4 * k, 'calcite'), *r(x, z, 3.5 * k, 1.4 * k, 5.4 * k, 'calcite'), *r(x, z, 2.6 * k, 5.4 * k, 7.6 * k, 'calcite'), *r(x, z, 1.4 * k, 7.6 * k, 8.8 * k, 'calcite')]
bloco('ovos_de_cobra', 'livre', [*OVO(4.4, 5, 1), *OVO(11.6, 4.4, .9), *OVO(8.4, 11, 1.15)], 'Ovos de Cobra', 'Snake Eggs', 'pedra')
bloco('ovo_de_cobra_grande', 'livre', [*r(8, 8, 5.4, 0, 3, 'calcite'), *r(8, 8, 7, 3, 12, 'calcite'), *r(8, 8, 5.6, 12, 16, 'calcite'), *r(8, 8, 3.4, 16, 18.6, 'calcite')], 'Ovo de Cobra Grande', 'Large Snake Egg', 'pedra')
bloco('flor_de_papel', 'livre', [c((7.3, 0, 7.3), (8.7, 4, 8.7), 'white_wool'), *[c((8 - w, y, 8 - .4 * 1), (8 + w, y + h, 8 + .4), PAPEL, rot=('y', a, (8, 8, 8))) for a in (0, 45, -45) for w, y, h in ((6.6, 3, 4.4),)], c((7.6, 3, 1.4), (8.4, 7.4, 14.6), PAPEL), *[c((4.6, 6, z), (11.4, 11, z + .8), PAPEL, rot=('x', g, (8, 6, 8))) for z, g in ((4.2, -22.5), (11, 22.5))], *[c((x, 6, 4.6), (x + .8, 11, 11.4), PAPEL, rot=('z', g, (8, 6, 8))) for x, g in ((4.2, 22.5), (11, -22.5))], c((6.4, 6, 6.4), (9.6, 10.4, 9.6), PAPEL, rot=('y', 45, (8, 8, 8)))], 'Flor de Papel', 'Paper Flower', 'pano', vazio=1)
bloco('folhas_de_papel', 'livre', [c((1, .1, 2), (7, .5, 8), PAPEL, rot=('y', 22.5, (4, 0, 5))), c((8.4, .15, 7), (14.4, .55, 13), PAPEL, rot=('y', -22.5, (11, 0, 10))), c((3, .2, 10), (7, .6, 14), PAPEL, rot=('y', 45, (5, 0, 12))), c((10, .2, 1), (14, .6, 5), PAPEL)], 'Folhas de Papel', 'Paper Sheets', 'pano', vazio=1)
bloco('incenso', 'livre', [*r(8, 8, 4, 0, 3.6, 'cut_copper'), *r(8, 8, 3.2, 3.6, 4, 'light_gray_concrete_powder'), *[c((x, 4, z), (x + .5, h, z + .5), 'red_terracotta') for x, z, h in ((7, 7, 10.4), (8.6, 8.4, 11.4), (7.4, 9, 9.6))], *[c((x, h, z), (x + .5, h + .7, z + .5), 'magma', luz=1) for x, z, h in ((7, 7, 10.4), (8.6, 8.4, 11.4), (7.4, 9, 9.6))]], 'Incenso', 'Incense Bowl', 'metal', luz=3)
bloco('garrafa_de_saque', 'livre', [*r(5.6, 8, 2.6, 0, 6, 'white_terracotta'), *r(5.6, 8, 1.5, 6, 8.6, 'white_terracotta'), *r(5.6, 8, 2, 8.6, 9.4, 'blue_terracotta'), *r(11.4, 9, 1.8, 0, 2, 'white_terracotta'), *r(11, 4.6, 1.8, 0, 2, 'white_terracotta')], 'Garrafa de Saquê', 'Sake Bottle and Cups', 'pedra')
bloco('kunai_fincada', 'lado', [c((7.4, 0, 7.4), (8.6, 4, 8.6), PE, rot=('x', 22.5, (8, 0, 8))), c((6.6, 1.4, 7.6), (9.4, 3.6, 8.4), PE, rot=('x', 22.5, (8, 0, 8))), c((7.5, 4, 7.5), (8.5, 8.4, 8.5), 'white_wool', rot=('x', 22.5, (8, 0, 8))), c((6.8, 8.4, 7.6), (9.2, 10.8, 8.4), PE, rot=('x', 22.5, (8, 0, 8)))], 'Kunai Fincada', 'Stuck Kunai', 'metal', vazio=1)
bloco('papel_dobrado_cheio', 'livre', [c((0, 0, 0), (16, 16, 16), PAPEL)], 'Papel Dobrado', 'Folded Paper', 'pano')
bloco('pele_de_cobra', 'livre', [c((0, 0, 0), (16, 16, 16), '+pele_de_cobra_troca')], 'Pele de Cobra', 'Shed Snake Skin', 'pano')

# ---- writing
MAT = dict(metal=('METAL', 'METAL', 'pickaxe', 1.5), madeira=('WOOD', 'WOOD', 'axe', 1.5), pedra=('STONE', 'STONE', 'pickaxe', 1.5), pano=('WOOL', 'WOOL', None, .6)); LADOS = ('north', 'south', 'east', 'west', 'up', 'down'); MINHAS = {}


def tex(t):
    if t in MINHAS or t in C: return NS + ':block/' + t
    return NS + ':block/' + t[1:] if t[0] == '+' else 'minecraft:block/' + t


def faixa(a, b):
    s = min(16, abs(b - a)); i = a % 16
    if i + s > 16: i = 16 - s
    return round(i, 2), round(i + s, 2)


def uv(f, a, b):
    x, y, z = (faixa(a[i], b[i]) for i in range(3)); v = (round(16 - y[1], 2), round(16 - y[0], 2)); u = z if f in ('east', 'west') else x
    return [x[0], z[0], x[1], z[1]] if f in ('up', 'down') else [u[0], v[0], u[1], v[1]]


def elemento(p, nomes):
    a, b, t, o = p; a, b = [round(min(q), 3) for q in zip(a, b)], [round(max(q), 3) for q in zip(a, b)]; fs = {}
    for f in o.get('so', LADOS):
        k = o.get('f', {}).get(f, t); nomes.setdefault(k, 't%d' % len(nomes)); fs[f] = {'uv': [0, 0, 16, 16] if f in o.get('f', {}) else list(o['uvs'] if f == 'south' and 'uvs' in o else o['uv']) if 'uv' in o and f in ('north', 'south') else list(o['uvt']) if 'uvt' in o and f in ('up', 'down') else uv(f, a, b), 'texture': '#' + nomes[k]}
        if f == 'down' and a[1] == 0 and 'rot' not in o: fs[f]['cullface'] = 'down'
    e = {'from': a, 'to': b, 'faces': fs}
    if 'rot' in o: e['rotation'] = dict(axis=o['rot'][0], angle=o['rot'][1], origin=list(o['rot'][2]))
    if o.get('luz'): e.update(shade=False, neoforge_data=dict(block_light=15, sky_light=15, ambient_occlusion=False))
    return e


def tapadas(es):
    """the faces nobody can see: glued to another box, or inside one"""
    E = {'west': (0, 0), 'east': (0, 1), 'down': (1, 0), 'up': (1, 1), 'north': (2, 0), 'south': (2, 1)}
    for e in es:
        if 'rotation' in e: continue
        for f in list(e['faces']):
            k, l = E[f]; v = (e['from'], e['to'])[l][k]; o = [i for i in range(3) if i != k]
            if any(q is not e and 'rotation' not in q and len(q['faces']) > 3 and (q['from'][k] < v <= q['to'][k] and q['to'][k] != v or l and q['from'][k] == v or not l and q['to'][k] == v or not l and q['from'][k] < v < q['to'][k]) and all(q['from'][i] <= e['from'][i] and q['to'][i] >= e['to'][i] for i in o) for q in es): del e['faces'][f]
    return [e for e in es if e['faces']]


def modelo(partes):
    nomes = {}; es = tapadas([elemento(p, nomes) for p in partes]); alto = max(e['to'][1] for e in es); largo = max(max(e['to'][0], e['to'][2]) - min(e['from'][0], e['from'][2], 0) for e in es); m = {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'particle': tex(next(iter(nomes))), **{v: tex(k) for k, v in nomes.items()}}, 'elements': es}
    k = 16 / max(16, alto, largo)
    if k < .85: m['display'] = {'gui': {'rotation': [30, 225, 0], 'translation': [0, -3.2 * (alto / 16 - 1) if alto > 18 else 0, 0], 'scale': [round(.66 * k, 3)] * 3}}
    return m


def imagem(n, a): MINHAS[n] = Image.fromarray(a.astype(np.uint8), 'RGBA')


def imagens():
    g = np.random.default_rng(5); y, x = np.mgrid[:16, :16]
    a = np.zeros((16, 16, 4)); k = ((x + y) % 4 == 0) | ((x - y) % 4 == 0); a[k] = (150, 156, 160, 255); a[k & ((x + y) % 8 == 0)] = (118, 124, 130, 255); imagem('alambrado', a)
    a = np.zeros((16, 16, 4)); a[...] = (226, 228, 228, 255); d = np.hypot(x - 7.5, y - 7.5); a[d < 7] = (58, 62, 68, 255); a[(d < 6.6) & ((np.arctan2(y - 7.5, x - 7.5) * 6 / np.pi + d * .25) % 2 < 1)] = (104, 110, 118, 255); a[d < 1.6] = (160, 164, 168, 255); a[(np.abs(d - 4.2) < .5)] = (150, 156, 162, 255); imagem('ventilador', a)
    a = np.zeros((16, 16, 4)); a[...] = (20, 24, 34, 255); a[1:15, 1:15] = (36, 70, 120, 255); a[2:4, 2:14] = (210, 222, 236, 255); a[5:13, 2:9] = (232, 238, 244, 255); a[6:12:2, 3:8] = (110, 130, 160, 255); a[5:9, 10:14] = (244, 168, 60, 255); a[10:13, 10:14] = (90, 200, 150, 255); imagem('tela_de_computador', a)
    a = np.zeros((16, 16, 4)); a[...] = (14, 12, 34, 255); a[g.random((16, 16)) < .09] = (230, 230, 255, 255); inv = ['..#..#..', '.######.', '##.##.##', '########', '#.####.#', '..#..#..']
    for oy, ox, cor in ((1, 4, (90, 240, 150)),):
        for j, l in enumerate(inv):
            for i, q in enumerate(l):
                if q == '#': a[oy + j, ox + i] = (*cor, 255)
    a[9:11, 7:9] = (255, 220, 80, 255); a[13, 5:11] = a[12, 7:9] = (255, 90, 160, 255); imagem('tela_de_fliperama', a)
    V = [(200, 52, 48), (236, 190, 60), (96, 180, 80), (70, 140, 214), (232, 120, 40), (238, 238, 232), (170, 80, 180), (52, 70, 150)]
    for n in ('mercadorias', 'mercadorias_2'): # two boards of tins, boxes and bottles
        a = np.zeros((16, 16, 4)); a[...] = (46, 50, 58, 255); s = len(n)
        for base in (7, 15):
            i = 0; s += 3
            while i < 16:
                w = (2, 3, 2, 1)[(i + s) % 4]; h = (6, 4, 5)[(i * 5 + s) % 3]; cor = np.array(V[(i * 3 + s) % 8]); a[base - h:base, i:i + w, :3] = cor; a[base - h, i:i + w, :3] = cor * .75 + 50; a[base - h // 2, i:i + w, :3] = cor * .5 + 120; a[base - h:base, min(15, i + w - 1), :3] *= .8; i += w
            a[base, :] = (150, 156, 160, 255)
        imagem(n, a)
    for n, cor in (('noren_azul', (34, 52, 110)), ('noren_vermelho', (172, 34, 32))):
        a = np.zeros((16, 16, 4)); a[..., 3] = 255; a[..., :3] = np.array(cor) * (1 - .1 * ((x % 4) == 3))[..., None] + g.normal(0, 3, (16, 16, 1)); d = np.hypot(x - 7.5, y - 5.5); a[(d < 4.4) & (d > 2.8), :3] = (236, 232, 220); a[d < 1.5, :3] = (236, 232, 220); a[10, :, :3] = (236, 232, 220); imagem(n, a.clip(0, 255))

    a = np.zeros((16, 16, 4)); a[..., 3] = 255; k = np.where(x > y, 236, 222) + np.where((x + y) == 15, -16, 0) + np.where(x == y, -22, 0); a[..., :3] = (k[..., None] * np.array((1, .995, .975)) + g.normal(0, 1.6, (16, 16, 1))); imagem('papel_dobrado', a.clip(0, 255))
    a = np.zeros((16, 16, 4)); a[..., 3] = 255; u = (x + (y // 4 % 2) * 4) % 8 - 3.5; v = y % 4; e = np.abs(u) * .9 + v; k = np.where(e > 4.2, 172, np.where(v == 0, 226, 208)) + g.normal(0, 4, (16, 16)); a[..., :3] = k[..., None] * np.array((1, .97, .84)); imagem('pele_de_cobra_troca', a.clip(0, 255))


def caixas(b, chave='partes'):
    if b.get('col') and chave == 'partes': l = b['col']
    else: q = [p for p in b[chave]]; l = [([min(min(p[0][i], p[1][i]) for p in q) for i in range(3)], [max(max(p[0][i], p[1][i]) for p in q) for i in range(3)])]
    o = []
    for a, z in l:
        a, z = [max(0, min(15, v)) for v in a], [max(1, min(16, v)) for v in z]; o.append('Block.box(%s)' % ', '.join('%g' % round(v, 2) for v in (*a, *z)))
    return o[0] if len(o) == 1 else 'Shapes.or(%s)' % ', '.join(o)


def saque(n, b):
    l = loot(n)
    if b['tipo'] == 'alto': l['pools'][0]['entries'][0]['conditions'] = [{'condition': 'minecraft:block_state_property', 'block': NS + ':' + n, 'properties': {'half': 'lower'}}]
    return l


def grava():
    imagens(); pt, en, tags, java = {}, {}, {}, []
    for n, i in MINHAS.items(): i.save(A + 'textures/block/%s.png' % n, optimize=True)
    for n, b in C.items():
        M = NS + ':block/' + n; write(A + 'models/block/%s.json' % n, modelo(b['partes'])); it = M
        if b['tipo'] == 'livre': bs = {'variants': {'': {'model': M}}}
        elif b['tipo'] == 'lado': bs = {'variants': {'facing=' + f: {'model': M, **({'y': k} if k else {})} for f, k in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}}
        elif b['tipo'] == 'eixo': bs = {'variants': {'axis=y': {'model': M}, 'axis=x': {'model': M, 'x': 90, 'y': 90}, 'axis=z': {'model': M, 'x': 90}}}
        elif b['tipo'] == 'alto':
            esp = lambda ps: [((16 - p[1][0], *p[0][1:]), (16 - p[0][0], *p[1][1:]), p[2], p[3]) for p in ps]; sobe = lambda ps: [((p[0][0], p[0][1] + 16, p[0][2]), (p[1][0], p[1][1] + 16, p[1][2]), p[2], p[3]) for p in ps]
            for k, q in (('', b['partes']), ('_cima', b['cima']), ('_espelho', esp(b['partes'])), ('_cima_espelho', esp(b['cima']))): write(A + 'models/block/%s%s.json' % (n, k), modelo(q))
            bs = {'variants': {'facing=%s,half=%s,hinge=%s' % (f, h, l): {'model': M + ('_cima' if h == 'upper' else '') + ('_espelho' if l == 'right' else ''), **({'y': k} if k else {})} for f, k in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for h in ('lower', 'upper') for l in ('left', 'right')}}
            write(A + 'models/block/%s_item.json' % n, modelo(b['partes'] + sobe(b['cima']))); it = M + '_item'
        else:
            write(A + 'models/block/%s_braco.json' % n, modelo(b['braco'])); bs = {'multipart': [{'apply': {'model': M}}] + [{'when': {f: 'true'}, 'apply': {'model': M + '_braco', **({'y': k} if k else {})}} for f, k in (('north', 0), ('east', 90), ('south', 180), ('west', 270))]}
            vira = [(tuple(16 - p[j][i] if i != 1 else p[j][i] for i in range(3)) for j in (0, 1)) for p in b['braco']]; outro = [(*map(tuple, q), p[2], p[3]) for q, p in zip(vira, b['braco'])]; write(A + 'models/block/%s_item.json' % n, modelo(b['partes'] + b['braco'] + outro)); it = M + '_item'
        write(A + 'blockstates/%s.json' % n, bs); write(A + 'models/item/%s.json' % n, {'parent': it}); write(D + NS + '/loot_table/blocks/%s.json' % n, json.dumps(saque(n, b), indent=2) + '\n')
        cor, som, ferr, forca = MAT[b['mat']]; pt['block.%s.%s' % (NS, n)] = b['pt']; en['block.%s.%s' % (NS, n)] = b['en']
        if ferr: tags.setdefault(ferr, []).append(NS + ':' + n)
        java.append('        %s("%s", MapColor.%s, SoundType.%s, %gf, %d, %s, %s%s);' % (b['tipo'], n, cor, som, forca, b.get('luz', 0), 'false' if b.get('vazio') else 'true', caixas(b), ', ' + caixas(b, 'braco') if b['tipo'] == 'junta' else ', ' + caixas(b, 'cima') if b['tipo'] == 'alto' else ''))
    merge_lang(A + 'lang/pt_br.json', pt); merge_lang(A + 'lang/en_us.json', en)
    for t, l in tags.items(): merge_tag(D + 'minecraft/tags/block/mineable/%s.json' % t, l)
    f = RAIZ + 'src/main/java/com/starkinhon/battlegroundsmod/CenaBlocks.java'; s = open(f).read(); i, j = s.index('// >>> faz_blocos.py'), s.index('        // <<< faz_blocos.py'); i = s.index('\n', i) + 1; open(f, 'w').write(s[:i] + '\n'.join(java) + '\n' + s[j:]); print(len(C), 'blocos,', len(MINHAS), 'imagens')


if __name__ == '__main__':
    grava()
    # two faces never share a plane (the build checks it): the smaller box grows a thousandth of a pixel
    import subprocess
    subprocess.run([sys.executable, RAIZ + 'tools/zfight/zfight.py', '--corrigir'], check=True, stdout=subprocess.DEVNULL)
