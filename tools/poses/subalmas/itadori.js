// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Itadori: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Itadori.java.
// Referências (anime e mangá), CLARAS: Black Flash = soco direto com o corpo inteiro atrás, a outra mão na cintura, base bem
// aberta; Sangue Perfurante = as duas palmas juntas na frente do peito, apontadas pro alvo; as escamas = bate um punho no
// outro. Teia de Tesoura e Clivar: palma aberta no chão e no corpo (a do Sukuna), no jeito dele: agachado, peso todo na mão.
// Marca na Alma: sem pose clara, só abaixa a cabeça e abre os olhos (melhorado de leve; hoje não tem pose).
// Fora: jj.dominio (o sinal da Expansão veio da prévia aprovada pelo Stark).
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, corrida, dispara, tecnica } = K;

// ---- Z: prepara o punho; o 5º soco é o Black Flash: toca no 0, fica preso no alvo até o 10 e estoura ----
const PUNHO = { ...BASE, hip: [0, 9.8, -.8], fr: [-4.2, 0, -5], fl: [3.8, 0, 4.2], cy: -34, lean: 14, ra: [128, -46], re: .8, la: [-30, -6], hp: -6 };
const punho = [{ t: 0, ...PARADO }, { t: 3, nome: 'Fecha o punho', ...PUNHO, ease: 'out' }, ...treme(PUNHO, 3, 9, { passo: 1.5, forca: .7 }), { t: 17, ...FIM }];
const SOCO = { ...BASE, hip: [0, 10, 2.2], fr: [-3.4, 0, -5.4], fl: [3.4, 0, PASSO(10, 2.2)], cy: 48, lean: 24, tilt: -3, ra: [50, 0], xr: 1.12, ...CINTURA, hp: -14 };
const flash = [{ t: 0, nome: 'O punho encosta', ...SOCO }, { t: 2, ...SOCO, hip: [0, 9.8, 2.5], xr: 1.06, lean: 26, ease: 'out' }, ...treme({ ...SOCO, hip: [0, 9.8, 2.5], xr: 1.06, lean: 26 }, 2, 9, { passo: 1, forca: .8 }),
  { t: 10.4, nome: 'Black Flash!', ...SOCO, hip: [0, 9.6, 3], cy: 60, lean: 28, ra: [60, 4], xr: 1.24, la: [-136, -30], hp: -18, ease: 'in' }, { t: 14, xr: 1.08, cy: 58, ease: 'out' }, { t: 18, ease: 'linear' }, { t: 28, ...FIM }];

// ---- X: Teia de Tesoura: palma no chão no 5, aperta até os cortes subirem no 24 ----
const PALMA = maos({ ...BASE, hip: [0, 6.6, -1], fr: [-4.4, 0, -6], fl: [4, 0, 5], cy: 24, lean: 50, la: [-80, -20], le: .5, hp: -20 }, { r: [-2, 1.4, 12] });
const teia = [{ t: 0, ...PARADO }, { t: 2.6, nome: 'Ergue a mão', ...BASE, hip: [0, 12.6, 0], fr: [-3, 1.2, -2.6], fl: [3, 1.6, 3], cy: -26, lean: -6, ra: [20, 112], xr: 1.08, la: [-30, 10], hp: 4, ease: 'out' }, { t: 5, nome: 'A palma no chão', ...PALMA, ease: 'in' }, { t: 6.4, ...PALMA, hip: [0, 6, -1], lean: 53, ease: 'out' },
  ...treme(PALMA, 6.4, 21.6, { passo: 1.9, forca: .8, nome: 'A teia se espalha' }), { t: 24, nome: 'Os cortes sobem', ...PALMA, hip: [0, 5.8, -1.2], lean: 46, tilt: -4, la: [-100, 24], le: 0, hp: -34, ease: 'in' }, { t: 28, ease: 'linear' }, { t: 38, ...FIM }];

