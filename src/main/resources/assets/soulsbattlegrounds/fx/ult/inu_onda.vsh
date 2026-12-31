#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The voice: air shaped like the cone of a speaker, wrinkled by the sound, with the light in its folds (from forja/inumaki-remake by mod/extrair-inumaki.js: change the page, not this file).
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
vec3 voz(float h,float p){ vec3 a,b,c; if(p<.5){ a=vec3(.055,.012,.17); b=vec3(.40,.10,1.12); c=vec3(1.02,.62,1.55); } else if(p<1.5){ a=vec3(.17,.15,.42); b=vec3(.52,.44,1.10); c=vec3(1.12,1.0,1.46); } else { a=vec3(.13,.004,.018); b=vec3(1.02,.05,.10); c=vec3(1.62,.52,.40); } vec3 k=mix(a,b,ss(0.,.45,h)); k=mix(k,c,ss(.42,.85,h)); return mix(k,vec3(1.75,1.62,1.85),ss(.88,1.25,h)); }
in vec4 iA,iB,iC,iD,iE; uniform float uK; uniform vec3 uO; out vec3 vW; out vec2 vU; flat out vec4 vI; flat out vec3 vJ; out float vR; void main(){ vR=0.; float q=uK-iA.w, k=q/iD.x, u=position.x, a=position.y; vU=vec2(u,a); vI=vec4(q,k,iD.w,iE.x); vJ=vec3(iE.y,iC.z,iC.w); vW=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; }
 vec3 d=iB.xyz, X=normalize(cross(abs(d.y)>.9?vec3(1.,0.,0.):vec3(0.,1.,0.),d)), Y=cross(d,X); float L=iB.w, w=clamp(q*iD.y/L,0.,1.); if(iE.w>.5) w=1.-pot(k,1.6); else w=1.-pot(1.-w,1.35); float R=mix(iC.x,iC.y,w), s=iD.w*31.;
 float mo=.5*cos(vJ.y*a+s)+.5*cos((vJ.y-2.)*a-s*1.7+q*2.); float ru=sin(u*vJ.z-q*26.+s)*(.78+.22*mo)+.35*gn(vec3(cos(a)*2.*u,sin(a)*2.*u,s+q*2.2)); float am=iD.z*R*ss(.12,.6,u)*(1.+.5*k);
 float rr=R*u*(1.+.10*mo*u+.07*gn(vec3(cos(a)*1.6,sin(a)*1.6,s*2.))); float z=L*w-iE.z*R*u*u+am*ru; vR=ru; float gi=s+q*.5; vW=iA.xyz+uO+d*z+(X*cos(a+gi)+Y*sin(a+gi))*rr; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
