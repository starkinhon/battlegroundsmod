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
vec3 voz(float h,float p){ vec3 a,b,c; if(p<.5){ a=vec3(.055,.012,.17); b=vec3(.40,.10,1.12); c=vec3(1.02,.62,1.55); } else if(p<1.5){ a=vec3(.17,.15,.42); b=vec3(.52,.44,1.10); c=vec3(1.12,1.0,1.46); } else { a=vec3(.13,.004,.018); b=vec3(1.02,.05,.10); c=vec3(1.62,.52,.40); } vec3 k=mix(a,b,ss(0.,.45,h)); k=mix(k,c,ss(.42,.85,h)); return mix(k,vec3(1.75,1.62,1.85),ss(.88,1.25,h)); }
in vec3 vW; in vec2 vU; flat in vec4 vI; flat in vec3 vJ; in float vR; out vec4 o; void main(){ if(vU.x<.11||vI.y>=1.) discard; vec3 n=normalize(cross(dFdx(vW),dFdy(vW))), rd=normalize(vW-uCam); float fz=abs(dot(n,rd)), do1=pot(1.-fz,2.4), k=vI.y, u=vU.x, s=vI.z*31.; vec3 cs=vec3(cos(vU.y)*u,sin(vU.y)*u,0.);
 float g=gn(vec3(cs.xy*3.4,s-k*1.5))*.7+gn(vec3(cs.xy*8.,s+k*2.))*.4; float bor=ss(1.,.80,u+g*.16)*ss(.16,.46,u); float cor=1.-ss(.35,1.,k)*1.35+g*.55; if(cor<0.||bor<.01) discard; float vi=ss(0.,.3,cor)*ss(0.,.06,k)*bor*ss(.35,1.6,length(vW-uCam));
 float cr=pot(ss(.15,1.25,vR),1.6)*fz; do1=max(do1,cr*.62); float lu=clamp(do1*1.15+.10+.18*g,0.,1.2)+.30*ss(.12,.0,cor)+.16*ss(.78,.93,u); lu=min(lu,.62)+.2*(1.-exp(-max(lu-.62,0.)*3.)); vec3 c=voz(lu,vI.w); c*=1.02/max(1.02,max(c.r,c.b)); // on a bright sky a wave stays coloured light, never a white patch

 // a borda separa as cores, como a tela treme no anime quando ele fala
 c+=mix(vec3(.02,.34,.42),vec3(.46,.02,.24),ss(-.35,.35,dot(n,normalize(vec3(rd.z,.6,-rd.x)))))*do1*.32*step(vI.w,1.5);
 float al=(.13+.80*do1+.30*ss(.70,.95,u)*bor)*vi*vJ.x; al=clamp(al,0.,.94); o=vec4(c*al,al*.80); }
