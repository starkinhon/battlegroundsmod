// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.challenge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

// The bracket of the tournament (Stark 2026-12-29): who is in it, who goes up, and who wins a fight nobody plays. Nothing of
// Minecraft in here, so whole tournaments can be run without the game.
public final class Chave {
    // How strong each soul is in a fight between two bots (Stark 2026-12-29: "n vou ver o kuririn matando o sungjinwoo"). From
    // CERTO points of difference on, the stronger one always wins; closer than that the weaker one has a chance. The
    // great ones (BOA points or more, the best SubAlmas too) keep a small chance against anybody, smaller the farther they are
    // (Stark, same day: "uma chancezinha duma subalma passar uma divina, dependendo da força").
    // The divine ones are all 12 points or more above the best SubAlma, who never gets past 20% against one of them.
    private static final Map<String, Integer> FORCA = Map.ofEntries(
            Map.entry("miwa", 10), Map.entry("ino", 12), Map.entry("nobara", 50), Map.entry("shikamaru", 20), Map.entry("inumaki", 22),
            Map.entry("kuririn", 30), Map.entry("nanami", 30), Map.entry("rukia", 54), Map.entry("kame", 32), Map.entry("itadori", 56),
            Map.entry("choso", 54), Map.entry("todo", 36), Map.entry("kakashi", 58), Map.entry("gaara", 52), Map.entry("byakuya", 56),
            Map.entry("piccolo", 52), Map.entry("naruto", 60), Map.entry("sasuke", 64), Map.entry("freeza", 66), Map.entry("vegeta", 68),
            Map.entry("goku", 70),
            Map.entry("kokushibo", 82), Map.entry("makima", 82), Map.entry("shigaraki", 82), Map.entry("barbanegra", 82), Map.entry("pain", 84),
            Map.entry("gilgamesh", 86), Map.entry("joy_boy", 88), Map.entry("madara", 88), Map.entry("gojo", 90), Map.entry("aizen", 90),
            Map.entry("jinwoo", 90), Map.entry("sukuna", 92), Map.entry("bills", 96), Map.entry("saitama", 98));
    public static final int CERTO = 20, BOA = 50;
    private static final int MEIO = 45;

    // fases[0] = everyone, in pairs; each next one half as long, null while nobody got there; the last one is the champion.
    private final String[][] fases;

    public Chave(List<String> todos) {
        int n = todos.size();
        if (n < 2 || Integer.bitCount(n) != 1) {
            throw new IllegalArgumentException("chave de " + n);
        }
        fases = new String[Integer.numberOfTrailingZeros(n) + 1][];
        fases[0] = todos.toArray(new String[0]);
        for (int r = 1; r < fases.length; r++) {
            fases[r] = new String[n >> r];
        }
    }

    // The players' souls and as many others as it takes, none twice, in any order. Null when there are not enough souls.
    public static Chave sorteia(List<String> jogadores, List<String> almas, int tamanho, Random r) {
        List<String> resto = new ArrayList<>(almas);
        resto.removeAll(jogadores);
        int faltam = tamanho - jogadores.size();
        if (faltam < 0 || resto.size() < faltam) {
            return null;
        }
        Collections.shuffle(resto, r);
        List<String> todos = new ArrayList<>(jogadores);
        todos.addAll(resto.subList(0, faltam));
        Collections.shuffle(todos, r);
        return new Chave(todos);
    }

    public static boolean conhece(String alma) {
        return FORCA.containsKey(alma);
    }

    // The chance of a against b, from 0 to 1.
    public static float chance(String a, String b) {
        int fa = FORCA.getOrDefault(a, MEIO), fb = FORCA.getOrDefault(b, MEIO);
        float zebra = zebra(Math.min(fa, fb), Math.abs(fa - fb));
        return fa < fb ? zebra : 1 - zebra;
    }

    // The chance of the weaker one, this strong and d points behind: 10% at 16 points, down to 3% at 44.
    private static float zebra(int forca, int d) {
        float p = Math.max(0, 0.5f - d / (2f * CERTO));
        return forca < BOA ? p : Math.max(p, Math.clamp(0.1f - (d - 16) * 0.0025f, 0.03f, 0.1f));
    }

    public int rodadas() {
        return fases.length - 1;
    }

    public int lutas(int fase) {
        return fases[fase].length / 2;
    }

    public String alma(int fase, int i) {
        return fases[fase][i];
    }

    // The place of a soul in a round, -1 = not there.
    public int onde(int fase, String alma) {
        for (int i = 0; i < fases[fase].length; i++) {
            if (alma.equals(fases[fase][i])) {
                return i;
            }
        }
        return -1;
    }

    // Fight j of a round is over; lado = 0 or 1, who won it.
    public void vence(int fase, int j, int lado) {
        String quem = fases[fase][j * 2 + lado];
        if (quem == null || fases[fase][j * 2 + 1 - lado] == null || fases[fase + 1][j] != null) {
            throw new IllegalStateException("luta " + fase + "/" + j);
        }
        fases[fase + 1][j] = quem;
    }

    public boolean decidida(int fase, int j) {
        return fases[fase + 1][j] != null;
    }

    // A fight between two bots; gives back the side that won.
    public int decide(int fase, int j, Random r) {
        int lado = r.nextFloat() < chance(fases[fase][j * 2], fases[fase][j * 2 + 1]) ? 0 : 1;
        vence(fase, j, lado);
        return lado;
    }

    public String campeao() {
        return fases[fases.length - 1][0];
    }
}
