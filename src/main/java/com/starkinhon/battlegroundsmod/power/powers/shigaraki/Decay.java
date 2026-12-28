// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.shigaraki;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.Consumer;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.CustomDeath;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The Decadência (崩壊), as in the approved preview (forja/shigaraki-tentaculos): whatever Shigaraki's hands touch dries
// grey, cracks and falls apart into dust, starting at the touch and running outwards along cracks.
// Blocks: a seed at a point spreads at its speed up to its reach (DecayNoise.delay). The clients get the same seed
// (Shigaraki.SEED) and draw the dry grey, the cracks and each block crumbling (client/fx/shig/DecayBlocks); the server
// takes each block away when its crumbling starts (0.5 s after the Decadência reaches it), a few thousand per tick at
// most, without neighbour updates (#258). Only with the gamerules mobGriefing and soulsBlockDestruction (BlockRules);
// without them the clients still show the cracks, and nothing breaks.
// Bodies: body() dries the target from the touch out (client/fx/shig/DecayBodies), with damage over the time it takes
// and a stun; if it dies of it, the body crumbles to dust instead of the normal death.
public final class Decay {
    // How a seed spreads (the preview's groups): GROUND = the ground it sits on, only its top two layers, and anything
    // standing on it close by (2.5 blocks); STRUCTURE = what stands above the ground (a building a tentacle hit), all of
    // it within reach, and the ground under it only close by.
    public static final int GROUND = 0, STRUCTURE = 1;
    // Blocks taken away per tick per level at most (the rest wait for the next ticks).
    private static final int PER_TICK = 2500;
    private static final int QUIET = 2 | 16;
    // The crumbling starts this long after the Decadência reaches a block (preview: age 0.5 s).
    public static final float CRUMBLE = 0.5f;
    // A drying body takes its damage in blows this many ticks apart (Decay.body).
    private static final int CHUNK = 10;

    private record Due(long tick, long pos) implements Comparable<Due> {
        @Override
        public int compareTo(Due o) {
            return Long.compare(tick, o.tick);
        }
    }

    private static final class Sched {
        final PriorityQueue<Due> queue = new PriorityQueue<>();
        final Map<Long, Long> when = new HashMap<>();
        boolean running;
        long lastBlockSfxTick = -1000;
    }

    private static final Map<ServerLevel, Sched> SCHED = new HashMap<>();

    private Decay() {
    }

    // One block the seed reaches: where, what, and how many seconds after the seed the Decadência gets there.
    public record Hit(BlockPos pos, BlockState state, float delay) {
    }

