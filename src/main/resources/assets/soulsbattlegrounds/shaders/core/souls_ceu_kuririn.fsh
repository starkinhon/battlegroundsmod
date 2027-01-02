#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/kuririn.glsl: change it there.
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
// the day of the final: a deep blue-green sky and huge heads of cloud behind the hall, mint in the shade
float heap(vec3 q) {
    const mat3 A = mat3(.36, .48, -.80, -.80, .60, 0., .48, .64, .60); q = A * q; float b = 1. - abs(vn(q * 1.6) * 2. - 1.); q = A * q + 4.; float b2 = 1. - abs(vn(q * 3.7) * 2. - 1.); q = A * q + 9.;
    return b * .52 + b2 * .32 + (1. - abs(vn(q * 8.9) * 2. - 1.)) * .16;
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z); vec3 c = mix(vec3(.30, .70, .78), vec3(.035, .40, .58), smoothstep(0., .34, h)); c = mix(c, vec3(.012, .20, .40), smoothstep(.28, 1., h));
    vec4 p = puffs(d, 1.0, .60, vec2(t * .006, 5.), vec2(.5, .4), vec3(.93, 1., .98), vec3(.42, .74, .80)); c = mix(c, p.rgb, p.a * .7 * smoothstep(.45, .75, h));
    for (int i = 0; i < 3; i++) {
        float F = float(i), a = az + t * (.0012 + .0011 * F) + F * 2.2 + .5; vec2 o = vec2(cos(a), sin(a)); float big = vn(vec3(o * (1.9 + .6 * F), F * 7. + 1.)), front = .5 + .5 * cos(az);
        float top = (.13 + .60 * big * big + .10 * front) * (.62 + .22 * F) - .05 * F; if (h > top + .17) continue;
        vec3 q = vec3(o * (2.3 + .7 * F), h * (3.0 + .7 * F) - t * .010); float n = heap(q), e = top + (n - .55) * .24 - h, al = smoothstep(0., .008, e); if (al <= 0.) continue;
        float n2 = heap(q + vec3(-.06, .05, .24)), l = clamp(.68 + (n - n2) * 1.7 - e * .80, 0., 1.);
        vec3 w = mix(vec3(.36, .72, .76), vec3(.68, .91, .89), smoothstep(.12, .42, l)); w = mix(w, vec3(.98, 1., .97), smoothstep(.44, .64, l)); w = mix(w, vec3(.50, .83, .84), (1. - F * .5) * .34 + exp(-h * 9.) * .42); c = mix(c, w, al);
    }
    return mix(c, vec3(.62, .88, .87), max(exp(-h * 26.) * .6, smoothstep(.006, -.012, d.y)));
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
