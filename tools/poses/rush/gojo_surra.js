// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// B do Gojo, golpe a golpe (t em ticks do jogo, 20 = 1 s). "nome" = pose da folha. Campos: ver luta.js.
// Referência do Stark: Gojo contra o Miguel (Jujutsu Kaisen 0). Começa na sequência de socos e termina no chutão girado no ar.
// Duas entradas: PERTO (alcança com um passo, sem Azul) e LONGE (o Azul puxa o alvo direto pro primeiro soco).
(function (root) {
const BL = 17.07;
const BOLSO = [14, -80], SOLTO = [-14, -82];
const EM_PE = { fr: [-2.6, 0, -1.6], fl: [2.6, 0, 1.6] }, FIRME = { fr: [-3.8, 0, -4.8], fl: [3.2, 0, 4] }, TROCA = { fr: [-3.4, 0, 3.6], fl: [3.2, 0, -5] };
const Z = 15; // distância entre os dois na hora do primeiro soco
const AR = { ar: 1 }, CH = 52; // tick do chutão, contado do primeiro soco

// ---- o que é igual nas duas entradas (t contado a partir do primeiro soco) ----
const comboA = [
  { t: 0, nome: '1. Direto na cara', p: [0, 1], h: 10.6, cy: 50, lean: 13, tilt: -3, ...FIRME, mr: 'cara', xr: 1.2, la: [-54, -34], le: .7, hp: 0, ease: 'in' },
  { t: 1, cy: 57, lean: 15, ease: 'out' },
  { t: 2.6, h: 9, cy: 44, lean: 16, tilt: 4, ra: [30, -26], re: .7, la: [-52, -46], le: .7 },
  { t: 4, nome: '2. Esquerda baixa', p: [0, 2], h: 9.2, cy: -48, lean: 17, tilt: 6, ml: 'barriga', xl: 1.16, ra: [44, -38], re: .7, ease: 'in' },
  { t: 5, cy: -55, ease: 'out' },
  { t: 6.6, nome: 'Mão lá em cima', h: 11.6, cy: -46, lean: 2, tilt: -4, ra: [26, 58], re: .3, la: [-34, -20], le: .7 },
  { t: 8, nome: '3. Por cima da guarda', p: [0, 3], h: 10.6, cy: 48, lean: 20, tilt: -5, mr: 'cara', xr: 1.18, la: [-56, -40], le: .7, ease: 'in' },
  { t: 9, cy: 55, lean: 23, ease: 'out' },
  { t: 10.6, h: 9.2, cy: 46, lean: 14, ra: [28, -30], re: .7, la: [-60, -40], le: .7 },
  { t: 12, nome: '4. Esquerda na costela', p: [0, 4], h: 9.6, cy: -50, lean: 14, tilt: 7, ml: 'costela', xl: 1.16, ra: [48, -40], re: .8, ease: 'in' },
  { t: 13, cy: -58, ease: 'out' },
  { t: 14.4, h: 10, cy: -62, lean: 4, tilt: 0, ra: [56, -34], re: .9, la: [-26, -20], le: .7, fl: [3.2, 2.2, 1] },
  { t: 16, nome: '5. Direto esticado', p: [0, 9], h: 10.2, cy: 58, lean: 18, tilt: -4, fr: [-3.8, 0, -7], fl: [3.2, 0, 5], mr: 'cara', xr: 1.25, la: [-60, -44], le: .8, ease: 'in' },
  { t: 17.2, cy: 64, lean: 21, ease: 'out' },
  { t: 18.8, nome: 'Entra colado', p: [0, 17], h: 9.4, cy: 50, lean: 10, ...FIRME, ra: [40, -34], re: .8, la: [-78, -18], le: .6 },
  { t: 20, nome: '6. Gancho na costela', p: [0, 20], h: 9.6, cy: -44, lean: 12, tilt: 8, ml: 'costela', xl: 1, ra: [70, -14], re: .8, ease: 'in' },
  { t: 21.2, cy: -54, ra: [78, -18], re: .7, la: [-30, -10], le: .7, ease: 'out' },
  { t: 23, nome: '7. Gancho do outro lado', p: [0, 20], h: 9.6, cy: 44, lean: 12, tilt: -8, mr: 'costela', xr: 1, la: [-70, -10], le: .8, ease: 'in' },
  { t: 24.2, cy: 54, la: [-78, 0], le: .7, ra: [30, -10], re: .7, ease: 'out' },
  { t: 26, nome: '8. Esquerda no peito', p: [0, 21], h: 10.4, cy: -46, lean: 12, tilt: 4, ml: 'peito', xl: 1.02, ra: [70, -20], re: .8, ease: 'in' },
  { t: 27.2, cy: -56, ra: [72, -34], re: .7, la: [-30, -10], le: .7, ease: 'out' },
  { t: 29, nome: '9. Direita na barriga', p: [0, 21], h: 9.2, cy: 46, lean: 16, tilt: -4, mr: 'barriga', xr: 1.02, la: [-72, 4], le: .8, ease: 'in' },
  { t: 30.2, cy: 56, la: [-76, 14], le: .7, ra: [30, -20], re: .7, ease: 'out' },
  { t: 32, nome: '10. Cruzado na cara', p: [0, 22], h: 10.8, cy: -50, lean: 10, tilt: 4, ml: 'cara', xl: 1.06, ra: [52, -40], re: .7, ease: 'in' },
  { t: 33.4, cy: -58, h: 9.6, ease: 'out' },
  { t: 35.2, nome: 'Arma de baixo', h: 7.4, cy: -56, lean: 20, tilt: -6, ra: [40, -66], re: .5, la: [-36, -14], le: .8, hp: -14 },
  { t: 37, nome: '11. Gancho que levanta', p: [0, 24], h: 13, cy: 34, lean: -6, tilt: 0, fr: [-2.6, 1, -3.4], fl: [2.6, 0, 2], mr: 'queixo', xr: 1.12, la: [-56, -50], le: .6, hp: -20, ease: 'in' },
  { t: 38.4, h: 18, cy: 44, lean: -14, ...AR, kr: [-2.4, -11.8, -2.4], kl: [2.4, -10.4, 4], ra: [-6, 76], hp: -26, ease: 'out' },
  { t: 43, nome: 'Sobe junto e segura', p: [0, 26], h: 48, cy: -22, lean: 4, ...AR, kr: [-2.6, -11, -4.4], kl: [2.4, -9.8, 5], ml: 'peito', xl: 1, ra: [44, -20], re: .3, hp: 0, ease: 'out' },
  { t: 45.4, nome: 'Vira de costas', sv: 1, p: [0, 23], h: 52, yaw: -70, cy: -46, lean: 8, tilt: 0, kr: [-2.6, -11.4, 2.6], kl: [2.4, -10.4, -4], ra: [30, -20], la: [-30, -34], re: 0, le: .3, ease: 'inout' },
  { t: 49.4, nome: 'Recolhe a perna', p: [0, 20], h: 53, yaw: -205, cy: -36, lean: 10, tilt: -8, kr: [-3.2, -8, 7.4], kl: [2.2, -11.8, -1.6], ra: [30, -40], la: [-40, -30], ease: 'linear' },
  { t: CH, nome: '12. O chutão', p: [0, 17], h: 52, sv: 0, yaw: -278, cy: 4, lean: 0, tilt: -42, cr: 'peito', yr: 1.28, kl: [2.6, -11.2, -3.6], ra: [30, -46], la: [-70, 10], re: 0, le: 0, hp: 0, hz: -18, ease: 'in' },
  { t: CH + 1.4, h: 52, yaw: -284, tilt: -50, kr: [-13.4, 2.6, 0], kl: [2.6, -11, -4], ra: [36, -54], la: [-78, 20], ease: 'out' },
  { t: CH + 5, nome: 'Fica no ar', h: 49, yaw: -292, tilt: -42, kr: [-13, .6, 1], kl: [2.4, -11.2, -3], ra: [40, -44], la: [-72, 10], ease: 'linear' },
  { t: CH + 10, p: [0, 14], h: 30, yaw: -334, cy: 0, lean: 4, tilt: -8, hz: 0, kr: [-3.4, -11, 3], kl: [2.6, -10.4, -4.4], ra: [40, 6], la: [-44, 14], ease: 'in' },
  { t: CH + 13, p: [0, 12], h: 12, yaw: -352, lean: 8, tilt: 0, ar: 0, fr: [-3.6, 0, 3], fl: [3, 0, -4.6], ra: [34, -20], la: [-38, -14], ease: 'linear' },
  { t: CH + 15, nome: 'Pousa', p: [0, 12], h: 7.6, yaw: -360, lean: 20, hp: -10, ra: [36, -44], la: [-40, -34], ease: 'out' },
  { t: CH + 24, nome: 'Mão no bolso de novo', p: [0, 11], h: 11.8, yaw: -360, cy: 8, lean: -2, ...EM_PE, ra: SOLTO, la: BOLSO, hp: 2, ease: 'inout' },
  { t: CH + 48, ease: 'linear' },
];
const NO_CHAO = { ar: 0, gi: 0, ro: 0 }, BASE_B = { fr: [-3.8, 0, -5], fl: [2.8, 0, 4] };
const comboB = [
  { t: 0, p: [0, Z], ease: 'linear' },
  { t: .9, h: 11, cy: 26, lean: -16, tilt: -8, hx: 34, hz: -12, hp: -20, ra: [30, 6], la: [-20, 10], re: 0, le: 0, ease: 'out' },
  { t: 3, h: 10.8, cy: 10, lean: -6, tilt: 0, hx: 12, hz: 0, hp: -6, ra: [-20, 0], la: [16, -10], re: .4, le: .4 },
  { t: 4, ease: 'linear' },
  { t: 4.9, p: [0, Z + 2], h: 10.6, cy: -6, lean: 30, hx: 0, hp: 26, ra: [-12, -30], la: [12, -34], re: .3, le: .3, ease: 'out' },
  { t: 7, h: 10.6, cy: -4, lean: 20, hp: 4, ra: [-26, 16], la: [22, 20], re: .5, le: .5 },
  { t: 8, ease: 'linear' },
  { t: 8.9, p: [0, Z + 4], h: 9.8, cy: 20, lean: 14, tilt: -8, hx: 26, hz: -14, hp: 26, ra: [40, -36], la: [-24, -20], re: 0, le: 0, ease: 'out' },
  { t: 11, h: 10.4, cy: 6, lean: 6, tilt: 0, hx: 8, hz: 0, hp: 4, ra: [-22, 6], la: [30, 4], re: .5, le: .5 },
  { t: 12, ease: 'linear' },
  { t: 12.9, p: [0, Z + 6], h: 10.4, cy: -26, lean: 16, tilt: -18, hx: -10, hz: -8, hp: 16, ra: [-10, -40], la: [20, -50], re: .3, le: .3, ease: 'out' },
  { t: 15, h: 10.8, cy: -6, lean: 6, tilt: -4, hx: 0, hz: 0, hp: -2, ra: [18, -34], la: [-14, -30], re: .3, le: .3 },
  { t: 16, ease: 'linear' },
  { t: 16.9, p: [0, Z + 12], h: 10.8, cy: 34, lean: -24, tilt: -8, hx: 40, hz: -12, hp: -30, fr: [-3.6, 1.6, -8], fl: [2.8, 0, 7], ra: [44, 14], la: [-36, 20], re: 0, le: 0, ease: 'out' },
  { t: 19, p: [0, Z + 18], h: 10.2, cy: 8, lean: -4, tilt: 0, hx: 8, hz: 0, hp: -6, ...BASE_B, ra: [-26, -16], la: [24, -20], re: .5, le: .5 },
  { t: 20, ease: 'linear' },
  { t: 20.9, p: [0, Z + 18], h: 10, cy: -20, lean: 14, tilt: -20, hx: -8, hz: 6, hp: 16, ra: [-18, -20], la: [12, -52], ease: 'out' },
  { t: 23, cy: -8, lean: 12, tilt: -8, ease: 'inout' },
  { t: 23.9, h: 9.8, cy: 20, lean: 14, tilt: 20, hx: 8, hz: -6, hp: 18, ra: [-12, -52], la: [18, -20], ease: 'out' },
  { t: 26, cy: 6, lean: 8, tilt: 6, ease: 'inout' },
  { t: 26.9, p: [0, Z + 20], h: 10, cy: -14, lean: 22, tilt: 0, hx: 0, hz: 0, hp: 24, ra: [-16, -44], la: [16, -44], ease: 'out' },
  { t: 29, lean: 14, hp: 10, cy: -4, ease: 'inout' },
  { t: 29.9, p: [0, Z + 21], h: 10.6, cy: 10, lean: 34, hp: 28, ra: [-14, -30], la: [14, -30], ease: 'out' },
  { t: 32, lean: 14, hp: 0, cy: 2, h: 10.4, ra: [10, -60], la: [-10, -60], re: 0, le: 0, ease: 'inout' },
  { t: 32.9, p: [0, Z + 22], h: 10, cy: -34, lean: 0, tilt: 10, hx: -44, hz: 12, hp: -4, ra: [30, -30], la: [-50, -10], ease: 'out' },
  { t: 35.6, h: 9.6, cy: -10, lean: 16, tilt: 2, hx: -10, hz: 2, hp: 10, ra: [14, -70], la: [-16, -66] },
  { t: 37, p: [0, Z + 22], h: 10.6, cy: 0, lean: 6, tilt: 0, hx: 0, hz: 0, hp: 0, ease: 'linear' },
  { t: 37.9, h: 16, lean: -18, hp: -46, ...AR, kr: [-2.6, -11.8, 1.4], kl: [2.6, -11.4, 2.4], ra: [24, -50], la: [-24, -50], ease: 'out' },
  { t: 43, nome: '', p: [0, Z + 24], h: 52, gi: -10, lean: 0, hp: 0, kr: [-2.8, -11, 4], kl: [2.8, -9.6, 6], ra: [18, 6], la: [-20, 10], ease: 'out' },
  { t: 48, h: 55, gi: -6, lean: 14, hp: 8, ra: [-4, 0], la: [6, -4], kr: [-3, -10.2, 5.6], kl: [2.8, -11, 2], ease: 'linear' },
  { t: CH, h: 53, gi: 0, lean: 2, hp: -8, ra: [-10, 14], la: [10, 12], ease: 'linear' },
  { t: CH + .9, p: [0, Z + 36], h: 53, gi: 6, lean: 50, hp: 38, kr: [-2.6, -6, 10.2], kl: [2.6, -7.2, 9.4], ra: [-6, 6], la: [6, 6], ease: 'out' },
  { t: CH + 4, p: [0, Z + 190], h: 40, gi: -40, lean: 30, hp: 10, ease: 'linear' },
  { t: CH + 7, p: [0, Z + 340], h: 14, gi: -84, lean: 10, hp: -10, kr: [-3, -10.6, 5], kl: [3, -9, 7.6], ra: [40, 30], la: [-44, 26], ease: 'linear' },
  { t: CH + 7.5, h: 3, gi: -90, lean: 4, ease: 'linear' },
  { t: CH + 11, p: [0, Z + 455], h: 11, gi: -250, ra: [54, 10], la: [-58, 14], ease: 'linear' },
  { t: CH + 14, p: [0, Z + 520], h: 3, gi: -446, lean: 0, ease: 'linear' },
  { t: CH + 20, p: [0, Z + 560], h: 2.4, gi: -450, hp: -6, kr: [-3.2, -11.8, .6], kl: [3.2, -11.6, 1.4], ra: [62, -14], la: [-66, -6], ease: 'out' },
  { t: CH + 48, ease: 'linear' },
];
const guarda = { h: 11, yaw: 180, gi: 0, ro: 0, cy: -22, lean: 8, tilt: 0, ar: 0, ...BASE_B, ra: [-30, 18], re: .5, la: [-18, 12], le: .4, hp: 2, hx: 0, hz: 0 };
const PUXADO = { ar: 1, tilt: 0, hx: 0, hz: 0, re: 0, le: 0 };

const ENTRADAS = {
  perto: { T0: 15, A: [
    { t: 0, nome: 'Mão no bolso', p: [0, -34], h: 11.9, yaw: 0, cy: 8, lean: -2, ...EM_PE, ra: SOLTO, la: BOLSO, hp: 2 }, { t: 7, ease: 'linear' },
    { t: 9.4, nome: 'Tira a mão e entra', p: [0, -32], h: 9.6, cy: -20, lean: 16, fr: [-3, 0, -5], fl: [3, 0, 4], ra: [40, -50], re: .4, la: [-20, -50], le: .3, hp: -4 },
    { t: 13, nome: 'Arma o primeiro', p: [0, -10], h: 10, cy: -56, lean: 6, fr: [-3.6, 0, -6], fl: [3.2, 2, 5], ra: [58, -30], re: .9, la: [-20, -26], le: .7, hp: 0, ease: 'inout' },
  ], B: [
    { t: 0, p: [0, Z], ...guarda }, { t: 6, h: 10.6, ease: 'inout' }, { t: 11, h: 10.9, cy: -16, ease: 'inout' }, { t: 14, h: 10.4, lean: 0, hp: -4, ra: [-30, 34], la: [-14, 30], ease: 'out' } ] },
  longe: { T0: 30, A: [
    { t: 0, nome: 'Mão no bolso', p: [0, 0], h: 11.9, yaw: 0, cy: 8, lean: -2, ...EM_PE, ra: SOLTO, la: BOLSO, hp: 2 }, { t: 8, ease: 'linear' },
    { t: 11.4, nome: 'Azul na palma', h: 11.6, cy: 26, lean: 0, la: [-4, 4], le: 0, ra: SOLTO, hp: 0, ease: 'out' },
    { t: 17.6, cy: 28, h: 11.4, la: [-4, 6], ease: 'linear' },
    { t: 20, nome: 'Puxa', h: 10.4, cy: -10, lean: 4, ...FIRME, la: [-30, -20], le: .6, ra: [30, -40], re: .4, ease: 'out' },
    { t: 27.6, nome: 'Arma o primeiro', p: [0, -2], h: 10, cy: -56, lean: 4, ...FIRME, la: [-24, -24], le: .7, ra: [58, -30], re: .9, ease: 'inout' },
  ], B: [
    { t: 0, p: [0, 10 * BL], ...guarda }, { t: 8, h: 10.5, ease: 'inout' }, { t: 14, h: 9.8, lean: -6, hp: -4, ra: [-32, 32], la: [-20, 30], ease: 'out' }, { t: 18, h: 9.4, lean: -10, ease: 'linear' },
    { t: 19.6, p: [0, 9.4 * BL], h: 11.6, cy: 0, lean: 32, ...PUXADO, kr: [-2.6, -10.4, -5.8], kl: [2.6, -9.6, -7], ra: [30, 20], la: [-34, 26], hp: 26, ease: 'out' },
    { t: 24, p: [0, 5.6 * BL], h: 15, gi: 30, lean: 22, ra: [30, -76], la: [-34, -70], hp: -24, ease: 'in' },
    { t: 29, p: [0, Z + 9], h: 13, gi: 14, lean: 6, hp: -14, ease: 'linear' } ] },
};
// no soco 1 quem veio puxado chega do ar: cai em pé já apanhando
const golpesDo = T0 => [[0, 'mr', .8, .8], [4, 'ml', .6, .6], [8, 'mr', .8, .8], [12, 'ml', .6, .6], [16, 'mr', 1.6, 1.2], [20, 'ml', .4, .55], [23, 'mr', .4, .55], [26, 'ml', .4, .6], [29, 'mr', .5, .65], [32, 'ml', .8, .85], [37, 'mr', 2, 1.4], [CH, 'cr', 5, 2.6]].map(([t, m, hs, k]) => ({ t: t + T0, m, hs, k, q: 'A' }));
const some = (L, T0) => L.map(k => ({ ...k, t: +(k.t + T0).toFixed(2) }));
const cena = id => { const { T0, A, B } = ENTRADAS[id], b = some(comboB, T0); b[0] = id === 'longe' ? { ...b[0], h: 12.4, gi: 6, lean: 0, hp: -8 } : { ...b[0], ...NO_CHAO }; b[1] = { ...b[1], ...NO_CHAO, ...(id === 'longe' ? BASE_B : {}) }; return { id, T0, TC: T0 + CH, fim: T0 + CH + 48, A: [...A, ...some(comboA, T0)], B: [...B, ...b], golpes: golpesDo(T0) }; };
const api = { CENAS: [cena('perto'), cena('longe')], BL, CH }; if (typeof module !== 'undefined') module.exports = api; else root.CenaB = api;
})(typeof window !== 'undefined' ? window : globalThis);
