// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Kakashi: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Kakashi.java.
// Referências (anime), CLARAS: Raikiri = agachado, a esquerda segura o pulso direito, corrida baixa e a mão atravessa; Raiju
// Tsuiga = a mão do raio batida no chão; Kamui e Cópia = a mão esquerda ergue a bandana do olho esquerdo; Ninken = morde o
// dedão, os selos, a palma no chão; Susanoo = parado na cabeça dele, os dois braços jogando as shurikens; Sennen Goroshi =
// agachado atrás, as mãos no selo do tigre, e a estocada pra cima.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, corrida, tecnica } = K;

// ---- Z: Raikiri: cresce até o 15; a corrida dura de 5 a 13; a mão enfia ao passar ----
const PULSO = maos({ ...BASE, hip: [0, 8.2, -1], fr: [-4.6, 0, -5.6], fl: [3.8, 0, 5], cy: -12, lean: 30, tilt: -3, hp: -22 }, { r: [-6.8, 14.6, 8.6], l: [-4.6, 17, 7] });
const carga = [{ t: 0, ...PARADO }, { t: 3, ...BASE, hip: [0, 9.6, 0], fr: [-4, 0, -4], fl: [3.4, 0, 3.6], lean: 16, ra: [30, -20], la: [4, -30], hp: -10, ease: 'out' }, { t: 6, nome: 'Segura o pulso', ...PULSO, ease: 'inout' }, ...treme(PULSO, 6, 15, { passo: 1.5, forca: 1 }), ...treme(PULSO, 15, 36, { passo: 1.5, forca: 1.2 }), { t: 44, ...FIM }];
const BAIXO = { ...BASE, hip: [0, 9, 0], fr: [-2.6, 0, -6], fl: [2.6, 0, 5], cy: -26, lean: 42, hp: -36, ra: [50, -50], xr: 1.12, la: [-40, -40], le: .3 };
const corre = [{ t: 0, ...PULSO }, ...corrida((q, l) => ({ ...BAIXO, cy: BAIXO.cy + 5 * l, lean: BAIXO.lean + 2 * q, tilt: 2 * l, ra: [BAIXO.ra[0], BAIXO.ra[1] + 2 * q], la: [BAIXO.la[0] - 6 * l, BAIXO.la[1] + 4 * q] }), { de: 1.6, h: 9.8, nomes: { 0: 'Corre abrindo o chão', 5: 'A passada baixa' } }), { t: 23, ...FIM }];
const FURA = { ...BASE, hip: [0, 9, 2.4], fr: [-3, 0, -6.4], fl: [3, 0, PASSO(9, 2.4)], cy: 54, lean: 22, tilt: -4, ra: [56, 4], xr: 1.22, ...CINTURA, hp: -14 };
const fura = [{ t: 0, ...BAIXO }, { t: 1.4, nome: 'Raikiri!', ...FURA, ease: 'in' }, { t: 7, ...FURA, xr: 1.1, ease: 'out' }, { t: 12, ...BASE, hip: [0, 9.4, .6], fr: [-3.6, 0, -5], fl: [3.4, 0, 5], cy: 30, lean: 20, ra: [60, -40], la: [-90, -50], hp: -2, ease: 'inout' }, { t: 22, ...FIM }];
// ---- segurar Z: a mão bate no chão no 6 e o cão sai ----
const CHAO = maos({ ...BASE, hip: [0, 6.6, -1], fr: [-4.4, 0, -5], fl: [3.8, 0, 5.4], cy: 18, lean: 58, hp: -48 }, { r: [-1.6, 2.4, 13.4] });
const raiju = [{ t: 0, ...PULSO }, { t: 3.2, ...BASE, hip: [0, 9.8, -.8], fr: [-4.4, 0, -5], fl: [3.8, 0, 5.4], cy: -26, lean: 8, ra: [50, 56], la: [-20, -20], hp: -20, ease: 'out' }, { t: 6, nome: 'Bate no chão', ...CHAO, la: [-90, -30], ease: 'in' }, { t: 8, ...CHAO, hip: [0, 6.2, -1], la: [-90, -34], ease: 'out' }, { t: 12, ...CHAO, la: [-90, -30], nome: 'Solta o cão', ease: 'inout' }, { t: 17, ease: 'linear' }, { t: 28, ...FIM }];

