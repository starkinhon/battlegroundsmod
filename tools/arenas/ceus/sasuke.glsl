// the storm Sasuke called for Kirin: one slow whirl of dark cloud over the ruin, its eye pale, lightning crawling inside
float bolt(vec2 p, float seed, float t) {
    float b = 0., k = floor(t), a = h31(vec3(k, seed, 1.)) * 6.2832, on = step(.45, h31(vec3(k, seed, 5.))), f = fract(t); if (on < .5) return 0.;
    vec2 u = vec2(cos(a), sin(a)); float x = dot(p, u), y = dot(p, vec2(-u.y, u.x)); if (x < .15) return 0.;
    float w = (vn(vec3(x * 3.2, k, seed)) - .5) * .9 + (vn(vec3(x * 11., k, seed + 3.)) - .5) * .26 + (vn(vec3(x * 34., k, seed + 6.)) - .5) * .08, w2 = w + (x - .8) * .55 * step(.8, x) + (vn(vec3(x * 14., k, seed + 9.)) - .5) * .2;
    b = .010 / (abs(y - w) + .006) + step(.8, x) * .005 / (abs(y - w2) + .006); return min(b, 1.6) * exp(-f * 7.) * (.6 + .4 * step(.5, fract(f * 9.))) * smoothstep(4.5, 2., x);
}
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.60, .76, .86), vec3(.26, .37, .54), smoothstep(.0, .20, h));
    vec2 p = d.xz / (h + .12); float r = length(p), a = atan(p.y, p.x) + 1.9 * log(r + .35) - t * .012;
    vec3 q = vec3(cos(a) * 1.5, sin(a) * 1.5, r * .42 - t * .006); float n = fb(q * 1.25 + 3.), m = fb(vec3(cos(a) * 4., sin(a) * 4., r * 1.3) + 9.), v = n * .68 + m * .40;
    vec3 s = mix(vec3(.075, .095, .175), vec3(.33, .41, .58), smoothstep(.34, .70, v)); s = mix(s, vec3(.52, .62, .78), smoothstep(.62, .80, v) * .7);
    s = mix(vec3(.80, .88, 1.), s, smoothstep(.02, .62, r + (n - .5) * .5));                      // the eye
    c = mix(c, s, smoothstep(.04, .24, h));
    float z = bolt(p, 1., t * .31) + bolt(p, 2., t * .23 + .4) + bolt(p * .8, 3., t * .17 + .7); c += vec3(.55, .82, 1.) * z * smoothstep(.05, .2, h);
    float gl = exp(-fract(t * .31) * 6.) * step(.45, h31(vec3(floor(t * .31), 1., 5.))); c += vec3(.10, .15, .24) * gl * smoothstep(.0, .3, h);
    vec3 o = vec3(cos(az), sin(az), 0.); float r1 = .012 + .050 * pow(fb(o * 3.2 + 8.), 1.4) + .005 * vn(o * 40.); c = mix(c, vec3(.17, .25, .34), smoothstep(.0015, -.0015, h - r1));
    return mix(c, vec3(.30, .41, .52), max(exp(-h * 40.) * .7, smoothstep(.003, -.012, d.y)));
}
