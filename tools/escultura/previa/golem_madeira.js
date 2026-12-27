(() => {
const uni = { Time: { value: 0 }, A: { value: 1 }, Corte: { value: -50 }, Claro: { value: 1 } }, sua = x => (x = Math.max(0, Math.min(1, x)), x * x * (3 - 2 * x)), V3 = (x, y, z) => new THREE.Vector3(x, y, z), Q = () => new THREE.Quaternion();
const mira = (s, p) => Q().setFromUnitVectors(V3(0, -1, 0), p.clone().sub(V3(s * 5.4, 10.6, 0)).normalize()), solto = (s, b) => Q().setFromEuler(new THREE.Euler(b, 0, s * .15));
function anima(M, t, o) {
  const b = M.m, r = Math.sin(t * 1.1) * .04; let L = solto(1, -.12 + r), R = solto(-1, -.12 - r), sobe = 1, ab = 0; b.antE.q = Q().setFromEuler(new THREE.Euler(-.42, 0, 0)); b.antD.q = Q().setFromEuler(new THREE.Euler(-.42, 0, 0));
  if (o.ato == 'erguer') sobe = 1 - Math.pow(1 - Math.min(1, o.s / 2), 3);
  if (o.ato == 'soco') { const k = o.s, w = Q().setFromUnitVectors(V3(0, -1, 0), V3(-.2, .9, -.45).normalize()), h = mira(-1, V3(-2, 2.5, 13)), e = Q().setFromEuler(new THREE.Euler(-.12, 0, 0)); const f = R.clone(); if (k < .8) R.slerp(w, sua(k / .8)); else if (k < 1) R = w.slerp(h, ((k - .8) / .2) ** 2); else if (k < 2.2) R = h; else R = h.slerp(f, sua((k - 2.2) / .8)); if (k > .7 && k < 2.6) b.antD.q = e; }
  b.braE.q = L; b.braD.q = R; b.cab.r.y = Math.sin(t * .6) * .07; b.cab.r.x = .04; b.drag.r.y = Math.sin(t * .8 + 1) * .09; b.drag.r.x = Math.sin(t * 1.1) * .05; b.raiz.t.y = -3 - 27 * (1 - sobe);
}
MODELOS.push({ id: 'golem', nome: 'Golem de Madeira', esc: 'golem_madeira.bin', glsl: 'golem_madeira.txt', uni, passes: [{ f: 'contorno', ordem: 1, gorda: .055, lado: THREE.BackSide, so: q => ![3, 4].includes(q.mat) }, { f: 'golem', ordem: 2 }], anima, atos: { parado: ['Parado', 0], erguer: ['Sair do chão', 5], soco: ['Soco', 4] }, vistas: { corpo: [34, .5, .10, 7.5], rosto: [9, .35, .02, 12.4], dragao: [11, .75, .05, 11, 3], costas: [34, 3.5, .15, 7.5] }, nomes: { dragao: 'Dragão' }, bloco: 1.8, contra: '#27303a', luz: '#4a3a22', jog: 9, jogz: 8,
  vistasTeste: { frente: [0, 7, 38, 0, 6], tq: [19, 9, 33, 0, 6], rosto: [0, 12.4, 10, 0, 12.4], rtq: [5, 12.8, 9, .4, 12.4], costas: [-9, 11, -31, 0, 8.5], dragao: [10, 12.5, 10, 3, 11], mao: [12, 3, 9, 6, 1] } });
})();
