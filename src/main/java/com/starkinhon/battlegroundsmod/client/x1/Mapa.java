// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.Diario.tr;
import static com.starkinhon.battlegroundsmod.client.x1.Folha.APAG;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.OURO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.VERM;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.PathClient;
import com.starkinhon.battlegroundsmod.client.livro.Palco;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.client.livro.Tela;
import com.starkinhon.battlegroundsmod.client.ui.Journal;
import com.starkinhon.battlegroundsmod.client.ui.Journal.Mission;
import com.starkinhon.battlegroundsmod.client.ui.UiIcons;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// The map of the Diário (preview mapa.js, approved by Stark 2026-12-31): each universe is the diorama of its own structures
// (Stark 2026-11-13: "é isso, ficou muito legal"), under smoke where nobody has been yet. Drag to walk, wheel to zoom; a pin
// brings the torn page of its mission, with whoever gives it standing on it.
final class Mapa {
    // where each structure is on its picture (635 x 320)
    private static final Map<String, float[]> LUGAR = Map.ofEntries(Map.entry("kame", f(.9203f, .7933f)), Map.entry("capsula", f(.3931f, .4395f)), Map.entry("goku", f(.7816f, .6573f)),
            Map.entry("karin", f(.0882f, .2216f)), Map.entry("nave", f(.2185f, .7641f)), Map.entry("babidi", f(.2844f, .8163f)), Map.entry("buu", f(.3563f, .2346f)),
            Map.entry("cell", f(.4724f, .3859f)), Map.entry("raditz", f(.6913f, .4883f)), Map.entry("guru", f(.2742f, .1758f)), Map.entry("incursao", f(.2560f, .1905f)), Map.entry("vila", f(.2925f, .184f)),
            Map.entry("folha", f(.399f, .611f)), Map.entry("morte", f(.6186f, .3281f)), Map.entry("vale", f(.4928f, .2533f)), Map.entry("chuva", f(.23f, .2068f)),
            Map.entry("myoboku", f(.7484f, .185f)), Map.entry("nevoa", f(.836f, .6968f)),
            Map.entry("portas", f(.2435f, .3953f)), Map.entry("tumbas", f(.4427f, .2442f)), Map.entry("escola", f(.6257f, .2619f)), Map.entry("detencao", f(.3065f, .5282f)),
            Map.entry("zenin", f(.5289f, .6265f)), Map.entry("yasohachi", f(.7726f, .528f)));
    private static final String[] ESTADO = {"pronta", "andamento", "feita", "concluida", "oculta"};
    private static final int[] COR = {0xFFCE48, 0x6EC4FF, 0x70DA70, 0xC8AAFF, 0x786C80};
    private static final String[] MESTRE = {"npc_mestre_kame", "npc_kakashi", "npc_yaga"};
    private static final float ALT = 320 / 635f;
    private static int ultimo;

    private static float[] f(float x, float y) {
        return new float[] {x, y};
    }

    private final Diario d;
    private final X1Arte a;
    private final Pincel p;
    private final Cena c;
    private int u = ultimo;
    // where the camera goes and where it is: the middle, from 0 to 1, and the zoom
    private float[] alvo = {.5f, .43f, 1.12f}, vista = alvo.clone();
    // the mission picked and the one whose page is still there while it leaves
    private Mission sel, folha;
    private float pagina;
    private float[] puxa;
    private boolean andou;
    private String puxaId = "";
    private Tela fumaca;
    private String fumacaK = "";

    Mapa(Diario d) {
        this.d = d;
        a = d.a;
        p = d.p;
        c = d.c;
    }

    void abre() {
        sel = null;
        pagina = 0;
        if (lista(u).isEmpty()) {
            u = 0;
        }
        alvo = new float[] {.5f, .43f, minimo()};
        prende();
        vista = alvo.clone();
    }

    void fecha() {
        if (fumaca != null) {
            fumaca.fecha();
            fumaca = null;
            fumacaK = "";
        }
    }

    private static List<Mission> lista(int u) {
        List<Mission> l = Journal.catalog().get(PathClient.UNIS.get(u));
        return l == null ? List.of() : l;
    }

