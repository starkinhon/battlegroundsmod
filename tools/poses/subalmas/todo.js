// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Todo: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks são os de Todo.java.
// Referências (anime e mangá), CLARAS: Boogie Woogie = uma palma só, na frente do peito ou do lado do rosto, dedos pra cima,
// cotovelos abertos e o queixo erguido; Black Flash garantido = a cena do anime, quadro a quadro (notas no clipe). O resto é o jeito dele: enorme, base larga, tudo
// exagerado. Bloco Bala, Quebra-Chão e a pedra: sem pose clara no mangá (melhorados em cima da prévia aprovada).
// A palma troca no próprio tick 0, por isso o clipe já começa com as mãos batidas.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, corrida, depois, tecnica } = K;

// ---- a palma ----
const JUNTAS = maos({ ...BASE, hip: [0, 10.8, 0], fr: [-4.6, 0, -2.6], fl: [4.4, 0, 2.6], cy: 6, lean: -6, re: .9, le: .9, hp: -14 }, { r: [-.9, 21, 8.2], l: [.9, 21, 8.2] });
const palma = [{ t: 0, nome: 'Boogie Woogie', ...JUNTAS }, { t: 1.4, ...maos({ ...JUNTAS, hip: [0, 10.4, 0] }, { r: [-2, 21, 8], l: [2, 21, 8] }), ease: 'out' }, { t: 3, ...JUNTAS, ease: 'inout' }, { t: 7, nome: 'Queixo erguido', ...JUNTAS, lean: -10, hp: -20, ease: 'inout' }, { t: 16, ...FIM }];
// ---- os saltos: sobe e fica no ar até o servidor mandar o soco (3 ticks antes de bater) ----
const ALTO = { ...BASE, hip: [0, 14, 0], fr: [-3.6, 5, -8], fl: [4, 7, 4.4], cy: -30, lean: -12, ra: [40, 104], xr: 1.08, la: [-34, 4], hp: 12 };
const salto = [{ t: 0, nome: 'Agacha', ...BASE, hip: [0, 7.6, 0], fr: [-4.6, 0, -3.6], fl: [4.4, 0, 3.6], lean: 34, ra: [70, -60], la: [-70, -60], hp: -14 }, { t: 2.6, nome: 'Salta', ...BASE, hip: [0, 13.4, 0], fr: [-3.4, 1.6, -7], fl: [3.8, 4, 2], cy: -14, lean: 4, ra: [40, 40], la: [-40, 10], hp: -8, ease: 'out' }, { t: 5, nome: 'O punho no alto', ...ALTO, ease: 'inout' }, { t: 15, ...ALTO, cy: -36, lean: -16, ease: 'linear' }, { t: 24, ...FIM }];
const CHAO = maos({ ...BASE, hip: [0, 6.2, -1], fr: [-5, 0, -7], fl: [4.8, 0, 5], cy: 34, lean: 52, tilt: -4, la: [-110, 20], hp: -26 }, { r: [-2, 2, 12.6] });
const soco = [{ t: 0, ...ALTO, cy: -38, lean: -18 }, { t: 1.4, ...ALTO, cy: -10, lean: 14, ra: [30, 70], ease: 'inout' }, { t: 3, nome: 'Quebra-Chão', ...CHAO, ease: 'in' }, { t: 5, ...CHAO, hip: [0, 5.8, -1], lean: 55, ease: 'out' }, { t: 9, ease: 'linear' }, { t: 14, nome: 'Levanta', ...BASE, hip: [0, 9.6, 0], fr: [-4.8, 0, -4.6], fl: [4.6, 0, 4], cy: 12, lean: 18, ra: [50, -50], la: [-60, -40], hp: -12, ease: 'inout' }, { t: 22, ...FIM }];
// ---- pedra: corre até ela em 7, palma no 9 (troca) e soco no 12 ----
const CORRE = { ...BASE, cy: -12, lean: 34, ra: [80, -44], re: .6, la: [-80, -44], le: .6, hp: -28 };
const pedraCorre = [{ t: 0, ...PARADO }, ...corrida((q, l) => ({ ...CORRE, cy: CORRE.cy - 16 * l, lean: CORRE.lean + 3 * q, ra: [CORRE.ra[0] - 30 * l, CORRE.ra[1] + 20 * l], la: [CORRE.la[0] - 30 * l, CORRE.la[1] - 20 * l] }), { de: 1, ate: 12, passada: 5.5, h: 10.6, abre: 3.4, nomes: { 0: 'Dispara', 5: 'Corre pesado' } }), { t: 20, ...FIM }];
const SOCAO = { ...BASE, hip: [0, 9.9, 2.4], fr: [-4.2, 0, -5.4], fl: [4.2, 0, PASSO(9.9, 2.4)], cy: 52, lean: 24, tilt: -4, ra: [54, 0], xr: 1.2, ...CINTURA, hp: -16 };
const RECUA = { ...BASE, hip: [0, 9.6, -1.6], fr: [-4.8, 0, -5.4], fl: [4.2, 0, 5], cy: -46, lean: 2, ra: [142, -34], re: .7, la: [-40, -6], hp: -4 };
const pedraBate = [{ t: 0, ...CORRE, hip: [0, 9.8, 0], fr: [-4.6, 0, -4], fl: [4.4, 0, 5] }, { t: 1, nome: 'Abre os braços', ...BASE, hip: [0, 10.4, 0], fr: [-4.6, 0, -4], fl: [4.4, 0, 5], lean: 2, ra: [60, 0], la: [-60, 0], hp: -8, ease: 'out' }, { t: 2, nome: 'Palma: trocou', ...JUNTAS, fr: [-4.6, 0, -4], fl: [4.4, 0, 5], ease: 'in' }, { t: 2.8, ease: 'linear' },
  { t: 4, nome: 'Puxa o soco', ...RECUA, ease: 'inout' }, { t: 5, nome: 'Soco no trocado', ...SOCAO, ease: 'in' }, { t: 6.6, cy: 58, xr: 1.06, ease: 'out' }, { t: 11, ease: 'linear' }, { t: 21, ...FIM }];
