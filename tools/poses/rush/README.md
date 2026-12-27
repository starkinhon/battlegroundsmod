# Rush de dois corpos

Golpe em que uma skill só é um combo inteiro, com quem bate e quem apanha na mesma linha do tempo. Prévia aprovada pelo
Stark em 26/12/2026.

- `luta.js`: monta os dois bonecos. O punho ou o pé mira um ponto do corpo do outro e o atacante encosta sozinho.
- `vegeta_rush.js`: as poses-chave do B do Vegeta, em ticks.
- `exportar.js`: grava os 4 clipes `vegeta.rush*` em `animations/`, com as paradas de impacto dentro.

Precisa do three (`npm i three@0.160.0` em outra pasta) e de `NODE_PATH` apontando pro `node_modules` dela.
Se os tempos ou os lugares mudarem em `Vegeta.galickImpact`, mude aqui e exporte de novo.
