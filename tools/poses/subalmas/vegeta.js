// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Vegeta: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Vegeta.java.
// Referências (anime), CLARAS: Galick Gun = de lado, as mãos juntas na altura do peito com as palmas pra fora, e o empurrão;
// Big Bang = de lado, um braço só, reto, a palma aberta e o outro largado; Final Flash = braços abertos na altura do ombro,
// peito aberto, e as mãos que se fecham na frente; Explosão Final = punhos fechados, o corpo se encolhe e abre gritando, e
// vira uma estátua em pé. Lucora Gun = uma mão empurrando de cada vez.
// Fora: o B (Galick Impact) já foi refeito em tools/poses/rush.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, maos, treme, dispara, tecnica } = K;

// ---- Z: um tiro a cada 2 ticks, a direita nos pares de 4 e a esquerda entre eles; dura de 20 a 82 ----
const FIRME = { ...BASE, hip: [0, 9.6, .4], fr: [-3.8, 0, -5.6], fl: [3.6, 0, 6], hp: -10 }, LONGO = 84;
const tiro = (d, u = 0) => ({ ...FIRME, hip: [.3 * d, 9.6 - .5 * u, .4 + .4 * u], cy: 24 * d, lean: 12 + 3 * u, tilt: -3 * d, ra: d > 0 ? [26, 2] : [104, -24], re: d > 0 ? 0 : .7, la: d > 0 ? [-104, -24] : [-26, 2], le: d > 0 ? .7 : 0, xr: d > 0 ? 1.12 : 1, xl: d > 0 ? 1 : 1.12, hp: -10 - 3 * u });
const lucora = [{ t: 0, ...PARADO }, { t: 1, nome: 'Uma mão', ...tiro(1), ease: 'out' }];
for (let t = 2, d = -1; t <= LONGO; t += 2, d = -d) lucora.push({ t: t + (t === 2 ? .4 : 0), nome: t === 2 ? 'E a outra' : t === 60 ? 'Cada vez mais fundo' : undefined, ...tiro(d, t / LONGO), ease: 'inout' });
lucora.push({ t: LONGO + 5, nome: 'Olha a fumaça', ...BASE, hip: [0, 10.8, 0], fr: [-3, 0, -3.6], fl: [3, 0, 3.6], cy: -8, lean: 4, ra: [20, -56], la: [-26, -60], hp: 0, ease: 'inout' }, { t: LONGO + 13, ...FIM });

// ---- X: a bola se forma na palma em 16 ticks e sai no 16 ----
const MIRA = maos({ ...BASE, hip: [0, 11.2, 0], fr: [-3, 0, 3.2], fl: [3, 0, -4], cy: 52, lean: 2, tilt: -2, la: [-60, -70], hp: 0 }, { r: [-4.6, 20.4, 13.6] });
const bigbang = [
  { t: 0, ...PARADO }, { t: 3, ...BASE, hip: [0, 11.4, 0], fr: [-2.8, 0, 2.6], fl: [2.8, 0, -3.4], cy: 26, lean: 0, ra: [40, -40], la: [-46, -76], ease: 'out' }, { t: 6.4, nome: 'Aponta a palma', ...MIRA, ease: 'inout' }, ...treme(MIRA, 6.4, 13.6, { passo: 1.8, forca: .6 }),
  { t: 15, ...MIRA, hip: [0, 11, -1.4], lean: -2, xr: .9, ease: 'inout' }, { t: 16, nome: 'Big Bang Attack', ...MIRA, hip: [0, 10.6, 1.8], fl: [3, 0, -4], lean: 13, xr: 1.22, hp: -8, ease: 'in' },
  { t: 18, ...MIRA, hip: [0, 10.8, -1.2], lean: -5, ra: [MIRA.ra[0], 12], xr: 1, hp: 2, ease: 'out' }, { t: 23, ...MIRA, ease: 'inout' }, { t: 26, nome: 'Fica com o braço', ease: 'linear' }, { t: 35, ...FIM }];

