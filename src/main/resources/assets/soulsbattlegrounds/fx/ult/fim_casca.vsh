#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The dry shell over a block the Decadencia takes (client/fx/ult/FimBlocos): the sums DecayBlocks.render does for each block,
// done here. iC = place and hour, iD = its random number, how light its colour is, its light, how it goes; iN and iA = its box.
uniform mat4 projectionMatrix, viewMatrix;
uniform vec3 uO, uFase;
uniform float uAgora, uTreme;
in vec3 position;
in vec3 normal;
in vec4 aA;
in vec4 iC;
in vec4 iD;
in vec4 iN;
in vec4 iA;
out vec3 vW, vN;
out float vAge, vLum, vLight, vFade;

vec3 gira(vec3 p, vec3 e, float a) {
    float c = cos(a), s = sin(a);
    return p * c + cross(e, p) * s + e * dot(e, p) * (1. - c);
}

void main() {
    float age = uAgora - iC.w, rn = iD.x;
    int modo = int(iD.w + .5);
    // modo: the faces to be seen (0 to 63), 64 it breaks, 128 its copy is drawn too, 256 its shell is
    bool quebra = (modo & 64) != 0, copia = (modo & 128) != 0, casca = (modo & 256) != 0;
    vec3 q = iC.xyz + uO, p = position, n = normal;
    vAge = age;
    vLum = iD.y;
    vLight = iD.z;
    vFade = 1.;
    bool some = age <= -.4;
    if (!quebra || age < .5) {
        some = some || !casca || (modo & 1 << int(aA.x + .5)) == 0;
        if (!quebra) vFade = 1. - smoothstep(0., 1., (age - 4.5) / 1.5);
        if (age > 0. && age < .5) {
            float k = smoothstep(0., 1., age / .5) * .025;
            q += vec3(sin(uTreme * 61. + rn * 30.), 0., cos(uTreme * 53. + rn * 17.)) * k;
        }
        p = (p * iN.xyz + iA.xyz) * 1.004;
    } else {
        float k = min(1., (age - .5) / (.8 + rn * .7));
        some = some || !copia || k >= 1.;
        vec3 e = normalize(vec3(rn - .5, .35, fract(rn * 7.3) - .5));
        float a = k * (1.5 + rn * 2.);
        p = gira((p * iN.xyz + iA.xyz) * (1. - k * k) * 1.006, e, a);
        n = gira(n, e, a);
        q.y -= k * k * .7;
    }
    p += q;
    vW = p + uFase;
    vN = n;
    gl_Position = some ? vec4(2., 2., 2., 1.) : projectionMatrix * viewMatrix * vec4(p, 1.);
}
