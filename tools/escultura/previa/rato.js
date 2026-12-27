(() => {
const uni = { Time: { value: 0 }, A: { value: 1 }, Tom: { value: .235 }, Tom2: { value: .165 }, Tom3: { value: .112 }, Claro: { value: 1 } }, S = Math.sin;
function anima(M, t, o) {
  const b = M.m, corre = o.ato == 'correr', pe = o.ato == 'pe'; M.g.scale.setScalar(5); 
  for (let i = 0; i < 3; i++) { const f = t * (15 + i * 2) + i * 2.1, x = [0, .52, -.46][i], z = [.08, -.05, -.10][i]; b['r' + i].t.set(o.so == null ? x - i : -i, 0, o.so == null ? z : 0); b['r' + i].s = o.so == null || o.so == i ? 1 : .0001; b['r' + i].r.y = corre ? 0 : [.35, -.45, .7][i] * (o.so == null ? 1 : 0);
    b['c' + i].t.y = corre ? Math.abs(S(f)) * .03 : pe ? .055 : 0; b['c' + i].r.x = corre ? S(f + .8) * .12 : pe ? -.62 : S(t * 2.3 + i) * .015; b['h' + i].r.set(corre ? -.06 : (pe ? .35 : 0) + S(t * 9 + i * 3) * .035 * (S(t * .9 + i * 2) > 0), corre ? 0 : S(t * .8 + i * 1.7) * .35, 0);
    for (const [p, d] of [['fE', 0], ['fD', .6], ['bE', 3.1], ['bD', 3.6]]) b[p + i].r.x = corre ? S(f + d) * 1.0 : pe ? (p[0] == 'f' ? .25 + S(t * 11 + d * 4) * .15 : .62) : 0;
    for (let j = 0; j < 6; j++) b[`t${j}${i}`].r.set(j == 0 && pe ? .62 : 0, S(t * (corre ? 9 : 1.7) + i * 2 - j * .7) * (corre ? .16 : .13) + [.16, -.20, .10][i], 0); }
  M.pose();
}
MODELOS.push({ id: 'rato', nome: 'Ratos da Makima', esc: 'rato.bin', glsl: 'rato.txt', uni, passes: [{ f: 'contorno', ordem: 1, gorda: .0022, lado: THREE.BackSide, so: q => q.mat < 2 }, { f: 'rato', ordem: 2 }], anima, atos: { parado: ['Farejando', 0], correr: ['Correr', 0], pe: ['Em pé', 0] }, vistas: { corpo: [6, .6, .22, .5], perto: [3, .25, .10, .55], lado: [6, 1.5, .1, .5] }, nomes: { perto: 'De perto' }, bloco: 5, contra: '#2c2430', luz: '#5a3040',
  vistasTeste: { corpo: [2.2, 2, 5, 0, .4], lado: [4.2, 1.0, .4, 0, .4], cara: [.9, 1.0, 3.0, 0, .5, .4, .8], cima: [-1.5, 3.2, -2.8, 0, .3] } });
})();
