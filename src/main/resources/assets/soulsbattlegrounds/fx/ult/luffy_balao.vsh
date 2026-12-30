#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The Fusen: his own shirt blown up into a balloon that dents (from forja/luffy-remake by extrair-luffy.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix; in vec3 position;
uniform vec4 uD0,uD1,uD2; uniform vec3 uO0,uO1,uO2; uniform float uR,uMu,uT2; out vec3 vN,vW,vO; out float vA; void main(){ vec3 n=normalize(position); vO=n; vec3 p=n*vec3(1.,.97,.98); float a=0.; vec3 g=vec3(0.);
#define MO(D,O) { float c=acos(clamp(dot(n,normalize(D.xyz)),-1.,1.)); float e=D.w*exp(-c*c*3.4); float on=O.x*sin(c*9.-O.y)*exp(-c*1.1)*smoothstep(0.,.3,c); p-=normalize(D.xyz)*e+n*on*-1.; a+=e; vec3 t=normalize(D.xyz)-n*dot(n,normalize(D.xyz)); float dc=length(t)+1e-4; g+=t/dc*(e*6.8*c*-1.+O.x*9.*cos(c*9.-O.y)*exp(-c*1.1)*-1.)*.55; }
 MO(uD0,uO0) MO(uD1,uO1) MO(uD2,uO2)
 float an=atan(n.x,n.z); float ru=uMu*(.10*sin(an*9.+n.y*4.)+.06*sin(an*17.-n.y*7.+uT2*30.)+.09*sin(n.y*11.+an*2.)); p*=1.+ru; vA=a; vN=normalize(mat3(modelMatrix)*normalize(n+g*-1.)); vec4 w=modelMatrix*vec4(p*uR,1.); vW=w.xyz; gl_Position=projectionMatrix*viewMatrix*w; }
