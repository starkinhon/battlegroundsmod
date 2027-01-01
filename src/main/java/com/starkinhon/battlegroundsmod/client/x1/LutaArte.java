// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import static com.starkinhon.battlegroundsmod.client.livro.Pincel.BRANCO;
import static com.starkinhon.battlegroundsmod.client.livro.Pincel.mist;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.PAPEL;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.TINTA;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.lim;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.passa;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sai;
import static com.starkinhon.battlegroundsmod.client.x1.X1Arte.sen;

import java.util.List;
import java.util.function.Consumer;

import com.starkinhon.battlegroundsmod.client.SkillIcons;
import com.starkinhon.battlegroundsmod.client.livro.Pincel;
import com.starkinhon.battlegroundsmod.power.Power;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

// The fight's HUD (preview hud.js, approved by Stark 2026-12-31), painted on the game's own grid: the skills loose on the
// right, the ult bar that catches fire, the base attacks, the hotbar, and the first person bars. What each thing means and
// when it shows is still in PowerHud, StatusBars, BaseAttacks, CrystalHotbar, StaminaBar, GuardBar and ChargeBar. No sounds in
// here (Stark: they get mixed up with the attacks').
public final class LutaArte {
    private static final int RUIM = 0xFF968C;
    private static X1Arte arte;

    private LutaArte() {
    }

    private static void com(GuiGraphics g, Consumer<X1Arte> faz) {
        if (arte == null) {
            arte = new X1Arte();
        }
        X1Arte a = arte;
        a.t = Util.getMillis() % 3_600_000L;
        a.p.S = Math.max(1, (int) Minecraft.getInstance().getWindow().getGuiScale());
        a.p.comeca(g, a.p.S);
        try {
            faz.accept(a);
        } finally {
            a.p.termina();
        }
    }

    private static String tr(String k, Object... o) {
        return I18n.get("hud.soulsbattlegrounds.luta." + k, o);
    }

    // ---------------------------------------------------------------- the clash of powers

    // The board of a clash, from the player's own side: names, moves and strengths, the rope between the two colours (x = -1 to 1),
    // how much its mark shines, the key going down and how full the Shift is.
    public record Clash(String eu, String meu, int forca, int cor, String ele, String dele, int forcaDele, int corDele, float x, float brilho,
            String tecla, boolean baixo, float cheia, String aperta, String shift, String tudo, float entra) {
    }

