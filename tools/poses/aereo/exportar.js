// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Grava os clipes do combate aéreo (poses.js, os mesmos da prévia aprovada em 31/12/2026) em animations/ar.*.json:
//   NODE_PATH=<pasta com three@0.160.0> node tools/poses/aereo/exportar.js
// O punho ou o pé é mirado no corpo do outro na hora do contato, com os dois na distância que o servidor usa
// (combat/AirDuel.Move: rode com "medidas" no fim pra ver os números e copie pra lá se as poses mudarem).
const fs = require('fs'), path = require('path'), T = require('three'), L = require('./luta.js'), P = require('./poses.js');
const S = .9375 / 16, D = Math.PI / 180, G = 180 / Math.PI, V = (x = 0, y = 0, z = 0) => new T.Vector3(x, y, z), lim = (x, a, b) => Math.max(a, Math.min(b, x)), sm = u => { u = lim(u, 0, 1); return u * u * (3 - 2 * u); };
const SAI = path.join(__dirname, '../../../src/main/resources/assets/soulsbattlegrounds/animations');
const OSSO = { head: 'Head', body: 'Body', armR: 'Right Arm', armL: 'Left Arm', legR: 'Right Leg', legL: 'Left Leg' };
const PIVO = { head: [0, 0, 0], body: [0, 0, 0], armR: [-5, 2, 0], armL: [5, 2, 0], legR: [-1.9, 12, 0], legL: [1.9, 12, 0] };
// de onde o golpe chega, a partir do alvo: [frente do atacante, pra cima]
const LADO = { gancho: [1, -.35], agarra: [1, .12], martelo: [.75, 1.15] };
const MEMB = { mr: ['armR', 'ra', 10, 'xr', 're'], ml: ['armL', 'la', 10, 'xl', 'le'], cr: ['legR', 'kr', 12, 'yr'], cl: ['legL', 'kl', 12, 'yl'] };
const chave = p => { const a = { t: 0, ease: 'linear', p: [0, 0], ar: 1, wr: [0, 0, 0], wl: [0, 0, 0], ...p }; return [a, { ...a, t: 1 }]; }, resolve = p => L.solve(chave(p), .5, null);

// ---------- a mira ----------
function mirar(nome, dist) {
  const c = P.CLIPES[nome], [fr, su] = LADO[nome] || [1, 0], rel = V(0, su, -fr).normalize(), pitch = Math.asin(lim(rel.y, -1, 1)) * .7 * G;
  const p = { ...P.pose(nome, c.bate) }; p.gi += pitch; const sa = resolve(p), so = resolve(P.pose('guarda_ar', 0)), MEIA = new T.Quaternion(0, 1, 0, 0), C = V(0, 12, 0);
  // quem apanha fica em pé, virado pra quem bate; tudo em px, com o quadril de quem bate em (0,12,0)
  const o = rel.clone().multiplyScalar(-dist / S).add(C), paraO = w => w.clone().sub(o).applyQuaternion(MEIA).add(C), doO = l => l.clone().sub(C).applyQuaternion(MEIA).add(o), mira = {}; let falta = 0;
  for (const m of c.m === 'mm' ? ['mr', 'ml'] : [c.m]) { const [osso, campo, comp, est, rec] = MEMB[m], de = m[0] === 'm' ? sa[osso].sh : sa[osso].hip, alvo = doO(L.ponto(so, c.alvo, paraO(de))), d = alvo.clone().sub(de); falta = d.length() - comp * p[est];
    if (m[0] === 'm') { const l = d.clone().applyQuaternion(sa.Y.clone().invert()).normalize(); mira[campo] = [-Math.atan2(l.x, l.z) * G, Math.asin(lim(l.y, -1, 1)) * G]; mira[rec] = 0; } else mira[campo] = alvo.clone().sub(sa.H).applyQuaternion(sa.Q.clone().invert()).toArray(); }
  return { mira, falta, pitch };
}
const DIST = {}; for (const n in P.CLIPES) { if (!P.CLIPES[n].m) continue; let ok = 9, md = 1; for (let m = 3; m > .55; m -= .02) { const f = mirar(n, m).falta; if (Math.abs(f) < ok) { ok = Math.abs(f); md = m; } if (f <= .2) break; } DIST[n] = md; }

