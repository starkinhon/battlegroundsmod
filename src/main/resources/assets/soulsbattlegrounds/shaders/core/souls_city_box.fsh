#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

uniform float FogStart, FogEnd;
uniform vec4 FogColor;

vec3 nevoa(vec3 c, float d) {
    return mix(c, FogColor.rgb, smoothstep(FogStart, FogEnd, d) * FogColor.a);
}

uniform float Noite;

in vec3 N;
in float D;
flat in vec4 C;
flat in vec3 L;

out vec4 fragColor;

void main() {
    float sh = N.y > 0.5 ? 1.0 : N.y < -0.5 ? 0.5 : mix(0.6, 0.8, abs(N.z));
    vec3 c = C.a > 0.5 ? C.rgb * (C.a > 1.5 ? 1.25 : mix(0.75, 1.25, Noite)) : C.rgb * L * sh;
    fragColor = vec4(nevoa(c, D), 1.0);
}
