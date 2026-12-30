// the graveyard's summer: a deep sky and thunderheads piled up all round, white as the crosses
// heaps: rounded lumps of three sizes, each net turned so that none of them shows
float heap(vec3 q) {
    const mat3 A = mat3(.36, .48, -.80, -.80, .60, 0., .48, .64, .60); q = A * q; float b = 1. - abs(vn(q * 1.6) * 2. - 1.); q = A * q + 4.; float b2 = 1. - abs(vn(q * 3.7) * 2. - 1.); q = A * q + 9.;
    return b * .50 + b2 * .30 + (1. - abs(vn(q * 8.9) * 2. - 1.)) * .20;
}
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(.4364, .7936, .4238); float h = max(d.y, 0.), az = atan(d.x, -d.z); vec3 c = mix(vec3(.60, .82, .95), vec3(.055, .30, .74), pow(clamp(h * 1.55, 0., 1.), .56));
    float m = max(dot(d, SUN), 0.); c += vec3(1., .96, .86) * (pow(m, 1400.) * 2.5 + pow(m, 60.) * .28 + pow(m, 7.) * .10);
    vec4 p = puffs(d, .9, .60, vec2(t * .006, 8.), SUN.xz, vec3(1.), vec3(.72, .84, .95)); c = mix(c, p.rgb, p.a * .8);
    // three walls of cloud, the far one lower and bluer: heaps on heaps, lit from above on the side of the sun
    for (int i = 0; i < 3; i++) {
        float F = float(i), a = az + t * (.0012 + .0010 * F) + F * 2.1; vec2 o = vec2(cos(a), sin(a)); float big = vn(vec3(o * (1.7 + .5 * F), F * 7.)), top = (.10 + .52 * big * big) * (.62 + .24 * F) - .05 * F;
        if (h > top + .16) continue;
        vec3 q = vec3(o * (3.4 + F), h * (5.2 + F) - t * .010); float n = heap(q);
        float e = top + (n - .55) * .20 - h, al = smoothstep(0., .008, e); if (al <= 0.) continue;
        // the light: how the heap falls away towards the sun
        vec3 k = q + vec3(.10 * SUN.x, .10 * SUN.z, .24); float n2 = heap(k);
        float l = clamp(.60 + (n - n2) * 2.1 - e * .85 + .16 * dot(normalize(d.xz + 1e-4), -normalize(SUN.xz)) , 0., 1.);
        vec3 w = mix(vec3(.50, .67, .87), vec3(.80, .89, .97), smoothstep(.10, .45, l)); w = mix(w, vec3(1.), smoothstep(.45, .72, l)); w = mix(w, vec3(.62, .82, .95), (1. - F * .5) * .34 + exp(-h * 13.) * .45); c = mix(c, w, al);
    }
    return mix(c, vec3(.74, .89, .96), max(exp(-h * 22.) * .6, smoothstep(.012, -.012, d.y)));
}
