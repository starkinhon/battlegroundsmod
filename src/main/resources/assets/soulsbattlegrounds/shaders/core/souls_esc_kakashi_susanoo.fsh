#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GERADO por tools/escultura/porta.py a partir de previa/comum.glsl + previa/kakashi_susanoo.glsl: mudar lá, não aqui.
uniform float Mat;
uniform float Pass;
uniform float GlowPass;
uniform float Time;
uniform float A;
uniform float Rise;
uniform float H;
uniform float FadeY;
uniform float FadeW;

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

// vO = repouso, vN/vV = no mundo (V aponta pro olho), vC = (luz que entra, quina, linha, peso), vF = fina
const vec3 LZ = normalize(vec3(-.45, .80, .62)), LB = normalize(vec3(.75, .10, -.65));
float some(vec3 o) { return (o.y - FadeY) / FadeW + fbm3(o * vec3(.55, .35, .55) + vec3(0., -Time * .55, 0.)) * .7; }
vec4 susanoo() {
    int m = int(Mat + .5); vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N;
    float ao = vC.x, qu = vC.y * 2. - 1., li = vC.z, fina = vF.x;
    if (m == 5 || m == 2) { qu = 0.; li = 1.; fina = 1.; }
    float corte = vO.y - Rise * H + gn(vO * 1.1 + Time * .7) * .5; if (corte > 0.) discard;
    float lf = some(vO); if (lf < 0.) discard;
    float nv = clamp(dot(N, V), 0., 1.), d1 = dot(N, LZ) * .5 + .5, d2 = max(dot(N, LB), 0.);
    vec3 R = reflect(-V, N); float sp = pow(max(dot(R, LZ), 0.), 26.), sp2 = pow(max(dot(R, LZ), 0.), 7.), fr = pow(1. - nv, 3.);
    float occ = ao * ao * .55 + ao * .45;
    // chakra marmorizado do anime: nuvens largas, uma por cima da outra, andando devagar
    vec3 tq = vO * .62 + vec3(0., -Time * .16, Time * .06), tw = vec3(fbm3(tq * .6 + 2.7), fbm3(tq * .6 + 8.1), fbm3(tq * .6 + 5.3)) * 1.35;
    float tn = fbm4(tq + tw), nu = smoothstep(-.16, .32, tn), cl = smoothstep(-.18, -.55, tn), gr = fbm3(vO * 3.1 + tw * .7);
    vec3 A0 = vec3(.004, .045, .130), A1 = vec3(.015, .270, .560), A2 = vec3(.090, .690, .960), A3 = vec3(.680, .975, 1.);
    float x = d1 * .86 + sp2 * .16 + d2 * .10; float nuv = .24;
    if (m == 0) { x = x * .90 - .02; sp *= 1.4; }                     // placa: mais funda e polida
    else if (m == 1) { x = x * 1.02 + .08; sp *= .35; }               // pano: claro e fosco
    else if (m == 3) { x = x + .05; sp *= 1.1; }
    else if (m == 9) { x = x * .9 + .24; sp *= 1.2; nuv = .08; }      // friso claro
    else if (m == 4) { float t = smoothstep(12.6, 15.2, vO.y + abs(vO.x) * .5); x = x * .95 - .05 + t * .20; sp *= .9; }
    else if (m == 10) { x = x * .7 - .06; }
    float asa = 0.;
    if (m == 2) { float u = vF.x, v = vC.y, b = min(min(u, 1. - u) * 1., 1. - v); asa = smoothstep(.10, .03, b); x = x * .82 + (li - .5) * .16 + v * .10 - .02; li = 1.; sp *= .7; }
    x = x * mix(.30, 1., occ) - nu * nuv + cl * .12 + gr * .05 + max(qu, 0.) * .16 - max(-qu, 0.) * .28;
    vec3 c = rampa(x, A0, A1, A2, A3);
    c = mix(c, A3, asa * .42 * occ);
    c += vec3(.62, .95, 1.) * sp * .75 * occ + vec3(.10, .55, .85) * fr * (.35 + .65 * occ) * .85 + vec3(.02, .22, .50) * d2 * occ * .5;
    c = mix(c, A0 * .6, (1. - li) * .88);                            // linha de nanquim
    c = mix(c, A0 * .75, smoothstep(.55, .10, fina) * .55);          // fresta
    float al = mix(.86, 1., clamp(fr * 1.6 + (1. - occ) * .5, 0., 1.));
    if (m == 1 || m == 3) al *= 1. - .34 * smoothstep(2.1, .7, length(vec2(vO.x, vO.y - 9.9))) * step(0., vO.z);   // o peito deixa ver o Kakashi lá dentro
    if (m == 5) { float f2 = pow(1. - nv, 2.); c = mix(vec3(.10, .80, .98), vec3(.75, 1., 1.), smoothstep(.1, .9, sin(vO.x * 5. + vO.y * 7. + 1.) * .5 + .5) * .5 + f2 * .5) * 1.12 + sp; al = 1.; }
    if (m == 6) { c = vec3(.001, .006, .018); al = 1.; }
    if (m == 7) { float k = smoothstep(.30, .95, nv); c = mix(vec3(.75, .01, .02), vec3(1.6, .55, .40), smoothstep(.75, 1., nv) * .9) * (.6 + k); al = 1.; }
    if (m == 8) { c = vec3(.03, .02, .16); al = 1.; }
    float bo = smoothstep(-.45, 0., corte); c = mix(c, vec3(.75, 1.2, 1.35), bo);          // borda acesa enquanto nasce
    c = mix(c, vec3(.45, .98, 1.15), smoothstep(.32, 0., lf) * .8); al *= smoothstep(0., .5, lf);  // pés viram névoa
    return vec4(c, al * A);
}
vec4 shuriken() {   // preta, com o fio aceso em azul e o miolo claro
    vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N; float q = length(vO.xz), a = atan(vO.z, vO.x), nv = abs(dot(N, V)), fr = pow(1. - nv, 2.5);
    if (Mat > 12.5) return vec4(vec3(.35, 1.05, 1.25), A);
    vec3 R = reflect(-V, N); float sp = pow(max(dot(R, LZ), 0.), 18.), fio = smoothstep(.72, .98, vC.y), g = sin(a * 3. + log(max(q, .05)) * 6. - Time * 5.) * .5 + .5;
    vec3 c = mix(vec3(.010, .012, .030), vec3(.035, .050, .120), dot(N, LZ) * .5 + .5) + vec3(.10, .30, .75) * fr * .25 + vec3(.5, .8, 1.) * sp * .30; c += vec3(.12, .65, 1.1) * fio * .55 + vec3(.05, .25, .60) * g * smoothstep(.40, .1, q) * .5;
    return vec4(c, A);
}
vec4 contorno() { float lf = some(vO); if (lf < .15 || vO.y - Rise * H > -.2) discard; return vec4(.002, .018, .055, A * .9 * smoothstep(.15, .6, lf)); }
vec4 chama() {
    vec3 N = normalize(vN), V = normalize(vV); float lf = some(vO) + .25; if (lf < 0. || vO.y - Rise * H > 0.) discard;
    float rim = 1. - abs(dot(N, V)), fl = fbm3(vO * vec3(.9, .5, .9) + vec3(0., -Time * 2.2, 0.)) * .5 + .5;
    float corpo = smoothstep(.30, .95, rim) * smoothstep(.38, .66, fl), q = smoothstep(.60, .80, fl);
    return vec4(mix(vec3(.02, .30, .75), vec3(.35, .95, 1.1), q) * corpo * .55 * A * smoothstep(0., .35, lf), 0.);
}

void main() {
    int p = int(Pass + .5);
    vec4 c = p == 0 ? susanoo() : p == 1 ? shuriken() : p == 2 ? contorno() : chama();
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
