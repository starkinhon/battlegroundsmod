#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/gilgamesh.glsl: change it there.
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
// Uruk at the end of the day: gold at the foot of the sky, violet at the crown, and the first stars of the gods
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(-.4204, .1095, -.9007); float h = max(d.y, 0.), m = max(dot(d, SUN), 0.), away = .5 + .5 * dot(normalize(d.xz + 1e-4), normalize(SUN.xz));
    vec3 lo = mix(vec3(.80, .43, .46), vec3(1., .78, .36), away), mid = mix(vec3(.52, .27, .52), vec3(.94, .43, .34), away), hi = vec3(.235, .165, .52);
    vec3 c = mix(lo, mid, smoothstep(.0, .26, h)); c = mix(c, vec3(.55, .25, .56), smoothstep(.20, .46, h)); c = mix(c, hi, smoothstep(.38, .78, h)); c = mix(c, vec3(.10, .085, .33), smoothstep(.72, 1., h));
    // clouds in heaps, burning underneath
    vec2 u = d.xz / (h + .17) * vec2(.95, 1.15) + vec2(t * .006, 3.); float n = fb(vec3(u, 2.)), n2 = fb(vec3(u + SUN.xz * .24, 2.)), l = clamp((n - n2) * 3.4 + .50, 0., 1.), a = smoothstep(.50, .57, n) * smoothstep(.01, .09, d.y);
    vec3 cd = mix(vec3(.42, .20, .44), vec3(.60, .30, .50), away), cl = mix(vec3(.98, .60, .52), vec3(1., .86, .52), away * smoothstep(.75, .1, h)); c = mix(c, mix(cd, cl, smoothstep(.18, .82, l)), a * .94);
    // the sun, its rays, and the gold it leaves on everything
    vec3 f = facing(d, SUN); if (f.z > .02) { float an = atan(f.y, f.x), r = vn(vec3(cos(an) * 6., sin(an) * 6., t * .06)) * .6 + vn(vec3(cos(an) * 15., sin(an) * 15., 4. - t * .05)) * .4; c += vec3(1., .72, .34) * smoothstep(.42, .78, r) * exp(-length(f.xy) * 1.7) * .42 * (1. - a * .5); }
    c += vec3(1., .74, .36) * (pow(m, 14.) * .30 + pow(m, 90.) * .42); return mix(c, vec3(1., .97, .84), smoothstep(.99830, .99885, m));
}
vec3 stars(vec3 d, float t, vec3 c) {
    vec3 q = d * 120., k = floor(q); float s = h31(k), h = d.y; if (s < .9925 || h < .3) return vec3(0.);
    return vec3(1., .92, .78) * smoothstep(.22, .02, length(fract(q) - vec3(h31(k + 3.), h31(k + 5.), h31(k + 9.)) * .5 - .25)) * smoothstep(.30, .70, h) * (.75 + .25 * sin(t * 1.6 + s * 9e3)) * smoothstep(.62, .40, c.r);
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
