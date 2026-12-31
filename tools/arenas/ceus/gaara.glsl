// the night Deidara came to Suna: the huge full moon over the residence, stars, thin cloud, sand lifted by the wind
const vec3 MOON = vec3(.2873, .3420, -.8947);
vec3 stars(vec3 d, float t, vec3 c) {
    if (d.y < .02) return vec3(0.); vec3 q = d * 150., i = floor(q); float r = h31(i); if (r < .986) return vec3(0.);
    float k = smoothstep(.34, .04, length(fract(q) - .5)) * (.55 + .45 * sin(t * (1. + r * 9.) + r * 900.)); return mix(vec3(.65, .82, 1.), vec3(1., .95, .82), fract(r * 731.)) * k * smoothstep(.03, .28, d.y) * smoothstep(.975, .955, dot(d, MOON)) * smoothstep(.62, .30, dot(c, vec3(.33)));
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z), m = dot(d, MOON);
    vec3 c = mix(vec3(.31, .50, .69), vec3(.10, .24, .50), smoothstep(.0, .25, h)); c = mix(c, vec3(.022, .055, .19), smoothstep(.2, .9, h));
    c += vec3(.36, .56, .74) * (pow(max(m, 0.), 7.) * .26 + pow(max(m, 0.), 50.) * .42);
    vec3 f = facing(d, MOON); float q = length(f.xy) / .155;
    if (f.z > 0. && q < 1.04) { vec2 u = f.xy / .155; float n = fb(vec3(u * 1.7 + 3., 1.)), k = fb(vec3(u * 4.6, 7.)); vec3 s = mix(vec3(.97, 1., .98), vec3(.62, .79, .88), smoothstep(.46, .66, n)); s = mix(s, vec3(.80, .92, .95), smoothstep(.52, .62, k) * .45); s *= 1. - .16 * q * q; c = mix(c, s, smoothstep(1.015, .985, q)); }
    vec2 p = d.xz / (h + .16); float n = fb(vec3(p.x * .55 + t * .006, p.y * 1.7, 3.)), n2 = fb(vec3(p.x * 1.4 + t * .010, p.y * 4., 8.)), v = smoothstep(.55, .74, n * .62 + n2 * .44); c = mix(c, mix(vec3(.20, .33, .54), vec3(.72, .86, .94), pow(max(m, 0.), 10.)), v * .62 * smoothstep(.02, .15, d.y));
    vec3 o = vec3(cos(az), sin(az), 0.); float s = vn(vec3(o.xy * 6. + t * .05, h * 16.)) * vn(vec3(o.xy * 17. + t * .12, h * 40.)); c = mix(c, vec3(.52, .60, .66), s * exp(-h * 11.) * .9);
    return mix(c, vec3(.27, .43, .60), max(exp(-h * 40.) * .6, smoothstep(.003, -.012, d.y)));
}
