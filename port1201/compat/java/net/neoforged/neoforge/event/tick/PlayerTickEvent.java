package net.neoforged.neoforge.event.tick;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;

// Port 1.20.1: TickEvent.PlayerTickEvent.
public abstract class PlayerTickEvent extends PlayerEvent {
    protected PlayerTickEvent(Player player) {
        super(player);
    }

    public static class Pre extends PlayerTickEvent {
        public Pre(Player p) {
            super(p);
        }
    }

    public static class Post extends PlayerTickEvent {
        public Post(Player p) {
            super(p);
        }
    }
}
