// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.starkinhon.battlegroundsmod.client.TalkScreen;
import com.starkinhon.battlegroundsmod.client.ui.Journal;
import com.starkinhon.battlegroundsmod.client.ui.UiIcons;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// The talk with an NPC (preview conversa.js, approved by Stark 2026-12-31): the camera at the player's shoulder
// (client/TalkScreen), the line typed on a torn strip at the bottom and the answers coming in from the right (keys 1 to 4).
// The mission's sheet slides in with the mouse on "Aceitar"; for a delivery it stays, with what the NPC asks for and how much
// of it the player has. Accepting runs the NPC on the server, and its answer is typed in the same place.
public final class Conversa extends Folha {
    private static final int LETRA = 0x342228, MIUDA = 0x3C282C, ROTULO = 0x78463C;
    private static final String K = "screen.soulsbattlegrounds.conversa.";

    private record Resposta(String t, boolean principal, Runnable faz) {
    }

    private final ModPayloads.OpenTalk talk;
    private final Journal.Mission m;
    private final String nome, abre;
    private final int[] r;
    private final Cena c = new Cena(a);
    // the Caminho's questions (accept "perguntas", universe/GuidedPath): label, answer, answered by the server ("1")
    private final List<String[]> perguntas = new ArrayList<>();
    private final List<Boolean> feitas = new ArrayList<>();
    // fala (the NPC's line with the answers), mais, espera (the server's answer coming), aceitou, dito (only Fechar), tchau
    private String est, volta = "";
    // when this line began, and when the talk closes by itself
    private float t0, fecha = -1, folha;
    private int doce = -1;

    public Conversa(ModPayloads.OpenTalk talk) {
        super(Component.translatable("screen.soulsbattlegrounds.conversa"));
        this.talk = talk;
        m = talk.mission().isEmpty() ? null : Journal.mission(talk.mission());
        nome = m != null && !m.quem().isEmpty() ? m.quem() : TalkScreen.parse(talk.name()).getString();
        abre = m != null ? m.fala() : TalkScreen.parse(talk.line()).getString();
        est = m != null ? "fala" : "dito";
        if (m == null && talk.accept().equals("perguntas")) {
            for (String q : talk.delivery()) {
                String[] w = q.split(com.starkinhon.battlegroundsmod.npc.Talks.SEP, -1);
                if (w.length >= 3) {
                    perguntas.add(new String[] {TalkScreen.parse(w[0]).getString(), TalkScreen.parse(w[1]).getString(), w[2]});
                    feitas.add(false);
                }
            }
        }
        Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(talk.npc());
        r = m != null ? Cena.rampa(m.uni()) : e != null ? Elenco.de(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath()).r() : Cena.FIM;
    }

    // From the server: what the NPC says to the answer.
    public void responde(List<String> l, boolean aceitou) {
        StringBuilder s = new StringBuilder();
        for (String q : l) {
            String w = TalkScreen.parse(q).getString();
            if (!w.isEmpty()) {
                s.append(s.length() > 0 ? " " : "").append(w);
            }
        }
        volta = s.toString();
        vira(aceitou ? "aceitou" : "dito");
        a.toca(aceitou ? "forca" : "folha", aceitou ? -6 : -9);
        treme = aceitou ? 6 : 0;
    }

    private void vira(String s) {
        est = s;
        t0 = te;
    }

    private String texto() {
        return switch (est) {
            case "mais" -> m != null && !m.mais().isEmpty() ? m.mais() : abre;
            case "espera" -> volta.isEmpty() ? "..." : volta;
            case "aceitou" -> volta.isEmpty() ? abre : volta;
            case "dito" -> (m != null || !perguntas.isEmpty()) && !volta.isEmpty() ? volta : abre;
            case "tchau" -> I18n.get(K + "tchau");
            default -> abre;
        };
    }

    private boolean pergunta() {
        return est.equals("fala") || est.equals("mais");
    }

    private int letras() {
        return Mth.floor((te - t0) / 22);
    }

    private boolean falando() {
        return letras() < texto().length();
    }

