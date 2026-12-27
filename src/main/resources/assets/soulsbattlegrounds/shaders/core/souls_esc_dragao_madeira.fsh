#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GERADO por tools/escultura/porta.py a partir de previa/comum.glsl + previa/dragao_madeira.glsl: mudar lá, não aqui.
uniform float Mat;
uniform float Pass;
uniform float GlowPass;
uniform float Time;
uniform float A;
uniform float Claro;
uniform float Some;
uniform float Sem;
uniform float Suga;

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

// madeira verde-jade lascada: o veio corre pelo comprimento do bicho, rachaduras fundas e lasca clara na quina. vC = (luz que entra, quina, linha, peso), vF = fina
const vec3 LZ = normalize(vec3(-.45, .80, .62)), LB = normalize(vec3(.80, .15, -.55));
float some(vec3 o) { return gn(o * vec3(2.2, 2.2, .8)) * .5 + .5; }
vec4 dragao() {
    int m = int(Mat + .5); vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N; float ao = vC.x, qu = vC.y * 2. - 1., fina = vF.x, occ = ao * ao * .6 + ao * .4, sm = Some > 0. ? some(vO) - (Some * 1.25 - .12) : 1.; if (sm < 0.) discard;
    vec3 o = vO + Sem; if (m == 5) o = vec3(o.x, o.z * .35, o.y + o.z);
    float px = length(fwidth(o)) * 6., w = fbm3(o * vec3(.7, .7, .22)) * .9, an = length(o.xy + w) * 6.5 + o.z * .35 + fbm3(o * vec3(1.2, 1.2, .3)) * 1.6, pa = fwidth(an);
    float anel = smoothstep(.45, 1., sin(an * 6.2832) * .5 + .5) * smoothstep(.9, .3, pa), veio = fbm3(o * vec3(8., 8., .9)) * smoothstep(1.4, .3, px), fib = gn(o * vec3(26., 26., 2.2)) * smoothstep(.7, .15, px);
    float racha = smoothstep(.07, .0, abs(gn(o * vec3(2.3, 2.3, .34) + 21.))) * smoothstep(.0, .3, gn(o * .9 + 5.)), tom = gn(o * vec3(.9, .9, .35) + 40.);
    vec3 c1 = vec3(.430, .535, .460), c2 = vec3(.150, .225, .185), c3 = vec3(.760, .860, .740);
    if (m == 0 || m == 5) { c1 = vec3(.450, .560, .475); }
    if (m == 2) { c1 = vec3(.600, .680, .530); c2 = vec3(.300, .370, .270); c3 = vec3(.900, .950, .800); }
    if (m == 3) { c1 = vec3(.085, .120, .085); c2 = vec3(.025, .040, .028); c3 = vec3(.20, .27, .19); }
    c1 *= 1. + tom * .28; vec3 b = mix(c1, c2, clamp(anel * .40 + veio * .65 + .10, 0., 1.)); b = mix(b, c3, clamp(max(qu, 0.) * .95 + fib * .18, 0., 1.)); b = mix(b, c2 * .32, max(racha * .75, smoothstep(.50, .05, fina) * .70)); b *= 1. - max(-qu, 0.) * .50; if (m == 5) b *= mix(.60, 1.06, vC.z);
    b = mix(b, vec3(.430, .390, .240), smoothstep(.25, .65, gn(o * vec3(.55, .55, .25) + 13.)) * .30 * (m == 3 ? 0. : 1.));   // manchas de casca seca
    float bump = veio * .30 + fib * .15; float d1 = clamp(dot(N, LZ) + bump * .35, -1., 1.), sol = smoothstep(-.12, .85, d1), d2 = max(dot(N, LB), 0.), ceu = N.y * .5 + .5; vec3 R = reflect(-V, N); float sp = pow(max(dot(R, LZ), 0.), 16.) * (.5 + veio);
    vec3 luz = vec3(1.10, 1.00, .85) * sol * (.35 + .65 * occ) + mix(vec3(.12, .13, .12), vec3(.34, .41, .46), ceu) * occ + vec3(.36, .36, .22) * d2 * occ * .5; vec3 c = b * luz * 1.45 + vec3(.50, .55, .42) * max(sp, 0.) * .26 * occ;
    c += vec3(.42, .52, .40) * pow(1. - clamp(dot(N, V), 0., 1.), 4.) * .30 * occ;
    if (m == 4) { float k = smoothstep(.25, .95, dot(N, V)); c = mix(vec3(.62, .36, .01), vec3(1.45, 1.22, .16), k); c += vec3(.5, .45, .3) * pow(max(dot(R, LZ), 0.), 40.); return vec4(c * mix(.5, 1., Claro), A); }
    if (Suga > 0.) { float p = smoothstep(.55, 1., sin(vO.z * 1.7 - Time * 7. + w * 2.) * .5 + .5); c += vec3(.10, .55, 1.1) * Suga * p * (racha * 1.4 + smoothstep(.55, .1, fina) + anel * .25); }   // o chakra roubado corre pelas frestas
    c += vec3(.75, .62, .35) * smoothstep(.10, .0, sm) * .7;
    return vec4(c * Claro, A);
}
vec4 contorno() { if (Some > 0. && some(vO) < Some * 1.25 - .06) discard; return vec4(vec3(.022, .034, .026) * Claro, A); }

void main() {
    int p = int(Pass + .5);
    vec4 c = p == 0 ? dragao() : contorno();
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
