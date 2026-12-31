// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.starkinhon.battlegroundsmod.client.Keybinds;
import com.starkinhon.battlegroundsmod.client.PathClient;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.ui.Journal;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

// The Diário de Missões (J), redone 2026-12-31 (preview leva 3, approved by Stark): the Caminho as a road to the boss
// (Estrada) and the map of each universe as the diorama it was, under smoke where nobody has been yet (Mapa).
public final class Diario extends Folha {
    static final String TUTORIAL = "diario";
    // the tab open last (the first time, the Caminho if it is on)
    private static Boolean ultima;
    final Cena c = new Cena(a);
    final Estrada estrada = new Estrada(this);
    final Mapa mapa = new Mapa(this);
    boolean caminho;
    // ms since this tab opened, and since the ink started crossing to the other one (-1 = it is not)
    float tab, rasgo = -1;
    // the first-time light: the thing it is on, -1 = none
    private int guia = -1;
    private float guiaT, guiaFim = -1;
    private float[] de, em_;

    public Diario() {
        super(Component.translatable("screen.soulsbattlegrounds.diario"));
        caminho = ultima != null ? ultima : PathClient.on();
    }

    static String tr(String k, Object... v) {
        return I18n.get("screen.soulsbattlegrounds.diario." + k, v);
    }

    @Override
    protected void init() {
        if (te == 0) {
            Journal.ask();
            abre();
            a.toca("leque", -12);
            // shows only in the progression (the Caminho is on only in the Souls world), with the hints on, once per PC
            if (caminho && PathClient.on() && FxConfig.hints() && !FxConfig.seen(TUTORIAL)) {
                guia = 0;
                guiaT = -1300;
            }
        }
    }

    private void abre() {
        tab = 0;
        if (caminho) {
            estrada.abre();
        } else {
            mapa.abre();
        }
    }

    void vai_(boolean cam) {
        if (rasgo >= 0 || cam == caminho) {
            return;
        }
        rasgo = 0;
        a.toca("leque", -9);
    }

    // 0 to 1 from ini, over dur ms, since the tab opened
    float tempo(float ini, float dur) {
        return lim((tab - ini) / dur);
    }

    @Override
    protected void passo(float d) {
        tab += d;
        if (rasgo >= 0) {
            float antes = rasgo;
            rasgo += d;
            if (antes < 210 && rasgo >= 210) {
                caminho = !caminho;
                ultima = caminho;
                limpa();
                abre();
            }
            if (rasgo >= 420) {
                rasgo = -1;
            }
        }
        if (caminho) {
            estrada.passo(d);
        } else {
            mapa.passo(d);
        }
        if (guia >= 0) {
            guiaT += d;
            if (guiaFim >= 0) {
                guiaFim += d;
                if (guiaFim > 300) {
                    guia = -1;
                }
            }
        }
    }

    @Override
    protected boolean mudo(String id) {
        return guia >= 0 && !id.startsWith("guia");
    }

    @Override
    protected void pagina() {
        if (caminho) {
            estrada.pagina();
        } else {
            mapa.pagina();
        }
        abas();
        if (guia >= 0) {
            hits.clear();
            guia();
        }
        if (rasgo >= 0) {
            int[] r = Dono.eu().r();
            float w = a.x1 - a.x0 + 320, k = rasgo / 420, x0 = a.x0 - 160 + vai(k * 2) * w, x1 = a.x0 - 160 + vai(k * 2 - 1) * w;
            for (int y = a.y0; y < a.y1; y += 2) {
                float f = (GH - y) * .35f - 60 + dente(y, 2) * 2;
                p.caixa(r[4], x1 + f - 14, y, x0 - x1 + 28, 2);
                p.caixa(TINTA, x1 + f, y, x0 - x1, 2);
            }
        }
    }

