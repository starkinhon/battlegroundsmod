#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GENERATED from the approved preview by forja/sukuna-aberta-v2/mod/extrair-aberta.js: change it there, not here.
// Sukuna's open Domain over the finished picture of the world: the red sky, the black that comes in along the ground, the white of the pool, the cuts on whatever they touch, the land turned to paper.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
uniform float uVerm,uNanq,uCw[12]; uniform vec4 uCa[12],uCb[12]; uniform int uNC; uniform float uMaos,uInv;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 vermelho(float l){ vec3 r=mix(vec3(.03,.0,.01),vec3(.34,.006,.026),ss(.05,.4,l)); r=mix(r,vec3(.78,.05,.045),ss(.34,.74,l)); return mix(r,vec3(1.,.5,.4),ss(.8,1.06,l)); }
vec3 tinta(float l){ return mix(mix(vec3(.018),vec3(.42),ss(.2,.25,l)),vec3(.95),ss(.44,.5,l)); }
vec3 grada(vec3 c, float k){ float l=dot(c,vec3(.3,.55,.15)); c=mix(c,vermelho(l),uVerm*k); return mix(c,tinta(l),uNanq*ss(0.,.3,k)); }
// linha preta de contorno branco fino onde o corte passa
vec3 cortes(vec3 c, vec3 p){ if(uNC<1) return c; float px=distance(p,uCam)*.0011; for(int i=0;i<12;i++){ if(i>=uNC) break; float w=uCw[i]; if(w<.001) continue; float q=length(p-uCb[i].xyz)/uCb[i].w; if(q>1.) continue; float s=abs(dot(uCa[i].xyz,p)-uCa[i].w), k=(1.-q*q)*w; float a=k+px*1.1, b=a+px*1.25; float vv=ss(.004,.03,k); c=mix(c,vec3(1.),ss(b+px*.5,b-px*.5,s)*vv); c=mix(c,vec3(.01),ss(a+px*.5,a-px*.5,s)*vv); } return c; }
// tracinhos de nanquim: cada casa tem o seu, com rumo, tamanho e lugar próprios
float traco(vec2 p, float sem, float an){ float s=sin(an), k=cos(an); vec2 q=vec2(k*p.x+s*p.y,-s*p.x+k*p.y)*vec2(.62,3.1); q.x+=h1(vec3(floor(q.y),sem,2.))*7.; vec2 c=floor(q), f=q-c; float l=.25+.7*h1(vec3(c,sem)), o=(1.-l)*h1(vec3(c,sem+3.)), u=(f.x-o)/l; if(u<0.||u>1.) return 0.; float w=(.08+.26*h1(vec3(c,sem+5.)))*pot(max(4.*u*(1.-u),0.),.6); float y=abs(f.y-.5-.3*(h1(vec3(c,sem+7.))-.5)-(u-.5)*.25*(h1(vec3(c,sem+8.))-.5)); return ss(w+.05,w-.05,y)*step(.22,h1(vec3(c,sem+9.))); }
// quando a frente do golpe chega neste bloco: 0 = bola abrindo, 1 = Decadência correndo pelo chão e subindo, 2 = ao longo do tiro
float frente(vec3 bl){ if(uForma==3){ float n=(texture(uN3,vec3(bl.xz*.017,.3)).r-.5)*38.+(texture(uN3,vec3(bl.xz*.05,bl.y*.03+.6)).g-.5)*30.+h1(bl)*2.5; return max(length(bl.xz-uImp.xz)+n*ss(10.,40.,length(bl.xz-uImp.xz)),1.); } if(uForma==1){ float n=(texture(uN3,bl*.1125+.9).r-.5)*2.2, v=1.-abs(texture(uN3,bl*.0275+.4).g-.5)*2.4; return length(bl.xz-uImp.xz)*(.93+.2*n-.16*v*v)+max(bl.y-uImp.y,0.)*2.; } if(uForma==2) return dot(bl-uImp,uEixo)+h1(bl)*1.5; return length((vec3(bl.x,max(bl.y,uRaso),bl.z)-uImp)*vec3(1.,uEsc,1.))+h1(bl)*1.6; }

