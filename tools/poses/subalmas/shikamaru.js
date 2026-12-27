// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Shikamaru: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Shikamaru.java.
// Referências (anime), CLARAS: Kagemane e Kage Nui = o selo do rato, parado, os ombros baixos e o olhar no alvo; Kubishibari = o
// mesmo selo, com força; papel-bomba = kunai de lado, uma mão de cada vez; Xeque-Mate = um joelho no chão pensando e o selo final.
// Clarão: só um arremesso por cima do ombro (melhorado de leve).
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, tecnica } = K;
const RATO = maos({ ...BASE, hip: [0, 10.2, -.4], fr: [-3.8, 0, -3], fl: [3.4, 0, 3], cy: -6, lean: 10, re: .3, le: .3, hp: 2 }, { r: [-.8, 17.4, 8.6], l: [.8, 17, 8.8] });
const FORCA = maos({ ...BASE, hip: [0, 9, .4], fr: [-4.4, 0, -4.4], fl: [3.8, 0, 4.4], cy: 0, lean: 20, re: .3, le: .3, hp: -10 }, { r: [-.8, 16.4, 10.4], l: [.8, 16, 10.6] });
const entra = [{ t: 0, ...PARADO }, { t: 2.4, ...maos({ ...RATO, hip: [0, 10.8, 0], lean: 4 }, { r: [-4, 18, 7.6], l: [4, 18, 7.6] }), ease: 'out' }, { t: 5, nome: 'Selo do rato', ...RATO, ease: 'in' }];
// ---- Z: a sombra chega entre o 8 e o 30, conforme a distância; daí ele fica livre pra andar e o alvo imita ----
const ANDA = 34, sombra = [...entra, ...treme(RATO, 5, ANDA, { passo: 3, forca: .4 }), { t: ANDA + 3, nome: 'Kagemane: sucesso', ...RATO, hp: -6, lean: 4, ra: [30, -50], la: [-30, -50], ease: 'out' }, { t: ANDA + 11, ...FIM }];
const APERTA = 84, enforca = [{ t: 0, ...PARADO }, { t: 3, nome: 'Aperta o selo', ...FORCA, ease: 'in' }, ...treme(FORCA, 3, 16, { passo: 1.6, forca: .8 }), ...treme(FORCA, 16, APERTA, { passo: 1.6, forca: 1.2, nome: 'Kubishibari' }), { t: APERTA + 4, nome: 'Solta o ar', ...BASE, hip: [0, 10.4, 0], fr: [-3.4, 0, -3], fl: [3.2, 0, 3], lean: 18, ra: [20, -62], la: [-20, -62], hp: 2, ease: 'inout' }, { t: APERTA + 14, ...FIM }];
// ---- X: Kage Nui: as agulhas saem do chão no 14 ----
const nui = [...entra, ...treme(RATO, 5, 11, { passo: 2, forca: .5 }), { t: 12.4, ...RATO, hip: [0, 9.4, -1], lean: 16, hp: -4, ease: 'inout' }, { t: 14, nome: 'Kage Nui', ...FORCA, ease: 'in' }, { t: 19, ease: 'linear' }, { t: 28, ...FIM }];
// ---- C: a kunai já saiu no tick 0, então o braço começa armado e estala; uma mão de cada vez no leque ----
const joga = d => [{ t: 0, ...BASE, hip: [0, 10.4, -.4], fr: [-3.4, 0, -3.4], fl: [3.4, 0, 3.4], cy: -26 * d, lean: 8, ra: d > 0 ? [80, 30] : [40, -30], la: d > 0 ? [-40, -30] : [-80, 30], hp: -4 },
  { t: 1.4, nome: d > 0 ? 'Kunai com papel-bomba' : 'A outra mão', ...BASE, hip: [0, 10, .8], fr: [-3.4, 0, -4], fl: [3.4, 0, 4.4], cy: 30 * d, lean: 16, tilt: -3 * d, ra: d > 0 ? [28, -4] : [80, -40], la: d > 0 ? [-80, -40] : [-28, -4], xr: d > 0 ? 1.14 : 1, xl: d > 0 ? 1 : 1.14, hp: -8, ease: 'in' }, { t: 4, ease: 'linear' }, { t: 7, ...BASE, hip: [0, 10.8, 0], fr: [-3, 0, -2], fl: [3, 0, 2], cy: 10 * d, lean: 8, ra: [30, -50], la: [-30, -50], hp: -2, ease: 'inout' }, { t: 13, ...FIM }];
