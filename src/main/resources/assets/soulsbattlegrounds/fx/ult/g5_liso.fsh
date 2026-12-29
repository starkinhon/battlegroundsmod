#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform vec3 uAmb; uniform float uDark;
 uniform vec3 uC; uniform float uBr2; in vec3 vN,vO; out vec4 o; void main(){ float l=.5+.5*dot(normalize(vN),normalize(vec3(-.4,.85,-.3))); l=floor(l*3.+.5)/3.; vec3 c=uC*mix(.74,1.06,l); if(uBr2>.5){ float d=vO.x+vO.y; c=mix(c,vec3(1.25),step(abs(d-.5),.32)+step(abs(d+.6),.13)); } o=vec4(c*mix(vec3(1.),uAmb*1.3,uDark*.7),1.); }