    private static int estado(Mission m) {
        String s = Journal.entry(m.id()).state();
        for (int i = 0; i < ESTADO.length; i++) {
            if (ESTADO[i].equals(s)) {
                return i;
            }
        }
        return 0;
    }

    // The picture always covers the window.
    private float minimo() {
        return Math.max(1.12f, Math.max((a.x1 - a.x0) / (float) GW, (a.y1 - a.y0) / (GW * ALT)));
    }

    private void prende() {
        float w = GW * alvo[2], h = w * ALT, mx = (a.x1 - a.x0) / 2f / w, my = (a.y1 - a.y0) / 2f / h;
        alvo[0] = Mth.clamp(alvo[0], Math.min(.5f, mx), Math.max(.5f, 1 - mx));
        alvo[1] = Mth.clamp(alvo[1], Math.min(.5f, my), Math.max(.5f, 1 - my));
    }

    // The window may grow with a mission open: the sea never ends before its bottom.
    private void cabeNaJanela() {
        for (float[] v : new float[][] {alvo, vista}) {
            v[2] = Math.max(v[2], minimo());
            float my = (a.y1 - a.y0) / 2f / (GW * v[2] * ALT);
            v[1] = Mth.clamp(v[1], Math.min(.5f, my), Math.max(.5f, 1 - my));
        }
    }

    private float[] tela(float x, float y) {
        float w = GW * vista[2];
        return f((x - vista[0]) * w + GW / 2f, (y - vista[1]) * w * ALT + GH / 2f);
    }

    void passo(float dt) {
        float k = Math.min(1, dt * .008f);
        for (int i = 0; i < 3; i++) {
            vista[i] += (alvo[i] - vista[i]) * k;
        }
        pagina = lim(pagina + (sel != null ? dt : -dt) / 360);
    }

    // ---------------------------------------------------------------- input

    private boolean temMapa() {
        return !lista(u).isEmpty();
    }

    boolean arrastando() {
        return puxa != null && andou;
    }

    // The mouse went down on the map or on a pin: it is a click or the start of a drag.
    boolean aperta(int botao) {
        if (botao != 0 || !temMapa() || !d.em.isEmpty() && !d.em.startsWith("pin_")) {
            return false;
        }
        puxa = new float[] {a.mouseX(), a.mouseY(), alvo[0], alvo[1]};
        puxaId = d.em;
        andou = false;
        return true;
    }

    boolean arrasta() {
        if (puxa == null) {
            return false;
        }
        float dx = a.mouseX() - puxa[0], dy = a.mouseY() - puxa[1];
        if (Math.hypot(dx, dy) > 3 && !andou) {
            andou = true;
            sel = null;
            puxa[2] = vista[0];
            puxa[3] = vista[1];
            alvo[2] = vista[2];
        }
        if (andou) {
            float w = GW * vista[2];
            alvo[0] = puxa[2] - dx / w;
            alvo[1] = puxa[3] - dy / (w * ALT);
            prende();
            vista[0] = alvo[0];
            vista[1] = alvo[1];
        }
        return true;
    }

    boolean larga() {
        if (puxa == null) {
            return false;
        }
        boolean clique = !andou;
        String id = puxaId;
        puxa = null;
        if (clique) {
            Mission m = id.isEmpty() ? null : Journal.mission(id.substring(4));
            if (m == null || m == sel) {
                volta();
            } else {
                vai(m);
            }
        }
        return true;
    }

    void roda(double q) {
        if (sel != null || !temMapa()) {
            return;
        }
        float z = alvo[2], n = Mth.clamp(q > 0 ? z * 1.18f : z / 1.18f, minimo(), Math.max(3, minimo())), w = GW * z, w2 = GW * n, x = a.mouseX() - GW / 2f, y = a.mouseY() - GH / 2f;
        alvo[0] += x / w - x / w2;
        alvo[1] += (y / w - y / w2) / ALT;
        alvo[2] = n;
        prende();
    }

    private void vai(Mission m) {
        sel = folha = m;
        float[] l = LUGAR.get(m.id());
        alvo = new float[] {l[0], l[1] - .02f, Math.max(2.3f, minimo())};
        prende();
        // the page covers the right side: the pin goes to the middle of what is left
        alvo[0] += .1f;
        a.toca("liga", -8);
    }