// ---- C toque: dois cortes no ar e o terceiro com as duas mãos, no 4, 7 e 10 ----
const PE = { fr: [-3.8, 0, -5], fl: [3.4, 0, 5.4] };
const cortes = [{ t: 0, ...PARADO }, { t: 2.4, nome: 'Arma os dedos', ...BASE, hip: [0, 10, -1], ...PE, cy: -38, lean: 4, ra: [70, 46], re: .5, la: [-20, -14], hp: -2, ease: 'out' }, { t: 4, nome: '1º corte', ...BASE, hip: [0, 9.6, 1.4], ...PE, cy: 34, lean: 16, ra: [-8, -26], xr: 1.12, la: [-70, 30], le: .4, hp: -8, ease: 'in' },
  { t: 5.4, cy: 42, ra: [-24, -40], ease: 'out' }, { t: 7, nome: '2º corte', ...BASE, hip: [0, 9.4, 1.8], ...PE, cy: -32, lean: 16, la: [10, -26], xl: 1.12, ra: [66, 34], re: .4, hp: -8, ease: 'in' }, { t: 8.4, nome: 'Junta as duas', ...BASE, hip: [0, 10.4, .4], ...PE, cy: 0, lean: -8, ra: [34, 78], la: [-34, 78], hp: 4, ease: 'inout' },
  { t: 10, nome: 'O X fecha', ...BASE, hip: [0, 8.8, 2.6], ...PE, cy: 0, lean: 28, ra: [-20, -18], la: [20, -18], xr: 1.14, xl: 1.14, hp: -18, ease: 'in' }, { t: 12, ra: [-34, -30], la: [34, -30], xr: 1, xl: 1, ease: 'out' }, { t: 15, ease: 'linear' }, { t: 24, ...FIM }];

// ---- C segurado: Clivar: tesoura na mão até o 14, corre 5, palma no alvo e a mão fecha 10 depois ----
const LADO = { ...BASE, hip: [0, 8.6, -1.6], fr: [-4.4, 0, -6], fl: [3.8, 0, 4.6], cy: -40, lean: 24, ra: [92, -26], la: [-34, -10], hp: -14 };
const clivarCarga = [{ t: 0, ...PARADO }, { t: 4, nome: 'A tesoura na mão', ...LADO, ease: 'out' }, ...treme(LADO, 4, 16, { passo: 1.6, forca: .9 }), { t: 24, ...FIM }];
const BAIXO = { ...BASE, cy: -18, lean: 40, ra: [70, -40], la: [-120, -20], hp: -34 };
const clivarCorre = [{ t: 0, ...LADO }, ...corrida((q, l) => ({ ...BAIXO, cy: BAIXO.cy + 6 * l, lean: BAIXO.lean + 2 * q, la: [BAIXO.la[0] - 8 * l, BAIXO.la[1] + 5 * q] }), { de: 1, ate: 12, passada: 5, h: 9.8, nomes: { 1: 'Corre no alvo' } }), { t: 20, ...FIM }];
const TOCA = { ...BASE, hip: [0, 9, 2.4], fr: [-3.8, 0, -7], fl: [3.6, 0, PASSO(9, 2.4)], cy: 40, lean: 18, ra: [42, 6], xr: 1.12, la: [-120, -30], le: .4, hp: -10 };
const clivar = [{ t: 0, ...BAIXO, hip: [0, 9.6, 0], fr: [-3, 0, -6], fl: [3, 0, 7] }, { t: 1.4, nome: 'A palma no corpo', ...TOCA, ease: 'in' }, ...treme(TOCA, 1.4, 7.6, { passo: 1.5, forca: .7 }), { t: 10, nome: 'A mão fecha', ...TOCA, hip: [0, 8.6, 1.4], cy: 58, lean: 22, tilt: 6, ra: [40, -16], xr: 1.02, re: .3, la: [-140, -10], hp: -14, ease: 'in' }, { t: 12, cy: 64, ra: [34, -30], ease: 'out' }, { t: 16, ease: 'linear' }, { t: 26, ...FIM }];

