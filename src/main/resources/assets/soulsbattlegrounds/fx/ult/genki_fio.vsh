#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The energy leaving every living thing round it.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix,modelViewMatrix; in vec3 position; in vec3 normal; in vec2 uv;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
in vec3 aS; in vec3 aM; in vec4 aH; in vec3 aK; uniform vec3 uDest; uniform float uIni,uFim,uDr; out vec2 vP; out float vF,vI; out vec3 vCor; uniform float uCorta;
vec3 cam(vec3 s, vec3 m, vec4 h, float viv, float u){ float an=h.x*6.283+u*(11.+6.*h.y); vec3 a=s+vec3(cos(an),0.,sin(an))*(.42+.25*h.z)*viv*(1.-ss(.16,.34,u))+vec3(0.,viv>.5?mix(.15,2.5,ss(0.,.3,u)):u*5.,0.);
 float e=pot(clamp((u-.1)/.9,0.,1.),1.75); vec3 j=(h.xyz-.5); vec3 c=m+j*vec3(3.,3.,3.)*(viv>.5?1.:3.5); vec3 f=uDest+normalize(j+.001)*uDr*.62; vec3 b=mix(mix(s+vec3(0.,1.8,0.),c,e),mix(c,f,e),e); return mix(a,b,ss(.08,.36,u)); }
void main(){ float viv=aK.x, P=aK.y, at=aK.z; float cy=(uT-uIni-at)/P+aH.w, n=floor(cy), u=cy-n; vec4 h=fract(aH*vec4(1.,1.7,2.3,1.)+n*vec4(.618,.317,.731,0.)); float nasce=uT-u*P; float ok=step(uIni+at,nasce)*step(nasce,uFim);
 float s=position.y; float cp=(viv>.5?.075:.05)*(.5+1.3*u); vec3 p=cam(aS,aM,h,viv,max(u-s*cp,0.)), q=cam(aS,aM,h,viv,max(u-s*cp-.006,0.)), p2=cam(aS,aM,h,viv,max(u-s*cp+.006,0.)); vec3 tg=p2-q; tg=length(tg)>1e-5?normalize(tg):vec3(0.,1.,0.); vec3 v=normalize(p-uCam); vec3 sd=cross(tg,v); sd=length(sd)>1e-3?normalize(sd):vec3(1.,0.,0.);
 float d=length(p-uCam); float w=(viv>.5?.085:.06)*(.6+.8*h.z)*(1.+.5*u); w=clamp(w,d*.0016,d*.0062); float cab=position.z; w*=cab>.5?2.1:mix(1.,.25,s); p+=sd*position.x*w+tg*(cab>.5?(position.y*2.-1.)*w:0.); if(cab>.5){ p=cam(aS,aM,h,viv,u)+sd*position.x*w+cross(v,sd)*(position.y*2.-1.)*w; }
 vP=vec2(position.x,cab>.5?position.y*2.-1.:s); vF=cab; vI=ok*ss(0.,.05,u)*ss(1.,.93,u)*uCorta*ss(1.2,5.,d)*(viv>.5?1.:viv>.25?.85:.55*ss(6.,18.,d)); { vec4 a=projectionMatrix*viewMatrix*vec4(p,1.), g=projectionMatrix*viewMatrix*vec4(uGoku,1.); if(g.w>0.&&a.w>0.&&a.w<g.w+1.5&&uDr>1.){ vec2 e=(a.xy/a.w-g.xy/g.w)*vec2(projectionMatrix[1][1]/projectionMatrix[0][0],1.)*g.w/projectionMatrix[1][1]; vI*=mix(.12,1.,ss(.9,2.2,length(e*vec2(1.,.75)))); } } vCor=viv>.5?mix(vec3(.35,.86,1.),vec3(.6,.97,1.),h.y):viv>.25?mix(vec3(.55,1.,.75),vec3(.4,.9,1.),u):vec3(1.,.95,.8); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); if(vI<.004) gl_Position=vec4(2.,2.,2.,1.); }
