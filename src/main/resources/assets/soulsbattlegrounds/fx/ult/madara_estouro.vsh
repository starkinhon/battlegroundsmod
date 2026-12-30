#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A blow of the Susanoo's: one shell pulled into points, torn as it goes (from forja/madara-remake by extrair-madara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
vec3 gelo(float h){ vec3 c=vec3(.030,.030,.150); c=mix(c,vec3(.050,.085,.36),ss(.12,.16,h)); c=mix(c,vec3(.075,.22,.72),ss(.32,.36,h)); c=mix(c,vec3(.16,.50,1.),ss(.54,.58,h)); c=mix(c,vec3(.52,.86,1.),ss(.74,.78,h)); return mix(c,vec3(1.02,1.08,1.12),ss(.92,.96,h)); }
uniform vec4 uEs; uniform vec3 uCe,uEx; out float vR,vS; out vec3 vD; void main(){ vec3 d=normalize(position); float a=gn(d*1.7+uEs.z*3.1), b=gn(d*3.9+uEs.z*1.7); float s=pot(clamp(1.-abs(a+b*.45)*2.1,0.,1.),2.6), k=1.-pot(1.-uEs.y,3.4); float r=uEs.x*(.16+.30*k+(.95*s+.12*b)*k*(1.+.4*uEs.y)); vec3 q=d*r; float ax=dot(q,uEx); q+=uEx*ax*uEs.w; vR=clamp(r/uEs.x,0.,1.5); vS=s; vD=d; gl_Position=projectionMatrix*viewMatrix*vec4(uCe+q,1.); }
