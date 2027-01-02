#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/vegeta.glsl: change it there.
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
// Gizard Wasteland: turquoise above, mauve and pink down to the horizon, where more of the stacks of rock fade away
float stackRock(float az, float h, float per, float seed, float tall) {
    float n = floor(6.2831853 * per), a = mod(az, 6.2831853) / 6.2831853 * n, i = floor(a), f = fract(a) - .5, r = h31(vec3(i, seed, 3.)); if (r < .34) return 0.;
    float H = tall * (.45 + .75 * h31(vec3(i, seed, 8.))), u = h / H; if (u > 1.) return 0.; f -= (h31(vec3(i, seed, 5.)) - .5) * .34;
    float w = mix(.30, .12, smoothstep(0., .42, u)) + .075 * smoothstep(.50, .72, u) - .035 * smoothstep(.88, 1., u) + .020 * step(.5, fract(u * 7. + r * 3.)); return step(abs(f + .03 * (h31(vec3(floor(u * 7. + r * 3.), i, seed)) - .5)), w * (.7 + .5 * r));
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.99, .90, .86), vec3(.86, .70, .86), smoothstep(.0, .13, h)); c = mix(c, vec3(.44, .74, .78), smoothstep(.10, .30, h)); c = mix(c, vec3(.075, .60, .62), smoothstep(.24, .62, h)); c = mix(c, vec3(.03, .42, .50), smoothstep(.6, 1., h));
    // two washes of thin cloud, no more: the anime leaves this sky almost empty
    vec2 p = d.xz / (h + .20); float n = fb(vec3(p.x * .55 + t * .006, p.y * 1.7, 2.)), m = fb(vec3(p.x * 1.6 + t * .010, p.y * 4.2, 6.)); c = mix(c, vec3(.97, .90, .95), smoothstep(.56, .70, n * .6 + m * .46) * .55 * smoothstep(.02, .16, d.y));
    c = mix(c, vec3(.90, .76, .86), step(h, .035 + .012 * vn(vec3(cos(az) * 9., sin(az) * 9., 1.))) * .75);
    c = mix(c, vec3(.89, .73, .84), stackRock(az + .3, h, 9.5, 1., .070) * .85); c = mix(c, vec3(.88, .68, .74), stackRock(az, h, 6.5, 4., .100) * .9);
    return mix(c, vec3(.95, .82, .84), max(exp(-h * 40.) * .75, smoothstep(.004, -.012, d.y)));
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
