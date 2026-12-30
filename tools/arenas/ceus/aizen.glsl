// Fake Karakura: the sky torn open like eyelids, four Gargantas with the dark behind them
void tear(vec3 d, vec3 k, vec2 s, float seed, float t, inout vec3 c) {
    vec3 f = facing(d, k); if (f.z < .2) return; vec2 p = f.xy / s; if (abs(p.x) > 1.12 || abs(p.y) > 2.4) return;
    float open = .93 + .07 * sin(t * .45 + seed), lid = pow(max(1. - p.x * p.x, 0.), .80) * open;
    // the sky comes apart in upright strips: each one ends at its own height
    float x = p.x * s.x / .0125, i = floor(x), j = h31(vec3(i, seed, 1.)), j2 = h31(vec3(floor(x * 2.7), seed, 2.)), up = lid * (.90 + .26 * j * j) , dn = lid * .74 * (.90 + .28 * j2 * j2);
    float hair = pow(h31(vec3(floor(x * 2.7), seed, 4.)), 9.) * .50 * lid, y = p.y;
    float in1 = smoothstep(.02, -.02, y - up) * smoothstep(-.02, .02, y + dn) * step(.004, lid), th = step(abs(fract(x * 2.7) - .5), .17) * smoothstep(.03, -.03, max(y - up - hair, -y - dn - hair)) * step(.10, lid);
    if (in1 + th <= 0.) return;
    vec2 w = f.xy * 9. + seed; float m = fb(vec3(w, t * .03)), m2 = fb(vec3(w * 2.7, 4.)); vec3 v = mix(vec3(.012, .009, .020), vec3(.145, .095, .185), smoothstep(.50, .72, m) * (.35 + .9 * m2));
    // the walls of the way through: pale uprights that close in on a black middle
    float deep = length(p * vec2(1., .9)); v += vec3(.30, .27, .36) * step(abs(fract(p.x * 11. / (.45 + .55 * deep)) - .5), .055) * smoothstep(.30, .62, deep) * smoothstep(1.05, .7, deep) * step(-.42 * lid, y) * .55; v *= smoothstep(.02, .60, deep) * .85 + .15;
    v += vec3(.36, .72, .84) * smoothstep(.13, .0, min(up - y, y + dn)) * .30;   // the day coming in at the edges
    c = mix(c, v, in1); c = mix(c, vec3(.010, .012, .022), th * (1. - in1));
}
vec3 sky(vec3 d, float t) {
    const vec2 SUN = vec2(.65, .40); float h = max(d.y, 0.); vec3 c = mix(vec3(.66, .90, .91), vec3(.20, .62, .74), pow(clamp(h * 1.5, 0., 1.), .60));
    c = mix(c, vec3(.13, .48, .66), smoothstep(.55, 1., h)); vec4 p = puffs(d, 1.05, .565, vec2(t * .008, 5.), SUN, vec3(.98, 1., 1.), vec3(.66, .84, .89)); c = mix(c, p.rgb, p.a * .93);
    tear(d, normalize(vec3(0., .60, -.92)), vec2(.50, .135), 2., t, c); tear(d, normalize(vec3(-.66, .33, -.80)), vec2(.30, .080), 9., t, c);
    tear(d, normalize(vec3(.70, .36, -.78)), vec2(.30, .080), 15., t, c); tear(d, normalize(vec3(.06, .27, -1.)), vec2(.25, .062), 23., t, c); return c;
}
