// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Desenho: boneco com a textura do jogo, lâmina do mod, juntas coloridas, alvo de treino, rastro e poeira.
(function (root) {
const T = THREE, S = .9375 / 16;
function caixa(x, y, z, w, h, d, u, v, g, mat) { // caixa do ModelPart virada pra y pra cima e frente +z
  const P = [], U = [], N = [], I = [], x0 = x - g, x1 = x + w + g, y0 = y - g, y1 = y + h + g, z0 = z - g, z1 = z + d + g;
  const q = (c, a, b, e, f, n) => { const k = P.length / 3; c.forEach(o => { P.push(o[0], -o[1], -o[2]); N.push(n[0], -n[1], -n[2]); }); [[a, b], [e, b], [e, f], [a, f]].forEach(o => U.push(o[0] / 64, 1 - o[1] / 64)); I.push(k, k + 1, k + 2, k, k + 2, k + 3); };
  q([[x0, y0, z0], [x1, y0, z0], [x1, y1, z0], [x0, y1, z0]], u + d, v + d, u + d + w, v + d + h, [0, 0, -1]);
  q([[x1, y0, z1], [x0, y0, z1], [x0, y1, z1], [x1, y1, z1]], u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h, [0, 0, 1]);
  q([[x0, y0, z1], [x0, y0, z0], [x0, y1, z0], [x0, y1, z1]], u, v + d, u + d, v + d + h, [-1, 0, 0]);
  q([[x1, y0, z0], [x1, y0, z1], [x1, y1, z1], [x1, y1, z0]], u + d + w, v + d, u + 2 * d + w, v + d + h, [1, 0, 0]);
  q([[x0, y0, z1], [x1, y0, z1], [x1, y0, z0], [x0, y0, z0]], u + d, v, u + d + w, v + d, [0, -1, 0]);
  q([[x0, y1, z0], [x1, y1, z0], [x1, y1, z1], [x0, y1, z1]], u + d + w, v + d, u + d + 2 * w, v, [0, 1, 0]);
  const G = new T.BufferGeometry(); G.setAttribute('position', new T.Float32BufferAttribute(P, 3)); G.setAttribute('uv', new T.Float32BufferAttribute(U, 2)); G.setAttribute('normal', new T.Float32BufferAttribute(N, 3)); G.setIndex(I);
  const m = new T.Mesh(G, mat); m.castShadow = m.receiveShadow = true; return m;
}
const slim = w => ({ head: [[-4, -8, -4, 8, 8, 8, 0, 0], [-4, -8, -4, 8, 8, 8, 32, 0]], body: [[-4, 0, -2, 8, 12, 4, 16, 16], [-4, 0, -2, 8, 12, 4, 16, 32]],
  armR: [[1 - w, -2, -2, w, 12, 4, 40, 16], [1 - w, -2, -2, w, 12, 4, 40, 32]], armL: [[-1, -2, -2, w, 12, 4, 32, 48], [-1, -2, -2, w, 12, 4, 48, 48]],
  legR: [[-2, 0, -2, 4, 12, 4, 0, 16], [-2, 0, -2, 4, 12, 4, 0, 32]], legL: [[-2, 0, -2, 4, 12, 4, 16, 48], [-2, 0, -2, 4, 12, 4, 0, 48]] });
function boneco(mat, w, capas) { const g = new T.Group(), D = slim(w), P = {}; for (const k in D) { P[k] = new T.Group(); D[k].slice(0, capas ? 2 : 1).forEach((a, i) => P[k].add(caixa(...a, i ? (k === 'head' ? .5 : .25) : 0, mat))); g.add(P[k]); }
  return { g, P, pose(s) { for (const k in P) { P[k].position.copy(s[k].pos); P[k].quaternion.copy(s[k].q); } } }; }
function lamina(data, tex) { const n = data.length / 8, P = [], U = [], N = []; for (let i = 0; i < n; i++) { const o = i * 8; P.push(data[o] * 16 / .9375 + 3, data[o + 1] * 17, data[o + 2] * 17); U.push(data[o + 3], data[o + 4]); N.push(data[o + 5], data[o + 6], data[o + 7]); }
  const G = new T.BufferGeometry(); G.setAttribute('position', new T.Float32BufferAttribute(P, 3)); G.setAttribute('uv', new T.Float32BufferAttribute(U, 2)); G.setAttribute('normal', new T.Float32BufferAttribute(N, 3)); const m = new T.Mesh(G, new T.MeshLambertMaterial({ map: tex, side: T.DoubleSide, alphaTest: .3 })); m.castShadow = true; return m; }
const COR = { E: 0x2f8cff, D: 0xff8a1f, C: 0xffffff, A: 0xff4fb0 };
function juntas() { const g = new T.Group(), pts = [], lin = []; const geo = new T.SphereGeometry(.95, 14, 10);
  const add = c => { const a = new T.Mesh(geo, new T.MeshBasicMaterial({ color: 0x14181c, depthTest: false })), b = new T.Mesh(geo, new T.MeshBasicMaterial({ color: c, depthTest: false })); a.scale.setScalar(1.35); a.renderOrder = 21; b.renderOrder = 22; g.add(a, b); pts.push([a, b]); };
  const cols = [COR.C, COR.C, COR.C, COR.D, COR.D, COR.D, COR.E, COR.E, COR.E, COR.D, COR.D, COR.D, COR.E, COR.E, COR.E, COR.A, COR.A, COR.A]; cols.forEach(add);
  const L = [[0, 1, COR.C], [1, 2, COR.C], [1, 3, COR.D], [3, 4, COR.D], [4, 5, COR.D], [1, 6, COR.E], [6, 7, COR.E], [7, 8, COR.E], [2, 9, COR.D], [9, 10, COR.D], [10, 11, COR.D], [2, 12, COR.E], [12, 13, COR.E], [13, 14, COR.E], [15, 16, COR.A], [16, 17, COR.A]];
  const cyl = new T.CylinderGeometry(.32, .32, 1, 6); L.forEach(l => { const m = new T.Mesh(cyl, new T.MeshBasicMaterial({ color: l[2], depthTest: false })); m.renderOrder = 20; g.add(m); lin.push(m); });
  return { g, pose(s) { const hc = new T.Vector3(0, 4, 0).applyQuaternion(s.head.q).add(s.head.pos), P = [hc, s.body.pos, s.H, s.armR.sh, s.armR.elbow, s.armR.hand, s.armL.sh, s.armL.elbow, s.armL.hand, s.legR.hip, s.legR.knee, s.legR.foot, s.legL.hip, s.legL.knee, s.legL.foot, s.blade.pos, s.base, s.tip];
    P.forEach((p, i) => pts[i].forEach(m => m.position.copy(p))); L.forEach((l, i) => { const a = P[l[0]], b = P[l[1]], d = b.clone().sub(a), m = lin[i]; m.position.copy(a).addScaledVector(d, .5); m.scale.set(1, Math.max(.01, d.length()), 1); m.quaternion.setFromUnitVectors(new T.Vector3(0, 1, 0), d.normalize()); }); } }; }
const tex = img => { const t = new T.Texture(img); t.magFilter = t.minFilter = T.NearestFilter; t.generateMipmaps = false; t.colorSpace = T.SRGBColorSpace; t.needsUpdate = true; return t; };
root.Cena = { S, boneco, lamina, juntas, tex };
})(window);
