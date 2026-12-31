// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

// Os números dos golpes gravados do Jinwoo (fx/jw/clipes/*.jwc): os mesmos números de JwCod, na mesma ordem e nas mesmas faixas, mas
// cada um adivinhado também pelo tamanho dos últimos da faixa e dos últimos lidos, não só pela faixa.
public final class Simbolos {
    private static final int LANES = 256, TOP = LANES * 32, LAST = TOP + 32, MIXERS = LAST + 1;

    private final Cm cm;
    // de cada faixa, quantos bits tinham os três últimos números, e o último bit dos últimos
    private final int[] n1 = new int[LANES], n2 = new int[LANES], n3 = new int[LANES], low = new int[LANES];
    private int g1, g2, g3;

    private Simbolos(Cm cm) {
        this.cm = cm;
    }

    // Null quando o arquivo não é deste jeito.
    public static Simbolos reader(byte[] all) {
        return Pacote.kind(all) == Pacote.SYMBOLS ? new Simbolos(Cm.reader(all, 4, 16, MIXERS, 255)) : null;
    }

    static Simbolos writer() {
        return new Simbolos(Cm.writer(16, MIXERS, 255));
    }

    byte[] done() {
        return cm.done();
    }

    // Um número de zero pra cima da faixa. Lendo, v é ignorado.
    public int next(int lane, int context, int v) {
        int a = n1[lane], b = n2[lane], c = n3[lane], n = 32 - Integer.numberOfLeadingZeros(v), k = 0;
        int h1 = Cm.hash(1, lane << 4 | context), h2 = Cm.hash(2, lane << 4 | context, a * 2 + b + c), h3 = Cm.hash(3, lane, a << 5 | b),
                h4 = Cm.hash(Cm.hash(4, lane), g1, g2), h5 = Cm.hash(Cm.hash(5, lane), g1 + g2 + g3, a + b >> 1);
        while (k < 31) {
            int s = k * 0x9E3779B1;
            if (cm.bit(n > k ? 1 : 0, lane << 5 | k, h1 ^ s, h2 ^ s, h3 ^ s, h4 ^ s, h5 ^ s) == 0) {
                break;
            }
            k++;
        }
        int r = k == 0 ? 0 : 1;
        for (int i = k - 2; i >= 0; i--) {
            int bit = v >> i & 1;
            if (i == 0) {
                // nos números com sinal é ele
                int h = Cm.hash(7, lane, k > 4 ? 31 : r);
                bit = cm.bit(bit, LAST, h, Cm.hash(h, low[lane] & 7), Cm.hash(h, low[lane] & 1, a));
            } else if (k - 2 - i < 3) {
                int h = Cm.hash(6, lane << 5 | k, r);
                bit = cm.bit(bit, TOP + k, h, Cm.hash(h, context), Cm.hash(h, a));
            } else {
                bit = cm.raw(bit);
            }
            r = r << 1 | bit;
        }
        n3[lane] = b;
        n2[lane] = a;
        n1[lane] = k;
        g3 = g2;
        g2 = g1;
        g1 = k;
        low[lane] = low[lane] << 1 | r & 1;
        return r;
    }

    // 32 bits como são.
    public int raw(int v) {
        int r = 0;
        for (int i = 31; i >= 0; i--) {
            r = r << 1 | cm.raw(v >> i & 1);
        }
        return r;
    }
}
