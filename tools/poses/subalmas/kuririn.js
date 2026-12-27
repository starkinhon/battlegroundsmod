// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Kuririn: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Kuririn.java.
// Referências (anime), CLARAS: Kienzan = um braço reto pro céu com a palma aberta embaixo do disco, a base larga e o outro
// braço pra trás, e o arremesso com o corpo caindo junto; Taiyoken = as duas mãos espalmadas dos lados do rosto com o corpo
// pra trás; Kakusan Koha = empurra com as duas mãos e depois um dedo manda a energia subir e cair.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, maos, treme, tecnica } = K;
const LARGO = { ...BASE, hip: [0, 10, -.4], fr: [-4.4, 0, -5], fl: [4.2, 0, 4.2] };

// ---- Z: o disco gira em 22 ticks e sai no 22; segurando, do 11 em diante são dois ----
const CEU = maos({ ...LARGO, cy: -10, lean: -4, tilt: 5, la: [-104, -34], hp: -10 }, { r: [-5.8, 34, 1.4] });
const DOIS = maos({ ...LARGO, lean: -4, hp: -4 }, { r: [-7, 28, 7], l: [7, 28, 7] });
const joga = (em, braco = {}) => [{ t: em + 2.2, nome: 'Arremessa', ...BASE, hip: [0, 8.8, 2], fr: [-3.8, 0, -8], fl: [3.6, 0, PASSO(8.8, 2)], cy: 46, lean: 26, tilt: -4, ra: [38, -4], xr: 1.16, la: [-120, -40], le: .4, hp: -18, ...braco, ease: 'in' }, { t: em + 5, lean: 30, ...(braco.ra ? { ra: [2, -26], la: [-2, -26] } : { ra: [60, -34] }), xr: 1, xl: 1, ease: 'out' }, { t: em + 9, ease: 'linear' }, { t: em + 19, ...FIM }];
const DUAS = { cy: 0, tilt: 0, ra: [10, 2], la: [-10, 2], le: 0, xl: 1.16 };
const arma = (p, t) => ({ t, ...p, hip: [0, 9.6, -2], lean: p.lean - 10, cy: p.cy * 2.6, hp: p.hp + 8, ease: 'inout' });
const kienzan = [{ t: 0, ...PARADO }, { t: 2, ...LARGO, lean: 12, cy: 10, ra: [30, -40], la: [-60, -50], ease: 'out' }, { t: 5.6, nome: 'Palma pro céu', ...CEU, ease: 'inout' }, ...treme(CEU, 5.6, 19, { passo: 2.2, forca: .6 }), arma(CEU, 21.6), ...joga(22)];
const dois = [{ t: 0, ...CEU }, { t: 3, nome: 'Um em cada mão', ...DOIS, ease: 'inout' }, ...treme(DOIS, 3, 8.4, { passo: 1.8, forca: .7 }), arma(DOIS, 10.6), ...joga(11, DUAS)];
const um = [{ t: 0, ...DOIS }, { t: 2, ...CEU, ease: 'inout' }, { t: 14, ease: 'linear' }, ...joga(14)]; // soltou a tecla depois de já ter dois: volta pra um

// ---- X: clarão no 9 ----
const ROSTO = maos({ ...LARGO, hip: [0, 10.4, -.8], lean: -6, hp: 6 }, { r: [-6, 27, 5], l: [6, 27, 5] });
const taiyoken = [{ t: 0, ...PARADO }, { t: 4.4, nome: 'Mãos no rosto', ...ROSTO, ease: 'out' }, { t: 7.8, ...ROSTO, hip: [0, 9.6, -.4], lean: 8, hp: 12, ease: 'inout' }, { t: 9.2, nome: 'Taiyoken!', ...ROSTO, hip: [0, 10.6, .4], lean: -16, hp: -4, ra: [ROSTO.ra[0] + 14, ROSTO.ra[1]], la: [ROSTO.la[0] - 14, ROSTO.la[1]], ease: 'in' }, { t: 11, lean: -18, ease: 'out' }, { t: 17, ease: 'linear' }, { t: 26, ...FIM }];

