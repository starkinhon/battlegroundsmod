// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Naruto: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Naruto.java.
// Referências (anime), CLARAS: Rasengan = a palma direita pra cima e a outra mão girando o chakra por cima, a corrida e a
// palma enfiada no peito; Kage Bunshin = os dedos cruzados em cruz na frente do rosto; Uzumaki Naruto Rendan = quatro chutes
// de clones pra cima e o calcanhar vindo do alto; Modo Sábio = sentado de pernas cruzadas, imóvel, as mãos no colo;
// Rasenshuriken = o braço direito pro céu e o arremesso com o corpo todo. Fuuma Shuriken = arremesso de lado, largo (Zabuza).
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, corrida, tecnica } = K;

// ---- Z: Rasengan. A bola fica em cima da palma direita; pronta no 40, corre até 14 ticks, mói 10 e empurra ----
const PALMA = { ...BASE, hip: [0, 9.8, -.6], fr: [-3.8, 0, -5], fl: [3.4, 0, 4.6], cy: -30, lean: 12, hp: 8 };
const gira = (a, o = {}) => maos({ ...PALMA, ...o }, { r: [-6.4, 18, 8.4], l: [-4.6 + 2.4 * Math.cos(a), 25.6, 9.6 + 1.8 * Math.sin(a)] });
const molda = [{ t: 0, ...PARADO }, { t: 3, ...BASE, hip: [0, 10.8, 0], fr: [-3.2, 0, -3], fl: [3, 0, 3], cy: -6, lean: 6, ra: [20, -40], la: [0, -30], hp: 4, ease: 'out' }, { t: 6, nome: 'Palma pra cima', ...gira(0), ease: 'inout' }];
for (let t = 8, i = 1; t <= 36; t += 2, i++) molda.push({ t, nome: t === 14 ? 'A outra mão gira o chakra' : undefined, ...gira(i * 1.57, { hip: [0, 9.8 - .02 * t, -.6 - .02 * t] }), ease: 'linear' });
molda.push({ t: 40, nome: 'Rasengan pronto', ...maos({ ...PALMA, hip: [0, 8.8, -1.4], fr: [-3.8, 0, -7], cy: -24, lean: 22, hp: -14 }, { r: [-7, 18.6, 7] }), la: [-20, -30], ease: 'inout' }, { t: 48, ease: 'linear' }, { t: 56, ...FIM });
const CORRE = { ...maos({ ...BASE, hip: [0, 10.4, 0], fr: [-2.2, 0, -3.4], fl: [2.2, 0, 4], cy: 12, lean: 30, hp: -26 }, { r: [-6.4, 19.4, 12] }), la: [-150, -26] };
const corre = [{ t: 0, ...CORRE, cy: -10, lean: 22 }, ...corrida((q, l) => ({ ...maos({ ...CORRE, hip: [0, 10.6 + .5 * q, 0], cy: 12 + 7 * l, lean: 35 + 2 * q, tilt: 2 * l, hp: -30 }, { r: [-6.4, 19 + .4 * q, 12.4] }), la: [-152 - 8 * l, -18 + 5 * q] }), { nomes: { 0: 'Dispara correndo', 5: 'Passada com a bola na frente' } }), { t: 23, ...FIM }];
const MOI = { ...BASE, hip: [0, 8.8, 2.2], fr: [-3.6, 0, -8.4], fl: [3.4, 0, PASSO(8.8, 2.2)], cy: 40, lean: 24, tilt: -3, ra: [42, -6], xr: 1.12, ...CINTURA, hp: -16 };
const EMPURRA = { ...MOI, hip: [0, 9.2, 3.2], fr: [-3.4, 0, -5], cy: 54, lean: 30, ra: [54, 2], xr: 1.22, la: [-140, -20], le: .3 };
const bate = [{ t: 0, ...CORRE }, { t: 1.6, nome: 'Enfia no peito', ...MOI, ease: 'in' }, ...treme(MOI, 1.6, 8.6, { passo: 1, forca: 1.6, nome: 'A bola mói' }),
  { t: 10, nome: 'RASENGAN!', ...EMPURRA, ease: 'in' }, { t: 12, ...EMPURRA, xr: 1.1, lean: 27, ease: 'out' }, { t: 17, ease: 'linear' }, { t: 27, ...FIM }];

