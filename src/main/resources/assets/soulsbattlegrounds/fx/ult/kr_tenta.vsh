#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The thick ki of the Kakusan Koha: one body for each ray, a drop for a head (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
void eixos(vec3 d,out vec3 x,out vec3 y){ x=normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); y=cross(d,x); }
in vec4 aA,aB,aC,iD,iP; uniform float uK,uCas; vec3 cur(float s){ float r=1.-s; return aA.xyz*r*r+aC.xyz*2.*r*s+aB.xyz*s*s; }
out vec3 vN,vW; out float vU; flat out vec2 vI; void main(){ float q=uK-aA.w, s0=iD.x*31.; vN=vW=vec3(0.); vU=0.; vI=vec2(0.); if(q<=0.||q>=iP.x){ gl_Position=vec4(2.,2.,2.,1.); return; } float L=length(aB.xyz-aA.xyz)*1.12, h=clamp(q/aB.w,0.,1.); h=h*(.75+.25*h); float ca=max(0.,q-aB.w), te=max(h-iD.y,ss(iD.z,iD.z+.30,q)*1.02); te=min(te,h); float u=position.x, f=position.y; float uu=pot(u,1.7); float s=mix(h,te,uu); float w=aC.w, db=(h-s)*L, Rb=w*iD.w*min(1.,q/.05)*ss(.10,.0,ca), cb=Rb*1.05;
 float bo=Rb*sqrt(max(1.-pot((db-cb)/max(cb,.001),2.),0.))*step(db,2.*cb); float pe=w*(.50+.55*exp(-s*L*.8)*iP.y)*ss(0.,.10,db/max(w,.001))*pot(max(1.-uu,0.),iP.y>.5&&te<.01?.12:.65); float col=pe*(1.+.5*exp(-pot((db-cb*1.6)/max(cb,.01),2.))); float r=max(bo,col*step(cb*.6,db)); r*=1.+.16*gn(vec3(s*L*.9-uK*3.,s0,0.))+.10*gn(vec3(cos(f)*1.2,sin(f)*1.2+s0,s*L*1.5-uK*5.));
 r+=uCas*w*(.95+.65*ss(3.*cb,0.,db))*pot(max(1.-uu,0.),.6)*ss(1.,.8,q/iP.x)*step(.002,r); vec3 p=cur(s), d=normalize(cur(min(s+.01,1.01))-cur(s-.01)),x,y; eixos(d,x,y); vec3 n=x*cos(f)+y*sin(f); float fr=clamp((cb-db)/max(cb,.001),-1.,1.); p+=n*r+d*uCas*w*.5*max(fr,0.)*step(u,.02); vN=normalize(n+d*fr*1.2*step(db,2.*cb)); vW=p; vU=db; vI=vec2(w,s0); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
