#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GENERATED from the approved preview by forja/sukuna-aberta-v2/mod/extrair-aberta.js: change it there, not here.
// The small blocks each pillar throws up.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 normal;
in vec4 aA,aB; uniform float uIda,uLa; uniform vec3 uOr; out vec3 vN,vW,vQ; out vec2 vTa; mat3 gira(vec3 e, float a){ float c=cos(a), s=sin(a), k=1.-c; return mat3(c+e.x*e.x*k,e.y*e.x*k+e.z*s,e.z*e.x*k-e.y*s,e.x*e.y*k-e.z*s,c+e.y*e.y*k,e.z*e.y*k+e.x*s,e.x*e.z*k+e.y*s,e.y*e.z*k-e.x*s,c+e.z*e.z*k); }
void main(){ vec3 e=normalize(aB.xyz-.5+.01); mat3 R=gira(e,aA.w*6.+uIda*(4.+14.*aB.w)); vec3 t=(.012+.075*aA.y*aA.y*aA.y)*uLa*vec3(1.,.6+.8*aB.x,.6+.8*aB.y); float a=aA.x*6.2832; vec3 q=vec3(cos(a),0.,sin(a)); vec3 p=uOr+q*uLa*.55+q*(.4+2.6*aB.z*aB.z)*uIda*uLa+vec3(0.,(2.+7.*aA.z*aA.z)*uIda*uLa-9.*uIda*uIda,0.); p+=R*(position*t); vN=R*normal; vW=p; vQ=vec3(0.,0.,aA.z*40.); vec2 u=abs(normal.x)>.5?position.zy:abs(normal.y)>.5?position.xz:position.xy; vec2 z=abs(normal.x)>.5?t.zy:abs(normal.y)>.5?t.xz:t.xy; vTa=z; vQ.xy=(u+.5)*z; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
