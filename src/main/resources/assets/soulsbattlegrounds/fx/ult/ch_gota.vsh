#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Drops of blood: they stretch as they fly, hit the ground, flatten and dry (from forja/choso-remake by mod/extrair-choso.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in vec4 aA,aB,aC; uniform float uK,uG; out vec3 vW,vN; flat out float vS; void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
void main(){ float q=uK-aB.w,k=q/aC.z,s=aA.w; vS=s; vN=vec3(0.,1.,0.); vW=vec3(0.); if(q<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float ch=aC.y, tq=(aB.y+sqrt(max(aB.y*aB.y+2.*uG*max(aA.y-ch,0.),0.)))/uG, qq=min(q,tq); vec3 p=vec3(aA.xz+aB.xz*(1.-exp(-qq*.6))/.6,0.).xzy; p.y=aA.y+aB.y*qq-.5*uG*qq*qq; vec3 ve=vec3(aB.x,0.,aB.z)*exp(-qq*.6); ve.y=aB.y-uG*qq; float g=aC.x*ss(0.,.035,q)*ss(.35,1.3,length(p-uCam)), vl=length(ve); vec3 e=position;
 if(q<tq){ vec3 z=ve/max(vl,1e-4),x,y; eixos(z,x,y); float L=1.+min(vl*.10,1.35)*aC.w; float ra=mix(1.,.30,ss(.35,-1.,e.z))*(1.+.12*sin(q*21.+s*40.)); vec3 m=x*e.x*ra+y*e.y*ra+z*e.z*L; p+=m*g/sqrt(sqrt(L)); vN=normalize(x*e.x+y*e.y+z*(e.z/L+.35*(1.-ra))); }
 else { float a=q-tq, b=(1.-exp(-a*22.))*ss(1.,.72,k); float an=atan(e.z,e.x), bo=1.+.38*gn(vec3(cos(an)*1.3,sin(an)*1.3,s*50.)); vec2 fr=normalize(aB.xz+1e-4); vec2 h=e.xz*bo; h+=fr*dot(h,fr)*.5; p.xz+=h*g*(.8+1.0*b)*step(.001,b); p.y=ch+max(e.y,0.)*g*mix(.8,.10,b)+.012; vN=normalize(vec3(e.x,1.2,e.z)); }
 vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
