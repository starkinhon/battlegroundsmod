// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Palco.hash;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GH;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.GW;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.OURO;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.dente;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import org.lwjgl.glfw.GLFW;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.Keybinds;
import com.starkinhon.battlegroundsmod.client.PowerHud;
import com.starkinhon.battlegroundsmod.client.SkillIcons;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.client.livro.Poses;
import com.starkinhon.battlegroundsmod.power.Power;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// The page of "Experiência do jogador" (preview exp.js, approved by Stark 2026-12-31): on the left a small stage where the
// player's soul fights and shows at once what each option does; on the right, on torn ink, the options. The screen
// (SoulsSettingsScreen) keeps the options themselves and what they do.
public final class ExpArte {
    // One row: its lang key (title .<key>, description .<key>.desc), the values' keys (.v.<value>, or a number of blocks), and
    // how to read and write the value (its place among them).
    public record Opt(String key, String[] valores, IntSupplier get, IntConsumer set) {
        boolean chave() {
            return valores.length == 2 && valores[0].equals("off");
        }
    }

    // What can be clicked, in the window's GUI pixels (the dev tools look for it by name).
    public record Hit(String id, int x, int y, int w, int h) {
    }

    private record Alvo(String id, float x, float y, float w, float h) {
    }

    private static final int PX = 334, CH = 246, CINZA = 0x3A3034, APAG = 0xA49696, VERDE = 0x5CD05C;
    private static final float BL = 13;
    private static final String[] ABAS = {"tab_perf", "tab_ui", "tab_skills", "tab_world"};
    private static final String[] PRONTOS = {"pre_low", "pre_mid", "pre_max"};
    private static final List<Map<String, Integer>> PRE = List.of(
            Map.ofEntries(Map.entry("quality", 0), Map.entry("shake", 1), Map.entry("impact", 1), Map.entry("shaders", 0), Map.entry("realism", 0), Map.entry("debris", 0), Map.entry("aura", 1),
                    Map.entry("trails", 1), Map.entry("blood", 1), Map.entry("gore", 0), Map.entry("attacklight", 0), Map.entry("attackblend", 0), Map.entry("ultcamera", 1), Map.entry("nightsight", 1), Map.entry("ambient", 0),
                    Map.entry("range", 1), Map.entry("others", 1)),
            Map.ofEntries(Map.entry("quality", 1), Map.entry("shake", 1), Map.entry("impact", 2), Map.entry("shaders", 1), Map.entry("realism", 0), Map.entry("debris", 1), Map.entry("aura", 2),
                    Map.entry("trails", 1), Map.entry("blood", 2), Map.entry("gore", 0), Map.entry("attacklight", 1), Map.entry("attackblend", 1), Map.entry("ultcamera", 1), Map.entry("nightsight", 1), Map.entry("ambient", 1),
                    Map.entry("range", 2), Map.entry("others", 1)),
            Map.ofEntries(Map.entry("quality", 2), Map.entry("shake", 1), Map.entry("impact", 2), Map.entry("shaders", 1), Map.entry("realism", 1), Map.entry("debris", 1), Map.entry("aura", 2),
                    Map.entry("trails", 1), Map.entry("blood", 3), Map.entry("gore", 1), Map.entry("attacklight", 1), Map.entry("attackblend", 1), Map.entry("ultcamera", 1), Map.entry("nightsight", 1), Map.entry("ambient", 1),
                    Map.entry("range", 3), Map.entry("others", 0)));
    private static final Poses.P SOCO = Poses.pose("t -8 -34 0, c 4 26 0, bd -1 22 13, be 7 18 2, pd -4.8 .4 4.4, pe 4.8 .4 -4, sobe 0 -1 0"),
            PUXA = Poses.pose("t -4 30 0, c 2 -22 0, bd -9 21 -5, be 4 21 9, pd -4.4 .4 -3.4, pe 4.4 .4 3.4, sobe 0 -1.2 0"),
            LEVA = Poses.pose("t 24 14 0, c 14 0 0, bd -11 24 -3, be 11 25 -2, pd -3 .6 -1, pe 3.2 1.6 2"),
            VOA = Poses.pose("t -8 0 0, c -4 0 0, bd -8.6 12.4 -1.6, be 8.6 12.4 -1.6, pd -2 .8 -2.4, pe 2 3 -.6"),
            CURA = Poses.pose("t 3 0 0, c 10 0 0, bd -1.4 18.6 6.8, be 1.4 17.4 7, pd -3 .2 .6, pe 3 .2 -.6");
    // the ones that show something else than a blow
    private static final Set<String> SO = Set.of("rpg", "column", "cooldown", "hints", "hints_again", "autotrack", "kanji", "rule_free", "rule_souls", "flight", "reverse");
    // A = the blow leaves, B = it lands (ms of a turn of 2600)
    private static final float A = 700, B = 1000;

    public final List<Hit> hits = new ArrayList<>();
    private final X1Arte a = new X1Arte();
    private final Pincel p = a.p;
    private final List<List<Opt>> abas;
    private final Map<String, Opt> todas = new HashMap<>();
    private final Map<String, Float> liga = new HashMap<>();
    // whether the world's rules can be changed here, and whether the server already said so
    private final BooleanSupplier dono, sabe;
    private final Dono eu;
    private final List<Alvo> alvos = new ArrayList<>();
    private int aba, foco;
    private float focoY, ciclo, te, ta;
    private String sobre = "";
    // the page moved in on windows a little smaller than it
    private int cima, lado;

    public ExpArte(List<List<Opt>> abas, int aba, BooleanSupplier dono, BooleanSupplier sabe) {
        this.abas = abas;
        this.aba = aba;
        this.dono = dono;
        this.sabe = sabe;
        this.eu = Dono.eu();
        abas.forEach(l -> l.forEach(o -> todas.put(o.key, o)));
    }

    public int aba() {
        return aba;
    }

    public void fecha() {
        a.fecha();
    }

    // ---------------------------------------------------------------- words and values

    private static String tr(String k, Object... v) {
        return I18n.get("screen.soulsbattlegrounds.exp." + k, v);
    }

