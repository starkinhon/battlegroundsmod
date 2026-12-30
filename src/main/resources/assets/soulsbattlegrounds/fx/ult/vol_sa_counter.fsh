#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The air of the caught blow going by on both sides of him, and the earth where the flicked one lands (from forja/saitama-remake by mod/extrair-saitama.js: change the page, not this file).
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
uniform vec4 uCt; void recorta(vec3 rd, inout float t0, inout float t1){ float B=uCt.z>0.?1.:0.; fatia(uCam.y,rd.y,mix(-.4,-2.8,B),mix(3.2,8.,B),t0,t1); fatia(uCam.x,rd.x,-8.5,8.5,t0,t1); fatia(uCam.z,rd.z,mix(-13.,15.0,B),mix(1.4,35.0,B),t0,t1); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); float n,d,e,k; if(uCt.z<=0.){ float z=.9-p.z, q=uCt.x, id=q-z/34.; if(z<0.||id<0.) return; k=id/1.15; if(k>1.) return; float x=abs(p.x), sg=sign(p.x), ab=1.-exp(-id*4.); vec3 g=vec3(p.x*.6-sg*id*1.4,p.y*.8-id*1.1,p.z*.34+id*1.5); float m=.55+.36*z+1.0*ab; e=1.-length(vec2((x-m)/(.35+.10*z+.5*ab),(p.y-.2-.35*ab)/(.45+.09*z+.7*ab)))-k*1.8-ss(9.,13.,z)*1.5-ss(1.4,.2,z)*.4; if(e<-1.65) return; n=gn(g)*.9+gn(g*2.4+3.)*.52+gn(g*5.2)*.24; d=ss(0.,.28,e+n)*ss(1.,.55,k); if(d<.004) return; C=terra(.44+n*.55+p.y*.2); D=d*1.7; return; }
 float q=uCt.z; k=q/2.; if(k>1.) return; vec2 v=p.xz-vec2(0.,23.0); float ab=1.-exp(-q*4.6), y=p.y; v.y-=max(y,0.)*.75*ab; float r=length(v); vec2 u=v/max(r,.01); vec3 g=vec3(v*.42,y*.40-q*1.3); float m=1.8+2.8*ab; e=1.-abs(r-m-y*.22)/(1.+1.0*ab)-k*1.9; if(e-max(y,0.)/((1.2+5.*ab)*1.85)<-1.75) return; n=gn(g)*.9+gn(g*2.3+3.)*.52+gn(g*5.1)*.26; float al=(1.2+5.*ab)*(.8+.7*gn(vec3(u*1.6,4.))+.35*u.y); e+=n*1.05-max(y,0.)/max(al,.4); d=ss(0.,.26,e)*ss(1.,.55,k); if(d<.004) return; C=terra(.38+n*.6+y*.08); D=d*1.6; }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 acc*=mix(vec3(1.),vec3(.26,.30,.44),(1.-uDia)); o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
