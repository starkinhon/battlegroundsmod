#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GERADO por tools/escultura/porta.py a partir de previa/comum.glsl + previa/dragao_aizen.glsl: mudar lá, não aqui.
uniform float Mat;
uniform float Pass;
uniform float GlowPass;
uniform float Time;
uniform float A;
uniform float Some;
uniform float Sem;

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

// Goryutenmetsu: dragão de reiatsu roxo e rosa em faixas de anime. Some = quanto já se desfez (0 a 1), Sem = semente de cada dragão
const vec3 LZ = normalize(vec3(.35, .85, .40)), LB = normalize(vec3(-.70, -.10, -.55));
// telhas do corpo em (volta, comprimento): devolve (sulco 0..1, altura 0..1, barriga); K = fileiras por unidade
vec3 escama() {
    float a = atan(vO.x, vO.y), e = vO.z / .235, f0 = floor(e), h = 0., b = smoothstep(2.00, 2.18, abs(a)), r = length(vO.xy), dorso = smoothstep(.34, .20, abs(a));
    for (int k = 0; k < 2; k++) { float f = f0 + float(k), u = a / 6.2831853 * 14. + .5 * mod(f, 2.); u = abs(u - floor(u + .5)) * 2.; float v = (e - f + 1.) * .5; h = max(h, (1.30 - length(vec2(u * 1.02, (1. - v) * 1.25))) * (.45 + .55 * (1. - v)) * step(0., 1.30 - length(vec2(u * 1.02, (1. - v) * 1.25)) - .22)); }
    float pl = abs(fract(vO.z / .26) - .5) * 2., t = mix(h / .62, 1. - .85 * smoothstep(.72, .98, pl), b); float lon = smoothstep(.012, .004, fwidth(e) * .1);
    return vec3(mix(smoothstep(.62, .30, h) * (1. - b) + b * smoothstep(.80, .98, pl), .25, 1. - lon) * (1. - dorso * .8), clamp(t, 0., 1.), b);
}
float queima() { vec3 q = vO * 1.15 + vec3(0., 0., Time * 1.6) + Sem; return fbm4(q) * .5 + .5 - Some * 1.35 - smoothstep(-8.2, -10.8, vO.z) * .42; }
vec4 dragao() {
    int m = int(Mat + .5); vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N; float ds = queima(); if (ds < .02) discard;
    float ao = vC.x, qu = vC.y * 2. - 1., fina = vF.x, nv = clamp(dot(N, V), 0., 1.), occ = ao * ao * .5 + ao * .5;
    // a energia corre da cabeça pro rabo, em nuvens largas com riscos claros no meio
    vec3 q = vec3(vO.xy * 1.5, vO.z * .55 + Time * 2.1) + Sem, w = vec3(fbm3(q * .7 + 3.), fbm3(q * .7 + 9.), 0.) * 1.1; float n = fbm4(q + w), ve = 1. - abs(gn(vec3(vO.xy * 1.9, vO.z * .75 + Time * 3.2) + w * 1.3 + Sem)); ve = smoothstep(.90, .985, ve);
    float d = dot(N, LZ) * .5 + .5, x = d * .92 + n * .30 - .04; x = x * mix(.42, 1., occ) + max(qu, 0.) * .22 - max(-qu, 0.) * .30; if (m == 2) x = x * .8 + .02; if (m == 6) { x = x * .85 + .10 + n * .15; }
    vec3 A0 = vec3(.085, .012, .235), A1 = vec3(.330, .055, .700), A2 = vec3(.780, .230, .960), A3 = vec3(1., .660, 1.);
    vec3 c = A0; c = mix(c, A1, smoothstep(.20, .27, x)); c = mix(c, A2, smoothstep(.45, .53, x)); c = mix(c, A3, smoothstep(.76, .84, x));
    c += (A1 * .5 + .06) * n * .35;
    if (m == 1) { vec3 es = escama(); c = mix(c, mix(A0, vec3(.045, .008, .130), .5), es.x * .72); c += A2 * smoothstep(.55, .95, es.y) * .22 * (1. - es.z) * occ; }
    if (m == 2) { c = mix(vec3(.10, .02, .26), vec3(.95, .80, 1.), smoothstep(.28, .85, x)); }
    if (m == 3) c = mix(vec3(.42, .22, .62), vec3(1., .95, 1.), smoothstep(.15, .55, d * occ + .1));
    if (m == 4) c = mix(vec3(.10, .01, .20), vec3(.85, .16, .70), smoothstep(.35, .9, d) * .55 + .35 * smoothstep(.0, .4, n));
    c = mix(c, vec3(1., .88, 1.), ve * (m == 3 || m == 4 ? 0. : .62) * smoothstep(.25, .7, occ));
    float R = pow(max(dot(reflect(-V, N), LZ), 0.), 22.); c += vec3(1., .80, 1.) * R * .55 * occ * (m == 6 ? .3 : 1.) + vec3(.62, .16, .95) * pow(1. - nv, 2.6) * (.35 + .5 * occ) + vec3(.20, .10, .80) * max(dot(N, LB), 0.) * .45 * occ;
    c = mix(c, vec3(.045, .008, .130), smoothstep(.42, .06, fina) * .80);      // fresta escura entre as escamas
    if (m == 5) { float k = smoothstep(.25, .95, nv); c = mix(vec3(1., .45, 1.), vec3(1.6), k); }
    c = mix(vec3(1.5, 1.05, 1.5), c, smoothstep(.02, .10, ds));                // a borda queima clara enquanto se desfaz
    return vec4(c, 1.);
}
vec4 contorno() { if (Mat > .5 && Mat < 1.5 && abs(vC.w - .5) > .475) discard; if (queima() < .06) discard; return vec4(.030, .006, .105, 1.); }
vec4 chama() {   // casca de reiatsu em línguas, só na beirada
    vec3 N = normalize(vN), V = normalize(vV); float ds = queima(); if (ds < -.05) discard; float rim = 1. - abs(dot(N, V)), f = fbm3(vec3(vO.xy * 1.7, vO.z * .7 + Time * 3.4) + Sem) * .5 + .5, k = smoothstep(.25, .8, rim) * smoothstep(.40, .68, f);
    return vec4(mix(vec3(.30, .05, .85), vec3(1., .45, 1.05), smoothstep(.55, .80, f)) * k * .75, 0.);
}

void main() {
    int p = int(Pass + .5);
    vec4 c = p == 0 ? dragao() : p == 1 ? contorno() : chama();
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
