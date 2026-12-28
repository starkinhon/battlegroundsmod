// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// Whether the mod's skills (players and bosses) may break or change blocks: craters, explosions, fire, the black
// hole pulling blocks, cuts through terrain. Both rules must be on:
// - vanilla /gamerule mobGriefing
// - /gamerule soulsBlockDestruction (default true), to turn off only this mod's block damage and keep mobGriefing
//   for creepers and endermen.
// When off, the visual effects, sounds and damage stay the same; only the blocks are left alone.
public final class BlockRules {
    public static final GameRules.Key<GameRules.BooleanValue> SOULS_BLOCK_DESTRUCTION =
            GameRules.register("soulsBlockDestruction", GameRules.Category.MISC, GameRules.BooleanValue.create(true));

    private BlockRules() {
    }

    // Loads the class so the rule is registered at startup.
    public static void init() {
    }

    public static boolean canBreak(Level level) {
        // the arenas of a Dungeon run never lose a block (challenge/Dungeon.protectsBlocks). The challenge mode's arenas
        // do break, by the gamerules like anywhere: they grow back afterwards (Stark 2026-11-23)
        if (com.starkinhon.battlegroundsmod.challenge.Dungeon.protectsBlocks(level)) {
            return false;
        }
        // nor the arenas of an introduction (intro/Intro.protectsBlocks)
        if (com.starkinhon.battlegroundsmod.intro.Intro.protectsBlocks(level)) {
            return false;
        }
        // nor the arena of an X1 with the destruction off (challenge/X1, the choice on the arena screen)
        if (com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.x1Whole(level)) {
            return false;
        }
        // nor the Sala do Tempo (Stark 2026-11-20: the training there broke the room; StructureRegen stays as a backup)
        if (level.dimension() == com.starkinhon.battlegroundsmod.world.TimeChamber.LEVEL) {
            return false;
        }
        return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && level.getGameRules().getBoolean(SOULS_BLOCK_DESTRUCTION);
    }

    // Water and lava go with the blocks the skills break, as if disintegrated (Stark 2026-11-29: "fazer com que liquidos
    // tipo agua e lava tmb sejam destrutiveis"). false = left standing again, as before.
    public static final boolean LIQUIDS_GO = true;

    // Water or lava where a skill breaks blocks, and what holds water (kelp, seagrass, a waterlogged slab: the skills skip
    // whatever has a liquid in it, so those stayed hanging in the hole): taken out quietly (no flowing in right away),
    // true. False: no liquid in it, or it may not be broken; nothing done.
    public static boolean dissolve(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, BlockState state) {
        if (!LIQUIDS_GO || state.getFluidState().isEmpty() || keeps(state) || state.getDestroySpeed(level, pos) < 0) {
            return false;
        }
        air(level, pos);
        return true;
    }

    // Takes a block out with no neighbour updates (thousands a tick stay light); what stood on it goes at the end of the
    // tick (Loose). Every skill that digs quietly goes through here, or notes the block in Loose itself.
    public static boolean air(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos) {
        boolean changed = level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
        if (changed) {
            Loose.note(level, pos);
        }
        return changed;
    }

    // A block the skills and the mobs leave standing because it holds a block entity (a chest, a sign, a spawner: its
    // contents would be lost). The mod's own scenery with a block entity breaks like any other block (Stark 2026-11-19:
    // in Shibuya the base of the buildings stayed whole "como se fosse indestrutível": the big screens (Telão, up to
    // 22 x 12 on the base's front) and the power lines were skipped by every technique).
    public static boolean keeps(BlockState state) {
        return state.hasBlockEntity() && !(state.getBlock() instanceof com.starkinhon.battlegroundsmod.TelaoBlock)
                && !(state.getBlock() instanceof com.starkinhon.battlegroundsmod.PowerLineBlock);
    }
}
