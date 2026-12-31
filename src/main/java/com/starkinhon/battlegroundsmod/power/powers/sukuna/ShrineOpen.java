// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sukuna;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModEffects;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.SkillStop;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.combat.UltPrep;
import com.starkinhon.battlegroundsmod.dummy.TrainingDummy;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.power.powers.DomainEscape;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana;
import com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid;
import com.starkinhon.battlegroundsmod.power.powers.gojo.VazioRelampago;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;
import com.starkinhon.battlegroundsmod.skill.DominioSpec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Shift+V: the open Domain of Sukuna, as in Shibuya against Mahoraga (the preview Stark approved on 2026-12-29,
// forja/sukuna-aberta-v2; times in ShrineOpenTimes). No barrier and no space of its own: it all happens in the world.
// - The press: he is rooted and untouchable until he jumps down from the mouth (PULO). Everyone within RADIUS is caught:
//   without stamina they are held where they stand, with stamina they may run while it drains.
// - The first cut slices the buildings ahead of him (ShrineSlices), then everything within RADIUS is eaten from the middle
//   out and turns to white dust (Ruin.raze, spread over the ticks), and with it every living thing that has no soul of the
//   mod: only the floor is left.
// - From his jump to VAZIO (30 s) the sure hits of the Santuário land on everyone within RADIUS. They take
//   the life and nothing else (Combat.hurtQuiet: no stun, no push), so whoever is inside runs and fights on, but each
//   technique used in there waits longer than the one before to come back (tax). Whoever gets out is free.
//   Shift+V again closes it. His technique is burnt out after.
// Nobody can dodge it, so it has to be survivable and deadly at once (Stark 2026-12-29): the cuts alone take about 60% of
// the life of someone of the same tier who stays in for all of it.
public final class ShrineOpen {
    public static final String SKILL = "sukuna.dominio_aberto";
    // The pose of the sign, the V's own.
    private static final String POSE = ShrineDomain.SKILL;
    public static final double RADIUS = ShrineOpenTimes.RADIUS;
    public static final int COOLDOWN = 4500;
    private static final int CUT_EVERY = 16;
    // Shares of the life someone of his own tier has: the 600 or so ticks of it add up to about 60%.
    private static final double CUT_SHARE = 0.0058;
    private static final int CLIVAR_EVERY = 7;
    private static final double CLIVAR_SHARE = 0.0046;
    // The wait of the first technique used inside is TAX_FIRST times its own, each one after TAX_MORE more, up to TAX_MAX.
    private static final double TAX_FIRST = 1.5, TAX_MORE = 0.5, TAX_MAX = 4;
    private static final int BURNOUT_TICKS = 200;

    // The moments of the scene in ticks from the press.
    public static final int T_SLICE = ShrineOpenTimes.tick(ShrineOpenTimes.CORTE),
            T_CLEAR = ShrineOpenTimes.tick(ShrineOpenTimes.POCA) + 2, T_EAT = ShrineOpenTimes.tick(ShrineOpenTimes.COME),
            T_ARMS = ShrineOpenTimes.tick(ShrineOpenTimes.DESL + 0.1),
            T_JUMP = ShrineOpenTimes.tick(ShrineOpenTimes.PULO), T_LAND = ShrineOpenTimes.tick(ShrineOpenTimes.PULO + ShrineOpenTimes.SALTO),
            T_END = ShrineOpenTimes.tick(ShrineOpenTimes.VAZIO), T_GONE = ShrineOpenTimes.tick(ShrineOpenTimes.FIM);
    private static final int CLOSING = T_GONE - T_END;
    // Cleared around him while the screen is white, so the Santuário comes up on open ground.
    private static final double CLEAR = 30;
    private static final float ERASE = 1.0e6f;
    private static final int HOLD_STEP = 10;
    private static final int LOOK_STEP = 5;
    // Plain mobs farther than this are not held (hundreds of them in 200 blocks), and nobody this deep under is hit.
    private static final double MOB_HOLD = 48;
    private static final double DEEP = 32;
    private static final double VIEW = RADIUS + 220;
    private static final int GROUND_SEARCH = 40;

    public static final int M_OPEN = 0, M_CLOSE = 1, M_GONE = 2;

    private static final class Active {
        final LivingEntity caster;
        final ServerLevel level;
        // The ground he opened it on.
        final Vec3 center;
        final float yaw;
        final Set<LivingEntity> caught = new HashSet<>();
        final Set<LivingEntity> out = new HashSet<>();
        final Map<LivingEntity, Runnable> holds = new HashMap<>();
        // The waits of each one caught as they were a tick ago, and how many techniques they used in here.
        final Map<LivingEntity, Tax> taxes = new HashMap<>();
        final Set<ServerPlayer> told = new HashSet<>();
        int age;
        int column;
        int closeAt = -1;
        boolean cancelled;
        boolean landed;
        ShrineSlices slices;

        Active(LivingEntity caster, ServerLevel level, Vec3 center, float yaw) {
            this.caster = caster;
            this.level = level;
            this.center = center;
            this.yaw = yaw;
        }

        boolean closing() {
            return closeAt >= 0;
        }

        boolean scene() {
            return !closing() && age < T_LAND;
        }
    }

    private static final class Tax {
        int[] before;
        long last;
        int used;
    }

    private static final List<Active> ACTIVE = new ArrayList<>();

    // Every column within RADIUS from the middle out: x and z in 16 bits each.
    private static int[] columns;

    private ShrineOpen() {
    }

    private static int[] columns() {
        if (columns == null) {
            int r = (int) RADIUS;
            // the distance first and then the order they are found in, sorted as plain numbers (objects took 50 ms of the first one's tick)
            int[] found = new int[(2 * r + 1) * (2 * r + 1)];
            long[] order = new long[found.length];
            int n = 0;
            for (int z = -r; z <= r; z++) {
                for (int x = -r; x <= r; x++) {
                    if (x * x + z * z <= r * r) {
                        found[n] = x << 16 | z & 0xFFFF;
                        order[n] = (long) (x * x + z * z) << 32 | n;
                        n++;
                    }
                }
            }
            java.util.Arrays.sort(order, 0, n);
            int[] all = new int[n];
            for (int i = 0; i < n; i++) {
                all[i] = found[(int) order[i]];
            }
            columns = all;
        }
        return columns;
    }

    private static int far(int column) {
        int x = column >> 16, z = (short) column;
        return x * x + z * z;
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        if (pending(caster)) {
            return false;
        }
        ItadoriDomain.giveWay(caster);
        if (VazioRelampago.inDomain(caster)) {
            if (caster instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.shrine_open_domain"), true);
            }
            return false;
        }
        Vec3 center = ground(caster, level);
        float yaw = caster.getYRot();
        LivingEntity target = nearest(caster, level);
        if (target != null) {
            Vec3 to = target.position().subtract(caster.position());
            yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90;
        }
        Active active = new Active(caster, level, center, Mth.wrapDegrees(yaw));
        ACTIVE.add(active);
        PowerData data = caster.getData(ModAttachments.POWER);
        data.busyTicks = T_LAND;
        Vimana.bringDown(caster);
        Freeze.holdLookFree(caster, T_LAND);
        caster.addEffect(new MobEffectInstance(ModEffects.ENRAIZADO, T_LAND, 0, false, false, false));
        Freeze.place(caster, center, active.yaw, 0);
        Freeze.face(caster, active.yaw, 0);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), POSE, false));
        tell(active);
        Tasks.addLasting(age -> tick(active, age), () -> finish(active));
        return true;
    }

    // The floor under him (he may open it from the air), or where he is with nothing below.
    private static Vec3 ground(LivingEntity caster, ServerLevel level) {
        BlockPos.MutableBlockPos p = caster.blockPosition().mutable();
        for (int i = 0; i < GROUND_SEARCH && p.getY() > level.getMinBuildHeight(); i++) {
            p.move(0, -1, 0);
            var shape = level.getBlockState(p).getCollisionShape(level, p);
            if (!shape.isEmpty()) {
                return new Vec3(caster.getX(), p.getY() + shape.max(net.minecraft.core.Direction.Axis.Y), caster.getZ());
            }
        }
        return caster.position();
    }

    private static LivingEntity nearest(LivingEntity caster, ServerLevel level) {
        if (caster instanceof Mob mob && mob.getTarget() != null) {
            return mob.getTarget();
        }
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (LivingEntity v : Combat.inRadius(level, caster.position(), 64, caster)) {
            double d = v.distanceToSqr(caster) * (v.hasData(ModAttachments.POWER) ? 1 : 16);
            if (d > 1 && d < bd && !spared(v)) {
                bd = d;
                best = v;
            }
        }
        return best;
    }

    private static boolean tick(Active active, int age) {
        if (!ACTIVE.contains(active)) {
            return true;
        }
        active.age = age;
        LivingEntity caster = active.caster;
        if (!active.closing()) {
            boolean gone = !caster.isAlive() || caster.isRemoved() || caster.level() != active.level;
            boolean taken = !gone && (InfiniteVoid.insideAny(caster) || ShrineDomain.insideAny(caster) || ItadoriDomain.insideAny(caster));
            if (gone || taken || active.cancelled || age >= T_END && !Fuga.burning(caster)) {
                close(active);
            }
        }
        if (active.closing()) {
            if (age >= active.closeAt + CLOSING) {
                finish(active);
                return true;
            }
            tell(active);
            return false;
        }
        if (age % LOOK_STEP == 0) {
            look(active);
            tell(active);
        }
        if (active.scene()) {
            hold(active);
        }
        if (active.scene()) {
            resist(active);
        }
        active.taxes.keySet().removeIf(v -> !inside(active, v));
        for (LivingEntity v : active.caught) {
            tax(active, v);
        }
        // whoever cannot be touched for a moment (a Kamui) still pays for the technique that did it
        for (LivingEntity v : List.copyOf(active.taxes.keySet())) {
            if (!active.caught.contains(v)) {
                tax(active, v);
            }
        }
        world(active);
        if (age >= T_EAT && age % LOOK_STEP == 0) {
            erase(active);
        }
        if (age == T_JUMP) {
            UltPrep.done(caster);
        }
        if (age == T_ARMS) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), "", false));
        }
        if (age >= T_LAND && !active.landed) {
            land(active);
        }
        if (age > T_LAND && !Fuga.burning(caster)) {
            cut(active, age - T_LAND);
        }
        return false;
    }

    // The game comes back: he is on the ground ahead of the Santuário, and everyone moves.
    private static void land(Active active) {
        active.landed = true;
        LivingEntity caster = active.caster;
        release(active);
        Vec3 dir = Vec3.directionFromRotation(0, active.yaw);
        double x = active.center.x + dir.x * ShrineOpenTimes.POUSO, z = active.center.z + dir.z * ShrineOpenTimes.POUSO;
        for (int up = 0; up <= 24; up++) {
            for (int side = 1; side >= -1; side -= 2) {
                double y = Math.floor(active.center.y) + up * side;
                BlockPos below = BlockPos.containing(x, y - 1, z);
                boolean firm = !active.level.getBlockState(below).getCollisionShape(active.level, below).isEmpty();
                if (firm && active.level.noCollision(caster, caster.getDimensions(caster.getPose()).makeBoundingBox(x, y, z))) {
                    Freeze.place(caster, new Vec3(x, y, z), caster.getYRot(), caster.getXRot());
                    freeCaster(caster);
                    return;
                }
            }
        }
        freeCaster(caster);
    }

    private static void freeCaster(LivingEntity caster) {
        caster.getData(ModAttachments.POWER).busyTicks = 0;
        Freeze.free(caster);
        caster.removeEffect(ModEffects.ENRAIZADO);
        caster.resetFallDistance();
    }

    // Who is within reach now: the new ones are caught, those who got out are free of it.
    private static void look(Active active) {
        Set<LivingEntity> near = new HashSet<>();
        for (LivingEntity v : Combat.inRadius(active.level, active.center, RADIUS, active.caster)) {
            if (v.getY() > active.center.y - DEEP && !elsewhere(v)) {
                near.add(v);
                if (!spared(v) && !active.caught.contains(v)) {
                    catchOne(active, v);
                }
            }
        }
        for (LivingEntity v : List.copyOf(active.caught)) {
            if (near.contains(v) && !spared(v)) {
                continue;
            }
            active.caught.remove(v);
            letGo(active, v);
            if (v instanceof ServerPlayer player && v.isAlive() && !inside(active, v) && active.out.add(v)) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.domain_escaped").withStyle(st -> st.withColor(0xFF6070)), true);
            }
        }
    }

    private static boolean inside(Active active, LivingEntity v) {
        return v.isAlive() && !v.isRemoved() && v.level() == active.level && !elsewhere(v)
                && v.position().subtract(active.center).horizontalDistanceSqr() <= RADIUS * RADIUS;
    }

    // Up in the space of somebody's Domain: not in the same world as the cuts.
    static boolean elsewhere(LivingEntity v) {
        return InfiniteVoid.insideAny(v) || ShrineDomain.insideAny(v) || ItadoriDomain.insideAny(v);
    }

    private static boolean spared(LivingEntity v) {
        return v instanceof Player player && (player.isCreative() || player.isSpectator()) || JjCommon.inSimpleDomain(v);
    }

    private static void catchOne(Active active, LivingEntity v) {
        active.caught.add(v);
        if (!active.scene()) {
            return;
        }
        if (v.hasData(ModAttachments.POWER)) {
            PowerLogic.interrupt(v);
        }
        DomainEscape.caught(v, active, active.center, RADIUS, () -> ACTIVE.contains(active) && active.scene());
        if (v instanceof ServerPlayer player && Stamina.resists(v)) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.shrine_resist").withStyle(st -> st.withColor(0xFF6070)), true);
        }
    }

    private static void hold(Active active) {
        if (active.age <= 1) {
            Destructible.eraseAlong(active.level, active.center, active.center, 40, active.caster);
        }
        for (LivingEntity v : active.caught) {
            boolean plain = !(v instanceof Player) && !(v instanceof SoulBoss) && v.distanceToSqr(active.center) > MOB_HOLD * MOB_HOLD;
            if (!v.isAlive() || v.isRemoved() || plain) {
                continue;
            }
            if (Stamina.resists(v)) {
                letGo(active, v);
            } else if (active.age % HOLD_STEP == 0 || !Freeze.isFrozen(v)) {
                boolean first = !active.holds.containsKey(v);
                Vimana.bringDown(v);
                Runnable old = active.holds.put(v, Freeze.holdLoose(v, HOLD_STEP + 1, spot -> spot));
                if (old != null) {
                    old.run();
                }
                if (first) {
                    Vec3 to = active.center.subtract(v.position());
                    Freeze.face(v, (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90, -4);
                }
            }
        }
    }

    private static void letGo(Active active, LivingEntity v) {
        Runnable held = active.holds.remove(v);
        if (held != null) {
            held.run();
        }
    }

    private static void release(Active active) {
        active.holds.values().forEach(Runnable::run);
        active.holds.clear();
    }

    private static void resist(Active active) {
        double drain = DominioSpec.get(false).acerto().drain();
        for (LivingEntity v : active.caught) {
            if (v.isAlive() && Stamina.resists(v)) {
                Stamina.drain(v, drain / 20.0);
            }
        }
    }

    // The blocks: the clearing round him, the slices of the first cut, then everything from the middle out.
    private static void world(Active active) {
        int age = active.age;
        ServerLevel level = active.level;
        if (age == T_SLICE - 20) {
            active.slices = ShrineSlices.pick(level, active.center, active.yaw);
            if (active.slices != null) {
                active.slices.send(active.told, active.caster.getId());
            }
        }
        if (age > T_SLICE + 1 && active.slices != null) {
            active.slices.take(level, false);
        }
        double reach = age >= T_EAT ? Math.min(RADIUS, ShrineOpenTimes.front(ShrineOpenTimes.at(age))) : age >= T_CLEAR ? CLEAR : 0;
        if (reach <= 0 || !BlockRules.canBreak(level) || !Ruin.pulse(level)) {
            return;
        }
        int[] all = columns();
        int x0 = Mth.floor(active.center.x), z0 = Mth.floor(active.center.z), base = Mth.floor(active.center.y - 0.01);
        while (active.column < all.length && far(all[active.column]) <= reach * reach) {
            int c = all[active.column];
            if (!Ruin.raze(level, x0 + (c >> 16), z0 + (short) c, base)) {
                return;
            }
            active.column++;
        }
    }

    // The sure hits, the Santuário's own rhythm, each one's on their own ticks.
    private static void cut(Active active, int p) {
        // A human's 20 points of life are not in step with what the moves deal, so it is set from the life itself.
        int tier = Tiers.of(active.caster);
        double life = Tiers.playerHealth(tier) / Tiers.damageMultiplier(active.caster) / (1 - Tiers.resistance(tier));
        float cut = (float) (life * CUT_SHARE), clivar = (float) (life * CLIVAR_SHARE);
        int mobs = 0;
        for (LivingEntity v : List.copyOf(active.caught)) {
            if (!v.isAlive() || v.isRemoved() || v.level() != active.level) {
                continue;
            }
            if (Math.floorMod(p + ShrineDomain.cutPhase(v.getId()), CUT_EVERY) == 0) {
                Combat.hurtQuiet(active.caster, v, cut);
            }
            if (Math.floorMod(p + v.getId(), CLIVAR_EVERY) == 0) {
                Combat.hurtQuiet(active.caster, v, clivar);
                Vimana.carved(v);
                // every player is heard, of a crowd of mobs only a couple at a time
                if (v instanceof Player || mobs++ < 2) {
                    MoveSound.loose(active.level, v.position().add(0, 1, 0), ModSounds.SUKUNA_ABERTA_PEGA, 0.8f, MoveSound.vary());
                }
            }
        }
    }

    // A technique used in here: its wait, just set, grows. Read from the waits themselves, so a move that sets its own by
    // hand pays too.
    private static void tax(Active active, LivingEntity v) {
        if (!v.hasData(ModAttachments.POWER)) {
            return;
        }
        PowerData data = v.getData(ModAttachments.POWER);
        Tax t = active.taxes.get(v);
        if (t == null || PowerLogic.sealed(v)) {
            if (t == null) {
                active.taxes.put(v, t = new Tax());
                t.last = data.lastCastTime;
            }
            t.before = data.cooldowns.clone();
            return;
        }
        boolean cast = data.lastCastTime != t.last && !PowerLogic.isBaseAttack(data.lastCastSlot);
        t.last = data.lastCastTime;
        if (cast) {
            t.used++;
        }
        double times = Math.min(TAX_MAX, TAX_FIRST + TAX_MORE * (t.used - 1));
        boolean paid = false;
        for (int i = 0; i < data.cooldowns.length && t.used > 0; i++) {
            if (data.cooldowns[i] > t.before[i] && data.cooldowns[i] < PowerData.SPENT / 2 && !PowerLogic.isBaseAttack(i)) {
                data.cooldowns[i] = (int) Math.round(data.cooldowns[i] * times);
                paid = true;
            }
        }
        t.before = data.cooldowns.clone();
        if (paid && v instanceof ServerPlayer player) {
            PowerLogic.sync(player);
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.shrine_open_tax", String.format(java.util.Locale.ROOT, "%.1f", times))
                    .withStyle(st -> st.withColor(0xFF6070)), true);
        }
    }

    private static boolean erasing;

    // What is being killed right now dies of erase: no loot, nothing for his ult bar.
    public static boolean erasing() {
        return erasing;
    }

    // Everything alive with no soul of its own goes as the dust reaches it, and what else stands on the floor.
    private static void erase(Active active) {
        double reach = Math.min(RADIUS, ShrineOpenTimes.front(ShrineOpenTimes.at(active.age)));
        for (LivingEntity v : List.copyOf(active.caught)) {
            if (v.isAlive() && plain(v) && v.position().subtract(active.center).horizontalDistanceSqr() <= reach * reach) {
                erasing = true;
                try {
                    Combat.hurtQuiet(active.caster, v, ERASE);
                } finally {
                    erasing = false;
                }
            }
        }
        if (!BlockRules.canBreak(active.level)) {
            return;
        }
        AABB box = AABB.ofSize(active.center, reach * 2, RADIUS * 2, reach * 2);
        for (Entity e : active.level.getEntities((Entity) null, box, ShrineOpen::thing)) {
            if (e.getY() > active.center.y - DEEP && !e.isVehicle() && e.position().subtract(active.center).horizontalDistanceSqr() <= reach * reach) {
                e.hurt(active.level.damageSources().explosion(active.caster, active.caster), ERASE);
            }
        }
    }

    private static boolean plain(LivingEntity v) {
        return !(v instanceof Player) && !(v instanceof SoulBoss) && !(v instanceof TrainingDummy)
                && (!v.hasData(ModAttachments.POWER) || Powers.get(v.getData(ModAttachments.POWER).power) == null);
    }

    private static boolean thing(Entity e) {
        return e instanceof ArmorStand || e instanceof HangingEntity || e instanceof VehicleEntity;
    }

    private static void close(Active active) {
        boolean scene = active.scene();
        active.closeAt = active.age;
        release(active);
        LivingEntity caster = active.caster;
        if (caster.isAlive() && !caster.isRemoved()) {
            if (scene) {
                freeCaster(caster);
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), "", false));
            }
            UltPrep.done(caster);
            SkillStop.stop(caster);
            PowerLogic.seal(caster, BURNOUT_TICKS);
            if (caster instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.technique_burnout", BURNOUT_TICKS / 20)
                        .withStyle(st -> st.withColor(0xFF5555)), true);
            }
        }
        if (active.slices != null && active.age > T_SLICE) {
            active.slices.take(active.level, true);
        }
        send(active, M_CLOSE);
    }

    // The middle of its floor once he is back on the ground, or null (his arrow in it, Fuga).
    static Vec3 stage(LivingEntity caster) {
        for (Active a : ACTIVE) {
            if (a.caster == caster && a.landed && !a.closing() && !a.cancelled) {
                return a.center;
            }
        }
        return null;
    }

    // Burnt whole by his own arrow (Fuga.burst): gone at once, and his technique burns out as in any close.
    static void consume(LivingEntity caster) {
        for (Active a : List.copyOf(ACTIVE)) {
            if (a.caster == caster) {
                if (!a.closing()) {
                    close(a);
                }
                finish(a);
            }
        }
    }

    // Over for good, wherever it was.
    private static void finish(Active active) {
        if (!ACTIVE.remove(active)) {
            return;
        }
        boolean scene = active.scene();
        release(active);
        if (scene && active.caster.isAlive()) {
            freeCaster(active.caster);
        }
        if (active.slices != null && active.age > T_SLICE) {
            active.slices.take(active.level, true);
        }
        send(active, M_GONE);
    }

    // Whoever comes near enough to see it learns of it, at the point it is.
    private static void tell(Active active) {
        double far = VIEW * VIEW;
        active.told.removeIf(p -> p.isRemoved() || p.level() != active.level || p.position().distanceToSqr(active.center) > far * 1.2);
        for (ServerPlayer p : active.level.players()) {
            if ((p == active.caster || p.position().distanceToSqr(active.center) <= far) && active.told.add(p)) {
                PacketDistributor.sendToPlayer(p, payload(active, M_OPEN));
                if (active.closing()) {
                    PacketDistributor.sendToPlayer(p, payload(active, M_CLOSE));
                }
            }
        }
    }

    private static void send(Active active, int mode) {
        for (ServerPlayer p : active.told) {
            if (!p.isRemoved()) {
                PacketDistributor.sendToPlayer(p, payload(active, mode));
            }
        }
    }

    private static ModPayloads.SukunaOpen payload(Active active, int mode) {
        return new ModPayloads.SukunaOpen(active.caster.getId(), active.center, mode, Math.round(active.yaw * 10), active.closing() ? active.age - active.closeAt : active.age);
    }

    // ---- hooks ----

    private static boolean pending(LivingEntity caster) {
        for (Active a : ACTIVE) {
            if (a.caster == caster) {
                return true;
            }
        }
        return false;
    }

    // His open Domain stands, from the press until it starts closing (his other moves ask this, the Fuga's version in it).
    public static boolean open(LivingEntity caster) {
        for (Active a : ACTIVE) {
            if (a.caster == caster && !a.closing()) {
                return true;
            }
        }
        return false;
    }

    // Ticks since he came down from the mouth and the cuts began, or -1 without his open Domain (his bot's plan).
    public static int cutting(LivingEntity caster) {
        for (Active a : ACTIVE) {
            if (a.caster == caster && a.landed && !a.closing()) {
                return a.age - T_LAND;
            }
        }
        return -1;
    }

    // Shift+V closes it now: only once he is back on the ground.
    public static boolean pressable(LivingEntity caster) {
        for (Active a : ACTIVE) {
            if (a.caster == caster && a.landed && !a.closing() && !a.cancelled) {
                return true;
            }
        }
        return false;
    }

    // V or Shift+V with it open: closes it (swallowed while the scene plays).
    public static boolean press(LivingEntity caster) {
        for (Active a : ACTIVE) {
            if (a.caster == caster && !a.closing()) {
                if (a.landed && !Fuga.burning(caster)) {
                    a.cancelled = true;
                }
                return true;
            }
        }
        return false;
    }

    // Held by it while its scene plays: no skills, no boss moves.
    public static boolean blocks(LivingEntity entity) {
        for (Active a : ACTIVE) {
            if (a.scene() && a.caster != entity && a.holds.containsKey(entity)) {
                return true;
            }
        }
        return false;
    }

    // Someone else's open Domain has entity in reach.
    public static boolean around(LivingEntity entity) {
        for (Active a : ACTIVE) {
            if (a.caster != entity && !a.closing() && a.level == entity.level() && entity.position().distanceToSqr(a.center) <= RADIUS * RADIUS) {
                return true;
            }
        }
        return false;
    }

    // While the scene plays nothing touches Sukuna, and nobody but him touches those it holds.
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        for (Active a : ACTIVE) {
            if (!a.scene()) {
                continue;
            }
            LivingEntity hurt = event.getEntity();
            if (a.caster == hurt || a.holds.containsKey(hurt) && event.getSource().getEntity() != a.caster) {
                event.setCanceled(true);
                return;
            }
        }
    }

    // Broken from outside: it closes on its next tick.
    public static boolean cancel(LivingEntity caster) {
        boolean any = false;
        for (Active a : ACTIVE) {
            if (a.caster == caster && !a.closing()) {
                a.cancelled = true;
                any = true;
            }
        }
        return any;
    }

    // The arenas move entity on: out of every open Domain, and its own closes.
    public static boolean release(LivingEntity entity) {
        boolean any = cancel(entity);
        for (Active a : ACTIVE) {
            if (a.caught.remove(entity)) {
                letGo(a, entity);
                any = true;
            }
        }
        return any;
    }

    // The one who is caught in closes.
    public static boolean quebra(LivingEntity who) {
        boolean any = false;
        for (Active a : ACTIVE) {
            if (!a.closing() && (a.caster == who || a.caught.contains(who))) {
                a.cancelled = true;
                any = true;
            }
        }
        return any;
    }

    // Gone right now, with no closing (between the rounds of an X1).
    public static void end(LivingEntity caster) {
        for (Active a : List.copyOf(ACTIVE)) {
            if (a.caster == caster) {
                finish(a);
            }
        }
    }

    public static void clear() {
        ACTIVE.clear();
    }
}
