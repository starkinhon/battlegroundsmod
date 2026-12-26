// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Boneco do Minecraft com pé plantado. Unidades: px do modelo (16 = 1 bloco), y pra cima, frente = +z, direita dele = -x.
// Pose por alvos: o quadril e os PÉS têm lugar no mundo, a perna é que se vira pra ligar os dois. Por isso o pé que
// apoia não escorrega. Braço e lâmina têm direção (yaw + = pra direita dele, pitch + = pra cima), contada a partir do peito.
(function (root) {
const T = root.THREE || require('three'), D = Math.PI / 180, V = (x, y, z) => new T.Vector3(x, y, z);
const qE = (x, y, z, o) => new T.Quaternion().setFromEuler(new T.Euler(x * D, y * D, z * D, o || 'YXZ'));
const dir = (y, p) => V(-Math.sin(y * D) * Math.cos(p * D), Math.sin(p * D), Math.cos(y * D) * Math.cos(p * D));
const EASE = { linear: u => u, in: u => Math.pow(u, 1.8), out: u => 1 - Math.pow(1 - u, 3), inout: u => u * u * (3 - 2 * u) };
// quem puxa e quem segue, em ticks: quadril e peito saem antes, a mão esquerda chega depois. Braço e lâmina no tempo exato.
const LAG = { hip: -0.5, yaw: -0.3, cy: -0.5, lean: -0.3, tilt: -0.3, ra: 0, re: 0, rr: 0, rp: 0, la: 0, le: 0, lr: 0, lp: 0, hp: -0.6, fr: 0, fl: 0 };
const BASE = { hip: [0, 12, 0], yaw: 0, cy: 0, lean: 0, tilt: 0, ra: [0, -86], re: 0, rr: 0, rp: 25, la: [0, -86], le: 0, lr: 0, lp: 25, hp: 0, fr: [-2.2, 0, 0], fl: [2.2, 0, 0], face: 0 };
function fill(keys) { let p = BASE; return keys.map(k => p = { ...p, ease: 'inout', nome: undefined, foto: undefined, ...k }); }
const mix = (a, b, u) => Array.isArray(a) ? a.map((x, i) => x + (b[i] - x) * u) : a + (b - a) * u;
function chan(ks, c, t) {
  t = Math.max(ks[0].t, Math.min(ks[ks.length - 1].t, t - (LAG[c] || 0)));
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
  out.head = M(at(0, 12, 0), qE(p.hp, chest + 57.3 * Math.sin((face - chest) * D), 0));
  const limb = (top, d, fwd) => { const y = d.clone().negate().normalize(), x = V().crossVectors(y, fwd).normalize(), z = V().crossVectors(x, y); return M(top, new T.Quaternion().setFromRotationMatrix(new T.Matrix4().makeBasis(x, y, z))); };
  for (const [n, f, s] of [['legR', F.r, -1], ['legL', F.l, 1]]) {
    const j = J(s), d0 = j.distanceTo(f), bend = Math.max(0, Math.min(1, (12 - d0) / 4)), fw = V(0, 0, 1).applyQuaternion(HY);
    const knee = j.clone().addScaledVector(fw, 2.4 * bend), up = knee.clone().sub(f).normalize();
    let top = f.clone().addScaledVector(up, 12), d = up.clone().negate();
    // pé no ar perto demais do quadril: o bloco não encolhe, então desce até ficar preso no quadril e, se passar do chão, abre
    const g = top.clone().sub(j), gl = g.length(), MAX = f.y < .05 ? 5.5 : 3.4;
    if (gl > MAX) { top.addScaledVector(g, -(gl - MAX) / gl); if (top.y + d.y * 12 < 0 && top.y < 12) { const h = V(d.x, 0, d.z); if (h.length() < .15) h.copy(fw).multiplyScalar(-1); h.normalize(); const y = -top.y / 12; d = h.multiplyScalar(Math.sqrt(1 - y * y)).setY(y); } f.copy(top).addScaledVector(d, 12); }
    out[n] = limb(top, d, fw); out[n].foot = f; out[n].hip = j; out[n].gap = out[n].pos.distanceTo(j);
    out[n].knee = j.clone().lerp(f, .5).addScaledVector(fw, 5 * bend);
  }
  for (const [n, a, e, s, giro] of [['armR', p.ra, p.re, -1, p.rr], ['armL', p.la, p.le, 1, p.lr]]) {
    const sh = at(s * 5, 10, 0), d = dir(...a).applyQuaternion(Y);
    // ombro que vira cotovelo: o topo do bloco desce e recua um pouco quando o braço dobra
    const top = sh.clone().add(V(0, -1.6, -1.8).applyQuaternion(Y).multiplyScalar(e));
    out[n] = M(top, Y.clone().multiply(qE(-(90 + a[1]), -a[0], 0)).multiply(qE(0, s * giro, 0))); out[n].sh = sh; out[n].hand = top.clone().addScaledVector(d, 10); out[n].elbow = top.clone().addScaledVector(d, 4.5);
  }
  // adagas na pegada de espada normal: a lâmina sai pela frente do punho, com a curva subindo.
  // rr/lr = giro do braço, com a lâmina deitada no sentido do golpe: 0 corta pra baixo, 90 pra dentro, -90 pra fora, 180 pra cima.
  // rp/lp = pulso: 0 lâmina em ângulo reto com o braço, 90 esticada na linha do braço.
  for (const [n, a, s, w] of [['dagR', out.armR, 1, p.rp], ['dagL', out.armL, -1, p.lp]]) {
    const o = out[n] = M(V(-.5 * s, -9.05, .3).applyQuaternion(a.q).add(a.pos), a.q.clone().multiply(qE(90 + w, 0, 0)).multiply(qE(0, 90 * s, 0)));
    const at2 = (x, y) => V(x, y, 0).applyQuaternion(o.q).add(o.pos);
    o.base = at2(0, 3); o.meio = at2(-.4 * s, 10); o.tip = at2(4 * s, 19.5); o.fio = V(-s, 0, 0).applyQuaternion(o.q);
  }
  return out;
}
const api = { fill, solve, chan, dir }; if (typeof module !== 'undefined') module.exports = api; else root.Boneco = api;
})(typeof window !== 'undefined' ? window : globalThis);
