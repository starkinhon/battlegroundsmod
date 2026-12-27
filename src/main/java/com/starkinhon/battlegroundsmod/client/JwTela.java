// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.joml.Matrix4f;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.JwNet;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Sombras;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

// Jinwoo's B, the Arsenal de Sombras. A tap opens the window: every shadow he has, one or several to call, how many of the troop,
// up to eight saved groups, names, and the button that lets one go for good. Held, a wheel of eight: point and let go; one that
// is already out is called back instead.
public final class JwTela extends Screen {
    private static final int BLUE = 0x3F8CFF, STRONG = 0x1F6CF0, PALE = 0x8FB4EA, WHITE = 0xFFEAF4FF, SOLDIER = -101, MAGE = -102, HOLD = 4;
    private static final String KEY = "gui.soulsbattlegrounds.jinwoo.";

    // what is chosen stays from one time to the next
    private static final Set<Integer> CHOSEN = new LinkedHashSet<>(List.of(-1));
    private static int soldiers, mages, group = -1, focus = -1;

    private record Btn(int x, int y, int w, int h, Component text, int style, boolean on, Runnable run) {
        boolean has(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private record Card(int id, int x, int y, int size) {
    }

    private record Slice(String name, List<Integer> who, int s, int m, int count, boolean troop) {
    }

    private CompoundTag data;
    // 0: not known yet, 1: the window, 2: the wheel
    private int mode, age;
    // the age when the server last told
    private int told;
    private final List<Btn> buttons = new ArrayList<>();
    private final List<Card> cards = new ArrayList<>();
    private final Map<String, ResourceLocation> skins = new HashMap<>();
    private final Map<String, Boolean> divine = new HashMap<>();
    private double scroll;
    private int most, letGo;
    private EditBox name, groupName;
    private List<Slice> slices = List.of();
    private int at;
    private float shown;

    private JwTela(CompoundTag data) {
        super(Component.translatable("ability.soulsbattlegrounds.jinwoo.4"));
        this.data = data;
    }

    // From the server (power/powers/jinwoo/Arsenal.sync).
    static void receive(CompoundTag data, boolean open) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof JwTela t) {
            t.data = data;
            t.told = t.age;
            t.clean();
            t.boxes();
        } else if (open && mc.screen == null) {
            mc.setScreen(new JwTela(data));
        }
    }

    // ---------- what he has ----------

    private List<Integer> all() {
        List<Integer> out = new ArrayList<>();
        for (int i = 1; i <= Sombras.NAMED.size(); i++) {
            out.add(-i);
        }
        if (data.getInt("s") > 0) {
            out.add(SOLDIER);
        }
        if (data.getInt("m") > 0) {
            out.add(MAGE);
        }
        for (Tag a : data.getList("almas", Tag.TAG_COMPOUND)) {
            out.add(((CompoundTag) a).getInt("u"));
        }
        return out;
    }

    private void clean() {
        List<Integer> have = all();
        CHOSEN.retainAll(have);
        CHOSEN.removeIf(this::closed);
        fit();
        soldiers = Math.min(soldiers, have(SOLDIER));
        mages = Math.min(mages, have(MAGE));
        if (!have.contains(focus)) {
            focus = -1;
        }
        if (group >= data.getList("grupos", Tag.TAG_COMPOUND).size()) {
            group = -1;
        }
    }

    private CompoundTag soul(int uid) {
        for (Tag a : data.getList("almas", Tag.TAG_COMPOUND)) {
            if (((CompoundTag) a).getInt("u") == uid) {
                return (CompoundTag) a;
            }
        }
        return new CompoundTag();
    }

    private Component called(int id) {
        if (id == SOLDIER || id == MAGE) {
            return Component.translatable(KEY + (id == SOLDIER ? "soldados" : "magos"));
        }
        if (id > 0) {
            return Component.literal(soul(id).getString("n"));
        }
        String k = Sombras.NAMED.get(-id - 1), n = data.getCompound("nomes").getString(k);
        return n.isEmpty() ? Component.translatable("jinwoo.soulsbattlegrounds." + k) : Component.literal(n);
    }

    private boolean out(int id) {
        for (int u : data.getIntArray("fora")) {
            if (u == id) {
                return true;
            }
        }
        return false;
    }

    // his tier does not give him this one yet
    private boolean closed(int id) {
        return id < 0 && id > SOLDIER && data.getInt("tier") > Sombras.from(-id - 1);
    }

    // what the souls out and the ones picked take of the field (Sombras.SOULS)
    private int taken() {
        int n = 0;
        for (int u : data.getIntArray("fora")) {
            n += u > 0 ? Sombras.room(divine(u)) : 0;
        }
        for (int id : CHOSEN) {
            n += id > 0 && !out(id) ? Sombras.room(divine(id)) : 0;
        }
        return n;
    }

    // no room in the field for this soul besides the others
    private boolean full(int id) {
        return id > 0 && !out(id) && !CHOSEN.contains(id) && taken() + Sombras.room(divine(id)) > Sombras.SOULS;
    }