// ---- Black Flash com a pedra: arranca do chão e joga pro alto no 6 ----
const PEGA = maos({ ...BASE, hip: [0, 6.6, -1], fr: [-5, 0, -2.6], fl: [5, 0, 2.6], lean: 58, hp: 4 }, { r: [-5, 3, 12], l: [5, 3, 12] });
const arranca = [{ t: 0, ...PARADO }, { t: 2, nome: 'Agarra a pedra', ...PEGA, ease: 'out' }, { t: 4, nome: 'Arranca', ...PEGA, hip: [0, 8, -2.6], lean: 40, hp: 10, ease: 'inout' }, { t: 6, nome: 'Joga pro alto', ...BASE, hip: [0, 12, 0], fr: [-4.6, 0, -2.4], fl: [4.6, 0, 2.4], lean: -16, ra: [16, 84], la: [-16, 84], xr: 1.16, xl: 1.16, hp: -34, ease: 'in' }, { t: 8, xr: 1.02, xl: 1.02, ease: 'out' }, { t: 13, nome: 'Olha ela subir', ease: 'linear' }, { t: 22, ...FIM }];
// a palma, a armada no 4 e o gancho quando o alvo cai; ele fica até o contato (o servidor para o tempo por cima)
const MOLA = { ...BASE, hip: [0, 7, -.6], fr: [-5, 0, -4], fl: [4.6, 0, 3.6], cy: -46, lean: 30, ra: [104, -62], re: .4, la: [-36, 24], hp: -44 };
const mola = [{ t: 0, ...JUNTAS }, { t: 3, nome: 'Encolhe embaixo', ...MOLA, ease: 'inout' }, ...treme(MOLA, 3, 24, { passo: 1.4, forca: 1 }), { t: 32, ...FIM }];
const GANCHO = { ...BASE, hip: [0, 12.8, .6], fr: [-3.4, 1, -4.6], fl: [3.8, 7, 5.4], cy: 40, lean: -12, tilt: 8, ra: [20, 82], xr: 1.22, sr: [0, 1.6, 0], la: [-120, -40], hp: -44 };
const gancho = [{ t: 0, ...MOLA }, { t: 2.4, nome: 'Gancho pro céu', ...GANCHO, ease: 'in' }, { t: 5, xr: 1.1, ease: 'out' }, { t: 14, nome: 'Black Flash!', ease: 'linear' }, { t: 22, nome: 'Cai de pé', ...BASE, hip: [0, 8.6, 0], fr: [-4.8, 0, -3], fl: [4.6, 0, 3], cy: 10, lean: 22, ra: [40, -50], la: [-50, -40], hp: -12, ease: 'inout' }, { t: 31, ...FIM }];
// ---- Bloco Bala: chute no 3, a palma vem na troca e o soco voando 2 depois ----
const chute = [{ t: 0, ...BASE, hip: [0, 10.2, 0], fr: [-3.4, 1, -6], fl: [2.6, 0, 1.6], cy: 30, lean: 4, ra: [80, -30], la: [-40, -30], hp: -6 }, { t: 1.4, nome: 'Arma o chute', ...BASE, hip: [0, 10.6, -.4], fr: [-3.8, 5, -9], fl: [2.4, 0, 1.6], cy: 46, lean: 10, ra: [100, -20], la: [-10, -10], hp: -8, ease: 'out' },
  { t: 3, nome: 'Bloco Bala', ...BASE, hip: [0, 11.4, 1], fr: [-1.6, 9, 12.4], fl: [2.2, 0, 1.4], cy: -34, lean: -20, ra: [70, 10], la: [-100, -6], hp: 2, ease: 'in' }, { t: 5, fr: [-.8, 13, 11.6], cy: -40, lean: -24, ease: 'out' }, { t: 9, nome: 'Baixa a perna', ...BASE, hip: [0, 9.8, .4], fr: [-3.8, 0, 5], fl: [4, 0, -4.4], cy: -20, lean: 12, ra: [50, -40], la: [-60, -40], hp: -14, ease: 'inout' }, { t: 13, ease: 'linear' }, { t: 22, ...FIM }];
