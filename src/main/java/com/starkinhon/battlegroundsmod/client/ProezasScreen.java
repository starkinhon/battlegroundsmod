// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.platform.GlStateManager;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.power.AdvancementLayout;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

// The advancements of Minecraft and of other mods in a big window, like Better Advancements, without needing it: each tab
// keeps its own tree as the game lays it out. The mod's own are on the wall of client/x1/Conquistas; the first tab here goes
// there. The wheel zooms around the mouse, dragging moves the view. Everything is in GUI pixels, so it holds at every GUI
// scale; the window takes the screen minus a margin.
public final class ProezasScreen extends Screen implements ClientAdvancements.Listener {
    private static final ResourceLocation WINDOW = ResourceLocation.withDefaultNamespace("textures/gui/advancements/window.png");
    private static final ResourceLocation BUTTON = ResourceLocation.withDefaultNamespace("widget/button");
    private static final ResourceLocation BUTTON_HOVER = ResourceLocation.withDefaultNamespace("widget/button_highlighted");
    private static final ResourceLocation DEFAULT_BG = ResourceLocation.withDefaultNamespace("textures/block/stone.png");
    private static final Component TITLE = Component.translatable("gui.advancements");
    private static final Component EMPTY = Component.translatable("advancements.empty");

    private static final int NODE = 26;
    private static final int TAB_W = 28;
    private static final int TAB_H = 32;
    private static final float MIN_ZOOM = 0.5F;
    private static final float MAX_ZOOM = 2.5F;

    // Kept while the game runs.
    private static ResourceLocation lastTab;

    private final ClientAdvancements advancements;
    private final Map<AdvancementNode, AdvancementProgress> progress = new IdentityHashMap<>();
    private boolean dirty = true;

    // Tabs: null = the mod's wall.
    private final List<AdvancementNode> tabs = new ArrayList<>();
    private ItemStack souls = ItemStack.EMPTY;
    private int tab;

    // Window and view, in GUI pixels.
    private int winX;
    private int winY;
    private int winW;
    private int winH;
    private int viewX;
    private int viewY;
    private int viewW;
    private int viewH;

    private float panX;
    private float panY;
    private float zoom = 1F;

    // The nodes of what is on screen, their parents (nearest one with a display), their target spot and where they are now.
    private final List<AdvancementNode> nodes = new ArrayList<>();
    private final Map<AdvancementNode, AdvancementNode> parentOf = new IdentityHashMap<>();
    private final Map<AdvancementNode, float[]> target = new IdentityHashMap<>();
    private final Map<AdvancementNode, float[]> now = new IdentityHashMap<>();
    @Nullable
    private AdvancementNode root;
    private long lastFrame;

    private boolean pressed;
    private boolean moved;
    private double pressX;
    private double pressY;

    public ProezasScreen(ClientAdvancements advancements) {
        super(TITLE);
        this.advancements = advancements;
    }

