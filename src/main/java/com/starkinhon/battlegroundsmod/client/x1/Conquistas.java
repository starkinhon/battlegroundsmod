// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.OURO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.VERM;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.lwjgl.glfw.GLFW;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.client.ProezasScreen;
import com.starkinhon.battlegroundsmod.client.SkillIcons;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.livro.Tela;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.power.Tiers;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

// The mod's achievements (preview conquistas.js, approved by Stark 2026-12-31): a wall where each one is a poster. What is
// done shows in color, what is missing is a shape in the dark. Souls = one poster each and its ladder of techniques; targets =
// wanted posters, crossed when beaten; tiers = the stairs from Human to God; techniques = who teaches each one; exploration =
// postcards. The other tabs (Minecraft's and other mods') stay in ProezasScreen, one button away.
public final class Conquistas extends Folha implements ClientAdvancements.Listener {
    private static final List<String> PAGS = List.of("almas", "alvos", "tiers", "tecnicas", "exploracao");
    // nothing in the game gives these yet
    private static final Set<String> SEM = Set.of("tecnicas/tecnica_shunpo", "tecnicas/tecnica_marca_cacador", "exploracao/sala_tempo");
    // universe, color, where its row starts on the wall
    private record Fila(String uni, int[] r, int x, int linha) {
    }

    private static final List<Fila> FILAS = List.of(new Fila("dragonball", Alma.rampa(36, .7f), 16, 0), new Fila("demonslayer", Alma.rampa(290, .7f), 388, 0),
            new Fila("naruto", Alma.rampa(205, .7f), 16, 1), new Fila("jujutsu", Alma.rampa(276, .7f), 16, 2), new Fila("bleach", Alma.rampa(190, .7f), 16, 3),
            new Fila("outros", Alma.rampa(50, .7f), 176, 3));

    private record Mestre(String id, String quem, int giro, Poses.P pose) {
    }

    private static final List<Mestre> MESTRES = List.of(
            new Mestre("tecnica_voo", "npc_gohan", 14, Poses.pose("sobe 0 5 0, t 10 0 0, c 3 8 0, bd -12 15 -3, be 12 15 -3, pd -2 1 -3, pe 2 3 -4")),
            new Mestre("tecnica_kaioh", "npc_kaioh", -12, Poses.GUARDA), new Mestre("tecnica_marca_majin", "dabura", 8, Poses.corpo("pain")),
            new Mestre("tecnica_controle_energia", "npc_kakashi", -14, Poses.corpo("gojo")),
            new Mestre("tecnica_modo_sabio", "npc_jiraiya", 12, Poses.pose("t 4 0 0, c 3 8 0, bd -1.2 17 6, be 1.2 17 6, pd -3.2 0 1.6, pe 3.2 0 -1.6")),
            new Mestre("tecnica_reversao", "npc_shoko", -8, Cena.falando(600, 1)), new Mestre("todas_tecnicas", "", 0, Poses.CALMO));
    private static final Map<String, String> POSTAL = Map.of("biomas_dragonball", "terras", "biomas_naruto", "floresta", "biomas_jujutsu", "kyoto2", "namek", "namek",
            "sete_esferas", "deserto", "shenlong", "terras2", "missoes_bulma", "mar", "arsenal", "makima");
    private static final int W = 61, H = 69;

    // Kept while the game runs: the page, and whether the last thing seen was the other tabs.
    private static int pag;
    private static boolean outras;

    private final ClientAdvancements adv;
    private final Map<ResourceLocation, AdvancementProgress> feito = new HashMap<>();
    private final Map<String, Tela> cinzas = new HashMap<>();
    private final Dono eu = Dono.eu();
    private final Cena c = new Cena(a);
    private Tela parede;
    private X1Arte.Ficha aberta;
    private float abriu;
    private boolean pronta;

    private record Dica(String t, String s, float x, float y, int[] r, AdvancementNode n) {
    }

    private Dica dica;

    private Conquistas(ClientAdvancements adv) {
        super(Component.translatable("screen.soulsbattlegrounds.conquistas"));
        this.adv = adv;
    }

    // What opens in place of Minecraft's screen: the wall, or the other tabs if that is where the player was.
    public static net.minecraft.client.gui.screens.Screen abre(ClientAdvancements adv) {
        if (adv.getTree().get(rl("almas/root")) == null) {
            return new ProezasScreen(adv);
        }
        return outras ? new ProezasScreen(adv) : new Conquistas(adv);
    }

    public static void troca(ClientAdvancements adv, boolean paraOutras) {
        outras = paraOutras;
        net.minecraft.client.Minecraft.getInstance().setScreen(abre(adv));
    }

