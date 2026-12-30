#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The steam of his body, the dust of each pump and of the beam, and the smoke of the burst (from forja/kame-remake by mod/extrair-kame.js: change the page, not this file).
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
uniform vec4 uCo,uFe,uEx; uniform vec4 uBo[3]; uniform vec3 uLo,uHi;
void recorta(vec3 rd,inout float t0,inout float t1){ fatia(uCam.x,rd.x,uLo.x,uHi.x,t0,t1); fatia(uCam.y,rd.y,uLo.y,uHi.y,t0,t1); fatia(uCam.z,rd.z,uLo.z,uHi.z,t0,t1); }
void ponto(vec3 p,float t,out float D,out vec3 C){ D=0.; C=vec3(0.); float d=0.; vec3 cor=vec3(0.);
 if(uCo.z>.01&&p.y<6.){ vec3 q=p; q.z+=uCo.w*(.3+.35*max(p.y,0.)); float E=uCo.x, y=q.y/(1.9*E), r=length(q.xz*vec2(.80,1.1)); if(r<2.2*E&&y>.1){ vec3 g=vec3(q.x*1.5,q.y*.85-uT*2.3,q.z*1.5-uCo.w*uT*2.); float n=gn(g)*.9+gn(g*2.3+4.)*.5+gn(g*4.9)*.25; float al=.62*E+.26*max(y-.7,0.); float s=.24-abs(r-al*.92)/(.36*E)*.55+n*.95-ss(1.0,2.5,y)*1.25-ss(.45,.15,y)*.6-(1.-uCo.z)*.55; float f=ss(0.,.30,s)*uCo.z; if(f>.004){ cor=vapor(.52+n*.65+.10*y); d=f*1.35; } } }
 for(int i=0;i<3;i++){ vec4 b=uBo[i]; if(b.x<=0.||b.x>1.3) continue; float k=b.x/1.3, r=length(p.xz-b.zw), R=.5+3.6*b.y*(1.-exp(-b.x*4.2)); float al=.22+.65*b.y*(1.-exp(-b.x*4.)); vec2 e=vec2(r-R,p.y*1.-al*.3)/vec2(.34+.6*k,al); float bb=length(e); if(bb>2.) continue; float an=atan(p.z-b.w,p.x-b.z); vec3 g=vec3((p.xz-b.zw)*(1.1-.35*k),p.y*1.6-uT*.8+float(i)*7.); float n=gn(g*1.25)*.85+gn(g*3.1)*.5+.35*gn(vec3(cos(an)*2.,sin(an)*2.,float(i)*5.)); float s=.55-bb+n*1.0-k*1.5; float f=ss(0.,.25,s)*ss(1.,.55,k)*b.y; if(f>.004){ vec3 ct=terra(.52+n*.5+p.y*.3); cor=(cor*d+ct*f*3.)/(d+f*3.); d+=f*3.; } }
 if(uFe.y>.01&&p.z>1.6&&p.z<uFe.x+1.){ float ag=(uFe.x-p.z)*.04, l=abs(p.x), al=.35+.75*ss(0.,5.,uFe.x-p.z); vec3 g=vec3(p.x*1.1,p.y*1.3-uT*.9,p.z*.8-uT*2.6); float n=gn(g*1.2)*.9+gn(g*2.9+3.)*.5; float bb=length(vec2(l-1.35-.5*ag,p.y-al*.25)/vec2(.65,al)); float s=.36-bb+n*.95; float f=ss(0.,.3,s)*uFe.y; if(f>.004){ vec3 ct=terra(.5+n*.5+p.y*.2); cor=(cor*d+ct*f*2.2)/(d+f*2.2); d+=f*2.2; } }
 if(uEx.y>0.){ float q=uEx.y,k=q/2.5; vec3 c=p-vec3(0.,0.,uEx.x); float r=length(c.xz), an=atan(c.z,c.x); vec3 g=vec3(c.x*.55,c.y*.6-q*1.5,c.z*.55); g.xz=mat2(cos(q*.25),-sin(q*.25),sin(q*.25),cos(q*.25))*g.xz; float n=gn(g)*1.0+gn(g*2.2+3.)*.5+gn(g*4.7)*.25; float ab=1.-exp(-q*3.6), m=2.+3.6*ab; float sai=1.-length(vec2((r-m)/(1.0+1.2*ab),(c.y-.4)/(.8+.7*ab))); float h=1.+5.5*ab; float cen=1.-length(vec2(r/(1.1+1.5*ss(.2,1.,c.y/h)),(c.y-h*.5)/(h*.62))); float s=max(sai,cen-.15)+n*1.05-k*1.75+.14; float f=ss(0.,.3,s)*ss(1.,.6,k)*ss(.12,.4,q); if(f>.004){ float qu=ss(.6,.0,q)*ss(4.5,.5,length(c)); vec3 ct=mix(terra(.36+n*.55+c.y*.05),vapor(.42+n*.6+c.y*.05),ss(.5,3.5,c.y+n)); ct=mix(ct,vec3(.75,.95,1.15),qu); cor=(cor*d+ct*f*1.7)/(d+f*1.7); d+=f*1.7; } }
 if(d<.004) return; C=cor; D=d*1.6; }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 acc*=mix(vec3(1.),vec3(.26,.30,.44),(1.-uDia)); o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