    private static String valor(Opt o, int i) {
        String v = o.valores[i];
        return Character.isDigit(v.charAt(0)) ? tr("blocks", v) : tr("v." + v);
    }

    private int o(String k) {
        Opt q = todas.get(k);
        return q == null ? 0 : Mth.clamp(q.get.getAsInt(), 0, q.valores.length - 1);
    }

    private boolean on(String k) {
        return o(k) > 0;
    }

    private List<Opt> lista() {
        return abas.get(aba);
    }

    private boolean presa() {
        return aba == 3 && !(sabe.getAsBoolean() && dono.getAsBoolean());
    }

    private int pronto() {
        for (int i = 0; i < PRE.size(); i++) {
            if (PRE.get(i).entrySet().stream().allMatch(e -> o(e.getKey()) == e.getValue())) {
                return i;
            }
        }
        return -1;
    }

    // ---------------------------------------------------------------- what the player does

    private void muda(int i, int d) {
        if (i < 0 || i >= lista().size()) {
            return;
        }
        Opt q = lista().get(i);
        if (presa()) {
            a.toca("fecha", -12, .9f);
            return;
        }
        int n = q.valores.length, v = Math.floorMod(o(q.key) + d, n);
        q.set.accept(v);
        ciclo = n == 2 && v == 0 && !q.key.equals("column") ? ciclo : 0;
        a.toca(v > 0 ? "liga" : "fecha", -10);
    }

    private void vaiAba(int n) {
        aba = Math.floorMod(n, 4);
        foco = 0;
        focoY = 0;
        ta = te;
        ciclo = 0;
        a.toca("passa", -9);
    }

    private void foca(int i) {
        i = Math.floorMod(i, lista().size());
        if (i != foco) {
            foco = i;
            ciclo = 0;
            a.toca("passa", -16, 1.2f);
        }
    }

    public boolean clica(int botao) {
        String k = quem();
        if (k.isEmpty() || botao > 1) {
            return false;
        }
        int n = Integer.parseInt(k.substring(k.indexOf(':') + 1));
        if (k.startsWith("op")) {
            foca(n);
            muda(n, botao == 1 ? -1 : 1);
        } else if (k.startsWith("aba")) {
            vaiAba(n);
        } else {
            PRE.get(n).forEach((c, v) -> {
                Opt q = todas.get(c);
                if (q != null && o(c) != v) {
                    q.set.accept(v);
                }
            });
            ciclo = 0;
            a.toca("aco", -8);
        }
        return true;
    }

    public boolean roda(double d) {
        if (d == 0) {
            return false;
        }
        foca(foco + (d < 0 ? 1 : -1));
        return true;
    }

    public boolean tecla(int k) {
        switch (k) {
            case GLFW.GLFW_KEY_DOWN -> foca(foco + 1);
            case GLFW.GLFW_KEY_UP -> foca(foco - 1);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE -> muda(foco, 1);
            case GLFW.GLFW_KEY_LEFT -> muda(foco, -1);
            case GLFW.GLFW_KEY_1, GLFW.GLFW_KEY_2, GLFW.GLFW_KEY_3, GLFW.GLFW_KEY_4 -> vaiAba(k - GLFW.GLFW_KEY_1);
            case GLFW.GLFW_KEY_Q -> vaiAba(aba - 1);
            case GLFW.GLFW_KEY_W -> vaiAba(aba + 1);
            default -> {
                return false;
            }
        }
        return true;
    }

    private String quem() {
        float x = a.mouseX(), y = a.mouseY();
        for (int i = alvos.size() - 1; i >= 0; i--) {
            Alvo q = alvos.get(i);
            if (x >= q.x && x < q.x + q.w && y >= q.y && y < q.y + q.h) {
                return q.id;
            }
        }
        return "";
    }

    private void alvo(String id, float x, float y, float w, float h) {
        alvos.add(new Alvo(id, x, y, w, h));
        float k = (float) (p.S / Minecraft.getInstance().getWindow().getGuiScale());
        hits.add(new Hit(id, Math.round((x + a.OX) * k), Math.round((y + a.OY) * k), Math.round(w * k), Math.round(h * k)));
    }

    // ---------------------------------------------------------------- the page

    private int linhaY() {
        return (aba == 0 ? 66 : 50) + cima;
    }

    private int linhaH() {
        return aba == 0 ? cima > 2 ? 14 : 16 : cima > 2 ? 21 : 23;
    }

    public void desenha(GuiGraphics g) {
        a.mede();
        float d = a.anda();
        te += d;
        ciclo += d;
        focoY += (foco - focoY) * Math.min(1, d * .022f);
        cima = a.fora;
        lado = a.lado;
        // the mouse focuses a row only when it gets to it, so that the arrows keep working under it
        String q = quem();
        if (!q.equals(sobre)) {
            sobre = q;
            if (q.startsWith("op:")) {
                foca(Integer.parseInt(q.substring(3)));
            }
        }
        alvos.clear();
        hits.clear();
        a.comeca(g);
        try {
            palco(g);
            painel();
        } finally {
            a.termina(g);
        }
    }

