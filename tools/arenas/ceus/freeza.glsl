// Namek's last minutes: black rags of cloud over a red sky, pillars of fire breaking out of the planet, orange lightning
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.93, .25, .055), vec3(.60, .035, .030), smoothstep(0., .20, h)); c = mix(c, vec3(.20, .012, .045), smoothstep(.18, .75, h));
    // painted clouds, long and flat: a dark violet sheet, then the black ones with their lower edge on fire
    vec2 p = d.xz / (h + .13); float n = fb(vec3(p.x * .62 + t * .012, p.y * 1.25, 1.7 + t * .004)), m = fb(vec3(p.x * 1.5 - t * .02, p.y * 2.9, 5.)), q = n * .68 + m * .36, k = smoothstep(.015, .10, d.y);
    c = mix(c, c * .52 + vec3(.05, .0, .055), smoothstep(.455, .475, q) * k); c = mix(c, vec3(.98, .30, .06), smoothstep(.505, .52, q) * k * .62 * smoothstep(.62, .08, h));
    c = mix(c, vec3(.075, .012, .030), smoothstep(.522, .540, q) * k); c = mix(c, vec3(.022, .004, .016), smoothstep(.585, .605, q) * k);
    // the pillars, each with its own breath
    for (int i = 0; i < 7; i++) {
        float F = float(i), a0 = F * .8976 + .55 * sin(F * 5.3) + .30, da = mod(az - a0 + 3.14159, 6.28318) - 3.14159, on = smoothstep(-.55, .25, sin(t * (.17 + .02 * F) + F * 2.4)); if (abs(da) > .5) continue;
        float w = (.020 + .017 * h31(vec3(F, 2., 3.))) * (.75 + .25 * on) * (1. + h * .5), x = da + h * (h31(vec3(F, 7., 1.)) - .5) * .5, fl = vn(vec3(x / w * 1.4, h * 9. - t * 2.6, F * 9.)), e = abs(x) / w;
        float b = smoothstep(1., .82, e + (fl - .5) * .22), top = smoothstep(.95, .35, h);
        c += vec3(1., .26, .05) * exp(-abs(x) * 9.) * .34 * on * top * step(0., d.y); c = mix(c, mix(vec3(1., .33, .06), vec3(1., .66, .22), smoothstep(.75, .1, e) * (.45 + .75 * fl)), b * (.28 + .72 * on) * top * step(-.01, d.y));
        // the bolt that winds round it
        float T = t * .55 + F * 3.1, u = fract(T), g = step(.5, h31(vec3(floor(T), F, 4.))) * exp(-u * 7.); if (g < .01) continue;
        float z = x + (vn(vec3(h * 15., floor(T), F)) - .5) * .20 + (vn(vec3(h * 52., floor(T), F + 3.)) - .5) * .05; c += (vec3(1., .80, .30) * smoothstep(.007, .002, abs(z)) + vec3(1., .40, .08) * exp(-abs(z) * 60.) * .5) * g * smoothstep(.62, .5, h) * step(0., d.y);
    }
    return mix(c, vec3(.92, .27, .06), max(exp(-h * 26.) * .7, smoothstep(.0, -.02, d.y)));
}