    // of the picked, only who fits
    private void fit() {
        List<Integer> all = List.copyOf(CHOSEN);
        CHOSEN.clear();
        for (int id : all) {
            if (!full(id)) {
                CHOSEN.add(id);
            }
        }
    }

    // ticks a beaten one still rests
    private int rests(int id) {
        return Math.max(0, data.getCompound("descansa").getInt("" + id) - (age - told));
    }

    // the troop: one gets back up every 30 s (power/powers/jinwoo/Sombras.REFILL)
    private static final int REFILL = 600;

    private int down(int id) {
        int n = data.getInt(id == SOLDIER ? "cs" : "cm"), past = age - told - data.getInt(id == SOLDIER ? "ps" : "pm");
        return n == 0 ? 0 : Math.max(0, past < 0 ? n : n - 1 - past / REFILL);
    }

    // ticks until the next one is up
    private int next(int id) {
        int past = age - told - data.getInt(id == SOLDIER ? "ps" : "pm");
        return past < 0 ? -past : REFILL - past % REFILL;
    }

    private int have(int id) {
        return Math.max(0, data.getInt(id == SOLDIER ? "s" : "m") - down(id));
    }

    private boolean divine(int id) {
        look(id);
        return divine.getOrDefault(soul(id).getString("t"), false);
    }

    private int cost() {
        int c = soldiers + mages;
        for (int id : CHOSEN) {
            c += id < 0 ? 5 : divine(id) ? 8 : 4;
        }
        return c;
    }

    private int picked() {
        return CHOSEN.size() + soldiers + mages;
    }

    private static void ask(int kind, float[] f, String text) {
        PacketDistributor.sendToServer(new ModPayloads.JwAsk(kind, f, text));
    }

    private static float[] list(List<Integer> who, float... head) {
        int mask = 0;
        List<Integer> souls = new ArrayList<>();
        for (int id : who) {
            if (id < 0) {
                mask |= 1 << -id - 1;
            } else {
                souls.add(id);
            }
        }
        float[] f = new float[head.length + 1 + souls.size()];
        System.arraycopy(head, 0, f, 0, head.length);
        f[head.length] = mask;
        for (int i = 0; i < souls.size(); i++) {
            f[head.length + 1 + i] = souls.get(i);
        }
        return f;
    }

    // ---------- the screen ----------

    @Override
    protected void init() {
        name = null;
        groupName = null;
        if (mode == 1) {
            boxes();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        // the world goes on behind it
    }

    private static boolean down() {
        if (Keybinds.EXTRA_ABILITY.isDown()) {
            return true;
        }
        var key = Keybinds.EXTRA_ABILITY.getKey();
        long w = Minecraft.getInstance().getWindow().getWindow();
        return key.getType() == InputConstants.Type.MOUSE ? org.lwjgl.glfw.GLFW.glfwGetMouseButton(w, key.getValue()) == 1 : InputConstants.isKeyDown(w, key.getValue());
    }

    @Override
    public void tick() {
        age++;
        if (mode == 0) {
            if (!down()) {
                mode = 1;
                clean();
                boxes();
            } else if (age > HOLD) {
                mode = 2;
                slices = slices();
            }
        } else if (mode == 2 && !down()) {
            choose();
        }
        if (minecraft.player == null || !minecraft.player.isAlive()) {
            onClose();
        }
    }

    // ---------- the window ----------

    private int x0, y0, x1, y1, side, foot;

    private void frame() {
        x0 = Math.max(6, (width - 560) / 2);
        x1 = width - x0;
        y0 = Math.max(5, (height - 330) / 2);
        y1 = height - y0;
        side = Math.min(150, (x1 - x0) / 3);
        foot = 48;
    }

    // The two name boxes, for whoever is looked at now.
    private void boxes() {
        if (mode != 1) {
            return;
        }
        frame();
        boolean f = name != null && name.isFocused(), q = groupName != null && groupName.isFocused();
        if (!f) {
            if (name != null) {
                removeWidget(name);
            }
            name = null;
            if (focus > SOLDIER) {
                name = new EditBox(font, x1 - side + 6, y0 + 20 + picture() + 5, side - 12, 14, Component.translatable(KEY + "nome"));
                name.setMaxLength(24);
                name.setValue(called(focus).getString());
                name.moveCursorToStart(false);
                addRenderableWidget(name);
            }
        }
        if (!q) {
            if (groupName != null) {
                removeWidget(groupName);
            }
            groupName = null;
            if (group >= 0) {
                groupName = new EditBox(font, x1 - side + 6, y1 - foot - 36, side - 12, 14, Component.translatable(KEY + "nome_grupo"));
                groupName.setMaxLength(24);
                groupName.setValue(data.getList("grupos", Tag.TAG_COMPOUND).getCompound(group).getString("n"));
                groupName.moveCursorToStart(false);
                addRenderableWidget(groupName);
            }
        }
    }

    private int picture() {
        return Math.min((side - 2) * 9 / 16, (y1 - y0) / 4);
    }

    private void named() {
        if (name != null && !name.getValue().strip().equals(called(focus).getString())) {
            ask(JwNet.ASK_RENAME, new float[] {focus}, name.getValue().strip());
        }
        if (groupName != null && group >= 0) {
            CompoundTag g = data.getList("grupos", Tag.TAG_COMPOUND).getCompound(group);
            if (!groupName.getValue().isBlank() && !groupName.getValue().strip().equals(g.getString("n"))) {
                List<Integer> who = members(g);
                ask(JwNet.ASK_GROUP, list(who, group, 0, g.getInt("s"), g.getInt("m")), groupName.getValue().strip());
            }
        }
    }

    private List<Integer> members(CompoundTag g) {
        List<Integer> who = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            if ((g.getInt("k") >> i & 1) != 0) {
                who.add(-1 - i);
            }
        }
        for (int u : g.getIntArray("a")) {
            if (soul(u).contains("t")) {
                who.add(u);
            }
        }
        return who;
    }

