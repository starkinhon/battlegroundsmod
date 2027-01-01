// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.IntStream;

// Os blocos de uma arena (souls_arenas/<id>.bin), guardados pelo que muda de uma coluna pra vizinha: cada coluna sobe do chão
// ao topo comparando com as quatro do lado que já foram lidas (oeste, norte e as duas diagonais), e só é escrito onde ela
// deixa de fazer o que elas fazem. O disco é cortado em fatias que se leem ao mesmo tempo, cada uma num núcleo.
public final class ArenaCod {
    // O que tem dentro do arquivo antigo, em vetores: as colunas do centro pra fora e, em cada uma, as pilhas de blocos iguais.
    public static final class Blocks {
        public String[] palette;
        public short[] colX;
        public short[] colZ;
        public int[] runStart;
        public short[] runY;
        public short[] runLen;
        public short[] runBlock;
    }

    static final int MAGIC = 0x41524E31;
    private static final int TABLE = 17, LIMIT = 60;
    // onde cada pergunta fica entre os misturadores
    private static final int CALM = 0, CHANGE = 64, SAME = 64 + 4096, BLOCK = SAME + 64, TOP = BLOCK + 4096, MIXERS = TOP + 1;

    // Uma fatia do disco: as colunas de from a to, na ordem x, z.
    private static final class Slice {
        final int x0, x1;         // de x0 até x1 (sem ele)
        final int lowest, height; // y de baixo, e quantos andares
        final int half, width;
        final int[] n;            // pilhas de cada coluna
        short[] y = new short[1 << 16];
        short[] len = new short[1 << 16];
        short[] block = new short[1 << 16];
        int runs;

        Slice(int x0, int x1, int lowest, int height, int half, int columns) {
            this.x0 = x0;
            this.x1 = x1;
            this.lowest = lowest;
            this.height = height;
            this.half = half;
            width = half * 2 + 1;
            n = new int[columns];
        }

        void add(int from, int size, int b) {
            if (runs == y.length) {
                y = Arrays.copyOf(y, runs * 2);
                len = Arrays.copyOf(len, runs * 2);
                block = Arrays.copyOf(block, runs * 2);
            }
            y[runs] = (short) (from + lowest);
            len[runs] = (short) size;
            block[runs++] = (short) (b - 1);
        }
    }

    // Lê ou grava uma fatia. has: que colunas existem (ver columns).
    private static void slice(Cm cm, Slice s, boolean[] has) {
        int h = s.height, step = h + 2;
        // três linhas de colunas de cada vez (esta, a de trás e a antes dela), com uma coluna de ar em cada ponta
        int row = (s.width + 3) * step;
        short[][] rows = {new short[row], new short[row], new short[row]};
        boolean writing = cm.writing();
        int c = 0, read = 0;
        short[] want = new short[step];
        for (int x = s.x0; x < s.x1; x++) {
            short[] q = rows[2], w = rows[0], ww = rows[1];
            rows[0] = q;
            rows[1] = w;
            rows[2] = ww;
            Arrays.fill(q, (short) 0);
            for (int z = 0, i0 = (x + s.half) * s.width; z < s.width; z++) {
                if (!has[i0 + z]) {
                    continue;
                }
                int at = (z + 2) * step;
                if (writing) {
                    Arrays.fill(want, (short) 0);
                    for (int i = 0; i < s.n[c]; i++, read++) {
                        int from = s.y[read] - s.lowest;
                        Arrays.fill(want, from, from + s.len[read], (short) (s.block[read] + 1));
                    }
                }
                int before = s.runs;
                column(cm, s, q, w, ww, at, step, want, writing);
                if (!writing) {
                    s.n[c] = s.runs - before;
                }
                c++;
            }
        }
    }

