// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Sukuna: as técnicas em poses-chave (t em ticks contados do aperto da tecla, 20 = 1 s). "nome" = entra na folha.
// Os ticks dos golpes são os do código (power/powers/sukuna) e não mudam. CLIPES = um por arquivo do jogo; SKILLS = o que
// a página mostra, às vezes juntando clipes.
// Referências (mangá e anime). CLARAS: Desmantelar = braço direito esticado na altura do ombro, a mão aberta mandando o
// corte, o corpo solto; sinal do Corte que Parte o Mundo = as palmas juntas na frente do queixo; Fuga = de lado feito
// arqueiro, um braço reto pro alvo e a outra mão puxando a flecha no peito; Teia = agachado, pernas abertas e as DUAS
// mãos espalmadas no chão, uma ao lado da outra. SEM pose clara: palavras do canto, Clivar no pescoço e o combo (só
// melhorados, com ele sempre folgado: a mão que não bate descansa, o queixo fica alto).
(function (root) {
const PARADO = { hip: [0, 11.9, 0], fr: [-2.2, 0, .6], fl: [2.2, 0, -.6], ra: [30, -84], la: [-30, -84], yaw: 0, cy: 0, lean: 0, tilt: 0, hp: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0 };
const FIM = { ...PARADO, ease: 'inout' };
const SOLTA_E = { la: [-34, -72], le: 0 }, SOLTA_D = { ra: [34, -72], re: 0 };
const BASE = { hip: [0, 11.3, 0], fr: [-2.8, 0, -2.6], fl: [2.6, 0, 2.6], yaw: 0, tilt: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0] };
const GUARDA = { ...BASE, cy: -10, lean: 3, ra: [14, -46], re: .4, la: [-16, -30], le: .3, hp: 0 };

// ---- corrida: 7 ticks a cada dois passos, joelho alto na frente e braços contra as pernas ----
function corre(t0, ate) {
  const l = [], R = Math.PI / 180;
  for (let t = t0; t <= ate + .01; t += .875) {
    const w = 2 * Math.PI * (t - t0) / 7, s = Math.sin(w), c = Math.cos(w), y = 10.9 + .9 * Math.abs(s);
    const pe = (v, x) => { const a = (v > 0 ? 66 * v : 50 * v) * R; return [x, Math.max(0, y - 11.8 * Math.cos(a)), 11.8 * Math.sin(a) - 1.5]; };
    l.push({ t: +t.toFixed(3), hip: [0, y, 0], fr: pe(s, -1.7), fl: pe(-s, 1.7), yaw: 0, cy: s * -15, tilt: s * 2, lean: 27 + 3 * Math.abs(c), ra: [16 - 6 * s, -84 - 58 * s], la: [-16 - 6 * s, -84 + 58 * s], re: .45, le: .45, hp: -8, ease: 'linear' });
  }
  return l;
}
const SAIDA = [{ t: 0, ...PARADO }, { t: 2.2, nome: 'Abaixa', hip: [0, 9.4, -.6], fr: [-2.4, 0, -4.6], fl: [2.4, 0, 3.6], cy: 12, lean: 32, ra: [40, -128], la: [-20, -40], re: .4, le: .4, hp: -6, ease: 'out' }];

const CLIPES = {
  // ---- corpo a corpo: a mão abre um corte no ar (sai no tick 1) e o soco chega no tick de sempre ----
  'sukuna.combo1': [
    { t: 0, ...PARADO },
    { t: .8, ...BASE, cy: 14, lean: -2, la: [-30, 62], ...SOLTA_D, ease: 'out' },
    { t: 1.4, nome: 'Corta de cima', cy: 2, lean: 5, la: [8, 0], ease: 'in' },
    { t: 2, cy: -8, lean: 9, la: [36, -40], ease: 'out' },
    { t: 3.2, nome: 'Recolhe', cy: 24, lean: 2, la: [-34, -46], le: .8, ra: [10, -30], re: .3, ease: 'inout' },
    { t: 4, nome: 'Jab', hip: [0, 11, 1.4], fl: [2.6, 0, 4.4], cy: -32, lean: 7, la: [-32, 3], le: 0, xl: 1.12, ra: [42, -50], re: .8, ease: 'in' },
    { t: 5, xl: 1, cy: -28, ease: 'out' }, { t: 7, ease: 'linear' }, { t: 10, ...GUARDA, fl: [2.6, 0, 4.4], ease: 'inout' }],
  'sukuna.combo2': [
    { t: 0, ...GUARDA },
    { t: .8, cy: -26, lean: 0, ra: [86, 4], re: 0, la: [-10, -40], ease: 'out' },
    { t: 1.4, nome: 'Corta de lado', cy: 0, lean: 4, ra: [6, -1], ease: 'in' },
    { t: 2, cy: 18, ra: [-52, -6], ease: 'out' },
    { t: 3.8, nome: 'Carrega', hip: [0, 10.8, -1], cy: -34, lean: -2, ra: [36, -34], re: .85, la: [-18, -14], le: .2, ease: 'inout' },
    { t: 5, nome: 'Direto', hip: [0, 10.8, 2.2], fr: [-2.8, 0, -4.4], fl: [2.6, 0, 4.6], cy: 38, lean: 9, ra: [38, 2], re: 0, xr: 1.14, la: [-44, -52], le: .8, ease: 'in' },
    { t: 6, xr: 1, cy: 34, ease: 'out' }, { t: 9, ease: 'linear' }, { t: 12, ...GUARDA, fr: [-2.8, 0, -4.4], fl: [2.6, 0, 4.6], ease: 'inout' }],
  'sukuna.combo3': [
    { t: 0, ...GUARDA },
    { t: .8, hip: [0, 10.8, 0], cy: 14, lean: 8, la: [-34, -66], le: 0, ra: [26, -40], ease: 'out' },
    { t: 1.4, nome: 'Corta subindo', cy: 2, lean: 2, la: [6, 14], ease: 'in' },
    { t: 2, cy: -10, lean: -4, la: [34, 56], ease: 'out' },
    { t: 3.9, nome: 'Desce o ombro', hip: [0, 9.6, .4], cy: 22, lean: 16, tilt: 6, la: [-18, -76], le: .6, ra: [18, -24], re: .3, hp: -6, ease: 'inout' },
    { t: 5, nome: 'Gancho', hip: [0, 12.2, 1.6], fr: [-2.8, 0, -1.6], fl: [2.6, 0, 2.8], cy: -26, lean: -9, tilt: -4, la: [-20, 72], le: 0, xl: 1.1, ra: [40, -62], hp: -14, ease: 'in' },
    { t: 6, xl: 1, lean: -7, ease: 'out' }, { t: 9, ease: 'linear' }, { t: 13, ...GUARDA, fr: [-2.8, 0, -1.6], fl: [2.6, 0, 2.8], ease: 'inout' }],
  'sukuna.combo4': [
    { t: 0, ...GUARDA },
    { t: .8, cy: 24, lean: 2, ra: [-56, 2], re: 0, la: [-34, -56], ease: 'out' },
    { t: 1.4, nome: 'Corta de costas de mão', cy: 0, ra: [34, 2], ease: 'in' },
    { t: 2, cy: -18, ra: [84, 0], ease: 'out' },
    { t: 3.9, nome: 'Puxa', hip: [0, 11.2, -.4], fr: [-2.8, .6, -4], fl: [2.4, 0, 1.4], cy: 16, lean: 6, ra: [24, 26], la: [-20, 26], le: 0, ease: 'inout' },
    { t: 5, nome: 'Joelhada', hip: [0, 12, .8], fr: [-1.7, 11, 12.7], fl: [2.2, 0, 1.4], yaw: 10, cy: -16, lean: -12, ra: [44, -46], la: [-34, -40], hp: 8, ease: 'in' },
    { t: 6, fr: [-1.7, 10, 12.5], ease: 'out' }, { t: 9, ease: 'linear' }, { t: 13, ...GUARDA, fr: [-2.8, 0, -2.2], fl: [2.2, 0, 1.4], ease: 'inout' }],
  'sukuna.combo5': [
    { t: 0, ...GUARDA },
    { t: .8, cy: -6, lean: -6, ra: [4, 112], re: 0, la: [-26, -52], ease: 'out' },
    { t: 1.4, nome: 'Corta de cima a baixo', cy: 6, lean: 6, ra: [2, 2], ease: 'in' },
    { t: 2, lean: 13, ra: [0, -58], ease: 'out' },
    { t: 4.6, nome: 'Carrega tudo', hip: [0, 10.6, -2.4], fr: [-3, 0, -5], fl: [3, 0, 3], yaw: -14, cy: -34, lean: -8, ra: [66, -8], re: .7, la: [-30, 4], le: 0, hp: 0, ease: 'inout' },
    { t: 5.1, ease: 'linear' },
    { t: 6, nome: 'Soco final', hip: [0, 9.2, 4.4], fl: [3, 0, 9], yaw: 8, cy: 44, lean: 18, ra: [46, 0], re: 0, xr: 1.2, la: [-64, -36], ease: 'in' },
    { t: 7.4, xr: 1.04, cy: 40, ease: 'out' }, { t: 13, lean: 16, ease: 'linear' }, { t: 20, ...GUARDA, fr: [-3, 0, -2], fl: [3, 0, 4], hip: [0, 11, 1], ease: 'inout' }],
  'sukuna.forte_golpe': [
    { t: 0, hip: [0, 10.8, -1.6], fr: [-3, 0, -5], fl: [3, 0, 3], yaw: -10, cy: -30, lean: -6, ra: [62, -14], re: .8, la: [-26, 74] },
    { t: .8, cy: -24, la: [-22, 60], ease: 'out' },
    { t: 1.4, nome: 'A esquerda corta', cy: -30, lean: 4, la: [-14, -8], ease: 'in' },
    { t: 2, cy: -36, lean: 8, la: [8, -54], ra: [66, -16], ease: 'out' }, { t: 2.3, ease: 'linear' },
    { t: 3, nome: 'A direita soca', hip: [0, 9.6, 3.6], fl: [3, 0, 8], yaw: 8, cy: 42, lean: 16, ra: [44, 0], re: 0, xr: 1.2, la: [-60, -44], ease: 'in' },
    { t: 4.4, xr: 1.04, cy: 38, ease: 'out' }, { t: 10, lean: 14, ease: 'linear' }, { t: 18, ...GUARDA, fr: [-3, 0, -2], fl: [3, 0, 4], hip: [0, 11, 1], ease: 'inout' }],
  'sukuna.barragem_final': [
    { t: 0, ...BASE, hip: [0, 10.6, 1.6], fr: [-3, 0, -4.6], fl: [3, 0, 5], cy: 36, lean: 12, ra: [38, 0], xr: 1.16, la: [-40, -44], le: .7 },
    { t: 1.2, xr: 1.02, ease: 'out' },
    { t: 2.6, nome: 'Cruza a esquerda', cy: 40, lean: 10, la: [58, -8], le: 0, ease: 'inout' },
    { t: 3.3, nome: 'Mais um corte', cy: 22, lean: 8, la: [-32, -2], ease: 'in' },
    { t: 4, cy: 10, lean: 6, la: [-88, 2], ra: [22, -8], ease: 'out' }, { t: 5, cy: 8, la: [-94, 4], ease: 'out' },
    { t: 10, la: [-90, 0], ease: 'linear' }, { t: 18, ...GUARDA, fr: [-3, 0, -2.6], fl: [3, 0, 4], ease: 'inout' }],
  'sukuna.dash': [
    { t: 0, ...PARADO },
    { t: .8, ...BASE, hip: [0, 10, 0], fr: [-2.6, 0, -4.8], fl: [2.6, 0, 4], cy: 18, lean: 20, la: [-78, 4], ra: [40, -60], hp: -4, ease: 'out' },
    { t: 1.4, nome: 'Corta na saída', cy: -4, lean: 25, la: [-6, 4], ease: 'in' },
    { t: 2.2, cy: -20, la: [46, 0], ease: 'out' },
    { t: 4, nome: 'Vai atrás do corte', hip: [0, 9.4, 1.6], fr: [-2.6, 2, -10], fl: [2.6, 0, 5.6], cy: -26, lean: 32, la: [-14, -22], ra: [60, -48], re: .7, hp: -10, ease: 'inout' },
    { t: 10, lean: 34, ease: 'linear' }, { t: 14, ...GUARDA, fr: [-2.6, 0, -3], fl: [2.6, 0, 5.6], ease: 'inout' }],

  // ---- Z: o canto, o sinal e o Corte que Parte o Mundo ----
  'sukuna.canto': [
    { t: 0, ...PARADO },
    { t: 1.6, hip: [0, 11.7, 0], lean: 3, ra: [10, -44], re: .3, ...SOLTA_E, hp: 6, ease: 'out' },
    { t: 4, nome: 'Primeira palavra', hip: [0, 11.8, 0], fr: [-2.6, 0, 1], fl: [2.6, 0, -1], cy: 10, lean: -1, ra: [-2, 4], re: .6, hp: 2, ease: 'out' },
    { t: 10, ra: [-2, 1], ease: 'linear' }, { t: 11.4, lean: 3, ra: [0, -10], hp: 5, ease: 'inout' },
    { t: 14, nome: 'Segunda', cy: 14, lean: -3, tilt: -2, ra: [-6, 22], re: .7, hp: 0, ease: 'out' },
    { t: 20, ra: [-6, 19], ease: 'linear' }, { t: 21.4, lean: 2, ra: [-4, 8], hp: 4, ease: 'inout' },
    { t: 24, nome: 'Terceira', cy: 18, lean: -6, tilt: -3, ra: [-10, 40], re: .8, hp: -5, ease: 'out' },
    { t: 60, lean: -7, hp: -6, ra: [-10, 42], ease: 'inout' }],
  'sukuna.canto_gesto': [
    { t: 0, ...PARADO, fr: [-2.6, 0, 1], fl: [2.6, 0, -1], cy: 18, lean: -6, tilt: -3, ra: [-10, 40], re: .8, ...SOLTA_E, hp: -5 },
    { t: 3, cy: 4, lean: 0, tilt: 0, ra: [6, 6], re: .2, la: [-6, 0], hp: 2, ease: 'inout' },
    { t: 6, nome: 'Junta as palmas', hip: [0, 11.6, 0], cy: 0, lean: 3, ra: [-27, 14], la: [27, 14], re: 0, sr: [0, 0, .4], sl: [0, 0, .4], hp: 13, ease: 'in' },
    { t: 7.5, ra: [-27, 11], la: [27, 11], ease: 'out' }, { t: 20, nome: 'O sinal', lean: 2, hp: 9, ease: 'inout' }, { t: 60, lean: 1, hp: 7, ease: 'inout' }],
  'sukuna.corte_mundo': [
    { t: 0, ...PARADO, hip: [0, 11.6, 0], fr: [-2.6, 0, 1], fl: [2.6, 0, -1], lean: 2, ra: [-27, 11], la: [27, 11], sr: [0, 0, .4], sl: [0, 0, .4], hp: 9 },
    { t: 3.4, nome: 'Ergue o braço', hip: [0, 11.4, -1], fr: [-2.8, 0, -2.6], fl: [2.8, 0, 2], cy: -20, lean: -8, ra: [4, 116], sr: [0, 1, 0], la: [-18, -10], sl: [0, 0, 0], hp: -4, ease: 'out' },
    { t: 5, ra: [4, 122], cy: -23, ease: 'linear' },
    { t: 6, nome: 'Parte o mundo', hip: [0, 10.8, 1.4], fl: [2.8, 0, 4.4], cy: 14, lean: 10, ra: [14, 14], xr: 1.12, sr: [0, 0, 0], la: [-40, -44], hp: 0, ease: 'in' },
    { t: 7, cy: 26, lean: 18, ra: [18, -50], xr: 1, hp: -6, ease: 'linear' },
    { t: 9, cy: 28, lean: 21, ra: [16, -62], la: [-46, -52], ease: 'out' },
    { t: 34, lean: 19, ra: [17, -60], ease: 'linear' },
    { t: 52, nome: 'Endireita', hip: [0, 11.7, 0], cy: 10, lean: -3, ra: [40, -66], la: [-34, -74], hp: -5, ease: 'inout' }, { t: 68, lean: -4, ease: 'linear' }, { t: 86, ...FIM, fl: [2.4, 0, 1] }],
  'sukuna.waffle': [
    { t: 0, ...PARADO, hip: [0, 9.6, 0], fr: [-3, 1, -1.6], fl: [3, 1, 1.6], lean: 12, ra: [-27, 8], la: [27, 8], hp: 2 },
    { t: 3.6, nome: 'Recolhe a palma', hip: [0, 8.2, -2], fr: [-3.4, 1, -5], fl: [3.4, 1, 4], cy: -34, lean: 14, ra: [58, -10], re: .8, la: [-30, -6], hp: -4, ease: 'out' },
    { t: 5.1, cy: -37, ease: 'linear' },
    { t: 6, nome: 'Empurra a grade', hip: [0, 7.8, 2.4], cy: 26, lean: 22, ra: [26, 6], re: 0, xr: 1.16, la: [-44, -40], hp: -10, ease: 'in' },
    { t: 7.4, xr: 1.02, ease: 'out' }, { t: 34, lean: 20, ease: 'linear' },
    { t: 50, nome: 'Recolhe', hip: [0, 9.2, 0], cy: 6, lean: 14, ra: [20, -52], la: [-24, -56], hp: -6, ease: 'inout' }, { t: 66, ...FIM, hip: [0, 11, 0], fr: [-3, 1, -1.6], fl: [3, 1, 1.6], lean: 6 }],
};

// ---- X: Clivar ----
const PEGA = { hip: [0, 11.8, .4], fr: [-3, 0, 2.6], fl: [3, 0, -3], yaw: 0, cy: 14, lean: 4, tilt: 0, sr: [0, 1.6, 1], ra: [10, 53.6], xr: 1.02, re: 0, ...SOLTA_E, xl: 1, sl: [0, 0, 0], hp: -16 };
const PRENSA = { hip: [0, 10.8, 2], fr: [-3, 0, 5], fl: [3, 0, -5.4], yaw: 0, cy: 26, lean: 8, tilt: 0, sr: [0, .6, 0], ra: [27, 16], xr: 1.04, re: 0, la: [-46, -62], xl: 1, sl: [0, 0, 0], hp: -10 };
// a pessoa se debate: o braço cede um pouco, cada vez menos; no fim a mão aperta
const segura = (a, P) => { const l = [], [y, p] = P.ra; for (let t = a, i = 0; t < a + 40; t += 4, i++) { const s = (i % 2 ? 1 : -1) * (1 - (t - a) / 52); l.push({ t, ...P, ra: [y + s * 1.6, p + s * 2.2], lean: P.lean - (t - a) * .06, tilt: s * .8, hp: P.hp - (t - a) * .05, ease: 'inout' }); } return [...l, { t: a + 43, nome: 'Aperta', ...P, lean: P.lean + 2, xr: P.xr - .02, ease: 'in' }, { t: a + 46, ...P, lean: P.lean + 1, ease: 'out' }]; };
const JOGA = P => [
  { t: 0, ...P, lean: P.lean + 1 }, { t: 1, lean: P.lean + 4, ease: 'out' }, { t: 12, lean: P.lean, ease: 'inout' },
  { t: 18.6, nome: 'Leva pra trás', hip: [0, 10.4, -1.8], fr: [-3.2, 0, -4.4], fl: [3.2, 0, 3.4], yaw: -16, cy: -42, lean: -8, ra: [46, 34], sr: [0, 0, 0], xr: 1, la: [-20, -4], hp: 0, ease: 'inout' },
  { t: 21, cy: -46, ra: [50, 36], ease: 'linear' },
  { t: 22.4, cy: 4, lean: 6, ra: [10, 40], xr: 1.1, ease: 'in' },
  { t: 23, nome: 'Arremessa', hip: [0, 9.6, 3.6], fl: [3.2, 0, 7.6], yaw: 6, cy: 34, lean: 20, ra: [34, -4], xr: 1.16, la: [-64, -38], hp: -8, ease: 'linear' },
  { t: 25.5, cy: 46, lean: 26, ra: [10, -52], xr: 1, ease: 'out' }, { t: 32, lean: 24, ease: 'linear' }, { t: 45, ...FIM, hip: [0, 11.8, 1], fr: [-2.4, 0, -.6], fl: [2.4, 0, 2.6] }];
const SOLTA = P => [
  { t: 0, ...P, lean: P.lean + 1 }, { t: 1.4, lean: P.lean - 3, hp: P.hp + 6, ease: 'out' }, { t: 5, nome: 'Fecha a mão', ra: [P.ra[0], P.ra[1] - 3], lean: P.lean - 2, ease: 'inout' }, { t: 21, ease: 'linear' },
  { t: 27, nome: 'Sacode o sangue', hip: [0, 11.6, 0], fr: [-3, 0, 2.2], fl: [3, 0, -2], cy: -10, lean: 0, sr: [0, 0, 0], xr: 1, ra: [24, 34], re: .5, hp: 4, ...SOLTA_E, ease: 'inout' },
  { t: 29, cy: -16, ra: [64, -42], re: 0, lean: 3, ease: 'in' }, { t: 31, ra: [58, -56], ease: 'out' }, { t: 46, hp: 2, ease: 'linear' }, { t: 65, ...FIM }];
Object.assign(CLIPES, {
  'sukuna.clivar_corre': [...SAIDA, ...corre(3, 45)],
  'sukuna.clivar_pega': [
    { t: 0, ...corre(0, 0)[0] },
    { t: 1, cy: -6, ra: [20, -20], ease: 'inout' },
    { t: 2, nome: 'Agarra', hip: [0, 10.4, 1.6], fr: [-2.6, 0, 6], fl: [2.6, 0, -6], cy: 28, lean: 20, ra: [27, 24], sr: [0, .6, 1], xr: 1.08, re: 0, la: [-50, -60], le: 0, hp: -12, ease: 'in' },
    { t: 5.6, nome: 'Ergue pelo pescoço', ...PEGA, lean: 1, ease: 'out' }, ...segura(8, PEGA), { t: 112, ...PEGA, ease: 'linear' }],
  'sukuna.clivar_prensa': [
    { t: 0, ...PEGA }, { t: 1.4, cy: 4, lean: -2, ease: 'out' }, { t: 3, nome: 'Bate na parede', ...PRENSA, lean: 13, xr: 1.12, ease: 'in' }, { t: 5, ...PRENSA, ease: 'out' }, ...segura(8, PRENSA), { t: 113, ...PRENSA, ease: 'linear' }],
  'sukuna.clivar_joga': JOGA(PEGA), 'sukuna.clivar_joga_parede': JOGA(PRENSA), 'sukuna.clivar_solta': SOLTA(PEGA), 'sukuna.clivar_solta_parede': SOLTA(PRENSA),
});

// ---- B: Cravada. No voo o corpo sobe e desce sozinho (BTrack): aqui os pés são contados de onde ele está ----
const TEIA = { hip: [0, 5, -3.4], fr: [-5.2, 0, 5.2], fl: [5.2, 0, 5.2], yaw: 0, cy: 0, lean: 60, tilt: 0, ra: [-16, -74], la: [16, -74], re: 0, le: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], hp: 18 };
const pulsa = t => [{ t: t - 3, lean: 56, hip: [0, 5.5, -3.4], hp: 10, ease: 'inout' }, { t, nome: t === 62 ? 'A teia abre mais' : undefined, lean: 63, hip: [0, 4.7, -3.4], hp: 24, ease: 'in' }, { t: t + 3, lean: 60, hip: [0, 5, -3.4], hp: 18, ease: 'out' }];
Object.assign(CLIPES, {
  'sukuna.b_corre': [...SAIDA, ...corre(3, 40)],
  'sukuna.b_golpe': [
    { t: 0, hip: [0, 9.2, 0], fr: [-2.4, 0, -5], fl: [2.6, 0, 5], yaw: -10, cy: -34, lean: 26, tilt: 8, ra: [40, -78], re: .5, la: [-20, -20], le: .3, hp: -14 },
    { t: 1, nome: 'Gancho correndo', hip: [0, 12, 1], fr: [-2.2, 0, -3], fl: [2, 0, 3], yaw: 6, cy: 28, lean: -8, tilt: -4, ra: [22, 78], re: 0, xr: 1.12, la: [-44, -62], le: 0, hp: -22, ease: 'in' },
    { t: 2.4, xr: 1, fr: [-2, 1.6, -5.6], fl: [2, .6, 1.4], ra: [20, 84], ease: 'out' },
    { t: 7, nome: 'Sobe junto', fr: [-2, 1.4, -4.4], fl: [2, 5.4, 6.6], cy: 20, lean: -4, ra: [24, 70], la: [-54, -30], hp: -26, ease: 'inout' },
    { t: 15, fr: [-2, 2.6, -6.6], fl: [2, 6.6, 7.6], cy: -4, lean: 10, ra: [40, 14], la: [-60, 0], hp: -8, ease: 'inout' },
    { t: 20, nome: 'Mira por cima', hip: [0, 12, 0], fr: [-2, 5, -8.6], fl: [2, 5.4, 7.4], cy: -10, lean: 30, ra: [30, -6], la: [-64, 14], hp: 16, ease: 'inout' },
    { t: 23, nome: 'Pega no ar', cy: 22, lean: 48, ra: [36, -48], xr: 1.1, fr: [-2, 6, -9.4], fl: [2, 5, -8], la: [-70, 10], hp: 26, ease: 'in' },
    { t: 24, xr: 1, ease: 'out' },
    { t: 26, nome: 'Gira por cima', yaw: 0, cy: 0, lean: -26, ra: [2, 98], la: [-6, 92], fr: [-2, 3, 7], fl: [2, 3, 6], hp: -8, ease: 'inout' },
    { t: 27, nome: 'Arremessa pro chão', lean: 44, ra: [4, -16], la: [-6, -14], xr: 1.1, xl: 1.1, fr: [-2, 5, -9], fl: [2, 4.4, -8.4], hp: 10, ease: 'in' },
    { t: 28.6, lean: 54, ra: [10, -66], la: [-10, -66], xr: 1, xl: 1, ease: 'out' },
    { t: 35, nome: 'Cai atrás', hip: [0, 12, 0], fr: [-2.6, 6.6, 6.4], fl: [2.6, 1.6, -4.6], lean: 18, ra: [66, -4], la: [-66, -4], hp: 26, ease: 'inout' },
    { t: 44, nome: 'Junta os joelhos', fr: [-3.4, 7.4, 8.4], fl: [3.4, 7.4, 8.4], lean: 20, ra: [30, 62], la: [-30, 62], hp: 30, ease: 'inout' }, { t: 46.4, ra: [28, 68], la: [-28, 68], ease: 'linear' },
    { t: 48, nome: 'As duas mãos no chão', ...TEIA, lean: 64, hip: [0, 4.4, -3.4], hp: 26, ease: 'in' }, { t: 51, ...TEIA, ease: 'out' },
    ...pulsa(62), ...pulsa(76),
    { t: 86, lean: 54, hip: [0, 5.8, -3.4], hp: 4, ease: 'inout' }, { t: 90, nome: 'A teia corta', lean: 66, hip: [0, 4.4, -3.4], hp: 28, ease: 'in' }, { t: 92, ...TEIA, ease: 'out' },
    { t: 97, nome: 'O chão explode', lean: 54, hp: -10, ease: 'inout' }, { t: 107, lean: 52, hp: -14, ease: 'linear' },
    { t: 115, nome: 'Levanta', hip: [0, 10, -.6], fr: [-4, 0, 3], fl: [4, 0, 2], lean: 16, ra: [22, -72], la: [-22, -72], hp: -6, ease: 'inout' }, { t: 127, ...FIM }],
});