// ---- X: Kamui: abre no 8 ----
const BANDANA = maos({ ...BASE, hip: [0, 10.8, 0], fr: [-3.2, 0, -2.6], fl: [3.2, 0, 2.6], cy: -10, lean: 4, le: .7, ra: [20, -72], hp: 2 }, { l: [2.4, 28.4, 6.4] });
const ENCARA = { ...BASE, hip: [0, 10, .6], fr: [-3.8, 0, -4.4], fl: [3.4, 0, 4.4], cy: -22, lean: 14, la: BANDANA.la, xl: BANDANA.xl, le: .7, ra: [80, -56], hp: -10 };
const kamui = [{ t: 0, ...PARADO }, { t: 3.6, nome: 'Ergue a bandana', ...BANDANA, hp: 12, ease: 'out' }, { t: 5.4, ease: 'linear' }, { t: 8, nome: 'Kamui', ...ENCARA, ease: 'in' }, ...treme(ENCARA, 8, 24, { passo: 2, forca: .9 }), { t: 34, ...FIM }];
// ---- C: a cópia: no 6 a técnica copiada entra por cima ----
const TIGRE = maos({ ...BASE, hip: [0, 10.4, 0], fr: [-3.4, 0, -3], fl: [3.4, 0, 3], lean: 8, re: .3, le: .3, hp: -4 }, { r: [-.9, 19.6, 8.6], l: [.9, 19.6, 8.6] });
const copia = [{ t: 0, ...PARADO }, { t: 2.6, nome: 'Sharingan', ...BANDANA, hp: -4, ease: 'out' }, { t: 5.6, nome: 'Copia o selo', ...TIGRE, ease: 'inout' }, { t: 12, ease: 'linear' }, { t: 20, ...FIM }];

// ---- B: Ninken: morde o dedão até o 7, bate a palma no 17 ----
const MORDE = maos({ ...BASE, hip: [0, 10.6, 0], fr: [-3.2, 0, -2.6], fl: [3.2, 0, 2.6], cy: 12, lean: 6, re: .7, la: [-30, -50], hp: 4 }, { r: [-1, 23.6, 6.6] });
const PALMA = maos({ ...BASE, hip: [0, 6, -1], fr: [-4.6, 0, -4.6], fl: [4, 0, 5], cy: 10, lean: 60, hp: -46 }, { r: [-1.8, 1.4, 12.6], l: [2.4, 1.6, 11.8] });
const ninken = [{ t: 0, ...PARADO }, { t: 4, nome: 'Morde o dedão', ...MORDE, ease: 'out' }, { t: 6.4, ...MORDE, hp: 8, ease: 'linear' }, { t: 9, nome: 'Os selos', ...TIGRE, ease: 'inout' }, { t: 11, ...TIGRE, ra: [TIGRE.ra[0], TIGRE.ra[1] - 9], la: [TIGRE.la[0], TIGRE.la[1] + 9], ease: 'inout' }, { t: 13, ...TIGRE, hip: [0, 11, 0], lean: -4, ra: [30, 50], la: [-30, 50], ease: 'inout' }, { t: 14.4, ease: 'linear' },
  { t: 17, nome: 'Kuchiyose!', ...PALMA, ease: 'in' }, { t: 19, ...PALMA, hip: [0, 5.6, -1], ease: 'out' }, { t: 26, ...PALMA, ease: 'inout' }, { t: 37, ...FIM }];

// ---- V: Susanoo Perfeito: abre o olho no 11, ele nasce até o 47, joga as shurikens no 57 ----
const CALMO = { ...BASE, hip: [0, 11.4, 0], fr: [-3.4, 0, -1.6], fl: [3.4, 0, 1.6], cy: 0, lean: -2, ra: [40, -64], la: [-40, -64], hp: 2 };
const ERGUE = { ...BASE, hip: [0, 10.8, 0], fr: [-4.2, 0, -2], fl: [4.2, 0, 2], lean: -8, ra: [70, 30], la: [-70, 30], hp: -6 };
const ARMA = { ...BASE, hip: [0, 10, -1.6], fr: [-4.4, 0, -3], fl: [4.4, 0, 3], lean: -18, ra: [96, 44], la: [-96, 44], xr: 1.08, xl: 1.08, hp: -12 };
const JOGA = { ...BASE, hip: [0, 9.4, 1.6], fr: [-4.4, 0, -4.4], fl: [4.4, 0, 4.6], lean: 30, ra: [-24, -8], la: [24, -14], xr: 1.16, xl: 1.16, hp: -22 };
const susanoo = [{ t: 0, ...PARADO }, { t: 4, nome: 'Ergue a bandana', ...BANDANA, hp: 14, ease: 'out' }, { t: 8, ease: 'linear' }, { t: 11, nome: 'Os olhos', ...BANDANA, hp: -6, ease: 'in' }, { t: 14, ease: 'linear' }, { t: 22, nome: 'Sobe com o Susanoo', ...CALMO, ease: 'inout' }, { t: 30, ...CALMO, lean: 0, ease: 'inout' },
  { t: 42, nome: 'Ergue os braços dele', ...ERGUE, ease: 'inout' }, { t: 47, ease: 'linear' }, { t: 54, nome: 'Arma as shurikens', ...ARMA, ease: 'inout' }, { t: 55.6, ...ARMA, lean: -20, ease: 'linear' }, { t: 58, nome: 'Joga as duas', ...JOGA, ease: 'in' }, { t: 60, ...JOGA, lean: 33, ease: 'out' }, { t: 68, ease: 'linear' }, { t: 80, nome: 'Assiste', ...CALMO, ease: 'inout' }, { t: 170, ...CALMO, lean: 0, ease: 'linear' }];
