// the roof of Onigashima: a black storm that turns over the island, Kaido's flame clouds round it, thunder inside
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z), r = length(d.xz) / (h + .16), tw = az + .9 / (.35 + r) + t * .018;
    vec3 c = mix(vec3(.070, .085, .165), vec3(.016, .020, .055), smoothstep(0., .5, h));
    // the wheel of cloud
    vec3 q = vec3(cos(tw) * r * .62, sin(tw) * r * .62, t * .012); float n = fb(q * 1.25), n2 = fb(q * vec3(3.1, 3.1, 1.) + n * 2.), l = clamp((n2 - n) * 2.6 + .56, 0., 1.);
    vec3 cl = mix(vec3(.030, .035, .078), vec3(.235, .260, .420), smoothstep(.22, 1.12, l)); c = mix(c, cl, smoothstep(.22, .42, n + n2 * .25) * smoothstep(-.01, .07, d.y));
    // lightning: a sheet inside the cloud, and now and then the bolt itself
    for (int i = 0; i < 3; i++) {
        float F = float(i), T = t * (.23 + .07 * F) + F * 3.7, k = floor(T), u = fract(T), on = step(.45, h31(vec3(k, F, 1.))), fl = on * (exp(-u * 26.) + .7 * exp(-abs(u - .13) * 60.)); if (fl < .004) continue;
        float a0 = (h31(vec3(k, F, 2.)) - .5) * 6.28, da = mod(az - a0 + 3.14159, 6.28318) - 3.14159; c += vec3(.36, .40, .78) * fl * exp(-da * da * 2.2) * (.25 + 1.5 * smoothstep(.30, .85, l)) * smoothstep(1., .1, h) * .8;
        float x = da * (1. - h * .4) + (vn(vec3(h * 9., k, F)) - .5) * .22 + (vn(vec3(h * 34., k, F + 4.)) - .5) * .06 + (vn(vec3(h * 90., k, 2.)) - .5) * .018, top = .52, w = .0035 * (1.3 - h);
        float b = smoothstep(w * 1.7, w * .4, abs(x)) + .35 * exp(-abs(x) * 55.); x = da + h * .45 - .12 + (vn(vec3(h * 21., k, F + 8.)) - .5) * .15; b += (smoothstep(w, w * .2, abs(x)) * .7) * step(h, .27); c += vec3(.80, .84, 1.) * b * fl * smoothstep(top, top - .06, h) * step(0., d.y);
    }
    // the flame clouds Kaido carries the island with: three ribbons that burn violet, curling at the upper edge
    for (int i = 0; i < 3; i++) {
        float F = float(i), y0 = .105 + .115 * F + .035 * sin(az * 2. + F * 2.1 + t * .05), a = az + t * (.020 + .006 * F) * (i == 1 ? -1. : 1.), y = (d.y - y0) / (.026 - .004 * F);
        // a ribbon is a thin thing: as soon as it is known not to reach here, on to the next
        float lick = max(y, 0.) * .34 + max(-y, 0.) * .85; if (lick > 2.25) continue;
        float cut = smoothstep(.36, .50, vn(vec3(cos(a) * 2.2, sin(a) * 2.2, F * 9.))); lick += (1. - cut) * 1.6; if (lick > 2.25) continue;
        float body = fb(vec3(cos(a) * 6., sin(a) * 6., F * 5. + t * .05)); if (1.51 + .75 * body < lick) continue;
        float w = fb(vec3(cos(a) * 15., sin(a) * 15., y * .45 - t * .5 + F)), e = .35 + .75 * body + (w - .5) * 1.7 - lick; if (e < -.35) continue;
        c += vec3(.30, .13, .62) * smoothstep(-.35, .5, e) * .30 * smoothstep(-.03, .04, d.y); c = mix(c, mix(vec3(.36, .17, .74), vec3(.86, .70, 1.), smoothstep(.20, .62, e)), smoothstep(.06, .20, e) * .92 * smoothstep(-.03, .02, d.y));
    }
    return c;
}
