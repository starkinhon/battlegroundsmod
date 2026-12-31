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
uniform sampler2D uIm; float letra(vec2 p,float i){ p=clamp(p,.012,.988); vec2 c=vec2(mod(i,4.),floor(i/4.+.01)); return (texture(uIm,(c+p)/vec2(4.,3.)).r-.5)*.1875; }
uniform vec4 uC,uVo,uZ,uT3; uniform float uK,uPal; in vec2 vP; in vec3 vW,vN; out vec4 o; void main(){ if(vP.x>uZ.x) discard; float comp=uVo.y*6.28318*uC.w/(uVo.w), x=vP.x*comp, y=vP.y; float n=gn(vec3(x*.9,y*3.,2.)), mo=uZ.y; float fim=min(x,comp-x); float ra=abs(y)*2.; bool cab=fim<1.15; float d;
 if(cab){ vec2 q=vec2(fim-.56,y)*2.05; float L=length(q); float an=.10-abs(L-.80), fe=.13-length(q*vec2(2.6,.72))*.36; d=max(an,fe)*.5; ra=max(L,.0)*.98; } else { float xx=(x-1.2)/.86, i=floor(xx); float f=fract(xx); if(!gl_FrontFacing) { } float qual=uT3[int(mod(i,uT3.w))]; d=letra(vec2(1.-f,.5-y*1.06),qual)*2.4; }
 float bor=ss(1.,.86,ra+n*.12); float cor=1.-mo*1.7+n*.6; if(bor<.02||cor<0.) discard; float w=fwidth(d)+.004; float le=ss(-w,w,d), gl=exp(-max(-d,0.)*9.); vec3 c=voz(.03+.05*n,uPal); c=mix(c,voz(.42,uPal),gl*.42*(1.-mo)); c=mix(c,voz(.80+.22*sin(uK*9.-vP.x*22.)+.4*uZ.z,uPal),le); c+=voz(.5,uPal)*ss(.12,.0,cor)*.8+voz(.45,uPal)*ss(.70,.92,ra)*.55; float al=bor*ss(0.,.12,cor)*(gl_FrontFacing?.93:.86); o=vec4(c*al*(gl_FrontFacing?1.:.62),al); }
