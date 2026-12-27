// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Nobara: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks são os de Nobara.java.
// Referências (anime e mangá), CLARAS: os pregos soltos no ar e a martelada por trás deles; Grampo = a mão esquerda erguida do lado
// do rosto, um estalo de dedos e o queixo pra cima; Ressonância = o boneco de palha na mão esquerda, o prego nele e a martelada.
// Ressonância Compartilhada = o prego na própria mão (como ela fez com os irmãos). Trilha e martelada: sem pose clara, só
// melhoradas. O boneco e a palma ficam onde o jogo desenha: mão esquerda na frente do peito. O martelo fica na mão direita.
(function (root) {
const K = root.Comum || require('./comum.js'), ANG = 12, { PARADO, FIM } = K.armado(ANG), { BASE, PASSO, maos, pega, E, D, treme, tecnica } = K;
const PES = { fr: [-3.6, 0, -4.6], fl: [3.4, 0, 4.4] };

// ---- Z: joga os pregos no 2, martela no 7 ----
const prego = [{ t: 0, ...PARADO }, { t: 2.2, nome: 'Joga os pregos', ...pega({ ...BASE, hip: [0, 10.8, 0], ...PES, cy: -14, lean: 0, ra: [50, -50], la: [4, 40], hp: -12 }, 10), ease: 'out' }, { t: 5.2, nome: 'Martelo atrás da cabeça', ...pega({ ...BASE, hip: [0, 10.8, -1.4], ...PES, cy: -44, lean: -8, ra: [70, 70], la: [-40, 6], hp: -4 }, 24), ease: 'inout' },
  { t: 7, nome: 'Martela no ar', ...pega({ ...BASE, hip: [0, 9.6, 1.6], fr: [-3.6, 0, -6], fl: [3.4, 0, PASSO(9.6, 1.6)], cy: 32, lean: 16, ra: [34, 2], xr: 1.14, la: [-90, -30], hp: -8 }, -20), ease: 'in' }, { t: 8.6, ...pega({ ...BASE, hip: [0, 9.4, 2], fr: [-3.6, 0, -6], fl: [3.4, 0, PASSO(9.6, 1.6)], cy: 48, lean: 20, ra: [6, -40], la: [-104, -30], hp: -10 }, -26), ease: 'out' }, { t: 13, ease: 'linear' }, { t: 22, ...FIM }];

// ---- Z de novo: Grampo, estala os dedos no 2 ---- B de novo: os pregos voltam ----
const DEDO = y => pega(maos({ ...BASE, hip: [0, 11.2, 0], fr: [-3, 0, 2], fl: [3, 0, -2.4], cy: -16, lean: -4, ra: [70, -58], hp: -10, hr: 6 }, { l: [3.8, y, 8.4] }), 10);
const grampo = [{ t: 0, ...PARADO, ...DEDO(20) }, { t: 1.2, nome: 'Ergue os dedos', ...DEDO(24.6), ease: 'out' }, { t: 2, nome: 'Estala: Grampo', ...DEDO(22.6), lean: 2, hp: -14, ease: 'in' }, { t: 9, ...DEDO(22.8), lean: 0, ease: 'linear' }, { t: 17, ...FIM }];
const recolhe = [{ t: 0, ...PARADO }, { t: 1.8, nome: 'Abre a mão', ...pega({ ...BASE, hip: [0, 10.4, .6], ...PES, cy: -20, lean: 14, ra: [60, -56], la: [-22, -30], xl: 1.12, hp: -4 }, 10), ease: 'out' }, { t: 4.4, nome: 'Puxa todos de volta', ...pega({ ...BASE, hip: [0, 10.4, -1], ...PES, cy: 14, lean: -6, ra: [70, -50], la: [-30, 46], le: .5, hp: -12 }, 10), ease: 'in' }, { t: 9, ease: 'linear' }, { t: 17, ...FIM }];

// ---- X: Ressonância: boneco na mão esquerda, martelada no 13, os espinhos saem no 15 ----
const BONECO = p => maos({ ...BASE, hip: [0, 10.6, 0], fr: [-3.2, 0, 3], fl: [3.2, 0, -3.4], cy: 6, lean: 8, le: .3, hp: 8, ...p }, { l: [3.8, 19, 7] });
const ALTO = pega(BONECO({ hip: [0, 11.2, -.6], cy: -22, lean: -4, ra: [52, 80], hp: 6 }), 24);
const ressonancia = [{ t: 0, ...PARADO }, { t: 3.4, nome: 'O boneco de palha', ...pega(BONECO({ ra: [40, -56] }), 10), ease: 'inout' }, { t: 5.6, ease: 'linear' }, { t: 9.6, nome: 'Ergue o martelo', ...ALTO, ease: 'inout' }, { t: 11.4, ...ALTO, cy: -26, lean: -7, ease: 'linear' },
  { t: 13, nome: 'Ressonância', ...maos(BONECO({ hip: [0, 9.8, .8], cy: 20, lean: 16, hp: 12, re: .3 }), { r: [-3.2, 19.6, 10.4] }), bl: [-60, 14], ed: [.2, -.4, -.9], ease: 'in' }, { t: 15, nome: 'Os espinhos saem', ...maos(BONECO({ hip: [0, 9.4, .8], cy: 24, lean: 20, hp: -4, re: .3 }), { r: [-2.8, 18.8, 10] }), bl: [-62, 8], ed: [.2, -.4, -.9], ease: 'out' }, { t: 21, ease: 'linear' }, { t: 31, ...FIM }];

// ---- C: encosta o prego no peito e martela no 6 ----
const martelada = [{ t: 0, ...PARADO }, { t: 3.4, nome: 'Encosta o prego', ...pega({ ...BASE, hip: [0, 10, 1], ...PES, cy: -40, lean: 6, ra: [72, 62], la: [-38, 0], xl: 1.16, hp: -4 }, 24), ease: 'out' }, { t: 4.4, ease: 'linear' }, { t: 6, nome: 'Martela no peito', ...pega({ ...BASE, hip: [0, 9.4, 2.4], fr: [-3.6, 0, -5.6], fl: [3.4, 0, PASSO(9.4, 2.4)], cy: 38, lean: 20, ra: [38, 2], xr: 1.18, la: [-110, -24], hp: -12 }, -8), ease: 'in' }, { t: 7.6, ...pega({ ...BASE, hip: [0, 9.2, 2.8], fr: [-3.6, 0, -5.6], fl: [3.4, 0, PASSO(9.4, 2.4)], cy: 52, lean: 23, ra: [40, -14], la: [-120, -20], hp: -14 }, -14), ease: 'out' }, { t: 12, ease: 'linear' }, { t: 21, ...FIM }];

// ---- B: Trilha: a mão cheia vai pra frente no 3 e o martelo varre baixo no 4 ----
const trilha = [{ t: 0, ...PARADO }, { t: 2, nome: 'Joga a mão cheia', ...BASE, hip: [0, 9.8, -.4], ...PES, cy: -46, lean: 12, ra: [84, -10], bl: [150, 0], ed: E(150), la: [-44, -20], xl: 1.1, hp: 0, ease: 'out' }, { t: 4, nome: 'Varre rente ao chão', ...BASE, hip: [0, 8.2, 1.4], fr: [-4, 0, -6], fl: [3.8, 0, 6.6], cy: 24, lean: 32, ra: [16, -26], xr: 1.14, bl: [10, -14], ed: E(10), la: [-100, -10], hp: -14, ease: 'in' }, { t: 5.6, cy: 48, ra: [-34, -14], xr: 1, bl: [-76, -4], ed: E(-76), ease: 'out' }, { t: 9, ease: 'linear' }, { t: 18, ...FIM }];

// ---- V: Ressonância Compartilhada: o prego na própria palma, no 11; no fim, a martelada no 10 ----
const PALMA = p => maos({ ...BASE, hip: [0, 10.4, 0], fr: [-3.4, 0, -3.4], fl: [3.2, 0, 3.4], cy: -8, lean: 10, hp: 12, ...p }, { l: [5.4, 18.4, 8.6] });
const MAO = [-2, 21, 9.4], GOLPE = { bl: [-70, 4], ed: [0, -1, 0] };
const compartilha = em => [{ t: 0, ...PARADO }, { t: em * .3, nome: 'A própria mão', ...pega(PALMA({ ra: [36, -40] }), 10), ease: 'inout' }, { t: em * .72, nome: 'Ergue o martelo', ...pega(PALMA({ hip: [0, 11.2, -.6], cy: -24, lean: -4, ra: [40, 92], hp: 2 }), 24), ease: 'inout' }, { t: em - 1.4, ease: 'linear' },
  { t: em, nome: 'Prego na palma', ...maos(PALMA({ hip: [0, 9.2, .6], cy: 16, lean: 20, hp: 14, re: .3 }), { r: MAO }), ...GOLPE, ease: 'in' }, { t: em + 1.6, ...maos(PALMA({ hip: [0, 8.8, .4], cy: 18, lean: 24, hp: 18, re: .3 }), { r: [-2.2, 20, 9] }), ...GOLPE, ease: 'out' }, { t: em + 5, nome: 'Aguenta e encara', ...pega(PALMA({ hip: [0, 10, 0], cy: -6, lean: 8, hp: -8, ra: [50, -54] }), 10), ease: 'inout' }, { t: em + 9, ease: 'linear' }, { t: em + 18, ...FIM }];

const G = (k, o = {}) => ({ k, espada: ANG, ...o });
const CLIPES = {
  'nobara.prego': G(prego, { livre: 12, pernas: true }), 'nobara.grampo': G(grampo, { livre: 8, pernas: true }), 'nobara.recolhe': G(recolhe, { livre: 6, pernas: true }), 'nobara.ressonancia': G(ressonancia, { livre: 21, pernas: true }), 'nobara.martelada': G(martelada, { livre: 10 }),
  'nobara.trilha': G(trilha, { livre: 8 }), 'nobara.compartilha': G(compartilha(11), { livre: 16, pernas: true }), 'nobara.final': G(compartilha(10), { livre: 16, pernas: true }),
};
const c = n => CLIPES['nobara.' + n], T = (...a) => tecnica('nobara', ...a);
const SKILLS = [
  T('pregos', 'Pregos e Grampo', 'Z e Z', [[c('prego'), 0], [c('grampo'), 24]], [[10, 'os pregos entram'], [26, 'estouram']], [[7, 'martela'], [24, 'Z de novo']]),
  T('ressonancia', 'Ressonância', 'X', [[c('ressonancia'), 0]], [[15, 'espinhos']], [[13, 'martelada no boneco']]),
  T('martelada', 'Martelada', 'C', [[c('martelada'), 0]], [[6, 'prego no peito']]),
  T('trilha', 'Trilha de Pregos', 'B e B', [[c('trilha'), 0], [c('recolhe'), 24]], [[34, 'entram todos juntos']], [[4, 'martela'], [24, 'chama de volta']]),
  T('compartilhada', 'Ressonância Compartilhada', 'V', [[c('compartilha'), 0], [c('final'), 34]], [[44, 'todos ao mesmo tempo']], [[11, 'prego na própria mão'], [34, '8 s depois']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
