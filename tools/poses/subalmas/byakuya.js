// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Byakuya: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks são os de Byakuya.java.
// Referências (anime), CLARAS: no "espalhe-se" a lâmina fica em pé na frente do rosto, olhos baixos, e quem conduz as pétalas é a
// mão esquerda aberta; na Bankai ele segura a espada de ponta pra baixo, à frente do corpo, e ela afunda no chão como na água; o
// Byakurai sai do dedo esticado, de lado; no Hakuteiken ele abre as asas com a cabeça baixa e desce num golpe só.
// Pouco claras (gesto do Gokei, do Danku e do Senkei): mesma mão esquerda aberta, que fecha quando as lâminas esmagam.
// Ele é nobre: tronco reto, um braço só, pouco movimento. Só o Senka e o Hakuteiken jogam o corpo.
(function (root) {
const K = root.Comum || require('./comum.js'), ANG = -8, { PARADO, FIM } = K.armado(ANG), { BASE, maos, treme, tecnica } = K;
const EM_PE = { hip: [0, 11.5, 0], fr: [-2.6, 0, -2.4], fl: [2.4, 0, 2.6] };
const FIRME = { hip: [0, 11, 0], fr: [-3, 0, -3.6], fl: [2.6, 0, 3.8] };
// Espada baixa e quieta na direita, enquanto a esquerda trabalha.
const QUIETA = { ra: [22, -66], bl: [16, -30], ed: [0, -.87, .5] };
const quieta = (p, l) => maos({ ...BASE, ...QUIETA, ...p }, { l });

// ---- Z: Senbonzakura: a lâmina em pé na frente do rosto; as pétalas saem e a esquerda conduz o rio ----
const emPe = (p, r, l) => maos({ ...BASE, bl: [0, 88], ed: [0, 0, 1], ...p }, { r, l });
const ESPALHA = emPe({ ...EM_PE, cy: 14, lean: 1, hp: 12 }, [-1.2, 20.4, 8.4], [4.4, 14, 5]);
const conduz = (x, y, o = {}) => emPe({ ...FIRME, cy: -24, lean: 3, hp: 2, bl: [8, 80], ...o }, [-5.4, 18.6, 6.6], [3.4 + x, 21.4 + y, 12.4]);
const RIO = conduz(0, 0);
const rio = [];
for (let t = 17, i = 1; t < 124; t += 9, i++) { const a = i * 1.15, x = 2.6 * Math.sin(a), y = 1.5 * Math.sin(a * .63); rio.push({ t, nome: i === 1 ? 'A mão conduz o rio' : undefined, ...conduz(x, y, { cy: -24 + 2.2 * Math.sin(a), lean: 3 + .8 * Math.cos(a) }), ease: 'inout' }); }
const senbon = [{ t: 0, ...PARADO }, { t: 3, nome: 'Espalhe-se', ...ESPALHA, ease: 'out' }, { t: 5.4, ...ESPALHA, hp: 15, ease: 'linear' }, { t: 9, nome: 'Solta as pétalas', ...RIO, ease: 'inout' }, ...rio, { t: 130, ...RIO, ease: 'inout' },
  { t: 135, nome: 'Chama de volta', ...emPe({ ...EM_PE, cy: 4, lean: 0, hp: 4 }, [-2.4, 19.6, 8], [4.2, 17.4, 7]), ease: 'inout' }, { t: 140, nome: 'A lâmina volta', ...ESPALHA, ease: 'inout' }, { t: 142, ease: 'linear' }, { t: 150, ...FIM }];

// ---- X: Gokei: a mão aberta no alvo, a esfera fecha; soltou, o punho fecha e esmaga no 3 ----
const CERCA = quieta({ ...FIRME, cy: -30, lean: 2 }, [3, 22, 13]);
const CERCA2 = quieta({ ...FIRME, hip: [0, 10.6, .4], cy: -36, lean: 5, hp: 3 }, [2.4, 23.4, 13.6]);
const ESMAGA = quieta({ ...FIRME, hip: [0, 10.7, -.4], cy: 26, lean: 4, hp: 6, ra: [34, -54] }, [5.4, 15.4, 6.4]);
const gokei = [{ t: 0, ...PARADO }, { t: 1.4, ...quieta({ ...EM_PE, cy: 10 }, [2, 17, 6]), ease: 'out' }, { t: 3.4, nome: 'A mão no alvo', ...CERCA, ease: 'out' }, ...treme(CERCA, 3.4, 20, { passo: 3, forca: .3 }), ...treme(CERCA2, 20, 44, { passo: 1.8, forca: .7, nome: 'A esfera fecha' }),
  { t: 45.4, ...CERCA2, lean: 7, ease: 'out' }, { t: 47, nome: 'Fecha o punho', ...ESMAGA, ease: 'in' }, { t: 53, ease: 'linear' }, { t: 62, ...FIM }];

// ---- C: Senka: já aparece nas costas do alvo com a espada armada; corta no 1 e no 3 ----
const LANCE = { hip: [0, 9.6, 1.4], fr: [-3, 0, 5.8], fl: [3.2, 0, -5.4] };
const alto = (o = {}) => ({ ...BASE, ...LANCE, cy: -34, lean: 8, ra: [62, 34], bl: [128, 52], ed: [.6, -.4, .6], la: [-60, -40], ...o });
const frente = (ed, o = {}) => ({ ...BASE, ...LANCE, cy: 6, lean: 15, ra: [8, 0], xr: 1.12, bl: [6, 4], ed, la: [-70, -40], hp: -6, ...o });
const baixo = (o = {}) => ({ ...BASE, ...LANCE, cy: 44, lean: 18, ra: [-34, -26], sr: [.6, 0, 1.2], bl: [-92, -26], ed: [.4, -.6, -.7], la: [-84, -30], hp: -4, ...o });
const senka = [{ t: 0, nome: 'Atrás do alvo', ...alto() }, { t: 1, nome: 'Primeiro corte', ...frente([.84, -.54, 0]), ease: 'in' }, { t: 1.8, ...baixo(), ease: 'out' }, { t: 2.2, ease: 'linear' }, { t: 3, nome: 'Segundo corte', ...frente([-.84, .54, 0], { cy: 0, lean: 12, ra: [4, 10], bl: [4, 14] }), ease: 'in' },
  { t: 4.4, nome: 'Já acabou', ...alto({ cy: -42, lean: 2, bl: [112, 44], ed: [-.3, .7, -.6], la: [-80, -36], hp: 4 }), ease: 'out' }, { t: 8.5, ease: 'linear' }, { t: 14, nome: 'Baixa a lâmina', ...quieta({ ...EM_PE, cy: 6, lean: 0, hp: 10 }, [5.6, 13, 2]), ease: 'inout' }, { t: 21, ...FIM }];

// ---- B toque: Byakurai: de lado, o dedo esticado; o raio sai no 3 e bate no 4 ----
const DEDO = quieta({ ...FIRME, cy: -58, lean: 1, hp: 0, ra: [40, -60], bl: [70, -34], ed: [-.5, -.83, .2] }, [2, 22.2, 14.8]);
const byakurai = [{ t: 0, ...PARADO }, { t: 1.4, nome: 'Puxa a mão', ...quieta({ ...EM_PE, cy: -14 }, [1, 20.6, 6]), ease: 'out' }, { t: 3, nome: 'O raio branco', ...DEDO, ease: 'in' }, { t: 4.4, ...quieta({ ...FIRME, hip: [0, 11, -.8], cy: -52, lean: -3, ra: [40, -60], bl: [70, -34], ed: [-.5, -.83, .2] }, [2.4, 24, 12.6]), ease: 'out' }, { t: 7, ...DEDO, ease: 'inout' }, { t: 11, ease: 'linear' }, { t: 18, ...FIM }];

// ---- B segurar: Danku: a palma na parede; ela sobe em 4 e fica sozinha ----
const PALMA = quieta({ ...FIRME, hip: [0, 10.4, .6], cy: -26, lean: 6, hp: -2 }, [1.6, 20.6, 12.8]);
const danku = [{ t: 0, ...PARADO }, { t: 1.6, ...quieta({ ...EM_PE, cy: 12, lean: -2 }, [2.6, 16, 5.6]), ease: 'out' }, { t: 4, nome: 'A parede sobe', ...PALMA, ease: 'in' }, ...treme(PALMA, 4, 24, { passo: 2.5, forca: .4, nome: 'Segura' }), { t: 33, ...FIM }];

// ---- V: Bankai: a espada de ponta pra baixo afunda no chão (4 a 9); no 9 as mil lâminas sobem ----
const ponta = (p, r, l) => maos({ ...BASE, bl: [0, -88], ed: [0, 0, 1], ...p }, { r, l });
const SOLTA = ponta({ ...EM_PE, cy: 16, lean: 0, hp: 6 }, [-2, 26.4, 8.6], [5.8, 13, 1.6]);
const AFUNDA = ponta({ ...EM_PE, hip: [0, 11.2, 0], cy: 16, lean: 5, hp: 16 }, [-2.4, 14.6, 8], [6, 13, 1]);
const SOBEM = ponta({ ...EM_PE, hip: [0, 11.5, 0], cy: 8, lean: -3, hp: -10 }, [-3.4, 14.4, 7.2], [10.6, 26, 5.4]);
const bankai = [{ t: 0, ...PARADO }, { t: 3, nome: 'De ponta pra baixo', ...SOLTA, ease: 'out' }, { t: 4.2, ease: 'linear' }, { t: 9, nome: 'Afunda como na água', ...AFUNDA, ease: 'inout' }, { t: 11, ease: 'linear' }, { t: 17, nome: 'Mil lâminas sobem', ...SOBEM, ease: 'inout' }, ...treme(SOBEM, 17, 31, { passo: 3.5, forca: .3 }), { t: 41, ...FIM }];

// ---- V de novo: Senkei: a mão ergue o cercado (18), espera (26) e manda tudo pro centro (37) ----
const ERGUE = quieta({ ...EM_PE, hip: [0, 11.7, 0], cy: -10, lean: -4, hp: -8 }, [6.4, 31, 4]);
const senkei = [{ t: 0, ...PARADO }, { t: 4, nome: 'Palma pra cima', ...quieta({ ...EM_PE, cy: -16, lean: 2, hp: 6 }, [4.6, 16, 8.6]), ease: 'out' }, { t: 17, nome: 'O cercado sobe', ...ERGUE, ease: 'inout' }, ...treme(ERGUE, 17, 25, { passo: 2, forca: .4 }),
  { t: 27.4, nome: 'Todas pro centro', ...quieta({ ...FIRME, cy: -34, lean: 9 }, [2.6, 21, 13.4]), ease: 'in' }, ...treme(quieta({ ...FIRME, cy: -36, lean: 10 }, [2.4, 20.4, 13.6]), 27.4, 35.4, { passo: 1.6, forca: .5 }), { t: 37, nome: 'Fecha o punho', ...ESMAGA, ease: 'in' }, { t: 43, ease: 'linear' }, { t: 52, ...FIM }];

// ---- Shift+V: Hakuteiken: junta (8), abre as asas subindo (18), voa (23) e um corte só ----
const NO_AR = { hip: [0, 12.2, 0], fr: [-1.6, 1.6, -3.4], fl: [1.6, .6, -1.6] };
const JUNTA = emPe({ ...EM_PE, hip: [0, 10.6, 0], cy: 0, lean: 8, hp: 20 }, [-1.4, 17.4, 8], [1.8, 16.4, 7.6]);
const ASAS = { ...BASE, ...NO_AR, lean: -7, hp: 12, ra: [82, 8], la: [-82, 8], bl: [84, 24], ed: [0, -.6, .8] };
const VOO = { hip: [0, 11.6, 1], fr: [-1.8, 5.6, -7.4], fl: [2, 3, -8.6] };
const haku = [{ t: 0, ...PARADO }, { t: 6, nome: 'Tudo numa lâmina só', ...JUNTA, ease: 'inout' }, { t: 8.4, ease: 'linear' }, { t: 14, nome: 'Asas brancas', ...ASAS, ease: 'out' }, { t: 17.4, ...ASAS, lean: -9, ra: [80, 14], la: [-80, 14], ease: 'linear' },
  { t: 20, nome: 'Voa no alvo', ...BASE, ...VOO, cy: -40, lean: 34, hp: -24, ra: [66, 40], bl: [132, 50], ed: [.6, -.4, .6], la: [20, -14], ease: 'inout' }, { t: 21.8, ease: 'linear' },
  { t: 23, nome: 'Um corte só', ...frente([.92, -.39, 0], { hip: [0, 11, 2.4], fr: [-2.8, 1.4, 6.6], fl: [3, 1.6, -6.4], lean: 22, xr: 1.2, hp: -12 }), ease: 'in' }, { t: 24.2, ...baixo({ hip: [0, 10, 2.4], fr: [-3, .6, 7], fl: [3.2, .6, -6], lean: 26 }), ease: 'out' },
  { t: 28, nome: 'Pousa', ...baixo({ hip: [0, 8.2, 2], fr: [-3.2, 0, 7], fl: [3.4, 0, -6], cy: 48, lean: 27, hp: 2 }), ease: 'inout' }, { t: 33, ease: 'linear' }, { t: 45, ...FIM }];

const G = (k, o = {}) => ({ k, espada: ANG, ...o });
const CLIPES = {
  'byakuya.senbonzakura': G(senbon, { soltar: 130, pernas: true }), 'byakuya.gokei': G(gokei, { soltar: 44, pernas: true }), 'byakuya.senka': G(senka, { livre: 9 }),
  'byakuya.byakurai': G(byakurai, { livre: 8, pernas: true }), 'byakuya.danku': G(danku, { livre: 12, pernas: true }), 'byakuya.bankai': G(bankai, { livre: 31 }),
  'byakuya.senkei': G(senkei, { livre: 42, pernas: true }), 'byakuya.hakuteiken': G(haku, { livre: 32 }),
};
const c = n => CLIPES['byakuya.' + n], T = (...a) => tecnica('byakuya', ...a);
const SKILLS = [
  T('senbonzakura', 'Senbonzakura', 'Z, segurar', [[c('senbonzakura'), 0, 60]], [[18, 'começa a cortar']], [[3, 'as pétalas saem'], [60, 'solta a tecla'], [70, 'voltam']]),
  T('gokei', 'Gokei', 'X, segurar', [[c('gokei'), 0, 44]], [[47, 'esmaga']], [[44, 'esfera cheia']]),
  T('senka', 'Senka', 'C', [[c('senka'), 1]].map(([k]) => [{ k: [{ t: 0, ...PARADO }, { t: .95, ...PARADO }, ...k.k.map(o => ({ ...o, t: +(o.t + 1).toFixed(2) }))] }, 0]), [[2, 'corta'], [4, 'e de novo']], [[1, 'aparece atrás']]),
  T('byakurai', 'Byakurai', 'B', [[c('byakurai'), 0]], [[4, 'o raio bate']], [[3, 'sai do dedo']]),
  T('danku', 'Danku', 'B, segurar', [[c('danku'), 0]], [], [[4, 'a parede está de pé']]),
  T('bankai', 'Senbonzakura Kageyoshi', 'V', [[c('bankai'), 0]], [], [[4, 'afunda'], [9, 'as lâminas sobem']]),
  T('senkei', 'Senkei', 'V de novo', [[c('senkei'), 0]], [[37, 'todas acertam']], [[18, 'cercado'], [26, 'voam']]),
  T('hakuteiken', 'Shukei: Hakuteiken', 'Shift+V', [[c('hakuteiken'), 0]], [[23, 'um corte só']], [[8, 'sobe'], [18, 'voa']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
