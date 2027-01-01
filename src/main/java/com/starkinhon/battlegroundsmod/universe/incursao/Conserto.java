// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.world.Loaded;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;

// The ground of the story's incursions (universe/namek/Reparo does it for Namek): the first block that was in each place the fight changed
// (mixin/LevelMixin), kept in the world's save, so it comes back even when the game closes in the middle of the fight.
public final class Conserto {
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
    private static final long TEMPO = 5_000_000L;
    private static final int MAX = 400_000;

    private record Velho(BlockState state, CompoundTag tag) {
    }

    private static boolean pondo;

    private Conserto() {
    }

    // Before any block of a level changes.
    public static void antes(Level level, BlockPos pos, BlockState novo) {
        if (pondo || level.isClientSide() || Incursoes.vazia() || !(level instanceof ServerLevel server) || !server.getServer().isSameThread()
                || !Incursoes.anota(server, pos)) {
            return;
        }
        Dados d = dados(server);
        long key = pos.asLong();
        if (d.velhos.containsKey(key) || d.velhos.size() >= MAX) {
            return;
        }
        BlockState old = level.getBlockState(pos);
        if (old == novo) {
            return;
        }
        BlockEntity be = old.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        if (be != null && novo.is(old.getBlock())) {
            return;                                 // a barrel opening is no change
        }
        d.velhos.put(key, new Velho(old, be == null ? null : be.saveWithFullMetadata(level.registryAccess())));
        d.setDirty();
        if (be instanceof RandomizableContainerBlockEntity caixa) {
            caixa.setLootTable(null);               // it comes back with what it had: nothing falls out now
        }
        if (be instanceof Container caixa) {
            caixa.clearContent();
        }
    }

    static boolean pendente(ServerLevel level) {
        return !dados(level).velhos.isEmpty();
    }

    // Some of the last fight's ground around here is still to be put back: another one waits for it.
    static boolean falta(ServerLevel level, BlockPos o, int r) {
        for (long k : dados(level).velhos.keySet()) {
            if (Math.abs(BlockPos.getX(k) - o.getX()) <= r && Math.abs(BlockPos.getZ(k) - o.getZ()) <= r && Loaded.at(level, BlockPos.of(k))) {
                return true;
            }
        }
        return false;
    }

    // Puts back as much as this tick allows, leaving alone what a fight is using now (what is in chunks that are not there waits too).
    // True when a pass is over.
    static boolean passo(ServerLevel level) {
        Dados d = dados(level);
        if (d.fila == null) {
            d.fila = d.velhos.keySet().toLongArray();
            // chunk by chunk, from the bottom up
            LongArrays.quickSort(d.fila, (a, b) -> {
                int c = Long.compare(ChunkPos.asLong(BlockPos.getX(a) >> 4, BlockPos.getZ(a) >> 4), ChunkPos.asLong(BlockPos.getX(b) >> 4, BlockPos.getZ(b) >> 4));
                return c != 0 ? c : Integer.compare(BlockPos.getY(a), BlockPos.getY(b));
            });
            d.vez = d.voltou = 0;
        }
        long t0 = System.nanoTime();
        pondo = true;
        try {
            for (int n = 0; d.vez < d.fila.length; n++) {
                if ((n & 63) == 63 && System.nanoTime() - t0 > TEMPO) {
                    return false;
                }
                BlockPos pos = BlockPos.of(d.fila[d.vez++]);
                if (!Loaded.at(level, pos) || Incursoes.gravando(level, pos)) {
                    continue;
                }
                Velho v = d.velhos.remove(pos.asLong());
                if (v == null) {
                    continue;
                }
                d.voltou++;
                level.setBlock(pos, v.state, FLAGS);
                level.getFluidTicks().clearArea(new BoundingBox(pos));
                if (v.tag != null) {
                    BlockEntity be = level.getBlockEntity(pos);
                    if (be != null) {
                        be.loadWithComponents(v.tag, level.registryAccess());
                        be.setChanged();
                    }
                }
            }
        } finally {
            livra(level);
            pondo = false;
            d.setDirty();
        }
        d.fila = null;
        if (d.voltou > 0) {
            BattlegroundsMod.LOGGER.info("Incursão: {} blocos voltaram em {}, faltam {}", d.voltou, level.dimension().location(), d.velhos.size());
        }
        return true;
    }

