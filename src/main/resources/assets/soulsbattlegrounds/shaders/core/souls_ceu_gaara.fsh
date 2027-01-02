#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/gaara.glsl: change it there.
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
// the night Deidara came to Suna: the huge full moon over the residence, stars, thin cloud, sand lifted by the wind
const vec3 MOON = vec3(.2873, .3420, -.8947);
vec3 stars(vec3 d, float t, vec3 c) {
    if (d.y < .02) return vec3(0.); vec3 q = d * 150., i = floor(q); float r = h31(i); if (r < .986) return vec3(0.);
    float k = smoothstep(.34, .04, length(fract(q) - .5)) * (.55 + .45 * sin(t * (1. + r * 9.) + r * 900.)); return mix(vec3(.65, .82, 1.), vec3(1., .95, .82), fract(r * 731.)) * k * smoothstep(.03, .28, d.y) * smoothstep(.975, .955, dot(d, MOON)) * smoothstep(.62, .30, dot(c, vec3(.33)));
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z), m = dot(d, MOON);
    vec3 c = mix(vec3(.31, .50, .69), vec3(.10, .24, .50), smoothstep(.0, .25, h)); c = mix(c, vec3(.022, .055, .19), smoothstep(.2, .9, h));
    c += vec3(.36, .56, .74) * (pow(max(m, 0.), 7.) * .26 + pow(max(m, 0.), 50.) * .42);
    vec3 f = facing(d, MOON); float q = length(f.xy) / .155;
    if (f.z > 0. && q < 1.04) { vec2 u = f.xy / .155; float n = fb(vec3(u * 1.7 + 3., 1.)), k = fb(vec3(u * 4.6, 7.)); vec3 s = mix(vec3(.97, 1., .98), vec3(.62, .79, .88), smoothstep(.46, .66, n)); s = mix(s, vec3(.80, .92, .95), smoothstep(.52, .62, k) * .45); s *= 1. - .16 * q * q; c = mix(c, s, smoothstep(1.015, .985, q)); }
    vec2 p = d.xz / (h + .16); float n = fb(vec3(p.x * .55 + t * .006, p.y * 1.7, 3.)), n2 = fb(vec3(p.x * 1.4 + t * .010, p.y * 4., 8.)), v = smoothstep(.55, .74, n * .62 + n2 * .44); c = mix(c, mix(vec3(.20, .33, .54), vec3(.72, .86, .94), pow(max(m, 0.), 10.)), v * .62 * smoothstep(.02, .15, d.y));
    vec3 o = vec3(cos(az), sin(az), 0.); float s = vn(vec3(o.xy * 6. + t * .05, h * 16.)) * vn(vec3(o.xy * 17. + t * .12, h * 40.)); c = mix(c, vec3(.52, .60, .66), s * exp(-h * 11.) * .9);
    return mix(c, vec3(.27, .43, .60), max(exp(-h * 40.) * .6, smoothstep(.003, -.012, d.y)));
}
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
