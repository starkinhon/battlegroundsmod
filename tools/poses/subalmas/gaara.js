// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Gaara: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Gaara.java.
// Referências (anime), CLARAS: braços cruzados parado em cima da areia; Sabaku Kyu = o braço esticado, a palma aberta, e o punho
// que se fecha devagar e esmaga (Sabaku Soso); Sabaku Taiso = os braços erguem a onda e as mãos descem no chão. Ele quase não
// mexe o corpo: quem se mexe é a areia. Mão de Areia e Areia Movediça: gestos nossos, na mesma ideia.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, tecnica } = K;
const RETO = { ...BASE, hip: [0, 11.2, 0], fr: [-3, 0, -2], fl: [3, 0, 2], hp: 2, la: [-22, -80] };
const PALMA = { ...RETO, cy: 24, lean: 3, ra: [26, 2], xr: 1.1, hp: 0 };
const PUNHO = { ...RETO, hip: [0, 10.4, .6], fr: [-3.4, 0, -3.4], fl: [3.2, 0, 4], cy: 34, lean: 12, ra: [34, 0], xr: .96, hp: -8 };
// ---- Z: a mão nasce no 4, fica pronta no 14, corre até o 25 e dá o tapa no 27 ----
const mao = [{ t: 0, ...PARADO }, { t: 4, nome: 'Chama a areia', ...RETO, hip: [0, 10.4, 0], cy: 10, lean: 14, ra: [24, -46], hp: -4, ease: 'out' }, { t: 13, nome: 'A mão se ergue', ...RETO, cy: 6, lean: -5, ra: [22, 40], hp: -8, ease: 'inout' }, { t: 15, ease: 'linear' },
  { t: 22, nome: 'Manda pra frente', ...PALMA, ease: 'inout' }, { t: 25, ...PALMA, cy: -20, ra: [76, 14], xr: 1, lean: 0, ease: 'inout' }, { t: 27, nome: 'Tapa', ...PALMA, hip: [0, 10.4, .8], fl: [3, 0, 3], cy: 44, lean: 12, ra: [-6, -14], xr: 1.14, hp: -8, ease: 'in' }, { t: 30, cy: 52, ra: [-24, -20], xr: 1, ease: 'out' }, { t: 35, ease: 'linear' }, { t: 45, ...FIM }];
