// Sukuna's B (the old Shift+X), as in the 3D preview Stark approved (forja/sukuna-desmantelar, "Shift+X").
//   NODE_PATH=<pasta com three@0.160.0> node tools/sukuna/bake_b.js, depois tools/poses/divinas/exportar.js sukuna
// Ref: Stark's first video. He sprints, punches an uppercut on the run that throws the target up and forward, the punch
// carries him into a jump whose arc is solved to pass over the target's and catch it by the neck on the way down; he
// pulls it over his head and slams it into the ground, the throw kicks him up and gravity brings him down standing on
// it; the stomp spreads a web of cuts over the ground in three stages, then the whole web cuts the ground, which blows up.
// Everything is ballistic in blocks and ticks (gravity 0.08), the preview's own formulas (its SX block), so the server
// can replay it: this writes the flight only (power/powers/sukuna/BTrack.java: where Sukuna's feet and the target's centre
// are every tick from the punch on, in his frame: x to his left, y up, z ahead). The poses that go with it are in
// tools/poses/divinas/sukuna.js. Since 2026-12-26 cravada_voo.js puts the arm grab on top of that flight (he catches the
// wrist, spins with the body and hurls it; then a flip and the foot on the face), with how each body is turned per tick.
const fs = require('fs');
const path = require('path');
const javaOut = path.join(__dirname, '../../src/main/java/com/starkinhon/battlegroundsmod/power/powers/sukuna/BTrack.java');
class V {
  constructor(x = 0, y = 0, z = 0) { this.x = x; this.y = y; this.z = z; }
  clone() { return new V(this.x, this.y, this.z); }
  add(o) { this.x += o.x; this.y += o.y; this.z += o.z; return this; }
  sub(o) { this.x -= o.x; this.y -= o.y; this.z -= o.z; return this; }
  multiplyScalar(s) { this.x *= s; this.y *= s; this.z *= s; return this; }
  lerp(o, u) { this.x += (o.x - this.x) * u; this.y += (o.y - this.y) * u; this.z += (o.z - this.z) * u; return this; }
}
const ease = { out: u => 1 - Math.pow(1 - u, 3), snap: u => 1 - Math.pow(1 - u, 5), io: u => u < .5 ? 4 * u * u * u : 1 - Math.pow(-2 * u + 2, 3) / 2 };
const cl = (x, a, b) => Math.max(a, Math.min(b, x));
// ---- the preview's SX, line for line ----
const TZ = 8;
const S = { RUN0: 3, HIT: 10.5, G: 0.08 };
S.reach = TZ - 0.95;
S.JUMP = S.HIT + 0.2; S.LAUNCH = S.HIT + 0.8;
S.C0 = new V(0, 0.75, TZ); S.vT = new V(0, 1.6, 0.55);
S.tgtAt = t => { const s = t - S.LAUNCH; return S.C0.clone().add(S.vT.clone().multiplyScalar(s)).add(new V(0, -S.G * s * s / 2, 0)); };
const lead = 1.5; let T = 20; S.MEET = S.LAUNCH + S.vT.y / S.G + 2;
for (let k = 0; k < 12; k++) { S.Cm = S.tgtAt(S.MEET); S.Sm = S.Cm.clone().add(new V(0.55, 0.3, -0.8)); T = lead + Math.sqrt(lead * lead + 2 * S.Sm.y / S.G); S.MEET = S.JUMP + T; }
S.MEET = S.JUMP + T; S.Cm = S.tgtAt(S.MEET); S.Sm = S.Cm.clone().add(new V(0.55, 0.3, -0.8));
S.run = u => Math.pow(u, 1.25); S.v0 = S.reach * 1.25 / (S.JUMP - S.RUN0);
const tau = 1.5, E = 1 - Math.exp(-T / tau); S.A = (S.Sm.z - S.reach - S.v0 * tau * E) / (T - tau * E); S.tau = tau;
S.vS = new V(0, S.G * (T - lead), S.A);
const vTm = new V(S.vT.x, S.vT.y - S.G * (S.MEET - S.LAUNCH), S.vT.z), vSm = new V(0, S.vS.y - S.G * T, S.A + (S.v0 - S.A) * Math.exp(-T / tau));
S.vJ = vTm.add(vSm).multiplyScalar(0.5);
S.WIND = S.MEET + 3; S.REL = S.MEET + 4;
S.sukAt = t => {
  if (t < S.JUMP) return new V(0.55 * cl((t - S.RUN0) / (S.JUMP - S.RUN0), 0, 1), 0, S.reach * S.run(cl((t - S.RUN0) / (S.JUMP - S.RUN0), 0, 1)));
  if (t < S.MEET) { const s = t - S.JUMP; return new V(0.55, S.vS.y * s - S.G * s * s / 2, S.reach + S.A * s + (S.v0 - S.A) * S.tau * (1 - Math.exp(-s / S.tau))); }
  if (t < S.REL || !S.vS2) { const s = t - S.MEET; return S.Sm.clone().add(S.vJ.clone().multiplyScalar(s)).add(new V(0, -S.G * s * s / 2, 0)); }
  const s = t - S.REL; const p = S.P2.clone().add(S.vS2.clone().multiplyScalar(s)).add(new V(0, -S.G * s * s / 2, 0)); p.y = Math.max(S.landY || 0, p.y);
  if (s >= S.LAND - S.REL) { const k = ease.io(cl((t - S.LAND - 4) / 6, 0, 1)); p.x = S.LX; p.z = S.LZ; p.y = S.landY - 0.08 * k; }
  return p;
};
// the held body: from where it hangs at the catch, swung over his head at the wind-up, out in front at the release
const HOLD = [[0, new V(-0.55, -0.3, 0.8)], [2, new V(-0.55, -0.3, 0.8)], [3, new V(-0.55, 1.2, 0.2)], [4, new V(-0.55, 0.0, 1.6)]];
const heldOff = s => {
  for (let i = 1; i < HOLD.length; i++) {
    if (s <= HOLD[i][0]) { const u = ease.io(cl((s - HOLD[i - 1][0]) / (HOLD[i][0] - HOLD[i - 1][0]), 0, 1)); return HOLD[i - 1][1].clone().lerp(HOLD[i][1], u); }
  }
  return HOLD[HOLD.length - 1][1].clone();
};
// init(), with the release point from the slam pose
S.R0 = S.sukAt(S.REL - 1e-4).add(heldOff(4));
S.vR = new V(0, S.vJ.y - S.G * (S.REL - S.MEET) - 0.95, S.vJ.z * 0.4 + 0.05);
{ const a = S.G / 2, b = -S.vR.y, c = 0.16 - S.R0.y; const sI = (-b + Math.sqrt(b * b - 4 * a * c)) / (2 * a);
  S.IMPACT = S.REL + sI; S.IX = S.R0.x; S.IZ = S.R0.z + S.vR.z * sI; const vI = S.vR.y - S.G * sI; S.vB = -vI * 0.25; S.bT = 2 * S.vB / S.G; }
