// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.boss.AirCombat;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.skill.ComboSpec;
import com.starkinhon.battlegroundsmod.skill.DashAtaqueSpec;
import com.starkinhon.battlegroundsmod.skill.StaminaSpec;
import com.starkinhon.battlegroundsmod.universe.Flight;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The combat flight (forja db-voo-mobs/combate.html, prévia v2 approved by Stark 2026-11-13: "insanamente perfeito"),
// server side. Attack mode (K) on while flying with the Dragon Ball flight: the player stands up in a fighting stance,
// locked on whoever fights them (the client picks it, client/AirFightClient, and tells the server here), and the base
// attacks turn into their air versions (the blows themselves: combat/AirDuel, remade 2026-12-31):
// - the combo: jab, cross, belly, spinning kick and the end the keys ask for (the long kick, Space up, Shift down);
// - Dash Attack: a long homing ki dash (62 b/s) at the locked target; the client flies it (FlightClient moves the
//   player), its last blocks are AirDuel's cross. Two dashes into each other (the soul's Investida too): the punch
//   exchange across the sky (Goku x Vegeta training);
// - Forte: round the target's back and the long kick, through the guard; in the middle of a combo (2+ hits), the
//   Martelo instead: both fists down, slammed into the ground from any height (crater);
// - Barragem: homing ki balls from both hands while the key is held;
// - guard + click: the grab.
// All of it goes through terrain and buildings, breaking them (Hurl.tunnel, Hurl.bore).
// Guard (held F) against a soul's Investida or Martelo leaves the soul open; ki balls on the guard fly up, and a guard
// raised just in time (the parry window) sends them back homing on the thrower. Ctrl dodges (iframes, see dodge).
public final class AirFight {
    private static final double DT = 0.05;
    // the client tells who it locks on (AirLock); kept while valid
    private static final Map<UUID, Integer> LOCK = new HashMap<>();
    // dashing right now (the soul's Investida reads it for the exchange)
    private static final Map<UUID, Long> DASHING = new HashMap<>();
    // who is in a punch exchange right now (until the game time)
    private static final Map<LivingEntity, Long> EXCHANGE = new HashMap<>();

    public static final int MOVE_DASH = 0, MOVE_STOP = 1, MOVE_EXCHANGE = 2;
    // another player already flies that soul's page (multiplayer): the client leaves it to them for a while
    public static final int MOVE_DENY = 3;

