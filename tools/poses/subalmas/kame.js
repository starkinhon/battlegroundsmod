// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Mestre Kame: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Kame.java.
// Referências (anime), CLARAS: Suiken (Jackie Chun) = o corpo sempre tombando, uma mão alta como se segurasse a taça, a outra
// baixa e uma perna dobrada; Força Máxima = agachado largo e os braços flexionados na frente do peito; Kamehameha = mãos no
// quadril, mais agachado que o Goku; Bankoku Bikkuri Sho = as mãos juntas e depois os dois braços esticados com as mãos
// abertas; Mafuba = braços abertos, palmas pra frente, e o corpo inteiro levando o vento até o pote.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, dispara, depois, tecnica } = K;

// ---- Z: bêbado por 80 ticks; com alguém na frente, os golpes pegam em 19, 22, 38, 41 e 55 ----
const TOMBA = d => ({ ...BASE, hip: [1.8 * d, 10.4, 0], fr: [-3.4, 0, d > 0 ? 3 : -2], fl: [3.4, 0, d > 0 ? -2 : 3], cy: 16 * d, lean: 4, tilt: -15 * d, ra: d > 0 ? [30, 26] : [60, -46], re: d > 0 ? .5 : .3, la: d > 0 ? [-60, -46] : [-30, 26], le: d > 0 ? .3 : .5, hp: -4 });
const BEBE = { ...BASE, hip: [0, 10.8, -1.2], fr: [-3, 0, 2.4], fl: [3, 0, -3], cy: 10, lean: -16, tilt: 6, ra: [-4, 46], re: 1, la: [-70, -44], le: .3, hp: -24 };
const TONTO = 84, bebado = [{ t: 0, ...PARADO }, { t: 5, nome: 'Tomba pra um lado', ...TOMBA(1), ease: 'inout' }];
[[12, -1], [19, 1, 1], [27, -1, -1], [35, 1], [43, -1], [51, 1, -1], [59, -1, 1], [67, 1], [75, -1], [TONTO, 1]].forEach(([t, d, l = 0], i) => bebado.push({ t, nome: i === 0 ? 'E pro outro' : undefined, ...TOMBA(d), lean: 4 + 12 * l, hp: -4 - 9 * l, hip: [1.8 * d, 10.4 - .5 * Math.abs(l), -1.2 * l], ease: 'inout' }));
bebado.push({ t: TONTO + 9, ...FIM });
const suiken = [
  { t: 0, ...PARADO }, { t: 5, nome: 'Bebe', ...BEBE, ease: 'out' }, { t: 8, ease: 'linear' }, { t: 12.4, nome: 'Tropeça pra frente', ...TOMBA(-1), hip: [-1.4, 9.8, 1.6], lean: 24, hp: -18, ease: 'inout' },
  { t: 16.4, ...BASE, hip: [.8, 10, -1.4], fr: [-3, 0, -5], fl: [3, 0, 3.4], cy: -46, lean: 2, tilt: -14, ra: [110, 10], re: .4, la: [-40, 10], le: .5, hp: 4, ease: 'inout' }, { t: 17.8, cy: -50, ease: 'linear' },
  { t: 19, nome: 'Soco torto', ...BASE, hip: [-.8, 9.2, 2.6], fr: [-3.4, 0, -6.6], fl: [3.4, 0, PASSO(9.2, 2.6)], cy: 42, lean: 20, tilt: 14, ra: [44, 8], xr: 1.16, la: [-120, -10], le: .5, hp: -14, ease: 'in' }, { t: 20.4, xr: 1, cy: 36, ease: 'out' },
  { t: 22, nome: 'E o outro', ...BASE, hip: [.8, 9.4, 3], fr: [-3.4, 0, -6], fl: [3.4, 0, PASSO(9.4, 3)], cy: -44, lean: 18, tilt: -14, la: [-46, 4], xl: 1.16, ra: [110, 6], re: .5, hp: -12, ease: 'in' }, { t: 24, xl: 1, ease: 'out' },
  { t: 30, nome: 'Quase cai', ...BASE, hip: [-1, 9.6, -3.4], fr: [-3.4, 0, -7.6], fl: [3.6, 4.6, 6], cy: -30, lean: -34, tilt: -10, ra: [92, 30], la: [-80, 40], hp: 24, ease: 'inout' }, { t: 33.4, hip: [-1.2, 9.2, -3.8], lean: -38, ra: [92, 10], la: [-80, 56], ease: 'inout' }, { t: 36.4, ...BASE, hip: [0, 9.6, -1], fr: [-3.4, 0, -7], fl: [3.4, 0, 5.6], cy: -58, lean: -4, tilt: -6, ra: [84, 30], re: .5, la: [-40, -40], hp: 4, ease: 'inout' },
  { t: 38, nome: 'Palma na volta', ...BASE, hip: [0, 9.2, 2.6], fr: [-3.4, 0, -6.6], fl: [3.4, 0, PASSO(9.2, 2.6)], cy: 54, lean: 18, tilt: 8, ra: [52, 12], xr: 1.18, la: [-110, -30], le: .5, hp: -14, ease: 'in' }, { t: 39.4, xr: 1.02, ease: 'out' },
  { t: 41, nome: 'Rasteira', ...BASE, hip: [.8, 10.8, 6], fl: [3.4, 0, 9.9], fr: [-1.6, 2, 13], cy: -24, lean: -10, tilt: -14, ra: [100, -20], la: [-100, -56], hp: 10, ease: 'in' }, { t: 43, fr: [1, 2.2, 13], cy: -32, ease: 'out' }, { t: 45.6, ...TOMBA(-1), hip: [-.4, 10.4, 4], fr: [-3.4, 2.6, 5], fl: [3.4, 0, 9.9], lean: 0, ease: 'inout' },
  { t: 48.6, nome: 'Levanta cambaleando', ...TOMBA(-1), hip: [-1.2, 9.6, 2], fr: [-3.4, 0, -4.6], fl: [3.4, 0, 9.9], lean: 0, ease: 'inout' }, { t: 52.8, ...maos({ ...BASE, hip: [0, 8.8, 1], fr: [-3.4, 0, -4.6], fl: [3.4, 0, 9.9], cy: -26, lean: 6, tilt: 4, hp: -4 }, { r: [-6, 15, 1], l: [-1, 16.4, 4.6] }), ease: 'inout' }, { t: 54, hip: [0, 8.6, .8], ease: 'linear' },
  { t: 55.2, nome: 'As duas palmas', ...maos({ ...BASE, hip: [0, 8.6, 3], fr: [-3.4, 0, -4.8], fl: [3.4, 0, 9.9], lean: 24, hp: -20 }, { r: [-2.4, 17.6, 15.6], l: [2.4, 19, 15.6] }), xr: 1.18, xl: 1.18, ease: 'in' }, { t: 57.4, xr: 1.04, xl: 1.04, lean: 22, ease: 'out' }, { t: 62, ease: 'linear' }, { t: 70, ...FIM }];
