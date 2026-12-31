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
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.IntroHud;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

// "Aprender a lutar?", the first time in a world to live in (preview intro.js, approved by Stark 2026-12-31): the three fights of
// the introduction torn side by side. Esc and the keys do not answer: only one of the two buttons does.
public final class Pergunta extends Folha {
    private static final String[] QUEM = {"madara", "goku", "itadori"}, ONDE = {"madara", "deserto", "kyoto2"};
    private static final int[] XIS = {112, 322, 530}, GIRO = {16, 0, -16};
    private final Cena c = new Cena(a);
    private boolean disse;

    public Pergunta() {
        super(Component.translatable("intro.soulsbattlegrounds.ask.title"));
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    // One of the three places, torn on its sides, painted once.
    private Pincel.Alvo fatia(int k) {
        // the picture covers the whole height, also in a tall window
        int L = a.x1 - a.x0, h = a.y1 - a.y0;
        String chave = "ato" + k + L + h;
        Pincel.Alvo o = a.fotos.get(chave);
        if (o == null) {
            Pincel.Alvo n = p.novo(L, h);
            p.pinta(n, () -> {
                List<Pincel.Ponta> l = new ArrayList<>();
                List<float[]> beira = new ArrayList<>();
                float w = GW / 3f;
                for (int y = a.y0; y < a.y1; y += 2) {
                    float s = (180 - y) * .22f, x0 = k > 0 ? k * w + s + dente(y, k + 3) * 1.4f : a.x0, x1 = k < 2 ? (k + 1) * w + s + dente(y, k + 4) * 1.4f : a.x1, u0 = Math.max(0, (x0 / 4 + 40 + k * 22) / 320),
                            u1 = Math.min(1, u0 + (x1 - x0) / 640 * Math.min(1, 360f / h)), v0 = lim((y - a.y0) / (float) h), v1 = lim((y + 2 - a.y0) / (float) h);
                    l.add(new Pincel.Ponta(x0 - a.x0, y - a.y0, u0, v0, -1));
                    l.add(new Pincel.Ponta(x0 - a.x0, y + 2 - a.y0, u0, v1, -1));
                    l.add(new Pincel.Ponta(x1 - a.x0, y + 2 - a.y0, u1, v1, -1));
                    l.add(new Pincel.Ponta(x1 - a.x0, y - a.y0, u1, v0, -1));
                    beira.add(new float[] {x0 - a.x0, y - a.y0});
                }
                p.imagens(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/cena/" + ONDE[k] + ".png"), l);
                if (k > 0) {
                    for (float[] q : beira) {
                        p.caixa(PAPEL, q[0] - 3, q[1], 4, 2);
                        p.caixa(TINTA, q[0] - 1, q[1], 5, 2);
                    }
                }
            });
            a.fotos.put(chave, n);
            o = n;
        }
        return o;
    }

    @Override
    protected void pagina() {
        float e = sai(lim(te / 420)), desce = (1 - e) * 130 - a.fora;
        int L = a.x1 - a.x0, h = a.y1 - a.y0;
        p.caixa(TINTA, a.x0, a.y0, L, h);
        for (int k = 0; k < 3; k++) {
            p.alvo(fatia(k), 0, 0, L, h, a.x0 + (1 - e) * (k == 0 ? -300 : k == 1 ? 120 : 300), a.y0, L, h, BRANCO, 1);
        }
        for (int k = 0; k < 3; k++) {
            Dono d = Elenco.de(QUEM[k]);
            float v = on("at_" + k);
            luz(XIS[k], 190, 110, d.r()[5], .4f + v * .3f);
            X1Arte.Modo m = Cena.modo(1.34f, PAPEL);
            m.coisa = m.rosto = 1;
            c.gente(d, XIS[k], 300 + (1 - e) * 160, (18.5f + v) / 3, GIRO[k], k == 1 ? Licao.golpe("golpes", .5f) : k == 2 ? Poses.GUARDA : Poses.poseDe("madara", a.t, te - 200, 0), m);
            bota("at_" + k, XIS[k] - 90, 40, 180, 190, null);
        }
        for (int x = a.x0 & ~1; x < a.x1; x += 2) {
            float y = 232 + dente(x, 5) * 1.4f - sen((x - a.x0) / (float) L * Math.PI) * 8 + desce;
            p.caixa(X1Arte.VERM, x, y - 4, 2, 4);
            p.caixa(TINTA, x, y, 2, a.y1 - y + 2);
        }
        String t = IntroHud.opt("ask.pergunta"), s = IntroHud.opt("ask.lutas");
        a.titulo(t, GW / 2f, 257 + desce, cabe(t, 460, 11, true), PAPEL, BRANCO, -1, 1);
        a.esc(s, GW / 2f, 281 + desce, 0xD6CCD0, 3, 0, 1, false, -1);
        botao("iq_sim", IntroHud.opt("ask.sim"), 158, 302 + desce, 206, 36, true);
        botao("iq_nao", IntroHud.opt("ask.nao"), 386, 306 + desce, 92, 28, false);
    }

    private void botao(String id, String t, float x, float y, float w, float h, boolean pr) {
        float v = on(id), k = cabe(t, w - 16, pr ? 7 : 5, pr);
        a.placa(x + 4, y + 4, w, h, 0);
        a.placa(x, y, w, h, mist(pr ? X1Arte.VERM : 0x3A2E34, PAPEL, v));
        a.esc(t, x + w / 2 + 5, y + h / 2 - k * 1.05f + 1, v > .5f ? TINTA : PAPEL, k, 0, 1, pr, -1);
        bota(id, x, y - 2, w + 12, h + 6, () -> responde(pr ? "sim" : "nao"));
    }

    private void responde(String r) {
        if (disse || te < 300) {
            return;
        }
        disse = true;
        a.toca(r.equals("sim") ? "forca" : "fecha", -9);
        PacketDistributor.sendToServer(new ModPayloads.IntroAck(r));
        onClose();
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        // Esc opens the game menu (the screen could not be left at all: quitting meant closing the game) and answers nothing: back
        // in the game the question comes again, and a Save and Quit asks it at the next login. It used to answer "Não (pular)",
        // and a reflex Esc lost the tutorial for good (Stark 2026-12-04, second audit).
        if (k == GLFW.GLFW_KEY_ESCAPE && te > 300 && !disse) {
            disse = true;
            IntroHud.perguntaDeNovo();
            Minecraft.getInstance().setScreen(new net.minecraft.client.gui.screens.PauseScreen(true));
        }
        return true;
    }
}
