// The sacred land: a deep clean blue over the forest; high up the palace swims over a floor of painted clouds
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.); vec3 c = mix(vec3(.72, .93, .97), vec3(.05, .42, .78), pow(smoothstep(0., .65, y), .55));
    float a = atan(d.x, d.z); vec3 p = vec3(cos(a) * 2.8, d.y * 6., sin(a) * 2.8) + vec3(t * .004, 0., -t * .003);
    float n = vn(p) * .56 + vn(p * 2.2 + 8.1) * .28 + vn(p * 4.5 + 2.7) * .16, e = n - max(d.y + .06, 0.) * .85, m = smoothstep(.40, .47, e), s = smoothstep(.44, .56, e + (vn(p * 2.2 + vec3(8.1, 9.1, 8.1)) - .5) * .16);
    c = mix(c, vec3(.66, .84, .95), m * .92); return mix(c, vec3(1., .995, .97), s * m * .95);
}
