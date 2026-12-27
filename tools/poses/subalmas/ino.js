// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Ino: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Ino.java.
// Referências (anime), CLARAS: Shintenshin = as duas mãos em losango na frente do rosto mirando o alvo, e o corpo que cai mole;
// Shinranshin = uma mão na testa e a outra apontada; Teatro Mental é nosso: de joelhos, os braços de quem mexe marionetes.
// Mind Link e Campo de Flores: gestos nossos (melhorados de leve).
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, tecnica } = K;
// ---- Z: Shintenshin ----
const LOSANGO = maos({ ...BASE, hip: [0, 10.2, .4], fr: [-3.2, 0, -4], fl: [3.2, 0, 4.4], cy: 0, lean: 10, hp: -4 }, { r: [-1.4, 21.4, 12.4], l: [1.4, 21.4, 12.4] });
const losango = [{ t: 0, ...PARADO }, { t: 2, ...maos({ ...LOSANGO, hip: [0, 10.8, 0], lean: 4 }, { r: [-4, 20, 7.6], l: [4, 20, 7.6] }), ease: 'out' }, { t: 4.4, nome: 'Losango: mira', ...LOSANGO, ease: 'in' }, ...treme(LOSANGO, 4.4, 14, { passo: 2.4, forca: .5 }), { t: 22, ...FIM }];
const MOLE = { ...BASE, jo: 1, hip: [0, 4.4, -2], fr: [-2.4, 0, -9], fl: [2.4, 0, -9], cy: 6, lean: 58, tilt: 5, ra: [24, -40], la: [-30, -36], hp: 66 };
const caida = [{ t: 0, ...LOSANGO }, { t: 2, nome: 'O espírito sai', ...BASE, hip: [0, 10.8, -.8], fr: [-3.2, 0, -4], fl: [3.2, 0, 4.4], lean: -10, ra: [30, -30], la: [-30, -30], hp: -24, ease: 'out' }, { t: 5, ...BASE, jo: .85, hip: [0, 5.6, -1.4], fr: [-2.6, 0, -8], fl: [2.6, 0, -8], lean: 4, ra: [20, -76], la: [-20, -76], hp: 30, ease: 'in' }, { t: 9, nome: 'O corpo cai mole', ...MOLE, ease: 'in' }, { t: 11, ...MOLE, lean: 53, ease: 'out' }, { t: 14, ...MOLE, ease: 'inout' }];
const acorda = [{ t: 0, ...MOLE }, { t: 3, nome: 'Volta pro corpo', ...BASE, jo: 1, hip: [0, 4.4, -2], fr: [-2.4, 0, -9], fl: [2.4, 0, -9], lean: 8, ra: [30, -38], la: [-30, -38], hp: -10, ease: 'out' }, { t: 7, nome: 'Tonta', ...maos({ ...BASE, jo: 0, hip: [0, 9, 0], fr: [-3, 0, -5.6], fl: [3, 0, 4.4], lean: 22, re: .7, la: [-20, -60], hp: 14 }, { r: [-3, 24, 7] }), ease: 'inout' }, { t: 11, ease: 'linear' }, { t: 20, ...FIM }];
// ---- X: Shinranshin: a onda sai no 6 ----
const APONTA = maos({ ...BASE, hip: [0, 10, .8], fr: [-3.4, 0, -4.4], fl: [3.2, 0, 4.8], cy: 26, lean: 12, le: .6, ra: [26, 4], xr: 1.14, hp: -6 }, { l: [2, 27.6, 7] });
const shinran = [{ t: 0, ...PARADO }, { t: 3.4, nome: 'Mão na testa', ...APONTA, hip: [0, 10.4, -.8], cy: -10, lean: 2, ra: [70, -10], re: .5, xr: 1, hp: 8, ease: 'out' }, { t: 6, nome: 'Shinranshin!', ...APONTA, ease: 'in' }, { t: 8, ...APONTA, xr: 1.04, ease: 'out' }, ...treme(APONTA, 8, 15, { passo: 1.8, forca: .9 }), { t: 24, ...FIM }];
// ---- C: Mind Link: os fios saem no 0 e se amarram no 8 ----
const fios = [{ t: 0, ...PARADO }, { t: 2.6, nome: 'Puxa os fios da mente', ...maos({ ...BASE, hip: [0, 10.4, -.6], fr: [-3.2, 0, -3.4], fl: [3.2, 0, 3.4], lean: 2, re: .5, le: .5, hp: 4 }, { r: [-2.6, 25, 7.4], l: [2.6, 25, 7.4] }), ease: 'out' }, { t: 6, nome: 'Abre os braços', ...BASE, hip: [0, 10, .6], fr: [-3.4, 0, -4], fl: [3.4, 0, 4.4], lean: 10, ra: [54, 6], la: [-54, 6], xr: 1.1, xl: 1.1, hp: -6, ease: 'inout' },
  { t: 9, nome: 'Amarra', ...maos({ ...BASE, hip: [0, 9.6, .8], fr: [-3.4, 0, -4], fl: [3.4, 0, 4.4], lean: 15, hp: -8 }, { r: [2, 17.6, 11.6], l: [-2, 19.4, 11.6] }), ease: 'in' }, { t: 13, ease: 'linear' }, { t: 22, ...FIM }];
