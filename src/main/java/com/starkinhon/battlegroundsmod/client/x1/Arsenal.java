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
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.client.Keybinds;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.livro.Tela;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.JwNet;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Sombras;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

// Jinwoo's B, the Arsenal de Sombras (preview arsenal.js, approved by Stark 2026-12-31). A tap opens the army in formation under
// the moon: a click brings a shadow forward to be called, the right button opens its page (name, call back, let go), and up to
// eight saved groups wait below. Held, a wheel of eight: point and let go; one that is already out is called back instead.
public final class Arsenal extends Folha {
    private static final int SOLDADO = -101, MAGO = -102, SEGURA = 4;
    private static final String KEY = "gui.soulsbattlegrounds.jinwoo.";
    // the troop: one gets back up every 30 s (power/powers/jinwoo/Sombras.REFILL)
    private static final int REPOE = 600;
    // where each of the eight stands: x, feet, height; painted from the back to the front
    private static final int[][] LUGAR = {{136, 284, 150}, {312, 284, 146}, {166, 196, 150}, {52, 272, 142}, {398, 274, 146}, {74, 152, 124}, {284, 196, 150}, {384, 168, 170}};
    private static final int[] ORDEM = {5, 7, 2, 6, 3, 4, 0, 1};

    // what is chosen stays from one time to the next
    private static final Set<Integer> ESCOLHA = new LinkedHashSet<>(List.of(-1));
    private static int soldados, magos, grupo = -1;

    private record Fatia(String nome, List<Integer> quem, int s, int m, int n, boolean tropa) {
    }

    private CompoundTag data;
    // 0: not known yet, 1: the window, 2: the wheel
    private int modo, idade, dito;
    private final Map<String, ResourceLocation> peles = new HashMap<>();
    private final Map<String, Boolean> divinas = new HashMap<>();
    private final Map<String, Tela> claras = new HashMap<>();
    private final Cena c = new Cena(a);
    private final Dono eu = Elenco.de("jinwoo");
    private final int[] r = eu.r();
    private final float[] frente = new float[8];
    private float vistosS, vistosM, saiu = -1, rola;
    private Tela noite, lua;
    // whose page is open on the right (0 = nobody's), the group whose page is open, and how many are about to be let go
    private int ficha, solta;
    private boolean fichaGrupo, lista;
    private EditBox campo;
    private List<Fatia> fatias = List.of();
    private int aponta = -1;
    private float apontou;

    private Arsenal(CompoundTag data) {
        super(Component.translatable("ability.soulsbattlegrounds.jinwoo.4"));
        this.data = data;
    }

