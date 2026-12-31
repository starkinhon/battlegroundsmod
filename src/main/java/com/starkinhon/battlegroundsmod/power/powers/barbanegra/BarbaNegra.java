// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.barbanegra;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Barba Negra (One Piece, Marshall D. Teach), made for the villains' tournament video (Stark 2026-12-05) as an entity of a
// divine soul (boss/BarbaNegraEntity); a divine soul a player wears since Stark 2026-12-23.
// Ported from the approved preview (forja/barba-negra-kit, https://claude.ai/artifact/JST2CNPcFcW45GD38pJDHk, v4.1):
// the game repeats its timeline (seconds x 20), its numbers and its look (client/fx/BnFx). Two fruits:
// the Yami Yami (darkness: pulls, swallows, cancels powers by touch) and the Gura Gura (tremors: cracks the air).
//   Z Kurouzu (Kurouzu): a darkness beam out of the raised hand follows the aim and swallows ground and projectiles; whoever
//     it takes is pulled to his hand covered in darkness, without powers 3 s. Z again: the seismic punch (through a house).
//   X Kaishin (Kaishin): held, the tremor gathers in the fist in 3 levels; the punch cracks the air and a shock fan runs.
//   Shift+X (Kaishin.ground): a jump and a punch to the ground, a flat cracked plate, a crater and nine fissures.
//   C Black Hole (BlackHole): a smoky pool of 28 round him, the houses and foes sink, the world darkens; the blocks are kept.
//   Shift+C Kaikyo (Kaikyo): he grabs the air and pulls it aside: the ground of 46 round tilts, everything slides off.
//   B Liberacao (Liberacao): spits all the kept blocks in a fan, real hits that break houses.
//   V Terremoto das Trevas (Terremoto), the ult: a black hole high over his head, a dark punch and a light punch, a seismic dome
//     that cracks and bursts, an earth wave of 120 blocks, black fissures.
//   Passive: the body of darkness takes 15% more damage (manga) and has 35% chance to swallow half of an energy technique.
public final class BarbaNegra {
    public static final String ID = "barbanegra";
    public static final int COLOR = 0x1C1418;
    // Damages are on the mod's scale: a value of 85 is 10% of a life at the same tier (850 = a whole life). The preview's
    // notes say "N de dano": N% of a life.
    static final float LIFE = 850f;
    // The blocks he swallowed (Black Hole, Kurouzu's beam, the ult's black hole), spat by the Liberacao. Up to 1500.
    private static final Map<Integer, Deque<BlockState>> BAG = new HashMap<>();
    static final int BAG_MAX = 1500;

    private BarbaNegra() {
    }

    public static Power create() {
        return new Power(ID, COLOR, 1.35f, List.of(
                // Z: no cooldown here, Kurouzu keeps its own 14 s (Z again while holding is the punch)
                new Ability(0, 0, Kurouzu::use),
                new Ability(240, 0, Kaishin::use),
                new Ability(440, 0, BlackHole::use),
                // V the Terremoto das Trevas (the ult: a player spends the bar), B the Liberacao (Stark 2026-12-23: the mob
                // had them the other way; on V the Liberacao would have needed a full bar just to spit the blocks)
                new Ability(2400, 0, Terremoto::use),
                new Ability(320, 0, Liberacao::use)),
                Arrays.asList(null, new Ability(280, 0, Kaishin::ground), new Ability(800, 0, Kaikyo::use), null, null));
    }

