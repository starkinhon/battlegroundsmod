#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform vec3 uCam,uA,uB; in vec3 vN,vW; out vec4 o;
void main(){ float f=abs(dot(normalize(vN),normalize(uCam-vW))); vec3 c=mix(uA,uB,smoothstep(.25,.5,f)); c=mix(c,vec3(1.7,1.6,1.35),smoothstep(.6,.75,f)); o=vec4(c,1.); }
