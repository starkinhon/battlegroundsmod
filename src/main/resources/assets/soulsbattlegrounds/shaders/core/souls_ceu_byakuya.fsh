#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/byakuya.glsl: change it there.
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
// Sokyoku Hill on the day of the execution: a deep painted blue, white brush strokes that curl at the end, and under the
// horizon the Seireitei going on for ever, circle after circle of roofs, until the haze takes it
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.);
    vec3 c = mix(vec3(.62, .80, .93), vec3(.16, .45, .80), smoothstep(0., .24, h)); c = mix(c, vec3(.035, .20, .56), smoothstep(.18, .66, h)); c = mix(c, vec3(.015, .10, .38), smoothstep(.6, 1., h));
    if (d.y > -.01) {
        // the strokes: long cirrus bent round slow whirls, a hard edge on one side and a soft one on the other
        vec2 p = d.xz / (h + .26); float w1 = fb(vec3(p * .52 + 3., 1.)), w2 = fb(vec3(p * .52 + 19., 4.)); vec2 q = p + (vec2(w1, w2) - .5) * 2.6 + vec2(t * .006, 0.);
        float a = fb(vec3(q.x * .55, q.y * 2.6, 2.)), b = fb(vec3(q.x * 1.5 + 4., q.y * 7.5, 6.)), s = a * .72 + b * .30, k = smoothstep(.0, .10, d.y) * smoothstep(1.02, .55, h);
        c = mix(c, vec3(.50, .74, .95), smoothstep(.46, .60, s) * .55 * k); c = mix(c, vec3(.95, .98, 1.), smoothstep(.545, .640, s) * .92 * k);
        // low heaps of cloud far off
        vec4 u = puffs(d, 1.1, .640, vec2(t * .005, 7.), vec2(.6, .5), vec3(1.), vec3(.66, .80, .94)); c = mix(c, u.rgb, u.a * .85 * smoothstep(.34, .16, h));
    }
    vec3 haze = vec3(.81, .88, .92); c = mix(c, haze, exp(-h * 16.) * .85);
    if (d.y < 0.) {
        float D = .30 / max(-d.y, .0008); vec2 p = d.xz * D; float r = length(p), far = smoothstep(.9, 5.5, r);
        // roofs in blocks between white lanes; past the point where a roof is smaller than a pixel only their mean is left
        float m = vn(vec3(p * 9., 5.)), z = 34.; vec2 u = p * z; u.x += floor(u.y) * .37; vec2 id = floor(u), f = abs(fract(u) - .5); float R = h31(vec3(id, 7.)), w = smoothstep(4., 1.4, r);
        float roof = step(max(f.x / (.30 + .16 * R), f.y / .36), 1.) * step(.16, R); vec3 tile = mix(vec3(.40, .43, .49), vec3(.62, .60, .58), fract(R * 7.)) * (fract(u.y) < .5 ? 1.12 : .9);
        vec3 g = mix(vec3(.80, .82, .83), tile, mix(.55, roof, w)); g = mix(g, vec3(.36, .47, .34), smoothstep(.62, .72, m) * .6);
        float e = abs(fract(r * .85) - .5); g = mix(g, vec3(.97), smoothstep(.040, .015, e)); c = mix(mix(g, haze, .50), haze, far);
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
