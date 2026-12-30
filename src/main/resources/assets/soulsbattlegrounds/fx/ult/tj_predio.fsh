#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uAtlas,uLuzes; in vec2 vT; in vec3 vC,vB,vW; in vec2 vL; out vec4 o; uniform vec4 uQb; void main(){ float n=texture(uN3,vB*.045+uQb.y).r; if(uQb.x>0.&&h1(vB)*.35+(n-.2)*1.3<uQb.x*1.5-(vW.y-uQb.z)*uQb.w) discard; vec4 t=texture(uAtlas,vT); if(t.a<.3) discard; t.rgb=mix(vec3(.16,.19,.24),t.rgb,t.a); o=vec4(t.rgb*vC*texture(uLuzes,vL).rgb*(gl_FrontFacing?1.:.72),1.); }
