#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/rukia.glsl: change it there.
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
// The frozen city: a black and crimson night over it, the cold rising blue from the streets, the white column of the Bankai
// going up behind the towers and ice dust glittering everywhere
float spires(float az, float per, float seed, float tall) {
    float n = floor(6.2831853 * per), a = mod(az, 6.2831853) / 6.2831853 * n, i = floor(a), f = abs(fract(a) - .5), r = h31(vec3(i, seed, 3.)), H = tall * (.35 + .65 * r);
    float body = H * step(f, .46), tip = H + tall * .55 * step(.55, h31(vec3(i, seed, 9.))) * max(0., 1. - f / .13), roof = H + tall * .22 * max(0., 1. - f / .42) * step(h31(vec3(i, seed, 6.)), .5); return max(body, max(tip, roof));
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.30, .030, .045), vec3(.115, .008, .022), smoothstep(.04, .50, h)); c = mix(c, vec3(.022, .004, .016), smoothstep(.40, 1., h));
    if (d.y > 0.) {
        vec2 p = d.xz / (h + .20); float n = fb(vec3(p.x * .8 + t * .008, p.y * 1.7, 2.)), m = fb(vec3(p.x * 2.1 - t * .012, p.y * 3.8 + n * 1.5, 5.)), q = n * .66 + m * .38;
        c = mix(c, vec3(.040, .008, .026), smoothstep(.44, .58, q) * .85); c += vec3(.26, .022, .036) * smoothstep(.40, .47, q) * smoothstep(.53, .47, q) * smoothstep(.75, .1, h);
    }
    // cold light over the roofs, breathing slowly
    float b = fb(vec3(cos(az) * 2.4, sin(az) * 2.4, h * 3. - t * .03)); c = mix(c, vec3(.20, .52, .80), clamp(exp(-h * (5.5 + 5. * b)) * (.35 + .75 * b), 0., .85));
    // the column behind the towers, north, and its glow
    float x = abs(az), g = .82 + .18 * sin(t * .8 + h * 5.); c += (vec3(.34, .66, 1.) * exp(-x * 2.6) * .40 + vec3(.55, .80, 1.) * exp(-x * x * 26.) * .22) * g * smoothstep(1., .35, h) * step(0., d.y); 
    // more of the city, far away, under frost
    float s1 = spires(az + .2, 11., 2., .105), s2 = spires(az, 7.5, 7., .125);
    if (h < s1) c = mix(vec3(.20, .42, .62), vec3(.10, .20, .36), smoothstep(0., .1, h)); if (h < s2) c = mix(vec3(.25, .52, .72), vec3(.055, .12, .24), smoothstep(0., .1, h));
    return mix(c, vec3(.31, .58, .77), max(exp(-h * 34.) * .8, smoothstep(.004, -.012, d.y)));
}
// ice dust: points that wink, two depths drifting down
vec3 stars(vec3 d, float t, vec3 c) {
    vec3 o = vec3(0.); if (d.y < -.05) return o;
    for (int k = 0; k < 2; k++) {
        float F = float(k), z = 38. + 30. * F; vec3 q = d * z + vec3(sin(t * .11 + F) * .9, t * (.24 - .08 * F), t * .06), i = floor(q), f = fract(q) - .5; float r = h31(i + F * 17.); if (r < .82) continue;
        vec3 j = vec3(h31(i + 3.), h31(i + 5.), h31(i + 9.)) * .6 - .3; float w = .5 + .5 * sin(t * (1. + 3. * r) + r * 90.); o += vec3(.72, .90, 1.) * smoothstep(.085, .015, length(f - j)) * (.25 + .75 * w * w) * (.9 - .3 * F);
    }
    return o;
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
