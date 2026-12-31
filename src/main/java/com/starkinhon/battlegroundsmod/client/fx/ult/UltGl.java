// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.ARBInstancedArrays;
import org.lwjgl.opengl.ARBParallelShaderCompile;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.KHRParallelShaderCompile;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.Warm;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

// The little engine under UltCena: the shaders of the approved ult previews (assets/.../fx/ult, taken from the web pages by
// forja/ults-camera/extrair.js) compiled as they are, with the previews' own uniform and attribute names. The game's
// ShaderInstance can't take them: they need 3D noise, arrays of vec4 and instanced matrices. Everything it changes in the
// graphics state it puts back in end().
public final class UltGl {
    // how a mesh lands on the picture: solid (writes depth), added light, premultiplied over, solid with only its far side
    // (an ink outline: the same shape a little bigger, behind the shape), over but only where something hides it, over whatever
    // stands there
    static final int SOLIDA = 0, SOMA = 1, ALFA = 2, CONTORNO = 3, ATRAS = 4, FRENTE = 5;
    // solid with only the faces turned away from the eye; solid pulled a little to the eye, to sit on what it would fight with
    static final int FUNDO = 6, PUXA = 7;
    // only how deep it is, no colour: what comes next in ALFA shows just its nearest skin
    static final int FUNDURA = 8;
    // over, and it hides what comes after it: a see-through thing with a body (a plate of light, a wing)
    static final int VEU = 10;

    // solid laid on the very same faces the game drew: no more than it takes to win (PUXA's pull grows with the slope, and
    // faces hidden in the ground would show through it, seen from low)
    static final int COLA = 9;
    // over, in two passes: its far side first and then the near one (a shell seen through)
    static final int DUAS = 11;
    // over, only its far side (a volume seen from inside too); over, only its near side
    static final int VERSO = 12, ANVERSO = 13;

