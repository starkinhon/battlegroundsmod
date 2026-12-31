// The Deserto Vermelho: a hot sky, turquoise overhead going to pale gold, thin stretched clouds
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.); vec3 c = mix(vec3(1., .88, .66), vec3(.18, .58, .74), pow(smoothstep(.02, .6, y), .7));
    float a = atan(d.x, d.z); vec3 p = vec3(cos(a) * 1.7, y * 16., sin(a) * 1.7) + vec3(t * .004, 0., t * .002);
    float n = vn(p) * .55 + vn(p * vec3(2., 1.4, 2.) + 4.4) * .29 + vn(p * vec3(4.4, 2., 4.4) + 1.7) * .16, e = n - abs(y - .27) * .7, m = smoothstep(.47, .55, e), s = smoothstep(.52, .62, e);
    c = mix(c, vec3(1., .87, .72), m * .85); c = mix(c, vec3(1., .97, .90), s * .95);
    return mix(c, vec3(.965, .85, .68), smoothstep(.10, .0, d.y) * .85);
}
