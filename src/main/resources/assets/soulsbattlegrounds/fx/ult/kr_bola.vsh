#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The ball that holds all of them, pushing out where each one will leave (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
uniform float uT; uniform sampler3D uN3;
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
uniform vec3 uC,uRu[14]; uniform float uTam,uBro,uSe,uCas; float casca(vec3 d){ float b=0.; for(int i=0;i<14;i++) b+=exp((dot(d,uRu[i])-1.)*13.); return uTam*(1.+.10*gn(d*1.8+vec3(uT*2.2,uSe,0.))*(1.+2.*uBro)+min(b,1.2)*uBro*.75); }
out vec3 vN,vW; void main(){ vec3 d=normalize(position); float r=casca(d); vec3 x,y; eixos(d,x,y); float e=.06; vec3 a=normalize(d+x*e), b=normalize(d+y*e); vec3 p=d*r; vN=normalize(cross(a*casca(a)-p,b*casca(b)-p)); if(dot(vN,d)<0.) vN=-vN; if(uCas>.01){ p=d*uTam*(1.75+.75*uBro); vN=d; } vW=uC+p; gl_Position=uTam<.004?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(vW,1.); }
