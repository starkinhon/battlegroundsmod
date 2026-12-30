#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform sampler3D uN3; uniform float uT,uNoite,uLuz,uAlc; uniform vec3 uCam,uAmb,uBola,uCorL; const float uDark=0.; const vec3 LUAR=vec3(.25,.31,.50);
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ float br=dot(base,vec3(.3,.55,.15)); base=mix(base,vec3(br),.35*uNoite); vec3 c=base*face*ao*uAmb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L),.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6); f/=1.+f*.8; c+=mix(base,vec3(br),.74)*uCorL*f*(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*.95*ao; } return c; }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec3 SOL=vec3(-.6566,.6566,-.3707);
in vec3 vW; uniform vec4 uM; uniform vec2 uR; uniform vec2 uH; out vec4 o; float cap(vec2 p,vec2 a,vec2 b,float r1,float r2){ vec2 d=b-a,q=p-a; float h=clamp(dot(q,d)/dot(d,d),0.,1.); return length(q-d*h)-mix(r1,r2,h); } float un2(float a,float b,float k){ float h=clamp(.5+.5*(b-a)/k,0.,1.); return mix(b,a,h)-k*h*(1.-h); }
void main(){ vec2 w=(floor(vW.xz*16.)+.5)/16.; vec2 p=(w-uM.xy)/uM.z; p=vec2(p.y*uR.x-p.x*uR.y,dot(p,uR)); float f=uH.x; p*=1.+.16*f; float n=gn(vec3(p*3.2,uT*.5))*.055+gn(vec3(p*8.,uT*.8+4.))*.03;
 float d=cap(p,vec2(-.20,.02),vec2(.22,.0),.40,.36); d=un2(d,cap(p,vec2(0.,.35),vec2(0.,1.7),.26,.34),.12);
 for(int i=0;i<4;i++){ float x=-.42+.28*float(i), an=(x)*.55*(1.-f*.85), l1=mix(.52+.10*float(i==1||i==2),.24,f), l2=mix(.50+.12*float(i==1)+.08*float(i==2),.10,f); vec2 b=vec2(x,-.26), u=vec2(sin(an),-cos(an)); vec2 m=b+u*l1; vec2 e=m+mix(u,vec2(-u.x,-u.y)*.9,f*f)*l2; d=un2(d,min(cap(p,b,m,.135,.12),cap(p,m,e,.12,.085)),.05); }
 vec2 t0=vec2(.42,.12), t1=mix(vec2(.80,-.16),vec2(.52,-.20),f), t2=mix(vec2(1.02,-.52),vec2(.02,-.30),f); d=un2(d,min(cap(p,t0,t1,.16,.13),cap(p,t1,t2,.13,.09)),.06);
 d+=n; d=max(d,p.y-1.55+n*3.); d+=1.4*(1.-uM.w); if(d>.07) discard; float bo=ss(-.10,.0,d); vec3 c=mix(vec3(.016,.006,.012),vec3(.035,.010,.018),ss(-.2,.25,gn(vec3(p*2.4,uT*.3)))); vec3 br=mix(vec3(.30,.006,.018),vec3(1.05,.05,.05),uH.y); c=mix(c,br,ss(-.012,.0,d)*(1.-ss(.0,.07,d)*.75)+bo*bo*.25*uH.y); c*=mix(vec3(1.),vec3(.6,.62,.8),uNoite*.4); o=vec4(c,1.); }
