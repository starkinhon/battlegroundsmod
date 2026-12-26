// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Combo do Nanami em 12 momentos (t em ticks do jogo, 20 = 1 s). "nome" = entra na folha de poses.
(function (root) {
const NANAMI = [
  { t: 0, nome: 'Guarda', hip: [0, 12, 0], fr: [-2.6, 0, -1], fl: [2.6, 0, 1.4], cy: -8, ra: [6, -74], re: .3, bl: [4, -52], la: [38, 6], le: .9, hp: 4 },
  { t: 6, cy: -10, la: [40, 8], hp: 5, ease: 'inout' },
  { t: 13, nome: 'Arma o 1º corte', hip: [0, 11, -3], cy: -52, lean: -5, tilt: 0, fr: [-4.5, 0, -8], fl: [3, 0, 1.4], ra: [62, 48], re: .6, bl: [140, 62], ed: [.6, .3, .6], la: [-50, 2], le: 0, hp: 2, ease: 'out' },
  { t: 17, cy: -58, hip: [0, 10.7, -3.8], ra: [66, 52], bl: [146, 58], ease: 'linear' },
  { t: 20, nome: 'Corte 1', hip: [0, 10.6, 5], cy: 22, lean: 14, fr: [-3.8, 0, 11], ra: [2, 6], re: 0, bl: [-4, -2], ed: [.7, -.7, 0], la: [-80, -48], ease: 'in' },
  { t: 22, cy: 54, lean: 19, hip: [0, 10, 6.5], ra: [-46, -40], bl: [-84, -30], ed: [.8, -.5, -.6], la: [-95, -60], ease: 'out' },
  { t: 25, cy: 57, ra: [-48, -42], bl: [-88, -32], ease: 'linear' },
  { t: 26.8, cy: 60, bl: [-104, -20], ed: [0, -1, .2], ease: 'inout' },
  { t: 28.5, nome: 'Arma o revés', hip: [.6, 10, 6], cy: 66, lean: 8, ra: [-58, -8], re: .4, bl: [-140, 6], ed: [.77, 0, .64], la: [36, -22], le: .6, ease: 'inout' },
  { t: 30.5, cy: 70, bl: [-146, 8], hip: [.8, 9.8, 5.6], ease: 'linear' },
  { t: 33, nome: 'Corte 2', hip: [0, 10.8, 14], cy: 0, lean: 7, fl: [3.6, 0, 20], ra: [4, 4], re: 0, bl: [2, 3], ed: [-1, 0, 0], la: [-62, -30], le: 0, ease: 'in' },
  { t: 35, cy: -50, lean: 4, hip: [0, 10.8, 15], ra: [64, 8], bl: [104, 6], ed: [-.6, 0, -1], la: [-70, -34], ease: 'out' },
  { t: 37, cy: -56, ra: [68, 8], bl: [110, 6], ease: 'linear' },
  { t: 41, nome: 'Gira de costas', hip: [1.5, 11.4, 18.5], yaw: -175, cy: -12, lean: 6, tilt: 0, fr: [-1.5, 5, 14], ra: [40, -40], bl: [60, -50], la: [-20, -30], le: .5, ease: 'inout' },
  { t: 42.7, hip: [1.3, 11.6, 19], yaw: -228, cy: 2, lean: 5, tilt: -16, fr: [-6, 8, 25], ra: [30, -48], bl: [66, -40], la: [-36, 0], ease: 'linear' },
  { t: 44, nome: 'Chute girado', hip: [1, 11.8, 19.5], yaw: -270, cy: 14, lean: 4, tilt: -30, fr: [0, 17, 31], ra: [20, -58], bl: [70, -30], la: [-50, 30], le: .3, ease: 'in' },
  { t: 46.5, hip: [1, 11.8, 20], tilt: -34, yaw: -274, fr: [0, 17.6, 31.6], ease: 'out' },
  { t: 51, nome: 'Cai e carrega', hip: [0, 8.4, 22], yaw: -360, cy: -34, lean: 26, tilt: 0, fr: [-5.5, 0, 14.5], fl: [4, 0, 29.5], ra: [96, -34], re: .3, bl: [150, -12], ed: [0, -1, 0], la: [-26, -20], le: 0, hp: -4, ease: 'inout' },
  { t: 55, cy: -40, hip: [0, 7.9, 21.4], ra: [100, -36], bl: [154, -12], ease: 'linear' },
  { t: 57.5, hip: [0, 13.5, 33], cy: -10, lean: 20, fr: [-3, 4, 24], fl: [3.6, 0, 29.5], ra: [40, 10], bl: [60, 20], la: [-10, 30], ed: [0, -.2, 1], ease: 'linear' },
  { t: 59.6, hip: [0, 25, 43], cy: -4, lean: 0, fr: [-3, 14.5, 36.5], fl: [2.8, 14, 42], ra: [10, 70], bl: [24, 92], la: [4, 78], hp: 12, ease: 'linear' },
  { t: 62, nome: 'No alto', hip: [0, 32, 52], cy: 0, lean: -16, fr: [-3, 23.5, 45], fl: [2.6, 23, 57], ra: [-14, 122], re: 0, bl: [-4, 158], ed: [0, 0, 1], la: [14, 122], hp: 26, ease: 'out' },
  { t: 65, hip: [0, 32.5, 60], lean: -21, fr: [-3, 24.5, 52], fl: [2.6, 23, 64.5], ra: [-14, 128], bl: [-4, 170], la: [14, 128], ease: 'linear' },
  { t: 66.6, hip: [0, 24, 68], lean: 8, fr: [-3.5, 12, 70], fl: [3.2, 12, 63], ra: [-14, 70], bl: [-5, 112], la: [15, 70], ed: [0, .3, 1], hp: 18, ease: 'in' },
  { t: 68, nome: 'Golpe final', hip: [0, 7.6, 75], lean: 46, fr: [-4, 0, 84], fl: [4, 0, 66], ra: [-14, -34], bl: [-6, -26], ed: [0, -1, 0], la: [16, -34], hp: 8, ease: 'linear' },
  { t: 69.5, nome: 'Afunda e segura', hip: [0, 6.9, 75.8], lean: 52, ra: [-14, -40], bl: [-6, -31], la: [16, -40], ease: 'out' },
  { t: 83, hip: [0, 7.2, 75.6], lean: 50, ra: [-14, -39], la: [16, -39], ease: 'linear' },
  { t: 91, hip: [0, 12, 74], cy: -14, lean: 0, fr: [-2.8, 0, 73], fl: [2.6, 0, 75.4], ra: [40, -30], re: 0, bl: [70, 10], ed: [0, 0, -1], la: [0, -84], hp: 6, ease: 'inout' },
  { t: 94, cy: -22, ra: [58, -62], bl: [66, -58], hp: 4, ease: 'in' },
  { t: 97, cy: -20, ra: [54, -64], bl: [62, -56], ease: 'out' },
  { t: 106, nome: 'Ajeita a gravata', cy: -8, ra: [6, -74], re: .3, bl: [4, -52], ed: [0, -1, 0], la: [38, 6], le: .9, ease: 'inout' },
  { t: 118, cy: -10, la: [40, 8], ease: 'inout' },
];
const f = (z, a) => ({ hip: [0, 12, z], fr: [2.4, 0, z], fl: [-2.4, 0, z], ...a });
const ALVO = [
  { t: 0, face: 180, yaw: 180, ...f(27), ra: [-10, -50], la: [10, -50], re: .3, le: .3 }, { t: 20, ease: 'linear' },
  { t: 21.5, ...f(30), cy: -26, lean: -12, ra: [30, -30], la: [-30, -20], hp: -16, ease: 'out' }, { t: 29, cy: -4, lean: 6, hip: [0, 11.4, 30], ra: [-4, -50], la: [10, -50], hp: 6, ease: 'inout' }, { t: 33, ease: 'linear' },
  { t: 34.5, ...f(33.5), cy: 34, lean: -10, ra: [40, -20], la: [-40, -30], hp: -18, ease: 'out' }, { t: 44, cy: 6, lean: 8, ra: [0, -60], la: [6, -60], hp: 10, ease: 'inout' },
  { t: 45.2, hip: [0, 15, 42], fr: [2.4, 6, 35], fl: [-2.4, 7, 35], cy: 0, lean: 34, ra: [-30, 62], la: [30, 62], hp: 30, ease: 'out' },
  { t: 52, hip: [0, 21, 72], fr: [2.4, 24, 61], fl: [-2.4, 21, 61], lean: -30, ra: [-30, 40], la: [30, 40], hp: -10, ease: 'out' },
  { t: 58, hip: [0, 6, 92], fr: [2.4, 0, 82], fl: [-2.4, 0, 82], lean: -30, ra: [-60, -30], la: [60, -30], ease: 'in' },
  { t: 63, hip: [0, 10.8, 95], fr: [3, 0, 91], fl: [-3, 0, 96], lean: 20, ra: [-10, -60], la: [10, -60], hp: 0, ease: 'inout' }, { t: 68, lean: 12, hp: -20, ease: 'linear' },
  { t: 69.5, hip: [0, 2.4, 99], fr: [2.6, 1.5, 88], fl: [-2.6, 1.5, 88], lean: -84, ra: [-70, 0], la: [70, 0], hp: -80, ease: 'out' }, { t: 118, ease: 'linear' },
];
const HITS = [{ t: 20, hs: 2, k: .6 }, { t: 33, hs: 2, k: .7 }, { t: 44, hs: 3, k: 1 }, { t: 68, hs: 5, k: 2 }];
const api = { NANAMI, ALVO, HITS, FIM: 118 }; if (typeof module !== 'undefined') module.exports = api; else root.Combo = api;
})(typeof window !== 'undefined' ? window : globalThis);
