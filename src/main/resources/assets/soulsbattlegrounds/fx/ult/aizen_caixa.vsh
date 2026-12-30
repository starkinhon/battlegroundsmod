#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Black Box: five plates already split into the pieces they break into (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec3 aC,aS,aN; in float aH; uniform vec4 uB; uniform float uQb; out vec3 vL,vW,vN; flat out vec3 vS; flat out float vF; vec3 gira(vec3 v,vec3 k,float a){ return v*cos(a)+cross(k,v)*sin(a)+k*dot(k,v)*(1.-cos(a)); }
void main(){ vS=aS; vF=aH; vec3 S=vec3(uB.w,uB.y,uB.w), c=aC*S, p=(position-aC)*S; vL=position*S; float s=aS.x; vec3 k=normalize(vec3(h1(vec3(s*91.,1.,2.)),h1(vec3(s*37.,5.,1.)),h1(vec3(s*53.,3.,7.)))-.5), fo=normalize(aN*0.+vec3(aC.x,(aC.y-.45)*.9,aC.z)+k*.5); vN=aN;
 if(uQb>0.){ float q=uQb, a=min(q/.10,1.), e=max(q-.10,0.); c*=1.-.26*a*a*(1.-ss(0.,.05,e)); float v=5.+11.*s*s+3.*h1(vec3(s*17.,2.,2.)); c+=fo*v*(1.-exp(-e*3.4))/3.4; c.y+=(1.6*e*(h1(vec3(s*71.,1.,1.))+.2))-2.2*e*e*step(.55,s); float an=e*(3.+9.*s)*exp(-e*.8); p=gira(p,k,an); vN=gira(aN,k,an); p*=(1.-ss(.30+.8*s,.75+1.3*s,e)); }
 vec3 w=vec3(uB.x,0.,uB.z)+c+p; vW=w; gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
