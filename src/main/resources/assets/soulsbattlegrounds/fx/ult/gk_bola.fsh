#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; vec3 tons(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.08,.20,h)); k=mix(k,c,ss(.27,.39,h)); k=mix(k,d,ss(.50,.62,h)); return mix(k,e,ss(.76,.90,h)); }
vec3 ki(float h){ if(uPal==1) return tons(vec3(.27,.008,.02),vec3(.70,.035,.035),vec3(1.0,.19,.10),vec3(1.06,.60,.40),vec3(1.16,1.07,.99),h); if(uPal==2) return tons(vec3(.08,.30,.70),vec3(.20,.56,.96),vec3(.46,.82,1.04),vec3(.78,.96,1.07),vec3(1.12,1.14,1.14),h); return tons(vec3(.015,.09,.42),vec3(.03,.29,.88),vec3(.12,.62,1.02),vec3(.52,.90,1.06),vec3(1.12,1.13,1.14),h); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
const vec4 FORA=vec4(2.,2.,2.,1.);
uniform mat4 projectionMatrix,viewMatrix; uniform vec4 uO; uniform float uH,uK,uEst,uSo,uFo,uOn; in vec3 vW; out vec4 o; void main(){ if(gl_FrontFacing) discard; vec3 rd=normalize(vW-uCam), oc=uO.xyz-uCam; float r=uO.w, tb=dot(oc,rd); if(tb<0.) discard; vec3 q=(rd*tb-oc)/r; if(uOn>.001){ vec3 di=normalize(q); q/=1.+uOn*(gn(di*1.7+vec3(0.,-uK*.9,4.))*.8+gn(di*4.3+vec3(0.,-uK*1.7,0.))*.5); } float p=length(q), px=max(fwidth(p),.004); vec4 c=vec4(0.); float prof=tb-r*.9;
 if(p<1.+px){ float z=sqrt(max(1.-p*p,0.)); vec3 n=q-rd*z; float a=uK; mat2 m=mat2(cos(a*1.6),-sin(a*1.6),sin(a*1.6),cos(a*1.6)); vec3 g=n; g.xz=m*g.xz; vec3 g2=q*.6; g2.xy=m*g2.xy; float w=gn(g*1.3+a*.2)*.8; float s1=abs(gn(g*1.9+w))*2.4, s2=abs(gn(g2*3.4-w+a*.6))*2.4; float h,al=1.;
  if(uEst<.5) h=.18+1.05*ss(.12,.80,z)+(.4-s1)*.34*(1.-z)+(.4-s2)*.16; else { float nu=exp(-p*p*7.)*(1.+.25*sin(a*11.)); h=.16+.42*(1.-ss(.0,.5,z))*.6+.75*pot(clamp(1.-s1,0.,1.),2.6)+.55*pot(clamp(1.-s2,0.,1.),3.)*z+1.05*nu; h+=.75*ss(.17,.03,z)+.9*ss(.965,.985,dot(n,normalize(vec3(-.45,.75,-.45)))); al=clamp(.52+.5*h,0.,1.); }
  if(uOn>.001) h=max(h,.60+.5*z); h-=uSo*.5; c=vec4(ki(max(h,.03))*al,al)*ss(1.+px,1.-px,p); }
 float d=max((p-1.)/(uH-1.),0.); if(d<1.&&p>1.-px){ float g=pot(1.-d,2.8)*uFo; c+=vec4(ki(.42+.3*g)*g,g*.70)*(1.-c.a); } if(c.a<.004) discard; vec4 cp=projectionMatrix*viewMatrix*vec4(uCam+rd*max(prof,.1),1.); gl_FragDepth=clamp(cp.z/cp.w*.5+.5,0.,1.); o=c; }