    private void look(int id, boolean toggle) {
        named();
        setFocused(null);
        if (id == SOLDIER) {
            soldiers = !toggle ? soldiers : soldiers > 0 && focus == id ? 0 : soldiers > 0 ? soldiers : Math.min(10, have(SOLDIER));
        } else if (id == MAGE) {
            mages = !toggle ? mages : mages > 0 && focus == id ? 0 : mages > 0 ? mages : Math.min(5, have(MAGE));
        } else if (toggle && !closed(id) && !CHOSEN.remove(id) && !full(id)) {
            CHOSEN.add(id);
        }
        focus = id;
        letGo = 0;
        group = -1;
        if (name != null) {
            name.setFocused(false);
        }
        boxes();
    }

    private void amount(int d) {
        if (focus == SOLDIER) {
            soldiers = Mth.clamp(soldiers + d, 0, have(SOLDIER));
        } else {
            mages = Mth.clamp(mages + d, 0, have(MAGE));
        }
        group = -1;
        boxes();
    }

    private void lay() {
        buttons.clear();
        frame();
        int bw = 14;
        buttons.add(new Btn(x1 - bw - 3, y0 + 3, bw, 13, Component.literal("x"), 0, true, this::onClose));
        Component clear = Component.translatable(KEY + "limpar");
        int cw = font.width(clear) + 10;
        buttons.add(new Btn(x1 - bw - 6 - cw, y0 + 3, cw, 13, clear, 0, picked() > 0, () -> {
            CHOSEN.clear();
            soldiers = mages = 0;
            group = -1;
            boxes();
        }));
        // whether his shadows walk with him
        boolean along = data.getBoolean("seguir");
        Component follow = Component.translatable(KEY + (along ? "seguindo" : "paradas"));
        int fw = Math.max(font.width(Component.translatable(KEY + "seguindo")), font.width(Component.translatable(KEY + "paradas"))) + 10;
        buttons.add(new Btn(x1 - bw - 9 - cw - fw, y0 + 3, fw, 13, follow, along ? 1 : 0, true, () -> {
            data.putBoolean("seguir", !along);
            ask(JwNet.ASK_FOLLOW, new float[] {along ? 0 : 1}, "");
        }));
        if (data.getIntArray("fora").length + data.getInt("fs") + data.getInt("fm") > 0) {
            Component back = Component.translatable(KEY + "recolher");
            int w = font.width(back) + 10;
            buttons.add(new Btn(x1 - bw - 12 - cw - fw - w, y0 + 3, w, 13, back, 0, true, () -> ask(JwNet.ASK_RECALL, new float[] {0}, "")));
        }
        // who is looked at
        int dx = x1 - side + 6, dw = side - 12, y = y0 + 20 + picture() + 5 + (focus > SOLDIER ? 18 : 14) + 22;
        boolean troop = focus == SOLDIER || focus == MAGE;
        if (troop) {
            int n = focus == SOLDIER ? soldiers : mages, have = have(focus);
            int step = hasShiftDown() ? 1 : 5;
            buttons.add(new Btn(dx, y, 20, 14, Component.literal("-"), 0, n > 0, () -> amount(-step)));
            buttons.add(new Btn(dx + dw - 20, y, 20, 14, Component.literal("+"), 0, n < have, () -> amount(step)));
            y += 18;
        } else if (out(focus) && group < 0) {
            int who = focus;
            buttons.add(new Btn(dx, y, dw, 14, Component.translatable(KEY + "chamar_volta"), 0, true, () -> ask(JwNet.ASK_RECALL, new float[] {who}, "")));
            y += 18;
        }
        // (a group's own name and button take that place)
        if ((troop || focus > 0) && group < 0) {
            if (letGo == 0) {
                buttons.add(new Btn(dx, y, dw, 14, Component.translatable(KEY + "dispensar"), 2, true, () -> letGo = troop ? Math.max(1, focus == SOLDIER ? soldiers : mages) : 1));
            } else {
                y += 30;
                int half = dw / 2 - 2, who = focus, many = letGo;
                buttons.add(new Btn(dx, y, half, 14, Component.translatable(KEY + "sim"), 2, true, () -> {
                    letGo = 0;
                    ask(JwNet.ASK_DISCARD, new float[] {who, many}, "");
                }));
                buttons.add(new Btn(dx + dw - half, y, half, 14, Component.translatable(KEY + "nao"), 0, true, () -> letGo = 0));
            }
        }
        var gs = data.getList("grupos", Tag.TAG_COMPOUND);
        if (group >= 0) {
            buttons.add(new Btn(dx, y1 - foot - 18, dw, 14, Component.translatable(KEY + "apagar_grupo"), 0, true, () -> {
                ask(JwNet.ASK_GROUP, new float[] {group, 1}, "");
                group = -1;
                if (groupName != null) {
                    groupName.setFocused(false);
                }
                boxes();
            }));
        }
        // the groups, and the call
        Component go = Component.translatable(KEY + "invocar");
        int gw = Math.max(64, font.width(go) + 24), gx = x0 + 8, gy = y1 - 21, end = x1 - gw - 14;
        buttons.add(new Btn(x1 - gw - 8, y1 - 23, gw, 18, go, 1, picked() > 0, () -> {
            ask(JwNet.ASK_SUMMON, list(List.copyOf(CHOSEN), soldiers, mages), "");
            onClose();
        }));
        Component save = Component.translatable(KEY + "salvar_grupo");
        boolean more = gs.size() < 8;
        int sw = more ? font.width(save) + 10 : 0, each = gs.isEmpty() ? 0 : Math.min(80, (end - gx - sw - 4) / gs.size() - 3);
        for (int i = 0; i < gs.size(); i++) {
            CompoundTag g = gs.getCompound(i);
            int k = i, w = Math.min(each, font.width(g.getString("n")) + 10);
            buttons.add(new Btn(gx, gy, w, 14, Component.literal(font.plainSubstrByWidth(g.getString("n"), w - 4)), i == group ? 1 : 0, true, () -> {
                named();
                CHOSEN.clear();
                CHOSEN.addAll(members(g));
                CHOSEN.removeIf(this::closed);
                fit();
                soldiers = Math.min(g.getInt("s"), have(SOLDIER));
                mages = Math.min(g.getInt("m"), have(MAGE));
                group = k;
                focus = CHOSEN.isEmpty() ? soldiers > 0 ? SOLDIER : mages > 0 ? MAGE : -1 : CHOSEN.iterator().next();
                setFocused(null);
                if (name != null) {
                    name.setFocused(false);
                }
                if (groupName != null) {
                    groupName.setFocused(false);
                }
                boxes();
            }));
            gx += w + 3;
        }
        if (more) {
            buttons.add(new Btn(gx, gy, sw, 14, save, 0, picked() > 0, () -> {
                ask(JwNet.ASK_GROUP, list(List.copyOf(CHOSEN), 99, 0, soldiers, mages), Component.translatable(KEY + "grupo_n", gs.size() + 1).getString());
                group = -1;
            }));
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        if (mode == 2) {
            wheel(g, mx, my, partial);
            return;
        }
        if (mode == 0) {
            return;
        }
        shown = Math.min(1, shown + minecraft.getTimer().getRealtimeDeltaTicks() / 4);
        lay();
        float open = 1 - (1 - shown) * (1 - shown);
        g.pose().pushPose();
        g.pose().translate(0, height / 2f * (1 - open), 0);
        g.pose().scale(1, Math.max(.02f, open), 1);
        g.fillGradient(x0, y0, x1, y1, 0xEE06163E, 0xF2020718);
        edge(g, x0, y0, x1, y1, 0xFF000000 | BLUE);
        g.fill(x0, y0 + 19, x1, y0 + 20, 0x73000000 | BLUE);
        g.fill(x1 - side, y0 + 20, x1 - side + 1, y1 - foot, 0x73000000 | BLUE);
        g.fill(x0, y1 - foot, x1, y1 - foot + 1, 0x73000000 | BLUE);
        g.drawString(font, title, x0 + 9, y0 + 6, 0xFFFFFFFF, true);
        int count = Sombras.NAMED.size() + data.getInt("s") + data.getInt("m") + data.getList("almas", Tag.TAG_COMPOUND).size();
        g.drawString(font, Component.translatable(KEY + "almas", count), x0 + 17 + font.width(title), y0 + 6, count >= 100 ? 0xFFFF8A7A : 0xFF000000 | PALE, false);
        cards(g, mx, my);
        side(g);
        foot(g);
        for (Btn b : buttons) {
            button(g, b, mx, my);
        }
        super.render(g, mx, my, partial);
        g.pose().popPose();
    }

    private void cards(GuiGraphics g, int mx, int my) {
        cards.clear();
        int l = x0 + 8, r = x1 - side - 7, top = y0 + 21, bottom = y1 - foot - 1, w = r - l, n = Math.max(3, w / 58), size = (w - (n - 1) * 4) / n;
        List<Integer> all = all();
        String[] heads = {"com_nome", "exercito", "mortos"};
        g.enableScissor(x0, top, x1 - side, bottom);
        double y = top + 5 - scroll;
        for (int s = 0; s < 3; s++) {
            int k = s;
            List<Integer> in = all.stream().filter(i -> k == 0 ? i < 0 && i > SOLDIER : k == 1 ? i <= SOLDIER : i > 0).toList();
            g.drawString(font, Component.translatable(KEY + heads[s]), l, (int) y, 0xFF000000 | PALE, false);
            y += 12;
            if (in.isEmpty()) {
                g.drawString(font, Component.translatable(KEY + (k == 1 ? "vazio_exercito" : "vazio_mortos")), l + 2, (int) y, 0x99DCEBFF, false);
                y += 16;
                continue;
            }
            for (int i = 0; i < in.size(); i++) {
                int cx = l + i % n * (size + 4), cy = (int) y + i / n * (size + 4);
                if (cy + size > top && cy < bottom) {
                    card(g, in.get(i), cx, cy, size, my >= top && my < bottom && mx >= cx && mx < cx + size && my >= cy && my < cy + size);
                    cards.add(new Card(in.get(i), cx, cy, size));
                }
            }
            y += ((in.size() - 1) / n + 1) * (size + 4) + 5;
        }
        g.disableScissor();
        most = Math.max(0, (int) (y + scroll - bottom));
        scroll = Mth.clamp(scroll, 0, most);
        if (most > 0) {
            int h = bottom - top, bar = Math.max(14, h * h / (h + most)), at = top + (int) ((h - bar) * scroll / most);
            g.fill(x1 - side - 4, at, x1 - side - 2, at + bar, 0xAA000000 | BLUE);
        }
    }

    private boolean on(int id) {
        return id == SOLDIER ? soldiers > 0 : id == MAGE ? mages > 0 : CHOSEN.contains(id);
    }

    private void card(GuiGraphics g, int id, int x, int y, int size, boolean hover) {
        int rest = id > SOLDIER ? rests(id) : have(id) == 0 ? next(id) : 0;
        boolean on = on(id);
        portrait(g, id, x, y, size, size, closed(id) ? .16f : rest > 0 || full(id) ? .4f : hover ? 1.35f : on ? 1.2f : .95f);
        GuiBatch.run(g, () -> overCard(g, id, x, y, size, rest, on));
    }

    private void overCard(GuiGraphics g, int id, int x, int y, int size, int rest, boolean on) {
        g.fillGradient(x, y + size - 18, x + size, y + size, 0x00010512, 0xF2010512);
        String n = font.plainSubstrByWidth(called(id).getString(), size - 6);
        g.drawString(font, n, x + 4, y + size - 10, WHITE, true);
        int k = id == SOLDIER ? soldiers : id == MAGE ? mages : 0;
        if (k > 0) {
            badge(g, "" + k, x + size, y, 0xFF000000 | STRONG);
        } else if (closed(id)) {
            badge(g, Component.translatable(KEY + "tier", Sombras.from(-id - 1)).getString(), x + size, y, 0xCC40506E);
        } else if (rest > 0) {
            badge(g, Sombras.clock(rest), x + size, y, 0xCC40506E);
        } else if (id > SOLDIER && out(id)) {
            badge(g, Component.translatable(KEY + "em_campo").getString(), x + size, y, 0xDD0A2A66);
        }
        edge(g, x, y, x + size, y + size, on ? 0xFF7DB8FF : id == focus ? 0xCC7DB8FF : 0x59000000 | BLUE);
        if (on) {
            edge(g, x + 1, y + 1, x + size - 1, y + size - 1, 0xFF1F7CF5);
        }
    }

    private void badge(GuiGraphics g, String s, int right, int y, int color) {
        int w = font.width(s) + 4;
        g.fill(right - w, y, right, y + 11, color);
        g.drawString(font, s, right - w + 2, y + 2, 0xFFFFFFFF, false);
    }

    private void side(GuiGraphics g) {
        int x = x1 - side + 1, h = picture(), y = y0 + 20;
        portrait(g, focus, x, y, side - 2, h, closed(focus) ? .3f : 1.1f);
        boolean troop = focus <= SOLDIER;
        y += h + 5;
        if (troop) {
            g.drawString(font, called(focus), x + 5, y + 2, 0xFFFFFFFF, true);
        }
        y += troop ? 14 : 18;
        String key = focus == SOLDIER ? "soldado" : focus == MAGE ? "mago" : focus < 0 ? Sombras.NAMED.get(-focus - 1) : divine(focus) ? "divina" : "subalma";
        // who rests says how long instead
        boolean rests = troop ? down(focus) > 0 : rests(focus) > 0;
        boolean full = full(focus);
        Component about = full && !rests ? Component.translatable(KEY + "campo_cheio", Sombras.SOULS) : closed(focus) ? Component.translatable(KEY + "libera", Sombras.from(-focus - 1)) : !rests ? Component.translatable(KEY + "sobre." + key)
                : troop ? Component.translatable(KEY + "caidos", down(focus), Sombras.clock(next(focus))) : Component.translatable(KEY + "descansando", Sombras.clock(rests(focus)));
        for (var line : font.split(about, side - 12)) {
            g.drawString(font, line, x + 5, y, rests || full || closed(focus) ? 0xFFFFC9A0 : 0xFFDCEBFF, false);
            y += 10;
            if (y > y0 + 20 + h + 5 + (troop ? 14 : 18) + 12) {
                break;
            }
        }
        y = y0 + 20 + h + 5 + (troop ? 14 : 18) + 22;
        if (troop) {
            String n = (focus == SOLDIER ? soldiers : mages) + " / " + have(focus);
            g.drawCenteredString(font, n, x + side / 2 - 1, y + 3, 0xFFFFFFFF);
            y += 18;
        }
        if (letGo > 0) {
            for (var line : font.split(Component.translatable(KEY + (letGo > 1 || troop ? "certeza_n" : "certeza"), troop ? letGo : called(focus)), side - 12)) {
                g.drawString(font, line, x + 5, y, 0xFFFFD2CC, false);
                y += 10;
            }
        }
    }

    private void foot(GuiGraphics g) {
        int y = y1 - foot + 8, c = cost(), x = x0 + 9;
        double s = c == 0 ? 0 : data.getDouble("dura") / c;
        g.fill(x, y, x + 90, y + 7, 0xB3020A22);
        float full = c == 0 ? 0 : Math.min(1, .06f + (float) Math.pow(c / 110.0, .6) * .94f);
        g.fill(x, y, x + (int) (90 * full), y + 7, 0xFF000000 | (s > 0 && s < 20 ? 0xD24A3C : 0x1F7CF5));
        edge(g, x, y, x + 90, y + 7, 0x99000000 | BLUE);
        Component t = c == 0 ? Component.translatable(KEY + "estamina_dica")
                : s > 1200 ? Component.translatable(KEY + "estamina_sempre")
                : s >= 90 ? Component.translatable(KEY + "estamina_min", Math.round(s / 60)) : Component.translatable(KEY + "estamina_s", Math.max(1, Math.round(s)));
        g.drawString(font, font.plainSubstrByWidth(t.getString(), x1 - x - 104), x + 97, y, 0xFF000000 | PALE, false);
    }

    private void button(GuiGraphics g, Btn b, int mx, int my) {
        boolean hot = b.on && b.has(mx, my);
        int fill = b.style == 1 ? hot ? 0xFF3B86FF : 0xFF000000 | STRONG : b.style == 2 ? hot ? 0xB0BE241C : 0x7078140F : hot ? 0x991E60E6 : 0x471440A0;
        g.fill(b.x, b.y, b.x + b.w, b.y + b.h, b.on ? fill : 0x33102040);
        edge(g, b.x, b.y, b.x + b.w, b.y + b.h, b.style == 2 ? 0xAAFF6E60 : b.style == 1 ? 0xFF9CCAFF : (b.on ? 0xAA000000 : 0x44000000) | BLUE);
        g.drawString(font, b.text, b.x + (b.w - font.width(b.text)) / 2, b.y + (b.h - 8) / 2 + (b.h % 2 == 0 ? 0 : 0), b.on ? 0xFFFFFFFF : 0x66DCEBFF, false);
    }

    private static void edge(GuiGraphics g, int x0, int y0, int x1, int y1, int c) {
        GuiBatch.run(g, () -> edgeNow(g, x0, y0, x1, y1, c));
    }

    private static void edgeNow(GuiGraphics g, int x0, int y0, int x1, int y1, int c) {
        g.fill(x0, y0, x1, y0 + 1, c);
        g.fill(x0, y1 - 1, x1, y1, c);
        g.fill(x0, y0 + 1, x0 + 1, y1 - 1, c);
        g.fill(x1 - 1, y0 + 1, x1, y1 - 1, c);
    }

    // ---------- faces ----------

    // the side of a shadow's picture, in texture pixels
    private static final int PIC = 39;

    private static ResourceLocation picture(String who) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/jinwoo/" + who + ".png");
    }

