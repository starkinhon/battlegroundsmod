#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Crooked veins of energy running through the air (from forja/nobara-remake by mod/extrair-nobara.js: change the page, not this file).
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
in vec3 aN; in vec4 aS,aT; uniform float uK; uniform vec3 uO; out vec3 vN,vW,vE; out float vS; flat out vec4 vI; in vec3 aX; void main(){ float q=uK-aT.x, k=q/aT.z, s=aS.w*50.; vS=aS.x; vI=vec4(q/aT.y,ss(.30,1.,k),s,aT.w); vN=aN; vE=aX; vW=position; if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float w=aS.y*mix(1.,.55,vI.y)*(1.+.5*gn(vec3(vS*22.,s,3.)));
if(uCapa==2){
 w=w*4.5+.012;
}
 float tr=floor(uK*24.); vec3 j=vec3(gn(vec3(position*2.3+tr*.37)),gn(vec3(position*2.3+tr*.53+5.)),gn(vec3(position*2.3+tr*.29+9.)))*.045; vW=position+uO+j+aN*w; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
