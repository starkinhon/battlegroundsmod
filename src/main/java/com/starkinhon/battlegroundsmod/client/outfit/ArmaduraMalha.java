// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.outfit;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.compat.IrisCompat;
import com.starkinhon.battlegroundsmod.pacote.Pacote;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// Gilgamesh's armour as a mesh (models/mesh/gilgamesh_armadura.bin, written by tools/gilgamesh/armadura/exportar.js) and the
// gold it is painted with: the light and the stepped shine of the approved preview (src/2boneco.js, matOuro), done on the CPU
// and sent as the vertex color, so it needs no shader of its own.
final class ArmaduraMalha {
    static final int HEAD = 0, TORSO = 1, HIP = 2, ARM_R = 3, ARM_L = 4, LEG_R = 5, LEG_L = 6, FRONT_R = 7, FRONT_L = 8, SIDE_R = 9, SIDE_L = 10;

    // pos: 9 floats a triangle, pixels of the body from the bone, y up, front +z. chunk: what flies together when it breaks.
    record Piece(int bone, int falls, float[] pos, float[] rgb, short[] chunk) {
    }

    private static volatile List<Piece> pieces;

    private ArmaduraMalha() {
    }

    static List<Piece> pieces() {
        if (pieces == null) {
            pieces = load();
        }
        return pieces;
    }

    private static List<Piece> load() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "models/mesh/gilgamesh_armadura.bin");
        try (InputStream raw = Minecraft.getInstance().getResourceManager().open(id);
                DataInputStream in = new DataInputStream(Pacote.stream(raw))) {
            List<Piece> list = new ArrayList<>();
            for (int k = in.readInt(); k > 0; k--) {
                int bone = in.readByte(), falls = in.readByte(), n = in.readInt();
                float[] pos = new float[n * 9], rgb = new float[n * 3];
                short[] chunk = new short[n];
                for (int t = 0; t < n; t++) {
                    for (int j = 0; j < 9; j++) {
                        pos[t * 9 + j] = in.readShort() / 512f;
                    }
                    for (int j = 0; j < 3; j++) {
                        rgb[t * 3 + j] = in.readUnsignedByte() / 255f;
                    }
                    chunk[t] = in.readShort();
                }
                list.add(new Piece(bone, falls, pos, rgb, chunk));
            }
            return list;
        } catch (IOException e) {
            throw new IllegalStateException("Missing mesh " + id, e);
        }
    }

    // ---- The paint -------------------------------------------------------------------------------------------------

    // The two lights of the world's entities (Lighting.setupLevel) and the two the gold reflects.
    private static final Vector3f L0 = new Vector3f(.2f, 1, -.7f).normalize(), L1 = new Vector3f(-.2f, 1, .7f).normalize();
    private static final Vector3f S0 = new Vector3f(-.45f, .62f, .64f).normalize(), S1 = new Vector3f(.8f, .3f, -.52f).normalize();
    // Past this the shine is worked out once a triangle instead of once a corner.
    private static final float NEAR = 14;

    // Draws triangles one after the other. One each frame: it holds the scratch vectors.
    static final class Brush {
        private final Vector3f a = new Vector3f(), b = new Vector3f(), c = new Vector3f(), n = new Vector3f(), e = new Vector3f();
        private final float[] out = new float[3];
        private VertexConsumer to;
        private int light, overlay;
        private boolean pack;

        Brush to(VertexConsumer consumer, int packedLight, int packedOverlay) {
            to = consumer;
            light = packedLight;
            overlay = packedOverlay;
            pack = IrisCompat.packOn();
            return this;
        }

        Brush to(VertexConsumer consumer, int packedLight) {
            return to(consumer, packedLight, OverlayTexture.NO_OVERLAY);
        }

        // m: from the triangle's space to the camera's (the world's axes, the camera at 0). metal: gold, or cloth.
        void tri(Matrix4f m, float[] p, int o, float r, float g, float bl, boolean metal) {
            m.transformPosition(p[o], p[o + 1], p[o + 2], a);
            m.transformPosition(p[o + 3], p[o + 4], p[o + 5], b);
            m.transformPosition(p[o + 6], p[o + 7], p[o + 8], c);
            e.set(c).sub(a);
            n.set(b).sub(a).cross(e);
            float len = n.length();
            if (len < 1e-9f) {
                return;
            }
            n.div(len);
            if (n.dot(a) > 0) {
                n.negate();   // both sides are drawn: the one that is seen
            }
            float lit = Math.min(1, .4f + .6f * (Math.max(0, n.dot(L0)) + Math.max(0, n.dot(L1))));
            boolean each = metal && a.lengthSquared() < NEAR * NEAR;
            paint(a, r, g, bl, lit, metal);
            corner(a);
            if (each) {
                paint(b, r, g, bl, lit, true);
            }
            corner(b);
            if (each) {
                paint(c, r, g, bl, lit, true);
            }
            corner(c);
            corner(c);
        }

        private void corner(Vector3f p) {
            to.addVertex(p.x, p.y, p.z).setColor(out[0], out[1], out[2], 1f).setUv(.5f, .5f).setOverlay(overlay).setLight(light);
            // the light is already in the color, and a normal straight up takes all of it; a shader pack lights it by itself
            if (pack) {
                to.setNormal(n.x, n.y, n.z);
            } else {
                to.setNormal(0, 1, 0);
            }
        }

        private void paint(Vector3f p, float r, float g, float bl, float lit, boolean metal) {
            float q = pack ? 1 : lit;
            if (!metal) {
                set(r * q * 1.08f, g * q * 1.08f, bl * q * 1.08f);
                return;
            }
            // the view mirrored by the face
            float d = 1 / Math.max(1e-4f, p.length()), vx = p.x * d, vy = p.y * d, vz = p.z * d, k = 2 * (vx * n.x + vy * n.y + vz * n.z);
            float rx = vx - k * n.x, ry = vy - k * n.y, rz = vz - k * n.z;
            float s = Math.max(0, rx * S0.x + ry * S0.y + rz * S0.z), s2 = Math.max(0, rx * S1.x + ry * S1.y + rz * S1.z);
            float shine = (step(.55f, 1, s) * .75f + step(.9f, .97f, s) * .35f + step(.7f, 1, s2) * .4f) * .7f;
            q *= .9f + .22f * step(-.6f, .7f, ry);
            float dark = 1 - step(.45f, .85f, q), v = q * 1.08f;
            set(r * v * (1 + .12f * dark) + shine * Mth.lerp(.45f, r, 1), g * v * (1 - .14f * dark) + shine * Mth.lerp(.45f, g, .93f),
                    bl * v * (1 - .2f * dark) + shine * Mth.lerp(.45f, bl, .7f));
        }

        private void set(float r, float g, float bl) {
            out[0] = Math.min(1, r);
            out[1] = Math.min(1, g);
            out[2] = Math.min(1, bl);
        }

        private static float step(float from, float to, float x) {
            float t = Mth.clamp((x - from) / (to - from), 0, 1);
            return t * t * (3 - 2 * t);
        }
    }
}
