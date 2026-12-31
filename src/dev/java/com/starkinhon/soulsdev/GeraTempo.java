// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

// Quanto tempo a geração de chunk gasta em cada etapa e em cada feature (os mixins Gera*). Só conta com
// -Dsoulsdev.gera; sem ela os mixins só repassam a chamada.
public final class GeraTempo {
    public static final boolean LIGADO = System.getProperty("soulsdev.gera") != null;

    public static final class Soma {
        public final AtomicLong ns = new AtomicLong(), vezes = new AtomicLong(), pior = new AtomicLong(), longe = new AtomicLong();
    }

    private static final Map<String, Soma> SOMAS = new ConcurrentHashMap<>();
    // a feature que está rodando nesta thread, pra saber de quem é o bloco posto longe demais
    private static final ThreadLocal<String> AGORA = new ThreadLocal<>();

    private GeraTempo() {
    }

    public static Soma soma(String nome) {
        return SOMAS.computeIfAbsent(nome, k -> new Soma());
    }

    public static void soma(String nome, long inicio) {
        long ns = System.nanoTime() - inicio;
        Soma s = soma(nome);
        s.ns.addAndGet(ns);
        s.vezes.incrementAndGet();
        s.pior.accumulateAndGet(ns, Math::max);
    }

    public static String entrar(String nome) {
        String antes = AGORA.get();
        AGORA.set(nome);
        return antes;
    }

    public static void sair(String antes) {
        AGORA.set(antes);
    }

    // Um bloco que o jogo recusou por cair fora dos chunks que a feature pode escrever (a peça sai cortada).
    public static void longe() {
        String quem = AGORA.get();
        soma(quem == null ? "?" : quem).longe.incrementAndGet();
    }

    public static Map<String, Soma> tirar() {
        Map<String, Soma> r = new java.util.TreeMap<>(SOMAS);
        SOMAS.clear();
        return r;
    }
}
