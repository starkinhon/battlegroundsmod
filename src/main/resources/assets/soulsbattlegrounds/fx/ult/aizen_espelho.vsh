#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Kyoka Suigetsu: the image of him cracks and each shard takes its piece of it (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec3 aC,aS,aN; uniform float uQb; out vec3 vR,vW,vN; flat out vec3 vS; out float vB; flat out vec2 vP; vec3 gira(vec3 v,vec3 k,float a){ return v*cos(a)+cross(k,v)*sin(a)+k*dot(k,v)*(1.-cos(a)); }
vec3 dobra(vec3 p){ float a=p.x/0.74, r=0.74+p.z; return vec3(sin(a)*r,p.y+1.08,cos(a)*r); }
void main(){ vS=aS; vB=aS.y; vP=aC.xy; vec3 q=dobra(position), c=dobra(vec3(aC.xy,0.)); vR=q; float s=aS.x, a0=aC.x/0.74; vec3 fo=vec3(sin(a0),0.,cos(a0)); vec3 n=vec3(sin(a0),0.,cos(a0))*aN.z+vec3(cos(a0),0.,-sin(a0))*aN.x+vec3(0.,aN.y,0.); vec3 k=normalize(vec3(h1(vec3(s*91.,1.,2.)),h1(vec3(s*37.,5.,1.)),h1(vec3(s*53.,3.,7.)))-.5), p=q-c;
 if(uQb>0.){ float e=uQb, v=1.3+4.2*s*s; c+=fo*v*(1.-exp(-e*2.6))/2.6; c.y+=(1.2+2.6*h1(vec3(s*17.,4.,1.)))*e*(.4+.8*aC.y/2.4+.4)-4.6*e*e; c.x+=(h1(vec3(s*7.,9.,1.))-.5)*1.6*e; float an=e*(2.+8.*h1(vec3(s*29.,1.,6.))); p=gira(p,k,an); n=gira(n,k,an); float ch=.06+.1*s; if(c.y<ch){ c.y=ch; } p*=1.-ss(1.1+.7*s,1.6+.8*s,e); }
 vec3 w=c+p; vW=w; vN=n; gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
