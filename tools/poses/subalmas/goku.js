// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Goku: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Goku.java.
// Referências (anime), todas CLARAS: Kamehameha = agachado de lado com as mãos em concha no quadril direito, e no disparo a
// base bem aberta, o corpo baixo e os dois punhos juntos; Teletransporte = dois dedos na testa, o cotovelo pro lado;
// Genki Dama = os dois braços abertos pro céu olhando pra cima, e o corpo inteiro caindo atrás da bola no arremesso; Kaioken
// = o corpo esticado na investida, cotovelada, joelhada e chute. Mini Genki Dama: sem pose clara (só melhorada).
// Fora: o B (Kaioken x3/x10/x20) não tem pose porque o Stark pediu assim.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, tecnica } = K;

// ---- Z: Kamehameha ----
const CONCHA = maos({ ...BASE, hip: [-.6, 8.8, -1.6], fr: [-4.2, 0, -8.6], fl: [3.6, 0, 5.8], cy: -62, lean: 16, tilt: 4, hp: -6 }, { r: [-8.6, 11.6, -3.4], l: [-8.2, 13.6, -1.4] });
const HA = maos({ ...BASE, hip: [0, 8.4, -.6], fr: [-4.2, 0, -9.4], fl: [3.8, 0, 7.6], cy: 0, lean: 22, tilt: 0, hp: -20 }, { r: [-1.7, 17.6, 12.6], l: [1.7, 17.6, 12.6] });
const SEGURA = 64; // o feixe mais longo sem clash
const carga = [
  { t: 0, ...PARADO },
  { t: 3, nome: 'Junta as mãos', ...maos({ ...BASE, hip: [0, 10.6, 0], fr: [-3.4, 0, -4.4], fl: [3, 0, 3.6], cy: -8, lean: 8, hp: -4 }, { r: [-1.6, 17, 10.4], l: [1.6, 17, 10.4] }), ease: 'out' },
  { t: 8, nome: 'Ka... me...', ...CONCHA, ease: 'inout' },
  ...treme(CONCHA, 8, 26, { forca: .5 }), ...treme(CONCHA, 26, 68, { forca: 1, nome: 'Ha... me...' })];
const dispara = [
  { t: 0, ...CONCHA }, { t: 1, ...CONCHA, ...maos({ ...HA, cy: -20, hip: [-.2, 8.4, -.8] }, { r: [-4, 15.6, 7.6], l: [-1.4, 16.4, 8.4] }), ease: 'in' },
  { t: 2, nome: 'HA!', ...HA, xr: 1.2, xl: 1.2, ease: 'linear' }, { t: 5, ...HA, hip: [0, 8.2, -1.4], lean: 19, ease: 'out' }, { t: 9, ...HA, ease: 'inout' },
  ...treme(HA, 9, SEGURA, { passo: 2.5, forca: .8, nome: 'Segura o feixe' }),
  { t: SEGURA + 6, nome: 'Baixa os braços', ...BASE, hip: [0, 10.4, 0], fr: [-3.4, 0, -5], fl: [3, 0, 3.6], cy: -4, lean: 10, ra: [14, -48], la: [-14, -48], hp: -4, ease: 'inout' }, { t: SEGURA + 14, ...FIM }];

// ---- X: some e aparece no mesmo tick do aperto; o soco pega no 2. A mão direita ainda está na testa, então quem bate é a esquerda ----
const TESTA = maos({ ...BASE, hip: [0, 10.8, -.6], fr: [-3, 0, -4.6], fl: [3, 0, 4.4], cy: 34, lean: 4, tilt: -2, re: .3, hp: 2 }, { r: [-2.4, 25.2, 5.2] });
const SOCO = { ...BASE, hip: [0, 9, 2.2], fr: [-3.4, 0, -7.4], fl: [3.2, 0, PASSO(9, 2.2)], cy: -48, lean: 20, tilt: 3, la: [-48, 1], ra: [120, -30], re: .5, hp: -12 };

