#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The slabs round the crater that lift and lean out (from forja/nanami-remake by mod/extrair-nanami.js: change the page, not this file).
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
const vec3 TINTA=vec3(.035,.032,.040), PAPEL=vec3(.96,.945,.90);
// luz da técnica: miolo branco, corpo dourado, beirada âmbar. l = 0 (beirada) a 1 (miolo)
vec3 ouro(float l){ return mix(mix(vec3(.86,.44,.08),vec3(1.22,.86,.30),ss(.0,.45,l)),vec3(1.62,1.52,1.22),ss(.5,1.,l)); }
uniform vec4 uAltR; uniform float uAltY; float alt(vec2 p){ vec2 m=(floor(p-uAltR.xy)+.5)/uAltR.z; return m.x<0.||m.y<0.||m.x>1.||m.y>1.?-1e4:textureLod(uAlt,m,0.).r+uAltY; }
mat3 gira(vec3 a,float g){ float c=cos(g),s=sin(g),d=1.-c; return mat3(d*a.x*a.x+c,d*a.x*a.y+s*a.z,d*a.x*a.z-s*a.y,d*a.x*a.y-s*a.z,d*a.y*a.y+c,d*a.y*a.z+s*a.x,d*a.x*a.z+s*a.y,d*a.y*a.z-s*a.x,d*a.z*a.z+c); }
in vec4 aP,aK,iQ; in vec3 aV,normal; in vec2 uv; out vec2 vT,vL; out vec3 vC; uniform vec4 uPl;
void main(){ vT=uv; vC=aP.rgb; vL=aV.xy; float q=uPl.x-aK.w; vec2 f=vec2(cos(iQ.x),sin(iQ.x)); float k=q<=0.?0.:1.-exp(-q*15.)*cos(q*17.); k*=1.-ss(uPl.y-.9,uPl.y-.1,uPl.x+normal.x*.2); vec3 a=vec3(f.y*iQ.z,iQ.w,-f.x*iQ.z)*k; vec3 p=aK.xyz+vec3(f.x*.28,iQ.y,f.y*.28)*k+gira(vec3(1.,0.,0.),a.x)*gira(vec3(0.,1.,0.),a.y)*gira(vec3(0.,0.,1.),a.z)*(position*.995); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); if(q<=0.||k<.01||alt(aK.xz)<aK.y+.2) gl_Position=vec4(2.,2.,2.,1.); }
