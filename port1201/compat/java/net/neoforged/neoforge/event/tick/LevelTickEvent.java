package net.neoforged.neoforge.event.tick;

import java.util.function.BooleanSupplier;

import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Event;

// Port 1.20.1: TickEvent.LevelTickEvent.
public abstract class LevelTickEvent extends Event {
    private final Level level;
    private final BooleanSupplier hasTime;

    protected LevelTickEvent(Level level, BooleanSupplier hasTime) {
        this.level = level;
        this.hasTime = hasTime;
    }

    public Level getLevel() {
        return level;
    }

    public boolean hasTime() {
        return hasTime.getAsBoolean();
    }

    public static class Pre extends LevelTickEvent {
        public Pre(Level l, BooleanSupplier t) {
            super(l, t);
        }
    }

    public static class Post extends LevelTickEvent {
        public Post(Level l, BooleanSupplier t) {
            super(l, t);
        }
    }
}
