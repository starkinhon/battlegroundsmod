// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Nanami: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks são os de Nanami.java.
// Referências (anime e mangá), CLARAS: Hora Extra = afrouxa a gravata com a mão esquerda e enrola no punho direito, olhando pro
// punho; o cutelo sempre baixo e perto do corpo, sem floreio; o corte crítico = um golpe só, seco, com o corpo todo. O estilo dos
// cortes é o do combo aprovado pelo Stark (tools/poses/folha/exemplo_nanami.js). Contra e medir: sem pose clara, só melhorados.
// Fora: jj.nanami_chao (X, o soco no chão), feito em 26/12 já no padrão da folha de poses.
(function (root) {
const K = root.Comum || require('./comum.js'), ANG = -3, { PARADO, FIM } = K.armado(ANG), { BASE, PASSO, maos, pega, E, D, treme, tecnica } = K;
const RETO = { ...BASE, hip: [0, 11.4, 0], fr: [-2.8, 0, -1.8], fl: [2.8, 0, 2], hp: 3 };

// ---- Z: mede o alvo com a lâmina; de novo, um passo e o corte crítico no 4 ----
const MEDE = { ...RETO, cy: 22, lean: 3, ra: [24, 0], re: .3, bl: [24, 1], ed: [0, -1, 0], la: [-40, -70], le: .5 };
const mede = [{ t: 0, ...PARADO }, { t: 2.4, nome: 'Mede 7 por 3', ...MEDE, ease: 'out' }, { t: 5, ...MEDE, ra: [24, -3], bl: [24, -2], ease: 'inout' }, { t: 9, ease: 'linear' }, { t: 17, ...FIM }];
// um golpe com passada: arma no meio do caminho e corta no tick "em"
const ARMA = { ...BASE, hip: [0, 11, -1], cy: -50, lean: -4, ra: [62, 46], re: .5, bl: [138, 60], ed: [.6, .3, .6], la: [-50, 0], hp: 0 };
const CORTA = { ...BASE, hip: [0, 9.8, 2.4], fr: [-3.6, 0, PASSO(9.8, 2.4)], fl: [3.4, 0, -5.4], cy: 24, lean: 20, ra: [6, 0], xr: 1.14, bl: [-2, -6], ed: [.7, -.7, 0], la: [-84, -40], hp: -8 };
const PASSOU = { ...CORTA, cy: 54, lean: 25, hip: [0, 9.4, 2.8], ra: [-44, -40], xr: 1, bl: [-84, -30], ed: [.8, -.5, -.6], la: [-100, -50] };
const golpe = em => [{ t: 0, ...BASE, hip: [0, 10.6, 0], fr: [-3, 0, -4], fl: [3, 0, 3], cy: -16, lean: 14, ra: [30, -40], bl: [60, 0], ed: [0, -1, 0], la: [-30, -40], hp: -6 }, { t: em * .6, nome: 'Arma no passo', ...ARMA, fr: [-3.4, 3, 1], fl: [3.2, 0, -2], ease: 'out' }, { t: em, nome: 'No ponto fraco', ...CORTA, ease: 'in' }, { t: em + 1.6, ...PASSOU, ease: 'out' }];
const critico = [...golpe(4), { t: 11, nome: 'Segura o corte', ...PASSOU, cy: 57, ease: 'linear' }, { t: 20, ...FIM }];

// ---- C: Lâmina Embrulhada: três cortes, no 4, 8 e 12 ----
const PES = { fr: [-3.6, 0, 6], fl: [3.4, 0, -4.6] };
const lamina = [{ t: 0, ...PARADO }, { t: 2.4, nome: 'Arma o 1º', ...ARMA, fr: [-3.6, 0, -4], fl: [3.4, 0, 2.4], ease: 'out' }, { t: 4, nome: 'Corte 1', ...CORTA, hip: [0, 10.4, 1.4], ...PES, ease: 'in' }, { t: 5.2, ...PASSOU, hip: [0, 10, 1.8], ...PES, ease: 'out' },
  { t: 6.6, nome: 'Vira a lâmina', ...PASSOU, hip: [.6, 10, 1.4], ...PES, cy: 62, lean: 10, ra: [-54, -8], re: .4, bl: [-134, 4], ed: D(-134), la: [30, -24], le: .5, ease: 'inout' }, { t: 8, nome: 'Corte 2', ...CORTA, hip: [0, 10.2, 1.8], ...PES, cy: 2, lean: 12, ra: [6, 3], bl: [4, 3], ed: D(4), la: [-60, -30], ease: 'in' }, { t: 9.2, ...CORTA, hip: [0, 10.4, 1], ...PES, cy: -46, lean: 5, ra: [64, 8], xr: 1, bl: [102, 6], ed: D(102), la: [-70, -34], ease: 'out' },
  { t: 10.6, nome: 'Tudo no último', ...BASE, hip: [0, 11.6, -.6], ...PES, cy: -12, lean: -14, ra: [10, 112], bl: [6, 160], ed: [0, .3, 1], la: [6, 96], g2: 1, hp: 6, ease: 'inout' }, { t: 12, nome: 'Corte 3', ...BASE, hip: [0, 8.4, 2], ...PES, cy: 4, lean: 38, ra: [-12, -26], xr: 1.1, bl: [-4, -20], ed: [0, -1, 0], la: [12, -30], g2: 1, hp: -10, ease: 'in' },
  { t: 13.4, hip: [0, 8, 2], lean: 42, ra: [-12, -36], bl: [-4, -28], xr: 1, ease: 'out' }, { t: 18, ease: 'linear' }, { t: 28, ...FIM }];

// ---- B: guarda de 24 ticks; aparou, responde no 3 ----
const GUARDA = { ...BASE, hip: [0, 10.6, -.6], fr: [-3.6, 0, 4], fl: [3.4, 0, -4.4], cy: 26, lean: 6, ra: [-6, -2], re: .5, bl: [-62, 34], ed: [.3, -.3, 1], la: [10, 14], le: .5, hp: 0 };
const guarda = [{ t: 0, ...PARADO }, { t: 2.4, nome: 'A lâmina na frente', ...GUARDA, ease: 'out' }, ...treme(GUARDA, 2.4, 24, { passo: 3.6, forca: .5 }), { t: 32, ...FIM }];
const resposta = [{ t: 0, nome: 'Apara', ...GUARDA, hip: [0, 10.2, -1.4], lean: -2, bl: [-70, 44] }, { t: 1.6, ...ARMA, hip: [0, 10.4, -1], cy: -40, fr: [-3.6, 0, 3], fl: [3.4, 0, -4.4], ease: 'inout' }, { t: 3, nome: 'Responde', ...CORTA, ease: 'in' }, { t: 4.6, ...PASSOU, ease: 'out' }, { t: 10, ease: 'linear' }, { t: 19, ...FIM }];

// ---- V: Hora Extra: a gravata sai no 5 e dá as voltas no punho até o 18; fica pronto no 32 ----
const PUNHO = [-4, 18.6, 9.4], HE = { ...RETO, hip: [0, 11.2, 0], cy: 8, lean: 4, hp: 14, bl: [-20, 66], ed: [0, -.4, .9] };
const volta = (a, r = 2.8) => maos({ ...HE }, { r: PUNHO, l: [PUNHO[0] + 2.6 + r * Math.cos(a), PUNHO[1] + r * Math.sin(a), PUNHO[2] - .4] });
const gravata = [{ t: 0, ...PARADO }, { t: 3, nome: 'Segura a gravata', ...maos({ ...HE, lean: 2, hp: 8, bl: [20, 30], ra: [20, -50], xr: 1 }, { l: [.8, 21, 5.4] }), ease: 'inout' }, { t: 5.6, nome: 'Puxa', ...maos({ ...HE, lean: 0, hp: -4, hr: -8, cy: 2 }, { r: PUNHO, l: [6.4, 18.6, 7.4] }), ease: 'in' },
  ...[...Array(9)].map((_, i) => ({ t: 7.2 + i * 1.25, nome: i === 2 ? 'Enrola no punho' : undefined, ...volta(.8 + i * 2.1), hr: 0, ease: i ? 'linear' : 'inout' })),
  { t: 19.4, nome: 'Aperta o nó', ...maos({ ...HE, lean: 6, hp: 10 }, { r: [-5, 18.4, 9], l: [5.4, 20.4, 8] }), ease: 'in' }, { t: 22, ease: 'linear' }, { t: 26, nome: 'Fecha a mão', ...HE, hip: [0, 11, 0], hp: 2, ra: [16, -20], re: .4, bl: [14, 72], ed: [0, -.3, .95], la: [-30, -76], ease: 'inout' },
  { t: 30, nome: 'Hora extra', ...BASE, hip: [0, 10, -.6], fr: [-3.6, 0, -4.6], fl: [3.4, 0, 3.6], cy: -26, lean: 12, ra: [66, -44], bl: [96, 10], ed: [0, -1, 0], la: [-20, -40], hp: -8, ease: 'inout' }, { t: 34, ease: 'linear' }, { t: 42, ...FIM }];
// de alvo em alvo: 3 ticks de avanço, o corte no 3, o próximo sai no 5. Vai um e volta o outro.
const VINDO = { ...PASSOU, hip: [0, 10, 1], fr: [-3.2, 0, 4], fl: [3.2, 0, -5] };
const vai = [...golpe(3), { t: 8, ...PASSOU, ease: 'linear' }, { t: 16, ...FIM }];
const vem = [{ t: 0, ...VINDO }, { t: 1.8, nome: 'Arma o revés', ...VINDO, hip: [.4, 10.4, 0], fr: [-3.2, 0, -3], fl: [3.2, 3, 1], cy: 64, lean: 12, ra: [-56, 6], re: .4, bl: [-140, 14], ed: D(-140), la: [30, -20], le: .5, ease: 'out' }, { t: 3, nome: 'Revés no ponto', ...CORTA, fr: [-3.4, 0, -5.4], fl: [3.4, 0, PASSO(9.8, 2.4)], cy: 0, lean: 15, ra: [8, 4], bl: [6, 4], ed: D(6), la: [-64, -30], ease: 'in' },
  { t: 4.6, ...CORTA, fr: [-3.4, 0, -5.4], fl: [3.4, 0, PASSO(9.8, 2.4)], cy: -48, lean: 9, ra: [66, 12], xr: 1, bl: [106, 10], ed: D(106), la: [-74, -30], ease: 'out' }, { t: 8, ease: 'linear' }, { t: 16, ...FIM }];
// o salto de volta: 9 ticks no ar, a batida no 8
const salto = [{ t: 0, nome: 'Encolhe', ...BASE, hip: [0, 8.4, 0], fr: [-3.8, 0, 3.4], fl: [3.6, 0, -4], cy: -20, lean: 28, ra: [80, -40], bl: [120, -6], ed: [0, -1, 0], la: [-30, -40], hp: -8 }, { t: 2, ...BASE, hip: [0, 12.6, 0], fr: [-3, 2, -5], fl: [3.2, 5, 2], cy: -8, lean: 10, ra: [30, 40], bl: [44, 70], ed: [0, -.2, 1], la: [-10, 40], hp: -6, ease: 'out' }, { t: 4.4, nome: 'No alto, duas mãos', ...BASE, hip: [0, 13, 0], fr: [-3, 4, -7], fl: [3.2, 7, 3], lean: -16, ra: [-10, 122], bl: [-4, 164], ed: [0, 0, 1], la: [14, 122], g2: 1, hp: 22, ease: 'inout' }, { t: 6, lean: -19, ease: 'linear' },
  { t: 8, nome: 'O ponto do chão', ...BASE, hip: [0, 7.2, 0], fr: [-4, 0, 8], fl: [4, 0, -7], lean: 48, ra: [-14, -36], bl: [-6, -28], ed: [0, -1, 0], la: [16, -36], g2: 1, hp: 6, ease: 'in' }, { t: 9.6, hip: [0, 6.7, .4], lean: 53, ra: [-14, -42], bl: [-6, -33], ease: 'out' }, { t: 15, nome: 'Afunda e segura', ease: 'linear' }, { t: 26, ...FIM }];

const G = (k, o = {}) => ({ k, espada: ANG, ...o });
const CLIPES = {
  'nanami.mede': G(mede, { livre: 6, pernas: true }), 'nanami.critico': G(critico, { livre: 12 }), 'nanami.lamina': G(lamina, { livre: 16 }), 'nanami.guarda': G(guarda), 'nanami.resposta': G(resposta, { livre: 10 }),
  'nanami.hora_extra': G(gravata), 'nanami.hora_vai': G(vai, { livre: 8 }), 'nanami.hora_vem': G(vem, { livre: 8 }), 'nanami.hora_salto': G(salto, { livre: 15 }),
};
const c = n => CLIPES['nanami.' + n], T = (...a) => tecnica('nanami', ...a);
const SKILLS = [
  T('ponto', 'Ponto 7:3', 'Z e Z', [[c('mede'), 0], [c('critico'), 20]], [[24, 'crítico']], [[0, 'marca'], [20, 'avança']]),
  T('lamina', 'Lâmina Embrulhada', 'C', [[c('lamina'), 0]], [[4, '1º'], [8, '2º'], [12, '3º']]),
  T('contra', 'Contra do Expediente', 'B', [[c('guarda'), 0], [c('resposta'), 16]], [[19, 'responde']], [[16, 'apara o golpe']]),
  T('hora', 'Hora Extra', 'V', [[c('hora_extra'), 0], [c('hora_vai'), 32], [c('hora_vem'), 37], [c('hora_vai'), 42], [c('hora_salto'), 47]], [[35, '1º alvo'], [40, '2º alvo'], [45, '3º alvo'], [55, 'o chão afunda']], [[5, 'solta a gravata'], [19, 'marca todo mundo']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
