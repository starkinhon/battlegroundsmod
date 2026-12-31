// sunset over the Third Training Ground: the big sun half behind the hills, bands of burning cloud
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(0., .072, -.9974); float h = max(d.y, 0.), az = atan(d.x, -d.z), m = max(dot(d, SUN), 0.), side = .5 + .5 * dot(normalize(d.xz + 1e-4), vec2(0., -1.));
    vec3 c = mix(vec3(1., .66, .24), vec3(.98, .40, .13), smoothstep(.0, .20, h)); c = mix(c, vec3(.72, .22, .18), smoothstep(.16, .48, h)); c = mix(c, vec3(.27, .13, .27), smoothstep(.42, .95, h));
    c = mix(mix(vec3(.80, .42, .34), vec3(.36, .20, .34), smoothstep(.0, .5, h)), c, .35 + .65 * side);
    c += vec3(1., .62, .20) * (pow(m, 14.) * .30 + pow(m, 120.) * .45);
    float s = length(vec2(d.x, d.y - SUN.y)) / .078; if (d.z < 0.) c = mix(c, mix(vec3(1., .93, .58), vec3(1., .66, .18), smoothstep(-.6, 1., (SUN.y - d.y) / .078)), smoothstep(1.02, .97, s));
    // long flat clouds: dark plum bodies, their under side on fire
    vec2 p = d.xz / (h + .14); float n = fb(vec3(p.x * .62 + t * .004, p.y * 1.5, 2.)), n2 = fb(vec3(p.x * .62 + t * .004, p.y * 1.5 + .16, 2.)), k = smoothstep(.53, .60, n), l = clamp((n - n2) * 5. + .45, 0., 1.);
    c = mix(c, mix(vec3(.47, .13, .17), vec3(1., .56, .24), l * (.45 + .55 * side)), k * smoothstep(.03, .13, d.y) * .88);
    vec3 o = vec3(cos(az), sin(az), 0.); float r1 = .034 + .080 * pow(fb(o * 2.6 + 3.), 1.3) + .004 * vn(o * 40.), r2 = .012 + .050 * pow(fb(o * 4.4 + 7.), 1.4) + .006 * vn(o * 50. + 4.);
    c = mix(c, mix(vec3(.80, .36, .18), vec3(.46, .17, .19), smoothstep(0., .08, h)), smoothstep(.0015, -.0015, h - r1)); c = mix(c, mix(vec3(.66, .30, .14), vec3(.30, .13, .13), smoothstep(0., .05, h)), smoothstep(.0015, -.0015, h - r2));
    return mix(c, vec3(1., .60, .28), max(exp(-h * 45.) * .5, smoothstep(.003, -.012, d.y)));
}
