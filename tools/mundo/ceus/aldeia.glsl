// The cursed village: a low lid of wet cloud, a white sun drowned in it
vec3 sky(vec3 d, float t) {
    const vec3 SOL = vec3(.5417, .3420, .7679); float y = max(d.y, 0.), s = max(dot(d, SOL), 0.); vec3 c = mix(vec3(.60, .63, .55), vec3(.36, .42, .40), smoothstep(0., .7, y)); vec2 p = d.xz / (y + .20); float n = fb(vec3(p * 1.1 + t * .006, t * .008)), m = fb(vec3(p * 3.1 - t * .010, 4.));
    c = mix(c, vec3(.29, .34, .33), smoothstep(.40, .62, n) * .75); c = mix(c, vec3(.70, .72, .62), smoothstep(.56, .76, m) * .30 * smoothstep(.05, .3, y));
    c += vec3(.42, .42, .32) * pow(s, 14.) * .7; c = mix(c, vec3(.92, .93, .84), smoothstep(.9965, .9980, s) * .75);
    return mix(c, vec3(.55, .58, .51), smoothstep(.20, .0, d.y) * .95);
}
