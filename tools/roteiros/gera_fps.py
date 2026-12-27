#!/usr/bin/env python3
"""Gera fps-desde-gilgamesh.txt: cada técnica que entrou desde o Gilgamesh, medida sozinha com /devc fps.
Rodar no jogo: gradlew runClient -Pmundo=SoulsDev -Proteiro=fps-desde-gilgamesh
Sai em run/soulsdev_fps/<rodada>.csv (números) e .txt (o que estava rodando em cada engasgo)."""
import os
AQUI = os.path.dirname(os.path.abspath(__file__))
HUSK = '/summon husk %s {PersistenceRequired:1b,NoAI:1b,attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}'
l = ['# Gerado por gera_fps.py: FPS de cada técnica nova, do Gilgamesh aos modelos esculpidos.',
     '/devc fechar', '/dev preparar', '/devc janela 1920 1080', '/devc fov 80', '/devc fps livre', '/gamemode creative',
     '/gamerule soulsBlockDestruction true', '/gamerule sendCommandFeedback false', '/gamerule doMobSpawning false', '/time set 6000']
x = 30000


def lugar(alma, n=1, d=14):
    global x
    x += 400
    r = ['/dev soltar', '/kill @e[type=!player]', '/soul escolher ' + alma, '/soul semcooldown true', f'/tp @s {x} -60 0 0 0', 'espera 60']
    r += [HUSK % f'{x + (i - n // 2) * 3} -60 {d}' for i in range(n)]
    return r + ['/devc camera tras 9 3', '/devc fechar', '/soul carregar', 'espera 15']


def golpe(alma, tecla, espera, shift=False, d=14, antes=(), vezes=1):
    nome = f'{alma} {"shift+" if shift else ""}{tecla}'
    r = lugar(alma, 3, d) + list(antes)
    for v in range(vezes):
        r += ['/soul carregar', f'/devc fps {nome}{" de novo" if v else ""}',
              f'/dev acertar {tecla} {"shift " if shift else ""}@e[type=husk,limit=1,sort=nearest]', f'espera {espera}', '/devc fps parar', 'espera 20']
    return r


l += lugar('goku', 3) + ['espera 100', '/devc fps parado', 'espera 100', '/devc fps parar']
for t, s, e in (('z', 0, 90), ('x', 0, 100), ('c', 0, 120), ('v', 0, 160), ('b', 0, 100), ('z', 1, 100), ('x', 1, 120), ('v', 1, 160)):
    l += golpe('gilgamesh', t, e, bool(s), vezes=2 if t == 'z' and not s else 1)
l += golpe('gilgamesh', 'c', 420, True, 40)
for a in ('pain', 'barbanegra'):
    for t, s, e in (('z', 0, 80), ('x', 0, 100), ('c', 0, 120), ('v', 0, 180), ('b', 0, 100), ('c', 1, 120), ('v', 1, 220)):
        l += golpe(a, t, e, bool(s))
for t, s, e in (('z', 0, 80), ('x', 0, 100), ('c', 0, 160), ('b', 0, 120), ('z', 1, 80), ('x', 1, 100), ('c', 1, 160)):
    l += golpe('jinwoo', t, e, bool(s), vezes=2 if t == 'z' and not s else 1)
l += lugar('jinwoo') + ['/devc fps jinwoo 8 sombras lutando', '/dev sombras 255 0 0', 'espera 200', '/devc fps parar', '/dev sombras 0 0 0', 'espera 20']
l += lugar('jinwoo', 3, 20) + ['/dev sombras 255 20 10', 'espera 40', '/devc camera fixa %d -50 -20 0 20' % x, '/devc fps jinwoo v legiao', '/devc tecla v 2', 'espera 200', '/devc fps parar',
                               '/devc fps jinwoo legiao parada', 'espera 80', '/devc fps parar', '/devc fps jinwoo shift+v dominio', '/devc tecla shift 8', 'espera 2', '/devc tecla v 2', 'espera 160', '/devc fps parar', '/dev sombras 0 0 0', 'espera 40']
for a, t, s, e, d in (('kakashi', 'v', 0, 160, 14), ('aizen', 'v', 0, 200, 24), ('aizen', 'v', 1, 200, 24), ('sasuke', 'v', 0, 120, 16), ('gaara', 'z', 0, 80, 12)):
    a2 = {'aizen': 'manipulator'}.get(a, a)
    l += [i.replace('fps ' + a2, 'fps ' + a) for i in golpe(a2, t, e, bool(s), d)]
for nome, t, d, e in (('golem', 'c shift', 26, 200), ('dragao', 'v', 40, 160), ('buda', 'v shift', 40, 260)):
    l += lugar('goku', 0) + ['/effect give @s resistance infinite 9 true', '/effect give @s regeneration infinite 9 true', f'/dev invocar soulsbattlegrounds:hashirama {d} solto',
                             '/dev travar @e[type=soulsbattlegrounds:hashirama]', '/dev imortal @e[type=soulsbattlegrounds:hashirama]', '/gamemode survival', 'espera 20',
                             f'/devc fps hashirama {nome}', f'/dev skill {t} @e[type=soulsbattlegrounds:hashirama]', f'espera {e}', '/devc fps parar', '/gamemode creative']
for a in ('gilgamesh', 'jinwoo'):
    l += ['/dev soltar', '/kill @e[type=!player]', '/soul escolher goku', '/devc camera jogador', f'/devc fps arena {a} entrada', '/soul desafios ir ' + a, f'espera arena {a} 3600', 'espera 60',
          f'/devc fps arena {a} luta', '/gamemode survival', '/effect give @s minecraft:resistance 6000 4 true', 'espera 500', '/devc fps parar', '/gamemode creative', '/soul desafios sair', 'espera 60']
l += ['sair']
open(os.path.join(AQUI, 'fps-desde-gilgamesh.txt'), 'w').write('\n'.join(l) + '\n')
cabeca = l[:11]
# só as arenas, pra achar quem para o servidor
open(os.path.join(AQUI, 'fps-arenas.txt'), 'w').write('\n'.join(cabeca + l[l.index('/devc fps arena gilgamesh entrada') - 4:]) + '\n')
t = sum(int(i.split()[1]) for i in l if i.startswith('espera ') and i.split()[1].isdigit()) / 20
print(len(l), 'linhas,', round(t), 's')
