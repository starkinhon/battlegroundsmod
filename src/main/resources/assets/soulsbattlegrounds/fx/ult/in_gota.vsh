#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The mod's pixel blood: square drops that fall and stain on the block's own grid (from forja/inumaki-remake by mod/extrair-inumaki.js: change the page, not this file).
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
vec3 voz(float h,float p){ vec3 a,b,c; if(p<.5){ a=vec3(.055,.012,.17); b=vec3(.40,.10,1.12); c=vec3(1.02,.62,1.55); } else if(p<1.5){ a=vec3(.17,.15,.42); b=vec3(.52,.44,1.10); c=vec3(1.12,1.0,1.46); } else { a=vec3(.13,.004,.018); b=vec3(1.02,.05,.10); c=vec3(1.62,.52,.40); } vec3 k=mix(a,b,ss(0.,.45,h)); k=mix(k,c,ss(.42,.85,h)); return mix(k,vec3(1.75,1.62,1.85),ss(.88,1.25,h)); }
in vec4 iA,iB,iC; uniform float uK; out vec3 vW; flat out float vF; void main(){ float q=uK-iA.w; vW=vec3(0.); vF=iC.w; if(q<=0.||q>iC.x){ gl_Position=vec4(2.,2.,2.,1.); return; } float G=19., tq=(iB.y+sqrt(max(iB.y*iB.y+2.*G*(iA.y-iC.z),0.)))/G, dr=.8, qq=min(q,tq), f=(1.-exp(-qq*dr))/dr; vec3 p=iA.xyz+vec3(iB.x,0.,iB.z)*f; p.y+=iB.y*qq-.5*G*qq*qq; float g=iC.y*(1.-ss(.85,1.,q/iC.x)); if(q<tq) vW=p+position*g; else { float n=1.+floor(iC.w*3.); vec3 c=vec3((floor(p.x*16.)+.5)/16.,iC.z+.012+iC.w*.006,(floor(p.z*16.)+.5)/16.); vW=c+vec3(position.x*n,position.y*.05,position.z*(1.+floor(fract(iC.w*7.3)*3.)))/16.*(1.-ss(.85,1.,q/iC.x)); } gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
