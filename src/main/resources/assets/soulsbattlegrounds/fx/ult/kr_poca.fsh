#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform float uDia; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
vec3 ener(float h){ vec3 k=mix(vec3(1.05,.62,.04),vec3(1.50,1.12,.16),ss(.05,.38,h)); k=mix(k,vec3(1.95,1.80,.86),ss(.40,.70,h)); return mix(k,vec3(2.70,2.66,2.40),ss(.70,1.05,h))*mix(.60,.80,(1.-uDia)); }
in vec2 vQ; in vec3 vW; flat in vec2 vI; out vec4 o; void main(){ float k=vI.x, r=length(vQ); vec2 d=vQ/max(r,.02); float be=.60+.42*gn(vec3(d*1.5,vI.y))+.30*gn(vec3(d*4.2,vI.y+3.)); float n=gn(vec3(vQ*3.,vI.y+k*2.))*.5; float a=ss(be,be-.10,r)*ss(0.,.12,1.05-k*1.5+n-(1.-r)*k*.9); if(a<.01) discard; float h=.95-.55*ss(be-.45,be,r)-.55*k+n*.3; o=vec4(ener(h)*a,a*.80); }
