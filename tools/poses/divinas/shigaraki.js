// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Shigaraki: as técnicas em poses-chave (t em ticks contados do aperto da tecla, 20 = 1 s). "nome" = entra na folha.
// Os ticks dos golpes são os do código (power/powers/shigaraki) e não mudam. CLIPES = um por arquivo do jogo.
// Referências (mangá e anime). CLARAS: a investida = corpo quase deitado, o braço da decadência esticado na frente com os
// cinco dedos abertos; a decadência no chão = curvado, a palma aberta colada no chão, o rosto pra frente; o roubo de
// individualidade = a mão aberta na altura do rosto da vítima, o outro braço jogado pra trás; a mania dele = coçar o
// pescoço; os dedos nas costas = curvado, a cabeça caída, os braços largados e abertos. SEM pose clara: Onda Sônica,
// Regeneração e o poder roubado (só melhorados, com a corcunda e as mãos em garra dele).
(function (root) {
const PARADO = { hip: [0, 11.9, 0], fr: [-2.2, 0, .6], fl: [2.2, 0, -.6], ra: [30, -84], la: [-30, -84], yaw: 0, cy: 0, lean: 0, tilt: 0, hp: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0 };
const FIM = { ...PARADO, ease: 'inout' };
const CURVO = { hip: [0, 11.3, 0], fr: [-2.8, 0, -2], fl: [2.8, 0, 2], cy: 0, lean: 14, tilt: 0, ra: [30, -76], la: [-30, -76], re: .1, le: .1, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], hp: -4 };
const COCA = { la: [44, 38], le: 1 }; // a mão esquerda no pescoço
const treme = (a, b, P, f, passo = 3) => { const l = []; for (let t = a, i = 0; t <= b + .01; t += passo, i++) l.push({ t, ...f(i % 2 ? 1 : -1, (t - a) / (b - a), P), ease: 'inout' }); return l; };

// ---- Z: abaixa (0 a 5), dispara (5 a 11), a mão chega no 11 ----
const BOTE = [
  { t: 0, ...PARADO },
  { t: 3.6, nome: 'Abaixa feito bicho', hip: [0, 8, -1.4], fr: [-3.2, 0, -5.4], fl: [3, 0, 4.4], cy: -26, lean: 44, tilt: 4, ra: [52, -60], re: .5, la: [-8, -58], le: .2, hp: -18, ease: 'out' },
  { t: 5, hip: [0, 7.6, -1.8], cy: -30, lean: 47, ease: 'linear' },
  { t: 7, nome: 'Dispara', hip: [0, 9.4, 1], fr: [-2.6, 3, -10.4], fl: [2.6, 1, 6.4], cy: 4, lean: 50, tilt: 0, ra: [30, -6], re: .4, la: [-54, -30], hp: -34, ease: 'inout' },
  { t: 9, fr: [-2.4, 1, 6.6], fl: [2.6, 3.4, -10], cy: 14, lean: 44, ra: [18, 10], re: .2, la: [-70, -16], hp: -30, ease: 'inout' }];
const TAPA = { hip: [0, 6.2, 1], fr: [-3.8, 0, -8.6], fl: [3.8, 0, 8.4], yaw: 0, cy: 18, lean: 56, tilt: 0, ra: [8, -62], xr: 1.12, re: 0, la: [-78, 8], le: .1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], hp: -34 };
const empurra = (a, b) => treme(a, b, TAPA, (s, u, P) => ({ hip: [0, 6.2 - .25 * (s + 1), 1 + .5 * s], lean: P.lean + 1.6 * s, cy: P.cy + 2 * s, la: [P.la[0], P.la[1] + 5 * s], hp: P.hp - 1.5 * s }), 5);

