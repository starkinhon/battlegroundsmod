#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The air the punch pushes: long streaks running ahead, then it tears from the back.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix,modelViewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
uniform float uF,uS; out vec3 vP,vW,vN; void main(){ float z=(position.y+.5)*uF, r=max(.4,min(1.+.13*z,20.))*uS, a=atan(position.z,position.x); r*=1.+.05*sin(a*3.+z*.12); vec3 w=vec3(cos(a)*r-.12*step(z,4.),1.4+.05*z+sin(a)*r,z+.95); vP=vec3(a,z,r); vN=mat3(modelMatrix)*vec3(cos(a),sin(a),-.13); vec4 q=modelMatrix*vec4(w,1.); vW=q.xyz; gl_Position=projectionMatrix*viewMatrix*q; }