const VOA = { ...BASE, hip: [0, 13, 0], fr: [-3, 5, -10], fl: [3.4, 7, -6], cy: -40, lean: 40, ra: [120, 6], re: .5, la: [-44, 10], hp: -34 };
const voador = [{ t: 0, ...JUNTAS, hip: [0, 13, 0], fr: [-3.4, 3, -5], fl: [3.6, 5, 1] }, { t: 2.4, nome: 'Voa com o punho armado', ...VOA, ease: 'inout' }, { t: 3.4, ease: 'linear' }, { t: 5, nome: 'Soco voando', ...VOA, cy: 50, lean: 46, ra: [54, 22], xr: 1.2, re: 0, ...CINTURA, ease: 'in' }, { t: 12, ease: 'linear' }, { t: 21, ...FIM }];
// ---- Shift+V: garantido, a cena do anime (s2 ep. 20, "Plus Ultra"): ele NÃO corre. Solta do chão na luz, com um braço caído
// e a cabeça baixa; abre os dois braços pra trás e voa assim, parado na pose, erguendo o rosto; o soco sai com o ombro na
// frente do queixo e o corpo inteiro no ar. O servidor: carrega 8, voa com a mira e o contato segura 14.
const LUZ = { ...BASE, hip: [0, 14.6, 0], fr: [-1.7, 5.4, -4.6], fl: [1.9, 2.8, .6], cy: 16, lean: 6, tilt: 5, ra: [104, -20], la: [-46, -50], hp: 20, hy: 14, hr: -8 };
const carga = [{ t: 0, ...PARADO }, { t: 1.4, ...BASE, hip: [0, 10.6, 0], fr: [-2.6, 0, -1], fl: [2.6, 0, .8], lean: 12, ra: [50, -62], la: [-50, -62], hp: 22, ease: 'out' }, { t: 4.2, nome: 'Solta do chão', ...LUZ, ease: 'inout' }, { t: 8, ...LUZ, hip: [0, 15.2, 0], cy: 19, lean: 4, la: [-49, -46], ease: 'linear' }, { t: 12, ...LUZ, hip: [0, 15.4, 0], cy: 20, lean: 4, ease: 'linear' }, { t: 20, ...FIM }];
const ASAS = { ...BASE, hip: [0, 13.6, -2], fr: [-1.7, 5, -10.4], fl: [1.7, 3.4, -10.8], lean: 28, ra: [98, -36], xr: 1.08, la: [-98, -36], xl: 1.08, sr: [-.5, .5, 0], sl: [.5, .5, 0], hp: 28 };
const VOO = { ...ASAS, lean: 33, ra: [102, -28], la: [-102, -28], hp: -10 };
const rush = [{ t: 0, ...LUZ, hip: [0, 15.2, 0], cy: 19, lean: 4 }, { t: 2, nome: 'Abre os braços', ...ASAS, ease: 'out' }, { t: 3.6, ...ASAS, lean: 30, ease: 'linear' }, { t: 6.4, nome: 'Ergue o rosto', ...VOO, ease: 'inout' }, { t: 34, ...VOO, lean: 38, ra: [106, -24], la: [-106, -24], hp: -14, ease: 'linear' }, { t: 42, ...FIM }];
const MERGULHO = { ...BASE, hip: [0, 15.4, .4], fr: [-2.2, 7.6, -8.4], fl: [2.4, 11, -6.8], cy: 58, lean: 42, tilt: -8, ra: [57, -10], xr: 1.16, sr: [0, .8, 1.4], la: [-96, -8], le: .4, hp: 4 };
const flash = [{ t: 0, nome: 'O punho encosta', ...MERGULHO, cy: 50, xr: 1.06 }, { t: 1.4, ...MERGULHO, ease: 'out' }, ...treme(MERGULHO, 1.4, 12.8, { passo: 1.1, forca: .9 }), { t: 14.4, nome: 'Black Flash!', ...MERGULHO, hip: [0, 15, 1.4], cy: 70, lean: 46, ra: [70, -12], xr: 1.26, la: [-110, -4], hp: -2, ease: 'in' }, { t: 18, xr: 1.12, ease: 'out' }, { t: 21, ease: 'linear' }, { t: 26, nome: 'Cai de pé', ...BASE, hip: [0, 8.8, 0], fr: [-4.8, 0, -4], fl: [4.6, 0, 3.4], cy: 16, lean: 24, ra: [44, -50], la: [-56, -40], hp: -12, ease: 'inout' }, { t: 34, ...FIM }];

