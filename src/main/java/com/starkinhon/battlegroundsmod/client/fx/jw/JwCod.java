// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.nio.charset.StandardCharsets;

import com.starkinhon.battlegroundsmod.pacote.Simbolos;

// Reads the packed files of the shadows, written by tools/jinwoo/port/leve.js: an adaptive arithmetic coder. Numbers of the
// same kind share a lane, and each lane learns as it goes how big its numbers usually are. No GL and no game classes.
final class JwCod {
    private final byte[] b;
    private int p;
    private long range = 0xffffffffL, code;
    // a lane and its context: two chances for each step, a quick learner and a slow one
    private final int[][] lanes = new int[260 * 16][];
    // how many bits the last number had
    int bits;
    // the clips as the build packs them (pacote): the same numbers in the same order, in another coder
    private Simbolos packed;

    JwCod(byte[] b, int from) {
        this.b = b;
        p = from;
        for (int i = 0; i < 4; i++) {
            code = code << 8 | next();
        }
    }

    // One clip's bytes, as tools/jinwoo/port/leve.js writes it (its first four say which file it is) or as the build packs it.
    static JwCod clip(byte[] all) {
        Simbolos s = Simbolos.reader(all);
        if (s == null && java.nio.ByteBuffer.wrap(all).getInt() != 0x4a574333) {
            throw new IllegalStateException("not a clip");
        }
        JwCod d = new JwCod(all, 4);
        d.packed = s;
        return d;
    }

    // how many bytes are still to be read
    int left() {
        return b.length - p;
    }

    private int next() {
        return p < b.length ? b[p++] & 255 : 0;
    }

    private int bit(int[] f, int i) {
        int q = f[i], s = f[i + 256];
        long m = (range >>> 12) * Math.min(4064, Math.max(32, q + s >>> 5));
        int v;
        if (code < m) {
            range = m;
            f[i] = q + (65535 - q >> 4);
            f[i + 256] = s + (65535 - s >> 7);
            v = 0;
        } else {
            code -= m;
            range -= m;
            f[i] = q - (q >> 4);
            f[i + 256] = s - (s >> 7);
            v = 1;
        }
        while (range < 1 << 24) {
            range <<= 8;
            code = code << 8 | next();
        }
        return v;
    }

    private int raw(int n) {
        int r = 0;
        for (int i = 0; i < n; i++) {
            range >>>= 1;
            if (code >= range) {
                code -= range;
                r = r << 1 | 1;
            } else {
                r <<= 1;
            }
            while (range < 1 << 24) {
                range <<= 8;
                code = code << 8 | next();
            }
        }
        return r;
    }

    // a number from zero up: how many bits it has, the two after the first one, and the rest as it is
    int u(int lane, int context) {
        if (packed != null) {
            int v = packed.next(lane, context, 0);
            bits = 32 - Integer.numberOfLeadingZeros(v);
            return v;
        }
        int at = lane * 16 + context;
        int[] f = lanes[at];
        if (f == null) {
            f = lanes[at] = new int[512];
            java.util.Arrays.fill(f, 32768);
        }
        int n = 1;
        for (int i = 0; i < 6; i++) {
            n = n << 1 | bit(f, n);
        }
        bits = n -= 64;
        if (n < 2) {
            return n;
        }
        int r = 1, q = Math.min(2, n - 1);
        for (int i = 0; i < q; i++) {
            r = r << 1 | bit(f, 64 + n * 4 + r);
        }
        int rest = n - 1 - q;
        return rest == 0 ? r : r << rest | raw(rest);
    }

    int u(int lane) {
        return u(lane, 0);
    }

    // a number of either sign
    int z(int lane, int context) {
        int v = u(lane, context);
        return v >>> 1 ^ -(v & 1);
    }

    float f() {
        if (packed != null) {
            return Float.intBitsToFloat(packed.raw(0));
        }
        int hi = raw(16);
        return Float.intBitsToFloat(hi << 16 | raw(16));
    }

    String s(int lane) {
        byte[] t = new byte[u(lane)];
        for (int i = 0; i < t.length; i++) {
            t[i] = (byte) u(lane + 1);
        }
        return new String(t, StandardCharsets.UTF_8);
    }
}
