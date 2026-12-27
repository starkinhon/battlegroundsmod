const MODELOS = [];
// lê o ESC1, monta as peças e a pele de dois ossos
const B64 = s => Uint8Array.from(atob(s), c => c.charCodeAt(0));
async function leESC(bytes) {
  const ab = await new Response(new Blob([bytes]).stream().pipeThrough(new DecompressionStream('gzip'))).arrayBuffer(); const d = new DataView(ab); let o = 4;
  const I = () => (o += 4, d.getInt32(o - 4)), Fl = () => (o += 4, d.getFloat32(o - 4)), S = () => { const n = d.getUint16(o); o += 2; const s = new TextDecoder().decode(new Uint8Array(ab, o, n)); o += n; return s; };
  const ossos = [], pecas = []; for (let n = I(); n--;) ossos.push({ nome: S(), pai: I(), p: [Fl(), Fl(), Fl()] });
  for (let n = I(); n--;) { const q = { nome: S(), mat: I(), a: I(), b: I(), c: [Fl(), Fl(), Fl()] }, nv = I(); q.p = new Float32Array(nv * 3); q.n = new Int8Array(nv * 3); q.k = new Uint8Array(nv * 4); q.f = new Uint8Array(nv * 2);
    for (let i = 0; i < nv; i++) { for (let j = 0; j < 3; j++) q.p[i * 3 + j] = Fl(); for (let j = 0; j < 3; j++) q.n[i * 3 + j] = d.getInt8(o++); const k = o; o += 6; q.k[i * 4] = d.getUint8(k); q.k[i * 4 + 1] = d.getUint8(k + 2); q.k[i * 4 + 2] = d.getUint8(k + 3); q.k[i * 4 + 3] = d.getUint8(k + 4); q.f[i * 2] = d.getUint8(k + 1); }
    const ni = I(); q.i = new Uint32Array(ni); for (let i = 0; i < ni; i++) q.i[i] = I(); pecas.push(q); }
  return { ossos, pecas };
}
const VS = `precision highp float; uniform mat4 projectionMatrix, viewMatrix, modelMatrix, Oa, Ob; uniform vec3 cameraPosition; uniform float Gorda; in vec3 position, normal; in vec4 cor; in vec2 fin; out vec3 vN, vV, vO, vW; out vec4 vC; out vec2 vF;
void main() { mat4 M = Oa * (1. - cor.w) + Ob * cor.w; vec3 N = normalize(normal); vec4 w = modelMatrix * (M * vec4(position + N * Gorda, 1.)); vO = position; vN = mat3(modelMatrix) * (mat3(M) * N); vW = w.xyz; vV = cameraPosition - w.xyz; vC = cor; vF = fin; gl_Position = projectionMatrix * viewMatrix * w; }`;
class Modelo {
  constructor(d, comum, glsl, unif, passes) {
    this.d = d; this.comum = comum; this.glsl = glsl; this.passes = passes; this.g = new THREE.Group(); this.u = unif; this.m = {}; d.ossos.forEach(o => { o.r = new THREE.Euler(0, 0, 0, 'ZYX'); o.t = new THREE.Vector3(); o.s = 1; o.M = new THREE.Matrix4(); this.m[o.nome] = o; }); this.mats = [];
    const U = Object.keys(unif).map(k => 'uniform ' + (unif[k].value.isVector3 ? 'vec3 ' : 'float ') + k + ';').join('');
    for (const q of d.pecas) { const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.BufferAttribute(q.p, 3)); g.setAttribute('normal', new THREE.BufferAttribute(q.n, 3, true)); g.setAttribute('cor', new THREE.BufferAttribute(q.k, 4, true)); g.setAttribute('fin', new THREE.BufferAttribute(q.f, 2, true)); g.setIndex(new THREE.BufferAttribute(q.i, 1));
      for (const ps of passes) { if (ps.so && !ps.so(q)) continue;
        const M = new THREE.RawShaderMaterial({ glslVersion: THREE.GLSL3, vertexShader: VS, fragmentShader: 'precision highp float; uniform float Mat; ' + U + ' in vec3 vN, vV, vO, vW; in vec4 vC; in vec2 vF; out vec4 fragColor;\n' + comum + glsl + '\nvoid main() { vec4 c = ' + ps.f + '(); ' + (ps.soma ? 'fragColor = vec4(c.rgb, 0.);' : 'fragColor = vec4(c.rgb * c.a, c.a);') + ' }', uniforms: Object.assign({ Oa: { value: d.ossos[q.a].M }, Ob: { value: d.ossos[q.b].M }, Mat: { value: q.mat }, Gorda: { value: ps.gorda || 0 } }, unif), side: ps.lado || THREE.DoubleSide, transparent: true, depthWrite: !ps.soma, blending: THREE.CustomBlending, blendSrc: THREE.OneFactor, blendDst: ps.soma ? THREE.OneFactor : THREE.OneMinusSrcAlphaFactor, blendEquation: THREE.AddEquation });
        if (ps.fundo) M.colorWrite = false;
        const k = new THREE.Mesh(g, M); k.renderOrder = ps.ordem; k.frustumCulled = false; k.userData = { q, ps }; this.g.add(k); } }
    this.pose();
  }
  pose() { const T = new THREE.Matrix4(), R = new THREE.Matrix4(); for (const o of this.d.ossos) { const [x, y, z] = o.p; o.M.makeTranslation(x + o.t.x, y + o.t.y, z + o.t.z).multiply(o.q ? R.makeRotationFromQuaternion(o.q) : R.makeRotationFromEuler(o.r)).scale(new THREE.Vector3(o.s, o.s, o.s)).multiply(T.makeTranslation(-x, -y, -z)); if (o.pai >= 0) o.M.premultiply(this.d.ossos[o.pai].M); } }
}
