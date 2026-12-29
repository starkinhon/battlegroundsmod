// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.bills;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.Capture;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.SkillSounds;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.fx.ModParticles;
import com.starkinhon.battlegroundsmod.fx.Smoke;
import com.starkinhon.battlegroundsmod.fx.SoulParticleOptions;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.Agarrao;
import com.starkinhon.battlegroundsmod.skill.DestructionBopSpec;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// X: Destruction Bop (bills.destruction_bop.json). Bills appears in front of whoever he aims at and the target freezes
// in place. One flick of his finger sends them flying up; he vanishes and comes back behind them up there, his hand
// slowly reaches their shoulder and the slap sends them diagonally down and forward into the ground, which breaks
// open the vanilla way. The target is stunned and sealed (no skills,
// not even a counter) from the freeze until they get out of the hole. Only the two fighters get the cutscene.
public final class DestructionBop {
    public static final String SKILL = DestructionBopSpec.SKILL;

    // Longest the glide down after the slap may take (Slow Falling keeps him safe all the way).
    private static final int GLIDE_MAX_TICKS = 400;

    // From showing up in front of the target to freezing it: 0.4 s to guard (rebalance 2026-11-20).
    private static final int TELL = 8;

    // Higher than this off the floor the target counts as flying.
    private static final double AIRBORNE = 3;

    private DestructionBop() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        PowerData data = caster.getData(ModAttachments.POWER);
        boolean awakened = data.awakened;
        DestructionBopSpec spec = DestructionBopSpec.get(awakened);
        LivingEntity target = lock(caster, spec.alvo().alcance());
        if (target == null) {
            if (caster instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.no_target"), true);
            }
            return false;
        }

