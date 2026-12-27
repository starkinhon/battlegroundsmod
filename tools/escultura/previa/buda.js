(() => {
const uni = { Time: { value: 0 }, A: { value: 1 }, Some: { value: 0 }, Claro: { value: 1 } }, V3 = (x, y, z) => new THREE.Vector3(x, y, z), NR = 7, NO = 9, NC = 16, UP = V3(0, 1, 0);
const sua = x => (x = Math.max(0, Math.min(1, x)), x * x * (3 - 2 * x)), sai = x => 1 - Math.pow(1 - Math.max(0, Math.min(1, x)), 3), entre = (a, b, x) => sua((x - a) / (b - a)), corpo = q => !/^(brac|mao)/.test(q.nome);
const base = (x, y, z) => new THREE.Quaternion().setFromRotationMatrix(new THREE.Matrix4().makeBasis(x, y, z));
// mão: dedos pra frente (f), palma virada pra p
const maoQ = (f, p) => { const z = f.clone().normalize(), y = p.clone().negate(); y.addScaledVector(z, -y.dot(z)).normalize(); return base(V3().crossVectors(y, z), y, z); };
let bra = null;
function braco(M) { const d = { ossos: M.d.ossos.map(o => ({ nome: o.nome, pai: o.pai, p: o.p })), pecas: M.d.pecas.filter(q => !corpo(q)) }, m = new Modelo(d, M.comum, M.glsl, uni, M.passes); M.g.add(m.g); return { m, seg: 0 }; }
// um braço saindo da vaga v: s segundos desde o aviso; alvo no chão; grande = palma gigante. Devolve se já voltou
function ataca(M, B, v, alvo, s, t, grande) {
  const b = M.m, P = [], g = b[`v${v}_m`].p, k = g[0], w = g[1], j = g[2], r = b[`v${v}_r`].p, lado = r[2] > 0 ? 'E' : 'D', A = b[`k${k}_${j}`].M, C = b[`k${k}_${j + 1}`].M;
  const leva = q => { const a = V3(...q), c = a.clone(); return a.applyMatrix4(A).lerp(c.applyMatrix4(C), w); }; for (let i = 0; i < 8; i++) P.push(leva(b[`v${v}_${i}`].p));
  const D0 = P[7].clone().sub(P[6]).normalize(), Q0 = maoQ(D0, V3(0, 0, 1)), W0 = P[7], AN = P[0], WT = grande ? 1.6 : .75, DT = grande ? .26 : .15, HT = grande ? 3 : .6, BT = .9, esc = (grande ? 19 : 4.6) / 2.65, len = 2.65 * esc;
  const ch = alvo.clone().sub(AN).setY(0).normalize(), fora = V3(Math.sign(AN.x || W0.x || 1), 0, 0);
  // onde o pulso fica com a palma em cima do alvo, e o alto de onde ela cai
  const chao = alvo.clone().addScaledVector(ch, -len * .42).setY(alvo.y + len * .075), alto = chao.clone().addScaledVector(ch, -len * .55).setY(alvo.y + (grande ? 21 : 10)), arma = alto.clone().addScaledVector(ch, grande ? -5 : -2.2).add(V3(0, grande ? 5 : 2.2, 0));
  const QA = maoQ(ch.clone().multiplyScalar(.45).addScaledVector(UP, .9), ch.clone().addScaledVector(UP, -.35)), QB = maoQ(ch, V3(0, -1, 0)), Q = Q0.clone(), W = W0.clone(); let cres = 0, dedo = 0, abre = 0, onda = 0, solto = 0, lon = 0;
  const pega = Math.min(1, s / WT);
  if (s < WT) { const e = entre(0, .62, pega), f = entre(.55, 1, pega); W.lerp(alto, e).add(V3(fora.x * Math.sin(e * Math.PI) * (grande ? 5 : 2.5), Math.sin(e * Math.PI) * 2.5, 0)); W.lerp(arma, f); Q.slerp(QA, entre(.12, .8, pega)); cres = entre(.05, .75, pega); lon = e; dedo = .28 * Math.sin(Math.PI * entre(.1, .7, pega)) - .30 * f; abre = f; const tr = f * .05 * len * .2; W.x += Math.sin(t * 43) * tr; W.y += Math.sin(t * 37 + 2) * tr; }
  else if (s < WT + DT) { const e = (s - WT) / DT, q = e * e; W.copy(arma).lerp(chao, q); W.addScaledVector(ch, Math.sin(q * Math.PI) * len * .14); Q.copy(QA).slerp(QB, Math.pow(e, 1.3)); cres = 1; lon = 1; dedo = -.30 - .25 * Math.sin(e * Math.PI) + .30 * q; abre = 1; }
  else if (s < WT + DT + HT) { const e = s - WT - DT, m = Math.exp(-7 * e); W.copy(chao); W.y -= len * .018 * m * Math.cos(e * 26); Q.copy(QB); cres = 1; lon = 1; dedo = -.20 * m * Math.cos(e * 24) + .10 * sua((e - .15) / .3); abre = 1 - .6 * sua(e / .3); onda = m * Math.cos(e * 22) * .22; }
  else { const e = (s - WT - DT - HT) / BT, q = sua(e); W.copy(chao).lerp(W0, q); W.y += Math.sin(q * Math.PI) * (grande ? 9 : 4); Q.copy(QB).slerp(Q0, sua((e - .12) / .88)); cres = 1 - q; lon = 1 - sua((e - .3) / .7); dedo = .55 * Math.sin(Math.PI * Math.min(1, e * 1.15)); abre = .4 * (1 - q); solto = Math.sin(Math.PI * q); }
  const S = (r[0] / 2.65) * (1 - cres) + esc * cres, frente = V3(0, 0, 1).applyQuaternion(Q), X = V3(1, 0, 0).applyQuaternion(Q), Lw = AN.distanceTo(W), pts = [];
  // o caminho: perto do leque é o próprio braço dele; longe, um arco por cima do ombro da estátua que chega no pulso já na direção da mão
  const D1 = P[2].clone().sub(P[0]).normalize(), c1 = AN.clone().addScaledVector(D1, Math.max(11, Lw * .42)).add(V3(fora.x * Lw * .10, Lw * .12, Lw * .10)), c2 = W.clone().addScaledVector(frente, -Lw * .22).add(V3(0, Lw * (.16 - .08 * solto), 0)), off = W.clone().sub(W0), cr = new THREE.CatmullRomCurve3(P, false, 'catmullrom', .5);
  for (let i = 0; i < NC; i++) { const u = 1 - i / (NC - 1), a = (1 - u) ** 3, bb = 3 * u * (1 - u) ** 2, c = 3 * u * u * (1 - u), d = u ** 3, q = AN.clone().multiplyScalar(a).addScaledVector(c1, bb).addScaledVector(c2, c).addScaledVector(W, d), n = cr.getPoint(u).addScaledVector(off, Math.pow(u, 1.5)); n.lerp(q, lon); n.y += onda * Math.sin(u * 9) * (1 - u) * u * 4 * S; pts.push(n); }
  const N = B.m.m, x = X.clone(), rz = r[1] * (1 + .03 * (k - 3)); for (let i = 0; i < NC; i++) { const u = 1 - i / (NC - 1), f = (i ? pts[i - 1].clone().sub(pts[Math.min(NC - 1, i + 1)]) : frente.clone()).normalize(); if (i == 1) f.lerp(frente, .5).normalize(); x.addScaledVector(f, -x.dot(f)).normalize(); const o = N['c' + i]; o.s = rz * (1 - u) * (1 + (grande ? 2.0 : .60) * cres) + S * u; poe(o, pts[i], base(x, V3().crossVectors(f, x), f)); }
  const m = N.mao; m.s = S; poe(m, W, Q); const L = lado == 'E' ? 1 : -1;
  for (const n of ['E', 'D']) for (let i = 0; i < 4; i++) { const at = dedo * (1 + .12 * i); N[`d${n}${i}a`].r.x = at * .8 + .03 * Math.sin(t * 2 + i); N[`d${n}${i}a`].r.y = (n == 'E' ? 1 : -1) * (1.5 - i) * .11 * abre; N[`d${n}${i}b`].r.x = at * .9; } N.pE.r.y = .35 * abre; N.pD.r.y = -.35 * abre;
  B.m.pose(); B.m.g.visible = true; B.m.g.children.forEach(q => { const n = q.userData.q.nome; q.visible = n.startsWith('brac') || n.startsWith('mao' + lado); if (q.userData.ps.f == 'contorno') q.material.uniforms.Gorda.value = .05 * (1 + .25 * (S - 1)) / S; });
  return s < WT + DT + HT + BT; }
const poe = (o, at, q) => { o.q = q; o.t.set(at.x - o.p[0], at.y - o.p[1], at.z - o.p[2]); };
const GR = 6, CHUVA = [[0, 6, 19], [-9, 0, 22], [8, 0, 26], [-3, 0, 17], [12, 0, 18], [-13, 0, 27], [2, 0, 25]];
function anima(M, t, o) {
  const b = M.m, er = o.ato == 'erguer', s = o.s; let u = er ? (s - 1.0) / 2.2 : 9, sobe = er ? sai(s / 3.2) : 1, bate = er ? s - 3.2 : 9; uni.Some.value = o.ato == 'desfaz' ? entre(1, 3.2, s) : 0;
  const G = o.ato == 'topo' ? s : -1, puxa = G < 0 ? 0 : entre(.2, 1.4, G) * (1 - entre(1.6, 1.86, G)), vai = G < 0 ? 0 : entre(1.6, 1.86, G) * (1 - entre(2.4, 4.4, G)), eco = G < 1.86 ? 0 : Math.exp(-2.2 * (G - 1.86)) * Math.sin((G - 1.86) * 13), pal = bate < 0 ? 0 : Math.exp(-3 * bate) * Math.sin(bate * 15);
  b.raiz.t.y = -27 * (1 - sobe); b.raiz.r.x = (er ? Math.sin(s * 31) * .004 * (1 - sobe) : 0);
  // as mãos se fecham em prece quando o leque termina de abrir
  const ab = er ? 1 - entre(2.75, 3.2, s) : .0; b.anE.r.y = .42 * ab - .03 * pal; b.anD.r.y = -.42 * ab + .03 * pal; b.anE.r.x = b.anD.r.x = .10 * ab; b.cab.r.x = er ? .16 * (1 - entre(1.6, 3, s)) : .02 * Math.sin(t * .5) * 0;
  for (let k = 0; k < NR; k++) for (let j = 0; j < NO; j++) { const f = (-148 + 37 * j) * Math.PI / 180, a = Math.abs(f) / 2.583, x = (u - k * .09 - a * .22) / .48, v = sua(x), mo = x > 1 ? Math.exp(-4 * (x - 1)) * Math.sin((x - 1) * 9) : 0, B = b['k' + k + '_' + j], at = k * .05 + a * .12;
    B.s = (.10 + .90 * v) * (1 + .035 * mo + .02 * pal); B.r.z = f * (1 - v) * .85 - f * .035 * mo + Math.sin(t * .7 - a * 3 + k * .9) * .010 * v - f * .05 * puxa + f * .045 * eco; B.r.x = -(1 - v) * .45 + Math.sin(t * .9 + f * 2 + k * .6) * .012 * v - .10 * puxa + .13 * vai * (1 - at) + .05 * eco * (1 + k * .15) + .03 * pal; }
  M.pose(); if (!bra) bra = [0, 1, 2, 3, 4, 5, 6].map(() => braco(M)); bra.forEach(q => q.m.g.visible = false); const fora = new Set();
  if (o.ato == 'chuva') CHUVA.forEach((p, i) => { const q = s - .3 - i * .36 - Math.floor(i / 3) * .3, v = [6, 3, 2, 0, 9, 7, 5][i]; if (q >= 0 && ataca(M, bra[i], v, V3(p[0], 0, p[2]), q, t, 0)) fora.add('vaga' + v); else bra[i].m.g.visible = false; });
  if (G >= 0) { if (ataca(M, bra[0], GR, V3(1, 0, 27), G, t, 1)) fora.add('vaga' + GR); else bra[0].m.g.visible = false; }
  M.g.children.forEach(m => { if (m.userData.q) m.visible = corpo(m.userData.q) && !fora.has(m.userData.q.nome); });
}
MODELOS.push({ id: 'buda', nome: 'Buda de Mil Mãos', esc: 'buda.bin', glsl: 'buda.txt', uni, passes: [{ f: 'contorno', ordem: 1, gorda: .05, lado: THREE.BackSide }, { f: 'buda', ordem: 2 }], anima, atos: { parado: ['Parado', 0], erguer: ['Erguer', 6], chuva: ['Chuva de mãos', 6], topo: ['Palma gigante', 7], desfaz: ['Desfazer', 4] }, vistas: { corpo: [74, .35, .06, 15], rosto: [11, .3, .0, 13.8], estatua: [32, .5, .06, 9], ataque: [84, 1.0, .16, 13, 0, 9], costas: [74, 3.5, .12, 15] }, nomes: { estatua: 'Estátua' }, bloco: 2.52, contra: '#2b3138', luz: '#4a3c26', jog: 11, jogz: 12 });
})();
