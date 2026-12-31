#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform sampler2D uAtlas; uniform vec3 uTom,uLm; uniform float uVe,uSe,uQb; in vec2 vUv; in vec3 vW,vN,vO; out vec4 o; void main(){ vec3 n=normalize(vN); vec3 t=texture(uAtlas,vUv).rgb*uTom; vec3 c=t*uLm*(.74+.26*n.y); vec3 q=(floor(vO*24.)+.5)/24.; float r=abs(gn(q*1.55+uSe)+.22*gn(q*4.6+uSe)), z=ss(-.12,.22,gn(q*1.1+uSe*2.)), l=ss(.050,.012,r)*z*min(uVe*1.3,1.), g=exp(-r*11.)*z*uVe, p=.75+.35*sin(uT*7.-q.y*5.+uSe); c=mix(c,vec3(.75,1.5,1.7)*p,l); c+=vec3(.02,.42,.62)*g*p*.55; o=vec4(c,1.); }
