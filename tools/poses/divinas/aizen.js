// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Aizen: as técnicas em poses-chave (t em ticks contados do aperto da tecla, 20 = 1 s). "nome" = entra na folha.
// Os ticks dos golpes são os do código (power/powers/aizen) e não mudam. Ele quase não se mexe: uma mão resolve.
// Referências (anime e mangá). CLARAS: Um Dedo = de pé, reto, a mão ESQUERDA erguida com um dedo na lâmina, a direita
// descansando no punho da espada; Black Box (contra o Komamura) = a mão esquerda aberta pra cima na altura do peito, dedos pro
// alto; Hado 99 = braços bem abertos, peito pra fora, cabeça baixa, e depois um braço em arco por cima da cabeça com o outro
// esticado; Reiatsu = parado, braços baixos um pouco abertos; Hogyoku = casulo em pé e depois a forma nova de braços abertos.
// SEM pose clara: Raikoho, Sokatsui, Danku e Fragor (só melhorados). O Kyoka não tem pose de propósito.
(function (root) {
const PARADO = { hip: [0, 11.9, 0], fr: [-2.4, 0, .8], fl: [2.4, 0, -1], ra: [34, -82], la: [-34, -82], yaw: 0, cy: 4, lean: -2, tilt: 0, hp: -2, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0 };
const COSTAS = { la: [-146, -58], sl: [0, 0, -.6] };       // a mão esquerda atrás das costas
const PUNHO = { ra: [44, -66], sr: [0, 0, -.4] };          // a direita descansando do lado, no punho da espada
const DIR_F = { fr: [-2.8, 0, 3.4], fl: [2.8, 0, -3] }, ESQ_F = { fr: [-2.8, 0, -2.6], fl: [2.6, 0, 2.6] };

const SKILLS = [
  { id: 'aizen.black_box', nome: 'Black Box', tecla: 'Z segurado', fim: 118, solta: 60, livre: 70,
    marcas: [{ t: 0, n: 'a caixa começa a subir' }, { t: 6, n: 'já pode soltar' }, { t: 60, n: 'solta e a caixa fecha' }, { t: 66, n: 'as lanças entram', hit: 1 }, { t: 97, n: 'desaba', hit: 1 }],
    chaves: [
      { t: 0, ...PARADO, la: [-20, -60] },
      { t: 5, nome: 'Palma pra cima', ...PUNHO, ...ESQ_F, cy: -22, lean: -3, tilt: -2, la: [-6, -22], hp: 2, ease: 'out' },
      { t: 7, la: [-6, -20], ease: 'linear' },
      { t: 34, nome: 'A caixa cresce', cy: -25, lean: -5, tilt: -3, la: [-8, 12], hp: -4, ease: 'inout' },
      { t: 58, nome: 'Até o alto', hip: [0, 11.8, -.6], cy: -28, lean: -8, tilt: -4, la: [-10, 38], hp: -10, ease: 'inout' },
      { t: 60, ease: 'linear' },
      { t: 64.6, la: [-6, 46], lean: -9, ease: 'inout' },
      { t: 66, nome: 'Fecha a mão', hip: [0, 11.5, .8], cy: -34, lean: 7, tilt: 2, la: [-26, -10], xl: 1.08, hp: 4, ease: 'in' },
      { t: 68, lean: 8, la: [-26, -15], xl: 1, ease: 'out' },
      { t: 90, lean: 7, ease: 'linear' },
      { t: 95.4, nome: 'Segura', cy: -20, lean: 2, la: [16, -8], hp: 0, ease: 'inout' },
      { t: 97, nome: 'Varre de lado', hip: [0, 11.7, 0], cy: -36, lean: -3, tilt: -3, la: [-84, -16], xl: 1.06, hp: -4, ease: 'in' },
      { t: 98.6, la: [-92, -20], xl: 1, ease: 'out' },
      { t: 105, la: [-90, -24], ease: 'linear' },
      { t: 118, ...PARADO, ease: 'inout' },
    ] },
  { id: 'aizen.raikoho', nome: 'Raikoho', tecla: 'C', fim: 40, livre: 20,
    marcas: [{ t: 0, n: 'o raio junta na mão' }, { t: 14, n: 'dispara', hit: 1 }],
    chaves: [
      { t: 0, ...PARADO },
      { t: 4, nome: 'Ergue a mão', ...COSTAS, ...DIR_F, hip: [0, 11.7, -.6], cy: 20, lean: -3, tilt: 2, ra: [-8, 26], hp: 0, ease: 'out' },
      { t: 10, nome: 'O raio junta', hip: [0, 11.5, -1.2], cy: -6, lean: -6, tilt: 3, ra: [-8, 0], sr: [0, 0, -2.6], hp: 3, ease: 'inout' },
      { t: 12.8, cy: -10, lean: -7, ease: 'linear' },
      { t: 14, nome: 'Raikoho', hip: [0, 11.3, 1.4], cy: 40, lean: 9, tilt: 0, ra: [31, 2], sr: [0, 0, .8], xr: 1.18, hp: -4, ease: 'in' },
      { t: 15.6, nome: 'O tranco', hip: [0, 11.4, -.2], cy: 28, lean: -7, tilt: 3, ra: [22, 24], sr: [0, .4, -.6], xr: 1, ease: 'out' },
      { t: 24, lean: -5, ra: [22, 18], ease: 'linear' },
      { t: 40, ...PARADO, ...{ fr: [-2.6, 0, 1.8], fl: [2.6, 0, -1.4] }, ease: 'inout' },
    ] },
  { id: 'aizen.sokatsui', nome: 'Sokatsui', tecla: 'Shift+X', fim: 30, livre: 12,
    marcas: [{ t: 0, n: 'aperta' }, { t: 3, n: 'o fogo sai' }, { t: 5, n: 'começa a acertar', hit: 1 }, { t: 11, n: 'o fogo se solta' }],
    chaves: [
      { t: 0, ...PARADO, ra: [10, -70] },
      { t: 1.6, ...COSTAS, ...DIR_F, hip: [0, 11.6, -.4], cy: -16, lean: 0, ra: [-52, -30], hp: 0, nome: 'Recolhe', ease: 'out' },
      { t: 3, nome: 'Joga o fogo', hip: [0, 11.1, 1.6], cy: 34, lean: 10, tilt: 0, ra: [27, 4], sr: [0, 0, .6], xr: 1.16, hp: -4, ease: 'in' },
      { t: 4.6, cy: 40, lean: 12, ra: [32, 8], xr: 1, ease: 'out' },
      { t: 11, nome: 'Mantém', hip: [0, 11.1, 1], cy: 36, lean: 8, ra: [28, 2], ease: 'inout' },
      { t: 13, nome: 'Solta a chama', cy: 24, lean: 2, tilt: 2, ra: [46, 24], sr: [0, 0, 0], ease: 'out' },
      { t: 17, ra: [50, 18], ease: 'linear' },
      { t: 30, ...PARADO, fr: [-2.6, 0, 1.8], fl: [2.6, 0, -1.4], ease: 'inout' },
    ] },
  { id: 'aizen.um_dedo', nome: 'Um Dedo', tecla: 'B, contra um golpe de perto', fim: 62,
    marcas: [{ t: 0, n: 'levanta o dedo' }, { t: 3, n: 'pronto até 0,65 s' }, { t: 8, n: 'o golpe para no dedo' }, { t: 23, n: 'some' }, { t: 25, n: 'surge atrás' }, { t: 38, n: 'a espada fecha' }, { t: 40, n: 'o corte aparece', hit: 1 }],
    // ticks 0 a 23: aizen.um_dedo (o jogo congela 11 no golpe); 25 em diante: aizen.dedo_atras
    chaves: [
      { t: 0, ...PARADO, bl: [34, 19] },
      { t: 3, nome: 'Um dedo', ...PUNHO, ...{ fr: [-2.6, 0, -1.4], fl: [2.4, 0, 1.6] }, hip: [0, 12, 0], cy: -26, lean: -3, tilt: -2, la: [-10, 22], bl: [36, -24], hp: 0, ease: 'out' },
      { t: 8, nome: 'O golpe para', lean: -3, ease: 'linear' },
      { t: 23.9, nome: 'Nem se mexe', lean: -4, hp: 3, ease: 'linear' },
      { t: 24, hip: [0, 10.4, 1], fr: [-3, 0, 4.4], fl: [3, 0, -4.6], cy: 34, lean: 13, tilt: 4, ra: [74, -28], bl: [112, -4], la: [-120, -44], hp: 4, ease: 'linear' },
      { t: 26, nome: 'Já cortou', hip: [0, 10.4, 1.4], ra: [78, -30], bl: [120, -8], ease: 'out' },
      { t: 30, hip: [0, 10.8, 1.2], cy: 28, lean: 9, ra: [58, -34], bl: [66, 10], ease: 'inout' },
      { t: 33, cy: 8, lean: 5, ra: [2, -26], bl: [-30, 24], la: [-70, -60], ease: 'inout' },
      { t: 36.4, nome: 'Guarda a espada', hip: [0, 11.7, .2], fr: [-2.6, 0, 2], fl: [2.6, 0, -2], cy: -8, lean: 2, tilt: -2, ra: [-48, -26], bl: [-158, -14], la: [-22, -64], sr: [0, 0, 1.2], hp: 8, ease: 'inout' },
      { t: 38, nome: 'Clique', cy: -16, lean: 4, ra: [-66, -46], bl: [-160, -20], la: [-10, -58], ease: 'in' },
      { t: 40, nome: 'O corte aparece', hip: [0, 11.9, 0], lean: 0, hp: -2, ease: 'out' },
      { t: 50, lean: -1, hp: -4, ease: 'linear' },
      { t: 62, ...PARADO, bl: [34, 19], fr: [-2.6, 0, 2], fl: [2.6, 0, -2], ease: 'inout' },
    ],
    vitima: [
      { t: 0, face: 180, yaw: 180, hip: [0, 11, 0], fr: [-3, 0, 3], fl: [3, 0, -3], cy: -20, ra: [130, -10], la: [-20, 0], lean: 4 },
      { t: 6, cy: -40, lean: 0, ra: [140, 10], ease: 'inout' }, { t: 8, hip: [0, 10.6, -2.4], cy: 40, lean: 20, ra: [38, -2], la: [-70, -40], xr: 1.1, ease: 'in' },
      { t: 38, xr: 1, lean: 19, ease: 'linear' }, { t: 40, ease: 'linear' },
      { t: 41.5, hip: [0, 12, 0], cy: 0, lean: -40, hp: -40, ra: [20, 60], la: [-20, 60], fr: [-3, 3, 6], fl: [3, 5, 5], ease: 'out' }, { t: 62, lean: -56, ease: 'linear' },
    ] },
  { id: 'aizen.danku', nome: 'Danku', tecla: 'B, contra uma técnica', fim: 44, livre: 8,
    marcas: [{ t: 0, n: 'o vidro sobe e segura' }, { t: 8, n: 'já pode agir' }, { t: 27, n: 'o vidro quebra' }, { t: 32, n: 'acaba' }],
    chaves: [
      { t: 0, ...PARADO, la: [-24, -50] },
      { t: 2, nome: 'Mão aberta', ...PUNHO, ...{ fr: [-2.8, 0, -2.2], fl: [2.6, 0, 2.2] }, hip: [0, 11.7, .4], cy: -34, lean: 2, tilt: -2, la: [-28, 10], xl: 1.1, hp: 0, ease: 'in' },
      { t: 4, nome: 'O vidro segura', hip: [0, 11.7, -.4], lean: -4, la: [-28, 18], xl: 1, ease: 'out' },
      { t: 10, lean: -3, la: [-28, 14], ease: 'inout' },
      { t: 26, nome: 'Espera', cy: -30, lean: -3, tilt: -3, la: [-25, 11], hp: 3, ease: 'inout' },
      { t: 28, nome: 'Baixa a mão', cy: -16, lean: 0, la: [-44, -18], hp: -2, ease: 'out' },
      { t: 44, ...PARADO, ease: 'inout' },
    ] },
  { id: 'aizen.reiatsu', nome: 'Reiatsu', tecla: 'Shift+B segurado', fim: 84, solta: 50, livre: 62,
    marcas: [{ t: 0, n: 'a pressão começa' }, { t: 15, n: 'o chão afunda' }, { t: 40, n: 'afunda de novo' }, { t: 50, n: 'solta e explode', hit: 1 }],
    chaves: [
      { t: 0, ...PARADO },
      { t: 3, nome: 'Baixa a cabeça', hip: [0, 11.6, 0], cy: 0, lean: 5, ra: [20, -84], la: [-20, -84], hp: 14, ease: 'out' },
      { t: 8, nome: 'Abre as mãos', hip: [0, 11.6, 0], fr: [-3.2, 0, 1], fl: [3.2, 0, -1], lean: -4, ra: [66, -58], la: [-66, -58], hp: 2, ease: 'inout' },
      { t: 26, lean: -7, ra: [72, -48], la: [-72, -48], hp: -6, ease: 'inout' },
      { t: 40, nome: 'O peso aumenta', lean: -10, hip: [0, 11.6, -.4], ra: [78, -38], la: [-78, -38], hp: -11, ease: 'inout' },
      { t: 50, lean: -11, ra: [80, -34], la: [-80, -34], hp: -12, ease: 'linear' },
      { t: 51.6, nome: 'Explode', hip: [0, 10.9, .4], fr: [-3.2, 0, 1], fl: [3.2, 0, -1], lean: 6, ra: [96, 6], la: [-96, 6], xr: 1.08, xl: 1.08, hp: 4, ease: 'in' },
      { t: 53.5, lean: -8, hip: [0, 11.4, -.4], ra: [104, 14], la: [-104, 14], xr: 1, xl: 1, hp: -8, ease: 'out' },
      { t: 61, lean: -7, ra: [102, 8], la: [-102, 8], ease: 'linear' },
      { t: 70, nome: 'Baixa os braços', lean: -3, ra: [70, -56], la: [-70, -56], hp: -4, ease: 'inout' },
      { t: 84, ...PARADO, fr: [-3.2, 0, 1], fl: [3.2, 0, -1], ease: 'inout' },
    ] },
  { id: 'aizen.hogyoku', nome: 'Evolução do Hogyoku', tecla: 'V', fim: 104, livre: 62,
    marcas: [{ t: 0, n: 'o Hogyoku acende' }, { t: 14, n: 'os fios enrolam' }, { t: 55, n: 'o casulo estoura', hit: 1 }, { t: 56, n: 'já pode andar' }],
    chaves: [
      { t: 0, ...PARADO },
      { t: 6, nome: 'A mão no Hogyoku', hip: [0, 11.8, 0], cy: 8, lean: 4, ra: [-46, -8], re: .7, la: [-34, -74], hp: 14, ease: 'out' },
      { t: 12, lean: 6, hp: 16, ease: 'inout' },
      { t: 18, nome: 'Os fios enrolam', hip: [0, 11.8, 0], fr: [-2, 0, .2], fl: [2, 0, -.2], cy: 0, lean: 3, ra: [-40, -4], re: .7, la: [40, -14], le: .7, hp: 18, ease: 'inout' },
      { t: 44, nome: 'Dentro do casulo', lean: 5, hp: 22, ease: 'inout' },
      { t: 53.4, nome: 'Encolhe', hip: [0, 11, 0], lean: 14, ra: [-44, -14], la: [44, -24], hp: 28, ease: 'inout' },
      { t: 55, nome: 'Renasce', hip: [0, 11.8, 0], fr: [-3.2, 0, .8], fl: [3.2, 0, -.8], lean: -14, re: 0, le: 0, ra: [92, 14], la: [-92, 14], xr: 1.1, xl: 1.1, hp: -24, ease: 'in' },
      { t: 57, lean: -17, ra: [102, 22], la: [-102, 22], xr: 1, xl: 1, hp: -28, ease: 'out' },
      { t: 66, lean: -15, ra: [100, 16], la: [-100, 16], ease: 'linear' },
      { t: 78, nome: 'Olha a própria mão', cy: 12, lean: 0, tilt: 2, ra: [-4, 10], la: [-50, -72], hp: 4, ease: 'inout' },
      { t: 88, ra: [-4, 14], hp: 2, ease: 'linear' },
      { t: 104, ...PARADO, fr: [-3, 0, .8], fl: [3, 0, -.8], ease: 'inout' },
    ] },
  { id: 'aizen.fragor', nome: 'Fragor', tecla: 'V na forma do Hogyoku', fim: 56, livre: 24,
    marcas: [{ t: 0, n: 'a estrela nasce na mão' }, { t: 19, n: 'joga' }, { t: 35, n: 'explode', hit: 1 }],
    chaves: [
      { t: 0, ...PARADO },
      { t: 4, nome: 'Mão pro alto', ...ESQ_F, hip: [0, 11.8, 0], cy: 10, lean: -5, tilt: -3, ra: [8, 84], sr: [-.4, 1.2, 0], la: [-70, -50], hp: -10, ease: 'out' },
      { t: 13, nome: 'A estrela cresce', cy: 16, lean: -8, tilt: -4, ra: [18, 88], la: [-74, -40], hp: -14, ease: 'inout' },
      { t: 17.4, nome: 'Arma o arremesso', hip: [0, 11.3, -1.6], cy: -14, lean: -13, tilt: -5, ra: [-10, 112], la: [-20, -6], hp: 4, ease: 'inout' },
      { t: 19, nome: 'Joga', hip: [0, 11, 2.2], cy: 36, lean: 14, tilt: 3, ra: [30, 6], sr: [0, 0, .8], xr: 1.18, la: [-100, -44], hp: -6, ease: 'in' },
      { t: 21, cy: 44, lean: 18, ra: [28, -24], xr: 1, ease: 'out' },
      { t: 28, lean: 17, ease: 'linear' },
      { t: 36, nome: 'Vê explodir', hip: [0, 11.8, 0], cy: 12, lean: -5, tilt: 2, ra: [56, -62], sr: [0, 0, 0], la: [-56, -62], hp: -8, ease: 'inout' },
      { t: 44, lean: -6, ease: 'linear' },
      { t: 56, ...PARADO, fr: [-2.6, 0, -1.6], fl: [2.6, 0, 1.6], ease: 'inout' },
    ] },
  { id: 'aizen.hado99', nome: 'Hado 99', tecla: 'Shift+V na forma do Hogyoku', fim: 122, livre: 95,
    marcas: [{ t: 0, n: 'recita e o chão racha' }, { t: 40, n: 'os dragões saem' }, { t: 88, n: 'os dragões caem', hit: 1 }],
    chaves: [
      { t: 0, ...PARADO },
      { t: 7, nome: 'Recita', hip: [0, 11.8, 0], cy: 12, lean: 3, ra: [-22, 26], re: .5, ...{ la: [-40, -66] }, hp: 14, ease: 'out' },
      { t: 18, lean: 5, hp: 16, ease: 'inout' },
      { t: 34, nome: 'O chão racha', hip: [0, 11.2, 0], fr: [-3.6, 0, 1.4], fl: [3.6, 0, -1.4], cy: 0, lean: 11, re: 0, ra: [44, -60], la: [-44, -60], hp: 14, ease: 'inout' },
      { t: 38, lean: 13, hip: [0, 10.9, 0], ease: 'linear' },
      { t: 40.4, nome: 'Os dragões saem', hip: [0, 11.6, 0], lean: -11, ra: [88, 8], la: [-88, 8], xr: 1.08, xl: 1.08, hp: 2, ease: 'in' },
      { t: 43, lean: -13, ra: [96, 12], la: [-96, 12], xr: 1, xl: 1, hp: 6, ease: 'out' },
      { t: 54, lean: -11, ra: [94, 6], la: [-94, 6], ease: 'inout' },
      { t: 66, nome: 'Rege os dragões', hip: [0, 11.4, .6], cy: 16, lean: -4, tilt: 7, ra: [34, 74], sr: [-.6, 1, 0], la: [-94, 4], hp: 0, ease: 'inout' },
      { t: 82, nome: 'Segura lá em cima', cy: 6, lean: -11, tilt: 4, ra: [26, 88], la: [-70, 40], hp: -8, ease: 'inout' },
      { t: 86.2, lean: -12, ease: 'linear' },
      { t: 88, nome: 'Manda cair', hip: [0, 10.7, 1.6], cy: 18, lean: 18, tilt: 0, ra: [16, -14], sr: [0, 0, .6], xr: 1.12, la: [-112, -30], hp: -8, ease: 'in' },
      { t: 90, lean: 21, ra: [14, -26], xr: 1, ease: 'out' },
      { t: 100, lean: 19, ease: 'linear' },
      { t: 122, ...PARADO, fr: [-3, 0, 1.4], fl: [3, 0, -1.4], ease: 'inout' },
    ] },
];
// Um Dedo vira dois clipes (o congelamento do golpe é do jogo) e as técnicas seguradas, segurando + soltando.
function EXPORTA(grava) {
  const de = id => SKILLS.find(k => k.id === id), corte = (nome, A, t0, fim, o) => grava(nome, A.chaves, fim, { quando: t => t0 + t, ...o });
  let A = de('aizen.black_box');
  corte(A.id, A, 0, 59.5);
  corte('aizen.black_box_fecha', A, 60, A.fim - 60, { livre: 10 });
  A = de('aizen.reiatsu');
  corte(A.id, A, 0, 50);
  corte('aizen.reiatsu_explode', A, 50, A.fim - 50, { livre: 12 });
  A = de('aizen.um_dedo');
  const pe = { fr: [-2.6, 0, -1.4], fl: [2.4, 0, 1.6] };
  grava(A.id, [A.chaves[0], A.chaves[1], { t: 18, lean: -4, hp: 3, ease: 'linear' }, { t: 28, ...PARADO, ...pe, bl: [34, 19], ease: 'inout' }], 28, { livre: 13, espada: true });
  corte('aizen.dedo_atras', A, 25, A.fim - 25, { livre: 21, espada: true });
  return ['aizen.black_box', 'aizen.reiatsu', 'aizen.um_dedo'];
}
const api = { EXPORTA, SKILLS, PARADO }; if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
