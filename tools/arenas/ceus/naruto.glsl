// the day of the Chunin finals: deep clean blue, big painted summer clouds that drift, wooded hills far away
vec3 sky(vec3 d, float t) {
    float h = max(d.y, 0.), az = atan(d.x, -d.z);
    vec3 c = mix(vec3(.80, .92, .96), vec3(.36, .68, .92), smoothstep(.0, .24, h)); c = mix(c, vec3(.10, .40, .80), smoothstep(.18, .85, h));
    vec4 a = puffs(d, 1.15, .56, vec2(t * .0045, 3.), vec2(.7, -.6), vec3(1.), vec3(.66, .79, .92)); c = mix(c, a.rgb, a.a * .95);
    // the tall heads of cloud standing behind the hills
    vec3 o = vec3(cos(az), sin(az), 0.); float e = .055 + .16 * pow(fb(o * 2.1 + vec3(4., t * .0012, 1.)), 1.6) + .030 * vn(o * 9. + 2.) + .012 * vn(o * 26.), k = smoothstep(.004, -.006, h - e);
    float l = vn(vec3(o.xy * 11., h * 38.)) * .6 + vn(vec3(o.xy * 24., h * 80.)) * .4; c = mix(c, mix(vec3(.70, .83, .94), vec3(1.), smoothstep(.30, .62, l * .7 + (h / max(e, .001)) * .35)), k * .92);
    float r1 = .018 + .046 * pow(fb(o * 3.4 + 6.), 1.4) + .003 * vn(o * 60.), r2 = .008 + .034 * pow(fb(o * 5.2 + 1.), 1.4) + .004 * vn(o * 70. + 3.);
    c = mix(c, vec3(.46, .70, .78), smoothstep(.0015, -.0015, h - r1)); c = mix(c, vec3(.30, .56, .50), smoothstep(.0015, -.0015, h - r2));
    return mix(c, vec3(.81, .90, .95), max(exp(-h * 48.) * .55, smoothstep(.003, -.012, d.y)));
}
