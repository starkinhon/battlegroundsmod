// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.Arrays;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Gilgamesh (Fate), the King of Heroes: a divine soul. Ported from the approved preview (forja/gilgamesh-kit, v16,
// https://claude.ai/artifact/H9rWnfrYcGsw7qCKZftduu): the game repeats its timeline (seconds x 20), its numbers and its look
// (client/fx/gg). The weapons are of golden neon (Stark 2026-12-23), 20 of them, never the same twice in a row.
//   Z Portao da Babilonia (Portao): tapped, three portals and three weapons; held, a wall of 38 portals behind him.
//   X Enkidu (Enkidu): seven portals round the target, chains that go slack, wind and pull tight; then the slam.
//   C Chuva do Rei (Chuva): 90 portals in the sky, the weapons fall from the edge in, and last a sword like a tower.
//   V Enuma Elish (Enuma), the ult: Ea, the whirl, the cut of 104 blocks, the crater at its end, the torn space.
//   B Vimana (Vimana): the ship of gold and emerald, flown by him; click shoots, B again throws the ship at the aim.
//   Shift+Z Espelho do Rei (Espelho), Shift+X Portao debaixo dos pes (Lanca), Shift+C Onda do Rei (Onda, works while being
//   beaten), Shift+V Sha Naqba Imuru (Visao).
public final class Gilgamesh {
    public static final String ID = "gilgamesh";
    public static final int COLOR = 0xFFB52E;
    static final float LIFE = 850f;

    private Gilgamesh() {
    }

    public static Power create() {
        return new Power(ID, COLOR, 1.25f, List.of(
                // Z: the tap and the hold have their own cooldowns (Portao sets them)
                new Ability(0, 0, free(Portao::use)),
                new Ability(340, 0, free(Enkidu::use)),
                new Ability(800, 0, free(Chuva::use)),
                new Ability(4000, 0, free(Enuma::use)),
                // B: the cooldown starts when the ship is gone
                new Ability(0, 0, Vimana::use)),
                Arrays.asList(new Ability(500, 0, free(Espelho::use)), new Ability(300, 0, free(Lanca::use)),
                        new Ability(360, 0, free(Onda::use)).asBeatenCounter(), new Ability(600, 0, free(Visao::use)), null));
    }

    // On the ship the only moves are the ship's.
    private static Ability.Action free(Ability.Action move) {
        return (caster, level) -> {
            if (caster.getVehicle() instanceof Vimana) {
                return no(caster, "na_nave");
            }
            return move.use(caster, level);
        };
    }

    public static void register() {
        Espelho.register();
        Visao.register();
        Vimana.registerEvents();
    }

    public static void resetStatics() {
        Portao.resetStatics();
        Espelho.resetStatics();
        Visao.resetStatics();
        Vimana.resetStatics();
    }

    static float frac(double share) {
        return (float) (LIFE * share);
    }

    static double rr(double a, double b) {
        return a + SubCommon.RANDOM.nextDouble() * (b - a);
    }

    // A move that can't go off says why (never fail in silence). Always false.
    static boolean no(LivingEntity caster, String key) {
        SubCommon.warn(caster, "gilgamesh." + key);
        return false;
    }

    static void cooldown(LivingEntity caster, int slot, int ticks) {
        if (caster.getData(ModAttachments.POWER).noCooldown) {
            return;
        }
        com.starkinhon.battlegroundsmod.power.SkillSwap.raiseCooldown(caster, ID, slot, ticks);
        if (caster instanceof net.minecraft.server.level.ServerPlayer player) {
            com.starkinhon.battlegroundsmod.power.PowerLogic.sync(player);
        }
    }

    static boolean is(Entity e) {
        return e instanceof LivingEntity l && l.hasData(ModAttachments.POWER) && ID.equals(l.getData(ModAttachments.POWER).power);
    }

    static Vec3 right(Vec3 f) {
        return new Vec3(-f.z, 0, f.x);
    }

    // A spot measured from him: f forward, s to the right, y up.
    static Vec3 w(Vec3 o, Vec3 fw, double f, double s, double y) {
        return new Vec3(o.x + fw.x * f - fw.z * s, o.y + y, o.z + fw.z * f + fw.x * s);
    }

    static void hitstop(LivingEntity e, int ticks) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(e,
                new com.starkinhon.battlegroundsmod.network.ModPayloads.Hitstop(e.getId(), ticks));
    }

    static void hitFx(ServerLevel level, Vec3 at, boolean big) {
        GgNet.flash(level, at, big ? 2.4 : 1.1, 0xFFF0C0, .22, big ? 1.1 : .4);
    }

    static boolean natural(BlockState s) {
        return s.is(net.minecraft.tags.BlockTags.DIRT) || s.is(net.minecraft.tags.BlockTags.SAND) || s.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
                || s.is(net.minecraft.tags.BlockTags.BASE_STONE_NETHER) || s.is(net.minecraft.tags.BlockTags.TERRACOTTA)
                || s.is(net.minecraft.world.level.block.Blocks.GRAVEL) || s.is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK)
                || s.is(net.minecraft.world.level.block.Blocks.CLAY) || s.is(net.minecraft.world.level.block.Blocks.SANDSTONE)
                || s.is(net.minecraft.world.level.block.Blocks.RED_SANDSTONE) || s.is(net.minecraft.world.level.block.Blocks.DIRT_PATH)
                || s.is(net.minecraft.world.level.block.Blocks.FARMLAND) || s.is(net.minecraft.world.level.block.Blocks.END_STONE)
                || s.is(net.minecraft.world.level.block.Blocks.BEDROCK) || !s.getFluidState().isEmpty();
    }

    static boolean breaks(ServerLevel level, BlockPos p, BlockState s) {
        return !BlockRules.keeps(s) && s.getDestroySpeed(level, p) >= 0;
    }

    // Takes a block out and, share of the times, throws it (v in blocks a second).
    static void throwBlock(ServerLevel level, BlockPos p, BlockState s, Vec3 v, double share) {
        BlockPos at = p.immutable();
        if (SubCommon.RANDOM.nextDouble() < share && BlocosVoando.tear(level, at, s, v.scale(.05))) {
            return;
        }
        Arsenal.clearBlock(level, at);
    }

    static void portalSound(ServerLevel level, Vec3 at, float volume) {
        SubCommon.sound(level, at, SoundEvents.AMETHYST_BLOCK_CHIME, volume, .6f + SubCommon.RANDOM.nextFloat() * .3f);
    }

    static void shotSound(ServerLevel level, Vec3 at) {
        SubCommon.sound(level, at, SoundEvents.TRIDENT_THROW.value(), 1.6f, .8f + SubCommon.RANDOM.nextFloat() * .5f);
    }
}
