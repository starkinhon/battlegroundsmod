#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The crown of the slam and the rolling carpet of the ring (from forja/saitama-remake by mod/extrair-saitama.js: change the page, not this file).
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
uniform vec4 uOm; void recorta(vec3 rd, inout float t0, inout float t1){ float B=step(.0001,uOm.y), ab=B>.5?1.-pot(1.-min(uOm.y/1.5,1.),2.2):1.-exp(-uOm.x*3.2), R=B>.5?min(74.,14.2+58.*ab):min(34.,20.+18.*ab); fatia(uCam.y,rd.y,-7.,mix(30.,15.,B),t0,t1); fatia(uCam.x,rd.x,-R,R,t0,t1); fatia(uCam.z,rd.z,3.3-R,3.3+R,t0,t1); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); vec2 v=p.xz-vec2(0.,3.3); float r=length(v); vec2 u=v/max(r,.01); float n,e,k,q; if(uOm.y<=0.){ q=uOm.x; k=q/2.5; if(k>1.||r>33.) return; float ab=1.-exp(-q*3.2), y=max(p.y+4.*ss(17.,8.,r),0.); vec3 g=vec3(v*.13,y*.11-q*1.1); float R=6.+12.*ab+y*.36, x=(r-R)/(2.2+3.4*ab); e=1.1-x*x-k*2.1; if(e<-1.9||y>(4.+17.*ab)*3.4) return; n=gn(g)*.95; if(e+n*1.1<-.9) return; n+=gn(g*2.2+3.)*.52+gn(g*4.7+8.)*.28; float li=gn(vec3(u*2.6,1.))*.7+gn(vec3(u*6.,4.))*.5; float H=(4.+17.*ab)*(.75+.7*li); e+=n*1.1-pot(y/max(H,1.),1.5); D=ss(0.,.32,e)*ss(1.,.6,k)*.42; C=terra(.36+n*.58+.32*y/max(H,1.))*mix(1.,.85,uDark); return; }
 q=uOm.y; k=q/3.; if(k>1.||r>73.) return; float ab=1.-pot(1.-min(q/1.5,1.),2.2), R=8.+58.*ab, y=max(p.y+1.5,0.); vec3 g=vec3((v-u*q*9.)*.085,y*.16-q*.9); float at=R-r, h0=13.*ss(18.,0.,at)*(1.-.4*k); e=min(1.,at*.22+.6)*step(-6.,at)-ss(8.,46.,at)*.7-k*1.9+.55; if(e-y/(3.+h0*1.4)<-1.85) return; n=gn(g)*.95; if(e-y/(3.+h0*1.4)+n*1.1<-.84) return; n+=gn(g*2.2+3.)*.5+gn(g*4.8+8.)*.26; float H=3.+h0*(.7+.7*gn(vec3(u*4.,q*.3))); e+=n*1.1-y/H; D=ss(0.,.34,e)*ss(1.,.6,k)*.34; C=terra(.38+n*.56+.26*y/H)*mix(1.,.85,uDark); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 acc*=mix(vec3(1.),vec3(.26,.30,.44),(1.-uDia)); o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
