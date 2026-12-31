// The Forest of Death: a lid of sick green cloud, a dull light behind it
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.); vec3 c = mix(vec3(.30, .37, .27), vec3(.09, .15, .12), smoothstep(0., .7, y)); vec2 p = d.xz / (y + .22); float n = fb(vec3(p * 1.4 + t * .008, t * .01));
    c = mix(c, vec3(.17, .23, .17), smoothstep(.42, .58, n) * .8); c = mix(c, vec3(.40, .46, .30), smoothstep(.60, .74, n) * .55); c += vec3(.30, .32, .16) * pow(max(dot(d, normalize(vec3(.5, .5, -.6))), 0.), 9.) * .6;
    return mix(c, vec3(.27, .34, .25), smoothstep(.16, .0, d.y) * .9);
}