const agarra = [{ t: 0, ...PALMA }, { t: 3, ...PALMA, xr: 1.18, lean: 6, ease: 'out' }, { t: 6, nome: 'A mão fecha', ...PUNHO, ease: 'in' }, { t: 14, ease: 'linear' }, { t: 24, ...FIM }];
// ---- X: a areia corre até o 10 e cobre até o 24; o punho esmaga no 3 ----
const caixao = [{ t: 0, ...PARADO }, { t: 4, nome: 'Estica o braço', ...PALMA, lean: 6, ra: [26, -24], ease: 'out' }, { t: 9, ease: 'linear' }, { t: 22, nome: 'Sabaku Kyu', ...PALMA, ra: [26, 12], lean: 0, ease: 'inout' }, ...treme({ ...PALMA, ra: [26, 12], lean: 0 }, 22, 46, { passo: 3, forca: .6 }), { t: 56, ...FIM }];
const esmaga = [{ t: 0, ...PALMA, ra: [26, 12], lean: 0 }, { t: 1.2, ...PALMA, ra: [26, 14], xr: 1.16, lean: -2, ease: 'out' }, { t: 3, nome: 'Sabaku Soso', ...PUNHO, ease: 'in' }, { t: 5, ...PUNHO, xr: .92, ease: 'out' }, { t: 13, ease: 'linear' }, { t: 24, ...FIM }];
// ---- C: braços cruzados em cima da areia, até descer ----
const CRUZA = maos({ ...BASE, hip: [0, 11.6, 0], fr: [-2.8, 0, -.8], fl: [2.8, 0, .8], lean: -3, re: .9, le: .9, hp: 4 }, { r: [2.2, 17.4, 6.6], l: [-2.2, 15.8, 7.2] });
const plataforma = [{ t: 0, ...PARADO }, { t: 4, nome: 'A areia sobe', ...RETO, hip: [0, 10.6, 0], lean: 8, ra: [50, -50], la: [-50, -50], hp: 4, ease: 'out' }, { t: 10, nome: 'Cruza os braços', ...CRUZA, ease: 'inout' }];
// ---- B: a palma toca o chão no 5 ----
const TOCA = maos({ ...BASE, hip: [0, 6.8, -.8], fr: [-3.4, .5, -10], fl: [3.4, 0, 5], cy: 24, lean: 44, la: [-50, -60], hp: -30 }, { r: [-1.8, 1.6, 12.4] });
const toca = [{ t: 0, ...PARADO }, { t: 2.4, ...BASE, hip: [0, 9.4, -.4], fr: [-3.2, 1.4, -6], fl: [3.4, 0, 5], cy: 4, lean: 20, ra: [36, 10], la: [-30, -50], hp: -14, ease: 'out' }, { t: 5, nome: 'Palma no chão', ...TOCA, ease: 'in' }, { t: 7, ...TOCA, hip: [0, 6.5, -.8], ease: 'out' }, { t: 14, nome: 'A areia corre por baixo', ...TOCA, ease: 'inout' }, { t: 25, ...FIM }];
// ---- V: Sabaku Taiso: ergue até o 43, fecha a cúpula até o 73, e a areia cai no 77 ----
const SOBE = { ...BASE, hip: [0, 11, -.4], fr: [-4.2, 0, -2.4], fl: [4.2, 0, 2.4], lean: -12, ra: [48, 58], la: [-48, 58], xr: 1.12, xl: 1.12, hp: -20 };
const CUPULA = maos({ ...BASE, hip: [0, 10.4, 0], fr: [-4.2, 0, -2.4], fl: [4.2, 0, 2.4], lean: -4, hp: -14 }, { r: [-2.4, 32, 6.6], l: [2.4, 32, 6.6] });
const ENTERRA = maos({ ...BASE, hip: [0, 6.4, -1], fr: [-4.4, 0, -5], fl: [4.4, 0, 5], lean: 56, hp: -44 }, { r: [-2.6, 1.8, 12.6], l: [2.6, 1.8, 12.6] });
const taiso = [{ t: 0, ...PARADO }, { t: 6, nome: 'Acorda o deserto', ...BASE, hip: [0, 9, 0], fr: [-4.2, 0, -2.4], fl: [4.2, 0, 2.4], lean: 24, ra: [40, -56], la: [-40, -56], hp: -14, ease: 'out' }, ...treme({ ...BASE, hip: [0, 8.8, 0], fr: [-4.2, 0, -2.4], fl: [4.2, 0, 2.4], lean: 26, ra: [40, -50], la: [-40, -50], hp: -16 }, 6, 20, { passo: 2.4, forca: .8 }),
  { t: 41, nome: 'Ergue a onda', ...SOBE, ease: 'inout' }, { t: 45, ease: 'linear' }, { t: 66, nome: 'Fecha a cúpula', ...CUPULA, ease: 'inout' }, { t: 71, ...CUPULA, hip: [0, 10.8, -.4], lean: -8, ease: 'inout' }, { t: 73, ease: 'linear' },
  { t: 77, nome: 'Sabaku Taiso', ...ENTERRA, ease: 'in' }, { t: 79, ...ENTERRA, hip: [0, 6, -1], ease: 'out' }, { t: 87, ...ENTERRA, ease: 'inout' }, { t: 99, ...FIM }];

const CLIPES = {
  'gaara.mao': { k: mao, livre: 33 }, 'gaara.agarra': { k: agarra, livre: 10 }, 'gaara.caixao': { k: caixao, livre: 12, pernas: true }, 'gaara.esmaga': { k: esmaga, livre: 9, pernas: true },
  'gaara.plataforma': { k: plataforma, segura: 12000 }, 'gaara.toca': { k: toca, livre: 11 }, 'gaara.taiso': { k: taiso, livre: 84 },
};
const c = n => CLIPES['gaara.' + n], T = (...a) => tecnica('gaara', ...a);
const SKILLS = [
  T('mao', 'Mão de Areia', 'Z', [[c('mao'), 0]], [[27, 'tapa']], [[4, 'nasce'], [14, 'corre']]),
  T('agarra', 'A mão vira caixão', 'Z, segurar', [[c('mao'), 0], [c('agarra'), 25], [c('esmaga'), 60]], [[63, 'esmaga']], [[31, 'agarra'], [60, 'X']]),
  T('caixao', 'Sabaku Kyu e Soso', 'X, X de novo', [[c('caixao'), 0], [c('esmaga'), 38]], [[41, 'esmaga']], [[10, 'a areia chega'], [24, 'coberto'], [38, 'X de novo']]),
  T('plataforma', 'Plataforma de Areia', 'C', [[c('plataforma'), 0], [{ k: [{ t: 0, ...CRUZA }, { t: 8, ...FIM }] }, 70]], [], [[9, 'voa'], [70, 'C de novo: desce']]),
  T('movedica', 'Areia Movediça', 'B', [[c('toca'), 0]], [], [[5, 'toca o chão'], [15, 'armada']]),
  T('taiso', 'Sabaku Taiso', 'V', [[c('taiso'), 0]], [[77, 'a areia cai']], [[22, 'a onda sobe'], [43, 'fecha']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