// o fim: carrega lá em cima (carga), some, e sai atrás do alvo: a mão atravessa no 6
const saida = [{ t: 0, nome: 'Sai do Kamui', ...BASE, hip: [0, 8.8, -2.4], fr: [-3.6, 0, -7], fl: [3.2, 0, 3.4], cy: -44, lean: 20, tilt: 4, ra: [96, -20], re: .2, la: [-20, -6], hp: -12 }, { t: 3.6, cy: -52, hip: [0, 8.4, -2.8], ease: 'out' }, { t: 6, nome: 'Atravessa pelas costas', ...FURA, ease: 'in' }, { t: 11, ...FURA, xr: 1.12, ease: 'out' }, { t: 17, ease: 'linear' }, { t: 27, ...FIM }];

// ---- Shift+V: Sennen Goroshi: some no 5, aparece no 12 e espera 34 ticks agachado ----
const some = [{ t: 0, ...PARADO }, { t: 2.6, nome: 'Selo', ...TIGRE, ease: 'out' }, { t: 4.6, ...TIGRE, hip: [0, 9.4, 0], lean: 14, ease: 'inout' }, { t: 12, ease: 'linear' }, { t: 18, ...FIM }];
const TOCAIA = maos({ ...BASE, hip: [0, 6.8, -2.6], fr: [-4.4, 0, -4.6], fl: [4.2, 0, 3.4], lean: 34, re: .4, le: .4, hp: -28 }, { r: [-.9, 12.4, 8.4], l: [.9, 12.4, 8.4] });
const ESTOCA = maos({ ...BASE, hip: [0, 7.6, 2.4], fr: [-4.2, 0, -7.4], fl: [4, 0, 8], lean: 32, hp: -34 }, { r: [-.8, 15.6, 17], l: [.8, 15.6, 17] });
const sennen = [{ t: 0, nome: 'Aparece agachado', ...TOCAIA, hip: [0, 7.4, -2.4], lean: 28 }, { t: 3, ...TOCAIA, ease: 'out' }, { t: 16, nome: 'Silêncio...', ...TOCAIA, hip: [0, 6.6, -2.8], ease: 'inout' }, { t: 26, ...TOCAIA, ease: 'inout' }, { t: 31.4, ...TOCAIA, hip: [0, 6.4, -4], lean: 38, ease: 'inout' }, { t: 34, nome: 'Mil Anos de Dor!', ...ESTOCA, ease: 'in' }, { t: 36, ...ESTOCA, hip: [0, 7.6, 2], ease: 'out' }, { t: 43, ease: 'linear' }, { t: 54, ...FIM }];

const CLIPES = {
  'kakashi.raikiri_carga': { k: carga, pernas: true }, 'kakashi.raikiri_corre': { k: corre }, 'kakashi.raikiri_fura': { k: fura, livre: 11 }, 'kakashi.raiju': { k: raiju, livre: 14 },
  'kakashi.kamui': { k: kamui, livre: 13, pernas: true }, 'kakashi.copia': { k: copia, pernas: true }, 'kakashi.ninken': { k: ninken, livre: 24 },
  'kakashi.susanoo': { k: susanoo, segura: 220, mira: false }, 'kakashi.raikiri_kamui': { k: saida, livre: 18 }, 'kakashi.some': { k: some }, 'kakashi.sennen': { k: sennen, livre: 40 },
};
const c = n => CLIPES['kakashi.' + n], T = (...a) => tecnica('kakashi', ...a);
const SKILLS = [
  T('raikiri', 'Raikiri', 'Z', [[c('raikiri_carga'), 0], [c('raikiri_corre'), 15], [c('raikiri_fura'), 22]], [[22, 'atravessa']], [[15, 'corre']]),
  T('raiju', 'Raiju Tsuiga', 'Z, segurar', [[c('raikiri_carga'), 0], [c('raiju'), 15]], [[34, 'o cão morde']], [[21, 'mão no chão']]),
  T('kamui', 'Kamui', 'X', [[c('kamui'), 0]], [[62, 'volta']], [[8, 'abre'], [38, 'some']]),
  T('copia', 'Cópia do Sharingan', 'C', [[c('copia'), 0]], [], [[6, 'usa a técnica copiada']]),
  T('ninken', 'Ninken', 'B', [[c('ninken'), 0]], [], [[17, 'palma no chão']]),
  T('susanoo', 'Susanoo Perfeito', 'V', [[c('susanoo'), 0], [c('raikiri_carga'), 118], [c('raikiri_kamui'), 152]], [[68, 'shurikens'], [158, 'Raikiri']], [[11, 'nasce'], [57, 'joga'], [118, 'carrega o Raikiri'], [151, 'some']]),
  T('sennen', 'Sennen Goroshi', 'Shift+V', [[c('some'), 0], [c('sennen'), 12]], [[46, 'estocada']], [[5, 'some'], [12, 'aparece atrás']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