const palma = [{ t: 0, ...TOMBA(-1), cy: -40, ra: [90, 14] }, { t: 1.2, nome: 'Palma torta', ...BASE, hip: [-1, 9.4, 2.4], fr: [-3.4, 0, -6.2], fl: [3.4, 0, PASSO(9.4, 2.4)], cy: 48, lean: 14, tilt: 14, ra: [48, 8], xr: 1.18, la: [-110, 10], le: .5, hp: -10, ease: 'in' }, { t: 3, xr: 1.02, ease: 'out' }, { t: 6, ease: 'linear' }, { t: 12, ...FIM }];

// ---- X: incha em três bombadas (1, 8 e 15) ----
const FLEX = u => maos({ ...BASE, hip: [0, 10.2 - 1.2 * u, 0], fr: [-4.6 - u, 0, -1.4], fl: [4.6 + u, 0, 1.4], lean: 14 + 6 * u, hp: -10 }, { r: [-3 + 1.4 * u, 15.6, 9], l: [3 - 1.4 * u, 15.6, 9] });
const max = [{ t: 0, ...PARADO }, { t: 1.6, nome: 'Fecha os punhos', ...FLEX(0), ease: 'out' }, { t: 3, ...FLEX(0), lean: 8, ease: 'out' }, { t: 6.8, ...BASE, hip: [0, 11, 0], fr: [-4.8, 0, -1.4], fl: [4.8, 0, 1.4], lean: -8, ra: [80, 40], la: [-80, 40], re: .8, le: .8, hp: -6, ease: 'inout' },
  { t: 8.4, nome: 'O peito incha', ...BASE, hip: [0, 9.8, 0], fr: [-5, 0, -1.4], fl: [5, 0, 1.4], lean: -2, ra: [84, 14], la: [-84, 14], re: 1, le: 1, sr: [0, 1, 0], sl: [0, 1, 0], hp: 2, ease: 'in' }, { t: 10, lean: -5, ease: 'out' }, { t: 13.4, ...BASE, hip: [0, 11, -.6], fr: [-5.4, 0, -1.4], fl: [5.4, 0, 1.4], lean: -14, ra: [84, -20], la: [-84, -20], hp: 0, ease: 'inout' },
  { t: 15.4, nome: 'Força Máxima', ...FLEX(1), ease: 'in' }, ...treme(FLEX(1), 15.4, 24, { passo: 1.4, forca: 1.4 }), { t: 34, ...FIM }];

