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
uniform int uPal; vec3 rampa(vec3 a,vec3 b,vec3 c,vec3 d,float h){ vec3 k=mix(a,b,ss(.02,.30,h)); k=mix(k,c,ss(.30,.58,h)); return mix(k,d,ss(.62,.96,h)); }
vec3 ki(float h){ if(uPal==1) return rampa(vec3(.10,.02,.24),vec3(.34,.09,.80),vec3(.72,.42,1.06),vec3(1.12,1.02,1.2),h); if(uPal==2) return rampa(vec3(.30,.045,.0),vec3(.70,.17,.0),vec3(.96,.50,.0),vec3(1.0,.86,.20),h); return rampa(vec3(.20,.015,.26),vec3(.72,.05,.60),vec3(1.04,.32,.82),vec3(1.24,1.10,1.18),h); }
vec3 h3(vec3 p){ return vec3(h1(p),h1(p+17.3),h1(p+41.7)); }
// grãos: distância até a beirada da célula (0 = na beirada) e o número da célula
vec2 grao3(vec3 p){ vec3 b=floor(p-.5), f=p-b; float a=9., c=9., id=0.; for(int k=0;k<8;k++){ vec3 g=vec3(float(k&1),float((k>>1)&1),float((k>>2)&1)); vec3 o=.5+(h3(b+g)-.5)*.78; float d=length(g+o-f); if(d<a){ c=a; a=d; id=h1(b+g+3.3); } else if(d<c) c=d; } return vec2(c-a,id); }
void eixos(vec3 d, out vec3 x, out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
const vec4 FORA=vec4(2.,2.,2.,1.);
// a Supernova do anime: brasa salpicada, manchas largas do vinho ao âmbar cobertas de pontinhos acesos de tamanhos diferentes, que piscam
vec2 ponto3(vec3 p){ vec3 b=floor(p-.5), f=p-b; float a=9., id=0.; for(int k=0;k<8;k++){ vec3 g=vec3(float(k&1),float((k>>1)&1),float((k>>2)&1)); float i=h1(b+g+3.3); float d=length(g+.5+(h3(b+g)-.5)*.86-f)/(.40+.75*i); if(d<a){ a=d; id=i; } } return vec2(a,id); }
float pele(vec3 d, float esc, float t, out float man){ vec3 q=d+.10*vec3(gn(d*2.3+t*.06),gn(d*2.3+9.-t*.05),gn(d*2.3+21.+t*.04)); man=gn(q*1.7+vec3(t*.05,-t*.07,4.))*.85+gn(q*4.1-vec3(0.,t*.12,2.))*.55; vec2 a=ponto3(q*esc*1.15+man*.5+vec3(0.,t*.10,0.)), b=ponto3(q*esc*2.5+7.-vec3(t*.08,0.,t*.13)); float pa=.5+.5*sin(t*(1.2+2.*a.y)+a.y*40.), pb=.5+.5*sin(t*(1.8+3.*b.y)+b.y*70.); float la=ss(.82,.18,a.x)*ss(.15,.8,a.y), lb=ss(.72,.18,b.x)*ss(.2,.8,b.y); float ac=ss(-.55,.45,man); return .29+.36*man+.10*gn(q*esc*1.7+t*.2)+la*(.10+.20*pa)*(.45+.75*ac)+lb*(.16+.30*pb)*(.35+.85*ac); }
uniform float uGi,uGrao,uFrio,uRas,uCal,uHal,uDo; in vec3 vD,vW,vN; out vec4 o; void main(){ if(uHal>.5?gl_FrontFacing:uDo<.5&&!gl_FrontFacing) discard; vec3 d=normalize(vD), vi=normalize(uCam-vW); float f=dot(normalize(vN),vi); bool den=!gl_FrontFacing; f=abs(f); if(uHal>.5){ float ra=gn(d*2.4+vec3(0.,uT*.3,0.)), a=pot(f,2.6)*(.80+.25*ra); vec3 hc=mix(vec3(1.0,.45,.45),vec3(1.0,.74,.16),ss(.12,.55,f)); o=vec4(hc*a,a*.55); return; } float c=cos(uGi), s=sin(uGi); vec3 q=vec3(d.x*c-d.z*s,d.y,d.x*s+d.z*c); float man, h=pele(q,uGrao,uT*1.6,man); h+=.08*pot(f,2.)+.55*pot(1.-f,3.2)+uCal;
 if(uDo>.5){ float g2=gn(q*uGrao*.45+vec3(0.,-uT*.5,0.))*.8+gn(q*uGrao*2.1-vec3(0.,uT*.9,0.))*.5; h+=g2*.12-.02-.10*ss(.1,.95,d.y); vec2 g=grao3(q*uGrao*.8+gn(q*3.)*.8); float br=ss(.16,.0,g.x); float cru=uFrio*ss(-.2,.25,uFrio*1.3-.55+gn(q*3.7)*.6+d.y*.2); h=mix(h,.02+.95*br*(1.-.6*uFrio)+.05*g.y,cru); if(uRas>.001){ float r=gn(q*4.3)*.55+gn(q*11.)*.32+(d.y-.45)*.55; float co=mix(.62,-.88,uRas); if(r>co) discard; h+=.75*ss(.10,.0,co-r)*(1.-.5*uFrio); } if(den) h=h*.55-.06; }
 vec3 k=ki(h); o=vec4(k,1.); }
