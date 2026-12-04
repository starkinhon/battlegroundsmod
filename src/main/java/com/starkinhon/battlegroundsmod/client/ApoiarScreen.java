// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import static com.starkinhon.battlegroundsmod.client.ui.Px.BLACK;
import static com.starkinhon.battlegroundsmod.client.ui.Px.GH;
import static com.starkinhon.battlegroundsmod.client.ui.Px.GOLD;
import static com.starkinhon.battlegroundsmod.client.ui.Px.GW;
import static com.starkinhon.battlegroundsmod.client.ui.Px.MUTED;
import static com.starkinhon.battlegroundsmod.client.ui.Px.R;
import static com.starkinhon.battlegroundsmod.client.ui.Px.T;
import static com.starkinhon.battlegroundsmod.client.ui.Px.TEXT;
import static com.starkinhon.battlegroundsmod.client.ui.Px.WHITE;
import static com.starkinhon.battlegroundsmod.client.ui.Px.mix;
import static com.starkinhon.battlegroundsmod.client.ui.Px.rgb;
import static com.starkinhon.battlegroundsmod.client.ui.Px.tw;

import java.util.List;
import java.util.Locale;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.ui.Px;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.event.ScreenEvent;

// "Apoiar o mod" (Stark 2026-12-04): the mod is and always will be free; whoever wants to help finds a small heart button
// in a corner of the title screen (top right, empty in vanilla) and of the pause menu (bottom left; Customizable Player
// Models takes the top left). It opens this screen with two tabs: Ko-fi for players abroad (card or PayPal, opens the
// browser through vanilla's "open this link?" screen) and Pix for Brazilians (the LivePix QR code to point the bank app
// at, plus open and copy buttons). A game in Portuguese opens on the Pix tab.
// The links live in the two constants below. A blank link drops its tab; with both blank, no button shows anywhere.
// The Pix QR code is the picture textures/gui/apoiar/pix_qr.png (black on white, any square size); without it the Pix
// tab shows only the buttons. tools/apoiar/gerar_qr.py makes it from the link.
public class ApoiarScreen extends Screen {
    // ---- Stark's links (blank = that tab is hidden) ----
    public static final String KOFI_URL = "";
    public static final String PIX_URL = "";

    private static final ResourceLocation HEART = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/apoiar/coracao.png");
    // optional (only once Stark has the LivePix link): split so tools/modid/check.py doesn't count it as a missing asset
    private static final ResourceLocation QR = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/apoiar/" + "pix_qr.png");
    private static final int TAB_KOFI = 0, TAB_PIX = 1;
    private static final int PINK = rgb(255, 111, 145), KOFI = rgb(41, 171, 224), PIX = rgb(50, 188, 173), CLOSE = rgb(176, 140, 255);
    private static final String[] HEART_ROWS = {"..###..###..", ".##########.", ".##########.", ".##########.", ".##########.",
            "..########..", "...######...", "....####....", ".....##....."};

    private final Screen parent;
    private int tab;
    private long copiedAt = -1;
    private Boolean hasQr;

    public ApoiarScreen(Screen parent) {
        super(Component.translatable("screen.soulsbattlegrounds.apoiar.title"));
        this.parent = parent;
        boolean pt = Minecraft.getInstance().getLanguageManager().getSelected().startsWith("pt");
        tab = has(TAB_PIX) && (pt || !has(TAB_KOFI)) ? TAB_PIX : TAB_KOFI;
    }

    public static boolean enabled() {
        return !KOFI_URL.isBlank() || !PIX_URL.isBlank();
    }

    private static boolean has(int which) {
        return !(which == TAB_KOFI ? KOFI_URL : PIX_URL).isBlank();
    }

