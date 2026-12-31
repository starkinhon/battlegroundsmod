// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;

import java.lang.ref.WeakReference;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.client.CrystalInventory;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Tela;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.power.Tiers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

// The inventory (preview bolsa.js, approved by Stark 2026-12-31): a torn panel with the soul's field behind the player, who
// is bigger and comes out of it. Painted on the game's own grid, with every slot where Minecraft has it. The items, the
// recipe book and what other mods add are drawn by the game over this.
public final class BolsaArte {
    // The panel's picture: how much of it is left of and over the 176 x 166 box.
    private static final int W = 208, H = 184, PX = 14, PY = 8;
    private static final Traco.Forma CAMPO = new Traco.Forma(186, 82, 56, 44, 130, 36, 66);

    private static X1Arte arte;
    private static Tela painel;
    private static String feito = "";
    // the game's picture of the player and its flat shape
    private static Pincel.Alvo janela, vulto;
    private static WeakReference<Screen> aberta = new WeakReference<>(null);
    private static long abriu;
    private static boolean subindo;
    private static Dono eu;

    private BolsaArte() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BolsaArte::antes);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, BolsaArte::depois);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BolsaArte::clique);
        NeoForge.EVENT_BUS.addListener(BolsaArte::fecha);
        NeoForge.EVENT_BUS.addListener(BolsaArte::etiqueta);
    }

    private static X1Arte arte() {
        if (arte == null) {
            arte = new X1Arte();
        }
        int s = Math.max(1, (int) Minecraft.getInstance().getWindow().getGuiScale());
        if (arte.p.S != s) {
            solta();
            arte.p.S = s;
        }
        return arte;
    }

    private static void solta() {
        if (janela != null) {
            janela.apaga();
            vulto.apaga();
            janela = vulto = null;
            Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        }
    }

    public static void toca(String nome, float db) {
        arte().toca(nome, db);
    }

    // ---------------------------------------------------------------- the screen

    private static float desde() {
        return net.minecraft.Util.getMillis() - abriu;
    }

    // It comes up from below when it opens.
    private static void antes(ScreenEvent.Render.Pre e) {
        if (!(e.getScreen() instanceof InventoryScreen s)) {
            return;
        }
        if (aberta.get() != s) {
            aberta = new WeakReference<>(s);
            abriu = net.minecraft.Util.getMillis();
        }
        arte().anda();
        float q = desde() / 300;
        subindo = q < 1 && CrystalInventory.wanted();
        if (subindo) {
            int dy = Math.round((1 - passa(q, 1.2f)) * 46);
            GuiGraphics g = e.getGuiGraphics();
            // the dark of the game's own background, where it has just left
            if (dy > 0) {
                g.fill(0, 0, s.width, dy, 0xC0101010);
            }
            g.pose().pushPose();
            g.pose().translate(0, dy, 0);
        }
    }

    private static void depois(ScreenEvent.Render.Post e) {
        if (subindo && e.getScreen() instanceof InventoryScreen) {
            subindo = false;
            e.getGuiGraphics().pose().popPose();
        }
    }

    private static void fecha(ScreenEvent.Closing e) {
        if (e.getScreen() instanceof InventoryScreen) {
            solta();
            eu = null;
        }
    }

    private static void clique(ScreenEvent.MouseButtonPressed.Pre e) {
        if (e.getScreen() instanceof InventoryScreen s && CrystalInventory.active()) {
            Slot l = s.getSlotUnderMouse();
            boolean mao = !s.getMenu().getCarried().isEmpty();
            if (l != null && (mao || l.hasItem())) {
                toca(mao ? "clica" : "passa", -8);
            }
        }
    }

    private static void etiqueta(RenderTooltipEvent.Color e) {
        if (eu != null && CrystalInventory.active() && Minecraft.getInstance().screen instanceof InventoryScreen) {
            e.setBackground(0xF4000000 | TINTA);
            e.setBorderStart(0xFF000000 | eu.r()[4]);
            e.setBorderEnd(0xFF000000 | eu.r()[4]);
        }
    }

    // ---------------------------------------------------------------- the panel

    private static void faz(X1Arte a, Dono d, boolean claro) {
        String k = d.id() + d.r()[4] + claro;
        if (k.equals(feito) && painel != null) {
            return;
        }
        a.p.solta();
        if (painel == null) {
            painel = new Tela("bolsa", W, H);
        }
        int cF = claro ? 0xE8DCCA : 0x181113;
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                painel.p(x, y, 0, 0);
            }
        }
        for (int v = 0; v < 2; v++) {
            for (int j = 0; j < 168; j++) {
                float e = dente(j, 1) * .5f, f = dente(j, 4) * .5f;
                int x0 = PX + Math.round((v == 0 ? -1 : -5) + e), y = PY + j + (v == 0 ? 1 : -3);
                for (int i = 0; i < Math.round(186 - e + f); i++) {
                    painel.p(x0 + i, y, v == 0 ? d.r()[4] : cF, 255);
                }
            }
        }
        for (int i = 0; i < 186; i++) {
            int h = 79 + Math.round(dente(i & ~1, 7) * .7f);
            for (int j = 0; j < h; j++) {
                painel.p(PX - 5 + i, PY - 3 + j, Traco.cor(d, CAMPO, i, j), 255);
            }
        }
        painel.sobe();
        feito = k;
    }

    public static void desenha(GuiGraphics g, int x, int y, int mx, int my, AbstractContainerMenu menu, Player player, boolean claro) {
        X1Arte a = arte();
        Pincel p = a.p;
        eu = Dono.eu();
        int[] R = eu.r();
        PowerData dados = player.getData(ModAttachments.POWER);
        p.comeca(g, p.S);
        try {
            faz(a, eu, claro);
            p.imagem(painel.id, x - PX, y - PY, W, H, 1);
            lugares(p, menu, x, y, mx, my, R, claro);
            // the arrow of the crafting grid
            for (int i = 0; i < 14; i++) {
                p.caixa(TINTA, x + 135 + i, y + 36 - (i < 8 ? 1 : 13 - i), 1, i < 8 ? 3 : (13 - i) * 2 + 1);
            }
            poder(a, dados, x + 97, y + 56, R);
            boneco(a, g, player, x + 51, y + 77, mx, my, R);
            nome(a, Tiers.name(dados.tier).getString(), x, y, R);
        } finally {
            p.termina();
        }
    }

    private static void lugares(Pincel p, AbstractContainerMenu menu, int x, int y, int mx, int my, int[] R, boolean claro) {
        int cS = claro ? 0xCEBEAA : 0x2C2125, cB = claro ? 0xA69280 : 0x0C0809;
        for (Slot s : menu.slots) {
            if (!s.isActive()) {
                continue;
            }
            int X = x + s.x, Y = y + s.y;
            boolean campo = s.y < 80;
            p.caixa(campo ? TINTA : cB, X - 1, Y - 1, 18, 18, campo ? .9f : 1);
            p.caixa(campo ? 0x281D21 : cS, X, Y, 16, 16);
            if (s.y == 142) {
                p.caixa(R[4], X - 1, Y + 17, 18, 1);
            }
            if (mx >= X - 1 && mx < X + 17 && my >= Y - 1 && my < Y + 17) {
                int c = claro && !campo ? TINTA : BRANCO;
                for (int k = 0; k < 4; k++) {
                    int i = k % 2, j = k / 2;
                    p.caixa(c, X + (i == 0 ? -1 : 13), Y + (j == 0 ? -1 : 16), 4, 1);
                    p.caixa(c, X + (i == 0 ? -1 : 16), Y + (j == 0 ? -1 : 13), 1, 4);
                }
            }
        }
    }

    private static void poder(X1Arte a, PowerData d, int x, int y, int[] R) {
        String t = Dono.poder(d), n = Component.translatable("screen.soulsbattlegrounds.diario.poder").getString();
        if (t.isEmpty()) {
            return;
        }
        Pincel p = a.p;
        p.caixa(TINTA, x - 3, y - 3, 83, 22, .92f);
        // big numbers get smaller letters
        float k = p.larg(n) + p.larg(t) + 4 > 77 ? 2 : 3;
        a.esc(n, x, y, R[6]);
        a.esc(t, x + 77, y + (k == 2 ? 1 : 0), PAPEL, k, 1, 1, false, -1);
        p.caixa(0, x - 1, y + 10, 79, 6);
        p.caixa(0x403236, x, y + 11, 77, 4);
        float w = 77 * lim((float) (d.poder / Progression.cost(d.tier))) * sai(lim((desde() - 200) / 600));
        p.caixa(R[4], x, y + 11, w, 4);
        p.caixa(R[6], x, y + 11, w, 1);
    }

    // The player as the game shows it (armor, what is in the hands, other mods' models), bigger, with an ink outline.
    private static void boneco(X1Arte a, GuiGraphics g, Player player, int x, int y, int mx, int my, int[] R) {
        Pincel p = a.p;
        Traco.fogo(p::caixa, x, y, 18, 66, R, a.t, .5f);
        for (int j = -3; j <= 3; j++) {
            float l = 17 * Mth.sqrt(1 - j * j / 12.96f);
            p.caixa(0, x - l, y + j - 1, l * 2, 1, .4f);
        }
        p.solta();
        int s = 51, m = y - 46, lw = 75, lh = 85;
        Runnable eleMesmo = () -> InventoryScreen.renderEntityInInventoryFollowsMouse(g, x - lw, m - lh, x + lw, m + lh, s, .0625f, mx, my, player);
        int gw = g.guiWidth(), gh = g.guiHeight();
        if (janela == null || janela.w != gw || janela.h != gh) {
            solta();
            janela = new Pincel.Alvo(gw, gh, p.S, true);
            vulto = p.novo(lw * 2, lh * 2);
        }
        p.copia(janela, eleMesmo);
        float dy = g.pose().last().pose().m31();
        p.pinta(vulto, () -> {
            p.alvo(janela, x - lw, m - lh + dy, lw * 2, lh * 2, 0, 0, lw * 2, lh * 2, BRANCO, 1);
            p.chapa(BRANCO, lw * 2, lh * 2);
        });
        for (int i = 0; i < 8; i++) {
            float an = i * Mth.HALF_PI / 2;
            p.alvo(vulto, 0, 0, lw * 2, lh * 2, x - lw + Mth.cos(an) * 4 / 3, m - lh + Mth.sin(an) * 4 / 3, lw * 2, lh * 2, TINTA, 1);
        }
        p.termina();
        eleMesmo.run();
        p.comeca(g, p.S);
    }

    // The soul's name on a plate over the panel, with the Tier beside it.
    private static void nome(X1Arte a, String tier, int x, int y, int[] R) {
        String n = eu.nome();
        float w = a.p.larg(n, 4, false) + 18, q = a.p.larg(tier) + 14, X = Math.max(x + 72, x + 185 - w - q);
        a.placa(X - 2, y - 21, w, 17, TINTA);
        a.esc(n, X + 9, y - 17, PAPEL, 4, -1, 1, false, -1);
        a.placa(X + w - 2, y - 21, q, 17, R[4]);
        a.esc(tier, X + w + 8, y - 16, TINTA);
    }

    // Escuro, Claro, Minecraft.
    public static void botao(GuiGraphics g, String n, int x, int y, int w, boolean on, boolean sobre) {
        X1Arte a = arte();
        a.p.comeca(g, a.p.S);
        try {
            a.placa(x, y, w, 15, on ? PAPEL : TINTA, sobre || on ? 1 : .8f, .3f);
            a.esc(n, x + 9, y + 4.4f, on ? TINTA : PAPEL);
        } finally {
            a.p.termina();
        }
    }
}