    private void painel() {
        int[] R = eu.r();
        float e = sai(te / 320), dx = Math.round((1 - e) * 330);
        for (int y = a.y0; y < a.y1; y++) {
            float q = PX - 20 + dx + (GH - y) * .07f + dente(y, 3);
            p.caixa(R[5], q - 3, y, 4, 1);
            p.caixa(TINTA, q, y, a.x1 - q, 1);
        }
        // the tabs
        float ax = PX + 16 + dx, y0 = cima, larg = 0;
        for (String s : ABAS) {
            larg += p.larg(tr(s)) + 19;
        }
        float sobra = Math.min(0, (GW - 4 - lado - PX - 16 - larg) / 4);
        for (int i = 0; i < 4; i++) {
            String t = tr(ABAS[i]);
            float w = p.larg(t) + 15 + sobra;
            boolean on = i == aba, h = sobre.equals("aba:" + i);
            a.placa(ax, y0 + 12 - (on ? 1 : 0), w, 16 + (on ? 1 : 0), on ? R[4] : h ? 0x46363A : 0x2C2125);
            a.esc(t, ax + 9 + sobra / 2, y0 + 16.8f, on ? TINTA : PAPEL);
            alvo("aba:" + i, ax, y0 + 10, w + 4, 20);
            ax += w + 4;
        }
        p.caixa(R[4], PX + 14 + dx, y0 + 29, a.x1 - PX, 1);
        if (aba == 0) {
            int on = pronto();
            float x = PX + 15 + dx, w = 94 - lado / 3f;
            for (int i = 0; i < 3; i++) {
                a.placa(x, y0 + 36, w, 18, i == on ? PAPEL : sobre.equals("pre:" + i) ? 0x544244 : 0x34282C);
                a.esc(tr(PRONTOS[i]), x + w / 2 + 3, y0 + 41, i == on ? TINTA : PAPEL, 3, 0, 1, false, -1);
                alvo("pre:" + i, x, y0 + 35, w + 4, 20);
                x += w + 3;
            }
        }
        // the rows: the plate in the soul's color slides to the one in focus
        int L0 = linhaY(), al = linhaH();
        float ab = te - ta;
        a.placa(PX + 8 + dx, L0 + focoY * al, a.x1 - PX, al, R[3]);
        p.caixa(R[6], PX + 9 + dx, L0 + focoY * al, 3, al);
        List<Opt> l = lista();
        boolean presa = presa();
        for (int i = 0; i < l.size(); i++) {
            Opt o = l.get(i);
            int v = o(o.key), m = al - 11 >> 1, n = o.valores.length;
            float y = L0 + i * al, q = sai((ab - i * 14) / 200), x = PX + 18 + dx + (1 - q) * 50, rx = GW - 12 - lado + (1 - q) * 50;
            boolean on = i == foco, fora = presa || o.key.equals("camera_dist") && !on("camera") || o.key.equals("gore") && !on("blood");
            float s = liga.merge(o.key, (float) v, (velho, novo) -> velho + (novo - velho) * .25f), fim;
            if (o.chave()) {
                float w = 22, sx = rx - w;
                a.placa(sx - 1, y + m, w + 2, 11, on ? TINTA : 0x0A0708);
                a.placa(sx, y + m + 1, w, 9, mist(0x46363A, presa ? CINZA : on ? R[5] : R[4], s));
                a.placa(sx + 1 + s * (w - 11), y + m + 1, 9, 9, s > .5f ? BRANCO : 0xB4A6A4);
                fim = sx;
            } else {
                String t = valor(o, v);
                for (int j = 0; j < n; j++) {
                    a.placa(rx - n * 8 + j * 8, y + m + 2, 6, 7, j <= v && !(v == 0 && o.valores[0].equals("off")) ? on ? BRANCO : R[4] : on ? R[1] : 0x46363A);
                }
                a.esc(t, rx - n * 8 - 7, y + m + 2, on ? BRANCO : R[5], 3, 1, q, false, -1);
                fim = rx - n * 8 - 7 - p.larg(t);
            }
            a.esc(p.cabeLinha(tr(o.key), fim - 6 - x, 3, false), x, y + m + 2, fora ? APAG : on ? BRANCO : PAPEL, 3, -1, q, false, -1);
            alvo("op:" + i, PX + 8, y, GW - PX - 8, al);
        }
        String pe = tr(aba != 3 ? "saved" : !sabe.getAsBoolean() ? "world_wait" : dono.getAsBoolean() ? "world_edit" : "world_locked");
        a.esc(pe, GW - 10 - lado + dx, 348 - cima, APAG, 3, 1, 1, false, -1);
        cabecalho(tr("titulo"), R);
        // what the option does
        Opt o = l.get(foco);
        List<String> ls = p.quebra(tr(o.key + ".desc"), 262, 3, false);
        float h = 22 + ls.size() * 10, y = 352 - cima - h, x = lado - 14 - (1 - sai((te - 160) / 260)) * 320;
        a.placa(Math.min(x, a.x0 - 14), y, 300 + x - Math.min(x, a.x0 - 14), h, TINTA, .94f, .3f);
        p.caixa(R[4], a.x0, y + h - 2, x + 300 - a.x0, 2);
        a.esc(tr(o.key), x + 24, y + 6, R[6], 4, -1, 1, false, -1);
        for (int i = 0; i < ls.size(); i++) {
            a.esc(ls.get(i), x + 24, y + 19 + i * 10, PAPEL);
        }
    }

    private void cabecalho(String t, int[] R) {
        float e = sai((te - 60) / 300), w = p.larg(t, 7, true) + 30, x = lado - (1 - e) * (w + 20), z = a.x0 - 14 - (1 - e) * 20;
        a.placa(Math.min(z, x - 10), cima + 10, x - 10 + w - Math.min(z, x - 10), 28, R[4]);
        a.placa(Math.min(z, x - 13), cima + 8, x - 13 + w - Math.min(z, x - 13), 28, TINTA);
        a.esc(t, x + 10, cima + 13, PAPEL, 7, -1, 1, true, -1);
    }

    // ---------------------------------------------------------------- the stage

    private float sx, sy, zo, bt;
    // what is being painted now: under the fighters or over them
    private boolean frente;

    private float X(float v) {
        return 158 + (v - 158) * zo + sx;
    }

    private float Y(float v) {
        return CH + (v - CH) * zo + sy;
    }

    private void atras(int c, float x, float y, float w, float h, float al) {
        if (!frente) {
            p.caixa(c, x, y, w, h, al);
        }
    }

    private void naFrente(int c, float x, float y, float w, float h, float al) {
        if (frente) {
            p.caixa(c, x, y, w, h, al);
        }
    }

    private void bola(float x, float y, float r, int c, float al) {
        if (frente) {
            Traco.bola(p, x, y, r, c, al);
        }
    }

