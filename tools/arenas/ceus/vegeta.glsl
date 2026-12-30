// Gizard Wasteland: turquoise above, mauve and pink down to the horizon, where more of the stacks of rock fade away
float stackRock(float az, float h, float per, float seed, float tall) {
    float n = floor(6.2831853 * per), a = mod(az, 6.2831853) / 6.2831853 * n, i = floor(a), f = fract(a) - .5, r = h31(vec3(i, seed, 3.)); if (r < .34) return 0.;
    float H = tall * (.45 + .75 * h31(vec3(i, seed, 8.))), u = h / H; if (u > 1.) return 0.; f -= (h31(vec3(i, seed, 5.)) - .5) * .34;
    float w = mix(.30, .12, smoothstep(0., .42, u)) + .075 * smoothstep(.50, .72, u) - .035 * smoothstep(.88, 1., u) + .020 * step(.5, fract(u * 7. + r * 3.)); return step(abs(f + .03 * (h31(vec3(floor(u * 7. + r * 3.), i, seed)) - .5)), w * (.7 + .5 * r));
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.99, .90, .86), vec3(.86, .70, .86), smoothstep(.0, .13, h)); c = mix(c, vec3(.44, .74, .78), smoothstep(.10, .30, h)); c = mix(c, vec3(.075, .60, .62), smoothstep(.24, .62, h)); c = mix(c, vec3(.03, .42, .50), smoothstep(.6, 1., h));
    // two washes of thin cloud, no more: the anime leaves this sky almost empty
    vec2 p = d.xz / (h + .20); float n = fb(vec3(p.x * .55 + t * .006, p.y * 1.7, 2.)), m = fb(vec3(p.x * 1.6 + t * .010, p.y * 4.2, 6.)); c = mix(c, vec3(.97, .90, .95), smoothstep(.56, .70, n * .6 + m * .46) * .55 * smoothstep(.02, .16, d.y));
    c = mix(c, vec3(.90, .76, .86), step(h, .035 + .012 * vn(vec3(cos(az) * 9., sin(az) * 9., 1.))) * .75);
    c = mix(c, vec3(.89, .73, .84), stackRock(az + .3, h, 9.5, 1., .070) * .85); c = mix(c, vec3(.88, .68, .74), stackRock(az, h, 6.5, 4., .100) * .9);
    return mix(c, vec3(.95, .82, .84), max(exp(-h * 40.) * .75, smoothstep(.004, -.012, d.y)));
}
