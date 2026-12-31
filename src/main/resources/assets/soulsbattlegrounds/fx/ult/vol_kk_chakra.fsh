#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The chakra that climbs with the Susanoo in tongues, raymarched (from forja/kakashi-remake by mod/extrair-kakashi.js: change the page, not this file).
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
uniform vec3 uPe; uniform vec2 uRumo; vec3 pagina(vec3 p){ p-=uPe; return vec3(p.x*uRumo.y-p.z*uRumo.x,p.y,p.x*uRumo.x+p.z*uRumo.y); }
uniform vec4 uCh; void recorta(vec3 rd, inout float t0, inout float t1){ vec2 o=uCam.xz-uPe.xz, d=rd.xz; float a=dot(d,d), b=dot(o,d), c=dot(o,o)-49., q=b*b-a*c; if(q<0.){ t1=t0; return; } q=sqrt(q); t0=max(t0,(-b-q)/a); t1=min(t1,(-b+q)/a); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); p=pagina(p); float r=length(p.xz), y=p.y; float rb=mix(4.6,3.1,ss(0.,5.,y)); vec3 g=vec3(p.x*.55,y*.26-uT*1.9,p.z*.55); g.xz+=.35*vec2(gn(g*.7+3.),gn(g*.7+9.)); float n=gn(g)*.85+gn(g*2.2-vec3(0.,uT*1.6,0.))*.5; float al=uCh.y*(3.4+3.2*gn(vec3(p.x*.4,uT*.7,p.z*.4))); float b=uCh.y*ss(al,0.,y)*ss(1.6,.2,abs(r-rb*.86)); float c=uCh.z*ss(3.6,0.,abs(y-uCh.x-1.2))*ss(4.6,2.,r); float f=max(b,c); if(f<.02||y<.0) return; float d=ss(.10,.75,f*.95+n*.80-.22); if(d<.01) return; D=d*.30; C=mix(vec3(.03,.20,.85),vec3(.22,.75,1.35),ss(.15,.6,d)); C=mix(C,vec3(1.05,1.5,1.75),ss(.86,1.15,d+max(n,0.)*.25)*.8); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
