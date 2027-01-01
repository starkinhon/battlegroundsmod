// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.starkinhon.battlegroundsmod.ModBlocks;
import com.starkinhon.battlegroundsmod.challenge.Universes;

// Namek (Stark, 2026-11-10; the land, the places and the sky made again on 2026-12-31 from the preview he approved): a planet of its
// own, a dimension of the Dragon Ball universe. The land is NamekTerrain's, the sky client/fx/ArenaSky's. Freeza's ship has landed
// here, a Capsule Corp ship too, a Namekian village, Guru's house on its needle of rock (tools/mundo/exporta.py). The way there is the
// pad by Capsule Corp on the Earth (WorldSites: Bulma's ship went to Namek); the pad here takes you back to the one you came from.
public final class NamekWorld {
    public static final String MAP = "namek";
    public static final ResourceKey<Level> LEVEL = Universes.key(MAP);
    // The places of the land as it is now. A world from before keeps the ones it has built (MapPlaces.old): the same id without this.
    static final String NOW = "@2";
    static final String OLD_PAD = "chegada";
    public static final String PAD_PLACE = OLD_PAD + NOW;
    private static final int PAD_Y = NamekGenerator.groundOf(NamekTerrain.ARRIVAL), OLD_PAD_Y = 80;

    private NamekWorld() {
    }

    // Where a pad to Namek lands you: beside Namek's pad, never on it.
    public static BlockPos besidePad() {
        return new BlockPos(0, PAD_Y, 3);
    }

    // The same on a Namek from before 2026-12-31, whose pad stands on the old land.
    static BlockPos besideOldPad() {
        return new BlockPos(0, OLD_PAD_Y, 3);
    }

    // The old drawn Dragon Ball map had its own pad to Namek; the way back now goes to the Earth pad you came from.
    public static void linkBack(BlockPos besideEarthPad) {
    }

    public static void register() {
        BlockPos p = new BlockPos(0, PAD_Y, 0);
        MapPlaces.add(MAP, new MapPlaces.Place(PAD_PLACE, p.getX(), p.getZ(), m -> {
            Build b = new Build(p.getX(), p.getY(), p.getZ(), 1);
            b.clearUp(7.5, 1, 12);
            b.foundation(7, 50, ModBlocks.NAMEK_ROCK.get().defaultBlockState(), ModBlocks.NAMEK_ROCK.get().defaultBlockState());
            b.disc(0, 0, 0, 7, ModBlocks.NAMEK_GRASS.get().defaultBlockState());
            b.disc(0, 0, 0, 2.6, s(Blocks.SMOOTH_STONE));
            b.disc(0, 0, 0, 1.6, s(Blocks.LIGHT_BLUE_CONCRETE));
            b.set(0, 0, 0, Blocks.SEA_LANTERN);
            for (int[] c : new int[][] {{2, 2}, {-2, 2}, {2, -2}, {-2, -2}}) {
                b.set(c[0], 1, c[1], Blocks.END_ROD);
            }
            return b;
        }, null));
        MapPlaces.add(MAP, new MapPlaces.Pad("voltar_terra", PAD_PLACE, p, null, null, "message.soulsbattlegrounds.pad_terra",
                MapPlaces.EARTH));
        MapPlaces.add(MAP, new MapPlaces.Pad("voltar_terra_antiga", OLD_PAD, new BlockPos(0, OLD_PAD_Y, 0), null, null,
                "message.soulsbattlegrounds.pad_terra", MapPlaces.EARTH));
        structure("nave_freeza", NamekTerrain.SHIP, 0, 40, "dragonball/namek_ship", 0);
        structure("nave_capsula", NamekTerrain.CAPSULE, 0, 17, "dragonball/namek_goku_ship", 0);
        structure("vila", NamekTerrain.VILLAGE, 0, 44, "dragonball/namek_vila", 54);
        structure("guru", NamekTerrain.GURU, NamekTerrain.NEEDLE - 1, 14, "dragonball/namek_guru", 17);
    }

    // A building where the land was made level for it. Where the land is an old one, from before (its chunks were already there but
    // not the building), its own ground is poured under it and what stands in the way is cut.
    private static void structure(String id, NamekTerrain.Flat flat, int above, double radius, String file, int made) {
        int ground = NamekGenerator.groundOf(flat) + above;
        MapPlaces.add(MAP, new MapPlaces.Place(id + NOW, flat.x(), flat.z(), map -> {
            Build b = new Build(flat.x(), ground + 1, flat.z(), id.hashCode());
            if (made != 0 && newLand(flat)) {
                // it came with the land (Lugar): only what it is made of, for its chests and for who mends it
                Lugar.NAMEK.copy(b, flat.x(), flat.level() + above + 1, flat.z(), made, 1, 30);
                return b;
            }
            if (oldLand(flat, ground)) {
                b.clearUp(radius, 0, 40);
                b.skirt(radius, 60, 0, ModBlocks.NAMEK_ROCK.get().defaultBlockState(), ModBlocks.NAMEK_ROCK.get().defaultBlockState());
            }
            return b.template(file, 0, 0, 0);
        }, null));
    }

    // Whether the land there was made with the village and the elder's house already on it. Made again for the loot and the repairs, the answer
    // must be the same as the first time: the chunk itself remembers.
    private static boolean newLand(NamekTerrain.Flat flat) {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        var level = server == null ? null : server.getLevel(LEVEL);
        return level != null && Lugar.here(level, flat.x(), flat.z());
    }

    private static boolean oldLand(NamekTerrain.Flat flat, int ground) {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        var level = server == null ? null : server.getLevel(LEVEL);
        return level != null && level.getBlockState(new BlockPos(flat.x(), ground, flat.z())).getBlock() != ModBlocks.NAMEK_GRASS.get()
                && level.getBlockState(new BlockPos(flat.x() + flat.radius() - 1, NamekGenerator.groundOf(flat), flat.z())).getBlock() != ModBlocks.NAMEK_GRASS.get();
    }

    private static BlockState s(net.minecraft.world.level.block.Block block) {
        return block.defaultBlockState();
    }
}