    private static String art(int id) {
        return id == SOLDIER ? "soldado" : id == MAGE ? "mago" : Sombras.NAMED.get(-id - 1);
    }

    // The skin of a soul he took, from the body it had.
    private ResourceLocation look(int id) {
        String type = soul(id).getString("t");
        if (!skins.containsKey(type)) {
            ResourceLocation skin = null;
            try {
                if (EntityType.byString(type).map(t -> t.create(minecraft.level)).orElse(null) instanceof LivingEntity e) {
                    skin = minecraft.getEntityRenderDispatcher().getRenderer(e).getTextureLocation(e);
                    divine.put(type, e instanceof SoulBoss b && b.isBoss());
                }
            } catch (RuntimeException ignored) {
                // no body here: only its name shows
            }
            skins.put(type, skin);
        }
        return skins.get(type);
    }

    private void portrait(GuiGraphics g, int id, int x, int y, int w, int h, float light) {
        g.fill(x, y, x + w, y + h, 0xFF03102C);
        if (id < 0) {
            // pixel art: the whole picture, square, in the middle of the place
            int q = Math.min(w, h), px = x + (w - q) / 2, py = y + (h - q) / 2;
            RenderSystem.enableBlend();
            g.setColor(Math.min(1, light), Math.min(1, light), Math.min(1, light), 1);
            g.blit(picture(art(id)), px, py, q, q, 0, 0, PIC, PIC, PIC, PIC);
            if (light > 1) {
                RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
                g.setColor(1, 1, 1, Math.min(1, (light - 1) * 1.6f));
                g.blit(picture(art(id)), px, py, q, q, 0, 0, PIC, PIC, PIC, PIC);
                RenderSystem.defaultBlendFunc();
            }
            g.setColor(1, 1, 1, 1);
            return;
        }
        ResourceLocation skin = look(id);
        if (skin != null) {
            int s = Math.min(w, h) * 5 / 8;
            g.setColor(.24f * light, .48f * light, Math.min(1, 1.05f * light), 1);
            PlayerFaceRenderer.draw(g, skin, x + (w - s) / 2, y + (h - s) / 2 - h / 16, s);
            g.setColor(1, 1, 1, 1);
        }
    }

