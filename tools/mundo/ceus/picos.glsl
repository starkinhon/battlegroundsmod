// The Picos do Dragão: the waste where the Saiyans came down, a deep blue noon over yellow dust, great heaps of cloud behind the pillars
vec3 sky(vec3 d, float t) {
    const vec3 SOL = vec3(.4364, .7936, .4238); float y = max(d.y, 0.), s = max(dot(d, SOL), 0.); vec3 c = mix(vec3(.93, .95, .86), vec3(.46, .80, .92), smoothstep(.0, .20, y)); c = mix(c, vec3(.08, .42, .80), smoothstep(.16, .85, y));
    float a = atan(d.z, d.x), h = d.y, n = fb(vec3(cos(a) * 3.2 + t * .003, h * 7., sin(a) * 3.2)), m = fb(vec3(cos(a) * 9., h * 20. - t * .004, sin(a) * 9. + 5.)), topo = .06 + .42 * smoothstep(.42, .66, vn(vec3(cos(a) * 1.6 + 2., 1., sin(a) * 1.6))); float q = n * .68 + m * .32 - h / topo * .20, nu = smoothstep(.36, .42, q) * smoothstep(-.02, .05, h);
    vec3 w = mix(vec3(.80, .78, .76), vec3(1., 1., .97), smoothstep(.37, .52, q + h * .35)); c = mix(c, mix(w, vec3(.98, .92, .78), exp(-h * 14.) * .7), nu * .95); vec4 p = puffs(d, .9, .62, vec2(t * .007, 5.), SOL.xz, vec3(1.), vec3(.80, .88, .94)); c = mix(c, p.rgb, p.a * .75 * smoothstep(.35, .55, d.y));
    c = mix(c, vec3(1., 1., .95), smoothstep(.9966, .9978, s)); c += vec3(1., .93, .74) * (pow(s, 50.) * .35 + pow(s, 7.) * .08);
    return mix(c, vec3(.90, .93, .85), smoothstep(.06, .0, d.y) * .8);
}
