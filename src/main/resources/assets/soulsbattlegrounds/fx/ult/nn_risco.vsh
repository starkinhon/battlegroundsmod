#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The strokes of the blow: of every ten, seven of dry ink and three of light (from forja/nanami-remake by mod/extrair-nanami.js: change the page, not this file).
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
const vec3 TINTA=vec3(.035,.032,.040), PAPEL=vec3(.96,.945,.90);
// luz da técnica: miolo branco, corpo dourado, beirada âmbar. l = 0 (beirada) a 1 (miolo)
vec3 ouro(float l){ return mix(mix(vec3(.86,.44,.08),vec3(1.22,.86,.30),ss(.0,.45,l)),vec3(1.62,1.52,1.22),ss(.5,1.,l)); }
in vec4 iA,iB,iC,iD; uniform float uK; out vec2 vP; flat out vec4 vI; out vec3 vW; void main(){ float q=uK-iA.w,k=q/iB.w; vI=vec4(iC.x,k,iC.y,iC.z); if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float u=position.x,v=position.y; vP=vec2(u,v); vec3 d=normalize(iB.xyz), n=normalize(iD.xyz-d*dot(iD.xyz,d)), e=cross(d,n); float L=iC.z*(1.-exp(-q*26.)), de=iC.z*.92*ss(.10,1.,k), s=mix(iD.w+de,iD.w+L,u); float w=iC.w*pot(sin(3.14159*pot(u,.55)),.8)*(1.-.55*k); vec3 p=iA.xyz+d*s+e*(v*w+iC.y*(s*s)*.05)+n*s*s*.02; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