    boolean volta() {
        if (sel == null) {
            return false;
        }
        sel = null;
        alvo[2] = minimo();
        prende();
        a.toca("fecha", -10);
        return true;
    }

    // ---------------------------------------------------------------- the map

    // Smoke over the structures nobody found yet, 318 x 160 cells over the picture.
    private void fumaca() {
        StringBuilder k = new StringBuilder();
        List<float[]> l = new ArrayList<>();
        for (Mission m : lista(u)) {
            if (estado(m) == 4 && LUGAR.containsKey(m.id())) {
                k.append(m.id()).append(' ');
                l.add(LUGAR.get(m.id()));
            }
        }
        if (l.isEmpty()) {
            return;
        }
        if (!k.toString().equals(fumacaK)) {
            fecha();
            fumacaK = k.toString();
            p.solta();
            Tela t = new Tela("fumaca", 318, 160);
            for (int y = 0; y < 160; y++) {
                for (int x = 0; x < 318; x++) {
                    float q = 0;
                    for (float[] o : l) {
                        float dx = x - o[0] * 318, dy = (y - o[1] * 160) * 1.15f;
                        q = Math.max(q, 1.25f - Mth.sqrt(dx * dx + dy * dy) / 19);
                    }
                    if (q > .12f) {
                        q += (Palco.hash(x >> 1, y >> 1, 3) - .5f) * .32f + sen(x * .21) * Mth.cos(y * .27f) * .18f;
                    }
                    if (q > .28f) {
                        t.p(x, y, q > .62f ? 0x221C2C : 0x3A3248, q > .5f ? 235 : 170);
                    } else {
                        t.p(x, y, 0, 0);
                    }
                }
            }
            t.sobe();
            fumaca = t;
        }
        float w = GW * vista[2], h = w * ALT;
        p.imagem(fumaca.id, GW / 2f - vista[0] * w + sen(d.te / 2400) * 1.3f, GH / 2f - vista[1] * h, w, h, 1);
    }

    // Where the player is on the picture: near the structures already found in this same world, as far as they tell. Null when
    // there is none to go by.
    private float[] eu() {
        var j = Minecraft.getInstance().player;
        if (j == null) {
            return null;
        }
        String mundo = j.level().dimension().location().toString();
        float x = 0, y = 0, s = 0;
        for (Mission m : lista(u)) {
            Journal.Entry e = Journal.entry(m.id());
            float[] l = LUGAR.get(m.id());
            if (l == null || !e.found() || !e.dim().equals(mundo)) {
                continue;
            }
            float dx = (float) (j.getX() - e.x()), dz = (float) (j.getZ() - e.z()), q = Mth.sqrt(dx * dx + dz * dz), k = 1 / (900 + q * q), r = Math.min(.11f, q / 9000) / Math.max(1, q);
            x += (l[0] + dx * r) * k;
            y += (l[1] + dz * r * 1.6f + .02f) * k;
            s += k;
        }
        return s == 0 ? null : f(Mth.clamp(x / s, .04f, .96f), Mth.clamp(y / s, .1f, .95f));
    }

    void pagina() {
        int[] r = Cena.rampa(PathClient.UNIS.get(u));
        float q = d.te;
        boolean im = temMapa();
        if (im) {
            cabeNaJanela();
            float w = GW * vista[2], h = w * ALT;
            a.cobre(0x1E629A, 1);
            ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/mapa_" + PathClient.UNIS.get(u) + ".png");
            p.imagem(rl, GW / 2f - vista[0] * w, GH / 2f - vista[1] * h, w, h, 1);
            fumaca();
            c.grad(a.y0, 74, r[0], .82f, 0);
            c.grad(GH - 60, a.y1, r[0], 0, .7f);
            jogador(q);
            pinos(q);
        } else {
            c.fundo("kyoto2", 1, 0, 1);
            a.cobre(TINTA, .6f);
            a.esc(tr("sem_mapa"), GW / 2f, 164, PAPEL, 6, 0, 1, true, -1);
            a.esc(tr("sem_mapa2"), GW / 2f, 184, APAG, 4, 0, 1, false, -1);
        }
        universos();
        if (im && pagina < .6f) {
            legenda();
        }
        if (pagina > 0 && folha != null) {
            folha(folha, passa(pagina, .7f), q);
        }
    }

