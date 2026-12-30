#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ki(float h){ vec3 k=mix(vec3(.98,.46,.05),vec3(1.02,.80,.20),ss(.12,.30,h)); k=mix(k,vec3(1.05,.97,.60),ss(.38,.56,h)); return mix(k,vec3(1.10,1.08,1.03),ss(.66,.84,h)); }
in vec3 vQ; flat in float vI; out vec4 o; void main(){ o=vec4(ki(1.12-.45*vI-.28*vQ.y*vQ.y-.22*abs(vQ.x)),1.); }
