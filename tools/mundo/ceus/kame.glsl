// the sea of Kame House: turquoise sky, soft banks of cloud standing on the horizon, water to the end of the world
float heap(vec3 q) {
    const mat3 A = mat3(.36, .48, -.80, -.80, .60, 0., .48, .64, .60); q = A * q; float b = 1. - abs(vn(q * 1.6) * 2. - 1.); q = A * q + 4.; float b2 = 1. - abs(vn(q * 3.7) * 2. - 1.);
    return b * .58 + b2 * .42;
}
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(.4364, .7936, .4238); float h = max(d.y, 0.), az = atan(d.x, -d.z), m = max(dot(d, SUN), 0.);
    if (d.y < 0.) {
        // the water: darker the more straight down, long glints crossing it
        vec2 p = d.xz / (-d.y + .012); float g = vn(vec3(p.x * .9 + t * .10, p.y * 2.6, t * .22)) * .6 + vn(vec3(p.x * 2.3 - t * .14, p.y * 6.1, t * .3)) * .4, k = smoothstep(0., .09, -d.y);
        vec3 w = mix(vec3(.38, .76, .86), vec3(.10, .50, .72), pow(clamp(-d.y * 3.2, 0., 1.), .6)); return w + vec3(.22, .24, .22) * smoothstep(.62, .80, g) * k * .8 - vec3(.02, .05, .05) * smoothstep(.45, .25, g) * k;
    }
    vec3 c = mix(vec3(.62, .90, .91), vec3(.13, .63, .76), smoothstep(0., .34, h)); c = mix(c, vec3(.025, .38, .66), smoothstep(.26, .95, h)); c += vec3(1., .96, .86) * (pow(m, 1400.) * 2.5 + pow(m, 60.) * .25 + pow(m, 7.) * .09);
    vec4 p = puffs(d, .8, .66, vec2(t * .008, 3.), SUN.xz, vec3(1.), vec3(.74, .90, .95)); c = mix(c, p.rgb, p.a * .75);
    for (int i = 0; i < 2; i++) {
        float F = float(i), a = az + t * (.0014 + .0012 * F) + F * 2.6; vec2 o = vec2(cos(a), sin(a)); float big = vn(vec3(o * (2.1 + .7 * F), F * 7. + 3.)), top = (.03 + .40 * big * big) * (.70 + .26 * F) - .03 * F; if (h > top + .14) continue;
        vec3 q = vec3(o * (3.4 + F), h * 4.4 - t * .010); float n = heap(q), e = top + (n - .55) * .15 - h, al = smoothstep(0., .010, e); if (al <= 0.) continue;
        float n2 = heap(q + vec3(.05, .05, .20)), l = clamp(.70 + (n - n2) * 1.5 - e * 1.1, 0., 1.);
        vec3 w = mix(vec3(.60, .82, .90), vec3(1.), smoothstep(.22, .60, l)); w = mix(w, vec3(.68, .91, .93), .22 + exp(-h * 11.) * .55); c = mix(c, w, al * .94);
    }
    return mix(c, vec3(.60, .88, .91), exp(-h * 60.) * .8);
}
