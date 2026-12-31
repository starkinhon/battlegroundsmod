// the valley of the Yasohachi bridge at night: violet dark, the river of stars, a veil of thin cloud
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.); vec3 c = mix(vec3(.105, .085, .235), vec3(.012, .010, .045), smoothstep(0., .55, h)); const vec3 N = vec3(.6247, .4685, .6247);
    float b = dot(d, N), w = exp(-b * b * 16.); if (w > .02) { float n = fb(d * 5.5 + 3.), q = fb(d * 13. + 9.); c += (vec3(.20, .15, .40) * n + vec3(.32, .20, .36) * max(0., q - .42) * 1.6) * w * smoothstep(.0, .25, h); c *= 1. - .5 * smoothstep(.50, .66, q) * exp(-b * b * 90.); }
    if (d.y > .01) { vec2 p = d.xz / (d.y + .2) + vec2(t * .006, 0.); float a = smoothstep(.50, .74, fb(vec3(p * 1.1, 7.))) * smoothstep(.01, .16, d.y); c = mix(c, vec3(.090, .072, .190), a * .75); }
    return mix(c, vec3(.112, .095, .240), exp(-h * 11.) * .8);
}
vec3 stars(vec3 d, float t, vec3 c) {
    if (d.y < .02) return vec3(0.); vec3 q = d * 150., i = floor(q); float r = h31(i); if (r < .9915) return vec3(0.);
    float k = smoothstep(.34, .06, length(fract(q) - .5)) * smoothstep(.02, .22, d.y) * (.55 + .45 * sin(t * (.8 + r * 40.) + r * 900.)); return mix(vec3(.72, .78, 1.), vec3(1., .82, .92), h31(i + 5.)) * k * clamp(1.25 - c.b * 3., .2, 1.);
}