    public static void clash(GuiGraphics g, Clash c) {
        com(g, a -> {
            Pincel p = a.p;
            float w = Math.min(290, g.guiWidth() * .94f), x0 = Math.round((g.guiWidth() - w) / 2), y = g.guiHeight() - 8 + (1 - c.entra) * 14, al = c.entra;
            int cA = mist(c.cor, BRANCO, .3f), cB = mist(c.corDele, BRANCO, .3f);
            // the two keys, side by side in the middle
            float h = 27, wa = Math.max(40, Math.max(p.larg(c.tecla, 4, true), p.larg(c.aperta)) + 14), wb = Math.max(56, Math.max(p.larg(c.shift, 4, true), p.larg(c.tudo)) + 14);
            float bx = Math.round((g.guiWidth() - wa - wb - 6) / 2), by = y - h, d = c.baixo ? 2 : 0;
            p.caixa(TINTA, bx - 1, by - 1 + d, wa + 2, h + 2 - d, .75f * al);
            p.caixa(PAPEL, bx, by + d, wa, h - d, al);
            p.caixa(0xB9B3A6, bx, by + h - (c.baixo ? 1 : 3), wa, c.baixo ? 1 : 3, al);
            a.esc(c.tecla, bx + wa / 2, by + 2 + d, TINTA, 4, 0, al, true, -1);
            a.esc(c.aperta, bx + wa / 2, by + 14.5f + d * .5f, TINTA, 3, 0, al, false, -1);
            float sx = bx + wa + 6;
            boolean cheio = c.cheia >= 1;
            p.caixa(cheio ? BRANCO : TINTA, sx - 1, by - 1, wb + 2, h + 2, (cheio ? 1 : .75f) * al);
            p.caixa(0x3A3F4C, sx, by, wb, h, al);
            p.caixa(cheio ? pulsa(a, 0xFF5A3C, .25f) : 0xD8452E, sx, by, wb * lim(c.cheia), h, al);
            p.caixa(TINTA, sx, by + h - 2, wb, 2, .33f * al);
            a.esc(c.shift, sx + wb / 2, by + 2, BRANCO, 4, 0, al, true, TINTA);
            a.esc(c.tudo, sx + wb / 2, by + 14.5f, BRANCO, 3, 0, al, false, TINTA);
            // the rope
            float ry = by - 12, m = w * (.5f + .46f * c.x);
            a.placa(x0 - 1, ry - 1, w + 2, 7, TINTA, .8f * al, .44f);
            a.placa(x0, ry, w, 5, c.corDele, al, .44f);
            a.placa(x0, ry, m, 5, c.cor, al, .44f);
            for (int i = 3; i > 0; i--) {
                float b = c.brilho / 2.6f * i / 3;
                a.placa(x0 + m - 1 - b, ry - 3 - b * .4f, 2 + b * 2, 11 + b * .8f, BRANCO, .13f * al, .44f);
            }
            a.placa(x0 + m - 1, ry - 3, 2, 11, BRANCO, al, .44f);
            // who, with what and how strong
            lado(a, c.eu, c.meu, c.forca, cA, x0, ry - 28, -1, w * .46f, al);
            lado(a, c.ele, c.dele, c.forcaDele, cB, x0 + w, ry - 28, 1, w * .46f, al);
        });
    }

    private static void lado(X1Arte a, String nome, String golpe, int forca, int cor, float x, float y, int al, float w, float alfa) {
        Pincel p = a.p;
        String f = Integer.toString(forca);
        float wf = p.larg(f, 5, true) + 5;
        a.esc(p.cabeLinha(nome, w - wf, 4, true), x, y + 2, BRANCO, 4, al, alfa, true, TINTA);
        float wn = p.larg(p.cabeLinha(nome, w - wf, 4, true), 4, true) + 5;
        a.esc(f, x - al * wn, y, cor, 5, al, alfa, true, TINTA);
        a.esc(p.cabeLinha(golpe, w, 3, false), x, y + 15.5f, cor, 3, al, alfa, false, TINTA);
    }

    // What the player has to know right now, at the top.
    public static void clashAviso(GuiGraphics g, String s) {
        com(g, a -> {
            float k = a.cabe(s, g.guiWidth() * .6f, 4, 3), w = a.p.larg(s, k, true) + 14, x = Math.round((g.guiWidth() - w) / 2);
            a.p.caixa(TINTA, x, 7, w, k > 3 ? 17 : 14, .82f);
            a.esc(s, x + w / 2, k > 3 ? 11 : 10, BRANCO, k, 0, 1, true, -1);
        });
    }

    private static int pulsa(X1Arte a, int c, float v) {
        return mist(c, BRANCO, Math.max(0, sen(a.t / 280)) * v);
    }

    private static float vn(float x, float y) {
        int i = Mth.floor(x), j = Mth.floor(y);
        float u = x - i, v = y - j;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        return Mth.lerp(v, Mth.lerp(u, h(i, j), h(i + 1, j)), Mth.lerp(u, h(i, j + 1), h(i + 1, j + 1)));
    }

    private static float h(int x, int y) {
        return com.starkinhon.battlegroundsmod.client.livro.Palco.hash(x, y, 9);
    }

    // ---------------------------------------------------------------- the skills

