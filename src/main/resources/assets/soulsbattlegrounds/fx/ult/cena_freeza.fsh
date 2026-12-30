#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The world and the sky of Freeza Poder Total's attacks in one pass over the finished picture, ported from the approved preview (forja/freeza-boss-remake by mod/extrair-freeza.js).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt; uniform float uAltY;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uCena,uProf; uniform mat4 uIP,uIV; uniform vec4 uAltR,uCorpo[8]; uniform vec2 uLonge; uniform float uDia,uGanho,uNuvem; uniform int uCorpos; vec3 gCena;
vec3 azul(vec3 d){ return gCena; } float bloco(vec2 c){ return 0.; } float solQ(vec3 d){ return 0.; }

// luz da bola: cai com a distância, respeita a face do bloco e é tapada pelo que estiver no caminho (mapa de alturas)
float tapa(vec3 p, vec3 b){ vec3 d=b-p; float L=length(d); d/=L; float s=1., t=.55, raio=max(uBr,.6)/L, fim=min(L-uBr*.5,(uAltR.w-p.y)/max(d.y,.015)); for(int i=0;i<13;i++){ if(t>fim||s<.02) break; vec3 q=p+d*t; vec2 m=(q.xz-uAltR.xy)/uAltR.z; if(m.x<0.||m.y<0.||m.x>1.||m.y>1.) break; float h=(texture(uAlt,m).r+uAltY); s=min(s,smoothstep(-1.,1.,(q.y-h)/(t*raio+.05))); t+=.5+t*.21; } return s; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){
  vec3 amb=mix(vec3(1.),uAmb,uDark*uDia); base=mix(base,vec3(dot(base,vec3(.3,.55,.15))),uDes*uDark);
  if(uSombF>.003){ vec3 v=wp-uSomb.xyz; float a=dot(v,uSombD); float q=length(v-uSombD*a); amb*=mix(vec3(1.),vec3(.2,.17,.22),uSombF*step(0.,a)*(1.-ss(uSomb.w*.6,uSomb.w*(1.05+a*.004),q))); }
  vec3 c=base*face*ao*amb;
  if(uLuz>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola-p; float d=max(length(L)-uBr*.7,.5); float nl=dot(n,normalize(L)); float f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5&&f>.03?tapa(p+n*.12,uBola):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL*f*w; base*=uGanho; float br=dot(base,vec3(.3,.55,.15)); if(uTinge>.5){ float k=clamp(f*w*1.05,0.,.9), lu=mix(br*face*ao,dot(c,vec3(.3,.55,.15)),uDia); c=mix(c,uCorL*(lu*1.15+.16)+uCorL*uCorL*.12+c*.12,k); } else c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  if(uLuz2>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola2-p; float d=max(length(L)-.4,.5); float nl=dot(n,normalize(L)); float f=uLuz2/(1.+d*d/(uAlc2*uAlc2)*2.6)*ss(uAlc2*4.2,uAlc2*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5&&f>.03?tapa(p+n*.12,uBola2):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL2*f*w; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  return c; }

in vec2 vT; out vec4 o;
vec2 plano(vec3 d, float h){ return uCam.xz+d.xz*((h-uCam.y)/max(d.y,.012)); }
float some(vec3 d, float h){ return ss(560.,150.,(h-uCam.y)/max(d.y,.012))*ss(.02,.1,d.y); }
float fb(vec3 p){ return texture(uN3,p).r*.55+texture(uN3,p*2.1+.3).g*.3+texture(uN3,p*4.3+.6).b*.15; }
vec3 brilho(vec3 d){ if(uTinge>.5) return vec3(0.); float g=max(dot(d,normalize(uBola-uCam)),0.), k=max(dot(d,normalize(uBola2-uCam)),0.); return uCorL*uLuz*(.1+.25*uDark)*(pot(g,7.)*.42+pot(g,60.)*.5)+uCorL2*uLuz2*(.1+.25*uDark)*(pot(k,7.)*.42+pot(k,60.)*.5); }
// the golpe's sky, laid over the real one (gCena) as it reacts
uniform vec3 uZen,uHor,uNuv; uniform vec4 uAro; uniform float uFogoC,uEstr,uRosa;
float estrelas(vec3 d){ vec3 a=abs(d); float m=max(a.x,max(a.y,a.z)); vec3 q=d/m; vec2 u=a.x==m?q.yz:a.y==m?q.xz:q.xy; float l=a.x==m?1.+step(0.,d.x):a.y==m?3.+step(0.,d.y):5.+step(0.,d.z); vec2 g=u*34., c=floor(g), f=g-c; float h=h1(vec3(c+60.,l*7.)); if(h<.86) return 0.; vec2 o=.25+.5*vec2(h1(vec3(c+9.,l)),h1(vec3(c+31.,l+4.))); float t=.045+.07*fract(h*91.), k=.6+.4*sin(uT*(1.+3.*fract(h*37.))+h*400.); return max(abs(f.x-o.x),abs(f.y-o.y))<t?(.35+.65*fract(h*53.))*k:0.; }
vec3 ceu(vec3 d){ vec3 s=gCena; s*=1.-.42*min(uDark*1.4,1.); if(uDark>.003){ float y=max(d.y,0.); vec3 f=mix(uHor,uZen,pot(ss(0.,.62,y),.7)); f+=(vec3(.85,.88,1.)*estrelas(d)*1.3)*uEstr*ss(.03,.25,d.y); vec3 gl=normalize(uBola-uCam); float g=max(dot(d,gl),0.), lz=min(uLuz,1.4); f+=uCorL*lz*(pot(g,5.)*.12+pot(g,28.)*.18); vec2 c0=plano(d,120.), v=c0-uAro.xy; float L=length(v), gi=26./(L+40.)+uT*.02, s1=sin(gi), c1=cos(gi); vec2 vg=mat2(c1,-s1,s1,c1)*v; float n=fb(vec3(vg*.0021,.31+uT*.006)), n2=fb(vec3(vg*.0068,.62-uT*.01)), n3=fb(vec3((vg-normalize(v+.01)*14.)*.0068,.62-uT*.01)); float m=ss(.50,.60,n*.66+n2*.42)*some(d,120.); float ab=uAro.z>.5?ss(uAro.z*.80+(n2-.5)*34.,uAro.z*1.08+(n2-.5)*34.,L):1., bo=uAro.z>.5?exp(-abs(L-uAro.z)*.030):0.; float re=clamp(.5+(n2-n3)*7.,0.,1.); vec3 nv=mix(uZen*.55+uHor*.12,uNuv,ss(.36,.42,re)*.30+ss(.64,.69,re)*.30); nv+=uNuv*(bo*uAro.w*.62+exp(-L/85.)*lz*.14); f=mix(f,nv,m*ab*.88); if(uFogoC>.003){ float q=fb(vec3(d.x*.5,d.y*.8-uT*.03,d.z*.5)); vec3 fo=mix(vec3(1.15,.55,.18),vec3(.62,.15,.06),ss(0.,.5,y+(q-.5)*.4)); fo=mix(fo,vec3(1.25,.90,.45),ss(.30,.0,y)*.6); fo=mix(fo,fo.r*vec3(1.,.30,.66),uRosa); f=mix(f,fo,uFogoC*ss(1.1,.1,y+(q-.5)*.5)); } s=mix(s,f,ss(.45,.92,uDark)); } s+=brilho(d); return max(s,vec3(0.)); }
// the trench still hot behind the beam. uVa = its two ends, uVb = how far it is open, strength, ground, half width
uniform vec4 uVa,uVb;
vec3 vala(vec3 c, vec3 vW){ vec2 ab=uVa.zw-uVa.xy; float k=clamp(dot(vW.xz-uVa.xy,ab)/dot(ab,ab),0.,1.), d=length(vW.xz-uVa.xy-ab*k); if(k>uVb.x||d>uVb.w*5.) return c; vec3 g=floor(vW*8.)/8.; float n=texture(uN3,g*.085).g, ve=pot(1.-abs(n-.5)*2.,9.), fu=ss(uVb.z+.6,uVb.z-3.,vW.y)*ss(uVb.w*1.7,uVb.w*.8,d), fr=exp(-max(uVb.x-k,0.)*3.); float a=fu*(.40+.45*fr); c=mix(c,mix(uQ1,uQ2,.25+.6*fr),clamp(a*uVb.y,0.,.92)); c+=mix(uQ1,uQ2,.75)*(ve*fu*1.2+exp(-d*.55)*.30)*uVb.y; return c; }
vec3 lugar(ivec2 p, float z){ vec4 a=uIP*vec4((vec2(p)+.5)/vec2(textureSize(uProf,0))*2.-1.,z*2.-1.,1.); return (uIV*vec4(a.xyz/a.w,1.)).xyz; }
// the face's direction, from the neighbours on the same surface (the closest in depth on each side), so the edges stay clean
vec3 face(ivec2 p, vec3 w, float z){ ivec2 T=textureSize(uProf,0)-1; float a=texelFetch(uProf,max(p-ivec2(1,0),ivec2(0)),0).r, b=texelFetch(uProf,min(p+ivec2(1,0),T),0).r, c=texelFetch(uProf,max(p-ivec2(0,1),ivec2(0)),0).r, d=texelFetch(uProf,min(p+ivec2(0,1),T),0).r;
 vec3 x=abs(a-z)<abs(b-z)?w-lugar(p-ivec2(1,0),a):lugar(p+ivec2(1,0),b)-w; vec3 y=abs(c-z)<abs(d-z)?w-lugar(p-ivec2(0,1),c):lugar(p+ivec2(0,1),d)-w; vec3 n=normalize(cross(x,y)); if(dot(n,w-uCam)>0.) n=-n; vec3 q=abs(n); if(q.x>.96) n=vec3(sign(n.x),0.,0.); else if(q.y>.96) n=vec3(0.,sign(n.y),0.); else if(q.z>.96) n=vec3(0.,0.,sign(n.z)); return n; }
void main(){ ivec2 px=ivec2(gl_FragCoord.xy); gCena=texelFetch(uCena,px,0).rgb; float z=texelFetch(uProf,px,0).r; vec3 longe=lugar(px,1.); vec3 d=normalize(longe-uCam); vec3 vW=z<1.?lugar(px,z):uCam+d*1e4; float dist=length(vW-uCam);
 bool vazio=z>=1.; float fo=.05+dist*dist*8e-6; if(!vazio&&vW.y>uNuvem-fo&&vW.y<uNuvem+4.6+fo){ vec2 m=(vW.xz-uAltR.xy)/uAltR.z; vazio=m.x<0.||m.y<0.||m.x>1.||m.y>1.||(texture(uAlt,m).r+uAltY)<vW.y-1.5; }
 if(vazio){ vec3 s=ceu(d); s=mix(s,vec3(dot(s,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza); o=vec4(s,1.); return; }
 vec3 vN=face(px,vW,z); float corpo=0.; for(int i=0;i<uCorpos;i++){ vec3 q=vW-uCorpo[i].xyz; if(q.y>-.02&&q.y<uCorpo[i].w+.45&&length(q.xz)<.95&&!(q.y<.06&&vN.y>.9)) corpo=1.; }
 vec3 bl=floor(vW-vN*.5)+.5; vec3 c=ilumina(gCena,vW+vN*.01,vN,1.,1.,corpo>.5?.25:1.); if(corpo>.5) c+=gCena*uGanho*uDark*.34*(.72+.28*vN.y)+uCorL*uLuz*.05;
 float dw=length(vW.xz-uImp.xz); if(uOndaF>.003&&corpo<.5){ float k=dw-uOnda; float a=exp(-abs(k)*(k>0.?1.6:.34))*uOndaF; a*=.55+.9*texture(uN3,vec3(vW.xz*.09,uT*.2)).r; c+=uOndaC*a*1.3+vec3(1.)*a*a*.5; }
 if(uVb.y>.003&&corpo<.5) c=vala(c,vW);
 if(uRachaF>.003&&corpo<.5){ vec3 g=(floor(vW*8.-vN*.5)+.5)/8.; vec2 v=g.xz-uImp.xz; float d=length(v)+abs(g.y)*.6, an=atan(v.y,v.x)*2.2282; float n1=texture(uN3,vec3(g.xz*.021,.3)).r-.5, n2=texture(uN3,vec3(g.xz*.083,.7)).g-.5; float an2=an+(n1*2.6+n2*.7)*ss(0.,16.,d); float k=floor(an2+.5), of=(h1(vec3(k,5.,2.))-.5)*.5; float li=abs(an2-k-of)*d*.45; float w=(.42*(1.-d/150.)+.1)*ss(-4.,14.,d); float re=abs(texture(uN3,vec3(g.xz*.031,.12)).b-.5+n2*.12)*26.; float vivo=ss(uRacha,uRacha-9.,d+n2*10.); float zona=ss(150.,60.,d); float q=min(li-w,re-.16+d*.012); float l=ss(.06,-.12,q)*vivo; float ha=exp(-max(q,0.)*1.1)*vivo*zona*ss(-6.,26.,d); float pul=.85+.15*sin(uT*9.+d*.35); c=mix(c,mix(uQ1,uQ2,ss(.02,-.3,q)),l*uRachaF); c+=uQ1*ha*uRachaF*pul*(.35+.5*max(vN.y,0.)); }
 if(uBrasa>.003&&corpo<.5&&bl.y<uImp.y+1.&&vW.y>uImp.y-uR){ float q=h1(bl+7.); float m=ss(uR*1.02,uR*.2,dw)*ss(uImp.y+1.2,uImp.y-.6,vW.y); float v=texture(uN3,floor(vW*4.)/4.*.085).g; float veio=pot(1.-abs(v-.5)*2.,10.); float a=ss(q*.75+.02,q*.75+.24,uBrasa*(.45+.75*m))*m; c=mix(c,mix(uQ1,uQ2,uBrasa*.8),a*(.42+.4*q)); c+=mix(uQ1,uQ2,.75)*veio*m*uBrasa*1.1; }

 float f=ss(uLonge.x,uLonge.y,length(vW.xz-uCam.xz)); vec3 fg=uFogE; vec3 v=normalize(vW-uCam); fg+=uCorL*.16*uLuz*pot(max(dot(v,normalize(uBola-uCam)),0.),6.); c=mix(c,fg,f*uDark); c=mix(c,ceu(normalize(vec3(d.x,max(abs(d.y),.015),d.z))),ss(.5,1.,f)*(1.-corpo));
 c=mix(c,vec3(dot(c,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza*(corpo>.5?.25:1.));
 o=vec4(max(c,vec3(0.)),1.); }
