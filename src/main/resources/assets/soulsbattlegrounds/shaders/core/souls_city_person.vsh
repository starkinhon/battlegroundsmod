#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The new Shibuya's crowd: everybody of one look in one draw (client/fx/cidade), the body and pieces of client/pedestre.

in vec3 Position;
in vec3 iN;
in vec2 iU;
in vec4 iC;
in vec4 iO;
in vec4 iM;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 Origem;
uniform sampler2D Sampler2;

out vec3 N;
out vec2 uv;
out float D;
flat out vec3 C;
flat out vec3 L;

void main() {
    // iC.a: the bone. 1 right arm, 2 left arm, 3 right leg, 4 left leg, 5 what the right hand carries. iM: stride, how much, light
    vec3 q = Position, n = iN;
    float k = iC.a, w = sin(iM.x) * iM.y, a = k < 0.5 ? 0.0 : k < 1.5 ? -w * 0.8 : k < 2.5 ? w * 0.8 : k < 3.5 ? w : k < 4.5 ? -w : -w * 0.25;
    if (iM.y > 1.5 && k > 0.5 && k < 2.5) {
        a = -2.7 + sin(iM.x * 1.3 + k) * 0.4;  // running scared, arms up
    } else if (iM.y > 1.5) {
        a *= 0.5;
    }
    if (k > 0.5) {
        float py = k > 2.5 && k < 4.5 ? 0.75 : 1.375, c = cos(a), s = sin(a);
        q.y -= py;
        q = vec3(q.x, q.y * c - q.z * s, q.y * s + q.z * c);
        n = vec3(n.x, n.y * c - n.z * s, n.y * s + n.z * c);
        q.y += py;
    }
    float c = cos(iO.w), s = sin(iO.w);
    vec3 p = iO.xyz + vec3(q.x * c + q.z * s, q.y, -q.x * s + q.z * c);
    N = vec3(n.x * c + n.z * s, n.y, -n.x * s + n.z * c);
    uv = iU;
    C = iC.rgb;
    L = texture(Sampler2, clamp((iM.zw + 0.5) / 16.0, 0.5 / 16.0, 15.5 / 16.0)).rgb;
    vec4 v = ModelViewMat * vec4(p + Origem, 1.0);
    D = length(v.xyz);
    gl_Position = ProjMat * v;
}
