// Jaku turned to dust: a hard blue noon over it, shafts of light, and the ash of the city still going up
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(-.5203, .7434, -.4204); float h = max(d.y, 0.), az = atan(d.x, -d.z); vec3 c = mix(vec3(.50, .66, .83), vec3(.065, .215, .60), pow(clamp(h * 1.6, 0., 1.), .55));
    vec4 p = puffs(d, 1.25, .555, vec2(t * .009, 1.), SUN.xz, vec3(1.), vec3(.56, .69, .88)); c = mix(c, p.rgb, p.a * .96);
    float m = max(dot(d, SUN), 0.); c += vec3(1., .95, .84) * (pow(m, 900.) * 2. + pow(m, 40.) * .22 + pow(m, 6.) * .10);
    // shafts out of the sun, in the dust
    vec3 f = facing(d, SUN); if (f.z > .02) { float a = atan(f.y, f.x), s = vn(vec3(cos(a) * 7., sin(a) * 7., t * .05)) * vn(vec3(cos(a) * 17., sin(a) * 17., 3. - t * .04)); c += vec3(.95, .90, .78) * smoothstep(.20, .62, s) * smoothstep(.12, .5, length(f.xy)) * exp(-h * 1.7) * .26; }
    // the haze of ground concrete, and columns of it that lean with the wind
    float lean = az + h * .55; vec3 q = vec3(cos(lean) * 4.2, sin(lean) * 4.2, h * 3.4 - t * .030); float n = fb(q), n2 = fb(q * 2.6 + n * 1.5);
    float tall = .10 + .62 * pow(vn(vec3(cos(az) * 2.1, sin(az) * 2.1, 7.)), 2.), dust = smoothstep(tall, tall * .12, h + (n - .5) * .34) * (.42 + .75 * smoothstep(.34, .62, n2));
    vec3 g = mix(vec3(.31, .275, .27), vec3(.80, .725, .64), smoothstep(.34, .66, n2 + .22 * dot(d, SUN))); c = mix(c, g, clamp(dust, 0., .94));
    c = mix(c, vec3(.72, .67, .60), exp(-h * 15.) * .75);
    // grains of the city: black flakes breaking up as they rise
    for (int i = 0; i < 2; i++) {
        float s = i == 0 ? 26. : 58., F = float(i); vec2 u = vec2(az * s * .62 + h * 5., h * s - t * (.55 + .5 * F)), k = floor(u), w = fract(u) - .5; float r = h31(vec3(k, F));
        w -= (vec2(h31(vec3(k, 4.)), h31(vec3(k, 6.))) - .5) * .6; float a = r * 50. + t * (r - .1), e = abs(w.x * cos(a) - w.y * sin(a)) * 1.7 + abs(w.x * sin(a) + w.y * cos(a));
        if (d.y > 0. && r < .30 * smoothstep(.62, .05, h)) c = mix(c, vec3(.115, .10, .105), smoothstep(.02, -.02, e - .05 - .40 * r) * .9);
    }
    return mix(c, vec3(.68, .63, .565), smoothstep(.012, -.012, d.y));
}
