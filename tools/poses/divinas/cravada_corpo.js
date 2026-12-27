// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Cravada: as poses dos dois. O giro inteiro do corpo no ar vem do voo.js; aqui é só o que o corpo faz em cima dele.
// Referências: arremesso de martelo (braços esticados, corpo deitado pra trás de contrapeso, o quadril puxa na frente) e
// ippon seoi nage (o braço preso passa por cima do ombro e o tronco dobra pra frente). Pisada: desenho do Sukuna com o pé
// na cara, o tronco debruçado no joelho e a cabeça olhando pra baixo; ele nunca perde a folga.
(function (root) {
const PARADO = { hip: [0, 11.9, 0], fr: [-2.2, 0, .6], fl: [2.2, 0, -.6], ra: [30, -84], la: [-30, -84], yaw: 0, cy: 0, lean: 0, tilt: 0, hp: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0 };
const ANTES = [
  { t: 0, hip: [0, 9.2, 0], fr: [-2.4, 0, -5], fl: [2.6, 0, 5], yaw: -10, cy: -34, lean: 26, tilt: 8, ra: [40, -78], re: .5, la: [-20, -20], le: .3, hp: -14 },
  { t: 1, nome: 'Gancho correndo', hip: [0, 12, 1], fr: [-2.2, 0, -3], fl: [2, 0, 3], yaw: 6, cy: 28, lean: -8, tilt: -4, ra: [22, 78], re: 0, xr: 1.12, la: [-44, -62], le: 0, hp: -22, ease: 'in' },
  { t: 2.4, xr: 1, fr: [-2, 1.6, -5.6], fl: [2, .6, 1.4], ra: [20, 84], ease: 'out' },
  { t: 7, nome: 'Sobe junto', fr: [-2, 1.4, -4.4], fl: [2, 5.4, 6.6], cy: 20, lean: -4, ra: [24, 70], la: [-54, -30], hp: -26, ease: 'inout' },
  { t: 13, fr: [-2, 2.6, -6.6], fl: [2, 6.6, 7.6], cy: -16, lean: 6, ra: [58, 24], la: [-60, 0], hp: -6, ease: 'inout' },
];
// de AGARRA (17) a SOLTA (30): o braço direito é calculado pra segurar o pulso; "la" vale enquanto a esquerda não pega junto
const GIRO = [
  { t: 17, nome: 'Agarra pelo braço', hip: [0, 12, 0], fr: [-2, 2, -5], fl: [2, 5, 7], cy: 18, lean: 14, la: [-64, 14], hp: 0 },
  { t: 19, nome: 'Puxa e arma o giro', fr: [-2.6, 1.4, 5.5], fl: [2.6, 4, -7], cy: -20, lean: 16, la: [-70, 0], hp: 4, ease: 'inout' },
  { t: 22, nome: 'Gira com ele esticado', fr: [-3.4, 1, 5.4], fl: [3, 4.4, -7.6], cy: 0, lean: -12, la: [-60, 0], hp: -6, ease: 'inout' },
  { t: 25, fr: [-3.4, 1.6, -4], fl: [3, 5.4, 6.8], cy: 6, lean: -10, ease: 'inout' },
  { t: 27, nome: 'Puxa por cima do ombro', fr: [-3, 1.4, -5.4], fl: [3, 3, 6.6], cy: 14, lean: -8, la: [-40, 60], hp: 0, ease: 'inout' },
  { t: 30, nome: 'Arremessa no chão', fr: [-3, 3, -8.6], fl: [3, 2.4, -7.2], cy: 0, lean: 40, la: [-50, -50], hp: 10, ease: 'inout' },
];
const PISA = { hip: [0, 12.2, -4.4], fr: [-1.6, 5.6, 4.4], fl: [4.6, 0, -7.4], yaw: 0, cy: 16, lean: 24, tilt: 0, ra: [-4, -52], re: .3, la: [-118, -58], le: .5, xr: 1, xl: 1, hp: 26 };
const DEPOIS = [
  { t: 31.5, lean: 40, ra: [20, -70], la: [-20, -70], xr: 1, xl: 1, fr: [-3, 5, -8.4], fl: [3, 5, -8], hp: 16, ease: 'out' },
  { t: 35, nome: 'Mortal pra descer', fr: [-3, 7.4, 6], fl: [3, 8, 7], lean: 40, ra: [16, -40], la: [-16, -40], hp: 24, ease: 'inout' },
  { t: 40, fr: [-2.4, 5, 7], fl: [3, 2, -4], lean: 14, cy: -10, ra: [66, 4], la: [-66, 4], hp: 26, ease: 'inout' },
  { t: 44.5, nome: 'Levanta o pé', hip: [0, 12, -1], fr: [-1.6, 12.4, 6.4], fl: [3, 1, -5], lean: -8, cy: -16, ra: [80, 20], la: [-80, 24], hp: 34, ease: 'inout' },
  { t: 46.8, fr: [-1.6, 13.4, 6], ease: 'linear' },
  { t: 48, nome: 'Pisa na cara', ...PISA, hip: [0, 11.2, -4], lean: 40, cy: 18, ra: [46, -20], la: [-60, -10], re: 0, le: 0, hp: 32, ease: 'in' }, { t: 51, ease: 'linear' },
  { t: 56, nome: 'Debruça no joelho', ...PISA, ease: 'inout' },
  // parado com o pé na cara enquanto a teia corta: só a cabeça vira devagar, de queixo alto, com desprezo (Stark, 26/12)
  { t: 63, ease: 'linear' }, { t: 74, nome: 'Olha com desprezo', hp: 17, hy: 15, hr: 13, ease: 'inout' }, { t: 97, ease: 'linear' },
  { t: 101, nome: 'O chão explode', hy: 0, hr: 0, hip: [0, 11.4, -1], fr: [-2.6, 0, 3.6], fl: [3.6, 0, -5], lean: 2, cy: 4, ra: [60, -34], la: [-60, -34], hp: -12, ease: 'out' }, { t: 108, hp: -18, lean: 0, ease: 'linear' },
  { t: 118, nome: 'Fica de pé', ...PARADO, hp: -6, ease: 'inout' }, { t: 127, ...PARADO, ease: 'inout' },
];
// ---- quem apanha ----
const PE = { hip: [0, 11.9, 0], fr: [-2.2, 0, .8], fl: [2.2, 0, -.8], ra: [30, -84], la: [-30, -84] };
const MOLE = { hip: [0, 12, 0], fr: [-3.2, 0, .6], fl: [3.2, 0, -.4], ra: [74, -6], la: [-74, -10], lean: 0, tilt: 0, cy: 0, hp: -8, re: 0, le: 0, xr: 1, xl: 1 };
const SEGURA = { ra: [-4, 40], la: [4, 40], re: 0, le: 0 }; // as mãos no tornozelo dele
const pisado = (t, f) => [{ t: t - .3, ease: 'linear' }, { t: t + 1, fr: [-3.6, 2.6 * f, 7 * f], fl: [3.6, 3.4 * f, 8 * f], ra: [60, 30 * f], la: [-60, 26 * f], lean: 18 * f, hp: -14, ease: 'out' }, { t: t + 4.5, ...MOLE, ease: 'inout' }];
const ALVO = [
  { t: 0, ...PE }, { t: 1, ease: 'linear' },
  { t: 2, hip: [0, 12, 0], fr: [-2.6, 1, 4.4], fl: [2.6, 1.4, 5], lean: 14, ra: [30, -20], la: [-30, -20], hp: -40, ease: 'out' },
  { t: 5, fr: [-3, 1, 3], fl: [3, 2, 6], lean: -10, ra: [66, 24], la: [-60, 14], hp: -26, ease: 'inout' },
  { t: 11, fr: [-2.6, 2.4, 6.6], fl: [2.6, .6, -2], lean: -4, ra: [74, 48], la: [-74, 30], hp: -10, ease: 'inout' },
  { t: 17, ra: [6, 84], la: [-70, 30], fr: [-2.6, .6, -2], fl: [2.6, 1.6, 5], tilt: 0, hp: 4, ease: 'inout' },
  { t: 18.4, ra: [0, 90], xr: 1.12, la: [-40, -60], fr: [-3, .4, -4.4], fl: [3, .4, -3], hp: 40, lean: 10, ease: 'out' },
  { t: 20.5, xr: 1.05, la: [-60, 60], fr: [-3, .6, 4.6], fl: [3, .2, 1], hp: -20, lean: -8, ease: 'inout' },
  { t: 24, xr: 1.12, la: [-56, 72], fr: [-3.4, .4, -3], fl: [3.4, .2, 2], hp: -30, lean: -6, ease: 'inout' },
  { t: 27, la: [-70, 40], fr: [-3, .8, -5], fl: [3, .8, -4], hp: -30, lean: -12, ease: 'inout' },
  { t: 30, ra: [4, 86], xr: 1.1, la: [-50, 70], fr: [-3, 1.6, -6], fl: [3, 1, -4], hp: 26, lean: 4, ease: 'inout' },
  { t: 32, xr: 1, ra: [30, 66], la: [-40, 74], fr: [-3, 2, 6], fl: [3, 1.6, 5], hp: 20, lean: 16, ease: 'inout' }, { t: 35.8, ra: [24, 50], la: [-30, 54], ease: 'linear' },
  { t: 37, ra: [76, 20], la: [-76, 16], fr: [-3.4, 3.6, 8.4], fl: [3.4, 4.6, 9], lean: 26, hp: -34, ease: 'out' }, { t: 42, ra: [60, 44], la: [-66, 34], fr: [-3.4, 2, 6], fl: [3.4, 1, 4], lean: 6, hp: 14, ease: 'inout' }, { t: 47, ra: [70, 14], la: [-70, 10], fr: [-3, .4, 2], fl: [3, .6, 3], lean: 0, hp: 0, ease: 'inout' }, { t: 47.8, ease: 'linear' },
  { t: 49, nome: 'pisado', fr: [-3.8, 6, 10], fl: [3.8, 5, 9.4], lean: 30, ra: [50, 44], la: [-50, 44], hp: -14, ease: 'out' }, { t: 53, ...MOLE, ease: 'in' },
  { t: 57, ...MOLE, ...SEGURA, fr: [-3.2, 1.6, 6], ease: 'inout' }, { t: 60, fl: [3.2, 1.8, 6.4], fr: [-3.2, 0, .6], cy: 6, ease: 'inout' },
  ...pisado(62, .7), { t: 71, ...SEGURA, fl: [3.2, 1.8, 6], ease: 'inout' }, { t: 74, fr: [-3.2, 1.4, 5], fl: [3.2, 0, -.4], cy: -5, ease: 'inout' }, ...pisado(76, .85), { t: 86, ra: [40, 0], ease: 'inout' }, ...pisado(90, 1.15),
  { t: 97, ease: 'linear' }, { t: 100, ra: [60, 40], la: [-60, 30], fr: [-3.4, 2, 7], fl: [3.4, 1, -4], lean: 14, hp: -30, ease: 'out' }, { t: 112, ra: [70, 20], la: [-70, 50], fr: [-3, 1, -3], fl: [3, 2, 6], lean: -8, hp: 6, ease: 'inout' }, { t: 127, ...PE, lean: 0, hp: 0, cy: 0, ease: 'inout' },
];
const api = { ANTES, GIRO, DEPOIS, ALVO }; if (typeof module !== 'undefined') module.exports = api; else root.Corpo = api;
})(typeof window !== 'undefined' ? window : globalThis);
