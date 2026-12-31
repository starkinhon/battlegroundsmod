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
uniform sampler2D uIm; uniform float uPapel; in vec3 vN,vW,vO; flat in vec4 vC,vD; out vec4 o; vec3 brasa(vec3 p,vec3 n){ vec3 l=uBola-p; return uCorL*uLuz*(.3+.7*max(dot(n,normalize(l)),0.))/(1.+dot(l,l)/(uAlc*uAlc)*2.6); } void main(){ vec3 n=normalize(vN), vi=normalize(uCam-vW); if(!gl_FrontFacing) n=-n; if(uPapel<.5){ float fio=ss(.72,1.,abs(n.y)); vec3 b=vO.y<.02?vec3(.20,.21,.25):vec3(.16,.13,.12); vec3 c=b*vC.w*(.62+.5*max(n.y,0.))+brasa(vW,n)*(b*.8+.05); float e=pot(max(dot(reflect(-vi,n),normalize(vec3(.4,.8,-.3))),0.),14.); c+=vec3(.75,.80,.95)*e*(vO.y<.02?.9:.15)*mix(1.,.4,(1.-uDia)); o=vec4(c,1.); return; }
 vec2 q=vec2(vO.x+.5,1.-vO.y); float br=vD.x, tin=texture(uIm,q).r; float nz=gn(vec3(q*vec2(3.,6.),vD.y*9.))*.12+gn(vec3(q*vec2(8.,16.),vD.y*5.))*.05; float sobe=q.y+nz-br*1.15+.06; if(br>.001&&sobe<0.) discard; vec3 pa=vec3(.93,.88,.72)*(.93+.12*gn(vec3(q*vec2(5.,10.),vD.y*31.))); vec3 b=mix(pa,vec3(.50,.045,.03),tin*.92); vec3 c=b*vC.w*(.80+.2*n.y)+brasa(vW,n)*(b*.8+.05); c=max(c,b*mix(.0,.30,(1.-uDia))); float ac=vD.z; c+=vec3(1.25,.42,.08)*tin*ac*1.2+vec3(.55,.16,.03)*ac*.25; if(br>.001){ float q2=ss(.16,.0,sobe); c=mix(c,vec3(.10,.05,.03),q2*.85); c+=vec3(1.5,.62,.12)*ss(.055,.0,sobe)*1.2; } o=vec4(c,1.); }
