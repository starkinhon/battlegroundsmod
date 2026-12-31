// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

import java.util.Arrays;

// Abre um LZMA (o do .7z e do .lzma) direto no vetor de saída, que serve de dicionário. Quem grava é o org.tukaani:xz, no build.
final class Lzma {
    private final byte[] in;
    private int at;
    private int range = -1, code;

    private Lzma(byte[] in, int at) {
        this.in = in;
        this.at = at + 1; // o primeiro byte é sempre zero
        for (int i = 0; i < 4; i++) {
            code = code << 8 | next();
        }
    }

    private int next() {
        return at < in.length ? in[at++] & 255 : 0;
    }

    private int bit(short[] p, int i) {
        int v = p[i], bound = (range >>> 11) * v, bit;
        if (Integer.compareUnsigned(code, bound) < 0) {
            range = bound;
            p[i] = (short) (v + (2048 - v >> 5));
            bit = 0;
        } else {
            range -= bound;
            code -= bound;
            p[i] = (short) (v - (v >> 5));
            bit = 1;
        }
        if ((range & 0xff000000) == 0) {
            range <<= 8;
            code = code << 8 | next();
        }
        return bit;
    }

    private int tree(short[] p, int from, int bits) {
        int m = 1;
        for (int i = 0; i < bits; i++) {
            m = m << 1 | bit(p, from + m);
        }
        return m - (1 << bits);
    }

    // do bit de baixo pro de cima
    private int back(short[] p, int from, int bits) {
        int m = 1, r = 0;
        for (int i = 0; i < bits; i++) {
            int b = bit(p, from + m);
            m = m << 1 | b;
            r |= b << i;
        }
        return r;
    }

    private int direct(int bits) {
        int r = 0;
        for (int i = 0; i < bits; i++) {
            range >>>= 1;
            int b = Integer.compareUnsigned(code, range) >= 0 ? 1 : 0;
            code -= range & -b;
            r = r << 1 | b;
            if ((range & 0xff000000) == 0) {
                range <<= 8;
                code = code << 8 | next();
            }
        }
        return r;
    }

    private static short[] half(int n) {
        short[] p = new short[n];
        Arrays.fill(p, (short) 1024);
        return p;
    }

    // Tamanho de uma repetição: até 9, até 17, ou até 273.
    private int length(short[] p, int pos) {
        return bit(p, 0) == 0 ? 2 + tree(p, 2 + (pos << 3), 3) : bit(p, 1) == 0 ? 10 + tree(p, 130 + (pos << 3), 3) : 18 + tree(p, 258, 8);
    }

    static byte[] read(byte[] in, int at, int props, int size) {
        return new Lzma(in, at).run(props, size);
    }

    private byte[] run(int props, int size) {
        int lc = props % 9, lp = props / 9 % 5, pos = (1 << props / 45) - 1, lit = (1 << lp) - 1;
        short[] literal = half(0x300 << lc + lp), match = half(12 << 4), rep = half(12), rep0 = half(12), rep1 = half(12), rep2 = half(12), rep0Long = half(12 << 4);
        short[] slots = half(4 << 6), far = half(128), align = half(16), len = half(258 + 256), repLen = half(258 + 256);
        byte[] out = new byte[size];
        int state = 0, r0 = 0, r1 = 0, r2 = 0, r3 = 0, o = 0;
        while (o < size) {
            int ps = o & pos;
            if (bit(match, (state << 4) + ps) == 0) {
                int from = 0x300 * (((o & lit) << lc) + ((o == 0 ? 0 : out[o - 1] & 255) >> 8 - lc)), m = 1;
                if (state >= 7) {
                    int b = out[o - r0 - 1] & 255;
                    do {
                        int k = b >> 7 & 1;
                        b <<= 1;
                        int v = bit(literal, from + (1 + k << 8) + m);
                        m = m << 1 | v;
                        if (k != v) {
                            break;
                        }
                    } while (m < 256);
                }
                while (m < 256) {
                    m = m << 1 | bit(literal, from + m);
                }
                out[o++] = (byte) m;
                state = state < 4 ? 0 : state < 10 ? state - 3 : state - 6;
                continue;
            }
            int n;
            if (bit(rep, state) != 0) {
                if (bit(rep0, state) == 0) {
                    if (bit(rep0Long, (state << 4) + ps) == 0) {
                        state = state < 7 ? 9 : 11;
                        out[o] = out[o - r0 - 1];
                        o++;
                        continue;
                    }
                } else {
                    int d;
                    if (bit(rep1, state) == 0) {
                        d = r1;
                    } else {
                        if (bit(rep2, state) == 0) {
                            d = r2;
                        } else {
                            d = r3;
                            r3 = r2;
                        }
                        r2 = r1;
                    }
                    r1 = r0;
                    r0 = d;
                }
                n = length(repLen, ps);
                state = state < 7 ? 8 : 11;
            } else {
                r3 = r2;
                r2 = r1;
                r1 = r0;
                n = length(len, ps);
                state = state < 7 ? 7 : 10;
                int slot = tree(slots, Math.min(n - 2, 3) << 6, 6);
                r0 = slot;
                if (slot >= 4) {
                    int bits = (slot >> 1) - 1;
                    r0 = (2 | slot & 1) << bits;
                    r0 += slot < 14 ? back(far, r0 - slot, bits) : (direct(bits - 4) << 4) + back(align, 0, 4);
                }
            }
            int from = o - r0 - 1;
            if (from < 0) {
                throw new IllegalStateException("LZMA");
            }
            n = Math.min(n, size - o);
            if (r0 + 1 >= n) {
                System.arraycopy(out, from, out, o, n);
                o += n;
            } else {
                for (int e = o + n; o < e; ) {
                    out[o++] = out[from++];
                }
            }
        }
        return out;
    }
}