    private static ResourceLocation rl(String k) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, k);
    }

    private static String tr(String k, Object... o) {
        return I18n.get("screen.soulsbattlegrounds.conquistas." + k, o);
    }

    // ---------------------------------------------------------------- what is done

    private AdvancementNode no(String k) {
        AdvancementNode n = adv.getTree().get(rl(k));
        return n == null || n.holder().value().display().isEmpty() ? null : n;
    }

    private boolean ok(String k) {
        AdvancementProgress p = feito.get(rl(k));
        return p != null && p.isDone();
    }

    private static DisplayInfo cara(AdvancementNode n) {
        return n.holder().value().display().orElseThrow();
    }

    private static String nome(AdvancementNode n) {
        return Alma.limpa(cara(n).getTitle().getString());
    }

    private static String texto(AdvancementNode n) {
        String s = Alma.limpa(cara(n).getDescription().getString());
        return s.isEmpty() || s.endsWith(".") || s.endsWith("!") ? s : s + ".";
    }

    // {done, all} of a page.
    private int[] conta(String pg) {
        int[] r = new int[2];
        AdvancementNode raiz = no(pg + "/root");
        if (raiz != null) {
            soma(raiz, r, true);
        }
        return r;
    }

    private void soma(AdvancementNode n, int[] r, boolean raiz) {
        String k = n.holder().id().getPath();
        if (!raiz && n.holder().value().display().isPresent() && (!SEM.contains(k) || ok(k))) {
            r[1]++;
            r[0] += ok(k) ? 1 : 0;
        }
        n.children().forEach(q -> soma(q, r, false));
    }

    // {done, all} of the parts of one achievement.
    private int[] partes(AdvancementNode n) {
        AdvancementProgress p = feito.get(n.holder().id());
        int f = 0, t = 0;
        if (p != null) {
            for (String ignored : p.getCompletedCriteria()) {
                f++;
            }
            for (String ignored : p.getRemainingCriteria()) {
                t++;
            }
        }
        return new int[] {f, f + t};
    }

    // Who is on a row, from the first to the last.
    private List<String> fila(String uni) {
        List<String> l = new ArrayList<>();
        AdvancementNode n = no("alvos/" + uni);
        if (n != null) {
            n.children().forEach(q -> desce(q, l));
        }
        return l;
    }

    private void desce(AdvancementNode n, List<String> l) {
        String k = n.holder().id().getPath();
        if (k.contains("bestiario")) {
            return;
        }
        l.add(k.substring(6));
        n.children().forEach(q -> desce(q, l));
    }

    // The parts carry their English names (other mods list them): the same thing in the player's language.
    private static Map<String, String> chaves;

    private static String traduz(String s) {
        if (chaves == null) {
            chaves = new HashMap<>();
            try (var in = net.minecraft.client.Minecraft.getInstance().getResourceManager().open(rl("lang/en_us.json"))) {
                JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (String de : List.of("", "technique.", "power.", "item.", "biome.", "entity.")) {
                    o.entrySet().forEach(e -> {
                        if (e.getKey().startsWith(de)) {
                            chaves.put(e.getValue().getAsString(), e.getKey());
                        }
                    });
                }
            } catch (java.io.IOException | IllegalStateException e) {
                BattlegroundsMod.LOGGER.error("en_us.json", e);
            }
        }
        String k = chaves.get(s), mob = "entity.soulsbattlegrounds." + s;
        return Alma.limpa(k != null ? I18n.get(k) : I18n.exists(mob) ? I18n.get(mob) : s);
    }

    // ---------------------------------------------------------------- screen

    @Override
    protected void init() {
        super.init();
        adv.setListener(this);
        if (!pronta) {
            pronta = true;
            a.toca("folha", -8);
            avisaServidor();
        }
    }

    private void avisaServidor() {
        AdvancementNode n = no(PAGS.get(pag) + "/root");
        if (n != null) {
            adv.setSelectedTab(n.holder(), true);
        }
    }

    @Override
    public void removed() {
        adv.setListener(null);
        var rede = net.minecraft.client.Minecraft.getInstance().getConnection();
        if (rede != null) {
            rede.send(ServerboundSeenAdvancementsPacket.closedScreen());
        }
        if (parede != null) {
            parede.fecha();
            parede = null;
        }
        cinzas.values().forEach(Tela::fecha);
        cinzas.clear();
        super.removed();
    }

    private void vai(int i) {
        if (i == pag) {
            return;
        }
        pag = i;
        aberta = null;
        te = 250;
        limpa();
        a.largaFotos();
        a.toca("folha", -6);
        avisaServidor();
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (minecraft.options.keyAdvancements.matches(k, scan)) {
            onClose();
            return true;
        }
        if (k == GLFW.GLFW_KEY_ESCAPE && aberta != null) {
            fechaAlma();
            return true;
        }
        if (k == GLFW.GLFW_KEY_TAB) {
            vai(Math.floorMod(pag + (hasShiftDown() ? -1 : 1), PAGS.size()));
            return true;
        }
        return super.keyPressed(k, scan, mods);
    }

    private void fechaAlma() {
        aberta = null;
        limpa();
        a.toca("folha", -8);
    }

    private float tempo(float de, float dura) {
        return lim((te - de) / dura);
    }

    // The posters come one after the other.
    private float chega(int i, float cada) {
        return passa(tempo(300 + i * cada, 300), 1.2f);
    }

    // Where the wall starts, and how much its rows are apart (79 when the whole page fits).
    private float topo() {
        return a.fora > 0 ? 40 + a.fora : 43;
    }

    private float linha() {
        return Math.min(79, (GH - a.fora - 4 - H - topo()) / 3);
    }

    @Override
    protected void pagina() {
        int[] r = eu.r();
        dica = null;
        muro(r);
        topo(r);
        switch (PAGS.get(pag)) {
            case "almas" -> almas();
            case "alvos" -> alvos();
            case "tiers" -> tiers(r);
            case "tecnicas" -> tecnicas();
            default -> exploracao(r);
        }
        if (aberta != null) {
            alma(aberta);
        } else if (dica != null) {
            pintaDica();
        }
    }

    // Bricks in the soul's colors with old paper on them, painted once; the picture repeats every 660 x 360 units.
    private void muro(int[] r) {
        if (parede == null) {
            p.solta();
            parede = new Tela("muro", 660, GH);
            for (int y = 0; y < GH; y++) {
                for (int x = 0; x < 660; x++) {
                    int l = y / 12, fx = (x + l % 2 * 15) % 660, tj = fx / 30, i = fx % 30, j = y % 12;
                    float h = Palco.hash(tj, l, 7);
                    int cor = i == 29 || j == 11 ? r[0] : j == 0 ? mist(mist(r[1], r[2], h * .5f), r[2], .5f) : mist(r[1], r[2], h * .5f);
                    if (h > .6f && i >= (int) (h * 20) && i < (int) (h * 20) + 5 && (j == (int) (h * 7) || j == (int) (h * 7) + 1)) {
                        cor = mist(r[1], r[0], .5f);
                    }
                    parede.p(x, y, cor, 255);
                }
            }
            for (int k = 0; k < 26; k++) {
                int x = (int) (Palco.hash(k, 1) * 600), y = (int) (Palco.hash(k, 2) * GH), w = 20 + (int) (Palco.hash(k, 3) * 46), h = 14 + (int) (Palco.hash(k, 4) * 30);
                for (int j = 0; j < h && y + j < GH; j++) {
                    int X = x + Math.round(dente(j + k * 9, 2) * .6f), n = w - (int) (Palco.hash(j >> 2, k) * 6);
                    for (int i = Math.max(0, X); i < Math.min(660, X + n); i++) {
                        parede.p(i, y + j, mist(parede.cor(i, y + j), PAPEL, .05f), 255);
                    }
                }
            }
            parede.sobe();
        }
        for (int y = Math.floorDiv(a.y0, GH) * GH; y < a.y1; y += GH) {
            for (float x = Mth.floor(a.x0 / 660f) * 660; x < a.x1; x += 660) {
                p.imagem(parede.id, x, y, 660, GH, 1);
            }
        }
    }

    private void topo(int[] r) {
        float o = a.fora;
        p.caixa(TINTA, a.x0, a.y0, a.x1 - a.x0, 31 + o - a.y0);
        for (int x = a.x0 & ~1; x < a.x1; x += 2) {
            p.caixa(TINTA, x, 31 + o, 2, 2 + dente(x, 3) * .7f);
        }
        int[][] cs = new int[PAGS.size()][];
        int f = 0, t = 0;
        for (int i = 0; i < cs.length; i++) {
            cs[i] = conta(PAGS.get(i));
            f += cs[i][0];
            t += cs[i][1];
        }
        String nome = title.getString();
        a.esc(nome, 12 + a.lado, 8 + o, PAPEL, cabe(nome, 118, 6, true), -1, 1, true, -1);
        a.esc((t == 0 ? 0 : f * 100 / t) + "%", GW - 10 - a.lado, 6 + o, r[6], 6, 1, 1, true, -1);
        a.esc(tr("conta", f, t), GW - 10 - a.lado, 21 + o, APAG, 3, 1, 1, false, -1);
        float x = 136 + a.lado;
        for (int i = 0; i < cs.length; i++) {
            int j = i;
            boolean sou = pag == i;
            float v = on("cp_" + i), w = 77, y = 5 + o - (1 - sai(tempo(60 + i * 40, 240))) * 40;
            a.placa(x, y, w, sou ? 28 : 22, sou ? PAPEL : mist(0x2C2228, r[3], v), 1, .2f);
            String s = tr(PAGS.get(i));
            float k = cabe(s, w - 12, 4, false);
            a.esc(s, x + w / 2 + 2, y + 3.5f + (4 - k), sou ? TINTA : PAPEL, k, 0, 1, sou && p.larg(s, k, true) < w - 12, -1);
            p.caixa(sou ? 0xBEB0A0 : TINTA, x + 11, y + 16, 60, 3);
            p.caixa(sou ? r[3] : r[5], x + 11, y + 16, cs[i][1] == 0 ? 0 : 60f * cs[i][0] / cs[i][1], 3);
            if (aberta == null) {
                bota("cp_" + i, x, o, w + 3, 32, () -> vai(j));
            }
            x += w + 3;
        }
        boolean mais = false;
        for (AdvancementNode n : adv.getTree().roots()) {
            mais |= n.holder().value().display().isPresent() && !n.holder().id().getNamespace().equals(BattlegroundsMod.MODID);
        }
        if (mais) {
            float v = on("cp_mine"), y = 5 + o - (1 - sai(tempo(260, 240))) * 40;
            a.placa(x, y, 24, 22, mist(0x2C2228, PAPEL, v), 1, .2f);
            c.item(new ItemStack(Items.GRASS_BLOCK), x + 6, y + 3 - v * 2, 16);
            if (aberta == null) {
                bota("cp_mine", x, o, 30, 32, () -> troca(adv, true));
                if (v > .45f) {
                    dica = new Dica(tr("outras"), tr("outras.s"), x + 14, 40 + o, r, null);
                }
            }
        }
    }

    // ---------------------------------------------------------------- pieces

    // A torn sheet with its tape, w x h, and what is on it, painted once. Lit = a white edge, and it comes up a little.
    private void cartaz(String k, float x, float y, int w, int h, int[] r, boolean ok, int s, float v, Runnable dentro) {
        Pincel.Alvo o = a.fotos.get("cz" + k);
        if (o == null) {
            o = p.novo(w + 14, h + 24);
            p.pinta(o, () -> {
                p.ps.translate(7, 16, 0);
                papel(w, h, r, ok, s);
                dentro.run();
            });
            a.fotos.put("cz" + k, o);
        }
        float X = Math.round(x), Y = Math.round(y - v * 3);
        p.caixa(0, X + 3, Y + 4, w, h, .45f);
        if (v > .05f) {
            p.caixa(BRANCO, X - 4, Y - 4, w + 8, h + 8, v);
        }
        p.alvo(o, 0, 0, w + 14, h + 24, X - 7, Y - 16, w + 14, h + 24, BRANCO, 1);
    }

    private void papel(int w, int h, int[] r, boolean ok, int s) {
        for (int j = -2; j < h + 2; j++) {
            float e = dente(j + s * 37, 4) * .35f, b = dente(j + s * 53, 9) * .35f;
            p.caixa(ok ? PAPEL : 0x5C5058, -2 + e, j, w + 4 - e + b, 1);
        }
        for (int j = 1; j < h - 1; j++) {
            p.caixa(ok ? mist(r[4], r[2], j / (float) h) : mist(0x2E262E, 0x1C161E, j / (float) h), 1, j, w - 2, 1);
        }
        if (ok) {
            for (int j = 3; j < h * .7f; j += 4) {
                for (int i = 3; i < w - 4; i += 4) {
                    float d = (float) Math.hypot(i - w / 2f, (j - h * .42f) * .9f);
                    if (d > w * .36f) {
                        int t = d > w * .5f ? 2 : 1;
                        p.caixa(mist(r[4], r[6], .35f), i + (j % 8 > 3 ? 2 : 0), j, t, t);
                    }
                }
            }
        }
        p.caixa(ok ? r[6] : 0x786C74, w / 2f - 6, -4, 12, 5, .8f);
    }

    // Somebody on a poster, only between these edges.
    private void figura(Dono d, float x, float y, float z, float yaw, Poses.P q, X1Arte.Modo m, float x0, float y0, float x1, float y1) {
        p.corta(x0, y0, x1, y1);
        c.gente(d, x, y, z / 3, yaw, q, m);
        p.livre();
    }

    private static X1Arte.Modo vulto(float fio, int cor) {
        X1Arte.Modo m = Cena.modo(fio, cor).tinta(1);
        m.cor = 0x0C080E;
        return m;
    }

    private void estrela(float x, float y, float r, float t, int cor) {
        for (int q = 0; q < 5; q++) {
            float g = q / 5f * Mth.TWO_PI - Mth.HALF_PI;
            for (int d = 0; d < r; d++) {
                float n = d > r * .6f ? t * .6f : t;
                p.caixa(cor, x + Mth.cos(g) * d - n / 2, y + Mth.sin(g) * d - n / 2, n, n);
            }
        }
    }

    // The words about what is under the mouse, with the parts of what has parts.
    private void pintaDica() {
        List<String> tem = new ArrayList<>(), falta = new ArrayList<>();
        if (dica.n != null) {
            AdvancementProgress q = feito.get(dica.n.holder().id());
            if (q != null) {
                q.getCompletedCriteria().forEach(k -> tem.add(traduz(k)));
                q.getRemainingCriteria().forEach(k -> falta.add(traduz(k)));
                tem.sort(null);
                falta.sort(null);
            }
        }
        int partes = tem.size() + falta.size();
        boolean lista = partes > 1;
        float w = Math.max(120, Math.min(lista ? 250 : 220, Math.max(p.larg(dica.t, 4, true), p.larg(dica.s) * .6f) + 20)), maior = 0;
        for (List<String> l : List.of(tem, falta)) {
            for (String s : l) {
                maior = Math.max(maior, p.larg(s) + 14);
            }
        }
        int col = 1;
        if (lista) {
            col = partes > 4 ? 2 : 1;
            w = Math.min(300, Math.max(w, maior * col + 18));
        }
        List<String> s = p.quebra(dica.s, w - 16, 3, false);
        int filas = lista ? (partes + col - 1) / col : 0;
        float h = 24 + s.size() * 11 + (lista ? filas * 11 + 9 : 0), X = Mth.clamp(dica.x - w / 2, 6 + a.lado, GW - w - 8 - a.lado), Y = dica.y;
        if (Y + h > GH - 4 - a.fora) {
            Y = Math.max(a.fora + 4, Math.min(dica.y - h - 78, GH - 4 - a.fora - h));
        }
        p.caixa(TINTA, X - 1, Y - 1, w + 2, h + 2);
        p.caixa(dica.r[5], X, Y, w, 2);
        a.esc(dica.t, X + 8, Y + 7, dica.r[6], cabe(dica.t, w - 14, 4, false), -1, 1, p.larg(dica.t, 4, true) < w - 14, -1);
        for (int i = 0; i < s.size(); i++) {
            a.esc(s.get(i), X + 8, Y + 21 + i * 11, PAPEL);
        }
        if (lista) {
            float y = Y + 21 + s.size() * 11, cw = (w - 16) / col;
            p.caixa(0x40343A, X + 8, y + 1, w - 16, 3);
            p.caixa(dica.r[5], X + 8, y + 1, (w - 16) * tem.size() / partes, 3);
            y += 9;
            for (int i = 0; i < partes; i++) {
                boolean fe = i < tem.size();
                float xx = X + 8 + i % col * cw, yy = y + i / col * 11;
                if (fe) {
                    p.caixa(dica.r[5], xx, yy + 1, 5, 5);
                } else {
                    p.caixa(APAG, xx, yy + 1, 5, 5);
                    p.caixa(TINTA, xx + 1, yy + 2, 3, 3);
                }
                a.esc(p.cabeLinha(fe ? tem.get(i) : falta.get(i - tem.size()), cw - 12, 3, false), xx + 9, yy, fe ? PAPEL : APAG);
            }
        }
    }

    // ---------------------------------------------------------------- souls

    // The achievements of a soul's techniques, by their number, and the last one, of the whole kit.
    private List<String> degraus(X1Arte.Ficha f) {
        String id = "almas/" + f.alma().power().id();
        List<String> l = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            if (no(id + "_" + i) != null) {
                l.add(id + "_" + i);
            }
        }
        if (no(id + "_total") != null) {
            l.add(id + "_total");
        }
        return l;
    }

    private Poses.P posa(X1Arte.Ficha f, int k) {
        return switch (f.id()) {
            case "joy_boy", "shigaraki", "barbanegra" -> Poses.GUARDA;
            case "aizen", "bills" -> Poses.CALMO;
            default -> Poses.tem(f.id()) ? Poses.corpo(f.id()) : k % 3 > 0 ? Poses.GUARDA : Poses.CALMO;
        };
    }

    private void almas() {
        List<X1Arte.Ficha> l = X1Arte.fichas();
        float y0 = topo(), dy = linha();
        int tenho = 0;
        for (int k = 0; k < l.size(); k++) {
            X1Arte.Ficha f = l.get(k);
            String id = "almas/" + f.alma().power().id();
            boolean ok = ok(id);
            tenho += ok ? 1 : 0;
            float x = 15 + k % 9 * 68.4f, y = y0 + k / 9 * dy, e = chega(k, 11), v = on("cq_" + k);
            if (e <= 0) {
                continue;
            }
            List<String> g = degraus(f);
            int n = (int) g.stream().filter(this::ok).count(), tot = g.size(), q = k;
            Dono d = Elenco.ficha(f);
            StringBuilder chave = new StringBuilder(id).append(ok);
            g.forEach(s -> chave.append(ok(s) ? 1 : 0));
            cartaz(chave.toString(), x, y - (1 - e) * 40, W, H, f.r(), ok, k, v, () -> {
                figura(d, W / 2f, H + 20, 7.6f, -12 + q % 3 * 10, posa(f, q), ok ? Cena.modo(1.34f, TINTA) : vulto(1.34f, 0x685A64), 1, -14, W - 1, H - 11);
                p.caixa(TINTA, 1, H - 11, W - 2, 10);
                float cw = (W - 6f) / Math.max(1, tot);
                for (int i = 0; i < tot; i++) {
                    p.caixa(ok(g.get(i)) ? i == tot - 1 ? OURO : f.r()[5] : 0x42363E, 3 + i * cw, H - 9, cw - 1, 6);
                }
                if (tot > 0 && n >= tot) {
                    estrela(W - 6, 8, 6, 3, OURO);
                }
            });
            if (aberta != null) {
                continue;
            }
            bota("cq_" + k, x, y - 4, W, H + 6, () -> {
                aberta = f;
                abriu = te;
                limpa();
                a.toca("liga", -8);
            });
            if (v > .45f) {
                dica = new Dica(f.nome(), ok ? tr("alma.tem", n, tot) : tr("alma.nao"), x + W / 2f, y + H + 4, f.r(), null);
            }
        }
        // the last place of the wall: the collector over the hunger of souls
        int k = l.size();
        float x = 15 + k % 9 * 68.4f, y = y0 + k / 9 * dy, e = chega(k, 11);
        AdvancementNode col = no("almas/colecionador"), fome = no("soul_insect");
        if (e <= 0) {
            return;
        }
        int ha = tenho, todas = l.size();
        if (col != null) {
            boolean ok = ok("almas/colecionador");
            pequeno("col", x, y - (1 - e) * 40, 40, ok, k, col, tr("colecionador.t"), tr("conta", ha, todas), tr("colecionador", todas - ha), y);
        }
        if (fome != null) {
            pequeno("fome", x, y + 44 - (1 - e) * 40, 25, ok("soul_insect"), k + 1, fome, nome(fome), "", texto(fome), y + 44);
        }
    }

    private void pequeno(String id, float x, float y, int h, boolean ok, int s, AdvancementNode n, String t, String sub, String dito, float fixo) {
        float v = on("cq_" + id);
        cartaz(id + ok + sub, x, y, W, h, DOURADO, ok, s, v, () -> {
            if (!sub.isEmpty()) {
                a.esc(p.cabeLinha(t, W - 4, 2, false), W / 2f, h - 19, ok ? BRANCO : PAPEL, 2, 0, 1, false, TINTA);
                a.esc(sub, W / 2f, h - 10, ok ? DOURADO[6] : APAG, 3, 0, 1, false, TINTA);
            }
        });
        c.item(cara(n).getIcon(), x + W / 2f - 8.5f, y + 3 - v * 3, 17);
        if (aberta == null) {
            bota("cq_" + id, x, fixo - 2, W, h + 4, () -> a.toca("clica", -9));
            if (v > .45f) {
                dica = new Dica(t, dito, x + W / 2f, fixo + h + 4, DOURADO, null);
            }
        }
    }

    // One soul in front of the wall: its big poster and the ladder of its techniques.
    private void alma(X1Arte.Ficha f) {
        int[] r = f.r();
        String id = "almas/" + f.alma().power().id();
        boolean tenho = ok(id);
        List<String> g = degraus(f);
        int n = (int) g.stream().filter(this::ok).count();
        float t = te - abriu, e = passa(t / 300, 1), h = 316 - a.fora * 1.6f, x = 44, y = 22 + a.fora * .8f + (1 - e) * 60, w = 196;
        p.caixa(0, a.x0, a.y0, a.x1 - a.x0, a.y1 - a.y0, .88f * lim(e));
        int H1 = Math.round(h);
        Pincel.Alvo o = a.fotos.get("aberta" + id);
        if (o == null) {
            o = p.novo(210, H1 + 10);
            p.pinta(o, () -> {
                p.ps.translate(7, 5, 0);
                for (int j = -4; j < H1 + 4; j++) {
                    float b = dente(j, 4) * .6f, q = dente(j, 9) * .6f;
                    p.caixa(PAPEL, -4 + b, j, 204 - b + q, 1);
                }
                for (int j = 0; j < H1; j++) {
                    p.caixa(mist(r[4], r[1], j / (float) H1), 0, j, 196, 1);
                }
                for (int j = 4; j < H1; j += 6) {
                    for (int k = 4; k < 192; k += 6) {
                        double d = Math.hypot(k - 98, (j - H1 * .45) * .8);
                        if (d > 70) {
                            int z = d > 110 ? 3 : 2;
                            p.caixa(r[5], k + (j % 12 > 5 ? 3 : 0), j, z, z, .6f);
                        }
                    }
                }
                ResourceLocation kj = Traco.kanji(p, Elenco.ficha(f), r[5]);
                if (kj != null) {
                    p.imagem(kj, 8, 20, 180, 180, .7f);
                }
            });
            a.fotos.put("aberta" + id, o);
        }
        p.alvo(o, 0, 0, 210, H1 + 10, x - 7, y - 5, 210, H1 + 10, BRANCO, 1);
        X1Arte.Modo m = Cena.modo(1.34f, tenho ? TINTA : r[4]).tinta(tenho ? 0 : .95f);
        m.cor = 0x08050A;
        m.coisa = tenho ? 1 : 0;
        m.rosto = 1;
        Dono d = Elenco.ficha(f);
        c.gente(d, x + w / 2, y + h - 20, 22 / 3f, -14 + (a.mouseX() - 140) / 14 * .4f, !tenho ? Poses.CALMO : Poses.tem(f.id()) ? Poses.poseDe(f.id(), a.t, t, 0) : Poses.GUARDA, m);
        p.caixa(TINTA, x, y + h - 30, w, 30);
        a.esc(f.nome(), x + w / 2, y + h - 22, PAPEL, cabe(f.nome(), w - 10, 5, true), 0, 1, true, -1);
        // the ladder
        float X = 268;
        boolean tudo = !g.isEmpty() && n >= g.size();
        a.esc(tudo ? tr("alma.completa") : tr("conta", n, g.size()), X, y + 4, r[6], 7, -1, 1, true, -1);
        a.esc(tr(tenho ? "alma.cola" : "alma.consiga"), X, y + 25, APAG);
        float ph = Math.min(46, (h - 48) / Math.max(1, g.size())), ic = Math.min(36, ph - 4);
        boolean curto = ph < 40, achou = false;
        for (int k = 0; k < g.size(); k++) {
            String q = g.get(k);
            AdvancementNode no = no(q);
            boolean fe = ok(q), ag = tenho && !fe && !achou;
            achou |= ag;
            float yy = y + 44 + k * ph, b = sai((t - 120 - k * 50) / 260), xx = X + (1 - b) * 300, v = on("dg_" + k);
            if (b <= 0) {
                continue;
            }
            if (k < g.size() - 1) {
                p.caixa(fe && ok(g.get(k + 1)) ? r[5] : 0x463A42, xx + ic / 2 - 1, yy + ic, 3, ph - ic);
            }
            if (v > .02f) {
                p.caixa(r[2], xx + ic, yy - 1, GW - xx - ic - 12, ic + 2, v * .6f);
            }
            p.caixa(fe ? r[5] : ag ? PAPEL : 0x463A42, xx - 1, yy - 1, ic + 2, ic + 2);
            p.caixa(fe ? r[2] : 0x1C161C, xx, yy, ic, ic);
            boolean total = q.endsWith("_total");
            String nm, ds = texto(no);
            if (total) {
                estrela(xx + ic / 2, yy + ic / 2, ic * .36f, ic * .11f, fe ? OURO : 0x60525A);
                nm = tr("total");
            } else {
                int slot = q.charAt(q.length() - 1) - '0';
                Alma.Skill s = f.alma().skill(slot);
                ResourceLocation im = s != null ? s.icone() : SkillIcons.icon(f.alma().power(), slot);
                if (im == null) {
                    // no picture yet: its key
                    String tc = String.valueOf("ZXCVB".charAt(slot % 5));
                    a.esc(tc, xx + ic / 2, yy + ic / 2 - (curto ? 5 : 8), fe ? r[6] : APAG, curto ? 4 : 7, 0, b, true, -1);
                } else {
                    p.imagem(fe ? im : Traco.cinza(p, im), xx + 1, yy + 1, ic - 2, ic - 2, b);
                }
                nm = nome(no);
            }
            float tx = xx + ic + 10, lw = GW - 36 - (X + ic + 10);
            a.esc(p.cabeLinha(nm, lw, curto ? 4 : 5, false), tx, yy + (curto ? 0 : 4), fe ? BRANCO : ag ? PAPEL : APAG, curto ? 4 : 5, -1, 1, false, -1);
            List<String> l = p.quebra(ds, lw, 3, false);
            int cabem = Math.max(1, (int) ((ph - (curto ? 11 : 18)) / 10.6f));
            for (int i = 0; i < Math.min(cabem, l.size()); i++) {
                String s = l.get(i);
                if (i == cabem - 1 && l.size() > cabem) {
                    s = p.cabeLinha(s + " " + l.get(i + 1), lw, 3, false);
                }
                a.esc(s, tx, yy + (curto ? 12 : 18) + i * 10.6f, fe ? 0xD6CCD4 : 0x7E7078);
            }
            if (fe) {
                c.visto(GW - 30 - a.lado, yy + ic / 2 - 6, r[5]);
            }
            if (l.size() > cabem && v > .45f) {
                dica = new Dica(nm, ds, 440, yy + ic + 4, r, null);
            }
        }
        bota("cq_fecha", a.x0, a.y0, a.x1 - a.x0, a.y1 - a.y0, this::fechaAlma);
        for (int k = 0; k < g.size(); k++) {
            bota("dg_" + k, X - 2, y + 44 + k * ph - 1, GW - X - 10, ic + 2, this::fechaAlma);
        }
        if (dica != null && em.startsWith("dg_")) {
            pintaDica();
        }
    }

    @Override
    protected boolean mudo(String id) {
        return id.equals("cq_fecha") || id.startsWith("dg_");
    }

    // ---------------------------------------------------------------- targets

    private String quem(String alvo) {
        return alvo.endsWith("_personagem") ? alvo.substring(0, alvo.length() - 11) : alvo;
    }

    private void alvos() {
        int k = 0;
        float y0 = topo() + 1, dy = linha();
        for (Fila f : FILAS) {
            AdvancementNode cab = no("alvos/" + f.uni);
            if (cab == null) {
                continue;
            }
            List<String> l = fila(f.uni);
            float y = y0 + f.linha * dy;
            int fe = (int) l.stream().filter(s -> ok("alvos/" + s)).count();
            boolean tudo = fe == l.size();
            String t = tr("uni." + f.uni) + " " + fe + "/" + l.size();
            float lw = p.larg(t) + 18;
            for (int j = 0; j < l.size(); j++) {
                int q = k++, g = j;
                String alvo = l.get(j);
                boolean ok = ok("alvos/" + alvo);
                float e = chega(q, 14), x = f.x + j * 49, v = on("al_" + alvo);
                if (e <= 0) {
                    continue;
                }
                procurado(alvo, Elenco.de(quem(alvo)), x, y + 9 - (1 - e) * 30, ok, q, g, v);
                bota("al_" + alvo, x, y + 5, 43, 60, () -> a.toca("clica", -9));
                if (v > .45f) {
                    dica = new Dica(Elenco.de(quem(alvo)).nome(), tr(ok ? "alvo.vencido" : "alvo.falta"), x + 21, y + 72, Elenco.de(quem(alvo)).r(), null);
                }
            }
            float v = on("un_" + f.uni);
            a.placa(f.x - 6, y - 7, lw, 13, tudo ? OURO : mist(TINTA, f.r[3], v), 1, .2f);
            a.esc(t, f.x + 4, y - 3.6f, tudo ? TINTA : f.r[6]);
            bota("un_" + f.uni, f.x - 6, y - 8, lw, 14, () -> a.toca("clica", -10));
            if (v > .45f) {
                dica = new Dica(nome(cab), texto(cab), f.x + lw / 2, y + 10, f.r, null);
            }
            // the common enemies of the universe
            AdvancementNode b = no("alvos/bestiario_" + f.uni);
            if (b != null) {
                int[] n = partes(b);
                boolean fim = n[0] >= n[1];
                String s = tr("bestiario") + " " + n[0] + "/" + n[1];
                float bx = f.x + lw + 2, bw = p.larg(s) + 18, vb = on("be_" + f.uni);
                a.placa(bx, y - 7, bw, 13, fim ? OURO : mist(TINTA, f.r[3], vb), .9f, .2f);
                a.esc(s, bx + 10, y - 3.6f, fim ? TINTA : APAG);
                bota("be_" + f.uni, bx, y - 8, bw, 14, () -> a.toca("clica", -10));
                if (vb > .45f) {
                    dica = new Dica(nome(b), texto(b), bx + bw / 2, y + 10, f.r, b);
                }
            }
        }
        // the end, on the right
        fim("multiverso", 0, 462, y0 + dy, DOURADO, new String[] {"goku", "naruto", "gojo"});
        fim("devorador_de_deuses", 1, 550, y0 + dy, ROXO, new String[] {"sukuna", "bills", "aizen"});
        fim("fim_de_jogo", 2, 550, y0 + dy * 2, SANGUE, new String[] {"hashirama", "freeza_total", "toji"});
    }

    private void procurado(String id, Dono d, float x, float y, boolean ok, int k, int j, float v) {
        int w = 43, h = 56, pap = ok ? 0xE8D4AA : 0x7C6E68;
        Pincel.Alvo o = a.fotos.get("al" + id + ok);
        if (o == null) {
            o = p.novo(w + 10, h + 4);
            p.pinta(o, () -> {
                p.ps.translate(5, 2, 0);
                for (int q = 0; q < h; q++) {
                    float e = dente(q + k * 31, 3) * .35f, b = dente(q + k * 17, 8) * .35f;
                    p.caixa(pap, e, q, w - e + b, 1);
                }
                p.caixa(ok ? d.r()[4] : 0x382E34, 5, 8, w - 10, 42);
                p.caixa(mist(pap, TINTA, .5f), 8, 3, w - 16, 1);
                p.caixa(mist(pap, TINTA, .5f), 8, 5, w - 16, 1);
                X1Arte.Modo m = ok ? Cena.modo(.67f, TINTA) : Cena.modo(.67f, 0x5C4E54).tinta(1);
                m.cor = ok ? TINTA : 0x100B10;
                figura(d, w / 2f, 78, 6.2f, j % 2 == 1 ? -12 : 10, Poses.CALMO, m, 5, 2, w - 5, 50);
                if (ok) {
                    for (int q = 0; q < 30; q++) {
                        float u = q / 30f;
                        p.caixa(VERM, 4 + u * (w - 9), 46 - u * 35 + dente(q, 2) * .3f, 3, 3, .92f);
                    }
                }
            });
            a.fotos.put("al" + id + ok, o);
        }
        float X = Math.round(x), Y = Math.round(y - v * 3);
        p.caixa(0, X + 3, Y + 3, w, h, .45f);
        if (v > .05f) {
            p.caixa(BRANCO, X - 2, Y - 2, w + 4, h + 4, v);
        }
        p.alvo(o, 0, 0, w + 10, h + 4, X - 5, Y - 2, w + 10, h + 4, BRANCO, 1);
    }

    private void fim(String id, int j, float x, float y, int[] r, String[] trio) {
        AdvancementNode n = no("alvos/" + id);
        if (n == null) {
            return;
        }
        int w = 78, h = 66;
        boolean ok = ok("alvos/" + id);
        boolean[] cada = new boolean[3];
        for (int m = 0; m < 3; m++) {
            cada[m] = ok || j == 2 && ok("alvos/" + trio[m]);
        }
        float v = on("af_" + id), e = chega(30 + j * 3, 14);
        String t = nome(n);
        cartaz("af" + id + ok + cada[0] + cada[1] + cada[2], x, y + 3 - (1 - e) * 40, w, h, r, ok, j + 60, v, () -> {
            for (int m = 0; m < 3; m++) {
                figura(Elenco.de(trio[m]), w / 2f + (m - 1) * 22, h + (m == 1 ? 18 : 14), 6.4f, 14 - m * 14, Poses.CALMO, cada[m] ? Cena.modo(.67f, TINTA) : vulto(.67f, r[4]), 1, -8, w - 1,
                        h - 19);
            }
            p.caixa(TINTA, 1, h - 19, w - 2, 18);
            List<String> l = p.quebra(t, w - 6, 3, false);
            for (int m = 0; m < Math.min(2, l.size()); m++) {
                a.esc(l.get(m), w / 2f, h - 17 + m * 8.6f + (l.size() < 2 ? 4 : 0), r[6], 3, 0, 1, false, -1);
            }
        });
        bota("af_" + id, x, y, w, h + 4, () -> a.toca(ok ? "clica" : "tranca", -10));
        if (v > .45f) {
            dica = new Dica(t, texto(n), x + w / 2f, y + h + 10, r, n);
        }
    }

    // ---------------------------------------------------------------- tiers

    private void tiers(int[] r) {
        var jogador = net.minecraft.client.Minecraft.getInstance().player;
        PowerData d = jogador == null ? null : jogador.getData(ModAttachments.POWER);
        int at = d == null ? 10 : Mth.clamp(d.tier, 0, 10), tq = at;
        List<Runnable> nomes = new ArrayList<>();
        // in a tall window the light stays on the wall, under the strip of the tabs
        if (a.y0 < 0) {
            p.corta(a.x0, 31, a.x1, a.y1);
        }
        luz(560, 70, 190, r[4], .4f);
        if (a.y0 < 0) {
            p.livre();
        }
        for (int k = 10; k >= 0; k--) {
            int n = 10 - k;
            boolean ok = n >= at || ok("tiers/tier_" + n), ag = n == at;
            float w = 57, x = 7 + k * w, y = 304 - k * 19 - (k > 5 ? k - 5 : 0) - a.fora * .5f, v = on("ti_" + n), e = sai(tempo(280 + k * 40, 260)), Y = y + (1 - e) * 120, b = a.y1 + 2;
            int c0 = 0xFF000000 | (ok ? r[4] : 0x302830), c1 = 0xFF000000 | (ok ? r[1] : 0x140F14);
            // the ends of the stairs go on to the edges of a wide window
            float xa = k == 0 ? a.x0 : x, xb = k == 10 ? a.x1 : x + w - 1;
            p.quatro(new float[] {xa, Y, xa, Y + 90, xb, Y + 90, xb, Y}, c0, c1, c1, c0);
            if (b > Y + 90) {
                p.caixa(c1 & 0xFFFFFF, xa, Y + 90, xb - xa, b - Y - 90);
            }
            p.caixa(ag ? PAPEL : ok ? r[6] : 0x584C54, xa, Y, xb - xa, 3);
            if (v > .02f) {
                p.caixa(r[6], xa, Y, xb - xa, 3 + v * 3);
            }
            a.titulo(String.valueOf(n), x + w / 2, Y + 19, 8, ok ? PAPEL : 0x74666E, ok ? BRANCO : 0x8C7E86, -1, 1);
            // after the steps, so a long name may pass over the next one
            nomes.add(() -> a.esc(Tiers.name(n).getString(), x + w / 2, Y + 33, ok ? PAPEL : APAG, 3, 0, 1, false, -1));
            bota("ti_" + n, x, Math.max(38 + a.fora, y - 60), w, GH, () -> a.toca("clica", -10));
            if (v > .45f) {
                tq = n;
            }
            if (ag) {
                // near the top of the stairs it shrinks: the total up there stays readable
                float esc = Mth.clamp((y - 40 - a.fora) / 32, 2.2f, 3.5f);
                Traco.fogo(p::caixa, x + w / 2, Y + 1, 30 * esc / 3.5f, 120 * esc / 3.5f, r, a.t, .75f);
                X1Arte.Modo m = Cena.modo(1, PAPEL);
                m.coisa = 1;
                m.rosto = 1;
                c.gente(eu, x + w / 2, Y + 1, esc, -10, eu.id().equals("bills") || !Poses.tem(eu.id()) ? Poses.GUARDA : Poses.poseDe(eu.id(), a.t, 900, 0), m);
            } else if (!ok && n == 0) {
                X1Arte.Modo m = Cena.modo(1, r[4]).tinta(.95f);
                m.cor = 0x08050A;
                c.gente(eu, x + w / 2, Y + 1, 6.8f / 3, -14, Poses.GUARDA, m);
            }
        }
        nomes.forEach(Runnable::run);
        float px = 8 + a.lado, py = 44 + a.fora;
        a.placa(px, py, 206, 54, TINTA, .92f, .1f);
        String t = tr("tier", tq, Tiers.name(tq).getString());
        a.esc(t, px + 14, py + 8, r[6], cabe(t, 184, 5, true), -1, 1, true, -1);
        a.esc(tr(tq == 10 ? "tier.comeco" : "tier.ganha"), px + 14, py + 23, PAPEL);
        double custo = d == null ? 0 : Progression.cost(d.tier);
        if (tq == at && at > 0 && Progression.clientOn && custo > 0) {
            float q = (float) Mth.clamp(d.poder / custo, 0, 1);
            p.caixa(0x3C3038, px + 14, py + 36, 176, 9);
            p.caixa(r[4], px + 14, py + 36, 176 * q, 9);
            a.esc(tr("tier.falta_barra", Mth.floor(q * 100), at - 1), px + 19, py + 37.4f, BRANCO);
        } else {
            a.esc(tq == at ? tr("tier.aqui") : tq > at ? tr("tier.passou") : at - tq == 1 ? tr("tier.falta1") : tr("tier.faltam", at - tq), px + 14, py + 37, APAG);
        }
    }

    // ---------------------------------------------------------------- techniques

    private void tecnicas() {
        int i = 0;
        for (Mestre q : MESTRES) {
            int k = i++;
            AdvancementNode n = no("tecnicas/" + q.id);
            if (n == null) {
                continue;
            }
            int w = 80, h = 262;
            boolean ok = ok("tecnicas/" + q.id), todas = q.quem.isEmpty();
            float x = 16 + k * 88, y = 54 + k % 2 * 10, v = on("tc_" + q.id), e = chega(k, 70);
            if (e <= 0) {
                continue;
            }
            Dono d = todas ? null : Elenco.de(q.quem);
            int[] r = todas ? DOURADO : d.r(), pt = partes(n);
            cartaz("tc" + q.id + ok + pt[0], x, y - (1 - e) * 120, w, h, r, ok, k + 20, v, () -> {
                if (!todas) {
                    figura(d, w / 2f, 178, 12.8f, q.giro, q.pose, ok ? Cena.modo(1.34f, TINTA) : vulto(1.34f, r[3]), 1, -14, w - 1, h);
                } else {
                    String[] trio = {"npc_gohan", "npc_kakashi", "npc_shoko"};
                    for (int m = 0; m < 3; m++) {
                        figura(Elenco.de(trio[m]), w / 2f + (m - 1) * 19, m == 1 ? 180 : 150, 8.4f, 12 - m * 12, Poses.CALMO, ok ? Cena.modo(1.34f, TINTA) : vulto(1.34f, r[3]), 1, -14, w - 1,
                                h);
                    }
                }
                p.caixa(TINTA, 1, 186, w - 2, h - 187);
                float yy = 193;
                String t = nome(n);
                float tk = 4;
                for (String s : t.split(" ")) {
                    tk = p.larg(s, 4, false) > w - 8 ? 3 : tk;
                }
                yy += linhas(t, w / 2f, yy, w - 8, ok ? r[6] : PAPEL, tk, 0, 12.5f, 1) + 3;
                linhas(ok ? tr("tec.aprendida") : todas ? tr("conta", pt[0], pt[1]) : tr("tec.com", d.nome()), w / 2f, yy, w - 8, ok ? PAPEL : APAG, 3, 0, 11, 1);
                if (ok) {
                    c.visto(w - 17, 8, PAPEL);
                }
            });
            bota("tc_" + q.id, x, y - 6, w, h + 6, () -> a.toca("clica", -9));
            if (v > .45f) {
                dica = new Dica(nome(n), texto(n), x + w / 2f, y + h - 70 - (todas ? 60 : 0), r, todas ? n : null);
            }
        }
    }

    // ---------------------------------------------------------------- exploration

    private static final List<String> ORDEM = List.of("biomas_dragonball", "biomas_naruto", "biomas_jujutsu", "namek", "sete_esferas", "shenlong", "missoes_bulma", "arsenal");

    // The same place without its colors, for what is still missing.
    private ResourceLocation cinza(String k) {
        return cinzas.computeIfAbsent(k, q -> {
            p.solta();
            try (var in = net.minecraft.client.Minecraft.getInstance().getResourceManager().open(rl("textures/gui/cena/" + k + ".png")); NativeImage im = NativeImage.read(in)) {
                Tela t = new Tela("postal", im.getWidth(), im.getHeight());
                for (int y = 0; y < im.getHeight(); y++) {
                    for (int x = 0; x < im.getWidth(); x++) {
                        int o = im.getPixelRGBA(x, y), l = Mth.clamp(Math.round((((o & 0xFF) * .213f + (o >> 8 & 0xFF) * .715f + (o >> 16 & 0xFF) * .072f) * .42f - 127) * .9f + 127), 0, 255);
                        t.p(x, y, l << 16 | l << 8 | l, 255);
                    }
                }
                t.sobe();
                return t;
            } catch (java.io.IOException e) {
                Tela t = new Tela("postal", 1, 1);
                t.p(0, 0, 0x202020, 255);
                t.sobe();
                return t;
            }
        }).id;
    }

    private void exploracao(int[] r) {
        for (int y = 50; y < 300; y += 152) {
            for (int x = a.x0 & ~1; x < a.x1; x += 2) {
                p.caixa(TINTA, x, y - 8 + sen(x / (float) GW * Mth.PI) * 7, 2, 2);
            }
        }
        for (int k = 0; k < ORDEM.size(); k++) {
            String id = ORDEM.get(k);
            AdvancementNode n = no("exploracao/" + id);
            float e = chega(k, 60);
            if (n == null || e <= 0) {
                continue;
            }
            int w = 142, h = 124, l = k / 4;
            boolean ok = ok("exploracao/" + id);
            float x = 17 + k % 4 * 155, y = 56 + l * 152 + sen((x + w / 2f) / GW * Mth.PI) * 7, v = on("ex_" + id);
            float X = Math.round(x + sen(a.t / 1100 + k)), Y = Math.round(y - (1 - e) * 140 - v * 3);
            int[] pt = partes(n);
            p.caixa(0, X + 4, Y + 4, w, h, .4f);
            p.caixa(v > .5f ? BRANCO : ok ? PAPEL : 0x8A7E82, X, Y, w, h);
            String f = POSTAL.get(id);
            p.imagem(ok ? rl("textures/gui/cena/" + f + ".png") : cinza(f), X + 5, Y + 5, w - 10, 84, 20 / 320f, 0, 300 / 320f, 1, BRANCO, 1);
            p.caixa(TINTA, X + w / 2f - 3, Y - 9, 6, 13);
            p.caixa(r[5], X + w / 2f - 2, Y - 8, 4, 11);
            String t = nome(n);
            float tk = cabe(t, w - 14, 4, false);
            if (ok) {
                if (!id.startsWith("biomas") && !id.equals("namek")) {
                    c.item(cara(n).getIcon(), X + w - 32, Y + 62, 24);
                }
                a.esc(p.cabeLinha(t, w - 14, tk, false), X + 8, Y + 95, 0x341E1E, tk, -1, 1, false, -1);
                String s = tr("feito");
                a.esc(s, X + 8, Y + 110, 0x963C2E);
                c.visto(X + 13 + p.larg(s), Y + 107, 0xBE322C);
            } else {
                a.esc(p.cabeLinha(t, w - 14, tk, false), X + 8, Y + 95, TINTA, tk, -1, 1, false, -1);
                if (pt[1] > 1) {
                    p.caixa(0x5C5056, X + 8, Y + 111, 96, 5);
                    p.caixa(0x281E24, X + 8, Y + 111, 96f * pt[0] / pt[1], 5);
                    a.esc(pt[0] + "/" + pt[1], X + 110, Y + 110, TINTA);
                } else {
                    a.esc(tr("falta"), X + 8, Y + 110, 0x46383E);
                }
            }
            bota("ex_" + id, x, y - 6, w, h + 6, () -> a.toca("clica", -9));
            if (v > .45f) {
                dica = new Dica(t, texto(n), x + w / 2f, y + h + 4, r, pt[1] > 1 ? n : null);
            }
        }
    }

    // ---------------------------------------------------------------- ClientAdvancements.Listener

    @Override
    public void onUpdateAdvancementProgress(AdvancementNode n, AdvancementProgress q) {
        feito.put(n.holder().id(), q);
    }

    @Override
    public void onSelectedTabChanged(AdvancementHolder h) {
        if (h == null || !h.id().getNamespace().equals(BattlegroundsMod.MODID)) {
            return;
        }
        int i = PAGS.indexOf(h.id().getPath().replace("/root", ""));
        if (i >= 0 && !pronta) {
            pag = i;
        }
    }

    @Override
    public void onAddAdvancementRoot(AdvancementNode n) {
    }

    @Override
    public void onRemoveAdvancementRoot(AdvancementNode n) {
    }

    @Override
    public void onAddAdvancementTask(AdvancementNode n) {
    }

    @Override
    public void onRemoveAdvancementTask(AdvancementNode n) {
    }

    @Override
    public void onAdvancementsCleared() {
        feito.clear();
    }
}
