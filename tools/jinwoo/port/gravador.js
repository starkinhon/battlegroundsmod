// Gravador do Jinwoo: roda dentro da previa aprovada (forja/jinwoo-kit-v3) e anota, quadro a quadro, tudo que ela
// desenha. O jogo toca a gravacao (client/fx/jw), entao o que aparece la e o que o Stark aprovou, nao uma imitacao.
// Entra por gravar.js, que injeta este texto na pagina.
window.JWG = (() => {
  const FPS = 60, mats = [], matK = new Map(), geos = [], geoK = new Map(), texs = [], texK = new Map();
  const RUNTIME = /^(uDepth|uRes|uNear|uFar|uCamF|uRo|uRoI|uRoS|uFogC|uFogN|uFogF|uPx)$/;
  const hash = s => { let h = 5381; for (let i = 0; i < s.length; i++) h = (h * 33 ^ s.charCodeAt(i)) >>> 0; return h; };
  const world = new Set(); scene.children.forEach(c => { if (Array.isArray(c.material) || c.isPoints || c === skyDome || (c.material && c.material.type === 'MeshLambertMaterial')) world.add(c); });
  const blend = m => !m.transparent ? 0 : m.blending === THREE.CustomBlending ? 1 : m.blending === THREE.AdditiveBlending ? 2 : 3;
  const utype = v => typeof v === 'number' || typeof v === 'boolean' ? 1 : v == null ? 0 : v.isMatrix4 ? 16 : v.isColor || v.isVector3 ? 3 : v.isVector2 ? 2 : v.isVector4 ? 4 : v.isTexture ? -1 : Array.isArray(v) || ArrayBuffer.isView(v) ? 100 : 0;
  function material(m) {
    const st = [blend(m), m.depthWrite && !m.transparent || m.depthWrite ? 1 : 0, m.depthTest ? 1 : 0, m.side, m.colorWrite === false ? 0 : 1].join(), src = m.isShaderMaterial ? m.vertexShader + '\u0001' + m.fragmentShader : m.type, k = hash(src) + '|' + src.length + '|' + st;
    let i = matK.get(k); if (i == null) { i = mats.length; matK.set(k, i); mats.push({ vs: m.vertexShader || '', fs: m.fragmentShader || '', type: m.type, st, ext: m.extensions || null, def: m.defines || null, uni: {} }); }
    if (m.uniforms) for (const u in m.uniforms) { const v = m.uniforms[u].value, t = utype(v); if (!(u in mats[i].uni) && t) mats[i].uni[u] = t === 100 ? [v.length, utype(v[0])] : t; }
    return i;
  }
  function textura(t) { let i = texK.get(t.uuid); if (i != null) return i; const c = t.image; i = texs.length; texK.set(t.uuid, i); let url = null, w = c && c.width, h = c && c.height; if (c && c.data) { url = { raw: Array.from(c.data), w, h, f: t.format }; } else if (c) { const q = c.toDataURL ? c : (() => { const z = document.createElement('canvas'); z.width = w; z.height = h; z.getContext('2d').drawImage(c, 0, 0); return z; })(); url = q.toDataURL('image/png'); } texs.push({ url, w, h, flip: t.flipY, near: t.magFilter === THREE.NearestFilter }); return i; }
  const b64 = a => { const u = new Uint8Array(a.buffer, a.byteOffset, a.byteLength); let s = ''; for (let i = 0; i < u.length; i += 32768) s += String.fromCharCode.apply(null, u.subarray(i, i + 32768)); return btoa(s); };
  // a malha pelo conteudo: a mesma forma em 40 objetos vira uma so. dinamica: atributo que muda fica de fora e vai na gravacao
  function geometria(g, nome) {
    let i = geoK.get(g.uuid); if (i != null) return i;
    const at = {}; for (const k in g.attributes) { const a = g.attributes[k]; at[k] = { n: a.itemSize, inst: a.isInstancedBufferAttribute ? 1 : 0, dyn: a.version > 0 && !a.__est ? 1 : 0, d: a.array instanceof Float32Array ? a.array : new Float32Array(a.array) }; }
    let s = ''; for (const k in at) { const d = at[k].d; let h = 0; for (let j = 0; j < d.length; j++) h = (h * 31 + Math.round(d[j] * 4096)) | 0; s += k + at[k].n + ',' + d.length + ',' + (at[k].dyn ? 'dyn' + g.uuid : h) + ';'; }
    const ix = g.index ? new Uint32Array(g.index.array) : null; s += ix ? ix.length : 0;
    i = geoK.get(s); if (i == null) { i = geos.length; geoK.set(s, i); geos.push({ nome: nome || '', at, ix, inst: g.isInstancedBufferGeometry ? 1 : 0, ic: g.instanceCount === Infinity ? -1 : g.instanceCount }); }
    geoK.set(g.uuid, i); return i;
  }
  // ---- canais: cada numero que muda vira uma linha quebrada com o minimo de pontos (tolerancia tol)
  function canal(v, tol) {
    const n = v.length; let lo = Infinity, hi = -Infinity; for (let i = 0; i < n; i++) { const x = v[i]; if (x < lo) lo = x; if (x > hi) hi = x; }
    if (hi - lo <= tol) return { c: (lo + hi) / 2 };
    const keep = [0], st = [[0, n - 1]], K = new Uint8Array(n); K[0] = K[n - 1] = 1;
    while (st.length) { const [a, b] = st.pop(); if (b - a < 2) continue; let m = tol, w = -1; for (let i = a + 1; i < b; i++) { const d = Math.abs(v[a] + (v[b] - v[a]) * (i - a) / (b - a) - v[i]); if (d > m) { m = d; w = i; } } if (w > 0) { K[w] = 1; st.push([a, w], [w, b]); } }
    const t = [], q = []; for (let i = 0; i < n; i++) if (K[i]) { t.push(i); q.push(v[i]); } return { t, v: q };
  }
  const I4 = new THREE.Matrix4(), M4 = new THREE.Matrix4(), RI = new THREE.Matrix4(), E12 = [0, 1, 2, 4, 5, 6, 8, 9, 10, 12, 13, 14];
  // ---- chamadas anotadas (particulas, tremor, cratera...)
  let ev = null; const nota = (k, f) => { const f0 = f; return function (...a) { if (ev) ev(k, a); return f0.apply(this, a); }; };
  // particulas: guarda o objeto criado, porque a cena ainda mexe nele depois (destino, atracao)
  const viva = (k, f) => function (...a) { const o = f.apply(this, a); if (ev && o) ev('*' + k, o); return o; };
  spawnDust = viva('po', spawnDust); wisp = viva('fio', wisp); spawnDeb = viva('deb', spawnDeb); blood = (f => function (p, d, n) { let b = null, m = 2.2; foes.forEach((F, i) => { const L = foeC(F).distanceTo(p); if (L < m) { m = L; b = i; } }); if (ev) ev('bate', [b, p, d, n]); return f(p, d, n); })(blood);
  luta = (f => function (S, k, B, F, c) { const b = c.bate; S.fins = []; c.bate = function (...a) { const t = b.apply(this, a); S.fins.push(t); return t; }; return f(S, k, B, F, c); })(luta);
  tremor = nota('tremor', tremor); hitstop = nota('para', hitstop); lampBoom = nota('luz', lampBoom); impactFrame = nota('impacto', impactFrame);
  crater = nota('cratera', crater); fissures = nota('fenda', fissures); launch = nota('joga', launch); shake = nota('treme', shake); carve = nota('cava', carve);
  { const d0 = vultos.deixa; vultos.deixa = function (dur, vel) { if (ev) ev('vulto', [dur || .5, vel]); return d0.call(this, dur, vel); }; }
  const arg = a => a == null ? null : a.isVector3 ? [a.x, a.y, a.z] : a.isColor ? [a.r, a.g, a.b] : typeof a === 'number' || typeof a === 'string' || typeof a === 'boolean' ? a : Array.isArray(a) ? a.map(arg) : typeof a === 'function' ? null : a.g && a.st !== undefined ? 'F' + foes.indexOf(a) : typeof a === 'object' && Object.getPrototypeOf(a) === Object.prototype ? Object.fromEntries(Object.entries(a).filter(([, v]) => typeof v !== 'function' && typeof v !== 'object').map(([k, v]) => [k, v])) : null;

  const dono0 = (m, SB) => SB.some(B => m.material.uniforms.uB && m.material.uniforms.uB === B.U.uB || B.olhos.includes(m) || B.hal && B.hal.includes(m) || B.G.children.includes(m));
  // pecas que o jogo desenha sem gravacao (tropa, adagas, vulto, fumaca): so a malha e o material, com nome
  const nomes = {}; function registra(nome, m) { m.geometry.name = nome; const U = {}; for (const u in m.material.uniforms || {}) { const v = m.material.uniforms[u].value, t = utype(v); if (RUNTIME.test(u) || !t || t === 100 && v.length > 8) continue; U[u] = t === -1 ? { tex: textura(v) } : t === 1 ? [+v] : t === 100 ? v.flatMap(x => typeof x === 'number' ? [x] : x.toArray()) : v.isColor ? [v.r, v.g, v.b] : v.isMatrix4 ? v.elements.slice() : v.toArray(); } nomes[nome] = { mat: material(m.material), geo: geometria(m.geometry, nome), ro: m.renderOrder, u: U }; }
  function catalogo() {
    sceneKey = 'dominio'; cur = SCENES.dominio; paused = true; runAct('ver'); step(1 / 60);
    for (const k of ['soldado', 'mago']) { const L = [...LEGS].filter(L => legGeo[k] && L.G.children[0].geometry.index === legGeo[k].A.index)[0]; if (L) L.G.children.forEach((m, i) => registra(k + '_' + ['corpo', 'fumo', 'olho', 'espada'][i], m)); }
    [['R', gil.dagR], ['L', gil.dagL]].forEach(([l, d]) => { const c = d.children.filter(m => m.isMesh && m.material.isShaderMaterial); registra('adaga' + l, c[0]); registra('adaga' + l + '_luz', c[1]); });
    registra('fiapo', wM); registra('fita', fitas[0].m); registra('neon', neons[0].m); registra('rastro', rastros[0].m); registra('risco', slashes[0].m); registra('cicatriz', cics[0].m); registra('poca', pools[0].m); registra('aura', auras[0].m); registra('anel', rings[0].m); registra('clarao', flashes[0]); registra('mao', maoM.m); registra('mao_fumo', maoM.s);
    { const L = []; gil.g.position.set(0, 0, 0); gil.g.rotation.set(0, 0, 0); applyPose(gil, REST); gil.g.updateMatrixWorld(true); gil.g.traverse(o => { if (o.isMesh && !o.userData.halo && o.geometry.attributes.position) L.push(o); }); const P = [], N = [], J = [], I = [], pt = ['torso', 'head', 'armR', 'armL', 'legR', 'legL']; const v = V3(), M = new THREE.Matrix4(); L.forEach(o => { let q = o, j = 0; while (q) { const f = pt.findIndex(n => gil[n] === q); if (f >= 0) { j = f; break; } q = q.parent; } M.copy(gil[pt[j]].matrixWorld).invert().multiply(o.matrixWorld); const nm = new THREE.Matrix3().getNormalMatrix(M), a = o.geometry.attributes, b = P.length / 3; for (let i = 0; i < a.position.count; i++) { v.fromBufferAttribute(a.position, i).applyMatrix4(M); P.push(v.x, v.y, v.z); if (a.normal) v.fromBufferAttribute(a.normal, i).applyMatrix3(nm).normalize(); N.push(v.x, v.y, v.z); J.push(j); } if (o.geometry.index) for (const x of o.geometry.index.array) I.push(x + b); else for (let i = 0; i < a.position.count; i++) I.push(i + b); });
      const g = new THREE.BufferGeometry(); g.setAttribute('position', new THREE.Float32BufferAttribute(P, 3)); g.setAttribute('normal', new THREE.Float32BufferAttribute(N, 3)); g.setAttribute('aJ', new THREE.Float32BufferAttribute(J, 1)); g.setIndex(I); const m0 = vultos.V[0].m.material, m = new THREE.Mesh(g, m0); registra('vulto', m); }
    return nomes;
  }
  // grava uma cena. o: {cena, ato, de, ate, antes(), sombra: 'IGRIS', fixo: true (laco parado: tudo relativo a sombra)}
  function grava(o) {
    sceneKey = o.cena; cur = SCENES[o.cena]; camKey = 'jogador'; paused = true; userCam = false; skyKey = 'noite'; applySky();
    const fd = faceDir; const ah = aimHouse; aimHouse = () => { fd(0, 1); return 24; }; if (o.pre) eval(o.pre);
    runAct(o.ato); if (o.antes) eval(o.antes); const de = typeof o.de === 'string' ? eval(o.de) : o.de || 0; let ate = typeof o.ate === 'string' ? 0 : o.ate, guarda = 0;
    const objs = new Map(), evl = [], lamp = [], atores = {}; let F = 0, g0 = groundY(0, 0);
    const viv = []; ev = (k, a) => { if (T < de - 1e-6) return; if (k[0] === '*') viv.push([+(T - de).toFixed(3), k.slice(1), a, a.p.toArray(), a.v.toArray()]); else evl.push([+(T - de).toFixed(3), k, ...a.map(arg)]); };
    const fit = new Map(), N3 = v => [v.x, v.y - g0, v.z]; const rgb = c => c && c.isColor ? [c.r, c.g, c.b] : c;
    const fecha = () => { viv.forEach(([t, k, o, p, v]) => { p[1] -= g0; const e = [t, k, F, p, v]; if (k === 'fio') e.push(o.s, o.life, o.h, o.to ? N3(o.to) : null, o.sp || 0); else if (k === 'po') e.push(o.s0, o.life, rgb(o.c), o.a, o.grow, o.rise == null ? .4 : o.rise, o.att ? N3(o.att) : null, o.attS || 0, o.sw || 0); else e.push(o.s, o.life, rgb(o.c), o.mode, o.to ? N3(o.to) : null, o.swirl || 0); evl.push(e); }); viv.length = 0;
      [...fitas, ...RAS].forEach(f => { const s = f.S[0]; if (!s || s.t !== 0 || !f.m.visible && f.S.length > 1) return; let q = fit.get(f); if (!q) fit.set(f, q = { cr: +f.m.material.uniforms.uCr.value, sd: f.m.material.uniforms.uSd.value, life: f.life || .34, j: fitas.includes(f) ? 1 : 0, s: [] }); q.s.push([F, ...N3(s.b), ...N3(s.p), ...N3(s.c), s.w, s.br ? 1 : 0, f.life || .34]); }); };
    const passo = o.passo ? eval('(' + o.passo + ')') : null;
    while (guarda++ < 60 * 60) {
      FX.stop = 0; step(1 / FPS); FX.stop = 0; if (passo) passo(T - de, 1 / FPS); if (T < de - 1e-6) { viv.length = 0; continue; } fecha(); if (typeof o.ate === 'string') { ate = eval(o.ate); } if (T > ate + 1e-6 && ate) break;
      camera.position.set(-6, 6, -9); camera.lookAt(0, 2, 6); camera.updateMatrixWorld(true); scene.updateMatrixWorld(true); updateLamps();
      const at = (n, p, yaw, x) => { (atores[n] || (atores[n] = [])).push([F, p.x, p.y - g0, p.z, yaw, ...(x || [])]); };
      at('J', gp(), gil.g.rotation.y, [gil.g.rotation.x, gil.g.rotation.z, ...['hip', 'torso', 'head', 'armR', 'armL', 'legR', 'legL'].flatMap(k => { const r = gil[k].rotation; return [r.x, r.y, r.z]; }), gil.g.visible ? 1 : 0]);
      const SB = SOMBS.filter(B => B.on); SB.forEach((B, i) => { const nm = Object.entries({ BERU, IGRIS, TANK, IRON, TUSK, KAISEL: KAIS, GREED, BELLION: BEL }).find(e => e[1] === B); B.__n = nm ? nm[0] : 'S' + i; at(B.__n, V3(B.p.x, B.p.y, B.p.z), B.yaw, [B.y]); });
      foes.forEach((f, i) => at('F' + i, f.g.position, f.g.rotation.y, [f.g.rotation.x, f.g.rotation.z, ['stand', 'fly', 'down', 'run', 'sink', 'gone'].indexOf(f.st), f.g.visible ? 1 : 0]));
      const n = lampU.uN.value, L = []; for (let i = 0; i < n; i++) { const p = lampU.uLP.value[i], c = lampU.uLC.value[i]; L.push([p.x, p.y - g0, p.z, p.w, c.x, c.y, c.z]); } L.sort((a, b) => (b[4] + b[5] + b[6]) * b[3] - (a[4] + a[5] + a[6]) * a[3]); lamp.push(L.slice(0, 6));
      const gilM = new Set(); const vis = (x, fn) => { if (!x.visible || world.has(x) || x === gil.g) return; for (const f of foes) if (f.g === x) return; if (x.isMesh && x.material && x.material.isShaderMaterial) fn(x); x.children.forEach(c => vis(c, fn)); };
      vis(scene, m => {
        if (o.sem && (o.sem.includes('sombras') && dono0(m, SB) || o.sem.includes('legiao') && LEGS.some(L => L.G.children.includes(m)) || o.sem.includes('neon') && neons.some(q => q.m === m))) return; if (m.geometry === wG || RAS.some(f => f.m === m) || vultos.V.some(v => v.m === m) || fitas.some(f => f.m === m)) return; const U = m.material.uniforms; let dono = null; for (const B of SB) if (U.uB && U.uB === B.U.uB || B.olhos && B.olhos.includes(m) || B.hal && B.hal.includes(m)) dono = B; if (o.fixo) dono = SB.find(B => B.__n === o.sombra) || null;
        let R = null; if (dono) { RI.makeRotationY(dono.yaw).setPosition(dono.p.x, dono.p.y, dono.p.z).invert(); R = RI; }
        const sd = [U.uSeed, U.uSd].map(u => u ? u.value : 0).join(); let e = objs.get(m); if (!e || e.fim !== F || e.sd !== sd) { if (e) e.L.push(e.S); const L0 = e ? e.L : []; const S = { f0: F, ch: [] }; e = { m, L: L0, S, sd, mat: material(m.material), geo: geometria(m.geometry, m.name), dono: dono ? dono.__n : '', ro: m.renderOrder, ver: {} }; objs.set(m, e); }
        e.fim = F + 1; const Q = [], put = (k, v) => { Q.push(v); if (F === e.S.f0) (e.S.nome || (e.S.nome = [])).push(k); };
        M4.copy(m.matrixWorld); if (R && dono && !U.uB) M4.premultiply(R); E12.forEach(i => put('m' + i, M4.elements[i]));
        for (const u in U) { if (RUNTIME.test(u)) continue; const v = U[u].value, t = utype(v); if (t === -1) { put(u + '@', textura(v)); continue; } if (!t) continue;
          if (t === 1) put(u, +v); else if (t === 16) v.elements.forEach((x, i) => put(u + '#' + i, x)); else if (t === 100) { const t1 = utype(v[0]); for (let i = 0; i < v.length; i++) { const x = v[i]; if (t1 === 1) put(u + '[' + i + ']', +x); else if (t1 === 16) { M4.copy(x); if (R && u === 'uB') M4.premultiply(R); E12.forEach(j => put(u + '[' + i + ']' + j, M4.elements[j])); } else x.toArray().forEach((y, j) => put(u + '[' + i + ']' + j, y)); } }
          else { const a = v.isColor ? [v.r, v.g, v.b] : R && u === 'uP' ? v.clone().applyMatrix4(R).toArray() : v.toArray(); a.forEach((x, i) => put(u + '.' + i, x)); } }
        const g = m.geometry; if (g.isInstancedBufferGeometry) put('ic', g.instanceCount === Infinity ? 1 : g.instanceCount); for (const k in g.attributes) { const a = g.attributes[k]; if (geos[e.geo].at[k] && geos[e.geo].at[k].dyn) { const N = a.isInstancedBufferAttribute ? Math.min(a.count, g.instanceCount === Infinity ? a.count : Math.max(g.instanceCount, 1)) : a.count; e.S.dyn = e.S.dyn || {}; (e.S.dyn[k] || (e.S.dyn[k] = [])).push(Float32Array.from(a.array.subarray ? a.array.subarray(0, N * a.itemSize) : a.array)); } }
        e.S.ch.push(Q);
      });
      F++; if (o.quadros && F >= o.quadros) break;
    }
    ev = null; aimHouse = ah;
    // compacta
    const tr = []; objs.forEach(e => { [...e.L, e.S].forEach(S => { const n = S.ch.length; if (!n) return; const c = []; S.nome.forEach((k, j) => { const v = new Float64Array(n); for (let i = 0; i < n; i++) v[i] = S.ch[i][j]; const tol = /^m\d+$/.test(k) ? (/^m1[234]$/.test(k) ? .004 : .003) : /^uB/.test(k) ? (/\]1[234]$/.test(k) ? .004 : .0025) : /^uTm$|^uTime$|^uPhase$/.test(k) ? .02 : .004; c.push([k, canal(v, tol)]); }); const dyn = {}; for (const k in S.dyn || {}) { const A = S.dyn[k], w = Math.max(...A.map(a => a.length)), q = []; for (let j = 0; j < w; j++) { const v = new Float64Array(A.length); for (let i = 0; i < A.length; i++) v[i] = j < A[i].length ? A[i][j] : 0; q.push(canal(v, .008)); } dyn[k] = q; }
      tr.push({ mat: e.mat, geo: e.geo, dono: e.dono, ro: e.ro, f0: S.f0, n, c, dyn }); }); });
    return { nome: o.nome, sombra: o.sombra || null, fixo: !!o.fixo, corpo: o.corpo ? +(eval(o.corpo) - de).toFixed(3) : 0, quadros: F, g0, fitas: [...fit.values()], atores, lamp, ev: evl, tr };
  }
  const malhas = de => geos.slice(de || 0).map(g => ({ nome: g.nome, inst: g.inst, ic: g.ic, ix: g.ix ? b64(g.ix) : null, at: Object.fromEntries(Object.entries(g.at).map(([k, a]) => [k, { n: a.n, inst: a.inst, dyn: a.dyn, d: b64(a.d) }])) }));
  return { grava, catalogo, nomes, malhas, mats, geos, texs };
})();
