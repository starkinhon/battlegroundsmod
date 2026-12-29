#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// An arc of cartoon fire: born at the fist, torn at the tail.
uniform mat4 projectionMatrix,viewMatrix; in vec3 position; uniform sampler3D uN3; uniform float uT,uSem,uRa,uA0,uLg,uW; uniform vec3 uC,uX,uY; out float vU; out vec3 vN,vW,vQ; void main(){ float u=position.x, f=position.y, a=uA0-uLg*u; vec3 r=cos(a)*uX+sin(a)*uY, n=normalize(cross(uX,uY)); vec3 d=cos(f)*r+sin(f)*n; vec3 q=vec3(u*2.2-uT*2.6,d.x*.3+uSem,d.y*.3); float no=texture(uN3,q*.45).r-.5, n2=texture(uN3,q*1.1+.3).g-.5; float pe=uW*(min(1.,u*14.+.25))*pow(max(0.,1.-u),.75)*(1.+(no*1.8+n2*.9)*(.35+u)); vec3 p=uC+r*(uRa+u*uW*.5)+d*pe; vU=u; vN=d; vW=p; vQ=q; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