// ---- X: Kage Bunshin (os clones saem no 18) e a troca (o soco pega no 8) ----
const CRUZ = maos({ ...BASE, hip: [0, 10.4, 0], fr: [-4, 0, -1.6], fl: [4, 0, 1.6], lean: 6, re: .4, le: .4, hp: -2 }, { r: [-.8, 21, 8.6], l: [.8, 20, 7.4] });
const clones = [{ t: 0, ...PARADO }, { t: 3, ...BASE, hip: [0, 10.8, 0], fr: [-3.4, 0, -1], fl: [3.4, 0, 1], lean: 4, ra: [60, -20], la: [-60, -20], hp: 0, ease: 'out' }, { t: 6, nome: 'Cruza os dedos', ...CRUZ, ease: 'in' }, ...treme(CRUZ, 6, 16, { forca: .5 }),
  { t: 18, nome: 'Kage Bunshin no Jutsu!', ...CRUZ, hip: [0, 9.4, 0], lean: 13, hp: -10, ease: 'in' }, { t: 23, ease: 'linear' }, { t: 31, ...FIM }];
const troca = [{ t: 0, nome: 'Sai da fumaça', ...BASE, hip: [0, 8.6, -2], fr: [-3.4, 0, -7], fl: [3, 0, 4], cy: -40, lean: 16, ra: [120, -20], re: .6, la: [-10, -6], hp: -12 }, { t: 5.4, cy: -48, hip: [0, 8.2, -2.4], ease: 'out' },
  { t: 8, nome: 'Soco pelas costas', ...BASE, hip: [0, 9, 2.4], fr: [-3.4, 0, -7], fl: [3, 0, PASSO(9, 2.4)], cy: 50, lean: 22, tilt: -3, ra: [50, 0], xr: 1.2, ...CINTURA, hp: -12, ease: 'in' }, { t: 10, xr: 1.06, lean: 20, ease: 'out' }, { t: 13, ease: 'linear' }, { t: 22, ...FIM }];

// ---- C: Rendan. Os clones chutam nos ticks 22, 28, 34 e 40; ele pula no 36, o calcanhar pega no 48 e crava no 54 ----
const rendan = [...clones.slice(0, 3), ...treme(CRUZ, 6, 12, { forca: .5 }),
  { t: 18, nome: 'U! ZU! MA! KI!', ...BASE, hip: [0, 9.8, 0], fr: [-3.6, 0, -4], fl: [3.4, 0, 3.6], cy: -8, lean: 14, ra: [30, -40], la: [-30, -40], re: .4, le: .4, hp: -14, ease: 'inout' }, { t: 28, hp: -26, ease: 'linear' },
  { t: 34, nome: 'Se agacha', ...BASE, hip: [0, 8.2, -.6], fr: [-3.6, 0, -4], fl: [3.4, 0, 3.6], lean: 36, ra: [150, -40], la: [-150, -40], hp: -34, ease: 'inout' },
  { t: 37, nome: 'Pula por cima', ...BASE, hip: [0, 12, 0], fr: [-2, -.2, -3], fl: [2, 4, 3], lean: 4, ra: [24, 60], la: [-24, 50], hp: -20, ease: 'out' },
  { t: 41, ...BASE, hip: [0, 11.8, 0], fr: [-2, 9, 8], fl: [2, 6.6, 3], cy: 6, lean: 12, ra: [80, 10], la: [-80, 10], hp: 0, ease: 'inout' },
  { t: 45, nome: 'O calcanhar lá em cima', ...BASE, hip: [0, 11.8, 0], fr: [-1.6, 21.6, 6.4], fl: [2, 1.4, -3], cy: 12, lean: -18, ra: [96, 0], la: [-96, 10], hp: 22, ease: 'inout' }, { t: 46.4, fr: [-1.6, 22, 5.8], ease: 'linear' },
  { t: 48, nome: 'NARUTO RENDAN!', ...BASE, hip: [0, 11.6, 0], fr: [-1.4, 9, 11.4], fl: [2.2, 3, -5.6], cy: 16, lean: 24, ra: [120, 6], la: [-110, 16], hp: 10, ease: 'in' }, { t: 50, fr: [-1.4, 5, 9.6], lean: 30, ease: 'out' },
  { t: 54, nome: 'Crava no chão', fr: [-1.4, 3.4, 8.6], lean: 34, ease: 'linear' }, { t: 58, lean: 24, fr: [-1.8, 3, 5], ease: 'out' }, { t: 65, ...BASE, hip: [0, 11.4, 0], fr: [-3.4, 1.2, 4], fl: [3.4, 1.2, -4], lean: 8, ra: [60, -30], la: [-60, -30], hp: 0, ease: 'inout' },
  { t: 68, nome: 'Aterrissa', ...BASE, hip: [0, 8.8, 0], fr: [-3.4, 0, 4], fl: [3.4, 0, -4], lean: 26, ra: [60, -44], la: [-60, -44], hp: -14, ease: 'in' }, { t: 71, ease: 'linear' }, { t: 80, ...FIM }];
