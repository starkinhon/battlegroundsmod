// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.ClashFx.Duel;
import com.starkinhon.battlegroundsmod.client.fx.ClientHeights;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.WorldBlocks;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Astro;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Estouro;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Forma;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Gotas;
import com.starkinhon.battlegroundsmod.combat.clash.Clash;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Two powers meeting (forja/clash-v2/site: choque.js and the quadro of jogo.js, approved by Stark 2026-12-31): each beam opens like
// water on a wall, in its own colour, round a ball of the two; bolts, splinters of ki, the ground's blocks rising with it; the loser
// carried away or erased; and the blast of whoever won. The beams, the balls and their owners are drawn by their own acts.
public final class AtoClash extends AtoGoku {
    // How a move looks in here: palette, heart, outer colour, light, how much of that light the world gets, its blast.
    record Cor(int pal, float[] cor, float[] fundo, float[] luz, float fl, int est) {
        static final int JATOS = 0, COROA = 1, SOPRO = 2, SOL = 3;

        static Cor de(int rgb) {
            return switch (rgb) {
                case 0x62C6FF -> new Cor(0, new float[] {.03f, .60f, .98f}, new float[] {.01f, .20f, .90f}, new float[] {.10f, .52f, 1}, 1, JATOS);
                case 0xFF4A3A -> new Cor(1, new float[] {.92f, .085f, .04f}, new float[] {.72f, .015f, .015f}, new float[] {1, .16f, .08f}, .9f, JATOS);
                case 0x7FD8FF, 0x9FE4FF -> new Cor(2, new float[] {.24f, .70f, .98f}, new float[] {.01f, .20f, .90f}, new float[] {.30f, .66f, 1}, .9f, JATOS);
                case 0xB45CFF -> new Cor(3, new float[] {.66f, .10f, 1.05f}, new float[] {.34f, .01f, .86f}, new float[] {.60f, .20f, 1}, .85f, COROA);
                case 0xFFE066 -> new Cor(4, new float[] {1.05f, .70f, .04f}, new float[] {.95f, .42f, 0}, new float[] {1, .72f, .20f}, .42f, SOPRO);
                case 0xFF5A3C, 0xFF4A30 -> new Cor(5, new float[] {1.02f, .28f, .03f}, new float[] {.80f, .10f, .01f}, new float[] {1, .46f, .10f}, .55f, SOL);
                default -> livre(rgb);
            };
        }

        // Any other: its own colour, as deep as the six above.
        private static Cor livre(int rgb) {
            float[] c = {(rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f}, o = new float[3], f = new float[3], l = new float[3];
            float mi = Math.min(c[0], Math.min(c[1], c[2])), ma = Math.max(c[0], Math.max(c[1], c[2])), d = Math.max(.01f, ma - mi * .9f);
            for (int i = 0; i < 3; i++) {
                float s = (c[i] - mi * .9f) / d;
                o[i] = .02f + 1.0f * s;
                f[i] = .9f * s * s;
                l[i] = .08f + .92f * s;
            }
            return new Cor(9, o, f, l, .7f, JATOS);
        }

        Vals em(Vals u) {
            return u.set("uPal", pal).set("uCo", cor).set("uFu", fundo);
        }
    }

    private static final int FIOS = 22, SOLTAS = 150, LASCAS = 420, BLOCOS = 96;
    // the page's seconds
    private static final float T_ROSTO = 1.15f, T_DES = 3.7f;
    // the copy of a body is being made: nothing hides it then
    private static boolean copiando;

    private final Duel d;
    private final UltGl.Sorte r;
    private final Cor a, b;
    private final Lado la, lb;
    private final Vals nu = new Vals();
    private final Poeira poeira = new Poeira(5), fumo = new Poeira(77, 12, 8);
    private Mesh leque, nucleo, sol, lascas;
    private final Vals sols = new Vals();
    private final List<Bloco> blocos = new ArrayList<>();
    private Final fim;
    // the slowed clock of the pieces, and how much of a second passed on it this frame
    private float w, dw, rt;
    private float wAnel = -99, anelDura, anelAbre, anelE;
    private final Vector3f anelC = new Vector3f(), p = new Vector3f(), quem = new Vector3f(), c = new Vector3f();
    private float rn, solta, manda, raios, soltas, tw = -1, alcance;
    private boolean bola;
    private Vector3f way = new Vector3f(0, 0, 1);
    private float wBoom;
    private float[] cin;
    private float[][] nasce;
    private int faseVista = -1;

    // One side: what opens on the other's, its bolts and its splinters.
    private final class Lado {
        final Cor k;
        final float sem;
        final Vals leq = new Vals(), rel = new Vals(), fag = new Vals();
        final Mesh raio, fagulha;

