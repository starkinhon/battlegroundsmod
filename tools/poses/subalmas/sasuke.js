// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Sasuke: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Sasuke.java.
// Referências (anime), CLARAS: Katon Goukakyuu = selo do tigre, o peito cheio pra trás e o sopro com os dedos em anel na boca;
// Chidori = agachado, a outra mão segurando o pulso, o raio perto do chão, a corrida baixa e a mão enfiada no peito; Kirin = o
// braço pro céu e a mão que desce trazendo o dragão; Sharingan = parado, frio, desvia de lado e responde com um chute girando.
// Chidori Senbon: só o gesto de lançar em leque (melhorado de leve). O raio fica na mão direita, como no jogo.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, corrida, tecnica } = K;

// ---- Z: Katon: selo até o 6, puxa o ar até o 12, sopra até o 18 ----
const TIGRE = maos({ ...BASE, hip: [0, 10.4, 0], fr: [-3.4, 0, -3.4], fl: [3.4, 0, 3.4], lean: 6, re: .3, le: .3, hp: -2 }, { r: [-.9, 20, 8.4], l: [.9, 20, 8.4] });
const SOPRA = maos({ ...BASE, hip: [0, 9.6, 1.4], fr: [-3.4, 0, -5], fl: [3.4, 0, 6], cy: 10, lean: 20, re: .5, hp: -12 }, { r: [-1.6, 21.6, 14] });
const katon = [{ t: 0, ...PARADO }, { t: 2, ...maos({ ...TIGRE, lean: 4 }, { r: [-4, 19, 8], l: [4, 19, 8] }), ease: 'out' }, { t: 4, nome: 'Selo do tigre', ...TIGRE, ease: 'in' }, { t: 6, ease: 'linear' },
  { t: 11, nome: 'Enche o peito', ...TIGRE, hip: [0, 10.6, -1.4], lean: -16, ra: [20, 6], la: [-20, 6], re: .6, le: .6, hp: -14, ease: 'inout' },
  { t: 12.6, nome: 'Goukakyuu no Jutsu!', ...SOPRA, la: [-60, -50], ease: 'in' }, ...treme({ ...SOPRA, la: [-60, -50] }, 12.6, 21, { passo: 1.4, forca: .9 }), { t: 31, ...FIM }];

// ---- X: Chidori: segurar carrega até o 50, solta corre baixo, e a mão enfia quando passa pelo alvo ----
const RAIO = maos({ ...BASE, hip: [0, 7.8, -1], fr: [-5, 0, -5.6], fl: [3.8, 0, 5.4], cy: -8, lean: 40, tilt: -6, hp: -30 }, { r: [-8, 8.8, 4.4], l: [-5.6, 12.6, 6] });
const carga = [{ t: 0, ...PARADO }, { t: 3, ...BASE, hip: [0, 9.4, 0], fr: [-4.4, 0, -4], fl: [3.4, 0, 4], cy: -4, lean: 22, ra: [30, -30], la: [10, -40], hp: -12, ease: 'out' }, { t: 7, nome: 'Segura o pulso', ...RAIO, ease: 'inout' }, ...treme(RAIO, 7, 24, { forca: .6 }), ...treme({ ...RAIO, hip: [0, 7.4, -1.4], lean: 43, hp: -34 }, 24, 66, { forca: 1.2, passo: 1.6, nome: 'Os mil pássaros' })];
const BAIXO = { ...BASE, hip: [0, 8.8, 0], fr: [-2.6, 0, -6], fl: [2.6, 0, 5], cy: -20, lean: 46, hp: -40, ra: [46, -56], xr: 1.1, la: [-140, -14] };
const corre = [{ t: 0, ...RAIO }, ...corrida((q, l) => ({ ...BAIXO, cy: BAIXO.cy + 5 * l, lean: BAIXO.lean + 2 * q, tilt: 2 * l, ra: [BAIXO.ra[0], BAIXO.ra[1] + 2 * q], la: [BAIXO.la[0] - 6 * l, BAIXO.la[1] + 4 * q] }), { de: 1.6, h: 9.8, nomes: { 0: 'Dispara rente ao chão', 5: 'A passada baixa' } }), { t: 23, ...FIM }];
const FURA = { ...BASE, hip: [0, 9, 2.4], fr: [-3, 0, -6.4], fl: [3, 0, PASSO(9, 2.4)], cy: 52, lean: 24, tilt: -4, ra: [54, 2], xr: 1.22, la: [-130, -20], hp: -16 };
const fura = [{ t: 0, ...BAIXO }, { t: 1.4, nome: 'A mão atravessa', ...FURA, ease: 'in' }, { t: 6, ...FURA, xr: 1.1, ease: 'out' }, { t: 10, nome: 'Já passou', ...BASE, hip: [0, 8.6, 1], fr: [-4, 0, -6], fl: [3.4, 0, 5.4], cy: 40, lean: 26, ra: [70, -30], la: [-100, -40], hp: -2, ease: 'inout' }, { t: 15, ease: 'linear' }, { t: 24, ...FIM }];