    // The player and the ink to the mission being tracked.
    private void jogador(float q) {
        float[] l = eu();
        if (l == null) {
            return;
        }
        float[] e = tela(l[0], l[1]);
        Mission m = Journal.mission(Journal.tracked);
        if (m != null && m.uni().equals(PathClient.UNIS.get(u)) && LUGAR.containsKey(m.id())) {
            float[] o = LUGAR.get(m.id()), t = tela(o[0], o[1]);
            int n = (int) (Math.hypot(t[0] - e[0], t[1] - e[1]) / 6);
            for (int k = 1; k < n; k++) {
                float v = k / (float) n, x = mix(e[0], t[0], v), y = mix(e[1], t[1], v) - sen(v * Math.PI) * 18;
                if ((k + (int) (q / 160)) % 3 != 0) {
                    p.caixa(TINTA, x - 2, y - 2, 5, 5);
                    p.caixa(OURO, x - 1, y - 1, 3, 3);
                }
            }
        }
        Traco.sombra(p, e[0], e[1], 7);
        Dono eu = Dono.eu();
        c.gente(eu, e[0], e[1] - Math.abs(sen(q / 360)) * 2, 1.2f * Math.min(1.5f, vista[2] * .8f), 14, Poses.CALMO, Cena.modo(1, PAPEL));
    }

    private void pinos(float q) {
        List<Mission> l = new ArrayList<>(lista(u));
        l.removeIf(m -> !LUGAR.containsKey(m.id()));
        l.sort((m, n) -> Float.compare(LUGAR.get(m.id())[1], LUGAR.get(n.id())[1]));
        for (int k = 0; k < l.size(); k++) {
            Mission m = l.get(k);
            float[] o = LUGAR.get(m.id()), s = tela(o[0], o[1]);
            float x = s[0], y = s[1], ap = passa(d.tempo(160 + k * 40, 300), 1.5f);
            if (pagina > .02f && x > GW - 292 * pagina - 28 || x < a.x0 - 30 || x > a.x1 + 30 || ap <= 0) {
                continue;
            }
            String id = "pin_" + m.id();
            int st = estado(m), cor = COR[st];
            boolean oc = st == 4, sl = sel == m;
            float v = d.on(id);
            int t = Math.round((oc ? 17 : 22) * (1 + (sl ? .35f : v * .22f))), bx = Math.round(x - t / 2f - 2), by = Math.round(y - t - 13 - v * 2 + (1 - ap) * -60);
            for (int j = 0; j < 3; j++) {
                p.caixa(TINTA, x - 5 + j, y - 1 + j, 10 - j * 2, 1, .55f);
            }
            int borda = sl || v > .5f ? PAPEL : cor;
            p.caixa(TINTA, x - 1, by + t, 3, y - by - t);
            p.caixa(TINTA, bx - 2, by - 2, t + 8, t + 8);
            p.caixa(borda, bx - 1, by - 1, t + 6, t + 6);
            p.caixa(oc ? 0x1E1824 : mist(cor, TINTA, .62f), bx + 1, by + 1, t + 2, t + 2);
            for (int j = 0; j < 5; j++) {
                p.caixa(borda, x - 4 + j, by + t + 5 + j, 9 - j * 2, 1);
            }
            if (oc) {
                a.esc("?", x + .5f, by + t / 2f - 4, PAPEL, 5, 0, 1, true, -1);
            } else {
                a.cabeca(Elenco.de(m.skin()).pele(), bx + 2, by + 2, t, 1);
            }
            if (st == 0) {
                float w = .5f + .5f * sen(q / 240 + k);
                p.caixa(TINTA, bx + t + 1, by - 6, 8, 11);
                p.caixa(mist(cor, BRANCO, w), bx + t + 3, by - 4, 4, 4);
                p.caixa(mist(cor, BRANCO, w), bx + t + 3, by + 1, 4, 2);
            }
            if (st == 2 || st == 3) {
                p.caixa(TINTA, bx + t - 6, by - 6, 17, 14);
                c.visto(bx + t - 3, by - 4, cor);
            }
            if (m.id().equals(Journal.tracked)) {
                p.caixa(VERM, bx - 6, by - 5, 9, 9);
                p.caixa(BRANCO, bx - 3, by - 2, 3, 3);
            }
            if (!sl && (v > .25f || vista[2] > 1.7f)) {
                String n = oc ? "???" : m.lugar();
                float w = p.larg(n) + 16, nx = Math.max(a.x0 + w / 2 + 4, Math.min(a.x1 - w / 2 - 6, x));
                a.placa(nx - w / 2 - 2, y + 3, w, 13, TINTA, .95f, .3f);
                a.esc(n, nx, y + 6.4f, v > .5f ? BRANCO : PAPEL, 3, 0, 1, false, -1);
            }
            d.bota(id, bx - 4, by - 6, t + 12, t + 20, () -> {
                if (sel == m) {
                    volta();
                } else {
                    vai(m);
                }
            });
        }
    }