// ---- C: cinco aparições, nos ticks 1, 7, 13, 19 e 27; os golpes pegam em 4, 10, 16, 22 e o chute em 30 ----
const VEM = { ...BASE, hip: [0, 9.4, -2.6], fr: [-3, .6, -11], fl: [3, 2.4, 3.4], lean: 44, hp: -36 };
const rush = [
  { t: 0, ...PARADO },
  { t: 1.4, nome: 'Investe', ...VEM, cy: -34, ra: [120, -20], re: .5, la: [-20, -6], ease: 'out' }, { t: 2.8, cy: -40, ease: 'linear' },
  { t: 4, nome: 'Direto no estômago', ...BASE, hip: [0, 9, 2.4], fr: [-3.2, 0, -7.2], fl: [3, 0, PASSO(9, 2.4)], cy: 50, lean: 28, tilt: -3, ra: [50, -10], xr: 1.18, ...CINTURA, hp: -18, ease: 'in' }, { t: 6, xr: 1.06, lean: 26, ease: 'out' },
  { t: 7.6, ...BASE, hip: [0, 10, -1.2], fr: [-3, 0, -4.6], fl: [3, 0, 4], cy: 44, lean: 8, tilt: 5, la: [-110, 6], le: .7, ra: [40, -40], re: .4, hp: -4, ease: 'out' }, { t: 8.8, cy: 48, ease: 'linear' },
  { t: 10, nome: 'Cotovelada', ...BASE, hip: [.6, 9.6, 3.6], fr: [-3, 0, -5], fl: [3, 0, 8.8], cy: -58, lean: 14, tilt: -8, la: [44, 14], le: 1, sl: [1.4, .4, 1.4], ra: [96, -44], re: .6, hp: -6, ease: 'in' }, { t: 12, cy: -54, ease: 'out' },
  { t: 13.6, ...BASE, hip: [0, 10.4, -1.4], fr: [-2.8, 0, -5], fl: [2.6, 0, 3], cy: -16, lean: 16, ra: [16, 26], la: [-16, 26], hp: -12, ease: 'out' }, { t: 14.8, hip: [0, 10, -1.4], ease: 'linear' },
  { t: 16, nome: 'Joelhada nas costas', ...BASE, hip: [0, 11.8, 4.4], fr: [-1.4, 5.8, 3.4], fl: [2.4, 0, 2], cy: 14, lean: -14, tilt: -3, ra: [24, -34], la: [-24, -34], re: .3, le: .3, hp: 8, ease: 'in' }, { t: 18, lean: -16, ease: 'out' },
  { t: 19.6, ...BASE, hip: [0, 8.2, -.6], fr: [-3.4, 0, -5.2], fl: [3.2, 0, 5.2], cy: -40, lean: 26, tilt: 6, ra: [104, -66], re: .2, la: [-24, -20], le: .4, hp: -22, ease: 'out' }, { t: 20.8, cy: -44, hip: [0, 7.9, -.6], ease: 'linear' },
  { t: 22, nome: 'Gancho', ...BASE, hip: [0, 11.7, 2.8], fr: [-2.6, 1.4, -2.4], fl: [2.8, 0, 3.8], cy: 44, lean: -8, tilt: -6, ra: [24, 64], xr: 1.18, sr: [0, 1.4, 0], la: [-100, -56], le: .5, hp: -16, ease: 'in' }, { t: 25, ra: [16, 74], xr: 1.04, lean: -11, ease: 'out' },
  { t: 27.4, nome: 'Junta a perna', ...BASE, hip: [0, 11.5, -.6], fl: [1.6, 0, -.6], fr: [-3.4, 6.4, -5], cy: 34, lean: 4, tilt: 5, ra: [70, -40], re: .4, la: [-60, 0], le: .5, hp: 0, ease: 'out' }, { t: 28.8, fr: [-3.6, 7, -6], cy: 40, ease: 'linear' },
  { t: 30, nome: 'Chute', ...BASE, hip: [0, 11.8, 1.6], fl: [1.4, 0, -.6], fr: [-.6, 15.6, 12.2], cy: -36, lean: -26, tilt: -4, ra: [120, -30], la: [-16, -20], hp: 18, ease: 'in' }, { t: 31.2, fr: [-.6, 16.4, 11.8], lean: -29, ease: 'out' }, { t: 34, lean: -27, ease: 'linear' },
  { t: 39, nome: 'Baixa a guarda', ...BASE, hip: [0, 10.8, .4], fr: [-3, 0, 3.4], fl: [2.6, 0, -4], cy: -14, lean: 8, ra: [30, -30], la: [-30, -20], re: .4, le: .4, hp: -4, ease: 'inout' }, { t: 48, ...FIM }];
