// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.namek;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.world.Loaded;
import com.starkinhon.battlegroundsmod.world.NamekWorld;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongArrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;

// The ground of the incursion: the first block that was in each place the fight changed (mixin/LevelMixin), kept in the world's save, so
// it is put back even when the game closes in the middle of the fight.
public final class Reparo {
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
    private static final long TEMPO = 5_000_000L;
    private static final int MAX = 400_000;

    private record Velho(BlockState state, CompoundTag tag) {
    }

    static boolean gravando;
    private static boolean pondo;
    private static long[] fila;
    private static int vez;
    private static boolean sobrou;

    private Reparo() {
    }

    // Before any block of a level changes.
    public static void antes(Level level, BlockPos pos, BlockState novo) {
        if (!gravando || pondo || level.isClientSide() || level.dimension() != NamekWorld.LEVEL || !dentro(pos) || !(level instanceof ServerLevel server)
                || !server.getServer().isSameThread()) {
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

    public static boolean dentro(BlockPos p) {
        return p.getX() >= Ponto.X0 && p.getX() <= Ponto.X1 && p.getZ() >= Ponto.Z0 && p.getZ() <= Ponto.Z1;
    }

    static boolean pendente(ServerLevel level) {
        return !dados(level).velhos.isEmpty();
    }

    // Puts back as much as this tick allows; true when a pass is over (what is in chunks that are not there waits for the next one).
    static boolean passo(ServerLevel level) {
        Dados d = dados(level);
        if (fila == null) {
            fila = d.velhos.keySet().toLongArray();
            // chunk by chunk, from the bottom up
            LongArrays.quickSort(fila, (a, b) -> {
                int c = Long.compare(net.minecraft.world.level.ChunkPos.asLong(BlockPos.getX(a) >> 4, BlockPos.getZ(a) >> 4),
                        net.minecraft.world.level.ChunkPos.asLong(BlockPos.getX(b) >> 4, BlockPos.getZ(b) >> 4));
                return c != 0 ? c : Integer.compare(BlockPos.getY(a), BlockPos.getY(b));
            });
            vez = 0;
            sobrou = false;
        }
        long t0 = System.nanoTime();
        pondo = true;
        try {
            for (int n = 0; vez < fila.length; n++) {
                if ((n & 63) == 63 && System.nanoTime() - t0 > TEMPO) {
                    return false;
                }
                BlockPos pos = BlockPos.of(fila[vez++]);
                if (!Loaded.at(level, pos)) {
                    sobrou = true;
                    continue;
                }
                Velho v = d.velhos.remove(pos.asLong());
                if (v == null) {
                    continue;
                }
                level.setBlock(pos, v.state, FLAGS);
                if (v.tag != null) {
                    BlockEntity be = level.getBlockEntity(pos);
                    if (be != null) {
                        be.loadWithComponents(v.tag, level.registryAccess());
                        be.setChanged();
                    }
                }
            }
        } finally {
            pondo = false;
            d.setDirty();
        }
        fila = null;
        if (!sobrou) {
            BoundingBox caixa = new BoundingBox(Ponto.X0, level.getMinBuildHeight(), Ponto.Z0, Ponto.X1, level.getMaxBuildHeight() - 1, Ponto.Z1);
            level.getFluidTicks().clearArea(caixa);
            level.getBlockTicks().clearArea(caixa);
            BattlegroundsMod.LOGGER.info("Incursão em Namek: o chão voltou");
        }
        return true;
    }

    // The ground the way out of Pain happens on, before the last fight: round him and between the group and Freeza, so that nobody
    // goes up from, or starts at, the bottom of a hole.
    static void arruma(ServerLevel level, long tempo) {
        Dados d = dados(level);
        java.util.Set<BlockPos> pedras = new java.util.HashSet<>(Ponto.pedras());
        long t0 = System.nanoTime();
        LongArrayList perto = new LongArrayList();
        for (long k : d.velhos.keySet()) {
            double x = BlockPos.getX(k) + .5, z = BlockPos.getZ(k) + .5, dx = Ponto.VX - Ponto.HX, dz = Ponto.VZ - Ponto.HZ;
            double u = Math.max(0, Math.min(1, ((x - Ponto.HX) * dx + (z - Ponto.HZ) * dz) / (dx * dx + dz * dz)));
            if ((Math.hypot(x - Ponto.HX - dx * u, z - Ponto.HZ - dz * u) < 9 || Math.hypot(x - Ponto.PX, z - Ponto.PZ) < 11) && !pedras.contains(BlockPos.of(k))) {
                perto.add(k);
            }
        }
        // from the bottom up
        perto.sort((a, b) -> Integer.compare(BlockPos.getY(a), BlockPos.getY(b)));
        pondo = true;
        try {
            for (int i = 0; i < perto.size() && System.nanoTime() - t0 < tempo; i++) {
                BlockPos pos = BlockPos.of(perto.getLong(i));
                Velho v = d.velhos.get(pos.asLong());
                if (v.tag == null && Loaded.at(level, pos)) {
                    level.setBlock(pos, v.state, FLAGS);
                    d.velhos.remove(pos.asLong());
                }
            }
        } finally {
            pondo = false;
            d.setDirty();
        }
    }

    // ---------------------------------------------------------------- the tower that stays

    static boolean torre(ServerLevel level) {
        return !dados(level).torre.isEmpty();
    }

    static void poeTorre(ServerLevel level, boolean fica) {
        Dados d = dados(level);
        BlockPos base = Torre.base();
        pondo = fica;                               // for the fight only: recorded like any other block
        try {
            for (Torre.Bloco b : Torre.blocos()) {
                BlockPos p = base.offset(b.pos());
                if (fica) {
                    d.torre.putIfAbsent(p.asLong(), new Velho(level.getBlockState(p), null));
                }
                level.setBlock(p, b.state(), FLAGS);
            }
        } finally {
            pondo = false;
        }
        d.setDirty();
    }

    static void tiraTorre(ServerLevel level) {
        Dados d = dados(level);
        pondo = true;
        try {
            for (var e : d.torre.long2ObjectEntrySet()) {
                level.setBlock(BlockPos.of(e.getLongKey()), e.getValue().state, FLAGS);
            }
        } finally {
            pondo = false;
        }
        d.torre.clear();
        d.setDirty();
    }

    static void zera() {
        gravando = false;
        pondo = false;
        fila = null;
    }

    private static Dados dados(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Dados::new, Dados::load, null), "soulsbattlegrounds_incursao");
    }

