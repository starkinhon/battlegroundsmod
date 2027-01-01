// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.joml.Matrix4d;
import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

// Luffy's sixteen moves before the Gear 5 (forja/luffy-remake, the page Stark approved 2026-12-30): with no Gear, Gear 2, 3
// and 4. Only how they look: when they land, how far they reach and what they break is still the server's (LuffyMoves), and
// his body, the target squashed and the captions are still LuffyFx's. LuffyFx starts one when he fires (nasce) and tells it
// every frame where his shoulders and the target are (segue); it goes on by itself until its last puff is gone.
//
// Where this can't run (low quality, shader packs, simple effects) LuffyFx draws the look it had.
public final class LuffyPele {
    private static final List<LfGolpe> GOLPES = new ArrayList<>();
    private static final float[] SEM = {0, 0, 0};

    // Who fires it, when, from where (his feet), the point the blow lands on (the near side of the target) and
    // the ground the target stands on.
    record Pedido(int dono, double t0, Vec3 pes, Vec3 alvo, Vec3 base, G5Pecas.Pele pele) {
    }

    private LuffyPele() {
    }

    public static boolean on() {
        return UltCena.on();
    }

    public static boolean active() {
        return !GOLPES.isEmpty();
    }

    public static void clear() {
        GOLPES.forEach(g -> g.P.livra());
        GOLPES.clear();
    }

    // key 0 to 3 (Z, X, C, V), gear 0 to 3 (none, 2, 3, 4)
    public static void nasce(int id, int key, int gear, Vec3 pes, Vec3 alvo, Vec3 base) {
        LfGolpe g = null;
        if (on() && key < 4 && gear < 4) {
            Pedido p = new Pedido(id, Tinta.agora(), pes, alvo, base, G5Cena.pele(id));
            g = switch (gear * 4 + key) {
                case 0 -> new LfBase.Pistol(p);
                case 1 -> new LfBase.Gatling(p);
                case 2 -> new LfBase.Bazooka(p);
                case 3 -> new LfBase.Rifle(p);
                case 4 -> new LfGear2.Pistol(p);
                case 5 -> new LfGear2.Gatling(p);
                case 6 -> new LfGear2.Bazooka(p);
                case 7 -> new LfGear2.Mergulho(p);
                case 8 -> new LfGear3.Pistol(p);
                case 9 -> new LfGear3.Gatling(p);
                case 10 -> new LfGear3.Magnum(p);
                case 11 -> new LfGear3.Fusen(p);
                case 12 -> new LfGear4.Kong(p);
                case 13 -> new LfGear4.Organ(p);
                case 14 -> new LfGear4.Leo(p);
                case 15 -> new LfGear4.King(p);
                default -> null;
            };
        }
        for (LfGolpe o : GOLPES) {
            if (o.dono == id) {
                o.solto = true;
            }
        }
        if (g != null) {
            g.arma();
            GOLPES.add(g);
            if (g.ceu) {
                UltCena.tarde(g);
            }
        }
    }

    private static LfGolpe de(int id) {
        for (LfGolpe g : GOLPES) {
            if (g.dono == id && !g.solto) {
                return g;
            }
        }
        return null;
    }

    // What his body does while a move of his is drawn here: which arms are the scene's own.
    public record Corpo(boolean semDireito, boolean semEsquerdo, double pulo, boolean some, double giro, double incha) {
    }

    // Every frame of the move, from LuffyFx: his shoulders and the point the blow lands on, in the world. Null = not drawn here.
    public static Corpo segue(int id, Vec3 direito, Vec3 esquerdo, Vec3 pes, Vec3 alvo, Vec3 base) {
        LfGolpe g = on() ? de(id) : null;
        if (g == null) {
            return null;
        }
        double s = Math.max(0, Tinta.agora() - g.t0);
        if (s < g.B) {
            g.mira(alvo, base);
        }
        g.pes = pes;
        g.ombros[0] = g.dentro(direito);
        g.ombros[1] = g.dentro(esquerdo);
        g.quadro(s);
        g.visto = true;
        return new Corpo(g.semDireito, g.semEsquerdo, g.pulo, g.some, g.giro, g.incha);
    }

    // Something sank into the Fusen at p and goes back along d. False = there is no balloon drawn here.
    public static boolean devolve(Vec3 p, Vec3 d) {
        for (LfGolpe g : GOLPES) {
            if (g instanceof LfGear3.Fusen f && !g.solto && g.origem.distanceToSqr(p) < 64) {
                f.devolve(p, d);
                return true;
            }
        }
        return false;
    }

