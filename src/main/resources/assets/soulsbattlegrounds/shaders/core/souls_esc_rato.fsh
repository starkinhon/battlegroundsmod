#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GERADO por tools/escultura/porta.py a partir de previa/comum.glsl + previa/rato.glsl: mudar lá, não aqui.
uniform float Mat;
uniform float Pass;
uniform float GlowPass;
uniform float Time;
uniform float A;
uniform float Tom;
uniform float Tom2;
uniform float Tom3;
uniform float Claro;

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

void main() {
    int p = int(Pass + .5);
    vec4 c = p == 0 ? rato() : contorno();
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
