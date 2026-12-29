// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Luffy: as técnicas em poses-chave (t em ticks contados do aperto da tecla, 20 = 1 s). "nome" = entra na folha.
// Os ticks dos golpes são os do código (LuffyMoves e os relógios da LuffyFx) e não mudam. CLIPES = um por arquivo do
// jogo; o número no fim é o Gear. O braço de borracha é desenhado pela LuffyFx a partir do ombro de verdade: aqui "ra" e
// "la" dizem pra onde ele vai, e o que faz a força é o tronco.
// Referências (mangá e anime). CLARAS: Pistol = o ombro de trás bem recuado, depois o corpo inteiro vai junto do soco, o
// outro braço jogado pra trás; Bazooka = as duas mãos esticadas lá atrás com o peito aberto, depois as duas palmas na
// frente; Gear 2 = pernas bem abertas, um punho no chão e o outro antebraço no joelho; Gear 3 = morde o polegar e sopra;
// Gear 4 = punhos erguidos dos lados, peito estufado; Gear 5 = rindo de cabeça pra trás, a mão na testa e uma perna no
// ar. SEM pose clara: Rifle, Fusen e a palma do Nika (só melhorados, no jeito leve dele).
(function (root) {
const PARADO = { hip: [0, 11.9, 0], fr: [-2.2, 0, .6], fl: [2.2, 0, -.6], ra: [30, -84], la: [-30, -84], yaw: 0, cy: 0, lean: 0, tilt: 0, hp: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0 };
const FIM = { ...PARADO, ease: 'inout' };
const BASE = { yaw: 0, tilt: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0 };
// ombro direito lá atrás, a esquerda apontando o alvo / o corpo inteiro no soco
const ARMA = (y = 0) => ({ ...BASE, hip: [0, 10.2 - y, -2], fr: [-3.2, 0, -6], fl: [3, 0, 3.6], cy: -46, lean: -10, tilt: 3, ra: [-150, -4], la: [-40, 4], hp: 4 });
// o pé da frente fica onde a perna alcança esticada
const PASSO = (h, z) => +(z + Math.sqrt(139 - h * h)).toFixed(1);
const SOCO = (y = 0, x = 3, tr = -7, z = 3.4) => ({ ...BASE, hip: [0, 9.4 - y, z], fr: [-x - .2, 0, tr], fl: [x, 0, PASSO(9.4 - y, z)], cy: 48, lean: 24, tilt: -3, ra: [48, 2], la: [-86, -28], hp: -10 });
const LARGO = y => ({ ...BASE, hip: [0, y, 0], fr: [-4.4, 0, -4.4], fl: [4.4, 0, 4.4] });

// ---- a barragem: um ombro por vez, cada vez mais fundo, e o último soco no tick certo ----
function barragem(dur, fim, passo, y, forca = 1) {
  const l = [{ t: 0, ...LARGO(y + .6), cy: -24, lean: 4, ra: [-40, -20], la: [-24, 0], re: .4, hp: 0 }], g = 34 * forca;
  let i = 0;
  for (let t = passo; t < dur - 3.4; t += passo, i++) { const d = i % 2 ? -1 : 1, u = t / dur; l.push({ t: +t.toFixed(2), ...LARGO(y - .8 * u + .25 * d), nome: i === 1 ? 'Um ombro por vez' : undefined, cy: d * g, lean: 14 + 6 * u, tilt: -d * 4, ra: d > 0 ? [g, 2] : [-g - 40, -14], re: d > 0 ? 0 : .7, la: d > 0 ? [g + 40, -14] : [-g, 2], le: d > 0 ? .7 : 0, xr: d > 0 ? 1.1 : 1, xl: d > 0 ? 1 : 1.1, hp: -10, ease: 'inout' }); }
  return [...l, { t: dur - 1.6, nome: 'Guarda o último', ...ARMA(1), fr: [-4.4, 0, -5.4], fl: [4.4, 0, 4.4], ease: 'inout' },
    { t: dur, nome: 'O último', ...SOCO(1, 4.2, -5.4), xr: 1.16, ease: 'in' }, { t: dur + 1.4, ...SOCO(1, 4.2, -5.4), lean: 20, ease: 'out' }, { t: dur + 5, ease: 'linear' }, { t: fim, ...FIM }];
}
// ---- as duas mãos: lá atrás até T1, na frente no T2 ----
const bazuca = (T1, T2, sai, fim, y = 0, extra = 0) => [
  { t: 0, ...PARADO },
  { t: T1 * .8, nome: 'As mãos lá atrás', ...BASE, hip: [0, 10.2 - y, 1.4], fr: [-3.4, 0, -4.6], fl: [3.2, 0, 5.4], cy: 0, lean: 20 + extra, ra: [160, -4], la: [-160, -4], sr: [0, 0, -2.4], sl: [0, 0, -2.4], hp: -24, ease: 'out' },
  { t: T1, lean: -8 - extra * .4, hip: [0, 10.4 - y, -1.6], ra: [168, 6], la: [-168, 6], hp: 4, ease: 'inout' },
  { t: T2, nome: 'As duas palmas', hip: [0, 9.6 - y, 2.8], fl: [3.2, 0, 7], lean: 26 + extra, ra: [-4, 6], la: [4, 6], sr: [0, 0, 1.8], sl: [0, 0, 1.8], xr: 1.12, xl: 1.12, hp: -18, ease: 'in' },
  { t: T2 + 1.4, lean: 22 + extra, xr: 1, xl: 1, ease: 'out' }, { t: sai, nome: 'Segura o tranco', lean: 18 + extra, hip: [0, 9.8 - y, 1.6], ease: 'linear' }, { t: fim, ...FIM }];
// gargalhada do Nika: a mão na testa, a barriga pra cima, uma perna no ar
const RI = (t, d) => ({ t, ...BASE, hip: [0, 11.6 + .4 * d, -.6], fr: [-2.6, 0, .4], fl: [3.2, 3.4 + 1.6 * d, 7.6], cy: 6, lean: -20 - 3 * d, tilt: 3 * d, ra: [-24, 62], re: .75, la: [-58, -30 + 8 * d], le: .3, hp: -24 - 4 * d, ease: 'inout' });

// Gear 2: agachado com o punho no chão
const G2 = { ...BASE, hip: [1.4, 8.4, -5], fr: [-10.4, 0, .4], fl: [11, 0, .4], cy: 20, lean: 62, ra: [80, -82], sr: [1.4, 0, 0], la: [-190, -56], le: .4, sl: [2.4, 2.4, -1], hp: 50 };

// ---- Kaminari (V do Gear 5), da prévia aprovada em forja/luffy-kaminari. Braços dados em direção do MUNDO (x+ = esquerda
// dele, y+ = cima, z+ = frente). Tempos de power/powers/luffy/Kaminari: pula 7, chega 23, agarra 30, arranca 41, mira 47 (a
// pose espera ali até soltar); dali: joga +4, finca +9, estoura +18, desce +48. ----
const dirB = (p, d) => { const c = (p.cy || 0) * Math.PI / 180, n = Math.hypot(...d), x = d[0] / n, y = d[1] / n, z = d[2] / n, X = x * Math.cos(c) - z * Math.sin(c), Z = x * Math.sin(c) + z * Math.cos(c); return [+(Math.atan2(-X, Z) * 57.2958).toFixed(1), +(Math.asin(y) * 57.2958).toFixed(1)]; };
const K = (t, o) => { const p = { ...BASE, cy: 0, lean: 0, hp: 0, ...o, t }; if (o.R) p.ra = dirB(p, o.R); if (o.L) p.la = dirB(p, o.L); delete p.R; delete p.L; return p; };
const LANCA = { hip: [0, 13, 0], fr: [-3.4, .6, -6.4], fl: [2.8, 7.4, 8.4], cy: -48, lean: -16, tilt: 6, R: [-.2, .96, .06], L: [.1, -.5, .85], hp: 14 };
const PENDE = { hip: [0, 14, 0], fr: [-5, 2.4, 1], fl: [5, 2.4, -.6], lean: -4, cy: 4, R: [-.1, 1, .04], L: [1, .1, .1], xr: 1.2, hp: -44 };
const MIRA = 47, JOGA = MIRA + 4, BUM = JOGA + 14, DESCE = BUM + 30;
const KAMINARI = [
  { t: 0, ...PARADO },
  K(3, { nome: 'Vira mola', hip: [0, 6, -.6], fr: [-4, 0, .8], fl: [4, 0, .4], lean: 34, R: [-.45, -.5, -.8], L: [.45, -.5, -.8], hp: -34, ease: 'out' }),
  K(6.4, { hip: [0, 5, -.6], fr: [-4, 0, .8], fl: [4, 0, .4], lean: 40, R: [-.4, -.2, -.95], L: [.4, -.2, -.95], hp: -44, ease: 'inout' }),
  K(8, { nome: 'Dispara', hip: [0, 15, 0], fr: [-1.6, 3, -1.4], fl: [1.6, 3, -.4], lean: -4, R: [-.1, 1, .05], L: [.35, -1, -.1], xr: 1.2, hp: -46, ease: 'out' }),
  K(15, { hip: [0, 14, 0], fr: [-2, 2, -4], fl: [2.4, 6, 3.6], lean: 4, R: [-.15, 1, .1], L: [.6, -.7, -.3], hp: -44, ease: 'inout' }),
  K(23, { nome: 'Chega nas nuvens', hip: [0, 13, 0], fr: [-3.6, 1.4, -3], fl: [3.6, 4, 3.4], lean: -14, R: [-.75, .3, -.5], L: [.85, .3, .3], hp: -34, ease: 'out' }),
  K(26.4, { hip: [0, 12.4, 0], fr: [-3.4, 1, -2.4], fl: [3.4, 3, 3], lean: -8, cy: -22, R: [-.6, -.2, -.7], L: [.4, .8, .3], hp: -46, ease: 'inout' }),
  K(29.4, { nome: 'Agarra o raio', hip: [0, 14, 0], fr: [-3.6, 2, -2.6], fl: [3.6, 3, 1.4], lean: -6, cy: 8, R: [-.12, 1, .06], L: [.9, -.35, .1], xr: 1.2, hp: -48, ease: 'in' }),
  ...[0, 1, 2, 3, 4].map(i => { const d = i % 2 ? 1 : -1; return K(+(30.6 + 1.2 * i).toFixed(2), { ...PENDE, lean: -4 + 5 * d, tilt: -3.5 * d, ease: 'inout' }); }),
  K(39.6, { hip: [0, 14.4, 0], fr: [-3, 6, 4.4], fl: [3, 7, 5.4], lean: 2, R: [-.08, 1, .1], L: [.2, 1, .2], xr: 1.2, hp: -40, ease: 'inout' }),
  K(41.8, { nome: 'Arranca da nuvem', hip: [0, 11.6, 0], fr: [-3.4, 5, 5.6], fl: [3.4, 6, 6.2], lean: 44, cy: 14, R: [-.5, -.1, .85], L: [.5, .3, .8], hp: 6, ease: 'in' }),
  K(44, { hip: [0, 13, 0], fr: [-3.2, 1, -1], fl: [3.2, 3, 2.6], lean: -20, cy: -14, R: [-.7, .6, .1], L: [.8, .4, .3], hp: -30, ease: 'out' }),
  K(MIRA, { nome: 'Para no ar e mira', ...LANCA, ease: 'inout' }),
  K(JOGA - 1.6, { nome: 'Arma tudo', ...LANCA, hip: [0, 13, -1.6], cy: -66, lean: -30, tilt: 10, fl: [2.8, 9.6, 9.6], R: [-.5, .7, -.7], L: [.06, -.36, .93], ease: 'inout' }),
  K(JOGA + .6, { nome: 'Kaminari!', hip: [0, 12, 2], fr: [-3, 5.6, 7], fl: [3, 2, -7], cy: 52, lean: 50, tilt: -8, R: [.05, -.62, .78], xr: 1.22, L: [.55, .35, -.75], hp: -6, ease: 'in' }),
  K(JOGA + 3, { hip: [0, 12, 2], fr: [-3, 4.6, 6], fl: [3, 3, -7.6], cy: 60, lean: 58, tilt: -6, R: [.16, -.7, .7], xr: 1.1, L: [.6, .5, -.7], hp: -14, ease: 'out' }),
  K(BUM, { hip: [0, 12.6, 0], fr: [-3.4, 3, 3], fl: [3.4, 2, -3], cy: 12, lean: 18, R: [-.6, -.6, .5], L: [.7, -.4, .4], hp: 14, ease: 'inout' }),
  K(BUM + 4, { nome: 'Ri no clarão', hip: [0, 13, 0], fr: [-3.6, 6, 6.4], fl: [3.8, 8.4, 7.4], lean: -30, R: [.35, .1, .9], L: [.9, .5, -.2], hp: -34, ease: 'out' }),
  ...[8, 11, 14, 17, 20, 23, 26].map((d, i) => { const q = i % 2; return K(BUM + d, { hip: [0, 13 + q * .5, 0], fr: [-3.6, 6 + q, 6.4], fl: [3.8, 8.4 - q, 7.4], lean: -30 + q * 5, R: [.35, .1 + q * .12, .9], L: [.9, .5, -.2], hp: -34 + q * 6, ease: 'inout' }); }),
  K(DESCE + 8, { nome: 'Desce', hip: [0, 13, 0], fr: [-3.4, 1.4, -2], fl: [3.4, 4, 3], lean: 8, R: [-.8, .5, 0], L: [.8, .5, 0], hp: 10, ease: 'inout' }),
  // cai de uns 46 blocos (quase 3 s): balança até o chão, onde entra o luffy.v5_chao
  ...[16, 24, 32, 40, 48, 56, 64].map((d, i) => { const q = i % 2 ? 1 : -1; return K(DESCE + d, { hip: [0, 13, 0], fr: [-3.4, 1.4, -2 - q], fl: [3.4, 4 - q, 3], lean: 7 + 2 * q, R: [-.8, .5 + .16 * q, 0], L: [.8, .5 - .16 * q, 0], hp: 10, ease: 'inout' }); }),
  { t: DESCE + 74, ...FIM }];
const KAMINARI_CHAO = [K(0, { hip: [0, 10, 0], fr: [-3, 0, 1], fl: [3, 0, 2], lean: 6, R: [-.7, .7, 0], L: [.7, .7, 0], hp: 14 }), K(1.6, { nome: 'Cai quicando', hip: [0, 6.4, 0], fr: [-4, 0, -1], fl: [4, 0, 1.4], lean: 26, R: [-.8, -.5, .2], L: [.8, -.5, .2], hp: -8, ease: 'out' }),
  K(7, { hip: [0, 11.4, 0], fr: [-3, 0, -.6], fl: [3, 0, .8], lean: 2, R: [-.4, -.9, 0], L: [.4, -.9, 0], ease: 'inout' }), { t: 13, ...FIM }];

const CLIPES = {
  // ---- entrar no Gear (segurando ou no H): a pose fecha até o tick 4 e o corpo volta sozinho ----
  'luffy.carga1': [{ t: 0, ...PARADO }, { t: 4, nome: 'O braço pra trás', ...ARMA(), ease: 'out' }, { t: 24, cy: -48, lean: -12, ease: 'linear' }, { t: 34, ...FIM }, { t: 64, ease: 'linear' }],
  // referência clara (anime, contra o Blueno): pernas muito abertas, o punho direito reto no chão entre os pés, a mão
  // esquerda no joelho com o cotovelo pra fora e a cabeça pendurada; depois ele levanta com a palma na frente e o punho atrás
  'luffy.carga2': [
    { t: 0, ...PARADO }, { t: 2.6, nome: 'Ergue o punho', ...BASE, hip: [0, 11.4, -1], fr: [-6, 0, .6], fl: [6, 0, .6], cy: -14, lean: -8, ra: [20, 96], la: [-50, -20], hp: -14, ease: 'out' },
    { t: 5, nome: 'Punho no chão', ...G2, hip: [1.4, 7.6, -5], lean: 67, hp: 40, ease: 'in' }, { t: 6.6, ...G2, ease: 'out' },
    ...[9, 13, 17, 21].flatMap((t, i) => [{ t: t - .2, ...G2, ease: 'linear' }, { t: t + .8, nome: i ? undefined : 'O sangue bombeia', ...G2, hip: [1.4, 7.5 - .15 * i, -5], lean: 67 + i, sl: [2.4, 3.8, -1], hp: 60, ease: 'out' }, { t: t + 2.8, ...G2, ease: 'inout' }]),
    { t: 26, nome: 'Levanta o rosto', ...G2, hip: [1.4, 8.4, -5.2], lean: 56, cy: 16, hp: -26, ease: 'inout' }, { t: 28.4, lean: 59, hp: -30, ease: 'linear' },
    { t: 31, nome: 'Explode o vapor', ...BASE, hip: [0, 9.6, -1.6], fr: [-5.6, 0, -5.4], fl: [5, 0, 5], cy: -44, lean: 8, tilt: 3, ra: [118, -28], re: .4, la: [-44, 8], xl: 1.12, hp: -6, ease: 'in' },
    { t: 32.4, xl: 1, lean: 5, ease: 'out' }, { t: 40, nome: 'Pronto pro Jet', hip: [0, 9.3, -1.6], cy: -47, lean: 7, ease: 'inout' }, { t: 52, ...FIM }, { t: 64, ease: 'linear' }],
  'luffy.carga3': [
    { t: 0, ...PARADO }, { t: 2.4, nome: 'Morde o polegar', ...BASE, hip: [0, 10.8, -.6], fr: [-3.4, 0, -2.4], fl: [3.4, 0, 2.6], cy: 14, lean: 12, ra: [-28, 34], re: .6, la: [-52, -40], hp: 10, ease: 'out' }, { t: 4, lean: 16, hp: 16, ease: 'linear' },
    { t: 7, nome: 'Sopra', hip: [0, 9.8, -1.4], fr: [-4.6, 0, -3.4], fl: [4.6, 0, 3], cy: 6, lean: -16, ra: [-24, 40], la: [-80, -10], hp: -18, ease: 'inout' },
    { t: 12, lean: -21, hp: -24, tilt: 3, ease: 'inout' }, { t: 17, lean: -18, tilt: -2, ease: 'inout' }, { t: 21, ease: 'linear' }, { t: 32, ...FIM }, { t: 64, ease: 'linear' }],
  'luffy.carga4': [
    { t: 0, ...PARADO }, { t: 3, nome: 'Encolhe', ...BASE, hip: [0, 8.6, -1], fr: [-4, 0, -2], fl: [4, 0, 2], lean: 34, ra: [-20, -30], la: [20, -30], re: .7, le: .7, hp: 14, ease: 'out' },
    { t: 5.4, nome: 'Estufa', hip: [0, 10.6, 0], fr: [-5, 0, -2], fl: [5, 0, 2], lean: -12, ra: [84, 34], la: [-84, 34], re: .6, le: .6, hp: -14, ease: 'in' },
    ...[9, 13, 17, 21].map((t, i) => ({ t, hip: [0, i % 2 ? 11.2 : 9.8, 0], lean: i % 2 ? -12 : -5, ra: [84, i % 2 ? 36 : 24], la: [-84, i % 2 ? 36 : 24], ease: 'inout' })), { t: 32, ...FIM }, { t: 64, ease: 'linear' }],
  'luffy.carga5': [{ t: 0, ...PARADO }, { t: 3, nome: 'O coração bate', ...BASE, hip: [0, 10.4, -.6], fr: [-3, 0, -1], fl: [3, 0, 1.6], lean: 26, ra: [-34, -10], re: .6, la: [-30, -70], hp: 22, ease: 'out' }, { t: 5, lean: 29, ease: 'linear' },
    { ...RI(8, 1), nome: 'A gargalhada', ease: 'out' }, RI(11, -1), RI(14, 1), RI(17, -1), RI(20, 1), RI(23, -1), { t: 32, ...FIM }],

  // ---- Z: Pistol ----
  'luffy.pistol1': [{ t: 0, ...ARMA() }, { t: .8, nome: 'Arma', cy: -52, lean: -13, ease: 'out' }, { t: 2.4, nome: 'Pistol', ...SOCO(), xr: 1.14, ease: 'in' }, { t: 3.6, ...SOCO(), ease: 'out' }, { t: 7, lean: 21, ease: 'linear' }, { t: 12, nome: 'O braço volta', ...BASE, hip: [0, 10.8, .4], fr: [-3, 0, -3.4], fl: [3, 0, 4], cy: -14, lean: 4, ra: [10, -60], la: [-30, -60], ease: 'inout' }, { t: 20, ...FIM }],
  'luffy.pistol2': [{ t: 0, nome: 'Jet Pistol', ...SOCO(2.4, 4, -7.4), xr: 1.2 }, { t: 1, ...SOCO(2.4, 4, -7.4), lean: 28, ease: 'out' }, { t: 4, ease: 'linear' }, { t: 7, nome: 'Recolhe', hip: [0, 8.8, 0], fr: [-4, 0, -5], fl: [4, 0, 5], cy: -10, lean: 12, ra: [30, -30], re: .5, la: [-30, -40], hp: -6, ease: 'inout' }, { t: 12, ...FIM }],
  'luffy.pistol3': [
    { t: 0, ...ARMA(), lean: -18, ra: [-160, 40], hp: -8 }, { t: 2.4, nome: 'O punho gigante sobe', hip: [0, 10.6, -3], cy: -50, lean: -24, tilt: 8, ra: [-150, 62], la: [-34, 24], hp: -16, ease: 'out' },
    { t: 6, hip: [0, 10.8, 0], cy: 4, lean: -2, tilt: 0, ra: [6, 70], la: [-60, -10], ease: 'in' },
    { t: 8.4, nome: 'Cai com o peso', hip: [0, 8, 4], fr: [-3.6, 1, -5.4], fl: [3.4, 0, 12.6], cy: 46, lean: 38, tilt: -6, ra: [46, -6], xr: 1.16, la: [-84, 10], hp: -20, ease: 'linear' }, { t: 10, xr: 1, lean: 34, ease: 'out' }, { t: 18, nome: 'Segura o peso', lean: 32, ease: 'linear' },
    { t: 24, nome: 'O ar sai', hip: [0, 10, -1.4], fr: [-3.4, 0, -4.6], fl: [3.2, 0, 3.4], cy: -8, lean: -10, tilt: 5, ra: [0, 0], la: [-70, 0], hp: 0, ease: 'inout' }, { t: 28, lean: 4, tilt: -3, ra: [16, -50], la: [-44, -50], ease: 'inout' }, { t: 36, ...FIM }],
  'luffy.pistol4': [{ t: 0, nome: 'Arma', ...ARMA(1.4) }, { t: 1.4, nome: 'Kong Gun', ...SOCO(1.4), cy: 54, lean: 28, xr: 1.16, ease: 'in' }, { t: 3, ...SOCO(1.4), hip: [0, 7.9, 2.2], lean: 16, ease: 'out' }, { t: 7, ease: 'linear' }, { t: 13, nome: 'O braço encolhe', hip: [0, 9.8, -1], cy: -20, lean: -2, ra: [-20, -20], re: .7, la: [-34, -30], le: .4, hp: 0, ease: 'inout' }, { t: 20, ...FIM }],
  'luffy.pistol5': [
    { t: 0, ...ARMA(), lean: -20, fl: [3.4, 4, 7], hp: -14 }, { t: 1.6, nome: 'Gira o braço rindo', hip: [0, 11, -2.6], cy: -54, lean: -24, tilt: 6, fl: [3.4, 5, 8], ra: [-140, 50], la: [-30, 20], hp: -20, ease: 'out' },
    { t: 4, cy: 0, lean: -4, ra: [0, 74], fl: [3.4, 3, 8], ease: 'in' }, { t: 6, nome: 'Bajrang Gun', ...SOCO(.8, 3.4, -6, 4.4), cy: 50, lean: 34, xr: 1.16, la: [-90, 20], ease: 'linear' }, { t: 7.6, lean: 29, xr: 1, ease: 'out' }, { t: 16, lean: 27, ease: 'linear' },
    { t: 21, hip: [0, 10.6, 0], fr: [-3, 0, -3], fl: [3, 0, 3], cy: 0, lean: 4, ra: [20, -20], la: [-40, -40], hp: 0, ease: 'inout' }, { ...RI(25, 1), nome: 'Shishishi' }, RI(28, -1), { t: 34, ...FIM }],

  // ---- X: Gatling (dura 20, 18, 26, 22 e 24 ticks) ----
  'luffy.gatling1': barragem(20, 30, 2, 9.8), 'luffy.gatling2': barragem(18, 28, 1.4, 8, .8), 'luffy.gatling3': barragem(26, 36, 3.4, 9.2, 1.2), 'luffy.gatling4': barragem(22, 32, 2.4, 8.8, 1.1), 'luffy.gatling5': barragem(24, 34, 3, 10, 1.15),

  // ---- C: Bazooka ----
  'luffy.bazooka1': bazuca(4.4, 6.4, 10, 18),
  'luffy.bazooka2': [
    { t: 0, ...PARADO }, { t: 1.2, nome: 'Encolhe', ...BASE, hip: [0, 7.8, -1.6], fr: [-4.4, 0, -4.6], fl: [4.2, 0, 4.4], lean: 34, ra: [120, -30], la: [-120, -30], sr: [0, 0, -1.6], sl: [0, 0, -1.6], hp: -28, ease: 'out' },
    { t: 2.4, nome: 'Jet Bazooka', hip: [0, 7.6, 3], fl: [4.2, 0, 7.6], lean: 30, ra: [-8, 4], la: [8, 4], sr: [0, 0, 1.6], sl: [0, 0, 1.6], xr: 1.16, xl: 1.16, hp: -26, ease: 'in' }, { t: 3.6, xr: 1, xl: 1, ease: 'out' }, { t: 6.4, lean: 27, ease: 'linear' }, { t: 13, ...FIM }],
  'luffy.bazooka3': bazuca(9, 13.4, 17, 26, .8, 8),
  'luffy.bazooka4': [
    { t: 0, ...PARADO }, { t: 3.2, nome: 'Recolhe os braços', ...BASE, hip: [0, 8.6, -1.4], fr: [-4.6, 0, -4], fl: [4.4, 0, 4], lean: 10, ra: [-10, 4], la: [10, 4], re: .9, le: .9, sr: [0, 0, -1], sl: [0, 0, -1], hp: -4, ease: 'out' },
    { t: 7, nome: 'Abre as asas', hip: [0, 10, -1], lean: -14, ra: [94, 24], la: [-94, 24], re: 0, le: 0, hp: -10, ease: 'inout' },
    { t: 10, nome: 'Leo Bazooka', hip: [0, 8.2, 3.6], fl: [4.4, 0, 8], lean: 32, ra: [-6, 6], la: [6, 6], sr: [0, 0, 1.6], sl: [0, 0, 1.6], xr: 1.14, xl: 1.14, hp: -24, ease: 'in' }, { t: 11.6, hip: [0, 8.6, 1], lean: 22, xr: 1, xl: 1, ease: 'out' }, { t: 15, ease: 'linear' }, { t: 27, ...FIM }],
  'luffy.bazooka5': [
    { t: 0, ...PARADO }, { t: 6.4, nome: 'Abre bem os braços', ...BASE, hip: [0, 11, -1.4], fr: [-3.6, 0, -3], fl: [3.4, 3, 6], lean: -20, ra: [100, 22], la: [-100, 22], sr: [0, 0, -1.4], sl: [0, 0, -1.4], hp: -20, ease: 'out' }, { t: 7, ease: 'linear' },
    { t: 9.2, nome: 'CLAP!', hip: [0, 9.4, 2.4], fr: [-3.6, 0, -5], fl: [3.4, 0, 6.6], lean: 24, ra: [-20, 4], la: [20, 4], sr: [0, 0, 1.6], sl: [0, 0, 1.6], hp: -14, ease: 'in' },
    { t: 10.6, lean: 18, tilt: 3, ease: 'out' }, { t: 12.4, tilt: -3, ease: 'inout' }, { t: 14.4, tilt: 2, ease: 'inout' }, { t: 17, tilt: 0, ease: 'inout' }, { ...RI(22, 1), nome: 'Shishishi' }, { t: 29, ...FIM }],

  // ---- V: o golpe grande de cada Gear ----
  'luffy.v1': [{ t: 0, ...ARMA(1), ra: [-150, -4] }, { t: .9, nome: 'Torce o braço', cy: -58, lean: -8, tilt: 10, ease: 'out' }, { t: 2.6, nome: 'Rifle', ...SOCO(.6), cy: 54, tilt: -10, xr: 1.18, ease: 'in' }, { t: 4, ...SOCO(.6), tilt: -7, ease: 'out' }, { t: 8, ease: 'linear' }, { t: 13, ...BASE, hip: [0, 10.8, .4], fr: [-3, 0, -3.4], fl: [3, 0, 4], cy: -14, lean: 4, ra: [10, -60], la: [-30, -60], ease: 'inout' }, { t: 20, ...FIM }],
  // de cabeça pra baixo em cima do alvo: "pra cima" da pose é pra baixo no mundo
  'luffy.v2': [
    { t: 0, ...PARADO }, { t: .4, hip: [0, 8, 0], fr: [-3, 0, 0], fl: [3, 0, 0], lean: 30, ra: [100, -40], la: [-100, -40], ease: 'out' },
    { t: 3, nome: 'De ponta-cabeça', ...BASE, hip: [0, 12, 0], fr: [-2.4, 4.6, 7.4], fl: [2.4, 1.4, -4], cy: -36, lean: -6, ra: [-34, 36], re: .7, la: [-14, 72], hp: -34, ease: 'out' }, { t: 4.8, cy: -40, ease: 'linear' },
    { t: 6, nome: 'Soco pro chão', fr: [-2.2, .6, -2.6], fl: [2.2, .4, 1.4], cy: 26, lean: 4, ra: [8, 88], re: 0, xr: 1.16, sr: [0, 1.6, 0], la: [-70, -10], hp: -44, ease: 'in' }, { t: 7.6, xr: 1, ease: 'out' }, { t: 14, nome: 'Fica no soco', cy: 24, ease: 'linear' },
    { t: 19, nome: 'Dá o mortal', hip: [0, 12, 0], fr: [-2.6, 6.6, 7.6], fl: [2.6, 7, 7], cy: 0, lean: 30, ra: [-6, -36], la: [6, -36], sr: [0, 0, 0], hp: 20, ease: 'inout' },
    { t: 24, nome: 'Cai de pé', hip: [0, 9.4, 0], fr: [-3.4, 0, -2.6], fl: [3.4, 0, 3], lean: 22, ra: [60, -50], la: [-60, -50], hp: -14, ease: 'in' }, { t: 26, ...FIM }],
  // os membros saem em volta do balão: só abrem, sopram e balançam
  'luffy.v3': [{ t: 0, ...PARADO }, { t: 2, nome: 'Puxa o ar', ...BASE, lean: 0, hp: 14, ra: [60, -50], la: [-60, -50], ease: 'out' }, { t: 5, nome: 'Fusen', fr: [-5, 1.6, 0], fl: [5, 1.6, 0], ra: [92, 14], la: [-92, 14], hp: -22, ease: 'out' },
    ...[9, 13, 17, 21].map((t, i) => { const d = i % 2 ? 1 : -1; return { t, ra: [92, 10 + 8 * d], la: [-92, 10 - 8 * d], fr: [-5, 1.6, 1.4 * d], fl: [5, 1.6, -1.4 * d], hp: -18 + 3 * d, ease: 'inout' }; }),
    { t: 25, nome: 'Solta o ar', ra: [80, 0], la: [-80, 0], hp: 6, ease: 'inout' }, { t: 31, ...FIM }],
  'luffy.v4': [{ t: 0, nome: 'Arma o punho gigante', ...ARMA(2), cy: -56 }, { t: 1.4, nome: 'King Kong Gun', ...SOCO(2, 3.7, -7.4), cy: 58, lean: 32, xr: 1.18, ease: 'in' }, { t: 3, ...SOCO(2, 3.7, -7.4), hip: [0, 7.6, 1.6], cy: 54, lean: 18, ease: 'out' }, { t: 9, ease: 'linear' }, { t: 14, nome: 'O braço encolhe', hip: [0, 9.6, -1], cy: -20, lean: -2, ra: [-20, -20], re: .7, la: [-34, -30], hp: 0, ease: 'inout' }, { t: 20, ...FIM }],
  // o V do Gear 5 (Kaminari): KAMINARI, logo abaixo
  'luffy.v5': KAMINARI, 'luffy.v5_chao': KAMINARI_CHAO,
};

const PE = { hip: [0, 11.9, 0], fr: [-2.2, 0, .8], fl: [2.2, 0, -.8], ra: [30, -84], la: [-30, -84] };
const PENDURA = [{ t: 0, ...PE }, ...Array.from({ length: 16 }, (_, i) => { const d = i % 2 ? 1 : -1; return { t: 1.5 + i * 2, hip: [0, 11, -.6], lean: -10 + 4 * d, cy: 12 * d, tilt: 4 * d, ra: [60, -20 + 20 * d], la: [-60, -20 - 20 * d], hp: -18 + 8 * d, fr: [-2.8, 0, 2], fl: [2.8, 0, -3], ease: 'inout' }; }), { t: 60, ease: 'linear' }];
const fimDe = n => CLIPES[n][CLIPES[n].length - 1].t, SO = n => ({ chaves: CLIPES[n], fim: fimDe(n) });
const G = ['sem Gear', 'Gear 2', 'Gear 3', 'Gear 4', 'Gear 5'];
const L = (id, nome, tecla, bate, mais = []) => ({ id: 'luffy.' + id, nome, tecla: tecla + ', ' + G[id.slice(-1) - 1], ...SO('luffy.' + id), marcas: [...bate.map(([t, n]) => ({ t, n, hit: 1 })), ...mais.map(([t, n]) => ({ t, n }))].sort((a, b) => a.t - b.t) });
const SKILLS = [
  L('pistol1', 'Pistol', 'Z', [[2.4, 'soco']]), L('pistol2', 'Jet Pistol', 'Z', [[0, 'soco']]), L('pistol3', 'Gigant Pistol', 'Z', [[8.4, 'soco']], [[18, 'o ar sai']]), L('pistol4', 'Kong Gun', 'Z', [[1.4, 'soco']]), L('pistol5', 'Bajrang Gun', 'Z', [[6, 'soco']], [[17, 'encolhe']]),
  L('gatling1', 'Gatling', 'X', [[20, 'último soco']], [[2, 'começa']]), L('gatling2', 'Jet Gatling', 'X', [[18, 'último soco']], [[2, 'começa']]), L('gatling3', 'Elephant Gatling', 'X', [[26, 'último soco']], [[2, 'começa']]), L('gatling4', 'Kong Organ', 'X', [[22, 'último soco']], [[2, 'começa']]), L('gatling5', 'Gatling do Nika', 'X', [[24, 'último soco']], [[2, 'começa']]),
  L('bazooka1', 'Bazooka', 'C', [[6.4, 'as palmas']]), L('bazooka2', 'Jet Bazooka', 'C', [[2.8, 'as palmas']]), L('bazooka3', 'Grizzly Magnum', 'C', [[13.4, 'as palmas']]), L('bazooka4', 'Leo Bazooka', 'C', [[10, 'as palmas']], [[3, 'os braços sobem']]), L('bazooka5', 'Bazooka do Nika', 'C', [[9.2, 'CLAP']]),
  L('v1', 'Rifle', 'V', [[2.6, 'fura']]), L('v2', 'Jet Mergulho', 'V', [[6, 'soco no chão']], [[1, 'some'], [15, 'mortal']]), L('v3', 'Fusen', 'V', [], [[5, 'cheio'], [25, 'esvazia']]), L('v4', 'King Kong Gun', 'V', [[1.4, 'soco']]), L('v5', 'Kaminari', 'V', [[56, 'finca'], [65, 'estoura']], [[7, 'pula'], [30, 'agarra o raio'], [41, 'arranca'], [47, 'mira'], [51, 'joga']]),
  { id: 'luffy.carga2', nome: 'Entra no Gear 2', tecla: 'H', ...SO('luffy.carga2'), marcas: [{ t: 2.6, n: 'ergue o punho' }, { t: 5, n: 'punho no chão', hit: 1 }, { t: 9, n: 'bombeia' }, { t: 13, n: 'bombeia' }, { t: 17, n: 'bombeia' }, { t: 21, n: 'bombeia' }, { t: 31, n: 'levanta soltando vapor' }] }, { id: 'luffy.carga3', nome: 'Entra no Gear 3', tecla: 'H', ...SO('luffy.carga3'), marcas: [{ t: 5, n: 'sopra' }] }, { id: 'luffy.carga4', nome: 'Entra no Gear 4', tecla: 'H', ...SO('luffy.carga4'), marcas: [{ t: 5, n: 'estufa' }] }, { id: 'luffy.carga5', nome: 'Entra no Gear 5', tecla: 'B, barra cheia', ...SO('luffy.carga5'), marcas: [{ t: 0, n: 'tambor' }, { t: 8, n: 'tambor' }, { t: 20, n: 'tambor' }] },
  { id: 'luffy.carga1', nome: 'Volta do Gear 2', tecla: 'Shift+H', ...SO('luffy.carga1'), marcas: [{ t: 4, n: 'braço pra trás' }] },
];
// tick em que andar já corta a pose (quando o golpe solta o corpo)
const LIVRE = { carga1: 8, carga2: 8, carga3: 8, carga4: 8, carga5: 10, pistol1: 8, pistol2: 6, pistol3: 20, pistol4: 8, pistol5: 18, gatling1: 26, gatling2: 24, gatling3: 32, gatling4: 28, gatling5: 30, bazooka1: 14, bazooka2: 11, bazooka3: 21, bazooka4: 18, bazooka5: 19, v1: 10, v3: 28, v4: 12, v5_chao: 5 };
const EXPORTA = grava => { for (const n in CLIPES) { const c = n.split('.')[1]; grava(n, CLIPES[n], fimDe(n), { livre: LIVRE[c], mira: !/carga|v2|v3|v5/.test(c), ...(c === 'v5' && { soltar: MIRA, reto: true }) }); } return SKILLS.map(k => k.id); };
const api = { SKILLS, CLIPES, PARADO, PE, PENDURA, fimDe, EXPORTA }; if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