    // ---------- the wheel ----------

    // The groups first, then the ones with a name, eight in all.
    private List<Slice> slices() {
        List<Slice> out = new ArrayList<>();
        for (Tag q : data.getList("grupos", Tag.TAG_COMPOUND)) {
            CompoundTag g = (CompoundTag) q;
            List<Integer> who = members(g);
            int s = Math.min(g.getInt("s"), have(SOLDIER)), m = Math.min(g.getInt("m"), have(MAGE));
            // a group whose troop is all down keeps its place
            boolean troop = Math.min(g.getInt("s"), data.getInt("s")) + Math.min(g.getInt("m"), data.getInt("m")) > 0;
            if (who.size() > 0 || troop) {
                out.add(new Slice(g.getString("n"), who, s, m, who.size() + s + m, troop));
            }
        }
        for (int id : new int[] {-1, -2, -3, -6, -5, -8, -4, -7}) {
            if (out.size() < 8) {
                out.add(new Slice(called(id).getString(), List.of(id), 0, 0, 1, false));
            }
        }
        return out.subList(0, Math.min(8, out.size()));
    }

    private boolean isOut(Slice s) {
        return s.count > 0 && s.who.stream().allMatch(this::out) && data.getInt("fs") >= s.s && data.getInt("fm") >= s.m;
    }

