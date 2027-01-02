#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/shikamaru.glsl: change it there.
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
// dusk over the Nara forest: a cold teal sky, thin veils of mist, the last pale light, rank after rank of old trees
float pines(vec3 o, float f, float s, float h, float tall) {
    float a = atan(o.y, o.x) / 6.2832 * f, r = -1.; for (int i = -1; i < 2; i++) { float k = floor(a) + float(i), u = h31(vec3(mod(k, f), s, 2.)), x = abs(a - k - .5 - (u - .5) * .6), H = tall * (.55 + .75 * h31(vec3(mod(k, f), s, 7.))), y = h / H; r = max(r, (1. - y) * (.62 + .16 * sin(y * 26. + u * 9.)) - x); r = max(r, min(.09 - x, .75 - y)); } return r;
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.60, .76, .68), vec3(.27, .48, .50), smoothstep(.0, .22, h)); c = mix(c, vec3(.075, .20, .26), smoothstep(.16, .75, h));
    float m = max(dot(d, normalize(vec3(-.35, .34, -.87))), 0.); c += vec3(.55, .62, .44) * (pow(m, 9.) * .30 + pow(m, 60.) * .28);
    vec2 p = d.xz / (h + .2); float n = fb(vec3(p * .8 + vec2(t * .006, 0.), 2.)), n2 = fb(vec3(p * vec2(.5, 1.6) + vec2(t * .010, 4.), 5.)); c = mix(c, vec3(.50, .66, .64), smoothstep(.50, .74, n * .6 + n2 * .44) * .55 * smoothstep(.02, .2, d.y));
    vec3 o = vec3(cos(az), sin(az), 0.); float mist = vn(vec3(o.xy * 5. + t * .02, h * 22. - t * .01));
    c = mix(c, vec3(.33, .53, .52), smoothstep(-.02, .02, pines(o, 150., 1., h, .150)) * .75); c = mix(c, vec3(.58, .73, .68), exp(-h * 26.) * .45 * mist);
    c = mix(c, vec3(.16, .32, .33), smoothstep(-.02, .02, pines(o, 104., 4., h, .135)) * .92); c = mix(c, vec3(.42, .60, .57), exp(-h * 34.) * .6 * mist);
    return mix(c, vec3(.24, .42, .40), max(exp(-h * 40.) * .6, smoothstep(.003, -.012, d.y)));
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
