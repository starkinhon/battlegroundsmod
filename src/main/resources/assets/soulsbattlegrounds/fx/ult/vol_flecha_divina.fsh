#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The burst that takes the expansion: a shell of fire torn by bubbles, the flood in front of it, the pillar, the arcs (from forja/sukuna-remake by extrair-mod.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float raio(out vec3 rd){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; if(z>=1.) return 1e4; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); return length((uIV*vec4(v.xyz/v.w,1.)).xyz-uCam); }
float grao(){ return fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); }
void sai(vec3 acc, float T){ o=vec4(mix(acc,vec3(dot(acc,vec3(.3,.55,.15))),uCinza),1.-T); }
vec3 pinta(float h){ vec3 c=vec3(.27,.014,.016); c=mix(c,vec3(.80,.085,.018),ss(.09,.13,h)); c=mix(c,vec3(.98,.36,.03),ss(.29,.33,h)); c=mix(c,vec3(1.04,.70,.12),ss(.52,.56,h)); return mix(c,vec3(1.16,1.04,.70),ss(.80,.84,h)); }
uniform float uChao;
uniform vec4 uCu,uCv,uCw,uPl,uSu,uBo[11]; uniform float uBq[11]; uniform float uMorre;
// uCw = casca escura, luz nas fendas, casca abrindo, raios | uPl = altura do pilar, grossura, força, tampa | uSu = raio da enxurrada, altura, força
float corpo(vec3 p, out float ht, out float vi){ float a=length(p)-.93, b=9.; ht=0.; for(int i=0;i<11;i++){ if(uBo[i].w<.02) continue; float d=length(p-uBo[i].xyz)-uBo[i].w; if(d<a){ b=a; a=d; ht=uBq[i]; } else b=min(b,d); } vi=b-a; float h=max(.09-vi,0.)/.09; return a-h*h*.022; }
float forma(vec3 p, out float ht, out float vi, out float n1, out float n2){ float d=corpo(p,ht,vi); n1=0.; n2=0.; if(d>.26+.55*uCw.z) return d-.15-.5*uCw.z; vec3 g=vec3(p.x,p.y*.72-uCv.x*.13,p.z); n1=gn(g*2.3)*.66+gn(g*5.1+3.)*.36; g=vec3(p.x*9.,p.y*5.2-uCv.x*1.15,p.z*9.); n2=gn(g+n1*1.4)*.62+gn(g*2.2+n1*2.)*.40; float jz=0.; if(uCw.z>0.){ vec3 u=normalize(p); jz=uCw.z*.42*pot(max(1.-abs(gn(u*2.7+7.)*2.1),0.),2.)*(1.+.8*n1); } return d-jz-n1*.075-n2*(.030+.045*ss(.35,1.1,p.y)); }
void main(){ vec3 rd; float cena=raio(rd); if(rd.y<0.&&uCam.y>uChao) cena=min(cena,(uCam.y-uChao+1.5)/-rd.y); o=vec4(0.); float R=uCu.w; vec3 C=uCu.xyz, oc=(uCam-C)/R; float ht,vi,n1,n2; float g=grao(), T=1., te=1e5; vec3 acc=vec3(0.);
 if(corpo(oc,ht,vi)<.02){ // dentro: parede de chama correndo em volta de quem olha
  vec3 e=rd*1.9; float q=fbm3(vec3(e.x*1.5,e.y*.9-uCv.x*1.6,e.z*1.5)), q2=gn(vec3(e.x*4.4,e.y*1.7-uCv.x*3.1,e.z*4.4)+q*2.); float h=.52+q*.85+q2*.42+.16*uCv.z, a=ss(0.,R*.10,cena)*.4+.6; if(uMorre>0.){ float x=(q*1.15+q2*.55)*(1.-.6*uMorre*uMorre)-rd.y*.45+.95-uMorre*2.6; if(x<0.) return; h-=.62*uMorre+.35*ss(.22,0.,x); a=mix(a,1.,ss(0.,.25,uMorre)); } o=vec4(pinta(clamp(h,.03,1.1)),a); o.rgb*=o.a; return; }
 float ce=cena/R, b=dot(oc,rd), h=b*b-dot(oc,oc)+2.1+1.3*uCw.z; float perto=9.;
 if(h>0.){ h=sqrt(h); float t=max(-b-h,0.)+g*.01, t1=min(-b+h,ce); bool ac=false; for(int i=0;i<34;i++){ if(t>t1) break; float f=forma(oc+rd*t,ht,vi,n1,n2); perto=min(perto,f); if(f<.003){ ac=true; break; } t+=max(f*.74,.004); }
  if(ac){ te=t*R; vec3 p=oc+rd*t, u=normalize(p); float x0,x1; vec2 e=vec2(.01,0.); float d0=corpo(p,x0,x1); vec3 n=normalize(vec3(corpo(p+e.xyy,x0,x1)-d0,corpo(p+e.yxy,x0,x1)-d0,corpo(p+e.yyx,x0,x1)-d0)); float fr=max(dot(n,-rd),0.);
   float vv=1.-abs(gn(u*3.1+vec3(0.,-uCv.x*.09,n1*.5))*1.7), v2=1.-abs(gn(u*8.3+vec3(n1,-uCv.x*.16,0.))*1.9), veia=pot(max(vv,0.),5.)*.62+pot(max(v2,0.),6.)*.34;
   float k=.24+n1*.46+n2*.44+veia*.9+ht*.62+pot(fr,3.)*.34*uCv.z+.30*uCv.z*ss(.45,-.05,p.y); k-=.40*exp(-vi*16.)+.26*ss(.34,.0,fr);
   k=mix(k,min(k,.05+.10*n1+.12*n2)+(pot(max(vv,0.),9.)+pot(max(v2,0.),10.)*.6)*(.30+1.5*uCw.y),uCw.x); // a casca esfria e só as fendas ficam acesas
   if(uCw.z>0.){ float x=n1*1.0+n2*.35+pot(max(vv,0.),4.)*.55-.9+uCw.z*1.45; if(x>0.){ float jr=gn(vec3(u*6.5-u*uCv.x*.2))*.7+gn(vec3(u.x*15.,u.y*7.-uCv.x*2.4,u.z*15.))*.5; k=.40+.42*n1+.55*n2+jr*.75+.55*pot(fr,3.)-.35*ss(1.05,1.5,length(p)); } else k+=.9*ss(-.10,0.,x); }
   float ra=uCv.y; if(ra>0.){ float x=n1*.9+n2*.9+u.y*.25-.55+ra*1.7; if(x>.62){ ac=false; te=1e5; } k+=.4*ss(.40,.62,x); }
   if(ac){ T=0.; acc=pinta(clamp(k,.02,1.2)); } } }
 // a enxurrada: parede baixa de fogo que corre pelas ruas na frente dela
 if(uSu.z>.01&&rd.y<.25){ float Rs=uSu.x/R, H=uSu.y/R, mt=min(ce,te/R); float bb=dot(oc.xz,rd.xz), aa=dot(rd.xz,rd.xz), rr=Rs*1.08, hh=bb*bb-aa*(dot(oc.xz,oc.xz)-rr*rr); if(hh>0.){ hh=sqrt(hh); float t=max((-bb-hh)/aa,0.), t1=min((-bb+hh)/aa,mt); if(rd.y<0.) t=max(t,(H*1.9-oc.y)/rd.y); for(int i=0;i<26;i++){ if(t>t1) break; vec3 p=oc+rd*t; float L=length(p.xz); vec2 v=p.xz/max(L,.01); vec3 w=p*R; float m=gn(vec3(w.x*.035,w.y*.022-uCv.x*1.5,w.z*.035)), m2=gn(vec3(w.x*.11,w.y*.05-uCv.x*2.8,w.z*.11)); float al=H*(.75+.9*m+.35*m2+.45*gn(vec3(v*3.,uCv.x*.7))); float f=max(abs(L-Rs+p.y*.35)-(.055+H*.35)*(1.-clamp(p.y/max(al,.001),0.,1.)*.75),p.y-al); if(f<.003){ float k=.80-.75*clamp(p.y/max(al,.001),0.,1.)+m*.45+m2*.45; k*=uSu.z; if(k>.05){ T=0.; te=t*R; acc=pinta(clamp(k,.02,1.1)); } break; } t+=max(f*.55,.006); } } }
 // o pilar: um jato que sobe reto e fura o céu, com a tampa se abrindo em cima
 if(uPl.z>.01){ vec3 q=uCam-C; float aa=max(dot(rd.xz,rd.xz),1e-4), t=-dot(q.xz,rd.xz)/aa; if(t>0.&&t<min(cena,te)){ vec3 p=q+rd*t; float lado=dot(p.xz,normalize(vec2(-rd.z,rd.x))), y=p.y; if(y>0.&&y<uPl.x*1.25){ float yy=y/uPl.x, tp=ss(.62,1.,yy); float m=gn(vec3(lado*.035+3.,y*.013-uCv.x*2.6,uCv.x*.4))*.62+gn(vec3(lado*.10,y*.034-uCv.x*5.2,2.))*.42; float w=uPl.y*(.62+1.6*exp(-yy*7.)+uPl.w*tp*tp*3.2)*(1.+.55*m)*sqrt(max(1.-pot(yy,6.),0.)); float x=abs(lado)/max(w,.01); float k=1.12-.95*x*x+m*.55-.55*tp*uPl.w; k-=(1.-uPl.z)*1.3; if(x<1.&&k>.04){ T=0.; te=t; acc=pinta(clamp(k,.02,1.2)); } } } }
 // arcos de luz curvos em volta dela, cada um num plano, com começo e fim próprios; nascem na casca e chicoteiam pra fora
 vec3 ob=oc*R; for(int i=0;i<7;i++){ float s=float(i); vec3 N=normalize(vec3(-.74,.26,-.60)+.55*vec3(sin(s*2.4+.5),sin(s*1.7+1.),cos(s*3.1))); float dn=dot(N,rd); if(abs(dn)<1e-4) continue; float t=-dot(N,ob)/dn; if(t<0.||t>min(cena,te)) continue; vec3 p=ob+rd*t; if(p.y<-1.) continue; float r=length(p)/R, vi2=fract(uCv.x*(.42+.05*s)+s*.37), ri=1.02+.42*pot(vi2,.7); vec3 X=normalize(cross(N,vec3(.3,.1,1.))), Y=cross(N,X); float a=mod(atan(dot(p,Y),dot(p,X))-s*1.9-uCv.x*(.5+.12*s),6.28318); float L=(1.7+.8*sin(s*5.))*uCv.w*sin(3.1416*pot(vi2,.6)); float u=a/max(L,.01); if(u>1.) continue; float w=.030*pot(sin(3.14159*pot(u,.7)),1.3)*(1.+.5*gn(vec3(a*3.,s,uCv.x)))*(1.-vi2*.5);
  float q=abs(r-ri-.05*sin(u*3.1416)-.02*gn(vec3(a*2.5,s*4.,uCv.x)))/max(w,1e-4); if(q<1.&&w>.003){ T=0.; acc=pinta(mix(.95,.16,q*q)); } }
 // a luz que vaza quando a casca racha: feixes presos nela, saindo do centro
 if(uCw.w>.01&&T>.5){ vec3 ax=normalize(-oc), X=normalize(cross(ax,vec3(0.,1.,0.))), Y=cross(X,ax); vec2 v=vec2(dot(rd,X),dot(rd,Y)); float L=length(oc)*length(v)/max(dot(rd,ax),.05), an=atan(v.y,v.x); vec2 q=vec2(cos(an),sin(an)); float f=gn(vec3(q*3.6,uCv.x*.5))*.8+gn(vec3(q*9.5,uCv.x*.8+4.))*.6+gn(vec3(q*24.,2.))*.25; float k=ss(-.15,.75,f)*exp(-max(L-.9,0.)*1.9)*uCw.w*step(dot(oc,oc),te*te/R/R)*ss(.7,1.6,cena/R); acc=vec3(1.0,.46,.12)*k*.9; T=1.-k*.45; }
 sai(acc,T); }
