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
vec3 gelo(float h){ vec3 c=vec3(.030,.030,.150); c=mix(c,vec3(.050,.085,.36),ss(.12,.16,h)); c=mix(c,vec3(.075,.22,.72),ss(.32,.36,h)); c=mix(c,vec3(.16,.50,1.),ss(.54,.58,h)); c=mix(c,vec3(.52,.86,1.),ss(.74,.78,h)); return mix(c,vec3(1.02,1.08,1.12),ss(.92,.96,h)); }
uniform vec4 uSu; uniform float uSoP; in vec3 vW,vN,vL,vE; in float vF,vB; out vec4 o; void main(){ vec3 fl=vec3(0.,uT*1.1,0.); bool lam=vB>11.5&&vB<12.5; float n=gn(vW*vec3(.85,.6,.85)-fl*.75)*.62+gn(vW*vec3(2.2,1.5,2.2)-fl*1.5)*.42; float d=vF-uSu.x+n*1.1; if(d>0.) discard; if(uSoP>.5){ o=vec4(0.); return; }
 vec3 N=normalize(vN), V=normalize(uCam-vW); if(dot(N,V)<0.) N=-N; float f=1.-max(dot(N,V),0.); float lu=.5+.5*dot(N,normalize(vec3(.35,.85,.3)));
 float h=.05+.34*lu+n*.30+.42*ss(.45,1.,f); float a1=gn(vL*vec3(1.5,1.1,1.5)-fl*.55+n*.4), a2=gn(vL*vec3(3.6,2.4,3.6)-fl); float veu=pot(max(0.,1.-abs(a1+a2*.35)*2.7),5.); h+=veu*(lam?.75:.34); if(lam) h+=.22;
 float w=max(max(fwidth(vE.x),fwidth(vE.y)),fwidth(vE.z)); w=clamp(w,.0005,.5); float e=min(vE.x,min(vE.y,vE.z)); float g=.016*(1.+.8*a2); float li=step(e,2.)*ss(g+w*.8,g-w*.2,e)*clamp(.03/max(w,.001)+.25,0.,1.); float bo=ss(-1.1,0.,d);
 h+=uSu.z*(.45+.3*n); vec3 c=gelo(clamp(h,0.,1.3)); c=mix(c,vec3(.70,.95,1.05),li*(.55+.45*ss(-.4,.4,n))); c=mix(c,vec3(1.05,1.12,1.15),max(bo*.9,ss(.86,.97,f)*.6)); float al=clamp(.80+.15*f+li+bo+uSu.z*.3,0.,1.)*uSu.y; o=vec4(c*al,al); }
