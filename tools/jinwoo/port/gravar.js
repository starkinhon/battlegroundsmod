// node gravar.js <lista.js> <saida> [filtro]   lista.js: module.exports = [{nome, cena, ato, de, ate, ...}]
// JIN = pasta da previa montada (com lib/ do three), padrao /root/jin3
const { chromium } = require('playwright'); const fs = require('fs'), path = require('path'); const D = process.env.JIN || '/root/jin3';
(async () => {
  const lista = require(path.resolve(process.argv[2])), out = path.resolve(process.argv[3]), so = process.argv[4] ? new RegExp(process.argv[4]) : null; fs.mkdirSync(out, { recursive: true });
  const b = await chromium.launch({ args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] }), p = await b.newPage({ viewport: { width: 64, height: 48 } });
  p.on('pageerror', e => console.log('ERR', e.message));
  await p.route('**/*', r => { const u = r.request().url(); if (u.endsWith('jinwoo-kit.html')) return r.fulfill({ contentType: 'text/html', body: fs.readFileSync(D + '/jinwoo-kit.html', 'utf8').replace(/\bconst (?=(crater|fissures|carve|wisp|tremor|spawnDust|spawnDeb|hitstop|shake|lampBoom|impactFrame|launch|aimHouse|luta|blood)\b)/g, 'let ') }); const m = u.match(/three@0\.128\.0\/(.*)$/); if (m) return r.fulfill({ body: fs.readFileSync(D + '/lib/package/' + m[1]), contentType: 'text/javascript' }); return r.abort(); });
  await p.goto('file://' + D + '/jinwoo-kit.html#still'); await p.waitForFunction(() => window.__fx, null, { timeout: 90000 });
  await p.evaluate(s => __fx.ev(s), fs.readFileSync(__dirname + '/gravador.js', 'utf8'));
  if (process.env.CATALOGO) fs.writeFileSync(out + '/_nomes.json', await p.evaluate(() => JSON.stringify(__fx.ev('JWG').catalogo())));
  for (const j of lista) { if (so && !so.test(j.nome)) continue; const t = Date.now(); let r; try { r = await p.evaluate(o => JSON.stringify(__fx.ev('JWG').grava(o)), j); } catch (e) { console.log('FALHOU', j.nome, e.message.slice(0, 300)); continue; } fs.writeFileSync(out + '/' + j.nome + '.json', r); const q = JSON.parse(r); let k = 0; q.tr.forEach(x => { x.c.forEach(c => { k += c[1].t ? c[1].t.length : 1; }); for (const d in x.dyn) x.dyn[d].forEach(c => { k += c.t ? c.t.length : 1; }); }); console.log(j.nome, 'quadros', q.quadros, 'trilhas', q.tr.length, 'numeros', k, 'eventos', q.ev.length, (Date.now() - t) + 'ms'); }
  if (process.env.MALHAS !== '0') { fs.writeFileSync(out + '/_malhas.json', await p.evaluate(() => JSON.stringify({ g: __fx.ev('JWG').malhas(), m: __fx.ev('JWG').mats, t: __fx.ev('JWG').texs }))); }
  await b.close();
})();
