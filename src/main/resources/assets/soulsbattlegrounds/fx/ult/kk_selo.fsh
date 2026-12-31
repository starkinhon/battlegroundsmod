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
vec3 el(float h){ vec3 k=mix(vec3(.04,.17,.85),vec3(.14,.48,1.35),ss(0.,.34,h)); k=mix(k,vec3(.52,.95,1.70),ss(.30,.62,h)); return mix(k,vec3(1.75,1.85,1.95),ss(.62,.95,h)); }
uniform vec4 uS,uK; uniform float uCo[8]; in vec3 vW; out vec4 o; float sg(vec2 p,vec2 a,vec2 b,float w){ vec2 q=p-a,e=b-a; float u=clamp(dot(q,e)/dot(e,e),0.,1.); return length(q-e*u)-w*(1.25-.75*u); }
float letra(vec2 p,float s){ vec3 k=vec3(s,s*1.7+3.,9.); float d=9.; d=min(d,sg(p,vec2(-.34,.30-.2*h1(k)),vec2(.36,.34-.2*h1(k+1.)),.055)); d=min(d,sg(p,vec2(-.02+.3*(h1(k+2.)-.5),.44),vec2(.05-.3*(h1(k+3.)-.5),-.42),.065)); d=min(d,sg(p,vec2(-.30,.05),vec2(.32*h1(k+4.),-.02),.05)); if(h1(k+5.)>.35) d=min(d,sg(p,vec2(-.06,-.05),vec2(-.40,-.42),.06)); if(h1(k+6.)>.3) d=min(d,sg(p,vec2(.06,-.04),vec2(.42,-.40),.065)); if(h1(k+7.)>.6) d=min(d,sg(p,vec2(.26,.18),vec2(.30,-.12),.05)); return d; }
void main(){ vec2 p=vW.xz; vec2 A=uS.xy, B=uS.zw, e=B-A; float L=length(e); e/=L; vec2 q=p-B; float r=length(q), s=dot(p-A,e), x=dot(p-A,vec2(-e.y,e.x)); float d=9., rev=0.; float bo=gn(vec3(p*7.,3.))*.018+gn(vec3(p*19.,8.))*.010;
 float fimC=L-1.12; if(s>-.1&&s<fimC&&r>1.10){ float a=x+.05*sin(s*2.3+1.); d=min(d,abs(a-.27)-.020-.012*sin(s*5.)); d=min(d,abs(a+.27)-.024+.012*sin(s*4.+2.)); float c=floor(s/.46); d=min(d,letra(vec2(a/.42,(s/.46-c-.5)*1.05),c+3.)*.42); rev=s; }
 else { float a=atan(q.y,q.x); if(r<1.14){ d=min(d,abs(r-1.10)-.030-.012*sin(a*3.)); d=min(d,abs(r-.66)-.018-.008*sin(a*5.+1.)); float n=14., c=floor((a+3.14159)/6.28318*n); float f=(a+3.14159)/6.28318*n-c-.5; if(r>.66) d=min(d,letra(vec2(f*.92,(r-.88)/.40),c+20.)*.38); if(r<.64) d=min(d,letra(q/1.05,91.)*1.05); rev=L-1.12+(1.12-r)*.4+abs(a)*.30; }
  else if(r<2.5){ float n=8., k=(a-.3)/6.28318*n, c=floor(k+.5), f=(k-c)*6.28318/n*r; d=min(d,abs(f-.17+.04*sin(r*4.))-.014); d=min(d,abs(f+.17-.04*sin(r*4.+1.))-.016); float cr=floor((r-1.14)/.40); d=min(d,letra(vec2(f/.27,((r-1.14)/.40-cr-.5)),c*7.+cr+50.)*.28); d+=.10*ss(2.25,2.45,r); rev=L+.2+(r-1.1)*1.1+.16*mod(c*3.,4.); } }
 for(int i=0;i<8;i++) if(uCo[i]>.5){ float an=float(i)/8.*6.28318+.3; vec2 c=floor(B+vec2(cos(an),sin(an))*2.34); if(all(greaterThan(p,c-.02))&&all(lessThan(p,c+1.02))) discard; }
 d+=bo; float idd=(uK.x*(L+3.2)-rev); if(idd<0.) discard; float k=ss(.012,-.012,d), fr=exp(-idd*1.5), ha=exp(-max(d,0.)*13.)*(.32*uK.y+.35*fr); float se=gn(vec3(p*9.,1.)); vec3 c=mix(vec3(.30,.012,.015),vec3(.46,.03,.03),ss(-.3,.4,se))*mix(1.,.6,(1.-uDia)); c+=vec3(1.3,.12,.07)*(.95*fr+uK.y*(.55+.35*sin(uT*17.)))*k; float al=k*(.93-.12*se); o=vec4(c*al+vec3(1.15,.07,.05)*ha*(1.-al),al+ha*.35*(1.-al))*uK.z; }
