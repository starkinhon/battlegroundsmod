// Dagon's shore: his domain's perfect summer, a blue too clean, towers of white cloud standing on the sea
vec3 sky(vec3 d, float t) {
    const vec3 SOL = vec3(-.4330, .7071, .5590); float y = max(d.y, 0.), s = max(dot(d, SOL), 0.); vec3 c = mix(vec3(.74, .93, .96), vec3(.22, .66, .94), smoothstep(.0, .34, y)); c = mix(c, vec3(.04, .32, .78), smoothstep(.3, 1., y));
    float a = atan(d.z, d.x), h = d.y, n = fb(vec3(a * 5.2 + t * .002, h * 9., 2.)), m = fb(vec3(a * 15., h * 26., 5. + t * .004)), topo = .10 + .30 * smoothstep(.40, .68, fb(vec3(a * 1.7, 1., 7.))); float q = n * .7 + m * .3 - h / max(topo, .02) * .22; float nu = smoothstep(.36, .43, q) * smoothstep(.0, .03, h);
    c = mix(c, mix(vec3(.70, .82, .93), vec3(1.), smoothstep(.38, .56, q + h * .5)), nu); vec4 p = puffs(d, .95, .60, vec2(t * .008, 1.), SOL.xz, vec3(1.), vec3(.80, .90, .97)); c = mix(c, p.rgb, p.a * .8 * smoothstep(.35, .55, d.y));
    c = mix(c, vec3(1., 1., .97), smoothstep(.9968, .9980, s)); c += vec3(1., .97, .84) * pow(s, 60.) * .45;
    return mix(c, vec3(.76, .92, .95), smoothstep(.05, .0, d.y) * .85);
}
