#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }

// rosa dele: sombra de vinho, cerejeira, claro, branco que acende
vec3 sak(float h){ vec3 k=mix(vec3(.30,.03,.13),vec3(.96,.30,.55),ss(0.,.36,h)); k=mix(k,vec3(1.16,.70,.88),ss(.32,.66,h)); return mix(k,vec3(1.75,1.58,1.68),ss(.66,1.05,h)); }
// o kido: azul fundo, azul gelo, branco
vec3 kid(float h){ vec3 k=mix(vec3(.03,.09,.36),vec3(.30,.56,1.15),ss(0.,.4,h)); return mix(k,vec3(1.70,1.80,1.95),ss(.4,1.,h)); }
const vec3 SOL=vec3(-.654,.654,-.369);
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
float quad(float x){ return x*x; }
uniform vec4 uPa,uPb,uHi[3]; uniform float uK,uSo; in vec3 vO,vN,vW; out vec4 o; float letra(vec2 p, float s){ vec2 c=floor(p), f=p-c; vec2 g=floor(f*7.)-1.; if(g.x<0.||g.x>4.||g.y<0.||g.y>4.) return 0.; g.x=abs(g.x-2.); float h=h1(vec3(c*3.+g*17.3,s)); return step(.46,h)*step(.16,h1(vec3(c,s+2.))); }
void main(){ vec2 h=uPa.xy*.5, p=vO.xy; float x=p.x/uPa.x+.5; float fo=floor(x*5.), lx=fract(x*5.); float at=abs(fo-2.)*.13+.10*h1(vec3(fo,1.,1.)); float up=ss(at,at+.55,uPb.x), topo=mix(-h.y,h.y,up); float n=gn(vec3(p*1.1,uK*.25))*.6+gn(vec3(p*2.7,uK*.5))*.35; float sai=uSo*1.9-.45; float q=n+.5-sai+.5*(.5-abs(p.y/h.y)*.5); if(p.y>topo||(uSo>0.&&q<0.)) discard;
 vec3 N=normalize(vN), V=normalize(uCam-vW); float f=abs(dot(N,V)), fr=pot(1.-f,3.); vec2 bo=h-abs(p); float bd=min(bo.x,bo.y); float jun=min(lx,1.-lx)*uPa.x/5.; float sol=1.-ss(.75,1.15,uPb.x);
 float ar=exp(-bd*bd*900.)+.40*exp(-bd*11.), ju=exp(-jun*jun*1600.)*(.16+1.*sol), fre=exp(-abs(topo-p.y)*9.)*(1.-ss(.98,1.,up));
 float ond=0., rac=0., im=0.; for(int i=0;i<3;i++){ vec4 e=uHi[i]; if(e.z<0.||e.w<=0.) continue; vec2 d=p-e.xy; float r=length(d), a=atan(d.y,d.x), kk=exp(-e.z*2.6); for(int j=0;j<3;j++){ float R=e.z*3.4-float(j)*.34; if(R>0.) ond+=exp(-quad((r-R)*(7.+e.z*2.)))*kk*(1.-.3*float(j)); } float b=floor(a*1.75+.5+gn(vec3(r*1.1,e.x*9.,3.))*.8), ab=abs(a*1.75-b+gn(vec3(r*2.2,b*3.,e.x))*.9)*r*.57; float al=(.7+1.3*h1(vec3(b,e.x,4.)))*ss(0.,.08,e.z)*(1.-ss(.35,1.3,e.z)); rac+=ss(.035,.004,ab)*ss(al,al*.6,r)*exp(-e.z*1.5); im+=exp(-r*r*(3.+e.z*3.))*exp(-e.z*4.); }
 vec2 gl=p*vec2(2.6,2.6)+vec2(0.,uK*.10*(mod(floor(p.x*2.6),2.)*2.-1.)); float le=letra(gl,3.)*ss(.10,.35,bd)*ss(.9,1.4,uPb.x); float cor=ss(.6,0.,abs(fract((p.x+p.y*.55)*.16-uK*.16)-.5)*4.);
 float l=.055+.10*fr+ar*.85+ju+fre*1.2+cor*.075*(1.+n)+le*(.085+.55*ond+.5*im)+ond*.42+rac*.9+im*.65; float qd=uSo>0.?ss(.12,0.,q):0.; l+=qd*.9; vec3 c=mix(vec3(.62,.70,1.02),vec3(1.02,.90,.86),ss(.05,.45,ar+ju*.6+le*.5)); c=mix(c,vec3(1.70,1.64,1.62),ss(.5,1.15,l)); float a=.085+l*.32; o=vec4(c*l,a); }
