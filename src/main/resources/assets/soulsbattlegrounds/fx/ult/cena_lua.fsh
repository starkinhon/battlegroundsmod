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
uniform float uNoite,uLua,uPo2,uCorta[6]; uniform vec4 uFat[6];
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
 float y=max(d.y,0.), el=atan(d.y,length(d.xz)); vec3 dia=azul(d); vec2 c0=planoR(d,104.); dia=mix(dia,vec3(.97,.985,1.),max(bloco(c0),0.)*some(d,78.)); dia=mix(dia,vec3(1.,.99,.86),solQ(d));
 // noite roxa: abre em volta da lua e come o céu
 vec3 LC=normalize(vec3(-.17,.74,1.)), LX=normalize(cross(LC,vec3(0.,1.,0.))), LY=cross(LX,LC); float fr=dot(d,LC); vec2 p=vec2(dot(d,LX),dot(d,LY))/max(fr,.05)/.335; float an=acos(clamp(fr,-1.,1.)); vec2 cn=d.xz*.6; float n=fb(vec3(cn,el*.5+uT*.004)), n2=fb(vec3(cn*2.7,el*1.6-uT*.01)); float noite=ss(-.04,.05,uNoite*3.6-an-(n-.5)*1.1-(n2-.5)*.3); float orla=exp(-abs(uNoite*3.6-an-(n-.5)*1.1-(n2-.5)*.3)*9.)*step(.002,uNoite)*ss(1.,.85,uNoite);
 vec3 f=mix(vec3(.30,.17,.44),vec3(.022,.012,.07),ss(-.02,.62,el)); f=mix(f,vec3(.2,.12,.36),ss(1.25,.25,an)*.75);
 { vec2 e=vec2(atan(d.x,d.z)*46.,el*46.); vec2 id=floor(e); float h=h1(vec3(id,2.)); vec2 q=abs(fract(e)-.5); f+=vec3(.85,.8,1.)*step(.965,h)*step(max(q.x,q.y),.09+.16*fract(h*77.))*(.35+.65*fract(h*913.))*ss(.05,.3,el)*(.7+.3*sin(uT*3.+h*400.))*step(el,1.2); }
 // nuvens finas em fitas, acesas pela lua
 { float az=atan(d.x,d.z); float a=fb(vec3(sin(az)*.55,cos(az)*.55+uT*.006,el*2.6)), b=ss(.53,.56,a)*ss(.04,.2,el)*ss(.95,.5,el); vec3 cn2=mix(vec3(.12,.07,.24),vec3(.62,.5,.86),ss(.9,.2,an)*ss(.54,.66,a)); f=mix(f,cn2,b*.6*ss(.30,.40,an)); }
 // a lua. Cada corte empurra o pedaço de um lado: olhando de trás pra frente, desfaz os empurrões e acha a pedra original
 vec2 q=p; float fenda=0., brasa=0., vivo=1., k0=0.; for(int i=5;i>=0;i--){ float k=uCorta[i]; if(k<=0.) continue; vec4 c=uFat[i]; vec2 nn=c.xy, tt=vec2(-nn.y,nn.x); float ab=(.05+.045*min(k,2.)+.05*max(k-2.,0.))*ss(0.,.3,k); float x=dot(q,tt), s=dot(q,nn)-c.z-c.w*x*x, cor=ss(-1.3,1.3,k*9.-1.3-x); float lar=ab*cor*(.55+.45*cos(x*1.2)); if(s>lar) q-=nn*lar; else if(s>0.){ fenda=1.; } float bd=min(abs(s),abs(s-lar)); brasa+=exp(-bd*34.)*exp(-k*1.1)*cor*1.4+exp(-abs(k*9.-1.3-x)*5.)*exp(-abs(s)*16.)*step(k,.32)*2.; }
 float r=length(q), z=sqrt(max(1.-r*r,0.)); vec3 N3=vec3(q,z); float m1=texture(uN3,N3*.19+.21).r, m2=texture(uN3,N3*.52+.6).g, m3=texture(uN3,N3*1.35+.1).b; float mar=ss(.5,.53,m1*.75+m2*.25)*.5+ss(.57,.6,m1*.6+m2*.4)*.3; float cr=0.; { vec3 g=N3*3.1, ig=floor(g); float dm=9.; for(int k=-1;k<2;k++) for(int j=-1;j<2;j++) for(int i=-1;i<2;i++){ vec3 o2=ig+vec3(i,j,k); float h=h1(o2); if(h<.45) continue; vec3 ct=normalize(o2+vec3(h1(o2+3.),h1(o2+5.),h1(o2+8.))); float dd=length(N3-ct)/(.05+.13*fract(h*31.)); dm=min(dm,dd); } cr=ss(1.05,.9,dm)*.16-ss(.12,.0,abs(dm-1.05))*.12; }
 vec3 lua=mix(vec3(.97,.93,1.),vec3(.62,.5,.8),clamp(mar+cr+(m3-.5)*.12,0.,1.)); lua*=mix(.72,1.,ss(0.,.55,z)); lua=mix(lua,vec3(.8,.66,1.),ss(.35,0.,z)*.5);
 float po=ss(uPo2*1.5-.22,uPo2*1.5,m2*.5+m1*.35+.15*m3+.12*(q.y+1.)*.5+.08); float pb=ss(uPo2*1.5+.1,uPo2*1.5,m2*.5+m1*.35+.15*m3+.12*(q.y+1.)*.5+.08)*step(.002,uPo2);
 float disco=ss(1.,.988,r)*step(0.,fr)*(1.-fenda)*po*uLua; float halo=exp(-max(length(p)-1.,0.)*3.4)*step(0.,fr)*uLua*(1.-uPo2); f+=vec3(.42,.28,.72)*halo*.62*noite; f=mix(f,vec3(.03,.012,.075),ss(1.,.985,length(p))*step(0.,fr)*uLua*(1.-disco)*(1.-uPo2)*.85); f=mix(f,lua+vec3(.7,.45,1.)*pb*.7,disco); f+=vec3(.82,.6,1.)*min(brasa,1.6)*step(0.,fr)*ss(1.12,.98,length(p))*uLua;
 s=mix(dia,f,noite); s+=vec3(.6,.4,1.)*orla*.3; s+=brilho(d0)*noite*.6; return max(s,vec3(0.)); }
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
