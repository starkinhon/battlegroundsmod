// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.luta;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.animal.luta.Corpo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

// A remade mob's model: boxes, each on one bone, with the painting of the common kind and of the alpha's (assets/.../mobs/*.bin,
// written by tools/mobs/remake/mod/exporta.js). Read away from the render thread the first time one of them is around.
final class MobMalha {
    private static final Map<String, MobMalha> TODAS = new HashMap<>();

    private volatile boolean lida;
    private boolean pedida;
    // by vertex, four to a face
    private float[] p, n, uv;
    private byte[] osso, so;
    private final NativeImage[] imagens = new NativeImage[2];
    private final ResourceLocation[] texturas = new ResourceLocation[2];
    private final String nome;
    private final Matrix4f[] m = new Matrix4f[64];
    private final Matrix3f[] mn = new Matrix3f[64];

    private MobMalha(String nome) {
        this.nome = nome;
        for (int i = 0; i < 64; i++) {
            m[i] = new Matrix4f();
            mn[i] = new Matrix3f();
        }
    }

    static MobMalha de(String nome) {
        MobMalha x = TODAS.computeIfAbsent(nome, MobMalha::new);
        if (!x.pedida) {
            x.pedida = true;
            // not in Warm's queue: behind the arenas' files the mob would stand there unseen
            net.minecraft.Util.ioPool().execute(x::le);
        }
        return x;
    }

    static void esquece() {
        TextureManager t = Minecraft.getInstance().getTextureManager();
        for (MobMalha x : TODAS.values()) {
            for (ResourceLocation r : x.texturas) {
                if (r != null) {
                    t.release(r);
                }
            }
        }
        TODAS.clear();
    }

    boolean pronta() {
        return lida;
    }

    private void le() {
        ResourceLocation onde = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "mobs/" + nome + ".bin");
        try (InputStream in = new GZIPInputStream(Minecraft.getInstance().getResourceManager().open(onde))) {
            ByteBuffer b = ByteBuffer.wrap(in.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
            b.position(4);
            int nb = b.getInt(), nv = b.getInt(), ni = b.getInt(), t0 = b.getInt(), t1 = b.getInt();
            b.position(24 + nb * 32);
            p = new float[nv * 3];
            n = new float[nv * 3];
            uv = new float[nv * 2];
            osso = new byte[nv];
            so = new byte[nv];
            for (int i = 0; i < nv; i++) {
                for (int k = 0; k < 3; k++) {
                    p[i * 3 + k] = b.getFloat();
                }
                for (int k = 0; k < 3; k++) {
                    n[i * 3 + k] = b.get() / 127f;
                }
                // which of the two kinds this box is of: 20 the common one's, 40 the alpha's, 0 both
                so[i] = b.get();
                uv[i * 2] = (b.getShort() & 65535) / 65535f;
                uv[i * 2 + 1] = (b.getShort() & 65535) / 65535f;
                osso[i] = b.get();
                b.position(b.position() + 7);
            }
            b.position(b.position() + ni * 4);
            byte[] a = new byte[t0], c = new byte[t1];
            b.get(a);
            b.get(c);
            // (not read(byte[]): that one puts the file in the 64 KB stack, and the dinosaurs' paintings are larger)
            imagens[0] = NativeImage.read(new java.io.ByteArrayInputStream(a));
            imagens[1] = NativeImage.read(new java.io.ByteArrayInputStream(c));
            lida = true;
        } catch (IOException | RuntimeException | Error e) {
            BattlegroundsMod.LOGGER.error("Mob model {} could not be read", nome, e);
        }
    }

    ResourceLocation textura(boolean alfa) {
        int i = alfa ? 1 : 0;
        if (texturas[i] == null) {
            ResourceLocation r = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "mobs/" + nome + (alfa ? "_alfa" : ""));
            Minecraft.getInstance().getTextureManager().register(r, new Textura(imagens[i]));
            texturas[i] = r;
        }
        return texturas[i];
    }

    // The painting with its smaller sizes: without them a mob some blocks away is only specks.
    private static final class Textura extends DynamicTexture {
        private static final int NIVEIS = 3;

        Textura(NativeImage imagem) {
            super(imagem);
            NativeImage[] n = net.minecraft.client.renderer.texture.MipmapGenerator.generateMipLevels(new NativeImage[] {imagem}, NIVEIS);
            com.mojang.blaze3d.platform.TextureUtil.prepareImage(getId(), NIVEIS, imagem.getWidth(), imagem.getHeight());
            bind();
            for (int i = 0; i <= NIVEIS; i++) {
                n[i].upload(i, 0, 0, 0, 0, n[i].getWidth(), n[i].getHeight(), false, false, true, i > 0);
            }
            setFilter(false, true);
        }
    }

    void desenha(Corpo c, PoseStack.Pose pose, VertexConsumer out, boolean alfa, int cor, int overlay, int luz) {
        for (int i = 0; i < c.ossos.length; i++) {
            pose.pose().mul(c.ossos[i].m, m[i]);
            m[i].normal(mn[i]);
        }
        for (int q = 0; q < so.length; q += 4) {
            if (so[q] > 30 ? !alfa : so[q] > 10 && alfa) {
                continue;
            }
            Matrix4f a = m[osso[q]];
            Matrix3f b = mn[osso[q]];
            float nx = n[q * 3], ny = n[q * 3 + 1], nz = n[q * 3 + 2];
            float x = b.m00 * nx + b.m10 * ny + b.m20 * nz, y = b.m01 * nx + b.m11 * ny + b.m21 * nz, z = b.m02 * nx + b.m12 * ny + b.m22 * nz;
            float l = (float) Math.sqrt(x * x + y * y + z * z);
            if (l < 1.0E-5f) {
                continue;
            }
            x /= l;
            y /= l;
            z /= l;
            for (int v = q; v < q + 4; v++) {
                float px = p[v * 3], py = p[v * 3 + 1], pz = p[v * 3 + 2];
                out.addVertex(a.m00() * px + a.m10() * py + a.m20() * pz + a.m30(), a.m01() * px + a.m11() * py + a.m21() * pz + a.m31(),
                        a.m02() * px + a.m12() * py + a.m22() * pz + a.m32(), cor, uv[v * 2], uv[v * 2 + 1], overlay, luz, x, y, z);
            }
        }
    }
}
