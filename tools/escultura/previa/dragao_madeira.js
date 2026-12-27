(() => {
const uni = { Time: { value: 0 }, A: { value: 1 }, Claro: { value: 1 }, Some: { value: 0 }, Sem: { value: 0 }, Suga: { value: 0 } }, V3 = (x, y, z) => new THREE.Vector3(x, y, z), sua = x => (x = Math.max(0, Math.min(1, x)), x * x * (3 - 2 * x)), vai = (x, a, b) => sua((x - a) / (b - a)), PASSO = .65, NB = 26, CIMA = V3(0, 1, 0);
const curva = (L, f) => { const c = new THREE.CatmullRomCurve3(L.map(p => V3(...p)), !!f); c.arcLengthDivisions = 800; c.L = c.getLength(); return c; };
const pe = curva([[0, 6.6, 5.6], [0, 7.3, 4.0], [.2, 7.2, 1.9], [1.1, 5.8, -.4], [2.4, 3.6, -1.3], [2.2, 1.7, .2], [.2, .95, 1.1], [-2.3, 1.0, .5], [-3.5, .9, -1.6], [-3.0, .0, -3.6], [-2.4, -2.5, -4.4], [-2.4, -8, -4.4]]);
const voo = curva([[0, 3.2, 9.5], [7, 5.2, 6.4], [9.4, 8.0, 0], [5.4, 5.6, -7.0], [-1.6, 3.2, -8.0], [-8.0, 5.8, -5.2], [-9.4, 8.4, 1.4], [-5.6, 4.6, 7.2]], 1);
const sobe = curva([[0, -20, 0], [0, -8, 0], [.3, -2, 0], [1.3, .6, .5], [.5, 2.6, 1.6], [-1.3, 4.4, .7], [-1.2, 6.2, -1.1], [0, 7.8, -1.0], [.1, 8.3, .8], [0, 7.7, 2.8], [0, 6.8, 4.4]]);
function quadro(o, p, z, x) { x.addScaledVector(z, -x.dot(z)).normalize(); const y = z.clone().cross(x); o.q = new THREE.Quaternion().setFromRotationMatrix(new THREE.Matrix4().makeBasis(x, y, z)); o.t.set(p.x - o.p[0], p.y - o.p[1], p.z - o.p[2]); }
const rola = d => V3(Math.cos(2.9 + d / 2.35) * 2.3, 4.0 - Math.min(d, 15) * .21, Math.sin(2.9 + d / 2.35) * 2.3);
function anima(M, t, o) {
  const b = M.m, a = o.ato, voa = a == 'voar', nas = a == 'nascer', pega = a == 'pegar'; M.g.scale.setScalar(1); M.g.position.set(0, 0, 0); uni.Suga.value = 0; uni.Some.value = 0;
  // onde passa a espinha: d = quanto atrás da cabeça
  const s = o.s, k1 = nas ? 1 - Math.pow(1 - Math.min(1, s / 1.15), 2.4) : 1, corre = nas ? 17 + (sobe.L - 17.2) * k1 : 0, P = d => {
    let p; if (voa) p = voo.getPointAt((((t * 8.5 - d) / voo.L) % 1 + 1) % 1); else if (nas) p = sobe.getPointAt(Math.max(0, Math.min(1, (corre - d) / sobe.L)));
    else if (pega) { const w = vai(s, .1, .75), h = rola(Math.max(0, d - 1.6)), q = pe.getPointAt(Math.min(1, Math.max(0, (d + .4) / pe.L))); p = q.lerp(h, w * 1); const ap = Math.sin(t * 5.5 - d * .9) * .10 * w; p.x *= 1 - ap; p.z *= 1 - ap; } else p = pe.getPointAt(Math.min(1, Math.max(0, (d + .4) / pe.L)));
    const am = (voa ? .42 : nas ? .25 * k1 : .20) * sua(d / 3), w = d * .62 - t * (voa ? 6.2 : 1.5); p.y += Math.sin(w) * am; p.x += Math.cos(w * .9 + 1) * am * .8; return p; };
  const fr = d => P(d - .35).sub(P(d + .35)).normalize(), lado = V3(1, 0, 0);
  let ruge = nas ? vai(s, 1.0, 1.22) * (1 - vai(s, 1.95, 2.3)) : a == 'rugir' ? vai(s, .45, .62) * (1 - vai(s, 1.7, 2.1)) : 0, arma = a == 'rugir' ? vai(s, 0, .4) * (1 - vai(s, .42, .55)) : 0, frente = voa ? fr(.35) : V3(Math.sin(t * .55) * .16, -.10 + Math.sin(t * .8) * .04, 1).normalize(), cab = P(.35);
  if (nas) frente = fr(.4).lerp(V3(0, -.12, 1), vai(s, .7, 1.2)).normalize(); if (pega) { const w = vai(s, .25, .8); cab.lerp(V3(-2.1, 5.5 + Math.sin(t * 5.5) * .1, 1.4), w); frente.lerp(V3(.66, -.62, -.44), w).normalize(); uni.Suga.value = vai(s, .8, 1.2); }
  cab.addScaledVector(frente, .7 * ruge - .8 * arma); const treme = ruge * Math.sin(t * 47) * .03; frente.y += .22 * arma - .06 * ruge + treme; frente.normalize();
  lado.copy(CIMA).cross(frente).normalize(); quadro(b.cab, cab, frente, lado.clone()); for (let i = 0; i < NB; i++) { const d = .55 + i * PASSO; let p = P(d); if (i < 5) { const w = 1 - i / 5; p.lerp(cab.clone().addScaledVector(frente, -(d - .15)), w * w); } quadro(b['c' + i], p, i < 3 ? fr(d).lerp(frente, (3 - i) / 4).normalize() : fr(d), lado); }
  const morde = pega ? .30 + .10 * Math.sin(t * 5.5) : 0; b.jaw.r.x = .06 + .03 * Math.sin(t * 1.4) + (voa ? .26 + .06 * Math.sin(t * 6) : 0) + .66 * ruge + treme + morde - .05 * arma;
  // a tromba atrasa em relação à cabeça e chicoteia no rugido
  const tr = (k, f) => Math.sin(t * (voa ? 5.2 : 1.3) - f) * (voa ? .10 : .06) - k * ruge * (.20 + .05 * Math.sin(t * 21 - f * 2)) + k * arma * .22; b.tr1.r.set(tr(.6, 0), Math.sin(t * .9) * .05, 0); b.tr2.r.set(tr(1, .8), Math.sin(t * .9 - .7) * .08, 0); b.tr3.r.set(tr(1.5, 1.6), Math.sin(t * .9 - 1.4) * .10, 0);
  for (const [n, e] of [['E', 1], ['D', -1]]) { const w = Math.sin(t * (voa ? 6.2 : 1.2) + (e > 0 ? 0 : 2)) * (voa ? .28 : .08), g = pega ? .45 : ruge * .5; b['p' + n].r.set(w * .8, e * (w * .5 + (voa ? .55 : 0) - g * .6), e * (.10 + .2 * w)); b['m' + n].r.set(-w * .5 - g * .5, e * -.25 * g, 0); b['g' + n].r.set(.25 * w + (pega ? .5 : -.45 * ruge), 0, 0); }
  M.pose();
}
MODELOS.push({ id: 'dragao_madeira', nome: 'Dragão de Madeira', esc: 'dragao_madeira.bin', glsl: 'dragao_madeira.txt', uni, passes: [{ f: 'contorno', ordem: 1, gorda: .024, lado: THREE.BackSide, so: q => q.mat != 4 && q.mat != 3 }, { f: 'dragao', ordem: 2 }], anima, atos: { parado: ['Parado', 0], nascer: ['Nascer', 3.4], voar: ['Perseguir', 0], rugir: ['Rugir', 3], pegar: ['Enrolar no alvo', 4] }, vistas: { corpo: [24, .55, .10, 5.0], cabeca: [11.5, .75, .02, 7.5, 0, 5], perfil: [12.5, 1.5, .05, 7.3, 0, 4.8], costas: [24, 2.7, .25, 4.5] }, nomes: { cabeca: 'Cabeça', perfil: 'Perfil' }, bloco: 1.34, contra: '#39424b', luz: '#4a4a34',
  vistasTeste: { corpo: [11, 8, 22, 0, 5.4], cab: [5.5, 9.6, 14.5, 0, 9.0, 0, 6], perf: [11, 9.4, 6.5, 0, 9.2, 0, 5.5], frente: [0, 9.2, 16.5, 0, 9.2, 0, 5], costas: [-8, 11, -16, 0, 6], bra: [6, 6, 3, 1, 6, 0, -1], cima: [3, 17, 10, 0, 8.5, 0, 3] } });
})();
