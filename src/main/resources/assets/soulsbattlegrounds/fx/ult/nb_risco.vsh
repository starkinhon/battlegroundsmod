#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Sparks of iron, drops of energy and drops of blood (from forja/nobara-remake by mod/extrair-nobara.js: change the page, not this file).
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
in vec4 iA,iB,iC; uniform float uK; out vec3 vN; out float vU; flat out vec3 vI; void main(){ float q=uK-iA.w, k=q/iB.w; vI=vec3(k,iC.y,iC.z*60.); vU=position.x; vN=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float dr=iC.y>2.5?1.2:4.; float f=(1.-exp(-q*dr))/dr; vec3 ve=iB.xyz*exp(-q*dr)-vec3(0.,iC.w*q,0.), p=iA.xyz+iB.xyz*f-vec3(0.,iC.w*q*q*.5,0.); float sp=length(ve); vec3 e=sp>.05?ve/sp:vec3(0.,1.,0.); vec3 X,Z; eixos(e,X,Z); float u=position.x, a=position.y; bool sa=iC.y>2.5; float L=sa?iC.x*(1.5+min(sp*.35,3.)):iC.x*(2.+min(sp*1.4,14.)); float r=iC.x*(sa?sqrt(max(sin(3.14159*pot(u,.55)),0.))*(1.+.3*gn(vec3(cos(a),sin(a),u*3.+vI.z))):(1.-u)*sqrt(ss(0.,.12,u)))*(1.-k*k); vN=X*cos(a)+Z*sin(a); gl_Position=projectionMatrix*viewMatrix*vec4(p-e*(u-.1)*L+vN*r,1.); }
