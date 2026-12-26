// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Escreve poses.json (as poses com nome) pro Blender desenhar a folha.
const B=require('./rig.js'),C=require('./combo.js'),fs=require('fs');const ks=B.fill(C.NANAMI),ka=B.fill(C.ALVO);
const P=['head','body','armR','armL','legR','legL','blade'],g=(s,l)=>Object.fromEntries(l.map(n=>[n,[...s[n].pos.toArray(),...s[n].q.toArray()]]));
fs.writeFileSync('poses.json',JSON.stringify(ks.filter(k=>k.nome).map(k=>{const s=B.solve(ks,k.t);return{t:k.t,hit:C.HITS.some(h=>h.t===k.t),nome:k.nome,z:s.H.z,y:s.H.y,n:g(s,P),a:g(B.solve(ka,k.t+(C.HITS.some(h=>h.t===k.t)?.8:0)),P.slice(0,6))}})));