const CLIPES = {
  'shig.toque': [...BOTE,
    { t: 11, nome: 'Os cinco dedos', hip: [0, 10.4, -3], fr: [-2.8, 0, -9], fl: [2.8, 0, 2.4], cy: 28, lean: 18, ra: [24, 6], re: 0, xr: 1.04, la: [-74, -22], hp: -14, ease: 'in' },
    { t: 12.4, xr: .98, lean: 20, ease: 'out' },
    { t: 18, nome: 'Olha desmanchar', lean: 17, tilt: 6, ra: [23, 4], la: [-60, -44], hp: -8, ease: 'inout' }, { t: 29, lean: 16, tilt: 8, ra: [22, 2], ease: 'linear' },
    { t: 35, nome: 'Puxa a mão', hip: [0, 11.2, 0], fr: [-2.8, 0, -4], fl: [2.8, 0, 3], cy: 10, lean: 14, tilt: 4, ra: [6, -26], re: .5, la: [-34, -70], hp: 4, ease: 'inout' }, { t: 49, ...FIM }],
  'shig.toque_erra': [...BOTE,
    { t: 10, hip: [0, 8.6, .6], cy: 0, lean: 34, ra: [10, 66], re: 0, la: [-70, -10], hp: -26, ease: 'inout' },
    { t: 11, nome: 'A palma racha o chão', hip: [0, 6, 1.6], fr: [-2.8, 1.4, -9], fl: [3.6, 0, 8.8], cy: 24, lean: 58, tilt: -4, ra: [16, -64], xr: 1.16, la: [-80, 24], hp: -30, ease: 'in' },
    { t: 12.6, hip: [0, 5.6, 1.6], lean: 62, xr: 1.06, ease: 'out' }, { t: 17, nome: 'A rachadura corre', hip: [0, 6, 1.4], lean: 58, xr: 1.12, la: [-76, 10], hp: -38, ease: 'inout' }, { t: 32, lean: 56, ease: 'linear' },
    { t: 39, nome: 'Desgruda', hip: [0, 9.6, 0], fr: [-2.8, 0, -4.6], fl: [3, 0, 4.4], cy: 8, lean: 26, tilt: 0, ra: [20, -62], xr: 1, re: .2, la: [-30, -66], hp: -10, ease: 'inout' }, { t: 49, ...FIM }],

  // ---- X: puxa o ar até o tick 6 e grita ----
  'shig.grito': [
    { t: 0, ...PARADO },
    { t: 4.6, nome: 'Puxa o ar', hip: [0, 10.8, -1.6], fr: [-2.8, 0, -4], fl: [2.8, 0, 2.6], cy: 0, lean: -16, ra: [30, -30], la: [-30, -30], re: .9, le: .9, hp: 10, ease: 'out' },
    { t: 5.4, lean: -18, ease: 'linear' },
    { t: 6.6, nome: 'Grita', hip: [0, 9.8, 1.8], fr: [-3.4, 0, -5], fl: [3.4, 0, 5.4], lean: 24, ra: [96, -34], la: [-96, -34], re: 0, le: 0, hp: -26, ease: 'in' },
    ...treme(9, 30, 0, (s, u) => ({ lean: 26 + s * 1.3 - 4 * u, cy: s * 1.6, ra: [98 + s * 2, -32 + s * 4], la: [-98 + s * 2, -32 - s * 4], hp: -27 + s * 1.6 }), 3),
    { t: 35, nome: 'Acaba o fôlego', hip: [0, 10.8, 0], fr: [-2.8, 0, -2.6], fl: [2.8, 0, 2.6], cy: 0, lean: 20, ra: [22, -74], la: [-22, -74], hp: 12, ease: 'inout' }, { t: 43, ...FIM }],

  // ---- C: o tapa no 6 e a palma colada enquanto as mãos correm por baixo do chão ----
  'shig.tapa': [
    { t: 0, ...PARADO },
    { t: 4.4, nome: 'Ergue a mão', hip: [0, 11, -1], fr: [-3.2, 0, -3.4], fl: [3.2, 0, 2.8], cy: -22, lean: -6, ra: [8, 118], sr: [0, 1, 0], la: [-26, -10], hp: 4, ease: 'out' },
    { t: 5, cy: -24, ease: 'linear' },
    { t: 6, nome: 'Tapa no chão', ...TAPA, hip: [0, 5.8, 1.2], lean: 59, xr: 1.14, hp: -26, ease: 'in' }, { t: 8, ...TAPA, ease: 'out' },
    { t: 11, nome: 'Guia por baixo', ...TAPA, ease: 'linear' }, ...empurra(12, 37),
    { t: 41, nome: 'Solta o chão', hip: [0, 9.8, 0], fr: [-3, 0, -4], fl: [3, 0, 4], cy: 6, lean: 24, ra: [18, -66], xr: 1, la: [-30, -66], hp: -8, ease: 'inout' }, { t: 45, ...FIM }],
  'shig.tapa_sai': [{ t: 0, ...TAPA }, { t: 4, nome: 'Solta o chão', hip: [0, 9.8, 0], fr: [-3, 0, -4], fl: [3, 0, 4], cy: 6, lean: 24, ra: [18, -66], xr: 1, la: [-30, -66], hp: -8, ease: 'inout' }, { t: 9, ...FIM }],

  // ---- B: coça o pescoço olhando (0 a 8), chega no 13, suga até o 36 ----
  'shig.absorver': [
    { t: 0, ...PARADO },
    { t: 3, nome: 'Coça o pescoço', ...CURVO, cy: 14, tilt: 9, ...COCA, hp: -2, ease: 'out' }, { t: 4.4, la: [47, 33], ease: 'inout' }, { t: 5.8, la: [43, 40], ease: 'inout' },
    { t: 8, nome: 'Arma', hip: [0, 9.6, -1.4], fr: [-3, 0, -5], fl: [3, 0, 4], cy: -28, lean: 26, tilt: 0, ra: [54, -34], re: .7, la: [-14, -30], le: .2, hp: -12, ease: 'inout' },
    { t: 10.4, hip: [0, 9.6, 1], fr: [-2.6, 3, -10], fl: [2.8, 0, 6], cy: 6, lean: 36, ra: [22, 2], re: .3, la: [-60, -24], hp: -22, ease: 'inout' },
    { t: 13, nome: 'Agarra o poder', hip: [0, 10.4, -.4], fr: [-3.2, 0, -7], fl: [3.2, 0, 4], cy: 26, lean: 16, ra: [14, 14], re: 0, xr: 1.1, la: [-84, -20], le: 0, hp: -8, ease: 'in' },
    ...treme(15, 33, 0, (s, u) => ({ xr: 1.03, lean: 14 - 10 * u + s, cy: 26 - 8 * u + s, ra: [13 - 4 * u + s * 1.6, 13 + s * 2], la: [-80 + 14 * u, -24 - s * 3], hp: -8 + 4 * u }), 2.25),
    { t: 34.6, xr: 1.08, lean: 8, ease: 'inout' },
    { t: 36, nome: 'Arranca', hip: [0, 10.8, -1.4], cy: -20, lean: -8, ra: [4, 4], xr: 1, re: .75, la: [-40, -44], hp: 4, ease: 'in' },
    { t: 41, nome: 'Fecha a mão', hip: [0, 11.2, -.6], cy: -12, lean: -4, tilt: 5, ra: [-4, 10], re: .8, la: [-34, -66], hp: 6, ease: 'out' }, { t: 45, ease: 'linear' }, { t: 51, ...FIM, ease: 'inout' }],
  'shig.usar': [
    { t: 0, ...PARADO }, { t: 1.2, cy: -14, lean: 6, ra: [30, -30], re: .5, la: [-20, -60], ease: 'out' },
    { t: 2.4, nome: 'Abre a mão', hip: [0, 11, 1], fr: [-2.8, 0, -4], fl: [2.8, 0, 4], cy: 24, lean: 8, ra: [24, 2], re: 0, xr: 1.12, la: [-54, -46], hp: -4, ease: 'in' },
    { t: 4, cy: 14, lean: -2, xr: 1, ra: [16, 14], ease: 'out' }, { t: 7, cy: 20, lean: 4, ra: [21, 3], ease: 'inout' }, { t: 12, ease: 'linear' }, { t: 19, ...FIM }],
};

