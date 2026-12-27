(() => {
const uni = { Time: { value: 0 }, A: { value: 1 }, Alcance: { value: 40 }, Bate: { value: 0 } }, sua = x => (x = Math.max(0, Math.min(1, x)), x * x * (3 - 2 * x)), V3 = (x, y, z) => new THREE.Vector3(x, y, z), mist = (a, b, k) => a.clone().lerp(b, Math.max(0, Math.min(1, k)));
const RX = a => new THREE.Quaternion().setFromAxisAngle(V3(1, 0, 0), a), base = (x, y, z) => new THREE.Quaternion().setFromRotationMatrix(new THREE.Matrix4().makeBasis(x, y, z)), limp = (x, a, b) => Math.max(a, Math.min(b, x));
// o mesmo alcance de dois ossos do jogo (SusanooArm.pose): frente +Z, X pra esquerda dele, medidas em blocos / s
function pose(M, om, mao, polo, s, fecha, dobra) {
  const b = M.m, L1 = 2.1, L2 = 2, to = mao.clone().sub(om), d = to.clone().normalize(), D = limp(to.length() / s, .6, (L1 + L2) * .995), pz = polo.clone().addScaledVector(d, -polo.dot(d)).normalize().negate(), y = d.clone().negate(), x = y.clone().cross(pz);
  const a1 = Math.acos(limp((L1 * L1 + D * D - L2 * L2) / (2 * L1 * D), -1, 1)), dn = Math.acos(limp((L1 * L1 + L2 * L2 - D * D) / (2 * L1 * L2), -1, 1));
  b.om.t.copy(om).divideScalar(s); b.om.q = base(x, y, pz).multiply(RX(a1)); b.co.q = RX(-(Math.PI - dn)); b.pu.q = RX(dobra);
  for (let k = 0; k < 4; k++) { b['n' + k].q = RX(.15 + fecha * (1.35 + .05 * k)); b['j' + k].q = RX(.1 + fecha * 1.5); }
  b.po.q = new THREE.Quaternion().setFromEuler(new THREE.Euler(fecha * .9, 0, .5 - fecha * .9)); M.pose();
}
function escudo(M, olha, s) { const b = M.m, c = V3(0, -2.1, 0).applyMatrix4(b.co.M), p = V3(0, -4.1, 0).applyMatrix4(b.pu.M), fd = p.clone().sub(c).normalize(), n = olha.clone().addScaledVector(fd, -olha.dot(fd)).normalize(), x = fd.clone().cross(n); b.es.q = base(x, fd, n); b.es.t.copy(c.lerp(p, .5)).addScaledVector(n, .70).sub(V3(12, 0, 0)); M.pose(); }
function anima(M, t, o) {
  const esp = o.ato == 'corte' || o.ato == 'lamina'; uni.Bate.value = 0; uni.Alcance.value = 40; M.g.scale.setScalar(1.15);
  M.g.traverse(m => { const n = m.userData.q && m.userData.q.nome; if (n) m.visible = /^(lamina|guarda|aurala|espinho)$/.test(n) ? esp : /^(escudo|escudof|medalha|magatamas|cristal|auraes)$/.test(n) ? !esp : true; });
  if (esp) { const g = 9, a = o.ato == 'corte' ? o.s * 20 : 0, eo = x => 1 - (1 - Math.min(1, x)) ** 3, th = o.ato == 'corte' ? (a < g ? -1 - 1.1 * eo(a / g) : -2.1 + 3.5 * eo((a - g) / 4)) : -.5 + Math.sin(t * .7) * .05, d = V3(Math.sin(th), 0, Math.cos(th)), om = V3(-1.6, 4.2, -.6).multiplyScalar(1.2);
    pose(M, om, d.clone().multiplyScalar(3.85 * 1.2).add(om).add(V3(0, -.5, 0)), d.clone().negate().add(V3(0, .3, 0)), 1.2, 1, -.15); if (o.ato == 'corte') { uni.Alcance.value = 18 * sua(a / 5); uni.Bate.value = a > g && a < g + 3 ? 1 : 0; uni.A.value = 1 - sua((a - 24) / 10); } else uni.A.value = 1; M.pose(); return; }
  uni.A.value = 1; const om = V3(-1.5, 3.4, -1), gu = V3(.5, 2.1, 2.5), r = Math.sin(t * 1.2) * .04; let mao = gu.clone().add(V3(0, r, 0)), f = .85, dob = .2, polo = V3(-1, -.6, 0), olha = V3(0, .1, 1);
  if (o.ato == 'guarda') { const k = sua(o.s / .6); mao = mist(V3(-1.6, .8, .4), gu, k); uni.Alcance.value = 14 * k; }
  if (o.ato == 'agarra') { const g = o.s * 20 - 8, al = V3(0, 3.6, 3.4); if (g > 0) { const aperto = Math.max(0, 1 - (g % 12) / 4) * (g > 6 && g < 60); olha = V3(-1, .25, -.2); polo = V3(-1, -.6, -.5); dob = -.2; mao = mist(gu, al, sua(g / 4)); f = g < 4 ? 0 : sua((g - 4) / 3) + .35 * aperto; uni.Bate.value = aperto; if (g > 60) { mao = g < 66 ? mist(al, V3(-.9, 4, 1.6), sua((g - 60) / 5)) : mist(mist(V3(-.9, 4, 1.6), V3(.4, 3.2, 5.6), sua((g - 66) / 4)), V3(.2, 2.8, 4.6), sua((g - 72) / 20)); f = g < 68 ? 1 : .1; } } }
  pose(M, om, mao, polo, 1.15, f, dob); escudo(M, olha.normalize(), 1.15);
}
MODELOS.push({ id: 'madara', nome: 'Braço do Susanoo do Madara', esc: 'braco_madara.bin', glsl: 'braco_madara.txt', uni, passes: [{ f: 'braco', ordem: 1, fundo: 1, so: q => q.mat < 11 }, { f: 'contorno', ordem: 2, gorda: .016, lado: THREE.BackSide, so: q => q.mat < 11 && q.mat != 5 }, { f: 'braco', ordem: 3, so: q => q.mat < 11 }, { f: 'chama', ordem: 4, soma: 1, lado: THREE.FrontSide, so: q => q.mat == 11 }], anima,
  atos: { parado: ['Guarda', 0], guarda: ['Erguer o escudo', 3], agarra: ['Agarrar e arremessar', 5], lamina: ['Lâmina', 0], corte: ['Corte', 2] }, vistas: { corpo: [12, .5, .10, 3], escudo: [7, .1, .05, 2.8, 0], ombro: [6, -1.2, .2, 3.8, -1.5], costas: [12, 3.4, .15, 3] }, nomes: { escudo: 'Escudo', ombro: 'Ombro' }, bloco: 1, contra: '#141c33', luz: '#1c3d8a',
  vistasTeste: { frente: [0, 3.5, 10, 0, 3], tq: [6, 5, 8, 0, 3], lado: [-10, 4, 2, 0, 3], costas: [-3, 6, -9, 0, 3], escudo: [.5, 3.5, 6.5, 0, 2.6], ombro: [-5, 6.2, .5, -1.6, 3.8], mao: [3.2, 4, 7, .4, 3], lam: [3, 12, 14, -2, 4], punho: [-6.4, 6.5, 3.4, -3.6, 4.4] } });
})();
