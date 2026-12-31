// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.starkinhon.battlegroundsmod.client.GuiDraw;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// The brush of the Livro das Almas (PowerSelectScreen, Stark 2026-12-27): the web preview's canvas calls on the GPU. One
// unit is one pixel of the preview's 640 x 360 page, S real pixels each. Boxes go into one buffer and are sent together
// (a GuiGraphics.fill per pixel is one draw call each, which cost the old book half the FPS), and whole pages can be drawn
// into a texture (Alvo), which is what a turning sheet shows.
public final class Pincel {
    public static final int BRANCO = 0xFFFFFF, TINTA = 0x140E0C, PAPEL = 0xFFFAF0;
    private static final ResourceLocation ASCII = ResourceLocation.withDefaultNamespace("textures/font/ascii.png");

    public int S = 3;
    public PoseStack ps;
    private Font font;
    private MultiBufferSource.BufferSource letras;
    private final ByteBufferBuilder memoria = new ByteBufferBuilder(1 << 18);
    private BufferBuilder caixas;
    private boolean escrito;
    // the target being painted: its height and its real pixels per unit of the pose
    private int altura;
    private double real;
    private RenderTarget atual;

    // A picture painted on the GPU, w x h units.
    public static final class Alvo {
        public final int w, h;
        private final TextureTarget t;

        public Alvo(int w, int h, int s) {
            this(w, h, s, false);
        }

        public Alvo(int w, int h, int s, boolean fundo) {
            this.w = w;
            this.h = h;
            t = new TextureTarget(w * s, h * s, fundo, Minecraft.ON_OSX);
            t.setFilterMode(org.lwjgl.opengl.GL11.GL_NEAREST);
            t.setClearColor(0, 0, 0, 0);
        }

        public void apaga() {
            t.destroyBuffers();
        }
    }

    // In the middle of a frame a target is made and freed only through here: both leave Minecraft's own one unbound, and what
    // was waiting to be drawn would be lost.
    public Alvo novo(int w, int h) {
        solta();
        Alvo o = new Alvo(w, h, S);
        volta();
        return o;
    }

    // The same with depth, for what the game itself draws (copia).
    public Alvo fundo(int w, int h) {
        solta();
        Alvo o = new Alvo(w, h, S, true);
        volta();
        return o;
    }

    public void apaga(Alvo... os) {
        solta();
        for (Alvo o : os) {
            o.apaga();
        }
        volta();
    }

    // Back to what is being painted: the game's own target, outside of a page.
    public void volta() {
        (atual == null ? Minecraft.getInstance().getMainRenderTarget() : atual).bindWrite(true);
    }

    // The page of a window that is not the real one (Janela), shared by all: it lasts one page.
    private static TextureTarget folha;
    private boolean encolhe;

    public void comeca(GuiGraphics g, int s) {
        comeca(g, Janela.inteira(s));
    }

    public void comeca(GuiGraphics g, Janela j) {
        Minecraft mc = Minecraft.getInstance();
        g.flush();
        S = j.S();
        ps = g.pose();
        font = mc.font;
        letras = g.bufferSource();
        altura = j.h();
        real = j.S() / j.k();
        atual = mc.getMainRenderTarget();
        encolhe = j.w() != mc.getWindow().getWidth() || j.h() != mc.getWindow().getHeight();
        if (encolhe) {
            if (folha == null) {
                folha = new TextureTarget(j.w(), j.h(), true, Minecraft.ON_OSX);
            } else if (folha.width != j.w() || folha.height != j.h()) {
                folha.resize(j.w(), j.h(), Minecraft.ON_OSX);
            }
            folha.setFilterMode(org.lwjgl.opengl.GL11.GL_LINEAR);
            folha.setClearColor(0, 0, 0, 0);
            folha.clear(Minecraft.ON_OSX);
            atual = folha;
            folha.bindWrite(true);
        }
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
    }

