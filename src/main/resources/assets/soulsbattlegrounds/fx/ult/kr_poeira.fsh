#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia; uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
flat in vec3 vC; in vec3 vO,vN,vW; flat in vec2 vI; out vec4 o; void main(){ if(!gl_FrontFacing) discard; float k=vI.x, s=vI.y; vec3 n=normalize(vN), vi=normalize(uCam-vW); float z=gn(vO*2.3+s+vec3(0.,-k*1.4,0.))*.8+gn(vO*5.+s)*.35; float a=ss(0.,.55,z*.8+.95-1.7*pot(k,1.2))*ss(.02,.75,abs(dot(normalize(vO),vi))+.1*z); if(a<.02) discard; float l=ss(-.4,.7,dot(n,normalize(vec3(-.4,.85,-.3)))+z*.3); l=mix(l,floor(l*3.+.5)/3.,.35); vec3 c=mix(vC*vec3(.68,.63,.58),vC,l)*mix(vec3(1.),vec3(.34,.40,.58),(1.-uDia)); a*=.62*ss(1.,.4,k)*ss(.3,1.5,length(uCam-vW)); o=vec4(c*a,a); }
