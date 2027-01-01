// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.cidade;

import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.client.pedestre.PedestreRenderer;
import com.starkinhon.battlegroundsmod.client.pedestre.PedestreSkins;
import com.starkinhon.battlegroundsmod.npc.Pedestre;
import com.starkinhon.battlegroundsmod.npc.PedestreLook;
import com.starkinhon.battlegroundsmod.world.CityLife;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;

// The bodies of the new Shibuya's crowd: one mesh for each of its looks, with the very skin and pieces of the real pedestrians
// (client/pedestre), so nobody changes when a person of the crowd becomes a body to be hit. All the skins in one picture.
final class CityFolk {
    private static final int SIDE = 512, SMALL = 448;
    static CityMesh[] MESH = {};
    static DynamicTexture skins;
    private static NativeImage picture;
    private static int made;
    private static CityLife life;

    // width, height, depth, middle x and y (pixels, y up from the feet), the skin's corner, the bone
    private static final int[][] PARTS = {{8, 8, 8, 0, 28, 0, 0, 0}, {8, 12, 4, 0, 18, 16, 16, 0}, {4, 12, 4, -6, 18, 40, 16, 1}, {4, 12, 4, 6, 18, 32, 48, 2},
            {4, 12, 4, -2, 6, 0, 16, 3}, {4, 12, 4, 2, 6, 16, 48, 4}};

    private CityFolk() {
    }

    // The people of another place: the ones before go.
    static void use(CityLife next) {
        if (life == next) {
            return;
        }
        life = next;
        for (CityMesh m : MESH) {
            if (m != null) {
                m.close();
            }
        }
        if (skins != null) {
            skins.close();
        } else if (picture != null) {
            picture.close();
        }
        skins = null;
        picture = null;
        made = 0;
        MESH = new CityMesh[next.looks];
    }

    // A few looks a tick, so that coming into the city never stops the game; true once all are there.
    static boolean ready(ClientLevel level) {
        if (skins != null) {
            return true;
        }
        if (picture == null) {
            picture = new NativeImage(SIDE, SIDE, true);
            if (life.place != null) {
                copy(PedestreSkins.sheet(life.place.biome), 0, 0);
            }
            for (int k = 0; k < 3; k++) {
                copy(PedestreRenderer.paint(k), k * 16, SMALL);
            }
        }
        if (made < MESH.length) {
            int look = life.lookOf(made);
            if (life.place == null) {
                copy(PedestreSkins.paint(PedestreLook.of(look)), made % 8 * 64, made / 8 * 64);
            }
            MESH[made] = mesh(level, look, made % 8 * 64, made / 8 * 64);
            made++;
            return false;
        }
        skins = new DynamicTexture(picture);
        return true;
    }

    private static void copy(NativeImage from, int x, int y) {
        for (int i = 0; i < from.getWidth(); i++) {
            for (int j = 0; j < from.getHeight(); j++) {
                picture.setPixelRGBA(x + i, y + j, from.getPixelRGBA(i, j));
            }
        }
        from.close();
    }

    private static final class Taker implements VertexConsumer {
        float[] out = new float[12 * 600];
        int n;
        // the four corners of the face being given
        private final float[][] face = new float[4][12];
        private int corner = -1;

        void put(float... v) {
            if (n + v.length > out.length) {
                out = java.util.Arrays.copyOf(out, out.length * 2);
            }
            System.arraycopy(v, 0, out, n, v.length);
            n += v.length;
        }

        void end() {
            if (corner == 3) {
                for (int i : new int[] {0, 1, 2, 0, 2, 3}) {
                    put(face[i]);
                }
            }
            corner = -1;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if (corner == 3) {
                end();
            }
            corner++;
            float[] f = face[corner];
            // from the model's space (y down from the neck, looking to -z) to the city's (y up from the feet, looking to +z)
            f[0] = x;
            f[1] = 1.5f - y;
            f[2] = -z;
            f[11] = PedestreRenderer.bone == 2 ? 5 : 0;
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            float[] f = face[corner];
            f[8] = r / 255f;
            f[9] = g / 255f;
            f[10] = b / 255f;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            float[] f = face[corner];
            f[6] = (PedestreRenderer.piece * 16 + 0.05f + u * 15.9f) / SIDE;
            f[7] = (SMALL + 0.05f + v * 15.9f) / SIDE;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            float[] f = face[corner];
            f[3] = x;
            f[4] = -y;
            f[5] = -z;
            return this;
        }
    }

    private static CityMesh mesh(ClientLevel level, int look, int sx, int sy) {
        Taker t = new Taker();
        for (int i = 0; i < (PedestreLook.isPlace(look) ? 7 : 6); i++) {
            // the seventh: the head's outer layer, a little wider than the head
            int[] p = PARTS[i % 6];
            wide = i == 6 ? 1.09f : 1;
            float w = p[0], h = p[1], d = p[2], u = sx + p[5] + (i == 6 ? 32 : 0), v = sy + p[6];
            side(t, p, 1, 0, 0, u + d + w, v + d, d, h);
            side(t, p, -1, 0, 0, u, v + d, d, h);
            side(t, p, 0, 1, 0, u + d, v, w, d);
            side(t, p, 0, -1, 0, u + d + w, v, w, d);
            side(t, p, 0, 0, 1, u + d, v + d, w, h);
            side(t, p, 0, 0, -1, u + d + w + d, v + d, w, h);
        }
        Pedestre body = new Pedestre(ModEntities.PEDESTRE.get(), level);
        body.clientLook(look);
        if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(body) instanceof PedestreRenderer r) {
            r.pieces(body, type -> t);
            t.end();
        }
        return new CityMesh(GL11.GL_TRIANGLES, java.util.Arrays.copyOf(t.out, t.n), new String[] {"Position", "iN", "iU", "iC"}, new int[] {3, 3, 2, 4},
                new String[] {"iO", "iM"}, new int[] {4, 4}, true);
    }

    private static float wide;

    private static void side(Taker t, int[] p, int nx, int ny, int nz, float u, float v, float du, float dv) {
        int rx = ny != 0 ? 1 : nz, rz = ny != 0 ? 0 : -nx, ty = ny != 0 ? 0 : 1, tz = ny != 0 ? -ny : 0;
        for (int[] c : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, -1}, {1, 1}, {-1, 1}}) {
            float x = p[3] + (nx + rx * c[0]) * p[0] / 2f * wide, y = p[4] + (ny + ty * c[1]) * p[1] / 2f * wide, z = (nz + rz * c[0] + tz * c[1]) * p[2] / 2f * wide;
            t.put(x / 16, y / 16, z / 16, nx, ny, nz, (u + (c[0] + 1) / 2f * du) / SIDE, (v + (1 - c[1]) / 2f * dv) / SIDE, 1, 1, 1, p[7]);
        }
    }
}
