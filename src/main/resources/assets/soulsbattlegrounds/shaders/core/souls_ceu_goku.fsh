#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/goku.glsl: change it there.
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
// the other world round King Kai's planet: a flat pink sky and, far below, the sea of yellow clouds that never ends
float lump(vec3 q) { const mat3 A = mat3(.36, .48, -.80, -.80, .60, 0., .48, .64, .60); float b = 1. - abs(vn(q * 1.5) * 2. - 1.); q = A * q + 4.; float b2 = 1. - abs(vn(q * 3.4) * 2. - 1.); q = A * q + 9.; return b * .54 + b2 * .30 + (1. - abs(vn(q * 7.9) * 2. - 1.)) * .16; }
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z), y = -d.y; vec3 pink = mix(vec3(.985, .74, .83), vec3(.93, .55, .74), smoothstep(-.05, .55, d.y)); pink = mix(pink, vec3(.78, .40, .66), smoothstep(.5, 1., h));
    vec3 c = pink; vec4 p = puffs(d, .7, .60, vec2(t * .010, 6.), vec2(.4, .4), vec3(1., .92, .86), vec3(.96, .68, .78)); c = mix(c, p.rgb, p.a * .50);
    // the far bank of the sea, heads of cloud against the pink
    for (int i = 0; i < 2; i++) {
        float F = float(i), a = az + t * (.004 + .003 * F) + F * 2.; vec2 o = vec2(cos(a), sin(a)); float big = vn(vec3(o * (2.4 + F), F * 5.)), top = -.035 + .11 * big - .055 * F, n = lump(vec3(o * (5. + 2. * F), d.y * 9.)), e = top + (n - .5) * .085 - d.y; if (e < 0.) continue;
        float n2 = lump(vec3(o * (5. + 2. * F), d.y * 9. + .26)), l = clamp(.62 + (n - n2) * 2.2 - e * 2.6, 0., 1.); vec3 w = mix(vec3(.95, .66, .52), vec3(.99, .84, .48), smoothstep(.10, .45, l)); w = mix(w, vec3(1., .97, .74), smoothstep(.45, .70, l)); c = mix(c, mix(w, vec3(.985, .76, .76), .42 - .22 * F), smoothstep(0., .008, e));
    }
    // its surface
    if (y > .06) {
        vec2 u = d.xz / (y + .10) * 1.05 + vec2(t * .012, t * .004); vec3 q = vec3(u, t * .012); float n = lump(q), w = fb(q * .8 + 3.), n2 = lump(q + vec3(.16, .12, 0.)), l = clamp(.58 + (n - n2) * 1.5 + (n - .5) * .55, 0., 1.);
        vec3 s = mix(vec3(.93, .60, .56), vec3(.98, .80, .44), smoothstep(.12, .46, l)); s = mix(s, vec3(1., .96, .70), smoothstep(.50, .82, l)); s = mix(s, vec3(.96, .64, .74), smoothstep(.50, .66, w) * .55); s = mix(s, vec3(.985, .78, .70), exp(-(y - .06) * 7.) * .6); c = mix(c, s, smoothstep(.06, .14, y));
    }
    return c;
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
