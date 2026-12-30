// the day of the final: a deep blue-green sky and huge heads of cloud behind the hall, mint in the shade
float heap(vec3 q) {
    const mat3 A = mat3(.36, .48, -.80, -.80, .60, 0., .48, .64, .60); q = A * q; float b = 1. - abs(vn(q * 1.6) * 2. - 1.); q = A * q + 4.; float b2 = 1. - abs(vn(q * 3.7) * 2. - 1.); q = A * q + 9.;
    return b * .52 + b2 * .32 + (1. - abs(vn(q * 8.9) * 2. - 1.)) * .16;
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z); vec3 c = mix(vec3(.30, .70, .78), vec3(.035, .40, .58), smoothstep(0., .34, h)); c = mix(c, vec3(.012, .20, .40), smoothstep(.28, 1., h));
    vec4 p = puffs(d, 1.0, .60, vec2(t * .006, 5.), vec2(.5, .4), vec3(.93, 1., .98), vec3(.42, .74, .80)); c = mix(c, p.rgb, p.a * .7 * smoothstep(.45, .75, h));
    for (int i = 0; i < 3; i++) {
        float F = float(i), a = az + t * (.0012 + .0011 * F) + F * 2.2 + .5; vec2 o = vec2(cos(a), sin(a)); float big = vn(vec3(o * (1.9 + .6 * F), F * 7. + 1.)), front = .5 + .5 * cos(az);
        float top = (.13 + .60 * big * big + .10 * front) * (.62 + .22 * F) - .05 * F; if (h > top + .17) continue;
        vec3 q = vec3(o * (2.3 + .7 * F), h * (3.0 + .7 * F) - t * .010); float n = heap(q), e = top + (n - .55) * .24 - h, al = smoothstep(0., .008, e); if (al <= 0.) continue;
        float n2 = heap(q + vec3(-.06, .05, .24)), l = clamp(.68 + (n - n2) * 1.7 - e * .80, 0., 1.);
        vec3 w = mix(vec3(.36, .72, .76), vec3(.68, .91, .89), smoothstep(.12, .42, l)); w = mix(w, vec3(.98, 1., .97), smoothstep(.44, .64, l)); w = mix(w, vec3(.50, .83, .84), (1. - F * .5) * .34 + exp(-h * 9.) * .42); c = mix(c, w, al);
    }
    return mix(c, vec3(.62, .88, .87), max(exp(-h * 26.) * .6, smoothstep(.006, -.012, d.y)));
}