    private static int tenho(String id) {
        ItemStack q = Journal.stack(id, 1);
        LocalPlayer eu = Minecraft.getInstance().player;
        int n = 0;
        if (!q.isEmpty() && eu != null) {
            for (ItemStack s : eu.getInventory().items) {
                n += s.is(q.getItem()) ? s.getCount() : 0;
            }
        }
        return n;
    }

    // ---------------------------------------------------------------- answers

    private void aceita() {
        for (Journal.Reward q : m.entrega()) {
            if (!m.escolha() && tenho(q.id()) < q.n()) {
                a.toca("tranca", -9);
                avisa(I18n.get(K + "faltam"));
                return;
            }
        }
        String qual = "";
        if (m.escolha()) {
            if (doce < 0 || tenho(m.entrega().get(doce).id()) < 1) {
                a.toca("tranca", -9);
                avisa(I18n.get(K + "escolha"));
                return;
            }
            qual = BuiltInRegistries.ITEM.getKey(Journal.stack(m.entrega().get(doce).id(), 1).getItem()).toString();
        }
        volta = "";
        vira("espera");
        PacketDistributor.sendToServer(new ModPayloads.TalkChoice(talk.npc(), 0, qual));
    }

    // A question of the Caminho: answered here, or by the server (it acts: the training starts, the interview...).
    private void faz(int i) {
        feitas.set(i, true);
        String[] q = perguntas.get(i);
        a.toca("folha", -9);
        if (q[2].equals("1")) {
            volta = "";
            vira("espera");
            PacketDistributor.sendToServer(new ModPayloads.TalkChoice(talk.npc(), 10 + i, ""));
        } else {
            volta = q[1];
            vira("dito");
        }
    }

    private List<Resposta> respostas() {
        List<Resposta> l = new ArrayList<>();
        if (est.equals("espera") || est.equals("tchau")) {
            return l;
        }
        if (pergunta() && m != null) {
            l.add(new Resposta(I18n.get(K + talk.accept()), true, this::aceita));
            l.add(new Resposta(I18n.get(K + "mais"), false, () -> {
                vira("mais");
                a.toca("folha", -9);
            }));
            l.add(new Resposta(I18n.get(K + "agora_nao"), false, () -> {
                vira("tchau");
                fecha = te + 2200;
                a.toca("folha", -9);
            }));
            return l;
        }
        for (int i = 0; i < perguntas.size(); i++) {
            int q = i;
            if (!feitas.get(i)) {
                l.add(new Resposta(perguntas.get(i)[0], false, () -> faz(q)));
            }
        }
        l.add(new Resposta(I18n.get(K + "fechar"), false, this::onClose));
        return l;
    }

    // ---------------------------------------------------------------- frame

    @Override
    protected boolean mudo(String id) {
        return id.equals("pula");
    }

    @Override
    protected void passo(float d) {
        TalkScreen.fala(falando());
        olhaPraEle();
        boolean abre = m != null && pergunta() && !falando() && (on("r_0") > .3f && em.equals("r_0") || !m.entrega().isEmpty());
        folha += ((abre ? 1 : 0) - folha) * Math.min(1, d * .009f);
        if (fecha > 0 && te >= fecha) {
            onClose();
        }
    }

    // The player keeps looking at the NPC (their back to the camera on the shoulder).
    private void olhaPraEle() {
        LocalPlayer eu = minecraft.player;
        Entity e = minecraft.level == null ? null : minecraft.level.getEntity(talk.npc());
        if (e == null || eu == null) {
            return;
        }
        Vec3 v = e.getEyePosition().subtract(eu.getEyePosition());
        float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90, pitch = (float) (-Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG);
        eu.setYRot(eu.getYRot() + Mth.wrapDegrees(yaw - eu.getYRot()) * .2f);
        eu.setXRot(eu.getXRot() + (pitch - eu.getXRot()) * .2f);
        eu.setYHeadRot(eu.getYRot());
        eu.yBodyRot = eu.getYRot();
    }

