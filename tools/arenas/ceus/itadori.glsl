// Sendai, the night of the finger: torn teal clouds running in front of a white moon
vec3 sky(vec3 d, float t) {
    const vec3 M = vec3(-.5145, .5145, -.6860); float h = max(d.y, 0.), m = max(dot(d, M), 0.); vec3 c = mix(vec3(.050, .150, .170), vec3(.008, .030, .050), smoothstep(0., .6, h));
    c += vec3(.16, .34, .36) * (pow(m, 9.) * .35 + pow(m, 90.) * .5); float disc = smoothstep(.99915, .99935, m); c = mix(c, vec3(.88, .97, .93) - .22 * vn(d * 60.) * vec3(1., .9, .8), disc);
    if (d.y > .01) {
        vec2 p = d.xz / (d.y + .20) + vec2(t * .012, t * .004); float n = fb(vec3(p * 1.25, 3.)), n2 = fb(vec3(p * 1.25 + M.xz * .20, 3.)), a = smoothstep(.42, .60, n) * smoothstep(.01, .14, d.y), l = clamp((n - n2) * 4. + .35, 0., 1.);
        c = mix(c, mix(vec3(.018, .060, .075), vec3(.11, .27, .28), l) + vec3(.40, .62, .60) * pow(m, 16.) * l * .8, a * .90);
    }
    return mix(c, vec3(.070, .200, .225), exp(-h * 13.) * .8);
}
