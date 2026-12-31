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
const vec3 TINTA=vec3(.035,.032,.040), PAPEL=vec3(.96,.945,.90);
// luz da técnica: miolo branco, corpo dourado, beirada âmbar. l = 0 (beirada) a 1 (miolo)
vec3 ouro(float l){ return mix(mix(vec3(.86,.44,.08),vec3(1.22,.86,.30),ss(.0,.45,l)),vec3(1.62,1.52,1.22),ss(.5,1.,l)); }
uniform vec4 uAltR; uniform float uAltY; float alt(vec2 p){ vec2 m=(floor(p-uAltR.xy)+.5)/uAltR.z; return m.x<0.||m.y<0.||m.x>1.||m.y>1.?-1e4:textureLod(uAlt,m,0.).r+uAltY; }
uniform float uFim;uniform vec4 uRc;  in vec4 vR; in vec3 vW,vS; out vec4 o; void main(){ float d=vR.x,s=abs(vR.y),w=vR.z,q=uRc.x-d/uRc.y; if(q<0.) discard; if(uRc.w>0.&&abs(alt(vW.xz)-vW.y)>.42) discard; float n=gn(vec3(vW.xz*3.1+vW.y*2.,1.))*.5+gn(vec3(vW.xz*8.,vW.y*6.+4.))*.3; float ab=1.-exp(-q*16.), x=s*4.+n*.55; float fu=ss(1.0,.72,x/max(ab,.05)), be=ss(1.75,1.35,x)*(1.-fu); float ve=exp(-q*uRc.z)*(.75+.35*n), oz=vS.x; float mi=ss(.75,.0,x); vec3 c=mix(vec3(.030,.026,.024),ouro(.25+.75*mi*(.4+.6*ve)),clamp(ve*(oz>.5?1.35:.9)*(.35+.65*mi),0.,1.)); c=mix(vec3(.24,.225,.21)*mix(1.,.45,(1.-uDia)),c,fu/max(fu+be,.001)); float a=max(fu,be*.85)*ss(0.,.02,q); vec3 g=ouro(.22)*exp(-s*3.6)*ve*.50*(oz>.5?1.3:.8)*ss(1.,.7,s); o=vec4(c*a+g*(1.-a*.6),a); o*=uFim; if(a+g.r<.006) discard; }
