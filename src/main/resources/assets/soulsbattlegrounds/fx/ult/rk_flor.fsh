#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
uniform vec3 uP;uniform vec3 uUp;uniform vec4 uF;
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 noite(vec3 c){ return c*mix(vec3(1.),vec3(.40,.52,.80),(1.-uDia)*.85); }
vec3 nevec(vec3 n,float s){ float l=clamp(.5+.55*dot(n,SOLD)+s,0.,1.); return noite(mix(vec3(.60,.76,.94),vec3(1.,1.,1.),ss(.10,.72,l))); }
float tri(float x){ return abs(fract(x)-.5)*2.; }
float fenda(vec3 q){ float a=dot(q,vec3(.62,.35,.70)), b=dot(q,vec3(-.55,.80,.21)), c=dot(q,vec3(.30,-.42,.86)); float l1=abs(fract(a*.55+.17*tri(b*.8)+.09*tri(c*1.9)+.05*tri(b*3.7))-.5)/.55, l2=abs(fract(b*.7+.19*tri(c*.7)+.08*tri(a*2.1)+.05*tri(c*4.1)+.3)-.5)/.7; return min(l1,l2*1.25); }
vec3 gelo(vec3 w,vec3 n,vec3 q,float cl,float ne,float br){ vec3 d=normalize(uCam-w); float nd=clamp(dot(n,d),0.,1.), nl=dot(n,SOLD); vec3 rf=refract(-d,n,.76);
 float nu=gn((q+rf*.55)*1.15+3.), a=gn((q+rf*.28)*1.9), b=gn((q+rf*.75)*3.1+7.), ma=ss(-.12,.22,gn(q*.7+11.));
 float ra=ss(.045,.0,fenda((q+rf*.35)*.8+.1*a))*ma*.85+ss(.05,.0,fenda((q+rf*.6)*1.7+5.))*.35*ss(-.05,.25,b);
 vec3 c=mix(vec3(.045,.27,.52),vec3(.30,.70,.93),clamp(.5+nu*1.3+.25*nl,0.,1.)); c=mix(c,vec3(.80,.94,1.),clamp(cl+.42*pot(1.-nd,1.6)+.25*ss(.05,.4,nu),0.,1.));
 c+=vec3(.10,.22,.26)*ss(-.4,1.,-dot(d,SOLD))*ss(.2,.9,nd); c=mix(c,vec3(.95,.99,1.),clamp(ra,0.,1.)*.72);
 c=noite(c); vec3 r=reflect(-d,n); vec3 ceu=mix(mix(vec3(.38,.46,.44),vec3(.78,.88,1.),ss(-.1,.12,r.y)),vec3(.42,.64,.98),ss(.1,.8,r.y)); ceu=mix(ceu,vec3(.07,.10,.20),(1.-uDia)); c=mix(c,ceu,(.03+.85*pot(1.-nd,4.))*.6);
 float s=max(dot(r,SOLD),0.); c+=mix(vec3(1.,.98,.94),vec3(.6,.72,1.),(1.-uDia))*(pot(s,170.)*1.7+pot(s,22.)*.22);
 float h=h1(floor(q*17.)+5.); if(h>.975) c+=vec3(.9,.97,1.)*pot(max(sin(h*9000.+dot(d,vec3(37.,23.,29.))),0.),12.)*1.1;
 c=mix(c,nevec(n,nu*.5),ne); return c+vec3(.10,.42,.80)*br+vec3(.7,.9,1.)*ra*br*.8; }
vec3 onda3(vec3 q){ return vec3(gn(q),gn(q+vec3(17.3,3.1,5.7)),gn(q+vec3(4.9,29.2,11.4))); }
in vec3 vQ,vN,vW; in float vH; out vec4 o; vec3 W; vec4 pinta(float u,float a,float h,float rim,vec3 n){ if(uF.y<.02) discard; float b=abs(h), c=vQ.z; vec3 q=vec3(h*1.4,u*2.6,c*3.7); float ve=ss(.05,.0,abs(fract(b*3.6+u*1.1+gn(q)*.3)-.5)*.35)*ss(1.,.2,b)*.5+ss(.06,.0,b)*.7; float fr=uF.z*1.2; float ra=ss(.09*fr,0.,fenda(q*1.5+4.))*step(.01,fr); vec3 k=gelo(W,normalize(n+onda3(q*1.5)*.22),q,.26+.45*u*u+.4*ss(.82,1.,b),ss(.78,1.,b+u*.28)*.7,.16); k=mix(k,vec3(.93,.98,1.03)*mix(1.,.65,(1.-uDia)),clamp(ve*.35+ra,0.,1.)); k*=mix(.72,1.,ss(0.,.3,u)); return vec4(k,1.); }void main(){ W=vW; vec3 n=normalize(vN), d=normalize(uCam-vW); float f=dot(n,d); if(f<0.) n=-n; float rim=1.-abs(f); vec4 c=pinta(vQ.x,vQ.y,vH,rim,n); c.a*=ss(.25,1.1,length(uCam-vW)); if(c.a<.5) discard; o=vec4(c.rgb,1.); }