    // The tier that opens it, when none of it is his yet. -1: some of it is.
    private int opens(Slice s) {
        return s.troop || s.who.isEmpty() || !s.who.stream().allMatch(this::closed) ? -1 : s.who.stream().mapToInt(id -> Sombras.from(-id - 1)).max().orElse(-1);
    }

    // Nobody of it can come yet: the ticks until the first. 0: it can be called.
    private int waits(Slice s) {
        if (s.s + s.m > 0 || s.who.stream().anyMatch(id -> rests(id) <= 0)) {
            return 0;
        }
        int first = s.who.stream().mapToInt(this::rests).min().orElse(REFILL);
        return !s.troop ? first : Math.min(first, Math.min(down(SOLDIER) > 0 ? next(SOLDIER) : REFILL, down(MAGE) > 0 ? next(MAGE) : REFILL));
    }

    private void choose() {
        if (at >= 0 && at < slices.size()) {
            Slice s = slices.get(at);
            if (isOut(s)) {
                s.who.forEach(id -> ask(JwNet.ASK_RECALL, new float[] {id}, ""));
                if (s.s > 0) {
                    ask(JwNet.ASK_RECALL, new float[] {SOLDIER}, "");
                }
                if (s.m > 0) {
                    ask(JwNet.ASK_RECALL, new float[] {MAGE}, "");
                }
            } else {
                ask(JwNet.ASK_SUMMON, list(s.who, s.s, s.m), "");
            }
        }
        onClose();
    }

