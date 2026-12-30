#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The domain's mist, worked out at half the size (SukunaDomainScene.mist), over the picture: premultiplied.
uniform sampler2D Sampler0;
uniform vec2 Size;

in vec3 vW;
out vec4 fragColor;

void main() {
    fragColor = texture(Sampler0, gl_FragCoord.xy / Size);
}
