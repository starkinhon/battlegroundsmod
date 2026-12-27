// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Piccolo: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Piccolo.java.
// Referências (anime), CLARAS: Masenko = as mãos sobrepostas acima da testa com as palmas pra fora e os cotovelos abertos;
// Makankosappo = dois dedos na testa com a outra mão segurando o braço, e o disparo com o braço reto e o corpo caído pra
// frente; Hellzone = uma bola de cada mão sem parar e os braços que se cruzam na frente pra fechar. Braço esticado: braço
// reto (sem pose clara; o puxão e a joelhada viraram um movimento só).
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, CINTURA, maos, treme, dispara, depois, tecnica } = K;

// ---- Z: a bola nasce entre as palmas em cima da testa, sai no 21; o feixe dura 26 ----
const ACIMA = maos({ ...BASE, hip: [0, 10, -.8], fr: [-4, 0, -5], fl: [4, 0, 4.4], lean: -8, hp: -8 }, { r: [-1.6, 30.4, 5], l: [1.6, 30.8, 4.2] });
const SOLTA = maos({ ...BASE, hip: [0, 9, .4], fr: [-4, 0, -8], fl: [4, 0, 7], lean: 20, hp: -18 }, { r: [-1.6, 19, 13], l: [1.6, 18.4, 13] });
const masenko = [
  { t: 0, ...PARADO }, { t: 3, nome: 'Cruza na frente', ...maos({ ...BASE, hip: [0, 10.8, 0], fr: [-3.4, 0, -2.6], fl: [3.4, 0, 2.6], lean: 8, hp: -2 }, { r: [-.6, 18.6, 10], l: [.8, 19.6, 9.2] }), ease: 'out' },
  { t: 7.4, nome: 'Palmas acima da testa', ...ACIMA, ease: 'inout' }, ...treme(ACIMA, 7.4, 18, { passo: 1.8, forca: .9 }),
  { t: 20.2, ...ACIMA, hip: [0, 9.8, -2], lean: -16, hp: -2, ease: 'inout' }, ...depois(dispara(ACIMA, SOLTA, 28, { nome: 'Masenko!', forca: .9 }), 20)];

// ---- X: o braço estica até o 13 e agarra em qualquer tick; o puxão leva 10 ticks e a joelhada acerta no 14 depois do agarrão ----
const ESTICA = { ...BASE, hip: [0, 11, .2], fr: [-3.4, 0, -5], fl: [3.2, 0, 4.6], cy: 6, lean: 4, ra: [6, 2], la: [-60, -56], le: .5, hp: -2 };
const braco = [
  { t: 0, ...PARADO }, { t: 1.6, nome: 'Lança o braço', ...ESTICA, xr: 1.1, ease: 'in' }, ...treme(ESTICA, 1.6, 13, { passo: 2.8, forca: .4 }),
  { t: 21, nome: 'Recolhe', ...ESTICA, hip: [0, 11.2, -.6], cy: -6, lean: 0, ra: [16, -14], ease: 'inout' }, { t: 29, ...FIM }];
const puxa = [
  { t: 0, ...ESTICA }, { t: 1.2, nome: 'Agarrou', ...ESTICA, lean: 8, ease: 'out' }, { t: 3, ...ESTICA, hip: [0, 10, -1], cy: -4, lean: -4, ease: 'inout' },
  { t: 9.6, nome: 'Puxa com o corpo todo', ...BASE, hip: [0, 9.4, -2.6], fr: [-3.6, 0, -8], fl: [3.4, 0, 3.6], cy: -30, lean: -14, tilt: 4, ra: [26, -2], la: [-30, -10], le: .5, hp: 10, ease: 'inout' },
  { t: 12, ...BASE, hip: [0, 10, -1.2], fr: [-3.2, 1.4, -6.6], fl: [2.8, 0, 3], cy: -18, lean: 6, ra: [14, 16], la: [-14, 16], hp: -8, ease: 'out' },
  { t: 14, nome: 'Joelhada', ...BASE, hip: [0, 11.8, 3.8], fr: [-1.2, 6.6, 4.4], fl: [2.2, 0, 2], cy: 16, lean: -12, tilt: -3, ra: [22, -40], la: [-22, -40], re: .3, le: .3, hp: 10, ease: 'in' }, { t: 16, lean: -15, hip: [0, 12, 4], ease: 'out' }, { t: 19, ease: 'linear' },
  { t: 24, nome: 'Assiste de braços baixos', ...BASE, hip: [0, 11.4, .8], fr: [-2.8, 0, 2], fl: [2.6, 0, -2.6], cy: 8, lean: 0, ra: [30, -72], la: [-34, -68], hp: -14, ease: 'inout' }, { t: 32, ...FIM }];

