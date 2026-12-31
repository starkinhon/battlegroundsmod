#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The ult's thread of blood: two strands twisted, and the blow that runs along them (from forja/nobara-remake by mod/extrair-nobara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc; uniform vec3 uCam,uBola,uCorL; uniform sampler3D uN3; uniform int uCapa;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
vec3 en(float h,float p){ vec3 a=mix(vec3(.01,.12,.62),vec3(.42,.0,.02),p), b=mix(vec3(.02,.55,1.15),vec3(1.05,.015,.035),p), c=mix(vec3(.12,1.02,1.38),vec3(1.50,.09,.07),p), d=mix(vec3(1.25,1.75,1.85),vec3(1.85,.92,.66),p); vec3 k=mix(a,b,ss(0.,.34,h)); k=mix(k,c,ss(.30,.62,h)); return mix(k,d,ss(.68,1.05,h)); }
vec3 tin(float p){ return mix(vec3(.004,.010,.030),vec3(.026,.002,.006),p); }
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
float fim(vec3 w, vec3 e){ return 1.-smoothstep(.55,.95,abs(dot(normalize(w-uCam),normalize(e)))); } // olhado de ponta o clarão vira um disco: some
float meio(vec3 n, vec3 w, vec3 e){ vec3 rd=normalize(w-uCam), q=rd-e*dot(rd,e), m=normalize(n-e*dot(n,e)+1e-5); return abs(dot(m,q/max(length(q),1e-4))); }
uniform vec3 uA,uB; float r; uniform vec4 uFi; uniform vec2 uPu[3]; uniform float uK; in float iS; out vec3 vN,vW,vE; out float vU,vPu; void main(){ float u=position.x, a=position.y; vec3 d=uB-uA; float L=length(d); vec3 e=d/max(L,.001), X,Z; eixos(e,X,Z); vU=u; vE=e; float pt=ss(0.,.06,u)*ss(1.,.94,u), z=u*L; vPu=0.; for(int i=0;i<3;i++){ float x=(u-uPu[i].x)*L; vPu+=uPu[i].y*exp(-x*x*(x>0.?9.:.7)); }
 float an=z*4.2-uK*3.+iS*3.14159, am=(.036+.05*vPu+.012*sin(z*1.7+uK*4.))*pt; vec3 c=uA+d*u+(X*gn(vec3(z*.55,uK*.9,iS*.0+1.))+Z*gn(vec3(z*.55,uK*.9,6.)))*.10*pt*(1.+uFi.z*2.5); c.y-=.10*sin(3.14159*u)*(1.-uFi.z);
if(uCapa==2){
 r=.12+.09*min(vPu,1.4);
} else {
 c+=(X*cos(an)+Z*sin(an))*am; r=(.0145+.020*vPu)*(1.+.45*gn(vec3(z*5.-uK*8.,iS*9.,2.)));
}
 r*=ss(0.,.05,uFi.y-u)*uFi.w; vN=X*cos(a)+Z*sin(a); vW=c+vN*r; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