// o clone: a marca sai 5 ticks antes do golpe e ele sobe do chão no 1
const chute = [{ t: 0, ...PARADO }, { t: 2, ...BASE, hip: [0, 8.6, -.6], fr: [-3, 0, -5], fl: [2.6, 0, 1], cy: 26, lean: 20, ra: [60, -40], la: [-60, -30], re: .4, le: .4, hp: -12, ease: 'out' },
  { t: 5, nome: 'O clone chuta pra cima', ...BASE, hip: [0, 11.8, .8], fl: [1.8, .4, -.6], fr: [-1, 20.6, 8], cy: -20, lean: -34, ra: [120, -40], la: [-60, -44], hp: 2, ease: 'in' }, { t: 7, fr: [-1, 21.6, 6.6], lean: -38, ease: 'out' }, { t: 10, ...BASE, hip: [0, 11.6, 0], fr: [-2, 7, 6], fl: [2, 2, 0], lean: 0, ra: [80, -10], la: [-80, -10], ease: 'inout' },
  { t: 14, ...BASE, hip: [0, 8.4, 0], fr: [-3.2, 0, 2.6], fl: [3, 0, -2.8], lean: 20, ra: [60, -50], la: [-60, -50], hp: -30, ease: 'in' }, { t: 22, ...FIM }];
// quem apanha (só corpo de jogador)
const PE = { hip: [0, 11.9, 0], fr: [-2.4, 0, .8], fl: [2.4, 0, -.8] }, alvo = [{ t: 0, ...PARADO, ...PE }, { t: 21.6, ease: 'linear' }];
[22, 28, 34, 40].forEach((t, i) => { const s = i % 2 ? -1 : 1; alvo.push({ t: t + 1, nome: i ? undefined : 'Sobe a cada chute', ...BASE, hip: [0, 11.9, 0], fr: [-2.6, 2.6, -3 + s], fl: [2.6, 3.6, -3 - s], lean: -34, tilt: 10 * s, cy: 16 * s, ra: [70, 30], la: [-70, 30], hp: -46, ease: 'out' }, { t: t + 5, lean: -18, hp: -26, ra: [80, 10], la: [-80, 10], ease: 'inout' }); });
alvo.push({ t: 49, nome: 'O calcanhar acerta', ...BASE, hip: [0, 11.6, -.6], fr: [-2.6, 4, 7], fl: [2.6, 5, 7], lean: 56, ra: [10, 50], la: [-10, 50], hp: 40, ease: 'out' }, { t: 53, ease: 'linear' }, { t: 54.6, ...BASE, hip: [0, 5.4, 0], fr: [-4, 0, 6], fl: [4, 0, 6.6], lean: 48, ra: [70, -40], la: [-70, -40], hp: 40, ease: 'in' }, { t: 62, ease: 'linear' }, { t: 76, ...FIM });

