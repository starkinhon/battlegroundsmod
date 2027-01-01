# Souls Dev: ferramentas de teste

Mod à parte, **só de teste** (`src/dev`, modid `soulsdev`). Entra no `runClient` e no jar separado
`build/devlibs/soulsdev-*.jar` (artifact do CI `soulsdev-jar-so-testes`). **Nunca** vai no jar de lançamento
(`build/libs`), então não precisa tirar nada antes de lançar. `-PnoDevMods` deixa ele de fora.

## Abrir o jogo sozinho e rodar um roteiro

```
gradlew runClient -Pmundo=SoulsDev -Proteiro=exemplo-boss-travado
```

- `-Pmundo=<nome>`: abre esse mundo direto; se não existir, cria (Criativo, cheats, semente 1, plano).
- `-PmundoTipo=plano|normal|<preset>` (ex. `soulsbattlegrounds:souls`): tipo do mundo novo.
- `-Proteiro=<nome|caminho>`: roda ao entrar no mundo. Procura `run/soulsdev/roteiros/<nome>.txt`, `tools/roteiros/<nome>.txt` ou caminho completo.
- `-Pshots=<pasta>`: onde salvar prints e quadros. Padrão: `S:/Souls/Claude/_claude_shots` se existir, senão `run/soulsdev_shots`.
- Com mundo/roteiro, o jogo não pausa ao perder o foco.

Roteiro: um comando por linha (com ou sem `/`), `# comentário`, `espera <ticks>`, `sair`. Tudo vai pro
`run/logs/latest.log` com `[soulsdev]` e o tick do cliente.

## /dev (servidor, precisa de cheats)

| Comando | O que faz |
|---|---|
| `/dev travar <alvos>` | parado no lugar, sem IA, sem alvo, não machuca ninguém; ainda anima e toma dano, sem knockback |
| `/dev estatua <alvos>` | congelado total (nem o tick roda) |
| `/dev passivo <alvos>` | anda normal, nunca ataca |
| `/dev imortal <alvos>` | toma dano, 1 s depois volta com vida cheia, nunca morre (soma com os outros) |
| `/dev soltar [alvos]` | tira tudo (sem alvos: o mundo todo) |
| `/dev invocar <entidade> [dist] [solto]` | nasce na sua frente olhando pra você, já travado |
| `/dev skill <z\|x\|c\|v\|b> [shift] [quem]` | solta a skill (jogador = igual à tecla; boss/mob = pelo poder dele) |
| `/dev carga <n>` | o próximo sorteio de 0 a 39 dá n: fixa quanto o mob carrega na `/dev skill` da linha seguinte (Galick = 6 + n ticks), pra dois golpes se encontrarem |
| `/dev mirar <alvo>` | vira você pro peito do alvo |
| `/dev acertar <tecla> [shift] <alvo>` | mira e solta a skill na hora |
| `/dev atordoar <alvos> [ticks]` | stun do mod (padrão 60) |
| `/dev selar <alvos> [ticks]` | sem skills (padrão 100) |
| `/dev fx <efeito> [a] [b] [c] [dist] [altura] [ticks]` | efeito das almas (SubNet: genki, ki_ball, getsuga, death_ball...) PARADO na frente. a/b/c: ver `SubNet.java`. ticks 0 = uma vez. `/dev fx parar` |
| `/dev aura <cor> <força> <tam> <ticks> <alvos>` | aura de ki em alguém (cor: `Db.java`, 4 Kaioken, 2 dourada, 6 roxa; tam 1.35 roxa = Freeza Poder Total; ticks 0 apaga) |
| `/dev repetir <ticks> <comando>` / `parar` | roda o comando a cada N ticks |
| `/dev depois <ticks> <comando>` | roda uma vez daqui N ticks |
| `/dev teleporte` | o teleporte do Ctrl 2x, sem depender do toque duplo |
| `/dev preparar` | meio-dia fixo, sem chuva, sem mobs nascendo |
| `/dev info <alvos>` | vida, posição, alvo, travas (no log também) |

Os modos são tags: `@e[tag=soulsdev.prender]`, `soulsdev.estatua`, `soulsdev.passivo`, `soulsdev.imortal`.
Efeito comum (do jogo ou do mod): `/effect give <alvo> <efeito> <segundos> <nível>`.

## /devc (cliente, sem cheats)

| Comando | O que faz |
|---|---|
| `/devc roteiro <nome>` / `parar` | roda um roteiro |
| `/devc tecla <tecla> [ticks]` | aperta de verdade (z x c v b, shift, alt, espaco, ataque, usar, frente, tras, letras, f1-f12); segurar = mais ticks |
| `/devc camera lado\|frente\|tras <dist> [altura]` | segue e olha pro jogador, girada pelo rumo dele na hora |
| `/devc camera cima <dist>` | de cima |
| `/devc camera duelo <dist> [altura]` | de lado, centrada entre você e o mob/boss mais perto (cabem os dois) |
| `/devc camera ponto <x> <y> <z>` | parada, olhando pro jogador |
| `/devc camera fixa <x> <y> <z> <yaw> <pitch>` / `congelar` / `jogador` | fixa / fica onde está / volta ao normal |
| `/devc vista primeira\|terceira\|frente` | câmera normal (F5) |
| `/devc olhar <yaw> <pitch>` | gira o jogador |
| `/devc mirar` / `mirar seguir` / `mirar parar` | mira no mob/boss mais perto (seguir = todo tick, pra skill segurada) |
| `/devc forja <skill> [momento] [dist]` | toca a lista vfx da Forja da skill parada na frente |
| `/devc hud on\|off`, `fov <n>`, `janela <w> <h>` | tela |
| `/devc print <nome>` | PNG (subpasta vale: `luffy/z1`) |
| `/devc gravar <nome> [cada N quadros de tela, não ticks]` / `parar` | um PNG por quadro: `f00000_t000123.png` (quadro e tick) |
| `/devc mistura liga` / `desliga` | os efeitos de um ataque afundam na fumaça do outro, ou ficam por cima como era |
| `/devc aura nova` / `antiga` | as auras de ki e do voo no desenho novo ou no de antes |
| `/devc par` / `/devc par parar` | no `gravar <nome> 30fps`, cada quadro sai duas vezes: `v` com a mistura dos efeitos e `a` sem |
| `/devc gravar <nome> 30fps` | um PNG a cada 1/30 s de tempo do JOGO (`v00000.png`); com `/tick rate 3` dá vídeo liso até em máquina lenta. Número que faltar = repetir o quadro anterior |
| `/devc marca <texto>` | marca no log |
| `/devc renascer` | igual ao botão Renascer da tela de morte |
| `/devc fechar` / `sair` | fecha a tela aberta / fecha o jogo |