    // The bag goes with its owner (Stark 2026-12-23, playable: a player who leaves, dies or a mob gone would keep up to
    // 1500 block states in memory for nothing, under an entity id the next entity may get).
    public static void register() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e) -> {
            if (!e.getLevel().isClientSide()) {
                BAG.remove(e.getEntity().getId());
            }
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> {
            if (!e.getEntity().level().isClientSide()) {
                BAG.remove(e.getEntity().getId());
            }
        });
    }

    public static void resetStatics() {
        BAG.clear();
        Kurouzu.resetStatics();
        Kaishin.resetStatics();
    }

    // ---------- the passive ----------

    public static boolean is(net.minecraft.world.entity.Entity e) {
        return e instanceof LivingEntity l && l.hasData(com.starkinhon.battlegroundsmod.ModAttachments.POWER)
                && ID.equals(l.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).power);
    }

    // The body of darkness (preview SCENES.passiva): it takes 15% more of every blow (manga: he is not intangible and feels
    // more pain); an ENERGY technique (a technique's damage from more than 4.5 blocks: a blast, a sphere, a beam) has 35%
    // chance to be half swallowed by the darkness opening on his chest, inner cooldown 8 s. A physical blow never is.
    public static void onIncomingDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        LivingEntity self = event.getEntity();
        // sunk in the Black Hole up to the chest: the ground round them is darkness, not a wall (no suffocation)
        if (!event.isCanceled() && SubCommon.hasState(self, "bn_sunk")
                && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) {
            event.setCanceled(true);
            return;
        }
        if (event.isCanceled() || !is(self) || !(self.level() instanceof ServerLevel level)) {
            return;
        }
        float amount = event.getAmount() * 1.15f;
        net.minecraft.world.entity.Entity src = event.getSource().getEntity();
        boolean energy = Combat.technique() && src != null && src != self && src.distanceTo(self) > 4.5f;
        if (energy && !SubCommon.hasState(self, "bn_engole") && SubCommon.RANDOM.nextFloat() < 0.35f) {
            SubCommon.setState(self, "bn_engole", 160);
            amount *= 0.5f;
            Vec3 c = chest(self);
            SubNet.send(level, BnNet.SWALLOW, self.getId(), c, Vec3.ZERO, 1, 0, 0);
            screen(level, c, 1, 0.6, 0.15);
            MoveSound.loose(level, c, ModSounds.BARBANEGRA_ENGOLE);
        }
        event.setAmount(amount);
    }

    static float frac(double share) {
        return (float) (LIFE * share);
    }

    // A move that can't go off says why on the action bar (a player; never fail in silence). Always false.
    static boolean no(LivingEntity caster, String key, Object... args) {
        SubCommon.warn(caster, "barbanegra." + key, args);
        return false;
    }

    static int secs(int ticks) {
        return Math.max(1, (ticks + 19) / 20);
    }

    // A player's key cooldown on the HUD for a move that keeps its own clock (the Kurouzu), on the key that runs it.
    static void showCooldown(LivingEntity caster, int slot, int ticks) {
        if (ticks > 0 && caster instanceof net.minecraft.server.level.ServerPlayer player) {
            com.starkinhon.battlegroundsmod.power.SkillSwap.raiseCooldown(caster, ID, slot, ticks);
            com.starkinhon.battlegroundsmod.power.PowerLogic.sync(player);
        }
    }

    // ---------- the bag ----------

    static void keep(LivingEntity caster, BlockState s) {
        Deque<BlockState> bag = BAG.computeIfAbsent(caster.getId(), k -> new ArrayDeque<>());
        if (bag.size() < BAG_MAX) {
            bag.push(s);
        }
    }

    static Deque<BlockState> bag(LivingEntity caster) {
        return BAG.computeIfAbsent(caster.getId(), k -> new ArrayDeque<>());
    }

    public static int kept(LivingEntity caster) {
        Deque<BlockState> bag = BAG.get(caster.getId());
        return bag == null ? 0 : bag.size();
    }

    // ---------- shared look (BnNet) ----------

    // The preview's hitstop: the body's animation stands still on the hit for that many ticks (ModPayloads.Hitstop).
    static void hitstop(LivingEntity e, int ticks) {
        if (e != null && ticks > 0) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(e,
                    new com.starkinhon.battlegroundsmod.network.ModPayloads.Hitstop(e.getId(), ticks));
        }
    }

    static void ink(ServerLevel level, Vec3 at, Vec3 vel, int count, double spread, double size) {
        SubNet.send(level, BnNet.INK, 0, at, vel, count, (float) spread, (float) size);
    }

    static void inkStream(ServerLevel level, int handOf, Vec3 from, Vec3 to, int count, double spread, double speed) {
        SubNet.send(level, BnNet.INK_STREAM, handOf, from, to, count, (float) spread, (float) speed);
    }

    static void darkHit(ServerLevel level, Vec3 at, boolean big) {
        SubNet.send(level, BnNet.DARK_HIT, 0, at, Vec3.ZERO, big ? 1 : 0, 0, 0);
    }

    // The tremor's hit (the preview's quakeHit): the screen's moment plus the halo, the shards and (big, near the ground) the
    // light disk. crack > 0: a cracked plate of that size facing face (null: the camera).
    static void quake(ServerLevel level, Vec3 at, Vec3 face, boolean big, double crack) {
        SubNet.send(level, BnNet.QUAKE, 0, at, face == null ? Vec3.ZERO : face, big ? 1 : 0, big ? 110 : 25, big ? 19 : 8);
        if (crack > 0) {
            crack(level, at, face, crack, big ? 28 : 16);
        }
    }

    static void crack(ServerLevel level, Vec3 at, Vec3 normal, double size, int ticks) {
        SubNet.send(level, BnNet.CRACK, 0, at, normal == null ? Vec3.ZERO : normal, (float) size, ticks, 0);
    }

    static void bubble(ServerLevel level, int id, Vec3 at, double radius, double alpha, double squash) {
        SubNet.send(level, BnNet.BUBBLE, id, at, Vec3.ZERO, (float) radius, (float) alpha, (float) squash);
    }

    static void screen(ServerLevel level, Vec3 at, int frames, double shake, double flash) {
        SubNet.send(level, BnNet.SCREEN, 0, at, Vec3.ZERO, frames, (float) shake, (float) flash);
    }

    static void grade(ServerLevel level, Vec3 at, double grey, double night, int ease) {
        SubNet.send(level, BnNet.GRADE, 0, at, Vec3.ZERO, (float) grey, (float) night, ease);
    }

    static void disk(ServerLevel level, Vec3 at, double radius, int ticks) {
        SubNet.send(level, BnNet.DISK, 0, at, Vec3.ZERO, (float) radius, ticks, 0);
    }

    static void halo(ServerLevel level, Vec3 at, double from, double to, int ticks) {
        SubNet.send(level, BnNet.HALO, 0, at, Vec3.ZERO, (float) from, (float) to, ticks);
    }

    // ---------- blocks ----------

    // A block taken by the darkness: the clients copy it now and draw it flying (mode 0 sucked to the hand of id or to dir,
    // 1 sinking to dir.y, 2 thrown with dir); the server takes it 2 ticks later. keepIt: into the bag for the Liberacao.
    static boolean eat(ServerLevel level, LivingEntity caster, BlockPos pos, int mode, int toId, Vec3 dir, double swirl, double life, boolean keepIt) {
        if (!BlockRules.canBreak(level) || !level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
            return false;
        }
        BlockState s = level.getBlockState(pos);
        if (s.isAir() || !s.getFluidState().isEmpty() || BlockRules.keeps(s) || s.getDestroySpeed(level, pos) < 0) {
            return false;
        }
        SubNet.send(level, BnNet.EAT, toId, Vec3.atCenterOf(pos), dir, mode, (float) swirl, (float) life);
        if (keepIt && caster != null) {
            keep(caster, s);
        }
        Tasks.later(2, () -> {
            if (level.getBlockState(pos) == s) {
                BlockRules.air(level, pos);
            }
        });
        return true;
    }

    // The ground's top block at (x, z) near y: the first solid going down from y + 3.
    static BlockPos top(ServerLevel level, int x, int z, double y) {
        if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
        }
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, Mth.floor(y) + 3, z);
        for (int i = 0; i < 12; i++) {
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && s.getFluidState().isEmpty() && !s.canBeReplaced()) {
                return p.immutable();
            }
            p.move(0, -1, 0);
        }
        return null;
    }

    // The natural ground at (x, z): the first block of terrain (dirt, sand, stone, gravel, snow, clay, terracotta) going down
    // from the top, so houses and trees standing on it are left out (Ruin.ground stops on a roof).
    static int groundNatural(ServerLevel level, int x, int z) {
        int h = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, h, z);
        net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunk(x >> 4, z >> 4);
        for (int i = 0; i < 48 && p.getY() > level.getMinBuildHeight(); i++) {
            int air = Math.min(com.starkinhon.battlegroundsmod.combat.Ruin.airBelow(chunk, p.getY()), 47 - i);
            if (air > 0) {
                i += air;
                p.move(0, -air, 0);
            }
            BlockState s = chunk.getBlockState(p);
            if (natural(s)) {
                return p.getY();
            }
            p.move(0, -1, 0);
        }
        return com.starkinhon.battlegroundsmod.combat.Ruin.ground(level, x, z);
    }

    static boolean natural(BlockState s) {
        return s.is(net.minecraft.tags.BlockTags.DIRT) || s.is(net.minecraft.tags.BlockTags.SAND) || s.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
                || s.is(net.minecraft.tags.BlockTags.TERRACOTTA) || s.is(Blocks.GRAVEL) || s.is(Blocks.SNOW_BLOCK) || s.is(Blocks.CLAY)
                || s.is(Blocks.SANDSTONE) || s.is(Blocks.RED_SANDSTONE) || s.is(Blocks.DIRT_PATH) || s.is(Blocks.FARMLAND) || s.is(Blocks.GRASS_BLOCK)
                || !s.getFluidState().isEmpty();
    }

    static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1.0E-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    static Vec3 right(Vec3 fw) {
        return new Vec3(-fw.z, 0, fw.x);
    }

    // The hand of the caster (the preview's handPos: in front of the shoulder).
    static Vec3 hand(LivingEntity caster) {
        return Combat.handPos(caster);
    }

    static Vec3 chest(LivingEntity caster) {
        return caster.position().add(0, caster.getBbHeight() * 0.62, 0).add(Combat.flatLook(caster).scale(0.3));
    }

    static double rr(double a, double b) {
        return a + SubCommon.RANDOM.nextDouble() * (b - a);
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        BAG.remove(caster.getId());
    }
}
