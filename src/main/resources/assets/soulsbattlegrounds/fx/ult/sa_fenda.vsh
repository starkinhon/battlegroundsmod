#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A crack of the ground where the blocks are not to be broken (from forja/saitama-remake by mod/extrair-saitama.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 iC; in vec3 iN; uniform float uAb; out vec2 vQ; void main(){ float k=smoothstep(iN.z,iN.z+.8,uAb); vec2 q=position.xz*vec2(iN.x,iN.y*2.*k); float c=cos(iC.w), s=sin(iC.w); vQ=position.xz*2.; vec3 p=iC.xyz+vec3(c*q.x-s*q.y,0.,s*q.x+c*q.y); gl_Position=k<.01?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
