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
    // How strong each soul is in a fight between two bots. The divine ones (DIVINA points or more) are in the order the mod's own
    // bot fights and numbers give (Stark 2026-12-29: "acho melhor usar resultado do mod, mas deixar sempre uma brechinha").
    private static final Map<String, Integer> FORCA = Map.ofEntries(
            Map.entry("miwa", 10), Map.entry("ino", 12), Map.entry("nobara", 50), Map.entry("shikamaru", 20), Map.entry("inumaki", 22),
            Map.entry("kuririn", 30), Map.entry("nanami", 30), Map.entry("rukia", 54), Map.entry("kame", 32), Map.entry("itadori", 56),
            Map.entry("choso", 54), Map.entry("todo", 36), Map.entry("kakashi", 58), Map.entry("gaara", 52), Map.entry("byakuya", 56),
            Map.entry("piccolo", 52), Map.entry("naruto", 60), Map.entry("sasuke", 64), Map.entry("freeza", 66), Map.entry("vegeta", 68),
            Map.entry("goku", 70),
            Map.entry("kokushibo", 84), Map.entry("makima", 82), Map.entry("shigaraki", 85), Map.entry("barbanegra", 88), Map.entry("pain", 88),
            Map.entry("gilgamesh", 91), Map.entry("joy_boy", 87), Map.entry("madara", 90), Map.entry("gojo", 89), Map.entry("aizen", 96),
            Map.entry("jinwoo", 98), Map.entry("sukuna", 92), Map.entry("bills", 93), Map.entry("saitama", 95),
            // the final bosses that may break in (Torneio)
            Map.entry("hashirama", 102), Map.entry("freeza_total", 102), Map.entry("toji", 102));
    public static final int BOA = 50, DIVINA = 80;
    private static final int MEIO = 45;
    public static final String MAKIMA = "makima";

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
        return chance(FORCA.getOrDefault(a, MEIO), FORCA.getOrDefault(b, MEIO));
    }

    private static float chance(int fa, int fb) {
        float zebra = zebra(Math.min(fa, fb), Math.abs(fa - fb));
        return fa < fb ? zebra : 1 - zebra;
    }

    // The chance of the weaker one, this strong and d points behind. Nobody can tell who comes next: between two divine ones it is
    // never under 22%, between two SubAlmas never under 8%. Against a divine one the best SubAlmas have from 20% down to 3%, and
    // the others none ("n vou ver o kuririn matando o sungjinwoo").
    private static float zebra(int forca, int d) {
        if (forca >= DIVINA) {
            return 0.5f - d * 0.0175f;
        }
        float p = 0.5f - d / 40f;
        if (forca + d < DIVINA) {
            return Math.max(p, 0.08f);
        }
        return forca < BOA ? 0 : Math.max(p, Math.clamp(0.1f - (d - 16) * 0.0025f, 0.03f, 0.1f));
    }

    // Whoever this soul beat on its way to this round, the first one first.
    public List<String> venceu(int fase, String alma) {
        List<String> l = new ArrayList<>();
        for (int r = 0; r < fase; r++) {
            int i = onde(r, alma);
            if (i >= 0 && alma.equals(fases[r + 1][i / 2])) {
                l.add(fases[r][i ^ 1]);
            }
        }
        return l;
    }

    // Makima fights with the ones she beat as her pets (Stark 2026-12-29: "acho q da uma buffada nela em torneio"): each one makes
    // her stronger, a divine one more.
    private int forca(int fase, String alma) {
        int f = FORCA.getOrDefault(alma, MEIO);
        if (alma.equals(MAKIMA)) {
            for (String pet : venceu(fase, alma)) {
                f += FORCA.getOrDefault(pet, MEIO) >= DIVINA ? 3 : 1;
            }
        }
        return f;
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
        int lado = r.nextFloat() < chance(forca(fase, fases[fase][j * 2]), forca(fase, fases[fase][j * 2 + 1])) ? 0 : 1;
        vence(fase, j, lado);
        return lado;
    }

    // Somebody from outside takes a seat before its fight.
    public void derruba(int fase, int i, String quem) {
        if (fases[fase][i] == null || decidida(fase, i / 2)) {
            throw new IllegalStateException("casa " + fase + "/" + i);
        }
        fases[fase][i] = quem;
    }

    public String campeao() {
        return fases[fases.length - 1][0];
    }
}
