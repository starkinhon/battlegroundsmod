// Sokyoku Hill on the day of the execution: a deep painted blue, white brush strokes that curl at the end, and under the
// horizon the Seireitei going on for ever, circle after circle of roofs, until the haze takes it
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.);
    vec3 c = mix(vec3(.62, .80, .93), vec3(.16, .45, .80), smoothstep(0., .24, h)); c = mix(c, vec3(.035, .20, .56), smoothstep(.18, .66, h)); c = mix(c, vec3(.015, .10, .38), smoothstep(.6, 1., h));
    if (d.y > -.01) {
        // the strokes: long cirrus bent round slow whirls, a hard edge on one side and a soft one on the other
        vec2 p = d.xz / (h + .26); float w1 = fb(vec3(p * .52 + 3., 1.)), w2 = fb(vec3(p * .52 + 19., 4.)); vec2 q = p + (vec2(w1, w2) - .5) * 2.6 + vec2(t * .006, 0.);
        float a = fb(vec3(q.x * .55, q.y * 2.6, 2.)), b = fb(vec3(q.x * 1.5 + 4., q.y * 7.5, 6.)), s = a * .72 + b * .30, k = smoothstep(.0, .10, d.y) * smoothstep(1.02, .55, h);
        c = mix(c, vec3(.50, .74, .95), smoothstep(.46, .60, s) * .55 * k); c = mix(c, vec3(.95, .98, 1.), smoothstep(.545, .640, s) * .92 * k);
        // low heaps of cloud far off
        vec4 u = puffs(d, 1.1, .640, vec2(t * .005, 7.), vec2(.6, .5), vec3(1.), vec3(.66, .80, .94)); c = mix(c, u.rgb, u.a * .85 * smoothstep(.34, .16, h));
    }
    vec3 haze = vec3(.81, .88, .92); c = mix(c, haze, exp(-h * 16.) * .85);
    if (d.y < 0.) {
        float D = .30 / max(-d.y, .0008); vec2 p = d.xz * D; float r = length(p), far = smoothstep(.9, 5.5, r);
        // roofs in blocks between white lanes; past the point where a roof is smaller than a pixel only their mean is left
        float m = vn(vec3(p * 9., 5.)), z = 34.; vec2 u = p * z; u.x += floor(u.y) * .37; vec2 id = floor(u), f = abs(fract(u) - .5); float R = h31(vec3(id, 7.)), w = smoothstep(4., 1.4, r);
        float roof = step(max(f.x / (.30 + .16 * R), f.y / .36), 1.) * step(.16, R); vec3 tile = mix(vec3(.40, .43, .49), vec3(.62, .60, .58), fract(R * 7.)) * (fract(u.y) < .5 ? 1.12 : .9);
        vec3 g = mix(vec3(.80, .82, .83), tile, mix(.55, roof, w)); g = mix(g, vec3(.36, .47, .34), smoothstep(.62, .72, m) * .6);
        float e = abs(fract(r * .85) - .5); g = mix(g, vec3(.97), smoothstep(.040, .015, e)); c = mix(mix(g, haze, .50), haze, far);
    }
    return c;
}
