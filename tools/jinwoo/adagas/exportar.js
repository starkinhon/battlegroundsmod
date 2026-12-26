// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// node exportar.js [--conferir]      (precisa de three: npm i three@0.160.0 em qualquer pasta acima, ou NODE_PATH)
// Passa o combo da folha de poses (combo.js + rig.js) pros clipes lam_c1..5 que o jogo toca (client/fx/jw/JwClip).
// Troca o corpo, os rastros e as luzes das lâminas; o anel e a poeira que o clipe já tinha ficam. Pode rodar de novo à vontade.
// Os deslocamentos do ator J (canais 28 em diante: quadril, cabeça, braços, pernas, em px) são lidos por JwBody.figure.
const fs = require('fs'), path = require('path'), T = require('three'), { fill, solve } = require('./rig.js'), C = require('./combo.js');
const DIR = path.join(__dirname, '../../../src/main/resources/assets/soulsbattlegrounds/fx/jw/clipes'), PX = .9375 / 16;
const INI = [16, 22, 28, 35, 44], PROX = [6, 6, 7, 9, 20]; // tick da folha em que cada clique começa; Adagas.NEXT
const PASSO = [.12, .15, .15, .1, .25], ATRITO = .546; // avanco de padrao.combo.json: o empurrãozinho que o jogo já dá em cada golpe
const ALCANCE = 1.35; // o rastro passa um pouco da ponta
const ks = fill(C.POSES), V = (x, y, z) => new T.Vector3(x, y, z);

// ---------- ler e escrever ----------
class R { constructor(b) { this.b = b; this.o = 0; } u8() { return this.b[this.o++]; } i32() { this.o += 4; return this.b.readInt32BE(this.o - 4); } f() { this.o += 4; return this.b.readFloatBE(this.o - 4); } v() { let r = 0, s = 0, x; do { x = this.b[this.o++]; r |= (x & 127) << s; s += 7; } while (x & 128); return r; } s() { const n = this.v(); this.o += n; return this.b.toString('utf8', this.o - n, this.o); }
  z() { const x = this.v(); return x & 1 ? -(x + 1) / 2 : x / 2; } canal() { if (!this.u8()) return { c: this.f() }; const n = this.v(), lo = this.f(), r = this.f(), t = [], v = []; let p = 0; for (let i = 0; i < n; i++) t.push(p += this.v()); p = 0; for (let i = 0; i < n; i++) v.push(lo + (p += this.z()) / 65535 * r); return { t, v }; } }
class W { constructor() { this.a = []; } u8(v) { this.a.push(v & 255); } u16(v) { this.u8(v >> 8); this.u8(v); } raw(b) { for (const x of b) this.a.push(x); } i32(v) { const b = Buffer.alloc(4); b.writeInt32BE(v); this.raw(b); } f(v) { const b = Buffer.alloc(4); b.writeFloatBE(v); this.raw(b); } v(v) { do { const x = v & 127; v >>>= 7; this.u8(v ? x | 128 : x); } while (v); } z(v) { this.v(v < 0 ? -v * 2 - 1 : v * 2); } s(t) { const q = Buffer.from(t); this.v(q.length); this.raw(q); }
  canal(q) { if (!q.t) { this.u8(0); this.f(q.c); return; } const lo = Math.min(...q.v), hi = Math.max(...q.v); this.u8(1); this.v(q.t.length); this.f(lo); this.f(hi - lo); let p = 0; q.t.forEach(t => { this.v(t - p); p = t; }); let l = 0; q.v.forEach(x => { const u = Math.round((x - lo) / (hi - lo || 1) * 65535); this.z(u - l); l = u; }); } }
const em = (q, f) => { if (!q.t) return q.c; const n = q.t.length - 1; if (f >= q.t[n]) return q.v[n]; let i = 0; while (q.t[i + 1] <= f) i++; return q.v[i] + (q.v[i + 1] - q.v[i]) * (f - q.t[i]) / (q.t[i + 1] - q.t[i]); };
// a linha quebrada com o mínimo de pontos
function reduz(v, tol) { const n = v.length, lo = Math.min(...v), hi = Math.max(...v); if (hi - lo <= tol) return { c: (lo + hi) / 2 }; const K = new Set([0, n - 1]), st = [[0, n - 1]]; while (st.length) { const [a, b] = st.pop(); let m = tol, w = -1; for (let i = a + 1; i < b; i++) { const d = Math.abs(v[a] + (v[b] - v[a]) * (i - a) / (b - a) - v[i]); if (d > m) { m = d; w = i; } } if (w > 0) { K.add(w); st.push([a, w], [w, b]); } } const t = [...K].sort((a, b) => a - b); return { t, v: t.map(i => v[i]) }; }

