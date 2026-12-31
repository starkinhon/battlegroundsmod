#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme,uPele;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform sampler2D uSkin; uniform float uForte,uK; uniform vec4 uSo; in vec2 vUv; in vec3 vW,vN,vO; out vec4 o; void main(){ if(!gl_FrontFacing) discard; vec4 t=texture(uSkin,vUv); if(t.a<.3) discard; vec3 q=(floor(vO*2.)+.5)/2.; float b=floor(uK*16.); vec3 g=q*vec3(.30,.16,.30)+vec3(b*.37,b*.61,-b*.23); float a=abs(gn(g)+.45*gn(g*2.1+5.)), c=ss(.085,.02,a), h=ss(.40,.0,a)*.42; float r=ss(.0,.3,gn(vec3(q.y*.10+b*.9,b*1.7,2.))+.28); float k=(c+h)*r*uForte*(uSo.w>0.?ss(uSo.w,uSo.w*.45,length(vW-uSo.xyz)):1.); vec3 cor=mix(vec3(.12,.50,1.35),vec3(1.7,1.9,2.0),c); o=vec4(cor*k,k*.6); }
