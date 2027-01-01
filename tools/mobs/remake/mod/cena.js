// O mínimo de "cena 3D" que as lutas da prévia usam, sem desenhar nada: o servidor do mod roda a luta e manda pros jogadores
// onde cada peça está (LutaNet). Mesmos nomes da three.js, pra ia_*.js rodar igual nos dois lugares.
const THREE = {};
THREE.Vector3 = class { constructor(x = 0, y = 0, z = 0) { this.x = x; this.y = y; this.z = z; }
  set(x, y, z) { this.x = x; this.y = y; this.z = z; return this; } setScalar(k) { this.x = this.y = this.z = k; return this; }
  clone() { return new THREE.Vector3(this.x, this.y, this.z); } copy(v) { this.x = v.x; this.y = v.y; this.z = v.z; return this; }
  add(v) { this.x += v.x; this.y += v.y; this.z += v.z; return this; } sub(v) { this.x -= v.x; this.y -= v.y; this.z -= v.z; return this; }
  addScaledVector(v, k) { this.x += v.x * k; this.y += v.y * k; this.z += v.z * k; return this; } multiplyScalar(k) { this.x *= k; this.y *= k; this.z *= k; return this; }
  lerp(v, k) { this.x += (v.x - this.x) * k; this.y += (v.y - this.y) * k; this.z += (v.z - this.z) * k; return this; }
  length() { return Math.hypot(this.x, this.y, this.z); } distanceTo(v) { return Math.hypot(this.x - v.x, this.y - v.y, this.z - v.z); } normalize() { return this.multiplyScalar(1 / (this.length() || 1)); } toArray() { return [this.x, this.y, this.z]; } };
THREE.Color = class { constructor(k = 0xffffff) { this.set(k); } set(k) { if (typeof k == 'object') k = k.getHex(); if (typeof k == 'string') k = parseInt(k.slice(1), 16); this.r = (k >> 16 & 255) / 255; this.g = (k >> 8 & 255) / 255; this.b = (k & 255) / 255; return this; }
  getHex() { const f = x => Math.min(255, Math.max(0, Math.round(x * 255))); return f(this.r) * 65536 + f(this.g) * 256 + f(this.b); } getHexString() { return (0x1000000 + this.getHex()).toString(16).slice(1); }
  clone() { return new THREE.Color(this.getHex()); } lerp(c, k) { this.r += (c.r - this.r) * k; this.g += (c.g - this.g) * k; this.b += (c.b - this.b) * k; return this; } multiplyScalar(k) { this.r *= k; this.g *= k; this.b *= k; return this; } };
class Obj { constructor() { this.position = new THREE.Vector3(); this.rotation = Object.assign(new THREE.Vector3(), { order: 'XYZ' }); this.scale = new THREE.Vector3(1, 1, 1); this.children = []; this.visible = true; }
  add(...f) { for (const o of f) this.children.push(o); return this; } remove(...f) { this.children = this.children.filter(o => f.indexOf(o) < 0); return this; } }
