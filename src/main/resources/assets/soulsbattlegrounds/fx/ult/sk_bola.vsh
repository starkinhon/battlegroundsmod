#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The ball of the Goukakyuu: a round front and a tail that tears into tongues (from forja/sasuke-remake by mod/extrair-sasuke.js: change the page, not this file).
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
uniform vec3 uDe,uDi; uniform vec4 uF; uniform float uCapa; out vec3 vN,vW,vQ; out float vZ; void main(){ float u=position.x, a=position.y, R=uF.x; vec2 c=vec2(cos(a),sin(a)); float esc=uCapa<.5?.74:uCapa<1.5?1.:1.16, ca=uF.y*(uCapa<.5?.45:uCapa<1.5?.85:1.25); float x, r; if(u<.4){ float th=u/.4*1.75; x=cos(th); r=sin(th); } else { float w=(u-.4)/.6; x=cos(1.75)-w*ca; r=sin(1.75)*pot(1.-w,uCapa>1.5?.75:.62)*(1.+.25*w); } float tr=ss(.6,-1.,x), z=x-uF.z; float n=gn(vec3(c*1.4,z*.75))*.55+gn(vec3(c*3.1,z*1.25+4.))*.32+gn(vec3(c*6.5,z*2.2))*.14; r*=1.+n*(uCapa<.5?.28:uCapa<1.5?.42+.5*tr:.62+.9*tr); x-=max(n,0.)*tr*(uCapa>1.5?1.1:.5); vec3 X=normalize(cross(vec3(0.,1.,0.),uDi)), Y=cross(uDi,X); vec3 k=X*c.x+Y*c.y; vN=normalize(k*r+uDi*(u<.4?x:.15)); vQ=vec3(c,z); vZ=x; vW=uDe+(k*r*esc+uDi*x*mix(1.,esc,step(0.,x)))*R; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
