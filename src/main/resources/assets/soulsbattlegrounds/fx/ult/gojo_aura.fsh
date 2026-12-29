#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
 uniform float uF; uniform vec3 uC1,uC2; in vec2 vP; out vec4 o; void main(){ float r=length(vP); if(r>1.) discard; float k=1.-r, a=(k*k*k*.75+pot(k,7.)*.7)*uF; o=vec4(mix(uC1,uC2,k*k)*a,min(1.,a*1.05)); }