// ---- C: 20 bolas, uma a cada 2 ticks (1, 3, 5, 7, 9 de cada lugar), a mão direita nas pares; muda de lugar a cada 11 ticks ----
const LUGAR = [[0, 0], [-10, 8], [10, -6], [0, 0]];
const joga = (d, s, forte) => { const ar = s < 3, [y, l] = LUGAR[s]; return { ...BASE, hip: [.4 * d, ar ? 11.6 : 9.8, .8], fr: ar ? [-2.8, 1.8 + d, -3.6] : [-3.8, 0, -6], fl: ar ? [2.8, 1.8 - d, 1.4] : [3.6, 0, 6], cy: (forte ? 40 : 32) * d + y * .4, lean: 12, tilt: -4 * d + l * .4, ra: d > 0 ? [28, 6 + 3 * s] : [96, 0], re: d > 0 ? 0 : .7, la: d > 0 ? [-96, 0] : [-28, 6 + 3 * s], le: d > 0 ? .7 : 0, xr: d > 0 ? 1.14 : 1, xl: d > 0 ? 1 : 1.14, hp: -10 }; };
const hellzone = [{ t: 0, ...PARADO }];
for (let i = 0; i < 20; i++) { const s = i / 5 | 0, t = s * 11 + 1 + (i % 5) * 2; hellzone.push({ t: i ? t + .3 : 1, nome: [0, 5, 10, 15][s] === i ? ['Uma de cada mão', 'Some e joga do outro lado', 'De novo', 'As últimas do chão'][s] : undefined, ...joga(i % 2 ? -1 : 1, s, i % 5 === 4), ease: i ? 'inout' : 'out' }); }
hellzone.push({ t: 47, nome: 'Espera a hora', ...BASE, hip: [0, 11.2, 0], fr: [-3.2, 0, -2.6], fl: [3.2, 0, 2.6], lean: 2, ra: [44, -46], la: [-44, -46], re: .3, le: .3, hp: -4, ease: 'inout' }, { t: 53, ease: 'linear' }, { t: 61, ...FIM });
const ABRE = { ...BASE, hip: [0, 11.6, -.4], fr: [-4, 0, -2], fl: [4, 0, 2], lean: -10, ra: [84, 14], la: [-84, 14], xr: 1.08, xl: 1.08, hp: -4 };
const CRUZA = maos({ ...BASE, hip: [0, 9.8, .6], fr: [-4.2, 0, -3.4], fl: [4.2, 0, 4], lean: 16, hp: -10 }, { r: [3, 19.4, 9.4], l: [-3, 18, 8.8] });
const fecha = [{ t: 0, ...PARADO }, { t: 2.4, nome: 'Abre os braços', ...ABRE, ease: 'out' }, { t: 4, ease: 'linear' }, { t: 6.4, nome: 'Fecha a gaiola', ...CRUZA, xr: CRUZA.xr, ease: 'in' }, ...treme(CRUZA, 6.4, 14, { passo: 1.5, forca: 1.4 }), { t: 19, ease: 'linear' }, { t: 28, ...FIM }];

