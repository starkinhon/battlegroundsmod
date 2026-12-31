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
uniform sampler2D uSkin; uniform float uPol; uniform vec3 uMen,uLm; in vec2 vUv; in vec3 vW,vN,vO; out vec4 o; void main(){ vec4 t=texture(uSkin,vUv); if(t.a<.3) discard; vec3 n=normalize(vN), c=vec3(0.); float a=0., face=.8+.2*n.y;
 if(uPol>.003){ vec3 q=floor(vec3(vUv*128.,3.)); float g=texture(uN3,vec3(vUv*64.,1.)*.045+.3).r, a=h1(q+9.), am=clamp(.07+.24*max(n.y,0.)+.40*(g-.40),.02,.34)*uPol, k=step(1.-am,a); vec3 ou=mix(vec3(.95,.60,.12),vec3(1.25,.98,.42),h1(q+3.))*(.60+.45*face); vec3 br=vec3(1.0,.62,.14)*pot(1.-abs(dot(n,normalize(uCam-vW))),2.2)*.75*uPol; c=mix(c,ou,k*.70); a=k*.70; c+=vec3(.9,.6,.15)*step(.985,h1(q+floor(uT*3.)))*uPol;  c=c*uLm.x; c+=br; }
 if(uMen.y>.003){ float y=vW.y-uMen.x; c+=vec3(.62,.34,1.15)*(exp(-abs(y)*(y>0.?3.2:9.))*uMen.y)*(.7+.6*dot(t.rgb,vec3(.33))); } if(uMen.z>.003){ float e=pot(1.-abs(dot(n,normalize(uCam-vW))),2.); c+=vec3(.35,.20,.62)*e*uMen.z; a=max(a,.10*uMen.z); }
 if(a+c.r+c.g+c.b<.004) discard; o=vec4(c,a); }