// ---- Shift+Z: o braço direito renasce (tick 8 ao 62) ----
const DOR = { hip: [0, 10, -.6], fr: [-3.4, 0, -4.4], fl: [3.4, 0, 3.6], yaw: 0, cy: -20, lean: 25, tilt: 7, ra: [40, -52], re: 0, la: [80, 13], le: .5, sr: [0, 0, 0], sl: [0, 0, 1.4], xr: 1, xl: 1, hp: 8 };
CLIPES['shig.regen'] = [
  { t: 0, ...PARADO }, { t: 5, nome: 'Segura o ombro', ...DOR, ease: 'out' },
  // uma batida do coração a cada 13 ticks (1,55 por segundo, igual à vinheta)
  ...[8, 20.9, 33.8].flatMap((t, i) => [{ t, ...DOR, ra: [40 + i * 5, -52 + i * 5], ease: 'inout' }, { t: t + 1.4, lean: 29, hip: [0, 9.6, -.6], hp: 14, ease: 'out' }, { t: t + 4, lean: 25 - i, hip: [0, 10, -.6], ra: [44 + i * 5, -46 + i * 5], hp: 8, ease: 'inout' }]),
  { t: 44, nome: 'O braço volta', ...DOR, lean: 20, ra: [58, -26], hp: 2, ease: 'inout' },
  { t: 50, hip: [0, 10.4, -.4], cy: -8, lean: 8, tilt: 0, ra: [66, -6], la: [-10, -40], sl: [0, 0, 0], hp: -8, ease: 'inout' },
  { t: 56, nome: 'Estica os dedos', hip: [0, 11, 0], cy: 8, lean: -8, ra: [52, 12], xr: 1.08, la: [-44, -56], le: .2, hp: -18, ease: 'inout' },
  { t: 62, nome: 'Fecha a mão nova', hip: [0, 11.2, 0], cy: -12, lean: 6, ra: [0, 12], xr: 1, re: .8, la: [-34, -70], hp: 8, ease: 'in' }, { t: 72, lean: 5, ra: [-2, 15], ease: 'inout' }, { t: 89, ...FIM }];