// quem apanha (só corpo de jogador): Goku fica rodando em volta, então o corpo dobra pra frente e pros lados sem sair do lugar
const PE = { hip: [0, 11.9, 0], fr: [-2.4, 0, .8], fl: [2.4, 0, -.8] };
const alvo = [
  { t: 0, ...PARADO, ...PE }, { t: 3.8, ease: 'linear' },
  { t: 5, nome: 'Dobra', ...BASE, hip: [0, 10.6, -1.8], fr: [-2.4, 0, 1.4], fl: [2.4, 0, -.6], lean: 46, ra: [10, -16], la: [-10, -16], hp: 14, ease: 'out' }, { t: 9.8, lean: 38, ease: 'linear' },
  { t: 11, ...BASE, hip: [1.4, 10.8, -.6], fr: [-2.4, 0, 1.4], fl: [3.4, 0, -1.6], lean: 8, tilt: -26, cy: 34, ra: [70, 6], la: [-60, -40], hp: -6, ease: 'out' }, { t: 15.8, tilt: -20, ease: 'linear' },
  { t: 17, ...BASE, hip: [0, 10.8, 1.8], fr: [-2.4, 0, 2.4], fl: [2.8, 0, -1.6], lean: -28, ra: [84, 0], la: [-84, 0], hp: -26, ease: 'out' }, { t: 21.8, lean: -20, ease: 'linear' },
  { t: 23, ...BASE, hip: [0, 11.9, -.6], fr: [-2.4, .8, 1.6], fl: [2.6, 1.6, -1], lean: -20, ra: [60, 30], la: [-60, 30], hp: -44, ease: 'out' }, { t: 29.8, lean: -12, hp: -30, ease: 'linear' },
  { t: 31, ...BASE, hip: [0, 10.8, -2], fr: [-2.6, 2, 5], fl: [2.6, 3, 5], lean: 40, ra: [14, 4], la: [-14, 4], hp: 20, ease: 'out' }, { t: 34, ease: 'linear' },
  { t: 40, ...BASE, hip: [0, 10, -1], fr: [-3, 5, 7], fl: [3, 4, 7], lean: -30, ra: [50, 50], la: [-50, 50], hp: -24, ease: 'inout' }, { t: 50, ...FIM }];

// ---- V: Genki Dama (ele flutua 10 blocos acima do chão, os pés soltos) ----
const CEU = { ...BASE, hip: [0, 12, 0], fr: [-2.2, 1, -2.4], fl: [2.2, 2.6, -1.2], lean: -8, ra: [62, 68], la: [-62, 68], xr: 1.08, xl: 1.08, hp: -32 };
const respira = (de, ate) => { const l = [], n = 4; for (let i = 1; i <= n; i++) { const d = i % 2; l.push({ t: +(de + (ate - de) * i / n).toFixed(1), ...CEU, lean: CEU.lean - 2 * d, ra: [62, 68 - 3 * d], la: [-62, 68 - 3 * d], fr: [-2.2, 1 + .5 * d, -2.4 - .5 * d], fl: [2.2, 2.6 - .5 * d, -1.2], ease: 'inout' }); } return l; };
const genki = [
  { t: 0, ...PARADO }, { t: 5, nome: 'Sobe', ...BASE, hip: [0, 11.8, 0], fr: [-2.4, .6, -2.6], fl: [2.4, 2, -.6], lean: 8, ra: [30, -40], la: [-30, -40], hp: 2, ease: 'out' },
  { t: 14, nome: 'Me deem sua energia', ...CEU, ease: 'inout' }, ...respira(14, 110)];
const CAI = { ...BASE, hip: [0, 11.4, 2.4], fr: [-2.8, 2.4, -7], fl: [2.8, 1.2, -4.6], lean: 48, ra: [8, 6], la: [-8, 6], xr: 1.16, xl: 1.16, hp: -34 };
const lanca = [
  { t: 0, ...CEU }, { t: 2, nome: 'Puxa', ...CEU, hip: [0, 12, -1.6], lean: -20, ra: [60, 80], la: [-60, 80], fr: [-2.4, 1.6, 1.6], fl: [2.4, 3, 2.6], hp: -34, ease: 'out' },
  { t: 5, nome: 'Joga o corpo inteiro', ...CAI, ease: 'in' }, { t: 7, lean: 52, ra: [8, -2], la: [-8, -2], ease: 'out' }, { t: 14, lean: 46, xr: 1.04, xl: 1.04, ease: 'inout' },
  { t: 22, nome: 'Fica olhando', ...BASE, hip: [0, 11.8, .6], fr: [-2.4, .6, -2], fl: [2.4, 1.4, -.6], lean: 12, ra: [26, -40], la: [-26, -40], hp: -10, ease: 'inout' }, { t: 30, ...FIM }];

