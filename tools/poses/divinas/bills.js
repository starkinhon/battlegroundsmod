// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Bills: as técnicas em poses-chave (t em ticks contados do aperto da tecla, 20 = 1 s). "nome" = entra na folha.
// Os ticks dos golpes são os do código (power/powers/bills) e não mudam. Ele flutua 3 px, como na pose parada dele.
(function (root) {
const AR = { hip: [0, 15, 0], fr: [-2, 3, -1.4], fl: [2, 3.6, .8] };
const TRAS = { ra: [42, -119], sr: [0, 0, -1.3], re: 0 }, TRAS_E = { la: [-42, -119], sl: [0, 0, -1.3], le: 0 };   // mãos nas costas
const COSTAS = { ...AR, ...TRAS, ...TRAS_E, yaw: 0, cy: 0, lean: -3, tilt: 0, hp: 6, xr: 1, xl: 1 };
const SOLTO = { sr: [0, 0, 0] };

const SKILLS = [
  { id: 'bills.destruction_energy', nome: 'Destruction Energy', tecla: 'Z', fim: 62, solta: 40, livre: 44,
    marcas: [{ t: 0, n: 'a bola nasce' }, { t: 14, n: 'bola cheia' }, { t: 40, n: 'arremessa', hit: 1 }],
    chaves: [
      { t: 0, ...COSTAS, ra: [40, -112] },
      { t: 3, nome: 'Tira a mão das costas', ...SOLTO, hip: [0, 13.6, 0], cy: -16, lean: 7, tilt: 3, ra: [30, -62], hp: 2, ease: 'out' },
      { t: 8, nome: 'Ergue sem esforço', hip: [0, 15.6, 0], cy: -8, lean: -7, tilt: -4, ra: [6, 88], sr: [-.8, 2.6, 0], xr: 1.08, hp: -14, fr: [-2, 3.2, -2.4], fl: [2, 4.6, 1.4], ease: 'inout' },
      { t: 11, lean: -9, ra: [4, 93], xr: 1, hp: -12, ease: 'out' },
      { t: 26, nome: 'Entediado', hip: [0, 15.2, 0], cy: -12, lean: -6, tilt: -7, ra: [8, 90], hp: 4, ease: 'inout' },
      { t: 38, cy: -20, lean: -12, tilt: -4, ra: [14, 98], hp: -4, ease: 'inout' },
      { t: 40, cy: -24, lean: -14, ra: [16, 102], ease: 'linear' },
      { t: 41, cy: 4, lean: 8, ra: [0, 56], xr: 1.15, hp: -6, ease: 'linear' },
      { t: 42, nome: 'Arremessa', sr: [0, 0, 0], hip: [0, 14.6, 3], cy: 26, lean: 24, tilt: 3, ra: [-14, 2], xr: 1.2, hp: -10, fr: [-2, 4.4, -3.4], fl: [2, 3.4, 1], ease: 'linear' },
      { t: 44, hip: [0, 14.3, 3.6], cy: 34, lean: 29, ra: [-20, -16], xr: 1, hp: -14, ease: 'out' },
      { t: 51, cy: 32, lean: 27, ra: [-19, -14], ease: 'linear' },
      { t: 62, nome: 'Já esqueceu', ...COSTAS, hip: [0, 15, 1], ease: 'inout' },
    ] },
  { id: 'bills.destruction_energy_chuva', nome: 'Destruction Energy: Chuva', tecla: 'Shift+Z', fim: 162, solta: 146, livre: 150,
    marcas: [{ t: 0, n: 'sobe' }, { t: 16, n: 'as bolas saem do corpo' }, { t: 66, n: 'primeiro tiro', hit: 1 }, { t: 144, n: 'último tiro', hit: 1 }],
    chaves: (() => {
      const k = [
        { t: 0, ...COSTAS, hip: [0, 13, 0], lean: 10, hp: -12 },
        { t: 4, nome: 'Sobe', hip: [0, 15.4, 0], lean: -4, hp: -22, fr: [-1.6, 3.2, -2.6], fl: [1.6, 3.4, -1.6], ease: 'out' },
        { t: 13, lean: 8, hp: 10, ra: [34, -100], la: [-34, -100], ease: 'inout' },
        { t: 16, nome: 'Solta a energia', ...SOLTO, sl: [0, 0, 0], lean: -14, hp: -24, ra: [62, -34], la: [-62, -34], fr: [-3, 3.6, -3.4], fl: [3, 5, 1.6], ease: 'in' },
        { t: 19, lean: -18, ra: [70, -22], la: [-70, -22], hp: -30, ease: 'out' },
        { t: 54, lean: -13, ra: [64, -28], la: [-64, -28], hp: -20, ease: 'inout' },
        { t: 62, nome: 'Uma mão basta', ...TRAS_E, cy: -20, lean: -6, tilt: -4, ra: [30, 66], hp: -2, fr: [-2, 3, -2.4], fl: [2, 4.4, .8], ease: 'inout' },
        { t: 65, cy: -22, ra: [32, 70], ease: 'linear' },
        { t: 67, nome: 'Manda atirar', cy: 22, lean: 14, tilt: 2, ra: [-10, -12], xr: 1.18, hp: 4, ease: 'in' },
        { t: 70, cy: 20, lean: 12, ra: [-8, -8], xr: 1, ease: 'out' },
      ];
      // rege os tiros: a mão varre de um lado pro outro, sem pressa
      [80, 92, 104, 116, 128].forEach((t, i) => k.push({ t, ...(i ? {} : { nome: 'Rege os tiros' }), cy: i % 2 ? 22 : 2, tilt: i % 2 ? 3 : -4, ra: i % 2 ? [-20, -14] : [26, -2], hp: i % 2 ? 4 : 0, ease: 'inout' }));
      k.push({ t: 140, cy: 20, tilt: 2, ra: [-10, -8], hp: 4, ease: 'inout' }, { t: 146, ra: [-10, -10], ease: 'linear' },
        { t: 162, nome: 'Plana', ...COSTAS, hp: 14, ease: 'inout' });
      return k;
    })() },
  { id: 'bills.destruction_bop', nome: 'Destruction Bop', tecla: 'X', fim: 138, livre: 124, some: [36, 42],
    marcas: [{ t: 0, n: 'surge na frente' }, { t: 8, n: 'trava o alvo' }, { t: 24, n: 'peteleco', hit: 1 }, { t: 42, n: 'volta por trás' }, { t: 106, n: 'tapa', hit: 1 }, { t: 114, n: 'alvo bate no chão', hit: 1 }],
    chaves: [
      { t: 0, ...COSTAS, lean: -8, hp: 8 },
      { t: 3, nome: 'Surge na cara dele', hip: [0, 14.8, 1], lean: 13, tilt: 9, hp: 2, fr: [-2, 3.4, -4], fl: [2, 4.2, -1.6], ease: 'out' },
      { t: 10, lean: 15, tilt: 11, hp: 3, ease: 'linear' },
      { t: 16, nome: 'Prepara o dedo', ...SOLTO, hip: [0, 15, 1.4], cy: -14, lean: 5, tilt: 4, ra: [2, -20], hp: 4, ease: 'inout' },
      { t: 22, cy: -18, lean: 4, ra: [4, -30], hp: 5, ease: 'linear' },
      { t: 24, nome: 'Peteleco', hip: [0, 15.2, 4.6], cy: 14, lean: 3, tilt: 0, ra: [-6, 20], xr: 1.18, hp: -8, ease: 'in' },
      { t: 26, cy: 18, lean: -3, ra: [-6, 40], xr: 1, hp: -22, ease: 'out' },
      { t: 30, nome: 'Olha subir', cy: 8, lean: -8, ra: [6, 20], hp: -44, ease: 'inout' },
      { t: 36, hip: [0, 15, 1], cy: 0, lean: -6, ...TRAS, hp: -48, ease: 'inout' },
      { t: 41, hip: [0, 15, -1], lean: 2, hp: 14, tilt: 0, fr: [-1.8, 3, -2], fl: [1.8, 4, .6], ease: 'linear' },
      { t: 44, nome: 'Volta por trás', lean: 6, tilt: -7, hp: 12, ease: 'out' },
      { t: 68, hip: [0, 15.4, -.6], lean: 5, tilt: -8, hp: 10, ease: 'inout' },
      { t: 80, ...SOLTO, hip: [0, 15.2, 0], cy: 0, ra: [18, -74], hp: 10, ease: 'inout' },
      { t: 97, nome: 'Encosta no ombro', hip: [0, 15, 1.4], cy: 8, lean: 10, tilt: -5, ra: [4, -30], hp: 8, ease: 'inout' },
      { t: 101, lean: 12, hp: 6, ease: 'linear' },
      { t: 104.4, nome: 'Arma o tapa', hip: [0, 15.8, -.6], cy: -34, lean: -8, tilt: 2, ra: [44, 52], sr: [-.6, 1.6, 0], hp: 6, ease: 'inout' },
      { t: 106, nome: 'Tapa', sr: [0, 0, 0], hip: [0, 14.2, 3], cy: 26, lean: 26, ra: [-14, -26], xr: 1.2, hp: 4, fr: [-2, 4.4, -6], fl: [2, 3.4, -2], ease: 'in' },
      { t: 108, hip: [0, 14, 3.4], cy: 42, lean: 31, ra: [-38, -54], xr: 1, hp: 6, ease: 'out' },
      { t: 116, cy: 40, lean: 29, hp: 14, ease: 'linear' },
      { t: 127, nome: 'Confere o estrago', ...COSTAS, lean: 12, hp: 26, ease: 'inout' },
      { t: 138, ...COSTAS, lean: 2, hp: 14, ease: 'inout' },
    ],
    // o alvo: parado no lugar, erguido pelo queixo, mole lá em cima, de cara no chão
    vitima: [
      { t: 0, face: 180, yaw: 180, hip: [0, 11.8, 0], fr: [3, 0, 1.4], fl: [-3, 0, -1.4], ra: [-4, -38], la: [10, -30], lean: 6 }, { t: 7, ease: 'linear' },
      { t: 9, hip: [0, 11.6, .6], lean: -7, hp: -8, ra: [20, -62], la: [-20, -62], ease: 'out' }, { t: 23.6, ease: 'linear' },
      { t: 25, hip: [0, 12, 0], lean: -30, hp: -56, ra: [40, -20], la: [-40, -20], fr: [2.4, 1, 1], fl: [-2.4, 1.6, -1], ease: 'out' },
      { t: 29, lean: -16, hp: -34, ra: [26, -72], la: [-26, -72], fr: [2.2, 0, 2], fl: [-2.2, .6, 0], ease: 'inout' },
      { t: 36, lean: -26, hp: -40, ra: [58, 4], la: [-58, 4], fr: [2.6, 1.4, -4], fl: [-2.6, .6, -1], ease: 'inout' },
      { t: 48, lean: 4, hp: 20, ra: [24, -66], la: [-24, -66], fr: [2.2, .2, 1.4], fl: [-2.2, 0, .4], ease: 'inout' },
      { t: 66, lean: 9, hp: 26, ra: [14, -80], la: [-14, -80], fr: [2.2, 0, .4], fl: [-2.2, .2, 1.6], ease: 'inout' },
      { t: 86, lean: 6, hp: 23, fr: [2.2, .2, 1.6], fl: [-2.2, 0, .6], ease: 'inout' },
      { t: 97, lean: 6, hp: 20, ease: 'inout' }, { t: 99, lean: 1, hp: -2, ra: [18, -72], la: [-18, -72], ease: 'out' }, { t: 105.4, ease: 'linear' },
      { t: 107, lean: 52, hp: 40, ra: [24, -140], la: [-24, -140], fr: [2.4, 3, 8], fl: [-2.4, 4.4, 7], ease: 'out' },
      { t: 112.6, lean: 84, hp: 50, hip: [0, 8, 0], ra: [40, -168], la: [-40, -168], fr: [2.4, 9, 11.8], fl: [-2.4, 11, 11.6], ease: 'inout' },
      { t: 114, hip: [0, 2.4, 0], lean: 89, hp: 74, ra: [70, 4], la: [-64, 8], fr: [3.4, 4, 11.6], fl: [-3.4, 6, 11], ease: 'in' },
      { t: 116, hip: [0, 3.6, 0], fr: [3.4, 7, 11], fl: [-3.4, 8.6, 10], ease: 'out' },
      { t: 121, hip: [0, 2.2, 0], ra: [66, 0], la: [-58, 0], fr: [3.6, 1.6, 12], fl: [-3.2, 1.8, 12], ease: 'in' }, { t: 138, ease: 'linear' },
    ] },
  { id: 'bills.destruction_sphere', nome: 'Esfera da Destruição', tecla: 'C', fim: 78, solta: 50, livre: 54,
    marcas: [{ t: 0, n: 'a esfera nasce' }, { t: 8, n: 'esfera pronta' }, { t: 50, n: 'solta', hit: 1 }],
    chaves: [
      { t: 0, ...COSTAS, ra: [40, -112] },
      { t: 3, nome: 'Tira uma mão', ...SOLTO, hip: [0, 14.4, 0], cy: -18, lean: 4, ra: [22, -72], hp: 4, ease: 'out' },
      { t: 6, nome: 'Estende o dedo', hip: [0, 15.4, .6], cy: 12, lean: 1, tilt: 3, ra: [-8, 2], xr: 1.1, hp: 0, ease: 'inout' },
      { t: 8, cy: 14, lean: -1, ra: [-9, 5], xr: 1, ease: 'out' },
      { t: 28, nome: 'Boceja por dentro', hip: [0, 15.8, .4], tilt: 8, hp: 4, ra: [-9, 3], fr: [-2, 3.8, -2], fl: [2, 4.6, 1], ease: 'inout' },
      { t: 47, hip: [0, 15.2, .2], cy: 8, tilt: 3, hp: 0, ra: [-4, 4], ease: 'inout' },
      { t: 50, cy: -2, lean: -4, ra: [6, 20], ease: 'inout' },
      { t: 51.5, nome: 'Um toque e pronto', hip: [0, 15, 2.6], cy: 20, lean: 12, tilt: 0, ra: [-12, -4], xr: 1.2, hp: -4, fr: [-2, 3.6, -4], fl: [2, 3.6, -1], ease: 'in' },
      { t: 53.5, cy: 24, lean: 14, ra: [-14, -14], xr: 1, ease: 'out' },
      { t: 60, cy: 23, lean: 13, ease: 'linear' },
      { t: 69, nome: 'Vira de lado', hip: [0, 15.2, .6], cy: -26, lean: -5, tilt: -5, ...TRAS, hp: 2, ease: 'inout' },
      { t: 78, ...COSTAS, ease: 'inout' },
    ] },
  { id: 'bills.hakai_bola', nome: 'Hakai (bola)', tecla: 'V', fim: 122, livre: 96,
    marcas: [{ t: 0, n: 'a bola cresce' }, { t: 96, n: 'a bola parte', hit: 1 }],
    chaves: [
      { t: 0, ...COSTAS },
      { t: 6, nome: 'Fecha os olhos', hip: [0, 14.4, 0], lean: 5, hp: 18, ease: 'inout' },
      { t: 14, ...SOLTO, cy: -12, lean: 1, ra: [30, -30], hp: 6, ease: 'inout' },
      { t: 24, nome: 'Ergue a palma', hip: [0, 15.6, 0], cy: -8, lean: -7, tilt: -3, ra: [8, 84], sr: [-.8, 2.4, 0], hp: -18, fr: [-2, 3.2, -2.4], fl: [2, 4.8, 1], ease: 'inout' },
      { t: 58, hip: [0, 16.2, 0], lean: -9, ra: [5, 90], hp: -24, fr: [-2, 3.8, -3], fl: [2, 5, .6], ease: 'inout' },
      { t: 82, nome: 'Escolhe o alvo', hip: [0, 15.6, 0], cy: -14, lean: -7, tilt: -6, ra: [10, 92], hp: 2, ease: 'inout' },
      { t: 92, cy: -20, lean: -11, ra: [16, 98], hp: 0, ease: 'inout' },
      { t: 95, cy: -21, lean: -12, ease: 'linear' },
      { t: 97, nome: 'Manda buscar', sr: [0, 0, 0], hip: [0, 14.8, 2.4], cy: 20, lean: 12, tilt: 0, ra: [-10, 4], xr: 1.15, hp: -2, fr: [-2, 3.8, -4.4], fl: [2, 3.6, -1], ease: 'in' },
      { t: 99, cy: 25, lean: 15, ra: [-13, -6], xr: 1, ease: 'out' },
      { t: 108, cy: 23, lean: 13, ra: [-12, -4], ease: 'linear' },
      { t: 122, nome: 'Espera', ...COSTAS, ease: 'inout' },
    ] },
  { id: 'bills.hakaizinho', nome: 'Hakaizinho', tecla: 'Shift+V', fim: 26, livre: 12,
    marcas: [{ t: 8, n: 'faísca sai', hit: 1 }],
    chaves: [
      { t: 0, ...COSTAS, ra: [36, -96] },
      { t: 3.5, nome: 'Arma o dedo', ...SOLTO, hip: [0, 14.6, -1], cy: -26, lean: -4, tilt: 4, ra: [-26, 24], sr: [1.2, -1, .8], hp: 4, ease: 'out' },
      { t: 6.6, nome: 'Segura', cy: -30, lean: -6, ra: [-28, 30], ease: 'linear' },
      { t: 8, nome: 'Estala', sr: [0, 0, 0], hip: [0, 15, 2], cy: 20, lean: 9, tilt: 0, ra: [-10, 14], xr: 1.1, hp: 0, fr: [-2, 3.8, -4], fl: [2, 3.6, -.6], ease: 'in' },
      { t: 10, cy: 26, lean: 6, ra: [-8, 26], xr: 1, ease: 'out' },
      { t: 16, cy: 24, lean: 6, ra: [-8, 23], ease: 'linear' },
      { t: 26, ...COSTAS, hip: [0, 15, .6], ease: 'inout' },
    ] },
  { id: 'bills.destruction_touch', nome: 'Planetary Destruction', tecla: 'B', fim: 150, livre: 34,
    marcas: [{ t: 0, n: 'sobe' }, { t: 30, n: 'solta a bolinha', hit: 1 }, { t: 71, n: 'toca o chão', hit: 1 }, { t: 96, n: 'pilares de luz' }, { t: 126, n: 'explosão', hit: 1 }],
    chaves: [
      { t: 0, ...COSTAS, hip: [0, 13, 0], lean: 8, hp: -14 },
      { t: 4, nome: 'Sobe de mãos nas costas', hip: [0, 15.4, 0], lean: -2, hp: 4, fr: [-1.6, 3.2, -1.6], fl: [1.6, 3.4, -.8], ease: 'out' },
      { t: 15, lean: 3, hp: 18, ease: 'inout' },
      { t: 21, nome: 'Aponta pra baixo', ...SOLTO, hip: [0, 15.2, .6], cy: 10, lean: 10, tilt: 3, ra: [-4, -46], hp: 26, fr: [-2, 3.4, -3.4], fl: [2, 4.2, -.8], ease: 'inout' },
      { t: 27, cy: 6, lean: 7, ra: [0, -30], hp: 24, ease: 'inout' },
      { t: 28.6, ra: [0, -28], ease: 'linear' },
      { t: 30, nome: 'Deixa cair', hip: [0, 14.4, 1.6], cy: 18, lean: 21, ra: [-6, -60], xr: 1.15, hp: 34, fr: [-2, 4.2, -5], fl: [2, 3.6, -2.4], ease: 'in' },
      { t: 32, cy: 20, lean: 24, ra: [-6, -68], xr: 1, hp: 38, ease: 'out' },
      { t: 42, cy: 19, lean: 22, ease: 'linear' },
      { t: 54, nome: 'Assiste de cima', ...COSTAS, lean: 7, hp: 34, ease: 'inout' },
      { t: 90, hip: [0, 15.8, 0], lean: 5, tilt: 5, hp: 32, fr: [-2, 3.8, -2.2], fl: [2, 4.6, .4], ease: 'inout' },
      { t: 125, hip: [0, 15.2, 0], lean: 6, tilt: 2, hp: 33, ease: 'inout' },
      { t: 128, nome: 'O clarão', hip: [0, 16, -1], lean: -8, tilt: 0, hp: 14, fr: [-2.4, 4, 1.4], fl: [2.4, 5, 3], ease: 'out' },
      { t: 138, lean: -5, hp: 18, ease: 'inout' },
      { t: 150, ...COSTAS, ease: 'inout' },
    ] },
];
// a mão nas costas acompanha o tronco: tronco pra frente, braço mais pra trás
for (const k of SKILLS) { const v = { ra: null, la: null, lean: 0 }; for (const c of k.chaves) { for (const n in v) if (c[n] !== undefined) v[n] = c[n]; for (const n of ['ra', 'la']) if (v[n] && v[n][1] === -119) c[n] = [v[n][0], -119 - v.lean * .95]; } }
// O Destruction Bop vira três clipes: ele surgindo (0,4 s em que dá pra defender), o golpe (a partir do tick em que o
// alvo trava) e o alvo, que fica no chão até sair do buraco.
function EXPORTA(grava, B, T) {
  const A = SKILLS.find(k => k.id === 'bills.destruction_bop'), TRAVA = 8, quando = t => TRAVA + t;
  grava('bills.bop_surge', A.chaves, 10, { mira: false, reto: true });
  grava('bills.bop', A.chaves, A.fim - TRAVA, { quando, livre: A.livre - TRAVA, mira: false, reto: true });
  grava('bills.bop_alvo', A.vitima, 156, { quando, raiz: () => new T.Vector3(), mira: false, reto: true });
  return [A.id];
}
const api = { EXPORTA, SKILLS, COSTAS }; if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
