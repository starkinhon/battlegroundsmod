// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import static com.starkinhon.battlegroundsmod.world.LandNoise.h32;
import static com.starkinhon.battlegroundsmod.world.LandNoise.smooth;
import static com.starkinhon.battlegroundsmod.world.LandNoise.val;
import static com.starkinhon.battlegroundsmod.world.LandNoise.wave;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

// The hand that shapes what stands on the new land (tools/mundo: naruto.py, jujutsu.py, dragao.py and tools/arenas/grid.py, in Java):
// limbs, heads of leaves, boulders, trees, mushrooms, crystals, pillars. It writes only in its own chunk, so each chunk a piece touches
// makes its own part of it, from the position alone. Heights are the preview's: 0 is the first block over the sea's surface.
final class Sculpt {
    static final int SEA = SoulsLand.SEA;

    interface Shape {
        boolean in(double x, double y, double z);
    }

    interface Paint {
        BlockState at(double x, double y, double z);
    }

    enum Where {
        ANY, AIR, SOLID
    }

    // Three tones of a crown: the lit top, the middle, the shade under it.
    record Tones(BlockState light, BlockState mid, BlockState dark) {
        static Tones of(String light, String mid, String dark) {
            return new Tones(SoulsGround.of(light), SoulsGround.of(mid), SoulsGround.of(dark));
        }
    }

    static final Tones LEAF = Tones.of("folhas_da_folha_clara_cheia", "folhas_da_folha_cheia", "folhas_da_folha_escura_cheia"),
            PINE = Tones.of("folhas_de_pinheiro_cheia", "folhas_de_pinheiro_cheia", "folhas_de_pinheiro_escura_cheia"),
            CEDAR = Tones.of("folhas_de_cedro_clara_cheia", "folhas_de_cedro_cheia", "folhas_de_cedro_cheia"),
            RED = Tones.of("folhas_de_bordo_vermelhas_cheia", "folhas_de_bordo_vermelhas_cheia", "folhas_de_bordo_carmim_cheia"),
            ORANGE = Tones.of("folhas_de_bordo_douradas_cheia", "folhas_de_bordo_laranjas_cheia", "folhas_de_bordo_laranjas_cheia"),
            CRIMSON = Tones.of("folhas_de_bordo_vermelhas_cheia", "folhas_de_bordo_carmim_cheia", "folhas_de_bordo_carmim_cheia"),
            CYPRESS = Tones.of("folhas_de_cipreste_claras_cheia", "folhas_de_cipreste_cheia", "folhas_de_cipreste_cheia"),
            HANAMI = Tones.of("folhas_de_hanami_claras_cheia", "folhas_de_hanami_vivas_cheia", "folhas_de_hanami_cheia"),
            PALM = Tones.of("folha_de_coqueiro_clara", "folha_de_coqueiro", "folha_de_coqueiro");
    private static final BlockState SPRUCE_LOG = Blocks.SPRUCE_LOG.defaultBlockState(), OAK_LOG = Blocks.OAK_LOG.defaultBlockState(),
            OAK_WOOD = Blocks.OAK_WOOD.defaultBlockState(), SNOW = Blocks.SNOW_BLOCK.defaultBlockState(), MUSHROOM_STEM = Blocks.MUSHROOM_STEM.defaultBlockState(),
            WHITE_SPOT = Blocks.WHITE_TERRACOTTA.defaultBlockState(), CAP = SoulsGround.of("chapeu_cogumelo"), STALK = SoulsGround.of("caule_gigante"),
            GRASS = Blocks.GRASS_BLOCK.defaultBlockState(), DIRT = Blocks.DIRT.defaultBlockState(), AIR = Blocks.AIR.defaultBlockState(),
            WATER = Blocks.WATER.defaultBlockState(), BLACK_WOOD = SoulsGround.of("madeira_negra"), CURSED_VEIN = SoulsGround.of("veio_amaldicoado"),
            VIOLET = SoulsGround.of("folhas_violeta_cheia"), PALM_BARK = SoulsGround.of("tronco_de_coqueiro"), PALM_RING = Blocks.STRIPPED_JUNGLE_LOG.defaultBlockState();
    static final Paint SANDY = mix("smooth_sandstone 3 terracotta 1 orange_terracotta 1");

    final WorldGenLevel level;
    final SoulsLand land;
    final ChunkAccess chunk;
    final int x0, z0;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

    Sculpt(WorldGenLevel level, SoulsLand land, int cx, int cz) {
        this.level = level;
        this.land = land;
        this.chunk = level.getChunk(cx, cz);
        x0 = cx << 4;
        z0 = cz << 4;
    }

    boolean in(int x, int z) {
        return x >> 4 == x0 >> 4 && z >> 4 == z0 >> 4;
    }

    boolean near(double x, double z, double reach) {
        return x + reach >= x0 && x - reach <= x0 + 16 && z + reach >= z0 && z - reach <= z0 + 16;
    }

    // The land's top over the sea, anywhere.
    int em(double x, double z) {
        return land.ground((int) x, (int) z) - SEA;
    }

    int emRound(double x, double z) {
        return land.ground((int) Math.rint(x), (int) Math.rint(z)) - SEA;
    }

