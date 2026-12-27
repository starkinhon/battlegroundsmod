// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Gojo: as técnicas em poses-chave (t em ticks contados do aperto da tecla, 20 = 1 s). "nome" = entra na folha.
// Os ticks dos golpes são os do código (power/powers/gojo) e não mudam. Solto: mão no bolso, um dedo resolve.
// Referências (anime e mangá): Roxo = mãos juntas no peito, depois de perfil, braço direito esticado e a outra mão no
// peito; Azul máximo = a esfera entre uma palma baixa e a outra mão erguida; órbita = braço reto pro céu; Vermelho = dedo
// erguido na frente do rosto e depois esticado; Shift+X (Toji) = de ponta-cabeça, a mão no queixo; Black Flash = soco
// baixo no tronco, com o alvo dobrado por cima dele.
(function (root) {
const BOLSO_D = { ra: [24, -101], sr: [0, 0, -.4] }, BOLSO_E = { la: [-24, -101], sl: [0, 0, -.4] };
const CALMO = { hip: [0, 11.9, 0], fr: [-2.6, 0, 1.6], fl: [2.6, 0, -1.2], ...BOLSO_D, ...BOLSO_E, yaw: 0, cy: -6, lean: -4, tilt: 3, hp: -3, xr: 1, xl: 1 };
const LIVRE = { sr: [0, 0, 0] }, LIVRE_E = { sl: [0, 0, 0] };
const BASE_X = { fr: [-3.4, 0, -4.6], fl: [3, 0, 3.4] };            // esquerdo na frente
const DIAG = { fr: [-2.6, 0, 4.4], fl: [3.2, 0, -4.4] };            // lado do Vermelho na frente

const SKILLS = [
  { id: 'gojo.azul', nome: 'Azul', tecla: 'Z', fim: 34, livre: 10,
    marcas: [{ t: 0, n: 'o Azul aparece' }, { t: 6, n: 'sai da mão', hit: 1 }],
    chaves: [
      { t: 0, ...CALMO, ...LIVRE, ra: [10, -40] },
      { t: 2, nome: 'O Azul na palma', cy: 14, lean: 1, tilt: 2, ra: [12, 4], hp: 0, ease: 'out' },
      { t: 4.4, nome: 'Puxa de leve', hip: [0, 11.8, -.8], cy: -14, lean: -5, tilt: 4, ra: [-6, 12], sr: [0, 0, -1.4], hp: 2, ease: 'inout' },
      { t: 5.2, cy: -16, lean: -6, ease: 'linear' },
      { t: 6, nome: 'Peteleco', hip: [0, 11.5, 1.8], cy: 24, lean: 10, tilt: 0, ra: [22, 6], sr: [0, 0, .6], xr: 1.18, hp: -4, ease: 'in' },
      { t: 7.5, cy: 30, lean: 12, ra: [27, 14], xr: 1, ease: 'out' },
      { t: 15, cy: 28, lean: 11, ra: [26, 12], ease: 'linear' },
      { t: 24, nome: 'Mão no bolso', ...CALMO, cy: 4, hp: -7, ease: 'inout' },
      { t: 34, ...CALMO, ease: 'inout' },
    ] },
  { id: 'gojo.azul_maximo', nome: 'Azul: Potência Máxima', tecla: 'Z segurado', fim: 76, solta: 46, livre: 50,
    marcas: [{ t: 0, n: 'o Azul aparece' }, { t: 6, n: 'começa a crescer' }, { t: 46, n: 'solta', hit: 1 }],
    chaves: [
      { t: 0, ...CALMO, ...LIVRE, ra: [10, -40] },
      { t: 2, cy: 14, lean: 1, tilt: 2, ra: [12, 4], hp: 0, ease: 'out' },
      { t: 6, nome: 'Traz a outra mão', ...LIVRE_E, hip: [0, 11.4, 0], cy: 4, lean: 5, ra: [10, -8], la: [-24, -20], ease: 'inout' },
      { t: 11, nome: 'O Azul entre as mãos', hip: [0, 10.7, .2], fr: [-4.2, 0, -3.6], fl: [3.8, 0, 3.2], cy: -8, lean: 14, tilt: 3, ra: [2, -28], la: [-24, 34], hp: -4, ease: 'out' },
      { t: 26, nome: 'O Azul pesa', hip: [0, 10.3, -.8], cy: -6, lean: 4, tilt: 4, ra: [10, -20], la: [-26, 46], hp: 2, ease: 'inout' },
      { t: 40, hip: [0, 9.9, -2], cy: -4, lean: -7, tilt: 3, ra: [18, -8], la: [-26, 54], hp: 5, ease: 'inout' },
      { t: 45, nome: 'No limite', hip: [0, 9.7, -2.6], lean: -11, ra: [20, -4], la: [-26, 57], ease: 'linear' },
      { t: 46, hip: [0, 10, -1], lean: 2, ra: [12, 16], la: [-12, 16], ease: 'in' },
      { t: 47.2, nome: 'Empurra', hip: [0, 10.3, 3], lean: 24, tilt: 0, ra: [2, 4], la: [-2, 4], xr: 1.18, xl: 1.18, hp: -8, ease: 'linear' },
      { t: 49, hip: [0, 10.2, 3.4], lean: 28, ra: [4, -2], la: [-4, -2], xr: 1, xl: 1, ease: 'out' },
      { t: 55, lean: 26, ease: 'linear' },
      { t: 65, nome: 'Guia com o dedo', ...BOLSO_E, hip: [0, 11.7, 0], fr: [-2.6, 0, 1.6], fl: [2.6, 0, -1.2], cy: 22, lean: -2, tilt: 3, ra: [22, 8], hp: -2, ease: 'inout' },
      { t: 76, cy: 18, ra: [18, 5], lean: -4, ease: 'inout' },
    ] },
  { id: 'gojo.azul_atira', nome: 'Azul: atirar', tecla: 'Z segurado, com o Azul seguindo', fim: 28, livre: 9,
    marcas: [{ t: 0, n: 'o Azul dispara', hit: 1 }],
    chaves: [
      { t: 0, ...CALMO, ...LIVRE, cy: -22, lean: -7, ra: [16, 58], hp: 2 },
      { t: 1.4, nome: 'Manda ir', hip: [0, 11.2, 2.2], fr: [-2.6, 0, 1.6], cy: 30, lean: 15, tilt: 0, ra: [30, 2], xr: 1.18, hp: -6, ease: 'in' },
      { t: 3, cy: 37, lean: 18, ra: [36, -6], xr: 1, ease: 'out' },
      { t: 11, cy: 35, lean: 17, ease: 'linear' },
      { t: 28, nome: 'Mão no bolso', ...CALMO, ease: 'inout' },
    ] },
  { id: 'gojo.azul_orbita', nome: 'Azul: órbita', tecla: 'Z segurado, com o Azul travado', fim: 40, livre: 9,
    marcas: [{ t: 0, n: 'o Azul começa a girar', hit: 1 }],
    chaves: [
      { t: 0, ...CALMO, ...LIVRE, cy: 12, lean: 4, ra: [12, 4] },
      { t: 2, nome: 'Braço pro céu', hip: [0, 12, 0], cy: -4, lean: -6, tilt: -3, ra: [6, 90], sr: [-.6, 1.8, 0], xr: 1.08, hp: -12, ease: 'out' },
      { t: 5, ra: [20, 84], xr: 1, tilt: -5, ease: 'inout' },
      { t: 9, nome: 'Rege o giro', cy: -12, tilt: 1, ra: [-30, 80], ease: 'inout' },
      { t: 13, cy: 0, tilt: 4, ra: [24, 82], ease: 'inout' },
      { t: 18, cy: -10, tilt: 0, ra: [-24, 82], hp: -8, ease: 'inout' },
      { t: 24, cy: 0, tilt: -2, ra: [10, 86], ease: 'inout' },
      { t: 40, nome: 'Deixa girando', ...CALMO, hp: -6, ease: 'inout' },
    ] },
  { id: 'gojo.azul_black_flash', nome: 'Azul + Black Flash', tecla: 'Shift+Z', fim: 112, livre: 80,
    marcas: [{ t: 0, n: 'puxa o alvo' }, { t: 14, n: 'câmera lenta' }, { t: 42, n: 'Black Flash', hit: 1 }, { t: 50, n: '5 ondas de raio' }, { t: 76, n: 'arremessa', hit: 1 }],
    chaves: [
      { t: 0, ...CALMO, ...LIVRE, ...LIVRE_E, ra: [30, -100], la: [-20, -40] },
      { t: 2.6, nome: 'Vem cá', ...BASE_X, hip: [0, 11, .8], cy: -30, lean: 6, tilt: 0, ra: [140, -44], la: [-30, 4], xl: 1.12, hp: -2, ease: 'out' },
      { t: 5.6, hip: [0, 10.9, -.6], cy: -36, lean: 0, la: [-36, 10], xl: 1, ease: 'inout' },
      { t: 14, cy: -38, lean: -2, la: [-38, 12], ease: 'linear' },
      { t: 27, nome: 'Arma o punho', hip: [0, 10.4, -2], cy: -50, lean: -6, tilt: -3, ra: [134, -20], la: [-50, 6], hp: 3, ease: 'inout' },
      { t: 38, hip: [0, 10, -2.8], cy: -60, lean: -9, tilt: -5, ra: [128, -10], la: [-58, 2], ease: 'inout' },
      { t: 40.6, nome: 'Segura', cy: -62, lean: -10, ease: 'linear' },
      { t: 42, nome: 'Black Flash', hip: [0, 10, 4.6], cy: 46, lean: 20, tilt: 4, ra: [46, -4], sr: [0, 0, .8], la: [-150, -30], fl: [3, 0, 10.5], xr: 1.2, hp: -6, ease: 'in' },
      { t: 44, cy: 54, lean: 24, ra: [54, -4], xr: 1.05, ease: 'out' },
      ...[50, 57, 63, 69, 75].flatMap((t, i) => [
        { t: t - 2, ...(i === 2 ? { nome: 'Não larga' } : {}), hip: [0, 9.9 - i * .06, 4 + i * .1], cy: 48 + i * 1.5, lean: 20 + i, ra: [48 + i * 1.5, -3], xr: 1, ease: 'inout' },
        { t: t + .6, hip: [0, 9.7 - i * .06, 5.2 + i * .12], cy: 56 + i * 1.5, lean: 25 + i, ra: [56 + i * 1.5, -4], xr: 1.1, ease: 'out' }]),
      { t: 77, nome: 'Arremessa', hip: [0, 9.7, 5.6], cy: 74, lean: 32, tilt: 6, ra: [72, 4], xr: 1.2, hp: -10, ease: 'in' },
      { t: 79, cy: 78, lean: 33, ra: [76, 8], xr: 1, ease: 'out' },
      { t: 88, cy: 76, lean: 31, ease: 'linear' },
      { t: 98, nome: 'Sacode a mão', hip: [0, 11.6, .4], fr: [-2.6, 0, -1.4], fl: [2.6, 0, 1.8], ...BOLSO_E, cy: 6, lean: -3, tilt: 5, ra: [38, -40], hp: 6, ease: 'inout' },
      { t: 100, ra: [22, -52], ease: 'inout' }, { t: 102, ra: [38, -44], ease: 'inout' },
      { t: 112, ...CALMO, fr: [-2.6, 0, -1.4], fl: [2.6, 0, 1.8], ease: 'inout' },
    ],
    // no jogo o corpo do alvo é solto (as partes balançam sozinhas); aqui é só pra mostrar o tempo
    vitima: [
      { t: 0, face: 180, yaw: 180, hip: [0, 11.8, 0], fr: [3, 0, 1.4], fl: [-3, 0, -1.4], ra: [-4, -38], la: [10, -30], lean: 6 },
      { t: 3, hip: [0, 12, 0], lean: 46, hp: 16, ra: [22, -140], la: [-22, -140], fr: [2.4, 3, 7], fl: [-2.4, 2, 8], ease: 'out' }, { t: 14, lean: 56, ease: 'linear' },
      { t: 28, lean: 34, hp: 0, ra: [54, -70], la: [-54, -60], fr: [2.8, 2, 5], fl: [-2.8, 3.4, 2], ease: 'inout' }, { t: 41.8, lean: 20, hp: -10, ra: [66, -30], la: [-60, -20], ease: 'inout' },
      { t: 43, hip: [0, 12.4, 1.4], lean: 52, hp: 48, ra: [6, -16], la: [-6, -10], fr: [2.4, 5, -7], fl: [-2.4, 3.4, -8], ease: 'out' },
      ...[50, 57, 63, 69, 75].flatMap(t => [{ t: t - 1.4, lean: 46, hp: 40, hip: [0, 12.2, 1.2], ra: [12, -30], la: [-12, -26], ease: 'inout' }, { t: t + .8, lean: 58, hp: 54, hip: [0, 12.6, 2], ra: [2, -4], la: [-2, 0], ease: 'out' }]),
      { t: 78, lean: 64, hp: 40, ra: [4, 10], la: [-4, 14], fr: [2.4, 8, -8], fl: [-2.4, 6, -9], ease: 'out' }, { t: 112, ease: 'linear' },
    ] },
  { id: 'gojo.vermelho', nome: 'Vermelho', tecla: 'X', fim: 80, solta: 56, livre: 64,
    marcas: [{ t: 0, n: 'o Vermelho acende' }, { t: 6, n: 'toque rápido já pode sair' }, { t: 31, n: 'as caudas aparecem' }, { t: 56, n: 'dispara', hit: 1 }],
    chaves: [
      { t: 0, ...CALMO, ...LIVRE, ra: [14, -50] },
      { t: 2.4, nome: 'Dedo erguido', ...DIAG, hip: [0, 11.4, .2], cy: 16, lean: -3, tilt: 3, ra: [-8, 48], sr: [0, 0, 1], hp: 4, ease: 'out' },
      { t: 5, nome: 'Na ponta do dedo', sr: [0, 0, 0], tilt: 0, hip: [0, 11.1, .6], cy: 40, lean: 3, ra: [38, 7], hp: -2, ease: 'inout' },
      { t: 6, ra: [38, 6], ease: 'linear' },
      { t: 30, hip: [0, 11, .2], cy: 41, lean: 0, tilt: 2, ra: [39, 6], hp: 0, ease: 'inout' },
      { t: 36, nome: 'O Vermelho empurra', hip: [0, 10.8, -.8], cy: 38, lean: -5, tilt: 3, ra: [36, 8], sr: [0, 0, -.8], hp: 3, ease: 'inout' },
      { t: 55, hip: [0, 10.6, -1.4], cy: 36, lean: -7, ra: [34, 9], hp: 4, ease: 'inout' },
      { t: 56, hip: [0, 10.7, .6], cy: 44, lean: 4, ra: [42, 4], xr: 1.18, ease: 'in' },
      { t: 57.4, nome: 'Dispara', sr: [0, .8, -1.6], hip: [0, 10.8, -2.6], cy: 18, lean: -15, tilt: 5, ra: [22, 40], xr: 1, hp: -4, ease: 'linear' },
      { t: 59, cy: 14, lean: -18, ra: [18, 50], ease: 'out' },
      { t: 65, cy: 16, lean: -15, ra: [20, 45], ease: 'linear' },
      { t: 72, nome: 'Assopra o dedo', hip: [0, 11.5, -.4], cy: 4, lean: -1, tilt: 2, sr: [0, .6, .8], ra: [-24, 22], hp: 10, ease: 'inout' },
      { t: 80, ...CALMO, fr: [-2.6, 0, 1.6], fl: [2.6, 0, -1.2], ease: 'inout' },
    ] },
  { id: 'gojo.vermelho_costas', nome: 'Vermelho de cabeça pra baixo', tecla: 'Shift+X', fim: 44, livre: 34,
    marcas: [{ t: 0, n: 'surge atrás do alvo' }, { t: 12, n: 'dispara', hit: 1 }, { t: 26, n: 'desvira' }],
    chaves: [
      { t: 0, ...CALMO, ...LIVRE, hip: [0, 12, 0], fr: [-1.6, 3.6, 2.6], fl: [2, 1, -.6], ra: [20, -40], lean: 6, hp: -4 },
      { t: 3, nome: 'Surge de ponta-cabeça', ...LIVRE_E, cy: 8, lean: 4, tilt: 4, ra: [-20, 30], sr: [0, 0, 1], la: [-34, 48], fr: [.6, 5.6, 4.6], fl: [2, .6, -1], hp: -2, ease: 'out' },
      { t: 5, ease: 'linear' },
      { t: 8, nome: 'Dedo na nuca', sr: [0, 0, 0], la: [-40, 62], cy: 32, lean: 3, tilt: 3, ra: [32, 5], ease: 'inout' },
      { t: 11, cy: 30, lean: 1, fr: [.4, 6, 4.8], ease: 'linear' },
      { t: 12, nome: 'À queima-roupa', cy: 38, lean: 8, ra: [36, 3], xr: 1.18, ease: 'in' },
      { t: 13.5, cy: 8, lean: -16, tilt: 0, ra: [14, 42], xr: 1, fr: [-2.4, 5, 5.4], fl: [2.4, 3, 3], hp: -6, ease: 'out' },
      { t: 18, lean: -12, ra: [16, 34], ease: 'linear' },
      { t: 25, nome: 'Recolhe', hip: [0, 11.4, 0], cy: 0, lean: 10, ra: [50, 10], la: [-50, 10], fr: [-3, 4.4, 1], fl: [3, 4.4, 1], hp: 4, ease: 'inout' },
      { t: 28, nome: 'Estrela no ar', hip: [0, 12, 0], lean: 0, ra: [84, 24], la: [-84, 24], fr: [-6.5, 2.4, 0], fl: [6.5, 2.4, 0], hp: 0, ease: 'out' },
      { t: 31, nome: 'Cai de pé', hip: [0, 8.8, 0], lean: 18, ra: [62, -44], la: [-62, -44], fr: [-3.8, 0, 2.6], fl: [3.8, 0, -2.4], hp: -8, ease: 'in' },
      { t: 35, hip: [0, 9.4, 0], lean: 14, ease: 'out' },
      { t: 44, ...CALMO, fr: [-2.8, 0, 1.6], fl: [2.8, 0, -1.6], ease: 'inout' },
    ] },
  { id: 'gojo.roxo', nome: 'Roxo', tecla: 'C', fim: 156, solta: 114, livre: 122,
    marcas: [{ t: 0, n: 'Azul e Vermelho nascem atrás' }, { t: 10, n: 'vêm pra frente' }, { t: 63, n: 'se tocam' }, { t: 100, n: 'Roxo formado' }, { t: 114, n: 'lança', hit: 1 }],
    chaves: [
      { t: 0, ...CALMO, ...LIVRE, ...LIVRE_E, ra: [40, -80], la: [-40, -80] },
      { t: 4, nome: 'Abre os braços', hip: [0, 11.8, 0], fr: [-3, 0, .8], fl: [3, 0, -.8], cy: 0, lean: -7, tilt: 0, ra: [82, -34], la: [-82, -34], hp: -8, ease: 'out' },
      { t: 8, nome: 'Azul e Vermelho', lean: -10, ra: [104, -16], la: [-104, -16], hp: -12, ease: 'inout' },
      // os braços carregam as duas esferas: busca atrás, abre como asa, varre por baixo e fecha no tick em que elas chegam na frente
      { t: 13, nome: 'Busca atrás', hip: [0, 10.8, .8], fr: [-3.6, 0, -1.6], fl: [3.4, 0, 1.8], cy: -10, lean: 17, tilt: -3, ra: [134, -26], la: [-126, -30], hp: 8, ease: 'inout' },
      { t: 15, lean: 18, ease: 'linear' },
      { t: 24, nome: 'Abre as asas', hip: [0, 11.6, -.8], cy: 14, lean: -13, tilt: 4, ra: [84, 24], la: [-76, 12], xr: 1.08, xl: 1.08, hp: -12, ease: 'inout' },
      { t: 27, cy: 12, lean: -14, ra: [74, 26], la: [-68, 20], xr: 1, xl: 1, ease: 'out' },
      { t: 34, nome: 'Varre pra frente', hip: [0, 10.9, .6], cy: -12, lean: 6, tilt: -3, ra: [44, -26], la: [-50, -18], hp: 0, ease: 'inout' },
      { t: 37, cy: -8, lean: 5, ra: [40, 2], la: [-46, 4], ease: 'inout' },
      { t: 40, nome: 'Mãos juntas', hip: [0, 10.9, 1.6], cy: 0, lean: 13, tilt: 0, ra: [-26, 5], re: .8, la: [26, 5], le: .8, hp: 6, ease: 'in' },
      { t: 42, lean: 15, hp: 8, ra: [-28, 2], la: [28, 2], ease: 'out' },
      { t: 49, hip: [0, 11.5, 0], lean: 3, hp: 5, ease: 'inout' },
      { t: 58, nome: 'Concentra', hip: [0, 11.4, 0], lean: 5, hp: 5, ease: 'inout' },
      { t: 62, lean: 5, ease: 'linear' },
      { t: 64.5, nome: 'Os dois se tocam', hip: [0, 11, -1.4], fr: [-3.6, 0, -2.4], fl: [3.4, 0, 2.4], lean: -6, ra: [-26, 8], la: [26, 8], hp: 2, ease: 'out' },
      { t: 72, hip: [0, 10.8, -.4], lean: 5, tilt: -1.5, hp: 0, ease: 'inout' },
      { t: 82, tilt: 1.5, lean: 8, ease: 'inout' }, { t: 91, tilt: -1, lean: 10, ease: 'inout' },
      { t: 99, tilt: 0, lean: 11, hip: [0, 10.6, .2], ease: 'inout' },
      { t: 101.5, nome: 'Roxo', hip: [0, 10.9, -.4], lean: 1, hp: -4, ease: 'out' },
      { t: 110, nome: 'Arma o peteleco', hip: [0, 10.4, -2], cy: 8, lean: -5, tilt: -3, ra: [-22, 6], sr: [0, 0, -.8], re: .5, la: [26, 10], le: .2, hp: 3, ease: 'inout' },
      { t: 113.2, cy: 4, lean: -7, ease: 'linear' },
      { t: 114.6, nome: 'Vazio Roxo', hip: [0, 10, 3.4], cy: 62, lean: 12, tilt: 2, ra: [62, 6], re: 0, sr: [0, 0, 0], xr: 1.2, la: [36, 14], hp: -4, ease: 'in' },
      { t: 117, hip: [0, 9.9, 3.8], cy: 70, lean: 15, ra: [69, 10], xr: 1, ease: 'out' },
      { t: 126, cy: 68, lean: 13, ra: [67, 9], ease: 'linear' },
      { t: 137, nome: 'Olha o estrago', le: 0, ...BOLSO_E, hip: [0, 11.6, .4], cy: 20, lean: -6, tilt: 3, ra: [30, -50], hp: -4, fr: [-2.8, 0, -1.6], fl: [2.8, 0, 1.6], ease: 'inout' },
      { t: 156, ...CALMO, fr: [-2.8, 0, -1.6], fl: [2.8, 0, 1.6], ease: 'inout' },
    ] },
];
// Os golpes segurados viram dois ou três clipes: o que espera a tecla e o que o servidor manda no tick do golpe.
function EXPORTA(grava, B) {
  const de = id => SKILLS.find(k => k.id === id), corte = (nome, A, t0, fim, o = {}) => grava(nome, A.chaves, fim, { quando: t => t0 + t, ...o });
  let A = de('gojo.azul_maximo');   // começa quando o toque vira carga (6) e espera no "soltar"
  corte(A.id, A, 6, A.fim - 6, { soltar: A.solta - 6 });
  A = de('gojo.azul_black_flash');  // puxando (dura conforme a distância), câmera lenta (28) e o soco até o arremesso
  corte('gojo.azul_black_flash_segurando', A, 0, 14);
  corte('gojo.azul_black_flash_lento', A, 14, 27.5);
  corte(A.id, A, 42, A.fim - 42, { livre: A.livre - 42 });
  A = de('gojo.vermelho');
  corte('gojo.vermelho_segurando', A, 0, 55);
  corte(A.id, A, 56, A.fim - 56, { livre: 8 });
  A = de('gojo.roxo');
  corte('gojo.roxo_segurando', A, 0, 113);
  corte(A.id, A, 114, A.fim - 114, { livre: 8 });
  return ['gojo.azul_maximo', 'gojo.azul_black_flash', 'gojo.vermelho', 'gojo.roxo'];
}
const api = { EXPORTA, SKILLS, CALMO }; if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
