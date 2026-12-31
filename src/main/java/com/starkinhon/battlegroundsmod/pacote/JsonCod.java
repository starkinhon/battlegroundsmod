// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Um json cheio de números (as animações): o texto entre dois números se repete quase sempre, então vira um número de lista,
// e cada número é guardado como a distância de onde ele devia estar, seguindo os de antes na mesma coluna (o x do braço com os
// outros x do braço). Volta o mesmo texto, letra por letra.
final class JsonCod {
    private static final int COLUMNS = 4096, IDS = 12;
    private static final int SAME = 256, ID = SAME + 16, NEXT = ID + 4096, SIZE = NEXT + 64, REST = SIZE + 64, MIXERS = REST + 256;
    private static final int[] TEN = {1, 10, 100, 1000, 10000, 100000, 1000000};

    private final Cm cm;
    private final Texto text;
    private final int[] follows = new int[1 << 12]; // que pedaço de texto veio depois destes três
    private int g1, g2, g3, same;
    // cada coluna: casas depois da vírgula + 1, os três últimos valores, o erro médio de cada palpite, o tamanho dos últimos erros
    private final byte[] scale = new byte[COLUMNS];
    private final int[] v1 = new int[COLUMNS], v2 = new int[COLUMNS], v3 = new int[COLUMNS];
    private final int[] miss0 = new int[COLUMNS], miss1 = new int[COLUMNS], miss2 = new int[COLUMNS];
    private final int[] size = new int[COLUMNS], hits = new int[COLUMNS];
    // que valor veio depois destes dois (vale pra qualquer coluna: os tempos dos ossos são os mesmos)
    private final int[] memory = new int[1 << 14];
    private final boolean[] known = new boolean[1 << 14];

    private JsonCod(Cm cm) {
        this.cm = cm;
        text = new Texto(cm);
        Arrays.fill(follows, -1);
    }

    // qual pedaço de texto vem agora; count: quantos já existem (= count: um novo), 0: acabou
    private int gap(int id, int count) {
        int h = Cm.hash(Cm.hash(20, g1), g2, g3), slot = h >>> 20, guess = follows[slot];
        boolean hit = false;
        if (guess >= 0) {
            hit = cm.bit(id == guess ? 1 : 0, SAME + (same & 15), Cm.hash(21, g1, g2), h, Cm.hash(22, same & 255)) != 0;
            same = same << 1 | (hit ? 1 : 0);
        }
        if (hit) {
            id = guess;
        } else {
            int node = 1;
            for (int i = IDS - 1; i >= 0; i--) {
                node = node << 1 | cm.bit(id >> i & 1, ID + node, Cm.hash(23, node), Cm.hash(24, node, g1), Cm.hash(25, node, Math.min(count, 4095) >> Math.max(0, i - 3)));
            }
            id = node - (1 << IDS);
        }
        follows[slot] = id;
        g3 = g2;
        g2 = g1;
        g1 = id;
        return id;
    }

    private int column() {
        return Cm.hash(Cm.hash(26, g1), g2, g3) >>> 20;
    }

    // z: um inteiro com sinal: quantos bits tem, o sinal, os bits
    private int rest(int e, int c) {
        int s1 = size[c] & 31, s2 = size[c] >> 5 & 31, s3 = size[c] >> 10 & 31;
        int avg = s1 * 2 + s2 + s3;
        int m = Math.abs(e), n = 32 - Integer.numberOfLeadingZeros(m), k = 0;
        while (k < 31) {
            if (cm.bit(n > k ? 1 : 0, SIZE + k, Cm.hash(30, k, avg), Cm.hash(31, k, s1 << 5 | s2), Cm.hash(32, k, c), Cm.hash(33 << 8 | k, s1, c), Cm.hash(34 << 8 | k, avg >> 2, g1)) == 0) {
                break;
            }
            k++;
        }
        size[c] = (size[c] << 5 | k) & 0x7fff;
        if (k == 0) {
            return 0;
        }
        int r = 1;
        for (int i = k - 2; i >= 0; i--) {
            int b = m >> i & 1;
            r = r << 1 | (k - 2 - i < 2 ? cm.bit(b, Cm.hash(35, k, r)) : cm.raw(b));
        }
        boolean minus = cm.bit(e < 0 ? 1 : 0, Cm.hash(36, hits[c] >> 16 & 3, Math.min(k, 6))) != 0;
        hits[c] = hits[c] & 0xffff | ((hits[c] >> 16) << 1 | (minus ? 1 : 0)) << 16;
        return minus ? -r : r;
    }

