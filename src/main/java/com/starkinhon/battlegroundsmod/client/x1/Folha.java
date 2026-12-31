// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Tela;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// What the full screens of the interface of 2026-12-31 share (preview junta.js and fim.js, approved by Stark): a page of
// 640 x 360 units, areas that answer to the mouse and to the arrows with a soft light, and the pieces they are painted with.
abstract class Folha extends Screen {
    static final int APAG = 0xA49696, RUIM = 0xFF968C;
    static final int[] ESMERALDA = Alma.rampa(138, .55f), DOURADO = Alma.rampa(37, .8f), ROXO = Alma.rampa(276, .62f), SANGUE = Alma.rampa(350, .7f);

    // An area of the page: (X, Y, W, H) in its units, the others in the game's grid (dev's /devc alvo).
    record Area(String id, int x, int y, int w, int h, float X, float Y, float W, float H, Runnable faz, Runnable dir) {
    }

    protected final X1Arte a = new X1Arte();
    protected final Pincel p = a.p;
    protected List<Area> hits = new ArrayList<>();
    private final Map<String, Float> luzes = new HashMap<>();
    private static ResourceLocation brilho;
    // what the mouse or the arrows are on ("" = nothing), and whether it was the mouse
    protected String em = "";
    private boolean mouse = true;
    // ms since the screen opened, and the shake
    protected float te, treme;
    private double mxAntes = -1, myAntes = -1;

    protected Folha(Component nome) {
        super(nome);
    }

    protected abstract void pagina();

    protected void passo(float d) {
    }

    // Quiet areas make no sound when the mouse reaches them.
    protected boolean mudo(String id) {
        return false;
    }

    // While true the mouse keeps the area it is on (a wish being held).
    protected boolean preso() {
        return false;
    }

    // Which area is under (x, y) for a screen that is not made of boxes ("" = none); null = the box it is in.
    protected String sob(float x, float y) {
        return null;
    }

