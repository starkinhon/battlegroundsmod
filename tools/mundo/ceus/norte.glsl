// The Norte Gelado: the short clear day of the far north, a low pale sun, ice-blue air and curtains of green light that never quite go out
vec3 sky(vec3 d, float t) {
    const vec3 SOL = vec3(-.5657, .4695, .6780); float y = max(d.y, 0.), s = max(dot(d, SOL), 0.); vec3 c = mix(vec3(.88, .94, .98), vec3(.46, .68, .90), smoothstep(.0, .30, y)); c = mix(c, vec3(.13, .28, .60), smoothstep(.24, .95, y));
    vec2 p = d.xz / (y + .22); float n = fb(vec3(p * .7 + 3., t * .010)), f = 0.;
    for (int i = 0; i < 2; i++) { float F = float(i), l = p.y * (.9 + .3 * F) + 1.7 * n + .5 * sin(p.x * 1.4 + F * 2.4 + t * .03) - .9 + 1.7 * F; float raio = .65 + .35 * vn(vec3(p.x * 9., F * 4., t * .12)); f += exp(-max(l, 0.) * 2.6) * smoothstep(-.10, .04, l) * raio; }
    f *= smoothstep(.10, .34, y); c = mix(c, mix(vec3(.42, .98, .78), vec3(.52, .66, 1.), smoothstep(.3, .9, y)), clamp(f * .50, 0., .62));
    float a = atan(d.z, d.x), h = d.y, q = fb(vec3(a * 3.2 + t * .002, h * 15., 4.)); c = mix(c, vec3(.97, .98, 1.), smoothstep(.50, .64, q - abs(h - .10) * 1.1) * .85);
    c = mix(c, vec3(1., .99, .95), smoothstep(.9972, .9984, s)); c += vec3(1., .95, .86) * (pow(s, 40.) * .30 + pow(s, 6.) * .10);
    return mix(c, vec3(.85, .91, .96), smoothstep(.07, .0, d.y) * .9);
}
