// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Grava as animações do Madara (poses.js, aprovadas pelo Stark em 26/12/2026) em animations/*.json, meio tick por chave:
//   NODE_PATH=<pasta com three@0.160.0> node tools/poses/madara/exportar.js
// O Agarrão vira três arquivos: a investida (espera no "soltar" até pegar ou errar), a pega (começa no tick em que a
// mão fecha) e o alvo (pego, contado a partir de onde o servidor segura quem foi pego).
const fs = require('fs'), path = require('path'), T = require('three'), B = require('./rig.js'), { SKILLS } = require('./poses.js');
const G = 180 / Math.PI, SAI = path.join(__dirname, '../../../src/main/resources/assets/soulsbattlegrounds/animations');
const OSSO = { head: 'Head', body: 'Body', armR: 'Right Arm', armL: 'Left Arm', legR: 'Right Leg', legL: 'Left Leg' };
const PIVO = { head: [0, 0, 0], body: [0, 0, 0], armR: [-5, 2, 0], armL: [5, 2, 0], legR: [-1.9, 12, 0], legL: [1.9, 12, 0] };
// quando(t): o tick da folha mostrado no tick t do arquivo. raiz(t): onde está a entidade na folha, se não for na origem
// (virada pro Madara, 180 graus).
function grava(nome, chaves, fim, { quando = t => t, raiz, soltar, mira = true } = {}) {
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
  const o = { length: +(fim / 20).toFixed(4), ...(soltar != null && { soltar: soltar / 20 }), segueMira: mira, animations: Object.entries(canais).map(([k, keyframes]) => ({ bone: OSSO[k.split(':')[0]], target: k.split(':')[1], keyframes })) };
  fs.writeFileSync(path.join(SAI, nome + '.json'), JSON.stringify(o)); console.log(nome, fim + ' ticks');
}
for (const k of SKILLS) if (k.id !== 'madara.agarrao') grava(k.id, k.chaves, k.fim, { soltar: k.solta });
const A = SKILLS.find(k => k.id === 'madara.agarrao'), PEGA = 16, BATE = 49, ALT = 7.7, LONGE = 11.1;
// investida: arma, some no tick 4 e já espera com o braço armado de quem vai surgir; errou, volta a ficar em pé
const surge = A.chaves.find(c => c.t === 15), antes = A.chaves.filter(c => c.t <= 6);
grava('madara.agarrao_dash', [...antes, { ...surge, t: 10, nome: undefined }, { t: 17, ease: 'linear' }, { t: 26, ...A.chaves[A.chaves.length - 1], hip: [0, 12, 0], fr: [-2, 0, 0], fl: [2, 0, 0], t: 26 }], 26, { soltar: 17 });
const quando = t => t < .5 ? PEGA - .5 + t * 2 : PEGA + t;
grava('madara.agarrao_pega', A.chaves, A.fim - PEGA, { quando });
// quem foi pego: o servidor segura os pés a 0,45 bloco, desce em 3 ticks e deixa preso no chão mais 50
const raiz = t => new T.Vector3(0, t < BATE - 3 ? ALT : ALT * (1 - Math.min(1, (t - BATE + 3) / 3) ** 2), LONGE);
grava('madara.agarrao_alvo', A.vitima, 83, { quando, raiz, mira: false });
