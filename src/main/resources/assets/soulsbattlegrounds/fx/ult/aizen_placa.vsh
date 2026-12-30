#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Danku: the plate of blue light, its flower of eight petals and its shards (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec3 aC,aS,aN; uniform float uQb; out vec3 vL,vW,vN; flat out float vS; out float vB; vec3 gira(vec3 v,vec3 k,float a){ return v*cos(a)+cross(k,v)*sin(a)+k*dot(k,v)*(1.-cos(a)); }
void main(){ vL=position; vS=aS.x; vB=aS.y; vec3 c=vec3(aC.x,aC.y+2.20,2.3), p=position-vec3(aC.xy,0.), n=aN; float s=aS.x, dh=length(aC.xy-vec2(-0.25,-0.55)); vec3 k=normalize(vec3(h1(vec3(s*91.,1.,2.)),h1(vec3(s*37.,5.,1.)),h1(vec3(s*53.,3.,7.)))-.5); float e=uQb-dh*.035;
 if(e>0.){ vec2 fo=(aC.xy-vec2(-0.25,-0.55))/(dh+.3); c.xy+=fo*(1.2+2.6*s)*(1.-exp(-e*2.))*.7; c.z-=(1.2+3.6*h1(vec3(s*11.,2.,9.)))*exp(-dh*.45)*(1.-exp(-e*2.4))*.6; c.y+=(1.+2.4*h1(vec3(s*17.,4.,1.)))*e-5.2*e*e; float an=e*(2.+7.*h1(vec3(s*29.,1.,6.))); p=gira(p,k,an); n=gira(n,k,an); c.y=max(c.y,.05+.08*s); p*=1.-ss(.75+.6*s,1.3+.7*s,e); }
 vW=c+p; vN=n; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
