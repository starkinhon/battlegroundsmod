// node portar.js <fx/jw antigo> <fx/jw do mod> [previa.bin]   (MESHOPT = pasta do pacote meshoptimizer; KD = pasta com novo.json, novo_malha.bin, novo_anim.bin e antigo.json)
// Troca o Kaisel do jogo pelo de 39 ossos: malhas, materiais e os clipes dele. Cada clipe antigo continua mandando no tempo, nos golpes
// e nos efeitos; so o corpo e refeito: o movimento de cada osso antigo passa pro novo, os pes ficam onde pisavam e a boca vai ate a chama.
const fs = require('fs'), path = require('path'), J = require('./jwc.js'), KD = (process.env.KD || __dirname + '/dados') + '/';
const { MeshoptSimplifier: SI } = require(process.env.MESHOPT || 'meshoptimizer'), [de, pra, previa] = process.argv.slice(2);
const N = JSON.parse(fs.readFileSync(KD + 'novo.json')), O = JSON.parse(fs.readFileSync(KD + 'antigo.json')), ESC = .6, G = Math.PI / 180;
// ---- contas: matriz 3x3 em colunas, quaternio [x,y,z,w]
const mul = (a, b) => { const o = Array(9); for (let c = 0; c < 3; c++) for (let r = 0; r < 3; r++) o[c * 3 + r] = a[r] * b[c * 3] + a[3 + r] * b[c * 3 + 1] + a[6 + r] * b[c * 3 + 2]; return o; }, tr = a => [a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8]], ap = (a, p) => [0, 1, 2].map(r => a[r] * p[0] + a[3 + r] * p[1] + a[6 + r] * p[2]), I = [1, 0, 0, 0, 1, 0, 0, 0, 1];
const soma = (a, b, k = 1) => a.map((x, i) => x + b[i] * k), dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], cru = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]], len = a => Math.hypot(...a), uni = a => { const l = len(a) || 1; return a.map(x => x / l); };
const paraQ = m => { const [a, b, c, d, e, f, g, h, i] = m, t = a + e + i; let q; if (t > 0) { const s = Math.sqrt(t + 1) * 2; q = [(f - h) / s, (g - c) / s, (b - d) / s, s / 4]; } else if (a > e && a > i) { const s = Math.sqrt(1 + a - e - i) * 2; q = [s / 4, (d + b) / s, (g + c) / s, (f - h) / s]; } else if (e > i) { const s = Math.sqrt(1 + e - a - i) * 2; q = [(d + b) / s, s / 4, (h + f) / s, (g - c) / s]; } else { const s = Math.sqrt(1 + i - a - e) * 2; q = [(g + c) / s, (h + f) / s, s / 4, (b - d) / s]; } const l = Math.hypot(...q); return q.map(x => x / l); };
const paraM = ([x, y, z, w]) => [1 - 2 * (y * y + z * z), 2 * (x * y + z * w), 2 * (x * z - y * w), 2 * (x * y - z * w), 1 - 2 * (x * x + z * z), 2 * (y * z + x * w), 2 * (x * z + y * w), 2 * (y * z - x * w), 1 - 2 * (x * x + y * y)];
const slerp = (a, b, k) => { const p = paraQ(a); let q = paraQ(b), d = p.reduce((s, x, i) => s + x * q[i], 0); if (d < 0) { q = q.map(x => -x); d = -d; } let u = 1 - k, v = k; if (d < .9995) { const t = Math.acos(d), s = Math.sin(t); u = Math.sin((1 - k) * t) / s; v = Math.sin(k * t) / s; } const o = p.map((x, i) => x * u + q[i] * v), l = Math.hypot(...o); return paraM(o.map(x => x / l)); };
const parte = (m, k) => slerp(I, m, k), limpa = m => { const x = uni(m.slice(0, 3)), z = uni(cru(x, m.slice(3, 6))); return [...x, ...cru(z, x), ...z]; }, eixo = (e, a) => { const s = Math.sin(a / 2); return paraM([e[0] * s, e[1] * s, e[2] * s, Math.cos(a / 2)]); };
const RX = a => eixo([1, 0, 0], a * G), RY = a => eixo([0, 1, 0], a * G), RZ = a => eixo([0, 0, 1], a * G), suave = (a, b, x) => { const t = Math.min(1, Math.max(0, (x - a) / (b - a))); return t * t * (3 - 2 * t); };
// de uma direcao e um lado pra uma base
const base = (d, polo) => { const y = uni(d), x = uni(cru(y, polo)); return [...x, ...y, ...cru(x, y)]; };
// ---- o esqueleto antigo num quadro: giro do osso no mundo (menos o tamanho) e onde a junta esta, em unidades do modelo
const ossoO = (g, n, f) => { const i = O.BN.indexOf(n) * 12, m = Array.from({ length: 12 }, (_, k) => J.em(g[i + k], f)), A = limpa(m.slice(0, 9)), t = m.slice(9).map(x => x / ESC); return { A, p: soma(ap(A, O.pos[n]), t), t }; };
const velho = (g, f) => { const W = {}, L = {}; O.BN.forEach(n => { W[n] = ossoO(g, n, f); }); O.BN.forEach(n => { L[n] = O.pai[n] ? mul(tr(W[O.pai[n]].A), W[n].A) : W[n].A; }); return { W, L }; };
const clipe = n => J.leClipe(fs.readFileSync(de + '/clipes/kaisel_' + n + '.jwc')), canais = c => c.tr.find(t => t.g.some(g => g.u === 'uB')).g.find(g => g.u === 'uB').c;
// ---- o novo: poses feitas no Blender, em giros locais
const An = (() => { const b = fs.readFileSync(KD + 'novo_anim.bin'), h = b.readUInt32LE(0), c = JSON.parse(b.slice(4, 4 + h)), a = b.buffer.slice(b.byteOffset + 4 + h, b.byteOffset + b.length); return n => { const [of, q] = c[n], F = new Float32Array(a, of, q * N.BN.length * 12); const pose = i => { const W = {}, L = {}; N.BN.forEach((o, k) => { const e = (i * N.BN.length + k) * 12; W[o] = limpa(Array.from(F.subarray(e, e + 9))); if (o === 'pelve') L.d = soma(soma(ap(W[o], N.pos[o]), Array.from(F.subarray(e + 9, e + 12))), N.pos[o], -1); }); N.BN.forEach(o => { L[o] = N.pai[o] ? mul(tr(W[N.pai[o]]), W[o]) : W[o]; }); return L; }; return { q, em: x => { const i = Math.min(q - 2, Math.floor(x)), A = pose(i), B = pose(i + 1), L = { d: A.d.map((v, j) => v + (B.d[j] - v) * (x - i)) }; N.BN.forEach(o => { L[o] = slerp(A[o], B[o], x - i); }); return L; } }; }; })();
const parado = An('parado'), voo = An('voo');
// giro medio de um laco
const media = (L, ns) => { const o = {}; ns.forEach(n => { let m = L[0][n]; L.slice(1).forEach((p, i) => { m = slerp(m, p[n], 1 / (i + 2)); }); o[n] = m; }); o.d = [0, 1, 2].map(j => L.reduce((s, p) => s + (p.d ? p.d[j] : 0), 0) / L.length); return o; };
const am = (n, q) => Array.from({ length: q }, (_, i) => i / q * n), chaoN = media(am(parado.q - 1, 16).map(parado.em), N.BN), arN = media(am(voo.q - 1, 12).map(voo.em), N.BN);
const chaoO = (g => media(am(360, 16).map(f => velho(g, f).L), O.BN))(canais(clipe('parado'))), arO = (g => media(am(70, 12).map(f => velho(g, f).L), O.BN))(canais(clipe('corre')));
// quem do antigo manda em quem do novo, e quanto
const VEM = { barr: [['peito', .45]], peito: [['peito', .55]], pes1: [['pes1', .5]], pes2: [['pes1', .5]], pes3: [['pes2', .5]], pes4: [['pes2', .5]], pes5: [['pes3', .5]], pes6: [['pes3', .5]], cab: [['cab', 1]], boca: [['boca', 1]], cau1: [['cau1', .8]], cau2: [['cau1', .2], ['cau2', .55]], cau3: [['cau2', .45], ['cau3', .3]], cau4: [['cau3', .7]], cau5: [['cau4', .75]], cau6: [['cau4', .25], ['cau5', .5]], cau7: [['cau5', .5], ['cau6', .3]], cau8: [['cau6', .7]] };
// a asa: quanto aberta em cada clipe, por tempo de 0 a 1 (0 = fechada, a pose de descanso do novo; 1 = o que a antiga fazia)
const ASA = { olha: [[0, 0]], anda: [[0, 0]], guarda: [[0, .9]], tonto: [[0, .34]], dano1: [[0, 1], [.5, 1], [1, .9]], dano2: [[0, 1], [.5, 1], [1, .9]], dano3: [[0, 1], [.5, 1], [1, .9]], pulo: [[0, .7], [.2, 1]], pouso: [[0, 1], [.35, 1], [1, .9]], derrota: [[0, 1], [.35, 1], [.75, .5], [1, .42]] };
const curva = (k, x) => { let i = 0; while (i < k.length - 1 && k[i + 1][0] <= x) i++; if (i === k.length - 1) return k[i][1]; return k[i][1] + (k[i + 1][1] - k[i][1]) * suave(k[i][0], k[i + 1][0], x); };
const fkin = (L, p0) => { const W = {}; N.BN.forEach(n => { const q = N.pai[n]; W[n] = q ? { A: mul(W[q].A, L[n] || I), p: soma(ap(W[q].A, soma(N.pos[n], N.pos[q], -1)), W[q].p) } : { A: L[n], p: p0 }; }); return W; };
const BOCA_O = [0, 7.1, 5.4], BOCA_N = [0, 9.62, 6.05], noOsso = (w, pos, p) => soma(ap(w.A, soma(p, pos, -1)), w.p);
function perna(L, W, V, l) { // duas juntas: o tornozelo vai onde o antigo punha, o joelho aponta pro mesmo lado
  const h = W['cox' + l].p, R0 = n => N.pos[n + l], alvo = soma(R0('tar'), soma(V.W['tar' + l].p, O.pos['tar' + l], -1)), a = soma(R0('can'), R0('cox'), -1), b = soma(R0('tar'), R0('can'), -1), L1 = len(a), L2 = len(b); let d = soma(alvo, h, -1), D = Math.min(Math.max(len(d), Math.abs(L1 - L2) + .15), L1 + L2 - .02); d = uni(d);
  const vh = V.W['cox' + l].p, va = V.W['tar' + l].p, vk = V.W['can' + l].p, vd = uni(soma(va, vh, -1)), j = soma(soma(vk, vh, -1), vd, -dot(soma(vk, vh, -1), vd)), polo0 = ap(W.pelve.A, [0, 0, 1]); let polo = soma(j, polo0, .25); polo = uni(soma(polo, d, -dot(polo, d)));
  const c = (L1 * L1 + D * D - L2 * L2) / (2 * L1 * D), s = Math.sqrt(Math.max(0, 1 - c * c)), k = soma(soma(h, d, L1 * c), polo, L1 * s), t = soma(h, d, D), dr = soma(R0('tar'), R0('cox'), -1), pr = uni(soma(a, uni(dr), -dot(a, uni(dr))));
  const A1 = mul(base(soma(k, h, -1), polo), tr(base(a, pr))), A2 = mul(base(soma(t, k, -1), polo), tr(base(b, pr))), A3 = V.W['tar' + l].A, A4 = V.W['pe' + l].A;
  L['cox' + l] = mul(tr(W.pelve.A), A1); L['can' + l] = mul(tr(A1), A2); L['tar' + l] = mul(tr(A2), A3); L['pe' + l] = mul(tr(A3), A4);
}
const SOPRO = [58, 126]; // os quadros do a1 em que a chama sai da boca (no a2 ela nasce longe dele)
const PESC = ['pes1', 'pes2', 'pes3', 'pes4', 'pes5', 'pes6'];
function busca(L, p0, alvo, k, cabA) { // o pescoco leva a boca ate um ponto, sem virar a cabeca de onde ela olha
  if (k <= .001) return; const W0 = fkin(L, p0), ini = noOsso(W0.cab, N.pos.cab, BOCA_N), fim = soma(ini, soma(alvo, ini, -1), k), giro = slerp(W0.cab.A, cabA, k);
  for (let it = 0; it < 14; it++) for (let i = 5; i >= 0; i--) { const W = fkin(L, p0), n = PESC[i], c = soma(fim, ap(giro, soma(BOCA_N, N.pos.cab, -1)), -1), u = uni(soma(W.cab.p, W[n].p, -1)), v = uni(soma(c, W[n].p, -1)); let e = cru(u, v); const s = len(e); if (s < 1e-5) continue; const a = Math.min(.12, Math.atan2(s, dot(u, v)) * .6), pai = W[N.pai[n]].A; L[n] = mul(tr(pai), mul(eixo(uni(e), a), W[n].A)); }
  const W = fkin(L, p0); L.cab = mul(tr(W.pes6.A), giro);
}
function quadros(nome, c) {
  const g = canais(c), q = c.quadros, V = Array.from({ length: q }, (_, f) => velho(g, f)), out = []; let chama = null; if (nome === 'a1') chama = SOPRO;
  for (let f = 0; f < q; f++) {
    if (nome === 'parado') { const L = parado.em(f / (q - 1) * (parado.q - 1)); out.push({ L, p0: soma(N.pos.pelve, L.d), V: V[f], open: 0 }); continue; }
    if (nome === 'corre') { const L = voo.em(f / q * (voo.q - 1)); out.push({ L, p0: soma(N.pos.pelve, L.d), V: V[f], open: 1 }); continue; }
    const v = V[f], dq = (a, b) => 2 * Math.acos(Math.min(1, Math.abs(paraQ(a).reduce((s, x, i) => s + x * paraQ(b)[i], 0)))), ga = dq(v.L.coxE, arO.coxE) + dq(v.L.coxD, arO.coxD), gc = dq(v.L.coxE, chaoO.coxE) + dq(v.L.coxD, chaoO.coxD), ar = suave(.25, .75, gc / (ga + gc + 1e-6)), L = {}, mO = n => slerp(chaoO[n], arO[n], ar), mN = n => slerp(chaoN[n], arN[n], ar);
    const dif = n => mul(tr(mO(n)), v.L[n]); L.pelve = mul(v.L.pelve, mul(tr(mO('pelve')), mN('pelve')));
    for (const n in VEM) { L[n] = mN(n); VEM[n].forEach(([a, k]) => { L[n] = mul(L[n], parte(dif(a), k)); }); }
    // asas: o ombro, o cotovelo e o punho do antigo; os dedos chegam depois
    const w = curva(ASA[nome] || [[0, 1]], f / Math.max(1, q - 1)), atr = V[Math.max(0, f - 3)], atr2 = V[Math.max(0, f - 5)];
    for (const l of 'ED') { const s = l === 'E' ? 1 : -1, ab = { ala: v.L['ala' + l], alb: v.L['alb' + l], alc: parte(v.L['alc' + l], .7), da: mul(parte(mul(tr(v.L['alc' + l]), atr2.L['alc' + l]), .5), parte(atr2.L['alc' + l], .30)), db: mul(parte(mul(tr(v.L['alc' + l]), atr.L['alc' + l]), .4), parte(atr.L['alc' + l], .18)), dc: parte(atr.L['alb' + l], .25) }; void s; for (const n in ab) L[n + l] = w >= 1 ? ab[n] : slerp(chaoN[n + l], ab[n], w); }
    const p0 = soma(N.pos.pelve, soma(soma(v.W.pelve.p, O.pos.pelve, -1), slerpD(ar)));
    let W = fkin(L, p0); for (const l of 'ED') perna(L, W, v, l);
    if (chama) { const k = .4 * suave(chama[0] - 16, chama[0] - 2, f) * (1 - suave(chama[1] - 6, chama[1] + 16, f)); busca(L, p0, noOsso(v.W.cab, O.pos.cab, BOCA_O), k, mul(v.W.cab.A, RX(-14))); }
    out.push({ L, p0, V: v, open: w });
  }
  return out;
}
const dCh = (() => { const v = velho(canais(clipe('parado')), 0); return soma(chaoN.d, soma(v.W.pelve.p, O.pos.pelve, -1), -1); })(), dAr = (() => { const c = canais(clipe('corre')), m = am(70, 12).map(f => velho(c, f).W.pelve.p); return soma(arN.d, soma([0, 1, 2].map(j => m.reduce((s, p) => s + p[j], 0) / 12), O.pos.pelve, -1), -1); })(), slerpD = k => dCh.map((x, i) => x + (dAr[i] - x) * k);
const OLHO_O = s => [.3 * s, 7.86, 4.72], OLHO_N = s => [N.olho[0] * s, N.olho[1], N.olho[2]];
const graus = m => 2 * Math.acos(Math.min(1, Math.abs(paraQ(m)[3]))) / G;
function refaz(nome) {
  const c = clipe(nome), Q = quadros(nome, c), q = c.quadros, K = N.BN.length, at = c.atores.find(a => a.nome === 'KAISEL'), novo = Array.from({ length: K * 12 }, () => new Float64Array(q)), cab = [], brilho = [], pal = new Float32Array(q * K * 12); Q.forEach((e, f) => {
    e.W = fkin(e.L, e.p0); N.BN.forEach((n, i) => { const w = e.W[n], t = soma(w.p, ap(w.A, N.pos[n]), -1); for (let k = 0; k < 9; k++) novo[i * 12 + k][f] = w.A[k] * ESC; for (let k = 0; k < 3; k++) novo[i * 12 + 9 + k][f] = t[k] * ESC; }); for (let k = 0; k < K * 12; k++) pal[f * K * 12 + k] = novo[k][f]; cab.push(e.W.cab); brilho.push(.24 * (1 + .9 * suave(16, 34, graus(e.L.boca)))); });
  const uB = novo.map((v, k) => J.linha(Array.from(v), k % 12 > 8 ? .004 : .002)), uBr = [J.linha(brilho, .006)];
  c.tr.forEach(t => { const u = t.g.find(g => g.u === 'uB'); if (u) { u.c = uB; if (t.mat !== 34) t.g.push({ u: 'uBr', c: uBr }); return; }
    if (t.mat === 6 && t.dono) { const g = t.g.find(g => g.u === '=m'), M = f => g.c.map(x => J.em(x, f)), p = M(0).slice(9).map(x => x / ESC), v = Q[t.de].V.W.cab, d = s => len(soma(p, noOsso(v, O.pos.cab, OLHO_O(s)), -1)), s = d(1) < d(-1) ? 1 : -1, sal = O.ol[s > 0 ? 0 : 1]; const L0 = mul(paraM(sal.q), [sal.s[0], 0, 0, 0, sal.s[1], 0, 0, 0, sal.s[2]]), L1 = [.052, .150, .066], S = [];
      for (let i = 0; i < t.n; i++) { const f = t.de + i, m = M(i), e = Q[f], A = mul(tr(e.V.W.cab.A), m.slice(0, 9).map(x => x / ESC)), k = [0, 1, 2].map(j => len(A.slice(j * 3, j * 3 + 3)) / sal.s[j]), B = mul(e.W.cab.A, paraM(sal.q)), o = noOsso(e.W.cab, N.pos.cab, OLHO_N(s)); void L0; S.push([...[0, 1, 2].flatMap(j => [0, 1, 2].map(r => B[j * 3 + r] * L1[j] * k[j] * ESC)), ...o.map(x => x * ESC)]); }
      g.c = S[0].map((_, j) => J.linha(S.map(x => x[j]), j > 8 ? .004 : .001)); }
    if (t.mat === 19 && nome === 'a1') { // a chama sai da boca nova e se junta ao caminho dela 6 blocos adiante
      const g = t.g.find(g => g.u === '~aP'), ic = t.g.find(g => g.u === '=ic').c[0], n = g.c.length / 4, S = g.c.map(x => Array.from({ length: t.n }, (_, i) => J.em(x, i)));
      for (let i = 0; i < t.n; i++) { const f = t.de + i, e = Q[f], a = noCena(at, f, noOsso(e.V.W.cab, O.pos.cab, BOCA_O).map(x => x * ESC)), b = noCena(at, f, noOsso(e.W.cab, N.pos.cab, BOCA_N).map(x => x * ESC)), m = Math.round(J.em(ic, i)), k = 1 - suave(SOPRO[1] - 8, SOPRO[1] + 8, f); for (let j = 0; j < Math.min(n, m); j++) { const d = Math.hypot(...[0, 1, 2].map(x => S[j * 4 + x][i] - a[x])), w = k * (1 - suave(.6, 6, d)); for (let x = 0; x < 3; x++) S[j * 4 + x][i] += (b[x] - a[x]) * w; } }
      g.c = S.map((v, j) => j % 4 === 3 ? g.c[j] : J.linha(v, .012)); }
    if (t.mat === 5) { const g = t.g.find(g => g.u === 'uP'); const cena = (f, p) => t.dono ? p : noCena(at, f, p);
      const f0 = t.de, a = g.c.map(x => J.em(x, 0)), dd = s => len(soma(a, cena(f0, noOsso(Q[f0].V.W.cab, O.pos.cab, OLHO_O(s)).map(x => x * ESC)), -1)), s = dd(1) < dd(-1) ? 1 : -1; longe[nome] = Math.max(longe[nome] || 0, Math.min(dd(1), dd(-1))); if (Math.min(dd(1), dd(-1)) > .8) return; const S = []; for (let i = 0; i < t.n; i++) S.push(cena(t.de + i, noOsso(Q[t.de + i].W.cab, N.pos.cab, OLHO_N(s)).map(x => x * ESC))); g.c = S[0].map((_, j) => J.linha(S.map(x => x[j]), .006)); } });
  return { c, pal, Q };
}
const longe = {}, noCena = (at, f, p) => { const y = J.em(at.c[3], f), C = Math.cos(y), Z = Math.sin(y); return [C * p[0] + Z * p[2] + J.em(at.c[0], f), p[1] + J.em(at.c[1], f), -Z * p[0] + C * p[2] + J.em(at.c[2], f)]; };
// ---- cores e brilho: o ciano claro do anime na barriga e nas asas, chifres claros, e quanto cada parte solta de luz (gPeso, lido por JwGl)
const CORPO = `{ gPeso = mix(1., mix(min(uBr * (1. + .14 * sin(uTm * 2.1)) * 2.6, 1.) * smoothstep(.2, 1.3, vQ.z), .06, step(1.2, vQ.x)), k); float g = smoothstep(.15, 1.5, vQ.z), nu3 = a * .6 + b * .4; vec3 ci = mix(vec3(.16, .68, .98), vec3(.50, .92, 1.04), smoothstep(-.40, .40, nu3)); ci = mix(vec3(.02, .16, .55), ci, g) * (.74 + .26 * ao) * (.86 + .14 * nv) * (1. + uHot * .3); vec3 ch = vec3(.70, .93, 1.) * (.50 + .50 * max(dot(N, normalize(vec3(.3, .75, .55))), 0.)) * (.55 + .45 * ao) + vec3(.02, .16, .30) * pow(1. - nv, 2.); c = mix(c, mix(ci, ch, step(1.2, vQ.x)), k); }`;
const ASAC = `{ gPeso = uBr * (1. + .14 * sin(uTm * 2.1)); float q = gn(vec3(u * 3., v * 2.6 - uTm * .12, id * 7.)) * .6 + gn(vec3(u * 7. + 4., v * 6., id * 5.)) * .4; vec3 ci = mix(vec3(.02, .44, .86), vec3(.20, .72, .96), smoothstep(-.40, .45, q + (v - .5) * .3)); float bo = smoothstep(.0, .035, bd) * smoothstep(.0, .035, f); gPeso *= bo; c = mix(vec3(.02, .15, .50), ci, bo) * (.80 + .20 * nv) * (1. + uHot * .3); }`;
function materiais() {
  const M = JSON.parse(fs.readFileSync(de + '/materiais.json')), e = N.olho.map(v => v.toFixed(3)).join(', '), tro = (s, a, b, obrig) => { const o = s.replace(a, () => b); if (obrig && o === s) throw Error('nao achei: ' + a); return o; };
  [33, 34, 35].forEach(i => { const m = M.mats[i]; if (!m.uni.uB || m.uni.uB[0] !== O.BN.length) throw Error('material ' + i + ' nao e do Kaisel antigo'); m.uni.uB = [N.BN.length, 16]; m.vs = tro(m.vs, 'uB[' + O.BN.length + ']', 'uB[' + N.BN.length + ']', 1); let f = m.fs;
    if (i !== 35) { f = tro(f, 'smoothstep(3.7, 4.1, p.z)', 'smoothstep(9., 9.7, p.y)', 1); f = tro(f, 'smoothstep(4.2, 5., abs(p.x))', 'smoothstep(4.4, 5.2, abs(p.x))', 1); }
    if (i === 34) f = tro(f, 'smoothstep(3.8, 4.2, vP.z)', 'smoothstep(9., 9.7, vP.y)', 1);
    if (i === 33) { f = tro(f, '.32, 7.86, 4.74', e, 1); f = tro(f, 'c = mix(c, en, k);', CORPO, 1); f = tro(f, 'if (e < 0.) discard;', 'if (vQ.y < -.5) e = max(e, .13 - uX * 1.9); if (e < 0.) discard;', 1); }
    if (i === 35) { f = tro(f, /float f = 1\.02[^;]*;/, 'float f = 1.04 + r1 * .02 - v;', 1); f = tro(f, /f = min\(f, \.72[^;]*;/, '', 1); f = tro(f, 'gl_FragColor = vec4(c, .15);', ASAC + ' gl_FragColor = vec4(c, .15);', 1); }
    if (i !== 34) { f = '#define PESO gPeso\nuniform float uBr; float gPeso = 1.;\n' + f; m.uni.uBr = 1; } m.fs = f; });
  return JSON.stringify(M);
}
async function malhas() {
  await SI.ready; const b = fs.readFileSync(KD + 'novo_malha.bin'), h = b.readUInt32LE(0), H = JSON.parse(b.slice(4, 4 + h)), B = b.buffer.slice(b.byteOffset + 4 + h, b.byteOffset + b.length), nv = k => { const [o, n, t] = H[k]; return new (t === '<u4' ? Uint32Array : Float32Array)(B, o, n); };
  // a fumaca nao passa na frente da barriga e dos chifres
  const limpa = (() => { const P = nv('P'), Q = nv('Q'), g = nv('gP'), X = nv('gI'), A = []; for (let i = 0; i < P.length; i += 3) if (Q[i + 1] < -.5) A.push(P[i], P[i + 1], P[i + 2]); const m = new Uint8Array(g.length / 3); for (let i = 0; i < m.length; i++) for (let j = 0; j < A.length; j += 3) { const x = A[j] - g[i * 3], y = A[j + 1] - g[i * 3 + 1], z = A[j + 2] - g[i * 3 + 2]; if (x * x + y * y + z * z < .03) { m[i] = 1; break; } } const o = []; for (let i = 0; i < X.length; i += 3) if (m[X[i]] + m[X[i + 1]] + m[X[i + 2]] < 2) o.push(X[i], X[i + 1], X[i + 2]); return Uint32Array.from(o); })();
  const M = J.leMalhas(fs.readFileSync(de + '/malhas.bin')), al = Float32Array.from({ length: 11 }, (_, i) => (i + 1) / 11);
  const faz = (gi, p, ix, extra, alvos) => { const P = nv(p + 'P'), n = P.length / 3, Nn = nv(p + 'N'), at = { position: { n: 3, d: P }, normal: { n: 3, d: Nn }, aB: { n: 3, d: nv(p + 'B') }, ...extra }; const S = 5, A = new Float32Array(n * S); for (let i = 0; i < n; i++) A.set([Nn[i * 3], Nn[i * 3 + 1], Nn[i * 3 + 2], extra.aQ ? extra.aQ.d[i * 3] : 0, extra.aQ ? extra.aQ.d[i * 3 + 1] : 0], i * S); const L = [ix]; alvos.forEach(a => { const o = SI.simplifyWithAttributes(L[L.length - 1], P, 3, A, S, [.5, .5, .5, .6, .4], null, a * 3, 1, [])[0]; if (o.length < L[L.length - 1].length * .8) L.push(o); });
    const us = new Int32Array(n).fill(-1), volta = []; const lods = L.map(l => Uint32Array.from(l, v => { if (us[v] < 0) { us[v] = volta.length; volta.push(v); } return us[v]; })); for (const k in at) if (!at[k].inst) { const a = at[k], d = new Float32Array(volta.length * a.n); volta.forEach((v, i) => { for (let j = 0; j < a.n; j++) d[i * a.n + j] = a.d[v * a.n + j]; }); at[k] = { n: a.n, d }; }
    console.log('malha', gi, 'era', M[gi].lods.map(x => x / 3).join('/'), 'virou', lods.map(l => l.length / 3).join('/')); M[gi].cru = J.escreveMalha({ nome: M[gi].nome, nv: volta.length, at, lods }); };
  const g2 = (a, w) => a.length ? a : new Float32Array(w); faz(30, '', nv('I'), { aO: { n: 2, d: nv('O') }, aQ: { n: 3, d: nv('Q') } }, [24000, 8000]);
  const ng = nv('gP').length / 3; faz(31, 'g', limpa, { aO: { n: 2, d: g2([], ng * 2) }, aQ: { n: 3, d: g2([], ng * 3) }, aL: { n: 1, inst: 1, d: al } }, [3600]); faz(32, 'a', nv('aI'), { aU: { n: 3, d: nv('aU') } }, []);
  return J.escreveMalhas(M);
}
(async () => {
  const L = fs.readdirSync(de + '/clipes').filter(f => /^kaisel_/.test(f)).map(f => f.slice(7, -4)), P = {}, bl = []; let of = 0, a = 0, d = 0; const M = await malhas(), mat = materiais();
  for (const n of L) { const v = fs.statSync(de + '/clipes/kaisel_' + n + '.jwc').size, r = refaz(n), b = J.escreveClipe(r.c); fs.writeFileSync(pra + '/clipes/kaisel_' + n + '.jwc', b); a += v; d += b.length; J.leClipe(b); if (previa) { const g = canais(clipe(n)), old = new Float32Array(r.c.quadros * O.BN.length * 12); for (let f = 0; f < r.c.quadros; f++) for (let k = 0; k < g.length; k++) old[f * g.length + k] = J.em(g[k], f); P[n] = [of, r.c.quadros, of + old.byteLength]; bl.push(Buffer.from(old.buffer), Buffer.from(r.pal.buffer)); of += old.byteLength + r.pal.byteLength; } }
  fs.writeFileSync(pra + '/malhas.bin', M); fs.writeFileSync(pra + '/materiais.json', mat); console.log('clipes', L.length, a, '->', d, 'malhas', fs.statSync(de + '/malhas.bin').size, '->', M.length, 'brilho dos olhos longe', JSON.stringify(longe));
  if (previa) { let j = Buffer.from(JSON.stringify(P)); j = Buffer.concat([j, Buffer.alloc((4 - j.length % 4) % 4, 32)]); const h = Buffer.alloc(4); h.writeUInt32LE(j.length); fs.writeFileSync(previa, Buffer.concat([h, j, ...bl])); }
})();
