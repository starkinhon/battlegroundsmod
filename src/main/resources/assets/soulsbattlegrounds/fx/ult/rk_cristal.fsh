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
float fh(float n){ return fract(sin(n*91.7+13.3)*4375.85); }
float floco(vec2 p,float s){ float r=length(p); if(r>1.02) return r-1.; float a=atan(p.y,p.x); a=abs(mod(a+.5235988,1.0471976)-.5235988); vec2 q=r*vec2(cos(a),sin(a)); float d=max(q.y-.017*(1.25-q.x),q.x-1.); float e=.098; float b0=floor(q.x/e);
 for(int i=-3;i<=0;i++){ float k=b0+float(i), x=k*e; if(k<1.5||x>.97) continue; float L=min((.10+.34*x*(1.-x)*2.4)*(.62+.6*fh(k+s)),x*.80); vec2 v=vec2(q.x-x,q.y); float al=dot(v,vec2(.5,.866)), pe=abs(dot(v,vec2(.866,-.5))); d=min(d,max(pe-.0105*(1.3-al/L),al-L)); float yk=max(floor(q.y/.034+.5),1.)*.034, tl=.060*(1.-yk/(L*.866))*(.5+.8*fh(k*3.+yk*91.+s)); if(yk<L*.80){ float xx=v.x-yk*.577; d=min(d,max(abs(q.y-yk)-.0052,abs(xx)-tl)); } }
 float hx=dot(q,vec2(.866,.5)); d=min(d,abs(hx-.105)-.010); d=min(d,abs(hx-.168)-.006); d=min(d,hx-.045); return d; }
uniform vec3 uD; uniform vec4 uF; uniform float uZ,uLu; in vec2 vP; in vec3 vW; flat in vec3 vX,vY; out vec4 o; void main(){ float r=length(vP), px=length(fwidth(vP)); float cr=uF.y*1.06-r; vec2 p=vP; float f=floco(p,uF.w)-.004; f=max(f,-cr); float br=ss(.0,-.16,-cr)*ss(-.02,.01,cr); float cob=ss(px*.7,-px*.7,f); float e=.004; vec2 g=vec2(floco(p+vec2(e,0.),uF.w)-floco(p-vec2(e,0.),uF.w),floco(p+vec2(0.,e),uF.w)-floco(p-vec2(0.,e),uF.w))/(2.*e); vec3 N=normalize(uD); if(dot(N,uCam-vW)<0.) N=-N; vec3 n=normalize(N+(vX*g.x+vY*g.y)*1.1*ss(-.026,-.004,f)); float fr=ss(.10,-.05,gn(vec3(p*7.,uF.w))*.5+.5-uZ*1.25+.12); if(uZ>0.) cob*=1.-fr*0.-ss(.0,.06,uZ*1.25-(gn(vec3(p*7.,uF.w))*.8+.5)); float ha=exp(-max(f,0.)*24.)*ss(-.02,.18,cr)*(1.-uZ)*uLu; vec3 c=gelo(vW,n,vec3(p*2.4,uF.w),.34,ss(-.007,-.001,f)*.55,uLu*.3)+vec3(.8,.95,1.)*ss(.12,.0,abs(cr))*.5; float a=cob*.93; vec3 h=vec3(.38,.78,1.05)*ha; o=vec4(c*a+h*(1.-a),a+ha*.35*(1.-a)); if(o.a<.004) discard; }