    private static void column(Cm cm, Slice s, short[] q, short[] w, short[] ww, int at, int step, short[] want, boolean writing) {
        int h = s.height;
        int an = at - step, as = at + step, ann = at - 2 * step;
        int top = 0;
        if (writing) {
            top = h;
            while (top > 0 && want[top - 1] == 0) {
                top--;
            }
        }
        int b = 0, start = 0, last = 0;
        int wb = 0, nb = 0, nwb = 0, neb = 0; // as vizinhas no andar de baixo
        int y = 0;
        while (y < h) {
            int wy = w[at + y], ny = q[an + y], nwy = w[an + y], ney = w[as + y];
            int change;
            // tudo quieto em volta: vai direto até onde alguma vizinha muda
            if (wy == wb && ny == nb && nwy == nwb && ney == neb) {
                int e = y + 1;
                while (e < h && w[at + e] == wy && q[an + e] == ny && w[an + e] == nwy && w[as + e] == ney) {
                    e++;
                }
                int size = e - y, run = y - start;
                int k = (b == wy ? 1 : 0) | (b == ny ? 2 : 0) | (b == nwy ? 4 : 0) | (b == ney ? 8 : 0);
                int sizes = size < 6 ? size : size < 12 ? 6 : 7, runs = run < 6 ? run : run < 16 ? 6 : 7;
                int breaks = 0;
                if (writing) {
                    for (int i = y; i < e; i++) {
                        if (want[i] != b) {
                            breaks = 1;
                            break;
                        }
                    }
                }
                breaks = cm.bit(breaks, CALM + k, 1 << 28 | k << 8 | sizes << 4 | runs, Cm.hash(2 << 28 | b, k & 3, Math.min(size, 20)), Cm.hash(3 << 28 | b, y, e));
                if (breaks == 0) {
                    fill(q, at + y, at + e, b);
                    y = e;
                    continue;
                }
                change = 0;
                while (true) {
                    if (y == e - 1) {
                        change = 1; // tem que ser aqui
                    } else {
                        run = y - start;
                        change = cm.bit(writing && want[y] != b ? 1 : 0, CALM + 16 + k, Cm.hash(4 << 28 | b, Math.min(run, 40), k & 3), Cm.hash(5 << 28 | b, y),
                                6 << 28 | k << 12 | Math.min(e - y, 15) << 4 | Math.min(run, 15));
                    }
                    if (change != 0) {
                        break;
                    }
                    q[at + y++] = (short) b;
                }
            } else {
                int run = Math.min(y - start, 9);
                int f = (wy != wb ? 1 : 0) | (ny != nb ? 2 : 0) | (nwy != nwb ? 4 : 0) | (ney != neb ? 8 : 0) | (b == wb ? 16 : 0) | (b == nb ? 32 : 0)
                        | (b == wy ? 64 : 0) | (b == ny ? 128 : 0);
                int more = f | (w[at + y + 1] != wy ? 256 : 0) | (q[an + y + 1] != ny ? 512 : 0);
                int all = more | (wy == nwy ? 1024 : 0) | (ny == nwy ? 2048 : 0);
                change = cm.bit(writing && want[y] != b ? 1 : 0, CHANGE + f, 1 << 28 | more << 4 | run, Cm.hash(2 << 28 | b, wy, ny), Cm.hash(3 << 28 | b, run, f & 3),
                        Cm.hash(4 << 28 | b, y, f >> 6), 5 << 28 | all << 2 | (ww[at + y] == wy ? 1 : 0) | (q[ann + y] == ny ? 2 : 0));
            }
            wy = wb = w[at + y];
            ny = nb = q[an + y];
            nwy = nwb = w[an + y];
            ney = neb = w[as + y];
            if (change == 0) {
                q[at + y++] = (short) b;
                continue;
            }
            // o bloco novo: o de alguma vizinha, ou um da lista
            int v = writing ? want[y] : 0, got = -1;
            int first = -1, second = -1;
            if (wy != b) {
                first = wy;
            }
            if (ny != b && ny != first) {
                if (first < 0) {
                    first = ny;
                } else {
                    second = ny;
                }
            }
            if (nwy != b && nwy != first && nwy != second) {
                if (first < 0) {
                    first = nwy;
                } else if (second < 0) {
                    second = nwy;
                }
            }
            if (ney != b && ney != first && ney != second) {
                if (first < 0) {
                    first = ney;
                } else if (second < 0) {
                    second = ney;
                }
            }
            for (int l = 0; l < 2 && got < 0; l++) {
                int k = l == 0 ? first : second;
                if (k < 0) {
                    break;
                }
                int votes = (wy == k ? 1 : 0) | (ny == k ? 2 : 0) | (nwy == k ? 4 : 0) | (ney == k ? 8 : 0);
                int far = (ww[at + y] == k ? 1 : 0) | (q[ann + y] == k ? 2 : 0);
                if (cm.bit(v == k ? 1 : 0, SAME + (votes | l << 4), 6 << 28 | votes << 3 | l << 2 | far, Cm.hash(7 << 28 | k, b), Cm.hash(8 << 28 | k, l == 0 ? 0 : first, b),
                        Cm.hash(9 << 28 | k, y), Cm.hash(10 << 28 | votes, far, second < 0 ? 0 : 1)) != 0) {
                    got = k;
                }
            }
            if (got < 0) {
                int node = 1;
                for (int j = 11; j >= 0; j--) {
                    node = node << 1 | cm.bit(v >> j & 1, BLOCK + node, Cm.hash(11 << 28 | b, node), Cm.hash(12 << 28 | b, node, wy), Cm.hash(13 << 28 | y, node),
                            Cm.hash(14 << 28 | b, node, last), 15 << 28 | node);
                }
                got = node - 4096;
            }
            if (!writing && b != 0) {
                s.add(start, y - start, b);
            }
            last = b;
            b = got;
            start = y;
            q[at + y++] = (short) b;
            // ar: pode ser o fim da coluna
            if (b == 0 && cm.bit(y > top ? 1 : 0, TOP, 16 << 28 | y, Cm.hash(17, wy, ny), Cm.hash(18, last, y)) != 0) {
                return;
            }
        }
        if (!writing && b != 0) {
            s.add(start, h - start, b);
        }
    }

