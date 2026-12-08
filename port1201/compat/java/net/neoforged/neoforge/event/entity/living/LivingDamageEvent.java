package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;

// Port 1.20.1: Pre vem do LivingDamageEvent do Forge (depois da armadura, antes de tirar a vida; o valor volta pra
// ele). Post vem do mesmo evento na prioridade mais baixa, já com o valor final (o Forge não tem um "depois").
public abstract class LivingDamageEvent extends LivingEvent {
    private final DamageSource source;
    protected float newDamage;
    private final float originalDamage;

    protected LivingDamageEvent(LivingEntity entity, DamageSource source, float amount) {
        super(entity);
        this.source = source;
        this.newDamage = amount;
        this.originalDamage = amount;
    }

    public DamageSource getSource() {
        return source;
    }

    public float getNewDamage() {
        return newDamage;
    }

    public float getOriginalDamage() {
        return originalDamage;
    }

    public static class Pre extends LivingDamageEvent {
        public Pre(LivingEntity e, DamageSource s, float a) {
            super(e, s, a);
        }

        public void setNewDamage(float damage) {
            this.newDamage = damage;
        }
    }

    public static class Post extends LivingDamageEvent {
        public Post(LivingEntity e, DamageSource s, float a) {
            super(e, s, a);
        }
    }
}