    // Swaps the vanilla screen (and Better Advancements' one, if installed) for this one.
    public static void register() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ScreenEvent.Opening e) -> {
            Screen screen = e.getNewScreen();
            if (screen == null || screen instanceof ProezasScreen || screen instanceof com.starkinhon.battlegroundsmod.client.x1.Conquistas) {
                return;
            }
            boolean advancementsScreen = screen instanceof net.minecraft.client.gui.screens.advancements.AdvancementsScreen
                    || screen.getClass().getName().toLowerCase(java.util.Locale.ROOT).startsWith("betteradvancements");
            var player = net.minecraft.client.Minecraft.getInstance().player;
            if (advancementsScreen && player != null) {
                e.setNewScreen(com.starkinhon.battlegroundsmod.client.x1.Conquistas.abre(player.connection.getAdvancements()));
            }
        });
    }

    @Override
    protected void init() {
        int marginX = Mth.clamp(width / 24, 4, 40);
        int marginBottom = Mth.clamp(height / 24, 4, 30);
        winX = marginX;
        winW = width - marginX * 2;
        winY = TAB_H - 4 + Mth.clamp(height / 40, 2, 12);
        winH = height - winY - marginBottom;
        viewX = winX + 9;
        viewY = winY + 18;
        viewW = winW - 18;
        viewH = winH - 27;
        boolean first = tabs.isEmpty();
        advancements.setListener(this);
        rebuild();
        if (first || root == null) {
            show(true);
        } else {
            layout();
            framePage();
            snap();
        }
    }

    @Override
    public void removed() {
        advancements.setListener(null);
        var connection = minecraft == null ? null : minecraft.getConnection();
        if (connection != null) {
            connection.send(ServerboundSeenAdvancementsPacket.closedScreen());
        }
    }

    // ---------------------------------------------------------------- tabs and pages

    private void rebuild() {
        dirty = false;
        ResourceLocation keepTab = lastTab;
        tabs.clear();
        AdvancementNode wall = advancements.getTree().get(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, AdvancementLayout.TAB_ORDER.get(0)));
        if (wall != null && wall.holder().value().display().isPresent()) {
            tabs.add(null);
            souls = display(wall).getIcon();
        }
        for (AdvancementNode r : advancements.getTree().roots()) {
            if (r.holder().value().display().isPresent() && !r.holder().id().getNamespace().equals(BattlegroundsMod.MODID)) {
                tabs.add(r);
            }
        }
        tab = tabs.size() > 1 && tabs.get(0) == null ? 1 : 0;
        if (keepTab != null) {
            for (int i = 0; i < tabs.size(); i++) {
                AdvancementNode t = tabs.get(i);
                if (t != null && t.holder().id().equals(keepTab)) {
                    tab = i;
                }
            }
        }
    }

    @Nullable
    private AdvancementNode currentRoot() {
        if (tabs.isEmpty()) {
            return null;
        }
        return tabs.get(tab);
    }

    // Shows the current tab from scratch: new layout, frame, no animation.
    private void show(boolean tellServer) {
        layout();
        lastTab = root == null ? null : root.holder().id();
        framePage();
        snap();
        if (tellServer && root != null) {
            advancements.setSelectedTab(root.holder(), true);
        }
    }

    private void selectTab(int i) {
        if (i == tab || i < 0 || i >= tabs.size()) {
            return;
        }
        if (tabs.get(i) == null) {
            com.starkinhon.battlegroundsmod.client.x1.Conquistas.troca(advancements, false);
            return;
        }
        tab = i;
        minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1F));
        show(true);
    }

    // ---------------------------------------------------------------- layout

    private static DisplayInfo display(AdvancementNode node) {
        return node.holder().value().display().orElseThrow();
    }

    private void collect(AdvancementNode node, AdvancementNode shownParent) {
        boolean has = node.holder().value().display().isPresent();
        AdvancementNode parent = shownParent;
        if (has) {
            nodes.add(node);
            if (shownParent != null) {
                parentOf.put(node, shownParent);
            }
            parent = node;
        }
        for (AdvancementNode child : node.children()) {
            collect(child, parent);
        }
    }

    private void layout() {
        AdvancementNode was = root;
        root = currentRoot();
        nodes.clear();
        parentOf.clear();
        target.clear();
        if (root == null) {
            return;
        }
        if (was != root) {
            now.clear();
        }
        collect(root, null);
        // the game's own spots (vanilla AdvancementWidget: 28 x 27 per step)
        for (AdvancementNode n : nodes) {
            DisplayInfo d = display(n);
            target.put(n, new float[] {Mth.floor(d.getX() * 28F), Mth.floor(d.getY() * 27F), 1F});
        }
    }

    // Size of what is shown (in tree pixels).
    private float[] bounds() {
        float minX = 0;
        float minY = 0;
        float maxX = NODE;
        float maxY = NODE;
        boolean any = false;
        for (float[] t : target.values()) {
            if (t[2] < 0.5F) {
                continue;
            }
            if (!any) {
                minX = t[0];
                minY = t[1];
                maxX = t[0] + NODE;
                maxY = t[1] + NODE;
                any = true;
            }
            minX = Math.min(minX, t[0]);
            minY = Math.min(minY, t[1]);
            maxX = Math.max(maxX, t[0] + NODE);
            maxY = Math.max(maxY, t[1] + NODE);
        }
        return new float[] {minX, minY, maxX, maxY};
    }

    private void framePage() {
        if (root == null) {
            return;
        }
        float[] b = bounds();
        float w = b[2] - b[0];
        float h = b[3] - b[1];
        // centred when it fits, otherwise from the top left
        zoom = 1F;
        panX = w < viewW - 16 ? (viewW - w) / 2F - b[0] : 8 - b[0];
        panY = h < viewH - 16 ? (viewH - h) / 2F - b[1] : 8 - b[1];
    }

    private void snap() {
        now.clear();
        for (var e : target.entrySet()) {
            now.put(e.getKey(), e.getValue().clone());
        }
        lastFrame = 0;
    }

    private void animate() {
        long t = System.nanoTime();
        float dt = lastFrame == 0 ? 0F : Math.min(0.1F, (t - lastFrame) / 1.0E9F);
        lastFrame = t;
        float k = 1F - (float) Math.exp(-dt * 11F);
        for (AdvancementNode n : nodes) {
            float[] to = target.get(n);
            float[] at = now.get(n);
            if (at == null) {
                // a node that just arrived starts at its parent, small
                AdvancementNode p = parentOf.get(n);
                float[] from = p == null ? null : now.get(p);
                at = from == null ? new float[] {to[0], to[1], 0F} : new float[] {from[0], from[1], 0F};
                now.put(n, at);
            }
            for (int i = 0; i < 3; i++) {
                at[i] += (to[i] - at[i]) * k;
                if (Math.abs(to[i] - at[i]) < 0.01F) {
                    at[i] = to[i];
                }
            }
        }
    }

    // ---------------------------------------------------------------- render

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (dirty) {
            AdvancementNode keep = root;
            rebuild();
            layout();
            if (keep != root) {
                framePage();
                snap();
            }
        }
        renderBackground(g, mouseX, mouseY, partialTick);
        animate();

        // unselected tabs behind the window
        for (int i = 0; i < tabs.size(); i++) {
            if (i != tab) {
                drawTab(g, i, false);
            }
        }
        g.enableScissor(viewX, viewY, viewX + viewW, viewY + viewH);
        g.fill(viewX, viewY, viewX + viewW, viewY + viewH, 0xFF000000);
        AdvancementNode hovered = null;
        if (root == null) {
            g.drawCenteredString(font, EMPTY, viewX + viewW / 2, viewY + viewH / 2 - 4, 0xFFFFFF);
        } else {
            drawBackground(g);
            g.pose().pushPose();
            g.pose().translate(viewX + panX, viewY + panY, 0);
            g.pose().scale(zoom, zoom, 1F);
            drawLines(g, 0xFF000000, 1);
            drawLines(g, 0xFFFFFFFF, 0);
            float tx = (mouseX - viewX - panX) / zoom;
            float ty = (mouseY - viewY - panY) / zoom;
            boolean inView = mouseX >= viewX && mouseX < viewX + viewW && mouseY >= viewY && mouseY < viewY + viewH;
            for (AdvancementNode n : nodes) {
                float[] at = now.get(n);
                if (at[2] < 0.03F) {
                    continue;
                }
                drawNode(g, n, at);
                if (inView && !pressed && at[2] > 0.9F && tx >= at[0] && tx < at[0] + NODE && ty >= at[1] && ty < at[1] + NODE) {
                    hovered = n;
                }
            }
            g.pose().popPose();
        }
        g.flush();
        g.disableScissor();

        drawWindow(g);
        if (!tabs.isEmpty()) {
            drawTab(g, tab, true);
        }

        if (hovered != null) {
            drawTooltip(g, hovered);
        } else {
            int t = tabAt(mouseX, mouseY);
            if (t >= 0) {
                AdvancementNode r = tabs.get(t);
                Component name = r == null ? Component.literal("Souls") : display(r).getTitle();
                g.renderTooltip(font, name, mouseX, mouseY);
            }
        }
    }

    private void drawBackground(GuiGraphics g) {
        ResourceLocation bg = display(root).getBackground().orElse(DEFAULT_BG);
        var texture = minecraft.getTextureManager().getTexture(bg);
        texture.bind();
        // one quad that repeats the block texture, instead of hundreds of tiles when zoomed out
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
        float tile = 16F * zoom;
        float u = -panX / tile * 16F;
        float v = -panY / tile * 16F;
        int uw = Math.round(viewW / tile * 16F);
        int vh = Math.round(viewH / tile * 16F);
        g.blit(bg, viewX, viewY, viewW, viewH, u, v, uw, vh, 16, 16);
    }

    private void drawLines(GuiGraphics g, int color, int pad) {
        for (AdvancementNode n : nodes) {
            AdvancementNode p = parentOf.get(n);
            if (p == null) {
                continue;
            }
            float[] b = now.get(n);
            float[] a = now.get(p);
            if (a == null || b[2] < 0.03F || a[2] < 0.03F) {
                continue;
            }
            int ax = Math.round(a[0]);
            int ay = Math.round(a[1]);
            int bx = Math.round(b[0]);
            int by = Math.round(b[1]);
            int half = NODE / 2;
            if (Math.abs(ay - by) < 1) {
                hLine(g, ax + NODE, bx, ay + half, color, pad);
            } else {
                int mx = ax + NODE + Math.max(2, (bx - ax - NODE) / 2);
                hLine(g, ax + NODE, mx, ay + half, color, pad);
                vLine(g, mx, ay + half, by + half, color, pad);
                hLine(g, mx, bx, by + half, color, pad);
            }
        }
    }

    private static void hLine(GuiGraphics g, int x1, int x2, int y, int color, int pad) {
        g.fill(Math.min(x1, x2) - pad, y - pad, Math.max(x1, x2) + pad + 1, y + pad + 1, color);
    }

    private static void vLine(GuiGraphics g, int x, int y1, int y2, int color, int pad) {
        g.fill(x - pad, Math.min(y1, y2) - pad, x + pad + 1, Math.max(y1, y2) + pad + 1, color);
    }

    private boolean done(AdvancementNode n) {
        AdvancementProgress p = progress.get(n);
        return p != null && p.isDone();
    }

    private static ResourceLocation frame(AdvancementType type, boolean done) {
        String kind = switch (type) {
            case CHALLENGE -> "challenge";
            case GOAL -> "goal";
            default -> "task";
        };
        return ResourceLocation.withDefaultNamespace("advancements/" + kind + "_frame_" + (done ? "obtained" : "unobtained"));
    }

    private void drawNode(GuiGraphics g, AdvancementNode n, float[] at) {
        DisplayInfo d = display(n);
        g.pose().pushPose();
        g.pose().translate(at[0] + NODE / 2F, at[1] + NODE / 2F, 0);
        g.pose().scale(at[2], at[2], 1F);
        g.pose().translate(-NODE / 2F, -NODE / 2F, 0);
        g.blitSprite(frame(d.getType(), done(n)), 0, 0, NODE, NODE);
        g.renderFakeItem(d.getIcon(), 5, 5);
        g.pose().popPose();
    }

    private void drawWindow(GuiGraphics g) {
        int x = winX;
        int y = winY;
        int w = winW;
        int h = winH;
        // nine slices of the vanilla window (252 x 140 in a 256 texture): top 18, sides and bottom 9
        g.blit(WINDOW, x, y, 9, 18, 0, 0, 9, 18, 256, 256);
        g.blit(WINDOW, x + 9, y, w - 18, 18, 9, 0, 234, 18, 256, 256);
        g.blit(WINDOW, x + w - 9, y, 9, 18, 243, 0, 9, 18, 256, 256);
        g.blit(WINDOW, x, y + 18, 9, h - 27, 0, 18, 9, 113, 256, 256);
        g.blit(WINDOW, x + w - 9, y + 18, 9, h - 27, 243, 18, 9, 113, 256, 256);
        g.blit(WINDOW, x, y + h - 9, 9, 9, 0, 131, 9, 9, 256, 256);
        g.blit(WINDOW, x + 9, y + h - 9, w - 18, 9, 9, 131, 234, 9, 256, 256);
        g.blit(WINDOW, x + w - 9, y + h - 9, 9, 9, 243, 131, 9, 9, 256, 256);
        g.drawString(font, TITLE, x + 8, y + 6, 0x404040, false);
    }

    private int tabStep() {
        if (tabs.size() < 2) {
            return TAB_W + 4;
        }
        return Math.min(TAB_W + 4, (winW - TAB_W) / (tabs.size() - 1));
    }

    private int tabX(int i) {
        return winX + i * tabStep();
    }

    private int tabY() {
        return winY - TAB_H + 4;
    }

    private void drawTab(GuiGraphics g, int i, boolean selected) {
        int x = tabX(i);
        int y = tabY();
        String kind = i == 0 ? "left" : "middle";
        g.blitSprite(ResourceLocation.withDefaultNamespace("advancements/tab_above_" + kind + (selected ? "_selected" : "")), x, y, TAB_W, TAB_H);
        AdvancementNode r = tabs.get(i);
        g.renderFakeItem(r == null ? souls : display(r).getIcon(), x + 6, y + 9);
    }

    private int tabAt(double mx, double my) {
        int y = tabY();
        if (my < y || my >= y + TAB_H - 4) {
            return -1;
        }
        // the selected tab is drawn on top; among the rest, the one to the right overlaps
        if (tab < tabs.size() && mx >= tabX(tab) && mx < tabX(tab) + TAB_W) {
            return tab;
        }
        for (int i = tabs.size() - 1; i >= 0; i--) {
            if (mx >= tabX(i) && mx < tabX(i) + TAB_W) {
                return i;
            }
        }
        return -1;
    }

    // ---------------------------------------------------------------- tooltip

    private void drawTooltip(GuiGraphics g, AdvancementNode n) {
        DisplayInfo d = display(n);
        float[] at = now.get(n);
        int nx = Math.round(viewX + panX + at[0] * zoom);
        int ny = Math.round(viewY + panY + at[1] * zoom);
        int nSize = Math.round(NODE * zoom);
        AdvancementProgress p = progress.get(n);
        boolean isDone = p != null && p.isDone();

        List<String> doneCrit = new ArrayList<>();
        List<String> leftCrit = new ArrayList<>();
        if (p != null) {
            p.getCompletedCriteria().forEach(doneCrit::add);
            p.getRemainingCriteria().forEach(leftCrit::add);
        }
        int total = doneCrit.size() + leftCrit.size();
        boolean showCrit = total > 1;
        String count = showCrit ? doneCrit.size() + "/" + total : "";

        // The box hangs off the real node (Stark 2026-12-02: a copy of the icon drawn a few pixels off looked like a
        // second advancement): the title bar starts at the node's right edge, the text box right under it.
        List<String> crit = new ArrayList<>();
        int critW = 0;
        if (showCrit) {
            doneCrit.stream().sorted().forEach(c -> crit.add("+" + c));
            leftCrit.stream().sorted().forEach(c -> crit.add("x" + c));
            for (String c : crit) {
                critW = Math.max(critW, font.width("x " + c.substring(1)));
            }
        }
        int maxW = Math.max(120, Math.min(300, width - 16));
        int titleW = font.width(d.getTitle()) + (count.isEmpty() ? 0 : font.width(count) + 10);
        int want = Math.max(titleW + 14, 140);
        // criteria: two columns when the names fit, otherwise one
        int cols = 1;
        if (showCrit) {
            if (critW * 2 + 10 + 12 <= maxW) {
                cols = 2;
                want = Math.max(want, critW * 2 + 10 + 12);
            } else {
                want = Math.max(want, Math.min(maxW, critW + 12));
            }
        }
        int boxW = Math.min(maxW, want);
        int textW = boxW - 12;
        int colW = cols == 2 ? (textW - 10) / 2 + 10 : textW;
        List<FormattedCharSequence> lines = font.split(d.getDescription(), textW);
        int critRows = (crit.size() + cols - 1) / cols;
        int bodyH = 6 + lines.size() * 10 + (showCrit ? 10 + critRows * 10 : 0) + 2;
        int barH = 20;
        int h = barH + bodyH - 2;

        boolean left = nx + nSize - 2 + boxW > width - 4;
        int x = left ? nx - boxW + 2 : nx + nSize - 2;
        int y = ny + nSize / 2 - barH / 2;
        x = Mth.clamp(x, 4, Math.max(4, width - boxW - 4));
        if (y + h > height - 4) {
            y = Math.max(4, height - h - 4);
        }
        if (y < 4) {
            y = 4;
        }

        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        int bx = x;
        int by = y + barH - 2;
        g.fill(bx, by, bx + boxW, by + bodyH, 0xFF000000);
        g.fill(bx + 1, by + 1, bx + boxW - 1, by + bodyH - 1, 0xFF555555);
        g.fill(bx + 2, by + 2, bx + boxW - 2, by + bodyH - 2, 0xFF212121);
        int color = d.getType() == AdvancementType.CHALLENGE ? 0xE35BFF : 0x55FF55;
        int ly = by + 6;
        for (FormattedCharSequence line : lines) {
            g.drawString(font, line, bx + 6, ly, color, false);
            ly += 10;
        }
        if (showCrit) {
            int px = bx + 6;
            int pw = textW;
            g.fill(px, ly + 1, px + pw, ly + 5, 0xFF000000);
            g.fill(px + 1, ly + 2, px + pw - 1, ly + 4, 0xFF3A3A3A);
            g.fill(px + 1, ly + 2, px + 1 + Math.round((pw - 2) * doneCrit.size() / (float) total), ly + 4, 0xFFF2B33D);
            ly += 10;
            for (int i = 0; i < crit.size(); i++) {
                String c = crit.get(i);
                boolean ok = c.charAt(0) == '+';
                int cx = bx + 6 + (i % cols) * colW;
                int cy = ly + (i / cols) * 10;
                String mark = ok ? "+ " : "x ";
                g.drawString(font, mark, cx, cy, ok ? 0x55FF55 : 0xFF5555, false);
                String name = font.plainSubstrByWidth(c.substring(1), (cols == 2 ? colW - 10 : colW) - font.width(mark));
                g.drawString(font, name, cx + font.width(mark), cy, 0xDDDDDD, false);
            }
        }
        // the title bar on top, beside the node
        g.blitSprite(ResourceLocation.withDefaultNamespace(isDone ? "advancements/box_obtained" : "advancements/box_unobtained"), x, y, boxW, barH);
        g.drawString(font, d.getTitle(), x + 6, y + 6, 0xFFFFFF, true);
        if (!count.isEmpty()) {
            g.drawString(font, count, x + boxW - 6 - font.width(count), y + 6, 0xFFFFFF, true);
        }
        g.pose().popPose();
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            int t = tabAt(mx, my);
            if (t >= 0) {
                selectTab(t);
                return true;
            }
            if (mx >= viewX && mx < viewX + viewW && my >= viewY && my < viewY + viewH) {
                pressed = true;
                moved = false;
                pressX = mx;
                pressY = my;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (pressed && button == 0) {
            if (!moved && Math.abs(mx - pressX) + Math.abs(my - pressY) > 4) {
                moved = true;
                panX += (float) (mx - pressX);
                panY += (float) (my - pressY);
                return true;
            }
            if (moved) {
                panX += (float) dx;
                panY += (float) dy;
            }
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (pressed && button == 0) {
            pressed = false;
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (scrollY != 0 && mx >= viewX && mx < viewX + viewW && my >= viewY && my < viewY + viewH) {
            float z = Mth.clamp(zoom * (scrollY > 0 ? 1.12F : 1F / 1.12F), MIN_ZOOM, MAX_ZOOM);
            float ox = (float) (mx - viewX);
            float oy = (float) (my - viewY);
            panX = ox - (ox - panX) * z / zoom;
            panY = oy - (oy - panY) * z / zoom;
            zoom = z;
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyAdvancements.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    // ---------------------------------------------------------------- ClientAdvancements.Listener

    @Override
    public void onUpdateAdvancementProgress(AdvancementNode node, AdvancementProgress p) {
        progress.put(node, p);
    }

    @Override
    public void onSelectedTabChanged(@Nullable AdvancementHolder holder) {
        if (holder == null) {
            return;
        }
        if (dirty) {
            rebuild();
        }
        for (int i = 0; i < tabs.size(); i++) {
            AdvancementNode t = tabs.get(i);
            if (t != null && t.holder() == holder) {
                if (tab != i) {
                    tab = i;
                    if (viewW > 0) {
                        show(false);
                    }
                }
                return;
            }
        }
    }

    @Override
    public void onAddAdvancementRoot(AdvancementNode node) {
        dirty = true;
    }

    @Override
    public void onRemoveAdvancementRoot(AdvancementNode node) {
        dirty = true;
    }

    @Override
    public void onAddAdvancementTask(AdvancementNode node) {
        dirty = true;
    }

    @Override
    public void onRemoveAdvancementTask(AdvancementNode node) {
        dirty = true;
    }

    @Override
    public void onAdvancementsCleared() {
        progress.clear();
        dirty = true;
    }
}
