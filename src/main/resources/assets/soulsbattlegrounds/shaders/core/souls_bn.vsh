#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Barba Negra's look (client/fx/BnFx): camera-relative positions, world normals, the quad's uv in UV0, per-piece numbers in
// the vertex colour (a particle's age and seed, a dust's colour).
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 vUv;
out vec3 vW;
out vec3 vN;
out vec4 vC;
// what a stain adds to T and takes from A (zero for everything else)
flat out vec2 vOwn;

void main() {
    vUv = UV0;
    vW = Position;
    vN = Normal;
    vC = Color;
    vOwn = vec2(UV1) / vec2(600.0, 32000.0);
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}