THREE.Group = Obj;
THREE.Mesh = class extends Obj { constructor(g, m) { super(); this.g = g || CUBO; this.material = m; } };
// forma: 0 cubo, 1 bola, 2 disco deitado
const geo = f => { const g = { f, k: 1, rotateX() { return g; }, scale() { return g; }, translate() { return g; } }; return g; };
THREE.BoxGeometry = function () { return geo(0); }; THREE.IcosahedronGeometry = THREE.SphereGeometry = function () { return geo(1); };
THREE.CircleGeometry = function (r) { const g = geo(2); g.k = r; return g; };
THREE.MeshBasicMaterial = function (o) { return { cor: new THREE.Color(o.color), luz: 1, opacity: o.opacity === undefined ? 1 : o.opacity, uniforms: { Flash: { value: 0 } }, dispose() {} }; };
THREE.Matrix4 = class { makeScale(x, y, z) { this.s = [x, y, z]; this.p = [0, 0, 0]; return this; } setPosition(x, y, z) { this.p = [x, y, z]; return this; } };
// os cubos do chão que brota viram peças comuns
THREE.InstancedMesh = class extends Obj { constructor(g, m, n) { super(); this.gg = g; } setMatrixAt(i, M) { const b = this.children[i] = new THREE.Mesh(this.gg, matBloco(0xffffff)); b.position.set(...M.p); b.scale.set(...M.s); } setColorAt(i, c) { this.children[i].material.cor = c.clone(); } dispose() {} };
THREE.DoubleSide = 0;
const matBloco = cor => ({ cor: new THREE.Color(cor), luz: 0, opacity: 1, uniforms: { Flash: { value: 0 } }, dispose() {} }), CUBO = geo(0);
const V3 = (x, y, z) => new THREE.Vector3(x, y, z), clamp = (x, a = 0, b = 1) => Math.min(b, Math.max(a, x)), lerp = (a, b, t) => a + (b - a) * t, sst = (a, b, x) => { x = clamp((x - a) / (b - a)); return x * x * (3 - 2 * x); };
// ---------- efeitos: as mesmas chamadas da prévia, mas só anota; quem desenha é o jogador ----------
class Efeitos {
  constructor() { this.po = 0xd9c39a; this.po2 = 0xc9ae80; this.terra = [0x9a6a3e, 0x78b845, 0x8a5a34]; this.p = []; }
  solta(o) { if (this.p.length < 220) this.p.push(o); }
  poeira(x, z, n, R, f = 1, cor = this.po, y = .15) { for (let i = 0; i < n; i++) { const a = Math.random() * 6.28, k = Math.random() * .5 + .5; this.solta({ x: x + Math.cos(a) * R * .4, y, z: z + Math.sin(a) * R * .4, vx: Math.cos(a) * 3.4 * R * k * f, vy: (.6 + Math.random() * 1.2) * f, vz: Math.sin(a) * 3.4 * R * k * f, r: R * (.28 + Math.random() * .28), cor, v: .5 + Math.random() * .4, cresce: 1.4 }); } }
  cubos(x, y, z, n, v, cor, t = .3) { for (let i = 0; i < n; i++) { const a = Math.random() * 6.28, k = Math.random(); this.solta({ cubo: 1, x, y, z, vx: Math.cos(a) * v * k, vy: v * (.5 + Math.random() * .8), vz: Math.sin(a) * v * k, r: t * (.5 + Math.random()), cor: Array.isArray(cor) ? cor[Math.floor(Math.random() * cor.length)] : cor, v: 1. + Math.random() * .6, g: 20 }); } }
}
// ---------- corpo: no servidor só importa em que ponto do golpe ele está; a pose é do Java (Corpo) ----------
class Ator {
  constructor(nome, osso) { this.nome = nome; this.CL = CLIPS[nome]; this.cl = null; this.cn = null; this.ct = 0; this.t = Math.random() * 9; this.mt = .12; this.ser = 0; this.mov = [0, 0]; this.vel = this.olha = this.chifre = this.coice = this.semArma = this.morto = this.yaw = 0; this.extra = null; this.fase = Math.random(); this.tx = this.tz = 0;
    const u = {}; for (const k of ['Branco', 'Some', 'Var', 'AvisoF']) u[k] = { value: 0 }; u.Aviso = { value: { set() {} } }; this.OB = {}; const o = osso(nome); for (const k in o) this.OB[k] = { p: V3(...o[k]), r: [0, 0, 0], t: [0, 0, 0], s: 1 };
    this.m = { u, o: this.OB, g: { visible: true, scale: { setScalar() {} }, position: V3(0, 0, 0), rotation: { y: 0 } }, ponto: (k, x, y, z) => { const g = this.m.g, q = this.corpo.ponto(k, x, y, z, this.cn ? CLIPN[this.nome][this.cn] : -1, this.ct, g.position.x, g.position.y, g.position.z, g.rotation.y); return V3(q[0], q[1], q[2]); } }; }
  toca(n, f = .1) { this.mt = f; this.cl = n ? this.CL[n] : null; this.cn = this.cl ? n : null; this.ct = 0; this.ser = (this.ser + 1) & 127; }
  tranco(x, z) { this.tx += x; this.tz += z; }
  passa(dt) { this.t += dt; if (this.cl) this.ct += dt; else if (PASSO[this.nome]) { const a = this.fase; this.fase = (this.fase + this.vel * dt / (PASSO[this.nome].La * .5)) % 1; if (this.vel > .3 && this.pisou) { if (a > this.fase) this.pisou(1, this.vel); else if (a < .5 && this.fase >= .5) this.pisou(-1, this.vel); } } }
  // o que o mob mexe por conta própria nos ossos (braço que cresce, asa que abre)
  mexe(dt) { const B = this.OB; for (const k in B) { const b = B[k]; b.r[0] = b.r[1] = b.r[2] = 0; b.s = 1; } if (this.extra) this.extra(B, this.t, dt); }
}
// o jogador da prévia não existe aqui
class Boneco { constructor() { this.g = {}; this.som = {}; } }
