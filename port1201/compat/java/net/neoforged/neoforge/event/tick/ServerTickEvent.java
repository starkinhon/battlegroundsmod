package net.neoforged.neoforge.event.tick;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.eventbus.api.Event;

// Port 1.20.1: TickEvent.ServerTickEvent.
public abstract class ServerTickEvent extends Event {
    private final MinecraftServer server;

    protected ServerTickEvent(MinecraftServer server) {
        this.server = server;
    }

    public MinecraftServer getServer() {
        return server;
    }

    public boolean hasTime() {
        return true;
    }

    public static class Pre extends ServerTickEvent {
        public Pre(MinecraftServer s) {
            super(s);
        }
    }

    public static class Post extends ServerTickEvent {
        public Post(MinecraftServer s) {
            super(s);
        }
    }
}