    private static final String[] PASSES = {"mistura", "nevoa", "nevoa_velha", "troca", "divide", "desce", "sobe", "sai"};
    private static final String[] CENAS = {"meteoro", "roxo", "bills", "vila", "fim", "genki", "enuma", "terremoto", "soco", "dominio", "lua", "kaminari", "gigante", "surra", "aberta", "flecha", "flecha_divina"};
    private static final String[] PECAS = {"disco", "po", "bolinha", "rastro", "pilar", "cinza",
            "bn_furo", "bn_domo", "bn_caco", "terra", "soco_tubo", "soco_anel", "genki_bola", "genki_halo", "genki_fio", "genki_cort",
            "kaminari_raio", "kaminari_fita", "kaminari_marca", "kaminari_teia", "kaminari_letra",
            "g5_braco", "g5_mao", "g5_liso", "g5_estrela", "g5_barriga", "g5_disco", "g5_bloco", "g5_nuvem", "g5_onda", "g5_clarao", "g5_fita", "g5_carta", "g5_fogo", "g5_bola", "g5_palha", "g5_tinta", "g5_crista", "g5_luar",
            "au_guia", "au_chama", "au_voo_guia", "au_voo", "au_lingua", "au_estouro", "au_corpo",
            "surra_estalo", "surra_lasca", "surra_borrao", "surra_vento", "surra_fagulha",
            "gojo_fagulha", "gojo_laco", "gojo_vento", "gojo_caco", "gojo_aura", "gojo_bola", "gojo_pensa", "gojo_puxa",
            "aberta_santuario", "aberta_risco", "aberta_agua", "aberta_coroa", "aberta_gota", "aberta_domo", "aberta_espinho", "aberta_pilar", "aberta_lasca", "aberta_lamina", "aberta_traco", "aberta_bolha", "aberta_borda", "aberta_cinza", "aberta_halo",
            "sukuna_lamina", "sukuna_rastro", "sukuna_lasca", "sukuna_risco", "sukuna_farpa", "corte_brasa", "sukuna_flecha", "sukuna_fio", "sukuna_braseiro", "sukuna_onda", "sukuna_entulho", "madara_barba", "madara_rocha", "madara_olho", "madara_tomoe", "madara_fita", "madara_eco",
            "madara_braco", "madara_manto", "madara_estouro", "madara_lua", "madara_rasto", "madara_leque", "madara_vento", "madara_risco", "madara_coroa",
            "lua_lamina", "lua_lasca", "lua_foice",
            "luffy_rosca", "luffy_jato", "luffy_vapor", "luffy_fio", "luffy_brasa", "luffy_estouro", "luffy_haki", "luffy_helice", "luffy_flor", "luffy_balao",
            "cl_leque", "cl_relampago", "cl_fagulha", "cl_nucleo", "cl_jato", "cl_luz", "cl_sol", "cl_corpo", "cl_lasca",
            "gk_raio", "gk_luz", "gk_jato", "gk_bola", "gk_crista", "gk_farpa", "gk_poeira", "gk_gota", "gk_rastro", "gk_espiral", "gk_fantasma", "gk_tira",
            "pc_bola", "pc_halo", "pc_feixe", "pc_coroa", "pc_saia", "pc_torrao", "pc_mamona", "pc_broca", "pc_espiral", "pc_raio", "pc_agulha", "pc_funil", "pc_rolha", "pc_braco", "pc_roupa",
            "kr_chapa", "kr_lamina", "kr_halo", "kr_aro", "kr_folha", "kr_corte", "kr_faisca", "kr_farpa", "kr_poeira", "kr_tenta", "kr_bola", "kr_poca", "kr_raio", "kr_brilho", "kr_tonto", "kr_silhueta",
            "km_coroa", "km_rasteira", "km_tora", "km_bolha", "km_risco", "km_farpa", "km_raio", "km_rastro", "km_feixe", "km_bola", "km_estouro", "km_pele", "km_vento", "km_luz", "km_brecha", "km_pote", "km_borda",
            "bills_fio", "bills_brasa", "bills_orbe", "bills_cauda", "bills_foice", "bills_estouro", "bills_raiada", "bills_estrela",
            "sa_sopro", "sa_estalo", "sa_lasca", "sa_braco", "sa_punho", "sa_lamina", "sa_disco", "sa_risco", "sa_casca", "sa_fenda",
            "shig_placa", "shig_fumo", "shig_bloco", "shig_mao", "shig_tenta", "shig_furo", "shig_fio", "shig_brasa", "shig_bola", "shig_cauda", "shig_estouro", "shig_lingua", "shig_raio", "shig_cristal", "shig_cordao", "shig_fibra", "shig_carne", "fim_casca", "fim_bloco",
            "aizen_fio", "aizen_brasa", "aizen_raio", "aizen_nucleo", "aizen_caixa", "aizen_lanca", "aizen_espelho", "aizen_placa", "aizen_prato", "aizen_lamina", "aizen_vento", "aizen_peso", "aizen_aura",
            "aizen_casulo", "aizen_asa", "aizen_cauda", "aizen_chama", "aizen_dragao", "aizen_manto",
            "makima_elo", "makima_argola", "makima_olho", "makima_cara", "makima_sangue", "makima_poca", "makima_mao", "makima_ar", "makima_letra", "makima_aureola", "makima_rato", "makima_lamina", "makima_azul",
            "tj_vento", "tj_rasgo", "tj_vulto", "tj_elo", "tj_vidro", "tj_predio", "tj_placa", "tj_gira", "tj_voa",
            "fs_agulha", "fs_casca", "fs_fumo", "fs_centelha", "fs_raio", "fs_bola", "fs_disco", "fs_rastro", "fs_contorno", "fs_faisca", "fs_sol", "fs_arco",
            "fz_fio", "fz_brasa", "fz_orbe", "fz_cauda", "fz_foice", "fz_estouro", "fz_disco", "fz_halo", "fz_feixe", "fz_coluna", "fz_aura", "fz_marca", "fz_mira",
            "vg_aneis", "vg_coroa", "vg_sopro", "vg_geiser", "vg_petala", "vg_gota", "vg_bola", "vg_raio", "vg_fumo", "vg_faisca", "vg_clarao", "vg_domo", "vg_cortina", "vg_fio", "vg_haste", "vg_semente", "vg_fantasma",
            "sk_relampago", "sk_miolo", "sk_clarao", "sk_fagulha", "sk_labareda", "sk_bola", "sk_vulto", "sk_corrente", "sk_marca", "sk_olho", "sk_nuvem", "sk_rastro", "sk_coluna", "sk_agulha", "sk_dragao",
            "inu_onda", "inu_letra", "inu_cobra", "inu_selo", "inu_veia", "inu_gota", "inu_mega", "inu_poeira",
            "hs_galho", "hs_folha", "hs_lasca", "hs_petala", "hs_polen",
            "td_estalo", "td_vulto", "td_borda", "td_mao", "td_pedra", "td_rolo", "td_vento", "td_pancada", "td_clarao", "td_respingo", "td_raio", "td_miolo",
            "nb_espinho", "nb_mancha", "nb_cometa", "nb_veia", "nb_lasca", "nb_risco", "nb_fio", "nb_prego", "nb_palha",
            "ch_gota", "ch_poeira", "ch_espinho", "ch_lencol", "ch_jato", "ch_bola", "ch_fios", "ch_poca", "ch_orbes", "ch_agulha", "ch_corda", "ch_garra", "ch_cortina", "ch_meteoro", "ch_rabo", "ch_marca",
            "nn_regua", "nn_caco", "nn_fenda", "nn_risco", "nn_corte", "nn_racha", "nn_saia", "nn_pano", "nn_placa", "nn_beira",
            "nr_rasengan", "nr_fita", "nr_uzumaki", "nr_fumo", "nr_lamina", "nr_esfera", "nr_agulha", "nr_folha", "nr_fuuma",
            "ga_corrida", "ga_lencol", "ga_lencolv", "ga_grao", "ga_redemoinho", "ga_saia", "ga_caixao", "ga_onda", "ga_queda", "ga_nuvem", "ga_fita",
            "it_luz", "it_brilho", "it_raio", "it_nucleo", "it_anel", "it_tesoura", "it_costura", "it_sangue", "it_bola", "it_alma", "it_veia", "it_saia", "it_torrao",
            "rg_plateia", "rg_ringue", "rg_corda", "rg_feixe", "rg_letra", "rg_luva",
            "mw_agua", "mw_beirada", "mw_talho", "mw_fio", "mw_esteira", "mw_corte", "mw_vaza", "mw_bainha", "mw_gota", "mw_reflexo", "mw_lamina",
            "kk_veia", "kk_nucleo", "kk_fumo", "kk_caco", "kk_fantasma", "kk_selo", "kk_vortice", "kk_brilho",
            "shk_faixa", "shk_garra", "shk_kunai", "shk_fio", "shk_papel", "shk_fumo", "shk_cinza", "shk_selo", "shk_estrela", "shk_clarao", "shk_mar", "shk_homem", "shk_gota", "shk_farpa",
            "in_clarao", "in_losango", "in_espirito", "in_rastro", "in_cabelo", "in_fio", "in_espiral", "in_novelo", "in_petala", "in_ponto", "in_flor", "in_nuvem", "in_cortina", "in_mao", "in_vidro", "in_corpo", "in_olho",
            "by_rio", "by_veia", "by_solta", "by_esfera", "by_ema", "by_lamina", "by_espada", "by_rastro", "by_onda", "by_flor", "by_talho", "by_risco", "by_raio", "by_parede", "by_asa", "by_coroa",
            "rk_anel", "rk_barras", "rk_branco", "rk_bruma", "rk_caco", "rk_coluna", "rk_cristal", "rk_dupla", "rk_espada", "rk_estaca", "rk_estatua", "rk_fagulha", "rk_feixe", "rk_fita", "rk_flor", "rk_frente", "rk_geada", "rk_halo", "rk_jardim", "rk_laco", "rk_lanca", "rk_manga", "rk_neve", "rk_onda", "rk_orbes", "rk_roda", "rk_saia", "rk_veu"};
    // Whole-screen ones that don't come in a pair of scene and volume.
    private static final String[] AVULSAS = {"au_sai", "cena_aizen", "vol_caixa", "vol_sokatsui", "vol_raikoho", "vol_pressao", "vol_hogyoku", "vol_fragor", "vol_hado99", "vol_kaminari2", "vol_gigante2", "vol_gigante3", "cena_luag5", "cena_gojo", "cena_irrestrito", "cena_vazio", "vol_flash", "vol_irrestrito", "vol_azul", "vol_vermelho", "vol_corte", "vol_anel", "cena_madara", "cena_luffy", "vol_katon", "vol_bola", "vol_olhar", "vol_talho", "vol_agarrao", "vol_grito",
            "cena_saitama", "vol_sa_socos", "vol_sa_normal", "vol_sa_gancho", "vol_sa_chute", "vol_sa_pulo", "vol_sa_counter", "vol_sa_modo", "vol_sa_omni", "vol_sa_mesa", "vol_sa_espirro", "cena_hakai", "vol_esfera", "vol_makima", "makima_cinza", "cena_freeza", "vol_fz_fogo", "vol_fz_fila",
            "cena_hashirama", "vol_hs_terra", "cena_goku", "vol_kame", "cena_vegeta", "cena_sasuke", "cena_ino", "vol_kk_nevoa", "vol_kk_chakra", "cena_todo"};
    // Attributes sit at the same place in every shader, so one mesh works with any of them.
    private static final Object[][] ATTRIBUTES = {{0, "position"}, {1, "normal"}, {2, "uv"}, {3, "aP"}, {3, "aL"}, {3, "aF"}, {3, "aS"}, {3, "aA"}, {3, "aU"},
            {4, "aV"}, {4, "aT"}, {4, "aM"}, {4, "aC"}, {4, "aD"}, {4, "aE"}, {5, "aH"}, {6, "aK"}, {5, "aR"}, {5, "aB"}, {8, "instanceMatrix"},
            {6, "aN"}, {6, "iC"}, {7, "iD"}, {8, "iN"}, {6, "iP"}, {7, "iQ"}, {8, "iM"}, {9, "iA"}, {10, "iB"},
            {3, "aQ"}, {4, "aP2"}, {5, "aN2"}, {4, "aAnc"}, {3, "aAnt"}, {4, "aSeg"}, {5, "aX"}, {6, "iO"}, {8, "iS"}, {8, "iE"}, {9, "iT"}};
    // Each picture has its own texture unit; the 3D noise has one to itself (the game never binds a 3D texture).
    private static final Map<String, Integer> UNITS = Map.ofEntries(Map.entry("uCena", 0), Map.entry("uProf", 1), Map.entry("uAlt", 2), Map.entry("uE", 3), Map.entry("uA", 4), Map.entry("uB", 5), Map.entry("uC", 6),
            Map.entry("uN3", 7), Map.entry("uAtlas", 8), Map.entry("uSkin", 8), Map.entry("uIm", 8), Map.entry("uLuzes", 9), Map.entry("uTorr", 10), Map.entry("uBruma", 5), Map.entry("uBrmT", 6));