// ---- C: Galick Gun ----
const LADO = maos({ ...BASE, hip: [.6, 8.8, -1.4], fr: [-3.8, 0, 6.6], fl: [4.4, 0, -9], cy: 60, lean: 10, tilt: -4, hp: -4 }, { r: [7, 17.2, 2.2], l: [8.8, 18.6, -1.2] });
const GUN = maos({ ...BASE, hip: [0, 8.4, -.2], fr: [-3.8, 0, 7.8], fl: [4.4, 0, -9], lean: 20, hp: -16 }, { r: [-1.3, 19, 12.6], l: [1.3, 17, 12.6] });
const galick = [
  { t: 0, ...PARADO }, { t: 3, nome: 'Cruza as mãos', ...maos({ ...BASE, hip: [0, 10.8, 0], fr: [-3.2, 0, 3.4], fl: [3.6, 0, -4], cy: 18, lean: 6, hp: -2 }, { r: [0, 18.6, 9.8], l: [2, 19.6, 9.4] }), ease: 'out' },
  { t: 8, nome: 'Galick...', ...LADO, ease: 'inout' }, ...treme(LADO, 8, 26, { forca: .5 }), ...treme(LADO, 26, 66, { forca: 1.1, nome: 'O poder sobe' })];

// ---- V: Final Flash: braços abertos até o 80, as mãos se juntam no 84, sai no 90 e acaba no 150 ----
const ABRE = { ...BASE, hip: [0, 9.8, -.4], fr: [-6, 0, -1.4], fl: [6, 0, 1.4], lean: -7, ra: [92, -2], la: [-92, -2], xr: 1.06, xl: 1.06, hp: 2 };
const FECHA = maos({ ...BASE, hip: [0, 8.4, -1], fr: [-5, 0, -7], fl: [5, 0, 6.6], lean: 20, hp: -18 }, { r: [-1.8, 18, 12.4], l: [1.8, 18, 12.4] });
const FLASH = maos({ ...FECHA, hip: [0, 7.8, .4], lean: 26, hp: -24 }, { r: [-1.8, 17.6, 15], l: [1.8, 17.6, 15] });
const flash = [
  { t: 0, ...PARADO }, { t: 4, ...BASE, hip: [0, 10.6, 0], fr: [-4, 0, -1], fl: [4, 0, 1], lean: 10, ra: [20, -50], la: [-20, -50], hp: -4, ease: 'out' }, { t: 10, nome: 'Abre os braços', ...ABRE, ease: 'inout' },
  ...treme(ABRE, 10, 44, { forca: .6 }), ...treme({ ...ABRE, hip: [0, 9.3, -.6], lean: -10 }, 44, 77, { forca: 1.3, passo: 1.6, nome: 'Final...' }),
  { t: 80, ...ABRE, hip: [0, 9.2, -1], lean: -14, ra: [102, 2], la: [-102, 2], xr: 1.1, xl: 1.1, ease: 'inout' }, { t: 84, nome: 'Fecha as mãos', ...FECHA, ease: 'in' }, ...treme(FECHA, 84, 89, { passo: 1.2, forca: 1 }),
  { t: 90.4, nome: 'FLASH!', ...FLASH, xr: 1.22, xl: 1.22, ease: 'in' }, { t: 94, ...FLASH, hip: [0, 7.8, -.8], lean: 21, ease: 'out' }, { t: 98, ...FLASH, ease: 'inout' }, ...treme(FLASH, 98, 150, { passo: 2, forca: 1.2 }),
  { t: 157, nome: 'Sem fôlego', ...BASE, hip: [0, 10, 0], fr: [-4, 0, -4], fl: [4, 0, 3.6], lean: 24, ra: [10, -62], la: [-10, -62], hp: -4, ease: 'inout' }, { t: 162, lean: 20, ease: 'inout' }, { t: 172, ...FIM }];