    private void bloco(float x, float y, float t, int[] R, boolean q, float al) {
        x = Math.round(x);
        y = Math.round(y);
        p.caixa(q ? R[3] : R[2], x, y, t, t, al);
        p.caixa(q ? R[5] : R[3], x, y, t, Math.max(2, t * .24f), al);
        p.caixa(R[1], x + t - 1, y, 1, t, al);
        p.caixa(R[1], x, y + t - 1, t, 1, al);
        if (t > 8) {
            p.caixa(q ? R[4] : R[1], x + 3, y + t * .5f, 2, 2, al);
            p.caixa(R[1], x + t * .6f, y + t * .7f, 2, 1, al);
        }
    }

    private void palco(GuiGraphics g) {
        int[] R = eu.r();
        String k = lista().get(foco).key;
        float q = ciclo % 2600, d = q - B, pt = a.t;
        boolean noite = k.equals("nightsight") || k.equals("rule_kokushibo") && on("rule_kokushibo");
        float sh = d > 0 && d < 420 && on("shake") ? (1 - d / 420) * (o("shake") == 2 ? 9 : 3.5f) : 0;
        sx = sen(a.t * .11f) * sh;
        sy = (float) Math.cos(a.t * .13f) * sh;
        zo = k.equals("camera_dist") ? new float[] {1.22f, 1, .8f}[o("camera_dist")]
                : k.equals("ultcamera") && on("ultcamera") ? 1 - .2f * vai((q - 300) / 500) * (1 - vai((q - 1900) / 500)) : 1;
        bt = BL * zo;
        int w = Math.max(GW, a.x1 - a.x0), h = Math.max(GH, a.y1 - a.y0);
        p.imagem(Traco.campo(p, eu, new Traco.Forma(w, h, 1.25f, 158 - a.x0, 150 - a.y0, 158 - a.x0, 132 - a.y0, 190)), a.x0 - 10 + sx, a.y0 - 10 + sy, w + 20, h + 20, 1);
        float mx = X(88), ex0 = X(232), y1 = Y(196), bx0 = X(112), bx1 = X(222);
        frente = false;
        if (noite) {
            p.caixa(0x06040E, a.x0, a.y0, w, h, k.equals("nightsight") ? on("nightsight") ? .3f : .86f : .62f);
            if (k.equals("rule_kokushibo")) {
                for (int j = -13; j <= 13; j++) {
                    for (int i = -13; i <= 13; i++) {
                        if (Math.hypot(i, j) < 13 && Math.hypot(i + 6, j - 3) > 11.5) {
                            p.caixa(0xFFECBE, 250 + i, 84 + j, 1, 1);
                        }
                    }
                }
            }
        }
        if (k.equals("attacklight") && on("attacklight") && d > -260 && d < 700) {
            float f = d < 0 ? (1 + d / 260) * .4f : (1 - d / 700) * .75f;
            p.caixa(R[6], a.x0, a.y0, w, CH + 8 - a.y0, f * .6f);
            for (int i = 0; i < 13; i++) {
                float an = -Mth.PI * (i + .5f) / 13;
                for (int r = 30; r < 240; r += 3) {
                    p.caixa(BRANCO, X(222) + Mth.cos(an) * r, y1 + Mth.sin(an) * r, 3, 3, f * .4f);
                }
            }
        }
        // the ground
        boolean buraco = on("rule_destruction") && d > 0 && (aba == 0 || k.equals("rule_destruction") || k.equals("rule_blocks"));
        int c0 = Mth.floor((a.x0 - X(158)) / bt) + 11, c1 = Mth.ceil((Math.min(a.x1, PX + 30) - X(158)) / bt) + 12;
        for (int l = 0; Y(CH) + l * bt < a.y1; l++) {
            for (int c = c0; c <= c1; c++) {
                float cc = c - 16.6f, x = X(158) + (c - 12) * bt, y = Y(CH) + l * bt;
                if (buraco && Math.hypot(cc, l * 1.5) < 3.3) {
                    p.caixa(R[1], x, y, bt + 1, bt + 1);
                } else {
                    bloco(x, y, Mth.ceil(bt), R, l == 0 || buraco && l < 3 && Math.hypot(cc, l * 1.5 - 1.5) < 3.3, 1);
                }
            }
        }
        if (k.equals("rule_hurl")) {
            for (int l = 1; l < 7; l++) {
                for (int c = 0; c < 2; c++) {
                    if (!(on("rule_hurl") && d > 170 && l > 1 && l < 6)) {
                        bloco(X(284) + c * bt, Y(CH) - l * bt, Mth.ceil(bt), R, true, 1);
                    }
                }
            }
        }
        if (on("ambient")) {
            for (int i = 0; i < (k.equals("ambient") ? 44 : 14); i++) {
                float v = (pt / 5200 + hash(i, 71)) % 1, x = (hash(i, 72) * 340 + v * 90 + sen(pt / 600 + i) * 8) % 340;
                p.caixa(i % 3 != 0 ? R[6] : R[5], x, v * (CH + 4), i % 2 != 0 ? 3 : 2, 2, .9f);
            }
        }
        // you
        boolean so = SO.contains(k), clash = k.equals("rule_clash"), tele = k.equals("teleport"), aereo = k.equals("rule_aircombat");
        X1Arte.Ficha koku = k.equals("kanji") || k.equals("rule_kokushibo") ? X1Arte.ficha(X1Arte.indice("kokushibo")) : null;
        float at = so || tele || aereo ? -1 : q, y = 0, x = mx, al = 1;
        Poses.P P = Poses.GUARDA.respira(sen(pt / 300) * .6f), G = P;
        if (at >= 0) {
            P = at < A ? Poses.mistura(P, PUXA, vai((at - 250) / 380)) : at < B + 500 ? Poses.mistura(PUXA, SOCO, passa((at - A) / 110, 2)) : Poses.mistura(SOCO, G, vai((at - B - 500) / 350));
        }
        if (k.equals("flight")) {
            if (on("flight")) {
                P = VOA;
                y = (-34 + sen(pt / 420) * 5) * zo;
            } else {
                y = -Math.abs(sen(pt / 420)) * 14 * zo;
            }
        }
        // the air combat: both up there, or (turned off) coming down to fight on the ground
        float desce = aereo ? on(k) ? vai(q / 800) : 0 : 1;
        if (aereo) {
            P = Poses.mistura(VOA, P, desce);
            y = (-34 + sen(pt / 420) * 5) * zo * (1 - desce);
        }
        if (k.equals("reverse") && on("reverse")) {
            P = CURA;
        }
        if (tele && on("teleport")) {
            if (q > 1000 && q < 2200) {
                x = X(188);
                P = Poses.mistura(PUXA, SOCO, passa((q - 1090) / 110, 2));
            }
            if (q > 900 && q < 1000) {
                al = .4f;
            }
        } else if (tele) {
            x = mx + vai(q % 1300 / 1300) * 44 * zo;
            P = Poses.mistura(PUXA, SOCO, .5f + .5f * sen(q / 70));
        }
        int au = k.equals("aura") || aba == 0 || aba == 3 ? o("aura") : 0;
        if (au > 0) {
            Traco.fogo(p::caixa, x, Y(CH) + 3 + y, (au == 2 ? 44 : 30) * zo, (au == 2 ? 146 : 92) * zo, R, pt, au == 2 ? .95f : .5f);
        }
        Traco.sombra(p, x, Y(CH) + 2, 22 * zo);
        // the training dummy
        float ix = ex0, iy = 0, br = 0;
        Poses.P IP = Poses.mistura(Poses.GUARDA, PUXA, .04f + .03f * sen(pt / 340));
        if (aereo) {
            IP = Poses.mistura(VOA, IP, desce);
            iy = (-34 + sen(pt / 420 + 2) * 5) * zo * (1 - desce);
        }
        boolean acerto = at >= 0 && !clash && !k.equals("rule_bots");
        if (acerto && d > 0) {
            IP = Poses.mistura(LEVA, Poses.GUARDA, vai((d - 900) / 500));
            if (k.equals("rule_hurl")) {
                ix += sai(d / 320) * (on("rule_hurl") ? 92 : 34) * zo * (1 - vai((d - 1200) / 380));
                iy = -20 * sen(lim(d / 420) * Math.PI);
            } else {
                ix += sai(d / 450) * 16 * zo * (1 - vai((d - 900) / 500));
            }
            br = d < 90 ? .95f : 0;
        }
        if (tele && on("teleport") && q > 1180 && q < 1900) {
            IP = LEVA;
            br = q < 1270 ? .9f : 0;
        }
        if (k.equals("rule_bots") && on("rule_bots")) {
            IP = Poses.mistura(PUXA, SOCO, .5f + .5f * sen(pt / 150));
            ix = X(200) + sen(pt / 210) * 40;
            iy = -Math.abs(sen(pt / 170)) * 30;
        }
        X1Arte.Ficha ele = X1Arte.ficha(X1Arte.indice(eu.id().equals("madara") ? "gojo" : "madara"));
        if (k.equals("others")) {
            boolean leve = on("others");
            Traco.fogo(p::caixa, ix, Y(CH) + 3, (leve ? 30 : 44) * zo, (leve ? 84 : 146) * zo, ele.r(), pt, leve ? .5f : .95f);
        }
        if (!so) {
            Traco.sombra(p, ix, Y(CH) + 2, 22 * zo);
        }
        golpe(k, q, d, x, y, y1, acerto, R, ele.r());
        if (acerto && d > 0 && k.equals("impact") && on("impact") && d < (o("impact") == 2 ? 150 : 90)) {
            boolean forte = o("impact") == 2, inv = forte && (int) (d / 50) % 2 == 1;
            p.caixa(inv ? BRANCO : 0, a.x0, a.y0, w, h, forte ? 1 : .55f);
            for (int i = 0; i < 34; i++) {
                float an = i / 34f * Mth.TWO_PI + hash(i, 2) * .1f;
                for (float r = 40 + hash(i, 4) * 30; r < 330; r += 4) {
                    p.caixa(inv ? 0 : BRANCO, X(226) + Mth.cos(an) * r, y1 + Mth.sin(an) * r, 1 + r / 60, 1 + r / 60, forte ? 1 : .5f);
                }
            }
        }
        float esc = 9.4f / 3 * zo;
        if (!so) {
            X1Arte.Modo m = new X1Arte.Modo().tinta(br);
            m.cor = BRANCO;
            m.contorno = k.equals("others") && !on("others") ? 1 : 0;
            a.lutador(ele.pele(), ele.slim(), ele.id(), "", ele.r(), 0, ix, Y(CH) + 3 + iy, esc, -62, IP, m);
        }
        X1Arte.Modo m = new X1Arte.Modo().a(al).tinta(k.equals("reverse") && on("reverse") ? .12f + .12f * sen(pt / 160) : 0);
        m.cor = VERDE;
        m.contorno = au == 2 ? 1 : 0;
        m.corContorno = R[6];
        a.lutador(koku == null ? eu.pele() : koku.pele(), koku == null ? eu.slim() : koku.slim(), koku == null ? eu.id() : koku.id(), "", R, 0, x, Y(CH) + 3 + y, esc, 62, P, m);
        frente = true;
        if (tele && on("teleport") && q > 1000 && q < 1220) {
            for (int j = 0; j < 16; j++) {
                p.caixa(j % 2 != 0 ? R[6] : BRANCO, mx - 14 + hash(j, 4) * 28, Y(CH) - 8 - j * 6, 14 * (1 - (q - 1000) / 220), 2);
            }
        }
        golpe(k, q, d, x, y, y1, acerto, R, ele.r());
        extras(g, k, R, q, pt, mx, y);
    }

