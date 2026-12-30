#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Threads of energy turning round a ball, or running along a beam (uFe) (from forja/vegeta-remake by mod/extrair-vegeta.js: change the page, not this file).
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
in vec4 iA,iB; uniform float uK,uFe; uniform vec4 uB,uF; uniform vec3 uDe,uDi; out vec3 vN,vW; out float vS; float sm(float a){ return ss(0.,1.,a); }
void main(){ float s=position.x, b=position.y, h=iB.w, w, al=1.; vec3 p, e; vS=s; vN=vec3(0.,1.,0.); vW=vec3(0.);
 vec3 X,Z,P0; float ang,rad,L=uF.y-uF.x,z,vz; if(uFe<.5){ vec3 n=normalize(iA.xyz); X=normalize(cross(n,abs(n.y)>.9?vec3(1.,0.,0.):vec3(0.,1.,0.))); Z=cross(n,X); rad=max(.18,uB.w*iB.x+.1)*(1.+.25*s*s); ang=iA.w+uK*iB.y-sign(iB.y)*s*iB.z; p=uB.xyz+(X*cos(ang)+Z*sin(ang))*rad; e=(Z*cos(ang)-X*sin(ang)); w=(.016+.075*uB.w)*pot(1.-s,1.3)+.003; w*=sm((uK-uF.x-h*.5)/.2)*(1.-uF.w)*step(.02,uB.w); }
 else { X=normalize(cross(abs(uDi.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),uDi)); Z=cross(X,uDi); vz=iA.x; float per=(L+iA.z)/vz, c=floor(uK/per+h), f=fract(uK/per+h), g=h1(vec3(c,h*31.,2.)); float cab=f*(L+iA.z); z=cab-s*iA.z; ang=6.283*g+sign(iB.y)*(z*iB.z)+uK*iB.y; rad=uF.z*iB.x*(1.+.22*s*s)*(1.+.12*sin(z*1.7+g*9.))*mix(.62,1.,ss(0.,uF.z*5.,z))*mix(.55,1.,ss(L,L-uF.z*4.,z)); p=uDe+uDi*(uF.x+z)+(X*cos(ang)+Z*sin(ang))*rad; e=normalize(uDi+(Z*cos(ang)-X*sin(ang))*rad*sign(iB.y)*iB.z); w=(.045+.085*uF.z)*iA.y*pot(1.-s,1.2)*ss(0.,.08,s+.03)+.003; w*=ss(0.,uF.z*1.6,z)*ss(L,L-uF.z*1.4,z)*(1.-uF.w)*step(.02,uF.z); }
 vec3 n1=normalize(cross(e,abs(e.y)>.9?vec3(1.,0.,0.):vec3(0.,1.,0.))), n2=cross(e,n1); vN=n1*cos(b)+n2*sin(b); float lon=length(p-uCam); if(w<.002){ gl_Position=vec4(2.,2.,2.,1.); return; } w=max(w,lon*.0013*(1.-s)); vW=p+vN*w; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
