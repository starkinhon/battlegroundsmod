#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/piccolo.glsl: change it there.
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
// the wilds where Piccolo leaves Gohan: a clean teal sky, small flat-bottomed clouds in rows, blue mountains far away
vec3 sky(vec3 d, float t) {
    const vec2 SUN = vec2(.5, .45); float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.80, .96, .93), vec3(.20, .72, .76), smoothstep(.0, .26, h)); c = mix(c, vec3(.03, .47, .60), smoothstep(.18, .80, h));
    // each cloud: a few round heads on one straight base, smaller and closer together towards the horizon
    for (int i = 0; i < 4; i++) {
        float F = float(i), y0 = .100 + .105 * F + .022 * F * F, s = .060 + .036 * F, n = floor(6.2831853 / (s * 4.2)), a = mod(az + t * (.0016 + .0008 * F) + F * 1.7, 6.2831853) / 6.2831853 * n, k = floor(a), r = h31(vec3(k, F, 2.)); if (r < .30) continue;
        vec2 q = vec2((fract(a) - .5) * 4.2 + (h31(vec3(k, F, 6.)) - .5) * 1.3, (d.y - y0 - (h31(vec3(k, F, 9.)) - .5) * s * 1.6) / s * 1.35); if (abs(q.y) > 1.6) continue;
        float w = .75 + .55 * r, e = -9., l = 0.; for (int j = 0; j < 5; j++) { float J = float(j), x = (J - 2.) * .40 * w, b = (.36 + .26 * h31(vec3(k, J, F))) * (1. - abs(J - 2.) * .17), v = b - length((q - vec2(x, .02)) * vec2(1., 1.)); if (v > e) { e = v; l = q.y / b; } }
        e += (vn(vec3(q * 5., k)) - .5) * .10; e = min(e, q.y + .10 + (vn(vec3(q.x * 4., k, 3.)) - .5) * .10); c = mix(c, mix(vec3(.66, .88, .92), vec3(1.), smoothstep(-.02, .42, l + (vn(vec3(q * 3.5, k + 4.)) - .5) * .5)), smoothstep(.0, .05, e));
    }
    vec3 o = vec3(cos(az), sin(az), 0.); float r1 = .030 + .075 * pow(fb(o * 3.2 + 2.), 1.4) + .010 * vn(o * 21.), r2 = .012 + .062 * pow(fb(o * 4.6 + 9.), 1.5) + .007 * vn(o * 30. + 4.);
    c = mix(c, mix(vec3(.74, .92, .93), vec3(.47, .77, .83), smoothstep(0., .07, h)), smoothstep(.0015, -.0015, h - r1)); c = mix(c, mix(vec3(.72, .92, .90), vec3(.36, .70, .74), smoothstep(0., .06, h)), smoothstep(.0015, -.0015, h - r2));
    return mix(c, vec3(.75, .93, .90), max(exp(-h * 45.) * .7, smoothstep(.003, -.012, d.y)));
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