const CLIPES = {
  'todo.palma': { k: palma, livre: 4, pernas: true }, 'todo.salto': { k: salto }, 'todo.soco_chao': { k: soco, livre: 11 }, 'todo.pedra_corre': { k: pedraCorre }, 'todo.pedra_bate': { k: pedraBate, livre: 12 },
  'todo.arranca': { k: arranca, livre: 10 }, 'todo.mola': { k: mola }, 'todo.gancho': { k: gancho, livre: 16 }, 'todo.chute': { k: chute, livre: 10 }, 'todo.voador': { k: voador, livre: 13 },
  'todo.carga': { k: carga }, 'todo.rush': { k: rush }, 'todo.black_flash': { k: flash, livre: 21 },
};
const c = n => CLIPES['todo.' + n], T = (...a) => tecnica('todo', ...a);
const SKILLS = [
  T('palma', 'Boogie Woogie', 'Z, C e B', [[c('palma'), 0]], [], [[0, 'palma e troca']]),
  T('quebra', 'Quebra-Chão', 'X', [[c('salto'), 0], [c('soco_chao'), 5]], [[8, 'soco no chão']]),
  T('pedra', 'Soco na Pedra', 'C na pedra', [[c('pedra_corre'), 0], [c('pedra_bate'), 7]], [[12, 'soco']], [[9, 'palma: o alvo vira a pedra']]),
  T('bala', 'Bloco Bala', 'X na pedra', [[c('chute'), 0], [c('palma'), 11], [c('voador'), 13]], [[18, 'soco voando']], [[3, 'chute'], [11, 'palma: ele vira a pedra']]),
  T('ult', 'Black Flash', 'V e V', [[c('arranca'), 0], [c('palma'), 30], [c('mola'), 34], [c('gancho'), 40]], [[45, 'gancho'], [57, 'estoura']], [[6, 'a pedra sobe'], [30, 'palma: a pedra vira o alvo']]),
  T('garantido', 'Black Flash garantido', 'Shift+V', [[c('carga'), 0], [c('rush'), 8], [c('black_flash'), 24]], [[24, 'encosta'], [38, 'estoura']], [[8, 'dispara']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
