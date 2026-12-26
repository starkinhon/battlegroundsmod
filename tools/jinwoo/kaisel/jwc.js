// Le e escreve os arquivos do Jinwoo (fx/jw/clipes/*.jwc e malhas.bin) sem perder nada: o que nao for trocado volta igual.
const fs = require('fs');
class R {
  constructor(b) { this.b = b; this.n = 0; } u8() { return this.b[this.n++]; } i32() { this.n += 4; return this.b.readInt32BE(this.n - 4); } f() { this.n += 4; return this.b.readFloatBE(this.n - 4); }
  v() { let x = 0, k = 0, q; do { q = this.b[this.n++]; x += (q & 127) * 2 ** k; k += 7; } while (q & 128); return x; } z() { const u = this.v(); return u & 1 ? -(u + 1) / 2 : u / 2; }
  s() { const l = this.v(); this.n += l; return this.b.toString('utf8', this.n - l, this.n); } raw(l) { this.n += l; return this.b.subarray(this.n - l, this.n); }
}
class W {
  constructor() { this.b = Buffer.alloc(1 << 16); this.n = 0; } g(k) { if (this.n + k > this.b.length) { const c = Buffer.alloc(Math.max(this.b.length * 2, this.n + k)); this.b.copy(c, 0, 0, this.n); this.b = c; } }
  u8(v) { this.g(1); this.b[this.n++] = v & 255; } i32(v) { this.g(4); this.b.writeInt32BE(v | 0, this.n); this.n += 4; } f(v) { this.g(4); this.b.writeFloatBE(v, this.n); this.n += 4; }
  v(v) { do { const x = v % 128; v = Math.floor(v / 128); this.u8(v ? x | 128 : x); } while (v); } z(v) { this.v(v < 0 ? -v * 2 - 1 : v * 2); } s(t) { const q = Buffer.from(t, 'utf8'); this.v(q.length); this.raw(q); }
  raw(q) { this.g(q.length); Buffer.from(q.buffer, q.byteOffset, q.byteLength).copy(this.b, this.n); this.n += q.length; } end() { return Buffer.from(this.b.subarray(0, this.n)); }
}
// um canal: {c} parado, ou {t, v} com os pontos da linha
function canal(r) { if (!r.u8()) return { c: r.f() }; const n = r.v(), lo = r.f(), d = r.f(), t = [], v = [], u = []; let p = 0; for (let i = 0; i < n; i++) t.push(p += r.v()); p = 0; for (let i = 0; i < n; i++) { u.push(p += r.z()); v.push(lo + p / 65535 * d); } return { t, v, u, lo, d }; }
function poe(w, q) { if (!q.t) { w.u8(0); w.f(q.c); return; } const n = q.t.length; let lo = q.lo, d = q.d, u = q.u; if (!u) { lo = Math.min(...q.v); d = Math.max(...q.v) - lo; const f = Math.fround(lo), e = Math.fround(d); u = q.v.map(x => Math.round((x - f) / (e || 1) * 65535)); } w.u8(1); w.v(n); w.f(lo); w.f(d); let p = 0; q.t.forEach(t => { w.v(t - p); p = t; }); p = 0; u.forEach(x => { w.z(x - p); p = x; }); }
const em = (q, f) => { if (!q.t) return q.c; const n = q.t.length - 1; if (f <= q.t[0]) return q.v[0]; if (f >= q.t[n]) return q.v[n]; let a = 0, b = n; while (b - a > 1) { const m = a + b >> 1; if (q.t[m] <= f) a = m; else b = m; } return q.v[a] + (q.v[b] - q.v[a]) * (f - q.t[a]) / (q.t[b] - q.t[a]); };
// a linha com o minimo de pontos, errando no maximo tol
function linha(v, tol) { const n = v.length; let lo = Infinity, hi = -Infinity; v.forEach(x => { lo = Math.min(lo, x); hi = Math.max(hi, x); }); if (hi - lo <= tol) return { c: (lo + hi) / 2 }; const K = new Uint8Array(n), st = [[0, n - 1]]; K[0] = K[n - 1] = 1; while (st.length) { const [a, b] = st.pop(); let m = tol, w = -1; for (let i = a + 1; i < b; i++) { const d = Math.abs(v[a] + (v[b] - v[a]) * (i - a) / (b - a) - v[i]); if (d > m) { m = d; w = i; } } if (w > 0) { K[w] = 1; st.push([a, w], [w, b]); } } const t = [], q = []; for (let i = 0; i < n; i++) if (K[i]) { t.push(i); q.push(v[i]); } return { t, v: q }; }
function leClipe(b) {
  const r = new R(b), c = {}; if (r.i32() !== 0x4a574332) throw Error('nao e clipe'); c.sombra = r.s(); c.solto = r.u8(); c.corpo = r.f(); c.quadros = r.i32();
  c.atores = Array.from({ length: r.u8() }, () => { const a = { nome: r.s(), de: r.v(), n: r.v() }; a.c = Array.from({ length: r.u8() }, () => canal(r)); return a; });
  const guarda = []; c.tr = Array.from({ length: r.v() }, () => { const t = { mat: r.v(), geo: r.v(), dono: r.s(), ro: r.f(), de: r.v(), n: r.v() }; t.g = Array.from({ length: r.v() }, () => { const g = { u: r.s() }; if (r.u8() === 1) g.c = guarda[r.v()]; else { g.c = Array.from({ length: r.v() }, () => canal(r)); guarda.push(g.c); } return g; }); return t; });
  c.resto = r.b.subarray(r.n); return c;
}
function escreveClipe(c) {
  const w = new W(); w.i32(0x4a574332); w.s(c.sombra); w.u8(c.solto); w.f(c.corpo); w.i32(c.quadros); w.u8(c.atores.length); c.atores.forEach(a => { w.s(a.nome); w.v(a.de); w.v(a.n); w.u8(a.c.length); a.c.forEach(q => poe(w, q)); });
  const ja = new Map(); w.v(c.tr.length); c.tr.forEach(t => { w.v(t.mat); w.v(t.geo); w.s(t.dono); w.f(t.ro); w.v(t.de); w.v(t.n); w.v(t.g.length); t.g.forEach(g => { w.s(g.u); if (ja.has(g.c)) { w.u8(1); w.v(ja.get(g.c)); return; } ja.set(g.c, ja.size); w.u8(0); w.v(g.c.length); g.c.forEach(q => poe(w, q)); }); }); w.raw(c.resto); return w.end();
}
// malhas.bin: cada malha fica como bytes crus e um resumo; troca-se a que interessa
function leMalhas(b) {
  const r = new R(b); if (r.i32() !== 0x4a574d32) throw Error('nao e malhas'); return Array.from({ length: r.v() }, () => { const a = r.n, g = { nome: r.s(), nv: r.v(), at: [] }; let k = r.v(); const ix = r.u8(); while (k--) { const at = { nome: r.s(), n: r.u8(), tipo: r.u8() }; g.at.push(at); if (at.tipo & 2) continue; at.cont = r.v(); for (let j = 0; j < at.n; j++) r.raw(8 + at.cont * 2); } g.lods = []; if (ix) for (let l = r.u8(); l > 0; l--) { const m = r.v(); g.lods.push(m); for (let i = 0; i < m; i++) r.v(); } g.cru = b.subarray(a, r.n); return g; });
}
// g: {nome, nv, at: {nome: {n, inst, d}}, lods: [Uint32Array]}, ja com os indices na ordem dos vertices
function escreveMalha(g) {
  const w = new W(); w.s(g.nome || ''); w.v(g.nv); const A = Object.entries(g.at); w.v(A.length); w.u8(1);
  A.forEach(([k, a]) => { const n = a.d.length / a.n; w.s(k); w.u8(a.n); w.u8(a.inst ? 1 : 0); w.v(n); for (let j = 0; j < a.n; j++) { let lo = Infinity, hi = -Infinity; for (let i = 0; i < n; i++) { const x = a.d[i * a.n + j]; lo = Math.min(lo, x); hi = Math.max(hi, x); } w.f(lo); w.f(hi - lo); const hb = Buffer.alloc(n), lb = Buffer.alloc(n); let p = 0; for (let i = 0; i < n; i++) { const u = Math.round((a.d[i * a.n + j] - lo) / (hi - lo || 1) * 65535), dd = (u - p) & 65535; p = u; const zz = dd < 32768 ? dd * 2 : (65536 - dd) * 2 - 1; hb[i] = zz >> 8; lb[i] = zz & 255; } w.raw(hb); w.raw(lb); } });
  w.u8(g.lods.length); g.lods.forEach(l => { w.v(l.length); let p = 0; for (const x of l) { w.z(x - p); p = x; } }); return w.end();
}
function escreveMalhas(L) { const w = new W(); w.i32(0x4a574d32); w.v(L.length); L.forEach(g => w.raw(g.cru)); return w.end(); }
module.exports = { R, W, em, linha, leClipe, escreveClipe, leMalhas, escreveMalha, escreveMalhas };
