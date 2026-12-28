#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
 in vec2 vP; uniform float uA,uT; out vec4 o; void main(){ float r=length(vP); float n=smoothstep(.115,.075,r), h=pot(max(0.,1.-r),3.2); float cz=(exp(-abs(vP.y)*46.)*exp(-abs(vP.x)*4.5)+exp(-abs(vP.x)*46.)*exp(-abs(vP.y)*4.5))*(.75+.25*sin(uT*23.))*smoothstep(1.,.4,r); vec3 c=vec3(1.)*n*1.5+vec3(1.,.6,.9)*(h*.6+cz*.8); o=vec4(c*uA,n*uA); }
