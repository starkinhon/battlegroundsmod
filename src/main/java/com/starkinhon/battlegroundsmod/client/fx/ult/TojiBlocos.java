// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.client.fx.ClientHeights;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The real blocks Toji's moves throw about: the top of a building coming off whole, the slabs of the street that jump as the
// wave passes, the rubble of the typhoon. They are read from the world before the server takes them, their faces are put
// together off the render thread, and each lot is a single call that the card moves by itself. Drawn into the finished world
// before the scene repaints it (UltAto.terra), so they are lit like any other block.
final class TojiBlocos {
    private TojiBlocos() {
    }

    // One lot of blocks: its mesh is there as soon as the other thread has it.
    static class Lote {
        private CompletableFuture<Mesh> feita;
        private Mesh malha;
        final Vals u = new Vals();

        void pede(java.util.function.Supplier<Mesh> como) {
            feita = CompletableFuture.supplyAsync(como, Util.backgroundExecutor());
        }

        boolean pronta() {
            if (malha == null && feita != null && feita.isDone()) {
                malha = feita.isCompletedExceptionally() ? null : feita.join();
                feita = null;
                if (malha != null) {
                    malha.sobe();
                }
            }
            return malha != null;
        }

        void desenha(UltAto ato, String shader) {
            if (pronta()) {
                Minecraft mc = Minecraft.getInstance();
                mc.gameRenderer.lightTexture().turnOnLightLayer();
                UltGl.texture("uLuzes", RenderSystem.getShaderTexture(2));
                UltGl.texture("uAtlas", mc.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getId());
                ato.desenha(shader, malha, 0, UltGl.SOLIDA, u);
            }
        }

        void livra() {
            feita = null;
            if (malha != null) {
                malha.free();
                malha = null;
            }
        }
    }

    // ---------- a piece of a building ----------

    static final class Peca extends Lote {
        // its middle, its height (from the anchor), how many blocks, its box on the ground
        final Vector3f c = new Vector3f();
        float y0 = 1.0e9f, y1 = -1.0e9f;
        int k;
        final int bx0, bz0;
        final float x0, z0, x1, z1;
        // when it comes loose, and what each move adds to it
        float t = 1.0e9f, ini = 1.0e9f, w, cai;
        boolean solta;
        final Vector3f vel = new Vector3f(), eixo = new Vector3f(), pivo = new Vector3f(), rumo = new Vector3f();

        private Peca(UltAto ato, int bx0, int bz0, int bx1, int bz1) {
            this.bx0 = bx0;
            this.bz0 = bz0;
            x0 = (float) (bx0 - ato.ancora.x);
            z0 = (float) (bz0 - ato.ancora.z);
            x1 = (float) (bx1 + 1 - ato.ancora.x);
            z1 = (float) (bz1 + 1 - ato.ancora.z);
        }

        // quebra: how far it has broken up; inclina: more of it the lower it is over that floor
        void desenha(UltAto ato, Matrix4f onde, float quebra, float piso, float inclina) {
            u.mat("uM", onde).set("uQb", quebra, c.x * .1f, piso, inclina);
            desenha(ato, "tj_predio");
        }
    }

    interface Corte {
        // the height over which that column belongs to it (Integer.MAX_VALUE = none of it)
        int y(int x, int z);
    }