    // One skill as it is now. icone null = drawn by SkillIcons. cd = ticks left (0 = none), falta = how much of the cooldown is
    // left (0..1), carga = how full the ult is (1 for the others), acorda = DespertarHud.slotWake, chama = the points in hand
    // can wake it, denovo and sopro = "press again" and its breath, volta = ms since it came back, copia = time left of the
    // Sharingan's copy (-1 = none), dono = whose it is when it is somebody else's (-1 = the soul's own).
    public record Carta(String tecla, boolean ult, Power poder, int slot, ResourceLocation icone, String nome, boolean nomeFixo, int cd, boolean gasta,
            float falta, float carga, boolean trancada, boolean apagada, float[] acorda, float chama, float denovo, float sopro, boolean agora,
            long volta, float copia, int dono, boolean variante) {
    }

    // Where a skill was painted last, in the game's own grid.
    record Lugar(float x, float y, float t, ResourceLocation icone, String nome) {
    }

    private static final java.util.Map<Integer, Lugar> LUGARES = new java.util.HashMap<>();

    static Lugar lugar(int slot) {
        return LUGARES.get(slot);
    }

    // How much of a card's turn is done, from the ms since Shift changed; past the middle it shows the new side.
    public static float vira(long ms, int j) {
        return lim((ms - j * 45) / 260f);
    }

    // How much of the top right corner the soul's name takes in a small window: the game's effects go to its left (StatusBars).
    private static float topo;
    private static long topoEm;

    public static float topo() {
        return Util.getMillis() - topoEm < 500 ? topo : 0;
    }

    // A window or an interface size that leaves less than 500 x 270.
    private static boolean apertada(GuiGraphics g) {
        return g.guiWidth() < 500 || g.guiHeight() < 270;
    }

    // nasce = ms since the soul changed, turno = ms since Shift did, nomes = ms the names still stay, ini = ms since they were
    // called. titulo null = no name over the column.
    public static void coluna(GuiGraphics g, List<Carta> cs, boolean[] giram, int[] R, boolean compacta, String titulo, String tier, float poder,
            long nasce, long turno, long nomes, long ini) {
        com(g, a -> {
            Pincel p = a.p;
            int gw = g.guiWidth(), gh = g.guiHeight();
            boolean aperto = apertada(g), comp = compacta || aperto;
            int alt = altura(cs, comp);
            if (!comp && alt > gh - 50) {
                comp = true;
                alt = altura(cs, true);
            }
            int z = comp ? 21 : 26, zu = comp ? 28 : 34, gap = comp ? 7 : 9;
            float meio = Math.round(gh / 2f + 8 - alt / 2f);
            // with little room the ult's name reaches the middle: the column goes up, so it stays over the hearts and the hotbar
            float y = Math.max(titulo == null ? Math.max(8, X1Client.barras() ? X1Hud.fim() : 0) : 36, aperto ? Math.min(meio, gh - 60 - alt) : meio);
            topoEm = Util.getMillis();
            topo = titulo == null || !aperto ? 0 : Math.max(p.larg(titulo), 60) + 22;
            if (titulo != null) {
                float e = sai(lim((nasce - 80) / 340f)), w = Math.max(p.larg(titulo), 60) + 16, W = p.larg(tier) + 16;
                a.placa(gw - w - 4 + (1 - e) * w, y - 34, w + 16, 14, TINTA);
                a.esc(titulo, gw - 6 + (1 - e) * w, y - 30.8f, PAPEL, 3, 1, 1, false, -1);
                a.placa(gw - W - 2 + (1 - e) * W, y - 20, W + 16, 12, R[4]);
                if (poder >= 0) {
                    a.placa(gw - W - 2 + (1 - e) * W, y - 9, (W + 2) * poder, 2, BRANCO);
                }
                a.esc(tier, gw - 6 + (1 - e) * W, y - 17.6f, TINTA, 3, 1, 1, false, -1);
            }
            // everything of one kind goes together: boxes, icons, boxes over them, letters (each change of kind is one more
            // trip to the graphics card)
            float y0 = y;
            for (int fase = 0; fase < 4; fase++) {
                y = y0;
                for (int j = 0; j < cs.size(); j++) {
                    Carta c = cs.get(j);
                    int t = c.ult ? zu : z;
                    if (c.ult) {
                        y += 4;
                    }
                    float x = gw - 10 - (zu + t) / 2f + (1 - passa(lim((nasce - 120 - j * 55) / 320f), 1.3f)) * 70;
                    LUGARES.put(c.slot, new Lugar(x, y, t, c.icone, c.nome));
                    float cos = giram[j] ? Math.abs(Mth.cos(vira(turno, j) * Mth.PI)) : 1;
                    carta(a, g, c, x, y, t, cos, R, sai(lim((ini - 60 - j * 50) / 220f)) * lim(nomes / 300f), fase);
                    y += t + gap;
                }
            }
        });
    }

