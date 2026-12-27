#!/usr/bin/env python3
"""Escreve dragonball-sons.txt: todos os golpes das seis SubAlmas de Dragon Ball, um por vez, com a marca SOM antes de cada um.

Com nomes (goku_genki_cheia vegeta_rajada ...), escreve so esses em run/soulsdev/roteiros/dragonball-alguns.txt."""
import os
import sys

G = [  # alma, [(marca, comandos do golpe, espera depois, distancia do alvo)]
    ('goku', [('kame_toque', 'z 2', 130, 9), ('kame_cheio', 'z 62', 200, 9), ('tele', 'x 2', 60, 8), ('kaio', 'c 2', 90, 6), ('kaio_kame', 'c 2;12;z 40', 170, 9),
              ('mini', 's v 110', 300, 12), ('kaiox', 'b 2;45;b 2;45;b 2', 420, 9), ('genki_toque', 'v 30', 260, 14), ('genki_cheia', 'v 330', 300, 20)]),
    ('vegeta', [('rajada', 'z 50', 110, 9), ('bigbang', 'x 2', 120, 12), ('galick_toque', 'c 2', 110, 9), ('galick_cheio', 'c 70', 190, 9), ('impact', 'b 2', 170, 5),
                ('flash', 'v 2', 290, 14)]),
    ('freeza', [('raio', 'z 40', 90, 9), ('tele', 'x 60', 120, 8), ('disco', 'c 2', 260, 12), ('bomba', 'b 2', 160, 8), ('nova', 'v 2', 470, 22)]),
    ('piccolo', [('masenko', 'z 2', 130, 9), ('braco', 'x 2', 80, 8), ('hellzone', 'x 2;37;c 2', 260, 7), ('makanko', 'v 80', 190, 12)]),
    ('kuririn', [('kienzan', 'z 2', 120, 10), ('kienzan_dois', 'z 24', 130, 10), ('taiyoken', 'x 2', 110, 6), ('kakusan', 'c 2', 140, 9), ('guiado', 'v 120', 170, 12)]),
    ('kame', [('suiken', 'z 2', 120, 4), ('palma', 'z 2', 40, 2), ('max', 'x 2;60;x 2', 170, 9), ('choque', 'c 2', 120, 6), ('mafuba', 'c 2;62;v 2', 330, 7)]),
    # por ultimo: ele vira pedra por um bom tempo e nao solta mais nada
    ('vegeta', [('explosao', 's v 2', 420, 6)]),
]

L = ['# Dragon Ball: os sons de todos os golpes das seis SubAlmas. Gerado por dragonball-sons.py. Mesmo jeito de gravar do gojo-sons.',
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
    golpes = [g for g in golpes if not so or f'{alma}_{g[0]}' in so]
    if not golpes:
        continue
    L += [f'/soul escolher {alma}', 'espera 40']
    for nome, cmd, espera, dist in [('aquece', golpes[0][1], 100, 9)] + golpes:
        x += 300
        segura = sum(int(p.split()[-1]) for p in cmd.split(';'))
        L += [f'/tp @s {x} -60 0 0 0', '/kill @e[type=!player]', 'espera 30',
              f'/summon husk {x} -60 {dist} {{PersistenceRequired:1b,NoAI:1b,Tags:["alvo"],attributes:[{{id:"minecraft:generic.max_health",base:1000}}],Health:1000f}}',
              '/soul carregar', 'espera 25', '/devc mirar', 'espera 4', f'/devc marca SOM {alma}_{nome}'] + golpe(cmd) + [f'espera {segura + espera}', '']
L += ['/devc marca SOM fim', 'espera 20', '/devc sair']
aqui = os.path.dirname(os.path.abspath(__file__))
saida = os.path.join(aqui, '../../run/soulsdev/roteiros/dragonball-alguns.txt' if so else 'dragonball-sons.txt')
os.makedirs(os.path.dirname(saida), exist_ok=True)
open(saida, 'w').write('\n'.join(L) + '\n')
print(sum(int(l.split()[1]) for l in L if l.startswith('espera')) / 20, 's')
