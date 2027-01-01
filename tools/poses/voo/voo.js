// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Animações de voo novas. Este arquivo é a fonte: a prévia usa ele direto e o mod (client/FlightMotion) é o porte linha a linha.
// Unidades: px do modelo, y pra cima, frente = +z, direita dele = -x. Uma pose são 21 números (CAMPOS):
//   lean/cy/tilt tronco, ra/la braço [pra fora ou giro, pra cima] e re/le ombro recolhido, hp cabeça, kr/kl onde o pé fica a
//   partir do quadril [lado, altura, frente], gi/ro corpo inteiro (+ = deita pra frente / tomba), h sobe, xr/ys braço e pernas esticados.
(function (root) {
const T = root.THREE || require('three'), D = Math.PI / 180, V = (x, y, z) => new T.Vector3(x, y, z);
const qE = (x, y, z) => new T.Quaternion().setFromEuler(new T.Euler(x * D, y * D, z * D, 'YXZ'));
const CAMPOS = ['lean', 'cy', 'tilt', 'ra0', 'ra1', 're', 'la0', 'la1', 'le', 'hp', 'kr0', 'kr1', 'kr2', 'kl0', 'kl1', 'kl2', 'gi', 'ro', 'h', 'xr', 'ys'], N = CAMPOS.length;
const pose = o => { const d = { lean: 0, cy: 0, tilt: 0, ra: [20, -80], re: 0, la: [-20, -80], le: 0, hp: 0, kr: [-2, -12, 0], kl: [2, -12, 0], gi: 0, ro: 0, h: 0, xr: 1, ys: 1, ...o };
  return [d.lean, d.cy, d.tilt, ...d.ra, d.re, ...d.la, d.le, d.hp, ...d.kr, ...d.kl, d.gi, d.ro, d.h, d.xr, d.ys]; };
const espelha = p => { const q = p.slice(); q[1] = -p[1]; q[2] = -p[2]; q[3] = -p[6]; q[4] = p[7]; q[5] = p[8]; q[6] = -p[3]; q[7] = p[4]; q[8] = p[5]; q[10] = -p[13]; q[11] = p[14]; q[12] = p[15]; q[13] = -p[10]; q[14] = p[11]; q[15] = p[12]; q[17] = -p[17]; return q; };
const k = (t, ease, o) => ({ t, ease, p: Array.isArray(o) ? o : pose(o) });

// ---------- laços: tempos desiguais de propósito, nada de balanço de relógio ----------
const PAIRA = { lean: 4, cy: -7, ra: [44, -60], re: .15, la: [-38, -66], le: .1, hp: 3, kr: [-2.5, -9.4, 5], kl: [2.3, -11.5, -2.6] };
const CRUZEIRO = { lean: -8, cy: 9, ra: [96, -52], la: [-118, -60], re: 0, le: 0, kr: [-2.2, -11.8, -2], kl: [2.4, -8.8, 2.6] };
const LACOS = {
  paira: { fim: 3.8, ks: [k(0, '', PAIRA), k(1.5, '', { ...PAIRA, lean: 5.5, ra: [47, -55], la: [-42, -61], kr: [-2.6, -9.1, 5.6], kl: [2.4, -11.4, -3.2], h: .5 }), k(2.2, '', { ...PAIRA, lean: 5, ra: [48, -56], la: [-43, -60], kr: [-2.6, -9.4, 5.2], kl: [2.4, -11.3, -3.4], h: .4 })] },
  cruzeiro: { fim: 3.4, ks: [k(0, '', CRUZEIRO), k(1.1, '', { ...CRUZEIRO, cy: 6, ra: [100, -48], la: [-114, -64], kr: [-2.3, -11.7, -2.8], kl: [2.4, -9.3, 2], ro: 3 }), k(1.9, '', { ...CRUZEIRO, cy: 7, ra: [98, -50], la: [-120, -57], kr: [-2.3, -11.8, -1.6], kl: [2.4, -9, 2.9], ro: -2 })] },
  impulso: { fim: .9, ks: [k(0, '', { lean: -6, cy: 24, ra: [-4, 82], la: [-150, -66], le: .1, kr: [-1.7, -11.9, -1.4], kl: [1.9, -11.6, -2.8] }), k(.34, '', { lean: -7, cy: 25.5, ra: [-4, 83], la: [-148, -63], le: .1, kr: [-1.7, -11.9, -1.9], kl: [1.9, -11.6, -2.3] }), k(.52, '', { lean: -6.4, cy: 24.6, ra: [-4, 82.4], la: [-151, -65], le: .1, kr: [-1.7, -11.9, -1.2], kl: [1.9, -11.6, -2.9] })] },
  cansado: { fim: 2, ks: [k(0, '', { lean: 20, ra: [12, -84], la: [-12, -84], hp: 22, kr: [-2.2, -11.8, 1], kl: [2.2, -11.6, -1.6] }), k(.7, '', { lean: 14, ra: [16, -80], la: [-16, -80], re: .3, le: .3, hp: 14, kr: [-2.2, -11.7, 1.4], kl: [2.2, -11.6, -2], h: .6 })] },
};
// ---------- pra onde ele vai muda a pose do cruzeiro ----------
const curva = { lean: -4, cy: -14, tilt: -10, ra: [78, -14], la: [-26, -76], le: .5, kr: [-3, -11.4, -3], kl: [1.4, -8.2, 3.4] }; // pra direita dele: o braço de dentro abre e corta o ar
const DIRECAO = {
  direita: pose(curva), esquerda: espelha(pose(curva)),
  sobe: pose({ lean: -7, cy: 5, ra: [64, -72], la: [-64, -72], re: .2, le: .2, kr: [-2, -11.9, -1], kl: [2.3, -8.6, 3.6] }),
  baixa: pose({ lean: 7, cy: -6, ra: [58, -34], la: [-54, -40], re: .2, le: .1, hp: 14, kr: [-2.9, -9.6, 4.6], kl: [2.6, -11.5, -1.6], h: .6 }), // descendo em pé, pra pousar
  mergulha: pose({ lean: -5, cy: 0, ra: [140, -52], la: [-140, -52], kr: [-1.8, -11.8, -2.2], kl: [1.9, -11.5, -3.2] }),
};
// ---------- momentos: armam, seguram, estouram, assentam. ini/sai = quanto demora pra entrar e pra devolver pro laço ----------
const CLIPES = {
  decola: { fim: .78, ini: .04, sai: .34, ks: [
    k(0, 'out', { lean: 24, ra: [64, -36], la: [-64, -36], re: .5, le: .5, hp: -10, kr: [-2.6, -6.6, 4.4], kl: [2.6, -7.6, 2.6], h: -3.5 }),
    k(.09, 'linear', { lean: 27, ra: [70, -30], la: [-70, -30], re: .6, le: .6, hp: -14, kr: [-2.6, -6.2, 4.6], kl: [2.6, -7.2, 2.8], h: -4 }),
    k(.17, 'in', { lean: -11, ra: [26, -84], la: [-26, -84], hp: -24, kr: [-1.8, -12, -1.4], kl: [1.9, -11.9, -2.4], h: 2, ys: 1.12 }),
    k(.4, 'out', { lean: -13, cy: -4, ra: [34, -80], la: [-32, -82], hp: -26, kr: [-2, -11.6, 0], kl: [2, -11.9, -3.4], h: 2.4 }),
    k(.78, 'inout', PAIRA)] },
  arranca: { fim: .62, ini: .07, sai: .26, ks: [
    k(0, 'out', PAIRA),
    k(.12, 'out', { lean: 16, cy: -16, ra: [58, -4], re: .5, la: [-30, -14], le: .5, hp: -6, kr: [-2.6, -6.8, 4.4], kl: [2.5, -8.2, 1.6], gi: -12, h: -1.6 }),
    k(.17, 'linear', { lean: 18, cy: -18, ra: [62, 0], re: .6, la: [-32, -10], le: .6, hp: -6, kr: [-2.6, -6.5, 4.6], kl: [2.5, -7.9, 1.9], gi: -14, h: -1.9 }),
    k(.27, 'in', { lean: -14, cy: 12, ra: [140, -50], la: [-140, -54], kr: [-2, -11.9, -3.4], kl: [2, -11.5, -4.4], gi: 9, h: .6, ys: 1.1 }),
    k(.4, 'out', { lean: -12, cy: 11, ra: [128, -54], la: [-132, -58], kr: [-2, -11.8, -3], kl: [2.2, -11.1, -3.4], gi: 5 }),
    k(.62, 'inout', CRUZEIRO)] },
  impulso: { fim: .74, ini: .05, sai: .24, ks: [
    k(0, 'out', CRUZEIRO),
    k(.1, 'out', { lean: 30, cy: -38, ra: [44, -40], re: 1, la: [14, 14], le: .5, hp: -4, kr: [-2.6, -6.4, 4.8], kl: [2.6, -7.4, 3.2], gi: -24 }),
    k(.16, 'linear', { lean: 32, cy: -42, ra: [48, -42], re: 1, la: [18, 18], le: .5, hp: -4, kr: [-2.6, -6.1, 5], kl: [2.6, -7.1, 3.4], gi: -27 }),
    k(.21, 'in', { lean: -10, cy: 34, ra: [-4, 84], la: [-158, -48], kr: [-1.7, -12, -2.6], kl: [1.8, -11.8, -3.2], gi: 7, xr: 1.22, ys: 1.14 }),
    k(.28, 'out', { lean: -12, cy: 37, ra: [-4, 88], la: [-162, -44], kr: [-1.7, -12, -3.4], kl: [1.8, -11.7, -4], gi: 9, xr: 1.05, ys: 1.04 }),
    k(.46, 'out', { lean: -8, cy: 28, ra: [-4, 83], la: [-152, -60], le: .1, kr: [-1.7, -11.9, -2.2], kl: [1.9, -11.6, -3.2], gi: 2 }),
    k(.74, 'inout', { lean: -6, cy: 24, ra: [-4, 82], la: [-150, -66], le: .1, kr: [-1.7, -11.9, -1.4], kl: [1.9, -11.6, -2.8] })] },
  freia: { fim: 1, ini: .06, sai: .4, ks: [
    k(0, 'out', { lean: -6, ra: [90, -50], la: [-90, -50], kr: [-2.2, -11.6, 0], kl: [2.2, -11.4, 1] }),
    k(.16, 'out', { lean: 22, cy: -10, ra: [52, 12], la: [-46, 4], hp: 8, kr: [-3, -8.6, 8], kl: [2.8, -9.8, 6], gi: -30 }),
    k(.3, 'linear', { lean: 26, cy: -12, ra: [58, 18], la: [-52, 10], hp: 10, kr: [-3.2, -8.2, 8.4], kl: [3, -9.5, 6.6], gi: -35 }),
    k(.58, 'inout', { lean: 2, cy: -6, ra: [62, -36], la: [-56, -42], hp: 2, kr: [-2.6, -10.6, 2], kl: [2.5, -11.7, -3.6], gi: 7, h: -1 }),
    k(1, 'inout', PAIRA)] },
  vira: { fim: .5, ini: .07, sai: .22, ks: [
    k(0, 'out', { lean: 10, ra: [60, -40], la: [-60, -40], kr: [-2.4, -9, 4], kl: [2.4, -10, 1] }),
    k(.12, 'out', { lean: 34, cy: -26, ra: [-34, -26], re: .8, la: [34, -30], le: .8, hp: 2, kr: [-2.4, -5.8, 5], kl: [2.4, -6.6, 4.2], h: -1 }),
    k(.24, 'linear', { lean: 34, cy: 18, ra: [-34, -28], re: .8, la: [34, -26], le: .8, hp: 2, kr: [-2.4, -6, 4.8], kl: [2.4, -6.4, 4.4], h: -1 }),
    k(.33, 'in', { lean: -12, cy: 10, ra: [124, -46], la: [-130, -50], kr: [-2, -11.9, -3.2], kl: [2.1, -11.2, -3.8], gi: 6, ys: 1.08 }),
    k(.5, 'inout', CRUZEIRO)] },
  pousa: { fim: .62, ini: .05, sai: .22, ks: [
    k(0, 'out', { lean: 8, ra: [52, -40], la: [-48, -44], hp: 10, kr: [-3, -11, 2], kl: [2.8, -11.6, -2] }),
    k(.1, 'in', { lean: 30, cy: -12, ra: [66, -34], la: [-50, -58], hp: 4, kr: [-4.2, -7.6, 4.6], kl: [3.6, -7.6, -3.6], h: -4.4 }),
    k(.2, 'out', { lean: 34, cy: -14, ra: [70, -28], la: [-54, -54], hp: 2, kr: [-4.2, -7, 4.6], kl: [3.6, -7, -3.6], h: -5 }),
    k(.4, 'inout', { lean: 9, cy: -6, ra: [38, -66], la: [-32, -70], hp: 2, kr: [-3, -11, 2.4], kl: [2.8, -11, -2], h: -1 }),
    k(.62, 'inout', { ra: [6, -84], la: [-6, -84], kr: [-2, -12, 0], kl: [2, -12, 0] })] },
  // as mexidas paradas no ar (uma a cada 40 s, regra dele)
  espreguica: { fim: 2.4, ini: .2, sai: .5, ks: [k(0, 'inout', PAIRA), k(.45, 'inout', { lean: 12, ra: [-20, 10], re: .7, la: [20, 6], le: .7, hp: 10, kr: [-2.5, -9.8, 4], kl: [2.3, -11, -1] }), k(1, 'out', { lean: -14, ra: [14, 76], la: [-14, 80], hp: -20, kr: [-2, -11.9, -1.6], kl: [2, -11.8, -3], h: 1.4 }), k(1.7, 'linear', { lean: -17, ra: [18, 80], la: [-18, 84], hp: -23, kr: [-2, -11.9, -2], kl: [2, -11.8, -3.6], h: 1.8 }), k(2.4, 'inout', PAIRA)] },
  coca: { fim: 2, ini: .2, sai: .4, ks: [k(0, 'inout', PAIRA), k(.35, 'out', { ...PAIRA, cy: -3, ra: [34, 66], re: .6, hp: 8 }), k(.55, 'inout', { ...PAIRA, cy: -3, ra: [28, 72], re: .6, hp: 8 }), k(.72, 'inout', { ...PAIRA, cy: -3, ra: [35, 65], re: .6, hp: 9 }), k(.95, 'inout', { ...PAIRA, cy: -3, ra: [28, 72], re: .6, hp: 9 }), k(1.3, 'linear', { ...PAIRA, cy: -3, ra: [33, 67], re: .6, hp: 8 }), k(2, 'inout', PAIRA)] },
  soquinhos: { fim: 1.7, ini: .15, sai: .4, ks: [k(0, 'inout', PAIRA), k(.28, 'out', { lean: 10, cy: -24, ra: [-4, 2], re: 1, la: [-14, 8], le: .8, hp: 4, kr: [-2.6, -9.6, -3], kl: [2.5, -10.4, 3.4] }), k(.42, 'linear', { lean: 9, cy: 4, ra: [6, 0], re: 1, la: [10, 2], le: 1, hp: 4, kr: [-2.6, -9.6, -3], kl: [2.5, -10.4, 3.4] }), k(.49, 'in', { lean: 13, cy: -40, ra: [20, 4], re: 1, la: [-2, 6], le: 0, hp: 4, kr: [-2.6, -9.2, -4], kl: [2.5, -10.4, 4] }), k(.66, 'linear', { lean: 13, cy: -42, ra: [22, 4], re: 1, la: [-2, 5], le: 0, hp: 4, kr: [-2.6, -9.2, -4], kl: [2.5, -10.4, 4] }), k(.74, 'in', { lean: 15, cy: 40, ra: [2, 5], re: 0, la: [-24, 2], le: 1, hp: 4, kr: [-2.6, -10.6, 1], kl: [2.5, -9.4, -4] }), k(1.02, 'linear', { lean: 15, cy: 43, ra: [2, 4], re: 0, la: [-26, 2], le: 1, hp: 4, kr: [-2.6, -10.6, 1], kl: [2.5, -9.4, -4] }), k(1.7, 'inout', PAIRA)] },
};
const EASE = { linear: u => u, in: u => u * u, out: u => 1 - (1 - u) * (1 - u) * (1 - u), inout: u => u * u * (3 - 2 * u) };
function clipe(c, t) {
  const ks = c.ks; t = Math.max(0, Math.min(c.fim, t)); let i = 0; while (i < ks.length - 2 && ks[i + 1].t <= t) i++;
  const a = ks[i], b = ks[i + 1], u = EASE[b.ease](Math.max(0, Math.min(1, (t - a.t) / (b.t - a.t)))); return mix(a.p, b.p, u);
}
// laço: curva cúbica que passa pelas chaves sem parar em nenhuma e fecha sem emenda
function laco(c, t) {
  const ks = c.ks, n = ks.length; t = t % c.fim; let i = n - 1; while (i > 0 && ks[i].t > t) i--;
  const at = j => ks[((j % n) + n) % n], tm = j => at(j).t + Math.floor(j / n) * c.fim;
  const t0 = tm(i - 1), t1 = tm(i), t2 = tm(i + 1), t3 = tm(i + 2), d = t2 - t1, u = (t - t1) / d, q = u * u, w = q * u, o = new Array(N);
  for (let j = 0; j < N; j++) { const a = at(i - 1).p[j], b = at(i).p[j], e = at(i + 1).p[j], f = at(i + 2).p[j], m0 = (e - a) / (t2 - t0) * d, m1 = (f - b) / (t3 - t1) * d; o[j] = (2 * w - 3 * q + 1) * b + (w - 2 * q + u) * m0 + (3 * q - 2 * w) * e + (w - q) * m1; }
  return o;
}
function mix(a, b, u) { const o = new Array(N); for (let i = 0; i < N; i++) o[i] = a[i] + (b[i] - a[i]) * u; return o; }
const lim = (x, a, b) => Math.max(a, Math.min(b, x)), suave = (a, b, x) => { x = lim((x - a) / (b - a), 0, 1); return x * x * (3 - 2 * x); };
const volta = a => { a = (a + 180) % 360; return (a < 0 ? a + 360 : a) - 180; };

// ---------- o cérebro ----------
// Molas: cada parte persegue a pose do momento com peso próprio. O tronco vai primeiro, o braço chega depois, a perna por
// último e passa um pouco do ponto: é isso que dá a fluidez e o rastro do corpo nas curvas. [rapidez, amortecimento]
const MOLA = CAMPOS.map(c => /^k/.test(c) ? [15, .62] : /^ra|^la/.test(c) ? [19, .7] : /^re|^le/.test(c) ? [22, 1] : /^x|^y/.test(c) ? [60, 1] : c === 'gi' || c === 'ro' ? [26, .9] : [26, .85]);
const PASSO = 1 / 120, MEXIDAS = ['espreguica', 'coca', 'soquinhos'];
class Voo {
  constructor() { this.x = pose({ ra: [6, -84], la: [-6, -84] }); this.v = new Array(N).fill(0); this.t = 0; this.sobra = 0; this.deita = [0, 0]; this.gi = [0, 0]; this.ro = [0, 0]; this.yaw = [0, 0]; this.cl = null; this.ct = 0; this.peso = 0; this.boost = 0; this.curva = 0; this.sobe = 0; this.desce = 0; this.cruz = 0; this.cans = 0; this.ocio = 0; this.mex = 0; this.b0 = false; this.f0 = false; this.rumo = null; this.dura = 0; this.fora = 0; }
  toca(n) { this.cl = n; this.ct = 0; }
  // e: { voa, vx, vy, vz (blocos/s), yaw (graus, pra onde olha), boost, cruzeiro (b/s), cansado, cruzado, empe, chao }
  anda(dt, e) { dt = Math.min(dt, .1); const n = Math.ceil(dt / PASSO - 1e-6); for (let i = 0; i < n; i++) this.passo(dt / n, e); } // anda junto com o quadro: liso em qualquer FPS
  mola(s, alvo, w, z, dt) { s[1] += ((alvo - s[0]) * w * w - 2 * z * w * s[1]) * dt; s[0] += s[1] * dt; }
  passo(dt, e) {
    this.t += dt; const am = (v, a, kk) => v + (a - v) * (1 - Math.exp(-kk * dt));
    const vh = Math.hypot(e.vx, e.vz), v = Math.hypot(vh, e.vy), anda1 = e.voa && !e.empe ? suave(.1, .62, v / e.cruzeiro) : 0;
    // no impulso nunca levanta nem freia; e puxar pra cima no fim de um mergulho não é descer pra pousar
    const anda0 = e.boost && e.voa && !e.empe ? 1 : anda1, baixo = anda0 * suave(.5, .8, -e.vy / Math.max(v, .1)) * (1 - suave(30, 50, -(e.olha || 0))) * (e.boost ? 0 : 1);
    this.caindo = baixo > .1 ? (this.caindo || 0) + dt : 0;
    // descer reto sem olhar pra baixo é descer pra pousar: em pé, não de cabeça
    this.baixa = am(this.baixa || 0, this.caindo > .25 || this.deita[0] < .3 ? baixo : 0, 8);
    const anda = anda0 * (1 - suave(0, .3, this.baixa));
    if (e.voa && !this.f0) { this.yaw = [e.yaw, 0]; this.deita = [0, 0]; this.gi = [0, 0]; this.ro = [0, 0]; this.fora = 0; this.ocio = 0; this.toca('decola'); }
    if (!e.voa && this.f0 && e.chao) this.toca('pousa');
    this.f0 = e.voa; if (!e.voa) this.fora += dt;
    const bo = e.boost && e.voa; if (bo && !this.b0) this.toca('impulso'); this.b0 = bo;
    const livre = !this.cl || this.ct > CLIPES[this.cl].fim * .55;
    // o rumo: pra onde voa; quase reto pra cima ou pra baixo vale pra onde olha (o rumo ali não existe)
    const hz = suave(.12, .35, vh / Math.max(v, .1)) * suave(1, 3, v), rv = Math.atan2(e.vx, e.vz) / D, alvoY = anda > .01 ? e.yaw + volta(rv - e.yaw) * hz : e.yaw, err = volta(alvoY - this.yaw[0]);
    if ((livre || this.cl === 'freia') && this.deita[0] > .35 && Math.abs(err) > 105 && anda > .25) this.toca('vira');
    else if (livre && this.deita[0] < .3 && anda > .35 && hz > .5 && !bo) this.toca('arranca');
    else if (livre && this.deita[0] > .6 && anda1 < .12 && !e.boost && this.plano > .5 && e.voa) this.toca('freia');
    if (anda > .2) this.plano = am(this.plano || 0, hz, 8); // subindo reto não tem o que frear pra trás
    this.mola(this.yaw, this.yaw[0] + err, this.cl === 'vira' ? 13 : 11, .95, dt); this.yaw[0] = volta(this.yaw[0]);
    const arma = this.cl === 'arranca' && this.ct < .17; // enquanto arma, ainda não deitou
    this.mola(this.deita, arma ? 0 : anda, this.cl === 'freia' ? 12 : 10, .8, dt); this.boost = am(this.boost, bo && !(this.cl === 'impulso' && this.ct < .16) ? 1 : 0, bo ? 14 : 5);
    const dt1 = lim(this.deita[0], 0, 1.1), sub = v > .5 ? Math.asin(lim(e.vy / v, -1, 1)) / D * Math.min(1, dt1) : 0;
    // quanto o rumo está virando (graus/s), pra tombar e jogar as pernas pra fora
    // (a velocidade só muda a cada tick, então soma o quanto virou em vez de dividir pelo tempo do quadro)
    let dr = 0; if (vh > 3) { if (this.rumo !== null) dr = volta(rv - this.rumo); this.rumo = rv; } else this.rumo = null; if (Math.abs(dr) > 60) dr = 0;
    this.gira = am(this.gira || 0, 0, 7) + dr * 7;
    this.curva = am(this.curva, lim(this.gira / 240, -1, 1) * Math.min(1, dt1), 12);
    this.sobe = am(this.sobe, suave(25, 65, sub) * dt1, 6); this.desce = am(this.desce, suave(25, 65, -sub) * dt1, 6);
    this.cruz = am(this.cruz, e.cruzado ? 1 : 0, 5); this.cans = am(this.cans, e.cansado ? 1 : 0, 4);
    const A = 66 + 14 * this.boost + 6 * this.desce, giAlvo = 90 - this.sobS(sub, dt) - (90 - A) * Math.cos(this.sub * D), c1 = this.curva;
    this.mola(this.gi, giAlvo * dt1 + (1 - dt1) * lim(e.vy * .5, -6, 6) * -1, 13, .85, dt);
    this.mola(this.ro, -c1 * (46 + 20 * this.boost), 9, .75, dt);
    // a pose do momento
    let p = laco(LACOS.paira, this.t); if (this.cans > .001) p = mix(p, laco(LACOS.cansado, this.t), this.cans * (1 - Math.min(1, dt1)));
    if (dt1 > .001) {
      let c = laco(LACOS.cruzeiro, this.t);
      c = mix(c, DIRECAO.sobe, this.sobe); c = mix(c, DIRECAO.mergulha, this.desce);
      if (this.boost > .001) c = mix(c, laco(LACOS.impulso, this.t), this.boost);
      // no impulso o punho continua na frente: a curva só mexe no resto do corpo
      const cv = c1 > 0 ? DIRECAO.esquerda : DIRECAO.direita, ac = suave(.08, .7, Math.abs(c1)); for (let i = 0; i < N; i++) c[i] += (cv[i] - c[i]) * ac * (i >= 3 && i <= 8 ? 1 - this.boost : 1 - .5 * this.boost);
      p = mix(p, c, Math.min(1, dt1));
    }
    if (this.baixa > .001) p = mix(p, DIRECAO.baixa, this.baixa);
    // parado de verdade: uma mexida a cada 40 s
    const calmo = e.voa && dt1 < .05 && !this.cl && !e.cansado && !e.cruzado && !e.empe; this.ocio = calmo ? this.ocio + dt : 0;
    if (this.ocio > 40) { this.toca(MEXIDAS[this.mex++ % 3]); this.ocio = 0; }
    let forca = 1, solta = 1;
    if (this.cl) { const c = CLIPES[this.cl]; this.ct += dt; if (this.ct >= c.fim) this.cl = null; else { const a = suave(0, c.ini, this.ct) * (1 - suave(c.fim - c.sai, c.fim, this.ct)); p = mix(p, clipe(c, this.ct), a); solta = 1 - a; forca = 1 + 2.2 * a * (c.fim < 1.2 ? 1 : .2); } if (calmo === false && MEXIDAS.includes(this.cl) && dt1 > .1) this.cl = null; }
    this.dura = am(this.dura, forca, 30); this.cruzW = this.cruz * (1 - this.boost) * solta; this.parado = 1 - Math.min(1, dt1);
    // nos momentos a mola aperta: o estouro não pode chegar atrasado
    for (let i = 0; i < N; i++) { const w = i > 18 ? MOLA[i][0] : Math.min(70, MOLA[i][0] * this.dura), z = Math.min(1, MOLA[i][1] + .12 * (this.dura - 1)); this.v[i] += ((p[i] - this.x[i]) * w * w - 2 * z * w * this.v[i]) * dt; this.x[i] += this.v[i] * dt; }
    this.peso = e.voa ? am(this.peso, 1, 22) : this.cl === 'pousa' && vh < 2 ? this.peso : am(this.peso, 0, 9);
  }
  sobS(s, dt) { this.sub = (this.sub || 0) + (s - (this.sub || 0)) * (1 - Math.exp(-9 * dt)); return this.sub; }
  // o corpo inteiro: [giro, deita, tomba, subida do rumo] em graus
  raiz() { return [this.yaw[0], this.gi[0] + this.x[16], this.ro[0] + this.x[17], this.sub || 0]; }
  quadro() { const r = this.raiz(); const o = monta(this.x, r[1], r[2], r[3]); return this.cruzW > .001 ? cruza(o, this.cruzW, this.parado, this.t) : o; }
}
// Tomba em volta da linha do voo, como avião. (O voo antigo tombava em volta do umbigo: deitado, o corpo saía de lado.)
const corpo = (yaw, gi, ro, sub) => qE(0, yaw, 0).multiply(qE(-sub, 0, 0)).multiply(qE(0, 0, ro)).multiply(qE(gi + sub, 0, 0));
// Braços cruzados: a pose do voo antigo, copiada número por número (o Stark prefere ela). [lugar, giro] de cada parte no ModelPart.
const ANTIGA = { body: [0, .007, .419, -2, 0, 0], head: [0, .007, .419, -7, 0, 0], armR: [-4.799, 3.234, -2.64, -6, 0, -94], armL: [4.799, 4.534, -5.422, 6, 0, 94], legR: [-1.9, 12, 0, 3, 0, 2], legL: [1.9, 12, 0, -9, 0, -2] };
// w = quanto cruza; h = quanto está parado (parado, o corpo inteiro é o antigo; voando, só os braços, presos no tronco)
function cruza(o, w, h, t) {
  const A = {}, br = .9 * Math.sin((t || 0) * 1.7); for (const n in ANTIGA) { const a = ANTIGA[n], g = a[5] + (n === 'armR' ? br : n === 'armL' ? -br : 0), e = new T.Quaternion().setFromEuler(new T.Euler(a[3] * D, a[4] * D, g * D, 'ZYX')); A[n] = { pos: V(a[0], 24 - a[1], -a[2]), q: new T.Quaternion(e.x, -e.y, -e.z, e.w) }; }
  for (const n of ['body', 'head', 'legR', 'legL']) { o[n].pos.lerp(A[n].pos, w * h); o[n].q.slerp(A[n].q, w * h); }
  const vai = o.body.q.clone().multiply(A.body.q.clone().invert()); for (const n of ['armR', 'armL']) { o[n].pos.lerp(A[n].pos.clone().sub(A.body.pos).applyQuaternion(vai).add(o.body.pos), w); o[n].q.slerp(vai.clone().multiply(A[n].q), w); o[n].e += (1 - o[n].e) * w; }
  return o;
}
// pose (21 números) -> lugar e giro de cada parte, no corpo ainda em pé. gi/ro só entram na cabeça, que olha pro rumo.
function monta(x, gi, ro, sub) {
  const H = V(0, 12 + x[18], 0), HY = qE(0, x[1] * .4, 0), R = qE(x[0], x[1], x[2]), Y = qE(0, x[1], 0), at = (a, b, c) => V(a, b, c).applyQuaternion(R).add(H), out = { H };
  const M = (pos, q, e) => ({ pos, q, e: e || 1 }); out.body = M(at(0, 12, 0), R);
  // a cabeça fica firme olhando o rumo, até onde o pescoço deixa
  const cab = corpo(0, gi, ro, sub).invert().multiply(qE(-sub, 0, 0)).multiply(qE(0, 0, ro * .6)).multiply(qE(x[9], 0, 0)); if (cab.w < 0) cab.set(-cab.x, -cab.y, -cab.z, -cab.w);
  const ang = 2 * Math.acos(Math.min(1, cab.w)) / D; out.head = M(at(0, 12, 0), ang > 72 ? new T.Quaternion().slerp(cab, 72 / ang) : cab);
  for (const [n, o, s] of [['legR', 10, -1], ['legL', 13, 1]]) {
    const j = V(s * 1.9, 0, 0).applyQuaternion(HY).add(H), f = V(x[o], x[o + 1], x[o + 2]).applyQuaternion(HY).add(H), fw = V(0, 0, 1).applyQuaternion(HY), d0 = j.distanceTo(f), dobra = lim((12 - d0) / 4, 0, 1);
    const joelho = j.clone().addScaledVector(fw, 2.4 * dobra), up = joelho.sub(f).normalize(), top = f.clone().addScaledVector(up, 12 * x[20]), g = top.clone().sub(j), gl = g.length(); if (gl > 3.4) top.addScaledVector(g, -(gl - 3.4) / gl);
    out[n] = M(top, new T.Quaternion().setFromUnitVectors(V(0, 1, 0).applyQuaternion(HY), up).multiply(HY), x[20]); out[n].hip = j; out[n].foot = top.clone().addScaledVector(up, -12 * x[20]); out[n].knee = out[n].foot.clone().lerp(j, .5).addScaledVector(fw, 4 * dobra);
  }
  for (const [n, o, s, e] of [['armR', 3, -1, x[19]], ['armL', 6, 1, 1]]) {
    const sh = at(s * 5, 10, 0), top = sh.clone().add(V(0, -1.6, -1.8).applyQuaternion(Y).multiplyScalar(x[o + 2])), q = Y.clone().multiply(qE(-(90 + x[o + 1]), 0, 0).premultiply(qE(0, -x[o], 0)));
    const d = V(0, -1, 0).applyQuaternion(q); out[n] = M(top, q, e); out[n].sh = sh; out[n].hand = top.clone().addScaledVector(d, 10 * e); out[n].elbow = top.clone().addScaledVector(d, 4.5 * e);
  }
  return out;
}
const api = { CAMPOS, N, LACOS, DIRECAO, CLIPES, MOLA, pose, clipe, laco, mix, monta, cruza, corpo, Voo }; if (typeof module !== 'undefined') module.exports = api; else root.VooNovo = api;
})(typeof window !== 'undefined' ? window : globalThis);
