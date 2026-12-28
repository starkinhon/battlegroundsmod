#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The column of reiatsu: ribbons of light climbing in a twist, torn at the edges.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix,modelViewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
out vec2 vP; out vec3 vW,vN; uniform float uW,uH; void main(){ vec3 p=position; float y=p.y+.5; float w=uW*(1.-.3*y)*(1.+.35*exp(-y*26.)); vP=vec2(atan(p.z,p.x),y); vec4 q=modelMatrix*vec4(p.x*w,y*uH-4.,p.z*w,1.); vW=q.xyz; vN=vec3(p.x,0.,p.z); gl_Position=projectionMatrix*viewMatrix*q; }
