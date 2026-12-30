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
vec3 pinta(float h){ vec3 c=vec3(.50,.022,.012); c=mix(c,vec3(.84,.085,.012),ss(.09,.13,h)); c=mix(c,vec3(.95,.31,.015),ss(.29,.33,h)); c=mix(c,vec3(1.,.60,.02),ss(.46,.50,h)); c=mix(c,vec3(1.03,.80,.07),ss(.62,.66,h)); return mix(c,vec3(1.10,.98,.46),ss(.90,.94,h)); }
uniform vec3 uMd; uniform vec4 uP,uQ; in vec3 vO,vW,vN; in vec4 vR; out vec4 o;
void main(){ vec3 n=normalize(vN), v=normalize(uCam-vW), w=normalize(vW-uP.xyz); float g1=gn(vO*9.), g2=gn(vO*23.+3.);
 vec3 nn=normalize(n+.30*vec3(gn(vO*14.),gn(vO*14.+11.),gn(vO*14.+23.))+.22*vec3(gn(vO*31.+5.),gn(vO*31.+17.),gn(vO*31.+29.)));
 // pedra pintada: três tons por luz, sombra funda nas fendas, lasca clara na quina
 float sol=dot(nn,normalize(vec3(-.55,.75,-.30))), l=sol*.55+.45+g1*.10; float b=ss(.16,.24,l)*.34+ss(.44,.52,l)*.34+ss(.74,.82,l)*.32;
 vec3 pe=mix(vec3(.075,.050,.055),mix(vec3(.25,.195,.18),vec3(.44,.36,.315),ss(.3,.8,vR.z)),b); pe*=.86+.20*g2+.16*g1; pe*=mix(.42,1.,ss(.08,.46,vR.y)); pe+=vec3(.16,.125,.10)*ss(.60,.78,vR.y)*b; pe=mix(pe,pe*.42,vR.w*.75); pe*=mix(1.,.42,(1.-uDia))*mix(vec3(1.),vec3(.98,.70,.60),uDark);
 // a luz do próprio fogo lambe a pedra por trás e pelos lados
 float tr=ss(.55,-.55,dot(w,uMd)+.25*g1); pe+=vec3(.95,.27,.04)*(.10+.55*max(dot(nn,-uMd),0.))*tr*uQ.z;
 // calor: a frente fica em brasa por pedras inteiras, umas mais que as outras, e as fendas acendem por baixo
 float fr=ss(-.10,.98,dot(w,uMd)); float h=fr*fr*fr*.80*uQ.x+(vR.z-.5)*.95*fr+(vR.y-.5)*-.35*fr+g1*.10-.42; float fe=vR.x*(.62+.35*gn(vO*3.-uT*.5)+.55*fr)*uQ.y; h=max(h,fe-.12*(1.-fr));
 vec3 c=mix(pe,pinta(clamp(h,0.,.99)),ss(.045,.075,h)); c+=vec3(.55,.09,.01)*exp(-max(.06-h,0.)*9.)*step(h,.06)*uQ.x*(.25+.75*fr);
 float bo=pot(1.-abs(dot(n,v)),3.); c+=vec3(1.,.34,.05)*bo*.55*uQ.z; o=vec4(c,1.); }