        // He shows up in front of them and only freezes them TELL ticks later: that is the window to raise the guard
        // (rebalance 2026-11-20). Guarded from the front, the finger meets the guard and Bills is the one left open.
        Vec3 seen = openSide(level, caster, target, flatTo(caster, target), spec);
        Vec3 spot = standSpot(level, caster, base(level, target)
                .subtract(seen.scale(Math.max(0.8, spec.alvo().distancia()))), caster.position());
        smoke(level, caster.position(), caster.getBbHeight());
        Fx.effects(level, SKILL, awakened, "sumir", caster, 0);
        place(caster, spot, yaw(seen), 0);
        Freeze.hold(caster, TELL);
        animation(caster, DestructionBopSpec.ANIM_TELL);
        data.busyTicks = TELL + 2;
        Fx.effects(level, SKILL, awakened, "aparecer", caster, 0);
        SkillSounds.play(level, spec.sons(), "aparecer", 0, 0, onde -> caster.position(), screens(caster, target));
        Tasks.later(TELL, () -> {
            if (!caster.isAlive() || !target.isAlive() || target.isRemoved() || target.level() != level) {
                return;
            }
            if (com.starkinhon.battlegroundsmod.combat.Defense.blockGrab(target, caster)) {
                return;
            }
            bop(caster, level, data, awakened, spec, target, seen);
        });
        return true;
    }

    private static void bop(LivingEntity caster, ServerLevel level, PowerData data, boolean awakened, DestructionBopSpec spec,
            LivingEntity target, Vec3 side) {
        // Out of the hakai ball (or any trap) first: one grab at a time (it blows up on them now).
        Capture.take(target);
        int flick = spec.flickTick();
        int top = spec.topTick();
        int vanish = spec.vanishTick();
        int appear = spec.appearTick();
        int close = spec.closeTick();
        int slap = spec.slapTick();
        int ground = spec.groundTick();
        int land = spec.landTick();
        int stuck = Math.max(1, spec.chao().presoTicks());
        int end = Math.max(land, ground) + Math.max(0, spec.cutscene().depoisTicks());
        data.busyTicks = land + 4;

        // Forward points from him to the target, kept from when he showed up: measured again here it came out backwards
        // whenever the target ran past him during the TELL (he stands 1.3 blocks away), and the whole move turned around.
        Vec3 forward = openSide(level, caster, target, side, spec);
        float faceTarget = yaw(forward);
        Vec3 start = target.position();
        Vec3 floor = base(level, target);
        Vec3 high = ceiling(level, floor, spec.peteleco().altura(), target);
        // The slap throws them away from him: down and forward, back over where he first stood.
        Vec3 away = forward.scale(-1);
        Vec3 groundAt = landing(level, high, away, spec.tapa().frente(), target);

        // In front of the target first, then up behind it for the slap (from there he glides down).
        Vec3 front = standSpot(level, caster, floor.subtract(forward.scale(Math.max(0.8, spec.alvo().distancia()))), caster.position());
        Vec3 air = high.add(forward.scale(spec.tapa().atras())).add(0, spec.tapa().acima(), 0);

        place(caster, front, faceTarget, 0);
        Freeze.hold(caster, vanish);
        Fx.effects(level, SKILL, awakened, "uso", caster, flick);
        SkillSounds.play(level, spec.sons(), "uso", 0, flick, onde -> caster.position(), screens(caster, target));

        // The target faces him, frozen where it stood, then flies up, hangs there and is slapped down.
        float faceCaster = faceTarget + 180;
        target.setYRot(faceCaster);
        target.setYHeadRot(faceCaster);
        target.setYBodyRot(faceCaster);
        target.setXRot(0);
        Freeze.hold(target, ground, age -> {
            if (age < flick) {
                return start;
            }
            if (age < top) {
                double k = (age - flick) / (double) Math.max(1, top - flick);
                // Fast off the ground, slowing down at the top.
                double eased = 1 - (1 - k) * (1 - k) * (1 - k);
                return start.lerp(high, eased);
            }
            if (age < slap) {
                // Hanging still up there until the slap.
                return high;
            }
            // Straight along the diagonal, speeding up.
            double k = (age - slap) / (double) Math.max(1, ground - slap);
            return high.lerp(groundAt, k * (0.4 + 0.6 * k));
        });
        // Full length on a boss too (Stark): everyone stays stunned the whole presoTicks (2.5 s) after hitting the ground.
        Stun.apply(target, ground + stuck, true);
        // Whatever the target was doing is cut off (this also stops its animation, so its own goes after).
        PowerLogic.seal(target, ground + stuck);
        Capture.grabbed(target, caster, ground + stuck);
        if (spec.cutscene().intangivel()) {
            Intangible.hold(caster, land + 2);
            // Untouchable to everyone but Bills: his own flick, slap and ground still hurt.
            Intangible.holdExcept(target, ground + 2, caster);
        }
        if (spec.cutscene().ativa()) {
            for (ServerPlayer player : screens(caster, target)) {
                PacketDistributor.sendToPlayer(player, new ModPayloads.BopCutscene(caster.getId(), target.getId(), awakened, end,
                        start, forward, high, groundAt));
            }
        }
        animation(caster, DestructionBopSpec.ANIM);
        animation(target, DestructionBopSpec.ANIM_VICTIM);
        Fx.effects(level, SKILL, awakened, "parar", target, flick);
        SkillSounds.play(level, spec.sons(), "parar", 0, flick, onde -> Combat.center(target), screens(caster, target));

        // The flick.
        Tasks.later(flick, () -> {
            if (!target.isAlive()) {
                return;
            }
            Combat.hurt(caster, target, spec.peteleco().dano());
            Vec3 finger = Combat.center(target).subtract(forward.scale(target.getBbWidth() * 0.5));
            Fx.effects(level, SKILL, awakened, "peteleco", finger, new Vec3(0, 1, 0));
            Fx.effects(level, SKILL, awakened, "subir", target, top - flick);
            SkillSounds.play(level, spec.sons(), "peteleco", 0, 0, onde -> finger, screens(caster, target));
            SkillSounds.play(level, spec.sons(), "subir", 0, top - flick, onde -> Combat.center(target), screens(caster, target));
        });
        // Wind streaks while flying up and falling down.
        Tasks.add(age -> {
            if (age >= ground || !target.isAlive()) {
                return true;
            }
            if (age >= flick && age < top) {
                streaks(level, target, new Vec3(0, -1, 0), spec);
            } else if (age >= slap) {
                streaks(level, target, high.subtract(groundAt).normalize(), spec);
            }
            return false;
        });

        // Gone from the ground, back up in the air behind them.
        Tasks.later(vanish, () -> {
            if (!caster.isAlive()) {
                return;
            }
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.HideEntity(caster.getId(), appear - vanish + 1));
            smoke(level, caster.position(), caster.getBbHeight());
            Fx.effects(level, SKILL, awakened, "sumir", caster, 0);
            SkillSounds.play(level, spec.sons(), "sumir", 0, 0, onde -> caster.position(), screens(caster, target));
            place(caster, air, faceTarget + 180, 45);
            Freeze.hold(caster, land - vanish);
        });
        Tasks.later(appear, () -> {
            if (!caster.isAlive()) {
                return;
            }
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.HideEntity(caster.getId(), 0));
            Fx.effects(level, SKILL, awakened, "aparecer", caster, 0);
            SkillSounds.play(level, spec.sons(), "aparecer", 0, 0, onde -> caster.position(), screens(caster, target));
        });

        // The close shot: his hand slowly reaching their shoulder.
        Tasks.later(close, () -> {
            if (!caster.isAlive() || !target.isAlive()) {
                return;
            }
            Vec3 shoulder = Combat.center(target).add(0, target.getBbHeight() * 0.25, 0);
            Fx.effects(level, SKILL, awakened, "aproximar", shoulder, away);
            SkillSounds.play(level, spec.sons(), "aproximar", 0, slap - close, onde -> shoulder, screens(caster, target));
        });

        // The slap.
        Tasks.later(slap, () -> {
            if (!target.isAlive()) {
                return;
            }
            Combat.hurt(caster, target, spec.tapa().dano());
            Vec3 hand = Combat.center(target).add(0, target.getBbHeight() * 0.5, 0);
            Fx.effects(level, SKILL, awakened, "tapa", hand, groundAt.subtract(high).normalize());
            SkillSounds.play(level, spec.sons(), "tapa", 0, 0, onde -> hand, screens(caster, target));
        });

        // Into the ground.
        Tasks.later(ground, () -> {
            if (!target.isAlive()) {
                return;
            }
            DestructionBopSpec.Chao chao = spec.chao();
            Combat.hurt(caster, target, chao.dano());
            if (chao.quebrarBlocos()) {
                Agarrao.crater(level, groundAt, chao.raioCratera(), chao.profundidadeCratera());
            }
            Vec3 bottom = floor(level, groundAt.add(0, 0.5, 0), target, chao.profundidadeCratera() + 2);
            target.resetFallDistance();
            Freeze.hold(target, stuck, age -> bottom);
            Fx.effects(level, SKILL, awakened, "chao", groundAt, forward);
            SkillSounds.play(level, spec.sons(), "chao", 0, 0, onde -> groundAt, screens(caster, target));
            dust(level, groundAt, spec);
        });

        // Then he glides down from up there to the ground, slowly, and never takes fall damage.
        Tasks.later(land, () -> {
            if (!caster.isAlive()) {
                return;
            }
            caster.resetFallDistance();
            caster.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, GLIDE_MAX_TICKS, 0, false, false, false));
            Tasks.add(age -> {
                if (!caster.isAlive()) {
                    return true;
                }
                caster.resetFallDistance();
                if (caster.onGround() || age >= GLIDE_MAX_TICKS) {
                    caster.removeEffect(MobEffects.SLOW_FALLING);
                    Fx.effects(level, SKILL, awakened, "pousar", caster, 0);
                    SkillSounds.play(level, spec.sons(), "pousar", 0, 0, onde -> caster.position(), screens(caster, target));
                    return true;
                }
                return false;
            });
        });
    }

    // Whoever he is fighting, if close enough and in front; else whoever he aims at.
    private static LivingEntity lock(LivingEntity caster, double range) {
        PowerData data = caster.getData(ModAttachments.POWER);
        if (data.foughtId >= 0 && caster.level().getEntity(data.foughtId) instanceof LivingEntity fought && Combat.isTarget(fought, caster)
                && fought.distanceTo(caster) <= range && caster.hasLineOfSight(fought)
                && flatTo(caster, fought).dot(Combat.flatLook(caster)) > 0.5 && Capture.canGrab(caster, fought)) {
            return fought;
        }
        LivingEntity aimed = Combat.raycastTarget(caster, range);
        return Capture.canGrab(caster, aimed) ? aimed : null;
    }

    // Moves him there facing that way, players through their connection so their own screen follows.
    private static void place(LivingEntity entity, Vec3 pos, float yRot, float xRot) {
        entity.setDeltaMovement(Vec3.ZERO);
        entity.setYRot(yRot);
        entity.setXRot(xRot);
        entity.setYHeadRot(yRot);
        entity.setYBodyRot(yRot);
        if (entity instanceof ServerPlayer player) {
            player.connection.teleport(pos.x, pos.y, pos.z, yRot, xRot);
        } else {
            entity.moveTo(pos.x, pos.y, pos.z, yRot, xRot);
        }
        entity.hurtMarked = true;
    }

    // The side he does the move from: the one asked for, or the nearest turn from it with room for him both in front of
    // the target and behind it up there (against a wall he ended up inside it, or stayed where he was).
    private static Vec3 openSide(ServerLevel level, LivingEntity caster, LivingEntity target, Vec3 side, DestructionBopSpec spec) {
        Vec3 floor = base(level, target);
        Vec3 high = ceiling(level, floor, spec.peteleco().altura(), target);
        for (int turn : new int[] {0, 45, -45, 90, -90, 135, -135, 180}) {
            Vec3 to = side.yRot(turn * Mth.DEG_TO_RAD);
            Vec3 front = floor.subtract(to.scale(Math.max(0.8, spec.alvo().distancia())));
            Vec3 air = high.add(to.scale(spec.tapa().atras())).add(0, spec.tapa().acima(), 0);
            if (standSpot(level, caster, front, null) != null && fits(level, caster, air)) {
                return to;
            }
        }
        return side;
    }

    private static boolean fits(ServerLevel level, LivingEntity caster, Vec3 at) {
        return level.noCollision(caster, caster.getBoundingBox().move(at.subtract(caster.position())));
    }

    // Where the move starts from: the floor under the target, or the target's own height when it is flying (on the floor
    // far below, he was out of the shot and the flick sent it down instead of up).
    private static Vec3 base(ServerLevel level, LivingEntity target) {
        Vec3 pos = target.position();
        Vec3 floor = floor(level, pos, target);
        return pos.y - floor.y > AIRBORNE ? pos : floor;
    }

    // Where he can stand at spot (same height, else a step up or down), or the fallback.
    private static Vec3 standSpot(ServerLevel level, LivingEntity caster, Vec3 spot, Vec3 fallback) {
        for (double dy : new double[] {0, 1, -1}) {
            Vec3 at = spot.add(0, dy, 0);
            if (fits(level, caster, at)) {
                return at;
            }
        }
        return fallback;
    }

    // The floor under a point (a target already in the air falls from where it is), at most 40 blocks down.
    private static Vec3 floor(ServerLevel level, Vec3 pos, LivingEntity owner) {
        return floor(level, pos.add(0, 0.5, 0), owner, 40);
    }

    private static Vec3 floor(ServerLevel level, Vec3 from, LivingEntity owner, double depth) {
        var hit = level.clip(new ClipContext(from, from.add(0, -depth, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        return hit.getType() == HitResult.Type.MISS ? from.subtract(0, 0.5, 0) : hit.getLocation();
    }

    // Where the slap lands them: frente blocks out along away and down to the floor there, or wherever a wall or the
    // ground stops the straight line first.
    private static Vec3 landing(ServerLevel level, Vec3 high, Vec3 away, double frente, LivingEntity target) {
        Vec3 out = high.add(away.scale(Math.max(0, frente)));
        Vec3 end = floor(level, out.add(0, 1, 0), target, 60);
        Vec3 from = high.add(0, 0.5, 0);
        var hit = level.clip(new ClipContext(from, end.add(0, 0.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, target));
        if (hit.getType() == HitResult.Type.MISS) {
            return end;
        }
        Vec3 dir = end.subtract(from).normalize();
        return floor(level, hit.getLocation().subtract(dir.scale(0.4)), target, 60);
    }

    // How high the flick gets them: height blocks up, or just under a ceiling.
    private static Vec3 ceiling(ServerLevel level, Vec3 floor, double height, LivingEntity target) {
        Vec3 from = floor.add(0, target.getBbHeight(), 0);
        var hit = level.clip(new ClipContext(from, from.add(0, height, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, target));
        double up = hit.getType() == HitResult.Type.MISS ? height : Math.max(0, hit.getLocation().y - from.y - 0.3);
        return floor.add(0, up, 0);
    }

    private static void streaks(ServerLevel level, LivingEntity target, Vec3 back, DestructionBopSpec spec) {
        DestructionBopSpec.Rastro rastro = spec.rastro();
        if (!rastro.ativa()) {
            return;
        }
        RandomSource random = level.getRandom();
        int color = rgb(rastro.cor(), 0xFFFFFF);
        int color2 = rgb(rastro.cor2(), 0xB98CFF);
        Vec3 center = Combat.center(target);
        for (int i = 0; i < rastro.densidade(); i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double r = 0.5 + random.nextDouble() * 0.6;
            Vec3 at = center.add(Math.cos(angle) * r, (random.nextDouble() - 0.5) * target.getBbHeight(), Math.sin(angle) * r);
            Fx.moving(level, ModParticles.streak(random.nextInt(3) == 0 ? color2 : color, 1.2f, 5 + random.nextInt(3)), at, back.scale(0.4));
        }
    }

    // A quick dark-purple puff where he vanishes or comes back.
    private static void smoke(ServerLevel level, Vec3 at, double height) {
        Smoke.puff(level, at, 0x9B30FF, height, false);
    }

    // The dust wave rolling out along the ground and specks of dirt flying out of the hole.
    private static void dust(ServerLevel level, Vec3 pos, DestructionBopSpec spec) {
        DestructionBopSpec.Chao chao = spec.chao();
        RandomSource random = level.getRandom();
        int color = rgb(chao.corOnda(), 0xB8A58A);
        Smoke.groundWave(level, pos, color, chao.velocidadeOnda());
        double radius = chao.raioCratera();
        for (int i = 0; i < chao.poeira(); i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double r = random.nextDouble() * radius * 0.6;
            Vec3 out = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            int speckColor = random.nextBoolean() ? 0x6B4A2F : 0x8A7458;
            SoulParticleOptions speck = new SoulParticleOptions(ModParticles.DUST.get(), speckColor, 0.08f + random.nextFloat() * 0.08f,
                    20 + random.nextInt(20), 0.97f, 0.9f);
            Fx.moving(level, speck, pos.add(out.scale(r)).add(0, 0.3, 0),
                    out.scale(0.15 + random.nextDouble() * 0.35).add(0, 0.3 + random.nextDouble() * 0.45, 0));
        }
    }

    private static void animation(LivingEntity entity, String name) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, new ModPayloads.PlaySkillAnimation(entity.getId(), name, false));
    }

    // The players whose screen this is about ("tela" sounds, the cutscene).
    private static List<ServerPlayer> screens(LivingEntity caster, LivingEntity target) {
        List<ServerPlayer> out = new ArrayList<>();
        if (caster instanceof ServerPlayer player) {
            out.add(player);
        }
        if (target instanceof ServerPlayer player) {
            out.add(player);
        }
        return out;
    }

    private static float yaw(Vec3 dir) {
        return (float) (Mth.atan2(-dir.x, dir.z) * Mth.RAD_TO_DEG);
    }

    private static Vec3 flatTo(LivingEntity from, LivingEntity to) {
        Vec3 d = to.position().subtract(from.position());
        Vec3 flat = new Vec3(d.x, 0, d.z);
        return flat.lengthSqr() < 1.0E-4 ? Combat.flatLook(from) : flat.normalize();
    }

    private static int rgb(String hex, int fallback) {
        try {
            return Integer.parseInt(hex.replace("#", ""), 16);
        } catch (RuntimeException e) {
            return fallback;
        }
    }
}
