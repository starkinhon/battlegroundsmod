// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Rukia: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks são os de Rukia.java.
// Os efeitos dela são os que o Stark ama e não mudam (27/12/2026: "em efeito é perfeita, sfx e animação ela pode melhorar sim").
// Referências (anime), CLARAS: as técnicas são DANÇAS. Tsukishiro = agachada, uma volta inteira com a lâmina riscando o círculo e o
// braço aberto; Hakuren = quatro furos no chão, a lâmina deitada na altura do rosto com a palma esquerda à frente, e a estocada;
// Shirafune = estocada de um braço só, o corpo todo esticado; Soren = as duas mãos juntas à frente; Hakka no Togame = parada, ereta,
// quase sem se mexer (congelada), e no fim o gelo cobra o preço. Rikujokoro = dois dedos apontados.
(function (root) {
const K = root.Comum || require('./comum.js'), ANG = -8, { PARADO, FIM } = K.armado(ANG), { B, BASE, maos, treme, D, tecnica } = K, G = 180 / Math.PI;
// Aponta a lâmina num lado do mundo (graus, + = direita dela), fio pra baixo: bl e ed são contados a partir do peito.
const lamina = (o, w, p) => { const y = w + o.yaw + o.cy, d = B.dir(y, p - 90); return { ...o, bl: [y, p], ed: [d.x, d.y, d.z].map(v => +v.toFixed(3)) }; };
const FIRME = { hip: [0, 10.8, 0], fr: [-3, 0, -3.8], fl: [2.6, 0, 4] };

// ---- Z: Tsukishiro: agacha, gira uma volta riscando o círculo e, no 8, a lâmina sobe com a coluna ----
const risca = (yaw, o) => ({ ...BASE, yaw, hip: [0, 8.2, 0], fr: [-4, 0, 4.4], fl: [3.8, 0, -4.8], lean: 20, ra: [74, -8], xr: 1.12, bl: [100, -12], ed: D(100), la: [-84, 10], hp: -6, ...o });
const tsuki = [{ t: 0, ...PARADO }, { t: 1.8, nome: 'Agacha e enrola', ...BASE, hip: [0, 8.6, 0], fr: [-3.4, 0, 3.6], fl: [3.4, 0, -4.4], cy: 40, lean: 20, ra: [-46, -20], sr: [.6, 0, 1.2], bl: [-106, -14], ed: D(-106), la: [-60, -46], hp: 2, ease: 'out' },
  { t: 3, nome: 'Risca o círculo', ...risca(-70, { cy: -6 }), ease: 'in' }, { t: 4.2, ...risca(-170, { cy: -16, hip: [0, 8.8, 0], fl: [2.6, 1.6, -2.6] }), ease: 'linear' }, { t: 5.4, ...risca(-275, { cy: -22 }), ease: 'linear' }, { t: 6.6, nome: 'A volta inteira', ...risca(-360, { cy: -30 }), ease: 'out' },
  { t: 7.2, ease: 'linear' }, { t: 8.6, nome: 'A lua branca sobe', ...BASE, yaw: -360, hip: [0, 10.6, .4], fr: [-3.4, 0, 4.4], fl: [3.4, 0, -4.4], cy: 12, lean: -3, ra: [16, 58], xr: 1.1, bl: [8, 78], ed: [0, -.2, 1], la: [-76, -24], hp: -14, ease: 'in' },
  { t: 10, ...BASE, yaw: -360, hip: [0, 11, .4], fr: [-3.4, 0, 4.4], fl: [3.4, 0, -4.4], cy: 14, lean: -5, ra: [18, 66], xr: 1.1, bl: [8, 86], ed: [0, -.1, 1], la: [-80, -18], hp: -16, ease: 'out' }, { t: 15, ease: 'linear' }, { t: 25, ...FIM, yaw: -360 }];

// ---- X: Hakuren: quatro furos em arco (0, 2.6, 5.2 e 7.8), a lâmina deitada no rosto e a estocada no 13 ----
const furo = (g, o = {}) => { const a = g / G; return lamina(maos({ ...BASE, hip: [0, 9.8, .6], fr: [-3.2, 0, 4.6], fl: [3.2, 0, -4.6], cy: 6 - g * .75, lean: 22, hp: 4, la: [-70, -44], ...o }, { r: [-Math.sin(a) * 10.5 - .6, 16.4, Math.cos(a) * 10.5] }), g, -42); };
const saiDoFuro = g => { const a = g / G; return lamina(maos({ ...BASE, hip: [0, 10.8, 0], fr: [-3.2, 0, 4.6], fl: [3.2, 0, -4.6], cy: 6 - g * .75, lean: 10, hp: 2, la: [-74, -34] }, { r: [-Math.sin(a) * 9.4 - 1, 22, Math.cos(a) * 9.4] }), g, -24); };
const ROSTO = lamina(maos({ ...BASE, hip: [0, 9.6, -1.6], fr: [-3.4, 0, -6], fl: [2.8, 0, 4.6], cy: -44, lean: 4, hp: 0 }, { r: [-5.6, 22.4, 1], l: [2, 22, 12.6] }), 2, 1);
const ESTOCA = lamina({ ...BASE, hip: [0, 8.8, 3.4], fr: [-2.8, 0, 9.4], fl: [3.4, 0, -6], cy: 48, lean: 18, ra: [44, 4], xr: 1.18, la: [-96, -24], hp: -10 }, 0, 3);
const hakuren = [{ t: 0, ...saiDoFuro(-43) }, { t: .6, nome: 'Primeiro furo', ...furo(-43), ease: 'in' }, { t: 1.5, ...saiDoFuro(-28), ease: 'out' }, { t: 2.6, nome: 'Segundo', ...furo(-14), ease: 'in' }, { t: 4, ...saiDoFuro(0), ease: 'out' }, { t: 5.2, nome: 'Terceiro', ...furo(14), ease: 'in' }, { t: 6.6, ...saiDoFuro(28), ease: 'out' }, { t: 7.8, nome: 'Quarto', ...furo(43), ease: 'in' },
  { t: 10.4, nome: 'A lâmina no rosto', ...ROSTO, ease: 'inout' }, { t: 11.8, ...ROSTO, hip: [0, 9.3, -2.2], ease: 'linear' }, { t: 13, nome: 'Onda branca', ...ESTOCA, ease: 'in' }, { t: 14.4, ...ESTOCA, hip: [0, 9, 2.4], lean: 13, hp: -6, ease: 'out' }, ...treme(ESTOCA, 14.4, 24, { passo: 2.4, forca: .5 }), { t: 34, ...FIM }];

// ---- C: Shirafune: a lâmina vira cristal (7) e a estocada estica a lança; ela segura até a lança quebrar (22) ----
const CRISTAL = lamina(maos({ ...BASE, hip: [0, 9.6, -1], fr: [-3.4, 0, -5.6], fl: [2.8, 0, 4.6], cy: -20, lean: 6, hp: 0 }, { r: [-5, 19.4, 5], l: [1, 20.6, 11] }), 0, 2);
const LANCA = lamina({ ...BASE, hip: [0, 8.2, 4], fr: [-2.8, 0, 10.4], fl: [3.6, 0, -6.4], cy: 40, lean: 16, ra: [36, 2], xr: 1.2, la: [-108, -8], hp: -10 }, 0, 0);
const shira = [{ t: 0, ...PARADO }, { t: 3, nome: 'A lâmina vira cristal', ...CRISTAL, ease: 'out' }, ...treme(CRISTAL, 3, 6, { passo: 1.5, forca: .5 }), { t: 7.2, nome: 'Estocada', ...LANCA, ease: 'in' }, { t: 8.6, ...LANCA, hip: [0, 8.4, 3.2], lean: 12, hp: -7, ease: 'out' }, ...treme(LANCA, 8.6, 21, { passo: 2.5, forca: .4, nome: 'Segura a lança' }), { t: 23, ...lamina(LANCA, 0, -8), hip: [0, 9.4, 2], lean: 8, ease: 'out' }, { t: 32, ...FIM }];

// ---- B toque: Rikujokoro: dois dedos no alto e aponta; as barras fecham no 10 ----
const quieta = (p, l) => maos({ ...BASE, ra: [22, -66], bl: [16, -30], ed: [0, -.87, .5], ...p }, { l });
const DEDOS = quieta({ ...FIRME, cy: 8, lean: -2, hp: 4 }, [1.6, 25, 7]);
const PRENDE = quieta({ ...FIRME, hip: [0, 10.2, .8], cy: -44, lean: 7, hp: -2, ra: [36, -58], bl: [50, -30], ed: [-.4, -.86, .3] }, [1.4, 21.4, 14.2]);
const riku = [{ t: 0, ...PARADO }, { t: 3.4, nome: 'Dois dedos', ...DEDOS, ease: 'out' }, ...treme(DEDOS, 3.4, 7.6, { passo: 2.1, forca: .5 }), { t: 9.6, nome: 'Seis barras de luz', ...PRENDE, ease: 'in' }, { t: 11.2, ...PRENDE, hip: [0, 10.4, 0], lean: 4, ease: 'out' }, { t: 17, ease: 'linear' }, { t: 26, ...FIM }];

// ---- B segurar: Soren Sokatsui: as mãos juntas, o cântico (15) e o fogo duplo ----
const juntas = (p, z = 10.4, y = 21.6) => maos({ ...BASE, bl: [84, 14], ed: [.1, -.97, .2], ...p }, { r: [-1.8, y - .5, z], l: [1.8, y + .9, z] });
const CANTA = juntas({ ...FIRME, lean: 6, hp: 8 }), CANTA2 = juntas({ ...FIRME, hip: [0, 10, -.6], lean: 3, hp: 4 }, 8.8);
const FOGO = juntas({ hip: [0, 9.6, 2], fr: [-3.2, 0, -5.6], fl: [2.8, 0, 6.6], cy: -4, lean: 16, hp: -10 }, 14.6, 20.6);
const soren = [{ t: 0, ...PARADO }, { t: 3.4, nome: 'As mãos juntas', ...CANTA, ease: 'out' }, ...treme(CANTA, 3.4, 9, { passo: 1.9, forca: .4 }), ...treme(CANTA2, 9, 13.6, { passo: 1.15, forca: .8, nome: 'O cântico' }), { t: 15.2, nome: 'Fogo duplo', ...FOGO, ease: 'in' }, { t: 17, ...FOGO, hip: [0, 9.9, .4], lean: 8, hp: -4, ease: 'out' }, { t: 19.6, ...FOGO, lean: 13, ease: 'inout' }, { t: 24, ease: 'linear' }, { t: 34, ...FIM }];

// ---- V: Bankai: ereta, o gelo sobe por ela (16); no zero absoluto ela só abre o braço ----
const RETA = { hip: [0, 11.8, 0], fr: [-1.6, 0, .4], fl: [1.6, 0, -.6] };
const GELO = maos({ ...BASE, ...RETA, cy: 0, lean: -1, hp: 12, bl: [0, 86], ed: [0, 0, 1] }, { r: [-1.6, 18.8, 8.2], l: [1.4, 16.8, 7.8] });
const ZERO = lamina(maos({ ...BASE, ...RETA, cy: 10, lean: -4, hp: -12 }, { r: [-6.4, 19.4, 9.6] }), 2, 31);
const bankai = [{ t: 0, ...PARADO }, { t: 5, nome: 'O gelo sobe', ...GELO, ease: 'inout' }, { t: 9, ease: 'linear' }, { t: 13.4, nome: 'Zero absoluto', ...ZERO, la: [-34, -58], hp: 2, ease: 'inout' }, { t: 15.4, ease: 'linear' }, { t: 18.4, nome: 'Tudo congela', ...ZERO, la: [-74, -22], ease: 'out' }, { t: 30, ease: 'linear' }, { t: 42, ...FIM }];

// ---- fim da Bankai: 26 ticks descongelando, de joelhos, apoiada na espada ----
const DEGELO = maos({ ...BASE, jo: 1, hip: [0, 4.4, -2], fr: [-2.4, 0, -9], fl: [2.4, 0, -9], cy: 4, lean: 18, hp: 22, bl: [0, -84], ed: [0, 0, 1] }, { r: [-1.6, 11.6, 9], l: [1.6, 13, 8.8] });
const degelo = [{ t: 0, ...PARADO }, { t: 3, ...maos({ ...BASE, hip: [0, 9.6, -1], fr: [-3, 0, -4.6], fl: [3, 0, 2.6], lean: 12, hp: 14, bl: [0, -80], ed: [0, 0, 1] }, { r: [-2, 17, 8] }), la: [-40, -50], ease: 'out' }, { t: 7, nome: 'O preço do gelo', ...DEGELO, ease: 'in' }, { t: 9, ...DEGELO, lean: 24, hp: 30, ease: 'out' }, ...treme(DEGELO, 9, 23, { passo: 2.8, forca: 1 }),
  { t: 29, nome: 'Levanta', ...maos({ ...BASE, hip: [0, 9.4, 0], fr: [-3, 0, -4.6], fl: [3, 0, 3.6], lean: 14, hp: 6, bl: [0, -74], ed: [0, .2, 1] }, { r: [-3, 17, 7.6] }), la: [-34, -60], ease: 'inout' }, { t: 37, ...FIM }];

const X = (k, o = {}) => ({ k, espada: ANG, ...o });
const CLIPES = {
  'rukia.tsukishiro': X(tsuki, { livre: 13 }), 'rukia.hakuren': X(hakuren, { livre: 18 }), 'rukia.shirafune': X(shira, { livre: 14 }), 'rukia.rikujokoro': X(riku, { livre: 12, pernas: true }),
  'rukia.soren': X(soren, { livre: 21 }), 'rukia.bankai': X(bankai, { livre: 21 }), 'rukia.degelo': X(degelo, { livre: 27 }),
};
const c = n => CLIPES['rukia.' + n], T = (...a) => tecnica('rukia', ...a);
const SKILLS = [
  T('tsukishiro', 'Some no Mai: Tsukishiro', 'Z', [[c('tsukishiro'), 0]], [[8, 'a coluna congela']], [[3, 'risca o círculo']]),
  T('hakuren', 'Tsugi no Mai: Hakuren', 'X', [[c('hakuren'), 0]], [[13, 'a avalanche sai']], [[.6, 'fura'], [2.6, 'fura'], [5.2, 'fura'], [7.8, 'fura']]),
  T('shirafune', 'San no Mai: Shirafune', 'C', [[c('shirafune'), 0]], [[8, 'a lança acerta']], [[7, 'a lança sai'], [22, 'ela quebra']]),
  T('rikujokoro', 'Rikujokoro', 'B', [[c('rikujokoro'), 0]], [[10, 'as barras fecham']]),
  T('soren', 'Soren Sokatsui', 'B, segurar', [[c('soren'), 0]], [[19, 'o fogo acerta']], [[15, 'o fogo sai']]),
  T('bankai', 'Hakka no Togame', 'V', [[c('bankai'), 0], [c('degelo'), 46]], [[17, 'tudo congela']], [[16, 'zero absoluto'], [46, 'o gelo acaba']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
