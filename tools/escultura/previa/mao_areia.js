(() => {
const uni = { Time: { value: 0 }, A: { value: 1 }, Sobe: { value: 40 }, OlhoY: { value: 0 }, Desfaz: { value: 0 }, Claro: { value: 1 }, Corre: { value: .35 } }, V3 = (x, y, z) => new THREE.Vector3(x, y, z), sua = x => (x = Math.max(0, Math.min(1, x)), x * x * (3 - 2 * x)), PASSO = .62, NB = 9;
// a mesma pose do jogo (NrFx.gaHand): punho na altura wy, mão deitada por lean, dedos fechados por curl, braço caindo pra trás até o chão
function pose(M, t, wy, lean, dedo) {
  const b = M.m; let curl; b.ma.t.set(0, wy, 0); b.ma.r.set(lean, 0, Math.sin(t * .8) * .02);
  for (let i = 0; i < 4; i++) for (let k = 0; k < 3; k++) curl = dedo[i], b[`d${i}${k}`].r.set((curl * [1.15, 1.35, 1.2][k] + .10) * (.92 + .08 * i), 0, -(i - 1.5) * .06 * (1 - curl) * (k ? .3 : 1));
  curl = dedo[4]; for (let k = 0; k < 3; k++) b['p' + k].r.set(curl * (k ? .75 : .45), curl * (k ? 0 : .75), 0);
  const topo = V3(0, wy, 0).add(V3(0, -.55, 0).applyEuler(new THREE.Euler(lean, 0, 0))), C = new THREE.CatmullRomCurve3([V3(0, wy, 0).add(V3(0, .3, 0).applyEuler(new THREE.Euler(lean, 0, 0))), topo, V3(0, wy - 1.35, -.62 - .15 * lean), V3(0, Math.min(.5, wy - 1.7), -1.45), V3(0, -.7, -1.95 - .3 * (1 - lean)), V3(0, -3.5, -2.3), V3(0, -6.5, -2.4)]); C.arcLengthDivisions = 300; const L = C.getLength(), at = d => C.getPointAt(Math.min(1, Math.max(0, d / L))); const ini = .85;
  for (let i = 0; i < NB; i++) { const o = b['b' + i], d = ini + i * PASSO, p = at(d), y = at(d - .3).sub(at(d + .3)).normalize(), x = V3(1, 0, 0), z = x.clone().cross(y); o.q = new THREE.Quaternion().setFromRotationMatrix(new THREE.Matrix4().makeBasis(x, y, z)); o.t.set(p.x - o.p[0], p.y - o.p[1], p.z - o.p[2]); }
  b.mo.t.set(0, 0, -1.85); M.pose();
}
// o que a técnica pede a cada instante: altura do punho, quanto deita, quanto fecha
const e3 = x => 1 - (1 - Math.min(1, Math.max(0, x))) ** 3;
function pede(ato, s) {
  if (ato == 'brota') { const k = e3(s / .5); return [.6 + 1.9 * k, .15 - .25 * Math.sin(Math.PI * k), .9 * (1 - sua((s - .22) / .2))]; }
  if (ato == 'tapa') { const k = sua((s - .5) / .1); return [2.2 - .9 * k + .25 * sua(s / .4) * (1 - k), .5 + .9 * k - .30 * sua(s / .42) * (1 - k), .15]; }
  if (ato == 'agarra') { const k = sua((s - .4) / .3); return [2 - .6 * k, .5 + .6 * k - .15 * sua(s / .35) * (1 - k), .02 + .93 * sua((s - .5) / .2)]; }
  return [2.5, .15, .10];
}
// o punho segue o pedido e cada dedo é uma mola: fica pra trás no balanço, abre com ele e bate no chão um depois do outro
function molas(ato, s) { let [wy, lean, c] = pede(ato, 0); const f = Array(5).fill(ato == 'brota' ? Math.max(c, .9) : c), v = Array(5).fill(0), h = 1 / 120; for (let x = 0; x < s; x += h) { const q = pede(ato, x), a = lean; lean += (q[1] - lean) * h * 34; wy += (q[0] - wy) * h * 34; const bal = (lean - a) / h; for (let i = 0; i < 5; i++) { v[i] += ((q[2] + .05 * Math.sin(x * 1.4 + i * .9) - .055 * bal - f[i]) * (300 - 38 * i) - v[i] * 15) * h; f[i] = Math.max(-.32, Math.min(1.15, f[i] + v[i] * h)); } } return [wy, lean, f]; }
function anima(M, t, o) {
  let rise = 4, dis = 0, z = 0; uni.Corre.value = .35; const s = o.s || 0; let [wy, lean, curl] = molas(o.ato, o.ato == 'parado' ? 0 : Math.min(4, s)); if (o.ato == 'parado') curl = [0, 1, 2, 3, 4].map(i => .12 + .09 * Math.sin(t * 1.3 - i * .75));
  if (o.ato == 'brota') rise = -.4 + 4.4 * e3(s / .5);
  if (o.ato == 'tapa') { dis = sua((s - 1.2) / .7); z = 1.2 * sua((s - .5) / .12); }
  if (o.ato == 'agarra') { dis = sua((s - 1.8) / .5); z = 1.6 * sua((s - .4) / .3); }
  M.g.position.z = z; M.g.scale.setScalar(1.15); uni.Desfaz.value = dis; uni.Sobe.value = rise * 1.35 * 1.15; M.g.traverse(m => { if (m.isMesh) m.onBeforeRender = (r, s, c) => { uni.OlhoY.value = c.getWorldPosition(V3()).y; m.material.uniformsNeedUpdate = true; }; }); pose(M, t, wy, lean, curl);
}
MODELOS.push({ id: 'mao_areia', nome: 'Mão de areia do Gaara', esc: 'mao_areia.bin', glsl: 'mao_areia.txt', uni, passes: [{ f: 'contorno', ordem: 1, gorda: .020, lado: THREE.BackSide }, { f: 'areia', ordem: 2 }], anima, atos: { parado: ['Parada', 0], brota: ['Brotar', 1.6], tapa: ['Tapa', 2.4], agarra: ['Agarrar', 2.8] }, vistas: { corpo: [9, .5, .12, 2.2], palma: [5.5, .1, .02, 3], costas: [9, 2.7, .2, 2.2] }, nomes: { palma: 'Palma' }, bloco: 1, contra: '#3a2a18', luz: '#8a5a24',
  vistasTeste: { frente: [1.5, 3.6, 7.5, 0, 2.4], palma: [.6, 3.6, 4.2, 0, 3.1], lado: [-7, 3.5, 1.5, 0, 2], costas: [3.5, 4.5, -7.5, 0, 2.2] } });
})();
