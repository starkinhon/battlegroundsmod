#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Made by tools/arenas/ceus.py from tools/arenas/ceus/sukuna.glsl: change it there.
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
// Shibuya under the Curtain, seen from inside: ink that runs down the dome all night, the city's lights beyond it
vec3 sky(vec3 d, float t) {
    if (d.y < -.055) return vec3(.060, .034, .066);
    float h = d.y, az = atan(d.x, -d.z), v = 1. - clamp(h, 0., 1.); vec3 c = mix(vec3(.050, .034, .072), vec3(.010, .009, .020), smoothstep(0., .42, h));
    // the lights of the streets outside, thinned by the ink: a glow, towers and their windows
    float glow = exp(-max(h, 0.) * 11.); c += vec3(.20, .085, .13) * glow * (.55 + .6 * vn(vec3(az * 3., 1., 1.)));
    for (int i = 0; i < 2; i++) {
        float f = float(i), n = i == 0 ? 95. : 61., x = az * n / 6.2831853 * 3.1, k = floor(x), top = (.028 + .115 * pow(h31(vec3(k, f, 1.)), 2.2)) * (i == 0 ? 1.25 : .85) + .012;
        if (h < top && h > -.05) {
            c = mix(vec3(.020, .017, .032), vec3(.040, .030, .055), f) + vec3(.16, .07, .11) * glow * .35;
            vec2 w = vec2(fract(x) * 9., h * 210.), q = floor(w); float on = h31(vec3(q + k * 13., f)); vec2 u = abs(fract(w) - .5);
            if (on > .885 && h31(vec3(k, f, 21.)) > .35 && u.x < .33 && u.y < .28 && q.x > 0. && q.x < 8.) c += mix(vec3(1., .72, .38), vec3(.55, .75, 1.), step(.93, on)) * (.16 + .34 * h31(vec3(q, k + 3.)));
            if (h > top - .0035 && h31(vec3(k, f, 9.)) > .72 && abs(fract(x) - .5) < .05) c += vec3(1., .07, .05) * (.45 + .55 * sin(t * 1.6 + k));
        }
    }
    // the ink: it wells up at the crown and runs down in cords, each at its pace; the slow sheets between them
    float run = 1. / (.22 + v), n1 = fb(vec3(d.x * 7. * run, d.z * 7. * run, v * 1.5 - t * .035)), n2 = fb(vec3(cos(az) * 11., sin(az) * 11., v * 1.1 - t * .060 + n1)), cord = fb(vec3(cos(az) * 31., sin(az) * 31., v * .8 - t * .09));
    float ink = smoothstep(.36, .62, n2) * .75 + smoothstep(.50, .66, cord) * .45; c *= 1. - .72 * clamp(ink, 0., 1.) * smoothstep(.0, .16, h + .04);
    float wet = smoothstep(.50, .56, cord) * smoothstep(.64, .56, cord), rim = smoothstep(.47, .52, n2) * smoothstep(.58, .52, n2);
    c += (vec3(.235, .125, .43) * wet + vec3(.135, .115, .36) * rim) * smoothstep(-.02, .20, h) * (.45 + .55 * v);
    // the skin of the dome catches a light that has no source: a wide violet sheen that goes round
    float s = pow(max(dot(d, normalize(vec3(sin(t * .03) * .8, .62, -cos(t * .03) * .8))), 0.), 5.); c += vec3(.085, .045, .165) * s * (.6 + .8 * n1);
    // where it was closed: a small ring of darker, slower ink straight overhead
    float r = length(d.xz) / max(h, .01); if (r < .47) { float ring = fb(vec3(d.xz * 9., t * .05)); c = mix(c, vec3(.004, .003, .009), smoothstep(.34, .10, r + (ring - .5) * .25) * step(0., h)); }
    return mix(c, vec3(.060, .034, .066), smoothstep(-.035, -.055, d.y));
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
