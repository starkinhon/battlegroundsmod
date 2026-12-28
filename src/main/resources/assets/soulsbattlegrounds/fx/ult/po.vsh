#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Purple dust born where each block was erased.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix,modelViewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
in vec4 aP; in vec4 aV; out vec2 vP; out float vK,vC; uniform float uT,uTr; void main(){ float q=uTr-aP.w, k=q/(.7+aV.w*1.3); vK=k; vC=aV.w; vP=position.xy; float s=q>0.&&k<1.?(.07+.16*aV.w)*(1.-k):0.; float f=1.-exp(-q*2.2); vec3 w=aP.xyz+aV.xyz*f+vec3(sin(uT*3.+aV.w*40.)*.3,q*1.1,cos(uT*2.6+aV.w*31.)*.3); vec4 v=viewMatrix*vec4(w,1.); v.xy+=position.xy*s*2.; gl_Position=projectionMatrix*v; }