    @Override
    protected void pagina() {
        float e = sai(lim(te / 420)), hy = 258 - a.fora + (1 - e) * 110, L = a.x1 - a.x0;
        String s = texto();
        boolean fala = falando();
        c.grad(190, a.y1, r[0], 0, .8f * e);
        for (int x = a.x0 & ~1; x < a.x1; x += 2) {
            float y = hy + dente(x, 5) * 1.4f - sen((x - a.x0) / L * Math.PI) * 4;
            p.caixa(r[5], x, y - 4, 2, 4);
            p.caixa(TINTA, x, y, 2, a.y1 - y + 2);
        }
        float w = p.larg(nome, 6, true) + 34, xp = 28 + a.lado;
        a.placa(xp, hy - 19, w, 24, r[4]);
        a.placa(xp - 3, hy - 21, w, 24, PAPEL);
        a.esc(nome, xp + 14, hy - 15.4f, TINTA, 6, -1, 1, true, -1);
        if (m != null) {
            p.caixa(TINTA, xp + w, hy - 3, p.larg(m.lugar()) + 12, 8);
            etiqueta(m.lugar(), xp + 2 + w, hy - 15, 15, r[6], TINTA);
        }
        // the size goes down until the whole line fits
        float k = 5, linha = 18;
        List<String> l = p.quebra(s, 372, k, false);
        if (l.size() > 5) {
            k = 4;
            linha = 14;
            l = p.quebra(s, 372, k, false);
        } else if (l.size() == 5) {
            linha = 16;
        }
        if (l.size() > 6) {
            k = 3;
            linha = 11;
            l = p.quebra(s, 372, k, false);
        }
        int n = letras();
        for (int i = 0; i < l.size(); i++) {
            String q = l.get(i);
            a.esc(q.substring(0, Mth.clamp(n, 0, q.length())), 34 + a.lado, hy + 14 + i * linha, PAPEL, k, -1, 1, false, -1);
            n -= q.length() + 1;
        }
        if (!fala && pergunta() && sen(a.t / 200) > -.3f) {
            for (int i = 0; i < 5; i++) {
                p.caixa(r[5], 412 - (4 - i), hy + 86 + i, 9 - i * 2, 1);
            }
        }
        bota("pula", a.x0, hy, 430 - a.x0, a.y1 - hy, () -> {
            if (falando()) {
                t0 = -1e6f;
            }
        });
        List<Resposta> rs = fala ? List.of() : respostas();
        float pronto = te - Math.max(t0 + s.length() * 22, 0);
        for (int i = 0; i < rs.size(); i++) {
            Resposta q = rs.get(i);
            boolean pr = q.principal;
            float v = on("r_" + i), ab = passa((t0 < 0 ? 400 : pronto - i * 70) / 320, 1.2f), y = hy + 9 + (i - Math.max(0, rs.size() - 3)) * 30, kt = cabe(q.t, 164, 5, pr),
                    W = Math.max(190 + (pr ? 12 : 0), p.larg(q.t, kt, pr) + 46) + v * 14, x = GW - a.lado - W * lim(Math.max(0, ab));
            if (ab <= 0) {
                continue;
            }
            float fim = W + 30 + Math.max(0, a.x1 - GW);
            if (i < rs.size() - 3) {
                // over the torn edge: none of it between two answers
                p.caixa(TINTA, x + 6, y + 12, fim, 20);
            }
            a.placa(x - 3, y - 2, fim, 27, pr ? r[6] : 0x544850);
            a.placa(x, y, fim, 23, mist(pr ? r[3] : 0x282026, PAPEL, v));
            tecla(String.valueOf(i + 1), x + 15, y + 6, v > .5f ? TINTA : PAPEL, v > .5f ? PAPEL : TINTA);
            a.esc(q.t, x + 36, y + (kt < 5 ? 8 : 7), v > .5f ? TINTA : PAPEL, kt, -1, 1, pr, -1);
            bota("r_" + i, x, y - 3, W + a.x1 - GW, 30, q.faz);
        }
        if (m != null && folha > .02f) {
            folha();
        }
        if (est.equals("aceitou") && m != null) {
            carimbo();
        }
        aviso(r[5]);
    }