// ---------- a pose, no lugar onde o jogo põe o corpo ----------
const tick = (i, f) => INI[i] + Math.min(f / 3, i === 4 ? 86 - INI[4] : PROX[i]); // sem outro clique ele segura o fim do corte
const quadril = t => solve(ks, t).H.z;
// por onde o corpo de verdade anda no golpe: o empurrão do jogo e o resto da distância da folha diluído
function chao(i, f) { const t = Math.min(f / 3, PROX[i]), a = quadril(INI[i]), b = quadril(INI[i] + PROX[i]), e = PASSO[i] / PX * (1 - Math.pow(ATRITO, t)) / (1 - ATRITO), E = PASSO[i] / PX * (1 - Math.pow(ATRITO, PROX[i])) / (1 - ATRITO), u = t / PROX[i]; return a + e + (b - a - E) * u * u * (3 - 2 * u); }
const PARTES = [['head', 0, 12, 0], ['armR', -6, 10, 1], ['armL', 6, 10, -1], ['legR', -2, 0, 0], ['legL', 2, 0, 0]];
function euler(q, ant) { const e = new T.Euler().setFromQuaternion(q, 'XYZ'), c = [[e.x, e.y, e.z], [e.x + Math.PI, Math.PI - e.y, e.z + Math.PI]].map(r => r.map((x, i) => x - 2 * Math.PI * Math.round((x - (ant ? ant[i] : 0)) / (2 * Math.PI)))), d = r => r.reduce((k, x, i) => k + Math.abs(x - (ant ? ant[i] : 0)), 0); return d(c[0]) <= d(c[1]) + 1e-9 ? c[0] : c[1]; }
function grava(i, n) {
  const linhas = [], ant = {};
  for (let f = 0; f < n; f++) {
    const o = solve(ks, tick(i, f)), q0 = o.body.q, inv = q0.clone().invert(), z = chao(i, f), g = (k, q) => ant[k] = euler(q, ant[k]), rot = [...g('hip', q0), 0, 0, 0], des = [o.H.x, o.H.y - 12, o.H.z - z];
    for (const [k, x, y, p] of PARTES) { const m = o[k], j = m.pos.clone().sub(V(p, 0, 0).applyQuaternion(m.q)).sub(o.H).applyQuaternion(inv); rot.push(...g(k, inv.clone().multiply(m.q))); des.push(j.x - x, j.y - y, j.z); }
    linhas.push([0, 0, (z - chao(i, 0)) * PX, 0, 0, 0, ...rot, 1, ...des]);
  }
  return linhas[0].map((_, k) => reduz(linhas.map(l => l[k]), k < 4 ? .004 : k < 28 ? .004 : .03));
}
// o mesmo que JwBody.figure + inFist fazem com os canais: onde está a lâmina, em px a partir do chão do golpe
function jogo(c, f, lado) {
  const a = k => k < c.length ? em(c[k], f) : 0, j = (M, k, x, y, d) => M.clone().multiply(new T.Matrix4().compose(V(x + a(d), y + a(d + 1), a(d + 2)), new T.Quaternion().setFromEuler(new T.Euler(a(k), a(k + 1), a(k + 2), 'XYZ')), V(1, 1, 1)));
  const hip = j(new T.Matrix4().makeTranslation(0, 0, a(2) / PX), 6, 0, 12, 28), torso = j(hip, 9, 0, 0, 99), r = lado === 'R', s = r ? 1 : -1;
  const arm = j(torso, r ? 15 : 18, -6 * s, 10, r ? 34 : 37).multiply(new T.Matrix4().makeTranslation(s, 0, 0)), ad = arm.clone().multiply(new T.Matrix4().makeTranslation(-s + .5 * s, -9.05, -.88)).multiply(new T.Matrix4().makeRotationX(-86 * Math.PI / 180));
  const pe = k => j(hip, k === 'R' ? 21 : 24, k === 'R' ? -2 : 2, 0, k === 'R' ? 40 : 43);
  return { base: V(0, 3, 0).applyMatrix4(ad), tip: V(4 * s, 19.5, 0).applyMatrix4(ad), pe: V(0, -12, 0).applyMatrix4(pe(lado)), cab: V(0, 4, 0).applyMatrix4(j(torso, 12, 0, 12, 31)) };
}