    private void universos() {
        float x = GW - 8 - a.lado;
        for (int j = 0; j < 3; j++) {
            int i = 2 - j;
            String uni = PathClient.UNIS.get(i), id = "mu_" + i;
            int[] r = Cena.rampa(uni);
            boolean o = u == i;
            List<Mission> l = lista(i);
            int achados = 0;
            for (Mission m : l) {
                achados += estado(m) != 4 ? 1 : 0;
            }
            float v = d.on(id), w = 118, y = 6 + a.fora - (1 - sai(d.tempo(60 + j * 50, 260))) * 50 - pagina * (60 - a.y0);
            x -= w + 3;
            a.placa(x, y, w, 28, o ? r[5] : TINTA, 1, .2f);
            a.placa(x + 2, y + 2, w - 4, 24, o ? mist(r[2], r[3], .5f) : mist(TINTA, r[2], v), 1, .2f);
            if (pagina < .5f) {
                a.cabeca(Elenco.de(MESTRE[i]).pele(), x + 9, y + 4 - v * 2, 20, 1);
                a.esc(tr("caminho." + uni), x + 34, y + 6, BRANCO);
                a.esc(l.isEmpty() ? tr("em_breve") : tr("achados", achados, l.size()), x + 34, y + 16, o ? r[6] : APAG);
                d.bota(id, x, y - 3, w, 32, () -> {
                    if (u != i) {
                        u = i;
                        if (!lista(i).isEmpty()) {
                            ultimo = i;
                        }
                        abre0();
                        a.toca("leque", -11);
                    }
                });
            }
        }
    }

    // Another universe: its map deals itself in again.
    private void abre0() {
        sel = null;
        folha = null;
        d.tab = 0;
        alvo = new float[] {.5f, .43f, minimo()};
        prende();
        vista = alvo.clone();
    }

    private void legenda() {
        float x = 10 + a.lado, y = GH - 20 - a.fora;
        for (int s = 0; s < 5; s++) {
            int n = 0;
            for (Mission m : lista(u)) {
                n += estado(m) == s ? 1 : 0;
            }
            String l = tr("bandeira." + ESTADO[s]) + " " + n;
            float w = p.larg(l) + 24;
            a.placa(x, y, w, 14, TINTA, .92f, .3f);
            p.caixa(COR[s], x + 9, y + 4, 6, 6);
            a.esc(l, x + 20, y + 3.7f, PAPEL);
            x += w + 3;
        }
        a.esc(tr("arraste"), GW - 10 - a.lado, y - 12, PAPEL, 3, 1, 1, false, TINTA);
    }

    // ---------------------------------------------------------------- the page of a mission

    // When it comes back: dawn for the dailies (minutes to the next day), never for the others.
    private static String volta(Mission m, int st) {
        var mc = Minecraft.getInstance();
        long dia = mc.level == null ? 0 : (!m.uni().equals("dragonball") ? mc.level.getDayTime() : mc.level.getGameTime()) % 24000L;
        return st == 2 ? tr("volta_min", (int) Math.ceil((24000 - dia) / 20.0 / 60.0)) : st == 3 ? tr("pra_sempre") : tr(Journal.daily(m) ? "todo_dia" : "uma_vez");
    }

    private static String premio(Journal.Reward r) {
        var s = r.stack();
        return !r.name().isEmpty() ? r.name() : r.id().equals(UiIcons.PODER) ? tr("poder") : s.isEmpty() ? r.id() : s.getHoverName().getString();
    }

