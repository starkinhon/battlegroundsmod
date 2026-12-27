(() => {
const uni = { Time: { value: 0 }, Op: { value: 1 }, Claro: { value: 1 } }, sua = x => (x = Math.max(0, Math.min(1, x)), x * x * (3 - 2 * x)), N = ['Pakkun', 'Bull', 'Urushi', 'Shiba', 'Bisuke', 'Akino', 'Uhei', 'Guruko'], X = [-1.2, 0, 1.55, -2.35, 2.75, -3.45, 3.9, -.55], Z = [.95, -.35, .15, .1, .55, -.35, -.35, 1.05];
function anda(b, i, f, k, boca) {   // galope: f = passo, k = quanto
  const S = Math.sin; [['fE', 0], ['fD', .7], ['bE', 3.3], ['bD', 3.9]].forEach(([p, d]) => { b[p + i].r.x = -S(f + d) * .85 * k; b[p + '2' + i].r.x = (p[0] == 'f' ? 1 : -1) * Math.max(0, Math.cos(f + d)) * .9 * k; }); b['c' + i].r.x = S(f + 1.2) * .10 * k; b['c' + i].t.y = Math.abs(S(f)) * .07 * k; b['q' + i].r.x = boca;
}
function anima(M, t, o) {
  const b = M.m, so = o.so; M.g.position.set(0, 0, 0);
  for (let i = 0; i < 8; i++) { const r = b['r' + i], v = Math.sin(t * (1.6 + i * .13) + i * 2); r.t.set(X[i] - 3 * i, 0, Z[i]); r.r.set(0, -X[i] * .13, 0); r.s = 1; anda(b, i, 0, 0, .04 + .10 * Math.max(0, Math.sin(t * 5 + i)) * (i % 3 == 0)); b['h' + i].r.set(v * .05, Math.sin(t * .6 + i * 1.7) * .22, 0); b['t' + i].r.y = Math.sin(t * (4 + i % 3 * 2) + i) * .30 * (i != 1); b['c' + i].t.y = v * .004;
    if (o.ato == 'correr') { r.r.y = 0; anda(b, i, t * (i == 0 ? 17 : 11 + i * .3) + i, 1, .25 + .1 * Math.sin(t * 6 + i)); b['h' + i].r.set(-.1, 0, 0); }
    if (so != null && i != so) r.s = .0001; if (so != null && i == so) { r.t.set(-3 * i, 0, 0); r.r.y = 0; }
    if (o.ato == 'morder') { const a = i / 8 * 6.283 + .3, d = .04 * i + .02 * ((i * 5) % 3), lt = o.s - d, k = sua(lt / .35), R = 1 + [.1, .55, .25, .22, .22, .28, .32, .26][i], h = o.s > .75; const de = 2.6, q = de + (R - de) * k, pulo = h ? 0 : Math.sin(Math.min(1, Math.max(0, lt) / .35) * Math.PI) * .9 - 1.2 * (1 - sua(lt / .12)); r.s = lt < 0 ? .0001 : 1; r.t.set(Math.cos(a) * q - 3 * i, pulo, Math.sin(a) * q); r.r.set(h ? 0 : -.4 * Math.sin(Math.min(1, lt / .35) * 3.14), Math.atan2(-Math.cos(a), -Math.sin(a)), 0); anda(b, i, o.s * 18 + i, h ? .12 : 1 - k, h ? .10 + .06 * Math.sin(o.s * 30 + i) : .55 * (1 - k)); b['h' + i].r.set(h ? Math.sin(o.s * 30 + i) * .06 : -.2, 0, h ? Math.sin(o.s * 17 + i * 2) * .12 : 0); } }
  M.pose();
}
MODELOS.push({ id: 'ninken', nome: 'Cães ninja do Kakashi', esc: 'ninken.bin', glsl: 'ninken.txt', uni, passes: [{ f: 'contorno', ordem: 1, gorda: .0045, lado: THREE.BackSide, so: q => [0, 1, 11].includes(q.mat) }, { f: 'cao', ordem: 2 }], anima, atos: { parado: ['Matilha', 0], correr: ['Correr', 0], morder: ['Atacar', 3.5] }, vistas: { corpo: [8.2, .25, .16, .45], pakkun: [1.5, .35, .10, .30, -1.2], bull: [3.4, .5, .08, .65], lado: [6, 1.35, .10, .5] }, nomes: { pakkun: 'Pakkun', bull: 'Bull' }, bloco: 1, contra: '#2b3138', luz: '#4a4436', jog: 2.3, jogz: -2,
  vistasTeste: Object.assign({ todos: [.8, 1.5, 6, 0, .4] }, ...N.map((n, i) => { const e = [.42, 1.5, 1, 1, .95, 1, 1.15, 1][i]; return { ['f' + i]: [1.1 * e, 1.15 * e, 2.6 * e, 0, .44 * e], ['l' + i]: [2.9 * e, .7 * e, .15 * e, 0, .42 * e], ['r' + i]: [.35 * e, .85 * e, 1.75 * e, 0, .62 * e], ['c' + i]: [-.9 * e, 2.4 * e, -1.6 * e, 0, .4 * e] }; })) });
})();
