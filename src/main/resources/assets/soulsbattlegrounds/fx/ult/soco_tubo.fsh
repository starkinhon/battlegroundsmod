#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uTp,uF,uSe,uA; in vec3 vP,vW,vN; out vec4 o; void main(){ float a=vP.x, z=vP.y; vec3 v=normalize(uCam-vW); float nv=abs(dot(normalize(vN),v)); vec2 c=vec2(cos(a),sin(a)); vec3 q=vec3(c*.75,z*.0085-uTp*1.5+uSe); float n=texture(uN3,q).r*.55+texture(uN3,vec3(c*2.1,z*.02-uTp*2.6+uSe)).g*.45; float rim=pot(1.-nv,1.5); float ra=ss(0.,1.,(uTp-.55-z*.004)/1.5); float m=n+rim*.34-ra*.62; float l1=ss(.56,.585,m), l2=ss(.68,.70,m); vec3 col=mix(vec3(.62,.76,.9),vec3(1.),l2); float al=(l1*.42+l2*.45+rim*.1*(1.-ra))*uA*ss(uF,uF-6.,z)*ss(1.,7.,length(uCam-vW)); al+=exp(-abs(uF-z)*.35)*.5*uA*(1.-ra); o=vec4(col*al,al*.75); }