// ---- C: Fuga ----
const ABRE = { hip: [0, 11.6, 0], fr: [-3.2, 0, 1], fl: [3.2, 0, -1], lean: 2, ra: [59, -58], la: [-59, -58], hp: 12 };
const BOLA = { hip: [0, 10.7, 0], fr: [-3, 0, 1.6], fl: [3, 0, -1.6], yaw: 0, cy: 8, lean: 14, tilt: 0, ra: [0, -14], la: [26, -42], hp: 22 };
const ARCO = { hip: [0, 10.6, 0], fr: [-2.6, 0, 6], fl: [3.6, 0, -5.4], yaw: 38, cy: 26, lean: -2, tilt: 0, ra: [57, -5], la: [84, -2], hp: 0 };
Object.assign(CLIPES, {
  'sukuna.fuga': [
    { t: 0, ...PARADO },
    { t: 22, nome: 'Abre as mãos', ...ABRE, ease: 'inout' }, { t: 34, ...ABRE, lean: 0, hp: 9, ease: 'inout' },
    { t: 48, nome: 'O fogo sobe', hip: [0, 11.3, 0], lean: -5, cy: -5, ra: [27, -14], la: [-36, -18], hp: -4, ease: 'inout' },
    { t: 58, cy: 4, ra: [36, -26], la: [-28, -4], hp: -2, ease: 'inout' }, { t: 67, cy: -3, lean: -4, ra: [30, -14], la: [-32, -14], hp: 0, ease: 'inout' },
    { t: 87, nome: 'Junta tudo', ...BOLA, ease: 'inout' }, { t: 97, lean: 16, ra: [-2, -20], la: [28, -36], ease: 'inout' }, { t: 107, lean: 15, ra: [0, -15], la: [26, -40], ease: 'inout' },
    { t: 122, nome: 'Vira de lado', hip: [0, 10.8, 0], fr: [-2.6, 0, 6], fl: [3.6, 0, -5.4], yaw: 24, cy: 14, lean: 5, ra: [30, -19], la: [56, -26], hp: 10, ease: 'inout' },
    { t: 144, nome: 'Puxa a flecha', ...ARCO, ra: [54, -10], la: [70, -8], lean: 0, hp: 2, ease: 'inout' },
    { t: 166, nome: 'O arco no limite', ...ARCO, ease: 'inout' }, { t: 226, ...ARCO, hip: [0, 10.4, -.3], lean: -4, ease: 'inout' }, { t: 228, ...ARCO, hip: [0, 10.4, -.3], lean: -4, ease: 'linear' },
    { t: 229.4, nome: 'Solta', hip: [0, 10.4, -.6], lean: -7, ra: [58, 3], la: [-8, 0], cy: 34, ease: 'out' }, { t: 236, hip: [0, 10.6, 0], lean: -3, ra: [57, -3], la: [-24, -12], cy: 32, ease: 'inout' },
    { t: 296, lean: -4, ra: [57, -7], la: [-26, -24], ease: 'inout' },
    { t: 324, nome: 'Baixa os braços', hip: [0, 11.5, 0], fr: [-2.6, 0, 3], fl: [3, 0, -3], yaw: 14, cy: 10, lean: -3, ra: [40, -60], la: [-34, -66], hp: -5, ease: 'inout' }, { t: 344, ease: 'linear' }, { t: 372, ...FIM }],
});