    private static void fill(short[] a, int from, int to, int v) {
        for (int i = from; i < to; i++) {
            a[i] = (short) v;
        }
    }

    private static final int SLICES = 4;

    private static int width(boolean[] has) {
        return (int) Math.round(Math.sqrt(has.length));
    }

    // Que colunas do quadrado existem (um disco, às vezes com a borda recortada).
    private static void columns(Cm cm, boolean[] has) {
        int w = width(has);
        for (int x = 0, i = 0; x < w; x++) {
            int run = 0;
            for (int z = 0; z < w; z++, i++) {
                int near = (z > 0 && has[i - 1] ? 1 : 0) | (x > 0 && has[i - w] ? 2 : 0) | (x > 0 && z > 0 && has[i - w - 1] ? 4 : 0) | (x > 0 && z < w - 1 && has[i - w + 1] ? 8 : 0)
                        | (x > 1 && has[i - 2 * w] ? 16 : 0);
                boolean was = has[i];
                has[i] = cm.bit(was ? 1 : 0, near, 1 << 28 | near, 2 << 28 | near << 10 | Math.min(run, 1023), 3 << 28 | near << 10 | z) != 0;
                run = z > 0 && has[i] == has[i - 1] ? run + 1 : 0;
            }
        }
    }

    // As fatias, com mais ou menos o mesmo tanto de colunas em cada uma.
    private static Slice[] slices(boolean[] has, int lowest, int height) {
        int w = width(has), all = 0;
        int[] row = new int[w];
        for (int i = 0; i < has.length; i++) {
            if (has[i]) {
                row[i / w]++;
                all++;
            }
        }
        Slice[] s = new Slice[SLICES];
        for (int i = 0, x = 0, sum = 0; i < SLICES; i++) {
            int from = x, before = sum;
            while (x < w && (i == SLICES - 1 || sum < (long) all * (i + 1) / SLICES)) {
                sum += row[x++];
            }
            s[i] = new Slice(from - w / 2, x - w / 2, lowest, height, w / 2, sum - before);
        }
        return s;
    }

    // As colunas na ordem do arquivo: do centro pra fora, e na mesma distância por x e depois z. order[i] = qual coluna (na ordem x, z).
    private static int[] order(boolean[] has, short[] xs, short[] zs) {
        int w = width(has), half = w / 2, c = 0;
        int[] from = new int[half * half * 2 + 2];
        for (int i = 0; i < has.length; i++) {
            if (has[i]) {
                int x = i / w - half, z = i % w - half;
                xs[c] = (short) x;
                zs[c++] = (short) z;
                from[x * x + z * z + 1]++;
            }
        }
        for (int i = 1; i < from.length; i++) {
            from[i] += from[i - 1];
        }
        int[] order = new int[c];
        for (int i = 0; i < c; i++) {
            order[from[xs[i] * xs[i] + zs[i] * zs[i]]++] = i;
        }
        return order;
    }