    // The two tabs in the corner: the open one on paper, the other in ink.
    private void abas() {
        float x = 8 + a.lado, y = 8 + a.fora;
        for (int i = 0; i < 2; i++) {
            boolean o = i == 0 == caminho;
            String n = tr(i == 0 ? "caminho" : "mapa"), id = i == 0 ? "ab_caminho" : "ab_mapa";
            float v = on(id), w = p.larg(n, 5, o) + 26;
            a.placa(x - 2, y, w, 23, TINTA);
            if (o || v > .02f) {
                a.placa(x - 2, y, w, o ? 23 : 23 * v, o ? PAPEL : mist(TINTA, PAPEL, .3f));
            }
            a.esc(n, x + 12, y + 5.4f, o ? TINTA : PAPEL, 5, -1, 1, o, -1);
            if (!o) {
                boolean cam = i == 0;
                bota(id, x, y - 2, w + 4, 27, () -> vai_(cam));
            }
            x += w + 5;
        }
    }

    // ---------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        if (rasgo >= 0) {
            return true;
        }
        olha();
        if (!caminho && guia < 0 && mapa.aperta(botao)) {
            return true;
        }
        return super.mouseClicked(mx, my, botao);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int botao) {
        return !caminho && mapa.larga() || super.mouseReleased(mx, my, botao);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int botao, double dx, double dy) {
        return !caminho && mapa.arrasta() || super.mouseDragged(mx, my, botao, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (!caminho && rasgo < 0) {
            mapa.roda(sy);
        }
        return true;
    }

    @Override
    protected boolean preso() {
        return !caminho && mapa.arrastando();
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (guia >= 0) {
            // every other key is eaten too (the Diário's own would close the screen under the light)
            if (guiaT > 0 && guiaFim < 0) {
                if (k == GLFW.GLFW_KEY_ESCAPE) {
                    guiaAcaba();
                } else if (teclaDeAcao(k)) {
                    guiaSegue();
                }
            }
            return true;
        }
        if (Keybinds.MISSIONS.matches(k, scan)) {
            Keybinds.missionsClosed();
            onClose();
            return true;
        }
        if (k == GLFW.GLFW_KEY_ESCAPE && !caminho && mapa.volta()) {
            return true;
        }
        return super.keyPressed(k, scan, mods);
    }

    // Pauses the world in singleplayer, like the Esc menu (Stark 2026-12-02: mobs kept hitting him while he read the
    // Caminho and its tutorial). On a server or an open LAN the game never pauses.
    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public void removed() {
        if (guia >= 0 && guiaT > 0) {
            FxConfig.markSeen(TUTORIAL);
        }
        estrada.fecha();
        mapa.fecha();
        super.removed();
    }

    // ---------------------------------------------------------------- the first-time light

    // The first time the Caminho opens (Stark 2026-12-02, the idea of teaching over the real screen; new look 2026-12-31): the
    // screen darkens but for one thing at a time: the tabs, the universes, the current stop, the button and the last road.
    private void guia() {
        if (guiaT < 0) {
            return;
        }
        float[] alvo = estrada.luz(guia);
        if (em_ == null) {
            em_ = alvo.clone();
            de = alvo.clone();
        }
        float q = lim(guiaT / 380), e = q < .5f ? 4 * q * q * q : 1 - (float) Math.pow(2 - 2 * q, 3) / 2;
        for (int i = 0; i < 4; i++) {
            em_[i] = mix(de[i], alvo[i], e);
        }
        float al = guiaFim >= 0 ? 1 - lim(guiaFim / 300) : guia == 0 ? lim(guiaT / 300) : 1, x = em_[0], y = em_[1], rx = em_[2], ry = em_[3];
        for (int j = a.y0; j < a.y1; j++) {
            for (int n = 0; n < 3; n++) {
                // three steps from the light to the dark
                float k0 = 1 + n * .09f, k1 = k0 + .09f, d = Math.abs(j + .5f - y) / ry, h0 = d < k0 ? rx * Mth.sqrt(k0 * k0 - d * d) : 0, h1 = d < k1 ? rx * Mth.sqrt(k1 * k1 - d * d) : 0;
                float f = .84f * al * (n + 1) / 3;
                if (n == 2) {
                    p.caixa(TINTA, a.x0, j, Math.round(x - h0) - a.x0, 1, f);
                    p.caixa(TINTA, Math.round(x + h0), j, a.x1 - Math.round(x + h0), 1, f);
                } else if (h1 > 0) {
                    p.caixa(TINTA, Math.round(x - h1), j, Math.round(x - h0) - Math.round(x - h1), 1, f);
                    p.caixa(TINTA, Math.round(x + h0), j, Math.round(x + h1) - Math.round(x + h0), 1, f);
                }
            }
        }
        int[] r = Cena.DB;
        for (int i = 0; i < 64; i++) {
            float an = i / 64f * Mth.TWO_PI + te / 2600;
            if (i % 4 < 2) {
                p.caixa(r[5], x + Mth.cos(an) * (rx + 2) - 1, y + Mth.sin(an) * (ry + 2) - 1, 2, 2, al);
            }
        }
        String k = "screen.soulsbattlegrounds.tutorial.diario." + (guia + 1);
        List<String> l = p.quebra(I18n.get(k + ".s"), 216, 3, false);
        float w = 244, h = 52 + l.size() * 11, bx = Mth.clamp(x - w / 2, 14, X1Arte.GW - w - 24), by = y + ry + 14;
        if (by + h > GH - a.fora - 6) {
            by = y - ry - 14 - h;
        }
        if (by < 6 + a.fora) {
            // too big to go over or under: beside it
            by = Mth.clamp(y - h / 2, 8 + a.fora, GH - a.fora - h - 8);
            bx = x + rx + 14 + w < X1Arte.GW ? x + rx + 14 : Math.max(8, x - rx - 14 - w);
        }
        float s = al * lim((guiaT - 200) / 200);
        a.placa(bx + 3, by + 3, w, h, 0, s * .6f, .06f);
        a.placa(bx, by, w, h, TINTA, s, .06f);
        p.caixa(r[5], bx + 4, by, w - 1, 3, s);
        a.esc(I18n.get(k + ".t"), bx + 14, by + 10, r[6], 4, -1, s, true, -1);
        for (int i = 0; i < l.size(); i++) {
            a.esc(l.get(i), bx + 14, by + 25 + i * 11, PAPEL, 3, -1, s, false, -1);
        }
        for (int i = 0; i < 5; i++) {
            p.caixa(i == guia ? r[5] : i < guia ? r[3] : 0x46383C, bx + w - 52 + i * 8, by + 12, 6, 4, s);
        }
        boolean fim = guia == 4;
        String nome = I18n.get("screen.soulsbattlegrounds.tutorial." + (fim ? "entendi" : "proximo")), pula = I18n.get("screen.soulsbattlegrounds.tutorial.pular");
        float bw = p.larg(nome) + 22, v = on("guia_segue"), v2 = on("guia_pula"), yy = by + h - 20;
        a.placa(bx + w - bw - 12, yy, bw, 15, mist(r[4], r[6], v), s, .3f);
        a.esc(nome, bx + w - bw + 1, yy + 4, TINTA, 3, -1, s, false, -1);
        if (guiaFim < 0) {
            bota("guia_segue", bx + w - bw - 12, yy - 2, bw + 6, 20, this::guiaSegue);
        }
        if (!fim) {
            a.esc(pula, bx + 14, yy + 4, mist(APAG, BRANCO, v2), 3, -1, s, false, -1);
            if (guiaFim < 0) {
                bota("guia_pula", bx + 8, yy - 2, p.larg(pula) + 12, 20, this::guiaAcaba);
            }
        }
    }

    private void guiaSegue() {
        if (guia == 4) {
            guiaAcaba();
            return;
        }
        de = em_ == null ? null : em_.clone();
        guia++;
        guiaT = 0;
        a.toca("passa", -8);
    }

    private void guiaAcaba() {
        guiaFim = 0;
        FxConfig.markSeen(TUTORIAL);
        a.toca("clica", -10);
    }
}