        Lado(Cor k, float leque, float rels, float fags) {
            this.k = k;
            sem = leque;
            k.em(leq).set("uSe", leque);
            k.em(rel);
            k.em(fag);
            float[] v = new float[FIOS * 4], f = new float[SOLTAS * 4], g = new float[SOLTAS * 4];
            for (int i = 0; i < FIOS; i++) {
                poe(v, i, ha(i + 2.2 + rels), ha(i * 3.7 + 1), i % 2, ha(i * 5.3 + 4));
            }
            for (int i = 0; i < SOLTAS; i++) {
                poe(f, i, ha(i * 1.7 + 1 + fags), ha(i * 2.9 + 5 + fags), ha(i * 4.1 + fags), 0);
                poe(g, i, ha(i * 6.3 + 2 + fags), i / (float) SOLTAS, 0, 0);
            }
            raio = grade(54, 1).each(3, 4, v);
            fagulha = grade(5, 1).each(3, 4, f).each(5, 4, g);
        }

        private float ha(double n) {
            return GokuPecas.ha(n);
        }

        private void poe(float[] o, int i, double... q) {
            for (int j = 0; j < 4; j++) {
                o[i * 4 + j] = (float) q[j];
            }
        }

        void livra() {
            raio.free();
            fagulha.free();
        }
    }

    private record Bloco(BlockState estado, float x, float y, float z, float h, float s, float em, float g, float gira, int luz, float[] on, Vector3f v, Vector3f onde, float[] angulo) {
    }

