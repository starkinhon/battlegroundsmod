package net.neoforged.neoforge.event.tick;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.Cancelable;

// Port 1.20.1: o Forge só tem LivingEvent.LivingTickEvent (seres vivos). Pre vem dele; Post vem do mixin
// port.mixin.EntityTickMixin (fim do tick de qualquer entidade).
public abstract class EntityTickEvent extends EntityEvent {
    protected EntityTickEvent(Entity entity) {
        super(entity);
    }

    @Cancelable
    public static class Pre extends EntityTickEvent {
        public Pre(Entity e) {
            super(e);
        }
    }

    public static class Post extends EntityTickEvent {
        public Post(Entity e) {
            super(e);
        }
    }
}