    static Blocks read(byte[] all, int at) {
        ByteBuffer in = ByteBuffer.wrap(all, at, all.length - at);
        Blocks b = new Blocks();
        b.palette = new String[in.getInt()];
        int lowest = in.getInt(), height = in.getInt();
        int w = in.getInt();
        boolean[] has = new boolean[w * w];
        int runs = in.getInt();
        int[] from = new int[SLICES + 1];
        for (int i = 0; i <= SLICES; i++) {
            from[i] = in.getInt() + at;
        }
        Cm head = Cm.reader(all, in.position(), 16, Texto.MIXERS, 255);
        Texto t = new Texto(head);
        columns(head, has);
        for (int i = 0; i < b.palette.length; i++) {
            b.palette[i] = new String(t.line(null), StandardCharsets.UTF_8);
        }
        Slice[] s = slices(has, lowest, height);
        IntStream.range(0, SLICES).parallel().forEach(i -> slice(Cm.reader(all, from[i], TABLE, MIXERS, LIMIT), s[i], has));

        int columns = 0;
        for (Slice q : s) {
            columns += q.n.length;
        }
        short[] xs = new short[columns], zs = new short[columns];
        int[] order = order(has, xs, zs);
        // onde começam as pilhas de cada coluna na sua fatia
        int[] start = new int[columns];
        for (int i = 0, c = 0; i < SLICES; i++) {
            for (int k = 0, r = 0; k < s[i].n.length; k++, c++) {
                start[c] = r;
                r += s[i].n[k];
            }
        }
        b.colX = new short[columns];
        b.colZ = new short[columns];
        b.runStart = new int[columns + 1];
        b.runY = new short[runs];
        b.runLen = new short[runs];
        b.runBlock = new short[runs];
        int r = 0;
        for (int i = 0; i < columns; i++) {
            int c = order[i], k = 0, first = 0;
            while (c - first >= s[k].n.length) {
                first += s[k++].n.length;
            }
            int n = s[k].n[c - first];
            b.colX[i] = xs[c];
            b.colZ[i] = zs[c];
            b.runStart[i] = r;
            System.arraycopy(s[k].y, start[c], b.runY, r, n);
            System.arraycopy(s[k].len, start[c], b.runLen, r, n);
            System.arraycopy(s[k].block, start[c], b.runBlock, r, n);
            r += n;
        }
        b.runStart[columns] = r;
        return b;
    }

