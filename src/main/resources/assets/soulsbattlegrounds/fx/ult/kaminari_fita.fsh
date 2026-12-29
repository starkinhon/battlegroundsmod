#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
 in vec3 vL,vC; out vec4 o; void main(){ float a=abs(vL.x); float n=smoothstep(.34,.16,a), h=exp(-a*a*6.)*smoothstep(1.,.6,a); vec3 c=vec3(1.25,1.22,1.12)*n+vC*h*(1.-n); float al=max(n,h*.55)*vL.y; o=vec4(c*vL.y,al*.8); }
