# Reações das 8 sombras do Jinwoo

`99reacoes.js` é a folha de poses do que elas fazem quando não estão atacando nem correndo: em guarda, olhar em volta,
andar, andar armada, três golpes levados (cabeça, barriga, costas), tonta, jogada longe, pulo, queda, pouso e derrota.
O Kaisel tem também o golpe levado em voo (`voodano`) e não tem a andada armada.

1. Copie o arquivo pra `src/` da prévia (`/mnt/project-files/forja/jinwoo-kit-v3`), antes do `8tail.js` no `build.sh`, e rode o `build.sh`.
2. Folha: `node folha.js <sombra> saida.jpg <clipe> ...` dentro da pasta da prévia.
3. Gravar: `JIN=<prévia> node tools/jinwoo/port/gravar.js tools/jinwoo/port/lista_reacoes.js <pasta> '^igris_'`
4. Pro jogo: `JUNTAR=1 node tools/jinwoo/port/empacotar.js src/main/resources/assets/soulsbattlegrounds/fx/jw <pasta>`.
   Só entram clipes novos, com as malhas e os materiais que o jogo já tem.

Quem escolhe o clipe no jogo é `JwSombras.reaction`. Se mudar o passo ou a duração de `anda`/`ronda`, refaça `WALK` e `STALK` lá:
`2 * passo * perna em blocos / (0,6 * duração)`, senão o pé escorrega.