    public static final class Dados extends SavedData {
        final Long2ObjectOpenHashMap<Velho> velhos = new Long2ObjectOpenHashMap<>();
        final Long2ObjectOpenHashMap<Velho> torre = new Long2ObjectOpenHashMap<>();

        static Dados load(CompoundTag tag, HolderLookup.Provider registries) {
            Dados d = new Dados();
            le(tag.getCompound("chao"), d.velhos, registries);
            le(tag.getCompound("torre"), d.torre, registries);
            return d;
        }

        private static void le(CompoundTag t, Long2ObjectOpenHashMap<Velho> em, HolderLookup.Provider registries) {
            ListTag nomes = t.getList("estados", Tag.TAG_COMPOUND);
            BlockState[] estados = new BlockState[nomes.size()];
            for (int i = 0; i < estados.length; i++) {
                estados[i] = NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), nomes.getCompound(i));
            }
            long[] onde = t.getLongArray("onde");
            int[] qual = t.getIntArray("qual");
            CompoundTag caixas = t.getCompound("caixas");
            for (int i = 0; i < onde.length && i < qual.length; i++) {
                String k = Long.toString(onde[i]);
                em.put(onde[i], new Velho(estados[qual[i]], caixas.contains(k) ? caixas.getCompound(k) : null));
            }
        }

        private static CompoundTag escreve(Long2ObjectOpenHashMap<Velho> de) {
            java.util.Map<BlockState, Integer> indice = new java.util.HashMap<>();
            ListTag nomes = new ListTag();
            long[] onde = new long[de.size()];
            int[] qual = new int[de.size()];
            CompoundTag caixas = new CompoundTag();
            int i = 0;
            for (var e : de.long2ObjectEntrySet()) {
                onde[i] = e.getLongKey();
                qual[i++] = indice.computeIfAbsent(e.getValue().state, s -> {
                    nomes.add(NbtUtils.writeBlockState(s));
                    return nomes.size() - 1;
                });
                if (e.getValue().tag != null) {
                    caixas.put(Long.toString(e.getLongKey()), e.getValue().tag.copy());
                }
            }
            CompoundTag t = new CompoundTag();
            t.put("estados", nomes);
            t.putLongArray("onde", onde);
            t.putIntArray("qual", qual);
            t.put("caixas", caixas);
            return t;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.put("chao", escreve(velhos));
            tag.put("torre", escreve(torre));
            return tag;
        }
    }
}