// ---- X de novo: Kamehameha Max: 26 de carga e 44 de feixe ----
const CONCHA = maos({ ...BASE, hip: [-.4, 7.4, -1.4], fr: [-5.6, 0, -8.8], fl: [5, 0, 6.2], cy: -58, lean: 18, tilt: 4, hp: -6 }, { r: [-8.6, 11.4, -3], l: [-8.2, 13.4, -1] });
const HA = maos({ ...BASE, hip: [0, 7.2, -.4], fr: [-5.6, 0, -9.4], fl: [5.2, 0, 8], lean: 24, hp: -22 }, { r: [-1.8, 17.4, 12.8], l: [1.8, 17.4, 12.8] });
const kamehameha = [{ t: 0, ...PARADO }, { t: 3, nome: 'Junta as mãos', ...maos({ ...BASE, hip: [0, 10, 0], fr: [-4.4, 0, -4], fl: [4, 0, 3.4], cy: -8, lean: 10, hp: -4 }, { r: [-1.6, 17, 10.4], l: [1.6, 17, 10.4] }), ease: 'out' },
  { t: 8, nome: 'Agacha até o chão', ...CONCHA, ease: 'inout' }, ...treme(CONCHA, 8, 25.8, { passo: 1.8, forca: 1 }), ...depois(dispara(CONCHA, HA, 46, { nome: 'HA!', forca: 1.1, meio: maos({ ...HA, cy: -20 }, { r: [-4, 15.6, 7.6], l: [-1.4, 16.4, 8.4] }) }), 26)];

// ---- C: o choque pega no 6, segura 40 e estoura no 46 ----
const PRECE = maos({ ...BASE, hip: [0, 10.2, -1], fr: [-4, 0, -4.4], fl: [3.8, 0, 3.8], lean: -2, hp: 4 }, { r: [-1, 20, 7.6], l: [1, 20, 7.6] });
const CHOQUE = maos({ ...BASE, hip: [0, 9, .4], fr: [-4.4, 0, -7], fl: [4.2, 0, 6.6], lean: 16, hp: -14 }, { r: [-3.6, 19, 13], l: [3.6, 19, 13] });
const choque = [{ t: 0, ...PARADO }, { t: 3.4, nome: 'Junta as mãos', ...PRECE, ease: 'out' }, { t: 4.8, hip: [0, 9.8, -1.6], ease: 'linear' }, { t: 6.2, nome: 'Bankoku Bikkuri Sho', ...CHOQUE, xr: 1.18, xl: 1.18, ease: 'in' }, ...treme(CHOQUE, 6.2, 43.4, { passo: 1.2, forca: 1.2, nome: 'Não larga' }),
  { t: 45, ...CHOQUE, hip: [0, 9, -1.4], lean: 8, xr: .9, xl: .9, ease: 'inout' }, { t: 46.4, nome: 'Estoura', ...CHOQUE, hip: [0, 8.6, 1.8], lean: 22, xr: 1.2, xl: 1.2, ease: 'in' }, { t: 49, lean: 19, xr: 1.02, xl: 1.02, ease: 'out' }, { t: 52, ease: 'linear' }, { t: 61, ...FIM }];

