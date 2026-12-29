// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.systems.RenderSystem;

// Sukuna's Malevolent Shrine, the sculpted one (tools/escultura/santuario.py), drawn the same way wherever it stands: his
// domain, the duel of domains and the placed one. Its units: front +z, ground at y = 0, the front mouth's lower teeth
// top at y = 4 and z = 6.35, horns up to about 24.
final class ShrineModel {
    private static final String NAME = "santuario";
    // The preview's ink line, in units per unit of distance, and the half height of its view (40 degrees): seen through a
    // narrower one (the cutscene's 25) the line would come out as thick again.
    private static final float LINE = 0.00085f, VIEW = 0.364f;
    // The materials with no line round them: the heap's earth, the throat, the black behind the mouths.
    private static final int HEAP = 7, THROAT = 9, BLACK = 12;

    private ShrineModel() {
    }

    // Reads it on another thread and sends it up in pieces, so the first frame that shows it doesn't freeze.
    static void warm() {
        EscModel.warm(NAME);
    }

    // The red light of the domain (the preview's "Domínio"). lit: 0 only its black outline against the red, 1 the light on;
    // amb: the light of the air (1 = the preview's); rim: the red on its edges (1 = the preview's).
    static void domain(Matrix4f model, Vector3f eye, float lit, float amb, float rim, int keep, boolean line) {
        EscModel m = EscModel.get(NAME);
        if (m == null) {
            return;
        }
        float a = lit * amb;
        m.set("LuzDir", -0.5f, 0.72f, 0.85f);
        m.set("Chave", 1.22f * lit, 1.16f * lit, 1.12f * lit);
        m.set("Cima", 0.46f * a, 0.20f * a, 0.21f * a);
        m.set("Baixo", 0.36f * a, 0.05f * a, 0.055f * a);
        m.set("Rim", 1.5f * rim, 0.16f * rim, 0.10f * rim);
        m.set("RimDir", 0.75f, 0.25f, -0.75f);
        m.set("Lampada", 1.15f * lit);
        m.set("Claro", 1.12f);
        draw(m, model, eye, keep, line);
    }

    // Out in the world, by day (the preview's "De dia"), dimmed by the light of the place.
    static void world(Matrix4f model, Vector3f eye, float light) {
        EscModel m = EscModel.get(NAME);
        if (m == null) {
            return;
        }
        m.set("LuzDir", -0.5f, 0.85f, 0.6f);
        m.set("Chave", 1.45f * light, 1.36f * light, 1.20f * light);
        m.set("Cima", 0.52f * light, 0.60f * light, 0.70f * light);
        m.set("Baixo", 0.26f * light, 0.24f * light, 0.22f * light);
        m.set("Rim", 0.45f * light, 0.45f * light, 0.45f * light);
        m.set("RimDir", 0.7f, 0.4f, -0.7f);
        m.set("Lampada", 0.7f + 0.45f * (1 - light));
        m.set("Claro", 1);
        draw(m, model, eye, 0, true);
    }

    // keep: 0 all of it, 1 only what is over y = 0 of the space model leads to, -1 only what is under it.
    private static void draw(EscModel m, Matrix4f model, Vector3f eye, int keep, boolean line) {
        try {
            m.rest().solve();
            m.place(model, eye);
            Vector4f plane = keep == 0 ? new Vector4f(0, 0, 0, 1) : new Matrix4f(model).transpose().transform(new Vector4f(0, keep, 0, 0));
            m.set("Plano", plane.x, plane.y, plane.z, plane.w);
            m.set("GlowPass", 0);
            m.set("Tinta", 0);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            // both sides: some of its pieces are open sheets
            RenderSystem.disableCull();
            m.set("FatFar", 0);
            m.draw(0, 0, mat -> true);
            if (line) {
                RenderSystem.enableCull();
                GL11.glCullFace(GL11.GL_FRONT);
                m.set("FatFar", LINE / VIEW / RenderSystem.getProjectionMatrix().m11());
                m.draw(1, 0, mat -> mat != HEAP && mat != THROAT && mat != BLACK);
            }
        } catch (RuntimeException e) {
            m.fail(e);
        } finally {
            GL11.glCullFace(GL11.GL_BACK);
            RenderSystem.enableCull();
        }
    }
}
