// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Grava o B do Gojo (prévia aprovada, gojo_surra.js): NODE_PATH=<pasta com three@0.160.0> node tools/poses/rush/exportar_gojo.js
// Sai daqui: os clipes gojo.surra*.json e o SurraLugares.java, com o lugar dos dois a cada meio tick, os golpes e as paradas de
// impacto. Servidor, animação, efeitos e câmera leem a mesma tabela: mudou a pose ou o tempo, exporta de novo e pronto.
const fs = require('fs'), path = require('path'), T = require('three'), L = require('./luta.js'), { BL, CH, CENAS } = require('./gojo_surra.js');
const G = 180 / Math.PI, RAIZ = path.join(__dirname, '../../..'), SAI = path.join(RAIZ, 'src/main/resources/assets/soulsbattlegrounds/animations');
const OSSO = { head: 'Head', body: 'Body', armR: 'Right Arm', armL: 'Left Arm', legR: 'Right Leg', legL: 'Left Leg' };
const PIVO = { head: [0, 0, 0], body: [0, 0, 0], armR: [-5, 2, 0], armL: [5, 2, 0], legR: [-1.9, 12, 0], legL: [1.9, 12, 0] };
const [perto, longe] = CENAS;
// quem apanhou fica no chão e levanta quando o atordoamento está acabando
const LEV = CH + 36, FIM_B = CH + 52;
const levanta = T0 => [{ t: T0 + LEV, ease: 'linear' },
  { t: T0 + LEV + 5, h: 5.4, gi: -396, lean: 30, hx: 0, hp: 14, kr: [-3, -4, 10], kl: [3, -5, 9], ra: [40, -60], la: [-46, -58], ease: 'inout' },
  { t: T0 + LEV + 10, h: 6.6, gi: -360, lean: 40, ar: 0, fr: [-3.4, 0, -4], fl: [3, 0, 4], ra: [16, -70], la: [-20, -40], hp: 16, ease: 'inout' },
  { t: T0 + FIM_B, h: 11.8, lean: 6, cy: -8, fr: [-2.4, 0, -1], fl: [2.4, 0, 1], ra: [12, -80], la: [-12, -80], hp: 0, ease: 'inout' }];
const pronta = c => { const m = L.monta({ ...c, B: [...c.B.filter(k => k.t < c.T0 + CH + 47), ...levanta(c.T0)] }), hs = c.golpes; return { ...c, ks: m.ks, miras: m.miras, em: t => m.em(t), hs }; };
const P = pronta(perto), F = pronta(longe);
// o lugar de cada um no mundo: os pés no chão, ou o corpo inteiro no alto quando sobe
const raiz = (ks, T0) => a => [L.canal(ks, 'p', a + T0)[1], Math.max(0, L.canal(ks, 'h', a + T0) - 12)];
const quadril = (ks, T0) => a => L.canal(ks, 'h', a + T0);
const PARADAS = P.golpes.map(g => [g.t - P.T0, g.hs]);
// tick de verdade (contado do 1o soco) -> tick da folha, com as paradas de impacto
const relogio = t => { let a = t; for (const [em, n] of PARADAS) { if (a <= em) break; a = Math.max(em, a - n); } return a; };
const real = a => a + PARADAS.filter(([em]) => em < a).reduce((s, [, n]) => s + n, 0);

