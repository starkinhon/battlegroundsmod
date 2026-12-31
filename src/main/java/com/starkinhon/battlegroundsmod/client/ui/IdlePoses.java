// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.ui;

// The moves of the NPC talking in the dialogue box.
public final class IdlePoses {
    private IdlePoses() {
    }

    // The talking NPC's gestures (the preview's TALKG): a loop of hand moves over its still pose while the line types.
    private static final float[][] TALK_T = {{0}, {0.18f}, {0.34f}, {0.52f}, {0.7f}, {0.86f}, {1}};

    public static SkinDraw.Pose talking(float u, boolean talking) {
        float[][] r = {{-0.12f, -0.06f}, {-0.75f, 0.18f}, {-0.62f, 0.1f}, {-0.12f, -0.06f}, {-0.85f, 0.22f}, {-0.4f, 0.08f}, {-0.12f, -0.06f}};
        float[][] l = {{0.06f, 0.08f}, {0.06f, 0.08f}, {-0.35f, -0.08f}, {-0.55f, -0.2f}, {0.06f, 0.08f}, {0.06f, 0.08f}, {0.06f, 0.08f}};
        SkinDraw.Pose p = new SkinDraw.Pose();
        p.rarm = r[0].clone();
        p.larm = l[0].clone();
        p.rleg = new float[] {0, -0.03f};
        p.lleg = new float[] {0, 0.03f};
        p.head = 0.02f;
        if (!talking) {
            return p;
        }
        int i = 0;
        while (i < TALK_T.length - 2 && u > TALK_T[i + 1][0]) {
            i++;
        }
        float t0 = TALK_T[i][0], t1 = TALK_T[i + 1][0];
        float e = Px.smoother(Px.clamp((u - t0) / (t1 - t0), 0, 1));
        p.rarm = new float[] {Px.lerp(r[i][0], r[i + 1][0], e), Px.lerp(r[i][1], r[i + 1][1], e)};
        p.larm = new float[] {Px.lerp(l[i][0], l[i + 1][0], e), Px.lerp(l[i][1], l[i + 1][1], e)};
        return p;
    }
}
