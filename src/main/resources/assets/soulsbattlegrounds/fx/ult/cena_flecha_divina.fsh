#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The world and the sky of this attack in one pass over the finished picture, ported from the approved preview (forja/sukuna-remake by mod/extrair-divina.js).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt; uniform float uAltY;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uCena,uProf; uniform mat4 uIP,uIV; uniform vec4 uAltR,uCorpo[8]; uniform vec2 uLonge; uniform float uDia,uGanho,uNuvem; uniform int uCorpos; vec3 gCena;
uniform vec4 uFogo;
vec3 azul(vec3 d){ return gCena; } float bloco(vec2 c){ return 0.; } float solQ(vec3 d){ return 0.; }

// luz da bola: cai com a distância, respeita a face do bloco e é tapada pelo que estiver no caminho (mapa de alturas)
float tapa(vec3 p, vec3 b){ vec3 d=b-p; float L=length(d); d/=L; float s=1., t=.55, raio=max(uBr,.6)/L, fim=min(L-uBr*.5,(uAltR.w-p.y)/max(d.y,.015)); for(int i=0;i<13;i++){ if(t>fim||s<.02) break; vec3 q=p+d*t; vec2 m=(q.xz-uAltR.xy)/uAltR.z; if(m.x<0.||m.y<0.||m.x>1.||m.y>1.) break; float h=(texture(uAlt,m).r+uAltY); s=min(s,smoothstep(-1.,1.,(q.y-h)/(t*raio+.05))); t+=.5+t*.21; } return s; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){
  vec3 amb=mix(vec3(1.),uAmb,uDark*uDia); base=mix(base,vec3(dot(base,vec3(.3,.55,.15))),uDes*uDark);
  if(uSombF>.003){ vec3 v=wp-uSomb.xyz; float a=dot(v,uSombD); float q=length(v-uSombD*a); amb*=mix(vec3(1.),vec3(.2,.17,.22),uSombF*step(0.,a)*(1.-ss(uSomb.w*.6,uSomb.w*(1.05+a*.004),q))); }
  vec3 c=base*face*ao*amb;
  if(uLuz>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola-p; float d=max(length(L)-uBr*.7,.5); float nl=dot(n,normalize(L)); float f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5&&f>.03?tapa(p+n*.12,uBola):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL*f*w; base*=uGanho; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  if(uLuz2>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola2-p; float d=max(length(L)-.4,.5); float nl=dot(n,normalize(L)); float f=uLuz2/(1.+d*d/(uAlc2*uAlc2)*2.6)*ss(uAlc2*4.2,uAlc2*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5&&f>.03?tapa(p+n*.12,uBola2):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL2*f*w; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  return c; }

in vec2 vT; out vec4 o;
vec2 plano(vec3 d, float h){ return uCam.xz+d.xz*((h-uCam.y)/max(d.y,.012)); }
float some(vec3 d, float h){ return ss(560.,150.,(h-uCam.y)/max(d.y,.012))*ss(.02,.1,d.y); }
float fb(vec3 p){ return texture(uN3,p).r*.55+texture(uN3,p*2.1+.3).g*.3+texture(uN3,p*4.3+.6).b*.15; }
vec3 brilho(vec3 d){ float g=max(dot(d,normalize(uBola-uCam)),0.), k=max(dot(d,normalize(uBola2-uCam)),0.); return uCorL*uLuz*(.1+.25*uDark)*(pot(g,7.)*.42+pot(g,60.)*.5)+uCorL2*uLuz2*(.1+.25*uDark)*(pot(k,7.)*.42+pot(k,60.)*.5); }
// the golpe's sky, laid over the real one (gCena) as it reacts
uniform vec4 uRuas,uFuro; uniform vec2 uRumoR; uniform float uBreu,uChao,uChaoT; 
vec3 ceu(vec3 d){ vec3 s=gCena; if(uDark>.002){ float y=max(d.y,0.); vec3 r=mix(vec3(.40,.055,.02),vec3(.045,.008,.012),pot(y,.42)); float n=fb(vec3(d.xz/(abs(d.y)+.32)*.16,uT*.006)); r*=.55+ss(.40,.62,n); s=mix(s,r,uDark); } s+=brilho(d); 
 if(uFuro.w>.003&&d.y>.01){ vec2 q=uCam.xz+d.xz*(330.+uChao-uCam.y)/d.y-uFuro.xy; float r=length(q), an=atan(q.y,q.x), n=(texture(uN3,vec3(cos(an)*.22,sin(an)*.22,uT*.01)).r-.5)*1.8+(texture(uN3,vec3(q*.0013,uT*.012)).g-.5)*1.6; float e=(r*(1.-.16*n)-uFuro.z)/max(uFuro.z,1.); float dentro=ss(.0,-.22,e), be=exp(-abs(e)*(e>0.?3.2:6.)); s=mix(s,vec3(.62,.15,.03)*(.35+.9*exp(-r/max(uFuro.z,1.)*2.2)),dentro*uFuro.w*.8); s+=vec3(.80,.24,.04)*be*(.25+.75*ss(-.2,.5,n))*uFuro.w*ss(.01,.10,d.y); }
 return max(s,vec3(0.))*(1.-uBreu); }
vec3 pinta(float h){ vec3 c=vec3(.27,.014,.016); c=mix(c,vec3(.80,.085,.018),ss(.09,.13,h)); c=mix(c,vec3(.98,.36,.03),ss(.29,.33,h)); c=mix(c,vec3(1.04,.70,.12),ss(.52,.56,h)); return mix(c,vec3(1.16,1.04,.70),ss(.80,.84,h)); }
// the expansion's streets turn to fire running to him: x = how far in it has lit (from outside), y = how strong; uRumoR = the avenue (his way when he began)
void ruas(inout vec3 c, vec3 w, vec3 n){ vec2 v=w.xz-uRuas.zw; v=vec2(dot(v,vec2(uRumoR.y,-uRumoR.x)),dot(v,uRumoR.xy)); float r=length(v), n0=texture(uN3,vec3(v*.013,.3)).r-.5; float a=ss(0.,9.,r-uRuas.x+n0*46.)*uRuas.y*ss(330.,150.,r); if(a<.002) return;
 vec2 e=(texture(uN3,vec3(v*.045,.6)).rg-.5)*3.2; vec2 g=v+e; float A=abs(g.x)-6.5, B=abs(g.y+11.)-6., C=abs(mod(g.x+25.,50.)-25.)-4.4, D=abs(mod(g.y+11.+31.,62.)-31.)-4.2; float d=min(min(A,B),min(C,D)); if(w.y>uChao+2.5||n.y<.5) d=max(d,1.);
 bool longo=min(A,C)<min(B,D); vec2 P=longo?vec2(g.x,abs(v.y)):vec2(g.y,abs(v.x)); float m=texture(uN3,vec3(P.x*.10,P.y*.022+uT*.33,longo?.2:.5)).r*.55+texture(uN3,vec3(P.x*.27,P.y*.06+uT*.62,longo?.7:.1)).g*.45;
 float h=.20+(m-.42)*2.9-.80*(1.-uRuas.y)+.35*ss(.0,.25,a)*ss(.6,.2,a)-.5*ss(-1.6,.6,d); float t=ss(.04,.12,a)*ss(.55,-.35,d+(m-.5)*3.); c=mix(c,pinta(max(h,.12)),t);
 c=mix(c,c*.6+vec3(.55,.09,.018)*exp(-max(d,0.)*.42)*(.5+m),(1.-t)*a*.55); }
vec3 lugar(ivec2 p, float z){ vec4 a=uIP*vec4((vec2(p)+.5)/vec2(textureSize(uProf,0))*2.-1.,z*2.-1.,1.); return (uIV*vec4(a.xyz/a.w,1.)).xyz; }
// the face's direction, from the neighbours on the same surface (the closest in depth on each side), so the edges stay clean
vec3 face(ivec2 p, vec3 w, float z){ ivec2 T=textureSize(uProf,0)-1; float a=texelFetch(uProf,max(p-ivec2(1,0),ivec2(0)),0).r, b=texelFetch(uProf,min(p+ivec2(1,0),T),0).r, c=texelFetch(uProf,max(p-ivec2(0,1),ivec2(0)),0).r, d=texelFetch(uProf,min(p+ivec2(0,1),T),0).r;
 vec3 x=abs(a-z)<abs(b-z)?w-lugar(p-ivec2(1,0),a):lugar(p+ivec2(1,0),b)-w; vec3 y=abs(c-z)<abs(d-z)?w-lugar(p-ivec2(0,1),c):lugar(p+ivec2(0,1),d)-w; vec3 n=normalize(cross(x,y)); if(dot(n,w-uCam)>0.) n=-n; vec3 q=abs(n); if(q.x>.96) n=vec3(sign(n.x),0.,0.); else if(q.y>.96) n=vec3(0.,sign(n.y),0.); else if(q.z>.96) n=vec3(0.,0.,sign(n.z)); return n; }
void main(){ ivec2 px=ivec2(gl_FragCoord.xy); gCena=texelFetch(uCena,px,0).rgb; float z=texelFetch(uProf,px,0).r; vec3 longe=lugar(px,1.); vec3 d=normalize(longe-uCam); vec3 vW=z<1.?lugar(px,z):uCam+d*1e4; float dist=length(vW-uCam);
 bool vazio=z>=1.; float fo=.05+dist*dist*8e-6; if(!vazio&&vW.y>uNuvem-fo&&vW.y<uNuvem+4.6+fo){ vec2 m=(vW.xz-uAltR.xy)/uAltR.z; vazio=m.x<0.||m.y<0.||m.x>1.||m.y>1.||(texture(uAlt,m).r+uAltY)<vW.y-1.5; }
 vec3 vN0=vec3(0.); if(vazio&&d.y<-.002&&uCam.y>uChao){ float t=(uCam.y-uChao)/-d.y; if(t<900.){ vazio=false; vW=uCam+d*t; dist=t; vN0=vec3(0.,1.,0.); gCena=mix(gCena,vec3(.30,.27,.27)*(.9+.2*h1(floor(vec3(vW.x,0.,vW.z)))),uChaoT); } }
 if(vazio){ vec3 s=ceu(d); s=mix(s,vec3(dot(s,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza); o=vec4(s,1.); return; }
 vec3 vN=vN0.y>.5?vN0:face(px,vW,z); float corpo=0.; for(int i=0;i<uCorpos;i++){ vec3 q=vW-uCorpo[i].xyz; if(q.y>-.02&&q.y<uCorpo[i].w+.45&&length(q.xz)<.95&&!(q.y<.06&&vN.y>.9)) corpo=1.; }
 vec3 bl=floor(vW-vN*.5)+.5; vec3 c=ilumina(gCena,vW+vN*.01,vN,1.,1.,corpo>.5?.25:1.); if(corpo>.5) c+=gCena*uGanho*uDark*.34*(.72+.28*vN.y)+uCorL*uLuz*.05;
 float dw=length(vW.xz-uImp.xz); if(uOndaF>.003&&corpo<.5){ float k=dw-uOnda; float a=exp(-abs(k)*(k>0.?1.6:.34))*uOndaF; a*=.55+.9*texture(uN3,vec3(vW.xz*.09,uT*.2)).r; c+=uOndaC*a*1.3+vec3(1.)*a*a*.5; }
 if(uRuas.y>.003&&corpo<.5) ruas(c,vW,vN);
 if(uRachaF>.003&&corpo<.5){ vec3 g=(floor(vW*8.-vN*.5)+.5)/8.; vec2 v=g.xz-uImp.xz; float d=length(v)+abs(g.y)*.6, an=atan(v.y,v.x)*2.2282; float n1=texture(uN3,vec3(g.xz*.021,.3)).r-.5, n2=texture(uN3,vec3(g.xz*.083,.7)).g-.5; float an2=an+(n1*2.6+n2*.7)*ss(0.,16.,d); float k=floor(an2+.5), of=(h1(vec3(k,5.,2.))-.5)*.5; float li=abs(an2-k-of)*d*.45; float w=(.42*(1.-d/150.)+.1)*ss(-4.,14.,d); float re=abs(texture(uN3,vec3(g.xz*.031,.12)).b-.5+n2*.12)*26.; float vivo=ss(uRacha,uRacha-9.,d+n2*10.); float zona=ss(150.,60.,d); float q=min(li-w,re-.16+d*.012); float l=ss(.06,-.12,q)*vivo; float ha=exp(-max(q,0.)*1.1)*vivo*zona*ss(-6.,26.,d); float pul=.85+.15*sin(uT*9.+d*.35); c=mix(c,mix(uQ1,uQ2,ss(.02,-.3,q)),l*uRachaF); c+=uQ1*ha*uRachaF*pul*(.35+.5*max(vN.y,0.)); }
 if(uBrasa>.003&&corpo<.5&&bl.y<uImp.y+1.&&vW.y>uImp.y-uR){ float q=h1(bl+7.); float m=ss(uR*1.02,uR*.2,dw)*ss(uImp.y+1.2,uImp.y-.6,vW.y); float v=texture(uN3,floor(vW*4.)/4.*.085).g; float veio=pot(1.-abs(v-.5)*2.,10.); float a=ss(q*.75+.02,q*.75+.24,uBrasa*(.45+.75*m))*m; c=mix(c,mix(uQ1,uQ2,uBrasa*.8),a*(.42+.4*q)); c+=mix(uQ1,uQ2,.75)*veio*m*uBrasa*1.1; }

 float f=ss(uLonge.x,uLonge.y,length(vW.xz-uCam.xz)); vec3 fg=uFogE; vec3 v=normalize(vW-uCam); fg+=uCorL*.16*uLuz*pot(max(dot(v,normalize(uBola-uCam)),0.),6.); c=mix(c,fg,f*uDark); c=mix(c,ceu(normalize(vec3(d.x,max(abs(d.y),.015),d.z))),ss(.5,1.,f)*(1.-corpo));
 c=mix(c,vec3(dot(c,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza*(corpo>.5?.25:1.));
 o=vec4(max(c,vec3(0.)),1.); }
