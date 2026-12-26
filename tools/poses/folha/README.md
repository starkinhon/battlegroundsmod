# Folha de poses

O padrão pra animação nova de golpe (Stark, 26/12/2026): primeiro a folha com as poses-chave, depois o movimento entre elas.

1. `python3 tools/poses/folha/preparar.py <pasta> <textura.png>` cria a pasta do golpe com um exemplo (o combo do Nanami).
2. Editar `<pasta>/site/combo.js`: cada linha é um momento (`t` em ticks do jogo). As que têm `nome` entram na folha.
   O golpe cai no tick em que o efeito da skill sai no código.
3. `node conferir.js` aponta pé escorregando, perna solta, lâmina dentro do corpo e giro brusco.
4. `node exporta.js && python folha_blender.py && python3 monta.py` desenha a folha (`folha.png`, precisa de `pip install bpy`).
5. A pasta `site/` é a prévia 3D: abrir com um servidor ou publicar como página. Trocar o título no `index.html`.
6. Aprovado: `node tools/poses/folha/para_json.js <pasta>/site/combo.js <skill> --parado` gera `animations/<skill>.json`.
   Conferir com `tools/poses/sheet/sheet.py --anim <skill> --passo 1`.

Node precisa de `three@0.160.0` (o mesmo do `bake_skills.js`). Nunca passar `madara.katon`, `gojo.dominio` e `opm.soco_serio`
(poses do Stark). O `para_json.js` ainda não grava o giro da arma na mão (osso Item), e a folha só desenha a lâmina do Nanami.
