// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Combo de 5 do Jinwoo com as adagas (t em ticks do jogo). O clique 1 cai no tick 16 e os outros emendam nos tempos do
// servidor (Adagas.LAND e NEXT): cortes em 19, 25, 31, 38 + 41, crava em 48 e rasga em 52.
// ra/la = braço [lado, altura]; rr/lr = giro do punho (0 lâmina pra baixo, 90 pra dentro, 180 pra cima).
(function (root) {
const SOLTO = { cy: 0, lean: 0, tilt: 0, ra: [22, -78], re: 0, rr: -34, la: [-22, -78], le: 0, lr: -34 };
const POSES = [
  { t: 0, hip: [0, 12, 0], fr: [-2.4, 0, -1], fl: [2.4, 0, 1], ...SOLTO, hp: 5 },
  { t: 4, hp: 6, ease: 'linear' },
  { t: 6.5, hip: [0, 11.5, -1.2], cy: -10, lean: 8, ra: [54, 14], rr: 10, la: [-64, 14], lr: 0, fr: [-3, 1.5, -6], ease: 'inout' },
  { t: 9, nome: 'Guarda', hip: [0, 9.8, -2], cy: -18, lean: 15, fr: [-3.6, 0, -9], fl: [3, 0, 5], ra: [26, 14], re: .4, rr: 58, la: [-34, -14], le: .3, lr: 74, hp: 2, ease: 'out' },
  { t: 16, hip: [0, 9.6, -2.2], ease: 'linear' },
  { t: 17.7, nome: 'Arma o 1º corte', hip: [0, 9.6, -2.6], cy: -50, lean: 8, ra: [92, 30], re: 0, rr: -20, la: [16, 6], le: .3, lr: 74, ease: 'out' },
  { t: 19, nome: 'Corte 1', foto: 0.8, hip: [0, 11, 7.5], cy: 4, lean: 11, fr: [-3.6, 0, 13], ra: [4, 14], rr: -22, la: [-62, 2], le: 0, lr: 0, ease: 'in' },
  { t: 20.4, hip: [0, 10.8, 9], cy: 44, lean: 12, ra: [-36, 6], rr: -44, la: [-84, 14], lr: -10, ease: 'out' },
  { t: 22.2, cy: 50, ra: [-39, 5], rr: -50, la: [-92, 20], ease: 'linear' },
  { t: 23.7, hip: [0, 10.4, 9.4], cy: 55, ra: [-40, 4], la: [-97, 16], lr: 0, ease: 'linear' },
  { t: 25, nome: 'Corte 2', foto: 0.8, hip: [0, 11.2, 14.5], cy: -4, lean: 10, fl: [3.6, 0, 20], ra: [52, 0], rr: -44, la: [-4, 14], lr: 14, ease: 'in' },
  { t: 26.4, hip: [0, 11, 15.8], cy: -46, lean: 10, ra: [84, -18], rr: -56, la: [30, 26], lr: -30, ease: 'out' },
  { t: 28, cy: -49, ra: [86, -22], la: [32, 27], lr: -40, ease: 'linear' },
  { t: 29, hip: [0, 10.6, 16.6], cy: -26, lean: 20, fr: [-4, 2, 6], fl: [3.6, 2.5, 21], ra: [88, -62], rr: -84, la: [-16, -30], lr: -76, ease: 'linear' },
  { t: 29.8, nome: 'Abaixa', hip: [0, 8.4, 17], cy: -8, lean: 28, fr: [-4.4, 0, 9.4], fl: [3.6, 0, 25], ra: [26, -108], rr: -40, la: [-26, -100], lr: -40, hp: 6, ease: 'out' },
  { t: 30.4, hip: [0, 10.4, 19], cy: -4, lean: 16, fr: [-4, 2, 16], ra: [24, -44], rr: 44, la: [-24, -52], lr: 44, ease: 'in' },
  { t: 31, nome: 'Sobe em X', foto: 0.8, hip: [0, 12, 21], cy: 0, lean: 2, fr: [-3.6, 0, 22], ra: [14, 26], rr: 72, la: [-16, 14], lr: 72, hp: 8, ease: 'linear' },
  { t: 32.3, hip: [0, 13, 22], cy: 3, lean: -8, fr: [-3.6, .8, 20], fl: [3.4, .6, 25], ra: [28, 76], rr: 20, la: [-32, 64], lr: 16, hp: 12, ease: 'out' },
  { t: 34, hip: [0, 12.8, 22.4], ra: [29, 80], rr: 12, la: [-34, 68], lr: 8, ease: 'linear' },
  { t: 35.8, hip: [0, 10.8, 23], yaw: -30, cy: -26, lean: 8, fr: [-4.4, 0, 18], fl: [2, 0, 28], ra: [84, 22], rr: -14, la: [-46, 12], lr: 120, hp: 2, ease: 'inout' },
  { t: 37, hip: [.4, 11.2, 25], yaw: 18, cy: 0, lean: 5, ra: [86, 14], la: [-78, 4], lr: 180, fr: [-9, 3.5, 25], ease: 'linear' },
  { t: 38, nome: 'Giro: direita', foto: 0.5, hip: [.8, 11.4, 26], yaw: 82, cy: 6, ra: [88, 12], la: [-86, 4], fr: [-3, 4, 35], ease: 'linear' },
  { t: 39.5, hip: [1, 11.4, 26.6], yaw: 178, cy: 4, ra: [90, 12], la: [-88, 2], fr: [9, 4, 30], ease: 'linear' },
  { t: 41, nome: 'Giro: esquerda', foto: 0.4, hip: [1, 11.4, 27], yaw: 272, cy: 4, la: [-86, 0], fr: [4, 3, 19.5], ease: 'linear' },
  { t: 42.6, hip: [.4, 10.4, 27.4], yaw: 360, cy: 10, lean: 12, fr: [-4.6, 0, 21], fl: [3, 0, 34], ra: [82, 6], rr: -30, la: [-74, 0], lr: 250, ease: 'out' },
  { t: 44, hip: [0, 10.6, 28.6], cy: 6, lean: 22, fr: [-4.6, 0, 19.4], fl: [3, 0, 37], ra: [66, -16], rr: -80, la: [-66, -12], lr: 282, hp: 4, ease: 'inout' },
  { t: 45.4, hip: [0, 15, 32], cy: 0, lean: 2, fr: [-3.2, 4.5, 24], fl: [3, 4, 36], ra: [26, 66], rr: -10, la: [-26, 66], lr: 350, hp: 12, ease: 'out' },
  { t: 46.6, nome: 'No alto', hip: [0, 18.5, 35], lean: -16, fr: [-3, 8.5, 27], fl: [2.8, 8, 37], ra: [10, 122], rr: 0, la: [-10, 126], lr: 360, hp: 22, ease: 'out' },
  { t: 48, nome: 'Crava as duas', hip: [0, 10, 38], lean: 18, fr: [-4.2, 0, 31], fl: [3.8, 0, 45], ra: [-12, 42], rr: -14, la: [12, 42], lr: 346, hp: 4, ease: 'in' },
  { t: 49.2, hip: [0, 9.4, 38.4], lean: 20, ra: [-11, 38], la: [11, 38], ease: 'out' },
  { t: 51.1, hip: [0, 9.2, 38], lean: 17, ra: [-11, 39], la: [11, 39], ease: 'linear' },
  { t: 52, nome: 'Rasga pros lados', foto: 1, hip: [0, 10, 38.6], lean: 6, ra: [58, 18], rr: -14, la: [-58, 18], lr: 346, hp: 10, ease: 'linear' },
  { t: 53.3, hip: [0, 9.8, 39], lean: 2, ra: [96, 10], rr: -26, la: [-96, 10], lr: 334, hp: 12, ease: 'out' },
  { t: 59, hip: [0, 9.9, 39], ra: [94, 5], rr: -34, la: [-94, 5], lr: 326, ease: 'linear' },
  { t: 64, hip: [0, 11, 41], lean: 3, fr: [-3, 1.5, 38], ra: [74, -34], rr: -84, la: [-74, -34], lr: 276, hp: 6, ease: 'inout' },
  { t: 69, hip: [0, 12, 44], fr: [-2.4, 0, 43], ...SOLTO, lr: 326, lean: 2, ra: [30, -70], la: [-30, -70], hp: 4, ease: 'inout' },
  { t: 74, nome: 'Relaxa', ...SOLTO, lr: 326, hp: 6, ease: 'inout' },
  { t: 86, hp: 5, ease: 'linear' },
];
const f = (z, a) => ({ hip: [0, 12, z], fr: [2.4, 0, z], fl: [-2.4, 0, z], ...a });
// o corpo sai meio tick antes (LAG do rig), então cada reação começa meio tick depois do golpe
const ALVO = [
  { t: 0, face: 180, yaw: 180, ...f(21), ra: [-10, -50], la: [10, -50], re: .3, le: .3 }, { t: 19.4, ease: 'linear' },
  { t: 20.8, ...f(24.5), cy: 30, lean: -10, ra: [30, -30], la: [-30, -20], hp: -14, ease: 'out' }, { t: 24.4, ...f(27), cy: 8, lean: 4, ra: [0, -50], la: [6, -50], hp: 2, ease: 'inout' }, { t: 25.4, ease: 'linear' },
  { t: 26.8, ...f(32), cy: -32, lean: -10, ra: [40, -20], la: [-40, -30], hp: -16, ease: 'out' }, { t: 30.2, ...f(35), cy: -6, lean: 10, ra: [0, -60], la: [6, -60], hp: 8, ease: 'inout' }, { t: 31.4, ease: 'linear' },
  { t: 32.9, hip: [0, 14.5, 38], fr: [2.4, 3, 35.5], fl: [-2.4, 2.4, 36], cy: 0, lean: -24, ra: [-40, 40], la: [40, 40], hp: 34, ease: 'out' },
  { t: 36.4, ...f(39.5), lean: 4, ra: [-10, -40], la: [10, -40], hp: 6, ease: 'inout' }, { t: 38.4, ease: 'linear' },
  { t: 39.6, ...f(41), cy: 34, lean: -6, ra: [30, -20], la: [-30, -30], hp: -8, ease: 'out' }, { t: 41.4, cy: 24, ease: 'linear' },
  { t: 42.8, ...f(47), cy: 58, lean: -14, tilt: -8, ra: [40, -10], la: [-50, -20], hp: -14, ease: 'out' }, { t: 47.4, ...f(52), cy: 6, lean: 6, tilt: 0, ra: [-10, -60], la: [10, -60], hp: -14, ease: 'inout' }, { t: 48.4, ease: 'linear' },
  { t: 49.8, hip: [0, 10.6, 53], fr: [2.8, 0, 57], fl: [-2.8, 0, 48], cy: 0, lean: -12, ra: [-46, 30], la: [46, 30], hp: 24, ease: 'out' }, { t: 52.4, hip: [0, 11, 53], ease: 'linear' },
  { t: 54, hip: [0, 17, 62], fr: [2.6, 9, 54], fl: [-2.6, 8, 54], lean: -34, ra: [-80, 20], la: [80, 20], hp: 30, ease: 'out' },
  { t: 57.5, hip: [0, 19, 82], fr: [2.6, 19, 71], fl: [-2.6, 17, 71], lean: -62, ease: 'linear' },
  { t: 61.5, hip: [0, 2.4, 100], fr: [2.6, 1.5, 89], fl: [-2.6, 1.5, 89], lean: -84, ra: [-70, 0], la: [70, 0], hp: -80, ease: 'in' }, { t: 86, ease: 'linear' },
];
// c = quem corta: R azul, L vermelha. dir = direção da linha no corpo (lado, altura), igual a Adagas.LINE.
const HITS = [{ t: 19, hs: 1, k: .6, c: 'R', dir: [1, .06] }, { t: 25, hs: 1, k: .6, c: 'L', dir: [-1, .16] }, { t: 31, hs: 1, k: .8, c: 'RL', dir: [.45, 1] }, { t: 38, hs: 1, k: .7, c: 'R', dir: [1, -.08] }, { t: 41, hs: 1, k: .8, c: 'L', dir: [1, .1] }, { t: 48, hs: 2, k: 1.3, c: 'RL', crava: true }, { t: 52, hs: 3, k: 2, c: 'RL', dir: [1, .75], fim: true }];
// janela em que cada lâmina deixa rastro
const RASTRO = { R: [[17.8, 21], [29.9, 33], [36, 42.4], [46.7, 48.6], [51.2, 54]], L: [[23.8, 27], [29.9, 33], [36.4, 42.8], [46.7, 48.6], [51.2, 54]] };
const api = { POSES, ALVO, HITS, RASTRO, FIM: 86 }; if (typeof module !== 'undefined') module.exports = api; else root.Combo = api;
})(typeof window !== 'undefined' ? window : globalThis);
