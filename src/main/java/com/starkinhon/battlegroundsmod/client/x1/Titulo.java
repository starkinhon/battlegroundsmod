// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

// The title menu (preview titulo.js, approved by Stark 2026-12-31): the panorama goes on turning, the list is on a tear of ink
// and three souls wait on the right; clicking one brings it to the front. As in Pausa, the buttons are still the game's and the
// other mods': they are only moved and drawn by this page. The logo, the splash and the version lines of the game are left
// out by mixin/TitleScreenMixin while this is on. If anything here fails, the menu goes back to how the game draws it.
public final class Titulo implements Renderable {
    private static final int APAG = 0xA49696, VERMELHO = 0xC4242A, SAIR = 0xFF8C82;
    private static final List<String> GRANDES = List.of("menu.singleplayer", "menu.multiplayer", "menu.playdemo");
    private static final List<String> MIUDOS = List.of("menu.online", "fml.menu.mods", "menu.options");
    private static final String X1 = "screen.soulsbattlegrounds.x1", IDIOMA = "options.language", ACESSO = "options.accessibility";
    // where each soul stands (the front one first), how big and how turned
    private static final float[][] LUGAR = {{474, 358, 19.5f, -10}, {372, 338, 12.5f, 22}, {566, 338, 12.5f, -24}};

    // tipo: 0 plain, 1 big, 2 the X1, 3 leave, 4 the little plates at the foot
    private static final class Item {
        final AbstractWidget w;
        final int tipo, ordem;
        float x, y, l, h, luz;

        Item(AbstractWidget w, int tipo, int ordem) {
            this.w = w;
            this.tipo = tipo;
            this.ordem = ordem;
        }
    }

    private static boolean quebrou;
    private static Titulo atual;
    // whoever stands there stays while the game is open
    private static final String[] TRIO = {"gojo", "sukuna", "madara"};

    private final Screen tela;
    private final X1Arte a = new X1Arte();
    private final Pincel p = a.p;
    private final List<Item> itens = new ArrayList<>();
    private final float[] luz = new float[3];
    private float te, troca = 9000, treme;
    private int perto = -1;
    private Item sobre;
    // how far the game's Realms news icons go with their button
    private float realmsX, realmsY;

