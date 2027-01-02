#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/ino.glsl: change it there.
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
// spring over Konoha: a light sky, a few round clouds, cherry petals blown across it
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.96, .91, .95), vec3(.58, .82, .97), smoothstep(.0, .22, h)); c = mix(c, vec3(.18, .55, .92), smoothstep(.16, .85, h));
    vec4 a = puffs(d, .95, .585, vec2(t * .004, 8.), vec2(.6, -.7), vec3(1.), vec3(.80, .82, .95)); c = mix(c, a.rgb, a.a * .95);
    vec2 p = d.xz / (h + .3); float w = fb(vec3(p.x * .5 + t * .006, p.y * 2.2, 5.)); c = mix(c, vec3(1., .95, .98), smoothstep(.56, .74, w) * .4 * smoothstep(.03, .2, d.y));
    // petals: turning specks carried by the wind on two heights
    for (int i = 0; i < 2; i++) {
        float F = float(i); vec2 q = d.xz / (h + .22) * (9. + 6. * F) + vec2(t * (.34 + .16 * F), sin(t * .3 + F) * .5 + t * .10), k = floor(q); float r = h31(vec3(k, F)); if (r < .80) continue;
        vec2 u = fract(q) - .5 - (vec2(h31(vec3(k, 3.)), h31(vec3(k, 4.))) - .5) * .5; float s = t * (1. + r) + r * 40.; u = mat2(cos(s), sin(s), -sin(s), cos(s)) * u; u.y *= 1.5 + .9 * sin(s * 1.7); c = mix(c, mix(vec3(1., .62, .76), vec3(1., .86, .91), fract(r * 37.)), smoothstep(.13, .09, length(u)) * smoothstep(.10, .24, d.y) * .9);
    }
    vec3 o = vec3(cos(az), sin(az), 0.); float r1 = .022 + .050 * pow(fb(o * 3.1 + 5.), 1.4) + .003 * vn(o * 55.), r2 = .010 + .034 * pow(fb(o * 4.7 + 2.), 1.4) + .004 * vn(o * 70. + 1.);
    c = mix(c, vec3(.60, .78, .88), smoothstep(.0015, -.0015, h - r1)); c = mix(c, vec3(.44, .69, .64), smoothstep(.0015, -.0015, h - r2));
    return mix(c, vec3(.88, .93, .95), max(exp(-h * 48.) * .55, smoothstep(.003, -.012, d.y)));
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