    // The mission's sheet of paper over the answers.
    private void folha() {
        boolean ent = !m.entrega().isEmpty();
        int W = 174;
        float X = GW - a.lado - W - 10 + (1 - folha) * 220, Y = 44 + a.fora;
        List<List<String>> ls = new ArrayList<>();
        if (!ent) {
            for (Journal.Step q : Journal.steps(m).stream().limit(4).toList()) {
                List<String> w = p.quebra(q.text(), W - 34, 3, false);
                ls.add(w.subList(0, Math.min(3, w.size())));
            }
        }
        // the prizes in lines
        List<float[]> pos = new ArrayList<>();
        List<String> nomes = new ArrayList<>();
        float rx = 0;
        int rl = 0;
        for (Journal.Reward q : m.rec()) {
            String nm = p.cabeLinha(!q.name().isEmpty() ? q.name() : q.id().equals(UiIcons.PODER) ? I18n.get("hud.soulsbattlegrounds.missao.poder") : q.stack().getHoverName().getString(), W - 44, 3, false);
            float lw = 20 + p.larg(nm);
            if (rx > 0 && rx + lw > W - 22) {
                rx = 0;
                rl++;
            }
            nomes.add(nm);
            pos.add(new float[] {rx, rl});
            rx += lw + 9;
        }
        float corpo = ent ? 49 : 0;
        for (List<String> q : ls) {
            corpo += q.size() * 10 + 3;
        }
        float kn = p.quebra(m.nome(), W - 20, 5, true).size() > 2 ? 4 : 5;
        List<String> tn = p.quebra(m.nome(), W - 20, kn, true);
        int h = (int) Math.max(150, 18 + tn.size() * 15 + 6 + corpo + 18 + (rl + 1) * 19 + 4);
        for (int j = -2; j < h + 2; j++) {
            float q = dente(j, 3) * .5f, b = dente(j, 8) * .5f;
            p.caixa(0, X + 4 + q, Y + j + 4, W - q + b, 1, .4f);
            p.caixa(PAPEL, X + q, Y + j, W - q + b, 1);
        }
        p.caixa(r[4], X + W / 2f - 9, Y - 7, 18, 9, .9f);
        float y = Y + 10;
        for (String q : tn) {
            a.esc(q, X + 11, y, LETRA, kn, -1, 1, true, -1);
            y += 15;
        }
        y += 2;
        c.pincel(X + 11, y, W - 24, r[3], 3, 4);
        y += 6;
        if (ent) {
            a.esc(I18n.get(K + (m.escolha() ? "escolha" : "pede")), X + 11, y, ROTULO);
            y += 11;
            for (int i = 0; i < m.entrega().size(); i++) {
                Journal.Reward q = m.entrega().get(i);
                int quer = Math.max(1, q.n()), tem = tenho(q.id()), k = i;
                boolean ok = tem >= quer;
                ItemStack st = Journal.stack(q.id(), 1);
                float v = on("d_" + i), x = X + 11 + i * 37;
                p.caixa(v > .5f || doce == i ? r[4] : ok ? 0xC4B298 : 0xB0786E, x, y, 32, 30);
                c.item(st, x + 8, y + 3, 16);
                if (!ok) {
                    p.caixa(0xB0786E, x + 8, y + 3, 16, 16, .5f);
                }
                a.esc(tem + "/" + quer, x + 16, y + 21, ok ? 0x285028 : 0x961E1E, 3, 0, 1, false, -1);
                bota("d_" + i, x, y, 32, 30, () -> {
                    if (!ok) {
                        a.toca("tranca", -9);
                        avisa(I18n.get(K + "falta", quer - tem + " " + st.getHoverName().getString()));
                    } else if (m.escolha()) {
                        doce = k;
                        aceita();
                    } else {
                        a.toca("clica", -10);
                    }
                });
            }
        } else {
            for (List<String> q : ls) {
                p.caixa(0x785646, X + 11, y + 1, 6, 6);
                p.caixa(PAPEL, X + 12, y + 2, 4, 4);
                for (int j = 0; j < q.size(); j++) {
                    a.esc(q.get(j), X + 22, y + j * 10, MIUDA);
                }
                y += q.size() * 10 + 3;
            }
        }
        y = Y + h - 19 - (rl + 1) * 19;
        a.esc(I18n.get(K + "ganha"), X + 11, y, ROTULO);
        for (int i = 0; i < nomes.size(); i++) {
            Journal.Reward q = m.rec().get(i);
            float x = X + 11 + pos.get(i)[0], yy = y + 10 + pos.get(i)[1] * 19;
            c.premio(q.id(), q.stack(), q.n(), x, yy, 16, r);
            a.esc(nomes.get(i), x + 19, yy + 5, MIUDA);
            if (!q.desc().isEmpty()) {
                bota("p_" + i, x, yy, 20 + p.larg(nomes.get(i)), 17, null);
                float v = on("p_" + i);
                if (v > .3f) {
                    float w = Math.min(210, p.larg(q.desc()) + 16);
                    List<String> d = p.quebra(q.desc(), w - 14, 3, false);
                    float hh = d.size() * 11 + 7, X2 = X - w - 6;
                    a.placa(X2, yy, w, hh, TINTA, 1, 0);
                    p.caixa(r[5], X2, yy, 2, hh);
                    for (int j = 0; j < d.size(); j++) {
                        a.esc(d.get(j), X2 + 8, yy + 4 + j * 11, PAPEL);
                    }
                }
            }
        }
    }

