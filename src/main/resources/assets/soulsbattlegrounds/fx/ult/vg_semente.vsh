#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The balls of the Lucora Gun: full in front, a point behind (uHa 1 = the light round each) (from forja/vegeta-remake by mod/extrair-vegeta.js: change the page, not this file).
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
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.12,.16,h)); k=mix(k,c,ss(.32,.36,h)); k=mix(k,d,ss(.55,.60,h)); return mix(k,e,ss(.80,.86,h)); }
vec3 pinta(float h){ if(uPal==1) return cinco(vec3(.06,.32,1.0),vec3(.14,.52,1.12),vec3(.22,.72,1.22),vec3(.50,.96,1.34),vec3(1.45,1.62,1.70),h*.92); if(uPal==2) return cinco(vec3(.24,.02,.42),vec3(.48,.07,.80),vec3(.74,.22,1.03),vec3(.96,.58,1.09),vec3(1.12,1.03,1.15),h); return cinco(vec3(.80,.36,.01),vec3(1.0,.60,.03),vec3(1.05,.82,.10),vec3(1.10,1.0,.44),vec3(1.15,1.13,.92),h); }
vec3 en(float h){ vec3 a,b,c; if(uPal==1){ a=vec3(.08,.38,1.10); b=vec3(.16,.62,1.20); c=vec3(.42,.92,1.32); h*=.92; } else if(uPal==2){ a=vec3(.38,.0,.92); b=vec3(.68,.06,1.25); c=vec3(1.0,.40,1.42); } else { a=vec3(1.0,.50,.0); b=vec3(1.10,.80,.0); c=vec3(1.16,1.02,.12); } vec3 k=mix(a,b,ss(0.,.38,h)); k=mix(k,c,ss(.32,.66,h)); return mix(k,uPal==0?vec3(1.50,1.44,.88):uPal==1?vec3(1.60,1.75,1.80):vec3(1.75,1.75,1.70),ss(.74,1.06,h)); }
in vec4 iA,iB; uniform float uHa; out vec3 vQ,vN,vW; flat out float vS; flat out vec3 vEi; flat out vec4 vP; void main(){ vP=iA; vS=iB.w; vEi=normalize(iB.xyz+vec3(1e-5)); if(uHa>.5){ float H=iA.w*3.1, th=3.14159*position.x; vec3 e=vEi, X=normalize(cross(vec3(0.,1.,0.),e)), Y=cross(e,X); vN=X; vQ=vec3(0.); vW=iA.xyz-e*iA.w*1.6+(X*cos(position.y)+Y*sin(position.y))*sin(th)*H+e*cos(th)*H*1.5; gl_Position=iA.w<.004?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(vW,1.); return; } float u=position.x, a=position.y, R=iA.w*(1.+uHa*1.9); vec3 d=normalize(iB.xyz+vec3(1e-5)), x=normalize(cross(vec3(0.,1.,0.),d)), y=cross(d,x); vec2 c=vec2(cos(a),sin(a)); float n=gn(vec3(c*1.6,u*4.-uT*9.+iB.w*30.)); float r=R*(u<.3?sqrt(max(1.-pot(1.-u/.3,2.),0.)):pot(1.-(u-.3)/.7,1.25)*(1.+.7*n*ss(.3,.9,u))); vec3 k=x*c.x+y*c.y; vN=normalize(k+d*(u<.3?1.-u/.3:0.)); vW=iA.xyz+k*r+d*R*(1.-u*mix(7.6,3.6,uHa)); vQ=vec3(c,u); gl_Position=R<.004?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(vW,1.); }
