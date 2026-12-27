// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Miwa: as técnicas em poses-chave (t em ticks do clipe, 20 = 1 s). "nome" = entra na folha. Os ticks são os de Miwa.java.
// Referências (anime), CLARAS: a postura do batto da Nova Sombra = agachada, o pé direito bem à frente, a mão direita no cabo e a
// bainha do lado esquerdo, com a lâmina apontada pra trás; o saque passa na frente do corpo e termina aberto na direita. O resto
// é iaido de verdade: atravessa, para de costas, guarda a lâmina e só no clique o corte aparece no alvo.
// Fora: o X (Domínio Simples) abre sem pose de propósito (Stark, 27/11: sai no meio de outro golpe); só os cortes dele têm.
(function (root) {
const K = root.Comum || require('./comum.js'), ANG = -8, { PARADO, FIM } = K.armado(ANG), { BASE, PASSO, maos, D, E, treme, tecnica } = K;
// Lâmina na bainha: o punho direito no cabo, no quadril esquerdo, a ponta pra trás e pra baixo; a esquerda segura a bainha.
const naBainha = (p, r = [2.6, 14.4, 7], l = [5, 14, 4.6]) => { const o = maos({ ...BASE, ...p }, { r, l }), w = -158 + o.yaw + o.cy; return { ...o, bl: [w, -12], ed: D(w) }; };
const BASE_B = { hip: [0, 8.6, 0], fr: [-3, 0, 7], fl: [3.6, 0, -6.4], cy: 24, lean: 26, hp: -10 };
const BAINHA = naBainha(BASE_B);

// ---- Z: Batto: espera o anel fechar; soltou, atravessa sacando (o corte pega no 3) ----
const postura = [{ t: 0, ...PARADO }, { t: 3.4, nome: 'A mão no cabo', ...BAINHA, ease: 'out' }, ...treme(BAINHA, 3.4, 15, { passo: 2.6, forca: .4 }), ...treme(naBainha({ ...BASE_B, hip: [0, 8, 0], cy: 30, lean: 29, hp: -14 }), 15, 40, { passo: 1.6, forca: .7, nome: 'Só respira' }), { t: 48, ...FIM }];
const LONGE = { hip: [0, 8.4, 2.6], fr: [-3, 0, 10.6], fl: [3.4, 0, -6] };
const CRUZA = { ...BASE, ...LONGE, cy: 10, lean: 24, ra: [10, 0], xr: 1.14, bl: [14, 1], ed: D(14), la: [-70, -40], hp: -12 };
const ABERTO = { ...BASE, ...LONGE, cy: -42, lean: 17, ra: [76, 8], bl: [112, 6], ed: D(112), la: [-84, -30], hp: 0 };
const fecha = (em, clique) => [{ t: em, nome: 'Guarda a lâmina', ...naBainha({ hip: [0, 10.6, 0], fr: [-2.8, 0, 4], fl: [3, 0, -3.4], cy: 12, lean: 6, hp: 14 }, [1.4, 15, 8.4], [4.6, 14.4, 5.4]), ease: 'inout' }, { t: clique, nome: 'Clique', ...naBainha({ hip: [0, 10.4, 0], fr: [-2.8, 0, 4], fl: [3, 0, -3.4], cy: 18, lean: 8, hp: 18 }, [3, 14.4, 6.6], [4.8, 14, 4.8]), ease: 'in' }];
const saque = [{ t: 0, ...BAINHA }, { t: .8, ...naBainha({ ...BASE_B, hip: [0, 8.4, 1], cy: 34, lean: 28 }), ease: 'linear' }, { t: 2.2, nome: 'O saque', ...CRUZA, ease: 'in' }, { t: 3.4, nome: 'Já passou', ...ABERTO, ease: 'out' }, { t: 9, ...ABERTO, cy: -45, hp: 6, ease: 'linear' }, ...fecha(14, 16), { t: 18, ease: 'linear' }, { t: 27, ...FIM }];

// ---- C: Corte em Linha: atravessa em 3, guarda no clique (7) e o corte abre no 10 ----
const linha = [{ t: 0, ...BAINHA }, { t: 1.3, nome: 'Atravessa', ...CRUZA, ease: 'in' }, { t: 3, nome: 'Para de costas', ...ABERTO, hip: [0, 7.8, 2.4], lean: 22, hp: 8, ease: 'out' }, { t: 4.2, ease: 'linear' }, ...fecha(6, 7), { t: 10, nome: 'O corte abre', ...naBainha({ hip: [0, 11, 0], fr: [-2.8, 0, 4], fl: [3, 0, -3.4], cy: 16, lean: 2, hp: 24 }, [3, 15, 6.6], [4.8, 14.6, 4.8]), ease: 'inout' }, { t: 14, ease: 'linear' }, { t: 23, ...FIM }];

// ---- X: os cortes do Domínio: a ida e a volta, no 1,6 ----
const LEVE = { hip: [0, 10.6, 0], fr: [-3, 0, 3.6], fl: [3.2, 0, -3.6] };
const corte = [{ t: 0, ...naBainha({ ...LEVE, cy: 30, lean: 10 }) }, { t: 1.6, nome: 'Corta quem entrou', ...CRUZA, ...LEVE, lean: 12, ease: 'in' }, { t: 2.8, ...ABERTO, ...LEVE, lean: 8, ease: 'out' }, { t: 6.5, ease: 'linear' }, { t: 14, ...FIM }];
const volta = [{ t: 0, ...ABERTO, ...LEVE, lean: 8, bl: [120, 6], ed: E(120) }, { t: 1.6, nome: 'E na volta', ...CRUZA, ...LEVE, lean: 13, cy: 6, bl: [6, 3], ed: E(6), ease: 'in' }, { t: 2.8, ...BASE, ...LEVE, cy: 46, lean: 13, ra: [-40, 4], sr: [.6, 0, 1.2], bl: [-98, 6], ed: E(-98), la: [-80, -30], ease: 'out' }, { t: 6.5, ease: 'linear' }, { t: 14, ...FIM }];

// ---- B: Contra da Nova Sombra: 24 ticks esperando; o golpe some e ela corta por trás no 4 ----
const CALMA = naBainha({ hip: [0, 10.4, -.8], fr: [-2.8, 0, 4.4], fl: [3.2, 0, -5], cy: 40, lean: 4, hp: 16 }, [2, 15.6, 6.6], [4.8, 15, 5]);
const contra = [{ t: 0, ...PARADO }, { t: 2.6, nome: 'De lado, olhos fechados', ...CALMA, ease: 'out' }, ...treme(CALMA, 2.6, 24, { passo: 4, forca: .3 }), { t: 27, nome: 'Ninguém veio', ...CALMA, lean: 12, hp: 2, ease: 'inout' }, { t: 35, ...FIM }];
const contraSaque = [{ t: 0, nome: 'Atrás do inimigo', ...naBainha({ hip: [0, 7.6, 0], fr: [-3, 0, 6], fl: [3.6, 0, -6], cy: 40, lean: 32, hp: -16 }) }, { t: 1.4, ease: 'linear' }, { t: 2.8, nome: 'Corta subindo', ...CRUZA, hip: [0, 9.4, 2], cy: 4, lean: 14, ra: [14, 16], bl: [14, 24], ed: [-.7, .7, 0], ease: 'in' }, { t: 4, nome: 'Lâmina no alto', ...ABERTO, hip: [0, 10, 2], cy: -40, lean: 2, ra: [58, 50], bl: [86, 58], ed: [-.5, .5, -.6], hp: 2, ease: 'out' }, { t: 9, ease: 'linear' }, ...fecha(14, 16), { t: 18, ease: 'linear' }, { t: 27, ...FIM }];

// ---- V: Lua Partida: o círculo aberto (dá pra andar); no V de novo, uma volta inteira, o corte pega no 4 ----
const LUA = naBainha({ hip: [0, 9.2, 0], fr: [-3, 0, 5.4], fl: [3.4, 0, -5], cy: 34, lean: 18, hp: 14 }, [2.4, 15, 6.8], [5, 14.4, 4.8]);
const lua = [{ t: 0, ...PARADO }, { t: 5, nome: 'Abaixa a cabeça', ...LUA, ease: 'inout' }, ...treme(LUA, 5, 40, { passo: 5, forca: .3 }), ...treme(LUA, 40, 104, { passo: 4, forca: .5, nome: 'A lua cheia' }), { t: 112, ...FIM }];
const giro = (yaw, o) => ({ ...BASE, yaw, ...o });
const meia = [{ t: 0, ...LUA }, { t: .8, ...naBainha({ hip: [0, 8.4, 0], fr: [-3, 0, 5.4], fl: [3.4, 0, -5], cy: 42, lean: 22, hp: 4 }), ease: 'linear' },
  { t: 1.8, nome: 'Saca girando', ...giro(-40, { hip: [0, 8.6, 0], fr: [-4, 0, 4.4], fl: [3.6, 0, -4.6], cy: -8, lean: 14, ra: [30, 2], xr: 1.12, bl: [54, 2], ed: D(54), la: [-70, -20], hp: 0 }), ease: 'in' }, { t: 2.8, ...giro(-170, { hip: [0, 9.4, 0], fr: [4, 3, -4], fl: [-1.4, 0, .6], cy: -14, lean: 8, ra: [66, 3], bl: [84, 3], ed: D(84), la: [-80, 0], hp: 2 }), ease: 'linear' },
  { t: 4, nome: 'A volta inteira', ...giro(-338, { hip: [0, 8, .6], fr: [-3.4, 0, 6.4], fl: [3.6, 0, -6], cy: -34, lean: 16, ra: [78, 4], bl: [104, 4], ed: D(104), la: [-86, -20], hp: 4 }), ease: 'linear' }, { t: 5.4, ...giro(-360, { hip: [0, 7.7, .6], fr: [-3.4, 0, 6.4], fl: [3.6, 0, -6], cy: -42, lean: 18, ra: [84, 4], bl: [116, 4], ed: D(116), la: [-90, -20], hp: 6 }), ease: 'out' }, { t: 12, nome: 'Tudo partido', ease: 'linear' },
  { t: 17, nome: 'Guarda a lâmina', ...naBainha({ yaw: -360, hip: [0, 10.6, 0], fr: [-2.8, 0, 4], fl: [3, 0, -3.4], cy: 12, lean: 6, hp: 14 }, [1.4, 15, 8.4], [4.6, 14.4, 5.4]), ease: 'inout' }, { t: 19, nome: 'Clique', ...naBainha({ yaw: -360, hip: [0, 10.4, 0], fr: [-2.8, 0, 4], fl: [3, 0, -3.4], cy: 18, lean: 8, hp: 18 }, [3, 14.4, 6.6], [4.8, 14, 4.8]), ease: 'in' }, { t: 21, ease: 'linear' }, { t: 30, ...FIM, yaw: -360 }];

const G = (k, o = {}) => ({ k, espada: ANG, ...o });
const CLIPES = {
  'miwa.postura': G(postura, { pernas: true }), 'miwa.saque': G(saque, { livre: 8 }), 'miwa.linha': G(linha, { livre: 12 }), 'miwa.corte': G(corte, { livre: 4, pernas: true }), 'miwa.volta': G(volta, { livre: 4, pernas: true }),
  'miwa.contra': G(contra), 'miwa.contra_saque': G(contraSaque, { livre: 9 }), 'miwa.lua': G(lua, { pernas: true }), 'miwa.lua_saque': G(meia, { livre: 11 }),
};
const c = n => CLIPES['miwa.' + n], T = (...a) => tecnica('miwa', ...a);
const SKILLS = [
  T('batto', 'Batto', 'Z, segurar', [[c('postura'), 0], [c('saque'), 16]], [[20, 'o corte pega']], [[14, 'o anel fecha'], [16, 'solta a tecla']]),
  T('linha', 'Corte em Linha', 'C', [[c('linha'), 0]], [[10, 'o corte abre']], [[3, 'atravessou'], [7, 'clique']]),
  T('dominio', 'Domínio Simples', 'X', [[c('corte'), 8], [c('volta'), 22]].map((p, i) => i ? p : [{ k: [{ t: 0, ...PARADO }, { t: 7.9, ...PARADO }, ...corte.map(k => ({ ...k, t: k.t + 8 }))] }, 0]), [[9.6, 'corta sozinha'], [23.6, 'e de novo']]),
  T('contra', 'Contra da Nova Sombra', 'B', [[c('contra'), 0], [c('contra_saque'), 16]], [[20, 'corta por trás']], [[14, 'o golpe some'], [16, 'aparece atrás']]),
  T('lua', 'Lua Partida', 'V e V', [[c('lua'), 0], [c('lua_saque'), 40]], [[44, 'corta todos']], [[14, 'o círculo abre'], [40, 'V de novo']]),
];
const api = { SKILLS, CLIPES, EXPORTA: K.exporta(CLIPES) };
if (typeof module !== 'undefined') module.exports = api; else root.Golpes = api;
})(typeof window !== 'undefined' ? window : globalThis);
