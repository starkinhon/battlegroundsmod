#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform float uDia;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ki(float h){ vec3 k=mix(vec3(.98,.46,.05),vec3(1.02,.80,.20),ss(.12,.30,h)); k=mix(k,vec3(1.05,.97,.60),ss(.38,.56,h)); return mix(k,vec3(1.10,1.08,1.03),ss(.66,.84,h)); }
flat in vec3 vC; in vec3 vQ,vW; flat in vec2 vI; out vec4 o; void main(){ vec3 n=normalize(cross(dFdx(vW),dFdy(vW))); float l=dot(n,normalize(vec3(-.4,.85,-.3))); l=l>.35?1.:l>-.1?.62:.30; vec3 c=mix(vC*vec3(.46,.38,.34),vC*.95,l)*(.86+.28*vI.y)*mix(vec3(1.),vec3(.34,.40,.58),(1.-uDia)); c=mix(c,ki(.45),exp(-vI.x*16.)*(1.-vQ.x)*.9); o=vec4(c,1.); }
