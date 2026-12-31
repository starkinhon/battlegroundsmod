// lê o .bin dos mobs, desenha em traço de anime (faixas de luz + contorno) e move o esqueleto
const SOL = new THREE.Vector3(-.42, .78, .46).normalize(), V3 = (x, y, z) => new THREE.Vector3(x, y, z), clamp = (x, a = 0, b = 1) => Math.min(b, Math.max(a, x)), lerp = (a, b, t) => a + (b - a) * t, sst = (a, b, x) => { x = clamp((x - a) / (b - a)); return x * x * (3 - 2 * x); };
const NEVOA = { value: new THREE.Color(.74, .88, .98) };
async function leMOB(bytes) {
  const ab = await new Response(new Blob([bytes]).stream().pipeThrough(new DecompressionStream('gzip'))).arrayBuffer(), d = new DataView(ab); let o = 4; const I = () => (o += 4, d.getInt32(o - 4, true)), Fl = () => (o += 4, d.getFloat32(o - 4, true));
  const nb = I(), nv = I(), ni = I(), ossos = []; for (let i = 0; i < nb; i++) { const l = I(), pai = I(), p = [Fl(), Fl(), Fl()]; ossos.push({ nome: new TextDecoder().decode(new Uint8Array(ab, o, l)), pai, p }); o += 12; }
  const buf = ab.slice(o, o + nv * 28), idx = new Uint32Array(ab.slice(o + nv * 28, o + nv * 28 + ni * 4)); const ib = (n, t, off, norm) => new THREE.InterleavedBufferAttribute(n, t, off, norm);
  const f = new THREE.InterleavedBuffer(new Float32Array(buf), 7), b = new THREE.InterleavedBuffer(new Int8Array(buf), 28), u = new THREE.InterleavedBuffer(new Uint8Array(buf), 28), g = new THREE.BufferGeometry();
  g.setAttribute('position', ib(f, 3, 0)); g.setAttribute('nm', ib(b, 4, 12, false)); g.setAttribute('cor', ib(u, 4, 16, true)); g.setAttribute('osso', ib(u, 4, 20, false)); g.setAttribute('peso', ib(u, 4, 24, true)); g.setIndex(new THREE.BufferAttribute(idx, 1)); return { ossos, g, tris: ni / 3 };
}
const MOBVS = nb => `precision highp float; uniform mat4 projectionMatrix, viewMatrix, modelMatrix, B[${nb}]; uniform vec3 cameraPosition, Sol; uniform float Gorda, Var, Chapa, Chao; in vec3 position; in vec4 nm, cor, osso, peso; out vec3 vN, vV, vO, vW; out vec4 vC; flat out int vM;
void main() { int m = int(nm.w + .5); bool fora = (m >= 40 && Var > .5) || (m >= 20 && m < 40 && Var < .5); vM = m % 20; mat4 M = B[int(osso.x + .5)] * peso.x + B[int(osso.y + .5)] * peso.y + B[int(osso.z + .5)] * peso.z + B[int(osso.w + .5)] * peso.w;
 vec3 N = normalize(nm.xyz); vO = position; vC = cor; vec4 w = modelMatrix * (M * vec4(position, 1.)); vN = normalize(mat3(modelMatrix) * (mat3(M) * N)); if (Gorda > 0.) { float d = length(cameraPosition - w.xyz); w.xyz += vN * Gorda * clamp(d, 1.5, 22.) * (vM == 3 || vM == 6 ? 0. : 1.); }
 if (Chapa > .5) { vC.x = w.y < Chao - .03 ? -9. : 1.; float h = max(w.y - Chao, 0.); w = vec4(w.x - Sol.x / Sol.y * h, Chao + .012, w.z - Sol.z / Sol.y * h, 1.); } vW = w.xyz; vV = cameraPosition - w.xyz; gl_Position = fora ? vec4(2., 2., 2., 1.) : projectionMatrix * viewMatrix * w; }`;
