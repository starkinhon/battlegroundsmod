// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Freeza: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Freeza.java.
// Referências (anime), CLARAS: Death Beam = um braço reto, o dedo esticado, o resto do corpo relaxado; Supernova e Death
// Saucer = o dedo pro céu com o corpo solto; a morte do Kuririn = a mão aberta que sobe com o alvo e o punho que se fecha.
// A ideia do personagem: ele mexe o mínimo. O corpo fica ereto e a mão que não ataca descansa nas costas.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, maos, treme, tecnica } = K;
const COSTAS = { la: [-150, -50], le: .55 };                                   // a mão esquerda descansa nas costas
const ERETO = { ...BASE, hip: [0, 11.8, 0], fr: [-2.4, 0, 1.8], fl: [2.6, 0, -1.8], ...COSTAS };

// ---- Z: um raio a cada 3 ticks, do 2 ao 23 (um toque = só o primeiro) ----
const DEDO = maos({ ...ERETO, cy: 32, lean: 2, tilt: -3, hp: 2 }, { r: [-5.4, 20.6, 12.8] }), ULTIMO = 26;
const beam = [{ t: 0, ...PARADO }, { t: 1.8, nome: 'Aponta o dedo', ...DEDO, xr: 1.12, ease: 'out' }];
for (let t = 2; t <= 23; t += 3) { const f = t === 23 ? 2 : 1; beam.push({ t: t + .8, nome: t === 11 ? 'O dedo pula em cada raio' : undefined, ...DEDO, ra: [DEDO.ra[0], DEDO.ra[1] + 7 * f], lean: 2 - 2 * f, xr: .98, ease: 'out' }, { t: t === 23 ? ULTIMO : t + 2.8, ...DEDO, xr: t === 23 ? DEDO.xr : 1.08, ease: 'inout' }); }
beam.push({ t: ULTIMO + 5, nome: 'Baixa sem pressa', ...ERETO, cy: 10, lean: -2, tilt: 3, ra: [30, -46], hp: 5, ease: 'inout' }, { t: ULTIMO + 13, ...FIM });

// ---- X: o alvo segue a mira por até 60 ticks; soltou, a mão joga ele fora ----
const PALMA = maos({ ...ERETO, cy: 20, lean: -2, tilt: 2, hp: 2 }, { r: [-5.8, 23.6, 11.2] }), PRESO = 60;
const tele = [
  { t: 0, ...PARADO }, { t: 2.4, nome: 'Abre a mão', ...ERETO, cy: 26, lean: 3, ra: [34, -20], ease: 'out' }, { t: 6, nome: 'O alvo sobe com ela', ...PALMA, ease: 'inout' }, ...treme(PALMA, 6, PRESO, { passo: 3, forca: .9 }),
  { t: PRESO + 2.4, nome: 'Joga fora', ...ERETO, hip: [0, 11.5, .8], fr: [-2.6, 0, 3.6], fl: [2.6, 0, -2.6], cy: 44, lean: 10, tilt: -4, ra: [6, -14], xr: 1.12, hp: -4, ease: 'in' }, { t: PRESO + 4, ra: [-4, -24], xr: 1, ease: 'out' }, { t: PRESO + 8, ease: 'linear' }, { t: PRESO + 16, ...FIM }];

// ---- C: o disco se forma no dedo em 24 ticks e sai no 24 ----
const CEU = maos({ ...ERETO, cy: -8, lean: -3, tilt: 4, hp: -10 }, { r: [-6, 32.4, 1] });
const disco = [
  { t: 0, ...PARADO }, { t: 5, nome: 'Dedo pro céu', ...CEU, ease: 'inout' }, ...treme(CEU, 5, 21, { passo: 2.6, forca: .5 }), { t: 23.6, ...CEU, hip: [0, 11.6, -.6], cy: -26, lean: -8, ra: [CEU.ra[0] + 14, 84], hp: -8, ease: 'inout' },
  { t: 26, nome: 'Solta o disco', ...ERETO, hip: [0, 11, 1.4], fr: [-2.6, 0, -3], fl: [2.8, 0, 5], cy: 38, lean: 14, tilt: -3, ra: [34, -6], xr: 1.14, hp: -10, ease: 'in' }, { t: 28, ra: [24, -20], xr: 1, ease: 'out' }, { t: 32, nome: 'O dedo guia', ...ERETO, cy: 20, lean: 2, ra: [22, 4], ease: 'inout' }, { t: 35, ease: 'linear' }, { t: 44, ...FIM }];