function clipe(i) {
  const arq = DIR + '/lam_c' + (i + 1) + '.jwc', d = new R(fs.readFileSync(arq)), w = new W();
  w.i32(d.i32()); w.s(d.s()); w.u8(d.u8()); w.f(d.f()); const n = d.i32(); w.i32(n);
  for (let k = d.u8(); k > 0; k--) { d.s(); d.v(); d.v(); for (let m = d.u8(); m > 0; m--) d.canal(); }
  const c = grava(i, n); w.u8(1); w.s('J'); w.v(0); w.v(n); w.u8(c.length); c.forEach(q => w.canal(q));
  // as malhas (o anel do giro) passam inteiras
  let o = d.o; for (let k = d.v(); k > 0; k--) { d.v(); d.v(); d.s(); d.f(); d.v(); d.v(); for (let g = d.v(); g > 0; g--) { d.s(); if (d.u8() === 1) d.v(); else for (let m = d.v(); m > 0; m--) d.canal(); } } w.raw(d.b.subarray(o, d.o));
  for (let k = d.v(); k > 0; k--) { d.u8(); d.u8(); d.f(); d.f(); for (let m = d.v(); m > 0; m--) { d.v(); d.o += 41; } }
  const z0 = chao(i, 0), P = (p, w) => [p.x, p.y, p.z - z0].forEach(x => w.f(x * PX)), fitas = [];
  for (const lado of ['R', 'L']) { const L = []; for (const [a, b] of C.RASTRO[lado]) { if (a >= INI[i] + PROX[i] || b <= INI[i]) continue; let corte = 1; for (let f = 0; f < n; f++) { const t = INI[i] + f / 3; if (t < a || t > b || f > PROX[i] * 3) continue; L.push([f, corte]); corte = 0; } } if (L.length > 1) fitas.push([lado, L]); }
  w.v(fitas.length); for (const [lado, L] of fitas) { w.u8(lado === 'L' ? 1 : 0); w.u8(1); w.f(lado === 'L' ? 7.7 : 0); w.f(.34); w.v(L.length); for (const [f, corte] of L) { const s = solve(ks, tick(i, f)), a = s['dag' + lado], ponta = a.base.clone().lerp(a.tip, ALCANCE); w.v(f); P(a.base.clone().lerp(ponta, .1), w); P(ponta, w); P(V(0, 0, chao(i, f)), w); w.f(.85); w.u8(corte); } }
  // luz de cada lâmina; a terceira, que era o brilho do meio, segue o corpo
  const nl = d.v(); w.v(nl); for (let k = 0; k < nl; k++) { const q = d.u8(); d.o += q * 10; const s = solve(ks, tick(i, k * 2)), L = [[s.dagR.meio, 4.5, .05, .35, .8], [s.dagL.meio, 4.5, .8, .07, .13]]; w.u8(2); for (const [p, r, ...cor] of L) { [p.x, p.y, p.z - z0].forEach(x => w.u16(Math.round((x * PX + 128) * 200))); w.u8(r * 8); cor.forEach(x => w.u8(x * 40)); } }
  w.raw(d.b.subarray(d.o)); return { arq, b: Buffer.from(w.a), c, n };
}
// no quadro gravado tem que ser igual; entre dois quadros de um corte rápido a ponta pode sair um pouco da curva
let pior = 0, meio = 0;
for (let i = 0; i < 5; i++) {
  const { arq, b, c, n } = clipe(i); let m = 0, h2 = 0, onde = '', des = 0;
  for (let f = 0; f <= n - 1; f += .5) { const s = solve(ks, tick(i, f)), z0 = chao(i, 0), h = V(0, 0, z0); for (const l of ['R', 'L']) { const g = jogo(c, f, l), e = Math.max(g.tip.add(h).distanceTo(s['dag' + l].tip), g.base.add(h).distanceTo(s['dag' + l].base), g.pe.add(h).distanceTo(s['leg' + l].foot), g.cab.add(h).distanceTo(V(0, 4, 0).applyQuaternion(s.head.q).add(s.head.pos))); if (f % 1) h2 = Math.max(h2, e); else if (e > m) { m = e; onde = l + ' quadro ' + f; } } des = Math.max(des, Math.abs(s.H.z - chao(i, f))); }
  pior = Math.max(pior, m); meio = Math.max(meio, h2); console.log(path.basename(arq), b.length + ' bytes', 'erro máximo', m.toFixed(2) + ' px (' + onde + '), entre quadros ' + h2.toFixed(1), 'quadril longe do corpo de verdade', des.toFixed(1) + ' px');
  if (!process.argv.includes('--conferir')) fs.writeFileSync(arq, b);
}
if (pior > .3 || meio > 5) { console.log('ERRO: o jogo não vai mostrar a mesma pose'); process.exit(1); }
