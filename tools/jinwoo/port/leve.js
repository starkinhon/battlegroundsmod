// Formato leve das sombras (JWC3 e JWM3), lido no jogo por JwIn, JwClip e JwMesh.
//   node leve.js <pasta fx/jw>    passa pro formato leve todo clipe e o malhas.bin que ainda estao no formato antigo
// Cada numero e gravado so como a diferenca pro que se esperava, num codificador aritmetico que aprende enquanto le (cada
// "fita" de numeros do mesmo tipo tem as proprias chances). Nada disso comprime de novo no jar.
// As funcoes clipe() e malhas() servem pros dois lados: gravando, recebem os numeros; lendo, devolvem.
const fs = require('fs'), path = require('path');
const { R, W } = require('./bytes.js');

// ---- o codificador: chances de 16 bits, media de uma que aprende depressa com uma que aprende devagar
class Cod {
  constructor(b) { this.le = !!b; this.b = b || []; this.n = 0; this.lo = 0; this.ra = 0xffffffff; this.cache = 0; this.fila = 1; this.co = 0; this.f = new Map(); if (b) for (let i = 0; i < 4; i++) this.co = (this.co * 256 + (this.b[this.n++] || 0)) % 2 ** 32; }
  fita(k, c) { const t = k * 16 + c; let f = this.f.get(t); if (!f) this.f.set(t, f = { a: new Uint16Array(256).fill(32768), l: new Uint16Array(256).fill(32768) }); return f; }
  sai() { if (this.lo < 0xff000000 || this.lo >= 2 ** 32) { const v = this.lo >= 2 ** 32 ? 1 : 0; let c = this.cache; do { this.b.push(c + v & 255); c = 255; } while (--this.fila); this.cache = Math.floor(this.lo / 2 ** 24) & 255; } this.fila++; this.lo = (this.lo % 2 ** 24) * 256; }
  bit(f, i, v) {
    const p = Math.min(4064, Math.max(32, f.a[i] + f.l[i] >>> 5)), m = (this.ra >>> 12) * p;
    if (this.le) { v = this.co < m ? 0 : 1; if (v) { this.co -= m; this.ra -= m; } else this.ra = m; } else if (v) { this.lo += m; this.ra -= m; } else this.ra = m;
    if (v) { f.a[i] -= f.a[i] >> 4; f.l[i] -= f.l[i] >> 7; } else { f.a[i] += 65535 - f.a[i] >> 4; f.l[i] += 65535 - f.l[i] >> 7; }
    while (this.ra < 2 ** 24) { this.ra = this.ra * 256; if (this.le) this.co = this.co * 256 + (this.b[this.n++] || 0); else this.sai(); } return v;
  }
  cru(n, v) { let r = 0; for (let i = n - 1; i >= 0; i--) { this.ra = this.ra >>> 1; let q; if (this.le) { q = this.co >= this.ra ? 1 : 0; if (q) this.co -= this.ra; } else { q = Math.floor(v / 2 ** i) % 2; if (q) this.lo += this.ra; } r = r * 2 + q; while (this.ra < 2 ** 24) { this.ra *= 256; if (this.le) this.co = this.co * 256 + (this.b[this.n++] || 0); else this.sai(); } } return r; }
  // um inteiro >= 0: quantos bits ele tem, os dois primeiros depois do 1, e o resto cru
  u(k, v, c = 0) {
    const f = this.fita(k, c); let nb = this.le ? 0 : v ? 32 - Math.clz32(v) : 0, t = 1; for (let i = 5; i >= 0; i--) t = t * 2 + this.bit(f, t, nb >> i & 1); nb = t - 64; this.nb = nb; if (nb < 2) return nb;
    let r = 1; const q = Math.min(2, nb - 1); for (let i = 0; i < q; i++) r = r * 2 + this.bit(f, 64 + nb * 4 + r, this.le ? 0 : v >>> nb - 2 - i & 1); const s = nb - 1 - q; if (s) r = r * 2 ** s + this.cru(s, this.le ? 0 : v % 2 ** s); return r;
  }
  z(k, v, c = 0) { const u = this.u(k, this.le ? 0 : v < 0 ? -v * 2 - 1 : v * 2, c); return u % 2 ? -(u + 1) / 2 : u / 2; }
  f32(v) { const b = Buffer.alloc(4); if (!this.le) b.writeFloatBE(v); b.writeUInt32BE(this.cru(16, b.readUInt16BE(0)) * 65536 + this.cru(16, b.readUInt16BE(2))); return b.readFloatBE(); }
  s(k, t) { const q = this.le ? null : Buffer.from(t, 'utf8'), n = this.u(k, q ? q.length : 0), o = Buffer.alloc(n); for (let i = 0; i < n; i++) o[i] = this.u(k + 1, q ? q[i] : 0); return o.toString('utf8'); }
  fim() { if (!this.le) for (let i = 0; i < 5; i++) this.sai(); return Buffer.from(this.b.slice(1)); }
}
const lista = (c, k, L, f) => { const n = c.u(k, L ? L.length : 0), o = []; for (let i = 0; i < n; i++) o.push(f(L && L[i], i, o)); return o; };
const T = { nome: 0, num: 2, quando: 3, ref: 4, parado: 5, passo: 6, qtos: 7, luz: 100, fita: 120, brasa: 140, po: 160, lasca: 190, aviso: 215, malha: 220 };