// ---- V: os tentáculos nascem das costas no tick 10 e varrem no 84 e no 100 ----
const LARGADO = { hip: [0, 10.8, 0], fr: [-3.4, 0, -1.6], fl: [3.4, 0, 1.6], yaw: 0, cy: 0, lean: 16, tilt: 0, ra: [84, -40], la: [-84, -40], re: 0, le: 0, hp: -4 };
CLIPES['shig.tentaculos'] = [
  { t: 0, ...PARADO }, { t: 7, nome: 'Se encolhe', hip: [0, 8.8, -.6], fr: [-3.4, 0, -1.6], fl: [3.4, 0, 1.6], lean: 46, ra: [-34, -30], la: [34, -30], re: .5, le: .5, hp: 22, ease: 'out' }, { t: 9, lean: 50, hip: [0, 8.4, -.6], ease: 'linear' },
  { t: 10.6, nome: 'As costas estouram', hip: [0, 10.6, .8], lean: -14, ra: [96, 8], la: [-96, 8], re: 0, le: 0, hp: -30, ease: 'in' }, { t: 18, lean: -16, ra: [98, 12], la: [-98, 12], hp: -34, ease: 'inout' },
  { t: 30, nome: 'Solto, elas lutam por ele', ...LARGADO, ease: 'inout' },
  ...treme(42, 74, 0, (s, u) => ({ lean: 16 + s * 1.6, tilt: s * 3, cy: s * 4, ra: [84, -40 + s * 4], la: [-84, -40 + s * 4], hp: -4 - s * 2 }), 8),
  { t: 80, nome: 'Junta pra varrer', cy: -34, lean: 10, tilt: 0, ra: [80, -4], la: [30, -8], hp: -2, ease: 'inout' }, { t: 82.6, cy: -37, ease: 'linear' },
  { t: 86, nome: 'Varre', cy: 34, lean: 18, ra: [-8, 2], la: [-80, -30], hp: -6, ease: 'inout' }, { t: 92, cy: 38, ra: [-16, 0], ease: 'out' },
  { t: 98.4, cy: 40, la: [-86, -2], ease: 'inout' },
  { t: 102, nome: 'Varre de volta', cy: -34, lean: 18, ra: [80, -30], la: [8, 2], ease: 'inout' }, { t: 108, cy: -38, la: [16, 0], ease: 'out' },
  { t: 120, ...LARGADO, ease: 'inout' },
  ...treme(130, 154, 0, (s, u) => ({ lean: 17 + s * 1.6, tilt: s * 3, cy: s * 4, ra: [84 - 14 * u, -42 - 8 * u], la: [-84 + 14 * u, -42 - 8 * u], hp: -4 - s * 2 }), 8),
  { t: 164, nome: 'Recolhe', hip: [0, 10.6, 0], lean: 28, tilt: 0, cy: 0, ra: [24, -72], la: [-24, -72], hp: 14, ease: 'inout' }, { t: 185, ...FIM }];