// ---- C: a bola sai no 2, chega lá em cima no 7 e vira chuva no 16 ----
const PALMAS = maos({ ...LARGO, hip: [0, 9.2, .8], fr: [-4, 0, -7.4], fl: [3.8, 0, 6.6], lean: 16, hp: -18 }, { r: [-1.8, 19.4, 12.4], l: [1.8, 19.4, 12.4] });
const DEDO = maos({ ...LARGO, hip: [0, 11, 0], fr: [-3.6, 0, -3.4], fl: [3.4, 0, 3], cy: 8, lean: -6, tilt: 3, la: [-70, -56], le: .4, hp: -30 }, { r: [-5, 33.6, 3.4] });
const kakusan = [{ t: 0, ...PARADO }, { t: 1.2, ...maos({ ...LARGO, lean: 2, hp: -4 }, { r: [-2.6, 17, 7], l: [2.6, 17, 7] }), ease: 'out' }, { t: 2.4, nome: 'Empurra', ...PALMAS, xr: 1.18, xl: 1.18, ease: 'in' }, { t: 4, ease: 'linear' }, { t: 7.2, nome: 'Dedo pro céu', ...DEDO, ease: 'inout' }, ...treme(DEDO, 7.2, 13.6, { passo: 1.6, forca: .8 }), { t: 15.2, ...DEDO, hip: [0, 11.4, -.6], lean: -12, ease: 'inout' },
  { t: 17, nome: 'Manda cair', ...BASE, hip: [0, 9.4, 1.2], fr: [-4, 0, -6], fl: [3.8, 0, 6.4], cy: 26, lean: 20, tilt: -3, ra: [22, -24], xr: 1.12, la: [-90, -50], le: .4, hp: -12, ease: 'in' }, { t: 19, xr: 1, lean: 22, ease: 'out' }, { t: 24, ease: 'linear' }, { t: 33, ...FIM }];

// ---- V: o disco grande forma em 28, sai no 28 e o dedo guia do 32 até ele acabar (90 de voo) ----
const GRANDE = maos({ ...LARGO, hip: [0, 9.4, -.8], fr: [-5, 0, -5.6], fl: [4.8, 0, 4.8], cy: -4, lean: -6, tilt: 4, la: [-108, -20], hp: -8 }, { r: [-6.4, 30.6, 6] }), VOO = 118;
const GUIA = { ...BASE, hip: [0, 11.2, 0], fr: [-3, 0, -2.6], fl: [3, 0, 2.6], cy: 22, lean: 4, tilt: -2, ra: [22, 4], xr: 1.04, la: [-50, -64], le: .3, hp: -4 };
const guiado = [{ t: 0, ...PARADO }, { t: 3, ...LARGO, hip: [0, 9.6, 0], lean: 16, cy: 12, ra: [26, -46], la: [-60, -50], ease: 'out' }, { t: 7.6, nome: 'Palma embaixo do disco', ...GRANDE, ease: 'inout' }, ...treme(GRANDE, 7.6, 16, { passo: 2.1, forca: .5 }), ...treme(GRANDE, 16, 25, { passo: 1.8, forca: 1.2, nome: 'O disco cresce' }), arma(GRANDE, 27.6), joga(28)[0], { t: 32.6, nome: 'O dedo guia', ...GUIA, ease: 'inout' }];
for (let i = 1; i <= 10; i++) guiado.push({ t: +(32.6 + (VOO - 32.6) * i / 10).toFixed(1), ...GUIA, cy: 22 + (i === 10 ? 0 : i % 2 ? 5 : -4), ra: [22, 4 + (i === 10 ? 0 : i % 2 ? 4 : -3)], ease: 'inout' });
guiado.push({ t: VOO + 9, ...FIM });

const CLIPES = {
  'kuririn.kienzan': { k: kienzan, livre: 28 }, 'kuririn.kienzan_dois': { k: dois, livre: 17 }, 'kuririn.kienzan_um': { k: um, soltar: 14 },
  'kuririn.taiyoken': { k: taiyoken, livre: 17 }, 'kuririn.kakusan': { k: kakusan, livre: 19 }, 'kuririn.guiado': { k: guiado, soltar: VOO, pernas: true },
};
const c = n => CLIPES['kuririn.' + n], T = (...a) => tecnica('kuririn', ...a);
const SKILLS = [
  T('kienzan', 'Kienzan', 'Z', [[c('kienzan'), 0]], [[28, 'corta']], [[22, 'o disco sai']]),
  T('kienzan_dois', 'Kienzan Duplo', 'Z, segurar', [[c('kienzan'), 0], [c('kienzan_dois'), 11]], [[28, 'os dois cortam']], [[11, 'vira dois'], [22, 'os discos saem']]),
  T('taiyoken', 'Taiyoken', 'X', [[c('taiyoken'), 0]], [[9, 'clarão']]),
  T('kakusan', 'Kakusan Koha', 'C', [[c('kakusan'), 0]], [[20, 'a chuva cai']], [[2, 'a bola sai'], [7, 'lá em cima'], [16, 'se divide']]),
  T('guiado', 'Kienzan Teleguiado', 'V, segurar', [[c('guiado'), 0, 76]], [[44, 'corta'], [66, 'volta e corta']], [[28, 'o disco sai'], [76, 'solta a tecla']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
