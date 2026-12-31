#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Little flames round the feet, slivers going up, licks torn off the comet (from forja/auras-novas by mod/extrair-auras.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in float iA; uniform float uK,uTam,uEst,uG,uVoo,uForca; uniform vec3 uPe,uEixo2; out float vy,vL,vP; out vec3 vN,vV; float s1(float a){ return fract(sin(a*91.73+4.1)*4375.5); }
void main(){ float c=uK*(uVoo>.5?2.2+s1(iA)*1.6:1.5+s1(iA)*1.3)+iA*17., n=floor(c), w=c-n, k=iA*57.+n*3.17; vL=w; vy=position.y; float an=(iA+.035*s1(k))*6.2831853*29., viva=ss(0.,.22,w)*(1.-ss(.45,1.,w)), gordo=pot(1.-vy,1.25)*(1.+.22*gn(vec3(position.xz*1.6,vy*2.2-uK*5.+k))); vec3 e=uEixo2, X=normalize(cross(abs(e.y)>.9?vec3(1.,0.,0.):vec3(0.,1.,0.),e)), Z=cross(e,X); float L=max(length(position.xz),1e-4), fr=1.; vec2 b=position.xz/L, d=vec2(cos(an),sin(an)), p; float al;
 if(uVoo>.5){ float hh=(.5+1.5*pot(s1(k+2.),1.5))*viva*uForca, l=(.028+.05*s1(k+3.))*(.4+.6*viva), r=mix(.62,1.12,s1(k+1.))*(1.-.35*w); p=b*l*gordo+d*r; al=-.9+w*w*3.4+vy*hh; }
 else if(uVoo<-.5){ float hh=(.12+.22*s1(k+2.))*viva*uTam, l=(.018+.022*s1(k+3.))*uTam*viva, r=mix(.62,1.05,s1(k+1.))*uTam; p=b*l*gordo+d*r+vec2(-d.y,d.x)*.12*sin(w*5.+k); al=(.25+w*(1.1+1.2*s1(k+5.)))*uTam+vy*hh; vec2 cv=normalize((uCam-uPe).xz+1e-3); fr=1.-ss(.45,.8,dot(cv,d)); }
 else { float hh=(.14+.34*pot(s1(k+2.),1.6))*viva*(1.+uEst)*ss(0.,.4,uG), l=(.07+.075*s1(k+3.))*(.5+.5*viva), r=mix(.34,.98,pot(s1(k+1.),.8))*uTam*.8*(1.+.6*uEst); p=b*l*gordo+d*r*(1.-.16*w)+vec2(-d.y,d.x)*.09*vy*vy*sin(uK*9.+k)-d*.10*vy*vy; al=-.02+vy*hh; }
 vec3 P=uPe+X*p.x+Z*p.y+e*al; vN=normalize(X*b.x+Z*b.y+e*.35); vV=uCam-P; vP=fr*ss(1.2,2.8,length(vV)); gl_Position=projectionMatrix*viewMatrix*vec4(P,1.); }
