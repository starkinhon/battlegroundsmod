#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The sky of Beerus's planet: rose and magenta with long clouds drifting, a warm glow behind the giant tree and the pale
// worlds that float round it. What stands between the marks is the web preview's too (tools/arenas/previa.py).
uniform float Time;
uniform vec4 Veil;
// the same sky drawn first in a picture three times smaller (ArenaSky); SmallSize 0: this is that drawing
uniform sampler2D Small;
uniform vec2 SmallSize;
uniform vec2 Picture;
in vec3 vD;
out vec4 fragColor;
//<bills>
float h31(vec3 p) { p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.x + p.y) * p.z); }
float vn(vec3 p) {
    vec3 i = floor(p), f = fract(p); f = f * f * (3. - 2. * f);
    return mix(mix(mix(h31(i), h31(i + vec3(1, 0, 0)), f.x), mix(h31(i + vec3(0, 1, 0)), h31(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(h31(i + vec3(0, 0, 1)), h31(i + vec3(1, 0, 1)), f.x), mix(h31(i + vec3(0, 1, 1)), h31(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}
float fb(vec3 p) { float s = 0., a = .5; for (int i = 0; i < 5; i++) { s += a * vn(p); p = p * 2.03 + 7.1; a *= .5; } return s; }
// a pale world: lit from the glow, thin bands of cloud on it, fading into the pink air at its lower side
vec3 world(vec3 d, vec3 c, float r, vec3 a, vec3 b, float tilt, float see, vec3 back) {
    float m = dot(d, c), q = m * m - 1. + r * r; if (m < 0. || q < 0.) return back;
    vec3 n = (d * (m - sqrt(q)) - c) / r; const vec3 SUN = vec3(-.10, .62, -.35);
    float l = smoothstep(-.55, .95, dot(n, normalize(SUN + c * -.45))), z = max(-dot(n, d), 0.), y = n.y + n.x * tilt;
    float w = fb(vec3(n.x * 2.2, y * 9., n.z * 2.2) + r * 90.), k = smoothstep(.40, .62, w + .13 * sin(y * 11. + w * 5.));
    vec3 s = mix(a, b, k) * (.62 + .46 * l); s = mix(s, back, (1. - l) * .55); s += vec3(1., .86, .80) * pow(1. - z, 3.) * l * .28;
    return mix(back, s, smoothstep(0., r * r * .05, q) * see);
}
vec3 bills(vec3 d, float t) {
    float h = clamp(d.y, -.15, 1.);
    vec3 c = mix(vec3(.985, .80, .80), vec3(.905, .47, .66), smoothstep(-.02, .42, h)); c = mix(c, vec3(.62, .25, .52), smoothstep(.35, 1., h));
    // the light behind the giant tree (north), with its soft rays
    vec3 S = normalize(vec3(-.06, .36, -.93)); float g = max(dot(d, S), 0.);
    vec3 e1 = normalize(cross(S, vec3(0, 1, 0))), e2 = cross(e1, S); float a = atan(dot(d, e2), dot(d, e1));
    float rays = vn(vec3(cos(a) * 5., sin(a) * 5., t * .05)) * .6 + vn(vec3(cos(a) * 13., sin(a) * 13., t * .08)) * .4;
    c = mix(c, vec3(1., .84, .66), pow(g, 5.) * .62); c = mix(c, vec3(1., .96, .86), pow(g, 26.) * .85);
    c += vec3(1., .74, .56) * pow(g, 4.) * (rays - .5) * .22;
    // the worlds, the big ones low, the small ones high; the clouds pass in front of them
    c = world(d, normalize(vec3(.66, .34, -.67)), .185, vec3(.985, .87, .76), vec3(.93, .60, .56), .35, .92, c);
    c = world(d, normalize(vec3(-.74, .46, -.49)), .105, vec3(.97, .80, .84), vec3(.80, .50, .70), -.4, .90, c);
    c = world(d, normalize(vec3(-.42, .66, -.62)), .040, vec3(1., .90, .78), vec3(.94, .70, .60), .2, .88, c);
    c = world(d, normalize(vec3(.30, .74, -.60)), .028, vec3(.98, .84, .88), vec3(.86, .60, .76), .1, .85, c);
    c = world(d, normalize(vec3(-.83, .27, .48)), .150, vec3(.98, .86, .74), vec3(.95, .66, .52), -.3, .92, c);
    c = world(d, normalize(vec3(.50, .30, .81)), .220, vec3(.95, .74, .82), vec3(.70, .42, .70), .45, .90, c);
    c = world(d, normalize(vec3(.92, .56, .22)), .060, vec3(1., .88, .80), vec3(.92, .64, .62), -.2, .88, c);
    c = world(d, normalize(vec3(-.10, .60, .79)), .046, vec3(1., .91, .80), vec3(.93, .68, .62), .3, .88, c);
    // long clouds, flat like a painting's: lit cream towards the glow, dusky rose away from it
    if (d.y > .0) {
        vec2 p = d.xz / (d.y + .22); vec3 q = vec3(p.x * 1.15 + t * .012, p.y * 2.1, t * .010);
        float w = fb(q + 3.), v = fb(q * 1.9 + w * 1.6 + 11.), k = smoothstep(.50, .74, w * .55 + v * .52) * smoothstep(.0, .14, d.y), top = smoothstep(.40, .70, v);
        vec3 far = mix(vec3(.70, .33, .50), vec3(.93, .60, .68), top), near = mix(vec3(.93, .60, .55), vec3(1., .92, .80), top);
        c = mix(c, mix(far, near, clamp(pow(g, 2.2) * 1.15, 0., 1.)), k * .78);
    }
    return c;
}
//</bills>
// Where the four small pixels round this one agree, what lies between them is known (at 1080p, within one or two steps of
// colour); only where they don't, at the edge of a world or a cloud, is the sky worked out again. A sixth of the work.
vec3 between() {
    vec2 at = gl_FragCoord.xy / Picture; ivec2 i = ivec2(floor(at * SmallSize - .5)), m = ivec2(SmallSize) - 1;
    vec3 a = texelFetch(Small, clamp(i, ivec2(0), m), 0).rgb, b = texelFetch(Small, clamp(i + ivec2(1, 0), ivec2(0), m), 0).rgb;
    vec3 c = texelFetch(Small, clamp(i + ivec2(0, 1), ivec2(0), m), 0).rgb, d = texelFetch(Small, clamp(i + 1, ivec2(0), m), 0).rgb;
    vec3 r = max(max(a, b), max(c, d)) - min(min(a, b), min(c, d));
    return max(r.r, max(r.g, r.b)) > .021 ? bills(normalize(vD), Time) : texture(Small, at).rgb;
}
void main() {
    vec3 c = Veil.a >= 1. ? Veil.rgb : SmallSize.x > 0. ? between() : bills(normalize(vD), Time);
    fragColor = vec4(mix(c, Veil.rgb, Veil.a), 1.0);
}
