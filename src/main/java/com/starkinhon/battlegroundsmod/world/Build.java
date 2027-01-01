// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

// A list of blocks to place, written relative to a place's center (x, z) and its floor (y = first air above the
// ground). MapPlaces puts them in the world a few thousand per tick, in the order they were added (later ones win).
public final class Build {
    // column: clear from pos up through everything above it in that column (MapPlaces), so no hill is left floating.
    // fill: only where the world has air, water or plants (a skirt of ground under a place, never cutting the hills).
    // down: a foot poured from pos straight down through air, water and plants until the first solid block (at most
    // DOWN_DEPTH), so a piece meant to stand on the ground never hangs over a dip or a hole the build didn't know of.
    // turf: only over solid ground open to the sky (the grass of a slope cut in a hill).
    public record Put(BlockPos pos, BlockState state, boolean column, boolean fill, boolean down, boolean turf) {
        public Put(BlockPos pos, BlockState state, boolean column, boolean fill, boolean down) {
            this(pos, state, column, fill, down, false);
        }

        public Put(BlockPos pos, BlockState state) {
            this(pos, state, false, false, false);
        }

        public Put(BlockPos pos, BlockState state, boolean column, boolean fill) {
            this(pos, state, column, fill, false);
        }

        public Put(BlockPos pos, BlockState state, boolean column) {
            this(pos, state, column, false);
        }
    }

    public static final int DOWN_DEPTH = 48;

    public final int x, y, z;
    public final RandomSource random;
    final List<Put> puts = new ArrayList<>();
    // What making it found out about the place, to be kept in the world's data: run on the server's thread (a build can be made on another).
    Runnable found;

    void known() {
        if (found != null) {
            found.run();
            found = null;
        }
    }

