// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Grava as animações das almas divinas (uma por arquivo: madara.js, bills.js...) em animations/*.json, meio tick por chave:
//   NODE_PATH=<pasta com three@0.160.0> node tools/poses/divinas/exportar.js bills     (sem nome: todas)
// Cada arquivo tem as poses aprovadas pelo Stark na prévia (SKILLS) e, se precisar, EXPORTA: as técnicas que viram mais
// de um clipe. "livre" de cada técnica = tick em que ele já pode andar (andar dali em diante corta o resto da pose).
const fs = require('fs'), path = require('path'), T = require('three'), B = require('./rig.js');
const G = 180 / Math.PI, SAI = path.join(__dirname, '../../../src/main/resources/assets/soulsbattlegrounds/animations');
const OSSO = { head: 'Head', body: 'Body', armR: 'Right Arm', armL: 'Left Arm', legR: 'Right Leg', legL: 'Left Leg' };
const PIVO = { head: [0, 0, 0], body: [0, 0, 0], armR: [-5, 2, 0], armL: [5, 2, 0], legR: [-1.9, 12, 0], legL: [1.9, 12, 0] };
// quando(t): o tick da folha mostrado no tick t do arquivo. raiz(t): onde está a entidade na folha, se não for na origem
// (virada 180 graus, de frente pra quem ataca). mira: a cabeça segue a mira. reto: o corpo vira com ela, sem mexer na cabeça.
function grava(nome, chaves, fim, { quando = t => t, raiz, soltar, livre, mira = true, reto } = {}) {
  const ks = B.fill(chaves), canais = {}, ant = {}, MEIA = new T.Quaternion(0, 1, 0, 0);
  for (let t = 0; t <= fim + 1e-6; t += .5) {
    const s = B.solve(ks, quando(t)), tempo = +(t / 20).toFixed(4);
    for (const n in OSSO) {
      const p = s[n].pos.clone(); let q = s[n].q.clone();
      if (raiz) { p.sub(raiz(quando(t))).applyQuaternion(MEIA); q.premultiply(MEIA); }
      // y pra cima e frente +z (folha) -> y pra baixo e frente -z (modelo do Minecraft)
      const e = new T.Euler().setFromQuaternion(new T.Quaternion(q.x, -q.y, -q.z, q.w), 'ZYX');
      let r = [-e.x * G, -e.y * G, e.z * G];
      // o mesmo giro tem duas escritas: fica a mais perto da chave anterior (na primeira, a mais perto de parado)
      const a0 = ant[n] || [0, 0, 0], perto = v => v.map((x, i) => x - 360 * Math.round((x - a0[i]) / 360)), dist = v => v.reduce((a, x, i) => a + Math.abs(x - a0[i]), 0);
      const a = perto(r), b = perto([r[0] + 180, 180 - r[1], r[2] + 180]); r = dist(a) <= dist(b) ? a : b; ant[n] = r;
      const m = [p.x, 24 - p.y, -p.z], d = PIVO[n];
      const por = (alvo, v, c) => (canais[n + ':' + alvo] ||= []).push({ timestamp: tempo, target: v.map(x => +x.toFixed(c)), interpolation: 'linear' });
      por('rotation', r, 2); por('position', [-(m[0] - d[0]), -(m[1] - d[1]), m[2] - d[2]], 3);
      if (n[0] === 'a') por('scale', [1, s[n].x, 1], 3);
    }
  }
  for (const k in canais) {
    // braço que nunca estica não precisa do canal; chaves repetidas no meio também saem
    if (k.endsWith('scale') && canais[k].every(c => c.target[1] === 1)) { delete canais[k]; continue; }
    canais[k] = canais[k].filter((c, i, l) => !i || i === l.length - 1 || '' + c.target !== '' + l[i - 1].target || '' + c.target !== '' + l[i + 1].target);
  }
  const o = { length: +(fim / 20).toFixed(4), ...(soltar != null && { soltar: soltar / 20 }), ...(livre != null && { livre: livre / 20 }), ...(mira && { segueMira: true }), ...(reto && { corpoReto: true }), animations: Object.entries(canais).map(([k, keyframes]) => ({ bone: OSSO[k.split(':')[0]], target: k.split(':')[1], keyframes })) };
  fs.writeFileSync(path.join(SAI, nome + '.json'), JSON.stringify(o)); console.log(nome, fim + ' ticks');
}
const nomes = process.argv.slice(2).length ? process.argv.slice(2) : ['madara', 'bills', 'gojo'];
for (const n of nomes) {
  const M = require('./' + n + '.js'), feitas = M.EXPORTA ? M.EXPORTA(grava, B, T) : [];
  // técnica segurada: depois do "soltar" o corte por andar não vale, então não leva "livre"
  for (const k of M.SKILLS) if (!feitas.includes(k.id)) grava(k.id, k.chaves, k.fim, { soltar: k.solta, livre: k.solta == null ? k.livre : undefined });
}
