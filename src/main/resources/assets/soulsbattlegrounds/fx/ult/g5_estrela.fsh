#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform vec3 uAmb; uniform float uDark;
 uniform vec3 uC; in vec3 vN; out vec4 o; void main(){ float l=.5+.5*dot(normalize(vN),normalize(vec3(-.4,.85,-.3))); l=floor(l*3.+.5)/3.; o=vec4(uC*mix(.72,1.18,l)*mix(vec3(1.),uAmb*1.3,uDark*.7),1.); }
