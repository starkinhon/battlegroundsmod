// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sukuna;

import java.util.HashSet;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.clash.Clash;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModEffects;
import com.starkinhon.battlegroundsmod.combat.AshKill;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Sukuna's Fuga (■開, key C), ported from the 3D preview Stark approved (forja/sukuna-fuga: v25 formation, v27 "nível
// cinema" shot and burst). The caster stands rooted while the fire gathers into the ball, becomes the arrow and is drawn
// like a bow (the timeline is the preview's at its 1x speed: one preview tick = SLOW game ticks, the bow draw stretched
// DRAW_X times). Stark (2026-12-04, card "Carrega e solta onde mirar"): no stunned target any more. C starts it (the
// formation with the cinema camera, client/fx/FugaCinema), in the bow the camera comes back to aim, and C again lets it go
// (HOLD_MAX at most, then it goes by itself). A strong hit or a stun cuts it off and spends part of the cooldown.
// The arrow flies where he aims, faster and faster, tearing a burning furrow in the ground under it, and bursts into a
// giant dome of fire that opens a crater and turns into a fire tornado.
// While it forms, everything within DARK_RADIUS blocks goes dark (client/fx/FugaRenderer). Visuals are all client side;
// this class only times it, flies the arrow and does the damage and the blocks.
public final class Fuga {
    public static final String SKILL = "sukuna.fuga";
    // The preview's timeline in game ticks (poses and track: tools/poses/divinas/sukuna.js). The bow is
    // drawn and ready at FIRE_TICK: from there it waits for the second press, HOLD_MAX at most.
    public static final int FIRE_TICK = 228;
    public static final int HOLD_MAX = 80;
    public static final int LENGTH = 372;
    // The flight (v27): the preview's arrow covers 44 blocks in 28 game ticks along u^1.25; the same curve goes on to RANGE.
    private static final double FLY_BLOCKS = 44, FLY_TICKS = 28, FLY_POW = 1.25;
    private static final double RANGE = 96;
    // Whoever is in the crosshair when he starts answers his "Arme-se" with a shocked "!?".
    private static final double TARGET_RANGE = 64;
    private static final int ANSWER_TICK = 26;
    // A cut-off charge keeps this share of the cooldown it had (Stark: "gasta parte da recarga").
    private static final double CUT_COOLDOWN = 0.4;
    // Where the arrow's tip sits at the release, in the caster's own frame (facing +z, feet at 0): the right fist from the
    // baked pose, plus the preview's offsets along the aim (0.08 out of the fist, the arrow 1.35 past it).
    private static final Vec3 TIP_LOCAL = new Vec3(-0.024, 1.142, 0.794 + 0.08 + 1.35);
    // The burst: full damage at the middle, EDGE at RADIUS (the v27 crater, 22 blocks); everyone within FIRE_RADIUS (the
    // dome, 26, and its tongues) catches fire, and whoever dies burning from it is charred like the Katon's.
    private static final double RADIUS = 22, FIRE_RADIUS = 30;
    private static final float DAMAGE_CENTER = 150, DAMAGE_EDGE = 45;
    private static final int BURN_SECONDS = 8;
    // The v27 crater (blocks, Ruin.bowl) and the furrow under the arrow (only where it flies this close to the ground).
    public static final double CRATER_R = 22, CRATER_DEPTH = 9;
    public static final double TRENCH_ABOVE = 3.5, TRENCH_FROM = 3;
    // The fire tornado that climbs out of the dome (preview: from 34 to 178 preview ticks after the hit): whoever stands in
    // the crater while it turns keeps catching fire.
    private static final int TORNADO_FROM = 68, TORNADO_TO = 300;
    private static final double TORNADO_R = 15;
    // Who is burning from a Fuga, until when (game time): a death by fire then turns them to ash.
    private static final java.util.Map<LivingEntity, Long> BURNING = new java.util.WeakHashMap<>();
    public static final double DARK_RADIUS = 70;

    // Phases sent to the clients (ModPayloads.FugaFx).
    // ERASED: the arrow was pulverized in flight (the hakaizinho): it is gone, wherever it was.
    public static final int START = 0, SHOT = 1, HIT = 2, STOP = 3, ERASED = 4;

    // A charge waiting for its second press: which key started it (a stolen Fuga can sit on another key) and whether it
    // was pressed again (a press before the bow is ready lets it go the moment it is).
    private static final class Hold {
        int slot = -1;
        boolean released;
    }

