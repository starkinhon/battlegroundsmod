// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.shig;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.ult.FimBlocos;
import com.starkinhon.battlegroundsmod.fx.ModParticles;
import com.starkinhon.battlegroundsmod.power.powers.shigaraki.Decay;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

// The Decadência in the blocks, as the preview's voxels do it (VOX_VS/VOX_FS/DUST_VS): each block the seed reaches dries
// grey and cracks from 0.4 s before it gets there, shakes, and at 0.5 s (when the server takes it away) its copy turns
// on its own axis, shrinks and sinks to nothing while dust puffs off it. The same walk and noise as the server
// (Decay.walk), so both agree on which block goes when. Without the gamerules nothing breaks: the blocks only crack
// and grey, and get their colour back after a while.
public final class DecayBlocks {
    private static final int MAX = 120_000, MAX_OVERLAY = 9000, MAX_COPIES = 2600;
    // what the card can take without the processor in the way
    private static final int CARD_OVERLAY = 14_000, CARD_COPIES = 4000;
    private static final double OVERLAY_DIST = 110, COPY_DIST = 72;

    static final class B {
        final BlockPos pos;
        final BlockState st;
        double at; // seconds (ShigFx.clock) when the Decadência gets here
        final float rn, lum;
        final boolean breaks;
        // The grey shell's box around the block centre (half sizes and centre offset). Grass, flowers and other
        // blocks you walk through get no shell (shell == false): a cube around a plant looked like a glass box. Slabs,
        // fences and other partial solid blocks get a shell the size of their own shape.
        final boolean shell;
        final float hx, hy, hz, ox, oy, oz;
        // fills its whole place
        final boolean full;
        boolean dusted;
        // what is around it, looked at once per tick: its light, and the faces no solid block covers
        long seen = Long.MIN_VALUE;
        float light;
        int faces;
        // the game's light in its place, for the copy
        int packed;
        // when the first of the sides counted ahead of time opens (before any clock, if one is open now)
        double opens;
        // in LIVE already
        boolean live;

        B(BlockPos pos, BlockState st, double at, float rn, float lum, boolean breaks, boolean shell, AABB box) {
            this.pos = pos;
            this.st = st;
            this.at = at;
            this.rn = rn;
            this.lum = lum;
            this.breaks = breaks;
            this.shell = shell;
            this.full = box.getXsize() > .999 && box.getYsize() > .999 && box.getZsize() > .999;
            this.hx = (float) (box.maxX - box.minX) / 2;
            this.hy = (float) (box.maxY - box.minY) / 2;
            this.hz = (float) (box.maxZ - box.minZ) / 2;
            this.ox = (float) (box.minX + box.maxX) / 2 - 0.5f;
            this.oy = (float) (box.minY + box.maxY) / 2 - 0.5f;
            this.oz = (float) (box.minZ + box.maxZ) / 2 - 0.5f;
        }
    }

    private static final Long2ObjectOpenHashMap<B> BLOCKS = new Long2ObjectOpenHashMap<>();
    // The ones whose time has come, and the rest by the tick it comes in: tens of thousands wait for a front that is still
    // far, and nothing has to look at them until then.
    private static final List<B> LIVE = new ArrayList<>();
    private static final Long2ObjectOpenHashMap<List<B>> WAITING = new Long2ObjectOpenHashMap<>();
    private static final long NEVER = -1000;
    private static long popped = NEVER;
    // the card draws them (FimBlocos), but for the few copies in SEE_THROUGH
    private static boolean card;
    private static final List<B> SEE_THROUGH = new ArrayList<>();
    private static final AABB FULL = new AABB(0, 0, 0, 1, 1, 1);

    private DecayBlocks() {
    }

    static boolean active() {
        return !BLOCKS.isEmpty();
    }

    static void clear() {
        BLOCKS.clear();
        LIVE.clear();
        WAITING.clear();
        SEE_THROUGH.clear();
        FimBlocos.clear();
        card = false;
    }

