#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The earth his wood throws up, up to four clouds at once (from forja/hashirama-remake by mod/extrair-hashirama.js: change the page, not this file).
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
uniform vec4 uPa[4],uPb[4],uPc[4]; uniform vec3 uPt;
void fatia(float o,float d,float a,float b,inout float t0,inout float t1){ d=abs(d)<1e-5?1e-5:d; float u=(a-o)/d, v=(b-o)/d; t0=max(t0,min(u,v)); t1=min(t1,max(u,v)); }
void recorta(vec3 rd, inout float t0, inout float t1){ float y0=1e4,y1=-1e4; for(int i=0;i<4;i++){ if(uPc[i].y<=0.) continue; y0=min(y0,uPa[i].y-2.); y1=max(y1,uPa[i].y+uPb[i].y*2.1); } fatia(uCam.y,rd.y,y0,y1,t0,t1); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); float best=0., hh=0.; for(int i=0;i<4;i++){ float fo=uPc[i].y; if(fo<=0.) continue; vec4 a=uPa[i], b=uPb[i]; vec2 v=p.xz-a.xz; float r=length(v), y=p.y-a.y, E=b.x, H=b.y, k=b.z; float x=(r-a.w)/E; if(y>H*2.||x>2.2||(uPc[i].x<.5&&x<-2.6)) continue; if(uPc[i].x>.5) x=max(x,0.); else x*=x<0.?.72:1.; float yy=max(y,0.)/H; float base=1.25-x*x*.85-pot(yy,1.35); if(base<-1.1) continue;
  float es=1./max(E,.6); vec3 g=vec3(v*(1.-.22*k)*es,p.y*es*1.05-b.w*uPc[i].z*es)+uPc[i].w; g.xz-=v/max(r,.5)*b.w*.9*es; float n=gn(g*1.15)*.85+gn(g*2.5+3.)*.52; if(base+n*1.05+.44-k*2.5-.15<0.) continue; n+=gn(g*5.3+8.)*.28; if(best<.35) n+=gn(g*11.+1.)*.13; float e=base+n*1.05-k*2.5-.15; float d=ss(0.,.32,e)*ss(1.,.62,k)*fo*.62/max(sqrt(E),1.); if(d>best){ best=d; hh=.40+n*.42+.34*yy+.10*x; } } if(best<.0012) return; C=terra(hh)*uPt*mix(vec3(1.),uAmb*1.25+.12,uDark*.8); D=best*ss(.6,5.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 acc*=mix(vec3(1.),vec3(.26,.30,.44),(1.-uDia)); o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
