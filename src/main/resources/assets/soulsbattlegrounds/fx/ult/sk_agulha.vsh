#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The needles of the Senbon: six sided crystals of light, each one its own (from forja/sasuke-remake by mod/extrair-sasuke.js: change the page, not this file).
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
in vec4 iA,iB,iC; out vec3 vN,vW; out vec2 vU; flat out float vS; void main(){ vec3 e=normalize(iB.xyz+1e-5), x=normalize(cross(vec3(0.,1.,0.),e)), y=cross(e,x); float z=position.z, a=atan(position.y,position.x)+iC.z*6.; float r=length(position.xy)*iC.y*(1.+.45*sin(a*2.+iC.z*40.)+.25*(h1(vec3(floor(z*5.),iC.z*90.,1.))-.5)); vec2 c=vec2(cos(a),sin(a)); vec3 k=x*c.x+y*c.y; vU=vec2(z,iC.w); vS=iC.z; vW=iA.xyz+k*r-e*(1.-z)*iC.x; vN=k; gl_Position=iA.w<.5?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(vW,1.); }