// ---- Shift+V: a mão (a esquerda, onde o efeito nasce) toca o chão no 30 e fica até o 192 ----
const FIMM = { hip: [0, 6, -.6], fr: [-3.6, 0, 9.4], fl: [3.4, 1.6, -10.4], yaw: 0, cy: -20, lean: 54, tilt: 0, la: [-60, -72], xl: 1.08, le: 0, ra: [72, 6], re: .1, xr: 1, sr: [0, 0, 0], sl: [0, 0, 0], hp: -36 };
CLIPES['shig.fim'] = [
  { t: 0, ...PARADO }, { t: 9, nome: 'Põe o joelho', hip: [0, 6.6, 0], fr: [-3.4, 0, 9.4], fl: [3.2, 1.4, -9.4], lean: 14, ra: [34, -60], la: [-30, -50], hp: 10, ease: 'inout' },
  { t: 20, nome: 'Mostra a mão', hip: [0, 7, -.6], cy: 16, lean: -10, la: [-8, 108], sl: [0, 1, 0], ra: [40, -52], hp: -8, ease: 'inout' }, { t: 27, cy: 19, lean: -13, la: [-10, 114], hp: -4, ease: 'inout' },
  { t: 30, nome: 'Os cinco dedos no chão', ...FIMM, hip: [0, 5.6, -.6], lean: 55, hp: -24, ease: 'in' }, { t: 33, ...FIMM, ease: 'out' },
  { t: 44, nome: 'Tudo some', ...FIMM, ease: 'linear' },
  ...treme(50, 186, 0, (s, u) => ({ lean: 54 + s * 1.4, cy: -20 + s * 1.2, ra: [72 - 24 * u, 6 - 40 * u + s * 3], hp: -36 + 6 * u - s * 2 }), 8),
  { t: 192, ...FIMM, ra: [48, -34], hp: -30, ease: 'inout' },
  { t: 202, nome: 'Levanta', hip: [0, 9.6, 0], fr: [-3, 0, 4.4], fl: [3, 0, -4.6], cy: 0, lean: 24, ra: [26, -72], la: [-22, -70], xl: 1, hp: 6, ease: 'inout' },
  { t: 212, hip: [0, 11.6, 0], fr: [-2.6, 0, 1.6], fl: [2.6, 0, -1.6], lean: 2, tilt: 5, hp: -4, ease: 'inout' }, { t: 220, ease: 'linear' }, { t: 231, ...FIM }];

