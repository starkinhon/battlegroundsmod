#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Kirin's clouds: solid rolls lit from inside where the bolt runs (from forja/sasuke-remake by mod/extrair-sasuke.js: change the page, not this file).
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
in vec4 iA,iB; uniform float uK,uNasce,uMorre; uniform vec3 uCe; out vec3 vD,vN,vW; flat out vec2 vS; void main(){ vec3 d=normalize(position); float s=iB.w*43., a=iA.x+uK*.10*(1.3-iA.y/14.); float g=ss(iB.y,iB.y+.42,uNasce)*(1.-ss(.0,1.,uMorre*1.5-iB.z*.5)); vS=vec2(s,g); vD=d; vN=d; vW=vec3(0.); if(g<=.001){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 e=d*1.15+s+vec3(uK*.05,0.,0.); float n=gn(e)*.55, b=(1.-abs(gn(d*2.3+s*2.+uK*.06))*2.)*.26, b2=(1.-abs(gn(d*5.2+s*3.))*2.)*.10; float r=iB.x*(.35+.65*g)*(.80+n+b+b2); vN=normalize(d+.6*vec3(gn(e+.4),gn(e+7.),gn(e+13.))); vec3 c=uCe+vec3(cos(a)*iA.y,iA.z,sin(a)*iA.y); vW=c+d*r*vec3(1.2,.62,1.2); gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
