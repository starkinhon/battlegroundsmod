package com.starkinhon.battlegroundsmod.world;

import java.util.*;
import java.util.function.*;

/** The giant trees of the mod itself (LeafTreeGen and DeathTreeGen, the study of the huge trees), put into a place made from zero. */
public class Bosque extends Casas {
    interface Veto { boolean em(int x, int y, int z); } static Veto veto = (x, y, z) -> false;
    static final List<double[]> GIG = new ArrayList<>();
    static short[] tab(String... s) { short[] t = new short[s.length]; for (int i = 0; i < t.length; i++) t[i] = s[i].isEmpty() ? 0 : b(s[i]); return t; }
    static int chaoDe(int x, int z) { return hy(Math.max(-R, Math.min(R, x)), Math.max(-R, Math.min(R, z))) + 1; }
    /** Puts packed voxels; where limpo says so, nothing of a tree may stand. */
    static void poe(int[] v, short[] t, double[] limpo) { for (int i = 0; i < v.length; i += 4) { int x = v[i], y = v[i + 1], z = v[i + 2]; short q = t[v[i + 3]]; if (q == 0 || !ok(x, y, z) || veto.em(x, y, z) || Math.hypot(x - limpo[0], z - limpo[1]) < limpo[2] && y > hy(x, z)) continue; short o = get(x, y, z); if (o == 0 || leve(x, y, z) || PAL.get(o).contains("folhas_")) set(x, y, z, q); } }
    /** The wood of the forest of death. vale: whether an object of this kind may stand here (x, z, reach of its foot). */
    interface Vale { boolean em(int x, int z, int pe, boolean alto); }
    static void mataDaMorte(int s, Vale vale, double[] limpo) { short[] t = tab("", "dark_oak_wood[axis=y]", "stripped_dark_oak_wood[axis=y]", "+folhas_da_morte_cheia", "+folhas_da_morte_clara_cheia", "moss_block", "", "", "+folhas_podres", "fern", "mud", "", "+folhas_da_morte_escura_cheia", "+cipo", "+trepadeira", "mushroom_stem", "+chapeu_cogumelo", "mushroom_stem", "stripped_birch_wood[axis=y]", "+petala_carnivora", "+petala_carnivora_pintada", "+boca_carnivora", "bone_block[axis=y]", "+cogumelo_brilhante", "+raizes_expostas");
        for (DeathTreeGen.Obj o : DeathTreeGen.objectsNear(-R + 4, -R + 4, R - 4, R - 4, s, o -> vale.em(o.x(), o.z(), o.kind() == DeathTreeGen.Kind.GIANT ? 14 : o.kind() == DeathTreeGen.Kind.LOG ? 12 : o.kind() == DeathTreeGen.Kind.BUSH ? 2 : 6, o.kind() == DeathTreeGen.Kind.GIANT))) { if (Math.abs(o.x()) > R - 6 || Math.abs(o.z()) > R - 6) continue; poe(DeathTreeGen.build(o, chaoDe(o.x(), o.z()), Bosque::chaoDe, true).pack(), t, limpo); if (o.kind() == DeathTreeGen.Kind.GIANT) { GIG.add(new double[] {o.x(), chaoDe(o.x(), o.z()), o.z()}); guarda(o.x(), o.z(), 7); } else if (o.kind() != DeathTreeGen.Kind.BUSH) guarda(o.x(), o.z(), 3); }
        for (int x = -R + 1; x < R; x++) for (int z = -R + 1; z < R; z++) { int y = hy(x, z); if (g(x, z) != 0 || get(x, y + 1, z) != 0 || !PAL.get(get(x, y, z)).matches(".*(grass_block|moss_block|podzol|coarse_dirt).*")) continue; boolean som = false; for (int k = 3; k < 40 && !som; k += 2) som = get(x, y + k, z) != 0; byte q = DeathTreeGen.groundDeco(x, z, som, s); if (q > 0 && t[q] != 0) { set(x, y + 1, z, t[q]); if (q == DeathTreeGen.GLOWSHROOM) light(x, y + 1, z, 5, 9, 8); } } }
    static void mataDaFolha(int s, Vale vale, double[] limpo) { short[] t = tab("", "oak_wood[axis=y]", "stripped_oak_wood[axis=y]", "+folhas_da_folha_cheia", "+folhas_da_folha_clara_cheia", "moss_block", "", "", "+folhas_caidas", "fern", "", "dandelion", "+folhas_da_folha_escura_cheia");
        for (LeafTreeGen.Obj o : LeafTreeGen.objectsNear(-R + 4, -R + 4, R - 4, R - 4, s, o -> vale.em(o.x(), o.z(), o.kind() == LeafTreeGen.Kind.GIANT ? 10 : o.kind() == LeafTreeGen.Kind.BUSH ? 2 : 6, o.kind() == LeafTreeGen.Kind.GIANT))) { if (Math.abs(o.x()) > R - 6 || Math.abs(o.z()) > R - 6) continue; poe(LeafTreeGen.build(o, chaoDe(o.x(), o.z()), Bosque::chaoDe, true).pack(), t, limpo); guarda(o.x(), o.z(), o.kind() == LeafTreeGen.Kind.GIANT ? 6 : 3); if (o.kind() == LeafTreeGen.Kind.GIANT) GIG.add(new double[] {o.x(), chaoDe(o.x(), o.z()), o.z()}); }
        for (int x = -R + 1; x < R; x++) for (int z = -R + 1; z < R; z++) { int y = hy(x, z); if (g(x, z) != 0 || get(x, y + 1, z) != 0 || !PAL.get(get(x, y, z)).contains("grass_block")) continue; boolean som = false; for (int k = 3; k < 30 && !som; k += 2) som = get(x, y + k, z) != 0; byte q = LeafTreeGen.groundDeco(x, z, som, s); if (q > 0 && q < t.length && t[q] != 0) set(x, y + 1, z, t[q]); else if (hd(x, z, 801) < .16) set(x, y + 1, z, p("short_grass")); } }
}
