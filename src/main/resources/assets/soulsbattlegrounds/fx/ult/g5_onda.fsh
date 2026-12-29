#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uId,uSem; uniform vec3 uC1,uC2; in vec3 vO,vW; out vec4 o; void main(){ float a=atan(vO.y,vO.x), h=vO.z; vec2 c=vec2(cos(a),sin(a)); float n=texture(uN3,vec3(c*.42,uSem+uId*.12)).r, m=texture(uN3,vec3(c*1.3,uSem+.4+uId*.3)).g; float co=.5+.9*(n-.5)+.4*(m-.5); float la=1.-abs(h)*1.0; float d=la-ss(.15,1.,uId+co*.45-.1)*1.1; if(d<=0.) discard; float w=fwidth(d)+.01; float b=ss(0.,w,d), k=ss(.18,.42,d); vec3 q=mix(uC2,uC1,k); float al=b*mix(.55,.95,k)*(1.-ss(.75,1.,uId)); o=vec4(q*al,al); }