const MOBFS = tinta => `precision highp float; precision highp int; uniform vec3 Sol, Nev, Aviso; uniform float Branco, Some, Var, Tempo, Contorno, Chapa, AvisoF; in vec3 vN, vV, vO, vW; in vec4 vC; flat in int vM; out vec4 fragColor;
${COMUM}
${tinta}
void main() { if (Chapa > .5) { if (vC.x < 0.) discard; fragColor = vec4(.05, .10, .10, .42 * (1. - Some)); return; }
 float br = 0.; vec3 c = tinta(vM, vO, vC, br), N = normalize(vN), E = normalize(vV); if (!gl_FrontFacing) N = -N; if (Some > 0. && gn(vO * 9.) * .5 + .5 < Some) discard;
 if (Contorno > .5) { c = c * c * .28; } else {
 float l = dot(N, Sol), so = min(1., vC.x * 1.15 + .1); float k = l + (so - .8) * .55; float f1 = smoothstep(-.02, .05, k), f2 = smoothstep(.52, .60, k);
 vec3 fria = c * vec3(.50, .52, .70); vec3 q = mix(fria, c, f1); q = mix(q, c * 1.10 + .035, f2); q *= mix(.62, 1., smoothstep(.12, .62, so)); q *= mix(.72, 1., vC.w); q += c * smoothstep(.56, .72, vC.z) * .16; q *= mix(.80, 1., smoothstep(.25, .46, vC.z));
 float r = 1. - max(dot(N, E), 0.); q += (c * .5 + vec3(.10, .13, .16)) * smoothstep(.70, .86, r) * smoothstep(-.3, .6, N.y + .2) * .45; q += br * smoothstep(.93, .97, dot(N, normalize(Sol + E))); c = q; }
 c = mix(c, vec3(1.), Branco); c = mix(c, Aviso, AvisoF * (.35 + .65 * pow(1. - max(dot(N, E), 0.), 1.5))); float nv = smoothstep(45., 130., length(vV)); c = mix(c, Nev, nv); fragColor = vec4(c, 1.); }`;
