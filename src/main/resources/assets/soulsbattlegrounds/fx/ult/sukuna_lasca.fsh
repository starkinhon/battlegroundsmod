#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
 in vec2 vC; in float vF; out vec4 o; void main(){ float e=min(vC.x,1.); o=vec4(mix(vec3(.02,.018,.026),vec3(1.),max(step(e,.34),smoothstep(.75,1.,vF))),1.); }
