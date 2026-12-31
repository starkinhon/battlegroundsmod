#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The cut: the way the blade's tip went, a ruler bent in an arc (from forja/nanami-remake by mod/extrair-nanami.js: change the page, not this file).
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
uniform vec4 uP[36],uD[36]; uniform float uQ[36]; uniform vec4 uC; out vec4 vQ; out vec3 vN,vW; void main(){ float f=position.x*35.0,v=position.y; int i=int(min(floor(f),34.0)); float c=f-float(i); vec4 p=mix(uP[i],uP[i+1],c),d=mix(uD[i],uD[i+1],c); float q=mix(uQ[i],uQ[i+1],c); vec3 T_=uP[i].xyz-uP[i+1].xyz; T_=dot(T_,T_)<1e-8?vec3(0.,0.,1.):normalize(T_); vec3 D=normalize(d.xyz+1e-5),N=normalize(cross(T_,D)+1e-5); float w=p.w*(1.-.25*d.w); vec3 x=p.xyz+D*w*(v*1.12-.12)+N*sin(v*2.6)*w*uC.w+N*gn(vec3(q*6.,v*2.,uC.z))*w*.10*d.w; vQ=vec4(position.x,v,d.w,q); vN=N; vW=x; gl_Position=projectionMatrix*viewMatrix*vec4(x,1.); }
