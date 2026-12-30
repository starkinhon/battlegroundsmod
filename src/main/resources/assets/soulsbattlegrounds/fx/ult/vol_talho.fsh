#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The dust that rolls out of the cut, along the ground (from forja/madara-remake by extrair-madara.js: change the page, not this file).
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
uniform vec3 uOg; uniform vec2 uRumo; vec3 lv(vec3 d){ return vec3(d.x*uRumo.y-d.z*uRumo.x,d.y,d.x*uRumo.x+d.z*uRumo.y); } vec3 lc(vec3 p){ return lv(p-uOg); }
uniform vec3 uPi[25]; uniform vec4 uPy; uniform vec2 uPs; uniform vec4 uPo; void fatia(float o,float d,float a,float b,inout float t0,inout float t1){ d=abs(d)<1e-5?1e-5:d; float u=(a-o)/d, v=(b-o)/d; t0=max(t0,min(u,v)); t1=min(t1,max(u,v)); }
void recorta(vec3 rd, inout float t0, inout float t1){ vec3 oL=lc(uCam), dL=lv(rd); fatia(oL.y,dL.y,uPy.x-4.,uPy.y+8.,t0,t1); fatia(oL.x,dL.x,uPy.z-11.5,uPy.w+16.,t0,t1); fatia(oL.z,dL.z,uPo.w,min(uPo.x,uPs.x*23.),t0,t1); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); p=lc(p); float id=(uPo.x-p.z)/uPs.y; if(id<0.) return; float k=id/2.6; if(k>1.) return; float ab=1.-exp(-id*3.2); float fi=clamp(p.z/uPs.x,0.,23.99); int ii=int(fi); vec3 pi=mix(uPi[ii],uPi[ii+1],fi-float(ii)); if(pi.z<.01) return; float cx=pi.x; p.y-=pi.y; vec2 q=vec2((p.x-cx)/(5.2+7.*ab),(p.y+1.5-2.2*ab)/(2.+4.2*ab)); float r=length(q); if(r>1.7) return; float ro=ab*2.4*sign(p.x-cx); vec3 g=vec3(p.x*.17-ro*.4,p.y*.24-id*1.2,p.z*.15); float n=gn(g)*.95+gn(g*2.4+3.)*.52+gn(g*5.6+7.)*.22; float d=ss(0.,.20,.86-r+n*1.0-k*1.25)*ss(1.,.55,k)*ss(0.,.06,id); if(d<.004) return; float lu=floor(ss(-.6,.75,n*.8+(p.y+1.)*.13)*4.+.5)/4.; C=mix(vec3(.36,.30,.27),vec3(.86,.79,.69),lu); C=mix(C,vec3(1.05,.66,.22),exp(-id*5.)*.75*ss(1.4,.2,r)); D=d*1.15*uPo.z*pi.z; }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 acc*=mix(vec3(1.),vec3(.26,.30,.44),(1.-uDia)); o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