    private Titulo(Screen tela) {
        this.tela = tela;
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Titulo::init);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Titulo::clique);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Titulo::fechou);
    }

    // Is this page drawing the title menu? (mixin/TitleScreenMixin)
    public static boolean ligado(Screen s) {
        return atual != null && atual.tela == s && !quebrou;
    }

    public static float realmsX() {
        return atual == null ? 0 : atual.realmsX;
    }

    public static float realmsY() {
        return atual == null ? 0 : atual.realmsY;
    }

    private static String chave(AbstractWidget w) {
        return w.getMessage().getContents() instanceof TranslatableContents t ? t.getKey() : "";
    }

    private static void solta() {
        if (atual != null) {
            atual.a.fecha();
            atual = null;
        }
    }

    private static void fechou(ScreenEvent.Closing e) {
        if (atual != null && e.getScreen() == atual.tela) {
            solta();
        }
    }

    // ---------------------------------------------------------------- the game's buttons, in their places

    private static void init(ScreenEvent.Init.Post e) {
        if (quebrou || !(e.getScreen() instanceof TitleScreen s)) {
            return;
        }
        if (atual == null || atual.tela != s) {
            solta();
            atual = new Titulo(s);
        }
        atual.arruma(e);
    }

    private void arruma(ScreenEvent.Init.Post e) {
        itens.clear();
        sobre = null;
        realmsX = realmsY = 0;
        int mid = tela.width / 2;
        List<Item> lista = new ArrayList<>(), pe = new ArrayList<>();
        List<AbstractWidget> miudos = new ArrayList<>();
        for (GuiEventListener l : e.getListenersList()) {
            if (!(l instanceof AbstractWidget w) || !w.visible) {
                continue;
            }
            String k = chave(w);
            boolean meio = w.getX() >= mid - 130 && w.getX() + w.getWidth() <= mid + 130 && w.getY() < tela.height - 12;
            if (GRANDES.contains(k)) {
                lista.add(new Item(w, 1, GRANDES.indexOf(k)));
            } else if (k.equals(X1)) {
                lista.add(new Item(w, 2, 10));
            } else if (MIUDOS.contains(k)) {
                lista.add(new Item(w, 0, 20 + MIUDOS.indexOf(k)));
            } else if (k.equals("menu.quit")) {
                lista.add(new Item(w, 3, 90));
            } else if (k.equals(IDIOMA) || k.equals(ACESSO)) {
                pe.add(new Item(w, 4, 100));
            } else if (meio && w.getWidth() >= 60) {
                // whatever other mods put in the middle
                lista.add(new Item(w, 0, 40));
            } else if (meio) {
                miudos.add(w);
            }
        }
        lista.sort(java.util.Comparator.comparingInt(i -> i.ordem));
        a.mede();
        float cheio = 0;
        for (Item i : lista) {
            cheio += ALT[i.tipo] + VAO[i.tipo];
        }
        // with many of them everything gets shorter
        float f = Math.min(1, 192 / cheio), y = 127;
        for (Item i : lista) {
            if (i.tipo == 3) {
                y += 5 * f;
            }
            i.h = (float) Math.floor(ALT[i.tipo] * f);
            i.x = i.tipo == 2 ? 20 : 0;
            i.y = Math.round(y);
            i.l = i.tipo == 2 ? 196 : 252 - i.y * .2f;
            y += (ALT[i.tipo] + (i.tipo == 3 ? 0 : VAO[i.tipo])) * f;
        }
        float x = 10;
        for (Item i : pe) {
            i.x = x;
            i.y = 322;
            i.h = 15;
            i.l = p.larg(i.w.getMessage().getString()) + 16;
            x += i.l + 6;
        }
        itens.addAll(lista);
        itens.addAll(pe);
        float k = (float) (p.S / Minecraft.getInstance().getWindow().getGuiScale());
        for (Item i : itens) {
            i.w.setRectangle(Math.round(i.l * k), Math.round(i.h * k), Math.round((i.x + a.OX) * k), Math.round((i.y + a.OY) * k));
            tela.renderables.remove(i.w);
            if (chave(i.w).equals("menu.online")) {
                realmsX = i.w.getX() + i.w.getWidth() - (mid + 100);
                realmsY = i.w.getY() + (i.w.getHeight() - 20) / 2f - (tela.height / 4 + 80);
            }
        }
        // little buttons (icons of other mods) go on at the foot, after the two plates
        float mx = (x + 4 + a.OX) * k;
        for (AbstractWidget w : miudos) {
            w.setPosition(Math.round(mx), Math.min(tela.height - w.getHeight() - 12, Math.round((319 + a.OY) * k)));
            mx += w.getWidth() + 4;
        }
        tela.renderables.add(0, this);
    }

    // height and gap of each kind of row
    private static final float[] ALT = {20, 30, 26, 20, 15}, VAO = {2, 4, 6, 5, 0};

    // ---------------------------------------------------------------- the souls

    private static void clique(ScreenEvent.MouseButtonPressed.Post e) {
        Titulo q = atual;
        if (q == null || quebrou || e.getScreen() != q.tela || e.wasClickHandled() || e.getButton() != 0 || q.sobre != null || q.perto < 0) {
            return;
        }
        if (q.perto == 0) {
            // the front one gives its place to a divine soul that is not there
            List<String> n = new ArrayList<>();
            for (X1Arte.Ficha f : X1Arte.fichas()) {
                if (f.divina() && !List.of(TRIO).contains(f.id())) {
                    n.add(f.id());
                }
            }
            if (!n.isEmpty()) {
                TRIO[0] = n.get(ThreadLocalRandom.current().nextInt(n.size()));
            }
        } else {
            String t = TRIO[0];
            TRIO[0] = TRIO[q.perto];
            TRIO[q.perto] = t;
        }
        q.troca = 0;
        q.treme = 5;
        q.a.toca("forca", -7);
    }

    private int quem(float mx, float my) {
        if (mx < 286) {
            return -1;
        }
        for (int k = 0; k < 3; k++) {
            float w = k == 0 ? 48 : 38, h = k == 0 ? 230 : 150;
            if (mx >= LUGAR[k][0] - w && mx < LUGAR[k][0] + w && my >= LUGAR[k][1] - h && my < LUGAR[k][1]) {
                return k;
            }
        }
        return -1;
    }

    // ---------------------------------------------------------------- the page

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        try {
            desenha(g, mx, my);
        } catch (RuntimeException x) {
            BattlegroundsMod.LOGGER.error("The title menu's page failed, back to the game's own", x);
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
        troca += d;
        treme *= (float) Math.exp(-d / 110);
        Item em = null;
        for (Item q : itens) {
            if (q.w.visible && mx >= q.w.getX() && my >= q.w.getY() && mx < q.w.getX() + q.w.getWidth() && my < q.w.getY() + q.w.getHeight()) {
                em = q;
            }
        }
        if (em != sobre) {
            sobre = em;
            if (em != null) {
                a.toca("passa", -16, 1.1f);
            }
        }
        if (em != null && em.w.getTooltip() != null) {
            tela.setTooltipForNextRenderPass(em.w.getTooltip(), DefaultTooltipPositioner.INSTANCE, false);
        }
        int quem = em != null ? -1 : quem(a.mouseX(), a.mouseY());
        if (quem != perto) {
            perto = quem;
            if (quem >= 0) {
                a.toca("passa", -16, 1.1f);
            }
        }
        float k = Math.min(1, d * .018f);
        for (Item q : itens) {
            q.luz += ((q.w.active && (sobre != null ? sobre == q : q.w.isFocused()) ? 1 : 0) - q.luz) * k;
        }
        for (int i = 0; i < 3; i++) {
            luz[i] += ((i == perto ? 1 : 0) - luz[i]) * k;
        }
        g.flush();
        a.comeca(g);
        try {
            almas(treme > .2f ? sen(a.t * .11) * treme * .5f : 0);
            lista();
        } finally {
            a.termina(g);
        }
    }

    private void almas(float dx) {
        X1Arte.Ficha f = X1Arte.ficha(X1Arte.indice(TRIO[0]));
        int[] R = f.r();
        float e = sai(te / 420), tt = lim(troca / 380);
        var kj = Traco.kanji(p, new Dono(f.alma().i(), f.id(), f.nome(), R, f.pele(), f.slim()), R[5]);
        if (kj != null) {
            p.imagem(kj, 366 + dx, 6, 250, 250, .85f * vai(tt) * e);
        }
        // the ink floor under them
        for (int x = a.x0 & ~1; x < a.x1; x += 2) {
            float y = 318 + dente(x, 11) * 1.3f + (1 - e) * 50;
            p.caixa(R[5], x, y - 3, 2, 4, 1);
            p.caixa(TINTA, x, y, 2, a.y1 - y, 1);
        }
        Traco.fogo(p::caixa, LUGAR[0][0] + dx, LUGAR[0][1] - 6, 46, 190, R, a.t, .55f * vai(tt));
        for (int k = 2; k >= 0; k--) {
            X1Arte.Ficha s = X1Arte.ficha(X1Arte.indice(TRIO[k]));
            float[] l = LUGAR[k];
            boolean fr = k == 0, dela = Poses.tem(s.id()) && (fr || luz[k] > .5f) && !s.id().equals("bills");
            float v = luz[k], ch = passa((te - 180 - k * 110) / 420, 1.05f);
            Poses.P P = dela ? Poses.poseDe(s.id(), a.t, fr ? troca - 120 : 900, 0)
                    : Poses.CALMO.com(new float[] {2, -8 + sen(a.t / 900), 0}, new float[] {3, 8, 0});
            X1Arte.Modo m = new X1Arte.Modo();
            m.contorno = 1;
            m.fio = 2;
            m.corContorno = v > .5f ? PAPEL : TINTA;
            m.tinta = fr ? Math.max(0, 1 - tt * 1.6f) * .8f : .42f * (1 - v);
            m.cor = fr ? R[6] : s.r()[1];
            m.coisa = Poses.tem(s.id()) && (fr || v > .5f) ? 1 : 0;
            m.rosto = fr ? 1 : 0;
            float z = l[2] / 3 * (fr ? passa(tt, 1.3f) * .12f + .88f : 1 + v * .06f);
            a.lutador(s.pele(), s.slim(), s.id(), "", s.r(), 0, l[0] + dx + (1 - ch) * 260, l[1], z, l[3] + Mth.clamp((a.mouseX() - l[0]) / 300, -1, 1) * 10, P, m);
        }
        float w = p.larg(f.nome(), 5, true) + 26;
        // their feet are in the ink: nothing shows under the name
        float y = 322 - a.fora * .5f;
        p.caixa(TINTA, 300, y + 12, a.x1 - 300, a.y1 - y - 12, 1);
        a.placa(474 - w / 2 - 3, y, w, 19, TINTA);
        a.placa(474 - w / 2 - 3, y, w, 2, R[5]);
        a.esc(f.nome(), 477, y + 4, PAPEL, 5, 0, 1, true, -1);
    }

    private void lista() {
        int[] R = X1Arte.ficha(X1Arte.indice(TRIO[0])).r();
        float e = sai(te / 420), ch = passa((te - 200) / 420, 1.3f), lx = 118 - (1 - ch) * 300;
        for (int y = a.y0; y < a.y1; y++) {
            float x = 276 - (1 - e) * 320 - y * .2f + dente(y, 5) * 1.4f;
            p.caixa(R[5], x, y, 5, 1, 1);
            p.caixa(TINTA, a.x0, y, x - a.x0, 1, 1);
        }
        a.titulo("SOULS", lx, 46, 17, PAPEL, BRANCO, -1, 1);
        a.titulo("Battlegrounds", lx + 2, 82, 7, R[5], R[6], -1, 1);
        // a stroke of ink in the soul's color under the name
        for (int x = 0; x < 196 * ch; x++) {
            p.caixa(R[4], lx - 96 + x, 98 + dente(x, 2) * .35f, 1, (3 + sen(x / 196f * Math.PI) * 2) * .8f, 1);
        }
        int j = 0;
        for (Item i : itens) {
            item(i, sai((te - 260 - j++ * 45) / 280), R);
        }
        // the versions, on the ink at the foot
        float y = Math.min(349, 350 - a.fora);
        p.caixa(TINTA, a.x0, y - 1, 240 - a.x0, a.y1 - y + 1, 1);
        List<String> v = new ArrayList<>();
        net.neoforged.neoforge.internal.BrandingControl.forEachLine(true, false, (n, s) -> v.add(s));
        a.esc(String.join("/", v), a.x0 + a.lado + 6, y, APAG);
    }

    private void item(Item q, float b, int[] R) {
        if (b <= 0 || !q.w.visible) {
            return;
        }
        float v = q.luz, h = q.h, x = 20 - (1 - b) * 220;
        String t = q.w.getMessage().getString();
        if (q.tipo == 2) {
            a.faixa(x, q.y + 1, q.l, h - 2, v > .5f);
            return;
        }
        if (q.tipo == 4) {
            a.placa(q.x, q.y, q.l - 4, 15, mist(0x2C2226, R[4], v));
            a.esc(t, q.x + 8, q.y + 4, v > .5f ? TINTA : APAG);
            return;
        }
        boolean sair = q.tipo == 3;
        float k = q.tipo == 1 ? 7 : 4;
        while (k > 3 && p.larg(t, k, true) > q.l - 36) {
            k--;
        }
        if (v > .02f) {
            a.placa(-14, q.y, (p.larg(t, k, true) + 52) * v, h, sair ? VERMELHO : R[4]);
        }
        a.esc(t, x + v * 8, q.y + h / 2 - k * 1.25f + .4f, !q.w.active ? APAG : v > .5f ? sair ? BRANCO : TINTA : sair ? SAIR : PAPEL, k, -1, 1, q.tipo == 1, -1);
    }
}
