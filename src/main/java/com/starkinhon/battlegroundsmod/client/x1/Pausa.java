// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.livro.Tela;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

// The pause menu (preview bolsa.js, approved by Stark 2026-12-31): the world stops and becomes an engraving in the soul's
// color, torn down the middle, with the menu on the ink. The buttons are still the game's (and the other mods'): they are
// moved to their place here and drawn by this page instead of by themselves, so clicking, the narrator and what each one
// does stay as they were. If anything here fails, the menu goes back to how the game draws it.
final class Pausa implements Renderable {
    private static final int APAG = 0xA49696, VERMELHO = 0xC4242A;
    // left out on purpose: Mojang's own feedback pages
    private static final Set<String> FORA = Set.of("menu.sendFeedback", "menu.reportBugs", "menu.feedback");
    private static final List<String> SAIR = List.of("menu.returnToMenu", "menu.disconnect", "gui.disconnect");
    private static final List<List<String>> LINHAS = List.of(List.of("menu.returnToGame"), List.of("screen.soulsbattlegrounds.x1", "screen.soulsbattlegrounds.torneio"),
            List.of("screen.soulsbattlegrounds.x1.desistir"), List.of("gui.advancements", "gui.stats"), List.of("screen.soulsbattlegrounds.exp.button"),
            List.of("menu.options", "fml.menu.mods"), List.of("menu.shareToLan"), List.of("menu.playerReporting"), List.of("menu.server_links"));

    // A button on the page. tipo: 0 plain, 1 back to the game, 2 the X1, 3 the tournament, 4 the player's experience, 5 leave.
    private static final class Item {
        final AbstractWidget w;
        final int tipo, linha;
        float x, y, l, h, luz;

        Item(AbstractWidget w, int tipo, int linha) {
            this.w = w;
            this.tipo = tipo;
            this.linha = linha;
        }
    }

    private static boolean quebrou;
    private static Pausa atual;

    private final Screen tela;
    private final X1Arte a = new X1Arte();
    private final Pincel p = a.p;
    private final Dono eu = Dono.eu();
    private final List<Item> itens = new ArrayList<>();
    private Tela gravura;
    private boolean pediu;
    private int foco, coluna;
    private float te;
    private Item sobre;

