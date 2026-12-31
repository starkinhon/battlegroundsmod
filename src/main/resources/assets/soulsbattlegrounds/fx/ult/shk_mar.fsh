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
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
const vec4 FORA=vec4(2.,2.,2.,1.);

float hs(float n){ return fract(sin(n*127.1+311.7)*43758.5453); }
float tri(float x){ return abs(fract(x)-.5)*4.-1.; }
// serrote: pontas que apontam pra frente, cada uma com tamanho e lugar dela
float dentes(float s,float cel,float sem){ float x=s/cel; x+=.33*sin(x*1.7+sem)+.21*sin(x*.73+sem*2.); float i=floor(x), f=x-i; return pot(f,1.9)*(.2+.8*hs(i*3.1+sem*7.3))*step(.2,hs(i*7.7+sem*5.1)); }
// estrela de pontas em volta de um ponto (r negativo por dentro)
float estrela(vec2 p,float R,float n,float sem,float gira){ float a=atan(p.y,p.x)+gira, x=a/6.28318*n; x+=.30*sin(a*2.+sem)+.18*sin(a*5.+sem*3.); float i=mod(floor(x),n), f=abs(fract(x)-.5)*2.; return R*(.50+.62*pot(1.-f,1.8)*(.25+.75*hs(i*5.3+sem)))-length(p); }
// d = distância até a beirada (positivo dentro), q = lugar pro fiapo correr, br = força da beirada, esp = largura da penumbra.
// Sombra de verdade: não acende nada, só escurece o chão. Miolo quase preto, penumbra curta em volta e um fiapo cinza bem fraco correndo
vec4 tinta(float d,vec2 q,float br,float al,float esp){ float a=ss(-.014,.014,d); float n=gn(vec3(q.x*.8,q.y*3.6,2.)), n2=gn(vec3(q.x*1.7,q.y*8.,7.)); float fi=pot(1.-min(abs(n*1.7+n2*.5),1.),7.); float ln=exp(-abs(d-.016)/(.016*esp)); vec3 c=vec3(.006)+vec3(.040)*fi*ss(.02,.20,d)+vec3(.052)*ln*min(br,2.)*mix(.35,1.,(1.-uDia));
 float som=exp(min(d,0.)/(.15*esp))*.52*ss(-.42,-.25,d); float A=max(a*.95,som); return vec4(c*a,A)*al; }
uniform vec4 uMar,uTab,uCasa[5]; in vec2 vP; out vec4 o; void main(){ float R=uMar.w,r=length(vP),a=atan(vP.y,vP.x); vec2 dr=vP/max(r,.01); float x=a/6.28318*46.; x+=.9*sin(a*3.+1.)+.5*sin(a*7.)+1.6*uTab.z*sin(a*2.); float i=mod(floor(x),46.),f=fract(x),hh=hs(i*3.7); float pt=pot(1.-abs(f-.5)*2.,1.5)*(.25+.75*hh); float x2=a/6.28318*17.+.4*sin(a*4.); float j=mod(floor(x2),17.),g=fract(x2); pt+=pot(1.-abs(g-.5)*2.,2.2)*(.2+.9*hs(j*9.1))*1.1; float amp=(.5+.10*R)*(.55+1.1*uTab.x); float d=(R-amp*.7+amp*pt-r)*.62; if(d<-.45) discard;
 vec4 t=tinta(d,vec2(r*.7-uT*(.5+2.*uTab.x),a*2.2),1.+1.1*uTab.x,1.,1.5);
 float cl2=3.56; vec2 q=vP/cl2+.5, c=floor(q), u=fract(q); float lx=min(min(u.x,1.-u.x),min(u.y,1.-u.y))*cl2; float dist=length((c)*cl2), ap=ss(0.,1.,(R*1.12-1.6-dist)*.6)*step(max(abs(c.x),abs(c.y)),4.5)*ss(.0,.5,d); float no=.6+.4*gn(vec3(vP*.5,uT*.4));
 float lin=exp(-lx/.030)*.62+exp(-lx/.20)*.11; vec3 lz=vec3(0.); float fr=lin*2.3*ap*no*uTab.y; float on=exp(-pot((r-R*.92+1.)*.55,2.))*.9; fr+=exp(-lx/.05)*ap*on*.6;
 for(int k=0;k<5;k++){ vec4 z=uCasa[k]; if(z.z<.003) continue; if(distance(c,z.xy)<.1){ float m=ss(z.z*2.9,z.z*2.9-.5,length((u-.5)*cl2)); float fo=m*(.20+.55*exp(-lx/.16)+.9*exp(-lx/.05))*min(z.z,1.); lz+=vec3(1.2,.40,.07)*fo*z.w; fr+=fo*(1.-z.w)*.9; } }
 // pontos do tabuleiro (as quatro estrelas do shogi)
 vec2 e=abs(vP)-vec2(1.5*cl2); fr+=ss(.17,.11,length(e))*ap*uTab.y; o=t*(1.-.82*min(fr*uTab.w,1.)); o.rgb+=lz*uTab.w; o*=ss(0.,.05,t.a); o.a*=1.; }
