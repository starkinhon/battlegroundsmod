// os oito ninken: o cão sai de onde a peça mora (x = 3 * i). vC = (luz que entra, quina, linha = máscara da cor de cima, peso), vF = fina
const vec3 LZ = normalize(vec3(-.45, .80, .62)), LB = normalize(vec3(.80, .15, -.55));
void cores(int i, out vec3 a, out vec3 b, out vec3 c) {   // de cima, de baixo, orelha/crista
    a = vec3(.66, .46, .27); b = vec3(.90, .85, .76); c = vec3(.30, .17, .09);
    if (i == 0) { a = vec3(.60, .40, .22); b = vec3(.24, .135, .075); c = vec3(.22, .12, .07); }
    if (i == 1) { a = vec3(.060, .056, .064); b = vec3(.30, .26, .25); }
    if (i == 2) { a = vec3(.60, .42, .26); b = vec3(.92, .89, .83); }
    if (i == 3) { a = vec3(.56, .58, .62); b = vec3(.94, .94, .92); c = vec3(.035, .035, .045); }
    if (i == 4) { a = vec3(.76, .56, .34); b = vec3(.30, .175, .095); c = vec3(.34, .195, .105); }
    if (i == 5) { a = vec3(.70, .50, .30); b = vec3(.93, .89, .81); }
    if (i == 6) { a = vec3(.52, .235, .105); b = vec3(.93, .90, .84); }
    if (i == 7) { a = vec3(.72, .52, .31); b = vec3(.93, .89, .81); c = vec3(.24, .135, .075); }
}
vec4 cao() {
    int m = int(Mat + .5), i = int(vO.x / 3. + .5); vec3 o = vO - vec3(3. * float(i), 0., 0.), N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N;
    float ao = vC.x, qu = vC.y * 2. - 1., li = vC.z, fina = vF.x, occ = ao * ao * .6 + ao * .4, k = i == 1 ? 2. : i == 0 ? .75 : 1.;
    vec3 q = o / k; float px = fwidth(q.y) + fwidth(q.z), longe = smoothstep(.02, .004, px), fio = gn(q * vec3(75., 42., 22.)) * longe, mecha = fbm3(q * vec3(24., 15., 9.));
    vec3 A, B, C; cores(i, A, B, C); vec3 b; float br = .10, ex = 18.;
    if (m == 0 || m == 11) { b = m == 11 ? C : mix(B, A, smoothstep(.30, .70, li + fio * .22 + mecha * .20)); b *= 1. + fio * .34 + mecha * .30; b = mix(b, b * 1.35 + .02, max(qu, 0.) * .5); b *= 1. - max(-qu, 0.) * .45; }
    else if (m == 1) { b = vec3(.095, .160, .370) * (1. + gn(o * vec3(240., 240., 90.)) * .14 * longe + mecha * .14); br = .05; }
    else if (m == 2) { b = mix(vec3(.30, .32, .36), vec3(.78, .81, .86), smoothstep(.2, .9, dot(reflect(-V, N), LZ) * .5 + .5)); b *= 1. - smoothstep(.55, .1, fina) * .7; br = .9; ex = 40.; }
    else if (m == 3) b = vec3(.040, .060, .165) * (1. + mecha * .3);
    else if (m == 4) { b = vec3(.022, .020, .024); br = .55; ex = 50.; }
    else if (m == 5) { b = mix(vec3(.012, .010, .012), i == 2 || i == 1 || i == 0 ? vec3(.055, .030, .018) : vec3(.94, .93, .90), li); br = 1.1; ex = 90.; }
    else if (m == 6) { b = vec3(.86, .82, .72) * (1. + mecha * .16); br = .04; }
    else if (m == 7) { b = vec3(.80, .30, .32); br = .5; ex = 30.; }
    else if (m == 8) { b = vec3(.95, .92, .82); br = .4; }
    else if (m == 9) { b = vec3(.93, .92, .88); br = .04; }
    else { b = vec3(.012, .014, .020); br = 1.3; ex = 120.; }
    vec3 Nb = m == 0 || m == 11 ? normalize(N + vec3(fio, mecha * .5, -fio) * .28) : N; float d1 = dot(Nb, LZ), sol = smoothstep(-.18, .80, d1), d2 = max(dot(Nb, LB), 0.), ceu = N.y * .5 + .5, nv = clamp(dot(N, V), 0., 1.), sp = pow(max(dot(reflect(-V, Nb), LZ), 0.), ex);
    vec3 luz = vec3(1.12, 1.03, .92) * sol * (.35 + .65 * occ) + mix(vec3(.17, .15, .14), vec3(.36, .41, .48), ceu) * occ + vec3(.34, .30, .26) * d2 * occ * .5;
    vec3 c = b * luz * 1.12 + vec3(1., .97, .90) * sp * br * occ; if (m == 0 || m == 11) c += (b + .10) * pow(1. - nv, 3.) * .55 * occ * ceu;
    if (m == 4 || m == 5 || m == 10) c += vec3(.30, .36, .44) * pow(1. - nv, 3.) * .5;
    c *= mix(.55, 1., smoothstep(.02, .30, fina + (m == 0 ? .25 : 0.)));
    return vec4(c * Claro, Op);
}
vec4 contorno() { return vec4(vec3(.030, .020, .016) * Claro, Op); }