    // The light camera of his own move (UltCena.lente), or null.
    static UltAto.Lente lente(net.minecraft.world.entity.Entity e) {
        LfGolpe g = e == null || !on() ? null : de(e.getId());
        if (g == null) {
            return null;
        }
        UltAto.Lente c = new UltAto.Lente();
        g.camera(c, Math.max(0, Tinta.agora() - g.t0));
        c.soma = true;
        return c;
    }

    // The ground and the bodies near take the blow's light (GokuFx.lightPass).
    public static LuaPele.Luz luz() {
        LfGolpe m = null;
        for (LfGolpe g : GOLPES) {
            if (!g.ceu && g.luzEm != null && g.luz > .03 && (m == null || g.luz > m.luz)) {
                m = g;
            }
        }
        return m == null ? null : new LuaPele.Luz(m.fora(m.luzEm), m.cor, (float) Math.min(1, m.luz), (float) m.alcance * 1.9f);
    }

    static void luzes() {
        for (LfGolpe g : GOLPES) {
            if (!g.ceu && g.luzEm != null && g.luz > .03) {
                Luzes.poe(g.fora(g.luzEm), g.cor, (float) g.luz, (float) g.alcance, g.dono);
            }
        }
    }

    public static void render(Vec3 cam) {
        if (GOLPES.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        double t = Tinta.agora();
        for (Iterator<LfGolpe> it = GOLPES.iterator(); it.hasNext();) {
            LfGolpe g = it.next();
            double s = t - g.t0;
            if (s < -3 || s > Math.max(g.fim, g.P.acaba()) || mc.level == null) {
                g.P.livra();
                it.remove();
            } else if (!g.visto) {
                g.quadro(Math.max(0, s));
            }
            g.visto = false;
        }
        if (GOLPES.isEmpty() || !on()) {
            return;
        }
        Matrix4f vista = new Matrix4f(RenderSystem.getModelViewMatrix()), lente = new Matrix4f(RenderSystem.getProjectionMatrix());
        LightTexture luzes = mc.gameRenderer.lightTexture();
        luzes.turnOnLightLayer();
        int claro = RenderSystem.getShaderTexture(2);
        UltGl.begin();
        try {
            UltGl.texture("uLuzes", claro);
            for (LfGolpe g : GOLPES) {
                UltCena.afunda(g.dono);
                g.P.comumChao = comuns(g, g.chao(), cam, vista, lente, t);
                Matrix4d ar = g.ar();
                V3 c = g.dentro(ar, cam);
                g.P.cam.copy(c);
                g.P.desenha(comuns(g, ar, cam, vista, lente, t), false);
            }
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("Luffy's moves failed to draw", e);
            clear();
            UltGl.falhou();
        } finally {
            UltGl.end();
            luzes.turnOffLightLayer();
        }
    }

    private static Vals comuns(LfGolpe g, Matrix4d cena, Vec3 cam, Matrix4f vista, Matrix4f lente, double t) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        V3 c = g.dentro(cena, cam);
        BlockPos p = BlockPos.containing(g.origem.add(0, 1, 0));
        float claro = Math.max(level.getBrightness(LightLayer.SKY, p) * UltCena.dia(level), level.getBrightness(LightLayer.BLOCK, p)) / 15f, r = mc.options.getEffectiveRenderDistance() * 16f;
        float[] n = RenderSystem.getShaderFogColor();
        Matrix4f m = new Matrix4f(vista).translate((float) (g.origem.x - cam.x), (float) (g.origem.y - cam.y), (float) (g.origem.z - cam.z)).mul(new Matrix4f(cena));
        V3 l = g.luzEm == null ? new V3() : g.luzEm;
        return new Vals().mat("viewMatrix", m).mat("projectionMatrix", lente).set("uCam", (float) c.x, (float) c.y, (float) c.z).set("uT", (float) (t % 1800))
                .set("uNoite", 1 - claro).set("uEscuro", (float) g.escuro).set("uDark", 1 - claro).set("uAmb", .25f, .27f, .4f).set("uDes", .15f)
                .set("uFog", r * .6f, r * .95f).set("uNevoa", r - Mth.clamp(r / 10, 4, 64), r).set("uGira", (float) g.yaw).set("uFogD", n[0], n[1], n[2]).set("uFogE", n[0], n[1], n[2])
                .set("uBola", (float) l.x, (float) l.y, (float) l.z).set("uBr", .3f).set("uAlc", (float) Math.max(1, g.alcance)).set("uLuz", (float) g.luz).set("uCorL", g.cor)
                .set("uLuz2", 0).set("uAlc2", 1).set("uBola2", SEM).set("uCorL2", SEM).set("uSombF", 0).set("uCinza", 0)
                // in first person, what is stuck to his own eyes thins out
                .set("uPerto", G5Cena.nosOlhos(g.dono) ? g.perto : 0);
    }
}
