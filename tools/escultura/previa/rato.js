(() => {
const uni = { Time: { value: 0 }, A: { value: 1 }, Tom: { value: .235 }, Tom2: { value: .165 }, Tom3: { value: .112 }, Claro: { value: 1 } }, S = Math.sin;
const sua = x => (x = Math.max(0, Math.min(1, x)), x * x * (3 - 2 * x)), acaso = (i, n) => { const q = S(i * 127.1 + n * 311.7) * 43758.5; return q - Math.floor(q); };
// parado: cada rato vive em trechos de 2,2 s: vira seco pra outro lado, fareja em rajadas, às vezes fica de pé (MakimaFx.drawRat, mesmos números)
function vida(i, t) { const T = t / 2.2 + i * .37, n = Math.floor(T), f = (T - n) * 2.2, v = m => (acaso(i, m) - .5) * 1.5, pe = acaso(i, n + 50) > .62 ? sua((f - .35) / .18) * (1 - sua((f - 1.75) / .22)) : 0; return { vira: v(n - 1) + (v(n) - v(n - 1)) * sua(f / .16), pe, fareja: acaso(i, n + 90) > .3 || pe ? S(t * 34 + i) * sua((f - .5) / .1) * (1 - sua((f - 1.5) / .2)) : 0, pulo: S(Math.PI * Math.min(1, f / .16)) * Math.abs(v(n) - v(n - 1)) }; }
function anima(M, t, o) {
  const b = M.m, corre = o.ato == 'correr', deP = o.ato == 'pe'; M.g.scale.setScalar(5);
  for (let i = 0; i < 3; i++) { const g = t * (15 + i * 2) + i * 2.1, x = [0, .52, -.46][i], z = [.08, -.05, -.10][i], L = corre ? { vira: 0, pe: 0, fareja: 0, pulo: 0 } : vida(i, t); if (deP) L.pe = 1; const pe = L.pe; b['r' + i].t.set(o.so == null ? x - i : -i, 0, o.so == null ? z : 0); b['r' + i].s = o.so == null || o.so == i ? 1 : .0001; b['r' + i].r.y = corre ? S(g * .5) * .05 : [.35, -.45, .7][i] * (o.so == null ? 1 : 0) + L.vira * .55;
    b['c' + i].t.y = corre ? Math.max(0, S(g)) * .045 : pe * .055 + L.pulo * .012; b['c' + i].r.x = corre ? S(g + .8) * .17 : -.62 * pe + S(t * 2.3 + i) * .015; b['h' + i].r.set(corre ? -.06 - S(g + .8) * .10 : .35 * pe + L.fareja * .045, corre ? 0 : L.vira * .35 + S(t * .8 + i * 1.7) * .08, 0);
    for (const [p, d] of [['fE', 0], ['fD', .45], ['bE', 3.1], ['bD', 3.5]]) b[p + i].r.x = corre ? S(g + d) * 1.15 : pe * (p[0] == 'f' ? .25 + S(t * 11 + d * 4) * .15 : .62) + L.pulo * (p[0] == 'f' ? -.3 : .25);
    for (let j = 0; j < 6; j++) b[`t${j}${i}`].r.set((j == 0 ? .62 * pe : 0) + (corre ? S(g - j * .6) * .07 : 0), S(t * (corre ? 9 : 1.7) + i * 2 - j * .7) * (corre ? .16 : .13) + [.16, -.20, .10][i] - L.vira * .10, 0); }
  M.pose();
}
MODELOS.push({ id: 'rato', nome: 'Ratos da Makima', esc: 'rato.bin', glsl: 'rato.txt', uni, passes: [{ f: 'contorno', ordem: 1, gorda: .0022, lado: THREE.BackSide, so: q => q.mat < 2 }, { f: 'rato', ordem: 2 }], anima, atos: { parado: ['Farejando', 0], correr: ['Correr', 0], pe: ['Em pé', 0] }, vistas: { corpo: [6, .6, .22, .5], perto: [3, .25, .10, .55], lado: [6, 1.5, .1, .5] }, nomes: { perto: 'De perto' }, bloco: 5, contra: '#2c2430', luz: '#5a3040',
  vistasTeste: { corpo: [2.2, 2, 5, 0, .4], lado: [4.2, 1.0, .4, 0, .4], cara: [.9, 1.0, 3.0, 0, .5, .4, .8], cima: [-1.5, 3.2, -2.8, 0, .3] } });
})();
