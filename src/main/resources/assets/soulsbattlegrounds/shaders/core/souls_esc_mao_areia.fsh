#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GERADO por tools/escultura/porta.py a partir de previa/comum.glsl + previa/mao_areia.glsl: mudar lá, não aqui.
uniform float Mat;
uniform float Pass;
uniform float GlowPass;
uniform float Time;
uniform float A;
uniform float Sobe;
uniform float OlhoY;
uniform float Desfaz;
uniform float Claro;
uniform float Corre;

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

// Mão de areia do Gaara. Sobe = altura até onde a areia já se juntou (mundo), OlhoY = altura do olho, Desfaz = 0 a 1, Claro = luz do lugar, Corre = areia escorrendo
const vec3 LZ = normalize(vec3(-.45, .80, .55));
float pt(vec3 p) { return fract(sin(dot(p, vec3(12.9898, 78.233, 37.719))) * 43758.5453); }
float formado() { return Sobe - (OlhoY - vV.y) + gn(vO * 2.6) * .27; }
vec4 areia() {
    vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N; float fm = formado(); if (fm < 0.) discard; float dn = fbm3(vO * 2.1 + 5.3) * .5 + .5; if (dn < Desfaz) discard;
    float ao = vC.x, qu = vC.y * 2. - 1., fina = vF.x, occ = ao * ao * .55 + ao * .45, cp = fwidth(vO.x) + fwidth(vO.y) + fwidth(vO.z), perto = smoothstep(.030, .006, cp);
    // camadas que escorrem: riscos compridos no sentido da queda, entortados
    vec3 q = vec3(vO.x * 2.6, vO.y * .55 + Time * Corre, vO.z * 2.6), w = vec3(fbm3(q * .6), 0., fbm3(q * .6 + 4.)); float s = gn(q + w * 1.6), s2 = gn(vec3(vO.x * 7., vO.y * 1.1 + Time * Corre * 2.2, vO.z * 7.) + w * 2.), g = pt(floor(vO * 84.)), m = fbm3(vO * .8 + 3.1);
    vec3 Nb = normalize(N + vec3(s2 * .30 + (g - .5) * .35 * perto, s * .10, gn(vO * 9.) * .22)); float d = dot(Nb, LZ) * .5 + .5, x = d * .92 + m * .16 + .07; x = x * mix(.34, 1., occ) + max(qu, 0.) * .26 - max(-qu, 0.) * .26 - smoothstep(.25, .75, s) * .12;
    vec3 c = rampa(x, vec3(.200, .115, .050), vec3(.445, .290, .140), vec3(.760, .560, .310), vec3(.985, .840, .575));
    c = mix(c, vec3(.150, .082, .036), smoothstep(.45, .08, fina) * .62); c = mix(c, c * vec3(.74, .66, .56), smoothstep(.30, .70, s2) * .38);
    c = mix(c, vec3(1., .92, .72), step(.965, g) * .45 * perto * occ); c *= 1. - step(g, .07) * .28 * perto; c += vec3(.95, .74, .46) * pow(1. - abs(dot(N, V)), 3.) * .20 * occ;
    c = mix(c, vec3(.170, .098, .045), smoothstep(.16, .0, fm) * .5); c = mix(c, vec3(.140, .078, .035), smoothstep(Desfaz + .08, Desfaz, dn) * step(.001, Desfaz));
    return vec4(c * Claro, 1.);
}
vec4 contorno() { if (Mat > .5 && abs(vC.w - .5) > .465) discard; if (formado() < .05 || fbm3(vO * 2.1 + 5.3) * .5 + .5 < Desfaz + .02) discard; return vec4(vec3(.085, .044, .018) * Claro, 1.); }

// the night on it, as on the sand round it (NrFx.gaHand)
uniform vec3 Luar;
void main() {
    int p = int(Pass + .5);
    vec4 c = p == 0 ? areia() : contorno();
    c.rgb *= Luar;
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