    // The blow: a ball of energy, the wake of a blade or two powers meeting. Called twice, under and over the fighters.
    private void golpe(String k, float q, float d, float x, float y, float y1, boolean acerto, int[] R, int[] dele) {
        float bx0 = X(112), bx1 = X(222), mx = X(88), pt = a.t;
        if (k.equals("trails")) {
            if (frente && on("trails") && q > A && q < B + 260) {
                float v = lim((q - A) / 200), f = 1 - lim((q - B) / 260);
                for (int i = 0; i < 46 * v; i++) {
                    float an = -1.9f + i / 46f * 2.9f;
                    for (int r = 0; r < 13; r++) {
                        float rr = (62 - r * 1.6f) * zo;
                        p.caixa(r < 2 ? BRANCO : r < 6 ? R[6] : R[5], mx + 6 + Mth.cos(an) * rr * 1.12f, y1 + Mth.sin(an) * rr, 3, 3, f * (1 - r / 16f) * (.3f + .7f * i / 46));
                    }
                }
            }
        } else if (k.equals("attackblend")) {
            // a blade of yours going into the smoke of somebody else's blow: whole on top of it, or lost in it
            if (!frente) {
                return;
            }
            float cx = X(226), v = lim((q - A) / 520), some = 1 - lim((q - 2000) / 400);
            for (int i = 0; i < 26; i++) {
                float an = hash(i, 31) * Mth.TWO_PI, r = (14 + hash(i, 32) * 26) * zo, s = sen(pt / 700 + i) * 2;
                bola(cx + Mth.cos(an) * r * 1.15f, y1 - 6 + Mth.sin(an) * r + s, (13 + hash(i, 33) * 9) * zo, i % 5 == 0 ? dele[4] : i % 2 == 0 ? 0x5A4E48 : 0x786A60, 1);
            }
            if (q > A) {
                float ox = mix(bx0 - 40 * zo, X(178), sai(v));
                for (int i = -40; i <= 40; i++) {
                    float an = i / 40f * 1.25f, gr = 11 * (1 - Math.abs(i) / 41f);
                    for (int r = 0; r < gr; r += 2) {
                        float px = ox + Mth.cos(an) * (52 - r) * zo, py = y1 - 6 + Mth.sin(an) * (52 - r) * zo, dentro = lim((52 * zo - (float) Math.hypot(px - cx, py - y1 + 6)) / (16 * zo));
                        p.caixa(r < 3 ? BRANCO : r < 7 ? R[6] : R[5], px, py, 3, 3, some * (on("attackblend") ? 1 - .87f * dentro : 1));
                    }
                }
            }
        } else if (k.equals("rule_clash")) {
            if (!frente || q <= 400 || q >= 2300) {
                return;
            }
            boolean on = on("rule_clash");
            for (int n = 0; n < 2; n++) {
                float de = n == 0 ? bx0 : X(210), fim = on ? X(160) : n == 0 ? X(214) : X(106), l = mix(de, fim, lim((q - 400) / (on ? 400 : 900))), y2 = on ? 0 : n == 0 ? -9 : 9;
                int[] rr = n == 0 ? R : dele;
                for (int i = -9; i <= 9; i++) {
                    int c = Math.abs(i);
                    p.caixa(c < 3 ? BRANCO : c < 6 ? rr[6] : rr[4], Math.min(de, l), y1 + y2 + i * (.8f + .2f * sen(pt / 40)), Math.abs(l - de), 1);
                }
            }
            if (on && q > 800) {
                float b = 9 + sen(pt / 40) * 3;
                bola(X(160), y1, b * 2, R[5], .5f);
                bola(X(160), y1, b * 1.3f, BRANCO, 1);
                for (int i = 0; i < 3; i++) {
                    Traco.estalo(p, X(160), y1, (pt / 260 + i / 3f) % 1, R, 1.3f);
                }
            }
        } else if (acerto) {
            if (q > 300 && q < A) {
                bola(mx + 4, y1 - 8, 2 + 6 * lim((q - 300) / 400), BRANCO, 1);
            }
            if (q >= A && q < B) {
                float v = (q - A) / (B - A);
                for (int i = 9; i >= 0; i--) {
                    bola(mix(bx0, bx1, Math.max(0, v - i * .05f)), y1, (11 - i) * zo, i > 6 ? R[4] : i > 2 ? R[5] : R[6], i > 0 ? .4f : 1);
                }
                bola(mix(bx0, bx1, v), y1, 7 * zo, BRANCO, 1);
            }
        }
        if (acerto && d > 0 && !k.equals("trails")) {
            explode(d, X(226), y1, R, zo);
        }
    }

