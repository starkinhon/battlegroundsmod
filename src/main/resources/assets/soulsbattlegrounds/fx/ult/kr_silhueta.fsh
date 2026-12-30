#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform vec3 uBola; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uSkin; uniform float uSil; in vec2 vUv; in vec3 vW,vN,vO; out vec4 o;
void main(){ vec4 t=texture(uSkin,vUv); if(t.a<.3) discard; vec3 n=normalize(vN), c=vec3(0.); vec3 L=normalize(uBola-vW); float lu=dot(n,L), tx=dot(t.rgb,vec3(.3,.55,.15)), ri=texture(uN3,vec3(vO.x*.55+vO.y*.10,vO.z*.55,vO.y*.035)).r-.5; vec3 az=mix(vec3(.07,.10,.50),vec3(.20,.27,.84),ss(.05,.55,tx+ri*.5)); c=mix(az,vec3(1.04,1.04,1.10),ss(.18,.30,lu*.8+ri*.9)); o=vec4(c*uSil,uSil); }
