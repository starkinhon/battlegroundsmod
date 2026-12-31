// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Sight;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.combat.UltPrep;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Kaminari, Luffy's V in Gear 5, remade (Stark 2026-12-28: "sobe muito mais alto", clouds of thunder round the bolt he takes
// in his hand, stops in the air, aims, throws; forja/luffy-kaminari is the preview he approved). He squashes like a spring and
// goes up 46 blocks into a ring of thunder clouds, grabs the lightning, tears it off (it turns to rubber) and hangs there
// aiming: the yellow ring on the ground follows his crosshair. V let go (or pressed again, when it was only tapped) throws it;
// after AIM ticks it goes by itself. The bolt sticks in the ground, shakes like a spring and bursts.
// Until he has the bolt a real stun cuts him; from there on only death does. Whoever is under the ring can run, not teleport.
public final class Kaminari {
    public static final String SKILL = "luffy.v5", LANDING = "luffy.v5_chao";
    // The preview's clock, in ticks from the key.
    public static final int JUMP = 7, TOP = 23, GRAB = 30, TEAR = 41, AIMING = 47;
    // The ring shows this long at least, and he holds the bolt this long at most.
    private static final int RING_LEAST = 14, AIM = 60;
    // From the release: the last wind-up, the flight, stuck shaking in the ground, his laugh up there.
    public static final int WIND = 4, FLIGHT = 5, STUCK = 9, LAUGH = 30;
    public static final double HEIGHT = 46;
    private static final double LOW = 6, LOW_PLAYER = 12;
    // How far on the ground he can put it, how much it helps with somebody beside the ring, and how big the ring is.
    private static final double FAR = 64, HELP = 5;
    public static final double RING = 13;
    // The burst: DAMAGE inside NEAR, falling to DAMAGE_RIM at the crater's rim.
    public static final double CRATER = 24;
    private static final double DEEP = 11, NEAR = 6;
    private static final float ZAP = 15f, DAMAGE = 145f, DAMAGE_RIM = 48f;
    // A throw cut before he had the bolt spends only this share of the recharge.
    private static final double CUT_COOLDOWN = 0.4;

    // LUFFY_RAIO's phases (its c): 0 he goes (pos his feet, dir to who he was looking at, a = how high), 1 the ring is at pos,
    // 2 thrown at pos (a = ticks until it leaves his hand), 3 cut, 4 he is back on the ground.
    public static final int GO = 0, RINGED = 1, THROWN = 2, CUT = 3, LANDED = 4;

    private static final class Run {
        final LivingEntity caster;
        final ServerLevel level;
        int slot = -1;
        // the bolt is his: no stun takes it from him any more
        boolean armored;
        // the ring is on the ground, there
        Vec3 ring;
        boolean again;
        boolean over;

        Run(LivingEntity caster, ServerLevel level) {
            this.caster = caster;
            this.level = level;
        }
    }

    private static final Map<LivingEntity, Run> RUNS = new WeakHashMap<>();

    private Kaminari() {
    }

    // ---------- the path, the same for the server and for his own client ----------

    // How high over where he jumped, s seconds after the key; bum = when the bolt bursts (seconds, or a big number).
    public static double height(double high, double s, double bum) {
        double jump = JUMP / 20.0, top = TOP / 20.0, tear = TEAR / 20.0;
        if (s < jump) {
            return 0;
        }
        double at = Math.min(s, bum), k = (at - jump) / (top - jump);
        double y = high * (k < 1 ? 1 - Math.pow(1 - k, 2.6) : 1);
        if (at > top) {
            y += 0.7 * Math.sin((at - top) * 2.6) * Mth.clamp((at - top) * 2, 0, 1);
        }
        y -= 2.4 * smooth((at - tear + 0.08) / 0.1) * (1 - smooth((at - tear - 0.1) / 0.3));
        if (s > bum) {
            y += 2.4 * Math.sin(Mth.clamp((s - bum) / 1.2, 0, 1) * Math.PI);
        }
        return y;
    }

    // How far the throw kicks him back (blocks, away from where it went).
    public static double kick(double s, double thrown) {
        return s < thrown ? 0 : 2.6 * smooth((s - thrown) / 0.18);
    }

