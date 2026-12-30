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
vec3 gelo(float h){ vec3 c=vec3(.030,.030,.150); c=mix(c,vec3(.050,.085,.36),ss(.12,.16,h)); c=mix(c,vec3(.075,.22,.72),ss(.32,.36,h)); c=mix(c,vec3(.16,.50,1.),ss(.54,.58,h)); c=mix(c,vec3(.52,.86,1.),ss(.74,.78,h)); return mix(c,vec3(1.02,1.08,1.12),ss(.92,.96,h)); }
in vec3 vQ,vW,vN; out vec4 o; uniform vec4 uLu; vec2 cel(vec2 p){ vec2 i=floor(p), f=fract(p); float a=9., b=9.; for(int y=-1;y<=1;y++) for(int x=-1;x<=1;x++){ vec2 g=vec2(float(x),float(y)); vec2 r=vec2(h1(vec3(i+g,3.)),h1(vec3(i+g,11.))); r=.5+.42*sin(uLu.w*3.1+6.283*r); float d=length(g+r-f); if(d<a){ b=a; a=d; } else if(d<b) b=d; } return vec2(a,b-a); }
void main(){ float s=vQ.x, v=vQ.y; float n=gn(vec3(s*9.,v*2.2+uLu.w*2.,1.))*.7+gn(vec3(s*23.,v*4.+uLu.w*3.,5.))*.4; if(uLu.y>.001&&n+.6<uLu.y*1.7) discard; if(uLu.z>.001){ o=vec4(vec3(.045,.035,.20),1.); return; }
 vec2 q=vec2(s*20.,(1.-v)*7.4+uLu.w*5.); q+=vec2(gn(vec3(q*.45,1.)),gn(vec3(q*.45,6.)))*1.1; vec2 c1=cel(q*vec2(.62,.40)), c2=cel(q*vec2(1.5,.95)+3.7); float te=ss(.16,.02,c1.y)*.95+ss(.20,.03,c2.y)*.45;
 float h=.17+.26*pot(v,1.6)+n*.16+te*(.30+.34*v); h+=.55*ss(.955,.995,v); vec3 V=normalize(uCam-vW); float f=1.-abs(dot(normalize(vN),V)); h+=.16*ss(.6,1.,f); o=vec4(gelo(clamp(h,0.,1.3)),1.); }
