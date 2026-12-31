#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Sharingan in the pixels of his eyes (from forja/sasuke-remake by mod/extrair-sasuke.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme,uPele;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform mat4 modelMatrix; in vec2 uv; uniform sampler2D uSkin; vec3 tx(float c, float r, float k){ return texelFetch(uSkin,ivec2((vec2(8.+c,8.+r)+.5)*k),0).rgb; }
float par(vec3 a, vec3 b){ return length(a-b)*(.12+smoothstep(.74,.86,max(min(a.r,min(a.g,a.b)),min(b.r,min(b.g,b.b))))); }
float linha(){ float k=float(textureSize(uSkin,0).x)/64., m=0., q=4.; for(int i=3;i<7;i++){ float r=float(i), d=par(tx(1.,r,k),tx(2.,r,k))+par(tx(5.,r,k),tx(6.,r,k)); if(d>m*1.25+.02){ m=d; q=r; } } return min(q,6.); }
out vec2 vQ; out vec3 vW; void main(){ vQ=uv; vec4 w=modelMatrix*vec4(position+vec3(0.,5.-linha(),0.),1.); vW=w.xyz; gl_Position=projectionMatrix*viewMatrix*w; }