// ---- V: flutua 3 blocos, o sol cresce no dedo por 110 ticks e sai no 110 ----
const AR = { fr: [-2.2, 1.4, -1.6], fl: [2.2, 3.8, -3.4] };
const SOL = maos({ ...ERETO, hip: [0, 12, 0], ...AR, cy: -6, lean: -4, tilt: 3, hp: -14 }, { r: [-6, 32.8, .6] });
const respira = (de, ate, n = 4) => Array.from({ length: n }, (_, i) => { const d = (i + 1) % 2; return { t: +(de + (ate - de) * (i + 1) / n).toFixed(1), ...SOL, lean: SOL.lean - 1.6 * d, fr: [-2.2, 1.4 + .6 * d, -1.6], fl: [2.2, 3.8 - .6 * d, -3.4], ease: 'inout' }; });
const nova = [
  { t: 0, ...PARADO }, { t: 9, nome: 'Um dedo só', ...SOL, ease: 'inout' }, ...respira(9, 70), { t: 84, nome: 'Encara o alvo', ...SOL, hp: 6, tilt: 6, ease: 'inout' }, { t: 104, ease: 'linear' }, { t: 109, ...SOL, hip: [0, 12, -.8], cy: -20, lean: -12, hp: 2, ease: 'inout' },
  { t: 113, nome: 'Baixa o dedo', ...ERETO, hip: [0, 11.8, 1], ...AR, cy: 34, lean: 14, tilt: -4, ra: [36, -16], xr: 1.16, hp: -6, ease: 'in' }, { t: 115, ra: [32, -24], xr: 1.04, ease: 'out' }, { t: 123, nome: 'Assiste', ...ERETO, hip: [0, 12, 0], ...AR, cy: 16, lean: -2, tilt: 5, ra: [30, -30], hp: 4, ease: 'inout' }, { t: 126, ease: 'linear' }, { t: 136, ...FIM }];

// ---- B: agarra no 6, sobe do 13 até o 37 (49 na finalização), fecha a mão e estoura 9 ticks depois ----
const FECHA = 37, SOBE = maos({ ...ERETO, cy: 4, lean: -6, tilt: 3, hp: -18 }, { r: [-6, 31, 5] });
const PUNHO = maos({ ...ERETO, hip: [0, 11.4, 0], cy: 12, lean: 4, tilt: -2, hp: -14 }, { r: [-4.4, 25.4, 9] });
const psycho = [
  { t: 0, ...PARADO }, { t: 4.4, nome: 'Aponta', ...DEDO, ease: 'out' }, { t: 6, ...DEDO, xr: 1.14, ease: 'in' }, { t: 7.4, nome: 'Agarrou', ...DEDO, xr: 1, ease: 'out' }, { t: 12.6, ease: 'linear' },
  { t: 24, nome: 'Ergue', ...SOBE, ease: 'inout' }, ...treme(SOBE, 24, FECHA, { passo: 2.4, forca: .8 }),
  { t: FECHA + 3, nome: 'Fecha a mão', ...PUNHO, ease: 'inout' }, ...treme(PUNHO, FECHA + 3, FECHA + 8.4, { passo: 1, forca: 1.8 }),
  { t: FECHA + 9.6, nome: 'Estoura', ...ERETO, hip: [0, 11.2, .6], fr: [-2.8, 0, 3], fl: [2.8, 0, -3], cy: 26, lean: 10, ra: [46, -28], re: .7, hp: -12, ease: 'in' }, { t: FECHA + 12, lean: 8, ease: 'out' }, { t: FECHA + 18, nome: 'Já esqueceu', ...ERETO, cy: 4, lean: -3, tilt: 4, ra: [30, -72], hp: 2, ease: 'inout' }, { t: FECHA + 26, ...FIM }];

const CLIPES = {
  'freeza.beam': { k: beam, soltar: ULTIMO }, 'freeza.telecinese': { k: tele, soltar: PRESO }, 'freeza.disco': { k: disco, livre: 29 },
  'freeza.supernova': { k: nova, livre: 120, mira: false, reto: true }, 'freeza.psycho': { k: psycho, soltar: FECHA },
};
const c = n => CLIPES['freeza.' + n], T = (...a) => tecnica('freeza', ...a);
const SKILLS = [
  T('beam', 'Death Beam', 'Z, segurar', [[c('beam'), 0]], [[2, 'primeiro raio'], [23, 'último raio']], [[5, 'um raio a cada 0,15 s']]),
  T('telecinese', 'Telecinese', 'X, segurar', [[c('telecinese'), 0, 44]], [], [[1, 'pega o alvo'], [44, 'solta a tecla']]),
  T('disco', 'Death Saucer', 'C', [[c('disco'), 0]], [[40, 'o disco corta']], [[24, 'o disco sai']]),
  T('supernova', 'Supernova', 'V', [[c('supernova'), 0]], [[132, 'explosão']], [[110, 'joga']]),
  T('psycho', 'Death Psycho Bomb', 'B', [[c('psycho'), 0]], [[46, 'estoura']], [[6, 'agarra'], [13, 'sobe'], [37, 'fecha a mão']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
