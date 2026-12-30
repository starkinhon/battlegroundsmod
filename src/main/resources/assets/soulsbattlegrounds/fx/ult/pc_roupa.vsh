#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The heavy cape, pads and turban (from forja/piccolo-remake by mod/extrair-piccolo.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform mat4 modelMatrix; in vec3 normal; uniform float uDobra,uCapa,uT; in vec3 iC; out vec3 vW,vN,vC,vO; void main(){ vec3 p=position; vO=p; vC=iC; vec3 n=normal; if(uCapa>.5){ float b=clamp(-p.y/1.05,0.,1.); p.z-=b*b*.16*uDobra+.035*sin(p.x*17.)*b; p.x*=1.+.28*b; p.z-=uDobra*.10*sin(b*7.-uT*9.)*b; n=normalize(n+vec3(-.45*cos(p.x*17.)*b,0.,0.)); } vec4 w=modelMatrix*vec4(p,1.); vW=w.xyz; vN=normalize(mat3(modelMatrix)*n); gl_Position=projectionMatrix*viewMatrix*w; }
