// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.luta;

import java.io.IOException;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.Mescla;
import com.starkinhon.battlegroundsmod.client.fx.cidade.CityMesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.Luzes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// The remade mobs' blows: the approved preview's own shader (tools/mobs/remake/previa/efeitos.js), every blade, ring, breath and
// splash of every fight in two draws, the dust in one and the loose stones, bullets and balls in three. Drawn with the mod's other
// effects (FxWorld), so they fade into the smoke of somebody else's attack and light it like the others.
public final class LutaFx {
    private static final String[] NO = {"Position"}, FOLHA = {"iX", "iY", "iZ", "iO", "A", "B", "C1", "C2"}, PUF = {"iP", "dado", "iC"},
            CAIXA = {"iX", "iY", "iZ", "iO", "iC", "iL"};
    private static final int[] TRES = {3}, FOLHA_N = {3, 3, 3, 3, 4, 4, 4, 4}, PUF_N = {4, 4, 3}, CAIXA_N = {3, 3, 3, 3, 4, 4};
    private static final int FOGO = 1, KI = 6, MALD = 7, RAIO = 9, LAVA = 12;

    private static ShaderInstance folha, puf, caixa;
    // flat ones, curved ones; dust; cube, ball, disc
    private static CityMesh reta, curva, nuvem;
    private static CityMesh[] pecas;
    private static boolean quebrou;
    private static double ultimo;

    private LutaFx() {
    }

    public static void shaders(RegisterShadersEvent event) {
        try {
            event.registerShader(Mescla.nova(event.getResourceProvider(), "souls_mob_folha", DefaultVertexFormat.POSITION), s -> folha = s);
            event.registerShader(Mescla.nova(event.getResourceProvider(), "souls_mob_puf", DefaultVertexFormat.POSITION), s -> puf = s);
            event.registerShader(Mescla.nova(event.getResourceProvider(), "souls_mob_caixa", DefaultVertexFormat.POSITION), s -> caixa = s);
        } catch (IOException | RuntimeException e) {
            BattlegroundsMod.LOGGER.error("Could not load the mobs' effect shaders", e);
        }
    }

    // ---------- the shapes ----------

    private static float[] grade(int nx, int ny) {
        float[] v = new float[nx * ny * 18];
        int at = 0;
        for (int y = 0; y < ny; y++) {
            for (int x = 0; x < nx; x++) {
                for (int[] c : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                    v[at++] = (x + c[0]) * 2f / nx - 1;
                    v[at++] = (y + c[1]) * 2f / ny - 1;
                    v[at++] = 0;
                }
            }
        }
        return v;
    }

    private static float[] cubo() {
        float[] v = new float[36 * 6];
        int at = 0;
        for (int f = 0; f < 6; f++) {
            int a = f / 2, b = (a + 1) % 3, c = (a + 2) % 3;
            float s = f % 2 == 0 ? 1 : -1;
            for (int[] k : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                v[at + a] = s / 2;
                v[at + b] = k[0] - 0.5f;
                v[at + c] = k[1] - 0.5f;
                v[at + 3 + a] = s;
                at += 6;
            }
        }
        return v;
    }

    private static float[] bola() {
        int nx = 12, ny = 8, at = 0;
        float[] v = new float[nx * ny * 36];
        for (int y = 0; y < ny; y++) {
            for (int x = 0; x < nx; x++) {
                for (int[] c : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                    double a = (x + c[0]) * Math.PI * 2 / nx, t = (y + c[1]) * Math.PI / ny;
                    float px = (float) (Math.sin(t) * Math.cos(a)), py = (float) Math.cos(t), pz = (float) (Math.sin(t) * Math.sin(a));
                    for (float q : new float[] {px, py, pz, px, py, pz}) {
                        v[at++] = q;
                    }
                }
            }
        }
        return v;
    }

