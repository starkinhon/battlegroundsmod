// Jogo's mountain: black smoke over the whole sky, its belly lit red by the crater, embers in the gaps
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.); vec3 c = mix(vec3(.86, .34, .12), vec3(.30, .11, .09), smoothstep(.0, .30, y)); c = mix(c, vec3(.10, .06, .07), smoothstep(.25, .9, y)); vec2 p = d.xz / (y + .24); float n = fb(vec3(p * 1.2 + vec2(t * .012, 0.), t * .012)), m = fb(vec3(p * 3.4 - t * .016, 3.));
    float f = smoothstep(.38, .62, n * .7 + m * .3); c = mix(c, vec3(.13, .09, .09), f * .85); c += vec3(.95, .30, .05) * pow(max(1. - abs(n - .46) * 9., 0.), 2.) * .34 * smoothstep(.8, .1, y);
    c += vec3(.80, .26, .04) * pow(max(dot(d, normalize(vec3(-.74, .22, -.63))), 0.), 6.) * .55; return mix(c, vec3(.48, .24, .16), smoothstep(.14, .0, d.y) * .85);
}
