#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The Kaioken's liquid outline (GokuFx), the approved preview's own shader (goku-previa, Stark 2026-11-29): only on the
// body's edges, outside the silhouette a thin red border with an almost white thread hugging the body, thicker and
// thinner from place to place, running upward like a liquid, and a faint red glow past it. MaskSampler holds the
// bodies (red = 1); Thick is the border's width in pixels.
uniform sampler2D DiffuseSampler;
uniform sampler2D MaskSampler;
uniform vec2 Screen; uniform float Thick; uniform float Time; uniform float Amt;
in vec2 uv; out vec4 fragColor;
float h21(vec2 p){ p = fract(p * vec2(123.34, 456.21)); p += dot(p, p + 45.32); return fract(p.x * p.y); }
float vnoise(vec2 p){ vec2 i = floor(p), f = fract(p); f = f * f * (3.0 - 2.0 * f);
  return mix(mix(h21(i), h21(i + vec2(1, 0)), f.x), mix(h21(i + vec2(0, 1)), h21(i + vec2(1, 1)), f.x), f.y); }
float fbm(vec2 p){ return 0.55 * vnoise(p) + 0.3 * vnoise(p * 2.1 + 5.2) + 0.15 * vnoise(p * 4.3 - 1.7); }
void main(){
  vec3 base = texture(DiffuseSampler, uv).rgb;
  vec2 px = 1.0 / Screen;
  // o líquido: o desenho escorre pra cima (o ruído anda no sentido de +y da tela) e a espessura muda de lugar pra lugar
  vec2 q = uv * Screen / max(Thick * 5.0, 1.0);
  float n1 = fbm(q * vec2(1.0, 0.7) + vec2(0.0, -Time * 1.5));
  float n2 = fbm(q * 1.6 + vec2(3.1, -Time * 2.2));
  float n3 = fbm(q * 1.3 + vec2(-Time * 0.6, 7.0 - Time * 1.1));
  float blob = smoothstep(0.55, 0.85, fbm(q * 0.6 + vec2(1.7, -Time * 1.1)));   // gotas grossas que sobem
  float th = Thick * (0.5 + 0.9 * n1 * n1 + 0.2 * n2 + 1.5 * blob);
  vec2 warp = (vec2(n2, n3) - 0.5) * Thick * 0.45 * px;
  float m = texture(MaskSampler, uv).r;
  float d = 1e3;
  if (m < 0.5) {
    // distância até o corpo: anéis crescentes, o primeiro que acha é o mais perto
    for (int r = 1; r <= 9; r++) {
      float rad = float(r) / 9.0 * Thick * 3.2;
      bool hit = false;
      for (int k = 0; k < 14; k++) {
        float a = float(k) / 14.0 * 6.2832 + float(r) * 0.41;
        if (texture(MaskSampler, uv + warp + vec2(cos(a), sin(a)) * rad * px).r > 0.5) { hit = true; break; }
      }
      if (hit) { d = rad; break; }
    }
  } else {
    // dentro do corpo: só um fio de luz colado na borda
    for (int r = 1; r <= 3; r++) {
      float rad = float(r) * max(1.0, Thick * 0.12);
      bool hit = false;
      for (int k = 0; k < 10; k++) {
        float a = float(k) / 10.0 * 6.2832;
        if (texture(MaskSampler, uv + vec2(cos(a), sin(a)) * rad * px).r < 0.5) { hit = true; break; }
      }
      if (hit) { d = -rad; break; }
    }
  }
  vec3 red = vec3(1.0, 0.07, 0.04), pink = vec3(1.0, 0.3, 0.2), white = vec3(1.0, 0.86, 0.78);
  vec3 o = base;
  if (d < 900.0 && d >= 0.0) {
    float t = d / max(th, 0.5);
    float band = 1.0 - smoothstep(0.6, 1.0, t);           // borda líquida (ponta dura, estilo anime)
    float core = 1.0 - smoothstep(0.18, 0.42, t);         // fio claro colado no corpo
    float halo = exp(-max(t - 0.8, 0.0) * 2.2) * 0.45 * (1.0 - band);   // brilho rosa por fora da borda
    vec3 c = mix(mix(red, pink, 1.0 - t), white, core);
    o = mix(base, c, clamp(band * 0.92, 0.0, 1.0) * Amt) + red * halo * Amt;
  } else if (d < 0.0) {
    float k = 1.0 - (-d) / (3.0 * max(1.0, Thick * 0.12));
    o = mix(base, white, 0.55 * k * Amt);
  }
  fragColor = vec4(o, 1.0);
}
