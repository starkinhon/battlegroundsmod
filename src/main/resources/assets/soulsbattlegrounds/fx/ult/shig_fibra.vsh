#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Wet fibres of flesh growing along their way (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform mat4 modelMatrix;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in vec4 aA; in vec3 aC,aB; uniform float uG,uHB; out vec3 vW,vN; out float vU,vY; flat out float vS; void main(){ float u=aA.x, a=aA.y, g=clamp((uG*1.45-aA.w)/1.,0.,1.); vU=u/max(g,.001); vS=aC.x; vec3 t=normalize(aB), x=normalize(cross(abs(t.y)>.95?vec3(1.,0.,0.):vec3(0.,1.,0.),t)), y=cross(t,x); float w=aA.z*(1.+.45*uHB*exp(-pot((fract(u*1.1-uT*.0)-.5)*2.,2.)))*(1.+.35*gn(vec3(u*8.,aC.x*9.,a*.4)))*ss(1.02,.90,vU)*step(.002,g); vec3 n=x*cos(a)+y*sin(a), p=position+n*w; vY=position.y; vec4 q=modelMatrix*vec4(p,1.); vW=q.xyz; vN=normalize(mat3(modelMatrix)*n); gl_Position=vU>1.02?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*q; }
