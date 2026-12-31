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
vec3 el(float h){ vec3 k=mix(vec3(.04,.17,.85),vec3(.14,.48,1.35),ss(0.,.34,h)); k=mix(k,vec3(.52,.95,1.70),ss(.30,.62,h)); return mix(k,vec3(1.75,1.85,1.95),ss(.62,.95,h)); }
uniform mat4 projectionMatrix,viewMatrix; uniform vec4 uC,uJ; uniform vec3 uQue; in vec3 vW; out vec4 o; void main(){ if(gl_FrontFacing) discard; vec3 rd=normalize(vW-uCam), q=uC.xyz-uCam; float tb=max(dot(q,rd),0.); vec3 p=rd*tb-q; float d=length(p)/uC.w; if(d>=1.) discard; vec3 e=p/max(length(p),1e-4); float ep=floor(uT*uJ.w), n=gn(e*3.2+ep*7.7)*.8+gn(e*8.5+ep*3.3)*.55, ag=pot(clamp(.40+n,0.,1.),3.2); float x=1.-d, mi=uJ.y; float k=ss(mi*1.15,mi*.55,d), br=k+.95*exp(-d*d*(9.+9.*(1.-ag)))*(.45+.85*ag)*ss(1.,.65,d)+.22*x*x*x; br*=uJ.x; vec4 cp=projectionMatrix*viewMatrix*vec4(uCam+rd*max(tb-uC.w*uJ.z,.12),1.); gl_FragDepth=clamp(cp.z/cp.w*.5+.5,0.,1.); vec3 cc=uQue.x>0.?mix(uQue*(.5+br),vec3(1.9,1.75,1.7),ss(.72,1.,br)):el(min(br*1.05,1.1)); o=vec4(cc*min(br,1.),min(br,1.)*mix(.45,1.,k)); }
