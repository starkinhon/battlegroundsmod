// dusk over the Nara forest: a cold teal sky, thin veils of mist, the last pale light, rank after rank of old trees
float pines(vec3 o, float f, float s, float h, float tall) {
    float a = atan(o.y, o.x) / 6.2832 * f, r = -1.; for (int i = -1; i < 2; i++) { float k = floor(a) + float(i), u = h31(vec3(mod(k, f), s, 2.)), x = abs(a - k - .5 - (u - .5) * .6), H = tall * (.55 + .75 * h31(vec3(mod(k, f), s, 7.))), y = h / H; r = max(r, (1. - y) * (.62 + .16 * sin(y * 26. + u * 9.)) - x); r = max(r, min(.09 - x, .75 - y)); } return r;
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.60, .76, .68), vec3(.27, .48, .50), smoothstep(.0, .22, h)); c = mix(c, vec3(.075, .20, .26), smoothstep(.16, .75, h));
    float m = max(dot(d, normalize(vec3(-.35, .34, -.87))), 0.); c += vec3(.55, .62, .44) * (pow(m, 9.) * .30 + pow(m, 60.) * .28);
    vec2 p = d.xz / (h + .2); float n = fb(vec3(p * .8 + vec2(t * .006, 0.), 2.)), n2 = fb(vec3(p * vec2(.5, 1.6) + vec2(t * .010, 4.), 5.)); c = mix(c, vec3(.50, .66, .64), smoothstep(.50, .74, n * .6 + n2 * .44) * .55 * smoothstep(.02, .2, d.y));
    vec3 o = vec3(cos(az), sin(az), 0.); float mist = vn(vec3(o.xy * 5. + t * .02, h * 22. - t * .01));
    c = mix(c, vec3(.33, .53, .52), smoothstep(-.02, .02, pines(o, 150., 1., h, .150)) * .75); c = mix(c, vec3(.58, .73, .68), exp(-h * 26.) * .45 * mist);
    c = mix(c, vec3(.16, .32, .33), smoothstep(-.02, .02, pines(o, 104., 4., h, .135)) * .92); c = mix(c, vec3(.42, .60, .57), exp(-h * 34.) * .6 * mist);
    return mix(c, vec3(.24, .42, .40), max(exp(-h * 40.) * .6, smoothstep(.003, -.012, d.y)));
}
