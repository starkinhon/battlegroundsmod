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
uniform int uPal; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.12,.16,h)); k=mix(k,c,ss(.32,.36,h)); k=mix(k,d,ss(.55,.60,h)); return mix(k,e,ss(.80,.86,h)); }
vec3 pinta(float h){ if(uPal==1) return cinco(vec3(.06,.32,1.0),vec3(.14,.52,1.12),vec3(.22,.72,1.22),vec3(.50,.96,1.34),vec3(1.45,1.62,1.70),h*.92); if(uPal==2) return cinco(vec3(.24,.02,.42),vec3(.48,.07,.80),vec3(.74,.22,1.03),vec3(.96,.58,1.09),vec3(1.12,1.03,1.15),h); return cinco(vec3(.80,.36,.01),vec3(1.0,.60,.03),vec3(1.05,.82,.10),vec3(1.10,1.0,.44),vec3(1.15,1.13,.92),h); }
vec3 en(float h){ vec3 a,b,c; if(uPal==1){ a=vec3(.08,.38,1.10); b=vec3(.16,.62,1.20); c=vec3(.42,.92,1.32); h*=.92; } else if(uPal==2){ a=vec3(.38,.0,.92); b=vec3(.68,.06,1.25); c=vec3(1.0,.40,1.42); } else { a=vec3(1.0,.50,.0); b=vec3(1.10,.80,.0); c=vec3(1.16,1.02,.12); } vec3 k=mix(a,b,ss(0.,.38,h)); k=mix(k,c,ss(.32,.66,h)); return mix(k,uPal==0?vec3(1.50,1.44,.88):uPal==1?vec3(1.60,1.75,1.80):vec3(1.75,1.75,1.70),ss(.74,1.06,h)); }
uniform vec4 uBo,uBg; uniform float uCapa; in vec3 vD,vW; in float vE; out vec4 o; mat2 gi(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
void main(){ if((uCapa<.5||uCapa>1.5)&&!gl_FrontFacing) discard; vec3 d=normalize(vD), rd=normalize(vW-uCam); float nv=abs(dot(d,rd)), g=uBg.x;
 if(uCapa>1.5){ vec3 q=normalize(d-rd*dot(d,rd)); float ra=gn(q*4.5+vec3(0.,0.,g*.5))*.5+.5; ra=ra*ra+.5*pot(gn(q*11.+g*.6)*.5+.5,3.); float k=nv*nv*nv*(.40+.75*ra)+pot(nv,9.)*.6; if(uPal==1) k*=mix(1.15,.12,ss(.88,.95,nv)); o=vec4(en(.10+.42*nv*nv)*k*.85,k*.42); return; }
 if(uCapa>.5){ float n=gn(d*5.+vec3(0.,-g*2.2,g)), f=vE+n*.35-.42; if(f<0.) discard; float k=ss(0.,.45,f)*(.16+.50*(1.-nv)); if(uPal==1) k*=mix(1.,.35,ss(.4,.9,nv)); o=vec4(uPal==1?mix(vec3(.12,.50,1.12),vec3(.42,.90,1.25),ss(.1,.6,f))*k*.8:en(.40-.26*vE+n*.2+uBg.y)*k,uPal==1?k*.8:k*.5); return; }
 vec3 p=d; float fl; if(uBg.z<.5){ p.xz=gi(g*1.3+d.y*2.4)*p.xz; fl=1.-abs(gn(p*2.6))*2.6; } else if(uBg.z<1.5){ float o1=d.y*.8+d.x*.45+d.z*.38; fl=.75*sin((o1+gn(p*1.8+g*.3)*.35)*15.-g*7.); } else { p.xy=gi(g*.9)*p.xy; fl=gn(p*2.6+vec3(0.,-g*1.5,0.))*1.5+gn(p*6.-g*1.2)*.6; }
 float h=.12+.50*nv+.42*pot(nv,5.)+fl*.24*(1.-.5*nv*nv)+uBg.y; if(uPal==1) h+=.60*ss(.45,.95,nv)-.04; o=vec4(en(max(h,.0)),1.)*mix(.80,1.,ss(0.,.35,nv)); }
