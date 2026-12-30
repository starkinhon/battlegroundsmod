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
vec3 vapor(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.50,.57,.67),vec3(.80,.86,.92),ss(.05,.5,s)),vec3(1.03,1.03,1.01),ss(.5,.95,s)); }
vec3 terra(float l){ l=clamp(l,0.,1.); float s=mix(floor(l*4.+.5)/4.,l,.35); return mix(mix(vec3(.33,.27,.21),vec3(.68,.59,.47),ss(.05,.5,s)),vec3(.98,.93,.82),ss(.5,1.,s)); }

vec3 ilumina(vec3 b, vec3 wp, vec3 n, float face, float ao, float s){ vec3 amb=mix(mix(vec3(1.),vec3(.25,.31,.50)*1.15,(1.-uDia)),uAmb*mix(1.,.55,(1.-uDia)),uDark); b=mix(b,vec3(dot(b,vec3(.3,.55,.15))),max(uDes*uDark,.35*(1.-uDia))); vec3 c=b*face*ao*amb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L)-uBr*.7,.5), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); c+=(mix(b,vec3(dot(b,vec3(.3,.55,.15))),.5)*2.1+.055)*uCorL*f*(max(dot(n,normalize(L)),0.)*.85+.15); } return c; }
vec3 neblina(vec3 c, vec3 w){ float f=ss(uFog.x,uFog.y,length((w-uCam).xz)); return mix(c,mix(uFogD*mix(1.,.10,(1.-uDia)),uFogE*mix(1.,.4,(1.-uDia)),uDark),f); }
in vec3 vW,vN,vC; in vec2 vU; flat in float vP; out vec4 o; void main(){ float y=vU.y*.5+.5, w=vP>.5?sqrt(max(1.-pot(vU.y*.95-.12,2.),0.))*ss(1.,.75,y+.16*(1.-abs(vU.x))):pot(max(sin(3.1416*pot(y,.8)),0.),.8); if(abs(vU.x)>w) discard; vec3 n=normalize(vN); if(!gl_FrontFacing) n=-n; float ner=vP>.5?0.:ss(.10,.03,abs(vU.x)); vec3 c=vC*(.82+.30*y)*(1.+.25*ner); o=vec4(neblina(ilumina(c,vW,n,.80+.24*abs(n.y),1.,1.),vW),1.); }