    private static final java.util.Map<LivingEntity, Hold> HOLDS = new java.util.WeakHashMap<>();

    private Fuga() {
    }

    // Whether this one is charging a Fuga (from the start until the arrow goes): nobody teleports to it meanwhile
    // (Movement.teleport, Stark 2026-12-06).
    public static boolean charging(LivingEntity who) {
        return HOLDS.containsKey(who);
    }

    // PowerLogic.tryUse, right after the move started: the key it was started with is the one that lets it go.
    public static void bind(LivingEntity caster, int slot) {
        Hold h = HOLDS.get(caster);
        if (h != null && h.slot < 0) {
            h.slot = slot;
        }
    }

    // PowerLogic.tryUse, before anything else: the same key again while the arrow is forming lets it go. True when the
    // press was taken (no new move, no cooldown message).
    public static boolean press(LivingEntity caster, int slot) {
        Hold h = HOLDS.get(caster);
        if (h == null || (h.slot >= 0 && h.slot != slot)) {
            return false;
        }
        h.released = true;
        return true;
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        PowerData data = caster.getData(ModAttachments.POWER);
        // A bot or boss shoots at its own target (it has no second press): the one it fights, else what it looks at.
        LivingEntity seen = Combat.raycastTarget(caster, TARGET_RANGE);
        if (caster instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() != null && Combat.isTarget(mob.getTarget(), caster)
                && mob.getTarget().distanceTo(caster) <= RANGE) {
            seen = mob.getTarget();
        }
        LivingEntity answer = seen;
        boolean bot = !(caster instanceof net.minecraft.server.level.ServerPlayer);
        com.starkinhon.battlegroundsmod.boss.BossFalas.line(caster, "fala.soulsbattlegrounds.sukuna.fuga", com.starkinhon.battlegroundsmod.boss.BossFalas.colors(com.starkinhon.battlegroundsmod.power.powers.Sukuna.ID));
        String power = data.power;
        int interrupts = data.interrupts;
        int longest = FIRE_TICK + HOLD_MAX;
        data.busyTicks = longest + 6;
        // Rooted while the arrow forms (he can still turn to aim), free again right after the release.
        caster.addEffect(new MobEffectInstance(ModEffects.ENRAIZADO, longest + 4, 0, false, false, false));
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), SKILL, false));
        send(caster, START, caster.position(), caster.getLookAngle());
        MoveSound.own(level, Combat.center(caster), ModSounds.SUKUNA_FUGA_ABRE);
        // The fire's voice while it forms: the ribbons, the ball taking them in, the bow being drawn, the wait. It dies away
        // with the release or the cut.
        int voice = MoveSound.held(level, Combat.center(caster), ModSounds.SUKUNA_FUGA_CARGA, 1);
        Hold hold = new Hold();
        HOLDS.put(caster, hold);
        java.util.ArrayDeque<Vec3> track = new java.util.ArrayDeque<>();
        Tasks.add(tick -> {
            PowerData now = caster.getData(ModAttachments.POWER);
            if (!caster.isAlive() || caster.isRemoved() || !power.equals(now.power) || now.interrupts != interrupts) {
                HOLDS.remove(caster);
                MoveSound.release(level, voice);
                caster.removeEffect(ModEffects.ENRAIZADO);
                send(caster, STOP, caster.position(), Vec3.ZERO);
                if (caster.isAlive() && power.equals(now.power) && now.interrupts != interrupts) {
                    cutCooldown(caster, now, hold.slot);
                }
                return true;
            }
            if (tick == ANSWER_TICK && answer != null && answer.isAlive() && !answer.isRemoved() && Combat.isTarget(answer, caster)) {
                com.starkinhon.battlegroundsmod.boss.BossFalas.line(answer, "fala.soulsbattlegrounds.sukuna.fuga_resposta",
                        com.starkinhon.battlegroundsmod.boss.BossFalas.colors(answer.getData(ModAttachments.POWER).power));
            }
            if (bot && answer != null && answer.isAlive() && !answer.isRemoved()) {
                // a bot keeps turned to its target while it charges (the arrow is drawn the way it faces) and keeps
                // track of how it moves, to shoot where it will be
                face(caster, answer);
                track.addLast(answer.position());
                if (track.size() > 6) {
                    track.removeFirst();
                }
            }
            if (tick < FIRE_TICK) {
                return false;
            }
            if (!bot && !hold.released && tick < longest) {
                // Drawn and waiting: the prompt and how long it still holds.
                if ((tick - FIRE_TICK) % 4 == 0) {
                    prompt((net.minecraft.server.level.ServerPlayer) caster, longest - tick, hold.slot);
                }
                return false;
            }
            HOLDS.remove(caster);
            MoveSound.release(level, voice);
            caster.removeEffect(ModEffects.ENRAIZADO);
            now.busyTicks = Math.min(now.busyTicks, 6);
            if (!bot) {
                ((net.minecraft.server.level.ServerPlayer) caster).displayClientMessage(net.minecraft.network.chat.Component.empty(), true);
            }
            // the bow pose waiting at its "soltar" mark plays the loose
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster,
                    new ModPayloads.PlaySkillAnimation(caster.getId(), ModPayloads.PlaySkillAnimation.RELEASE, false));
            Vec3 aimAt = bot && answer != null && answer.isAlive() && !answer.isRemoved() ? lead(caster, answer, track) : null;
            shoot(caster, level, aimAt);
            return true;
        });
        return true;
    }

    // Turns a bot to its target, a few degrees a tick (it does not snap round).
    private static void face(LivingEntity caster, LivingEntity target) {
        Vec3 to = target.position().subtract(caster.position());
        float want = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90;
        float yaw = caster.getYHeadRot() + Mth.clamp(Mth.wrapDegrees(want - caster.getYHeadRot()), -12, 12);
        caster.setYRot(yaw);
        caster.setYHeadRot(yaw);
        caster.setYBodyRot(yaw);
    }

    // Where a bot shoots: the target's middle plus how it has been moving (the last ticks) times the arrow's time to get there.
    private static Vec3 lead(LivingEntity caster, LivingEntity target, java.util.ArrayDeque<Vec3> track) {
        Vec3 at = Combat.center(target);
        if (track.size() < 2) {
            return at;
        }
        Vec3 v = track.peekLast().subtract(track.peekFirst()).scale(1.0 / (track.size() - 1));
        double d = at.distanceTo(caster.getEyePosition());
        double ticks = FLY_TICKS * Math.pow(Math.min(d, RANGE) / FLY_BLOCKS, 1 / FLY_POW);
        return at.add(v.x * ticks, 0, v.z * ticks);
    }

    // "Aperte C pra soltar" with what is left of the hold as a bar (the preview's prompt).
    private static void prompt(net.minecraft.server.level.ServerPlayer player, int left, int slot) {
        int bars = Mth.clamp(Math.round(10f * left / HOLD_MAX), 0, 10);
        net.minecraft.network.chat.MutableComponent bar = net.minecraft.network.chat.Component.literal("▮".repeat(bars)).withStyle(st -> st.withColor(0xFF8A30))
                .append(net.minecraft.network.chat.Component.literal("▮".repeat(10 - bars)).withStyle(st -> st.withColor(0x3A1510)));
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.soulsbattlegrounds.fuga_soltar",
                net.minecraft.network.chat.Component.keybind(key(player, slot)).withStyle(st -> st.withColor(0xFFB347)), bar), true);
    }

    // The key name of a skill slot (the HUD's): C unless the Fuga sits on another key.
    private static String key(LivingEntity caster, int slot) {
        com.starkinhon.battlegroundsmod.power.Power power = com.starkinhon.battlegroundsmod.power.Powers.get(caster.getData(ModAttachments.POWER).power);
        int k = power == null || slot < 0 ? 2 : power.slotKey(slot);
        String[] names = {"ability_1", "ability_2", "ability_3", "ultimate", "ability_4"};
        return "key.soulsbattlegrounds." + names[Mth.clamp(k, 0, 4)];
    }

    // Cut off by a strong hit or a stun: the cooldown it set is only partly spent.
    private static void cutCooldown(LivingEntity caster, PowerData data, int slot) {
        int s = slot < 0 ? 2 : slot;
        if (s >= data.cooldowns.length) {
            return;
        }
        data.cooldowns[s] = (int) Math.round(data.cooldowns[s] * CUT_COOLDOWN);
        if (caster instanceof net.minecraft.server.level.ServerPlayer player) {
            com.starkinhon.battlegroundsmod.power.PowerLogic.sync(player);
        }
    }

    // The release: the arrow flies where he aims (a bot: at its target), stopped by the first body or block on its way.
    // Where it flies close to the ground it tears a furrow under it (real blocks, opened with its tip).
    private static void shoot(LivingEntity caster, ServerLevel level, Vec3 botAim) {
        float yaw = caster.getYHeadRot();
        Vec3 tip = caster.position().add(TIP_LOCAL.yRot(-yaw * Mth.DEG_TO_RAD));
        Vec3 eye = caster.getEyePosition();
        Vec3 aimEnd = eye.add(caster.getLookAngle().scale(RANGE));
        var sight = level.clip(new ClipContext(eye, aimEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        Vec3 aim = botAim != null ? botAim : sight.getType() == HitResult.Type.MISS ? aimEnd : sight.getLocation();
        Vec3 dir = aim.subtract(tip);
        dir = dir.lengthSqr() < 1.0E-4 ? caster.getLookAngle() : dir.normalize();
        Vec3 way = dir;
        send(caster, SHOT, tip, way);
        MoveSound.loose(level, tip, ModSounds.SUKUNA_FUGA_SOLTA);
        // Clash de poderes (Stark 2026-11-21): the clients fly the arrow, so they also stop it and move it with the
        // clash (client/fx/ClashFx); erased by the clash, it ends with no burst of its own. Pulverized by a hakaizinho
        // (Stark 2026-12-03), the clients drop the arrow and its darkness fades.
        Destructible.Attack arrow = Destructible.trackClash(level, caster, tip, 0.9, () -> send(caster, ERASED, tip, Vec3.ZERO))
                .hakai().clash(Clash.DIVINA_TECNICA, 0xFF5A1E, 18f);
        java.util.Set<Long> dug = new HashSet<>();
        Tasks.add(tick -> {
            if (arrow.gone()) {
                return true;
            }
            double a = flown(tick - 1), b = flown(tick);
            boolean last = b >= RANGE;
            b = Math.min(b, RANGE);
            Vec3 from = tip.add(way.scale(a)), to = tip.add(way.scale(b));
            var wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
            Vec3 end = wall.getType() == HitResult.Type.MISS ? to : wall.getLocation();
            LivingEntity body = Combat.alongLine(level, from, end, 0.7, caster).stream()
                    .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(from))).orElse(null);
            // Gilgamesh's ship is a body in the way too (Stark 2026-12-28: the arrow went through it): it goes down with it.
            Vimana ship = Vimana.onLine(level, from, body != null ? Combat.center(body) : end, 0.7, caster);
            if (ship != null) {
                Vec3 at = ship.crossed(from, body != null ? Combat.center(body) : end, 0.7);
                arrow.move(at);
                arrow.end();
                explode(caster, level, at, way);
                ship.bringDown();
                return true;
            }
            arrow.move(end);
            furrow(level, tip, way, from, body != null ? Combat.center(body) : end, dug);
            if (body != null) {
                arrow.end();
                explode(caster, level, Combat.center(body).add(0, -0.4, 0), way);
                return true;
            }
            if (wall.getType() != HitResult.Type.MISS || last) {
                arrow.end();
                explode(caster, level, end.subtract(way.scale(0.3)), way);
                return true;
            }
            return false;
        });
    }

    // The furrow under this tick's stretch of the flight, where the arrow is within TRENCH_ABOVE blocks of the ground
    // (the preview's sulco: about two blocks deep, scorched, its lips torn up). dug keeps the columns already cut.
    private static void furrow(ServerLevel level, Vec3 tip, Vec3 way, Vec3 from, Vec3 to, java.util.Set<Long> dug) {
        if (!com.starkinhon.battlegroundsmod.combat.BlockRules.canBreak(level)) {
            return;
        }
        double s0 = Math.max(TRENCH_FROM, from.subtract(tip).dot(way)), s1 = to.subtract(tip).dot(way);
        if (s1 - s0 < 0.5) {
            return;
        }
        // the stretch is cut where its middle flies low enough (the arrow's height over the column under it)
        Vec3 mid = tip.add(way.scale((s0 + s1) / 2));
        int x = Mth.floor(mid.x), z = Mth.floor(mid.z);
        if (!level.hasChunk(x >> 4, z >> 4)) {
            return;
        }
        double above = mid.y - (com.starkinhon.battlegroundsmod.combat.Ruin.ground(level, x, z) + 1);
        if (above < -1 || above > TRENCH_ABOVE) {
            return;
        }
        com.starkinhon.battlegroundsmod.combat.Ruin.trench(level, tip.add(way.scale(s0)), tip.add(way.scale(s1)), 1.6, 2.4, 1, 0,
                com.starkinhon.battlegroundsmod.combat.Ruin.opts().scorch(1).lip(1).done(dug));
    }

    // Blocks flown after this many ticks of flight.
    public static double flown(double ticks) {
        return ticks <= 0 ? 0 : FLY_BLOCKS * Math.pow(ticks / FLY_TICKS, FLY_POW);
    }

    private static void explode(LivingEntity caster, ServerLevel level, Vec3 at, Vec3 way) {
        // The burst sits on the ground under where it hit when the ground is close (the dome grows out of the floor).
        var floor = level.clip(new ClipContext(at, at.add(0, -3, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        boolean grounded = floor.getType() != HitResult.Type.MISS;
        Vec3 center = grounded ? floor.getLocation().add(0, 0.2, 0) : at;
        send(caster, HIT, center, way);
        MoveSound.loose(level, center, ModSounds.SUKUNA_FUGA_EXPLODE);
        Set<LivingEntity> hit = new HashSet<>(Combat.inRadius(level, center, RADIUS, caster));
        // Everyone near enough catches fire, inside the blast or not.
        long burnUntil = level.getGameTime() + BURN_SECONDS * 20L + 40;
        for (LivingEntity near : Combat.inRadius(level, center, FIRE_RADIUS, caster)) {
            near.igniteForSeconds(BURN_SECONDS);
            BURNING.put(near, burnUntil);
        }
        for (LivingEntity target : hit) {
            double d = Math.min(1, Combat.center(target).distanceTo(center) / RADIUS);
            float damage = (float) Mth.lerp(d, DAMAGE_CENTER, DAMAGE_EDGE);
            AshKill.hurt(caster, target, damage);
            target.igniteForSeconds(BURN_SECONDS);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            Vec3 out = target.position().subtract(center);
            out = new Vec3(out.x, 0, out.z).lengthSqr() < 0.01 ? way : out;
            Combat.push(target, out, 2.2 * (1 - 0.5 * d), 0.9 * (1 - 0.4 * d));
        }
        // The ground opens into the v27 crater (gamerule soulsBlockDestruction), its front running out with the dome
        // (the preview's 12 preview ticks): scorched in the middle, the rim lifted. In the air (a wall, a body up high)
        // the blast eats a ball out of what it hit instead.
        if (grounded) {
            com.starkinhon.battlegroundsmod.combat.Ruin.bowl(level, center.x, center.z, CRATER_R, CRATER_DEPTH, 24, 0,
                    com.starkinhon.battlegroundsmod.combat.Ruin.opts().rim(0.22).scorch(0.55).base(Math.floor(center.y) - 1));
        } else {
            JjCommon.crater(level, center, 9, 4.5, 50);
        }
        Tasks.later(TORNADO_FROM, () -> MoveSound.loose(level, center, ModSounds.SUKUNA_FUGA_TORNADO));
        // The tornado: whoever stays in the crater while it turns keeps burning.
        Tasks.add(tick -> {
            if (tick < TORNADO_FROM || tick % 20 != 0) {
                return tick >= TORNADO_TO;
            }
            for (LivingEntity near : Combat.inRadius(level, center, TORNADO_R, caster)) {
                near.igniteForSeconds(3);
                BURNING.put(near, level.getGameTime() + 100);
            }
            return tick >= TORNADO_TO;
        });
    }

    // A death while burning from a Fuga (LivingDeathEvent, combat/SkillStop): charred like the Katon's, not the normal death.
    public static void onDeath(LivingEntity dead, net.minecraft.world.damagesource.DamageSource source) {
        Long until = BURNING.remove(dead);
        if (until == null || dead.level().getGameTime() > until || !source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
            return;
        }
        com.starkinhon.battlegroundsmod.combat.CustomDeath.mark(dead);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(dead, new ModPayloads.AshDeath(dead.getId()));
    }

    private static void send(LivingEntity caster, int phase, Vec3 pos, Vec3 dir) {
        // Everyone who can see the darkness hears about it (the tracking range is shorter than its 70 blocks).
        ModPayloads.FugaFx msg = new ModPayloads.FugaFx(caster.getId(), phase, pos, dir);
        Vec3 c = phase == START || phase == STOP ? caster.position() : pos;
        PacketDistributor.sendToPlayersNear(Combat.level(caster), null, c.x, c.y, c.z, DARK_RADIUS + 40, msg);
    }
}
