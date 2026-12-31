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
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.mix;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.vai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;
import com.starkinhon.battlegroundsmod.client.Keybinds;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

// Makima's C held (forja/makima-fantoche): her control panel is her eye (preview makima.js, approved by Stark 2026-12-31), open
// over the world that goes on. The outer ring of the iris holds the mobs she keeps, each one shown as itself: a click picks one
// (as many as there is room for), letting go of C sends the ones picked (or the one under the mouse). The inner ring holds the
// ones out, chained to the pupil, her mobs and the souls of her V (gold): a click calls one back into her shadow, the right
// button opens its orders (attack her target, follow her, hold its spot, fight freely, call back, let go). The pupil: a click
// calls them all back, the right button sends them all at her target.
public final class MakimaWheel extends Folha {
    private static final int MAX_OUT = 3, MAX_STOCK = 9, CX = 320, CY = 176;
    // Orders (power/powers/makima/Puppets: A_*), and the state each one leaves (Puppets: FREE, ATTACK, FOLLOW, STAY).
    private static final int A_BACK = 0, A_ATTACK = 1, A_FOLLOW = 2, A_STAY = 3, A_FREE = 4, A_LET_GO = 5, A_ALL_BACK = 6, A_ALL_ATTACK = 7;
    private static final int[] MENU = {A_ATTACK, A_FOLLOW, A_STAY, A_FREE, A_BACK, A_LET_GO};

    private static final class Out {
        final int id, kind;
        int order;
        final String type, name;

        Out(int id, int kind, int order, String type, String name) {
            this.id = id;
            this.kind = kind;
            this.order = order;
            this.type = type;
            this.name = name;
        }
    }

    // A body to be drawn: its feet and how tall it stands, in units.
    private record Corpo(LivingEntity e, float x, float y, float h) {
    }

    private final List<String> names = new ArrayList<>(), types = new ArrayList<>();
    private final List<Out> outs = new ArrayList<>();
    private final Map<String, LivingEntity> bodies = new HashMap<>();
    private final TreeSet<Integer> picked = new TreeSet<>();
    // The orders menu of one out (its id, -1 closed) and where it opens.
    private int menuId = -1;
    private float menuX, menuY;
    private int age;
    private boolean sent;
    // ms since it began to close, -1 = open
    private float fecha = -1;
    private Pincel.Alvo janela, vulto;
    private GuiGraphics g;

