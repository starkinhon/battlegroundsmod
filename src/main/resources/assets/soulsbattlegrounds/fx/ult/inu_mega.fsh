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
vec3 voz(float h,float p){ vec3 a,b,c; if(p<.5){ a=vec3(.055,.012,.17); b=vec3(.40,.10,1.12); c=vec3(1.02,.62,1.55); } else if(p<1.5){ a=vec3(.17,.15,.42); b=vec3(.52,.44,1.10); c=vec3(1.12,1.0,1.46); } else { a=vec3(.13,.004,.018); b=vec3(1.02,.05,.10); c=vec3(1.62,.52,.40); } vec3 k=mix(a,b,ss(0.,.45,h)); k=mix(k,c,ss(.42,.85,h)); return mix(k,vec3(1.75,1.62,1.85),ss(.88,1.25,h)); }
uniform float uLm; vec3 brasa(vec3 p,vec3 n){ vec3 l=uBola-p; return uCorL*uLuz*(.3+.7*max(dot(n,normalize(l)),0.))/(1.+dot(l,l)/(uAlc*uAlc)*2.6); } uniform float uV; in vec3 vW,vN,vC,vO; out vec4 o; void main(){ vec3 n=normalize(vN), rd=normalize(vW-uCam); if(dot(n,rd)>0.) n=-n; vec3 b=vC; float an=atan(vO.y,abs(vO.x)); vec2 q=vec2((vO.z-5.6)/1.15,(an-.12)*3.2/1.15*min(1.,vO.z*.16+.1)); float L=length(q), d=min(abs(L-.8)-.12,length(q*vec2(1.,2.4))-.42); if(vC.r>.8&&vO.z>3.){ float k=ss(.06,-.02,d); b=mix(b,vec3(.10,.05,.16),k); b+=voz(.6,0.)*k*uV; } vec3 c=b*uLm*(.70+.30*n.y)+brasa(vW,n)*(b*.8+.05); vec3 r=reflect(rd,n); c+=vec3(1.)*pot(max(dot(r,normalize(vec3(-.62,.62,-.35))),0.),30.)*.45*mix(1.,.4,(1.-uDia)); float de=ss(9.,1.,length(vO.xy))*ss(6.5,10.5,vO.z)*uV; if(vC.g<.45&&vC.r<.5&&vC.r>.35) c+=voz(.7,0.)*de*.9; o=vec4(c,1.); }
