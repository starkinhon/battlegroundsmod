#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/madara.glsl: change it there.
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
// the Infinite Tsukuyomi: the red moon with the Rinne Sharingan on it, in the night over the desert
float tomoe(vec2 p, float ring, float turn, float size) {
    float r = length(p), k = 6.2831853 / 3., a = mod(atan(p.y, p.x) - turn + k * .5, k) - k * .5, s = a * ring;
    float head = length(vec2(s, r - ring)) - size, x = clamp(-s / (size * 2.9), 0., 1.);   // the tail runs behind the head and bends outwards
    float tail = abs(r - ring - size * (.15 + 1.05 * x * x)) - size * .82 * (1. - x); if (s > 0. || x >= 1.) tail = 1.;
    return min(head, tail);
}
vec3 sky(vec3 d, float t) {
    const vec3 M = vec3(0., .4540, -.8910); const float R = .335;
    vec3 f = facing(d, M); vec2 p = f.xy / R; float r = f.z > 0. ? length(p) : 9., h = max(d.y, 0.);
    vec3 c = mix(vec3(.105, .020, .028), vec3(.016, .026, .030), smoothstep(0., .55, h));
    c += vec3(.95, .13, .07) * (exp(-max(r - 1., 0.) * 5.5) * .62 + exp(-max(r - 1., 0.) * 1.3) * .16);
    if (r < 1.02) {
        float z = sqrt(max(1. - r * r, 0.)); vec3 n = vec3(p, z); float w = fb(n * 2.3 + 4.), w2 = fb(n * 6.5 + w * 2.), pulse = .96 + .04 * sin(t * .8);
        vec3 m = mix(vec3(.93, .30, .15), vec3(.80, .13, .12), smoothstep(-.6, .5, p.x + p.y * .3)); m = mix(m, vec3(.50, .05, .115), smoothstep(.50, .60, w)); m = mix(m, vec3(1., .47, .27), smoothstep(.56, .74, w2) * .55);
        m *= .80 + .5 * (w2 - .35) + .28 * z; m += vec3(1., .28, .14) * pow(1. - z, 3.) * .45;
        // three rings of three, each turning at its own pace round the pupil
        float px = .006, ink = smoothstep(px, -px, r - .068), lines = 0.;
        for (int i = 0; i < 3; i++) {
            float ring = .265 + .255 * float(i), turn = (i == 1 ? -.5236 : 1.5708) + t * (.050 - .014 * float(i)) * (i == 1 ? -1. : 1.);
            ink = max(ink, smoothstep(px, -px, tomoe(p, ring, turn, .060))); lines = max(lines, smoothstep(.0085, .003, abs(r - ring)));
        }
        m = mix(m, vec3(.12, .012, .022), max(ink * .95, lines * .62)); c = mix(c, m * pulse, smoothstep(1.012, .995, r));
    }
    // rags of cloud, their edges lit from behind by the moon
    vec2 u = d.xz / (h + .20) * 1.1 + vec2(t * .006, 0.); float n = fb(vec3(u, 1.)), a = smoothstep(.50, .66, n) * smoothstep(.0, .10, d.y) * (1. - smoothstep(.34, .60, d.y));
    vec3 cl = mix(vec3(.040, .046, .052), vec3(.62, .10, .075), smoothstep(.62, .50, n) * (.25 + .9 * exp(-max(r - 1., 0.) * 1.4))); return mix(c, cl, a * .92);
}
// only in the bare dark: the moon, its glow and the clouds put them out
vec3 stars(vec3 d, float t, vec3 c) {
    vec3 q = d * 150., k = floor(q); if (h31(k) < .9935 || d.y < 0.) return vec3(0.);
    return vec3(1., .86, .80) * smoothstep(.24, .03, length(fract(q) - vec3(h31(k + 3.), h31(k + 5.), h31(k + 9.)) * .5 - .25)) * smoothstep(.02, .3, d.y) * smoothstep(.20, .08, c.r);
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
