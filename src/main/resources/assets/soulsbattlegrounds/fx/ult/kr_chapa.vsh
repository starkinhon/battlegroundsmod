#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Kuririn's disc: a lens thin as paper, pale, with its cream edge (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uC,uN,uX,uY; uniform float uTam,uGi,uFo,uVo,uAl,uSe; vec3 roda(float a){ return uX*cos(a)+uY*sin(a); }
out vec3 vQ,vW; void main(){ float r=position.x, a=position.y, l=position.z; vQ=vec3(r,a,l); vec3 p=uC+roda(a)*r*uTam+uN*l*uTam*.055*(1.-r*r); vW=p; gl_Position=uTam<.002?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
