#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GENERATED from the approved preview by forja/sukuna-aberta-v2/mod/extrair-aberta.js: change it there, not here.
// The Santuario coming up from the pool, in ink or in colour, each part in its own time.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 normal;
uniform vec3 uCam;
in vec4 aC,aB; uniform vec4 uSob; uniform float uAbre,uEsc2,uGorda; uniform vec3 uPe; out vec3 vW,vN,vV,vO; out vec4 vC; out vec2 vF; flat out int vM; void main(){ vO=position; vN=normal; vC=aC; vF=vec2(aB.z/255.,0.); vM=int(aB.y+.5); vec3 p=position*uEsc2; float o=0.;
 if(aB.x<.5) o=uSob.x; else if(aB.x<2.5) o=uSob.y-(aB.x>1.5?uAbre:0.); else { float k=clamp(uSob.z*1.7-vF.x*.7,0.,1.); float m=1.-pot(1.-k,3.); o=-(1.-m)*9.+sin(min(k,1.)*3.1416)*1.1*vF.x; }
 p.y+=o; vW=p+uPe; vW+=normalize(normal)*uGorda*distance(vW,uCam); vV=uCam-vW; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
