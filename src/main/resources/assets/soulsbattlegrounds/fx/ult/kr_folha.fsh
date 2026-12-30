#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform float uSe,uFor,uGi; in vec2 vQ; in vec3 vW; out vec4 o; void main(){ float u=vQ.x, x=vQ.y; float n=gn(vec3(x*7.,uSe*9.,u*1.1+uGi*.05))*.8+gn(vec3(x*19.,uSe*5.,u*1.7+uGi*.08))*.7; float k=ss(.05,.75,n+.42-u*.9)*(1.-u)*ss(1.,.82,abs(x)); float b=ss(.80,.97,abs(x))*ss(1.03,.985,abs(x))*pot(1.-u,1.6); vec3 c=mix(vec3(.86,.85,1.),vec3(1.05,.95,.62),b); float a=(k*.34+b*.65)*uFor*ss(.4,1.6,length(uCam-vW)); o=vec4(c*a,a*.85); }
