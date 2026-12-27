# Animações das almas divinas

Folhas de poses aprovadas pelo Stark na prévia: `madara.js`, `bills.js`, `gojo.js`, `aizen.js` e `kokushibo.js` (26/12/2026). `makima.js`, `sukuna.js`, `shigaraki.js`, `luffy.js` e `saitama.js`: feitas na mesma página, sem
passar pela aprovação dele antes, a pedido dele. O `sukuna.js` também grava as mãos da Fuga (`fx/sukuna_fuga_track.json`) e mostra os
números de `SukunaMelee` e `Fuga.TIP_LOCAL`: se mudarem, copie pro Java. As poses que ele mesmo fez
(`madara.katon`, `gojo.dominio`, `gojo.dominio_relampago`) não passam por aqui.

- `<alma>.js`: as poses-chave de cada golpe, em ticks. Os ticks de dano são os do código.
- `rig.js`: monta o boneco a partir das chaves.
- `conferir.js <alma>`: acha pé que escorrega, braço dentro do corpo e giro brusco.
- `exportar.js <alma>`: grava os JSON em `animations/`.

Golpe com espada na mão: `{ espada: true }` no `grava` grava também o giro dela (osso `Item`), a partir de `bl` e `ed`. `g2: 1` leva
a mão esquerda pro cabo.

Precisa do three (`npm i three@0.160.0` em outra pasta) e de `NODE_PATH` apontando pro `node_modules` dela.
Para ver como o jogo desenha: `python3 tools/poses/sheet/sheet.py --anim bills.bop --passo 1`.

As SubAlmas ficam em `tools/poses/subalmas`, com o mesmo boneco e o mesmo exportador.

Se os tempos de um golpe mudarem no código, mude as poses e exporte de novo.