    private void folha(Mission m, float q, float t) {
        int st = estado(m), cor = COR[st];
        int[] r = Cena.rampa(m.uni());
        boolean oc = st == 4;
        float x0 = GW - 292 * q;
        for (int y = a.y0; y < a.y1; y++) {
            float x = x0 + (180 - y) * .13f + dente(y, 4) * 1.4f;
            p.caixa(r[5], x - 5, y, 6, 1);
            p.caixa(TINTA, x, y, a.x1 - x + 2, 1);
        }
        for (int y = 196; y < a.y1; y += 6) {
            for (float x = x0 - 4; x < x0 + 96; x += 6) {
                double e = Math.hypot(x - x0 - 34, (y - 320) * .8f);
                if (e < 88) {
                    int k = e < 50 ? 4 : e < 70 ? 3 : 2;
                    p.caixa(r[3], x + (y % 12 != 0 ? 3 : 0), y, k, k);
                }
            }
        }
        X1Arte.Modo mo = Cena.modo(2, oc ? r[4] : PAPEL).tinta(oc ? .95f : 0);
        mo.cor = 0x08050A;
        c.gente(Elenco.de(m.skin()), x0 + 19, 356, 5, 24, oc ? Poses.CALMO : Cena.falando(a.t, .8f), mo);
        float x = x0 + 86, w = 192, y = 12 + a.fora;
        d.etiqueta(tr("bandeira." + ESTADO[st]), x - 6, y, 15, TINTA, cor);
        float v = d.on("mx"), bx = GW - 34 - a.lado;
        a.placa(bx, y - 2, 24, 17, v > .5f ? PAPEL : 0x34282E);
        for (int k = 0; k < 7; k++) {
            p.caixa(v > .5f ? TINTA : PAPEL, bx + 11 + k, y + 3 + k, 2, 1);
            p.caixa(v > .5f ? TINTA : PAPEL, bx + 17 - k, y + 3 + k, 2, 1);
        }
        if (sel != null) {
            d.bota("mx", bx - 2, y - 6, 32, 25, this::volta);
        }
        y += 21;
        List<String> nome = p.quebra(oc ? "???" : m.nome(), w, 6, true);
        for (String s : nome) {
            a.esc(s, x, y, PAPEL, 6, -1, 1, true, -1);
            y += 19;
        }
        y++;
        a.esc(oc ? tr("escondido") : p.cabeLinha(m.quem().isEmpty() ? m.lugar() : m.lugar() + " · " + m.quem(), w, 3, false), x, y, r[6]);
        y += 13;
        if (oc) {
            y += 6;
            y += d.linhas(m.dica().isEmpty() ? tr("explore") : m.dica(), x, y, w, 0xE2D8DE, 4, -1, 14, 1) + 8;
            d.linhas(tr("ache"), x, y, w, APAG);
            return;
        }
        c.pincel(x, y + 2, (int) w - 10, r[4], 3, 6);
        y += 8;
        float pe = 314 - a.fora, prem = pe - 56;
        // the steps say how much room the line it says has
        List<Journal.Step> l = Journal.steps(m);
        List<List<String>> passos = new ArrayList<>();
        float alto = 0;
        for (int i = 0; i < Math.min(4, l.size()); i++) {
            List<String> s = p.quebra(l.get(i).text(), w - 20, 3, false);
            passos.add(s);
            alto += s.size() * 10.5f + 3 + (l.get(i).goal() > 1 ? 10 : 0);
        }
        for (String s : p.cabe(m.fala(), w, Math.max(2, (int) ((prem - 14 - alto - y) / 11.4f)))) {
            a.esc(s, x, y, 0xE2D8DE);
            y += 11.4f;
        }
        y += 7;
        for (int i = 0; i < passos.size(); i++) {
            int n = l.get(i).goal(), k = Journal.progress(m, i);
            boolean ok = st == 3 || st == 2 || k >= n;
            p.caixa(ok ? cor : PAPEL, x, y, 11, 11);
            p.caixa(TINTA, x + 1, y + 1, 9, 9);
            if (ok) {
                c.visto(x + 1, y, cor);
            }
            for (int j = 0; j < passos.get(i).size(); j++) {
                a.esc(passos.get(i).get(j), x + 17, y + 2 + j * 10.5f, ok ? APAG : PAPEL);
            }
            y += passos.get(i).size() * 10.5f + 3;
            if (n > 1) {
                p.caixa(0x3C3038, x + 17, y, 110, 5);
                p.caixa(cor, x + 17, y, 110 * (ok ? 1 : k / (float) n), 5);
                a.esc((ok ? n : k) + "/" + n, x + 133, y - 1, PAPEL);
                y += 10;
            }
        }
        // the prizes, one plate each
        y = prem;
        a.esc(tr("ganha"), x, y, r[6]);
        y += 11;
        int n = Math.min(3, m.rec().size());
        float xr = x, cada = Math.min(80, (206 - 3 * n) / (float) Math.max(1, n));
        Journal.Reward sob = null;
        for (int i = 0; i < n; i++) {
            Journal.Reward o = m.rec().get(i);
            String s = premio(o);
            float larg = Math.max(44, Math.min(cada, p.larg(s) + 12)), vv = d.on("pr_" + i);
            a.placa(xr - 6, y, larg, 36, mist(0x281E24, r[2], vv), 1, .1f);
            c.premio(o.id(), o.stack(), o.n(), xr - 6 + larg / 2 - 6, y + 4, 17, r);
            a.esc(p.cabeLinha(s, larg - 6, 3, false), xr - 4 + larg / 2, y + 25, PAPEL, 3, 0, 1, false, -1);
            if (sel != null) {
                d.bota("pr_" + i, xr - 6, y, larg, 36, null);
            }
            if (d.em.equals("pr_" + i)) {
                sob = o;
            }
            xr += larg + 3;
        }
        // the foot: how far it is and the button that tracks it
        boolean achado = Journal.entry(m.id()).found();
        int[] rumo = achado ? Journal.way(m.id()) : null;
        if (rumo != null) {
            c.seta(x + 7, pe + 13, rumo[1], cor, 1.3f);
            a.esc(rumo[0] + " m", x + 22, pe + 4, PAPEL, 5, -1, 1, false, -1);
        } else {
            a.esc(tr(achado ? "outro_mundo" : "longe"), x, pe + 5, PAPEL);
        }
        a.esc(p.cabeLinha(volta(m, st), rumo != null ? 74 : 96, 3, false), rumo != null ? x + 22 : x, pe + 18, APAG);
        if (achado) {
            boolean ras = m.id().equals(Journal.tracked);
            float bv = d.on("mras"), bw = 100, b = GW - bw - 16 - a.lado;
            a.placa(b + 3, pe + 3, bw, 25, 0);
            a.placa(b, pe, bw, 25, ras ? mist(0x34282E, PAPEL, bv) : mist(r[4], r[6], bv));
            a.esc(tr(ras ? "rastreando" : "rastrear"), b + bw / 2 + 4, pe + 8, ras && bv < .5f ? PAPEL : TINTA, ras ? 4 : 5, 0, 1, !ras, -1);
            if (sel != null) {
                d.bota("mras", b - 2, pe - 2, bw + 10, 30, () -> {
                    Journal.track(ras ? "" : m.id());
                    a.toca(ras ? "clica" : "forca", -8);
                });
            }
        }
        // what the prize under the mouse is
        if (sob != null) {
            String desc = !sob.desc().isEmpty() ? sob.desc() : tr(sob.id().equals(UiIcons.PODER) ? "poder_sub" : Journal.daily(m) ? "toda_vez" : "uma_vez_r");
            List<String> s = p.quebra(desc, 180, 3, false);
            float h = 20 + s.size() * 11, yy = prem - h - 2;
            p.caixa(r[5], x - 8, yy - 1, 202, h + 2);
            p.caixa(TINTA, x - 7, yy, 200, h);
            a.esc(premio(sob) + (sob.n() > 1 ? "  x" + sob.n() : ""), x, yy + 5, r[6], 3, -1, 1, true, -1);
            for (int i = 0; i < s.size(); i++) {
                a.esc(s.get(i), x, yy + 17 + i * 11, PAPEL);
            }
        }
    }
}
