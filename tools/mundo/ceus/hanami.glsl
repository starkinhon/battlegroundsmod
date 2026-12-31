// Hanami's garden: a soft green spring noon, great round clouds, the light coming through pollen
vec3 sky(vec3 d, float t) {
    const vec3 SOL = vec3(.3830, .6428, -.6634); float y = max(d.y, 0.), s = max(dot(d, SOL), 0.); vec3 c = mix(vec3(.86, .96, .80), vec3(.52, .86, .88), smoothstep(.02, .32, y)); c = mix(c, vec3(.18, .60, .86), smoothstep(.25, .9, y));
    c += vec3(.34, .30, .14) * pow(s, 6.) * .6; vec4 p = puffs(d, .95, .545, vec2(t * .007, 5.), SOL.xz, vec3(1., 1., .97), vec3(.76, .84, .90)); c = mix(c, mix(p.rgb, p.rgb * vec3(1.02, .93, .96), .5), p.a * .92 * smoothstep(.08, .20, d.y));
    c = mix(c, vec3(1., 1., .92), smoothstep(.9958, .9974, s)); c += vec3(1., .95, .72) * pow(s, 60.) * .45;
    return mix(c, vec3(.84, .94, .80), smoothstep(.10, .0, d.y) * .85);
}
