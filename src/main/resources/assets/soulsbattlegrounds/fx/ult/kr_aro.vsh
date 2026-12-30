#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The second ring the disc lets go in flight (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform float uT;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uC,uN,uX,uY; uniform float uTam,uGi,uFo,uVo,uAl,uSe; vec3 roda(float a){ return uX*cos(a)+uY*sin(a); }
out vec3 vQ; void main(){ float a=position.x*6.28318, f=position.y; vec3 n2=normalize(uN+roda(uSe*9.+uT*1.3)*.13), d=roda(a); d=normalize(d-n2*dot(d,n2)); float g=a+uT*7.; float cl=pot(max(sin(g*1.+uSe),0.),26.)+.7*pot(max(sin(g*2.+1.3+.8*sin(g)),0.),34.)+.5*pot(max(sin(g*3.+4.+sin(g*2.)),0.),60.); float w=uTam*(.012+.050*cl)*uVo*uAl; float R=uTam*(1.13+.05*(1.-uAl)); vQ=vec3(cl,cos(f),sin(f)); vec3 p=uC+d*(R+cos(f)*w)+n2*sin(f)*w; gl_Position=uTam<.002||uVo<.02?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
