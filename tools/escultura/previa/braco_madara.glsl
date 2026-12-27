// chakra azul fundo do Madara. vC = (luz que entra, quina, linha, peso), vF = fina; Alcance = até onde, a partir do ombro, o braço já se formou; Bate = clarão do golpe
const vec3 LZ = normalize(vec3(-.45, .80, .62)), LB = normalize(vec3(.75, .10, -.65));
float longe(vec3 o) { return o.x > 6. ? 3.2 + length(o.xy - vec2(12., 0.)) * .8 : length(o); }
float formado() { return Alcance - longe(vO) + gn(vO * 1.7 + Time * .6) * .55; }
vec4 braco() {
    int m = int(Mat + .5); vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N;
    float ao = vC.x, qu = vC.y * 2. - 1., fina = vF.x, lf = formado(); if (lf < 0.) discard;
    float nv = clamp(dot(N, V), 0., 1.), d1 = dot(N, LZ) * .5 + .5, d2 = max(dot(N, LB), 0.), occ = ao * ao * .55 + ao * .45;
    vec3 R = reflect(-V, N); float sp = pow(max(dot(R, LZ), 0.), 26.), sp2 = pow(max(dot(R, LZ), 0.), 7.), fr = pow(1. - nv, 3.);
    vec3 tq = vO * .95 + vec3(0., Time * .22, Time * .07), tw = vec3(fbm3(tq * .6 + 2.7), fbm3(tq * .6 + 8.1), fbm3(tq * .6 + 5.3)) * 1.35;
    float tn = fbm4(tq + tw), nu = smoothstep(-.16, .32, tn), cl = smoothstep(-.18, -.55, tn), gr = fbm3(vO * 4.1 + tw * .7);
    vec3 A0 = vec3(.008, .018, .120), A1 = vec3(.022, .125, .560), A2 = vec3(.110, .450, 1.02), A3 = vec3(.700, .900, 1.08);
    float x = d1 * .86 + sp2 * .16 + d2 * .10, nuv = .24;
    if (m == 0) { x = x * .88 - .01; sp *= 1.4; }
    else if (m == 3) { x = x * .95 + .04; sp *= .8; }                     // o braço de chakra por baixo da armadura
    else if (m == 9 || m == 8) { x = x * .95 + .17; sp *= 1.2; nuv = .08; }          // friso claro
    else if (m == 10) { x = x * .62 + .18; nuv = .16; sp *= 1.5; }
    x = x * mix(.30, 1., occ) - nu * nuv + cl * .12 + gr * .05 + max(qu, 0.) * .18 - max(-qu, 0.) * .28;
    vec3 c = rampa(x, A0, A1, A2, A3);
    c += vec3(.62, .80, 1.) * sp * .75 * occ + vec3(.12, .38, .95) * fr * (.35 + .65 * occ) * .9 + vec3(.05, .12, .50) * d2 * occ * .5;
    c = mix(c, A0 * .75, smoothstep(.55, .10, fina) * .55);
    float al = mix(.80, 1., clamp(fr * 1.6 + (1. - occ) * .5 + (m == 9 ? .3 : 0.), 0., 1.));
    if (m == 5) { float f2 = pow(1. - nv, 2.), pu = sin(Time * 2.6) * .5 + .5; c = mix(vec3(.16, .52, 1.12), vec3(.85, 1., 1.15), nv * .65 + f2 * .3) * (1.05 + .18 * pu) + sp; al = 1.; }
    if (m == 10) { float k = smoothstep(.35, .95, vC.y), a = fbm3(vec3(vO.x * 3., vO.y * .9 + Time * 1.4, vO.z * 3.)); c = mix(c, vec3(.62, .90, 1.2), k * .75); c += vec3(.10, .35, .95) * smoothstep(.05, .45, a) * .55; al = max(al, .92); }
    c = mix(c, vec3(.75, .95, 1.3), smoothstep(.45, 0., lf) * .9); c += vec3(.35, .55, .85) * Bate * (.25 + .75 * fr);
    return vec4(c, al * A * smoothstep(0., .18, lf));
}
vec4 contorno() { float lf = formado(); if (lf < .15) discard; return vec4(.004, .010, .060, A * .9 * smoothstep(.15, .5, lf)); }
vec4 chama() {
    vec3 N = normalize(vN), V = normalize(vV); float lf = formado() + .3; if (lf < 0.) discard;
    float rim = 1. - abs(dot(N, V)), fl = fbm3(vO * vec3(1.5, .8, 1.5) + vec3(0., -Time * 2.4, 0.)) * .5 + .5, corpo = smoothstep(.30, .95, rim) * smoothstep(.38, .66, fl), q = smoothstep(.60, .80, fl);
    return vec4(mix(vec3(.03, .16, .80), vec3(.45, .80, 1.2), q) * corpo * .60 * A * smoothstep(0., .35, lf), 0.);
}