    public void termina() {
        solta();
        if (encolhe) {
            encolhe = false;
            Minecraft mc = Minecraft.getInstance();
            mc.getMainRenderTarget().bindWrite(true);
            RenderSystem.setShaderTexture(0, folha.getColorTextureId());
            float z = ps.last().pose().m32(), w = (float) (mc.getWindow().getWidth() / mc.getWindow().getGuiScale()), h = (float) (mc.getWindow().getHeight() / mc.getWindow().getGuiScale());
            ps.pushPose();
            ps.setIdentity();
            ps.translate(0, 0, z);
            quadros(quadrado(0, 0, w, h, 0, 1, 1, 0, -1), true);
            ps.popPose();
        }
        atual = null;
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
    }

    public void fecha() {
        memoria.close();
    }

    // ---------------------------------------------------------------- boxes

    private static void mistura() {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
    }

    // Sends what is waiting, in the order it was painted.
    public void solta() {
        if (escrito) {
            letras.endBatch();
            escrito = false;
        }
        if (caixas != null) {
            MeshData m = caixas.build();
            caixas = null;
            if (m != null) {
                mistura();
                RenderSystem.setShader(GameRenderer::getPositionColorShader);
                RenderSystem.setShaderColor(1, 1, 1, 1);
                BufferUploader.drawWithShader(m);
            }
        }
    }

    private BufferBuilder pontos() {
        if (escrito) {
            letras.endBatch();
            escrito = false;
        }
        if (caixas == null) {
            caixas = new BufferBuilder(memoria, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        }
        return caixas;
    }

    private static int argb(int rgb, float a) {
        return Math.round(Mth.clamp(a, 0, 1) * 255) << 24 | rgb & 0xFFFFFF;
    }

    // A box exactly where asked (sheets in the air, tabs sliding).
    public void solto(int rgb, float x, float y, float w, float h, float a) {
        if (a <= 0.003f || w == 0 || h == 0) {
            return;
        }
        if (molde != null) {
            marca(x, y, x, y + h, x + w, y + h);
            marca(x, y, x + w, y + h, x + w, y);
            return;
        }
        BufferBuilder b = pontos();
        Matrix4f m = ps.last().pose();
        int c = argb(rgb, a);
        b.addVertex(m, x, y, 0).setColor(c);
        b.addVertex(m, x, y + h, 0).setColor(c);
        b.addVertex(m, x + w, y + h, 0).setColor(c);
        b.addVertex(m, x + w, y, 0).setColor(c);
    }

    // A box on the pixel grid.
    public void caixa(int rgb, float x, float y, float w, float h, float a) {
        int ww = Math.round(w), hh = Math.round(h);
        if (ww > 0 && hh > 0) {
            solto(rgb, Math.round(x), Math.round(y), ww, hh, a);
        }
    }

    public void caixa(int rgb, float x, float y, float w, float h) {
        caixa(rgb, x, y, w, h, 1);
    }

    // ---- the shape of what is painted, without painting it
    private boolean[] molde;
    private int moldeW, moldeH;

    // Which cells of a w x h grid (one unit each) this would cover: for the fire born on a figure. No pose, no letters.
    public boolean[] molde(int w, int h, Runnable r) {
        boolean[] m = new boolean[w * h];
        molde = m;
        moldeW = w;
        moldeH = h;
        try {
            r.run();
        } finally {
            molde = null;
        }
        return m;
    }

    private void marca(float ax, float ay, float bx, float by, float cx, float cy) {
        float det = (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
        if (Math.abs(det) < 1e-4f) {
            return;
        }
        int x0 = Math.max(0, (int) Math.min(ax, Math.min(bx, cx))), x1 = Math.min(moldeW - 1, (int) Math.max(ax, Math.max(bx, cx)));
        int y0 = Math.max(0, (int) Math.min(ay, Math.min(by, cy))), y1 = Math.min(moldeH - 1, (int) Math.max(ay, Math.max(by, cy)));
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                float dx = x + .5f - ax, dy = y + .5f - ay;
                float s = (dx * (cy - ay) - dy * (cx - ax)) / det, t = ((bx - ax) * dy - (by - ay) * dx) / det;
                if (s >= -.01f && t >= -.01f && s + t <= 1.01f) {
                    molde[y * moldeW + x] = true;
                }
            }
        }
    }

