#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Threads of wind round the Blue while it charges, almost see-through.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 aA; in vec4 aB; uniform vec4 uO,uF; uniform vec3 uCo,uDi,uFi; uniform float uK,uSo,uQt,uModo,uAlcF,uTamF; out vec2 vP; out vec4 vD; out float vR,vT;
float h(float a){ return fract(sin(a*91.7+3.1)*4317.3); }
vec3 em(float u, float c){ float a=aA.x*6.283+h(c+aA.y*17.)*2.2, z=h(c*1.7+aA.z*9.), z2=h(c*2.3+aA.y*5.); vec3 X=normalize(cross(uDi,vec3(.02,1.,.03))), Y=cross(X,uDi); float R=uO.w, th=.35+1.15*z;
 if(uModo>.5){ float z3=h(c*3.1+aA.w*7.)*2.-1.; vec3 N=normalize(vec3((z*2.-1.)*1.1,.75,(z2*2.-1.)*1.1)*(z3<0.?-1.:1.)); X=normalize(cross(N,vec3(.13,.2,1.))); Y=cross(N,X); float w=a+(4.6+2.6*aB.y)*u+uK*.5, r=R*(.8+uAlcF*(.45+.75*aB.z)*pot(max(sin(3.1416*u),0.),.75)*(1.+.12*sin(u*7.+a*2.-uK*1.4))); return uO.xyz+(X*cos(w)+Y*sin(w))*r+N*R*.22*sin(u*(3.+3.*aB.x)+a)*uAlcF*u*(1.-u)*4.; }
 float k=smoothstep(0.,.5,u), w=a+(1.6+2.4*aB.y)*u+.2*sin(u*(3.+3.*aB.z)+a*2.+uK*1.3); vec3 P1=2.*uCo-.5*(uO.xyz+uFi), ce=mix(mix(uO.xyz,P1,u),mix(P1,uFi,u),u);
 float r=mix(R*sin(th),uAlcF*(.55+.75*z2),k)*(1.+.14*sin(u*(4.+3.*aB.x)-uK*1.7+a))*(1.+.55*smoothstep(.55,1.,u)*aB.z); return ce-uDi*R*cos(th)*(1.-k)+(X*cos(w)+Y*sin(w)*1.08)*r; }
vec3 lug(float u, float c){ vec3 p=em(clamp(u,0.,1.),c); if(uSo>0.){ float e=1.-exp(-uSo*(5.+4.*aB.w)), v=clamp(u,0.,1.); vec3 r=p-uCo; r-=uDi*dot(r,uDi); p-=uDi*e*(.5+1.7*aB.z)*(.3+v); p+=normalize(r+1e-4)*e*.9*(.3+v); } return p; }
void main(){ float v=position.x, per=uF.x*(.75+.6*aB.w), ph=(uK-aA.w*uF.y)/per, c=max(floor(ph),0.), s=ph-c, L=uF.z*(.4+.95*aA.z*aA.z); float vivo=step(0.,ph)*step(aB.w*.999,uQt); float u=s*(1.+L)-L*(1.-v); vP=vec2(v,position.y); vD=vec4(aA.x*37.+c*3.7,aB.x,u,L); vR=clamp((uSo-uF.w)/(.3+.25*aA.z),0.,1.);
 vec3 p=lug(u,c), t=lug(u+.012,c)-lug(u-.012,c); float tl=length(t); t=tl>1e-6?t/tl:vec3(1.,0.,0.); vec3 vi=normalize(uCam-p), f=cross(t,vi); float bic=mix(.1,1.,smoothstep(.12,.7,length(f))); vec3 b=normalize(cross(t,vec3(sin(aA.y*6.+u*4.),.4,cos(aA.y*6.+u*5.)))); float sb=dot(b,f); vec3 W=normalize(b+f*1.1*sb/(abs(sb)+.12));
 float ponta=pot(clamp(v,0.,1.),.8)*sqrt(max(1.-pot(clamp(v,0.,1.),7.),0.))*1.15, gor=.4+.6*(.5+.5*sin(v*(6.+5.*aB.y)+aA.x*20.-uK*2.))*(.6+.4*sin(v*13.+aA.y*9.)); float la=uTamF*(.45+1.1*aA.z*aA.z)*ponta*gor*bic*vivo*smoothstep(0.,.03,u)*smoothstep(1.,.97,u)*smoothstep(0.,.06,u); la*=smoothstep(.5,2.,distance(uCam,p)); if(la>0.) la=max(la,distance(uCam,p)*.0011*min(ponta*1.6,1.)*smoothstep(0.,.04,u)*smoothstep(1.,.96,u)*(1.-vR));
 vec3 cv=p-uCam; float dc=length(cv); cv/=dc; vec3 oc=uO.xyz-uCam; float ao=dot(oc,cv), pe=length(oc-cv*ao); vT=1.-(1.-smoothstep(uO.w*.75,uO.w*1.25,pe))*smoothstep(-uO.w*.3,uO.w*.3,dc-ao);
 gl_Position=projectionMatrix*viewMatrix*vec4(p+W*position.y*la,1.); }
