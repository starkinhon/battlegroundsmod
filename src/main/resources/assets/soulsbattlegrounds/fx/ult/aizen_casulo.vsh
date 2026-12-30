#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The cocoon of white silk (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec3 aC,aS,aN; uniform float uQb; out vec3 vR,vW,vN; flat out vec2 vS; out float vB; vec3 gira(vec3 v,vec3 k,float a){ return v*cos(a)+cross(k,v)*sin(a)+k*dot(k,v)*(1.-cos(a)); }
float per(float y){ float k=y/1.50; return sqrt(max(1.-k*k*.985,.0))*(1.-.12*k); } vec3 dobra(vec3 p){ float a=p.x/0.86, r=(0.86+p.z)*per(p.y); float f=.020*sin((p.y*3.3333+a/3.14159)*6.2832)*per(p.y); return vec3(sin(a)*(r+f),p.y+1.30,cos(a)*(r+f)); }
void main(){ vS=aS.xz; vB=aS.y; vec3 q=dobra(position), c=dobra(vec3(aC.xy,0.)); vR=vec3(position.x/0.86,position.y,position.z); float s=aS.x, a0=position.x/0.86, sl=.62*position.y/1.50; vec3 n=normalize(vec3(sin(a0),sl,cos(a0)))*(aN.z==0.?1.:aN.z); vec3 fo=normalize(vec3(sin(aC.x/0.86),.15,cos(aC.x/0.86))), k=normalize(cross(fo,vec3(.2*s,1.,.1))+.4*(vec3(h1(vec3(s*91.,1.,2.)),h1(vec3(s*37.,5.,1.)),h1(vec3(s*53.,3.,7.)))-.5)), p=q-c;
 if(uQb>0.){ float e=uQb; c+=fo*(2.4+6.5*s*s)*(1.-exp(-e*2.2))/2.2*1.6; c.y+=(1.6+3.4*h1(vec3(s*17.,4.,1.)))*e-2.1*e*e; c.xz+=vec2(sin(e*3.+s*20.),cos(e*2.6+s*31.))*.35*e; float an=e*(1.4+4.*h1(vec3(s*29.,1.,6.))); p=gira(p,k,an); n=gira(n,k,an); c.y=max(c.y,.05-2.*ss(.0,.1,e)); p*=1.-ss(1.1+.9*s,1.9+.9*s,e); }
 vW=c+p; vN=n; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
