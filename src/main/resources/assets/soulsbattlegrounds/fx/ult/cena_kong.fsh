#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The world and the sky of this attack in one pass over the finished picture, ported from the approved preview (forja/ults-camera).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt; uniform float uAltY;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uCena,uProf; uniform mat4 uIP,uIV; uniform vec4 uAltR,uCorpo[8]; uniform vec2 uLonge; uniform float uDia,uGanho,uNuvem; uniform int uCorpos; vec3 gCena;
uniform vec2 uRumo;
vec3 gira(vec3 v){ return vec3(dot(v.xz,vec2(uRumo.y,-uRumo.x)),v.y,dot(v.xz,uRumo)); }
uniform float uCeuN;
uniform vec4 uPunho; uniform float uNu;
vec3 azul(vec3 d){ return gCena; } float bloco(vec2 c){ return 0.; } float solQ(vec3 d){ return 0.; }

// luz da bola: cai com a distância, respeita a face do bloco e é tapada pelo que estiver no caminho (mapa de alturas)
float tapa(vec3 p, vec3 b){ vec3 d=b-p; float L=length(d); d/=L; float s=1., t=.55, raio=max(uBr,.6)/L, fim=min(L-uBr*.5,(uAltR.w-p.y)/max(d.y,.015)); for(int i=0;i<26;i++){ if(t>fim||s<.02) break; vec3 q=p+d*t; vec2 m=(q.xz-uAltR.xy)/uAltR.z; if(m.x<0.||m.y<0.||m.x>1.||m.y>1.) break; float h=(texture(uAlt,m).r+uAltY); s=min(s,smoothstep(-1.,1.,(q.y-h)/(t*raio+.05))); t+=.42+t*.085; } return s; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){
  vec3 amb=mix(vec3(1.),uAmb,uDark*uDia); base=mix(base,vec3(dot(base,vec3(.3,.55,.15))),uDes*uDark);
  if(uSombF>.003){ vec3 v=wp-uSomb.xyz; float a=dot(v,uSombD); float q=length(v-uSombD*a); amb*=mix(vec3(1.),vec3(.2,.17,.22),uSombF*step(0.,a)*(1.-ss(uSomb.w*.6,uSomb.w*(1.05+a*.004),q))); }
  vec3 c=base*face*ao*amb;
  if(uLuz>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola-p; float d=max(length(L)-uBr*.7,.5); float nl=dot(n,normalize(L)); float f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5?tapa(p+n*.12,uBola):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL*f*w; base*=uGanho; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  if(uLuz2>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola2-p; float d=max(length(L)-.4,.5); float nl=dot(n,normalize(L)); float f=uLuz2/(1.+d*d/(uAlc2*uAlc2)*2.6)*ss(uAlc2*4.2,uAlc2*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5?tapa(p+n*.12,uBola2):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL2*f*w; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  return c; }

in vec2 vT; out vec4 o;
vec2 plano(vec3 d, float h){ return uCam.xz+d.xz*((h-uCam.y)/max(d.y,.012)); }
vec2 planoR(vec3 d, float h){ return gira(uCam).xz+d.xz*((h-uCam.y)/max(d.y,.012)); }
float some(vec3 d, float h){ return ss(560.,150.,(h-uCam.y)/max(d.y,.012))*ss(.02,.1,d.y); }
float fb(vec3 p){ return texture(uN3,p).r*.55+texture(uN3,p*2.1+.3).g*.3+texture(uN3,p*4.3+.6).b*.15; }
vec3 brilho(vec3 d){ float g=max(dot(d,normalize(uBola-uCam)),0.), k=max(dot(d,normalize(uBola2-uCam)),0.); return uCorL*uLuz*(.1+.25*uDark)*(pot(g,7.)*.42+pot(g,60.)*.5)+uCorL2*uLuz2*(.1+.25*uDark)*(pot(k,7.)*.42+pot(k,60.)*.5); }
// the golpe's sky, laid over the real one (gCena) as it reacts
vec3 ceu(vec3 d){ vec3 s; vec3 d0=d, cR=gira(uCam), iR=gira(uImp); d=gira(d0);
 float y=max(d.y,0.); vec3 f=azul(d); vec2 c0=planoR(d,96.); f=mix(f,vec3(.97,.985,1.),max(bloco(c0),0.)*some(d,78.)); f=mix(f,vec3(1.,.99,.86),solQ(d));
 // a muralha de nuvem no fim do mundo, em barrigas de três tons
 float az=atan(d.x,d.z), el=asin(clamp(d.y,0.,1.)); vec3 dh=normalize(vec3(d.x,0.,d.z)); vec3 e=vec3(dh.xz*.62,el*.8+.1); float n=texture(uN3,e).r*.8+texture(uN3,e*2.1+.3).g*.2, n2=1.-abs(texture(uN3,vec3(dh.xz*1.5,el*1.9+.4)).g-.5)*3.2, n3=1.-abs(texture(uN3,vec3(dh.xz*3.4,el*4.2)).b-.5)*3.2; float cor=n*.8+n2*.12+n3*.08; float top=.3+.42*ss(-.35,1.,dh.z)+(n-.5)*1.3+(n2-.5)*.13+(n3-.5)*.05; float m=ss(.012,-.012,el-top+(1.-uNu)*1.9);
 // o punho: palma, quatro nós, o polegar por cima; a beirada incha e balança
 vec2 q=vec2(az,el-.44)*vec2(1.,1.)/max(uPunho.x,.001); q+=vec2(sin(q.y*5.+uPunho.y*17.),sin(q.x*5.+uPunho.y*14.))*.07*uPunho.z; float sd=9.;
 { vec2 b=abs(q-vec2(0.,-.1))-vec2(.72,.42); sd=length(max(b,0.))+min(max(b.x,b.y),0.)-.16; for(int i=0;i<4;i++){ float I=float(i); vec2 c=q-vec2(-.6+.4*I,.4+.05*I*(3.-I)*.5); sd=min(sd,length(c*vec2(1.,.8))-.235); } vec2 b2=abs(q-vec2(.8,-.2))-vec2(.2,.16); sd=min(sd,length(max(b2,0.))-.15); }
 sd+=(n3-.5)*.12; float fu=step(.002,uPunho.x); float bur=ss(.03,-.03,sd)*fu; float bei=exp(-max(sd,0.)*7.)*fu;
 // os vincos dos dedos continuam de nuvem dentro do buraco
 float vin=0.; for(int i=0;i<3;i++){ float I=float(i); vin=max(vin,ss(.045,.02,abs(q.x+.4-.4*I+(n2-.5)*.1))*ss(.0,.1,q.y)*ss(.62,.45,q.y)); } bur*=1.-vin*.9;
 float lu=ss(.42,.68,cor)*.75+ss(0.,.6,el)*.25+bei*.45; float ton=ss(.3,.32,lu)*.34+ss(.5,.52,lu)*.33+ss(.7,.72,lu)*.33; vec3 nu=mix(vec3(.56,.66,.84),vec3(1.,.995,.98),mix(ton,lu,.35)); nu+=vec3(1.,.85,.62)*bei*.25; nu*=uCeuN; m=max(m,ss(.3,.05,sd)*fu); m*=1.-bur; vec3 dentro=uCeuN*mix(uCeuN*vec3(.3,.56,.98),vec3(1.,.93,.78),exp(-length(q)*1.7)*uPunho.w); f=mix(f,dentro,bur*.85*uNu); f=mix(f,nu,m*uNu);
 // o haki do rei escurece tudo por um instante: vermelho fechado com manchas pretas correndo pra fora
 float k=uDark; vec3 r=mix(vec3(.62,.06,.07),vec3(.09,.0,.02),ss(.0,.62,y)); float rr=length(d-normalize(vec3(0.,.12,1.))); float ma=fb(vec3(d.xy*1.1,d.z*.8)*(1.1-uPunho.y*.3)+uPunho.y*.12); r=mix(r,vec3(.012,0.,.006),ss(.46,.60,ma)); r+=vec3(1.,.25,.16)*exp(-rr*3.4)*.7; s=mix(f,r,k*ss(1.1,.75,rr*.5+(1.-k)*1.1)); return max(s,vec3(0.)); }
vec3 lugar(ivec2 p, float z){ vec4 a=uIP*vec4((vec2(p)+.5)/vec2(textureSize(uProf,0))*2.-1.,z*2.-1.,1.); return (uIV*vec4(a.xyz/a.w,1.)).xyz; }
// the face's direction, from the neighbours on the same surface (the closest in depth on each side), so the edges stay clean
vec3 face(ivec2 p, vec3 w, float z){ ivec2 T=textureSize(uProf,0)-1; float a=texelFetch(uProf,max(p-ivec2(1,0),ivec2(0)),0).r, b=texelFetch(uProf,min(p+ivec2(1,0),T),0).r, c=texelFetch(uProf,max(p-ivec2(0,1),ivec2(0)),0).r, d=texelFetch(uProf,min(p+ivec2(0,1),T),0).r;
 vec3 x=abs(a-z)<abs(b-z)?w-lugar(p-ivec2(1,0),a):lugar(p+ivec2(1,0),b)-w; vec3 y=abs(c-z)<abs(d-z)?w-lugar(p-ivec2(0,1),c):lugar(p+ivec2(0,1),d)-w; vec3 n=normalize(cross(x,y)); if(dot(n,w-uCam)>0.) n=-n; vec3 q=abs(n); if(q.x>.96) n=vec3(sign(n.x),0.,0.); else if(q.y>.96) n=vec3(0.,sign(n.y),0.); else if(q.z>.96) n=vec3(0.,0.,sign(n.z)); return n; }
void main(){ ivec2 px=ivec2(gl_FragCoord.xy); gCena=texelFetch(uCena,px,0).rgb; float z=texelFetch(uProf,px,0).r; vec3 longe=lugar(px,1.); vec3 d=normalize(longe-uCam); vec3 vW=z<1.?lugar(px,z):uCam+d*1e4; float dist=length(vW-uCam);
 bool vazio=z>=1.; float fo=.05+dist*dist*8e-6; if(!vazio&&vW.y>uNuvem-fo&&vW.y<uNuvem+4.6+fo){ vec2 m=(vW.xz-uAltR.xy)/uAltR.z; vazio=m.x<0.||m.y<0.||m.x>1.||m.y>1.||(texture(uAlt,m).r+uAltY)<vW.y-1.5; }
 if(vazio){ vec3 s=ceu(d); s=mix(s,vec3(dot(s,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza); o=vec4(s,1.); return; }
 vec3 vN=face(px,vW,z); float corpo=0.; for(int i=0;i<uCorpos;i++){ vec3 q=vW-uCorpo[i].xyz; if(q.y>-.02&&q.y<uCorpo[i].w+.45&&length(q.xz)<.95&&!(q.y<.06&&vN.y>.9)) corpo=1.; }
 vec3 bl=floor(vW-vN*.5)+.5; vec3 c=ilumina(gCena,vW+vN*.01,vN,1.,1.,corpo>.5?.25:1.);
 float dw=length(vW.xz-uImp.xz); if(uOndaF>.003&&corpo<.5){ float k=dw-uOnda; float a=exp(-abs(k)*(k>0.?1.6:.34))*uOndaF; a*=.55+.9*texture(uN3,vec3(vW.xz*.09,uT*.2)).r; c+=uOndaC*a*1.3+vec3(1.)*a*a*.5; }

 float f=ss(uLonge.x,uLonge.y,length(vW.xz-uCam.xz)); vec3 fg=uFogE; vec3 v=normalize(vW-uCam); fg+=uCorL*.16*uLuz*pot(max(dot(v,normalize(uBola-uCam)),0.),6.); c=mix(c,fg,f*uDark); c=mix(c,ceu(normalize(vec3(d.x,max(d.y,.015),d.z))),ss(.5,1.,f)*(1.-corpo));
 c=mix(c,vec3(dot(c,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza*(corpo>.5?.25:1.));
 o=vec4(max(c,vec3(0.)),1.); }
