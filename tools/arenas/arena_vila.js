// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Runs vila.js (the standing Leaf Village of the approved Gauntlet cutscenes) over the blocks of Pain's arena.
// stdin: [[x, y, z, state], ...]   stdout: the same list with the village up. Used by arena_vila.py.
const fs = require('fs'), path = require('path');
const M = new Map(), key = (x, y, z) => (x + 512) + 1024 * ((z + 512) + 1024 * (y + 64));
for (const [x, y, z, s] of JSON.parse(fs.readFileSync(0))) M.set(key(x, y, z), [x, y, z, s]);
const ESTADO = { vidro: 'minecraft:light_blue_stained_glass', folhas_da_folha: 'soulsbattlegrounds:folhas_da_folha', folhas_da_folha_clara: 'soulsbattlegrounds:folhas_da_folha_clara' };
const w = {
  THREE: {},
  Mundo: { semente: s => () => { s |= 0; s = s + 0x6D2B79F5 | 0; let t = Math.imul(s ^ s >>> 15, 1 | s); t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t; return ((t ^ t >>> 14) >>> 0) / 4294967296; } },
  Arena: { id: () => 0, le: (x, y, z) => M.has(key(x, y, z)) ? 1 : 0, poe: (x, y, z, n) => { x = Math.round(x); y = Math.round(y); z = Math.round(z); if (n) M.set(key(x, y, z), [x, y, z, ESTADO[n] || 'minecraft:' + n]); else M.delete(key(x, y, z)); } },
};
const g = globalThis; Object.assign(g, w); g.window = g;
(0, eval)(fs.readFileSync(path.join(__dirname, 'vila.js'), 'utf8'));
g.Vila.ergue(w.Mundo.semente(5));
fs.writeFileSync(1, JSON.stringify([...M.values()]));