    // Everything of that box over the cut; null when it is next to nothing.
    static Peca arranca(UltAto ato, int x0, int z0, int x1, int z1, int topo, Corte corte) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }
        int w = x1 - x0 + 1, d = z1 - z0 + 1, base = Integer.MAX_VALUE;
        int[] de = new int[w * d];
        for (int i = 0; i < de.length; i++) {
            int x = x0 + i % w, z = z0 + i / w;
            de[i] = level.hasChunk(x >> 4, z >> 4) ? Math.max(corte.y(x, z), level.getMinBuildHeight()) : Integer.MAX_VALUE;
            base = Math.min(base, de[i]);
        }
        int h = topo + 5 - base;
        if (base == Integer.MAX_VALUE || h < 1 || (long) w * d * h > 60000) {
            return null;
        }
        Peca q = new Peca(ato, x0, z0, x1, z1);
        BlockState[] s = new BlockState[w * d * h];
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        double sx = 0, sy = 0, sz = 0;
        for (int i = 0; i < de.length; i++) {
            for (int y = de[i]; y < base + h; y++) {
                BlockState b = level.getBlockState(p.set(x0 + i % w, y, z0 + i / w));
                if (b.isAir() || b.getRenderShape() != RenderShape.MODEL || !b.getFluidState().isEmpty()) {
                    continue;
                }
                s[i + (y - base) * de.length] = b;
                sx += p.getX() + .5;
                sy += y + .5;
                sz += p.getZ() + .5;
                q.k++;
                q.y0 = Math.min(q.y0, (float) (y - ato.ancora.y));
                q.y1 = Math.max(q.y1, (float) (y + 1 - ato.ancora.y));
            }
        }
        if (q.k < 30) {
            return null;
        }
        q.c.set((float) (sx / q.k - ato.ancora.x), (float) (sy / q.k - ato.ancora.y), (float) (sz / q.k - ato.ancora.z));
        Vec3 a = ato.ancora;
        int chao = base;
        q.pede(() -> {
            Monta m = new Monta(level, a, 0);
            Vizinho viz = (x, y, z) -> x < x0 || x > x1 || z < z0 || z > z1 || y < chao || y >= chao + h ? null : s[x - x0 + (z - z0) * w + (y - chao) * w * d];
            BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos();
            for (int i = 0; i < s.length; i++) {
                if (s[i] != null) {
                    int col = i % (w * d);
                    m.bloco(s[i], b.set(x0 + col % w, chao + i / (w * d), z0 + col / w), viz);
                }
            }
            return m.fecha();
        });
        return q;
    }

    // ---------- the slabs of the street ----------

    static final class Placas extends Lote {
        private final float r0, r1;

        // the ground between the two radii round c, dens of it, jumping up to alto
        Placas(UltAto ato, Vector3f c, float r0, float r1, float dens, float alto) {
            this.r0 = r0;
            this.r1 = r1;
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            float cheia = TojiPecas.leve() ? dens * .5f : dens;
            List<Object[]> l = new ArrayList<>();
            Sorte r = new Sorte(83);
            int R = Mth.ceil(r1), ox = Mth.floor(ato.ancora.x + c.x), oy = Mth.floor(ato.ancora.y + c.y + .01), oz = Mth.floor(ato.ancora.z + c.z);
            for (int x = ox - R; x <= ox + R; x++) {
                for (int z = oz - R; z <= oz + R; z++) {
                    float dx = (float) (x + .5 - ato.ancora.x) - c.x, dz = (float) (z + .5 - ato.ancora.z) - c.z, d = (float) Math.hypot(dx, dz);
                    if (d < r0 || d > r1 || r.f() > cheia * (1.2f - .6f * d / r1) || !level.hasChunk(x >> 4, z >> 4)) {
                        continue;
                    }
                    int y = ClientHeights.noLeaves(level, x, z) - 1;
                    BlockPos p = new BlockPos(x, y, z);
                    BlockState b = level.getBlockState(p);
                    if (Math.abs(y + 1 - oy) > 2 || !b.isSolidRender(level, p)) {
                        continue;
                    }
                    l.add(new Object[] {b, p, new float[] {d, alto * (.25f + .9f * r.f()) * (1 - .7f * d / r1), (r.f() - .5f) * 1.2f, (float) Math.atan2(dz, dx)}});
                }
            }
            if (!l.isEmpty()) {
                Vec3 a = ato.ancora;
                pede(() -> {
                    Monta m = new Monta(level, a, 1);
                    for (Object[] o : l) {
                        m.extra = (float[]) o[2];
                        m.bloco((BlockState) o[0], (BlockPos) o[1], (x, y, z) -> null);
                    }
                    return m.fecha();
                });
            }
        }

        void desenha(UltAto ato, float t, float vel) {
            if (t > 0 && t < r1 / vel + 2) {
                u.set("uPl", t, vel, 2, r0);
                desenha(ato, "tj_placa");
            }
        }
    }

    // ---------- the rubble of the typhoon ----------

    static final class Entulho extends Lote {
        // n blocks of the ground round there, each with its own turn round the middle (page: nuvem.js, GI); t0: when it starts
        Entulho(UltAto ato, float t0) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            List<Object[]> l = new ArrayList<>();
            Sorte r = new Sorte(53);
            int n = TojiPecas.leve() ? 130 : 230, ox = Mth.floor(ato.ancora.x), oz = Mth.floor(ato.ancora.z);
            for (int i = 0; i < n; i++) {
                double an = r.d() * 2 * Math.PI, q = 8 + 34 * r.d();
                int x = ox + (int) Math.round(Math.cos(an) * q), z = oz + (int) Math.round(Math.sin(an) * q);
                float[] k = {(float) (2 * Math.PI) * r.f(), 16 + 28 * r.f(), t0 + .75f * r.f(), 2 + 24 * (float) Math.pow(r.f(), 1.3)};
                float[] g = {5 + 5 * r.f(), 6 * r.f(), r.f() < .3f ? 1.3f : .35f + .5f * r.f(), 16 + 22 * r.f(), 4 + 12 * r.f()};
                if (!level.hasChunk(x >> 4, z >> 4)) {
                    continue;
                }
                int y = ClientHeights.noLeaves(level, x, z) - 1;
                // some of it is what the walls are made of
                BlockPos p = new BlockPos(x, y > ato.ancora.y + 6 ? y - 1 - (int) (r.f() * 4) : y, z);
                BlockState b = level.getBlockState(p);
                if (b.isAir() || b.getRenderShape() != RenderShape.MODEL || !b.isCollisionShapeFullBlock(level, p)) {
                    continue;
                }
                l.add(new Object[] {b, p, k, g});
            }
            if (!l.isEmpty()) {
                Vec3 a = ato.ancora;
                pede(() -> {
                    Monta m = new Monta(level, a, 2);
                    for (Object[] o : l) {
                        m.extra = (float[]) o[2];
                        m.giro = (float[]) o[3];
                        m.bloco((BlockState) o[0], (BlockPos) o[1], (x, y, z) -> null);
                    }
                    return m.fecha();
                });
            }
        }

        // ganho: how far the typhoon has turned; solta: when it lets go
        void desenha(UltAto ato, float t, float ganho, float solta, Vector3f meio) {
            u.set("uTu", t, ganho, solta, 0).set("uTc", meio.x, meio.y, meio.z);
            desenha(ato, "tj_gira");
        }
    }

    // ---------- the blocks a blow throws ----------

    static final class Voam extends Lote {
        private final UltAto ato;
        private final List<Object[]> l = new ArrayList<>();
        private float ini = 1.0e9f, fim;
        private static final float DURA = 2.2f;

        Voam(UltAto ato) {
            this.ato = ato;
        }

        // The block that is there now, from the anchor: at t it goes with vel, down to that floor. False = there is nothing.
        boolean mais(float x, float y, float z, Vector3f vel, float t, float tam, float piso, float sd) {
            ClientLevel level = Minecraft.getInstance().level;
            BlockPos p = BlockPos.containing(ato.ancora.x + x, ato.ancora.y + y, ato.ancora.z + z);
            if (level == null || !level.isLoaded(p)) {
                return false;
            }
            BlockState b = level.getBlockState(p);
            if (b.isAir() || b.getRenderShape() != RenderShape.MODEL || !b.isCollisionShapeFullBlock(level, p) || b.getDestroySpeed(level, p) < 0) {
                return false;
            }
            Vector3f c = ato.rel(Vec3.atCenterOf(p));
            l.add(new Object[] {b, p, new float[] {c.x, c.y, c.z, t}, new float[] {vel.x, vel.y, vel.z, tam, piso, sd}});
            ini = Math.min(ini, t);
            fim = Math.max(fim, t + DURA * 1.3f);
            return true;
        }

        void fecha() {
            if (!l.isEmpty()) {
                ClientLevel level = Minecraft.getInstance().level;
                Vec3 a = ato.ancora;
                pede(() -> {
                    Monta m = new Monta(level, a, 3);
                    for (Object[] o : l) {
                        m.extra = (float[]) o[2];
                        m.giro = (float[]) o[3];
                        m.bloco((BlockState) o[0], (BlockPos) o[1], (x, y, z) -> null);
                    }
                    return m.fecha();
                });
            }
        }

        boolean desenha(float t) {
            if (t <= ini || t >= fim) {
                return false;
            }
            u.set("uVo", t, DURA);
            desenha(ato, "tj_voa");
            return true;
        }
    }

    // ---------- the skin of the ground, each block with numbers of its own ---------- (Nanami's slabs)

    static final class Pele extends Lote {
        private final UltAto ato;
        private final List<Object[]> l = new ArrayList<>();

        Pele(UltAto ato) {
            this.ato = ato;
        }

        // The top block of that column, when it is within folga of that height: when it goes, and what its shader makes of it (six
        // numbers). False = it isn't solid ground.
        boolean mais(int x, int z, float alto, float folga, float t, float... seis) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null || !level.hasChunk(x >> 4, z >> 4)) {
                return false;
            }
            BlockPos p = new BlockPos(x, ClientHeights.noLeaves(level, x, z) - 1, z);
            BlockState b = level.getBlockState(p);
            Vector3f c = ato.rel(Vec3.atCenterOf(p));
            if (Math.abs(c.y + .5f - alto) > folga || !b.isSolidRender(level, p) || b.getRenderShape() != RenderShape.MODEL) {
                return false;
            }
            l.add(new Object[] {b, p, new float[] {c.x, c.y, c.z, t}, seis});
            return true;
        }

        void fecha() {
            if (!l.isEmpty()) {
                ClientLevel level = Minecraft.getInstance().level;
                Vec3 a = ato.ancora;
                pede(() -> {
                    Monta m = new Monta(level, a, 3);
                    for (Object[] o : l) {
                        m.extra = (float[]) o[2];
                        m.giro = (float[]) o[3];
                        m.bloco((BlockState) o[0], (BlockPos) o[1], (x, y, z) -> null);
                    }
                    return m.fecha();
                });
            }
        }

        // t: the time theirs are counted in; fim: when they are gone
        void desenha(String shader, float t, float fim) {
            if (!l.isEmpty() && t > 0 && t < fim) {
                u.set("uPl", t, fim, 0, 0);
                desenha(ato, shader);
            }
        }
    }

    // ---------- block by block ----------

    interface Vizinho {
        // the block of the same lot at that place, or null
        BlockState em(int x, int y, int z);
    }

    // Puts the faces of real blocks together, away from the render thread. tipo: 0 a building, 1 the slabs, 2 the
    // rubble, 3 what a blow throws.
    private static final class Monta {
        private final ClientLevel level;
        private final Vec3 ancora;
        private final int tipo;
        private final RandomSource sorte = RandomSource.create();
        private final BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        private float[] pos = new float[1 << 14], uv = new float[1 << 14], cor = new float[1 << 14], luz = new float[1 << 14], meio = new float[1 << 14], ex = new float[1 << 14],
                gi = new float[1 << 14];
        private int vert;
        float[] extra, giro;

        Monta(ClientLevel level, Vec3 ancora, int tipo) {
            this.level = level;
            this.ancora = ancora;
            this.tipo = tipo;
        }

        void bloco(BlockState s, BlockPos p, Vizinho viz) {
            BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(s);
            long seed = s.getSeed(p);
            int aqui = -1;
            for (Direction d : Direction.values()) {
                BlockState n = viz.em(p.getX() + d.getStepX(), p.getY() + d.getStepY(), p.getZ() + d.getStepZ());
                if (n != null && (n.isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) || s.skipRendering(n, d))) {
                    continue;
                }
                sorte.setSeed(seed);
                List<BakedQuad> quads = model.getQuads(s, d, sorte);
                if (!quads.isEmpty()) {
                    faces(s, p, luzDe(d, p), quads);
                }
            }
            sorte.setSeed(seed);
            List<BakedQuad> quads = model.getQuads(s, null, sorte);
            if (!quads.isEmpty()) {
                if (aqui < 0) {
                    aqui = luzDe(null, p);
                }
                faces(s, p, aqui, quads);
            }
        }

        // A face that was inside the walls has no light of its own yet: it gets what there is over the block.
        private int luzDe(Direction d, BlockPos p) {
            if (d == null) {
                q.set(p);
            } else {
                q.setWithOffset(p, d);
            }
            if (tipo != 0 || level.getBlockState(q).isSolidRender(level, q)) {
                q.set(p.getX(), Math.max(p.getY() + 1, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, p.getX(), p.getZ())), p.getZ());
            }
            return LevelRenderer.getLightColor(level, q);
        }

        private void faces(BlockState s, BlockPos p, int packed, List<BakedQuad> quads) {
            Vec3 desvio = s.getOffset(level, p);
            float bx = (float) (p.getX() - ancora.x), by = (float) (p.getY() - ancora.y), bz = (float) (p.getZ() - ancora.z);
            for (BakedQuad quad : quads) {
                int[] d = quad.getVertices();
                float r = 1, g = 1, b = 1;
                if (quad.isTinted()) {
                    int c = Minecraft.getInstance().getBlockColors().getColor(s, level, p, quad.getTintIndex());
                    r = (c >> 16 & 255) / 255f;
                    g = (c >> 8 & 255) / 255f;
                    b = (c & 255) / 255f;
                }
                float sombra = level.getShade(quad.getDirection(), quad.isShade());
                if ((vert + 4) * 4 > pos.length) {
                    int n = pos.length * 2;
                    pos = Arrays.copyOf(pos, n);
                    uv = Arrays.copyOf(uv, n);
                    cor = Arrays.copyOf(cor, n);
                    luz = Arrays.copyOf(luz, n);
                    meio = Arrays.copyOf(meio, n);
                    ex = tipo == 0 ? ex : Arrays.copyOf(ex, n);
                    gi = tipo < 2 ? gi : Arrays.copyOf(gi, n);
                }
                int passo = d.length / 4;
                for (int i = 0; i < 4; i++, vert++) {
                    int o = i * passo;
                    float x = (float) desvio.x + Float.intBitsToFloat(d[o]), y = (float) desvio.y + Float.intBitsToFloat(d[o + 1]), z = (float) desvio.z + Float.intBitsToFloat(d[o + 2]);
                    SaitamaPecas.poe(cor, vert * 4, r * sombra, g * sombra, b * sombra, 1);
                    uv[vert * 2] = Float.intBitsToFloat(d[o + 4]);
                    uv[vert * 2 + 1] = Float.intBitsToFloat(d[o + 5]);
                    luz[vert * 3] = ((packed & 0xFFFF) + 8) / 256f;
                    luz[vert * 3 + 1] = ((packed >> 16 & 0xFFFF) + 8) / 256f;
                    if (tipo >= 2) {
                        tres(pos, x - .5f, y - .5f, z - .5f);
                        tres(meio, giro[4], giro.length > 5 ? giro[5] : 0, 0);
                        System.arraycopy(giro, 0, gi, vert * 4, 4);
                    } else {
                        tres(pos, bx + x, by + y, bz + z);
                        tres(meio, bx + .5f, by + .5f, bz + .5f);
                    }
                    if (tipo != 0) {
                        System.arraycopy(extra, 0, ex, vert * 4, 4);
                    }
                }
            }
        }

        private void tres(float[] v, float x, float y, float z) {
            v[vert * 3] = x;
            v[vert * 3 + 1] = y;
            v[vert * 3 + 2] = z;
        }

        Mesh fecha() {
            int[] ix = new int[vert / 4 * 6];
            for (int i = 0, o = 0; i < vert; i += 4) {
                ix[o++] = i;
                ix[o++] = i + 1;
                ix[o++] = i + 2;
                ix[o++] = i;
                ix[o++] = i + 2;
                ix[o++] = i + 3;
            }
            Mesh m = new Mesh(ix).data(0, 3, Arrays.copyOf(pos, vert * 3)).data(2, 2, Arrays.copyOf(uv, vert * 2)).data(3, 4, Arrays.copyOf(cor, vert * 4))
                    .data(4, 3, Arrays.copyOf(luz, vert * 3));
            // (what flies keeps numbers of its own where a normal would be)
            m.data(tipo >= 2 ? 1 : 5, 3, Arrays.copyOf(meio, vert * 3));
            if (tipo != 0) {
                m.data(6, 4, Arrays.copyOf(ex, vert * 4));
            }
            if (tipo >= 2) {
                m.data(7, 4, Arrays.copyOf(gi, vert * 4));
            }
            return m;
        }
    }
}