    private void explode(float d, float x, float y, int[] R, float z) {
        int q = o("quality"), n = new int[] {9, 18, 34}[q];
        float v = lim(d / 640), t = d / 1000;
        if (on("shaders") && d < 460) {
            float r = sai(d / 460) * 92 * z, f = 1 - d / 460;
            for (int i = 0; i < 200; i++) {
                float an = i / 200f * Mth.TWO_PI, o = sen(an * 9 + d * .02f) * 2;
                naFrente(BRANCO, x + Mth.cos(an) * (r + o), y + Mth.sin(an) * (r + o) * .86f, 2, 2, f);
                naFrente(R[6], x + Mth.cos(an) * (r - 5 + o), y + Mth.sin(an) * (r - 5 + o) * .86f, 3, 3, f * .45f);
            }
            bola(x, y, r * .7f, R[6], f * .16f);
        }
        if (d < 300) {
            bola(x, y, (1 - v) * 30 * z, R[5], .8f);
            bola(x, y, (1 - v) * 19 * z, BRANCO, 1);
        }
        for (int i = 0; i < n && v < 1; i++) {
            float an = hash(i, 11) * Mth.TWO_PI, r = sai(v) * 78 * (.4f + hash(i, 12) * .8f) * z, s = (q == 2 ? 2 : 3) + (1 - v) * 3 * hash(i, 13);
            naFrente(i % 3 != 0 ? R[5] : BRANCO, x + Mth.cos(an) * r, y + Mth.sin(an) * r + v * v * 16, s, s, 1 - v * .7f);
        }
        if (on("realism") && !frente) {
            for (int i = 0; i < 26; i++) {
                float f = lim((d - i * 18) / 1300);
                if (f <= 0 || f >= 1) {
                    continue;
                }
                float cx = x + (hash(i, 21) - .5f) * 62 * z + f * 14, cy = y + 34 * z - f * 96 * z - hash(i, 22) * 14, r = (5 + f * 17) * z, b = 1 - f;
                int claro = mist(0x786C70, R[6], b * .7f), escuro = mist(0x342C32, R[4], b * .7f);
                for (float j = -r; j < r; j += 2) {
                    for (float c = -r; c < r; c += 2) {
                        if (Math.hypot(c, j) / r + (hash((int) c >> 1, (int) j >> 1, i) - .5f) * .5f < .9f) {
                            p.caixa(j < -r * .25f ? claro : escuro, cx + c, cy + j, 2, 2, b * .8f);
                        }
                    }
                }
            }
        }
        if (on("rule_destruction") && !frente) {
            boolean muito = on("debris"), de = on("rule_blocks");
            for (int i = 0; i < (muito ? 16 : 5) && d < (muito ? 1500 : 800); i++) {
                float X = x + (hash(i, 31) - .35f) * 130 * t * z, Y = CH - 4 + (-(120 + hash(i, 32) * 130) * t + 190 * t * t) * z, s = de ? (5 + hash(i, 33) * 7) * z : 3;
                if (Y < CH + 60) {
                    bloco(X, Y, Math.round(s), R, true, de ? 1 : .9f);
                }
            }
        }
        if (on("blood") && frente) {
            for (int i = 0; i < new int[] {0, 7, 18, 36}[o("blood")]; i++) {
                float X = x + (hash(i, 41) * 120 - 10) * t * 1.4f * z, Y = y + (-(hash(i, 42) * 110) * t + 260 * t * t) * z, s = 2 + (int) (hash(i, 43) * 2);
                if (Y < CH + 2) {
                    p.caixa(i % 3 != 0 ? 0xBE121E : 0xEE3438, X, Y, s, s);
                } else if (d < 2000) {
                    p.caixa(0x960E1A, X, CH + 1, s + 2, 1, 1 - d / 2000);
                }
            }
            if (on("gore")) {
                for (int i = 0; i < 9; i++) {
                    float X = x + (hash(i, 51) * 90 - 10) * t * z, Y = Math.min(CH - 2, y + (-(60 + hash(i, 52) * 90) * t + 230 * t * t) * z);
                    p.caixa(0x780C18, X, Y, 5, 4);
                    p.caixa(0xD6464A, X + 1, Y, 3, 2);
                }
            }
        }
    }

