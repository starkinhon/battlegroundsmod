#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The preview's AFTER_F line by line: the body in slices of 1/14 of a block (counted from its feet, Base), each one
// gone at its own moment as A runs from 1 to 0; white where it faces the camera, pale blue on its outline, more see-through
// in the middle.
uniform float A;
uniform float Seed;
uniform float Base;

in vec3 vN;
in vec3 vV;
in float vY;

out vec4 fragColor;

float h(float n) {
    return fract(sin(n * 12.9898 + Seed) * 43758.5453);
}

void main() {
    float row = floor((vY - Base) * 14.0);
    if (h(row + 3.1) > A + 0.15) {
        discard;
    }
    float f = abs(dot(normalize(vN), normalize(vV)));
    vec3 c = mix(vec3(1.0), vec3(0.72, 0.8, 1.0), f);
    float a = A * (0.22 + 0.45 * (1.0 - f));
    fragColor = vec4(c, a);
}
