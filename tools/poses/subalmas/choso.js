// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Choso: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks dos golpes são os de Choso.java.
// Referências (anime e mangá), CLARAS: Sangue Perfurante = as palmas juntas, dedos pra frente, prensando o sangue na frente do
// peito e esticando pro alvo; Supernova = as bolas de sangue em volta e a mão que se fecha pra estourar. Calmo e exato: pouco
// movimento, corpo de lado, sem balanço. Amarra e Meteorito: sem pose clara, só melhorados (laço por baixo, puxão com o corpo;
// a bola cresce em cima da palma). O sangue sai das mãos na altura em que o jogo desenha a bola.
(function (root) {
const K = root.Comum || require('./comum.js'), { PARADO, FIM, BASE, PASSO, maos, treme, dispara, depois, tecnica } = K;

// ---- Z e V: as palmas prensam até o servidor disparar ----
const PALMAS = maos({ ...BASE, hip: [0, 10.8, -.4], fr: [-3.4, 0, -3.8], fl: [3, 0, 3.4], lean: 5, re: .3, le: .3, hp: 2 }, { r: [-.9, 18.2, 9], l: [.9, 18.2, 9] });
const carga = [{ t: 0, ...PARADO }, { t: 3, nome: 'Puxa o sangue', ...maos({ ...PALMAS, lean: 0 }, { r: [-6.4, 19, 7], l: [6.4, 19, 7] }), ease: 'out' }, { t: 6, nome: 'As palmas se juntam', ...PALMAS, ease: 'inout' }, ...treme(PALMAS, 6, 22, { forca: .4 }),
  ...treme({ ...PALMAS, hip: [0, 10.2, -1], lean: 9, hp: -4 }, 22, 60, { forca: .9, passo: 1.6, nome: 'Sangue comprimido' }), { t: 68, ...FIM }];
const RETO = maos({ ...BASE, hip: [0, 10, 1.2], fr: [-3.8, 0, -6], fl: [3.2, 0, PASSO(10, 1.2)], lean: 12, hp: -8 }, { r: [-.9, 19, 14.6], l: [.9, 19, 14.6] });
const jato = dispara(PALMAS, { ...RETO, xr: 1.18, xl: 1.18 }, 46, { nome: 'Sangue Perfurante', nomeSegura: 'A linha segue a mira', forca: .5 });
// V: o leque da direita pra esquerda, 32 ticks
const varre = cy => ({ ...RETO, hip: [0, 9.4, .8], fr: [-4.6, 0, -6], fl: [4.4, 0, 6.6], lean: 17, cy, hp: -12, xr: 1.16, xl: 1.16 });
const maximo = [{ t: 0, ...PALMAS }, { t: 2, nome: 'Perfurante Máximo', ...varre(-28), ease: 'in' }, { t: 5, ...varre(-27), lean: 13, ease: 'out' }, { t: 12, ...varre(-14), ease: 'inout' }, { t: 16, nome: 'O leque atravessa', ...varre(0), ease: 'linear' }, { t: 20, ...varre(14), ease: 'linear' }, { t: 28, ...varre(27), ease: 'out' }, { t: 32, nome: 'Fecha o leque', ...varre(28), ease: 'linear' },
  { t: 36, ...maos({ ...PALMAS, cy: 16 }, {}), ease: 'inout' }, { t: 40, nome: 'Os espinhos sobem', ...BASE, hip: [0, 10.6, 0], fr: [-3.6, 0, -4], fl: [3.2, 0, 3.6], cy: 6, lean: 4, ra: [20, 44], xr: 1.06, la: [-30, -64], hp: -6, ease: 'in' }, { t: 45, ease: 'linear' }, { t: 54, ...FIM }];

// ---- X: Supernova: as bolas sobem em volta; de novo, a mão fecha e elas estouram ----
const ABRE = { ...BASE, hip: [0, 11.2, 0], fr: [-3.2, 0, -2], fl: [3.2, 0, 2], lean: -5, ra: [62, 4], la: [-62, 4], hp: -4 };
const nova = [{ t: 0, ...PARADO }, { t: 3, nome: 'Palma com palma', ...PALMAS, hp: 8, ease: 'out' }, { t: 4.6, ease: 'linear' }, { t: 7, nome: 'As bolas orbitam', ...ABRE, ease: 'out' }, { t: 11, ease: 'linear' }, { t: 19, ...FIM }];
const estoura = [{ t: 0, ...ABRE }, { t: 1.6, nome: 'Supernova', ...BASE, hip: [0, 10, .6], fr: [-3.8, 0, -4], fl: [3.6, 0, 4], cy: 20, lean: 8, ra: [22, 10], xr: 1.1, la: [-60, -44], hp: -10, ease: 'in' }, { t: 3.4, ra: [20, 2], xr: .96, re: .4, ease: 'out' }, { t: 7, nome: 'A mão fechada', ease: 'linear' }, { t: 15, ...FIM }];

// ---- C: a corda sai logo; de novo, puxa e crava no 6 ----
const laco = [{ t: 0, ...PARADO }, { t: 1.6, nome: 'Arma o laço', ...BASE, hip: [0, 10.4, -1], fr: [-3.6, 0, -4.6], fl: [3.2, 0, 3.6], cy: -36, lean: 2, ra: [96, -10], la: [-24, -30], hp: 0, ease: 'out' }, { t: 4, nome: 'A corda sai', ...BASE, hip: [0, 9.8, 1.4], fr: [-3.6, 0, -5.6], fl: [3.2, 0, PASSO(9.8, 1.4)], cy: 34, lean: 12, ra: [38, 2], xr: 1.16, la: [-70, -50], hp: -8, ease: 'in' }, { t: 6, xr: 1.02, ease: 'out' }, { t: 11, ease: 'linear' }, { t: 19, ...FIM }];
const SEGURA_CORDA = maos({ ...BASE, hip: [0, 9.8, 1], fr: [-4, 0, -4], fl: [3.6, 0, 5.4], cy: 26, lean: 14, hp: -6 }, { r: [-2, 18, 11.6], l: [1.6, 17, 8.6] });
const puxa = [{ t: 0, nome: 'Agarra a corda', ...SEGURA_CORDA }, { t: 3.4, nome: 'Puxa com o corpo', ...BASE, hip: [0, 9.4, -2.6], fr: [-4.4, 0, -7], fl: [3.8, 0, 4], cy: -50, lean: -14, ra: [104, 24], re: .5, la: [10, 0], hp: 6, ease: 'inout' }, { t: 4.6, ra: [70, 60], hip: [0, 10.4, -1.6], ease: 'inout' },
  { t: 6, nome: 'Crava no chão', ...BASE, hip: [0, 7.6, 1.4], fr: [-4.4, 0, -5.6], fl: [3.8, 0, 6.4], cy: 26, lean: 36, ra: [22, -48], xr: 1.12, la: [-90, -20], hp: -4, ease: 'in' }, { t: 11, ease: 'linear' }, { t: 20, ...FIM }];

// ---- B: Meteorito: a bola cresce em cima da palma e sai no 7 ----
const ERGUE = maos({ ...BASE, hip: [0, 10.2, -1.2], fr: [-3.8, 0, -5], fl: [3.4, 0, 3.8], cy: -18, lean: -8, la: [-14, -8], hp: -12 }, { r: [-6.4, 27, 4.6] });
const meteoro = [{ t: 0, ...PARADO }, { t: 2.6, nome: 'A bola cresce', ...ERGUE, ease: 'out' }, { t: 5.4, ...ERGUE, hip: [0, 9.6, -2.2], lean: -14, cy: -24, ease: 'inout' }, { t: 7, nome: 'Arremessa', ...BASE, hip: [0, 9.6, 1.8], fr: [-3.8, 0, -6.4], fl: [3.4, 0, PASSO(9.6, 1.8)], cy: 38, lean: 20, ra: [36, 26], xr: 1.16, la: [-90, -40], hp: -14, ease: 'in' }, { t: 8.8, cy: 46, ra: [30, -14], xr: 1, ease: 'out' }, { t: 12, ease: 'linear' }, { t: 21, ...FIM }];

const CLIPES = {
  'choso.carga': { k: carga, pernas: true }, 'choso.jato': { k: jato, soltar: 46, pernas: true }, 'choso.maximo': { k: maximo, livre: 42, reto: true },
  'choso.nova': { k: nova, livre: 9, pernas: true }, 'choso.estoura': { k: estoura, livre: 6, pernas: true }, 'choso.laco': { k: laco, livre: 10, pernas: true }, 'choso.puxa': { k: puxa, livre: 11 }, 'choso.meteoro': { k: meteoro, livre: 11, pernas: true },
};
const c = n => CLIPES['choso.' + n], T = (...a) => tecnica('choso', ...a);
const SKILLS = [
  T('perfurante', 'Sangue Perfurante', 'Z, segurar', [[c('carga'), 0], [c('jato'), 36, 72]], [[38, 'o jato']], [[36, 'solta a tecla'], [72, 'o jato acaba']]),
  T('supernova', 'Supernova', 'X e X', [[c('nova'), 0], [c('estoura'), 30]], [[31, 'estoura']], [[7, 'cinco bolas']]),
  T('amarra', 'Amarra', 'C e C', [[c('laco'), 0], [c('puxa'), 26]], [[32, 'crava no chão']], [[10, 'prende'], [26, 'puxa']]),
  T('maximo', 'Perfurante Máximo', 'V', [[c('carga'), 0], [c('maximo'), 40]], [[56, 'o leque'], [80, 'espinhos']], [[40, 'dispara']]),
  T('meteoro', 'Meteorito de Sangue', 'B', [[c('meteoro'), 0]], [[22, 'cai']], [[7, 'arremessa']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
