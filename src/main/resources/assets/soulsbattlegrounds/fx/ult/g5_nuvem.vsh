#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A cartoon cloud: one lumpy shell that tears apart as it goes.
uniform mat4 projectionMatrix,viewMatrix,modelMatrix; in vec3 position;
 uniform sampler3D uN3; uniform float uSem,uId; out vec3 vO,vW,vN; void main(){ vec3 n=normalize(position); vec3 q=n*.21+vec3(uSem*.37,uSem*.61-uId*.05,uSem*.83); float a=abs(texture(uN3,q).r-.5), b=abs(texture(uN3,q*2.1+.3).g-.5); float g=1.-(a*1.5+b*.8)*1.25; vec3 p=position*(.62+.55*g); vO=vec3(g,position.y,0.); vN=n; vec4 w=modelMatrix*vec4(p,1.); vW=w.xyz; gl_Position=projectionMatrix*viewMatrix*w; }
