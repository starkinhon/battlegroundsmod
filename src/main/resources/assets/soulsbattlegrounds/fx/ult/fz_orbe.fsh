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
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 pinta(float h){ if(uPal==1) return cinco(vec3(.085,.008,.13),vec3(.33,.03,.52),vec3(.62,.10,.86),vec3(.90,.44,1.02),vec3(1.12,.98,1.14),h); if(uPal==2) return cinco(vec3(.60,.11,.01),vec3(.95,.31,.015),vec3(1.02,.57,.04),vec3(1.06,.83,.22),vec3(1.16,1.08,.82),h); if(uPal==3) return cinco(vec3(.26,.01,.17),vec3(.80,.06,.52),vec3(1.02,.26,.80),vec3(1.06,.68,.97),vec3(1.14,1.05,1.12),h); if(uPal==5) return cinco(vec3(.34,.00,.20),vec3(.80,.02,.42),vec3(1.03,.22,.66),vec3(1.06,.66,.93),vec3(1.15,1.05,1.12),h); if(uPal==6) return cinco(vec3(.045,.004,.085),vec3(.15,.015,.27),vec3(.62,.03,.52),vec3(1.06,.34,.82),vec3(1.16,.98,1.10),h); if(uPal==7) return cinco(vec3(.24,.012,.02),vec3(.68,.05,.015),vec3(1.02,.27,.015),vec3(1.08,.64,.10),vec3(1.18,1.04,.66),h);
if(uPal==4) return cinco(vec3(.50,.46,.62),vec3(.68,.65,.80),vec3(.83,.81,.93),vec3(.95,.94,1.02),vec3(1.06,1.05,1.10),h); return cinco(vec3(.11,.02,.32),vec3(.27,.06,.72),vec3(.50,.22,1.),vec3(.78,.60,1.04),vec3(1.10,1.05,1.14),h); }
uniform mat4 viewMatrix;
uniform int uEst; uniform float uFora,uDentro; uniform mat4 projectionMatrix; in vec3 vW; flat in vec4 vO,vS; out vec4 o; mat2 gi(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
void main(){ vec3 rd=normalize(vW-uCam), oc=vO.xyz-uCam; float r=vO.w, tb=dot(oc,rd); vec3 q=(rd*tb-oc)/r; float p=length(q), px=max(fwidth(p),.004), a=vS.y, s=vS.x*17.; vec4 c=vec4(0.); float prof=tb;
 if(p<1.+px){ float z=sqrt(max(1.-p*p,0.)); vec3 n=q-rd*z; prof=tb-z*r*(1.-2.*uDentro); vec3 g=n; g.xz=gi(a*.9)*g.xz; g.xy=gi(.6)*g.xy; vec3 m=q*.75-rd*z*.25; m.xz=gi(-a*1.4)*m.xz; float h;
  if(uEst==0){ float w=gn(g*1.4+s); float n1=abs(gn(g*2.1+w*.8+s+a*.25))*2.5, n2=abs(gn(m*4.2+s-a*.4))*2.5; h=.13+.98*pot(z,2.4)+(.30-n1)*.52*(1.-.55*z)+(.35-n2)*.20; h=min(h,mix(h,.12,ss(.34,.0,z)*.8)); }
  else if(uEst==1){ vec3 di=q/max(p,.02); float ra=gn(di*2.3+vec3(s,a*.5,0.)), rb=gn(di*6.2+vec3(a*.9,s,2.)); float est=.36+.34*ra+.16*rb; float w=gn(g*1.2+s)*.9; float n1=abs(gn(g*1.7+w+a*.12))*2.4, n2=abs(gn(m*3.3+w-a*.25))*2.4; h=.42+(.42-n1)*.30+(.4-n2)*.22+.38*ss(1.,.15,p); h=mix(h,1.2,ss(.10,-.14,p-est)); h+=.28*exp(-max(p-est,0.)*7.); float be=.90+.10*gn(di*3.1+vec3(0.,s,a*.7)); h=mix(h,-.05+.14*n1,ss(be-.09,be+.015,p)); }
  else if(uEst==3){ float w=gn(g*1.5+s)*.8; float n0=gn(g*2.3+w+a*.10), qd=floor(uT*12.)*.37; float v1=abs(gn(g*2.1+w*1.1+vec3(s,qd*.12,0.))), v2=abs(gn(g*4.4-w+vec3(qd*.2,s,3.))); float m1=ss(-.05,.22,gn(g*1.5+vec3(qd,s,1.))), m2=ss(.05,.30,gn(g*2.1+vec3(s,qd,7.))); float ve=max(ss(.085,.018,v1)*m1,ss(.070,.016,v2)*m2*.92); h=.11+.17*n0+.10*w; h+=.34*exp(-v1*13.)*m1+.18*exp(-v2*15.)*m2; h=mix(h,1.02,ve); h=mix(h,.60,ss(.30,.10,z)*.8); }
  else if(uEst==5){ float w=gn(g*2.+s)*.5; h=.18+1.05*ss(.22,.72,z+w*.10); }
  else if(uEst==4){ h=0.; }
  else { float w=gn(g*2.2+s)*.7; float n1=gn(g*4.6+w+a*.12), n2=gn(g*10.5+w*2.-a*.2), n3=abs(gn(m*3.+a*.15))*2.; h=.36+n1*.62+n2*.46+(.4-n3)*.16; h+=1.3*pot(z,11.)+.26*pot(z,3.5)-.04; h=max(h,ss(.30,.13,z)*.98); }
  h+=vS.z; c=vec4(pinta(max(h,.0)),1.)*ss(1.+px,1.-px,p);
  if(uEst==4){ vec3 di=q/max(p,.02); float j=gn(di*9.+vec3(s,a,0.))*.6+gn(di*21.+vec3(0.,s,a*1.7))*.5; float be=ss(.90+.10*j,.97+.05*j,p); float vi=.5+.5*gn(n*3.+vec3(0.,-a,s)); vec4 mi=vec4(mix(vec3(.92,.80,1.05),vec3(1.10,1.02,1.12),vi),1.)*(.20+.34*pot(p,5.))*clamp(vS.z,0.,1.); vec4 bo=vec4(pinta(.34+.30*j),1.)*clamp(vS.z*1.6,0.,1.); c=mix(mi,bo,be)*ss(1.+px,1.-px,p); } }
 if(p>1.-px){ prof+=uDentro*.2*r; float d=p-1., lim=uFora*.94-1.; vec3 di=q/p; float L, k=0., h=.3; float some=ss(lim,lim*.55,d);
  if(uEst>=3){ float j=max(gn(di*7.+vec3(s,a*.8,0.))*.7+gn(di*19.+vec3(a*1.3,s,2.))*.8+.35,0.); L=(uEst==4?.05:uEst==5?.16:.05)+(uEst==4?.17:uEst==5?.20:.20)*j*j; k=ss(px,-px,d-L)*(uEst==4?clamp(vS.z*1.6,0.,1.):1.); h=uEst==3?.62-.35*d/L:.42-.25*d/L; }
  else if(uEst==2){ float to=gn(di*2.6+vec3(s,a*.35,0.)); vec3 e=di*(8.5-d*6.)+vec3(gn(di*4.+d*5.)*.9,-a*.9,s); float f=abs(gn(e)), f2=abs(gn(e*1.9+5.)); L=.10+.42*max(to+.18,0.); float ab=1.-d/max(L,.02); k=max(ss(.115,.03,f)*ss(.0,.25,ab),ss(.10,.03,f2)*ss(.35,.7,ab)); k=max(k,ss(.055,.02,d+gn(di*13.+a)*.03)); h=.86-.55*d/max(L,.05); }
  else { float to=gn(di*2.4+vec3(s,-a*.8,0.))*.8+gn(di*6.3+vec3(a,s,0.))*.4; L=(uEst==1?.045:.13)+(uEst==1?.10:.30)*max(to+.12,0.); k=ss(px,-px,d-L*vS.w)*step(.02,vS.w); h=uEst==1?.02:.36-.30*d/max(L,.02); }
  k*=some; float gl=pot(clamp(1.-d/lim,0.,1.),2.6)*(uEst==2?.62:.40)*min(vS.w,1.); if(uEst==4) gl*=.5*clamp(vS.z,0.,1.); vec3 gc=pinta(uEst==2||uEst==5?.34:uEst==3?.40:.31); vec4 e=vec4(gc*gl,gl*.86); e=mix(e,vec4(pinta(max(h,0.)),1.),k); c+=e*(1.-c.a); }
 if(c.a<.004) discard; vec4 cp=projectionMatrix*viewMatrix*vec4(uCam+rd*max(prof,.1),1.); gl_FragDepth=clamp(cp.z/cp.w*.5+.5,0.,1.); o=c; }
