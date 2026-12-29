#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The air the Blue pulls: loose threads that run past the target and funnel into the palm.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 aA; in vec4 aB; uniform vec3 uDe,uPa; uniform float uK,uQt,uSolta; out vec2 vP; out float vA,vS;
vec3 cam_(float u){ float z=mix(uDe.z+3.,uPa.z,u); float fu=pot(1.-u,.55); float r=(.35+2.6*aA.y)*fu*(1.+uSolta*3.*aB.y); float a=aA.x*6.2832+u*(1.6+2.*aA.z)*(aB.x>.5?1.:-1.); vec3 c=mix(vec3(uDe.x,uDe.y+.9,z),vec3(uPa.xy,z),u*u); return c+vec3(cos(a)*r,max(sin(a)*r*.8,-c.y+.12),0.); }
void main(){ float v=position.x; float ph=uK*(.55+.6*aB.z)+aA.w, s=fract(ph), L=.2+.22*aB.w; float u=clamp(s*(1.+L)-L*(1.-v),0.,1.); vec3 p=cam_(u), q=cam_(u+.01); vec3 tg=normalize(q-p+vec3(0.,0.,-1e-4)), vi=normalize(uCam-p), W=normalize(cross(tg,vi)+1e-5); float w=(.022+.07*aB.y)*sin(3.1416*v)*smoothstep(.6,2.4,distance(uCam,p)); w=max(w,distance(uCam,p)*.0011*sin(3.1416*v)); vP=vec2(v,position.y); vS=aA.x*31.; vA=uQt*smoothstep(0.,.12,s)*smoothstep(1.,.88,u)*step(aB.w*.98,uQt); gl_Position=projectionMatrix*viewMatrix*vec4(p+W*w*position.y,1.); }
