// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.animal.luta;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import javax.annotation.Nullable;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

// The remade biome mobs (Stark 2027-01-01, preview tools/mobs/remake approved: "Pode portar, eu achei todos criativos e
// legais"): what the two sides need to know of each one. Sizes, poses and skeletons come from corpos.bin, written by
// tools/mobs/remake/mod/exporta.js from the preview's own sources. A creature whose entity id is here fights with Luta and is
// drawn by client/luta; the others stay as they were.
public final class Fichas {
    // channels of a pose vector: 16 bones, the two feet, the weapon, the other hand, the two front feet, 6 numbers each
    public static final int NP = 22 * 6;
    public static final int COISA = 4, ASA = 3, QUAD = 2, HUM = 1;

    public record Clip(String nome, float[] t, byte[] curva, float[][] v) {
        public float fim() {
            return t[t.length - 1];
        }

        // the pose at time s, eased between its two keys
        public void em(float s, float[] o) {
            if (s <= t[0]) {
                System.arraycopy(v[0], 0, o, 0, NP);
                return;
            }
            for (int i = 1; i < t.length; i++) {
                if (s <= t[i]) {
                    float f = curva(curva[i], (s - t[i - 1]) / (t[i] - t[i - 1]));
                    float[] a = v[i - 1], b = v[i];
                    for (int j = 0; j < NP; j++) {
                        o[j] = a[j] + (b[j] - a[j]) * f;
                    }
                    return;
                }
            }
            System.arraycopy(v[t.length - 1], 0, o, 0, NP);
        }

        private static float curva(int c, float x) {
            return switch (c) {
                case 0 -> x;
                case 1 -> x * x * x;
                case 2 -> 1 - (1 - x) * (1 - x) * (1 - x);
                case 4 -> 1 + 2.9f * (x - 1) * (x - 1) * (x - 1) + 1.9f * (x - 1) * (x - 1);
                case 5 -> x >= 1 ? 1 : x * 0.25f;
                default -> x * x * (3 - 2 * x);
            };
        }
    }

    public record Modelo(String nome, float escala, String[] ossos, int[] pai, float[][] p) {
    }

    public static final class Ficha {
        public String nome;
        public int corpo;
        // size of the thing (flyers and floaters), 0 = measured from the hip; and what the hip is divided by
        public float u, divisor, pula, bate, abre;
        // the walk: steps, lift, roll, lean, bob, arm swing
        public float passoL, passoLa, passoAlt, passoRol, passoLean, passoBob, passoAm;
        public float raio, alto, tam, voa, vida;
        public boolean temChefe;
        public float[] base;
        public Clip[] clips;
        public Modelo[] modelos;

        public Modelo modelo(int i) {
            return modelos[Math.floorMod(i, modelos.length)];
        }

        // how big this one is, as the fight makes it: the leader and the alpha grow
        public float escala(int modelo, boolean chefe, boolean alfa) {
            float k = (chefe ? 1.18f : 1) * (alfa && !chefe ? 1.08f : 1);
            return tam != 1 || modelos.length > 1 ? k * tam * modelo(modelo).escala : k;
        }
    }

    // the preview's name of each entity id, where it is not the same
    private static final Map<String, String> NOMES = new HashMap<>();
    private static final Map<String, String> IDS = new HashMap<>();

    static {
        String[] dif = {"bandido_deserto", "bandido", "dino_chifrudo", "chifrudo", "soldado_red_ribbon", "soldado", "tigre_sabre", "tigre",
                "ladrao_urso", "urso", "pterodactilo", "ptero", "androide_gero", "androide", "soldado_freeza", "freeza", "namekiano", "namek",
                "ninja_renegado", "renegado", "ninja_som", "som", "escorpiao_areia", "escorpiao", "ninja_leque", "leque",
                "espadachim_nevoa", "espadachim", "tubarao_agua", "tubarao", "caranguejo_gigante", "caranguejo", "ninja_chuva", "chuva",
                "garca_papel", "garca", "zetsu_branco", "zetsu", "clone_madeira", "madeira", "corvo_uchiha", "corvo", "sapo_ninja", "sapo",
                "inseto_gigante", "besouro", "jj_vulcaozinho", "vulcao", "jj_abate", "jogador"};
        for (int i = 0; i < dif.length; i += 2) {
            NOMES.put(dif[i], dif[i + 1]);
        }
        for (String s : "raptor tiranossauro saibaman yeti pirata ninken centopeia marionete marionetista sanguessuga".split(" ")) {
            NOMES.put(s, s);
        }
        for (String s : ("mosca transfigurado verme olhos utero boneco kitsune kuchisake espantalho peixe embriao broto guardiao inseto golem "
                + "mechamaru oni lanterna gafanhoto portador variola barata").split(" ")) {
            NOMES.put("jj_" + s, s);
        }
        NOMES.forEach((id, n) -> IDS.put(n, id));
        // the crab of the Mar de Dagon is the one of the Mar da Névoa
        NOMES.put("jj_caranguejo", "caranguejo");
    }

