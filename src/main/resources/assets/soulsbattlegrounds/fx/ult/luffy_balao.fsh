#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam;
uniform sampler3D uN3; uniform float uT,uNoite,uEscuro;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uAtlas; uniform float uMu; in vec3 vN,vW,vO; in float vA; out vec4 o; void main(){ vec3 n=normalize(vN), q=normalize(vO); float fr=step(0.,q.z); float x=asin(clamp(q.x,-1.,1.))/3.14159+.5, y=asin(clamp(q.y,-1.,1.))/3.14159+.5; float cx=fr>.5?x:1.-x; vec2 px=vec2((fr>.5?20.:32.)+clamp(cx*8.,.02,7.98),20.+clamp((1.-y)*12.,.02,11.98)); vec2 p2=vec2((fr>.5?20.:32.)+clamp(cx*8.,.02,7.98),36.+clamp((1.-y)*12.,.02,11.98)); vec4 t=texture(uAtlas,vec2(px.x/64.,px.y/64.)), t2=texture(uAtlas,vec2(p2.x/64.,p2.y/64.)); vec3 c=mix(t.rgb,t2.rgb,step(.5,t2.a)); c*=(.80+.22*n.y)*mix(vec3(1.),vec3(.25,.27,.40),uNoite); vec3 L=normalize(vec3(-.4,.85,-.3)), vi=normalize(uCam-vW); float br=pot(max(dot(n,normalize(L+vi)),0.),46.); c+=vec3(1.,.95,.85)*ss(.35,.6,br)*.32*(1.-.75*uNoite); c*=1.-.28*clamp(vA*1.1,0.,1.); o=vec4(c,1.); }
