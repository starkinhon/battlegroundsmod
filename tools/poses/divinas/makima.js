// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Makima: as técnicas em poses-chave (t em ticks contados do aperto da tecla, 20 = 1 s). "nome" = entra na folha.
// Os ticks dos golpes são os do código (power/powers/makima) e não mudam. CLIPES = um por arquivo do jogo; SKILLS = o que
// a página mostra, às vezes juntando clipes (ela e quem apanha).
// Referências (anime e mangá). CLARAS: Bang = de lado pro alvo, braço direito reto feito pistola, o outro solto; Ritual =
// reta, os dois antebraços deitados na altura do peito, cotovelos abertos, uma mão em cima da outra, e as mãos torcem
// quando alguém morre; parada = mãos juntas atrás das costas. SEM pose clara: corrente, ordens, fantoche, ratos e almas
// (só melhorados, com ela sempre calma: quase tudo é uma mão só, a outra fica atrás das costas).
(function (root) {
const PARADO = { hip: [0, 11.9, 0], fr: [-2.2, 0, .6], fl: [2.2, 0, -.6], ra: [30, -84], la: [-30, -84], yaw: 0, cy: 0, lean: 0, tilt: 0, hp: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0 };
const ATRAS_E = { la: [132, -56], sl: [.6, 0, -2.2] }, ATRAS_D = { ra: [-132, -56], sr: [-.6, 0, -2.2] }, COSTAS = { ...ATRAS_E, ...ATRAS_D };
const FIM = { ...PARADO, ease: 'inout' };

// ---- ela ----
const MIRA = { hip: [0, 11.7, 0], fr: [-1.6, 0, 2.6], fl: [1.4, 0, -2.4], yaw: 34, cy: 20, lean: -2, tilt: 0, ra: [54, 1], la: [-24, -82], hp: 0 };
const CORRENTE = { hip: [0, 11.7, .3], fr: [-2.4, 0, 1.8], fl: [2.4, 0, -1.8], cy: 16, lean: 2, ra: [16, 0], ...ATRAS_E, hp: 0 };
const MAOS = { hip: [0, 11.9, 0], fr: [-1.7, 0, .2], fl: [1.7, 0, -.2], cy: 0, lean: 0, ra: [-56, 6], sr: [0, .8, 2], la: [56, -8], sl: [0, -.6, 2], hp: 6 };
const TORCE = { ra: [-60, -10], sr: [0, -.8, 2.2], la: [60, 10], sl: [0, 1, 2.2] };
const ERGUE = { hip: [0, 11.8, 0], cy: 12, lean: -4, ra: [22, 48], ...ATRAS_E, hp: -4 }, PRENDE = { hip: [0, 11.8, .2], cy: 16, lean: 3, ra: [20, -16], ...ATRAS_E, hp: 6 };
const ESCREVE = { hip: [0, 11.8, 0], cy: 4, lean: 4, la: [26, -24], le: .3, ra: [-22, -30], sr: [0, 0, .4], re: .2, hp: 26 };
const ABERTA = { hip: [0, 11.8, 0], fr: [-2.6, 0, .8], fl: [2.6, 0, -.8], lean: -5, ra: [66, 6], la: [-66, 6], hp: -4 };
const ESCUTA = { hip: [0, 11.8, 0], cy: -8, lean: 3, tilt: -3, ra: [-2, 58], re: .75, sr: [-1.4, 0, .4], ...ATRAS_E, hp: 16 };
// escrevendo: riscos curtos, uma pausa e a linha volta, até fechar a folha
function rabisca(ate) { const l = []; for (let t = 8, i = 0; t < ate - 4; i++) { const n = i % 6; l.push({ t, ra: [-14 - n * 3.4, -31 + (n % 2 ? 3 : 0)], ease: 'inout' }); t += n === 5 ? 7 : 2.5; } return l; }

const CLIPES = {
  'makima.bang': [
    { t: 0, ...PARADO },
    { t: 2.6, cy: 6, yaw: 12, ra: [30, -52], ease: 'in' },
    { t: 5, nome: 'Aponta', ...MIRA, ease: 'out' },
    { t: 11, nome: 'Segura a mira', ...MIRA, ra: [54, 0], ease: 'linear' },
    { t: 128, ease: 'linear' }, { t: 136, ...PARADO, ra: [34, -70], ease: 'inout' }, { t: 142, ...FIM }],
  'makima.bang_tiro': [
    { t: 0, ...MIRA },
    { t: 1, nome: 'Bang', ra: [54, 27], sr: [0, .5, -1.6], lean: -5, cy: 13, hp: 0, ease: 'out' },
    { t: 3.4, nome: 'Assenta', ...MIRA, ra: [54, 7], sr: [0, 0, -.3], ease: 'inout' },
    { t: 20, ra: [54, 5], ease: 'linear' },
    { t: 28, nome: 'Baixa a mão', cy: 6, yaw: 14, lean: 0, ra: [44, -62], sr: [0, 0, 0], ease: 'inout' },
    { t: 36, ...PARADO, fr: [-1.6, 0, 2.6], fl: [1.4, 0, -2.4], ease: 'inout' }],
  'makima.corrente': [
    { t: 0, ...PARADO },
    { t: 2, nome: 'Recolhe', cy: -12, lean: 0, ra: [-18, -30], re: .3, ...ATRAS_E, ease: 'out' },
    { t: 4.6, nome: 'Estende a mão', ...CORRENTE, re: 0, xr: 1.1, ease: 'in' },
    { t: 6.4, xr: 1.04, ease: 'out' }, { t: 14, ease: 'linear' },
    { t: 15.4, nome: 'A corrente chega', lean: 5, xr: 1.1, ease: 'in' },
    { t: 24, lean: 3, xr: 1.04, ease: 'inout' },
    { t: 26, nome: 'Aperta', hip: [0, 11.6, -.7], lean: -5, tilt: 2, cy: 8, ra: [9, 4], xr: 1, hp: 3, ease: 'in' },
    { t: 29, lean: -4, ease: 'out' },
    { t: 60, nome: 'Segura', hip: [0, 11.8, -.3], lean: -2, tilt: 0, ra: [9, 0], hp: 5, ease: 'inout' }, { t: 90, lean: -3, hp: 3, ease: 'inout' },
    { t: 111, ease: 'linear' }, { t: 114, nome: 'Solta', lean: 0, ra: [22, -30], ease: 'out' }, { t: 124, ...FIM }],
  'makima.ordem_venha': [
    { t: 0, ...PARADO },
    { t: 6.5, nome: 'Oferece a mão', hip: [0, 11.8, .3], fr: [-2.4, 0, 1.4], fl: [2.4, 0, -1.4], cy: 16, lean: 1, ra: [16, -10], ...ATRAS_E, hp: 0, ease: 'out' },
    { t: 9.4, ra: [16, -12], ease: 'linear' },
    { t: 11.4, nome: 'Venha', cy: 2, lean: -3, ra: [-4, 40], re: .55, hp: -2, ease: 'in' },
    { t: 13, ra: [-4, 46], ease: 'out' }, { t: 34, ra: [-4, 43], ease: 'linear' },
    { t: 46, nome: 'Espera chegar', hip: [0, 11.9, 0], cy: 0, lean: 0, re: 0, ...COSTAS, hp: 2, ease: 'inout' },
    { t: 74, ease: 'linear' }, { t: 81, nome: 'Olha de cima', lean: -2, hp: 17, ease: 'inout' }, { t: 94, ease: 'linear' }, { t: 106, ...FIM }],
  'makima.ordem_ajoelhe': [
    { t: 0, ...PARADO },
    { t: 6, nome: 'Ergue a mão', hip: [0, 11.8, -.2], cy: 8, lean: -4, ra: [14, 64], ...ATRAS_E, hp: -2, ease: 'out' },
    { t: 12, ra: [14, 69], lean: -5, ease: 'inout' },
    { t: 14.8, nome: 'Ajoelhe', hip: [0, 11.4, .6], cy: 18, lean: 8, ra: [18, -30], xr: 1.06, hp: 8, ease: 'in' },
    { t: 16.4, ra: [18, -38], lean: 9, xr: 1, ease: 'out' }, { t: 40, ra: [18, -36], lean: 8, ease: 'linear' },
    { t: 52, nome: 'Mãos pra trás', hip: [0, 11.9, 0], cy: 0, lean: -2, ...COSTAS, hp: 15, ease: 'inout' }, { t: 76, ease: 'linear' }, { t: 88, ...FIM }],
  'makima.ordem_woof': [
    { t: 0, ...PARADO },
    { t: 5, hip: [0, 11.8, 0], cy: 4, lean: 3, ...COSTAS, hp: 10, ease: 'out' },
    { t: 11, nome: 'Abre a palma', hip: [0, 11.4, .4], fr: [-2.6, 0, 1.4], fl: [2.6, 0, -1.4], cy: 16, lean: 13, tilt: -4, ra: [14, -36], sr: [0, 0, .4], hp: 14, ease: 'inout' },
    { t: 26, lean: 14, ease: 'linear' },
    { t: 29, nome: 'Au!', lean: 10, tilt: 5, hp: 10, ra: [14, -30], ease: 'out' },
    { t: 34, lean: 11, ease: 'linear' },
    { t: 37, nome: 'Bom menino', lean: 14, tilt: 2, ra: [14, -22], ease: 'inout' }, { t: 40, ra: [16, -33], ease: 'inout' }, { t: 43, ra: [12, -23], ease: 'inout' }, { t: 46, ra: [16, -33], ease: 'inout' }, { t: 49, ra: [14, -25], ease: 'inout' }, { t: 52, ra: [14, -32], ease: 'inout' },
    { t: 62, nome: 'Mãos pra trás', hip: [0, 11.9, 0], cy: 0, lean: -1, tilt: 0, ...COSTAS, hp: 14, ease: 'inout' }, { t: 92, ease: 'linear' }, { t: 104, ...FIM }],
  'makima.ordem_morra': [
    { t: 0, ...PARADO },
    { t: 8, nome: 'Aponta', hip: [0, 11.8, .2], fr: [-2.2, 0, 1.8], fl: [2, 0, -1.6], yaw: 8, cy: 18, lean: -1, ra: [26, 3], ...ATRAS_E, hp: 3, ease: 'out' },
    { t: 11, nome: 'Morra', lean: 1, ra: [26, 1], ease: 'linear' }, { t: 27, ease: 'linear' },
    { t: 37, nome: 'O dedo desce', cy: 14, lean: 2, ra: [24, -52], hp: 15, ease: 'in' }, { t: 48, ease: 'linear' },
    { t: 60, nome: 'Mãos pra trás', hip: [0, 11.9, 0], yaw: 0, cy: 0, lean: -1, ...COSTAS, hp: 13, ease: 'inout' }, { t: 92, hp: 11, ease: 'linear' }, { t: 106, ...FIM }],
  'makima.fantoche': [
    { t: 0, ...PARADO },
    { t: 3, nome: 'A mão desce', cy: 10, lean: 3, tilt: 3, ra: [54, -56], ...ATRAS_E, hp: 6, ease: 'out' },
    { t: 10, nome: 'Puxa pra cima', cy: 12, lean: 0, tilt: 0, ra: [56, -14], hp: 2, ease: 'inout' },
    { t: 17, nome: 'De pé', cy: 14, lean: -4, tilt: -2, ra: [56, 28], hp: -2, ease: 'inout' },
    { t: 27, ra: [56, 26], ease: 'linear' },
    { t: 30, nome: 'Manda lutar', hip: [0, 11.7, .5], cy: 20, lean: 4, tilt: 0, ra: [18, -4], xr: 1.05, hp: 0, ease: 'in' },
    { t: 32, xr: 1, ease: 'out' }, { t: 46, ease: 'linear' }, { t: 64, ...FIM }],
  'makima.ratos': [
    { t: 0, ...PARADO },
    { t: 6, nome: 'Escuta', ...ESCUTA, ease: 'out' },
    { t: 40, hp: 13, lean: 2, ease: 'inout' }, { t: 74, nome: 'Vê por eles', hp: 17, lean: 3, cy: -4, ease: 'inout' }, { t: 110, hp: 13, cy: -9, ease: 'inout' }, { t: 150, hp: 17, cy: -5, ease: 'inout' },
    { t: 192, ...ESCUTA, ease: 'inout' }, { t: 206, ...FIM }],
  'makima.afunda': [
    { t: 0, ...ESCUTA },
    { t: 4, nome: 'Os ratos somem com ela', hip: [0, 11.6, 0], fr: [-1.6, 0, .2], fl: [1.6, 0, -.2], cy: 0, lean: 6, tilt: 0, ra: [22, -78], re: 0, sr: [0, 0, 0], la: [-22, -78], sl: [0, 0, 0], hp: 26, ease: 'out' },
    { t: 8, lean: 8, hp: 30, ease: 'linear' }],
  'makima.sobe': [
    { t: 0, ...PARADO, fr: [-1.6, 0, .2], fl: [1.6, 0, -.2], lean: 7, ...COSTAS, hp: 30 },
    { t: 9, nome: 'Sai do chão', lean: 5, hp: 26, ease: 'linear' },
    { t: 13, nome: 'Ergue a cabeça', lean: -2, hp: -3, ease: 'inout' }, { t: 24, ease: 'linear' }, { t: 32, ...FIM }],
  'makima.v_ergue': [
    { t: 0, ...PARADO },
    { t: 4, nome: 'Palma pra cima', cy: 10, lean: 3, ra: [22, -52], ...ATRAS_E, hp: 6, ease: 'out' },
    { t: 13, nome: 'A terra treme', hip: [0, 11.6, 0], cy: 12, lean: 4, ra: [22, -34], hp: 4, ease: 'inout' },
    { t: 15.6, nome: 'As correntes saem', ...ERGUE, xr: 1.05, ease: 'in' },
    { t: 18, xr: 1, ra: [22, 52], ease: 'out' }, { t: 33.5, ra: [22, 55], lean: -5, ease: 'inout' },
    { t: 37, nome: 'Prende', ...PRENDE, ease: 'in' }, { t: 39, ra: [20, -21], lean: 4, ease: 'out' },
    { t: 70, nome: 'Segura todos', ...PRENDE, lean: 1, ease: 'inout' }, { t: 140, ...PRENDE, lean: 2, ease: 'linear' }, { t: 156, ...FIM }],
  'makima.morram': [
    { t: 0, ...PRENDE },
    { t: 4.5, nome: 'Junta os dedos', hip: [0, 11.9, -.3], cy: 4, lean: -4, ra: [-2, 34], re: .5, hp: -2, ease: 'out' },
    { t: 7, ra: [-3, 37], ease: 'linear' },
    { t: 9, nome: 'Morram', hip: [0, 11.5, .5], cy: 26, lean: 6, tilt: 2, ra: [24, -8], re: 0, xr: 1.08, hp: 2, ease: 'in' },
    { t: 11, ra: [24, -13], lean: 7, xr: 1, ease: 'out' }, { t: 22, ease: 'linear' },
    { t: 34, nome: 'Mãos pra trás', hip: [0, 11.9, 0], cy: 0, lean: 0, tilt: 0, ...COSTAS, hp: 5, ease: 'inout' }, { t: 44, ease: 'linear' }, { t: 56, ...FIM }],
  'makima.levantem': [
    { t: 0, ...PARADO },
    { t: 5, nome: 'Levantem', hip: [0, 11.6, 0], fr: [-2.6, 0, .8], fl: [2.6, 0, -.8], lean: 6, ra: [52, -54], la: [-52, -54], hp: 14, ease: 'out' },
    { t: 11, lean: 7, ra: [54, -50], la: [-54, -50], ease: 'linear' },
    { t: 26, nome: 'Puxa as almas', hip: [0, 11.7, 0], lean: 1, ra: [60, -20], la: [-60, -24], hp: 6, ease: 'inout' },
    { t: 37, nome: 'A primeira', lean: -3, ra: [66, 8], la: [-64, -8], hp: 0, ease: 'inout' },
    { t: 47, nome: 'A segunda', ...ABERTA, ease: 'inout' }, { t: 62, lean: -6, ease: 'linear' },
    { t: 74, ...PARADO, ...COSTAS, fr: [-2.6, 0, .8], fl: [2.6, 0, -.8], ease: 'inout' }, { t: 88, ...FIM }],
  'makima.morram_almas': [
    { t: 0, ...PARADO },
    { t: 6, nome: 'Ergue as mãos', hip: [0, 11.8, -.2], fr: [-2.6, 0, .8], fl: [2.6, 0, -.8], lean: -5, ra: [30, 44], la: [-30, 44], hp: -4, ease: 'out' },
    { t: 16.6, lean: -7, ra: [32, 50], la: [-32, 50], ease: 'inout' },
    { t: 19, nome: 'Morram', hip: [0, 11.3, .6], lean: 9, ra: [40, -22], la: [-40, -22], xr: 1.06, xl: 1.06, hp: 4, ease: 'in' },
    { t: 21, lean: 10, ra: [44, -30], la: [-44, -30], xr: 1, xl: 1, ease: 'out' }, { t: 42, lean: 9, ease: 'linear' },
    { t: 60, nome: 'Chama de volta', hip: [0, 11.8, 0], lean: 0, ra: [58, -34], la: [-58, -34], hp: 4, ease: 'inout' },
    { t: 66, ease: 'linear' }, { t: 84, nome: 'Elas afundam', lean: 3, ra: [44, -68], la: [-44, -68], hp: 14, ease: 'inout' }, { t: 100, ...FIM }],
  'makima.escreve': [
    { t: 0, ...PARADO }, { t: 6, nome: 'Abre a folha', ...ESCREVE, ease: 'out' }, ...rabisca(600), { t: 600, ...ESCREVE, ease: 'inout' }, { t: 606, ...FIM }],
  'makima.parado': [{ t: 0, ...ESCREVE }, { t: 12, ...FIM }],
  'makima.ritual': [
    { t: 0, ...ESCREVE },
    { t: 7, nome: 'Uma mão sobre a outra', ...MAOS, ra: [-56, 16], la: [56, -16], re: 0, le: 0, ease: 'out' },
    { t: 11, ...MAOS, ease: 'inout' }, { t: 15, nome: 'Diz o nome', hp: 0, lean: -2, ease: 'inout' },
    { t: 31, hp: -1, ease: 'linear' }, { t: 34, ra: [-52, 12], la: [52, -14], lean: -3, ease: 'inout' },
    { t: 37, nome: 'Torce', ...TORCE, hip: [0, 11.6, .3], lean: 4, hp: 5, ease: 'in' }, { t: 39, ra: [-62, -13], la: [62, 13], ease: 'out' },
    { t: 53, ease: 'linear' }, { t: 56, nome: 'Aperta mais', ra: [-68, -8], la: [68, 8], lean: 6, hip: [0, 11.4, .4], hp: 7, ease: 'in' }, { t: 58, lean: 5, ease: 'out' },
    { t: 72, ease: 'linear' }, { t: 75, nome: 'Até o fim', ra: [-73, -6], la: [73, 6], lean: 9, hip: [0, 11.2, .6], hp: 9, ease: 'in' }, { t: 77, lean: 8, ease: 'out' }, { t: 90, ease: 'linear' },
    { t: 104, nome: 'Mãos pra trás', ...PARADO, ...COSTAS, fr: [-1.7, 0, .2], fl: [1.7, 0, -.2], hp: 4, ease: 'inout' }, { t: 122, ease: 'linear' }, { t: 136, ...FIM }],
  'makima.ritual_sangue': [
    { t: 0, ...ESCREVE },
    { t: 2.2, cy: -6, lean: 0, la: [22, -8], le: 0, ra: [24, 14], re: 0, sr: [0, 0, 0], hp: 12, nome: 'Mostra a palma', ease: 'out' },
    { t: 4, nome: 'Corta a mão', cy: 10, ra: [-34, -16], sr: [0, 0, .8], lean: 3, hp: 14, ease: 'in' }, { t: 5.4, ra: [-46, -28], ease: 'out' }, { t: 7.5, ease: 'linear' },
    { t: 12, nome: 'Uma mão sobre a outra', ...MAOS, ease: 'inout' }, { t: 15, nome: 'Diz o nome', hp: 0, lean: -2, ease: 'inout' },
    { t: 30, ease: 'linear' }, { t: 33.4, ra: [-52, 12], la: [52, -14], lean: -3, ease: 'inout' },
    { t: 36, nome: 'Torce', ...TORCE, hip: [0, 11.6, .3], lean: 5, hp: 6, ease: 'in' }, { t: 38, ra: [-62, -13], la: [62, 13], ease: 'out' }, { t: 56, lean: 4, ease: 'linear' },
    { t: 70, nome: 'Mãos pra trás', ...PARADO, ...COSTAS, fr: [-1.7, 0, .2], fl: [1.7, 0, -.2], hp: 4, ease: 'inout' }, { t: 82, ease: 'linear' }, { t: 96, ...FIM }],
};

// ---- quem apanha (na frente dela, no lugar deles) ----
const PE = { hip: [0, 11.9, 0], fr: [-2.2, 0, .8], fl: [2.2, 0, -.8], ra: [30, -84], la: [-30, -84] };
const JOELHOS = { hip: [0, 3.6, 0], fr: [-2.4, 2, -11.4], fl: [2.4, 2, -11.4], lean: 8, ra: [20, -72], la: [-20, -72], hp: 24 };
const QUATRO = { hip: [0, 5.4, -2], fr: [-2.6, 2, -13.3], fl: [2.6, 2, -13.3], lean: 62, ra: [6, -76], la: [-6, -76], hp: 2 };
const CHAO = { hip: [0, 4.4, -2], fr: [-2.6, 2, -13.6], fl: [2.6, 2, -13.6], lean: 76, ra: [28, -28], la: [-28, -28], hp: 64 };
const LEVANTA = t => [{ t: t + 4, hip: [0, 7.4, 0], fr: [-2.4, 0, 5], fl: [2.4, 1.4, -8.4], lean: 16, ra: [16, -70], la: [-16, -70], hp: 10, ease: 'inout' }, { t: t + 8, ...PE, lean: 0, tilt: 0, cy: 0, hp: 0, ease: 'inout' }];
// treme: um valor balança cada vez menos (ou igual, com cai = 0) entre a e b
const treme = (a, b, passo, base, f, cai) => { const l = []; for (let t = a, i = 1; t <= b; t += passo, i++) { const s = (i % 2 ? 1 : -1) * (cai ? 1 - (t - a) / (b - a + .01) : 1); l.push({ t: +t.toFixed(2), ...base, ...f(s, i), ease: 'inout' }); } return l; };
const marcha = () => { const l = []; for (let i = 0, t = 3; t < 62; i++, t += 5) { const s = i % 2 ? 1 : -1, pe = i % 2 ? { fr: [-2.2, 0, 3.4], fl: [2.2, 0, -3.4] } : { fr: [-2.2, 0, -3.4], fl: [2.2, 0, 3.4] }; const p = { ...pe, hip: [0, 11.4, 0], lean: 7, tilt: s * 5, cy: s * 7, ra: [22 + s * 10, -82], la: [-22 + s * 10, -82], hp: 26 }; l.push({ t: t + .6, ...p, ease: 'out' }, { t: t + 4.4, ...p, ease: 'linear' }); } return l; };
const APANHA = ['ajoelhado', 'quatro', 'woof', 'venha', 'morra', 'preso', 'amarrado'].map(n => 'makima.' + n);
Object.assign(CLIPES, {
  'makima.ajoelhado': [
    { t: 0, ...PE }, { t: 1.2, hip: [0, 8, 0], fr: [-2.4, 1, -5], fl: [2.4, 1, -5], lean: 6, ra: [40, -30], la: [-40, -30], hp: 6, ease: 'in' },
    { t: 2, nome: 'Os joelhos batem', ...JOELHOS, lean: 20, ra: [30, -48], la: [-30, -48], hp: 34, ease: 'in' },
    { t: 3.6, lean: 30, ra: [18, -66], la: [-18, -66], hp: 44, ease: 'out' },
    ...treme(5, 14, 1.5, { ...JOELHOS, lean: 24, ra: [18, -68], la: [-18, -68], hp: 38 }, s => ({ cy: s * 2.4, hip: [s * .25, 3.6, 0] }), 1),
    { t: 24, ...JOELHOS, cy: 0, lean: 16, hp: 34, ease: 'inout' }, { t: 46, lean: 19, ease: 'inout' }, { t: 72, lean: 15, hp: 30, ease: 'inout' }, ...LEVANTA(72)],
  'makima.quatro': [
    { t: 0, ...JOELHOS }, { t: 3, ...CHAO, ease: 'in' }, { t: 4.4, ...CHAO, lean: 72, hp: 58, ease: 'out' },
    ...treme(6, 14, 1.5, { ...CHAO }, s => ({ cy: s * 2 }), 1), { t: 34, ...CHAO, cy: 0, lean: 74, ease: 'inout' }, { t: 60, lean: 76, ease: 'inout' }, { t: 70, ...JOELHOS, ease: 'inout' }, { t: 75, hip: [0, 7.4, 0], fr: [-2.4, 0, 5], fl: [2.4, 1.4, -8.4], lean: 16, hp: 10, ease: 'inout' }, { t: 80, ...PE, lean: 0, hp: 0, ease: 'inout' }],
  'makima.woof': [
    { t: 0, ...PE }, { t: 2.4, ...JOELHOS, lean: 26, ra: [10, -44], la: [-10, -44], hp: 20, ease: 'in' }, { t: 5, ...QUATRO, ease: 'in' }, { t: 6.4, ...QUATRO, lean: 65, ease: 'out' },
    { t: 9, ...QUATRO, ease: 'inout' }, { t: 11, hp: -26, lean: 57, ease: 'in' }, { t: 13, hp: -20, ease: 'out' }, { t: 16, hp: 2, lean: 62, ease: 'inout' },
    ...treme(19, 82, 3, { ...QUATRO }, (s, i) => ({ lean: 61 + s * 1.6, hp: 2 + s * 4, tilt: Math.sin(i * .5) * 3 })), { t: 84, ...QUATRO, tilt: 0, ease: 'inout' }, ...LEVANTA(84)],
  'makima.venha': [
    { t: 0, ...PE }, ...marcha(), { t: 64, ...PE, hip: [0, 11.2, 0], lean: 8, tilt: 0, cy: 0, hp: 28, ease: 'inout' }, { t: 65.2, hip: [0, 8, 0], fr: [-2.4, 1, -5], fl: [2.4, 1, -5], ease: 'in' },
    { t: 66, ...JOELHOS, lean: 20, ease: 'in' }, { t: 68, lean: 26, hp: 38, ease: 'out' }, { t: 82, ...JOELHOS, lean: 16, hp: 34, ease: 'inout' }, ...LEVANTA(82)],
  'makima.morra': [
    { t: 0, ...PE }, { t: 1, hip: [0, 12, 0], fr: [-1.8, 0, 0], fl: [1.8, 0, 0], lean: -4, ra: [14, -86], la: [-14, -86], hp: -6, ease: 'out' },
    { t: 7, lean: -3, hp: -4, ease: 'linear' }, { t: 11, lean: 4, hp: 34, hip: [0, 11.6, 0], ease: 'in' }, { t: 14.6, hip: [0, 8, 0], fr: [-2.2, 1, -5], fl: [2.2, 1, -5], ease: 'in' },
    { t: 16, ...JOELHOS, lean: 12, hp: 42, ease: 'in' }, { t: 18, lean: 16, tilt: 3, ease: 'linear' },
    { t: 22, hip: [0, 2.4, 1], fr: [-2.6, 1.8, -10.9], fl: [2.6, 1.8, -10.9], lean: 85, tilt: 0, ra: [64, -6], la: [-40, -6], hp: 78, ease: 'in' }, { t: 23.4, lean: 82, ease: 'out' }, { t: 25, lean: 85, ease: 'in' }, { t: 84, ease: 'linear' }],
  'makima.preso': [
    { t: 0, ...PE }, { t: 1.4, hip: [0, 11, 1], lean: -8, ra: [30, -40], la: [-30, -40], hp: -14, ease: 'out' }, { t: 3.4, hip: [0, 8, .6], fr: [-2.4, 1, -4.6], fl: [2.4, 1, -4.6], lean: 6, ease: 'in' },
    { t: 4.6, ...JOELHOS, lean: 18, ra: [10, -84], la: [-10, -84], hp: 6, ease: 'in' }, { t: 6.4, lean: 10, hp: -6, ease: 'out' },
    ...treme(9, 57, 4, { ...JOELHOS, ra: [8, -86], la: [-8, -86] }, (s, i) => ({ cy: s * Math.max(2, 9 - i * .6), tilt: s * 2, lean: 10 + i * .9, hp: -4 + i * 2.6 }), 0),
    { t: 66, ...JOELHOS, cy: 0, tilt: 0, lean: 24, ra: [10, -78], la: [-10, -78], hp: 42, ease: 'inout' }, { t: 84, lean: 26, ease: 'linear' }, ...LEVANTA(84)],
  'makima.amarrado': [
    { t: 0, ...PE }, { t: 2.6, hip: [0, 8, 0], fr: [-2.4, 1, -5], fl: [2.4, 1, -5], lean: -4, ra: [80, -20], la: [-80, -20], hp: -14, ease: 'in' },
    { t: 4, ...JOELHOS, lean: 4, ra: [118, -58], la: [-118, -58], hp: 6, ease: 'in' }, { t: 5.6, lean: 14, hp: 16, ease: 'out' },
    ...treme(8, 110, 3, { ...JOELHOS, ra: [118, -60], la: [-118, -60] }, (s, i) => { const f = i % 12 < 6 ? 1 : .35; return { cy: s * 6 * f, tilt: s * 1.6 * f, lean: 8 - 5 * f, hp: 8 - 14 * f }; }), { t: 112, ...JOELHOS, cy: 0, tilt: 0, ease: 'inout' }, ...LEVANTA(112)],
});
const fimDe = n => CLIPES[n][CLIPES[n].length - 1].t, SO = n => ({ chaves: CLIPES[n], fim: fimDe(n) });
// junta clipes numa linha do tempo só: [tick em que o jogo troca de clipe, nome]
function junta(...l) {
  const out = [];
  l.forEach(([t0, n], i) => { const ate = l[i + 1] ? l[i + 1][0] : 1e9, ks = Boneco_.fill(CLIPES[n]); for (const k of ks) if (k.t + t0 < ate - .02) out.push({ ...k, t: i && !k.t ? t0 : k.t + t0 });
    if (l[i + 1]) { const s = Boneco_.solve(ks, ate - t0 - .02).p; out.push({ ...s, t: ate - .02, ease: 'linear' }); } });
  return { chaves: out, fim: out[out.length - 1].t };
}
const Boneco_ = typeof module !== 'undefined' ? require('./rig.js') : root.Boneco;

const SKILLS = [
  { id: 'makima.bang', nome: 'Bang', tecla: 'Z', ...junta([0, 'makima.bang'], [11, 'makima.bang_tiro']),
    marcas: [{ t: 0, n: 'aponta' }, { t: 11, n: 'Bang', hit: 1 }] },
  { id: 'makima.bang_tres', nome: 'Bang em três', tecla: 'Z segurado', ...junta([0, 'makima.bang'], [34, 'makima.bang_tiro'], [38, 'makima.bang_tiro'], [42, 'makima.bang_tiro']),
    marcas: [{ t: 0, n: 'aponta' }, { t: 6, n: 'marca o primeiro' }, { t: 22, n: 'marca o terceiro' }, { t: 30, n: 'solta a tecla' }, { t: 34, n: 'tiro', hit: 1 }, { t: 38, n: 'tiro', hit: 1 }, { t: 42, n: 'tiro', hit: 1 }] },
  { id: 'makima.corrente', nome: 'Corrente', tecla: 'X', ...SO('makima.corrente'), alvo: [[26, 'makima.preso']],
    marcas: [{ t: 0, n: 'a corrente sai' }, { t: 15, n: 'chega nele', hit: 1 }, { t: 26, n: 'enrola e prende' }, { t: 112, n: 'solta' }] },
  { id: 'makima.ordem_venha', nome: 'Venha', tecla: 'Shift+X, longe', ...SO('makima.ordem_venha'), alvo: [[15, 'makima.venha']],
    marcas: [{ t: 0, n: 'estende a mão' }, { t: 11, n: 'Venha' }, { t: 15, n: 'ele obedece' }, { t: 79, n: 'ajoelha na frente dela' }] },
  { id: 'makima.ordem_ajoelhe', nome: 'Ajoelhe', tecla: 'Shift+X, perto', ...SO('makima.ordem_ajoelhe'), alvo: [[15, 'makima.ajoelhado']],
    marcas: [{ t: 0, n: 'ergue a mão' }, { t: 11, n: 'Ajoelhe' }, { t: 15, n: 'dano' }, { t: 17, n: 'os joelhos racham o chão', hit: 1 }] },
  { id: 'makima.ordem_woof', nome: 'Woof', tecla: 'Shift+X, em quem é inferior', ...SO('makima.ordem_woof'), alvo: [[15, 'makima.woof']],
    marcas: [{ t: 0, n: 'olha pra ele' }, { t: 11, n: 'Woof' }, { t: 15, n: 'cai de quatro' }, { t: 26, n: 'Au!' }] },
  { id: 'makima.ordem_morra', nome: 'Morra', tecla: 'Shift+X, com pouca vida', ...SO('makima.ordem_morra'), alvo: [[15, 'makima.morra']],
    marcas: [{ t: 0, n: 'aponta' }, { t: 11, n: 'Morra' }, { t: 15, n: 'ele obedece' }, { t: 37, n: 'cai morto', hit: 1 }] },
  { id: 'makima.fantoche', nome: 'Fantoche', tecla: 'C', ...SO('makima.fantoche'),
    marcas: [{ t: 0, n: 'a poça abre' }, { t: 17, n: 'o fantoche está de pé' }] },
  { id: 'makima.ratos', nome: 'Ratos', tecla: 'Shift+C, e de novo pra ir até um', ...junta([0, 'makima.ratos'], [60, 'makima.afunda'], [68, 'makima.sobe']),
    marcas: [{ t: 0, n: 'vê pelos ratos' }, { t: 60, n: 'aperta de novo e afunda' }, { t: 68, n: 'sai no rato escolhido' }, { t: 77, n: 'de pé' }] },
  { id: 'makima.v_ergue', nome: 'Correntes do chão', tecla: 'V sem almas, e V de novo', ...junta([0, 'makima.v_ergue'], [80, 'makima.morram']), alvo: [[37, 'makima.amarrado']],
    marcas: [{ t: 0, n: 'chama as correntes' }, { t: 15, n: 'saem do chão', hit: 1 }, { t: 37, n: 'prendem', hit: 1 }, { t: 80, n: 'V de novo: Morram' }, { t: 89, n: 'as correntes esmagam', hit: 1 }] },
  { id: 'makima.levantem', nome: 'Almas', tecla: 'V com almas, e V de novo', ...junta([0, 'makima.levantem'], [90, 'makima.morram_almas']),
    marcas: [{ t: 0, n: 'Levantem' }, { t: 11, n: 'a primeira sobe' }, { t: 21, n: 'a segunda sobe' }, { t: 90, n: 'V de novo: Morram' }, { t: 109, n: 'as duas executam', hit: 1 }, { t: 156, n: 'afundam' }] },
  { id: 'makima.escreve', nome: 'Escrever o nome', tecla: 'B', chaves: [...CLIPES['makima.escreve'].filter(k => k.t < 78), { t: 80, ...ESCREVE, ease: 'inout' }, { t: 92, nome: 'Guarda a folha', ...FIM }], fim: 92,
    marcas: [{ t: 0, n: 'abre a folha' }, { t: 80, n: 'fecha sem escrever' }] },
  { id: 'makima.ritual', nome: 'Ritual com fantoches', tecla: 'B', ...SO('makima.ritual'), alvo: [[37, 'makima.ajoelhado'], [56, 'makima.quatro']],
    marcas: [{ t: 0, n: 'fecha a folha' }, { t: 15, n: 'diz o nome' }, { t: 37, n: 'primeiro golpe', hit: 1 }, { t: 56, n: 'segundo', hit: 1 }, { t: 75, n: 'terceiro', hit: 1 }] },
  { id: 'makima.ritual_sangue', nome: 'Ritual de sangue', tecla: 'B sem fantoche', ...SO('makima.ritual_sangue'), alvo: [[36, 'makima.ajoelhado']],
    marcas: [{ t: 0, n: 'perde vida e corta a mão' }, { t: 15, n: 'diz o nome' }, { t: 36, n: 'o golpe', hit: 1 }] },
];
// tick em que andar já corta a pose (ela fica livre antes disso)
const LIVRE = { bang_tiro: 8, corrente: 30, ordem_venha: 20, ordem_ajoelhe: 24, ordem_woof: 30, ordem_morra: 40, fantoche: 20, ratos: 10, sobe: 13, v_ergue: 40, morram: 14, levantem: 30, morram_almas: 24, ritual: 40, ritual_sangue: 40 };
const EXPORTA = grava => { for (const n in CLIPES) grava(n, CLIPES[n], fimDe(n), { livre: LIVRE[n.split('.')[1]], mira: !APANHA.includes(n) }); return SKILLS.map(k => k.id); };
const api = { SKILLS, CLIPES, PARADO, PE, EXPORTA }; if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
