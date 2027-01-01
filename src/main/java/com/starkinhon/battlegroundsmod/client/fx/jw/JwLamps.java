// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;

import com.starkinhon.battlegroundsmod.client.compat.IrisCompat;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// At night his blue lights the world around it (preview 47luz.js): one pass over the scene's depth with up to 28 lamps, the
// same shader Gilgamesh's gold uses. The lamps asked for in one frame light the next one, before its effects are drawn.
final class JwLamps {
    private static final int MOST = 28;
    static final float[] BLUE = {.08f, .44f, 1}, RED = {1, .10f, .18f}, PURPLE = {.52f, .12f, 1};

    private record Lamp(Vec3 p, float R, float r, float g, float b) {
        float weight(Vec3 cam) {
            return (r + g + b) * R / (12 + (float) p.distanceTo(cam));
        }
    }

    private record Boom(Vec3 p, float w, float seconds, float[] c, double t0) {
    }

    private static List<Lamp> now = new ArrayList<>(), next = new ArrayList<>();
    private static final List<Boom> BOOMS = new ArrayList<>();

    private JwLamps() {
    }

    static void add(Vec3 p, float R, float r, float g, float b) {
        // a colour that is not a number would paint the whole screen
        if (Float.isFinite(r + g + b + R) && R > .1f && r + g + b > .005f) {
            next.add(new Lamp(p, R, r, g, b));
        }
    }

    static void add(Vec3 p, float R, float w, float[] c) {
        add(p, R, c[0] * w, c[1] * w, c[2] * w);
    }

    // a flash: strength, seconds
    static void boom(Vec3 p, float w, float seconds, float[] c) {
        if (BOOMS.size() < 60) {
            BOOMS.add(new Boom(p, w, seconds, c, JwFx.clock()));
        }
    }

    static boolean active() {
        return !BOOMS.isEmpty() || !now.isEmpty() || !next.isEmpty();
    }

    static void clear() {
        now.clear();
        next.clear();
        BOOMS.clear();
    }

    static void frame(double T) {
        BOOMS.removeIf(b -> T - b.t0 >= b.seconds);
        for (Boom b : BOOMS) {
            float k = (float) ((T - b.t0) / b.seconds);
            add(b.p, 4 + b.w * 2.2f, b.w * (1 - k) * (1 - k) * .55f, b.c);
        }
        List<Lamp> q = now;
        now = next;
        next = q;
        next.clear();
        if (com.starkinhon.battlegroundsmod.client.fx.ult.Luzes.quer()) {
            for (Lamp l : now) {
                com.starkinhon.battlegroundsmod.client.fx.ult.Luzes.poe(l.p, new float[] {l.r, l.g, l.b}, .8f, l.R * .4f, com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.NINGUEM);
            }
        }
    }

    private static float night() {
        var level = Minecraft.getInstance().level;
        return level.dimensionType().hasSkyLight() ? Mth.clamp((.75f - level.getSkyDarken(1)) / .5f, 0, 1) : .8f;
    }

    // What the lamps add to something drawn after their pass (the same falloff as the shader's, from every side): r, g, b.
    static void on(double x, double y, double z, float amount, float[] out) {
        out[0] = out[1] = out[2] = 0;
        if (amount < .02f) {
            return;
        }
        for (Lamp l : now) {
            double X = l.p.x - x, Y = l.p.y - y, Z = l.p.z - z, d = X * X + Y * Y + Z * Z;
            if (d < l.R * l.R) {
                float k = 1 - (float) Math.sqrt(d) / l.R;
                k *= k * .6f;
                out[0] += l.r * k;
                out[1] += l.g * k;
                out[2] += l.b * k;
            }
        }
        float m = Math.max(out[0], Math.max(out[1], out[2])) * amount * .55f;
        if (m > 0) {
            float k = (1 - (float) Math.exp(-m)) / m * amount * .55f;
            out[0] *= k;
            out[1] *= k;
            out[2] *= k;
        }
    }

    static float amount() {
        return !FxConfig.attackLight() || IrisCompat.packOn() ? 0 : Math.max(night(), JwDominio.dark() * .8f);
    }

    static void pass(RenderLevelStageEvent event, double T) {
        ShaderInstance sh = com.starkinhon.battlegroundsmod.client.fx.gg.GgGl.lamps();
        if (sh == null || now.isEmpty() || !FxConfig.attackLight() || IrisCompat.packOn() || FxPost.sceneDepth() <= 0) {
            return;
        }
        float amount = Math.max(night(), JwDominio.dark() * .8f);
        if (amount < .02f) {
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        List<Lamp> all = new ArrayList<>(now);
        if (all.size() > MOST) {
            all.sort((x, y) -> Float.compare(y.weight(cam), x.weight(cam)));
        }
        int n = Math.min(MOST, all.size());
        float flicker = 1 + .04f * Mth.sin((float) (T % 1000 * 13)) + .03f * Mth.sin((float) (T % 1000 * 29));
        for (int m = 0; m * 4 < MOST; m++) {
            float[] p = new float[16], c = new float[16];
            for (int i = 0; i < 4 && m * 4 + i < n; i++) {
                Lamp l = all.get(m * 4 + i);
                p[i * 4] = (float) (l.p.x - cam.x);
                p[i * 4 + 1] = (float) (l.p.y - cam.y);
                p[i * 4 + 2] = (float) (l.p.z - cam.z);
                p[i * 4 + 3] = l.R;
                c[i * 4] = l.r * flicker;
                c[i * 4 + 1] = l.g * flicker;
                c[i * 4 + 2] = l.b * flicker;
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
}
