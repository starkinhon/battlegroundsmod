// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.uchiha;

import java.util.ArrayList;
import com.starkinhon.battlegroundsmod.combat.clash.Clash;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.AshKill;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.skill.MeteoroSpec;
import com.starkinhon.battlegroundsmod.skill.SkillSpecs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// V (ult): Madara raises his arm and a giant meteor falls on the aimed spot. Everything comes from
// souls_skills/madara.meteoro.json; the look lives in MeteoroFx.
public final class Meteoro {
    public static final String SKILL = "madara.meteoro";
    // Shift + V: a first meteor, then a second, bigger one right behind it on the same path.
    public static final String DOUBLE = "madara.meteoro_duplo";
    public static final String DOUBLE_SECOND = "madara.meteoro_duplo_2";
    // Ticks between the first meteor being thrown and the second appearing.
    private static final int SECOND_DELAY = 40;
    // How many ticks the crater takes to open, from the middle out (spread out so the server doesn't freeze).
    private static final int CRATER_TICKS = 6;
    // What a piece of the broken rock does to who it hits.
    private static final float PIECE_DAMAGE = 15;
    private static final double PIECE_PUSH = 1.2;
    // Players this far from the target still see the meteor fall.
    private static final double VIEW_DISTANCE = 512;

    private Meteoro() {
    }

    // Path of the meteor's center, from the sky to the ground.
    public record Fall(Vec3 start, Vec3 end, Vec3 dir, MeteoroSpec.Corpo corpo, int ticks) {
        public Vec3 at(double age) {
            double k = Math.min(1, age / ticks);
            double a = corpo.aceleracao();
            return start.lerp(end, k * (1 - a) + k * k * a);
        }

        double speed(double age) {
            return at(age + 1).distanceTo(at(age));
        }
    }

    public static boolean use(LivingEntity player, ServerLevel level) {
        MeteoroSpec spec = SkillSpecs.get(SKILL, MeteoroSpec.class, player.getData(ModAttachments.POWER).awakened);
        launch(player, level, target(player, level, spec.mira()), spec.tempo().quedaTicks(), 1f);
        return true;
    }

    // Shift + V. Both fall slower than the normal one (their files' quedaTicks) and dig much deeper.
    public static boolean useDouble(LivingEntity player, ServerLevel level) {
        PowerData data = player.getData(ModAttachments.POWER);
        MeteoroSpec first = SkillSpecs.get(DOUBLE, MeteoroSpec.class, data.awakened);
        MeteoroSpec second = SkillSpecs.get(DOUBLE_SECOND, MeteoroSpec.class, data.awakened);
        Vec3 aimed = target(player, level, first.mira());
        Fall fall = launch(DOUBLE, player, level, aimed, first.tempo().quedaTicks(), 1f, null);
        Vec3 from = fall.start().subtract(fall.end());
        Vec3 back = new Vec3(from.x, 0, from.z);
        int interrupts = data.interrupts;
        int prep = first.tempo().preparoTicks();
        Tasks.later(prep, () -> {
            // Only if the first one was really thrown.
            if (data.interrupts != interrupts) {
                return;
            }
            Tasks.later(SECOND_DELAY, () -> launch(DOUBLE_SECOND, player, level, aimed, second.tempo().quedaTicks(), 1f,
                    back.lengthSqr() < 1.0E-6 ? null : back.normalize()));
        });
        return true;
    }

    // Where the meteor would fall from and to if cast now on target over fallTicks (bosses use it to aim their camera).
    public static Fall plan(LivingEntity caster, Vec3 target, int fallTicks) {
        MeteoroSpec spec = SkillSpecs.get(SKILL, MeteoroSpec.class, caster.getData(ModAttachments.POWER).awakened);
        return fall(caster, ground(Combat.level(caster), target, caster), spec.meteoro(), Math.max(1, fallTicks), null);
    }

    // The meteor itself: prep with the raised arm, then the fall over fallTicks, then the impact with its damage
    // multiplied by damageMult. Players get it from use(); bosses call it with their own timing and target.
    public static Fall launch(LivingEntity player, ServerLevel level, Vec3 aimed, int quedaTicks, float damageMult) {
        return launch(SKILL, player, level, aimed, quedaTicks, damageMult, null);
    }

