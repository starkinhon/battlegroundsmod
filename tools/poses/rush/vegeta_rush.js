// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Folha de poses do B do Vegeta (Galick Impact), aprovada pelo Stark na prévia "Rush e trocação" em 26/12/2026: quem
// bate (rushA) e quem apanha (rushB), na mesma linha do tempo, em ticks. O relógio do código começa no t 10 daqui.
// Campos de cada chave: ver luta.js.
const BL = 17.07; // 1 bloco em px do modelo
// base de luta: pé esquerdo na frente, punhos no rosto
const G = o => ({ h: 11, yaw: 0, gi: 0, ro: 0, cy: -26, lean: 8, tilt: 0, ar: 0, fr: [-3.8, 0, -5], fl: [2.6, 0, 4.5], ra: [-32, 22], re: .5, la: [-20, 16], le: .3, hp: 2, hx: 0, hz: 0, ...o });
const GB = o => G({ yaw: 180, ...o });
const DEITADO = { h: 2.4, gi: -90, lean: 0, tilt: 0, cy: 0, ar: 1, kr: [-2.6, -12, .4], kl: [3, -11.6, 1.2], ra: [62, -30], la: [-70, -8], re: 0, le: 0, hp: -4, hx: 0, hz: 0 };

// ---------- 1. O rush do B, nos ticks do código (o relógio do código começa no t 10 daqui) ----------
const o = 10, ALTO = 10 * BL;
const rushA = [
  { t: 0, nome: 'Encara', p: [0, -104], ...G({ h: 11.6, lean: 4 }) },
  { t: 5, h: 11.2, lean: 6 },
  { t: 9.4, nome: 'Arma a arrancada', h: 7.6, cy: -44, lean: 30, ra: [40, -52], re: .2, la: [-34, 26], le: .5, fr: [-3.6, 0, -9], hp: -16 },
  { t: o + 1.6, nome: 'Arrancada', p: [0, -52], h: 9, cy: -52, lean: 44, ar: 1, kr: [-2.4, -7, -9.5], kl: [2.2, -9, 6], ra: [58, -34], la: [-40, 0], le: 0, hp: -26, ease: 'in' },
  { t: o + 3, p: [0, -25], h: 9, cy: -56, lean: 30, ar: 0, fr: [-3.4, 0, -11], fl: [2.8, 0, 6], ra: [54, -40], la: [-30, 12], hp: -10, ease: 'linear' },
  { t: o + 4, nome: 'Soco na barriga', p: [0, -17], h: 8.2, cy: 46, lean: 22, tilt: -4, mr: 'barriga', xr: 1.18, la: [-64, -40], le: .4, hp: -4, ease: 'in' },
  { t: o + 5.4, cy: 54, lean: 26, h: 7.8, hp: 0, ease: 'out' },
  { t: o + 8.2, nome: 'Arma a sequência', p: [0, -7], h: 10.2, cy: 40, lean: 12, tilt: 0, fr: [-3.4, 0, -5], fl: [3, 0, 4], ra: [-20, 26], re: .5, la: [-58, -8], le: .5, hp: 0 },
  { t: o + 10, nome: 'Esquerda no rosto', h: 10.4, cy: -42, lean: 13, ml: 'cara', xl: 1.15, ra: [44, 6], re: .5, ease: 'in' },
  { t: o + 12, nome: 'Direita no rosto', h: 10, cy: 44, lean: 15, mr: 'cara', xr: 1.15, la: [-46, 4], le: .5, ease: 'in' },
  { t: o + 14, nome: 'Esquerda na costela', p: [0, -4], h: 8.6, cy: -44, lean: 18, tilt: 8, fr: [-3.4, 0, -4], fl: [3, 0, 5], ml: 'costela', xl: 1.15, ra: [48, 10], re: .5, ease: 'in' },
  { t: o + 16, nome: 'Direita cruzada', h: 10.2, cy: 52, lean: 18, tilt: -4, mr: 'cara', xr: 1.18, la: [-36, -50], le: .2, ease: 'in' },
  { t: o + 17.6, nome: 'Afunda', h: 6.8, cy: 56, lean: 26, tilt: 0, ra: [-20, 30], re: .5, la: [-26, -66], le: 0, hp: -18, ease: 'out' },
  { t: o + 19, nome: 'Gancho pra cima', h: 13, cy: -34, lean: -6, ml: 'queixo', xl: 1.2, ra: [40, -50], re: .2, hp: -30, ease: 'in' },
  { t: o + 20.6, h: 15.5, cy: -42, lean: -14, la: [-10, 84], hp: -40, ar: .6, kr: [-2.4, -11.5, -3], kl: [2.2, -11, 2], ease: 'out' },
  { t: o + 23, nome: 'Olha pra cima', h: 11.8, ar: 0, cy: -30, lean: -10, la: [-14, 78], ra: [36, -58], hp: -44, fr: [-3.4, 0, -4], fl: [2.6, 0, 3.6] },
  { t: o + 26.4, h: 7, cy: -8, lean: 26, la: [30, -56], ra: [-30, -56], hp: -46, ease: 'inout' },
  { t: o + 29, nome: 'Some', h: 25, lean: -4, ar: 1, kr: [-2.4, -11.6, -3], kl: [2.2, -11.6, -1], la: [10, -80], ra: [-10, -80], hp: -40, ease: 'in' },
  { t: o + 31.9, p: [0, 30], h: ALTO + 58, ease: 'linear' },
  { t: o + 32, nome: 'Aparece em cima', p: [0, 30], h: ALTO + 58, gi: -14, cy: 0, lean: -22, kr: [-3, -6, -9], kl: [3, -8, -7], ra: [-18, 142], la: [18, 142], re: 0, le: 0, hp: 34, ease: 'linear' },
  { t: o + 33.6, h: ALTO + 52, gi: -20, lean: -30, ra: [-18, 160], la: [18, 160], hp: 40 },
  { t: o + 35, nome: 'Martelo', p: [0, 31], h: ALTO + 5, gi: 24, lean: 34, kr: [-3, -10, -8], kl: [3, -9, -6], mr: 'barriga', ml: 'barriga', hp: 6, ease: 'in' },
  { t: o + 37, h: ALTO + 3, gi: 34, lean: 40, ra: [-14, -62], la: [14, -62], ease: 'out' },
  { t: o + 41, nome: 'Vê cair', p: [0, 34], h: 7.6 * BL + 12, gi: 4, lean: 10, cy: 0, kr: [-3, -11, -4], kl: [2.6, -8.5, 5], ra: [34, -56], la: [-34, -56], re: .3, le: .3, hp: 34 },
  { t: o + 45, nome: 'Mira a palma', h: 6 * BL + 12, gi: 0, lean: 12, cy: 44, mr: 'barriga', fixo: 1, la: [-40, -44], le: .4, hp: 26, ease: 'out' },
  { t: o + 51.6, h: 4.2 * BL + 12, cy: 48, lean: 14, ease: 'inout' },
  { t: o + 52, nome: 'Solta', h: 4.2 * BL + 12.6, cy: 50, lean: 16, xr: 1.15, ease: 'in' },
  { t: o + 53.4, p: [0, 29], h: 4.2 * BL + 15, cy: 30, lean: -14, gi: -10, ra: [6, 22], la: [-56, -20], kr: [-3, -10.5, 4], kl: [3, -8, 8], hp: 16, ease: 'out' },
  { t: o + 57, h: 4 * BL + 12, cy: 20, lean: -4, gi: 0, ra: [10, 0], hp: 22 },
  { t: o + 66, p: [0, 26], h: 26, cy: -10, lean: 6, ra: [36, -40], la: [-40, -30], kr: [-3, -11.5, -2], kl: [2.6, -9.5, 4], hp: 10, ease: 'linear' },
  { t: o + 69, nome: 'Pousa', p: [0, 26], h: 6.6, ar: 0, cy: -20, lean: 28, fr: [-4, 0, -6], fl: [3, 0, 5], ra: [44, -58], la: [-30, -40], hp: -12, ease: 'in' },
  { t: o + 73, h: 7, lean: 24, ease: 'linear' },
  { t: o + 80, h: 11.8, yaw: -62, cy: -8, lean: 0, fr: [-2.6, 0, -1.6], fl: [2.6, 0, 1.6], ra: [24, -70], la: [-26, -70], re: .2, le: .2, hp: 0, ease: 'inout' },
  { t: o + 88, nome: 'Dá as costas', cy: -12, ra: [10, -78], la: [-20, 24], le: .7, hp: 4, ease: 'inout' },
  { t: o + 96, cy: -13, ease: 'linear' },
];
const C = n => 1 - Math.pow(1 - n / 13, 3);
const zT = 20; // onde ele está quando sobe
const rushB = [
  { t: 0, p: [0, 0], ...GB({ h: 11.2 }) }, { t: 7, h: 10.8 },
  { t: o + 2, h: 10.4, cy: -20, lean: 0, ra: [-34, 40], la: [-24, 38], hp: -4, ease: 'out' }, { t: o + 4, lean: 2, ease: 'linear' },
  { t: o + 4.8, p: [0, 5], h: 11.4, cy: 0, lean: 46, ra: [-20, -6], la: [20, -6], re: 0, le: 0, hp: 40, ease: 'out' },
  { t: o + 7.4, p: [0, 10], h: 9.4, lean: 38, fr: [-3, 0, 2], fl: [3, 0, 3], ra: [-24, -52], la: [24, -52], hp: 20 },
  { t: o + 10, h: 10.2, lean: 14, hp: -4 },
  { t: o + 10.7, p: [0, 11.6], cy: -26, lean: -8, tilt: 6, ra: [30, -30], la: [-30, -36], hp: -12, hx: -44, hz: 10, ease: 'out' }, { t: o + 12, p: [0, 13], cy: -16, lean: -4, hx: -26, hz: 6 },
  { t: o + 12.7, p: [0, 14.6], cy: 30, lean: -12, tilt: -8, ra: [44, -16], la: [-24, -10], hp: -14, hx: 48, hz: -12, fr: [-3, 0, -5], ease: 'out' }, { t: o + 14, p: [0, 16], cy: 18, lean: -4, hx: 20, hz: -4 },
  { t: o + 14.7, p: [0, 17.4], h: 9.6, cy: -10, lean: 28, tilt: 22, ra: [-10, -20], la: [30, -50], hp: 22, hx: 0, hz: 8, fl: [3, 0, -4], ease: 'out' }, { t: o + 16, p: [0, 18.4], lean: 18, tilt: 12, hp: 0 },
  { t: o + 16.7, p: [0, zT], h: 10.6, cy: 38, lean: -14, tilt: -12, ra: [56, 4], la: [-10, -30], hp: -10, hx: 54, hz: -16, ease: 'out' }, { t: o + 19, p: [0, zT + 1], h: 9.4, cy: 12, lean: 18, tilt: -2, ra: [10, -66], la: [-10, -66], hp: 8, hx: 6, hz: 0, fr: [-3, 0, -3], fl: [3, 0, -2] },
  { t: o + 19.8, h: 20, cy: 0, lean: -22, hp: -44, ra: [26, -20], la: [-26, -20], ar: 1, kr: [-2.4, -12, 1], kl: [2.4, -12, 2], ease: 'out' },
  { t: o + 21, p: [0, zT + 4], h: 12 + ALTO * C(2), gi: -44, lean: -14, ra: [28, -40], la: [-28, -40], ease: 'linear' },
  { t: o + 23, p: [0, zT + 9], h: 12 + ALTO * C(4), gi: -70, kr: [-2.6, -11.4, 2.6], kl: [2.6, -10, 5] },
  { t: o + 26, p: [0, zT + 14], h: 12 + ALTO * C(7), gi: -84, lean: -6, ra: [44, -34], la: [-50, -30], hp: -20 },
  { t: o + 32, p: [0, zT + 20], h: 12 + ALTO, gi: -92, lean: 0, ra: [58, -10], la: [-62, -6], kr: [-3, -11, 4], kl: [3, -9.4, 6.6], hp: -10 },
  { t: o + 35, p: [0, zT + 20], h: 11 + ALTO, gi: -94, ease: 'linear' },
  { t: o + 35.8, p: [0, zT + 26], h: ALTO - 6, gi: -94, lean: 46, kr: [-2.6, -5, 10.6], kl: [2.6, -6, 10], ra: [-10, 34], la: [10, 34], hp: 30, ease: 'out' },
  { t: o + 41.9, p: [0, zT + 20 + 7 * 1.2 * BL], h: 5, gi: -88, lean: 40, ease: 'linear' },
  { t: o + 42, p: [0, zT + 21 + 7 * 1.2 * BL], ...DEITADO, h: 1, hp: -30, ease: 'linear' },
  { t: o + 45, h: 8, gi: -84, lean: 18, kr: [-2.6, -10, 5], kl: [3, -9, 6.4], ra: [40, 10], la: [-44, 14], ease: 'out' },
  { t: o + 48, ...DEITADO, h: .6, ease: 'in' }, { t: o + 49.5, h: 1.2 }, { t: o + 51, h: .4 }, { t: o + 55, ease: 'linear' },
  { t: o + 55.8, h: 3, lean: 22, kr: [-2.6, -8, 8], kl: [3, -9, 6], ra: [40, 30], la: [-44, 30], ease: 'out' },
  { t: o + 61, ...DEITADO, h: -2.4, hx: 24, ease: 'in' }, { t: o + 96, ease: 'linear' },
];
module.exports = { BL, o, ALTO, DEITADO, rushA, rushB };