    // Is the ground near level "n" blocks round?
    boolean level(int x, int z, int n, boolean loose) {
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int a = -n; a <= n; a += n) {
            for (int b = -n; b <= n; b += n) {
                int y = land.ground(x + a, z + b);
                lo = Math.min(lo, y);
                hi = Math.max(hi, y);
            }
        }
        return hi - lo <= (loose ? 4 : 2);
    }

    BlockState get(int x, int y, int z) {
        return chunk.getBlockState(pos.set(x, y + SEA, z));
    }

    static boolean open(BlockState there) {
        return there.isAir() || there.canBeReplaced() && there.getFluidState().isEmpty();
    }

    void put(int x, int y, int z, BlockState state) {
        pos.set(x, y + SEA, z);
        if (y + SEA < level.getMaxBuildHeight() && y + SEA > level.getMinBuildHeight() + 5 && chunk.getBlockState(pos) != state) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    // One block, when it falls in this chunk.
    void set(int x, int y, int z, BlockState state) {
        if (in(x, z)) {
            put(x, y, z, state);
        }
    }

    static BlockState axis(BlockState log, Direction.Axis axis) {
        return log.setValue(RotatedPillarBlock.AXIS, axis);
    }

    static Paint of(BlockState state) {
        return (x, y, z) -> state;
    }

    static Paint of(String name) {
        return of(SoulsGround.of(name));
    }

    // "block weight block weight ...": laid out in patches.
    static Paint mix(String names) {
        String[] n = names.split(" ");
        BlockState[] of = new BlockState[n.length / 2];
        double[] cut = new double[of.length];
        double sum = 0;
        for (int i = 0; i < of.length; i++) {
            of[i] = SoulsGround.of(n[i * 2]);
            sum += Double.parseDouble(n[i * 2 + 1]);
            cut[i] = sum;
        }
        double all = sum;
        return (x, y, z) -> {
            int bx = (int) Math.floor(x), by = (int) Math.floor(y), bz = (int) Math.floor(z);
            double v = (.5 + .475 * val(x * .2 + y * .13, z * .2 - y * .17, 97) * 1.3 + (h32(bx * 31L + by, bz, 98) - .5) * .4) * all;
            for (int i = 0; i < of.length - 1; i++) {
                if (v < cut[i]) {
                    return of[i];
                }
            }
            return of[of.length - 1];
        };
    }

    void fill(double lx, double ly, double lz, double hx, double hy, double hz, Shape shape, Paint paint, Where where) {
        int ax = Math.max(x0, (int) Math.floor(lx)), bx = Math.min(x0 + 15, (int) Math.ceil(hx)), az = Math.max(z0, (int) Math.floor(lz)), bz = Math.min(z0 + 15, (int) Math.ceil(hz));
        int ay = (int) Math.floor(ly), by = (int) Math.ceil(hy);
        for (int x = ax; x <= bx; x++) {
            for (int z = az; z <= bz; z++) {
                for (int y = ay; y <= by; y++) {
                    if (!shape.in(x + .5, y + .5, z + .5)) {
                        continue;
                    }
                    if (where != Where.ANY && open(get(x, y, z)) != (where == Where.AIR)) {
                        continue;
                    }
                    put(x, y, z, paint.at(x + .5, y + .5, z + .5));
                }
            }
        }
    }

    // ---- limbs

    static double[] p(double x, double y, double z) {
        return new double[] {x, y, z};
    }

    // Points of a smooth curve through the control points (Bezier).
    static double[][] bent(int n, double[]... pts) {
        double[][] out = new double[n][];
        for (int i = 0; i < n; i++) {
            double t = (double) i / (n - 1);
            double[][] q = pts.clone();
            for (int m = q.length - 1; m > 0; m--) {
                double[][] r = new double[m][];
                for (int j = 0; j < m; j++) {
                    r[j] = p(q[j][0] * (1 - t) + q[j + 1][0] * t, q[j][1] * (1 - t) + q[j + 1][1] * t, q[j][2] * (1 - t) + q[j + 1][2] * t);
                }
                q = r;
            }
            out[i] = q[0];
        }
        return out;
    }

    // How far a point is from the outside of a limb between a and b (under 0: in it).
    static double cap(double x, double y, double z, double[] a, double[] b, double ra, double rb) {
        double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2], l = Math.max(1e-9, dx * dx + dy * dy + dz * dz);
        double px = x - a[0], py = y - a[1], pz = z - a[2], h = Math.max(0, Math.min(1, (px * dx + py * dy + pz * dz) / l));
        double qx = px - dx * h, qy = py - dy * h, qz = pz - dz * h;
        return Math.sqrt(qx * qx + qy * qy + qz * qz) - (ra + (rb - ra) * h);
    }

    void limb(double r0, double r1, Paint paint, int n, double[]... pts) {
        double[][] p = pts.length > 2 ? bent(n, pts) : pts;
        int m = p.length - 1;
        for (int i = 0; i < m; i++) {
            limb(p[i], p[i + 1], r0 + (r1 - r0) * i / m, r0 + (r1 - r0) * (i + 1) / m, paint);
        }
    }

    void limb(double r0, double r1, Paint paint, double[]... pts) {
        limb(r0, r1, paint, 12, pts);
    }

    void limb(double[] a, double[] b, double ra, double rb, Paint paint) {
        double r = Math.max(ra, rb) + 1;
        if (!near((a[0] + b[0]) / 2, (a[2] + b[2]) / 2, r + Math.max(Math.abs(a[0] - b[0]), Math.abs(a[2] - b[2])) / 2)) {
            return;
        }
        fill(Math.min(a[0], b[0]) - r, Math.min(a[1], b[1]) - r, Math.min(a[2], b[2]) - r, Math.max(a[0], b[0]) + r, Math.max(a[1], b[1]) + r, Math.max(a[2], b[2]) + r,
                (x, y, z) -> cap(x, y, z, a, b, ra, rb) < 0, paint, Where.ANY);
    }

    // ---- leaves

    // Heads of leaves as one body: light on top, dark underneath. heads: x, y, z, r. Only into the air.
    void heads(Tones t, double squash, double[]... heads) {
        double lx = 1e9, ly = 1e9, lz = 1e9, hx = -1e9, hy = -1e9, hz = -1e9;
        for (double[] h : heads) {
            lx = Math.min(lx, h[0] - h[3] - 1);
            ly = Math.min(ly, h[1] - h[3] - 1);
            lz = Math.min(lz, h[2] - h[3] - 1);
            hx = Math.max(hx, h[0] + h[3] + 1);
            hy = Math.max(hy, h[1] + h[3] + 1);
            hz = Math.max(hz, h[2] + h[3] + 1);
        }
        int ax = Math.max(x0, (int) Math.floor(lx)), bx = Math.min(x0 + 15, (int) Math.ceil(hx)), az = Math.max(z0, (int) Math.floor(lz)), bz = Math.min(z0 + 15, (int) Math.ceil(hz));
        for (int i = ax; i <= bx; i++) {
            for (int k = az; k <= bz; k++) {
                double x = i + .5, z = k + .5;
                boolean any = false;
                for (double[] h : heads) {
                    double q = h[3] * 1.05 + .01;
                    any |= (x - h[0]) * (x - h[0]) + (z - h[2]) * (z - h[2]) < q * q;
                }
                if (!any) {
                    continue;
                }
                double s = Math.sin(x * 1.3 + z * .7);
                for (int j = (int) Math.floor(ly); j <= (int) Math.ceil(hy); j++) {
                    double y = j + .5, e = s * Math.sin(z * 1.1 - y * .9) * .05 + 1, light = -9;
                    for (double[] h : heads) {
                        double v = (y - h[1]) * squash, dx = x - h[0], dz = z - h[2];
                        if (dx * dx + v * v + dz * dz < h[3] * e * h[3] * e) {
                            light = Math.max(light, v / h[3] + .18 * dx / h[3]);
                        }
                    }
                    if (light > -8 && open(get(i, j, k))) {
                        put(i, j, k, light > .45 ? t.light : light > -.30 ? t.mid : t.dark);
                    }
                }
            }
        }
    }

    void bush(double x, double y, double z, double a, double b, Tones t) {
        heads(t, 1.15, new double[] {x, y + 1.2, z, 1.7 + b}, new double[] {x + 2, y + 1, z + 1, 1.2 + a});
    }

    // ---- stone

    void rock(double x, double y, double z, double s, Paint paint, double tall) {
        if (!near(x, z, s * 1.3 + 1)) {
            return;
        }
        double p = h32((long) x, (long) z, 95) * 6, q = h32((long) x, (long) z, 96) * 6;
        fill(x - s * 1.3, y - 2, z - s * 1.3, x + s * 1.3, y + s * Math.max(1, tall) + 1, z + s * 1.3, (X, Y, Z) -> {
            double dx = (X - x) / s, dy = (Y - y) / (s * tall), dz = (Z - z) / s, r = dx * dx + dy * dy + dz * dz;
            if (r > 1.34) {
                return false;
            }
            double a = Math.atan2(dz, dx);
            return r < 1 + .22 * Math.sin(a * 3 + p) + .12 * Math.sin(a * 5 + q + Y);
        }, paint, Where.ANY);
    }

    void rock(double x, double y, double z, double s, Paint paint) {
        rock(x, y, z, s, paint, .8);
    }

    // A bow of rock standing on its two feet; low: where they begin, the crown at about 3/4 of the two heights given.
    void bow(double x, double z, double turn, double e, double low, double h1, double h2, double r0, double r1, Paint paint) {
        double u = Math.cos(turn), w = Math.sin(turn);
        limb(r0, r1, paint, 14, p(x - u * e, low, z - w * e), p(x - u * e * .9, h1, z - w * e * .9), p(x + u * e * .7, h2, z + w * e * .7), p(x + u * e, low, z + w * e));
    }

    // Every top block of the given rock inside a box turns to moss (or snow, now and then bare).
    void cover(double x, double z, double r, int low, int high, java.util.function.Predicate<BlockState> on, BlockState with, double bare) {
        for (int i = Math.max(x0, (int) Math.floor(x - r)); i <= Math.min(x0 + 15, (int) Math.ceil(x + r)); i++) {
            for (int k = Math.max(z0, (int) Math.floor(z - r)); k <= Math.min(z0 + 15, (int) Math.ceil(z + r)); k++) {
                for (int y = high; y >= low; y--) {
                    if (on.test(get(i, y, k)) && open(get(i, y + 1, k)) && h32(i * 7L + y, k, 99) >= bare) {
                        put(i, y, k, with);
                    }
                }
            }
        }
    }

    // ---- trees

    // A pine bent by the wind: flat pads on one side. side: which way (NaN: its own).
    void crookedPine(int x, int z, double tall, double y0, Tones t, double side) {
        double a = Double.isNaN(side) ? h32(x, z, 61) * 6.28 : side, c = Math.cos(a), s = Math.sin(a);
        double[][] p = bent(9, p(x + .5, y0 - 1, z + .5), p(x + .5 - c * tall * .12, y0 + tall * .5, z + .5 - s * tall * .12), p(x + .5 + c * tall * .42, y0 + tall, z + .5 + s * tall * .42));
        double r = tall > 9 ? .8 : .62;
        for (int i = 0; i < 8; i++) {
            limb(p[i], p[i + 1], r, r, of(SPRUCE_LOG));
        }
        for (int k = 0; k < 3; k++) {
            double b = a + (k == 0 ? -1.1 : k == 1 ? .9 : 0), e = tall * (k == 0 ? .24 : k == 1 ? .25 : .22) + 1;
            double[] q = p[4 + k * 2];
            heads(t, 2.3, new double[] {q[0] + Math.cos(b) * e * .7, q[1] + 1, q[2] + Math.sin(b) * e * .7, e},
                    new double[] {q[0] + Math.cos(b + .9) * e * 1.3, q[1] + .6, q[2] + Math.sin(b + .9) * e * 1.3, e * .66});
        }
    }

    void crookedPine(int x, int z, double tall, double y0, Tones t) {
        crookedPine(x, z, tall, y0, t, Double.NaN);
    }

    // The great round tree of the Folha, here in its small sizes (naruto.py, arvore).
    void roundTree(int x, int z, double tall, double q, int y0, Tones tones) {
        double t = h32(x, z, 1110) * 6.28, r = .5 + tall * .055, cx = x + .5, cz = z + .5;
        fill(cx - r * 2.6 - 1, y0 - 4, cz - r * 2.6 - 1, cx + r * 2.6 + 1, y0 + tall, cz + r * 2.6 + 1, (X, Y, Z) -> {
            double d = Math.hypot(X - cx, Z - cz), foot = Math.max(0, Math.min(1, 1 - (Y - y0) / (r * 2.4)));
            return d < r * (1 - .35 * Math.max(0, Math.min(1, (Y - y0) / tall))) + (foot > 0 ? r * 1.1 * foot * foot * (.55 + .45 * Math.sin(Math.atan2(Z - cz, X - cx) * 5 + t)) : 0);
        }, of(OAK_WOOD), Where.ANY);
        double[][] lobes = new double[7][];
        lobes[0] = new double[] {cx, y0 + tall + q * .30, cz, q * .92};
        for (int k = 0; k < 6; k++) {
            double a = t + k * 1.047 + .25 * Math.sin(k * 5 + t), e = q * (.80 + .22 * ((k * 7 + (int) (t * 3)) % 3) / 2), s = q * (.52 + .14 * ((k * 5 + (int) (t * 7)) % 3) / 2);
            double y = y0 + tall + q * (k % 2 == 1 ? .12 : -.22);
            lobes[k + 1] = new double[] {cx + Math.cos(a) * e, y, cz + Math.sin(a) * e, s};
            if (k % 2 == 0) {
                limb(Math.max(.7, r * .45), .7, of(OAK_WOOD), p(cx, y0 + tall * .62, cz), p(cx + Math.cos(a) * e, y - s * .4, cz + Math.sin(a) * e));
            }
        }
        heads(tones, 1.15, lobes);
    }

    // The round tree on the rocks of the anime: a trunk with a bend, heads like a cloud (dragao.py, redonda).
    void cloudTree(int x, int z, double tall, double q, double y0) {
        double t = h32(x, z, 3210) * 6.28, px = x + .5 + Math.cos(t) * tall * .14, pz = z + .5 + Math.sin(t) * tall * .14, py = y0 + tall;
        limb(.6 + tall * .035, .6, of(OAK_LOG), p(x + .5, y0 - 1, z + .5), p(x + .5 - Math.cos(t) * tall * .05, y0 + tall * .5, z + .5 - Math.sin(t) * tall * .05), p(px, py, pz));
        double[][] lobes = new double[6][];
        lobes[0] = new double[] {px, py + q * .42, pz, q * .82};
        for (int k = 0; k < 5; k++) {
            double a = t + k * 1.257, e = q * (.66 + .16 * (k * 2 % 3) / 2);
            lobes[k + 1] = new double[] {px + Math.cos(a) * e, py + (k % 2 == 1 ? .18 : -.10) * q, pz + Math.sin(a) * e, q * (.52 + .10 * (k % 3))};
        }
        heads(LEAF, 1.2, lobes);
    }

    // A low broad tree (maple): the trunk leans and forks, the crown lies in flat clouds (jujutsu.py, espalhada).
    void spread(int x, int z, double tall, double q, double y0, Tones tones, Paint log) {
        double a = h32(x, z, 2010), b = h32(x, z, 2011), t = a * 6.28, ca = Math.cos(t), sa = Math.sin(t);
        double[] top = p(x + .5 + ca * tall * .16, y0 + tall * .55, z + .5 + sa * tall * .16);
        limb(.75 + tall * .035, .6 + tall * .02, log, p(x + .5, y0 - 2, z + .5), p(x + .5 - ca * tall * .06, y0 + tall * .3, z + .5 - sa * tall * .06), top);
        double[][] lobes = new double[6][];
        lobes[0] = new double[] {top[0], y0 + tall, top[2], q * .74};
        for (int k = 0; k < 5; k++) {
            double w = t + k * 6.283 / 5 + .3 * Math.sin(k * 3 + b * 6), e = q * (.72 + .30 * ((k * 5 + (int) (b * 7)) % 4) / 3), r = q * (.42 + .16 * ((k * 3 + (int) (a * 7)) % 3) / 2);
            double y = y0 + tall * (.70 + .22 * (k * 2 % 3) / 2);
            lobes[k + 1] = new double[] {top[0] + Math.cos(w) * e, y, top[2] + Math.sin(w) * e, r};
            limb(.65, .5, log, top, p(lobes[k + 1][0], y - .5, lobes[k + 1][2]));
        }
        heads(tones, 1.6, lobes);
    }

    // A dark fir in ragged tiers (naruto.py, cone).
    void fir(int x, int z, double tall, double q, int y0) {
        for (int y = y0; y <= y0 + (int) tall - 2; y++) {
            set(x, y, z, SPRUCE_LOG);
        }
        double p = h32(x, z, 1640) * 6, y1 = y0 + tall * .22, cx = x + .5, cz = z + .5;
        fill(x - q * 1.4, y1, z - q * 1.4, x + q * 1.4 + 1, y0 + tall, z + q * 1.4 + 1, (X, Y, Z) -> {
            double u = (Y - y1) / (y0 + tall - y1), v = (Y - y1) / 3.2;
            return u > 0 && u < 1 && Math.hypot(X - cx, Z - cz) < q * (1.04 - u) * (.55 + .6 * (1 - (v - Math.floor(v)))) * (1 + .14 * Math.sin(Math.atan2(Z - cz, X - cx) * 3 + p + Y)) + .4;
        }, (X, Y, Z) -> {
            double v = (Y - y1) / 3.2;
            return v - Math.floor(v) > .5 ? PINE.light : PINE.dark;
        }, Where.AIR);
    }

    // The spruce of the Norte Gelado: tiers of drooping boughs, each with its load of snow. lean: how far the top leans.
    void snowyPine(int x, int z, double tall, double q, int y0, boolean broken, double lean) {
        double reach = q * 1.2 + lean + 2;
        if (!near(x, z, reach)) {
            return;
        }
        double p = h32(x, z, 3120) * 6.28, t = h32(x, z, 3121) * 6.28, ux = Math.cos(t) * lean, uz = Math.sin(t) * lean, top = tall * (broken ? .72 : 1);
        limb(.55 + tall * .022, .5, of(SPRUCE_LOG), p(x + .5, y0 - 2, z + .5), p(x + .5 + ux * top / tall, y0 + top - 1, z + .5 + uz * top / tall));
        double step = 2.9 + tall * .035, y1 = y0 + 2 + tall * .10;
        int low = (int) Math.floor(y1 - 6), n = y0 + (int) Math.ceil(tall) + 3 - low;
        boolean[] leaf = new boolean[n + 1];
        for (int i = Math.max(x0, (int) Math.floor(x - reach)); i <= Math.min(x0 + 15, (int) Math.ceil(x + reach)); i++) {
            for (int k = Math.max(z0, (int) Math.floor(z - reach)); k <= Math.min(z0 + 15, (int) Math.ceil(z + reach)); k++) {
                java.util.Arrays.fill(leaf, false);
                boolean any = false;
                int m = 0;
                for (double y = y1; y < y0 + tall - 1; m++) {
                    double u = (y - y1) / (y0 + tall - y1), w = (y - y0) / tall, dx = i + .5 - x - .5 - ux * w, dz = k + .5 - z - .5 - uz * w, d = Math.hypot(dx, dz), wide = q * Math.pow(1 - u, .85) + .7;
                    if (d < wide * 1.2) {
                        double an = Math.atan2(dz, dx), e = wide * (1 + .13 * Math.sin(an * 5 + p + m * 2.1) + .07 * Math.sin(an * 9 - m));
                        if (d < e) {
                            double at = y - .32 * d * d / Math.max(1, wide * 1.2);
                            for (int j = (int) Math.ceil(at - .9 - .5); j + .5 < at + 1.5 + 1.3 * (1 - d / e); j++) {
                                if (j >= low && j - low < n && (!broken || j + .5 < y0 + top)) {
                                    leaf[j - low] = any = true;
                                }
                            }
                        }
                    }
                    y += step * (1 - .35 * u);
                }
                double dt = Math.hypot(i - x - ux, k - z - uz);
                if (!broken && dt < .8) {
                    for (int j = y0 + (int) tall - 3; j <= y0 + (int) tall; j++) {
                        leaf[j - low] = any = true;
                    }
                }
                if (!any) {
                    continue;
                }
                double d = Math.hypot(i - x, k - z);
                for (int j = 0; j < n; j++) {
                    if (leaf[j] && open(get(i, j + low, k))) {
                        put(i, j + low, k, !leaf[j + 1] && h32(i, k * 31L + j + low, 3122) > .05 ? SNOW : d < q * .3 ? PINE.dark : PINE.light);
                    }
                }
            }
        }
    }

    // The palm of Kame's island (kame.py, palma): a thin bent trunk in rings, eight arched fronds.
    void palm(int x, int z, double y0, double tall, double way, double lean) {
        double dx = Math.cos(way), dz = Math.sin(way);
        if (!near(x + dx * lean, z + dz * lean, 11 + lean)) {
            return;
        }
        double[][] p = bent(12, p(x + .5, y0, z + .5), p(x + .5 + dx * lean * .15, y0 + tall * .45, z + .5 + dz * lean * .15), p(x + .5 + dx * lean, y0 + tall, z + .5 + dz * lean));
        Paint bark = (X, Y, Z) -> Math.floorMod((int) Math.floor(Y), 3) < 1 ? PALM_RING : PALM_BARK;
        for (int i = 0; i < 11; i++) {
            limb(p[i], p[i + 1], 1.05 - .035 * i, 1.05 - .035 * i, bark);
        }
        double[] t = p[11];
        fill(t[0] - 2, t[1] - 2, t[2] - 2, t[0] + 2, t[1] + 2, t[2] + 2, (X, Y, Z) -> (X - t[0]) * (X - t[0]) + (Y - t[1]) * (Y - t[1]) + (Z - t[2]) * (Z - t[2]) < 1.96, of(PALM_BARK), Where.ANY);
        double r0 = h32(x, z, 70), r1 = h32(x, z, 71);
        for (int k = 0; k < 8; k++) {
            double a = r0 * 6 + k * Math.PI / 4 + (r1 - .5) * .2, q = 5.6 + 2.4 * h32(k, x, 75), up = k % 2 == 1 ? 2.6 : .8, c = Math.cos(a), s = Math.sin(a);
            double[][] arc = bent(14, p(t[0], t[1] + .8, t[2]), p(t[0] + c * q * .5, t[1] + up + 1.2, t[2] + s * q * .5), p(t[0] + c * q, t[1] - q * .4 + up * .5, t[2] + s * q));
            Paint frond = of(k % 3 == 0 ? PALM.light : PALM.mid);
            for (int i = 0; i < 14; i++) {
                double[] v = arc[i];
                double w = 1.15 * Math.sin(Math.PI * (.2 + .76 * i / 13)) + .3;
                fill(v[0] - 2, v[1] - 2, v[2] - 2, v[0] + 2, v[1] + 2, v[2] + 2, (X, Y, Z) -> {
                    double side = Math.abs(-(X - v[0]) * s + (Z - v[2]) * c);
                    return side < w && Math.abs((X - v[0]) * c + (Z - v[2]) * s) < .75 && Math.abs(Y - v[1] + .4 * side) < .62;
                }, frond, Where.AIR);
            }
        }
    }

    // ---- the strange growths

    void mushroom(int x, int z, double tall, double q, int y0) {
        limb(1.1, .8, of(MUSHROOM_STEM), p(x + .5, y0 - 1, z + .5), p(x + .8, y0 + tall, z + .5));
        fill(x - q - 1, y0 + tall - 1, z - q - 1, x + q + 2, y0 + tall + q, z + q + 2, (X, Y, Z) -> {
            double a = Math.hypot(X - x - .5, Z - z - .5) / q, b = (Y - y0 - tall) / (q * .62);
            return a * a + b * b < 1;
        }, (X, Y, Z) -> h32((long) Math.floor(X / 2), (long) (Math.floor(Z / 2) * 57 + Math.floor(Y / 2)), 1230) > .84 ? WHITE_SPOT : CAP, Where.ANY);
        int y = (int) (y0 + tall - 1);
        fill(x - q, y, z - q, x + q + 1, y, z + q + 1, (X, Y, Z) -> Math.hypot(X - x - .5, Z - z - .5) < q - .6, of(MUSHROOM_STEM), Where.SOLID);
    }

    // The violet fungus of the black wood.
    void fungus(int x, int z, double tall, double q, int y0) {
        limb(.95, .7, of(BLACK_WOOD), p(x + .5, y0 - 1, z + .5), p(x + 1, y0 + tall, z + .5));
        fill(x - q - 1, y0 + tall - 1, z - q - 1, x + q + 2, y0 + tall + q, z + q + 2, (X, Y, Z) -> {
            double a = Math.hypot(X - x - .8, Z - z - .5) / q, b = (Y - y0 - tall) / (q * .7);
            return a * a + b * b < 1 && Y >= y0 + tall;
        }, (X, Y, Z) -> h32((long) X, (long) (Math.floor(Z) * 57 + Y), 2750) > .72 ? CURSED_VEIN : VIOLET, Where.ANY);
    }

    // A leaf as large as a roof on its own stalk: it rises, bends over and hangs; some pour water from the tip (naruto.py, folhona).
    void greatLeaf(int x, int z, double tall, double far, double wide, double turn, int y0, boolean water, boolean yellow) {
        double c = Math.cos(turn), s = Math.sin(turn);
        if (!near(x + c * far / 2, z + s * far / 2, far / 2 + wide + 4)) {
            return;
        }
        BlockState light = SoulsGround.of(yellow ? "folha_gigante_amarela" : "folha_gigante"), dark = SoulsGround.of(yellow ? "folha_gigante" : "folha_gigante_escura");
        double[][] p = bent(26, p(x + .5, y0 + tall * .62, z + .5), p(x + .5 + c * far * .25, y0 + tall * 1.22, z + .5 + s * far * .25), p(x + .5 + c * far * .8, y0 + tall * 1.12, z + .5 + s * far * .8),
                p(x + .5 + c * far, y0 + tall * .62, z + .5 + s * far));
        limb(1.6, 1.1, of(STALK), p(x + .5 - c * 2, y0 - 2, z + .5 - s * 2), p(x + .5 - c * 1.5, y0 + tall * .4, z + .5 - s * 1.5), p[3]);
        for (int i = 0; i < 25; i++) {
            double u = i / 25., w = wide * Math.pow(Math.sin(Math.PI * Math.min(1, .10 + u * .93)), .7);
            for (double q = -w; q <= w + .1; q += .5) {
                for (int f = 0; f < 2; f++) {
                    double px = p[i][0] + (p[i + 1][0] - p[i][0]) * f * .5, py = p[i][1] + (p[i + 1][1] - p[i][1]) * f * .5, pz = p[i][2] + (p[i + 1][2] - p[i][2]) * f * .5, aq = Math.abs(q);
                    int bx = (int) Math.floor(px - s * q), bz = (int) Math.floor(pz + c * q), by = (int) Math.floor(py + (water ? Math.pow(aq, 1.6) * .22 : aq * .34));
                    if (!in(bx, bz)) {
                        continue;
                    }
                    BlockState there = get(bx, by, bz);
                    if (open(there) || there == light || there == dark || there == STALK || there.is(net.minecraft.tags.BlockTags.LEAVES)) {
                        put(bx, by, bz, aq < .8 ? STALK : (int) (aq + i * .9) % 4 == 0 ? dark : light);
                    }
                    if (aq <= w - 1 && open(get(bx, by - 1, bz))) {
                        put(bx, by - 1, bz, dark);
                    }
                }
            }
        }
        if (water) {
            int tx = (int) Math.floor(p[25][0] + c * 1.5), tz = (int) Math.floor(p[25][2] + s * 1.5), y1 = (int) p[25][1] + 1;
            for (int a = -2; a <= 2; a++) {
                for (int b = -2; b <= 2; b++) {
                    if (a * a + b * b < 5.5 && in(tx + a, tz + b)) {
                        for (int y = Math.max(0, em(tx + a, tz + b) + 1); y <= y1; y++) {
                            put(tx + a, y, tz + b, WATER);
                        }
                    }
                }
            }
        }
    }

    private static final BlockState[][] BALLS = {{SoulsGround.of("folha_gigante_escura"), SoulsGround.of("pink_terracotta")}, {SoulsGround.of("caule_gigante"), SoulsGround.of("white_terracotta")},
            {SoulsGround.of("green_terracotta"), SoulsGround.of("petala_gigante_rosa")}};

    // The round spotted growths of the toads' land.
    void ball(int x, int z, double q, int y0, int kind) {
        BlockState[] of = BALLS[kind % 3];
        fill(x - q - 1, y0 - 3, z - q - 1, x + q + 1, y0 + q, z + q + 1, (X, Y, Z) -> (X - x) * (X - x) + (Y - y0) * 1.18 * ((Y - y0) * 1.18) + (Z - z) * (Z - z) < q * q, (X, Y, Z) -> {
            double u = X - x, w = Y - y0, v = Z - z, a = Math.atan2(v, u) * q / 2.1, b = Math.atan2(w, Math.hypot(u, v)) * q / 2.1, i = Math.floor(b), half = Math.floorMod((int) i, 2) * .5;
            double j = Math.floor(a + half), d = Math.hypot(b - i - .5, a + half - j - .5);
            return d < .15 + .28 * h32((long) i, (long) j, 1530 + kind) ? of[1] : of[0];
        }, Where.ANY);
    }

    // ---- ice

    private static final BlockState ICE = Blocks.ICE.defaultBlockState(), PACKED = Blocks.PACKED_ICE.defaultBlockState(), BLUE = Blocks.BLUE_ICE.defaultBlockState();

    // One shard: six sides, blue heart, clear point.
    void shard(double[] b, double[] d, double length, double r, double spin) {
        double ux = -d[2], uz = d[0], n = Math.hypot(ux, uz);
        ux = n > 1e-4 ? ux / n : 1;
        uz = n > 1e-4 ? uz / n : 0;
        double ax = ux, az = uz, vx = d[1] * az, vy = d[2] * ax - d[0] * az, vz = -d[1] * ax, ex = b[0] + d[0] * length, ey = b[1] + d[1] * length, ez = b[2] + d[2] * length, six = Math.cos(Math.PI / 6);
        int lx = Math.max(x0, (int) Math.floor(Math.min(b[0], ex) - r - 1)), hx = Math.min(x0 + 15, (int) Math.ceil(Math.max(b[0], ex) + r + 1));
        int lz = Math.max(z0, (int) Math.floor(Math.min(b[2], ez) - r - 1)), hz = Math.min(z0 + 15, (int) Math.ceil(Math.max(b[2], ez) + r + 1));
        for (int x = lx; x <= hx; x++) {
            for (int z = lz; z <= hz; z++) {
                for (int y = (int) Math.floor(Math.min(b[1], ey) - r - 1); y <= (int) Math.ceil(Math.max(b[1], ey) + r + 1); y++) {
                    double px = x + .5 - b[0], py = y + .5 - b[1], pz = z + .5 - b[2], al = px * d[0] + py * d[1] + pz * d[2];
                    if (al < 0 || al > length) {
                        continue;
                    }
                    double cx = px - d[0] * al, cy = py - d[1] * al, cz = pz - d[2] * al, e = Math.sqrt(cx * cx + cy * cy + cz * cz);
                    if (e > r * 1.01) {
                        continue;
                    }
                    double t = al / length, th = Math.atan2(cx * vx + cy * vy + cz * vz, cx * ax + cz * az) + spin, side = th - Math.floor(th / (Math.PI / 3)) * (Math.PI / 3) - Math.PI / 6;
                    double wide = r * (t < .65 ? 1 - .25 * t : (1 - t) / .35 * .84) * six / Math.cos(side);
                    if (e >= wide) {
                        continue;
                    }
                    BlockState there = get(x, y, z);
                    if (open(there) || there == SNOW || y + .5 < b[1] + 2.5) {
                        put(x, y, z, t > .84 ? ICE : e < wide * .55 ? BLUE : PACKED);
                    }
                }
            }
        }
    }

    // A crystal of the north: a tall shard with others leaning round it.
    void crystal(int x, int z, int y, int n, double tall, double thick, double turn) {
        if (!near(x, z, tall * .75 + thick + 3)) {
            return;
        }
        for (int i = 0; i < n; i++) {
            double p = h32(x + i * 7L, z, 3130), q = h32(x + i * 7L, z, 3131), r = h32(x + i * 7L, z, 3132), s = h32(x + i * 7L, z, 3133);
            double t = i == 0 ? p * .2 : .3 + p * .55, a = i == 0 ? turn : turn + i * 6.283 / (n - 1) + (q - .5) * .8, c = i == 0 ? tall : tall * (.40 + .32 * r), w = i == 0 ? thick : thick * (.42 + .28 * s);
            double o = i == 0 ? 0 : thick * (.35 + .5 * r);
            shard(p(x + .5 + Math.cos(a) * o, y - 2, z + .5 + Math.sin(a) * o), p(Math.cos(a) * Math.sin(t), Math.cos(t), Math.sin(a) * Math.sin(t)), c + 2, w, s * 3.14);
        }
    }

    // Snow over the hard things within s of a spot.
    void snowCap(int x, int y, int z, double s, int least) {
        cover(x, z, s * 1.3, y + 1 + least, (int) Math.ceil(y + s + 4), b -> b.is(Blocks.STONE) || b.is(Blocks.ANDESITE) || b.is(Blocks.TUFF) || b.is(Blocks.SPRUCE_LOG) && b.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y,
                SNOW, .12);
    }

    // ---- the striped pillars of the Picos do Dragão (dragao.py, pilar). kind: 0 spire, 1 table, 2 mushroom, 3 broken.

    void pillar(int x, int z, int y0, int tall, double r, double a, double b, int kind) {
        double lean = kind == 0 || kind == 3 ? 1 : 0, lx = (a - .5) * .10 * lean, lz = (b - .5) * .10 * lean, q = r * 1.9 + Math.max(Math.abs(lx), Math.abs(lz)) * tall + 2;
        double thin = kind == 0 ? .46 : kind == 1 ? .16 : kind == 2 ? .42 : .30, hat = kind == 0 ? a < .6 ? 0 : .35 : kind == 1 ? .16 : kind == 2 ? .95 : 0;
        if (!near(x, z, kind == 3 ? r * 4 + 9 : q + 6)) {
            return;
        }
        int f0 = 1 + (int) (a * 3), f1 = 3 + (int) (b * 3), f2 = 6 + (int) (a * 17) % 4, shift = (int) (a * 5) * 3;
        double m0 = .10 + .06 * b, m1 = .06 + .04 * a;
        Shape body = (X, Y, Z) -> {
            double u = Math.max(0, Math.min(1, (Y - y0) / tall)), dx = X - x - .5 - lx * (Y - y0), dz = Z - z - .5 - lz * (Y - y0), d = Math.hypot(dx, dz), foot = Math.max(0, Math.min(1, 1 - (Y - y0) / 5));
            double w = r * (1 - thin * Math.sin(u * 1.57) + .30 * foot * foot + hat * smooth(.74, .92, u));
            if (d > w * 1.35) {
                return false;
            }
            double an = Math.atan2(dz, dx);
            if (d >= w * (1 + m0 * Math.sin(an * f0 + a * 6.28 + Y * .03 * f0) + m1 * Math.sin(an * f1 + b * 6.28 + Y * .03 * f1) + .035 * Math.sin(an * f2 + a * 40 + Y * .03 * f2) + .025 * Math.sin(Y * 1.4))) {
                return false;
            }
            return kind != 3 || Y < y0 + tall * (.80 + .20 * Math.sin(an * 2 + a * 6)) + 2 * Math.sin(X * .9 + Z * 1.3);
        };
        int[] bend = {Integer.MAX_VALUE, 0, 0};
        fill(x - q, y0 - 6, z - q, x + q + 1, y0 + tall, z + q + 1, body, (X, Y, Z) -> {
            if (kind != 3 && Y > y0 + tall - 1) {
                return Y > y0 + tall ? GRASS : DIRT;
            }
            if (bend[0] != (int) X || bend[1] != (int) Z) {
                bend[0] = (int) X;
                bend[1] = (int) Z;
                bend[2] = (int) Math.rint(wave(X, Z, 26, 2, 951) * 2.2);
            }
            return SoulsGround.STRIPES[Math.floorMod(Math.floorDiv((int) Math.floor(Y) + bend[2] + shift, 2), SoulsGround.STRIPES.length)];
        }, Where.ANY);
        if (kind == 3) {
            // its head lies beside it, in pieces
            double t = a * 6.28, e = r * 1.5 + 5;
            for (int i = 0; i < 3; i++) {
                double cx = x + Math.cos(t) * (e + i * r * .9), cz = z + Math.sin(t) * (e + i * r * .9);
                rock(cx, emRound(cx, cz), cz, r * (.62 - .14 * i), SANDY, .9);
            }
            return;
        }
        int hx = (int) (x + lx * tall), hz = (int) (z + lz * tall), top = y0 + tall;
        cloudTree(hx, hz, 4 + (int) (b * 5), 2.4 + Math.min(r * (1 - thin + hat), 7) * .34, top);
        double k = r * (1 - thin + hat) * .62;
        if (k > 3.6) {
            cloudTree((int) Math.rint(hx + Math.cos(a * 9) * k), (int) Math.rint(hz + Math.sin(a * 9) * k), 4, 2.4, top);
            bush(hx - k * Math.cos(a * 9), top, hz - k * Math.sin(a * 9), a, b, LEAF);
        }
    }

    // ---- under the water

    private static final BlockState[] CORAL = SoulsGround.all("tube_coral_block brain_coral_block bubble_coral_block fire_coral_block horn_coral_block");

    // A head of coral: a mound, branches, a table; never out of the water.
    void reef(int x, int z, double a, double b, int y) {
        double s = 1.8 + 2.2 * b;
        if (!near(x, z, s + 4)) {
            return;
        }
        BlockState one = CORAL[(int) (a * 5) % 5], two = CORAL[(int) (b * 5 + a * 11) % 5];
        wet(x - s - 1, y, z - s - 1, x + s + 1, y + s + 1, z + s + 1, (X, Y, Z) -> (X - x) * (X - x) + (Y - y) * 1.3 * ((Y - y) * 1.3) + (Z - z) * (Z - z) < s * s * (1 + .3 * Math.sin(X * 1.9 + Z * 1.3)), one);
        for (int k = 0; k < 4; k++) {
            double t = a * 6 + k * 1.6, u = x + Math.cos(t) * (s + 1.4), w = z + Math.sin(t) * (s + 1.4);
            int h = 2 + (k * 3 + (int) (b * 9)) % 4;
            wet(u - 1, y - 1, w - 1, u + 1, y + h, w + 1, (X, Y, Z) -> Math.hypot(X - u, Z - w) < .8 && Y < y + h, two);
            wet(u - 2, y + h - 1, w - 2, u + 2, y + h, w + 2, (X, Y, Z) -> Math.hypot(X - u, Z - w) < 1.6 && Y > y + h - 1.5, two);
        }
    }

    private void wet(double lx, double ly, double lz, double hx, double hy, double hz, Shape shape, BlockState state) {
        fill(lx, ly, lz, hx, Math.min(hy, -2), hz, (X, Y, Z) -> shape.in(X, Y, Z) && get((int) Math.floor(X), (int) Math.floor(Y), (int) Math.floor(Z)).is(Blocks.WATER), of(state), Where.ANY);
    }

    void air(int x, int y, int z) {
        put(x, y, z, AIR);
    }
}