    private AirFight() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                clear(player);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                clear(player);
            }
        });
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {
            if (event.getServer().getTickCount() % 100 == 0) {
                prune();
            }
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> {
            LOCK.clear();
            DASHING.clear();
            EXCHANGE.clear();
            AirDuel.clear();
        });
    }

    // ------------------------------------------------------------------ the lock

    public static boolean validTarget(ServerPlayer player, Entity entity) {
        if (!(entity instanceof LivingEntity living) || !Combat.isTarget(living, player) || !Combat.lockable(living)) {
            return false;
        }
        if (living instanceof Player p && p.isCreative() || com.starkinhon.battlegroundsmod.challenge.ArenaParty.mates(player, living)) {
            return false;
        }
        if (living instanceof SoulBoss soul) {
            return AirCombat.flier(soul);
        }
        return living instanceof Player other && (Flight.flying(other) || Flight.dbPower(other));
    }

    public static void lock(ServerPlayer player, int id) {
        Entity entity = id < 0 ? null : player.level().getEntity(id);
        if (id < 0 || !Flight.dbPower(player) || !validTarget(player, entity)) {
            LOCK.remove(player.getUUID());
        } else {
            LOCK.put(player.getUUID(), id);
            // Locking on a soul from the sky calls it out: it takes the player as its target even past its follow
            // range (a Vegeta on the ground 48 blocks under a flying player never noticed him, so never took off).
            if (Flight.flying(player) && entity instanceof SoulBoss boss && boss.air() != null
                    && boss.isAlive() && boss.getTarget() == null && Combat.isTarget(player, boss)) {
                boss.setTarget(player);
            }
        }
    }

    // Whoever this one fights in the air right now: a player's lock (flying, attack mode on), a flying soul's target.
    public static LivingEntity target(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            Integer id = LOCK.get(player.getUUID());
            if (id == null || !Flight.flying(player) || !CombatMode.in(player)
                    || com.starkinhon.battlegroundsmod.boss.BossFlightLock.airCombatOff(player.level())
                    && !com.starkinhon.battlegroundsmod.intro.Intro.active(player)) {
                return null;
            }
            if (player.level().getEntity(id) instanceof LivingEntity t && Combat.isTarget(t, player)
                    && !(t instanceof Player p && p.isCreative() || com.starkinhon.battlegroundsmod.challenge.ArenaParty.mates(player, t))
                    && t.distanceToSqr(player) < 120 * 120) {  // AirFightClient.KEEP
                return t;
            }
            return null;
        }
        if (entity instanceof SoulBoss boss && AirCombat.flying(boss)) {
            return boss.getTarget();
        }
        return null;
    }

    public static boolean active(LivingEntity entity) {
        return entity instanceof ServerPlayer && target(entity) != null;
    }

    public static boolean dashing(LivingEntity entity) {
        Long until = DASHING.get(entity.getUUID());
        return until != null && until >= entity.level().getGameTime();
    }

    public static boolean exchanging(LivingEntity entity) {
        Long until = EXCHANGE.get(entity);
        return until != null && until >= entity.level().getGameTime();
    }

    // Moves a flying player for the server: the client flies them (FlightClient), so it is told how.
    private static void move(ServerPlayer player, int kind, int target, int ticks) {
        PacketDistributor.sendToPlayer(player, new ModPayloads.AirMove(kind, target, ticks));
    }

    private static Vec3 center(LivingEntity e) {
        return Combat.center(e);
    }

    // ------------------------------------------------------------------ the page's fight on the client

    private static final long SIM_HIT_EVERY = 3;
    private static final long SIM_HIT_BURST = 2 * SIM_HIT_EVERY;

    public static void sim(ServerPlayer player, int id, Vec3 pos, float yaw, int flags) {
        // Server-authoritative AirCombat owns SoulBoss movement in multiplayer.
    }

    public static void simHit(ServerPlayer player, int kind, int id) {
        // Server-authoritative AirCombat owns air-fight damage; payload kept registered for protocol compatibility.
    }

    // ------------------------------------------------------------------ Ctrl: the dodge

    // The client already threw the player aside (0.22 s at 38 b/s); here the 0.34 s with nothing landing on them (the
    // soul's beam passes through too, see AirCombat).
    public static void dodge(ServerPlayer player) {
        // in the middle of someone's combo it is the burst (or catching itself while thrown)
        if (Flight.flying(player) && !Freeze.isFrozen(player) && AirDuel.burst(player)) {
            return;
        }
        if (!Flight.flying(player) || Stun.is(player) || Freeze.isFrozen(player)) {
            return;
        }
        PowerData data = player.getData(ModAttachments.POWER);
        long now = player.level().getGameTime();
        if (now - data.airDodgeAt < 10) {
            return;
        }
        data.airDodgeAt = now;
        Intangible.shield(player, 7);
        Fx.sound(Combat.level(player), player.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.7f, 1.8f);
    }

    // In the combat flight (a player flying, a soul fighting in the air): the fast techniques thrown at them go straight
    // after the throw (the aim helps only when they leave the hand), so the dodge (Ctrl) works. Stark 2026-12-02: the
    // homing ones like the Big Bang made the dodge useless in the air. The slow ones (Genki Dama, Supernova, Death Ball,
    // Hakai) keep turning.
    public static boolean straightAt(LivingEntity target) {
        if (target instanceof Player player) {
            return Flight.flying(player);
        }
        return target instanceof SoulBoss boss && AirCombat.flying(boss);
    }

    public static boolean dodging(LivingEntity entity) {
        return entity instanceof Player && entity.level().getGameTime() - entity.getData(ModAttachments.POWER).airDodgeAt <= 7;
    }

    // ------------------------------------------------------------------ the Dash Attack: the ki dash

    public static boolean dash(LivingEntity attacker, ServerLevel level) {
        LivingEntity target = target(attacker);
        if (!(attacker instanceof ServerPlayer player) || target == null) {
            return false;
        }
        PowerData data = attacker.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        int ticks = 36;
        data.busyTicks = ticks + 1;
        DASHING.put(player.getUUID(), level.getGameTime() + ticks);
        move(player, MOVE_DASH, target.getId(), ticks);
        SubCommon.pose(player, "ar.arrancada");
        Fx.sound(level, player.position(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1.2f, 0.6f);
        DbCommon.screen(level, center(player), 4);
        // The soul rolls its Zanzoken once, the first time the dash gets within 5 blocks. It used to be one flag for
        // "rolled" and "dodged": the 85% of rolls that kept it there still blocked the hit, so the dash circled the soul
        // for its whole 1.8 s and never landed (Stark's video 2026-12-02: "o rush bugado").
        boolean[] rolled = {false};
        Vec3[] prevA = {center(player)};
        Vec3[] prevT = {center(target)};
        // The soul answers half of the dashes with its own: they meet halfway, the exchange (a third was too rare with
        // its techniques taking turns, Stark 2026-12-02: "nunca mais rolou aquele clashzinho").
        if (target instanceof SoulBoss boss && boss.air() != null && level.random.nextDouble() < 0.5) {
            boss.air().answerDash(player);
        }
        Tasks.add(age -> {
            if (!player.isAlive() || data.interrupts != interrupts || !Stun.canAttack(player) || !target.isAlive() || exchanging(player)) {
                end(player, data);
                return true;
            }
            Vec3 curA = center(player);
            Vec3 curT = center(target);
            double dist = curA.distanceTo(curT);
            double segDist = segmentDistance(prevA[0], curA, prevT[0], curT);
            double closing = curA.subtract(prevA[0]).subtract(curT.subtract(prevT[0])).length();
            prevA[0] = curA;
            prevT[0] = curT;
            PunchFx.follow(level, PunchFx.TRAIL, player, curT.subtract(curA).normalize(), Melee.fistColor(player), 0);
            // Both on the boost into each other: the exchange (PvE with a rushing boss, or PvP with another dashing player).
            if ((dist < 10 || segDist < 10) && ((target instanceof SoulBoss boss && boss.air() != null && boss.air().rushingAt(player)) || dashing(target))) {
                end(player, data);
                exchange(level, player, target);
                return true;
            }
            if (!rolled[0] && dist < 5 && target instanceof SoulBoss boss && boss.air() != null) {
                rolled[0] = true;
                if (level.random.nextDouble() < 0.15 && boss.air().zanzoken(player)) {
                    end(player, data);
                    return true;
                }
            }
            // its last blocks are the cross itself, along AirDuel's path until the fist touches
            if (dist < 6.5 || segDist <= 2.6 + Math.min(3.0, closing * 0.65)) {
                end(player, data);
                AirDuel.opener(player, target, 0, 1);
                return true;
            }
            if (age >= ticks) {
                end(player, data);
                return true;
            }
            return false;
        });
        return true;
    }

    private static double segmentDistance(Vec3 a0, Vec3 a1, Vec3 b0, Vec3 b1) {
        Vec3 r0 = a0.subtract(b0);
        Vec3 dr = a1.subtract(a0).subtract(b1.subtract(b0));
        double lenSq = dr.lengthSqr();
        double s = lenSq < 1.0E-6 ? 0 : Mth.clamp(-r0.dot(dr) / lenSq, 0, 1);
        return r0.add(dr.scale(s)).length();
    }

    private static void end(ServerPlayer player, PowerData data) {
        data.busyTicks = 0;
        DASHING.remove(player.getUUID());
        move(player, MOVE_STOP, -1, 0);
    }

    // ------------------------------------------------------------------ Forte: behind, or the Martelo

    public static boolean strong(LivingEntity attacker, ServerLevel level) {
        LivingEntity target = target(attacker);
        if (!(attacker instanceof ServerPlayer player) || target == null || player.distanceTo(target) > 14) {
            return false;
        }
        if (UltPrep.blocks(player, target)) {
            return false;
        }
        if (AirDuel.hitsTaken(target) >= 2 && !AirDuel.thrown(target)) {
            return AirDuel.attack(player, target, AirPath.Move.MARTELO, new AirDuel.How(true, false, true, false, 0, 0, 1.4f));
        }
        return AirDuel.around(player, target, 0, 1.2f);
    }

    // A grab that throws to the ground, used in the air: true when the caster flies and the target is off the ground.
    public static boolean slamsDown(LivingEntity caster, LivingEntity target) {
        boolean flies = caster instanceof ServerPlayer p ? Flight.flying(p) : caster instanceof SoulBoss b && AirCombat.flying(b);
        if (!flies || !(target.level() instanceof ServerLevel level)) {
            return false;
        }
        return target.getY() - DbCommon.groundY(level, target.position()) > 2.5;
    }

    // Straight down into the ground from any height (the Martelo, the grabs that throw to the ground): it lands in a
    // crater, takes a second blow and a player stops flying.
    public static void slam(ServerLevel level, LivingEntity attacker, LivingEntity target) {
        Stun.apply(target, 60);
        if (target instanceof SoulBoss boss && boss.air() != null && AirCombat.flying(boss)) {
            boss.air().slammed();
        } else {
            throwAway(target, new Vec3(0, -42, 0), 40, true);
        }
        int[] age = {0};
        Tasks.add(a -> {
            age[0]++;
            if (!target.isAlive() || target.level() != level || age[0] > 100) {
                return true;
            }
            double above = target.getY() - DbCommon.groundY(level, target.position());
            if (age[0] < 2 || !(target.onGround() || above < 0.6)) {
                if (!(target instanceof Player)) {
                    target.setDeltaMovement(target.getDeltaMovement().x * 0.5, -2.1, target.getDeltaMovement().z * 0.5);
                    target.hurtMarked = true;
                }
                return false;
            }
            Vec3 feet = target.position();
            if (target instanceof ServerPlayer player && player.getAbilities().flying) {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
            DbCommon.hit(level, feet.add(0, 0.3, 0), 1.3f, Db.WHITE);
            DbCommon.screen(level, feet, 4);
            DbCommon.bigCrater(level, feet.add(0, -0.5, 0), 3.5, 2, 4);
            SubCommon.sound(level, feet, SoundEvents.GENERIC_EXPLODE.value(), 1.3f, 0.8f);
            Combat.hurtBasic(attacker, target, 14);
            Stun.apply(target, 25);
            return true;
        });
    }

    // ------------------------------------------------------------------ Barragem: homing ki balls

    public static boolean barrage(LivingEntity attacker, ServerLevel level) {
        LivingEntity target = target(attacker);
        if (!(attacker instanceof ServerPlayer player) || target == null) {
            return false;
        }
        PowerData data = player.getData(ModAttachments.POWER);
        int interrupts = data.interrupts;
        int color = Melee.fistColor(player);
        // the Barragem's share of what it paid before (Combat.BARRAGE_SCALE), like the fists' and the sword's
        float damage = 2.6f * Melee.multiplier(player) * Combat.BARRAGE_SCALE;
        data.busyTicks = 14;
        int[] shots = {0};
        Tasks.add(age -> {
            if (!player.isAlive() || data.interrupts != interrupts || Stun.real(player) || !target.isAlive()) {
                SubCommon.pose(player, "");
                return true;
            }
            boolean holding = age < 12 || data.attackHeld && age < 70;
            if (!holding) {
                SubCommon.pose(player, "");
                data.busyTicks = 2;
                return true;
            }
            data.busyTicks = 3;
            // a ball every 0.13 s, the hands taking turns (2 and 3 ticks)
            if (age >= shots[0] * 2.6) {
                boolean right = shots[0] % 2 == 0;
                SubCommon.pose(player, right ? "voo.ki_d" : "voo.ki_e");
                Vec3 look = center(target).subtract(player.getEyePosition()).normalize();
                Vec3 side = look.cross(new Vec3(0, 1, 0));
                side = side.lengthSqr() < 1.0E-4 ? Vec3.ZERO : side.normalize().scale(right ? 0.38 : -0.38);
                Vec3 from = player.getEyePosition().add(0, -0.45, 0).add(side).add(look.scale(0.6));
                // a small spread and a quick turn (at 0.35 / 4.5 rad/s they scattered wide, Stark's first play)
                Vec3 jitter = new Vec3(level.random.nextGaussian(), level.random.nextGaussian() * 0.6, level.random.nextGaussian()).scale(0.07);
                kiBall(level, player, from, center(target).subtract(from).normalize().add(jitter).normalize(), target, color, 46, 9, damage, false);
                shots[0]++;
            }
            return false;
        });
        return true;
    }

    // blocks of wall a ki ball goes through before it blows up
    private static final double KI_DEPTH = 10;

    // One homing ki ball, flown by the server tick by tick (drawn as the trailed KI_BALL stream). On a guard it flies
    // up; on a guard raised in time (the parry) it turns round, homing on its owner, faster and harder.
    public static void kiBall(ServerLevel level, LivingEntity owner, Vec3 from, Vec3 dir, LivingEntity target, int color, double speed,
            double turn, float damage, boolean reflected) {
        int id = SubNet.newId();
        Vec3[] pos = {from};
        Vec3[] vel = {dir.normalize().scale(speed)};
        boolean[] deflected = {false};
        double[] depth = {0};
        SubCommon.sound(level, from, SoundEvents.FIRECHARGE_USE, 0.5f, 1.8f);
        Tasks.add(age -> {
            if (!owner.isAlive() && !reflected) {
                SubNet.send(level, SubNet.KI_BALL, id, pos[0], Vec3.ZERO, 0, color, 1);
                return true;
            }
            // aimed when thrown; only the parried one (sent back on its thrower) keeps homing
            if (!deflected[0] && target.isAlive() && age > 1 && (reflected || !straightAt(target))) {
                Vec3 want = center(target).subtract(pos[0]);
                double l = want.length();
                if (l > 1.0E-3) {
                    Vec3 vd = vel[0].normalize();
                    Vec3 td = want.scale(1 / l);
                    double ang = Math.acos(Mth.clamp(vd.dot(td), -1, 1));
                    double step = turn * DT;
                    if (ang > 1.0E-4) {
                        vd = vd.lerp(td, Math.min(1, step / ang)).normalize();
                    }
                    vel[0] = vd.scale(speed);
                }
            }
            Vec3 a = pos[0];
            Vec3 b = a.add(vel[0].scale(DT));
            var block = level.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
            boolean wall = block.getType() != HitResult.Type.MISS;
            if (wall && depth[0] < KI_DEPTH && Hurl.bore(level, owner, block.getLocation(), b)) {
                // it bores a tunnel through what it can break, up to its depth
                depth[0] += Math.max(0.5, block.getLocation().distanceTo(b));
                if (age % 2 == 0) {
                    DbCommon.hit(level, block.getLocation(), 0.35f, color);
                }
                wall = false;
            }
            Vec3 end = wall ? block.getLocation() : b;
            pos[0] = end;
            if (age > 60 || wall) {
                SubNet.send(level, SubNet.KI_BALL, id, end, Vec3.ZERO, 0.22f, color + 16 * 2, 1);
                DbCommon.hit(level, end, 0.35f, color);
                return true;
            }
            if (!deflected[0]) {
                for (LivingEntity e : Combat.alongLine(level, a, end, 0.55, owner)) {
                    if (dodging(e) || Intangible.untouchableBy(e, owner)) {
                        continue;
                    }
                    Defense.Result guard = Defense.check(e, owner);
                    if (guard == Defense.Result.PARRY && !reflected) {
                        // back to the thrower, homing
                        SubNet.send(level, SubNet.KI_BALL, id, end, Vec3.ZERO, 0, color, 1);
                        DbCommon.hit(level, end, 0.6f, Db.WHITE);
                        SubCommon.sound(level, end, SoundEvents.ANVIL_LAND, 0.6f, 1.9f);
                        if (e instanceof ServerPlayer p) {
                            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.soulsbattlegrounds.air_reflect"), true);
                        }
                        kiBall(level, e, end, owner.position().add(0, 1, 0).subtract(end), owner, Melee.lighter(color), 54, 10, damage * 2.2f, true);
                        return true;
                    }
                    if (guard == Defense.Result.BLOCK) {
                        deflected[0] = true;
                        vel[0] = new Vec3(vel[0].x * 0.25, speed * 0.8, vel[0].z * 0.25);
                        DbCommon.hit(level, end, 0.4f, color);
                        SubCommon.sound(level, end, SoundEvents.SHIELD_BLOCK, 0.8f, 1.4f);
                        break;
                    }
                    if (Combat.hurtMagic(owner, e, damage)) {
                        Vec3 push = vel[0].normalize();
                        throwAway(e, push.scale(reflected ? 8 : 2.5), reflected ? 6 : 2);
                        if (reflected) {
                            Stun.apply(e, 12);
                        }
                    }
                    SubNet.send(level, SubNet.KI_BALL, id, end, Vec3.ZERO, 0.22f, color + 16 * 2, 1);
                    DbCommon.hit(level, end, reflected ? 0.8f : 0.4f, color);
                    SubCommon.sound(level, end, SoundEvents.FIREWORK_ROCKET_BLAST, 0.6f, 1.6f);
                    return true;
                }
            }
            SubNet.send(level, SubNet.KI_BALL, id, end, Vec3.ZERO, reflected ? 0.3f : 0.22f, color + 16 * 2, 0);
            return false;
        });
    }

    // ------------------------------------------------------------------ the combo in the air

    // A combo punch at someone in the air a bit too far: the lunge (34 b/s) instead of the walk.
    public static boolean lunge(LivingEntity attacker, LivingEntity target) {
        if (!(attacker instanceof ServerPlayer player) || !active(player) || target == null) {
            return false;
        }
        double d = player.distanceTo(target);
        if (d <= 2.2 || d > 9) {
            return false;
        }
        Vec3 dir = center(target).subtract(center(player)).normalize();
        int ticks = (int) Mth.clamp(Math.round((d - 1.8) / (34 * DT)), 1, 6);
        AirCombat.knock(player, dir.scale(34), ticks, false);
        return true;
    }

    // ------------------------------------------------------------------ the guard against the soul's big blows

    // A blow (Investida, Martelo) landing on a raised guard: chip damage only and the attacker is left open (stunned,
    // pushed back). True when it was guarded.
    public static boolean guardPunish(ServerLevel level, LivingEntity target, LivingEntity attacker, String what) {
        if (Defense.check(target, attacker) == Defense.Result.NONE) {
            return false;
        }
        Vec3 away = attacker.position().subtract(target.position());
        away = away.lengthSqr() < 1.0E-4 ? Combat.flatLook(target).scale(-1) : away.normalize();
        Vec3 c = center(target).add(away.scale(0.6));
        DbCommon.hit(level, c, 0.9f, Db.WHITE);
        DbCommon.screen(level, c, 4);
        SubCommon.sound(level, c, SoundEvents.SHIELD_BLOCK, 1.2f, 0.7f);
        SubCommon.sound(level, c, SoundEvents.ANVIL_LAND, 0.5f, 1.6f);
        Stun.apply(attacker, 24);
        throwAway(attacker, away.scale(7), 8);
        throwAway(target, away.scale(-3), 3);
        if (target instanceof ServerPlayer p) {
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.soulsbattlegrounds.air_guard_" + what), true);
        }
        return true;
    }

    // ------------------------------------------------------------------ the punch exchange

    public static void exchange(ServerLevel level, LivingEntity a, LivingEntity b) {
        AirDuel.exchange(level, a, b);
    }

    // AirDuel flies the two from clash to clash: the players in it see it from the page's exchange camera.
    static void exchangeStarted(LivingEntity a, LivingEntity b, int ticks) {
        long until = a.level().getGameTime() + ticks;
        EXCHANGE.put(a, until);
        EXCHANGE.put(b, until);
        if (a instanceof ServerPlayer pa) {
            move(pa, MOVE_EXCHANGE, b.getId(), ticks);
        }
        if (b instanceof ServerPlayer pb) {
            move(pb, MOVE_EXCHANGE, a.getId(), ticks);
        }
    }

    static void exchangeEnded(LivingEntity a, LivingEntity b) {
        EXCHANGE.remove(a);
        EXCHANGE.remove(b);
        if (a instanceof ServerPlayer pa) {
            move(pa, MOVE_EXCHANGE, -1, 0);
        }
        if (b instanceof ServerPlayer pb) {
            move(pb, MOVE_EXCHANGE, -1, 0);
        }
    }

    static int colorOf(LivingEntity e) {
        if (e instanceof SoulBoss boss && boss.air() != null) {
            return boss.air().kiColor();
        }
        return Db.WHITE;
    }

    // ------------------------------------------------------------------ throwing

    public static void throwAway(LivingEntity target, Vec3 velocity, int ticks) {
        throwAway(target, velocity, ticks, false);
    }

    // Throws anyone at `velocity` (blocks per second): a flying player through their client, a flying soul through its
    // AirCombat, anyone else pushed.
    public static void throwAway(LivingEntity target, Vec3 velocity, int ticks, boolean slam) {
        throwAway(target, velocity, ticks, slam, AirCombat.DRAG);
    }

    // drag: how fast the throw dies out (per second).
    public static void throwAway(LivingEntity target, Vec3 velocity, int ticks, boolean slam, float drag) {
        if (target instanceof SoulBoss boss && boss.air() != null && AirCombat.flying(boss)) {
            boss.air().thrown(velocity, ticks, drag);
            return;
        }
        AirCombat.knock(target, velocity, ticks, slam, drag);
    }

    public static void clear(ServerPlayer player) {
        LOCK.remove(player.getUUID());
        DASHING.remove(player.getUUID());
        EXCHANGE.remove(player);
        AirDuel.forget(player);
        if (player.isInvisible()) {
            player.setInvisible(false);
        }
        player.getData(ModAttachments.POWER).busyTicks = 0;
    }

    public static void prune() {
        EXCHANGE.keySet().removeIf(e -> e.isRemoved() || !e.isAlive() || !exchanging(e));
        DASHING.entrySet().removeIf(e -> e.getValue() < 0);
    }

    public static void resetStatics() {
        LOCK.clear();
        DASHING.clear();
        EXCHANGE.clear();
        AirDuel.clear();
    }
}
