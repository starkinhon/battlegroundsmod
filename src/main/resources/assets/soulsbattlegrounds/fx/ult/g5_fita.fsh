#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
in vec3 vL,vC; out vec4 o; void main(){ float a=abs(vL.x); if(vL.z>.5){ float k=smoothstep(1.,.35,a)*vL.y; o=vec4(vC*k,k*.8); return; } float n=smoothstep(.36,.27,a), h=smoothstep(1.,.42,a); vec3 c=mix(vC*1.25,vec3(.015,.0,.02),n); float al=max(n,h*h*.9)*vL.y; o=vec4(c*al,al); }
