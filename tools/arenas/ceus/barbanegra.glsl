// Marineford after the Gura Gura: the air itself cracked like glass over a dark sky
// straight cracks: the plane shared out among points set on a net of rays and rings. n: rays, k: how fast the rings close in
vec2 shard(vec2 k, float n, float g, float spin) {
    k.x = mod(k.x, n); float a = (k.x + .1 + .8 * h31(vec3(k, n + spin))) / n * 6.2831853, r = exp((k.y + .1 + .8 * h31(vec3(k, n + spin + 7.))) / g); return vec2(cos(a), sin(a)) * r;
}
vec3 shards(vec2 p, float n, float g, float spin) {
    float r = length(p), a = atan(p.y, p.x) / 6.2831853; vec2 i = floor(vec2((a + 1.) * n, log(max(r, .004)) * g)), r0 = vec2(0.); float m = 1e9, e = 1e9, id = 0., on = 0.; vec2 q[15]; int u = 0;
    for (int y = -2; y <= 2; y++) for (int x = -1; x <= 1; x++) { vec2 v = shard(i + vec2(x, y), n, g, spin) - p; q[u++] = v; float l = dot(v, v); if (l < m) { m = l; r0 = v; id = h31(vec3(i + vec2(x, y), 3.)); } }
    for (int j = 0; j < 15; j++) { vec2 v = q[j] - r0; float l = dot(v, v); if (l > 1e-9) { float k = dot(.5 * (q[j] + r0), v / sqrt(l)); if (k < e) { e = k; vec2 z = q[j] + r0 + 2. * p; on = h31(vec3(floor(z * 900.), n)); } } }
    return vec3(e, id, on);
}
// one blow: cracks run out from k; beat: 0 at rest, 1 when it shakes again
vec3 blow(vec3 d, vec3 k, float size, float spin, float beat, inout vec3 c) {
    vec3 f = facing(d, k); if (f.z < .15) return vec3(0.);
    vec2 p = f.xy / size; float r = length(p); if (r > 1.7) return vec3(0.);
    float a = atan(p.y, p.x), reach = .50 + 1.05 * vn(vec3(cos(a) * 2.4, sin(a) * 2.4, spin * 3.)), fade = smoothstep(reach, reach * .35, r);
    p += (vec2(vn(vec3(p * 9., spin)), vn(vec3(p * 9., spin + 5.))) - .5) * .035 * r; vec3 s = shards(p, 13., 1.15, spin), s2; float w = .0042 + .0035 * r;
    float keep = smoothstep(.30, .42, s.z + .22 * (1. - r)), l = smoothstep(w * 1.6, w * .5, s.x) * fade * keep * (.55 + .6 * vn(vec3(p * 5., 2.))), g = exp(-s.x / (.012 + .02 * r)) * fade * keep, l2 = 0.;
    if (r < reach * .7) s2 = shards(p * 1.13, 25., 2.2, spin + 2.), l2 = smoothstep(w * 1.4, w * .3, s2.x) * step(.52, s2.z) * smoothstep(reach * .7, reach * .1, r) * .55;
    // every shard shows the sky a little out of place
    float in_ = smoothstep(0., .05 + .10 * r, s.x) * fade; c *= 1. + (s.y - .5) * .5 * in_; c += vec3(.10, .19, .27) * s.y * in_ * .5;
    return vec3(.62, .92, 1.) * (max(l, l2) * (1.05 + beat) + g * (.24 + .5 * beat)) + vec3(.75, .96, 1.) * exp(-r * r * 420.) * (.7 + beat) + vec3(.16, .36, .52) * exp(-r * 2.6) * (.20 + .5 * beat);
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.); vec3 c = mix(vec3(.38, .46, .56), vec3(.055, .085, .150), pow(clamp(h * 1.45, 0., 1.), .60));
    vec2 u = d.xz / (h + .22) * vec2(.8, 1.25) + vec2(t * .010, 0.); float n = fb(vec3(u, t * .006)), n2 = fb(vec3(u * 2.3 + n * 1.6, 5.));
    c = mix(c, vec3(.075, .095, .135), smoothstep(.40, .66, n) * .85 * smoothstep(0., .08, d.y)); c = mix(c, vec3(.36, .43, .52), smoothstep(.54, .74, n2) * smoothstep(.62, .42, n) * .55 * smoothstep(0., .12, d.y));
    float b1 = pow(max(sin(t * .55), 0.), 26.), b2 = pow(max(sin(t * .37 + 2.1), 0.), 30.);
    vec3 e = blow(d, vec3(-.3665, .4887, -.7917), .62, 1.3, b1, c); e += blow(d, vec3(.5976, .3984, -.6958), .44, 4.7, b2, c); e += blow(d, vec3(.1960, .4902, .8493), .52, 8.9, b2, c);
    return c + e;
}
