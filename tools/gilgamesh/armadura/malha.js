// Armadura do Gilgamesh em malha low poly. Unidade = 1 pixel do boneco 64x64, y pra cima, frente em +z.
// Cada peça fica presa num osso (torso, hip, head, armR, armL, legR, legL, saia) e é uma lista de triângulos com cor por face.
// Nível 0 = completa; 1, 2 e 3 = com menos polígonos (menos lados e menos enfeite, a silhueta é a mesma).
const AU = { au: 0xf0ab1c, lt: 0xffdc6e, hi: 0xfff0b4, dk: 0xbd7512, ed: 0x6f3d08, br: 0x94591c, blu: 0x2b5cc4, bluD: 0x17377f, red: 0xc4172a, redD: 0x7c0c1a };
const PI = Math.PI;
class Malha {
  constructor() { this.pos = []; this.col = []; this.n = 0; this.id = 0; this.lasca = []; } // lasca = em que pedaço cada triângulo voa quando quebra
  tri(a, b, c, col, k = 1) { // k = sombra pintada na face
    const C = new THREE.Color(col); this.pos.push(...a, ...b, ...c); for (let i = 0; i < 3; i++) this.col.push(C.r * k, C.g * k, C.b * k); this.n++; this.lasca.push(this.id);
  }
  quad(a, b, c, d, col, k) { this.tri(a, b, c, col, k); this.tri(a, c, d, col, k); }
  move(from, m) { const v = new THREE.Vector3(); for (let i = from; i < this.pos.length; i += 3) { v.set(this.pos[i], this.pos[i + 1], this.pos[i + 2]).applyMatrix4(m); this.pos[i] = v.x; this.pos[i + 1] = v.y; this.pos[i + 2] = v.z; } }
}
const mat = (x, y, z, rx = 0, ry = 0, rz = 0) => new THREE.Matrix4().makeRotationFromEuler(new THREE.Euler(rx * PI / 180, ry * PI / 180, rz * PI / 180)).setPosition(x, y, z);
// anel: caixa de cantos arredondados (a, b = meia largura; p alto = mais quadrada)
function anel(n, y, a, b, o = {}) {
  const { cx = 0, cz = 0, p = 7, f0 = null, f1 = null, fn = null } = o, r = [], full = f0 === null;
  for (let i = 0; i < (full ? n : n + 1); i++) {
    const t = full ? (i + .5) / n * 2 * PI : (f0 + (f1 - f0) * i / n) * PI / 180, c = Math.cos(t), s = Math.sin(t), e = 2 / p;
    let q = [cx + a * Math.sign(c) * Math.abs(c) ** e, y, cz + b * Math.sign(s) * Math.abs(s) ** e]; if (fn) q = fn(q, t); r.push(q);
  }
  r.full = full; return r;
}
const meio = r => r.reduce((s, q) => [s[0] + q[0] / r.length, s[1] + q[1] / r.length, s[2] + q[2] / r.length], [0, 0, 0]);
const sub = (a, b) => [a[0] - b[0], a[1] - b[1], a[2] - b[2]], cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]], dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
// liga anéis em sequência; cores[i] = cor da faixa entre o anel i e o i+1
function casca(M, rs, cores, o = {}) {
  const id0 = M.id + 1;
  for (let i = 0; i < rs.length - 1; i++) { const A = rs[i], B = rs[i + 1], n = A.length, m = A.full ? n : n - 1, mid = o.eixo || meio([...A, ...B]);
    for (let j = 0; j < m; j++) { M.id = id0 + Math.floor(j / m * 4); const k = (j + 1) % n, a = A[j], b = A[k], c = B[k], d = B[j]; let q = [a, b, c, d];
      const ce = meio(q), N = cross(sub(c, a), sub(d, b)); const up = o.vira ? o.vira[i] : null; const s = up ? N[1] * up : dot(N, sub(ce, mid)); if (s < 0) q = [d, c, b, a];
      M.quad(...q, typeof cores[i] === 'function' ? cores[i](j, m) : cores[i]); } }
}
function tampa(M, r, up, col) { const c = meio(r); for (let j = 0; j < r.length; j++) { const a = r[j], b = r[(j + 1) % r.length]; dot(cross(sub(a, c), sub(b, c)), [0, up, 0]) > 0 ? M.tri(c, a, b, col) : M.tri(c, b, a, col); } }
// chapa: contorno 2D (x,y), borda chanfrada clara, miolo com quina central
let simples = false; // no nível mais leve a chapa perde o chanfro: a borda clara vai pro lado
function chapa(M, pts, m, o = {}) {
  const { h = .7, bis = .35, col = AU.au, lado = AU.dk, borda = AU.lt, crista = .35 } = o, chan = simples ? false : o.chan !== false, from = M.pos.length;
  let ar = 0; pts.forEach((p, i) => { const q = pts[(i + 1) % pts.length]; ar += p[0] * q[1] - q[0] * p[1]; }); if (ar < 0) pts = [...pts].reverse();
  const c = [0, 0]; pts.forEach(p => { c[0] += p[0] / pts.length; c[1] += p[1] / pts.length; });
  const ins = pts.map(p => { const d = [p[0] - c[0], p[1] - c[1]], L = Math.hypot(...d), k = chan ? Math.max(.2, 1 - bis * 1.35 / L) : 1; return [c[0] + d[0] * k, c[1] + d[1] * k]; });
  M.id++; const n = pts.length; for (let i = 0; i < n; i++) { const j = (i + 1) % n, P = pts[i], Q = pts[j], p = ins[i], q = ins[j], z = chan ? h * .55 : h;
    M.quad([P[0], P[1], 0], [Q[0], Q[1], 0], [Q[0], Q[1], z], [P[0], P[1], z], simples ? borda : lado);
    if (chan) M.quad([P[0], P[1], z], [Q[0], Q[1], z], [q[0], q[1], h], [p[0], p[1], h], borda);
    M.tri([p[0], p[1], h], [q[0], q[1], h], [c[0], c[1], h + crista], col); }
  if (o.fundo) { for (let i = 1; i < n - 1; i++) M.tri([...pts[0], 0], [...pts[i + 1], 0], [...pts[i], 0], AU.br); }
  if (o.extra) o.extra(M);
  M.move(from, m);
}
function gema(M, x, y, z, w, h, d, m, col = AU.red) { // losango facetado
  M.id++;
  const from = M.pos.length, P = [[w, 0, 0], [0, h, 0], [-w, 0, 0], [0, -h, 0]], T = [0, 0, d]; const cs = [AU.redD, 0xff5a62, col, AU.redD];
  for (let i = 0; i < 4; i++) M.tri(P[i], P[(i + 1) % 4], T, col === AU.red ? [col, 0xff6068, col, AU.redD][i] : col); M.move(from, new THREE.Matrix4().multiplyMatrices(m || mat(0, 0, 0), mat(x, y, z)));
}
function risco(M, x0, y0, x1, y1, z, w, col) { const dx = x1 - x0, dy = y1 - y0, L = Math.hypot(dx, dy), nx = -dy / L * w / 2, ny = dx / L * w / 2; M.quad([x0 - nx, y0 - ny, z], [x1 - nx, y1 - ny, z], [x1 + nx, y1 + ny, z], [x0 + nx, y0 + ny, z], col); }

