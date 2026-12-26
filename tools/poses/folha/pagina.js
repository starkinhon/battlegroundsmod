// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
{
const $ = i => document.getElementById(i), palco = $('palco');
const ks = Boneco.fill(Combo.NANAMI), ka = Boneco.fill(Combo.ALVO), POSES = ks.filter(k => k.nome), HITS = Combo.HITS, S = Cena.S;
$('folha').innerHTML = POSES.map((p, i) => `<button id="p${i}" aria-pressed="false"><img src="poses/${String(i + 1).padStart(2, '0')}.jpg" alt=""><span>${i + 1}. ${p.nome}<small>${(p.t / 20).toFixed(2).replace('.', ',')} s</small></span></button>`).join('');
const st = { t: 0, play: true, vel: 1, fx: true, j: false, cam: 'lado', parou: 0, fim: 0 };
const CAM = { lado: [-1.45, .13, 5.5], costas: [Math.PI - .35, .3, 5.6], frente: [-.55, .16, 6] };
let [yaw, pitch, dist] = CAM.lado;
const im = async s => { const i = new Image(); i.src = s; await i.decode(); return i; };
async function comeca() {
  const [a, b] = await Promise.all([im(DADOS.skin), im(DADOS.lamTex)]);
  const r = new THREE.WebGLRenderer({ antialias: true }); r.setPixelRatio(Math.min(2, devicePixelRatio)); r.shadowMap.enabled = true; palco.prepend(r.domElement);
  const sc = new THREE.Scene(); sc.background = new THREE.Color('#c9d6e0'); sc.fog = new THREE.Fog('#c9d6e0', 11, 26);
  sc.add(new THREE.HemisphereLight('#ffffff', '#8b98a5', 2));
  const sol = new THREE.DirectionalLight('#fff3dc', 2.2); sol.castShadow = true; sol.shadow.mapSize.set(1024, 1024); Object.assign(sol.shadow.camera, { left: -5, right: 5, top: 5, bottom: -5, far: 20 }); sol.shadow.bias = -.002; sc.add(sol, sol.target);
  const cv = document.createElement('canvas'); cv.width = cv.height = 64; const x = cv.getContext('2d'); for (let i = 0; i < 16; i++) for (let j = 0; j < 16; j++) { const v = 148 + ((i * 37 + j * 61 + i * j * 13) % 17) - ((i === 0 || j === 0) ? 16 : 0); x.fillStyle = `rgb(${v},${v + 4},${v + 8})`; x.fillRect(i * 4, j * 4, 4, 4); }
  const ct = Cena.tex(cv); ct.wrapS = ct.wrapT = THREE.RepeatWrapping; ct.repeat.set(60, 60); const chao = new THREE.Mesh(new THREE.PlaneGeometry(60, 60), new THREE.MeshLambertMaterial({ map: ct })); chao.rotation.x = -Math.PI / 2; chao.receiveShadow = true; sc.add(chao);
  const g = new THREE.Group(); g.scale.setScalar(S); sc.add(g);
  const nan = Cena.boneco(new THREE.MeshLambertMaterial({ map: Cena.tex(a), alphaTest: .3, side: THREE.DoubleSide }), 3, true), alvo = Cena.boneco(new THREE.MeshLambertMaterial({ color: '#b98350' }), 4, false), lam = Cena.lamina(DADOS.lam, Cena.tex(b)), jun = Cena.juntas(); jun.g.visible = false; g.add(nan.g, alvo.g, lam, jun.g);
  // rastro: o caminho que a ponta e a base da lâmina fizeram nos últimos ticks
  const NR = 26, rg = new THREE.BufferGeometry(), rp = new Float32Array(NR * 6), rc = new Float32Array(NR * 8), ri = []; for (let i = 0; i < NR - 1; i++) ri.push(i * 2, i * 2 + 1, i * 2 + 2, i * 2 + 1, i * 2 + 3, i * 2 + 2);
  rg.setAttribute('position', new THREE.BufferAttribute(rp, 3)); rg.setAttribute('color', new THREE.BufferAttribute(rc, 4)); rg.setIndex(ri); const ras = new THREE.Mesh(rg, new THREE.MeshBasicMaterial({ vertexColors: true, transparent: true, side: THREE.DoubleSide, depthWrite: false })); ras.frustumCulled = false; g.add(ras);
  // lascas e poeira: tudo calculado pelo tempo desde o golpe, então dá pra arrastar a barra pra trás
  const rnd = i => { const v = Math.sin(i * 127.1 + 3.7) * 43758.5453; return v - Math.floor(v); }, N = 130, pe = new THREE.InstancedMesh(new THREE.BoxGeometry(1, 1, 1), new THREE.MeshLambertMaterial(), N * 4), M4 = new THREE.Matrix4(), QU = new THREE.Quaternion(), E3 = new THREE.Euler(); pe.frustumCulled = false; pe.castShadow = true; g.add(pe);
  const OU = new THREE.Color('#ffc233'), CI = new THREE.Color('#9aa6b2'), org = HITS.map(h => { const s = Boneco.solve(ks, h.t); return h.t === 44 ? s.legR.foot.clone() : h.t === 68 ? s.tip.clone().setY(1) : s.tip.clone().lerp(s.base, .4); });
  HITS.forEach((h, k) => { for (let i = 0; i < N; i++) pe.setColorAt(k * N + i, k === 3 && i % 5 ? CI : k === 2 ? CI : OU); });
  function efeitos(t) {
    const veloz = [[17.5, 23.5], [30.7, 36], [64.5, 70.5]].find(w => t > w[0] && t < w[1]); ras.visible = !!veloz && st.fx;
    if (ras.visible) { for (let i = 0; i < NR; i++) { const s = Boneco.solve(ks, Math.max(veloz[0], t - i * .1)), k = 1 - i / (NR - 1); s.tip.toArray(rp, i * 6); s.base.toArray(rp, i * 6 + 3); rc.set([1, .93, .72, k * .8, 1, .8, .35, k * .12], i * 8); } rg.attributes.position.needsUpdate = rg.attributes.color.needsUpdate = true; }
    HITS.forEach((h, k) => { const n = k === 3 ? N : k === 2 ? 34 : 24; for (let i = 0; i < N; i++) { const d = t - h.t, life = k === 3 ? 12 + rnd(i) * 10 : 5 + rnd(i) * 5; let e = 0; const o = org[k]; let px = 0, py = 0, pz = 0;
      if (st.fx && i < n && d >= 0 && d < life) { const a = rnd(i + 9) * 6.283, f = k === 3 ? 2 + rnd(i + 5) * 4.5 : 1.5 + rnd(i + 5) * 3, u = (1 - Math.exp(-d * .22)) / .22; px = o.x + Math.cos(a) * f * u * .5; pz = o.z + (k === 3 ? Math.sin(a) * f * u * .5 : (.4 + rnd(i + 2)) * f * u * .5); py = Math.max(.3, o.y + (k === 3 ? rnd(i + 3) * 4.6 : (rnd(i + 3) - .3) * 2.4) * d - .19 * d * d); e = (k === 3 ? .7 + rnd(i + 7) * 1.7 : .4 + rnd(i + 7) * .7) * Math.sqrt(1 - d / life); }
      M4.compose(new THREE.Vector3(px, py, pz), QU.setFromEuler(E3.set(d * rnd(i) * .5, d * rnd(i + 1) * .5, 0)), new THREE.Vector3(e, e, e)); pe.setMatrixAt(k * N + i, M4); } }); pe.instanceMatrix.needsUpdate = true;
  }
  const cam = new THREE.PerspectiveCamera(36, 1, .1, 60), foco = new THREE.Vector3(0, 1, .5); let novo = true;
  const tam = () => { r.setSize(palco.clientWidth, palco.clientHeight, false); cam.aspect = palco.clientWidth / palco.clientHeight; cam.updateProjectionMatrix(); novo = true; }; const ro = new ResizeObserver(tam); ro.observe(palco); tam();
  window.quadro = (dt, seco) => {
    if (st.play) { if (st.parou > 0) st.parou -= dt * st.vel; else if (st.t >= Combo.FIM) { st.fim += dt; if (st.fim > .4) { st.t = 0; st.fim = 0; seco = true; } } else { const t1 = Math.min(Combo.FIM, st.t + dt * 20 * st.vel), h = HITS.find(h => h.t > st.t && h.t <= t1); st.t = h ? h.t : t1; if (h) st.parou = h.hs / 20; } $('tempo').value = st.t; }
    const t = st.t, s = Boneco.solve(ks, t); nan.pose(s); alvo.pose(Boneco.solve(ka, t)); lam.position.copy(s.blade.pos); lam.quaternion.copy(s.blade.q); jun.g.visible = !!st.j; if (st.j) jun.pose(s); efeitos(t);
    const alvoF = new THREE.Vector3(0, .95 + Math.max(0, s.H.y - 12) * S * .6, s.H.z * S + .55); foco.lerp(alvoF, seco || novo ? 1 : 1 - Math.exp(-dt * 9)); novo = false;
    let tr = 0; if (st.fx) for (const h of HITS) { const d = t - h.t; if (d >= 0 && d < 5) tr = Math.max(tr, h.k * .035 * (1 - d / 5)); }
    const dd = dist * Math.max(1, 1.25 / cam.aspect), n = performance.now() / 1000; cam.position.set(foco.x + Math.sin(yaw) * Math.cos(pitch) * dd, foco.y + Math.sin(pitch) * dd, foco.z + Math.cos(yaw) * Math.cos(pitch) * dd); cam.lookAt(foco); cam.position.x += Math.sin(n * 71) * tr; cam.position.y += Math.sin(n * 93) * tr;
    sol.position.set(-4, 7, foco.z + 3); sol.target.position.set(0, 0, foco.z);
    let q = 0; POSES.forEach((p, i) => { if (t >= p.t - .05) q = i; }); if ($('pose').dataset.q !== '' + q) { $('pose').dataset.q = q; $('pose').textContent = (q + 1) + '. ' + POSES[q].nome; POSES.forEach((p, i) => $('p' + i).setAttribute('aria-pressed', i === q)); }
    r.render(sc, cam);
  };
  window.estado = st;
  let ant = performance.now(); if (!window.SEM_LACO) requestAnimationFrame(function laco(n) { window.quadro(Math.min(.05, (n - ant) / 1000)); ant = n; requestAnimationFrame(laco); });
}
const toca = v => { st.play = v; $('play').textContent = v ? 'Pausar' : 'Tocar'; };
$('play').onclick = () => toca(!st.play);
const liga = (id, f) => $(id).onclick = e => { const v = e.currentTarget.getAttribute('aria-pressed') !== 'true'; e.currentTarget.setAttribute('aria-pressed', v); f(v); };
liga('lento', v => st.vel = v ? .25 : 1); liga('juntas', v => st.j = v); liga('efeitos', v => st.fx = v);
document.querySelectorAll('[data-cam]').forEach(b => b.onclick = () => { [yaw, pitch, dist] = CAM[b.dataset.cam]; document.querySelectorAll('[data-cam]').forEach(o => o.setAttribute('aria-pressed', o === b)); });
$('tempo').oninput = e => { toca(false); st.t = +e.target.value; st.parou = 0; };
POSES.forEach((p, i) => $('p' + i).onclick = () => { toca(false); st.t = p.t; st.parou = 0; palco.scrollIntoView({ block: 'nearest' }); });
let pega = null; palco.onpointerdown = e => { pega = [e.clientX, e.clientY]; palco.setPointerCapture(e.pointerId); }; palco.onpointermove = e => { if (!pega) return; yaw -= (e.clientX - pega[0]) * .008; if (e.pointerType === 'mouse') pitch = Math.max(.02, Math.min(1.3, pitch + (e.clientY - pega[1]) * .006)); pega = [e.clientX, e.clientY]; }; palco.onpointerup = palco.onpointercancel = () => pega = null;
palco.addEventListener('wheel', e => { if (!e.ctrlKey && !e.shiftKey) return; e.preventDefault(); dist = Math.max(3, Math.min(12, dist * (1 + Math.sign(e.deltaY) * .08))); }, { passive: false });
if (matchMedia('(prefers-reduced-motion: reduce)').matches) toca(false);
comeca().catch(e => { $('erro').textContent = 'A cena 3D não abriu neste navegador: ' + e.message; });
}
