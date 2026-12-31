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

uniform float uPal;
// energia do Todo: azul fundo na beirada, ciano, e branco que passa de 1 no miolo (é o que brilha). uPal 1 = Black Flash: preto por dentro, vermelho na beirada
vec3 azulao(float h){ vec3 k=mix(vec3(.02,.20,.52),vec3(.05,.62,.98),ss(.06,.34,h)); k=mix(k,vec3(.62,1.45,1.75),ss(.34,.62,h)); return mix(k,vec3(2.5,2.7,2.8),ss(.62,.98,h)); }
vec3 negro(float h){ vec3 k=mix(vec3(.42,0.,.02),vec3(1.55,.05,.10),ss(.04,.24,h)); k=mix(k,vec3(2.2,.75,.80),ss(.26,.36,h)); return mix(k,vec3(.02,0.,.008),ss(.38,.50,h)); }
vec3 en(float h){ return uPal>.5?negro(h):azulao(h); }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform float uFo; in vec2 vQ; out vec4 o; float cap(vec2 p,vec2 a,vec2 b,float r0,float r1){ vec2 e=b-a, q=p-a; float h=clamp(dot(q,e)/dot(e,e),0.,1.); return length(q-e*h)-mix(r0,r1,h); }
 float sm(float a,float b,float k){ float h=clamp(.5+.5*(b-a)/k,0.,1.); return mix(b,a,h)-k*h*(1.-h); }
 float mao(vec2 p){ vec2 q=abs(p-vec2(0.,-.30))-vec2(.20,.20); float d=length(max(q,0.))+min(max(q.x,q.y),0.)-.13; d=sm(d,cap(p,vec2(-.23,-.08),vec2(-.35,.42),.088,.066),.04); d=sm(d,cap(p,vec2(-.075,-.02),vec2(-.11,.66),.092,.070),.03); d=sm(d,cap(p,vec2(.085,-.02),vec2(.13,.60),.090,.068),.03); d=sm(d,cap(p,vec2(.235,-.10),vec2(.36,.34),.080,.056),.04); return sm(d,cap(p,vec2(-.22,-.36),vec2(-.60,.0),.110,.072),.08); }
 void main(){ float d=mao(vQ), n=gn(vec3(vQ*3.,uT*1.6)), w=max(fwidth(d),.002); float be=ss(.040+w,.022,abs(d+.02)), mi=ss(w,-w,d), ha=exp(-max(d,0.)*9.)*(.85+.4*n), li=ss(.035,.0,abs(gn(vec3(vQ*2.1,3.)))) *mi; float a=max(be,max(mi*(.42+.25*n),ha*.55)); a=max(a,li*.8)*uFo; if(a<.01) discard; vec3 c=mix(azulao(.02+.16*ha),azulao(.22+.16*n),mi); c=mix(c,azulao(.86),max(be,li*.35)); o=vec4(c*a,a); }
