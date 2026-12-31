#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Threads of thought: a nerve of light and three fibres wound round it (from forja/ino-remake by mod/extrair-ino.js: change the page, not this file).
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
in vec4 iA,iB,iC,iD; uniform float uCas,uK; out vec3 vN,vW; out vec4 vQ; void main(){ vN=vW=vec3(0.); vQ=vec4(0.); float gr=iA.w, al=iB.w; if(gr<.004||al<.004){ gl_Position=vec4(2.,2.,2.,1.); return; } float fb=iD.x, sn=iD.y; vec3 ab=iB.xyz-iA.xyz; float L=length(ab), s=position.x*gr, f=position.y, S=iC.y*37.; float s2=sn>.0?(s<.5?s*(1.-sn):1.-(1.-s)*(1.-sn)):s;
 vec3 d=ab/max(L,.01), a,b; eixos(d,a,b); vec3 p=mix(iA.xyz,iB.xyz,s2); p.y-=iC.x*4.*s2*(1.-s2); float be=sin(3.14159*s2); p+=(a*gn(vec3(s2*L*.35,S,uK*.7))+b*gn(vec3(s2*L*.35,S+9.,uK*.6)))*.22*be*min(1.,L*.2); float chi=sn>0.?ss(.5,.12,abs(s-.5))*sn:0.; float an=s2*L*(1.5+.55*fb)+fb*2.1+S-uK*(1.6+.7*fb); float pu=exp(-pot((s2-iC.z)*max(L,2.)*1.5,2.)); float rh=fb<.5?0.:(.040+.030*fb)*pot(be,.5)*(1.+1.6*pu)*(1.+.6*gn(vec3(s2*L*.8,fb*7.,S))); an+=chi*9.*fb; p+=(a*cos(an)+b*sin(an))*(rh+chi*.55*(fb*.35+.3)); p+=vec3(0.,.5,0.)*chi*sin(s2*15.+uK*20.)*1.1;
 float w=iC.w*min(1.,.35+distance(iA.xyz,uCam)*0.+.09*distance(mix(iA.xyz,iB.xyz,s2),uCam))*(fb<.5?1.:.34)*(1.+.3*gn(vec3(s2*L*1.6-uK*4.,S,fb*3.)))*(1.+(fb<.5?1.9:.8)*pu); w*=ss(0.,.02,s2)*.6+.4; w*=ss(gr,gr-.02,s)*.7+.3+1.6*exp(-(gr-s)*L*3.)*step(gr,.995); w*=mix(1.,fb<.5?6.5:0.,uCas); vec3 n=a*cos(f)+b*sin(f); p+=n*w; vN=n; vW=p; vQ=vec4(s2*L,pu+1.4*exp(-(gr-s)*L*1.6)*step(gr,.995),al*(sn>0.?ss(0.,.03,abs(s-.5))*(1.-sn*sn):1.),fb); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
