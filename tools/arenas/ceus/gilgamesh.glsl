// Uruk at the end of the day: gold at the foot of the sky, violet at the crown, and the first stars of the gods
vec3 sky(vec3 d, float t) {
    const vec3 SUN = vec3(-.4204, .1095, -.9007); float h = max(d.y, 0.), m = max(dot(d, SUN), 0.), away = .5 + .5 * dot(normalize(d.xz + 1e-4), normalize(SUN.xz));
    vec3 lo = mix(vec3(.80, .43, .46), vec3(1., .78, .36), away), mid = mix(vec3(.52, .27, .52), vec3(.94, .43, .34), away), hi = vec3(.235, .165, .52);
    vec3 c = mix(lo, mid, smoothstep(.0, .26, h)); c = mix(c, vec3(.55, .25, .56), smoothstep(.20, .46, h)); c = mix(c, hi, smoothstep(.38, .78, h)); c = mix(c, vec3(.10, .085, .33), smoothstep(.72, 1., h));
    // clouds in heaps, burning underneath
    vec2 u = d.xz / (h + .17) * vec2(.95, 1.15) + vec2(t * .006, 3.); float n = fb(vec3(u, 2.)), n2 = fb(vec3(u + SUN.xz * .24, 2.)), l = clamp((n - n2) * 3.4 + .50, 0., 1.), a = smoothstep(.50, .57, n) * smoothstep(.01, .09, d.y);
    vec3 cd = mix(vec3(.42, .20, .44), vec3(.60, .30, .50), away), cl = mix(vec3(.98, .60, .52), vec3(1., .86, .52), away * smoothstep(.75, .1, h)); c = mix(c, mix(cd, cl, smoothstep(.18, .82, l)), a * .94);
    // the sun, its rays, and the gold it leaves on everything
    vec3 f = facing(d, SUN); if (f.z > .02) { float an = atan(f.y, f.x), r = vn(vec3(cos(an) * 6., sin(an) * 6., t * .06)) * .6 + vn(vec3(cos(an) * 15., sin(an) * 15., 4. - t * .05)) * .4; c += vec3(1., .72, .34) * smoothstep(.42, .78, r) * exp(-length(f.xy) * 1.7) * .42 * (1. - a * .5); }
    c += vec3(1., .74, .36) * (pow(m, 14.) * .30 + pow(m, 90.) * .42); return mix(c, vec3(1., .97, .84), smoothstep(.99830, .99885, m));
}
vec3 stars(vec3 d, float t, vec3 c) {
    vec3 q = d * 120., k = floor(q); float s = h31(k), h = d.y; if (s < .9925 || h < .3) return vec3(0.);
    return vec3(1., .92, .78) * smoothstep(.22, .02, length(fract(q) - vec3(h31(k + 3.), h31(k + 5.), h31(k + 9.)) * .5 - .25)) * smoothstep(.30, .70, h) * (.75 + .25 * sin(t * 1.6 + s * 9e3)) * smoothstep(.62, .40, c.r);
}
