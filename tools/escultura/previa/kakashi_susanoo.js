(() => {
const UNI = { Time: { value: 0 }, Rise: { value: 2 }, H: { value: 16.5 }, A: { value: 1 }, FadeY: { value: .15 }, FadeW: { value: 2.1 } };
const corpo = q => q.mat < 11;
const PASSES = [{ f: 'susanoo', ordem: 1, fundo: 1, so: corpo }, { f: 'contorno', ordem: 2, gorda: .020, lado: THREE.BackSide, so: q => ![5, 6, 7, 8].includes(q.mat) && corpo(q) }, { f: 'susanoo', ordem: 3, so: corpo }, { f: 'chama', ordem: 4, soma: 1, lado: THREE.FrontSide, so: q => q.mat == 11 }, { f: 'shuriken', ordem: 5, so: q => q.mat > 11 }];
// pose de um braço (s = 1 é o lado +x): direção de cada trecho e pra onde fica o lado de fora. Igual ao KakashiRig.
const POSES = { solto: [[.14, -1, .06], [1, .14, 0], [.10, -1, .26], [1, .10, .1], [.04, -1, .16], [1, 0, .1]],
  cruz: [[-.46, -.62, .66], [.9, -.35, .1], [-.95, .20, .16], [.2, -.45, .85], [-.62, .74, .20], [-.55, -.70, .35]],
  joga: [[.12, .10, 1], [1, 0, -.1], [-.05, .05, 1], [1, .2, 0], [0, .25, 1], [.5, .9, 0]] };
function eixo(d, l, s) { const y = new THREE.Vector3(d[0] * s, d[1], d[2]).normalize().negate(), x = new THREE.Vector3(l[0], l[1] * s, l[2] * s); x.addScaledVector(y, -x.dot(y)).normalize(); return new THREE.Quaternion().setFromRotationMatrix(new THREE.Matrix4().makeBasis(x, y, new THREE.Vector3().crossVectors(x, y))); }
function braco(M, s, k, th) { const n = s > 0 ? 'E' : 'D'; let pai = new THREE.Quaternion();
  ['bra', 'ant', 'mao'].forEach((o, i) => { const q = p => eixo(POSES[p][i * 2], POSES[p][i * 2 + 1], s); const w = q('solto').slerp(q('cruz'), k).slerp(q('joga'), th); M.m[o + n].q = pai.clone().invert().multiply(w); pai = w; }); if (s > 0) M.m.braE.t.set(0, 0, .30 * k * (1 - th)); }
const sua = x => (x = Math.max(0, Math.min(1, x)), x * x * (3 - 2 * x)), V3 = (x, y, z) => new THREE.Vector3(x, y, z);
function anima(M, t, o) {
  const b = M.m, s = Math.sin(t * 1.1); let k = o.k || 0, th = o.th || 0, voo = -1; UNI.Rise.value = 2; UNI.A.value = 1;
  if (o.ato == 'erguer') UNI.Rise.value = 1.15 * sua(o.s / 1.6);
  if (o.ato == 'erguer' || o.ato == 'cruzar' || o.ato == 'lancar') k = sua((o.s - (o.ato == 'erguer' ? .9 : .2)) / .5);
  if (o.ato == 'lancar') { th = sua((o.s - 1.4) / .45); if (o.s > 1.9) { const r = sua((o.s - 1.9) / .4); k = 1 - r; th = 1 - r; voo = o.s - 1.9; } }
  b.peito.t.y = s * .03; b.cab.r.y = Math.sin(t * .5) * .05; b.cab.r.x = s * .015;
  for (const [n, e] of [['E', 1], ['D', -1]]) { b['asa' + n].r.y = e * (.06 * Math.sin(t * .9 + .4)); b['asa' + n].r.z = e * .035 * Math.sin(t * .9); braco(M, e, k, th); }
  M.pose(); for (const [n, e] of [['E', 1], ['D', -1]]) { const q = b['shur' + n], m = V3(e * 1.78, 6.35, 0).applyMatrix4(b['mao' + n].M); m.y += .55; m.z += .25; if (voo >= 0) { m.lerpVectors(V3(e * 1.7, 11, 4.5), V3(e * .8, 1, 60), voo * .9); } q.t.copy(m); q.s = voo > 1 ? .0001 : .68 * Math.min(1, k * 1.6 + th + (voo >= 0)) || .0001; q.r.set(voo >= 0 ? .5 : 1.42, t * (voo >= 0 ? 26 : 5) * e, .1 * e, 'XYZ'); }
}
MODELOS.push({ id: 'susanoo', nome: 'Susanoo do Kakashi', esc: 'kakashi_susanoo.bin', glsl: 'kakashi_susanoo.txt', uni: UNI, passes: PASSES, anima, alvo: [0, 8, 0], dist: 27, atos: { parado: ['Parado', 0], erguer: ['Erguer', 4], cruzar: ['Braços cruzados', 6], lancar: ['Lançar shurikens', 3.4] }, vistas: { corpo: [30, .45, .06, 6.6], rosto: [6.2, .35, -.02, 12.2], asas: [30, 3.6, .12, 8], maos: [9, .1, .05, 9.8] }, bloco: 1.305, nomes: { maos: 'Mãos' }, contra: '#16222e',
  vistasTeste: { mao: [4.2, 7.2, 2.6, 2.1, 6.8], sode: [5.5, 13, 5, 1.9, 10.4], cima: [5, 17, 11, 0, 11], cruz: [0, 10.5, 9, 0, 10.6], frente: [0, 8, 27, 0, 7.6], tq: [15, 9, 21, 0, 7.6], costas: [-8, 9, -26, 0, 7.6], rosto: [0, 12.2, 5.6, 0, 12.3], rtq: [3.6, 12.0, 4.6, 0, 12.2], perfil: [6.4, 12.2, 1.0, 0, 12.4], tronco: [3, 10, 10, 0, 8.6], pes: [3, 3, 8, 0, 2.4], ponta: [9, 14.6, 5, 4.9, 13.4], longe: [4, 3, 46, 0, 8] } });
})();
