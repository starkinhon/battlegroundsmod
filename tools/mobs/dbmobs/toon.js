// Pintura "desenho do Toriyama" dos dinos de Dragon Ball (Stark 2026-12-04): cor chapada por face, uma faixa mais
// escura embaixo dos lados, borda de cada face um tico mais escura (o traço), barriga creme em gomos e olho de desenho.
'use strict';
const TOON = (() => {
  const { n3, mix, mul } = ENG;
  const FACE = { top: 1.12, north: 1.0, west: 1.0, east: 0.86, south: 0.84, bottom: 0.7 };
  const flat = (c, q) => { let k = FACE[q.f]; if (q.f !== 'top' && q.f !== 'bottom' && q.ny > 0.78) k *= 0.9; return mul(c, k); };
  // coordenadas 2D dentro da face (a ao longo da largura, c ao longo da altura) e o tamanho dela
  const faceUV = q => {
    const b = q.b;
    if (q.f === 'top' || q.f === 'bottom') return [q.px, b.w, q.pz, b.d];
    if (q.f === 'north' || q.f === 'south') return [q.px, b.w, q.py, b.h];
    return [q.pz, b.d, q.py, b.h];
  };
  const edge = (q, min = 4) => { const [a, A, c, C] = faceUV(q); if (A < min || C < min) return false; const e = 0.55; return a < e || a > A - e || c < e || c > C - e; };
  const ink = (c, q) => edge(q) ? mul(c, 0.78) : c;
  // olho de desenho na lateral da cabeça: branco redondo, pupila grande pra frente, pálpebra brava em diagonal
  // z,y = posição na face (q.pz, q.py); ez,ey = centro; r = raio; angry = 0 (redondo) a 1 (bravo)
  function eye(c, z, y, ez, ey, r, skin, angry = 1, pupil = [20, 14, 12], iris = null) {
    const d = Math.hypot((z - ez) / 1.12, y - ey);
    let out = c;
    if (d < r) {
      out = [252, 250, 236];
      const pd = Math.hypot(z - (ez - r * 0.3), y - (ey + r * 0.08));
      if (iris && pd < r * 0.62) out = iris;
      if (pd < r * 0.38) out = pupil;
    }
    if (angry > 0) {
      const lid = ey - r * (0.55 - 0.25 * angry) + (ez - z) * 0.35 * angry;
      if (y < lid && y > lid - r * 0.3 && Math.abs(z - ez) < r * 1.2) out = [34, 22, 18];
      else if (y < lid - r * 0.3 && d < r * 1.05) out = mul(skin, 0.8);
    }
    return out;
  }
  function kit(v, S) {
    const skin = q => { let c = flat(v.skin, q); if (v.spots && q.f !== 'bottom' && n3(q.ax * 0.22, q.ay * 0.22, q.az * 0.22, 70 + S) > 0.7) c = mul(c, 0.84); return ink(c, q); };
    const belly = (q, step = 2.4) => { let c = flat(v.belly, q); if (((q.ay + 80) % step) < 0.45) c = mul(c, 0.82); return ink(c, q); };
    return { skin, belly, flat: c => q => flat(c, q), inkFlat: c => q => ink(flat(c, q), q), bump: q => ink(flat(mix(v.skin, [40, 30, 20], 0.22), q), q) };
  }
  // Medidas das caixas em pixel inteiro (Stark 2026-12-04: "linha de pixels errado"): com largura/altura/fundo
  // quebrados, a borda de uma face cai no meio de um texel e puxa a cor da face vizinha (céu da boca vermelho e
  // barriga creme apareciam em fiozinho na quina). Arredonda mantendo o centro; lâminas finas (< 0,5) ficam.
  function snap(def) {
    for (const b of def.boxes || []) for (const [k, pos] of [['w', 'x'], ['h', 'y'], ['d', 'z']]) {
      if (b[k] < 0.5) continue;
      const n = Math.max(1, Math.round(b[k]));
      b[pos] += (b[k] - n) / 2; b[k] = n;
    }
    for (const k of def.kids || []) if (k) snap(k);
    return def;
  }
  return { FACE, flat, edge, ink, eye, kit, faceUV, snap };
})();
