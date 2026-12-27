# Animações das SubAlmas

Folhas de poses das SubAlmas, um universo por vez. Dragon Ball (27/12/2026): `goku.js`, `vegeta.js`, `freeza.js`, `piccolo.js`,
`kuririn.js` e `kame.js`, feitas sem passar pela aprovação do Stark antes, a pedido dele. O B do Vegeta fica em `tools/poses/rush`.
O B do Goku não tem pose porque o Stark quis assim. Naruto (27/12/2026): `naruto.js`, `sasuke.js`, `kakashi.js`, `shikamaru.js`,
`ino.js` e `gaara.js`. Jujutsu (27/12/2026): `itadori.js`, `nanami.js`, `choso.js`, `todo.js`, `nobara.js`, `miwa.js` e `inumaki.js`. Bleach (27/12/2026): `byakuya.js`; a Rukia não foi mexida. De fora:
o domínio do Itadori (`jj.dominio`) e o soco no chão do Nanami (`jj.nanami_chao`). O domínio da Miwa abre sem pose porque o Stark quis assim.

- `comum.js`: poses de pé, IK das mãos, `corrida` (passadas de quem corre até o alvo: o Stark não quer ninguém deslizando), tremor de quem segura, disparo de feixe e a emenda dos clipes na folha.
- `<alma>.js`: `CLIPES` = cada JSON do jogo; `SKILLS` = a técnica inteira, como ela aparece na prévia. Os ticks são os do código.
- O boneco (`rig.js`), o `conferir.js` e o `exportar.js` são os de `tools/poses/divinas`: `exportar.js goku` acha o nome aqui.

Marcas dos clipes: `soltar` = espera ali até o servidor mandar soltar (`SubCommon.letGo`); `livre` = daí em diante andar corta o resto;
`segura` = fica na última pose até esse tick; `pernas` = as pernas andam por baixo do golpe (`pernasLivres` no JSON).
Golpe cortado no meio: `SubCommon.cutPose`. Os dois só mexem na animação com aquele nome.

As poses `db.*` antigas continuam em uso por Freeza Divino, Freeza Poder Total e outros: não apagar.
As `nr.*` também: Hashirama, Toji e Toji Divino usam.

Das `jj.*` sobraram `dash_charge`, `dash_run` e `slam_leap` (Toji e Toji Divino), `dominio` e `nanami_chao`: não apagar.
Das `sub.*`, a Rukia usa `apontar_baixo`, `cravar`, `estocada`, `palma`, `maos` e `erguer` (o Toji também usa `cravar` e `estocada`).

Arma na mão: `armado(ang)` dá o parado e o fim já com a arma, `pega(p, lag)` segura a arma do jeito natural (lag > 0 = a ponta fica pra trás,
no recuo), `E(y)` e `D(y)` são o fio de corte deitado. No clipe vai `espada: <graus>`, o ângulo em que a arma descansa na mão no jogo:
Nanami -3, Miwa e Byakuya -8, Nobara 12 (`espada: true` é a katana do Kokushibo).

De joelhos: `jo: 1` na pose deita as pernas no chão e senta o quadril em cima delas (`hip` y perto de 4.4). Não use os dois pés jogados pra trás com o quadril baixo: o corpo fica parecendo uma cobra.
