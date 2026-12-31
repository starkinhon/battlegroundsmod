// spring over Konoha: a light sky, a few round clouds, cherry petals blown across it
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.96, .91, .95), vec3(.58, .82, .97), smoothstep(.0, .22, h)); c = mix(c, vec3(.18, .55, .92), smoothstep(.16, .85, h));
    vec4 a = puffs(d, .95, .585, vec2(t * .004, 8.), vec2(.6, -.7), vec3(1.), vec3(.80, .82, .95)); c = mix(c, a.rgb, a.a * .95);
    vec2 p = d.xz / (h + .3); float w = fb(vec3(p.x * .5 + t * .006, p.y * 2.2, 5.)); c = mix(c, vec3(1., .95, .98), smoothstep(.56, .74, w) * .4 * smoothstep(.03, .2, d.y));
    // petals: turning specks carried by the wind on two heights
    for (int i = 0; i < 2; i++) {
        float F = float(i); vec2 q = d.xz / (h + .22) * (9. + 6. * F) + vec2(t * (.34 + .16 * F), sin(t * .3 + F) * .5 + t * .10), k = floor(q); float r = h31(vec3(k, F)); if (r < .80) continue;
        vec2 u = fract(q) - .5 - (vec2(h31(vec3(k, 3.)), h31(vec3(k, 4.))) - .5) * .5; float s = t * (1. + r) + r * 40.; u = mat2(cos(s), sin(s), -sin(s), cos(s)) * u; u.y *= 1.5 + .9 * sin(s * 1.7); c = mix(c, mix(vec3(1., .62, .76), vec3(1., .86, .91), fract(r * 37.)), smoothstep(.13, .09, length(u)) * smoothstep(.10, .24, d.y) * .9);
    }
    vec3 o = vec3(cos(az), sin(az), 0.); float r1 = .022 + .050 * pow(fb(o * 3.1 + 5.), 1.4) + .003 * vn(o * 55.), r2 = .010 + .034 * pow(fb(o * 4.7 + 2.), 1.4) + .004 * vn(o * 70. + 1.);
    c = mix(c, vec3(.60, .78, .88), smoothstep(.0015, -.0015, h - r1)); c = mix(c, vec3(.44, .69, .64), smoothstep(.0015, -.0015, h - r2));
    return mix(c, vec3(.88, .93, .95), max(exp(-h * 48.) * .55, smoothstep(.003, -.012, d.y)));
}
