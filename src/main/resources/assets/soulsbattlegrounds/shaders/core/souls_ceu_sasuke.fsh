#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/sasuke.glsl: change it there.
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
// the storm Sasuke called for Kirin: one slow whirl of dark cloud over the ruin, its eye pale, lightning crawling inside
float bolt(vec2 p, float seed, float t) {
    float b = 0., k = floor(t), a = h31(vec3(k, seed, 1.)) * 6.2832, on = step(.45, h31(vec3(k, seed, 5.))), f = fract(t); if (on < .5) return 0.;
    vec2 u = vec2(cos(a), sin(a)); float x = dot(p, u), y = dot(p, vec2(-u.y, u.x)); if (x < .15) return 0.;
    float w = (vn(vec3(x * 3.2, k, seed)) - .5) * .9 + (vn(vec3(x * 11., k, seed + 3.)) - .5) * .26 + (vn(vec3(x * 34., k, seed + 6.)) - .5) * .08, w2 = w + (x - .8) * .55 * step(.8, x) + (vn(vec3(x * 14., k, seed + 9.)) - .5) * .2;
    b = .010 / (abs(y - w) + .006) + step(.8, x) * .005 / (abs(y - w2) + .006); return min(b, 1.6) * exp(-f * 7.) * (.6 + .4 * step(.5, fract(f * 9.))) * smoothstep(4.5, 2., x);
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.60, .76, .86), vec3(.26, .37, .54), smoothstep(.0, .20, h));
    vec2 p = d.xz / (h + .12); float r = length(p), a = atan(p.y, p.x) + 1.9 * log(r + .35) - t * .012;
    vec3 q = vec3(cos(a) * 1.5, sin(a) * 1.5, r * .42 - t * .006); float n = fb(q * 1.25 + 3.), m = fb(vec3(cos(a) * 4., sin(a) * 4., r * 1.3) + 9.), v = n * .68 + m * .40;
    vec3 s = mix(vec3(.075, .095, .175), vec3(.33, .41, .58), smoothstep(.34, .70, v)); s = mix(s, vec3(.52, .62, .78), smoothstep(.62, .80, v) * .7);
    s = mix(vec3(.80, .88, 1.), s, smoothstep(.02, .62, r + (n - .5) * .5));                      // the eye
    c = mix(c, s, smoothstep(.04, .24, h));
    float z = bolt(p, 1., t * .31) + bolt(p, 2., t * .23 + .4) + bolt(p * .8, 3., t * .17 + .7); c += vec3(.55, .82, 1.) * z * smoothstep(.05, .2, h);
    float gl = exp(-fract(t * .31) * 6.) * step(.45, h31(vec3(floor(t * .31), 1., 5.))); c += vec3(.10, .15, .24) * gl * smoothstep(.0, .3, h);
    vec3 o = vec3(cos(az), sin(az), 0.); float r1 = .012 + .050 * pow(fb(o * 3.2 + 8.), 1.4) + .005 * vn(o * 40.); c = mix(c, vec3(.17, .25, .34), smoothstep(.0015, -.0015, h - r1));
    return mix(c, vec3(.30, .41, .52), max(exp(-h * 40.) * .7, smoothstep(.003, -.012, d.y)));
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
