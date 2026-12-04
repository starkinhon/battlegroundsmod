// Pterodáctilo, o dino que voa (céu de Paozu, Terras do Dragão e Deserto). Como o do desenho: bicão comprido,
// crista pra trás, olho bravo, asa de pele com nervuras. Fica rodando no céu e desce pra pegar.
// Golpes: Mergulho (fecha as asas, mergulha, agarra o alvo com os pés, sobe e solta lá de cima) e Ventania (para no
// ar e bate as asas com força: um vendaval de areia empurra o alvo pra trás).
'use strict';
(() => {
  const { n3, mix, mul } = ENG;
  const { seq, loop } = FX;
  const fr = x => x - Math.floor(x);
  const cel = ENG.cel;
  const V3 = (x, y, z) => new THREE.Vector3(x, y, z);

  // Cara de Dragon Ball (Stark 2026-12-04): o pterodáctilo do desenho, corpo gordinho azul ou vermelho com barriga
  // creme, cabeção com olho bravo, bicão comprido com dentinhos, crista grande pra trás e asa enorme de pele bege.
  const SKINS = [[70, 120, 196], [206, 70, 64], [130, 92, 170], [76, 150, 110], [214, 130, 52]];
  const WINGS = [[232, 190, 120], [238, 164, 134], [206, 172, 222], [210, 206, 122], [238, 196, 126]];
  const BELLY = [250, 230, 170];
  function variant(seed) {
    const R = FX.rnd(seed);
    const i = Math.floor(R() * SKINS.length);
    const skin = SKINS[i].map(c => c * (0.94 + R() * 0.1));
    return { seed, skin, belly: mix(BELLY, skin, 0.08), wing: WINGS[i], crest: R() < 0.5 ? [226, 70, 50] : [244, 196, 60], torn: R() < 0.3, big: R() < 0.3 };
  }

  function painters(v) {
    const S = v.seed, K = TOON.kit(v, S), { flat, ink } = TOON;
    const P = {};
    P.hide = q => (q.f === 'bottom' || ((q.f === 'west' || q.f === 'east') && q.ny > 0.7) || (q.f === 'north' && q.b.belly)) ? K.belly(q, 1.8) : K.skin(q);
    P.limb = K.skin;
    P.head = q => {
      let c = K.skin(q);
      if (q.f === 'west' || q.f === 'east') c = TOON.eye(c, q.pz, q.py, 4.2, 2.0, 1.6, v.skin, 0.7);
      return c;
    };
    P.beak = q => { let c = ink(flat([240, 196, 92], q), q); if (q.f === 'top' && q.b.mouth) c = [168, 58, 68]; return c; };
    P.tooth = q => flat([250, 246, 230], q);
    P.crest = q => {
      const k = q.pz / q.b.d, top = q.b.h * (1 - k * k) + 0.4;
      if ((q.b.h - q.py) > top) return null;
      if (q.f === 'top' || q.f === 'bottom') return null;
      return ink(flat(v.crest, q), q);
    };
    // pele da asa: bege chapado, borda de trás em arcos entre os dedos, dedos marcados, borda escura (o traço)
    P.wing = (len, depth, inner, D) => q => {
      if (q.f !== 'top' && q.f !== 'bottom') return null;
      const x = D ? 1 - q.px / len : q.px / len;
      const edge = depth * (inner ? 1 - 0.15 * x : (1 - x) * 0.95 + 0.05) - 1.0 * Math.abs(Math.sin(x * Math.PI * (inner ? 2 : 1.5)));
      if (q.pz > edge) return null;
      if (v.torn && !inner && x > 0.45 && x < 0.55 && q.pz > edge * 0.5) return null;
      let c = mul(v.wing, q.f === 'top' ? 1.04 : 0.86);
      const vein = Math.abs(((q.pz / Math.max(1, edge) * 2 + x * 0.8) % 1) - 0.5);
      if (vein < 0.035) c = mul(c, 0.8);
      if (q.pz > edge - 0.7) c = mul(c, 0.74);
      if (q.pz < 0.7) c = flat(v.skin, q);
      return c;
    };
    P.claw = q => flat([58, 44, 40], q);
    return P;
  }

  function rigDef(P, v, low) {
    const k = v.big ? 1.15 : 1;
    const wing = s => {
      const D = s < 0;
      const L1 = 12 * k, L2 = 16 * k;
      return {
        name: D ? 'asaD' : 'asaE', pivot: [s * 3.2, -1.8, -2.4], boxes: [
          { x: D ? -L1 : 0, y: -1, z: -1.2, w: L1, h: 2, d: 2.4, p: P.limb },
          ...(low ? [] : [{ x: D ? -L1 : 0, y: -0.15, z: 0.6, w: L1, h: 0.3, d: 10 * k, p: P.wing(L1, 10 * k, true, D) }]),
        ],
        kids: [{
          name: D ? 'pontaD' : 'pontaE', pivot: [s * L1, 0, 0], boxes: [
            { x: D ? -L2 : 0, y: -0.7, z: -0.9, w: L2, h: 1.4, d: 1.8, p: P.limb },
            { x: D ? -L2 : 0, y: -0.15, z: 0.4, w: L2, h: 0.3, d: 9.6 * k, p: P.wing(L2, 9.6 * k, false, D) },
            { x: -0.7, y: -0.5, z: -2.8, w: 1.4, h: 1.2, d: 2, p: P.claw },
          ],
        }],
      };
    };
    const teeth = [];
    if (!low) for (let i = 0; i < 4; i++) for (const sd of [-1, 1]) teeth.push({ x: sd < 0 ? -1.5 : 0.7, y: 0.4, z: -14 + i * 2.2, w: 0.8, h: 1, d: 0.8, p: P.tooth });
    return {
      name: 'raiz', pivot: [0, 0, 0], kids: [{
        name: 'corpo', pivot: [0, 8, 0], boxes: [
          { x: -3.6, y: -3.4, z: -5.8, w: 7.2, h: 7.2, d: 11, p: P.hide },
          { x: -3, y: 3.4, z: -4.6, w: 6, h: 1.4, d: 8, p: P.hide },            // barriguinha
        ], kids: [
          {
            name: 'pescoco', pivot: [0, -1.4, -5.4], rot: [0.9, 0, 0], boxes: [{ x: -1.8, y: -5.6, z: -1.8, w: 3.6, h: 6, d: 3.6, p: P.hide, belly: true }],
            kids: [{
              name: 'cabeca', pivot: [0, -5.2, 0], rot: [-0.9, 0, 0], boxes: [
                { x: -2.6, y: -3.2, z: -4.6, w: 5.2, h: 4.6, d: 7, p: P.head },
                { x: -1.7, y: -2.2, z: -15.4, w: 3.4, h: 2.6, d: 11, p: P.beak },
                { x: -0.4, y: -8.6, z: 0.2, w: 0.8, h: 6.4, d: 8.4, p: P.crest },
                ...teeth,
              ],
              kids: [{ name: 'mandibula', pivot: [0, 0.4, -3.4], rot: [0.12, 0, 0], boxes: [{ x: -1.5, y: 0, z: -11.4, w: 3, h: 1.4, d: 11.6, p: P.beak, mouth: true }] }],
            }],
          },
          wing(-1), wing(1),
          { name: 'pernaD', pivot: [-1.8, 2.6, 3], rot: [1.2, 0, 0], boxes: [{ x: -0.9, y: 0, z: -0.9, w: 1.8, h: 4.6, d: 1.8, p: P.limb }], kids: [{ name: 'peD', pivot: [0, 4.4, 0], boxes: [{ x: -1.2, y: 0, z: -2, w: 2.4, h: 1, d: 2.6, p: P.claw }] }] },
          { name: 'pernaE', pivot: [1.8, 2.6, 3], rot: [1.2, 0, 0], boxes: [{ x: -0.9, y: 0, z: -0.9, w: 1.8, h: 4.6, d: 1.8, p: P.limb }], kids: [{ name: 'peE', pivot: [0, 4.4, 0], boxes: [{ x: -1.2, y: 0, z: -2, w: 2.4, h: 1, d: 2.6, p: P.claw }] }] },
          { name: 'cauda', pivot: [0, -0.5, 5], rot: [-0.1, 0, 0], boxes: [{ x: -0.9, y: -0.9, z: 0, w: 1.8, h: 1.8, d: 5, p: P.hide }] },
        ],
      }],
    };
  }

  // vendaval: listras de areia que correm do pterodáctilo até o alvo, cada uma com altura e atraso próprios
  function gust() {
    const N = 26, SEG = 14;
    const pos = new Float32Array(N * (SEG + 1) * 2 * 3), al = new Float32Array(N * (SEG + 1) * 2), idx = [];
    for (let l = 0; l < N; l++) for (let s = 0; s < SEG; s++) { const a = (l * (SEG + 1) + s) * 2; idx.push(a, a + 1, a + 2, a + 1, a + 3, a + 2); }
    const geo = new THREE.BufferGeometry(); geo.setIndex(idx);
    geo.setAttribute('position', new THREE.BufferAttribute(pos, 3)); geo.setAttribute('al', new THREE.BufferAttribute(al, 1));
    const m = new THREE.Mesh(geo, new THREE.ShaderMaterial({
      transparent: true, depthWrite: false, side: THREE.DoubleSide,
      vertexShader: 'attribute float al; varying float vA; void main(){ vA=al; gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.0); }',
      fragmentShader: 'varying float vA; void main(){ gl_FragColor = vec4(vec3(0.93,0.84,0.66), vA); }',
    }));
    m.frustumCulled = false;
    const R = FX.rnd(404), L = [];
    for (let l = 0; l < N; l++) L.push({ x: (R() - 0.5) * 2.6, y: 0.2 + R() * 2.2, dl: R() * 0.8, len: 1.2 + R() * 2.2, sp: 7 + R() * 5, wob: R() * 6, w: 0.015 + R() * 0.03 });
    m.at = (from, to, age) => {
      m.visible = true;
      L.forEach((l, i) => {
        const a = age - l.dl;
        const head = a * l.sp;
        for (let s = 0; s <= SEG; s++) {
          const f = s / SEG, d = head - (1 - f) * l.len;
          const z = from.z + (to.z - from.z) * Math.min(1.2, d / Math.abs(to.z - from.z));
          const y = l.y + 0.12 * Math.sin(d * 2 + l.wob), x = l.x * (0.6 + 0.4 * Math.min(1, d / 6)) + 0.08 * Math.sin(d * 3 + l.wob);
          const k = (i * (SEG + 1) + s) * 2;
          pos.set([x, y - l.w, z, x, y + l.w, z], k * 3);
          const vis = a > 0 && d > 0 && d < Math.abs(to.z - from.z) + 2 ? Math.sin(Math.PI * f) * 0.7 * (1 - Math.max(0, age - 1.6) / 0.6) : 0;
          al[k] = al[k + 1] = Math.max(0, vis);
        }
      });
      geo.attributes.position.needsUpdate = true; geo.attributes.al.needsUpdate = true;
    };
    return m;
  }

  function anim(P, t, mode, a, obj, e, ctx) {
    const r = (n, x, y, z) => { if (!P[n]) return; const o = P[n].obj.rotation; o.x += x; o.y += y; o.z += z; };
    const flap = (ph, amp) => {
      const w = Math.sin(ph * Math.PI * 2), w2 = Math.sin(ph * Math.PI * 2 - 0.9);
      r('asaD', 0, 0, -0.75 * w * amp); r('asaE', 0, 0, 0.75 * w * amp);
      r('pontaD', 0, 0, -0.45 * w2 * amp); r('pontaE', 0, 0, 0.45 * w2 * amp);
      P.corpo.obj.position.y += 1.2 * w * amp;
    };
    const glide = k => { r('asaD', 0, 0, 0.12 * k); r('asaE', 0, 0, -0.12 * k); };

    if (mode === 'parado') {
      // plana em círculo devagar, batendo a asa de vez em quando
      obj.position.y += 2.2;
      const ph = fr(t / 3.2);
      const fl = ph < 0.35 ? 1 : 0;
      if (fl) flap(ph / 0.35 * 2, 0.8); else glide(1);
      r('corpo', 0, 0, 0.18 * Math.sin(t * 0.6));
      r('cabeca', 0, 0.25 * Math.sin(t * 0.9), 0);
      r('mandibula', 0.25 * seq([[0.6, 0], [0.64, 1], [0.7, 0], [0.74, 1], [0.8, 0]], fr(t / 4.6)), 0, 0);
      return;
    }
    if (mode === 'andar') {
      obj.position.y += 2.2;
      flap(t * 1.4, 1);
      r('corpo', 0.08, 0, 0);
      r('pescoco', -0.05 * Math.sin(t * 1.4 * Math.PI * 2), 0, 0);
      return;
    }

    if (mode === 'mergulho') {
      const T = t % 4.4;
      const R = ctx.ref; const RZ = -6; R.place(0, RZ, 0);
      // grita, fecha as asas e mergulha em cima do alvo; pega com os pés, sobe batendo as asas e solta
      const scream = seq([[0, 0], [0.15, 1], [0.6, 1], [0.7, 0]], T);
      const dive = seq([[0.65, 0], [1.25, 1, 'in']], T);
      const grab = T > 1.25 && T < 2.9 ? 1 : 0;
      const climb = seq([[1.3, 0], [2.9, 1, 'out']], T);
      const away = seq([[2.9, 0], [3.8, 1, 'out']], T);
      r('mandibula', 0.6 * scream * Math.max(0, Math.sin(T * 30)) + 0.5 * scream, 0, 0);
      r('pescoco', -0.3 * scream, 0, 0);
      const start = V3(0, 5.5, 0), low = V3(0, 0.9, RZ + 0.1), top = V3(0, 6.5, RZ - 2.5), far = V3(0, 7.5, RZ - 9);
      let p;
      if (T < 0.65) p = start.clone();
      else if (T < 1.25) p = start.clone().lerp(low, dive);
      else if (T < 2.9) p = low.clone().lerp(top, climb);
      else p = top.clone().lerp(far, away);
      obj.position.set(p.x, p.y + 1.5, p.z);
      if (T < 0.65) flap(T * 1.6, 0.8);
      else if (T < 1.25) { r('asaD', 0, 0.9 * dive, 0.6 * dive); r('asaE', 0, -0.9 * dive, -0.6 * dive); r('corpo', 0.75 * dive, 0, 0); r('cabeca', -0.4 * dive, 0, 0); }
      else flap(T * 1.8, 1.1);
      r('pernaD', -1.6 * (grab + dive * 0.6), 0, 0); r('pernaE', -1.6 * (grab + dive * 0.6), 0, 0);
      // o alvo pendurado nos pés, depois cai
      if (grab) { R.place(p.x, p.z + 0.15, p.y - 2.0); R.armsOut(0.8); R.lean(0.15 * Math.sin(T * 6)); ctx.shake(T < 1.4 ? 0.6 : 0); }
      if (T >= 2.9) {
        const f = seq([[2.9, 0], [3.55, 1, 'in']], T);
        R.place(top.x, top.z + 0.15 - 0.6 * f, (top.y - 2.0) * (1 - f)); R.armsOut(0.8 * (1 - f)); R.lean(-1.3 * f);
        if (T > 3.55 && T < 4.3) { ctx.shake(Math.max(0, 0.7 - (T - 3.55))); ctx.get('queda', FX.volume).set(V3(0, 0.3, RZ - 2.4), 0.7, (T - 3.55) / 0.75, { seed: 6.6, dens: 6, rise: 0.3, smoke: [0.84, 0.72, 0.54] }); }
      }
      if (T > 1.2 && T < 2.2) ctx.get('poAgarra', FX.volume).set(V3(0, 0.3, RZ), 0.8, (T - 1.2) / 1.0, { seed: 2.2, dens: 5, rise: 0.4, smoke: [0.84, 0.72, 0.54] });
      return;
    }

    if (mode === 'ventania') {
      const T = t % 3.8;
      const R = ctx.ref; const RZ = -5.5; R.place(0, RZ, 0);
      // para no ar, abre as asas pra trás e bate três vezes com força
      obj.position.y += 1.8;
      const open = seq([[0, 0], [0.5, 1, 'out']], T);
      const beats = T > 0.5 && T < 2.3 ? (T - 0.5) / 0.6 : 0;
      r('corpo', -0.55 * open, 0, 0); r('pescoco', 0.3 * open, 0, 0); r('cabeca', 0.25 * open, 0, 0);
      if (beats > 0) flap(beats + 0.25, 1.5); else { r('asaD', 0, -0.5 * open, -0.4 * open); r('asaE', 0, 0.5 * open, 0.4 * open); }
      r('mandibula', 0.5 * open, 0, 0);
      r('pernaD', -0.6 * open, 0, 0); r('pernaE', -0.6 * open, 0, 0);
      if (T > 0.6) {
        ctx.get('vento', gust).at(V3(0, 0, -0.5), V3(0, 0, RZ), T - 0.6);
        [0.62, 1.22, 1.82].forEach((bt, i) => {
          const age = (T - bt) / 1.3; if (age <= 0 || age >= 1) return;
          ctx.get('areia' + i, FX.volume).set(V3((i - 1) * 0.5, 0.4, -0.8 + (RZ + 1.5) * Math.min(1, age * 1.6)), 0.6 + 0.2 * i, age, { seed: 12.5 + i * 3.9, dens: 5, rise: 0.15, squash: 0.8, smoke: [0.86, 0.76, 0.58] });
          if (age < 0.15) ctx.shake(0.3);
        });
        // empurrado pra trás aos trancos, cobrindo o rosto
        const push = seq([[0.75, 0], [1.0, 0.35], [1.35, 0.4], [1.6, 0.75], [1.95, 0.8], [2.2, 1.2], [2.6, 1.3]], T);
        R.place(0, RZ - 2.2 * push, 0); R.lean(-0.25 * Math.min(1, push)); R.punch(-0.7 * Math.min(1, push * 2) * (1 - seq([[2.8, 0], [3.4, 1]], T)));
        ctx.blur(0.08 * (T < 2.6 ? 1 : 0));
      }
      return;
    }
  }

  window.MOBS = window.MOBS || [];
  const fixed = [variant(3), variant(17), variant(44)];
  fixed[0].skin = SKINS[0]; fixed[0].wing = WINGS[0]; fixed[1].skin = SKINS[1]; fixed[1].wing = WINGS[1]; fixed[1].torn = true; fixed[2].skin = SKINS[2]; fixed[2].wing = WINGS[2]; fixed[2].big = true;
  for (const v of fixed) v.belly = mix(BELLY, v.skin, 0.08);
  const def = v => ({ def: TOON.snap(rigDef(painters(v), v, false)), low: TOON.snap(rigDef(painters(v), v, true)) });
  window.MOBS.push({
    id: 'pterodactilo', nome: 'Pterodáctilo', bioma: 'Dinossauros', tier: 'Voador · tier 8', refX: 3,
    variants: fixed.map((v, i) => ({ nome: ['Azul', 'Vermelho (asa rasgada)', 'Roxo (grande)'][i], v, ...def(v) })),
    randomVariant: () => { const v = variant(Math.floor(Math.random() * 1e5)); return { nome: 'Sorteado', v, ...def(v) }; },
    anim, modes: [['parado', 'Planando'], ['andar', 'Voando'], ['mergulho', 'Mergulho'], ['ventania', 'Ventania']],
    cam: 8, lookY: 2.6, lookZ: { mergulho: -4, ventania: -2.6 }, camFar: { mergulho: 14, ventania: 10 }, camYaw: { mergulho: -1.4, ventania: -1.1 },
    info: {
      'Tamanho': 'Corpo de 1 bloco, asa aberta de 3,5 a 4 blocos',
      'Vida': '30 (tier 8)',
      'Jeito': 'Em dupla ou trio rodando alto. Ataca quem está sozinho ou voando perto. Pousa em pico de rocha e árvore alta.',
      'Mergulho': 'Grita (aviso), fecha as asas e mergulha. Se pegar, sobe uns 6 blocos com você nos pés e solta. Bater nele enquanto carrega faz soltar mais baixo.',
      'Ventania': 'Para no ar e bate as asas três vezes: um vendaval de areia empurra pra trás e atrapalha a visão. Quem está voando é jogado longe.',
      'Solta': 'Couro de asa (planador simples), carne; raro: crista de pterodáctilo.',
      'Variações': 'Cor do corpo e da asa, cor da crista, asa rasgada e tamanho sorteados.',
    },
  });
})();