// luz da bola: cai com a distância, respeita a face do bloco e é tapada pelo que estiver no caminho (mapa de alturas)
float tapa(vec3 p, vec3 b){ return 1.; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){
  vec3 amb=mix(vec3(1.),uAmb,uDark); base=mix(base,vec3(dot(base,vec3(.3,.55,.15))),uDes*uDark);
  if(uSombF>.003){ vec3 v=wp-uSomb.xyz; float a=dot(v,uSombD); float q=length(v-uSombD*a); amb*=mix(vec3(1.),vec3(.2,.17,.22),uSombF*step(0.,a)*(1.-ss(uSomb.w*.6,uSomb.w*(1.05+a*.004),q))); }
  vec3 c=base*face*ao*amb;
  if(uLuz>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola-p; float d=max(length(L)-uBr*.7,.5); float nl=dot(n,normalize(L)); float f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5&&f>.03?tapa(p+n*.12,uBola):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL*f*w; float br=dot(base,vec3(.3,.55,.15)); if(uTinge>.5){ float k=clamp(f*w*1.05,0.,.9), lu=dot(c,vec3(.3,.55,.15)); c=mix(c,uCorL*(lu*1.15+.16)+uCorL*uCorL*.12+c*.12,k); } else c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  if(uLuz2>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola2-p; float d=max(length(L)-.4,.5); float nl=dot(n,normalize(L)); float f=uLuz2/(1.+d*d/(uAlc2*uAlc2)*2.6)*ss(uAlc2*4.2,uAlc2*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5&&f>.03?tapa(p+n*.12,uBola2):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL2*f*w; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  return c; }
vec3 neblina(vec3 c, vec3 wp, float cz){ float d=length(wp-uCam); float f=ss(uFog.x,uFog.y,d); vec3 v=normalize(wp-uCam); vec3 fg=mix(uFogD,uFogE,uDark); fg+=uCorL*.16*uLuz*uDark*pot(max(dot(v,normalize(uBola-uCam)),0.),6.); c=mix(c,fg,f); return grada(c,cz); }
// o preto do Sukuna invadindo: pinta o mundo por distância dele, com a frente em espinhos correndo no chão e subindo parede. Gente não passa por aqui
float invEsp(float a, float N, float se){ float x=(a/6.28318+.5)*N, i=floor(x), f=fract(x)-.5; float c=(h1(vec3(i,se,1.))-.5)*.5, w=.2+.3*h1(vec3(i,se,2.)), k=h1(vec3(i,se,3.)); return pot(clamp(1.-abs(f-c)/w,0.,1.),1.8)*(.1+k*k); }
vec3 invade(vec3 c, vec3 wp){ if(uInv<.01) return c; vec3 q=wp-vec3(0.,.6,0.); float r=length(q), x=r/uInv, a=atan(q.z,q.x)+.16*sin(x*2.6+1.)+.05*sin(x*7.); a=mod(a+3.14159,6.28318)-3.14159; float e=max(invEsp(a,19.,3.)*1.25,invEsp(a,41.,9.)*.7); float l=uInv*(.86+e)-r, w=.004+distance(wp,uCam)*.0022; if(r<uInv*.8||distance(uCam,vec3(0.,1.2,0.))<uInv*mix(.46,1.,ss(5.,32.,uInv))) l=9.; float red=w*2.2+.006*min(r,20.); c=mix(c,vec3(1.,.09,.05),ss(-w,0.,l)); return mix(c,vec3(0.),ss(red-w,red+w,l)); }
vec3 neblina(vec3 c, vec3 wp){ return invade(neblina(c,wp,1.),wp); }

uniform sampler2D uCena,uProf; uniform mat4 uIP,uIV,projectionMatrix,viewMatrix; uniform vec4 uCorpo[8],uGrade; uniform vec3 uOrig; uniform vec2 uLonge; uniform float uGanho,uNuvem,uVaz,uBri,uRimD; uniform int uCorpos; vec3 gCena;
uniform float uPreto; uniform vec3 uFoco,uFx,uFy; uniform vec4 uFn[6],uFm[6]; uniform float uFk[6],uFl[6];
in vec2 vT; out vec4 o;
// uGrade: his left and his front in the world (x, z of each); uOrig: where he opened it, from whole blocks
vec3 mundo(vec3 p){ return vec3(p.x*uGrade.x+p.z*uGrade.z,p.y,p.x*uGrade.y+p.z*uGrade.w); }
vec3 volta(vec3 p){ return vec3(p.x*uGrade.x+p.z*uGrade.y,p.y,p.x*uGrade.z+p.z*uGrade.w); }
vec2 plano(vec3 d, float h){ return uCam.xz+d.xz*((h-uCam.y)/max(d.y,.012)); }
float some(vec3 d, float h){ return ss(560.,150.,(h-uCam.y)/max(d.y,.012))*ss(.02,.1,d.y); }
float fb(vec3 p){ return texture(uN3,p).r*.55+texture(uN3,p*2.1+.3).g*.3+texture(uN3,p*4.3+.6).b*.15; }
vec3 ceu(vec3 d){ vec3 s;
 float fen=0., bei=0.; for(int i=0;i<6;i++){ float k=uFk[i]; if(k<=0.) continue; vec3 n=uFn[i].xyz, m=uFm[i].xyz; float x=dot(d,cross(n,m))/uFm[i].w; if(abs(x)>1.||dot(d,m)<0.) continue; float a=dot(d,n)-uFn[i].w, q=1.-x*x, w=k*.021*pot(q,1.6)*uFl[i]; float l=abs(a)-w; fen=max(fen,ss(.0012,-.0006,l)*step(.0004,w)); bei=max(bei,ss(.0052,.0036,l)*step(.0004,w)); d=normalize(d+cross(n,m)*sign(a)*k*q*.10*exp(-abs(a)*2.6)); }
 float y=max(d.y,0.); vec2 c0=plano(d,96.); float n=fb(vec3(c0*.0036,.2+uT*.012)), n2=fb(vec3(c0*.0125,.6-uT*.02));
 vec3 dia=gCena;
 vec3 r=mix(vec3(.84,.1,.04),vec3(.5,.012,.03),ss(0.,.55,y)); r=mix(r,vec3(.13,.0,.02),ss(.45,.68,n*.7+n2*.36)*some(d,96.)*.9); s=mix(dia,r,uVerm);
 // papel: riscos de pincel abrindo em leque a partir da boca
 vec3 e=normalize(d-uFoco*dot(d,uFoco)+1e-4); float an=atan(dot(e,uFx),dot(e,uFy)), af=acos(clamp(dot(d,uFoco),-1.,1.)); float ri=texture(uN3,vec3(an*1.9,af*.22-uT*.12,.4)).r*.6+texture(uN3,vec3(an*5.3,af*.5-uT*.2,.8)).g*.4; float cinz=mix(.98,.46,ss(.5,.56,ri)*ss(.25,.8,af)); cinz=mix(cinz,.05,ss(.6,.64,ri)*ss(.45,1.2,af)); s=mix(s,vec3(cinz),uNanq);
 { float hh2=texture(uN3,vec3(d.x*9.,d.y*1.2-uT*.25,d.z*9.)).r; vec3 fu=mix(vec3(.012),mix(vec3(.24,.0,.015),vec3(.012),uNanq),ss(.66,.69,hh2)*.5); s=mix(s,vec3(1.,.95,.93),bei*(1.-uNanq)); s=mix(s,fu,fen); }
 s*=1.-uPreto; return s; }
vec3 lugar(ivec2 p, float z){ vec4 a=uIP*vec4((vec2(p)+.5)/vec2(textureSize(uProf,0))*2.-1.,z*2.-1.,1.); return (uIV*vec4(a.xyz/a.w,1.)).xyz; }
// the face's direction in the world, from the neighbours on the same surface
vec3 face(ivec2 p, vec3 w, float z){ ivec2 T=textureSize(uProf,0)-1; float a=texelFetch(uProf,max(p-ivec2(1,0),ivec2(0)),0).r, b=texelFetch(uProf,min(p+ivec2(1,0),T),0).r, c=texelFetch(uProf,max(p-ivec2(0,1),ivec2(0)),0).r, d=texelFetch(uProf,min(p+ivec2(0,1),T),0).r;
 vec3 x=abs(a-z)<abs(b-z)?w-lugar(p-ivec2(1,0),a):lugar(p+ivec2(1,0),b)-w; vec3 y=abs(c-z)<abs(d-z)?w-lugar(p-ivec2(0,1),c):lugar(p+ivec2(0,1),d)-w; vec3 n=normalize(cross(x,y)); if(dot(n,w-uCam)>0.) n=-n; n=mundo(n); vec3 q=abs(n); if(q.x>.96) n=vec3(sign(n.x),0.,0.); else if(q.y>.96) n=vec3(0.,sign(n.y),0.); else if(q.z>.96) n=vec3(0.,0.,sign(n.z)); return n; }
void main(){ ivec2 px=ivec2(gl_FragCoord.xy); gCena=texelFetch(uCena,px,0).rgb*mix(1.,uGanho,max(uVerm,uNanq)); float z=texelFetch(uProf,px,0).r; vec3 d=normalize(lugar(px,1.)-uCam); vec3 vW=z<1.?lugar(px,z):uCam+d*1e4; float dist=length(vW-uCam); gl_FragDepth=z;
 bool vazio=z>=1.; float fo=.05+dist*dist*8e-6; if(!vazio&&vW.y>uNuvem-fo&&vW.y<uNuvem+4.6+fo) vazio=true;
 // who is here: 1 him, 2 anybody else
 int gente=0; if(!vazio&&dist<90.) for(int i=0;i<uCorpos;i++){ vec3 q=vW-uCorpo[i].xyz; if(q.y>-.02&&q.y<uCorpo[i].w+.45&&length(q.xz)<.95&&q.y>.05) gente=max(gente,i==0?3:2); }
 if(gente==2&&uVaz>.5&&distance(uCam,vW)>9.) gente=0;
 if(gente>0){ vec3 c=gCena*mix(vec3(1.),uAmb,uDark)+gCena*uRimD*uDark; if(gente==3){ if(uMaos>.003){ vec3 vN=volta(face(px,vW,z)); c=ilumina(gCena,vW,vN,1.,1.,.25)+gCena*uRimD*uDark+uCorL*uLuz*.05; } c*=1.+1.1*uNanq*uBri; c+=(gCena*uGanho*uCorL*1.15+uCorL*uCorL*.05)*uMaos*.95*ss(.5,.06,distance(vW,uBola)); } c=neblina(c,vW,gente==3?.22:.34); if(gente==2) c=cortes(c,vW); o=vec4(max(c,vec3(0.)),1.); return; }
 // the dark: nothing of the world is left but him and what the scene draws
 if(uVaz>.5){ o=vec4(0.,0.,0.,1.); gl_FragDepth=1.; return; }
 bool papel=false;
 if(uFog.y<60.){ // the white: the world is gone and there is only a sheet of paper under him
  if(vW.y>.2||dist>uFog.y) vazio=true;
  float tp=d.y<-1e-4?(.02-uCam.y)/d.y:-1.; if(tp>0.&&(vazio||tp<dist)){ vW=uCam+d*tp; dist=tp; vazio=dist>uFog.y; papel=!vazio; if(papel){ vec4 q=projectionMatrix*viewMatrix*vec4(vW,1.); gl_FragDepth=q.z/q.w*.5+.5; } } }
 if(vazio){ o=vec4(max(ceu(d),vec3(0.)),1.); gl_FragDepth=1.; return; }
 vec3 nM=papel?vec3(0.,1.,0.):face(px,vW,z), vN=volta(nM); vec3 q=mundo(vW)+uOrig, bl=volta(floor(q-nM*.5)+.5-uOrig);
 vec3 c=papel?vec3(.96)*mix(vec3(1.),uAmb,uDark):ilumina(gCena,vW+vN*.01,vN,1.,1.,1.);
 c=neblina(c,vW); c=cortes(c,vW);
 // eaten by the cuts: the block turns to white paper scratched in black, and goes
 if(uFrente>0.&&uFrente<900.&&!papel){ float a=frente(bl)-uFrente; float k=ss(13.,3.,a)*ss(-70.,-30.,a)*(vW.y<.15?ss(-1.5,0.,a):1.); if(k>.002){ vec2 s=abs(nM.y)>.5?q.xz:vec2(q.x+q.z,q.y); float sem=floor(uT*14.); float t1=max(traco(s,sem,1.05),traco(s*1.7+7.3,sem+1.,.72)); float l=dot(gCena,vec3(.3,.55,.15)); vec3 pa=mix(vec3(.97),vec3(.6),ss(.35,.1,l)*.6); c=mix(c,mix(pa,vec3(.02),t1*ss(13.,5.,a)),ss(.0,.7,k*1.3+t1*.4-.35)); } }
 // where the game stops drawing the land melts into the sky
 float f=ss(uLonge.x,uLonge.y,length(vW.xz-uCam.xz))*max(uVerm,uNanq); if(f>0.) c=mix(c,ceu(normalize(vec3(d.x,max(d.y,.015),d.z))),f);
 o=vec4(max(c,vec3(0.)),1.); }
