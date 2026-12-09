package com.starkinhon.battlegroundsmod.port;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.joml.Vector3f;

import java.util.Set;

// Port 1.20.1: Reversão Amaldiçoada LIMITADA no Sukuna e no Gojo chefes, como os do JujutsuCraft têm (Stark,
// 2026-12-09: o nosso Sukuna apanhava do Sukuna do JJC, que se cura sozinho).
// - Só abaixo de START da vida, e só depois de PAUSE ticks sem levar golpe (o foco quebra com o dano, igual ao jogador).
// - Cura HEAL_PCT da vida máxima a cada STEP ticks (3% por segundo).
// - Limite por luta: BUDGET da vida máxima. Volta a encher depois de RESET ticks sem levar golpe nenhum.
// Mesmo brilho azul claro e som da Reversão do jogador (universe/ReverseCurse).
public final class BossReverse {
    private static final Set<String> WHO = Set.of("sukuna", "gojo");
    private static final float START = 0.6f;
    private static final int STEP = 10;
    private static final float HEAL_PCT = 0.015f;
    private static final float BUDGET = 0.3f;
    private static final int PAUSE = 30;
    private static final int RESET = 20 * 45;
    private static final String HIT = "souls_rev_hit";
    private static final String USED = "souls_rev_used";
    private static final DustParticleOptions POSITIVE = new DustParticleOptions(new Vector3f(0.75f, 0.95f, 1f), 0.9f);

    private BossReverse() {
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(BossReverse::onTick);
        MinecraftForge.EVENT_BUS.addListener(BossReverse::onDamage);
    }

    private static boolean ours(LivingEntity entity) {
        return entity instanceof SoulBoss boss && boss.isBoss() && WHO.contains(boss.bossId());
    }

    private static void onDamage(LivingDamageEvent event) {
        LivingEntity e = event.getEntity();
        if (!e.level().isClientSide && event.getAmount() > 0 && ours(e)) {
            e.getPersistentData().putLong(HIT, e.level().getGameTime());
        }
    }

    private static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e.tickCount % STEP != 0 || !(e.level() instanceof ServerLevel level) || !e.isAlive() || !ours(e)) {
            return;
        }
        CompoundTag data = e.getPersistentData();
        long quiet = level.getGameTime() - data.getLong(HIT);
        if (quiet >= RESET) {
            data.putFloat(USED, 0);
        }
        float max = e.getMaxHealth();
        float used = data.getFloat(USED);
        if (quiet < PAUSE || e.getHealth() >= max * START || used >= BUDGET) {
            return;
        }
        float heal = Math.min(HEAL_PCT, BUDGET - used);
        e.heal(max * heal);
        data.putFloat(USED, used + heal);
        level.sendParticles(POSITIVE, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), 8, 0.35, 0.6, 0.35, 0);
        if (e.tickCount % 40 == 0) {
            level.playSound(null, e.getX(), e.getY(), e.getZ(), ModSounds.REVERSAO.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
        }
    }
}
