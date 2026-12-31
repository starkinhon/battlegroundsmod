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
uniform vec4 uP; uniform float uK,uGi,uAl,uOc; in vec3 vQ; out vec4 o; void main(){ float u=vQ.x, an=atan(vQ.z,vQ.y), lg=log(u+.09)*uP.w; float a1=an-lg-uGi, a2=an-lg*.72-uGi*.8+2.; vec2 c1=vec2(cos(a1),sin(a1)), c2=vec2(cos(a2),sin(a2)); float n=gn(vec3(c1*1.15,u*.9+uK*.3)), m=gn(vec3(c1*3.1+4.,u*1.6-uK*.5)), q=gn(vec3(c2*5.,u*2.4+uK)); float br=ss(-.12,.34,n+m*.42), fi=cr(m,3.0,2.2)*.6+cr(q,3.0,2.4)*.5; float be=ss(1.,.62,u+n*.22)*ss(uOc,uOc+.22,u+m*.06), ra=ss(uP.z*1.7-.72,uP.z*1.7-.34,n*.8+q*.55+.20*(1.-u)+.10); float a=(br*.62+fi*.62)*be*mix(ra,1.,step(uP.z,.001))*uAl; if(a<.008) discard; vec3 c=(mix(cFu(),cCo(),ss(.05,.8,br))+cMi()*(fi*.85+.55*br*ss(.5,.05,u)))*noi(); o=vec4(c*a,min(a*.9,1.)); }