    // Four corners, a color each: gradients.
    public void quatro(float[] xy, int c1, int c2, int c3, int c4) {
        if (molde != null) {
            marca(xy[0], xy[1], xy[2], xy[3], xy[4], xy[5]);
            marca(xy[0], xy[1], xy[4], xy[5], xy[6], xy[7]);
            return;
        }
        BufferBuilder b = pontos();
        Matrix4f m = ps.last().pose();
        int[] c = {c1, c2, c3, c4};
        for (int i = 0; i < 4; i++) {
            b.addVertex(m, xy[i * 2], xy[i * 2 + 1], 0).setColor(c[i]);
        }
    }

    public static int cor(int rgb, float a) {
        return argb(rgb, a);
    }

    public static int mist(int a, int b, float t) {
        return GuiDraw.mix(a, b, Mth.clamp(t, 0, 1));
    }

    // ---------------------------------------------------------------- pictures

    public record Ponta(float x, float y, float u, float v, int argb) {
    }

    private void quadros(List<Ponta> p, boolean pronta) {
        solta();
        mistura();
        if (pronta) {
            // colors already multiplied by their alpha (what an Alvo holds)
            RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
        }
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        BufferBuilder b = new BufferBuilder(memoria, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        Matrix4f m = ps.last().pose();
        for (Ponta q : p) {
            b.addVertex(m, q.x, q.y, 0).setUv(q.u, q.v).setColor(q.argb);
        }
        MeshData mesh = b.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
    }

    public void imagens(ResourceLocation t, List<Ponta> p) {
        if (p.isEmpty()) {
            return;
        }
        if (molde != null) {
            for (int i = 0; i + 3 < p.size(); i += 4) {
                Ponta a = p.get(i), b = p.get(i + 1), c = p.get(i + 2), d = p.get(i + 3);
                marca(a.x, a.y, b.x, b.y, c.x, c.y);
                marca(a.x, a.y, c.x, c.y, d.x, d.y);
            }
            return;
        }
        solta();
        RenderSystem.setShaderTexture(0, t);
        quadros(p, false);
    }

    private static List<Ponta> quadrado(float x, float y, float w, float h, float u0, float v0, float u1, float v1, int c) {
        return List.of(new Ponta(x, y, u0, v0, c), new Ponta(x, y + h, u0, v1, c), new Ponta(x + w, y + h, u1, v1, c), new Ponta(x + w, y, u1, v0, c));
    }

    public void imagem(ResourceLocation t, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int rgb, float a) {
        if (a > 0.003f) {
            imagens(t, quadrado(x, y, w, h, u0, v0, u1, v1, argb(rgb, a)));
        }
    }

    public void imagem(ResourceLocation t, float x, float y, float w, float h, float a) {
        imagem(t, x, y, w, h, 0, 0, 1, 1, BRANCO, a);
    }

    // Pieces of a picture whose colors are already multiplied by their alpha (livro/Ilhas); the points' colors come from clara().
    public void feitas(ResourceLocation t, List<Ponta> p) {
        if (p.isEmpty()) {
            return;
        }
        solta();
        RenderSystem.setShaderTexture(0, t);
        quadros(p, true);
    }

    public void feita(ResourceLocation t, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int rgb, float a) {
        if (a > 0.003f) {
            feitas(t, quadrado(x, y, w, h, u0, v0, u1, v1, clara(rgb, a)));
        }
    }

    public static int clara(int rgb, float a) {
        a = Mth.clamp(a, 0, 1);
        return argb(mist(0, rgb, a), a);
    }

    // The part (sx, sy, sw, sh) of a painted target, in its own units, at (x, y, w, h). rgb and a multiply it.
    public void alvo(Alvo o, float sx, float sy, float sw, float sh, float x, float y, float w, float h, int rgb, float a) {
        solta();
        RenderSystem.setShaderTexture(0, o.t.getColorTextureId());
        int c = argb(mist(0, rgb, a), a);
        quadros(quadrado(x, y, w, h, sx / o.w, 1 - sy / o.h, (sx + sw) / o.w, 1 - (sy + sh) / o.h, c), true);
    }

    // Pieces of a painted target; u and v from 0 to 1, v down.
    public void pedacos(Alvo o, List<Ponta> p) {
        if (p.isEmpty()) {
            return;
        }
        solta();
        RenderSystem.setShaderTexture(0, o.t.getColorTextureId());
        quadros(p.stream().map(q -> new Ponta(q.x, q.y, q.u, 1 - q.v, q.argb)).toList(), true);
    }

    // Paints on a target instead of the screen, from (0, 0) in units, cleared first.
    public void pinta(Alvo o, Runnable r) {
        solta();
        Matrix4f proj = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting ordem = RenderSystem.getVertexSorting();
        PoseStack antes = ps;
        int alt = altura;
        double re = real;
        RenderTarget alvo = atual;
        int[] fora = corte;
        corte = null;
        RenderSystem.disableScissor();
        var mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, o.w, o.h, 0, -1000, 1000), VertexSorting.ORTHOGRAPHIC_Z);
        o.t.clear(Minecraft.ON_OSX);
        o.t.bindWrite(true);
        ps = new PoseStack();
        altura = o.t.height;
        real = S;
        atual = o.t;
        try {
            r.run();
            solta();
        } finally {
            ps = antes;
            altura = alt;
            real = re;
            atual = alvo;
            alvo.bindWrite(true);
            mv.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(proj, ordem);
            corte = fora;
            if (fora != null) {
                RenderSystem.enableScissor(fora[0], fora[1], fora[2], fora[3]);
            }
        }
    }

    // What the game itself draws (its figures, with armor and all) on a target as big as the window, everything at the same
    // place it would have on the screen.
    public void copia(Alvo o, Runnable r) {
        solta();
        o.t.clear(Minecraft.ON_OSX);
        o.t.bindWrite(true);
        RenderSystem.viewport(0, o.t.height - atual.height, atual.width, atual.height);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        try {
            r.run();
        } finally {
            atual.bindWrite(true);
        }
    }

    // Turns what the current target holds into one flat color, keeping its shape.
    public void chapa(int rgb, float w, float h) {
        solta();
        solto(rgb, 0, 0, w, h, 1);
        MeshData m = caixas.build();
        caixas = null;
        mistura();
        RenderSystem.blendFuncSeparate(SourceFactor.DST_ALPHA, DestFactor.ZERO, SourceFactor.ZERO, DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.drawWithShader(m);
        RenderSystem.defaultBlendFunc();
    }

    // Keeps of the current target only what is under the picture's opaque pixels.
    public void recorta(ResourceLocation t, float w, float h) {
        solta();
        RenderSystem.setShaderTexture(0, t);
        mistura();
        RenderSystem.blendFunc(SourceFactor.ZERO, DestFactor.SRC_ALPHA);
        // the shader skips pixels with alpha 0, so the picture marks what goes away with alpha 1 of 255
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        BufferBuilder b = new BufferBuilder(memoria, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        Matrix4f m = ps.last().pose();
        b.addVertex(m, 0, 0, 0).setUv(0, 0);
        b.addVertex(m, 0, h, 0).setUv(0, 1);
        b.addVertex(m, w, h, 0).setUv(1, 1);
        b.addVertex(m, w, 0, 0).setUv(1, 0);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.defaultBlendFunc();
    }

    // the box in use, set again after painting on a target in the middle of it
    private int[] corte;

    // Only inside this box (units of the current pose, no rotation). Always pair with livre().
    public void corta(float x0, float y0, float x1, float y1) {
        solta();
        Matrix4f m = ps.last().pose();
        Vector3f a = m.transformPosition(new Vector3f(x0, y0, 0)), b = m.transformPosition(new Vector3f(x1, y1, 0));
        int rx = (int) Math.round(a.x * real), ry = (int) Math.round(a.y * real), rx1 = (int) Math.round(b.x * real), ry1 = (int) Math.round(b.y * real);
        corte = new int[] {Math.max(0, rx), Math.max(0, altura - ry1), Math.max(0, rx1 - Math.max(0, rx)), Math.max(0, ry1 - ry)};
        RenderSystem.enableScissor(corte[0], corte[1], corte[2], corte[3]);
    }

    public void livre() {
        solta();
        corte = null;
        RenderSystem.disableScissor();
    }

    // ---------------------------------------------------------------- letters

    // The Minecraft font. k is the size in thirds of a unit (3 = one unit per font pixel), kept on whole real pixels.
    public float passo(float k) {
        return Math.max(1, Math.round(k * S / 3f)) / (float) S;
    }

    // In bold the inside of M and W closes up: their legs take 2 pixels and the gaps stay open (Stark 2026-12-27, the
    // approved title of the preview).
    private static final int[][] PERNA = {{0, 2}, {2, 1}, {3, 2}, {5, 1}, {6, 2}};

    private static boolean gorda(char c) {
        return c == 'm' || c == 'M' || c == 'w' || c == 'W';
    }

    private static Component letra(String s, boolean n) {
        return n ? Component.literal(s).withStyle(Style.EMPTY.withBold(true)) : Component.literal(s);
    }

    public float larg(String s, float k, boolean n) {
        if (s.isEmpty()) {
            return 0;
        }
        int w = Minecraft.getInstance().font.width(letra(s, n));
        if (n) {
            for (int i = 0; i < s.length(); i++) {
                w += gorda(s.charAt(i)) ? 2 : 0;
            }
        }
        return w * passo(k);
    }

    public float larg(String s) {
        return larg(s, 3, false);
    }

    // y is the top of the capitals; al -1 left, 0 center, 1 right.
    public void texto(String s, float x, float y, int rgb, float k, int al, float a, boolean n) {
        if (s.isEmpty() || a < 0.03f) {
            return;
        }
        float e = passo(k), w = larg(s, k, n);
        float x0 = Math.round((al == 0 ? x - w / 2 : al > 0 ? x - w : x) * S) / (float) S, y0 = Math.round(y * S) / (float) S;
        ps.pushPose();
        ps.translate(x0, y0, 0);
        ps.scale(e, e, 1);
        int c = argb(rgb, a);
        if (!n) {
            escreve(s, 0, false, c);
        } else {
            int i = 0;
            float px = 0;
            while (i < s.length()) {
                if (gorda(s.charAt(i))) {
                    perna(s.charAt(i), px, c);
                    px += font.width(letra(s.substring(i, i + 1), true)) + 2;
                    i++;
                    continue;
                }
                int j = i;
                while (j < s.length() && !gorda(s.charAt(j))) {
                    j++;
                }
                String t = s.substring(i, j);
                escreve(t, px, true, c);
                px += font.width(letra(t, true));
                i = j;
            }
        }
        ps.popPose();
    }

    // Letters of a ttf font of the mod (made 11 pixels tall) in px units, y = the line they stand on; answers how wide they are.
    public float mao(ResourceLocation fonte, String s, float x, float y, float px, int rgb, float a) {
        Component c = Component.literal(s).withStyle(Style.EMPTY.withFont(fonte));
        float e = px / 11;
        if (!s.isEmpty() && a >= .03f) {
            ps.pushPose();
            ps.translate(x, y - 7 * e, 0);
            ps.scale(e, e, 1);
            escreve(c, 0, argb(rgb, a));
            ps.popPose();
        }
        return Minecraft.getInstance().font.width(c) * e;
    }

    private void escreve(String s, float x, boolean n, int c) {
        escreve(letra(s, n), x, c);
    }

    private void escreve(Component s, float x, int c) {
        if (caixas != null) {
            solta();
        }
        font.drawInBatch(s, x, 0, c, false, ps.last().pose(), letras, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        escrito = true;
    }

    private void perna(char ch, float x, int c) {
        float u = (ch & 15) * 8, v = (ch >> 4) * 8;
        List<Ponta> p = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            float X = x + PERNA[i][0], w = PERNA[i][1];
            p.addAll(quadrado(X, 0, w, 8, (u + i) / 128, v / 128, (u + i + 1) / 128, (v + 8) / 128, c));
        }
        imagens(ASCII, p);
    }

    public void texto(String s, float x, float y, int rgb) {
        texto(s, x, y, rgb, 3, -1, 1, false);
    }

    // A big title: bold, two tones, a thick pixel outline and a dark foot. (x, y) = left and top of the capitals.
    public void titulo(String s, float x, float y, float k, int cor, int luz, int fora, int borda, float a) {
        float e = passo(k);
        if (borda >= 0) {
            for (int j = -2; j <= 2; j++) {
                for (int i = -2; i <= 2; i++) {
                    if (Math.abs(i) + Math.abs(j) < 4) {
                        texto(s, x + i * e, y + j * e, borda, k, -1, a, true);
                    }
                }
            }
        }
        for (int j = -1; j <= 2; j++) {
            for (int i = -1; i <= 1; i++) {
                texto(s, x + i * e, y + j * e, fora, k, -1, a, true);
            }
        }
        texto(s, x, y, cor, k, -1, a, true);
        corta(x - e, y - 4 * e, x + larg(s, k, true) + e, y + 4 * e);
        texto(s, x, y, luz, k, -1, a, true);
        livre();
    }

    public List<String> quebra(String s, float w, float k, boolean n) {
        List<String> out = new ArrayList<>();
        String l = "";
        for (String p : s.split(" ")) {
            String t = l.isEmpty() ? p : l + " " + p;
            if (!l.isEmpty() && larg(t, k, n) > w) {
                out.add(l);
                l = p;
            } else {
                l = t;
            }
        }
        if (!l.isEmpty()) {
            out.add(l);
        }
        return out;
    }

    // Lines with only the sentences that fit whole; when not even the first one does, it is cut with "...".
    public List<String> cabe(String s, float w, int max) {
        if (max <= 0) {
            return List.of();
        }
        String t = "";
        java.util.regex.Matcher m = FRASE.matcher(s);
        while (m.find()) {
            if (m.group().isEmpty() || quebra(t + m.group(), w, 3, false).size() > max) {
                break;
            }
            t += m.group();
        }
        if (!t.isBlank()) {
            return quebra(t.trim(), w, 3, false);
        }
        List<String> l = new ArrayList<>(quebra(s, w, 3, false));
        if (l.size() > max) {
            l = new ArrayList<>(l.subList(0, max));
            l.set(max - 1, l.get(max - 1).replaceAll("[ ,:;]*\\S*$", "") + "...");
        }
        return l;
    }

    private static final java.util.regex.Pattern FRASE = java.util.regex.Pattern.compile(".+?(?:[.!?]+(?=\\s|$)|$)");

    // One line, cut with "..." when it does not fit.
    public String cabeLinha(String s, float w, float k, boolean n) {
        if (larg(s, k, n) <= w) {
            return s;
        }
        String t = s;
        while (t.length() > 1 && larg(t + "...", k, n) > w) {
            t = t.substring(0, t.length() - 1);
        }
        return t.trim() + "...";
    }
}