    public Build(int x, int y, int z, long seed) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.random = RandomSource.create(seed);
    }

    public Build set(int dx, int dy, int dz, BlockState state) {
        puts.add(new Put(new BlockPos(x + dx, y + dy, z + dz), state));
        return this;
    }

    public Build set(int dx, int dy, int dz, net.minecraft.world.level.block.Block block) {
        return set(dx, dy, dz, block.defaultBlockState());
    }

    // Air where there is something, in a cylinder (clears trees and grass where a place is built).
    public Build clear(double radius, int y0, int y1) {
        int r = (int) Math.ceil(radius);
        for (int i = -r; i <= r; i++) {
            for (int k = -r; k <= r; k++) {
                if (i * i + k * k <= radius * radius) {
                    for (int j = y0; j <= y1; j++) {
                        set(i, j, k, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        return this;
    }

    // Like clear, but the top of the cylinder takes the rest of the column with it, up to the sky: on the normal
    // world's hills a clear up to y1 only left the ground above it hanging in the air (Stark 2026-11-11, WorldSites).
    public Build clearUp(double radius, int y0, int y1) {
        int r = (int) Math.ceil(radius);
        for (int i = -r; i <= r; i++) {
            for (int k = -r; k <= r; k++) {
                if (i * i + k * k <= radius * radius) {
                    for (int j = y0; j < y1; j++) {
                        set(i, j, k, Blocks.AIR.defaultBlockState());
                    }
                    puts.add(new Put(new BlockPos(x + i, y + y1, z + k), Blocks.AIR.defaultBlockState(), true));
                }
            }
        }
        return this;
    }

    // Ground under a building put on uneven land (the normal world, WorldSites): a top block at y -1 and fill below,
    // in a cylinder, so nothing hangs over a slope.
    // Ground poured under a place where the world has none (air or water), widening as it goes down so the place sits on
    // a mound that meets the terrain or the sea floor instead of a cut platform hanging over a slope or the sea (Stark's
    // 2026-11-12 print of the crashed ship on the coast). spread: blocks of radius gained per block down.
    public Build skirt(double radius, int depth, double spread, BlockState top, BlockState fill) {
        for (int j = 1; j <= depth; j++) {
            double r = radius + spread * (j - 1);
            int ri = (int) Math.ceil(r);
            for (int i = -ri; i <= ri; i++) {
                for (int k = -ri; k <= ri; k++) {
                    double d = Math.sqrt(i * i + k * k);
                    if (d <= r) {
                        // the top of the slope (its outer ring) is the top block, the rest the fill
                        BlockState state = d > r - spread - 1 ? top : fill;
                        puts.add(new Put(new BlockPos(x + i, y - j, z + k), state, false, true));
                    }
                }
            }
        }
        return this;
    }

    public Build foundation(double radius, int depth, BlockState top, BlockState fill) {
        int r = (int) Math.ceil(radius);
        for (int i = -r; i <= r; i++) {
            for (int k = -r; k <= r; k++) {
                if (i * i + k * k <= radius * radius) {
                    set(i, -1, k, top);
                    for (int j = 2; j <= depth; j++) {
                        set(i, -j, k, fill);
                    }
                }
            }
        }
        return this;
    }

    // Level ground for a yard: flat inside the rectangle, then the hills come down to it (or it goes down to the valley) in a grass
    // slope that starts almost level and steepens up to reach blocks out, instead of a round pit with walls.
    public Build yard(int x0, int z0, int x1, int z1, int reach, BlockState top, BlockState fill) {
        return plot((i, k) -> Math.hypot(Math.max(0, Math.max(x0 - i, i - x1)), Math.max(0, Math.max(z0 - k, k - z1))),
                x0 - reach, z0 - reach, x1 + reach, z1 + reach, reach, top, fill);
    }

    // The same around a round piece of ground.
    public Build round(double radius, int reach, BlockState top, BlockState fill) {
        int r = (int) Math.ceil(radius) + reach;
        return plot((i, k) -> Math.max(0, Math.hypot(i, k) - radius), -r, -r, r, r, reach, top, fill);
    }

    // The same around any shape: how far past its edge a column stands (0 on it), over the corners given.
    public Build plot(java.util.function.DoubleBinaryOperator past, int x0, int z0, int x1, int z1, int reach, BlockState top, BlockState fill) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int i = x0; i <= x1; i++) {
            for (int k = z0; k <= z1; k++) {
                double d = past.applyAsDouble(i, k);
                if (d > reach) {
                    continue;
                }
                // uneven, so the cut does not read as drawn with a ruler
                double away = d + LandNoise.wave(x + i, z + k, 14, 2, 17) * Math.min(6, d * .6);
                int off = d <= 2 ? 0 : (int) Math.max(0, Math.round(away * .2 + away * away * .02 - .6));
                puts.add(new Put(new BlockPos(x + i, y + off, z + k), air, true));
                if (d == 0) {
                    set(i, -1, k, top);
                    set(i, -2, k, fill);
                    puts.add(new Put(new BlockPos(x + i, y - 3, z + k), fill, false, false, true));
                    continue;
                }
                puts.add(new Put(new BlockPos(x + i, y + off - 1, z + k), top, false, false, false, true));
                puts.add(new Put(new BlockPos(x + i, y - 1 - off, z + k), top, false, true));
                puts.add(new Put(new BlockPos(x + i, y - 2 - off, z + k), fill, false, false, true));
            }
        }
        return this;
    }

    // Flat disc of one block at height dy.
    public Build disc(int cx, int dy, int cz, double radius, BlockState state) {
        int r = (int) Math.ceil(radius);
        for (int i = -r; i <= r; i++) {
            for (int k = -r; k <= r; k++) {
                if (i * i + k * k <= radius * radius) {
                    set(cx + i, dy, cz + k, state);
                }
            }
        }
        return this;
    }

    // Hollow ball (a ship, a planet's core is done by the caller).
    public Build ball(int cx, int cy, int cz, double radius, BlockState shell, BlockState band, BlockState window) {
        int r = (int) Math.ceil(radius);
        for (int i = -r; i <= r; i++) {
            for (int j = -r; j <= r; j++) {
                for (int k = -r; k <= r; k++) {
                    double d = Math.sqrt(i * i + j * j + k * k);
                    if (d <= radius && d > radius - 1.3) {
                        BlockState s = shell;
                        if (band != null && j == 0) {
                            s = band;
                        } else if (window != null && j == 1 && Math.floorMod(i + k, 3) == 0) {
                            s = window;
                        }
                        set(cx + i, cy + j, cz + k, s);
                    } else if (d <= radius - 1.3) {
                        set(cx + i, cy + j, cz + k, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        return this;
    }

    // A building drawn in a structure file (data/soulsbattlegrounds/structure/<path>.nbt, written by
    // tools/structures/*.py and editable in game with a structure block), its origin (0,0,0) put at (dx, dy, dz).
    // The file's "soulsbattlegrounds.origin" says where that origin is inside it (else its corner is the origin).
    public Build template(String path, int dx, int dy, int dz) {
        String file = "/data/soulsbattlegrounds/structure/" + path + ".nbt";
        try (InputStream in = Build.class.getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalStateException("Construção não encontrada: " + file);
            }
            CompoundTag tag = NbtIo.read(new java.io.DataInputStream(com.starkinhon.battlegroundsmod.pacote.Pacote.stream(in)), NbtAccounter.unlimitedHeap());
            HolderGetter<Block> blocks = BuiltInRegistries.BLOCK.asLookup();
            ListTag palette = tag.getList("palette", Tag.TAG_COMPOUND);
            BlockState[] states = new BlockState[palette.size()];
            for (int i = 0; i < states.length; i++) {
                states[i] = NbtUtils.readBlockState(blocks, palette.getCompound(i));
            }
            ListTag origin = tag.getCompound("soulsbattlegrounds").getList("origin", Tag.TAG_INT);
            int ox = origin.size() == 3 ? origin.getInt(0) : 0;
            int oy = origin.size() == 3 ? origin.getInt(1) : 0;
            int oz = origin.size() == 3 ? origin.getInt(2) : 0;
            ListTag list = tag.getList("blocks", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag block = list.getCompound(i);
                ListTag pos = block.getList("pos", Tag.TAG_INT);
                set(dx + pos.getInt(0) - ox, dy + pos.getInt(1) - oy, dz + pos.getInt(2) - oz, states[block.getInt("state")]);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Construção ilegível: " + file, e);
        }
        StructureLoot.extraChest(this, path, dx, dy, dz);
        return this;
    }
}
