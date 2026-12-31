// The Terras do Dragão: the mint and turquoise noon of the Cell Games, long soft clouds near the horizon
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.); vec3 c = mix(vec3(.84, .97, .94), vec3(.13, .60, .84), pow(smoothstep(0., .62, y), .62));
    float a = atan(d.x, d.z); vec3 p = vec3(cos(a) * 2.6, y * 9., sin(a) * 2.6) + vec3(t * .005, 0., t * .003);
    float n = vn(p) * .55 + vn(p * 2.1 + 5.7) * .28 + vn(p * 4.6 + 1.3) * .17, e = n - abs(y - .24) * .55, m = smoothstep(.47, .54, e), s = smoothstep(.50, .60, e + (vn(p * 2.1 + vec3(5.7, 6.5, 5.7)) - .5) * .14);
    c = mix(c, vec3(.72, .90, .95), m * .9); c = mix(c, vec3(1., 1., .97), s * m * .95);
    return mix(c, vec3(.81, .93, .94), smoothstep(.09, .0, d.y) * .8);
}
