// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.jinwoo.JwNet;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

// He calls the dead with his hands in his pockets (Stark 2026-12-26). The player's arms are one straight box each, so here each is
// drawn as two, cut from the same skin, with the elbow worked out from where the hand has to be; the hand goes under a flap
// of the trousers, cut from the skin too. The numbers are the preview's (forja/jinwoo-alma/99alma.js), in the body's pixels, y down, -z ahead.
public final class JwBolso {
    private static final String UP = "jw_braco", LOW = "jw_antebraco", FLAP = "jw_bolso";
    private static final float LENGTH = 5.8f, IN = .35f, OUT = .3f;
    // the right side; the left one is its mirror
    private static final Vector3f SHOULDER = new Vector3f(-6, 1.6f, 0), HANGS = new Vector3f(-6.4f, 12.9f, -.3f), POCKET = new Vector3f(-3.9f, 10.3f, -1.5f),
            ELBOW = new Vector3f(-.72f, 0, .70f);

    private JwBolso() {
    }

    static boolean is(JwPlay p) {
        return p != null && (p.flags & JwNet.POSE) != 0 && p.name.equals("extr_comuns");
    }

    // How deep his hands are, 0 to 1.
    static float in(int id) {
        JwPlay p = JwFx.body(id);
        if (!is(p)) {
            return 0;
        }
        double T = JwFx.clock(), left = p.stop >= 0 ? OUT - (T - p.stop) : p.body() - (T - p.t0);
        return JwCapa.smooth((float) Mth.clamp((T - p.t0 - p.skip / JwClip.FPS) / IN, 0, 1)) * JwCapa.smooth((float) Mth.clamp(left / OUT, 0, 1));
    }

    // In them, or on the way: no daggers, nothing held.
    public static boolean busy(LivingEntity e) {
        JwPlay p = JwFx.body(e.getId());
        return is(p) && p.acting(JwFx.clock());
    }

    // Every player is drawn with one shared model: whatever this did to it is undone before the next one.
    public static void rest(PlayerModel<?> m) {
        if (!m.body.children.containsKey(FLAP + 0)) {
            return;
        }
        for (ModelPart q : List.of(m.rightArm, m.leftArm, m.rightSleeve, m.leftSleeve)) {
            q.skipDraw = false;
            q.children.get(UP).visible = q.children.get(LOW).visible = false;
        }
        for (ModelPart q : List.of(m.body, m.jacket)) {
            q.children.get(FLAP + 0).visible = q.children.get(FLAP + 1).visible = false;
        }
    }

    static void pose(PlayerModel<?> m, float k) {
        if (k <= .001f) {
            return;
        }
        build(m);
        Quaternionf body = new Quaternionf().rotationZYX(m.body.zRot, m.body.yRot, m.body.xRot);
        m.rightLeg.xRot = Mth.lerp(k, m.rightLeg.xRot, .035f);
        m.leftLeg.xRot = Mth.lerp(k, m.leftLeg.xRot, .07f);
        m.rightLeg.zRot = Mth.lerp(k, m.rightLeg.zRot, .07f);
        m.leftLeg.zRot = Mth.lerp(k, m.leftLeg.zRot, -.087f);
        for (int i = 0; i < 2; i++) {
            boolean right = i == 0;
            Vector3f s = side(SHOULDER, right), hand = side(HANGS, right).lerp(side(POCKET, right), k), d = new Vector3f(hand).sub(s);
            float l = d.length();
            Vector3f u = new Vector3f(d).div(l), n = side(ELBOW, right);
            n.sub(new Vector3f(u).mul(n.dot(u))).normalize();
            Vector3f e = new Vector3f(s).add(new Vector3f(u).mul(l / 2)).add(n.mul((float) Math.sqrt(Math.max(0, LENGTH * LENGTH - l * l / 4))));
            Quaternionf up = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(e).sub(s).normalize());
            Quaternionf low = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(hand).sub(e).normalize());
            // the forearm hangs from the arm, so it is turned back by it
            Quaternionf bend = new Quaternionf(up).conjugate().mul(low);
            ModelPart arm = right ? m.rightArm : m.leftArm;
            Vector3f at = body.transform(new Vector3f(s)).add(m.body.x, m.body.y, m.body.z);
            arm.setPos(at.x, at.y, at.z);
            turn(arm, new Quaternionf(body).mul(up));
            for (ModelPart q : List.of(arm, right ? m.rightSleeve : m.leftSleeve)) {
                q.skipDraw = true;
                ModelPart a = q.children.get(UP), b = q.children.get(LOW);
                a.visible = b.visible = true;
                b.setPos(0, LENGTH, 0);
                turn(b, bend);
            }
        }
        for (ModelPart q : List.of(m.body, m.jacket)) {
            for (int i = 0; i < 2; i++) {
                ModelPart f = q.children.get(FLAP + i);
                float s = i == 0 ? -1 : 1;
                f.visible = true;
                f.setPos(s * 3.4f, 10.2f, -2.0f);
                f.setRotation(-.10f, -s * .24f, s * .28f);
                f.xScale = f.yScale = f.zScale = Math.max(.02f, JwCapa.smooth(Math.min(1, k * 1.5f)));
            }
        }
    }

    private static Vector3f side(Vector3f v, boolean right) {
        return new Vector3f(right ? v.x : -v.x, v.y, v.z);
    }

    private static void turn(ModelPart q, Quaternionf r) {
        Matrix3f t = r.get(new Matrix3f());
        q.setRotation((float) Math.atan2(t.m12(), t.m22()), (float) Math.asin(Mth.clamp(-t.m02(), -1, 1)), (float) Math.atan2(t.m01(), t.m00()));
    }

    private static void build(PlayerModel<?> m) {
        if (m.body.children.containsKey(FLAP + 0)) {
            return;
        }
        limb(m.rightArm, 40, 16, m.slim, 0);
        limb(m.rightSleeve, 40, 32, m.slim, .25f);
        limb(m.leftArm, 32, 48, m.slim, 0);
        limb(m.leftSleeve, 48, 48, m.slim, .25f);
        for (int i = 0; i < 2; i++) {
            // the trousers' own cloth, each leg's
            m.body.children.put(FLAP + i, part(i == 0 ? 2 : 18, i == 0 ? 18 : 50, -2, -.4f, -1.1f, 4, 4, 2, .1f, false));
            m.jacket.children.put(FLAP + i, part(2, i == 0 ? 34 : 50, -2, -.4f, -1.1f, 4, 4, 2, .3f, false));
        }
    }

    // The arm's own rows of the skin: seven down to the elbow, and as many of the forearm as show before the pocket.
    private static void limb(ModelPart q, int u, int v, boolean slim, float grow) {
        float w = slim ? 3 : 4;
        q.children.put(UP, part(u, v, -w / 2, -2, -2, w, 8, 4, grow, true));
        q.children.put(LOW, part(u, v + 6, -w / 2, -1, -2, w, 6, 4, grow, true));
    }

    // limb: its ends are the skin of something else, and they are hidden anyway
    private static ModelPart part(int u, int v, float x, float y, float z, float w, float h, float d, float grow, boolean limb) {
        List<ModelPart.Cube> box = new ArrayList<>();
        box.add(new ModelPart.Cube(u, v, x, y, z, w, h, d, grow, grow, grow, false, 64, 64, limb ? EnumSet.complementOf(EnumSet.of(Direction.UP, Direction.DOWN)) : EnumSet.allOf(Direction.class)));
        ModelPart p = new ModelPart(box, Map.of());
        p.visible = false;
        return p;
    }
}
