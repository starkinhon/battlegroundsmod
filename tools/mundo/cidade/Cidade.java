package com.starkinhon.battlegroundsmod.world;

import java.io.DataOutputStream;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;

/** Writes the mod's own Shibuya or colony, as x y z type, for the preview (tools/mundo/cidade.py compiles it with the generators). */
public final class Cidade {
    public static void main(String[] a) throws Exception {
        int seed = Integer.parseInt(a[1]), half = Integer.parseInt(a[2]);
        int[] p = a[0].equals("shibuya") ? ShibuyaGen.piece(seed, half).pack() : ColoniaGen.colony(seed, half, true).pack();
        try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(a[3])))) {
            for (int v : p) {
                o.writeInt(v);
            }
        }
    }
}
