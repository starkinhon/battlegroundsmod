// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Inumaki: as palavras em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks são os de Inumaki.java.
// Referências (anime e mangá), CLARAS: dois dedos puxam a gola pra baixo e a boca aparece; na palavra forte o corpo vai junto,
// e depois a mão vai na garganta, que dói. Megafone: na frente da boca, segurado pelo cabo. A palavra sai no 0 em quase
// todas, então o clipe já começa com a gola na mão.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, maos, treme, tecnica } = K;
const GOLA = maos({ ...BASE, hip: [0, 11.2, 0], fr: [-2.8, 0, -2], fl: [2.8, 0, 2], cy: 10, lean: 4, re: .6, la: [-30, -74], hp: 2 }, { r: [-1.2, 23, 6.6] });
const gola = (p, y = 20.4, x = -1.6) => maos({ ...GOLA, ...p }, { r: [x, y, 7.4] });
const DOI = maos({ ...BASE, hip: [0, 10.8, -.4], fr: [-2.8, 0, -2], fl: [2.8, 0, 2], cy: 6, lean: 16, re: .6, la: [-24, -66], hp: 26 }, { r: [-.6, 20.4, 8.6] });

// ---- Z e C: a palavra curta ----
const fala = [{ t: 0, nome: 'Puxa a gola', ...GOLA }, { t: 1.4, nome: 'A palavra', ...gola({ hip: [0, 11, .6], lean: 11, hp: -10 }), ease: 'in' }, { t: 5, ...gola({ hip: [0, 11, .4], lean: 9, hp: -8 }), ease: 'out' }, { t: 9, ease: 'linear' }, { t: 12, nome: 'Fecha a gola', ...GOLA, hp: 6, ease: 'inout' }, { t: 20, ...FIM }];
// ---- X: esmague: a outra mão empurra o ar pra baixo no 4 ----
const PESO = { hip: [0, 9.6, 1], fr: [-3.6, 0, -4.6], fl: [3.4, 0, 4.6] };
const esmaga = [{ t: 0, nome: 'Puxa a gola', ...GOLA }, { t: 2.2, nome: 'Ergue a mão', ...gola({ hip: [0, 11.6, -.4], fr: PESO.fr, fl: PESO.fl, lean: -6, la: [-24, 74], hp: -6 }), ease: 'out' }, { t: 4, nome: 'Esmague!', ...gola({ ...PESO, lean: 24, la: [-14, -34], xl: 1.14, hp: -18 }, 18, -2), ease: 'in' }, ...treme(gola({ ...PESO, lean: 23, la: [-14, -36], hp: -16 }, 18, -2), 4, 11, { passo: 1.4, forca: .8 }), { t: 15, nome: 'A garganta dói', ...DOI, ease: 'inout' }, { t: 18, ease: 'linear' }, { t: 26, ...FIM }];
// ---- B: megafone ----
const MEGA = maos({ ...BASE, hip: [0, 11, 0], fr: [-3, 0, -2.6], fl: [2.8, 0, 2.6], cy: 12, lean: 2, re: .3, la: [-46, -66], hp: -6 }, { r: [-1.8, 21.4, 9] });
const mega = [{ t: 0, ...PARADO }, { t: 2.4, nome: 'Saca o megafone', ...BASE, hip: [0, 10.8, 0], fr: [-3, 0, -2.4], fl: [2.8, 0, 2.4], cy: -16, lean: 6, ra: [60, -40], la: [-30, -70], hp: 4, ease: 'out' }, { t: 5, nome: 'Na frente da boca', ...MEGA, ease: 'inout' }, { t: 13, ease: 'linear' }, { t: 21, ...FIM }];
// ---- V: enche o peito até o 12 e grita; Shift+V: o grito sai na hora ----
const PEITO = gola({ hip: [0, 11.8, -1], fr: [-3.8, 0, -3.8], fl: [3.6, 0, 3.8], lean: -18, la: [-60, -28], hp: -22 }, 22, -2);
const inspira = [{ t: 0, ...PARADO }, { t: 2.4, nome: 'Abaixa a gola', ...gola({ hip: [0, 10.8, 0], fr: [-3.8, 0, -3.8], fl: [3.6, 0, 3.8], lean: 8, hp: 10 }), ease: 'out' }, { t: 9.5, nome: 'Enche o peito', ...PEITO, ease: 'inout' }, { t: 12, ease: 'linear' }, { t: 20, ...FIM }];
const GRITO = gola({ hip: [0, 8.8, 1.8], fr: [-4.4, 0, -6], fl: [4, 0, 6.2], lean: 32, la: [-96, 6], hp: -30 }, 16.6, -4);
const grita = [{ t: 0, ...PEITO }, { t: 1.2, nome: 'Grita', ...GRITO, ease: 'in' }, ...treme(GRITO, 1.2, 14, { passo: 1.2, forca: 1.3, nome: 'O corpo inteiro grita' }), { t: 19, nome: 'Tosse', ...DOI, hip: [0, 9.4, -.4], fr: [-3.8, 0, -4], fl: [3.4, 0, 4], lean: 34, hp: 36, ease: 'inout' }, { t: 21, ...DOI, hip: [0, 9.8, -.4], fr: [-3.8, 0, -4], fl: [3.4, 0, 4], lean: 28, hp: 28, ease: 'out' }, { t: 23, ...DOI, hip: [0, 9.4, -.4], fr: [-3.8, 0, -4], fl: [3.4, 0, 4], lean: 34, hp: 36, ease: 'inout' }, { t: 34, ...FIM }];

const CLIPES = {
  'inumaki.fala': { k: fala, livre: 8, pernas: true }, 'inumaki.esmaga': { k: esmaga, livre: 12, pernas: true }, 'inumaki.megafone': { k: mega, livre: 8, pernas: true },
  'inumaki.inspira': { k: inspira }, 'inumaki.grita': { k: grita, livre: 16 },
};
const c = n => CLIPES['inumaki.' + n], T = (...a) => tecnica('inumaki', ...a);
const SKILLS = [
  T('pare', 'Pare e Durma', 'Z e C', [[c('fala'), 0]], [[6, 'a palavra chega']], [[0, 'a palavra sai']]),
  T('esmague', 'Esmague', 'X', [[c('esmaga'), 0]], [[4, 'esmaga']]),
  T('megafone', 'Megafone', 'B', [[c('megafone'), 0]], [], [[5, 'pronto']]),
  T('sopre', 'Voe longe', 'V', [[c('inspira'), 0], [c('grita'), 12]], [[18, 'a onda chega']], [[12, 'grita']]),
  T('exploda', 'Exploda', 'Shift+V', [[c('grita'), 0]], [[14, 'explode']], [[1, 'a palavra sai'], [3, 'incha']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
