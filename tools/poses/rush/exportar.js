// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Grava o rush do Vegeta em animations/vegeta.rush*.json: NODE_PATH=<pasta com three@0.160.0> node tools/poses/rush/exportar.js
// Quatro clipes, porque a queda dura o que o terreno mandar: até o martelo e do chão em diante, de quem bate e de quem apanha.
// As paradas de impacto do servidor (Vegeta.galickImpact) já estão dentro dos clipes. raizA e raizB são os lugares que o
// servidor dá aos dois, em px da folha: se mudar lá, muda aqui e exporta de novo.
const fs = require('fs'), path = require('path'), T = require('three'), L = require('./luta.js'), { BL, o, ALTO, DEITADO, rushA, rushB } = require('./vegeta_rush.js');
const G = 180 / Math.PI, SAI = path.join(__dirname, '../../../src/main/resources/assets/soulsbattlegrounds/animations');
const OSSO = { head: 'Head', body: 'Body', armR: 'Right Arm', armL: 'Left Arm', legR: 'Right Leg', legL: 'Left Leg' };
const PIVO = { head: [0, 0, 0], body: [0, 0, 0], armR: [-5, 2, 0], armL: [5, 2, 0], legR: [-1.9, 12, 0], legL: [1.9, 12, 0] };
const mix = (a, b, u) => a + (b - a) * Math.max(0, Math.min(1, u)), suave = u => { u = Math.max(0, Math.min(1, u)); return u * u * (3 - 2 * u); };

// ---------- o servidor, em px da folha (a = tick do relógio do rush) ----------
const BARRIGA = 4, SOCOS = [10, 12, 14, 16], GANCHO = 19, SOME = 29, CIMA = 32, MARTELO = 35, CHAO = 42, PALMA = 9, VOO = 3, DEPOIS = 4;
const zEmpurra = a => { let z = .6 * BL * suave((a - BARRIGA) / 3); for (const s of SOCOS) z += .08 * BL * Math.max(0, Math.min(2, a - s)); return z; };
const kSobe = a => 1 - Math.pow(1 - Math.min(1, Math.max(0, a - GANCHO) / 13), 3);
// de tick em tick reta: é assim que o jogo desenha o caminho
const reta = f => a => { const i = Math.floor(a); return mix(f(i), f(i + 1), a - i); };
const chegou = L.monta({ A: rushA, B: rushB }), canal = (q, c, a) => L.canal(chegou.ks[q], c, a + o);
const zAlto = zEmpurra(GANCHO) + 1.2 * BL;
function raizB(a) {
  if (a <= MARTELO) return [reta(a => zEmpurra(a) + 1.2 * BL * kSobe(a))(a), reta(a => ALTO * kSobe(a))(a)];
  // caindo e no chão o lugar é o da folha: só a altura do corpo em volta dos pés é que fica no clipe
  if (a < CHAO) return [canal('B', 'p', a)[1], canal('B', 'h', a) - mix(11, 5, (a - MARTELO) / 5)];
  return [canal('B', 'p', a)[1], 0];
}
const zCima = zAlto - .6 * BL;
function raizA(a) {
  const junto = zEmpurra(BARRIGA) - 1.05 * BL;
  if (a < BARRIGA) return [canal('A', 'p', a)[1] + mix(0, junto - canal('A', 'p', BARRIGA)[1], a / BARRIGA), 0];
  if (a < SOME + 1) return [reta(a => zEmpurra(Math.min(a, GANCHO)) - 1.05 * BL)(a), 0];
  const y = reta(a => a <= CIMA ? ALTO + 2.7 * BL : a <= MARTELO ? ALTO + 2.7 * BL * (MARTELO - a) / 3 : a <= CHAO ? ALTO - .4 * BL * (a - MARTELO) : ALTO - .4 * BL * 7 - .35 * BL * Math.min(PALMA, a - CHAO))(a);
  // solto depois da explosão, quem desce é o próprio jogo
  const fim = CHAO + 1 + PALMA + VOO + DEPOIS; return [zCima, a > fim ? y + canal('A', 'h', a) - canal('A', 'h', fim) : y];
}

