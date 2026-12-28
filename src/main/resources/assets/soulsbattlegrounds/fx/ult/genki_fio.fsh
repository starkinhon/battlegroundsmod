#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
 in vec2 vP; in float vF,vI; in vec3 vCor; out vec4 o; void main(){ float a,k; if(vF>.5){ float r=length(vP); if(r>1.) discard; a=pot(1.-r,2.); k=smoothstep(.55,.2,r); } else { a=pot(1.-abs(vP.x),1.3)*pot(1.-vP.y,1.5)*.75; k=smoothstep(.6,0.,abs(vP.x))*(1.-vP.y); } o=vec4((vCor*a+vec3(1.)*k*.8)*vI,0.); }
