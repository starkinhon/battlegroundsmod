#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GERADO por tools/escultura/porta.py a partir de previa/comum.glsl + previa/santuario.glsl: mudar lá, não aqui.
uniform float Mat;
uniform float Pass;
uniform float GlowPass;
uniform float Time;
uniform float A;
uniform vec3 LuzDir;
uniform vec3 Chave;
uniform vec3 Cima;
uniform vec3 Baixo;
uniform vec3 Rim;
uniform vec3 RimDir;
uniform vec4 Plano;
uniform float Lampada;
uniform float Claro;
uniform float Tinta;

in vec3 vN;
in vec3 vV;
in vec3 vO;
in vec4 vC;
in vec2 vF;

out vec4 fragColor;

// ruído e luz comuns a todos os modelos esculpidos (o mesmo texto entra na prévia e no jogo)
vec3 h33(vec3 p) { p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p) {
    vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
    float a = dot(h33(i), f), b = dot(h33(i + vec3(1, 0, 0)), f - vec3(1, 0, 0)), c = dot(h33(i + vec3(0, 1, 0)), f - vec3(0, 1, 0)), d = dot(h33(i + vec3(1, 1, 0)), f - vec3(1, 1, 0));
    float e = dot(h33(i + vec3(0, 0, 1)), f - vec3(0, 0, 1)), g = dot(h33(i + vec3(1, 0, 1)), f - vec3(1, 0, 1)), k = dot(h33(i + vec3(0, 1, 1)), f - vec3(0, 1, 1)), l = dot(h33(i + vec3(1, 1, 1)), f - vec3(1, 1, 1));
    return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6;
}
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p) { float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p) { float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
vec3 rampa(float x, vec3 a, vec3 b, vec3 c, vec3 d) { x = clamp(x, 0., 1.); return x < .34 ? mix(a, b, smoothstep(0., .34, x)) : x < .70 ? mix(b, c, smoothstep(.34, .70, x)) : mix(c, d, smoothstep(.70, 1., x)); }

// Santuário Malevolente. vC = (luz que entra, quina, eixo do veio ou racha, ao longo da peça), vF.x = sorte da peça
vec3 S_B(vec3 a, vec3 b, float x) { return mix(a, b, clamp(x, 0., 1.)); }
vec4 santuario() {
    if (dot(vec4(vO, 1.), Plano) < 0.) discard;   // o que ainda está embaixo do chão
    int m = int(Mat + .5); vec3 N = normalize(vN), V = normalize(vV), o = vO; if (dot(N, V) < 0.) N = -N; float ao = vC.x, qu = vC.y * 2. - 1., li = vC.z, w = vC.w, so = vF.x, occ = ao * ao * .55 + ao * .45, sp = .10, du = 18., re = 0.; vec3 b, e = vec3(0.);
    float px = length(fwidth(o)), lod = smoothstep(.30, .03, px), lod2 = smoothstep(.09, .01, px), g1 = gn(o * 1.1 + 3.), g2 = gn(o * 4.3 + 7.) * lod, g3 = gn(o * 13.) * lod2, bp = 0.;
    float pinga = smoothstep(.05, .5, gn(vec3(o.x * 2.3, o.y * .28, o.z * 2.3) + 11.)) * lod;                                  // sujeira escorrida
    if (m == 0) {   // telha de barro azul-cinza, cada uma de um tom
        b = mix(vec3(.135, .170, .205), vec3(.275, .325, .360), so); b = S_B(b, vec3(.31, .33, .31), g1 * .6 + g2 * .35); b *= .80 + .32 * smoothstep(0., .35, w) ; b = S_B(b, vec3(.235, .115, .085), smoothstep(.18, .55, g1 + g2 * .5) * .55);
        b = S_B(b, vec3(.58, .65, .69), max(qu, 0.) * .50); b *= 1. - max(-qu, 0.) * .60; sp = .45; du = 26.; bp = g2 * .3 + g3 * .3;
    } else if (m == 1 || m == 2) {   // madeira velha: laca vermelha gasta (1) ou nua e escura (2)
        vec3 q = li < .25 ? o.xyz : li < .75 ? o.yxz : o.zxy; q += so * 17.; float v = fbm3(vec3(q.x * .35, q.y * 5.5, q.z * 5.5)) * lod, f = gn(vec3(q.x * .9, q.y * 19., q.z * 19.)) * lod2, r = smoothstep(.06, .0, abs(gn(vec3(q.x * .33, q.y * 2.3, q.z * 2.3) + 5.))) * smoothstep(-.1, .25, gn(q * .4)) * lod;
        vec3 nua = mix(vec3(.205, .115, .080), vec3(.330, .205, .140), v + .5); if (m == 2) nua *= .52;
        b = nua; if (m == 1) { float laca = smoothstep(-.34, .02, g1 * .7 + g2 * .45 + v * .5 - max(qu, 0.) * .75 - smoothstep(4.2, 1.5, o.y) * .35); b = mix(nua, mix(vec3(.330, .052, .045), vec3(.470, .090, .065), so * .7 + v * .5), laca); sp = .10 + .22 * laca; }
        b *= 1. - r * .72; b *= .86 + .28 * so; b *= 1. - pinga * .42; b += b * f * .35; b = S_B(b, nua * 1.75 + .03, max(qu, 0.) * .55); bp = v * .55 + f * .35 - r * .8;
    } else if (m == 3 || m == 4) {   // osso, e chifre que escurece pra ponta
        float mancha = smoothstep(-.1, .5, g1 + g2 * .4), po = smoothstep(.12, .40, gn(o * 8.5)) * lod; b = mix(vec3(.700, .655, .560), vec3(.560, .480, .370), mancha * .75 + so * .25);
        if (m == 4) { float a = fract(w * (o.y > 9. ? 18. : 7.) + g1 * .3), s = smoothstep(.15, .95, w + g1 * .10); b = mix(vec3(.560, .485, .390), vec3(.110, .080, .072), s); b = mix(b, b * .62, smoothstep(.72, .98, a) * lod * .8); b *= .82 + .36 * smoothstep(-.4, .4, gn(vec3(w * 5., so * 30., 0.) + o * vec3(6., 1.5, 6.)) * lod); sp = .40; du = 30.; }
        else { b *= 1. - li * .62; b = mix(b, b * .68, po * .35); b = S_B(b, vec3(.240, .130, .085), smoothstep(2.4, .1, o.y) * .35 * (o.y < 6. ? 1. : 0.)); sp = .16; }
        b = S_B(b, vec3(.90, .87, .78), max(qu, 0.) * (m == 4 ? .22 : .42)); b *= 1. - max(-qu, 0.) * .55; bp = g2 * .35 + g3 * .4 - li * .6; re = .10;
    } else if (m == 5) {   // gengiva: carne escura, úmida, com veias
        float ve = smoothstep(.055, .0, abs(gn(o * vec3(1.7, 1.1, 1.7) + 4.))) * lod; b = mix(vec3(.300, .048, .070), vec3(.520, .120, .135), g1 * .7 + .45 + g2 * .4); b = S_B(b, vec3(.120, .018, .040), ve * .65 + max(-qu, 0.) * .85); b = S_B(b, vec3(.720, .300, .290), max(qu, 0.) * .45); sp = 1.05; du = 34.; bp = g2 * .8 + g3 * .3; re = .16;
    } else if (m == 6) {   // dente: marfim, amarelo e manchado na raiz
        b = mix(vec3(.500, .355, .215), vec3(.840, .800, .690), smoothstep(-.08, .42, w + g1 * .12)); b = mix(b, vec3(.900, .885, .820), smoothstep(.55, 1., w) * .7); b = mix(b, vec3(.330, .185, .110), li * .75); b *= .90 + .14 * so; b *= 1. - pinga * .22; b *= 1. - max(-qu, 0.) * .45; sp = .85; du = 46.; bp = g3 * .10; re = .12;
    } else if (m == 7) { b = mix(vec3(.110, .072, .060), vec3(.250, .185, .150), g1 * .8 + .5 + g2 * .5); b = S_B(b, vec3(.50, .45, .37), smoothstep(.25, .45, gn(o * 5.5 + 2.)) * lod * .8); bp = g2 * 1.2 + g3 * .8; sp = .10; }
    else if (m == 8) { float v = fbm3(vec3(o.x * 4.5, o.y * .8, o.z * 4.5)) * lod; b = mix(vec3(.070, .048, .045), vec3(.235, .165, .140), v + .45 + max(qu, 0.) * .5); b *= 1. - max(-qu, 0.) * .5; bp = v; sp = .10; }
    else if (m == 9) { b = mix(vec3(.130, .012, .028), vec3(.004, .001, .003), smoothstep(-.05, .42, w)) * (.75 + .5 * g2); sp = .5 * smoothstep(.35, 0., w); }
    else if (m == 10) { float ra = gn(o * vec3(9., 1.5, 9.)); b = vec3(.9, .5, .3); e = mix(vec3(1.30, .34, .14), vec3(1.55, .95, .55), smoothstep(-.4, .5, ra) * .5 + .3) * Lampada; }
    else if (m == 11) { b = mix(vec3(.300, .185, .085), vec3(.125, .200, .170), smoothstep(-.05, .30, g1 + g2 * .5)); b = S_B(b, vec3(.80, .58, .30), max(qu, 0.) * .7); sp = 1.1; du = 22.; }
    else return vec4(vec3(.004, .002, .004), 1.);
    if (bp != 0.) { vec3 X = dFdx(o), Y = dFdy(o); float hx = dFdx(bp), hy = dFdy(bp); vec3 r1 = cross(Y, N), r2 = cross(N, X); float dt = dot(X, r1); vec3 gr = sign(dt) * (hx * r1 + hy * r2) / max(abs(dt), 1e-7); N = normalize(N - clamp(gr * (m == 5 ? .045 : m == 1 || m == 2 ? .035 : .016), -.40, .40)); }
    vec3 L = normalize(LuzDir), R = reflect(-V, N); float nl = dot(N, L), d1 = smoothstep(-.10 - re, .92, nl), ceu = N.y * .5 + .5, fr = pow(1. - clamp(dot(N, V), 0., 1.), 3.5), rim = max(dot(N, normalize(RimDir)), 0.);
    vec3 luz = Chave * d1 * (.30 + .70 * smoothstep(.10, .75, ao)) + mix(Baixo, Cima, ceu) * occ + Rim * rim * rim * occ; vec3 c = b * luz + Chave * pow(max(dot(R, L), 0.), du) * sp * .42 * occ + mix(Baixo, Cima, R.y * .5 + .5) * sp * fr * .55 * occ + Rim * fr * .32 * occ; c += e;
    if (Tinta > .5) {   // nanquim: branco, cinza e preto, como na cena da expansão aberta
        float lu = dot(c, vec3(.4, .4, .2)) * 1.6, cl = (m == 3 || m == 4 || m == 6) ? .15 : m == 5 ? .06 : 0.; lu = lu + cl * occ; float k = smoothstep(.10, .14, lu) * .34 + smoothstep(.26, .30, lu) * .30 + smoothstep(.46, .52, lu) * .34; if (m == 10) k = 1.; return vec4(vec3(k) * vec3(1., .985, .97), 1.); }
    c *= Claro; float mx = max(c.r, max(c.g, c.b)); c *= mx > .75 ? (.75 + .45 * (1. - exp(-(mx - .75) / .45))) / mx : 1.; return vec4(c, 1.);
}
vec4 risco() {   // o contorno: escuro, some junto com a luz
    if (dot(vec4(vO, 1.), Plano) < 0.) discard;
    return vec4(vec3(.022, .010, .014) * (1. - Tinta) * min(Chave.r, 1.), 1.);
}

void main() {
    int p = int(Pass + .5);
    vec4 c = p == 0 ? santuario() : risco();
    bool soma = c.a <= 0.;
    vec3 k = soma ? c.rgb : c.rgb * c.a;
    if (GlowPass > .5) {   // só o que é claro de verdade vaza luz, como no brilho da prévia
        float b = smoothstep(.72, 1.25, max(k.r, max(k.g, k.b)));
        if (b < .003) discard;
        fragColor = vec4(k * b * .5, 0.);
        return;
    }
    fragColor = vec4(k, soma ? 0. : c.a);
}
