// Mount Paozu: the clear blue of a mountain morning, tall painted clouds behind the needles, mist in the valley
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.); vec3 c = mix(vec3(.80, .93, .93), vec3(.16, .50, .86), pow(smoothstep(0., .6, y), .6));
    float a = atan(d.x, d.z); vec3 p = vec3(cos(a) * 3.2, y * 6.5, sin(a) * 3.2) + vec3(t * .004, 0., t * .003);
    float n = vn(p) * .55 + vn(p * 2.2 + 3.1) * .28 + vn(p * 4.7 + 9.2) * .17, m = smoothstep(.46, .54, n - y * .34), s = smoothstep(.50, .60, n - y * .34 + (vn(p * 2.2 + vec3(.0, .9, .0)) - .5) * .12);
    c = mix(c, vec3(.78, .87, .95), m * .95); c = mix(c, vec3(1., .99, .95), s * m * .95);
    return mix(c, vec3(.80, .93, .93), smoothstep(.10, .0, d.y) * .8);
}
