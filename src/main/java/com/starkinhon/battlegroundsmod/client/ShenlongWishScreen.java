// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

// Shenlong's wish menu, the approved preview's (forja/shenlong page.html #menu + ui.js): a dark green panel, the title,
// the cards with their own 16x16 pixel icon, name and description, and the reply line under them. Twelve wishes since the
// remake (Stark 2026-12-04, universe/shenlong/Wishes): four columns, three rows; the name sits by the icon (two lines when
// long) and the description runs under it the whole card wide, so it still fits at the large GUI scales.
// "Dominar o mundo" is the Pilaf's wish: Shenlong refuses it here and the menu stays open (nothing is spent).
// The scene does not pause and Esc does not close it: the dragon waits for an answer.
public class ShenlongWishScreen extends Screen {
    private static final String[] WISHES = {"poder", "despertar", "alma", "deus", "dragao", "imortal", "tecnicas", "reviver", "tesouro", "senzu",
        "amigo", "dominar"};
    private static final int COLS = 4;

    private static final Map<Character, Integer> PAL = Map.ofEntries(Map.entry('k', 0x1a1410), Map.entry('y', 0xffd23a), Map.entry('o', 0xf08a1c),
            Map.entry('w', 0xfff6d8), Map.entry('r', 0xe0362c), Map.entry('R', 0x8e1a14), Map.entry('b', 0x5ec8ff), Map.entry('B', 0x2a6fd0),
            Map.entry('g', 0x7ad24a), Map.entry('G', 0x2f7a2a), Map.entry('s', 0xcfd6de), Map.entry('S', 0x7b8794), Map.entry('c', 0x7ff3ff),
            Map.entry('C', 0x2aa7c4), Map.entry('p', 0xf2c2a0), Map.entry('n', 0x6b4a2a), Map.entry('e', 0x2fc06a), Map.entry('d', 0x9a6a20));

    private static final Map<String, String[]> ART = Map.ofEntries(Map.entry(
            "poder", new String[] {"......kk........", ".....kyyk.......", "....kyyyyk......", "...kyyyyyyk.....", "..kkkyyyykkk....", "....kyyyyk......",
                "....kyoyyk......", "....kyoyyk......", "....kyoyyk......", "..kkkkkkkkkk....", "..kooooooook....", "..kyyyyyyyyk....", "..kkkkkkkkkk...."}),
            Map.entry("reviver", new String[] {"................", "..kkk....kkk....", ".krrrk..krrrk...", "krwrrrkkrrrrrk..", "krwrrrrrrrrrrk..", "krrrrrrrrrrrrk..",
                "krrrrrrrrrrrRk..", ".krrrrrrrrrRk...", "..krrrrrrrRk....", "...krrrrrRk.....", "....krrrRk......", ".....krRk.......", "......kk........"}),
            Map.entry("alma", new String[] {".......k........", "......kbk.......", ".....kbbk.......", "....kbbbbk......", "...kbbcbbbk.....", "...kbccbbBk.....",
                "..kbbcwcbBBk....", "..kbccwccbBk....", "..kbcwwwcbBk....", "..kbcwwwcbBk....", "...kbcwcbBk.....", "....kbbbBk......", ".....kkkk......."}),
            Map.entry("imortal", new String[] {"..kkkkkkkkkk....", "..kdddddddk.....", "...kyyyyyk......", "...kyyyyyk......", "....kyyyk.......", ".....kyk........",
                "......k.........", ".....k.k........", "....k.y.k.......", "...k..y..k......", "...k.yyy.k......", "..kyyyyyyyk.....", "..kdddddddk.....",
                "..kkkkkkkkkk...."}),
            Map.entry("tesouro", new String[] {"................", "....kkkkkkk.....", "...kcwcccCCk....", "..kcwccccCCCk...", ".kkkkkkkkkkkkk..", ".kcwcccccccCCk..",
                "..kcwccccccCk...", "...kcwccccCk....", "....kcwcccCk....", ".....kcccCk.....", "......kcCk......", ".......kk.......", "................",
                "..kyyk.kyyk.kyk.", "..kook.kook.kok."}),
            Map.entry("senzu", new String[] {"................", "................", ".....kkkk.......", "....kgggGk......", "...kgwggggk.....", "..kgwgggggGk....",
                "..kgggggggGk....", "..kgggggggGk....", "...kgggggGk.....", "....kGGGGk......", ".....kkkk......."}),
            Map.entry("amigo", new String[] {"................", "...kkk....kkk...", "..knnnk..kkkkk..", "..kpppk..knnnk..", "..kpkpk..kpkpk..", "..kpppk..kpppk..",
                "...kkk....kkk...", "..kooook.kbbbbk.", ".kooooook.bbbbk.", ".kooooook.bbbbk.", ".kook.ook.bbbbk."}),
            Map.entry("dominar", new String[] {"................", "................", ".k....k....k....", ".kk..kyk..kk....", ".kyk.kyk.kyk....", ".kyykyyykyyk....",
                ".kyyyyryyyyk....", ".kyyyyyyyyyk....", ".kyryyyyyryk....", ".kyyyyyyyyyk....", ".kkkkkkkkkkk...."}),
            Map.entry("despertar", new String[] {".......k........", "......kyk.......", ".....kyoyk..k...", "....kyoooyk.kyk.", "....kyowoyk.kyk.",
                "...kyowwwoykyok.", "..kyoowwwooyook.", "..kyowwwwwoyook.", ".kyowwwwwwwooyk.", ".kyowwwwwwwwoyk.", ".kyoowwwwwwooyk.", "..kyoowwwwooyk..",
                "...kyyoooooyk...", "....kkkkkkkk...."}),
            Map.entry("dragao", new String[] {"................", "....kkkkkkkk....", "...kkooooookk...", "..kwwwoooooook..", ".kkwwwoooooookk.",
                ".kowwwooooooook.", ".kooooooroooook.", ".kooooorrrooook.", ".koooorrrrroodk.", ".kooooorrrooddk.", ".kooooororodddk.", ".kkooooooodddkk.",
                "..kooooooddddk..", "...kkooodddkk...", "....kkkkkkkk...."}),
            Map.entry("tecnicas", new String[] {"................", "..kkkkkkkkkkk...", ".knwwwwwwwwwnk..", ".knkkkkkkkkknk..", "..kwwwwwwwwwk...",
                "..kwbbwwwbbwk...", "..kwwbbbbbwwk...", "..kwwwbbbwwwk...", "..kwwbbbbbwwk...", "..kwbbwwwbbwk...", "..kwwwwwwwwwk...", ".knkkkkkkkkknk..",
                ".knwwwwwwwwwnk..", "..kkkkkkkkkkk..."}),
            Map.entry("deus", new String[] {"........kkkk....", ".......kwyyk....", "......kwyyk.....", ".....kwyyk......", "....kwyyykkkk...",
                "...kwyyyyyyyk...", "...kkkkkyyyk....", ".......kyyk.....", "......kyyk......", ".....kyyk.......", "....kyyk........", "...kyk..........",
                "...kk..........."}));