    private int number(int v, int c) {
        int a = v1[c], b = v2[c], d = v3[c];
        int slot = Cm.hash(a, b, scale[c]) >>> 18;
        boolean hit = false;
        int guess = memory[slot];
        if (known[slot]) {
            int h = hits[c] & 15;
            hit = cm.bit(v == guess ? 1 : 0, NEXT + h, Cm.hash(40, h, a == b ? 1 : 0), Cm.hash(41, c, h & 3), Cm.hash(42, g1, a == b && b == d ? 1 : 0)) != 0;
            hits[c] = hits[c] & 0xffff0000 | (hits[c] << 1 | (hit ? 1 : 0)) & 0xffff;
        }
        int p0 = a, p1 = 2 * a - b, p2 = 3 * a - 3 * b + d;
        if (hit) {
            v = guess;
        } else {
            int p = miss1[c] < miss0[c] ? miss2[c] < miss1[c] ? p2 : p1 : p0;
            v = p + rest(v - p, c);
        }
        miss0[c] = miss(miss0[c], v - p0);
        miss1[c] = miss(miss1[c], v - p1);
        miss2[c] = miss(miss2[c], v - p2);
        memory[slot] = v;
        known[slot] = true;
        v3[c] = b;
        v2[c] = a;
        v1[c] = v;
        return v;
    }

    private static int miss(int was, int e) {
        return was - (was >> 3) + Math.min(1 << 20, Math.abs(e));
    }

    // ---------- ler ----------

    static byte[] read(byte[] all, int at, int length) {
        JsonCod j = new JsonCod(Cm.reader(all, at, 16, MIXERS, 255));
        byte[] out = new byte[length];
        int o = 0;
        List<byte[]> gaps = new ArrayList<>();
        gaps.add(null);
        byte[] digits = new byte[12];
        while (true) {
            int id = j.gap(0, gaps.size());
            if (id == 0) {
                return out;
            }
            if (id == gaps.size()) {
                gaps.add(j.text.line(null));
            }
            byte[] g = gaps.get(id);
            System.arraycopy(g, 0, out, o, g.length);
            o += g.length;
            if (o == length) {
                return out;
            }
            int c = j.column();
            if (j.scale[c] == 0) {
                j.scale[c] = (byte) (j.scale(0) + 1);
            }
            int v = j.number(0, c), dec = j.scale[c] - 1;
            if (v < 0) {
                out[o++] = '-';
                v = -v;
            }
            int whole = v / TEN[dec], part = v % TEN[dec];
            int n = 0;
            do {
                digits[n++] = (byte) ('0' + whole % 10);
                whole /= 10;
            } while (whole > 0);
            while (n > 0) {
                out[o++] = digits[--n];
            }
            if (part > 0) {
                out[o++] = '.';
                while (part > 0) {
                    dec--;
                    out[o++] = (byte) ('0' + part / TEN[dec]);
                    part %= TEN[dec];
                }
            }
        }
    }

    private int scale(int s) {
        int r = 0;
        for (int i = 2; i >= 0; i--) {
            r = r << 1 | cm.bit(s >> i & 1, Cm.hash(50, r, i));
        }
        return r;
    }

    // ---------- gravar (só no build) ----------

    private record Token(byte[] gap, int value, int decimals) {
    }

