// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Passa um golpe feito na folha de poses (rig.js) pro formato das animações do mod (animations/<skill>.json).
//   node tools/poses/folha/para_json.js <golpe.js> <skill> [saida.json] [--parado]
// golpe.js exporta { NANAMI ou POSES: [chaves], FIM }. --parado: o deslocamento do quadril no chão fica de fora (quem anda
// é o jogador, pelo código da skill); sem ele, o boneco anda dentro da própria animação.
// Não grava a lâmina: o giro do punho (Item) depende de como cada arma fica na mão e ainda é feito à parte.
const fs = require('fs'), path = require('path'), T = require('three'), B = require('./rig.js'), G = 180 / Math.PI;
const OSSO = { head: 'Head', body: 'Body', armR: 'Right Arm', armL: 'Left Arm', legR: 'Right Leg', legL: 'Left Leg' };
const PIVO = { head: [0, 0, 0], body: [0, 0, 0], armR: [-5, 2, 0], armL: [5, 2, 0], legR: [-1.9, 12, 0], legL: [1.9, 12, 0] };
const D = Math.PI / 180;
function converte(keys, fim, parado, passo = .5) {
  const ks = B.fill(keys), canais = {}, ant = {};
  for (let t = 0; t <= fim + 1e-6; t += passo) {
    const s = B.solve(ks, t), tempo = +(t / 20).toFixed(4);
    for (const n in OSSO) {
      const p = s[n].pos.clone(); if (parado) { p.x -= s.H.x; p.z -= s.H.z; }
      // y pra cima e frente +z (rig) -> y pra baixo e frente -z (modelo do Minecraft)
      const q = s[n].q, e = new T.Euler().setFromQuaternion(new T.Quaternion(q.x, -q.y, -q.z, q.w), 'ZYX');
      let r = [-e.x * G, -e.y * G, e.z * G];
      if (ant[n]) {
        // o mesmo giro tem duas escritas em euler: fica a mais perto do quadro anterior, senão dá volta de 360 entre chaves
        const perto = v => v.map((x, i) => x - 360 * Math.round((x - ant[n][i]) / 360)), dist = v => v.reduce((a, x, i) => a + Math.abs(x - ant[n][i]), 0);
        const a = perto(r), b = perto([r[0] + 180, 180 - r[1], r[2] + 180]); r = dist(a) <= dist(b) ? a : b;
      }
      ant[n] = r;
      const m = [p.x, 24 - p.y, -p.z], d = PIVO[n], pos = [-(m[0] - d[0]), -(m[1] - d[1]), m[2] - d[2]];
      for (const [alvo, v, casas] of [['rotation', r, 2], ['position', pos, 3]]) (canais[n + ':' + alvo] ||= []).push({ timestamp: tempo, target: v.map(x => +x.toFixed(casas)), interpolation: 'linear' });
    }
  }
  return { length: +(fim / 20).toFixed(4), animations: Object.entries(canais).map(([k, keyframes]) => ({ bone: OSSO[k.split(':')[0]], target: k.split(':')[1], keyframes })), segueMira: true };
}
if (require.main === module) {
  const a = process.argv.slice(2), parado = a.includes('--parado'), [arq, skill, saida] = a.filter(x => x !== '--parado');
  if (['madara.katon', 'gojo.dominio', 'opm.soco_serio'].includes(skill)) throw new Error(skill + ' é pose do Stark');
  const m = require(path.resolve(arq)), out = saida || path.join(__dirname, '../../../src/main/resources/assets/soulsbattlegrounds/animations', skill + '.json');
  fs.writeFileSync(out, JSON.stringify(converte(m.POSES || m.NANAMI, m.FIM, parado))); console.log(out);
}
module.exports = { converte };
