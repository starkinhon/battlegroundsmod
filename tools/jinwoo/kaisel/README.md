# Kaisel de 39 ossos

O corpo, as cores e os 21 clipes do Kaisel saem daqui. As outras sombras não passam por aqui.

- `modelo.py` e `anima.py`: feitos no Blender 5.3; montam o corpo, o esqueleto e as poses `parado`, `ruge` e `voo`.
- `dados/`: o que o Blender exportou (`novo.json`, `novo_malha.bin`, `novo_anim.bin`) e o esqueleto antigo (`antigo.json`).
- `jwc.js`: lê e escreve os `.jwc` e o `malhas.bin`, que ficam no formato leve (`../port/leve.js`); lê o formato antigo também.
- `portar.js`: lê os arquivos do Kaisel **antigo** e escreve os do novo.

## Refazer

O ponto de partida é sempre o jogo com o Kaisel antigo (commit `e9a46fe`), numa pasta fora do repositório:

```
git archive e9a46fe src/main/resources/assets/soulsbattlegrounds/fx/jw | tar -x -C <pasta>
npm install --prefix <outra pasta> meshoptimizer
MESHOPT=<outra pasta>/node_modules/meshoptimizer node tools/jinwoo/kaisel/portar.js <pasta>/src/main/resources/assets/soulsbattlegrounds/fx/jw src/main/resources/assets/soulsbattlegrounds/fx/jw
```

**Atenção:** ele reescreve `malhas.bin` e `materiais.json` inteiros a partir do antigo. Se outra sombra mudou depois do `e9a46fe`,
parta de uma pasta com esses dois arquivos de hoje e só as entradas do Kaisel (malhas 30 a 32, materiais 33 a 35) do commit antigo.

## O que ele faz

- Os clipes antigos mandam no tempo, nos golpes, nos sons e nos efeitos. Só o corpo, os olhos e o brilho são refeitos.
- `kaisel_parado` e `kaisel_corre` usam as poses novas do Blender; os outros 19 passam o movimento de cada osso antigo pro novo.
- Os pés pisam onde pisavam, então o valor do Kaisel no `WALK` de `JwSombras` continua 2.15.
- `ASA`, no `portar.js`, diz quanto a asa abre em cada clipe. No `a1`, a chama sai da boca nova.
- `uBr` é o brilho do ciano, gravado em cada clipe; sobe quando a boca abre. `gPeso`, no material, diz quanto cada parte brilha.
- O assento fica no osso 2 (peito), em `JwSombras`.

Clipe novo pro Kaisel gravado no esqueleto antigo: ponha o `.jwc` na pasta antiga e rode de novo.
Teste no jogo: `-Proteiro=jinwoo-kaisel`.
