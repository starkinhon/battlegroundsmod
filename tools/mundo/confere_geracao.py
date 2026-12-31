"""The mod's land (world/SoulsLand.java) against the preview's (geracao.py), column by column.
1. runServer -Pgera=terra in a world of the type soulsbattlegrounds:souls  2. python3 tools/mundo/confere_geracao.py <server>/soulsdev_terra.txt"""
import sys
import numpy as np
import geracao
t = open(sys.argv[1]).read().split('\n'); n = int(t[0]); a = np.array([l.split() for l in t[1:] if l and l[0] != '#'], float)
bs, hs, i = [], [], np.argsort(np.floor(a[:, 0] / 1500) * 1000 + a[:, 1] / 100); a = a[i]
for q in range(0, len(a), 400): b, h, W = geracao.mundo_(a[q:q + 400, 0].reshape(-1, 1), a[q:q + 400, 1].reshape(-1, 1), n); bs.append(b.ravel()); hs.append(h.ravel())
b, h = np.concatenate(bs), np.concatenate(hs); d = np.abs(h - a[:, 3]); print('world', n, 'columns', len(a), 'other biome', int((b != a[:, 2]).sum()), 'height off by over .001:', int((d > 1e-3).sum()), 'worst', d.max())
for k in range(23):
    m = (b == k) & (d > 1e-3)
    if m.any(): print(geracao.BIOMAS[k], int(m.sum()), 'of', int((b == k).sum()), a[m][:2].tolist(), h[m][:2])