    private static final Map<String, Program> PROGRAMS = new HashMap<>();
    private static final Map<String, Integer> TEXTURES = new HashMap<>();
    private static boolean broken;
    private static int noise;
    private static Mesh triangle;

    // foi: what the card already has in it (a program keeps its numbers from one use to the next)
    private record Uniform(String name, int location, int type, int size, float[] foi) {
        Uniform(String name, int location, int type, int size) {
            this(name, location, type, size, new float[1 + size * numeros(type)]);
        }
    }

    private record Program(int id, List<Uniform> uniforms) {
    }

    // Values by the preview's names. Ints too: they are turned back when they are sent.
    static final class Vals {
        private final Map<String, float[]> values = new HashMap<>();

        Vals set(String name, float... v) {
            values.put(name, v);
            return this;
        }

        Vals mat(String name, Matrix4f m) {
            float[] v = values.get(name);
            if (v == null || v.length != 16) {
                v = new float[16];
                values.put(name, v);
            }
            m.get(v);
            return this;
        }

        // the other's numbers go over these
        Vals junta(Vals o) {
            values.putAll(o.values);
            return this;
        }

        float get(String name) {
            float[] v = values.get(name);
            return v == null ? 0 : v[0];
        }

        float[] all(String name) {
            return values.get(name);
        }
    }

    private UltGl() {
    }

    // ---------- shaders ----------

    static boolean ok() {
        return !broken;
    }

    static void falhou() {
        broken = true;
    }

    // One that the card is still working on: asked for, not looked at yet.
    private record Espera(String frag, int v, int f, int id) {
    }

    private static final Map<String, Espera> ESPERAS = new HashMap<>();
    // whether the card compiles on threads of its own and says when it is done
    private static Boolean aoLado;
    private static boolean aquecido;
    private static int vazio;

    // Everything ready before anybody needs it (Stark 2026-12-30: the first attack after an update stopped the game, while the
    // card compiled). With the game still loading, the card gets them all at once and works on them by itself; later (Warm)
    // each one is asked whether it is done and, still out of a world, used once on a tiny picture, as some cards leave the last
    // part for that.
    // carregando: the loading screen is up; otherwise they go one per frame.
    static void warm(boolean carregando) {
        if (aquecido) {
            return;
        }
        aquecido = true;
        List<String[]> all = new ArrayList<>();
        for (String p : PASSES) {
            all.add(new String[] {"tela", p});
        }
        for (String c : CENAS) {
            all.add(new String[] {"tela", "cena_" + c});
            all.add(new String[] {"tela", "vol_" + c});
        }
        for (String v : AVULSAS) {
            all.add(new String[] {"tela", v});
        }
        for (String p : PECAS) {
            all.add(new String[] {p, p});
        }
        long desde = System.nanoTime();
        Warm.add(() -> {
            noise();
            return true;
        });
        int[] falta = {all.size()};
        for (String[] s : all) {
            if (carregando) {
                pedido(s[0], s[1]);
            }
            Warm.add(() -> {
                boolean feito = estreia(s[0], s[1]);
                if (feito && --falta[0] == 0) {
                    BattlegroundsMod.LOGGER.info("{} attack shaders ready after {} ms", all.size(), (System.nanoTime() - desde) / 1_000_000);
                }
                return feito;
            });
        }
        if (carregando) {
            BattlegroundsMod.LOGGER.info("{} attack shaders sent to the card in {} ms", all.size(), (System.nanoTime() - desde) / 1_000_000);
        }
    }

    private static void pedido(String vert, String frag) {
        try {
            ESPERAS.put(frag, pede(vert, frag));
        } catch (Exception e) {
            falha(frag, e);
        }
    }

    // Whether this one is done with.
    private static boolean estreia(String vert, String frag) {
        if (PROGRAMS.containsKey(frag)) {
            return true;
        }
        Espera e = ESPERAS.get(frag);
        if (e == null) {
            pedido(vert, frag);
            return false;
        }
        if (aoLado() && GL20.glGetProgrami(e.id(), KHRParallelShaderCompile.GL_COMPLETION_STATUS_KHR) == GL11.GL_FALSE) {
            return false;
        }
        // the first use can be slow by itself: out of a world only, in the middle of a fight it would be the very stop this avoids
        if (program(vert, frag) == null || Minecraft.getInstance().level != null) {
            return true;
        }
        TextureTarget um = new TextureTarget(2, 2, true, Minecraft.ON_OSX);
        begin();
        try {
            um.bindWrite(true);
            if (use(vert, frag, new Vals(), null)) {
                RenderSystem.disableBlend();
                RenderSystem.disableDepthTest();
                if (vazio == 0) {
                    vazio = GlStateManager._glGenVertexArrays();
                }
                GlStateManager._glBindVertexArray(vazio);
                GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
            }
        } finally {
            end();
            um.destroyBuffers();
        }
        return true;
    }