    // Same with the meteor of any file. A file with no prep (preparoTicks 0) leaves the caster alone. from: the
    // direction the meteor comes from, flat (null = from behind the caster).
    public static Fall launch(String skill, LivingEntity player, ServerLevel level, Vec3 aimed, int quedaTicks, float damageMult, Vec3 from) {
        PowerData data = player.getData(ModAttachments.POWER);
        MeteoroSpec spec = SkillSpecs.get(skill, MeteoroSpec.class, data.awakened);
        int prep = spec.tempo().preparoTicks();
        int fallTicks = Math.max(1, quedaTicks);
        Vec3 target = ground(level, aimed, player);
        Fall fall = fall(player, target, spec.meteoro(), fallTicks, from);

        if (prep > 0) {
            data.busyTicks = prep;
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, prep, 2, false, false, false));
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.PlaySkillAnimation(player.getId(), skill, data.awakened));
        }
        MeteoroFx.call(level, player, skill);
        Fx.effects(level, skill, data.awakened, "uso", player.position(), fall.dir());
        int interrupts = data.interrupts;
        boolean[] cut = {false};
        Destructible.Attack[] attack = {null};
        Tasks.repeat(prep + fallTicks + 1, age -> {
            // Cut off during the prep (grabbed, sealed), nothing is thrown; erased while falling (the hakaizinho), it
            // never lands.
            if (cut[0] || age < prep && data.interrupts != interrupts || attack[0] != null && attack[0].gone()) {
                cut[0] = true;
                return;
            }
            if (age >= prep) {
                double k = Math.min(1, (age - prep) / (double) fallTicks);
                MeteoroSpec.Corpo corpo = spec.meteoro();
                Vec3 center = fall.start().lerp(fall.end(), k * (1 - corpo.aceleracao()) + k * k * corpo.aceleracao());
                if (attack[0] == null) {
                    attack[0] = Destructible.track(level, player, center, corpo.raio(),
                            () -> Destructible.sendErase(level, skill, attack[0].pos(), attack[0].radius()))
                            // Clash de poderes (Stark 2026-11-21, "segurar o meteoro"): a beam or a ball can hold it up;
                            // winning blows it up in the sky, losing brings it down on you.
                            .clash(Clash.DIVINA_ULT, 0xFF5020, 30f).clashFalls();
                }
                attack[0].move(center);
            }
            if (age == prep) {
                hearFall(level, MeteoroFx.falling(level, fall), attack[0], fallTicks);
                // The ball itself is drawn on the clients (client/fx/MeteorRenderer), following the same path.
                for (ServerPlayer viewer : level.players()) {
                    if (viewer.distanceToSqr(target) < VIEW_DISTANCE * VIEW_DISTANCE) {
                        PacketDistributor.sendToPlayer(viewer, new ModPayloads.MeteorFall(skill, data.awakened, fall.start(), fall.end(), 0, fallTicks));
                    }
                }
            }
            if (age < prep + 10) {
                MeteoroFx.prepare(level, player, spec);
            }
            if (age >= prep && age < prep + fallTicks) {
                MeteoroFx.fall(level, spec, fall, age - prep);
            }
            if (age >= prep + fallTicks) {
                // Once it is falling it lands, even if the caster died or swapped powers.
                impact(skill, player, level, spec, target, damageMult);
                attack[0].end();
            }
        });
        return fall;
    }

    // Its roar fades out if it is erased or held up in a clash (this move's own task stands still then).
    private static void hearFall(ServerLevel level, int sound, Destructible.Attack attack, int fallTicks) {
        Tasks.addLasting(age -> {
            if (attack.gone() || attack.held()) {
                MoveSound.release(level, sound);
                return true;
            }
            return age >= fallTicks;
        }, () -> MoveSound.release(level, sound));
    }

    // The Gauntlet's meteor reaches the ground: the crater, the shockwave and the rock's pieces of the ult, whose blows are the
    // Gauntlet's own (GauntletLuta).
    public static void strike(ServerLevel level, LivingEntity caster, Vec3 pos) {
        impact(SKILL, caster, level, SkillSpecs.get(SKILL, MeteoroSpec.class, false), pos, 0);
    }

    private static void impact(String skill, LivingEntity player, ServerLevel level, MeteoroSpec spec, Vec3 pos, float damageMult) {
        MeteoroSpec.Impacto impacto = spec.impacto();
        double radius = Math.max(1, impacto.raio());
        if (impacto.quebrarBlocos() && BlockRules.canBreak(level)) {
            crater(level, pos, impacto.raioCratera(), impacto.profundidadeCratera());
        }
        for (LivingEntity target : Combat.inRadius(level, pos, radius, player)) {
            double edge = Math.min(1, Combat.center(target).distanceTo(pos) / radius);
            AshKill.hurt(player, target, (float) (impacto.danoCentro() + (impacto.danoBorda() - impacto.danoCentro()) * edge) * damageMult);
            Combat.pushFrom(target, pos, impacto.empurrao(), impacto.alturaEmpurrao());
        }
        if (impacto.tremerTela() > 0) {
            for (ServerPlayer viewer : level.players()) {
                double distance = viewer.position().distanceTo(pos);
                if (distance < radius * 2) {
                    float strength = (float) (impacto.tremerTela() * (1 - distance / (radius * 2)));
                    com.starkinhon.battlegroundsmod.combat.Melee.tremor(viewer, strength, 30);
                }
            }
        }
        shockwave(player, level, pos, impacto, damageMult);
        pieces(player, level, pos, spec.meteoro().raio(), damageMult);
        MeteoroFx.impact(level, skill, spec, pos);
        Fx.effects(level, skill, player.getData(ModAttachments.POWER).awakened, "impacto", pos, new Vec3(0, 1, 0));
    }

    // The rock breaks up and its pieces fly off (Stark 2026-12-30): each one hurts and shoves who it hits on its way, and
    // nobody is hit by more than one piece of the same meteor.
    private static void pieces(LivingEntity player, ServerLevel level, Vec3 pos, double radius, float damageMult) {
        List<MeteoroPedacos.Pedaco> flying = new ArrayList<>(MeteoroPedacos.de(pos, radius));
        Set<LivingEntity> hit = new HashSet<>();
        Tasks.repeat((int) (MeteoroPedacos.VOO * 20), age -> {
            double q = age / 20.0;
            flying.removeIf(piece -> {
                Vec3 at = piece.em(q);
                for (LivingEntity target : Combat.inRadius(level, at, piece.raio() + 1.2, player)) {
                    if (hit.add(target)) {
                        AshKill.hurt(player, target, PIECE_DAMAGE * damageMult);
                        Combat.push(target, piece.vai(), PIECE_PUSH, 0.45);
                    }
                }
                return piece.desce(q) && MeteoroPedacos.chao(level, at, piece.raio());
            });
        });
    }

    // The shockwave: a ring running out along the ground at velocidade blocks per tick. Everyone its front passes is
    // hit once and thrown outwards, and (with quebrarBlocos and mobGriefing) the ground it runs over is torn up in a
    // ring, shallower towards the end. Like the crater, no drops and no neighbor updates.
    private static void shockwave(LivingEntity player, ServerLevel level, Vec3 center, MeteoroSpec.Impacto impacto, float damageMult) {
        MeteoroSpec.Onda onda = impacto.onda();
        if (onda == null || !onda.ativa() || onda.velocidade() <= 0 || onda.alcance() <= 0) {
            return;
        }
        double speed = onda.velocidade();
        double reach = onda.alcance();
        int ticks = (int) Math.ceil(reach / speed);
        boolean grief = onda.quebrarBlocos() && BlockRules.canBreak(level);
        Set<LivingEntity> hit = new HashSet<>();
        RandomSource random = level.getRandom();
        int groundY = BlockPos.containing(center).getY();
        Tasks.repeat(ticks + 1, age -> {
            double inner = age * speed;
            double outer = Math.min(reach, inner + speed);
            for (LivingEntity target : Combat.inRadius(level, center, outer + 1.5, player)) {
                double flat = Math.hypot(target.getX() - center.x, target.getZ() - center.z);
                if (flat < inner - 1.5 || Math.abs(target.getY() - center.y) > 8 || !hit.add(target)) {
                    continue;
                }
                AshKill.hurt(player, target, onda.dano() * (float) (1 - 0.5 * flat / reach) * damageMult);
                Combat.pushFrom(target, center, onda.empurrao(), 0.5);
            }
            if (!grief || outer <= impacto.raioCratera() * 0.9) {
                return;
            }
            double width = Math.max(0, onda.largura());
            double from = Math.max(impacto.raioCratera() * 0.9, inner - width / 2);
            double to = outer + width / 2;
            int up = Math.max(0, onda.altura());
            int down = (int) Math.round(Math.max(0, onda.profundidade()) * (1 - 0.7 * inner / reach));
            Set<Long> columns = new HashSet<>();
            for (double r = from; r <= to; r += 0.7) {
                int steps = (int) Math.ceil(Mth.TWO_PI * r / 0.7);
                for (int i = 0; i < steps; i++) {
                    double a = i * Mth.TWO_PI / steps;
                    int x = Mth.floor(center.x + Math.cos(a) * r);
                    int z = Mth.floor(center.z + Math.sin(a) * r);
                    if (!columns.add(BlockPos.asLong(x, 0, z))) {
                        continue;
                    }
                    int bottom = groundY - down - (random.nextInt(4) == 0 ? 1 : 0);
                    boolean dust = columns.size() % 3 == 0;
                    for (int y = groundY + up; y >= bottom; y--) {
                        BlockPos block = new BlockPos(x, y, z);
                        BlockState state = level.getBlockState(block);
                        if (state.isAir() || state.getDestroySpeed(level, block) < 0) {
                            continue;
                        }
                        if (dust) {
                            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), x + 0.5, y + 1, z + 0.5, 4, 0.4, 0.3, 0.4, 0.2);
                            dust = false;
                        }
                        level.setBlock(block, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                        com.starkinhon.battlegroundsmod.combat.Loose.note(level, block);
                    }
                }
            }
        });
    }

    // Digs a round bowl: radius across, depth down (and as high up, for trees and walls in the way), with a ragged
    // edge. Unbreakable blocks stay. No drops and no neighbor updates, so it stays fast even when it is huge.
    private static void crater(ServerLevel level, Vec3 pos, double radius, double depth) {
        if (radius <= 0 || depth <= 0) {
            return;
        }
        BlockPos center = BlockPos.containing(pos);
        int r = (int) Math.ceil(radius * 1.1);
        int d = (int) Math.ceil(depth * 1.1);
        List<List<BlockPos>> waves = new ArrayList<>();
        for (int i = 0; i < CRATER_TICKS; i++) {
            waves.add(new ArrayList<>());
        }
        RandomSource random = level.getRandom();
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                double across = (x * x + z * z) / (radius * radius);
                if (across > 1.21) {
                    continue;
                }
                for (int y = -d; y <= d; y++) {
                    double shape = across + y * y / (depth * depth);
                    if (shape > 0.85 + random.nextDouble() * 0.3) {
                        continue;
                    }
                    int wave = (int) Math.min(CRATER_TICKS - 1, Math.sqrt(across) * CRATER_TICKS);
                    waves.get(wave).add(center.offset(x, y, z));
                }
            }
        }
        for (int i = 0; i < CRATER_TICKS; i++) {
            List<BlockPos> wave = waves.get(i);
            Tasks.later(i, () -> {
                for (BlockPos block : wave) {
                    BlockState state = level.getBlockState(block);
                    if (!state.isAir() && state.getDestroySpeed(level, block) >= 0) {
                        level.setBlock(block, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                        com.starkinhon.battlegroundsmod.combat.Loose.note(level, block);
                    }
                }
            });
        }
    }

    private static Vec3 target(LivingEntity player, ServerLevel level, MeteoroSpec.Mira mira) {
        return "frente".equals(mira.modo())
                ? player.position().add(Combat.flatLook(player).scale(mira.distanciaFrente())).add(0, 1, 0)
                : Combat.raycastPoint(player, mira.distanciaMax());
    }

    // First solid block under a point, so aiming at the sky still lands on the floor.
    private static Vec3 ground(ServerLevel level, Vec3 pos, Entity owner) {
        Vec3 from = pos.add(0, 0.5, 0);
        var hit = level.clip(new ClipContext(from, from.add(0, -128, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        return hit.getType() == HitResult.Type.MISS ? pos : hit.getLocation();
    }

    // The meteor comes from high up, tilted anguloQueda from vertical, from behind the caster (turned by giroOrigem).
    private static Fall fall(LivingEntity player, Vec3 target, MeteoroSpec.Corpo corpo, int ticks, Vec3 from) {
        double height = corpo.alturaInicio();
        double side = height * Math.tan(Math.toRadians(corpo.anguloQueda()));
        Vec3 back = from != null ? from : Combat.flatLook(player).reverse().yRot((float) Math.toRadians(-corpo.giroOrigem()));
        Vec3 end = target.add(0, corpo.raio() * (1 - corpo.afundar()), 0);
        Vec3 start = end.add(back.scale(side)).add(0, height, 0);
        return new Fall(start, end, end.subtract(start).normalize(), corpo, ticks);
    }
}
