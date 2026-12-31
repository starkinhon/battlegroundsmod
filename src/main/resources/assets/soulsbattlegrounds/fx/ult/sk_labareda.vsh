#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Tongues of fire: white hot, yellow, orange, dark red, torn away as they cool (from forja/sasuke-remake by mod/extrair-sasuke.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme,uPele;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec4 iA,iB,iC; in vec3 iE; uniform float uK,uFreia; out vec3 vD,vN,vW; flat out vec4 vS; out float vA; void main(){ float q=uK-iB.w, k=q/iC.x, s=iA.w*41.; vS=vec4(k,s,iC.w,0.); vD=normalize(position); vN=vD; vW=vec3(0.); vA=0.; if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float f=(1.-exp(-q*uFreia))/uFreia; vec3 c=iA.xyz+iB.xyz*f+vec3(0.,iE.x*q*q,0.); vec3 e=normalize(iB.xyz*exp(-q*uFreia)*iE.y+vec3(0.,1.+iE.x*q*2.,0.)), x=normalize(cross(abs(e.z)>.93?vec3(1.,0.,0.):vec3(0.,0.,1.),e)), z=cross(x,e); vec3 d=vD; float a=d.y; vec3 g=vec3(d.x,d.y*.7-q*(1.3+1.2*iE.z),d.z);
 float n=gn(g*1.45+s)*.62+gn(g*3.3+s*1.7)*.30+gn(g*6.7+s)*.13; float R=iC.y*(.35+.65*(1.-exp(-q*(iE.z>.5?9.:5.))))*(1.-.80*ss(.45,1.,k)); float fi=mix(1.,.30,ss(-.1,1.,a)); float r=1.+n*.95; vec3 p=vec3(d.x*fi*r,(a>0.?a*(1.+iC.z*(1.+n*.8)):a*.85)*(.8+.3*r),d.z*fi*r); float ba=ss(.1,1.6,p.y)*iC.z*.22; p.x+=gn(vec3(q*2.2,p.y*.8-q*2.,s))*ba*1.6; p.z+=gn(vec3(s,p.y*.8-q*2.,q*2.2))*ba*1.6; vN=normalize(x*d.x+e*d.y*.5+z*d.z); vA=a; vW=c+(x*p.x+e*p.y+z*p.z)*R; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
