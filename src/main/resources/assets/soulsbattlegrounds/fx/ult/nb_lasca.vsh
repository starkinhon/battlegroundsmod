#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Black shards with a lit edge (from forja/nobara-remake by mod/extrair-nobara.js: change the page, not this file).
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
in vec4 iA,iB,iC; uniform float uK; out vec2 vP; out vec3 vW,vN; flat out vec4 vI; mat3 gir(vec3 e,float a){ float c=cos(a),s=sin(a),k=1.-c; return mat3(e.x*e.x*k+c,e.x*e.y*k+e.z*s,e.x*e.z*k-e.y*s,e.x*e.y*k-e.z*s,e.y*e.y*k+c,e.y*e.z*k+e.x*s,e.x*e.z*k+e.y*s,e.y*e.z*k-e.x*s,e.z*e.z*k+c); }
void main(){ float q=uK-iA.w, k=q/iB.w, s=iC.y*53.; vI=vec4(q,k,s,iC.z); vP=position.xy; vW=vec3(0.); vN=vec3(0.,1.,0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float f=(1.-exp(-q*4.5))/4.5; vec3 p=iA.xyz+iB.xyz*f-vec3(0.,iC.w*q*q*.5,0.); vec3 e=normalize(vec3(h1(vec3(s,1.,2.)),h1(vec3(s,3.,4.)),h1(vec3(s,5.,6.)))-.5); mat3 m=gir(e,s+q*(5.+9.*h1(vec3(s,7.,8.)))*exp(-q*1.1)); float a=atan(position.y,position.x), r=length(position.xy); float br=.55+.75*h1(vec3(floor((a+3.15)/6.2832*7.),s,1.)); vec3 l=vec3(position.xy*br*vec2(1.,.38+.5*h1(vec3(s,9.,1.))),0.); l.z=.18*sin(l.x*2.+s)*r; vN=m*vec3(0.,0.,1.); vW=p+m*l*iC.x*ss(0.,.06,k)*(1.-ss(.55,1.,k)); gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
