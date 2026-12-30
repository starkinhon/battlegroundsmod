#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The earth the ball tears out, thrown outward in points (from forja/vegeta-remake by mod/extrair-vegeta.js: change the page, not this file).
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
uniform vec4 uC; uniform vec4 uJ; uniform float uK; out vec3 vP,vW,vN; out float vL; void main(){ float u=position.x, a0=position.y, s=uJ.z, a=a0+uJ.w*u*u*(1.+.5*gn(vec3(cos(a0)*3.,sin(a0)*3.,s))); vec2 c=vec2(cos(a0),sin(a0)); float g=gn(vec3(c*5.,s+uK*.10)), f=gn(vec3(c*15.,s*2.+uK*.22)), L=clamp(.42+.45*g+.62*max(f,0.)+.50*max(gn(vec3(c*34.,s)),0.)+.30*gn(vec3(c*70.,s)),.10,1.12); vL=L; float R=uC.w, H=uJ.x*L, w=gn(vec3(c*9.,u*1.6-uK*.7+s))*.05+gn(vec3(c*24.,u*3.-uK*1.1))*.022;
 float r=R*(1.+w*(.4+u))+H*(.12+.95*pot(u,1.5)); float y=H*sin(min(u*1.75,1.5708))*(1.-.12*u); y-=uJ.y*uJ.y*H*1.2*u; vP=vec3(c,u); vN=normalize(vec3(c.x,.35,c.y)); vW=uC.xyz+vec3(cos(a)*r,y-.6,sin(a)*r); gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
