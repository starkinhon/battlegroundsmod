"""Gera mundo-fps-db.txt e mundo-fps-resto.txt: FPS e servidor voando pelo Mundo Souls novo (semente 1), a 22 blocos por segundo.
Rodar no jogo, num mundo que não exista ainda: gradlew runClient -Pmundo=MundoFps -PmundoTipo=soulsbattlegrounds:souls -Proteiro=mundo-fps-db
Cada lugar tem três trechos: chegada (terreno sendo criado), parado e voo (terreno novo na frente). Sai em run/soulsdev_fps/."""
import math, os, sys
import numpy as np
AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(AQUI, '..', 'mundo'))
import geracao
MUNDO = 575586  # o número do mundo da semente 1 (soulsdev_terra.txt, -Pgera=terra)
# construções, com o lugar delas na semente 1
CASAS = dict(capsula=(115, -158), cell=(260, 131), goku=(-364, -246), buu=(565, -250), karin=(-756, 713), babidi=(1212, 583), kame=(155, 1212))
DB = dict(terras=(-200, 300), norte=(-850, -900), picos=(450, -450), deserto=(950, 450), mar_do_sul=(50, 1150), terra_sagrada=(-850, 1200), paozu=(-1650, -250))
RESTO = dict(folha=(-250, -2900), chuva=(-100, -1900), myoboku=(-1150, -2250), nevoa=(1250, 2050), vento=(2250, 1250), morte=(-1800, 2250), vale=(-2550, 1150),
             shibuya=(2800, -1400), templos=(1750, -2250), kyoto=(1350, -1700), aldeia=(1700, -750), dagon=(2200, -50), jogo=(-850, 2400), hanami=(-100, 2400),
             colonia=(-2050, -1700), floresta_negra=(-2200, -800))
PASSO, VOO = 1.1, 200  # blocos por tick (voo do criativo correndo), ticks. Teclas de verdade: o /tp espera o chunk e trava o servidor


def lugar(nome, x, z, sobe):
    x0 = x - 110
    xs = np.arange(x0 - 20, x0 + PASSO * VOO + 60, 4.)
    h = geracao.mundo_(np.repeat(xs[None], 5, 0), np.repeat(z + np.arange(-16, 17, 8.)[:, None], len(xs), 1), MUNDO)[1]
    y = 63 + max(0, math.ceil(h.max())) + sobe
    return [f'/devc marca {nome}', f'/devc fps {nome} chegada', f'/execute in minecraft:overworld run tp @s {x0} {y} {z} -90 25', 'espera 160', f'/devc print mundo-fps/{nome}',
            f'/devc fps {nome} parado', 'espera 80', f'/devc fps {nome} voo', f'/devc tecla ctrl {VOO}', f'/devc tecla frente {VOO}', f'espera {VOO}', '/dev voo',
            '/devc fps parar', f'/devc print mundo-fps/{nome}-fim']


CABECA = ['# Gerado por gera_mundo_fps.py', 'espera 40', '/soul intro pular', '/devc fechar', '/dev preparar', '/devc janela 1920 1080', '/devc fps livre', '/gamemode creative',
          '/gamerule sendCommandFeedback false', '/devc vista primeira', '/tp @s ~ 200 ~', 'espera 5', '/devc tecla espaco 2', 'espera 3', '/devc tecla espaco 2', 'espera 60']
for arq, listas in (('mundo-fps-db', [(CASAS, 30), (DB, 30)]), ('mundo-fps-resto', [(RESTO, 70)])):
    l = list(CABECA)
    for d, sobe in listas:
        for n, (x, z) in d.items():
            l += lugar(n, x, z, sobe)
    open(os.path.join(AQUI, arq + '.txt'), 'w').write('\n'.join(l + ['sair']) + '\n')
    print(arq, len(l), 'linhas, minutos', round(sum(int(i.split()[1]) for i in l if i.startswith('espera')) / 1200, 1))