S.TZF = S.IZ + S.vR.z * 0.5 * (S.bT + 3); S.chest = new V(S.IX, 0.3, S.TZF + 0.35); S.landY = 0.3;
S.P2 = S.sukAt(S.REL - 1e-4); const vy2 = S.vJ.y - S.G * (S.REL - S.MEET) + 0.5;
const sL = (vy2 + Math.sqrt(vy2 * vy2 + 2 * S.G * (S.P2.y - S.landY))) / S.G;
S.vS2 = new V((S.chest.x - S.P2.x) / sL, vy2, (S.chest.z - 0.25 - S.P2.z) / sL); S.LAND = S.REL + sL; S.LX = S.chest.x; S.LZ = S.chest.z - 0.25;
const WEB = [0, 14, 28], BOOM = 42, CUT = 7;
S.tgtC = t => {
  if (t < S.LAUNCH) return new V(0, 0.75, TZ);
  if (t < S.MEET) return S.tgtAt(t);
  if (t < S.REL) { const s = t - S.MEET; const k = ease.out(cl(s / 2, 0, 1)); return S.tgtAt(t).lerp(S.sukAt(t).add(heldOff(s)), k); }
  if (t < S.IMPACT) { const s = t - S.REL; return S.R0.clone().add(S.vR.clone().multiplyScalar(s)).add(new V(0, -S.G * s * s / 2, 0)); }
  const s = t - S.IMPACT; let y = 0.16, z = S.IZ;
  if (s < S.bT) { y += S.vB * s - S.G * s * s / 2; z += S.vR.z * 0.5 * s; } else { const ss = s - S.bT; z += S.vR.z * 0.5 * S.bT + S.vR.z * 0.5 * 3 * (1 - Math.exp(-ss / 3)); }
  const st = t - S.LAND; if (st >= 0 && st < 6) y -= 0.07 * Math.sin(st / 6 * Math.PI);
  return new V(S.IX, y, z);
};
const H0 = S.HIT - 1, END = S.LAND + BOOM + CUT + 30;
// ---- the flight, every tick from the punch's first tick ----
const N = Math.ceil(END - H0);
const f = v => (+(+v.toFixed(3) || 0)).toString();
const crus = fn => Array.from({ length: N + 1 }, (_, k) => { const p = fn(H0 + k); return [p.x, p.y, p.z]; });
const voo = require('./cravada_voo.js')(crus(S.sukAt), crus(S.tgtC)), linhas = l => l.map(p => `{${p.map(f).join(', ')}}`);
fs.writeFileSync(path.join(__dirname, '../poses/divinas/cravada_giro.json'), JSON.stringify(voo.giro) + '\n');
const suk = linhas(voo.ele), tgt = linhas(voo.alvo);
const tick = t => Math.round(t - H0);
const giros = l => l.map(q => `{${q.map(v => (+v.toFixed(4) || 0) + 'f').join(', ')}}`).join(',\n            ');
const java = `package com.starkinhon.battlegroundsmod.power.powers.sukuna;

// Generated by tools/sukuna/bake_b.js from the B's 3D preview (forja/sukuna-desmantelar, "Shift+X"): do not edit by hand.
// Tick k counts from the punch's first tick (the sprint reaching the target). Positions in blocks, in Sukuna's frame at
// that moment: x to his left, y up, z ahead, from his feet when he set off (the target stood at z = ${TZ}).
public final class BTrack {
    public static final int LENGTH = ${N};
    // The uppercut lands; the target leaves the ground; he grabs its wrist; done spinning,
    // it goes over his shoulder; he lets go; it hits the
    // ground; he lands on it (the stomp: the first web); the second and third webs; the whole web cuts the ground; the ground
    // blows up.
    public static final int HIT = ${tick(S.HIT)}, LAUNCH = ${tick(S.LAUNCH)}, CATCH = 17, WIND = 26, RELEASE = 30, IMPACT = ${tick(S.IMPACT)},
            LAND = ${tick(S.LAND)}, WEB2 = ${tick(S.LAND + WEB[1])}, WEB3 = ${tick(S.LAND + WEB[2])}, BOOM = ${tick(S.LAND + BOOM)}, BURST = ${tick(S.LAND + BOOM + CUT)};
    // Where the target stood at the start, and where it comes to rest on its back (the web's centre).
    public static final double TARGET_Z = ${TZ}, CHEST_X = ${f(S.chest.x)}, CHEST_Z = ${f(S.chest.z)};
    // Sukuna's feet.
    public static final double[][] SUKUNA = {
            ${suk.join(',\n            ')}};
    // The target's centre (0.75 over its feet standing; 0.08 lying on its back).
    public static final double[][] TARGET = {
            ${tgt.join(',\n            ')}};
    // How each whole body is turned about its middle (quaternion x, y, z, w), from standing and facing as the move starts.
    public static final float[][] SUKUNA_TURN = {
            ${giros(voo.eleQ)}};
    public static final float[][] TARGET_TURN = {
            ${giros(voo.alvoQ)}};

    private BTrack() {
    }
}
`;
fs.writeFileSync(javaOut, java);
console.log('track', N, 'ticks; HIT', tick(S.HIT), 'IMPACT', tick(S.IMPACT), 'LAND', tick(S.LAND), 'BURST', tick(S.LAND + BOOM + CUT));
