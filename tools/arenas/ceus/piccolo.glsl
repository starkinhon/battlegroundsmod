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