    private static Map<String, Ficha> todas;

    private Fichas() {
    }

    // The entity id has a new version.
    public static boolean tem(String id) {
        return NOMES.containsKey(id);
    }

    @Nullable
    public static Ficha doId(String id) {
        String n = NOMES.get(id);
        return n == null ? null : todas().get(n);
    }

    public static Ficha doNome(String nome) {
        return todas().get(nome);
    }

    public static String id(String nome) {
        return IDS.get(nome);
    }

    public static java.util.Set<String> ids() {
        return NOMES.keySet();
    }

    private static synchronized Map<String, Ficha> todas() {
        if (todas == null) {
            todas = le();
        }
        return todas;
    }

    static byte[] recurso(String nome) {
        try (InputStream in = Fichas.class.getResourceAsStream("/souls_mobs/" + nome)) {
            return in.readAllBytes();
        } catch (Exception e) {
            throw new IllegalStateException("souls_mobs/" + nome, e);
        }
    }

    private static Map<String, Ficha> le() {
        ByteBuffer b;
        try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(recurso("corpos.bin")))) {
            b = ByteBuffer.wrap(in.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        Map<String, Ficha> out = new LinkedHashMap<>();
        int n = b.getShort();
        for (int i = 0; i < n; i++) {
            Ficha f = new Ficha();
            f.nome = texto(b);
            f.corpo = b.get();
            f.u = b.getFloat();
            f.divisor = b.getFloat();
            f.pula = b.getFloat();
            f.bate = b.getFloat();
            f.abre = b.getFloat();
            f.passoL = b.getFloat();
            f.passoLa = b.getFloat();
            f.passoAlt = b.getFloat();
            f.passoRol = b.getFloat();
            f.passoLean = b.getFloat();
            f.passoBob = b.getFloat();
            f.passoAm = b.getFloat();
            f.raio = b.getFloat();
            f.alto = b.getFloat();
            f.tam = b.getFloat();
            f.voa = b.getFloat();
            f.vida = b.getFloat();
            f.base = vetor(b);
            f.temChefe = b.get() != 0;
            f.clips = new Clip[b.get() & 255];
            for (int c = 0; c < f.clips.length; c++) {
                String nome = texto(b);
                int k = b.get() & 255;
                float[] t = new float[k];
                byte[] e = new byte[k];
                float[][] v = new float[k][];
                for (int j = 0; j < k; j++) {
                    t[j] = b.getFloat();
                    e[j] = b.get();
                    v[j] = vetor(b);
                }
                f.clips[c] = new Clip(nome, t, e, v);
            }
            f.modelos = new Modelo[b.get() & 255];
            for (int m = 0; m < f.modelos.length; m++) {
                String nome = texto(b);
                float k = b.getFloat();
                int no = b.get() & 255;
                String[] ossos = new String[no];
                int[] pai = new int[no];
                float[][] p = new float[no][3];
                for (int o = 0; o < no; o++) {
                    ossos[o] = texto(b);
                    int q = b.get() & 255;
                    pai[o] = q == 255 ? -1 : q;
                    p[o][0] = b.getFloat();
                    p[o][1] = b.getFloat();
                    p[o][2] = b.getFloat();
                }
                f.modelos[m] = new Modelo(nome, k, ossos, pai, p);
            }
            out.put(f.nome, f);
        }
        for (Map.Entry<String, String> e : NOMES.entrySet()) {
            if (!out.containsKey(e.getValue())) {
                BattlegroundsMod.LOGGER.error("Mob {} has no new version {}", e.getKey(), e.getValue());
            }
        }
        return out;
    }

    private static String texto(ByteBuffer b) {
        byte[] s = new byte[b.get() & 255];
        b.get(s);
        return new String(s, StandardCharsets.UTF_8);
    }

    private static float[] vetor(ByteBuffer b) {
        float[] v = new float[NP];
        int n = b.get() & 255;
        for (int i = 0; i < n; i++) {
            int k = b.get() & 255;
            v[k] = b.getFloat();
        }
        return v;
    }

    public static List<String> nomes() {
        return new ArrayList<>(todas().keySet());
    }
}
