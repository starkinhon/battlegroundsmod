#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GERADO por tools/escultura/porta.py a partir de previa/comum.glsl + previa/golem_madeira.glsl: mudar lá, não aqui.
uniform float Mat;
uniform float Pass;
uniform float GlowPass;
uniform float Time;
uniform float A;
uniform float Corte;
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

// madeira maciça entalhada: os anéis do tronco cortam a escultura como numa estátua de templo. vC = (luz que entra, quina, linha, peso), vF = fina
const vec3 LZ = normalize(vec3(-.45, .80, .62)), LB = normalize(vec3(.80, .15, -.55));
vec4 golem() {
    int m = int(Mat + .5); vec3 N = normalize(vN), V = normalize(vV); if (dot(N, V) < 0.) N = -N; float ao = vC.x, qu = vC.y * 2. - 1., fina = vF.x, occ = ao * ao * .6 + ao * .4;
    if (vO.y < Corte) discard;
    vec3 o = vO; if (abs(o.x) > 4.6 && m == 0) o.x -= sign(o.x) * 5.8;                     // cada braço é um tronco só dele
    vec3 w = vec3(fbm3(o * .22), 0., fbm3(o * .22 + 9.)) * 1.7; float r = length(o.xz + w.xz + vec2(.7, -.4)), an = r * 3.3 + fbm3(o * vec3(.5, .1, .5)) * .9;
    float px = fwidth(an), anel = smoothstep(.55, 1., sin(an * 6.2832) * .5 + .5) * smoothstep(.9, .3, px), veio = fbm3(o * vec3(5.5, .42, 5.5)) * smoothstep(.12, .03, px * .1), fib = gn(o * vec3(17., 1.1, 17.)) * smoothstep(.5, .1, px);
    float no = smoothstep(.52, .80, gn(o * vec3(.42, .30, .42) + 3.)), racha = smoothstep(.075, .0, abs(gn(o * vec3(1.15, .16, 1.15) + 21.))) * smoothstep(.05, .35, gn(o * .5 + 5.));
    vec3 c1 = vec3(.640, .420, .230), c2 = vec3(.300, .165, .075), c3 = vec3(.820, .620, .390);
    if (m == 1) { c1 = vec3(.360, .215, .115); c2 = vec3(.150, .080, .040); c3 = vec3(.540, .360, .210); }
    if (m == 2) { c1 = vec3(.430, .400, .235); c2 = vec3(.150, .155, .080); c3 = vec3(.640, .610, .400); }   // o dragão puxa pro verde, como no original
    if (m == 5) { c1 = vec3(.860, .740, .540); c2 = vec3(.560, .420, .260); c3 = vec3(1., .930, .780); }
    vec3 b = mix(c1, c2, clamp(anel * .55 + veio * .55 + .12, 0., 1.)); b = mix(b, c3, clamp(max(qu, 0.) * .85 + fib * .16, 0., 1.)); b = mix(b, c2 * .7, no * .5); b = mix(b, c2 * .30, max(racha * .75, smoothstep(.50, .05, fina) * .65)); b *= 1. - max(-qu, 0.) * .45;
    b = mix(b, vec3(.215, .275, .090) * (.8 + .5 * gn(o * 9.)), smoothstep(.10, .42, gn(vO * .55 + 13.) + N.y * .42 - .20) * .50 * (m == 5 ? 0. : 1.));   // musgo onde a chuva para
    float bump = veio * .25 + fib * .12; float d1 = clamp(dot(N, LZ) + bump * .35, -1., 1.), sol = smoothstep(-.12, .85, d1), d2 = max(dot(N, LB), 0.), ceu = N.y * .5 + .5; vec3 R = reflect(-V, N); float sp = pow(max(dot(R, LZ), 0.), 14.) * (.5 + veio);
    vec3 luz = vec3(1.10, .98, .82) * sol * (.35 + .65 * occ) + mix(vec3(.17, .13, .11), vec3(.34, .40, .47), ceu) * occ + vec3(.42, .30, .18) * d2 * occ * .55; vec3 c = b * luz * 1.22 + vec3(.55, .46, .32) * max(sp, 0.) * .22 * occ;
    c += vec3(.50, .42, .30) * pow(1. - clamp(dot(N, V), 0., 1.), 4.) * .30 * occ;
    if (m == 3) { float k = smoothstep(.35, .95, dot(N, V)); c = mix(vec3(.50, .15, .01), vec3(1.5, .95, .30), k) * 1.05; return vec4(c * mix(.45, 1., Claro), A); }
    if (m == 4) c = vec3(.030, .014, .008);
    return vec4(c * Claro, A);
}
vec4 contorno() { if (vO.y < Corte) discard; return vec4(vec3(.055, .028, .014) * Claro, A); }

void main() {
    int p = int(Pass + .5);
    vec4 c = p == 0 ? golem() : contorno();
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