// ---- Shift+V: Mini Genki Dama. A palma direita fica embaixo da bola, a esquerda firma o pulso ----
const PALMA = maos({ ...BASE, hip: [0, 9.6, -.8], fr: [-4, 0, -6], fl: [3.6, 0, 5], cy: -14, lean: 10, hp: -6 }, { r: [-6.4, 17, 7.6], l: [-3, 15, 7.4] });
const MINI = { ...BASE, hip: [0, 8.8, 2], fr: [-3.6, 0, -7.6], fl: [3.4, 0, PASSO(8.8, 2)], cy: 44, lean: 22, tilt: -3, ra: [44, 4], xr: 1.16, ...CINTURA, hp: -14 };
const mini = [
  { t: 0, ...PARADO }, { t: 3.4, nome: 'Chama a energia do chão', ...BASE, hip: [0, 9, -.6], fr: [-4, 0, -6], fl: [3.6, 0, 5], cy: -20, lean: 22, ra: [30, -62], la: [-10, -40], le: .3, hp: -10, ease: 'out' },
  { t: 8, nome: 'Bola na palma', ...PALMA, ease: 'inout' }, ...treme(PALMA, 8, 112, { passo: 3, forca: .8 })];
const miniLanca = [
  { t: 0, ...PALMA }, { t: 1.2, ...PALMA, cy: -34, lean: 6, hip: [0, 9.4, -1.6], ra: [84, 6], re: .3, xr: 1, la: [-10, -10], ease: 'out' }, { t: 3, nome: 'Arremessa', ...MINI, ease: 'in' }, { t: 5, xr: 1.04, lean: 20, ease: 'out' }, { t: 10, ease: 'linear' },
  { t: 20, ...FIM }];

const CLIPES = {
  'goku.kame_carga': { k: carga }, 'goku.kame': { k: dispara, soltar: SEGURA },
  'goku.teletransporte': { livre: 10, k: [{ t: 0, nome: 'Dois dedos na testa', ...TESTA }, { t: .8, ...TESTA, ease: 'linear' }, { t: 2, nome: 'Já estava atrás', ...SOCO, xl: 1.2, ease: 'in' }, { t: 3.4, ...SOCO, xl: 1.06, lean: 18, ease: 'out' }, { t: 7, ease: 'linear' }, { t: 8, hip: [0, 8.8, 2.6], xl: 1.14, lean: 21, ease: 'out' }, { t: 11, xl: 1, ease: 'inout' }, { t: 20, ...FIM }] },
  'goku.rush': { livre: 37, reto: true, mira: false, k: rush }, 'goku.rush_alvo': { livre: 40, reto: true, mira: false, k: alvo },
  'goku.genki': { segura: 116, mira: false, reto: true, k: genki }, 'goku.genki_segura': { segura: 116, mira: false, reto: true, k: [{ t: 0, ...CEU }, ...respira(0, 110)] }, 'goku.genki_lanca': { k: lanca, livre: 14 },
  'goku.mini': { k: mini }, 'goku.mini_lanca': { k: miniLanca, livre: 10 },
};
const c = n => CLIPES['goku.' + n], T = (...a) => tecnica('goku', ...a);
const SKILLS = [
  T('kamehameha', 'Kamehameha', 'Z, segurar', [[c('kame_carga'), 0], [c('kame'), 40, 80]], [[42, 'o feixe chega'], [80, 'explosão']], [[40, 'solta a tecla']]),
  T('teletransporte', 'Teletransporte', 'X', [[c('teletransporte'), 0]], [[2, 'soco']], [[0, 'some e aparece'], [6, 'o alvo voa']]),
  T('rush', 'Kaioken Rush', 'C', [[c('rush'), 0]], [[4, 'soco'], [10, 'cotovelo'], [16, 'joelho'], [22, 'gancho'], [30, 'chute']]),
  T('genki', 'Genki Dama', 'V, segurar', [[c('genki'), 0], [c('genki_lanca'), 70]], [[108, 'explosão']], [[70, 'solta a tecla']]),
  T('mini', 'Mini Genki Dama', 'Shift+V, segurar', [[c('mini'), 0], [c('mini_lanca'), 44]], [[56, 'a bola chega']], [[44, 'solta a tecla']]),
];
const api = { SKILLS, CLIPES, PE: { ...PARADO, ...PE }, ALVO: alvo, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
