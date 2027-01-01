// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.pacote.Pacote;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.state.BlockState;

// Freeza's ship as it stands in Namek (data/.../structure/dragonball/namek_ship.nbt), without its legs' ramp and its water, block by block for
// both sides: the cutscene flies it and the fight stands on it. From the middle of the disc; y from its lowest block.
public final class Nave {
    public static final int CX = 39, CZ = 39;
    private static Map<BlockPos, BlockState> pronta;
    private static List<Map.Entry<BlockPos, BlockState>> fila;

    private Nave() {
    }

    public static synchronized Map<BlockPos, BlockState> blocos() {
        if (pronta == null) {
            pronta = le();
        }
        return pronta;
    }

    // The same from the lowest block up.
    public static synchronized List<Map.Entry<BlockPos, BlockState>> lista() {
        if (fila == null) {
            fila = new ArrayList<>(blocos().entrySet());
            fila.sort(Comparator.comparingInt(e -> e.getKey().getY()));
        }
        return fila;
    }

    private static Map<BlockPos, BlockState> le() {
        try (InputStream f = Nave.class.getResourceAsStream("/data/" + BattlegroundsMod.MODID + "/structure/dragonball/namek_ship.nbt")) {
            CompoundTag t = NbtIo.read(new DataInputStream(Pacote.stream(f)), NbtAccounter.unlimitedHeap());
            ListTag p = t.getList("palette", Tag.TAG_COMPOUND), b = t.getList("blocks", Tag.TAG_COMPOUND);
            BlockState[] de = new BlockState[p.size()];
            for (int i = 0; i < de.length; i++) {
                de[i] = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), p.getCompound(i));
            }
            Map<BlockPos, BlockState> m = new LinkedHashMap<>();
            for (int i = 0; i < b.size(); i++) {
                CompoundTag c = b.getCompound(i);
                BlockState s = de[c.getInt("state")];
                ListTag at = c.getList("pos", Tag.TAG_INT);
                // the gangway down to the ground stays in Namek
                if (s.isAir() || !s.getFluidState().isEmpty() || s.hasBlockEntity() || at.getInt(2) > 77) {
                    continue;
                }
                m.put(new BlockPos(at.getInt(0) - CX, at.getInt(1), at.getInt(2) - CZ), s);
            }
            return m;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
