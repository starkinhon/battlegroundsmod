#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
 in vec2 vP; in float vA,vS; out vec4 o; void main(){ float c=1.-vP.y*vP.y; float a=pot(max(c,0.),1.3)*(.55+.45*sin(vP.x*9.+vS))*vA*.6; if(a<.004) discard; o=vec4(mix(vec3(.55,.78,1.),vec3(.95,.99,1.),c)*a,a*.75); }