    private static boolean aoLado() {
        if (aoLado == null) {
            var c = GL.getCapabilities();
            aoLado = c.GL_KHR_parallel_shader_compile || c.GL_ARB_parallel_shader_compile;
            // some of the processor stays for the game
            int fios = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() / 3));
            if (c.GL_KHR_parallel_shader_compile) {
                KHRParallelShaderCompile.glMaxShaderCompilerThreadsKHR(fios);
            } else if (c.GL_ARB_parallel_shader_compile) {
                ARBParallelShaderCompile.glMaxShaderCompilerThreadsARB(fios);
            }
        }
        return aoLado;
    }

    // F3+T: read them again.
    static void reload() {
        for (Program p : PROGRAMS.values()) {
            if (p != null) {
                GlStateManager.glDeleteProgram(p.id());
            }
        }
        PROGRAMS.clear();
        for (Espera e : ESPERAS.values()) {
            larga(e);
        }
        ESPERAS.clear();
        broken = false;
        // (what Warm still had to ask about the old ones finds the new ones)
        aquecido = false;
    }

    private static Program program(String vert, String frag) {
        if (PROGRAMS.containsKey(frag)) {
            return PROGRAMS.get(frag);
        }
        Program made = null;
        try {
            Espera e = ESPERAS.remove(frag);
            made = pronto(e != null ? e : pede(vert, frag));
        } catch (Exception e) {
            falha(frag, e);
        }
        PROGRAMS.put(frag, made);
        return made;
    }

    // One that doesn't compile on this card turns the new look off: the attacks go back to the effects they had.
    private static void falha(String frag, Exception e) {
        broken = true;
        PROGRAMS.put(frag, null);
        BattlegroundsMod.LOGGER.error("The ults' shader {} failed; their sky and light are off", frag, e);
    }

    // Hands it to the card, and asks nothing: any question would wait for the answer.
    private static Espera pede(String vert, String frag) throws java.io.IOException {
        aoLado();
        String tv = texto(vert + ".vsh"), tf = comNevoa(vert, frag, texto(frag + ".fsh"));
        int v = compile(GL20.GL_VERTEX_SHADER, tv), f = compile(GL20.GL_FRAGMENT_SHADER, tf), id = GL20.glCreateProgram();
        GL20.glAttachShader(id, v);
        GL20.glAttachShader(id, f);
        for (Object[] a : ATTRIBUTES) {
            GL20.glBindAttribLocation(id, (Integer) a[0], (String) a[1]);
        }
        GL20.glLinkProgram(id);
        return new Espera(frag, v, f, id);
    }

    private static void larga(Espera e) {
        GL20.glDeleteShader(e.v());
        GL20.glDeleteShader(e.f());
        GL20.glDeleteProgram(e.id());
    }

    private static Program pronto(Espera e) {
        int id = e.id();
        if (GL20.glGetProgrami(id, GL20.GL_LINK_STATUS) == 0) {
            String log = e.frag() + ": " + GL20.glGetShaderInfoLog(e.v()) + GL20.glGetShaderInfoLog(e.f()) + GL20.glGetProgramInfoLog(id);
            larga(e);
            throw new IllegalStateException(log);
        }
        GL20.glDeleteShader(e.v());
        GL20.glDeleteShader(e.f());
        List<Uniform> uniforms = new ArrayList<>();
        int count = GL20.glGetProgrami(id, GL20.GL_ACTIVE_UNIFORMS);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer size = stack.mallocInt(1), type = stack.mallocInt(1);
            for (int i = 0; i < count; i++) {
                String name = GL20.glGetActiveUniform(id, i, size, type);
                int at = GL20.glGetUniformLocation(id, name);
                if (at >= 0) {
                    uniforms.add(new Uniform(name.endsWith("[0]") ? name.substring(0, name.length() - 3) : name, at, type.get(0), size.get(0)));
                }
            }
        }
        return new Program(id, uniforms);
    }

    private static int compile(int kind, String source) {
        int id = GL20.glCreateShader(kind);
        GL20.glShaderSource(id, source);
        GL20.glCompileShader(id);
        return id;
    }

    // Attacks of different people in one place (UltCena.afunda): every volume says where its smoke begins, and every piece drawn
    // after it fades into it instead of showing whole on top. It is put in here, when they are read, so that the shaders taken
    // from the previews stay as they are and the ones still to come have it too.
    private static final java.util.Set<String> PARA = java.util.Set.of("vol_anel", "vol_corte", "vol_makima", "vol_grito"), RASOS = new java.util.HashSet<>();
    // uBruma is small: nine of its points, weighed so that its edge is as soft as the smoke's own (mistura)
    public static final String BRUMA = """

            uniform sampler2D uBruma; uniform vec4 uBrm;
            float bruma_(vec2 q, float d){
              vec2 n=vec2(textureSize(uBruma,0)), x=q*n-.5, i=floor(x+.5), f=x-i; vec2 a=.5*(.5-f)*(.5-f), b=.75-f*f, c=.5*(.5+f)*(.5+f); float k=0.;
              for(int y=-1;y<2;y++) for(int z=-1;z<2;z++){
                vec4 e=texelFetch(uBruma,ivec2(clamp(i+vec2(z,y),vec2(0.),n-1.)),0); if(e.g<=0.||abs(e.b-uBrm.y)<.5) continue;
                k+=(z<0?a.x:z>0?c.x:b.x)*(y<0?a.y:y>0?c.y:b.y)*e.g*(1.-exp(-max(d-e.r,0.)/uBrm.z)); }
              return k*(1.-uBrm.w); }
            """;
    private static final String MAIN = "void main(){", SAIDA = "out vec4 o;";

    private static String comNevoa(String vert, String frag, String s) {
        if (!s.contains(MAIN) || !s.contains(SAIDA)) {
            return s;
        }
        if (PARA.contains(frag)) {
            return s.replace(MAIN, BRUMA + MAIN).replace(":length(wp-uCam);", ":length(wp-uCam); vec4 ne=texture(uBruma,vT); if(uBrm.x>.5&&ne.g>.5&&abs(ne.b-uBrm.y)>.5) cena=min(cena,ne.r+1.);");
        }
        if (frag.startsWith("vol_")) {
            return comFundo(frag, s);
        }
        if (frag.equals("mistura")) {
            return s.replace(MAIN, "void peca_(){") + BRUMA + Luzes.GLSL + """
                    uniform sampler2D uProf;
                    uniform mat4 uBrmI;
                    vec3 onde_(vec2 q){ float d=texture(uProf,q).r; vec4 p=uBrmI*vec4(q*2.-1.,1.,1.); return normalize(p.xyz/p.w)*(d<.9999?d*1000.:-1.); }
                    vec3 lado_(vec3 a, vec3 v, vec3 b){ vec3 x=v-a, y=b-v; bool A=dot(a,v)>0., B=dot(b,v)>0.; return !A&&!B?vec3(0.):!A?y:!B?x:dot(x,x)<dot(y,y)?x:y; }
                    void main(){ peca_(); if(uBrm.x<.5&&uBrmL<.5) return; float d=texture(uProf,vT).r; if(d>=.9999) return; d*=1000.;
                      if(uBrmL>.5){ vec3 v=onde_(vT); vec2 e=2.5/vec2(textureSize(uProf,0));
                        vec3 n=cross(lado_(onde_(vT-vec2(e.x,0.)),v,onde_(vT+vec2(e.x,0.))),lado_(onde_(vT-vec2(0.,e.y)),v,onde_(vT+vec2(0.,e.y)))); float k=length(n);
                        n=k<1e-7?vec3(0.):dot(n,v)>0.?-n/k:n/k; o.rgb+=acende_(o.rgb,luz_(v,n,uBrm.y)*1.3,o.a)*smoothstep(.15,.5,o.a); }
                      if(uBrm.x>.5) o*=1.-bruma_(vT,d); }
                    """;
        }
        if (vert.equals("tela")) {
            return s;
        }
        // the picture behind takes its place little by little; a trace of it stays, or nobody could dodge what is in there
        return s.replace(MAIN, "void peca_(){") + BRUMA + Luzes.GLSL + """
                uniform sampler2D uBrmT; uniform mat4 uBrmI; uniform float uBrmM; uniform vec2 uBrmV;
                void main(){ peca_(); if(uBrmM<.5||uBrm.x<.5&&uBrmL<.5) return; vec2 q=gl_FragCoord.xy/uBrmV; vec4 p=uBrmI*vec4(vec3(q,gl_FragCoord.z)*2.-1.,1.); vec3 v=p.xyz/p.w;
                  if(uBrmL>.5&&fract(uBrmM)<.1){ vec3 n=uBrmM>1.5?face_(v):vec3(0.); o.rgb+=acende_(o.rgb,luz_(v,n,uBrm.y),uBrmM<1.5?o.a:1.); }
                  if(uBrm.x<.5) return;
                  float k=bruma_(q,length(v)); if(uBrmM<1.5) o*=1.-k; else o.rgb=mix(o.rgb,texelFetch(uBrmT,ivec2(gl_FragCoord.xy),0).rgb,k); }
                """;
    }

    // Where the volume begins on each pixel goes in gl_FragDepth, a thousand blocks to the 1: the skin a solid one was hit on, or how
    // far in a cloud already hides a fifth of what is behind it. uEsF: blocks in one of its own units.
    private static String comFundo(String frag, String s) {
        String c = switch (frag) {
            case "vol_azul" -> s.replace("T*=1.-orb.a;", "T*=1.-orb.a; if(orb.a>.2) gFu=min(gFu,te);").replace("T*=1.-a; }", "T*=1.-a; if(T<.8) gFu=min(gFu,t); }");
            case "vol_surra" -> s.replace("A*=1.-orb.a;", "A*=1.-orb.a; if(orb.a>.2) gFu=min(gFu,te);").replace("A*=1.-a; }", "A*=1.-a; if(A<.8) gFu=min(gFu,t); }");
            case "vol_enuma" -> s.replace(" sai(c,a.a*b.a); }", " gFu=min(pa,pb); sai(c,a.a*b.a); }");
            case "vol_irrestrito" -> s.replace("acc+=T*a*c; T*=1.-a; }", "acc+=T*a*c; T*=1.-a; if(T<.8) gFu=min(gFu,t); }").replace("T*=1.-A.a; sai(acc,T); }", "T*=1.-A.a; gFu=min(A.a>.2?tA:1e9,B.a>.2?tB:1e9); sai(acc,T); }");
            case "vol_flecha_divina" -> antes(s, "gFu=te; ");
            default -> s.contains("T*=1.-al;") ? s.replace("T*=1.-al;", "T*=1.-al; if(T<.8) gFu=min(gFu,t);") : s.contains("ac=true") ? antes(s, "gFu=t; ") : s;
        };
        if (c.equals(s)) {
            RASOS.add(frag);
            BattlegroundsMod.LOGGER.warn("The volume {} doesn't say where it begins: other people's attacks show whole on top of it", frag);
            return s;
        }
        return c.replace(SAIDA, SAIDA + " float gFu=1e9;").replace(MAIN, "void peca_(){") + """

                uniform float uEsF;
                void main(){ peca_(); float d=gFu*uEsF; gl_FragDepth=o.a>.02&&d<990.?max(d,0.)/1000.:1.; }
                """;
    }

    private static String antes(String s, String que) {
        int i = s.lastIndexOf("sai(");
        return i < 0 ? s : s.substring(0, i) + que + s.substring(i);
    }

    static boolean temFundo(String frag) {
        return !RASOS.contains(frag);
    }

    // What is drawn now fades into the smoke of anybody but this one, until solta() (or end()). uBrm: whether it does, whose it is, in
    // how many blocks it is gone, how much of it always shows.
    public static final float SOME = 2.2f, SOBRA = .13f;
    private static final float[] BRM = {0, 0, SOME, SOBRA}, BRM_I = new float[16], BRM_M = {0}, BRM_V = {1, 1}, BRM_L = {0};
    private static Runnable retrato;

    // copia: takes the picture as it is, for the solid ones to fade to. It is asked for only when the first of them comes.
    // nevoa: is there any smoke to sink in; luzes: how many lights to look at (Luzes).
    static void afunda(float dono, Matrix4f volta, int w, int h, Runnable copia, boolean nevoa, int luzes) {
        BRM_V[0] = w;
        BRM_V[1] = h;
        BRM[0] = nevoa ? 1 : 0;
        BRM_L[0] = luzes;
        BRM[1] = dono;
        volta.get(BRM_I);
        retrato = copia;
    }

    // What is drawn meanwhile holds numbers, not a picture.
    static void semNevoa(Runnable desenho) {
        float antes = BRM[0], luzes = BRM_L[0];
        BRM[0] = BRM_L[0] = 0;
        desenho.run();
        BRM[0] = antes;
        BRM_L[0] = luzes;
    }

    static void solta() {
        BRM[0] = BRM_L[0] = 0;
        retrato = null;
    }

    private static String texto(String file) throws java.io.IOException {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "fx/ult/" + file))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    // ---------- drawing ----------

    // A picture for a sampler, by name, until it is changed.
    static void texture(String name, int id) {
        TEXTURES.put(name, id);
    }

    private static boolean use(String vert, String frag, Vals common, Vals own) {
        Program p = program(vert, frag);
        if (p == null) {
            return false;
        }
        GlStateManager._glUseProgram(p.id());
        for (Uniform u : p.uniforms()) {
            if (u.type() == GL20.GL_SAMPLER_2D || u.type() == GL20.GL_SAMPLER_3D) {
                int unit = UNITS.getOrDefault(u.name(), 0);
                if (u.foi()[0] == 0) {
                    u.foi()[0] = 1;
                    GL20.glUniform1i(u.location(), unit);
                }
                RenderSystem.activeTexture(GL13.GL_TEXTURE0 + unit);
                if (u.type() == GL20.GL_SAMPLER_3D) {
                    GL11.glBindTexture(GL12.GL_TEXTURE_3D, noise());
                } else {
                    // a picture of this act's own goes in its numbers
                    float[] dela = u.name().equals("uTorr") ? common.all("uTorr") : u.name().equals("uIm") && own != null ? own.all("uIm") : null;
                    GlStateManager._bindTexture(dela != null ? (int) dela[0] : TEXTURES.getOrDefault(u.name(), 0));
                }
                continue;
            }
            float[] v = u.name().startsWith("uBrm") ? bruma(u.name()) : own == null ? null : own.all(u.name());
            if (v == null) {
                v = common.all(u.name());
            }
            send(u, v);
        }
        return true;
    }

    private static float[] bruma(String nome) {
        return switch (nome) {
            case "uBrm" -> BRM;
            case "uBrmI" -> BRM_I;
            case "uBrmV" -> BRM_V;
            case "uBrmL" -> BRM_L;
            case "uBrmP" -> Luzes.P;
            case "uBrmC" -> Luzes.C;
            default -> BRM_M;
        };
    }

    private static final float[] ZERO = new float[64];

    private static int numeros(int type) {
        return switch (type) {
            case GL20.GL_FLOAT_VEC2 -> 2;
            case GL20.GL_FLOAT_VEC3 -> 3;
            case GL20.GL_FLOAT_VEC4 -> 4;
            case GL20.GL_FLOAT_MAT4 -> 16;
            default -> 1;
        };
    }

    private static void send(Uniform u, float[] v) {
        int n = numeros(u.type());
        if (v == null || v.length < n) {
            v = ZERO;
        }
        int many = u.type() == GL11.GL_INT ? 1 : Math.max(1, Math.min(u.size(), v.length / n));
        // most of them are the same from one mesh to the next: those aren't sent again
        float[] foi = u.foi();
        if (foi[0] >= many && Arrays.equals(foi, 1, 1 + many * n, v, 0, many * n)) {
            return;
        }
        System.arraycopy(v, 0, foi, 1, many * n);
        foi[0] = Math.max(foi[0], many);
        if (u.type() == GL11.GL_INT) {
            GL20.glUniform1i(u.location(), Math.round(v[0]));
            return;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer b = stack.mallocFloat(many * n);
            b.put(v, 0, many * n).flip();
            switch (u.type()) {
                case GL20.GL_FLOAT_VEC2 -> GL20.glUniform2fv(u.location(), b);
                case GL20.GL_FLOAT_VEC3 -> GL20.glUniform3fv(u.location(), b);
                case GL20.GL_FLOAT_VEC4 -> GL20.glUniform4fv(u.location(), b);
                case GL20.GL_FLOAT_MAT4 -> GL20.glUniformMatrix4fv(u.location(), false, b);
                default -> GL20.glUniform1fv(u.location(), b);
            }
        }
    }

    // One pass over the whole of the target that is bound now.
    static void screen(String frag, Vals common, Vals own, boolean blend) {
        screen(frag, common, own, blend, false);
    }

    // depth: the pass says how deep each pixel is too (gl_FragDepth).
    static void screen(String frag, Vals common, Vals own, boolean blend, boolean depth) {
        screen(frag, common, own, blend, depth, GL11.GL_ALWAYS);
    }

    static void screen(String frag, Vals common, Vals own, boolean blend, boolean depth, int func) {
        if (!use("tela", frag, common, own)) {
            return;
        }
        if (depth) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(func);
        } else {
            RenderSystem.disableDepthTest();
        }
        RenderSystem.depthMask(depth);
        if (blend) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        } else {
            RenderSystem.disableBlend();
        }
        if (triangle == null) {
            triangle = new Mesh(new int[] {0, 1, 2}).data(0, 3, -1, -1, 0, 3, -1, 0, -1, 3, 0);
        }
        triangle.draw(0);
        if (depth) {
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
        }
    }

    // A mesh in the world. count: how many copies of it (0 = it has no instances).
    static void mesh(String shader, Mesh mesh, int count, int mode, Vals common, Vals own) {
        alheia(shader, mode, common, own, () -> mesh.draw(count));
    }

    // The same with a mesh that isn't one of ours (a sculpture's part): desenho binds it and draws it.
    static void alheia(String shader, int mode, Vals common, Vals own, Runnable desenho) {
        // 1: added or laid over, it thins out; 2: solid, it turns into what is behind; what shows through everything stays whole
        BRM_M[0] = mode == ATRAS || mode == FRENTE || mode == FUNDURA ? 0 : mode == SOMA ? 1.25f : mode == ALFA || mode == VEU || mode == DUAS || mode == VERSO || mode == ANVERSO ? 1 : 2;
        if (BRM[0] > 0 && BRM_M[0] > 1.5f && retrato != null) {
            retrato.run();
            retrato = null;
        }
        if (!use(shader, shader, common, own)) {
            return;
        }
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(mode == ATRAS ? GL11.GL_GREATER : mode == FRENTE ? GL11.GL_ALWAYS : GL11.GL_LEQUAL);
        boolean solida = mode == SOLIDA || mode == CONTORNO || mode == FUNDO || mode == PUXA || mode == COLA || mode == FUNDURA;
        if (mode == FUNDURA) {
            RenderSystem.colorMask(false, false, false, false);
        }
        RenderSystem.depthMask(solida || mode == VEU);
        if (solida) {
            RenderSystem.disableBlend();
        } else {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE,
                    mode == SOMA ? GlStateManager.DestFactor.ONE : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        }
        boolean umLado = mode == CONTORNO || mode == FUNDO || mode == DUAS || mode == VERSO || mode == ANVERSO;
        if (umLado) {
            RenderSystem.enableCull();
        }
        if (mode == DUAS) {
            GL11.glCullFace(GL11.GL_FRONT);
            desenho.run();
            GL11.glCullFace(GL11.GL_BACK);
        }
        if (mode == FUNDO || mode == VERSO) {
            GL11.glCullFace(GL11.GL_FRONT);
        } else if (mode == PUXA || mode == COLA) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(mode == COLA ? -.2f : -4, mode == COLA ? -14 : -4);
        }
        desenho.run();
        if (mode == FUNDURA) {
            RenderSystem.colorMask(true, true, true, true);
        }
        if (umLado) {
            RenderSystem.disableCull();
        }
        if (mode == FUNDO || mode == VERSO) {
            GL11.glCullFace(GL11.GL_BACK);
        } else if (mode == PUXA || mode == COLA) {
            RenderSystem.polygonOffset(0, 0);
            RenderSystem.disablePolygonOffset();
        }
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
    }

    static void begin() {
        RenderSystem.assertOnRenderThread();
        RenderSystem.disableCull();
    }

    static void end() {
        solta();
        GlStateManager._glUseProgram(0);
        GlStateManager._glBindVertexArray(0);
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        RenderSystem.activeTexture(GL13.GL_TEXTURE0 + UNITS.get("uN3"));
        GL11.glBindTexture(GL12.GL_TEXTURE_3D, 0);
        for (int unit = 0; unit < 11; unit++) {
            RenderSystem.activeTexture(GL13.GL_TEXTURE0 + unit);
            GlStateManager._bindTexture(0);
        }
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        BufferUploader.invalidate();
        // the game remembers which shader was on: this makes it ask for its own again
        net.minecraft.client.renderer.ShaderInstance used = RenderSystem.getShader();
        if (used != null) {
            used.clear();
        }
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    // ---------- pictures to draw on ----------

    // A target with half-float color, so light over 1 isn't lost before the glow.
    public static TextureTarget fit(TextureTarget target, int w, int h, boolean depth) {
        w = Math.max(2, w);
        h = Math.max(2, h);
        if (target != null && target.width == w && target.height == h) {
            return target;
        }
        if (target == null) {
            target = new TextureTarget(w, h, depth, Minecraft.ON_OSX);
        } else {
            target.resize(w, h, Minecraft.ON_OSX);
        }
        target.setFilterMode(GL11.GL_LINEAR);
        GlStateManager._bindTexture(target.getColorTextureId());
        GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_RGBA16F, w, h, 0, GL11.GL_RGBA, GL11.GL_FLOAT, null);
        GlStateManager._bindTexture(0);
        return target;
    }

    // The colours of one into another of the same size.
    static void copia(com.mojang.blaze3d.pipeline.RenderTarget de, com.mojang.blaze3d.pipeline.RenderTarget para) {
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, de.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, para.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, de.width, de.height, 0, 0, para.width, para.height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
    }

    // One number per pixel, exact (the height map).
    static int floats(int size) {
        int id = GlStateManager._genTexture();
        GlStateManager._bindTexture(id);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 0);
        GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_R32F, size, size, 0, GL11.GL_RED, GL11.GL_FLOAT, null);
        GlStateManager._bindTexture(0);
        return id;
    }

    // A map read between its points instead of at each of them.
    static void lisa(int texture) {
        GlStateManager._bindTexture(texture);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GlStateManager._bindTexture(0);
    }

    static void apaga(int texture) {
        GlStateManager._deleteTexture(texture);
    }

    static void rows(int texture, int size, int from, int many, float[] data) {
        GlStateManager._bindTexture(texture);
        unpack();
        FloatBuffer b = MemoryUtil.memAllocFloat(size * many);
        b.put(data, from * size, size * many).flip();
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, from, size, many, GL11.GL_RED, GL11.GL_FLOAT, b);
        MemoryUtil.memFree(b);
        GlStateManager._bindTexture(0);
    }

    // Four numbers per pixel, exact: what a shader reads by place (LuaPele: where each cut passes).
    static int fita(int w, int h) {
        int id = floats(1);
        GlStateManager._bindTexture(id);
        GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_RGBA32F, w, h, 0, GL11.GL_RGBA, GL11.GL_FLOAT, null);
        GlStateManager._bindTexture(0);
        return id;
    }

    // The piece x, y, w, h of it again, from the whole picture (largura pixels wide) in dado.
    static void fita(int texture, int largura, int x, int y, int w, int h, FloatBuffer dado) {
        GlStateManager._bindTexture(texture);
        unpack();
        GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, largura);
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, x, y, w, h, GL11.GL_RGBA, GL11.GL_FLOAT, dado.slice((y * largura + x) * 4, dado.capacity() - (y * largura + x) * 4));
        GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GlStateManager._bindTexture(0);
    }

    static void larga(int texture) {
        if (texture != 0) {
            GlStateManager._deleteTexture(texture);
        }
    }

    // the game leaves these as its last upload wanted them
    private static void unpack() {
        GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 4);
    }

    // The previews' noise (fx.js ruido3): 48 cubed, 8 cells a turn, four independent channels, no seam.
    private static int noise() {
        if (noise != 0) {
            return noise;
        }
        int n = 48, c = 8;
        Sorte r = new Sorte(4242);
        float[][][] g = new float[4][c * c * c][];
        for (int q = 0; q < 4; q++) {
            for (int i = 0; i < c * c * c; i++) {
                double y = r.d() * 2 - 1, a = r.d() * 6.283, s = Math.sqrt(1 - y * y);
                g[q][i] = new float[] {(float) (Math.cos(a) * s), (float) y, (float) (Math.sin(a) * s)};
            }
        }
        int[] a = new int[n], b = new int[n];
        float[] d = new float[n], f = new float[n];
        for (int i = 0; i < n; i++) {
            float x = i * c / (float) n;
            a[i] = (int) x;
            b[i] = (a[i] + 1) % c;
            d[i] = x - a[i];
            f[i] = d[i] * d[i] * d[i] * (d[i] * (d[i] * 6 - 15) + 10);
        }
        ByteBuffer out = MemoryUtil.memAlloc(n * n * n * 4);
        float[] v = new float[8];
        for (int k = 0; k < n; k++) {
            for (int j = 0; j < n; j++) {
                for (int i = 0; i < n; i++) {
                    for (int q = 0; q < 4; q++) {
                        for (int o = 0; o < 8; o++) {
                            int ox = o & 1, oy = o >> 1 & 1, oz = o >> 2;
                            float[] h = g[q][(ox == 0 ? a[i] : b[i]) + c * ((oy == 0 ? a[j] : b[j]) + c * (oz == 0 ? a[k] : b[k]))];
                            v[o] = h[0] * (d[i] - ox) + h[1] * (d[j] - oy) + h[2] * (d[k] - oz);
                        }
                        float x0 = v[0] + (v[1] - v[0]) * f[i], x1 = v[2] + (v[3] - v[2]) * f[i], x2 = v[4] + (v[5] - v[4]) * f[i], x3 = v[6] + (v[7] - v[6]) * f[i];
                        float y0 = x0 + (x1 - x0) * f[j], y1 = x2 + (x3 - x2) * f[j];
                        out.put((byte) (int) Math.max(0, Math.min(255, 127.5f + (y0 + (y1 - y0) * f[k]) * 165)));
                    }
                }
            }
        }
        out.flip();
        noise = GL11.glGenTextures();
        GL11.glBindTexture(GL12.GL_TEXTURE_3D, noise);
        for (int p : new int[] {GL11.GL_TEXTURE_WRAP_S, GL11.GL_TEXTURE_WRAP_T, GL12.GL_TEXTURE_WRAP_R}) {
            GL11.glTexParameteri(GL12.GL_TEXTURE_3D, p, GL11.GL_REPEAT);
        }
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL12.GL_TEXTURE_3D, GL12.GL_TEXTURE_MAX_LEVEL, 0);
        unpack();
        GlStateManager._pixelStore(GL12.GL_UNPACK_SKIP_IMAGES, 0);
        GlStateManager._pixelStore(GL12.GL_UNPACK_IMAGE_HEIGHT, 0);
        GL12.glTexImage3D(GL12.GL_TEXTURE_3D, 0, GL11.GL_RGBA8, n, n, n, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, out);
        MemoryUtil.memFree(out);
        return noise;
    }

    // The previews' dice (mundo.js semente): the same seed gives the same throw on the page and here.
    static final class Sorte {
        private int s;

        Sorte(int seed) {
            s = seed;
        }

        // Another one that goes on from where this one is.
        Sorte igual() {
            return new Sorte(s);
        }

        double d() {
            s += 0x6D2B79F5;
            int t = (s ^ s >>> 15) * (1 | s);
            t = t + (t ^ t >>> 7) * (61 | t) ^ t;
            return ((t ^ t >>> 14) & 0xFFFFFFFFL) / 4294967296.0;
        }

        float f() {
            return (float) d();
        }
    }

    // ---------- meshes ----------

    static final class Mesh {
        private final int[] index;
        private final Map<Integer, Buffer> buffers = new HashMap<>();
        private int vao, ibo;
        private boolean outras;
        // how many of the indices to draw, from the first (-1 = all)
        int usa = -1;

        private static final class Buffer {
            int size, id;
            boolean instance, dirty, dynamic;
            float[] data;
            int floats;
        }

        Mesh(int[] index) {
            this.index = index;
        }

        Mesh data(int location, int size, float... values) {
            Buffer b = buffers.computeIfAbsent(location, k -> new Buffer());
            b.size = size;
            b.data = values;
            b.floats = values.length;
            b.dirty = true;
            return this;
        }

        // The shape's own numbers, for another mesh with other copies of it.
        float[] pontos() {
            return buffers.get(0).data;
        }

        int[] faces() {
            return index;
        }

        // One value per copy instead of per vertex. size 16 = a matrix.
        Mesh each(int location, int size, float... values) {
            data(location, size, values);
            buffers.get(location).instance = true;
            return this;
        }

        // Moves every point of the shape once, before it is drawn.
        Mesh molda(java.util.function.Consumer<float[]> muda) {
            float[] p = buffers.get(0).data, q = new float[3];
            for (int i = 0; i < p.length; i += 3) {
                System.arraycopy(p, i, q, 0, 3);
                muda.accept(q);
                System.arraycopy(q, 0, p, i, 3);
            }
            return this;
        }

        // The same array with new numbers in it, the first floats of them.
        void change(int location, int floats) {
            Buffer b = buffers.get(location);
            b.dynamic = true;
            b.dirty = true;
            b.floats = floats;
        }

        // Its faces are others now, this many of the same array.
        void muda(int quantos) {
            usa = quantos;
            outras = true;
        }

        // Puts it on the card ahead of its first use.
        void sobe() {
            if (vao == 0) {
                manda();
                GlStateManager._glBindVertexArray(0);
                BufferUploader.invalidate();
            }
        }

        void draw(int count) {
            manda();
            int quantos = usa < 0 ? index.length : Math.min(usa, index.length);
            if (count > 0) {
                GL31.glDrawElementsInstanced(GL11.GL_TRIANGLES, quantos, GL11.GL_UNSIGNED_INT, 0L, count);
            } else {
                GL11.glDrawElements(GL11.GL_TRIANGLES, quantos, GL11.GL_UNSIGNED_INT, 0L);
            }
        }

        private void manda() {
            if (vao == 0) {
                vao = GlStateManager._glGenVertexArrays();
                ibo = GlStateManager._glGenBuffers();
                GlStateManager._glBindVertexArray(vao);
                mandaFaces();
            } else {
                GlStateManager._glBindVertexArray(vao);
                if (outras) {
                    mandaFaces();
                }
            }
            for (Map.Entry<Integer, Buffer> e : buffers.entrySet()) {
                Buffer b = e.getValue();
                if (!b.dirty) {
                    continue;
                }
                boolean fresh = b.id == 0;
                if (fresh) {
                    b.id = GlStateManager._glGenBuffers();
                }
                GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, b.id);
                FloatBuffer f = MemoryUtil.memAllocFloat(Math.max(1, b.floats));
                f.put(b.data, 0, b.floats).flip();
                GL15.glBufferData(GL15.GL_ARRAY_BUFFER, f, b.dynamic ? GL15.GL_STREAM_DRAW : GL15.GL_STATIC_DRAW);
                MemoryUtil.memFree(f);
                b.dirty = false;
                if (fresh) {
                    int parts = b.size == 16 ? 4 : 1, each = b.size / parts;
                    for (int i = 0; i < parts; i++) {
                        int at = e.getKey() + i;
                        GL20.glEnableVertexAttribArray(at);
                        GL20.glVertexAttribPointer(at, each, GL11.GL_FLOAT, false, b.size * 4, i * each * 4L);
                        if (b.instance) {
                            divisor(at);
                        }
                    }
                }
            }
        }

        private void mandaFaces() {
            GlStateManager._glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, ibo);
            int n = outras ? usa : index.length;
            IntBuffer ib = MemoryUtil.memAllocInt(Math.max(1, n));
            ib.put(index, 0, n).flip();
            GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, ib, outras ? GL15.GL_STREAM_DRAW : GL15.GL_STATIC_DRAW);
            MemoryUtil.memFree(ib);
            outras = false;
        }

        private static void divisor(int at) {
            if (GL.getCapabilities().OpenGL33) {
                GL33.glVertexAttribDivisor(at, 1);
            } else {
                ARBInstancedArrays.glVertexAttribDivisorARB(at, 1);
            }
        }

        // An attack that is over gives its buffers back.
        void free() {
            for (Buffer b : buffers.values()) {
                if (b.id != 0) {
                    GlStateManager._glDeleteBuffers(b.id);
                    b.id = 0;
                    b.dirty = true;
                }
            }
            if (vao != 0) {
                GlStateManager._glDeleteBuffers(ibo);
                GlStateManager._glDeleteVertexArrays(vao);
                vao = 0;
            }
        }
    }

    static Mesh quad() {
        return new Mesh(new int[] {0, 1, 2, 0, 2, 3}).data(0, 3, -1, -1, 0, 1, -1, 0, 1, 1, 0, -1, 1, 0).data(2, 2, 0, 0, 1, 0, 1, 1, 0, 1);
    }

    static Mesh cube() {
        float[] p = new float[24];
        for (int i = 0; i < 8; i++) {
            p[i * 3] = (i & 1) - .5f;
            p[i * 3 + 1] = (i >> 1 & 1) - .5f;
            p[i * 3 + 2] = (i >> 2) - .5f;
        }
        return new Mesh(new int[] {0, 2, 1, 1, 2, 3, 4, 5, 6, 5, 7, 6, 0, 1, 4, 1, 5, 4, 2, 6, 3, 3, 6, 7, 0, 4, 2, 2, 4, 6, 1, 3, 5, 3, 7, 5}).data(0, 3, p);
    }

    static Mesh sphere(int w, int h) {
        float[] p = new float[(w + 1) * (h + 1) * 3];
        int[] ix = new int[w * h * 6];
        int o = 0, q = 0;
        for (int j = 0; j <= h; j++) {
            for (int i = 0; i <= w; i++) {
                double u = i / (double) w * Math.PI * 2, v = j / (double) h * Math.PI;
                p[o++] = (float) (-Math.cos(u) * Math.sin(v));
                p[o++] = (float) Math.cos(v);
                p[o++] = (float) (Math.sin(u) * Math.sin(v));
                if (i < w && j < h) {
                    int a = j * (w + 1) + i, b = a + w + 1;
                    ix[q++] = a;
                    ix[q++] = b;
                    ix[q++] = a + 1;
                    ix[q++] = b;
                    ix[q++] = b + 1;
                    ix[q++] = a + 1;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // A flat disk on the ground.
    static Mesh disk(int n) {
        float[] p = new float[(n + 2) * 3];
        int[] ix = new int[n * 3];
        for (int i = 0; i <= n; i++) {
            double a = i / (double) n * Math.PI * 2;
            p[i * 3 + 3] = (float) Math.cos(a);
            p[i * 3 + 5] = (float) Math.sin(a);
            if (i < n) {
                ix[i * 3 + 1] = i + 1;
                ix[i * 3 + 2] = i + 2;
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // An open cylinder of radius 1 and height 1, v going up.
    static Mesh tube(int w, int h) {
        float[] p = new float[(w + 1) * (h + 1) * 3], uv = new float[(w + 1) * (h + 1) * 2];
        int[] ix = new int[w * h * 6];
        int q = 0;
        for (int j = 0; j <= h; j++) {
            for (int i = 0; i <= w; i++) {
                int o = j * (w + 1) + i;
                double a = i / (double) w * Math.PI * 2;
                p[o * 3] = (float) Math.sin(a);
                p[o * 3 + 1] = j / (float) h - .5f;
                p[o * 3 + 2] = (float) Math.cos(a);
                uv[o * 2] = i / (float) w;
                uv[o * 2 + 1] = j / (float) h;
                if (i < w && j < h) {
                    ix[q++] = o;
                    ix[q++] = o + 1;
                    ix[q++] = o + w + 1;
                    ix[q++] = o + 1;
                    ix[q++] = o + w + 2;
                    ix[q++] = o + w + 1;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(2, 2, uv);
    }

    // A round ball of even triangles. rock: dented like the previews' meteor.
    static Mesh ball(int detail, boolean rock) {
        double t = (1 + Math.sqrt(5)) / 2;
        double[][] v = {{-1, t, 0}, {1, t, 0}, {-1, -t, 0}, {1, -t, 0}, {0, -1, t}, {0, 1, t}, {0, -1, -t}, {0, 1, -t}, {t, 0, -1}, {t, 0, 1}, {-t, 0, -1}, {-t, 0, 1}};
        int[] faces = {0, 11, 5, 0, 5, 1, 0, 1, 7, 0, 7, 10, 0, 10, 11, 1, 5, 9, 5, 11, 4, 11, 10, 2, 10, 7, 6, 7, 1, 8, 3, 9, 4, 3, 4, 2, 3, 2, 6, 3, 6, 8, 3, 8, 9,
                4, 9, 5, 2, 4, 11, 6, 2, 10, 8, 6, 7, 9, 8, 1};
        int n = detail + 1, per = (n + 1) * (n + 2) / 2, o = 0, q = 0;
        float[] p = new float[20 * per * 3];
        int[] ix = new int[20 * n * n * 3];
        for (int f = 0; f < 20; f++) {
            double[] a = v[faces[f * 3]], b = v[faces[f * 3 + 1]], c = v[faces[f * 3 + 2]];
            int base = f * per;
            for (int i = 0; i <= n; i++) {
                for (int j = 0; j <= n - i; j++) {
                    double wb = i / (double) n, wc = j / (double) n, wa = 1 - wb - wc;
                    double x = a[0] * wa + b[0] * wb + c[0] * wc, y = a[1] * wa + b[1] * wb + c[1] * wc, z = a[2] * wa + b[2] * wb + c[2] * wc, l = Math.sqrt(x * x + y * y + z * z);
                    x /= l;
                    y /= l;
                    z /= l;
                    double k = rock ? 1 + .1 * (fbm(x * 2.2 + 5, y * 2.2 + z * 1.7) - .5) + .05 * (fbm(z * 6 + 9, x * 6 - y * 5) - .5) : 1;
                    p[o++] = (float) (x * k);
                    p[o++] = (float) (y * k);
                    p[o++] = (float) (z * k);
                    if (i < n && j < n - i) {
                        int row = n - i + 1, at = base + i * (n + 1) - i * (i - 1) / 2 + j;
                        ix[q++] = at;
                        ix[q++] = at + row;
                        ix[q++] = at + 1;
                        if (j < n - i - 1) {
                            ix[q++] = at + 1;
                            ix[q++] = at + row;
                            ix[q++] = at + row + 1;
                        }
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, p.clone());
    }

    static double hash(double x, double z) {
        double v = Math.sin(x * 127.1 + z * 311.7) * 43758.5453;
        return v - Math.floor(v);
    }

    private static double value(double x, double z) {
        double a = Math.floor(x), b = Math.floor(z), u = x - a, w = z - b;
        u = u * u * (3 - 2 * u);
        w = w * w * (3 - 2 * w);
        double h0 = hash(a, b), h1 = hash(a + 1, b), h2 = hash(a, b + 1), h3 = hash(a + 1, b + 1);
        return h0 + (h1 - h0) * u + (h2 - h0) * w + (h0 - h1 - h2 + h3) * u * w;
    }

    static double fbm(double x, double z) {
        return value(x, z) * .55 + value(x * 2.1 + 9, z * 2.1) * .3 + value(x * 4.3, z * 4.3 + 5) * .15;
    }
}