    private static int altura(List<Carta> cs, boolean comp) {
        int h = comp ? -7 : -9;
        for (Carta c : cs) {
            h += (c.ult ? comp ? 32 : 38 : comp ? 21 : 26) + (comp ? 7 : 9);
        }
        return h;
    }

    private static void icone(X1Arte a, GuiGraphics g, Carta c, float x, float y, float l, float t, boolean apagado, float de, float al) {
        if (c.icone != null) {
            a.p.imagem(apagado ? Traco.cinza(a.p, c.icone) : c.icone, x, y + t * de, l, t * (1 - de), 0, de, 1, 1, BRANCO, al);
        } else if (de <= 0 && al > .5f) {
            a.p.solta();
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(l / t, 1, 1);
            SkillIcons.draw(g, Minecraft.getInstance().font, c.poder, c.slot, 0, 0, Math.round(t), apagado ? .35f : 1);
            g.pose().popPose();
            g.flush();
        }
    }

    private static void aro(Pincel p, float x, float y, float w, float h, int esp, int cor, float al) {
        p.caixa(cor, x, y, w, esp, al);
        p.caixa(cor, x, y + h - esp, w, esp, al);
        p.caixa(cor, x, y + esp, esp, h - esp * 2, al);
        p.caixa(cor, x + w - esp, y + esp, esp, h - esp * 2, al);
    }

    private static void carta(X1Arte a, GuiGraphics g, Carta c, float x, float y, int t, float cos, int[] R, float na, int fase) {
        Pincel p = a.p;
        boolean trancada = c.trancada, ok = !trancada && c.cd <= 0 && c.carga >= 1 && !c.apagada;
        float pop = c.volta < 240 ? 1 + .28f * (1 - c.volta / 240f) : 1, tt = t * pop, X = x - (tt - t) / 2, Y = y - (tt - t) / 2, l = tt * cos;
        float hx = X + (tt - l) / 2, lk = Math.max(15, p.larg(c.tecla, 3, true) + 8), ex = x - 2 - lk, ey = y + t / 2f - 7;
        if (c.nomeFixo) {
            na = 1;
        }
        // the color comes back from the bottom up
        float de = trancada || c.apagada || c.acorda != null ? 1 : ok ? 0 : Math.round((c.cd > 0 ? c.falta : 1 - c.carga) * 39) / 39f;
        if (fase == 0) {
            if (c.ult && ok) {
                Traco.fogo(p::caixa, x + t / 2f, y + t + 3, t * .62f, t + 22, R, a.t, 1);
            }
            p.caixa(TINTA, hx - 3, Y - 3, l + 6, tt + 6);
            p.caixa(ok ? c.ult ? pulsa(a, R[5], .7f) : R[4] : mist(R[2], TINTA, .3f), hx - 2, Y - 2, l + 4, tt + 4);
            p.caixa(R[1], hx, Y, l, tt);
        } else if (fase == 1) {
            if (de > 0) {
                icone(a, g, c, hx, Y, l, tt, true, 0, 1);
            }
            if (c.acorda != null && !trancada) {
                icone(a, g, c, hx, Y, l, tt, false, 0, c.acorda[0]);
            } else if (de < 1) {
                icone(a, g, c, hx, Y, l, tt, false, de, 1);
            }
        } else if (fase == 2) {
            if (de > 0 && de < 1) {
                p.caixa(R[6], hx, Y + tt * de, l, 1);
            }
            porCima(a, c, x, y, t, hx, Y, l, tt, R);
            // the key on its tag; the arrow over it says Shift
            a.placa(ex, ey, lk, 14, ok ? PAPEL : TINTA, 1, .2f);
            if (c.variante) {
                for (int i = 0; i < 4; i++) {
                    p.caixa(ok ? R[5] : 0xA49696, ex + lk / 2 - .5f - i, ey - 5 + i, i * 2 + 1, 1);
                }
            }
            if (na > .02f) {
                float w = p.larg(c.nome) + 16;
                a.placa(ex - 3 - w * na, ey + .5f, w * na, 13, TINTA, .92f, .3f);
            }
        } else {
            boolean numero = c.gasta || com.starkinhon.battlegroundsmod.client.fx.FxConfig.cooldownNumbers();
            if (!trancada && c.cd > 0 && numero && cos > .6f) {
                String n = c.gasta ? "✕" : c.cd >= 60 ? String.valueOf(Mth.ceil(c.cd / 20f)) : String.format("%.1f", c.cd / 20f);
                float k = n.length() > 2 ? 4 : 6;
                a.esc(n, x + t / 2f + .5f, y + t / 2f - k * 1.25f, BRANCO, k, 0, 1, true, TINTA);
            }
            a.esc(c.tecla, ex + lk / 2 + 1.9f, ey + 3.2f, ok ? TINTA : 0xA49696, 3, 0, 1, true, -1);
            if (na > .6f) {
                a.esc(c.nome, ex - 9 + (1 - na) * 20, ey + 3.4f, c.copia >= 0 ? 0xFF4A4A : c.ult ? R[5] : PAPEL, 3, 1, lim(na * 3 - 2), false, -1);
            }
        }
    }

