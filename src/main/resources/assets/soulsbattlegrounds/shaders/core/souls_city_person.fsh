#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

uniform float FogStart, FogEnd;
uniform vec4 FogColor;

vec3 nevoa(vec3 c, float d) {
    return mix(c, FogColor.rgb, smoothstep(FogStart, FogEnd, d) * FogColor.a);
}

uniform sampler2D Pele;

in vec3 N;
in vec2 uv;
in float D;
flat in vec3 C;
flat in vec3 L;

out vec4 fragColor;

void main() {
    vec4 t = texture(Pele, uv);
    if (t.a < 0.5) {
        discard;
    }
    // the game's own light on a body (two lamps, from above)
    float sh = min(1.0, 0.4 + 0.6 * (max(0.0, dot(N, normalize(vec3(0.2, 1.0, -0.7)))) + max(0.0, dot(N, normalize(vec3(-0.2, 1.0, 0.7))))));
    fragColor = vec4(nevoa(t.rgb * C * L * sh, D), 1.0);
}