    // ---------------------------------------------------------------- frame

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        a.mede();
        float d = a.anda();
        te += d;
        treme *= (float) Math.exp(-d / 110);
        Minecraft mc = Minecraft.getInstance();
        if (mc.mouseHandler.xpos() != mxAntes || mc.mouseHandler.ypos() != myAntes) {
            mxAntes = mc.mouseHandler.xpos();
            myAntes = mc.mouseHandler.ypos();
            mouse = true;
        }
        passaMouse();
        if (!em.isEmpty()) {
            luzes.putIfAbsent(em, 0f);
        }
        float k = Math.min(1, d * .018f);
        luzes.replaceAll((i, v) -> v + ((i.equals(em) ? 1 : 0) - v) * k);
        luzes.entrySet().removeIf(e -> !e.getKey().equals(em) && e.getValue() < .004f);
        passo(d);
        if (fechada) {
            // it closed by itself just now: its pictures are gone
            return;
        }
        g.flush();
        a.comeca(g);
        hits = new ArrayList<>();
        try {
            pagina();
        } finally {
            a.termina(g);
        }
    }

    private boolean fechada;

    @Override
    public void added() {
        fechada = false;
        super.added();
    }

    @Override
    public void removed() {
        fechada = true;
        a.fecha();
        super.removed();
    }

    // ---------------------------------------------------------------- areas

    protected void bota(String id, float x, float y, float w, float h, Runnable faz) {
        bota(id, x, y, w, h, faz, null);
    }

    protected void bota(String id, float x, float y, float w, float h, Runnable faz, Runnable dir) {
        double k = p.S / Minecraft.getInstance().getWindow().getGuiScale();
        hits.add(new Area(id, (int) Math.round((x + a.OX) * k), (int) Math.round((y + a.OY) * k), (int) Math.round(w * k), (int) Math.round(h * k), x, y, w, h, faz, dir));
    }

    // 0 to 1: how lit an area is.
    protected float on(String id) {
        return luzes.getOrDefault(id, 0f);
    }

    protected Area area(String id) {
        for (Area r : hits) {
            if (r.id.equals(id)) {
                return r;
            }
        }
        return null;
    }

    // Sees where the mouse is now (a click can come before the next frame).
    protected void olha() {
        mouse = true;
        passaMouse();
    }

    private void passaMouse() {
        if (!mouse || preso()) {
            if (!mouse && !em.isEmpty() && area(em) == null) {
                em = "";
            }
            return;
        }
        float x = a.mouseX(), y = a.mouseY();
        String q = "";
        String dele = sob(x, y);
        for (Area r : hits) {
            if (dele == null && x >= r.X && x < r.X + r.W && y >= r.Y && y < r.Y + r.H) {
                q = r.id;
            }
        }
        if (dele != null && area(dele) != null) {
            q = dele;
        }
        if (!q.equals(em)) {
            em = q;
            if (!q.isEmpty() && !mudo(q)) {
                a.toca("passa", -16, 1.1f);
            }
        }
    }

    // A new step of the same screen: nothing under the mouse until it is painted.
    protected void limpa() {
        hits = new ArrayList<>();
        luzes.clear();
        em = "";
    }

    protected boolean aciona(boolean direito) {
        Area r = area(em);
        Runnable f = r == null ? null : direito ? r.dir : r.faz;
        if (f == null) {
            return false;
        }
        f.run();
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        olha();
        return aciona(botao == 1);
    }

    protected boolean teclaDeAcao(int k) {
        return k == GLFW.GLFW_KEY_ENTER || k == GLFW.GLFW_KEY_KP_ENTER || k == GLFW.GLFW_KEY_SPACE;
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (k >= GLFW.GLFW_KEY_RIGHT && k <= GLFW.GLFW_KEY_UP) {
            seta(k == GLFW.GLFW_KEY_RIGHT ? 1 : k == GLFW.GLFW_KEY_LEFT ? -1 : 0, k == GLFW.GLFW_KEY_DOWN ? 1 : k == GLFW.GLFW_KEY_UP ? -1 : 0);
            return true;
        }
        if (teclaDeAcao(k)) {
            if (!segurada) {
                segurada = true;
                aciona(false);
            }
            return true;
        }
        if (k == GLFW.GLFW_KEY_TAB) {
            return true;
        }
        return super.keyPressed(k, scan, mods);
    }

    // the key that acts is down (the system repeats it)
    private boolean segurada;

    @Override
    public boolean keyReleased(int k, int scan, int mods) {
        if (teclaDeAcao(k)) {
            segurada = false;
        }
        return super.keyReleased(k, scan, mods);
    }

    // To the nearest area that way.
    private void seta(int dx, int dy) {
        if (preso()) {
            return;
        }
        mouse = false;
        Area de = area(em);
        if (de == null) {
            em = hits.isEmpty() ? "" : hits.get(0).id;
            return;
        }
        float cx = de.X + de.W / 2, cy = de.Y + de.H / 2, md = 1e9f;
        Area m = null;
        for (Area r : hits) {
            float x = r.X + r.W / 2 - cx, y = r.Y + r.H / 2 - cy, f = x * dx + y * dy, l = Math.abs(x * dy) + Math.abs(y * dx), d = f + l * 2.2f;
            if (r != de && f > 2 && d < md) {
                md = d;
                m = r;
            }
        }
        if (m != null) {
            em = m.id;
            a.toca("passa", -14);
        }
    }

    // ---------------------------------------------------------------- pieces

    // Text broken in lines of w units; answers how high it was. al as in Pincel.texto.
    protected float linhas(String s, float x, float y, float w, int c, float k, int al, float passo, float alfa) {
        List<String> l = p.quebra(s, w, k, false);
        for (int i = 0; i < l.size(); i++) {
            a.esc(l.get(i), x, y + i * passo, c, k, al, alfa, false, -1);
        }
        return l.size() * passo;
    }

    protected float linhas(String s, float x, float y, float w, int c) {
        return linhas(s, x, y, w, c, 3, -1, 11, 1);
    }

    // The biggest size from k down to 3 in which it fits.
    protected float cabe(String s, float w, float k, boolean n) {
        while (k > 3 && p.larg(s, k, n) > w) {
            k--;
        }
        return k;
    }

    // Words on a slanted plate; answers how wide it was.
    protected float etiqueta(String s, float x, float y, float h, int c, int fundo) {
        float w = p.larg(s) + 14 + h * .3f;
        a.placa(x, y, w - h * .3f, h, fundo);
        a.esc(s, x + h * .3f + 5, y + h / 2 - 3.6f, c);
        return w;
    }

    // The torn strip of ink from y0 to the bottom of the window.
    protected void faixa(int[] r, float y0) {
        for (int x = a.x0 & ~1; x < a.x1; x += 2) {
            float y = y0 + dente(x, 5) * 1.2f;
            p.caixa(r[5], x, y - 3, 2, 3);
            p.caixa(TINTA, x, y, 2, a.y1 - y);
        }
    }

    protected float tecla(String k, float x, float y, int fundo, int c) {
        float w = Math.max(11, p.larg(k) + 7);
        p.caixa(TINTA, x - 1, y - 1, w + 2, 13);
        p.caixa(fundo, x, y, w, 11);
        a.esc(k, x + w / 2 + .2f, y + 2, c, 3, 0, 1, false, -1);
        return w;
    }

    protected float tecla(String k, float x, float y, int fundo) {
        return tecla(k, x, y, fundo, TINTA);
    }

    // A soft light, r units round (x, y).
    protected void luz(float x, float y, float r, int c, float f) {
        if (f <= .01f) {
            return;
        }
        if (brilho == null) {
            p.solta();
            Tela t = new Tela("luz", 64, 64);
            for (int j = 0; j < 64; j++) {
                for (int i = 0; i < 64; i++) {
                    float d = Mth.sqrt((i - 31.5f) * (i - 31.5f) + (j - 31.5f) * (j - 31.5f)) / 32;
                    t.p(i, j, 0xFFFFFF, Math.round(255 * Math.max(0, 1 - d)));
                }
            }
            t.sobe();
            brilho = t.id;
        }
        p.imagem(brilho, x - r, y - r, r * 2, r * 2, 0, 0, 1, 1, c, f);
    }

    // The game's hearts: full of them, side by side.
    protected void coracoes(int n, float x, float y, float t) {
        for (int i = 0; i < n; i++) {
            p.imagem(CORACAO[0], x + i * (t + 1), y, t, t, 1);
            p.imagem(CORACAO[1], x + i * (t + 1), y, t, t, 1);
        }
    }

    private static final ResourceLocation[] CORACAO = {ResourceLocation.withDefaultNamespace("textures/gui/sprites/hud/heart/container.png"),
            ResourceLocation.withDefaultNamespace("textures/gui/sprites/hud/heart/full.png")};

    // A gray picture of the mod in seven shades, one for each of its grays (0 to 4), painted with a ramp.
    protected Tela gravura(String nome, int[] r) {
        p.solta();
        try (var in = Minecraft.getInstance().getResourceManager().open(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/" + nome + ".png"));
                NativeImage im = NativeImage.read(in)) {
            Tela t = new Tela("gravura", im.getWidth(), im.getHeight());
            for (int y = 0; y < im.getHeight(); y++) {
                for (int x = 0; x < im.getWidth(); x++) {
                    t.p(x, y, r[Mth.clamp(Math.round((im.getPixelRGBA(x, y) & 0xFF) / 60f), 0, 6)], 255);
                }
            }
            t.sobe();
            return t;
        } catch (java.io.IOException e) {
            BattlegroundsMod.LOGGER.error(nome, e);
            Tela t = new Tela("gravura", 1, 1);
            t.p(0, 0, r[2], 255);
            t.sobe();
            return t;
        }
    }

    // A message in the middle of the top for a moment.
    private String aviso = "";
    private float avisoAte = -1;

    protected void avisa(String s) {
        aviso = s;
        avisoAte = te + 1700;
    }

    protected void aviso(int cor) {
        float f = avisoAte - te;
        if (f <= 0) {
            return;
        }
        float al = X1Arte.lim(f / 300), w = p.larg(aviso, 4, false) + 30;
        p.caixa(TINTA, GW / 2f - w / 2, 52, w, 18, al);
        p.caixa(cor, GW / 2f - w / 2, 69, w, 2, al);
        a.esc(aviso, GW / 2f, 56, PAPEL, 4, 0, al, false, -1);
    }
}