    // What goes over an icon: the padlock, the rims and the flashes.
    private static void porCima(X1Arte a, Carta c, float x, float y, int t, float hx, float Y, float l, float tt, int[] R) {
        Pincel p = a.p;
        if (c.trancada) {
            HudArte.des(a, "cadeado", x + t / 2f - 3.5f, y + t / 2f - 3.5f, TINTA, 1);
            HudArte.des(a, "cadeado", x + t / 2f - 4.5f, y + t / 2f - 4.5f, PAPEL, 1);
            if (c.chama > 0) {
                aro(p, hx - 4, Y - 4, l + 8, tt + 8, 1, BRANCO, .35f + .65f * c.chama);
            }
        } else if (c.cd <= 0 && c.agora) {
            // ready because of the fight (SubHud): a gold rim blinking fast, so it reads as "now"
            aro(p, hx - 5, Y - 5, l + 10, tt + 10, 2, 0xFFD84A, .55f + .45f * (.5f + .5f * sen(a.t / 90)));
        }
        if (c.denovo > .01f && !c.trancada) {
            denovo(p, c, hx, Y, l, tt, R, a.t);
        }
        if (c.volta < 420 && c.cd <= 0) {
            p.caixa(BRANCO, hx, Y, l, tt, (1 - c.volta / 420f) * .9f);
        }
        if (c.acorda != null && c.acorda[1] > 0 && c.acorda[1] < 1) {
            // just awakened: a band of light across it and a rim that swells and goes
            float bx = -tt + c.acorda[1] * tt * 3;
            for (int q = 0; q < l; q++) {
                float d = Math.abs(q + .5f - bx) / 9;
                if (d < 1) {
                    p.caixa(BRANCO, hx + q, Y, 1, tt, .9f * (1 - d));
                }
            }
            aro(p, hx - 4, Y - 4, l + 8, tt + 8, 1, R[6], sen(c.acorda[1] * Math.PI));
        }
        if (c.copia >= 0) {
            p.caixa(0x1A0306, hx, Y + tt - 3, l, 3);
            p.caixa(0xE0242C, hx, Y + tt - 2, l * c.copia, 2);
        }
        if (c.dono >= 0) {
            p.caixa(TINTA, hx + l - 5, Y + (c.copia >= 0 ? 0 : tt - 5), 5, 5);
            p.caixa(c.dono, hx + l - 4, Y + (c.copia >= 0 ? 1 : tt - 4), 3, 3);
        }
    }

