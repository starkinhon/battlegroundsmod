// Kirin: o dragão é raio puro. Op = quanto aparece, Sem = semente (muda a cada batida do raio)
const vec3 LZ = normalize(vec3(-.35, .85, .45));
float risco(vec3 p, float e) { float a = gn(p), b = gn(p * 1.9 + 7.3); return smoothstep(e, 0., abs(a + b * .45)); }
// telhas do corpo em (volta, comprimento): devolve (sulco 0..1, altura 0..1, barriga); K = fileiras por unidade
vec3 escama() {
    float a = atan(vO.x, vO.y), e = vO.z / .235, f0 = floor(e), h = 0., b = smoothstep(2.00, 2.18, abs(a)), r = length(vO.xy), dorso = smoothstep(.34, .20, abs(a));
    for (int k = 0; k < 2; k++) { float f = f0 + float(k), u = a / 6.2831853 * 14. + .5 * mod(f, 2.); u = abs(u - floor(u + .5)) * 2.; float v = (e - f + 1.) * .5; h = max(h, (1.30 - length(vec2(u * 1.02, (1. - v) * 1.25))) * (.45 + .55 * (1. - v)) * step(0., 1.30 - length(vec2(u * 1.02, (1. - v) * 1.25)) - .22)); }
    float pl = abs(fract(vO.z / .26) - .5) * 2., t = mix(h / .62, 1. - .85 * smoothstep(.72, .98, pl), b); float lon = smoothstep(.012, .004, fwidth(e) * .1);
    return vec3(mix(smoothstep(.62, .30, h) * (1. - b) + b * smoothstep(.80, .98, pl), .25, 1. - lon) * (1. - dorso * .8), clamp(t, 0., 1.), b);
}
vec4 raio() {
    int m = int(Mat + .5); vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N;
    float ao = vC.x, qu = vC.y * 2. - 1., fina = vF.x, nv = clamp(dot(N, V), 0., 1.), occ = ao * ao * .5 + ao * .5, fr = pow(1. - nv, 2.4), t = floor(Time * 14.);
    vec3 q = vec3(vO.xy * 1.35, vO.z * .60 + Time * 4.) + Sem; float n = fbm4(q + fbm3(q * .8) * 1.2);
    vec3 r1 = vec3(vO.xy * 1.6, vO.z * .85 + Time * 5.) + vec3(t * .37, t * .11, 0.); float ra = max(risco(r1, .055), risco(r1 * 1.8 + 4., .045) * .8);
    float d = dot(N, LZ) * .5 + .5, x = d * .70 + n * .38 + .10; x = x * mix(.35, 1., occ) + max(qu, 0.) * .40 - max(-qu, 0.) * .30 + (m == 6 || m == 2 ? .16 : 0.);
    vec3 c = rampa(x, vec3(.010, .030, .165), vec3(.030, .190, .720), vec3(.240, .650, 1.), vec3(.870, .970, 1.));
    c = mix(c, vec3(.004, .012, .095), smoothstep(.50, .08, fina) * .75);
    if (m == 1) { vec3 es = escama(); c = mix(c, vec3(.006, .022, .150), es.x * .62); c += vec3(.12, .40, .80) * smoothstep(.55, .95, es.y) * .35 * (1. - es.z); }
    c += vec3(.75, .93, 1.15) * ra * (.55 + .7 * occ) + vec3(.22, .62, 1.15) * fr * .85;
    if (m == 3) c = mix(vec3(.35, .60, 1.), vec3(1.25), smoothstep(.1, .6, d * occ + .15));
    if (m == 4) c = mix(vec3(.02, .06, .30), vec3(.55, .85, 1.25), smoothstep(.0, .45, n + .1) * .8);
    if (m == 5) c = mix(vec3(.9, .95, 1.2), vec3(1.8), smoothstep(.3, .9, nv));
    float pisca = .88 + .22 * fract(sin(t * 12.9898 + Sem) * 43758.5453), rabo = smoothstep(-13.2, -10.2, vO.z + n * 2.4), al = mix(.90, 1., clamp(ra + fr + (m == 3 || m == 5 ? 1. : 0.), 0., 1.)) * rabo;
    return vec4(c * pisca, al * Op * A);
}
vec4 contorno() { if (Mat > .5 && Mat < 1.5 && abs(vC.w - .5) > .475) discard; float n = fbm3(vec3(vO.xy * 1.35, vO.z * .6 + Time * 4.)); return vec4(.010, .045, .260, Op * A * .85 * smoothstep(-12.6, -9.8, vO.z + n * 2.4)); }
vec4 descarga() {   // casca de eletricidade em volta: fios que pulam, mais o halo da beirada
    vec3 N = normalize(vN), V = normalize(vV); float t = floor(Time * 18.), rim = 1. - abs(dot(N, V)); vec3 p = vec3(vO.xy * 1.15, vO.z * .7 + Time * 6.) + vec3(t * .61, -t * .23, t * .17); float f = max(risco(p, .040), risco(p * 1.7 + 2., .030)), h = smoothstep(.35, 1., rim);
    return vec4((vec3(.62, .88, 1.2) * f * (.4 + rim) + vec3(.05, .26, .80) * h * .55) * Op * A * smoothstep(-13.2, -10.5, vO.z), 0.);
}
