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
uniform int uPal; vec3 cMi(){ return uPal==1?vec3(1.42,1.52,1.52):uPal==2?vec3(1.55,1.38,.85):uPal==3?vec3(.98,.92,.82):vec3(1.36,1.52,1.62); } vec3 cCo(){ return uPal==1?vec3(.55,.90,1.02):uPal==2?vec3(1.0,.56,.10):uPal==3?vec3(.80,.70,.57):vec3(.22,.68,1.04); } vec3 cFu(){ return uPal==1?vec3(.16,.50,.82):uPal==2?vec3(.62,.24,.02):uPal==3?vec3(.50,.41,.32):vec3(.03,.30,.92); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
float cr(float n,float k,float e){ return pot(clamp(1.-abs(n)*k,0.,1.),e); }
float noi(){ return uPal==3?mix(1.,.42,(1.-uDia)):1.; }
uniform vec4 uP; uniform float uK,uFa; in vec3 vQ,vW; out vec4 o; void main(){ float u=vQ.x, an=atan(vQ.z,vQ.y); float ph=(an-uP.y+u*u*1.25)/1.5708, id=mod(floor(ph),4.), f=fract(ph); f=1.-f; float lim=1.-.10*h1(vec3(id,3.,1.)); float larg=mix(1.05,.20,ss(.15,.97,u)); float lam=(1.-ss(larg*.55,larg,f))*ss(lim,lim-.03,u); float fio=ss(.10,.02,f*u)*ss(lim,lim-.04,u)*ss(.18,.4,u); float s=an-uP.y*.6; float n=gn(vec3(u*7.,vec2(cos(s),sin(s))*1.1)), n2=gn(vec3(u*15.,vec2(cos(s+u),sin(s+u))*1.6+4.)); float ri=cr(n,2.8,2.)*.7+cr(n2,2.8,2.)*.5; float bo=ss(1.,.9,u)*.16*(.4+ri); float a=clamp(lam*(.20+.30*(1.-f/larg)+.55*ri)+fio+bo,0.,1.)*uP.z*ss(.0,.12,u); if(a<.01) discard; vec3 c=mix(cFu(),cCo(),clamp(.22+.75*ri,0.,1.))*.92+cMi()*(fio*.85+ri*ri*.38*lam); if(uFa<0.) c*=.86; o=vec4(c*a,a*.92); }