    // "Aperte de novo": the icon lights up with each breath, and a spark runs round the rim.
    private static void denovo(Pincel p, Carta c, float x, float y, float l, float t, int[] R, float ms) {
        p.caixa(R[6], x, y, l, t, c.denovo * (.04f + .14f * c.sopro));
        aro(p, x - 4, y - 4, l + 8, t + 8, 1, R[6], c.denovo * (.3f + .5f * c.sopro));
        int w = Math.round(l) + 7, h = Math.round(t) + 7, volta = (w + h) * 2, em = Math.round(ms % 1400 / 1400 * volta);
        for (int k = 0; k < 10; k++) {
            int d = Math.floorMod(em - k, volta), i, j;
            if (d < w) {
                i = d;
                j = 0;
            } else if (d < w + h) {
                i = w;
                j = d - w;
            } else if (d < w * 2 + h) {
                i = w * 2 + h - d;
                j = h;
            } else {
                i = 0;
                j = volta - d;
            }
            float f = 1 - k / 10f;
            p.caixa(k == 0 ? BRANCO : R[6], x - 4 + i, y - 4 + j, 1, 1, c.denovo * f * f);
        }
    }

    // ---------------------------------------------------------------- the ult bar

    private static float ult;
    private static long ultEm;

    // tecla = the ult's key. v from 0 to 1.
    public static void ult(GuiGraphics g, float v, int[] R, String tecla) {
        long agora = Util.getMillis();
        float d = Math.min(200, agora - ultEm);
        ultEm = agora;
        ult += (v - ult) * Math.min(1, d * .009f);
        com(g, a -> {
            Pincel p = a.p;
            float hx = g.guiWidth() / 2 - 91, ub = g.guiHeight() - 32, b = .5f + .5f * sen(a.t / 130);
            boolean cheia = v >= 1;
            if (cheia) {
                for (int i = 0; i < 182; i += 2) {
                    float h = 2 + vn(i * .16f, a.t / 120) * 7 * (.6f + .4f * sen(i * .2f + a.t / 200));
                    for (int j = 0; j < h; j++) {
                        p.caixa(j < h * .35f ? R[6] : j < h * .7f ? R[5] : R[4], hx + i, ub + 1 - j, 2, 1, .95f);
                    }
                }
            }
            HudArte.barra(a, hx - 1, ub, 182, 4, cheia ? 1 : ult, 0, cheia ? new int[] {R[4], mist(R[5], BRANCO, .15f + .35f * b), BRANCO} : new int[] {R[3], R[4], R[5]},
                    .5f, false);
            for (int i = 1; i < 10; i++) {
                p.caixa(TINTA, hx + i * 18.2f, ub, 1, 4, .55f);
            }
            if (cheia) {
                Traco.rotulo(a, tr("ult", tecla), hx + 187, ub - 4, 3, -1, TINTA, pulsa(a, R[5], .5f));
            } else {
                Traco.rotulo(a, Mth.floor(v * 100) + "%", hx + 187, ub - 4, 3, -1, R[5], TINTA);
            }
        });
    }

    // ---------------------------------------------------------------- the base attacks

    private static final String[] ATAQUES = {"investida", "forte", "barragem"}, DESENHOS = {"inv", "forte", "barra"};
    private static final float[] ABRE = {1, 0, 0};
    private static long abreEm;

