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
const vec3 TINTA=vec3(.035,.032,.040), PAPEL=vec3(.96,.945,.90);
// luz da técnica: miolo branco, corpo dourado, beirada âmbar. l = 0 (beirada) a 1 (miolo)
vec3 ouro(float l){ return mix(mix(vec3(.86,.44,.08),vec3(1.22,.86,.30),ss(.0,.45,l)),vec3(1.62,1.52,1.22),ss(.5,1.,l)); }
uniform vec4 uC; uniform float uL; in vec4 vQ; in vec3 vN,vW; out vec4 o; void main(){ float s=vQ.x,v=vQ.y,a=clamp(vQ.z,0.,1.),q=vQ.w,x=q*uL; float fi=gn(vec3(x*.7+uC.z,v*11.,uC.z))*.8+gn(vec3(x*1.5,v*27.,uC.z+4.))*.45, n=gn(vec3(x*.9,v*2.5,uC.z+uT*.8)); float fio=ss(.050,.0,abs(v-.115)-.010*(1.-a))*ss(1.,.35,a+n*.25); float corpo=ss(.09,.17,v)*pot(max(1.-v,0.),1.25)*(1.-a)*(1.-a); corpo*=.55+.75*ss(-.35,.75,fi)+.2*n;
 float d10=abs(fract(q*10.+.5)-.5)/10.*uL; float m7=ss(.045,.0,abs(q-.7)*uL-.03); float casa=ss(.022,.008,d10)*ss(.40,.28,v)*step(.02,q)*step(q,.98); float tr=step(.7,q); float k=mix(uC.x,1.,tr*uC.y);
 vec3 luz=mix(vec3(.93,.95,1.),ouro(.42),k); vec3 c=luz*corpo*1.05; float al=corpo*.42; c+=mix(vec3(1.22,1.20,1.14),ouro(.8),k)*fio; al=max(al,fio);
 float ce=ss(.42,.75,fi)*ss(.30,.55,v)*ss(1.,.72,v)*ss(.0,.25,a)*ss(1.,.55,a)*(1.-tr*.85); c=mix(c,TINTA,ce*.85); al=max(al,ce*.85); float tk=max(casa*(1.-a),m7*ss(.62,.5,v)*ss(1.,.6,a)); c=mix(c,mix(TINTA,ouro(1.),m7),tk*.92*ss(.05,.1,v)); al=max(al,tk*.92*ss(.05,.1,v)); float pt=ss(1.,.94,s)*ss(.0,.02,s); c*=pt; al*=pt; if(max(al,c.r)<.004) discard; o=vec4(c,al); }