    public MakimaWheel(int out, List<String> entries) {
        super(Component.translatable("gui.soulsbattlegrounds.makima.fantoches"));
        for (String e : entries) {
            if (e.startsWith("@")) {
                String[] p = e.substring(1).split("\\|", 5);
                if (p.length == 5) {
                    try {
                        outs.add(new Out(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), p[3], p[4]));
                    } catch (NumberFormatException ignored) {
                        // A line that isn't one of hers.
                    }
                }
                continue;
            }
            int bar = e.lastIndexOf('|');
            names.add(bar < 0 ? e : e.substring(0, bar));
            types.add(bar < 0 ? "" : e.substring(bar + 1));
        }
    }

    private static String tr(String k, Object... v) {
        return I18n.get("gui.soulsbattlegrounds.makima." + k, v);
    }

    // Room for more mobs out (souls don't count).
    private int room() {
        return Math.max(0, MAX_OUT - (int) outs.stream().filter(o -> o.kind == 0).count());
    }

    // ---------------------------------------------------------------- what it does

    @Override
    public void tick() {
        age++;
        // Letting go of C sends them (the key is read from the window: a screen eats the key's own release). With an
        // orders menu open it waits for the choice.
        var key = Keybinds.ABILITIES.get(2).getKey();
        long w = Minecraft.getInstance().getWindow().getWindow();
        boolean down = key.getType() == InputConstants.Type.MOUSE ? GLFW.glfwGetMouseButton(w, key.getValue()) == 1 : InputConstants.isKeyDown(w, key.getValue());
        if (age > 2 && !down && menuId < 0) {
            send();
        }
    }

    private void send() {
        if (sent) {
            return;
        }
        sent = true;
        if (picked.isEmpty() && em.startsWith("g:") && room() > 0) {
            picked.add(Integer.parseInt(em.substring(2)));
        }
        // Highest first: the server takes each one out of the list as it rises, so the lower ones keep their place.
        for (int i : picked.descendingSet()) {
            PacketDistributor.sendToServer(new ModPayloads.MkPick(i));
        }
        a.toca(picked.isEmpty() ? "fecha" : "forca", -7);
        fecha = 0;
    }

    private void order(int action, int id) {
        PacketDistributor.sendToServer(new ModPayloads.MkOrder(action, id));
    }

    // Called back into her shadow: it leaves the inner ring and (a mob) joins the kept ones at the end, as on the server.
    private void callBack(Out o) {
        outs.remove(o);
        if (o.kind == 0 && names.size() < MAX_STOCK) {
            names.add(o.name);
            types.add(o.type);
        }
    }

    private void escolhe(int i) {
        if (!picked.remove(i)) {
            if (picked.size() >= room()) {
                a.toca("tranca", -10);
                return;
            }
            picked.add(i);
        }
        a.toca("clica", -9);
    }

    private void manda(Out o, int action) {
        menuId = -1;
        order(action, o.id);
        if (action == A_BACK) {
            callBack(o);
            a.toca("puxa", -8);
        } else if (action == A_LET_GO) {
            outs.remove(o);
            a.toca("solta", -7);
        } else {
            o.order = action == A_FREE ? 0 : action;
            a.toca("clica", -7);
        }
    }

    private void todos(boolean atacam) {
        if (outs.isEmpty()) {
            return;
        }
        order(atacam ? A_ALL_ATTACK : A_ALL_BACK, -1);
        a.toca(atacam ? "aco" : "puxa", -8);
        if (atacam) {
            outs.forEach(o -> o.order = 1);
            avisa(tr("todos_atacam"));
        } else {
            new ArrayList<>(outs).forEach(this::callBack);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (sent) {
            return true;
        }
        boolean aberto = menuId >= 0;
        super.mouseClicked(mx, my, button);
        if (aberto) {
            // A click anywhere closes the menu.
            menuId = -1;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int k, int scan, int mods) {
        if (k == GLFW.GLFW_KEY_ESCAPE) {
            if (menuId >= 0) {
                menuId = -1;
            } else if (!sent) {
                sent = true;
                a.toca("fecha", -7);
                fecha = 0;
            }
            return true;
        }
        return super.keyPressed(k, scan, mods);
    }

    // The iris is read by its rings and slices, not by boxes: aiming only takes a direction.
    @Override
    protected String sob(float x, float y) {
        if (menuId >= 0) {
            return null;
        }
        float dx = x - CX, dy = y - CY, d = Mth.sqrt(dx * dx + dy * dy);
        double an = (Math.atan2(dy, dx) / (Math.PI * 2) + 1.25) % 1;
        int n = names.size(), no = outs.size();
        if (sent || d > 158) {
            return "";
        }
        if (no > 0 && d <= 26) {
            return "meio";
        }
        if (no > 0 && d < 86) {
            return "f:" + (int) Math.round(an * no) % no;
        }
        return n > 0 && d > (no > 0 ? 86 : 26) ? "g:" + (int) Math.round(an * n) % n : "";
    }

    // ---------------------------------------------------------------- the eye

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        this.g = g;
        super.render(g, mx, my, partial);
        if (fecha > 160) {
            onClose();
        }
    }

    @Override
    protected void passo(float d) {
        if (fecha >= 0) {
            fecha += d;
        }
    }

    @Override
    public void removed() {
        solta();
        super.removed();
    }

    private void solta() {
        if (janela != null) {
            janela.apaga();
            vulto.apaga();
            janela = vulto = null;
        }
    }

    private void anel(float r0, float r1, int c, float al) {
        for (int y = Mth.floor(-r1); y <= r1; y++) {
            float o = Mth.sqrt(Math.max(0, r1 * r1 - y * y)), i = Math.abs(y) < r0 ? Mth.sqrt(r0 * r0 - y * y) : 0;
            p.caixa(c, CX - o, CY + y, o - i, 1, al);
            p.caixa(c, CX + i, CY + y, o - i, 1, al);
        }
    }

    // A chain, link by link.
    private void corrente(float x0, float y0, float x1, float y1, int c) {
        int n = Math.max(1, (int) (Math.hypot(x1 - x0, y1 - y0) / 7));
        for (int k = 0; k < n; k++) {
            float u = (k + .5f) / n, x = mix(x0, x1, u), y = mix(y0, y1, u) + sen(u * Math.PI) * 3;
            if (k % 2 == 1) {
                p.caixa(TINTA, x - 3, y - 2, 7, 5);
                p.caixa(c, x - 2, y - 1, 5, 3);
                p.caixa(TINTA, x - 1, y, 3, 1);
            } else {
                p.caixa(TINTA, x - 2, y - 1, 5, 3);
                p.caixa(mist(c, BRANCO, .35f), x - 1, y, 3, 1);
            }
        }
    }

    private void disco(float x, float y, int r, int c, float al) {
        for (int j = -r; j <= r; j++) {
            float l = Mth.sqrt(r * r - j * j);
            p.caixa(c, x - l, y + j, l * 2, 1, al);
        }
    }

    private void rotulo(String t, float x, float y, int c) {
        float w = p.larg(t) + 12;
        a.placa(x - w / 2 - 2, y, w, 12, TINTA, .95f, .3f);
        a.esc(t, x + 1, y + 2.4f, c, 3, 0, 1, false, -1);
    }

    @Override
    protected void pagina() {
        int[] R = SANGUE, O = DOURADO;
        float ab = fecha >= 0 ? 1 - vai(lim(fecha / 160)) : passa(te / 330, 1.15f);
        // the eyelids: the world stays in sight between them
        float meia = (a.x1 - a.x0) / 2f + 25;
        for (int x = a.x0 & ~1; x < a.x1; x += 2) {
            float u = (x - 320) / meia, h = Math.max(0, Mth.sqrt(Math.max(0, 1 - u * u * .93f)) * 176 - 10) * Mth.clamp(ab, 0, 1.06f), t = CY - h + dente(x, 3) * .8f, b = CY + h + dente(x, 8) * .8f;
            p.caixa(TINTA, x, a.y0, 2, t - a.y0, .9f);
            p.caixa(TINTA, x, b, 2, a.y1 - b, .9f);
            p.caixa(R[4], x, t - 3, 2, 3);
            p.caixa(R[4], x, b, 2, 3);
            if (Math.floorMod(x, 22) < 4 && h > 30) {
                for (int k = 0; k < 11; k++) {
                    p.caixa(TINTA, x + (x - 320) * .012f * k, t - k - 3, 2, 2);
                }
            }
        }
        if (ab < .35f) {
            return;
        }
        float e = lim((ab - .35f) / .65f);
        int n = names.size(), no = outs.size();
        anel(0, 147 * e, 0x220C12, .72f);
        int[][] aros = {{146, 3, 4}, {139, 1, 5}, {89, 2, 4}, {84, 1, 3}, {31, 3, 5}, {26, 1, 4}};
        for (int[] r : aros) {
            anel((r[0] - r[1]) * e, r[0] * e, O[r[2]], .95f);
        }
        for (int k = 0; k < 48; k++) {
            float an = k / 48f * Mth.TWO_PI + te / 14000;
            p.caixa(O[3], CX + Mth.cos(an) * 141 * e - 1, CY + Mth.sin(an) * 141 * e - 1, 2, 2);
        }
        for (int k = 0; k < no; k++) {
            corrente(CX, CY, px(k, no, 58 * e), py(k, no, 58 * e), outs.get(k).kind == 1 ? O[4] : R[4]);
        }
        anel(0, 24 * e, no > 0 && on("meio") > .5f ? R[4] : TINTA, 1);
        corpos(e);
        // the pupil
        int c = no > 0 ? PAPEL : APAG;
        String l1 = tr("recolher"), l2 = tr("todos");
        a.esc(l1, CX, CY - 7, c, 3, 0, 1, false, -1);
        a.esc(l2, CX, CY + 2, c, 3, 0, 1, false, -1);
        if (no > 0 && menuId < 0) {
            bota("meio", CX - 24, CY - 24, 48, 48, () -> todos(false), () -> todos(true));
        }
        ordens();
        String d = menuId >= 0 ? "" : em.startsWith("f:") ? tr("dica_fora") : em.equals("meio") ? tr("dica_meio") : em.startsWith("g:") && room() < 1 ? tr("sem_espaco")
                : !picked.isEmpty() || no == 0 && n > 0 ? tr("fantoches_dica", picked.size(), room()) : n + no == 0 ? tr("fantoches_vazio") : tr("dica_geral");
        if (!d.isEmpty()) {
            float w = p.larg(d) + 26, y = 340 - a.fora;
            a.placa(320 - w / 2 - 3, y, w, 16, TINTA, .95f, .3f);
            a.esc(d, 322, y + 4.4f, PAPEL, 3, 0, 1, false, -1);
        }
        aviso(R[5]);
    }

    private static float px(int k, int m, float r) {
        return CX + Mth.cos(k * Mth.TWO_PI / m - Mth.HALF_PI) * r;
    }

    private static float py(int k, int m, float r) {
        return CY + Mth.sin(k * Mth.TWO_PI / m - Mth.HALF_PI) * r;
    }

    private void corpos(float e) {
        int[] R = SANGUE, O = DOURADO;
        int n = names.size(), no = outs.size();
        List<Corpo> l = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int s = i;
            float x = px(i, n, 114 * e), y = py(i, n, 114 * e), v = on("g:" + i);
            boolean pk = picked.contains(i);
            disco(x, y, 21, pk ? R[4] : v > .5f ? O[4] : TINTA, pk ? .95f : .8f);
            if (pk || v > .02f) {
                for (int j = 0; j < 40; j++) {
                    float an = j / 40f * Mth.TWO_PI;
                    p.caixa(pk ? PAPEL : O[6], x + Mth.cos(an) * 22 - 1, y + Mth.sin(an) * 22 - 1, 2, 2, pk ? 1 : v);
                }
            }
            l.add(new Corpo(corpo(types.get(i)), x, y + 17 - (pk ? 3 : 0), 34 + v * 5));
            if (menuId < 0) {
                bota("g:" + i, x - 24, y - 24, 48, 48, () -> escolhe(s));
            }
        }
        for (int i = 0; i < no; i++) {
            Out o = outs.get(i);
            float x = px(i, no, 58 * e), y = py(i, no, 58 * e), v = o.id == menuId ? 1 : on("f:" + i);
            int[] c = o.kind == 1 ? O : R;
            disco(x, y, 20, TINTA, 1);
            disco(x, y, 18, mist(c[2], c[5], v), 1);
            l.add(new Corpo(vivo(o), x, y + 15, 30 + v * 4));
            if (menuId < 0) {
                bota("f:" + i, x - 20, y - 20, 40, 40, () -> manda(o, A_BACK), () -> {
                    menuId = o.id;
                    menuX = a.mouseX();
                    menuY = a.mouseY();
                    a.toca("passa", -8);
                });
            }
        }
        figuras(l, n, e);
        for (int i = 0; i < n; i++) {
            if (on("g:" + i) > .3f || l.get(i).e == null) {
                rotulo(names.get(i), l.get(i).x, py(i, n, 114 * e) + 23, O[6]);
            }
        }
        for (int i = 0; i < no; i++) {
            Out o = outs.get(i);
            float x = l.get(n + i).x, y = py(i, no, 58 * e);
            if (on("f:" + i) > .3f) {
                rotulo(o.name, x, y - 32, PAPEL);
            }
            rotulo(tr("estado." + Mth.clamp(o.order, 0, 3)), x, y + 18, o.order == 1 ? RUIM : o.kind == 1 ? O[6] : R[6]);
        }
    }

    // All the bodies in one pass of the game's own renderer, then the ink round them. The first n are the kept ones: with no
    // room for another they go dark.
    private void figuras(List<Corpo> l, int n, float e) {
        var w = Minecraft.getInstance().getWindow();
        int jw = Mth.ceil(w.getWidth() / (float) p.S), jh = Mth.ceil(w.getHeight() / (float) p.S), q = 340;
        p.solta();
        if (janela == null || janela.w != jw || janela.h != jh) {
            Pincel.Alvo[] velhos = {janela, vulto};
            if (velhos[0] != null) {
                p.apaga(velhos);
            }
            janela = p.fundo(jw, jh);
            vulto = p.novo(q, q);
        }
        float x0 = CX - q / 2f, y0 = CY - q / 2f, mx = a.mouseX(), my = a.mouseY();
        p.copia(janela, () -> {
            for (Corpo c : l) {
                if (c.e != null) {
                    boneco(c, mx, my);
                }
            }
        });
        p.pinta(vulto, () -> {
            p.alvo(janela, x0 + a.OX, y0 + a.OY, q, q, 0, 0, q, q, BRANCO, 1);
            p.chapa(BRANCO, q, q);
        });
        for (int i = 0; i < 8; i++) {
            float an = i * Mth.HALF_PI / 2;
            p.alvo(vulto, 0, 0, q, q, x0 + Mth.cos(an) * 4 / 3, y0 + Mth.sin(an) * 4 / 3, q, q, TINTA, e);
        }
        p.alvo(janela, x0 + a.OX, y0 + a.OY, q, q, x0, y0, q, q, BRANCO, e);
        if (room() < 1) {
            for (Corpo c : l.subList(0, n)) {
                float s = 48, u = c.x - s / 2, v = c.y - s + 6;
                p.alvo(vulto, u - x0, v - y0, s, s, u, v, s, s, TINTA, .4f);
            }
        }
    }

    // As InventoryScreen shows somebody that follows the mouse, at (x, y) of the page.
    private void boneco(Corpo c, float mx, float my) {
        LivingEntity v = c.e;
        float bh = Math.max(v.getBbHeight(), v.getBbWidth() * .9f), s = c.h / Math.max(.6f, bh) , dx = Mth.clamp((mx - c.x) / 80, -1, 1), dy = (float) Math.atan((c.y - c.h * .8f - my) / 60);
        float b = v.yBodyRot, y = v.getYRot(), x = v.getXRot(), ho = v.yHeadRotO, h = v.yHeadRot;
        v.yBodyRot = 180 + dx * 24;
        v.setYRot(180 + dx * 40);
        v.setXRot(-dy * 16);
        v.yHeadRot = v.yHeadRotO = v.getYRot();
        Quaternionf giro = new Quaternionf().rotateZ(Mth.PI), cam = new Quaternionf().rotateX(-dy * 8 * Mth.DEG_TO_RAD);
        giro.mul(cam);
        try {
            InventoryScreen.renderEntityInInventory(g, c.x, c.y - s * v.getBbHeight() / 2, s / v.getScale(), new Vector3f(0, v.getBbHeight() / 2, 0), giro, cam, v);
        } finally {
            v.yBodyRot = b;
            v.setYRot(y);
            v.setXRot(x);
            v.yHeadRotO = ho;
            v.yHeadRot = h;
        }
    }

    // The orders menu of one out.
    private void ordens() {
        Out o = outs.stream().filter(f -> f.id == menuId).findFirst().orElse(null);
        if (o == null) {
            menuId = -1;
            return;
        }
        // A soul is hers for good: it can't be let go.
        int m = o.kind == 0 ? MENU.length : MENU.length - 1, w = 138;
        for (int j = 0; j < m; j++) {
            w = Math.max(w, Mth.ceil(p.larg(tr("ordem." + MENU[j]))) + 30);
        }
        w = Math.max(w, Mth.ceil(p.larg(o.name)) + 20);
        float x = Mth.clamp(menuX + 12, 8, GW - w - 14), y = Mth.clamp(menuY - 14, 30 + a.fora, 334 - a.fora - m * 19);
        a.placa(x - 2, y - 19, w, 17, o.kind == 1 ? DOURADO[4] : SANGUE[4]);
        a.esc(o.name, x + 9, y - 14.4f, o.kind == 1 ? TINTA : BRANCO);
        for (int j = 0; j < m; j++) {
            int ac = MENU[j];
            float v = on("o:" + ac), Y = y + j * 19;
            boolean some = ac == A_LET_GO;
            a.placa(x, Y, w, 18, mist(TINTA, some ? 0xC4242A : PAPEL, v));
            if (ac > 0 && ac <= A_FREE && o.order == (ac == A_FREE ? 0 : ac)) {
                for (int k = 0; k < 5; k++) {
                    p.caixa(DOURADO[5], x + w - 6 - Math.abs(2 - k), Y + 7 + k, Math.abs(2 - k) * 2 + 1, 1);
                }
            }
            a.esc(tr("ordem." + ac), x + 11 + v * 3, Y + 5.4f, v > .5f ? some ? BRANCO : TINTA : some ? RUIM : PAPEL);
            bota("o:" + ac, x - 2, Y, w + 6, 19, () -> manda(o, ac));
        }
    }

    // ---------------------------------------------------------------- the bodies

    // One out: its own body in the world when it is near enough to be loaded, else one made from its kind.
    private LivingEntity vivo(Out o) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.getEntity(o.id) instanceof LivingEntity live && live.isAlive() ? live : corpo(o.type);
    }

    private LivingEntity corpo(String type) {
        if (!bodies.containsKey(type)) {
            bodies.put(type, make(type));
        }
        return bodies.get(type);
    }

    private static LivingEntity make(String typeId) {
        Minecraft mc = Minecraft.getInstance();
        EntityType<?> type = EntityType.byString(typeId).orElse(null);
        if (type != null && mc.level != null) {
            try {
                Entity e = type.create(mc.level);
                if (e instanceof LivingEntity le) {
                    return le;
                }
            } catch (RuntimeException ignored) {
                // A body that can't be made here shows only its name.
            }
        }
        return null;
    }
}