// ---- V: joga o peso fora no 5, os dedos na testa no 28, carrega até 62 ticks; soltou, o raio sai na hora ----
const TESTA = maos({ ...BASE, hip: [0, 9.8, -.8], fr: [-4.6, 0, -5], fl: [4.4, 0, 4.4], cy: 26, lean: 6, tilt: -2, hp: 4 }, { r: [-1.6, 26.4, 5.4], l: [-1, 20.6, 9.6] }), CHEIO = 90;
const RAIO = maos({ ...BASE, hip: [0, 9.8, 1.6], fr: [-4.4, 0, -6.6], fl: [4.2, 0, PASSO(9.8, 1.6)], cy: 34, lean: 13, tilt: -2, hp: -9 }, { r: [-4.4, 22, 14.2], l: [-1.6, 18.4, 9.8] });
const makanko = [
  { t: 0, ...PARADO }, { t: 3, nome: 'Pega a capa', ...maos({ ...BASE, hip: [0, 11, 0], fr: [-3, 0, 1.6], fl: [3, 0, -1.6], lean: 8, hp: 4 }, { r: [-5, 23, 5], l: [5, 23, 5] }), ease: 'out' }, { t: 4.4, ease: 'linear' },
  { t: 6.4, nome: 'Joga o peso fora', ...BASE, hip: [0, 11.4, .4], fr: [-3.4, 0, 2], fl: [3.4, 0, -2], lean: -10, ra: [104, 16], la: [-104, 16], xr: 1.1, xl: 1.1, hp: 0, ease: 'in' }, { t: 11, ra: [96, -20], la: [-96, -20], lean: -4, ease: 'inout' },
  { t: 14, hip: [0, 10.8, 0], ra: [70, -60], la: [-70, -60], lean: 2, ease: 'inout' }, { t: 20, nome: 'Estala o pescoço', ...BASE, hip: [0, 11.4, 0], fr: [-3.4, 0, 1], fl: [3.4, 0, -1], tilt: 8, lean: 2, ra: [40, -66], la: [-40, -66], hp: 6, ease: 'inout' }, { t: 24, tilt: -4, ease: 'inout' },
  { t: 28.6, nome: 'Dois dedos na testa', ...TESTA, ease: 'inout' }, ...treme(TESTA, 28.6, 56, { passo: 2.4, forca: .5 }), ...treme({ ...TESTA, hip: [0, 9.2, -1], lean: 9 }, 56, CHEIO, { passo: 1.8, forca: 1.2, nome: 'O raio carrega' }),
  { t: CHEIO + 1, nome: 'Makankosappo!', ...RAIO, xr: 1.22, ease: 'in' }, { t: CHEIO + 3.4, ...RAIO, hip: [0, 9.9, -.4], lean: 6, ra: [RAIO.ra[0], RAIO.ra[1] + 7], ease: 'out' }, { t: CHEIO + 8, ...RAIO, ease: 'inout' }, { t: CHEIO + 14, nome: 'Fica no braço', ease: 'linear' }, { t: CHEIO + 24, ...FIM }];

const CLIPES = {
  'piccolo.masenko': { k: masenko, soltar: 48 }, 'piccolo.braco': { k: braco, soltar: 13 }, 'piccolo.puxa': { k: puxa },
  'piccolo.hellzone': { k: hellzone, livre: 50 }, 'piccolo.hellzone_fecha': { k: fecha, livre: 14 }, 'piccolo.makanko': { k: makanko, soltar: CHEIO },
};
const c = n => CLIPES['piccolo.' + n], T = (...a) => tecnica('piccolo', ...a);
const SKILLS = [
  T('masenko', 'Masenko', 'Z', [[c('masenko'), 0, 47]], [[27, 'o feixe chega'], [47, 'explosão']], [[21, 'dispara']]),
  T('braco', 'Braço Esticado', 'X', [[c('braco'), 0], [c('puxa'), 6]], [[20, 'joelhada']], [[6, 'agarra'], [16, 'chega perto']]),
  T('hellzone', 'Hellzone Grenade', 'C, C de novo', [[c('hellzone'), 0], [c('hellzone_fecha'), 66]], [[74, 'explosão']], [[11, 'some'], [22, 'some'], [33, 'volta'], [66, 'aperta C']]),
  T('makanko', 'Makankosappo', 'V, segurar', [[c('makanko'), 0, 78]], [[80, 'fura']], [[5, 'capa'], [28, 'testa'], [78, 'solta a tecla']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
