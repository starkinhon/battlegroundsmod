#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Loose petals: thrown, held back by the air, gliding down to the ground under each (from forja/byakuya-remake by mod/extrair-byakuya.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }

// rosa dele: sombra de vinho, cerejeira, claro, branco que acende
vec3 sak(float h){ vec3 k=mix(vec3(.30,.03,.13),vec3(.96,.30,.55),ss(0.,.36,h)); k=mix(k,vec3(1.16,.70,.88),ss(.32,.66,h)); return mix(k,vec3(1.75,1.58,1.68),ss(.66,1.05,h)); }
// o kido: azul fundo, azul gelo, branco
vec3 kid(float h){ vec3 k=mix(vec3(.03,.09,.36),vec3(.30,.56,1.15),ss(0.,.4,h)); return mix(k,vec3(1.70,1.80,1.95),ss(.4,1.,h)); }
const vec3 SOL=vec3(-.654,.654,-.369);
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
float quad(float x){ return x*x; }
out vec2 vP; out vec3 vN,vW; flat out vec4 vS; flat out float vL;
void petala(vec3 c, vec3 d, vec4 s, float z, float gi, float solta, float luz){ vP=position.xy; vS=s; vL=luz; z*=ss(.35,2.6,length(c-uCam)); vec3 ax=normalize(s.xyz-.5+vec3(.013,.021,.008)); vec3 X=normalize(mix(d,ax,solta)+ax*.02), Y=normalize(cross(X,ax.yzx+vec3(.31,.11,.7))), Z=cross(X,Y); float a=gi*(2.2+5.*s.y)*(s.w>.5?1.:-1.)+s.z*40.+position.x*(s.w-.5)*1.3; vec3 y=Y*cos(a)+Z*sin(a), n=cross(X,y); float qx=position.x, qy=position.y, cu=.20+.55*s.x; vec3 p=c+(X*qx+y*qy*(.50+.30*s.w)+n*(cu*qy*qy+(s.z-.45)*.6*qx*qx))*z; vN=normalize(n-y*qy*cu*1.6-X*(s.z-.45)*1.2*qx); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
in vec4 iA,iB,iC; in vec4 iD; uniform float uK; uniform vec4 uRo; void main(){ float q=uK-iA.w, k=q/iB.w; vS=vec4(0.); vL=0.; if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float dr=iD.x, f=(1.-exp(-q*dr))/dr; vec3 p=iA.xyz+iB.xyz*f; float ca=iD.y*(q-(1.-exp(-q*1.6))/1.6); p.y-=ca; float so=1.-exp(-q*1.1); p.x+=so*.35*sin(q*1.9+iC.x*20.); p.z+=so*.35*cos(q*1.6+iC.y*20.);
 vec3 ve=iB.xyz*exp(-q*dr)-vec3(0.,iD.y*so,0.);
 if(uRo.z!=0.){ vec2 e=p.xz-uRo.xy; float R=length(e), a=uRo.z*q*q/(.5+q)*(1.+.4*iC.z), pu=1.-exp(-q*1.4); R=mix(R,uRo.w*(.55+.6*iC.w),pu*.8); float an=atan(e.y,e.x)+a; p.xz=uRo.xy+vec2(cos(an),sin(an))*R; ve+=vec3(-sin(an),0.,cos(an))*uRo.z*3.; }
 float ch=iD.w+.03+.03*iC.x, po=ss(ch+.12,ch,p.y); p.y=max(p.y,ch); ve=mix(ve,vec3(iC.x-.5,.02,iC.y-.5),po); float sp=length(ve); petala(p,ve/max(sp,.01),iC,iD.z*ss(0.,.05,q)*(1.-ss(.72,1.,k)),mix(q*2.4,2.,po),mix(.75,.25,min(sp*.12,1.)),-.45*iC.z*(1.-exp(-q*3.))+.5*exp(-q*9.)); if(po>.5){ vN=vec3(0.,1.,0.); } }