    private Component note = Component.empty();
    private boolean sent;

    public ShenlongWishScreen() {
        super(Component.translatable("shenlong.soulsbattlegrounds.menu"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    // The panel (inset 8% / 7% like the preview's #menu) and its cards.
    // (tighter at the large GUI scales, so four columns still have room)
    private int px0() {
        return Math.round(width * (width < 560 ? 0.03f : 0.07f));
    }

    private int py0() {
        return Math.round(height * (height < 320 ? 0.05f : 0.08f));
    }

    private int pw() {
        return width - 2 * px0();
    }

    private int ph() {
        return height - 2 * py0();
    }

    private int pad() {
        return Math.max(6, Math.round(pw() * 0.026f));
    }

    private int titleH() {
        return 9 * titleScale() + 8;
    }

    private int titleScale() {
        return width >= 560 ? 2 : 1;
    }

    private int gap() {
        return Math.max(4, Math.round(width * 0.012f));
    }

    private int[] card(int i) {
        int pad = pad(), gap = gap();
        int gx = px0() + pad, gy = py0() + pad + titleH();
        int gw = pw() - 2 * pad, gh = ph() - 2 * pad - titleH() - 16;
        int rows = (WISHES.length + COLS - 1) / COLS;
        int cw = (gw - (COLS - 1) * gap) / COLS, ch = (gh - (rows - 1) * gap) / rows;
        int col = i % COLS, row = i / COLS;
        return new int[] {gx + col * (cw + gap), gy + row * (ch + gap), cw, ch};
    }

    private int hovered(double mx, double my) {
        for (int i = 0; i < WISHES.length; i++) {
            int[] c = card(i);
            if (mx >= c[0] && mx < c[0] + c[2] && my >= c[1] && my < c[1] + c[3]) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // No blur, no dark wash: the dragon stays in view behind the panel.
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x0 = px0(), y0 = py0(), w = pw(), h = ph();
        // Glow (0 0 40px rgba(60,200,110,.25)), the outer dark ring, the green border and the body.
        for (int k = 6; k >= 1; k--) {
            int a = (int) (0x10 * (7 - k) / 6.0);
            g.fill(x0 - 2 - k * 3, y0 - 2 - k * 3, x0 + w + 2 + k * 3, y0 + h + 2 + k * 3, (a << 24) | 0x3cc86e);
        }
        g.fill(x0 - 4, y0 - 4, x0 + w + 4, y0 + h + 4, 0xFF0A1A10);
        g.fill(x0 - 2, y0 - 2, x0 + w + 2, y0 + h + 2, 0xFF3E8F55);
        g.fill(x0, y0, x0 + w, y0 + h, 0xDB060E09);

        int ts = titleScale();
        g.pose().pushPose();
        g.pose().translate(x0 + w / 2f, y0 + pad(), 0);
        g.pose().scale(ts, ts, 1);
        g.drawString(font, title, -font.width(title) / 2, 0, 0xBFF5C6, true);
        g.pose().popPose();

        int hover = sent ? -1 : hovered(mouseX, mouseY);
        for (int i = 0; i < WISHES.length; i++) {
            int[] c = card(i);
            boolean on = i == hover;
            g.fill(c[0], c[1], c[0] + c[2], c[1] + c[3], on ? 0xFFFFB03A : 0xFF2A5A38);
            g.fill(c[0] + 2, c[1] + 2, c[0] + c[2] - 2, c[1] + c[3] - 2, on ? 0xFF18301F : 0xFF0F2216);
            int icon = c[3] >= 80 && c[2] >= 150 ? 2 : 1;
            int ix = c[0] + 6, iy = c[1] + 5;
            icon(g, WISHES[i], ix, iy, icon);
            int tx = ix + 16 * icon + 5, tw = c[0] + c[2] - 5 - tx;
            Component name = Component.translatable("shenlong.soulsbattlegrounds.desejo." + WISHES[i]);
            List<FormattedCharSequence> nameLines = font.split(name, Math.max(20, tw));
            int ny = nameLines.size() > 1 ? iy : iy + (16 * icon - 8) / 2;
            for (int n = 0; n < Math.min(2, nameLines.size()); n++) {
                g.drawString(font, nameLines.get(n), tx, ny + n * 9, 0xE7F7E8, false);
            }
            // The description a size smaller than the name (12.5 vs 16 px in the preview), under the icon, the card wide.
            float ds = c[2] >= 150 ? 0.8f : 0.75f;
            int dx = c[0] + 6, dw = c[2] - 12;
            List<FormattedCharSequence> lines = font.split(Component.translatable("shenlong.soulsbattlegrounds.desejo." + WISHES[i] + ".desc"),
                    Math.max(20, (int) (dw / ds)));
            float ly = iy + Math.max(16 * icon, Math.min(2, nameLines.size()) * 9) + 3, maxY = c[1] + c[3] - 3;
            g.pose().pushPose();
            g.pose().translate(dx, 0, 0);
            g.pose().scale(ds, ds, 1);
            for (FormattedCharSequence line : lines) {
                if (ly + 8 * ds > maxY) {
                    break;
                }
                g.drawString(font, line, 0, Math.round(ly / ds), 0x9FC2A6, false);
                ly += 9 * ds;
            }
            g.pose().popPose();
        }
        if (!note.getString().isEmpty()) {
            g.drawCenteredString(font, note, x0 + w / 2, y0 + h - pad() - 10, 0xFFB03A);
        }
    }

    private static void icon(GuiGraphics g, String name, int x, int y, int s) {
        String[] art = ART.get(name);
        if (art == null) {
            return;
        }
        for (int r = 0; r < art.length; r++) {
            String row = art[r];
            for (int c = 0; c < row.length(); c++) {
                Integer col = PAL.get(row.charAt(c));
                if (col != null) {
                    g.fill(x + c * s, y + r * s, x + (c + 1) * s, y + (r + 1) * s, 0xFF000000 | col);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (sent) {
            return true;
        }
        int i = hovered(mx, my);
        if (i < 0) {
            return super.mouseClicked(mx, my, button);
        }
        String wish = WISHES[i];
        if (minecraft != null && minecraft.player != null) {
            minecraft.player.playSound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, 1.4f);
        }
        if ("dominar".equals(wish)) {
            note = Component.translatable("shenlong.soulsbattlegrounds.desejo.dominar.resposta");
            return true;
        }
        sent = true;
        PacketDistributor.sendToServer(new ModPayloads.ShenlongWish(wish));
        return true;
    }
}
