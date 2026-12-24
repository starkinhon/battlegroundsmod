#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh, port of the approved preview (forja/gilgamesh-kit): the sky closing over the Enuma Elish, red clouds turning
// round an eye above him (iA = how closed, spin, seconds; iB.xy = where the eye is;
// iB.z = 1: the night of the Porta dos Deuses instead, black and gold with stars). Only over the sky: it sits at the far end.
flat in vec4 fA, fB;
in vec3 vP;
uniform float GameT;
uniform float Bloom;
out vec4 fragColor;
vec3 sh3(vec3 p) { p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float sgn(vec3 p) {
    vec3 i = floor(p), f = fract(p), u = f * f * (3. - 2. * f);
    return mix(mix(mix(dot(sh3(i), f), dot(sh3(i + vec3(1, 0, 0)), f - vec3(1, 0, 0)), u.x), mix(dot(sh3(i + vec3(0, 1, 0)), f - vec3(0, 1, 0)), dot(sh3(i + vec3(1, 1, 0)), f - vec3(1, 1, 0)), u.x), u.y),
        mix(mix(dot(sh3(i + vec3(0, 0, 1)), f - vec3(0, 0, 1)), dot(sh3(i + vec3(1, 0, 1)), f - vec3(1, 0, 1)), u.x), mix(dot(sh3(i + vec3(0, 1, 1)), f - vec3(0, 1, 1)), dot(sh3(i + vec3(1, 1, 1)), f - vec3(1, 1, 1)), u.x), u.y), u.z) * 1.6;
}
float sfbm(vec3 p) { float s = 0., w = .5; for (int o = 0; o < 5; o++) { s += w * sgn(p); p = p * 2.03 + 7.1; w *= .5; } return s; }
void main() {
    float k = fA.x;
    vec3 d = normalize(vP);
    bool gold = fB.z > .5;
    vec3 c = mix(gold ? vec3(.082, .063, .102) : vec3(.369, .059, .086), gold ? vec3(.012, .012, .027) : vec3(.071, .012, .039), pow(clamp(clamp(d.y, 0., 1.) * 1.7, 0., 1.), .62));
    if (gold) {
        vec3 q = floor(d * 210.), fq = fract(d * 210.) - .5;
        c += vec3(1., .95, .85) * step(.9965, fract(sin(dot(q, vec3(12.98, 78.23, 37.7))) * 43758.5)) * smoothstep(.45, .1, length(fq)) * .8 * smoothstep(.08, .4, d.y);
    }
    if (d.y > .015) {
        vec2 e = d.xz / (d.y + .12) - fB.xy;
        float r = length(e), a = fA.y * 1.6 / (1. + r * .8) + k * (gold ? .7 : 2.2) / (.35 + r), cs = cos(a), sn = sin(a);
        vec2 s = mat2(cs, -sn, sn, cs) * e;
        float w = sfbm(vec3(s * .7, fA.z * .012)), n = sfbm(vec3(s * 1.15 + w * .9, 3. + fA.z * .02));
        float cov = smoothstep(mix(.08, -.22, k), mix(.5, .28, k), n + w * .35), fade = smoothstep(.015, .16, d.y);
        c = mix(c, mix(gold ? vec3(.012, .012, .027) : vec3(.047, .012, .031), gold ? vec3(.082, .075, .110) : vec3(.29, .063, .094), smoothstep(-.1, .6, n - w * .6)), cov * fade * .92);
        float seam = pow(1. - clamp(abs(n + .05) * 3.2, 0., 1.), 3.) * k;
        c += (gold ? vec3(.17, .10, .03) : vec3(1., .08, .1)) * seam * fade * (.35 + .9 * exp(-r * .55));
        c = mix(c, gold ? vec3(.30, .17, .04) : vec3(1., .42, .36), exp(-r * r * 5.) * k * .8);
    }
    // it closes from the eye outward, never a flat fade
    float dist = length(d.xz / (max(d.y, 0.) + .12) - fB.xy);
    float al = smoothstep(0., .35, k * 1.35 - .35 * clamp(dist / 8., 0., 1.));
    fragColor = vec4(c * al, al);
    if (Bloom > .5) fragColor.rgb *= 0.;
}