const _q = new THREE.Quaternion(), _e = new THREE.Euler(0, 0, 0, 'YXZ'), _a = V3(), _b = V3(), _c = V3(), _m = new THREE.Matrix4(), UM = V3(1, 1, 1);
class Mob3D {
  constructor(d, mats) { this.d = d; this.o = {}; d.ossos.forEach((b, i) => this.o[b.nome] = { i, pai: b.pai < 0 ? null : d.ossos[b.pai].nome, p: V3(...b.p), r: [0, 0, 0], t: [0, 0, 0], s: 1, M: new THREE.Matrix4(), fix: false });
    this.ord = d.ossos.map(b => this.o[b.nome]); this.B = this.ord.map(b => b.M); this.g = new THREE.Group(); this.u = { Branco: { value: 0 }, Some: { value: 0 }, Var: { value: 0 }, Aviso: { value: new THREE.Color(1, .25, .1) }, AvisoF: { value: 0 }, Chao: { value: 0 } };
    this.ms = mats.map(m => { const k = m.clone(); k.uniforms = { ...m.uniforms, ...this.u, B: { value: this.B } }; const h = new THREE.Mesh(d.g, k); h.frustumCulled = false; h.renderOrder = m.renderOrder_ || 0; this.g.add(h); return h; }); this.pose(); }
  zera() { for (const b of this.ord) { b.r[0] = b.r[1] = b.r[2] = b.t[0] = b.t[1] = b.t[2] = 0; b.s = 1; b.fix = false; } }
  calc(b) { b.M.makeTranslation(b.p.x + b.t[0], b.p.y + b.t[1], b.p.z + b.t[2]).multiply(_m.makeRotationFromEuler(_e.set(b.r[0], b.r[1], b.r[2]))); if (b.s != 1) b.M.scale(_a.set(b.s, b.s, b.s)); b.M.multiply(_m.makeTranslation(-b.p.x, -b.p.y, -b.p.z)); if (b.pai) b.M.premultiply(this.o[b.pai].M); }
  pose(pes, maos) { for (const b of this.ord) { const n = b.nome_ || (b.nome_ = this.d.ossos[b.i].nome); if (!/^(coxa|canela|pe)[ED]/.test(n)) this.calc(b); } for (const L of ['E', 'D']) { this.perna(L, pes && pes[L]); if (maos && maos[L]) this.braco(L, maos[L]); } }
  // três juntas até um alvo A; fr = pra onde o cotovelo ou joelho aponta
  ik(o1, o2, o3, H, A, fr) { const l1 = o1.p.distanceTo(o2.p), l2 = o2.p.distanceTo(o3.p); let D = A.clone().sub(H), l = D.length(), mx = (l1 + l2) * .998; if (l > mx) { A.copy(H).addScaledVector(D, mx / l); D = A.clone().sub(H); l = mx; } l = Math.max(l, Math.abs(l1 - l2) * 1.05 + 1e-3);
    const dn = D.clone().normalize(), a = (l1 * l1 - l2 * l2 + l * l) / (2 * l), h = Math.sqrt(Math.max(l1 * l1 - a * a, 0)); fr.addScaledVector(dn, -fr.dot(dn)).normalize(); const K = H.clone().addScaledVector(dn, a).addScaledVector(fr, h);
    const poe = (o, p0, p1, w0, w1) => { _b.copy(p1).sub(p0).normalize(); _c.copy(w1).sub(w0).normalize(); _q.setFromUnitVectors(_b, _c); o.M.compose(w0, _q, UM).multiply(_m.makeTranslation(-p0.x, -p0.y, -p0.z)); }; poe(o1, o1.p, o2.p, H, K); poe(o2, o2.p, o3.p, K, A); }
  braco(L, alvo) { const o1 = this.o['braco' + L], o2 = this.o['ante' + L], o3 = this.o['mao' + L], T = this.o.tronco.M, H = o1.p.clone().applyMatrix4(T), fr = V3(L == 'E' ? .75 : -.75, -.8, -.35).transformDirection(T); this.ik(o1, o2, o3, H, alvo, fr); o3.M.copy(o2.M); }
  // perna: o pé fica onde mandam (x, y, z, inclina, vira); joelho pra frente
  perna(L, q) { const cx = this.o['coxa' + L], cn = this.o['canela' + L], pe = this.o['pe' + L]; if (!cx) return; const R = this.o.raiz.M, H = cx.p.clone().applyMatrix4(this.o.quadril.M), A = pe.p.clone(); q = q || [0, 0, 0, 0, 0]; A.x += q[0]; A.y += q[1]; A.z += q[2]; const vira = q[4] || 0, inc = q[3] || 0;
    if (inc > 0) { const z = pe.p.y * 1.6; A.y += Math.sin(inc) * z; A.z += (1 - Math.cos(inc)) * z; } A.applyMatrix4(R);
    const fr = V3(Math.sin(vira) + (L == 'E' ? .18 : -.18), 0, Math.cos(vira)).transformDirection(this.o.quadril.M); this.ik(cx, cn, pe, H, A, fr);
    pe.M.extractRotation(R); pe.M.setPosition(A.x, A.y, A.z).multiply(_m.makeRotationFromEuler(_e.set(inc, vira, 0))).multiply(_m.makeTranslation(-pe.p.x, -pe.p.y, -pe.p.z)); }
  ponto(nome, x, y, z) { return V3(x, y, z).applyMatrix4(this.o[nome].M).applyMatrix4(this.g.matrixWorld); }
}
function materiais(d, tinta) { const U = { Sol: { value: SOL }, Nev: NEVOA, Tempo: { value: 0 } }, mk = (x, o) => { const m = new THREE.RawShaderMaterial({ glslVersion: THREE.GLSL3, vertexShader: MOBVS(d.ossos.length), fragmentShader: MOBFS(tinta), uniforms: { ...U, Gorda: { value: 0 }, Contorno: { value: 0 }, Chapa: { value: 0 }, ...x }, ...(({ ro, ...r }) => r)(o) }); m.renderOrder_ = o.ro; return m; };
  return [mk({}, { side: THREE.DoubleSide, ro: 2 }), mk({ Gorda: { value: .0021 }, Contorno: { value: 1 } }, { side: THREE.BackSide, ro: 3 }), mk({ Chapa: { value: 1 } }, { side: THREE.DoubleSide, transparent: true, depthWrite: false, stencilWrite: true, stencilRef: 1, stencilFunc: THREE.NotEqualStencilFunc, stencilZPass: THREE.ReplaceStencilOp, ro: 1, polygonOffset: true, polygonOffsetFactor: -1, polygonOffsetUnits: -2 })]; }
