// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

import java.io.ByteArrayOutputStream;

// Texto curto (nomes de blocos, as chaves de um json) letra por letra, cada uma adivinhada pelas de antes.
final class Texto {
    static final int MIXERS = 256;

    final Cm cm;
    private int last;  // as quatro letras de antes
    private int word;  // o começo da palavra
    private int above; // a palavra inteira de antes

    Texto(Cm cm) {
        this.cm = cm;
    }

    // Uma letra (um byte). Lendo, b é ignorado.
    int next(int b) {
        int h1 = Cm.hash(1, last & 255), h2 = Cm.hash(2, last & 0xffff), h3 = Cm.hash(3, last & 0xffffff), h4 = Cm.hash(4, last), h5 = Cm.hash(5, word, above);
        int node = 1;
        for (int i = 7; i >= 0; i--) {
            int n = node * 0x9E3779B1;
            node = node << 1 | cm.bit(b >> i & 1, node, h1 ^ n, h2 ^ n, h3 ^ n, h4 ^ n, h5 ^ n);
        }
        b = node & 255;
        last = last << 8 | b;
        if (b >= 'a' && b <= 'z' || b >= 'A' && b <= 'Z' || b >= '0' && b <= '9' || b >= 128) {
            word = Cm.hash(word, b);
        } else {
            above = word;
            word = b;
        }
        return b;
    }

    // Um texto até o fim (gravado como um byte zero).
    byte[] line(byte[] s) {
        if (cm.writing()) {
            for (byte b : s) {
                next(b & 255);
            }
            next(0);
            return s;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int b = next(0); b != 0; b = next(0)) {
            out.write(b);
        }
        return out.toByteArray();
    }
}
