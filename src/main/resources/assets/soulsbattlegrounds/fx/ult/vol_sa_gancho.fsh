#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Two sheets of steam twisted round each other, and the earth that comes up with them (from forja/saitama-remake by mod/extrair-saitama.js: change the page, not this file).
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
uniform vec4 uGa; uniform float uTe; void recorta(vec3 rd, inout float t0, inout float t1){ fatia(uCam.y,rd.y,-2.2,max(uGa.x+1.,5.),t0,t1); fatia(uCam.x,rd.x,-7.,7.,t0,t1); fatia(uCam.z,rd.z,-5.3,8.7,t0,t1); }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); vec2 v=p.xz-vec2(0.,1.7); float y=p.y, r=length(v), q=uGa.w; float d=0.; vec3 cor=vec3(0.);
 float h=y/26.0; if(y>-.5&&y<uGa.x+1.&&r<4.4&&abs(r-.55-1.45*pot(max(h,0.),.7)-1.1*uGa.z*(.4+h))<1.5+.36+2.2*max(h,0.)){ vec2 o=vec2(gn(vec3(y*.13,q*1.1,3.)),gn(vec3(y*.13,q*1.1,9.)))*(.25+1.1*h); vec2 u=v-o; r=length(u); float a=atan(u.y,u.x), R=.55+1.45*pot(max(h,0.),.7)+1.1*uGa.z*(.4+h); float g=a*2.-y*.95*(1.-.35*h)+uGa.y; float al=y*.24-q*2.6; vec2 cg=vec2(cos(g),sin(g)); float n=gn(vec3(cg*1.5,al+r*.5))*.55+gn(vec3(cg*4.2+r*2.2,al*1.6+5.))*.55+gn(vec3(cg*9.+r*4.,al*2.5))*.30; float larg=.34+.15*h; float s=(cg.x-.12)*.75-abs(r-R)/larg*.5+n*1.05-uGa.z*(2.3+.8*h)-ss(uGa.x-2.5,uGa.x+.6,y)*1.6; float f=ss(0.,.20,s); if(f>.003){ float lz=.42+.26*sin(a+.9)+n*.75+.20*(r-R)/larg; cor=vapor(lz); d=f*3.2; } }
 float k=q/1.9; r=length(v); if(uTe>.01&&k<1.&&y<7.&&r<7.){ float ab=1.-exp(-q*5.); float al=2.+4.2*ab, m=1.1+2.5*ab; vec3 g=vec3(v*.55,y*.48-q*1.9); g.xy=mat2(cos(q*.7),-sin(q*.7),sin(q*.7),cos(q*.7))*g.xy; float an=1.-length(vec2((r-m)/(.8+.9*ab),(y-.35)/(.7+.55*ab))), co=1.-length(vec2(r/(.9+.5*ab),(y-al*.35)/(al*.75)))-ss(.2,1.,k)*.5; float e=max(an,co)-k*1.95, dt=0., n=0.; if(e>-1.65){ n=gn(g)*.95+gn(g*2.3+3.)*.5+gn(g*5.)*.24; dt=ss(0.,.3,e+n)*ss(1.,.55,k)*uTe; } if(dt>.004){ vec3 ct=terra(.40+n*.55+y*.09); cor=(cor*d+ct*dt)/(d+dt); d+=dt*1.1; } }
 if(d<.004) return; C=cor; D=d*1.5; }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 recorta(rd,t0,t1); if(t1<=t0) return; float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 float gz=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))), Lz=t1-t0; for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float sz=(float(i)+gz)/float(uPassos); t=t0+Lz*pot(sz,1.7); dt=Lz*1.7*pot(sz,.7)/float(uPassos); float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 acc*=mix(vec3(1.),vec3(.26,.30,.44),(1.-uDia)); o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