// ---- V: Sangue Perfurante: as palmas prensam, soltou dispara; o jato para quando o servidor manda ----
const PRENSA = maos({ ...BASE, hip: [0, 10, -.6], fr: [-4.6, 0, -4], fl: [4.4, 0, 4], lean: 12, re: .3, le: .3, hp: -4 }, { r: [-1, 18, 9], l: [1, 18, 9] });
const carga = [{ t: 0, ...PARADO }, { t: 2.6, ...maos({ ...PRENSA, lean: 2 }, { r: [-6, 18, 8], l: [6, 18, 8] }), ease: 'out' }, { t: 5, nome: 'Prensa o sangue', ...PRENSA, ease: 'in' }, ...treme(PRENSA, 5, 14, { passo: 1.8, forca: .8 }), ...treme({ ...PRENSA, hip: [0, 9.2, -1], lean: 18, hp: -10 }, 14, 40, { passo: 1.4, forca: 1.3, nome: 'Convergência' }), { t: 48, ...FIM }];
const LANCA = maos({ ...BASE, hip: [0, 9, 1.6], fr: [-4.8, 0, -6.6], fl: [4.4, 0, 6.4], lean: 20, hp: -16 }, { r: [-1, 18.4, 15], l: [1, 18.4, 15] });
const jato = dispara(PRENSA, { ...LANCA, xr: 1.2, xl: 1.2 }, 26, { nome: 'Sangue Perfurante!', nomeSegura: 'Aguenta o jato', forca: 1, passo: 1.6 });

// ---- B: Marca na Alma: abre os olhos no 4 ---- Shift+Z: escamas, os punhos batem no 7 ----
const CALMO = { ...BASE, hip: [0, 11.4, 0], fr: [-2.8, 0, -1.6], fl: [2.8, 0, 1.6], lean: 4, ra: [26, -72], la: [-26, -72] };
const alma = [{ t: 0, ...PARADO }, { t: 2.4, nome: 'Fecha os olhos', ...CALMO, hp: 20, ease: 'out' }, { t: 4.4, nome: 'Enxerga a alma', ...CALMO, hip: [0, 11, .4], lean: 9, hp: -8, ra: [34, -62], la: [-34, -62], ease: 'in' }, { t: 9, ease: 'linear' }, { t: 17, ...FIM }];
const BATE = maos({ ...BASE, hip: [0, 9.6, 0], fr: [-4.8, 0, -2.4], fl: [4.8, 0, 2.4], lean: 14, re: .5, le: .5, hp: -2 }, { r: [-1.6, 18.6, 8.6], l: [1.6, 18.6, 8.6] });
const escama = [{ t: 0, ...PARADO }, { t: 4, nome: 'Abre os braços', ...BASE, hip: [0, 10.8, -.4], fr: [-4.2, 0, -2], fl: [4.2, 0, 2], lean: -8, ra: [84, 6], la: [-84, 6], hp: 4, ease: 'out' }, { t: 5.6, ease: 'linear' }, { t: 7, nome: 'Punho com punho', ...BATE, ease: 'in' }, { t: 8.4, ...maos({ ...BATE, lean: 10 }, { r: [-3.2, 18.6, 8.6], l: [3.2, 18.6, 8.6] }), ease: 'out' }, ...treme(BATE, 8.4, 15, { passo: 1.6, forca: .8 }),
  { t: 19, nome: 'As escamas cobrem', ...BASE, hip: [0, 10.4, 0], fr: [-4.2, 0, -3], fl: [4, 0, 3], lean: 2, ra: [46, -52], la: [-46, -52], hp: -8, ease: 'inout' }, { t: 23, ease: 'linear' }, { t: 31, ...FIM }];