// ---- quem apanha ----
const PE = { hip: [0, 11.9, 0], fr: [-2.2, 0, .8], fl: [2.2, 0, -.8], ra: [30, -84], la: [-30, -84] };
const LARGA = { hip: [0, 12, 0], fr: [-2.4, .6, -3.4], fl: [2.4, 0, 1.4], ra: [18, -80], la: [-18, -80], lean: 0, tilt: 0, cy: 0, hp: 38, re: 0, le: 0 };
Object.assign(CLIPES, {
  // arremessada pra cima, mole na mão dele e na descida, depois de costas no chão, sacudida a cada corte da teia
  'sukuna.b_alvo': [
    { t: 0, ...PE }, { t: 1, ease: 'linear' },
    { t: 2, hip: [0, 12, 0], fr: [-2.6, 1, 4.4], fl: [2.6, 1.4, 5], lean: 14, ra: [30, -20], la: [-30, -20], hp: -40, ease: 'out' },
    { t: 5, fr: [-3, 1, 3], fl: [3, 2, 6], lean: -10, ra: [66, 24], la: [-60, 14], hp: -26, ease: 'inout' },
    { t: 12, fr: [-2.6, 2.4, 6.6], fl: [2.6, .6, -2], lean: -4, ra: [74, 48], la: [-74, 30], hp: -10, ease: 'inout' }, { t: 21, fr: [-2.6, .6, -2], fl: [2.6, 1.6, 5], ra: [60, 30], la: [-70, 48], hp: 6, ease: 'inout' },
    { t: 23.6, ...LARGA, hp: -18, ra: [10, -30], la: [-10, -30], ease: 'in' }, { t: 26, ...LARGA, ra: [14, -50], la: [-14, -50], ease: 'inout' },
    { t: 27.4, ra: [16, 50], la: [-16, 50], hp: 10, fr: [-2.4, 1, 4], fl: [2.4, 2, 6], ease: 'inout' }, { t: 35, ra: [24, 78], la: [-24, 74], hp: -6, ease: 'inout' },
    { t: 36.6, fr: [-3, 2, 6.4], fl: [3, 2.6, 7.4], ra: [70, 10], la: [-70, 10], hp: 30, lean: 8, ease: 'out' }, { t: 41, ...LARGA, fr: [-3.4, 0, .6], fl: [3.4, 0, -.4], ra: [70, 8], la: [-76, -10], hp: -4, ease: 'inout' },
    ...[[48, 1], [62, .55], [76, .7], [90, 1]].flatMap(([t, f]) => [{ t: t - .4, fr: [-3.4, 0, .6], fl: [3.4, 0, -.4], ra: [70, 6], la: [-76, -8], lean: 0, hp: -4, ease: 'linear' }, { t: t + 1, fr: [-3.4, 1.6 * f, 6 * f], fl: [3.4, 1.8 * f, 6.6 * f], ra: [44, 26 * f], la: [-46, 22 * f], lean: 20 * f, hp: 34 * f, ease: 'out' }, { t: t + 5, fr: [-3.4, 0, .6], fl: [3.4, 0, -.4], ra: [70, 4], la: [-76, -8], lean: 0, hp: -4, ease: 'inout' }]),
    { t: 107, ease: 'linear' }],
});
// só na página: pendurado pelo pescoço, as mãos no braço dele, chutando cada vez menos
const PENDURA = [{ t: 0, ...PE }, { t: 3, hip: [0, 12, 0], fr: [-2, .4, 2], fl: [2, .4, 1], ra: [-18, 44], la: [18, 44], hp: -24, ease: 'out' },
  ...Array.from({ length: 12 }, (_, i) => { const s = (i % 2 ? 1 : -1) * (1 - i * .06); return { t: 6 + i * 4, fr: [-2, .8, 1 + s * 4], fl: [2, .8, 1 - s * 4], ra: [-18, 44 + s * 4], la: [18, 44 - s * 4], cy: s * 6, hp: -24 + s * 4, ease: 'inout' }; }),
  { t: 54, ...LARGA, fr: [-2, .2, .6], fl: [2, .2, -.6], ease: 'out' }, { t: 120, ease: 'linear' }];
