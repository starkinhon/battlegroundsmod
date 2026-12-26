# Animações do Madara

Folha de poses aprovada pelo Stark em 26/12/2026. `madara.katon` é pose dele e não passa por aqui.

- `poses.js`: as poses-chave de cada golpe, em ticks.
- `rig.js`: monta o boneco a partir das chaves.
- `conferir.js`: acha pé que escorrega, braço dentro do corpo e giro brusco.
- `exportar.js`: grava os JSON em `animations/`.

Precisa do three (`npm i three@0.160.0` em outra pasta) e de `NODE_PATH` apontando pro `node_modules` dela.
Para ver como o jogo desenha: `python3 tools/poses/sheet/sheet.py --anim madara.agarrao_pega --passo 1`.

O impacto do Agarrão cai no tick 33 de `agarrao_pega` e `agarrao_alvo`, igual ao `slamTick` de `madara.agarrao.json`.
Se os tempos do golpe mudarem, mude as poses e exporte de novo.
