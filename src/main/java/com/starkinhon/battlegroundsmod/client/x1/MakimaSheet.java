// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.entra;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Tela;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

// The Ritual's sheet (forja/makima-ritual): a contract on old paper (preview makima.js, approved by Stark 2026-12-31), a line per
// puppet she has out (one, in her own blood, when she has none). The name is written by hand, not said in chat; the
// autocomplete offers only those she has seen (with her own eyes, through the rats, or in a fight), with their faces. " on a
// line repeats the one above (every blow on the same one). Enter on the last line signs it (her eye stamps it), Esc puts it
// away unwritten.
public final class MakimaSheet extends Folha {
    private static final ResourceLocation HAND = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "caveat");
    private static final String DITTO = "〃";
    private static final int VELHO = 0xEEE2C8, CARMIM = 0xAC2836, X = 150, W = 340;

    private record Known(String name, String origin, String type, List<String> aliases, String title) {
        // The name, or another one it answers to (the boss's id, the kind of mob).
        boolean starts(String q) {
            return name.toLowerCase(Locale.ROOT).startsWith(q) || aliases.stream().anyMatch(a -> a.toLowerCase(Locale.ROOT).startsWith(q));
        }

        boolean has(String q) {
            return name.toLowerCase(Locale.ROOT).contains(q) || aliases.stream().anyMatch(a -> a.toLowerCase(Locale.ROOT).contains(q));
        }
    }

    private final List<Known> known = new ArrayList<>();
    private final Map<String, ResourceLocation> rostos = new HashMap<>();
    private final String[] lines;
    private final boolean blood;
    private int line, sug;
    private String antes = "";
    // ms since it was signed, -1 = not yet
    private float selo = -1;
    private boolean sent;
    private Tela papel, olho;

    public MakimaSheet(int puppets, List<String> entries) {
        super(Component.translatable("gui.soulsbattlegrounds.makima.folha"));
        this.blood = puppets <= 0;
        this.lines = new String[Math.max(1, Math.min(3, puppets))];
        java.util.Arrays.fill(lines, "");
        for (String e : entries) {
            String[] p = e.split("\\|", -1);
            List<String> aliases = p.length > 3 && !p[3].isEmpty() ? List.of(p[3].split(",")) : List.of();
            known.add(new Known(p[0], p.length > 1 ? p[1] : "", p.length > 2 ? p[2] : "", aliases, p.length > 4 ? p[4] : ""));
        }
    }

    private static String tr(String k) {
        return I18n.get("gui.soulsbattlegrounds.makima." + k);
    }

    // ---------------------------------------------------------------- what it does

    @Override
    public void onClose() {
        if (!sent) {
            // Put away unwritten.
            sent = true;
            a.toca("fecha", -9);
            PacketDistributor.sendToServer(new ModPayloads.MkNames(List.of()));
        }
        super.onClose();
    }

    private List<Known> suggestions() {
        String q = lines[line].trim().toLowerCase(Locale.ROOT);
        List<Known> out = new ArrayList<>();
        if (q.isEmpty() || q.equals(DITTO)) {
            return out;
        }
        for (Known k : known) {
            if (k.starts(q)) {
                out.add(k);
            }
        }
        for (Known k : known) {
            if (!k.starts(q) && k.has(q)) {
                out.add(k);
            }
        }
        return out.size() > 4 ? out.subList(0, 4) : out;
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        if (selo >= 0) {
            return true;
        }
        if (c == '"' || c == '\'') {
            if (line > 0 && lines[line].isEmpty()) {
                lines[line] = DITTO;
                return true;
            }
            if (c == '"') {
                return true;
            }
        }
        if (c < 32 || lines[line].length() >= 48) {
            return false;
        }
        if (lines[line].equals(DITTO)) {
            lines[line] = "";
        }
        lines[line] += c;
        sug = 0;
        a.toca("folha", -20, 1.5f);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (selo >= 0) {
            return true;
        }
        List<Known> s = suggestions();
        String l = lines[line];
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE -> onClose();
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (!l.isEmpty()) {
                    lines[line] = Screen.hasControlDown() || l.equals(DITTO) ? "" : l.substring(0, l.length() - 1);
                } else if (line > 0) {
                    line--;
                }
                sug = 0;
            }
            case GLFW.GLFW_KEY_UP -> {
                if (!s.isEmpty()) {
                    sug = (sug + s.size() - 1) % s.size();
                } else if (line > 0) {
                    line--;
                }
            }
            case GLFW.GLFW_KEY_DOWN -> {
                if (!s.isEmpty()) {
                    sug = (sug + 1) % s.size();
                } else if (line < lines.length - 1) {
                    line++;
                }
            }
            case GLFW.GLFW_KEY_TAB -> {
                if (!s.isEmpty()) {
                    lines[line] = s.get(Math.min(sug, s.size() - 1)).name();
                    a.toca("clica", -8);
                }
            }
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                String typed = l.trim();
                if (!s.isEmpty() && s.stream().noneMatch(k -> k.name().equalsIgnoreCase(typed))) {
                    lines[line] = s.get(Math.min(sug, s.size() - 1)).name();
                    a.toca("clica", -8);
                    return true;
                }
                if (l.isBlank() && line > 0) {
                    lines[line] = DITTO;
                }
                if (line < lines.length - 1 && !Screen.hasControlDown()) {
                    line++;
                    sug = 0;
                } else {
                    sign();
                }
            }
            default -> {
                // the letters come by charTyped
                return false;
            }
        }
        return true;
    }

    private void sign() {
        List<String> names = new ArrayList<>();
        String last = "";
        for (int i = 0; i < lines.length; i++) {
            String t = lines[i].trim();
            if ((t.isEmpty() || t.equals(DITTO)) && !last.isEmpty()) {
                t = lines[i] = DITTO;
            }
            names.add(t);
            if (!t.isEmpty() && !t.equals(DITTO)) {
                last = t;
            }
        }
        if (last.isEmpty()) {
            a.toca("tranca", -8);
            avisa(tr("escreva"));
            return;
        }
        sent = true;
        selo = 0;
        treme = 9;
        a.toca("forca", -4);
        PacketDistributor.sendToServer(new ModPayloads.MkNames(names));
    }

    @Override
    protected void passo(float d) {
        if (selo >= 0) {
            selo += d;
            if (selo > 800) {
                onClose();
            }
        }
    }

    @Override
    public void removed() {
        super.removed();
        for (Tela t : new Tela[] {papel, olho}) {
            if (t != null) {
                t.fecha();
            }
        }
    }

    // ---------------------------------------------------------------- the paper

    @Override
    protected void pagina() {
        int n = lines.length, h = Math.max(212, 120 + n * 48);
        float vai = vai(lim((selo - 420) / 360)), e = passa(te / 360, 1.15f), tr = treme > .2f ? X1Arte.sen(te * .11) * treme * .5f : 0;
        float x0 = X + tr, Y = Math.round(40 - a.fora * .6f + (1 - e) * 330 + vai * 360);
        a.cobre(TINTA, .45f * lim(e) * (1 - vai));
        if (papel == null) {
            papel = folha(h);
        }
        p.imagem(papel.id, x0 - 10, Y - 4, W + 24, h + 12, 1);
        a.esc(tr("contrato"), x0 + 48, Y + 13, 0x7A1626, 7, -1, 1, true, -1);
        a.esc(tr(blood ? "folha_sangue" : "folha"), x0 + 48, Y + 35, 0x80604C);
        olho(x0 + W - 44, Y + 26, 20, CARMIM, .35f);
        int ink = blood ? 0x960C1E : 0x241C28;
        for (int i = 0; i < n; i++) {
            int s = i;
            float y = Y + 56 + i * 48;
            boolean sel = i == line && selo < 0;
            if (sel) {
                p.caixa(0xE2D0AC, x0 + 38, y + 2, W - 46, 36);
            }
            p.caixa(sel ? CARMIM : 0xC4B090, x0 + 44, y + 38, W - 60, sel ? 2 : 1);
            a.esc(String.valueOf(i + 1), x0 + 20, y + 20, sel ? CARMIM : 0x967C64, 5, 0, 1, false, -1);
            String t = lines[i];
            boolean ditto = t.equals(DITTO);
            float x = x0 + 50;
            ResourceLocation r = ditto ? null : rosto(t.trim());
            if (r != null) {
                p.caixa(TINTA, x - 1, y + 8, 26, 26);
                a.cabeca(r, x, y + 9, 24, 1);
                x += 32;
            }
            String s2 = ditto ? "\"      \"      \"" : t;
            float px = ditto ? 22 : 32, cabe = x0 + W - 22 - x, l = p.mao(HAND, s2, 0, 0, px, 0, 0);
            px = l > cabe ? px * cabe / l : px;
            l = p.mao(HAND, s2, x, y + 33, px, ink, 1);
            if (sel && te % 700 < 380) {
                p.caixa(TINTA, x + l + 2, y + 10, 2, 24);
            }
            bota("l:" + i, x0 + 38, y, W - 46, 40, () -> {
                if (selo < 0) {
                    line = s;
                    sug = 0;
                }
            });
        }
        if (selo < 0) {
            float v = on("assina"), y = Y + h - 30, x = x0 + W - 112;
            a.placa(x, y, 96, 20, mist(CARMIM, TINTA, v));
            a.esc(tr("assinar"), x + 51, y + 5.6f, BRANCO, 4, 0, 1, true, -1);
            bota("assina", x, y - 2, 104, 24, this::sign);
            conhecidos(x0, Y);
            String d = tr("folha_dica");
            float w = p.larg(d) + 26, b = 338 - a.fora;
            a.placa(320 - w / 2 - 3, b, w, 16, TINTA, .95f, .3f);
            a.esc(d, 322, b + 4.4f, PAPEL, 3, 0, 1, false, -1);
        } else {
            float k = lim(selo / 150);
            olho(x0 + W - 60, Y + h - 52, 38 * mix(2.4f, 1, entra(k)), 0xBA122A, k);
        }
        aviso(CARMIM);
    }

    // Who she knows, under the line being written.
    private void conhecidos(float x0, float Y) {
        List<Known> s = suggestions();
        String t = lines[line].trim();
        if (t.isEmpty() || t.equals(DITTO) || s.size() == 1 && s.get(0).name().equalsIgnoreCase(t)) {
            return;
        }
        if (!em.equals(antes)) {
            // the mouse on another one lights it, as the arrows do
            antes = em;
            if (em.startsWith("n:")) {
                sug = Integer.parseInt(em.substring(2));
            }
        }
        float y = Y + 56 + line * 48 + 42;
        if (s.isEmpty()) {
            a.placa(x0 + 44, y, 262, 25, TINTA);
            a.esc(tr("ninguem"), x0 + 60, y + 8.4f, APAG);
            return;
        }
        for (int i = 0; i < s.size(); i++) {
            Known k = s.get(i);
            float Y0 = y + i * 26;
            boolean z = i == Math.min(sug, s.size() - 1);
            int c = z ? 0xFFCECE : APAG;
            a.placa(x0 + 44, Y0, 262, 25, z ? CARMIM : TINTA);
            ResourceLocation r = rosto(k.name());
            if (r != null) {
                a.cabeca(r, x0 + 56, Y0 + 4, 17, 1);
            }
            String o = tr("origem." + k.origin());
            float cabe = 216 - p.larg(o);
            boolean dois = !k.title().isEmpty();
            a.esc(p.cabeLinha(k.name(), dois ? 216 : cabe, 4, false), x0 + 80, Y0 + (dois ? 3 : 7), PAPEL, 4, -1, 1, false, -1);
            if (dois) {
                a.esc(p.cabeLinha(k.title(), cabe, 3, false), x0 + 79, Y0 + 14.4f, c);
            }
            a.esc(o, x0 + 298, Y0 + (dois ? 14.4f : 8.4f), c, 3, 1, 1, false, -1);
            bota("n:" + i, x0 + 44, Y0, 268, 25, () -> {
                lines[line] = k.name();
                a.toca("clica", -8);
            });
        }
    }

    // The sheet itself: bitten edge, stains, the red margin (10 cells of air on the left, 4 above).
    private Tela folha(int h) {
        p.solta();
        Tela t = new Tela("contrato", W + 24, h + 12);
        int borda = mist(VELHO, 0x785432, .55f);
        for (int k = 0; k < 2; k++) {
            for (int y = -3; y < h + 3; y++) {
                float e = dente(y + 9, 4) * .8f, d = dente(y + 77, 9) * .8f;
                for (int x = Math.round(-3 + e); x < Math.round(W + 3 + d); x++) {
                    int c = k == 0 ? TINTA : x < Math.round(e) || x >= W + Math.round(d) || y < 0 || y >= h ? borda : VELHO, X = x + 10 + (k == 0 ? 4 : 0), Y = y + 4 + (k == 0 ? 4 : 0);
                    if (X >= 0 && X < W + 24 && Y >= 0 && Y < h + 12) {
                        t.p(X, Y, c, k == 0 ? 153 : 255);
                    }
                }
            }
        }
        int mancha = mist(VELHO, 0xD6C29C, .5f);
        for (int k = 0; k < 60; k++) {
            int x = 18 + (int) (Palco.hash(k, 1, 4) * (W - 22)), y = 8 + (int) (Palco.hash(k, 2, 4) * (h - 10)), s = 2 + (int) (Palco.hash(k, 3, 4) * 6);
            for (int j = 0; j < Math.max(1, s * .6f); j++) {
                for (int i = 0; i < s; i++) {
                    t.p(x + i, y + j, mancha, 255);
                }
            }
        }
        for (int y = 6; y < h + 2; y++) {
            t.p(44, y, 0xBE404A, 255);
            t.p(46, y, 0xBE404A, 255);
        }
        t.sobe();
        return t;
    }

    // Her eye in rings, with the ink missing here and there.
    private void olho(float x, float y, float r, int c, float al) {
        if (olho == null) {
            p.solta();
            olho = new Tela("olho", 77, 77);
            for (int j = -38; j <= 38; j++) {
                for (int i = -38; i <= 38; i++) {
                    double d = Math.hypot(i, j) / 38;
                    if (d < 1 && (d > .9 || d < .14 || (int) (d * 9) % 2 == 1) && Palco.hash(i + 90, j + 90, 7) > .08f) {
                        olho.p(i + 38, j + 38, 0xFFFFFF, 255);
                    }
                }
            }
            olho.sobe();
        }
        p.imagem(olho.id, x - r, y - r, r * 2, r * 2, 0, 0, 1, 1, c, al);
    }

    // The face of who is called that among the ones she knows; null when it has none to show.
    private ResourceLocation rosto(String nome) {
        for (Known k : known) {
            if (k.name().equalsIgnoreCase(nome)) {
                return rostos.computeIfAbsent(k.name() + "|" + k.type(), c -> face(k));
            }
        }
        return null;
    }

    private static ResourceLocation face(Known k) {
        Minecraft mc = Minecraft.getInstance();
        if (k.type().equals("player")) {
            var i = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(k.name());
            return i == null ? null : i.getSkin().texture();
        }
        for (X1Arte.Ficha f : X1Arte.fichas()) {
            if (f.alma().power().id().equals(k.type())) {
                return f.pele();
            }
        }
        // anybody else shaped like a person: the head of its own skin
        for (String ns : new String[] {BattlegroundsMod.MODID, "minecraft"}) {
            EntityType<?> t = EntityType.byString(ns + ":" + k.type()).orElse(null);
            if (t == null || mc.level == null) {
                continue;
            }
            try {
                Entity e = t.create(mc.level);
                if (e instanceof LivingEntity v && mc.getEntityRenderDispatcher().getRenderer(v) instanceof LivingEntityRenderer<?, ?> r && r.getModel() instanceof HumanoidModel<?>) {
                    ResourceLocation im = pele(r, v);
                    try (var in = mc.getResourceManager().open(im); NativeImage n = NativeImage.read(in)) {
                        return n.getWidth() == n.getHeight() ? im : null;
                    }
                }
            } catch (RuntimeException | java.io.IOException ignored) {
                // no face, only the name
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T extends LivingEntity> ResourceLocation pele(LivingEntityRenderer<?, ?> r, LivingEntity v) {
        return ((LivingEntityRenderer<T, ?>) r).getTextureLocation((T) v);
    }
}
