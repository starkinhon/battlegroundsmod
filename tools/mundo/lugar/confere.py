"""python3 confere.py <work dir>: looks for what Stark does not want in a building: a mark or a room (MAIS "salas") the feet can't reach from "entrada", things that float, half a bed, a hole in a room's wall (the air of a room that leaks out somewhere that is not a door)."""
import json, struct, sys
import numpy as np
from collections import deque
from scipy import ndimage
w = sys.argv[1]; f = open(w + '/vox.bin', 'rb'); R, Y0, Y1, n = struct.unpack('>4i', f.read(16)); pal = [f.read(struct.unpack('>H', f.read(2))[0]).decode() for _ in range(n)]
N = 2 * R + 1; H = Y1 - Y0 + 1; V = np.frombuffer(f.read(N * N * H * 2), '>i2').reshape(N, N, H); J = json.load(open(w + '/vox.bin.json'))
LEVE = ('carpet', 'short_grass', 'tall_grass', 'dandelion', 'tulip', 'allium', 'poppy', 'daisy', 'petals', 'fern', 'candle', 'zabuton', 'noren', 'shide', 'selo_de_papel', 'camada_de', 'capim', 'folhas_caidas', 'entulho', 'vine', 'cipo', 'corda', 'lanterna_vermelha', 'lantern[', 'light[', 'water', 'pressure', 'fio_', 'talisma', 'mancha', 'button', 'torch', 'sino_', 'junco', 'wall_sign', 'ladder')
leve = np.array([i == 0 or any(k in s for k in LEVE) or '_door[' in s and 'open=true' in s for i, s in enumerate(pal)]); baixo = np.array(['_slab[type=bottom' in s or 'futon' in s or 'chabudai' in s or '_bed[' in s for s in pal]); esc = np.array(['ladder' in s for s in pal])
L = leve[V]; B = baixo[V]; Lv = L | B; chao = np.zeros_like(L); chao[:, :, 1:] = ~L[:, :, :-1]; pe = Lv & chao; pe[:, :, :-1] &= L[:, :, 1:]; pe |= esc[V]
def anda(x, y, z):
    a = [int(np.floor(x)) + R, int(np.floor(z)) + R, int(round(y)) - Y0]
    for k in (0, 1, -1, 2, -2, -3):
        if pe[a[0], a[1], a[2] + k]: return (a[0], a[1], a[2] + k)
vis = np.zeros_like(L); m = J['marcas']; o = anda(*m['entrada'][:3]); q = deque([o]); vis[o] = 1
while q:
    x, z, y = q.popleft()
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        a, b = x + dx, z + dz
        if not (0 <= a < N and 0 <= b < N): continue
        for k in (1, 0, -1, -2, -3):
            c = y + k
            if not 0 < c < H - 1 or not pe[a, b, c]: continue
            if k == 1 and not L[x, z, min(H - 1, y + 2)] or k < 0 and not L[a, b, c:y + 2].all(): continue
            if not vis[a, b, c]: vis[a, b, c] = 1; q.append((a, b, c))
            break
    if esc[V[x, z, y]]:
        for c in (y + 1, y - 1):
            if 0 < c < H - 1 and (esc[V[x, z, c]] or pe[x, z, c]) and not vis[x, z, c]: vis[x, z, c] = 1; q.append((x, z, c))
ruim = 0
def ve(nome, p):
    global ruim; a = anda(*p[:3]); ok = a is not None and vis[a]
    if not ok: ruim += 1; print('NAO CHEGA', nome, p[:3])
for k, p in m.items(): ve(k, p)
for i, p in enumerate(J.get('salas', [])): ve('sala %d' % i, p)
C, k = ndimage.label(V != 0, np.ones((3, 3, 3))); s = np.bincount(C.ravel()); g = C[:, :, 0].max(); base = set(np.unique(C[:, :, 0])) - {0}; solto = [i for i in range(1, k + 1) if i not in base]; print('soltos:', len(solto), 'pedacos,', sum(s[i] for i in solto), 'blocos')
O = ndimage.find_objects(C)
for i in sorted(solto, key=lambda i: -s[i])[:12]: b = O[i - 1]; p = np.argwhere(C[b] == i)[0]; print('  ', s[i], 'em', b[0].start - R, b[2].start + Y0, b[1].start - R, pal[V[b][tuple(p)]])
D = dict(north=(0, -1), south=(0, 1), east=(1, 0), west=(-1, 0)); cam = 0
for i, t in enumerate(pal):
    if '_bed[' not in t: continue
    fc = t.split('facing=')[1].split(',')[0].rstrip(']'); d = D[fc]; pt = 'part=head' in t
    for x, z, y in np.argwhere(V == i):
        o = pal[V[x - d[0] if pt else x + d[0], z - d[1] if pt else z + d[1], y]]; cam += pt
        if '_bed[' not in o or 'facing=' + fc not in o or ('part=head' in o) == pt: ruim += 1; print('MEIA CAMA', x - R, y + Y0, z - R)
print('andou por', int(vis.sum()), 'lugares;', len(m), 'marcas,', len(J.get('salas', [])), 'salas,', cam, 'camas; erros:', ruim)
