// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

import java.util.Arrays;

// Um bit de cada vez, cada um custando o quanto ele surpreende: até 5 contextos dão o seu palpite (a chance do bit, aprendida ali),
// um misturador pesa os palpites e um codificador aritmético grava. O mesmo caminho serve pra gravar (no build) e pra ler
// (no jogo), por isso os dois nunca discordam. Só inteiros: dá igual em qualquer máquina.
final class Cm {
    // palpite de 12 bits <-> logaritmo da chance (8 bits de fração)
    private static final short[] STRETCH = new short[4096];
    private static final int MAX = 3071;
    private static final int[] SQUASH = new int[MAX * 2 + 1];
    // 65536 / (n + 1,5): quanto o palpite anda, bem no começo e pouco depois
    private static final int LIMIT = 255;
    private static final int[] RATE = new int[LIMIT + 1];

    static {
        for (int i = 0; i < SQUASH.length; i++) {
            SQUASH[i] = Math.max(32, Math.min(65536 - 32, (int) (65536 / (1 + StrictMath.exp((MAX - i) / 256.0)))));
        }
        int at = 0;
        for (int i = 0; i < 4096; i++) {
            while (at < SQUASH.length - 1 && SQUASH[at] < i * 16 + 8) {
                at++;
            }
            STRETCH[i] = (short) Math.max(-2047, Math.min(2047, at - MAX));
        }
        for (int i = 0; i <= LIMIT; i++) {
            RATE[i] = (int) (65536 / (i + 1.5));
        }
    }

    private final boolean writing;
    private byte[] buf;
    private int at;
    private int low, high = -1, code;

    private final int[] cells; // chance (22 bits) e quantas vezes já foi vista (10 bits)
    private final int shift;
    private final int[] weights;
    private final int limit;

    // tableBits: tamanho da memória dos contextos; mixers: quantos misturadores (cada um com 5 pesos)
    private Cm(boolean writing, byte[] buf, int at, int tableBits, int mixers, int limit) {
        this.writing = writing;
        this.buf = buf;
        this.at = at;
        this.limit = limit;
        cells = new int[1 << tableBits];
        Arrays.fill(cells, 1 << 31);
        shift = 32 - tableBits;
        weights = new int[mixers * 5];
        Arrays.fill(weights, 20000);
        if (!writing) {
            for (int i = 0; i < 4; i++) {
                code = code << 8 | next();
            }
        }
    }

    static Cm writer(int tableBits, int mixers, int limit) {
        return new Cm(true, new byte[1 << 16], 0, tableBits, mixers, limit);
    }

    static Cm reader(byte[] all, int from, int tableBits, int mixers, int limit) {
        return new Cm(false, all, from, tableBits, mixers, limit);
    }

    boolean writing() {
        return writing;
    }

    private int next() {
        return at < buf.length ? buf[at++] & 255 : 0;
    }

    private void put(int b) {
        if (at == buf.length) {
            buf = Arrays.copyOf(buf, at * 2);
        }
        buf[at++] = (byte) b;
    }

    // O que foi gravado.
    byte[] done() {
        put(high >>> 24);
        put(high >>> 16);
        put(high >>> 8);
        put(high);
        return Arrays.copyOf(buf, at);
    }

    static int hash(int a, int b) {
        int h = a * 0x9E3779B1 + b * 0x85EBCA77;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        return h ^ h >>> 13;
    }

    static int hash(int a, int b, int c) {
        return hash(hash(a, b), c);
    }

    // p: chance de ser 1, de 65536. Lendo, bit é ignorado.
    private int coded(int bit, int p) {
        int range = high - low;
        int mid = low + (range >>> 16) * p + ((range & 0xffff) * p >>> 16);
        if (!writing) {
            bit = Integer.compareUnsigned(code, mid) <= 0 ? 1 : 0;
        }
        if (bit != 0) {
            high = mid;
        } else {
            low = mid + 1;
        }
        while (((low ^ high) & 0xff000000) == 0) {
            if (writing) {
                put(high >>> 24);
            } else {
                code = code << 8 | next();
            }
            low <<= 8;
            high = high << 8 | 255;
        }
        return bit;
    }

    // Um bit que não tem como adivinhar.
    int raw(int bit) {
        return coded(bit, 32768);
    }

    private int learn(int v, int bit) {
        int n = v & 1023;
        int p = v >>> 10;
        int d = ((bit << 22) - bit - p >> 7) * RATE[n] >> 9;
        return p + d << 10 | (n < limit ? n + 1 : n);
    }

    // Um contexto só, sem misturar.
    int bit(int bit, int a) {
        int i = a * 0x9E3779B1 >>> shift;
        int v = cells[i];
        bit = coded(bit, Math.max(32, Math.min(65536 - 32, v >>> 16)));
        cells[i] = learn(v, bit);
        return bit;
    }

    int bit(int bit, int mixer, int a, int b, int c) {
        int ia = a * 0x9E3779B1 >>> shift, ib = b * 0x9E3779B1 >>> shift, ic = c * 0x9E3779B1 >>> shift;
        int va = cells[ia], vb = cells[ib], vc = cells[ic];
        int sa = STRETCH[va >>> 20], sb = STRETCH[vb >>> 20], sc = STRETCH[vc >>> 20];
        int m = mixer * 5;
        int[] w = weights;
        int dot = (int) ((long) sa * w[m] + (long) sb * w[m + 1] + (long) sc * w[m + 2] >> 16);
        int p = SQUASH[Math.max(-MAX, Math.min(MAX, dot)) + MAX];
        bit = coded(bit, p);
        int err = (bit << 16) - p;
        w[m] += sa * err + 8192 >> 14;
        w[m + 1] += sb * err + 8192 >> 14;
        w[m + 2] += sc * err + 8192 >> 14;
        // um de cada vez: dois contextos podem cair na mesma casa
        cells[ia] = learn(cells[ia], bit);
        cells[ib] = learn(cells[ib], bit);
        cells[ic] = learn(cells[ic], bit);
        return bit;
    }

    int bit(int bit, int mixer, int a, int b, int c, int d, int e) {
        int ia = a * 0x9E3779B1 >>> shift, ib = b * 0x9E3779B1 >>> shift, ic = c * 0x9E3779B1 >>> shift, id = d * 0x9E3779B1 >>> shift,
                ie = e * 0x9E3779B1 >>> shift;
        int[] t = cells;
        int sa = STRETCH[t[ia] >>> 20], sb = STRETCH[t[ib] >>> 20], sc = STRETCH[t[ic] >>> 20], sd = STRETCH[t[id] >>> 20], se = STRETCH[t[ie] >>> 20];
        int m = mixer * 5;
        int[] w = weights;
        int dot = (int) ((long) sa * w[m] + (long) sb * w[m + 1] + (long) sc * w[m + 2] + (long) sd * w[m + 3] + (long) se * w[m + 4] >> 16);
        int p = SQUASH[Math.max(-MAX, Math.min(MAX, dot)) + MAX];
        bit = coded(bit, p);
        int err = (bit << 16) - p;
        w[m] += sa * err + 8192 >> 14;
        w[m + 1] += sb * err + 8192 >> 14;
        w[m + 2] += sc * err + 8192 >> 14;
        w[m + 3] += sd * err + 8192 >> 14;
        w[m + 4] += se * err + 8192 >> 14;
        t[ia] = learn(t[ia], bit);
        t[ib] = learn(t[ib], bit);
        t[ic] = learn(t[ic], bit);
        t[id] = learn(t[id], bit);
        t[ie] = learn(t[ie], bit);
        return bit;
    }
}
