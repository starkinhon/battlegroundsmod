#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Bolts of ki: each a broken way of its own, with branches (from forja/vegeta-remake by mod/extrair-vegeta.js: change the page, not this file).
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
in vec3 normal,aP; in vec4 aT; uniform float uK,uCapa,uFe; uniform vec3 uDe,uDi; uniform vec4 uF; uniform vec3 uMaoD,uMaoE; out vec3 vN,vW; out float vU; flat out float vK; void main(){ float q=uK-aT.x, c=0.; if(uFe>0.){ c=floor(q/uFe); q=c<0.||aT.x+c*uFe>uF.w?-1.:q-c*uFe; } float k=q/aT.y; vK=k; vU=aT.z; vN=normal; vW=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; }
 vec3 nn=normal, p=position+(aP.x>1.5?uMaoE:aP.x>.5?uMaoD:vec3(0.)); if(uFe>0.){ float z=1.5+mod(aP.y+c*7.31,max(uF.x-2.5,1.)), m=mod(c+floor(aP.y),2.)*2.-1., zz=z+position.z; if(zz>uF.x+1.||zz<.4){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 X=normalize(cross(abs(uDi.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),uDi)), Y=cross(uDi,X); p=uDe+uDi*zz+(X*position.x*m+Y*position.y)*uF.y; nn=X*normal.x*m+Y*normal.y+uDi*normal.z; vN=nn; } float nasce=ss(aT.z-.02,aT.z+.10,k*3.4), r=aT.w*nasce*(1.-ss(.45,1.,k)*(1.-.35*aT.z)); float lon=length(p-uCam); r=max(r*ss(.3,4.,lon),step(.0001,r)*lon*.0014)*(uCapa>.5?4.2:1.); vW=p+nn*r; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
