#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Her eyes on the face of whoever she controls, in the skin's own pixels (from forja/makima-remake by extrair-makima.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in mat4 instanceMatrix; in vec2 iC; out vec2 vQ; out vec3 vW; flat out vec2 vA; void main(){ vQ=position.xy; vA=iC; vec4 w=instanceMatrix*vec4((position.x-.5)*2.+iC.y,(position.y-.5)*2.,0.,1.); vW=w.xyz; gl_Position=iC.x<.01?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*w; }
