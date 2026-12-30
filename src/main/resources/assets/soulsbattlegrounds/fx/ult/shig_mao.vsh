#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Shigaraki's hands: dry cream skin, nails, knuckles, tendons; uFecha closes the fingers, uDis takes it apart in plates (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 normal; uniform mat4 modelMatrix;
in vec4 aQ; in vec3 aP2,aN2; uniform float uSem,uFecha,uDobra; out vec3 vN,vW,vP; out vec4 vQ; out float vAO; flat out float vS; void main(){ vec4 w=modelMatrix*vec4(mix(position,aP2,uFecha),1.); float bz=min(position.z,0.); w.y-=uDobra*bz*bz; vW=w.xyz; vN=normalize(mat3(modelMatrix)*mix(normal,aN2,uFecha)); vP=position; vQ=aQ; vS=uSem; vAO=1.; gl_Position=projectionMatrix*viewMatrix*w; }
