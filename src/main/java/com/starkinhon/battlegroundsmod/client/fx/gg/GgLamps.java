// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.gg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;

import com.starkinhon.battlegroundsmod.client.compat.IrisCompat;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import com.starkinhon.battlegroundsmod.client.fx.ult.Luzes;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;

// At night everything of his that is light lights the world like a yellow lantern (Stark 2026-12-23; preview src/47luz.js):
// one pass over the scene's depth with up to 28 lamps, before the effects are drawn. What stands still close together
// becomes one lamp. By day it does nothing.
final class GgLamps {
    interface Sink {
        void lamp(Vec3 p, float w, float r, float cr, float cg, float cb);
    }

    private static final int MOST = 28;
    private static final double CELL = 9;
    private static final float R = 1, G = .56f, B = .14f;

    private record Lamp(Vec3 p, float w, float r, float cr, float cg, float cb) {
    }

    private static final class Sum {
        double x, y, z, w;
        float r;
    }

    private GgLamps() {
    }

    // How dark it is: 1 at night, .22 at sunset, 0 by day.
    private static float night() {
        float dark = Minecraft.getInstance().level.getSkyDarken(1);
        if (!Minecraft.getInstance().level.dimensionType().hasSkyLight()) {
            return .8f;
        }
        return Mth.clamp((.75f - dark) / .5f, 0, 1);
    }

    static void pass(RenderLevelStageEvent event, List<GgFx.Gate> gates, List<GgFx.Arm> arms, double T) {
        ShaderInstance sh = GgGl.lamps;
        if (sh == null || !FxConfig.attackLight() || IrisCompat.packOn() || FxPost.sceneDepth() <= 0) {
            return;
        }
        float amount = Math.max(night(), GgUlt.dark() * .6f);
        boolean outros = Luzes.quer();
        if (amount < .02f && !outros) {
            return;
        }
        List<Lamp> all = new ArrayList<>();
        Map<Long, Sum> cells = new HashMap<>();
        for (GgFx.Gate g : gates) {
            if (T >= g.born && g.op > .02f) {
                Vec3 p = g.p.add(g.d.x * .8, g.d.y * .8, g.d.z * .8);
                cell(cells, p, Mth.clamp(g.op, 0, 1) * (.55f + g.size * .22f) * (1 + g.kick * .8f) + 1e-4, 9 + g.size * 4 + (float) Math.max(0, p.y - GgFx.groundY(p.x, p.z) - 10) * .9f);
            }
        }
        for (GgFx.Arm a : arms) {
            if (T < a.born || a.still()) {
                continue;
            }
            Vec3 p = a.at(a.out - a.L * .5);
            if (a.flying()) {
                all.add(new Lamp(p, .85f * a.size, 9 + a.size * 4, R, G, B));
            } else {
                cell(cells, p.add(0, .8, 0), .42f * a.size * Mth.clamp(1 - a.dis, 0, 1) + 1e-4, 7 + a.size * 3);
            }
        }
        for (GgFx.Boom b : GgFx.BOOMS) {
            float t = (float) (T - b.t0()), k = t / b.dur();
            if (t >= 0 && k < 1) {
                float[] c = b.color() == null ? new float[] {R, G, B} : b.color();
                all.add(new Lamp(b.p().add(0, b.R() * .5, 0), 2.6f * (float) Math.pow(1 - k, 1.6) * Math.min(1, t * 25), 9 + b.R() * 4.5f, c[0], c[1], c[2]));
            }
        }
        Sink sink = (p, w, r, cr, cg, cb) -> all.add(new Lamp(p, w, r, cr, cg, cb));
        GgShip.lamps(sink);
        GgUlt.lamps(sink);
        GgPorta.lamps(sink);
        for (Sum q : cells.values()) {
            all.add(new Lamp(new Vec3(q.x / q.w, q.y / q.w, q.z / q.w), 1.15f * (float) Math.pow(q.w, .62), 1.35f * q.r * (1 + .10f * (float) Math.min(4, q.w)), R, G, B));
        }
        if (outros) {
            // other people's effects take their gold by day too
            int dono = UltCena.donoDe(UltCena.Quem.GILGAMESH);
            for (Lamp l : all) {
                Luzes.poe(l.p, new float[] {l.cr, l.cg, l.cb}, l.w * .7f, l.r * .4f, dono);
            }
        }
        if (all.isEmpty() || amount < .02f) {
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        if (all.size() > MOST) {
            all.sort((x, y) -> Double.compare(y.w * y.r / (12 + y.p.distanceTo(cam)), x.w * x.r / (12 + x.p.distanceTo(cam))));
        }
        int n = Math.min(MOST, all.size());
        float flicker = 1 + .05f * Mth.sin((float) (T * 13)) + .04f * Mth.sin((float) (T * 29));
        for (int m = 0; m * 4 < MOST; m++) {
            float[] p = new float[16], c = new float[16];
            for (int i = 0; i < 4 && m * 4 + i < n; i++) {
                Lamp l = all.get(m * 4 + i);
                p[i * 4] = (float) (l.p.x - cam.x);
                p[i * 4 + 1] = (float) (l.p.y - cam.y);
                p[i * 4 + 2] = (float) (l.p.z - cam.z);
                p[i * 4 + 3] = l.r;
                c[i * 4] = l.cr * l.w * flicker;
                c[i * 4 + 1] = l.cg * l.w * flicker;
                c[i * 4 + 2] = l.cb * l.w * flicker;
            }
            sh.safeGetUniform("Lp" + m).set(new Matrix4f().set(p));
            sh.safeGetUniform("Lc" + m).set(new Matrix4f().set(c));
        }
        sh.safeGetUniform("Count").set((float) n);
        sh.safeGetUniform("Amount").set(amount);
        var main = Minecraft.getInstance().getMainRenderTarget();
        sh.safeGetUniform("Texel").set(1f / main.width, 1f / main.height);
        sh.safeGetUniform("InverseProj").set(new Matrix4f(event.getProjectionMatrix()).invert());
        sh.safeGetUniform("ViewToWorld").set(new Matrix4f(event.getModelViewMatrix()).invert());
        FxPost.beginPasses();
        FxPost.pass(sh);
        FxPost.endPasses();
    }

    private static void cell(Map<Long, Sum> cells, Vec3 p, double w, float r) {
        long k = net.minecraft.core.BlockPos.asLong(Mth.floor(p.x / CELL), Mth.floor(p.y / CELL), Mth.floor(p.z / CELL));
        Sum q = cells.computeIfAbsent(k, i -> new Sum());
        q.x += p.x * w;
        q.y += p.y * w;
        q.z += p.z * w;
        q.w += w;
        q.r = Math.max(q.r, r);
    }
}
