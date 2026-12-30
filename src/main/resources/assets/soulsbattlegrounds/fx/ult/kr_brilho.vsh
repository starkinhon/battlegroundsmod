#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The glare itself, with no edge (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
uniform vec3 uCam;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform vec3 uC; uniform float uTam; out vec2 vQ; void main(){ vec3 d=normalize(uCam-uC),x,y; eixos(d,x,y); vQ=position.xy; gl_Position=uTam<.01?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(uC+(x*position.x+y*position.y)*uTam,1.); }
