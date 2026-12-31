// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Records an approved Gauntlet cutscene (the web page) for the game: every mesh, shader and, 60 times a second, where each thing is and what each
// shader is told. client/cena/Filme.java plays the recording back. node exporta.js <site> <page id or -> <out.bin>
const { chromium } = require('playwright'), http = require('http'), fs = require('fs'), path = require('path'), zlib = require('zlib');
const [, , base, id, out] = process.argv, TI = { '.html': 'text/html', '.js': 'text/javascript', '.png': 'image/png', '.json': 'application/json' };
// what the page keeps to itself and the recording needs
const troca = (f, s) => {
  s = s.replace('// de longe pra perto, só as vivas\n  o.anda = t =>', 'o.__L = L; o.anda = t =>').replace('// de longe pra perto, só as vivas\n  poeira.anda = t =>', 'poeira.__L = L; poeira.anda = t =>');
  s = s.replace(/bota = \(m, i, x, y, z, a, b, s\) => \{/, m => m + ' { const B = m.__B || (m.__B = new Float32Array(m.count * 9)); B.set(Array.isArray(s) ? [x, y, z, a, b, ...s] : [x, y, z, a, b, s, s, s], i * 9); }');
  s = s.replace('b.m = m; b.g.scale.setScalar(S);', 'b.m = m; b.g.__N = typeof n === "string" ? n : tex.__n; b.g.scale.setScalar(S);').replace("t.needsUpdate = true; return t; }\nconst novoBoneco", "t.needsUpdate = true; t.__n = n; return t; }\nconst novoBoneco");
  s = s.replace('if (k !== sujo)', 'if (k !== sujo || window.__suja)').replace('if (an !== sujo)', 'if (an !== sujo || window.__suja)');
  s = s.replace('const FALAS =', 'const FALAS = window.falas =').replace("const L = [['canto_1'", "const L = window.sons = [['canto_1'");
  return s; };
(async () => {
  const srv = http.createServer((q, r) => { let u = decodeURI(q.url.split('?')[0]); if (u === '/') u = '/index.html'; try { let d = fs.readFileSync(path.join(base, u)); r.setHeader('content-type', TI[path.extname(u)] || 'application/octet-stream'); if (/\.js$/.test(u)) d = troca(u, d.toString()); r.end(d); } catch (_) { r.statusCode = 404; r.end(); } }).listen(0);
  const b = await chromium.launch({ args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] }), p = await b.newPage({ viewport: { width: 960, height: 430 } });
  p.on('pageerror', e => console.log('ERRO', e.message, (e.stack || '').slice(0, 400))); p.on('console', m => { if (/^\[g\]/.test(m.text())) console.log(m.text()); });
  await p.route('**/three.min.js', r => r.fulfill({ path: __dirname + '/../t/three.min.js', contentType: 'text/javascript' })); await p.route('**/fonts.g*/**', r => r.abort());
  await p.addInitScript(`window.SEM_LACO=true;window.AMOSTRAS=0;window.PR=1;window.SOMBRA=64`);
  await p.goto(`http://localhost:${srv.address().port}/#${id === '-' ? '' : id}`); await p.addStyleTag({ content: '#palco{height:180px!important;flex:none!important}' });
  await p.waitForFunction("window.pronta||/não abriu/.test(document.querySelector('#espera').textContent)", null, { timeout: 200000 });
  if (!await p.evaluate('window.pronta')) { console.log('nao abriu', await p.textContent('#espera')); process.exit(1); }
  await p.addScriptTag({ path: __dirname + '/grava.js' });
  const r = await p.evaluate(() => window.grava()); const partes = []; for (let i = 0; i < r.n; i++) partes.push(Buffer.from(await p.evaluate(i => window.pedaco(i), i), 'base64'));
  await b.close(); srv.close(); const h = Buffer.from(r.json), n = Buffer.alloc(8); n.writeUInt32LE(0x31414353, 0); n.writeUInt32LE(h.length, 4); const cru = Buffer.concat([n, h, ...partes]);
  fs.writeFileSync(out, zlib.gzipSync(cru, { level: 9 })); console.log(id, 'json', h.length, 'cru', cru.length, 'gz', fs.statSync(out).size, r.nota); })();