    // The three of them, the picked one open with its name, standing on "pe". espera = its cooldown in seconds. Gives back the top.
    public static int ataques(GuiGraphics g, int pe, int sel, boolean[] recarga, float espera) {
        long agora = Util.getMillis();
        float d = Math.min(200, agora - abreEm);
        abreEm = agora;
        int ya = pe - 14;
        com(g, a -> {
            Pincel p = a.p;
            float[] ws = new float[3];
            float tot = 6;
            for (int i = 0; i < 3; i++) {
                ABRE[i] += ((i == sel ? 1 : 0) - ABRE[i]) * Math.min(1, d * .018f);
                ws[i] = 17 + ABRE[i] * (p.larg(tr(ATAQUES[i])) + 7);
                tot += ws[i];
            }
            float x = g.guiWidth() / 2f - tot / 2;
            for (int i = 0; i < 3; i++) {
                float v = ABRE[i];
                boolean on = v > .5f;
                a.placa(x - 2, ya, ws[i], 14, on ? recarga[i] ? 0xA49696 : PAPEL : TINTA, on ? 1 : .82f, .3f);
                HudArte.des(a, DESENHOS[i], x + 5, ya + (i > 0 ? 2.6f : 3), on ? TINTA : recarga[i] ? 0x5E5054 : 0xBEB0B0, 1);
                if (v > .6f) {
                    a.esc(tr(ATAQUES[i]), x + 18, ya + 3.2f, TINTA, 3, -1, lim(v * 3 - 2), false, -1);
                }
                x += ws[i] + 3;
            }
            if (espera > 0) {
                a.esc(String.format("%.1fs", espera), x + 3, ya + 3.2f, 0xFF6B6B, 3, -1, 1, false, TINTA);
            }
        });
        return ya;
    }

    // ---------------------------------------------------------------- the hotbar

    private static float escolhido;
    private static long escolheuEm;

    // Under the items. lado = -1 or 1, where the other hand's slot goes (0 = nothing in it). Gives back how high each slot is.
    public static void barraDeItens(GuiGraphics g, int[] R, int sel, int lado, boolean claro, float[] sobe) {
        long agora = Util.getMillis();
        float d = Math.min(200, agora - escolheuEm);
        escolheuEm = agora;
        escolhido += (sel - escolhido) * Math.min(1, d * .022f);
        for (int i = 0; i < 9; i++) {
            sobe[i] = Math.max(0, 1 - Math.abs(escolhido - i)) * 3;
        }
        com(g, a -> {
            Pincel p = a.p;
            float hx = g.guiWidth() / 2 - 91, yb = g.guiHeight() - 22, sx = hx + 2 + escolhido * 20;
            int chapa = claro ? 0xE8DCCA : TINTA, lugar = claro ? 0xCEBEAA : mist(R[1], TINTA, .35f);
            a.placa(hx - 7, yb - 3, 189, 26, chapa);
            p.caixa(R[4], hx + 1, yb - 3, 180, 1);
            for (int i = 0; i < 9; i++) {
                p.caixa(lugar, hx + 2 + i * 20, yb, 18, 20);
            }
            if (lado != 0) {
                float x = lado < 0 ? hx - 29 : hx + 193;
                a.placa(x - 3, yb - 3, 24, 26, chapa);
                p.caixa(R[4], x + 5, yb - 3, 18, 1);
                p.caixa(lugar, x + 3, yb, 18, 20);
            }
            p.caixa(TINTA, sx - 4, yb - 6, 24, 28);
            p.caixa(PAPEL, sx - 2, yb - 5, 22, 25);
            p.caixa(R[3], sx, yb - 3, 18, 21);
            p.caixa(R[4], sx, yb - 3, 18, 8);
        });
    }

    // ---------------------------------------------------------------- the first person bars

    // A standing bar: v filled from the bottom, r = what has just left it.
    private static void tubo(X1Arte a, float x, float y, float h, float v, float r, int c, float al) {
        Pincel p = a.p;
        p.caixa(TINTA, x - 1, y - 1, 7, h + 2, al);
        p.caixa(0x382C32, x, y, 5, h, al);
        if (r > v) {
            p.caixa(PAPEL, x, y + h - h * r, 5, h * r, .8f * al);
        }
        int n = Math.round(h * v);
        p.caixa(c, x, y + h - n, 5, n, al);
        p.caixa(mist(c, BRANCO, .5f), x, y + h - n, 1, n, al);
        p.caixa(BRANCO, x - 1, y + h - n, 7, 1, al);
        for (int q = 1; q < 4; q++) {
            p.caixa(TINTA, x, y + h * q / 4, 5, 1, al);
        }
    }

