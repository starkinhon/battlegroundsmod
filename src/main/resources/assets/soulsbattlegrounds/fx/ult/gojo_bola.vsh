#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Red at his fingertip: a white-hot core with its whirl.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec4 uO; uniform float uLado2; out vec3 vW; void main(){ vec3 f=normalize(uCam-uO.xyz), x=normalize(cross(vec3(0.,1.,0.),f)), y=cross(f,x); vW=uO.xyz+(x*position.x+y*position.y)*uLado2; gl_Position=projectionMatrix*viewMatrix*vec4(vW+f*.05,1.); }
