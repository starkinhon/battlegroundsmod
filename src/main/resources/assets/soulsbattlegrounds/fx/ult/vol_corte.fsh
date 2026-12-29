#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The dust a cut throws to both sides, raymarched (from forja/sukuna-remake by extrair-mod.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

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
uniform vec4 uPo,uPq,uPl; uniform vec3 uOr; uniform float uPi[17]; uniform vec2 uPy;
vec3 vira(vec3 v){ return vec3(dot(v.xz,uPl.xy),v.y,dot(v.xz,uPl.zw)); }

void fatia(float o,float d,float a,float b,inout float t0,inout float t1){ d=abs(d)<1e-5?1e-5:d; float u=(a-o)/d, v=(b-o)/d; t0=max(t0,min(u,v)); t1=min(t1,max(u,v)); }
void recorta(vec3 rd, inout float t0, inout float t1){ float l=uPo.y+2.1*uPq.x; vec3 oc=vira(uCam-uOr); rd=vira(rd); fatia(oc.y,rd.y,uPy.x,uPy.y+1.35*uPq.x,t0,t1); fatia(oc.x,rd.x,uPo.x-l,uPo.x+l,t0,t1); fatia(oc.z,rd.z,uPq.w,min(uPo.z,uPq.y),t0,t1); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); p=vira(p-uOr); float ip=clamp((p.z-uPq.w)/max(uPq.y-uPq.w,.1)*16.,0.,15.999); int ii=int(ip); float pA=uPi[ii], pB=uPi[ii+1]; if(min(pA,pB)<-900.) return; p.y-=mix(pA,pB,fract(ip)); if(p.y<-.4) return; float E=uPq.x, tr=min((uPo.z-p.z)/uPq.z,uPo.w)/sqrt(E); if(uPo.w<0.||tr<0.) return; float la=(abs(p.x-uPo.x)-uPo.y)/E, y=p.y/E, z=p.z/E; if(la>3.) return;
 float ab=.1+1.15*(1.-exp(-tr*6.)), al=.1+.5*(1.-exp(-tr*5.)); vec2 g=vec2((la-ab)/(.16+.3*ab),(y-al*.35)/(al+.06)); float bx=length(g); if(bx>1.8) return; float n=gn(vec3(p.x/E*1.7,y*2.1-uT*.7,z*1.4))*.8+gn(vec3(p.x/E*4.3,y*4.6-uT*1.1,z*3.7)+4.)*.5; float d=ss(0.,.16,.9-bx+n*1.15-tr*1.5); d*=ss(.8,.2,tr); if(d<.004) return; float s=floor(ss(-.45,.6,n+y*.5)*3.+.5)/3.; C=mix(vec3(.40,.35,.30),vec3(.84,.78,.70),s); D=d*4.5/E; }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
