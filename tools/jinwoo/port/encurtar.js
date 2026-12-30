// node encurtar.js <pasta fx/jw> <clipe> <de> <ate> [mistura]
// Tira de um clipe do jogo o pedaco entre dois segundos (o do cliente e o do servidor). Nos quadros da emenda (mistura, 15 se nao
// disser) o que se mexe passa aos poucos do que vinha pro que vem depois. Feito pro C: as maos seguravam 5,6 s e agora seguram 3.
const fs = require('fs'), path = require('path'), leve = require('./leve.js'), { R, W } = require('./bytes.js');
const d = process.argv[2], nome = process.argv[3], A = Math.round(+process.argv[4] * 60), B = Math.round(+process.argv[5] * 60), M = +(process.argv[6] || 15), D = B - A;
if (!(A > 0 && D > 0) || A % 2 || B % 2) throw Error('de/ate: quadros pares, de antes de ate');
// de0: o quadro do clipe em que o canal comeca
function canal(q, de0) {
  if (!q.t) return q; const a = A - de0, t = [], v = [], poe = (f, x) => { t.push(f); v.push(x); }; q.t.forEach((f, i) => { if (f < a) poe(f, q.v[i]); });
  for (let k = 0; k <= M; k++) { const s = k / M, m = s * s * (3 - 2 * s), x = leve.em(q, a + k); poe(a + k, x + (leve.em(q, a + k + D) - x) * m); } q.t.forEach((f, i) => { if (f > a + D + M) poe(f - D, q.v[i]); }); return { ...q, t, v };
}
// o que nasce ou acaba no meio do pedaco nao tem como ser emendado
function dura(de, n, quem) { const fim = de + n; if (fim <= A) return n; if (de >= B) return n; if (de >= A || fim < B + M) throw Error(quem + ': comeca ou acaba dentro do pedaco'); return n - D; }
const move = de => de >= B ? de - D : de;
function ator(a) { const n = dura(a.de, a.n, a.nome); return { ...a, de: move(a.de), n, c: n === a.n ? a.c : a.c.map(q => canal(q, a.de)) }; }
{
  const arq = path.join(d, 'clipes', nome + '.jwc'), c = leve.le2(leve.le(arq)), ja = new Map(); if (c.fitas.length) throw Error('tem fita');
  c.atores = c.atores.map(ator); c.tr = c.tr.map((t, i) => { const n = dura(t.de, t.n, 'trilha ' + i); if (n !== t.n) t.g = t.g.map(g => { if (!ja.has(g.c)) ja.set(g.c, [t.de, g.c.map(q => canal(q, t.de))]); const [de, k] = ja.get(g.c); if (de !== t.de) throw Error('canal dividido'); return { u: g.u, c: k }; }); return { ...t, de: move(t.de), n }; });
  c.luzes.splice(A / 2, D / 2); const ms = A / .06, fim = B / .06, corta = L => L.filter(x => x[0] < ms || x[0] >= fim).map(x => x[0] < ms ? x : [Math.round(x[0] - D / .06), ...x.slice(1)]);
  for (const k of ['brasa', 'po', 'lasca']) c[k] = corta(c[k]); c.avisos = c.avisos.filter(a => a.v[0] < A / 60 || a.v[0] >= B / 60).map(a => a.v[0] < A / 60 ? a : { ...a, v: [a.v[0] - D / 60, ...a.v.slice(1)] });
  if (c.corpo >= B / 60) c.corpo -= D / 60; c.quadros -= D; leve.grava(arq, leve.escreve2(c)); console.log(nome, c.quadros, 'quadros', fs.statSync(arq).size, 'bytes');
}
{ // roteiros.bin: os outros golpes ficam como estao, byte por byte
  const arq = path.join(d, 'roteiros.bin'), b = fs.readFileSync(arq), r = new R(b), w = new W(); let achou = 0;
  const can = () => { if (!r.u8()) return { c: r.f() }; const n = r.v(), lo = r.f(), k = r.f(), t = [], v = []; let p = 0; for (let i = 0; i < n; i++) t.push(p += r.v()); p = 0; for (let i = 0; i < n; i++) v.push(lo + (p += r.z()) / 65535 * k); return { t, v }; };
  const poe = q => { if (!q.t) { w.u8(0); w.f(q.c); return; } const lo = Math.min(...q.v), hi = Math.max(...q.v); w.u8(1); w.v(q.t.length); w.f(lo); w.f(hi - lo); let p = 0; q.t.forEach(t => { w.v(t - p); p = t; }); p = 0; q.v.forEach(x => { const u = Math.round((x - lo) / (hi - lo || 1) * 65535); w.z(u - p); p = u; }); };
  for (;;) {
    const ini = r.n; if (!r.u8()) break; const o = { nome: r.s(), corpo: r.f(), seg: r.f() }; o.a = Array.from({ length: r.u8() }, () => { const a = { nome: r.s(), de: r.v(), n: r.v() }; a.c = Array.from({ length: r.u8() }, can); return a; }); o.e = Array.from({ length: r.v() }, () => { const k = r.u8(); return [k, Array.from({ length: r.u8() }, () => r.f())]; });
    if (o.nome !== nome) { w.raw(b.subarray(ini, r.n)); continue; } achou = 1; w.u8(1); w.s(nome); w.f(o.corpo >= B / 60 ? o.corpo - D / 60 : o.corpo); w.f(o.seg - D / 60); w.u8(o.a.length); o.a.map(ator).forEach(a => { w.s(a.nome); w.v(a.de); w.v(a.n); w.u8(a.c.length); a.c.forEach(poe); });
    const E = o.e.filter(([, f]) => f[0] < A / 60 || f[0] >= B / 60); w.v(E.length); E.forEach(([k, f]) => { w.u8(k); w.u8(f.length); f.forEach((x, i) => w.f(i || x < A / 60 ? x : x - D / 60)); });
  }
  if (!achou || r.n !== b.length) throw Error('roteiros.bin'); w.u8(0); fs.writeFileSync(arq, w.end()); console.log('roteiros', b.length, 'viraram', w.n);
}
