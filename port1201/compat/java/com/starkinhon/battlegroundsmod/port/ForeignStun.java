package com.starkinhon.battlegroundsmod.port;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.combat.Stun;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;

// Port 1.20.1: o stun do Souls (ATORDOADO, Cérebro Danificado) vale pra mob de QUALQUER mod, não só os nossos.
// Mob de outro mod (ex.: JujutsuCraft) costuma soltar golpe e técnica por conta própria, fora do ataque corpo a corpo
// vanilla que o PowerEvents já bloqueia. Enquanto atordoado:
// - nenhum dano que ele causa conta (qualquer tipo de dano, não só MOB_ATTACK);
// - para de andar e solta o que estava usando;
// - JujutsuCraft: a IA roda nos procedures do baseTick (mesmo com NoAI), com a técnica atual em getPersistentData()
//   "skill". Zera "skill" todo tick e renova o efeito jujutsucraft:cooldown_time, que trava as técnicas dele.
public final class ForeignStun {
    private static final ResourceLocation JJC_COOLDOWN = new ResourceLocation("jujutsucraft", "cooldown_time");
    private static MobEffect jjcCooldown;
    private static boolean looked;

    private ForeignStun() {
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, LivingEvent.LivingTickEvent.class, ForeignStun::onTick);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, false, LivingAttackEvent.class, ForeignStun::onAttack);
    }

    static boolean foreign(Entity entity) {
        if (!(entity instanceof Mob) || entity instanceof Player) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id == null || !BattlegroundsMod.MODID.equals(id.getNamespace());
    }

    private static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || !foreign(entity) || !Stun.is(entity)) {
            return;
        }
        Mob mob = (Mob) entity;
        mob.getNavigation().stop();
        mob.stopUsingItem();
        mob.setAggressive(false);
        mob.xxa = 0;
        mob.zza = 0;
        mob.setJumping(false);
        Vec3 v = mob.getDeltaMovement();
        if (!mob.onGround() || Stun.real(mob)) {
            // no ar fica no lugar (sem ganhar altura); no chão para de andar
            mob.setDeltaMovement(0, Math.min(v.y, 0), 0);
        } else {
            mob.setDeltaMovement(0, v.y, 0);
        }
        CompoundTag data = mob.getPersistentData();
        if (data.contains("skill")) {
            data.putDouble("skill", 0);
        }
        MobEffect cooldown = jjcCooldown();
        if (cooldown != null) {
            MobEffectInstance now = mob.getEffect(cooldown);
            if (now == null || now.getDuration() < 5) {
                mob.addEffect(new MobEffectInstance(cooldown, 10, 0, false, false, false));
            }
        }
    }

    private static void onAttack(LivingAttackEvent event) {
        Entity source = event.getSource().getEntity();
        if (source != null && source != event.getEntity() && foreign(source) && Stun.is(source)) {
            event.setCanceled(true);
        }
    }

    private static MobEffect jjcCooldown() {
        if (!looked) {
            looked = true;
            jjcCooldown = BuiltInRegistries.MOB_EFFECT.containsKey(JJC_COOLDOWN) ? BuiltInRegistries.MOB_EFFECT.get(JJC_COOLDOWN) : null;
        }
        return jjcCooldown;
    }
}
