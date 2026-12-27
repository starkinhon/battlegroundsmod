// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Acha pé que escorrega, braço dentro do corpo e giro brusco nas poses de uma alma: node tools/poses/divinas/conferir.js bills
// Nome que não está nesta pasta é procurado em ../subalmas.
const B=require('./rig.js'),N=process.argv[2],{SKILLS}=require(require('fs').existsSync(__dirname+'/'+N+'.js')?'./'+N+'.js':'../subalmas/'+N+'.js');
const A=(a,b)=>2*Math.acos(Math.min(1,Math.abs(a.q.dot(b.q))))*57.3;
for(const k of SKILLS){const ks=B.fill(k.chaves);let pv=null;const w={};const add=(m,t)=>(w[m]||=[]).push(t);let pico=0;
 for(let i=1;i<ks.length;i++)if(ks[i].t<=ks[i-1].t)console.log('ORDEM',k.id,ks[i].t);
 for(let t=0;t<=k.fim;t+=.5){const s=B.solve(ks,t);
  for(const n of['legR','legL'])if(s[n].gap>4.2)add(n+' folga',t);
  const iR=s.body.q.clone().invert();
  for(const n of['armR','armL'])for(const q of[3,5,7,9]){const p=s[n].pos.clone().lerp(s[n].hand,q/10).sub(s.body.pos).applyQuaternion(iR);if(Math.abs(p.x)<3&&p.y<0&&p.y>-12&&Math.abs(p.z)<2.6){add(n+' no tronco',t);break;}
   const h=s[n].pos.clone().lerp(s[n].hand,q/10).sub(s.head.pos).applyQuaternion(s.head.q.clone().invert());if(Math.abs(h.x)<4.6&&h.y>.5&&h.y<8&&Math.abs(h.z)<4.6){add(n+' na cabeca',t);break;}}
  if(pv){for(const n of['armR','armL'])pico=Math.max(pico,A(pv[n],s[n])*2);for(const n of['body','head','armR','armL','legR','legL'])if(A(pv[n],s[n])>75)add(n+' giro',t);
   for(const[q,n]of[['r','legR'],['l','legL']])if(s[n].foot.y<.05&&pv[n].foot.y<.05&&s[n].foot.distanceTo(pv[n].foot)>.6)add(n+' escorrega '+s[n].foot.distanceTo(pv[n].foot).toFixed(1),t);}
  pv=s;}
 console.log(k.id,'pico',pico.toFixed(0)+'gr/tick',Object.entries(w).map(([n,l])=>n+' '+l.length+'x '+l[0]+'..'+l[l.length-1]).join(' | '));}