    private static double smooth(double x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    // Where the ring is for someone up there looking that way: what the crosshair is on, brought down to the ground (his own
    // client asks the same every frame). foot = where he jumped from.
    public static Vec3 aim(Level level, LivingEntity caster, Vec3 foot, Vec3 eye, Vec3 look) {
        return aim(level, caster, foot, eye, look, FAR + 60);
    }

    // reach = how long his look is
    public static Vec3 aim(Level level, LivingEntity caster, Vec3 foot, Vec3 eye, Vec3 look, double reach) {
        Vec3 end = eye.add(look.scale(reach));
        var hit = Sight.clip(level, new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, caster));
        Vec3 at = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation().subtract(look.scale(0.3));
        Vec3 flat = new Vec3(at.x - foot.x, 0, at.z - foot.z);
        double d = flat.length();
        if (d > FAR) {
            at = new Vec3(foot.x + flat.x / d * FAR, Math.max(at.y, foot.y + 24), foot.z + flat.z / d * FAR);
        }
        return floor(level, reach > FAR + 60 && at.y > foot.y + 70 ? new Vec3(at.x, foot.y + 70, at.z) : at, foot.y);
    }

    // The ground under a spot: leaves, trunks and the arenas' invisible roof are not ground.
    public static Vec3 floor(Level level, Vec3 at, double senao) {
        BlockPos.MutableBlockPos p = BlockPos.containing(at).mutable();
        if (!level.hasChunkAt(p)) {
            return new Vec3(at.x, senao, at.z);
        }
        for (int i = 0; i < 140 && p.getY() > level.getMinBuildHeight(); i++) {
            BlockState s = level.getBlockState(p);
            if (!s.getFluidState().isEmpty()) {
                return new Vec3(at.x, p.getY() + 0.9, at.z);
            }
            if (!s.isAir() && !s.is(Blocks.BARRIER) && !s.is(BlockTags.LOGS) && !(s.getBlock() instanceof LeavesBlock)) {
                var shape = s.getCollisionShape(level, p);
                if (!shape.isEmpty()) {
                    return new Vec3(at.x, p.getY() + shape.max(net.minecraft.core.Direction.Axis.Y), at.z);
                }
            }
            p.move(0, -1, 0);
        }
        return new Vec3(at.x, senao, at.z);
    }

