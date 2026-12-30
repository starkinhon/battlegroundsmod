#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The sneeze: a wall of earth running out, a curtain on each side, a spine of clear air (from forja/saitama-remake by mod/extrair-saitama.js: change the page, not this file).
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
uniform vec4 uEp; void recorta(vec3 rd, inout float t0, inout float t1){ float F=min(uEp.x,215.); fatia(uCam.y,rd.y,-21.,min(10.+F*.42,62.),t0,t1); fatia(uCam.z,rd.z,.8,F+8.,t0,t1); float X=min(F*.62+30.,150.); fatia(uCam.x,rd.x,-X,X,t0,t1); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); vec2 v=p.xz; float r=length(v); float id=uEp.y-1.6*(1.-sqrt(max(0.,1.-r/300.))); if(id<-.03) return; id=max(id,0.); float an=atan(abs(p.x),max(p.z,.01)), ed=(an-.60)*r, es=ss(0.,60.,r); if(ed>40.) return; float sx=sign(p.x), y=p.y;
 float ab=1.-exp(-id*3.4), fq=mix(.34,.085,es); vec3 g=vec3(p.x*fq-sx*id*1.2,y*fq*.9-id*1.1,p.z*fq*.62-id*1.6); float n=0.;
 float k=id/3.3, W=(1.5+r*.085)*(.5+1.7*ab), H0=(2.6+r*.27)*(.35+1.15*ab)*(1.-.25*k), H=H0, le=ed-W*.6-max(y,0.)*.42*ab; float fu=min(20.,.5+r*.085); float yb=y<0.?-y/(fu*.9+1.):y/max(H0*1.45,1.); float e=1.05-pot(abs(le)/W,2.)-k*1.85, at=uEp.x-r, d=0.; bool fr=an<.66&&at<34.&&at>-2.&&uEp.y<1.75&&y<(2.5+r*.21)*2.6+1.5; if(k>=1.||e-pot(yb,1.5)<-1.9) e=-9.;
  if(fr||e>-9.) n=gn(g)*.95+gn(g*2.2+3.)*.52+gn(g*4.7+8.)*.28; if(e>-9.){ if(y>=0.){ H=H0*(.72+.75*gn(vec3(r*.055,sx*3.,2.))); yb=y/max(H,1.); } d=ss(0.,.34,e-pot(yb,1.5)+n*1.12)*ss(1.,.6,k)*mix(1.2,.20,es); } vec3 c=terra(.36+n*.56+.34*clamp(y/max(H,1.),0.,1.)); c=mix(c,vec3(1.18,.88,.48),.62*ss(4.,-8.,le)*exp(-id*.75));
 if(fr){ float Hf=(2.5+r*.21)*ss(-2.,9.,at); float ef=1.-pot(max(y,0.)/max(Hf,.6),1.5)-ss(8.,34.,at)*1.5+n*1.0-.15; float df=ss(0.,.34,ef)*mix(1.1,.22,es)*step(-fu,y)*ss(1.75,1.35,uEp.y); if(df>.003){ vec3 cf=mix(terra(.42+n*.55+.25*y/max(Hf,1.)),vapor(.55+n*.5),.45*ss(.35,.05,an)); c=(c*d+cf*df)/(d+df); d+=df; } }
 float k2=id/1.5; if(k2<1.){ float w=.5+r*.062+1.1*ab, yc=1.3-ss(4.,60.,r)*4.; float e3=1.-length(vec2(p.x,(y-yc)*1.15))/w-.12-k2*1.5; if(e3>-2.1){ vec3 h=vec3(p.x*.8/(1.+r*.04),y*.8/(1.+r*.04),r*.11-id*9.); float m=gn(h)*1.25+gn(h*2.3+4.)*.75; e3+=m*1.1; float d3=ss(0.,.4,e3)*mix(1.,.16,es); if(d3>.003){ c=(c*d+vapor(.72+m*.4)*1.12*d3)/(d+d3); d+=d3; } } }
 if(d<.003) return; C=c*mix(1.,.86,uDark*(1.-exp(-id*3.))); D=d; }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 acc*=mix(vec3(1.),vec3(.26,.30,.44),(1.-uDia)); o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