// ---- Shift+V: o ringue: levanta a guarda de boxe quando a luz acende; quem toma o Black Flash cai, a contagem, e levanta ----
const BOX = { ...BASE, hip: [0, 10.9, 0], fr: [-2.8, 0, -3], fl: [2.6, 0, 2.8], cy: 14, lean: 10, ra: [-36, 6], la: [30, 14], re: .9, le: .5, hp: -2 };
const GINGA = (t, l) => ({ t, ...BOX, hip: [.7 * l, 10.6, 0], ra: [-36 + 2 * l, 6 + 2 * l], la: [30 + 2 * l, 14 - 2 * l], ease: 'inout' });
const ringue = [{ t: 0, ...PARADO }, { t: 8, nome: 'Guarda de boxe', ...BOX, ease: 'out' }, ...[14, 20, 26, 32, 38, 44, 50].map((t, i) => GINGA(t, i % 2 ? -1 : 1)), { t: 58, ...FIM }];
const DEITA = { ...BASE, hip: [0, 2.3, 0], lean: -88, ra: [84, 6], la: [-86, 6], hp: -80, fr: [-3, 2, 11.6], fl: [3, 2, 11.6] };
const nocaute = [{ t: 0, ...PARADO }, { t: 1.5, ...BASE, hip: [0, 10.4, 0], lean: -20, ra: [30, 30], la: [-30, 30], hp: -46, fr: [-2.6, 1, 4], fl: [2.6, 2, 5], ease: 'out' }, { t: 5, nome: 'Cai', hip: [0, 6.4, 0], lean: -60, ra: [58, 44], la: [-54, 40], hp: -26, fr: [-3, 4, 9.4], fl: [3, 3, 10], ease: 'inout' },
  { t: 8.4, nome: 'Bate na lona', ...DEITA, ease: 'in' }, { t: 10, hip: [0, 3.2, 0], lean: -82, ra: [80, 14], la: [-84, 14], hp: -66, fr: [-3, 3.2, 11.4], fl: [3, 3, 11.5], ease: 'out' }, { t: 12, ...DEITA, ease: 'in' }, { t: 33, ...DEITA, ease: 'linear' },
  { t: 40, nome: 'Senta', ...BASE, hip: [0, 3, -2], lean: -14, ra: [40, -62], la: [-40, -62], hp: 8, fr: [-3, 0, 6.5], fl: [3, 0, 7.5], ease: 'inout' }, { t: 47, nome: 'Apoia o joelho', ...BASE, hip: [0, 7.6, 0], lean: 26, ra: [10, -70], la: [-16, -74], hp: 20, fr: [-3, 0, -4], fl: [3, 0, 4], ease: 'inout' }, { t: 56, ...FIM }];

const CLIPES = {
  'itadori.ringue': { k: ringue, livre: 3, pernas: true }, 'itadori.nocaute': { k: nocaute, mira: false },
  'itadori.punho': { k: punho, livre: 6, pernas: true }, 'itadori.black_flash': { k: flash, livre: 17 }, 'itadori.teia': { k: teia, livre: 29 }, 'itadori.cortes': { k: cortes, livre: 13 },
  'itadori.clivar_carga': { k: clivarCarga, pernas: true }, 'itadori.clivar_corre': { k: clivarCorre }, 'itadori.clivar': { k: clivar, livre: 16 },
  'itadori.sangue_carga': { k: carga, pernas: true }, 'itadori.sangue_jato': { k: jato, soltar: 26, pernas: true }, 'itadori.alma': { k: alma, livre: 8, pernas: true }, 'itadori.escama': { k: escama, livre: 24 },
};
const c = n => CLIPES['itadori.' + n], T = (...a) => tecnica('itadori', ...a);
const SKILLS = [
  T('punho', 'Punho Divergente', 'Z', [[c('punho'), 0]], [], [[3, 'o punho acende']]),
  T('flash', 'Black Flash', 'Z, 5º soco', [[c('black_flash'), 0]], [[0, 'encosta'], [10, 'estoura']]),
  T('teia', 'Teia de Tesoura', 'X', [[c('teia'), 0]], [[24, 'os cortes sobem']], [[5, 'palma no chão']]),
  T('cortes', 'Cortes', 'C', [[c('cortes'), 0]], [[4, '1º'], [7, '2º'], [10, '3º']]),
  T('clivar', 'Clivar', 'C, segurar', [[c('clivar_carga'), 0], [c('clivar_corre'), 14], [c('clivar'), 19]], [[29, 'a tesoura fecha']], [[14, 'corre'], [19, 'a palma']]),
  T('sangue', 'Sangue Perfurante', 'V, segurar', [[c('sangue_carga'), 0], [c('sangue_jato'), 31, 49]], [[33, 'o jato']], [[31, 'solta a tecla']]),
  T('alma', 'Marca na Alma', 'B', [[c('alma'), 0]], [], [[4, 'a alma aparece']]),
  T('escama', 'Escamas', 'Shift+Z', [[c('escama'), 0]], [], [[7, 'os punhos batem']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