    // Nobody stays inside the ground that came back: up to where there is room.
    public static void livra(ServerLevel level) {
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || !p.isAlive() || level.noBlockCollision(p, p.getBoundingBox().deflate(.05))) {
                continue;
            }
            for (int i = 1; i < 90; i++) {
                double y = Math.floor(p.getY()) + i;
                if (level.noBlockCollision(p, p.getBoundingBox().move(0, y - p.getY(), 0).deflate(.05))) {
                    p.teleportTo(p.getX(), y, p.getZ());
                    p.fallDistance = 0;
                    break;
                }
            }
        }
    }

    // To test: the first time keeps what stands around there, the second counts what is not as it was. In the log.
    private static BlockState[] foto;
    private static BlockPos canto;

    static int confere(ServerLevel level, BlockPos meio) {
        int lado = 150, alto = 110, faltam = 0;
        boolean nova = foto == null;
        if (nova) {
            foto = new BlockState[lado * lado * alto];
            canto = meio.offset(-lado / 2, -45, -lado / 2);
        }
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int i = 0;
        for (int x = 0; x < lado; x++) {
            for (int z = 0; z < lado; z++) {
                for (int y = 0; y < alto; y++, i++) {
                    BlockState b = level.getBlockState(p.setWithOffset(canto, x, y, z));
                    if (nova) {
                        foto[i] = b;
                    } else if (foto[i].getBlock() != b.getBlock() && faltam++ < 12) {
                        BattlegroundsMod.LOGGER.info("Conserto: em {} era {} e agora é {}", p.toShortString(), foto[i], b);
                    }
                }
            }
        }
        BattlegroundsMod.LOGGER.info("Conserto: {}", nova ? "retrato guardado" : faltam + " blocos diferentes");
        if (!nova) {
            foto = null;
        }
        return faltam;
    }

    // ---------------------------------------------------------------- saved

    private static Dados dados(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Dados::new, Dados::le), "soulsbattlegrounds_incursoes");
    }

    private static final class Dados extends SavedData {
        final Long2ObjectOpenHashMap<Velho> velhos = new Long2ObjectOpenHashMap<>();
        long[] fila;
        int vez, voltou;

        static Dados le(CompoundTag tag, HolderLookup.Provider registries) {
            Dados d = new Dados();
            var blocos = registries.lookupOrThrow(Registries.BLOCK);
            ListTag tipos = tag.getList("tipos", Tag.TAG_COMPOUND);
            BlockState[] estados = new BlockState[tipos.size()];
            for (int i = 0; i < estados.length; i++) {
                estados[i] = NbtUtils.readBlockState(blocos, tipos.getCompound(i));
            }
            long[] onde = tag.getLongArray("onde");
            int[] qual = tag.getIntArray("qual");
            CompoundTag dentro = tag.getCompound("dentro");
            for (int i = 0; i < onde.length && i < qual.length; i++) {
                String k = Long.toString(onde[i]);
                d.velhos.put(onde[i], new Velho(estados[qual[i]], dentro.contains(k) ? dentro.getCompound(k) : null));
            }
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            java.util.Map<BlockState, Integer> indice = new java.util.LinkedHashMap<>();
            long[] onde = new long[velhos.size()];
            int[] qual = new int[onde.length];
            CompoundTag dentro = new CompoundTag();
            int i = 0;
            for (var e : velhos.long2ObjectEntrySet()) {
                onde[i] = e.getLongKey();
                qual[i++] = indice.computeIfAbsent(e.getValue().state, s -> indice.size());
                if (e.getValue().tag != null) {
                    dentro.put(Long.toString(e.getLongKey()), e.getValue().tag);
                }
            }
            ListTag tipos = new ListTag();
            indice.keySet().forEach(s -> tipos.add(NbtUtils.writeBlockState(s)));
            tag.put("tipos", tipos);
            tag.putLongArray("onde", onde);
            tag.putIntArray("qual", qual);
            tag.put("dentro", dentro);
            return tag;
        }
    }
}