    // Grava uma arena (só no build). Null quando ela não tem o jeito esperado; quem chama confere lendo de volta.
    static byte[] write(Blocks b) {
        int columns = b.colX.length, half = 0, lowest = Integer.MAX_VALUE, highest = Integer.MIN_VALUE;
        for (int i = 0; i < columns; i++) {
            half = Math.max(half, Math.max(Math.abs(b.colX[i]), Math.abs(b.colZ[i])));
        }
        int w = half * 2 + 1;
        boolean[] has = new boolean[w * w];
        for (int i = 0; i < columns; i++) {
            int at = (b.colX[i] + half) * w + b.colZ[i] + half;
            if (has[at]) {
                return null;
            }
            has[at] = true;
        }
        int runs = b.runStart[columns];
        for (int i = 0; i < runs; i++) {
            lowest = Math.min(lowest, b.runY[i]);
            highest = Math.max(highest, b.runY[i] + b.runLen[i]);
            if (b.runLen[i] < 1 || b.runBlock[i] < 0 || b.runBlock[i] > 4094) {
                return null;
            }
        }
        if (runs == 0) {
            return null;
        }
        short[] xs = new short[columns], zs = new short[columns];
        int[] order = order(has, xs, zs), back = new int[columns];
        for (int i = 0; i < columns; i++) {
            if (xs[order[i]] != b.colX[i] || zs[order[i]] != b.colZ[i]) {
                return null;
            }
            back[order[i]] = i;
        }
        Slice[] s = slices(has, lowest, highest - lowest);
        for (int i = 0, c = 0; i < SLICES; i++) {
            for (int k = 0; k < s[i].n.length; k++, c++) {
                int a = back[c];
                s[i].n[k] = b.runStart[a + 1] - b.runStart[a];
                for (int r = b.runStart[a]; r < b.runStart[a + 1]; r++) {
                    s[i].add(b.runY[r] - lowest, b.runLen[r], b.runBlock[r] + 1);
                }
            }
        }
        Texto t = new Texto(Cm.writer(16, Texto.MIXERS, 255));
        columns(t.cm, has);
        for (String p : b.palette) {
            t.line(p.getBytes(StandardCharsets.UTF_8));
        }
        byte[] head = t.cm.done();
        byte[][] body = new byte[SLICES][];
        IntStream.range(0, SLICES).parallel().forEach(i -> {
            Cm cm = Cm.writer(TABLE, MIXERS, LIMIT);
            slice(cm, s[i], has);
            body[i] = cm.done();
        });
        int size = 5 * 4 + (SLICES + 1) * 4 + head.length;
        int total = size;
        for (byte[] q : body) {
            total += q.length;
        }
        ByteBuffer out = ByteBuffer.allocate(total);
        out.putInt(b.palette.length).putInt(lowest).putInt(highest - lowest).putInt(w).putInt(runs);
        for (byte[] q : body) {
            out.putInt(size);
            size += q.length;
        }
        out.putInt(size).put(head);
        for (byte[] q : body) {
            out.put(q);
        }
        return out.array();
    }

    // Os vetores a partir dos bytes do arquivo antigo (já fora do gzip), e de volta.
    static Blocks parse(byte[] raw) {
        ByteBuffer in = ByteBuffer.wrap(raw);
        in.getInt();
        Blocks b = new Blocks();
        b.palette = new String[in.getInt()];
        for (int i = 0; i < b.palette.length; i++) {
            byte[] s = new byte[in.getShort() & 0xffff];
            in.get(s);
            b.palette[i] = new String(s, StandardCharsets.UTF_8);
        }
        int columns = in.getInt();
        b.colX = new short[columns];
        b.colZ = new short[columns];
        b.runStart = new int[columns + 1];
        int runs = 0, at = in.position();
        for (int c = 0; c < columns; c++) {
            int n = in.getShort(at + 4);
            runs += n;
            at += 6 + n * 6;
        }
        b.runY = new short[runs];
        b.runLen = new short[runs];
        b.runBlock = new short[runs];
        int r = 0;
        for (int c = 0; c < columns; c++) {
            b.colX[c] = in.getShort();
            b.colZ[c] = in.getShort();
            int n = in.getShort();
            b.runStart[c] = r;
            for (int i = 0; i < n; i++, r++) {
                b.runY[r] = in.getShort();
                b.runLen[r] = in.getShort();
                b.runBlock[r] = in.getShort();
            }
        }
        b.runStart[columns] = r;
        return b;
    }

    static byte[] bytes(Blocks b) {
        int size = 12 + b.colX.length * 6 + b.runY.length * 6;
        byte[][] names = new byte[b.palette.length][];
        for (int i = 0; i < names.length; i++) {
            names[i] = b.palette[i].getBytes(StandardCharsets.UTF_8);
            size += 2 + names[i].length;
        }
        ByteBuffer out = ByteBuffer.allocate(size);
        out.putInt(MAGIC).putInt(names.length);
        for (byte[] n : names) {
            out.putShort((short) n.length).put(n);
        }
        out.putInt(b.colX.length);
        for (int c = 0; c < b.colX.length; c++) {
            out.putShort(b.colX[c]).putShort(b.colZ[c]).putShort((short) (b.runStart[c + 1] - b.runStart[c]));
            for (int r = b.runStart[c]; r < b.runStart[c + 1]; r++) {
                out.putShort(b.runY[r]).putShort(b.runLen[r]).putShort(b.runBlock[r]);
            }
        }
        return out.array();
    }
}
