#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The rubble that piles up round the Blue, lit by it.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 aA; in vec4 aB; in vec3 aD; uniform vec4 uO; uniform vec3 uNo; uniform float uK,uJu,uEx,uChao,uLo; out vec3 vW; out vec4 vD;
float h(float a){ return fract(sin(a*91.7+3.1)*4317.3); }
vec3 gira(vec3 v, vec3 k, float a){ return v*cos(a)+cross(k,v)*sin(a)+k*dot(k,v)*(1.-cos(a)); }
void main(){ float R=uO.w, solto=step(.76,aB.x), s=0., d, an; vec3 N=normalize(uNo+(aB.yzw-.5)*.9);
 float g=smoothstep(aA.z*.68,aA.z*.68+.32,uJu), alvo=R*mix(.9,1.24,aA.x);
 if(solto<.5){ float e=g*g*(3.-2.*g); d=mix(R*(1.2+(1.8+2.6*aA.w)*uLo),alvo,pot(e,.7)); an=uK*(.55+.5*aA.y)+(1.-e)*3.6; s=smoothstep(0.,.18,g); }
 else { float ph=fract(uK*(.34+.3*aA.y)+aA.x), e=pot(ph,1.7); d=mix(R*(1.2+(2.+2.2*aA.w)*uLo),R*.8,e); an=uK*.5+e*3.4+aA.y*6.; s=smoothstep(0.,.15,ph)*smoothstep(1.,.93,ph)*smoothstep(.15,.6,uJu); }
 vec3 c=gira(aD,N,an)*d*(1.+.05*sin(uK*(5.+4.*aB.z)+aA.w*20.)); if(solto>.5) c.y*=.75; vec3 w=uO.xyz+c;
 if(uEx>=0.){ vec3 v=normalize(aD+vec3(0.,.25,0.))*R*(4.+7.*aA.w); float q=uEx; w=uO.xyz+gira(aD,N,an)*alvo*.6+v*(1.-exp(-q*2.4))/2.4-vec3(0.,9.*q*q,0.); w.y=max(w.y,uChao+.05); s=step(solto,.5)*smoothstep(1.7,.9,q); }
 float vi=position.x, si=position.y, ce=position.z, a=(vi+.55*h(vi+aA.x*50.))*1.0472; s*=smoothstep(1.2,2.8,distance(uCam,w)); float L=R*mix(.11,.4,pot(aB.y,2.1))*s*mix(1.,.6,solto); vec3 p=vec3(cos(a),sin(a)*(.5+.5*aB.z),0.)*(.62+.5*h(vi*3.+aA.w*70.))*ce; p.z=si*(.1+.16*aB.w); p.xy*=1.-.12*step(0.,si);
 vec3 k=normalize(vec3(h(aA.x*7.),h(aA.y*9.),h(aA.z*5.))-.5+1e-3); p=gira(p,k,aA.w*20.+uK*(.5+1.6*aB.w)*(solto>.5||g<1.||uEx>=0.?2.2:.55)); vW=w+p*L; vD=vec4(aA.y,aB.z,d/R,L); gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
