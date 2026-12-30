#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The glow round the edge, stronger here and weaker there (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uC,uN,uX,uY; uniform float uTam,uGi,uFo,uVo,uAl,uSe; vec3 roda(float a){ return uX*cos(a)+uY*sin(a); }
out vec3 vN,vW; out float vA; void main(){ float a=position.x*6.28318, f=position.y; vA=a; vec3 d=roda(a), n=d*cos(f)+uN*sin(f); vN=n; vec3 p=uC+d*uTam*1.01+n*uTam*(.24+.06*uVo); vW=p; gl_Position=uTam<.002?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