    private void wheel(GuiGraphics g, int mx, int my, float partial) {
        shown = Math.min(1, shown + minecraft.getTimer().getRealtimeDeltaTicks() / 3);
        float open = 1 - (1 - shown) * (1 - shown), k = Math.min(height * .46f, 190) / 192 * (.8f + .2f * open), cx = width / 2f, cy = height / 2f;
        double dx = mx - cx, dy = my - cy;
        if (Math.hypot(dx, dy) > 26 * k) {
            int i = Math.floorMod((int) Math.round((Math.atan2(dy, dx) / Math.PI * 180 + 90) / 45), 8);
            at = i < slices.size() ? i : at;
        }
        for (int i = 0; i < slices.size(); i++) {
            Slice s = slices.get(i);
            float a = (i * 45 - 90) * Mth.DEG_TO_RAD, c = cx + Mth.cos(a) * 141 * k, d = cy + Mth.sin(a) * 141 * k;
            boolean on = i == at;
            ring(g, cx, cy, 88 * k, 192 * k, a - .375f, a + .375f, on ? 0xE01454DC : 0xCC030C26);
            int line = on ? 0xFFBFE0FF : 0x8C000000 | BLUE;
            ring(g, cx, cy, 191 * k, 192.6f * k, a - .375f, a + .375f, line);
            ring(g, cx, cy, 87.4f * k, 89 * k, a - .375f, a + .375f, line);
            List<Integer> faces = new ArrayList<>(s.who);
            if (s.s > 0) {
                faces.add(SOLDIER);
            }
            if (s.m > 0) {
                faces.add(MAGE);
            }
            int m = Math.min(3, faces.size());
            float r = (m > 1 ? 21 : 29) * k;
            for (int j = 0; j < m; j++) {
                face(g, faces.get(j), c + (j - (m - 1) / 2f) * (m > 2 ? 26 : 30) * k, d - 9 * k, r, on);
            }
            String n = font.plainSubstrByWidth(s.name, (int) (104 * k));
            g.drawString(font, n, (int) (c - font.width(n) / 2f), (int) (d + (m > 1 ? 18 : 25) * k), isOut(s) ? 0xFF7DB8FF : waits(s) > 0 || opens(s) >= 0 ? 0xFF8A97AD : WHITE, true);
        }
        ring(g, cx, cy, 0, 80 * k, 0, Mth.TWO_PI, 0xCC030C26);
        ring(g, cx, cy, 79 * k, 80.6f * k, 0, Mth.TWO_PI, 0x8C000000 | BLUE);
        if (at < slices.size()) {
            Slice s = slices.get(at);
            g.drawString(font, s.name, (int) (cx - font.width(s.name) / 2f), (int) cy - 9, 0xFFFFFFFF, true);
            Component t = isOut(s) ? Component.translatable(KEY + "soltar_recolhe") : opens(s) >= 0 ? Component.translatable(KEY + "libera", opens(s)) : waits(s) > 0 ? Component.translatable(KEY + "volta_em", Sombras.clock(waits(s))) : s.count == 1 ? Component.translatable(KEY + "uma_sombra") : Component.translatable(KEY + "n_sombras", s.count);
            g.drawString(font, t, (int) (cx - font.width(t) / 2f), (int) cy + 3, 0xFF000000 | PALE, true);
        }
    }

