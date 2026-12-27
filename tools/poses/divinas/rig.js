// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Boneco do Minecraft com pé plantado. Unidades: px do modelo (16 = 1 bloco), y pra cima, frente = +z, direita dele = -x.
// Pose por alvos: o quadril e os PÉS têm lugar no mundo, a perna é que se vira pra ligar os dois. Por isso o pé que
// apoia não escorrega. Braço e lâmina têm direção (yaw + = pra direita dele, pitch + = pra cima), contada a partir do peito.
// Cabeça: hp olha pra baixo (+), hy vira pro lado além do alvo, hr deita no ombro.
(function (root) {
const T = root.THREE || require('three'), D = Math.PI / 180, V = (x, y, z) => new T.Vector3(x, y, z);
const qE = (x, y, z, o) => new T.Quaternion().setFromEuler(new T.Euler(x * D, y * D, z * D, o || 'YXZ'));
const dir = (y, p) => V(-Math.sin(y * D) * Math.cos(p * D), Math.sin(p * D), Math.cos(y * D) * Math.cos(p * D));
const EASE = { linear: u => u, in: u => Math.pow(u, 1.8), out: u => 1 - Math.pow(1 - u, 3), inout: u => u * u * (3 - 2 * u) };
// quem puxa e quem segue, em ticks: quadril e peito saem antes, a mão esquerda chega depois. Braço e lâmina no tempo exato.
const LAG = { hip: -0.5, yaw: -0.3, cy: -0.5, lean: -0.3, tilt: -0.3, ra: 0, re: 0, bl: 0, ed: 0, la: 0, le: 0, hp: -0.6, hy: -0.6, hr: -0.6, fr: 0, fl: 0, sr: 0, sl: 0, xr: 0, xl: 0, g2: 0, jo: 0 };
const BASE = { hip: [0, 12, 0], yaw: 0, cy: 0, lean: 0, tilt: 0, ra: [0, -86], re: 0, bl: [0, -40], ed: [0, -1, 0], la: [0, -86], le: 0, hp: 0, hy: 0, hr: 0, fr: [-2.2, 0, 0], fl: [2.2, 0, 0], sr: [0, 0, 0], sl: [0, 0, 0], xr: 1, xl: 1, g2: 0, jo: 0, face: 0 };
function fill(keys) { let p = BASE; return keys.map(k => p = { ...p, ease: 'inout', nome: undefined, ...k }); }
const mix = (a, b, u) => Array.isArray(a) ? a.map((x, i) => x + (b[i] - x) * u) : a + (b - a) * u;
function chan(ks, c, t) {
  // atrasoE: ticks que a mão esquerda chega depois da direita (0 nos gestos de duas mãos)
  const lag = c === 'la' || c === 'le' || c === 'sl' ? ks[0].atrasoE || 0 : LAG[c];
  t = Math.max(ks[0].t, Math.min(ks[ks.length - 1].t, t - lag));
  let i = 0; while (i < ks.length - 2 && ks[i + 1].t <= t) i++;
  const a = ks[i], b = ks[i + 1], u = EASE[b.ease](Math.max(0, Math.min(1, (t - a.t) / (b.t - a.t))));
  const v = mix(a[c], b[c], u);
  if (c === 'fr' || c === 'fl') { const d = Math.hypot(b[c][0] - a[c][0], b[c][2] - a[c][2]); if (a[c][1] < .1 && b[c][1] < .1 && d > .5) v[1] += Math.min(3, d * .35) * Math.sin(Math.PI * u); }
  return v;
}
function solve(ks, t) {
  const p = {}; for (const c in LAG) p[c] = chan(ks, c, t);
  const face = ks[0].face, chest = p.yaw + p.cy, R = qE(p.lean, chest, p.tilt), Y = qE(0, chest, 0), HY = qE(0, p.yaw + p.cy * .4, 0);
  const H = V(...p.hip), J = s => V(s * 1.9, 0, 0).applyQuaternion(HY).add(H), F = { r: V(...p.fr), l: V(...p.fl) };
  // se a perna não alcança o pé, o corpo todo desce até alcançar
  for (let n = 0; n < 6; n++) for (const [f, s] of [[F.r, -1], [F.l, 1]]) { const j = J(s), h = Math.hypot(j.x - f.x, j.z - f.z), m = Math.sqrt(Math.max(0, 144 - h * h)); if (j.y - f.y > m + .4) H.y -= j.y - f.y - m - .4; }
  const at = (x, y, z) => V(x, y, z).applyQuaternion(R).add(H), out = { p, H };
  const M = (pos, q) => ({ pos, q });
  out.body = M(at(0, 12, 0), R);
  out.head = M(at(0, 12, 0), qE(p.hp, chest + 57.3 * Math.sin((face - chest) * D) + p.hy, p.hr));
  const limb = (top, d, fwd) => { const y = d.clone().negate().normalize(), x = V().crossVectors(y, fwd).normalize(), z = V().crossVectors(x, y); return M(top, new T.Quaternion().setFromRotationMatrix(new T.Matrix4().makeBasis(x, y, z))); };
  for (const [n, f, s] of [['legR', F.r, -1], ['legL', F.l, 1]]) {
    const j = J(s), d0 = j.distanceTo(f), bend = Math.max(0, Math.min(1, (12 - d0) / 4)), fw = V(0, 0, 1).applyQuaternion(HY);
    const knee = j.clone().addScaledVector(fw, 2.4 * bend), up = knee.clone().sub(f).normalize();
    let top = f.clone().addScaledVector(up, 12), d = up.clone().negate();
    // pé no ar perto demais do quadril: o bloco não encolhe, então desce até ficar preso no quadril e, se passar do chão, abre
    const g = top.clone().sub(j), gl = g.length(), MAX = f.y < .05 ? 5.5 : 3.4;
    if (gl > MAX) { top.addScaledVector(g, -(gl - MAX) / gl); if (top.y + d.y * 12 < 0 && top.y < 12) { const h = V(d.x, 0, d.z); if (h.length() < .15) h.copy(fw).multiplyScalar(-1); h.normalize(); const y = -top.y / 12; d = h.multiplyScalar(Math.sqrt(1 - y * y)).setY(y); } f.copy(top).addScaledVector(d, 12); }
    // jo (0 a 1) = de joelhos, sentado nos calcanhares: a perna deita no chão, com o joelho na frente do quadril
    if (p.jo > 0) { top.lerp(V(j.x, 2.1, j.z).addScaledVector(fw, 4.6), p.jo); d.lerp(fw.clone().negate(), p.jo).normalize(); const baixo = 2 - 2 * Math.abs(d.y), y = -(top.y - baixo) / 12; if (d.y < y) { const h = V(d.x, 0, d.z).normalize(); d = h.multiplyScalar(Math.sqrt(1 - y * y)).setY(y); } f.copy(top).addScaledVector(d, 12); }
    out[n] = limb(top, d, p.jo > 0 ? fw.clone().setY(-p.jo) : fw); out[n].foot = f; out[n].hip = j; out[n].gap = out[n].pos.distanceTo(j) * (1 - p.jo); // de joelhos a folga é de propósito
    out[n].knee = j.clone().lerp(f, .5).addScaledVector(fw, 5 * bend);
  }
  const bx = dir(...p.bl).applyQuaternion(Y);
  for (const [n, a, e, s, o, x] of [['armR', p.ra, p.re, -1, p.sr, p.xr], ['armL', p.la, p.le, 1, p.sl, p.xl]]) {
    const sh = at(s * 5 + o[0], 10 + o[1], o[2]);
    // ombro que vira cotovelo: o topo do bloco desce e recua um pouco quando o braço dobra
    const top = sh.clone().add(V(0, -1.6, -1.8).applyQuaternion(Y).multiplyScalar(e));
    let A = a, X = x;
    // g2 = segunda mão no cabo (0 a 1): o braço esquerdo aponta pro cabo, logo atrás da direita, e estica o que faltar
    if (s > 0 && p.g2 > 0) { const v = out.armR.hand.clone().addScaledVector(bx, -3).sub(top), l = v.length(); v.applyQuaternion(Y.clone().invert()); const w = [Math.atan2(-v.x, v.z) / D, Math.asin(v.y / l) / D]; A = a.map((q, i) => q + (w[i] - q) * p.g2); X = x + (Math.max(.85, Math.min(1.2, l / 10)) - x) * p.g2; }
    const d = dir(...A).applyQuaternion(Y);
    out[n] = M(top, Y.clone().multiply(qE(-(90 + A[1]), -A[0], 0))); out[n].sh = sh; out[n].x = X; out[n].hand = top.clone().addScaledVector(d, 10); out[n].elbow = top.clone().addScaledVector(d, 4.5);
  }
  const ed = V(...p.ed).applyQuaternion(Y); let by = ed.negate(); by.addScaledVector(bx, -by.dot(bx)); if (by.lengthSq() < 1e-3) by = V(0, 1, 0); by.normalize();
  out.blade = M(out.armR.hand.clone().addScaledVector(dir(...p.ra).applyQuaternion(Y), -.6), new T.Quaternion().setFromRotationMatrix(new T.Matrix4().makeBasis(bx, by, V().crossVectors(bx, by))));
  out.tip = out.blade.pos.clone().addScaledVector(bx, 13.5); out.base = out.blade.pos.clone().addScaledVector(bx, 5);
  return out;
}
const api = { fill, solve, chan, dir }; if (typeof module !== 'undefined') module.exports = api; else root.Boneco = api;
})(typeof window !== 'undefined' ? window : globalThis);