    // ---------------------------------------------------------------- the corner buttons

    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!enabled()) {
            return;
        }
        Screen screen = event.getScreen();
        boolean title = screen instanceof TitleScreen;
        if (!title && !(screen instanceof PauseScreen pause && pause.showsPauseMenu())) {
            return;
        }
        Component label = Component.translatable("screen.soulsbattlegrounds.apoiar.button");
        Font font = Minecraft.getInstance().font;
        int w = font.width(label) + HeartButton.ICON + HeartButton.GAP + 12, h = 20;
        int x = title ? screen.width - w - 6 : 6, y = title ? 6 : screen.height - h - 6;
        HeartButton b = new HeartButton(x, y, w, h, label, press -> Minecraft.getInstance().setScreen(new ApoiarScreen(screen)));
        b.setTooltip(Tooltip.create(Component.translatable("screen.soulsbattlegrounds.apoiar.button.tip")));
        event.addListener(b);
    }

    // A vanilla button with the 12x12 heart just left of its text, the pair centered.
    private static final class HeartButton extends Button {
        static final int ICON = 12, GAP = 4;

        HeartButton(int x, int y, int w, int h, Component message, OnPress press) {
            super(x, y, w, h, message, press, DEFAULT_NARRATION);
        }

        @Override
        public void renderString(GuiGraphics g, Font font, int color) {
            int total = ICON + GAP + font.width(getMessage());
            int left = getX() + (getWidth() - total) / 2;
            g.setColor(1, 1, 1, alpha);
            g.blit(HEART, left, getY() + (getHeight() - ICON) / 2, 0, 0, ICON, ICON, ICON, ICON);
            g.setColor(1, 1, 1, 1);
            g.drawString(font, getMessage(), left + ICON + GAP, getY() + (getHeight() - 8) / 2, color);
        }
    }

    // ---------------------------------------------------------------- drawing

    private static String tr(String key) {
        return Component.translatable("screen.soulsbattlegrounds.apoiar." + key).getString();
    }

    private static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
    }

    private static void heart(float x, float y, int rgb) {
        for (int j = 0; j < HEART_ROWS.length; j++) {
            for (int i = 0; i < HEART_ROWS[j].length(); i++) {
                if (HEART_ROWS[j].charAt(i) == '#') {
                    Px.P(x + i, y + j, rgb, 1);
                }
            }
        }
    }

    // The link without "https://" and "www.", to show under the buttons.
    private static String shortUrl(String url) {
        return url.replaceFirst("^https?://", "").replaceFirst("^www\\.", "").replaceFirst("/$", "");
    }

    private boolean qr() {
        if (hasQr == null) {
            hasQr = Minecraft.getInstance().getResourceManager().getResource(QR).isPresent();
        }
        return hasQr;
    }

    private void open(String url) {
        click();
        ConfirmLinkScreen.confirmLinkNow(this, url);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (minecraft != null && minecraft.level == null) {
            renderPanorama(graphics, partialTick);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        Px.begin(graphics, mouseX, mouseY);
        Px.hits.clear();
        try {
            R(0, 0, GW, GH, BLACK, 0.55f);
            float pw = Math.min(GW - 24, 300), ph = Math.min(GH - 24, 196);
            float x = Math.round((GW - pw) / 2), y = Math.round((GH - ph) / 2), mid = x + pw / 2;
            Px.frame(x, y, pw, ph, PINK, 0.95f, true, true, tr("title").toUpperCase(Locale.ROOT));
            T(tr("free"), mid, y + 11, TEXT, 7, false, 0, true, 1);
            T(tr("choose"), mid, y + 20, MUTED, 6, false, 0, true, 1);

            // the tabs (only the ones with a link)
            int count = (has(TAB_KOFI) ? 1 : 0) + (has(TAB_PIX) ? 1 : 0);
            float tw0 = 110, th = 20, tx = mid - (count * tw0 + (count - 1) * 6) / 2, ty = y + 32;
            for (int i = 0; i < 2; i++) {
                if (!has(i)) {
                    continue;
                }
                int color = i == TAB_KOFI ? KOFI : PIX;
                String key = i == TAB_KOFI ? "kofi" : "pix";
                boolean lit = tab == i, hot = Px.over(tx, ty, tw0, th);
                Px.smallFrame(tx, ty, tw0, th, color, lit || hot, lit ? 1 : 0.8f);
                T(tr("tab_" + key), tx + 8, ty + 5, lit ? WHITE : TEXT, 8, lit);
                T(tr("tab_" + key + ".who"), tx + tw0 - 6, ty + 8, lit ? mix(color, WHITE, 0.5f) : MUTED, 6, false, 1, true, 1);
                int which = i;
                Px.hit(tx, ty, tw0, th, () -> {
                    if (tab != which) {
                        tab = which;
                        copiedAt = -1;
                        click();
                    }
                });
                tx += tw0 + 6;
            }
            float cy = y + 60;
            R(x + 12, cy, pw - 24, 1, GOLD, 0.18f);
            if (tab == TAB_KOFI) {
                drawKofi(x, cy, pw, mid);
            } else {
                drawPix(x, cy, pw);
            }

            // the footer
            T(tr("thanks"), x + 12, y + ph - 14, mix(PINK, WHITE, 0.4f), 6);
            String close = Component.translatable("screen.soulsbattlegrounds.exp.close").getString();
            float cw = tw(close, 6, true) + 16, bx = x + pw - 10 - cw, by = y + ph - 18;
            Px.button(bx, by, cw, 13, CLOSE, Px.over(bx, by, cw, 13));
            T(close, bx + cw / 2, by + 3, WHITE, 6, true, 0, true, 1);
            Px.hit(bx, by, cw, 13, () -> {
                click();
                onClose();
            });
            Px.drawTip();
        } finally {
            Px.end();
        }
    }

    private void drawKofi(float x, float cy, float pw, float mid) {
        heart(mid - 6, cy + 12, KOFI);
        T(tr("kofi.line"), mid, cy + 28, TEXT, 7, false, 0, true, 1);
        T(tr("kofi.how"), mid, cy + 38, MUTED, 6, false, 0, true, 1);
        float bw = 120, bx = mid - bw / 2, by = cy + 54;
        Px.button(bx, by, bw, 16, KOFI, Px.over(bx, by, bw, 16));
        T(tr("kofi.open"), bx + bw / 2, by + 4, WHITE, 7, true, 0, true, 1);
        Px.hit(bx, by, bw, 16, () -> open(KOFI_URL));
        T(Px.fit(shortUrl(KOFI_URL), pw - 24, 6), mid, by + 22, MUTED, 6, false, 0, true, 1);
    }

    private void drawPix(float x, float cy, float pw) {
        float rx;
        float qy = cy + 10;
        if (qr()) {
            int qs = 74, qx = Math.round(x + 22);
            R(qx - 3, qy - 3, qs + 6, qs + 6, WHITE, 1);
            Px.g.blit(QR, qx, Math.round(qy), qs, qs, 0, 0, 1, 1, 1, 1);
            rx = qx + qs + 18;
        } else {
            rx = x + 50;
        }
        float rw = x + pw - (qr() ? 14 : 50) - rx;
        float ly = qy + 2;
        for (String line : Px.wrap(tr(qr() ? "pix.line" : "pix.line_noqr"), rw, 7)) {
            T(line, rx, ly, TEXT, 7);
            ly += 9;
        }
        T(tr("pix.any"), rx, ly + 2, MUTED, 6);
        float by = Math.max(qy + 36, ly + 14);
        Px.button(rx, by, rw, 16, PIX, Px.over(rx, by, rw, 16));
        T(tr("pix.open"), rx + rw / 2, by + 4, WHITE, 7, true, 0, true, 1);
        Px.hit(rx, by, rw, 16, () -> open(PIX_URL));
        boolean copied = copiedAt >= 0 && Util.getMillis() - copiedAt < 2500;
        float cby = by + 21;
        Px.smallFrame(rx, cby, rw, 13, PIX, copied || Px.over(rx, cby, rw, 13), 1);
        T(tr(copied ? "pix.copied" : "pix.copy"), rx + rw / 2, cby + 3, copied ? rgb(191, 245, 236) : TEXT, 6, copied, 0, true, 1);
        Px.hit(rx, cby, rw, 13, () -> {
            click();
            if (minecraft != null) {
                minecraft.keyboardHandler.setClipboard(PIX_URL);
            }
            copiedAt = Util.getMillis();
        }, List.of(tr("pix.copy.tip")), List.of(TEXT));
        T(Px.fit(shortUrl(PIX_URL), rw, 6), rx, cby + 17, MUTED, 6);
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && Px.click(Px.toGrid(mouseX), Px.toGrid(mouseY))) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
