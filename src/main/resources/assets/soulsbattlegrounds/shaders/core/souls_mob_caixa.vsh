#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The remade mobs' blows (client/luta/LutaFx), written from the approved preview by tools/mobs/remake/mod/shaders.py.

in vec3 Position, iX, iY, iZ, iO;
in vec3 iN;
in vec4 iC, iL;
uniform mat4 ModelViewMat, ProjMat;
uniform sampler2D Sampler2;
out vec3 vP, vN, vE;
flat out vec4 vC;
flat out vec3 vL;

void main() {
    vec3 w = iX * Position.x + iY * Position.y + iZ * Position.z + iO;
    vE = vec3(length(iX), length(iY), length(iZ));
    vP = (Position + .5) * vE;
    vN = normalize(iX * iN.x / max(vE.x * vE.x, 1e-6) + iY * iN.y / max(vE.y * vE.y, 1e-6) + iZ * iN.z / max(vE.z * vE.z, 1e-6));
    vE = iN;
    vC = iC;
    // iL: block light, sky light, a light of its own, white flash
    vL = iL.z > .5 ? vec3(-1.) : texture(Sampler2, clamp((iL.xy + .5) / 16., .5 / 16., 15.5 / 16.)).rgb;
    vL = iL.w > .5 ? vec3(2.) : vL;
    gl_Position = ProjMat * ModelViewMat * vec4(w, 1.);
}
