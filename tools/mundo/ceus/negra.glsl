// The black forest: no day at all, a violet dark with slow bands of cursed light and a thin sick moon
vec3 sky(vec3 d, float t) {
    const vec3 LUA = vec3(-.4698, .5736, -.6710); float y = max(d.y, 0.), s = max(dot(d, LUA), 0.); vec3 c = mix(vec3(.36, .28, .46), vec3(.10, .07, .17), smoothstep(.0, .6, y)); vec2 p = d.xz / (y + .26); float n = fb(vec3(p * 1.5 + t * .007, t * .012)), m = fb(vec3(p * .8 - t * .004, 9.));
    c = mix(c, vec3(.17, .12, .24), smoothstep(.40, .60, n) * .8); c += vec3(.34, .10, .46) * pow(max(1. - abs(m - .5) * 11., 0.), 2.) * .30 * smoothstep(.02, .2, y); c += vec3(.26, .16, .34) * pow(s, 10.) * .7;
    float disco = smoothstep(.9950, .9958, s), falta = smoothstep(.9945, .9958, dot(d, normalize(LUA + vec3(.045, .025, .0)))); c = mix(c, vec3(.86, .78, .94), disco * (1. - falta) * (1. - smoothstep(.45, .6, n) * .5));
    return mix(c, vec3(.30, .24, .38), smoothstep(.16, .0, d.y) * .9);
}