function armadura(nv = 0) {
  simples = nv > 2; const P = {}, osso = k => P[k] || (P[k] = new Malha()), N = [20, 14, 8, 8][nv], S = [16, 10, 8, 8][nv], fino = nv < 2, detalhe = nv < 1;
  const { au, lt, hi, dk, ed, br, blu, bluD } = AU;
  // ---------- couraça ----------
  let M = osso('peito');
  const NC = [24, 18, 12, 10][nv];
  // o peito estufa na frente em dois blocos, com vinco no meio, e o decote desce em V
  const pt = (q, t) => { const [x, y, z] = q; if (z > 0) { const f = Math.max(0, Math.sin(t)); const pec = .3 * Math.exp(-(((Math.abs(x) - 2.1) / 1.7) ** 2)) * Math.exp(-(((y - 9.4) / 2.1) ** 2)); return [x, y > 11.4 ? y - .9 * Math.exp(-((x / 1.7) ** 2)) : y, z + pec * f]; } return q; };
  const C = (y, a, b) => anel(NC, y, a, b, { p: 6, fn: pt });
  const cr = nv < 2 ? [C(12.35, 3.3, 2.1), C(12.3, 4.2, 2.5), C(11.7, 4.65, 2.85), C(9.6, 4.8, 3), C(7.6, 4.65, 2.85), C(6.5, 4.45, 2.6), C(6.25, 4.15, 2.3)] : [C(12.35, 3.3, 2.1), C(11.9, 4.6, 2.8), C(9.4, 4.8, 3), C(6.5, 4.45, 2.6), C(6.25, 4.15, 2.3)];
  casca(M, cr, nv < 2 ? [dk, lt, au, au, au, lt] : [dk, lt, au, au].concat(lt).slice(0, 4));
  // placas dos peitorais
  [-1, 1].forEach(s => { const pts = [[.1, 1.55], [3.4, 1.8], [4.15, .2], [3.75, -1.75], [.1, -2.6]].map(([x, y]) => [x * s, y]);
    chapa(M, pts, mat(0, 9.6, 3.2, -4, s * 7, 0), { h: .9, bis: .42, crista: nv < 2 ? .15 : .06, extra: detalhe ? m => { for (let i = 0; i < 3; i++) risco(m, s * 1.1, .8 - i * .75, s * (3.1 - i * .2), .9 - i * .75, 1.13, .2, ed); } : null }); });
  chapa(M, [[0, 1.25], [.85, 0], [0, -1.25], [-.85, 0]], mat(0, 10.75, 3.75), { h: .7, bis: .3, crista: 0, col: ed, chan: fino }); gema(M, 0, 10.75, 4.42, .62, .92, .5);
  // barriga: três lâminas uma por cima da outra, a de cima com friso azul
  const lam = (y0, y1, a0, a1, b, friso) => { const L = (y, a, k = 0) => anel(N, y, a, b + k, { p: 6 }); const h = y0 - y1;
    if (friso && nv < 3) casca(M, [L(y0, a0 - .15, -.1), L(y0 - h * .22, a0 + .05), L(y0 - h * .3, a0 - .08, -.12), L(y0 - h * .68, a1 - .06, -.12), L(y0 - h * .76, a1 + .07), L(y1, a1 - .1, -.1)], [lt, ed, blu, ed, dk]);
    else casca(M, [L(y0, a0 - .15, -.1), L(y0 - h * .4, a0 + .1, .05), L(y1, a1 - .1, -.1)], [lt, au]); };
  M = osso('barriga');
  if (nv > 2) lam(6.5, 3.2, 4.35, 4.35, 2.55, false); else { lam(6.55, 4.75, 4.3, 4.2, 2.5, true); lam(4.95, 3.15, 4.4, 4.35, 2.55, false); } lam(3.35, 1.3, 4.5, 4.5, 2.62, false);
  if (fino) [5.65, 4.05, 2.4].forEach((y, i) => chapa(M, [[0, .75], [.7, 0], [0, -.75], [-.7, 0]], mat(0, y, 2.45 + i * .05), { h: .45, bis: .2, crista: .15, chan: false, col: lt }));
  // gola alta: abre pra fora atrás da cabeça, com três pontas
  M = osso('gola');
  { const G = [12, 10, 8, 6][nv], pico = (q, t, k) => { const u = (t / PI * 180 - 270) / 118; return [q[0], q[1] + k * (1.5 * Math.max(0, 1 - Math.abs(u)) ** 1.4 + (Math.abs(u) > .97 ? .5 : 0)), q[2]]; };
    const g = (y, a, b, k, cz = 0) => anel(G, y, a + (nv > 1 ? .2 : 0), b + (nv > 1 ? .15 : 0), { p: 5, f0: 152, f1: 388, cz, fn: (q, t) => pico(q, t, k) });
    casca(M, [g(11.3, 4.5, 2.8, 0), g(11.9, 5.05, 4.75, 0, -.1), g(13.5, 5.3, 5.2, .75), g(13.9, 5.45, 5.4, 1)], [dk, au, lt], { eixo: [0, 12.5, 0] });
    casca(M, [g(13.9, 5.45, 5.4, 1), g(13.9, 5.1, 5, .9)], [hi], { vira: [1] });
    casca(M, [g(13.9, 5.1, 5, .9), g(12, 4.8, 4.5, 0)], [dk], { eixo: [0, 12.5, -40] }); }
  // ---------- cinto, fivela e saiote ----------
  M = osso('cinto');
  { const B = (y, a, b) => anel(N, y, a, b, { p: 6 });
    casca(M, nv < 3 ? [B(1.7, 4.35, 2.5), B(1.55, 4.75, 2.95), B(1.05, 4.85, 3.05), B(.95, 4.7, 2.9), B(.15, 4.7, 2.9), B(.05, 4.85, 3.05), B(-.45, 4.75, 2.95), B(-.6, 4.3, 2.5)] : [B(1.7, 4.35, 2.5), B(1.4, 4.85, 3), B(-.4, 4.85, 3), B(-.6, 4.3, 2.5)], nv < 3 ? [hi, lt, ed, blu, ed, au, dk] : [lt, au, dk]);
    if (detalhe) for (let i = -1; i <= 1; i += 2) for (let k = 0; k < 2; k++) chapa(M, [[0, .42], [.3, 0], [0, -.42], [-.3, 0]], mat(i * (2.3 + k * 1.3), .55, 2.8), { h: .3, crista: .12, chan: false, col: lt });
    chapa(M, [[0, 1.75], [1.25, 1], [1.45, -.3], [0, -1.9], [-1.45, -.3], [-1.25, 1]], mat(0, .5, 2.95), { h: .85, bis: .4, crista: .1, chan: true }); gema(M, 0, .45, 3.85, .72, .95, .6); }
  // placas penduradas: cada uma gira com a perna
  const tasso = (k, lista) => { const T = osso(k); lista.forEach(([w, hh, m, col, esc]) => chapa(T, nv > 2 ? [[-w, 0], [w, 0], [w * 1.08, -hh * .68], [0, -hh], [-w * 1.08, -hh * .68]] : [[-w * .92, 0], [w * .92, 0], [w * 1.1, -hh * .35], [w * 1.02, -hh * .75], [0, -hh], [-w * 1.02, -hh * .75], [-w * 1.1, -hh * .35]], m, { h: .55, bis: .42, crista: .4, col: col || au, lado: dk, fundo: true,
    extra: detalhe && esc ? q => { for (let i = 0; i < 3; i++) { const y = -hh * (.3 + i * .14), x = w * (.58 - i * .08); risco(q, -x, y + .25, 0, y - .1, .95, .17, ed); risco(q, 0, y - .1, x, y + .25, .95, .17, ed); } } : null })); };
  [['R', -1], ['L', 1]].forEach(([k, s]) => {
    // origem das placas = altura do cinto
    tasso('tasF' + k, [[1.5, 4.9, mat(s * 2.45, -.1, 2.75, -9, 0, s * 4), au, true]]);
    tasso('tasL' + k, [[1.75, 4.1, mat(s * 4.75, -3, 0, 0, 90 * s, 0).multiply(mat(0, 0, .55, -24, 0, 0)), br], [2.15, 5.2, mat(s * 4.55, .1, 0, 0, 90 * s, 0).multiply(mat(0, 0, 0, -17, 0, 0)), au, true]]);
  });
  // ---------- braços ----------
  [['R', -1], ['L', 1]].forEach(([k, s]) => {
    const cx = s * .5; M = osso('ombro' + k);
    // ombreira: aba larga, corpo redondo e coroa, inclinada pra fora
    const from = M.pos.length, O = (y, a, b, x = 0, p = 3) => anel(N, y, a, b, { p, cx: x }), sx = s * .15;
    if (nv < 3) casca(M, fino ? [O(-1.75, 2.7, 3), O(-1.6, 3.05, 3.35), O(-.35, 2.75, 3)] : [O(-1.7, 2.95, 3.25), O(-.35, 2.75, 3)], fino ? [dk, lt] : [au], {});
    casca(M, fino ? [O(-.75, 3.1, 3.3), O(-.55, 3.7, 3.85), O(.05, 3.6, 3.75), O(.35, 3.2, 3.35), O(1.7, 3.05, 3.2), O(2.7, 2.4, 2.6), O(3.05, 2, 2.2)] : [O(-.7, 3.2, 3.4), O(-.2, 3.7, 3.85), O(.35, 3.2, 3.35), O(1.9, 2.95, 3.1), O(3.05, 2, 2.2)], fino ? [dk, lt, hi, au, au, dk] : [dk, lt, au, au]);
    casca(M, fino ? [O(2.75, 2.1, 2.3), O(2.95, 2.35, 2.55), O(3.35, 2.15, 2.35), O(4.1, 1.2, 1.4)] : [O(2.8, 2.35, 2.55), O(3.3, 2.2, 2.4), O(4.1, 1.1, 1.3)], fino ? [dk, lt, au] : [lt, au]); tampa(M, O(4.1, fino ? 1.2 : 1.1, fino ? 1.4 : 1.3), 1, lt);
    // crista que sobe por fora e a pedra
    chapa(M, [[-1.5, -.9], [1.5, -.9], [1.75, .6], [.8, 1.6], [0, 3.3], [-.8, 1.6], [-1.75, .6]].filter((_, i) => nv < 3 || ![3, 5].includes(i)), mat(s * 2.95, 1.1, 0, 0, 90 * s, 0).multiply(mat(0, 0, 0, 14, 0, 0)), { h: .65, bis: .4, crista: .15, fundo: true });
    gema(M, 0, .55, .68, .62, .95, .5, mat(s * 2.95, 1.1, 0, 0, 90 * s, 0).multiply(mat(0, 0, 0, 14, 0, 0)));
    if (detalhe) [-1, 1].forEach(z => { for (let i = 0; i < 1; i++) { const f2 = M.pos.length; risco(M, -.9 + i * .1, .75 + i * .6, .9 - i * .1, .75 + i * .6, 0, .2, ed); M.move(f2, mat(0, 0, z * (3.3 - i * .12), 0, z < 0 ? 180 : 0, 0)); } });
    M.move(from, mat(s * 1.5, 1.35, 0, 0, 0, s * -9));
    M = osso('braco' + k); const A = (y, a, b, z = 0) => anel(S, y, a, b, { cx, cz: z, p: 7 });
    if (nv < 3) casca(M, [A(-1.6, 1.95, 2.45), A(-1.75, 2.15, 2.65), A(-2.75, 2.15, 2.65), A(-2.95, 1.95, 2.45)], [lt, blu, dk]);
    // braçadeira: larga no cotovelo, aperta no punho
    casca(M, nv < 2 ? [A(-4.1, 2.05, 2.55), A(-4.25, 2.6, 3.1), A(-4.95, 2.5, 3), A(-5.1, 2.25, 2.75), A(-7.7, 2.1, 2.6), A(-7.85, 2.3, 2.8), A(-8.45, 2.3, 2.8), A(-8.6, 2.05, 2.55)] : [A(-4.1, 2.05, 2.55), A(-4.3, 2.6, 3.1), A(-5.1, 2.3, 2.8), A(-7.8, 2.1, 2.6), A(-8.5, 2.3, 2.8)], nv < 2 ? [hi, lt, dk, au, dk, lt, dk] : [hi, lt, au, lt]);
    chapa(M, [[-1.35, -1.9], [1.35, -1.9], [1.55, .5], [0, 2.7], [-1.55, .5]], mat(cx + s * 1.95, -5.9, 0, 0, 90 * s, 0).multiply(mat(0, 0, 0, 9, 0, 0)), { h: .6, bis: .38, crista: .35, fundo: true, extra: detalhe ? q => { risco(q, 0, -1.3, 0, 1.5, 1.03, .18, ed); } : null });
    if (fino) gema(M, 0, -.1, .85, .42, .65, .35, mat(cx + s * 1.95, -5.9, 0, 0, 90 * s, 0).multiply(mat(0, 0, 0, 9, 0, 0)), blu);
    // manopla
    casca(M, [A(-8.75, 1.95, 2.45), A(-8.95, 2.1, 2.6), A(-10.05, 2, 2.5), A(-10.2, 1.7, 2.2)], [au, br, dk]); tampa(M, A(-10.2, 1.7, 2.2), -1, br);
    if (fino) chapa(M, [[-1.7, .5], [1.7, .5], [1.5, -.6], [-1.5, -.6]], mat(cx + s * 1.9, -9.4, 0, 0, 90 * s, 0), { h: .45, bis: .22, crista: .1, chan: false, col: au });
  });
  // ---------- pernas ----------
  [['R', -1], ['L', 1]].forEach(([k, s]) => {
    M = osso('perna' + k); const cx = s * .22, L = (y, a, b, z = 0, q = 0) => anel(S, y, a, b, { cx, cz: z, p: 7, fn: q ? v => v[2] > 1 ? [v[0], v[1], v[2] + q * Math.max(0, 1 - Math.abs(v[0] - cx) / 1.9)] : v : null });
    casca(M, nv < 2 ? [L(-1.1, 2.2, 2.45), L(-1.25, 2.4, 2.65), L(-3.7, 2.35, 2.6), L(-3.85, 2.5, 2.75), L(-4.35, 2.45, 2.7), L(-4.5, 2.2, 2.45)] : nv < 3 ? [L(-1.2, 2.4, 2.65), L(-3.7, 2.35, 2.6), L(-4.4, 2.5, 2.75)] : [L(-1.2, 2.4, 2.65), L(-5.1, 2.4, 2.7)], nv < 2 ? [lt, au, dk, lt, dk] : [au, lt]);
    casca(M, nv < 3 ? [L(-5, 2.25, 2.5), L(-5.15, 2.5, 2.8), L(-6.25, 2.5, 2.8), L(-6.4, 2.25, 2.5)] : [L(-5.05, 2.5, 2.8), L(-6.35, 2.45, 2.75)], nv < 3 ? [lt, dk, dk] : [dk]);
    chapa(M, [[0, 2.1], [1.35, .55], [1.15, -.9], [0, -1.7], [-1.15, -.9], [-1.35, .55]].filter((_, i) => nv < 3 || i !== 2 && i !== 4), mat(cx, -5.5, 2.65, -6, 0, 0), { h: .85, bis: .42, crista: .55, col: lt, borda: au, fundo: true });
    // caneleira com quina na frente
    casca(M, nv < 2 ? [L(-6.85, 2.3, 2.55), L(-7, 2.55, 2.85, 0, .45), L(-7.5, 2.5, 2.8, 0, .5), L(-10.1, 2.35, 2.6, 0, .4), L(-10.6, 2.45, 2.7, 0, .3)] : [L(-6.95, 2.55, 2.85, 0, .45), L(-10.1, 2.35, 2.6, 0, .4), L(-10.6, 2.45, 2.7, 0, .3)], nv < 2 ? [hi, lt, au, lt] : [au, lt]);
    if (detalhe) [-1, 1].forEach(i => { for (let j = 0; j < 2; j++) { const f = M.pos.length; risco(M, -.75, 0, .75, i * .35, 0, .2, ed); M.move(f, mat(cx + i * 1.15, -8.4 - j * .85, 3.13 - j * .03, 0, i * 9, 0)); } });
    // bota: bico pra frente
    const F = (y, a, b, z, q) => anel(S, y, a, b, { cx, cz: z, p: 6, fn: v => v[2] > 1 ? [cx + (v[0] - cx) * .86, v[1] - .0, v[2] + q * Math.max(0, 1 - Math.abs(v[0] - cx) / 2.1)] : v });
    casca(M, [F(-10.4, 2.3, 2.55, 0, 0), F(-10.75, 2.55, 2.85, .1, .3), F(-11.35, 2.6, 3.2, .45, .9), F(-12, 2.6, 3.3, .5, 1)], [dk, br, au]); tampa(M, F(-12, 2.6, 3.3, .5, 1), -1, ed);
  });
  // ---------- brincos ----------
  M = osso('head');
  [-1, 1].forEach(s => { chapa(M, [[-.45, 1], [.45, 1], [.6, -1.1], [0, -1.8], [-.6, -1.1]], mat(s * 4.65, .3, .4, 0, 90 * s, 0), { h: .4, bis: .2, crista: .15, fundo: true, chan: fino }); gema(M, 0, 1.45, .1, .5, .55, .45, mat(s * 4.65, .3, .4, 0, 90 * s, 0)); });
  return P;
}
// saia de pano: uma folha só, de quadril a quadril por trás, com pregas. col x lin por nível
const PANO = [[18, 6], [14, 5], [10, 4], [8, 2]];
