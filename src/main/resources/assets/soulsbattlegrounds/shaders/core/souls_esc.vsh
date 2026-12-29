#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The sculpted models (client/fx/EscModel): two bones per piece, mixed by the vertex's weight. Color = (light let in,
// edge, ink line, weight), UV0.x = crevice. Light and eye are handed over in the model's own space (front +z), as on the
// preview page, so the shading is the same whichever way it faces.
in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 Model;
uniform mat4 BoneA;
uniform mat4 BoneB;
uniform vec3 Eye;
uniform float Fat;
uniform float FatFar;   // more of it the farther it is, so an outline keeps its width on the screen

out vec3 vN;
out vec3 vV;
out vec3 vO;
out vec4 vC;
out vec2 vF;

void main() {
    mat4 m = BoneA * (1. - Color.a) + BoneB * Color.a;
    vec3 n = normalize(Normal);
    float fat = Fat + FatFar * distance((m * vec4(Position, 1.)).xyz, Eye);
    vec4 w = m * vec4(Position + n * fat, 1.);
    vN = mat3(m) * n;
    vV = Eye - w.xyz;
    vO = Position;
    vC = Color;
    vF = UV0;
    gl_Position = ProjMat * ModelViewMat * Model * w;
}
