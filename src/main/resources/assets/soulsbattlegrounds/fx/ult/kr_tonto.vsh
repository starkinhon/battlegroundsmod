#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The sun burned into the eyes of whoever saw it, a ribbon round the head (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform float uT;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uC; uniform float uForc; out vec3 vQ; void main(){ float a=position.x*6.28318, f=position.y; float g=a-uT*3.4; float d0=fract(-g/6.2832), d1=fract(-g/6.2832+.37), d2=fract(-g/6.2832+.71); float m=max(max(pot(1.-d0,7.)*ss(0.,.022,d0),.66*pot(1.-d1,10.)*ss(0.,.018,d1)),.44*pot(1.-d2,14.)*ss(0.,.014,d2)); float ra=.50+.06*sin(a*2.+uT*2.1), y=.07*sin(a+uT*2.7)+.05*sin(a*2.-uT*1.7); vec3 d=vec3(cos(a),0.,sin(a)); float w=.10*max(m-.03,0.)*uForc; vec3 p=uC+d*(ra+cos(f)*w)+vec3(0.,y+sin(f)*w,0.); vQ=vec3(m,cos(f),sin(f)); gl_Position=uForc<.01?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
