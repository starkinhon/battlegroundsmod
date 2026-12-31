// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiRig;

import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;

// Kakashi's Perfect Susanoo (V): the sculpted model (EscModel "kakashi_susanoo", made by tools/escultura/kakashi_susanoo.py)
// as the preview page draws it: its depth first, so its see-through body never shows its own insides; the ink outline, the
// body, then the chakra round it, and the mist the feet melt into. The Kamui shurikens are pieces of the same model.
public final class KakashiSusanoo {
    // What the server last said about one Susanoo (SubNet.KK_SUSANOO).
    private static final class State {
        Vec3 feet;
        float yaw, armK, throwK, rise, alpha;
        double born, updated, endAt = -1;
        // the tick before, to move between the two
        float yaw0, armK0, rise0;
        // when it began to draw back and when it let the shurikens go (ticks, -1 = not yet)
        double windAt = -1, thrownAt = -1;
        // where its palms are in the world, this frame
        final Vec3[] palm = new Vec3[2];
    }

    private static final class Shuriken {
        Vec3 pos, prev, dir;
        float size, alpha;
        double born, updated, endAt = -1;
    }

    private static final Map<Integer, State> SUS = new HashMap<>();
    // The camera pull-back of each caster: {born, ended (-1 not yet), last update, called back (-1 no)}; outlives SUS by the ease out.
    private static final Map<Integer, double[]> CAM = new HashMap<>();
    private static final Map<Integer, Shuriken> SHURIKENS = new HashMap<>();
    private static VertexBuffer cube;
    private static boolean broken;

    private KakashiSusanoo() {
    }