Medir rede e tick (lag de convidado): `gradlew runServer -PnoDevMods -PsoDev -PservidorDir=run-srv -Prede=sim` e um cliente com
`-PservidorLocal -Proteiro=rede-arena` (ou `rede`, `rede-mobs`, `rede-luta`, `rede-tipos`, `rede-voo`). A cada 5 s o log do servidor
tem uma linha `[rede]`: pior tick, KB/s por pacote, ping, entidades vivas e nascidas, blocos que mudaram.

Peso de cada golpe: `/dev trecho goku.V` antes e `/dev trecho fim` depois escrevem no log do servidor uma linha `[trecho]`
(`nome;ticks;média;p95;pior ms;KB;pior KB num tick;blocos`, e os pacotes e métodos que mais pesaram; `PES` = só nos ticks acima de
25 ms). O servidor precisa de `-Prede=sim`. `/dev luz 40` confere a luz em volta depois de uma cratera (0 erros = certa).
`-Pporta=<n>` no cliente escolhe a porta do servidor e `-Pram=2G` limita a memória, pra caber mais de um par na máquina.

Peso dos biomas e das estruturas: `gradlew runServer -PnoDevMods -PsoDev -PservidorDir=<pasta> -Pgera=tudo -PgeraRaio=4
-PgeraLugares=1` gera pedaços de cada bioma num mundo novo, escreve o tempo por chunk e o pior chunk em `soulsdev_gera.csv` e fecha
(`-Pgera=shibuya,minecraft:forest` mede só esses). `inicio` na lista é o lugar onde o mundo começa. O log diz também que bichos nasceram com o chão. A pasta precisa de `eula.txt` e de um `server.properties` com o tipo de mundo
(`level-type=soulsbattlegrounds\:souls` ou `minecraft\:normal`); apagar `world/` antes de cada vez. `-Pgera=prova` escreve no log a
soma das alturas, das colunas inteiras e dos biomas: numa mudança só de velocidade têm que dar iguais antes e depois. A soma dos
blocos de cada chunk (`soulsdev_gera_blocos.txt`) NÃO serve de prova: já varia sozinha, pela ordem em que os chunks são decorados.
Outros mods pra testar junto vão em `<pasta>/mods`.

Travadas do servidor voando por terreno novo: `gradlew runServer -PnoDevMods -PsoDev -PservidorDir=<pasta> -Pvoo=capsula,karin,folha
-PvooVezes=1` (ou `-Pvoo=tudo`) passa um jogador de mentira por cima de cada lugar a 22 blocos/s, sem cliente, e escreve no log os
piores ticks, onde o servidor ficou parado (`ESPERA CHUNK` = leu um pedaço que ainda estava sendo gerado), a que distância o prédio
ficou pronto e quantos blocos saíram diferentes da planta. Pra comparar duas versões, rodar as duas AO MESMO TEMPO. `level.isLoaded` e
`hasChunk` já respondem sim pra pedaço que só está a caminho: código que roda sozinho em volta do jogador pergunta a `world/Loaded`.

Dois jogadores numa LAN, na mesma máquina: quem hospeda usa `/devc lan` no roteiro (abre na porta 25565 sem pedir conta) e o
convidado é outro cliente. `/devc aparencia` liga a Aparência da Alma e `/devc skins` diz que skin aquele cliente desenha em cada um.
`-Pcpm` põe o Customizable Player Models nos dois.
```
gradlew runClient -Pusuario=Anfitriao -Pmundo=LanTeste -Proteiro=lan-aparencia-anfitriao
gradlew runClient -Pusuario=Convidado -PclienteDir=run-convidado -PservidorLocal -Proteiro=lan-aparencia-convidado
```
(o segundo só depois do `lan aberta` no log do primeiro)

Dois jogadores num servidor dedicado (clash entre eles, ult contra ult): um `runServer -PnoDevMods -PsoDev -PservidorDir=<pasta>` com os dois
no `ops.json` e `online-mode=false`, e dois `runClient -PnoDevMods -PsoDev -PservidorLocal -Pusuario=<Dev|Rival> -PclienteDir=<pasta>` com
`-Proteiro=clash-dois-a` e `clash-dois-b`. `espera gente 2 6000` segura os dois até o outro entrar.

Montar vídeo dos quadros (na nuvem):
`ffmpeg -framerate 30 -pattern_type glob -i 'f*.png' -pix_fmt yuv420p video.mp4`
