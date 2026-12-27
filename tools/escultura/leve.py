"""arquivo leve da malha (ESC2), lido por client/fx/EscMesh.java
Cada triângulo entra pela aresta de um que já foi lido, então quase nunca é preciso escrever índice, e o vértice novo é só a diferença pro lugar esperado.
gzip( 'ESC2', float passo, ossos {utf nome, int pai, 3f}, int n, peças {utf nome, int mat, a, b, 3f centro, int nv, nt}, int nf, fitas {int tamanho}, fitas )
fitas: 0 ops, 1 índices por extenso (int), 2-4 posição (zigue-zague, 255 = vem na 5), 5 posição por extenso (int), 6-8 normal, 9-13 luz fina quina linha peso
ops por aresta aberta: 0 nada do outro lado, 1 vértice novo, 2 fecha com quem sai de b, 3 fecha com quem chega em a, 4 índice por extenso; ops de semente: 5 (3 vértices, cada um 1 novo ou 4 extenso)"""
import struct, gzip
import numpy as np
PASSO, PN, PC = .001, 2, 2   # grade da posição (unidades do modelo), da normal e das máscaras
def codifica(p, n, c, t, F):
    """p, n, c inteiros na grade; t (nt, 3); acrescenta nas fitas F"""
    p, n, c, T = p.tolist(), n.tolist(), c.tolist(), t.tolist(); nt = len(T); E = {}
    for i, (x, y, z) in enumerate(T):
        for e in ((x, y), (y, z), (z, x)): E.setdefault(e, []).append(i)
    feito = bytearray(nt); novo = {}; sai = {}; chega = {}; aberta = {}; ops = F[0]
    def pos(v, pr):
        for k in range(3):
            d = p[v][k] - pr[k]; z = d * 2 if d >= 0 else -d * 2 - 1
            if z < 255: F[2 + k].append(z)
            else: F[2 + k].append(255); F[5].extend(struct.pack('>i', d))
    def poe(v, pr, a, b):
        novo[v] = len(novo); pos(v, pr)
        for L, o, m in ((n, 6, 3), (c, 9, 5)):
            for k in range(m): F[o + k].append((L[v][k] - (0 if a is None else (L[a][k] + L[b][k]) >> 1)) & 255)
    def tri(x, y, z, pilha):   # fecha as arestas que já estavam abertas e abre as outras
        for a, b, o in ((x, y, z), (y, z, x), (z, x, y)):
            if aberta.pop((a, b), None) is not None: continue
            aberta[(b, a)] = o; sai[b] = a; chega[a] = b; pilha.append((b, a))
    s = 0
    while True:
        while s < nt and feito[s]: s += 1
        if s == nt: break
        feito[s] = 1; x, y, z = T[s]; ops.append(5); u = None
        for v in (x, y, z):
            if v in novo: ops.append(4); F[1].extend(struct.pack('>i', novo[v]))
            else: ops.append(1); poe(v, (0, 0, 0) if u is None else p[u], u, u)
            u = v
        pilha = []; tri(x, y, z, pilha)
        while pilha:
            e = pilha.pop(); o = aberta.pop(e, None)
            if o is None: continue
            a, b = e; q = next((i for i in E.get(e, ()) if not feito[i]), -1)
            if q < 0: ops.append(0); continue
            feito[q] = 1; g = T[q]; k = g.index(a); v = g[(k + 2) % 3] if g[(k + 1) % 3] == b else g[(k + 1) % 3]; A, B, O = p[a], p[b], p[o]
            if v not in novo: ops.append(1); poe(v, [A[i] + B[i] - O[i] for i in range(3)], a, b)
            elif sai.get(b) == v: ops.append(2)
            elif chega.get(a) == v: ops.append(3)
            else: ops.append(4); F[1].extend(struct.pack('>i', novo[v]))
            aberta[e] = o; tri(a, b, v, pilha)
def grava(caminho, ossos, pecas):
    """ossos [(nome, pai, 3f)]; peças [(nome, mat, a, b, v com campos p n c, t plano)]"""
    w = bytearray(b'ESC2'); i4 = lambda x: w.extend(struct.pack('>i', x)); st = lambda s: w.extend(struct.pack('>H', len(s.encode())) + s.encode()); w.extend(struct.pack('>f', PASSO)); i4(len(ossos)); F = [bytearray() for _ in range(14)]
    for nome, pai, c in ossos: st(nome); i4(pai); w.extend(struct.pack('>3f', *c))
    i4(len(pecas))
    for nome, m, x, y, v, t in pecas:
        t = np.asarray(t, np.int64).reshape(-1, 3); t = t[(t[:, 0] != t[:, 1]) & (t[:, 1] != t[:, 2]) & (t[:, 0] != t[:, 2])]
        P = np.round(v['p'].astype(float) / PASSO).astype(int); N = np.round(v['n'] / PN).astype(int); C = np.round(v['c'][:, :5] / PC + .001).astype(int)
        st(nome); i4(m); i4(x); i4(y); w.extend(struct.pack('>3f', *v['p'].mean(0))); i4(len(np.unique(t))); i4(len(t)); codifica(P, N, C, t, F)
    i4(len(F)); [i4(len(f)) for f in F]; [w.extend(f) for f in F]; open(caminho, 'wb').write(gzip.compress(bytes(w), 9, mtime=0))
if __name__ == '__main__':   # python3 leve.py esc_<nome>.bin saida.bin: converte um ESC1
    import sys
    b = gzip.decompress(open(sys.argv[1], 'rb').read()); o = 4
    def I():
        global o; o += 4; return struct.unpack_from('>i', b, o - 4)[0]
    def S():
        global o; n = struct.unpack_from('>H', b, o)[0]; o += 2 + n; return b[o - n:o].decode()
    def F3():
        global o; o += 12; return struct.unpack_from('>3f', b, o - 12)
    D = np.dtype([('p', '>f4', 3), ('n', 'i1', 3), ('c', 'u1', 6)]); ossos = [(S(), I(), F3()) for _ in range(I())]; L = []
    for _ in range(I()):
        n, m, x, y, _c = S(), I(), I(), I(), F3(); nv = I(); a = np.frombuffer(b, D, nv, o); o += nv * D.itemsize; ni = I(); L.append((n, m, x, y, a, np.frombuffer(b, '>i4', ni, o))); o += ni * 4
    grava(sys.argv[2], ossos, L)
