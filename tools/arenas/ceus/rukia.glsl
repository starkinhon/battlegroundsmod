// The frozen city: a black and crimson night over it, the cold rising blue from the streets, the white column of the Bankai
// going up behind the towers and ice dust glittering everywhere
float spires(float az, float per, float seed, float tall) {
    float n = floor(6.2831853 * per), a = mod(az, 6.2831853) / 6.2831853 * n, i = floor(a), f = abs(fract(a) - .5), r = h31(vec3(i, seed, 3.)), H = tall * (.35 + .65 * r);
    float body = H * step(f, .46), tip = H + tall * .55 * step(.55, h31(vec3(i, seed, 9.))) * max(0., 1. - f / .13), roof = H + tall * .22 * max(0., 1. - f / .42) * step(h31(vec3(i, seed, 6.)), .5); return max(body, max(tip, roof));
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.30, .030, .045), vec3(.115, .008, .022), smoothstep(.04, .50, h)); c = mix(c, vec3(.022, .004, .016), smoothstep(.40, 1., h));
    if (d.y > 0.) {
        vec2 p = d.xz / (h + .20); float n = fb(vec3(p.x * .8 + t * .008, p.y * 1.7, 2.)), m = fb(vec3(p.x * 2.1 - t * .012, p.y * 3.8 + n * 1.5, 5.)), q = n * .66 + m * .38;
        c = mix(c, vec3(.040, .008, .026), smoothstep(.44, .58, q) * .85); c += vec3(.26, .022, .036) * smoothstep(.40, .47, q) * smoothstep(.53, .47, q) * smoothstep(.75, .1, h);
    }
    // cold light over the roofs, breathing slowly
    float b = fb(vec3(cos(az) * 2.4, sin(az) * 2.4, h * 3. - t * .03)); c = mix(c, vec3(.20, .52, .80), clamp(exp(-h * (5.5 + 5. * b)) * (.35 + .75 * b), 0., .85));
    // the column behind the towers, north, and its glow
    float x = abs(az), g = .82 + .18 * sin(t * .8 + h * 5.); c += (vec3(.34, .66, 1.) * exp(-x * 2.6) * .40 + vec3(.55, .80, 1.) * exp(-x * x * 26.) * .22) * g * smoothstep(1., .35, h) * step(0., d.y); 
    // more of the city, far away, under frost
    float s1 = spires(az + .2, 11., 2., .105), s2 = spires(az, 7.5, 7., .125);
    if (h < s1) c = mix(vec3(.20, .42, .62), vec3(.10, .20, .36), smoothstep(0., .1, h)); if (h < s2) c = mix(vec3(.25, .52, .72), vec3(.055, .12, .24), smoothstep(0., .1, h));
    return mix(c, vec3(.31, .58, .77), max(exp(-h * 34.) * .8, smoothstep(.004, -.012, d.y)));
}
// ice dust: points that wink, two depths drifting down
vec3 stars(vec3 d, float t, vec3 c) {
    vec3 o = vec3(0.); if (d.y < -.05) return o;
    for (int k = 0; k < 2; k++) {
        float F = float(k), z = 38. + 30. * F; vec3 q = d * z + vec3(sin(t * .11 + F) * .9, t * (.24 - .08 * F), t * .06), i = floor(q), f = fract(q) - .5; float r = h31(i + F * 17.); if (r < .82) continue;
        vec3 j = vec3(h31(i + 3.), h31(i + 5.), h31(i + 9.)) * .6 - .3; float w = .5 + .5 * sin(t * (1. + 3. * r) + r * 90.); o += vec3(.72, .90, 1.) * smoothstep(.085, .015, length(f - j)) * (.25 + .75 * w * w) * (.9 - .3 * F);
    }
    return o;
}