// ---- B: Campo de Flores: as sementes saem no 0 ----
const sementes = [{ t: 0, ...BASE, hip: [0, 9.6, -.4], fr: [-3.4, 0, -3.6], fl: [3.2, 0, 3.8], cy: -36, lean: 14, tilt: 4, ra: [40, -40], la: [-30, -50], hp: -4 }, { t: 2, nome: 'Espalha as sementes', ...BASE, hip: [0, 10.6, 1], fr: [-3.4, 0, -4.4], fl: [3.2, 0, 4.8], cy: 34, lean: 6, tilt: -4, ra: [40, 20], xr: 1.12, la: [-80, -40], hp: -4, ease: 'in' }, { t: 4.6, cy: 48, ra: [-10, 34], xr: 1, ease: 'out' }, { t: 8, ease: 'linear' }, { t: 17, ...FIM }];
// ---- V: Teatro Mental: selo até o 16, os fios crescem do 36 ao 54, as marionetes brigam até o 84, sobem e estouram no 102 ----
const JOELHOS = { ...BASE, jo: 1, hip: [0, 4.4, -2], fr: [-2.4, 0, -9], fl: [2.4, 0, -9] };
const REZA = maos({ ...JOELHOS, lean: 6, hp: 10 }, { r: [-1.2, 14.4, 9], l: [1.2, 14.4, 9] });
const FIOS = maos({ ...JOELHOS, lean: 4, hp: -4 }, { r: [-6.4, 17, 7.6], l: [6.4, 17, 7.6] });
const mexe = d => maos({ ...JOELHOS, cy: 10 * d, lean: 9, tilt: -4 * d, hp: -6 }, { r: [-6 + 3 * d, 16.4 + 3.4 * d, 8.2], l: [6 + 3 * d, 16.4 - 3.4 * d, 8.2] });
const teatro = [{ t: 0, ...PARADO }, { t: 4, ...BASE, jo: .6, hip: [0, 7, -1.4], fr: [-2.6, 0, -7], fl: [2.6, 0, -7], lean: 12, ra: [30, -50], la: [-30, -50], hp: 4, ease: 'inout' }, { t: 9, nome: 'De joelhos, o selo', ...REZA, ease: 'inout' }, ...treme(REZA, 9, 16, { passo: 2.4, forca: .5 }),
  { t: 21, nome: 'A mente se abre', ...JOELHOS, lean: -10, ra: [84, 6], la: [-84, 6], xr: 1.08, xl: 1.08, hp: -20, ease: 'out' }, { t: 34, ...JOELHOS, lean: -7, ra: [80, 0], la: [-80, 0], hp: -16, ease: 'inout' }, { t: 44, nome: 'Pega os fios', ...FIOS, ease: 'inout' }, { t: 54, ...FIOS, hp: -8, ease: 'inout' }];
for (let t = 60, d = 1, n = 0; t <= 84; t += 6, d = -d, n++) teatro.push({ t, nome: n ? undefined : 'Mexe as marionetes', ...mexe(d), ease: 'inout' });
teatro.push({ t: 94, nome: 'Puxa pra cima', ...JOELHOS, lean: -12, ra: [34, 66], la: [-34, 66], xr: 1.1, xl: 1.1, hp: -28, ease: 'inout' }, { t: 100, ...JOELHOS, lean: -15, ra: [34, 72], la: [-34, 72], xr: 1.12, xl: 1.12, hp: -30, ease: 'linear' },
  { t: 102, nome: 'Fim da peça', ...maos({ ...JOELHOS, lean: 22, hp: -10 }, { r: [-1.2, 7.4, 11.4], l: [1.2, 7.4, 11.4] }), ease: 'in' }, { t: 112, ease: 'linear' }, { t: 124, nome: 'Levanta', ...BASE, jo: 0, hip: [0, 9, 0], fr: [-3, 0, -5.6], fl: [3, 0, 4.4], lean: 18, ra: [30, -50], la: [-30, -50], hp: 0, ease: 'inout' }, { t: 134, ...FIM });

const CLIPES = {
  'ino.losango': { k: losango }, 'ino.caida': { k: caida, segura: 240, mira: false, reto: true }, 'ino.acorda': { k: acorda, livre: 10 },
  'ino.shinranshin': { k: shinran, livre: 14 }, 'ino.fios': { k: fios, livre: 11 }, 'ino.sementes': { k: sementes, livre: 8 }, 'ino.teatro': { k: teatro, mira: false },
};
const c = n => CLIPES['ino.' + n], T = (...a) => tecnica('ino', ...a);
const SELO = 9;
const SKILLS = [
  T('shintenshin', 'Shintenshin', 'Z', [[c('losango'), 0], [c('caida'), SELO], [c('acorda'), 70]], [], [[SELO, 'o espírito sai'], [30, 'entra no alvo'], [70, 'volta']]),
  T('shinranshin', 'Shinranshin', 'X', [[c('shinranshin'), 0]], [[6, 'onda']]),
  T('fios', 'Mind Link', 'C', [[c('fios'), 0]], [], [[8, 'amarra']]),
  T('sementes', 'Campo de Flores', 'B', [[c('sementes'), 0]], [], [[17, 'as flores nascem']]),
  T('teatro', 'Teatro Mental', 'V', [[c('teatro'), 0]], [[102, 'as mentes estouram']], [[16, 'abre'], [54, 'brigam'], [84, 'sobem']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
