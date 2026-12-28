#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
 in vec2 vL; uniform float uA; out vec4 o; void main(){ float a=abs(vL.x); float n=smoothstep(.52,.42,a), h=exp(-a*a*5.); vec3 c=vec3(1.,.13,.1)*h*(1.-n)*1.1+vec3(.02,0.,.01)*n; float al=max(n,h*.35)*uA*vL.y; o=vec4(c*al,al); }
