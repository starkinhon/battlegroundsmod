// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// O que as folhas das SubAlmas dividem. O boneco e a convenção dos campos são os de divinas/rig.js.
(function (root) {
const B = root.Boneco || require('../divinas/rig.js'), G = 180 / Math.PI;
const PARADO = { hip: [0, 11.9, 0], fr: [-2.2, 0, .6], fl: [2.2, 0, -.6], ra: [30, -84], la: [-30, -84], yaw: 0, cy: 0, lean: 0, tilt: 0, hp: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0, jo: 0 };
const FIM = { ...PARADO, ease: 'inout' };
const BASE = { yaw: 0, cy: 0, lean: 0, tilt: 0, hp: 0, xr: 1, xl: 1, sr: [0, 0, 0], sl: [0, 0, 0], re: 0, le: 0, jo: 0 };
const PASSO = (h, z) => +(z + Math.sqrt(139 - h * h)).toFixed(1); // o pé onde a perna alcança esticada
const CINTURA = { la: [-128, -52], le: .8 };                       // punho esquerdo fechado na cintura

// Põe as mãos em pontos do mundo (px da folha): vira o braço e estica ou encolhe o que faltar.
function maos(p, { r, l }) {
  const o = { ...p };
  for (const [alvo, osso, a, x] of [[r, 'armR', 'ra', 'xr'], [l, 'armL', 'la', 'xl']]) {
    if (!alvo) continue;
    const s = B.solve(B.fill([{ t: 0, ...o }, { t: 9, ...o }]), 5), v = s.body.pos.clone().set(...alvo).sub(s[osso].pos), n = v.length();
    const c = (o.yaw + o.cy) / G, X = v.x * Math.cos(c) - v.z * Math.sin(c), Z = v.x * Math.sin(c) + v.z * Math.cos(c);
    o[a] = [+(Math.atan2(-X, Z) * G).toFixed(1), +(Math.asin(v.y / n) * G).toFixed(1)]; o[x] = +Math.max(.8, Math.min(1.24, n / 10)).toFixed(3);
  }
  return o;
}
// Arma na mão direita, no jeito natural: atravessada no punho, 90 graus acima do braço. lag = graus que ela fica pra trás no
// giro (martelo que arma por cima do ombro) ou à frente dele (negativo).
function pega(p, lag = 0) {
  const [y, x] = p.ra, d = B.dir(y, x + lag); return { ...p, bl: [y, x + 90 + lag], ed: [d.x, d.y, d.z].map(v => +v.toFixed(3)) };
}
// PARADO e FIM de quem anda armado. ang = o ângulo de repouso da arma (o mesmo do "espada" no CLIPES).
const armado = ang => { const P = pega({ ...PARADO, ra: [6, -84], la: [-6, -84] }, ang); return { PARADO: P, FIM: { ...P, ease: 'inout' } }; };
// Fio de um corte deitado com a lâmina apontada pra y: E = indo pra esquerda dele, D = indo pra direita.
const E = y => [Math.cos(y / G), 0, Math.sin(y / G)], D = y => [-Math.cos(y / G), 0, -Math.sin(y / G)];
// Uma pose segurada, com um tremor pequeno pra não virar estátua. A última chave é a pose exata.
function treme(p, de, ate, { passo = 2, forca = 1, nome } = {}) {
  const l = [], n = Math.max(1, Math.round((ate - de) / passo));
  for (let i = 1; i <= n; i++) {
    const d = i === n ? 0 : (i % 2 ? 1 : -1) * forca;
    l.push({ t: +(de + (ate - de) * i / n).toFixed(2), nome: i === 1 ? nome : undefined, ...p, lean: p.lean + .7 * d, hip: [p.hip[0], p.hip[1] - .1 * d, p.hip[2]], ra: [p.ra[0], p.ra[1] + .8 * d], la: [p.la[0], p.la[1] + .8 * d], ease: 'inout' });
  }
  return l;
}
// Corrida de verdade: passadas com as pernas, uma fora do chão enquanto a outra empurra. A primeira chave sai no tick "de"
// com o pé direito largando o chão. pose(quique, balanço) = o corpo naquele momento, com o quadril na altura h.
const PE_CORRE = [[0, 8.5, 0], [.15, 0, 0], [.3, -9, .6], [.46, -11, 6], [.64, -2, 4.4], [.82, 9.4, 4.2]]; // [parte da passada, z, y]
function peCorre(u) {
  u -= Math.floor(u); const n = PE_CORRE.length; let i = n - 1; while (PE_CORRE[i][0] > u) i--;
  const q = j => { const m = ((j % n) + n) % n; return PE_CORRE[m]; }, b = q(i), c = q(i + 1), w = (u - b[0]) / ((i + 1 < n ? c[0] : 1) - b[0]);
  const f = k => { const p0 = q(i - 1)[k], p1 = b[k], p2 = c[k], p3 = q(i + 2)[k]; return .5 * (2 * p1 + (p2 - p0) * w + (2 * p0 - 5 * p1 + 4 * p2 - p3) * w * w + (3 * p1 - p0 - 3 * p2 + p3) * w * w * w); };
  return [Math.max(0, f(2)), f(1)];
}
function corrida(pose, { de = 2, ate = 15, passada = 5.5, h = 10.6, abre = 2.4, nomes = [] } = {}) {
  const l = [], n = Math.round((ate - de) / (passada / 10));
  for (let i = 0; i <= n; i++) {
    const u = .3 + i / 10, [yr, zr] = peCorre(u), [yl, zl] = peCorre(u + .5), quique = -Math.cos((u - .12) * 4 * Math.PI), lado = Math.sin((u - .05) * 2 * Math.PI);
    l.push({ t: +(de + i * passada / 10).toFixed(2), nome: nomes[i], ...pose(quique, lado), hip: [0, h + .5 * quique, 0], fr: [-abre, yr, zr], fl: [abre, yl, zl], ease: i ? 'linear' : 'out' });
  }
  return l;
}
// O disparo de um feixe: sai da pose de carga, estica no tick 2, dá o tranco pra trás e segura até a marca "soltar" (o
// servidor manda soltar quando o feixe acaba, em qualquer tick), daí baixa os braços.
function dispara(carga, golpe, segura, { nome, meio, forca = .8, passo = 2.5, baixa = {}, nomeSegura = 'Segura o feixe' }) {
  return [{ t: 0, ...carga }, ...(meio ? [{ t: 1, ...meio, ease: 'in' }] : []), { t: 2, nome, ...golpe, xr: 1.2, xl: 1.2, ease: meio ? 'linear' : 'in' },
    { t: 5, ...golpe, hip: [golpe.hip[0], golpe.hip[1] - .2, golpe.hip[2] - .9], lean: golpe.lean - 3, ease: 'out' }, { t: 9, ...golpe, ease: 'inout' },
    ...treme(golpe, 9, segura, { passo, forca, nome: nomeSegura }),
    { t: segura + 6, nome: 'Baixa os braços', ...BASE, hip: [0, 10.4, 0], fr: golpe.fr.map((x, i) => i === 2 ? x * .5 : x * .9), fl: golpe.fl.map((x, i) => i === 2 ? x * .5 : x * .9), cy: -4, lean: 10, ra: [14, -48], la: [-14, -48], hp: -4, ease: 'inout', ...baixa }, { t: segura + 14, ...FIM }];
}
const fimDe = c => c.k[c.k.length - 1].t;
// Emenda clipes pra folha: [clipe, tick em que o servidor manda, até que tick segura na marca "soltar"].
function junta(partes) {
  const r = [];
  partes.forEach(([c, em, solta], i) => {
    const prox = partes[i + 1]?.[1] ?? 1e9, pula = c.soltar != null && solta != null ? solta - em - c.soltar : 0;
    if (i) while (r.length && r[r.length - 1].t >= em) r.pop();
    c.k.forEach((k, j) => {
      const s = k.t > (c.soltar ?? 1e9), t = +(k.t + em + (s ? pula : 0)).toFixed(2); if (t >= prox) return;
      if (pula < 0 && !s && k.t > c.soltar + pula) return; // soltou antes da marca: o jogo pula o resto da espera
      r.push(j ? { ...k, t } : { ease: 'linear', ...k, t: i ? t + .01 : t });
    });
    if (pula > 0 && prox > solta) { const m = [...c.k].reverse().find(k => k.t <= c.soltar); r.push({ ...m, nome: undefined, t: solta, ease: 'linear' }); r.sort((a, b) => a.t - b.t); }
  });
  return r;
}
// Uma técnica da folha. bate = [[tick, nome]] do dano; mais = outros momentos.
const tecnica = (alma, id, nome, tecla, partes, bate, mais = []) => {
  const chaves = junta(partes);
  return { id: alma + '.' + id, nome, tecla, chaves, fim: chaves[chaves.length - 1].t, marcas: [...bate.map(([t, n]) => ({ t, n, hit: 1 })), ...mais.map(([t, n]) => ({ t, n }))].sort((a, b) => a.t - b.t) };
};
// Cola uma sequência mais tarde na mesma linha do tempo, sem a primeira chave (que repete a pose de antes).
const depois = (k, em, pula = 1) => k.slice(pula).map(o => ({ ...o, t: +(o.t + em).toFixed(2) }));
// Grava cada clipe do jogo. k = chaves; livre, soltar, segura, mira e reto como no grava do exportar.js.
const exporta = C => grava => { for (const n in C) { const { k, ...o } = C[n]; grava(n, k, fimDe(C[n]), { enxuga: true, ...o }); } };
const api = { B, PARADO, FIM, BASE, PASSO, CINTURA, maos, pega, armado, E, D, treme, corrida, dispara, junta, depois, tecnica, fimDe, exporta };
if (typeof module !== 'undefined') module.exports = api; else root.Comum = api;
})(typeof window !== 'undefined' ? window : globalThis);
