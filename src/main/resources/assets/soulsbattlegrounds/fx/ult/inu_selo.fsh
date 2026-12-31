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
vec3 voz(float h,float p){ vec3 a,b,c; if(p<.5){ a=vec3(.055,.012,.17); b=vec3(.40,.10,1.12); c=vec3(1.02,.62,1.55); } else if(p<1.5){ a=vec3(.17,.15,.42); b=vec3(.52,.44,1.10); c=vec3(1.12,1.0,1.46); } else { a=vec3(.13,.004,.018); b=vec3(1.02,.05,.10); c=vec3(1.62,.52,.40); } vec3 k=mix(a,b,ss(0.,.45,h)); k=mix(k,c,ss(.42,.85,h)); return mix(k,vec3(1.75,1.62,1.85),ss(.88,1.25,h)); }
uniform vec4 uB; in vec2 vP; in vec3 vW; out vec4 o; float sg(vec2 p,vec2 a,vec2 b){ vec2 q=p-a,e=b-a; return length(q-e*clamp(dot(q,e)/dot(e,e),0.,1.)); } void main(){ vec2 p=vec2(abs(vP.x),vP.y), q=p-vec2(2.72,.42); float ol=abs(length(q)-.74)-.13, fe=length(q*vec2(2.1,1.))-.36; float li=min(sg(p,vec2(1.98,.30),vec2(1.72,-.10)),sg(p,vec2(1.72,-.10),vec2(1.28,-.10)))-.10; float d=min(min(ol,fe),li); float ab=uB.x; vec2 bo=vP-vec2(0.,-.12-.22*ab); float b=length(bo/vec2(1.22-.12*ab,.10+.62*ab))-1.; float w=fwidth(d); float a=ss(w,-w,d), g=exp(-max(d,0.)*4.2)*uB.y; vec3 c=mix(vec3(.05,.02,.08),voz(.62+.35*uB.y,uB.z),min(uB.y*1.1,1.)); float al=a; vec3 r=c*a; float bw=fwidth(b), k=ss(bw,-bw,b)*step(.02,ab); if(k>0.){ float l=ss(.35,.0,length((bo+vec2(0.,.34*ab))/vec2(.62,.34*ab+.03))-.7); vec3 bc=mix(vec3(.10,.012,.03),vec3(.55,.13,.17),l); bc=mix(bc,vec3(.92,.90,.86),step(.10+.42*ab,bo.y)*ss(1.0,.9,abs(bo.x))); bc+=voz(.55,uB.z)*uB.y*.45*ss(.5,-.6,b); r=mix(r,bc,k); al=max(al,k); } vec3 lu=voz(.45,uB.z)*g*.55*(1.-k); o=vec4((r+lu)*uB.w,(al+g*.12*(1.-k))*uB.w); }
