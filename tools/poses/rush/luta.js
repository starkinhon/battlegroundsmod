// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Dois lutadores na mesma linha do tempo, em cima do método da folha de poses (tools/poses/folha/rig.js).
// O que muda aqui: o soco e o chute miram um ponto do CORPO do outro e o atacante chega até encostar; o boneco pode girar
// inteiro no ar (mortal, deitado, voando); e o movimento passa pelas poses sem parar em cada uma (curva pelas vizinhas).
// Unidades: px do modelo (17,07 = 1 bloco), y pra cima. Lutador A olha pra +z, B pra -z. Chave:
//   p [x,z] lugar no chão, h altura do quadril, yaw giro do corpo, gi cambalhota (+ = pra frente), ro tomba de lado,
//   cy giro do peito, lean/tilt tronco, fr/fl pés [lado, altura, frente] a partir de p (sem fr/fl = o pé FICA onde estava),
//   ar 1 = no ar: as pernas seguem o corpo por kr/kl, ra/la braços [yaw, pitch], re/le cotovelo, hp/hx/hz cabeça,
//   sv 1 = a cabeça solta o alvo (no giro),
//   mr/ml 'cara' = punho naquele ponto do outro, cr/cl = o mesmo com o pé, xr/xl/yr/yl = braço/perna esticada no estalo.
(function (root) {
const T = root.THREE || require('three'), D = Math.PI / 180, V = (x, y, z) => new T.Vector3(x, y, z);
const qE = (x, y, z) => new T.Quaternion().setFromEuler(new T.Euler(x * D, y * D, z * D, 'YXZ'));
const dir = (y, p) => V(-Math.sin(y * D) * Math.cos(p * D), Math.sin(p * D), Math.cos(y * D) * Math.cos(p * D));
const EASE = { linear: u => u, in: u => Math.pow(u, 2.2), out: u => 1 - Math.pow(1 - u, 3), inout: u => u * u * (3 - 2 * u) };
const LAG = { p: -.4, h: -.4, yaw: -.3, cy: -.5, lean: -.3, tilt: -.3, hp: -.4 };
const NUM = ['p', 'h', 'yaw', 'gi', 'ro', 'cy', 'lean', 'tilt', 'ra', 're', 'la', 'le', 'hp', 'hx', 'hz', 'ar', 'kr', 'kl', 'wr', 'wl', 'xr', 'xl', 'yr', 'yl', 'sv'];
const BASE = { sv: 0, p: [0, 0], h: 12, yaw: 0, gi: 0, ro: 0, cy: 0, lean: 0, tilt: 0, ra: [0, -86], re: 0, la: [0, -86], le: 0, hp: 0, hx: 0, hz: 0, ar: 0, kr: [-2, -12, 0], kl: [2, -12, 0], xr: 1, xl: 1, yr: 1, yl: 1 };
const UMA = ['nome', 'mr', 'ml', 'cr', 'cl', 'fr', 'fl', 'xr', 'xl', 'yr', 'yl']; // valem só na própria chave
function prepara(raw, off) {
  let a = null;
  return raw.map((k, i) => {
    const b = a || BASE, n = { ...b }; for (const c of UMA) n[c] = BASE[c]; Object.assign(n, { ease: 'flui' }, k);
    const o = off[i]; n.p = [n.p[0] + o[0], n.p[1] + o[1]];
    const Y = qE(0, n.yaw, 0), mundo = f => { const v = V(f[0], 0, f[2]).applyQuaternion(Y); return [v.x + n.p[0], f[1], v.z + n.p[1]]; };
    n.wr = k.fr ? mundo(k.fr) : a ? b.wr : mundo([-2.2, 0, 0]); n.wl = k.fl ? mundo(k.fl) : a ? b.wl : mundo([2.2, 0, 0]);
    // pé que ficou longe demais do corpo dá um passo e volta pra base
    if (n.ar < .5) for (const [w, f, d] of [['wr', 'fr', [-3.4, 0, -5.5]], ['wl', 'fl', [3, 0, 4.5]]]) if (!k[f] && (n[w][1] > .1 || Math.hypot(n[w][0] - n.p[0], n[w][2] - n.p[1]) > 9)) n[w] = mundo(d);
    return a = n;
  });
}
const arr = x => Array.isArray(x);
// inclinação da curva numa chave: média das vizinhas, zerada quando o movimento muda de lado (não passa do ponto sozinho)
function incl(ks, i, c, j) {
  const g = k => j < 0 ? k[c] : k[c][j]; if (i <= 0 || i >= ks.length - 1) return 0;
  const a = ks[i - 1], b = ks[i], d = ks[i + 1], s0 = (g(b) - g(a)) / (b.t - a.t), s1 = (g(d) - g(b)) / (d.t - b.t);
  if (s0 * s1 <= 0 || d.ease === 'in') return 0; return 2 * s0 * s1 / (s0 + s1);
}
function canal(ks, c, t) {
  t = Math.max(ks[0].t, Math.min(ks[ks.length - 1].t, t - (LAG[c] || 0)));
  let i = 0; while (i < ks.length - 2 && ks[i + 1].t <= t) i++;
  const a = ks[i], b = ks[i + 1], dt = b.t - a.t, u = Math.max(0, Math.min(1, (t - a.t) / dt));
  const um = j => { const x = j < 0 ? a[c] : a[c][j], y = j < 0 ? b[c] : b[c][j]; if (b.ease !== 'flui') return x + (y - x) * EASE[b.ease](u);
    const m0 = incl(ks, i, c, j) * dt, m1 = incl(ks, i + 1, c, j) * dt, q = u * u, w = q * u; return (2 * w - 3 * q + 1) * x + (w - 2 * q + u) * m0 + (3 * q - 2 * w) * y + (w - q) * m1; };
  const v = arr(a[c]) ? a[c].map((_, j) => um(j)) : um(-1);
  if (c === 'wr' || c === 'wl') { const d = Math.hypot(b[c][0] - a[c][0], b[c][2] - a[c][2]); if (a[c][1] < .1 && b[c][1] < .1 && d > .5 && !b.arrasta) v[1] += Math.min(3.2, d * .3) * Math.sin(Math.PI * u); }
  return v;
}
// olha: ponto (o outro lutador) pra onde a cabeça se vira
function solve(ks, t, olha) {
  const p = {}; for (const c of NUM) p[c] = canal(ks, c, t);
  const H = V(p.p[0], p.h, p.p[1]), Q = qE(p.gi, p.yaw, p.ro), HY = Q.clone().multiply(qE(0, p.cy * .4, 0)), R = Q.clone().multiply(qE(p.lean, p.cy, p.tilt)), Y = Q.clone().multiply(qE(0, p.cy, 0));
  const J = s => V(s * 1.9, 0, 0).applyQuaternion(HY).add(H), F = { r: V(...p.wr), l: V(...p.wl) };
  if (p.ar < .5) { let desce = 0; for (let n = 0; n < 6; n++) for (const [f, s] of [[F.r, -1], [F.l, 1]]) { if (f.y > 4) continue; const j = J(s), h = Math.hypot(j.x - f.x, j.z - f.z), m = Math.sqrt(Math.max(0, 144 - h * h)), e = Math.min(j.y - f.y - m - .4, 4.5 - desce); if (e > 0) { H.y -= e; desce += e; } } }
  const M = (pos, q) => ({ pos, q }), at = (x, y, z) => V(x, y, z).applyQuaternion(R).add(H), out = { p, H, Q };
  out.body = M(at(0, 12, 0), R);
  let vira = 0; if (olha) { const w = Math.atan2(olha.x - H.x, olha.z - H.z) / D; vira = 57.3 * Math.sin((w - p.yaw - p.cy) * D) * (1 - Math.min(1, Math.abs(p.gi) / 50)); if (Math.cos((w - p.yaw - p.cy) * D) < 0) vira = Math.sign(vira) * 57.3;  vira *= 1 - p.sv; }
  out.head = M(at(0, 12, 0), Q.clone().multiply(qE(p.hp, p.cy + vira + p.hx, p.hz)));
  // a perna sai da posição em pé pelo menor giro: nunca vira de lado sozinha no meio do chute
  const membro = (top, d) => { const base = V(0, -1, 0).applyQuaternion(HY); return M(top, new T.Quaternion().setFromUnitVectors(base, d.clone().normalize()).multiply(HY)); };
  for (const [n, k, s, loc, st] of [['legR', 'r', -1, p.kr, p.yr], ['legL', 'l', 1, p.kl, p.yl]]) {
    const j = J(s), f = F[k].clone().lerp(V(...loc).applyQuaternion(Q).add(H), Math.max(0, Math.min(1, p.ar)));
    const fw = V(0, 0, 1).applyQuaternion(HY), d0 = j.distanceTo(f), bend = Math.max(0, Math.min(1, (12 - d0) / 4));
    const knee = j.clone().addScaledVector(fw, 2.4 * bend), up = knee.clone().sub(f); if (up.lengthSq() < .01) up.set(0, 1, 0); up.normalize();
    let top = f.clone().addScaledVector(up, 12 * st), d = up.clone().negate();
    const g = top.clone().sub(j), gl = g.length(), MAX = f.y < .05 ? 5.5 : 3.4;
    if (gl > MAX) { top.addScaledVector(g, -(gl - MAX) / gl); if (top.y + d.y * 12 < 0 && top.y < 12 && top.y > 0) { const h = V(d.x, 0, d.z); if (h.length() < .15) h.copy(fw).multiplyScalar(-1); h.normalize(); const y = -top.y / 12; d = h.multiplyScalar(Math.sqrt(1 - y * y)).setY(y); } f.copy(top).addScaledVector(d, 12 * st); }
    out[n] = membro(top, d); Object.assign(out[n], { foot: f, hip: j, x: st, gap: top.distanceTo(j), knee: j.clone().lerp(f, .5).addScaledVector(fw, 5 * bend) });
  }
  for (const [n, a, e, s, x] of [['armR', p.ra, p.re, -1, p.xr], ['armL', p.la, p.le, 1, p.xl]]) {
    const sh = at(s * 5, 10, 0), d = dir(...a).applyQuaternion(Y), top = sh.clone().add(V(0, -1.6, -1.8).applyQuaternion(Y).multiplyScalar(e));
    out[n] = M(top, Y.clone().multiply(qE(-(90 + a[1]), -a[0], 0))); Object.assign(out[n], { sh, x, hand: top.clone().addScaledVector(d, 10 * x), elbow: top.clone().addScaledVector(d, 4.5 * x) });
  }
  out.Y = Y; return out;
}
// pontos do corpo do outro (superfície virada pra quem bate)
function ponto(s, nome, de) {
  if (arr(nome)) return V(...nome);
  const b = (x, y, z) => V(x, y, z).applyQuaternion(s.body.q).add(s.body.pos), hd = (x, y, z) => V(x, y, z).applyQuaternion(s.head.q).add(s.head.pos);
  const [c, r] = { cara: () => [hd(0, 3.5, 0), 4], queixo: () => [hd(0, .4, 2), 1.6], topo: () => [hd(0, 8, 0), .3], peito: () => [b(0, -3.5, 0), 2.6], barriga: () => [b(0, -8, 0), 2.6], costas: () => [b(0, -5, 0), 2.6], costela: () => [b(0, -7, 0), 3.4],
    guarda: () => [s.armR.hand.clone().add(s.armL.hand).multiplyScalar(.5), 2.2], bracoR: () => [s.armR.elbow.clone(), 2.2], bracoL: () => [s.armL.elbow.clone(), 2.2], punhoR: () => [s.armR.hand.clone(), 1], punhoL: () => [s.armL.hand.clone(), 1], canela: () => [s.legL.foot.clone().setY(3), 2], peR: () => [s.legR.foot.clone(), 1] }[nome]();
  const n = de.clone().sub(c); if (nome === 'queixo' || nome === 'topo') return c; const eixo = V(0, 1, 0).applyQuaternion(s.body.q); n.addScaledVector(eixo, -n.dot(eixo) * .9); return c.addScaledVector(n.normalize(), r);
}
const MIRA = { mr: ['armR', 10], ml: ['armL', 10], cr: ['legR', 12], cl: ['legL', 12] };
function monta(c) {
  const L = { A: c.A, B: c.B }, off = { A: c.A.map(() => [0, 0]), B: c.B.map(() => [0, 0]) }, ks = {}; const faz = q => ks[q] = prepara(L[q], off[q]); faz('A'); faz('B');
  const par = (q, t) => { const o = q === 'A' ? 'B' : 'A', h = canal(ks[o], 'p', t), g = canal(ks[q], 'p', t); return [solve(ks[q], t, V(h[0], 0, h[1])), solve(ks[o], t, V(g[0], 0, g[1]))]; };
  const miras = []; for (const q of 'AB') L[q].forEach((k, i) => { for (const m in MIRA) if (k[m]) miras.push({ q, i, m, t: k.t, alvo: k[m] }); }); miras.sort((a, b) => a.t - b.t);
  const aplica = z => { const [s, o] = par(z.q, z.t), k = ks[z.q][z.i], [n, comp] = MIRA[z.m];
    if (z.m[0] === 'm') { const P = ponto(o, z.alvo, s[n].sh), d = P.clone().sub(s[n].sh), l = d.clone().applyQuaternion(s.Y.clone().invert()).normalize(), c = [-Math.atan2(l.x, l.z) / D, Math.asin(Math.max(-1, Math.min(1, l.y))) / D], ch = z.m === 'mr' ? 'ra' : 'la', dono = ch === 'ra' ? 're' : 'le';
      // as chaves seguintes que só seguravam o braço seguram o braço mirado
      const velho = k[ch]; for (let j = z.i; j < ks[z.q].length && (j === z.i || ks[z.q][j][ch] === velho); j++) ks[z.q][j][ch] = c; k[dono] = 0; return { P, falta: d.length() - comp * k[z.m === 'mr' ? 'xr' : 'xl'], d }; }
    const P = ponto(o, z.alvo, s[n].hip), d = P.clone().sub(s[n].hip), w = z.m === 'cr' ? 'wr' : 'wl', kk = z.m === 'cr' ? 'kr' : 'kl'; k[w] = P.toArray(); k[kk] = d.clone().applyQuaternion(s.Q.clone().invert()).add(V(z.m === 'cr' ? -1.9 : 1.9, 0, 0)).toArray(); if (k.ar) k[kk] = P.clone().sub(s.H).applyQuaternion(s.Q.clone().invert()).toArray();
    return { P, falta: d.length() - comp * k[z.m === 'cr' ? 'yr' : 'yl'], d }; };
  // quem bate chega (ou recua) até o punho encostar: o lugar dele na chave do golpe é acertado aqui
  for (const z of miras) for (let n = 0; n < 5; n++) { const r = aplica(z), h = Math.hypot(r.d.x, r.d.z), L0 = r.d.length() - r.falta - .4, quer = Math.sqrt(Math.max(0, L0 * L0 - r.d.y * r.d.y)); z.falta = r.falta; let m = Math.max(-7, Math.min(7, h - quer)); if (L[z.q][z.i].fixo || Math.abs(m) < .05) break; const o = off[z.q][z.i]; o[0] += r.d.x / (h || 1) * m; o[1] += r.d.z / (h || 1) * m; faz(z.q); for (const y of miras) if (y.t <= z.t && y !== z) aplica(y); }
  for (const z of miras) z.falta = aplica(z).falta;
  return { ks, miras, off, em: t => { const [A, B] = par('A', t); return { A, B }; } };
}
const api = { monta, solve, canal, ponto, dir }; if (typeof module !== 'undefined') module.exports = api; else root.Luta = api;
})(typeof window !== 'undefined' ? window : globalThis);
