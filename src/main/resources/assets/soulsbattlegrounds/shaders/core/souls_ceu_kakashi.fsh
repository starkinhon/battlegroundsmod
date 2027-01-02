#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/kakashi.glsl: change it there.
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
// sunset over the Third Training Ground: the big sun half behind the hills, bands of burning cloud
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(0., .072, -.9974); float h = max(d.y, 0.), az = atan(d.x, -d.z), m = max(dot(d, SUN), 0.), side = .5 + .5 * dot(normalize(d.xz + 1e-4), vec2(0., -1.));
    vec3 c = mix(vec3(1., .66, .24), vec3(.98, .40, .13), smoothstep(.0, .20, h)); c = mix(c, vec3(.72, .22, .18), smoothstep(.16, .48, h)); c = mix(c, vec3(.27, .13, .27), smoothstep(.42, .95, h));
    c = mix(mix(vec3(.80, .42, .34), vec3(.36, .20, .34), smoothstep(.0, .5, h)), c, .35 + .65 * side);
    c += vec3(1., .62, .20) * (pow(m, 14.) * .30 + pow(m, 120.) * .45);
    float s = length(vec2(d.x, d.y - SUN.y)) / .078; if (d.z < 0.) c = mix(c, mix(vec3(1., .93, .58), vec3(1., .66, .18), smoothstep(-.6, 1., (SUN.y - d.y) / .078)), smoothstep(1.02, .97, s));
    // long flat clouds: dark plum bodies, their under side on fire
    vec2 p = d.xz / (h + .14); float n = fb(vec3(p.x * .62 + t * .004, p.y * 1.5, 2.)), n2 = fb(vec3(p.x * .62 + t * .004, p.y * 1.5 + .16, 2.)), k = smoothstep(.53, .60, n), l = clamp((n - n2) * 5. + .45, 0., 1.);
    c = mix(c, mix(vec3(.47, .13, .17), vec3(1., .56, .24), l * (.45 + .55 * side)), k * smoothstep(.03, .13, d.y) * .88);
    vec3 o = vec3(cos(az), sin(az), 0.); float r1 = .034 + .080 * pow(fb(o * 2.6 + 3.), 1.3) + .004 * vn(o * 40.), r2 = .012 + .050 * pow(fb(o * 4.4 + 7.), 1.4) + .006 * vn(o * 50. + 4.);
    c = mix(c, mix(vec3(.80, .36, .18), vec3(.46, .17, .19), smoothstep(0., .08, h)), smoothstep(.0015, -.0015, h - r1)); c = mix(c, mix(vec3(.66, .30, .14), vec3(.30, .13, .13), smoothstep(0., .05, h)), smoothstep(.0015, -.0015, h - r2));
    return mix(c, vec3(1., .60, .28), max(exp(-h * 45.) * .5, smoothstep(.003, -.012, d.y)));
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
