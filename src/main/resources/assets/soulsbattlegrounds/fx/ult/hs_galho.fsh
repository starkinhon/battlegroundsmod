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
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 vapor(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.50,.57,.67),vec3(.80,.86,.92),ss(.05,.5,s)),vec3(1.03,1.03,1.01),ss(.5,.95,s)); }
vec3 terra(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.33,.27,.21),vec3(.68,.59,.47),ss(.05,.5,s)),vec3(.98,.93,.82),ss(.5,1.,s)); }

vec3 ilumina(vec3 b, vec3 wp, vec3 n, float face, float ao, float s){ vec3 amb=mix(mix(vec3(1.),vec3(.25,.31,.50)*1.15,(1.-uDia)),uAmb*mix(1.,.55,(1.-uDia)),uDark); b=mix(b,vec3(dot(b,vec3(.3,.55,.15))),max(uDes*uDark,.35*(1.-uDia))); vec3 c=b*face*ao*amb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L)-uBr*.7,.5), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); c+=(mix(b,vec3(dot(b,vec3(.3,.55,.15))),.5)*2.1+.055)*uCorL*f*(max(dot(n,normalize(L)),0.)*.85+.15); } return c; }
vec3 neblina(vec3 c, vec3 w){ float f=ss(uFog.x,uFog.y,length((w-uCam).xz)); return mix(c,mix(uFogD*mix(1.,.10,(1.-uDia)),uFogE*mix(1.,.4,(1.-uDia)),uDark),f); }
uniform vec4 uFuro[16]; uniform int uFuros; uniform float uSome,uSeiva; uniform vec3 uSei,uBri; uniform float uCru; in vec3 vL,vN,vW; in vec4 vI; in float vF; out vec4 o;
void main(){ vec3 N=normalize(vN), V=normalize(uCam-vW); float tp=vI.z, se=vI.y*31.; vec3 q=vec3(vL.xy,vI.x); float so=0., fu=9.; for(int i=0;i<uFuros;i++) fu=min(fu,length(vW-uFuro[i].xyz)-uFuro[i].w); if(fu<.9){ fu+=gn(vW*1.3)*.55+gn(vec3(q.xy*4.,q.z*.4))*.45; if(fu<0.) discard; } if(uSome>0.){ so=gn(vW*.55)*.5+gn(vW*1.7+3.)*.28+.5-uSome*1.15+.06; if(so<0.) discard; }
 float dist=length(uCam-vW), d1=ss(70.,18.,dist), d2=ss(26.,6.,dist);
 // o veio desce pela peça e se torce; sulcos fundos entre as raízes coladas
 vec3 g=vec3(q.xy*1.05,q.z*.17)+se; float w=gn(g*.8+7.)*.9; float a=gn(g+w*.6), b=gn(vec3(q.xy*2.7,q.z*.36)+se+w), c=gn(vec3(q.xy*7.,q.z*.8)+se+w*1.4)*d1, f=gn(vec3(q.xy*19.,q.z*1.7)+se)*d2;
 float sul=ss(.16,.0,abs(a))*.85, fen=ss(.13,.0,abs(b))*.55*mix(.6,1.,d1), fib=c*.24+f*.15; float gom=vL.z;
 float no=ss(.55,.8,gn(vec3(q.xy*.5,q.z*.33)+se+20.));
 float so1=dot(N,normalize(vec3(-.45,.75,-.42))), h=.50+.36*so1+fib+a*.12+b*.10-.50*max(sul,fen*.8)-.30*gom-.18*no; h+=.16*pot(1.-clamp(dot(N,V),0.,1.),3.); float hs=mix(floor(clamp(h,0.,1.)*5.+.5)/5.,clamp(h,0.,1.),.45);
 vec3 c0,c1,c2,c3; if(tp<.5){ c0=vec3(.085,.078,.060); c1=vec3(.270,.235,.170); c2=vec3(.470,.415,.305); c3=vec3(.70,.64,.49); } else if(tp<1.5){ c0=vec3(.150,.088,.045); c1=vec3(.420,.270,.150); c2=vec3(.690,.490,.290); c3=vec3(.93,.76,.52); } else { c0=vec3(.070,.082,.040); c1=vec3(.205,.225,.105); c2=vec3(.390,.410,.190); c3=vec3(.62,.62,.34); }
 vec3 k=hs<.34?mix(c0,c1,ss(0.,.34,hs)):hs<.66?mix(c1,c2,ss(.34,.66,hs)):mix(c2,c3,ss(.66,1.,hs));
 float mu=ss(.05,.45,gn(vW*.42+2.)*.7+N.y*.55-.12+gn(vW*1.6)*.25)*(tp<.5?.80:tp<1.5?.12:.55); vec3 mc=mix(vec3(.10,.14,.045),mix(vec3(.27,.36,.12),vec3(.50,.58,.22),ss(.45,.9,h)),ss(.15,.5,h)); k=mix(k,mc,mu);
 float nova=ss(5.,0.,vF)*step(vF,90.); k=mix(k,mix(vec3(.55,.38,.20),vec3(.98,.84,.58),ss(.2,.8,h)),nova*.8);
 k=mix(k,mix(vec3(.50,.35,.19),vec3(.93,.76,.50),ss(.2,.8,h)),ss(.55,.05,fu)*.85); if(uSeiva>.003) k+=uSei*uSeiva*max(sul,fen)*(.5+.5*sin(vI.x*.55-uT*7.+se))*1.4;
 vec3 r=ilumina(k,vW,N,1.02,1.,1.); if(uSome>0.) r+=vec3(.50,.52,.18)*ss(.09,.0,so)*.7; o=vec4(uCru>.5?r*uBri:neblina(r,vW),1.); }