// ---- um canal: {c} parado; {e, t, u}: pontos nos quadros t, no lugar u / 2^e; {x}: a terceira coluna de um osso, que sai das outras duas
function canal(c, g, q, ant) {
  const vivo = c.u(T.num + 6, q ? q.x ? 2 : q.t ? 1 : 0 : 0, g); if (vivo === 2) return { x: 1 }; if (!vivo) { const x = q ? Math.round(q.c * 65536) : 0, certo = c.u(T.parado, q ? Math.abs(q.c) < 8000 ? 0 : 1 : 0); return certo ? { c: c.f32(q ? q.c : 0) } : { c: c.z(10 + g, x) / 65536 }; }
  const e = c.u(T.passo, q ? q.e : 0, g), n = c.u(T.qtos, q ? q.t.length : 0, g), t = [], u = []; let p = 0, k = 0; for (let i = 0; i < n; i++) { t.push(p += c.u(30 + g, q ? q.t[i] - p : 0, i ? k + 1 : 0)); k = Math.min(9, c.nb); }
  p = 0; k = 0; for (let i = 0; i < n; i++) { u.push(p += c.z(50 + g, q ? q.u[i] - p : 0, i ? 1 + k : 0)); k = Math.min(14, c.nb); } return { e, t, u };
}
const GR = u => u === 'uB' ? 0 : u === '=m' ? 1 : u === '~aP' ? 2 : u === '~aK' ? 3 : u[0] === '~' ? 4 : u === 'ator' ? 5 : 6;
function clipe(c, q) {
  const o = {}; o.sombra = c.s(T.nome, q && q.sombra); o.solto = c.u(T.num, q && q.solto); o.corpo = c.f32(q && q.corpo); o.quadros = c.u(T.num, q && q.quadros);
  o.atores = lista(c, T.num, q && q.atores, a => ({ nome: c.s(T.nome, a && a.nome), de: c.u(T.num, a && a.de), n: c.u(T.num, a && a.n), c: lista(c, T.num, a && a.c, x => canal(c, 5, x)) }));
  const guarda = []; o.tr = lista(c, T.num, q && q.tr, t => ({ mat: c.u(T.num, t && t.mat), geo: c.u(T.num, t && t.geo), dono: c.s(T.nome, t && t.dono), ro: c.f32(t && t.ro), de: c.u(T.quando, t && t.de), n: c.u(T.quando, t && t.n), g: lista(c, T.num, t && t.g, g => { const u = c.s(T.nome, g && g.u); let i = g ? guarda.findIndex(x => x.q === g.c) : 0; const r = c.u(T.ref, i + 1); if (r) return { u, c: guarda[r - 1].c }; const x = lista(c, T.num, g && g.c, h => canal(c, GR(u), h)); guarda.push({ q: g && g.c, c: x }); return { u, c: x }; }) }));
  // o resto: colunas de inteiros, cada uma como a diferenca pro anterior
  const col = (k, L, larg) => { let p = null; return lista(c, T.num, L, x => { const y = []; const m = c.u(k, x ? x.length : 0); for (let i = 0; i < m; i++) y.push(larg[i] ? (p && i < p.length ? p[i] : 0) + c.z(k + 1 + i, x ? x[i] - (p && i < p.length ? p[i] : 0) : 0) : c.z(k + 1 + i, x ? x[i] : 0)); p = y; return y; }); };
  o.fitas = lista(c, T.num, q && q.fitas, f => ({ cr: c.u(T.num, f && f.cr), j: c.u(T.num, f && f.j), sd: c.f32(f && f.sd), life: c.f32(f && f.life), s: col(T.fita, f && f.s, [1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0]) }));
  let la = []; o.luzes = lista(c, T.num, q && q.luzes, l => la = lista(c, T.luz, l, (x, i) => { const p = la[i] || [0, 0, 0, 0, 0, 0, 0]; return p.map((a, j) => a + c.z(T.luz + 1 + j, x ? x[j] - a : 0)); }));
  o.brasa = col(T.brasa, q && q.brasa, [1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1]);
  o.po = col(T.po, q && q.po, [1, 1, 1, 1, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, 1, 1, 1, 1, 1]);
  o.lasca = col(T.lasca, q && q.lasca, [1, 1, 1, 1, 0, 0, 0, 0, 0, 0]);
  o.avisos = lista(c, T.num, q && q.avisos, a => ({ k: c.u(T.aviso, a && a.k), v: lista(c, T.aviso + 1, a && a.v, x => c.f32(x)) })); return o;
}
// ---- o clipe no formato antigo, nos dois sentidos
const S16 = x => x << 16 >> 16;
function le2(b) {
  const r = new R(b), c = {}; if (r.i32() !== 0x4a574332) throw Error('nao e clipe'); const N = (n, f) => Array.from({ length: n }, f), u16 = () => r.u8() << 8 | r.u8(), s16 = () => S16(u16()), can = () => { if (!r.u8()) return { c: r.f() }; const n = r.v(), lo = r.f(), d = r.f(), t = [], u = []; let p = 0; for (let i = 0; i < n; i++) t.push(p += r.v()); p = 0; for (let i = 0; i < n; i++) u.push(lo + (p += r.z()) / 65535 * d); return { t, v: u, d }; };
  c.sombra = r.s(); c.solto = r.u8(); c.corpo = r.f(); c.quadros = r.i32(); c.atores = N(r.u8(), () => { const a = { nome: r.s(), de: r.v(), n: r.v() }; a.c = N(r.u8(), can); return a; });
  const guarda = []; c.tr = N(r.v(), () => { const t = { mat: r.v(), geo: r.v(), dono: r.s(), ro: r.f(), de: r.v(), n: r.v() }; t.g = N(r.v(), () => { const g = { u: r.s() }; if (r.u8() === 1) g.c = guarda[r.v()]; else guarda.push(g.c = N(r.v(), can)); return g; }); return t; });
  c.fitas = N(r.v(), () => { const f = { cr: r.u8(), j: r.u8(), sd: r.f(), life: r.f() }; f.s = N(r.v(), () => { const s = [r.v()]; for (let i = 0; i < 10; i++) s.push(r.f()); s.push(r.u8()); return s; }); return f; });
  c.luzes = N(r.v(), () => N(r.u8(), () => [u16(), u16(), u16(), r.u8(), r.u8(), r.u8(), r.u8()]));
  c.brasa = N(r.v(), () => { const w = [u16(), ...N(8, s16), r.u8()]; if (r.u8()) w.push(...N(4, s16)); return w; });
  c.po = N(r.v(), () => { const w = [u16(), ...N(8, s16), ...N(4, () => r.u8()), s16(), s16()]; if (r.u8()) w.push(...N(5, s16)); return w; });
  c.lasca = N(r.v(), () => [u16(), ...N(8, s16), r.u8()]); c.avisos = N(r.v(), () => { const k = r.u8(); return { k, v: N(r.u8(), () => r.f()) }; }); if (r.n !== b.length) throw Error('sobrou'); return c;
}
// ---- do clipe solto pro que se grava: tudo inteiro. A gravacao da previa ja errava .0025 a .008 por ponto; aqui entra no maximo um quinto disso
const PASSO = u => u === '~aP' ? 8 : u === '~aK' ? 9 : u === 'ator' ? 11 : 10;
// particulas: o que cada coluna valia por unidade e o que vale agora
const GRAOS = { brasa: [1, 2, 2, 2, 4, 4, 4, 4, 8, 1, 2, 2, 2, 2], po: [1, 2, 2, 2, 4, 4, 4, 4, 8, 1, 1, 1, 1, 4, 4, 2, 2, 2, 2, 2], lasca: [1, 2, 2, 2, 4, 4, 4, 4, 8, 1] };
const FITA = 1024;
const em = (q, f) => { if (!q.t) return q.c; const n = q.t.length - 1; if (f <= q.t[0]) return q.v[0]; if (f >= q.t[n]) return q.v[n]; let a = 0, b = n; while (b - a > 1) { const m = a + b >> 1; if (q.t[m] <= f) a = m; else b = m; } return q.v[a] + (q.v[b] - q.v[a]) * (f - q.t[a]) / (q.t[b] - q.t[a]); };
// a terceira coluna de um osso: as outras duas em cruz, com o tamanho da primeira
function cruz(o, f) { const [a, b, c, d, e, g] = o.slice(0, 6).map(q => em(q, f)), s = Math.sqrt(a * a + b * b + c * c) || 1; return [(b * g - c * e) / s, (c * d - a * g) / s, (a * e - b * d) / s]; }
const quando = o => [...new Set(o.slice(0, 6).flatMap(q => q.t || []))].sort((a, b) => a - b);
function aperta(c) {
  const um = (u, x) => { if (!x.t) return x; let e = PASSO(u); while (x.d * 2 ** e < 256 && e < 24) e++; const t = [], v = [], q = x.v.map(y => Math.round(y * 2 ** e)); q.forEach((y, i) => { if (i && i < q.length - 1 && y === q[i - 1] && y === q[i + 1]) return; t.push(x.t[i]); v.push(y); }); return { e, t, u: v }; };
  const ossos = L => { for (let b = 0; b + 12 <= L.length; b += 12) { const o = L.slice(b, b + 12); if (!o.slice(6, 9).some(q => q.t)) continue; const T = [...new Set(o.slice(0, 9).flatMap(q => q.t || []))]; if (T.every(f => cruz(o, f).every((x, i) => Math.abs(x - em(o[6 + i], f)) < .006))) for (let i = 6; i < 9; i++) L[b + i] = { x: 1 }; } return L; };
  const ja = new Map(), grao = k => c[k].map(x => x.map((y, i) => Math.round(y / GRAOS[k][i]))); return { ...c, atores: c.atores.map(a => ({ ...a, c: a.c.map(x => um('ator', x)) })), tr: c.tr.map(t => ({ ...t, g: t.g.map(g => { if (!ja.has(g.c)) ja.set(g.c, (g.u === 'uB' && g.c.length % 12 === 0 ? ossos(g.c.slice()) : g.c).map(x => x.x ? x : um(g.u, x))); return { u: g.u, c: ja.get(g.c) }; }) })), fitas: c.fitas.map(f => ({ ...f, s: f.s.map(s => s.map((x, i) => i > 0 && i < 11 ? Math.round(x * FITA) : x)) })), brasa: grao('brasa'), po: grao('po'), lasca: grao('lasca') };
}
function solta(c) {
  const um = x => x.t ? { t: x.t, v: x.u.map(y => y / 2 ** x.e) } : x, ossos = L => { for (let b = 0; b + 12 <= L.length; b += 12) if (L[b + 6].x) { const o = L.slice(b, b + 12), t = quando(o), v = (t.length ? t : [0]).map(f => cruz(o, f)); for (let i = 0; i < 3; i++) L[b + 6 + i] = t.length ? { t, v: v.map(x => x[i]) } : { c: v[0][i] }; } return L; };
  const ja = new Map(), grao = k => c[k].map(x => x.map((y, i) => y * GRAOS[k][i])); return { ...c, atores: c.atores.map(a => ({ ...a, c: a.c.map(um) })), tr: c.tr.map(t => ({ ...t, g: t.g.map(g => { if (!ja.has(g.c)) ja.set(g.c, ossos(g.c.map(um))); return { u: g.u, c: ja.get(g.c) }; }) })), fitas: c.fitas.map(f => ({ ...f, s: f.s.map(s => s.map((x, i) => i > 0 && i < 11 ? x / FITA : x)) })), brasa: grao('brasa'), po: grao('po'), lasca: grao('lasca') };
}
// ---- as malhas. Um vertice novo e so a diferenca pro lugar esperado: do outro lado de uma aresta que ja foi lida.
// Nos corpos, que sao opacos, cada triangulo entra pela aresta de outro (como em tools/escultura/leve.py) e a ordem deles muda.
// Chama, fumaca e asa se misturam com o que esta atras, e a ordem aparece na cor: nessas os triangulos ficam na ordem em que estavam.
// Coluna de atributo: {p} poucos valores, guardados por extenso; {e} na grade 2^-e.
const M = T.malha;
function le2malhas(b) {
  const r = new R(b); if (r.i32() !== 0x4a574d32) throw Error('nao e malhas'); return Array.from({ length: r.v() }, () => {
    const g = { nome: r.s(), nv: r.v(), at: [] }; let k = r.v(); const ix = r.u8(); while (k--) { const a = { nome: r.s(), n: r.u8(), tipo: r.u8() }; g.at.push(a); if (a.tipo & 2) continue; const m = a.cont = r.v(); a.c = []; for (let j = 0; j < a.n; j++) { const lo = r.f(), d = r.f(), h = r.raw(m), l = r.raw(m), v = new Float64Array(m); let q = 0; for (let i = 0; i < m; i++) { const z = h[i] << 8 | l[i]; q = q + (z & 1 ? -(z >> 1) - 1 : z >> 1) & 65535; v[i] = lo + q / 65535 * d; } a.c.push(v); } }
    if (ix) g.lods = Array.from({ length: r.u8() }, () => { const l = new Int32Array(r.v()); let p = 0; for (let i = 0; i < l.length; i++) l[i] = p += r.z(); return l; }); return g; });
}
const GRADE = (n, d) => { let e = n === 'position' ? 11 : n === 'normal' ? 9 : n === 'aO' ? 8 : 10; while (d * 2 ** e < 256 && e < 24) e++; return e; };
function apertaMalhas(L) { return L.map(g => ({ ...g, at: g.at.map(a => a.c ? { ...a, c: a.c.map(v => { const S = new Set(); let lo = Infinity, hi = -Infinity; for (const x of v) { if (S.size < 65) S.add(x); lo = Math.min(lo, x); hi = Math.max(hi, x); } if (S.size < 65) { const p = [...S].sort((x, y) => x - y), m = new Map(p.map((x, i) => [x, i])); return { p, u: Int32Array.from(v, x => m.get(x)) }; } const e = GRADE(a.nome, hi - lo); return { e, u: Int32Array.from(v, x => Math.round(x * 2 ** e)) }; }) } : a) })); }
function soltaMalhas(L) { return L.map(g => ({ ...g, at: g.at.map(a => a.c ? { ...a, c: a.c.map(q => Float64Array.from(q.u, x => q.p ? q.p[x] : x / 2 ** q.e)) } : a) })); }
function malha(c, g) {
  const o = { nome: c.s(T.nome, g && g.nome), nv: c.u(M, g && g.nv) }; let col = 0; const solo = [], junto = [];
  o.at = lista(c, M, g && g.at, a => { const x = { nome: c.s(T.nome, a && a.nome), n: c.u(M, a && a.n), tipo: c.u(M, a && a.tipo) }; if (x.tipo & 2) return x; x.cont = c.u(M, a && a.cont); x.c = lista(c, M, a && a.c, (q, j) => { const e = c.u(M + 1, q ? q.p ? 0 : q.e : 0), y = { u: new Int32Array(x.cont) }; if (e) y.e = e; else y.p = lista(c, M, q && q.p, v => c.f32(v)); const n = Math.min(col++, 23); (x.tipo & 1 ? solo : junto).push({ y, u: q && q.u, n, k: M + 10 + (x.nome === 'position' ? j : x.nome === 'normal' ? 3 + j : 6 + n), modo: x.nome === 'position' ? 1 : x.nome === 'normal' && x.n === 3 ? 2 : 0, c: 0, ant: j }); return y; }); return x; });
  // v novo (de, no arquivo antigo, w), esperado do outro lado da aresta a-b, vindo de s; a < 0: o primeiro
  const poe = (F, v, w, a, b, s) => { for (let i = 0; i < F.length; i++) { const f = F[i], y = f.y.u, r = f.u ? f.u[w] : 0; if (f.y.p) { if (f.y.p.length < 2) continue; const p = a < 0 ? 0 : y[a], q = a < 0 ? 0 : y[b]; let z = c.u(f.k, f.u ? r === p ? 0 : r === q ? 1 : r + 2 : 0, f.c); f.c = Math.min(z, 2); y[v] = z === 0 ? p : z === 1 ? q : z - 2; continue; }
    let p = a < 0 ? 0 : f.modo === 1 ? y[a] + y[b] - y[s] : y[a] + y[b] >> 1; if (f.modo === 2 && f.ant === 2) { const X = F[i - 2].y, Y = F[i - 1].y; if (X.e && Y.e && a >= 0) { const nx = X.u[v] / 2 ** X.e, ny = Y.u[v] / 2 ** Y.e, q = Math.round(Math.sqrt(Math.max(0, 1 - nx * nx - ny * ny)) * 2 ** f.y.e); p = p < 0 ? -q : q; } }
    y[v] = p + c.z(f.k, r - p, f.c); f.c = Math.min(15, c.nb); } };
  const nv = o.nv, feitos = { n: 0 }, novo = g ? new Int32Array(nv).fill(-1) : null;
  const nasce = (w, a, b, s) => { const v = feitos.n++; if (novo) novo[w] = v; poe(junto, v, w, a, b, s); return v; };
  const tem = n => o.at.some(a => a.nome === n), jeito = c.u(M, g ? g.lods ? tem('aQ') && !tem('aL') ? 1 : 2 : 0 : 0); if (!jeito) { // sem indices: um vertice depois do outro; os repetidos so dizem qual
    const L = [], J = new Map(); for (let v = 0; v < nv; v++) { let r = 0; if (g) { const k = junto.map(f => f.u[v]).join(), q = J.get(k); r = q == null ? 0 : L.length - q; J.set(k, r ? q : L.length); } r = c.u(M + 2, r, 0); if (r) { const w = L[L.length - r]; junto.forEach(f => { f.y.u[v] = f.y.u[w]; }); } else { const a = L.length ? L[L.length - 1] : -1; L.push(v); poe(junto, v, v, a, a, a); } }
  } else o.lods = lista(c, M, g && g.lods, l => jeito === 1 ? folha(l) : fila(l));
  function folha(l) {
    const nt = c.u(M, l ? l.length / 3 : 0), out = new Int32Array(nt * 3); let n = 0, op = 0; const E = new Map(), feito = new Uint8Array(nt); if (l) for (let i = 0; i < nt; i++) for (let k = 0; k < 3; k++) { const e = l[i * 3 + k] * 2 ** 20 + l[i * 3 + (k + 1) % 3], q = E.get(e); if (q) q.push(i); else E.set(e, [i]); }
    const aberta = new Map(), sai = new Int32Array(nv), chega = new Int32Array(nv), pilha = []; let s = 0, perto = 0;
    const chave = (a, b) => a * 2 ** 20 + b, tri = (x, y, z) => { out[n++] = x; out[n++] = y; out[n++] = z; lado(x, y, z); lado(y, z, x); lado(z, x, y); }, lado = (a, b, q) => { if (aberta.delete(chave(a, b))) return; aberta.set(chave(b, a), q); sai[b] = a; chega[a] = b; pilha.push(chave(b, a)); };
    const antes = l && new Int32Array(nv); if (l) for (let i = 0; i < nv; i++) if (novo[i] >= 0) antes[novo[i]] = i;
    const O = v => op = c.u(M + 3, v, op), longe = (w, p) => p + c.z(M + 4, w - p);
    while (n < nt * 3) {
      if (!pilha.length) { let w = [0, 0, 0]; if (l) { while (feito[s]) s++; feito[s] = 1; w = [l[s * 3], l[s * 3 + 1], l[s * 3 + 2]]; } const q = []; let u = -1; for (let i = 0; i < 3; i++) { const j = c.u(M + 5, l ? novo[w[i]] < 0 ? 0 : 1 : 0); u = j ? longe(l ? novo[w[i]] : 0, perto) : nasce(w[i], u, u, u); if (l) antes[u] = w[i]; perto = u; q.push(u); } tri(q[0], q[1], q[2]); continue; }
      const e = pilha.pop(), s0 = aberta.get(e); if (s0 === undefined) continue; aberta.delete(e); const a = Math.floor(e / 2 ** 20), b = e % 2 ** 20; let k = 0, w = 0, v;
      if (l) { const A = antes[a], B = antes[b], q = (E.get(A * 2 ** 20 + B) || []).find(i => !feito[i]); if (q !== undefined) { feito[q] = 1; const i = [0, 1, 2].find(i => l[q * 3 + i] === A && l[q * 3 + (i + 1) % 3] === B); w = l[q * 3 + (i + 2) % 3]; v = novo[w]; k = v < 0 ? 1 : sai[b] === v ? 2 : chega[a] === v ? 3 : 4; } }
      k = O(k); if (!k) continue; if (k === 1) { v = nasce(w, a, b, s0); if (l) antes[v] = w; } else v = k === 2 ? sai[b] : k === 3 ? chega[a] : longe(v || 0, a); aberta.set(e, s0); tri(a, b, v);
    }
    return out;
  }
  // na ordem: cada triangulo diz qual das ultimas 32 arestas usa (0: nenhuma), e cada canto se e novo, um dos 16 ultimos ou qual
  function fila(l) {
    const nt = c.u(M, l ? l.length / 3 : 0), out = new Int32Array(nt * 3), AR = [], VE = []; let u = -1, jk = 0, jv = 0;
    const canto = (w, a, b, s) => { const n = l ? novo[w] : 0, j = l && n >= 0 ? VE.indexOf(n) : -1, x = c.u(M + 7, l ? n < 0 ? 0 : j < 0 ? 17 : j + 1 : 0, (a < 0 || a === b ? 0 : 1) + 2 * jv); jv = Math.min(x, 2); const v = x === 0 ? nasce(w, a, b, s) : x < 17 ? VE[x - 1] : u + c.z(M + 8, n - u); if (x === 0 || x === 17) { VE.unshift(v); if (VE.length > 16) VE.pop(); } return u = v; };
    const poeAr = (a, b, s) => { AR.unshift([a, b, s]); if (AR.length > 32) AR.pop(); };
    for (let i = 0; i < nt; i++) {
      let k = 0, w = l ? [l[i * 3], l[i * 3 + 1], l[i * 3 + 2]] : [0, 0, 0]; if (l) { const n = w.map(x => novo[x]), f = AR.findIndex(e => [0, 1, 2].some(q => n[q] === e[0] && n[(q + 1) % 3] === e[1])); if (f >= 0) { k = f + 1; const q = [0, 1, 2].find(q => n[q] === AR[f][0] && n[(q + 1) % 3] === AR[f][1]); w = [w[q], w[(q + 1) % 3], w[(q + 2) % 3]]; } }
      k = c.u(M + 6, k, jk); jk = Math.min(k, 3); let x, y, z; if (k) { const e = AR[k - 1]; x = e[0]; y = e[1]; z = canto(w[2], x, y, e[2]); } else { x = canto(w[0], u, u, u); y = canto(w[1], x, x, x); z = canto(w[2], y, y, y); poeAr(y, x, z); }
      poeAr(z, y, x); poeAr(x, z, y); out[i * 3] = x; out[i * 3 + 1] = y; out[i * 3 + 2] = z;
    } return out;
  }
  // os atributos de cada copia
  if (solo.length) { const m = solo[0].y.u.length; for (let v = 0; v < m; v++) poe(solo.filter(f => v < f.y.u.length), v, v, v - 1, v - 1, v - 1); } return o;
}
const malhas = (c, L) => lista(c, M, L, g => malha(c, g));
// ---- volta pro formato antigo, que e o que as outras ferramentas leem e mexem
function escreve2(c) {
  const w = new W(), u16 = x => { w.u8(x >> 8); w.u8(x); }, L = (l, f) => { w.v(l.length); l.forEach(f); }, can = q => { if (!q.t) { w.u8(0); w.f(q.c); return; } let lo = Infinity, hi = -Infinity; q.v.forEach(x => { lo = Math.min(lo, x); hi = Math.max(hi, x); }); w.u8(1); w.v(q.t.length); w.f(lo); w.f(hi - lo); let p = 0; q.t.forEach(t => { w.v(t - p); p = t; }); p = 0; q.v.forEach(x => { const u = Math.round((x - lo) / (hi - lo || 1) * 65535); w.z(u - p); p = u; }); };
  w.i32(0x4a574332); w.s(c.sombra); w.u8(c.solto); w.f(c.corpo); w.i32(c.quadros); w.u8(c.atores.length); c.atores.forEach(a => { w.s(a.nome); w.v(a.de); w.v(a.n); w.u8(a.c.length); a.c.forEach(can); });
  const ja = new Map(); L(c.tr, t => { w.v(t.mat); w.v(t.geo); w.s(t.dono); w.f(t.ro); w.v(t.de); w.v(t.n); L(t.g, g => { w.s(g.u); if (ja.has(g.c)) { w.u8(1); w.v(ja.get(g.c)); return; } ja.set(g.c, ja.size); w.u8(0); L(g.c, can); }); });
  L(c.fitas, f => { w.u8(f.cr); w.u8(f.j); w.f(f.sd); w.f(f.life); L(f.s, s => { w.v(s[0]); for (let i = 1; i < 11; i++) w.f(s[i]); w.u8(s[11]); }); });
  w.v(c.luzes.length); c.luzes.forEach(l => { w.u8(l.length); l.forEach(x => x.forEach((y, i) => i < 3 ? u16(y) : w.u8(y))); });
  L(c.brasa, x => { x.slice(0, 9).forEach(u16); w.u8(x[9]); w.u8(x.length > 10 ? 1 : 0); x.slice(10).forEach(u16); }); L(c.po, x => { x.slice(0, 9).forEach(u16); x.slice(9, 13).forEach(y => w.u8(y)); x.slice(13, 15).forEach(u16); w.u8(x.length > 15 ? 1 : 0); x.slice(15).forEach(u16); }); L(c.lasca, x => { x.slice(0, 9).forEach(u16); w.u8(x[9]); });
  L(c.avisos, a => { w.u8(a.k); w.u8(a.v.length); a.v.forEach(x => w.f(x)); }); return w.end();
}
function escreve2malhas(L) {
  const w = new W(); w.i32(0x4a574d32); w.v(L.length); L.forEach(g => { w.s(g.nome); w.v(g.nv); w.v(g.at.length); w.u8(g.lods ? 1 : 0);
    g.at.forEach(a => { w.s(a.nome); w.u8(a.n); w.u8(a.tipo); if (a.tipo & 2) return; w.v(a.cont); a.c.forEach(v => { let lo = Infinity, hi = -Infinity; for (const x of v) { lo = Math.min(lo, x); hi = Math.max(hi, x); } w.f(lo); w.f(hi - lo); const h = Buffer.alloc(v.length), l = Buffer.alloc(v.length); let p = 0; v.forEach((x, i) => { const u = Math.round((x - lo) / (hi - lo || 1) * 65535), d = u - p & 65535, z = d < 32768 ? d * 2 : (65536 - d) * 2 - 1; p = u; h[i] = z >> 8; l[i] = z & 255; }); w.raw(h); w.raw(l); }); });
    if (g.lods) { w.u8(g.lods.length); g.lods.forEach(l => { w.v(l.length); let p = 0; for (const x of l) { w.z(x - p); p = x; } }); } }); return w.end();
}
// ---- os arquivos: 4 bytes que dizem o que e, e o resto sai do codificador
const V2 = [0x4a574332, 0x4a574d32], V3 = [0x4a574333, 0x4a574d33];
function fecha(b) { const k = V2.indexOf(b.readInt32BE(0)); if (k < 0) return b; const c = new Cod(); if (k) malhas(c, apertaMalhas(le2malhas(b))); else clipe(c, aperta(le2(b))); const h = Buffer.alloc(4); h.writeInt32BE(V3[k]); return Buffer.concat([h, c.fim()]); }
function abre(b) { const k = V3.indexOf(b.readInt32BE(0)); if (k < 0) return b; const c = new Cod(b.subarray(4)); return k ? escreve2malhas(soltaMalhas(malhas(c))) : escreve2(solta(clipe(c))); }
const le = arq => abre(fs.readFileSync(arq)), grava = (arq, b) => fs.writeFileSync(arq, fecha(b));
module.exports = { abre, fecha, le, grava, em, le2, escreve2, le2malhas, apertaMalhas, malhas, Cod };
if (require.main === module) { const d = process.argv[2]; let a = 0, n = 0; for (const f of ['malhas.bin', ...fs.readdirSync(path.join(d, 'clipes')).filter(x => x.endsWith('.jwc')).map(x => 'clipes/' + x)]) { const p = path.join(d, f), x = fs.readFileSync(p), y = fecha(x); a += x.length; n += y.length; if (y !== x) fs.writeFileSync(p, y); } console.log('de', a, 'pra', n); }