    public static void estamina(GuiGraphics g, float v, float r, boolean exausto, boolean pouca, float al) {
        com(g, a -> {
            float b = .5f + .5f * sen(a.t / 90), y = g.guiHeight() / 2 - 54;
            tubo(a, 22, y, 104, v, r, exausto ? mist(0x7A1C22, 0xFF5A50, b * .6f) : pouca ? mist(0xFF7A7A, BRANCO, b * .5f) : 0xF4F6FA, al);
            if (exausto && al > .5f) {
                Traco.rotulo(a, tr("exausto"), 36, y + 108, 3, -1, RUIM, TINTA);
            }
        });
    }

    public static void carga(GuiGraphics g, float v, boolean cheia, float brilho, int[] R, float al) {
        com(g, a -> {
            int c = cheia ? mist(R[5], BRANCO, (.5f + .5f * sen(a.t / 90)) * .7f) : R[4];
            tubo(a, 33, g.guiHeight() / 2 - 54, 104, v, 0, mist(c, BRANCO, brilho * .6f), al);
        });
    }

    public static void guarda(GuiGraphics g, float v, int cor, boolean quebrada, float al) {
        com(g, a -> {
            Pincel p = a.p;
            float x = g.guiWidth() / 2, y = g.guiHeight() / 2 + 12, w = 44 * (quebrada ? 1 : v);
            int c = quebrada ? mist(0x78181C, 0xFF4A4A, .5f + .5f * sen(a.t / 90)) : cor;
            p.caixa(TINTA, x - 23, y, 46, 5, al);
            p.caixa(0x282026, x - 22, y + 1, 44, 3, al);
            p.caixa(c, x - w / 2, y + 1, w, 3, al);
            p.caixa(BRANCO, x - w / 2, y + 1, 1, 3, al);
            p.caixa(BRANCO, x + w / 2 - 1, y + 1, 1, 3, al);
            if (quebrada && al > .5f) {
                Traco.rotulo(a, tr("guarda"), x, y + 8, 3, 0, RUIM, TINTA);
            }
        });
    }

    // ---------------------------------------------------------------- "HUD RPG": life and food as bars

    private static float vida = -1, rastro;
    private static long bateuEm, corpoEm;
    private static Player deQuem;

    public static void corpo(GuiGraphics g, Player eu, int y) {
        long agora = Util.getMillis();
        float d = Math.min(200, agora - corpoEm), v = eu.getHealth(), max = Math.max(1, eu.getMaxHealth());
        corpoEm = agora;
        if (deQuem != eu || vida < 0) {
            deQuem = eu;
            vida = rastro = v;
            bateuEm = 0;
        }
        if (v < vida) {
            bateuEm = agora;
        }
        vida = v;
        float desde = agora - bateuEm;
        if (desde > 420) {
            rastro = Math.max(v, rastro - d * max * .0008f);
        }
        rastro = Math.max(rastro, v);
        float pq = desde < 260 ? 1 - desde / 260 : 0;
        // on a horse the right side is the horse's life, drawn by the game
        float fome = eu.getVehicle() instanceof LivingEntity ? -1 : eu.getFoodData().getFoodLevel() / 20f;
        int tom = eu.hasEffect(MobEffects.POISON) ? 1 : eu.hasEffect(MobEffects.WITHER) ? 2 : 0;
        com(g, a -> HudArte.rpg(a, g.guiWidth() / 2 - 91, y, new HudArte.Corpo(v, rastro, max, eu.getAbsorptionAmount() / max, fome, eu.getArmorValue() / 20f,
                lim(eu.getAirSupply() / (float) Math.max(1, eu.getMaxAirSupply())), desde, pq * sen(a.t * .09f) * 3, pq * sen(a.t * .12f + 1.57f) * 2), tom));
    }
}