    private static Mesh grade(int na, int nb) {
        float[] q = new float[(na + 1) * (nb + 1) * 3];
        int[] ix = new int[na * nb * 6];
        int o = 0, k = 0;
        for (int i = 0; i <= na; i++) {
            for (int j = 0; j <= nb; j++) {
                q[o++] = i / (float) na;
                q[o++] = j / (float) nb;
                q[o++] = 0;
                if (i < na && j < nb) {
                    int e = i * (nb + 1) + j;
                    for (int x : new int[] {e, e + nb + 1, e + 1, e + 1, e + nb + 1, e + nb + 2}) {
                        ix[k++] = x;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, q);
    }

    public AtoClash(Duel d, double agora) {
        // nobody's: no pose of either side may cut it
        super(-1, -40 - d.id, d.chaoEm(.5f), d.reto(), agora);
        this.d = d;
        cena = "vegeta";
        bloom = .34f;
        brilhoSo = true;
        r = new UltGl.Sorte(77 + d.id);
        a = Cor.de(d.rgbA);
        b = Cor.de(d.rgbB);
        la = new Lado(a, 1, 3, 7);
        lb = new Lado(b, 5, 60, 90);
        lote(poeira.l);
        lote(fumo.l);
        fumo.l.u.set("uSobe", .8f).set("uCl", .42f, .40f, .40f).set("uEs", .16f, .15f, .15f);
        nu.set("uCA", a.cor).set("uCB", b.cor).set("uFA", a.fundo).set("uFB", b.fundo).set("uPal", 0);
        v.set("uVala", 0, 0, 0, 0).set("uValaQ", 0, 1, 0).set("uCorL", a.luz);
        levanta();
    }

    // The ground's own blocks, waiting for the push to lift them.
    private void levanta() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !d.noChao()) {
            return;
        }
        for (int i = 0, n = n(BLOCOS); i < n; i++) {
            float s = i % 2 == 0 ? -1 : 1, k = i / (float) n;
            boolean grande = r.f() < .22f;
            Vector3f q = la(s * (2.8f + 9 * (float) Math.pow(r.f(), .8)), 0, (r.f() - .5f) * Math.min(25, d.longe * .84f));
            float h = .5f + 5.2f * (float) Math.pow(r.f(), 1.5), t = grande ? .7f + .5f * r.f() : .16f + .34f * r.f(), g = r.f() * 6, gi = .4f + 1.3f * r.f();
            int x = Mth.floor(ancora.x + q.x), z = Mth.floor(ancora.z + q.z), y = ClientHeights.noLeaves(level, x, z) - 1;
            BlockPos em = new BlockPos(x, y, z);
            if (Math.abs(y + 1 - ancora.y - pe.y) > 6 || !level.isLoaded(em)) {
                continue;
            }
            BlockState e = level.getBlockState(em);
            if (e.isAir() || !e.getFluidState().isEmpty()) {
                continue;
            }
            blocos.add(new Bloco(e, q.x, (float) (y + 1 - ancora.y), q.z, h, t, .12f + .8f * k, g, gi, LevelRenderer.getLightColor(level, em.above()), new float[1], new Vector3f(), new Vector3f(Float.NaN), new float[] {g}));
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    // ---------- what the duel tells it ----------

    // The dust and light that run out over the ground.
    public void anelNovo(Vec3 onde, float dura, float abre, float e, float espera) {
        anelC.set(rel(onde));
        anelC.y = UltCena.chao(ancora, anelC.x, anelC.z, anelC.y - 1.5f);
        wAnel = w + espera;
        anelDura = dura;
        anelAbre = abre;
        anelE = e;
    }

    // The body went through a wall.
    public void pedra(Vec3 onde) {
        Vector3f q = rel(onde).add(0, 3, 0);
        poeira.leva(r, w, n(34), q, w, .15f, 2.5f, false, 9, 4, 1.9f, 1.5f, -1, 0, -6);
    }

    public void explode() {
        c.set(rel(d.boom));
        c.y = d.chaoBoom ? (float) (d.ground - ancora.y) : c.y - 1;
        wBoom = w;
        tw = 0;
        alcance = d.size;
        way = new Vector3f((float) d.way.x, (float) d.way.y, (float) d.way.z);
        rumo(d.way.x, d.way.z);
        fim = new Final();
        float bl = alcance, cr = bl * 1.05f;
        if (d.chaoBoom) {
            poeira.roda(r, w, n(60), c, w + .10f, .25f, cr * 1.05f, bl * 3, 2.4f, 2.4f, bl * .19f);
            poeira.leva(r, w, n(26), new Vector3f(c).add(0, .3f, 0), w + .75f, .7f, cr * .65f, false, 2.4f, 5.5f, 2.9f, bl * .27f, -1, 0, .05f);
        }
    }

    // What is left of who won, thrown out: the winner's own way of blowing up, bigger.
    private final class Final {
        private final List<Runnable> ls = new ArrayList<>();
        private final List<Lote> suaves = new ArrayList<>(), duros = new ArrayList<>();
        private final List<Runnable> solta = new ArrayList<>();

        Final() {
            if (d.quem == 0) {
                um(a, 1.1f, 0);
                um(b, 1, .05f);
            } else {
                um(d.quem > 0 ? a : b, 1.32f, 0);
            }
        }

        private void um(Cor s, float esc, float atr) {
            float bl = alcance;
            Vector3f meio = new Vector3f(c).add(0, .7f, 0);
            Mesh[] bola = new Mesh[1];
            Vals u = s.em(new Vals()).set("uH", 3).set("uPu", 0).set("uDi", 0, 0, 1);
            boolean jatos = s.est == Cor.JATOS;
            if (s.est == Cor.SOL) {
                Astro o = new Astro(true, 13, .055f);
                solta.add(o::livra);
                ls.add(() -> {
                    if (tw > 0 && tw < 4.6f) {
                        float rr = bl * 1.35f * esc * eo(tw / 1.1f, 4), fr = su((tw - 1.2f) / 2);
                        o.desenha(AtoClash.this, c, rr, rr * .62f * (1 - .35f * su((tw - 2.4f) / 2)), tw * .1f, .5f * exp(-tw * 2.2f) - .1f * fr, fr, su((tw - 1.9f) / 2.5f), false);
                    }
                });
                return;
            }
            if (jatos) {
                Lote j = lote(new Lote("cl_jato", UltGl.ALFA, s.pal, () -> GokuPecas.fita(44), 3, 4, 5, 4, 4, 4, 7, 2));
                s.em(j.u);
                GokuPecas.parte(j, r, n(22), meio, bl * esc, rx, rz, w + atr, 1.7f, bl * .13f * esc, d.quem == 0, (x, z) -> d.chaoBoom ? chao(x, z, c.y, 9) + .1f : c.y - bl);
                suaves.add(j);
            } else {
                boolean so = s.est == Cor.SOPRO && d.quem != 0;
                int pal = s.pal == 4 ? VegetaPecas.OURO : VegetaPecas.ROXO;
                Estouro o = new Estouro(so ? Forma.SOPRO : Forma.COROA, pal);
                lote(o.l);
                duros.add(o.l);
                if (so) {
                    o.um(w, meio, w + atr, bl * .95f * esc, 2.2f, .26f, .44f, eixo(0, .42f, 1));
                    o.um(w, GokuPecas.vira(0, -.4, -1, rx, rz).add(c), w + atr + .05f, bl * .72f * esc, 1.5f, .16f, .83f, eixo(-.12f, 1, .1f));
                } else {
                    o.um(w, new Vector3f(c).add(0, -.2f, 0), w + atr, bl * 1.05f * esc, 2, .22f, .37f, eixo(.05f, 1, .22f));
                    o.um(w, new Vector3f(c).add(0, -.5f, 0), w + atr + .06f, bl * .66f * esc, 1.3f, .15f, .71f, eixo(-.1f, 1, .05f));
                }
                Gotas g = new Gotas(pal, 15, false);
                lote(g.l);
                duros.add(g.l);
                for (int i = n(170); i > 0; i--) {
                    double an = r.d() * 6.283, k = .35 + .65 * r.d(), x = Math.cos(an), z = Math.sin(an);
                    g.joga(w, GokuPecas.vira(x, .8, z, rx, rz).add(c), GokuPecas.vira(x * k * 15, 9 + 14 * r.d(), z * k * 15 + 4, rx, rz), w + atr + .02f + .1f * r.f(), .8f + r.f(), .06f + .2f * r.f() * r.f(), .11f);
                }
            }
            // the light it opens with
            ls.add(() -> {
                float dura = jatos ? .9f : .6f, some = jatos ? su((tw - .12f) / .7f) : su((tw - .06f) / .4f);
                float rr = jatos ? bl * .55f * esc * eo(tw / .1f, 2) * (1 - .6f * su((tw - .1f) / .8f)) : bl * .5f * esc * eo(tw / .08f, 2);
                if (tw > 0 && tw < dura && some < 1) {
                    if (bola[0] == null) {
                        bola[0] = UltGl.sphere(24, 16);
                    }
                    desenha("cl_luz", bola[0], 0, UltGl.ALFA, u.set("uO", c.x, c.y + (jatos ? 1.2f : 1), c.z, rr).set("uK", tw * 2).set("uFo", 1 - some));
                }
            });
            solta.add(() -> {
                if (bola[0] != null) {
                    bola[0].free();
                }
            });
        }

        private Vector3f eixo(float x, float y, float z) {
            return GokuPecas.vira(x, y, z, rx, rz);
        }
    }

    // ---------- time ----------

    @Override
    float fim() {
        return acabou >= 0 ? acabou : 1e8f;
    }

    private float acabou = -1;
    private boolean tingiu;

    // The duel is over and its pieces have died off, or the server stopped talking about it.
    public void larga(float depois) {
        if (acabou < 0) {
            acabou = t + depois;
        }
    }

    public boolean vivo() {
        return UltCena.temAto(this);
    }

    @Override
    boolean dura() {
        return true;
    }

    @Override
    float vale() {
        // the light of the place is this one's while it goes on
        return 3;
    }

    @Override
    Vec3 centro() {
        return tw >= 0 ? mundo(c) : d.ponto(UltCena.parcial());
    }

    @Override
    boolean quieto() {
        return tw > 3.6f;
    }

    // ---------- the frame ----------

    @Override
    void quadro(double agora) {
        float pt = UltCena.parcial();
        d.anda(pt);
        float q = d.q(pt), I = d.I, x = d.x(pt);
        int f = d.fase;
        rt += dt;
        // the dust is out of the way of who fell, and what is left of it clears off fast (the player is about to fight on)
        dw = dt * d.ritmo(q) * (f < Clash.FIM ? 1 : q < .5f && f == Clash.FIM ? 5 : 2.2f);
        w += dw;
        if (tw >= 0) {
            tw = w - wBoom;
        }
        volLiga = false;
        solidas = true;
        boolean vivo = f <= Clash.ARRASTA && tw < 0, corre = f == Clash.CORRE, puxa = f == Clash.ARRASTA, des = f == Clash.DESINT, calmo = des && q < T_ROSTO;
        p.set(rel(d.ponto(pt)));
        bola = d.bolaB > 0 || d.bolaA > 0;
        Vec3 perde = d.perdedor(pt);
        if (perde != null) {
            quem.set(rel(perde));
        }
        float kr = corre ? (float) Math.pow(cl(q / .6f, 0, 1), 1.7) : puxa || des ? 1 : 0;
        // --- the ball of the two ---
        float abre = f == Clash.ENCONTRO ? q < .16f ? 1.5f : mx(1.5f, 1, su((q - .16f) / .5f)) : 1;
        float contrai = f == Clash.SEGURA ? mx(1, .34f, su(q / .42f)) + .06f * sin(rt * 90) : corre ? mx(.5f, 1.5f, kr) : des ? .5f + 1.5f * su((q - T_ROSTO) / 1.6f) : puxa ? .30f : 1;
        rn = (bola ? .85f : .95f) * (.95f + 1.15f * I) * abre * contrai * (1 + .07f * (d.soco[0] + d.soco[1])) * (d.classes > 2 && !bola ? 1.25f : 1);
        solta = f == Clash.SEGURA ? .5f : 1;
        manda = !vivo || calmo ? 0 : f == Clash.SEGURA ? .12f : corre ? .8f : puxa || des ? .62f : f == Clash.ENCONTRO ? su((q - .5f) / .3f) : 1;
        raios = !vivo || calmo ? 0 : des ? .10f : f == Clash.ENCONTRO ? q > .5f ? .9f : 0 : f == Clash.DISPUTA ? .16f + .62f * I : f == Clash.SEGURA ? 1 : corre ? .8f : .35f;
        soltas = !vivo || calmo || f == Clash.SEGURA ? 0 : des ? .25f : f == Clash.DISPUTA ? .35f + .65f * I : corre || puxa ? 1 : su((q - .5f) / .1f);
        if (!vivo || calmo) {
            rn = 0;
        }
        if (des && !tingiu) {
            // only the winner's light is left in it
            tingiu = true;
            Cor s = d.quem < 0 ? b : a;
            nu.set("uCA", s.cor).set("uCB", s.cor).set("uFA", s.fundo).set("uFB", s.fundo);
        }
        nu.set("uK", rt).set("uO", p.x, p.y, p.z, rn).set("uDi", (float) d.axis.x, (float) d.axis.y, (float) d.axis.z).set("uM", -x * .8f).set("uAp", f == Clash.SEGURA ? 1 : I * .5f).set("uFo", 1);
        if (vivo) {
            terra(f, q, I);
        }
        // --- the dust that runs out ---
        if (d.noChao() || tw >= 0 && d.chaoBoom) {
            anel(anelC, w - wAnel, anelDura, anelAbre, anelE, 14);
        }
        luzes(f, q, I, x, calmo, des);
        // --- the ground ---
        v.set("uImp", tw >= 0 ? c.x : pe.x, tw >= 0 ? c.y : pe.y, tw >= 0 ? c.z : pe.z);
        v.set("uVento", vivo ? .7f + 1.3f * I : tw >= 0 ? 3 * exp(-tw * 1.1f) : 0);
        v.set("uR", tw >= 0 ? alcance * 1.05f : 1).set("uBrasa", tw >= 0 && d.chaoBoom ? exp(-tw * .55f) * (1 - su((tw - 3) / 1.2f)) : 0);
        Cor k = d.quem != 0 ? d.quem > 0 ? a : b : x < 0 ? b : a;
        v.set("uQ1", k.luz[0] * .62f, k.luz[1] * .62f, k.luz[2] * .62f).set("uQ2", Math.min(1.1f, k.cor[0] * .5f + .55f), Math.min(1.1f, k.cor[1] * .5f + .55f), Math.min(1.1f, k.cor[2] * .5f + .55f));
        tela(f, q, I, des);
        if (des && d.fraco && q > T_ROSTO) {
            cinzas(q);
        }
        if (f == Clash.FIM && !d.fraco && perde != null && d.quem != 0) {
            for (int i = agora(r, 8); i > 0; i--) {
                fumo.um(w, new Vector3f(quem).add((r.f() - .5f) * .7f, .3f + .4f * r.f(), (r.f() - .5f) * .7f), GokuPecas.v3((r.d() - .5) * .5, 1.1 + .9 * r.d(), (r.d() - .5) * .5), w, 1.1f + r.f(), .09f + .16f * r.f(), quem.y);
            }
        }
        faseVista = f;
    }

    // Dust off both sides of the trench, under the feet of the two, and behind who is carried away.
    private void terra(int f, float q, float I) {
        if (!d.noChao()) {
            return;
        }
        if (faseVista < 0) {
            for (float z : new float[] {0, 1}) {
                poeira.roda(r, w, n(16), rel(d.chaoEm(z)), w, .05f, .7f, 7, 1, .9f, .4f);
            }
        }
        if (f == Clash.ENCONTRO && q > .16f || f == Clash.DISPUTA) {
            for (int i = agora(r, 16); i > 0; i--) {
                float z = (r.f() - .5f) * Math.min(24, d.longe - 4), s = r.f() < .5f ? 1 : -1, c = exp(-(z / 6) * (z / 6));
                Vector3f o = la(s * (1.2f + 2.6f * c), 0, z);
                float h = UltCena.chao(ancora, o.x, o.z, -9000);
                if (Math.abs(h - o.y) < 6) {
                    o.y = h + .1f;
                    poeira.um(w, o, GokuPecas.vira(s * (3 + 5 * r.d()) * (.6 + c), .5 + 1.8 * r.d(), z * .25, rx, rz), w, .9f + .9f * r.f(), (.35f + .55f * r.f()) * (.7f + .8f * c), h);
                }
            }
            for (int i = agora(r, 10); i > 0; i--) {
                boolean A = r.f() < .5f;
                Vector3f o = rel(d.pes(A, UltCena.parcial())).add((r.f() - .5f) * 1.1f, .06f, (r.f() - .5f) * 1.1f);
                poeira.um(w, o, GokuPecas.vira((r.d() - .5) * 4, .5 + r.d(), (A ? -1 : 1) * (2 + 4 * r.d()), rx, rz), w, .6f + .6f * r.f(), .16f + .26f * r.f(), o.y);
            }
        }
        if (f == Clash.ARRASTA) {
            float dx = (float) d.way.x, dz = (float) d.way.z;
            for (int i = agora(r, 108); i > 0; i--) {
                float s = r.f() < .5f ? 1 : -1, fora = 1 + 1.4f * r.f(), tras = 2.5f * r.f();
                Vector3f o = new Vector3f(quem).add(dz * s * fora - dx * tras, 0, -dx * s * fora - dz * tras);
                float h = UltCena.chao(ancora, o.x, o.z, -9000);
                if (Math.abs(h - o.y) < 5) {
                    double l = s * (4 + 5 * r.d()), fr = 2 + 5 * r.d();
                    poeira.um(w, o.setComponent(1, h + .1f), GokuPecas.v3(dz * l + dx * fr, 1 + 3 * r.d(), -dx * l + dz * fr), w, 1 + 1.3f * r.f(), .5f + .8f * r.f(), h);
                }
            }
        }
    }

    private void luzes(int f, float q, float I, float x, boolean calmo, boolean des) {
        float pis = .93f + .07f * sin(rt * 31);
        if (tw >= 0) {
            float k = exp(-tw * 1.5f), bl = alcance;
            Cor s = d.quem < 0 ? b : a;
            v.set("uCorL", s.luz);
            luz(new Vector3f(c).add(0, bl * .6f, 0), 2, bl * 2.6f, 1.7f * k * s.fl);
            if (d.quem == 0) {
                luzB(new Vector3f(c).add(0, bl * .6f, 0), bl * 2.4f, 1.2f * k * b.fl);
            }
            return;
        }
        if (des) {
            Cor s = d.quem < 0 ? b : a;
            v.set("uCorL", s.luz);
            float k = calmo ? .25f + 1.1f * (float) Math.pow(q / T_ROSTO, 2) : .8f, l = calmo ? 3.2f : 1.5f;
            luz(new Vector3f(quem).add((float) -d.way.x * l, 1.7f, (float) -d.way.z * l), 1, 9, k * s.fl);
            return;
        }
        float k = (f == Clash.ENCONTRO ? q < .17f ? .12f : 1.5f * exp(-(q - .17f) * 1.2f) + .3f : f == Clash.SEGURA ? mx(.9f, .3f, su(q / .4f)) : .5f + .75f * I) * pis;
        float alto = p.y - pe.y, ba = Math.min(1, (.45f + .55f * su((alto - .8f) / 4)) * (bola ? 1 : 2));
        float l1 = k * (1 + .3f * x) * ba * .8f * a.fl, l2 = k * (1 - .3f * x) * .7f * ba * b.fl;
        if (d.classes > 2) {
            float teto = Math.min(1, .5f / Math.max(.01f, l1 + l2));
            l1 *= teto;
            l2 *= teto;
        }
        v.set("uCorL", a.luz);
        luz(GokuPecas.vira(-.5, 1.4, -2.2, rx, rz).add(p), 1.2f, 9 + 9 * I, l1);
        luzB(GokuPecas.vira(.5, 1.4, 2.2, rx, rz).add(p), 9 + 9 * I, l2);
    }

    // The second light is the other side's.
    private void luzB(Vector3f o, float alcance, float quanto) {
        luz2(o, alcance, quanto);
        v.set("uCorL2", b.luz);
    }

    private void tela(int f, float q, float I, boolean des) {
        Vec3 o = mundo(p);
        for (Duel.Onda e : d.ondas) {
            float k = e.idade() / .6f;
            if (k >= 0 && k < 1) {
                Tinta.dobra(e.onde() == null ? o : e.onde(), e.raio(), .75f * e.forca() * (1 - k), 2, eo(k, 2));
            }
        }
        if (f == Clash.SEGURA) {
            Tinta.dobra(o, 9, .7f * su(q / .5f), 0, 0);
        } else if (f == Clash.DISPUTA && I > .6f) {
            Tinta.dobra(o, rn * 3.2f, .18f, 1, 0);
        }
        if (d.meu() && (f == Clash.CORRE || f == Clash.ARRASTA)) {
            ScreenFx.sustainBlur(o, f == Clash.CORRE ? .4f : .22f);
        }
    }

    // ---------- the blocks that rise ----------

    @Override
    boolean blocos(Vec3 cam) {
        if (blocos.isEmpty() || tw > 3) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        int f = d.fase;
        float I = d.I;
        boolean vivo = tw < 0, voam = f >= Clash.DESINT || !vivo, fuga = vivo && f >= Clash.CORRE;
        for (int i = 0; i < blocos.size(); i++) {
            Bloco o = blocos.get(i);
            if (vivo && I > o.em * .95f) {
                o.on[0] = Math.min(1, o.on[0] + dw * 1.1f);
            }
            float on = o.on[0];
            if (on <= 0) {
                continue;
            }
            float x, y, z, s = o.s, ax, ay, az;
            if (voam || f == Clash.CORRE && Math.abs((o.x - p.x) * rx + (o.z - p.z) * rz) < 4 || !Float.isNaN(o.onde.x)) {
                if (Float.isNaN(o.onde.x)) {
                    Vector3f de = fuga ? p : c;
                    float dx = o.x - de.x, dz = o.z - de.z, l = (float) Math.sqrt(dx * dx + dz * dz) + .1f, k = fuga ? 9 : 34 * exp(-l / 22);
                    o.onde.set(o.x, o.y + o.h * su(on) + o.s / 2, o.z);
                    o.v.set(dx / l * k, 3 + k * .35f * GokuPecas.ha(i), dz / l * k);
                }
                o.v.y -= 21 * dw;
                o.onde.add(o.v.x * dw, o.v.y * dw, o.v.z * dw);
                float h = UltCena.chao(ancora, o.onde.x, o.onde.z, o.y - 3) + s / 2;
                if (o.onde.y < h) {
                    o.onde.y = h;
                    o.v.set(0);
                } else {
                    o.angulo[0] += o.gira * dw * 4;
                }
                x = o.onde.x;
                y = o.onde.y;
                z = o.onde.z;
                float g = o.angulo[0];
                ax = g;
                ay = g * .7f;
                az = g * .4f;
                // what lies there when all is over goes back into the ground
                s *= 1 - su((tw - 2) / .8f);
            } else {
                float k = su(on);
                x = o.x + .04f * I * sin(rt * 50 + i);
                y = o.y + o.h * k * (.7f + .5f * I) + .12f * sin(rt * 1.7f + o.g) * k + o.s / 2 - .3f * (1 - k);
                z = o.z;
                ax = o.g + o.gira * k * .8f + .1f * sin(rt + i);
                ay = o.g * 2 + rt * .12f * o.gira;
                az = o.gira * k;
                s *= Math.min(1, on * 5);
            }
            // never in the eye of the camera
            s *= su(((float) cam.distanceTo(new Vec3(ancora.x + x, ancora.y + y, ancora.z + z)) - 2.5f) / 3.5f);
            if (s <= .01f) {
                continue;
            }
            pose.pushPose();
            pose.translate(ancora.x + x - cam.x, ancora.y + y - cam.y, ancora.z + z - cam.z);
            pose.mulPose(new Quaternionf().rotationXYZ(ax, ay, az));
            pose.scale(s, s, s);
            pose.translate(-.5, -.5, -.5);
            WorldBlocks.single(mc.getBlockRenderer(), o.estado, pose, source, o.luz);
            pose.popPose();
        }
        source.endBatch();
        return true;
    }

    // ---------- who is erased ----------

    private boolean some(LivingEntity e) {
        return d.fraco && d.quem != 0 && e.getId() == (d.quem > 0 ? d.bId : d.aId) && (d.fase == Clash.DESINT && d.q(UltCena.parcial()) > T_ROSTO || d.fase == Clash.ARRASTA || tw >= 0);
    }

    @Override
    boolean molda(LivingEntity e, PoseStack pose, float partial) {
        if (copiando || !some(e)) {
            return false;
        }
        pose.pushPose();
        pose.scale(.001f, .001f, .001f);
        return true;
    }

    // Each bit of ash comes off a point of the body as it is in that moment and is carried away by the blow.
    private void cinzas(float q) {
        int n = n(LASCAS);
        LivingEntity e = d.corpo();
        if (e == null) {
            return;
        }
        Corpo copia = null;
        if (cin == null) {
            cin = new float[LASCAS * 8];
            nasce = new float[LASCAS][];
        }
        for (int i = 0; i < n; i++) {
            float t0 = T_ROSTO + .45f + (T_DES - T_ROSTO - .75f) * (float) Math.pow(GokuPecas.ha(i * 1.3 + 4), .8);
            if (q < t0 || nasce[i] != null) {
                continue;
            }
            if (copia == null && (copia = copia(e)) == null) {
                return;
            }
            List<float[]> pts = copia.pontos();
            int face = (int) (r.f() * (pts.size() / 4)) * 4;
            float s = r.f(), u = r.f(), an = r.f() * 6.283f, fo = .3f + 1.1f * r.f(), vai = 1.6f + 2.8f * r.f();
            float[] A = pts.get(face), B = pts.get(face + 1), D = pts.get(face + 3), o = new float[13];
            for (int j = 0; j < 3; j++) {
                o[j] = A[j] + (B[j] - A[j]) * s + (D[j] - A[j]) * u + (j == 0 ? quem.x : j == 1 ? quem.y : quem.z);
            }
            Vector3f ve = new Vector3f((float) d.way.z * Mth.cos(an) * fo + (float) d.way.x * vai, .35f + Mth.sin(an) * fo * .8f, (float) -d.way.x * Mth.cos(an) * fo + (float) d.way.z * vai);
            o[3] = ve.x;
            o[4] = ve.y;
            o[5] = ve.z;
            o[6] = q;
            o[7] = .7f + 1.1f * r.f();
            o[8] = r.f() * 6;
            o[9] = 2 + 7 * r.f();
            o[10] = .035f + .06f * r.f();
            nasce[i] = o;
        }
        if (copia != null) {
            copia.livra();
        }
    }

    private static Corpo copia(LivingEntity e) {
        copiando = true;
        try {
            return Corpo.de(e);
        } finally {
            copiando = false;
        }
    }

    private void desfaz(float q) {
        LivingEntity e = d.corpo();
        float vida = .985f * (float) Math.pow(cl((q - T_ROSTO - .45f) / (T_DES - T_ROSTO - .65f), 0, 1), 1.25);
        Corpo o = e == null ? null : copia(e);
        if (o != null) {
            o.desfaz(this, vida, .05f);
            o.livra();
        }
        if (nasce == null) {
            return;
        }
        int k = 0;
        float[] A = new float[LASCAS * 4], B = new float[LASCAS * 4];
        for (int i = 0; i < nasce.length; i++) {
            float[] c = nasce[i];
            float u = c == null ? -1 : q - c[6];
            if (u < 0 || u > c[7]) {
                continue;
            }
            float z = u * u * 1.4f + u * .5f;
            A[k * 4] = c[0] + c[3] * z + .12f * sin(u * 9 + i);
            A[k * 4 + 1] = c[1] + c[4] * z + .10f * sin(u * 7 + i * 2);
            A[k * 4 + 2] = c[2] + c[5] * z;
            A[k * 4 + 3] = c[10] * (1 - .8f * su(u / c[7]));
            B[k * 4] = c[8] + u * c[9];
            B[k * 4 + 1] = c[8] * 2 + u * c[9];
            B[k * 4 + 2] = u * c[9];
            k++;
        }
        if (k > 0) {
            if (lascas == null) {
                lascas = UltGl.cube().each(3, 4, cinA = A).each(5, 4, cinB = B);
            } else {
                System.arraycopy(A, 0, cinA, 0, k * 4);
                System.arraycopy(B, 0, cinB, 0, k * 4);
                lascas.change(3, k * 4);
                lascas.change(5, k * 4);
            }
            desenha("cl_lasca", lascas, k, UltGl.SOLIDA, sols);
        }
    }

    private float[] cinA, cinB;

    // ---------- drawing ----------

    @Override
    void malhas() {
        float q = d.q(UltCena.parcial());
        if (d.fase == Clash.DESINT && d.fraco && q > T_ROSTO) {
            // the light behind who is erased, then the body against it
            if (sol == null) {
                sol = new Mesh(new int[] {0, 1, 2, 2, 1, 3}).data(0, 3, -.5f, -.5f, 0, .5f, -.5f, 0, -.5f, .5f, 0, .5f, .5f, 0);
            }
            float k = su((q - T_ROSTO) / 1.5f), rr = mx(1.4f, 5.2f, k) * (1 + .05f * sin(rt * 47));
            float[] l = (d.quem < 0 ? b : a).luz;
            desenha("cl_sol", sol, 0, UltGl.ALFA, sols.set("uO", quem.x - (float) d.way.x * .75f, quem.y + 1.5f, quem.z - (float) d.way.z * .75f, rr).set("uPiso", quem.y + .2f)
                    .set("uCor", .35f + .85f * l[0], .35f + .85f * l[1], .35f + .85f * l[2]));
            desfaz(q);
        }
        if (fim != null) {
            for (Lote l : fim.duros) {
                l.desenha(this, w);
            }
        }
    }

    @Override
    void frente() {
        poeira.l.desenha(this, w);
        fumo.l.desenha(this, w);
        if (fim != null) {
            for (Lote l : fim.suaves) {
                l.desenha(this, w);
            }
            fim.ls.forEach(Runnable::run);
        }
        if (rn <= .004f) {
            return;
        }
        float I = d.I, x = d.x(UltCena.parcial());
        boolean puxa = d.fase == Clash.ARRASTA || d.fase == Clash.DESINT;
        Vector3f paraA = new Vector3f((float) -d.axis.x, (float) -d.axis.y, (float) -d.axis.z), paraB = new Vector3f(paraA).negate();
        float al = 2.4f + 2.5f * I;
        if (manda > .01f) {
            if (leque == null) {
                leque = grade(26, 120);
            }
            // a ball does not open: the light runs back over its skin
            leque(la, paraA, al * fl(0, x, puxa), d.bolaA > 0);
            leque(lb, paraB, al * fl(1, x, puxa), d.bolaB > 0);
        }
        if (soltas > .01f) {
            for (Lado l : new Lado[] {la, lb}) {
                Vector3f o = l == la ? paraA : paraB;
                desenha("cl_fagulha", l.fagulha, n(SOLTAS), UltGl.ALFA, l.fag.set("uK", w).set("uC", p.x, p.y, p.z, rn).set("uD", o.x, o.y, o.z).set("uE", 13 + 13 * I, .07f + .05f * I, soltas, 0));
            }
        }
        if (raios > .01f) {
            for (Lado l : new Lado[] {la, lb}) {
                desenha("cl_relampago", l.raio, n(FIOS), UltGl.ALFA, l.rel.set("uK", l == la ? rt : rt + 5).set("uC", p.x, p.y, p.z, rn).set("uE", (4 + 7 * I) * solta, .035f + .03f * I, raios, 0));
            }
        }
        if (nucleo == null) {
            nucleo = UltGl.sphere(28, 18);
        }
        desenha("cl_nucleo", nucleo, 0, UltGl.ALFA, nu);
    }

    private void leque(Lado l, Vector3f para, float alcance, boolean bola) {
        Vector3f o = bola ? new Vector3f(para).negate() : para;
        desenha("cl_leque", leque, 0, UltGl.ALFA, l.leq.set("uK", rt * .9f).set("uC", p.x, p.y, p.z).set("uD", o.x, o.y, o.z)
                .set("uL", alcance * (bola ? 1.15f : 1), rn * (bola ? .95f : .72f), bola ? -.55f : .62f, manda * (bola ? .9f : 1)));
    }

    private float fl(int l, float x, boolean puxa) {
        return (puxa && d.quem != 0 && d.quem > 0 == (l == 1) ? 0 : 1) * (1 - .35f * (l == 1 ? -x : x) + .5f * (d.sh[1 - l] >= 0 ? 1 : 0)) * manda;
    }

    @Override
    void livra() {
        super.livra();
        la.livra();
        lb.livra();
        for (Mesh m : new Mesh[] {leque, nucleo, sol, lascas}) {
            if (m != null) {
                m.free();
            }
        }
        if (fim != null) {
            fim.solta.forEach(Runnable::run);
        }
    }
}