// ---- B: Sharingan ----
const FRIO = { ...BASE, hip: [0, 11, 0], fr: [-3, 0, -2.6], fl: [3, 0, 2.6], cy: 20, lean: 3, ra: [20, -74], la: [-40, -72], hp: 8 };
const leitura = [{ t: 0, ...PARADO }, { t: 4, nome: 'Fecha os olhos', ...FRIO, hp: 18, ease: 'inout' }, { t: 7, ease: 'linear' }, { t: 9, nome: 'Sharingan', ...FRIO, hp: -4, lean: 6, hip: [0, 10.6, 0], ease: 'out' }, { t: 14, ease: 'linear' }, { t: 22, ...FIM }];
const desvio = [{ t: 0, nome: 'O golpe passa', ...BASE, hip: [1.6, 9.6, -1], fr: [-5, 0, 1], fl: [4.6, 0, -2], cy: 56, lean: -10, tilt: -22, ra: [80, -40], la: [-70, -50], hp: 0 }, { t: 4, ...BASE, hip: [1, 9, -1], fr: [-5, 0, 1], fl: [4.6, 0, -2], cy: 40, lean: 10, tilt: -8, ra: [70, -40], la: [-60, -56], hp: -4, ease: 'out' }, { t: 7, ease: 'linear' }, { t: 14, ...FIM }];
const contra = [{ t: 0, nome: 'Aparece atrás', ...BASE, hip: [0, 8.8, 0], fr: [-3, 0, -3.4], fl: [2.4, 0, 1.4], cy: 70, lean: 18, ra: [110, -20], re: .4, la: [-20, -20], le: .4, hp: -8 }, { t: 4, ...BASE, hip: [0, 9.6, 0], yaw: 0, fr: [-6, 4, -7], fl: [2.2, 0, .6], cy: 92, lean: 8, tilt: 12, ra: [90, 0], la: [-10, -10], hp: 0, ease: 'inout' },
  { t: 8, nome: 'Chute girando', ...BASE, hip: [0, 11.6, .8], fr: [-1, 15, 12.6], fl: [2, 0, .6], cy: -30, lean: -20, tilt: 10, ra: [130, -20], la: [-90, -10], hp: 10, ease: 'in' }, { t: 10, fr: [3.6, 14, 11.4], cy: -48, ease: 'out' }, { t: 15, nome: 'Baixa a perna', ...BASE, hip: [0, 9.8, 0], fr: [2.6, 0, 5.6], fl: [2.2, 0, -4], cy: -30, lean: 12, ra: [40, -40], la: [-80, -40], hp: -4, ease: 'inout' }, { t: 24, ...FIM }];