    // From the server (power/powers/jinwoo/Arsenal.sync).
    public static void receive(CompoundTag data, boolean open) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof Arsenal t) {
            t.data = data;
            t.dito = t.idade;
            t.arruma();
        } else if (open && mc.screen == null) {
            mc.setScreen(new Arsenal(data));
        }
    }

    private static String tr(String k, Object... o) {
        return Alma.limpa(I18n.get(KEY + k, o));
    }

    // ---------------------------------------------------------------- what he has

    private List<Integer> mortos() {
        List<Integer> l = new ArrayList<>();
        for (Tag q : data.getList("almas", Tag.TAG_COMPOUND)) {
            l.add(((CompoundTag) q).getInt("u"));
        }
        return l;
    }

    private void arruma() {
        List<Integer> tem = mortos();
        ESCOLHA.removeIf(i -> i > 0 && !tem.contains(i) || fechada(i));
        cabem();
        soldados = Math.min(soldados, tenho(SOLDADO));
        magos = Math.min(magos, tenho(MAGO));
        if (ficha > 0 && !tem.contains(ficha) || ficha <= SOLDADO && data.getInt(ficha == SOLDADO ? "s" : "m") <= 0) {
            fechaFicha();
        }
        if (grupo >= grupos().size()) {
            grupo = -1;
            fechaFicha();
        }
    }

    private net.minecraft.nbt.ListTag grupos() {
        return data.getList("grupos", Tag.TAG_COMPOUND);
    }

    private CompoundTag alma(int uid) {
        for (Tag q : data.getList("almas", Tag.TAG_COMPOUND)) {
            if (((CompoundTag) q).getInt("u") == uid) {
                return (CompoundTag) q;
            }
        }
        return new CompoundTag();
    }

    private String nome(int id) {
        if (id == SOLDADO || id == MAGO) {
            return tr(id == SOLDADO ? "soldados" : "magos");
        }
        if (id > 0) {
            return alma(id).getString("n");
        }
        String k = Sombras.NAMED.get(-id - 1), n = data.getCompound("nomes").getString(k);
        return n.isEmpty() ? I18n.get("jinwoo.soulsbattlegrounds." + k) : n;
    }

    private boolean fora(int id) {
        for (int u : data.getIntArray("fora")) {
            if (u == id) {
                return true;
            }
        }
        return false;
    }

    // his tier does not give him this one yet
    private boolean fechada(int id) {
        return id < 0 && id > SOLDADO && data.getInt("tier") > Sombras.from(-id - 1);
    }

    // what the souls out and the ones picked take of the field (Sombras.SOULS)
    private int ocupa() {
        int n = 0;
        for (int u : data.getIntArray("fora")) {
            n += u > 0 ? Sombras.room(divina(u)) : 0;
        }
        for (int id : ESCOLHA) {
            n += id > 0 && !fora(id) ? Sombras.room(divina(id)) : 0;
        }
        return n;
    }

    // no room in the field for this soul besides the others
    private boolean cheio(int id) {
        return id > 0 && !fora(id) && !ESCOLHA.contains(id) && ocupa() + Sombras.room(divina(id)) > Sombras.SOULS;
    }

    // of the picked, only who fits
    private void cabem() {
        List<Integer> l = List.copyOf(ESCOLHA);
        ESCOLHA.clear();
        for (int id : l) {
            if (!cheio(id)) {
                ESCOLHA.add(id);
            }
        }
    }

    // ticks a beaten one still rests
    private int descansa(int id) {
        return Math.max(0, data.getCompound("descansa").getInt("" + id) - (idade - dito));
    }

    private int caidos(int id) {
        int n = data.getInt(id == SOLDADO ? "cs" : "cm"), foi = idade - dito - data.getInt(id == SOLDADO ? "ps" : "pm");
        return n == 0 ? 0 : Math.max(0, foi < 0 ? n : n - 1 - foi / REPOE);
    }

    // ticks until the next one is up
    private int proximo(int id) {
        int foi = idade - dito - data.getInt(id == SOLDADO ? "ps" : "pm");
        return foi < 0 ? -foi : REPOE - foi % REPOE;
    }

    private int tenho(int id) {
        return Math.max(0, data.getInt(id == SOLDADO ? "s" : "m") - caidos(id));
    }

    private boolean divina(int id) {
        pele(id);
        return divinas.getOrDefault(alma(id).getString("t"), false);
    }

    private int custo() {
        int n = soldados + magos;
        for (int id : ESCOLHA) {
            n += id < 0 ? 5 : divina(id) ? 8 : 4;
        }
        return n;
    }

    private int emCampo() {
        return data.getIntArray("fora").length + data.getInt("fs") + data.getInt("fm");
    }

    private static void pede(int kind, float[] f, String text) {
        PacketDistributor.sendToServer(new ModPayloads.JwAsk(kind, f, text));
    }

    private static float[] junta(List<Integer> quem, float... antes) {
        int mask = 0;
        List<Integer> almas = new ArrayList<>();
        for (int id : quem) {
            if (id < 0) {
                mask |= 1 << -id - 1;
            } else {
                almas.add(id);
            }
        }
        float[] f = new float[antes.length + 1 + almas.size()];
        System.arraycopy(antes, 0, f, 0, antes.length);
        f[antes.length] = mask;
        for (int i = 0; i < almas.size(); i++) {
            f[antes.length + 1 + i] = almas.get(i);
        }
        return f;
    }

    private List<Integer> membros(CompoundTag g) {
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            if ((g.getInt("k") >> i & 1) != 0) {
                l.add(-1 - i);
            }
        }
        for (int u : g.getIntArray("a")) {
            if (alma(u).contains("t")) {
                l.add(u);
            }
        }
        return l;
    }

    // The skin of a soul he took, from the body it had.
    private ResourceLocation pele(int id) {
        String tipo = alma(id).getString("t");
        if (!peles.containsKey(tipo)) {
            ResourceLocation skin = null;
            try {
                if (EntityType.byString(tipo).map(t -> t.create(minecraft.level)).orElse(null) instanceof LivingEntity e) {
                    skin = minecraft.getEntityRenderDispatcher().getRenderer(e).getTextureLocation(e);
                    divinas.put(tipo, e instanceof SoulBoss b && b.isBoss());
                }
            } catch (RuntimeException ignored) {
                // no body here: only its name shows
            }
            peles.put(tipo, skin);
        }
        return peles.get(tipo);
    }

    private Dono corpo(int id) {
        String t = alma(id).getString("t");
        Dono d = Elenco.de(t.substring(t.indexOf(':') + 1));
        ResourceLocation s = pele(id);
        return s == null ? d : new Dono(-1, d.id(), nome(id), d.r(), s, d.slim());
    }

    // ---------------------------------------------------------------- the key

    private static boolean segura() {
        if (Keybinds.EXTRA_ABILITY.isDown()) {
            return true;
        }
        var key = Keybinds.EXTRA_ABILITY.getKey();
        long w = Minecraft.getInstance().getWindow().getWindow();
        return key.getType() == InputConstants.Type.MOUSE ? GLFW.glfwGetMouseButton(w, key.getValue()) == 1 : InputConstants.isKeyDown(w, key.getValue());
    }

    @Override
    public void tick() {
        idade++;
        if (modo == 0) {
            if (!segura()) {
                modo = 1;
                te = 0;
                arruma();
                a.toca("abre", -9);
            } else if (idade > SEGURA) {
                modo = 2;
                te = 0;
                fatias = fatias();
                a.toca("leque", -10);
            }
        } else if (modo == 2 && !segura()) {
            escolhe();
        }
        if (minecraft.player == null || !minecraft.player.isAlive()) {
            onClose();
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        if (modo != 0) {
            super.render(g, mx, my, partial);
        }
    }

    @Override
    protected void passo(float d) {
        for (int i = 0; i < 8; i++) {
            frente[i] += ((ESCOLHA.contains(-i - 1) ? 1 : 0) - frente[i]) * Math.min(1, d * .007f);
        }
        vistosS += (soldados - vistosS) * Math.min(1, d * .008f);
        vistosM += (magos - vistosM) * Math.min(1, d * .008f);
        if (saiu >= 0 && te - saiu > 520) {
            super.onClose();
        }
    }

    @Override
    public void removed() {
        for (Tela t : new Tela[] {noite, lua}) {
            if (t != null) {
                t.fecha();
            }
        }
        noite = lua = null;
        claras.values().forEach(Tela::fecha);
        claras.clear();
        super.removed();
    }

    @Override
    protected void pagina() {
        if (modo == 2) {
            roda();
            return;
        }
        janela();
    }

    private float tempo(float de, float dura) {
        return lim((te - de) / dura);
    }

    // ---------------------------------------------------------------- shadows in full

    private static ResourceLocation img(String k) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/jinwoo/" + k + ".png");
    }

    // The shape of a shadow in one light color, for its edge.
    private ResourceLocation clara(String n) {
        return claras.computeIfAbsent(n, k -> {
            p.solta();
            try (var in = Minecraft.getInstance().getResourceManager().open(img("corpo/" + n)); NativeImage im = NativeImage.read(in)) {
                Tela t = new Tela("clara", im.getWidth(), im.getHeight());
                for (int y = 0; y < im.getHeight(); y++) {
                    for (int x = 0; x < im.getWidth(); x++) {
                        t.p(x, y, r[6], im.getPixelRGBA(x, y) >>> 24 > 128 ? 255 : 0);
                    }
                }
                t.sobe();
                return t;
            } catch (java.io.IOException e) {
                Tela t = new Tela("clara", 1, 1);
                t.sobe();
                return t;
            }
        }).id;
    }

    // luz = how lit it is, afunda = how much of it is under the ground.
    private void sombra(String n, float x, float y, float h, float luz, float afunda, float al) {
        float w = h * 232 / 250, v = 1 - afunda, X = Math.round((x - w / 2) * p.S) / (float) p.S, Y = Math.round((y - h + h * afunda) * p.S) / (float) p.S;
        if (v <= 0 || al <= 0) {
            return;
        }
        ResourceLocation im = img("corpo/" + n);
        if (luz > .35f) {
            ResourceLocation cl = clara(n);
            float q = al * lim((luz - .35f) * 1.6f), b = 1;
            p.imagem(cl, X + b, Y, w, h * v, 0, 0, 1, v, BRANCO, q);
            p.imagem(cl, X - b, Y, w, h * v, 0, 0, 1, v, BRANCO, q);
            p.imagem(cl, X, Y - b, w, h * v, 0, 0, 1, v, BRANCO, q);
        }
        p.imagem(im, X, Y, w, h * v, 0, 0, 1, v, mist(0x06060E, BRANCO, luz), al);
    }

    private static String arte(int id) {
        return id == SOLDADO ? "soldado" : id == MAGO ? "mago" : Sombras.NAMED.get(-id - 1);
    }

    // The face of any of them on a square of t units.
    private void rosto(int id, float x, float y, float t, float al, boolean aceso) {
        if (id < 0) {
            p.imagem(img(arte(id)), x, y, t, t, al);
            return;
        }
        ResourceLocation s = pele(id);
        if (s != null) {
            int cor = aceso ? BRANCO : 0x7C94F0;
            float q = t / 24;
            p.imagem(s, x, y, t, t, .125f, .125f, .25f, .25f, cor, al);
            p.imagem(s, x - q, y - q, t + q * 2, t + q * 2, .625f, .125f, .75f, .25f, cor, al);
        } else {
            a.esc("?", x + t / 2, y + t / 2 - 5, r[5], 5, 0, al, true, -1);
        }
    }

    // ---------------------------------------------------------------- the window

    private void fundo() {
        if (noite == null) {
            p.solta();
            noite = new Tela("noite", GW / 2, GH / 2);
            for (int y = 0; y < GH / 2; y++) {
                int f = mist(r[0], r[2], sen(y * 2f / GH * 2.4) * .8f);
                for (int x = 0; x < GW / 2; x++) {
                    noite.p(x, y, f, 255);
                }
            }
            for (int y = 6; y < 250; y += 7) {
                for (int x = 0; x < 640; x += 7) {
                    double d = Math.hypot(x - 226, (y - 150) * 1.2);
                    if (d > 120) {
                        int t = d > 210 ? 2 : 1;
                        for (int j = 0; j < t; j++) {
                            for (int i = 0; i < t; i++) {
                                int X = (x + (y % 14 != 0 ? 3 : 0)) / 2 + i, Y = y / 2 + j;
                                if (X < GW / 2) {
                                    noite.p(X, Y, r[1], 255);
                                }
                            }
                        }
                    }
                }
            }
            noite.sobe();
            lua = new Tela("lua", 128, 128);
            for (int y = -64; y < 64; y++) {
                for (int x = -64; x < 64; x++) {
                    if (x * x + y * y >= 64 * 64) {
                        continue;
                    }
                    float d = (float) Math.hypot(x * 2 + 30, y * 2 + 34) / 128, h = Palco.hash(x >> 1, y >> 1, 8) * .12f + (x + y & 1) * .09f, q = d + h;
                    lua.p(x + 64, y + 64, q < .42f ? r[6] : q < .86f ? r[5] : q < 1.16f ? mist(r[5], r[4], .55f) : r[4], 255);
                }
            }
            lua.sobe();
        }
        p.caixa(r[0], a.x0, a.y0, a.x1 - a.x0, a.y1 - a.y0);
        float k = (a.x1 - a.x0) / (float) GW;
        p.imagem(noite.id, a.x0, Math.min(0, a.y0), GW * k, Math.max(GH, a.y1 - a.y0), 1);
    }

    private void janela() {
        float e = sai(tempo(0, 380)), q = a.t, su = saiu < 0 ? 1 : lim((te - saiu) / 900);
        fundo();
        float ly = 150 + (1 - e) * 60;
        p.imagem(lua.id, 226 - 128, ly - 128, 256, 256, 1);
        ResourceLocation kj = Traco.kanji(p, eu, r[3]);
        if (kj != null) {
            p.imagem(kj, 131, ly - 100, 190, 190, .55f);
        }
        for (int k = 0; k < 4; k++) {
            figura(ORDEM[k], q, false);
        }
        for (int k = 4; k < 8; k++) {
            figura(ORDEM[k], q, false);
        }
        tropa(vistosM, 70, 400, 312, 46, "mago", 2, q);
        tropa(vistosS, 14, 440, 322, 52, "soldado", 2.4f, q);
        // the names over everybody
        for (int k : ORDEM) {
            figura(k, q, true);
        }
        // the pool of shadow in front
        float chao = a.fora > 0 ? -a.fora : 0;
        for (int x = a.x0 & ~1; x < 470; x += 2) {
            float h = 22 + sen(x * .05 + q / 900) * 5 + sen(x * .13 - q / 600) * 3 + dente(x, 4);
            p.caixa(0x05050C, x, GH - 34 - h + chao, 2, a.y1 - (GH - 34 - h + chao), .96f);
            if (Palco.hash(x >> 1, Mth.floor(q / 160)) > .93f) {
                p.caixa(r[4], x, GH - 36 - h - Palco.hash(x, 3) * 26 + chao, 2, 3, .8f);
            }
        }
        Traco.fogo(p::caixa, 224, 322 + chao, 26, 96, r, q, .8f);
        X1Arte.Modo m = Cena.modo(1.34f, PAPEL);
        m.rosto = 1;
        c.gente(eu, 224, 330 + chao, 12.4f / 3, 0, Poses.poseDe("jinwoo", q, te - 300, 0), m);
        gruposSalvos(334 + chao);
        painel(e, q);
        if (su < 1) {
            float z = su * 520;
            for (int k = 0; k < 70; k++) {
                float g = k / 70f * Mth.TWO_PI;
                for (int j = 0; j < 3; j++) {
                    p.caixa(j > 0 ? r[4] : r[6], 226 + Mth.cos(g) * (z - j * 7), 190 + Mth.sin(g) * (z - j * 7) * .6f, 5, 4, 1 - su);
                }
            }
            if (su > .1f) {
                String s = tr("levantem");
                a.titulo(s, 226, 120, cabe(s, 400, 15, true), PAPEL, BRANCO, r[4], 1);
            }
        }
        aviso(r[5]);
    }

    private void tropa(float n, float x0, float x1, float y, float h, String quem, float cada, float q) {
        int k = Math.min(26, Math.round(n / cada));
        if (k == 0 && n > .5f) {
            k = 1;
        }
        for (int i = 0; i < k; i++) {
            sombra(quem, mix(x0, x1, (i + .5f) / Math.max(6, k)), y - a.fora + i % 2 * 9 + sen(q / 500 + i * 1.7) * .8f, h, .75f, 0, 1);
        }
    }

    // One of the eight in its place.
    private void figura(int i, float q, boolean nomes) {
        int id = -i - 1;
        float x = LUGAR[i][0], y = LUGAR[i][1] - a.fora * .5f, h = LUGAR[i][2], v = on("s_" + i), f = frente[i];
        boolean trav = fechada(id), voa = i == 5 || i == 7, sou = ficha == id && !fichaGrupo;
        int ds = descansa(id), ordem = 0;
        for (int k = 0; k < 8; k++) {
            ordem = ORDEM[k] == i ? k : ordem;
        }
        float en = passa(tempo(120 + ordem * 60, 460), 1), fl = voa ? sen(q / 700 + i) * 3 : sen(q / 900 + i) * .8f, Y = y + f * 7;
        if (en <= 0) {
            return;
        }
        if (!nomes) {
            corpoDe(i, x, Y, h, v, f, fl, en, trav, ds);
            return;
        }
        nomeDe(i, x, Y, h, v, f, q, trav, ds, sou);
    }

    private void corpoDe(int i, float x, float Y, float h, float v, float f, float fl, float en, boolean trav, int ds) {
        if (f > .05f && !trav) {
            for (int j = -4; j <= 4; j++) {
                float l = Mth.sqrt(1 - j / 4.6f * (j / 4.6f)) * h * .34f;
                p.caixa(r[5], x - l, Y + j - 4, l * 2, 1, f * .75f);
            }
        }
        sombra(Sombras.NAMED.get(i), x, Y + (trav ? 0 : fl), h * (1 + f * .09f + v * .03f), trav ? 0 : ds > 0 ? .1f : Math.max(f, .16f + v * .45f), trav ? .58f : Math.max(0, 1 - en) * .9f, 1);
    }

    private void nomeDe(int i, float x, float Y, float h, float v, float f, float q, boolean trav, int ds, boolean sou) {
        int id = -i - 1;
        if (trav) {
            for (int l = -1; l < 2; l += 2) {
                p.caixa(r[4], x + l * 4 - 1.5f, Y - h * .36f - v * 3, 3, 2, .6f + .4f * sen(q / 500 + i));
            }
            if (v > .2f) {
                Traco.rotulo(a, tr("libera", Sombras.from(i)).replaceAll("\\.$", ""), x, Y - h * .2f, 3, 0, PAPEL, TINTA);
            }
        } else if (ds > 0) {
            Traco.rotulo(a, tr("volta_em", Sombras.clock(ds)), x, Y - 22, 3, 0, 0xFFBE78, TINTA);
        } else {
            boolean on = f > .5f;
            String nm = p.cabeLinha(nome(id), 96, on ? 4 : 3, on);
            float w = p.larg(nm, on ? 4 : 3, on) + 16;
            a.placa(x - w / 2 - 2, Y - (on ? 12 : 11), w, on ? 16 : 13, on || sou ? PAPEL : TINTA);
            a.esc(nm, x + 1, Y - (on ? 8.6f : 7.4f), on || sou ? TINTA : v > .5f ? BRANCO : r[6], on ? 4 : 3, 0, 1, on, -1);
            if (fora(id)) {
                p.caixa(TINTA, x + w / 2 - 3, Y - 15, 8, 8);
                p.caixa(OURO, x + w / 2 - 2, Y - 14, 6, 6);
            }
        }
        if (saiu >= 0) {
            return;
        }
        bota("s_" + i, x - h * .3f, Y - h * .88f, h * .6f, h * .88f, () -> {
            if (trav || ds > 0) {
                a.toca("tranca", -9);
                avisa(trav ? tr("libera", Sombras.from(i)) : tr("descansando", Sombras.clock(ds)));
                return;
            }
            if (!ESCOLHA.remove(id)) {
                ESCOLHA.add(id);
                treme = 4;
            }
            grupo = -1;
            a.toca(ESCOLHA.contains(id) ? "liga" : "clica", -8);
        }, () -> abreFicha(id));
    }

    // The saved groups: a click picks everybody in one, the right button opens its page.
    private void gruposSalvos(float y) {
        var gs = grupos();
        float x = 8 + a.lado, fim = 448, salvar = p.larg(tr("salvar_grupo")) + 22, cada = gs.isEmpty() ? 0 : (fim - x - (gs.size() < 8 ? salvar + 4 : 0)) / gs.size() - 4;
        for (int i = 0; i < gs.size(); i++) {
            CompoundTag g = gs.getCompound(i);
            int k = i;
            boolean o = grupo == i;
            float v = on("g_" + i);
            String n = p.cabeLinha(g.getString("n"), Math.max(8, cada - 30), 3, false);
            float w = Math.min(cada, p.larg(n) + 30);
            a.placa(x, y, w, 20, o ? PAPEL : mist(0x1A1C30, r[3], v));
            a.esc(String.valueOf(i + 1), x + 9, y + 6, o ? r[3] : r[5], 4, -1, 1, true, -1);
            a.esc(n, x + 20, y + 6.6f, o ? TINTA : PAPEL);
            if (saiu < 0) {
                bota("g_" + i, x, y - 2, w + 5, 24, () -> pegaGrupo(k), () -> {
                    pegaGrupo(k);
                    abreGrupo();
                });
            }
            x += w + 4;
        }
        if (gs.size() < 8) {
            float v = on("g_n");
            boolean da = custo() > 0;
            a.placa(x, y, salvar, 20, mist(0x1A1C30, PAPEL, da ? v : 0), .9f, .3f);
            a.esc(tr("salvar_grupo"), x + 12, y + 6.4f, !da ? APAG : v > .5f ? TINTA : r[6]);
            if (saiu < 0) {
                bota("g_n", x, y - 2, salvar + 4, 24, () -> {
                    if (custo() == 0) {
                        a.toca("tranca", -9);
                        return;
                    }
                    pede(JwNet.ASK_GROUP, junta(List.copyOf(ESCOLHA), 99, 0, soldados, magos), tr("grupo_n", grupos().size() + 1));
                    grupo = -1;
                    a.toca("liga", -8);
                });
            }
        }
    }

    private void pegaGrupo(int k) {
        guardaNome();
        CompoundTag g = grupos().getCompound(k);
        ESCOLHA.clear();
        ESCOLHA.addAll(membros(g));
        ESCOLHA.removeIf(this::fechada);
        cabem();
        soldados = Math.min(g.getInt("s"), tenho(SOLDADO));
        magos = Math.min(g.getInt("m"), tenho(MAGO));
        grupo = k;
        fechaFicha();
        a.toca("leque", -8);
        treme = 5;
    }

    // ---------------------------------------------------------------- the panel on the right

    private float X, W;

    private void painel(float e, float q) {
        float px = 458 + (1 - e) * 200;
        for (int y = a.y0; y < a.y1; y += 2) {
            float x = px + (180 - y) * .06f + dente(y, 6) * 1.3f;
            p.caixa(r[5], x - 4, y, 5, 2);
            p.caixa(TINTA, x, y, a.x1 - x + 2, 2);
        }
        X = px + 22;
        W = GW - X - 12 - a.lado;
        if (e < .4f) {
            return;
        }
        if (fichaGrupo) {
            paginaGrupo();
        } else if (ficha != 0) {
            paginaDe(ficha);
        } else {
            tropas();
        }
        pe(q);
    }

    private void cabecalho(String t, String s) {
        float y = 14 + a.fora;
        a.esc(p.cabeLinha(t, W, cabe(t, W, 5, true), true), X, y, PAPEL, cabe(t, W, 5, true), -1, 1, true, -1);
        List<String> l = p.quebra(s, W, 3, false);
        for (int i = 0; i < Math.min(2, l.size()); i++) {
            a.esc(l.get(i), X, y + 15 + i * 10, r[6]);
        }
    }

    private String sobre(int id) {
        return tr("sobre." + (id == SOLDADO ? "soldado" : id == MAGO ? "mago" : id < 0 ? Sombras.NAMED.get(-id - 1) : divina(id) ? "divina" : "subalma"));
    }

    private void tropas() {
        int aqui = -1;
        for (int i = 0; i < 8; i++) {
            aqui = on("s_" + i) > .5f ? i : aqui;
        }
        int total = Sombras.NAMED.size() + data.getInt("s") + data.getInt("m") + mortos().size();
        boolean f = aqui >= 0 && fechada(-aqui - 1);
        cabecalho(aqui < 0 ? title.getString() : f ? "???" : nome(-aqui - 1), aqui < 0 ? tr("monte") : f ? tr("libera", Sombras.from(aqui)) : sobre(-aqui - 1));
        float o = a.fora;
        if (lista) {
            levantadas(48 + o, 206 - o * 2 + 24, total);
            return;
        }
        for (int j = 0; j < 2; j++) {
            int id = j == 0 ? SOLDADO : MAGO, tem = tenho(id), n = j == 0 ? soldados : magos;
            float y = 54 + o * .8f + j * 34, v = on("t_" + j);
            p.caixa(mist(0x22243E, r[2], v), X, y, W, 31);
            p.caixa(r[4], X, y, 2, 31);
            rosto(id, X + 4, y + 3, 25, data.getInt(j == 0 ? "s" : "m") > 0 ? 1 : .3f, true);
            a.esc(nome(id), X + 32, y + 6, PAPEL);
            int ca = caidos(id);
            a.esc(ca > 0 ? tr("de", tem) + "  +" + ca : tr("de", tem), X + 32, y + 18, ca > 0 ? 0xFFBE78 : APAG);
            if (saiu < 0) {
                bota("t_" + j, X, y, W - 68, 31, () -> abreFicha(id), () -> abreFicha(id));
            }
            muda("-", id, X + W - 63, y + 7, -1);
            a.esc(String.valueOf(n), X + W - 32.5f, y + 10, BRANCO, 5, 0, 1, true, -1);
            muda("+", id, X + W - 19, y + 7, 1);
        }
        levantadas(124 + o * .6f, 84, total);
    }

    private void muda(String s, int id, float x, float y, int d) {
        String k = "n" + s + id;
        float v = on(k);
        p.caixa(v > .5f ? PAPEL : r[3], x, y, 16, 17);
        p.caixa(v > .5f ? TINTA : PAPEL, x + 4, y + 7, 8, 2);
        if (d > 0) {
            p.caixa(v > .5f ? TINTA : PAPEL, x + 7, y + 4, 2, 8);
        }
        if (saiu < 0) {
            bota(k, x - 1, y - 3, 18, 23, () -> quanto(id, d * (hasShiftDown() ? 1 : 5)), () -> quanto(id, d));
        }
    }

    private void quanto(int id, int d) {
        int de = id == SOLDADO ? soldados : magos, n = Mth.clamp(de + d, 0, tenho(id));
        if (id == SOLDADO) {
            soldados = n;
        } else {
            magos = n;
        }
        grupo = fichaGrupo ? grupo : -1;
        a.toca(n == de ? "tranca" : "passa", n == de ? -14 : -6);
    }

    // The ones raised from the dead, in fives; the last square opens all of them.
    private void levantadas(float y, float alto, int total) {
        List<Integer> l = mortos();
        a.esc(tr("levantadas"), X, y, r[6]);
        a.esc(total + "/100", X + W, y, total >= 100 ? RUIM : APAG, 3, 1, 1, false, -1);
        if (l.isEmpty()) {
            linhas(tr("vazio_mortos"), X, y + 14, W, APAG);
            if (data.getInt("s") + data.getInt("m") == 0) {
                linhas(tr("vazio_exercito"), X, y + 40, W, APAG);
            }
            return;
        }
        float cw = (W - 8) / 5, topo = y + 12;
        int filas = Math.max(1, (int) ((alto - 8) / 37)), cabem = filas * 5;
        boolean mais = !lista && l.size() > cabem;
        int max = lista ? Math.max(0, (l.size() + 5) / 5 - filas) : 0;
        rola = Mth.clamp(rola, 0, max);
        int ini = lista ? Math.round(rola) * 5 : 0, mostra = mais ? cabem - 1 : Math.min(l.size() - ini, lista && ini + cabem > l.size() ? l.size() - ini : cabem);
        String dito = "";
        float dx = 0, dy = 0;
        for (int k = 0; k <= mostra; k++) {
            float x = X + k % 5 * (cw + 2), yy = topo + k / 5 * 37;
            if (k == mostra) {
                if (!mais && !(lista && k < cabem)) {
                    break;
                }
                float v = on("ex_m");
                p.caixa(mist(0x1E2036, r[3], v), x, yy, cw, 34);
                a.esc(lista ? "x" : "+" + (l.size() - mostra), x + cw / 2, yy + 13, PAPEL, 4, 0, 1, false, -1);
                if (saiu < 0) {
                    bota("ex_m", x, yy, cw, 34, () -> {
                        lista = !lista;
                        rola = 0;
                        a.toca("folha", -9);
                    });
                }
                break;
            }
            int id = l.get(ini + k), ds = descansa(id);
            boolean o = ESCOLHA.contains(id), dv = divina(id), ch = cheio(id);
            float v = on("ex_" + id);
            p.caixa(o ? PAPEL : dv ? DOURADO[4] : 0x464A6E, x - 1, yy - 1, cw + 2, 36);
            p.caixa(o ? r[3] : 0x101122, x, yy, cw, 34);
            rosto(id, x + (cw - 22) / 2, yy + 5 - v * 2, 22, ds > 0 || ch ? .4f : 1, o);
            for (int q = 0; q < (dv ? 2 : 0); q++) {
                p.caixa(OURO, x + 2 + q * 5, yy + 2, 3, 3);
            }
            if (fora(id)) {
                p.caixa(OURO, x + cw - 7, yy + 2, 5, 5);
            }
            if (ds > 0) {
                a.esc(Sombras.clock(ds), x + cw / 2, yy + 26, 0xFFBE78, 2, 0, 1, false, TINTA);
            }
            if (saiu < 0) {
                bota("ex_" + id, x - 1, yy - 1, cw + 2, 36, () -> {
                    if (ds > 0 || cheio(id)) {
                        a.toca("tranca", -8);
                        avisa(ds > 0 ? tr("descansando", Sombras.clock(ds)) : tr("campo_cheio", Sombras.SOULS));
                        return;
                    }
                    if (!ESCOLHA.remove(id)) {
                        ESCOLHA.add(id);
                    }
                    grupo = -1;
                    a.toca(ESCOLHA.contains(id) ? "liga" : "clica", -8);
                }, () -> abreFicha(id));
            }
            if (v > .5f) {
                dito = nome(id);
                dx = x + cw / 2;
                dy = yy + 34;
            }
        }
        if (max > 0) {
            float h = filas * 37 - 3, b = h * filas / (filas + max);
            p.caixa(0x282A42, X + W + 3, topo, 2, h);
            p.caixa(r[5], X + W + 3, topo + (h - b) * rola / max, 2, b);
        }
        if (!dito.isEmpty()) {
            float w = p.larg(dito) + 14, x = Mth.clamp(dx - w / 2, X - 20, GW - w - 6);
            a.placa(x, dy, w, 12, PAPEL);
            a.esc(dito, x + w / 2 + 2, dy + 3, TINTA, 3, 0, 1, false, -1);
        }
    }

    // ---------------------------------------------------------------- the page of one of them

    private void abreFicha(int id) {
        if (id < 0 && fechada(id)) {
            a.toca("tranca", -9);
            avisa(tr("libera", Sombras.from(-id - 1)));
            return;
        }
        guardaNome();
        fechaFicha();
        ficha = id;
        if (id > SOLDADO) {
            escreve(nome(id));
        }
        a.toca("folha", -9);
    }

    private void abreGrupo() {
        fichaGrupo = true;
        escreve(grupos().getCompound(grupo).getString("n"));
    }

    // The game's own text box does the typing; it is painted here.
    private void escreve(String s) {
        campo = new EditBox(font, 0, 0, 400, 14, Component.translatable(KEY + "nome"));
        campo.setMaxLength(24);
        campo.setValue(s);
    }

    private void fechaFicha() {
        ficha = 0;
        fichaGrupo = false;
        solta = 0;
        campo = null;
    }

    private void guardaNome() {
        if (campo == null) {
            return;
        }
        String s = campo.getValue().strip();
        if (fichaGrupo && grupo >= 0) {
            CompoundTag g = grupos().getCompound(grupo);
            if (!s.isEmpty() && !s.equals(g.getString("n"))) {
                pede(JwNet.ASK_GROUP, junta(membros(g), grupo, 0, g.getInt("s"), g.getInt("m")), s);
            }
        } else if (ficha != 0 && !s.equals(nome(ficha))) {
            pede(JwNet.ASK_RENAME, new float[] {ficha}, s);
        }
        campo.setFocused(false);
    }

    private void caixaNome(float y) {
        boolean f = campo.isFocused();
        float v = on("nome");
        p.caixa(f ? PAPEL : mist(0x464A6E, r[5], v), X - 1, y - 1, W + 2, 19);
        p.caixa(0x101122, X, y, W, 17);
        String s = campo.getValue();
        while (p.larg(s, 4, false) > W - 14 && !s.isEmpty()) {
            s = f ? s.substring(1) : s.substring(0, s.length() - 1);
        }
        a.esc(s, X + 6, y + 4.4f, PAPEL, 4, -1, 1, false, -1);
        if (f && (int) (a.t / 450) % 2 == 0) {
            int c0 = Math.max(0, campo.getCursorPosition() - (campo.getValue().length() - s.length()));
            p.caixa(r[6], X + 7 + p.larg(s.substring(0, Math.min(c0, s.length())), 4, false), y + 3, 1, 11);
        }
        bota("nome", X, y, W, 17, () -> campo.setFocused(true));
    }

    private float botao(String id, String t, float x, float y, float w, boolean aceso, boolean ruim, Runnable faz) {
        float v = on(id);
        p.caixa(ruim ? mist(0x5A1C20, 0xD2323A, v) : aceso ? r[3] : mist(0x282A42, PAPEL, v), x, y, w, 19);
        a.esc(p.cabeLinha(t, w - 6, 3, false), x + w / 2, y + 6, v > .5f && !aceso && !ruim ? TINTA : PAPEL, 3, 0, 1, false, -1);
        if (saiu < 0) {
            bota(id, x, y - 1, w, 21, faz);
        }
        return y + 22;
    }

    private void paginaDe(int id) {
        boolean tropa = id <= SOLDADO;
        float y = 14 + a.fora;
        // its picture, on the light of a moon
        p.caixa(r[1], X, y, W, 74);
        Traco.bola(p, X + W / 2, y + 40, 32, r[3], 1);
        p.corta(X, y, X + W, y + 74);
        if (id < 0) {
            sombra(arte(id), X + W / 2, y + 82, 92, 1, 0, 1);
        } else {
            X1Arte.Modo m = Cena.modo(1, r[6]).tinta(.5f);
            m.cor = r[3];
            c.gente(corpo(id), X + W / 2, y + 104, 3, -14, Poses.GUARDA, m);
        }
        p.livre();
        y += 80;
        if (tropa) {
            a.esc(nome(id), X, y + 2, PAPEL, 5, -1, 1, true, -1);
        } else {
            caixaNome(y);
        }
        y += 23;
        int ds = tropa ? caidos(id) : descansa(id);
        y += linhas(ds > 0 ? tropa ? tr("caidos", ds, Sombras.clock(proximo(id))) : tr("descansando", Sombras.clock(ds)) : cheio(id) ? tr("campo_cheio", Sombras.SOULS) : sobre(id), X, y, W,
                ds > 0 ? 0xFFBE78 : r[6]) + 4;
        if (tropa) {
            int n = id == SOLDADO ? soldados : magos;
            muda("-", id, X, y, -1);
            a.esc(n + " / " + tenho(id), X + W / 2, y + 4, BRANCO, 4, 0, 1, false, -1);
            muda("+", id, X + W - 16, y, 1);
            y += 22;
        } else if (fora(id)) {
            y = botao("f_volta", tr("chamar_volta"), X, y, W, false, false, () -> {
                pede(JwNet.ASK_RECALL, new float[] {id}, "");
                a.toca("puxa", -7);
            });
        }
        if (tropa || id > 0) {
            if (solta == 0) {
                y = botao("f_solta", tr("dispensar"), X, y, W, false, true, () -> {
                    solta = tropa ? Math.max(1, id == SOLDADO ? soldados : magos) : 1;
                    a.toca("tranca", -9);
                });
            } else {
                y += linhas(tr(solta > 1 || tropa ? "certeza_n" : "certeza", tropa ? solta : nome(id)), X, y, W, 0xFFD2CC) + 3;
                int n = solta;
                botao("f_sim", tr("sim"), X, y, W / 2 - 2, false, true, () -> {
                    solta = 0;
                    pede(JwNet.ASK_DISCARD, new float[] {id, n}, "");
                    a.toca("solta", -8);
                });
                y = botao("f_nao", tr("nao"), X + W / 2 + 2, y, W / 2 - 2, false, false, () -> solta = 0);
            }
        }
        volta();
    }

    private void paginaGrupo() {
        CompoundTag g = grupos().getCompound(grupo);
        float y = 14 + a.fora;
        a.esc(tr("nome_grupo"), X, y, r[6]);
        caixaNome(y + 13);
        y += 40;
        List<Integer> l = new ArrayList<>(membros(g));
        if (g.getInt("s") > 0) {
            l.add(SOLDADO);
        }
        if (g.getInt("m") > 0) {
            l.add(MAGO);
        }
        float cw = (W - 8) / 5;
        for (int k = 0; k < Math.min(15, l.size()); k++) {
            float x = X + k % 5 * (cw + 2), yy = y + k / 5 * 33;
            p.caixa(0x101122, x, yy, cw, 30);
            rosto(l.get(k), x + (cw - 22) / 2, yy + 4, 22, 1, true);
            int n = l.get(k) == SOLDADO ? g.getInt("s") : l.get(k) == MAGO ? g.getInt("m") : 0;
            if (n > 0) {
                a.esc(String.valueOf(n), x + cw - 1, yy + 22, BRANCO, 3, 1, 1, false, TINTA);
            }
        }
        y += Math.min(3, (l.size() + 4) / 5) * 33 + 6;
        botao("g_apaga", tr("apagar_grupo"), X, y, W, false, true, () -> {
            pede(JwNet.ASK_GROUP, new float[] {grupo, 1}, "");
            grupo = -1;
            fechaFicha();
            a.toca("solta", -8);
        });
        volta();
    }

    private void volta() {
        botao("f_fecha", tr("voltar"), X, 248 - a.fora, W, false, false, () -> {
            guardaNome();
            fechaFicha();
            a.toca("folha", -10);
        });
    }

    // How long his stamina holds this army, and what to do with it.
    private void pe(float q) {
        float o = a.fora;
        int cu = custo();
        if (ficha == 0 && !fichaGrupo) {
            if (!lista) {
                double s = cu == 0 ? 0 : data.getDouble("dura") / cu;
                String t = cu == 0 ? tr("estamina_dica") : s > 1200 ? tr("estamina_sempre") : s >= 90 ? tr("estamina_min", Math.round(s / 60)) : tr("estamina_s", Math.max(1, Math.round(s)));
                a.esc(p.cabeLinha(t, W, 3, false), X, 218 - o * .4f, PAPEL);
                p.caixa(0x282A42, X, 230 - o * .4f, W, 8);
                float g = cu == 0 ? 0 : lim((float) s / 420) * W;
                int vc = s < 120 ? 0xF07846 : 0x78DC78;
                for (int k = 0; k < g; k += 9) {
                    p.caixa(vc, X + k, 230 - o * .4f, Math.min(9, g - k), 8);
                    p.caixa(mist(vc, BRANCO, .35f), X + k, 230 - o * .4f, Math.min(2, g - k), 8);
                }
                boolean junto = data.getBoolean("seguir");
                botao("a_seg", tr(junto ? "seguindo" : "paradas"), X, 248 - o, W / 2 - 2, junto, false, () -> {
                    data.putBoolean("seguir", !junto);
                    pede(JwNet.ASK_FOLLOW, new float[] {junto ? 0 : 1}, "");
                    a.toca("clica", -8);
                });
                botao("a_lim", tr("limpar"), X + W / 2 + 2, 248 - o, W / 2 - 2, false, false, () -> {
                    ESCOLHA.clear();
                    soldados = magos = 0;
                    grupo = -1;
                    a.toca("folha", -8);
                });
            }
            if (emCampo() > 0) {
                botao("a_rec", tr("recolher"), X, 270 - o, W, false, false, () -> {
                    pede(JwNet.ASK_RECALL, new float[] {0}, "");
                    a.toca("puxa", -7);
                });
            } else {
                a.esc(p.cabeLinha(tr("direito"), W, 3, false), X + W / 2, 277 - o, APAG, 3, 0, 1, false, -1);
            }
        }
        float v = on("a_inv"), y = 298 - o, h = 44;
        boolean da = cu > 0;
        p.caixa(0, X + 3, y + 4, W, h);
        for (int j = 0; j < h; j++) {
            p.caixa(da ? mist(r[4], r[6], v * .7f + (j < 3 ? .4f : 0)) : 0x343442, X - 3 + dente(j, 3) * .5f, y + j, W + 6, 1);
        }
        if (da) {
            int u = Mth.floor(q / 140);
            for (int k = 0; k < 30; k++) {
                if (Palco.hash(k, u) > .4f) {
                    p.caixa(r[3], X + Palco.hash(k, 2) * W, y + h - 3 - Palco.hash(k, u) * 20, 3, 3, .7f);
                }
            }
        }
        String t = tr("invocar").toUpperCase(java.util.Locale.ROOT);
        a.titulo(t, X + W / 2, y + 22, cabe(t, W - 14, 8, true), da ? PAPEL : 0x827E8A, BRANCO, -1, 1);
        if (saiu < 0) {
            bota("a_inv", X - 3, y - 2, W + 8, h + 6, () -> {
                if (custo() == 0) {
                    a.toca("tranca", -8);
                    return;
                }
                guardaNome();
                pede(JwNet.ASK_SUMMON, junta(List.copyOf(ESCOLHA), soldados, magos), "");
                saiu = te;
                treme = 16;
                limpa();
                a.toca("forcadv", -5);
            });
        }
    }

    // ---------------------------------------------------------------- the wheel

    // The groups first, then the ones with a name, eight in all.
    private List<Fatia> fatias() {
        List<Fatia> l = new ArrayList<>();
        for (Tag t : grupos()) {
            CompoundTag g = (CompoundTag) t;
            List<Integer> quem = membros(g);
            int s = Math.min(g.getInt("s"), tenho(SOLDADO)), m = Math.min(g.getInt("m"), tenho(MAGO));
            // a group whose troop is all down keeps its place
            boolean tropa = Math.min(g.getInt("s"), data.getInt("s")) + Math.min(g.getInt("m"), data.getInt("m")) > 0;
            if (!quem.isEmpty() || tropa) {
                l.add(new Fatia(g.getString("n"), quem, s, m, quem.size() + s + m, tropa));
            }
        }
        for (int id : new int[] {-1, -2, -3, -6, -5, -8, -4, -7}) {
            if (l.size() < 8) {
                l.add(new Fatia(nome(id), List.of(id), 0, 0, 1, false));
            }
        }
        return l.subList(0, Math.min(8, l.size()));
    }

    private boolean estaFora(Fatia s) {
        return s.n > 0 && s.quem.stream().allMatch(this::fora) && data.getInt("fs") >= s.s && data.getInt("fm") >= s.m;
    }

    // The tier that opens it, when none of it is his yet. -1: some of it is.
    private int libera(Fatia s) {
        return s.tropa || s.quem.isEmpty() || !s.quem.stream().allMatch(this::fechada) ? -1 : s.quem.stream().mapToInt(id -> Sombras.from(-id - 1)).max().orElse(-1);
    }

    // Nobody of it can come yet: the ticks until the first. 0: it can be called.
    private int espera(Fatia s) {
        if (s.s + s.m > 0 || s.quem.stream().anyMatch(id -> descansa(id) <= 0)) {
            return 0;
        }
        int pri = s.quem.stream().mapToInt(this::descansa).min().orElse(REPOE);
        return !s.tropa ? pri : Math.min(pri, Math.min(caidos(SOLDADO) > 0 ? proximo(SOLDADO) : REPOE, caidos(MAGO) > 0 ? proximo(MAGO) : REPOE));
    }

    private void escolhe() {
        if (aponta >= 0 && aponta < fatias.size()) {
            Fatia s = fatias.get(aponta);
            if (estaFora(s)) {
                s.quem.forEach(id -> pede(JwNet.ASK_RECALL, new float[] {id}, ""));
                if (s.s > 0) {
                    pede(JwNet.ASK_RECALL, new float[] {SOLDADO}, "");
                }
                if (s.m > 0) {
                    pede(JwNet.ASK_RECALL, new float[] {MAGO}, "");
                }
            } else {
                pede(JwNet.ASK_SUMMON, junta(s.quem, s.s, s.m), "");
            }
        }
        onClose();
    }

    private void roda() {
        float e = passa(tempo(0, 300), 1.1f), cx = 320, cy = 176, dx = a.mouseX() - cx, dy = a.mouseY() - cy, q = a.t;
        int n = fatias.size(), ap = -1;
        if (Math.hypot(dx, dy) > 30) {
            ap = Math.floorMod((int) Math.round((Math.atan2(dy, dx) + Math.PI / 2) / (Math.PI * 2) * 8), 8);
            ap = ap < n ? ap : -1;
        }
        if (ap != aponta) {
            aponta = ap;
            apontou = te;
            if (ap >= 0) {
                a.toca("passa", -10);
            }
        }
        a.cobre(r[0], .62f * lim(e));
        float ri = 70 * e, re = 150 * e;
        for (int k = 0; k < n; k++) {
            Fatia s = fatias.get(k);
            float g0 = -Mth.HALF_PI + (k - .5f) / 8 * Mth.TWO_PI + .03f, g1 = g0 + Mth.TWO_PI / 8 - .06f, gm = (g0 + g1) / 2;
            boolean sou = k == ap, fo = estaFora(s);
            float ex = sou ? 10 : 0;
            int lib = libera(s), es = espera(s);
            garra(cx + Mth.cos(gm) * ex, cy + Mth.sin(gm) * ex, ri - 3, re + 4, g0, g1, sou ? PAPEL : fo ? r[5] : r[3], 1, k, q);
            garra(cx + Mth.cos(gm) * ex, cy + Mth.sin(gm) * ex, ri, re, g0, g1, sou ? r[3] : 0x0C0D1E, .97f, k, q);
            float m = (ri + re) / 2 + ex, x = cx + Mth.cos(gm) * m, y = cy + Mth.sin(gm) * m;
            List<Integer> l = new ArrayList<>(s.quem);
            if (s.s > 0) {
                l.add(SOLDADO);
            }
            if (s.m > 0) {
                l.add(MAGO);
            }
            String nm = p.cabeLinha(s.nome, 62, 3, false);
            if (lib >= 0) {
                p.caixa(0x22243C, x - 15, y - 18, 30, 30);
                c.cadeado(x + .5f, y - 2, r[5]);
                a.esc(tr("tier", lib), x, y + 17, APAG, 3, 0, 1, false, -1);
                continue;
            }
            if (l.size() > 1) {
                int z = Math.min(3, l.size());
                for (int j = 0; j < z; j++) {
                    rosto(l.get(j), x - 12 + (j - (z - 1) / 2f) * 15, y - 19 + j % 2 * 7, 24, es > 0 ? .3f : 1, true);
                }
            } else if (!l.isEmpty()) {
                float z = l.get(0) > 0 ? 28 : sou ? 46 : 40;
                rosto(l.get(0), x - z / 2, y - z / 2 - 5, z, es > 0 ? .3f : 1, true);
            }
            a.esc(es > 0 ? Sombras.clock(es) : nm, x, y + 18, es > 0 ? 0xFFBE78 : sou ? BRANCO : r[6], sou && p.larg(nm, 4, false) < 66 ? 4 : 3, 0, 1, false, TINTA);
            if (fo) {
                p.caixa(TINTA, x + 13, y - 25, 9, 9);
                p.caixa(OURO, x + 14, y - 24, 7, 7);
            }
        }
        // the middle: whoever is pointed at, in full
        for (int y = -62; y <= 62; y++) {
            float l = Mth.sqrt(62 * 62 - y * y) * e;
            p.caixa(r[4], cx - l - 2, cy + y, l * 2 + 4, 1);
            p.caixa(mist(r[4], r[2], Math.abs(y + 14) / 62f), cx - l, cy + y, l * 2, 1);
        }
        float v = passa((te - apontou) / 240, 1.2f);
        if (ap < 0) {
            Traco.fogo(p::caixa, cx, cy + 56, 24, 70, r, q, .6f);
            c.gente(eu, cx, cy + 58, 10 / 3f, 0, Poses.CALMO, Cena.modo(1.34f, PAPEL));
        } else {
            Fatia s = fatias.get(ap);
            int lib = libera(s), es = espera(s);
            List<Integer> l = new ArrayList<>(s.quem);
            if (s.s > 0) {
                l.add(SOLDADO);
            }
            if (s.m > 0) {
                l.add(MAGO);
            }
            int z = Math.min(4, l.size());
            for (int j = 0; j < z; j++) {
                int id = l.get(j);
                float x = cx + (j - (z - 1) / 2f) * 34, h = z > 1 ? 116 : id == -6 || id == -8 ? 170 : 158;
                if (id < 0) {
                    sombra(arte(id), x, cy + (z > 1 ? 60 : 66) + (1 - v) * 26, h, lib >= 0 ? 0 : es > 0 ? .25f : 1, 0, 1);
                } else {
                    X1Arte.Modo m = Cena.modo(1, r[6]).tinta(.45f);
                    m.cor = r[3];
                    c.gente(corpo(id), x, cy + 60 + (1 - v) * 20, z > 1 ? 2.6f : 3.4f, -14, Poses.GUARDA, m);
                }
            }
            if (lib >= 0) {
                for (int t = -1; t < 2; t += 2) {
                    p.caixa(r[5], cx + t * 6 - 2, cy - 28, 4, 2);
                }
            }
            String nm = lib >= 0 ? "???" : s.nome;
            float k = cabe(nm, 170, 6, true), w = p.larg(nm, k, true) + 30;
            a.placa(cx - w / 2 - 4, cy + 42, w, 22, PAPEL);
            a.esc(nm, cx, cy + 53 - k * 1.1f, TINTA, k, 0, 1, true, -1);
            String sb = estaFora(s) ? tr("soltar_recolhe") : lib >= 0 ? tr("libera", lib) : es > 0 ? tr("volta_em", Sombras.clock(es)) : l.size() == 1 && l.get(0) > SOLDADO ? sobre(l.get(0)) : tr("n_sombras", s.n);
            float w2 = p.larg(sb, 4, false) + 30;
            a.placa(cx - w2 / 2 - 3, 336 - a.fora, w2, 18, TINTA);
            a.esc(sb, cx, 341 - a.fora, r[6], 4, 0, 1, false, -1);
        }
        etiqueta(tr("segure", Keybinds.EXTRA_ABILITY.getTranslatedKeyMessage().getString()), 10 + a.lado, 336 - a.fora, 16, PAPEL, TINTA);
        int f = emCampo();
        String t = f > 0 ? tr("n_campo", f) : tr("ninguem_campo");
        etiqueta(t, GW - 28 - a.lado - p.larg(t), 336 - a.fora, 16, f > 0 ? OURO : APAG, TINTA);
    }

    // A slice with ragged ends.
    private void garra(float cx, float cy, float ri, float re, float g0, float g1, int cor, float al, int k, float q) {
        int n = 14, z = com.starkinhon.battlegroundsmod.client.livro.Pincel.cor(cor, al);
        for (int j = 0; j < n; j++) {
            float a0 = mix(g0, g1, j / (float) n), a1 = mix(g0, g1, (j + 1) / (float) n), r0 = re + (j % 2 == 1 ? -3 : 2) + sen(q / 300 + j * 2 + k) * 1.2f,
                    r1 = re + (j % 2 == 0 ? -3 : 2) + sen(q / 300 + (j + 1) * 2 + k) * 1.2f;
            p.quatro(new float[] {cx + Mth.cos(a0) * ri, cy + Mth.sin(a0) * ri, cx + Mth.cos(a0) * r0, cy + Mth.sin(a0) * r0, cx + Mth.cos(a1) * r1, cy + Mth.sin(a1) * r1,
                    cx + Mth.cos(a1) * ri, cy + Mth.sin(a1) * ri}, z, z, z, z);
        }
    }

    // ---------------------------------------------------------------- mouse and keys

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        if (modo != 1 || saiu >= 0) {
            return true;
        }
        olha();
        if (campo != null && campo.isFocused() && !em.equals("nome")) {
            guardaNome();
        }
        aciona(botao == 1);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (modo == 1) {
            if (ficha <= SOLDADO) {
                quanto(ficha, (int) Math.signum(sy));
            } else if (em.endsWith("" + SOLDADO) || em.equals("t_0")) {
                quanto(SOLDADO, (int) Math.signum(sy));
            } else if (em.endsWith("" + MAGO) || em.equals("t_1")) {
                quanto(MAGO, (int) Math.signum(sy));
            } else {
                rola = Math.max(0, rola - (float) Math.signum(sy));
            }
        }
        return true;
    }

    @Override
    public boolean charTyped(char ch, int mods) {
        return campo != null && campo.isFocused() ? campo.charTyped(ch, mods) : super.charTyped(ch, mods);
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (modo != 1 || saiu >= 0) {
            if (k == GLFW.GLFW_KEY_ESCAPE) {
                super.onClose();
            }
            return true;
        }
        if (campo != null && campo.isFocused()) {
            if (k == GLFW.GLFW_KEY_ENTER || k == GLFW.GLFW_KEY_KP_ENTER || k == GLFW.GLFW_KEY_ESCAPE) {
                guardaNome();
            } else {
                campo.keyPressed(k, scan, mods);
            }
            return true;
        }
        if (Keybinds.EXTRA_ABILITY.matches(k, scan)) {
            onClose();
            return true;
        }
        if (k == GLFW.GLFW_KEY_ESCAPE && (ficha != 0 || fichaGrupo || lista)) {
            lista = false;
            fechaFicha();
            a.toca("folha", -10);
            return true;
        }
        return super.keyPressed(k, scan, mods);
    }

    @Override
    public void onClose() {
        if (modo == 1) {
            guardaNome();
        }
        super.onClose();
    }
}
