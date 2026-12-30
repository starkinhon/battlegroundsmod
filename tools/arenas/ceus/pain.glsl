// the Leaf after the village was gone: a tired afternoon sky, thin cloud, the dust still in the air and smoke going up far away
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(-.5164, .7746, .3651); float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.70, .77, .80), vec3(.30, .50, .70), pow(clamp(h * 1.35, 0., 1.), .66));
    // high thin cloud, drawn out by the wind, and a few low puffs
    vec2 u = d.xz / (h + .24); u = mat2(.88, .47, -.47, .88) * u; float n = fb(vec3(u.x * .8 + t * .005, u.y * 3.1, 2.)), n2 = fb(vec3(u * vec2(1.7, 5.5) + n * 1.4, 7.));
    c = mix(c, vec3(.93, .92, .89), smoothstep(.40, .74, n * .6 + n2 * .46) * smoothstep(0., .22, d.y) * .62);
    vec4 p = puffs(d, 1.3, .625, vec2(t * .008, 1.), SUN.xz, vec3(.97, .94, .90), vec3(.62, .66, .70)); c = mix(c, p.rgb, p.a * .80);
    c += vec3(1., .93, .80) * pow(max(dot(d, SUN), 0.), 9.) * .13;
    // the dust of the village: a warm bank all round, uneven, that thins out upwards
    vec2 o = vec2(cos(az), sin(az)); float b = fb(vec3(o * 3.2, h * 4. - t * .012)); c = mix(c, vec3(.76, .68, .56), clamp(exp(-h * (2.6 + 5. * b)) * (.50 + .75 * b), 0., .90));
    // smoke of what still burns: few columns, far, each leaning with the wind and opening as it climbs
    for (int i = 0; i < 5; i++) {
        float F = float(i), a0 = -2.75 + 1.23 * F + .35 * h31(vec3(F, 3., 1.)), H = .52 + .30 * h31(vec3(F, 8., 2.)); if (h > H) continue;
        float x = mod(az - a0 - h * h * 1.1 - h * .16 + 3.14159, 6.28318) - 3.14159, w = .020 + .20 * h; if (abs(x) > w * 2.6) continue;
        float s = fb(vec3(x * 17., h * 15. - t * .10, F * 4.)), s2 = fb(vec3(x * 40., h * 34. - t * .16, F * 4. + s * 1.5));
        float k = smoothstep(1.15, .25, abs(x) / w + (s - .5) * 2.1) * smoothstep(H, H * .15, h) * smoothstep(.0, .025, d.y);
        c = mix(c, mix(vec3(.33, .31, .30), vec3(.68, .645, .60), smoothstep(.30, .68, s2 + x / w * -.12 + h * .3)), k * .72);
    }
    return mix(c, vec3(.76, .69, .585), smoothstep(.02, -.02, d.y));
}
