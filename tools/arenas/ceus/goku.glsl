// the other world round King Kai's planet: a flat pink sky and, far below, the sea of yellow clouds that never ends
float lump(vec3 q) { const mat3 A = mat3(.36, .48, -.80, -.80, .60, 0., .48, .64, .60); float b = 1. - abs(vn(q * 1.5) * 2. - 1.); q = A * q + 4.; float b2 = 1. - abs(vn(q * 3.4) * 2. - 1.); q = A * q + 9.; return b * .54 + b2 * .30 + (1. - abs(vn(q * 7.9) * 2. - 1.)) * .16; }
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z), y = -d.y; vec3 pink = mix(vec3(.985, .74, .83), vec3(.93, .55, .74), smoothstep(-.05, .55, d.y)); pink = mix(pink, vec3(.78, .40, .66), smoothstep(.5, 1., h));
    vec3 c = pink; vec4 p = puffs(d, .7, .60, vec2(t * .010, 6.), vec2(.4, .4), vec3(1., .92, .86), vec3(.96, .68, .78)); c = mix(c, p.rgb, p.a * .50);
    // the far bank of the sea, heads of cloud against the pink
    for (int i = 0; i < 2; i++) {
        float F = float(i), a = az + t * (.004 + .003 * F) + F * 2.; vec2 o = vec2(cos(a), sin(a)); float big = vn(vec3(o * (2.4 + F), F * 5.)), top = -.035 + .11 * big - .055 * F, n = lump(vec3(o * (5. + 2. * F), d.y * 9.)), e = top + (n - .5) * .085 - d.y; if (e < 0.) continue;
        float n2 = lump(vec3(o * (5. + 2. * F), d.y * 9. + .26)), l = clamp(.62 + (n - n2) * 2.2 - e * 2.6, 0., 1.); vec3 w = mix(vec3(.95, .66, .52), vec3(.99, .84, .48), smoothstep(.10, .45, l)); w = mix(w, vec3(1., .97, .74), smoothstep(.45, .70, l)); c = mix(c, mix(w, vec3(.985, .76, .76), .42 - .22 * F), smoothstep(0., .008, e));
    }
    // its surface
    if (y > .06) {
        vec2 u = d.xz / (y + .10) * 1.05 + vec2(t * .012, t * .004); vec3 q = vec3(u, t * .012); float n = lump(q), w = fb(q * .8 + 3.), n2 = lump(q + vec3(.16, .12, 0.)), l = clamp(.58 + (n - n2) * 1.5 + (n - .5) * .55, 0., 1.);
        vec3 s = mix(vec3(.93, .60, .56), vec3(.98, .80, .44), smoothstep(.12, .46, l)); s = mix(s, vec3(1., .96, .70), smoothstep(.50, .82, l)); s = mix(s, vec3(.96, .64, .74), smoothstep(.50, .66, w) * .55); s = mix(s, vec3(.985, .78, .70), exp(-(y - .06) * 7.) * .6); c = mix(c, s, smoothstep(.06, .14, y));
    }
    return c;
}
