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
uniform float uBorda; flat in float vCl; in vec3 vQ; flat in vec4 vI; out vec4 o; void main(){ float s=vQ.x,u=vQ.y,m=vI.z; float n=gn(vec3(s*6.+m*3.,u*1.6,m))*.6+gn(vec3(s*17.+m,u*3.5,m+5.))*.35+.5; float q=vI.y*1.35-.12; if(n<q) discard; float cer=gn(vec3(s*23.+m*5.,u*.8,m))*.6+gn(vec3(s*57.,u,m+2.))*.4; if(u<-.35+cer*1.1-.75*(1.-s*s)-(uBorda>0.?.12:0.)) discard;
 if(uBorda>0.){ o=vec4(vec3(1.02),1.); return; } float r=gn(vec3(s*3.-vI.x*3.,u*9.,m))+.35*gn(vec3(s*5.,u*23.,m+2.)); vec3 c=mix(vec3(.015,.012,.02),vec3(.93,.94,.97),ss(.44,.52,r)*.8); float qu=max(ss(.075,.03,vI.x-.03*n),vI.y>.001?ss(q+.14,q+.02,n):0.); c=mix(c,vec3(1.25),max(max(qu,vI.w),ss(-.06,.06,vCl*1.35-.2-n))); o=vec4(c,1.); }
