#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The world loses its colour when she speaks (the page's uCinza and uDark), and goes dark when she looks through her rats (uCz.z),
// all but the red shapes of the living. Drawn before her pieces, which keep their colour.
uniform sampler2D uCena; uniform vec3 uCz; uniform float uClaro; in vec2 vT; out vec4 o;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
void main(){ vec3 c=texture(uCena,vT).rgb; float l=dot(c,vec3(.3,.55,.15)), viva=ss(.10,.30,c.r-max(c.g,c.b))*uCz.z;
 c=mix(c,vec3(l)*vec3(.95,.94,1.),max(uCz.x,.92*uCz.z)*(1.-viva)); c*=1.-.5*uCz.y; c*=mix(vec3(1.),vec3(1.02,1.,1.05)*uClaro,uCz.z*(1.-viva));
 c=mix(c,vec3(.006,.002,.004),.93*uCz.z*ss(.35,.85,length(vT-.5))*(1.-viva)); o=vec4(c,1.); }
