(() => {
const UNI = { Time: { value: 0 }, Rise: { value: 2 }, H: { value: 16.5 }, A: { value: 1 }, FadeY: { value: .15 }, FadeW: { value: 2.1 } };
const corpo = q => q.mat < 11;
const PASSES = [{ f: 'susanoo', ordem: 1, fundo: 1, so: corpo }, { f: 'contorno', ordem: 2, gorda: .020, lado: THREE.BackSide, so: q => ![5, 6, 7, 8].includes(q.mat) && corpo(q) }, { f: 'susanoo', ordem: 3, so: corpo }, { f: 'chama', ordem: 4, soma: 1, lado: THREE.FrontSide, so: q => q.mat == 11 }, { f: 'shuriken', ordem: 5, so: q => q.mat > 11 }];
// pose de um braço (s = 1 é o lado +x): direção de cada trecho e pra onde fica o lado de fora. Igual ao KakashiRig.
const POSES = { solto: [[.14, -1, .06], [1, .14, 0], [.10, -1, .26], [1, .10, .1], [.04, -1, .16], [1, 0, .1]],
  cruz: [[-.46, -.62, .66], [.9, -.35, .1], [-.95, .20, .16], [.2, -.45, .85], [-.62, .74, .20], [-.55, -.70, .35]],
  recua: [[.42, -.62, -.66], [1, .30, .1], [-.10, .42, .90], [.95, .1, .1], [0, .85, .52], [.6, .5, -.4]],
  segue: [[-.05, -.42, .92], [1, 0, 0], [-.42, -.42, .80], [.9, .1, .4], [-.38, -.85, .35], [.8, .1, .5]],
  joga: [[.12, .10, 1], [1, 0, -.1], [-.05, .05, 1], [1, .2, 0], [0, .25, 1], [.5, .9, 0]] };
function eixo(d, l, s) { const y = new THREE.Vector3(d[0] * s, d[1], d[2]).normalize().negate(), x = new THREE.Vector3(l[0], l[1] * s, l[2] * s); x.addScaledVector(y, -x.dot(y)).normalize(); return new THREE.Quaternion().setFromRotationMatrix(new THREE.Matrix4().makeBasis(x, y, new THREE.Vector3().crossVectors(x, y))); }
const sua = x => (x = Math.max(0, Math.min(1, x)), x * x * (3 - 2 * x)), V3 = (x, y, z) => new THREE.Vector3(x, y, z);
const mola = x => x <= 0 ? 0 : 1 - Math.exp(-5.5 * x) * Math.cos(9 * x), vai = (x, a, b) => sua((x - a) / (b - a));
// A pose do Susanoo, igual ao KakashiSusanoo.pose: t = segundos desde que nasceu (99 = já de pé), k = braços cruzados, th = 0..1 armando o lançamento, dep = segundos depois de lançar (-1 = ainda não)
function pose(M, t, nasce, k, th, dep) {
  const b = M.m, solta = dep >= 0, r = Math.sin(t * 1.1), r2 = Math.sin(t * 1.1 - .7);
  const curva = 1 - vai(nasce, .75, 1.45), abre = mola((nasce - 1.0) / 1.1), ergue = Math.sin(Math.PI * vai(nasce, 1.0, 2.1));   // sobe encolhido, depois levanta a cabeça e abre as asas
  const arma = solta ? 0 : Math.sin(Math.PI * Math.min(1, th / .92)) * (th < .92), bate = solta ? vai(dep, 0, .10) * (1 - vai(dep, .30, .95)) : 0, eco = solta ? Math.exp(-3.2 * dep) * Math.sin(9 * dep) : 0;
  b.peito.t.y = r * .05 - .25 * curva; b.peito.r.set(.46 * curva - .10 * ergue + .04 * k - .20 * arma + .26 * bate + r * .012, Math.sin(t * .45) * .02, 0);
  b.cab.r.set(.42 * curva - .22 * ergue + .05 * k + .10 * arma - .16 * bate - r2 * .016, Math.sin(t * .5) * .05 * (1 - k), 0);
  ['E', 'D'].forEach((n, i) => { const e = i ? -1 : 1, bt = Math.sin(t * .9 + .4 - i * .25);
    b['asa' + n].r.set(0, e * (.85 * (1 - abre) + .05 * bt + .20 * arma - .42 * eco), e * (-.38 * (1 - abre) + .045 * Math.sin(t * .9 - i * .25) + .10 * arma - .20 * eco));
    let pai = new THREE.Quaternion(); const w0 = [0, 1, 2].map(j => { const q = p => eixo(POSES[p][j * 2], POSES[p][j * 2 + 1], e), at = 1 - j * .12;   // o antebraço e a mão chegam um pouco depois
      let w = q('solto').slerp(q('cruz'), Math.min(1, Math.max(0, k * (1 + j * .25) - j * .25))); if (th > 0) w.slerp(q('recua'), vai(th, 0, .42)).slerp(q('joga'), Math.pow(vai(th, .46, .96), 1 + j * .5));
      if (solta) { w = q('joga').slerp(q('segue'), vai(dep, 0, .10 + .05 * j)).slerp(q('solto'), vai(dep, .28 + .07 * j, .95 + .1 * j)); } return w; });
    ['bra', 'ant', 'mao'].forEach((o, j) => { b[o + n].q = pai.clone().invert().multiply(w0[j]).multiply(new THREE.Quaternion().setFromEuler(new THREE.Euler(r2 * .012 * (1 - k), 0, 0))); pai = w0[j]; });
    b['bra' + n].t.set(0, 0, i ? 0 : .30 * k * (1 - Math.min(1, th * 3))); });
}
function anima(M, t, o) {
  const b = M.m; let k = 0, th = 0, dep = -1, n = 99; UNI.Rise.value = 2; UNI.A.value = 1;
  if (o.ato == 'erguer') { n = o.s; UNI.Rise.value = 1.15 * sua(o.s / 1.6); k = sua((o.s - .8) / .5 - .6); }
  if (o.ato == 'cruzar') k = sua((o.s - .2) / .5);
  if (o.ato == 'lancar') { k = sua((o.s - .2) / .5); th = Math.min(1, Math.max(0, (o.s - 1.4) / .45)); if (o.s > 1.9) { dep = o.s - 1.9; k = 0; th = 0; } }
  pose(M, t, n, k, th, dep); M.pose();
  for (const [n, e] of [['E', 1], ['D', -1]]) { const q = b['shur' + n], m = V3(e * 1.78, 6.35, 0).applyMatrix4(b['mao' + n].M); m.y += .55; m.z += .25; if (dep >= 0) m.lerpVectors(V3(e * 1.7, 11, 4.5), V3(e * .8, 1, 60), dep * .9); q.t.copy(m); q.s = dep > 1 ? .0001 : .68 * Math.min(1, k * 1.6 + th + (dep >= 0)) || .0001; q.r.set(dep >= 0 ? .5 : 1.42, t * (dep >= 0 ? 26 : 5) * e, .1 * e, 'XYZ'); }
}
MODELOS.push({ id: 'susanoo', nome: 'Susanoo do Kakashi', esc: 'kakashi_susanoo.bin', glsl: 'kakashi_susanoo.txt', uni: UNI, passes: PASSES, anima, alvo: [0, 8, 0], dist: 27, atos: { parado: ['Parado', 0], erguer: ['Erguer', 4], cruzar: ['Braços cruzados', 6], lancar: ['Lançar shurikens', 3.4] }, vistas: { corpo: [30, .45, .06, 6.6], rosto: [6.2, .35, -.02, 12.2], asas: [30, 3.6, .12, 8], maos: [9, .1, .05, 9.8] }, bloco: 1.305, nomes: { maos: 'Mãos' }, contra: '#16222e',
  vistasTeste: { mao: [4.2, 7.2, 2.6, 2.1, 6.8], sode: [5.5, 13, 5, 1.9, 10.4], cima: [5, 17, 11, 0, 11], cruz: [0, 10.5, 9, 0, 10.6], frente: [0, 8, 27, 0, 7.6], tq: [15, 9, 21, 0, 7.6], costas: [-8, 9, -26, 0, 7.6], rosto: [0, 12.2, 5.6, 0, 12.3], rtq: [3.6, 12.0, 4.6, 0, 12.2], perfil: [6.4, 12.2, 1.0, 0, 12.4], tronco: [3, 10, 10, 0, 8.6], pes: [3, 3, 8, 0, 2.4], ponta: [9, 14.6, 5, 4.9, 13.4], longe: [4, 3, 46, 0, 8] } });
})();
