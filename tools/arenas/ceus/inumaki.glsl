// the hill of the Tokyo school on a clear morning: fresh blue, a few round clouds, mist in the valleys
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(.4364, .7936, .4238); float h = max(d.y, 0.), m = max(dot(d, SUN), 0.); vec3 c = mix(vec3(.66, .88, .93), vec3(.07, .37, .72), pow(clamp(h * 1.45, 0., 1.), .58)); c += vec3(1., .97, .86) * (pow(m, 1400.) * 2.5 + pow(m, 60.) * .26 + pow(m, 7.) * .10);
    vec4 p = puffs(d, 1.05, .53, vec2(t * .008, 11.), SUN.xz, vec3(1.), vec3(.66, .80, .90)); c = mix(c, p.rgb, p.a * .95);
    float az = atan(d.x, -d.z); vec2 o = vec2(cos(az), sin(az)); float mist = smoothstep(.16, .0, h - .10 * vn(vec3(o * 3. + t * .01, 1.))); return mix(c, vec3(.84, .93, .92), mist * .75);
}