// ---- C: Senbon: as agulhas saem no 10 ----
const PUXA = maos({ ...BASE, hip: [0, 9.6, -1.4], fr: [-3.8, 0, -5.6], fl: [3.4, 0, 4.2], cy: -30, lean: 8, la: [-24, 2], hp: -4 }, { r: [-6, 19, 6.4] });
const senbon = [{ t: 0, ...PARADO }, { t: 4, nome: 'O raio vira agulha', ...PUXA, ease: 'out' }, ...treme(PUXA, 4, 8, { passo: 1.3, forca: .8 }), { t: 10, nome: 'Chidori Senbon', ...BASE, hip: [0, 9.2, 1.8], fr: [-3.8, 0, -6.6], fl: [3.4, 0, PASSO(9.2, 1.8)], cy: 42, lean: 18, ra: [46, 2], xr: 1.18, ...CINTURA, hp: -10, ease: 'in' }, { t: 13, ra: [70, -2], cy: 50, xr: 1.04, ease: 'out' }, { t: 17, ease: 'linear' }, { t: 26, ...FIM }];

// ---- V: Kirin: selo até o 16, chama a tempestade; o dragão cai do 94 ao 100 ----
const CHAMA = { ...BASE, hip: [0, 11.2, 0], fr: [-3.4, 0, -2.6], fl: [3.4, 0, 2.6], cy: 14, lean: -8, ra: [14, 84], xr: 1.14, sr: [0, 1.4, 0], la: [-40, -76], hp: -26 };
const kirin = [{ t: 0, ...PARADO }, { t: 4, nome: 'Selo', ...TIGRE, ease: 'out' }, { t: 8, ...TIGRE, ra: [TIGRE.ra[0], TIGRE.ra[1] - 8], la: [TIGRE.la[0], TIGRE.la[1] + 8], ease: 'inout' }, { t: 12, ...TIGRE, hip: [0, 9.8, 0], lean: 14, ease: 'inout' }, { t: 14, ease: 'linear' },
  { t: 18, nome: 'Chama a tempestade', ...CHAMA, ease: 'in' }, ...treme(CHAMA, 18, 34, { forca: .5 }), { t: 44, ...FIM }];
const desce = [{ t: 0, nome: 'A mão no céu', ...CHAMA }, { t: 3, ...CHAMA, lean: -12, xr: 1.18, ease: 'out' }, { t: 6, nome: 'Suma com o trovão', ...BASE, hip: [0, 9.4, 1.4], fr: [-3.6, 0, -5], fl: [3.4, 0, 5.8], cy: 36, lean: 26, ra: [36, -34], xr: 1.16, la: [-90, -50], hp: -14, ease: 'in' }, { t: 12, ease: 'linear' }, { t: 22, ...FIM }];

const CLIPES = {
  'sasuke.katon': { k: katon, livre: 21 }, 'sasuke.chidori_carga': { k: carga, pernas: true }, 'sasuke.chidori_corre': { k: corre }, 'sasuke.chidori_fura': { k: fura, livre: 12 },
  'sasuke.leitura': { k: leitura, pernas: true }, 'sasuke.desvio': { k: desvio, livre: 6 }, 'sasuke.contra': { k: contra, livre: 14 },
  'sasuke.senbon': { k: senbon, livre: 15 }, 'sasuke.kirin': { k: kirin, livre: 24 }, 'sasuke.kirin_desce': { k: desce, livre: 10 },
};
const c = n => CLIPES['sasuke.' + n], T = (...a) => tecnica('sasuke', ...a);
const SKILLS = [
  T('katon', 'Katon: Goukakyuu', 'Z', [[c('katon'), 0]], [[29, 'explosão']], [[12, 'sopra'], [18, 'a bola voa']]),
  T('chidori', 'Chidori', 'X, segurar', [[c('chidori_carga'), 0], [c('chidori_corre'), 40], [c('chidori_fura'), 47]], [[47, 'atravessa']], [[40, 'solta a tecla']]),
  T('sharingan', 'Sharingan', 'B', [[c('leitura'), 0], [c('desvio'), 26], [c('contra'), 46]], [[54, 'chute']], [[26, 'desvia do 1º golpe'], [46, 'lê o 2º golpe']]),
  T('senbon', 'Chidori Senbon', 'C', [[c('senbon'), 0]], [[14, 'agulhas']], [[10, 'solta']]),
  T('kirin', 'Kirin', 'V', [[c('kirin'), 0], [c('kirin_desce'), 94]], [[100, 'o dragão cai']], [[16, 'tempestade']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