    private Power alma() {
        return X1Arte.ficha(eu.ficha() < 0 ? X1Arte.indice("gojo") : eu.ficha()).alma().power();
    }

    private void icone(Power w, int slot, float x, float y, float t, boolean apagado, float de) {
        ResourceLocation im = SkillIcons.icon(w, slot);
        if (im == null) {
            p.caixa(apagado ? 0x1C1618 : eu.r()[2], x, y + t * de, t, t * (1 - de));
        } else {
            p.imagem(apagado ? Traco.cinza(p, im) : im, x, y + t * de, t, t * (1 - de), 0, de, 1, 1, BRANCO, 1);
        }
    }

    // What is not a blow: the option in focus, drawn.
    private void extras(GuiGraphics g, String k, int[] R, float q, float pt, float mx, float y) {
        switch (k) {
            case "range" -> {
                int n = new int[] {4, 8, 14, 20}[o("range")];
                for (int i = 0; i < 20; i++) {
                    float x = 34 + i * 13, h = 5 + 3 * sen(pt / 160 + i);
                    p.caixa(TINTA, x - 1, CH - 3, 8, 7);
                    p.caixa(i < n ? R[5] : CINZA, x, CH - 2, 6, 5);
                    if (i < n) {
                        p.caixa(R[6], x + 1, CH - 3 - h, 3, h);
                    }
                }
            }
            case "column", "cooldown" -> {
                Power w = alma();
                List<Integer> s = w.slots();
                float t = k.equals("column") && on("column") ? 25 : 33, z = s.size() > 5 ? .85f : 1, y0 = s.size() * (t + 7) * z > 176 ? 48 + cima : 60 + cima;
                t *= z;
                for (int j = 0; j < s.size(); j++) {
                    float x = 262, Y = y0 + j * (t + 7), cd = k.equals("cooldown") || j % 2 == 1 ? lim(1 - (q / 2600 + j * .23f) % 1) : 0;
                    p.caixa(TINTA, x - 3, Y - 3, t + 6, t + 6);
                    p.caixa(cd > 0 ? R[2] : R[4], x - 2, Y - 2, t + 4, t + 4);
                    icone(w, s.get(j), x, Y, t, cd > 0, 0);
                    if (cd > 0) {
                        icone(w, s.get(j), x, Y, t, false, Math.round(cd * 39) / 39f);
                        if (on("cooldown")) {
                            a.esc(String.format(Locale.ROOT, "%.1f", cd * 9), x + t / 2, Y + t / 2 - 6, BRANCO, 5, 0, 1, true, TINTA);
                        }
                    }
                    a.placa(x - 19, Y + t / 2 - 7, 15, 14, PAPEL, 1, .2f);
                    a.esc(PowerHud.shortKey(Keybinds.forSlot(w, s.get(j)).getTranslatedKeyMessage().getString()), x - 9.5f, Y + t / 2 - 3.8f, TINTA, 3, 0, 1, true, -1);
                }
            }
            case "rpg" -> {
                float d = q - 900, max = 1755, v = d < 0 ? 1 : d < 1500 ? .55f : .55f + .45f * lim((d - 1500) / 200), r = d < 0 ? 1 : Math.max(v, 1 - Math.max(0, d - 420) / 700 * .45f);
                HudArte.Corpo c = new HudArte.Corpo(max * v, max * r, max, 0, .85f, .6f, 1, d < 0 ? 9999 : d, d > 0 && d < 260 ? sen(q * .09f) * 3 * (1 - d / 260) : 0, 0);
                if (on("rpg")) {
                    HudArte.rpg(a, 67, 88, c, 0);
                } else {
                    HudArte.minecraft(a, g, 88, 84, c);
                }
            }
            case "hints", "hints_again" -> {
                if (on(k)) {
                    String t = tr("demo_hint");
                    float b = sen(pt / 420) * 2, w = p.larg(t) + 16;
                    a.placa(mx - 34, 96 + b, w, 18, PAPEL);
                    for (int j = 0; j < 7; j++) {
                        p.caixa(PAPEL, mx + 8 - j * .6f, 114 + b + j, 8 - j, 1);
                    }
                    a.esc(t, mx - 22, 101.6f + b, TINTA);
                }
            }
            case "autotrack" -> {
                if (on(k)) {
                    float x = lado - (1 - sai(q / 320)) * 180, w = Math.max(168, Math.max(p.larg(tr("demo_track")), p.larg(tr("demo_track2"))) + 34);
                    a.placa(x - 8, 62, w, 30, TINTA);
                    p.caixa(R[4], a.x0, 62, Math.max(0, x + 3 - a.x0), 30);
                    a.esc(tr("demo_track"), x + 12, 67, PAPEL);
                    a.esc(tr("demo_track2"), x + 12, 79, R[5]);
                }
            }
            case "kanji" -> {
                Traco.rotulo(a, tr("demo_moon"), X(158), 70, 4, 0, PAPEL, TINTA);
                if (on(k)) {
                    for (float[] o : new float[][] {{-2, 0}, {2, 0}, {0, 2}, {0, -2}, {0, 0}}) {
                        pincelada("壱ノ型", X(158) + o[0], 98 + o[1], 42, o[0] == 0 && o[1] == 0 ? X1Arte.ficha(X1Arte.indice("kokushibo")).r()[6] : TINTA);
                    }
                }
            }
            case "camera" -> {
                boolean on = on(k);
                Traco.rotulo(a, tr(on ? "demo_cam_on" : "demo_cam_off"), 158, 66, 4, 0, PAPEL, TINTA);
                float x = on ? 38 : 32, Y = on ? 150 : 166;
                p.caixa(TINTA, x - 1, Y - 1, 19, 12);
                p.caixa(PAPEL, x, Y, 17, 9);
                p.caixa(PAPEL, x + 17, Y + 2, 5, 5);
                for (int i = 0; i < 20; i++) {
                    if ((i + (int) (pt / 90)) % 3 != 0) {
                        p.caixa(PAPEL, x + 24 + i * 9, Y + 4 + (on ? i * .6f : 0), 4, 1, .8f);
                    }
                }
            }
            case "reverse" -> {
                for (int i = 0; i < 18 && on(k); i++) {
                    float v = (pt / 1300 + hash(i, 61)) % 1, x = mx - 26 + hash(i, 62) * 52, Y = CH - v * 110;
                    int s = i % 3 != 0 ? 3 : 5;
                    p.caixa(0x8CFF96, x - s, Y, s * 2 + 1, 1, 1 - v);
                    p.caixa(0x8CFF96, x, Y - s, 1, s * 2 + 1, 1 - v);
                }
            }
            case "flight" -> {
                for (int i = 0; i < 10 && on(k); i++) {
                    float v = (pt / 700 + i / 10f) % 1;
                    p.caixa(BRANCO, mx - 18 + hash(i, 63) * 36, CH + y - 4 + v * 36, 2, 6 * (1 - v), .8f * (1 - v));
                }
            }
            case "rule_aircombat" -> {
                for (int i = 0; i < 20 && !on(k); i++) {
                    float v = (pt / 700 + i / 20f) % 1, x = i % 2 == 0 ? mx : X(232);
                    p.caixa(BRANCO, x - 18 + hash(i, 63) * 36, CH - 38 + v * 36, 2, 6 * (1 - v), .8f * (1 - v));
                }
            }
            case "rule_tier0" -> {
                for (int i = 0; i < 2; i++) {
                    Traco.rotulo(a, "Tier " + (on(k) ? 0 : i == 0 ? 3 : 5), i == 0 ? mx : X(232), Y(CH) - 122 * zo, 4, 0, on(k) ? TINTA : PAPEL, on(k) ? OURO : TINTA);
                }
            }
            case "rule_souls" -> {
                for (int i = 0; i < 3 && on(k); i++) {
                    int[] c = X1Arte.ficha((i * 3 + 2) % 14).r();
                    float x = new float[] {70, 158, 206}[i], Y = 104 + sen(pt / 400 + i * 2) * 4;
                    for (int j = -11; j <= 11; j++) {
                        float w = 8 - Math.abs(j) * .7f;
                        p.caixa(TINTA, x - w - 1, Y + j, w * 2 + 2, 1);
                        p.caixa(c[4], x - w, Y + j, w * 2, 1);
                        p.caixa(c[6], x - w, Y + j, w * .8f, 1);
                    }
                }
            }
            case "rule_free" -> {
                Power w = alma();
                List<Integer> s = w.slots();
                for (int j = 0; j < Math.min(4, s.size()); j++) {
                    float x = 78 + j * 42, Y = 78;
                    boolean preso = !on(k) && j > 0;
                    p.caixa(TINTA, x - 3, Y - 3, 36, 36);
                    p.caixa(on(k) ? R[5] : CINZA, x - 2, Y - 2, 34, 34);
                    icone(w, s.get(j), x, Y, 30, preso, 0);
                    if (preso) {
                        p.caixa(TINTA, x + 7, Y + 12, 16, 13);
                        p.caixa(OURO, x + 8, Y + 13, 14, 11);
                        p.caixa(OURO, x + 10, Y + 7, 2, 6);
                        p.caixa(OURO, x + 18, Y + 7, 2, 6);
                        p.caixa(OURO, x + 10, Y + 6, 10, 2);
                        p.caixa(TINTA, x + 14, Y + 17, 2, 4);
                    }
                }
            }
            default -> {
            }
        }
    }

    private static final Style KANJI = Style.EMPTY.withFont(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "kanji"));

    // Kanji of the font of the forms (client/FormKanji), em units high, centered.
    private void pincelada(String s, float x, float y, float em, int c) {
        p.solta();
        Font f = Minecraft.getInstance().font;
        Component t = Component.literal(s).withStyle(KANJI);
        var letras = Minecraft.getInstance().renderBuffers().bufferSource();
        float k = em / 11;
        p.ps.pushPose();
        p.ps.translate(x - f.width(t) * k / 2, y, 0);
        p.ps.scale(k, k, 1);
        f.drawInBatch(t, 0, 0, 0xFF000000 | c, false, p.ps.last().pose(), letras, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        letras.endBatch();
        p.ps.popPose();
    }
}