    private static void ring(GuiGraphics g, float cx, float cy, float in, float out, float a, float b, int color) {
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f m = g.pose().last().pose();
        BufferBuilder v = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        int n = Math.max(6, (int) ((b - a) * 24));
        for (int i = 0; i <= n; i++) {
            float q = a + (b - a) * i / n, c = Mth.cos(q), s = Mth.sin(q);
            v.addVertex(m, cx + c * in, cy + s * in, 0).setColor(color);
            v.addVertex(m, cx + c * out, cy + s * out, 0).setColor(color);
        }
        BufferUploader.drawWithShader(v.buildOrThrow());
        RenderSystem.enableCull();
    }

    // A round portrait.
    private void face(GuiGraphics g, int id, float x, float y, float r, boolean on) {
        ResourceLocation at = id < 0 ? picture(art(id)) : look(id);
        ring(g, x, y, 0, r, 0, Mth.TWO_PI, 0xFF03102C);
        if (at != null) {
            RenderSystem.setShaderTexture(0, at);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            float l = on ? 1 : .85f;
            RenderSystem.setShaderColor(id < 0 ? l : .24f, id < 0 ? l : .48f, 1, 1);
            RenderSystem.disableCull();
            Matrix4f m = g.pose().last().pose();
            BufferBuilder v = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX);
            for (int i = 0; i < 40; i++) {
                float a = i * Mth.TWO_PI / 40, b = (i + 1) * Mth.TWO_PI / 40;
                for (float[] p : new float[][] {{0, 0}, {Mth.cos(a), Mth.sin(a)}, {Mth.cos(b), Mth.sin(b)}}) {
                    float u = id < 0 ? .5f + p[0] * .5f : (12 + p[0] * 4) / 64, w = id < 0 ? .5f + p[1] * .5f : (12 + p[1] * 4) / 64;
                    v.addVertex(m, x + p[0] * r, y + p[1] * r, 0).setUv(u, w);
                }
            }
            BufferUploader.drawWithShader(v.buildOrThrow());
            RenderSystem.enableCull();
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }
        ring(g, x, y, r - .8f, r + .5f, 0, Mth.TWO_PI, 0xFF000000 | BLUE);
    }

    // ---------- mouse and keys ----------

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (mode == 2) {
            return true;
        }
        if (mode != 1) {
            return false;
        }
        for (Btn b : List.copyOf(buttons)) {
            if (b.has(mx, my)) {
                if (b.on) {
                    minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1));
                    b.run.run();
                }
                return true;
            }
        }
        if (super.mouseClicked(mx, my, button)) {
            return true;
        }
        if (my >= y0 + 20 && my < y1 - foot && mx < x1 - side) {
            for (Card c : cards) {
                if (mx >= c.x && mx < c.x + c.size && my >= c.y && my < c.y + c.size) {
                    minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.2f));
                    // the right button only looks at it
                    look(c.id, button == 0);
                    return true;
                }
            }
        }
        named();
        setFocused(null);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (mode == 1) {
            if (mx > x1 - side && focus <= SOLDIER) {
                amount((int) Math.signum(sy));
            } else {
                scroll = Mth.clamp(scroll - sy * 24, 0, most);
            }
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        boolean typing = getFocused() instanceof EditBox;
        if (typing && (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || key == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER)) {
            named();
            setFocused(null);
            return true;
        }
        if (!typing && mode == 1 && Keybinds.EXTRA_ABILITY.matches(key, scan)) {
            onClose();
            return true;
        }
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void onClose() {
        if (mode == 1) {
            named();
        }
        super.onClose();
    }
}
