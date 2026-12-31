// the end of the afternoon of the exchange event: olive and gold clouds in long rolls, a low sun behind the wood
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(-.7071, .1980, -.6788); float h = max(d.y, 0.), m = max(dot(d, SUN), 0.); vec3 c = mix(vec3(.92, .70, .36), vec3(.34, .33, .36), smoothstep(0., .62, h)); c += vec3(.95, .60, .22) * (pow(m, 6.) * .28 + pow(m, 60.) * .45 + pow(m, 900.) * 1.4);
    if (d.y > .01) {
        vec2 p = d.xz / (d.y + .17); p = vec2(p.x * .55 + p.y * .35, p.y * 1.15 - p.x * .5) + vec2(t * .007, t * .003); float n = fb(vec3(p * 1.15, 5.)), n2 = fb(vec3(p * 1.15 + vec2(-.20, -.12), 5.)), a = smoothstep(.36, .50, n) * smoothstep(.01, .12, d.y), l = clamp((n - n2) * 3.8 + .45, 0., 1.);
        vec3 w = mix(vec3(.235, .215, .215), vec3(.56, .50, .34), smoothstep(.1, .55, l)); w = mix(w, vec3(.98, .82, .48), smoothstep(.55, .95, l)); c = mix(c, w + vec3(.6, .32, .08) * pow(m, 10.) * .6, a * .92);
    }
    return mix(c, vec3(.80, .62, .36), exp(-h * 15.) * .7);
}