// ---- quem apanha ----
const PE = { hip: [0, 11.9, 0], fr: [-2.2, 0, .8], fl: [2.2, 0, -.8], ra: [30, -84], la: [-30, -84] };
const PENDURA = [{ t: 0, ...PE }, { t: 1.4, hip: [0, 11, -.6], lean: -16, ra: [50, -20], la: [-50, -20], hp: -26, fr: [-2.8, 0, 2], fl: [2.8, 0, -3], ease: 'out' },
  ...Array.from({ length: 7 }, (_, i) => ({ t: 4 + i * 3, cy: (i % 2 ? 1 : -1) * 4, lean: -14 + (i % 2) * 3, ra: [44, -10 + (i % 2) * 8], la: [-44, -4 - (i % 2) * 8], hp: -28 + (i % 2) * 4, ease: 'inout' })),
  { t: 27, hip: [0, 6, 0], fr: [-3, 1, -9], fl: [3, 1, -9], lean: 40, cy: 0, ra: [16, -80], la: [-16, -80], hp: 40, ease: 'inout' }, { t: 60, ease: 'linear' }];
const fimDe = n => CLIPES[n][CLIPES[n].length - 1].t, SO = n => ({ chaves: CLIPES[n], fim: fimDe(n) });
const SKILLS = [
  { id: 'shig.toque', nome: 'Toque da Decadência', tecla: 'Z', ...SO('shig.toque'), marcas: [{ t: 5, n: 'dispara' }, { t: 11, n: 'encosta', hit: 1 }] },
  { id: 'shig.toque_erra', nome: 'Toque que errou', tecla: 'Z, sem ninguém na frente', ...SO('shig.toque_erra'), marcas: [{ t: 5, n: 'dispara' }, { t: 11, n: 'a palma no chão', hit: 1 }, { t: 34, n: 'a rachadura para' }] },
  { id: 'shig.grito', nome: 'Onda Sônica', tecla: 'X', ...SO('shig.grito'), marcas: [{ t: 6, n: 'grita', hit: 1 }] },
  { id: 'shig.tapa', nome: 'Mãos do Chão', tecla: 'C', ...SO('shig.tapa'), marcas: [{ t: 6, n: 'tapa no chão', hit: 1 }, { t: 7, n: 'as mãos correm' }, { t: 37, n: 'acaba a corrida' }] },
  { id: 'shig.tapa_sai', nome: 'Solta o chão', tecla: 'C, quando pegou alguém', ...SO('shig.tapa_sai'), marcas: [{ t: 0, n: 'agarrou' }] },
  { id: 'shig.absorver', nome: 'Absorver', tecla: 'B', ...SO('shig.absorver'), marcas: [{ t: 8, n: 'dispara' }, { t: 13, n: 'puxa o poder', hit: 1 }, { t: 36, n: 'roubou', hit: 1 }] },
  { id: 'shig.usar', nome: 'Poder roubado', tecla: 'B de novo', ...SO('shig.usar'), marcas: [{ t: 2, n: 'sai da mão', hit: 1 }] },
  { id: 'shig.regen', nome: 'Regeneração', tecla: 'Shift+Z', ...SO('shig.regen'), marcas: [{ t: 8, n: 'começa a curar' }, { t: 62, n: 'braço novo' }] },
  { id: 'shig.tentaculos', nome: 'Tentáculos de Mãos', tecla: 'V', ...SO('shig.tentaculos'), marcas: [{ t: 10, n: 'saem das costas', hit: 1 }, { t: 84, n: 'varrida', hit: 1 }, { t: 100, n: 'varrida', hit: 1 }] },
  { id: 'shig.fim', nome: 'Fim do Mundo', tecla: 'Shift+V', ...SO('shig.fim'), marcas: [{ t: 30, n: 'toca o chão', hit: 1 }, { t: 192, n: 'levanta' }] },
];
// tick em que andar já corta a pose (quando a técnica solta o corpo)
const LIVRE = { toque: 24, toque_erra: 24, grito: 36, absorver: 38, usar: 12, regen: 66, fim: 193 };
const EXPORTA = grava => { for (const n in CLIPES) grava(n, CLIPES[n], fimDe(n), { livre: LIVRE[n.split('.')[1]] }); return SKILLS.map(k => k.id); };
const api = { SKILLS, CLIPES, PARADO, PE, PENDURA, fimDe, EXPORTA }; if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
