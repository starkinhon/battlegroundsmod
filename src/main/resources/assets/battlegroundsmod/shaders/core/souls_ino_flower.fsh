#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// See souls_ino_flower.vsh: souls_ki kind 68, a lit solid (MeshLambertMaterial under the page's hemisphere and sun).

in vec3 vN;
flat in vec3 vCol;

out vec4 fragColor;

void main() {
    vec3 N = normalize(vN);
    float l = 0.62 + 0.38 * N.y + 0.5 * max(dot(N, normalize(vec3(4., 8., 3.))), 0.);
    fragColor = vec4(vCol * l * 0.75, 1.);
}
