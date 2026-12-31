// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.nio.ByteBuffer;
import java.util.function.IntBinaryOperator;

// Só no build. Passa por um golpe gravado (.jwc) na mesma ordem em que JwClip.read lê, só pelos números: é assim que ele
// troca de codificador sem mudar nenhum. Quem mudar o formato em JwClip muda aqui também; enquanto não mudar, o build percebe
// (a leitura não termina no fim do arquivo) e guarda o golpe como ele é.
public final class JwClipe {
    private static final int NAME = 0, NUM = 2, WHEN = 3, REF = 4, STILL = 5, STEP = 6, MANY = 7, LIGHT = 100, RIBBON = 120, WISP = 140, DUST = 160, CHUNK = 190, EVENT = 215;

    // Recebe cada número: a faixa e o contexto juntos (faixa * 16 + contexto; RAW: 32 bits como são), e ele.
    public static final int RAW = -1;

    private final JwCod d;
    private final IntBinaryOperator to;

    private JwClipe(JwCod d, IntBinaryOperator to) {
        this.d = d;
        this.to = to;
    }

    public static boolean is(byte[] all) {
        return all.length > 8 && ByteBuffer.wrap(all).getInt() == 0x4a574333;
    }

    // Quantos bytes sobraram no fim (o codificador grava até 4 a mais do que precisa).
    public static int walk(byte[] all, IntBinaryOperator to) {
        JwCod d = JwCod.clip(all);
        new JwClipe(d, to).clip();
        return d.left();
    }

    private int u(int lane, int context) {
        int v = d.u(lane, context);
        to.applyAsInt(lane * 16 + context, v);
        return v;
    }

    private int u(int lane) {
        return u(lane, 0);
    }

    private void f() {
        to.applyAsInt(RAW, Float.floatToRawIntBits(d.f()));
    }

    private String s() {
        char[] t = new char[u(NAME)];
        for (int i = 0; i < t.length; i++) {
            t[i] = (char) u(NAME + 1);
        }
        return new String(t);
    }

    private void chan(int kind) {
        int alive = u(NUM + 6, kind);
        if (alive == 2) {
            return;
        }
        if (alive == 0) {
            if (u(STILL) != 0) {
                f();
            } else {
                u(10 + kind);
            }
            return;
        }
        u(STEP, kind);
        int n = u(MANY, kind), k = 0;
        for (int i = 0; i < n; i++) {
            u(30 + kind, k);
            k = Math.min(9, d.bits) + 1;
        }
        k = 0;
        for (int i = 0; i < n; i++) {
            u(50 + kind, k);
            k = Math.min(14, d.bits) + 1;
        }
    }

    private void lines(int lane, int n) {
        for (; n > 0; n--) {
            int size = u(lane);
            for (int i = 0; i < size; i++) {
                u(lane + 1 + i);
            }
        }
    }

    private void clip() {
        s();
        u(NUM);
        f();
        u(NUM);
        for (int i = u(NUM); i > 0; i--) {
            s();
            u(NUM);
            u(NUM);
            for (int k = u(NUM); k > 0; k--) {
                chan(5);
            }
        }
        for (int i = u(NUM); i > 0; i--) {
            u(NUM);
            u(NUM);
            s();
            f();
            u(WHEN);
            u(WHEN);
            for (int k = u(NUM); k > 0; k--) {
                String name = s();
                if (u(REF) > 0) {
                    continue;
                }
                int kind = switch (name) {
                    case "uB" -> 0;
                    case "=m" -> 1;
                    case "~aP" -> 2;
                    case "~aK" -> 3;
                    default -> name.charAt(0) == '~' ? 4 : 6;
                };
                for (int j = u(NUM); j > 0; j--) {
                    chan(kind);
                }
            }
        }
        for (int i = u(NUM); i > 0; i--) {
            u(NUM);
            u(NUM);
            f();
            f();
            lines(RIBBON, u(NUM));
        }
        for (int i = u(NUM); i > 0; i--) {
            for (int k = u(LIGHT); k > 0; k--) {
                for (int j = 0; j < 7; j++) {
                    u(LIGHT + 1 + j);
                }
            }
        }
        lines(WISP, u(NUM));
        lines(DUST, u(NUM));
        lines(CHUNK, u(NUM));
        for (int i = u(NUM); i > 0; i--) {
            u(EVENT);
            for (int k = u(EVENT + 1); k > 0; k--) {
                f();
            }
        }
    }
}
