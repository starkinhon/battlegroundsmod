#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/gojo.glsl: change it there.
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
// Shinjuku on the 24th of December, just after the 200% Purple: a pale winter noon with a round hole blown in its clouds
vec3 sky(vec3 d, float t) {
    const vec3 P = vec3(0., .5150, -.8572), SUN = vec3(.6019, .5016, .6214); float h = max(d.y, 0.); vec3 c = mix(vec3(.74, .86, .95), vec3(.17, .42, .78), pow(clamp(h * 1.5, 0., 1.), .62));
    vec3 f = facing(d, P); vec2 u = f.xy; float r = f.z > 0. ? length(u) : 9., a = atan(u.y, u.x); vec2 o = vec2(cos(a), sin(a));
    // the high winter cloud, combed outwards from the blow
    // (every `if` here only leaves out what would come to nothing)
    float ragged = r > 1.3 ? .50 : .50 + (fb(vec3(o * 3.5, t * .01)) - .5) * .10, k = 0.; vec3 cl = vec3(1.);
    if (r > ragged - .105 && (d.y > 0. || r < ragged + .215)) {
        float far = smoothstep(.50, 1.5, r), st2 = fb(vec3(o * 26., r * 2.2 - t * .02)), w = 0.; vec2 v = d.xz / (h + .20) + vec2(t * .005, 0.);
        if (far < 1.) w = (fb(vec3(o * 9., r * 1.5 - t * .012)) * .42 + st2 * .22 + fb(vec3(v * 2.6, 4.)) * .36) * (1. - far);
        if (far > 0.) w += fb(vec3(v * 1.3, 2.)) * far;
        k = smoothstep(.40, .60, w + .10 * smoothstep(1.1, .6, r)) * smoothstep(.0, .12, d.y) * .82 * smoothstep(ragged - .015, ragged + .10, r);
        cl = mix(vec3(.70, .79, .90), vec3(1.), smoothstep(.36, .70, w + (st2 - .5) * .6));
    }
    // the edge of the hole: heaped up, violet where it still burns
    if (abs(r - ragged - .055) < .16) {
        float x = (r - ragged - .055) / .050, lip = exp(-x * x), roll = fb(vec3(u * 9., t * .03)); k = max(k, lip * smoothstep(.30, .52, roll));
        cl = mix(cl, mix(vec3(.62, .48, .90), vec3(1., .96, 1.), smoothstep(.36, .64, roll)), lip * .8);
    }
    c = mix(c, vec3(.10, .27, .66), smoothstep(ragged, .0, r) * .55); c = mix(c, cl, k);
    c += vec3(.55, .22, .95) * (exp(-abs(r - ragged) * 11.) * .46 + exp(-r * 4.2) * .16);
    // what is left of it: two thin rings that keep opening, a violet spark and arcs of the same light
    if (r < 1.5) {
        float wob = r < .85 ? (vn(vec3(o * 5., t * .2)) - .5) * .02 : 0.;
        if (r < .85) for (int i = 0; i < 2; i++) { float q = fract(t * .045 + float(i) * .5), R = .06 + q * .62; c += mix(vec3(.72, .42, 1.), vec3(.95, .84, 1.), 1. - q) * exp(-abs(r - R + wob) * 60.) * (1. - q) * (1. - q) * .30; }
        if (r < .60) for (int i = 0; i < 4; i++) { float F = float(i), T = t * .7 + F * 2.3, q = floor(T), b = exp(-fract(T) * 7.) * step(.35, h31(vec3(q, F, 1.))), a0 = h31(vec3(q, F, 2.)) * 6.28, da = mod(a - a0 + 3.14159, 6.28318) - 3.14159; if (b < .002) continue;
            float x = da * r + (vn(vec3(r * 17., q, F)) - .5) * .13 + (vn(vec3(r * 52., q, F)) - .5) * .035; c += vec3(.86, .66, 1.) * (smoothstep(.006, .0015, abs(x)) + .25 * exp(-abs(x) * 70.)) * b * 1.6 * smoothstep(.03, .09, r) * smoothstep(.60, .40, r); }
        c += vec3(.80, .52, 1.) * exp(-r * r * 900.) * .9 + vec3(.50, .24, .95) * exp(-r * 13.) * .55;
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
