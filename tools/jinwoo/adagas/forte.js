// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Ataque forte do Jinwoo (t em ticks do jogo). Aperta no 6, carga cheia no 30 (Adagas.strong: 24), solta e corta no 31, livre no 44.
// As adagas abrem atrás dos ombros, seguram, e descem cruzando na frente: cada uma solta uma meia-lua que fecha no alvo.
(function (root) {
const SOLTO = { cy: 0, lean: 0, tilt: 0, ra: [22, -78], re: 0, rr: 12, rp: 25, la: [-22, -78], le: 0, lr: 12, lp: 25 };
const dois = (az, el, r, w) => ({ ra: [az, el], la: [-az, el], rr: r, lr: r, rp: w, lp: w, re: 0, le: 0 });
const POSES = [
  { t: 0, hip: [0, 12, 0], fr: [-2.4, 0, -1], fl: [2.4, 0, 1], ...SOLTO, hp: 5 },
  { t: 6, ease: 'linear' },
  { t: 7.6, hip: [0, 10.6, -.6], lean: 12, ...dois(44, -10, 30, 20), fr: [-3.4, 1.6, -5], hp: 2, ease: 'inout' },
  { t: 9.6, nome: 'Abre as lâminas', hip: [0, 9.6, -2.4], lean: 2, ...dois(84, 12, 62, 5), fr: [-4.4, 0, -10], fl: [3.6, 0, 5], hp: 2, ease: 'out' },
  { t: 14, nome: 'Carrega', hip: [0, 9, -3.4], lean: -10, ...dois(98, 26, 50, 4), hp: 10, ease: 'inout' },
  { t: 28.6, nome: 'Carga cheia', hip: [0, 8.2, -4.6], lean: -17, ...dois(104, 32, 48, 6), hp: 15, ease: 'inout' },
  { t: 29.8, hip: [0, 8.8, -4], lean: -18, ...dois(106, 35, 50, 4), hp: 14, ease: 'linear' },
  { t: 30.5, hip: [0, 11, 3], lean: 4, ...dois(56, 50, 62, 15), fr: [-4, 3, 3], hp: 2, ease: 'linear' },
  { t: 31, nome: 'Solta as duas', foto: .3, hip: [0, 10.8, 8], lean: 17, ...dois(6, 20, 62, 50), fr: [-3.6, 0, 18], hp: -4, ease: 'linear' },
  { t: 32, nome: 'Cruza e segura', hip: [0, 9.4, 11.4], lean: 24, ...dois(-32, -8, 66, 70), la: [30, -2], hp: -14, ease: 'out' },
  { t: 37, hip: [0, 9.2, 11.8], lean: 25, ...dois(-34, -11, 66, 72), la: [32, -4], hp: -15, ease: 'linear' },
  { t: 40, hip: [0, 10.6, 13], lean: 12, ra: [30, -30], rr: 30, rp: 40, la: [-40, -14], lr: 30, lp: 40, re: 0, le: 0, fl: [3, 1.5, 12], hp: 0, ease: 'inout' },
  { t: 43.6, nome: 'Relaxa', hip: [0, 12, 18.8], fr: [-2.4, 0, 18], fl: [2.4, 0, 19.6], ...SOLTO, hp: 5, ease: 'inout' },
  { t: 56, hp: 6, ease: 'linear' },
];
const Z = 74, f = (z, a) => ({ hip: [0, 12, z], fr: [2.4, 0, z], fl: [-2.4, 0, z], ...a });
const ALVO = [
  { t: 0, face: 180, yaw: 180, ...f(Z), ra: [-10, -50], la: [10, -50], re: .3, le: .3 }, { t: 24, ease: 'linear' }, { t: 28, cy: 0, lean: -4, ra: [-6, 10], la: [6, 10], hp: 4, ease: 'inout' }, { t: 32.8, ease: 'linear' },
  { t: 33.8, hip: [0, 14, Z + 8], fr: [2.6, 4, Z], fl: [-2.6, 3, Z], lean: -26, ra: [-60, 30], la: [60, 30], hp: 30, ease: 'out' },
  { t: 38, hip: [0, 20, Z + 34], fr: [2.6, 19, Z + 23], fl: [-2.6, 17, Z + 23], lean: -58, ra: [-80, 20], la: [80, 20], ease: 'linear' },
  { t: 43, hip: [0, 2.4, Z + 62], fr: [2.6, 1.5, Z + 51], fl: [-2.6, 1.5, Z + 51], lean: -84, ra: [-70, 0], la: [70, 0], hp: -80, ease: 'in' }, { t: 56, ease: 'linear' },
];
const HITS = [{ t: 31, hs: 2, k: 2, c: 'RL', solta: true }, { t: 32.8, hs: 2, k: 2.2, c: 'RL', dir: [1, .75], fim: true, leque: true, solta: true }];
const RASTRO = { R: [[30, 32.6]], L: [[30, 32.6]] };
const api = { PASTA: 'forte', nome: 'Ataque forte', POSES, ALVO, HITS, RASTRO, FIM: 56, LUAS: { t: 31.1, z: 16, vel: 30.7 }, CARGA: [8, 30], ZOOM: 1.4, FRENTE: 2 }; if (typeof module !== 'undefined') module.exports = api; else root.Forte = api;
})(typeof window !== 'undefined' ? window : globalThis);