// ---- V: Modo Sábio: senta, medita até o 60, os olhos abrem no 54 ----
const SENTA = maos({ ...BASE, hip: [0, 2.4, -2], fr: [5.6, .8, 7], fl: [-5.6, 2.6, 6.6], lean: 3, hp: 6 }, { r: [-1.4, 7, 5.4], l: [1.4, 7, 5.4] });
const sabio = [{ t: 0, ...PARADO }, { t: 3, ...BASE, hip: [0, 8, -4], fr: [-1, .6, 5], fl: [1, 1.6, 5], lean: 24, ra: [50, -50], la: [-50, -50], hp: 4, ease: 'inout' }, { t: 7, nome: 'Senta', ...SENTA, ease: 'inout' },
  { t: 20, ...SENTA, lean: 1.4, ease: 'inout' }, { t: 33, nome: 'Imóvel, juntando a natureza', ...SENTA, ease: 'inout' }, { t: 46, ...SENTA, lean: 1.4, ease: 'inout' }, { t: 53, ...SENTA, hp: 10, ease: 'inout' }, { t: 55, nome: 'Abre os olhos', ...SENTA, hp: -4, lean: 0, ease: 'out' }, { t: 58, ease: 'linear' },
  { t: 61, ...BASE, hip: [0, 8.8, 0], fr: [-4.4, 1.4, -1.4], fl: [4.4, 1.4, 1.6], lean: 24, ra: [50, -50], la: [-50, -50], hp: -10, ease: 'in' }, { t: 64, nome: 'Modo Sábio', ...BASE, hip: [0, 10.8, 0], fr: [-4.4, 0, -1.4], fl: [4.4, 0, 1.6], lean: -6, ra: [70, -44], la: [-70, -44], xr: 1.06, xl: 1.06, hp: -2, ease: 'out' }, { t: 71, ease: 'linear' }, { t: 81, ...FIM }];

// ---- V no Modo Sábio: Rasenshuriken: cresce em cima da mão e sai no 60 ----
const ALTO = { ...BASE, hip: [0, 10, 0], fr: [-4.6, 0, -2.6], fl: [4.4, 0, 3], cy: -4, lean: -5, ra: [20, 84], xr: 1.1, sr: [0, 1.2, 0], la: [-60, -40], le: .3, hp: -22 };
const shuriken = [{ t: 0, ...PARADO }, { t: 5, ...BASE, hip: [0, 9.4, 0], fr: [-4, 0, -2], fl: [4, 0, 2.4], cy: -14, lean: 14, ra: [30, -20], la: [-20, -30], hp: -4, ease: 'out' }, { t: 12, nome: 'Ergue a palma', ...ALTO, ease: 'inout' }, ...treme(ALTO, 12, 34, { forca: .5 }), ...treme({ ...ALTO, hip: [0, 9.2, 0] }, 34, 52, { forca: 1.2, passo: 1.6, nome: 'O vento grita' }),
  { t: 57, nome: 'Puxa pra trás', ...ALTO, hip: [0, 8.8, -2.4], fr: [-4.4, 0, -6], fl: [3.6, 0, 6], cy: -40, lean: -14, ra: [70, 74], la: [-10, 6], le: 0, hp: -10, ease: 'inout' },
  { t: 60, nome: 'Fuuton: Rasenshuriken!', ...BASE, hip: [0, 9.6, 2.4], fr: [-3.6, 0, -6], fl: [3.6, 0, PASSO(9.6, 2.4)], cy: 46, lean: 28, tilt: -5, ra: [46, 14], xr: 1.2, la: [-130, -30], hp: -20, ease: 'in' }, { t: 63, ra: [20, -30], xr: 1.04, lean: 36, cy: 54, ease: 'out' }, { t: 69, ease: 'linear' }, { t: 80, ...FIM }];

// ---- B: Henge (o clone vira pedra no 6) e Shift+B: Fuuma Shuriken (sai no 6) ----
const henge = [{ t: 0, ...PARADO }, { t: 2.4, nome: 'Selo', ...CRUZ, ease: 'out' }, { t: 4.4, ease: 'linear' }, { t: 6, nome: 'Manda o clone', ...BASE, hip: [0, 9.8, .8], fr: [-3.6, 0, -4.6], fl: [3.4, 0, 5], cy: 24, lean: 14, ra: [26, -8], xr: 1.1, ...CINTURA, hp: -8, ease: 'in' }, { t: 10, ease: 'linear' }, { t: 18, ...FIM }];
const fuuma = [{ t: 0, ...PARADO }, { t: 1.6, nome: 'Selo', ...CRUZ, ease: 'out' }, { t: 4.4, nome: 'Puxa de lado', ...BASE, hip: [0, 8.8, -1.6], fr: [-4, 0, -6], fl: [3.4, 0, 4.6], cy: -58, lean: 16, tilt: 6, ra: [70, -16], xr: 1.06, la: [-6, 4], hp: -6, ease: 'inout' },
  { t: 6, nome: 'Arremessa', ...BASE, hip: [0, 8.8, 2], fr: [-3.8, 0, -7], fl: [3.4, 0, PASSO(8.8, 2)], cy: 40, lean: 22, tilt: -5, ra: [34, 0], xr: 1.18, la: [-120, -16], hp: -12, ease: 'in' }, { t: 8.4, cy: 62, ra: [-20, -10], xr: 1.02, ease: 'out' }, { t: 13, ease: 'linear' }, { t: 22, ...FIM }];