// ---------- os clipes ----------
const mix = (a, b, u) => Array.isArray(a) ? a.map((x, i) => x + (b[i] - x) * u) : a + (b - a) * u;
function posa(nome, t) {
  const c = P.CLIPES[nome], p = { ...P.pose(nome, t) }; if (!c.m) return p; const r = mirar(nome, DIST[nome]);
  const w = t < c.bate ? sm((t - c.bate + .06) / .06) : t < c.solta ? 1 : 1 - sm((t - c.solta) / (c.fim - c.solta)); for (const k in r.mira) p[k] = mix(p[k], r.mira[k], w);
  p.gi += r.pitch * (t < c.bate ? sm(t / c.bate) : t < c.solta ? 1 : 1 - sm((t - c.solta) / (c.fim - c.solta))); return p;
}
// quando(t): o tempo do clipe mostrado no tempo t; raiz(t): giro a mais do corpo inteiro em volta do quadril e o lugar dele (px)
function grava(nome, fim, pose, { raiz } = {}) {
  const canais = {}, ant = {};
  for (let i = 0; i <= Math.round(fim * 40); i++) {
    const t = i / 40, s = resolve(pose(t)), R = raiz ? raiz(t) : null, C = V(0, 12, 0);
    for (const n in OSSO) {
      const p = s[n].pos.clone(), q = s[n].q.clone(); if (R) { p.sub(C).applyQuaternion(R.q).add(C).add(R.p || V()); q.premultiply(R.q); }
      const e = new T.Euler().setFromQuaternion(new T.Quaternion(q.x, -q.y, -q.z, q.w), 'ZYX'); let r = [-e.x * G, -e.y * G, e.z * G];
      const a0 = ant[n] || [0, 0, 0], perto = v => v.map((x, j) => x - 360 * Math.round((x - a0[j]) / 360)), dist = v => v.reduce((a, x, j) => a + Math.abs(x - a0[j]), 0);
      const c1 = perto(r), c2 = perto([r[0] + 180, 180 - r[1], r[2] + 180]); r = dist(c1) <= dist(c2) ? c1 : c2; ant[n] = r;
      const m = [p.x, 24 - p.y, -p.z], d = PIVO[n], por = (alvo, v, c) => (canais[n + ':' + alvo] ||= []).push({ timestamp: +t.toFixed(4), target: v.map(x => +x.toFixed(c)), interpolation: 'linear' });
      por('rotation', r, 2); por('position', [-(m[0] - d[0]), -(m[1] - d[1]), m[2] - d[2]], 3); por('scale', [1, s[n].x || 1, 1], 3);
    }
  }
  for (const k in canais) { if (k.endsWith('scale') && canais[k].every(c => c.target.every(x => x === 1))) { delete canais[k]; continue; } canais[k] = canais[k].filter((c, i, l) => !i || i === l.length - 1 || '' + c.target !== '' + l[i - 1].target || '' + c.target !== '' + l[i + 1].target); }
  fs.writeFileSync(path.join(SAI, 'ar.' + nome + '.json'), JSON.stringify({ length: +fim.toFixed(4), corpoReto: true, animations: Object.entries(canais).map(([k, keyframes]) => ({ bone: OSSO[k.split(':')[0]], target: k.split(':')[1], keyframes })) }));
  return fim;
}
const feito = [];
for (const n of ['arrancada', 'jab', 'direto', 'corpo', 'giratorio', 'chutao', 'gancho', 'martelo', 'agarra', 'empurra', 'lanca', 'lancado', 'dor_e', 'dor_d', 'dor_b', 'voa', 'sobe', 'desce', 'caido', 'recupera']) feito.push([n, grava(n, P.CLIPES[n].fim, t => posa(n, t))]);
// o braço puxado antes do golpe do rival (dá pra ver e aparar): chega na pose armada e segura
for (const n of ['jab', 'direto', 'chutao', 'gancho', 'martelo', 'agarra']) feito.push([n + '_aviso', grava(n + '_aviso', .7, t => posa(n, P.CLIPES[n].bate * .5 * sm(t / .16)))]);
// o giro do agarrão: a mesma conta de combat/AirDuel.spin (acelera de 2 a 15 rad/s, 26 rad/s por segundo), nos dois corpos
const giro = t => { const a = Math.min(t, .5); return 2 * a + 13 * a * a + 15 * Math.max(0, t - .5); }, GIRA = 2;
const seguraQ = t => new T.Quaternion().setFromAxisAngle(V(0, 1, 0), giro(t));
feito.push(['gira', grava('gira', GIRA, t => posa('gira', t % 1), { raiz: t => ({ q: seguraQ(t) }) })]);
// quem está preso: pés nas mãos de quem segura, corpo pra fora; o eixo do clipe é o de quem segura (os dois viram pro mesmo lado)
const maos = (() => { const s = resolve(posa('gira', 0)); return s.armR.hand.clone().add(s.armL.hand).multiplyScalar(.5).sub(V(0, 12, 0)); })(), fora = V(0, .12, 1).normalize(), quadril = maos.clone().addScaledVector(fora, 10.2);
const deitado = (() => { const x = fora.clone().cross(V(0, 1, 0)).normalize(), z = x.clone().cross(fora); return new T.Quaternion().setFromRotationMatrix(new T.Matrix4().makeBasis(x, fora, z)); })();
feito.push(['preso', grava('preso', GIRA, t => posa('preso', t % 1), { raiz: t => ({ q: seguraQ(t).multiply(deitado) }) })]);
console.log(feito.map(([n, f]) => n + ' ' + f).join(', '));
if (process.argv.includes('medidas')) { for (const n in DIST) console.log(n, 'dist', DIST[n].toFixed(2), 'falta', mirar(n, DIST[n]).falta.toFixed(2), 'bate', P.CLIPES[n].bate, 'solta', P.CLIPES[n].solta, 'fim', P.CLIPES[n].fim); console.log('preso: quadril a', (quadril.z * S).toFixed(3), 'na frente e', (quadril.y * S).toFixed(3), 'acima'); }
