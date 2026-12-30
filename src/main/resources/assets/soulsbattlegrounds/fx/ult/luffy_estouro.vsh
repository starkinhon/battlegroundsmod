#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The short burst of air of a blow (from forja/luffy-remake by extrair-luffy.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT,uNoite,uEscuro;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform float uTom; vec3 cinco(vec3 a,vec3 b,vec3 c,vec3 d,vec3 e,float h){ vec3 k=mix(a,b,ss(.10,.15,h)); k=mix(k,c,ss(.29,.34,h)); k=mix(k,d,ss(.52,.58,h)); return mix(k,e,ss(.80,.88,h)); }
vec3 noite5(vec3 c){ return c*mix(vec3(1.),vec3(.46,.52,.72),uNoite)*mix(vec3(1.),vec3(.78,.74,.80),uEscuro*(1.-uNoite)); }
// Luffy: 5 ar morno (base), 6 ar com vapor rosado (Gear 2), 7 Haki (preto e vermelho), 8 poeira, 9 vento branco (Gear 3)
vec3 pinta(float h){ if(int(uTom)==5) return noite5(cinco(vec3(.62,.55,.47),vec3(.79,.73,.64),vec3(.92,.88,.80),vec3(1.02,.99,.93),vec3(1.16,1.13,1.04),h)); if(int(uTom)==6) return noite5(cinco(vec3(.76,.56,.62),vec3(.90,.74,.78),vec3(.99,.88,.90),vec3(1.05,.97,.97),vec3(1.18,1.15,1.13),h)); if(int(uTom)==7) return cinco(vec3(.030,.006,.014),vec3(.17,.008,.028),vec3(.66,.035,.07),vec3(1.05,.22,.20),vec3(1.20,1.02,.98),h); if(int(uTom)==8) return noite5(cinco(vec3(.33,.27,.21),vec3(.49,.41,.33),vec3(.66,.57,.47),vec3(.81,.73,.62),vec3(.93,.87,.77),h)); if(int(uTom)==9) return noite5(cinco(vec3(.55,.60,.68),vec3(.72,.77,.84),vec3(.86,.90,.95),vec3(.98,1.,1.03),vec3(1.14,1.15,1.16),h)); if(int(uTom)==1) return cinco(vec3(.085,.008,.13),vec3(.33,.03,.52),vec3(.62,.10,.86),vec3(.90,.44,1.02),vec3(1.12,.98,1.14),h); if(int(uTom)==2) return cinco(vec3(.60,.11,.01),vec3(.95,.31,.015),vec3(1.02,.57,.04),vec3(1.06,.83,.22),vec3(1.16,1.08,.82),h); if(int(uTom)==3) return cinco(vec3(.26,.01,.17),vec3(.80,.06,.52),vec3(1.02,.26,.80),vec3(1.06,.68,.97),vec3(1.14,1.05,1.12),h); if(int(uTom)==4) return cinco(vec3(.50,.46,.62),vec3(.68,.65,.80),vec3(.83,.81,.93),vec3(.95,.94,1.02),vec3(1.06,1.05,1.10),h); return cinco(vec3(.11,.02,.32),vec3(.27,.06,.72),vec3(.50,.22,1.),vec3(.78,.60,1.04),vec3(1.10,1.05,1.14),h); }
in vec4 iP,iQ; in float iM; uniform float uK; out vec3 vD; flat out vec3 vI; out float vE; float forma(vec3 d,float s,float k,out float e){ float n=gn(d*1.7+s)*.9+abs(gn(d*3.6+s*2.-k))*.7; e=pot(clamp(gn(d*3.3+s*3.)*1.05+.44,0.,1.),4.); return .74+.32*n+e*1.5*exp(-k*6.)*ss(0.,.05,k); }
void main(){ float k=(uK-iP.w)/iQ.y; vI=vec3(k,iQ.z,iQ.x); vec3 d=normalize(position); vD=d; vE=0.; if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float e, f=forma(d,iQ.z*37.,k,e); vE=e; float R=iQ.x*(1.-exp(-k*11.))*(1.+.10*k)*(1.-.30*ss(.5,1.,k)); vec3 p=d*f*R; p.y*=iM; p.y+=R*.45*ss(.25,1.,k); gl_Position=projectionMatrix*viewMatrix*vec4(iP.xyz+p,1.); }
