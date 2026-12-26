// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Confere cada meio tick: pé que apoia escorregando, perna solta do quadril, lâmina ou braço dentro do corpo, giro brusco.
const B=require('./rig.js'),C=require('./combo.js');const ks=B.fill(C.NANAMI);let pv=null;let mg=0,ml=0;const slip={r:0,l:0};
const A=(a,b)=>2*Math.acos(Math.min(1,Math.abs(a.q.dot(b.q))))*57.3;
for(let t=0;t<=C.FIM;t+=.5){const s=B.solve(ks,t);const w=[];
 for(const n of['legR','legL']){if(s[n].gap>4.2)w.push(n+' folga '+s[n].gap.toFixed(1));}
 if(s.tip.y<-.5||s.base.y<0)w.push('lamina no chao '+s.tip.y.toFixed(1));
 for(const n of['armR','armL'])if(s[n].hand.y<0)w.push(n+' chao');
 // lamina dentro do tronco/cabeca
 const iR=s.body.q.clone().invert();for(let k=0;k<=8;k++){const p=s.blade.pos.clone().lerp(s.tip,k/8).sub(s.body.pos).applyQuaternion(iR);if(Math.abs(p.x)<4&&p.y<0&&p.y>-12&&Math.abs(p.z)<2){w.push('lamina no tronco');break;}const h=s.blade.pos.clone().lerp(s.tip,k/8).sub(s.head.pos).applyQuaternion(s.head.q.clone().invert());if(Math.abs(h.x)<4&&h.y>0&&h.y<8&&Math.abs(h.z)<4){w.push('lamina na cabeca');break;}}
 for(const n of['armR','armL'])for(const k of[5,7,9]){const p=s[n].pos.clone().lerp(s[n].hand,k/10).sub(s.body.pos).applyQuaternion(iR);if(Math.abs(p.x)<3&&p.y<0&&p.y>-12&&Math.abs(p.z)<1.2){w.push(n+' no tronco');break;}}
 if(pv)for(const n of['body','head','armR','armL','legR','legL','blade']){const a=A(pv[n],s[n]);if(a>75)w.push(n+' '+a.toFixed(0)+'gr/meio tick');}
 if(pv){for(const k of['r','l']){const n=k==='r'?'legR':'legL';if(s[n].foot.y<.05&&pv[n].foot.y<.05){const d=s[n].foot.distanceTo(pv[n].foot);if(d>.5)w.push(n+' escorrega '+d.toFixed(1));slip[k]=Math.max(slip[k],d);}}}
 if(w.length)console.log(t,w.join('; '));pv=s;}
console.log('escorrega',slip);
