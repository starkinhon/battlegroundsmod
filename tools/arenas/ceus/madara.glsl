// the Infinite Tsukuyomi: the red moon with the Rinne Sharingan on it, in the night over the desert
float tomoe(vec2 p, float ring, float turn, float size) {
    float r = length(p), k = 6.2831853 / 3., a = mod(atan(p.y, p.x) - turn + k * .5, k) - k * .5, s = a * ring;
    float head = length(vec2(s, r - ring)) - size, x = clamp(-s / (size * 2.9), 0., 1.);   // the tail runs behind the head and bends outwards
    float tail = abs(r - ring - size * (.15 + 1.05 * x * x)) - size * .82 * (1. - x); if (s > 0. || x >= 1.) tail = 1.;
    return min(head, tail);
}
vec3 sky(vec3 d, float t) {
    const vec3 M = vec3(0., .4540, -.8910); const float R = .335;
    vec3 f = facing(d, M); vec2 p = f.xy / R; float r = f.z > 0. ? length(p) : 9., h = max(d.y, 0.);
    vec3 c = mix(vec3(.105, .020, .028), vec3(.016, .026, .030), smoothstep(0., .55, h));
    c += vec3(.95, .13, .07) * (exp(-max(r - 1., 0.) * 5.5) * .62 + exp(-max(r - 1., 0.) * 1.3) * .16);
    if (r < 1.02) {
        float z = sqrt(max(1. - r * r, 0.)); vec3 n = vec3(p, z); float w = fb(n * 2.3 + 4.), w2 = fb(n * 6.5 + w * 2.), pulse = .96 + .04 * sin(t * .8);
        vec3 m = mix(vec3(.93, .30, .15), vec3(.80, .13, .12), smoothstep(-.6, .5, p.x + p.y * .3)); m = mix(m, vec3(.50, .05, .115), smoothstep(.50, .60, w)); m = mix(m, vec3(1., .47, .27), smoothstep(.56, .74, w2) * .55);
        m *= .80 + .5 * (w2 - .35) + .28 * z; m += vec3(1., .28, .14) * pow(1. - z, 3.) * .45;
        // three rings of three, each turning at its own pace round the pupil
        float px = .006, ink = smoothstep(px, -px, r - .068), lines = 0.;
        for (int i = 0; i < 3; i++) {
            float ring = .265 + .255 * float(i), turn = (i == 1 ? -.5236 : 1.5708) + t * (.050 - .014 * float(i)) * (i == 1 ? -1. : 1.);
            ink = max(ink, smoothstep(px, -px, tomoe(p, ring, turn, .060))); lines = max(lines, smoothstep(.0085, .003, abs(r - ring)));
        }
        m = mix(m, vec3(.12, .012, .022), max(ink * .95, lines * .62)); c = mix(c, m * pulse, smoothstep(1.012, .995, r));
    }
    // rags of cloud, their edges lit from behind by the moon
    vec2 u = d.xz / (h + .20) * 1.1 + vec2(t * .006, 0.); float n = fb(vec3(u, 1.)), a = smoothstep(.50, .66, n) * smoothstep(.0, .10, d.y) * (1. - smoothstep(.34, .60, d.y));
    vec3 cl = mix(vec3(.040, .046, .052), vec3(.62, .10, .075), smoothstep(.62, .50, n) * (.25 + .9 * exp(-max(r - 1., 0.) * 1.4))); return mix(c, cl, a * .92);
}
// only in the bare dark: the moon, its glow and the clouds put them out
vec3 stars(vec3 d, float t, vec3 c) {
    vec3 q = d * 150., k = floor(q); if (h31(k) < .9935 || d.y < 0.) return vec3(0.);
    return vec3(1., .86, .80) * smoothstep(.24, .03, length(fract(q) - vec3(h31(k + 3.), h31(k + 5.), h31(k + 9.)) * .5 - .25)) * smoothstep(.02, .3, d.y) * smoothstep(.20, .08, c.r);
}
