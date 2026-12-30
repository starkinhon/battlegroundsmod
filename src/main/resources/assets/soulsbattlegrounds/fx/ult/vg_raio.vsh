#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Vegeta's beam: heart (uCapa 0), torn skin (1) and the light round it (2) (from forja/vegeta-remake by mod/extrair-vegeta.js: change the page, not this file).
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
void eixos(vec3 n, out vec3 x, out vec3 z){ x=normalize(cross(abs(n.y)>.93?vec3(0.,0.,1.):vec3(0.,1.,0.),n)); z=cross(x,n); }
uniform vec3 uDe,uDi; uniform vec4 uFa,uFb; uniform float uCapa,uK; out vec4 vQ; out vec3 vN,vW; out float vZ;
void main(){ float L=uFa.y-uFa.x, R=uFa.z, u=position.x, a=position.y; if(L<.05||R<.005){ gl_Position=vec4(2.,2.,2.,1.); vQ=vec4(0.); vN=vW=vec3(0.); vZ=0.; return; } float ca=min(R*1.5,L*.5), z; if(uCapa>1.5){ float H=R*2.7, x=u<.2?-H*cos(u/.2*1.5708):u>.8?L+H*sin((u-.8)/.2*1.5708):L*(u-.2)/.6, rr=u<.2?H*sin(u/.2*1.5708):u>.8?H*cos((u-.8)/.2*1.5708):H; vec3 X,Z; eixos(uDi,X,Z); vN=X; vQ=vec4(0.); vZ=0.; vW=uDe+uDi*(uFa.x+x)+(X*cos(a)+Z*sin(a))*rr; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); return; } z=u<.12?mix(0.,min(R*2.2,L*.3),u/.12):u>.84?L-ca*(1.-pot((u-.84)/.16,.6)):mix(min(R*2.2,L*.3),L-ca,(u-.12)/.72); float zz=uFa.x+z; vec3 X,Z; eixos(uDi,X,Z); float ponta=clamp((z-(L-ca))/ca,0.,1.); float r=R*sqrt(max(1.-ponta*ponta,0.))*(1.+.42*exp(-pot((L-z-ca*.9)/(R*1.6),2.)))*mix(uFa.x>.05?.05:.55,1.,ss(0.,R*1.8,z)); vec2 c=vec2(cos(a),sin(a)); float v=uK*uFb.z;
 r*=1.+uFb.w*sin(zz*1.55/R*.5-v*1.3); float n=gn(vec3(c*1.2,(zz-v)*.32/R*.6))*.20+gn(vec3(c*2.8,(zz-v*1.3)*.62/R*.6))*.09; float gi=a-zz*uFb.x-uK*3.; float tr=0.; if(uCapa>.5){ n=gn(vec3(cos(gi)*1.5,sin(gi)*1.5,(zz-v*1.15)*.22/R))*.40; r*=1.24+.16*uFa.w; } else tr=uFb.y*pot(abs(cos(gi*1.5)),3.)*.30; r*=1.+n+tr; r*=1.-.88*uFa.w*(uCapa>.5?.8:1.)*(1.+.5*gn(vec3(zz*.45/R,3.,uK))); r=max(r,0.);
 vec3 rd=X*c.x+Z*c.y; vN=normalize(rd+uDi*ponta*1.6); vW=uDe+uDi*zz+rd*r; vQ=vec4(zz,c,tr); vZ=ponta; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
