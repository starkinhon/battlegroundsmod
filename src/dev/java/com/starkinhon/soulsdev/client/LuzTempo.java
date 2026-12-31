// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client;

import java.util.Locale;

// Quanto cada quadro gastou fazendo a luz e recebendo pedaços do mapa. A linha sai no log quando o /devc fps para.
public final class LuzTempo {
    private static long luz, pedacos, desde, luzPior, pedacosPior, juntoPior, luzTudo, pedacosTudo;
    private static int quantos;
    private static StringBuilder chegada = new StringBuilder();

    private LuzTempo() {
    }

    public static void comeca() {
        desde = System.nanoTime();
    }

    public static void pedaco() {
        pedacos += System.nanoTime() - desde;
        quantos++;
    }

    // um quadro novo comeca
    static void quadro() {
        if (quantos > 0) {
            chegada.append(' ').append(quantos).append('=').append(pedacos / 1_000_000).append("ms");
        }
        luzTudo += luz;
        pedacosTudo += pedacos;
        luzPior = Math.max(luzPior, luz);
        pedacosPior = Math.max(pedacosPior, pedacos);
        juntoPior = Math.max(juntoPior, luz + pedacos);
        pedacos = luz = 0;
        quantos = 0;
    }

    public static void luz() {
        luz = System.nanoTime() - desde;
    }

    static void zera() {
        luzPior = pedacosPior = juntoPior = luzTudo = pedacosTudo = 0;
        chegada = new StringBuilder();
    }

    static String linha(String nome) {
        return String.format(Locale.ROOT, "[tempo da luz] %s: pior quadro luz %.1f ms, pedacos %.1f ms, os dois %.1f ms | total luz %.0f ms, pedacos %.0f ms | pedacos por quadro:%s",
                nome, luzPior / 1e6, pedacosPior / 1e6, juntoPior / 1e6, luzTudo / 1e6, pedacosTudo / 1e6, chegada);
    }
}
