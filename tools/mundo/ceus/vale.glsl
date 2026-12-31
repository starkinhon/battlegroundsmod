// The Valley of the End: deep blue brushed with thin high streaks, heaps standing far behind the walls
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.), a = atan(d.x, d.z); vec3 c = mix(vec3(.64, .84, .97), vec3(.05, .26, .70), pow(smoothstep(0., .62, y), .6));
    vec2 p = d.xz / (y + .2); float s = vn(vec3(p.x * 1.1 + p.y * .7 + t * .01, p.y * 5. - p.x * 2.2, 1.)) * .6 + vn(vec3(p.x * 2.4, p.y * 11. - p.x * 4., 5.)) * .4; c = mix(c, vec3(.80, .92, 1.), smoothstep(.50, .78, s) * .55 * smoothstep(.06, .3, y));
    vec3 q = vec3(cos(a) * 3.4, y * 7., sin(a) * 3.4) + vec3(t * .003, 0., 0.); float n = vn(q) * .55 + vn(q * 2.2 + 3.) * .28 + vn(q * 4.7 + 9.) * .17 - y * .75;
    c = mix(c, vec3(.70, .84, .95), smoothstep(.40, .47, n) * .9); c = mix(c, vec3(1., 1., .98), smoothstep(.45, .54, n + (vn(q * 2.2 + vec3(3., 3.7, 3.)) - .5) * .12) * .95);
    return mix(c, vec3(.68, .85, .93), smoothstep(.06, .0, d.y) * .8);
}
