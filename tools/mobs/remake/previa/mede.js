// Mede a prévia com o painel escondido: roda cada luta quadro a quadro e espera a placa terminar.
// pack = { arquivo: texto } com os .js e o index.html do site montado; three = texto do three.min.js. Resultado em window.RES:
// [mob, alfa, ms médio, ms só de CPU, ms no 1% pior, pior ms, quadros acima de 16,7 ms, pior ms na entrada].
window.mede = async (pack, three, tipos, N) => {
  const X = window.RES = { ok: 0, lutas: [] };
  try {
    document.documentElement.innerHTML = pack['index.html'].replace(/<script[\s\S]*?<\/script>/g, '').replace(/^[\s\S]*?<html[^>]*>/, '');
    window.PARADO = 1; window.PACK = pack;
    const poe = t => { const s = document.createElement('script'); s.textContent = t; document.head.append(s); };
    poe(three);
    for (const m of pack['index.html'].matchAll(/<script src="([a-z_0-9]+\.js)"/g)) {
      let t = pack[m[1]];
      if (m[1] == 'pagina.js') t = t.replace("s.src = 'm-' + n + '.js'", "s.src = URL.createObjectURL(new Blob([PACK['m-' + n + '.js']], { type: 'text/javascript' }))");
      poe(t);
    }

    const dorme = ms => new Promise(r => setTimeout(r, ms));
    for (let i = 0; i < 100 && !window.PG; i++) await dorme(100);
    const gl = document.getElementById('c').getContext('webgl2'), px = new Uint8Array(4);
    const T = tipos || [...new Set([...Object.keys(LUTAS)])];
    X.total = T.length * 2; X.tela = innerWidth + 'x' + innerHeight;
    for (const t of T) for (const a of [0, 1]) {
      try { await PG.ir(t, 'assistir', a); } catch (e) { (X.pulou = X.pulou || []).push(t); break; } // mob sem bioma
      const v = [], c = []; let fim = 0;
      for (let i = 0; i < N; i++) {
        const t0 = performance.now(); PG.quadro(1 / 60); const t1 = performance.now();
        gl.readPixels(0, 0, 1, 1, gl.RGBA, gl.UNSIGNED_BYTE, px); const t2 = performance.now();
        v.push(t2 - t0); c.push(t1 - t0);
        if (i % 60 == 59) await dorme(0);
      }
      const med = z => z.reduce((p, q) => p + q, 0) / z.length, w = v.slice(5), o = [...w].sort((p, q) => p - q);
      X.lutas.push([t, a, +med(w).toFixed(2), +med(c.slice(5)).toFixed(2), +o[Math.floor(o.length * .99)].toFixed(2), +o[o.length - 1].toFixed(1), w.filter(q => q > 16.7).length, +Math.max(...v.slice(0, 5)).toFixed(1)]);
    }
    X.ok = 1;
  } catch (e) { X.erro = '' + (e.stack || e); }
};