    private static float[] disco() {
        int n = 20, at = 0;
        float[] v = new float[n * 18];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < 3; k++) {
                double a = (i + (k == 2 ? 1 : 0)) * Math.PI * 2 / n;
                v[at] = k == 0 ? 0 : (float) Math.cos(a);
                v[at + 2] = k == 0 ? 0 : (float) Math.sin(a);
                v[at + 4] = 1;
                at += 6;
            }
        }
        return v;
    }

    private static void monta() {
        reta = new CityMesh(GL11.GL_TRIANGLES, grade(1, 1), NO, TRES, FOLHA, FOLHA_N, true);
        curva = new CityMesh(GL11.GL_TRIANGLES, grade(30, 10), NO, TRES, FOLHA, FOLHA_N, true);
        nuvem = new CityMesh(GL11.GL_TRIANGLES, grade(1, 1), NO, TRES, PUF, PUF_N, true);
        String[] no = {"Position", "iN"};
        int[] n = {3, 3};
        pecas = new CityMesh[] {new CityMesh(GL11.GL_TRIANGLES, cubo(), no, n, CAIXA, CAIXA_N, true),
                new CityMesh(GL11.GL_TRIANGLES, bola(), no, n, CAIXA, CAIXA_N, true), new CityMesh(GL11.GL_TRIANGLES, disco(), no, n, CAIXA, CAIXA_N, true)};
    }

    // One empty draw with each, while the loading screen is up: the card builds the programs there and not in the first fight.
    public static boolean aquece() {
        if (folha == null || puf == null || caixa == null || !CityMesh.can()) {
            return true;
        }
        try {
            if (reta == null) {
                monta();
            }
            reta.begin();
            reta.next();
            java.util.Arrays.fill(reta.data, 0);
            nuvem.begin();
            nuvem.next();
            java.util.Arrays.fill(nuvem.data, 0);
            pecas[0].begin();
            pecas[0].next();
            java.util.Arrays.fill(pecas[0].data, 0);
            Matrix4f m = new Matrix4f();
            mistura();
            liga(folha, m, m);
            reta.draw(folha.getId(), 0, 0);
            folha.clear();
            liga(puf, m, m);
            nuvem.draw(puf.getId(), 0, 0);
            puf.clear();
            liga(caixa, m, m);
            pecas[0].draw(caixa.getId(), 0, 0);
            caixa.clear();
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("The mobs' effects could not be made ready", e);
        } finally {
            solta();
        }
        return true;
    }

    private static void mistura() {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        RenderSystem.depthMask(false);
    }

    private static void solta() {
        GL30.glBindVertexArray(0);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        BufferUploader.invalidate();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.polygonOffset(0, 0);
        RenderSystem.disablePolygonOffset();
    }

    private static void liga(ShaderInstance s, Matrix4f view, Matrix4f proj) {
        s.setDefaultUniforms(VertexFormat.Mode.TRIANGLES, view, proj, Minecraft.getInstance().getWindow());
        s.apply();
    }

    // ---------- a frame ----------

    public static void desenha(RenderLevelStageEvent event) {
        if (quebrou || !LutaCliente.active() || folha == null || puf == null || caixa == null || !CityMesh.can()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        double agora = mc.level.getGameTime() + (double) event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float dt = (float) Mth.clamp((agora - ultimo) / 20, 0, 0.1);
        ultimo = agora;
        try {
            if (reta == null) {
                monta();
            }
            junta(event.getCamera().getPosition(), agora, event.getPartialTick().getGameTimeDeltaPartialTick(false), dt);
            Matrix4f view = event.getModelViewMatrix(), proj = event.getProjectionMatrix();
            Mescla.de(-1);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.disableCull();
            if (pecas[0].count + pecas[1].count + pecas[2].count > 0) {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.depthMask(true);
                int luz = mc.getTextureManager().getTexture(ResourceLocation.withDefaultNamespace("dynamic/light_map_1")).getId();
                // (after the default uniforms, which put the game's own texture of the moment in every sampler)
                caixa.setDefaultUniforms(VertexFormat.Mode.TRIANGLES, view, proj, mc.getWindow());
                caixa.setSampler("Sampler2", luz);
                caixa.apply();
                for (CityMesh m : pecas) {
                    m.draw(caixa.getId(), 0, 0);
                }
                caixa.clear();
            }
            mistura();
            if (nuvem.count > 0) {
                liga(puf, view, proj);
                nuvem.draw(puf.getId(), 0, 0);
                puf.clear();
            }
            if (reta.count + curva.count > 0) {
                RenderSystem.enablePolygonOffset();
                RenderSystem.polygonOffset(-2, -2);
                liga(folha, view, proj);
                reta.draw(folha.getId(), 0, 0);
                curva.draw(folha.getId(), 0, 0);
                folha.clear();
            }
        } catch (RuntimeException e) {
            quebrou = true;
            BattlegroundsMod.LOGGER.error("The mobs' effects stop here", e);
        } finally {
            solta();
        }
    }

    private static final Matrix4f M = new Matrix4f(), G = new Matrix4f();
    private static final float[] Q = new float[Cena.ANDA];

    private static int matriz(float[] d, int at, Matrix4f m) {
        d[at] = m.m00();
        d[at + 1] = m.m01();
        d[at + 2] = m.m02();
        d[at + 3] = m.m10();
        d[at + 4] = m.m11();
        d[at + 5] = m.m12();
        d[at + 6] = m.m20();
        d[at + 7] = m.m21();
        d[at + 8] = m.m22();
        d[at + 9] = m.m30();
        d[at + 10] = m.m31();
        d[at + 11] = m.m32();
        return at + 12;
    }

    private static int cor(float[] d, int at, int c, float luz) {
        d[at] = (c >> 16 & 255) / 255f * luz;
        d[at + 1] = (c >> 8 & 255) / 255f * luz;
        d[at + 2] = (c & 255) / 255f * luz;
        return at + 3;
    }

    private static void junta(Vec3 cam, double agora, float parte, float dt) {
        reta.begin();
        curva.begin();
        nuvem.begin();
        for (CityMesh m : pecas) {
            m.begin();
        }
        for (Cena c : LutaCliente.CENAS.values()) {
            float ox = (float) (c.ox - cam.x), oy = (float) (c.oy - cam.y), oz = (float) (c.oz - cam.z);
            for (Cena.Folha f : c.folhas) {
                folha(f, ox, oy, oz, (float) ((agora - f.nasce) / 20), parte, cam);
            }
            c.passa(dt);
            for (Cena.Puf p : c.pufs) {
                poeira(p, cam);
            }
            for (Cena.Solta s : c.pecas()) {
                solta(s, ox, oy, oz, parte);
            }
        }
    }

    private static void folha(Cena.Folha o, float ox, float oy, float oz, float t, float parte, Vec3 cam) {
        if (t < 0 || t >= o.vida && !o.segue) {
            return;
        }
        float[] q = Q;
        for (int i = 0; i < Cena.ANDA; i++) {
            q[i] = i > 5 && i < 9 ? Desenho.vira(o.antes[i], o.agora[i], parte) : Mth.lerp(parte, o.antes[i], o.agora[i]);
        }
        float f = o.agora[13] >= 0 ? q[13] : Math.min(t / o.vida, 1), k = o.cresce != 0 ? Mth.lerp(1 - (1 - f) * (1 - f), 1, o.cresce) : 1;
        M.translation(ox + q[0], oy + q[1], oz + q[2]).rotateY(q[7]).rotateX(q[6]).rotateZ(q[8])
                .scale(q[3] * k, q[4] * k, q[5] * (o.forma == 3 || o.forma == 4 ? 1 : k));
        CityMesh m = o.forma == 2 || o.forma > 3 ? curva : reta;
        int at = m.next();
        float[] d = m.data;
        at = matriz(d, at, M);
        d[at++] = o.est;
        d[at++] = f;
        d[at++] = o.sem;
        d[at++] = o.forma;
        d[at++] = q[10];
        d[at++] = q[11];
        d[at++] = q[12];
        d[at++] = q[9];
        boolean brilha = o.est == FOGO || o.est == KI || o.est == RAIO || o.est == LAVA;
        float luz = brilha || o.brilho ? 1 : o.est == MALD ? 0.35f + 0.65f * o.luz : o.luz;
        at = cor(d, at, o.c0, luz);
        d[at++] = o.brilho ? 1 : 0;
        at = cor(d, at, o.c1, luz);
        d[at] = o.mas;
        float s = Math.max(Math.abs(q[3]), Math.abs(q[4])) * k;
        if (brilha && s > 0.8f && f < 0.8f) {
            Luzes.poe(new Vec3(cam.x + ox + q[0], cam.y + oy + q[1], cam.z + oz + q[2]),
                    new float[] {(o.c0 >> 16 & 255) / 255f, (o.c0 >> 8 & 255) / 255f, (o.c0 & 255) / 255f}, 0.35f * q[9] * (1 - f), 1 + s, o.dono);
        }
    }

    private static final int[] FOGOS = {0xffffff, 0xffe27a, 0xff9a2e, 0xc2502a, 0x5b4a44};

    private static void poeira(Cena.Puf p, Vec3 cam) {
        float x = (float) (p.x - cam.x), y = (float) (p.y - cam.y), z = (float) (p.z - cam.z), f = p.t / p.vida;
        if ((p.tipo & 1) != 0) {
            float r = p.r * (f > 0.75f ? (1 - f) * 4 : 1);
            // (three's order of turning)
            M.translation(x, y, z).rotateX(p.gira).rotateY(p.gira * 0.7f).scale(r);
            int at = pecas[0].next();
            at = matriz(pecas[0].data, at, M);
            at = cor(pecas[0].data, at, p.cor, p.luz);
            fecha(pecas[0].data, at, 1, 15, 15, 0);
            return;
        }
        float e = 1 - Math.min(f * 1.6f, 1), r = p.r * (p.cresce != 0 ? Mth.lerp(1 - e * e, 0.55f, p.cresce) : 1);
        r = Math.min(r, (float) Math.sqrt(x * x + y * y + z * z) * 0.22f - 0.3f);
        if (r < 0.02f) {
            return;
        }
        boolean fogo = (p.tipo & 2) != 0, cru = (p.tipo & 4) != 0;
        int at = nuvem.next();
        float[] d = nuvem.data;
        d[at++] = x;
        d[at++] = y;
        d[at++] = z;
        d[at++] = r;
        d[at++] = f < 0.35f ? 0 : (f - 0.35f) / 0.65f * 0.82f;
        d[at++] = p.gira;
        d[at++] = cru ? 1 : 0;
        d[at++] = 0;
        cor(d, at, fogo ? FOGOS[f < 0.1f ? 0 : f < 0.24f ? 1 : f < 0.42f ? 2 : f < 0.6f ? 3 : 4] : p.cor, fogo && f < 0.6f || cru ? 1 : p.luz);
    }

    private static void fecha(float[] d, int at, float op, int bloco, int ceu, int modo) {
        d[at] = op;
        d[at + 1] = bloco;
        d[at + 2] = ceu;
        d[at + 3] = modo & 1;
        d[at + 4] = modo >> 1 & 1;
    }

    private static void solta(Cena.Solta s, float ox, float oy, float oz, float parte) {
        float[] a = s.antes, b = s.agora;
        float rx = Desenho.vira(a[3], b[3], parte), ry = Desenho.vira(a[4], b[4], parte), rz = Desenho.vira(a[5], b[5], parte);
        G.translation(ox + Mth.lerp(parte, a[0], b[0]), oy + Mth.lerp(parte, a[1], b[1]), oz + Mth.lerp(parte, a[2], b[2]));
        if (s.yxz) {
            G.rotateY(ry).rotateX(rx).rotateZ(rz);
        } else {
            G.rotateX(rx).rotateY(ry).rotateZ(rz);
        }
        G.scale(Mth.lerp(parte, a[6], b[6]));
        for (Cena.Peca p : s.pecas) {
            if (p == null || (p.forma & 8) != 0 || p.op == 0) {
                continue;
            }
            float[] c = p.antes, e = p.agora;
            M.set(G).translate(Mth.lerp(parte, c[0], e[0]), Mth.lerp(parte, c[1], e[1]), Mth.lerp(parte, c[2], e[2]))
                    .rotateX(Desenho.vira(c[3], e[3], parte)).rotateY(Desenho.vira(c[4], e[4], parte)).rotateZ(Desenho.vira(c[5], e[5], parte))
                    .scale(Mth.lerp(parte, c[6], e[6]), Mth.lerp(parte, c[7], e[7]), Mth.lerp(parte, c[8], e[8]));
            CityMesh m = pecas[Math.min(p.forma & 3, 2)];
            int at = m.next();
            at = matriz(m.data, at, M);
            at = cor(m.data, at, p.cor, 1);
            fecha(m.data, at, p.op / 255f, s.bloco, s.ceu, p.forma >> 2 & 1 | (p.forma >> 4 & 1) << 1);
        }
    }
}