// o clone que sai da fumaça: molda em 4 ou 6 ticks, e daí vem o rasengan_bate
const emboscada = [{ t: 0, nome: 'Sai da fumaça agachado', ...maos({ ...PALMA, hip: [0, 7.8, -2], fr: [-3.8, 0, -7], cy: -30, lean: 24, hp: -14 }, { r: [-6.8, 17.4, 5] }), la: [-20, -10] }, { t: 3, ...gira(1, { hip: [0, 8.2, -1.6], cy: -26, lean: 24, hp: -14 }), ease: 'out' }, { t: 6, ...CORRE, cy: -6, ease: 'inout' }, { t: 12, ease: 'linear' }, { t: 18, ...FIM }];

const CLIPES = {
  'naruto.rasengan_molda': { k: molda, pernas: true }, 'naruto.rasengan_corre': { k: corre }, 'naruto.rasengan_bate': { k: bate, livre: 22 },
  'naruto.clones': { k: clones, livre: 22 }, 'naruto.troca': { k: troca, livre: 13 }, 'naruto.rendan': { k: rendan, livre: 71, mira: false, reto: true }, 'naruto.rendan_clone': { k: chute, mira: false, reto: true }, 'naruto.rendan_alvo': { k: alvo, livre: 62, mira: false, reto: true },
  'naruto.sabio': { k: sabio, livre: 65, mira: false }, 'naruto.rasenshuriken': { k: shuriken, livre: 66 }, 'naruto.henge': { k: henge, livre: 9 }, 'naruto.fuuma': { k: fuuma, livre: 12 }, 'naruto.emboscada': { k: emboscada },
};
const c = n => CLIPES['naruto.' + n], T = (...a) => tecnica('naruto', ...a);
const SKILLS = [
  T('rasengan', 'Rasengan', 'Z', [[c('rasengan_molda'), 0], [c('rasengan_corre'), 40], [c('rasengan_bate'), 49]], [[49, 'encosta'], [59, 'empurra']], [[40, 'corre']]),
  T('clones', 'Kage Bunshin', 'X', [[c('clones'), 0]], [], [[18, 'clone 1'], [20, 'clone 2'], [22, 'clone 3']]),
  T('troca', 'Troca com o clone', 'X de novo', [[c('troca'), 0]], [[8, 'soco']]),
  T('rendan', 'Uzumaki Naruto Rendan', 'C', [[c('rendan'), 0]], [[22, 'U'], [28, 'ZU'], [34, 'MA'], [40, 'KI'], [54, 'calcanhar']], [[36, 'ele pula']]),
  T('sabio', 'Modo Sábio', 'V', [[c('sabio'), 0]], [], [[54, 'olhos'], [60, 'modo ligado']]),
  T('rasenshuriken', 'Rasenshuriken', 'V no Modo Sábio', [[c('rasenshuriken'), 0]], [[78, 'explode']], [[60, 'sai da mão']]),
  T('henge', 'Henge Armadilha', 'B', [[c('henge'), 0]], [], [[6, 'vira pedra']]),
  T('fuuma', 'Fuuma Shuriken', 'Shift+B', [[c('fuuma'), 0]], [], [[6, 'sai da mão']]),
];
const api = { SKILLS, CLIPES, PE: { ...PARADO, ...PE }, ALVO: alvo, CLONE: chute, BATE: bate, EMBOSCADA: emboscada, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
