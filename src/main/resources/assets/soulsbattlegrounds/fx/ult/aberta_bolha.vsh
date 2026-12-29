#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GENERATED from the approved preview by forja/sukuna-aberta-v2/mod/extrair-aberta.js: change it there, not here.
// The red balls floating round the mouth.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam;
in vec4 aA,aB; uniform float uT,uQt; uniform vec3 uOr; out vec3 vN,vVi; out float vH; void main(){ float R=(.12+1.15*aB.x*aB.x*aB.x)*uQt*smoothstep(aB.y*.6,aB.y*.6+.4,uQt); vec3 c=uOr+vec3((aA.x-.5)*30.,aA.y*13.+.5+uT*.0,(aA.z-.5)*26.)+vec3(sin(uT*.5*aB.z+aA.w*6.),uT*(.25+.5*aB.w)-2.,cos(uT*.4*aB.w+aA.x*6.))*.8; vec3 p=c+position*R; vN=position; vVi=normalize(uCam-p); vH=aB.z; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
