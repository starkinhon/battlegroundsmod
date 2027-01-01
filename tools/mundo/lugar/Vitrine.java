package com.starkinhon.battlegroundsmod.world;

import java.nio.file.*;
import java.util.*;

/** Every block of faz_blocos.py on a floor, nine in a row, to look at them: VITRINE=<file with "name kind" lines> lug.sh vitrine 30 */
public final class Vitrine extends Mundo {
    public static void main(String[] a) throws Exception { roda(a, 30, -3, 20, () -> { List<String> l = Files.readAllLines(Path.of(System.getenv("VITRINE"))); box(-30, -1, -30, 30, -1, 30, p("smooth_stone"));
        for (int i = 0; i < l.size(); i++) { String[] q = l.get(i).split(" "); int x = -20 + i % 9 * 5, z = -18 + i / 9 * 5; switch (q[1]) { case "livre" -> set(x, 0, z, m(q[0])); case "lado" -> set(x, 0, z, m(q[0] + "[facing=south]")); case "eixo" -> { set(x, 0, z, m(q[0] + "[axis=y]")); set(x, 1, z, m(q[0] + "[axis=y]")); set(x + 1, 1, z, m(q[0] + "[axis=x]")); set(x, 1, z + 1, m(q[0] + "[axis=z]")); } default -> { for (int k = 0; k < 3; k++) set(x + k, 0, z, m(q[0])); set(x, 0, z + 1, m(q[0])); } } } }); }
}
