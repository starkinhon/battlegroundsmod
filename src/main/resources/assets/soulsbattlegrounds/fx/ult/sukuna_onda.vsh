#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The heat that leaves him: a low crest of burning air opening on the ground (from forja/sukuna-remake by extrair-mod.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 pinta(float h){ vec3 c=vec3(.27,.014,.016); c=mix(c,vec3(.80,.085,.018),ss(.09,.13,h)); c=mix(c,vec3(.98,.36,.03),ss(.29,.33,h)); c=mix(c,vec3(1.04,.70,.12),ss(.52,.56,h)); return mix(c,vec3(1.16,1.04,.70),ss(.80,.84,h)); }
uniform vec4 uAltR; uniform float uAltY;
uniform vec4 uOn; uniform vec3 uPe; out vec3 vQ; flat out float vK; void main(){ float a=position.x, v=position.y, k=uOn.y; vec2 d=vec2(cos(a),sin(a)); float n=gn(vec3(d*2.1,uOn.w))*.7+gn(vec3(d*5.3,uOn.w+k*1.5))*.4; float H=uOn.z*(1.+.8*n)*ss(0.,.16,k)*pot(max(1.-k,0.),.55); float r=uOn.x*(1.+.05*n)+H*(.75*v*v-.25*v)+H*.18*gn(vec3(d*9.,v*2.-uT*2.)); vQ=vec3(d,v); vK=k; vec3 p=uPe+vec3(d.x*r,.03+H*v,d.y*r); float ch=0.; for(int i=0;i<4;i++){ vec2 m=(uPe.xz+d*r+vec2(i<2?-.6:.6,i%2==0?-.6:.6)-uAltR.xy)/uAltR.z; float h=m.x<0.||m.y<0.||m.x>1.||m.y>1.?0.:texture(uAlt,m).r+uAltY-uPe.y; ch+=abs(h)>2.5?0.:h; } p.y+=ch*.25; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
