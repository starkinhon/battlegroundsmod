#!/usr/bin/env python3
"""Escreve naruto-sons.txt: todos os golpes das seis SubAlmas de Naruto, um por vez, com a marca SOM antes de cada um.

Com nomes (naruto_rasengan sasuke_kirin ...), escreve so esses em run/soulsdev/roteiros/naruto-alguns.txt."""
import os
import sys

G = [  # alma, [(marca, comandos do golpe, espera depois, distancia do alvo)]; o alvo de quem tem 'brigao' bate de verdade
    ('naruto', [('rasengan', 'z 2', 130, 9), ('clones', 'x 2;45;x 2', 120, 5), ('oodama', 'x 2;50;z 2', 150, 9), ('rendan', 'c 2', 140, 5),
                ('sabio', 'v 2;95;v 2', 260, 16), ('henge', 'b 2', 120, 6), ('fuuma', 's b 2', 130, 12)]),
    ('sasuke', [('katon', 'z 2', 150, 12), ('chidori', 'x 40', 110, 12), ('senbon', 'c 2', 90, 7), ('leitura brigao', 'b 2;50;b 2;50;b 2', 100, 3), ('kirin', 'v 2', 260, 14)]),
    ('kakashi', [('raikiri', 'z 2', 100, 9), ('raiju', 'z 40', 110, 10), ('kamui', 'x 2', 130, 8), ('ninken', 'b 2', 150, 7), ('sennen', 's v 2', 190, 6),
                 ('susanoo', 'v 2', 300, 16)]),
    ('shikamaru', [('kagemane', 'z 2;40;z 40', 90, 7), ('nui', 'x 2', 140, 7), ('bombas', 'c 24;24;s c 2', 130, 9), ('poco', 'c 14;20;z 2;45;s c 2', 150, 7),
                   ('xeque', 'v 2', 130, 6), ('clarao', 'b 2', 120, 8)]),
    ('ino', [('shintenshin', 'z 2', 260, 6), ('shinranshin', 'x 2', 90, 6), ('fios', 'c 2;40;x 2', 160, 6), ('flores', 'b 2', 100, 6), ('teatro', 'v 2', 230, 6)]),
    ('gaara', [('mao', 'z 2', 100, 8), ('agarra', 'z 34', 130, 8), ('caixao', 'x 2;40;x 2', 130, 8), ('caixao_solta', 'x 2', 130, 8), ('plataforma', 'c 2;90;c 2', 100, 9),
               ('movedica', 'b 2', 150, 7), ('escudo brigao', '2', 160, 2), ('taiso', 'v 2', 260, 12)]),
]

L = ['# Naruto: os sons de todos os golpes das seis SubAlmas. Gerado por naruto-sons.py. Mesmo jeito de gravar do gojo-sons.',
     '# A primeira cena de cada alma so aquece.', '/devc fechar', '/devc janela 426 240', '/dev preparar', '/gamemode creative',
     '/gamerule soulsBlockDestruction true', '/gamerule sendCommandFeedback false', '/soul semcooldown true', '/effect give @s minecraft:resistance infinite 4 true', '']


def golpe(cmd):
    out = []
    for p in cmd.split(';'):
        if p.isdigit():
            out.append(f'espera {p}')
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
    for nome, cmd, espera, dist in [('aquece', golpes[0][1], 100, 9)] + golpes:
        nome, _, brigao = nome.partition(' ')
        x += 300
        segura = sum(int(p.split()[-1]) for p in cmd.split(';'))
        L += [f'/tp @s {x} -60 0 0 0', '/kill @e[type=!player]', 'espera 30',
              f'/summon husk {x} -60 {dist} {{PersistenceRequired:1b,NoAI:{0 if brigao else 1}b,Tags:["alvo"],attributes:[{{id:"minecraft:generic.max_health",base:1000}}],Health:1000f}}',
              '/gamemode ' + ('survival' if brigao else 'creative'), '/soul carregar', 'espera 25', '/devc mirar', 'espera 4', f'/devc marca SOM {alma}_{nome}'] + golpe(cmd) + [f'espera {segura + espera}', '']
L += ['/devc marca SOM fim', 'espera 20', '/devc sair']
aqui = os.path.dirname(os.path.abspath(__file__))
saida = os.path.join(aqui, '../../run/soulsdev/roteiros/naruto-alguns.txt' if so else 'naruto-sons.txt')
os.makedirs(os.path.dirname(saida), exist_ok=True)
open(saida, 'w').write('\n'.join(L) + '\n')
print(sum(int(l.split()[1]) for l in L if l.startswith('espera')) / 20, 's')
