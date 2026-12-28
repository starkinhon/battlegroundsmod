#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uA,uK; in vec3 vO,vW; out vec4 o; void main(){ vec3 v=normalize(uCam-vW); float f=1.-abs(dot(normalize(vO*vec3(1.,1.6,1.)),v)); vec3 p=vO*3.2; vec3 ip=floor(p), fp=p-ip; float m1=9.,m2=9.; for(int k=-1;k<2;k++) for(int j=-1;j<2;j++) for(int i=-1;i<2;i++){ vec3 g=vec3(i,j,k), q=ip+g; float l=length(g+vec3(h1(q),h1(q+9.),h1(q+17.))*.9-fp); if(l<m1){ m2=m1; m1=l; } else if(l<m2) m2=l; } float li=ss(.055,.01,m2-m1)*ss(1.15-uK*1.3,1.-uK*1.3,1.-vO.y+.1*m1); float on=.5+.5*sin(vO.y*26.-uT*34.); float a=(pot(f,2.4)*.85+.05+on*.07*f)*uA; vec3 c=vec3(.72,.9,1.)*a+vec3(1.)*li*uA*(.75+f); o=vec4(c*ss(.6,3.,length(uCam-vW)),a*.18); }