const detona = [{ t: 0, ...PARADO }, { t: 2, nome: 'Selo: explode', ...FORCA, ease: 'in' }, { t: 7, ease: 'linear' }, { t: 15, ...FIM }];
// ---- V: Xeque-Mate: um joelho no chão até o 20; as bombas estouram a partir do 32 ----
const JOELHO = maos({ ...BASE, hip: [0, 6.2, -.6], fr: [-3, .6, -11.2], fl: [3.4, 0, 5.4], cy: 6, lean: 28, hp: -4 }, { r: [-1.4, 7, 9.6], l: [2.4, 7.4, 9.4] });
const xeque = [{ t: 0, ...PARADO }, { t: 4, nome: 'Um joelho no chão', ...JOELHO, ease: 'inout' }, ...treme(JOELHO, 4, 17, { passo: 3, forca: .5 }), { t: 20, ...JOELHO, lean: 24, hp: -16, ease: 'inout' },
  { t: 26, nome: 'Levanta devagar', ...RATO, hip: [0, 9.6, 0], fr: [-3.8, 0, -4], fl: [3.4, 0, 4], ease: 'inout' }, { t: 30, ease: 'linear' }, { t: 32, nome: 'Xeque-mate', ...FORCA, ease: 'in' }, { t: 46, ease: 'linear' }, { t: 56, ...FIM }];
// ---- B: Clarão, jogado pra trás por cima do ombro ----
const clarao = [{ t: 0, ...BASE, hip: [0, 9.8, .6], fr: [-3.4, 0, -3], fl: [3.4, 0, 3.6], cy: 20, lean: 16, ra: [20, -40], la: [-40, -50], hp: -6 }, { t: 2.4, nome: 'Joga pra trás', ...BASE, hip: [0, 10.8, -.6], fr: [-3.4, 0, -3], fl: [3.4, 0, 3.6], cy: -20, lean: -8, ra: [40, 104], xr: 1.12, sr: [0, 1.2, 0], la: [-40, -40], hp: -2, ease: 'in' }, { t: 5, ra: [40, 112], xr: 1, ease: 'out' }, { t: 9, nome: 'A sombra cresce', ...RATO, ease: 'inout' }, { t: 14, ease: 'linear' }, { t: 23, ...FIM }];

const CLIPES = {
  'shikamaru.sombra': { k: sombra, soltar: ANDA, pernas: true }, 'shikamaru.enforca': { k: enforca, soltar: APERTA, pernas: true }, 'shikamaru.nui': { k: nui, livre: 18, pernas: true },
  'shikamaru.kunai': { k: joga(1), pernas: true }, 'shikamaru.kunai2': { k: joga(-1), pernas: true }, 'shikamaru.detona': { k: detona, pernas: true },
  'shikamaru.xeque': { k: xeque, livre: 26 }, 'shikamaru.clarao': { k: clarao, pernas: true },
};
const c = n => CLIPES['shikamaru.' + n], T = (...a) => tecnica('shikamaru', ...a);
const SKILLS = [
  T('kagemane', 'Kagemane e Kubishibari', 'Z, Z de novo', [[c('sombra'), 0, 10], [c('enforca'), 40, 100]], [[66, 'aperta'], [76, 'aperta'], [86, 'aperta']], [[10, 'pegou'], [40, 'Z de novo']]),
  T('nui', 'Kage Nui', 'X', [[c('nui'), 0]], [[14, 'agulhas']]),
  T('bombas', 'Papel-bomba', 'C, segurar', [[c('kunai'), 5], [c('kunai2'), 7], [c('kunai'), 9], [c('kunai2'), 11], [c('detona'), 26]], [[28, 'explosões']], [[5, 'uma kunai a cada 0,1 s'], [26, 'Shift+C']]),
  T('xeque', 'Xeque-Mate', 'V', [[c('xeque'), 0]], [[32, 'bomba 1'], [36, 'bomba 2'], [40, 'bomba 3']], [[20, 'prende']]),
  T('clarao', 'Clarão', 'B', [[c('clarao'), 0]], [], [[8, 'acende']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
