#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The crescent of the Shift + C: light through water (from forja/madara-remake by extrair-madara.js: change the page, not this file).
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
uniform vec3 uM,uA,uD,uNn; uniform vec4 uLu; out vec3 vQ,vW,vN; vec3 lua(float s, float a){ float b=max(1.-s*s,0.); float g=7.4*pot(b,.72), e=1.25*pot(b,.6); float c=cos(a), h=sin(a); float ao=-7.2*s*s-g*(.5-.5*c)+.55*gn(vec3(s*5.,uLu.w*1.6,3.))*(.5-.5*c)*2.2, al=h*e*(.55+.45*c)*(.9+.35*gn(vec3(s*4.+7.,c,uLu.w))); return vec3(s*20.,ao,al); }
void main(){ float s=position.x, a=position.y; vec3 l=lua(s,a), l1=lua(s+.01,a)-l, l2=lua(s,a+.03)-l, n=normalize(cross(l1,l2)+1e-6); if(abs(s)>.985) n=vec3(sign(s),0.,0.); l+=n*uLu.z*(.4+.6*max(1.-s*s,0.)); l*=uLu.x; vec3 w=uM+uA*l.x+uD*l.y+uNn*l.z; vW=w; vN=uA*n.x+uD*n.y+uNn*n.z; vQ=vec3(s,.5+.5*cos(a),sin(a)); gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