// ---------- os clipes ----------
// quando(t): o tick do rush mostrado no tick t do clipe, com as paradas de impacto (o relógio parado n ticks no golpe)
const relogio = (de, paradas) => t => { let a = de + t; for (const [em, n] of paradas) { if (a <= em) break; a = Math.max(em, a - n); } return a; };
function grava(nome, ks, outro, raiz, vira, fim, quando, { some, livre } = {}) {
  const canais = {}, ant = {}, MEIA = new T.Quaternion(0, 1, 0, 0), quadros = [];
  for (let t = 0; t <= fim + 1e-6; t += .5) {
    const a = quando(t), f = a + o, w = L.canal(outro, 'p', f), s = L.solve(ks, f, new T.Vector3(w[0], 0, w[1])), [z, y] = raiz(a), R = new T.Vector3(0, y, z), tempo = +(t / 20).toFixed(4);
    for (const n in OSSO) {
      const p = s[n].pos.clone().sub(R), q = s[n].q.clone(); if (vira) { p.applyQuaternion(MEIA); q.premultiply(MEIA); }
      // y pra cima e frente +z (folha) -> y pra baixo e frente -z (modelo do Minecraft)
      const e = new T.Euler().setFromQuaternion(new T.Quaternion(q.x, -q.y, -q.z, q.w), 'ZYX'); let r = [-e.x * G, -e.y * G, e.z * G];
      // o mesmo giro tem duas escritas: fica a mais perto da chave anterior (na primeira, a mais perto de parado)
      const a0 = ant[n] || [0, 0, 0], perto = v => v.map((x, i) => x - 360 * Math.round((x - a0[i]) / 360)), dist = v => v.reduce((a, x, i) => a + Math.abs(x - a0[i]), 0);
      const c1 = perto(r), c2 = perto([r[0] + 180, 180 - r[1], r[2] + 180]); r = dist(c1) <= dist(c2) ? c1 : c2; ant[n] = r;
      const m = [p.x, 24 - p.y, -p.z], d = PIVO[n], por = (alvo, v, c) => (canais[n + ':' + alvo] ||= []).push({ timestamp: tempo, target: v.map(x => +x.toFixed(c)), interpolation: 'linear' });
      por('rotation', r, 2); por('position', [-(m[0] - d[0]), -(m[1] - d[1]), m[2] - d[2]], 3);
      const fora = some && a > some[0] && a < some[1]; por('scale', fora ? [.001, .001, .001] : [1, s[n].x || 1, 1], 3);
    }
  }
  for (const k in canais) {
    // parte que nunca muda de tamanho não precisa do canal; chaves repetidas no meio também saem
    if (k.endsWith('scale') && canais[k].every(c => c.target.every(x => x === 1))) { delete canais[k]; continue; }
    canais[k] = canais[k].filter((c, i, l) => !i || i === l.length - 1 || '' + c.target !== '' + l[i - 1].target || '' + c.target !== '' + l[i + 1].target);
  }
  const j = { length: +(fim / 20).toFixed(4), ...(livre != null && { livre: livre / 20 }), corpoReto: true, animations: Object.entries(canais).map(([k, keyframes]) => ({ bone: OSSO[k.split(':')[0]], target: k.split(':')[1], keyframes })) };
  if (module.parent) return j; fs.writeFileSync(path.join(SAI, nome + '.json'), JSON.stringify(j)); console.log(nome, fim + ' ticks');
}
// no jogo a cratera pode não existir (quebrar blocos desligado): o corpo fica em cima do chão, não afundado nele
const noChao = rushB.filter(k => k.t <= o + 61).map(k => k.t >= o + 42 ? { ...k, h: Math.max(2, k.h ?? 2) } : k);
// e ele ainda levanta: deitado até o atordoamento acabar (25 ticks depois do rush)
const levanta = [...noChao, { t: o + 65, ease: 'linear' },
  { t: o + 71, h: 5.4, gi: -36, lean: 30, hx: 0, hp: 14, kr: [-3, -4, 10], kl: [3, -5, 9], ra: [40, -60], la: [-46, -58], ease: 'inout' },
  { t: o + 77, h: 6.6, gi: 0, lean: 40, ar: 0, fr: [-3.4, 0, -4], fl: [3, 0, 4], ra: [16, -70], la: [-20, -40], hp: 16, ease: 'inout' },
  { t: o + 85, h: 11.8, lean: 6, cy: -8, fr: [-2.4, 0, -1], fl: [2.4, 0, 1], ra: [12, -80], la: [-12, -80], hp: 0, ease: 'inout' }];
const kA = chegou.ks.A, kB = L.monta({ A: rushA, B: levanta }).ks.B;
// a pose sai um tick antes do primeiro tick do rush; a última do ar fica segura até o servidor dizer que bateu no chão
const ar = relogio(-1, [[BARRIGA, 2], ...SOCOS.map(s => [s, 1]), [GANCHO, 2], [MARTELO, 2]]), preso = t => Math.min(CHAO - .1, ar(t));
const pega = t => preso(t + BARRIGA + 1), chao = relogio(CHAO, [[CHAO, 2], [CHAO + 1 + PALMA + VOO, 2]]), SOLTA = 2 + 1 + PALMA + VOO + 2 + DEPOIS;
const CLIPES = {
  'vegeta.rush': [kA, kB, raizA, 0, 130, preso, { some: [SOME, CIMA] }],
  'vegeta.rush_alvo': [kB, kA, raizB, 1, 125, pega],
  'vegeta.rush_palma': [kA, kB, raizA, 0, SOLTA + 8, chao, { livre: SOLTA }],
  'vegeta.rush_alvo_chao': [kB, kA, raizB, 1, SOLTA + 26, chao, { livre: SOLTA + 25 }],
};
module.exports = { json: n => grava(n, ...CLIPES[n]), raizA, raizB, ar, BARRIGA, CHAO, ks: { A: kA, B: kB }, o };
if (!module.parent) for (const n in CLIPES) grava(n, ...CLIPES[n]);
