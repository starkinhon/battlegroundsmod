// Tiranossauro, o dino grandão (Paozu, Terras do Dragão e Deserto). Como o do desenho: cabeçorra quadrada, olho
// pequeno e bravo, dentes grandes e poucos, calombos em fileira nas costas, barriga creme em gomos, bracinhos.
// Golpes: Investida (ruge, abaixa a cabeça e atropela tudo em linha reta) e Pisão Sísmico (levanta a pata e pisa:
// o chão racha e uma onda de terra corre pra fora jogando quem estiver em cima).
'use strict';
(() => {
  const { n3, mix, mul } = ENG;
  const { seq, loop } = FX;
  const fr = x => x - Math.floor(x);
  const cel = ENG.cel;
  const V3 = (x, y, z) => new THREE.Vector3(x, y, z);

  // Cara de Dragon Ball (Stark 2026-12-04: "não Jurassic Park"): quase em pé tipo os do desenho do Toriyama, barrigão
  // creme em gomos, cabeçorra quadrada com bocarra e dentão, olhinho bravo debaixo da sobrancelha, coxa grossa, pé
  // grande de 3 garras, rabo grosso que arrasta no chão e fileira de calombos nas costas. Cor chapada, sombra em degrau.
  const SKINS = [[188, 112, 58], [104, 132, 60], [214, 118, 44], [128, 86, 150], [160, 74, 56]];
  const BELLY = [252, 226, 148];
  function variant(seed) {
    const R = FX.rnd(seed);
    const pick = a => a[Math.floor(R() * a.length)];
    const skin = pick(SKINS).map(c => c * (0.94 + R() * 0.1));
    return { seed, skin, belly: mix(BELLY, skin, 0.08), spots: R() < 0.4, bumps: 5 + Math.floor(R() * 2), scar: R() < 0.4, chipped: R() < 0.35 };
  }

  function painters(v) {
    const S = v.seed;
    // luz chapada por face (desenho), com uma faixa mais escura embaixo de cada lado
    const FACE = { top: 1.12, north: 1.0, west: 1.0, east: 0.86, south: 0.84, bottom: 0.7 };
    const flat = (c, q) => { let k = FACE[q.f]; if (q.f !== 'top' && q.f !== 'bottom' && q.ny > 0.78) k *= 0.9; return mul(c, k); };
    // contorno: borda de cada face um tico mais escura, como o traço do desenho
    const edge = q => {
      const b = q.b, X = q.px, Y = q.py, Z = q.pz, e = 0.55;
      let a, c, A, C;
      if (q.f === 'top' || q.f === 'bottom') { a = X; A = b.w; c = Z; C = b.d; }
      else if (q.f === 'north' || q.f === 'south') { a = X; A = b.w; c = Y; C = b.h; }
      else { a = Z; A = b.d; c = Y; C = b.h; }
      if (A < 4 || C < 4) return false;
      return a < e || a > A - e || c < e || c > C - e;
    };
    const ink = (c, q) => edge(q) ? mul(c, 0.78) : c;
    const skin = q => { let c = flat(v.skin, q); if (v.spots && q.f !== 'bottom' && n3(q.ax * 0.16, q.ay * 0.16, q.az * 0.16, 70 + S) > 0.7) c = mul(c, 0.84); return ink(c, q); };
    // barriga: frente do tronco em gomos horizontais
    const belly = q => { let c = flat(v.belly, q); if (((q.ay + 40) % 3.4) < 0.55) c = mul(c, 0.82); return ink(c, q); };
    const P = {};
    P.torso = q => (q.f === 'north' || q.f === 'bottom' || ((q.f === 'west' || q.f === 'east') && q.nz < 0.22)) ? belly(q) : skin(q);
    P.hide = skin;
    P.limb = q => (q.f === 'north' && q.ny < 0.6 && q.b.belly) ? belly(q) : skin(q);
    P.tail = q => q.f === 'bottom' ? belly(q) : skin(q);
    P.neck = q => (q.f === 'north' || q.f === 'bottom') ? belly(q) : skin(q);
    P.head = q => {
      let c = skin(q);
      if (q.f === 'west' || q.f === 'east') {
        const z = q.pz, y = q.py, ez = 18.6, ey = 3.8;
        // olho: redondinho, pupila grande pra frente, metade de cima coberta pela sobrancelha (cara de bravo)
        const d = Math.hypot((z - ez) / 1.15, y - ey);
        if (d < 2.4) { c = [252, 250, 236]; if (Math.hypot(z - (ez - 0.7), y - (ey + 0.2)) < 1.05) c = [20, 14, 12]; }
        // pálpebra brava: corta o olho em diagonal (mais baixa na frente)
        const lid = ey - 1.0 + (ez - z) * 0.35;
        if (y < lid && y > lid - 1.3 && Math.abs(z - ez) < 3.0) c = [34, 22, 18];
        else if (y < lid - 1.3 && d < 2.6) c = mul(v.skin, 0.8);
        if (v.scar && q.f === 'east' && Math.abs(y - (2 + (z - 10) * 0.55)) < 0.45 && z > 8 && z < 14) c = mul(v.skin, 0.55);
        // beiço escuro na borda da boca
        if (y > 10.2) c = mul(v.skin, 0.6);
      }
      if (q.f === 'top' && q.pz < 4 && (Math.hypot(q.px - 5, q.pz - 2) < 1.1 || Math.hypot(q.px - 11, q.pz - 2) < 1.1)) c = [34, 22, 18];   // narinas
      if (q.f === 'bottom') c = mul(v.skin, 0.5);   // céu da boca escuro (vermelho vazava na borda de cima da cabeça)
      return c;
    };
    P.jaw = q => {
      if (q.f === 'top') return mul([168, 58, 68], 0.95 + 0.1 * Math.sin(q.pz));
      if (q.f === 'bottom' || q.f === 'north') return belly(q);
      return skin(q);
    };
    P.tongue = q => flat([214, 92, 104], q);
    P.tooth = q => flat([250, 246, 230], q);
    P.claw = q => flat([58, 44, 40], q);
    P.bump = q => ink(flat(mix(v.skin, [40, 30, 20], 0.22), q), q);
    return P;
  }

  function rigDef(P, v, low) {
    const R = FX.rnd(v.seed + 3);
    const leg = s => {
      const D = s < 0;
      const foot = [{ x: -5, y: 0, z: -11, w: 10, h: 3.6, d: 15, p: P.limb }];
      if (!low) foot.push({ x: -5.2, y: 0.6, z: -13.4, w: 2.6, h: 2.8, d: 2.8, p: P.claw }, { x: -1.3, y: 0.6, z: -14, w: 2.6, h: 2.8, d: 3.2, p: P.claw }, { x: 2.6, y: 0.6, z: -13.4, w: 2.6, h: 2.8, d: 2.8, p: P.claw });
      return {
        name: D ? 'pernaD' : 'pernaE', pivot: [s * 9, 3, 3], rot: [-0.18, 0, s * 0.05], boxes: [{ x: -6, y: -6, z: -7.5, w: 12, h: 14, d: 15, p: P.limb, belly: true }],
        kids: [{
          name: D ? 'canelaD' : 'canelaE', pivot: [0, 7.5, 0], rot: [0.32, 0, 0], boxes: [{ x: -4, y: 0, z: -4.2, w: 8, h: 8, d: 8.4, p: P.limb }],
          kids: [{
            name: D ? 'metaD' : 'metaE', pivot: [0, 7.2, 0], rot: [-0.12, 0, 0], boxes: [{ x: -3.2, y: 0, z: -3.2, w: 6.4, h: 3.4, d: 6.4, p: P.limb }],
            kids: [{ name: D ? 'peD' : 'peE', pivot: [0, 3, 0], rot: [-0.02, 0, 0], boxes: foot }],
          }],
        }],
      };
    };
    const arm = s => ({
      name: s < 0 ? 'bracoD' : 'bracoE', pivot: [s * 10.4, -20, -5.5], rot: [0.55, 0, s * -0.32], boxes: [{ x: -2, y: -1, z: -2.2, w: 4, h: 7.5, d: 4.4, p: P.limb }],
      kids: [{
        name: s < 0 ? 'anteD' : 'anteE', pivot: [0, 6, 0], rot: [-1.15, 0, 0], boxes: [{ x: -1.7, y: 0, z: -1.8, w: 3.4, h: 5.2, d: 3.6, p: P.limb },
          ...(low ? [] : [{ x: -1.6, y: 4.8, z: -2.2, w: 1.2, h: 2.2, d: 1.2, p: P.claw }, { x: 0.4, y: 4.8, z: -2.2, w: 1.2, h: 2.4, d: 1.2, p: P.claw }])],
      }],
    });
    // calombos: fileira pela coluna (costas quase em pé) e pela cauda
    const back = [];
    if (!low) for (let i = 0; i < v.bumps; i++) { const y = -27 + i * (22 / v.bumps), h = 2.2 + R() * 1.4; back.push({ x: -1.5, y, z: y > -15 ? 9.6 : 7.2, w: 3, h: 3.2, d: h, p: P.bump }); }
    const tb = (n, r, len) => { const out = []; if (low) return out; for (let i = 0; i < n; i++) { const h = 1.4 + R() * 1.2; out.push({ x: -1.2, y: -r - h, z: 2 + i * (len / n), w: 2.4, h: h + 0.3, d: 2.8, p: P.bump }); } return out; };
    // dentões: em cima pendurados na borda da cabeça, embaixo saindo da mandíbula, desencontrados
    const teethTop = [], teethBot = [];
    if (!low) {
      for (let i = 0; i < 6; i++) { const z = -21 + i * 2.8; if (v.chipped && i === 2) continue; const h = i < 2 ? 3.2 : 2.6 - i * 0.12; for (const s of [-1, 1]) teethTop.push({ x: s < 0 ? -8.6 : 7.0, y: 0, z, w: 1.4, h, d: 1.5, p: P.tooth }); }
      teethTop.push({ x: -3.4, y: 0, z: -22.4, w: 1.5, h: 2.8, d: 1.3, p: P.tooth }, { x: 1.9, y: 0, z: -22.4, w: 1.4, h: 2.6, d: 1.3, p: P.tooth });
      for (let i = 0; i < 5; i++) { const z = -22 + i * 2.9 + 1.4; for (const s of [-1, 1]) teethBot.push({ x: s < 0 ? -7.8 : 6.4, y: -2, z, w: 1.4, h: 2.2, d: 1.4, p: P.tooth }); }
    }
    return {
      name: 'raiz', pivot: [0, 0, 0], kids: [
        {
          name: 'quadril', pivot: [0, 3, 3], rot: [0.14, 0, 0], boxes: [
            { x: -11.5, y: -16, z: -12, w: 23, h: 18, d: 22, p: P.torso },        // barrigão
            { x: -10.5, y: 2, z: -10, w: 21, h: 3, d: 19, p: P.torso },             // fundo redondo
            { x: -9, y: -27.5, z: -9.4, w: 18, h: 12, d: 17, p: P.torso },      // peito
            ...back,
          ], kids: [
            {
              name: 'pescoco', pivot: [0, -26, -2], rot: [0.32, 0, 0], boxes: [{ x: -6.5, y: -9, z: -6.5, w: 13, h: 11, d: 12.5, p: P.neck }],
              kids: [{
                name: 'cabeca', pivot: [0, -8, -2], rot: [-0.34, 0, 0], boxes: [
                  { x: -9, y: -11, z: -22.5, w: 18, h: 11, d: 26.5, p: P.head },
                  ...(low ? [] : [
                    { x: -9.6, y: -13.2, z: -7.4, w: 4.8, h: 2.6, d: 6, p: P.bump }, { x: 4.8, y: -13.2, z: -7.4, w: 4.4, h: 2.4, d: 5.6, p: P.bump },   // sobrancelhas
                    { x: -2, y: -12.6, z: -1, w: 4, h: 1.8, d: 4.4, p: P.bump },                                                             // calombo da testa
                    { x: -5.5, y: -11.9, z: -21.6, w: 11, h: 1.2, d: 4.4, p: P.hide },                                                            // focinho
                    ...teethTop]),
                ],
                kids: [{
                  name: 'mandibula', pivot: [0, 0, 2.4], rot: [0.34, 0, 0], boxes: [
                    { x: -8.5, y: 0, z: -23.6, w: 17, h: 7, d: 25, p: P.jaw },
                    ...(low ? [] : [{ x: -5, y: -0.6, z: -18, w: 10, h: 0.7, d: 13, p: P.tongue }, ...teethBot]),
                  ],
                }],
              }],
            },
            arm(-1), arm(1),
            {
              name: 'cauda1', pivot: [0, -1, 8], rot: [-1.0, 0, 0], boxes: [{ x: -7.5, y: -7.5, z: 0, w: 15, h: 15, d: 14, p: P.tail }, ...tb(2, 7.5, 12)],
              kids: [{
                name: 'cauda2', pivot: [0, 0.6, 13], rot: [0.42, 0, 0], boxes: [{ x: -5.5, y: -5.5, z: 0, w: 11, h: 11, d: 14, p: P.tail }, ...tb(2, 5.5, 12)],
                kids: [{
                  name: 'cauda3', pivot: [0, 0.8, 13], rot: [0.3, 0, 0], boxes: [{ x: -3.8, y: -3.8, z: 0, w: 7.6, h: 7.6, d: 13, p: P.tail }, ...tb(2, 3.8, 11)],
                  kids: [{ name: 'cauda4', pivot: [0, 0.6, 12.4], rot: [0.12, 0, 0], boxes: [{ x: -2.2, y: -2.2, z: 0, w: 4.4, h: 4.4, d: 10, p: P.tail }] }],
                }],
              }],
            },
          ],
        },
        leg(-1), leg(1),
      ],
    };
  }
  const rigLow = (P, v) => rigDef(P, v, true);

  // Rachaduras no chão: riscos que saem do pé em raios tortos e se ligam em células perto do centro.
  function cracks() {
    const mat = new THREE.ShaderMaterial({
      transparent: true, depthWrite: false,
      uniforms: { uR: { value: 0 }, uFade: { value: 1 }, uSeed: { value: 0 } },
      vertexShader: 'varying vec2 vP; void main(){ vP = position.xz; gl_Position = projectionMatrix*modelViewMatrix*vec4(position,1.0); }',
      fragmentShader: `
        uniform float uR, uFade, uSeed; varying vec2 vP;
        vec2 h2(vec2 p){ p = vec2(dot(p, vec2(127.1, 311.7)), dot(p, vec2(269.5, 183.3))); return fract(sin(p) * 43758.5453); }
        float n1(float x){ float i = floor(x), f = fract(x); f = f*f*(3.0-2.0*f); return mix(fract(sin(i*91.7+uSeed)*4375.5), fract(sin((i+1.0)*91.7+uSeed)*4375.5), f); }
        void main(){
          float r = length(vP), a = atan(vP.y, vP.x);
          if (r > uR) discard;
          // raios: cada um com a sua torção
          float k = a / 6.2831 * 13.0 + (n1(r * 1.3) - 0.5) * 0.9 + (n1(r * 4.1 + 7.0) - 0.5) * 0.25;
          float ray = abs(fract(k) - 0.5);
          float width = 0.035 * (1.0 - r / max(uR, 0.01)) + 0.008;
          float line = 1.0 - smoothstep(width, width + 0.02, ray * (1.0 + r * 0.4));
          line *= step(0.3, n1(floor(k) * 3.7 + 1.0) + (1.0 - r / 6.0) * 0.6);
          // células perto do centro
          vec2 p = vP * 2.2; vec2 ip = floor(p); float f1 = 9.0, f2 = 9.0;
          for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++) { vec2 g = vec2(float(i), float(j)); vec2 o = h2(ip + g + uSeed); float e = length(g + o - fract(p)); if (e < f1) { f2 = f1; f1 = e; } else if (e < f2) f2 = e; }
          float cell = (1.0 - smoothstep(0.0, 0.06, f2 - f1)) * (1.0 - smoothstep(0.6, 1.6, r));
          float m = max(line, cell);
          if (m < 0.02) discard;
          float tip = smoothstep(uR, uR - 0.4, r);
          gl_FragColor = vec4(vec3(0.16, 0.1, 0.06), m * tip * uFade * 0.92);
        }`,
    });
    const g = new THREE.PlaneGeometry(16, 16); g.rotateX(-Math.PI / 2);
    const m = new THREE.Mesh(g, mat); m.frustumCulled = false;
    m.at = (c, R, fade, seed) => { m.visible = true; m.position.set(c.x, 0.03, c.z); mat.uniforms.uR.value = R; mat.uniforms.uFade.value = fade; mat.uniforms.uSeed.value = seed; };
    return m;
  }
  // Onda de terra: o chão sobe numa crista que corre pra fora; a crista é quebrada em blocos irregulares.
  function quake() {
    const g = new THREE.PlaneGeometry(18, 18, 160, 160); g.rotateX(-Math.PI / 2);
    const mat = new THREE.ShaderMaterial({
      transparent: true, side: THREE.DoubleSide,
      uniforms: { uR: { value: 0 }, uAmp: { value: 1 }, uC: { value: new THREE.Color(0xb48c5a) } },
      vertexShader: `
        uniform float uR, uAmp; varying float vH; varying vec2 vP;
        float h(vec2 p){ return fract(sin(dot(floor(p), vec2(12.9898, 78.233))) * 43758.5453); }
        void main(){
          vec3 p = position; float r = length(p.xz);
          float wave = exp(-pow((r - uR) / 0.55, 2.0)) * (r < uR + 0.6 ? 1.0 : 0.0);
          float blocky = 0.55 + 0.9 * h(p.xz * 2.5);
          p.y = wave * uAmp * blocky * smoothstep(0.4, 1.2, r);
          vH = p.y; vP = p.xz;
          gl_Position = projectionMatrix * modelViewMatrix * vec4(p, 1.0);
        }`,
      fragmentShader: `
        uniform vec3 uC; varying float vH; varying vec2 vP;
        float h(vec2 p){ return fract(sin(dot(floor(p), vec2(12.9898, 78.233))) * 43758.5453); }
        void main(){
          if (vH < 0.03) discard;
          vec3 c = uC * (0.7 + 0.45 * h(vP * 2.5)) * (0.75 + 0.4 * clamp(vH, 0.0, 1.0));
          c = mix(c, vec3(0.38, 0.26, 0.16), smoothstep(0.03, 0.1, vH) * (1.0 - smoothstep(0.1, 0.3, vH)) * 0.5);
          gl_FragColor = vec4(c, 1.0);
        }`,
    });
    const m = new THREE.Mesh(g, mat); m.frustumCulled = false;
    m.at = (c, R, amp) => { m.visible = amp > 0.01; m.position.set(c.x, 0, c.z); mat.uniforms.uR.value = R; mat.uniforms.uAmp.value = amp; };
    return m;
  }

  const WALK_T = [[0, -0.42], [0.2, -0.2], [0.45, 0.3], [0.55, 0.36], [0.7, 0.1], [0.88, -0.38]];
  const WALK_K = [[0, 0], [0.45, 0], [0.6, 0.5], [0.75, 0.8], [0.9, 0.25]];
  function anim(P, t, mode, a, obj, e, ctx) {
    const r = (n, x, y, z) => { if (!P[n]) return; const o = P[n].obj.rotation; o.x += x; o.y += y; o.z += z; };
    const breath = loop([[0, 0], [0.45, 1], [0.999, 0]], t / 3.2);
    const tail = (k, ph) => { r('cauda1', 0, 0.06 * k * Math.sin(ph), 0); r('cauda2', 0, 0.1 * k * Math.sin(ph - 0.7), 0); r('cauda3', 0, 0.14 * k * Math.sin(ph - 1.4), 0); r('cauda4', 0, 0.18 * k * Math.sin(ph - 2.1), 0); };
    const walk = (ph, amp) => {
      for (const [s, off] of [['D', 0], ['E', 0.5]]) {
        r('perna' + s, loop(WALK_T, ph + off) * amp, 0, 0);
        r('canela' + s, 0.4 * loop(WALK_K, ph + off) * amp, 0, 0);
        r('meta' + s, -0.4 * loop(WALK_K, ph + off) * amp, 0, 0);
        r('pe' + s, 0.45 * loop(WALK_K, ph + off - 0.05) * amp, 0, 0);
      }
      P.quadril.obj.position.y += 1.2 * amp * Math.abs(Math.sin(ph * Math.PI * 2));
      r('quadril', 0, 0.04 * amp * Math.sin(ph * Math.PI * 2), 0.03 * amp * Math.sin(ph * Math.PI * 2));
    };

    if (mode === 'parado') {
      r('quadril', -0.02 * breath, 0, 0);
      r('pescoco', 0.03 * breath, 0.15 * Math.sin(t * 0.5), 0); r('cabeca', 0, 0.1 * Math.sin(t * 0.5 - 0.5), 0);
      r('mandibula', 0.06 * breath + 0.25 * seq([[0.7, 0], [0.75, 1], [0.9, 1], [0.98, 0]], fr(t / 5.5)), 0, 0);
      r('anteD', 0.15 * Math.sin(t * 2.1), 0, 0); r('anteE', 0.15 * Math.sin(t * 2.1 + 1), 0, 0);
      tail(0.7, t * 0.9);
      return;
    }
    if (mode === 'andar') {
      const ph = t * 0.55;
      walk(ph, 1);
      r('pescoco', -0.04 * Math.sin(ph * Math.PI * 4), -0.04 * Math.sin(ph * Math.PI * 2), 0);
      tail(1, ph * Math.PI * 2 + 1);
      if (fr(ph * 2) < 0.06) ctx.shake(0.12);
      return;
    }

    if (mode === 'investida') {
      const T = t % 4.2;
      const R = ctx.ref; const RZ = -10; R.place(0, RZ, 0);
      // ruge, abaixa a cabeça e corre: passa por cima do que tiver no caminho
      const roar = seq([[0, 0], [0.2, 1, 'out'], [0.75, 1], [0.9, 0]], T);
      const low = seq([[0.8, 0], [1.0, 1, 'out'], [2.0, 1], [2.5, 0, 'io']], T);
      const run = seq([[0.95, 0], [1.95, 1, 'in']], T);
      const stop = seq([[1.95, 0], [2.4, 1, 'out']], T);
      r('pescoco', -0.35 * roar + 0.3 * low, 0.1 * Math.sin(T * 30) * roar, 0); r('cabeca', -0.25 * roar + 0.25 * low, 0, 0);
      r('mandibula', 0.65 * roar + 0.2 * low, 0, 0);
      r('quadril', 0.12 * low, 0, 0);
      if (run > 0 && run < 1) walk(T * 1.6, 1.5);
      obj.position.z += (RZ + 3.5) * run + (-1.2) * stop;
      if (roar > 0.5) ctx.shake(0.3);
      if (T > 0.95 && T < 2.4) {
        ctx.shake(0.5);
        for (let i = 0; i < 6; i++) {
          const st = 1.0 + i * 0.18, age = (T - st) / 1.3;
          if (age <= 0 || age >= 1) continue;
          const z = (RZ + 3.5) * seq([[0.95, 0], [1.95, 1, 'in']], st) + 1.4;
          ctx.get('poeira' + i, FX.volume).set(V3(i % 2 ? 0.9 : -0.9, 0.5, z), 0.75 + 0.12 * (i % 3), age, { seed: 5.3 + i * 2.71, dens: 6, rise: 0.4, smoke: [0.8, 0.66, 0.48] });
        }
      }
      if (T > 1.72) {
        // o alvo é atropelado e voa longe
        const fly = seq([[1.72, 0], [2.6, 1, 'out']], T);
        R.place(-0.6 * fly, RZ - 5.5 * fly, 2.6 * Math.sin(Math.PI * Math.min(1, fly * 0.85)));
        R.spin(-3 * fly); R.lean(-1.3 * Math.min(1, fly * 2) * (1 - seq([[3.3, 0], [4.0, 1]], T)));
        if (T < 1.9) ctx.shake(1.0);
        ctx.get('pedras', () => FX.debris(22, 13, [[176, 140, 100], [140, 108, 74], [214, 184, 140], [96, 80, 66]])).at(V3(0, 0.3, RZ + 0.6), T - 1.72);
      }
      return;
    }

    if (mode === 'pisao') {
      const T = t % 4.0;
      const R = ctx.ref; const RZ = -8; R.place(0.8, RZ, 0);
      // levanta a pata alta, segura, pisa com o corpo todo
      const lift = seq([[0, 0], [0.7, 1, 'out'], [0.95, 1], [1.05, 0, 'in']], T);
      const lean = seq([[0.2, 0], [0.8, 1], [1.05, 0]], T);
      const settle = seq([[1.05, 0], [1.2, 1], [1.8, 0, 'io']], T);
      r('pernaD', -1.25 * lift, 0, 0.1 * lift); r('canelaD', 1.1 * lift, 0, 0); r('peD', -0.3 * lift, 0, 0);
      r('quadril', -0.18 * lean + 0.1 * settle, 0, 0.1 * lean); P.quadril.obj.position.y -= 2 * lean - 2.5 * settle;
      r('pescoco', -0.3 * lean + 0.25 * settle, 0, 0); r('mandibula', 0.5 * lean + 0.4 * settle, 0, 0);
      r('pernaE', 0.1 * lean, 0, -0.06 * lean); r('canelaE', 0.2 * settle, 0, 0);
      const C = V3(-0.48, 0, -0.45);
      if (T > 1.05) {
        const k = T - 1.05;
        ctx.shake(Math.max(0, 1.1 - k * 0.9));
        ctx.get('rachas', cracks).at(C, Math.min(6.5, 0.6 + k * 12), 1 - seq([[3.0, 0], [4.0, 1]], T), 3.7);
        const R2 = 0.6 + k * 5.2;
        ctx.get('onda', quake).at(C, R2, 0.7 * Math.max(0, 1 - k / 1.7));
        ctx.get('poPe', FX.volume).set(V3(C.x, 0.4, C.z), 1.0, k / 1.4, { seed: 8.2, dens: 6, rise: 0.4, smoke: [0.82, 0.68, 0.5] });
        ctx.get('lascas', () => FX.debris(30, 19, [[180, 144, 100], [150, 116, 80], [210, 180, 136], [110, 90, 70]])).at(V3(C.x, 0.1, C.z), k);
        // a onda chega no alvo e ele salta
        const d = Math.hypot(0.8 - C.x, RZ - C.z), hitT = (d - 0.6) / 5.2;
        const up = seq([[hitT, 0], [hitT + 0.25, 1, 'out'], [hitT + 0.55, 0, 'in']], k);
        R.place(0.8, RZ - 0.4 * seq([[hitT, 0], [hitT + 0.55, 1]], k), 1.3 * up);
        R.lean(-0.7 * seq([[hitT, 0], [hitT + 0.4, 1], [hitT + 1.6, 1], [hitT + 2.2, 0]], k)); R.armsOut(0.5 * up);
      }
      return;
    }
  }

  window.MOBS = window.MOBS || [];
  const fixed = [variant(4), variant(22), variant(57)];
  fixed[0].skin = SKINS[0]; fixed[1].skin = SKINS[1]; fixed[1].scar = true; fixed[2].skin = SKINS[3]; fixed[2].chipped = true;
  for (const v of fixed) v.belly = mix(BELLY, v.skin, 0.08);
  const def = v => ({ def: TOON.snap(rigDef(painters(v), v, false)), low: TOON.snap(rigLow(painters(v), v)) });
  window.MOBS.push({
    id: 'tiranossauro', nome: 'Tiranossauro', bioma: 'Dinossauros', tier: 'Grandão · forte · tier 5', refX: 5,
    variants: fixed.map((v, i) => ({ nome: ['Marrom', 'Verde', 'Roxo'][i], v, ...def(v) })),
    randomVariant: () => { const v = variant(Math.floor(Math.random() * 1e5)); return { nome: 'Sorteado', v, ...def(v) }; },
    anim, modes: [['parado', 'Parado'], ['andar', 'Andar'], ['investida', 'Investida'], ['pisao', 'Pisão Sísmico']],
    cam: 10, lookY: 1.9, lookZ: { investida: -5, pisao: -4 }, camFar: { investida: 19, pisao: 16 }, camYaw: { investida: -1.35, pisao: -0.9 },
    info: {
      'Tamanho': '3,6 blocos de altura, 7 de comprimento',
      'Vida': '220 (tier 5)',
      'Jeito': 'Territorial e sozinho. Ruge quando você entra no espaço dele; se continuar, ataca. Come os outros dinos se estiver com fome.',
      'Investida': 'Ruge (aviso), abaixa a cabeça e corre em linha reta derrubando árvores e blocos fracos. Quem é atropelado voa longe. Ele demora pra frear: dá pra contra-atacar por trás.',
      'Pisão Sísmico': 'Levanta a pata alta e pisa: o chão racha e uma onda de terra corre pra fora até 6 blocos. Pular na hora certa escapa.',
      'Solta': 'Carne grande de dinossauro (enche muito a fome), couro grosso; raro: dente de tiranossauro.',
      'Variações': 'Cor do couro, manchas, quantos calombos nas costas, cicatriz e dente quebrado sorteados.',
    },
  });
})();
