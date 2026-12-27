#!/usr/bin/env python3
"""Escreve jujutsu-sons.txt: todos os golpes das sete SubAlmas de Jujutsu, um por vez, com a marca SOM antes de cada um.

Com nomes (itadori_teia todo_flash ...), escreve so esses em run/soulsdev/roteiros/jujutsu-alguns.txt."""
import os
import sys

G = [  # alma, [(marca, comandos do golpe, espera depois, distancia do alvo)]; 'brigao' bate de verdade, 'grupo' sao quatro alvos; 'olha N' inclina a mira, 'mira' refaz, 'pedra' cola numa pedra do Todo
    ('itadori', [('punho', 'z 2;12' + ';ataque 2;13' * 4 + ';10;z 2', 170, 2), ('teia', 'x 2', 120, 3), ('corte', 'c 2', 90, 12), ('clivar', 'c 30', 110, 9), ('sangue', 'v 2', 100, 12),
                 ('convergencia', 'v 44', 130, 12), ('alma', 'b 2;40;c 2', 130, 9), ('escama', 's z 2', 90, 8), ('dominio grupo', 's v 2;130' + ';mira;c 2;45' * 5, 560, 7)]),
    ('nanami', [('medir', 'z 2;24;z 2', 100, 7), ('colapso_frente', 'olha 30;x 2', 120, 6), ('colapso_volta', 'x 2', 120, 5), ('lamina', 'c 2', 110, 3),
                ('hora grupo', 'v 2', 230, 6), ('contra brigao', 'b 2;26;b 2;26;b 2;26;b 2', 90, 4)]),
    ('choso', [('sangue', 'z 44', 130, 12), ('nova', 'x 2;70;x 2', 120, 3), ('laco', 'c 2;30;c 2', 110, 8), ('maximo grupo', 'v 2', 230, 10), ('meteoro', 'b 2', 120, 9)]),
    ('todo', [('troca', 'z 2', 70, 9), ('segura grupo', 'z 24', 80, 9), ('quebra', 'x 2', 130, 6), ('falsa', 'c 2', 80, 4), ('salto', 's x 2', 130, 14),
              ('trocado', 'x 2;60;s z 2', 130, 9), ('bala', 'x 2;60;pedra;b 2', 150, 14), ('flash', 'x 2;60;pedra;v 2;24;mira;v 2', 200, 9), ('garantido', 's v 2', 210, 16)]),
    ('nobara', [('pregos', 'z 2;40;z 2', 100, 8), ('ressonancia', 'z 2;40;x 2', 130, 8), ('martelada', 'c 2', 90, 2), ('trilha', 'b 2;50;b 2', 110, 9),
                ('compartilhada brigao', 'z 2;30;v 2', 270, 6)]),
    ('miwa', [('perfeito', 'z 15', 90, 5), ('batto', 'z 5', 80, 3), ('dominio brigao', 'x 2', 210, 3), ('linha', 'c 2', 90, 5), ('lua grupo', 'v 2;60;v 2', 130, 6),
              ('contra brigao', 'b 2;30;b 2;30;b 2', 90, 4)]),
    ('inumaki', [('pare', 'z 2', 90, 8), ('pare_segura', 'z 40', 90, 8), ('esmaga', 'x 2', 120, 8), ('durma', 'c 2', 90, 6), ('voe', 'v 2', 200, 9),
                 ('mega_pare grupo', 'b 2;24;z 2', 120, 9), ('mega_durma grupo', 'b 2;24;c 2', 130, 9), ('exploda', 's v 2', 190, 7)]),
]

ARMA = {'nanami': 'nanami_blade', 'nobara': 'nobara_hammer', 'miwa': 'miwa_sword'}
L = ['# Jujutsu: os sons de todos os golpes das sete SubAlmas. Gerado por jujutsu-sons.py. Mesmo jeito de gravar do gojo-sons.',
     '# A primeira cena de cada alma so aquece.', '/devc fechar', '/devc janela 426 240', '/dev preparar', '/gamemode creative',
     '/gamerule soulsBlockDestruction true', '/gamerule sendCommandFeedback false', '/soul semcooldown true', '/effect give @s minecraft:resistance infinite 4 true', '']


def golpe(cmd):
    out = []
    for p in cmd.split(';'):
        if p.isdigit():
            out.append(f'espera {p}')
            continue
        if p == 'pedra':
            out.append('/execute at @e[type=soulsbattlegrounds:todo_stone,limit=1,sort=nearest] run tp @s ~ ~ ~-1.5 0 0')
        if p in ('pedra', 'mira'):
            out += ['/devc mirar', 'espera 3']
            continue
        if p.startswith('olha '):
            out += [f'/tp @s ~ ~ ~ 0 {p.split()[1]}', 'espera 2']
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
        brigao = tipo == 'brigao'
        x += 300
        segura = sum(int(p.split()[-1]) for p in cmd.split(';') if p[-1].isdigit() and not p.startswith('olha'))
        L += [f'/tp @s {x} -60 0 0 0', '/kill @e[type=!player]', 'espera 30',
             ] + [
              f'/summon husk {x + dx} -60 {dist + dz} {{PersistenceRequired:1b,NoAI:{0 if brigao else 1}b,Tags:["alvo"],attributes:[{{id:"minecraft:generic.max_health",base:1000}}],Health:1000f}}'
              for dx, dz in ([(0, 0), (-3, 1), (3, 1), (1, 4)] if tipo == 'grupo' else [(0, 0)])] + [
              '/gamemode ' + ('survival' if brigao else 'creative'), '/soul carregar', 'espera 25', '/devc mirar', 'espera 4', f'/devc marca SOM {alma}_{nome}'] + golpe(cmd) + [f'espera {segura + espera}', '']
L += ['/devc marca SOM fim', 'espera 20', '/devc sair']
aqui = os.path.dirname(os.path.abspath(__file__))
saida = os.path.join(aqui, '../../run/soulsdev/roteiros/jujutsu-alguns.txt' if so else 'jujutsu-sons.txt')
os.makedirs(os.path.dirname(saida), exist_ok=True)
open(saida, 'w').write('\n'.join(L) + '\n')
print(sum(int(l.split()[1]) for l in L if l.startswith('espera')) / 20, 's')