const fimDe = n => CLIPES[n][CLIPES[n].length - 1].t, SO = n => ({ chaves: CLIPES[n], fim: fimDe(n) });
const Boneco_ = typeof module !== 'undefined' ? require('./rig.js') : root.Boneco;
// junta clipes numa linha do tempo só: [tick em que o jogo troca de clipe, nome]
function junta(...l) {
  const out = [];
  l.forEach(([t0, n], i) => { const ate = l[i + 1] ? l[i + 1][0] : 1e9, ks = Boneco_.fill(CLIPES[n]); for (const k of ks) if (k.t + t0 < ate - .02) out.push({ ...k, t: i && !k.t ? t0 : k.t + t0 });
    if (l[i + 1]) { const s = Boneco_.solve(ks, ate - t0 - .02).p; out.push({ ...s, t: ate - .02, ease: 'linear' }); } });
  return { chaves: out, fim: out[out.length - 1].t };
}

const SKILLS = [
  { id: 'sukuna.combo', nome: 'Combo', tecla: 'clique, cinco vezes', ...junta([0, 'sukuna.combo1'], [9, 'sukuna.combo2'], [19, 'sukuna.combo3'], [30, 'sukuna.combo4'], [41, 'sukuna.combo5']),
    marcas: [{ t: 1, n: 'o corte sai da mão' }, { t: 4, n: 'jab', hit: 1 }, { t: 14, n: 'direto', hit: 1 }, { t: 24, n: 'gancho', hit: 1 }, { t: 35, n: 'joelhada', hit: 1 }, { t: 47, n: 'soco final', hit: 1 }] },
  { id: 'sukuna.forte', nome: 'Forte', tecla: 'clique segurado, ao soltar', ...SO('sukuna.forte_golpe'), marcas: [{ t: 0, n: 'solta' }, { t: 1, n: 'corte da esquerda' }, { t: 3, n: 'soco', hit: 1 }] },
  { id: 'sukuna.barragem', nome: 'Fim da barragem', tecla: 'barragem', ...SO('sukuna.barragem_final'), marcas: [{ t: 0, n: 'último soco', hit: 1 }, { t: 3, n: 'corte em quem voou', hit: 1 }] },
  { id: 'sukuna.dash', nome: 'Investida', tecla: 'correndo', ...SO('sukuna.dash'), marcas: [{ t: 1, n: 'o corte vai na frente' }, { t: 2, n: 'ele vai atrás' }] },
  { id: 'sukuna.corte_mundo', nome: 'Corte que Parte o Mundo', tecla: 'Z segurado', ...junta([0, 'sukuna.canto'], [30, 'sukuna.canto_gesto'], [54, 'sukuna.corte_mundo']),
    marcas: [{ t: 1, n: 'primeira palavra' }, { t: 11, n: 'segunda' }, { t: 21, n: 'terceira' }, { t: 30, n: 'o sinal' }, { t: 60, n: 'o corte', hit: 1 }] },
  { id: 'sukuna.waffle', nome: 'Grade de cortes', tecla: 'Z segurado, solto agachado', ...junta([0, 'sukuna.canto_gesto'], [20, 'sukuna.waffle']), marcas: [{ t: 0, n: 'o sinal' }, { t: 20, n: 'solta agachado' }, { t: 26, n: 'a grade', hit: 1 }] },
  { id: 'sukuna.clivar', nome: 'Clivar', tecla: 'X', ...junta([0, 'sukuna.clivar_corre'], [14, 'sukuna.clivar_pega'], [64, 'sukuna.clivar_joga']),
    marcas: [{ t: 3, n: 'corre' }, { t: 14, n: 'agarra', hit: 1 }, { t: 16, n: 'mede o corpo' }, { t: 64, n: 'corta', hit: 1 }, { t: 87, n: 'larga no arremesso' }] },
  { id: 'sukuna.clivar_parede', nome: 'Clivar na parede', tecla: 'X, com parede atrás', ...junta([0, 'sukuna.clivar_corre'], [14, 'sukuna.clivar_pega'], [17, 'sukuna.clivar_prensa'], [67, 'sukuna.clivar_joga_parede']),
    marcas: [{ t: 3, n: 'corre' }, { t: 14, n: 'agarra', hit: 1 }, { t: 20, n: 'prensa na parede', hit: 1 }, { t: 67, n: 'corta', hit: 1 }, { t: 88, n: 'a parede quebra', hit: 1 }] },
  { id: 'sukuna.clivar_fatal', nome: 'Clivar que mata', tecla: 'X, em quem tem pouca vida', ...junta([0, 'sukuna.clivar_pega'], [50, 'sukuna.clivar_solta']), marcas: [{ t: 0, n: 'agarra', hit: 1 }, { t: 50, n: 'corta em pedaços', hit: 1 }] },
  { id: 'sukuna.cravada', nome: 'Cravada', tecla: 'B', ...junta([0, 'sukuna.b_corre'], [14, 'sukuna.b_golpe']),
    marcas: [{ t: 3, n: 'corre' }, { t: 15, n: 'gancho', hit: 1 }, { t: 37, n: 'pega no ar' }, { t: 41, n: 'arremessa' }, { t: 50, n: 'bate no chão', hit: 1 }, { t: 62, n: 'cai em cima, a teia', hit: 1 }, { t: 76, n: 'teia', hit: 1 }, { t: 90, n: 'teia', hit: 1 }, { t: 104, n: 'a teia corta', hit: 1 }, { t: 111, n: 'o chão explode', hit: 1 }] },
  { id: 'sukuna.fuga', nome: 'Fuga', tecla: 'C, e C de novo', ...SO('sukuna.fuga'), solta: 228, marcas: [{ t: 24, n: 'as fitas de fogo' }, { t: 88, n: 'a bola' }, { t: 108, n: 'vira flecha' }, { t: 168, n: 'arco pronto' }, { t: 228, n: 'solta', hit: 1 }] },
];
// tick em que andar já corta a pose (ela fica livre antes disso)
const LIVRE = { corte_mundo: 24, waffle: 24, clivar_joga: 27, clivar_joga_parede: 27, clivar_solta: 29, clivar_solta_parede: 29, b_golpe: 111 };
// a última pose fica parada até este tick, porque a tecla continua segurada
const SEGURA = { canto: 1223, canto_gesto: 1205, b_corre: 40 };
const MIRA = /combo|forte|barragem|canto|corte|waffle|fuga/;
// o que o Java precisa saber das poses: onde a mão está quando o corte sai (SukunaMelee.Slash) e as mãos da Fuga (o fogo segue elas)
function contas(B) {
  const S = .9375 / 16, mao = (n, t, m) => B.solve(B.fill(CLIPES['sukuna.' + n]), t)[m].hand.clone().multiplyScalar(S), f = v => v.toArray().map(x => x.toFixed(3)).join(', ');
  for (const [n, t, m] of [['combo1', 1.4, 'armL'], ['combo2', 1.4, 'armR'], ['combo3', 1.4, 'armL'], ['combo4', 1.4, 'armR'], ['combo5', 1.4, 'armR'], ['forte_golpe', 1.4, 'armL'], ['barragem_final', 3.3, 'armL'], ['dash', 1.4, 'armL']])
    { const d = mao(n, t + .25, m).sub(mao(n, t - .25, m)); d.z *= .3; console.log('Slash', n, f(mao(n, t, m)) + ', ' + f(d.normalize())); }
  const fs = require('fs'), arq = require('path').join(__dirname, '../../../src/main/resources/assets/soulsbattlegrounds/fx/sukuna_fuga_track.json'), ks = B.fill(CLIPES['sukuna.fuga']);
  const ponto = t => { const s = B.solve(ks, t); return [s.armR.hand, s.armL.hand, s.H].flatMap(v => v.toArray()).map(x => +(x * S).toFixed(3)); };
  const T = Array.from({ length: 373 }, (_, t) => ponto(t)); fs.writeFileSync(arq, JSON.stringify({ ticks: 372, fireTick: 228, hold: T[228].slice(0, 6), t: T })); console.log('Fuga.TIP_LOCAL', T[228].slice(0, 3));
}
const EXPORTA = (grava, B) => { for (const n in CLIPES) { const c = n.split('.')[1]; grava(n, CLIPES[n], fimDe(n), { livre: LIVRE[c], segura: SEGURA[c], soltar: c === 'fuga' ? 228 : undefined, mira: MIRA.test(c) }); } contas(B); return SKILLS.map(k => k.id); };
const api = { SKILLS, CLIPES, PARADO, PE, PENDURA, fimDe, EXPORTA }; if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