// ---- V: postura 9, o vento ergue até o 36, gira no alto até o 52, entra no pote (à direita dele) até o 68 ----
const ABERTO = { ...BASE, hip: [0, 9.6, -.8], fr: [-5, 0, -4.4], fl: [5, 0, 4], lean: -8, ra: [74, 8], la: [-74, 8], hp: 0 };
const VENTO = maos({ ...BASE, hip: [0, 8.8, 1], fr: [-5, 0, -6.4], fl: [4.8, 0, 7], lean: 16, hp: -14 }, { r: [-4, 18.6, 13], l: [4, 18.6, 13] });
const ERGUE = maos({ ...BASE, hip: [0, 10, -.4], fr: [-5, 0, -5], fl: [4.8, 0, 5], lean: -10, hp: -16 }, { r: [-5, 31, 7], l: [5, 31, 7] });
const roda = (t, a) => ({ t, ...ERGUE, hip: [1.2 * Math.cos(a), 10, -.4], cy: 16 * Math.cos(a), tilt: -7 * Math.cos(a), lean: -10 + 5 * Math.sin(a), ra: [ERGUE.ra[0], ERGUE.ra[1] - 14 * (1 - Math.sin(a)) / 2], la: [ERGUE.la[0], ERGUE.la[1] - 14 * (1 + Math.sin(a)) / 2], ease: 'inout' });
const POTE = maos({ ...BASE, hip: [-1.4, 7.4, 1.8], fr: [-5.6, 0, 7.6], fl: [4.6, 0, -6.4], cy: -26, lean: 38, tilt: 5, hp: -10 }, { r: [-9, 8.4, 13], l: [-3.4, 9, 14] });
const mafuba = [{ t: 0, ...PARADO }, { t: 5, nome: 'Abre os braços', ...ABERTO, ease: 'inout' }, { t: 7.4, ...ABERTO, hip: [0, 9.4, -1.6], lean: -13, ease: 'linear' }, { t: 9.2, nome: 'Mafuba!', ...VENTO, xr: 1.18, xl: 1.18, ease: 'in' }, ...treme(VENTO, 9.2, 19, { passo: 1.6, forca: 1.2 }),
  { t: 34, nome: 'O vento ergue', ...ERGUE, ease: 'inout' }, roda(38, 0), roda(42, 1.57), roda(46, 3.14), { t: 50, nome: 'Puxa lá de cima', ...ERGUE, hip: [1.2, 10.4, -1.4], cy: 26, lean: -18, hp: -10, ease: 'inout' },
  { t: 60, nome: 'Leva pro pote', ...maos({ ...BASE, hip: [0, 9, .6], fr: [-5.4, 0, 6.6], fl: [4.6, 0, -6], cy: -10, lean: 18, tilt: 3, hp: -8 }, { r: [-8, 18, 13], l: [-1, 19, 13.4] }), ease: 'inout' }, { t: 66.6, nome: 'Tranca', ...POTE, ease: 'in' }, { t: 68, ease: 'linear' }, { t: 76, ease: 'linear' }];
const EXAUSTO = maos({ ...BASE, hip: [0, 6.4, -1], fr: [-3.4, 0, 7.6], fl: [3.4, 0, -9], lean: 30, hp: 12 }, { r: [-4.6, 9, 7.6], l: [3.4, 8.6, 7.4] });
const ajoelha = [{ t: 0, ...POTE }, { t: 8, nome: 'As pernas cedem', ...EXAUSTO, ease: 'inout' }];
for (let i = 1; i <= 6; i++) ajoelha.push({ t: 8 + i * 7.5, ...EXAUSTO, lean: 30 - 6 * (i % 2), hip: [0, 6.4 + .3 * (i % 2), -1], hp: 12 + 4 * (i % 2), ease: 'inout' });
ajoelha.push({ t: 60, nome: 'Levanta', ...BASE, hip: [0, 9.6, 0], fr: [-3, 0, 5], fl: [3, 0, -5], lean: 22, ra: [20, -60], la: [-20, -60], hp: 4, ease: 'inout' }, { t: 69, ...FIM });

const CLIPES = {
  'kame.bebado': { k: bebado, soltar: TONTO, pernas: true }, 'kame.suiken': { k: suiken, livre: 60 }, 'kame.palma': { k: palma, livre: 6 },
  'kame.max': { k: max, livre: 18 }, 'kame.kamehameha': { k: kamehameha, soltar: 72 }, 'kame.choque': { k: choque, livre: 51 },
  'kame.mafuba': { k: mafuba, mira: false, reto: true }, 'kame.ajoelhado': { k: ajoelha, mira: false },
};
const c = n => CLIPES['kame.' + n], T = (...a) => tecnica('kame', ...a);
const SKILLS = [
  T('suiken', 'Suiken', 'Z', [[c('suiken'), 0]], [[19, 'soco torto'], [22, 'o outro'], [38, 'palma'], [41, 'rasteira'], [55, 'duas palmas']]),
  T('bebado', 'Suiken, andando', 'Z sem alvo', [[c('bebado'), 0], [c('palma'), 40]], [[40, 'palma torta']], [[40, 'Z de novo']]),
  T('max', 'Força Máxima', 'X', [[c('max'), 0]], [], [[1, 'primeira bombada'], [8, 'segunda'], [15, 'terceira']]),
  T('kamehameha', 'Kamehameha Máximo', 'X de novo', [[c('kamehameha'), 0, 70]], [[31, 'o feixe chega'], [70, 'explosão']], [[26, 'dispara']]),
  T('choque', 'Bankoku Bikkuri Sho', 'C', [[c('choque'), 0]], [[6, 'o choque pega'], [46, 'estoura']]),
  T('mafuba', 'Mafuba', 'V', [[c('mafuba'), 0], [c('ajoelhado'), 68]], [[68, 'preso']], [[9, 'o vento sai'], [36, 'no alto'], [52, 'pro pote'], [76, 'a tampa fecha']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