// ---- Shift+V: Explosão Final: explode no 52 e vira pedra ----
const PUNHOS = { ...BASE, hip: [0, 10, -.6], fr: [-4.6, 0, -2], fl: [4.6, 0, 2], lean: 6, ra: [58, -52], la: [-58, -52], re: .5, le: .5, hp: 8 };
const ENCOLHE = maos({ ...BASE, hip: [0, 8.8, -1], fr: [-4.6, 0, -2], fl: [4.6, 0, 2], lean: 38, hp: 8 }, { r: [2.2, 15.6, 10.4], l: [-2.2, 14, 10.8] });
const GRITO = { ...BASE, hip: [0, 10.4, 1], fr: [-5, 0, -2.4], fl: [5, 0, 2.4], lean: -22, ra: [96, -26], la: [-96, -26], xr: 1.12, xl: 1.12, hp: -34 };
const ESTATUA = { ...BASE, hip: [0, 11.8, 0], fr: [-3, 0, 0], fl: [3, 0, 0], lean: -4, ra: [70, -72], la: [-70, -72], hp: -6 };
const explosao = [
  { t: 0, ...PARADO }, { t: 7, nome: 'Fecha os punhos', ...PUNHOS, ease: 'out' }, ...treme(PUNHOS, 7, 24, { forca: .6 }), ...treme({ ...PUNHOS, hip: [0, 9.6, -.6], lean: 10, hp: 4 }, 24, 42, { forca: 1.4, passo: 1.5, nome: 'Bulma... Trunks...' }),
  { t: 48, nome: 'Se encolhe', ...ENCOLHE, ease: 'inout' }, { t: 51, hip: [0, 8.4, -1], lean: 42, ease: 'linear' }, { t: 52.4, nome: 'Explode', ...GRITO, ease: 'in' }, { t: 55, lean: -26, ease: 'out' }, { t: 58, ease: 'linear' }, { t: 66, nome: 'Vira pedra em pé', ...ESTATUA, ease: 'inout' }];

const CLIPES = {
  'vegeta.lucora': { k: lucora, soltar: LONGO }, 'vegeta.bigbang': { k: bigbang, livre: 22 },
  'vegeta.galick_carga': { k: galick }, 'vegeta.galick': { soltar: 30, k: dispara(LADO, GUN, 30, { nome: 'GUN!', meio: { ...LADO, ...maos({ ...GUN, cy: 26 }, { r: [3.4, 18.4, 8.6], l: [5.4, 17.6, 7.4] }) } }) },
  'vegeta.flash': { k: flash, livre: 152 }, 'vegeta.explosao': { k: explosao, segura: 460, mira: false, reto: true },
};
const c = n => CLIPES['vegeta.' + n], T = (...a) => tecnica('vegeta', ...a);
const SKILLS = [
  T('lucora', 'Lucora Gun', 'Z, segurar', [[c('lucora'), 0, 60]], [[60, 'último tiro']], [[1, 'um tiro a cada 0,1 s']]),
  T('bigbang', 'Big Bang Attack', 'X', [[c('bigbang'), 0]], [[19, 'explosão']], [[16, 'a bola sai']]),
  T('galick', 'Galick Gun', 'C, segurar', [[c('galick_carga'), 0], [c('galick'), 40, 70]], [[43, 'o feixe chega'], [70, 'explosão']], [[40, 'solta a tecla']]),
  T('flash', 'Final Flash', 'V', [[c('flash'), 0]], [[93, 'o feixe chega'], [150, 'explosão']], [[84, 'junta as mãos'], [90, 'dispara']]),
  T('explosao', 'Explosão Final', 'Shift+V', [[c('explosao'), 0]], [[52, 'explosão']], [[66, 'pedra']]),
];
SKILLS[4].chaves.push({ t: 90, ease: 'linear' }); SKILLS[4].fim = 90;
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
