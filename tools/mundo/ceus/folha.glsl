// The Land of Fire: clear blue over the green, small white heaps of cloud in ranks down to a pale turquoise edge
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.); vec3 c = mix(vec3(.62, .90, .93), vec3(.10, .47, .86), pow(smoothstep(0., .55, y), .62));
    vec4 p = puffs(d, 1.15, .53, vec2(t * .006, 1.), vec2(.6, .5), vec3(1., 1., .98), vec3(.66, .84, .95)); c = mix(c, p.rgb, p.a * smoothstep(.03, .14, d.y));
    float a = atan(d.x, d.z); vec3 q = vec3(cos(a) * 5., y * 22., sin(a) * 5.) + vec3(t * .004, 0., 0.); float n = vn(q) * .6 + vn(q * 2.2 + 3.) * .4, e = n - abs(y - .075) * 5.;
    c = mix(c, vec3(.72, .90, .96), smoothstep(.42, .50, e) * .9); c = mix(c, vec3(1.), smoothstep(.50, .57, e) * .95);
    return mix(c, vec3(.66, .90, .90), smoothstep(.05, .0, d.y) * .9);
}
