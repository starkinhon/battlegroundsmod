#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/shigaraki.glsl: change it there.
uniform float Time;
uniform vec4 Veil;
// where the game's sun is, for the skies whose sun goes with it (w 0: each sky's own place for it)
uniform vec4 Sun;
// the same sky drawn first in a smaller picture (ArenaSky); SmallSize 0: this is that drawing
uniform sampler2D Small;
uniform vec2 SmallSize;
uniform vec2 Picture;
in vec3 vD;
out vec4 fragColor;
float h31(vec3 p) { p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.x + p.y) * p.z); }
float vn(vec3 p) {
    vec3 i = floor(p), f = fract(p); f = f * f * (3. - 2. * f);
    return mix(mix(mix(h31(i), h31(i + vec3(1, 0, 0)), f.x), mix(h31(i + vec3(0, 1, 0)), h31(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(h31(i + vec3(0, 0, 1)), h31(i + vec3(1, 0, 1)), f.x), mix(h31(i + vec3(0, 1, 1)), h31(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}
float fb(vec3 p) { float s = 0., a = .5; for (int i = 0; i < 5; i++) { s += a * vn(p); p = p * 2.03 + 7.1; a *= .5; } return s; }
// where a direction lands on the plane that faces k: x to the right, y up, in tangents; z < 0 behind
vec3 facing(vec3 d, vec3 k) { vec3 x = normalize(cross(k, vec3(0, 1, 0))), y = cross(x, k); float m = dot(d, k); return vec3(dot(d, x), dot(d, y), m) / vec3(max(m, .001), max(m, .001), 1.); }
// painted clouds on a flat ceiling: colour and how much of the sky they hide. cover: the higher, the fewer
vec4 puffs(vec3 d, float scale, float cover, vec2 wind, vec2 sun, vec3 lit, vec3 shade) {
    if (d.y < .01) return vec4(0.);
    vec2 p = d.xz / (d.y + .16) * scale + wind; float n = fb(vec3(p, 3.)); if (n < cover) return vec4(0.);
    float n2 = fb(vec3(p + sun * .22, 3.)), l = clamp((n - n2) * 3.6 + .62, 0., 1.), a = smoothstep(cover, cover + .045, n);
    return vec4(mix(shade, lit, smoothstep(.15, .85, l)), a * smoothstep(.01, .10, d.y));
}
// Jaku turned to dust: a hard blue noon over it, shafts of light, and the ash of the city still going up
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(-.5203, .7434, -.4204); float h = max(d.y, 0.), az = atan(d.x, -d.z); vec3 c = mix(vec3(.50, .66, .83), vec3(.065, .215, .60), pow(clamp(h * 1.6, 0., 1.), .55));
    vec4 p = puffs(d, 1.25, .555, vec2(t * .009, 1.), SUN.xz, vec3(1.), vec3(.56, .69, .88)); c = mix(c, p.rgb, p.a * .96);
    float m = max(dot(d, SUN), 0.); c += vec3(1., .95, .84) * (pow(m, 900.) * 2. + pow(m, 40.) * .22 + pow(m, 6.) * .10);
    // shafts out of the sun, in the dust
    vec3 f = facing(d, SUN); if (f.z > .02) { float a = atan(f.y, f.x), s = vn(vec3(cos(a) * 7., sin(a) * 7., t * .05)) * vn(vec3(cos(a) * 17., sin(a) * 17., 3. - t * .04)); c += vec3(.95, .90, .78) * smoothstep(.20, .62, s) * smoothstep(.12, .5, length(f.xy)) * exp(-h * 1.7) * .26; }
    // the haze of ground concrete, and columns of it that lean with the wind
    float lean = az + h * .55; vec3 q = vec3(cos(lean) * 4.2, sin(lean) * 4.2, h * 3.4 - t * .030); float n = fb(q), n2 = fb(q * 2.6 + n * 1.5);
    float tall = .10 + .62 * pow(vn(vec3(cos(az) * 2.1, sin(az) * 2.1, 7.)), 2.), dust = smoothstep(tall, tall * .12, h + (n - .5) * .34) * (.42 + .75 * smoothstep(.34, .62, n2));
    vec3 g = mix(vec3(.31, .275, .27), vec3(.80, .725, .64), smoothstep(.34, .66, n2 + .22 * dot(d, SUN))); c = mix(c, g, clamp(dust, 0., .94));
    c = mix(c, vec3(.72, .67, .60), exp(-h * 15.) * .75);
    // grains of the city: black flakes breaking up as they rise
    for (int i = 0; i < 2; i++) {
        float s = i == 0 ? 26. : 58., F = float(i); vec2 u = vec2(az * s * .62 + h * 5., h * s - t * (.55 + .5 * F)), k = floor(u), w = fract(u) - .5; float r = h31(vec3(k, F));
        w -= (vec2(h31(vec3(k, 4.)), h31(vec3(k, 6.))) - .5) * .6; float a = r * 50. + t * (r - .1), e = abs(w.x * cos(a) - w.y * sin(a)) * 1.7 + abs(w.x * sin(a) + w.y * cos(a));
        if (d.y > 0. && r < .30 * smoothstep(.62, .05, h)) c = mix(c, vec3(.115, .10, .105), smoothstep(.02, -.02, e - .05 - .40 * r) * .9);
    }
    return mix(c, vec3(.68, .63, .565), smoothstep(.012, -.012, d.y));
}
vec3 stars(vec3 d, float t, vec3 c) { return vec3(0.); }
// What lies between the small pixels is known where they run straight on from one to the next, however fast; only where they bend
// (an edge, a thread of light) is the sky worked out.
vec3 px(ivec2 i) { return texelFetch(Small, clamp(i, ivec2(0), ivec2(SmallSize) - 1), 0).rgb; }
vec3 between() {
    vec2 at = gl_FragCoord.xy / Picture; ivec2 i = ivec2(floor(at * SmallSize - .5));
    vec3 a = px(i), b = px(i + ivec2(1, 0)), c = px(i + ivec2(0, 1)), d = px(i + 1), r = max(max(a, b), max(c, d)) - min(min(a, b), min(c, d));
    if (max(r.r, max(r.g, r.b)) > .021) {
        vec3 x = max(max(abs(px(i + ivec2(-1, 0)) + b - 2. * a), abs(a + px(i + ivec2(2, 0)) - 2. * b)), max(abs(px(i + ivec2(-1, 1)) + d - 2. * c), abs(c + px(i + ivec2(2, 1)) - 2. * d)));
        vec3 y = max(max(abs(px(i + ivec2(0, -1)) + c - 2. * a), abs(a + px(i + ivec2(0, 2)) - 2. * c)), max(abs(px(i + ivec2(1, -1)) + d - 2. * b), abs(b + px(i + ivec2(1, 2)) - 2. * d)));
        x += y; if (max(x.r, max(x.g, x.b)) > .080) return sky(normalize(vD), Time);
    }
    return texture(Small, at).rgb;
}
void main() {
    if (Veil.a >= 1.) { fragColor = vec4(Veil.rgb, 1.); return; }
    vec3 c = SmallSize.x > 0. ? between() : sky(normalize(vD), Time);
    if (SmallSize.x > 0.) c += stars(normalize(vD), Time, c);
    fragColor = vec4(mix(c, Veil.rgb, Veil.a), 1.);
}
