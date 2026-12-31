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
uniform float uK,uPal,uCai; in vec2 vP; in vec3 vW; flat in vec4 vI; flat in vec2 vC; out vec4 o; void main(){ float mo=vI.y, s=vC.y*7.3; vec2 p=vP; p.y-=uCai*mo*(.10+.30*max(gn(vec3(p.x*7.,s,1.)),0.))*p.y; if(vC.x>.5&&letra(p,vI.x)+.12*mo+.02<0.) discard; float n=gn(vec3(p*4.5,s+uK*.35))*.6+gn(vec3(p*11.,s*2.))*.4; float d=letra(p,vI.x), fora=(vI.z>=1.?1.:vI.z);
 if(vC.x<.5){ float k=exp(min(d,0.)*34.)*ss(-.093,-.055,d)*(1.-mo)*fora*.42; o=vec4(voz(.50+.2*vI.w,uPal)*k,k*.25); return; }
 d-=ss(.0,1.,mo)*.085+n*mo*.10+.004*n; float w=fwidth(d)+.0015; float al=ss(-w,w,d); if(al<.02) discard; float cam=(vC.x-1.)/18.; float be=exp(-max(d,0.)*mix(95.,40.,min(vI.w,1.)))+.8*mo*ss(.03,.0,d);
 float pi=gn(vec3(p.x*3.+p.y*2.,(p.y-p.x*.4)*22.,s))*.5+.5; // o rastro das cerdas
 vec3 c; if(cam>.95){ float h=.03+.16*pi*pi+be*(.42+.35*vI.w)+vI.w*vI.w*.30; c=voz(h,uPal); } else c=voz(.30+.42*vI.w+.30*cam+.12*n,uPal)*(.55+.45*cam); if(cam<=.95) c*=1.08/max(1.08,max(c.r,c.b)); al*=min(fora,1.); o=vec4(c*al,al); }
