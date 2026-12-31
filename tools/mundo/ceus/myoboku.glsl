// The toads' mountain: the low white sun in a yellow green dawn, turquoise overhead, clouds with green bellies and yellow rims
vec3 sky(vec3 d, float t) {
    const vec3 SOL = vec3(.5522, .1841, -.8131); float y = max(d.y, 0.), s = max(dot(d, SOL), 0.); vec3 c = mix(vec3(.86, .94, .36), vec3(.42, .82, .60), smoothstep(.03, .32, y)); c = mix(c, vec3(.10, .58, .74), smoothstep(.25, .85, y));
    c += vec3(.50, .46, .18) * pow(s, 9.) * .7; vec4 p = puffs(d, .95, .555, vec2(t * .006, 6.), SOL.xz, vec3(.94, .98, .58), vec3(.36, .66, .52)); c = mix(c, p.rgb, p.a * .92 * smoothstep(.10, .22, d.y));
    c = mix(c, vec3(1., 1., .90), smoothstep(.9945, .9965, s)); c += vec3(1., .98, .66) * pow(s, 90.) * .55;
    return mix(c, vec3(.78, .90, .50), smoothstep(.10, .0, d.y) * .8);
}
