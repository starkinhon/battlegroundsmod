// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Voo da Cravada, usado pelo bake_b.js: junta o caminho balístico dele (ele, alvo) com o agarrão pelo braço, igual à prévia
// (forja/sukuna-cravada-folha): a cada tick, onde
// está o centro do alvo e pra onde ele e o Sukuna estão virados. Entre AGARRA e SOLTA o alvo fica preso pelo pulso na mão dele.
const T = require('three'), B = require('../poses/divinas/rig.js'), D = Math.PI / 180, S = .9375 / 16;
const C = require('../poses/divinas/cravada_corpo.js');
module.exports = (ele, alvo) => {
const AG = 17, SO = 30, V = (x, y, z) => new T.Vector3(x, y, z), rot = (ax, g) => new T.Quaternion().setFromAxisAngle(V(...ax), g * D), Y = g => rot([0, 1, 0], g), X = g => rot([1, 0, 0], g);
const EA = { l: u => u, o: u => 1 - (1 - u) ** 2, i: u => u * u, s: u => u * u * (3 - 2 * u) };
// curva passando pelos pontos [tick, valor], sem voltar entre eles
const curva = L => t => { if (t <= L[0][0]) return L[0][1]; const n = L.length - 1; if (t >= L[n][0]) return L[n][1]; let i = 0; while (L[i + 1][0] <= t) i++; const s = j => (L[j + 1][1] - L[j][1]) / (L[j + 1][0] - L[j][0]), m = j => { if (j <= 0 || j >= n) return 0; const a = s(j - 1), b = s(j); return a * b <= 0 ? 0 : 2 * a * b / (a + b); }, d = L[i + 1][0] - L[i][0], u = (t - L[i][0]) / d, q = u * u, c = q * u; return (2 * c - 3 * q + 1) * L[i][1] + (c - 2 * q + u) * d * m(i) + (3 * q - 2 * c) * L[i + 1][1] + (c - q) * d * m(i + 1); };
// alvo: H = pra que lado a cabeça dele aponta, TH = tombo (0 em pé, 90 de barriga pra cima)
const H = curva([[14, 0], [17, 75], [19, 62], [22, 185], [26.4, 360], [36, 360], [46.5, 590], [97, 590], [113, 720]]);
const TH = curva([[1, 0], [2, 15], [17, 70], [19, 50], [22, 72], [26, 92], [28, 185], [30, 322], [35.4, 440], [36, 452], [39.5, 424], [46, 456], [47.5, 450], [97, 450], [113, 720]]);
const alvoQ = t => Y(H(t)).multiply(X(TH(t))).multiply(Y(180));
// Sukuna: vira com o alvo, deitando pra trás de contrapeso; depois de soltar dá um mortal e abre a perna
const YW = curva([[14, 0], [17, -50], [19, -92], [22, 14], [24.5, 140], [26.4, 290], [27.6, 360]]), PI = curva([[14, 0], [17, 6], [19, 14], [22, -20], [25, -14], [28, -12], [30, 40], [31, 62], [41, 352], [43, 360]]);
const eleQ = t => Y(YW(t)).multiply(X(PI(t)));
// o braço dele puxa meio tick na frente do corpo do alvo
const puxa = t => { const a = Math.min(SO, t + .5); return V(0, -1, 0).applyQuaternion(alvoQ(a)); };
const corpo = B.fill(C.GIRO), chaves = [];
for (let t = AG; t <= SO; t += .5) { const p = B.solve(corpo, t).p, nome = (C.GIRO.find(k => k.t === t) || {}).nome; const l = puxa(t).applyQuaternion(eleQ(t).invert());
  const ch = p.yaw + p.cy; l.applyQuaternion(Y(ch).invert()); let ang = [-Math.atan2(l.x, l.z) / D, Math.asin(Math.max(-1, Math.min(1, l.y))) / D];
  const k = { t, nome, ...p, ra: ang, re: 0, ease: 'linear' }; delete k.g2; delete k.bl; delete k.ed;
  // a esquerda fecha no mesmo pulso quando alcança
  const s = B.solve(B.fill([{ ...k, t: 0 }, { t: 1 }]), 0), d = s.armR.hand.clone().sub(s.armL.sh), L = d.length(), u = L < 15 ? (t < 20 ? Math.max(0, (t - 18.5) / 1.5) : 1) : 0;
  d.applyQuaternion(Y(ch).invert()); const w = [-Math.atan2(d.x, d.z) / D, Math.asin(d.y / L) / D]; k.la = p.la.map((q, i) => q + (w[i] - q) * u); k.xl = 1 + (Math.min(1.25, Math.max(.9, L / 10)) - 1) * u; k._L = u; chaves.push(k); }
for (let i = 1; i < chaves.length; i++) for (const c of ['ra', 'la']) { while (chaves[i][c][0] - chaves[i - 1][c][0] > 180) chaves[i][c][0] -= 360; while (chaves[i][c][0] - chaves[i - 1][c][0] < -180) chaves[i][c][0] += 360; }
const golpe = B.fill([...C.ANTES, ...chaves, ...C.DEPOIS]), apanha = B.fill(C.ALVO);
const no = (l, t) => { const i = Math.min(l.length - 1, Math.floor(t)), j = Math.min(l.length - 1, i + 1); return V(...l[i]).lerp(V(...l[j]), t - i); };
// o corpo gira em volta do meio (16 px acima dos pés)
const noMundo = (p, q, pe) => p.clone().sub(V(0, 16, 0)).applyQuaternion(q).add(V(0, 16, 0)).multiplyScalar(S).add(pe);
const PE = t => { const p = no(ele, t); const u = EA.s(Math.max(0, Math.min(1, (t - 40) / 8))); p.y = Math.max(0, p.y - .3 * u); if (t >= 48) p.y = 0; return p; };
const preso = t => { const s = B.solve(golpe, t), a = B.solve(apanha, t), m = noMundo(s.armR.hand.clone(), eleQ(t), PE(t)), w = a.armR.sh.clone().lerp(a.armR.hand, .86).sub(V(0, 16, 0)).applyQuaternion(alvoQ(t)).multiplyScalar(S); return m.sub(w); };
const S0 = preso(SO), S1 = preso(SO - .5), FIM = V(.45, .08, 27.92), BATE = V(0, .16, 24.99);
const centro = t => { if (t < 15) return no(alvo, t); if (t < AG) return no(alvo, t).lerp(preso(AG), EA.s((t - 15) / 2)); if (t <= SO) return preso(t);
  if (t < 36) { const u = (t - SO) / 6; return S0.clone().lerp(BATE, u).setY(S0.y + (BATE.y - S0.y) * (.86 * u + .14 * u * u)); }
  if (t < 48) { const u = (t - 36) / 12; return BATE.clone().lerp(FIM, 1 - (1 - u) ** 1.5).setY(.16 * (1 - u) + .08 * u + 4 * 1.25 * u * (1 - u)); } return FIM.clone(); };
const r = v => +v.toFixed(4), P = p => p.toArray().map(r), N = 127, tab = { ele: [], eleQ: [], alvo: [], alvoQ: [] }; for (let t = 0; t <= N; t++) { tab.ele.push(P(PE(t))); tab.eleQ.push(P(eleQ(t))); tab.alvo.push(P(centro(t))); tab.alvoQ.push(P(alvoQ(t).multiply(Y(180)))); }
for (const n of ['eleQ', 'alvoQ']) for (let i = 1; i <= N; i++) if (tab[n][i].reduce((a, v, k) => a + v * tab[n][i - 1][k], 0) < 0) tab[n][i] = tab[n][i].map(v => -v);
return { ...tab, giro: chaves.map(({ _L, ...k }) => JSON.parse(JSON.stringify(k, (n, v) => typeof v === 'number' ? r(v) : v))) };
};
