#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Straight beams out of the ball at the end of the charge (from forja/vegeta-remake by mod/extrair-vegeta.js: change the page, not this file).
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
in vec4 iA,iB; in vec4 iC; uniform float uK,uGi,uTo; uniform vec4 uB; uniform vec3 uDi; out vec3 vN,vW; out float vS; void main(){ float s=position.x, b=position.y, q=min(uK,uTo+9.)-iA.w, k=q/iB.x, so=uK-uTo; vS=s; vN=vec3(0.,1.,0.); vW=vec3(0.); float g=ss(0.,.1,q), die=so>0.?(so<.075?1.+.9*ss(0.,.075,so):1.9*max(0.,1.-(so-.075)/.175)):ss(iB.x,iB.x-.15,q); if(so>0.&&iA.w+iB.x<uTo) die=0.; if(q<0.||die<=.01){ gl_Position=vec4(2.,2.,2.,1.); return; }
 float c=cos(uGi), n=sin(uGi); vec3 d=iA.xyz; d=normalize(d*c+cross(uDi,d)*n+uDi*dot(uDi,d)*(1.-c)); vec3 x=normalize(cross(d,abs(d.y)>.9?vec3(1.,0.,0.):vec3(0.,1.,0.))), z=cross(d,x); float L=iB.z*(.4+.6*g)*(1.+.4*max(ss(0.,.1,so),0.)), w=iB.y*die*mix(1.,iC.x,s); vec3 p=uB.xyz+d*(uB.w*.7+L*s); vN=x*cos(b)+z*sin(b); w=max(w,length(p-uCam)*.0012*g); vW=p+vN*w; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