    // Os números que o leitor escreveria do mesmo jeito; o resto fica no texto. Null: não é um texto pra este formato.
    private static List<Token> split(byte[] b) {
        List<Token> out = new ArrayList<>();
        int from = 0;
        boolean quoted = false;
        for (int i = 0; i < b.length; i++) {
            if (b[i] == 0) {
                return null;
            }
            if (b[i] == '"') {
                quoted = !quoted;
            } else if (b[i] == '\\') {
                i++;
            } else if (!quoted && (b[i] == '-' || digit(b, i))) {
                int e = i + 1, dot = -1;
                while (e < b.length && (digit(b, e) || ".eE+-".indexOf(b[e]) >= 0)) {
                    if (b[e] == '.') {
                        dot = e;
                    }
                    e++;
                }
                String s = new String(b, i, e - i, java.nio.charset.StandardCharsets.ISO_8859_1);
                int dec = dot < 0 ? 0 : e - dot - 1;
                // igual ao que read escreve: sem zero sobrando, sem -0, sem expoente
                if (s.matches("0|-?[1-9][0-9]{0,2}|-?(0|[1-9][0-9]{0,2})\\.[0-9]{0,5}[1-9]") || s.matches("[1-9][0-9]{3,7}")) {
                    if (dec == 0 && s.length() > 4 || dec <= 6) {
                        out.add(new Token(Arrays.copyOfRange(b, from, i), Integer.parseInt(s.replace(".", "")), dec));
                        from = e;
                    }
                }
                i = e - 1;
            }
        }
        out.add(new Token(Arrays.copyOfRange(b, from, b.length), 0, -1));
        return out;
    }

    private static boolean digit(byte[] b, int i) {
        return b[i] >= '0' && b[i] <= '9';
    }

    static byte[] write(byte[] b) {
        List<Token> tokens = split(b);
        if (tokens == null) {
            return null;
        }
        Map<String, Integer> ids = new HashMap<>();
        int[] id = new int[tokens.size()];
        for (int i = 0; i < id.length; i++) {
            String s = new String(tokens.get(i).gap, java.nio.charset.StandardCharsets.ISO_8859_1);
            if (s.isEmpty() && i < id.length - 1) {
                return null;
            }
            id[i] = ids.computeIfAbsent(s, k -> ids.size() + 1);
        }
        if (ids.size() > 4000) {
            return null;
        }
        // as casas de cada coluna: a que mais tem manda
        JsonCod look = new JsonCod(Cm.writer(8, MIXERS, 255));
        int[] most = new int[COLUMNS];
        long[] big = new long[COLUMNS];
        for (int i = 0; i < id.length - 1; i++) {
            look.g3 = look.g2;
            look.g2 = look.g1;
            look.g1 = id[i];
            int c = look.column();
            most[c] = Math.max(most[c], tokens.get(i).decimals);
            big[c] = Math.max(big[c], Math.abs((long) tokens.get(i).value) / TEN[tokens.get(i).decimals] + 1);
        }
        for (int c = 0; c < COLUMNS; c++) {
            if (big[c] * TEN[most[c]] > 1 << 28) {
                return null;
            }
        }
        JsonCod j = new JsonCod(Cm.writer(16, MIXERS, 255));
        int count = 1;
        for (int i = 0; i < id.length; i++) {
            Token t = tokens.get(i);
            if (i == id.length - 1 && t.gap.length == 0) {
                j.gap(0, count);
                break;
            }
            j.gap(id[i], count);
            if (id[i] == count) {
                count++;
                j.text.line(t.gap);
            }
            if (i == id.length - 1) {
                break;
            }
            int c = j.column();
            if (j.scale[c] == 0) {
                j.scale[c] = (byte) (j.scale(most[c]) + 1);
            }
            j.number(t.value * TEN[most[c] - t.decimals], c);
        }
        return j.cm.done();
    }
}