    private static float[] rgb(int c) {
        return new float[] {((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f};
    }

    // ---------- from the server ----------

    static void receive(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c, double now) {
        if (kind == com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.KK_SUSANOO) {
            State s = SUS.get(id);
            if (s == null || s.endAt >= 0) {
                s = new State();
                s.born = now;
                SUS.put(id, s);
            }
            double[] cam = CAM.get(id);
            if (cam == null || cam[1] >= 0 && s.born == now) {
                cam = new double[] {now, -1, now, -1};
                CAM.put(id, cam);
            }
            cam[2] = now;
            if (c >= 1) {
                cam[1] = now;
            }
            boolean first = s.feet == null;
            float was = s.throwK;
            s.feet = pos;
            s.yaw0 = first ? (float) dir.x : s.yaw;
            s.armK0 = first ? (float) dir.y : s.armK;
            s.rise0 = first ? a : s.rise;
            s.yaw = (float) dir.x;
            s.armK = (float) dir.y;
            s.throwK = (float) dir.z;
            if (s.throwK > was && (s.windAt < 0 || s.thrownAt >= 0)) {
                s.windAt = now - 1;
                s.thrownAt = -1;
            } else if (s.throwK < was && s.thrownAt < 0) {
                s.thrownAt = now - 1;
            }
            s.rise = a;
            s.alpha = b;
            s.updated = now;
            if (c >= 1) {
                s.endAt = now;
            }
        } else {
            Shuriken s = SHURIKENS.get(id);
            if (s == null || s.endAt >= 0) {
                s = new Shuriken();
                s.born = now;
                s.prev = pos;
                SHURIKENS.put(id, s);
            } else {
                s.prev = s.pos;
            }
            s.pos = pos;
            s.dir = dir;
            s.size = a;
            s.alpha = b;
            s.updated = now;
            if (c >= 1) {
                s.endAt = now;
            }
        }
    }

    // Where one of the shurikens is drawn now (null = there is none).
    public static Vec3 shuriken(int id, float partial) {
        Shuriken s = SHURIKENS.get(id);
        if (s == null || s.endAt >= 0) {
            return null;
        }
        return s.dir.lengthSqr() > 1.0E-3 ? s.prev.lerp(s.pos, Math.max(0, Math.min(1, ScreenFx.now() + partial - s.updated))) : inHand(s.pos);
    }

    // The camera comes back to him already, though the Susanoo is still fading (the end is seen from up close).
    public static void devolveCamera(int id) {
        double[] c = CAM.get(id);
        if (c != null && c[3] < 0) {
            c[3] = ScreenFx.now();
        }
    }

    // Third person inside his own Susanoo: the camera is pulled back (12 blocks more, eased in and out) so the giant is
    // seen from outside instead of filling the screen from within. Null when the viewer has no Susanoo.
    public static Vec3 pullBack(int viewerId, Vec3 camPos, Vector3f look, float partial) {
        double[] c = CAM.get(viewerId);
        if (c == null) {
            return null;
        }
        double now = ScreenFx.now() + partial;
        State s = SUS.get(viewerId);
        double endAt = c[3] >= 0 ? c[3] : s != null && s.endAt < 0 && now - s.updated <= 6 ? -1 : c[1] >= 0 ? c[1] : c[2];
        float k = smooth((float) (now - c[0]) / 18f);
        if (endAt >= 0) {
            k *= 1 - smooth((float) (now - endAt) / 18f);
            if (now - endAt > 18) {
                if (s == null || s.endAt >= 0) {
                    CAM.remove(viewerId);
                }
                return null;
            }
        }
        if (k <= 0.001f) {
            return null;
        }
        double d = 12 * k;
        return camPos.add(-look.x() * d, -look.y() * d + 2.5 * k, -look.z() * d);
    }

    // Is one of them standing whole, so that what bends the place behind it must leave it alone?
    static boolean solido() {
        for (State s : SUS.values()) {
            if (s.endAt < 0 && s.alpha > 0.6f) {
                return true;
            }
        }
        return false;
    }

    static boolean active() {
        return !SUS.isEmpty() || !SHURIKENS.isEmpty();
    }

    static void clear() {
        SUS.clear();
        CAM.clear();
        SHURIKENS.clear();
    }

    private static void prune(double now) {
        Iterator<State> it = SUS.values().iterator();
        while (it.hasNext()) {
            State s = it.next();
            if (s.endAt < 0 && now - s.updated > 6) {
                s.endAt = s.updated;
            }
            if (s.endAt >= 0 && now - s.endAt > 4) {
                it.remove();
            }
        }
        Iterator<Shuriken> is = SHURIKENS.values().iterator();
        while (is.hasNext()) {
            Shuriken s = is.next();
            if (s.endAt < 0 && now - s.updated > 4) {
                s.endAt = s.updated;
            }
            if (s.endAt >= 0 && now - s.endAt > 2) {
                is.remove();
            }
        }
    }

    // ---------- the model ----------

    private static final String MODEL = "kakashi_susanoo";
    // The functions of previa/kakashi_susanoo.glsl, in order.
    private static final int BODY = 0, SHURIKEN = 1, INK = 2, FLAME = 3;
    // Materials from here on are not the body: the aura, the shuriken and its core.
    private static final int AURA = 11;
    private static final String[] SIDE = {"E", "D"};
    private static final String[] ARM = {"bra", "ant", "mao"};

    private static float part(float x, float a, float b) {
        return smooth((x - a) / (b - a));
    }

    // The pose of previa/kakashi_susanoo.js, same numbers: t seconds since it was born (it comes up curled over, then lifts
    // its head and opens its wings), k the arms crossed, wind 0 to 1 drawing back and throwing, after the seconds since the
    // shurikens left (-1 = not yet: then the chest and wings follow through and settle).
    private static void pose(EscModel m, float t, float k, float wind, float after) {
        m.rest();
        boolean gone = after >= 0;
        float r = (float) Math.sin(t * 1.1), late = (float) Math.sin(t * 1.1 - 0.7);
        float curl = 1 - part(t, 0.75f, 1.45f);
        float x = (t - 1.0f) / 1.1f;
        float open = x <= 0 ? 0 : 1 - (float) (Math.exp(-5.5 * x) * Math.cos(9 * x));
        float lift = (float) Math.sin(Math.PI * part(t, 1.0f, 2.1f));
        float back = gone || wind >= 0.92f ? 0 : (float) Math.sin(Math.PI * Math.min(1, wind / 0.92f));
        float hit = gone ? part(after, 0, 0.10f) * (1 - part(after, 0.30f, 0.95f)) : 0;
        float echo = gone ? (float) (Math.exp(-3.2 * after) * Math.sin(9 * after)) : 0;
        m.bone("peito").move.y = r * 0.05f - 0.25f * curl;
        m.bone("peito").turn.rotationZYX(0, (float) Math.sin(t * 0.45) * 0.02f, 0.46f * curl - 0.10f * lift + 0.04f * k - 0.20f * back + 0.26f * hit + r * 0.012f);
        m.bone("cab").turn.rotationZYX(0, (float) Math.sin(t * 0.5) * 0.05f * (1 - k), 0.42f * curl - 0.22f * lift + 0.05f * k + 0.10f * back - 0.16f * hit - late * 0.016f);
        for (int i = 0; i < 2; i++) {
            float e = i == 0 ? 1 : -1;
            float beat = (float) Math.sin(t * 0.9 + 0.4 - i * 0.25);
            m.bone("asa" + SIDE[i]).turn.rotationZYX(e * (-0.38f * (1 - open) + 0.045f * (float) Math.sin(t * 0.9 - i * 0.25) + 0.10f * back - 0.20f * echo),
                    e * (0.85f * (1 - open) + 0.05f * beat + 0.20f * back - 0.42f * echo), 0);
            org.joml.Quaternionf[] q = KakashiRig.swing(i, k, wind, after, late * 0.012f * (1 - k));
            for (int j = 0; j < 3; j++) {
                m.bone(ARM[j] + SIDE[i]).turn.set(q[j]);
            }
            m.bone("bra" + SIDE[i]).move.z = i == 0 ? 0.30f * k * (1 - Math.min(1, wind * 3)) : 0;
        }
        m.solve();
    }

    // A cube from -1 to 1 for the mist's box.
    private static VertexBuffer cube() {
        if (cube == null) {
            BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION);
            float[][] c = {{-1, -1, -1}, {1, -1, -1}, {1, 1, -1}, {-1, 1, -1}, {-1, -1, 1}, {1, -1, 1}, {1, 1, 1}, {-1, 1, 1}};
            int[][] f = {{0, 2, 1}, {0, 3, 2}, {4, 5, 6}, {4, 6, 7}, {0, 1, 5}, {0, 5, 4}, {3, 6, 2}, {3, 7, 6}, {0, 4, 7}, {0, 7, 3}, {1, 2, 6}, {1, 6, 5}};
            for (int[] t : f) {
                for (int k : t) {
                    b.addVertex(c[k][0], c[k][1], c[k][2]);
                }
            }
            cube = new VertexBuffer(VertexBuffer.Usage.STATIC);
            cube.bind();
            cube.upload(b.buildOrThrow());
            VertexBuffer.unbind();
        }
        return cube;
    }

    // ---------- drawing (FxWorld, after KiMesh: once into the frame, once into the glow layer) ----------

    public static void flush(Vec3 camera, double now, boolean glow) {
        prune(now);
        if (broken || !active()) {
            return;
        }
        EscModel m = EscModel.get(MODEL);
        if (m == null) {
            return;
        }
        try {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.enableCull();
            m.set("GlowPass", glow ? 1 : 0);
            for (Map.Entry<Integer, State> dela : SUS.entrySet()) {
                State s = dela.getValue();
                float out = s.endAt < 0 ? 1 : 1 - smooth((float) (now - s.endAt) / 4f);
                if (s.alpha * out < 0.004f) {
                    // (with nothing left of it the flames still drew it whole, over wherever he had jumped to)
                    continue;
                }
                // the new look has chakra climbing round it in place of the mist
                boolean mist = !com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.guarda(com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.KK_SUSANOO, dela.getKey());
                drawSusanoo(m, s, camera, now, glow, out, mist);
            }
            for (Shuriken s : SHURIKENS.values()) {
                float out = s.endAt < 0 ? 1 : 1 - smooth((float) (now - s.endAt) / 2f);
                if (out > 0) {
                    drawShuriken(m, s, camera, now, out);
                }
            }
        } catch (RuntimeException e) {
            broken = true;
            BattlegroundsMod.LOGGER.error("Kakashi's Susanoo failed to draw; it is off until restart", e);
        } finally {
            GL11.glCullFace(GL11.GL_BACK);
            RenderSystem.enableCull();
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }

    private static void drawSusanoo(EscModel m, State s, Vec3 camera, double now, boolean glow, float out, boolean misty) {
        Vector3f rel = s.feet.subtract(camera).toVector3f();
        float time = (float) ((now - s.born) / 20.0);
        float step = (float) Math.max(0, Math.min(1, now - s.updated));
        float turn = (float) Math.IEEEremainder(s.yaw - s.yaw0, 2 * Math.PI);
        float yaw = s.yaw0 + turn * step;
        float rise = s.rise0 + (s.rise - s.rise0) * step;
        float after = s.thrownAt < 0 ? -1 : (float) (now - s.thrownAt) / 20f;
        float wind = s.windAt < 0 || after >= 0 ? 0 : (float) Math.min(1, (now - s.windAt) / 9f);
        pose(m, time, after >= 0 ? 0 : s.armK0 + (s.armK - s.armK0) * step, wind, after);
        for (int i = 0; i < 2; i++) {
            Vector3f p = m.bone("mao" + SIDE[i]).matrix().transformPosition(new Vector3f(i == 0 ? 1.78f : -1.78f, 6.35f, 0));
            s.palm[i] = KakashiRig.world(s.feet, yaw, p.add(0, 0.55f, 0.25f));
        }
        m.place(new Matrix4f().translation(rel).rotateY(-yaw).scale(KakashiRig.BLOCK * KakashiRig.SUS_SCALE));
        m.set("Time", time);
        m.set("A", s.alpha * out);
        m.set("Rise", rise);
        m.set("H", 16.5f);
        m.set("FadeY", 0.15f);
        m.set("FadeW", 2.1f);
        RenderSystem.enableBlend();
        EscModel.premul();
        RenderSystem.disableCull();
        if (!glow) {
            RenderSystem.depthMask(true);
            RenderSystem.colorMask(false, false, false, false);
            m.draw(BODY, 0, mat -> mat < AURA);
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.enableCull();
            GL11.glCullFace(GL11.GL_FRONT);
            m.draw(INK, 0.020f, mat -> mat < AURA && (mat < 5 || mat > 8));
            GL11.glCullFace(GL11.GL_BACK);
            RenderSystem.disableCull();
        }
        RenderSystem.depthMask(false);
        m.draw(BODY, 0, mat -> mat < AURA);
        RenderSystem.enableCull();
        m.draw(FLAME, 0, mat -> mat == AURA);
        // the mist on the ground (a box 26 x 10 x 26 round the feet, in SUS_SCALE units, facing -z as it was made)
        if (!glow && misty && FxShaders.kkMist != null) {
            Matrix4f model = new Matrix4f().translation(rel).rotateY((float) Math.PI - yaw).scale(KakashiRig.BLOCK);
            Vector3f cam = new Matrix4f(model).invert().transformPosition(new Vector3f());
            ShaderInstance mist = FxShaders.kkMist;
            set(mist, "Model", model);
            set3(mist, "BoxMin", -13, 0, -12);
            set3(mist, "BoxMax", 13, 10, 14);
            set3(mist, "CamObj", cam.x, cam.y, cam.z);
            set3(mist, "MistCol", 0x1f / 255f, 0x6f / 255f, 0xa8 / 255f);
            set3(mist, "MistGlow", 0x8f / 255f, 0xe0 / 255f, 1);
            set(mist, "Time", time);
            set(mist, "A", s.alpha * out);
            set(mist, "Rise", rise);
            set(mist, "GlowPass", 0);
            GL11.glCullFace(GL11.GL_FRONT);
            draw(mist, cube(), RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix());
            GL11.glCullFace(GL11.GL_BACK);
        }
        RenderSystem.depthMask(true);
    }

    // The server keeps the shuriken over a hand that does not draw back; it is drawn over the palm nearest to that place.
    private static Vec3 inHand(Vec3 server) {
        Vec3 best = server;
        double near = 8 * 8;
        for (State s : SUS.values()) {
            for (int i = 0; i < 2; i++) {
                double d = s.palm[i] == null ? near : KakashiRig.shurikenInHand(s.feet, s.yaw, i, s.armK, s.throwK).distanceToSqr(server);
                if (d < near) {
                    near = d;
                    best = s.palm[i];
                }
            }
        }
        return best;
    }

    private static void drawShuriken(EscModel m, Shuriken s, Vec3 camera, double now, float out) {
        float age = (float) (now - s.born) / 20f;
        // over the palm it stands upright, turning slowly; thrown it lies down and spins fast
        boolean flying = s.dir.lengthSqr() > 1.0E-3;
        float yaw = (float) Math.atan2(-s.dir.x, s.dir.z);
        Vec3 at = flying ? s.prev.lerp(s.pos, Math.max(0, Math.min(1, now - s.updated))) : inHand(s.pos);
        m.rest().solve();
        m.place(new Matrix4f().translation(at.subtract(camera).toVector3f()).rotateY(-yaw).rotateX(flying ? 0.5f : 1.42f)
                .rotateY(age * (flying ? 26 : 5)).scale(s.size));
        m.set("Time", age);
        m.set("A", s.alpha * out);
        RenderSystem.enableBlend();
        EscModel.premul();
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();
        m.draw(SHURIKEN, 0, mat -> mat > AURA);
        RenderSystem.enableCull();
    }

    private static void draw(ShaderInstance sh, VertexBuffer vbo, Matrix4f view, Matrix4f proj) {
        vbo.bind();
        vbo.drawWithShader(view, proj, sh);
        VertexBuffer.unbind();
    }

    private static void set(ShaderInstance s, String name, float v) {
        s.safeGetUniform(name).set(v);
    }

    private static void set(ShaderInstance s, String name, Matrix4f m) {
        s.safeGetUniform(name).set(m);
    }

    private static void set3(ShaderInstance s, String name, float x, float y, float z) {
        s.safeGetUniform(name).set(x, y, z);
    }

    private static float smooth(float x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }
}
