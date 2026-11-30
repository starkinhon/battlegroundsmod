// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client.anim;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

import com.starkinhon.battlegroundsmod.client.SkillAnimations;
import com.starkinhon.soulsdev.client.CameraDev;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

// A tela do editor de animação (ver AnimEditor). O mundo continua desenhado atrás: o boneco é o próprio jogador.
//   botão esquerdo: gizmo (girar/mover) ou escolher parte clicando nela; direito arrastando: gira a câmera;
//   rodinha: zoom. Teclas: R girar, G mover, L eixo local/boneco, Espaço play, setas 1 tick (Shift: 5), K chave,
//   Delete apaga chave, Ctrl+Z desfaz, Ctrl+C/V pose, Ctrl+S salva, U usa a skill, Esc fecha.
final class AnimEditorScreen extends Screen {
    private record Botao(int x, int y, int w, int h, String texto, Runnable acao, BooleanSupplier ligado) {
        boolean dentro(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private static final int PAINEL = 0xC8101218;
    private static final int LINHA = 0xFF343945;
    private static final int TEXTO = 0xFFD9DDE6;
    private static final int APAGADO = 0xFF8A91A1;
    private static final int DESTAQUE = 0xFF6C8CFF;
    private static final int[] COR_PARTE = {0xFFC4A07A, 0xFF345CC4, 0xFFC83438, 0xFFDE8E28, 0xFF801A22, 0xFFB6701E};
    private static final float[] VELOCIDADES = {1, 0.5f, 0.25f, 0.1f};

    private final List<Botao> botoes = new ArrayList<>();
    private long ultimoQuadro = System.currentTimeMillis();
    private static float[][][] pose; // [parte][rot/pos] copiado

    // arraste
    private int arrasto; // 0 nada, 1 gizmo, 2 timeline (tempo), 3 timeline (chave), 4 câmera
    private double mx0, my0;
    private float ang0;
    private float[] tela0;
    private Matrix3f r0;
    private float[] rot0, pos0;
    private int chaveParte, chaveTick;

    // timeline
    private int tlX0, tlX1, tlY0;
    private static final int TL_TOPO = 9, TL_LINHA = 9;

    AnimEditorScreen() {
        super(Component.literal("Editor de animação"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // sem escurecer nem borrar: o mundo e o boneco ficam à vista
    }

    @Override
    public void onClose() {
        AnimEditor.fechou();
        super.onClose();
    }

    @Override
    public void removed() {
        AnimEditor.fechou();
        super.removed();
    }

    // ------------------------------------------------------------------ desenho

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        AnimDoc doc = AnimEditor.doc;
        if (player == null || doc == null) {
            onClose();
            return;
        }
        long agora = System.currentTimeMillis();
        float dt = Math.min(0.1f, (agora - ultimoQuadro) / 1000f);
        ultimoQuadro = agora;
        if (AnimEditor.tocando) {
            AnimEditor.tempo += dt * 20 * AnimEditor.velocidade;
            if (AnimEditor.tempo > doc.ticks()) {
                AnimEditor.tempo = 0;
            }
        }
        SkillAnimations.preview(player.getId(), AnimEditor.pronta(), AnimEditor.segundos());
        CameraDev.orbita(AnimEditor.camYaw, AnimEditor.camPitch, AnimEditor.camDist);
        if (arrasto != 1) {
            AnimEditor.emCima = AnimEditor.temMatriz && !AnimEditor.tocando ? eixoNoMouse(mouseX, mouseY) : -1;
        }

        botoes.clear();
        int w = width, h = height;
        // topo
        g.fill(0, 0, w, 14, PAINEL);
        String titulo = "Editor de animação: " + AnimEditor.skill + "   t" + Math.round(AnimEditor.tempo) + " / " + doc.ticks()
                + "   (" + String.format("%.2f", AnimEditor.segundos()) + " s)";
        g.drawString(font, titulo, 4, 3, TEXTO, false);
        int bx = w - 4;
        bx = botaoDireita(bx, 2, "Fechar (Esc)", this::onClose, null);
        bx = botaoDireita(bx, 2, AnimEditor.eixoLocal ? "Eixo: da parte (L)" : "Eixo: do boneco (L)", () -> AnimEditor.eixoLocal = !AnimEditor.eixoLocal,
                null);
        bx = botaoDireita(bx, 2, "Mover (G)", () -> AnimEditor.modoMover = true, () -> AnimEditor.modoMover);
        botaoDireita(bx, 2, "Girar (R)", () -> AnimEditor.modoMover = false, () -> !AnimEditor.modoMover);

        // partes (esquerda)
        g.fill(0, 16, 78, 16 + 6 * 13 + 4, PAINEL);
        for (int b = 0; b < AnimDoc.BONES.length; b++) {
            final int parte = b;
            int y = 18 + b * 13;
            botoes.add(new Botao(2, y, 74, 12, AnimDoc.PT[b], () -> AnimEditor.parte = parte, () -> AnimEditor.parte == parte));
            g.fill(6, y + 3, 11, y + 8, COR_PARTE[b]);
        }

        // valores (direita)
        int px = w - 128;
        g.fill(px, 16, w, 92, PAINEL);
        int b = AnimEditor.parte;
        float s = AnimEditor.segundos();
        float[] rv = doc.sample(b, 0, s), pv = doc.sample(b, 1, s);
        g.drawString(font, AnimDoc.PT[b], px + 4, 19, TEXTO, false);
        g.drawString(font, doc.hasKey(b, s) ? (doc.smoothAt(b, s) ? "chave aqui (suave)" : "chave aqui (linear)") : "sem chave: mexer cria",
                px + 4, 30, doc.hasKey(b, s) ? 0xFFF2C14E : APAGADO, false);
        g.drawString(font, String.format("rot %.1f %.1f %.1f", rv[0], rv[1], rv[2]), px + 4, 42, 0xFFF2C14E, false);
        g.drawString(font, String.format("pos %.2f %.2f %.2f", pv[0], pv[1], pv[2]), px + 4, 53, 0xFF4FC3D9, false);
        g.drawString(font, "(números do Blockbench)", px + 4, 64, APAGADO, false);
        g.drawString(font, "dir. arrasta: câmera", px + 4, 77, APAGADO, false);

        // barra de botões + timeline (embaixo)
        int tlAltura = TL_TOPO + 6 * TL_LINHA + 3;
        tlY0 = h - tlAltura;
        int barra = tlY0 - 30;
        g.fill(0, barra - 2, w, h, PAINEL);
        int x = 4, y = barra;
        List<Object[]> lista = List.of(
                new Object[] {"|<", (Runnable) () -> irPara(0)},
                new Object[] {"<", (Runnable) () -> irPara(Math.round(AnimEditor.tempo) - 1)},
                new Object[] {AnimEditor.tocando ? "Pausa" : "Play", (Runnable) this::play},
                new Object[] {">", (Runnable) () -> irPara(Math.round(AnimEditor.tempo) + 1)},
                new Object[] {"x" + fmt(AnimEditor.velocidade), (Runnable) this::velocidade},
                new Object[] {"Chave (K)", (Runnable) this::chave},
                new Object[] {"Apagar (Del)", (Runnable) this::apagar},
                new Object[] {doc.smoothAt(b, s) ? "Suave" : "Linear", (Runnable) this::suave},
                new Object[] {"Copiar pose", (Runnable) this::copiar},
                new Object[] {"Colar pose", (Runnable) this::colar},
                new Object[] {"Desfazer", (Runnable) AnimEditor::desfazer},
                new Object[] {"Dur -", (Runnable) () -> duracao(-1)},
                new Object[] {"Dur +", (Runnable) () -> duracao(1)},
                new Object[] {"Nova do zero", (Runnable) this::novo},
                new Object[] {"Ver a do mod", (Runnable) this::original},
                new Object[] {"Salvar", (Runnable) AnimEditor::salvar},
                new Object[] {"Usar skill (U)", (Runnable) this::usar});
        for (Object[] o : lista) {
            String t = (String) o[0];
            int bw = font.width(t) + 8;
            if (x + bw > w - 4) {
                x = 4;
                y += 14;
            }
            botoes.add(new Botao(x, y, bw, 12, t, (Runnable) o[1], null));
            x += bw + 2;
        }

        desenharTimeline(g, mouseX, mouseY);

        for (Botao bt : botoes) {
            boolean on = bt.ligado() != null && bt.ligado().getAsBoolean();
            boolean hover = bt.dentro(mouseX, mouseY);
            g.fill(bt.x(), bt.y(), bt.x() + bt.w(), bt.y() + bt.h(), on ? DESTAQUE : hover ? 0xFF3A4050 : 0xFF262A33);
            g.renderOutline(bt.x(), bt.y(), bt.w(), bt.h(), on ? DESTAQUE : LINHA);
            int dx = bt.x() + 4;
            if (bt.x() == 2 && bt.w() == 74) {
                dx += 10; // espaço do quadradinho de cor das partes
            }
            g.drawString(font, bt.texto(), dx, bt.y() + 2, on ? 0xFF0B0E16 : TEXTO, false);
        }

        if (System.currentTimeMillis() < AnimEditor.avisoAte) {
            int tw = font.width(AnimEditor.aviso);
            g.fill(w / 2 - tw / 2 - 4, barra - 18, w / 2 + tw / 2 + 4, barra - 6, 0xE0101218);
            g.drawString(font, AnimEditor.aviso, w / 2 - tw / 2, barra - 16, 0xFF63D68A, false);
        }
    }

    private int botaoDireita(int direita, int y, String texto, Runnable acao, BooleanSupplier ligado) {
        int bw = font.width(texto) + 8;
        botoes.add(new Botao(direita - bw, y, bw, 11, texto, acao, ligado));
        return direita - bw - 2;
    }

    private static String fmt(float v) {
        return v == (int) v ? String.valueOf((int) v) : String.valueOf(v);
    }

    private void desenharTimeline(GuiGraphics g, int mouseX, int mouseY) {
        AnimDoc doc = AnimEditor.doc;
        int w = width;
        tlX0 = 64;
        tlX1 = w - 8;
        int n = doc.ticks();
        int passo = n > 120 ? 10 : n > 50 ? 5 : 2;
        int yTopo = tlY0;
        for (int k = 0; k <= n; k++) {
            int x = tickX(k);
            boolean forte = k % passo == 0;
            g.fill(x, yTopo + (forte ? 1 : 5), x + 1, height - 2, forte ? LINHA : 0x22FFFFFF);
            if (forte) {
                String t = String.valueOf(k);
                g.drawString(font, t, x - font.width(t) / 2, yTopo, APAGADO, false);
            }
        }
        if (doc.extra.has("soltar")) {
            int x = tickX(Math.round(doc.extra.get("soltar").getAsFloat() * 20));
            g.fill(x, yTopo + TL_TOPO, x + 1, height - 2, 0xFF63D68A);
        }
        for (int b = 0; b < AnimDoc.BONES.length; b++) {
            int y = yTopo + TL_TOPO + b * TL_LINHA;
            if (b == AnimEditor.parte) {
                g.fill(0, y, w, y + TL_LINHA, 0x226C8CFF);
            }
            g.fill(3, y + 2, 8, y + 7, COR_PARTE[b]);
            g.drawString(font, AnimDoc.PT[b], 11, y + 1, b == AnimEditor.parte ? TEXTO : APAGADO, false);
            for (Map.Entry<Integer, Integer> e : doc.keyTicks(b).entrySet()) {
                int x = tickX(e.getKey());
                int tipo = e.getValue();
                int cor = (tipo & 3) == 3 ? 0xFFFFFFFF : (tipo & 1) != 0 ? 0xFFF2C14E : (tipo & 2) != 0 ? 0xFF4FC3D9 : APAGADO;
                losango(g, x, y + TL_LINHA / 2, 3, cor);
            }
        }
        int x = tickX(AnimEditor.tempo);
        g.fill(x, yTopo, x + 1, height, DESTAQUE);
    }

    private static void losango(GuiGraphics g, int cx, int cy, int r, int cor) {
        for (int i = -r; i <= r; i++) {
            int meia = r - Math.abs(i);
            g.fill(cx - meia, cy + i, cx + meia + 1, cy + i + 1, cor);
        }
    }

    private int tickX(float tick) {
        return tlX0 + Math.round(tick / AnimEditor.doc.ticks() * (tlX1 - tlX0));
    }

    private int xTick(double x) {
        return Mth.clamp((int) Math.round((x - tlX0) / (tlX1 - tlX0) * AnimEditor.doc.ticks()), 0, AnimEditor.doc.ticks());
    }

    // ------------------------------------------------------------------ ações

    private void irPara(int tick) {
        AnimEditor.tocando = false;
        AnimEditor.tempo = Mth.clamp(tick, 0, AnimEditor.doc.ticks());
    }

    private void play() {
        AnimEditor.tocando = !AnimEditor.tocando;
        if (!AnimEditor.tocando) {
            AnimEditor.tempo = Math.round(AnimEditor.tempo);
        }
    }

    private void velocidade() {
        for (int i = 0; i < VELOCIDADES.length; i++) {
            if (VELOCIDADES[i] == AnimEditor.velocidade) {
                AnimEditor.velocidade = VELOCIDADES[(i + 1) % VELOCIDADES.length];
                return;
            }
        }
        AnimEditor.velocidade = 1;
    }

    private void pausar() {
        if (AnimEditor.tocando) {
            play();
        }
    }

    private void chave() {
        pausar();
        AnimDoc doc = AnimEditor.doc;
        int b = AnimEditor.parte;
        float s = AnimEditor.segundos();
        AnimEditor.antesDeMudar();
        doc.setKey(b, 0, s, doc.sample(b, 0, s));
        if (!doc.keys[b][1].isEmpty()) {
            doc.setKey(b, 1, s, doc.sample(b, 1, s));
        }
        AnimEditor.mudou();
    }

    private void apagar() {
        pausar();
        float s = AnimEditor.segundos();
        if (!AnimEditor.doc.hasKey(AnimEditor.parte, s)) {
            AnimEditor.avisar("sem chave neste tick");
            return;
        }
        AnimEditor.antesDeMudar();
        AnimEditor.doc.deleteKey(AnimEditor.parte, s);
        AnimEditor.mudou();
    }

    private void suave() {
        pausar();
        AnimEditor.antesDeMudar();
        Boolean r = AnimEditor.doc.toggleSmooth(AnimEditor.parte, AnimEditor.segundos());
        if (r == null) {
            AnimEditor.avisar("crie uma chave neste tick primeiro");
        }
        AnimEditor.mudou();
    }

    private void copiar() {
        float s = AnimEditor.segundos();
        pose = new float[AnimDoc.BONES.length][][];
        for (int b = 0; b < AnimDoc.BONES.length; b++) {
            pose[b] = new float[][] {AnimEditor.doc.sample(b, 0, s), AnimEditor.doc.keys[b][1].isEmpty() ? null : AnimEditor.doc.sample(b, 1, s)};
        }
        AnimEditor.avisar("pose do t" + Math.round(AnimEditor.tempo) + " copiada");
    }

    private void colar() {
        if (pose == null) {
            AnimEditor.avisar("copie uma pose antes");
            return;
        }
        pausar();
        AnimEditor.antesDeMudar();
        float s = AnimEditor.segundos();
        for (int b = 0; b < AnimDoc.BONES.length; b++) {
            AnimEditor.doc.setKey(b, 0, s, pose[b][0].clone());
            if (pose[b][1] != null) {
                AnimEditor.doc.setKey(b, 1, s, pose[b][1].clone());
            }
        }
        AnimEditor.mudou();
        AnimEditor.avisar("pose colada no t" + Math.round(AnimEditor.tempo));
    }

    private void duracao(int ticks) {
        AnimEditor.antesDeMudar();
        int novo = Math.max(1, AnimEditor.doc.ticks() + ticks * (hasShiftDown() ? 5 : 1));
        AnimEditor.doc.length = novo / 20f;
        AnimEditor.tempo = Math.min(AnimEditor.tempo, novo);
        AnimEditor.mudou();
    }

    private void novo() {
        AnimEditor.antesDeMudar();
        AnimEditor.doc = AnimDoc.blank(AnimEditor.original != null ? AnimEditor.original : AnimEditor.doc);
        AnimEditor.mudou();
        AnimEditor.avisar("animação nova (Desfazer volta)");
    }

    private void original() {
        if (AnimEditor.original == null) {
            AnimEditor.avisar("esta skill não tem animação no mod");
            return;
        }
        AnimEditor.antesDeMudar();
        AnimEditor.doc = AnimEditor.original.copy();
        AnimEditor.mudou();
        AnimEditor.avisar("carregada a animação do mod (Desfazer volta)");
    }

    private void usar() {
        AnimEditor.avisar(AnimEditor.usarSkill());
    }

    // ------------------------------------------------------------------ gizmo

    // Eixo do gizmo embaixo do mouse (até 6 px), ou -1.
    private int eixoNoMouse(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        float pt = mc.getTimer().getGameTimeDeltaPartialTick(false);
        Vector3f pv = AnimEditor.pivo(mc.player, pt);
        Vector3f[] e = AnimEditor.eixos(mc.player, pt);
        float r = AnimEditor.raioGizmo(pv);
        int melhor = -1;
        double perto = 6;
        for (int i = 0; i < 3; i++) {
            Vector3f[] pts = AnimEditor.modoMover
                    ? new Vector3f[] {new Vector3f(pv), new Vector3f(e[i]).mul(r * 1.48f).add(pv)}
                    : AnimEditor.anel(pv, e[i], r);
            float[] ant = null;
            for (Vector3f p : pts) {
                float[] sp = AnimEditor.tela(p);
                if (sp != null && ant != null) {
                    double d = distSeg(mx, my, ant, sp);
                    if (d < perto) {
                        perto = d;
                        melhor = i;
                    }
                }
                ant = sp;
            }
        }
        return melhor;
    }

    private static double distSeg(double px, double py, float[] a, float[] b) {
        double dx = b[0] - a[0], dy = b[1] - a[1];
        double l = dx * dx + dy * dy;
        double u = l < 1.0E-6 ? 0 : Mth.clamp(((px - a[0]) * dx + (py - a[1]) * dy) / l, 0, 1);
        double x = a[0] + u * dx - px, y = a[1] + u * dy - py;
        return Math.sqrt(x * x + y * y);
    }

    private void comecarGizmo(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        float pt = mc.getTimer().getGameTimeDeltaPartialTick(false);
        pausar();
        AnimEditor.antesDeMudar();
        AnimEditor.pegando = AnimEditor.emCima;
        int b = AnimEditor.parte;
        float s = AnimEditor.segundos();
        r0 = AnimEditor.rotacaoParte(b);
        rot0 = AnimEditor.doc.sample(b, 0, s);
        pos0 = AnimEditor.doc.sample(b, 1, s);
        tela0 = AnimEditor.tela(AnimEditor.pivo(mc.player, pt));
        mx0 = mx;
        my0 = my;
        ang0 = tela0 == null ? 0 : (float) Math.atan2(-(my - tela0[1]), mx - tela0[0]);
        arrasto = 1;
    }

    private void arrastarGizmo(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        float pt = mc.getTimer().getGameTimeDeltaPartialTick(false);
        int i = AnimEditor.pegando;
        if (i < 0 || tela0 == null) {
            return;
        }
        AnimDoc doc = AnimEditor.doc;
        int b = AnimEditor.parte;
        float s = AnimEditor.segundos();
        Vector3f eixoUnit = new Vector3f(i == 0 ? 1 : 0, i == 1 ? 1 : 0, i == 2 ? 1 : 0);
        if (!AnimEditor.modoMover) {
            // ângulo do mouse em volta do pivô na tela; o sinal depende do eixo apontar pra câmera ou não
            Vector3f pv = AnimEditor.pivo(mc.player, pt);
            Matrix3f c = AnimEditor.orientacao(mc.player, pt);
            Vector3f eixoMundo = AnimEditor.eixoLocal ? new Matrix3f(c).mul(r0).transform(new Vector3f(eixoUnit)) : c.transform(new Vector3f(eixoUnit));
            float sinal = eixoMundo.dot(pv) < 0 ? 1 : -1;
            float ang = (float) Math.atan2(-(my - tela0[1]), mx - tela0[0]);
            float theta = (ang - ang0) * sinal;
            if (hasShiftDown()) {
                theta = Math.round(theta / (15 * Mth.DEG_TO_RAD)) * (15 * Mth.DEG_TO_RAD);
            }
            Matrix3f giro = new Matrix3f().rotation(theta, eixoUnit);
            Matrix3f novo = AnimEditor.eixoLocal ? new Matrix3f(r0).mul(giro) : giro.mul(r0);
            Vector3f ang3 = new org.joml.Matrix4f().set(novo).getEulerAnglesZYX(new Vector3f());
            float[] f = {-ang3.x * Mth.RAD_TO_DEG, -ang3.y * Mth.RAD_TO_DEG, ang3.z * Mth.RAD_TO_DEG};
            // perto do valor de antes (nada de volta de 360 entre chaves)
            for (int k = 0; k < 3; k++) {
                while (f[k] - rot0[k] > 180) {
                    f[k] -= 360;
                }
                while (f[k] - rot0[k] < -180) {
                    f[k] += 360;
                }
            }
            doc.setKey(b, 0, s, f);
        } else {
            Vector3f pv = AnimEditor.pivo(mc.player, pt);
            Vector3f eixoMundo = AnimEditor.orientacao(mc.player, pt).transform(new Vector3f(eixoUnit));
            float l = 0.5f;
            float[] a = AnimEditor.tela(pv), c = AnimEditor.tela(new Vector3f(eixoMundo).mul(l).add(pv));
            if (a == null || c == null) {
                return;
            }
            double sx = c[0] - a[0], sy = c[1] - a[1];
            double l2 = sx * sx + sy * sy;
            if (l2 < 1) {
                return;
            }
            double blocos = ((mx - mx0) * sx + (my - my0) * sy) / l2 * l;
            float px = (float) (blocos * 16 / 0.9375);
            if (hasShiftDown()) {
                px = Math.round(px * 2) / 2f;
            }
            // posição no modelo anda px no eixo i; no arquivo x e y vão invertidos
            float[] f = pos0.clone();
            f[i] += i == 2 ? px : -px;
            doc.setKey(b, 1, s, f);
        }
        AnimEditor.mudou();
    }

    // ------------------------------------------------------------------ mouse e teclado

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            for (Botao bt : botoes) {
                if (bt.dentro(mx, my)) {
                    bt.acao().run();
                    return true;
                }
            }
            if (my >= tlY0) {
                int linha = (int) ((my - tlY0 - TL_TOPO) / TL_LINHA);
                if (mx < tlX0 - 4 && linha >= 0 && linha < AnimDoc.BONES.length) {
                    AnimEditor.parte = linha;
                    return true;
                }
                if (linha >= 0 && linha < AnimDoc.BONES.length) {
                    for (Integer tk : AnimEditor.doc.keyTicks(linha).keySet()) {
                        if (Math.abs(tickX(tk) - mx) <= 3) {
                            pausar();
                            AnimEditor.parte = linha;
                            AnimEditor.tempo = tk;
                            AnimEditor.antesDeMudar();
                            chaveParte = linha;
                            chaveTick = tk;
                            arrasto = 3;
                            return true;
                        }
                    }
                }
                pausar();
                AnimEditor.tempo = xTick(mx);
                arrasto = 2;
                return true;
            }
            if (my < 16 || (mx < 80 && my < 100) || (mx > width - 130 && my < 94) || my >= tlY0 - 34) {
                return true;
            }
            if (AnimEditor.emCima >= 0) {
                comecarGizmo(mx, my);
                return true;
            }
            int b = AnimEditor.parteNoMouse(mx, my);
            if (b >= 0) {
                AnimEditor.parte = b;
            }
            return true;
        }
        if (button == 1) {
            arrasto = 4;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        switch (arrasto) {
            case 1 -> arrastarGizmo(mx, my);
            case 2 -> AnimEditor.tempo = xTick(mx);
            case 3 -> {
                int para = xTick(mx);
                if (para != chaveTick && AnimEditor.doc.moveKeys(chaveParte, chaveTick, para)) {
                    chaveTick = para;
                    AnimEditor.tempo = para;
                    AnimEditor.mudou();
                }
            }
            case 4 -> {
                AnimEditor.camYaw += (float) dx * 0.6f;
                AnimEditor.camPitch = Mth.clamp(AnimEditor.camPitch + (float) dy * 0.6f, -85, 85);
            }
            default -> {
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        arrasto = 0;
        AnimEditor.pegando = -1;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        AnimEditor.camDist = Mth.clamp(AnimEditor.camDist * (float) Math.pow(0.88, scrollY), 1.2f, 14f);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        boolean ctrl = hasControlDown();
        if (ctrl) {
            switch (key) {
                case GLFW.GLFW_KEY_Z -> AnimEditor.desfazer();
                case GLFW.GLFW_KEY_C -> copiar();
                case GLFW.GLFW_KEY_V -> colar();
                case GLFW.GLFW_KEY_S -> AnimEditor.salvar();
                default -> {
                    return false;
                }
            }
            return true;
        }
        int passo = hasShiftDown() ? 5 : 1;
        switch (key) {
            case GLFW.GLFW_KEY_SPACE -> play();
            case GLFW.GLFW_KEY_LEFT -> irPara(Math.round(AnimEditor.tempo) - passo);
            case GLFW.GLFW_KEY_RIGHT -> irPara(Math.round(AnimEditor.tempo) + passo);
            case GLFW.GLFW_KEY_HOME -> irPara(0);
            case GLFW.GLFW_KEY_END -> irPara(AnimEditor.doc.ticks());
            case GLFW.GLFW_KEY_R -> AnimEditor.modoMover = false;
            case GLFW.GLFW_KEY_G, GLFW.GLFW_KEY_T -> AnimEditor.modoMover = true;
            case GLFW.GLFW_KEY_L -> AnimEditor.eixoLocal = !AnimEditor.eixoLocal;
            case GLFW.GLFW_KEY_K -> chave();
            case GLFW.GLFW_KEY_DELETE, GLFW.GLFW_KEY_BACKSPACE -> apagar();
            case GLFW.GLFW_KEY_U -> usar();
            case GLFW.GLFW_KEY_UP -> AnimEditor.parte = (AnimEditor.parte + AnimDoc.BONES.length - 1) % AnimDoc.BONES.length;
            case GLFW.GLFW_KEY_DOWN -> AnimEditor.parte = (AnimEditor.parte + 1) % AnimDoc.BONES.length;
            default -> {
                return super.keyPressed(key, scan, mods);
            }
        }
        return true;
    }
}
