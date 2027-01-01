// The sorcerers' school in the mountains: a milky morning, pink low down, thin veils of cloud over a pale blue
vec3 sky(vec3 d, float t) {
    const vec3 SOL = vec3(-.6124, .3536, -.7071); float y = max(d.y, 0.), s = max(dot(d, SOL), 0.); vec3 c = mix(vec3(.95, .82, .80), vec3(.66, .80, .90), smoothstep(.02, .30, y)); c = mix(c, vec3(.30, .56, .82), smoothstep(.25, .9, y));
    c += vec3(.30, .20, .12) * pow(s, 7.) * .7; vec4 p = puffs(d, .95, .53, vec2(t * .005, 3.), SOL.xz, vec3(1., .97, .95), vec3(.80, .74, .82)); c = mix(c, p.rgb, p.a * .85 * smoothstep(.08, .22, d.y));
    c = mix(c, vec3(1., .98, .92), smoothstep(.9955, .9972, s)); c += vec3(1., .88, .74) * pow(s, 80.) * .4;
    return mix(c, vec3(.93, .85, .84), smoothstep(.12, .0, d.y) * .85);
}
