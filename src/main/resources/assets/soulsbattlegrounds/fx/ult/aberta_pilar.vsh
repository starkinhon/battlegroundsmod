#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GENERATED from the approved preview by forja/sukuna-aberta-v2/mod/extrair-aberta.js: change it there, not here.
// The white pillars that close over him.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 normal;
in vec3 aH; in vec2 uv; in vec4 aA; in float aK; uniform mat4 uTo[13]; uniform float uSo[13],uAf,uGi; out vec3 vN,vW,vQ; out vec2 vTa; void main(){ float k=uSo[int(aK+.5)]; vec3 p=position+aA.xyz*(k-1.)*aA.w; vN=normal; float gc=cos(uGi), gs=sin(uGi); p.xz=mat2(gc,gs,-gs,gc)*p.xz; vN.xz=mat2(gc,gs,-gs,gc)*vN.xz; p.y-=uAf; { mat4 m=uTo[int(aK+.5)]; p=(m*vec4(p,1.)).xyz; vN=mat3(m)*vN; } vW=p; vQ=aH; vTa=uv; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); if(k<=0.) gl_Position=vec4(2.,2.,2.,1.); }
