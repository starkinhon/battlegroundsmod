// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Barragem do Jinwoo (t em ticks do jogo): aperta no 8. Os 16 cortes e o final caem nos tempos que o servidor já usa (clipe lam_barragem).
// Oito cortes que se repetem trocando de mão. Na segunda metade da sequência as mãos trocam de papel: a direita sobe e a esquerda desce.
(function (root) {
const SOLTO = { cy: 0, lean: 0, tilt: 0, ra: [22, -78], re: 0, rr: 12, rp: 25, la: [-22, -78], le: 0, lr: 12, lp: 25 }, INI = 8;
const GOLPES = [.683, .8, .917, 1.017, 1.1, 1.183, 1.25, 1.333, 1.4, 1.483, 1.55, 1.633, 1.7, 1.783, 1.85, 1.933].map(s => INI + (s - .5) * 20), FINAL = INI + (2.183 - .5) * 20;
// [lado, altura, giro] da mão que corta: arma, bate, passa. Escrito pra mão direita; a esquerda espelha o lado
const C = {
  fora: { a: [94, 14, 86, 5], b: [8, 0, 86, 48], p: [-40, -8, 86, 72], lean: 11, tilt: 0, y: 11 },
  cima: { a: [44, 92, 34, 0], b: [10, 18, 34, 44], p: [-28, -8, 34, 66], lean: 15, tilt: -5, y: 10.8 },
  baixo: { a: [30, -75, 140, -20], b: [18, 0, 148, 42], p: [-6, 56, 150, 62], lean: 5, tilt: 6, y: 11 },
};
const SEQ = ['fora', 'fora', 'cima', 'baixo', 'baixo', 'cima', 'fora', 'fora'], NOMES = { 0: 'Direita por fora', 1: 'Esquerda por fora', 2: 'Direita de cima', 3: 'Esquerda de baixo', 4: 'Direita de baixo', 5: 'Esquerda de cima', 15: 'O 16º corte' };
const mao = (d, v) => d ? { ra: [v[0], v[1]], rr: v[2], rp: v[3] } : { la: [-v[0], v[1]], lr: v[2], lp: v[3] };
const Z0 = 3, PASSO = 2.7, POSES = [
  { t: 0, hip: [0, 12, 0], fr: [-2.4, 0, -1], fl: [2.4, 0, 1], ...SOLTO, hp: 5 }, { t: INI - .4, ease: 'linear' },
  { t: 10.2, nome: 'Arma', hip: [0, 9.8, -1], cy: -46, lean: 10, fr: [-3.6, 0, -8], fl: [3.2, 0, 5], ...mao(1, C.fora.a), ...mao(0, [40, 6, 20, 25]), hp: 2, ease: 'out' },
];
let fr = -8, fl = 5;
GOLPES.forEach((h, i) => {
  const d = i % 2 === 0, c = C[SEQ[i % 8]], prox = i < 15 ? C[SEQ[(i + 1) % 8]] : null, g = (i < 15 ? GOLPES[i + 1] : h + 2) - h, z = Z0 + i * PASSO, s = d ? 1 : -1;
  if (d) fr = z - 3; else fl = z + 6;
  // a outra mão já está armada quando esta bate
  POSES.push({ t: h, nome: NOMES[i], golpe: i, hip: [0, c.y, z], cy: 6 * s, lean: c.lean, tilt: c.tilt * s, ...mao(d, c.b), ...(prox ? mao(!d, prox.a) : {}), fr: [-3.8, 0, fr], fl: [3.4, 0, fl], hp: 2, ease: i ? 'in' : 'in' });
  POSES.push({ t: h + g * .42, hip: [0, c.y - .3, z + 1.2], cy: 40 * s, ...mao(d, c.p), ease: 'out' });
});
const Z = Z0 + 15 * PASSO, cruz = (az, el, r, w) => ({ ra: [az, el], la: [-az, el], rr: r, lr: r, rp: w, lp: w });
POSES.push(
  { t: 39.6, nome: 'Abaixa', hip: [0, 8.4, Z + 2], cy: 0, tilt: 0, lean: 30, ...cruz(30, -75, 145, -28), fr: [-4.2, 0, Z - 6], fl: [3.6, 0, Z + 9], hp: 8, ease: 'inout' },
  { t: 40.7, hip: [0, 8.2, Z + 2.4], lean: 31, ...cruz(30, -76, 145, -30), ease: 'linear' },
  { t: 41.2, hip: [0, 10.8, Z + 5], lean: 16, ...cruz(36, -44, 145, 0), fr: [-3.8, 3, Z + 1], ease: 'linear' },
  { t: FINAL, nome: 'Sobe com as duas', foto: .1, hip: [0, 13, Z + 7], lean: 0, ...cruz(-11, 22, 152, 50), fr: [-3.6, 2.5, Z + 8], fl: [3.4, 2, Z + 9], hp: 12, ease: 'linear' },
  { t: 43.2, nome: 'Segura no alto', hip: [0, 21, Z + 8.4], lean: -12, ...cruz(6, 74, 158, 66), fr: [-3.2, 11, Z + 1], fl: [3, 9.5, Z + 9], hp: 22, ease: 'out' },
  { t: 45.2, hip: [0, 23, Z + 9], lean: -11, ...cruz(8, 78, 158, 68), fr: [-3.2, 14, Z + 1], fl: [3, 11.5, Z + 9.5], ease: 'linear' },
  { t: 48, hip: [0, 9.8, Z + 9.6], lean: 12, ...cruz(50, 14, 60, 35), fr: [-3.8, 0, Z + 3], fl: [3.4, 0, Z + 14], hp: 0, ease: 'in' },
  { t: 50, hip: [0, 10, Z + 9.8], lean: 11, ...cruz(44, -6, 40, 30), ease: 'out' },
  { t: 55, nome: 'Relaxa', hip: [0, 12, Z + 11], fr: [-2.4, 0, Z + 10], fl: [2.4, 0, Z + 12], ...SOLTO, hp: 5, ease: 'inout' }, { t: 66, hp: 6, ease: 'linear' });
POSES.forEach(p => { if (!p.nome) delete p.nome; });
const f = (z, a) => ({ hip: [0, 12, z], fr: [2.4, 0, z], fl: [-2.4, 0, z], ...a }), D = 21;
const ALVO = [{ t: 0, face: 180, yaw: 180, ...f(Z0 + D), ra: [-10, -50], la: [10, -50], re: .3, le: .3 }, { t: GOLPES[0] + .4, ease: 'linear' }];
GOLPES.forEach((h, i) => { const g = (i < 15 ? GOLPES[i + 1] : h + 2) - h, s = i % 2 ? -1 : 1, z = Z0 + D + (i + 1) * PASSO; ALVO.push({ t: h + .4 + g * .55, ...f(z), cy: 24 * s, lean: -9, tilt: -4 * s, ra: [30 * s, -20], la: [30 * s, -24], hp: { fora: -12, cima: -4, baixo: 14 }[SEQ[i % 8]], ease: 'out' }, { t: h + .4 + g * .98, cy: 14 * s, lean: -4, ease: 'linear' }); });
const E = Z0 + D + 16 * PASSO;
ALVO.push({ t: FINAL + .4, ...f(E), cy: 0, tilt: 0, lean: 6, ra: [-4, -56], la: [4, -56], hp: -10, ease: 'inout' },
  { t: 43.6, hip: [0, 19, E + 5], fr: [2.6, 8, E], fl: [-2.6, 7, E], lean: -30, ra: [-50, 50], la: [50, 50], hp: 40, ease: 'out' }, { t: 47, hip: [0, 31, E + 16], fr: [2.6, 26, E + 6], fl: [-2.6, 24, E + 6], lean: -56, ease: 'out' },
  { t: 53, hip: [0, 2.4, E + 34], fr: [2.6, 1.5, E + 23], fl: [-2.6, 1.5, E + 23], lean: -84, ra: [-70, 0], la: [70, 0], hp: -80, ease: 'in' }, { t: 66, ease: 'linear' });
const DIR = { fora: [1, .12], cima: [1, -.8], baixo: [.7, .9] };
const HITS = [...GOLPES.map((t, i) => ({ t, hs: .25, k: .4, c: i % 2 ? 'L' : 'R', dir: DIR[SEQ[i % 8]].map((v, k) => k ? v : i % 2 ? -v : v), rapido: true })), { t: FINAL, hs: 3, k: 2, c: 'RL', dir: [.35, 1], fim: true }];
const RASTRO = { R: [], L: [] }; GOLPES.forEach((h, i) => { const a = i ? h - GOLPES[i - 1] : 2, b = i < 15 ? GOLPES[i + 1] - h : 2; RASTRO[i % 2 ? 'L' : 'R'].push([h - a * .55, h + b * .5]); }); for (const l of 'RL') RASTRO[l].push([40.8, 43.4]);
const api = { PASTA: 'barragem', nome: 'Barragem', POSES, ALVO, HITS, RASTRO, FIM: 66, ZOOM: 1, DUR: 1.7 }; if (typeof module !== 'undefined') module.exports = api; else root.Barragem = api;
})(typeof window !== 'undefined' ? window : globalThis);
