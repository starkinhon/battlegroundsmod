// A armadura do Gilgamesh (malha.js, a mesma da prévia aprovada em 24/12) para o jogo:
//   node tools/gilgamesh/armadura/exportar.js <pasta do three 0.128>   ->  models/mesh/gilgamesh_armadura.bin
// Big-endian: int peças; por peça: byte osso, byte estágio em que cai (1 couraça, 2 o resto), int triângulos; por triângulo: 9 short
// (pixels do boneco x 512, a partir do osso), 3 byte cor, short pedaço que voa junto quando quebra. Lê: client/outfit/ArmaduraMalha.
const fs = require('fs'), path = require('path');
global.THREE = require(path.join(process.argv[2], 'build/three.js'));
eval(fs.readFileSync(path.join(__dirname, 'malha.js'), 'utf8') + ';global.armadura = armadura;');
const OSSO = { head: 0, peito: 1, barriga: 1, gola: 1, cinto: 2, ombroR: 3, bracoR: 3, ombroL: 4, bracoL: 4, pernaR: 5, pernaL: 6, tasFR: 7, tasFL: 8, tasLR: 9, tasLL: 10 }, CAI = { peito: 1, barriga: 1, gola: 1 };
const P = armadura(0), out = []; let total = 0; const b = v => out.push(v & 255), s = v => { b(v >> 8); b(v); }, i = v => { s(v >> 16); s(v); };
i(Object.keys(P).length);
for (const k in P) { const M = P[k]; total += M.n; if (OSSO[k] === undefined || M.pos.some(v => !(Math.abs(v) < 63))) throw new Error(k); b(OSSO[k]); b(CAI[k] || 2); i(M.n);
  for (let t = 0; t < M.n; t++) { for (let j = 0; j < 9; j++) s(Math.round(M.pos[t * 9 + j] * 512)); for (let j = 0; j < 3; j++) b(Math.round(Math.min(1, M.col[t * 9 + j]) * 255)); s(M.lasca[t]); } }
fs.writeFileSync(path.join(__dirname, '../../../src/main/resources/assets/soulsbattlegrounds/models/mesh/gilgamesh_armadura.bin'), Buffer.from(out)); console.log(total + ' triângulos, ' + out.length + ' bytes');
