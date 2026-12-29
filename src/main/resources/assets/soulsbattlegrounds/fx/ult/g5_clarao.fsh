#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform float uId; in vec3 vO,vW; out vec4 o; void main(){ float r=length(vO); vec3 c=mix(vec3(1.7,1.6,1.3),vec3(1.4,.75,.12),smoothstep(.55,1.2,r)); c=mix(c,vec3(1.1,.12,.08),smoothstep(1.2,2.2,r)); float a=1.-smoothstep(.5,1.,uId); o=vec4(c*a,a); }
