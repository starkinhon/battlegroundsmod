// Shibuya as the lights come on: violet above, rose and orange behind the towers
vec3 sky(vec3 d, float t) {
    const vec3 SOL = vec3(-.8138, .0872, -.5746); float y = max(d.y, 0.), s = max(dot(d, SOL), 0.); vec3 c = mix(vec3(.98, .62, .44), vec3(.82, .46, .56), smoothstep(.02, .20, y)); c = mix(c, vec3(.36, .30, .58), smoothstep(.14, .48, y)); c = mix(c, vec3(.11, .13, .34), smoothstep(.42, 1., y));
    c += vec3(.60, .26, .08) * pow(s, 6.) * .7; vec4 p = puffs(vec3(d.x * .5, d.y, d.z * .8), .95, .55, vec2(t * .005, 2.), SOL.xz, vec3(1., .66, .50), vec3(.44, .32, .54)); c = mix(c, p.rgb, p.a * .85 * smoothstep(.05, .18, d.y));
    vec3 q = floor(d * 190.); c += vec3(.9, .9, 1.) * step(.9975, fract(sin(dot(q, vec3(12.98, 78.23, 37.7))) * 43758.5)) * smoothstep(.45, .8, y) * .7; c = mix(c, vec3(1., .86, .62), smoothstep(.9945, .9962, s));
    return mix(c, vec3(.84, .62, .62), smoothstep(.08, .0, d.y) * .8);
}
