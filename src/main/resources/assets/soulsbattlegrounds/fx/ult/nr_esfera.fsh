#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; vec3 cMi(){ return uPal==1?vec3(1.42,1.52,1.52):uPal==2?vec3(1.55,1.38,.85):uPal==3?vec3(.98,.92,.82):vec3(1.36,1.52,1.62); } vec3 cCo(){ return uPal==1?vec3(.55,.90,1.02):uPal==2?vec3(1.0,.56,.10):uPal==3?vec3(.80,.70,.57):vec3(.22,.68,1.04); } vec3 cFu(){ return uPal==1?vec3(.16,.50,.82):uPal==2?vec3(.62,.24,.02):uPal==3?vec3(.50,.41,.32):vec3(.03,.30,.92); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
float cr(float n,float k,float e){ return pot(clamp(1.-abs(n)*k,0.,1.),e); }
float noi(){ return uPal==3?mix(1.,.42,(1.-uDia)):1.; }
uniform mat4 projectionMatrix,viewMatrix; uniform vec4 uO,uP; in vec3 vW; out vec4 o;
vec2 casca(vec3 n,float i,float g){ vec3 ax=normalize(vec3(sin(i*2.3)*.55,1.,cos(i*1.9)*.55)), a=lado(ax), b=cross(ax,a); float la=dot(n,ax), an=atan(dot(n,b),dot(n,a))-g*(i<.5||i>2.5&&i<3.5?1.:-1.2)-la*2.2; vec2 c=vec2(cos(an),sin(an)); float h=gn(vec3(la*13.+i*5.,c*1.5+i)), k=gn(vec3(la*27.+i*9.,c*2.9-i)), w=gn(vec3(la*2.4+i,c*.9+g*.1)); return vec2(cr(h,4.2,2.2)*.65+cr(k,3.8,2.6)*.75,ss(-.15,.45,w)); }
void main(){ if(gl_FrontFacing) discard; vec3 rd=normalize(vW-uCam), oc=uCam-uO.xyz; float R=uO.w, b=dot(oc,rd), cc=dot(oc,oc), h=R*R-(cc-b*b); if(h<=0.) discard; h=sqrt(h); if(-b+h<0.) discard; float p=sqrt(max(cc-b*b,0.))/R, z=sqrt(max(1.-p*p,0.)); vec3 acc=vec3(0.); float T=1., g=uP.x;
 for(int i=0;i<5;i++){ float fi=float(i), rr=1.-.17*fi; for(int s=0;s<2;s++){ if(s==1&&i>1) continue; float hh=rr*rr-p*p; if(hh<=0.) continue; float t=-b+(s==0?-1.:1.)*sqrt(hh)*R; if(t<.05) continue; vec3 q=uCam+rd*t; if(q.y<uP.w) continue; vec3 n=(q-uO.xyz)/(R*rr); vec2 e=casca(n,fi+float(s)*5.,g*(1.+.25*fi)); if(uP.y>.001){ float ra=gn(n*2.2+fi)*.8+gn(n*6.+g*.2)*.4+.5; if(ra<uP.y*1.35) continue; } float gz=1.-sqrt(hh)/rr; float a=(e.x*(.46+.30*gz)*(i>2?.55:1.)+e.y*.045+(i==0?.20*pot(gz,2.6)+.05:0.))*uP.z*(s==1?.55:1.); a=clamp(a,0.,.92); vec3 c=mix(cCo()*.95,cMi(),clamp(e.x*.9+.45*pot(gz,3.),0.,1.)); if(s==1) c*=.8; acc+=T*a*c; T*=1.-a*.82; } }
 float al=1.-T; if(al<.004) discard; vec4 cp=projectionMatrix*viewMatrix*vec4(uCam+rd*max(-b-h,.1),1.); gl_FragDepth=clamp(cp.z/cp.w*.5+.5,0.,1.); o=vec4(acc,al); }
