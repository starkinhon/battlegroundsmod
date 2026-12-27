// madeira velha acinzentada: o veio segue cada braço do leque (raio a partir do centro), as rachaduras correm junto. vC = (luz que entra, quina, linha, peso), vF = fina
const vec3 LZ = normalize(vec3(-.45, .80, .62)), LB = normalize(vec3(.80, .15, -.55));
float some(vec3 o) { return gn(o * .55) * .30 + gn(o * 2.1 + 5.) * .18 + .62 - clamp(o.y / 38., 0., 1.) * .30; }
vec4 buda() {
    int m = int(Mat + .5); if (m > 9) m = 4; if (m > 6) m = 6; vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N; float ao = vC.x, qu = vC.y * 2. - 1., fina = vF.x, occ = ao * ao * .65 + ao * .35, sm = 1.; if (Some > 0.) { sm = some(vO) - (Some * 1.15 - .10); if (sm < 0.) discard; }
    vec3 o = vO, g; float f = 1.;                                                          // g = coordenada com o veio em y
    if (m == 4 && o.z > -5.2 || m == 4 && length(o.xy - vec2(0., 9.4)) > 7.5) { vec2 q = o.xy - vec2(0., 9.4); float r = length(q), a = atan(q.x, q.y); g = vec3(a * 11., r * .8, o.z * 1.1); } else if (m == 6) g = vec3(o.x, o.z, o.y) * 2.4; else g = o;
    if (m == 0) f = 1.5;
    float px = length(fwidth(g)) * 5., w = fbm3(g * vec3(.5, .16, .5) * f) * 1.3, an = length(g.xz * f + w + vec2(.7, -.4)) * 3.4 + fbm3(g * vec3(.6, .12, .6)) * 1.1, pa = fwidth(an);
    float anel = smoothstep(.5, 1., sin(an * 6.2832) * .5 + .5) * smoothstep(.9, .25, pa), veio = fbm3(g * vec3(5., .55, 5.) * f) * smoothstep(2.2, .5, px), fib = gn(g * vec3(17., 1.3, 17.) * f) * smoothstep(1.1, .2, px);
    float racha = smoothstep(.065, .0, abs(gn(g * vec3(1.25, .22, 1.25) * f + 21.))) * smoothstep(.0, .32, gn(g * vec3(.6, .3, .6) + 5.)), trav = smoothstep(.045, .0, abs(gn(g * vec3(.55, 1.0, .55) * f + 61.))) * smoothstep(.12, .4, gn(g * .7 + 15.));
    vec3 c1 = vec3(.520, .425, .310), c2 = vec3(.205, .155, .105), c3 = vec3(.800, .700, .540);
    if (m == 1) { c1 = vec3(.430, .345, .245); c2 = vec3(.150, .112, .075); c3 = vec3(.700, .600, .450); }
    if (m == 2) { c1 = vec3(.170, .135, .105); c2 = vec3(.060, .046, .036); c3 = vec3(.360, .300, .230); }
    if (m == 3) { c1 = vec3(.560, .440, .290); c2 = vec3(.220, .155, .090); c3 = vec3(.860, .730, .520); }
    if (m == 5) { c1 = vec3(.600, .490, .330); c2 = vec3(.240, .175, .105); c3 = vec3(.900, .780, .570); }
    if (m == 6) c1 *= .86; if (m == 0) { racha *= .55; trav *= .25; } if (m == 1) { anel *= .35; trav *= .5; }
    float tom = gn(o * .23 + 40.); c1 *= 1. + tom * .22; vec3 b = mix(c1, c2, clamp(anel * .45 + veio * .60 + .08, 0., 1.)); b = mix(b, c3, clamp(max(qu, 0.) * .90 + fib * .15, 0., 1.)); b = mix(b, c2 * .34, max(max(racha, trav * .8) * .78, smoothstep(.50, .05, fina) * .70)); b *= 1. - max(-qu, 0.) * .50;
    b = mix(b, vec3(.250, .275, .160) * (.8 + .5 * gn(o * 5.)), smoothstep(.12, .50, gn(o * .33 + 13.) + N.y * .34 - .12) * (m == 2 ? .15 : .38));   // limo por cima
    float bump = veio * .28 + fib * .12, d1 = clamp(dot(N, LZ) + bump * .35, -1., 1.), sol = smoothstep(-.12, .85, d1), d2 = max(dot(N, LB), 0.), ceu = N.y * .5 + .5; vec3 R = reflect(-V, N); float sp = pow(max(dot(R, LZ), 0.), 14.) * (.5 + veio);
    vec3 luz = vec3(1.10, .99, .84) * sol * (.30 + .70 * occ) + mix(vec3(.25, .22, .19), vec3(.44, .47, .50), ceu) * (.30 + .70 * occ) + vec3(.38, .30, .20) * d2 * (.25 + .75 * occ) * .8; vec3 c = b * luz * 1.42 + vec3(.55, .48, .36) * max(sp, 0.) * .20 * occ;
    c += vec3(.46, .42, .33) * pow(1. - clamp(dot(N, V), 0., 1.), 4.) * .28 * occ;
    c += vec3(.75, .62, .35) * smoothstep(.06, .0, sm) * .6;
    return vec4(c * Claro, A);
}
vec4 contorno() { if (Some > 0. && some(vO) < Some * 1.15 - .06) discard; return vec4(vec3(.050, .036, .024) * Claro, A); }
