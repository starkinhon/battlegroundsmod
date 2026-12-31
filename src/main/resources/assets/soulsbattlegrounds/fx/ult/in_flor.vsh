#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Cosmos, the Ino's flower: no two alike (from forja/ino-remake by mod/extrair-ino.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }

// luz da mente: roxo fundo, lilás, branco estourado (passa de 1 de propósito, é o que brilha)
vec3 men(float h){ vec3 k=mix(vec3(.34,.12,1.02),vec3(.86,.44,1.52),ss(.05,.40,h)); k=mix(k,vec3(1.45,1.08,1.86),ss(.40,.70,h)); return mix(k,vec3(2.35,2.20,2.65),ss(.70,1.05,h))*mix(1.,.86,(1.-uDia)); }
mat2 gi2(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
vec3 girar(vec3 p, vec3 e, float a){ float c=cos(a), s=sin(a); return p*c+cross(e,p)*s+e*dot(e,p)*(1.-c); }
in float aF; in vec4 iA,iB,iC; uniform float uG,uMu; out vec3 vC,vW; out vec4 vQ; void main(){ float tp=position.x, u=position.y, w=position.z, S=iA.w*60., k=clamp((uG-iB.w)/.55,0.,1.), g=k<1.?1.+2.7*pot(k-1.,3.)+1.7*pot(k-1.,2.):1.; vC=vec3(0.); vW=vec3(0.); vQ=vec4(tp,u,w,S); if(k<=0.||(tp>1.5&&tp<2.5&&aF>=iC.w)){ gl_Position=vec4(2.,2.,2.,1.); return; } float h=iB.x*g*(1.-.30*uMu), an=S; vec3 le=vec3(cos(an),0.,sin(an)); float ve=sin(uT*1.7+iA.x*.8+iA.z*.6)*.06+sin(uT*3.9+S)*.02; vec3 vto=vec3(ve,0.,ve*.6); float in1=.22+.30*fract(S*3.)+uMu*(.75+.5*fract(S*5.));
 #define HA(s) (iA.xyz+vec3(0.,h*((s)-uMu*.42*(s)*(s)),0.)+le*h*in1*(s)*(s)*.75+vto*h*3.*(s)*(s))
 vec3 to=HA(1.), N=normalize(vec3(0.,1.-1.25*uMu,0.)+le*(.55+.5*fract(S*7.)+.5*uMu)+vto*1.5), X=normalize(cross(N,vec3(.13,.2,1.))), Y=cross(N,X), p; float tam=iB.y*ss(.35,1.,k)*(1.-.18*uMu), ab=iB.z*ss(.55,1.,k)*(1.-.75*uMu);
 if(tp<.5){ vec3 c=HA(u); p=c+vec3(cos(w),0.,sin(w))*.013*(1.2-.5*u); vC=mix(vec3(.17,.34,.13),vec3(.34,.56,.22),u); }
 else if(tp<1.5){ float a=S*2.+aF*2.3, y=.18+.22*aF; vec3 d=vec3(cos(a),0.,sin(a)), t=vec3(-d.z,0.,d.x); float L=h*(.42-.07*aF); p=HA(y)+d*L*u+vec3(0.,L*(.75*u-.85*u*u-uMu*.5*u*u),0.)+t*w*.022*(1.-u*.92)*(1.+.8*sin(u*3.1)); vC=mix(vec3(.20,.40,.15),vec3(.45,.68,.27),u); }
 else if(tp<2.5){ float hh=fract(sin(aF*12.9+S*3.7)*437.), a=aF/iC.w*6.28318+(hh-.5)*.35, L=tam*(.86+.28*hh); vec3 r=X*cos(a)+Y*sin(a), t=cross(N,r); float cu=mix(1.35,.16+.30*hh,ab), la=L*.44*pot(sin(3.14159*min(.93,.10+.80*u)),.75)*(8./max(iC.w,5.)*.55+.5); float re=(u>.9?(.10*abs(sin(w*4.7+.3))-.02*hh):0.); float uu=u-re*(1.-0.); p=to+N*.012+r*L*(.10+.95*uu)*cos(cu)+N*L*uu*sin(cu)-N*L*.24*uu*uu*ab*(.5+hh)+t*w*la+N*(w*w*.10*L)*(hh-.3); vC=mix(iC.rgb*vec3(.62,.40,.62),iC.rgb,ss(.0,.62,u)); }
 else { float R=tam*.20*sqrt(max(1.-u*u*.9,0.)); p=to+N*(.012+tam*.13*u)+(X*cos(w)+Y*sin(w))*R*(1.-.7*step(.99,u)); vC=mix(vec3(.80,.46,.08),vec3(1.,.82,.24),u); }
 vC=mix(vC,vec3(dot(vC,vec3(.33)))*vec3(.98,.78,.50),uMu*.80); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
