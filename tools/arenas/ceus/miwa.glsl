// autumn over Kyoto: a high clean blue, mackerel clouds in rows and warm haze over the hills
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(.5361, .5897, .6040); float h = max(d.y, 0.), m = max(dot(d, SUN), 0.); vec3 c = mix(vec3(.66, .83, .90), vec3(.10, .36, .68), pow(clamp(h * 1.35, 0., 1.), .62)); c += vec3(1., .90, .70) * (pow(m, 1400.) * 2.4 + pow(m, 50.) * .25 + pow(m, 6.) * .12);
    if (d.y > .02) {
        vec2 p = d.xz / (d.y + .13) + vec2(t * .006, t * .002); float sheet = smoothstep(.40, .62, fb(vec3(p * .55, 2.))); 
        if (sheet > .01) { vec2 q = vec2(p.x * .8 + p.y * .6, p.y * .8 - p.x * .6) * 3.1; q.y *= 1.7; q += (vn(vec3(p * 2., 4.)) - .5) * 1.3; float n = vn(vec3(q, 1.)) * .65 + vn(vec3(q * 2.3, 6.)) * .35, a = smoothstep(.38, .62, n) * sheet * smoothstep(.02, .20, d.y); c = mix(c, mix(vec3(.86, .87, .90), vec3(1., .98, .94), smoothstep(.45, .8, n)), a * .88); }
    }
    return mix(c, vec3(.95, .86, .74), exp(-h * 12.) * .75);
}
