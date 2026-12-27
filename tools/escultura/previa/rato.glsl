// Ratos da Makima. O corpo i mora em x = i. Tom, Tom2, Tom3 = a cor do pelo de cada rato, Claro = luz do lugar
const vec3 LZ = normalize(vec3(-.45, .80, .55)), LB = normalize(vec3(.75, .10, -.60));
vec4 rato() {
    int m = int(Mat + .5); vec3 o = vO - vec3(floor(vO.x + .5), 0., 0.), N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N;
    float ao = vC.x, qu = vC.y * 2. - 1., li = vC.z, fina = vF.x, occ = ao * ao * .55 + ao * .45, cp = fwidth(o.x) + fwidth(o.y) + fwidth(o.z), perto = smoothstep(.0070, .0012, cp);
    float fio = gn(o * vec3(230., 190., 62.)) * perto, me = fbm3(o * vec3(52., 44., 20.)); vec3 b, cima = vec3(Tom, Tom2, Tom3); float br = .12, ex = 16.;
    if (m == 1 && li < .5) { m = 0; li = .7; }
    if (m == 0) { b = mix(cima * 1.55 + vec3(.085, .078, .070), cima, smoothstep(.25, .75, li + me * .25)); b *= mix(1., .58, smoothstep(.55, 1., li) * smoothstep(-.1, .5, me)); b *= 1. + fio * .50 + me * .32; }
    else if (m == 1) { b = vec3(.66, .385, .365) * (1. + me * .20); b = mix(b, vec3(.50, .26, .25), smoothstep(.5, .1, fina) * .6); if (o.z < -.16) b = mix(b, b * vec3(.70, .66, .66), .35 + .35 * smoothstep(-.3, .6, sin(o.z * 420.)) * perto); br = .22; }
    else if (m == 2) { b = vec3(.012, .006, .006); br = 1.3; ex = 70.; }
    else { b = vec3(.80, .72, .52); br = .3; }
    vec3 Nb = m == 0 ? normalize(N + vec3(fio, me * .6, -fio) * .34) : N; float d = smoothstep(-.20, .85, dot(Nb, LZ)), nv = clamp(dot(N, V), 0., 1.), sp = pow(max(dot(reflect(-V, Nb), LZ), 0.), ex);
    vec3 l = vec3(1.10, 1.02, .92) * d * (.30 + .70 * occ) + mix(vec3(.15, .13, .12), vec3(.32, .36, .42), N.y * .5 + .5) * occ + vec3(.32, .28, .26) * max(dot(Nb, LB), 0.) * occ * .5;
    vec3 c = b * l * 1.15 + vec3(1., .95, .88) * sp * br * occ + (m == 1 ? vec3(.40, .10, .08) * pow(1. - nv, 2.) * .35 * occ : (b + .06) * pow(1. - nv, 3.) * .6 * occ);
    c *= mix(.6, 1., smoothstep(.02, .3, fina + .2)); return vec4(c * Claro, 1.);
}
vec4 contorno() { return vec4(vec3(.022, .014, .012) * Claro, 1.); }
