#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Loose petals (from forja/ino-remake by mod/extrair-ino.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }

// luz da mente: roxo fundo, lilás, branco estourado (passa de 1 de propósito, é o que brilha)
vec3 men(float h){ vec3 k=mix(vec3(.34,.12,1.02),vec3(.86,.44,1.52),ss(.05,.40,h)); k=mix(k,vec3(1.45,1.08,1.86),ss(.40,.70,h)); return mix(k,vec3(2.35,2.20,2.65),ss(.70,1.05,h))*mix(1.,.86,(1.-uDia)); }
mat2 gi2(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
vec3 girar(vec3 p, vec3 e, float a){ float c=cos(a), s=sin(a); return p*c+cross(e,p)*s+e*dot(e,p)*(1.-c); }
in vec4 iA,iB,iC,iD,iE; vec3 onde(float q){ float s=iD.w*50.; if(iE.w>.5){ float e=exp(-q*iC.y), k=(1.-e)/iC.y; float a=iE.x+iE.y*k*(1.+.2*sin(s)), r=iB.x+iE.z*k; return iA.xyz+vec3(cos(a)*r,iB.y+iB.z*k-.5*iC.z*q*q,sin(a)*r)+iC.w*.2*vec3(sin(q*3.+s),cos(q*2.3+s),sin(q*2.7+s*2.)); } float e=exp(-q*iC.y), k=(1.-e)/iC.y; vec3 p=iA.xyz+iB.xyz*k; p.y-=iC.z*(q-k)/iC.y; return p+iC.w*vec3(sin(q*2.6+s)-sin(s),.4*(sin(q*3.7+s*2.)-sin(s*2.)),cos(q*2.2+s)-cos(s))*.5; }
uniform float uK; out vec2 vQ; out vec3 vC,vW,vN; out float vA; void main(){ float q=uK-iA.w, k=q/iB.w, S=iD.w*50.; vQ=vec2(0.); vC=vW=vN=vec3(0.); vA=0.; if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 c=onde(q); float u=position.x, w=position.y; float la=.62*sin(3.14159*pot(u,.72))*(.9+.2*fract(S)); la=mix(la,.16*(1.-u)+la,.3); vec3 p=vec3(w*la,.32*(1.-w*w)*la+.42*u*u*(fract(S*3.)-.2),u-.5); vec3 e1=normalize(vec3(sin(S),cos(S*1.7),sin(S*2.3)+.2)); float g=S+q*(2.4+3.*fract(S*7.)); p=girar(p,e1,g); vec3 n=girar(vec3(-w*.6,1.,-.3),e1,g); float tam=iC.x*ss(0.,.10,k)*ss(1.,.80,k); c+=p*tam; vQ=vec2(u,w); vC=iD.rgb; vW=c; vN=normalize(n); vA=1.; gl_Position=projectionMatrix*viewMatrix*vec4(c,1.); }