    // NOVA MISSÃO or ENTREGUE, stamped over the world.
    private void carimbo() {
        float t = te - Math.max(0, t0), o = 1 - lim((t - 2300) / 300), y = 44 + a.fora, L = a.x1 - a.x0 + 40, w = L * lim(passa(t / 260, 1.1f));
        if (o <= 0 || t0 < 0) {
            return;
        }
        for (int j = 0; j < 46; j++) {
            p.caixa(j < 3 || j > 42 ? r[5] : TINTA, GW / 2f - w / 2 + dente(j, 2) * 2 + (23 - j) * .5f, y + j, w, 1, .95f * o);
        }
        a.titulo(I18n.get(K + (m.entrega().isEmpty() ? "nova" : "entregue")), GW / 2f, y + 16, Math.round(10 * (1 + Math.max(0, 1 - t / 200))), r[5], r[6], -1, o);
        a.esc(m.nome(), GW / 2f, y + 31, PAPEL, 4, 0, o, false, -1);
        Traco.estalo(p, GW / 2f, y + 20, t / 520, r, 4);
        // the sweet goes to the one who asked for it
        if (m.escolha() && doce >= 0 && t > 200 && t < 900) {
            float u = sai((t - 200) / 700);
            c.item(Journal.stack(m.entrega().get(doce).id(), 1), mix(520, 300, u), mix(150, 190, u) - sen(u * Math.PI) * 40, 20);
        }
    }

    // ---------------------------------------------------------------- mouse and keys

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        olha();
        if (botao == 0 && !aciona(false) && falando()) {
            // a click finishes typing the line
            t0 = -1e6f;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (k >= GLFW.GLFW_KEY_1 && k <= GLFW.GLFW_KEY_5) {
            List<Resposta> l = respostas();
            if (!falando() && k - GLFW.GLFW_KEY_1 < l.size()) {
                l.get(k - GLFW.GLFW_KEY_1).faz.run();
            }
            return true;
        }
        if (teclaDeAcao(k) && (falando() || !pergunta() && !em.startsWith("r_"))) {
            if (falando()) {
                t0 = -1e6f;
            } else if (!est.equals("espera")) {
                onClose();
            }
            return true;
        }
        return super.keyPressed(k, scan, mods);
    }

    @Override
    public void onClose() {
        PacketDistributor.sendToServer(new ModPayloads.TalkChoice(talk.npc(), 2, ""));
        super.onClose();
    }

    @Override
    public void removed() {
        TalkScreen.para();
        super.removed();
    }
}