// a: tick da folha contado do 1o soco. raiz(a) = [z, y] em px; vira = quem olha pra -z sai olhando pra frente
function grava(nome, c, q, vira, dura, quando, livre, r = raiz(c.ks[q], c.T0)) {
  const canais = {}, ant = {}, MEIA = new T.Quaternion(0, 1, 0, 0), ks = c.ks[q], outro = c.ks[q === 'A' ? 'B' : 'A'];
  for (let t = 0; t <= dura + 1e-6; t += .5) {
    const a = quando(t), f = a + c.T0, w = L.canal(outro, 'p', f), s = L.solve(ks, f, new T.Vector3(w[0], 0, w[1])), [z, y] = r(a), R = new T.Vector3(0, y, z), tempo = +(t / 20).toFixed(4);
    for (const n in OSSO) {
      const p = s[n].pos.clone().sub(R), g = s[n].q.clone(); if (vira) { p.applyQuaternion(MEIA); g.premultiply(MEIA); }
      // y pra cima e frente +z (folha) -> y pra baixo e frente -z (modelo do Minecraft)
      const e = new T.Euler().setFromQuaternion(new T.Quaternion(g.x, -g.y, -g.z, g.w), 'ZYX'); let v = [-e.x * G, -e.y * G, e.z * G];
      // o mesmo giro tem duas escritas: fica a mais perto da chave anterior
      const a0 = ant[n] || [0, 0, 0], junto = v => v.map((x, i) => x - 360 * Math.round((x - a0[i]) / 360)), dist = v => v.reduce((a, x, i) => a + Math.abs(x - a0[i]), 0);
      const c1 = junto(v), c2 = junto([v[0] + 180, 180 - v[1], v[2] + 180]); v = dist(c1) <= dist(c2) ? c1 : c2; ant[n] = v;
      const m = [p.x, 24 - p.y, -p.z], d = PIVO[n], por = (alvo, v, k) => (canais[n + ':' + alvo] ||= []).push({ timestamp: tempo, target: v.map(x => +x.toFixed(k)), interpolation: 'linear' });
      por('rotation', v, 2); por('position', [-(m[0] - d[0]), -(m[1] - d[1]), m[2] - d[2]], 3); por('scale', [1, s[n].x || 1, 1], 3);
    }
  }
  for (const k in canais) {
    if (k.endsWith('scale') && canais[k].every(c => c.target.every(x => x === 1))) { delete canais[k]; continue; }
    canais[k] = canais[k].filter((c, i, l) => !i || i === l.length - 1 || '' + c.target !== '' + l[i - 1].target || '' + c.target !== '' + l[i + 1].target);
  }
  const j = { length: +(dura / 20).toFixed(4), ...(livre != null && { livre: +(livre / 20).toFixed(4) }), corpoReto: true, animations: Object.entries(canais).map(([k, keyframes]) => ({ bone: OSSO[k.split(':')[0]], target: k.split(':')[1], keyframes })) };
  if (module.parent) return j; fs.writeFileSync(path.join(SAI, nome + '.json'), JSON.stringify(j)); console.log(nome, dura + ' ticks');
}
const SOLTA = CH + 24, APERTO_P = 7, APERTO_L = 8, PUXA = 18;
const DUR_A = Math.ceil(real(CH + 34)), DUR_B = Math.ceil(real(FIM_B));
const CLIPES = {
  'gojo.surra_perto': [P, 'A', 0, P.T0 - APERTO_P + 6, t => Math.min(0, t + APERTO_P - P.T0)],
  'gojo.surra_longe': [F, 'A', 0, F.T0 - APERTO_L + 6, t => Math.min(0, t + APERTO_L - F.T0)],
  'gojo.surra_puxado': [F, 'B', 1, F.T0 - PUXA + 6, t => Math.min(0, t + PUXA - F.T0)],
  'gojo.surra': [P, 'A', 0, DUR_A, relogio, real(SOLTA)],
  'gojo.surra_alvo': [P, 'B', 1, DUR_B, relogio, real(FIM_B - 4)],
};
// ---------- a tabela ----------
const n3 = x => +(x / BL).toFixed(3) + 'f', linha = (nome, v) => `    public static final float[] ${nome} = {${v.map(n3).join(', ')}};\n`.replace(/(.{1,150})(, )/g, '$1,\n            ');
const cada = (f, de, ate) => { const o = []; for (let a = de; a <= ate + 1e-6; a += .5) o.push(f(a)); return o; };
const FIM = CH + 24;
const MEM = { mr: 'armR', ml: 'armL', cr: 'legR', cl: 'legL' }, NR = 16, UP = P.golpes[10].t - P.T0, janela = i => i === 11 ? 4.4 : i === 10 ? 2.6 : 1.7;
const pv = (s, m) => { const o = s[MEM[m]]; return (o.hand || o.foot).clone(); }, ponta = (s, m) => pv(s, m).toArray();
// a bola do Azul fica um pouco à frente da mão aberta
const palma = s => { const h = s.armL.hand; return h.clone().add(h.clone().sub(s.armL.pos).normalize().multiplyScalar(.24 * BL)).toArray(); };
const rastro = (g, i) => { const o = [], w = janela(i); for (let j = 0; j < NR; j++) { const s = P.em(g.t + P.T0 - w + (w + .4) * j / (NR - 1)).A, a = pv(s, g.m), d = s[MEM[g.m]].pos.clone().sub(a).normalize(); o.push(...a.toArray().map(n3), ...d.toArray().map(x => f3(x))); } return '            {' + o.join(', ') + '}'; };
const f3 = x => +x.toFixed(3) + 'f';
function java() {
  const rA = raiz(P.ks.A, P.T0), rB = raiz(P.ks.B, P.T0), hA = quadril(P.ks.A, P.T0), hB = quadril(P.ks.B, P.T0), fA = raiz(F.ks.A, F.T0), fB = raiz(F.ks.B, F.T0);
  const soco = P.golpes.map(g => { const s = P.em(g.t), z = P.miras.find(z => Math.abs(z.t - g.t) < .01 && z.m === g.m), p = L.ponto(s.B, z.alvo, s.A.head.pos); return { ...g, t: g.t - P.T0, p }; });
  const f = x => +x.toFixed(3) + 'f';
  return `// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gojo;

// Made by tools/poses/rush/exportar_gojo.js from the approved preview's poses: never edited by hand, export again.
// Where the two of Gojo's B are, every half tick of the preview's clock, counted from the first punch. Blocks: z the way
// he hits, measured from the preview's zero; h the height of the hips over the ground.
public final class SurraLugares {
    // the kick, the tick he is free again, the end of the one who was beaten (getting up), all on the preview's clock
    public static final float CHUTE = ${f(CH)};
    public static final float SOLTA = ${f(SOLTA)};
    public static final float CAI = ${f(CH + 7.4)};
    public static final float LEVANTA = ${f(LEV)};
    public static final float FIM = ${f(FIM_B)};
    // the hits: when, how long the blow stops the clock, how hard (the preview's k), and where it lands (x, y, z)
    public static final float[] HORA = {${soco.map(g => f(g.t)).join(', ')}};
    public static final float[] PARADA = {${soco.map(g => f(g.hs)).join(', ')}};
    public static final float[] FORCA = {${soco.map(g => f(g.k)).join(', ')}};
    public static final float[][] ONDE = {${soco.map(g => '{' + [g.p.x, g.p.y, g.p.z].map(n3).join(', ') + '}').join(', ')}};
    // the one hitting and the one being hit, from the first punch to FIM
${linha('A_Z', cada(a => rA(a)[0], 0, FIM_B))}${linha('A_H', cada(hA, 0, FIM_B))}${linha('B_Z', cada(a => rB(a)[0], 0, FIM_B))}${linha('B_H', cada(hB, 0, FIM_B))}    // the way in: with a step (from the key to the punch) and with the Azul (from the key; the pull starts PUXA ticks in)
    public static final int PERTO = ${P.T0 - APERTO_P};
    public static final int LONGE = ${F.T0 - APERTO_L};
    public static final int PUXA = ${PUXA - APERTO_L};
${linha('PERTO_Z', cada(a => raiz(P.ks.A, P.T0)(a)[0], APERTO_P - P.T0, 0))}${linha('LONGE_A_Z', cada(a => fA(a)[0], APERTO_L - F.T0, 0))}${linha('LONGE_B_Z', cada(a => fB(a)[0], PUXA - F.T0, 0))}${linha('LONGE_B_H', cada(quadril(F.ks.B, F.T0), PUXA - F.T0, 0))}    // his hands and feet, for the effects (x, y, z after x, y, z): the open palm on the way in (every half tick from the key), the
    // fist of the uppercut from its wind up on (every half tick from LEVE_DE) and the foot of the kick (from PE_DE)
    public static final float LEVE_DE = ${f(UP - 3)};
    public static final float PE_DE = ${f(CH - 7)};
${linha('PALMA', cada(a => palma(F.em(a + F.T0).A), APERTO_L - F.T0, 0).flat())}${linha('LEVE', cada(a => ponta(P.em(a + P.T0).A, 'mr'), UP - 3, UP + 8).flat())}${linha('PE', cada(a => ponta(P.em(a + P.T0).A, soco[11].m), CH - 7, CH + 1).flat())}    // the path of each blow: ${NR} places from RASTRO_DE ticks before it to .4 after, the tip (x, y, z) and the way back to the joint (x, y, z)
    public static final int RASTRO_N = ${NR};
    public static final float[] RASTRO_DE = {${soco.map((g, i) => f(janela(i))).join(', ')}};
    public static final float[][] RASTRO = {
${soco.map((g, i) => rastro(g, i)).join(',\n').replace(/(.{1,150})(, )/g, '$1,\n            ')}};
    private SurraLugares() {
    }
}
`;
}
module.exports = { json: n => grava(n, ...CLIPES[n]), relogio, real, P, F };
if (!module.parent) { for (const n in CLIPES) grava(n, ...CLIPES[n]); fs.writeFileSync(path.join(RAIZ, 'src/main/java/com/starkinhon/battlegroundsmod/power/powers/gojo/SurraLugares.java'), java()); }