    // The blocks a seed reaches, the same walk on the server and on the clients (client/fx/shig/DecayBlocks).
    // p: the seed (a block's centre for the ground); groundY: the ground's level there (the feet's height); safeX/Z and
    // safeR: the ground under Shigaraki that never goes (only blocks under groundY).
    public static void walk(BlockGetter level, Vec3 p, float speed, float maxR, int mode, double groundY, double safeX, double safeZ, double safeR,
            Consumer<Hit> out) {
        float reach = maxR + 1.6f;
        int r = Mth.ceil(reach);
        int px = Mth.floor(p.x), py = Mth.floor(p.y), pz = Mth.floor(p.z);
        int gy = Mth.floor(groundY + 0.01);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int dy = -r; dy <= r; dy++) {
            int y = py + dy;
            boolean ground = y < gy;
            if (mode == GROUND && ground && y < py - 1) {
                continue; // the ground goes only two layers deep (the preview's world)
            }
            if (mode == STRUCTURE && !ground) {
                continue; // what stands above the ground: only what the seed's own building holds (below)
            }
            float limit = mode == GROUND ? (ground ? maxR : Math.min(maxR, 2.5f)) : (ground ? Math.min(maxR, 2.5f) : maxR);
            if (Math.abs(dy) > limit + 1.6f) {
                continue;
            }
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    int x = px + dx, z = pz + dz;
                    float cx = x + 0.5f, cy = y + 0.5f, cz = z + 0.5f;
                    float d = (float) Math.sqrt((cx - p.x) * (cx - p.x) + (cy - p.y) * (cy - p.y) + (cz - p.z) * (cz - p.z));
                    if (d > limit + 1.6f) {
                        continue;
                    }
                    if (ground && safeR > 0 && (cx - safeX) * (cx - safeX) + (cz - safeZ) * (cz - safeZ) < safeR * safeR) {
                        continue;
                    }
                    float delay = DecayNoise.delay(cx, cy, cz, d, speed, limit);
                    if (delay < 0) {
                        continue;
                    }
                    at.set(x, y, z);
                    BlockState st = level.getBlockState(at);
                    if (!decays(level, at, st)) {
                        continue;
                    }
                    out.accept(new Hit(at.immutable(), st, delay));
                }
            }
        }
        if (mode == STRUCTURE) {
            structure(level, p, speed, maxR, gy, out);
        }
    }

    // A STRUCTURE seed above the ground: the blocks joined to the one it hit (the preview's groups: a tentacle on one
    // building never takes the next one across the street), within the same reach and with the same delays as above.
    private static void structure(BlockGetter level, Vec3 p, float speed, float maxR, int gy, Consumer<Hit> out) {
        float lim = maxR + 1.6f;
        BlockPos start = BlockPos.containing(p);
        if (start.getY() < gy) {
            return;
        }
        Set<Long> seen = new HashSet<>();
        ArrayDeque<BlockPos> open = new ArrayDeque<>();
        seen.add(start.asLong());
        open.add(start);
        while (!open.isEmpty()) {
            BlockPos at = open.poll();
            BlockState st = level.getBlockState(at);
            if (!decays(level, at, st)) {
                continue;
            }
            float cx = at.getX() + 0.5f, cy = at.getY() + 0.5f, cz = at.getZ() + 0.5f;
            float d = (float) Math.sqrt((cx - p.x) * (cx - p.x) + (cy - p.y) * (cy - p.y) + (cz - p.z) * (cz - p.z));
            float delay = DecayNoise.delay(cx, cy, cz, d, speed, maxR);
            if (delay >= 0) {
                out.accept(new Hit(at, st, delay));
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos n = at.offset(dx, dy, dz);
                        if (n.getY() < gy || !seen.add(n.asLong())) {
                            continue;
                        }
                        float nx = n.getX() + 0.5f - (float) p.x, ny = n.getY() + 0.5f - (float) p.y, nz = n.getZ() + 0.5f - (float) p.z;
                        if (nx * nx + ny * ny + nz * nz <= lim * lim) {
                            open.add(n);
                        }
                    }
                }
            }
        }
    }

    // What the Decadência can take: solid things, not liquids, chests and other blocks that keep things, nor bedrock.
    public static boolean decays(BlockGetter level, BlockPos pos, BlockState st) {
        return !st.isAir() && st.getFluidState().isEmpty() && !com.starkinhon.battlegroundsmod.combat.BlockRules.keeps(st) && st.getDestroySpeed(level, pos) >= 0;
    }

    // Water and lava dry up when the front gets to them (BlockRules.dissolve), but the Decadência does not spread by them.
    static boolean liquid(BlockState st) {
        return BlockRules.LIQUIDS_GO && !st.getFluidState().isEmpty();
    }

    // A seed of Decadência in the blocks at p (see walk). caster: whose ground is safe (null: none).
    public static void seed(ServerLevel level, LivingEntity caster, Vec3 p, float speed, float maxR, int mode, double groundY, double safeR) {
        double sx = caster == null ? 0 : caster.getX(), sz = caster == null ? 0 : caster.getZ();
        boolean breaks = BlockRules.canBreak(level);
        SubNet.send(level, Shigaraki.SEED, caster == null ? -1 : caster.getId(), p, new Vec3(speed, maxR, groundY), mode,
                (float) (caster == null ? 0 : safeR), breaks ? 1 : 0);
        if (!breaks) {
            return;
        }
        long now = level.getGameTime();
        Sched s = SCHED.computeIfAbsent(level, l -> new Sched());
        walk(level, p, speed, maxR, mode, groundY, sx, sz, caster == null ? 0 : safeR, hit -> {
            long tick = now + Math.round((hit.delay() + CRUMBLE) * 20);
            schedule(s, hit.pos().asLong(), tick);
        });
        run(level, s);
    }

    // Takes one block away at a given tick (the Fim do Mundo's own front uses this too).
    static void schedule(ServerLevel level, BlockPos pos, long tick) {
        Sched s = SCHED.computeIfAbsent(level, l -> new Sched());
        schedule(s, pos.asLong(), tick);
        run(level, s);
    }

    private static void schedule(Sched s, long pos, long tick) {
        Long was = s.when.get(pos);
        if (was != null && was <= tick) {
            return;
        }
        s.when.put(pos, tick);
        s.queue.add(new Due(tick, pos));
    }

    private static void run(ServerLevel level, Sched s) {
        if (s.running) {
            return;
        }
        s.running = true;
        Tasks.addLasting(age -> {
            long now = level.getGameTime();
            int done = 0, sounds = 0;
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
            while (!s.queue.isEmpty() && s.queue.peek().tick() <= now && done < PER_TICK) {
                Due d = s.queue.poll();
                Long w = s.when.get(d.pos());
                if (w == null || w != d.tick()) {
                    continue; // moved earlier by another seed
                }
                s.when.remove(d.pos());
                at.set(d.pos());
                BlockState st = level.getBlockState(at);
                if (liquid(st) && BlockRules.dissolve(level, at, st)) {
                    done++;
                    continue;
                }
                if (!decays(level, at, st)) {
                    continue;
                }
                BlockRules.air(level, at);
                done++;
                if (sounds < 2 && SubCommon.RANDOM.nextInt(40) == 0) {
                    sounds++;
                    SubCommon.sound(level, Vec3.atCenterOf(at), SoundEvents.SAND_BREAK, 0.5f, 0.6f + SubCommon.RANDOM.nextFloat() * 0.3f);
                }
                if (now - s.lastBlockSfxTick >= 80) {
                    s.lastBlockSfxTick = now;
                    SubCommon.sound(level, Vec3.atCenterOf(at), ModSounds.SHIGARAKI_DECAY_BLOCO.get(), 1.2f, 1.0f);
                }
            }
            if (s.queue.isEmpty()) {
                s.running = false;
                SCHED.remove(level);
                return true;
            }
            return false;
        }, () -> {
            // (what is left to fall is somebody else's: forget took the fight's own away)
            s.running = false;
            if (s.queue.isEmpty()) {
                SCHED.remove(level);
            } else {
                run(level, s);
            }
        });
    }

    // The blocks still waiting to fall within r of at (flat) stay up (Modo X1: the round is over, the arena is being put back).
    public static void forget(ServerLevel level, BlockPos at, double r) {
        Sched s = SCHED.get(level);
        if (s != null) {
            s.queue.removeIf(d -> {
                double dx = BlockPos.getX(d.pos()) - at.getX(), dz = BlockPos.getZ(d.pos()) - at.getZ();
                return dx * dx + dz * dz < r * r;
            });
            s.when.keySet().removeIf(p -> {
                double dx = BlockPos.getX(p) - at.getX(), dz = BlockPos.getZ(p) - at.getZ();
                return dx * dx + dz * dz < r * r;
            });
        }
    }

    // ---------- bodies ----------

    private static final Set<Integer> DECAYING = new HashSet<>();

    // The Decadência on a body, from touch (a point on it) at speed blocks per second: damage over the ticks it takes to
    // cover it (total, spread out), a stun as long, and the crumbling if it dies of it. Not twice at once on a body.
    public static boolean body(LivingEntity caster, LivingEntity target, Vec3 touch, float speed, float total, int stun) {
        return body(caster, target, touch, speed, total, stun, true);
    }

    // stuns false: the passive's drying (Esfarelar), with the same damage but no stun of any kind (Esfarelar.soft).
    public static boolean body(LivingEntity caster, LivingEntity target, Vec3 touch, float speed, float total, int stun, boolean stuns) {
        if (!(target.level() instanceof ServerLevel level) || !target.isAlive() || !DECAYING.add(target.getId())) {
            return false;
        }
        float h = target.getBbHeight();
        int ticks = Math.max(10, Math.round((h + 0.6f) / speed * 20));
        SubNet.send(level, Shigaraki.BODY, target.getId(), touch, new Vec3(speed, ticks, 0), 0, 0, 0);
        SubCommon.sound(level, touch, ModSounds.SHIGARAKI_DECAY_ENTIDADE.get(), 1.3f, 1.0f);
        if (stuns) {
            Stun.apply(target, Math.max(stun, ticks));
        }
        int id = target.getId();
        float per = total * Shigaraki.DAMAGE_MULT / ticks;
        // The damage goes in a few blows (every CHUNK ticks), not a tiny one each tick: the Escudo de tier takes a flat
        // part off every blow, so 39 blows of 0.1 against a higher tier did nothing at all (#291's test: Madara 225 ->
        // 225 even at the same tier only 8.6 of it went in).
        float[] owed = {0};
        Tasks.addLasting(age -> {
            if (!target.isAlive() || target.isRemoved()) {
                // It died of something else while drying (another hit, a fall, the void) or left the world: the
                // clients let the body go (mode 3), so its normal death plays and it is removed like any other. Without
                // this they kept drawing it grey and standing until the Decadência's time ran out (Stark 2026-12-04).
                SubNet.send(level, Shigaraki.BODY, id, touch, new Vec3(speed, ticks, age), 3, 0, 0);
                DECAYING.remove(id);
                return true;
            }
            boolean wasAlive = !target.isDeadOrDying();
            // the drying body stays where it was touched (the preview): a hurt every tick would knock it away
            owed[0] += per;
            if (age % CHUNK == CHUNK - 1 || age >= ticks) {
                float blow = owed[0];
                if (stuns) {
                    Vec3 v = target.getDeltaMovement();
                    Combat.hurt(caster, target, blow);
                    target.setDeltaMovement(v);
                } else {
                    Esfarelar.soft(target, () -> Combat.hurt(caster, target, blow));
                }
                owed[0] = 0;
            }
            if (wasAlive && target.isDeadOrDying()) {
                // it went to dust: the clients draw it crumbling from the touch out (never the normal death)
                CustomDeath.mark(target);
                SubNet.send(level, Shigaraki.BODY, id, touch, new Vec3(speed, ticks, age), 1, 0, 0);
                DECAYING.remove(id);
                return true;
            }
            if (age >= ticks) {
                SubNet.send(level, Shigaraki.BODY, id, touch, new Vec3(speed, ticks, age), 2, 0, 0);
                DECAYING.remove(id);
                return true;
            }
            return false;
        }, () -> {
            SubNet.send(level, Shigaraki.BODY, id, touch, new Vec3(speed, ticks, 0), 3, 0, 0);
            DECAYING.remove(id);
        });
        return true;
    }

    // The world closed (ServerReset): nothing of it is kept for the next one (old entities, old game times).
    public static void resetStatics() {
        SCHED.clear();
        DECAYING.clear();
    }
}
