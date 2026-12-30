#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A drop squashed on the ground: a puddle of ki that opens and tears (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 aA,aB; uniform float uK; out vec2 vQ; out vec3 vW; flat out vec2 vI; void main(){ float k=(uK-aA.w)/aB.y; vI=vec2(k,aB.z*23.); vec2 c=vec2(cos(position.y),sin(position.y))*position.x; vQ=c; float R=aB.x*(1.-exp(-k*7.)); vec3 p=aA.xyz+vec3(c.x,0.,c.y)*R*1.35; p.y+=.05+R*.34*(1.-position.x*position.x)*exp(-k*5.); vW=p; if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); } else gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
