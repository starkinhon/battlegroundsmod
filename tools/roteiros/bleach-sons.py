#!/usr/bin/env python3
"""Escreve bleach-sons.txt: todos os golpes do Byakuya e da Rukia, um por vez, com a marca SOM antes de cada um.

Com nomes (byakuya_gokei rukia_bankai ...), escreve so esses em run/soulsdev/roteiros/bleach-alguns.txt."""
import os
import sys

G = [  # alma, [(marca, comandos do golpe, espera depois, distancia do alvo)]; 'apanha' e em survival e 'dano' e um golpe que vem de frente, 'grupo' sao quatro alvos; 'muro' troca o alvo por um muro; 'mira' refaz a mira
    ('byakuya', [('senbon grupo', 'z 70', 90, 9), ('senbon_toque', 'z 2', 110, 9), ('gokei', 'x 60', 100, 9), ('gokei_toque', 'x 2', 90, 9), ('senka', 'c 2', 90, 9),
                 ('byakurai', 'b 2', 80, 12), ('danku apanha', 'b 14;24;dano;20;dano', 100, 9), ('bankai grupo', 'v 2;110;mira;v 2;110;mira;s v 2', 260, 7)]),
    ('rukia', [('tsukishiro grupo', 'z 2', 130, 7), ('hakuren grupo', 'x 2', 140, 6), ('shirafune', 'c 2', 120, 8), ('shirafune_muro muro', 'c 2', 110, 14),
               ('rikujokoro', 'b 2', 110, 9), ('soren grupo', 'b 14', 120, 12), ('bankai grupo', 'v 2', 330, 5)]),
]

ARMA = {'byakuya': 'senbonzakura', 'rukia': 'sode_no_shirayuki'}
L = ['# Bleach: os sons de todos os golpes do Byakuya e da Rukia. Gerado por bleach-sons.py. Mesmo jeito de gravar do gojo-sons.',
     '# A primeira cena de cada alma so aquece.', '/devc fechar', '/devc janela 426 240', '/dev preparar', '/gamemode creative',
     '/gamerule soulsBlockDestruction true', '/gamerule sendCommandFeedback false', '/soul semcooldown true', '/effect give @s minecraft:resistance infinite 4 true', '']


def golpe(cmd):
    out = []
    for p in cmd.split(';'):
        if p.isdigit():
            out.append(f'espera {p}')
            continue
        if p == 'dano':
            out.append('/damage @s 2 minecraft:arrow at ~ ~1 ~8')
            continue
        if p == 'mira':
            out += ['/devc mirar', 'espera 3']
            continue
        if p.startswith('s '):
            p = p[2:]
            out += [f'/devc tecla shift {int(p.split()[1]) + 6}', 'espera 3']
        out.append(f'/devc tecla {p}')
    return out


so = sys.argv[1:]
x = 60000
for alma, golpes in G:
    golpes = [g for g in golpes if not so or f'{alma}_{g[0].split()[0]}' in so]
    if not golpes:
        continue
    L += [f'/soul escolher {alma}', 'espera 40']
    if alma in ARMA:
        L.append(f'/item replace entity @s weapon.mainhand with soulsbattlegrounds:{ARMA[alma]}')
    for nome, cmd, espera, dist in [('aquece', golpes[0][1], 100, 9)] + golpes:
        nome, _, tipo = nome.partition(' ')
        apanha = tipo == 'apanha'
        x += 300
        segura = sum(int(p.split()[-1]) for p in cmd.split(';') if p[-1].isdigit())
        L += [f'/tp @s {x} -60 0 0 0', '/kill @e[type=!player]', 'espera 30'] + ([f'/fill {x - 3} -60 {dist} {x + 3} -55 {dist} minecraft:stone'] if tipo == 'muro' else []) + [
              f'/summon husk {x + dx} -60 {dist + dz} {{PersistenceRequired:1b,NoAI:1b,Tags:["alvo"],attributes:[{{id:"minecraft:generic.max_health",base:1000}}],Health:1000f}}'
              for dx, dz in ([(0, 0), (-3, 1), (3, 1), (1, 4)] if tipo == 'grupo' else [] if tipo == 'muro' else [(0, 0)])] + [
              '/gamemode ' + ('survival' if apanha else 'creative'), '/soul carregar', 'espera 25'] + ([] if tipo == 'muro' else ['/devc mirar', 'espera 4']) + [f'/devc marca SOM {alma}_{nome}'] + golpe(cmd) + [f'espera {segura + espera}', '']
L += ['/devc marca SOM fim', 'espera 20', '/devc sair']
aqui = os.path.dirname(os.path.abspath(__file__))
saida = os.path.join(aqui, '../../run/soulsdev/roteiros/bleach-alguns.txt' if so else 'bleach-sons.txt')
os.makedirs(os.path.dirname(saida), exist_ok=True)
open(saida, 'w').write('\n'.join(L) + '\n')
print(sum(int(l.split()[1]) for l in L if l.startswith('espera')) / 20, 's')
