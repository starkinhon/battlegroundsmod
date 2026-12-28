#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uA,uTb; in vec2 vP; out vec4 o; void main(){ float r=length(vP)*4.2; if(r>4.2) discard; float a=atan(vP.y,vP.x), lr=log(max(r,.05)); vec3 q=vec3(cos(a+lr*1.7+uTb*2.6)*.42,sin(a+lr*1.7+uTb*2.6)*.42,lr*.55+uTb*.9); float n=texture(uN3,q).r*.62+texture(uN3,q*2.3+.4).g*.38; float br=ss(.47,.66,n+.16*ss(2.,1.,r))*ss(4.1,1.5,r)*ss(.95,1.1,r); float disco=ss(1.03,.99,r); float an=exp(-abs(r-1.06)*21.), an2=exp(-abs(r-1.3)*6.)*(.4+.9*n); float al=max(disco,br*.95); vec3 c=vec3(.015,.004,.025)*br+vec3(.95,.86,1.)*an*(.7+.6*n)+vec3(.42,.15,.8)*an2*.75+vec3(.3,.1,.6)*exp(-max(r-1.,0.)*1.9)*.22*(1.-disco); o=vec4(c*uA,al*uA); }