    // Half a second before it is reached: a little before anything shows.
    private static void wait(B b) {
        long tick = (long) Math.floor((b.at - 0.5) * 20);
        if (tick <= popped) {
            b.live = true;
            LIVE.add(b);
        } else {
            WAITING.computeIfAbsent(tick, k -> new ArrayList<>()).add(b);
        }
    }

    private static void wake(double now) {
        long tick = (long) Math.floor(now * 20);
        if (tick < popped || tick - popped > 40) {
            // the clock jumped
            for (long k : WAITING.keySet().toLongArray()) {
                if (k <= tick) {
                    wake(WAITING.remove(k));
                }
            }
        } else {
            for (long k = popped + 1; k <= tick; k++) {
                wake(WAITING.remove(k));
            }
        }
        popped = tick;
    }

    private static void wake(List<B> list) {
        if (list != null) {
            for (B b : list) {
                // (one whose time was moved up is in two of them)
                if (!b.live) {
                    b.live = true;
                    LIVE.add(b);
                }
            }
        }
    }

    // A seed from the server (Shigaraki.SEED).
    static void seed(int casterId, Vec3 p, Vec3 dir, float mode, float safeR, boolean breaks) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Entity caster = casterId < 0 ? null : level.getEntity(casterId);
        double sx = caster == null ? 0 : caster.getX(), sz = caster == null ? 0 : caster.getZ();
        double now = ShigFx.clock();
        boolean pele = com.starkinhon.battlegroundsmod.client.fx.ult.ShigPele.on();
        Decay.walk(level, p, (float) dir.x, (float) dir.y, Math.round(mode), dir.z, sx, sz, caster == null ? 0 : safeR,
                hit -> {
                    if (pele && !has(hit.pos())) {
                        com.starkinhon.battlegroundsmod.client.fx.ult.ShigPele.bloco(hit.pos(), hit.state(), now + hit.delay(), breaks);
                    } else {
                        add(level, hit.pos(), hit.state(), now + hit.delay(), breaks);
                    }
                });
    }

    // One block taken at a given time (the Fim do Mundo's front feeds these too).
    static void add(ClientLevel level, BlockPos pos, BlockState st, double at, boolean breaks) {
        long key = pos.asLong();
        B was = BLOCKS.get(key);
        if (was != null) {
            if (at < was.at) {
                was.at = at;
                if (!was.live) {
                    wait(was);
                }
            }
            return;
        }
        if (BLOCKS.size() >= MAX) {
            return;
        }
        int col = st.getMapColor(level, pos).col;
        float lum = (((col >> 16) & 255) * 0.3f + ((col >> 8) & 255) * 0.55f + (col & 255) * 0.15f) / 255f;
        // plants and other blocks with nothing to stand on get no shell; the rest a shell fitted to their shape
        boolean shell = !st.getCollisionShape(level, pos).isEmpty();
        AABB box = FULL;
        if (shell) {
            VoxelShape shape = st.getShape(level, pos);
            if (!shape.isEmpty()) {
                box = shape.bounds();
            }
        }
        B b = new B(pos, st, at, hash(pos), lum, breaks, shell, box);
        BLOCKS.put(key, b);
        wait(b);
    }

    static boolean has(BlockPos pos) {
        return BLOCKS.containsKey(pos.asLong());
    }

    private static float hash(BlockPos p) {
        long h = p.getX() * 374761393L + p.getY() * 668265263L + p.getZ() * 1442695041L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 65535f;
    }

    // Dust puffing off the crumbling blocks (the preview's DUST_VS): grey, rising and drifting.
    static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || BLOCKS.isEmpty()) {
            if (card || popped != NEVER) {
                clear();
                popped = NEVER;
            }
            return;
        }
        double now = ShigFx.clock();
        wake(now);
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        int puffs = 0;
        int kept = 0;
        for (int i = 0, n = LIVE.size(); i < n; i++) {
            B b = LIVE.get(i);
            double age = now - b.at;
            if (age > (b.breaks ? 2.4 : 6.5)) {
                BLOCKS.remove(b.pos.asLong());
                continue;
            }
            LIVE.set(kept++, b);
            if (b.breaks && !b.dusted && age > 0.55) {
                b.dusted = true;
                if (puffs < 260 && cam.distanceToSqr(b.pos.getX(), b.pos.getY(), b.pos.getZ()) < 80 * 80) {
                    puffs++;
                    var r = level.getRandom();
                    for (int j = b.rn > 0.5f ? 0 : 1; j < 2; j++) {
                        int g = 0x8A + r.nextInt(0x28);
                        int color = g << 16 | (int) (g * 0.94f) << 8 | (int) (g * 0.86f);
                        level.addParticle(ModParticles.dust(color, 1.2f + r.nextFloat() * 1.6f, 28 + r.nextInt(32), 0.93f), b.pos.getX() + r.nextDouble(),
                                b.pos.getY() + r.nextDouble(), b.pos.getZ() + r.nextDouble(), 0.035 + (r.nextDouble() - 0.5) * 0.03,
                                0.025 + r.nextDouble() * 0.06, (r.nextDouble() - 0.5) * 0.03);
                    }
                }
            }
        }
        LIVE.subList(kept, LIVE.size()).clear();
        if (FimBlocos.on()) {
            card = true;
            list(level, cam, now);
        } else if (card) {
            card = false;
            FimBlocos.clear();
        }
    }

    // What render() would draw from now to the next tick, for the card.
    private static void list(ClientLevel level, Vec3 cam, double now) {
        long tick = level.getGameTime();
        SEE_THROUGH.clear();
        FimBlocos.lista(BlockPos.containing(cam), now);
        int overlays = 0, copies = 0;
        for (B b : LIVE) {
            double age = now - b.at;
            if (age < -0.5 || b.breaks && age > 0.5 + 0.8 + b.rn * 0.7) {
                continue;
            }
            // still deep under others (most of them are)
            boolean under = b.opens > 0;
            if (under && now < b.opens - 0.1 && age < 0.4) {
                continue;
            }
            double cx = b.pos.getX() + 0.5 - cam.x, cy = b.pos.getY() + 0.5 - cam.y, cz = b.pos.getZ() + 0.5 - cam.z, d2 = cx * cx + cy * cy + cz * cz;
            boolean over = b.shell && (!b.breaks || age < 0.5) && overlays < CARD_OVERLAY && d2 < OVERLAY_DIST * OVERLAY_DIST;
            // (one that breaks before the next tick is both)
            boolean copy = b.breaks && age > 0.4 && copies < CARD_COPIES && d2 < COPY_DIST * COPY_DIST;
            if (!over && !copy) {
                continue;
            }
            // around it things change slowly: a look when it starts, at every tick while it is being uncovered, and then each
            // one in its turn
            long turn = tick + (int) (b.rn * 64);
            if (b.seen == Long.MIN_VALUE || turn % 4 == 0 || (copy ? b.light < 0.19f && turn % 2 == 0 : under)) {
                look(level, b, tick, true);
            }
            // (under others until then: it would only take the place of one that shows)
            if (over && (b.faces == 0 || now < b.opens - 0.1 || !b.breaks && level.getBlockState(b.pos) != b.st)) {
                over = false;
            }
            if (copy) {
                copies++;
                if (b.packed == 0 || turn % 4 == 0) {
                    b.packed = LevelRenderer.getLightColor(level, b.pos);
                }
                if (b.st.getRenderShape() == RenderShape.MODEL && b.st.getFluidState().isEmpty()
                        && !FimBlocos.copia(b.st, b.pos, b.at, b.rn, b.packed)) {
                    SEE_THROUGH.add(b);
                }
            }
            if (over) {
                overlays++;
            }
            if (over || copy && b.shell) {
                FimBlocos.casca(b.pos, b.at, b.rn, b.lum, b.light, b.faces, b.breaks, copy, over, b.hx, b.hy, b.hz, b.ox, b.oy, b.oz);
            }
        }
        FimBlocos.pronta();
    }

    static void render(Vec3 camera) {
        ShaderInstance sh = ShigShaders.decay;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (BLOCKS.isEmpty() || sh == null || level == null) {
            return;
        }
        double now = ShigFx.clock();
        boolean byCard = card && FimBlocos.on();
        if (byCard) {
            FimBlocos.desenha(camera, now, ShigDraw.origin(camera));
            if (SEE_THROUGH.isEmpty()) {
                return;
            }
        }
        long tick = level.getGameTime();
        float[] o = ShigDraw.origin(camera);
        sh.safeGetUniform("Origin").set(o[0], o[1], o[2]);
        // the copies falling apart, drawn with the game's own block models
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        BufferBuilder over = ShigDraw.begin();
        int overlays = 0, copies = 0;
        for (B b : byCard ? SEE_THROUGH : LIVE) {
            double age = now - b.at;
            if (age <= -0.4) {
                continue;
            }
            double cx = b.pos.getX() + 0.5 - camera.x, cy = b.pos.getY() + 0.5 - camera.y, cz = b.pos.getZ() + 0.5 - camera.z;
            double d2 = cx * cx + cy * cy + cz * cz;
            if (!b.breaks || age < 0.5) {
                if (!b.shell || byCard) {
                    continue;
                }
                if (overlays >= MAX_OVERLAY || d2 > OVERLAY_DIST * OVERLAY_DIST) {
                    continue;
                }
                if (!b.breaks && level.getBlockState(b.pos) != b.st) {
                    continue;
                }
                look(level, b, tick, false);
                if (b.faces == 0) {
                    continue;
                }
                float fade = b.breaks ? 1 : 1 - ShigDraw.smooth((float) (age - 4.5) / 1.5f);
                float sx = 0, sz = 0;
                if (age > 0 && age < 0.5) {
                    float t = (float) now, k = ShigDraw.smooth((float) age / 0.5f) * 0.025f;
                    sx = (float) Math.sin(t * 61 + b.rn * 30) * k;
                    sz = (float) Math.cos(t * 53 + b.rn * 17) * k;
                }
                cube(over, (float) cx + sx, (float) cy, (float) cz + sz, 1.004f, null, (float) age, b, b.light, fade, b.faces);
                overlays++;
                continue;
            }
            float life = 0.8f + b.rn * 0.7f;
            float k = (float) Math.min(1, (age - 0.5) / life);
            if (k >= 1 || copies >= MAX_COPIES || d2 > COPY_DIST * COPY_DIST) {
                continue;
            }
            look(level, b, tick, false);
            Vector3f ax = new Vector3f(b.rn - 0.5f, 0.35f, (b.rn * 7.3f) % 1 - 0.5f).normalize();
            float an = k * (1.5f + b.rn * 2);
            Quaternionf q = new Quaternionf().rotationAxis(an, ax);
            float s = 1 - k * k;
            float drop = k * k * 0.7f;
            if (b.st.getRenderShape() == RenderShape.MODEL && b.st.getFluidState().isEmpty()) {
                pose.pushPose();
                pose.translate(cx, cy - drop, cz);
                pose.mulPose(q);
                pose.scale(s, s, s);
                pose.translate(-0.5, -0.5, -0.5);
                com.starkinhon.battlegroundsmod.client.fx.WorldBlocks.single(mc.getBlockRenderer(), b.st, pose, source, LevelRenderer.getLightColor(level, b.pos));
                pose.popPose();
            }
            if (b.shell && !byCard) {
                cube(over, (float) cx, (float) (cy - drop), (float) cz, s * 1.006f, q, (float) age, b, b.light, 1, 63);
            }
            copies++;
        }
        source.endBatch();
        ShigDraw.draw(over, sh, ShigDraw.ALPHA, false, false);
    }

    private static final Direction[] SIDES = {Direction.EAST, Direction.WEST, Direction.UP, Direction.DOWN, Direction.SOUTH, Direction.NORTH};
    private static final BlockPos.MutableBlockPos BESIDE = new BlockPos.MutableBlockPos();

    // The light around the block, and which sides of its shell can be seen: one against a solid block is inside of it.
    // ahead: a side whose block goes before this one does counts as seen from now on (until then that block hides it).
    private static void look(ClientLevel level, B b, long tick, boolean ahead) {
        if (b.seen == tick) {
            return;
        }
        b.seen = tick;
        int raw = 0, faces = 0;
        double opens = Double.MAX_VALUE;
        for (int i = 0; i < 6; i++) {
            BESIDE.setWithOffset(b.pos, SIDES[i]);
            BlockState st = level.getBlockState(BESIDE);
            boolean solid = st.isSolidRender(level, BESIDE);
            if (!solid || !b.full) {
                faces |= 1 << i;
                opens = -Double.MAX_VALUE;
            } else if (ahead) {
                B by = BLOCKS.get(BESIDE.asLong());
                if (by != null && by.breaks && by.at < b.at + 0.15) {
                    faces |= 1 << i;
                    opens = Math.min(opens, by.at + 0.5);
                }
            }
            // (no light gets into a solid block)
            if (!solid || st.getLightEmission(level, BESIDE) > 0) {
                raw = Math.max(raw, level.getMaxLocalRawBrightness(BESIDE));
            }
        }
        float l = raw / 15f;
        b.light = 0.18f + 0.82f * l * l;
        b.faces = faces;
        b.opens = opens;
    }

    // The six faces, two triangles each: corners as signs, in SIDES' order.
    private static final float[][] NORMALS = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
    private static final float[][] CORNERS = new float[6][18];

    static {
        int[][] s = {{-1, -1}, {1, -1}, {1, 1}, {-1, -1}, {1, 1}, {-1, 1}};
        for (int n = 0; n < 6; n++) {
            float[] f = NORMALS[n];
            // two axes across the face
            float[] u = f[0] != 0 ? new float[] {0, 1, 0} : new float[] {1, 0, 0};
            float[] w = {f[1] * u[2] - f[2] * u[1], f[2] * u[0] - f[0] * u[2], f[0] * u[1] - f[1] * u[0]};
            for (int i = 0; i < 6; i++) {
                for (int k = 0; k < 3; k++) {
                    CORNERS[n][i * 3 + k] = f[k] + u[k] * s[i][0] + w[k] * s[i][1];
                }
            }
        }
    }

    // The block's shell box scaled by size around the block centre (cx, cy, cz), turned by q, carrying the block's
    // numbers for souls_shig_decay. A full block is the old cube of side size. faces: which ones, a bit each.
    private static void cube(BufferBuilder b, float cx, float cy, float cz, float size, Quaternionf q, float age, B blk, float light, float fade, int faces) {
        float hx = blk.hx * size, hy = blk.hy * size, hz = blk.hz * size, ox = blk.ox * size, oy = blk.oy * size, oz = blk.oz * size;
        Vector3f p = q == null ? null : new Vector3f();
        for (int n = 0; n < 6; n++) {
            if ((faces & 1 << n) == 0) {
                continue;
            }
            float[] f = NORMALS[n], c = CORNERS[n];
            float nx = f[0], ny = f[1], nz = f[2];
            if (q != null) {
                p.set(nx, ny, nz).rotate(q);
                nx = p.x;
                ny = p.y;
                nz = p.z;
            }
            for (int i = 0; i < 18; i += 3) {
                float x = c[i] * hx + ox, y = c[i + 1] * hy + oy, z = c[i + 2] * hz + oz;
                if (q != null) {
                    p.set(x, y, z).rotate(q);
                    x = p.x;
                    y = p.y;
                    z = p.z;
                }
                ShigDraw.v(b, cx + x, cy + y, cz + z, blk.lum, light, fade, 1, age, blk.rn, 0, 0, 0, 0, nx, ny, nz);
            }
        }
    }
}
