#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The preview's materials, one Mode each:
//   0 SHELL_F  the Shinra Tensei shell: a rim glow and concentric rings round its axis (UV0.x = latitude)
//   1 RING_F   the Rinnegan's ring on a disk (UV0 0..1), bands running in (Rings > 0) or out (Rings < 0)
//   0 and 1 blend over (not additive like the preview): additive over the day sky only went white, never lilac
//   2 CORE_F   the Chibaku's black core: dark with a bright rim and fine rings at the edge, opaque
//   3          a lit solid (rods, missiles, mechanical arms), its colour in Color, opaque
//   4          the soul pulled out (Humano): pale blue, see-through at the middle
//   5          the dust (the preview's dustMat): a soft round disc on a camera quad (UV0 0..1), lit from above, Col.r = daylight
in vec2 vUv;
in vec3 vW;
in vec3 vN;
in vec4 vC;

uniform float T;
uniform float A;
uniform float Mode;
uniform float Rings;
uniform vec3 Col;

out vec4 fragColor;

void main() {
    vec3 n = normalize(vN);
    vec3 v = normalize(-vW);
    float f = 1. - abs(dot(n, v));
    if (Mode < 0.5) {
        float rings = pow(.5 + .5 * cos(vUv.x * Rings - T * 6.), 6.);
        // the rings a little stronger than the preview's .3: without its bloom they were lost in the game
        float a = (pow(f, 2.6) * .75 + rings * .45 * (.3 + f)) * A;
        fragColor = vec4(Col, clamp(a, 0., 1.));
    } else if (Mode < 1.5) {
        float r = length(vUv - .5) * 2.;
        if (r > 1.) discard;
        float dir = Rings > 0. ? 1. : -1.;
        float bands = pow(.5 + .5 * cos(r * 34. + T * 10. * dir), 8.);
        float edge = smoothstep(1., .9, r) * smoothstep(.15, .5, r);
        float a = bands * edge * A;
        fragColor = vec4(Col, clamp(a, 0., 1.));
    } else if (Mode < 2.5) {
        float rings = pow(.5 + .5 * cos(f * 40. - T * 8.), 10.) * f;
        vec3 c = vec3(.78, .7, 1.) * (pow(f, 4.) * 2.6 + rings * .8);
        fragColor = vec4(c, 1.);
    } else if (Mode < 3.5) {
        vec3 L = normalize(vec3(0.35, 0.85, -0.3));
        float spec = pow(max(dot(reflect(-L, n), v), 0.), 24.) * 0.5;
        vec3 c = vC.rgb * (0.4 + 0.7 * max(dot(n, L), 0.)) + spec;
        fragColor = vec4(c, 1.);
    } else if (Mode < 4.5) {
        float a = (0.18 + pow(f, 1.8) * 0.9) * A;
        fragColor = vec4(Col * (0.6 + f * 0.8), a);
    } else {
        vec2 q = vUv - .5;
        float d = length(q) * 2.;
        if (d > 1.) discard;
        float a = (1. - d * d) * vC.a;
        float lit = (.82 + .25 * (-q.y)) * Col.r;
        fragColor = vec4(vC.rgb * lit, a);
    }
}
