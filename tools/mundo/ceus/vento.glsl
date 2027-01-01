// The Land of Wind: hard blue, long flat clouds with orange bellies near the ground, gold dust at the edge
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.), a = atan(d.x, d.z); vec3 c = mix(vec3(.80, .88, .86), vec3(.13, .43, .80), pow(smoothstep(.0, .55, y), .6));
    vec3 q = vec3(cos(a) * 2.6, y * 17., sin(a) * 2.6) + vec3(t * .006, 0., t * .003); float n = vn(q) * .55 + vn(q * vec3(2.1, 1.5, 2.1) + 4.) * .29 + vn(q * vec3(4.6, 2.2, 4.6) + 1.7) * .16, e = n - abs(y - .20) * 1.0;
    c = mix(c, vec3(.96, .66, .42), smoothstep(.45, .52, e) * .9); c = mix(c, vec3(1., .95, .86), smoothstep(.50, .58, e + (vn(q * 2.1 + vec3(4., 5.2, 4.)) - .5) * .16) * .95);
    return mix(c, vec3(.94, .84, .62), smoothstep(.13, .0, d.y) * .9);
}
