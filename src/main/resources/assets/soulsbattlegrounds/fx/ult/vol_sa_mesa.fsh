#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Earth pouring off the slab, then the wall of dust when it lands (from forja/saitama-remake by mod/extrair-saitama.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;
vec4 nz(vec3 p){ return texture(uN3,p); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 vapor(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.50,.57,.67),vec3(.80,.86,.92),ss(.05,.5,s)),vec3(1.03,1.03,1.01),ss(.5,.95,s)); }
vec3 terra(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.33,.27,.21),vec3(.68,.59,.47),ss(.05,.5,s)),vec3(.98,.93,.82),ss(.5,1.,s)); }
void fatia(float o,float d,float a,float b,inout float t0,inout float t1){ d=abs(d)<1e-5?1e-5:d; float u=(a-o)/d, v=(b-o)/d; t0=max(t0,min(u,v)); t1=min(t1,max(u,v)); }
uniform vec4 uMe; void recorta(vec3 rd, inout float t0, inout float t1){ float B=step(.0001,uMe.z); fatia(uCam.y,rd.y,mix(-13.,-2.,B),mix(70.,34.,B),t0,t1); fatia(uCam.x,rd.x,-mix(42.,80.,B),mix(42.,80.,B),t0,t1); fatia(uCam.z,rd.z,mix(0.,18.,B),mix(96.,186.,B),t0,t1); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); float n,e,d,k; if(uMe.z<=0.){ float q=uMe.y; if(q<0.) return; float a=uMe.x, c=cos(a), s=sin(a), z=p.z-68.; vec3 l=vec3(p.x,p.y*c+z*s,-p.y*s+z*c);
   float be=max(abs(l.x)-36.,max(l.z-1.,-66.5-l.z)); float ab=min(q*2.2,1.), sob=-l.y-10.; float cai=sob/(3.+9.*ab*s)+max(be,0.)*.35; e=(sob<-3.||be>5.)?-9.:.55*ab-abs(cai)-.25-ss(.0,-3.,sob)*.8;
   float b2=max(abs(p.x)-35.,max(p.z-68.,2.-p.z)); float al=1.5+7.5*ab; float e2=(p.y>-12.&&q<1.7)?.6*ab-abs(b2)/5.-max(p.y+2.,0.)/al-.15:-9.; if(max(e,e2)<-1.7) return; n=gn(vec3(p.x*.11,p.y*.085+q*1.5,p.z*.12))*.9; if(max(e,e2)+n*.95<-.86) return; n+=gn(vec3(p.x*.26,p.y*.15+q*3.2,p.z*.26)+3.)*.6+gn(vec3(p.x*.6,p.y*.36+q*5.,p.z*.6)+7.)*.3;
   d=max(ss(0.,.45,e+n*.95)*.10,ss(0.,.45,e2+n*.9)*.16*ss(1.7,1.,q)); if(d<.0008) return; C=terra(.38+n*.52+.12*s)*mix(1.,.8,uDark); D=d; return; }
 float q=uMe.z; k=q/4.4; if(k>1.) return; vec2 b=vec2(abs(p.x)-36.,abs(p.z-101.)-33.); float r=length(max(b,0.))+min(max(b.x,b.y),0.); if(r<-9.||r>46.) return; float ab=1.-exp(-q*2.1), y=max(p.y,0.); vec2 ou=vec2(sign(p.x)*step(b.y,b.x),sign(p.z-101.)*step(b.x,b.y)); vec3 g=vec3((p.x-ou.x*q*5.)*.062,y*.075-q*.75,(p.z-ou.y*q*5.)*.062); float R=3.+32.*ab; float x=(r-R-y*.35)/(r-y*.35<R?7.+15.*ab:3.+4.*ab); e=1.45-x*x*.8-k*2.6; if(e<-2.1||y>(6.+23.*ab)*3.) return; n=gn(g)*.95; if(e+n*1.15<-1.05) return; n+=gn(g*2.2+3.)*.52+gn(g*4.8+8.)*.27+gn(g*10.)*.12; float H=(6.+23.*ab)*(.8+.6*gn(vec3(p.x*.03,p.z*.03,4.)))*(1.-.2*k); e+=n*1.15-pot(y/max(H,1.),1.5); d=ss(0.,.34,e)*ss(1.,.6,k)*.26; if(d<.0008) return; C=terra(.36+n*.55+.30*y/max(H,1.))*mix(1.,.86,uDark); D=d*ss(1.,9.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 acc*=mix(vec3(1.),vec3(.26,.30,.44),(1.-uDia)); o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
