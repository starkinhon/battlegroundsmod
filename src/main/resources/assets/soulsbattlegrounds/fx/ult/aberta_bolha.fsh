#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GENERATED from the approved preview by forja/sukuna-aberta-v2/mod/extrair-aberta.js: change it there, not here.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
 in vec3 vN,vVi; in float vH; out vec4 o; void main(){ float f=1.-max(dot(normalize(vN),normalize(vVi)),0.); float a=.74+.24*smoothstep(.45,.75,f); vec3 c=mix(vec3(.7,.0,.02),vec3(.95,.06,.04),vH); o=vec4(c*a,a*.92); }
