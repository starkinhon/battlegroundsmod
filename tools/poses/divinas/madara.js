// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Madara: as técnicas em poses-chave (t em ticks contados do aperto da tecla, 20 = 1 s). "nome" = entra na folha.
// Os ticks dos golpes são os do código (power/powers/uchiha) e não mudam.
(function (root) {
const PE = { fr: [-3, 0, -1.4], fl: [3, 0, 1.6] };                                   // em pé, relaxado
const REPOUSO = { hip: [0, 12, 0], yaw: 0, cy: 0, lean: 0, tilt: 0, ra: [0, -88], la: [0, -88], re: 0, le: 0, sr: [0, 0, 0], sl: [0, 0, 0], xr: 1, xl: 1, hp: 0, fr: [-2, 0, 0], fl: [2, 0, 0] };
// Braços cruzados: os dois antebraços deitados na frente do peito (punho primeiro, o ombro vem pra frente).
const CRUZA = { ra: [-87, -8], sr: [.4, -2.6, 3.9], la: [87, 6], sl: [-.4, -5.4, 4.3], re: 0, le: 0 };
// Selo: as duas mãos juntas na frente do peito, dedos pra cima.
const SELO = { ra: [-34, 16], sr: [.6, -4.2, 1.6], la: [34, 16], sl: [-.6, -4.2, 1.6], re: 0, le: 0 };
const ZERO = { sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0 };

const SKILLS = [
  { id: 'madara.katon_gigante', nome: 'Katon Gigante', tecla: 'Shift+Z', fim: 112, solta: 88, livre: 94,
    marcas: [{ t: 0, n: 'pula' }, { t: 8, n: 'bola nasce' }, { t: 88, n: 'solta', hit: 1 }],
    chaves: [
      { t: 0, nome: 'Impulso', hip: [0, 9.4, -.6], lean: 26, ra: [28, -126], la: [-28, -126], hp: -14, fr: [-3, 0, -2.6], fl: [3, 0, 2.6] },
      { t: 2, nome: 'Sobe', hip: [0, 12, 0], lean: -4, ra: [22, -100], la: [-22, -100], hp: -18, fr: [-2.2, .4, -3.4], fl: [2.2, .2, -1.6], ease: 'out' },
      { t: 5, nome: 'Selo', lean: 14, ...SELO, hp: 12, fr: [-2.4, 2.6, -4.6], fl: [2.4, 4.6, 3.6], ease: 'inout' },
      { t: 6.6, lean: 17, hp: 15, ease: 'linear' },
      { t: 8, nome: 'A bola nasce', ...ZERO, sr: [-.6, 3, 0], sl: [.6, 3, 0], lean: -14, ra: [-16, 104], la: [16, 104], xr: 1.12, xl: 1.12, hp: -26, fr: [-2.8, .6, -4.4], fl: [2.8, 3.8, 1.8], ease: 'in' },
      { t: 10, lean: -20, ra: [-20, 112], la: [20, 112], xr: 1, xl: 1, hp: -32, ease: 'out' },
      { t: 13, lean: -17, ra: [-18, 107], la: [18, 107], ease: 'inout' },
      { t: 48, lean: -20, ra: [-34, 106], la: [34, 106], fr: [-3.2, .6, -5], fl: [3.2, 3.2, 2.2], ease: 'inout' },
      { t: 86, nome: 'Sustenta o peso', lean: -25, ra: [-50, 104], la: [50, 104], hp: -36, fr: [-3.6, 1, -5.8], fl: [3.6, 3, 2.6], ease: 'inout' },
      { t: 88, lean: -25, ease: 'linear' },
      { t: 89, lean: 10, ra: [26, 62], la: [-26, 62], xr: 1.16, xl: 1.16, hp: -4, fr: [-3.2, 1.8, -6.4], fl: [3, 2.4, -2], ease: 'linear' },
      { t: 90, nome: 'Arremessa', sr: [0, 0, 0], sl: [0, 0, 0], lean: 38, ra: [10, -2], la: [-10, -2], xr: 1.18, xl: 1.18, hp: -14, fr: [-3, 3.6, -8.6], fl: [2.8, 3, -5.4], ease: 'linear' },
      { t: 92, lean: 46, ra: [8, -22], la: [-8, -22], xr: 1, xl: 1, hp: -20, fr: [-3, 4.6, -9.6], fl: [2.8, 3.6, -6.4], ease: 'out' },
      { t: 98, lean: 43, ra: [9, -18], la: [-9, -18], ease: 'linear' },
      { t: 107, nome: 'Plana', lean: 4, ra: [34, -58], la: [-34, -58], hp: 8, fr: [-2.6, 1.6, -3], fl: [2.6, 2.6, 1.2], ease: 'inout' },
      { t: 112, ...REPOUSO, ease: 'inout' },
    ] },
  { id: 'madara.meteoro', nome: 'Meteoro', tecla: 'V', fim: 104, livre: 20,
    marcas: [{ t: 20, n: 'o meteoro aparece', hit: 1 }, { t: 90, n: 'cai no chão', hit: 1 }],
    chaves: [
      { t: 0, ...PE, hip: [0, 11.8, 0], ra: [6, -70], la: [-6, -70], hp: 6 },
      { t: 3, nome: 'Selo', ...SELO, hip: [0, 11.3, 0], lean: 6, hp: 14, fr: [-3.6, 0, -2], fl: [3.6, 0, 2], ease: 'out' },
      { t: 9, lean: 7, hp: 16, ease: 'linear' },
      { t: 13, nome: 'Arranca do chão', ...ZERO, hip: [0, 9.6, -1], cy: -24, lean: 24, ra: [26, -74], la: [-44, -52], hp: 6, ease: 'inout' },
      { t: 17, hip: [0, 9.2, -1.2], cy: -28, lean: 27, ra: [28, -78], hp: 8, ease: 'linear' },
      { t: 20, nome: 'Chama o meteoro', hip: [0, 12, .8], cy: 14, lean: -8, ra: [-4, 94], sr: [-.6, 3, 0], xr: 1.2, la: [-52, -48], hp: -30, ease: 'in' },
      { t: 22, cy: 18, lean: -14, ra: [-2, 100], xr: 1, la: [-58, -42], hp: -36, ease: 'out' },
      { t: 38, cy: 16, lean: -12, ra: [-7, 98], hp: -34, ease: 'linear' },
      { t: 44, nome: 'Aponta a queda', hip: [0, 11.7, 1.2], cy: 20, lean: 6, sr: [0, 0, 0], ra: [2, 24], la: [-30, -64], hp: -14, ease: 'inout' },
      { t: 54, ra: [2, 22], ease: 'linear' },
      { t: 62, nome: 'Assiste', ...CRUZA, hip: [0, 12, 0], cy: 0, lean: -3, hp: -10, ...PE, ease: 'inout' },
      { t: 89, hp: -4, ease: 'inout' },
      { t: 91, nome: 'Impacto', lean: -9, hip: [0, 11.8, -.8], hp: 6, ease: 'out' },
      { t: 96, lean: -4, hip: [0, 12, 0], hp: 4, ease: 'inout' },
      { t: 104, ...REPOUSO, ease: 'inout' },
    ] },
  { id: 'madara.meteoro_duplo', nome: 'Meteoro Duplo', tecla: 'Shift+V', fim: 196, livre: 20,
    marcas: [{ t: 20, n: 'o 1º aparece', hit: 1 }, { t: 60, n: 'o 2º aparece', hit: 1 }, { t: 140, n: 'cai o 1º', hit: 1 }, { t: 180, n: 'cai o 2º', hit: 1 }],
    chaves: [
      { t: 0, ...PE, hip: [0, 11.8, 0], ra: [6, -70], la: [-6, -70], hp: 6 },
      { t: 3, nome: 'Selo', ...SELO, hip: [0, 11.3, 0], lean: 6, hp: 14, fr: [-3.6, 0, -2], fl: [3.6, 0, 2], ease: 'out' },
      { t: 9, lean: 7, hp: 16, ease: 'linear' },
      { t: 13, nome: 'Arranca do chão', ...ZERO, hip: [0, 9.6, -1], cy: -24, lean: 24, ra: [26, -74], la: [-44, -52], hp: 6, ease: 'inout' },
      { t: 17, hip: [0, 9.2, -1.2], cy: -28, lean: 27, ra: [28, -78], hp: 8, ease: 'linear' },
      { t: 20, nome: 'O primeiro', hip: [0, 12, .8], cy: 14, lean: -8, ra: [-4, 94], sr: [-.6, 3, 0], xr: 1.2, la: [-52, -48], hp: -30, ease: 'in' },
      { t: 22, cy: 18, lean: -14, ra: [-2, 100], xr: 1, la: [-58, -42], hp: -36, ease: 'out' },
      { t: 44, cy: 16, lean: -12, ra: [-3, 98], hp: -32, ease: 'linear' },
      { t: 51, nome: 'E agora, o segundo?', hip: [0, 11, 0], cy: 30, lean: 2, sr: [-1.4, 2.4, 0], ra: [16, 84], la: [-36, -84], hp: 8, ease: 'inout' },
      { t: 57, cy: 34, lean: 4, la: [-34, -92], hp: 10, ease: 'linear' },
      { t: 60, nome: 'O segundo', hip: [0, 12.1, .6], cy: 0, lean: -12, sr: [-.6, 3, 0], sl: [.6, 3, 0], ra: [-18, 98], la: [18, 98], xl: 1.2, hp: -34, ease: 'in' },
      { t: 62, lean: -18, ra: [-24, 102], la: [24, 102], xl: 1, hp: -40, ease: 'out' },
      { t: 84, lean: -16, ease: 'linear' },
      { t: 92, nome: 'Traz os dois', hip: [0, 11.2, .8], lean: 14, sr: [0, 0, 0], sl: [0, 0, 0], ra: [22, 20], la: [-22, 20], hp: -16, ease: 'inout' },
      { t: 102, ra: [22, 17], la: [-22, 17], ease: 'linear' },
      { t: 110, nome: 'Assiste', ...CRUZA, hip: [0, 12, 0], lean: -3, hp: -12, ...PE, ease: 'inout' },
      { t: 139, hp: -5, ease: 'inout' },
      { t: 141, nome: 'Impacto', lean: -8, hip: [0, 11.8, -.6], hp: 6, ease: 'out' },
      { t: 147, lean: -4, hip: [0, 12, 0], hp: 2, ease: 'inout' },
      { t: 179, hp: -2, ease: 'linear' },
      { t: 181, lean: -12, hip: [0, 11.6, -1], hp: 8, ease: 'out' },
      { t: 188, lean: -4, hip: [0, 12, 0], hp: 4, ease: 'inout' },
      { t: 196, ...REPOUSO, ease: 'inout' },
    ] },
  { id: 'madara.susanoo_corte', nome: 'Susanoo: corte', tecla: 'Shift+C', fim: 32, livre: 19, alvo: 1,
    marcas: [{ t: 9, n: 'corte sai', hit: 1 }],
    chaves: [
      { t: 0, atrasoE: .6, hip: [0, 11.4, 0], cy: -22, lean: 4, ra: [30, -40], la: [-24, -50], hp: 4, fr: [-3.4, 0, -3], fl: [3, 0, 2.4] },
      { t: 4, nome: 'Puxa a lâmina', hip: [0, 10.2, -3], cy: -58, lean: -6, tilt: 5, ra: [62, 24], la: [28, 6], hp: 2, fr: [-4.4, 0, -7.4], fl: [3.2, 0, 2.4], ease: 'out' },
      { t: 7.4, nome: 'Segura', hip: [0, 9.9, -3.6], cy: -64, lean: -8, ra: [66, 28], ease: 'linear' },
      { t: 9, nome: 'Corta', hip: [0, 10, 3.4], cy: 26, lean: 16, tilt: 0, ra: [-18, 0], xr: 1.2, la: [-66, -40], hp: -2, fr: [-3.8, 0, 9.6], ease: 'in' },
      { t: 11, nome: 'Passa do ponto', hip: [0, 9.6, 4.4], cy: 58, lean: 20, ra: [-46, -22], xr: 1, la: [-84, -58], ease: 'out' },
      { t: 18, cy: 55, lean: 18, ra: [-44, -20], ease: 'linear' },
      { t: 26, hip: [0, 11.8, 2], cy: 8, lean: 3, ra: [-6, -74], la: [-10, -78], hp: 2, fr: [-2.6, 0, 3.2], ease: 'inout' },
      { t: 32, ...REPOUSO, hip: [0, 12, 2], fr: [-2, 0, 2], fl: [2, 0, 2], ease: 'inout' },
    ] },
  { id: 'madara.susanoo_guarda', nome: 'Susanoo: espera', tecla: 'C', fim: 46, livre: 6, nova: 1, alvo: 1,
    marcas: [{ t: 0, n: 'escudo abre', hit: 1 }, { t: 40, n: 'fecha se ninguém bater' }],
    chaves: [
      { t: 0, hip: [0, 11, 0], cy: -20, lean: 8, ra: [-40, -30], la: [-10, -70], hp: 8, fr: [-3.6, 0, -2.4], fl: [3.4, 0, 2.2] },
      { t: 3, nome: 'Abre o Susanoo', hip: [0, 11.6, .6], cy: 16, lean: -6, ra: [74, 12], xr: 1.15, la: [-30, -66], hp: -6, ease: 'out' },
      { t: 7, cy: 13, ra: [70, 8], xr: 1, ease: 'inout' },
      { t: 13, nome: 'Nem se mexe', ...CRUZA, hip: [0, 12, 0], cy: 0, lean: -4, hp: 3, ...PE, ease: 'inout' },
      { t: 40, lean: -4, ease: 'linear' },
      { t: 46, ...REPOUSO, ease: 'inout' },
    ] },
  { id: 'madara.susanoo_agarra', nome: 'Susanoo: agarrou', tecla: 'C', fim: 86, livre: 64, nova: 1, alvo: 1,
    marcas: [{ t: 4, n: 'agarra', hit: 1 }, { t: 14, n: 'aperta', hit: 1 }, { t: 24, n: 'aperta', hit: 1 }, { t: 34, n: 'aperta', hit: 1 }, { t: 44, n: 'aperta', hit: 1 }, { t: 54, n: 'aperta', hit: 1 }, { t: 64, n: 'arremessa', hit: 1 }],
    chaves: (() => {
      const k = [
        { t: 0, atrasoE: .6, hip: [0, 11, -1], cy: -34, lean: 2, ra: [48, -10], la: [-10, -30], hp: 2, fr: [-3.8, 0, -3.4], fl: [3.2, 0, 2.6] },
        { t: 2, cy: -38, ra: [54, -6], ease: 'out' },
        { t: 4, nome: 'Agarra', hip: [0, 10.8, 2], cy: 30, lean: 10, ra: [-28, 12], xr: 1.2, la: [-60, -56], hp: 0, ease: 'in' },
        { t: 6, cy: 36, ra: [-34, 18], xr: 1, ease: 'out' },
        { t: 11, nome: 'Ergue', hip: [0, 11.8, 1], cy: 26, lean: -4, ra: [-24, 34], la: [-26, -72], hp: -12, ease: 'inout' },
      ];
      // cada aperto: 1 tick de punho puxando pra baixo, 4 pra assentar (nos ticks do dano)
      [14, 24, 34, 44, 54].forEach((t, i) => k.push(
        { t: t - 1.5, cy: 26, lean: -4 - i * .6, ra: [-24, 36 + i], hp: -12, hip: [0, 11.8, 1], ease: 'linear' },
        { t, ...(i ? {} : { nome: 'Aperta' }), cy: 32, lean: 3, ra: [-28, 22], hip: [0, 11.3, 1.4], hp: -8, ease: 'in' },
        { t: t + 4, cy: 26, lean: -4 - i * .6, ra: [-24, 34 + i], hip: [0, 11.8, 1], hp: -12, ease: 'inout' }));
      k.push(
        { t: 62, nome: 'Arma o arremesso', hip: [0, 10.4, -2.6], cy: -44, lean: -12, ra: [58, 48], la: [14, 8], hp: -4, ease: 'inout' },
        { t: 63, cy: -46, ease: 'linear' },
        { t: 65, nome: 'Arremessa', hip: [0, 9.8, 4], cy: 34, lean: 26, ra: [-26, 0], xr: 1.2, la: [-76, -46], hp: -10, fr: [-3.6, 0, 9], ease: 'in' },
        { t: 67, cy: 48, lean: 30, ra: [-38, -16], xr: 1, la: [-86, -58], ease: 'out' },
        { t: 74, cy: 46, lean: 28, ease: 'linear' },
        { t: 86, ...REPOUSO, hip: [0, 12, 3], fr: [-2, 0, 3], fl: [2, 0, 3], ease: 'inout' });
      return k;
    })() },
  { id: 'madara.mangekyo_olhar', nome: 'Mangekyo', tecla: 'X', fim: 55.5, livre: 50, nova: 1, alvo: 1,
    marcas: [{ t: 15, n: 'olhos acendem', hit: 1 }, { t: 17, n: 'a maldição pega', hit: 1 }],
    chaves: [
      { t: 0, ...PE, hip: [0, 11.8, 0], lean: 5, hp: 14, ra: [6, -80], la: [-6, -80] },
      { t: 3.4, nome: 'Baixa o rosto', hip: [0, 11.6, 0], lean: 12, hp: 32, ra: [16, -74], la: [-16, -74], ease: 'out' },
      { t: 14.5, lean: 14, hp: 35, ease: 'linear' },
      { t: 17.5, nome: 'Abre os olhos', hip: [0, 12, .8], lean: -3, hp: -4, ra: [34, -62], la: [-34, -62], ease: 'in' },
      { t: 19.5, lean: -6, hp: -8, ra: [40, -58], la: [-40, -58], ease: 'out' },
      { t: 34.5, lean: -5, hp: -6, ease: 'linear' },
      { t: 37.5, nome: 'Prende', hip: [0, 11.6, 1.2], cy: 0, lean: 7, hp: 4, ra: [24, -78], la: [-24, -78], ease: 'in' },
      { t: 45.5, lean: 5, hp: 3, ease: 'inout' },
      { t: 55.5, ...REPOUSO, ease: 'inout' },
    ] },
  { id: 'madara.izanami_uso', nome: 'Izanami: grava', tecla: 'Shift+X', fim: 30, livre: 8, nova: 1,
    marcas: [{ t: 0, n: 'começa a gravar', hit: 1 }],
    chaves: [
      { t: 0, hip: [0, 11.6, 0], lean: 8, hp: 16, ra: [-8, 20], sr: [1, -1, 1.5], la: [-14, -72], ...PE },
      { t: 2, nome: 'Cobre o olho', lean: 10, hp: 14, ra: [-18, 46], sr: [2.4, -2.4, 2.6], ease: 'out' },
      { t: 9, lean: 11, hp: 16, ease: 'linear' },
      { t: 12, nome: 'Sela o destino', ...ZERO, hip: [0, 12, .4], cy: -20, lean: -5, ra: [52, -6], xr: 1.12, la: [-20, -72], hp: -6, ease: 'in' },
      { t: 14, cy: -24, ra: [58, -12], xr: 1, ease: 'out' },
      { t: 21, ra: [56, -14], ease: 'linear' },
      { t: 30, ...REPOUSO, ease: 'inout' },
    ] },
  { id: 'madara.izanami_volta', nome: 'Izanami: volta', tecla: 'Shift+X', fim: 118, livre: 110, nova: 1,
    marcas: [{ t: 22, n: 'olhos acendem', hit: 1 }, { t: 50, n: 'o tempo volta', hit: 1 }, { t: 110, n: 'fim da volta', hit: 1 }],
    chaves: [
      { t: 0, ...PE, hip: [0, 11.7, 0], lean: 6, hp: 16, ra: [6, -78], la: [-6, -78] },
      { t: 4, nome: 'Selo', ...SELO, lean: 9, hp: 26, ease: 'out' },
      { t: 19, lean: 10, hp: 28, ease: 'linear' },
      { t: 22, nome: 'Abre os olhos', hip: [0, 12, .4], lean: -2, hp: -5, ease: 'in' },
      { t: 24, lean: -4, hp: -8, ease: 'out' },
      { t: 44, lean: -3, hp: -6, ease: 'linear' },
      { t: 50, nome: 'O tempo volta', ...ZERO, hip: [0, 12, 0], lean: -12, hp: -20, ra: [64, -6], la: [-64, -6], fr: [-2.6, .8, 1.6], fl: [2.6, 1.8, 3.6], ease: 'inout' },
      { t: 80, lean: -16, ra: [70, 4], la: [-70, 4], hp: -24, ease: 'inout' },
      { t: 107, lean: -14, ra: [66, 0], la: [-66, 0], ease: 'inout' },
      { t: 110, nome: 'De volta ao começo', hip: [0, 10.6, 0], lean: 14, hp: 10, ra: [24, -66], la: [-24, -66], ...PE, ease: 'in' },
      { t: 118, ...REPOUSO, ease: 'inout' },
    ] },
  { id: 'madara.agarrao', nome: 'Agarrão no Pescoço', tecla: 'B', fim: 76, livre: 57, alvo: 1, some: [4, 12],
    marcas: [{ t: 4, n: 'some na investida', hit: 1 }, { t: 16, n: 'agarra', hit: 1 }, { t: 49, n: 'esmaga no chão', hit: 1 }],
    chaves: [
      { t: 0, atrasoE: .6, ...PE, hip: [0, 11.6, 0], ra: [8, -78], la: [-8, -78] },
      { t: 3, nome: 'Arma a investida', hip: [0, 8.6, -1], cy: -30, lean: 30, ra: [40, -104], la: [-24, -30], hp: -22, fr: [-3.4, 0, -6.4], fl: [3.2, 0, 3.4], ease: 'out' },
      { t: 4, hip: [0, 8.8, 0], lean: 34, ease: 'linear' },
      { t: 6, hip: [0, 9.6, 2], cy: -20, lean: 46, ra: [30, -110], la: [-34, -100], hp: -38, fr: [-2.4, 3, -8], fl: [2.4, 1, 1], ease: 'out' },
      { t: 12, hip: [0, 9.6, 2], cy: -34, lean: 38, ra: [36, -64], hp: -30, ease: 'linear' },
      { t: 15, nome: 'Surge na frente', hip: [0, 10.2, -1.4], cy: -26, lean: 18, ra: [28, 0], la: [-20, -30], hp: -12, fr: [-3.4, 0, -5.6], fl: [3, 0, 5.4], ease: 'inout' },
      { t: 16, nome: 'Pega o pescoço', hip: [0, 11.4, .6], cy: 26, lean: 2, ra: [-24, 40], xr: 1.12, la: [-44, -66], hp: -10, ease: 'in' },
      { t: 18, cy: 32, lean: -7, ra: [-28, 48], xr: 1, la: [-40, -62], hp: -18, ease: 'out' },
      { t: 24, nome: 'Ergue, sem pressa', hip: [0, 11.8, .4], cy: 24, lean: -5, ra: [-24, 44], la: [-10, -84], hp: -16, ease: 'inout' },
      { t: 34, nome: 'Encara', hip: [0, 11.8, 1], cy: 20, lean: 0, tilt: 3, ra: [-22, 41], hp: -8, ease: 'inout' },
      { t: 41, cy: 20, lean: 1, hp: -7, ease: 'linear' },
      { t: 45.4, nome: 'Puxa pro alto', hip: [0, 12, -1], cy: 8, lean: -14, tilt: 0, sr: [-1.6, 1, 2], ra: [-4, 62], la: [-50, -20], hp: -20, ease: 'inout' },
      { t: 46, ease: 'linear' },
      { t: 49, nome: 'Esmaga', sr: [0, 0, 0], hip: [0, 7.6, 4], cy: 30, lean: 56, ra: [-10, -40], xr: 1.1, la: [-70, -112], hp: 26, fr: [-5, 0, -5], fl: [5.4, 0, 11], ease: 'in' },
      { t: 51, hip: [0, 6.9, 4.6], cy: 34, lean: 62, ra: [-10, -46], xr: 1, la: [-74, -122], hp: 30, ease: 'out' },
      { t: 58, hip: [0, 7, 4.6], cy: 33, lean: 60, ease: 'linear' },
      { t: 68, nome: 'Levanta e olha de cima', hip: [0, 11.8, 1.2], cy: 6, lean: 4, ra: [18, -76], la: [-22, -76], hp: 24, fr: [-4.6, 0, -1.6], fl: [4.6, 0, 4], ease: 'inout' },
      { t: 76, ...REPOUSO, hip: [0, 12, 1.4], fr: [-2, 0, 1.4], fl: [2, 0, 1.4], ease: 'inout' },
    ],
    // quem é pego: mãos na garganta, pernas soltas, depois as costas no chão
    vitima: (() => {
      const p = (y, z, a) => ({ hip: [0, 12 + y, z], fr: [2.2, y, z], fl: [-2.2, y, z], ...a }), G = 11.4;
      return [
        { t: 0, face: 180, yaw: 180, ...p(0, G + 2), ra: [10, -60], la: [-10, -60] }, { t: 15, ease: 'linear' },
        { t: 17, ...p(7.7, G), lean: -10, hp: -26, ra: [-74, 22], la: [74, 14], sr: [0, -1, 1], sl: [0, -1, 1.6], fr: [2.2, 9, G + 7], fl: [-2.2, 8.4, G + 5], ease: 'out' },
        { t: 24, lean: 3, hp: -16, ra: [-74, 22], la: [74, 14], sr: [0, -1, 1], sl: [0, -1, 1.6], fr: [2.4, 7.7, G - 1], fl: [-2.4, 8.4, G + 3], ease: 'inout' },
        { t: 28, fr: [2.4, 8.6, G + 4], fl: [-2.4, 7.7, G - 1.6], ease: 'inout' }, { t: 32, fr: [2.4, 7.7, G - 1.6], fl: [-2.4, 8.6, G + 4], ease: 'inout' },
        { t: 36, fr: [2.4, 8.4, G + 3], fl: [-2.4, 7.7, G - 1], ease: 'inout' }, { t: 41, fr: [2.4, 7.7, G + 1.4], fl: [-2.4, 7.9, G - 1], ease: 'inout' },
        { t: 45.4, ...p(8.6, G - 4.6), lean: -8, hp: -22, ra: [-74, 22], la: [74, 14], sr: [0, -1, 1], sl: [0, -1, 1.6], fr: [2.4, 8.6, G], fl: [-2.4, 9, G - 2], ease: 'inout' }, { t: 46, ease: 'linear' },
        { t: 49, hip: [0, 2.4, 10], lean: -86, hp: -70, sr: [0, 0, 0], sl: [0, 0, 0], ra: [56, 30], la: [-56, 30], fr: [3.4, 3, -1.4], fl: [-3.4, 3.6, -1], ease: 'in' },
        { t: 51, hip: [0, 3.2, 10], ra: [70, 34], la: [-70, 34], fr: [3.8, 5, -1], fl: [-3.8, 5.6, -.6], ease: 'out' },
        { t: 56, hip: [0, 2.2, 10], ra: [76, 0], la: [-76, 0], fr: [3.6, .8, -1.8], fl: [-3.6, 1, -1.6], ease: 'in' }, { t: 76, ease: 'linear' },
      ];
    })() },
];
SKILLS.unshift(SKILLS.pop()); // o Agarrão abre a página
// O Agarrão vira três clipes: a investida (espera no "soltar" até pegar ou errar), a pega (começa no tick em que a mão
// fecha) e o alvo (contado a partir de onde o servidor segura quem foi pego).
function EXPORTA(grava, B, T) {
  const A = SKILLS.find(k => k.id === 'madara.agarrao'), PEGA = 16, BATE = 49, ALT = 7.7, LONGE = 11.1;
  // investida: arma, some no tick 4 e já espera com o braço armado de quem vai surgir; errou, volta a ficar em pé
  const surge = A.chaves.find(c => c.t === 15), antes = A.chaves.filter(c => c.t <= 6);
  grava('madara.agarrao_dash', [...antes, { ...surge, t: 10, nome: undefined }, { t: 17, ease: 'linear' }, { t: 26, ...A.chaves[A.chaves.length - 1], hip: [0, 12, 0], fr: [-2, 0, 0], fl: [2, 0, 0], t: 26 }], 26, { soltar: 17 });
  const quando = t => t < .5 ? PEGA - .5 + t * 2 : PEGA + t;
  grava('madara.agarrao_pega', A.chaves, A.fim - PEGA, { quando, livre: A.livre - PEGA });
  // quem foi pego: o servidor segura os pés a 0,45 bloco, desce em 3 ticks e deixa preso no chão mais 50
  const raiz = t => new T.Vector3(0, t < BATE - 3 ? ALT : ALT * (1 - Math.min(1, (t - BATE + 3) / 3) ** 2), LONGE);
  grava('madara.agarrao_alvo', A.vitima, 83, { quando, raiz, mira: false, reto: true });
  // quem o Mangekyo pega: o corpo trava, as mãos vão pra cabeça e ele cai de joelho até soltar (tick 100)
  const S = (u) => { u = Math.max(0, Math.min(1, u)); return u * u * (3 - 2 * u); }, L = u => { u = Math.max(0, Math.min(1, u)); return u * u * u * (u * (u * 6 - 15) + 10); }, mx = (a, b, u) => a + (b - a) * u, preso = [];
  for (let t = 0; t <= 114; t++) {
    const q = t / 20, x = S(q / .06) * (1 - S((q - 5) / .5)), jo = L((q - .5) / 1.1) * (1 - L((q - 5) / .7));
    preso.push({ t, hip: [0, 11.9 - .5 * x - 3.6 * jo, -1.2 * jo], lean: mx(-9 * x, 20, jo), tilt: 3 * jo * Math.sin(q * 1.3), ra: [mx(30, 42, x), mx(-84 + 22 * x, 58, jo)], la: [mx(-30, -42, x), mx(-84 + 22 * x, 52, jo)], hp: mx(-14 * x, 22, jo), fr: [-2.6, 0, .6 - 5 * jo], fl: [2.6, 0, -.6 + 5 * jo], ease: 'linear' });
  }
  grava('madara.mangekyo_preso', preso, 114, { mira: false, enxuga: true, livre: 104 });
  return ['madara.agarrao'];
}
const api = { EXPORTA, SKILLS }; if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
