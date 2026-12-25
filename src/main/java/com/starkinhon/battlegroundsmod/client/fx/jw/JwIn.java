// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.nio.charset.StandardCharsets;

// Reads what tools/jinwoo/port/empacotar.js wrote.
public final class JwIn {
    final byte[] b;
    int p;

    public JwIn(byte[] b) {
        this.b = b;
    }

    public int u8() {
        return b[p++] & 255;
    }

    public int u16() {
        return u8() << 8 | u8();
    }

    public int s16() {
        return (short) u16();
    }

    public int i32() {
        return u8() << 24 | u8() << 16 | u8() << 8 | u8();
    }

    public float f() {
        return Float.intBitsToFloat(i32());
    }

    public int v() {
        int r = 0, s = 0, x;
        do {
            x = b[p++];
            r |= (x & 127) << s;
            s += 7;
        } while ((x & 128) != 0);
        return r;
    }

    public int z() {
        int x = v();
        return (x & 1) != 0 ? -(x >>> 1) - 1 : x >>> 1;
    }

    public String s() {
        int n = v();
        p += n;
        return new String(b, p - n, n, StandardCharsets.UTF_8);
    }
}
