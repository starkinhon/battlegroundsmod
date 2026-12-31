// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

// Um arquivo guardado com LZMA, com os pedaços de números arrumados antes: um vetor de números (os x y z de uma malha, as alturas de
// um mapa) vira a diferença de cada um pro de antes, separada em planos: todos os bytes de cima, depois os seguintes...
// O começo: tamanho, propriedades do LZMA, quantos pedaços, e de cada pedaço o tamanho, a forma e quantos números andam juntos.
final class Planos {
    // forma do pedaço: bytes por número (1, 2 ou 4), mais estas marcas
    static final int LITTLE = 8, STEPS = 16, SPLIT = 32;

    private final byte[] b;
    private int at = 4;

    Planos(byte[] b) {
        this.b = b;
    }

    private int size() {
        int v = 0, shift = 0, c;
        do {
            c = b[at++];
            v |= (c & 127) << shift;
            shift += 7;
        } while (c < 0);
        return v;
    }

    byte[] read() {
        int length = size(), props = b[at++] & 255, n = size();
        int[] parts = new int[n * 3];
        for (int i = 0; i < parts.length; i++) {
            parts[i] = size();
        }
        byte[] in = Lzma.read(b, at, props, length);
        if (n == 0) {
            return in;
        }
        byte[] out = new byte[length];
        int o = 0;
        for (int i = 0; i < parts.length; i += 3) {
            part(in, out, o, parts[i], parts[i + 1], parts[i + 2], false);
            o += parts[i];
        }
        return out;
    }

    // Arruma um pedaço (apart) ou desfaz. from: onde ele começa, nos dois vetores; length: tem que dar conta exata de linhas.
    static void part(byte[] in, byte[] out, int from, int length, int form, int together, boolean apart) {
        int width = form & 7;
        if (width == 0) {
            System.arraycopy(in, from, out, from, length);
            return;
        }
        int count = length / width, rows = count / together;
        boolean little = (form & LITTLE) != 0, steps = (form & STEPS) != 0;
        // SPLIT: os números já vêm em planos no arquivo (fx/gg)
        int byByte = (form & SPLIT) != 0 ? count : 1, byNumber = (form & SPLIT) != 0 ? 1 : width;
        for (int k = 0; k < together; k++) {
            int last = 0;
            for (int r = 0; r < rows; r++) {
                int plain = from + (r * together + k) * byNumber, plane = from + k * rows + r;
                int v = 0;
                for (int w = 0; w < width; w++) {
                    int q = apart ? plain + (little ? w : width - 1 - w) * byByte : plane + w * count;
                    v |= (in[q] & 255) << w * 8;
                }
                int put;
                if (apart) {
                    put = steps ? v - last : v;
                    last = v;
                } else {
                    put = last = steps ? last + v : v;
                }
                for (int w = 0; w < width; w++) {
                    int q = apart ? plane + w * count : plain + (little ? w : width - 1 - w) * byByte;
                    out[q] = (byte) (put >> w * 8);
                }
            }
        }
    }
}