    private Pausa(Screen tela) {
        this.tela = tela;
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Pausa::init);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Pausa::foto);
        NeoForge.EVENT_BUS.addListener(Pausa::tecla);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Pausa::fechou);
    }

    private static String chave(AbstractWidget w) {
        return w.getMessage().getContents() instanceof TranslatableContents t ? t.getKey() : "";
    }

    // ---------------------------------------------------------------- the game's buttons, in their places

    private static void init(ScreenEvent.Init.Post e) {
        if (quebrou || !(e.getScreen() instanceof PauseScreen s) || !s.showsPauseMenu() || Minecraft.getInstance().level == null) {
            return;
        }
        if (atual == null || atual.tela != s) {
            solta();
            atual = new Pausa(s);
        }
        atual.arruma(e);
    }

    private void arruma(ScreenEvent.Init.Post e) {
        itens.clear();
        te = 0;
        sobre = null;
        List<AbstractWidget> meio = new ArrayList<>(), miudos = new ArrayList<>();
        int mid = tela.width / 2;
        for (GuiEventListener l : e.getListenersList()) {
            if (l instanceof AbstractWidget w && w.visible && w.getX() >= mid - 130 && w.getX() + w.getWidth() <= mid + 130) {
                (w.getWidth() >= 60 ? meio : miudos).add(w);
            }
        }
        // the title of the game's menu goes too
        tela.renderables.removeIf(r -> r instanceof StringWidget t && chave(t).equals("menu.game"));
        meio.removeIf(w -> w instanceof StringWidget);
        List<AbstractWidget> resto = new ArrayList<>(meio);
        List<List<AbstractWidget>> linhas = new ArrayList<>();
        AbstractWidget sair = null;
        for (AbstractWidget w : meio) {
            if (chave(w).equals("screen.soulsbattlegrounds.x1")) {
                Button t = Button.builder(Component.translatable("screen.soulsbattlegrounds.torneio"), b -> TorneioClient.menu()).build();
                e.addListener(t);
                resto.add(t);
            }
        }
        for (List<String> ks : LINHAS) {
            List<AbstractWidget> l = new ArrayList<>();
            for (String k : ks) {
                resto.stream().filter(w -> chave(w).equals(k)).findFirst().ifPresent(l::add);
            }
            resto.removeAll(l);
            if (!l.isEmpty()) {
                linhas.add(l);
            }
        }
        for (AbstractWidget w : List.copyOf(resto)) {
            String k = chave(w);
            if (FORA.contains(k)) {
                e.removeListener(w);
                resto.remove(w);
            } else if (SAIR.contains(k) && sair == null) {
                sair = w;
                resto.remove(w);
            }
        }
        // whatever other mods put in the middle
        resto.forEach(w -> linhas.add(List.of(w)));
        if (sair != null) {
            linhas.add(List.of(sair));
        }
        float cheio = 0;
        for (List<AbstractWidget> l : linhas) {
            cheio += altura(l) + vao(l, sair);
        }
        a.mede();
        // with many of them the plain ones get shorter
        float y = 40, sobra = Math.min(0, (a.fora > 0 ? 306 : 330) - 40 - cheio), menos = linhas.isEmpty() ? 0 : Math.max(-10, sobra / linhas.size());
        int n = 0;
        for (List<AbstractWidget> l : linhas) {
            boolean x1 = chave(l.get(0)).equals("screen.soulsbattlegrounds.x1");
            float h = altura(l) + (x1 ? menos * 2 : menos);
            if (l.get(0) == sair) {
                y += 10;
            }
            float x = 210;
            for (int i = 0; i < l.size(); i++) {
                AbstractWidget w = l.get(i);
                String k = chave(w);
                Item t = new Item(w, k.equals("menu.returnToGame") ? 1 : x1 ? 2 + i : k.equals("screen.soulsbattlegrounds.exp.button") ? 4
                        : w == sair || k.equals("screen.soulsbattlegrounds.x1.desistir") ? 5 : 0, n);
                t.l = x1 ? l.size() == 1 ? 216 : i == 0 ? 146 : 62 : l.size() == 1 ? 220 : 112;
                t.x = x1 ? i == 0 ? 212 : 366 : x + i * 108;
                t.y = y;
                t.h = h;
                itens.add(t);
                tela.renderables.remove(w);
            }
            y += h + (t(l) == 1 ? 10 : x1 ? 12 : 4);
            n++;
        }
        // little buttons (icons of other mods) side by side at the foot of the ink
        float k = (float) (p.S / Minecraft.getInstance().getWindow().getGuiScale());
        int larg = miudos.stream().mapToInt(w -> w.getWidth() + 4).sum() - 4, mx = mid - larg / 2;
        for (AbstractWidget w : miudos) {
            w.setPosition(mx, Math.min(tela.height - w.getHeight() - 2, Math.round((y + 4 + a.OY) * k)));
            mx += w.getWidth() + 4;
        }
        for (Item i : itens) {
            i.w.setRectangle(Math.round(i.l * k), Math.round(i.h * k), Math.round((i.x + a.OX) * k), Math.round((i.y + a.OY) * k));
        }
        foco = Math.min(foco, Math.max(0, itens.size() - 1));
        tela.renderables.add(0, this);
    }

    private static int t(List<AbstractWidget> l) {
        return chave(l.get(0)).equals("menu.returnToGame") ? 1 : 0;
    }

    private static float altura(List<AbstractWidget> l) {
        String k = chave(l.get(0));
        return k.equals("screen.soulsbattlegrounds.x1") ? 64 : k.equals("menu.returnToGame") ? 28 : SAIR.contains(k) ? 26 : 24;
    }

    private static float vao(List<AbstractWidget> l, AbstractWidget sair) {
        return t(l) == 1 ? 10 : chave(l.get(0)).equals("screen.soulsbattlegrounds.x1") ? 12 : l.get(0) == sair ? 10 : 4;
    }

    private static void solta() {
        if (atual != null) {
            atual.a.fecha();
            if (atual.gravura != null) {
                atual.gravura.fecha();
            }
            atual = null;
        }
    }

    private static void fechou(ScreenEvent.Closing e) {
        if (atual != null && e.getScreen() == atual.tela) {
            // another screen over it comes back to a new page (init), so nothing is kept
            solta();
        }
    }

    // ---------------------------------------------------------------- keys

    private static void tecla(ScreenEvent.KeyPressed.Pre e) {
        Pausa q = atual;
        if (q == null || e.getScreen() != q.tela || q.itens.isEmpty()) {
            return;
        }
        int k = e.getKeyCode();
        if (k == GLFW.GLFW_KEY_ENTER || k == GLFW.GLFW_KEY_KP_ENTER || k == GLFW.GLFW_KEY_SPACE) {
            GuiEventListener f = q.tela.getFocused();
            if (f != null && q.itens.stream().noneMatch(i -> i.w == f)) {
                return;
            }
            Item i = q.itens.get(q.foco);
            if (i.w.active) {
                i.w.playDownSound(Minecraft.getInstance().getSoundManager());
                i.w.onClick(i.w.getX() + i.w.getWidth() / 2.0, i.w.getY() + i.w.getHeight() / 2.0);
            }
            e.setCanceled(true);
        } else if (k >= GLFW.GLFW_KEY_RIGHT && k <= GLFW.GLFW_KEY_UP) {
            q.anda(k);
            e.setCanceled(true);
        }
    }

    // Up and down keep the column they were in.
    private void anda(int k) {
        Item de = itens.get(foco);
        List<Item> l = itens.stream().filter(i -> i.linha == de.linha).toList();
        if (k == GLFW.GLFW_KEY_LEFT || k == GLFW.GLFW_KEY_RIGHT) {
            if (l.size() > 1) {
                coluna = 1 - l.indexOf(de);
                foco = itens.indexOf(l.get(coluna));
            }
        } else {
            int n = itens.get(itens.size() - 1).linha + 1, para = Math.floorMod(de.linha + (k == GLFW.GLFW_KEY_DOWN ? 1 : -1), n);
            if (l.size() > 1) {
                coluna = l.indexOf(de);
            }
            List<Item> v = itens.stream().filter(i -> i.linha == para).toList();
            foco = itens.indexOf(v.get(Math.min(coluna, v.size() - 1)));
        }
        tela.setFocused(itens.get(foco).w);
        a.toca("passa", -12);
    }

    // ---------------------------------------------------------------- the engraving

    // The world as it was drawn this frame, before anything of the interface.
    private static void foto(RenderGuiEvent.Pre e) {
        Pausa q = atual;
        if (q == null || q.pediu || quebrou || Minecraft.getInstance().screen != q.tela) {
            return;
        }
        q.pediu = true;
        try {
            q.grava();
        } catch (Exception x) {
            BattlegroundsMod.LOGGER.error("The pause menu's picture failed, showing a plain field", x);
        }
    }

    private void grava() {
        a.mede();
        RenderTarget de = Minecraft.getInstance().getMainRenderTarget();
        int w = Math.min(960, (a.x1 - a.x0) / 2), h = Math.min(540, (a.y1 - a.y0) / 2);
        RenderTarget meio = new TextureTarget(w * 2, h * 2, false, false), fim = new TextureTarget(w, h, false, false);
        int[] c = new int[w * h];
        try {
            copia(de, meio);
            copia(meio, fim);
            try (NativeImage im = new NativeImage(w, h, false)) {
                RenderSystem.bindTexture(fim.getColorTextureId());
                im.downloadTexture(0, false);
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        int v = im.getPixelRGBA(x, h - 1 - y);
                        c[y * w + x] = Math.round((v & 0xFF) * .3f + (v >> 8 & 0xFF) * .59f + (v >> 16 & 0xFF) * .11f);
                    }
                }
            }
        } finally {
            meio.destroyBuffers();
            fim.destroyBuffers();
            de.bindWrite(true);
        }
        int[] o = c.clone(), r = eu.r(), bay = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};
        Arrays.sort(o);
        float b = o[(int) (o.length * .03f)], t = Math.max(b + 1, o[(int) (o.length * .97f)]);
        gravura = new Tela("pausa", w, h);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float v = lim((c[y * w + x] - b) / (t - b)) * 4 + (bay[(y & 3) * 4 + (x & 3)] / 16f - .5f) * .9f;
                gravura.p(x, y, r[Mth.clamp(Math.round(v), 0, 4)], 255);
            }
        }
        gravura.sobe();
    }

    private static void copia(RenderTarget de, RenderTarget para) {
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, de.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, para.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, de.width, de.height, 0, 0, para.width, para.height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR);
    }

    // ---------------------------------------------------------------- the page

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        try {
            desenha(g, mx, my);
        } catch (RuntimeException x) {
            BattlegroundsMod.LOGGER.error("The pause menu's page failed, back to the game's own", x);
            quebrou = true;
            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
                solta();
                tela.resize(mc, tela.width, tela.height);
            });
        }
    }

    private void desenha(GuiGraphics g, int mx, int my) {
        a.mede();
        float d = a.anda();
        te += d;
        Item em = null;
        for (int i = 0; i < itens.size(); i++) {
            Item q = itens.get(i);
            if (q.w.visible && mx >= q.w.getX() && my >= q.w.getY() && mx < q.w.getX() + q.w.getWidth() && my < q.w.getY() + q.w.getHeight()) {
                em = q;
            } else if (q.w.isFocused() && i != foco && sobre == null) {
                foco = i;
            }
        }
        if (em != sobre) {
            sobre = em;
            if (em != null && itens.indexOf(em) != foco) {
                foco = itens.indexOf(em);
                a.toca("passa", -14, 1.1f);
            }
        }
        for (int i = 0; i < itens.size(); i++) {
            Item q = itens.get(i);
            q.luz += ((i == foco && q.w.active ? 1 : 0) - q.luz) * Math.min(1, d * .02f);
        }
        g.flush();
        a.comeca(g);
        try {
            pagina();
        } finally {
            a.termina(g);
        }
    }

    private void pagina() {
        int[] R = eu.r();
        float e = sai(te / 300), w = a.x1 - a.x0, h = a.y1 - a.y0;
        if (gravura != null) {
            p.imagem(gravura.id, a.x0, a.y0, w, h, sai(te / 220));
        } else {
            a.cobre(R[1], .9f * sai(te / 220));
        }
        var kj = Traco.kanji(p, eu, R[5]);
        if (kj != null) {
            p.imagem(kj, 92 - 120, 50, 240, 240, .9f * sai((te - 80) / 300));
        }
        // the player's soul, big, on the right
        boolean dela = Poses.tem(eu.id()) && !eu.id().equals("bills");
        float ya = Mth.clamp((a.mouseX() - 544) / 300, -1, 1) * 22, ol = Mth.clamp((a.mouseY() - 120) / 200, -1, 1);
        Poses.P P = dela ? Poses.poseDe(eu.id(), a.t, te - 60, 0) : calmo(2 - ol * 12, ya * .4f + 8, sen(a.t / 1000));
        X1Arte.Modo m = new X1Arte.Modo();
        m.contorno = 1;
        m.fio = 2;
        m.coisa = m.rosto = dela ? 1 : 0;
        a.lutador(eu.pele(), eu.slim(), eu.id(), "", R, 0, 544 + (1 - passa((te - 40) / 360, 1.1f)) * 200, 372, 22 / 3f, ya - 12, P, m);
        // the tear opens from the middle
        float me = 128 * e;
        for (int y = a.y0; y < a.y1; y++) {
            float q = 320 - me + dente(y, 5) * 1.4f, r = 320 + me + dente(y, 8) * 1.4f;
            p.caixa(R[5], q - 4, y, r - q + 8, 1);
            p.caixa(TINTA, q, y, r - q, 1);
        }
        float a0 = lim((e - .55f) / .45f);
        if (a0 > 0) {
            a.esc(tela.getTitle().getString(), 320, 24, APAG, 3, 0, a0, false, -1);
            for (int i = 0; i < itens.size(); i++) {
                item(itens.get(i), i == foco, R);
            }
        }
        plaquinha(R);
    }

    // Standing at ease, the head turned (degrees).
    private static Poses.P calmo(float x, float y, float w) {
        return Poses.CALMO.com(new float[] {2, -8 + w, 0}, new float[] {x, y, 0});
    }

    private void item(Item q, boolean on, int[] R) {
        float s = sai((te - 110 - q.linha * 28) / 240);
        if (s <= 0 || !q.w.visible) {
            return;
        }
        float x = q.x, y = q.y + Math.round((1 - s) * 26), h = Math.round(q.h), v = q.luz;
        if (q.tipo == 2) {
            faixa(x, y, q.l, h, on, v);
            return;
        }
        if (q.tipo == 3) {
            torneio(q.w.getMessage().getString(), x, y, q.l, h, on, v);
            return;
        }
        boolean sair = q.tipo == 5, xp = q.tipo == 4, volta = q.tipo == 1;
        int cor = sair ? VERMELHO : R[4];
        float w = q.l - h * .3f;
        if (xp) {
            a.placa(x - 2, y - 1, w + 4, h + 2, mist(R[4], R[6], .5f + .5f * sen(a.t / 420)));
        }
        a.placa(x, y, w, h, mist(volta ? 0x3E3035 : xp ? R[2] : 0x2A2024, cor, v));
        if (xp) {
            luz(x, y, w, h);
        }
        if (sair && v < .99f || volta) {
            a.placa(x, y + h - 2, w, 2, cor);
        }
        String t = q.w.getMessage().getString();
        boolean n = volta || xp;
        float k = volta ? 6 : 4, cabe = q.l - h * .3f - 12;
        while (k > 3 && p.larg(t, k, n) > cabe) {
            k--;
        }
        if (p.larg(t, k, n) > cabe) {
            n = false;
            t = p.cabeLinha(t, cabe, k, false);
        }
        a.esc(t, x + q.l / 2 + 1, y + h / 2 - k * 1.25f + .4f, !q.w.active ? APAG : v > .5f ? sair ? BRANCO : TINTA : sair ? 0xFF8C82 : xp ? BRANCO : PAPEL, k, 0, s, n, -1);
        if (xp) {
            estrelas(x, y, w, h, R);
        }
    }

    // The X1: the player's soul against its rival, blue against red.
    private void faixa(float X, float Y, float w, float h, boolean on, float v) {
        int A = 0x3078F0, B = 0xE23034;
        p.caixa(on ? PAPEL : 0x46363A, X - 2, Y - 2, w + 4, h + 4);
        for (int j = 0; j < h; j++) {
            float q = Math.round(w * .5f + (h / 2 - j) * .5f + dente(j + 40, 2) * .6f);
            boolean claro = j < h * .5f;
            p.caixa(claro ? mist(A, BRANCO, .14f) : A, X, Y + j, q, 1);
            p.caixa(claro ? mist(B, BRANCO, .14f) : B, X + q, Y + j, w - q, 1);
            if (j % 2 == 1 && j > h * .42f) {
                for (int k = j * 3 % 6; k < w - 1; k += 6) {
                    p.caixa(mist(k < q ? A : B, TINTA, .4f), X + k, Y + j, 2, 1);
                }
            }
            p.caixa(TINTA, X + q - 2, Y + j, 4, 1);
        }
        float t = Math.min(37, h - 14), g = Math.round(v * 2 + sen(a.t / 300));
        X1Arte.Ficha ele = X1Arte.ficha(X1Arte.indice(eu.id().equals("madara") ? "gojo" : "madara"));
        a.cabeca(eu.pele(), X + 5 + g, Y + h - t - 5, t, 1);
        a.cabeca(ele.pele(), X + w - 5 - t - g, Y + h - t - 5, t, 1);
        a.titulo("X1", X + w / 2, Y + h / 2, h < 50 ? 6 : 8, PAPEL, BRANCO, -1, 1);
    }

    private static final String[] TACA = {"#########", "#########", ".#######.", "..#####..", "...###...", "....#....", "..#####.."};

    private void torneio(String n, float X, float Y, float w, float h, boolean on, float v) {
        int o = mist(0xCE8618, 0xFABA38, v), sombra = mist(o, TINTA, .55f);
        p.caixa(on ? PAPEL : 0x46363A, X - 2, Y - 2, w + 4, h + 4);
        p.caixa(o, X, Y, w, h);
        for (int j = 1; j < h; j += 2) {
            for (int k = j * 3 % 6; j > h * .42f && k < w - 1; k += 6) {
                p.caixa(mist(o, TINTA, .22f), X + k, Y + j, 2, 1);
            }
        }
        float cx = X + w / 2;
        for (int d = 1; d >= 0; d--) {
            int c = d == 1 ? sombra : TINTA;
            for (int l = -1; l < 2; l += 2) {
                for (int[] b : new int[][] {{-27, 9, 9, 3}, {-27, 31, 9, 3}, {-18, 9, 3, 25}, {-18, 20, 9, 3}}) {
                    p.caixa(c, l < 0 ? cx + d + b[0] : cx + d - b[0] - b[2], Y + b[1] + d, b[2], b[3]);
                }
            }
        }
        for (int d = 1; d >= 0; d--) {
            for (int j = 0; j < TACA.length; j++) {
                int i = TACA[j].indexOf('#'), f = TACA[j].lastIndexOf('#') + 1;
                p.caixa(d == 1 ? sombra : BRANCO, cx - 9 + i * 2 + d, Y + 13 + j * 2 + d, (f - i) * 2, 2);
            }
        }
        a.esc(n, cx, Y + h - 15, TINTA, p.larg(n, 4, false) > w - 4 ? 3 : 4, 0, 1, false, -1);
    }

    // What makes the player's experience stand out: a light crossing it and little stars on its rim.
    private void luz(float X, float Y, float w, float h) {
        float q = a.t % 2600 / 1100;
        if (q >= 1) {
            return;
        }
        for (int n = 0; n < 2; n++) {
            for (int j = 0; j < h; j++) {
                float e0 = X + (h - j) * .3f, b = e0 + q * (w + 50) - 30 + (n == 0 ? 0 : 17), c0 = Math.max(e0, b), c1 = Math.min(e0 + w, b + (n == 0 ? 12 : 4));
                if (c1 > c0) {
                    p.caixa(BRANCO, c0, Y + j, c1 - c0, 1, n == 0 ? .5f : .35f);
                }
            }
        }
    }

    private void estrelas(float X, float Y, float w, float h, int[] R) {
        float[][] on = {{.04f, 0}, {.97f, .1f}, {.2f, 1}, {.8f, 1}, {.55f, 0}};
        for (int i = 0; i < on.length; i++) {
            float f = a.t / 1500 + i * .37f, x = Math.round(X + on[i][0] * w + (1 - on[i][1]) * h * .3f), y = Math.round(Y + on[i][1] * h);
            int n = Math.round(sen((f - Mth.floor(f)) * Math.PI) * 4);
            if (n < 1) {
                continue;
            }
            p.caixa(R[6], x - n, y, n * 2 + 1, 1);
            p.caixa(R[6], x, y - n, 1, n * 2 + 1);
            if (n > 2) {
                p.caixa(BRANCO, x - 1, y - 1, 3, 3);
            }
            p.caixa(BRANCO, x, y, 1, 1);
        }
    }

    // Whose soul it is, in the corner.
    private void plaquinha(int[] R) {
        float s = sai((te - 260) / 280), y = 318 - a.fora, dir = GW - a.lado, w = p.larg(eu.nome(), 4, false) + 24, x = (1 - s) * w;
        a.placa(dir - w + 4 + x, y, w + 16 + a.x1 - dir, 17, TINTA);
        a.esc(eu.nome(), dir - 10 + x, y + 4, PAPEL, 4, 1, 1, false, -1);
        String t = eu.ficha() < 0 ? "" : Dono.tier();
        if (!t.isEmpty()) {
            float W = p.larg(t) + 22, X = (1 - s) * W;
            a.placa(dir - W + 4 + X, y + 17, W + 16 + a.x1 - dir, 13, R[5]);
            a.esc(t, dir - 10 + X, y + 20, TINTA, 3, 1, 1, false, -1);
        }
    }
}