    // How high there is room to go over foot (an arena's invisible roof stops him too), HEIGHT at most.
    private static double room(ServerLevel level, Vec3 foot) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = 2; y <= HEIGHT + 4; y++) {
            p.set(foot.x, foot.y + y, foot.z);
            BlockState s = level.getBlockState(p);
            if (!s.is(BlockTags.LOGS) && !(s.getBlock() instanceof LeavesBlock) && !s.getCollisionShape(level, p).isEmpty()) {
                // (under a high one, a little more: his camera looks down from over him)
                return Math.min(HEIGHT, y - 3.5 - Mth.clamp((y - 12) / 3.0, 0, 3.5));
            }
        }
        return HEIGHT;
    }

    // Too low a roof over a player says so and spends nothing. A bot goes up what it can.
    static boolean fits(LivingEntity caster, ServerLevel level) {
        if (RUNS.containsKey(caster)) {
            return false;
        }
        if (caster instanceof Player && room(level, caster.position()) < LOW_PLAYER - 3) {
            SubCommon.warn(caster, "luffy.raio_teto");
            return false;
        }
        return true;
    }

    // ---------- what the rest of the mod asks ----------

    // He has the bolt in his hand (or has just thrown it): no stun reaches him.
    public static boolean armored(LivingEntity who) {
        Run r = RUNS.get(who);
        return r != null && r.armored && !r.over;
    }

    // Under a ring nobody teleports away (they can still run), nor into it.
    public static boolean locks(LivingEntity who, Vec3 to) {
        if (RUNS.isEmpty()) {
            return false;
        }
        for (Run r : RUNS.values()) {
            if (r.over || r.ring == null || r.caster == who || r.level != who.level() || !Combat.isTarget(who, r.caster)) {
                continue;
            }
            if (under(r.ring, who.position()) || to != null && under(r.ring, to)) {
                SubCommon.warn(who, "luffy.raio_trava");
                return true;
            }
        }
        return false;
    }

    private static boolean under(Vec3 ring, Vec3 p) {
        return Math.hypot(p.x - ring.x, p.z - ring.z) < RING && Math.abs(p.y - ring.y) < 40;
    }

    // PowerLogic.tryUse, right after the move started: the key it is on.
    public static void bind(LivingEntity caster, int slot) {
        Run r = RUNS.get(caster);
        if (r != null && r.slot < 0) {
            r.slot = slot;
        }
    }

    // PowerLogic.tryUse, before anything else: the same key again, with the bolt aimed, throws it.
    public static boolean press(LivingEntity caster, int slot) {
        Run r = RUNS.get(caster);
        if (r == null || r.over || r.slot >= 0 && r.slot != slot) {
            return false;
        }
        r.again |= r.ring != null;
        return true;
    }

    public static void forget(LivingEntity caster) {
        RUNS.remove(caster);
    }

    // ---------- the move ----------

    static void use(LivingEntity caster, ServerLevel level, LivingEntity target, SubCommon.Guard guard) {
        Vec3 foot = caster.position();
        // used in the air, he goes up to the same clouds, not 46 blocks over them
        double above = SubCommon.aboveGround(level, foot, HEIGHT);
        double high = Mth.clamp(Math.min(HEIGHT - above, room(level, foot)), LOW, HEIGHT);
        Run run = new Run(caster, level);
        RUNS.put(caster, run);
        PowerData data = caster.getData(ModAttachments.POWER);
        int longest = AIMING + AIM + WIND + FLIGHT + STUCK + LAUGH;
        data.busyTicks = Math.max(data.busyTicks, longest + 20);
        boolean bot = !(caster instanceof ServerPlayer);
        Vec3 toward = target == null ? Vec3.ZERO : target.position().subtract(foot);
        SubNet.send(level, SubNet.LUFFY_RAIO, caster.getId(), foot, toward, (float) high, 0, GO);
        MoveSound.own(level, Luffy.body(caster), ModSounds.LUFFY_FUSEN_ENCHE);

        // ticks when it leaves his hand, and where it goes (known at the release)
        int[] thrown = {Integer.MAX_VALUE / 2};
        Vec3[] goal = {null, Vec3.ZERO};
        Freeze.holdDriven(caster, longest, age -> {
            double s = age / 20.0;
            return foot.add(goal[1].scale(-kick(s, thrown[0] / 20.0))).add(0, height(high, s, (thrown[0] + FLIGHT + STUCK) / 20.0), 0);
        }, 40);
        java.util.ArrayDeque<Vec3> track = new java.util.ArrayDeque<>();
        boolean[] mode = {false, false};
        Tasks.add(age -> {
            boolean gone = !caster.isAlive() || caster.isRemoved() || !guard.power().equals(caster.getData(ModAttachments.POWER).power);
            if (gone || !run.armored && guard.broken()) {
                stop(run, gone);
                return true;
            }
            PowerData now = caster.getData(ModAttachments.POWER);
            now.noFallTicks = Math.max(now.noFallTicks, 200);
            if (thrown[0] > age) {
                // he only comes down after the bolt: nothing else of his meanwhile
                now.busyTicks = Math.max(now.busyTicks, WIND + FLIGHT + STUCK + LAUGH);
            }
            if (age == JUMP - 1) {
                MoveSound.loose(level, foot, ModSounds.LUFFY_BATE_MOLA);
                LuffyMoves.rubber(caster, level, foot, 0.6);
            }
            if (age == GRAB - 1) {
                MoveSound.own(level, Luffy.body(caster), ModSounds.LUFFY_RAIO_PEGA);
            }
            if (age == GRAB) {
                run.armored = true;
            }
            if (age == TEAR) {
                MoveSound.loose(level, Luffy.body(caster), ModSounds.LUFFY_BATE_MOLA, 0.6f, 1);
            }
            if (bot && target != null && target.isAlive()) {
                turn(caster, target, 14);
                track.addLast(target.position());
                if (track.size() > 6) {
                    track.removeFirst();
                }
            }
            if (goal[0] == null && age >= AIMING - 2) {
                run.ring = bot ? lead(level, target, track, foot, caster) : aim(level, caster, foot, caster.getEyePosition(), caster.getLookAngle());
                SubNet.send(level, SubNet.LUFFY_RAIO, caster.getId(), run.ring, Vec3.ZERO, 0, 0, RINGED);
                int aimed = age - AIMING;
                if (aimed == 0) {
                    // still holding the key: letting it go throws. Already let go (a tap): pressing it again does.
                    mode[0] = !bot && now.abilityHeld;
                }
                mode[1] |= mode[0] ? aimed >= 0 && !now.abilityHeld : run.again;
                if (!bot && aimed >= 0 && aimed % 4 == 0) {
                    prompt((ServerPlayer) caster, AIM - aimed, run.slot, mode[0]);
                }
                if (aimed >= AIM || aimed >= RING_LEAST && (mode[1] || bot && aimed >= RING_LEAST + 12)) {
                    goal[0] = help(caster, level, run.ring);
                    run.ring = goal[0];
                    thrown[0] = age + WIND;
                    Vec3 d = goal[0].subtract(foot);
                    goal[1] = new Vec3(d.x, 0, d.z).lengthSqr() < 1.0E-4 ? Vec3.ZERO : new Vec3(d.x, 0, d.z).normalize();
                    SubNet.send(level, SubNet.LUFFY_RAIO, caster.getId(), goal[0], Vec3.ZERO, WIND, 0, THROWN);
                    // the pose waiting at its mark plays the throw
                    SubCommon.letGo(caster, SKILL);
                    now.busyTicks = WIND + FLIGHT + STUCK + LAUGH;
                    if (caster instanceof ServerPlayer player) {
                        player.displayClientMessage(Component.empty(), true);
                    }
                }
                return false;
            }
            int q = age - thrown[0];
            if (q == -2) {
                MoveSound.own(level, Luffy.body(caster), ModSounds.LUFFY_GIGANT_SOLTA);
            }
            if (q == 0) {
                UltPrep.done(caster);
            }
            if (q == FLIGHT) {
                strike(caster, level, goal[0]);
            }
            if (q == FLIGHT + STUCK) {
                burst(caster, level, goal[0], goal[1]);
                run.ring = null;
            }
            if (q >= FLIGHT + STUCK + LAUGH) {
                run.over = true;
                RUNS.remove(caster);
                // (holdDriven's own end: this move's holds on him go, and he falls by himself)
                Freeze.freeOwn(caster);
                now.busyTicks = Math.min(now.busyTicks, 2);
                caster.setDeltaMovement(Vec3.ZERO);
                caster.hurtMarked = true;
                land(caster, level);
                LuffyG5.espera(caster, level, 0);
                return true;
            }
            return false;
        }, () -> stop(run, false));
    }

    // Cut: by a stun before he had the bolt, by death, by a new round.
    private static void stop(Run run, boolean gone) {
        if (run.over) {
            return;
        }
        run.over = true;
        LivingEntity caster = run.caster;
        RUNS.remove(caster);
        Freeze.freeOwn(caster);
        SubNet.send(run.level, SubNet.LUFFY_RAIO, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, CUT);
        SubCommon.cutPose(caster, SKILL);
        PowerData data = caster.getData(ModAttachments.POWER);
        data.noFallTicks = Math.max(data.noFallTicks, 140);
        if (!gone && !run.armored && caster instanceof ServerPlayer player) {
            int s = run.slot < 0 ? PowerData.SLOT_ULT : run.slot;
            if (s < data.cooldowns.length) {
                data.cooldowns[s] = (int) Math.round(data.cooldowns[s] * CUT_COOLDOWN);
                PowerLogic.sync(player);
            }
        }
    }

    // "Solte V pra jogar o raio", with what is left of the wait as a bar.
    private static void prompt(ServerPlayer player, int left, int slot, boolean holding) {
        int bars = Mth.clamp(Math.round(10f * left / AIM), 0, 10);
        var bar = Component.literal("▮".repeat(bars)).withStyle(st -> st.withColor(0xFFD84A)).append(Component.literal("▮".repeat(10 - bars)).withStyle(st -> st.withColor(0x3A3010)));
        String[] names = {"ability_1", "ability_2", "ability_3", "ultimate", "ability_4"};
        var power = com.starkinhon.battlegroundsmod.power.Powers.get(player.getData(ModAttachments.POWER).power);
        int key = power == null || slot < 0 ? 3 : Mth.clamp(power.slotKey(slot), 0, 4);
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.luffy." + (holding ? "raio_solta" : "raio_aperta"),
                Component.keybind("key.soulsbattlegrounds." + names[key]).withStyle(st -> st.withColor(0xFFE98A)), bar), true);
    }

    static void turn(LivingEntity caster, LivingEntity target, float most) {
        Vec3 to = target.position().subtract(caster.position());
        float want = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90;
        float yaw = caster.getYHeadRot() + Mth.clamp(Mth.wrapDegrees(want - caster.getYHeadRot()), -most, most);
        caster.setYRot(yaw);
        caster.setYHeadRot(yaw);
        caster.setYBodyRot(yaw);
        caster.setXRot((float) -(Mth.atan2(to.y, Math.max(0.01, to.horizontalDistance())) * Mth.RAD_TO_DEG));
    }

    // A bot's ring: where its target is going to be when the bolt gets there (half of it: who changes direction gets away).
    static Vec3 lead(ServerLevel level, LivingEntity target, java.util.ArrayDeque<Vec3> track, Vec3 foot, LivingEntity caster) {
        if (target == null || !target.isAlive()) {
            return aim(level, caster, foot, caster.getEyePosition(), caster.getLookAngle());
        }
        Vec3 v = track.size() < 2 ? Vec3.ZERO : track.peekLast().subtract(track.peekFirst()).scale(1.0 / (track.size() - 1));
        double ticks = (WIND + FLIGHT) * 0.5;
        Vec3 at = target.position().add(Mth.clamp(v.x, -1, 1) * ticks, 1, Mth.clamp(v.z, -1, 1) * ticks), d = at.subtract(foot);
        double far = d.horizontalDistance();
        if (far > FAR) {
            at = new Vec3(foot.x + d.x / far * FAR, at.y, foot.z + d.z / far * FAR);
        }
        return floor(level, at, foot.y);
    }

    // The light help: somebody right beside the ring is where it goes.
    static Vec3 help(LivingEntity caster, ServerLevel level, Vec3 ring) {
        LivingEntity best = null;
        double near = HELP;
        for (LivingEntity e : column(level, ring, HELP, caster)) {
            double d = Math.hypot(e.getX() - ring.x, e.getZ() - ring.z);
            if (d < near) {
                near = d;
                best = e;
            }
        }
        return best == null ? ring : floor(level, best.position().add(0, 1, 0), ring.y);
    }

    // Everyone round p on the ground, and over it (someone in the air above the crater is hit too).
    static java.util.List<LivingEntity> column(ServerLevel level, Vec3 p, double r, LivingEntity caster) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(p.x - r, p.y - 14, p.z - r, p.x + r, p.y + 22, p.z + r),
                e -> Combat.isTarget(e, caster) && Math.hypot(e.getX() - p.x, e.getZ() - p.z) <= r + e.getBbWidth() * 0.5);
    }

    // It sticks in the ground: whoever is on it fries until it bursts.
    private static void strike(LivingEntity caster, ServerLevel level, Vec3 p) {
        MoveSound.loose(level, p, ModSounds.LUFFY_BATE_FORTE);
        for (LivingEntity e : column(level, p, NEAR, caster)) {
            Defense.breakGuard(e, caster);
            LuffyMoves.hit(caster, e, ZAP, 40);
            Freeze.hold(e, STUCK);
        }
        RuinNet.quake(level, p, 0.5, false, 0xFFE070);
    }

    private static void burst(LivingEntity caster, ServerLevel level, Vec3 p, Vec3 way) {
        MoveSound.loose(level, p, ModSounds.LUFFY_RAIO_ACERTA);
        Set<LivingEntity> took = new HashSet<>();
        for (LivingEntity e : column(level, p, CRATER, caster)) {
            double r = Math.hypot(e.getX() - p.x, e.getZ() - p.z), k = Mth.clamp((r - NEAR) / (CRATER - NEAR), 0, 1);
            took.add(e);
            Defense.breakGuard(e, caster);
            LuffyMoves.hit(caster, e, (float) Mth.lerp(k, DAMAGE, DAMAGE_RIM), r < NEAR ? 60 : 34);
            Vec3 out = new Vec3(e.getX() - p.x, 0, e.getZ() - p.z);
            out = out.lengthSqr() < 0.25 ? way : out.normalize();
            LuffyMoves.launch(level, caster, e, out.scale(2.4 - 0.9 * k).add(0, 1.45 - 0.55 * k, 0));
        }
        // the ground of rubber: the wave goes on past the crater
        LuffyMoves.rubber(caster, level, p, 1.7);
        LuffyMoves.reverb(level, caster, p, CRATER + 14, 10f, took);
        SubNet.send(level, SubNet.LUFFY_DENT, 0, p, Vec3.ZERO, 16, 200, 1);
        if (BlockRules.canBreak(level)) {
            Ruin.bowl(level, p.x, p.z, CRATER, DEEP, 7, 0, Ruin.opts().rim(0.22).base(Math.floor(p.y) - 1));
            RuinNet.debris(level, p.add(0, 1, 0), 16, 26, 0.15, 150, 1.4);
        }
    }

    // He falls by himself, with no fall damage, and bounces on his feet.
    private static void land(LivingEntity caster, ServerLevel level) {
        Tasks.add(age -> {
            if (!caster.isAlive() || caster.isRemoved() || age > 160) {
                return true;
            }
            caster.resetFallDistance();
            if (!caster.onGround() && !caster.isInWater()) {
                return false;
            }
            if (age > 4) {
                SubNet.send(level, SubNet.LUFFY_RAIO, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, LANDED);
                MoveSound.loose(level, caster.position(), ModSounds.LUFFY_MERGULHO_VOLTA, 0.8f, 1);
                if (caster.getData(ModAttachments.POWER).busyTicks <= 0) {
                    SubCommon.pose(caster, LANDING);
                }
            }
            return true;
        });
    }

    // Nobody stays in here after the world closes.
    public static void clear() {
        RUNS.clear();
    }
}
