// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Saitama: as técnicas em poses-chave (t em ticks contados do aperto da tecla, 20 = 1 s). "nome" = entra na folha.
// Os ticks dos golpes são os do código (power/powers/opm) e não mudam. CLIPES = um por arquivo do jogo.
// A ideia: no modo normal ele luta entediado (corpo solto, quase sem preparar, a mão livre largada); no Modo Sério o
// corpo inteiro entra no golpe.
// Referências (mangá e anime). CLARAS: Soco Sério = arma com o punho direito alto atrás da cabeça e a base bem aberta, e
// no soco o ombro direito passa muito à frente, o tronco gira e tomba, e o punho esquerdo fica fechado na cintura; Socos
// Consecutivos = passada larga, o corpo todo inclinado pra cima do alvo, um ombro por vez; Espirro = cabeça lá atrás e
// depois o corpo dobrado pra frente; Virada de Mesa = agachado com as duas mãos enfiadas no chão e os braços jogados pra
// cima; Saltos Laterais = agachado de lado, as pernas abertas, repetido. SEM pose clara: Gancho, Chute, Counter, Soco
// Normal, Pulo e a batida do Omnidirecional (só melhorados).
(function (root) {
const PARADO = { hip: [0, 11.9, 0], fr: [-2.2, 0, .6], fl: [2.2, 0, -.6], ra: [30, -84], la: [-30, -84], yaw: 0, cy: 0, lean: 0, tilt: 0, hp: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0 };
const FIM = { ...PARADO, ease: 'inout' };
const BASE = { yaw: 0, tilt: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0 };
const PASSO = (h, z) => +(z + Math.sqrt(139 - h * h)).toFixed(1);   // o pé onde a perna alcança esticada
const MOLE = { ...BASE, hip: [0, 11.7, 0], fr: [-2.6, 0, -1.8], fl: [2.6, 0, 1.8] };
const CINTURA = { la: [-128, -52], le: .8 };                         // punho esquerdo fechado na cintura
const FUNDO = { ...BASE, hip: [0, 6, .6], fr: [-3.8, 0, -8.8], fl: [3.8, 0, 10], cy: 34, lean: 54, tilt: -4, ra: [48, -58], xr: 1.16, la: [-128, 26], hp: -30 }; // punho no chão

// ---- Z: 30 socos do tick 6 ao 32, um ombro por vez; o último no 32,5 ----
const PASSADA = { ...BASE, hip: [0, 10, 1.6], fr: [-3.2, 0, -4.6], fl: [3, 0, 7.6] };
const socos = [{ t: 0, ...PARADO }, { t: 4.6, nome: 'Chega sem pressa', ...PASSADA, cy: -26, lean: 8, ra: [110, -42], re: .5, la: [-30, -40], hp: -2, ease: 'out' }];
for (let t = 6.4, i = 0; t < 29; t += 1.9, i++) { const d = i % 2 ? -1 : 1, u = (t - 6) / 24; socos.push({ t: +t.toFixed(1), nome: i === 4 ? 'Um ombro por vez' : undefined, ...PASSADA, hip: [0, 10 - .7 * u + .2 * d, 1.6 + 1 * u], cy: 27 * d, lean: 16 + 8 * u, tilt: -4 * d, ra: d > 0 ? [27, 1] : [128, -36], re: d > 0 ? 0 : .4, la: d > 0 ? [-128, -36] : [-27, 1], le: d > 0 ? .4 : 0, xr: d > 0 ? 1.1 : 1, xl: d > 0 ? 1 : 1.1, hp: -12 - 4 * u, ease: 'inout' }); }
socos.push({ t: 30.6, nome: 'Guarda o último', ...PASSADA, hip: [0, 10, -.4], fl: [3, 0, 5.6], cy: -44, lean: 2, tilt: 3, ra: [138, -8], re: .2, la: [-40, -4], hp: 0, ease: 'inout' },
  { t: 32.4, nome: 'O último', ...PASSADA, hip: [0, 9, 3], fl: [3, 0, PASSO(9, 3)], cy: 46, lean: 25, tilt: -3, ra: [46, 2], xr: 1.16, ...CINTURA, hp: -14, ease: 'in' },
  { t: 33.8, xr: 1, lean: 22, ease: 'out' }, { t: 39, ease: 'linear' }, { t: 48, ...FIM });

// ---- o clipe do Pulo: o tamanho do voo muda com a distância, então a batida é outro clipe (começa 2 ticks antes) ----
const VOO = { ...BASE, hip: [0, 11.5, 0], fr: [-2.8, 3.4, -7.4], fl: [2.8, 5.6, 5.6], cy: -40, lean: 14, tilt: 4, ra: [130, 58], re: .2, la: [-30, 4], hp: -8 };
const BATIDA = 2;

// ---- X sério: 15 saltos do 23 ao 62, um a cada 2,6; agacha quando cai e abre as pernas no ar ----
const saltos = [{ t: 0, ...PARADO }, { t: 8, ease: 'linear' }, { t: 14, nome: 'O rosto muda', ...MOLE, lean: 4, hp: 8, ra: [36, -74], la: [-36, -74], ease: 'inout' },
  { t: 20.6, nome: 'Agacha de lado', ...BASE, hip: [-1.2, 8.4, 0], fr: [-9, 0, 1], fl: [8, 0, -1], cy: -14, lean: 24, tilt: 10, ra: [64, -50], re: .3, la: [-50, -30], hp: -18, ease: 'out' }, { t: 23, hip: [-1.2, 8, 0], lean: 26, ease: 'linear' }];
for (let i = 0; i < 15; i++) { const d = i % 2 ? 1 : -1, a = 23 + i * 2.6; // d: pra que lado ele vai
  saltos.push({ t: +(a + 1.2).toFixed(1), nome: i === 4 ? 'No ar' : undefined, ...BASE, hip: [d * .8, 11.4, 0], fr: [d < 0 ? -9 : -3.4, d < 0 ? 4 : 2.6, d < 0 ? 0 : -3], fl: [d > 0 ? 9 : 3.4, d > 0 ? 4 : 2.6, d > 0 ? 0 : -3], cy: d * 10, lean: 18, tilt: -d * 16, ra: [70, d < 0 ? 4 : -40], la: [-70, d > 0 ? 4 : -40], hp: -16, ease: 'inout' },
    { t: +(a + 2.6).toFixed(1), nome: i === 5 ? 'Cai e já sai' : undefined, ...BASE, hip: [d * 1.2, 8.2, 0], fr: [-8.6, 0, d], fl: [8.6, 0, -d], cy: d * 14, lean: 26, tilt: -d * 9, ra: [64, -52], re: .3, la: [-64, -52], le: .3, hp: -20, ease: 'inout' }); }
const ATRAS = { ...BASE, hip: [0, 9, 3.2], fr: [-3.6, 0, -5.6], fl: [3.4, 0, PASSO(9, 3.2)], cy: 50, lean: 26, tilt: -4, ra: [50, 2], ...CINTURA, hp: -14 };
saltos.push({ t: 63.4, nome: 'Já está nas costas', ...ATRAS, hip: [0, 9.6, -1.4], fl: [3.4, 0, 5], cy: -46, lean: 2, tilt: 3, ra: [138, 4], re: .2, la: [-46, 0], le: 0, hp: 0, ease: 'inout' },
  { t: 64.6, nome: 'O soco', ...ATRAS, xr: 1.16, ease: 'in' }, { t: 66, ...ATRAS, xr: 1.04, lean: 24, ease: 'out' }, { t: 69.4, ease: 'linear' }, { t: 70.6, hip: [0, 8.7, 3.6], lean: 29, xr: 1.12, ease: 'out' }, { t: 74, ...ATRAS, ease: 'inout' },
  { t: 98, lean: 21, ease: 'linear' }, { t: 112, nome: 'Endireita', ...MOLE, cy: 6, lean: 4, ra: [30, -76], la: [-30, -78], ease: 'inout' }, { t: 133, ...FIM });

// ---- Z sério: o Soco Sério ----
const SERIO = { ...BASE, hip: [0, 7.8, 2.4], fr: [-4.4, 0, -6.4], fl: [4.2, 0, PASSO(7.8, 2.4)], cy: 62, lean: 30, tilt: -9, ra: [62, 1], sr: [0, 0, 1.6], ...CINTURA, hp: -14 };
const mesaPega = { ...BASE, hip: [0, 6.4, -2.6], fr: [-8, 0, 4], fl: [8, 0, 4], lean: 58, ra: [3, -57], la: [-3, -57], xr: 1.24, xl: 1.24, hp: -44 };

const CLIPES = {
  'opm.socos': socos,
  // ---- X: o gancho pega no 7 ----
  'opm.gancho': [
    { t: 0, ...PARADO }, { t: 4.6, nome: 'Abaixa um pouco', ...BASE, hip: [0, 8.6, -.6], fr: [-3, 0, -4], fl: [3, 0, 5], cy: -36, lean: 20, tilt: 6, ra: [110, -62], re: .2, la: [-30, -34], hp: -16, ease: 'out' }, { t: 5.8, hip: [0, 8.2, -.8], cy: -40, ease: 'linear' },
    { t: 7, nome: 'Gancho', ...BASE, hip: [0, 11.6, 2.6], fr: [-2.6, 1.2, -2], fl: [2.8, 0, 3.6], cy: 42, lean: -10, tilt: -6, ra: [16, 72], xr: 1.16, sr: [0, 1.4, 0], la: [-90, -62], hp: -22, ease: 'in' },
    { t: 8.4, hip: [0, 11.9, 2.6], ra: [8, 80], xr: 1, lean: -13, ease: 'out' }, { t: 14, nome: 'Olha subir', hp: -34, lean: -11, ease: 'inout' }, { t: 18, ease: 'linear' }, { t: 28, ...FIM }],
  // ---- C: o chute acerta no 6 ----
  'opm.chute': [
    { t: 0, ...PARADO }, { t: 3.4, nome: 'Recolhe o joelho', ...BASE, hip: [0, 11.6, -.4], fl: [1.6, 0, -.4], fr: [-2.4, 5.4, -5.4], cy: 20, lean: 4, tilt: 3, ra: [60, -56], la: [-40, -50], hp: 0, ease: 'out' }, { t: 4.8, fr: [-2.6, 6, -6.4], cy: 24, ease: 'linear' },
    { t: 6, nome: 'Chute', ...BASE, hip: [0, 11.8, 1.4], fl: [1.4, 0, -.4], fr: [-1, 14.4, 11.6], cy: -30, lean: -24, tilt: 0, ra: [120, -46], la: [-30, -30], hp: 16, ease: 'in' },
    { t: 7.4, fr: [-1, 15.4, 11.2], lean: -27, ease: 'out' }, { t: 12, nome: 'Segura a perna', lean: -23, fr: [-1, 13.6, 11.8], ease: 'inout' }, { t: 18, nome: 'Baixa sem pressa', ...BASE, hip: [0, 11.4, 1], fr: [-2.6, 0, 4], fl: [2, 0, -1.8], cy: -8, lean: 2, ra: [40, -74], la: [-30, -76], hp: 0, ease: 'inout' }, { t: 28, ...FIM }],
  // ---- B: espera a pancada por 16 ticks ----
  'opm.counter_espera': [
    { t: 0, ...PARADO }, { t: 3, nome: 'Pode vir', ...MOLE, cy: -16, lean: -3, tilt: 5, ra: [40, -80], la: [-24, -26], le: .35, hp: 3, ease: 'out' }, { t: 9, tilt: 6, la: [-24, -22], ease: 'inout' }, { t: 16, tilt: 5, ease: 'inout' }, { t: 21, ...FIM }],
  // segura o punho no 0, peteleco na testa no 19
  'opm.counter': [
    { t: 0, ...MOLE, cy: -14, lean: -2, tilt: 5, ra: [40, -80], la: [10, 2], le: .2, hp: 3 }, { t: .8, nome: 'Pega o punho', ...MOLE, cy: -14, lean: 0, ra: [40, -80], la: [21, 10], xl: 1.06, hp: 0, ease: 'in' }, { t: 2.2, lean: -3, xl: 1, ease: 'out' }, { t: 7, nome: 'Ok.', tilt: 7, hp: 4, ease: 'inout' }, { t: 11, ease: 'linear' },
    { t: 16, nome: 'Arma o peteleco', ...MOLE, hip: [0, 11.5, .6], fl: [2.8, 0, 2.8], cy: 18, lean: 3, tilt: 3, ra: [8, 28], re: .7, la: [-30, -58], hp: -2, ease: 'inout' }, { t: 18.2, re: .8, cy: 16, ease: 'linear' },
    { t: 19, nome: 'Peteleco', hip: [0, 11.4, 1], cy: 30, lean: 5, tilt: 0, ra: [17, 32], re: 0, xr: 1.16, la: [-40, -66], hp: -4, ease: 'in' }, { t: 20.4, xr: 1, ra: [18, 38], ease: 'out' }, { t: 28, ease: 'linear' }, { t: 38, ...FIM }],
  // ---- Shift+Z: soco sem vontade no 5 ----
  'opm.soco_normal': [
    { t: 0, ...PARADO }, { t: 3, nome: 'Puxa o braço', ...MOLE, cy: -30, lean: -2, ra: [130, -34], re: .4, la: [-36, -62], hp: 2, ease: 'out' }, { t: 4, cy: -32, ease: 'linear' },
    { t: 5, nome: 'Soco normal', ...MOLE, hip: [0, 11.2, 1.8], fr: [-2.6, 0, -1.8], fl: [2.6, 0, 5], cy: 38, lean: 7, ra: [38, 2], xr: 1.16, la: [-50, -76], hp: -4, ease: 'in' }, { t: 6.4, xr: 1, ease: 'out' }, { t: 14, nome: 'Nem se mexe', lean: 5, tilt: 3, ease: 'inout' }, { t: 26, ...FIM }],
  // ---- Shift+C: sai do chão no 5 ----
  'opm.pulo': [
    { t: 0, ...PARADO }, { t: 3.8, nome: 'Agacha', ...BASE, hip: [0, 8.2, -.6], fr: [-3, 0, -7], fl: [3, 0, 5.6], lean: 38, ra: [130, -40], la: [-130, -40], hp: -28, ease: 'out' }, { t: 4.6, hip: [0, 7.8, -.6], ease: 'linear' },
    { t: 6, nome: 'Decola', ...BASE, hip: [0, 11.9, 0], fr: [-2.4, .4, -3.6], fl: [2.6, 4.6, 4], cy: -10, lean: 22, ra: [40, 40], la: [-30, 60], hp: -30, ease: 'in' }, { t: 11, nome: 'Arma o punho no ar', ...VOO, ease: 'inout' }, { t: 26, cy: -46, lean: 20, hp: -4, ease: 'linear' }, { t: 34, ease: 'linear' }, { t: 46, ...FIM }],
  'opm.pulo_bate': [
    { t: 0, ...VOO, cy: -44, lean: 24, fr: [-3, 2, -6], fl: [3, 3, 6] }, { t: BATIDA, nome: 'Punho no chão', ...FUNDO, ease: 'in' }, { t: 3.4, hip: [0, 5.6, .6], lean: 57, xr: 1.06, ease: 'out' }, { t: 13, nome: 'O chão estoura', lean: 55, hp: -36, ease: 'linear' }, { t: 18, ease: 'linear' }, { t: 26, nome: 'Levanta', ...BASE, hip: [0, 10, 0], fr: [-3, 0, -3.4], fl: [3, 0, 4], cy: 8, lean: 18, ra: [24, -70], la: [-30, -70], hp: -6, ease: 'inout' }, { t: 32, ...FIM }],

  'opm.soco_serio': [
    { t: 0, ...PARADO }, { t: 8, ease: 'linear' }, { t: 14, nome: 'O rosto muda', ...MOLE, lean: 5, hp: 9, ra: [36, -72], la: [-36, -72], ease: 'inout' }, { t: 19, ease: 'linear' },
    { t: 27, nome: 'Abre a base', ...BASE, hip: [0, 8.8, -1.6], fr: [-4.4, 0, -10], fl: [4.2, 0, 5.8], cy: -36, lean: 8, ra: [105, -14], re: .3, la: [-36, -10], hp: -4, ease: 'inout' },
    { t: 34, nome: 'Punho atrás da cabeça', hip: [0, 7.8, -2.8], fr: [-4.4, 0, -10], fl: [4.2, 0, 5.8], cy: -62, lean: -6, tilt: 7, ra: [138, 40], re: .2, sr: [0, 1, 0], la: [-62, 10], hp: 6, ease: 'inout' }, { t: 41, hip: [0, 7.6, -2.8], cy: -67, lean: -9, tilt: 8, la: [-66, 12], ease: 'linear' },
    { t: 42.2, nome: 'Soco Sério', ...SERIO, xr: 1.2, ease: 'in' }, { t: 44, ...SERIO, xr: 1.06, lean: 28, ease: 'out' }, { t: 46.8, ease: 'linear' }, { t: 48, hip: [0, 7.6, 2], lean: 25, ease: 'out' }, { t: 54, ...SERIO, ease: 'inout' },
    { t: 78, nome: 'Fica no soco', lean: 27, ease: 'linear' }, { t: 90, nome: 'Endireita', ...MOLE, cy: 6, lean: 5, ra: [30, -76], la: [-30, -78], hp: 0, ease: 'inout' }, { t: 100, ...FIM }],
  'opm.saltos': saltos,
  // ---- C sério: mãos no chão no 20, puxa no 30, a mesa em pé no 46 e do outro lado no 66 ----
  'opm.mesa': [
    { t: 0, ...PARADO }, { t: 6, ease: 'linear' }, { t: 13, nome: 'Olha o chão', ...BASE, hip: [0, 9.6, 1], fr: [-8, 0, 4], fl: [8, 0, 4], lean: 12, ra: [50, -40], la: [-50, -40], re: .4, le: .4, hp: 18, ease: 'inout' }, { t: 18.6, hip: [0, 9, 0], lean: 8, ra: [30, 10], la: [-30, 10], ease: 'out' },
    { t: 20, nome: 'Enfia as mãos', ...mesaPega, ease: 'in' }, { t: 22, xr: 1.18, xl: 1.18, ease: 'out' }, { t: 29, nome: 'Faz força', hip: [0, 5.8, -3], lean: 60, hp: -48, ease: 'linear' },
    { t: 32, nome: 'Arranca', ...BASE, hip: [0, 9.4, 0], fr: [-8, 0, 4], fl: [8, 0, 4], lean: 14, ra: [6, -8], la: [-6, -8], xr: 1.08, xl: 1.08, hp: -20, ease: 'in' }, { t: 38, hip: [0, 9.8, .8], lean: 0, ra: [8, 34], la: [-8, 34], xr: 1, xl: 1, hp: -26, ease: 'linear' },
    { t: 46, nome: 'Vira a mesa', hip: [0, 11.2, .4], fr: [-4, 0, -2.6], fl: [4, 0, 3], lean: -13, ra: [22, 70], la: [-22, 70], hp: -22, ease: 'inout' }, { t: 58, lean: -10, ease: 'linear' }, { t: 66, nome: 'Caiu do outro lado', lean: 3, ra: [40, 30], la: [-40, 30], hp: -4, ease: 'inout' }, { t: 80, ra: [44, 20], la: [-44, 20], ease: 'linear' },
    { t: 94, nome: 'Bate a poeira', ...MOLE, lean: 6, ra: [-22, -18], la: [22, -12], re: .3, le: .3, hp: 10, ease: 'inout' }, { t: 97, ra: [-22, -30], la: [22, 0], ease: 'inout' }, { t: 100, ra: [-22, -8], la: [22, -24], ease: 'inout' }, { t: 110, ...FIM }],
  // ---- V sério: "ha" no 20, "ha!" no 29, o espirro no 40; no fim limpa o nariz ----
  'opm.espirro': [
    { t: 0, ...PARADO }, { t: 12, nome: 'Coça o nariz', ...MOLE, tilt: 3, hp: -2, ra: [-44, 28], re: 1, ease: 'inout' }, { t: 16, ra: [-46, 24], ease: 'inout' },
    { t: 21, nome: 'Ha...', ...MOLE, hip: [0, 11.4, -.8], lean: -9, ra: [40, -52], re: .5, la: [-40, -52], le: .5, hp: -14, ease: 'out' }, { t: 26, hip: [0, 11.6, -.4], lean: -5, hp: -8, ease: 'inout' },
    { t: 31, nome: 'Ha!', hip: [0, 10.6, -1.8], fr: [-3.2, 0, -4.6], fl: [3.2, 0, 3.4], lean: -20, ra: [64, -26], re: .7, la: [-64, -26], le: .7, hp: -26, ease: 'out' }, { t: 38.6, hip: [0, 10.2, -2.2], lean: -25, hp: -31, ra: [70, -18], la: [-70, -18], ease: 'linear' },
    { t: 40, nome: 'ATCHIM', ...BASE, hip: [0, 9.2, 1.4], fr: [-3.8, 0, -4.8], fl: [3.8, 0, 5.4], lean: 48, ra: [130, -30], la: [-130, -30], hp: 6, ease: 'in' }, { t: 41.6, lean: 54, hip: [0, 8.8, 1.2], ra: [136, -16], la: [-136, -16], ease: 'out' }, { t: 48, lean: 46, hp: -8, ease: 'inout' }, { t: 68, lean: 43, ra: [130, -26], la: [-130, -26], ease: 'linear' },
    { t: 84, nome: 'Levanta', ...MOLE, lean: 8, ra: [30, -72], la: [-30, -76], hp: 4, ease: 'inout' }, { t: 98, nome: 'Limpa o nariz', ...MOLE, cy: 6, lean: 3, tilt: 4, ra: [-46, 26], re: 1, hp: 4, ease: 'inout' }, { t: 103, ra: [-30, 28], cy: 12, ease: 'inout' }, { t: 108, ra: [-48, 26], cy: 4, ease: 'inout' }, { t: 113, ra: [-30, 28], cy: 12, ease: 'inout' }, { t: 120, ra: [-44, 26], cy: 6, ease: 'inout' }, { t: 135, ...FIM }],
  // ---- X sério no ar: soca o chão no 20 e some ----
  'opm.omni': [
    { t: 0, ...PARADO }, { t: 7, nome: 'Abre a base', ...BASE, hip: [0, 9, -1.4], fr: [-4, 0, -5], fl: [4, 0, 5], cy: -34, lean: 6, ra: [105, -8], re: .3, la: [-34, -20], hp: 4, ease: 'inout' },
    { t: 14, nome: 'Punho lá em cima', hip: [0, 10, -1.6], cy: -50, lean: -14, tilt: 5, ra: [120, 72], re: .15, sr: [0, 1.6, 0], la: [-50, 24], hp: 10, ease: 'inout' }, { t: 18.8, cy: -54, lean: -18, ease: 'linear' },
    { t: 20, nome: 'Racha o chão', ...FUNDO, ease: 'in' }, { t: 21.6, hip: [0, 5.6, .6], lean: 58, xr: 1.06, ease: 'out' }, { t: 38, ease: 'linear' }, { t: 48, ...FIM }],
};

const PE = { hip: [0, 11.9, 0], fr: [-2.2, 0, .8], fl: [2.2, 0, -.8], ra: [30, -84], la: [-30, -84] };
const PENDURA = [{ t: 0, ...PE }, ...Array.from({ length: 16 }, (_, i) => { const d = i % 2 ? 1 : -1; return { t: 1.5 + i * 2, hip: [0, 11, -.6], lean: -10 + 4 * d, cy: 12 * d, tilt: 4 * d, ra: [60, -20 + 20 * d], la: [-60, -20 - 20 * d], hp: -18 + 8 * d, fr: [-2.8, 0, 2], fl: [2.8, 0, -3], ease: 'inout' }; }), { t: 60, ease: 'linear' }];
const fimDe = n => CLIPES[n][CLIPES[n].length - 1].t, SO = n => ({ chaves: CLIPES[n], fim: fimDe(n) });
const CHEGA = 19; // na prévia o pulo tem 7 blocos: 14 ticks de voo depois dos 5 de impulso
const PULO = [...CLIPES['opm.pulo'].filter(k => k.t < CHEGA - 3), ...CLIPES['opm.pulo_bate'].map(k => ({ ...k, t: k.t + CHEGA - BATIDA, ease: k.ease || 'linear' }))];
const PEGA = [...CLIPES['opm.counter_espera'].filter(k => k.t < 9), { t: 9, tilt: 6, ease: 'inout' }, ...CLIPES['opm.counter'].map(k => ({ ...k, t: k.t + 10, ease: k.ease || 'linear' }))];
const L = (id, nome, tecla, bate, mais = [], ch) => ({ id: 'opm.' + id, nome, tecla, ...(ch ? { chaves: ch, fim: ch[ch.length - 1].t } : SO('opm.' + id)), marcas: [...bate.map(([t, n]) => ({ t, n, hit: 1 })), ...mais.map(([t, n]) => ({ t, n }))].sort((a, b) => a.t - b.t) });
const SKILLS = [
  L('soco_serio', 'Soco Sério', 'Z, Modo Sério', [[42, 'soco']], [[47, 'o ar sai']]),
  L('socos', 'Socos Consecutivos', 'Z', [[32.4, 'último soco']], [[6, 'começa']]), L('gancho', 'Gancho', 'X', [[7, 'gancho']]), L('chute', 'Chute', 'C', [[6, 'chute']]),
  L('counter', 'Counter', 'B', [[29, 'peteleco']], [[10, 'pega o punho']], PEGA), L('soco_normal', 'Soco Normal', 'Shift+Z', [[5, 'soco']]), L('pulo', 'Pulo e soco no chão', 'Shift+C', [[19, 'punho no chão'], [30, 'o chão estoura']], [[5, 'decola']], PULO),
  L('saltos', 'Saltos Laterais Sérios', 'sem tecla hoje', [[70, 'dano']], [[23, 'começa'], [64, 'soco']]), L('mesa', 'Virada de Mesa Séria', 'C, Modo Sério', [[66, 'a mesa cai']], [[20, 'mãos no chão'], [30, 'arranca']]), L('espirro', 'Espirro Sério', 'V, Modo Sério', [[40, 'ATCHIM']], [[20, 'ha'], [29, 'ha!']]), L('omni', 'Socos Omnidirecionais', 'X, Modo Sério', [[20, 'punho no chão']], [[24, 'some']]),
];
// tick em que andar já corta a pose (quando o golpe solta o corpo)
const LIVRE = { soco_serio: 55, socos: 39, gancho: 12, chute: 11, counter_espera: 16, counter: 22, soco_normal: 11, pulo_bate: 17, saltos: 80, mesa: 76, espirro: 52, omni: 24 };
const EXPORTA = grava => { for (const n in CLIPES) { const c = n.split('.')[1]; grava(n, CLIPES[n], fimDe(n), { livre: LIVRE[c], mira: !/pulo|saltos|mesa|espirro|omni/.test(c) }); } return SKILLS.map(k => k.id); };
const api = { SKILLS, CLIPES, PARADO, PE, PENDURA, fimDe, CHEGA, EXPORTA }; if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
