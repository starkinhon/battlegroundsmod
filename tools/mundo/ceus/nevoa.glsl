// The Land of Water: teal dusk under the mist, banks of it lying one behind the other, a white disc that never warms
vec3 sky(vec3 d, float t) {
    const vec3 SOL = vec3(-.5774, .4082, -.7071); float y = max(d.y, 0.), s = max(dot(d, SOL), 0.), a = atan(d.x, d.z); vec3 c = mix(vec3(.42, .56, .56), vec3(.07, .19, .23), pow(smoothstep(0., .75, y), .7));
    c += vec3(.36, .44, .42) * pow(s, 14.) * .55; c = mix(c, vec3(.84, .93, .90), smoothstep(.9968, .9978, s) * .85);
    for (int i = 0; i < 3; i++) { float F = float(i); vec3 q = vec3(cos(a) * (2. + F), y * (11. - 2. * F) - F * 3., sin(a) * (2. + F)) + vec3(t * (.006 + .004 * F), F * 5., t * .004); float n = vn(q) * .6 + vn(q * 2.1 + 4.) * .4; c = mix(c, vec3(.44, .57, .56) + .05 * F, smoothstep(.42, .72, n) * .42 * smoothstep(.62, .08, y)); }
    return mix(c, vec3(.44, .57, .57), smoothstep(.16, .0, d.y) * .95);
}
