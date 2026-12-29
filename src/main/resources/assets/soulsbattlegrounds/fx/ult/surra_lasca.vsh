#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Black chips each blow throws in the air.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 aA; in vec4 aB; in vec4 aC; uniform float uTk; out float vS; vec3 gi(vec3 v, vec3 k, float a){ return v*cos(a)+cross(k,v)*sin(a)+k*dot(k,v)*(1.-cos(a)); }
void main(){ float q=uTk-aA.w, L=aC.w, u=q/L; float s=(u<0.||u>1.)?0.:1.-u*u; float w=(1.-exp(-q*.35))/.35; vec3 c=aA.xyz+aB.xyz*w+vec3(0.,-.0035*q*q,0.); vec3 k=normalize(aC.xyz-.5+1e-3); vec3 p=vec3(position.x*(1.+aC.x*1.4),position.y*.55,position.z*.3); p=gi(p,k,aC.y*20.+q*(.35+.5*aC.z)); vS=aC.x; gl_Position=projectionMatrix*viewMatrix*vec4(c+p*aB.w*s,1.); }
