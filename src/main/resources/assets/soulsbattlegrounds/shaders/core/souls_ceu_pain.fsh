#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/pain.glsl: change it there.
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
// the Leaf after the village was gone: a tired afternoon sky, thin cloud, the dust still in the air and smoke going up far away
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(-.5164, .7746, .3651); float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.70, .77, .80), vec3(.30, .50, .70), pow(clamp(h * 1.35, 0., 1.), .66));
    // high thin cloud, drawn out by the wind, and a few low puffs
    vec2 u = d.xz / (h + .24); u = mat2(.88, .47, -.47, .88) * u; float n = fb(vec3(u.x * .8 + t * .005, u.y * 3.1, 2.)), n2 = fb(vec3(u * vec2(1.7, 5.5) + n * 1.4, 7.));
    c = mix(c, vec3(.93, .92, .89), smoothstep(.40, .74, n * .6 + n2 * .46) * smoothstep(0., .22, d.y) * .62);
    vec4 p = puffs(d, 1.3, .625, vec2(t * .008, 1.), SUN.xz, vec3(.97, .94, .90), vec3(.62, .66, .70)); c = mix(c, p.rgb, p.a * .80);
    c += vec3(1., .93, .80) * pow(max(dot(d, SUN), 0.), 9.) * .13;
    // the dust of the village: a warm bank all round, uneven, that thins out upwards
    vec2 o = vec2(cos(az), sin(az)); float b = fb(vec3(o * 3.2, h * 4. - t * .012)); c = mix(c, vec3(.76, .68, .56), clamp(exp(-h * (2.6 + 5. * b)) * (.50 + .75 * b), 0., .90));
    // smoke of what still burns: few columns, far, each leaning with the wind and opening as it climbs
    for (int i = 0; i < 5; i++) {
        float F = float(i), a0 = -2.75 + 1.23 * F + .35 * h31(vec3(F, 3., 1.)), H = .52 + .30 * h31(vec3(F, 8., 2.)); if (h > H) continue;
        float x = mod(az - a0 - h * h * 1.1 - h * .16 + 3.14159, 6.28318) - 3.14159, w = .020 + .20 * h; if (abs(x) > w * 2.6) continue;
        float s = fb(vec3(x * 17., h * 15. - t * .10, F * 4.)), s2 = fb(vec3(x * 40., h * 34. - t * .16, F * 4. + s * 1.5));
        float k = smoothstep(1.15, .25, abs(x) / w + (s - .5) * 2.1) * smoothstep(H, H * .15, h) * smoothstep(.0, .025, d.y);
        c = mix(c, mix(vec3(.33, .31, .30), vec3(.68, .645, .60), smoothstep(.30, .68, s2 + x / w * -.12 + h * .3)), k * .72);
    }
    return mix(c, vec3(.76, .69, .585), smoothstep(.02, -.02, d.y));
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
