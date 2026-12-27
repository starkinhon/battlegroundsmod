// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// node virar.js [--conferir]      (precisa de three, igual ao exportar.js)
// Os clipes gravados da prévia antiga (Z, investida, troca, queima) têm o rastro das adagas na pegada invertida. Aqui o rastro é
// refeito na pegada de agora, de frente, no mesmo lugar em que JwBody.inFist põe a lâmina. O corpo não muda.
// Clipe já virado é reconhecido e fica como está. Os clipes das folhas (exportar.js) não passam por aqui.
const fs = require('fs'), path = require('path'), T = require('three'), leve = require('../port/leve.js');
const DIR = path.join(__dirname, '../../../src/main/resources/assets/soulsbattlegrounds/fx/jw/clipes'), PX = .9375 / 16, PULSO = 25 * Math.PI / 180;
const CLIPES = ['lam_dash', 'troca', 'queima', 'queima_grupo', 'z_final', 'z_freia', 'z_toque1', 'z_toque2', 'z_toque3', 'z_toque5'];
const V = (x, y, z) => new T.Vector3(x, y, z), mover = (x, y, z) => new T.Matrix4().makeTranslation(x, y, z), rot = (e, o) => new T.Matrix4().makeRotationFromEuler(new T.Euler(...e, o));
class R { constructor(b) { this.b = b; this.o = 0; } u8() { return this.b[this.o++]; } i32() { this.o += 4; return this.b.readInt32BE(this.o - 4); } f() { this.o += 4; return this.b.readFloatBE(this.o - 4); } v() { let r = 0, s = 0, x; do { x = this.b[this.o++]; r |= (x & 127) << s; s += 7; } while (x & 128); return r; } s() { const n = this.v(); this.o += n; return this.b.toString('utf8', this.o - n, this.o); }
  z() { const x = this.v(); return x & 1 ? -(x + 1) / 2 : x / 2; } canal() { if (!this.u8()) return { c: this.f() }; const n = this.v(), lo = this.f(), r = this.f(), t = [], v = []; let p = 0; for (let i = 0; i < n; i++) t.push(p += this.v()); p = 0; for (let i = 0; i < n; i++) v.push(lo + (p += this.z()) / 65535 * r); return { t, v }; } }
const em = (q, f) => { if (!q.t) return q.c; const n = q.t.length - 1; if (f >= q.t[n]) return q.v[n]; if (f <= q.t[0]) return q.v[0]; let i = 0; while (q.t[i + 1] <= f) i++; return q.v[i] + (q.v[i + 1] - q.v[i]) * (f - q.t[i]) / (q.t[i + 1] - q.t[i]); };
// o lugar da lâmina na cena (blocos), na pegada antiga e na nova
function lamina(J, f, direita, nova) {
  const a = k => em(J.c[k], Math.max(0, Math.min(J.n - 1, f - J.de))), s = direita ? 1 : -1, junta = (M, k, x, y) => M.multiply(mover(x * PX, y * PX, 0)).multiply(rot([a(k), a(k + 1), a(k + 2)], 'XYZ'));
  const m = mover(a(0), a(1), a(2)).multiply(rot([a(4), a(3), a(5)], 'XYZ')); junta(m, 6, 0, 12); junta(m, 9, 0, 0); junta(m, direita ? 15 : 18, -6 * s, 10);
  m.multiply(mover(s * PX, 0, 0)).multiply(mover(-s * PX, -9.05 * PX, (nova ? .3 : -.88) * PX)).multiply(rot([nova ? Math.PI / 2 + PULSO : -86 * Math.PI / 180, 0, 0], 'XYZ')); if (nova) m.multiply(rot([0, s * Math.PI / 2, 0], 'XYZ'));
  return m;
}
for (const nome of CLIPES) {
  const arq = DIR + '/' + nome + '.jwc', b = leve.le(arq), d = new R(b); d.i32(); d.s(); d.u8(); d.f(); d.i32(); let J;
  for (let k = d.u8(); k > 0; k--) { const a = { nome: d.s(), de: d.v(), n: d.v(), c: [] }; for (let m = d.u8(); m > 0; m--) a.c.push(d.canal()); if (a.nome === 'J') J = a; }
  for (let k = d.v(); k > 0; k--) { d.v(); d.v(); d.s(); d.f(); d.v(); d.v(); for (let g = d.v(); g > 0; g--) { d.s(); if (d.u8() === 1) d.v(); else for (let m = d.v(); m > 0; m--) d.canal(); } }
  for (let k = d.v(); k > 0; k--) {
    const vermelha = d.u8(), adaga = d.u8(); d.f(); d.f(); const n = d.v(), pts = []; for (let m = 0; m < n; m++) { const f = d.v(), o = d.o; pts.push([f, o]); d.o += 41; } if (!adaga) continue;
    const ler = o => V(b.readFloatBE(o), b.readFloatBE(o + 4), b.readFloatBE(o + 8)), por = (p, o) => [p.x, p.y, p.z].forEach((x, i) => b.writeFloatBE(x, o + i * 4));
    // o ponto de dentro fica a um décimo do caminho até o de fora: base = (dentro - fora / 10) / .9
    const base = o => ler(o).addScaledVector(ler(o + 12), -.1).multiplyScalar(1 / .9), erro = nova => pts.map(([f, o]) => base(o).distanceTo(V(0, 3 * PX, 0).applyMatrix4(lamina(J, f, !vermelha, nova))) / PX).sort((x, y) => x - y);
    const eA = erro(false), eN = erro(true), meio = l => l[l.length >> 1];
    if (meio(eN) < .3) { console.log(nome, vermelha ? 'L' : 'R', 'já virado'); continue; }
    console.log(nome, vermelha ? 'L' : 'R', n + ' pontos, base antiga a', meio(eA).toFixed(1), 'px');
    if (meio(eA) > 2) { console.log('  não bate com a pegada antiga, fica como está'); continue; }
    for (const [f, o] of pts) { const troca = lamina(J, f, !vermelha, true).multiply(lamina(J, f, !vermelha, false).invert()); por(ler(o).applyMatrix4(troca), o); por(ler(o + 12).applyMatrix4(troca), o + 12); }
  }
  if (!process.argv.includes('--conferir')) leve.grava(arq, b);
}
