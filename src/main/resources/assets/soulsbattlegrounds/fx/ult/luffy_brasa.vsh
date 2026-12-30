#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The light chips that jump from a blow (from forja/luffy-remake by extrair-luffy.js: change the page, not this file).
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
in vec4 iP,iQ; in vec3 iM; uniform float uK,uSobe; out float vF; flat out float vS; out vec3 vN; void main(){ float q=uK-iQ.w, k=q/iM.x, s=iP.w; vF=clamp(k,0.,1.); vS=s; vec3 p=iP.xyz+iQ.xyz*(1.-exp(-q*1.8))/1.8; p.y+=uSobe*q*(.4+s); p+=vec3(gn(vec3(q*.7,s*50.,1.)),gn(vec3(q*.7,s*50.,8.))*.6,gn(vec3(q*.7,s*50.,15.)))*iM.z*min(q,2.);
 float z=(k>0.&&k<1.?1.:0.)*iM.y*ss(0.,.08,k)*(1.-vF*vF); float a=s*40.+q*(3.+5.*s), b=s*77.+q*(2.+3.*fract(s*9.)); vec3 X=vec3(cos(a),sin(a)*cos(b),sin(a)*sin(b)), Y=normalize(cross(X,vec3(sin(b),.3,cos(b)))), Z=cross(X,Y); vN=position; gl_Position=projectionMatrix*viewMatrix*vec4(p+(X*position.x*(1.2+1.4*fract(s*5.))+Y*position.y+Z*position.z*.45)*z,1.); }
