// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Grava as animações das almas divinas (uma por arquivo: madara.js, bills.js...) em animations/*.json, meio tick por chave:
//   NODE_PATH=<pasta com three@0.160.0> node tools/poses/divinas/exportar.js bills     (sem nome: todas as divinas)
// Nome que não está aqui é procurado em ../subalmas (goku, vegeta...).
// Cada arquivo tem as poses aprovadas pelo Stark na prévia (SKILLS) e, se precisar, EXPORTA: as técnicas que viram mais
// de um clipe. "livre" de cada técnica = tick em que ele já pode andar (andar dali em diante corta o resto da pose).
const fs = require('fs'), path = require('path'), T = require('three'), B = require('./rig.js');
const G = 180 / Math.PI, SAI = path.join(__dirname, '../../../src/main/resources/assets/soulsbattlegrounds/animations');
const OSSO = { head: 'Head', body: 'Body', armR: 'Right Arm', armL: 'Left Arm', legR: 'Right Leg', legL: 'Left Leg' };
const PIVO = { head: [0, 0, 0], body: [0, 0, 0], armR: [-5, 2, 0], armL: [5, 2, 0], legR: [-1.9, 12, 0], legL: [1.9, 12, 0] };
// quando(t): o tick da folha mostrado no tick t do arquivo. raiz(t): onde está a entidade na folha, se não for na origem
// (virada 180 graus, de frente pra quem ataca). mira: a cabeça segue a mira. reto: o corpo vira com ela, sem mexer na cabeça.
// segura: a última pose fica parada até este tick (tecla ainda apertada).
// espada: grava também o osso Item, o giro do que está na mão direita, pra lâmina apontar pra onde "bl" e "ed" mandam.
// No quadro da mão (x = direita dele, y = frente, z = pro ombro) a espada parada aponta pra frente, 1.46 graus pra cima (tools/espada/rig.js).
// Arma segurada em outro ângulo: espada: -8 (graus) no lugar de true. Os das armas das SubAlmas estão em ../subalmas/README.md.
const BN = {}, repouso = g => { const a = (g === true ? 1.46 : g) * Math.PI / 180; return BN[g] ||= new T.Matrix4().makeBasis(new T.Vector3(0, Math.cos(a), Math.sin(a)), new T.Vector3(0, -Math.sin(a), Math.cos(a)), new T.Vector3(1, 0, 0)).transpose(); };
function pulso(s, espada) {
  const iv = s.armR.q.clone().invert().multiply(s.blade.q), m = v => { v.applyQuaternion(iv); return new T.Vector3(-v.x, v.z, v.y); };
  const M = new T.Matrix4().makeBasis(m(new T.Vector3(1, 0, 0)), m(new T.Vector3(0, 1, 0)), m(new T.Vector3(0, 0, 1))).multiply(repouso(espada)), e = new T.Euler().setFromRotationMatrix(M, 'ZYX');
  return [e.x * G, e.y * G, e.z * G];
}
// o mesmo giro tem duas escritas: fica a mais perto da chave anterior (na primeira, a mais perto de parado)
function segue(r, a0 = [0, 0, 0]) {
  const perto = v => v.map((x, i) => x - 360 * Math.round((x - a0[i]) / 360)), dist = v => v.reduce((a, x, i) => a + Math.abs(x - a0[i]), 0);
  const a = perto(r), b = perto([r[0] + 180, 180 - r[1], r[2] + 180]); return dist(a) <= dist(b) ? a : b;
}
function grava(nome, chaves, fim, { quando = t => t, raiz, soltar, livre, mira = true, reto, espada, segura, enxuga, pernas } = {}) {
  const ks = B.fill(chaves), canais = {}, ant = {}, MEIA = new T.Quaternion(0, 1, 0, 0);
  const tempos = [], G3 = q => { const e = new T.Euler().setFromQuaternion(q, 'ZYX'); return [e.x * G, e.y * G, e.z * G]; };
  // corte rápido de espada ganha chaves no meio (uma a cada 12 graus do braço ou da lâmina), senão ela entorta entre uma e outra
  const vira = (t, u) => {
    const a = B.solve(ks, quando(t)), b = B.solve(ks, quando(u)), ra = G3(a.armR.q), pa = segue(pulso(a, espada));
    return Math.max(a.blade.q.angleTo(b.blade.q) * G, ...segue(G3(b.armR.q), ra).map((x, i) => Math.abs(x - ra[i])), ...segue(pulso(b, espada), pa).map((x, i) => Math.abs(x - pa[i])));
  };
  for (let t = 0; t <= fim + 1e-6; t += .5) {
    const n = espada && t ? Math.min(8, Math.max(1, Math.ceil(vira(t - .5, t) / 12))) : 1;
    for (let i = n - 1; i >= 0; i--) tempos.push(t - .5 * i / n);
  }
  for (const t of tempos) {
    const s = B.solve(ks, quando(t)), tempo = +(t / 20).toFixed(espada ? 5 : 4);
    for (const n in OSSO) {
      const p = s[n].pos.clone(); let q = s[n].q.clone();
      if (raiz) { p.sub(raiz(quando(t))).applyQuaternion(MEIA); q.premultiply(MEIA); }
      // y pra cima e frente +z (folha) -> y pra baixo e frente -z (modelo do Minecraft)
      const e = new T.Euler().setFromQuaternion(new T.Quaternion(q.x, -q.y, -q.z, q.w), 'ZYX');
      const r = ant[n] = segue([-e.x * G, -e.y * G, e.z * G], ant[n]);
      const m = [p.x, 24 - p.y, -p.z], d = PIVO[n];
      const por = (alvo, v, c) => (canais[n + ':' + alvo] ||= []).push({ timestamp: tempo, target: v.map(x => +x.toFixed(c)), interpolation: 'linear' });
      por('rotation', r, 2); por('position', [-(m[0] - d[0]), -(m[1] - d[1]), m[2] - d[2]], 3);
      if (n[0] === 'a') por('scale', [1, s[n].x, 1], 3);
    }
    if (espada) (canais['item:rotation'] ||= []).push({ timestamp: tempo, target: (ant.item = segue(pulso(s, espada), ant.item)).map(x => +x.toFixed(2)), interpolation: 'linear' });
  }
  for (const k in canais) {
    // braço que nunca estica não precisa do canal; chaves repetidas no meio também saem
    if (k.endsWith('scale') && canais[k].every(c => c.target[1] === 1)) { delete canais[k]; continue; }
    canais[k] = canais[k].filter((c, i, l) => !i || i === l.length - 1 || '' + c.target !== '' + l[i - 1].target || '' + c.target !== '' + l[i + 1].target);
  }
  // enxuga: tira as chaves que a reta entre as vizinhas já dá (o clipe longo de carga fica várias vezes menor)
  if (enxuga) for (const k in canais) {
    const l = canais[k], tol = k.endsWith('rotation') ? .12 : .012, fica = new Set([0, l.length - 1]), p = [[0, l.length - 1]];
    while (p.length) {
      const [a, b] = p.pop(); let pior = tol, i0 = -1;
      for (let i = a + 1; i < b; i++) { const u = (l[i].timestamp - l[a].timestamp) / (l[b].timestamp - l[a].timestamp), e = Math.max(...l[i].target.map((x, j) => Math.abs(x - l[a].target[j] - (l[b].target[j] - l[a].target[j]) * u))); if (e > pior) { pior = e; i0 = i; } }
      if (i0 > 0) { fica.add(i0); p.push([a, i0], [i0, b]); }
    }
    canais[k] = l.filter((_, i) => fica.has(i));
  }
  const o = { length: +((segura || fim) / 20).toFixed(4), ...(soltar != null && { soltar: soltar / 20 }), ...(livre != null && { livre: livre / 20 }), ...(mira && { segueMira: true }), ...(reto && { corpoReto: true }), ...(pernas && { pernasLivres: true }), animations: Object.entries(canais).map(([k, keyframes]) => ({ bone: OSSO[k.split(':')[0]] || 'Item', target: k.split(':')[1], keyframes })) };
  fs.writeFileSync(path.join(SAI, nome + '.json'), JSON.stringify(o)); console.log(nome, fim + ' ticks');
}
const nomes = process.argv.slice(2).length ? process.argv.slice(2) : ['madara', 'bills', 'gojo', 'aizen', 'kokushibo', 'makima', 'sukuna', 'shigaraki', 'luffy', 'saitama'];
for (const n of nomes) {
  const M = require(fs.existsSync(path.join(__dirname, n + '.js')) ? './' + n + '.js' : '../subalmas/' + n + '.js'), feitas = M.EXPORTA ? M.EXPORTA(grava, B, T) || M.SKILLS.map(k => k.id) : [];
  // técnica segurada: depois do "soltar" o corte por andar não vale, então não leva "livre"
  for (const k of M.SKILLS) if (!feitas.includes(k.id)) grava(k.id, k.chaves, k.fim, { soltar: k.solta, livre: k.solta == null ? k.livre : undefined });
}
