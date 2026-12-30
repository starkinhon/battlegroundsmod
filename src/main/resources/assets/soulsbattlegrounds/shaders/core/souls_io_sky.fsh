#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Space seen from Io: Jupiter over the peak with its bands of cloud streaming past each other and the Great Red Spot
// turning, two small moons and the stars. What stands between the marks is the web preview's too (tools/arenas/previa.py).
uniform float Time;
uniform vec4 Veil;
uniform vec2 Sneeze;
in vec3 vD;
out vec4 fragColor;
//<io>
float h31(vec3 p) { p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.x + p.y) * p.z); }
float vn(vec3 p) {
    vec3 i = floor(p), f = fract(p); f = f * f * (3. - 2. * f);
    return mix(mix(mix(h31(i), h31(i + vec3(1, 0, 0)), f.x), mix(h31(i + vec3(0, 1, 0)), h31(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(h31(i + vec3(0, 0, 1)), h31(i + vec3(1, 0, 1)), f.x), mix(h31(i + vec3(0, 1, 1)), h31(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}
float fb(vec3 p) { float s = 0., a = .5; for (int i = 0; i < 5; i++) { s += a * vn(p); p = p * 2.03 + 7.1; a *= .5; } return s; }
vec3 turnY(vec3 p, float a) { float c = cos(a), s = sin(a); return vec3(c * p.x + s * p.z, p.y, c * p.z - s * p.x); }
// the colour of the clouds by height on the globe: pale zones and rusty belts
vec3 belts(float y) {
    const vec3 cream = vec3(.93, .86, .74), sand = vec3(.84, .69, .52), rust = vec3(.66, .38, .22), dark = vec3(.43, .24, .16), grey = vec3(.60, .54, .50);
    vec3 c = mix(grey, sand, smoothstep(-.92, -.62, y));
    c = mix(c, dark, smoothstep(-.60, -.55, y) * (1. - smoothstep(-.47, -.42, y)) * .75);
    c = mix(c, cream, smoothstep(-.45, -.40, y) * (1. - smoothstep(-.30, -.27, y)));
    c = mix(c, rust, smoothstep(-.29, -.25, y) * (1. - smoothstep(-.10, -.05, y)));
    c = mix(c, dark, smoothstep(-.17, -.14, y) * (1. - smoothstep(-.11, -.09, y)) * .7);
    c = mix(c, cream, smoothstep(-.08, -.03, y) * (1. - smoothstep(.08, .12, y)));
    c = mix(c, rust * 1.06, smoothstep(.09, .14, y) * (1. - smoothstep(.27, .31, y)));
    c = mix(c, dark, smoothstep(.13, .15, y) * (1. - smoothstep(.18, .21, y)) * .6);
    c = mix(c, cream * .97, smoothstep(.29, .34, y) * (1. - smoothstep(.42, .46, y)));
    c = mix(c, rust * .95, smoothstep(.45, .48, y) * (1. - smoothstep(.52, .56, y)) * .7);
    return mix(c, grey * .8, smoothstep(.62, .95, y));
}
// one state of the clouds; ph says how far each belt has slipped past the next
vec3 clouds(vec3 p, float ph, out float relief) {
    float run = sin(p.y * 21.) * .5 + sin(p.y * 47. + 1.3) * .3, lon = atan(p.x, p.z);
    // the Great Red Spot, on the southern belt, a little to the right of the middle
    vec2 g = vec2((lon + .10) * cos(asin(clamp(p.y, -1., 1.))) / .30, (p.y + .27) / .135); float e = length(g), in1 = 1. - smoothstep(.92, 1.12, e);
    float part = exp(-max(e - 1., 0.) * 2.2) * (1. - in1);
    vec3 q = turnY(p, run * ph * (1. - part * .8));
    float w = fb(vec3(q.x * 5., q.y * 22., q.z * 5.)) - .5, w2 = fb(vec3(q.x * 13., q.y * 34., q.z * 13.) + w * 3.) - .5;
    float y = p.y + sign(g.y) * part * .055 + w * .055 + w2 * .035 * (1. + part * 1.5);
    vec3 c = belts(y); relief = w * .9 + w2 * .8;
    c *= 1. + relief * .42; c = mix(c, vec3(.97, .92, .84), smoothstep(.12, .34, w2) * .45);
    float a = atan(g.y, g.x) + ph * 2.4 * (1.25 - min(e, 1.)), s = fb(vec3(cos(a) * e * 2.6, sin(a) * e * 2.6, e * 3.2 + 4.)) - .5;
    float arms = sin(e * 15. - a * 2. + s * 7.);
    vec3 red = mix(vec3(.62, .17, .09), vec3(.86, .40, .22), .5 + .5 * arms) * (1. + s * .7); red = mix(red, vec3(.52, .12, .07), 1. - smoothstep(.0, .45, e));
    c = mix(c, vec3(.95, .87, .75), smoothstep(1.42, 1.12, e) * smoothstep(.95, 1.1, e) * .7);
    return mix(c, red, in1);
}
vec3 ball(vec3 d, vec3 c, float rad, vec3 sun, vec3 a, vec3 b, float k, vec3 back) {
    float m = dot(d, c), q = m * m - 1. + rad * rad; if (m < 0. || q < 0.) return back;
    vec3 n = (d * (m - sqrt(q)) - c) / rad; float l = smoothstep(-.1, .9, dot(n, sun));
    return mix(back, mix(a, b, smoothstep(.35, .65, fb(n * k))) * (.04 + l), smoothstep(0., rad * rad * .06, q));
}
// the Serious Sneeze as in the manga (chapter 168): the gas of the right side blown out into space in torn sheets, the dark
// core bare in the middle, and the edge of the wound standing up in white and brown spikes over what is left. s: time since it
// arrived, and how far it has opened, 0 to 1
float torn(float a, float n, float k) {
    float x = a * n + k * 3.7, c = floor(x), f = fract(x), h = h31(vec3(c, k, 1.)), p = .25 + .5 * h31(vec3(c, k, 2.)), s = f < p ? f / p : (1. - f) / (1. - p);
    return h * s * s;
}
float teeth(float a, float k) { return max(torn(a, 5., k), max(torn(a, 11., k + 9.) * .72, torn(a, 27., k + 17.) * .42)); }
// back to front would paint five rows for every point: this goes from the nearest on, and stops where nothing shows behind
vec4 sneeze(vec3 d, vec2 s) {
    const vec3 K = vec3(.1296, .4040, -.9055); float m = dot(d, K); if (m < .25 || s.y < .004) return vec4(0.);
    vec3 e1 = normalize(cross(K, vec3(0, 1, 0))), e2 = cross(e1, K); vec2 p = vec2(dot(d, e1), dot(d, e2)) / m; p = mat2(.985, -.174, .174, .985) * p;
    float open = s.y * (1. + .035 * log(1. + s.x)); p /= open; float r = length(p), a = atan(p.y, p.x), px = .0016 / open, run = s.x * .010; if (r > 1.9) return vec4(0.);
    vec3 c = vec3(0.); float left = 1.;
    // the near edge of the wound, five torn rows over one another: the white one stands on the rim, the dark ones reach far over the planet
    vec2 q = vec2((p.x - .065) / .215, p.y / .335); float e = length(q), b = atan(q.y, q.x), f = smoothstep(.98, 2.25, abs(b - .05));
    b += (vn(vec3(cos(b) * 5., sin(b) * 5., 3.)) - .5) * .15;
    if (f > 0. && e > .85 && e < 3.6) {
        float rim = smoothstep(-.012, .012, e - 1. + .10 * teeth(b, 40.) * f) * smoothstep(0., .02, f);
        for (int i = 4; i >= 0; i--) {
            float k = float(i), big = .45 + 1.05 * vn(vec3(cos(b) * 3.4, sin(b) * 3.4, k * 2.3)), edge = 1. + f * ((.84 - k * .175) * (.62 + .40 * big) + (1.02 - k * .10) * big * teeth(b, 20. + k * 5.));
            float t = smoothstep(px * 4., -px * 4., e - edge) * rim * left; if (t < .004) continue;
            vec3 u = i == 0 ? vec3(.24, .15, .085) : i == 1 ? vec3(.47, .32, .18) : i == 2 ? vec3(.70, .54, .36) : i == 3 ? vec3(.84, .77, .67) : vec3(.98, .97, .94);
            float st = fb(vec3(cos(b) * (17. + k * 5.), sin(b) * (17. + k * 5.), e * 2.6 - run * 4. + k * 7.)), sh = smoothstep(0., .34, edge - e), st2 = fb(vec3(cos(b) * 52., sin(b) * 52., e * 4. - run * 6. + k * 5.));
            u *= .34 + .62 * st + .46 * st2 + .24 * (1. - sh); if (i > 2) u = mix(u, vec3(.60, .47, .33) * (.6 + .7 * st2), smoothstep(.50, .36, st2) * .75);
            c += mix(u, u * vec3(.62, .60, .66), smoothstep(.52, .36, st) * .6) * t; left -= t; if (left < .01) return vec4(c, 1.);
        }
    }
    // the core: black and polished, a rim of heat round it
    float t = smoothstep(px, -px, r - .2) * left;
    if (t > .004) {
        float z = sqrt(max(1. - (r / .2) * (r / .2), 0.)); vec3 n = vec3(p / .2, z), o = mix(vec3(.10, .052, .032), vec3(.030, .028, .032), smoothstep(-.5, .4, n.y));
        o += vec3(.40, .42, .46) * pow(max(dot(n, normalize(vec3(-.05, .42, .9))), 0.), 14.) * (.45 + .5 * vn(vec3(p * vec2(120., 28.), 2.))); o += vec3(.62, .25, .11) * pow(1. - z, 3.) * (.55 + .45 * n.x);
        c += o * t; left -= t; if (left < .01) return vec4(c, 1.);
    }
    // the sheets of gas blown away behind it: rust by the core, then slate, ash and sand, ending in long points in space
    float side = smoothstep(2.35, 1.35, abs(a + .12)), reach = (.40 + .30 * side) + (.10 + .40 * side) * teeth(a, 3.);
    t = max(smoothstep(px, -px, r - reach) * smoothstep(3.0, 2.2, abs(a + .12)), smoothstep(1.10, .94, length(vec2((p.x - .06) / .235, p.y / .345)))) * left;
    if (t > .004) {
        float w = fb(vec3(cos(a) * 9., sin(a) * 9., r * 3.2 - run * 3.)), w2 = fb(vec3(cos(a) * 34., sin(a) * 34., r * 5. - run * 5.)), x = clamp((r - .20) / (.62 + .12 * side), 0., 1.2) + (w - .5) * .75;
        vec3 g = mix(vec3(.40, .19, .09), vec3(.21, .11, .07), smoothstep(.0, .20, x)); g = mix(g, vec3(.165, .165, .205), smoothstep(.18, .40, x)); g = mix(g, vec3(.45, .41, .37), smoothstep(.38, .64, x)); g = mix(g, vec3(.80, .66, .46), smoothstep(.62, .92, x));
        g *= .52 + .98 * w2; g = mix(g, vec3(.88, .80, .68), smoothstep(.62, .80, w2) * smoothstep(.3, .8, x) * .7);
        g += vec3(.95, .42, .18) * exp(-max(r - .195, 0.) * 30.) * .32; c += g * t; left -= t;
    }
    return vec4(c, 1. - left);
}
vec3 io(vec3 d, float t, vec2 s) {
    const vec3 J = vec3(-.0, .3420, -.9397), SUN = vec3(-.5640, .4615, .6849); const float R = .53;
    float m = dot(d, J), q = m * m - 1. + R * R, disc = m > 0. ? smoothstep(0., .006, q) : 0.; vec4 w = sneeze(d, s); vec3 c = vec3(0.);
    if (w.a < .995 && disc < 1.) {
        c = mix(vec3(.030, .026, .045), vec3(.012, .013, .030), clamp(d.y * 1.5, 0., 1.));
        // a faint band of the galaxy and the stars, some bright, some coloured
        float mw = exp(-pow(dot(d, normalize(vec3(.62, .55, .35))) * 3.4, 2.)); if (mw > .02) c += vec3(.075, .060, .085) * mw * (.35 + fb(d * 6.)) * fb(d * 3. + 9.) * 1.6;
        for (int i = 0; i < 2; i++) {
            vec3 q = d * (i == 0 ? 95. : 190.), k = floor(q); float r = h31(k + float(i) * 31.);
            if (r > (i == 0 ? .9940 : .984 - mw * .012)) {
                vec3 o = vec3(h31(k + 3.1), h31(k + 5.7), h31(k + 9.2)) * .5 + .25; float s = smoothstep(i == 0 ? .21 : .26, .02, length(fract(q) - o));
                c += s * mix(vec3(.72, .82, 1.), vec3(1., .86, .68), h31(k + 1.7)) * (i == 0 ? 1.35 : .85) * (.86 + .14 * sin(t * 1.7 + r * 9e3));
            }
        }
        float off = acos(clamp(m, -1., 1.)) - asin(R);
        c *= smoothstep(-.02, .10, off) * .35 + .65;
        c += vec3(.95, .55, .32) * exp(-max(off, 0.) * 24.) * .30 + vec3(.55, .34, .26) * exp(-max(off, 0.) * 6.) * .09;
    }
    if (w.a < .995 && disc > 0.) {
        vec3 n = (d * (m - sqrt(q)) - J) / R, X = vec3(1, 0, 0), Y = normalize(cross(X, -J)); Y *= sign(Y.y);
        vec3 p = vec3(dot(n, X), dot(n, Y), dot(n, -J)); float ti = .16; p.xy = mat2(cos(ti), -sin(ti), sin(ti), cos(ti)) * -p.xy;   // seen with the south up, the Spot over the peak
        // the belts slip for ever: two states a half turn apart, each one fading out before it starts over
        float f = t / 90., f1 = fract(f), f2 = fract(f + .5), r1, r2; vec3 a = clouds(p, (f1 - .5) * .9, r1), b = clouds(p, (f2 - .5) * .9, r2);
        float k = abs(f1 - .5) * 2.; k = k * k * (3. - 2. * k); vec3 j = mix(a, b, k);
        float l = dot(n, SUN), z = p.z, lit = smoothstep(-.18, .75, l + mix(r1, r2, k) * .10);
        j = j * (lit * 1.06 + .015) * (.42 + .58 * pow(max(z, 0.), .42)); j = mix(j, vec3(.98, .72, .52) * lit, pow(1. - max(z, 0.), 4.) * .35);
        c = mix(c, j, disc);
    }
    c = c * (1. - w.a) + w.rgb;
    // the blow itself: a white star that is gone at once
    if (s.y > 0.) c += vec3(1., .97, .9) * exp(-s.x * 5.) * exp(-(1. - dot(d, vec3(.1296, .4040, -.9055))) * 120.) * 1.6;
    c = ball(d, normalize(vec3(.74, .62, -.62)), .034, SUN, vec3(.86, .84, .80), vec3(.60, .47, .38), 5., c);
    return ball(d, normalize(vec3(-.80, .42, -.50)), .020, SUN, vec3(.55, .50, .46), vec3(.80, .77, .72), 7., c);
}
//</io>
void main() {
    fragColor = vec4(mix(io(normalize(vD), Time, Sneeze), Veil.rgb, Veil.a), 1.0);
}
