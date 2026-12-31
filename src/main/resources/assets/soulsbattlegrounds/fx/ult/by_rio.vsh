#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The river: petals of steel swimming along a path in space, each its own blade (from forja/byakuya-remake by mod/extrair-byakuya.js: change the page, not this file).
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
uniform vec4 uP[40]; uniform vec3 uF[40]; uniform vec4 uC,uG; void cam(float s, out vec3 p, out vec3 t, out vec3 x, out vec3 y, out float r){ float f=clamp(s/uC.x,0.,.9999)*39.0; int i=int(f); float k=f-float(i); vec4 a=uP[i],b=uP[i+1]; p=mix(a.xyz,b.xyz,k); r=mix(a.w,b.w,k); vec3 t0=i>0?b.xyz-uP[i-1].xyz:b.xyz-a.xyz, t1=i<38?uP[i+2].xyz-a.xyz:b.xyz-a.xyz; t=normalize(mix(normalize(t0+1e-5),normalize(t1+1e-5),k)); x=mix(uF[i],uF[i+1],k); x=normalize(x-t*dot(x,t)); y=cross(t,x); }
in vec4 iA,iB; void main(){ float s=mod(iA.x*uC.w+uG.x*(.85+.3*iA.w),uC.w), len=uC.z-uC.y; if(s>uC.z&&s<uC.z+3.5) s=uC.z-1.7*fract(iA.y*13.7)*fract(iA.x*71.3); if(s>uC.z||s<uC.y||len<.05){ gl_Position=vec4(2.,2.,2.,1.); vS=vec4(0.); vL=0.; return; } vec3 p,t,x,y; float r; cam(s,p,t,x,y,r); float lo=step(.90,iA.w); float rr=r*(sqrt(iA.z)*(.72+.65*gn(vec3(s*.33,iA.y*3.,uG.x*.07)))+lo*(.5+1.2*fract(iA.w*57.))); float a=iA.y*6.2832+s*uG.z+uG.y*(.7+.6*iA.z); vec3 e=x*cos(a)+y*sin(a); vec3 c=p+e*rr; c.y+=lo*.3*sin(s*.9+iA.y*30.); vec3 d=normalize(t+cross(t,e)*rr*uG.z*.9+e*(iB.x-.5)*.5); float z=uG.w*(.55+.9*iB.w*iB.w+lo*.35)*ss(uC.y,uC.y+.5,s)*ss(0.,.10,len); petala(c,d,iB,z,uG.x*.55+iA.y*9.,.30+lo*.5,-clamp(.50*(.35-e.y)*sqrt(iA.z)+.45*gn(vec3(s*.5-uG.x*.1,iA.y*4.,2.)),0.,.7)*(1.-lo)); }
