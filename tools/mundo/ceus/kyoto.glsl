// Kyoto at the end of an autumn afternoon: gold at the edge, a deep clear blue above, long clouds lit from below
vec3 sky(vec3 d, float t) {
    const vec3 SOL = vec3(.7660, .1736, -.6190); float y = max(d.y, 0.), s = max(dot(d, SOL), 0.); vec3 c = mix(vec3(.99, .76, .46), vec3(.86, .68, .60), smoothstep(.02, .18, y)); c = mix(c, vec3(.34, .52, .76), smoothstep(.12, .55, y)); c = mix(c, vec3(.14, .30, .60), smoothstep(.5, 1., y));
    c += vec3(.55, .28, .06) * pow(s, 8.) * .8; vec4 p = puffs(vec3(d.x * .55, d.y, d.z), .95, .555, vec2(t * .005, 8.), SOL.xz, vec3(1., .84, .60), vec3(.66, .48, .54)); c = mix(c, p.rgb, p.a * .88 * smoothstep(.06, .20, d.y));
    c = mix(c, vec3(1., .95, .80), smoothstep(.9940, .9962, s)); c += vec3(1., .66, .26) * pow(s, 70.) * .6;
    return mix(c, vec3(.94, .80, .62), smoothstep(.10, .0, d.y) * .8);
}
