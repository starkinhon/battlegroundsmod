// Amegakure: heavy violet grey clouds rolling low, lighter where they part, lightning far inside them now and then
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.); vec2 p = d.xz / (y + .20); float n = fb(vec3(p * 1.1 + vec2(t * .012, 0.), t * .012)), m = fb(vec3(p * 1.1 + vec2(t * .012 + .16, .12), t * .012));
    vec3 c = mix(vec3(.23, .23, .30), vec3(.50, .50, .60), clamp(.5 + (n - m) * 4.2, 0., 1.)); c = mix(c, vec3(.15, .15, .21), smoothstep(.50, .34, n) * .7); c = mix(c, vec3(.60, .60, .69), smoothstep(.60, .74, n) * .6);
    float k = floor(t / 7.), f = fract(t / 7.) * 7., z = h31(vec3(k, 3., 1.)) * 6.28; float l = (exp(-f * 9.) + .6 * exp(-abs(f - .28) * 14.)) * step(.35, h31(vec3(k, 1., 2.))); c += vec3(.42, .44, .60) * l * pow(max(dot(normalize(d.xz + .001), vec2(cos(z), sin(z))), 0.), 6.) * smoothstep(.35, .75, n + .2);
    return mix(c, vec3(.42, .43, .51), smoothstep(.22, .0, d.y) * .92);
}
