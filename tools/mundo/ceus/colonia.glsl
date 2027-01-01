// The colony under the barrier: a bruised sky, the veil's black seams crawling over it
vec3 sky(vec3 d, float t) {
    float y = max(d.y, 0.); vec3 c = mix(vec3(.62, .52, .58), vec3(.32, .28, .42), smoothstep(.0, .36, y)); c = mix(c, vec3(.12, .10, .21), smoothstep(.3, .95, y)); vec2 p = d.xz / (y + .28); float n = fb(vec3(p * 1.3 + t * .006, t * .008)), v = fb(vec3(p * 1.9 - t * .005, 6.));
    c = mix(c, vec3(.42, .36, .46), smoothstep(.44, .64, n) * .6); float r = abs(v - .5); c = mix(c, vec3(.05, .03, .09), smoothstep(.026, .008, r) * .75 * smoothstep(.04, .22, y)); c += vec3(.46, .16, .40) * smoothstep(.07, .02, r) * .26 * smoothstep(.04, .22, y);
    c += vec3(.40, .26, .16) * pow(max(dot(d, normalize(vec3(.72, .16, .67))), 0.), 7.) * .8; return mix(c, vec3(.50, .43, .50), smoothstep(.14, .0, d.y) * .85);
}
